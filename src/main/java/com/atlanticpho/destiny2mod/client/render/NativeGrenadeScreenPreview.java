package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.atlanticpho.destiny2mod.client.effects.GuardianElementEffects;
import com.google.gson.JsonParser;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.pipeline.TextureTarget;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.*;
import com.mojang.brigadier.arguments.FloatArgumentType;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.client.event.*;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL13;
import org.lwjgl.opengl.GL30;

/** Native pixel-program probe. Engine inputs and grenade activation are deliberately unbound. */
public final class NativeGrenadeScreenPreview {
    private static final Map<Integer, ShaderInstance> SHADERS = new HashMap<>();
    private static final Map<Integer, Float> NATIVE_STEP_SCALE = new HashMap<>();
    private static TextureTarget scene;
    private static int taps;
    private static float strength;
    private static long expires;
    private static long renderedFrames;
    private static String failure = "";

    private NativeGrenadeScreenPreview() {}

    public static final class Registration {
        @SubscribeEvent
        public static void shaders(RegisterShadersEvent event) throws IOException {
            stop();
            SHADERS.clear();
            NATIVE_STEP_SCALE.clear();
            var id = ResourceLocation.fromNamespaceAndPath(Destiny2Mod.MODID, "native_vfx/radial_blur_86657.json");
            try (var reader = event.getResourceProvider().openAsReader(id)) {
                var manifest = JsonParser.parseReader(reader).getAsJsonObject();
                for (var item : manifest.getAsJsonArray("pipelines")) {
                    var pipeline = item.getAsJsonObject();
                    int count = pipeline.get("taps").getAsInt();
                    float scale = pipeline.getAsJsonArray("default_outputs").get(4).getAsJsonArray().get(0).getAsFloat();
                    if ((count != 8 && count != 12 && count != 16) || !Float.isFinite(scale) || scale <= 0) {
                        throw new IOException("Invalid native radial-blur manifest");
                    }
                    NATIVE_STEP_SCALE.put(count, scale);
                    event.registerShader(new ShaderInstance(event.getResourceProvider(),
                        ResourceLocation.withDefaultNamespace(pipeline.get("runtime_shader").getAsString()),
                        DefaultVertexFormat.POSITION), shader -> SHADERS.put(count, shader));
                }
            }
            failure = "";
        }
    }

    @SubscribeEvent
    public static void commands(RegisterClientCommandsEvent event) {
        var root = Commands.literal("d2native")
            .then(Commands.literal("stop").executes(context -> { stop(); message("原版屏幕后处理预览已停止。"); return 1; }))
            .then(Commands.literal("status").executes(context -> {
                message("原版径向模糊：已注册 " + SHADERS.keySet() + "；预览绘制帧=" + renderedFrames
                    + "；手雷自动绑定=未启用；" + (failure.isEmpty() ? "无渲染错误" : failure));
                return 1;
            }));
        var radial = Commands.literal("radial");
        for (int count : new int[]{8, 12, 16}) {
            radial.then(Commands.literal(Integer.toString(count))
                .executes(context -> start(count, 0.08f, 5))
                .then(Commands.argument("strength", FloatArgumentType.floatArg(0, 0.5f))
                    .executes(context -> start(count, FloatArgumentType.getFloat(context, "strength"), 5))
                    .then(Commands.argument("seconds", FloatArgumentType.floatArg(0.1f, 30))
                        .executes(context -> start(count, FloatArgumentType.getFloat(context, "strength"),
                            FloatArgumentType.getFloat(context, "seconds"))))));
        }
        event.getDispatcher().register(root.then(radial));
    }

    private static int start(int count, float amount, float seconds) {
        if (!GuardianElementEffects.nativeSkillEmittersAdmitted()) {
            stop();
            message("原版技能特效尚未获准接入；诊断屏幕预览已禁用，研究资源保留。");
            return 0;
        }
        var mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null || !mc.options.getCameraType().isFirstPerson()) {
            message("请进入世界并切换到第一人称后预览。");
            return 0;
        }
        if (!SHADERS.containsKey(count) || MeshShaders.isIrisShaderPackInUse()) {
            message("shader 尚未注册，或正在使用 Iris 光影包；预览未启动。");
            return 0;
        }
        taps = count;
        strength = amount;
        expires = System.nanoTime() + (long)(seconds * 1_000_000_000L);
        renderedFrames = 0;
        failure = "";
        message("原版 " + count + " 次采样 shader 预览，持续 " + seconds
            + " 秒。强度、权重和中心为测试输入，尚未复原原版手雷触发参数。");
        return 1;
    }

    private static void message(String text) {
        var player = Minecraft.getInstance().player;
        if (player != null) player.displayClientMessage(Component.literal("[D2 Native] " + text), false);
    }

    private static void stop() {
        taps = 0;
        expires = 0;
        if (scene != null) {
            scene.destroyBuffers();
            scene = null;
        }
    }

    @SubscribeEvent
    public static void logout(ClientPlayerNetworkEvent.LoggingOut event) {
        if (RenderSystem.isOnRenderThread()) stop();
        else RenderSystem.recordRenderCall(NativeGrenadeScreenPreview::stop);
    }

    /** Runs after the world/first-person hand, before HUD layers; never reads its draw target. */
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void beforeHud(RenderGuiEvent.Pre event) {
        if (!GuardianElementEffects.nativeSkillEmittersAdmitted()) {
            if (taps != 0 || scene != null) stop();
            return;
        }
        if (taps == 0) return;
        var mc = Minecraft.getInstance();
        if (System.nanoTime() >= expires || mc.level == null || mc.player == null
            || !mc.options.getCameraType().isFirstPerson() || MeshShaders.isIrisShaderPackInUse()) {
            stop();
            mc.getMainRenderTarget().bindWrite(true);
            return;
        }
        if (mc.screen != null || mc.getOverlay() != null) return;
        var shader = SHADERS.get(taps);
        if (shader == null) { stop(); return; }
        event.getGuiGraphics().flush();
        RenderTarget main = mc.getMainRenderTarget();
        if (main.width <= 0 || main.height <= 0) return;

        boolean depth = GL11.glIsEnabled(GL11.GL_DEPTH_TEST);
        boolean blend = GL11.glIsEnabled(GL11.GL_BLEND);
        boolean cull = GL11.glIsEnabled(GL11.GL_CULL_FACE);
        boolean scissor = GL11.glIsEnabled(GL11.GL_SCISSOR_TEST);
        boolean depthMask = GL11.glGetBoolean(GL11.GL_DEPTH_WRITEMASK);
        int activeTexture = GL11.glGetInteger(GL13.GL_ACTIVE_TEXTURE);
        int readTarget = GL11.glGetInteger(GL30.GL_READ_FRAMEBUFFER_BINDING);
        int drawTarget = GL11.glGetInteger(GL30.GL_DRAW_FRAMEBUFFER_BINDING);
        int[] viewport = new int[4];
        GL11.glGetIntegerv(GL11.GL_VIEWPORT, viewport);
        RenderSystem.activeTexture(GL13.GL_TEXTURE0);
        int texture = GL11.glGetInteger(GL11.GL_TEXTURE_BINDING_2D);
        var previousShader = RenderSystem.getShader();
        try {
            RenderSystem.disableScissor();
            if (scene == null) {
                scene = new TextureTarget(main.width, main.height, false, Minecraft.ON_OSX);
                scene.setFilterMode(GL11.GL_LINEAR);
            } else if (scene.width != main.width || scene.height != main.height) {
                scene.resize(main.width, main.height, Minecraft.ON_OSX);
                scene.setFilterMode(GL11.GL_LINEAR);
            }
            GlStateManager._glBindFramebuffer(GL30.GL_READ_FRAMEBUFFER, main.frameBufferId);
            GlStateManager._glBindFramebuffer(GL30.GL_DRAW_FRAMEBUFFER, scene.frameBufferId);
            GlStateManager._glBlitFrameBuffer(0, 0, main.width, main.height, 0, 0, scene.width, scene.height,
                GL11.GL_COLOR_BUFFER_BIT, GL11.GL_NEAREST);
            main.bindWrite(true);
            RenderSystem.disableDepthTest();
            RenderSystem.depthMask(false);
            RenderSystem.disableBlend();
            RenderSystem.disableCull();
            RenderSystem.setShader(() -> shader);
            shader.setSampler("Scene", scene.getColorTextureId());
            set(shader, 1, strength, 0, 0, 0);
            set(shader, 2, 0.15f, 0, 0, 0);
            set(shader, 3, 0.5f, 0.5f, 1, 0);
            set(shader, 4, NATIVE_STEP_SCALE.get(taps), 1, 1, 1);
            // Equal weights are explicit diagnostic inputs, not inferred native engine bindings.
            for (int slot = 5; slot <= 8; slot++) set(shader, slot, 1, 1, 1, 1);
            set(shader, 9, 1f / taps, 0, 0, 0);
            set(shader, 10, main.width, main.height, 1f / main.width, 1f / main.height);
            var mesh = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION);
            mesh.addVertex(-1, -1, 0);
            mesh.addVertex(1, -1, 0);
            mesh.addVertex(1, 1, 0);
            mesh.addVertex(-1, 1, 0);
            BufferUploader.drawWithShader(mesh.buildOrThrow());
            renderedFrames++;
        } catch (RuntimeException ex) {
            failure = ex.getClass().getSimpleName() + ": " + ex.getMessage();
            Destiny2Mod.LOGGER.error("Native screen preview stopped", ex);
            stop();
            message("预览失败并已停止；请用 /d2native status 查看原因。");
        } finally {
            shader.clear();
            RenderSystem.setShader(() -> previousShader);
            RenderSystem.activeTexture(GL13.GL_TEXTURE0);
            GlStateManager._bindTexture(texture);
            RenderSystem.activeTexture(activeTexture);
            RenderSystem.depthMask(depthMask);
            if (depth) RenderSystem.enableDepthTest(); else RenderSystem.disableDepthTest();
            if (blend) RenderSystem.enableBlend(); else RenderSystem.disableBlend();
            if (cull) RenderSystem.enableCull(); else RenderSystem.disableCull();
            if (scissor) GlStateManager._enableScissorTest(); else RenderSystem.disableScissor();
            GlStateManager._glBindFramebuffer(GL30.GL_READ_FRAMEBUFFER, readTarget);
            GlStateManager._glBindFramebuffer(GL30.GL_DRAW_FRAMEBUFFER, drawTarget);
            RenderSystem.viewport(viewport[0], viewport[1], viewport[2], viewport[3]);
        }
    }

    private static void set(ShaderInstance shader, int slot, float x, float y, float z, float w) {
        var uniform = shader.getUniform("CB" + slot);
        if (uniform != null) uniform.set(x, y, z, w);
    }
}
