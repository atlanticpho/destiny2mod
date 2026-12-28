package com.atlanticpho.destiny2mod.gametest;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.atlanticpho.destiny2mod.ability.*;
import com.atlanticpho.destiny2mod.armor.GuardianClass;
import com.atlanticpho.destiny2mod.client.GuardianActionClient;
import com.atlanticpho.destiny2mod.client.gui.GuardianClassScreen;
import com.atlanticpho.destiny2mod.client.render.NativeFistsHostFacts;
import com.atlanticpho.destiny2mod.client.render.NativeSolarMcRenderer;
import com.atlanticpho.destiny2mod.light.ModAttachmentTypes;
import com.atlanticpho.destiny2mod.network.*;
import com.google.gson.GsonBuilder;
import java.nio.file.Files;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.screens.AccessibilityOnboardingScreen;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.IronGolem;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderFrameEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import org.lwjgl.opengl.GL;
import org.lwjgl.opengl.GL15;
import org.lwjgl.opengl.GL33;
import static com.atlanticpho.destiny2mod.ability.FistsRules.*;

/** Exercises the ordinary ability protocol, resource reload and a second real client. */
@EventBusSubscriber(modid=Destiny2Mod.MODID, value=Dist.CLIENT)
public final class FistsLifecycleClientSmoke {
    private static final String ROLE = System.getProperty("destiny2mod.fistsLifecycleSmoke", "");
    private static final boolean HOST = ROLE.equals("host");
    private static final int PORT = 25592;
    private static final int FLOOR = 176;
    private static final List<Map<String, Object>> evidence = new ArrayList<>();
    private static final Queue<String> pictures = new ArrayDeque<>();
    private static final Map<String, Object> serverEvidence = new LinkedHashMap<>();
    private static volatile boolean ready, lowered, tracking, aftershockPassed, reloadRateSet;
    private static volatile String failure;
    private static IronGolem target;
    private static int stage, lastShot, pulseCount;
    private static int timeoutStage = -1;
    private static long stageSince;
    private static long cast, generation, reloadStarted, landingTick;
    private static float previousHealth;
    private static CompletableFuture<Void> reload;
    private static boolean done, remoteCastSeen, remoteAttackSeen, remoteLandingSeen;

    private static final int PERF_FRAMES = 9;
    private static final int[] gpuStart = new int[PERF_FRAMES];
    private static final int[] gpuEnd = new int[PERF_FRAMES];
    private static final long[] cpuNanos = new long[PERF_FRAMES];
    private static final List<Map<String, Object>> frameSamples = new ArrayList<>();
    private static Map<String, Object> resourcesBeforeCast;
    private static long cpuStart;
    private static int samplesStarted, samplesRead;
    private static boolean gpuSupported, sampleOpen, reloadCaptured, pulsePictureQueued;

    @SubscribeEvent public static void tick(ClientTickEvent.Post event) {
        if (ROLE.isEmpty() || done) return;
        var mc = Minecraft.getInstance();
        if (mc.screen instanceof AccessibilityOnboardingScreen) mc.screen.onClose();
        if (!HOST && mc.screen instanceof GuardianClassScreen) mc.setScreen(null);
        mc.options.pauseOnLostFocus = false;
        try {
            if (failure != null) throw new IllegalStateException(failure);
            long now = System.nanoTime();
            if (timeoutStage != stage) {
                timeoutStage = stage;
                stageSince = now;
            }
            if (now - stageSince > 240_000_000_000L) throw new IllegalStateException("Timed out at stage " + stage);
            if (mc.player == null || mc.level == null || mc.getOverlay() != null) return;
            if (HOST) host(mc);
            else observer(mc);
        } catch (Throwable error) {
            finish(mc, error);
        }
    }

    private static void host(Minecraft mc) {
        var server = mc.getSingleplayerServer();
        if (server == null) return;
        var player = mc.player;
        switch (stage) {
            case 0 -> {
                mc.setScreen(null);
                gpuSupported = GL.getCapabilities().OpenGL33
                    && GL15.glGetQueryi(GL33.GL_TIMESTAMP, GL15.GL_QUERY_COUNTER_BITS) > 0;
                if (gpuSupported) {
                    GL15.glGenQueries(gpuStart);
                    GL15.glGenQueries(gpuEnd);
                }
                server.setUsesAuthentication(false);
                require(server.publishServer(GameType.SURVIVAL, false, PORT), "LAN is listening");
                var uuid = player.getUUID();
                server.execute(() -> prepare(Objects.requireNonNull(server.getPlayerList().getPlayer(uuid))));
                stage++;
            }
            case 1 -> {
                if (!ready || !tracking) return;
                resourcesBeforeCast = staticResourceCounts();
                request(3);
                stage++;
            }
            case 2 -> {
                long current = presentation(player);
                if (current == 0 || GuardianActionClient.actionKind(player) != IDLE || samplesRead < PERF_FRAMES) return;
                if (!reloadCaptured) {
                    evidence.add(Map.of("first_use_frames", frameSamples, "static_before_cast", resourcesBeforeCast,
                        "static_after_cast", staticResourceCounts()));
                    pictures.add("active-before-reload");
                    reloadCaptured = true;
                }
                if (!pictures.isEmpty()) return;
                if (!reloadRateSet) {
                    server.execute(() -> {
                        server.tickRateManager().setTickRate(2);
                        reloadRateSet = true;
                    });
                    return;
                }
                cast = current;
                generation = generation();
                reloadStarted = System.nanoTime();
                reload = mc.reloadResourcePacks();
                stage++;
            }
            case 3 -> {
                if (!reload.isDone()) return;
                reload.join();
                if (generation() <= generation || presentation(player) != cast) return;
                evidence.add(Map.of("generation_before", generation, "generation_after", generation(),
                    "same_cast", cast, "reload_ms", (System.nanoTime() - reloadStarted) / 1_000_000.0));
                pictures.add("active-after-reload");
                var uuid = player.getUUID();
                server.execute(() -> {
                    server.tickRateManager().setTickRate(20);
                    prepareSlam(Objects.requireNonNull(server.getPlayerList().getPlayer(uuid)));
                });
                stage++;
            }
            case 4 -> {
                if (!lowered || !player.onGround()) return;
                request(6);
                stage++;
            }
            case 5 -> {
                int action = GuardianActionClient.actionKind(player);
                if (action == SLAM_FLIGHT && lastShot == 0) {
                    pictures.add("ground-slam");
                    lastShot = action;
                }
                if (action == SLAM_LANDING && lastShot != action) {
                    pictures.add("landed");
                    lastShot = action;
                }
                if (aftershockPassed && !pulsePictureQueued) {
                    pictures.add("aftershock-after-end");
                    pulsePictureQueued = true;
                }
                if (!aftershockPassed || !pictures.isEmpty()) return;
                evidence.add(Map.copyOf(serverEvidence));
                finish(mc, null);
            }
        }
    }

    private static void prepare(ServerPlayer p) {
        GuardianAbilities.cancel(p);
        p.setGameMode(GameType.SURVIVAL);
        p.setInvulnerable(true);
        p.setData(ModAttachmentTypes.CLASS_CHOSEN.get(), true);
        p.setData(ModAttachmentTypes.GUARDIAN_CLASS.get(), GuardianClass.TITAN);
        p.setData(ModAttachmentTypes.GUARDIAN_LOADOUT.get(), GuardianLoadout.empty(GuardianClass.TITAN, GuardianElement.ARC));
        p.setData(ModAttachmentTypes.ARC_SUPER.get(), 0);
        p.setData(ModAttachmentTypes.SUPER_CHARGE.get(), CHARGE);
        var level = p.serverLevel();
        level.setDayTime(6000);
        level.getGameRules().getRule(GameRules.RULE_DOMOBSPAWNING).set(false, p.server);
        for (int x = -8; x <= 8; x++) {
            for (int z = -8; z <= 10; z++) level.setBlock(new BlockPos(x, FLOOR, z), Blocks.SMOOTH_STONE.defaultBlockState(), 3);
        }
        p.teleportTo(level, .5, FLOOR + 1, .5, 0, 70);
        GuardianAbilities.sync(p);
        ready = true;
    }

    private static void prepareSlam(ServerPlayer p) {
        try {
            require(FistsAbilities.trackingAction(p).action() == IDLE, "reload completed during paid idle");
            p.setData(ModAttachmentTypes.SUPER_ACTIVE.get(), SLAM_COST);
            GuardianAbilities.request(p, 6);
            require(FistsAbilities.trackingAction(p).action() == IDLE
                && p.getData(ModAttachmentTypes.SUPER_ACTIVE.get()) == SLAM_COST, "unfunded slam keeps energy");
            p.setData(ModAttachmentTypes.SUPER_ACTIVE.get(), SLAM_COST + SLAM + LAND + 5);
            target = EntityType.IRON_GOLEM.create(p.serverLevel());
            target.setNoAi(true);
            target.setPos(1.5, FLOOR + 1, 2.5);
            target.getAttribute(Attributes.MAX_HEALTH).setBaseValue(200);
            target.setHealth(200);
            p.serverLevel().addFreshEntity(target);
            previousHealth = target.getHealth();
            lowered = true;
        } catch (Throwable error) {
            failure = error.toString();
        }
    }

    @SubscribeEvent public static void serverTick(ServerTickEvent.Post event) {
        if (!HOST || !ready || done || failure != null) return;
        var server = event.getServer();
        var p = server.getPlayerList().getPlayerByName("FistsCaster");
        var viewer = server.getPlayerList().getPlayerByName("FistsViewer");
        if (p == null) return;
        var action = FistsAbilities.trackingAction(p);
        try {
            if (!tracking && viewer != null) {
                viewer.setGameMode(GameType.SPECTATOR);
                viewer.teleportTo(p.serverLevel(), 160, FLOOR + 4, 160, 90, 0);
                tracking = true;
            }
            if (!lowered || target == null) return;
            long now = p.level().getGameTime();
            if (viewer != null && action != null && action.action() == SLAM_FLIGHT && landingTick == 0 && !serverEvidence.containsKey("late_tracking")) {
                viewer.teleportTo(p.serverLevel(), 6.5, FLOOR + 4, 7.5, 139, 18);
                serverEvidence.put("late_tracking", action.instance());
            }
            if (action != null && action.action() == SLAM_LANDING && landingTick == 0) {
                landingTick = now;
                require(target.getHealth() < previousHealth, "actual slam damages target");
                serverEvidence.put("landing_damage", previousHealth - target.getHealth());
                previousHealth = target.getHealth();
            }
            if (landingTick == 0 || now <= landingTick || (now - landingTick) % AFTERSHOCK_INTERVAL != 0) return;
            if (++pulseCount > AFTERSHOCK_COUNT) return;
            require(target.getHealth() < previousHealth, "aftershock " + pulseCount + " damages target on its scheduled tick");
            serverEvidence.put("pulse_" + pulseCount, Map.of("tick", now - landingTick, "damage", previousHealth - target.getHealth(),
                "active", p.getData(ModAttachmentTypes.SUPER_ACTIVE.get())));
            previousHealth = target.getHealth();
            if (pulseCount == AFTERSHOCK_COUNT) {
                require(p.getData(ModAttachmentTypes.SUPER_ACTIVE.get()) == 0, "last pulse survived natural END");
                aftershockPassed = true;
            }
        } catch (Throwable error) {
            failure = error.toString();
        }
    }

    private static void observer(Minecraft mc) {
        if (mc.screen != null) return;
        var owner = mc.level.players().stream().filter(p -> p.getGameProfile().getName().equals("FistsCaster")).findFirst().orElse(null);
        if (owner == null) return;
        long current = presentation(owner);
        int action = GuardianActionClient.actionKind(owner);
        if (current > 0 && !remoteCastSeen) {
            remoteCastSeen = true;
            cast = current;
        }
        if (current == cast && cast > 0 && action == SLAM_FLIGHT && !remoteAttackSeen) {
            var motion = GuardianActionClient.motion(owner);
            require(motion != null && !motion.definition().clip().isEmpty(), "late-tracked heavy has a body clip");
            evidence.add(Map.of("late_tracking_cast", cast, "action", action, "clip", motion.definition().clip()));
            pictures.add("late-tracked-slam");
            remoteAttackSeen = true;
        }
        if (remoteAttackSeen && action == SLAM_LANDING && !remoteLandingSeen) {
            pictures.add("late-tracked-landing");
            remoteLandingSeen = true;
        }
        if (remoteLandingSeen && action == 0 && !pulsePictureQueued) {
            pictures.add("late-tracked-after-end");
            pulsePictureQueued = true;
        }
        if (pulsePictureQueued && pictures.isEmpty()) finish(mc, null);
    }

    private static long presentation(AbstractClientPlayer actor) {
        String uuid = actor.getUUID().toString();
        for (var row : NativeFistsHostFacts.snapshot()) {
            if (uuid.equals(row.get("actual_owner_uuid")) && row.containsKey("actual_complete_owner")) {
                return ((Number)row.get("parent_cast")).longValue();
            }
        }
        return 0;
    }

    private static long generation() { return ((Number)NativeSolarMcRenderer.resourceSnapshot().get("generation")).longValue(); }
    private static void request(int slot) { NetworkHandler.sendToServer(new AbilityRequestPacket(slot)); }
    private static void require(boolean condition, String message) {
        if (!condition) throw new IllegalStateException(message);
    }

    private static Map<String, Object> staticResourceCounts() {
        var snapshot = NativeSolarMcRenderer.resourceSnapshot();
        var counts = new LinkedHashMap<String, Object>();
        for (String key : List.of("source_payload_reads", "source_payload_bytes", "source_programs",
            "source_textures", "source_model_buffers", "host_programs")) counts.put(key, snapshot.get(key));
        return counts;
    }

    @SubscribeEvent public static void beginSample(RenderFrameEvent.Pre event) {
        if (!HOST || done || stage != 2 || samplesStarted == PERF_FRAMES) return;
        // The first sample is the first rendered frame after PAID_START. Later samples
        // use the same frame boundaries. Screenshots run after sampling has finished.
        if (samplesStarted == 0 && !NativeFistsHostFacts.hasPendingOrLive()) return;
        sampleOpen = true;
        cpuStart = System.nanoTime();
        if (gpuSupported) GL33.glQueryCounter(gpuStart[samplesStarted], GL33.GL_TIMESTAMP);
    }

    private static void finishSample() {
        if (sampleOpen) {
            if (gpuSupported) GL33.glQueryCounter(gpuEnd[samplesStarted], GL33.GL_TIMESTAMP);
            cpuNanos[samplesStarted++] = System.nanoTime() - cpuStart;
            sampleOpen = false;
        }
        while (samplesRead < samplesStarted) {
            if (gpuSupported && GL15.glGetQueryObjecti(gpuEnd[samplesRead], GL15.GL_QUERY_RESULT_AVAILABLE) == 0) break;
            var sample = new LinkedHashMap<String, Object>();
            sample.put("frame", samplesRead + 1);
            sample.put("cpu_frame_wall_ms", cpuNanos[samplesRead] / 1_000_000.0);
            if (gpuSupported) {
                long elapsed = GL33.glGetQueryObjectui64(gpuEnd[samplesRead], GL15.GL_QUERY_RESULT)
                    - GL33.glGetQueryObjectui64(gpuStart[samplesRead], GL15.GL_QUERY_RESULT);
                sample.put("gpu_timestamp_span_ms", elapsed / 1_000_000.0);
            }
            frameSamples.add(sample);
            samplesRead++;
        }
    }

    @SubscribeEvent public static void picture(RenderFrameEvent.Post event) {
        if (HOST && !done) finishSample();
        if (ROLE.isEmpty() || done || pictures.isEmpty()) return;
        var mc = Minecraft.getInstance();
        try (var image = Screenshot.takeScreenshot(mc.getMainRenderTarget())) {
            image.writeToFile(mc.gameDirectory.toPath().resolve(pictures.remove() + ".png"));
        } catch (Throwable error) {
            finish(mc, error);
        }
    }

    private static void finish(Minecraft mc, Throwable error) {
        if (done) return;
        done = true;
        if (HOST && gpuSupported) {
            GL15.glDeleteQueries(gpuStart);
            GL15.glDeleteQueries(gpuEnd);
        }
        try {
            var result = new LinkedHashMap<String, Object>();
            result.put("role", ROLE);
            result.put("passed", error == null);
            result.put("stage", stage);
            result.put("evidence", evidence);
            if (error != null) result.put("failure", error.toString());
            Files.writeString(mc.gameDirectory.toPath().resolve("fists-result.json"),
                new GsonBuilder().setPrettyPrinting().create().toJson(result));
        } catch (Exception writeError) {
            Destiny2Mod.LOGGER.error("Could not write Fists validation result", writeError);
        }
        if (error != null) Destiny2Mod.LOGGER.error("Fists validation failed", error);
        mc.stop();
    }

    private FistsLifecycleClientSmoke() {}
}
