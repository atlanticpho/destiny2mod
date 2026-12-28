package com.atlanticpho.destiny2mod.client.mobility;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.atlanticpho.destiny2mod.client.ghost.*;
import com.atlanticpho.destiny2mod.ghost.GhostEntity;
import com.atlanticpho.destiny2mod.mobility.SparrowEntity;
import com.google.gson.Gson;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.*;
import org.joml.*;
import java.lang.Math;
import java.util.*;

/** D2 mesh/texture assets, with bounded MC phase clocks and attachment adapters.
 * World emission follows the post-resolve scene-depth path used by weapon VFX.
 */
@EventBusSubscriber(modid=Destiny2Mod.MODID,value=Dist.CLIENT)
public final class NativePresentationEffects {
    public static final class Part {float[][] positions,uv;int[][] triangles;}
    public static final class Assets {Part[] scan,transmat;}
    private static Assets assets;
    private static ShaderInstance shader;
    private static final Map<Integer,RenderType> TYPES=new HashMap<>();
    private record HeldAnchor(Vec3 position,long tick){}
    private static final Map<UUID,HeldAnchor> ANCHORS=new HashMap<>();
    private static final Matrix4f VIEW=new Matrix4f();
    private static final Matrix4f PROJECTION=new Matrix4f();
    private record HandEffect(UUID ghost,Vec3 position,float age,long tick){}
    private static HandEffect hand;
    private static Object world;
    static Matrix4f worldTransform(PoseStack pose){
        var inverse=com.atlanticpho.destiny2mod.client.animation.GuardianProjection.inverse(VIEW);if(inverse.isEmpty())return null;
        var cp=Minecraft.getInstance().gameRenderer.getMainCamera().getPosition();
        return new Matrix4f().translation((float)cp.x,(float)cp.y,(float)cp.z).mul(inverse.get()).mul(RenderSystem.getModelViewMatrix()).mul(pose.last().pose());
    }
    public static void captureHeld(GhostEntity ghost,PoseStack pose,GhostNativeAssets.Pose sample,float partial){
        var inverse=com.atlanticpho.destiny2mod.client.animation.GuardianProjection.inverse(VIEW);if(inverse.isEmpty())return;
        var core=sample.transforms()[4].getTranslation(new Vector3f());
        var p=new Matrix4f(inverse.get()).mul(RenderSystem.getModelViewMatrix()).mul(pose.last().pose()).transformPosition(new Vector3f(core.y,core.z,core.x));
        if(p.isFinite()){
            var position=new Vec3(p).add(Minecraft.getInstance().gameRenderer.getMainCamera().getPosition());
            ANCHORS.put(ghost.getUUID(),new HeldAnchor(position,ghost.level().getGameTime()));GhostTravel.capture(ghost,position,partial);
        }
    }
    public static void captureHand(GhostEntity ghost,PoseStack pose,GhostNativeAssets.Pose sample,float partial){
        var center=sample.transforms()[4].getTranslation(new Vector3f());
        var matrix=new Matrix4f(RenderSystem.getModelViewMatrix()).mul(pose.last().pose()).translate(center.y,center.z,center.x);
        var point=com.atlanticpho.destiny2mod.client.render.ProjectileMuzzleProjection.worldOffset(matrix,RenderSystem.getProjectionMatrix(),PROJECTION,VIEW);
        point.ifPresent(p->GhostTravel.capture(ghost,new Vec3(p).add(Minecraft.getInstance().gameRenderer.getMainCamera().getPosition()),partial));
    }
    public static long scanDraws,transmatDraws,exhaustDraws,visibleSamples;
    private static ResourceLocation texture(String id){return ResourceLocation.parse("destiny2mod:textures/mobility/native_vfx/"+id+".png");}
    @EventBusSubscriber(modid=Destiny2Mod.MODID,value=Dist.CLIENT,bus=EventBusSubscriber.Bus.MOD)
    public static final class Registration {
        @SubscribeEvent public static void resources(net.neoforged.neoforge.client.event.RegisterClientReloadListenersEvent event){
            event.registerReloadListener(new net.minecraft.server.packs.resources.SimplePreparableReloadListener<Assets>(){
                @Override protected Assets prepare(net.minecraft.server.packs.resources.ResourceManager manager,net.minecraft.util.profiling.ProfilerFiller profiler){
                    try(var reader=manager.getResourceOrThrow(ResourceLocation.parse("destiny2mod:mobility/native_vfx.json")).openAsReader()){
                        return new Gson().fromJson(reader,Assets.class);
                    }catch(java.io.IOException e){throw new java.io.UncheckedIOException(e);}
                }
                @Override protected void apply(Assets value,net.minecraft.server.packs.resources.ResourceManager manager,net.minecraft.util.profiling.ProfilerFiller profiler){
                    assets=value;
                }
            });
        }
        @SubscribeEvent public static void register(RegisterShadersEvent event) throws java.io.IOException {
            TYPES.clear();
            event.registerShader(new ShaderInstance(event.getResourceProvider(),ResourceLocation.withDefaultNamespace("d2_exhaust"),DefaultVertexFormat.NEW_ENTITY),s->SparrowExhaust.shader=s);

            event.registerShader(new ShaderInstance(event.getResourceProvider(),ResourceLocation.withDefaultNamespace("d2_presentation"),DefaultVertexFormat.NEW_ENTITY),s->shader=s);
        }
    }
    private static RenderType type(int kind){return TYPES.computeIfAbsent(kind,k->{
        String[] ids=switch(k){case 1->new String[]{"80a68339","80d8a1c1","80d8a448"};case 3->new String[]{"80d897f2","80d897f2","80d897f2"};case 4->new String[]{"80d8a42a","80d8a369","80d89aee","80a68418"};default->new String[]{"80d897ef","80d897f3","80d897f2"};};
        var textures=RenderStateShard.MultiTextureStateShard.builder();for(String id:ids)textures.add(texture(id),false,false);
        return RenderType.create("destiny2_native_presentation_"+k,DefaultVertexFormat.NEW_ENTITY,VertexFormat.Mode.TRIANGLES,2048,false,false,
            RenderType.CompositeState.builder().setShaderState(new RenderStateShard.ShaderStateShard(()->shader)).setTextureState(textures.build())
                .setTransparencyState(RenderStateShard.ADDITIVE_TRANSPARENCY).setCullState(RenderStateShard.NO_CULL)
                .setWriteMaskState(RenderStateShard.COLOR_WRITE).createCompositeState(false));
    });}
    private static void mesh(PoseStack pose,MultiBufferSource.BufferSource buffers,Part[] mesh,int kind,float time,float opacity,float gain){
        if(shader==null||mesh==null||opacity<=0)return;
        var type=type(kind);var out=buffers.getBuffer(type);
        for(var part:mesh)for(var tri:part.triangles)for(int i:tri){var v=part.positions[i];var uv=part.uv[i];
            out.addVertex(pose.last(),v[0],v[1],v[2]).setColor(.12f,.68f,1f,Math.clamp(opacity,0,1)).setUv(uv[0],uv[1])
                .setOverlay(OverlayTexture.NO_OVERLAY).setLight(0xf000f0).setNormal(pose.last(),0,1,0);
        }
        shader.safeGetUniform("EffectKind").set(kind);shader.safeGetUniform("EffectTime").set(time);shader.safeGetUniform("Gain").set(gain);
        flush(buffers,type,kind,opacity);
    }
    static void flush(MultiBufferSource.BufferSource buffers,RenderType type,int kind,float opacity){
        buffers.endBatch(type);
        if(kind==1)transmatDraws++;else if(kind==2)exhaustDraws++;else scanDraws++;
    }
    private static float envelope(float age,float duration){if(age<0||age>=duration)return 0;return (float)Math.sin(Math.PI*age/duration);}
    /** Source camera-facing directional quad (80CF144A VS); only its endpoints come from MC. */
    private static void beam(PoseStack pose,MultiBufferSource.BufferSource buffers,Vec3 from,Vec3 to,Vec3 camera,float time){
        var axis=to.subtract(from);var side=axis.cross(camera.subtract(from));if(side.lengthSqr()<1e-8)return;side=side.normalize().scale(.16);
        var p=new Part();p.positions=new float[4][];var points=new Vec3[]{side,side.scale(-1),axis.subtract(side.scale(2)),axis.add(side.scale(2))};
        for(int i=0;i<4;i++)p.positions[i]=new float[]{(float)points[i].x,(float)points[i].y,(float)points[i].z};
        p.uv=new float[][]{{0,0},{0,1},{1,1},{1,0}};p.triangles=new int[][]{{0,1,2},{0,2,3}};
        pose.pushPose();try{pose.translate(from.x,from.y,from.z);mesh(pose,buffers,new Part[]{p},4,time,.7f,6);}finally{pose.popPose();}
    }
    /** Called in the real hand rig, after the source shell draw. */
    public static void held(GhostEntity ghost,PoseStack pose,MultiBufferSource.BufferSource buffers,GhostNativeAssets.Pose sample,float age){
        if(assets==null)return;float opacity=envelope(age,12);if(opacity<=0){hand=null;return;}
        var center=sample.transforms()[4].getTranslation(new Vector3f());
        var matrix=new Matrix4f(RenderSystem.getModelViewMatrix()).mul(pose.last().pose()).translate(center.y,center.z,center.x);
        var point=com.atlanticpho.destiny2mod.client.render.ProjectileMuzzleProjection.worldOffset(matrix,RenderSystem.getProjectionMatrix(),PROJECTION,VIEW);
        hand=point.map(p->new HandEffect(ghost.getUUID(),new Vec3(p).add(Minecraft.getInstance().gameRenderer.getMainCamera().getPosition()),age,ghost.level().getGameTime())).orElse(null);
    }
    @SubscribeEvent public static void unload(net.neoforged.neoforge.event.level.LevelEvent.Unload event){
        if(event.getLevel()==world){world=null;ANCHORS.clear();hand=null;}
    }
    @SubscribeEvent public static void render(RenderLevelStageEvent event){
        if(event.getStage()==RenderLevelStageEvent.Stage.AFTER_SKY){VIEW.set(event.getModelViewMatrix());PROJECTION.set(event.getProjectionMatrix());var level=Minecraft.getInstance().level;if(world!=level){world=level;ANCHORS.clear();hand=null;}}
        if(event.getStage()!=RenderLevelStageEvent.Stage.AFTER_LEVEL||shader==null||assets==null)return;
        var mc=Minecraft.getInstance();if(mc.level==null)return;
        ANCHORS.entrySet().removeIf(e->mc.level.getGameTime()-e.getValue().tick>2);
        float partial=event.getPartialTick().getGameTimeDeltaPartialTick(false),time=(mc.level.getGameTime()%20000+partial)/20;
        var camera=event.getCamera();var cp=camera.getPosition();var buffers=mc.renderBuffers().bufferSource();
        var saved=new Matrix4f(RenderSystem.getProjectionMatrix());var sort=RenderSystem.getVertexSorting();var mv=RenderSystem.getModelViewStack();
        mv.pushMatrix();mv.identity().mul(event.getModelViewMatrix());RenderSystem.applyModelViewMatrix();RenderSystem.setProjectionMatrix(new Matrix4f(event.getProjectionMatrix()),VertexSorting.DISTANCE_TO_ORIGIN);
        var pose=new PoseStack();pose.translate(-cp.x,-cp.y,-cp.z);
        try{for(var entity:com.atlanticpho.destiny2mod.client.RenderSubjects.of(mc.level).presentation()){
            if(!entity.isAlive()||entity.distanceToSqr(cp)>96*96)continue;
            if(entity instanceof GhostEntity ghost){
                if(GhostHands.ownsProjection(ghost)){
                    if(hand!=null&&hand.ghost.equals(ghost.getUUID())&&mc.level.getGameTime()-hand.tick<=2){
                        var p=hand.position;pose.pushPose();pose.translate(p.x,p.y,p.z);pose.mulPose(camera.rotation());pose.scale(.17f,.17f,.17f);mesh(pose,buffers,assets.transmat,1,hand.age/20,envelope(hand.age,12),8);pose.popPose();
                    }
                    continue;
                }
                boolean held=GhostThirdPerson.ownsProjection(ghost,partial);var anchor=ANCHORS.get(ghost.getUUID());
                if(held&&(anchor==null||mc.level.getGameTime()-anchor.tick>2))continue;
                var model=GhostNativeAssets.current();if(model==null)continue;
                var frame=GhostWorldPose.sample(ghost,model,partial);
                var at=held?anchor.position:frame.center();float age=(float)(mc.level.getGameTime()-ghost.phaseStarted()+partial);
                if(!held&&ghost.phase()==GhostEntity.SCANNING&&frame.scanReady()&&ghost.target().isPresent()){
                    var target=Vec3.atCenterOf(ghost.target().get());var direction=target.subtract(at);float length=(float)direction.length();
                    if(length>.01f){
                        beam(pose,buffers,at,target,cp,time);
                        var unit=direction.toVector3f().normalize();
                        var orient=new Quaternionf().rotationTo(0,0,1,unit.x,unit.y,unit.z);
                        // Original scan disc sweeps the actual target; finite layer count independent of FPS.
                        for(int i=0;i<5;i++){float t=((time*.65f+i*.2f)%1);var point=at.lerp(target,t);pose.pushPose();pose.translate(point.x,point.y,point.z);pose.mulPose(orient);float radius=.06f+t*.55f;pose.scale(radius,radius,radius);mesh(pose,buffers,assets.scan,0,time,(1-t)*.6f,3);pose.popPose();}
                    }
                }else if(ghost.phase()!=GhostEntity.SCANNING&&ghost.previousPhase()==GhostEntity.SCANNING&&age<10){
                    pose.pushPose();pose.translate(at.x,at.y,at.z);pose.mulPose(camera.rotation());float scale=.2f+age*.06f;pose.scale(scale,scale,scale);mesh(pose,buffers,assets.scan,0,time,1-age/10,3);pose.popPose();
                }
                float transition=(float)(mc.level.getGameTime()-ghost.transitionStarted()+partial);
                float alpha=envelope(transition,ghost.phase()==GhostEntity.RECALLING?20:12);
                if(alpha>0){pose.pushPose();pose.translate(at.x,at.y,at.z);pose.mulPose(camera.rotation());pose.scale(.17f,.17f,.17f);mesh(pose,buffers,assets.transmat,1,transition/20,alpha,8);pose.popPose();}
            }else if(entity instanceof SparrowEntity s&&!s.getPassengers().isEmpty()){
                SparrowExhaust.render(s,partial,cp,pose,buffers);
            }
        }ToastProps.render(pose,buffers);}finally{mv.popMatrix();RenderSystem.applyModelViewMatrix();RenderSystem.setProjectionMatrix(saved,sort);}
    }
}
