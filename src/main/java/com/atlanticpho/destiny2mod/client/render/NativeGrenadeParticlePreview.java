package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.mojang.blaze3d.vertex.*;
import com.mojang.brigadier.arguments.FloatArgumentType;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.*;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.client.event.*;

/** Original pixel programs in world space. No guessed emitter, particle animation or grenade binding. */
public final class NativeGrenadeParticlePreview {
    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(Destiny2Mod.MODID,
        "native_vfx/textures/80c70c86.dds");
    private static final Map<Integer, ShaderInstance> SHADERS = new HashMap<>();
    private static final Map<Integer, RenderType> MATERIALS = new HashMap<>();
    private static final MultiBufferSource.BufferSource BUFFERS = MultiBufferSource.immediate(new ByteBufferBuilder(4096));
    private static NativeDdsTexture texture;
    private static int node;
    private static float intensity;
    private static long until;
    private static Vec3 origin;
    private static ClientLevel level;

    private NativeGrenadeParticlePreview() {}

    public static final class Registration {
        @SubscribeEvent public static void shaders(RegisterShadersEvent event) throws IOException {
            clear();
            SHADERS.clear();
            MATERIALS.clear();
            for (int index : new int[]{61, 62}) {
                event.registerShader(new ShaderInstance(event.getResourceProvider(),
                    ResourceLocation.withDefaultNamespace("d2_native_particle_" + index), DefaultVertexFormat.POSITION_TEX),
                    shader -> SHADERS.put(index, shader));
                // Additive blending is a diagnostic host choice; the source state index is not yet decoded.
                MATERIALS.put(index, RenderType.create("d2_native_particle_probe_" + index,
                    DefaultVertexFormat.POSITION_TEX, VertexFormat.Mode.QUADS, 4096, false, false,
                    RenderType.CompositeState.builder()
                        .setShaderState(new RenderStateShard.ShaderStateShard(() -> SHADERS.get(index)))
                        .setTextureState(new RenderStateShard.TextureStateShard(TEXTURE, true, false))
                        .setTransparencyState(RenderStateShard.ADDITIVE_TRANSPARENCY)
                        .setCullState(RenderStateShard.NO_CULL).setDepthTestState(RenderStateShard.LEQUAL_DEPTH_TEST)
                        .setWriteMaskState(RenderStateShard.COLOR_WRITE).setOutputState(RenderStateShard.MAIN_TARGET)
                        .createCompositeState(false)));
            }
        }
    }

    @SubscribeEvent public static void commands(RegisterClientCommandsEvent event) {
        var particle = Commands.literal("particle")
            .then(Commands.literal("stop").executes(context -> { clear(); message("场景材质检查已停止。"); return 1; }));
        for (int index : new int[]{61, 62}) particle.then(Commands.literal(Integer.toString(index))
            .executes(context -> start(index, 1))
            .then(Commands.argument("intensity", FloatArgumentType.floatArg(0, 10))
                .executes(context -> start(index, FloatArgumentType.getFloat(context, "intensity")))));
        event.getDispatcher().register(Commands.literal("d2native").then(particle));
    }

    private static int start(int index, float value) {
        if(!com.atlanticpho.destiny2mod.client.effects.GuardianElementEffects.nativeSkillEmittersAdmitted()){message("原版技能发射器/材质调度尚未确认；材质研究保留，运行绘制关闭。");return 0;}
        var mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null || !SHADERS.containsKey(index) || MeshShaders.isIrisShaderPackInUse()) {
            message("请在已加载 shader、关闭 Iris 光影包的世界中检查。");
            return 0;
        }
        if (texture == null) {
            var loaded = NativeDdsTexture.bc4(TEXTURE);
            try { loaded.load(mc.getResourceManager()); }
            catch (IOException | RuntimeException ex) {
                loaded.releaseId();
                Destiny2Mod.LOGGER.error("Cannot load original grenade BC4 texture", ex);
                message("原版 BC4 贴图加载失败，未回退到旧电弧贴图。");
                return 0;
            }
            mc.getTextureManager().register(TEXTURE, loaded);
            texture = loaded;
        }
        node = index; intensity = value; level = mc.level; until = level.getGameTime() + 200;
        origin = mc.player.getEyePosition().add(mc.player.getLookAngle().scale(3));
        message("原版粒子节点 " + index + " 的材质将在前方显示 10 秒；这是静态材质检查，尚无原版粒子运动或爆炸时序。");
        return 1;
    }

    private static void message(String text) {
        var player = Minecraft.getInstance().player;
        if (player != null) player.displayClientMessage(Component.literal("[D2 Native] " + text), false);
    }

    private static void clear() { node = 0; origin = null; level = null; }
    @SubscribeEvent public static void logout(ClientPlayerNetworkEvent.LoggingOut event) { clear(); }
    @SubscribeEvent public static void tick(ClientTickEvent.Post event) {
        var mc = Minecraft.getInstance();
        if (node != 0 && (mc.level != level || level == null || level.getGameTime() >= until)) clear();
    }

    @SubscribeEvent public static void world(RenderLevelStageEvent event) {
        if(!com.atlanticpho.destiny2mod.client.effects.GuardianElementEffects.nativeSkillEmittersAdmitted()){clear();return;}
        if (node == 0 || event.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES) return;
        var mc = Minecraft.getInstance();
        if (mc.level != level || MeshShaders.isIrisShaderPackInUse()) { clear(); return; }
        var shader = SHADERS.get(node);
        if (shader == null || texture == null) { clear(); return; }
        Vec3 delta = origin.subtract(event.getCamera().getPosition());
        if (delta.lengthSqr() > 64 * 64) return;
        var pose = event.getPoseStack();
        pose.pushPose();
        try {
            pose.translate(delta.x, delta.y, delta.z);
            pose.mulPose(mc.getEntityRenderDispatcher().cameraOrientation());
            shader.setSampler("NativeMask", texture.getId());
            shader.safeGetUniform("CB13").set(1f, 1f, 1f, 1f);
            shader.safeGetUniform("Control").set(intensity, intensity, intensity, intensity);
            shader.safeGetUniform("ScalarControl").set(1f);
            shader.safeGetUniform("Opacity").set(1f);
            var out = BUFFERS.getBuffer(MATERIALS.get(node));
            out.addVertex(pose.last(), -.25f, -.75f, 0).setUv(0, 1);
            out.addVertex(pose.last(), .25f, -.75f, 0).setUv(1, 1);
            out.addVertex(pose.last(), .25f, .75f, 0).setUv(1, 0);
            out.addVertex(pose.last(), -.25f, .75f, 0).setUv(0, 0);
            BUFFERS.endBatch();
        } finally { pose.popPose(); }
    }
}
