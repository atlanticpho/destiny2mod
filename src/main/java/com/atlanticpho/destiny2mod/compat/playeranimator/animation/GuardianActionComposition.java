package com.atlanticpho.destiny2mod.compat.playeranimator.animation;

import com.atlanticpho.destiny2mod.client.animation.GuardianActionDefinitions;
import com.atlanticpho.destiny2mod.client.animation.GuardianActionPlayback;
import com.atlanticpho.destiny2mod.client.animation.GuardianMotionClips;
import dev.kosmx.playerAnim.api.TransformType;
import dev.kosmx.playerAnim.core.util.Vec3f;

/** Explicit per-action skin composition; full-body ClipTransform semantics stay unchanged. */
public final class GuardianActionComposition {
    public static Vec3f sample(GuardianActionDefinitions.Definition definition, GuardianMotionClips.Clip clip,
                              String bone, TransformType type, GuardianActionPlayback.Sample sample,
                              Vec3f incoming, boolean crouching) {
        if (!definition.includesBone(bone)) return incoming;
        if (definition.upperBodyOnly() && clip != null && clip.localRig()
            && sample.active() && sample.weight() > 0) {
            if (type == TransformType.POSITION) {
                // Pulse position keys are offsets from its standing rig. Keep the lower stack's
                // real crouch shoulder/head/chest pivots instead of snapping to standing pivots.
                float[] values = clip.sample(GuardianClipTransform.channel(bone,type), sample.time());
                if (values == null) return incoming;
                return new Vec3f(incoming.getX() + values[0] * sample.weight(),
                    incoming.getY() + values[1] * sample.weight(), incoming.getZ() + values[2] * sample.weight());
            }
            if (crouching && bone.equals("torso") && type == TransformType.ROTATION) {
                var authored = GuardianClipTransform.sample(clip, bone, type, sample, incoming, definition.mirror());
                // Retain the actual lower stack's crouch lean throughout entry/exit blending.
                return new Vec3f(authored.getX() + incoming.getX() * sample.weight(), authored.getY(), authored.getZ());
            }
        }
        return GuardianClipTransform.sample(clip, bone, type, sample, incoming, definition.mirror());
    }

    public static boolean gaitBone(GuardianActionDefinitions.Definition definition, String bone) {
        return !definition.upperBodyOnly() || bone.equals("leftLeg") || bone.equals("rightLeg");
    }
    private GuardianActionComposition() {}
}
