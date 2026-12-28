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

/** One source-owned shield layer, attached to an actual server projectile.
 * MC supplies its frame, visibility and clock. This is neither an original
 * emitter scheduler nor admission of the old authored skill renderers. */
@EventBusSubscriber(modid=Destiny2Mod.MODID,value=Dist.CLIENT)
public final class NativeShieldThrowEffect {
    private static final long HASH=4220332374L;
    private static final ResourceLocation PROFILE=ResourceLocation.fromNamespaceAndPath(Destiny2Mod.MODID,
        "native_skills/vfx/shield_throw_source_layer.json");
    public static final class Profile {
        public int schema;public String source_version,particle,program,material;
        public long inventory_hash;public float angle_start,angle_span;
        private transient double startCos,endCos;
        public Map<String,NativeParticleUniforms.Expression> uniform_expressions;
        public NativeMuzzleFlash.Texture[] textures;
        private transient NativeMipTexture.Sampler[] samplers;
        private transient ResourceLocation[] samplerLocations;
    }
    /** Observer runs after a real draw submission, never determines gameplay. */
    public record Draw(int entityId,long inventoryHash,String particle,String program,String material,
        long frame,float size,float alpha,int submittedVertices) {}
    private static ShaderInstance shader;
    private static Profile profile;
    private static Object world;
    private static long frame,submitted,visibleFrames;
    private static int active;
    private static DrawResources drawResources;
    /** Explicitly built by shader registration, never by metadata or first draw. */
    private static final class DrawResources implements AutoCloseable {
        final ByteBufferBuilder memory=new ByteBufferBuilder(4096);
        final MultiBufferSource.BufferSource buffers=MultiBufferSource.immediate(memory);
        final RenderType type;
        DrawResources(){
            var blend=new RenderStateShard.TransparencyStateShard("source_skill_shield_premultiplied",()->{
                RenderSystem.enableBlend();RenderSystem.blendFuncSeparate(GlStateManager.SourceFactor.ONE,
                    GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA,GlStateManager.SourceFactor.ONE,
                    GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA);
            },()->{RenderSystem.disableBlend();RenderSystem.defaultBlendFunc();});
            type=RenderType.create("source_skill_shield",DefaultVertexFormat.POSITION_TEX,
                VertexFormat.Mode.QUADS,4096,false,true,RenderType.CompositeState.builder()
                    .setShaderState(new RenderStateShard.ShaderStateShard(()->shader))
                    .setTransparencyState(blend).setCullState(RenderStateShard.NO_CULL)
                    .setDepthTestState(RenderStateShard.LEQUAL_DEPTH_TEST).setWriteMaskState(RenderStateShard.COLOR_WRITE)
                    .setOutputState(RenderStateShard.MAIN_TARGET).createCompositeState(false));
        }
        @Override public void close(){memory.close();}
    }
    @EventBusSubscriber(modid=Destiny2Mod.MODID,value=Dist.CLIENT,bus=EventBusSubscriber.Bus.MOD)
    public static final class Registration {
        @SubscribeEvent public static void resources(RegisterClientReloadListenersEvent event){
            event.registerReloadListener(new SimplePreparableReloadListener<Profile>() {
                @Override protected Profile prepare(ResourceManager manager,ProfilerFiller profiler){return NativeShieldThrowEffect.prepare(manager);}
                @Override protected void apply(Profile prepared,ResourceManager manager,ProfilerFiller profiler){NativeShieldThrowEffect.resources(prepared);}
            });
        }
        @SubscribeEvent public static void shaders(RegisterShadersEvent event)throws IOException {
            var next=new DrawResources();if(drawResources!=null)drawResources.close();drawResources=next;
            clear();shader=null;
            event.registerShader(new ShaderInstance(event.getResourceProvider(),
                ResourceLocation.withDefaultNamespace("d2_skill_shield_source"),DefaultVertexFormat.POSITION_TEX),s->shader=s);
        }
    }
    private static void clear(){active=0;submitted=visibleFrames=frame=0;world=null;}
    private static void changed(){
        var mc=Minecraft.getInstance();
        if(world!=mc.level){clear();world=mc.level;}
    }
    static void resources(Profile prepared){clear();profile=prepared;}
    static boolean needsMips(long inventoryHash){return inventoryHash==HASH&&profile!=null&&profile.samplers.length!=0;}
    static void mipReads(long inventoryHash,Consumer<NativeMipTexture.Sampler> read){
        if(inventoryHash==HASH&&profile!=null)for(var sampler:profile.samplers)read.accept(sampler);
    }
    static Profile prepare(ResourceManager manager){
        var resource=manager.getResource(PROFILE);
        if(resource.isEmpty())return null;
        try(var reader=resource.get().openAsReader()){
            var p=new Gson().fromJson(reader,Profile.class);
            p.startCos=Math.cos(p.angle_start*.0174532942);
            p.endCos=Math.cos((p.angle_start+p.angle_span)*.0174532942);
            p.samplers=new NativeMipTexture.Sampler[p.textures.length];p.samplerLocations=new ResourceLocation[p.textures.length];
            for(int i=0;i<p.textures.length;i++){
                p.samplers[i]=NativeMuzzleFlash.sourceSampler(p.textures[i]);
                p.samplerLocations[i]=NativeMipTexture.location(p.samplers[i]);
            }
            return p;
        }catch(Exception error){Destiny2Mod.LOGGER.error("Original shield layer rejected; no substitute",error);return null;}
    }
    @SubscribeEvent public static void logout(ClientPlayerNetworkEvent.LoggingOut event){clear();}
    @SubscribeEvent public static void render(RenderLevelStageEvent event){
        if(event.getStage()!=RenderLevelStageEvent.Stage.AFTER_LEVEL)return;
        changed();active=0;var mc=Minecraft.getInstance();var drawing=drawResources;if(mc.level==null||shader==null||drawing==null)return;
        var p=profile;if(p==null)return;frame++;
        // The existing native world shader route is not supported under an Iris
        // pack. A missing compatible path draws nothing, never a custom fallback.
        if(MeshShaders.isIrisShaderPackInUse())return;
        var eye=event.getCamera().getPosition();float partial=event.getPartialTick().getGameTimeDeltaPartialTick(false);
        float clock=(float)(((mc.level.getGameTime()+partial)/20.)%28800.);
        Matrix4f savedProjection=null;VertexSorting sorting=null;
        var mv=RenderSystem.getModelViewStack();
        PoseStack pose=null;
        long before=submitted;
        try{
            for(var entity:com.atlanticpho.destiny2mod.client.RenderSubjects.of(mc.level).skills())if(entity instanceof GuardianSkillProjectileEntity projectile
                &&!projectile.isRemoved()&&!projectile.isInvisible()&&!projectile.isResting()&&projectile.inventoryHash()==HASH){
                active++;Vec3 center=projectile.getPosition(partial),toEye=eye.subtract(center);
                double distance=toEye.length();if(distance<1e-6||distance>96)continue;
                var velocity=projectile.getDeltaMovement();if(velocity.lengthSqr()<1e-10)continue;
                Vec3 axis=velocity.normalize(),side=axis.cross(toEye).normalize();
                if(side.lengthSqr()<1e-10)continue;
                double sourceDistance=NativeSkillMetric.sourceUnits(distance);
                double near=Math.clamp(Math.min(10000-sourceDistance,sourceDistance*.25-1),0,1);
                float alpha=(float)(near*Math.clamp((Math.abs(axis.dot(toEye.scale(1/distance)))-p.startCos)/(p.endCos-p.startCos),0,1));
                if(alpha<1e-6)continue;
                if(pose==null){
                    var noise0=NativeMuzzleFlash.residentTexture(p.samplerLocations[0]);
                    var noise1=NativeMuzzleFlash.residentTexture(p.samplerLocations[1]);
                    if(noise0==null||noise1==null)return;
                    shader.setSampler("NativeNoise0",noise0.getId());shader.setSampler("NativeNoise1",noise1.getId());
                    pose=new PoseStack();sorting=RenderSystem.getVertexSorting();
                    savedProjection=new Matrix4f(RenderSystem.getProjectionMatrix());
                    mv.pushMatrix().identity().mul(event.getModelViewMatrix());RenderSystem.applyModelViewMatrix();
                    RenderSystem.setProjectionMatrix(new Matrix4f(event.getProjectionMatrix()),VertexSorting.DISTANCE_TO_ORIGIN);
                }
                var inputs=Map.of("clock_seconds",clock,"speed_blocks_per_second",(float)NativeSkillMetric.sourceUnits(velocity.length()*20));
                float sourceSize=NativeParticleUniforms.evaluate(p.uniform_expressions.get("size"),clock,inputs)[0];
                float size=NativeSkillMetric.blocks(sourceSize);
                float[] cb10=NativeParticleUniforms.evaluate(p.uniform_expressions.get("cb10"),clock,inputs);
                float[] cb11=NativeParticleUniforms.evaluate(p.uniform_expressions.get("cb11"),clock,inputs);
                if(!Float.isFinite(sourceSize)||sourceSize<=0||sourceSize>16||!finite(cb10)||!finite(cb11))continue;
                shader.safeGetUniform("SourceCb10").set(cb10[0],cb10[1],cb10[2],cb10[3]);
                shader.safeGetUniform("SourceCb11").set(cb11[0],cb11[1],cb11[2],cb11[3]);

                shader.safeGetUniform("SourceOpacity").set(alpha);

                var out=drawing.buffers.getBuffer(drawing.type);
                // Source vertex order 0,1,3,2 converts the native triangle strip
                // to a quad while preserving its swapped 1:4 corners and UVs.
                vertex(out,pose,center.add(axis.scale(.25*size)).subtract(side.scale(size)).subtract(eye),0,0);
                vertex(out,pose,center.subtract(axis.scale(.25*size)).subtract(side.scale(size)).subtract(eye),0,1);
                vertex(out,pose,center.subtract(axis.scale(.25*size)).add(side.scale(size)).subtract(eye),1,1);
                vertex(out,pose,center.add(axis.scale(.25*size)).add(side.scale(size)).subtract(eye),1,0);
                drawing.buffers.endBatch(drawing.type);submitted++;

            }
        }finally{
            if(before!=submitted)visibleFrames++;
            if(savedProjection!=null){mv.popMatrix();RenderSystem.applyModelViewMatrix();RenderSystem.setProjectionMatrix(savedProjection,sorting);}
        }
    }
    private static void vertex(VertexConsumer out,PoseStack pose,Vec3 point,float u,float v){
        out.addVertex(pose.last(),(float)point.x,(float)point.y,(float)point.z).setUv(u,v);
    }
    private static boolean finite(float[] value){for(float lane:value)if(!Float.isFinite(lane))return false;return true;}
    public static Map<String,Long> snapshot(){changed();return Map.of("active_projectiles",(long)active,
        "submitted_source_quads",submitted,"visible_submission_frames",visibleFrames,"bundle_admitted",profile==null?0L:1L);}
    private NativeShieldThrowEffect(){}
}
