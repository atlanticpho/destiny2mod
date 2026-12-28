package com.atlanticpho.destiny2mod.gametest;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.atlanticpho.destiny2mod.ability.NativeSkillMetric;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Pose;

/** Verifies the MC half of the common anatomical reference on a real player.
 * Called only from opt-in paid development fixtures, never visual acceptance. */
public final class NativeSkillMetricChecks {
    public static void check(ServerPlayer player){
        float height=player.getDimensions(Pose.STANDING).height();
        float eye=player.getEyeHeight(Pose.STANDING);
        if(Math.abs(height-NativeSkillMetric.MC_STANDING_HEIGHT)>1e-6f||Math.abs(eye-NativeSkillMetric.MC_STANDING_EYE_HEIGHT)>1e-6f
            ||Math.abs(NativeSkillMetric.blocks(NativeSkillMetric.SOURCE_DEFAULT_EYE_HEIGHT)-eye)>1e-6f)
            throw new IllegalStateException("Standing MC player no longer matches the shared native character reference: "+height+", "+eye);
        Destiny2Mod.LOGGER.info("[NativeSkillMetricDiagnostic] actualPlayer={} standingHeight={} standingEye={} sourceDefaultEye={} sourceUnitsPerBlock={} DEVELOPMENT_DIAGNOSTIC visual_acceptance=false",
            player.getUUID(),height,eye,NativeSkillMetric.SOURCE_DEFAULT_EYE_HEIGHT,NativeSkillMetric.SOURCE_UNITS_PER_BLOCK);
    }
    private NativeSkillMetricChecks(){}
}
