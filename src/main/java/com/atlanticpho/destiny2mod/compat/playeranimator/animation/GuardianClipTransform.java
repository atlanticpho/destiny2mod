package com.atlanticpho.destiny2mod.compat.playeranimator.animation;

import com.atlanticpho.destiny2mod.client.animation.GuardianMotionClips;
import com.atlanticpho.destiny2mod.client.animation.GuardianActionPlayback;
import com.atlanticpho.destiny2mod.client.animation.GuardianActionDefinitions;
import dev.kosmx.playerAnim.api.TransformType;
import dev.kosmx.playerAnim.core.util.Vec3f;
import java.util.Locale;

/** Shared, independently testable adapter for the model-pixel clip format. */
public final class GuardianClipTransform {
    private GuardianClipTransform() {}
    static String channel(String bone,TransformType type) {
        return switch(bone){
            case "head" -> switch(type){ case POSITION -> "head.position"; case ROTATION -> "head.rotation"; case BEND -> "head.bend"; case SCALE -> "head.scale"; default -> bone+"."+type.name().toLowerCase(Locale.ROOT); };
            case "torso" -> switch(type){ case POSITION -> "torso.position"; case ROTATION -> "torso.rotation"; case BEND -> "torso.bend"; case SCALE -> "torso.scale"; default -> bone+"."+type.name().toLowerCase(Locale.ROOT); };
            case "body" -> switch(type){ case POSITION -> "body.position"; case ROTATION -> "body.rotation"; case BEND -> "body.bend"; case SCALE -> "body.scale"; default -> bone+"."+type.name().toLowerCase(Locale.ROOT); };
            case "leftArm" -> switch(type){ case POSITION -> "leftArm.position"; case ROTATION -> "leftArm.rotation"; case BEND -> "leftArm.bend"; case SCALE -> "leftArm.scale"; default -> bone+"."+type.name().toLowerCase(Locale.ROOT); };
            case "rightArm" -> switch(type){ case POSITION -> "rightArm.position"; case ROTATION -> "rightArm.rotation"; case BEND -> "rightArm.bend"; case SCALE -> "rightArm.scale"; default -> bone+"."+type.name().toLowerCase(Locale.ROOT); };
            case "leftLeg" -> switch(type){ case POSITION -> "leftLeg.position"; case ROTATION -> "leftLeg.rotation"; case BEND -> "leftLeg.bend"; case SCALE -> "leftLeg.scale"; default -> bone+"."+type.name().toLowerCase(Locale.ROOT); };
            case "rightLeg" -> switch(type){ case POSITION -> "rightLeg.position"; case ROTATION -> "rightLeg.rotation"; case BEND -> "rightLeg.bend"; case SCALE -> "rightLeg.scale"; default -> bone+"."+type.name().toLowerCase(Locale.ROOT); };
            default -> bone+"."+type.name().toLowerCase(Locale.ROOT);
        };
    }

    public static Vec3f sample(GuardianMotionClips.Clip clip, String bone, TransformType type,
                              float elapsed, int duration, Vec3f incoming) {
        return sample(clip,bone,type,GuardianActionPlayback.sample(GuardianActionPlayback.Mode.ONCE,clip,elapsed,duration,false),incoming);
    }

    public static Vec3f sample(GuardianMotionClips.Clip clip, String bone, TransformType type,
                              GuardianActionPlayback.Sample sample, Vec3f incoming) {
        if(clip==null||!sample.active()||sample.weight()<=0)return incoming;
        float time = sample.time();
        float weight = sample.weight();
        // Never send model pixels/angles into PlayerRenderer's world-space root.
        if (bone.equals("body") && type != TransformType.BEND) return incoming;
        float[] values = clip.sample(channel(bone,type), time);
        if (values == null) return incoming;
        if (type == TransformType.POSITION && clip.localRig()) {
            float bx=switch(bone){case "leftArm"->5;case "rightArm"->-5;case "leftLeg"->1.9f;case "rightLeg"->-1.9f;default->0;};
            float by=bone.endsWith("Arm")?2:bone.endsWith("Leg")?12:0;
            return new Vec3f(incoming.getX()+(bx+values[0]-incoming.getX())*weight,
                incoming.getY()+(by+values[1]-incoming.getY())*weight,
                incoming.getZ()+(values[2]-incoming.getZ())*weight);
        }
        if (type == TransformType.POSITION)
            return new Vec3f(incoming.getX() + values[0] * weight,
                incoming.getY() + values[1] * weight, incoming.getZ() + values[2] * weight);
        float unit = type == TransformType.SCALE ? 1 : (float)(Math.PI / 180);
        float x = values[0] * unit, y = values[1] * unit, z = values[2] * unit;
        if (!clip.localRig() && type == TransformType.ROTATION && (bone.equals("head") || bone.equals("torso"))) y += incoming.getY();
        return new Vec3f(incoming.getX() + (x - incoming.getX()) * weight,
            incoming.getY() + (y - incoming.getY()) * weight, incoming.getZ() + (z - incoming.getZ()) * weight);
    }

    public static Vec3f sample(GuardianMotionClips.Clip clip, String bone, TransformType type,
                              GuardianActionPlayback.Sample sample, Vec3f incoming, boolean mirror) {
        if(!mirror)return sample(clip,bone,type,sample,incoming);
        return reflect(type,sample(clip,GuardianActionDefinitions.mirrorBone(bone),type,sample,reflect(type,incoming)));
    }

    private static Vec3f reflect(TransformType type,Vec3f value) {
        return switch(type) {
            case POSITION,BEND -> new Vec3f(-value.getX(),value.getY(),value.getZ());
            case ROTATION -> new Vec3f(value.getX(),-value.getY(),-value.getZ());
            default -> value;
        };
    }
}
