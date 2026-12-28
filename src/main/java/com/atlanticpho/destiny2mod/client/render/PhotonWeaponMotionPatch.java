package com.atlanticpho.destiny2mod.client.render;

import java.util.regex.Pattern;

/** Paired transform of the actual Photon solid stages. No extra model pass or vertex upload. */
public final class PhotonWeaponMotionPatch {
    public static final String ENABLED = "d2OwnedMotionValid";
    public static final String MATRIX = "d2OwnedCurrentToPreviousClip";
    public static final String SAMPLER = "d2OwnedMotionTex";
    public static final String AVAILABLE = "d2OwnedMotionAvailable";
    public static final int OUTPUT = 7;
    public static final String SKIN_ENABLED = "d2OwnedSkinMotion";
    public static final String SKIN_COUNT = "d2OwnedSkinVertexCount";
    public static final String SKIN_BLOCK = "D2OwnedSkinPrevious";
    private static final Pattern MAIN = Pattern.compile("\\bvoid\\s+main\\s*\\(\\s*\\)\\s*\\{");
    private static final Pattern OUTPUT_DECL=Pattern.compile("layout\\(location=(\\d+)\\)out");
    private static final Pattern TRANSFORM=Pattern.compile("\\bvec3\\s+pos\\s*=\\s*transform\\s*\\(\\s*gl_ModelViewMatrix\\s*,\\s*gl_Vertex\\s*\\.\\s*xyz\\s*\\)\\s*;");
    private static final Pattern PROJECTION=Pattern.compile("\\bvec4\\s+clip_pos\\s*=\\s*project\\s*\\(\\s*gl_ProjectionMatrix\\s*,\\s*view_pos\\s*\\)\\s*;");
    private static final Pattern VERSION=Pattern.compile("(?m)^\\s*#version[^\\r\\n]*");
    private static final Pattern STORAGE_VERSION=Pattern.compile("(?m)^(\\s*#version\\s+)(\\d+)([^\\r\\n]*)");
    private PhotonWeaponMotionPatch() {}
    public record Pair(String vertex, String fragment, boolean patched) {}

    /** Call with both preprocessed stages together, before Iris's transform cache. */
    public static Pair patch(String vertex, String geometry, String control, String evaluation, String fragment) {
        return patch(vertex, geometry, control, evaluation, fragment, false);
    }

    public static Pair patch(String vertex, String geometry, String control, String evaluation, String fragment, boolean skinStorage) {
        return patch(vertex,geometry,control,evaluation,fragment,()->skinStorage);
    }
    public static Pair patch(String vertex,String geometry,String control,String evaluation,String fragment,java.util.function.BooleanSupplier storageAvailable){
        var unchanged = new Pair(vertex, fragment, false);
        if (vertex == null || fragment == null || geometry != null || control != null || evaluation != null
            || vertex.contains(ENABLED) || fragment.contains(ENABLED)) return unchanged;
        if (!PhotonShaderSource.mayContain(vertex, "gl_ProjectionMatrix")) return unchanged;
        String v = PhotonShaderSource.clean(vertex);
        String vc = PhotonShaderSource.compact(v);
        // Both the hand and entity solid paths share this exact projection/discard contract.
        // Reject TAAU, shadow, alternate outputs and altered vertex projection conventions.
        if (!vc.contains("vec3pos=transform(gl_ModelViewMatrix,gl_Vertex.xyz);")
            || !vc.contains("vec3view_pos=scene_to_view_space(pos);")
            || !vc.contains("vec4clip_pos=project(gl_ProjectionMatrix,view_pos);")
            || !vc.contains("clip_pos.xy+=taa_offset*clip_pos.w*0.66;")
            || !vc.contains("gl_Position=clip_pos;") || vc.contains("clip_pos.xy=clip_pos.xy*taau_render_scale")
            || !vc.contains("outvec2uv_local;")) return unchanged;
        String f = PhotonShaderSource.clean(fragment);
        String fc = PhotonShaderSource.compact(f);
        if (!fc.contains("invec2uv_local;")
            || !fc.contains("layout(location=0)outvec4gbuffer_data_0;")
            || !fc.contains("layout(location=1)outvec4gbuffer_data_1;")
            || !fc.contains("base_color.a<0.1") || !fc.contains("discard;")
            || !fc.contains("gbuffer_data_0.x=pack_unorm_2x8(base_color.rg);")
            || fc.contains("gl_FragDepth") || fc.contains("gl_FragData")) return unchanged;
        var outputs = OUTPUT_DECL.matcher(fc);
        int outputCount = 0;
        while (outputs.find()) { if (Integer.parseInt(outputs.group(1)) > 1) return unchanged; outputCount++; }
        if (outputCount != 2 || count(MAIN, v) != 1 || count(MAIN, f) != 1) return unchanged;
        var main=MAIN.matcher(v);
        main.find();
        int close=mainClose(v);
        if(close<main.end())return unchanged;
        var transform=TRANSFORM.matcher(v).region(main.end(),close);
        if(!transform.find())return unchanged;
        var projection=PROJECTION.matcher(v).region(transform.end(),close);
        if(!projection.find())return unchanged;
        boolean skinStorage=storageAvailable.getAsBoolean();
        String motion="\n"
            + (skinStorage ? "d2OwnedPreviousClip = d2OwnedSkinMotion && gl_VertexID >= 0 && gl_VertexID < d2OwnedSkinVertexCount ? d2OwnedSkinPrevious[gl_VertexID] : d2OwnedCurrentToPreviousClip * clip_pos;\n"
                : "d2OwnedPreviousClip = d2OwnedCurrentToPreviousClip * clip_pos;\n")
            + "d2OwnedVertexValid = d2OwnedMotionValid && length(view_pos - d2OwnedOriginalView) < 0.0001 * max(1.0, length(view_pos)) ? 1.0 : 0.0;\n";
        v=v.substring(0,transform.end())+"\nvec3 d2OwnedOriginalView = pos;\n"
                +v.substring(transform.end(),projection.end())+motion+"d2OwnedJitter=taa_offset;\n"+v.substring(projection.end());
        if (skinStorage) {
            var version = VERSION.matcher(v);
            if (!version.find()) return unchanged;
            v = v.substring(0, version.end()) + "\n#extension GL_ARB_shader_storage_buffer_object : require\n" + v.substring(version.end());
            v = beforeMain(v, "layout(std430) readonly buffer " + SKIN_BLOCK + " { vec4 d2OwnedSkinPrevious[]; };\n"
                + "uniform bool " + SKIN_ENABLED + ";\nuniform int " + SKIN_COUNT + ";\n");
        }
        v = beforeMain(v, "uniform bool " + ENABLED + ";\nuniform mat4 " + MATRIX
            + ";\nflat out vec2 d2OwnedJitter;\nout vec4 d2OwnedPreviousClip;\nout float d2OwnedVertexValid;\n");
        f = beforeMain(f, "layout(location = 7) out vec4 d2OwnedMotion;\nflat in vec2 d2OwnedJitter;\nin vec4 d2OwnedPreviousClip;\nin float d2OwnedVertexValid;\n");
        // All original alpha/discard and depth operations still determine these very same fragments.
        int end = mainClose(f);
        if (end < 0) return unchanged;
        f = f.substring(0, end) + "\n"
            + "d2OwnedMotion = vec4(0.0);\n"
            + "if (d2OwnedVertexValid > 0.999999 && d2OwnedPreviousClip.w > 0.000001"
            + " && !any(isnan(d2OwnedPreviousClip)) && !any(isinf(d2OwnedPreviousClip))) {\n"
            + " vec2 old_uv = (d2OwnedPreviousClip.xy / d2OwnedPreviousClip.w + d2OwnedJitter * 0.66) * 0.5 + 0.5;\n"
            + " d2OwnedMotion = vec4(old_uv, gl_FragCoord.z, 1.0);\n}\n" + f.substring(end);
        return new Pair(v, f, true);
    }

    private static int mainClose(String source) {
        var main=MAIN.matcher(source);
        if(!main.find())return -1;
        int depth=1;
        for(int i=main.end();i<source.length();i++) {
            char c=source.charAt(i);
            if(c=='{')depth++;
            else if(c=='}'&&--depth==0)return i;
        }
        return -1;
    }

    private static int count(Pattern p, String text) { var m=p.matcher(text); int n=0; while(m.find())n++; return n; }
    private static String beforeMain(String source, String declarations) {
        var main=MAIN.matcher(source); if(!main.find())throw new IllegalArgumentException("missing main");
        return source.substring(0,main.start())+declarations+source.substring(main.start());
    }

    /** After Iris has converted compatibility builtins to core, retain the actual storage ABI in both stages. */
    public static String finishStorageStage(String source) {
        if(source==null)return null;
        var version=STORAGE_VERSION.matcher(source);
        if(!version.find())throw new IllegalArgumentException("Owned storage stage has no GLSL version");
        String result=source;
        if(Integer.parseInt(version.group(2))<430){
            result=source.substring(0,version.start(2))+"430"+source.substring(version.end(2));
        }
        // This was our pre-transform parser capability declaration. GLSL430 core defines the feature itself.
        return result.replaceAll("(?m)^\\s*#extension\\s+GL_ARB_shader_storage_buffer_object\\s*:\\s*require[^\\r\\n]*","");
    }
}
