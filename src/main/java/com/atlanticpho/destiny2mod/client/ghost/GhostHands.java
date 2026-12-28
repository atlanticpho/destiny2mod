package com.atlanticpho.destiny2mod.client.ghost;

import com.atlanticpho.destiny2mod.ghost.GhostEntity;
import com.google.gson.Gson;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.*;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.event.RenderHandEvent;
import org.joml.*;
import java.lang.Math;
import java.util.*;

/** Original 85-bone Guardian/Ghost clips. Only scheduling and skin retargeting are MC adapters. */
public final class GhostHands extends SimplePreparableReloadListener<GhostHands.Library> {
    private static final class FileData { Map<String, JointData> clips; Map<String, List<Choice>> actions; }
    private static final class JointData { String tag; float duration; float[][][] frames, arms; float[] eyelid; }
    private record Choice(String clip, float cumulative) {}
    private record Joint(GhostNativeAssets.Clip ghost, GhostNativeAssets.Clip arms, GhostNativeAssets.EyeClip eye) {}
    public record Library(Map<String, Joint> clips, Map<String, List<Choice>> actions) {}
    private record Sample(GhostNativeAssets.Pose ghost, GhostNativeAssets.Pose arms, float eye) {}
    private enum Stage { NONE, PENDING, READY, IDLE, CAST, REMOTE, AWAY }
    private static Library library;
    private static Stage stage = Stage.NONE;
    private static GhostEntity owner;
    private static double since;
    private static int idleCycle;
    private static String clip;
    private static boolean heldOnRecall;
    private static long releasedPhase = Long.MIN_VALUE;
    private static double releasedAt;
    private static Sample previous;
    private static double now(float partial) {
        var mc = Minecraft.getInstance(); return mc.level == null ? 0 : (mc.level.getGameTime() + (double) partial) / 20;
    }
    public static void reset() { stage = Stage.NONE; owner = null; clip = null; previous = null; idleCycle = 0; heldOnRecall = false; releasedPhase = Long.MIN_VALUE; }
    private static boolean cameraOwned() {
        var mc = Minecraft.getInstance();
        return mc.player != null && mc.player.isAlive() && !mc.player.isSpectator() && !mc.player.isPassenger()
            && mc.getCameraEntity() == mc.player && mc.options.getCameraType().isFirstPerson();
    }
    public static String currentClip() { return clip; }
    public static boolean blocksWeapon() {
        if (owner == null || library == null) return false;
        // Also guard the tick in which entity data arrives before our update callback.
        if (owner.phase() == GhostEntity.RECALLING && (stage == Stage.READY || stage == Stage.IDLE)) return true;
        return stage == Stage.AWAY && now(0) - since < library.clips().get(clip).ghost().duration;
    }
    public static boolean ownsProjection(GhostEntity ghost) {
        return owner == ghost && cameraOwned() && (stage == Stage.PENDING || stage == Stage.READY
            || stage == Stage.IDLE || stage == Stage.CAST || ghost.phase() == GhostEntity.RECALLING && heldOnRecall);
    }
    /** The world scan starts when the joint rig releases it, not while it is still in the hand.
     * Remote observers keep the synchronized entity clock. This offset is only a local presentation adapter. */
    public static double worldPhaseAge(GhostEntity ghost, float partial, double synchronizedAge) {
        if (owner != ghost || !cameraOwned() || releasedPhase != ghost.phaseStarted()) return synchronizedAge;
        return Math.max(0, now(partial) - releasedAt);
    }
    private static boolean animated() { return clip != null && stage != Stage.NONE && stage != Stage.PENDING && stage != Stage.REMOTE; }
    private static String choose(String action) {
        var choices = library.actions().get(action);
        float random = action.equals("idle") ? new java.util.Random(owner.getUUID().getLeastSignificantBits() ^ (long) idleCycle * 0x9e3779b97f4a7c15L).nextFloat() : 0;
        for (var c : choices) if (random <= c.cumulative()) return c.clip();
        return choices.getLast().clip();
    }
    private static void start(Stage next, String action, double time) {
        previous = animated() ? sample(time) : null;
        stage = next; clip = choose(action); since = time;
    }
    public static void tick() {
        var mc = Minecraft.getInstance(); var ghost = GhostClient.ownGhost();
        if (library == null || mc.player == null || !mc.player.isAlive() || mc.player.isSpectator() || ghost == null) { reset(); return; }
        double time = now(0);
        if (owner != ghost) { reset(); owner = ghost; stage = Stage.PENDING; since = time; }
        if (ghost.phase() == GhostEntity.RECALLING) {
            if (stage == Stage.READY || stage == Stage.IDLE || stage == Stage.CAST) {
                heldOnRecall = true; start(Stage.AWAY, "put_away", time);
            } else if (stage == Stage.PENDING) { heldOnRecall = true; stage = Stage.REMOTE; }
            if (stage == Stage.AWAY && time - since >= library.clips().get(clip).ghost().duration) { stage = Stage.REMOTE; clip = null; previous = null; }
            return;
        }
        boolean remote = ghost.phase() == GhostEntity.SCANNING || ghost.phase() == GhostEntity.PAUSED;
        // cast_exit begins at the held idle pose. ghost_cast includes its own entry
        // from off-screen and must not be replayed on top of an already raised hand.
        if (remote && (stage == Stage.READY || stage == Stage.IDLE)) start(Stage.CAST, "cast_exit", time);
        if (stage == Stage.CAST && time - since >= library.clips().get(clip).ghost().duration) {
            releasedAt = since + library.clips().get(clip).ghost().duration;
            releasedPhase = ghost.phaseStarted();
            stage = Stage.REMOTE; clip = null; previous = null;
        }
        if (stage == Stage.PENDING && remote) stage = Stage.REMOTE;
        if (!remote && stage == Stage.REMOTE) stage = Stage.PENDING;
        // Native gun put-away must finish before the joint hand/Ghost ready clip.
        if (stage == Stage.PENDING && GhostFirstPerson.hidesHands(0)) start(Stage.READY, "ready", time);
        if ((stage == Stage.READY || stage == Stage.IDLE) && time - since >= library.clips().get(clip).ghost().duration) {
            idleCycle++; start(Stage.IDLE, "idle", time);
        }
    }
    private static Sample sample(double time) {
        var c = library.clips().get(clip); float t = (float) Math.max(0, time - since);
        var value = new Sample(c.ghost().sample(t, false), c.arms().sample(t, false), c.eye().sample(t, false));
        if (previous == null || t >= .1f) return value;
        float blend = t / .1f;
        return new Sample(blend(previous.ghost(), value.ghost(), blend), blend(previous.arms(), value.arms(), blend),
            previous.eye() + (value.eye() - previous.eye()) * blend);
    }
    private static GhostNativeAssets.Pose blend(GhostNativeAssets.Pose from, GhostNativeAssets.Pose to, float t) {
        // Clip.sample owns fresh matrices. The outgoing pose remains immutable.
        var q=new Quaternionf();var other=new Quaternionf();
        var p=new Vector3f();var s=new Vector3f();var temp=new Vector3f();
        for(int i=0;i<to.transforms().length;i++){
            var a=from.transforms()[i];var b=to.transforms()[i];
            a.getUnnormalizedRotation(q).slerp(b.getUnnormalizedRotation(other),t).normalize();
            a.getTranslation(p).lerp(b.getTranslation(temp),t);
            a.getScale(s).lerp(b.getScale(temp),t);
            b.translationRotateScale(p,q,s);
            to.normals()[i].rotation(q);
        }
        return to;
    }
    public static void render(RenderHandEvent event) {
        if (!cameraOwned() || !animated() || event.getHand() != InteractionHand.MAIN_HAND) return;
        if (com.atlanticpho.destiny2mod.client.render.IrisGunHandCompat.skipCurrentPass(ItemStack.EMPTY)) return;
        try (var context = com.atlanticpho.destiny2mod.client.render.GunHandRenderContext.begin()) {
            var mc = Minecraft.getInstance(); var sample = sample(now(event.getPartialTick()));
            var stack = event.getPoseStack(); var buffers = com.atlanticpho.destiny2mod.client.render.GunHandRenderContext.buffers();
            if (!mc.player.isInvisible()) for (int i = 0; i < 2; i++) {
                stack.pushPose();
                try {
                    stack.mulPose(sample.arms().transforms()[i]);
                    com.atlanticpho.destiny2mod.util.RenderHelper.renderFirstPersonArm(mc.player, i == 0 ? HumanoidArm.LEFT : HumanoidArm.RIGHT, stack, event.getPackedLight());
                } finally { stack.popPose(); }
            }
            if (ownsProjection(owner)) {
                var model = GhostNativeAssets.current();
                if (model != null && mc.getEntityRenderDispatcher().getRenderer(owner) instanceof GhostRenderer renderer) {
                    stack.pushPose();
                    try {
                        // Shared mesh renderer uses Y,Z,X; 180 degrees about Y gives -Y,Z,-X.
                        stack.mulPose(Axis.YP.rotationDegrees(180));
                        renderer.renderCollectionPose(owner.collectionAppearance(), model, sample.ghost(), Math.round(sample.eye() * 65535), stack, buffers, event.getPackedLight());
                        com.atlanticpho.destiny2mod.client.mobility.NativePresentationEffects.captureHand(owner,stack,sample.ghost(),event.getPartialTick());
                        if(stage==Stage.READY||stage==Stage.AWAY){
                            buffers.endBatch();
                            com.atlanticpho.destiny2mod.client.mobility.NativePresentationEffects.held(owner,stack,buffers,sample.ghost(),(float)((now(event.getPartialTick())-since)*20));
                        }
                    } finally { stack.popPose(); }
                }
            }
            buffers.endBatch();
        }
    }
    @Override protected Library prepare(ResourceManager resources, ProfilerFiller profiler) {
        try (var reader = resources.getResourceOrThrow(ResourceLocation.fromNamespaceAndPath("destiny2mod", "animations/ghost/first_person.json")).openAsReader()) {
            var data = new Gson().fromJson(reader, FileData.class); Map<String, Joint> clips = new HashMap<>();
            for (var entry : data.clips.entrySet()) {
                var value = entry.getValue();
                normalize(value.frames); normalize(value.arms);
                var ghost = new GhostNativeAssets.Clip(); ghost.tag = value.tag; ghost.duration = value.duration; ghost.frames = value.frames;
                var arms = new GhostNativeAssets.Clip(); arms.tag = value.tag; arms.duration = value.duration; arms.frames = value.arms;
                var eye = new GhostNativeAssets.EyeClip(); eye.duration = value.duration; eye.eyelid = value.eyelid;
                clips.put(entry.getKey(), new Joint(ghost, arms, eye));
            }
            return new Library(Map.copyOf(clips), Map.copyOf(data.actions));
        } catch (Exception ex) { throw new IllegalStateException("Cannot load original first-person Ghost animations", ex); }
    }
    private static void normalize(float[][][] frames) {
        for (var frame : frames) for (var bone : frame) GhostNativeAssets.normalizeRotation(bone);
    }
    @Override protected void apply(Library value, ResourceManager resources, ProfilerFiller profiler) { library = value; reset(); }
}
