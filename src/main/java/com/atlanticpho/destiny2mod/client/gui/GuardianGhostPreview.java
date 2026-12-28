package com.atlanticpho.destiny2mod.client.gui;

import com.atlanticpho.destiny2mod.client.PreparedJson;
import com.atlanticpho.destiny2mod.client.ghost.GhostNativeAssets;
import com.atlanticpho.destiny2mod.client.ghost.GhostRenderer;
import com.atlanticpho.destiny2mod.ghost.GhostEntities;
import com.atlanticpho.destiny2mod.ghost.GhostEntity;
import com.google.gson.Gson;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import java.io.IOException;

/** Character cinematic actor A352C9EE. The scene owns its Work clock and source
 * camera; this display neither places nor fits a separate GUI model. */
final class GuardianGhostPreview implements AutoCloseable {
    private static final ResourceLocation DEFINITION = ResourceLocation.fromNamespaceAndPath(
            "destiny2mod", "native_skills/character_scene/ghost.json");
    // GhostRenderer submits source (x,y,z) as MC (y,z,x). Undo only that
    // coordinate convention before the actual source camera view.
    private static final Matrix4f SOURCE_FROM_GHOST_RENDERER = new Matrix4f().zero()
            .m20(1).m01(1).m12(1).m33(1);
    private static Prepared current;
    private static final class File {
        double duration;
        double segment_duration;
        boolean segment_repeat;
        float[][][] frames;
        float[] eyelid;
    }
    record Prepared(double duration, double segmentDuration, boolean segmentRepeat,
                    float[][][] frames, float[] eyelid) {
        /** The cinematic restarts its segment, then Work18 holds the final
         * animation key until that restart. Its last key is one tick earlier
         * than the segment end; using clip duration as the period skips it. */
        double sampleSeconds(double sceneElapsedSeconds) {
            double elapsed = Math.max(0, sceneElapsedSeconds);
            if (segmentRepeat) elapsed %= segmentDuration;
            return Math.min(elapsed, duration);
        }
    }

    private static final PreparedJson<Prepared> POSES=new PreparedJson<>(GuardianGhostPreview::decode);

    static Prepared prepare(ResourceManager resources) throws IOException {
        return POSES.read(resources.getResourceOrThrow(DEFINITION),DEFINITION.toString());
    }

    private static Prepared decode(java.io.Reader reader) throws IOException {
        File data=new Gson().fromJson(reader,File.class);
        if (data == null || !(data.duration > 0) || !Double.isFinite(data.duration)
                || !Double.isFinite(data.segment_duration) || data.segment_duration < data.duration
                || data.frames == null || data.frames.length < 2
                || data.eyelid == null || data.eyelid.length < 2) {
            throw new IOException("Invalid character Ghost animation extent");
        }
        int bones = data.frames[0].length;
        if (bones == 0) throw new IOException("Character Ghost has no pose records");
        for (var frame : data.frames) {
            if (frame.length != bones) throw new IOException("Character Ghost skeleton extent changed");
            for (var bone : frame) {
                if (bone.length != 8) throw new IOException("Invalid character Ghost pose record");
                for (float value : bone) if (!Float.isFinite(value)) {
                    throw new IOException("Non-finite character Ghost pose");
                }
                float norm = bone[0] * bone[0] + bone[1] * bone[1]
                        + bone[2] * bone[2] + bone[3] * bone[3];
                if (Math.abs(norm - 1) > .001f || bone[7] <= 0) {
                    throw new IOException("Invalid character Ghost source transform");
                }
            }
        }
        for (float value : data.eyelid) if (!Float.isFinite(value) || value < 0 || value > 1) {
            throw new IOException("Invalid character Ghost eyelid channel");
        }
        return new Prepared(data.duration, data.segment_duration, data.segment_repeat, data.frames, data.eyelid);
    }
    static void apply(Prepared prepared) { current = prepared; }

    private Prepared resources;
    private GhostEntity display;
    private double sampledAt=Double.NaN;
    private int eyelid;
    private GhostNativeAssets.Pose sample;
    private final Quaternionf rotation = new Quaternionf(), nextRotation = new Quaternionf();
    private final PoseStack pose = new PoseStack();

    /** Owning character FBO/projection must be bound. The scene clock begins
     * with its admitted cinematic; this actor consumes the source segment's
     * repeat policy and Work18's last-key hold. */
    void drawIntoScene(Matrix4f sourceView, double sceneElapsedSeconds) {
        var mc = Minecraft.getInstance();
        var model = GhostNativeAssets.current();
        if (mc.level == null || model == null) return;
        if (display == null || display.level() != mc.level) {
            display = new GhostEntity(GhostEntities.GHOST.get(), mc.level);
        }
        if (!(mc.getEntityRenderDispatcher().getRenderer(display) instanceof GhostRenderer renderer)) return;
        poseAt(sceneElapsedSeconds);
        pose.pushPose();
        try {
            pose.mulPose(sourceView);
            pose.mulPose(SOURCE_FROM_GHOST_RENDERER);
            renderer.renderPose(model, sample, eyelid, pose, mc.renderBuffers().bufferSource(), LightTexture.FULL_BRIGHT);
        } finally {
            pose.popPose();
        }
    }

    // Owned by this menu display. Both page cameras sample the same pose.
    GhostNativeAssets.Pose poseAt(double sceneElapsedSeconds) {
        if (resources != current) {
            resources = current;
            sampledAt = Double.NaN;
            int bones = resources.frames[0].length;
            Matrix4f[] transforms = new Matrix4f[bones];
            Matrix3f[] normals = new Matrix3f[bones];
            for (int i = 0; i < bones; i++) {
                transforms[i] = new Matrix4f();
                normals[i] = new Matrix3f();
            }
            sample = new GhostNativeAssets.Pose(transforms, normals);
        }
        if (sampledAt != sceneElapsedSeconds) {
            samplePose(sceneElapsedSeconds);
            sampledAt = sceneElapsedSeconds;
        }
        return sample;
    }

    // One evaluated actor pose, including its eyelid, for both page cameras.
    private void samplePose(double sceneElapsedSeconds) {
        double fraction = resources.sampleSeconds(sceneElapsedSeconds) / resources.duration;
        double frame = fraction * (resources.frames.length - 1);
        int lo = (int) frame, hi = Math.min(lo + 1, resources.frames.length - 1);
        float alpha = (float) (frame - lo);
        for (int bone = 0; bone < sample.transforms().length; bone++) {
            float[] a = resources.frames[lo][bone], b = resources.frames[hi][bone];
            rotation.set(a[0], a[1], a[2], a[3]);
            nextRotation.set(b[0], b[1], b[2], b[3]);
            rotation.slerp(nextRotation, alpha).normalize();
            sample.transforms()[bone].translation(
                    a[4] + (b[4] - a[4]) * alpha,
                    a[5] + (b[5] - a[5]) * alpha,
                    a[6] + (b[6] - a[6]) * alpha).rotate(rotation)
                    .scale(a[7] + (b[7] - a[7]) * alpha);
            sample.normals()[bone].rotation(rotation);
        }
        double eyeFrame = fraction * (resources.eyelid.length - 1);
        int eyeLo = (int) eyeFrame, eyeHi = Math.min(eyeLo + 1, resources.eyelid.length - 1);
        eyelid = Math.round((float) (resources.eyelid[eyeLo]
                + (resources.eyelid[eyeHi] - resources.eyelid[eyeLo]) * (eyeFrame - eyeLo)) * 65535);
    }

    /** Only this page's mutable display ends; shared mesh/materials survive. */
    @Override public void close() {
        display = null;
        sample = null;
        resources = null;
    }
}
