package com.atlanticpho.destiny2mod.gametest;

import com.atlanticpho.destiny2mod.api.TimelessAPI;
import com.atlanticpho.destiny2mod.api.client.gameplay.IClientPlayerGunOperator;
import com.atlanticpho.destiny2mod.client.animation.*;
import com.atlanticpho.destiny2mod.client.gameplay.LocalPlayerRecoil;
import com.atlanticpho.destiny2mod.client.animation.statemachine.NativeActionSelector;
import com.atlanticpho.destiny2mod.client.bedrock.BedrockGunModel;
import com.atlanticpho.destiny2mod.client.bedrock.BedrockPart;
import com.atlanticpho.destiny2mod.client.event.FirstPersonRenderGunEvent;
import com.atlanticpho.destiny2mod.client.render.AdsReticleMotion;
import com.mojang.blaze3d.vertex.PoseStack;
import com.atlanticpho.destiny2mod.component.ModDataComponents;
import com.atlanticpho.destiny2mod.item.GunDataAccess;
import com.atlanticpho.destiny2mod.registry.ModRegistry;
import com.atlanticpho.destiny2mod.util.math.MathUtil;
import com.google.gson.*;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import org.joml.Quaternionf;
import java.nio.file.Files;
import java.io.StringReader;
import java.util.*;

/** Installed-resource checks plus real ADS/hip fire transitions. Not native-game parity. */
final class NativeFirePoseBlendSmoke {
    static final JsonArray resources = new JsonArray(), frames = new JsonArray();
    static final Map<String, List<String>> currentPairs = new HashMap<>();
    static int samples, partialFrames, runnerSamples, normalizedPairs, fallbackWeapons, oldPairs;
    static boolean currentNormalized, currentSourceFallback;
    static boolean hipCaptured, adsCaptured, adsFireCaptured;
    static boolean baselineAimRequested, baselineExitRequested;
    static int stableAdsFrames;
    static int currentTick;
    static String currentWeapon;
    static String currentWeaponName, currentWeaponEnglishName;
    static JsonObject renderedPose;
    static final JsonObject captures = new JsonObject();
    static java.util.function.Consumer<BedrockGunModel> previousPoseProbe;
    static final java.util.function.Consumer<net.neoforged.neoforge.client.event.RenderFrameEvent.Post> visualFrames =
        event -> visualFrame(Minecraft.getInstance());
    static long firstShot;
    static final int EXPECTED_INVENTORIES = 37;

    static void require(boolean value, String why) { if (!value) throw new AssertionError(why); }
    static ObjectAnimationChannel channel(ObjectAnimation animation, String bone, ObjectAnimationChannel.ChannelType type) {
        require(animation != null && animation.getChannels().containsKey(bone), "Missing source channel " + bone);
        return animation.getChannels().get(bone).stream().filter(c -> c.type == type).findFirst().orElseThrow();
    }
    static Quaternionf rotation(float[] value) {
        if (value.length == 3) value = MathUtil.toQuaternion(value[0], value[1], value[2]);
        return new Quaternionf(value[0], value[1], value[2], value[3]);
    }
    static void compare(float[] actual, float[] hip, float[] ads, float weight, ObjectAnimationChannel.ChannelType type) {
        for (float value : actual) require(Float.isFinite(value), "Nonfinite live pose");
        if (type == ObjectAnimationChannel.ChannelType.ROTATION) {
            var expected = rotation(hip).slerp(rotation(ads), weight);
            require(Math.abs(Math.abs(expected.dot(rotation(actual))) - 1) < .00001, "Rotation blend mismatch");
        } else for (int i = 0; i < actual.length; i++)
            require(Math.abs(actual[i] - (hip[i] + (ads[i] - hip[i]) * weight)) < .00001, "Position/scale blend mismatch");
    }
    static JsonObject profile(Minecraft mc, String slug) throws Exception {
        var id = ResourceLocation.fromNamespaceAndPath("destiny2_gunpack", "native/" + slug + "_runtime.json");
        try (var reader = mc.getResourceManager().getResource(id).orElseThrow().openAsReader()) {
            return JsonParser.parseReader(reader).getAsJsonObject();
        }
    }
    static Map<Integer, String> inputs(JsonObject profile, String action) {
        var values = new HashMap<Integer, String>();
        profile.getAsJsonObject("context").entrySet().forEach(e -> values.put(Integer.valueOf(e.getKey()), e.getValue().getAsString()));
        if (profile.has("action_contexts") && profile.getAsJsonObject("action_contexts").has(action))
            profile.getAsJsonObject("action_contexts").getAsJsonObject(action).entrySet()
                .forEach(e -> values.put(Integer.valueOf(e.getKey()), e.getValue().getAsString()));
        return values;
    }
    static List<String> choices(JsonObject profile, String action) {
        return new NativeActionSelector(new StringReader(profile.get("selectors").toString()))
            .choices(action, inputs(profile, action)).stream().map(NativeActionSelector.Choice::animation).distinct().toList();
    }
    static boolean normalized(JsonObject profile) {
        return profile.has("source_ads_fire_dispatch") && "normalized_source_action_phase".equals(
            profile.getAsJsonObject("source_ads_fire_dispatch").get("time_policy").getAsString());
    }
    static boolean sourceFallback(JsonObject profile) {
        return profile.has("source_ads_fire_dispatch") && "absent".equals(
            profile.getAsJsonObject("source_ads_fire_dispatch").get("status").getAsString());
    }
    static List<String> alternatives(JsonObject profile, String hip) {
        if (sourceFallback(profile)) return List.of();
        if (normalized(profile)) return choices(profile, "iron_sight_fire");
        var map = profile.getAsJsonObject("mc_ads_fire_clips");
        require(map != null && map.has(hip), "Missing ADS evidence for " + hip + "; an absent map is not a source fallback");
        return List.of(map.get(hip).getAsString());
    }
    static float adsTime(ObjectAnimation hip, ObjectAnimation ads, float time, boolean normalized) {
        return normalized ? time * (ads.getMaxEndTimeS() / hip.getMaxEndTimeS()) : time;
    }
    static JsonArray vector(float[] value) {
        var result = new JsonArray(); for (float lane : value) result.add(lane); return result;
    }
    static JsonObject partPose(BedrockPart part) {
        var row = new JsonObject(); row.addProperty("bone", part.name);
        row.add("pivot_model_units", vector(new float[]{part.x, part.y, part.z}));
        row.add("translation_model_units", vector(new float[]{part.offsetX * 16, part.offsetY * 16, part.offsetZ * 16}));
        row.add("base_rotation_radians", vector(new float[]{part.xRot, part.yRot, part.zRot}));
        var q = part.additionalQuaternion;
        row.add("additional_rotation_quaternion", vector(new float[]{q.x, q.y, q.z, q.w}));
        return row;
    }
    static void rendered(BedrockGunModel model) {
        if (previousPoseProbe != null) previousPoseProbe.accept(model);
        var mc = Minecraft.getInstance(); if (mc.player == null || currentWeapon == null) return;
        var held = mc.player.getMainHandItem();
        var heldGun = com.atlanticpho.destiny2mod.api.item.IGun.getIGunOrNull(held);
        require(heldGun != null && currentWeapon.equals(heldGun.getGunId(held).getPath()), "Rendered capture changed held weapon");
        require(model == TimelessAPI.getGunDisplay(held).orElseThrow().getGunModel(), "Rendered model differs from held weapon display");
        var pose = new JsonObject(); pose.addProperty("tick", currentTick); pose.addProperty("time_ns", System.nanoTime());
        pose.addProperty("weapon", currentWeapon); pose.addProperty("weapon_name", currentWeaponName);
        pose.addProperty("held_display_model_identity_verified", true);
        var displayedState = TimelessAPI.getGunDisplay(held).orElseThrow().getAnimationStateMachine();
        var displayedContext = (com.atlanticpho.destiny2mod.client.animation.statemachine.GunAnimationStateContext) displayedState.getContext();
        pose.addProperty("aim", displayedContext.getAimingProgress());
        pose.addProperty("tick_endpoint_aim", IClientPlayerGunOperator.fromLocalPlayer(mc.player).getClientAimingProgress(1));
        var root = model.getRootNode(); require(root != null, "Missing rendered gun root");
        pose.add("gun_root", partPose(root));
        var path = model.getMuzzleFlashPosPath(); require(path != null && path.size() >= 2, "Missing rendered weapon mount path");
        var transform = new PoseStack(); var chain = new JsonArray();
        for (var bone : path.subList(0, path.size() - 1)) {
            bone.translateAndRotateAndScale(transform); chain.add(partPose(bone));
        }
        var matrix = transform.last().pose();
        var position = matrix.getTranslation(new org.joml.Vector3f());
        var orientation = matrix.getUnnormalizedRotation(new Quaternionf()).normalize();
        pose.add("weapon_mount_model_position", vector(new float[]{position.x * 16, position.y * 16, position.z * 16}));
        pose.add("weapon_mount_model_rotation", vector(new float[]{orientation.x, orientation.y, orientation.z, orientation.w}));
        pose.add("weapon_mount_path", chain);
        pose.addProperty("optic_available", AdsReticleMotion.actualOpticNdc != null);
        if (AdsReticleMotion.actualOpticNdc != null) {
            pose.addProperty("optic_x", AdsReticleMotion.actualOpticNdc.x); pose.addProperty("optic_y", AdsReticleMotion.actualOpticNdc.y);
        }
        if (AdsReticleMotion.neutralOpticNdc != null) {
            pose.addProperty("neutral_optic_x", AdsReticleMotion.neutralOpticNdc.x); pose.addProperty("neutral_optic_y", AdsReticleMotion.neutralOpticNdc.y);
        }
        pose.addProperty("reticle_gui_offset_x", AdsReticleMotion.lastX); pose.addProperty("reticle_gui_offset_y", AdsReticleMotion.lastY);
        pose.addProperty("reticle_applied_this_frame", AdsReticleMotion.appliedThisFrame);
        // FirstPersonRenderGunEvent invokes this before cleanAnimationTransform.
        // Reading nodes at RenderFrameEvent.Post would otherwise record reset
        // transforms, not the pose that produced the screenshot.
        renderedPose = pose;
    }
    static void capture(Minecraft mc, String phase) {
        require(currentWeapon != null && renderedPose != null, "Screenshot has no rendered pose evidence");
        try (var image = net.minecraft.client.Screenshot.takeScreenshot(mc.getMainRenderTarget())) {
            var directory = mc.gameDirectory.toPath().resolve("screenshots/native-fire-pose-blend"); Files.createDirectories(directory);
            var file = directory.resolve(currentWeapon + "-" + phase + ".png"); image.writeToFile(file);
            var evidence = new JsonObject(); evidence.addProperty("file", file.toAbsolutePath().toString());
            evidence.addProperty("weapon", currentWeapon); evidence.addProperty("weapon_name", currentWeaponName);
            evidence.addProperty("weapon_english_name", currentWeaponEnglishName);
            evidence.addProperty("tick", currentTick); evidence.addProperty("shots", LocalPlayerRecoil.appliedShots - firstShot);
            evidence.addProperty("pitch", mc.player.getXRot()); evidence.add("rendered_pose", renderedPose.deepCopy());
            captures.add(phase, evidence);
        } catch (java.io.IOException failure) { throw new AssertionError("Cannot save firing screenshot", failure); }
    }
    static void visualFrame(Minecraft mc) {
        if (currentTick < 65 || currentTick >= 100 || mc.player == null || renderedPose == null) return;
        if (renderedPose.get("tick").getAsInt() != currentTick) return;
        float aim = renderedPose.get("aim").getAsFloat();
        stableAdsFrames = baselineAimRequested && aim >= .999f ? stableAdsFrames + 1 : 0;
        if (!hipCaptured && !baselineAimRequested && aim <= .001f) {
            capture(mc, "stable-hip"); hipCaptured = true;
        } else if (baselineAimRequested && !adsCaptured && stableAdsFrames >= 3) {
            capture(mc, "stable-ads"); adsCaptured = true;
            captures.getAsJsonObject("stable-ads").addProperty("consecutive_settled_render_frames", stableAdsFrames);
        }
    }
    static JsonObject endpoints(ObjectAnimation ads, ObjectAnimation idle) {
        var result = new JsonObject();
        for (var entry : ads.getChannels().entrySet()) for (var c : entry.getValue()) {
            var row = new JsonObject(); row.add("start", vector(c.getResult(0)));
            row.add("end", vector(c.getResult(ads.getMaxEndTimeS())));
            if (idle != null && idle.getChannels().containsKey(entry.getKey())) {
                var reference = channel(idle, entry.getKey(), c.type).getResult(0);
                row.add("ads_idle_start", vector(reference));
            }
            result.add(entry.getKey() + ":" + c.type, row);
        }
        // Differences from idle are recorded, not silently flattened. A source
        // fire endpoint need not be numerically identical to source idle.
        return result;
    }
    static void checkRunner(ObjectAnimation hip, ObjectAnimation ads, boolean normalized) {
        var live = new ObjectAnimation(hip); float[] weight = {0};
        if (ads != null) live.bindPoseBlend(ads, () -> weight[0], normalized);
        var delivered = new IdentityHashMap<ObjectAnimationChannel, float[]>();
        for (var entry : live.getChannels().entrySet()) for (var c : entry.getValue()) {
            c.addListener(new AnimationListener() {
                public void update(float[] value, boolean blend) { delivered.put(c, value.clone()); }
                public float[] initialValue() { return c.getResult(0).clone(); }
                public ObjectAnimationChannel.ChannelType getType() { return c.type; }
            });
        }
        var runner = new ObjectAnimationRunner(live); runner.pause();
        // Same real runner survives forward/reverse ADS changes. Pausing makes
        // each explicitly positioned sample deterministic; update() still runs
        // the production channel/listener and timeline boundary path.
        for (float w : new float[]{0, .25f, .5f, 1, .5f, 0}) {
            weight[0] = w;
            for (float phase : new float[]{0, .0001f, .13f, .6f, .9999f, 1}) {
                runner.setProgressNs(Math.round(hip.getMaxEndTimeS() * phase * 1e9));
                delivered.clear(); runner.update(false);
                float time = runner.getProgressNs() / 1e9f;
                for (var entry : live.getChannels().entrySet()) for (var c : entry.getValue()) {
                    var original = channel(hip, entry.getKey(), c.type);
                    var target = ads == null ? original : channel(ads, entry.getKey(), c.type);
                    float targetTime = ads == null ? time : adsTime(hip, ads, time, normalized);
                    require(delivered.containsKey(c), "Runner did not deliver source pose");
                    compare(delivered.get(c), original.getResult(time), target.getResult(targetTime), ads == null ? 0 : w, c.type);
                    require(original != c, "Prototype channel aliased"); samples++;
                }
                runnerSamples++;
            }
        }
        require(live.getSoundChannel() == null || live.getSoundChannel().content == hip.getSoundChannel().content,
            "Shot audio no longer owned by source timeline");
    }
    static void verifyResources(Minecraft mc) throws Exception {
        NativeFireTransitionChecks.checkThousandReentries();
        var weapons = mc.getResourceManager().listResources("native", id -> id.getNamespace().equals("destiny2_gunpack")
            && id.getPath().endsWith("_inventory.json")).keySet().stream()
            .map(id -> id.getPath().substring(7).replace("_inventory.json", "")).sorted().toList();
        require(weapons.size() == EXPECTED_INVENTORIES, "Expected all 37 inventories, found " + weapons.size());
        int failures = 0;
        for (String slug : weapons) {
            var row = new JsonObject(); row.addProperty("weapon", slug); resources.add(row);
            try {
            var stack = new ItemStack(slug.equals("mountaintop") ? ModRegistry.MOUNTAINTOP_GUN.get() : ModRegistry.GENERATED_GUNS.get(slug).value());
            var controller = TimelessAPI.getGunDisplay(stack).orElseThrow().getAnimationStateMachine().getAnimationController();
            var profile = profile(mc, slug); boolean normalized = normalized(profile), fallback = sourceFallback(profile);
            if (normalized) {
                var dispatch = profile.getAsJsonObject("source_ads_fire_dispatch");
                require(dispatch.get("original_ads_action_dispatch_recovered").getAsBoolean(), "Unverified source ADS dispatch");
                row.addProperty("time_policy", dispatch.get("time_policy").getAsString());
                row.add("source_selection", dispatch.get("source_selection"));
            }
            var hips = choices(profile, "fire"); require(!hips.isEmpty(), "No source firing choices");
            var checks = new JsonArray(); row.add("runner_pairs", checks);
            if (fallback) {
                var dispatch = profile.getAsJsonObject("source_ads_fire_dispatch");
                require(dispatch.getAsJsonObject("source_selection").get("status").getAsString().equals("absent"), "Unproven source fallback");
                require(profile.getAsJsonObject("mc_ads_fire_clips").isEmpty(), "Source fallback still has artificial ADS pair");
                row.add("source_fallback_evidence", dispatch.get("source_selection")); fallbackWeapons++;
            }
            String idleName = profile.getAsJsonObject("motion_overrides").has("iron_sight_idle")
                ? profile.getAsJsonObject("motion_overrides").get("iron_sight_idle").getAsString()
                : choices(profile, "iron_sight_idle").getFirst();
            var idle = controller.getPrototype(idleName);
            for (String hipName : hips) {
                var hip = controller.getPrototype(hipName); require(hip != null, "Missing original hip clip " + hipName);
                var targets = alternatives(profile, hipName);
                if (fallback) {
                    checkRunner(hip, null, false);
                    var entry = new JsonObject(); entry.addProperty("hip", hipName); entry.addProperty("source_fallback", true); checks.add(entry);
                } else for (String adsName : targets) {
                    var ads = controller.getPrototype(adsName); require(ads != null, "Missing original ADS clip " + adsName);
                    if (normalized) {
                        require(adsName.startsWith("native."), "Source ADS still uses synthetic clip " + adsName);
                        require(profile.getAsJsonObject("mc_ads_fire_clips").has(hipName), "Production dispatch would omit this hip clip");
                        boolean proven = false;
                        for (var proof : profile.getAsJsonObject("source_ads_fire_dispatch").getAsJsonArray("clips"))
                            if (adsName.equals("native." + proof.getAsJsonObject().get("tag").getAsString().toLowerCase(Locale.ROOT))) {
                                require(proof.getAsJsonObject().getAsJsonObject("provenance").has("source_sha256"), "Missing original ADS source SHA");
                                proven = true; break;
                            }
                        require(proven, "ADS selector candidate lacks original pose provenance " + adsName);
                        normalizedPairs++;
                    } else oldPairs++;
                    checkRunner(hip, ads, normalized);
                    NativeFireTransitionChecks.checkPair(hip, ads, normalized);
                    var entry = new JsonObject(); entry.addProperty("hip", hipName); entry.addProperty("ads", adsName);
                    entry.addProperty("hip_seconds", hip.getMaxEndTimeS()); entry.addProperty("ads_seconds", ads.getMaxEndTimeS());
                    entry.addProperty("normalized_phase", normalized); entry.addProperty("runner_sampled", true);
                    entry.add("stationary_ads_endpoints", endpoints(ads, idle)); checks.add(entry);
                }
            }
            row.addProperty("status", fallback ? "source_fallback_to_ordinary_fire_checked" : normalized ? "native_ADS_action_runner_checked" : "same_duration_adapter_runner_checked");
            } catch (Exception | AssertionError failure) {
                failures++; row.addProperty("status", "failed"); row.addProperty("error", failure.toString());
            }
        }
        var audit = new JsonObject(); audit.addProperty("expected_inventories", EXPECTED_INVENTORIES);
        audit.addProperty("test_contract", "owned_source_ads_normalized_phase_v2");
        audit.addProperty("checked_inventories", resources.size()); audit.addProperty("failed_inventories", failures);
        audit.addProperty("source_fallback_weapons", fallbackWeapons); audit.addProperty("normalized_pairs", normalizedPairs);
        audit.addProperty("same_duration_adapter_pairs", oldPairs); audit.addProperty("runner_samples", runnerSamples); audit.add("weapons", resources);
        audit.addProperty("transition_listener_samples", NativeFireTransitionChecks.listenerSamples);
        audit.addProperty("high_frequency_transition_reentries", NativeFireTransitionChecks.repeatedShots);
        audit.addProperty("maximum_transition_origin_history", NativeFireTransitionChecks.maximumHistory);
        Files.writeString(mc.gameDirectory.toPath().resolve("native-fire-pose-resources.json"), new GsonBuilder().setPrettyPrinting().create().toJson(audit));
        require(resources.size() == EXPECTED_INVENTORIES && failures == 0, "Inventory runner audit failed; see native-fire-pose-resources.json (" + failures + " failures)");
        String weapon = com.atlanticpho.destiny2mod.api.item.IGun.getIGunOrNull(mc.player.getMainHandItem())
            .getGunId(mc.player.getMainHandItem()).getPath();
        currentWeapon = weapon;
        require(weapon.equals(System.getProperty("destiny2mod.sourceSmokeWeapon", "weapon_3504336176").split(",")[0]),
            "Equipped weapon differs from the requested smoke weapon");
        var inventoryId = ResourceLocation.fromNamespaceAndPath("destiny2_gunpack", "native/" + weapon + "_inventory.json");
        try (var reader = mc.getResourceManager().getResource(inventoryId).orElseThrow().openAsReader()) {
            var inventory = JsonParser.parseReader(reader).getAsJsonObject();
            currentWeaponName = inventory.has("name") ? inventory.get("name").getAsString()
                : inventory.getAsJsonObject("item").getAsJsonObject("displayProperties").get("name").getAsString();
            currentWeaponEnglishName = inventory.has("english_name") ? inventory.get("english_name").getAsString() : currentWeaponName;
        }
        var current = profile(mc, weapon); currentNormalized = normalized(current); currentSourceFallback = sourceFallback(current);
        for (String hip : choices(current, "fire")) currentPairs.put(hip, alternatives(current, hip));
    }
    static void tick(Minecraft mc, int tick) throws Exception {
        currentTick = tick;
        var op = IClientPlayerGunOperator.fromLocalPlayer(mc.player);
        if (tick == 1) mc.player.getInventory().selected = 0;
        if (tick == 60) verifyResources(mc);
        if (tick == 61) {
            mc.options.bobView().set(false); mc.options.framerateLimit().set(60);
            previousPoseProbe = FirstPersonRenderGunEvent.posedModelProbe;
            FirstPersonRenderGunEvent.posedModelProbe = NativeFirePoseBlendSmoke::rendered;
            net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener(
                net.neoforged.neoforge.client.event.RenderFrameEvent.Post.class, visualFrames);
        }
        // Add a stationary baseline before the existing firing sequence at
        // tick 100. Its shot/aim-change schedule remains unchanged.
        // The resource audit may cause several catch-up ticks in one frame.
        // Tick numbers alone cannot prove that a baseline has been rendered.
        if (tick >= 66 && hipCaptured && !baselineAimRequested) {
            op.aim(true); baselineAimRequested = true;
        }
        if (adsCaptured && !baselineExitRequested) {
            op.aim(false); baselineExitRequested = true;
        }
        if (tick == 80) {
            mc.options.bobView().set(false); mc.options.framerateLimit().set(60);
            firstShot = LocalPlayerRecoil.appliedShots;
            var uuid = mc.player.getUUID();
            mc.getSingleplayerServer().execute(() -> {
                var p = mc.getSingleplayerServer().getPlayerList().getPlayer(uuid);
                p.getMainHandItem().set(ModDataComponents.GUN_AMMO.get(), GunDataAccess.magazineSize(p.getMainHandItem()));
                p.inventoryMenu.broadcastChanges();
            });
        }
        if (tick == 100) require(hipCaptured && adsCaptured && baselineExitRequested
            && op.getClientAimingProgress(1) <= .001f, "Rendered stationary baselines did not finish before firing");
        if (tick == 100 || tick == 124) mc.options.keyAttack.setDown(true);
        if (tick == 112) mc.options.keyAttack.setDown(false);
        if (tick == 106 || tick == 124) op.aim(true);
        if (tick == 115 || tick == 133) op.aim(false);
        if (tick == 138) mc.options.keyAttack.setDown(false);
        if (tick == 145) op.aim(true); // Switch view while the last shot is still playing.
        if (tick == 190) {
            require(LocalPlayerRecoil.appliedShots - firstShot >= 1, "No real firing coverage");
            require(partialFrames >= 3 && frames.size() > 10, "Missing partial-ADS render coverage");
            require(LocalPlayerRecoil.angularFailures == 0, "Recoil regression");
            require(hipCaptured && adsCaptured && adsFireCaptured, "Missing hip/ADS/ADS-fire visual capture");
            var result = new JsonObject(); result.add("weapons", resources); result.add("frames", frames);
            result.addProperty("test_contract", "owned_source_ads_normalized_phase_v2");
            result.addProperty("samples", samples); result.addProperty("partial_ads_frames", partialFrames);
            result.addProperty("inventories", resources.size()); result.addProperty("expected_inventories", EXPECTED_INVENTORIES);
            result.addProperty("runner_samples", runnerSamples); result.addProperty("normalized_pairs", normalizedPairs);
            result.addProperty("source_fallback_weapons", fallbackWeapons); result.addProperty("same_duration_adapter_pairs", oldPairs);
            result.addProperty("shots", LocalPlayerRecoil.appliedShots - firstShot);
            result.addProperty("original_visual_parity_verified", false);
            result.addProperty("weapon", currentWeapon); result.add("captures", captures);
            result.addProperty("weapon_name", currentWeaponName); result.addProperty("weapon_english_name", currentWeaponEnglishName);
            result.addProperty("model_pose_capture_before_transform_reset", true);
            Files.writeString(mc.gameDirectory.toPath().resolve("native-fire-pose-blend.json"), new GsonBuilder().setPrettyPrinting().create().toJson(result));
            Files.writeString(mc.gameDirectory.toPath().resolve("native-fire-pose-blend-" + currentWeapon + ".json"), new GsonBuilder().setPrettyPrinting().create().toJson(result));
            FirstPersonRenderGunEvent.posedModelProbe = previousPoseProbe;
            net.neoforged.neoforge.common.NeoForge.EVENT_BUS.unregister(visualFrames);
            mc.stop();
        }
    }
    static void frame(Minecraft mc) {
        if (mc.player == null || currentPairs.isEmpty()) return;
        var sm = TimelessAPI.getGunDisplay(mc.player.getMainHandItem()).orElseThrow().getAnimationStateMachine();
        var runner = sm.getAnimationController().getAnimation(0);
        if (runner == null) return;
        while (runner.getTransitionTo() != null) runner = runner.getTransitionTo();
        String name = runner.getAnimation().name; var alternatives = currentPairs.get(name);
        if (alternatives == null) return;
        float aim = ((com.atlanticpho.destiny2mod.client.animation.statemachine.GunAnimationStateContext)sm.getContext()).getAimingProgress();
        float time = runner.getProgressNs() / 1e9f;
        var hip = sm.getAnimationController().getPrototype(name);
        ObjectAnimation ads = null;
        try {
            var targetField = ObjectAnimationChannel.class.getDeclaredField("poseAlternative"); targetField.setAccessible(true);
            var scaleField = ObjectAnimationChannel.class.getDeclaredField("poseTimeScale"); scaleField.setAccessible(true);
            // The authored selector may contain several weighted ADS choices.
            // Identify the actual latched prototype; the audit map's first
            // choice is not evidence that the live selector picked that one.
            var first = runner.getAnimation().getChannels().entrySet().iterator().next();
            var sample = first.getValue().getFirst(); Object actualTarget = targetField.get(sample);
            if (!currentSourceFallback) {
                for (String candidate : alternatives) {
                    var prototype = sm.getAnimationController().getPrototype(candidate);
                    if (channel(prototype, first.getKey(), sample.type) == actualTarget) { ads = prototype; break; }
                }
                require(ads != null, "Live runner is not bound to an authored ADS candidate");
            } else require(actualTarget == null, "Absent source ADS action unexpectedly bound a substitute");
            for (var entry : runner.getAnimation().getChannels().entrySet()) for (var c : entry.getValue()) {
                var original = channel(hip, entry.getKey(), c.type);
                var target = ads == null ? original : channel(ads, entry.getKey(), c.type);
                require(targetField.get(c) == (ads == null ? null : target), "Mixed ADS choices within one shot");
                if (ads != null) require(Math.abs(scaleField.getFloat(c) - (currentNormalized ? ads.getMaxEndTimeS() / hip.getMaxEndTimeS() : 1)) < .000001,
                    "Wrong live ADS duration mapping");
                compare(c.getResult(time), original.getResult(time),
                    target.getResult(ads == null ? time : adsTime(hip, ads, time, currentNormalized)), ads == null ? 0 : aim, c.type);
            }
        } catch (ReflectiveOperationException failure) { throw new AssertionError("Cannot inspect production pose binding", failure); }
        if (aim > .001 && aim < .999) partialFrames++;
        var row = new JsonObject(); row.addProperty("phase", time); row.addProperty("aim", aim);
        row.addProperty("tick", currentTick); row.addProperty("time_ns", System.nanoTime());
        row.addProperty("hip_clip", name); row.addProperty("normalized_phase", currentNormalized);
        row.addProperty("source_fallback", currentSourceFallback);
        if (ads != null) { row.addProperty("ads_clip", ads.name); row.addProperty("ads_time", adsTime(hip, ads, time, currentNormalized)); }
        row.addProperty("shot", LocalPlayerRecoil.appliedShots - firstShot); row.addProperty("pitch", mc.player.getXRot());
        if (renderedPose != null) row.add("rendered_pose", renderedPose.deepCopy());
        if (!adsFireCaptured && aim >= .999f && LocalPlayerRecoil.appliedShots > firstShot
                && time > .01f && time < hip.getMaxEndTimeS() * .8f) {
            capture(mc, "ads-fire"); adsFireCaptured = true; row.addProperty("screenshot", "ads-fire");
        }
        frames.add(row);
    }
}
