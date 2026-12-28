package com.atlanticpho.destiny2mod.compat.playeranimator.animation;

import com.atlanticpho.destiny2mod.api.item.IGun;
import com.atlanticpho.destiny2mod.armor.GuardianSlideEvents;
import com.atlanticpho.destiny2mod.client.GuardianActionClient;
import com.atlanticpho.destiny2mod.client.SuperClient;
import com.atlanticpho.destiny2mod.client.animation.GuardianGaitPose;
import dev.kosmx.playerAnim.api.TransformType;
import dev.kosmx.playerAnim.api.layered.IAnimation;
import dev.kosmx.playerAnim.core.util.Vec3f;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

/** Adds joints and restrained torso balance to vanilla locomotion, below special actions at 110. */
public final class GuardianGaitAnimation implements IAnimation {
    public static final ResourceLocation ID = ResourceLocation.parse("destiny2mod:guardian_gait");
    private final AbstractClientPlayer player;
    private final GuardianGaitPose.State state = new GuardianGaitPose.State();
    private double lastX, lastY, lastZ;

    public GuardianGaitAnimation(AbstractClientPlayer player) {
        this.player = player;
        lastX = player.getX(); lastY = player.getY(); lastZ = player.getZ();
    }

    private boolean eligible() {
        return player.isAlive() && !player.isSpectator() && !player.getAbilities().flying
            && !player.isPassenger() && !player.isFallFlying() && !player.isSleeping()
            && !player.isInWaterOrBubble() && !player.isInLava() && !player.onClimbable()
            && !player.isCrouching() && !player.isVisuallySwimming()
            && !GuardianSlideEvents.isSliding(player)
            && !GuardianActionClient.suppressSwimAnimation(player)
            // Full-body casts / hunter poses suppress gait. The reviewed upper-body throw
            // preserves the real lower stack; get3DTransform still excludes its upper bones.
            && (GuardianActionClient.actionKind(player) == 0 || upperBodyAction()) && !SuperClient.active(player);
    }

    private boolean upperBodyAction() {
        var motion = GuardianActionClient.motion(player);
        return motion != null && motion.definition().upperBodyOnly();
    }

    @Override public void tick() {
        double x = player.getX(), y = player.getY(), z = player.getZ();
        // Observed displacement also works for remote players, whose deltaMovement may be zero.
        state.update(player.walkAnimation.speed(1) * 2, player.isSprinting(), player.onGround(),
            x - lastX, y - lastY, z - lastZ, player.yBodyRot, eligible());
        lastX = x; lastY = y; lastZ = z;
    }

    // AnimationStack only ticks active layers. Keep observing while casts/swimming suppress output.
    @Override public boolean isActive() { return !player.isRemoved(); }
    private com.atlanticpho.destiny2mod.client.animation.GuardianMotionClips.Clip clip;
    private com.atlanticpho.destiny2mod.client.animation.GuardianActionPlayback.Sample sample;
    private com.atlanticpho.destiny2mod.client.animation.GuardianActionMotion motion;
    private GuardianGaitPose.Snapshot pose;
    private float stride;
    private boolean protectUpper;

    @Override public void setupAnim(float delta) {
        pose=null;motion=null;
        var own=com.atlanticpho.destiny2mod.client.NativeHunterAirActionClient.motion(player);
        if(own!=null){
            var air=com.atlanticpho.destiny2mod.client.animation.NativeGuardianAirPose.actionFrame(player,delta);
            if(air!=null){clip=air.clip();sample=air.sample();return;}
            if(com.atlanticpho.destiny2mod.client.animation.NativeHunterBlinkMotion.owns(player,own.definition())){
                var ground=com.atlanticpho.destiny2mod.client.animation.NativeGuardianGroundPose.presentation(player,delta);
                if(ground!=null){
                    clip=ground.clip();
                    sample=new com.atlanticpho.destiny2mod.client.animation.GuardianActionPlayback.Sample(ground.time(),ground.weight(),true);
                    return;
                }
            }
        }
        clip=com.atlanticpho.destiny2mod.client.animation.NativeGuardianGroundPose.base(player,delta);
        if(clip!=null){
            sample=new com.atlanticpho.destiny2mod.client.animation.GuardianActionPlayback.Sample(0,1,true);
            return;
        }
        if(!eligible())return;
        motion=GuardianActionClient.motion(player);
        pose=state.sample(delta);
        stride=player.walkAnimation.position(GuardianGaitPose.unit(delta))*.6662f;
        protectUpper=player.getMainHandItem().getItem() instanceof IGun || player.isUsingItem() || player.swinging;
    }
    @Override public Vec3f get3DTransform(String bone, TransformType type, float delta, Vec3f incoming) {
        if(clip!=null)return type==TransformType.BEND?new Vec3f(0,0,0):GuardianClipTransform.sample(clip,bone,type,sample,incoming);
        if(pose==null)return incoming;
        if (motion != null && !GuardianActionComposition.gaitBone(motion.definition(), bone)) return incoming;
        // PlayerAnimator "body" is the world root; "torso" is the model's chest.
        if (bone.equals("body") || type == TransformType.POSITION || type == TransformType.SCALE) return incoming;
        float phase = stride;
        if (bone.startsWith("left")) phase += (float)Math.PI;
        boolean arm = bone.endsWith("Arm"), leg = bone.endsWith("Leg");
        if (arm && protectUpper) return incoming;
        if (type == TransformType.BEND && leg)
            return new Vec3f(Mth.lerp(pose.weight(), incoming.getX(), 0),
                Mth.lerp(pose.weight(), incoming.getY(), pose.knee(phase)), incoming.getZ());
        if (type == TransformType.BEND && arm)
            return new Vec3f(Mth.lerp(pose.weight(), incoming.getX(), 0),
                Mth.lerp(pose.weight(), incoming.getY(), pose.elbow(phase)), incoming.getZ());
        if (type == TransformType.ROTATION && leg)
            return new Vec3f(Mth.lerp(pose.weight(), incoming.getX(), pose.legPitch(incoming.getX())),
                incoming.getY(), incoming.getZ());
        if (type == TransformType.ROTATION && bone.equals("torso") && !protectUpper)
            return new Vec3f(incoming.getX() + pose.torsoPitch() * pose.weight(), incoming.getY(),
                incoming.getZ() + pose.torsoRoll() * pose.weight());
        return incoming;
    }
}
