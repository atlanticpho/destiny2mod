package com.atlanticpho.destiny2mod.gametest;

import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/** Run the existing real projectile/delay/cancel regression in isolation. */
@GameTestHolder("destiny2mod_fusion") @PrefixGameTestTemplate(false)
public final class FusionGrenadeRegressionTest {
    @GameTest(template="empty",timeoutTicks=80)
    public static void realFlightDelayAndClear(GameTestHelper helper) {
        NativeSkillCastGameplayTests.realFusionFlightImpactsAndDelayedFieldHurtsButClearDoesNotBurst(helper);
    }
}
