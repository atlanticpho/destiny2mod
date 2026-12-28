package com.atlanticpho.destiny2mod.gametest;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.atlanticpho.destiny2mod.client.ghost.GhostClient;
import com.atlanticpho.destiny2mod.ghost.*;
import com.atlanticpho.destiny2mod.patrol.*;
import com.atlanticpho.destiny2mod.enemy.EnemyEntities;
import com.atlanticpho.destiny2mod.workshop.Workshop;
import java.util.*;
import net.minecraft.client.*;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.*;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;

/** Opt-in integration/client rendering probe, confined to build/ghost-client-smoke. */
@EventBusSubscriber(modid = Destiny2Mod.MODID, value = Dist.CLIENT)
public final class GhostClientSmoke {
    private static boolean prepared;
    private static volatile boolean ready;
    private static volatile String failure;
    private static volatile PatrolData.Site site;
    private static int ticks, startup, phase, phaseStart;
    private static volatile int balance;
    private static boolean eyeOpenCaptured, eyeBlinkCaptured, holsterCaptured, handReadyCaptured;
    @SubscribeEvent public static void eyeFrames(net.neoforged.neoforge.client.event.RenderGuiEvent.Post event) {
        if (!Boolean.getBoolean("destiny2mod.ghostClientSmoke")) return;
        if (phase == 1 && !handReadyCaptured && ticks - phaseStart > 14
                && "80A8A04F".equals(com.atlanticpho.destiny2mod.client.ghost.GhostHands.currentClip())) {
            capture(Minecraft.getInstance(), "native-hand-ready"); handReadyCaptured = true;
        }
        if (phase == 1 && !holsterCaptured && GhostClient.ownGhost() != null && !com.atlanticpho.destiny2mod.client.ghost.GhostFirstPerson.hidesHands(0)) {
            capture(Minecraft.getInstance(), "native-holster"); holsterCaptured = true;
        }
        if (phase != 17) return;
        var mc = Minecraft.getInstance(); var ghost = GhostClient.ownGhost();
        var model = com.atlanticpho.destiny2mod.client.ghost.GhostNativeAssets.current();
        if (ghost == null || model == null) return;
        var playback = com.atlanticpho.destiny2mod.client.ghost.GhostPlayback.sample(ghost, model, mc.getTimer().getGameTimeDeltaPartialTick(false));
        float threshold = model.eyes().get(playback.role()).sample(playback.seconds(), playback.loop());
        if (!eyeOpenCaptured && threshold < .001f) { capture(mc, "eye-open-native"); eyeOpenCaptured = true; }
        if (!eyeBlinkCaptured && threshold > .85f) {
            capture(mc, "eye-blink-native"); eyeBlinkCaptured = true;
            Destiny2Mod.LOGGER.info("[GhostSmoke] native eyelid captured role={} seconds={} threshold={}", playback.role(), playback.seconds(), threshold);
        }
    }
    private static final Set<String> audioSources = java.util.concurrent.ConcurrentHashMap.newKeySet();
    @SubscribeEvent public static void sound(net.neoforged.neoforge.client.event.sound.PlaySoundSourceEvent event) {
        if (!Boolean.getBoolean("destiny2mod.ghostClientSmoke")) return;
        if (event.getSound().getLocation().toString().startsWith("destiny2mod:ghost.native_")) {
            audioSources.add(event.getSound().getLocation().toString());
            Destiny2Mod.LOGGER.info("[GhostSmoke] native audio channel {}", event.getSound().getLocation());
        }
    }
    private static void check(boolean value, String message) { if (!value) throw new IllegalStateException(message); }
    @SubscribeEvent public static void tick(ClientTickEvent.Post event) {
        if (!Boolean.getBoolean("destiny2mod.ghostClientSmoke")) return;
        var mc = Minecraft.getInstance(); mc.noRender = false; mc.options.pauseOnLostFocus = false;
        if (mc.screen instanceof net.minecraft.client.gui.screens.AccessibilityOnboardingScreen) { mc.screen.onClose(); return; }
        if (mc.player == null || mc.level == null || mc.getSingleplayerServer() == null) { if (++startup > 2400) mc.stop(); return; }
        if (failure != null) { Destiny2Mod.LOGGER.error("[GhostSmoke] FAIL {}", failure); mc.stop(); return; }
        if (!prepared) {
            prepared = true; mc.options.renderDistance().set(6); mc.options.framerateLimit().set(60); mc.options.fov().set(70);
            mc.options.guiScale().set(2); mc.options.hideGui = false; mc.options.setCameraType(CameraType.FIRST_PERSON);
            mc.player.getInventory().selected = 0;
            mc.options.tutorialStep = net.minecraft.client.tutorial.TutorialSteps.NONE; mc.getTutorial().setStep(net.minecraft.client.tutorial.TutorialSteps.NONE);
            server(mc, p -> {
                var l = p.serverLevel(); l.setDayTime(6000); l.setWeatherParameters(60000, 0, false, false);
                l.getGameRules().getRule(net.minecraft.world.level.GameRules.RULE_DOMOBSPAWNING).set(false, l.getServer());
                var old = new ArrayList<net.minecraft.world.entity.Entity>();
                for (var e : l.getAllEntities()) if (!(e instanceof ServerPlayer)) old.add(e); old.forEach(net.minecraft.world.entity.Entity::discard);
                for (int x = -12; x <= 18; x++) for (int z = -12; z <= 12; z++) {
                    l.setBlock(new BlockPos(x, 79, z), Blocks.SMOOTH_STONE.defaultBlockState(), 2);
                    for (int y = 80; y <= 88; y++) l.setBlock(new BlockPos(x, y, z), Blocks.AIR.defaultBlockState(), 2);
                }
                p.setGameMode(GameType.CREATIVE); p.setData(com.atlanticpho.destiny2mod.light.ModAttachmentTypes.CLASS_CHOSEN.get(), true);
                p.getInventory().clearContent(); p.getInventory().selected = 0;
                var gun = new ItemStack(com.atlanticpho.destiny2mod.registry.ModRegistry.MOUNTAINTOP_GUN.get());
                gun.set(com.atlanticpho.destiny2mod.component.ModDataComponents.GUN_AMMO.get(), 1);
                p.getInventory().setItem(0, gun);
                p.teleportTo(l, .5, 80, 3.5, 180, 18);
                site = new PatrolData.Site(UUID.randomUUID(), new BlockPos(-4, 80, 0), new BlockPos(0, 80, 0), new BlockPos(4, 80, 0), new BlockPos(8, 80, 0), new BlockPos(16, 80, 0));
                var d = PatrolData.get(l); d.tasks.clear(); d.sites.clear(); d.cooldowns.clear(); d.sites.put(site.id(), site);
                var task = new PatrolData.Task(p.getUUID(), site.id(), 1); d.tasks.put(p.getUUID(), task); d.setDirty();
                marker(p, site.beacon(), 0, 0); marker(p, site.first(), 1, 0);
                p.inventoryMenu.broadcastChanges(); ready = true;
            }); return;
        }
        if (!ready) return;
        if (mc.screen != null && phase != 6 && phase != 23) mc.setScreen(null);
        if (++ticks > 1800) { failure = "timeout phase=" + phase; return; }
        int elapsed = ticks - phaseStart;
        try {
            if (phase == 0 && elapsed > 30 && Boolean.getBoolean("destiny2mod.ghostThirdPersonOnly")) {
                server(mc,p->{p.serverLevel().setDayTime(6000);p.teleportTo(p.serverLevel(),.5,80,3.5,180,0);});
                mc.options.setCameraType(CameraType.THIRD_PERSON_FRONT);mc.options.hideGui=true;
                click(GhostClient.SUMMON);next(30);
            } else if (phase == 0 && elapsed > 30) { click(GhostClient.SUMMON); next(1); }
            else if (phase == 1 && elapsed > 35) {
                var assets = com.atlanticpho.destiny2mod.client.ghost.GhostNativeAssets.current();
                check(assets != null && assets.clips().size() == 6 && assets.layers().length == 2, "native Generalist model, six clips and custom surfaces loaded");
                check(com.atlanticpho.destiny2mod.client.ghost.GhostEyeMaterial.ready(), "original eye parallax shader loaded");
                check(assets.eyes().size() == 6, "all six source eye curves loaded with the pose clocks");
                check(assets.geometry().tangentCount() == 35, "original eye tangents loaded");
                check(GhostClient.ownGhost() != null, "Tab key must spawn tracked Ghost on client");
                check(com.atlanticpho.destiny2mod.client.ghost.GhostFirstPerson.hidesHands(0), "native gun is hidden after its put-away clip completes");
                check(com.atlanticpho.destiny2mod.client.ghost.GhostHands.ownsProjection(GhostClient.ownGhost()), "joint Ghost rig owns first-person projection");
                check(java.util.Set.of("80A8A039", "80A8A062", "80A8A063", "80A8A075", "80A8A064").contains(com.atlanticpho.destiny2mod.client.ghost.GhostHands.currentClip()), "original ghost selector idle branch plays");
                var runner = com.atlanticpho.destiny2mod.api.TimelessAPI.getGunDisplay(mc.player.getMainHandItem()).orElseThrow().getAnimationStateMachine().getAnimationController().getAnimation(0);
                while (runner.getTransitionTo() != null) runner = runner.getTransitionTo();
                check(runner.getAnimation().name.startsWith("native."), "Ghost holster uses original selected weapon clip");
                Destiny2Mod.LOGGER.info("[GhostSmoke] native put-away {} duration={}", runner.getAnimation().name, runner.getAnimation().getMaxEndTimeS());
                capture(mc, "idle");
                server(mc, p -> {
                    var level = p.serverLevel(); level.setDayTime(18000);
                    for (int x = -10; x <= 10; x++) for (int z = -10; z <= 10; z++)
                        level.setBlock(new BlockPos(x, 84, z), Blocks.BLACK_CONCRETE.defaultBlockState(), 2);
                    for (int y = 80; y < 84; y++) for (int i = -10; i <= 10; i++) {
                        level.setBlock(new BlockPos(-10, y, i), Blocks.BLACK_CONCRETE.defaultBlockState(), 2);
                        level.setBlock(new BlockPos(10, y, i), Blocks.BLACK_CONCRETE.defaultBlockState(), 2);
                        level.setBlock(new BlockPos(i, y, -10), Blocks.BLACK_CONCRETE.defaultBlockState(), 2);
                        level.setBlock(new BlockPos(i, y, 10), Blocks.BLACK_CONCRETE.defaultBlockState(), 2);
                    }
                }); next(15);
            } else if (phase == 15 && elapsed > 70) {
                var pos = GhostClient.ownGhost().blockPosition();
                int sky = mc.level.getBrightness(net.minecraft.world.level.LightLayer.SKY, pos);
                int block = mc.level.getBrightness(net.minecraft.world.level.LightLayer.BLOCK, pos);
                check(sky == 0 && block == 0, "dark-room light must be zero: sky=" + sky + " block=" + block);
                capture(mc, "idle-dark");
                Destiny2Mod.LOGGER.info("[GhostSmoke] dark material reference: sky={} block={}", sky, block);
                // A disposable client-only camera observes the owner-facing eye
                // from the side without rotating/moving the owner or the Ghost.
                var ghost = GhostClient.ownGhost();
                Vec3 target = ghost.position();
                Vec3 front = mc.player.getEyePosition().subtract(target).normalize();
                Vec3 side = new Vec3(front.z, 0, -front.x).normalize();
                Vec3 eye = target.add(front.scale(.5)).add(side.scale(.25)).add(0, .08, 0);
                var camera = new net.minecraft.world.entity.decoration.ArmorStand(mc.level, eye.x, eye.y, eye.z);
                camera.setPos(eye.x, eye.y - camera.getEyeHeight(), eye.z);
                Vec3 look = target.subtract(eye).normalize();
                camera.setYRot((float) Math.toDegrees(Math.atan2(-look.x, look.z)));
                camera.setYHeadRot(camera.getYRot()); camera.yHeadRotO = camera.getYRot();
                camera.setXRot((float) -Math.toDegrees(Math.asin(look.y)));
                camera.setOldPosAndRot(); mc.setCameraEntity(camera); next(17);
            } else if (phase == 17 && elapsed > 200 && !(eyeOpenCaptured && eyeBlinkCaptured)) {
                throw new IllegalStateException("native eye blink not observed within three idle loops");
            } else if (phase == 17 && elapsed > 20 && eyeOpenCaptured && eyeBlinkCaptured) {
                Destiny2Mod.LOGGER.info("[GhostSmoke] PASS original eyelid curve playback and actual open/blink frame captures");
                capture(mc, "eye-oblique-dark"); mc.setCameraEntity(mc.player);
                server(mc, p -> {
                    var level = p.serverLevel(); level.setDayTime(6000);
                    for (int x = -10; x <= 10; x++) for (int z = -10; z <= 10; z++)
                        level.setBlock(new BlockPos(x, 84, z), Blocks.AIR.defaultBlockState(), 2);
                    for (int y = 80; y < 84; y++) for (int i = -10; i <= 10; i++) {
                        level.setBlock(new BlockPos(-10, y, i), Blocks.AIR.defaultBlockState(), 2);
                        level.setBlock(new BlockPos(10, y, i), Blocks.AIR.defaultBlockState(), 2);
                        level.setBlock(new BlockPos(i, y, -10), Blocks.AIR.defaultBlockState(), 2);
                        level.setBlock(new BlockPos(i, y, 10), Blocks.AIR.defaultBlockState(), 2);
                    }
                }); next(16);
            } else if (phase == 16 && elapsed > 40) {
                var aimed = GhostInteraction.target(mc.player);
                check(aimed != null && site.id().equals(aimed.siteId()) && aimed.scanIndex() == 0, "station identity and scan index reach client via entity tracking");
                var context = GhostInteraction.Context.client(com.atlanticpho.destiny2mod.client.patrol.PatrolClient.state);
                check(GhostInteraction.action(mc.player, aimed, context) == GhostInteraction.Action.SCAN, "current point offers start scan");
                var future = mc.level.getEntitiesOfClass(PatrolStationEntity.class, mc.player.getBoundingBox().inflate(12), e -> e.kind() == 1 && e.scanIndex() == 1);
                check(future.size() == 1 && GhostInteraction.action(mc.player, future.getFirst(), context) == GhostInteraction.Action.ORDER, "future point displays ordered-scan hint on client");
                click(GhostClient.INTERACT); next(2);
            } else if (phase == 2 && elapsed == 15) {
                check("80A8A03A".equals(com.atlanticpho.destiny2mod.client.ghost.GhostHands.currentClip()), "held scan uses original cast_exit");
                check(com.atlanticpho.destiny2mod.client.ghost.GhostHands.ownsProjection(GhostClient.ownGhost()), "release clip retains the unique joint Ghost projection");
                capture(mc, "scan-start");
            } else if (phase == 2 && elapsed == 35) {
                check(!com.atlanticpho.destiny2mod.client.ghost.GhostHands.ownsProjection(GhostClient.ownGhost()), "completed release transfers projection to world renderer");
                check(com.atlanticpho.destiny2mod.client.ghost.GhostTravel.departures>0,"hand core captured and world flight started");
                check(com.atlanticpho.destiny2mod.client.mobility.NativePresentationEffects.scanDraws==0,"scan beam must wait for flight and native scan entry");
                capture(mc,"travel-before-scan");
                check(GhostInteraction.action(mc.player, GhostInteraction.target(mc.player), GhostInteraction.Context.client(com.atlanticpho.destiny2mod.client.patrol.PatrolClient.state)) == GhostInteraction.Action.SCANNING, "active scan hint suppresses restart prompt");
                var ghost = GhostClient.ownGhost(); long started = ghost.phaseStarted(); click(GhostClient.INTERACT);
                server(mc, p -> check(GhostService.current(p).phaseStarted() == started, "repeat E cannot restart native animation clock"));
            } else if (phase == 2 && elapsed > 90) {
                var ghost = GhostClient.ownGhost(); check(ghost != null && ghost.phase() == GhostEntity.SCANNING && ghost.scanTicks() > 0, "E payload starts authoritative scan");
                var frame=com.atlanticpho.destiny2mod.client.ghost.GhostWorldPose.sample(ghost,com.atlanticpho.destiny2mod.client.ghost.GhostNativeAssets.current(),0);
                check(frame.scanReady(),"scan entry finishes before sustained beam");
                capture(mc, "scanning"); server(mc, p -> p.teleportTo(p.serverLevel(), 6.5, 80, 3.5, 180, 18)); next(3);
                check(com.atlanticpho.destiny2mod.client.mobility.NativePresentationEffects.pixelVerified.contains(0),"source scan mesh changes real framebuffer pixels");
                if(Boolean.getBoolean("destiny2mod.requirePresentationShaders"))check(com.atlanticpho.destiny2mod.client.render.MeshShaders.isIrisShaderPackInUse(),"presentation shader pack active");
                check(com.atlanticpho.destiny2mod.client.mobility.NativePresentationEffects.pixelVerified.contains(4),"source directional scan material changes real framebuffer pixels");
                check(com.atlanticpho.destiny2mod.client.mobility.NativePresentationEffects.pixelVerified.contains(1),"source transmat material changes real framebuffer pixels");
            } else if (phase == 3 && elapsed > 30) {
                check(GhostClient.ownGhost().phase() == GhostEntity.PAUSED, "leaving radius pauses projected scan"); capture(mc, "paused");
                mc.options.guiScale().set(3); mc.resizeDisplay(); next(18);
            } else if (phase == 18 && elapsed > 10) {
                capture(mc, "paused-compact"); mc.options.guiScale().set(2); mc.resizeDisplay();
                server(mc, p -> p.teleportTo(p.serverLevel(), .5, 80, 3.5, 180, 18)); next(4);
            } else if (phase == 4 && elapsed > 20) {
                check(GhostClient.ownGhost().phase() == GhostEntity.SCANNING, "return to range resumes"); click(GhostClient.SUMMON); next(5);
            } else if (phase == 5 && elapsed > 30) {
                check(GhostClient.ownGhost() == null, "recall removes client entity");
                server(mc, p -> check(!PatrolData.get(p.serverLevel()).tasks.get(p.getUUID()).scanning, "recall stops progress"));
                mc.setScreen(new InventoryScreen(mc.player)); click(GhostClient.SUMMON); next(6);
            } else if (phase == 6 && elapsed > 10) {
                check(GhostClient.ownGhost() == null, "menu Tab must not summon"); mc.setScreen(null);
                check(GhostInteraction.action(mc.player, GhostInteraction.target(mc.player), GhostInteraction.Context.client(com.atlanticpho.destiny2mod.client.patrol.PatrolClient.state)) == GhostInteraction.Action.RESUME, "recall keeps a resume prompt and saved scan progress");
                // E now opens inventory while navigation is closed. Resume through Tab -> E.
                click(GhostClient.SUMMON); next(29);
            } else if (phase == 29 && elapsed > 35) {
                check(GhostClient.ownGhost() != null, "resume requires navigation open");
                click(GhostClient.INTERACT); next(7);
            } else if (phase == 7 && elapsed > 230) {
                var state = com.atlanticpho.destiny2mod.client.patrol.PatrolClient.state;
                check(state.getInt("Progress") == 1, "first point completes with preserved progress");
                check(GhostInteraction.action(mc.player, GhostInteraction.target(mc.player), GhostInteraction.Context.client(state)) == GhostInteraction.Action.COMPLETE, "finished point cannot offer another start");
                server(mc, p -> p.teleportTo(p.serverLevel(), 4.5, 80, 3.5, 180, 18)); next(8);
            } else if (phase == 8 && elapsed > 25) { click(GhostClient.INTERACT); next(9); }
            else if (phase == 9 && elapsed == 80) {
                mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);
                mc.player.setYRot(125); mc.player.setXRot(12);
            } else if (phase == 9 && elapsed == 95) {
                capture(mc, "third-person"); mc.options.setCameraType(CameraType.FIRST_PERSON);
            } else if (phase == 9 && elapsed > 330) {
                check(com.atlanticpho.destiny2mod.client.patrol.PatrolClient.state.getBoolean("Complete"), "second 15-second scan completes");
                server(mc, p -> {
                    balance = Workshop.balance(p); p.teleportTo(p.serverLevel(), 8.5, 80, 3.5, 180, 18);
                    for (int i = 0; i < 36; i++) p.getInventory().setItem(i, new ItemStack(Items.STONE, 64)); p.inventoryMenu.broadcastChanges();
                }); next(10);
            } else if (phase == 10 && elapsed > 25) {
                var target = GhostInteraction.target(mc.player);
                check(target != null && target.kind() == 2, "reward must be aimed at: player=" + mc.player.position() + " yaw=" + mc.player.getYRot() + " pitch=" + mc.player.getXRot() + " site=" + site.chest());
                capture(mc, "reward"); click(GhostClient.INTERACT); next(11);
            }
            else if (phase == 11 && elapsed > 25) {
                server(mc, p -> {
                    check(!PatrolData.get(p.serverLevel()).tasks.containsKey(p.getUUID()), "E dispatch closes task even with full bag");
                    var drops=p.serverLevel().getEntitiesOfClass(com.atlanticpho.destiny2mod.loot.LootItemEntity.class,p.getBoundingBox().inflate(12),e->p.getUUID().equals(e.getTarget()));
                    check(!drops.isEmpty(), "full bag keeps rewards on ground");
                    for(int i=0;i<drops.size();i++)p.getInventory().setItem(35-i,ItemStack.EMPTY);
                    drops.forEach(e->{e.setPos(p.position());e.setDeltaMovement(Vec3.ZERO);});
                    p.serverLevel().getEntitiesOfClass(com.atlanticpho.destiny2mod.loot.GlimmerPickupEntity.class,p.getBoundingBox().inflate(12),e->p.getUUID().equals(e.owner())).forEach(e->{e.setPos(p.position());e.setDeltaMovement(Vec3.ZERO);});
                    p.inventoryMenu.broadcastChanges();
                }); next(12);
            // The collected chest is gone: another E now summons a Sparrow by design.
            // Keep navigation open for the weapon-holster checks below.
            } else if (phase == 12 && elapsed > 20) { next(13); }
            else if (phase == 13 && elapsed > 25) {
                var assets = com.atlanticpho.destiny2mod.client.ghost.GhostNativeAssets.current();
                var expectedAudio = new HashSet<String>();
                assets.audio().values().forEach(markers -> markers.forEach(m -> expectedAudio.add(m.sound())));
                check(expectedAudio.size() == 6 && audioSources.containsAll(expectedAudio), "all six original audio events reached actual sound channels: " + audioSources);
                Destiny2Mod.LOGGER.info("[GhostSmoke] PASS original audio decoding and six native sound channels");
                Destiny2Mod.LOGGER.info("[GhostSmoke] PASS tracked station identity, ordered context hints, saved-progress resume and compact HUD capture");
                server(mc, p -> {
                    check(!PatrolData.get(p.serverLevel()).tasks.containsKey(p.getUUID()) && Workshop.balance(p) == balance + 120, "touch collects rewards without duplicate currency");
                    Destiny2Mod.LOGGER.info("[GhostSmoke] PASS Tab/E key pipeline, client entity tracking, scan pause/recall/resume, screen isolation, two scans and full-bag ground reward pickup");
                }); next(14);
            } else if (phase == 14 && elapsed > 20) {
                server(mc, p -> {
                    p.getInventory().selected = 0;
                    var gun = new ItemStack(com.atlanticpho.destiny2mod.registry.ModRegistry.MOUNTAINTOP_GUN.get());
                    gun.set(com.atlanticpho.destiny2mod.component.ModDataComponents.GUN_AMMO.get(), 1);
                    p.getInventory().setItem(0, gun); p.inventoryMenu.broadcastChanges();
                }); next(20);
            } else if (phase == 20 && elapsed > 40) {
                check(com.atlanticpho.destiny2mod.client.ghost.GhostFirstPerson.hidesHands(0), "weapon switching in navigation also holsters new weapon");
                capture(mc, "navigation-no-task");
                checkNativeStowed(mc);
                server(mc, p -> {
                    p.getInventory().setItem(1, p.getMainHandItem().copy()); p.getInventory().selected = 1;
                    p.inventoryMenu.broadcastChanges();
                });
                mc.player.getInventory().selected = 1; next(25);
            } else if (phase == 25 && elapsed > 40) {
                check(com.atlanticpho.destiny2mod.client.ghost.GhostFirstPerson.hidesHands(0), "same gun ID in another slot remains stowed");
                checkNativeStowed(mc);
                mc.options.keyUse.setDown(true); next(21);
            } else if (phase == 21 && elapsed == 5) {
                check("80A8A040".equals(com.atlanticpho.destiny2mod.client.ghost.GhostHands.currentClip()), "original joint put-away precedes gun draw");
                check(com.atlanticpho.destiny2mod.client.ghost.GhostHands.blocksWeapon(), "original Ghost put-away locks weapon");
                checkNativeStowed(mc); capture(mc, "native-hand-recall");
            } else if (phase == 21 && elapsed == 13) {
                check(!com.atlanticpho.destiny2mod.client.ghost.GhostFirstPerson.navigationActive(), "aim input recalls Ghost via real input pipeline");
                check(com.atlanticpho.destiny2mod.client.ghost.GhostFirstPerson.interceptGunInput(false), "draw blocks shooting until source clip finishes");
                var runner = com.atlanticpho.destiny2mod.api.TimelessAPI.getGunDisplay(mc.player.getMainHandItem()).orElseThrow().getAnimationStateMachine().getAnimationController().getAnimation(0);
                while (runner.getTransitionTo() != null) runner = runner.getTransitionTo();
                check(runner.getAnimation().name.equals("native.80a8a0fa"), "combat return plays source draw after hand recall");
                Destiny2Mod.LOGGER.info("[GhostSmoke] native draw {} duration={}", runner.getAnimation().name, runner.getAnimation().getMaxEndTimeS());
                capture(mc, "combat-draw");
            } else if (phase == 21 && elapsed > 55) {
                mc.options.keyUse.setDown(false);
                check(GhostClient.ownGhost() == null && !com.atlanticpho.destiny2mod.client.ghost.GhostFirstPerson.interceptGunInput(false), "combat unblocks after recall and source draw");
                check(mc.player.getMainHandItem().getOrDefault(com.atlanticpho.destiny2mod.component.ModDataComponents.GUN_AMMO.get(), 0) == 1, "navigation never fires hidden gun");
                capture(mc, "combat-restored"); click(GhostClient.SUMMON); next(22);
            } else if (phase == 22 && elapsed > 40) {
                var armorKey = com.atlanticpho.destiny2mod.client.input.ArmorInput.KEY;
                click(armorKey); next(23);
            } else if (phase == 23 && elapsed > 10) {
                check(mc.screen instanceof com.atlanticpho.destiny2mod.client.gui.ArmorOverviewScreen, "navigation H opens actual character page; actual=" + (mc.screen == null ? "null" : mc.screen.getClass().getName()));
                check(!com.atlanticpho.destiny2mod.client.ghost.GhostOverlay.visible(), "navigation overlay hidden behind character screen");
                mc.setScreen(null); click(GhostClient.SUMMON); next(24);
            } else if (phase == 24 && elapsed > 50) {
                check(GhostClient.ownGhost() == null && !com.atlanticpho.destiny2mod.client.ghost.GhostFirstPerson.interceptGunInput(false), "Tab dismissal restores weapon and combat");
                Destiny2Mod.LOGGER.info("[GhostSmoke] PASS native weapon holster/draw, switch while stowed, combat cancel, character entry and navigation cleanup");
                click(GhostClient.SUMMON); next(26);
            } else if (phase == 26 && elapsed > 9) {
                check("80A8A04F".equals(com.atlanticpho.destiny2mod.client.ghost.GhostHands.currentClip()), "joint ready still plays before early combat cancellation");
                com.atlanticpho.destiny2mod.client.ghost.GhostFirstPerson.interceptGunInput(true); next(27);
            } else if (phase == 27 && elapsed == 5) {
                check("80A8A040".equals(com.atlanticpho.destiny2mod.client.ghost.GhostHands.currentClip()), "early ready cancellation blends into original put-away");
                check(com.atlanticpho.destiny2mod.client.ghost.GhostHands.blocksWeapon(), "early recall keeps gun stowed");
                capture(mc, "early-hand-recall");
            } else if (phase == 27 && elapsed > 50) {
                check(GhostClient.ownGhost() == null && com.atlanticpho.destiny2mod.client.ghost.GhostHands.currentClip() == null, "joint projection cleared after early recall");
                check(!com.atlanticpho.destiny2mod.client.ghost.GhostFirstPerson.interceptGunInput(false), "early recall restores combat after source draw");
                check(handReadyCaptured, "original ready pose was rendered and captured");
                Destiny2Mod.LOGGER.info("[GhostSmoke] PASS original joint Ghost ready/idle/put-away, early interruption, native eyelids and projection ownership");
                server(mc,p->{p.serverLevel().setDayTime(6000);p.teleportTo(p.serverLevel(),.5,85,3.5,180,0);});
                mc.options.setCameraType(CameraType.THIRD_PERSON_FRONT);mc.options.hideGui=true;
                click(GhostClient.SUMMON);next(30);
            } else if(phase==30&&elapsed>35){
                var held=com.atlanticpho.destiny2mod.client.ghost.GhostThirdPerson.held(mc.player,0);
                check(held!=null&&held.role().equals("ghost_idle"),"native third-person Ghost hold selected");
                check(com.atlanticpho.destiny2mod.client.ghost.GhostThirdPerson.ownsProjection(held.ghost(),0),"third-person wrist owns a single projection");
                check(!com.atlanticpho.destiny2mod.client.ghost.GhostHands.ownsProjection(held.ghost()),"first-person rig cannot duplicate third-person Ghost");
                check(com.atlanticpho.destiny2mod.client.mobility.EmoteClient.sample(mc.player,0)==null,"Ghost pose is not an emote camera request");
                var sample=com.atlanticpho.destiny2mod.client.mobility.EmoteClient.presentation(mc.player,0);
                check(sample!=null&&sample.clip().tracks().keySet().stream().noneMatch(k->k.contains("Leg")||k.startsWith("torso")),"walking legs and torso stay live");
                check(mc.options.getCameraType()==CameraType.THIRD_PERSON_FRONT,"Ghost overlay preserves selected camera");
                capture(mc,"third-person-held-native");
                mc.options.keyUp.setDown(true);next(31);
            } else if(phase==31&&elapsed>12){
                mc.options.keyUp.setDown(false);capture(mc,"third-person-walking-native");
                server(mc,p->{p.setData(com.atlanticpho.destiny2mod.light.ModAttachmentTypes.GUARDIAN_CLASS.get(),com.atlanticpho.destiny2mod.armor.GuardianClass.TITAN);for(var slot:com.atlanticpho.destiny2mod.armor.ArmorSlot.values())com.atlanticpho.destiny2mod.armor.ArmorEquipment.set(p,slot,com.atlanticpho.destiny2mod.armor.ArmorItems.create("brave_titan",slot,1,217,new java.util.Random(4)));p.containerMenu.broadcastFullState();p.inventoryMenu.broadcastFullState();com.atlanticpho.destiny2mod.armor.ArmorEvents.sync(p);});next(34);
            } else if(phase==34&&elapsed>15){
                check(com.atlanticpho.destiny2mod.client.render.armor.ArmorPlayerLayer.art(mc.player,com.atlanticpho.destiny2mod.armor.ArmorEquipment.get(mc.player,com.atlanticpho.destiny2mod.armor.ArmorSlot.HEAD))!=null,"native Ghost hold with actual equipped armor: "+com.atlanticpho.destiny2mod.armor.ArmorEquipment.get(mc.player,com.atlanticpho.destiny2mod.armor.ArmorSlot.HEAD));
                capture(mc,"third-person-held-armor");mc.options.setCameraType(CameraType.FIRST_PERSON);next(32);
            } else if(phase==32&&elapsed>8){
                check(com.atlanticpho.destiny2mod.client.ghost.GhostThirdPerson.sample(mc.player,0)==null,"view switch clears third-person pose");
                check(com.atlanticpho.destiny2mod.client.ghost.GhostHands.ownsProjection(GhostClient.ownGhost()),"view switch restores first-person projection");
                mc.options.setCameraType(CameraType.THIRD_PERSON_FRONT);click(GhostClient.SUMMON);next(33);
            } else if(phase==33&&elapsed==4){
                var held=com.atlanticpho.destiny2mod.client.ghost.GhostThirdPerson.held(mc.player,0);
                check(held!=null&&held.role().equals("ghost_exit"),"native third-person exit plays after held recall");
                capture(mc,"third-person-exit-native");
            } else if(phase==33&&elapsed>35){
                check(GhostClient.ownGhost()==null&&com.atlanticpho.destiny2mod.client.mobility.EmoteClient.presentation(mc.player,0)==null,"third-person pose and attachment cleared after recall");
                check(mc.options.getCameraType()==CameraType.THIRD_PERSON_FRONT,"recall does not replace user camera");
                mc.options.hideGui=false;
                Destiny2Mod.LOGGER.info("[GhostSmoke] PASS native third-person upper-body hold, wrist projection, walking, perspective changes and recall cleanup");
                mc.stop();
            }
        } catch (Throwable ex) { failure = ex.toString(); Destiny2Mod.LOGGER.error("[GhostSmoke] failed", ex); }
    }
    private static void checkNativeStowed(Minecraft mc) {
        var runner = com.atlanticpho.destiny2mod.api.TimelessAPI.getGunDisplay(mc.player.getMainHandItem()).orElseThrow().getAnimationStateMachine().getAnimationController().getAnimation(0);
        while (runner.getTransitionTo() != null) runner = runner.getTransitionTo();
        check(runner.getAnimation().name.equals("native.80a8a0ea"), "delayed draw must not override source holster: " + runner.getAnimation().name);
    }
    private static void marker(ServerPlayer p, BlockPos pos, int kind, int index) {
        var e = new PatrolStationEntity(EnemyEntities.PATROL_STATION.get(), p.level()); e.configure(site.id(), kind, index, kind==1?p.getUUID():null);
        e.setPos(Vec3.atBottomCenterOf(pos)); p.serverLevel().addFreshEntity(e);
    }
    private static void next(int value) { phase = value; phaseStart = ticks; }
    private static void click(KeyMapping key) { KeyMapping.click(key.getKey()); }
    private static void server(Minecraft mc, java.util.function.Consumer<ServerPlayer> action) {
        var id = mc.player.getUUID(); mc.getSingleplayerServer().execute(() -> {
            try { action.accept(mc.getSingleplayerServer().getPlayerList().getPlayer(id)); }
            catch (Throwable ex) { failure = ex.toString(); Destiny2Mod.LOGGER.error("[GhostSmoke] server failed", ex); }
        });
    }
    private static void capture(Minecraft mc, String name) {
        Screenshot.grab(mc.gameDirectory, "ghost-" + name + ".png", mc.getMainRenderTarget(), m -> Destiny2Mod.LOGGER.info("[GhostSmoke] screenshot {}", name));
    }
}

