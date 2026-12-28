package com.atlanticpho.destiny2mod.client.ghost;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.atlanticpho.destiny2mod.client.patrol.PatrolClient;
import com.atlanticpho.destiny2mod.ghost.*;
import com.atlanticpho.destiny2mod.network.NetworkHandler;
import com.mojang.blaze3d.platform.InputConstants;
import java.nio.file.Files;
import net.minecraft.client.*;
import net.minecraft.network.chat.Component;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.client.event.*;
import net.neoforged.neoforge.client.settings.KeyConflictContext;
import org.lwjgl.glfw.GLFW;

@EventBusSubscriber(modid = Destiny2Mod.MODID, value = Dist.CLIENT)
public final class GhostClient {
    public static final KeyMapping SUMMON = new KeyMapping("key.destiny2mod.ghost", KeyConflictContext.IN_GAME,
        InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_TAB, "key.categories.destiny2mod");
    public static final KeyMapping INTERACT = new KeyMapping("key.destiny2mod.interact", KeyConflictContext.IN_GAME,
        InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_E, "key.categories.destiny2mod");
    private static boolean checkedControls;
    private static Boolean requestedNavigation;
    private static int navigationWait;
    private static boolean navigationOpen(){var ghost=ownGhost();return requestedNavigation!=null?requestedNavigation:ghost!=null&&ghost.phase()!=GhostEntity.RECALLING;}
    @SubscribeEvent public static void logout(ClientPlayerNetworkEvent.LoggingOut event){requestedNavigation=null;navigationWait=0;GhostThirdPerson.clear();}
    @EventBusSubscriber(modid = Destiny2Mod.MODID, value = Dist.CLIENT, bus = EventBusSubscriber.Bus.MOD)
    public static final class Registration {
        @SubscribeEvent public static void assets(RegisterClientReloadListenersEvent e) { e.registerReloadListener(new GhostNativeAssets()); e.registerReloadListener(new GhostHands()); e.registerReloadListener(new GhostThirdPerson()); }
        @SubscribeEvent public static void layers(EntityRenderersEvent.AddLayers e) {
            for(var skin:e.getSkins()){net.minecraft.client.renderer.entity.player.PlayerRenderer renderer=e.getSkin(skin);if(renderer!=null)renderer.addLayer(new GhostPlayerLayer(renderer));}
        }
        @SubscribeEvent public static void shaders(RegisterShadersEvent e) throws java.io.IOException { GhostEyeMaterial.register(e); }
        @SubscribeEvent public static void keys(RegisterKeyMappingsEvent e) { e.register(SUMMON); e.register(INTERACT); }
        @SubscribeEvent public static void renderers(EntityRenderersEvent.RegisterRenderers e) { e.registerEntityRenderer(GhostEntities.GHOST.get(), GhostRenderer::new); }
    }
    /** One-time migration, never applied again after the user edits controls. */
    private static void migrateControls(Minecraft mc) {
        if (checkedControls || mc.options == null) return;
        checkedControls = true;
        var marker = FMLPaths.CONFIGDIR.get().resolve("destiny2mod-ghost-controls-v1.txt");
        if (Files.exists(marker)) return;
        try {
            boolean inventory=mc.options.keyInventory.getKey().equals(InputConstants.Type.KEYSYM.getOrCreate(GLFW.GLFW_KEY_E))
                    &&INTERACT.getKey().equals(InputConstants.Type.KEYSYM.getOrCreate(GLFW.GLFW_KEY_E));
            boolean list=mc.options.keyPlayerList.getKey().equals(InputConstants.Type.KEYSYM.getOrCreate(GLFW.GLFW_KEY_TAB))
                    &&SUMMON.getKey().equals(InputConstants.Type.KEYSYM.getOrCreate(GLFW.GLFW_KEY_TAB));
            if(inventory)mc.options.keyInventory.setKey(InputConstants.Type.KEYSYM.getOrCreate(GLFW.GLFW_KEY_I));
            if(list)mc.options.keyPlayerList.setKey(InputConstants.Type.KEYSYM.getOrCreate(GLFW.GLFW_KEY_O));
            if(inventory||list){KeyMapping.resetMapping();mc.options.save();}
            Files.createDirectories(marker.getParent());
            Files.writeString(marker, "Ghost controls initialized. Inventory E -> I; player list Tab -> O only when still on the conflicting defaults. Further user changes are preserved.\n");
        } catch (java.io.IOException ex) { Destiny2Mod.LOGGER.warn("Could not save Ghost key migration marker", ex); }
    }
    @SubscribeEvent public static void tick(ClientTickEvent.Post e) {
        var mc = Minecraft.getInstance(); migrateControls(mc);
        // Drain screen-time clicks so closing chat/menus cannot replay a world action.
        if(requestedNavigation!=null){var live=ownGhost();boolean active=live!=null&&live.phase()!=GhostEntity.RECALLING;if(active==requestedNavigation||++navigationWait>20)requestedNavigation=null;}
        while (SUMMON.consumeClick()) if (available(mc)){requestedNavigation=!navigationOpen();navigationWait=0;NetworkHandler.sendToServer(new GhostRequest(GhostRequest.TOGGLE));}
        while (INTERACT.consumeClick()) if (available(mc)) {

            if(navigationOpen())NetworkHandler.sendToServer(new GhostRequest(GhostRequest.INTERACT));
            else new com.atlanticpho.destiny2mod.client.gui.ArmorOverviewScreen().session().open(1);
        }
    }
    private static boolean available(Minecraft mc) {
        return mc.player != null && mc.level != null && mc.screen == null && mc.player.isAlive() && !mc.player.isSpectator();
    }
    public static GhostEntity ownGhost() {
        var mc = Minecraft.getInstance(); if (mc.level == null || mc.player == null) return null;
        for (var e : com.atlanticpho.destiny2mod.client.RenderSubjects.of(mc.level).ghosts()) if (e instanceof GhostEntity ghost && !ghost.rescue() && mc.player.getUUID().equals(ghost.ownerId())) return ghost;
        return null;
    }
    @SubscribeEvent public static void navigationLayers(RenderGuiLayerEvent.Pre event) {
        if (event.getName().equals(net.neoforged.neoforge.client.gui.VanillaGuiLayers.HOTBAR) && GhostOverlay.visible())
            event.setCanceled(true);
    }
    @SubscribeEvent public static void hud(RenderGuiEvent.Post event) {
        var mc = Minecraft.getInstance(); if (!available(mc) || mc.options.hideGui) return;
        var g = event.getGuiGraphics();
        int w = g.guiWidth(), h = g.guiHeight();
        var ghost = ownGhost();
        if(ghost==null)return;
        GhostOverlay.render(g,ghost,mc.getTimer().getGameTimeDeltaPartialTick(false));
        if(ghost.phase()==GhostEntity.RECALLING)return;
        var target=GhostInteraction.target(mc.player);
        if(target!=null){
            var action = GhostInteraction.action(mc.player, target, GhostInteraction.Context.client(PatrolClient.state));
            var text = Component.translatable(action.translationKey(), INTERACT.getTranslatedKeyMessage());
            var lines = mc.font.split(text, Math.max(80, w - 32));
            int tw = lines.stream().mapToInt(mc.font::width).max().orElse(0), y = h / 2 + 24;
            g.fill(w / 2 - tw / 2 - 7, y - 4, w / 2 + tw / 2 + 7, y + lines.size() * 10 + 3, 0xb0172630);
            for (var line : lines) {
                g.drawString(mc.font, line, (w - mc.font.width(line)) / 2, y, action.enabled ? 0xffc7f6ff : 0xffa8b3bc);
                y += 10;
            }
        } else if (com.atlanticpho.destiny2mod.mobility.MobilityService.parkedTarget(mc.player) != null) {
            g.drawCenteredString(mc.font,Component.literal("[").append(INTERACT.getTranslatedKeyMessage()).append("] 骑乘快雀"),w/2,h/2+24,0xffc7f6ff);
        }
    }
    private GhostClient() {}
    @SubscribeEvent public static void leave(net.neoforged.neoforge.event.entity.EntityLeaveLevelEvent event){
        if(event.getLevel().isClientSide()&&event.getEntity() instanceof com.atlanticpho.destiny2mod.ghost.GhostEntity ghost){GhostTravel.leave(ghost);GhostAudio.leave(ghost);}
    }
}
