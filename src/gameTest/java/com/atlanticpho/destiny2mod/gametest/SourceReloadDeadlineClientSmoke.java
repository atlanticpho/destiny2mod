package com.atlanticpho.destiny2mod.gametest;

import net.minecraft.client.Minecraft;

/** Historical scope retained for runner compatibility. Its old full-D-as-feed
 * assertions are replaced by the shared original feed/readiness/full contract. */
public final class SourceReloadDeadlineClientSmoke {
    private SourceReloadDeadlineClientSmoke() {}
    public static void tick(Minecraft mc) { SourceReloadCompletionClientSmoke.tick(mc); }
}
