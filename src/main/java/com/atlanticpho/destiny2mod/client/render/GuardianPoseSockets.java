package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.ability.HunterActionRules;
import com.atlanticpho.destiny2mod.client.GuardianActionClient;
import com.atlanticpho.destiny2mod.client.animation.GuardianSocketFrames;
import com.atlanticpho.destiny2mod.client.animation.GuardianSocketFrames.Point;
import com.atlanticpho.destiny2mod.client.animation.GuardianProjection;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import java.util.Optional;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderFrameEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import org.joml.Matrix4f;

/** Final rendered skeletal attachment points. Client/render thread only; never gameplay authority. */
@EventBusSubscriber(modid="destiny2mod",value=Dist.CLIENT)
public final class GuardianPoseSockets {
    public enum View { THIRD_PERSON, FIRST_PERSON }
    public enum Socket { LEFT_HAND,RIGHT_HAND,LEFT_FOOT,RIGHT_FOOT,LEFT_SHOULDER,RIGHT_SHOULDER,CHEST,HEAD,LEFT_WRIST,RIGHT_WRIST,LEFT_PALM,RIGHT_PALM,LEFT_HAND_EFFECT }
    public record Sample(AbstractClientPlayer actor,ClientLevel level,View view,Socket socket,
                         Vec3 worldPosition,Vec3 cameraPosition,Vec3 actorPosition,long frame,
                         double gameTime,long continuity) {}
    private static final GuardianSocketFrames<AbstractClientPlayer,ClientLevel,View,Socket> FRAMES=new GuardianSocketFrames<>();
    private static ClientLevel level;
    private static Entity viewer;
    private static Object cameraType;
    private static long frame;
    private static boolean worldReady,worldPass;
    private static final Matrix4f WORLD_TO_CAMERA=new Matrix4f();
    private static final Matrix4f CAMERA_TO_WORLD=new Matrix4f();
    private static final Matrix4f WORLD_PROJECTION=new Matrix4f();
    private static long projectionFrame=-1;
    private static Vec3 cameraOrigin=Vec3.ZERO;

    public static long frame() { return frame; }
    public static boolean worldPass() { return worldReady&&worldPass; }
    public static void clear() { FRAMES.clear();NativeSolarMcSockets.clearCaptured();NativeSolarMcMeshCapture.clear();worldReady=false;worldPass=false;projectionFrame=-1; }
    public static void clear(AbstractClientPlayer actor) { FRAMES.clear(actor); }

    private static void syncContext() {
        var mc=Minecraft.getInstance();var type=mc.options.getCameraType();var camera=mc.getCameraEntity();
        if(level!=mc.level||viewer!=camera||cameraType!=type){clear();level=mc.level;viewer=camera;cameraType=type;}
    }
    @SubscribeEvent(priority=EventPriority.HIGHEST) public static void beginFrame(RenderFrameEvent.Pre event) {
        frame++;worldReady=false;worldPass=false;projectionFrame=-1;syncContext();FRAMES.prune(frame);
        NativeSolarMcSockets.prune(frame);NativeSolarMcMeshCapture.beginFrame();
    }
    @SubscribeEvent(priority=EventPriority.HIGHEST) public static void world(RenderLevelStageEvent event) {
        if(event.getStage()==RenderLevelStageEvent.Stage.AFTER_SKY){
            syncContext();cameraOrigin=event.getCamera().getPosition();
            // NeoForge 1.21.1 keeps this view rotation outside entity PoseStacks.
            WORLD_TO_CAMERA.set(event.getModelViewMatrix());CAMERA_TO_WORLD.set(WORLD_TO_CAMERA).invert();
            worldReady=level!=null&&CAMERA_TO_WORLD.isFinite();worldPass=worldReady;
            WORLD_PROJECTION.set(event.getProjectionMatrix());
            projectionFrame=worldReady&&WORLD_PROJECTION.isFinite()?frame:-1;
        }else if(event.getStage()==RenderLevelStageEvent.Stage.AFTER_LEVEL)worldPass=false;
    }
    @SubscribeEvent public static void tick(ClientTickEvent.Pre event) { syncContext(); }
    @SubscribeEvent public static void logout(ClientPlayerNetworkEvent.LoggingOut event) {
        clear();level=null;viewer=null;cameraType=null;
    }
    private static boolean visible(AbstractClientPlayer actor,View view) {
        var mc=Minecraft.getInstance();
        if(actor==null||actor.level()!=level||level==null||level.getEntity(actor.getId())!=actor
            ||actor.isRemoved()||!actor.isAlive()||(actor.isInvisible()&&!com.atlanticpho.destiny2mod.client.VoidCloakClient.visibleToViewer(actor))||actor.isSpectator())return false;
        float partial=mc.getTimer().getGameTimeDeltaPartialTick(false);
        if(GuardianActionClient.actionKind(actor)==com.atlanticpho.destiny2mod.network.GuardianActionPacket.HUNTER_BLINK
            &&HunterActionRules.blinkHidden(GuardianActionClient.actionTime(actor,partial)))return false;
        if(view==View.FIRST_PERSON)return actor==mc.player&&viewer==actor&&mc.options.getCameraType().isFirstPerson()&&!mc.options.hideGui;
        return actor!=viewer||!mc.options.getCameraType().isFirstPerson();
    }
    /** Empty if this exact entity/view/socket was not rendered this frame. No positional fallback. */
    public static Optional<Sample> current(AbstractClientPlayer actor,View view,Socket socket) {
        syncContext();if(!worldReady||actor==null)return Optional.empty();
        var mc=Minecraft.getInstance();double now=level.getGameTime()+mc.getTimer().getGameTimeDeltaPartialTick(false);
        return FRAMES.current(actor,level,view,socket,frame,now,point(actor.position()),visible(actor,view)).map(GuardianPoseSockets::sample);
    }
    /** Convenience overload; the caller should use the explicit source overload when drawing one hand. */
    public static Optional<Vec3> worldEndpointInHandProjection(Vec3 target) {
        return target!=null&&firstPersonSource().isPresent()?project(target):Optional.empty();
    }
    /**
     * Call beside the current hand draw. Uses only the current source socket and this frame's world
     * matrices; it changes no global render state. World depth was cleared before the vanilla hand
     * pass: consumers must separately enforce range/occlusion and must not infer world depth here.
     */
    public static Optional<Vec3> worldEndpointInHandProjection(Sample source,Vec3 target) {
        syncContext();
        if(!validFirstPersonSource(source)||target==null)return Optional.empty();
        var handProjection=RenderSystem.getProjectionMatrix();
        if(!GuardianProjection.inFrontOfNearPlane(point(source.cameraPosition()),handProjection))return Optional.empty();
        return project(target);
    }
    private static Optional<Vec3> project(Vec3 target) {
        var handProjection=RenderSystem.getProjectionMatrix();
        return GuardianProjection.worldEndpointInHandProjection(point(target.subtract(cameraOrigin)),WORLD_TO_CAMERA,
            WORLD_PROJECTION,handProjection).map(GuardianPoseSockets::vec);
    }
    /** A fresh local stack that makes supplied camera-space vertices bypass the active global MVM. */
    public static Optional<PoseStack> cameraSpacePose() {
        if(firstPersonSource().isEmpty())return Optional.empty();
        return GuardianProjection.inverse(RenderSystem.getModelViewMatrix()).map(inverse->{
            var pose=new PoseStack();pose.mulPose(inverse);return pose;
        });
    }
    private static Optional<Sample> firstPersonSource() {
        var player=Minecraft.getInstance().player;
        var right=current(player,View.FIRST_PERSON,Socket.RIGHT_HAND);
        if(right.isPresent()&&usableFirstPersonSource(right.get()))return right;
        return current(player,View.FIRST_PERSON,Socket.LEFT_HAND).filter(GuardianPoseSockets::usableFirstPersonSource);
    }
    private static boolean usableFirstPersonSource(Sample source) {
        return GuardianProjection.sameFrame(projectionFrame,source.frame(),frame)
            &&GuardianProjection.inFrontOfNearPlane(point(source.cameraPosition()),RenderSystem.getProjectionMatrix());
    }
    private static boolean validFirstPersonSource(Sample source) {
        return worldReady&&source!=null&&source.actor()==Minecraft.getInstance().player&&source.view()==View.FIRST_PERSON
            &&(source.socket()==Socket.LEFT_HAND||source.socket()==Socket.RIGHT_HAND)
            &&GuardianProjection.sameFrame(projectionFrame,source.frame(),frame)
            &&current(source.actor(),source.view(),source.socket()).filter(source::equals).isPresent();
    }
    /** Call only beside the actual draw, after ModelPart, bend, held-prop and local anchor transforms. */
    public static void capture(AbstractClientPlayer actor,View view,Socket socket,PoseStack pose,
                               double x,double y,double z,float partial) {
        syncContext();
        if(!worldReady||!visible(actor,view)||view==View.THIRD_PERSON&&!worldPass)return;
        // Shadow maps/auxiliary entity passes must not replace the main-camera attachments.
        if(view==View.THIRD_PERSON&&!RenderSystem.getModelViewMatrix().equals(WORLD_TO_CAMERA,1e-4f))return;
        captureVisible(actor,view,socket,pose,x,y,z,partial);
    }
    public static boolean thirdPersonPass(AbstractClientPlayer actor){
        syncContext();
        return worldPass()&&visible(actor,View.THIRD_PERSON)&&RenderSystem.getModelViewMatrix().equals(WORLD_TO_CAMERA,1e-4f);
    }
    public static void captureVisible(AbstractClientPlayer actor,View view,Socket socket,PoseStack pose,
                                      double x,double y,double z,float partial){
        var modelToCamera=new Matrix4f(RenderSystem.getModelViewMatrix()).mul(pose.last().pose());
        Point camera=GuardianSocketFrames.transform(modelToCamera,new Point(x,y,z));
        Point world=GuardianSocketFrames.worldPosition(CAMERA_TO_WORLD,camera,point(cameraOrigin));
        FRAMES.capture(actor,level,view,socket,world,camera,point(actor.position()),frame,level.getGameTime()+partial);
        var socketWorld=new Matrix4f().translation((float)cameraOrigin.x,(float)cameraOrigin.y,(float)cameraOrigin.z)
            .mul(CAMERA_TO_WORLD).mul(modelToCamera).translate((float)x,(float)y,(float)z);
        NativeSolarMcSockets.capture(actor,view,socket,socketWorld,frame);
        if(socket==Socket.CHEST)NativeArcGrenadePhases.chestPublished(actor,vec(world));
        NativeArcGrenadeParticles.modelPosePublished(actor);
    }
    public record ModelCaptureTransform(Matrix4f posedToWorldRelative,Vec3 cameraOrigin,long frame,ClientLevel level) {
        public ModelCaptureTransform { posedToWorldRelative=new Matrix4f(posedToWorldRelative); }
        @Override public Matrix4f posedToWorldRelative(){return new Matrix4f(posedToWorldRelative);}
    }
    /** Actual main-view transform for already posed MC vertices. The double
     * camera origin is added only after their float relative transform. */
    public static Optional<ModelCaptureTransform> modelCaptureTransform(AbstractClientPlayer actor,View view) {
        syncContext();
        if(!worldReady||!visible(actor,view)||view==View.THIRD_PERSON&&!worldPass)return Optional.empty();
        if(view==View.THIRD_PERSON&&!RenderSystem.getModelViewMatrix().equals(WORLD_TO_CAMERA,1e-4f))return Optional.empty();
        return Optional.of(new ModelCaptureTransform(new Matrix4f(CAMERA_TO_WORLD).mul(RenderSystem.getModelViewMatrix()),cameraOrigin,frame,level));
    }
    public static Optional<Matrix4f> currentWorldView() {
        return worldReady&&projectionFrame==frame?Optional.of(new Matrix4f(WORLD_TO_CAMERA)):Optional.empty();
    }
    public static Optional<Matrix4f> currentWorldProjection() {
        return worldReady&&projectionFrame==frame?Optional.of(new Matrix4f(WORLD_PROJECTION)):Optional.empty();
    }
    private static Point point(Vec3 v) { return new Point(v.x,v.y,v.z); }
    private static Vec3 vec(Point p) { return new Vec3(p.x(),p.y(),p.z()); }
    private static Sample sample(GuardianSocketFrames.Sample<AbstractClientPlayer,ClientLevel,View,Socket> s) {
        return new Sample(s.actor(),s.level(),s.view(),s.socket(),vec(s.worldPosition()),vec(s.cameraPosition()),
            vec(s.actorPosition()),s.frame(),s.gameTime(),s.continuity());
    }
    private GuardianPoseSockets() {}
}
