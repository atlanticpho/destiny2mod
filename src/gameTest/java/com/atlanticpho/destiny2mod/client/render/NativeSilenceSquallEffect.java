package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.atlanticpho.destiny2mod.ability.NativeSkillMetric;
import com.atlanticpho.destiny2mod.entity.GuardianSkillProjectileEntity;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.*;
import java.io.IOException;
import java.util.*;
import java.util.function.Consumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.*;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimplePreparableReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.*;
import org.joml.Matrix4f;
import org.joml.Vector3f;

/** Two original same-skill layers. One birth per actual MC projectile is an
 * explicit MC attachment, not evidence of native first/second sickle dispatch.
 * No independent effect clock, repeated births or authored visual fallback. */
@EventBusSubscriber(modid=Destiny2Mod.MODID,value=Dist.CLIENT)
public final class NativeSilenceSquallEffect {
    private static final long HASH=2625980631L;
    private static final String VERSION="245048.26.10.05.2202.v500_live.main";
    public static final class Sample {public float normalized_age,age_seconds;public float[][] render_vectors;}
    public static final class Variant {public int mc_birth_seed;public float lifetime_seconds;public Sample[] samples;}
    public static final class Profile {
        public int schema;public long inventory_hash;public String source_version,particle,program,material,program_sha256,pixel_sha256,vertex_sha256;
        public float lifetime_seconds,half_size;public Variant[] variants;public Map<String,NativeParticleUniforms.Expression> point_expressions;
        public NativeMuzzleFlash.Texture[] textures;
        private transient NativeMipTexture.Sampler[] samplers;
        private transient ResourceLocation[] samplerLocations;
    }
    public record Draw(int entityId,String particle,String material,float ageSeconds,float lifetimeSeconds,
        float halfSize,float opacity,int depthTexture,long birthGameTime) {}
    public static Consumer<Draw> drawProbe;
    private static ShaderInstance smokeShader,radialShader;
    private static Profile smoke,radial;
    private static Object world;
    private static long smokeDraws,radialDraws;
    private static int active;
    private static DrawResources drawResources;
    /** The shader generation owns its render types, CPU batch and scene-depth
     * adapter. CPU metadata preparation does not initialize the renderer. */
    private static final class DrawResources implements AutoCloseable {
        final NativeSkillSceneDepth depth=new NativeSkillSceneDepth();
        final ByteBufferBuilder memory=new ByteBufferBuilder(4096);
        final MultiBufferSource.BufferSource buffers=MultiBufferSource.immediate(memory);
        final RenderType smokeType,radialType;
        DrawResources(){
            var blend=new RenderStateShard.TransparencyStateShard("source_silence_premultiplied",()->{
                RenderSystem.enableBlend();RenderSystem.blendFuncSeparate(GlStateManager.SourceFactor.ONE,
                    GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA,GlStateManager.SourceFactor.ONE,
                    GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA);
            },()->{RenderSystem.disableBlend();RenderSystem.defaultBlendFunc();});
            smokeType=type("source_silence_smoke",()->smokeShader,blend);
            radialType=type("source_silence_radial",()->radialShader,blend);
        }
        private static RenderType type(String name,java.util.function.Supplier<ShaderInstance> shader,
                                       RenderStateShard.TransparencyStateShard blend){
            return RenderType.create(name,DefaultVertexFormat.POSITION_TEX,VertexFormat.Mode.QUADS,4096,false,true,
                RenderType.CompositeState.builder().setShaderState(new RenderStateShard.ShaderStateShard(shader))
                    .setTransparencyState(blend).setCullState(RenderStateShard.NO_CULL)
                    .setDepthTestState(RenderStateShard.LEQUAL_DEPTH_TEST).setWriteMaskState(RenderStateShard.COLOR_WRITE)
                    .setOutputState(RenderStateShard.MAIN_TARGET).createCompositeState(false));
        }
        @Override public void close(){try{depth.close();}finally{memory.close();}}
    }
    private static void clearDepth(){var drawing=drawResources;if(drawing!=null)drawing.depth.close();}
    @EventBusSubscriber(modid=Destiny2Mod.MODID,value=Dist.CLIENT,bus=EventBusSubscriber.Bus.MOD)
    public static final class Registration {
        @SubscribeEvent public static void resources(RegisterClientReloadListenersEvent event){
            if(!Boolean.getBoolean("destiny2mod.nativeSkillMetricExtraHarness"))return;
            event.registerReloadListener(new SimplePreparableReloadListener<Definition>() {
                @Override protected Definition prepare(ResourceManager manager,ProfilerFiller profiler){return NativeSilenceSquallEffect.prepare(manager);}
                @Override protected void apply(Definition prepared,ResourceManager manager,ProfilerFiller profiler){NativeSilenceSquallEffect.resources(prepared);}
            });
        }
        @SubscribeEvent public static void shaders(RegisterShadersEvent e)throws IOException{
            if(!Boolean.getBoolean("destiny2mod.nativeSkillMetricExtraHarness"))return;
            var next=new DrawResources();if(drawResources!=null)drawResources.close();drawResources=next;
            reset();smokeShader=radialShader=null;
            e.registerShader(new ShaderInstance(e.getResourceProvider(),ResourceLocation.withDefaultNamespace("d2_skill_silence_smoke"),DefaultVertexFormat.POSITION_TEX),s->smokeShader=s);
            e.registerShader(new ShaderInstance(e.getResourceProvider(),ResourceLocation.withDefaultNamespace("d2_skill_silence_radial"),DefaultVertexFormat.POSITION_TEX),s->radialShader=s);
        }
    }
    private static void reset(){active=0;smokeDraws=radialDraws=0;world=null;}
    private static void changed(){
        var mc=Minecraft.getInstance();if(world!=mc.level){reset();world=mc.level;clearDepth();}
    }
    @SubscribeEvent public static void logout(ClientPlayerNetworkEvent.LoggingOut e){reset();clearDepth();}
    private static Profile read(ResourceManager manager,String name)throws IOException{
        var id=ResourceLocation.fromNamespaceAndPath(Destiny2Mod.MODID,"native_skills/vfx/"+name+".json");
        try(var reader=manager.getResourceOrThrow(id).openAsReader()){
            var p=new Gson().fromJson(reader,Profile.class);
            if(p.schema!=1||p.inventory_hash!=HASH||!VERSION.equals(p.source_version))throw new IllegalArgumentException("Unadmitted original Silence/Squall layer");return p;
        }
    }
    record Definition(Profile smoke,Profile radial){}
    static void resources(Definition prepared){reset();clearDepth();smoke=prepared.smoke;radial=prepared.radial;}
    static void mipReads(long inventoryHash,Consumer<NativeMipTexture.Sampler> read){
        if(inventoryHash==HASH&&smoke!=null)for(var sampler:smoke.samplers)read.accept(sampler);
    }
    static Definition prepare(ResourceManager manager){
        try{
            var s=read(manager,"silence_source_smoke");var r=read(manager,"silence_source_radial");
            if(!"80C31E9E".equals(s.particle)||!"80C31E99".equals(s.program)||!"80C31E9B".equals(s.material)
                ||!"ba17cde3522620984e67cc38ed390906398d591de6679f2c7f5013c8ac1f8362".equals(s.program_sha256)
                ||!"24a1e8b159d0556e3ae5d21b324a856f7fd42028f7c0bb6ae63f329f55b811fb".equals(s.pixel_sha256)
                ||!"55bf296f7dd9c3cf3f3563441850b438bed9b9c889ded94a9aa2a10e91b7d17d".equals(s.vertex_sha256)
                ||s.variants==null||s.variants.length!=8||s.textures==null||s.textures.length!=3)throw new IllegalArgumentException("Missing original smoke stream/textures");
            for(var variant:s.variants){
                if(!Float.isFinite(variant.lifetime_seconds)||variant.lifetime_seconds<=0||variant.lifetime_seconds>2||variant.samples==null||variant.samples.length!=64)throw new IllegalArgumentException("Invalid GPU stream lifetime");
                float last=-1;
                for(var sample:variant.samples){
                    if(!Float.isFinite(sample.normalized_age)||sample.normalized_age<=last||sample.render_vectors==null||sample.render_vectors.length!=10)throw new IllegalArgumentException("Invalid GPU stream age/ABI");
                    for(var vector:sample.render_vectors){if(vector.length!=4)throw new IllegalArgumentException("Invalid source float4");for(float v:vector)if(!Float.isFinite(v))throw new IllegalArgumentException("Nonfinite source stream");}
                    last=sample.normalized_age;
                }
            }
            for(var texture:s.textures){
                
                for(var mip:texture.mips){var id=ResourceLocation.parse(mip.texture);
                    if(!id.getNamespace().equals(Destiny2Mod.MODID)||!id.getPath().startsWith("native_skills/vfx/")
                        ||manager.getResource(ResourceLocation.fromNamespaceAndPath(id.getNamespace(),"textures/"+id.getPath()+".png")).isEmpty())throw new IllegalArgumentException("Missing original smoke mip");
                }
            }
            s.samplers=new NativeMipTexture.Sampler[s.textures.length];s.samplerLocations=new ResourceLocation[s.textures.length];
            for(int i=0;i<s.textures.length;i++){
                s.samplers[i]=NativeMuzzleFlash.sourceSampler(s.textures[i]);s.samplerLocations[i]=NativeMipTexture.location(s.samplers[i]);
            }
            if(!"80C31EB2".equals(r.particle)||!"80C31EAC".equals(r.program)||!"80C31EB1".equals(r.material)
                ||!"2f047481747a31ca25d76c69a8d769dd0f09d18f4ff0db7c7881154b50847eb4".equals(r.program_sha256)
                ||!"b33cd9a8e303a30110d8ab4e5a5559a27f0229c0102b3c2722b33526e6622e4a".equals(r.pixel_sha256)
                ||!"dfd6dbb228b9961dac44e4825c39c0fae6dbfa3017fd783851d3c0c1e66075c6".equals(r.vertex_sha256)
                ||r.lifetime_seconds!=6f||r.half_size!=.5f||r.point_expressions==null)throw new IllegalArgumentException("Invalid original radial profile");
            return new Definition(s,r);
        }catch(Exception error){Destiny2Mod.LOGGER.error("Original Silence/Squall source rejected; no substitute",error);return new Definition(null,null);}
    }
    private static float[][] stream(Variant variant,float age){
        float index=Math.clamp(age/variant.lifetime_seconds,0,1)*(variant.samples.length-1);
        int a=(int)index,b=Math.min(a+1,variant.samples.length-1);float t=index-a;var out=new float[10][4];
        for(int i=0;i<10;i++)for(int j=0;j<4;j++)out[i][j]=variant.samples[a].render_vectors[i][j]*(1-t)+variant.samples[b].render_vectors[i][j]*t;
        // Original prepare uses a discrete threshold, not an animated ramp.
        out[7][2]=out[3][3]>=.354999989f?1f:5f;
        return out;
    }
    @SubscribeEvent public static void render(RenderLevelStageEvent event){
        if(!Boolean.getBoolean("destiny2mod.nativeSkillMetricExtraHarness"))return;
        if(event.getStage()!=RenderLevelStageEvent.Stage.AFTER_LEVEL)return;
        changed();active=0;var mc=Minecraft.getInstance();var drawing=drawResources;
        if(mc.level==null||smoke==null||radial==null||smokeShader==null||radialShader==null||drawing==null||MeshShaders.isIrisShaderPackInUse())return;
        var projectiles=new ArrayList<GuardianSkillProjectileEntity>();
        for(var entity:mc.level.entitiesForRendering())if(entity instanceof GuardianSkillProjectileEntity p&&!p.isRemoved()&&!p.isInvisible()&&!p.isResting()&&p.inventoryHash()==HASH&&p.birthGameTime()>=0)projectiles.add(p);
        active=projectiles.size();if(projectiles.isEmpty())return;
        var color=NativeMuzzleFlash.residentTexture(smoke.samplerLocations[0]);
        var atlas=NativeMuzzleFlash.residentTexture(smoke.samplerLocations[1]);
        var warp=NativeMuzzleFlash.residentTexture(smoke.samplerLocations[2]);
        boolean smokeResident=color!=null&&atlas!=null&&warp!=null;
        float partial=event.getPartialTick().getGameTimeDeltaPartialTick(false);var eye=event.getCamera().getPosition();int depth=drawing.depth.capture();
        var savedProjection=new Matrix4f(RenderSystem.getProjectionMatrix());var sorting=RenderSystem.getVertexSorting();
        var mv=RenderSystem.getModelViewStack();mv.pushMatrix().identity().mul(event.getModelViewMatrix());RenderSystem.applyModelViewMatrix();
        RenderSystem.setProjectionMatrix(new Matrix4f(event.getProjectionMatrix()),VertexSorting.DISTANCE_TO_ORIGIN);
        int previousLightmap=RenderSystem.getShaderTexture(2);mc.gameRenderer.lightTexture().turnOnLightLayer();int lightmap=RenderSystem.getShaderTexture(2);
        var rotation=event.getCamera().rotation();var right=new Vector3f(1,0,0).rotate(rotation);var up=new Vector3f(0,1,0).rotate(rotation);var forward=new Vector3f(0,0,-1).rotate(rotation);
        try{
            for(var shader:List.of(smokeShader,radialShader)){
                shader.safeGetUniform("SourceUnitsPerBlock").set(NativeSkillMetric.SOURCE_UNITS_PER_BLOCK);
                shader.setSampler("SceneDepth",depth);shader.safeGetUniform("InverseSceneProjection").set(new Matrix4f(event.getProjectionMatrix()).invert());
                shader.safeGetUniform("ScreenSize").set((float)mc.getMainRenderTarget().width,(float)mc.getMainRenderTarget().height);
                shader.safeGetUniform("CameraRight").set(right);shader.safeGetUniform("CameraUp").set(up);shader.safeGetUniform("CameraForward").set(forward);
            }
            smokeShader.setSampler("SceneLightmap",lightmap);
            if(smokeResident){
                smokeShader.setSampler("NativeSilenceColor0",color.getId());smokeShader.setSampler("NativeSilenceAtlas1",atlas.getId());smokeShader.setSampler("NativeSilenceWarp2",warp.getId());
            }
            var pose=new PoseStack();
            for(var projectile:projectiles){
                var center=projectile.getPosition(partial);if(center.distanceToSqr(eye)>96*96)continue;
                float age=(float)((mc.level.getGameTime()+partial-projectile.birthGameTime())/20.);if(age<0)continue;
                // The emitter frame follows the actual MC velocity; local +X is
                // forward and local +Z is projected world up. No root180 fix.
                var x=projectile.getDeltaMovement().normalize();if(x.lengthSqr()<1e-8)x=new Vec3(1,0,0);
                var z=new Vec3(0,1,0).subtract(x.scale(x.y));if(z.lengthSqr()<1e-8)z=new Vec3(0,0,1);z=z.normalize();var y=z.cross(x).normalize();
                var frame=new Matrix4f().setColumn(0,new org.joml.Vector4f((float)x.x,(float)x.y,(float)x.z,0))
                    .setColumn(1,new org.joml.Vector4f((float)y.x,(float)y.y,(float)y.z,0)).setColumn(2,new org.joml.Vector4f((float)z.x,(float)z.y,(float)z.z,0));
                var variant=smoke.variants[Math.floorMod(projectile.getId(),smoke.variants.length)];
                if(smokeResident&&age<variant.lifetime_seconds){
                    var vectors=stream(variant,age);smokeShader.safeGetUniform("SourceFrame").set(frame);
                    for(int i=0;i<10;i++)smokeShader.safeGetUniform("P"+i).set(vectors[i][0],vectors[i][1],vectors[i][2],vectors[i][3]);
                    int light=LevelRenderer.getLightColor(mc.level,BlockPos.containing(center));smokeShader.safeGetUniform("SceneLightUv").set((LightTexture.block(light)+.5f)/16,(LightTexture.sky(light)+.5f)/16);
                    quad(drawing,drawing.smokeType,pose,center.subtract(eye));smokeDraws++;
                    var observer=drawProbe;if(observer!=null)observer.accept(new Draw(projectile.getId(),smoke.particle,smoke.material,age,variant.lifetime_seconds,vectors[7][0],vectors[7][1],depth,projectile.birthGameTime()));
                }
                if(age<radial.lifetime_seconds){
                    float normalized=age/radial.lifetime_seconds;float opacity=NativeParticleUniforms.evaluate(radial.point_expressions.get("opacity"),normalized,Map.of("normalized_age",normalized))[0];
                    radialShader.safeGetUniform("SourceAge").set(normalized);radialShader.safeGetUniform("SourceOpacity").set(opacity);
                    quad(drawing,drawing.radialType,pose,center.subtract(eye));radialDraws++;
                    var observer=drawProbe;if(observer!=null)observer.accept(new Draw(projectile.getId(),radial.particle,radial.material,age,radial.lifetime_seconds,radial.half_size,opacity,depth,projectile.birthGameTime()));
                }
            }
        }finally{RenderSystem.setShaderTexture(2,previousLightmap);mv.popMatrix();RenderSystem.applyModelViewMatrix();RenderSystem.setProjectionMatrix(savedProjection,sorting);}
    }
    private static void quad(DrawResources drawing,RenderType type,PoseStack pose,Vec3 center){
        var out=drawing.buffers.getBuffer(type);
        for(float[] uv:new float[][]{{0,0},{0,1},{1,1},{1,0}})out.addVertex(pose.last(),(float)center.x,(float)center.y,(float)center.z).setUv(uv[0],uv[1]);
        drawing.buffers.endBatch(type);
    }
    public static Map<String,Long> snapshot(){changed();return Map.of("active_projectiles",(long)active,"smoke_submissions",smokeDraws,"radial_submissions",radialDraws,"bundle_admitted",smoke==null?0L:1L);}
    private NativeSilenceSquallEffect(){}
}
