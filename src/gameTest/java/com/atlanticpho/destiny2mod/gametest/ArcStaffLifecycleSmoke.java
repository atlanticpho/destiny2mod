package com.atlanticpho.destiny2mod.gametest;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.atlanticpho.destiny2mod.ability.ArcClassAbilities;
import com.atlanticpho.destiny2mod.ability.FistsRules;
import com.atlanticpho.destiny2mod.ability.GuardianAbilities;
import com.atlanticpho.destiny2mod.ability.GuardianElement;
import com.atlanticpho.destiny2mod.ability.GuardianLoadout;
import com.atlanticpho.destiny2mod.ability.NativeSuperAnimations;
import com.atlanticpho.destiny2mod.armor.GuardianClass;
import com.atlanticpho.destiny2mod.client.GuardianActionClient;
import com.atlanticpho.destiny2mod.client.gui.GuardianClassScreen;
import com.atlanticpho.destiny2mod.client.render.NativeArcStaffEnergyPresentation;
import com.atlanticpho.destiny2mod.client.render.NativeSolarMcRenderer;
import com.atlanticpho.destiny2mod.light.ModAttachmentTypes;
import com.atlanticpho.destiny2mod.network.AbilityRequestPacket;
import com.atlanticpho.destiny2mod.network.GuardianActionIdentity;
import com.atlanticpho.destiny2mod.network.NetworkHandler;
import com.google.gson.GsonBuilder;
import java.nio.file.Files;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.screens.AccessibilityOnboardingScreen;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderFrameEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/** Two Minecraft clients exercise paid Staff tracking, resource reload and expiry. */
@EventBusSubscriber(modid = Destiny2Mod.MODID, value = Dist.CLIENT)
public final class ArcStaffLifecycleSmoke {
    private static final String ROLE = System.getProperty("destiny2mod.arcStaffLifecycle", "");
    private static final boolean HOST = ROLE.equals("host");
    private static final long DAYBREAK = 2274196886L;
    private static final int FLOOR = 184;
    private static final Map<String, Object> result = new LinkedHashMap<>();
    private static volatile boolean viewerReady, stopRequested, rejectedEmptyAttack, solarReady;
    private static volatile String serverFailure;
    private static volatile boolean done;
    private static volatile int stage;
    private static long cast, generation, reloadStart;
    private static final long launch = System.nanoTime();
    private static CompletableFuture<Void> reload;
    private static String capture;
    private static int solarNativeDraws;

    @SubscribeEvent public static void tick(ClientTickEvent.Post event) {
        if (ROLE.isEmpty() || done) return;
        var mc = Minecraft.getInstance();
        mc.options.pauseOnLostFocus = false;
        if (mc.screen instanceof AccessibilityOnboardingScreen || mc.screen instanceof GuardianClassScreen) mc.setScreen(null);
        try {
            if (serverFailure != null) throw new IllegalStateException(serverFailure);
            if (System.nanoTime() - launch > 300_000_000_000L) throw new IllegalStateException("Timed out at stage " + stage);
            if (mc.player == null || mc.level == null || mc.getOverlay() != null || capture != null) return;
            if (HOST) host(mc);
            else observer(mc);
        } catch (Throwable failure) {
            finish(mc, failure);
        }
    }

    private static void host(Minecraft mc) {
        var server = mc.getSingleplayerServer();
        if (server == null) return;
        switch (stage) {
            case 0 -> {
                mc.setScreen(null);
                server.setUsesAuthentication(false);
                require(server.publishServer(GameType.SURVIVAL, false, 25593), "LAN is listening");
                server.execute(() -> prepare(server.getPlayerList().getPlayerByName("StaffCaster")));
                stage++;
            }
            case 1 -> {
                if (!viewerReady) return;
                NetworkHandler.sendToServer(new AbilityRequestPacket(3));
                stage++;
            }
            case 2 -> {
                long seen = presentation(mc.player);
                if (seen == 0 || GuardianActionClient.actionKind(mc.player) != 28) return;
                cast = seen;
                result.put("paid_cast", cast);
                capture = "staff-before-reload";
                stage++;
            }
            case 3 -> {
                generation = generation();
                reloadStart = System.nanoTime();
                reload = mc.reloadResourcePacks();
                stage++;
            }
            case 4 -> {
                if (!reload.isDone()) return;
                reload.join();
                if (generation() <= generation || presentation(mc.player) != cast) return;
                result.put("reload_ms", (System.nanoTime() - reloadStart) / 1_000_000.0);
                result.put("resource_before", generation);
                result.put("resource_after", generation());
                result.put("restored_cast", cast);
                result.put("restored_age", NativeArcStaffEnergyPresentation.snapshot(mc.player).get("elapsed_seconds"));
                capture = "staff-after-reload";
                server.execute(() -> {
                    server.tickRateManager().setTickRate(20);
                    var p = server.getPlayerList().getPlayerByName("StaffCaster");
                    int energy = p.getData(ModAttachmentTypes.SUPER_ACTIVE.get());
                    p.setData(ModAttachmentTypes.SUPER_ACTIVE.get(), 14);
                    GuardianAbilities.request(p, 4);
                    var action = ArcClassAbilities.trackingAction(p);
                    rejectedEmptyAttack = action != null && action.action() == 28
                        && p.getData(ModAttachmentTypes.SUPER_ACTIVE.get()) == 14;
                    if (!rejectedEmptyAttack) serverFailure = "Insufficient Staff budget changed the action or was consumed";
                    p.setData(ModAttachmentTypes.SUPER_ACTIVE.get(), Math.min(energy, 110));
                });
                stage++;
            }
            case 5 -> {
                if (!rejectedEmptyAttack) return;
                result.put("unfunded_heavy_kept_budget", true);
                NetworkHandler.sendToServer(new AbilityRequestPacket(5));
                stage++;
            }
            case 6 -> {
                if (presentation(mc.player) == cast) return;
                require(stopRequested, "late-tracked cast terminated after the server exhausted it");
                server.execute(() -> prepareSolar(server.getPlayerList().getPlayerByName("StaffCaster")));
                stage++;
            }
            case 7 -> {
                if (!solarReady) return;
                NetworkHandler.sendToServer(new AbilityRequestPacket(3));
                stage++;
            }
            case 8 -> {
                solarNativeDraws = actualDaybreakDraws(mc.player);
                if (solarNativeDraws <= 0) return;
                result.put("daybreak_native_held_passes", solarNativeDraws);
                capture = "daybreak-shared-held";
                stage++;
            }
            case 9 -> finish(mc, null);
        }
    }

    private static void prepare(ServerPlayer player) {
        GuardianAbilities.cancel(player);
        player.setGameMode(GameType.SURVIVAL);
        player.setInvulnerable(true);
        player.setData(ModAttachmentTypes.CLASS_CHOSEN.get(), true);
        player.setData(ModAttachmentTypes.GUARDIAN_CLASS.get(), GuardianClass.HUNTER);
        player.setData(ModAttachmentTypes.GUARDIAN_LOADOUT.get(), GuardianLoadout.empty(GuardianClass.HUNTER, GuardianElement.ARC));
        NativeSuperAnimations.select(player, 0);
        player.setData(ModAttachmentTypes.SUPER_CHARGE.get(), FistsRules.CHARGE);
        var level = player.serverLevel();
        level.setDayTime(6000);
        for (int x = -8; x <= 8; x++) {
            for (int z = -8; z <= 10; z++) level.setBlock(new BlockPos(x, FLOOR, z), Blocks.SMOOTH_STONE.defaultBlockState(), 3);
        }
        player.teleportTo(level, .5, FLOOR + 1, .5, 0, 0);
        com.atlanticpho.destiny2mod.armor.GuardianMovementEvents.sync(player, "");
        GuardianAbilities.sync(player);
    }

    private static void prepareSolar(ServerPlayer player) {
        GuardianAbilities.cancel(player);
        player.setData(ModAttachmentTypes.GUARDIAN_CLASS.get(), GuardianClass.WARLOCK);
        player.setData(ModAttachmentTypes.GUARDIAN_LOADOUT.get(), GuardianLoadout.empty(GuardianClass.WARLOCK, GuardianElement.SOLAR));
        var options = NativeSuperAnimations.options(GuardianClass.WARLOCK, GuardianElement.SOLAR);
        for (int i = 0; i < options.size(); i++) {
            if (options.get(i).inventoryHash() != DAYBREAK) continue;
            NativeSuperAnimations.select(player, i);
            player.setData(ModAttachmentTypes.SUPER_CHARGE.get(), FistsRules.CHARGE);
            com.atlanticpho.destiny2mod.armor.GuardianMovementEvents.sync(player, "");
            GuardianAbilities.sync(player);
            solarReady = true;
            return;
        }
        serverFailure = "Daybreak selection is missing";
    }

    private static int actualDaybreakDraws(AbstractClientPlayer actor) {
        try {
            var captureClass = Class.forName("com.atlanticpho.destiny2mod.client.render.NativeSkillHeldSourceCapture");
            var receipt = captureClass.getDeclaredMethod("diagnosticDraws");
            receipt.setAccessible(true);
            int passes = 0;
            for (var draw : (Iterable<?>) receipt.invoke(null)) {
                var held = invoke(draw, "held");
                if ((int) invoke(held, "ownerId") != actor.getId()
                        || (long) invoke(held, "inventoryHash") != DAYBREAK
                        || !invoke(draw, "model").equals("80C34CE1")) continue;
                passes += (int) invoke(draw, "submittedPasses");
            }
            return passes;
        } catch (ReflectiveOperationException error) {
            throw new IllegalStateException("Cannot read the actual shared held submission", error);
        }
    }

    private static Object invoke(Object target, String name) throws ReflectiveOperationException {
        var method = target.getClass().getDeclaredMethod(name);
        method.setAccessible(true);
        return method.invoke(target);
    }

    @SubscribeEvent public static void serverTick(ServerTickEvent.Post event) {
        if (!HOST || done) return;
        var server = event.getServer();
        var p = server.getPlayerList().getPlayerByName("StaffCaster");
        var viewer = server.getPlayerList().getPlayerByName("StaffViewer");
        if (p == null || viewer == null) return;
        if (!viewerReady) {
            viewer.setGameMode(GameType.SPECTATOR);
            viewer.teleportTo(p.serverLevel(), 160, FLOOR + 4, 160, 90, 0);
            viewerReady = true;
        }
        if (stopRequested && server.tickRateManager().tickrate() != 20 && p.getData(ModAttachmentTypes.SUPER_ACTIVE.get()) == 0)
            server.tickRateManager().setTickRate(20);
        var staff = ArcClassAbilities.trackingAction(p);
        if (staff == null) return;
        if (staff.action() == 28 && stage < 4) server.tickRateManager().setTickRate(2);
        if (staff.action() == 29 && !stopRequested) {
            server.tickRateManager().setTickRate(8);
            viewer.teleportTo(p.serverLevel(), -3.5, FLOOR + 2.2, 5.5, -142, 14);
            stopRequested = true;
        }
    }

    private static void observer(Minecraft mc) {
        var owner = mc.level.players().stream().filter(p -> p.getGameProfile().getName().equals("StaffCaster")).findFirst().orElse(null);
        if (owner == null || mc.screen != null) return;
        long seen = presentation(owner);
        if (stage == 0 && seen != 0) {
            cast = seen;
            require(cast == GuardianActionIdentity.cast(GuardianActionClient.actionInstance(owner)), "same server cast and tracked action");
            result.put("late_tracked_cast", cast);
            result.put("late_tracked_age", NativeArcStaffEnergyPresentation.snapshot(owner).get("elapsed_seconds"));
            result.put("late_tracked_action", GuardianActionClient.actionKind(owner));
            stage++;
        } else if (stage == 1 && mc.level.hasChunkAt(BlockPos.containing(owner.position()))) {
            var state = NativeArcStaffEnergyPresentation.snapshot(owner);
            if (!Boolean.TRUE.equals(state.get("actual_main_TP_draw"))) return;
            result.put("visible_staff_draw_passes", state.get("native_mesh_submitted_passes"));
            capture = "staff-late-tracking";
            stage++;
        } else if (stage == 2 && seen == 0) {
            result.put("released_at_natural_end", true);
            finish(mc, null);
        }
    }

    private static long presentation(AbstractClientPlayer actor) {
        return ((Number) NativeArcStaffEnergyPresentation.snapshot(actor).getOrDefault("paid_cast", 0L)).longValue();
    }

    private static long generation() {
        return ((Number) NativeSolarMcRenderer.resourceSnapshot().get("generation")).longValue();
    }

    @SubscribeEvent public static void picture(RenderFrameEvent.Post event) {
        if (done || capture == null) return;
        var mc = Minecraft.getInstance();
        try (var image = Screenshot.takeScreenshot(mc.getMainRenderTarget())) {
            image.writeToFile(mc.gameDirectory.toPath().resolve(capture + ".png"));
            capture = null;
        } catch (Exception failure) {
            finish(mc, failure);
        }
    }

    private static void finish(Minecraft mc, Throwable failure) {
        if (done) return;
        done = true;
        result.put("passed", failure == null);
        result.put("stage", stage);
        if (failure != null) {
            result.put("failure", failure.toString());
            Destiny2Mod.LOGGER.error("Arc Staff validation failed", failure);
        }
        try {
            Files.writeString(mc.gameDirectory.toPath().resolve("staff-result.json"), new GsonBuilder().setPrettyPrinting().create().toJson(result));
        } catch (Exception error) {
            Destiny2Mod.LOGGER.error("Could not write Staff result", error);
        }
        mc.stop();
    }

    private static void require(boolean condition, String message) {
        if (!condition) throw new IllegalStateException(message);
    }

    private ArcStaffLifecycleSmoke() {}
}
