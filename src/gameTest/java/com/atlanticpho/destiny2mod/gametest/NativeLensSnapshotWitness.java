package com.atlanticpho.destiny2mod.gametest;

import com.atlanticpho.destiny2mod.client.event.ClientEvent;
import com.atlanticpho.destiny2mod.client.render.GunHandRenderContext;
import com.atlanticpho.destiny2mod.client.render.NativeLensRenderer;
import com.google.gson.JsonObject;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.Minecraft;
import org.joml.Matrix4f;

/** Observation-only capture/flush witness: the fixture supplies real game input, never replacement poses. */
public final class NativeLensSnapshotWitness {
    private record Snapshot(Matrix4f pose, Matrix4f projection, Matrix4f light,
                            Matrix4f camera, boolean world, boolean firstPerson, double seconds, long frame) {}
    private static final Map<Object, Snapshot> CAPTURED = new IdentityHashMap<>();
    private static final Map<Long, Integer> VIEWS = new HashMap<>();
    private static final Map<String, Integer> MATERIALS = new java.util.TreeMap<>();
    private static Snapshot pending;
    private static int start, captures, flushed, firstPerson, world, firstPersonFlushedInWorld, mixedFrames;
    private static float maximumMatrixError;
    private static String failure;
    private NativeLensSnapshotWitness() {}
    private static boolean active() { return Boolean.getBoolean("destiny2mod.nativeLensSnapshotClientSmoke"); }
    private static Object field(String name) throws Exception { var f = NativeLensRenderer.class.getDeclaredField(name); f.setAccessible(true); return f.get(null); }
    @SuppressWarnings("unchecked") private static List<Object> queue() throws Exception { return (List<Object>) field("QUEUE"); }
    private static Object get(Object draw, String name) throws Exception { var m = draw.getClass().getDeclaredMethod(name); m.setAccessible(true); return m.invoke(draw); }
    private static void check(boolean value, String why) { if (!value) throw new AssertionError("Native lens snapshot: " + why); }
    private static float matrixError(Matrix4f expected, Matrix4f actual) {
        float maximum = 0; var a = expected.get(new float[16]); var b = actual.get(new float[16]);
        for (int i = 0; i < 16; i++) maximum = Math.max(maximum, Math.abs(a[i] - b[i])); return maximum;
    }
    private static void matrix(Matrix4f expected, Object actual, String label) {
        float error = matrixError(expected, (Matrix4f) actual); maximumMatrixError = Math.max(maximumMatrixError, error);
        check(Float.isFinite(error) && error <= 1e-6f, label + " differs from the actual capture by " + error);
    }
    public static void captureHead(PoseStack.Pose pose) {
        if (!active()) return;
        try {
            var mc = Minecraft.getInstance(); start = queue().size();
            boolean fp = field("renderingItem") == null && GunHandRenderContext.active() && mc.options.getCameraType().isFirstPerson();
            var light = new Matrix4f(RenderSystem.getModelViewMatrix());
            double seconds = mc.level == null ? net.minecraft.Util.getMillis() / 1000.0
                : (mc.level.getGameTime() + mc.getTimer().getGameTimeDeltaPartialTick(true)) / 20.0;
            pending = new Snapshot(new Matrix4f(light).mul(pose.pose()), new Matrix4f(RenderSystem.getProjectionMatrix()), light,
                new Matrix4f().rotation(mc.gameRenderer.getMainCamera().rotation()), !fp && (boolean) field("worldPass"), fp, seconds, ClientEvent.frameSeq());
        } catch (Throwable error) { failure = error.toString(); }
    }
    public static void captureReturn() {
        if (!active() || pending == null) return;
        try {
            var queue = queue();
            for (int i = start; i < queue.size(); i++) {
                var draw = queue.get(i); var layer = (NativeLensRenderer.Layer) get(draw, "layer");
                matrix(pending.pose(), get(draw, "pose"), "pose"); matrix(pending.projection(), get(draw, "projection"), "projection");
                matrix(pending.light(), get(draw, "lightTransform"), "light transform"); matrix(pending.camera(), get(draw, "cameraToWorld"), "camera rotation");
                check((boolean) get(draw, "world") == pending.world(), "world ownership is captured from the actual view");
                check((long) get(draw, "frame") == pending.frame(), "frame identity is captured");
                check(Math.abs((double) get(draw, "seconds") - pending.seconds()) < .002, "time is captured in the same game render sample");
                CAPTURED.put(draw, pending); captures++; if (pending.firstPerson()) firstPerson++; else if (pending.world()) world++;
                MATERIALS.merge(layer.material, 1, Integer::sum);
                int before = VIEWS.getOrDefault(pending.frame(), 0), after = before | (pending.firstPerson() ? 1 : pending.world() ? 2 : 0);
                if (before != 3 && after == 3) mixedFrames++; VIEWS.put(pending.frame(), after);
            }
        } catch (Throwable error) { failure = error.toString(); }
        finally { pending = null; }
    }
    public static void flushHead() {
        if (!active()) return;
        try {
            boolean globalWorld = (boolean) field("worldPass");
            for (var draw : queue()) {
                var sample = CAPTURED.remove(draw); if (sample == null) continue;
                matrix(sample.pose(), get(draw, "pose"), "deferred pose"); matrix(sample.projection(), get(draw, "projection"), "deferred projection");
                matrix(sample.light(), get(draw, "lightTransform"), "deferred light transform"); matrix(sample.camera(), get(draw, "cameraToWorld"), "deferred camera rotation");
                check((boolean) get(draw, "world") == sample.world() && (long) get(draw, "frame") == sample.frame(), "deferred view/frame retains the capture owner");
                check(Math.abs((double) get(draw, "seconds") - sample.seconds()) < .002, "deferred native input time retains the capture sample");
                if (sample.firstPerson() && globalWorld) { check(!(boolean) get(draw, "world"), "a hand flush during world rendering remains a hand pass"); firstPersonFlushedInWorld++; }
                flushed++;
            }
        } catch (Throwable error) { failure = error.toString(); }
    }
    public static String failure() { return failure; }
    public static boolean hasBothViews() { return firstPerson > 0 && world > 0 && mixedFrames > 0 && flushed > 0; }
    public static JsonObject receipt() {
        var result = new JsonObject(); result.addProperty("captured_draws", captures); result.addProperty("verified_deferred_draws", flushed);
        result.addProperty("first_person_draws", firstPerson); result.addProperty("world_draws", world); result.addProperty("same_frame_hand_and_world_frames", mixedFrames);
        result.addProperty("hand_draws_flushed_while_global_world_true", firstPersonFlushedInWorld); result.addProperty("maximum_matrix_component_error", maximumMatrixError);
        result.add("actual_source_materials", new com.google.gson.Gson().toJsonTree(MATERIALS));
        result.addProperty("source_animation_or_pose_replaced", false); result.addProperty("full_user_reported_transparency_defect_closed", false); return result;
    }
}
