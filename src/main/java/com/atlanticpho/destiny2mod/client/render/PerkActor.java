package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.client.sound.NativePcmEffectSound;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;
import javax.sound.sampled.AudioFormat;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.*;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.Sound;
import net.minecraft.client.sounds.AudioStream;
import net.minecraft.client.sounds.SoundBufferLibrary;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;

/** Optional authored mesh clips in model space. The content supplies skinning
 * palettes with explicit times. No inferred frame rate, route or sound pick. */
final class PerkActor {
    record TextureKey(ResourceLocation id,int format,int size){}
    Clip crawl, burst;
    Cue detonation;
    Playlist[] detonation_playlists;
    float detonation_pitch_random_cents;
    static final class Playback {
        final PerkActor actor;
        final int[] previous;
        final RandomSource random=RandomSource.create();
        Playback(PerkActor actor){
            this.actor=actor;
            previous=new int[actor.detonation_playlists==null?0:actor.detonation_playlists.length];
            Arrays.fill(previous,-1);
        }
        void play(Vec3 position){
            if(actor.detonation!=null)actor.detonation.play(position);
            float cents=random.nextFloat()*actor.detonation_pitch_random_cents;
            for(int i=0;i<previous.length;i++){
                var list=actor.detonation_playlists[i];
                int choice=select(random,list.choices.length,list.avoid_repeat,previous[i]);
                previous[i]=choice;
                Minecraft.getInstance().getSoundManager().play(new Voice(list.choices[choice],position,list.curve,cents));
            }
        }
        static int select(RandomSource random,int size,int avoid,int previous){
            if(avoid==0||previous<0||size==1)return random.nextInt(size);
            int value=random.nextInt(size-1);
            return value>=previous?value+1:value;
        }
    }
    static final class Playlist {
        Cue[] choices;
        int avoid_repeat;
        com.google.gson.JsonObject listener_distance;
        transient com.atlanticpho.destiny2mod.client.sound.NativeAudioCurve curve;
        void prepare(ResourceManager manager)throws IOException{
            if(choices==null||choices.length==0||avoid_repeat<0||avoid_repeat>1)
                throw new IOException("Unsupported native playlist");
            for(var choice:choices)choice.prepare(manager);
            if(listener_distance!=null)
                curve=new com.atlanticpho.destiny2mod.client.sound.NativeAudioCurve(listener_distance);
        }
    }

    void prepare(ResourceManager manager) throws IOException {
        Map<TextureKey,NativeMipTexture.Sampler> local=new HashMap<>();
        if(crawl!=null)crawl.prepare(manager,local);
        if(burst!=null){
            if(burst.loop)throw new IOException("Detonation must be one-shot");
            burst.prepare(manager,local);
        }
        if(detonation!=null)detonation.prepare(manager);
        if(!Float.isFinite(detonation_pitch_random_cents)||detonation_pitch_random_cents<0)
            throw new IOException("Invalid event pitch range");
        if(detonation_playlists!=null)for(var list:detonation_playlists)list.prepare(manager);
    }
    void collect(Consumer<NativeMipTexture.Sampler> sink){
        if(crawl!=null)crawl.collect(sink);
        if(burst!=null)burst.collect(sink);
    }

    static final class Clip {
        float[] seconds;
        float duration;
        float render_scale=1;
        boolean loop;
        Part[] parts;
        transient boolean hasSurfaces;
        // Single render-thread workspace for this resource generation. Contains
        // no entity state and is completely overwritten before each submission.
        private transient float[] samplingBuffer;
        void prepare(ResourceManager manager,Map<TextureKey,NativeMipTexture.Sampler> local)throws IOException {
            hasSurfaces=false;
            if(!(render_scale>0)||!Float.isFinite(render_scale))throw new IOException("Invalid actor scale");
            if(seconds.length==0||seconds[0]!=0||!(duration>0)||!Float.isFinite(duration)||
                    seconds[seconds.length-1]>duration||parts.length==0)throw new IOException("Invalid actor duration");
            for(int i=1;i<seconds.length;i++)if(!(seconds[i]>seconds[i-1]))throw new IOException("Unordered actor frames");
            int capacity=0;
            for(Part part:parts){
                part.prepare(manager,local,seconds.length);
                hasSurfaces|=part.layered;
                capacity=Math.max(capacity,part.frames[0].length);
            }
            samplingBuffer=new float[capacity];
        }
        void collect(Consumer<NativeMipTexture.Sampler> sink){
            for(Part part:parts){
                sink.accept(part.texture);
                if(part.layered)part.surface.collect(sink);
            }
        }
        int frame(float age){
            int index=Arrays.binarySearch(seconds,age);
            return index>=0?index:Math.max(0,-index-2);
        }
        void draw(float age,PoseStack pose,MultiBufferSource buffers,int light){
            draw(age,pose,buffers,light,false);
        }
        void draw(float age,PoseStack pose,MultiBufferSource buffers,int light,boolean surfacePass){
            if(age<0||(!loop&&age>=duration))return;
            if(loop)age%=duration;
            int a=frame(age),b=a+1<seconds.length?a+1:loop?0:a;
            float end=b>a?seconds[b]:duration;
            float t=a==b||end<=seconds[a]?0:(age-seconds[a])/(end-seconds[a]);
            pose.pushPose();
            try {
                pose.scale(render_scale,render_scale,render_scale);
                for(Part part:parts)if(part.layered==surfacePass)part.draw(pose,buffers,light,a,b,t,!loop||surfacePass,samplingBuffer);
            } finally {pose.popPose();}
        }
    }
    static final class Part {
        String dds;
        PerkActorSurface surface;
        transient boolean layered;
        int[] triangles;
        float[] uv;
        // Either a sampled mesh, or a rest mesh plus per-frame row-major 3x4
        // bone matrices (including inverse bind). XYZ + normal per vertex.
        float[][] frames, palettes;
        float[] rest, weights;
        int[] bones;
        boolean emissive;
        transient NativeMipTexture.Sampler texture;

        static void finite(float[] values,int count)throws IOException {
            if(values.length!=count)throw new IOException("Actor buffer length");
            for(float value:values)if(!Float.isFinite(value))throw new IOException("Nonfinite actor input");
        }
        void bake(int count,int vertices)throws IOException {
            finite(rest,6*vertices);
            finite(weights,4*vertices);
            if(bones.length!=weights.length||palettes.length!=count||frames!=null)throw new IOException("Actor skin layout");
            int stride=palettes[0].length;
            if(stride==0||stride%12!=0)throw new IOException("Actor matrix stride");
            for(int i=0;i<bones.length;i+=4){
                float sum=0;
                for(int j=i;j<i+4;j++){
                    if(weights[j]<0||bones[j]<0||bones[j]>=stride/12)throw new IOException("Invalid skin influence");
                    sum+=weights[j];
                }
                if(Math.abs(sum-1)>.001f)throw new IOException("Unnormalized skin");
            }
            frames=new float[count][];
            for(int t=0;t<count;t++){
                float[] m=palettes[t];
                finite(m,stride);
                float[] dst=frames[t]=new float[rest.length];
                for(int v=0;v<vertices;v++)for(int j=v*4;j<v*4+4;j++){
                    float w=weights[j];
                    if(w==0)continue;
                    for(int row=0;row<3;row++){
                        int p=bones[j]*12+row*4,q=v*6;
                        dst[q+row]+=w*(m[p]*rest[q]+m[p+1]*rest[q+1]+m[p+2]*rest[q+2]+m[p+3]);
                        dst[q+row+3]+=w*(m[p]*rest[q+3]+m[p+1]*rest[q+4]+m[p+2]*rest[q+5]);
                    }
                }
            }
            palettes=null;rest=null;weights=null;bones=null;
        }
        void geometry(int count)throws IOException {
            int n=uv.length/2;
            if(n<3||triangles.length==0||triangles.length%3!=0)throw new IOException("Actor topology");
            finite(uv,2*n);
            for(int i:triangles)if(i<0||i>=n)throw new IOException("Actor vertex index");
            if(palettes!=null)bake(count,n);
            if(frames.length!=count)throw new IOException("Actor samples");
            for(float[] row:frames)finite(row,6*n);
        }
        void prepare(ResourceManager manager,Map<TextureKey,NativeMipTexture.Sampler> local,int count)throws IOException{
            geometry(count);
            var id=ResourceLocation.parse(dds);
            var key=new TextureKey(id,0,0);
            texture=local.get(key);
            if(texture==null){
                try(var input=manager.open(id)){
                    texture=NativeMipTexture.entityColorBlocks(id,BlockTexture.read(input));
                }
                local.put(key,texture);
            }
            layered=surface!=null&&surface.prepare(manager,local,texture);
        }
        void draw(PoseStack pose,MultiBufferSource buffers,int light,int a,int b,float t,boolean flush,float[] sampled){
            var id=NativeMipTexture.resident(texture);
            if(id==null)return;
            var pass=layered?surface.bind():emissive?RenderType.entityTranslucentEmissive(id):RenderType.entityCutoutNoCull(id);
            if(pass==null)return;
            var sink=buffers.getBuffer(pass);
            sample(frames[a],frames[b],t,sampled);
            var transform=pose.last();
            for(int i=0;i<triangles.length;i+=3){
                emit(sink,transform,light,triangles[i],sampled);
                emit(sink,transform,light,triangles[i+1],sampled);
                emit(sink,transform,light,triangles[i+2],sampled);
                emit(sink,transform,light,triangles[i+2],sampled);
            }
            if((emissive||flush)&&buffers instanceof MultiBufferSource.BufferSource immediate)immediate.endBatch(pass);
        }
        static void sample(float[] a,float[] b,float t,float[] dst){
            for(int k=0;k<a.length;k+=6){
                dst[k]=Mth.lerp(t,a[k],b[k]);
                dst[k+1]=Mth.lerp(t,a[k+1],b[k+1]);
                dst[k+2]=Mth.lerp(t,a[k+2],b[k+2]);
                float x=Mth.lerp(t,a[k+3],b[k+3]),y=Mth.lerp(t,a[k+4],b[k+4]),z=Mth.lerp(t,a[k+5],b[k+5]);
                float inv=Mth.invSqrt(Math.max(1e-12f,x*x+y*y+z*z));
                dst[k+3]=x*inv;
                dst[k+4]=y*inv;
                dst[k+5]=z*inv;
            }
        }
        void emit(VertexConsumer out,PoseStack.Pose p,int light,int i,float[] sampled){
            int k=6*i;
            out.addVertex(p.pose(),sampled[k],sampled[k+1],sampled[k+2])
               .setColor(-1).setUv(uv[2*i],uv[2*i+1]).setOverlay(net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY)
               .setLight(light).setNormal(p,sampled[k+3],sampled[k+4],sampled[k+5]);
        }
    }

    static final class Cue {
        String event,media;
        float volume,pitch_cents;
        com.google.gson.JsonObject attenuation_db;
        transient com.atlanticpho.destiny2mod.client.sound.NativeAudioCurve attenuationCurve;
        transient SoundEvent sound;
        transient PreparedAudioClip samples;
        void prepare(ResourceManager manager)throws IOException{
            if(!Float.isFinite(pitch_cents)||!Float.isFinite(volume)||volume<=0)throw new IOException("Invalid detonation volume");
            if(attenuation_db!=null)
                attenuationCurve=new com.atlanticpho.destiny2mod.client.sound.NativeAudioCurve(attenuation_db);
            sound=SoundEvent.createVariableRangeEvent(ResourceLocation.parse(event));
            samples=PreparedAudioClip.prepare(manager,ResourceLocation.parse(media));
            if(samples.channels!=1)throw new IOException("Positional cue needs mono PCM");
        }
        void play(Vec3 at){
            Minecraft.getInstance().getSoundManager().play(new Voice(this,at,null,0));
        }
    }
    private static final class Voice extends AbstractTickableSoundInstance implements NativePcmEffectSound {
        private final PreparedAudioClip clip;
        private final long resourceGeneration;
        private final com.atlanticpho.destiny2mod.client.sound.NativeAudioCurve distanceCurve;
        private final float authoredVolume;
        private final com.atlanticpho.destiny2mod.client.sound.NativeAudioCurve attenuationCurve;
        private final net.minecraft.client.multiplayer.ClientLevel world;
        boolean effectPool;
        volatile boolean closed;
        Voice(Cue cue,Vec3 at,com.atlanticpho.destiny2mod.client.sound.NativeAudioCurve curve,float randomCents){
            super(cue.sound,SoundSource.PLAYERS,RandomSource.create());
            world=Minecraft.getInstance().level;
            resourceGeneration=NativeWeaponEffectDefinitions.generation();
            x=at.x;y=at.y;z=at.z;authoredVolume=cue.volume;distanceCurve=curve;
            attenuationCurve=cue.attenuationCurve;
            if(attenuationCurve!=null)attenuation=Attenuation.NONE;
            pitch=(float)Math.pow(2,(cue.pitch_cents+randomCents)/1200.0);
            updateDistance();
            clip=cue.samples;
        }
        public void staticPoolSelected(){effectPool=true;}
        public boolean staticPool(){return effectPool;}
        @Override public boolean canStartSilent(){return true;}
        private void updateDistance(){
            var listener=Minecraft.getInstance().gameRenderer.getMainCamera().getPosition();
            float distance=(float)Math.sqrt(listener.distanceToSqr(x,y,z));
            float attenuationGain=attenuationCurve==null?1:(float)Math.pow(10,attenuationCurve.sample(distance)/20.0);
            volume=authoredVolume*attenuationGain*(distanceCurve==null?1:Math.clamp(distanceCurve.sample(distance),0,1));
        }
        public void tick(){
            if(closed||world!=Minecraft.getInstance().level
                    ||resourceGeneration!=NativeWeaponEffectDefinitions.generation()){
                closed=true;
                stop();
            }else updateDistance();
        }
        @Override public CompletableFuture<AudioStream> getStream(SoundBufferLibrary buffers,Sound sound,boolean loop){
            return CompletableFuture.completedFuture(new AudioStream(){
                final PreparedAudioClip.Reader reader=new PreparedAudioClip.Reader();
                int cursor;
                ByteBuffer out;
                public AudioFormat getFormat(){return new AudioFormat(48000,16,1,true,false);}
                public ByteBuffer read(int bytes){
                    if(closed||bytes<2||cursor>=clip.frames())return null;
                    int count=Math.min(bytes/2,clip.frames()-cursor);
                    if(out==null||out.capacity()<count*2)out=ByteBuffer.allocateDirect(count*2).order(ByteOrder.LITTLE_ENDIAN);
                    else out.clear();
                    for(int i=0;i<count;i++)out.putShort(reader.sample(clip,cursor++));
                    return out.flip();
                }
                public void close(){closed=true;out=null;}
            });
        }
    }
}
