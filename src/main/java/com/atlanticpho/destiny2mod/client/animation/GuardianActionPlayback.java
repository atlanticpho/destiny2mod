package com.atlanticpho.destiny2mod.client.animation;

/** One clock for authored skin transforms and rigid armor joints; no world or renderer required. */
public final class GuardianActionPlayback {
    public enum Mode { ONCE, SOURCE_ONCE, SOURCE_CLOCK, LOOP, HOLD, CONTROLS }
    public record Sample(float time, float weight, boolean active) {}

    private GuardianActionPlayback() {}

    /** Skin and rigid armor share the same explicit action mask. */
    public static org.joml.Quaternionf joint(GuardianActionDefinitions.Definition definition,
                                           GuardianMotionClips.Clip clip, String bone, Sample sample) {
        return definition.includesBone(bone) ? joint(clip, bone, sample, definition.mirror()) : null;
    }

    public static org.joml.Quaternionf joint(GuardianMotionClips.Clip clip, String bone, Sample sample, boolean mirror) {
        if(clip==null||!clip.localRig()||!sample.active())return null;
        String joint=mirror?GuardianActionDefinitions.mirrorBone(bone):bone;
        String key=switch(joint){
            case "torso" -> "torso.joint_rotation";
            case "leftArm" -> "leftArm.joint_rotation";
            case "rightArm" -> "rightArm.joint_rotation";
            case "leftLeg" -> "leftLeg.joint_rotation";
            case "rightLeg" -> "rightLeg.joint_rotation";
            default -> joint+".joint_rotation";
        };
        var values=clip.sample(key,sample.time());
        if(values==null)return null;
        float r=(float)(Math.PI/180),sign=mirror?-1:1;
        var rotation=new org.joml.Quaternionf().rotationZYX(values[2]*r*sign,values[1]*r*sign,values[0]*r);
        return sample.weight()==1 ? rotation : new org.joml.Quaternionf().slerp(rotation,sample.weight());
    }

    public static Sample sample(Mode mode, GuardianMotionClips.Clip clip, float elapsed,
                                float duration, boolean superActive) {
        if (duration <= 0 || !Float.isFinite(elapsed)) return new Sample(0, 0, false);
        // A control-driven body owns an action lifetime, not an authored clip.
        // Its provider supplies the pose; absent controls leave the lower pose intact.
        if (mode == Mode.CONTROLS) {
            boolean active = elapsed >= 0 && elapsed < duration;
            return new Sample(Math.max(0, elapsed), active ? 1 : 0, active);
        }
        if (clip == null) return new Sample(0, 0, false);
        boolean active = elapsed >= 0 && elapsed < duration;
        float t = Math.max(0, elapsed);
        if(mode==Mode.SOURCE_CLOCK)active&=t<=clip.lastKeyTick();
        float time = switch (mode) {
            case ONCE -> Math.min(t / duration, 1) * clip.length();
            // Native grenade FP and TP share their actual authored range. Integer
            // resource length must not make TP finish before its independent FP.
            case SOURCE_ONCE -> clip.phaseDurationTicks()>0
                    ?Math.min(clip.phaseTime(t),clip.lastKeyTick())
                    :Math.min(t / duration, 1) * clip.lastKeyTick();
            case SOURCE_CLOCK -> Math.min(t,clip.lastKeyTick());
            case LOOP -> t % clip.length();
            case HOLD -> Math.min(t, clip.length());
            case CONTROLS -> t;
        };
        // Fade by the action lifetime, never the loop phase or the held clip's length.
        // Otherwise a loop pulses to zero on each wrap and a held pose fades away after one clip.
        float in = clip.blendIn() <= 0 ? 1 : t / clip.blendIn();
        float out = clip.blendOut() <= 0 ? 1 : (duration - t) / clip.blendOut();
        float weight = active ? Math.clamp(Math.min(in, out), 0, 1) : 0;
        return new Sample(time, weight, active);
    }
}
