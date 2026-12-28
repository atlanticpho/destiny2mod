package com.atlanticpho.destiny2mod.gametest;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.atlanticpho.destiny2mod.api.client.gameplay.IClientPlayerGunOperator;
import com.atlanticpho.destiny2mod.client.render.MeshShaders;
import com.atlanticpho.destiny2mod.combat.ShotContext;
import com.atlanticpho.destiny2mod.component.ModDataComponents;
import com.atlanticpho.destiny2mod.item.GunItem;
import com.atlanticpho.destiny2mod.registry.ModRegistry;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Properties;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.core.BlockPos;
import net.minecraft.network.protocol.game.ServerboundSetCarriedItemPacket;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderFrameEvent;

/** Real hand/world draws during ordinary movement and ADS inputs. This checks a finite capture
 * contract, not a complete reconstruction of the user-reported transparency defect. */
@EventBusSubscriber(modid = Destiny2Mod.MODID, value = Dist.CLIENT)
public final class NativeLensSnapshotClientSmoke {
    private static final boolean IRIS = Boolean.getBoolean("destiny2mod.nativeLensSnapshotSmokeIris");
    private static final String[] WEAPONS = {"weapon_4230965989", "weapon_1392919471"};
    private static final Map<Path, byte[]> CONFIG = new LinkedHashMap<>();
    private static final JsonObject RECEIPT = new JsonObject();
    private static Path output;
    private static int phase, age, startup, index;
    private static long startedAt;
    private static boolean prepared, finished, captureDone;
    private static String captureName;
    private static volatile boolean equipped;
    private static volatile String failure, instance;
    private NativeLensSnapshotClientSmoke() {}
    private static void check(boolean value, String why) { if (!value) throw new AssertionError("Lens snapshot fixture: " + why); }
    private static Object callStatic(String type, String name) throws Exception { return Class.forName(type).getMethod(name).invoke(null); }
    private static Object call(Object owner, String name) throws Exception { var m = owner.getClass().getMethod(name); m.setAccessible(true); return m.invoke(owner); }
    private static Object call(Object owner, String name, Class<?> type, Object value) throws Exception { var m = owner.getClass().getMethod(name, type); m.setAccessible(true); return m.invoke(owner, value); }
    private static void configure(Minecraft mc) throws Exception {
        Path game = mc.gameDirectory.toPath().toRealPath();
        check(game.equals(Path.of("E:/destiny2mod-workspace/validation/runs/fallen-client-smoke").toRealPath())
            || game.equals(Path.of("E:/destiny2mod-workspace/validation/runs/ghost-client-smoke").toRealPath()), "only disposable game directories are used");
        output = game.resolve("native-lens-snapshot-runtime/" + (IRIS ? "iris" : "vanilla")); Files.createDirectories(output);
        try {
            var config = callStatic("net.irisshaders.iris.Iris", "getIrisConfig");
            var field = config.getClass().getDeclaredField("propertiesPath"); field.setAccessible(true);
            Path file = ((Path) field.get(config)).toAbsolutePath().normalize().toRealPath();
            check(file.equals(game.resolve("config/iris.properties").toRealPath()), "Iris configuration is developer-owned"); CONFIG.put(file, Files.readAllBytes(file));
            if (IRIS) {
                Path optionsFile = game.resolve("shaderpacks/photon_v1.3a.zip.txt"); byte[] original = Files.exists(optionsFile) ? Files.readAllBytes(optionsFile) : null;
                CONFIG.put(optionsFile, original); var properties = new Properties(); if (original != null) properties.load(new ByteArrayInputStream(original));
                properties.setProperty("NORMAL_MAPPING", "true"); properties.setProperty("SPECULAR_MAPPING", "true");
                var bytes = new ByteArrayOutputStream(); properties.store(bytes, "Disposable native lens snapshot fixture"); Files.write(optionsFile, bytes.toByteArray());
                call(config, "setShaderPackName", String.class, "photon_v1.3a.zip");
            }
            call(config, "setShadersEnabled", boolean.class, IRIS); call(config, "save"); callStatic("net.irisshaders.iris.Iris", "reload");
        } catch (ClassNotFoundException absent) { check(!IRIS, "Iris mode requires actual installed Iris"); }
        check(MeshShaders.isIrisShaderPackInUse() == IRIS, "actual shaderpack mode matches test mode");
        if (IRIS) check(!(boolean) callStatic("net.irisshaders.iris.Iris", "isFallback"), "Iris is not using fallback");
    }
    private static void restore() throws Exception {
        if (CONFIG.isEmpty()) return;
        for (var e : CONFIG.entrySet()) { if (e.getValue() == null) Files.deleteIfExists(e.getKey()); else Files.write(e.getKey(), e.getValue()); }
        callStatic("net.irisshaders.iris.Iris", "reload");
        for (var e : CONFIG.entrySet()) {
            if (e.getValue() == null) Files.deleteIfExists(e.getKey()); else Files.write(e.getKey(), e.getValue());
            check(e.getValue() == null ? !Files.exists(e.getKey()) : java.util.Arrays.equals(e.getValue(), Files.readAllBytes(e.getKey())), "disposable configuration restored exactly");
        }
        RECEIPT.addProperty("disposable_configuration_restored_exactly", true);
    }
    private static ItemStack gun(String slug) {
        var result = new ItemStack(ModRegistry.GENERATED_GUNS.get(slug).value()); ((GunItem) result.getItem()).initializeStoredComponents(result);
        result.set(ModDataComponents.GUN_SKIN.get(), "destiny2_shared:3650581589"); result.set(ModDataComponents.GUN_AMMO.get(), 17); ShotContext.ensureWeaponId(result); return result;
    }
    private static void equip(Minecraft mc) {
        equipped = false; var uuid = mc.player.getUUID(); int selection = index;
        Destiny2Mod.LOGGER.info("[NativeLensSnapshotClientSmoke] EQUIP_REQUEST stage={} client_slot={} client_uuid={} target={}",
            selection, mc.player.getInventory().selected, ShotContext.weaponId(mc.player.getMainHandItem()), WEAPONS[selection]);
        // A loaded save can retain another client hotbar slot. Server inventory selection alone
        // does not select the client's hand; use the ordinary carried-slot synchronization.
        mc.player.getInventory().selected = 0;
        mc.getConnection().send(new ServerboundSetCarriedItemPacket(0));
        mc.getSingleplayerServer().execute(() -> {
            try {
                var player = mc.getSingleplayerServer().getPlayerList().getPlayer(uuid); var level = player.serverLevel();
                player.setGameMode(GameType.CREATIVE); player.setInvulnerable(true); player.getAbilities().flying = false; player.onUpdateAbilities();
                level.setDayTime(6000); level.setWeatherParameters(6000, 0, false, false);
                for (int x = -6; x <= 6; x++) for (int z = -12; z <= 8; z++) {
                    level.setBlock(new BlockPos(x, 79, z), Blocks.SMOOTH_STONE.defaultBlockState(), 2);
                    for (int y = 80; y <= 84; y++) level.setBlock(new BlockPos(x, y, z), Blocks.AIR.defaultBlockState(), 2);
                }
                for (var entity : level.getEntitiesOfClass(ArmorStand.class, new net.minecraft.world.phys.AABB(-6, 78, -12, 6, 85, 8))) entity.discard();
                var held = gun(WEAPONS[selection]); instance = ShotContext.weaponId(held);
                player.getInventory().setItem(0, held); player.getInventory().selected = 0; player.teleportTo(level, 0, 80, 4, 180, 0);
                var stand = new ArmorStand(level, -.9, 80, 1.3); stand.setShowArms(true); stand.setNoBasePlate(true); stand.setNoGravity(true);
                stand.setYRot(90); stand.yRotO = 90; stand.setYBodyRot(90); stand.setRightArmPose(new net.minecraft.core.Rotations(-90, 0, 0));
                stand.setItemSlot(EquipmentSlot.MAINHAND, gun(WEAPONS[1 - selection])); level.addFreshEntity(stand);
                player.inventoryMenu.broadcastFullState(); equipped = true;
            } catch (Throwable error) { failure = error.toString(); }
        });
    }
    @SubscribeEvent public static void frame(RenderFrameEvent.Post event) {
        if (!Boolean.getBoolean("destiny2mod.nativeLensSnapshotClientSmoke") || finished || captureName == null) return;
        try (var image = Screenshot.takeScreenshot(Minecraft.getInstance().getMainRenderTarget())) { image.writeToFile(output.resolve(captureName)); captureName = null; captureDone = true; }
        catch (Throwable error) { failure = error.toString(); }
    }
    private static void finish(Minecraft mc, String status, Throwable error) {
        finished = true;
        if (error != null) { RECEIPT.addProperty("failure", error.toString()); Destiny2Mod.LOGGER.error("[NativeLensSnapshotClientSmoke] FAIL", error); }
        try { restore(); } catch (Throwable restoreError) { status = "FAIL"; RECEIPT.addProperty("restore_failure", restoreError.toString()); }
        RECEIPT.addProperty("status", status); RECEIPT.addProperty("iris", IRIS); RECEIPT.addProperty("phase", phase);
        RECEIPT.addProperty("elapsed_seconds", (System.nanoTime() - startedAt) / 1e9); RECEIPT.add("actual_capture_and_flush", NativeLensSnapshotWitness.receipt());
        RECEIPT.addProperty("old_export_or_oracle_used", false); RECEIPT.addProperty("user_game_configuration_modified", false);
        RECEIPT.addProperty("boundaries", "Actual first-person and armor-stand third-person source layers under ordinary movement/look/ADS input; capture and deferred Draw ownership/matrix/time/camera consistency. Not visual parity or proof that the complete reported shader transparency issue is solved.");
        try { Files.createDirectories(output); Files.writeString(output.resolve("acceptance.json"), new GsonBuilder().setPrettyPrinting().create().toJson(RECEIPT)); }
        catch (Exception writeError) { Destiny2Mod.LOGGER.error("[NativeLensSnapshotClientSmoke] Receipt write failed", writeError); }
        Destiny2Mod.LOGGER.info("[NativeLensSnapshotClientSmoke] {} {}", status, RECEIPT); mc.stop();
    }
    @SubscribeEvent public static void tick(ClientTickEvent.Post event) {
        if (!Boolean.getBoolean("destiny2mod.nativeLensSnapshotClientSmoke") || finished) return;
        var mc = Minecraft.getInstance(); mc.noRender = false; mc.options.pauseOnLostFocus = false;
        if (output == null) output = mc.gameDirectory.toPath().resolve("native-lens-snapshot-runtime/" + (IRIS ? "iris" : "vanilla"));
        try {
            if (failure != null || NativeLensSnapshotWitness.failure() != null) throw new AssertionError(failure != null ? failure : NativeLensSnapshotWitness.failure());
            if (mc.screen instanceof net.minecraft.client.gui.screens.AccessibilityOnboardingScreen) { mc.screen.onClose(); return; }
            if (mc.player == null || mc.level == null || mc.getSingleplayerServer() == null) { check(++startup < 2400, "world startup timeout"); return; }
            if (!prepared) {
                prepared = true; startedAt = System.nanoTime(); configure(mc); mc.setScreen(null); mc.options.renderDistance().set(4); mc.options.framerateLimit().set(60);
                mc.options.setCameraType(CameraType.FIRST_PERSON); mc.options.bobView().set(false); mc.options.fov().set(70); equip(mc); phase = 1; age = 0; return;
            }
            check(System.nanoTime() - startedAt < 180_000_000_000L, "bounded three-minute runtime deadline"); age++;
            mc.options.keyAttack.setDown(false); mc.options.keyUse.setDown(false); mc.options.keySprint.setDown(false); mc.getToasts().clear();
            if (phase == 1) {
                mc.options.keyUp.setDown(false);
                if (age == 50) Destiny2Mod.LOGGER.info("[NativeLensSnapshotClientSmoke] EQUIP_OBSERVED stage={} client_slot={} client_uuid={} expected_uuid={} server_equipped={}",
                    index, mc.player.getInventory().selected, ShotContext.weaponId(mc.player.getMainHandItem()), instance, equipped);
                if (equipped && age > 50 && instance.equals(ShotContext.weaponId(mc.player.getMainHandItem()))) { phase = 2; age = 0; }
            } else if (phase == 2) {
                // Ordinary game inputs exercise original locomotion/ADS clips and real camera transforms.
                mc.options.keyUp.setDown(age < 30); mc.player.setYRot(180 + (float) (Math.sin(age / 17.0) * 4));
                IClientPlayerGunOperator.fromLocalPlayer(mc.player).aim(age >= 30 && age < 85);
                if (age == 65) { captureDone = false; captureName = WEAPONS[index] + "-native-movement-ads.png"; }
                if (age > 110 && captureDone) {
                    IClientPlayerGunOperator.fromLocalPlayer(mc.player).aim(false); mc.options.keyUp.setDown(false);
                    if (++index < WEAPONS.length) { equip(mc); phase = 1; age = 0; }
                    else { check(NativeLensSnapshotWitness.hasBothViews(), "early mixin actually captured and verified same-frame hand/world source draws"); finish(mc, "PASS", null); }
                }
            } else throw new AssertionError("Unexpected snapshot phase " + phase);
        } catch (Throwable error) { finish(mc, "FAIL", error); }
    }
}
