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

/** Original shield five-vector ribbon. MC owns the actual history/frame and
 * cancellation; the source owns point lifetime/curves, width and PS equations.
 * This independent admission never enables legacy authored skill effects. */
@EventBusSubscriber(modid=Destiny2Mod.MODID,value=Dist.CLIENT)
public final class NativeShieldThrowTrailEffect {
    private static final Vec3 RIGHT=new Vec3(1,0,0),UP=new Vec3(0,1,0);
    private static final long HASH=4220332374L;
    private static final ResourceLocation PROFILE=ResourceLocation.fromNamespaceAndPath(Destiny2Mod.MODID,
        "native_skills/vfx/shield_throw_source_ribbon.json");
    public static final class Profile {
        public int schema;public long inventory_hash;
        public String source_version,particle,program,material;
        public float lifetime_seconds,half_width,angle_start,angle_span;
        private transient double startCos,endCos;
        public Map<String,NativeParticleUniforms.Expression> point_expressions;
    }
    private record Point(Vec3 position,double birth,double distance,Vec3 width) {}
    private record Sample(Point point,float age,float[] color,float opacity,float fade,float visibility) {}
    private static final class Trail {final Deque<Point> points=new ArrayDeque<>();long tick=Long.MIN_VALUE;double distance;}
    /** After actual vertex submission, for opt-in QA only. */
    public record Draw(int entityId,String particle,String program,String material,int points,int segments,
        float lifetimeSeconds,int depthTexture,long frame) {}
    private static final Map<GuardianSkillProjectileEntity,Trail> TRAILS=new IdentityHashMap<>();
    private static ByteBufferBuilder memory;
    private static MultiBufferSource.BufferSource buffers;
    private static ShaderInstance shader;
    private static Profile profile;
    private static Object world;
    private static final SceneDepth DEPTH=new SceneDepth();
    private static long submitted,frames;
    private static int active;
    private static final RenderStateShard.TransparencyStateShard PREMULTIPLIED=new RenderStateShard.TransparencyStateShard(
        "source_skill_shield_ribbon_premultiplied",()->{
            RenderSystem.enableBlend();RenderSystem.blendFuncSeparate(GlStateManager.SourceFactor.ONE,
                GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA,GlStateManager.SourceFactor.ONE,
                GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA);
        },()->{RenderSystem.disableBlend();RenderSystem.defaultBlendFunc();});
    private static final RenderType TYPE=RenderType.create("source_skill_shield_ribbon",DefaultVertexFormat.POSITION_TEX,
        VertexFormat.Mode.QUADS,4096,false,true,RenderType.CompositeState.builder()
            .setShaderState(new RenderStateShard.ShaderStateShard(()->shader))
            .setTransparencyState(PREMULTIPLIED).setCullState(RenderStateShard.NO_CULL)
            .setDepthTestState(RenderStateShard.LEQUAL_DEPTH_TEST).setWriteMaskState(RenderStateShard.COLOR_WRITE)
            .setOutputState(RenderStateShard.MAIN_TARGET).createCompositeState(false));
    @EventBusSubscriber(modid=Destiny2Mod.MODID,value=Dist.CLIENT,bus=EventBusSubscriber.Bus.MOD)
    public static final class Registration {
        @SubscribeEvent public static void resources(RegisterClientReloadListenersEvent event){
            event.registerReloadListener(new SimplePreparableReloadListener<Profile>(){
                @Override protected Profile prepare(ResourceManager manager,ProfilerFiller profiler){
                    return NativeShieldThrowTrailEffect.prepare(manager);
                }
                @Override protected void apply(Profile prepared,ResourceManager manager,ProfilerFiller profiler){
                    clear();DEPTH.close();profile=prepared;
                }
            });
        }
        @SubscribeEvent public static void shaders(RegisterShadersEvent event)throws IOException {
            if(memory!=null)memory.close();
            memory=new ByteBufferBuilder(4096);
            buffers=MultiBufferSource.immediate(memory);
            shader=null;
            event.registerShader(new ShaderInstance(event.getResourceProvider(),
                ResourceLocation.withDefaultNamespace("d2_skill_shield_ribbon"),DefaultVertexFormat.POSITION_TEX),s->shader=s);
        }
    }
    private static void clear(){TRAILS.clear();active=0;submitted=frames=0;world=null;}
    private static void changed(){
        var mc=Minecraft.getInstance();
        if(world!=mc.level){clear();DEPTH.close();world=mc.level;}
    }
    private static Profile prepare(ResourceManager manager){
        var resource=manager.getResource(PROFILE);if(resource.isEmpty())return null;
        try(var reader=resource.get().openAsReader()){
            var p=new Gson().fromJson(reader,Profile.class);
            p.startCos=Math.cos(p.angle_start*.0174532942);
            p.endCos=Math.cos((p.angle_start+p.angle_span)*.0174532942);
            return p;
        }catch(Exception error){Destiny2Mod.LOGGER.error("Original shield ribbon rejected; no substitute",error);return null;}
    }
    private static boolean admitted(GuardianSkillProjectileEntity p){return !p.isRemoved()&&!p.isResting()&&p.inventoryHash()==HASH;}
    @SubscribeEvent public static void logout(ClientPlayerNetworkEvent.LoggingOut event){clear();DEPTH.close();}
    @SubscribeEvent public static void tick(ClientTickEvent.Post event){
        changed();var p=profile;var mc=Minecraft.getInstance();if(p==null||mc.level==null)return;
        if(MeshShaders.isIrisShaderPackInUse()){TRAILS.clear();active=0;return;}
        TRAILS.keySet().removeIf(e->e.level()!=mc.level||!admitted(e));
        long tick=mc.level.getGameTime();double seconds=(tick-1)/20.;
        for(var entity:com.atlanticpho.destiny2mod.client.RenderSubjects.of(mc.level).skills())if(entity instanceof GuardianSkillProjectileEntity projectile&&admitted(projectile)){
            var trail=TRAILS.computeIfAbsent(projectile,k->new Trail());
            if(trail.tick==tick)continue;trail.tick=tick;
            // getPosition(0) is the same previous-tick endpoint used by MC's
            // interpolated head. No current-tick point lies ahead of that head.
            Vec3 position=projectile.getPosition(0),width=width(projectile.getDeltaMovement());
            var last=trail.points.peekLast();
            if(last!=null){double step=last.position.distanceTo(position);if(step>8){trail.points.clear();trail.distance=0;}else trail.distance+=step;}
            trail.points.addLast(new Point(position,seconds,trail.distance,width));
            while(!trail.points.isEmpty()&&(seconds-trail.points.getFirst().birth>=p.lifetime_seconds||trail.points.size()>128))trail.points.removeFirst();
        }
        active=TRAILS.size();
    }
    private static Vec3 width(Vec3 velocity){
        var axis=velocity.normalize();var up=UP;var projected=up.subtract(axis.scale(up.dot(axis)));
        return projected.lengthSqr()>1e-8?projected.normalize():RIGHT;
    }
    private static Sample sample(Point point,double now,Vec3 tangent,Vec3 eye,Profile p){
        float age=(float)Math.clamp((now-point.birth)/p.lifetime_seconds,0,1);
        var inputs=Map.of("normalized_age",age,"emitter_strength",1f);
        float[] color=NativeParticleUniforms.evaluate(p.point_expressions.get("color"),age,inputs);
        float opacity=NativeParticleUniforms.evaluate(p.point_expressions.get("opacity"),age,inputs)[0];
        float fade=NativeParticleUniforms.evaluate(p.point_expressions.get("color_fade"),age,inputs)[0];
        var view=eye.subtract(point.position);double distance=view.length();
        double start=p.startCos,end=p.endCos;
        double angular=distance<1e-8?0:Math.clamp((Math.abs(tangent.dot(view.scale(1/distance)))-start)/(end-start),0,1);
        double sourceDistance=NativeSkillMetric.sourceUnits(distance);
        float visibility=age>.999000013f?0:(float)(angular*Math.clamp(Math.min(10000-sourceDistance,sourceDistance*.666666985-.666666985),0,1));
        if(!finite(color)||!Float.isFinite(opacity)||!Float.isFinite(fade))throw new IllegalArgumentException("Nonfinite original ribbon point");
        return new Sample(point,age,color,opacity,fade,visibility);
    }
    @SubscribeEvent public static void render(RenderLevelStageEvent event){
        if(event.getStage()!=RenderLevelStageEvent.Stage.AFTER_LEVEL)return;
        changed();var mc=Minecraft.getInstance();var p=profile;if(mc.level==null||shader==null||p==null||TRAILS.isEmpty())return;
        if(MeshShaders.isIrisShaderPackInUse())return;
        float partial=event.getPartialTick().getGameTimeDeltaPartialTick(false);double now=(mc.level.getGameTime()-1+partial)/20.;
        var eye=event.getCamera().getPosition();frames++;
        int depthTexture=0;
        shader.safeGetUniform("InverseSceneProjection").set(new Matrix4f(event.getProjectionMatrix()).invert());
        shader.safeGetUniform("ScreenSize").set((float)mc.getMainRenderTarget().width,(float)mc.getMainRenderTarget().height);
        shader.safeGetUniform("SourceUnitsPerBlock").set(NativeSkillMetric.SOURCE_UNITS_PER_BLOCK);
        var savedProjection=new Matrix4f(RenderSystem.getProjectionMatrix());var sorting=RenderSystem.getVertexSorting();
        var mv=RenderSystem.getModelViewStack();mv.pushMatrix().identity().mul(event.getModelViewMatrix());RenderSystem.applyModelViewMatrix();
        RenderSystem.setProjectionMatrix(new Matrix4f(event.getProjectionMatrix()),VertexSorting.DISTANCE_TO_ORIGIN);
        var pose=new PoseStack();
        try{
            var points=new ArrayList<Point>();var samples=new ArrayList<Sample>();
            var iterator=TRAILS.entrySet().iterator();
            while(iterator.hasNext()){
                var entry=iterator.next();var projectile=entry.getKey();var trail=entry.getValue();
                if(!admitted(projectile)){iterator.remove();continue;}
                if(projectile.isInvisible()||projectile.distanceToSqr(eye)>96*96)continue;
                points.clear();for(var point:trail.points)if(now>=point.birth&&now-point.birth<p.lifetime_seconds)points.add(point);
                var head=projectile.getPosition(partial);var last=points.isEmpty()?null:points.getLast();
                if(last!=null&&head.distanceToSqr(last.position)>1e-12)points.add(new Point(head,now,last.distance+head.distanceTo(last.position),width(projectile.getDeltaMovement())));
                if(points.size()<2)continue;
                samples.clear();
                for(int i=0;i<points.size();i++){
                    var point=points.get(i);var direction=i+1<points.size()?points.get(i+1).position.subtract(point.position):point.position.subtract(points.get(i-1).position);
                    // Source's degenerate-tangent fallback is +X.
                    direction=NativeSkillMetric.sourceUnits(direction.length())>9.99999975e-6?direction.normalize():RIGHT;
                    samples.add(sample(point,now,direction,eye,p));
                }
                for(int i=0;i<samples.size()-1;i++){
                    var a=samples.get(i);var b=samples.get(i+1);if(a.point.position.distanceToSqr(b.point.position)<1e-12)continue;
                    if(depthTexture==0){
                        depthTexture=DEPTH.capture();
                        shader.setSampler("SceneDepth",depthTexture);
                    }
                    shader.safeGetUniform("SourceColorA").set(a.color[0],a.color[1],a.color[2]);shader.safeGetUniform("SourceColorB").set(b.color[0],b.color[1],b.color[2]);
                    shader.safeGetUniform("SourceAlphaAB").set(a.opacity,b.opacity);shader.safeGetUniform("SourceColorFadeAB").set(a.fade,b.fade);
                    shader.safeGetUniform("SourceLengthAB").set((float)NativeSkillMetric.sourceUnits(a.point.distance),(float)NativeSkillMetric.sourceUnits(b.point.distance));shader.safeGetUniform("SourceVsAlphaAB").set(a.visibility,b.visibility);

                    var out=buffers.getBuffer(TYPE);var aw=a.point.width.scale(NativeSkillMetric.blocks(p.half_width));var bw=b.point.width.scale(NativeSkillMetric.blocks(p.half_width));
                    vertex(out,pose,a.point.position.subtract(aw).subtract(eye),0,0);vertex(out,pose,a.point.position.add(aw).subtract(eye),1,0);
                    vertex(out,pose,b.point.position.add(bw).subtract(eye),1,1);vertex(out,pose,b.point.position.subtract(bw).subtract(eye),0,1);
                    buffers.endBatch(TYPE);submitted++;
                }

            }
            active=TRAILS.size();
        }finally{mv.popMatrix();RenderSystem.applyModelViewMatrix();RenderSystem.setProjectionMatrix(savedProjection,sorting);}
    }
    private static void vertex(VertexConsumer out,PoseStack pose,Vec3 point,float across,float fraction){out.addVertex(pose.last(),(float)point.x,(float)point.y,(float)point.z).setUv(across,fraction);}
    private static boolean finite(float[] values){for(float v:values)if(!Float.isFinite(v))return false;return true;}
    public static Map<String,Long> snapshot(){changed();long points=0;for(var trail:TRAILS.values())points+=trail.points.size();return Map.of("active_projectiles",(long)TRAILS.size(),"history_points",points,"submitted_segments",submitted,"bundle_admitted",profile==null?0L:1L);}
    private NativeShieldThrowTrailEffect(){}
}
