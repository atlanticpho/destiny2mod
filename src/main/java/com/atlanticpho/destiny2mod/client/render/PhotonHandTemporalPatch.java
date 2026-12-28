package com.atlanticpho.destiny2mod.client.render;

import java.util.regex.Pattern;

/** Bounded, in-memory compatibility transform for the traced Photon TAA consumer. */
public final class PhotonHandTemporalPatch {
    public static final String ENABLED = "d2WeaponHandTemporal";
    public static final String MATRIX = "d2WeaponHandCurrentToPreviousClip";
    private static final Pattern VELOCITY = Pattern.compile(
        "closest\\.xy\\s*-\\s*reproject_scene_space\\s*\\(\\s*closest_scene\\s*,\\s*hand\\s*,\\s*is_lod\\s*\\)\\s*\\.xy");
    private static final Pattern MAIN = Pattern.compile("\\bvoid\\s+main\\s*\\(\\s*\\)\\s*\\{");
    private static final String DECLARATIONS = """
        uniform bool d2WeaponHandTemporal;
        uniform mat4 d2WeaponHandCurrentToPreviousClip;
        uniform sampler2D d2OwnedMotionTex;
        uniform bool d2OwnedMotionAvailable;
        vec2 d2WeaponHandHistoryUv(vec3 current_screen, vec2 fallback_uv, bool is_hand, bool is_lod) {
            // Same-frame owned fragments only. Depth witnesses reject subsequent occluders.
            // This applies equally to independently posed hand parts and world-held rigid meshes.
            if (d2OwnedMotionAvailable && !is_lod) {
                ivec2 size = textureSize(d2OwnedMotionTex, 0);
                ivec2 pixel = ivec2(current_screen.xy * vec2(size));
                if (all(greaterThanEqual(pixel, ivec2(0))) && all(lessThan(pixel, size))) {
                    vec4 owned = texelFetch(d2OwnedMotionTex, pixel, 0);
                    if (owned.w > 0.5 && abs(owned.z - current_screen.z) <= 0.0000002
                        && !any(isnan(owned)) && !any(isinf(owned))) return owned.xy;
                }
            }
            if (!d2WeaponHandTemporal || !is_hand || is_lod) return fallback_uv;
            // Photon colortex5 is resolved history, not a raw previous jittered frame.
            // Preserve its native-resolution convention: remove current jitter for the
            // rigid motion map, then restore that same jitter before deriving velocity.
            vec2 current_jitter = taa_offset * 0.66;
            vec3 current_ndc = current_screen * 2.0 - 1.0;
            current_ndc.xy -= current_jitter;
            vec4 old_clip = d2WeaponHandCurrentToPreviousClip * vec4(current_ndc, 1.0);
            if (old_clip.w <= 0.000001 || any(isnan(old_clip)) || any(isinf(old_clip))) return fallback_uv;
            return (old_clip.xy / old_clip.w + current_jitter) * 0.5 + 0.5;
        }
        """;

    private PhotonHandTemporalPatch() {}

    /** Unsupported source is returned byte-for-byte unchanged; file names are not evidence. */
    public static String patch(String source) {
        if (source == null || source.contains(ENABLED) || source.contains(MATRIX)) return source;
        if (!PhotonShaderSource.mayContain(source, "reproject_scene_space")) return source;
        String clean = PhotonShaderSource.clean(source);
        if (!clean.contains("reproject_scene_space")) return source;
        String compact = PhotonShaderSource.compact(clean);
        if (!compact.contains("boolhand=closest.z<hand_depth;")
            || !compact.contains("vec3closest_view=screen_to_view_space(closest,false,is_lod);")
            || !compact.contains("vec3closest_scene=view_to_scene_space(closest_view);")
            || !compact.contains("vec3camera_offset=hand?vec3(0.0):cameraPosition-previousCameraPosition;")
            || !compact.contains("transform(gbufferPreviousModelView,scene_pos+camera_offset)")
            || !compact.contains("project_and_divide(previous_projection_matrix,previous_pos)")
            || !compact.contains("vec2previous_uv=uv-velocity;")
            || !compact.contains("catmull_rom_filter_fast_rgb(colortex5,previous_uv,0.6)")
            // Iris JCPP expands macros before patchComposite. These anchors reject
            // disabled TAA and TAAU, whose viewport/history coordinate contract differs.
            || !compact.contains("vec3current_color=texelFetch(colortex0,texel,0).rgb;")
            || !compact.contains("vec2jitter_offset=taa_offset*0.66;")
            || !compact.contains("uniformvec2taa_offset;")
            || !compact.contains("uniformsampler2Ddepthtex0;")) return source;
        var consumer = VELOCITY.matcher(clean);
        if (!consumer.find() || consumer.find()) return source;
        var main = MAIN.matcher(clean);
        if (!main.find() || main.find()) return source;
        // Work on comment-free source so a quoted/commented pseudo consumer cannot be patched.
        String replacement = "closest.xy - d2WeaponHandHistoryUv(closest, "
            + "reproject_scene_space(closest_scene, hand, is_lod).xy, hand, is_lod)";
        String changed = VELOCITY.matcher(clean).replaceFirst(java.util.regex.Matcher.quoteReplacement(replacement));
        main = MAIN.matcher(changed);
        if (!main.find()) return source;
        return changed.substring(0, main.start()) + DECLARATIONS + changed.substring(main.start());
    }

    public static boolean patched(String source) {
        return source != null && source.contains("uniform bool " + ENABLED + ";")
            && source.contains("uniform mat4 " + MATRIX + ";")
            && source.contains("d2WeaponHandHistoryUv(closest,");
    }
}
