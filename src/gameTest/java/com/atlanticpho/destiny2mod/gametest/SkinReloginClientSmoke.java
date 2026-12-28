package com.atlanticpho.destiny2mod.gametest;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.atlanticpho.destiny2mod.client.gui.GunShaderScreen;
import com.atlanticpho.destiny2mod.client.render.MeshShaders;
import com.atlanticpho.destiny2mod.client.render.GunHandRenderContext;
import com.atlanticpho.destiny2mod.client.render.GunSurfaceProfiles;
import com.atlanticpho.destiny2mod.client.skin.ClientSkinManager;
import com.atlanticpho.destiny2mod.client.skin.SkinApplier;
import com.atlanticpho.destiny2mod.combat.ShotContext;
import com.atlanticpho.destiny2mod.component.ModDataComponents;
import com.atlanticpho.destiny2mod.item.GunItem;
import com.atlanticpho.destiny2mod.registry.ModRegistry;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.platform.NativeImage;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.ByteOrder;
import java.security.MessageDigest;
import java.util.HexFormat;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Properties;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.core.BlockPos;
import net.minecraft.network.protocol.game.ServerboundSetCarriedItemPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.storage.LevelResource;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderFrameEvent;
import org.lwjgl.opengl.GL11;
import org.lwjgl.system.MemoryUtil;

/** Real disconnect and same-save rejoin. No materialFor/textureFor/applyAsync calls,
 * no cache prewarming and no appearance screen: only production hand renders request the bake. */
@EventBusSubscriber(modid = Destiny2Mod.MODID, value = Dist.CLIENT)
public final class SkinReloginClientSmoke {
    private record Case(int slot, String weapon, String shader) {
        String label() { return weapon + "-" + shader.substring(shader.indexOf(':') + 1); }
    }
    private record Observation(String id, int slot, ResourceLocation texture,
                               ClientSkinManager.MaterialSet material, long serial) {}
    private record StaticEmissionObservation(String id, int slot, ResourceLocation color,
            boolean consumed, long generation, long serial, String bodyCaller, String renderType) {}
    private static final boolean RECLUSE = Boolean.getBoolean("destiny2mod.skinReloginSmokeRecluse");
    private static final Case[] PLAN = plan();
    private static Case[] plan() {
        var cases = new java.util.ArrayList<Case>();
        cases.add(new Case(0, "weapon_4230965989", "destiny2_shared:2357830697"));
        cases.add(new Case(1, "weapon_4230965989", "destiny2_shared:3650581589"));
        cases.add(new Case(2, "weapon_1392919471", "destiny2_shared:2357830697"));
        cases.add(new Case(3, "weapon_1392919471", "destiny2_shared:3650581589"));
        if (RECLUSE) {
            cases.add(new Case(4, "weapon_3354242550", "destiny2_shared:2357830697"));
            cases.add(new Case(5, "weapon_3354242550", "destiny2_shared:3650581589"));
        }
        return cases.toArray(Case[]::new);
    }
    private static final JsonObject RECEIPT = new JsonObject();
    private static final JsonArray CASES = new JsonArray();
    private static final Map<Integer, ItemStack> SAVED = new LinkedHashMap<>();
    private static final Map<Integer, ClientSkinManager.MaterialSet> BEFORE = new LinkedHashMap<>();
    private static final Map<Path, byte[]> CONFIG = new LinkedHashMap<>();
    private static final Map<String, String> RECLUSE_COLORS = new LinkedHashMap<>();
    private static final boolean IRIS = Boolean.getBoolean("destiny2mod.skinReloginSmokeIris");
    private static final String PACK = "photon_v1.3a.zip";
    private static boolean prepared, finished, disconnected, joining, rejoined, captureDone, restoring, teardownInProgress;
    private static int phase, age, startup, index, renderQueries, shaderScreensSeen;
    private static long startedAt, observations, generationBeforeExit;
    private static Object firstServer, firstLevel;
    private static String worldId, captureName;
    private static Path output;
    private static Observation latest;
    private static StaticEmissionObservation latestStaticEmission;
    private static long staticConsumerCalls, staticConsumerPositiveCalls;
    private static volatile boolean installed, serverVerified;
    private static volatile String failure;
    private SkinReloginClientSmoke() {}

    private static boolean active() { return Boolean.getBoolean("destiny2mod.skinReloginClientSmoke"); }
    static String phaseLabel() { return "phase_" + phase + (rejoined ? "_rejoined" : "_initial"); }
    private static void check(boolean value, String why) {
        if (!value) throw new AssertionError("Skin relogin: " + why);
    }
    private static void next(int value) { phase = value; age = 0; latest = null; latestStaticEmission = null; }
    /** Called only by the test-only mixin after an actual renderer selector invocation. */
    public static void observeRendererSelection(ItemStack stack, ResourceLocation base,
            ItemDisplayContext context, ResourceLocation selected) {
        if (!active() || finished) return;
        renderQueries++;
        if (!context.firstPerson()) return;
        var mc = Minecraft.getInstance(); if (mc.player == null || mc.level == null) return;
        String id = ShotContext.weaponId(stack);
        if (!id.equals(ShotContext.weaponId(mc.player.getMainHandItem()))) return;
        // forColor is a read-only lookup, unlike GunSkins.materialFor/textureFor.
        latest = new Observation(id, mc.player.getInventory().selected, selected,
            ClientSkinManager.forColor(selected), ++observations);
    }
    /** RETURN observation only: the real first-person body renderer decides whether E was consumed. */
    public static void observeStaticEmissionConsumer(RenderType type, ResourceLocation color, boolean consumed) {
        if (!active() || !IRIS || finished || phase != 2 || !GunHandRenderContext.active()) return;
        var selected = latest; var surface = GunSurfaceProfiles.current;
        if (selected == null || surface == null || !Objects.equals(color, surface.color())
                || !Objects.equals(color, selected.texture())) return;
        String caller = StackWalker.getInstance().walk(frames -> frames
            .filter(frame -> frame.getClassName().equals("com.atlanticpho.destiny2mod.client.bedrock.tacz.BedrockPolyMesh"))
            .map(frame -> frame.getClassName() + "." + frame.getMethodName()).findFirst().orElse(null));
        if (caller == null) return;
        staticConsumerCalls++; if (consumed) staticConsumerPositiveCalls++;
        latestStaticEmission = new StaticEmissionObservation(selected.id(), selected.slot(), color,
            consumed, ClientSkinManager.generation(), staticConsumerCalls, caller, String.valueOf(type));
    }
    private static void server(Minecraft mc, java.util.function.Consumer<ServerPlayer> task) {
        var uuid = mc.player.getUUID(); mc.getSingleplayerServer().execute(() -> {
            try { task.accept(Objects.requireNonNull(mc.getSingleplayerServer().getPlayerList().getPlayer(uuid))); }
            catch (Throwable error) { failure = error.toString(); Destiny2Mod.LOGGER.error("[SkinReloginClientSmoke] SERVER_FAIL", error); }
        });
    }
    private static Object callStatic(String type, String name) throws Exception { return Class.forName(type).getMethod(name).invoke(null); }
    private static Object call(Object owner, String name, Class<?> type, Object value) throws Exception {
        var method = owner.getClass().getMethod(name, type); method.setAccessible(true); return method.invoke(owner, value);
    }
    private static Object call(Object owner, String name) throws Exception {
        var method = owner.getClass().getMethod(name); method.setAccessible(true); return method.invoke(owner);
    }
    private static void configure(Minecraft mc) throws Exception {
        Path game = mc.gameDirectory.toPath().toRealPath();
        boolean disposable = game.equals(Path.of("E:/destiny2mod-workspace/validation/runs/fallen-client-smoke").toRealPath())
            || game.equals(Path.of("E:/destiny2mod-workspace/validation/runs/ghost-client-smoke").toRealPath());
        check(disposable, "only disposable developer game directories are used");
        output = game.resolve("skin-relogin-runtime/" + (IRIS ? "iris" : "vanilla")); Files.createDirectories(output);
        try {
            var config = callStatic("net.irisshaders.iris.Iris", "getIrisConfig");
            var field = config.getClass().getDeclaredField("propertiesPath"); field.setAccessible(true);
            Path file = ((Path) field.get(config)).toAbsolutePath().normalize().toRealPath();
            check(file.equals(game.resolve("config/iris.properties").toRealPath()), "Iris file belongs to developer directory");
            CONFIG.put(file, Files.readAllBytes(file));
            if (IRIS) {
                Path optionsFile = game.resolve("shaderpacks/" + PACK + ".txt");
                byte[] original = Files.exists(optionsFile) ? Files.readAllBytes(optionsFile) : null; CONFIG.put(optionsFile, original);
                var options = new Properties(); if (original != null) options.load(new ByteArrayInputStream(original));
                options.setProperty("NORMAL_MAPPING", "true"); options.setProperty("SPECULAR_MAPPING", "true");
                var bytes = new ByteArrayOutputStream(); options.store(bytes, "Disposable skin relogin fixture"); Files.write(optionsFile, bytes.toByteArray());
                call(config, "setShaderPackName", String.class, PACK);
            }
            call(config, "setShadersEnabled", boolean.class, IRIS); call(config, "save"); callStatic("net.irisshaders.iris.Iris", "reload");
        } catch (ClassNotFoundException absent) { check(!IRIS, "Iris mode requires actual installed Iris"); }
        assertRenderMode();
    }
    private static void assertRenderMode() throws Exception {
        check(MeshShaders.isIrisShaderPackInUse() == IRIS, "requested real shaderpack mode is active");
        if (IRIS) {
            check(!(boolean) callStatic("net.irisshaders.iris.Iris", "isFallback"), "Iris has no fallback");
            check(PACK.equals(String.valueOf(callStatic("net.irisshaders.iris.Iris", "getCurrentPackName"))), "actual Photon pack is selected");
        }
    }
    private static void restore() throws Exception {
        if (restoring || CONFIG.isEmpty()) return; restoring = true;
        for (var e : CONFIG.entrySet()) { if (e.getValue() == null) Files.deleteIfExists(e.getKey()); else Files.write(e.getKey(), e.getValue()); }
        callStatic("net.irisshaders.iris.Iris", "reload");
        for (var e : CONFIG.entrySet()) {
            if (e.getValue() == null) Files.deleteIfExists(e.getKey()); else Files.write(e.getKey(), e.getValue());
            check(e.getValue() == null ? !Files.exists(e.getKey()) : java.util.Arrays.equals(e.getValue(), Files.readAllBytes(e.getKey())), "developer config restored byte for byte");
        }
        RECEIPT.addProperty("disposable_configuration_restored_exactly", true);
    }
    private static void prepare(Minecraft mc) throws Exception {
        prepared = true; startedAt = System.nanoTime(); configure(mc); SkinReloginGlWitness.start(); firstServer = mc.getSingleplayerServer(); firstLevel = mc.level;
        Path save = mc.getSingleplayerServer().getWorldPath(LevelResource.ROOT).toAbsolutePath().normalize();
        check(save.startsWith(mc.gameDirectory.toPath().toAbsolutePath().normalize().resolve("saves")), "save is inside disposable developer directory");
        worldId = save.getFileName().toString(); RECEIPT.addProperty("world_id", worldId); RECEIPT.addProperty("save", save.toString());
        mc.setScreen(null); mc.options.renderDistance().set(4); mc.options.framerateLimit().set(60);
        mc.options.fov().set(70); mc.options.bobView().set(false); mc.options.setCameraType(CameraType.FIRST_PERSON);
        mc.options.tutorialStep = net.minecraft.client.tutorial.TutorialSteps.NONE; mc.getTutorial().setStep(net.minecraft.client.tutorial.TutorialSteps.NONE);
        server(mc, p -> {
            p.setGameMode(GameType.CREATIVE); p.setInvulnerable(true); p.getAbilities().flying = false; p.onUpdateAbilities(); p.getInventory().clearContent();
            var level = p.serverLevel(); level.setDayTime(6000); level.setWeatherParameters(6000, 0, false, false);
            for (int x = -5; x <= 5; x++) for (int z = -6; z <= 5; z++) {
                level.setBlock(new BlockPos(x, 79, z), Blocks.SMOOTH_STONE.defaultBlockState(), 2);
                for (int y = 80; y <= 84; y++) level.setBlock(new BlockPos(x, y, z), Blocks.AIR.defaultBlockState(), 2);
            }
            p.teleportTo(level, 0, 80, 3, 180, 0);
            for (var c : PLAN) {
                var item = ModRegistry.GENERATED_GUNS.get(c.weapon()); check(item != null, "real weapon exists " + c.weapon());
                var stack = new ItemStack(item.value()); ((GunItem) stack.getItem()).initializeStoredComponents(stack);
                stack.set(ModDataComponents.GUN_SKIN.get(), c.shader()); stack.set(ModDataComponents.GUN_AMMO.get(), 17 + c.slot());
                ShotContext.ensureWeaponId(stack); p.getInventory().setItem(c.slot(), stack); SAVED.put(c.slot(), stack.copy());
            }
            p.getInventory().selected = PLAN[0].slot(); p.inventoryMenu.broadcastFullState(); installed = true;
        }); next(1);
    }
    private static void verifyInventory(Minecraft mc) {
        for (var c : PLAN) {
            var expected = SAVED.get(c.slot()); var actual = mc.player.getInventory().getItem(c.slot());
            check(actual.is(ModRegistry.GENERATED_GUNS.get(c.weapon()).value()), "persistent weapon remains in slot " + c.slot());
            check(ShotContext.weaponId(expected).equals(ShotContext.weaponId(actual)), "weapon UUID persists in slot " + c.slot());
            check(c.shader().equals(actual.get(ModDataComponents.GUN_SKIN.get())), "GUN_SKIN persists in slot " + c.slot());
        }
    }
    private static void select(Minecraft mc) {
        int slot = PLAN[index].slot(); latest = null; mc.player.getInventory().selected = slot;
        mc.getConnection().send(new ServerboundSetCarriedItemPacket(slot));
    }
    private static boolean renderedReady(Minecraft mc) throws Exception {
        var c = PLAN[index]; var observation = latest;
        if (observation == null || observation.slot() != c.slot() || observation.material() == null) return false;
        var expected = SAVED.get(c.slot()); var set = observation.material();
        check(ShotContext.weaponId(expected).equals(observation.id()), "actual renderer drew the persisted instance");
        check(c.shader().equals(set.key().request().shader()), "actual renderer automatically selected the persisted shader");
        check(set.color().equals(observation.texture()), "actual renderer result is the ready MaterialSet color");
        if (rejoined) check(set != BEFORE.get(c.slot()), "new session rebuilt a material rather than retaining the previous session object");
        boolean needsStaticConsumer = IRIS && set.nativeGbuffer() && set.emission() != null;
        var staticConsumer = latestStaticEmission;
        if (needsStaticConsumer && (staticConsumer == null || !staticConsumer.consumed()
                || !set.color().equals(staticConsumer.color()) || staticConsumer.slot() != c.slot()
                || !observation.id().equals(staticConsumer.id()) || staticConsumer.generation() != ClientSkinManager.generation())) return false;
        var row = new JsonObject(); row.addProperty("phase", rejoined ? "after_true_rejoin" : "before_disconnect");
        row.addProperty("weapon", c.weapon()); row.addProperty("slot", c.slot()); row.addProperty("shader", c.shader()); row.addProperty("weapon_uuid", observation.id());
        row.addProperty("actual_renderer_selected_texture", observation.texture().toString()); row.addProperty("actual_renderer_observation_serial", observation.serial());
        row.addProperty("source_hash", set.key().sourceHash()); row.addProperty("generation", ClientSkinManager.generation()); row.addProperty("shader_screen_opened", false);
        var emissionEvidence = new JsonObject(); emissionEvidence.addProperty("applicable", needsStaticConsumer);
        emissionEvidence.addProperty("test_called_consumer_gate", false);
        if (needsStaticConsumer) {
            emissionEvidence.addProperty("actual_body_render_consumed_static_emission", staticConsumer.consumed());
            emissionEvidence.addProperty("actual_body_color", staticConsumer.color().toString());
            emissionEvidence.addProperty("actual_body_caller", staticConsumer.bodyCaller());
            emissionEvidence.addProperty("actual_render_type", staticConsumer.renderType());
            emissionEvidence.addProperty("actual_observation_serial", staticConsumer.serial());
            emissionEvidence.addProperty("generation", staticConsumer.generation());
        } else emissionEvidence.addProperty("not_applicable_reason", !IRIS ? "vanilla_mode" : !set.nativeGbuffer() ? "no_native_gbuffer" : "ready_material_has_no_static_emission");
        row.add("actual_static_emission_consumer", emissionEvidence);
        if (IRIS) verifyAlreadyLoadedIrisHolder(mc, set, row);
        if (c.weapon().equals("weapon_3354242550")) verifyReclusePixels(mc, c, set, row);
        CASES.add(row); if (!rejoined) BEFORE.put(c.slot(), set);
        Destiny2Mod.LOGGER.info("[SkinReloginClientSmoke] RENDER_PASS {} {}", rejoined ? "rejoined" : "initial", c.label()); return true;
    }
    /** Iris getHolder is read-only: getOrLoadHolder here would manufacture the association under test. */
    private static void verifyAlreadyLoadedIrisHolder(Minecraft mc, ClientSkinManager.MaterialSet set, JsonObject row) throws Exception {
        Object manager = Class.forName("net.irisshaders.iris.pbr.texture.PBRTextureManager").getField("INSTANCE").get(null);
        int colorId = mc.getTextureManager().getTexture(set.color()).getId();
        Object holder = call(manager, "getHolder", int.class, colorId);
        var defaultField = manager.getClass().getDeclaredField("defaultHolder"); defaultField.setAccessible(true);
        check(holder != null && holder != defaultField.get(manager), "actual hand render loaded a nondefault Iris PBR holder without test prewarming");
        int normalId = mc.getTextureManager().getTexture(set.normal()).getId();
        int specularId = mc.getTextureManager().getTexture(set.specular()).getId();
        check(((AbstractTexture) call(holder, "normalTexture")).getId() == normalId
            && ((AbstractTexture) call(holder, "specularTexture")).getId() == specularId,
            "already-rendered Iris holder uses the actual ready normal/specular channels");
        check(GL11.glIsTexture(colorId) && GL11.glIsTexture(normalId) && GL11.glIsTexture(specularId), "actual Iris material channels remain GPU-live");
        var iris = new JsonObject(); iris.addProperty("loaded_by_actual_renderer", true);
        iris.addProperty("test_called_getOrLoadHolder", false); iris.addProperty("color_gl_id", colorId);
        iris.addProperty("normal_gl_id", normalId); iris.addProperty("specular_gl_id", specularId); row.add("already_loaded_iris_pbr_holder", iris);
    }
    /** Read the current resource manifest and already-rendered GPU output; never request a bake. */
    private static void verifyReclusePixels(Minecraft mc, Case c, ClientSkinManager.MaterialSet set, JsonObject row) throws Exception {
        var base = set.key().request().base();
        var manifest = base.withPath(base.getPath().substring(0, base.getPath().length() - 4) + ".dye.json");
        int charts;
        try (var reader = mc.getResourceManager().getResourceOrThrow(manifest).openAsReader()) {
            var json = JsonParser.parseReader(reader).getAsJsonObject();
            charts = json.getAsJsonArray("charts").size();
        }
        check(charts > 0, "current Recluse resource has actual dye charts");
        var texture = mc.getTextureManager().getTexture(set.color()); int id = texture.getId();
        check(GL11.glIsTexture(id), "actual selected Recluse color texture is live on GPU");
        int oldBinding = GL11.glGetInteger(GL11.GL_TEXTURE_BINDING_2D), oldPack = GL11.glGetInteger(GL11.GL_PACK_ALIGNMENT);
        String hash, factoryHash; int changed = 0, width, height;
        try {
            GlStateManager._bindTexture(id); GL11.glPixelStorei(GL11.GL_PACK_ALIGNMENT, 1);
            width = GL11.glGetTexLevelParameteri(GL11.GL_TEXTURE_2D, 0, GL11.GL_TEXTURE_WIDTH);
            height = GL11.glGetTexLevelParameteri(GL11.GL_TEXTURE_2D, 0, GL11.GL_TEXTURE_HEIGHT);
            check(width > 0 && height > 0, "Recluse selected texture has actual GPU pixels");
            var pixels = MemoryUtil.memAlloc(width * height * 4).order(ByteOrder.nativeOrder());
            try (var input = mc.getResourceManager().getResourceOrThrow(base).open(); var factory = NativeImage.read(input)) {
                check(width == factory.getWidth() && height == factory.getHeight(), "current factory and selected Recluse atlas dimensions agree");
                GL11.glGetTexImage(GL11.GL_TEXTURE_2D, 0, GL11.GL_RGBA, GL11.GL_UNSIGNED_BYTE, pixels);
                var digest = MessageDigest.getInstance("SHA-256"); digest.update(pixels.asReadOnlyBuffer());
                hash = HexFormat.of().formatHex(digest.digest());
                for (int y = 0; y < height; y++) for (int x = 0; x < width; x++) {
                    int source = factory.getPixelRGBA(x, y), actual = pixels.getInt((y * width + x) * 4);
                    if (source != actual) changed++;
                    digest.update((byte) source); digest.update((byte) (source >>> 8));
                    digest.update((byte) (source >>> 16)); digest.update((byte) (source >>> 24));
                }
                factoryHash = HexFormat.of().formatHex(digest.digest());
            } finally { MemoryUtil.memFree(pixels); }
        } finally { GL11.glPixelStorei(GL11.GL_PACK_ALIGNMENT, oldPack); GlStateManager._bindTexture(oldBinding); }
        check(changed > 0 && !hash.equals(factoryHash), "actual ready Recluse GPU color differs from current factory atlas");
        String phaseKey = rejoined ? "rejoined:" : "initial:";
        for (var previous : RECLUSE_COLORS.entrySet()) if (previous.getKey().startsWith(phaseKey) && !previous.getKey().equals(phaseKey + c.shader()))
            check(!previous.getValue().equals(hash), "two actual Recluse shaders produce different GPU color pixels");
        RECLUSE_COLORS.put(phaseKey + c.shader(), hash);
        row.addProperty("current_dye_chart_count", charts); row.addProperty("actual_color_gl_id", id);
        row.addProperty("actual_gpu_color_sha256", hash); row.addProperty("factory_resource_color_sha256", factoryHash);
        row.addProperty("color_pixels_compared_with_current_factory", width * height); row.addProperty("color_pixels_different_from_current_factory", changed);
    }
    /** A rejected bake with the same key must not release the already published material's locations. */
    private static void rejectedUploadPreservesPublished(Minecraft mc) throws Exception {
        var material = BEFORE.get(PLAN[PLAN.length - 1].slot());
        var originals = new LinkedHashMap<ResourceLocation, AbstractTexture>();
        var ids = new LinkedHashMap<ResourceLocation, Integer>();
        for (var location : material.owned()) {
            var texture = mc.getTextureManager().getTexture(location); originals.put(location, texture); ids.put(location, texture.getId());
            check(GL11.glIsTexture(texture.getId()), "published owned texture was live before rejected upload");
        }
        var upload = java.util.Arrays.stream(SkinApplier.class.getDeclaredMethods()).filter(m -> m.getName().equals("upload")).findFirst().orElseThrow();
        upload.setAccessible(true); Throwable rejection = null;
        try {
            // This is the failure path, not prewarming: the incomplete same-key bake cannot publish.
            upload.invoke(null, material.key(), Map.of("normal", new BufferedImage(1, 1, BufferedImage.TYPE_INT_ARGB)),
                null, null, material.nativeGbuffer(), ClientSkinManager.generation());
        } catch (java.lang.reflect.InvocationTargetException expected) { rejection = expected.getCause(); }
        check(rejection != null, "deliberately incomplete same-key upload was rejected");
        for (var entry : originals.entrySet()) {
            var actual = mc.getTextureManager().getTexture(entry.getKey());
            check(actual == entry.getValue() && actual.getId() == ids.get(entry.getKey()) && GL11.glIsTexture(actual.getId()), "failed unregistered upload preserved the existing GPU owner at " + entry.getKey());
        }
        check(ClientSkinManager.forColor(material.color()) == material, "failed bake did not replace the published MaterialSet");
        var row = new JsonObject(); row.addProperty("status", "PASS"); row.addProperty("rejection", rejection.toString());
        row.addProperty("preserved_owned_texture_objects_and_gl_ids", originals.size()); row.addProperty("published_material_preserved", true);
        RECEIPT.add("same_key_failed_upload_rollback", row);
    }
    private static void capture(String name) { captureName = name; captureDone = false; }
    @SubscribeEvent public static void frame(RenderFrameEvent.Post event) {
        if (!active() || finished) return;
        SkinReloginGlWitness.frame();
        if (captureName == null) return;
        try (var image = Screenshot.takeScreenshot(Minecraft.getInstance().getMainRenderTarget())) {
            image.writeToFile(output.resolve(captureName)); captureName = null; captureDone = true;
        } catch (Throwable error) { failure = "capture: " + error; }
    }
    private static void finish(Minecraft mc, String status, Throwable error) {
        finished = true;
        var glObservation = SkinReloginGlWitness.receipt();
        if (error != null) { RECEIPT.addProperty("failure", error.toString()); Destiny2Mod.LOGGER.error("[SkinReloginClientSmoke] FAIL", error); }
        try { restore(); } catch (Throwable restoreError) { status = "FAIL"; RECEIPT.addProperty("restore_failure", restoreError.toString()); }
        RECEIPT.addProperty("status", status); RECEIPT.addProperty("phase", phase); RECEIPT.addProperty("actual_disconnect", disconnected); RECEIPT.addProperty("actual_same_save_rejoin", rejoined);
        RECEIPT.addProperty("iris", IRIS); RECEIPT.addProperty("shader_screens_opened", shaderScreensSeen); RECEIPT.addProperty("actual_renderer_selector_calls_observed", renderQueries);
        RECEIPT.addProperty("test_called_skin_synthesis_or_texture_selector", false); RECEIPT.addProperty("user_game_configuration_modified", false); RECEIPT.addProperty("old_export_or_oracle_used", false);
        RECEIPT.addProperty("recluse_extra_cases_enabled", RECLUSE); RECEIPT.add("actual_gl_and_sampler_observation", glObservation);
        RECEIPT.addProperty("actual_body_static_emission_gate_calls_observed", staticConsumerCalls);
        RECEIPT.addProperty("actual_body_static_emission_gate_positive_calls_observed", staticConsumerPositiveCalls);
        RECEIPT.addProperty("elapsed_seconds", (System.nanoTime() - startedAt) / 1e9); RECEIPT.add("cases", CASES);
        RECEIPT.addProperty("boundaries", (RECLUSE ? "Three" : "Two") + " real weapons x two dyes, actual save disconnect/rejoin, exact persistent slot/UUID/skin and observation-only real first-person selection. Optional Recluse additionally proves current nonempty dye charts and actual GPU color differences from factory and between dyes. Does not establish all weapons, shaderpacks, dynamic material transforms, or Destiny scene-lighting parity.");
        try { Files.createDirectories(output); Files.writeString(output.resolve("acceptance.json"), new GsonBuilder().setPrettyPrinting().create().toJson(RECEIPT)); }
        catch (Exception writeError) { Destiny2Mod.LOGGER.error("[SkinReloginClientSmoke] Receipt write failed", writeError); }
        Destiny2Mod.LOGGER.info("[SkinReloginClientSmoke] {} {}", status, RECEIPT); mc.stop();
    }
    @SubscribeEvent public static void tick(ClientTickEvent.Post event) {
        if (!active() || finished || teardownInProgress) return;
        var mc = Minecraft.getInstance(); mc.noRender = false; mc.options.pauseOnLostFocus = false;
        if (output == null) output = mc.gameDirectory.toPath().resolve("skin-relogin-runtime/" + (IRIS ? "iris" : "vanilla"));
        try {
            if (failure != null) throw new AssertionError(failure);
            if (mc.screen instanceof GunShaderScreen) { shaderScreensSeen++; throw new AssertionError("Appearance page must never be opened by this regression fixture"); }
            if (mc.screen instanceof net.minecraft.client.gui.screens.AccessibilityOnboardingScreen) { mc.screen.onClose(); return; }
            if (!prepared) {
                if (mc.player == null || mc.level == null || mc.getSingleplayerServer() == null) { check(++startup < 2400, "initial world startup timeout"); return; }
                prepare(mc); return;
            }
            check(System.nanoTime() - startedAt < 300_000_000_000L, "bounded five-minute fixture deadline"); check(++age < 1800, "phase " + phase + " timed out");
            if (mc.player != null) {
                mc.options.keyAttack.setDown(false); mc.options.keyUse.setDown(false); mc.options.keyUp.setDown(false); mc.options.keySprint.setDown(false); mc.getToasts().clear();
            }
            switch (phase) {
                case 1 -> { if (installed && age > 50 && SAVED.get(0) != null && ShotContext.weaponId(SAVED.get(0)).equals(ShotContext.weaponId(mc.player.getInventory().getItem(0)))) { verifyInventory(mc); select(mc); next(2); } }
                case 2 -> { if (age > 25 && renderedReady(mc)) { capture((rejoined ? "rejoined-" : "initial-") + PLAN[index].label() + "-held.png"); next(3); } }
                case 3 -> {
                    if (!captureDone || age < 8) return;
                    if (++index < PLAN.length) { select(mc); next(2); }
                    else if (rejoined) {
                        verifyInventory(mc); serverVerified = false;
                        server(mc, p -> { for (var c : PLAN) { var actual = p.getInventory().getItem(c.slot()); check(c.shader().equals(actual.get(ModDataComponents.GUN_SKIN.get())) && ShotContext.weaponId(SAVED.get(c.slot())).equals(ShotContext.weaponId(actual)), "actual reloaded server retains skin and UUID in original slot"); } serverVerified = true; }); next(8);
                    } else {
                        rejectedUploadPreservesPublished(mc);
                        generationBeforeExit = ClientSkinManager.generation(); RECEIPT.addProperty("generation_before_disconnect", generationBeforeExit); next(4);
                    }
                }
                case 4 -> {
                    // Normal disconnect saves the integrated server and player; no test-side re-insertion after this point.
                    phase = 5; age = 0; teardownInProgress = true;
                    try {
                        // Match PauseScreen.onDisconnect: close the level connection first.
                        // Minecraft.disconnect alone waits for a server that was never asked to stop.
                        mc.level.disconnect();
                        mc.disconnect(new net.minecraft.client.gui.screens.GenericMessageScreen(net.minecraft.network.chat.Component.translatable("menu.savingLevel")));
                        mc.setScreen(new TitleScreen()); disconnected = true;
                    }
                    finally { teardownInProgress = false; }
                    check(mc.player == null && mc.level == null && mc.getSingleplayerServer() == null, "actual session fully exited");
                    check(ClientSkinManager.generation() > generationBeforeExit, "real session teardown invalidates skin generation");
                    for (var set : BEFORE.values()) check(ClientSkinManager.forColor(set.color()) == null, "session teardown cleared old published materials");
                    RECEIPT.addProperty("generation_after_disconnect", ClientSkinManager.generation());
                }
                case 5 -> {
                    if (age < 25) return; check(!joining, "same world is opened exactly once"); joining = true; phase = 6; age = 0;
                    mc.createWorldOpenFlows().openWorld(worldId, () -> failure = "Actual same-save openWorld returned onFail");
                }
                case 6 -> {
                    if (mc.player == null || mc.level == null || mc.getSingleplayerServer() == null || mc.getOverlay() != null || age < 70) return;
                    check(mc.getSingleplayerServer() != firstServer && mc.level != firstLevel, "new integrated server and client level were created");
                    check(worldId.equals(mc.getSingleplayerServer().getWorldPath(LevelResource.ROOT).toAbsolutePath().normalize().getFileName().toString()), "the exact same save was reopened");
                    assertRenderMode(); verifyInventory(mc); rejoined = true; index = 0; mc.setScreen(null); select(mc); next(2);
                }
                case 8 -> { if (serverVerified && age > 10) {
                    check(renderQueries > 0 && observations > 0, "test-only renderer mixin really observed production calls");
                    if (RECLUSE) check(RECLUSE_COLORS.size() == 4, "both Recluse presets were compared before and after real rejoin");
                    assertRenderMode(); SkinReloginGlWitness.assertHealthy(IRIS); finish(mc, "PASS", null);
                } }
                default -> throw new AssertionError("Unexpected relogin phase " + phase);
            }
        } catch (Throwable error) { finish(mc, "FAIL", error); }
    }
}
