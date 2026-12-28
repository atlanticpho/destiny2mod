package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.entity.StasisCrystalEntity;
import com.atlanticpho.destiny2mod.network.ServerTraitEffect;
import com.atlanticpho.destiny2mod.network.ServerTraitEffect.Phase;
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.*;
import java.io.*;
import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.*;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.RegisterShadersEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import org.joml.Matrix4f;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL30;

/** Shared, reload-owned geometry. Only short-lived server trajectories belong to a world.
 * The forward pass uses source material inputs. Tracks sample native programs offline. The host frames and forward shading are MC adapters. */
public final class NativeTraitActors extends SimplePreparableReloadListener<NativeTraitActors.Prepared> {
    private record Track(String name,Phase phase,float delay,int frames,float[][] samples){
        static Track read(DataInputStream in,String name)throws IOException{
            String phase=in.readUTF();
            if(phase.isEmpty())return null;
            float delay=in.readFloat();
            int variants=in.readInt(),frames=in.readInt();
            if(!Float.isFinite(delay)||delay<0||delay>1200||variants<1||variants>64||frames<2||frames>256)
                throw new IOException("Invalid trait track "+name);
            float[][] samples=new float[variants][];
            for(int i=0;i<variants;i++){
                samples[i]=floats(in,1+frames*8);
                if(samples[i][0]<=0||samples[i][0]>1200)throw new IOException("Bad particle duration "+name);
            }
            return new Track(name,Phase.valueOf(phase),delay,frames,samples);
        }
    }
    private record Layer(String name,int mode,String[] refs,Track track,float[] color,float[] vertices){}
    record Prepared(List<Layer> layers,Map<String,NativeImage> images){}
    private static final class Draw {
        final Layer layer;
        final VertexBuffer mesh;
        final int[] textures;
        long draws;
        Draw(Layer layer,VertexBuffer mesh,int[] textures){
            this.layer=layer;this.mesh=mesh;this.textures=textures;
        }
    }
    private static final class Assets implements AutoCloseable {
        final EnumMap<Phase,List<Track>> tracks=new EnumMap<>(Phase.class);
        final int[] ticks=new int[Phase.values().length];
        void add(Track track){
            tracks.computeIfAbsent(track.phase,x->new ArrayList<>()).add(track);
            int i=track.phase.ordinal();
            for(var s:track.samples)ticks[i]=Math.max(ticks[i],(int)Math.ceil(track.delay+s[0]));
        }
        final Map<String,Draw> layers=new HashMap<>();
        int scene,width,height;
        boolean captured;long snapshots;
        void resize(int w,int h){
            if(w==width&&h==height)return;
            int saved=GL11.glGetInteger(GL11.GL_TEXTURE_BINDING_2D);
            try{
                if(scene==0)scene=GL11.glGenTextures();
                GL11.glBindTexture(GL11.GL_TEXTURE_2D,scene);
                GL11.glTexImage2D(GL11.GL_TEXTURE_2D,0,GL11.GL_RGBA8,w,h,0,GL11.GL_RGBA,GL11.GL_UNSIGNED_BYTE,0L);
                GL11.glTexParameteri(GL11.GL_TEXTURE_2D,GL11.GL_TEXTURE_MIN_FILTER,GL11.GL_LINEAR);
                GL11.glTexParameteri(GL11.GL_TEXTURE_2D,GL11.GL_TEXTURE_MAG_FILTER,GL11.GL_LINEAR);
                GL11.glTexParameteri(GL11.GL_TEXTURE_2D,GL11.GL_TEXTURE_WRAP_S,org.lwjgl.opengl.GL12.GL_CLAMP_TO_EDGE);
                GL11.glTexParameteri(GL11.GL_TEXTURE_2D,GL11.GL_TEXTURE_WRAP_T,org.lwjgl.opengl.GL12.GL_CLAMP_TO_EDGE);
                width=w;height=h;
            }finally{GL11.glBindTexture(GL11.GL_TEXTURE_2D,saved);}
        }
        int background(){
            // Snapshot the resolved world once per view. Never sample its active colour attachment.
            if(!captured){
                int saved=GL11.glGetInteger(GL11.GL_TEXTURE_BINDING_2D);
                int read=GL11.glGetInteger(GL30.GL_READ_FRAMEBUFFER_BINDING);
                try{
                    GL30.glBindFramebuffer(GL30.GL_READ_FRAMEBUFFER,Minecraft.getInstance().getMainRenderTarget().frameBufferId);
                    GL11.glBindTexture(GL11.GL_TEXTURE_2D,scene);
                    GL11.glCopyTexSubImage2D(GL11.GL_TEXTURE_2D,0,0,0,0,0,width,height);
                    captured=true;snapshots++;
                }finally{
                    GL30.glBindFramebuffer(GL30.GL_READ_FRAMEBUFFER,read);
                    GL11.glBindTexture(GL11.GL_TEXTURE_2D,saved);
                }
            }
            return scene;
        }
        final Map<String,DynamicTexture> textures=new HashMap<>();
        int texture(String key){return key.isEmpty()?0:textures.get(key).getId();}
        public void close(){
            if(scene!=0)GL11.glDeleteTextures(scene);
            layers.values().forEach(d->d.mesh.close());
            textures.values().forEach(DynamicTexture::close);
        }
    }
    private static ShaderInstance shader;
    private static Assets assets=new Assets();
    public static long submissions(String layer){
        var d=assets.layers.get(layer);
        return d==null?0:d.draws;
    }
    public static long sceneCopies(){return assets.snapshots;}
    private static ResourceLocation file(String path){return ResourceLocation.fromNamespaceAndPath("destiny2mod",path);}
    static void register(RegisterShadersEvent event)throws IOException{
        event.registerShader(new ShaderInstance(event.getResourceProvider(),ResourceLocation.withDefaultNamespace("d2_perk_actor"),
                DefaultVertexFormat.POSITION_TEX),s->shader=s);
    }
    private static float[] floats(DataInputStream in,int size)throws IOException{
        float[] result=new float[size];
        for(int i=0;i<size;i++){
            result[i]=in.readFloat();
        }
        return result;
    }
    @Override protected Prepared prepare(ResourceManager manager,ProfilerFiller profiler){
        var layers=new ArrayList<Layer>();
        var images=new HashMap<String,NativeImage>();
        try(var in=new DataInputStream(new BufferedInputStream(manager.open(file("native_skills/perk_actors/actors.bin"))))){
            if(in.readInt()!=0x54465832)throw new IOException("Unknown trait mesh version");
            int count=in.readInt();
            if(count<=0||count>256)throw new IOException("Invalid layer count");
            for(int i=0;i<count;i++){
                String name=in.readUTF();
                int mode=in.readInt();
                if(mode<0||mode>12)throw new IOException("Bad trait layer "+name);
                String[] refs={in.readUTF(),in.readUTF(),in.readUTF(),in.readUTF()};
                Track track=Track.read(in,name);
                if(mode>=7&&track==null)throw new IOException("Missing track "+name);
                for(String ref:refs){
                    if(ref.isEmpty()||images.containsKey(ref))continue;
                    try(var stream=manager.open(file(ref))){images.put(ref,NativeImage.read(stream));}
                }
                float[] color=floats(in,6);
                int n=in.readInt();
                if(n<=0||n>300000||n%3!=0)throw new IOException("Bad triangle count");
                layers.add(new Layer(name,mode,refs,track,color,floats(in,n*5)));
            }
            return new Prepared(layers,images);
        }catch(IOException|RuntimeException e){
            images.values().forEach(NativeImage::close);
            throw new IllegalStateException("Trait actor index",e);
        }
    }
    @Override protected void apply(Prepared prepared,ResourceManager manager,ProfilerFiller profiler){
        Assets next=new Assets();
        try{
            for(var entry:prepared.images.entrySet())next.textures.put(entry.getKey(),new DynamicTexture(entry.getValue()));
            for(var layer:prepared.layers){
                if((layer.mode==10||layer.mode==11)&&next.scene==0){
                    var scene=Minecraft.getInstance().getMainRenderTarget();
                    next.resize(scene.width,scene.height);
                }
                float[] v=layer.vertices;
                try(var memory=new ByteBufferBuilder(v.length*4)){
                    var b=new BufferBuilder(memory,VertexFormat.Mode.TRIANGLES,DefaultVertexFormat.POSITION_TEX);
                    for(int i=0;i<v.length;i+=5)b.addVertex(v[i],v[i+1],v[i+2]).setUv(v[i+3],v[i+4]);
                    var mesh=new VertexBuffer(VertexBuffer.Usage.STATIC);
                    if(layer.track!=null)next.add(layer.track);
                    next.layers.put(layer.name,new Draw(new Layer(layer.name,layer.mode,layer.refs,layer.track,layer.color,null),
                            mesh,new int[]{next.texture(layer.refs[0]),next.texture(layer.refs[1]),next.texture(layer.refs[2]),next.texture(layer.refs[3])}));
                    mesh.bind();
                    mesh.upload(b.buildOrThrow());
                }
            }
        }catch(RuntimeException|Error e){
            prepared.images.forEach((k,v)->{if(!next.textures.containsKey(k))v.close();});
            next.close();throw e;
        }finally{VertexBuffer.unbind();}
        Assets old=assets;assets=next;old.close();
    }

    private static ClientLevel world;
    private static final Map<Long,ServerTraitEffect> seeking=new HashMap<>();
    private static final List<ServerTraitEffect> pulses=new ArrayList<>();
    static void beginFrame(){
        worldChanged();
        if(assets.scene!=0){
            var scene=Minecraft.getInstance().getMainRenderTarget();
            assets.resize(scene.width,scene.height);
        }
    }
    static void worldChanged(){
        var current=Minecraft.getInstance().level;
        if(current!=world){world=current;seeking.clear();pulses.clear();}
    }
    static void bloom(StasisCrystalEntity block,int travel){
        long end=block.level().getGameTime()-block.age();
        receive(new ServerTraitEffect(Phase.BLOOM,block.getId(),block.linkOrigin(),block.position().add(0,.08,0),end-travel,end));
    }
    public static void receive(ServerTraitEffect p){
        worldChanged();
        if(world==null)return;
        switch(p.phase()){
            case SUMMON_BURST -> MiniScreebRenderer.burst(p);
            case HATCH -> {
                seeking.put(p.id(),p);
                pulses.add(new ServerTraitEffect(Phase.HATCH,p.id(),p.from(),p.to(),p.start(),p.start()+6));
            }
            case MOVE -> seeking.put(p.id(),p);
            case STOP -> seeking.remove(p.id());
            case IMPACT -> {seeking.remove(p.id());pulses.add(p);}
            default -> pulses.add(p);
        }
    }
    private static Matrix4f at(RenderLevelStageEvent e,Vec3 pos){
        var d=pos.subtract(e.getCamera().getPosition());
        return new Matrix4f(e.getModelViewMatrix()).translate((float)d.x,(float)d.y,(float)d.z);
    }
    private static Matrix4f oriented(RenderLevelStageEvent e,ServerTraitEffect p,float u){
        var d=p.to().subtract(p.from());
        return at(e,p.from().lerp(p.to(),u)).rotateY((float)Math.atan2(d.x,d.z))
                .rotateX((float)-Math.atan2(d.y,d.horizontalDistance()));
    }
    private static void draw(RenderLevelStageEvent e,String name,Matrix4f view,float age,float alpha){
        Draw d=assets.layers.get(name);
        if(d==null)return;
        var k=d.layer.color;
        for(int i=0;i<d.textures.length;i++)RenderSystem.setShaderTexture(i,d.textures[i]);
        if(d.layer.mode==10||d.layer.mode==11)RenderSystem.setShaderTexture(3,assets.background());
        shader.safeGetUniform("Tint").set(k[0],k[1],k[2]);
        shader.safeGetUniform("Tint2").set(k[3],k[4],k[5]);
        shader.safeGetUniform("State").set((float)d.layer.mode,age,alpha);
        d.mesh.bind();
        d.mesh.drawWithShader(view,e.getProjectionMatrix(),shader);
        d.draws++;
    }
    private static float sample(float[] values,int i,float t){
        return values[i]+(values[i+8]-values[i])*t;
    }
    private static void animated(RenderLevelStageEvent e,ServerTraitEffect p,float age){
        var tracks=assets.tracks.get(p.phase());
        if(tracks==null)return;
        int seed=Long.hashCode(p.id()*31+p.start())^p.to().hashCode();
        for(var track:tracks){
            var values=track.samples[Math.floorMod(seed,track.samples.length)];
            float t=age-track.delay;
            if(t<0||t>=values[0])continue;
            float frame=t/values[0]*(track.frames-1);
            int base=Math.min(track.frames-2,(int)frame),i=1+8*base;
            float u=frame-base;
            float alpha=sample(values,i+3,u);
            if(alpha<=0)continue;
            var transform=at(e,p.to());
            if(p.phase()==Phase.BLOOM_ORIGIN)transform.rotateX(-(float)Math.PI/2);
            else transform.rotate(e.getCamera().rotation());
            transform.scale(sample(values,i,u),sample(values,i+1,u),sample(values,i+2,u));
            shader.safeGetUniform("Motion").set(sample(values,i+4,u),sample(values,i+5,u),
                    sample(values,i+6,u),sample(values,i+7,u));
            int mode=assets.layers.get(track.name).layer.mode;
            if(mode==11)transform.rotateZ(sample(values,i+5,u));
            if(mode==8||mode==9)RenderSystem.blendFunc(com.mojang.blaze3d.platform.GlStateManager.SourceFactor.SRC_ALPHA,
                    com.mojang.blaze3d.platform.GlStateManager.DestFactor.ONE);
            try{draw(e,track.name,transform,t,Math.min(1,alpha));}
            finally{RenderSystem.defaultBlendFunc();}
        }
    }
    private static void pulse(RenderLevelStageEvent e,ServerTraitEffect p,float age){
        animated(e,p,age);
        if(age>=p.end()-p.start())return;
        float u=age/(p.end()-p.start());
        switch(p.phase()){
            case HATCH, IMPACT -> {
                boolean hit=p.phase()==Phase.IMPACT;
                var m=at(e,p.to()).scale((hit?1.1f:.42f)*(.25f+u));
                draw(e,"hatch",m,age,1-u);
                if(hit)draw(e,"impact",m,age,1-u);
            }
            case BLOOM -> {
                var m=oriented(e,p,u);
                draw(e,"ice0",m,age,1);
                draw(e,"ice1",m,age,1);
            }
            case FUSE -> {
                float k=1-(1-u)*(1-u);
                draw(e,"burst",oriented(e,p,k),age,1);
                draw(e,"trail",at(e,p.from().lerp(p.to(),k)).rotate(e.getCamera().rotation()).scale(.24f),age,1);
            }
            case FLASH -> {
                // MC distribution: seed once per event, not per render frame.
                float seed=(float)(p.start()%31);
                var shard=new Matrix4f();
                for(int i=0;i<5;i++){
                    var m=at(e,p.to()).rotateY(seed+i*2.399963f).rotateZ(.85f+i*.32f);
                    draw(e,"shards",shard.set(m).scale(.022f+.066f*u),age,1-u);
                    draw(e,"debris",m.translate(0,.16f+u*1.4f,0).rotateX(age+i),age,1-u);
                }
            }
            default -> {}
        }
    }
    static void render(RenderLevelStageEvent event){
        if(world==null||seeking.isEmpty()&&pulses.isEmpty())return;
        assets.captured=false;
        long now=world.getGameTime();
        float partial=event.getPartialTick().getGameTimeDeltaPartialTick(false);
        seeking.values().removeIf(p->now>=p.end());
        pulses.removeIf(p->now>=Math.max(p.end(),p.start()+assets.ticks[p.phase().ordinal()]));
        if(shader==null||seeking.isEmpty()&&pulses.isEmpty())return;
        int tex2=RenderSystem.getShaderTexture(2),tex3=RenderSystem.getShaderTexture(3);
        int tex=RenderSystem.getShaderTexture(0),tex1=RenderSystem.getShaderTexture(1);
        RenderSystem.enableDepthTest();RenderSystem.disableCull();
        RenderSystem.enableBlend();RenderSystem.defaultBlendFunc();
        try{
            RenderSystem.depthMask(true);
            for(var p:seeking.values()){
                float dt=now-p.start()+partial;
                draw(event,"threadling",oriented(event,p,Math.clamp(dt,0,1)),(now%400)+partial,1);
            }
            RenderSystem.depthMask(false);
            for(var p:seeking.values()){
                float dt=now-p.start()+partial;
                draw(event,"shell",oriented(event,p,Math.clamp(dt,0,1)),(now%400)+partial,1);
            }
            for(var p:pulses)if(now>=p.start())pulse(event,p,now-p.start()+partial);
        }finally{
            VertexBuffer.unbind();
            RenderSystem.depthMask(true);RenderSystem.enableCull();RenderSystem.disableBlend();
            RenderSystem.setShaderTexture(0,tex);RenderSystem.setShaderTexture(1,tex1);
            RenderSystem.setShaderTexture(2,tex2);RenderSystem.setShaderTexture(3,tex3);
        }
    }
}
