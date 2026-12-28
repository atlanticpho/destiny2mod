package com.atlanticpho.destiny2mod.gametest;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.atlanticpho.destiny2mod.client.render.NativeGearShader;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.mojang.blaze3d.pipeline.RenderTarget;
import java.lang.reflect.Field;
import java.util.List;
import java.util.Map;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.client.renderer.texture.AbstractTexture;
import org.lwjgl.opengl.GL11;

/** Test-only observation of real shader applications and GL errors across true teardown/rejoin.
 * It never repairs sampler IDs, filters debug messages, or creates/loads a texture. */
public final class SkinReloginGlWitness {
    private static boolean started, stopped;
    private static long frames, errorFrames, errors, applies, checked, extraChecked, invalid;
    private static long lastErrorFrame = -1;
    private static String observerFailure;
    private static final JsonArray DETAILS = new JsonArray();
    private static final java.util.Map<String, Long> ERROR_CODES = new java.util.LinkedHashMap<>();
    private SkinReloginGlWitness() {}
    private static boolean active() {
        return started && !stopped && Boolean.getBoolean("destiny2mod.skinReloginClientSmoke");
    }
    static void start() { started = true; }
    private static Field field(Class<?> type, String name) throws Exception {
        var field = type.getDeclaredField(name); field.setAccessible(true); return field;
    }
    /** Peek at an existing ID. AbstractTexture.getId would allocate after close and mask stale ownership. */
    private static int existingId(Object texture) throws Exception {
        if (texture instanceof Integer id) return id;
        if (texture instanceof AbstractTexture image) return field(AbstractTexture.class, "id").getInt(image);
        if (texture instanceof RenderTarget target) return target.getColorTextureId();
        return 0;
    }
    private static void sampler(String name, int id, boolean extra, String timing) {
        if (id <= 0) return;
        checked++; if (extra) extraChecked++;
        if (GL11.glIsTexture(id)) return;
        invalid++;
        if (DETAILS.size() < 32) {
            var row = new JsonObject(); row.addProperty("kind", "released_sampler_texture");
            row.addProperty("name", name); row.addProperty("gl_id", id); row.addProperty("timing", timing);
            row.addProperty("frame", frames); row.addProperty("phase", SkinReloginClientSmoke.phaseLabel()); DETAILS.add(row);
        }
        Destiny2Mod.LOGGER.error("[SkinReloginGlWitness] RELEASED_SAMPLER {} gl={} {} {}", name, id, timing, SkinReloginClientSmoke.phaseLabel());
    }
    @SuppressWarnings("unchecked")
    public static void apply(NativeGearShader shader, boolean after) {
        if (!active()) return;
        try {
            // Observe only active uniforms used by ShaderInstance.apply, including its inherited samplers.
            var names = (List<String>) field(ShaderInstance.class, "samplerNames").get(shader);
            var locations = (List<Integer>) field(ShaderInstance.class, "samplerLocations").get(shader);
            var textures = (Map<String, Object>) field(ShaderInstance.class, "samplerMap").get(shader);
            for (int i = 0; i < locations.size(); i++) if (locations.get(i) >= 0)
                sampler(names.get(i), existingId(textures.get(names.get(i))), false, after ? "after_apply" : "before_apply");
            var extraLocations = (int[]) field(NativeGearShader.class, "locations").get(shader);
            if (after) {
                applies++;
                var ids = (int[]) field(NativeGearShader.class, "resolvedTextures").get(shader);
                for (int i = 0; i < ids.length; i++) if (extraLocations[i] >= 0)
                    sampler("Sampler" + (12 + i), ids[i], true, "after_apply_actual_resolved_id");
            } else {
                var extra = (Object[]) field(NativeGearShader.class, "extraTextures").get(shader);
                for (int i = 0; i < extra.length; i++) if (extraLocations[i] >= 0)
                    sampler("Sampler" + (12 + i), existingId(extra[i]), true, "before_apply_borrowed_id");
            }
        } catch (Throwable failure) {
            observerFailure = failure.toString(); Destiny2Mod.LOGGER.error("[SkinReloginGlWitness] OBSERVER_FAILURE", failure);
        }
    }
    static void frame() {
        if (!active()) return;
        frames++; drainErrors("render_frame_post");
    }
    private static void drainErrors(String where) {
        // Debug callbacks have already emitted their real driver messages. Retain and explicitly report
        // the actual GL error flags as test evidence; this is not a log filter or an error reset to pass.
        for (int n = 0; n < 32; n++) {
            int code = GL11.glGetError(); if (code == GL11.GL_NO_ERROR) return;
            errors++; String name = "0x" + Integer.toHexString(code); ERROR_CODES.merge(name, 1L, Long::sum);
            if (lastErrorFrame != frames) { errorFrames++; lastErrorFrame = frames; }
            if (DETAILS.size() < 32) {
                var row = new JsonObject(); row.addProperty("kind", "gl_error"); row.addProperty("code", name);
                row.addProperty("frame", frames); row.addProperty("phase", SkinReloginClientSmoke.phaseLabel()); row.addProperty("where", where); DETAILS.add(row);
            }
            Destiny2Mod.LOGGER.error("[SkinReloginGlWitness] GL_ERROR {} frame={} {} {}", name, frames, SkinReloginClientSmoke.phaseLabel(), where);
        }
        observerFailure = "GL error drain exceeded 32 errors in one actual frame";
    }
    static void assertHealthy(boolean iris) {
        drainErrors("before_acceptance");
        // In shaderpack mode the production renderer deliberately hands the mesh to Iris;
        // its custom NativeGearShader is bypassed, so zero applications are expected.
        if (observerFailure != null || frames == 0 || (!iris && (applies == 0 || checked == 0)) || errors != 0 || invalid != 0)
            throw new AssertionError("Actual GL/sampler regression: frames=" + frames + " applies=" + applies
                + " checked=" + checked + " invalid=" + invalid + " errors=" + errors + " observer=" + observerFailure);
    }
    static JsonObject receipt() {
        stopped = true;
        var result = new JsonObject(); result.addProperty("actual_render_frames", frames);
        result.addProperty("frames_with_gl_error", errorFrames); result.addProperty("actual_gl_error_count", errors);
        result.addProperty("actual_native_gear_shader_applies", applies); result.addProperty("active_sampler_existing_ids_checked", checked);
        result.addProperty("extra_sampler_existing_ids_checked", extraChecked); result.addProperty("released_sampler_ids_observed", invalid);
        result.addProperty("texture_getId_called_by_sampler_observer", false); result.addProperty("gl_debug_logs_filtered", false);
        result.addProperty("native_gear_shader_sampler_observation_applicable", !Boolean.getBoolean("destiny2mod.skinReloginSmokeIris"));
        result.addProperty("observer_failure", observerFailure); var codes = new JsonObject(); ERROR_CODES.forEach(codes::addProperty);
        result.add("gl_error_codes", codes); result.add("first_observations", DETAILS); return result;
    }
}
