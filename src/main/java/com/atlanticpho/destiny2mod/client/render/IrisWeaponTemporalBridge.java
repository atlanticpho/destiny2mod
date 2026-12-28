package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.atlanticpho.destiny2mod.api.item.IGun;
import com.atlanticpho.destiny2mod.client.bedrock.BedrockGunModel;
import com.atlanticpho.destiny2mod.client.event.ClientEvent;
import com.atlanticpho.destiny2mod.combat.ShotContext;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import java.lang.reflect.Method;
import java.util.Collections;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.function.BooleanSupplier;
import java.util.function.Supplier;
import java.util.function.IntSupplier;
import net.minecraft.client.Minecraft;
import net.minecraft.world.item.ItemStack;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;

/** Optional Iris source/uniform bridge. No Iris types appear in linkable signatures. */
public final class IrisWeaponTemporalBridge {
    private static final WeaponHandTemporalState HISTORY = new WeaponHandTemporalState();
    // Only render-thread builders whose actual fragment source contains our owned-motion consumer.
    private static final Set<Object> PENDING_MOTION_SAMPLERS = Collections.newSetFromMap(new WeakHashMap<>());
    private static boolean warned;
    public static long patchedPrograms, uniformRegistrations, captures, validUniformReads;
    private IrisWeaponTemporalBridge() {}

    // A hand pose borrows the player, world and current model generation.
    // Release both the pose and the offhand witness, including on shader reload.
    static void clearHandHistory() {
        HISTORY.clear();
    }

    public static String patchCompositeSource(String source) {
        String result = PhotonHandTemporalPatch.patch(source);
        if (source != result && PhotonHandTemporalPatch.patched(result)) patchedPrograms++;
        return result;
    }

    /** Call after this frame's source FOV/focus/optic correction, before actual gun traversal. */
    public static void capture(ItemStack stack, PoseStack posed, BedrockGunModel model) {
        var mc = Minecraft.getInstance();
        var gun = IGun.getIGunOrNull(stack);
        var root = model == null ? null : model.getRootNode();
        if (!MeshShaders.isIrisShaderPackInUse() || mc.player == null || mc.level == null
            || !mc.options.getCameraType().isFirstPerson() || mc.gameRenderer.getMainCamera().getEntity() != mc.player
            || gun == null || root == null
            || !NativeWeaponInstance.same(stack, mc.player.getMainHandItem())) {
            HISTORY.clear(); return;
        }
        var pose = new PoseStack(); pose.last().pose().set(posed.last().pose());
        root.translateAndRotateAndScale(pose);
        var clip = new Matrix4f(RenderSystem.getProjectionMatrix())
            .mul(RenderSystem.getModelViewMatrix()).mul(pose.last().pose());
        HISTORY.capture(ClientEvent.frameSeq(), mc.level, mc.player, model, root,
            mc.player.getInventory().selected, identity(stack,gun), clip);
        captures++;
    }

    private static String identity(ItemStack stack) { return identity(stack,IGun.getIGunOrNull(stack)); }
    private static String identity(ItemStack stack,IGun gun) {
        String id = gun == null ? "" : ShotContext.weaponId(stack);
        return id.isEmpty() ? "" : IrisWeaponMotionBridge.motionKey(gun.getGunId(stack),id);
    }

    /** Call only after cancelling the actual OFF_HAND RenderHandEvent for this frame. */
    public static void markOffhandSuppressed() {
        var mc = Minecraft.getInstance();
        HISTORY.markOffhandSuppressed(ClientEvent.frameSeq(), mc.level, mc.player);
    }

    /** Read-only witness of the actual cancellation, scoped to frame, world and camera owner. */
    public static boolean offhandSuppressedThisFrame() {
        var mc = Minecraft.getInstance();
        return HISTORY.offhandSuppressed(ClientEvent.frameSeq(), mc.level, mc.player);
    }
    public static long offhandSuppressedFrame() { return HISTORY.offhandSuppressedFrame(); }

    /** Evaluated by the actual composite ProgramUniforms, after this frame's hand draw. */
    public static boolean enabled() {
        var mc = Minecraft.getInstance();
        boolean valid = mc.player != null && mc.level != null && MeshShaders.isIrisShaderPackInUse()
            && mc.options.getCameraType().isFirstPerson() && mc.gameRenderer.getMainCamera().getEntity() == mc.player
            && HISTORY.offhandAllowed(ClientEvent.frameSeq(), mc.level, mc.player,
                mc.player.getOffhandItem().isEmpty())
            && HISTORY.valid(ClientEvent.frameSeq())
            && HISTORY.matches(mc.level, mc.player, mc.player.getInventory().selected, identity(mc.player.getMainHandItem()));
        if (valid) validUniformReads++;
        return valid;
    }
    public static Matrix4fc currentToPreviousClip() { return HISTORY.matrix(); }
    public static long capturedFrame() { return HISTORY.frame(); }

    /** ProgramBuilder.begin RETURN is before build(); PER_FRAME reads happen on Program.use(), not here. */
    @SuppressWarnings({"unchecked", "rawtypes"})
    public static void registerUniforms(Object builder, String fragment) {
        if (builder == null || fragment == null || !fragment.contains(PhotonHandTemporalPatch.ENABLED)
            || !fragment.contains(PhotonHandTemporalPatch.MATRIX)) return;
        try {
            ClassLoader loader = builder.getClass().getClassLoader();
            Class<?> frequency = Class.forName("net.irisshaders.iris.gl.uniform.UniformUpdateFrequency", true, loader);
            Object perFrame = Enum.valueOf((Class<? extends Enum>)frequency, "PER_FRAME");
            Method bool = builder.getClass().getMethod("uniform1b", frequency, String.class, BooleanSupplier.class);
            Method matrix = builder.getClass().getMethod("uniformMatrix", frequency, String.class, Supplier.class);
            bool.invoke(builder, perFrame, PhotonHandTemporalPatch.ENABLED, (BooleanSupplier)IrisWeaponTemporalBridge::enabled);
            matrix.invoke(builder, perFrame, PhotonHandTemporalPatch.MATRIX,
                (Supplier<Matrix4fc>)IrisWeaponTemporalBridge::currentToPreviousClip);
            if (fragment.contains(PhotonWeaponMotionPatch.SAMPLER)) PENDING_MOTION_SAMPLERS.add(builder);
            uniformRegistrations++;
        } catch (ReflectiveOperationException | LinkageError | RuntimeException ex) {
            if (!warned) {
                warned = true;
                Destiny2Mod.LOGGER.warn("[GunTemporal] Optional Iris uniform registration unavailable; temporal correction remains disabled", ex);
            }
        }
    }

    /** build HEAD runs after Iris reserves its default/render-target samplers, before freezing uniforms/samplers. */
    @SuppressWarnings({"unchecked", "rawtypes"})
    public static void registerMotionSampler(Object builder) {
        if (builder == null || !PENDING_MOTION_SAMPLERS.remove(builder)) return;
        try {
            Class<?> frequency = Class.forName("net.irisshaders.iris.gl.uniform.UniformUpdateFrequency", true,
                builder.getClass().getClassLoader());
            Object perFrame = Enum.valueOf((Class<? extends Enum>)frequency, "PER_FRAME");
            Method bool = builder.getClass().getMethod("uniform1b", frequency, String.class, BooleanSupplier.class);
            Method sampler = builder.getClass().getMethod("addDynamicSampler", IntSupplier.class, String[].class);
            boolean registered = (Boolean)sampler.invoke(builder, (IntSupplier)IrisWeaponMotionBridge::texture,
                new String[]{PhotonWeaponMotionPatch.SAMPLER});
            if (registered) {
                bool.invoke(builder, perFrame, PhotonWeaponMotionPatch.AVAILABLE,
                    (BooleanSupplier)IrisWeaponMotionBridge::available);
                IrisWeaponMotionBridge.samplerRegistrations++;
            }
        } catch (ReflectiveOperationException | LinkageError | RuntimeException ex) {
            if (!warned) {
                warned = true;
                Destiny2Mod.LOGGER.warn("[GunTemporal] Optional Iris motion sampler unavailable; owned motion remains disabled", ex);
            }
        }
    }
}
