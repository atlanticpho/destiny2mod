package com.atlanticpho.destiny2mod.client.sanctuary;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.atlanticpho.destiny2mod.client.gui.SanctuaryVendorScreen;
import com.atlanticpho.destiny2mod.network.NetworkHandler;
import com.atlanticpho.destiny2mod.sanctuary.SanctuaryVendorPacket;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.settings.KeyConflictContext;
import org.lwjgl.glfw.GLFW;

@EventBusSubscriber(modid = Destiny2Mod.MODID, value = Dist.CLIENT)
public final class SanctuaryVendorClient {
    public static final KeyMapping JOURNAL = new KeyMapping("key.destiny2mod.quest_journal", KeyConflictContext.IN_GAME,
            InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_J, "key.categories.destiny2mod.menu");
    public static void receive(SanctuaryVendorPacket packet) {
        var mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null) return;
        if (packet.data().getBoolean("Closed")) {
            if (mc.screen instanceof SanctuaryVendorScreen screen && screen.entityId() == packet.entityId()
                    && screen.matchesIdentity(packet.data())) {
                screen.replacedByServer();
                screen.onClose();
            }
            return;
        }
        if (packet.open()) {
            if (mc.screen instanceof SanctuaryVendorScreen previous) previous.replacedByServer();
            mc.setScreen(new SanctuaryVendorScreen(packet.entityId(), packet.data()));
        }
        else if (mc.screen instanceof SanctuaryVendorScreen screen && screen.entityId() == packet.entityId()
                && screen.matchesIdentity(packet.data())) screen.receive(packet.data());
    }
    public static void journal() {
        NetworkHandler.sendToServer(new SanctuaryVendorPacket.Action(-1, "", "", "journal"));
    }
    @SubscribeEvent public static void tick(ClientTickEvent.Post event) {
        SanctuaryVendorInteraction.tick();
        var mc = Minecraft.getInstance();
        if (!JOURNAL.consumeClick()) return;
        while (JOURNAL.consumeClick()) { /* One open per tick. */ }
        if (mc.player != null && mc.screen == null) journal();
    }
    private SanctuaryVendorClient() {}
}
