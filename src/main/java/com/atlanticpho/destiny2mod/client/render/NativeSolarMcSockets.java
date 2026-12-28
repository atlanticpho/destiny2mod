package com.atlanticpho.destiny2mod.client.render;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/** Reads the already rendered MC skeleton. No animation/resource or wrist
 * correction is changed. Source C3ACBF row1504 binds6DFE676D to ABDE pose11,
 * joint A2A652A3 (upper torso); its original local transform is retained. */
public final class NativeSolarMcSockets {
    private record Key(UUID player,GuardianPoseSockets.View view,GuardianPoseSockets.Socket socket) {}
    private record Captured(long frame,Object level,Matrix4f world,long actionInstance,int actionKind) {}
    private static final Map<Key,Captured> CAPTURED=new HashMap<>();
    private final NativeSolarActorScene scene;
    private final Map<Integer,AbstractClientPlayer> players=new HashMap<>();
    NativeSolarMcSockets(NativeSolarActorScene actualScene) { scene=Objects.requireNonNull(actualScene); }
    void bindPlayer(int entity,AbstractClientPlayer actualPlayer) {
        scene.actors().require(entity);players.put(entity,Objects.requireNonNull(actualPlayer));
    }
    /** Called only from GuardianPoseSockets after its world/view/pass admission. */
    static void capture(AbstractClientPlayer player,GuardianPoseSockets.View view,
            GuardianPoseSockets.Socket socket,Matrix4f actualWorld,long frame) {
        if(!actualWorld.isFinite())return;
        CAPTURED.put(new Key(player.getUUID(),view,socket),new Captured(frame,player.level(),new Matrix4f(actualWorld),
                com.atlanticpho.destiny2mod.client.GuardianActionClient.actionInstance(player),
                com.atlanticpho.destiny2mod.client.GuardianActionClient.actionKind(player)));
    }
    /** Preserve the actual forearm basis, including the elbow bend. The position
     * comes from the double-precision camera-relative socket, not this float matrix. */
    static Quaternionf rightPalmOrientation(AbstractClientPlayer player){
        var palm=CAPTURED.get(new Key(player.getUUID(),GuardianPoseSockets.View.THIRD_PERSON,
                GuardianPoseSockets.Socket.RIGHT_PALM));
        return palm!=null&&palm.level()==player.level()&&palm.frame()==GuardianPoseSockets.frame()
                ?palm.world().getUnnormalizedRotation(new Quaternionf()).normalize():null;
    }
    static void prune(long frame){
        if(!CAPTURED.isEmpty())CAPTURED.values().removeIf(c->c.frame()<frame-1);
    }
    static void clearCaptured() { CAPTURED.clear(); }
    static boolean phaseHandBelongsToCast(AbstractClientPlayer player,GuardianPoseSockets.View view,
            GuardianPoseSockets.Socket socket,long instance,int actionKind) {
        var captured=CAPTURED.get(new Key(player.getUUID(),view,socket));long frame=GuardianPoseSockets.frame();
        return instance>0&&actionKind>0&&captured!=null&&captured.level()==player.level()
                &&!player.isRemoved()&&player.isAlive()&&captured.frame()>=frame-1&&captured.frame()<=frame
                &&captured.actionInstance()==instance&&captured.actionKind()==actionKind
                &&com.atlanticpho.destiny2mod.client.GuardianActionClient.actionInstance(player)==instance
                &&com.atlanticpho.destiny2mod.client.GuardianActionClient.actionKind(player)==actionKind;
    }
    /** Read-only admission for an already released roaming owner. Idle0/0 is
     * valid only when it is also the action captured by this actual draw. */
    static boolean matchesCurrentDraw(AbstractClientPlayer player,GuardianPoseSockets.View view,
            GuardianPoseSockets.Socket socket){
        var captured=CAPTURED.get(new Key(player.getUUID(),view,socket));long frame=GuardianPoseSockets.frame();
        return captured!=null&&captured.level()==player.level()&&!player.isRemoved()&&player.isAlive()
            &&captured.frame()>=frame-1&&captured.frame()<=frame
            &&captured.actionInstance()==com.atlanticpho.destiny2mod.client.GuardianActionClient.actionInstance(player)
            &&captured.actionKind()==com.atlanticpho.destiny2mod.client.GuardianActionClient.actionKind(player);
    }
    /**World effects run before the next hand pass. The Thermite host may use
     * that hand's last actual draw for one frame; context changes clear this
     * cache. No missing socket is replaced by an actor/identity transform. */
    static java.util.Optional<Vec3> phaseHandPosition(AbstractClientPlayer player,GuardianPoseSockets.View view,GuardianPoseSockets.Socket socket) {
        var captured=CAPTURED.get(new Key(player.getUUID(),view,socket));long frame=GuardianPoseSockets.frame();
        if(captured==null||captured.level()!=player.level()||player.isRemoved()||!player.isAlive()
                ||captured.frame()<frame-1||captured.frame()>frame)return java.util.Optional.empty();
        var p=captured.world().getTranslation(new Vector3f());return java.util.Optional.of(new Vec3(p.x,p.y,p.z));
    }
    /** Full pose from that same admitted draw, for source-owned hand emitters.
     * Missing/stale draws stay absent; this never fabricates a wrist frame. */
    static java.util.Optional<NativeSolarWork33.Pose> phaseHandPose(AbstractClientPlayer player,GuardianPoseSockets.View view,
            GuardianPoseSockets.Socket socket,NativeSolarMcSpace space){
        return pose(player,space,CAPTURED.get(new Key(player.getUUID(),view,socket)));
    }
    private static java.util.Optional<NativeSolarWork33.Pose> pose(AbstractClientPlayer player,NativeSolarMcSpace space,Captured captured){
        long frame=GuardianPoseSockets.frame();
        if(captured==null||captured.level()!=player.level()||player.isRemoved()||!player.isAlive()
                ||captured.frame()<frame-1||captured.frame()>frame)return java.util.Optional.empty();
        var p=captured.world().getTranslation(new Vector3f());var point=space.positionFromMc(new Vec3(p.x,p.y,p.z));
        var rotation=captured.world().getUnnormalizedRotation(new Quaternionf()).normalize();
        if(!rotation.isFinite())return java.util.Optional.empty();
        return java.util.Optional.of(new NativeSolarWork33.Pose(rotation.x,-rotation.z,rotation.y,rotation.w, (float)point.x,(float)point.y,(float)point.z,1));
    }
    /** Metadata is from the exact actual draw already admitted by phaseHandPose.
     * It is not a synthesized socket or a second pose publication. */
    record CapturedPose(NativeSolarWork33.Pose pose,long cacheFrame,long actionInstance,int actionKind) {}
    static java.util.Optional<CapturedPose> phaseHandPoseSnapshot(AbstractClientPlayer player,GuardianPoseSockets.View view,
            GuardianPoseSockets.Socket socket,NativeSolarMcSpace space){
        var actual=CAPTURED.get(new Key(player.getUUID(),view,socket));
        var pose=pose(player,space,actual);if(pose.isEmpty())return java.util.Optional.empty();
        return java.util.Optional.of(new CapturedPose(pose.get(),actual.frame(),actual.actionInstance(),actual.actionKind()));
    }
    /** Strict TP HEAD reader for C3109E. Idle 0/0 is legal only when the
     * current target action is still exactly the action recorded by this draw.
     * Unlike hand phase readers this never permits frame-1 or an actor fallback. */
    static java.util.Optional<NativeSolarWork33.Pose> currentThirdPersonHeadPose(AbstractClientPlayer player,NativeSolarMcSpace space){
        if(GuardianPoseSockets.current(player,GuardianPoseSockets.View.THIRD_PERSON,GuardianPoseSockets.Socket.HEAD).isEmpty())return java.util.Optional.empty();
        var captured=CAPTURED.get(new Key(player.getUUID(),GuardianPoseSockets.View.THIRD_PERSON,GuardianPoseSockets.Socket.HEAD));
        if(captured==null||captured.level()!=player.level()||captured.frame()!=GuardianPoseSockets.frame()
            ||player.isRemoved()||!player.isAlive()
            ||captured.actionInstance()!=com.atlanticpho.destiny2mod.client.GuardianActionClient.actionInstance(player)
            ||captured.actionKind()!=com.atlanticpho.destiny2mod.client.GuardianActionClient.actionKind(player))return java.util.Optional.empty();
        var p=captured.world().getTranslation(new Vector3f());var point=space.positionFromMc(new Vec3(p.x,p.y,p.z));
        var q=captured.world().getUnnormalizedRotation(new Quaternionf()).normalize();
        if(!q.isFinite())return java.util.Optional.empty();
        return java.util.Optional.of(new NativeSolarWork33.Pose(q.x,-q.z,q.y,q.w, (float)point.x,(float)point.y,(float)point.z,1));
    }
    NativeSolarRoutes.Socket bind(int entity,int name) {
        var player=players.get(entity);
        if(player==null||name!=0x6DFE676D)return null;
        var source=NativeSolarSocketSources.require(0x80C3ACBF).rows().stream()
                .filter(row->row.name28()==name&&row.poseSelector24()==11).findFirst().orElseThrow();
        return new NativeSolarRoutes.Socket() {
            @Override public boolean componentPresent() { return !player.isRemoved(); }
            @Override public boolean descriptorPresent() { return true; }
            @Override public NativeSolarRoutes.SocketSample sample(int capacity,int mode) {
                if(capacity<=0)return new NativeSolarRoutes.SocketSample(List.of(),null);
                var view=player==Minecraft.getInstance().player&&Minecraft.getInstance().options.getCameraType().isFirstPerson()
                        ?GuardianPoseSockets.View.FIRST_PERSON:GuardianPoseSockets.View.THIRD_PERSON;
                // FP reads its actual eye/arm parent publication; TP reads the
                // posed body. Neither substitutes a hand or actor position.
                var captured=CAPTURED.get(new Key(player.getUUID(),view,GuardianPoseSockets.Socket.CHEST));
                if(captured==null||captured.level()!=player.level()||captured.frame()!=GuardianPoseSockets.frame())
                    return new NativeSolarRoutes.SocketSample(List.of(),null);
                var parent=pose(captured.world());
                return new NativeSolarRoutes.SocketSample(List.of(NativeSolarSocketMath.compose(parent,source.local())),null);
            }
        };
    }
    NativeSolarWork6.Placement audio(int entity,int name) {
        var socket=bind(entity,name);if(socket==null)return null;
        return NativeSolarAudioPlacement.socketFromMc(entity,scene.originalEntityMainOwner4C(entity),scene.actors(),scene,socket);
    }
    private NativeSolarWork33.Pose pose(Matrix4f world) {
        var p=world.getTranslation(new Vector3f());Vec3 point=scene.sourceSpace().positionFromMc(new Vec3(p.x,p.y,p.z));
        var rotation=world.getUnnormalizedRotation(new Quaternionf()).normalize();
        // Conjugate MC rotation through the same X+90deg basis as McSpace.
        return new NativeSolarWork33.Pose(rotation.x,-rotation.z,rotation.y,rotation.w, (float)point.x,(float)point.y,(float)point.z,1);
    }
}
