package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.api.item.IGun;
import com.atlanticpho.destiny2mod.component.ModDataComponents;
import com.atlanticpho.destiny2mod.network.ServerNaniteEffect;
import com.atlanticpho.destiny2mod.network.ServerBlight;
import com.atlanticpho.destiny2mod.network.ServerPelletImpact;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.RegisterShadersEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import java.io.IOException;
import java.util.*;
import java.util.function.Consumer;

/** Source sprite materials. The world locations and events belong to MC.
 * Remnant positions are read from the synchronized roll, never a second timer. */
public final class NativePerkParticles {
    private NativePerkParticles(){}
    static final class Variant {
        float seconds;
        float[][] curve;
    }
    /** The source flash has no seed-dependent tracks. Each segment contains
     * a normalized start time and four coefficients in absolute age space. */
    static final class Flash {
        float seconds,bias,minRadius,maxRadius,minGain,maxGain;
        float[][] radius,intensity,gain;
        private static float evaluate(float[][] pieces,float u){
            int i=pieces.length-1;
            while(i>0&&u<pieces[i][0])i--;
            float[] p=pieces[i];
            return Math.clamp((p[1]*u+p[2])*(u*u)+(p[3]*u+p[4]),0f,1f);
        }
        void sample(float age,float[] out){
            float u=Math.clamp(age/seconds,0f,1f);
            out[0]=minRadius+(maxRadius-minRadius)*evaluate(radius,u);
            out[1]=0;
            out[2]=bias*u;
            out[3]=evaluate(intensity,u);
            out[4]=minGain+(maxGain-minGain)*evaluate(gain,u);
        }
    }
    static final class Layer {
        Flash flash;
        PerkBlastShell shell;
        PerkBurstMotion motion;
        String surface,mesh;
        String[] blocks;
        int[] maskFormats;
        void prepareTextures(ResourceManager manager,Map<ResourceLocation,BlockTexture> decoded){
            int count=textures.length;
            samplers=new NativeMipTexture.Sampler[count];
            for(int i=0;i<count;i++){
                var input=textures[i];
                var sampler=prepareSampler(manager,input);
                samplers[i]=sampler;
                if(blocks==null||blocks[i]==null)continue;
                try{
                    samplers[i]=sampler.blockResource(manager,decoded,ResourceLocation.parse(blocks[i]),input.width,input.height,
                        maskFormats==null?0:maskFormats[i]);
                }catch(IOException error){throw new java.io.UncheckedIOException(error);}
            }
        }
        float[][] vertices;
        int[] indices;
        Variant[] variants;
        NativeMuzzleFlash.Texture[] textures;
        float[] tint,delta;
        transient NativeMipTexture.Sampler[] samplers;
        transient ResourceLocation base;
        transient RenderType type;
    }
    static final class Profile {
        int schema;
        String kind;
        Layer[] layers,relic,portal,flight,explosion;
        transient double flightSeconds,explosionSeconds;
        transient double[] burstDurations;
        NativeAreaEffect.Mesh area;
        transient PerkActor actor;
        transient boolean nanites,blight,pellets,beamContact,summon;
        float pool_delay;
        void prepare(ResourceManager manager){
            prepare(manager,new HashMap<>());
        }
        void prepare(ResourceManager manager,Map<ResourceLocation,BlockTexture> decoded){
            if(schema==1&&"area".equals(kind)&&area!=null&&layers.length==0){area.prepare(manager);return;}
            nanites="nanites".equals(kind);
            blight="blight".equals(kind);
            summon="summon".equals(kind);
            pellets="pellets".equals(kind);
            beamContact="beam_contact".equals(kind);
            if(relic!=null){
                for(var l:relic){
                    l.samplers=new NativeMipTexture.Sampler[l.textures.length];
                    for(int j=0;j<l.textures.length;j++)l.samplers[j]=prepareSampler(manager,l.textures[j]);
                }
                // Untextured G-buffer pass. Supply a bound unit for the common program.
                relic[0].samplers=relic[1].samplers;
            }
            if(blight){
                if(portal!=null){
                    portal[0].vertices=layers[1].vertices;
                    portal[0].indices=layers[1].indices;
                    portal[0].prepareTextures(manager,decoded);
                    portal[1].prepareTextures(manager,decoded);
                    if(flight!=null)for(var l:flight){
                        l.prepareTextures(manager,decoded);
                        for(var v:l.variants)flightSeconds=Math.max(flightSeconds,v.seconds);
                    }
                }
            }
            if(explosion!=null){
                burstDurations=new double[8];
                explosionSeconds=0;
                for(var layer:explosion){
                    if("detonation_motion".equals(layer.surface)&&layer.motion!=null){
                        try{layer.motion.prepare(manager,layer,decoded);}
                        catch(IOException error){throw new java.io.UncheckedIOException(error);}
                        explosionSeconds=Math.max(explosionSeconds,layer.motion.seconds);
                        continue;
                    }
                    if("detonation_shell".equals(layer.surface)&&layer.shell!=null&&layer.flash==null){
                        layer.shell.prepare(manager,layer,decoded);
                        explosionSeconds=Math.max(explosionSeconds,layer.shell.seconds);
                        continue;
                    }
                    layer.prepareTextures(manager,decoded);
                    explosionSeconds=Math.max(explosionSeconds,layer.flash.seconds);
                }
                for(var layer:explosion)for(int seed=0;seed<8;seed++){
                    double duration=layer.motion!=null?layer.motion.duration(seed):
                        layer.shell!=null?layer.shell.seconds:layer.flash.seconds;
                    burstDurations[seed]=Math.max(burstDurations[seed],duration);
                }
            }
            for(var l:layers){
                l.prepareTextures(manager,decoded);
            }
        }
    }
    static void mipReads(ResourceLocation id,Consumer<NativeMipTexture.Sampler> read){
        var profile=NativeWeaponEffectDefinitions.perk(id);
        if(profile!=null&&profile.actor!=null)profile.actor.collect(read);
        if(profile!=null&&profile.area!=null)for(var s:profile.area.samplers)read.accept(s);
        if(profile!=null&&profile.relic!=null)for(var l:profile.relic)if(l.textures.length>0)for(var s:l.samplers)read.accept(s);
        if(profile!=null&&profile.portal!=null)for(var l:profile.portal)for(var s:l.samplers)read.accept(s);
        if(profile!=null&&profile.flight!=null)for(var l:profile.flight)for(var s:l.samplers)read.accept(s);
        if(profile!=null&&profile.explosion!=null)for(var l:profile.explosion)for(var s:l.samplers)read.accept(s);
        if(profile!=null)for(var l:profile.layers)for(var s:l.samplers)read.accept(s);
    }
    static NativeMipTexture.Sampler prepareSampler(ResourceManager manager,NativeMuzzleFlash.Texture texture){
        return NativeMuzzleFlash.sourceSampler(texture);
    }
    private static ShaderInstance shader;
    static final RenderStateShard.TransparencyStateShard ADD=new RenderStateShard.TransparencyStateShard("source_perk_add",()->{
        RenderSystem.enableBlend();
        RenderSystem.blendFuncSeparate(GlStateManager.SourceFactor.ONE,GlStateManager.DestFactor.ONE,
            GlStateManager.SourceFactor.ZERO,GlStateManager.DestFactor.ONE);
    },()->{RenderSystem.disableBlend();RenderSystem.defaultBlendFunc();});
    private static final RenderStateShard.TransparencyStateShard FIELD=new RenderStateShard.TransparencyStateShard("source_blight",()->{
        RenderSystem.enableBlend();
        RenderSystem.blendFuncSeparate(GlStateManager.SourceFactor.ONE,GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA,
            GlStateManager.SourceFactor.ZERO,GlStateManager.DestFactor.ONE);
    },()->{RenderSystem.disableBlend();RenderSystem.defaultBlendFunc();});
    static void register(RegisterShadersEvent event)throws IOException{
        shader=null;
        NativeAreaEffect.register(event);
        PerkActorSurface.register(event);
        event.registerShader(new ShaderInstance(event.getResourceProvider(),ResourceLocation.withDefaultNamespace("d2_perk_sprite"),
            DefaultVertexFormat.POSITION_TEX_COLOR),s->shader=s);
    }
    private static final class Segment {
        final ServerNaniteEffect packet;
        long firstFrame=Long.MIN_VALUE;
        Segment(ServerNaniteEffect packet){this.packet=packet;}
    }
    private record Attached(ServerNaniteEffect packet,LivingEntity target){}
    private static final List<Segment> flights=new ArrayList<>();
    private static final Map<Integer,Attached> attached=new HashMap<>();
    private static net.minecraft.client.multiplayer.ClientLevel world;
    public static long flightDraws,attachedDraws,remnantDraws;
    private static final class Hit {
        final ServerPelletImpact packet;
        double start=Double.NaN;
        Hit(ServerPelletImpact packet){this.packet=packet;}
    }
    private static final List<Hit> impacts=new ArrayList<>();
    public static long contactDraws,contacts,beamDraws,poolMeshes,poolRims;
    /** Optional isolated-client observer. Production never reads the framebuffer. */
    public static void receive(ServerPelletImpact packet){
        worldChanged();
        if(world==null||!Double.isFinite(packet.point().lengthSqr())||packet.surface()<0||packet.surface()>3
                ||packet.variant()<0||packet.variant()>7)return;
        var p=NativeWeaponEffectDefinitions.perk(packet.gun());
        if(p==null||!(p.pellets||p.beamContact&&packet.surface()==0))return;
        WeaponResourcePreparation.requestEffects(packet.gun());
        // A server tick may cover the entire short slug response. Its visual
        // age starts at the first world pass, never in network dispatch.
        impacts.add(new Hit(packet));contacts++;
    }
    private static final Map<UUID,ServerBlight> blights=new LinkedHashMap<>();
    private static final Map<UUID,BlightSurface> surfaces=new HashMap<>();
    static void tickFields(){
        worldChanged();
        if(world==null)return;
        long now=world.getGameTime();
        MiniScreebRenderer.tick(now);
        for(var it=blights.values().iterator();it.hasNext();){
            var event=it.next();
            if(now>=event.end()){it.remove();surfaces.remove(event.identity());}
            else if(event.target()<0)surfaces.get(event.identity()).update(world);
        }
    }
    public static long groundDraws,infectionDraws;
    public static void receive(ServerBlight packet){
        worldChanged();
        if(world==null||!Double.isFinite(packet.point().lengthSqr()))return;
        if(packet.end()==0){
            blights.remove(packet.identity());
            surfaces.remove(packet.identity());
            return;
        }
        if(packet.end()<=world.getGameTime())return;
        Profile p=NativeWeaponEffectDefinitions.perk(packet.gun());
        if(p==null||!p.blight)return;
        WeaponResourcePreparation.requestEffects(packet.gun());
        blights.put(packet.identity(),packet);
        if(packet.target()<0){
            var surface=new BlightSurface(packet.point());
            surface.update(world);
            surfaces.put(packet.identity(),surface);
        }
    }
    static void worldChanged(){
        var level=Minecraft.getInstance().level;
        if(level!=world){world=level;flights.clear();attached.clear();blights.clear();surfaces.clear();MiniScreebRenderer.clear();impacts.clear();NativeAreaEffect.clear();}
    }
    public static void receive(ServerNaniteEffect packet){
        worldChanged();
        if(world==null||packet.stacks()<1||packet.stacks()>15||!Double.isFinite(packet.from().distanceToSqr(packet.to())))return;
        var p=NativeWeaponEffectDefinitions.perk(packet.gun());
        if(p==null||!p.nanites)return;
        WeaponResourcePreparation.requestEffects(packet.gun());
        if(packet.target()<0)flights.add(new Segment(packet));
        else if(world.getEntity(packet.target()) instanceof LivingEntity target)
            attached.put(packet.target(),new Attached(packet,target));
    }
    static boolean relic(ResourceLocation gun,org.joml.Matrix4f matrix,int first,int end,float time,float feedback){
        Profile profile=NativeWeaponEffectDefinitions.perk(gun);
        if(profile==null||profile.relic==null||shader==null)return false;
        var buffers=Minecraft.getInstance().renderBuffers().bufferSource();
        boolean rendered=false;
        for(int index=first;index<end;index++){
            Layer l=profile.relic[index];
            float alpha=index<5?1:1-feedback/(index==5?8:10);
            if(alpha<=0)continue;
            var type=bind(l,index+11);
            if(type==null){WeaponResourcePreparation.requestEffects(gun);continue;}
            shader.safeGetUniform("FieldTime").set(time);
            var v=buffers.getBuffer(type);
            for(int i:l.indices){
                float[] a=l.vertices[i];
                if(index==4||index==6){
                    float radius=(float)com.atlanticpho.destiny2mod.combat.SourceEffigyOrbCombat.FIELD_RADIUS;
                    v.addVertex(matrix,a[1]*radius,a[0]*radius,-a[2]*radius);
                }else v.addVertex(matrix,a[0],a[2]+(index>=3?.012f:0),-a[1]);
                v.setUv(a[3],a[4]).setColor(1f,1f,1f,alpha);
            }
            buffers.endBatch(type);rendered=true;
        }
        return rendered;
    }
    static RenderType fieldType(Layer layer,OverloadParticle p){
        var type=bind(layer,10);
        if(type!=null){
            shader.safeGetUniform("CageScroll").set(p.u(),p.v(),p.slowU(),p.slowV());
            shader.safeGetUniform("CageMask").set(p.warp(),p.mask(),p.cutoff(),p.gain());
            shader.safeGetUniform("CageColor").set(p.red(),p.green(),p.blue());
        }
        return type;
    }
    static RenderType overloadType(Layer layer,int mode,OverloadWork.Track track,float t,float age){
        var type=bind(layer,mode);
        if(type==null)return null;
        if(mode==23){
            int scene=NativeBeamEffects.refractionColor();
            if(scene<0)return null;
            shader.setSampler("SourceNoise",scene);
        }
        if(track!=null){
            shader.safeGetUniform("CageScroll").set(track.at(t,8),track.at(t,9),track.at(t,10),track.at(t,11));
            shader.safeGetUniform("CageMask").set(track.at(t,4),track.at(t,5),track.at(t,6),track.at(t,7));
        }
        shader.safeGetUniform("FieldTime").set(age);
        return type;
    }
    static RenderType bind(Layer l,int mode){
        var tex=NativeMipTexture.resident(l.samplers[0]);
        if(tex==null)return null;
        var palette=l.samplers.length>=2?NativeMuzzleFlash.residentTexture(NativeMipTexture.resident(l.samplers[1])):NativeMuzzleFlash.residentTexture(tex);
        var mask=l.samplers.length>=3?NativeMuzzleFlash.residentTexture(NativeMipTexture.resident(l.samplers[2])):palette;
        var noise=l.samplers.length==4?NativeMuzzleFlash.residentTexture(NativeMipTexture.resident(l.samplers[3])):palette;
        if(palette==null||mask==null||noise==null)return null;
        if(mode==35)shader.setSampler("BurstDetail",noise.getId());
        shader.setSampler("SourceNoise",noise.getId());
        shader.setSampler("SourcePalette",palette.getId());shader.setSampler("SourceShape",mask.getId());
        shader.safeGetUniform("Mode").set((float)mode);
        if(!tex.equals(l.base)){
            l.type=RenderType.create("native_perk_sprite",DefaultVertexFormat.POSITION_TEX_COLOR,l.indices!=null?VertexFormat.Mode.TRIANGLES:VertexFormat.Mode.QUADS,2048,false,false,
                RenderType.CompositeState.builder().setShaderState(new RenderStateShard.ShaderStateShard(()->shader))
                    .setTextureState(new RenderStateShard.TextureStateShard(tex,true,true)).setTransparencyState((mode>=3&&mode<=6||mode==10||mode==11||mode==23||mode==27||mode>=34&&mode<=36)?FIELD:ADD)
                    .setCullState(RenderStateShard.NO_CULL).setDepthTestState(RenderStateShard.LEQUAL_DEPTH_TEST)
                    .setWriteMaskState(RenderStateShard.COLOR_WRITE).setOutputState(RenderStateShard.MAIN_TARGET).createCompositeState(false));
            l.base=tex;
        }
        return l.type;
    }
    private record Sprite(Vec3 center,float width,float height,float phase,float intensity){}
    private static boolean batch(MultiBufferSource.BufferSource buffers,PoseStack pose,Layer layer,int mode,List<Sprite> sprites){
        if(sprites.isEmpty())return false;
        var type=bind(layer,mode);if(type==null)return false;
        var v=buffers.getBuffer(type);
        for(var sprite:sprites){
            var p=sprite.center;
            pose.pushPose();pose.translate(p.x,p.y,p.z);
            pose.mulPose(Minecraft.getInstance().gameRenderer.getMainCamera().rotation());
            var mat=pose.last().pose();
            float w=sprite.width,h=sprite.height,t=sprite.phase;
            float r=layer.tint[0]+layer.delta[0]*t,g=layer.tint[1]+layer.delta[1]*t,b=layer.tint[2]+layer.delta[2]*t;
            v.addVertex(mat,-w,-h,0).setUv(0,1).setColor(r,g,b,sprite.intensity);
            v.addVertex(mat,w,-h,0).setUv(1,1).setColor(r,g,b,sprite.intensity);
            v.addVertex(mat,w,h,0).setUv(1,0).setColor(r,g,b,sprite.intensity);
            v.addVertex(mat,-w,h,0).setUv(0,0).setColor(r,g,b,sprite.intensity);
            pose.popPose();
        }
        buffers.endBatch(type);return true;
    }
    private static void drawContacts(PoseStack pose,MultiBufferSource.BufferSource buffers,long tick,float partial){
        // A pellet spreads independently. Submit a single batch per surface and material.
        Map<Layer,List<Hit>> groups=new LinkedHashMap<>();
        for(var it=impacts.iterator();it.hasNext();){
            Hit h=it.next();var e=h.packet;
            var p=NativeWeaponEffectDefinitions.perk(e.gun());
            if(p==null||!(p.pellets||p.beamContact&&e.surface()==0)){it.remove();continue;}
            Layer l=p.layers[e.surface()];
            if(Double.isNaN(h.start))h.start=tick+(double)partial;
            if(tick-h.start+partial>=20*l.variants[e.variant()].seconds){it.remove();continue;}
            groups.computeIfAbsent(l,k->new ArrayList<>()).add(h);
        }
        float[] sample=new float[8];
        for(var group:groups.entrySet()){
            var l=group.getKey();
            boolean beam="beam".equals(l.surface);
            var type=bind(l,beam?7:group.getValue().getFirst().packet.surface()==3?6:5);
            if(type==null)continue;
            var v=buffers.getBuffer(type);
            for(var hit:group.getValue()){
                var e=hit.packet;var t=l.variants[e.variant()];
                float knot=(float)Math.clamp((tick-hit.start+partial)/(20*t.seconds),0,1)*31;
                int a=Math.min((int)knot,30);
                for(int i=0;i<8;i++)sample[i]=net.minecraft.util.Mth.lerp(knot-a,t.curve[a][i],t.curve[a+1][i]);
                float size=sample[0],height=beam?sample[4]:size,tile=Math.min(2,(int)(3*sample[6]));
                float opacity=beam?sample[5]/80:(sample[5]+sample[4])*.25f;
                if(beam)beamDraws++;
                pose.pushPose();var point=e.point();pose.translate(point.x,point.y,point.z);
                pose.mulPose(Minecraft.getInstance().gameRenderer.getMainCamera().rotation());
                pose.mulPose(com.mojang.math.Axis.ZP.rotation(sample[7]));
                for(int i=0;i<4;i++){
                    int x=i==1||i==2?1:0,y=i>1?1:0;
                    v.addVertex(pose.last().pose(),(2*x-1)*size,(2*y-1)*height,0)
                        .setUv((x+tile)*.5f,(1-y)*.5f+tile*.25f)
                        .setColor(sample[1],sample[2],sample[3],Math.clamp(opacity,0,1));
                }
                pose.popPose();contactDraws++;
            }
            buffers.endBatch(type);
        }
    }
    // The original portal/taken_pool group opens after 0.5 s. Its
    // single-birth tracks end independently of the MC damage volume.
    private static final float[] poolFrame=new float[8];
    private static final float[] auxFrame=new float[22];
    public static long shellDraws,secondaryDraws,flightBirthDraws;
    static void sample(Variant track,float age,float[] out){
        float u=31*Math.clamp(age/track.seconds,0,1);
        int k=Math.min(30,(int)u);
        for(int i=0;i<out.length;i++)out[i]=net.minecraft.util.Mth.lerp(u-k,track.curve[k][i],track.curve[k+1][i]);
    }
    private static void drawAuxPortal(PoseStack pose,MultiBufferSource.BufferSource buffers,Profile profile,ServerBlight e,int variant,float age){
        if(profile.portal==null)return;
        for(Layer layer:profile.portal){
            Variant track=layer.variants[variant];
            if(age>=track.seconds)continue;
            boolean mesh=layer.indices!=null;
            var type=bind(layer,mesh?28:29);
            if(type==null)continue;
            float[] f=auxFrame;
            sample(track,age,f);
            shader.safeGetUniform("FieldTime").set(age);
            shader.safeGetUniform("CageScroll").set(f[6],f[7],f[8],f[9]);
            shader.safeGetUniform("CageMask").set(f[14],f[15],f[16],f[17]);
            shader.safeGetUniform("CageColor").set(f[18],f[19],f[20]);
            var v=buffers.getBuffer(type);
            pose.pushPose();
            Vec3 at=e.point();pose.translate(at.x,at.y,at.z);
            if(mesh){
                // Work 1 and work 6 bind the same source topology. Their age,
                // transform, material and fade are independent.
                pose.mulPose(com.mojang.math.Axis.YP.rotation(f[13]*net.minecraft.util.Mth.TWO_PI));
                float radius=(float)com.atlanticpho.destiny2mod.perk.RollWorld.POOL_RADIUS;
                for(int index:layer.indices){
                    var p=layer.vertices[index];
                    v.addVertex(pose.last().pose(),p[0]*radius,p[2]*f[0],-p[1]*radius)
                        .setUv(p[3],p[4]).setColor(f[3],f[4],f[5],1f);
                }
                shellDraws++;
            }else{
                pose.translate(0,f[2],0);
                pose.mulPose(Minecraft.getInstance().gameRenderer.getMainCamera().rotation());
                pose.mulPose(com.mojang.math.Axis.ZP.rotation(f[13]));
                for(int i=0;i<4;i++){
                    int x=i==1||i==2?1:0,y=i>1?1:0;
                    v.addVertex(pose.last().pose(),(2*x-1)*f[0],(2*y-1)*f[1],0)
                        .setUv(x,y).setColor(f[3],f[4],f[5],Math.clamp(f[15],0,1));
                }
                secondaryDraws++;
            }
            pose.popPose();
            buffers.endBatch(type);
        }
    }
    static void drawFlightBirth(PoseStack pose,VertexConsumer out,Variant track,Vec3 p,float elapsed){
        sample(track,elapsed,poolFrame);
        float width=poolFrame[0];
        pose.pushPose();
        pose.translate(p.x,p.y,p.z);
        pose.mulPose(Minecraft.getInstance().gameRenderer.getMainCamera().rotation());
        pose.mulPose(com.mojang.math.Axis.ZP.rotation(poolFrame[2]));
        for(int i=0;i<4;i++){
            int x=i==1||i==2?1:0,y=i>1?1:0;
            out.addVertex(pose.last().pose(),(2*x-1)*width,(2*y-1)*width,0)
                .setUv(x,y).setColor(Math.clamp(elapsed/track.seconds,0,1),Math.clamp(poolFrame[3],0,1),
                    Math.clamp(poolFrame[4],0,1),Math.clamp(poolFrame[1]*.25f,0,1));
        }
        pose.popPose();flightBirthDraws++;
    }
    private static void drawPortal(PoseStack pose,MultiBufferSource.BufferSource buffers,Profile profile,ServerBlight e,float age){
        int variant=e.identity().hashCode()&7;
        drawAuxPortal(pose,buffers,profile,e,variant,age);
        for(int i=1;i<profile.layers.length;i++){
            Layer l=profile.layers[i];
            Variant track=l.variants[variant];
            if(age>=track.seconds)continue;
            float u=31*age/track.seconds;
            int k=Math.min(30,(int)u);
            for(int f=0;f<8;f++)poolFrame[f]=net.minecraft.util.Mth.lerp(u-k,track.curve[k][f],track.curve[k+1][f]);
            boolean rim=l.indices==null;
            var type=bind(l,rim?9:8);
            if(type==null)continue;
            shader.safeGetUniform("FieldTime").set(age);
            pose.pushPose();
            var at=e.point();pose.translate(at.x,at.y,at.z);
            var out=buffers.getBuffer(type);
            float r=poolFrame[1],g=poolFrame[2],b=poolFrame[3];
            if(rim){
                pose.mulPose(Minecraft.getInstance().gameRenderer.getMainCamera().rotation());
                float size=poolFrame[0];
                for(int corner=0;corner<4;corner++){
                    int x=corner==1||corner==2?1:0,y=corner>1?1:0;
                    out.addVertex(pose.last().pose(),(2*x-1)*size,(2*y-1)*size*.5f,0).setUv(x,y)
                        .setColor(r,g,b,Math.clamp(poolFrame[4]*poolFrame[5],0,1));
                }
                poolRims++;
            }else{
                pose.mulPose(com.mojang.math.Axis.YP.rotation(poolFrame[5]));
                // Z-up source mesh. Map its unit footprint to the actual pool.
                float radius=(float)com.atlanticpho.destiny2mod.perk.RollWorld.POOL_RADIUS;
                var matrix=pose.last().pose();
                for(int index:l.indices){
                    float[] v=l.vertices[index];
                    out.addVertex(matrix,v[0]*radius,v[2]*radius,-v[1]*radius).setUv(v[3],v[4]).setColor(r,g,b,poolFrame[0]);
                }
                poolMeshes++;
            }
            pose.popPose();buffers.endBatch(type);
        }
    }
    private static void drawBlights(PoseStack pose,MultiBufferSource.BufferSource buffers,long tick,float partial){
        if(blights.isEmpty())return;
        for(var it=blights.values().iterator();it.hasNext();){
            var e=it.next();
            if(tick>=e.end()){it.remove();surfaces.remove(e.identity());continue;}
            var profile=NativeWeaponEffectDefinitions.perk(e.gun());
            if(profile==null||!profile.blight)continue;
            boolean floor=e.target()<0;
            Vec3 center=e.point();
            float size=(float)com.atlanticpho.destiny2mod.perk.RollWorld.POOL_RADIUS;
            if(!floor){
                var target=world.getEntity(e.target());
                // Tracking may lag the effect packet, including on chunk re-entry.
                if(target==null||!target.isAlive()||!e.identity().equals(target.getUUID()))continue;
                center=target.getPosition(partial).add(0,target.getBbHeight()*.5,0);
                // Project onto the visible surface instead of burying the
                // entire distortion mask inside the victim's opaque geometry.
                var view=Minecraft.getInstance().gameRenderer.getMainCamera().getPosition().subtract(center);
                center=center.add(view.normalize().scale(Math.min(target.getBbWidth()*.58,view.length()*.5)));
                size=Math.max(target.getBbWidth(),target.getBbHeight()*.54f);
            }
            int duration=floor?com.atlanticpho.destiny2mod.perk.RollWorld.BLIGHT_POOL_TICKS:
                com.atlanticpho.destiny2mod.perk.RollWorld.INFECTION_TICKS;
            float seconds=Math.max(0,(tick-e.end()+duration+partial)*.05f);
            if(floor&&surfaces.get(e.identity()).empty())continue;
            Layer layer=profile.layers[0];
            var type=bind(layer,floor?3:4);
            if(type!=null){
                shader.safeGetUniform("FieldTime").set(seconds);
                float fade=Math.clamp((e.end()-tick-partial)/com.atlanticpho.destiny2mod.perk.RollWorld.BLIGHT_PERIOD,0,1);
                pose.pushPose();pose.translate(center.x,center.y,center.z);
                if(!floor)pose.mulPose(Minecraft.getInstance().gameRenderer.getMainCamera().rotation());
                var v=buffers.getBuffer(type);
                var matrix=pose.last().pose();
                if(floor)surfaces.get(e.identity()).draw(v,matrix,layer.tint,fade);
                else for(int i=0;i<4;i++){
                    int x=i==1||i==2?1:0,y=i>1?1:0;
                    v.addVertex(matrix,(x*2-1)*size,(y*2-1)*size,0).setUv(x,y)
                        .setColor(layer.tint[0]*.5f,layer.tint[1]*.5f,layer.tint[2]*.5f,fade);
                }
                pose.popPose();buffers.endBatch(type);
                if(floor)groundDraws++;else infectionDraws++;
            }
            // Each pass checks its own residency. A pending floor image
            // does not suppress independently resident portal layers.
            if(floor&&seconds>=profile.pool_delay)
                drawPortal(pose,buffers,profile,e,seconds-profile.pool_delay);
        }
    }
    static void render(RenderLevelStageEvent event,PoseStack pose){
        worldChanged();
        var mc=Minecraft.getInstance();
        if(shader==null||world==null||mc.player==null)return;
        NativeAreaEffect.render(event,pose);
        long tick=world.getGameTime();
        float partial=event.getPartialTick().getGameTimeDeltaPartialTick(false);
        var buffers=mc.renderBuffers().bufferSource();
        if(!impacts.isEmpty())drawContacts(pose,buffers,tick,partial);
        drawBlights(pose,buffers,tick,partial);
        NativeProjectileEffects.drawSecondary(pose,buffers,(tick+(double)partial)/20.);
        MiniScreebRenderer.finish(pose,buffers,shader,tick,partial);
        SourceEffigyOrbRenderer.fields(event,pose,buffers,partial);
        if(!flights.isEmpty()||!attached.isEmpty()){
            // One interpolation interval for each actual, already clipped simulation step.
            // Packet dispatch precedes ClientLevel.tick. Begin interpolation on the first
            // presented tick, then retire this single simulation step at its boundary.
            flights.removeIf(s->s.firstFrame!=Long.MIN_VALUE&&tick!=s.firstFrame);
            attached.values().removeIf(a->!a.target.isAlive()||a.target.isRemoved()||a.packet.end()<=tick);
            class Group { final List<Sprite> sprites=new ArrayList<>();int flights,attached; }
            Map<Profile,Group> groups=new LinkedHashMap<>();
            for(var segment:flights){
                segment.firstFrame=tick;
                var f=segment.packet;
                var p=NativeWeaponEffectDefinitions.perk(f.gun());if(p==null||!p.nanites)continue;
                var group=groups.computeIfAbsent(p,k->new Group());
                group.flights++;
                group.sprites.add(new Sprite(f.from().lerp(f.to(),partial),.245f,.14f,partial,1));
            }
            for(var attachment:attached.values()){
                var a=attachment.packet;
                var p=NativeWeaponEffectDefinitions.perk(a.gun());if(p==null||!p.nanites)continue;
                var group=groups.computeIfAbsent(p,k->new Group());
                if(a.stacks()>0)group.attached++;
                var list=group.sprites;
                var target=attachment.target;
                Vec3 at=target.getPosition(partial);
                for(int i=0;i<a.stacks();i++){
                    double angle=i*2.399963229728653+(tick%120+partial)*Math.PI/60;
                    double radius=target.getBbWidth()*.62;
                    var point=at.add(Math.cos(angle)*radius,target.getBbHeight()*(.25+.13*(i%5)),Math.sin(angle)*radius);
                    list.add(new Sprite(point,.18f,.109f,(float)(.5+.5*Math.cos(angle)),.92f));
                }
            }
            for(var entry:groups.entrySet()){
                var layer=entry.getKey().layers[0];
                var group=entry.getValue();
                if(batch(buffers,pose,layer,0,group.sprites)){
                    flightDraws+=group.flights;attachedDraws+=group.attached;
                }
            }
        }
        var stack=mc.player.getMainHandItem();
        var state=stack.get(ModDataComponents.PERK_ACTIVE.get());
        if(state==null||!state.contains("batch_remnants"))return;
        var gun=IGun.getIGunOrNull(stack);if(gun==null)return;
        var p=NativeWeaponEffectDefinitions.perk(gun.getGunId(stack));if(p==null||p.summon||p.nanites||p.blight||p.pellets||p.beamContact||p.area!=null)return;
        var drops=state.getList("batch_remnants",net.minecraft.nbt.Tag.TAG_COMPOUND);
        var glow=new ArrayList<Sprite>();var glint=new ArrayList<Sprite>();
        var dimension=world.dimension().location().toString();
        for(int i=0;i<drops.size();i++){
            var drop=drops.getCompound(i);
            if(drop.getLong("end")<=tick||!dimension.equals(drop.getString("world")))continue;
            double x=drop.getDouble("x"),y=drop.getDouble("y"),z=drop.getDouble("z");
            if(!Double.isFinite(x+y+z))continue;
            float phase=(float)((tick-drop.getLong("birth"))%40+partial)/40f;
            float pulse=(float)(.5-.5*Math.cos(phase*2*Math.PI));
            var center=new Vec3(x,y,z);
            glow.add(new Sprite(center,.36f,.36f,pulse,.93f));
            glint.add(new Sprite(center,.24f,.12f,pulse,1));
        }
        boolean first=batch(buffers,pose,p.layers[0],1,glow);
        boolean second=batch(buffers,pose,p.layers[1],2,glint);
        if(first&&second)remnantDraws+=glow.size();
    }
}
