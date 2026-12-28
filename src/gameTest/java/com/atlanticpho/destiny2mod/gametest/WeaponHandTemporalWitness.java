package com.atlanticpho.destiny2mod.gametest;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.atlanticpho.destiny2mod.client.render.SourceSwordMeshRender;
import com.atlanticpho.destiny2mod.client.event.ClientEvent;
import com.atlanticpho.destiny2mod.client.render.GunHandRenderContext;
import com.atlanticpho.destiny2mod.client.render.GunSurfaceProfiles;
import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.mojang.blaze3d.systems.RenderSystem;
import java.lang.reflect.Method;
import java.util.ArrayDeque;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.Minecraft;
import org.joml.Matrix4fc;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL20;
import org.lwjgl.opengl.GL30;
import org.lwjgl.system.MemoryUtil;

/** Reads live Iris stages and the GL state at the actual VertexBuffer.draw call.
 * No replacement matrices, shaders, depth writes, draw calls, or fake frames. */
public final class WeaponHandTemporalWitness {
    private record Source(long frame, String stage, boolean translucent) {}
    private static final Map<RenderType, Source> SOURCES = new IdentityHashMap<>();
    private static final Map<Object, Source> DEFERRED = new IdentityHashMap<>();
    private static final ArrayDeque<RenderType> TYPES = new ArrayDeque<>();
    private static final Map<String, Integer> DRAW_COUNTS = new TreeMap<>();
    private static final Map<Integer, JsonObject> PROGRAMS = new LinkedHashMap<>();
    private static final JsonArray DEPTH = new JsonArray();
    private static final JsonArray ROWS = new JsonArray();
    private static final JsonArray TEMPORAL = new JsonArray();
    private static final JsonArray OFFHAND = new JsonArray();
    private static Method irisActive, irisSolid;
    private static Object hand;
    private static String phase = "outside", label, failure;
    private static int solidBody, lateBody, outsideBody, activeSolidBody, activeLateBody, writableSolidBody;
    private static int geometrySolid, geometryLate, geometryOutside, geometryActiveSolid, geometryWritableSolid, geometryAfterSnapshot;
    private static int deferredWrongFrame, deferredWrongStage, allDraws, sourceMeshCalls, lateEffectDraws;
    private static long preTranslucentFrame = Long.MIN_VALUE;
    private static int bodyAfterPreTranslucent, copyCalls, finalCalls;
    private static boolean depthRequested;
    private static int temporalPrograms, temporalEnabled, temporalDisabled, temporalStale, temporalMatrixMismatch, temporalNonemptyOffhandEnabled;
    private static int offhandEvents, offhandCanceledEvents, offhandVisibleEvents, temporalSuppressedOffhandEnabled, temporalUnconfirmedOffhandEnabled;
    private static long canceledOffhandFrame, visibleOffhandFrame;
    private static boolean firstHandTemporalObserved, firstHandTemporalEnabled;
    private static long firstSourceFrame;
    private static float maximumTemporalMatrixError;
    private static RenderType deferredType;
    private WeaponHandTemporalWitness() {}
    private static boolean active() { return Boolean.getBoolean("destiny2mod.weaponHandTemporalClientSmoke") && label != null; }
    private static void guard(Runnable run) { if (!active()) return; try { run.run(); } catch (Throwable t) { failure = t.toString(); } }
    private static Object field(Object owner, String name) throws ReflectiveOperationException {
        var f = owner.getClass().getDeclaredField(name); f.setAccessible(true); return f.get(owner);
    }
    private static Object call(Object owner, String name) throws ReflectiveOperationException { var m = owner.getClass().getMethod(name); m.setAccessible(true); return m.invoke(owner); }
    private static String actualStage() throws ReflectiveOperationException {
        if (hand == null) {
            var cls = Class.forName("net.irisshaders.iris.pathways.HandRenderer");
            hand = cls.getField("INSTANCE").get(null); irisActive = cls.getMethod("isActive"); irisSolid = cls.getMethod("isRenderingSolid");
        }
        return !(boolean) irisActive.invoke(hand) ? "outside" : (boolean) irisSolid.invoke(hand) ? "solid" : "translucent";
    }
    public static void handStart(String value) { if (active()) phase = value; }
    public static void handEnd() { if (active()) phase = "outside"; }
    public static void begin(String value) {
        label = value; SOURCES.clear(); DEFERRED.clear(); TYPES.clear(); DRAW_COUNTS.clear(); PROGRAMS.clear();
        while (!DEPTH.isEmpty()) DEPTH.remove(0);
        while (!TEMPORAL.isEmpty()) TEMPORAL.remove(0);
        while (!OFFHAND.isEmpty()) OFFHAND.remove(0);
        solidBody = lateBody = outsideBody = activeSolidBody = activeLateBody = writableSolidBody = 0;
        geometrySolid = geometryLate = geometryOutside = geometryActiveSolid = geometryWritableSolid = geometryAfterSnapshot = 0;
        deferredWrongFrame = deferredWrongStage = allDraws = sourceMeshCalls = lateEffectDraws = 0;
        bodyAfterPreTranslucent = copyCalls = finalCalls = 0; preTranslucentFrame = Long.MIN_VALUE;
        depthRequested = false; deferredType = null;
        temporalPrograms = temporalEnabled = temporalDisabled = temporalStale = temporalMatrixMismatch = temporalNonemptyOffhandEnabled = 0;
        offhandEvents = offhandCanceledEvents = offhandVisibleEvents = temporalSuppressedOffhandEnabled = temporalUnconfirmedOffhandEnabled = 0;
        canceledOffhandFrame = visibleOffhandFrame = Long.MIN_VALUE;
        firstHandTemporalObserved = firstHandTemporalEnabled = false; firstSourceFrame = Long.MIN_VALUE; maximumTemporalMatrixError = 0;
    }
    /** LOWEST/receiveCanceled event observer: records the real result, never cancels or marks suppression. */
    public static void offhandEvent(boolean canceled) { guard(() -> {
        var player = Minecraft.getInstance().player;
        if (player == null || player.getOffhandItem().isEmpty()) return;
        offhandEvents++;
        if (canceled) { offhandCanceledEvents++; canceledOffhandFrame = ClientEvent.frameSeq(); }
        else { offhandVisibleEvents++; visibleOffhandFrame = ClientEvent.frameSeq(); }
        if (OFFHAND.size() < 12) {
            var row = new JsonObject(); row.addProperty("frame", ClientEvent.frameSeq());
            row.addProperty("actual_render_hand_event_canceled", canceled); row.addProperty("callback", phase);
            row.addProperty("observer_priority", "LOWEST_receiveCanceled"); OFFHAND.add(row);
        }
    }); }
    public static void sourceMesh() { guard(() -> {
        if (!GunHandRenderContext.active()) return;
        if(firstSourceFrame == Long.MIN_VALUE)firstSourceFrame=ClientEvent.frameSeq();
        var type = Destiny2Mod.MESH_RENDER_TYPE;
        if (type != null) { var surface = GunSurfaceProfiles.current; SOURCES.put(type,
            new Source(ClientEvent.frameSeq(), phase, surface != null && surface.translucent())); sourceMeshCalls++; }
    }); }
    public static void renderTypeStart(RenderType type) { if (active()) TYPES.push(type); }
    public static void renderTypeEnd() { if (active() && !TYPES.isEmpty()) TYPES.pop(); }
    @SuppressWarnings("unchecked") public static void deferQueued() { guard(() -> {
        if(!GunHandRenderContext.active())return;
        try {
            var f = SourceSwordMeshRender.class.getDeclaredField("modelDraws"); f.setAccessible(true);
            for (var row : (List<?>) f.get(null)) DEFERRED.putIfAbsent(row,
                new Source(ClientEvent.frameSeq(), phase, false));
        } catch (ReflectiveOperationException ex) { throw new IllegalStateException(ex); }
    }); }
    @SuppressWarnings("unchecked") public static void flushStart(RenderType type) { guard(() -> {
        deferredType = GunHandRenderContext.active()?type:null;
        try {
            var f = SourceSwordMeshRender.class.getDeclaredField("modelDraws"); f.setAccessible(true);
            for (var row : (List<?>) f.get(null)) {
                var source = DEFERRED.remove(row);
                if (source == null) continue;
                deferredType=type;
                if (source.frame() != ClientEvent.frameSeq()) deferredWrongFrame++;
                if (!source.stage().equals(phase)) deferredWrongStage++;
            }
        } catch (ReflectiveOperationException ex) { throw new IllegalStateException(ex); }
    }); }
    public static void flushEnd() { if (active()) deferredType = null; }
    public static void actualDraw() { guard(() -> {
        if (!GunHandRenderContext.active() && deferredType == null) return;
        try {
            String live = actualStage(); var type = deferredType != null ? deferredType : TYPES.peek();
            // Local model draws are submitted by flushModel. Their final
            // enclosing RenderType is supplied later by BedrockModel and can
            // differ from the traversal's temporary MESH_RENDER_TYPE.
            var source = deferredType != null ? new Source(ClientEvent.frameSeq(),phase,false) : type == null ? null : SOURCES.get(type);
            String role = source == null ? "delegate_or_effect" : source.translucent() ? "source_translucent_mesh" : "source_opaque_mesh";
            int program = GL11.glGetInteger(GL20.GL_CURRENT_PROGRAM), fbo = GL11.glGetInteger(GL30.GL_DRAW_FRAMEBUFFER_BINDING);
            boolean write = GL11.glGetBoolean(GL11.GL_DEPTH_WRITEMASK);
            int attachment = GL30.glGetFramebufferAttachmentParameteri(GL30.GL_DRAW_FRAMEBUFFER, GL30.GL_DEPTH_ATTACHMENT, GL30.GL_FRAMEBUFFER_ATTACHMENT_OBJECT_NAME);
            String key = role + "|callback=" + phase + "|live=" + live + "|program=" + program + "|fbo=" + fbo
                + "|depth=" + attachment + "|depthWrite=" + write + "|type=" + type;
            DRAW_COUNTS.merge(key, 1, Integer::sum); allDraws++;
            if(source != null) {
                switch(phase) {case "solid" -> geometrySolid++; case "translucent" -> geometryLate++; default -> geometryOutside++;}
                if(live.equals("solid")){geometryActiveSolid++;if(write)geometryWritableSolid++;}
                if(preTranslucentFrame == ClientEvent.frameSeq())geometryAfterSnapshot++;
            }
            if (source != null && !source.translucent()) {
                switch (phase) { case "solid" -> solidBody++; case "translucent" -> lateBody++; default -> outsideBody++; }
                if (live.equals("solid")) { activeSolidBody++; if (write) writableSolidBody++; }
                if (live.equals("translucent")) activeLateBody++;
                if (preTranslucentFrame == ClientEvent.frameSeq()) bodyAfterPreTranslucent++;
            } else if (live.equals("translucent")) lateEffectDraws++;
            if (program > 0 && !PROGRAMS.containsKey(program)) {
                var row = new JsonObject(); row.addProperty("program", program);
                var shader = RenderSystem.getShader(); row.addProperty("minecraft_shader_name", shader == null ? "null" : shader.getName());
                row.addProperty("minecraft_shader_class", shader == null ? "null" : shader.getClass().getName());
                row.addProperty("actual_gl_linked", GL20.glGetProgrami(program, GL20.GL_LINK_STATUS) != 0);
                row.addProperty("actual_depth_test", GL11.glIsEnabled(GL11.GL_DEPTH_TEST));
                row.addProperty("actual_projection_m22", RenderSystem.getProjectionMatrix().m22());
                row.addProperty("actual_projection_m23", RenderSystem.getProjectionMatrix().m23());
                var matrices=new JsonObject();
                for(String uniform:List.of("ProjMat","iris_ProjectionMatrix","gbufferProjection")) {
                    int location=GL20.glGetUniformLocation(program,uniform);
                    if(location>=0){float[] values=new float[16];GL20.glGetUniformfv(program,location,values);matrices.add(uniform,new Gson().toJsonTree(values));}
                }
                row.add("actual_gpu_projection_uniforms_at_draw",matrices);
                PROGRAMS.put(program, row);
            }
        } catch (ReflectiveOperationException ex) { throw new IllegalStateException(ex); }
    }); }
    public static void requestDepth() { if (active()) depthRequested = true; }
    public static void actualCompositeProgramUse(Object programObject) { guard(() -> {
        try {
            int program=GL11.glGetInteger(GL20.GL_CURRENT_PROGRAM);
            int boolLocation=GL20.glGetUniformLocation(program,"d2WeaponHandTemporal");
            int matrixLocation=GL20.glGetUniformLocation(program,"d2WeaponHandCurrentToPreviousClip");
            if(boolLocation<0||matrixLocation<0)return;
            int expectedProgram=(int)call(programObject,"getProgramId");
            if(program!=expectedProgram)throw new AssertionError("Program.use RETURN must observe the program actually in use");
            temporalPrograms++;boolean enabled=GL20.glGetUniformi(program,boolLocation)!=0;
            float[] actual=new float[16];GL20.glGetUniformfv(program,matrixLocation,actual);
            var bridge=Class.forName("com.atlanticpho.destiny2mod.client.render.IrisWeaponTemporalBridge");
            long capture=(long)bridge.getMethod("capturedFrame").invoke(null);
            var expected=(Matrix4fc)bridge.getMethod("currentToPreviousClip").invoke(null);
            float[] matrix=expected.get(new float[16]);float error=0;
            for(int i=0;i<16;i++){if(!Float.isFinite(actual[i]))throw new AssertionError("actual temporal GPU matrix must be finite");error=Math.max(error,Math.abs(actual[i]-matrix[i]));}
            maximumTemporalMatrixError=Math.max(maximumTemporalMatrixError,error);
            boolean offhand=!Minecraft.getInstance().player.getOffhandItem().isEmpty();
            boolean bridgeSuppressed=(boolean)bridge.getMethod("offhandSuppressedThisFrame").invoke(null);
            long suppressionFrame=(long)bridge.getMethod("offhandSuppressedFrame").invoke(null);
            boolean cancellationObserved=canceledOffhandFrame==ClientEvent.frameSeq()&&visibleOffhandFrame!=ClientEvent.frameSeq();
            boolean suppressed=offhand&&bridgeSuppressed&&suppressionFrame==ClientEvent.frameSeq()&&cancellationObserved;
            if(enabled){temporalEnabled++;if(capture!=ClientEvent.frameSeq())temporalStale++;if(error>1e-6f)temporalMatrixMismatch++;if(offhand){temporalNonemptyOffhandEnabled++;if(suppressed)temporalSuppressedOffhandEnabled++;else temporalUnconfirmedOffhandEnabled++;}}else temporalDisabled++;
            boolean first=firstSourceFrame!=Long.MIN_VALUE&&ClientEvent.frameSeq()==firstSourceFrame;
            if(first){firstHandTemporalObserved=true;firstHandTemporalEnabled|=enabled;}
            if(TEMPORAL.size()<12||first||offhand&&enabled&&!suppressed){
                var row=new JsonObject();row.addProperty("actual_gl_program",program);row.addProperty("actual_program_object_id",expectedProgram);
                row.addProperty("frame",ClientEvent.frameSeq());row.addProperty("captured_frame",capture);row.addProperty("actual_gpu_enabled",enabled);
                row.addProperty("nonempty_offhand",offhand);row.addProperty("first_source_body_draw_frame_in_case",first);
                row.addProperty("actual_offhand_cancellation_observed_this_frame",cancellationObserved);
                row.addProperty("readonly_bridge_offhand_suppressed_this_frame",bridgeSuppressed);
                row.addProperty("readonly_bridge_offhand_suppressed_frame",suppressionFrame);
                row.addProperty("confirmed_suppressed_offhand",suppressed);
                row.addProperty("matrix_maximum_component_error_from_readonly_capture",error);row.add("actual_gpu_current_to_previous_clip",new Gson().toJsonTree(actual));TEMPORAL.add(row);
            }
        }catch(ReflectiveOperationException ex){throw new IllegalStateException(ex);}
    }); }
    public static void depthCopied(Object targets) { guard(() -> {
        copyCalls++; preTranslucentFrame = ClientEvent.frameSeq();
        if (!depthRequested) return;
        try { readDepth(targets, "copyPreTranslucentDepth_RETURN"); } catch (Exception ex) { throw new IllegalStateException(ex); }
    }); }
    public static void beforeComposite(Object pipeline) { guard(() -> {
        finalCalls++;
        if (!depthRequested) return;
        try { readDepth(field(pipeline, "renderTargets"), "finalizeLevelRendering_HEAD_before_composite_TAA"); depthRequested = false; }
        catch (Exception ex) { throw new IllegalStateException(ex); }
    }); }
    private static float[] textureDepth(int id, int width, int height) {
        int binding = GL11.glGetInteger(GL11.GL_TEXTURE_BINDING_2D);
        var data = MemoryUtil.memAllocFloat(width * height);
        try { GL11.glBindTexture(GL11.GL_TEXTURE_2D, id); GL11.glGetTexImage(GL11.GL_TEXTURE_2D, 0, GL11.GL_DEPTH_COMPONENT, GL11.GL_FLOAT, data);
            float[] result = new float[width * height]; data.get(result); return result;
        } finally { GL11.glBindTexture(GL11.GL_TEXTURE_2D, binding); MemoryUtil.memFree(data); }
    }
    private static void readDepth(Object targets, String checkpoint) throws Exception {
        int width = (int) call(targets, "getCurrentWidth"), height = (int) call(targets, "getCurrentHeight");
        int current = (int) call(targets, "getDepthTexture");
        int noTranslucent = (int) call(call(targets, "getDepthTextureNoTranslucents"), "getTextureId");
        int noHand = (int) call(call(targets, "getDepthTextureNoHand"), "getTextureId");
        float[] a = textureDepth(current, width, height), b = textureDepth(noTranslucent, width, height), c = textureDepth(noHand, width, height);
        int currentHand = 0, opaqueHand = 0, differences = 0; float maximum = 0;
        for (int i = 0; i < a.length; i++) {
            if (a[i] < .60f && Math.abs(a[i] - c[i]) > 1e-5f) currentHand++;
            if (b[i] < .60f && Math.abs(b[i] - c[i]) > 1e-5f) opaqueHand++;
            float error = Math.abs(a[i] - b[i]); if (error > 1e-6f) differences++; maximum = Math.max(maximum, error);
        }
        var row = new JsonObject(); row.addProperty("checkpoint", checkpoint); row.addProperty("frame", ClientEvent.frameSeq());
        row.addProperty("depthtex0", current); row.addProperty("depthtex1", noTranslucent); row.addProperty("depthtex2", noHand);
        row.addProperty("width", width); row.addProperty("height", height); row.addProperty("current_depth_near_pixels_changed_from_pre_hand", currentHand);
        row.addProperty("opaque_depth_near_pixels_changed_from_pre_hand", opaqueHand); row.addProperty("current_vs_opaque_depth_different_pixels", differences);
        row.addProperty("current_vs_opaque_depth_maximum_difference", maximum); row.addProperty("readback_only", true); DEPTH.add(row);
    }
    public static JsonObject end() {
        var row = new JsonObject(); row.addProperty("case", label); row.addProperty("source_mesh_compile_calls", sourceMeshCalls);
        row.addProperty("actual_vertex_buffer_draw_calls", allDraws); row.addProperty("opaque_body_draws_solid_callback", solidBody);
        row.addProperty("opaque_body_draws_late_callback", lateBody); row.addProperty("opaque_body_draws_outside_hand_callback", outsideBody);
        row.addProperty("opaque_body_draws_actual_iris_solid_active", activeSolidBody); row.addProperty("opaque_body_draws_actual_iris_late_active", activeLateBody);
        row.addProperty("opaque_body_draws_solid_depth_write_enabled", writableSolidBody); row.addProperty("opaque_body_draws_after_pre_translucent_depth_snapshot", bodyAfterPreTranslucent);
        row.addProperty("all_source_body_geometry_draws_solid_callback",geometrySolid);row.addProperty("all_source_body_geometry_draws_late_callback",geometryLate);
        row.addProperty("all_source_body_geometry_draws_outside_callback",geometryOutside);row.addProperty("all_source_body_geometry_draws_actual_solid_active",geometryActiveSolid);
        row.addProperty("all_source_body_geometry_draws_solid_depth_write_enabled",geometryWritableSolid);row.addProperty("all_source_body_geometry_draws_after_pre_translucent_depth_snapshot",geometryAfterSnapshot);
        row.addProperty("actual_late_delegate_or_effect_draws", lateEffectDraws); row.addProperty("deferred_vbo_cross_frame_entries", deferredWrongFrame);
        row.addProperty("deferred_vbo_cross_hand_stage_entries", deferredWrongStage); row.addProperty("actual_pre_translucent_depth_copies", copyCalls);
        row.addProperty("actual_pre_composite_callbacks", finalCalls); row.add("actual_draw_state_counts", new Gson().toJsonTree(DRAW_COUNTS));
        row.add("actual_gl_programs", new Gson().toJsonTree(PROGRAMS.values())); row.add("actual_depth_readbacks", new Gson().toJsonTree(DEPTH));
        row.addProperty("solid_body_contract_passed",geometrySolid > 0 && geometryActiveSolid > 0 && geometryWritableSolid > 0 && geometryLate == 0 && geometryOutside == 0 && geometryAfterSnapshot == 0 && deferredWrongFrame == 0 && deferredWrongStage == 0);
        var temporal=new JsonObject();temporal.addProperty("actual_program_use_observations_with_active_uniforms",temporalPrograms);
        temporal.addProperty("actual_gpu_enabled_observations",temporalEnabled);temporal.addProperty("actual_gpu_disabled_observations",temporalDisabled);
        temporal.addProperty("enabled_stale_capture_frame_observations",temporalStale);temporal.addProperty("enabled_gpu_matrix_mismatch_observations",temporalMatrixMismatch);
        temporal.addProperty("nonempty_offhand_enabled_observations",temporalNonemptyOffhandEnabled);temporal.addProperty("maximum_gpu_matrix_component_error",maximumTemporalMatrixError);
        temporal.addProperty("confirmed_suppressed_offhand_enabled_observations",temporalSuppressedOffhandEnabled);
        temporal.addProperty("unconfirmed_nonempty_offhand_enabled_observations",temporalUnconfirmedOffhandEnabled);
        temporal.addProperty("actual_nonempty_offhand_render_hand_events",offhandEvents);
        temporal.addProperty("actual_nonempty_offhand_render_hand_events_canceled",offhandCanceledEvents);
        temporal.addProperty("actual_nonempty_offhand_render_hand_events_not_canceled",offhandVisibleEvents);
        temporal.add("actual_offhand_event_samples",new Gson().toJsonTree(OFFHAND));
        temporal.addProperty("first_source_frame_uniform_observed",firstHandTemporalObserved);temporal.addProperty("first_source_frame_gpu_enabled",firstHandTemporalEnabled);
        temporal.addProperty("test_called_enabled_supplier",false);temporal.addProperty("expected_matrix_readonly_getter_used",true);temporal.add("actual_gpu_samples",new Gson().toJsonTree(TEMPORAL));
        boolean glass=label.endsWith("-glass-offhand");temporal.addProperty("contract_passed",temporalPrograms>0 && temporalEnabled>0 && (!glass || offhandCanceledEvents>0 && temporalSuppressedOffhandEnabled>0) && temporalStale==0 && temporalMatrixMismatch==0 && temporalUnconfirmedOffhandEnabled==0 && firstHandTemporalObserved && !firstHandTemporalEnabled);
        row.add("actual_temporal_composite_gpu",temporal);
        ROWS.add(row); label = null; return row;
    }
    public static JsonArray rows() { return ROWS; }
    public static String failure() { return failure; }
}
