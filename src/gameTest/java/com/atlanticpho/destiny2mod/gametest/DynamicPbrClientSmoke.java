package com.atlanticpho.destiny2mod.gametest;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.atlanticpho.destiny2mod.api.TimelessAPI;
import com.atlanticpho.destiny2mod.client.gui.GunShaderScreen;
import com.atlanticpho.destiny2mod.client.render.MeshShaders;
import com.atlanticpho.destiny2mod.client.render.SourceOpaqueFallback;
import com.atlanticpho.destiny2mod.client.skin.ClientSkinManager;
import com.atlanticpho.destiny2mod.client.skin.GunSkins;
import com.atlanticpho.destiny2mod.client.skin.SkinApplier;
import com.atlanticpho.destiny2mod.combat.ShotContext;
import com.atlanticpho.destiny2mod.component.ModDataComponents;
import com.atlanticpho.destiny2mod.item.GunItem;
import com.atlanticpho.destiny2mod.item.WeaponShaderService;
import com.atlanticpho.destiny2mod.registry.ModRegistry;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.platform.NativeImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.nio.ByteOrder;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HexFormat;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Properties;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.network.protocol.game.ServerboundSetCarriedItemPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderFrameEvent;
import org.lwjgl.opengl.GL11;
import org.lwjgl.system.MemoryUtil;

/** Optional real-Iris integration fixture. It compares the current bake with its GPU upload,
 * not with a historical exporter or an assumed Destiny material oracle. */
@EventBusSubscriber(modid = Destiny2Mod.MODID, value = Dist.CLIENT)
public final class DynamicPbrClientSmoke {
    private static final String PACK = "photon_v1.3a.zip";
    private static final String[] WEAPONS = {"weapon_4230965989", "weapon_1392919471"};
    private static final String[] SHADERS = {"destiny2_shared:2357830697", "destiny2_shared:3650581589"};
    private record Case(String weapon, String shader) {
        String label() { return weapon + "-" + shader.substring(shader.indexOf(':') + 1); }
    }
    private static final Case[] PLAN = {
        new Case(WEAPONS[0], SHADERS[0]), new Case(WEAPONS[0], SHADERS[1]),
        new Case(WEAPONS[1], SHADERS[0]), new Case(WEAPONS[1], SHADERS[1])
    };
    private static final JsonObject RECEIPT = new JsonObject();
    private static final JsonArray CASES = new JsonArray();
    private static final JsonArray LIFECYCLE = new JsonArray();
    private static final Map<String, ClientSkinManager.MaterialSet> MATERIALS = new LinkedHashMap<>();
    private static final Map<String, Map<String, String>> HASHES = new HashMap<>();
    private static final Map<Path, byte[]> ORIGINAL_CONFIGS = new LinkedHashMap<>();
    private static int phase, age, startup, index;
    private static boolean prepared, finished, restoring, captureDone, reloadStarted;
    private static String captureName;
    private static long startedAt, generationBeforeReload;
    private static volatile boolean equipped, resourceReloadDone;
    private static volatile String serverFailure, reloadFailure, instance;
    private static ClientSkinManager.MaterialSet current, previous;
    private static Object oldHolder;
    private static Path output;
    private DynamicPbrClientSmoke() {}

    private static void check(boolean value, String message) {
        if (!value) throw new AssertionError("Dynamic PBR: " + message);
    }
    private static void next(int value) { phase = value; age = 0; }
    private static void server(Minecraft mc, java.util.function.Consumer<ServerPlayer> task) {
        var id = mc.player.getUUID();
        mc.getSingleplayerServer().execute(() -> {
            try { task.accept(Objects.requireNonNull(mc.getSingleplayerServer().getPlayerList().getPlayer(id))); }
            catch (Throwable error) { serverFailure = error.toString(); }
        });
    }
    private static Object callStatic(String type, String method) {
        try { return Class.forName(type).getMethod(method).invoke(null); }
        catch (ReflectiveOperationException error) { throw new IllegalStateException(type + "." + method, error); }
    }
    private static Object call(Object owner, String method, Class<?>[] types, Object... arguments) {
        try {
            var target = owner.getClass().getMethod(method, types); target.setAccessible(true);
            return target.invoke(owner, arguments);
        } catch (ReflectiveOperationException error) { throw new IllegalStateException(owner.getClass() + "." + method, error); }
    }
    private static Object call(Object owner, String method) { return call(owner, method, new Class<?>[0]); }
    private static Object manager() {
        try { return Class.forName("net.irisshaders.iris.pbr.texture.PBRTextureManager").getField("INSTANCE").get(null); }
        catch (ReflectiveOperationException error) { throw new IllegalStateException("Actual Iris PBR manager is required", error); }
    }
    private static Object holder(int id) { return call(manager(), "getOrLoadHolder", new Class<?>[]{int.class}, id); }
    private static Object defaultHolder() {
        try { var field = manager().getClass().getDeclaredField("defaultHolder"); field.setAccessible(true); return field.get(manager()); }
        catch (ReflectiveOperationException error) { throw new IllegalStateException(error); }
    }
    private static AbstractTexture texture(Object holder, String channel) {
        return (AbstractTexture) call(holder, channel + "Texture");
    }
    private static JsonObject irisState() {
        var result = new JsonObject();
        result.addProperty("pack", String.valueOf(callStatic("net.irisshaders.iris.Iris", "getCurrentPackName")));
        result.addProperty("pack_in_use", MeshShaders.isIrisShaderPackInUse());
        result.addProperty("fallback", (boolean) callStatic("net.irisshaders.iris.Iris", "isFallback"));
        var pipeline = call(callStatic("net.irisshaders.iris.Iris", "getPipelineManager"), "getPipelineNullable");
        result.addProperty("pipeline", pipeline == null ? "none" : pipeline.getClass().getName());
        @SuppressWarnings("unchecked") var pack = (java.util.Optional<Object>) callStatic("net.irisshaders.iris.Iris", "getCurrentPack");
        check(pack.isPresent(), "a real shaderpack is loaded");
        var options = call(call(pack.orElseThrow(), "getShaderPackOptions"), "getOptionValues");
        for (var option : List.of("NORMAL_MAPPING", "SPECULAR_MAPPING")) {
            boolean enabled = (boolean) call(options, "getBooleanValueOrDefault", new Class<?>[]{String.class}, option);
            result.addProperty(option, enabled); check(enabled, "Photon actually compiled " + option + "=true");
        }
        check(result.get("pack_in_use").getAsBoolean() && !result.get("fallback").getAsBoolean(), "real Iris shaderpack is active without fallback");
        check(pipeline != null && !pipeline.getClass().getName().contains("Vanilla"), "actual shaderpack pipeline exists");
        return result;
    }
    private static void configure(Minecraft mc) throws Exception {
        Path game = mc.gameDirectory.toPath().toRealPath();
        Path allowed = Path.of("E:/destiny2mod-workspace/validation/runs/fallen-client-smoke").toRealPath();
        check(game.equals(allowed), "only the disposable developer game directory may be changed: " + game);
        output = game.resolve("dynamic-pbr-runtime"); Files.createDirectories(output);
        var config = callStatic("net.irisshaders.iris.Iris", "getIrisConfig");
        var field = config.getClass().getDeclaredField("propertiesPath"); field.setAccessible(true);
        Path actual = ((Path) field.get(config)).toAbsolutePath().normalize().toRealPath();
        check(actual.equals(game.resolve("config/iris.properties").toRealPath()), "Iris configuration is inside disposable game directory");
        Path packOptions = game.resolve("shaderpacks/" + PACK + ".txt");
        ORIGINAL_CONFIGS.put(actual, Files.exists(actual) ? Files.readAllBytes(actual) : null);
        ORIGINAL_CONFIGS.put(packOptions, Files.exists(packOptions) ? Files.readAllBytes(packOptions) : null);
        var options = new Properties(); byte[] original = ORIGINAL_CONFIGS.get(packOptions);
        if (original != null) options.load(new ByteArrayInputStream(original));
        options.setProperty("NORMAL_MAPPING", "true"); options.setProperty("SPECULAR_MAPPING", "true");
        var bytes = new ByteArrayOutputStream(); options.store(bytes, "Disposable dynamic PBR integration fixture");
        Files.write(packOptions, bytes.toByteArray());
        call(config, "setShaderPackName", new Class<?>[]{String.class}, PACK);
        call(config, "setShadersEnabled", new Class<?>[]{boolean.class}, true); call(config, "save");
        callStatic("net.irisshaders.iris.Iris", "reload");
        RECEIPT.addProperty("user_minecraft_configuration_modified", false);
        RECEIPT.addProperty("old_export_or_oracle_used", false);
        RECEIPT.add("actual_iris_initial", irisState());
    }
    private static void restore() throws Exception {
        if (restoring || ORIGINAL_CONFIGS.isEmpty()) return; restoring = true;
        for (var entry : ORIGINAL_CONFIGS.entrySet()) {
            if (entry.getValue() == null) Files.deleteIfExists(entry.getKey()); else Files.write(entry.getKey(), entry.getValue());
        }
        callStatic("net.irisshaders.iris.Iris", "reload");
        // Iris may normalize properties on initialize: retain the exact original files.
        for (var entry : ORIGINAL_CONFIGS.entrySet()) {
            if (entry.getValue() == null) Files.deleteIfExists(entry.getKey()); else Files.write(entry.getKey(), entry.getValue());
            check(entry.getValue() == null ? !Files.exists(entry.getKey()) : java.util.Arrays.equals(entry.getValue(), Files.readAllBytes(entry.getKey())), "configuration was restored byte for byte");
        }
        RECEIPT.addProperty("disposable_configuration_restored_exactly", true);
    }
    private static void prepare(Minecraft mc) throws Exception {
        prepared = true; startedAt = System.nanoTime(); configure(mc);
        mc.setScreen(null); mc.options.renderDistance().set(4); mc.options.framerateLimit().set(60);
        mc.options.fov().set(70); mc.options.bobView().set(false); mc.options.setCameraType(CameraType.FIRST_PERSON);
        mc.options.tutorialStep = net.minecraft.client.tutorial.TutorialSteps.NONE;
        mc.getTutorial().setStep(net.minecraft.client.tutorial.TutorialSteps.NONE);
        server(mc, player -> {
            player.setGameMode(GameType.CREATIVE); player.setInvulnerable(true);
            player.getAbilities().flying = false; player.onUpdateAbilities();
            var level = player.serverLevel(); level.setDayTime(6000); level.setWeatherParameters(6000, 0, false, false);
            for (int x = -5; x <= 5; x++) for (int z = -6; z <= 5; z++) {
                level.setBlock(new BlockPos(x, 79, z), Blocks.SMOOTH_STONE.defaultBlockState(), 2);
                for (int y = 80; y <= 84; y++) level.setBlock(new BlockPos(x, y, z), Blocks.AIR.defaultBlockState(), 2);
            }
            player.teleportTo(level, 0, 80, 3, 180, 0);
        });
        equip(mc); next(1);
    }
    private static void equip(Minecraft mc) {
        equipped = false; var test = PLAN[index];
        Destiny2Mod.LOGGER.info("[DynamicPbrClientSmoke] EQUIP_REQUEST case={} client_slot={} client_uuid={}",
            test.label(), mc.player.getInventory().selected, ShotContext.weaponId(mc.player.getMainHandItem()));
        // A previously saved selected slot is client state; server-side selection alone
        // does not switch the displayed hand. Synchronize through the normal carried-slot packet.
        mc.player.getInventory().selected = 0;
        mc.getConnection().send(new ServerboundSetCarriedItemPacket(0));
        server(mc, player -> {
            var item = ModRegistry.GENERATED_GUNS.get(test.weapon()); check(item != null, "real registered weapon " + test.weapon());
            var stack = new ItemStack(item.value()); ((GunItem) stack.getItem()).initializeStoredComponents(stack);
            check(WeaponShaderService.supports(stack), "real item supports selectable dyes");
            stack.set(ModDataComponents.GUN_SKIN.get(), test.shader()); stack.set(ModDataComponents.GUN_AMMO.get(), 17);
            instance = ShotContext.ensureWeaponId(stack); player.getInventory().setItem(0, stack); player.getInventory().selected = 0;
            player.inventoryMenu.broadcastFullState(); equipped = true;
        });
    }
    private static boolean synchronizedHeld(Minecraft mc) {
        var held = mc.player.getMainHandItem(); var test = PLAN[index];
        return equipped && held.is(ModRegistry.GENERATED_GUNS.get(test.weapon()).value()) && Objects.equals(instance, ShotContext.weaponId(held))
            && test.shader().equals(held.get(ModDataComponents.GUN_SKIN.get()));
    }
    private static ClientSkinManager.MaterialSet material(Minecraft mc) {
        var held = mc.player.getMainHandItem(); var display = TimelessAPI.getGunDisplay(held).orElseThrow();
        var actual = SourceOpaqueFallback.textureFor(held, display.getBaseModelTexture(), display.getGeoLocation(), ItemDisplayContext.FIRST_PERSON_RIGHT_HAND, false);
        var set = ClientSkinManager.forColor(actual);
        if (set == null) {
            check(!GunSkins.failed(held, actual, display.getGeoLocation()), "real SkinApplier synthesis did not fail"); return null;
        }
        check(set.key().request().shader().equals(PLAN[index].shader()), "rendered stack selects the intended shader");
        return set;
    }
    private static Map<String, String> verifyPixels(Minecraft mc, ClientSkinManager.MaterialSet set, JsonObject result) throws Exception {
        var textures = mc.getTextureManager(); var color = textures.getTexture(set.color()); var normal = textures.getTexture(set.normal()); var specular = textures.getTexture(set.specular());
        int colorId = color.getId(), normalId = normal.getId(), specularId = specular.getId();
        check(GL11.glIsTexture(colorId) && GL11.glIsTexture(normalId) && GL11.glIsTexture(specularId), "three real generated textures exist on GPU");
        var actual = holder(colorId); check(actual != defaultHolder(), "Iris uses a real generated-material holder");
        check(texture(actual, "normal").getId() == normalId && texture(actual, "specular").getId() == specularId, "Iris holder points at the actual generated N/S GL IDs");
        result.addProperty("color_gl_id", colorId); result.addProperty("normal_gl_id", normalId); result.addProperty("specular_gl_id", specularId);
        result.addProperty("nondefault_iris_holder", true); result.addProperty("actual_iris_companion_ids_match", true);
        result.addProperty("current_source_hash", set.key().sourceHash()); result.addProperty("base_atlas", set.key().request().base().toString());
        result.addProperty("generation", ClientSkinManager.generation()); result.add("actual_iris", irisState());
        Path cache = SkinApplier.gameDir().resolve("d2skins/cache/v" + set.key().version()).resolve(set.key().digest());
        var hashes = new HashMap<String, String>(); var channels = new JsonArray();
        int oldBinding = GL11.glGetInteger(GL11.GL_TEXTURE_BINDING_2D), oldPack = GL11.glGetInteger(GL11.GL_PACK_ALIGNMENT);
        try {
            GL11.glPixelStorei(GL11.GL_PACK_ALIGNMENT, 1);
            for (var channel : List.of("color", "normal", "specular")) {
                int id = channel.equals("color") ? colorId : channel.equals("normal") ? normalId : specularId;
                Path image = cache.resolve(channel + ".png"); check(Files.isRegularFile(image), "current synthesized channel was saved: " + image);
                GlStateManager._bindTexture(id);
                int width = GL11.glGetTexLevelParameteri(GL11.GL_TEXTURE_2D, 0, GL11.GL_TEXTURE_WIDTH);
                int height = GL11.glGetTexLevelParameteri(GL11.GL_TEXTURE_2D, 0, GL11.GL_TEXTURE_HEIGHT);
                var pixels = MemoryUtil.memAlloc(width * height * 4).order(ByteOrder.nativeOrder());
                try (var input = Files.newInputStream(image); var expected = NativeImage.read(input)) {
                    check(width == expected.getWidth() && height == expected.getHeight(), "GPU dimensions match actual generated PNG");
                    GL11.glGetTexImage(GL11.GL_TEXTURE_2D, 0, GL11.GL_RGBA, GL11.GL_UNSIGNED_BYTE, pixels);
                    int mismatches = 0, opaque = 0; var digest = MessageDigest.getInstance("SHA-256");
                    digest.update(pixels.asReadOnlyBuffer());
                    for (int y = 0; y < height; y++) for (int x = 0; x < width; x++) {
                        int expectedPixel = expected.getPixelRGBA(x, y), gpuPixel = pixels.getInt((y * width + x) * 4);
                        if (expectedPixel != gpuPixel) mismatches++; if ((expectedPixel >>> 24) > 0) opaque++;
                    }
                    String hash = HexFormat.of().formatHex(digest.digest()); hashes.put(channel, hash);
                    var row = new JsonObject(); row.addProperty("channel", channel); row.addProperty("width", width); row.addProperty("height", height);
                    row.addProperty("generated_png", image.toString()); row.addProperty("pixels_compared", width * height); row.addProperty("rgba8_mismatches", mismatches);
                    row.addProperty("nonzero_alpha_pixels", opaque); row.addProperty("gpu_rgba_sha256", hash); channels.add(row);
                    check(mismatches == 0 && opaque > 0, "GPU " + channel + " exactly matches the current SkinApplier output");
                } finally { MemoryUtil.memFree(pixels); }
            }
        } finally { GL11.glPixelStorei(GL11.GL_PACK_ALIGNMENT, oldPack); GlStateManager._bindTexture(oldBinding); }
        result.add("actual_gpu_channels", channels); return hashes;
    }
    private static void requestCapture(String name) { captureDone = false; captureName = name; }
    @SubscribeEvent public static void frame(RenderFrameEvent.Post event) {
        if (!Boolean.getBoolean("destiny2mod.dynamicPbrClientSmoke") || finished || captureName == null) return;
        var mc = Minecraft.getInstance();
        try (var screenshot = Screenshot.takeScreenshot(mc.getMainRenderTarget())) {
            screenshot.writeToFile(output.resolve(captureName)); captureName = null; captureDone = true;
        } catch (Throwable error) { serverFailure = "capture: " + error; }
    }
    private static void comparePresets() {
        var variations = new JsonArray();
        for (String weapon : WEAPONS) {
            var first = HASHES.get(new Case(weapon, SHADERS[0]).label()); var second = HASHES.get(new Case(weapon, SHADERS[1]).label());
            boolean colorChanged = !first.get("color").equals(second.get("color"));
            boolean normalChanged = !first.get("normal").equals(second.get("normal"));
            boolean materialChanged = !first.get("specular").equals(second.get("specular"));
            check(colorChanged && (normalChanged || materialChanged), "the two actual shader presets change color and material channels for " + weapon);
            var row = new JsonObject(); row.addProperty("weapon", weapon); row.addProperty("color_changed", colorChanged); row.addProperty("normal_changed", normalChanged); row.addProperty("labpbr_specular_changed", materialChanged); variations.add(row);
        }
        RECEIPT.add("actual_preset_channel_variations", variations);
    }
    private static void holderClear(Minecraft mc) throws Exception {
        var row = new JsonObject(); row.addProperty("case", "iris_holder_clear_borrows_shared_companions");
        for (var set : MATERIALS.values()) {
            int color = mc.getTextureManager().getTexture(set.color()).getId(); var before = holder(color);
            call(manager(), "clear");
            check(GL11.glIsTexture(mc.getTextureManager().getTexture(set.normal()).getId()) && GL11.glIsTexture(mc.getTextureManager().getTexture(set.specular()).getId()), "Iris.clear does not delete material-owned N/S");
            var after = holder(color); check(after != before && after != defaultHolder(), "Iris lazily rebuilds an invalidated holder");
            check(texture(after, "normal").getId() == mc.getTextureManager().getTexture(set.normal()).getId() && texture(after, "specular").getId() == mc.getTextureManager().getTexture(set.specular()).getId(), "rebuilt holder still references live correct companions");
        }
        row.addProperty("four_materials_passed", true); LIFECYCLE.add(row);
    }
    private static void clearBase(Minecraft mc) {
        previous = current; int color = mc.getTextureManager().getTexture(current.color()).getId(); oldHolder = holder(color);
        var ids = new ArrayList<Integer>(); for (var location : current.owned()) ids.add(mc.getTextureManager().getTexture(location).getId());
        var survivor = MATERIALS.get(PLAN[0].label()); int otherNormal = mc.getTextureManager().getTexture(survivor.normal()).getId();
        ClientSkinManager.clear(current.key().request().base());
        check(ClientSkinManager.get(previous.key().request()) == null && ClientSkinManager.forColor(previous.color()) == null, "clear(base) removes old material selections");
        for (int id : ids) check(!GL11.glIsTexture(id), "clear(base) releases old owned GPU texture " + id);
        check(call(manager(), "getHolder", new Class<?>[]{int.class}, color) != oldHolder, "deleting color removed its old Iris holder");
        check(GL11.glIsTexture(otherNormal), "clearing one base preserves a different weapon's PBR textures");
        var row = new JsonObject(); row.addProperty("case", "client_skin_clear_one_base"); row.addProperty("released_texture_count", ids.size()); row.addProperty("other_weapon_preserved", true); LIFECYCLE.add(row);
        current = null;
    }
    private static void finish(Minecraft mc, String status, Throwable failure) {
        finished = true;
        if (failure != null) { RECEIPT.addProperty("failure", failure.toString()); Destiny2Mod.LOGGER.error("[DynamicPbrClientSmoke] FAIL", failure); }
        try { restore(); } catch (Throwable restoreError) { status = "FAIL"; RECEIPT.addProperty("restore_failure", restoreError.toString()); }
        RECEIPT.addProperty("status", status); RECEIPT.addProperty("phase", phase); RECEIPT.add("cases", CASES); RECEIPT.add("lifecycle", LIFECYCLE);
        RECEIPT.addProperty("elapsed_seconds", (System.nanoTime() - startedAt) / 1e9);
        RECEIPT.addProperty("scope", "two real weapons x two current native shader presets; actual production compatibility atlas, actual Iris companions, all level-0 GPU pixels, clear and resource-reload lifecycle");
        RECEIPT.addProperty("boundaries", "Upload/holder integration and visible captures; not a proof of native Destiny scene lighting, shaderpack visual equivalence, every shaderpack, or every weapon.");
        try { Files.createDirectories(output); Files.writeString(output.resolve("acceptance.json"), new GsonBuilder().setPrettyPrinting().create().toJson(RECEIPT)); }
        catch (Exception error) { Destiny2Mod.LOGGER.error("[DynamicPbrClientSmoke] Cannot write receipt", error); }
        Destiny2Mod.LOGGER.info("[DynamicPbrClientSmoke] {} {}", status, RECEIPT); mc.stop();
    }
    @SubscribeEvent public static void tick(ClientTickEvent.Post event) {
        if (!Boolean.getBoolean("destiny2mod.dynamicPbrClientSmoke") || finished) return;
        var mc = Minecraft.getInstance(); mc.noRender = false; mc.options.pauseOnLostFocus = false;
        if (output == null) output = mc.gameDirectory.toPath().resolve("dynamic-pbr-runtime");
        try {
            if (serverFailure != null || reloadFailure != null) throw new AssertionError(serverFailure != null ? serverFailure : reloadFailure);
            if (mc.screen instanceof net.minecraft.client.gui.screens.AccessibilityOnboardingScreen) { mc.screen.onClose(); return; }
            if (mc.player == null || mc.level == null || mc.getSingleplayerServer() == null) { check(++startup < 2400, "world startup timeout"); return; }
            if (!prepared) { prepare(mc); return; }
            check(System.nanoTime() - startedAt < 300_000_000_000L, "bounded five-minute runtime deadline");
            check(++age < 1600, "phase " + phase + " timed out"); mc.getToasts().clear();
            mc.options.keyAttack.setDown(false); mc.options.keyUse.setDown(false); mc.options.keyUp.setDown(false); mc.options.keySprint.setDown(false);
            switch (phase) {
                case 1 -> {
                    if (age == 70) Destiny2Mod.LOGGER.info("[DynamicPbrClientSmoke] EQUIP_OBSERVED case={} client_slot={} client_uuid={} expected_uuid={} server_equipped={}",
                        PLAN[index].label(), mc.player.getInventory().selected, ShotContext.weaponId(mc.player.getMainHandItem()), instance, equipped);
                    if (age > 70 && synchronizedHeld(mc)) next(2);
                }
                case 2 -> {
                    if (!synchronizedHeld(mc)) return; current = material(mc); if (current == null) return;
                    var row = new JsonObject(); row.addProperty("label", PLAN[index].label()); row.addProperty("shader", PLAN[index].shader());
                    HASHES.put(PLAN[index].label(), verifyPixels(mc, current, row)); MATERIALS.put(PLAN[index].label(), current); CASES.add(row);
                    Destiny2Mod.LOGGER.info("[DynamicPbrClientSmoke] MATERIAL_PASS {}", PLAN[index].label()); next(3);
                }
                case 3 -> { if (age == 18) requestCapture(PLAN[index].label() + "-held.png"); if (captureDone && age > 18) { mc.setScreen(new GunShaderScreen(null, mc.player.getMainHandItem())); next(4); } }
                case 4 -> { if (age == 18) requestCapture(PLAN[index].label() + "-appearance.png"); if (captureDone && age > 18) { mc.setScreen(null); if (++index < PLAN.length) { equip(mc); next(1); } else { index = PLAN.length - 1; comparePresets(); holderClear(mc); clearBase(mc); next(5); } } }
                case 5 -> {
                    current = material(mc); if (current == null) return; check(current != previous, "clear(base) rebuilt a distinct material instance");
                    var row = new JsonObject(); row.addProperty("case", "clear_base_rebuild"); var hashes = verifyPixels(mc, current, row);
                    check(hashes.equals(HASHES.get(PLAN[index].label())), "same latest inputs recreate identical GPU channels after clear"); LIFECYCLE.add(row); next(6);
                }
                case 6 -> {
                    if (age < 15) return; previous = current; generationBeforeReload = ClientSkinManager.generation(); reloadStarted = true;
                    mc.reloadResourcePacks().whenComplete((nothing, error) -> { if (error != null) reloadFailure = error.toString(); resourceReloadDone = true; }); next(7);
                }
                case 7 -> {
                    if (!reloadStarted || !resourceReloadDone || mc.getOverlay() != null) return;
                    check(ClientSkinManager.generation() > generationBeforeReload, "real resource reload advanced the material generation");
                    current = material(mc); if (current == null) return; check(current != previous, "real resource reload does not resurrect the old material instance");
                    var row = new JsonObject(); row.addProperty("case", "actual_resource_reload_rebuild"); var hashes = verifyPixels(mc, current, row);
                    check(hashes.equals(HASHES.get(PLAN[index].label())), "resource reload recreates exact generated GPU channels"); LIFECYCLE.add(row); next(8);
                }
                case 8 -> { if (age == 18) requestCapture("after-actual-resource-reload-held.png"); if (captureDone && age > 18) finish(mc, "PASS", null); }
                default -> throw new AssertionError("Unknown phase " + phase);
            }
        } catch (Throwable error) { finish(mc, "FAIL", error); }
    }
}
