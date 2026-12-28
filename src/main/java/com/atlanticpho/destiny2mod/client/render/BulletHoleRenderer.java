package com.atlanticpho.destiny2mod.client.render;

import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;

import java.util.Iterator;
import java.util.LinkedList;

/**
 * 弹孔 decal（TACZ bullet hole 等价）：弹丸命中方块面时记录命中点与法线，
 * RenderLevelStageEvent 绘制贴面深色弹孔 quad。存活 60s（末 3s 淡出），上限 256。
 */
@EventBusSubscriber(modid = com.atlanticpho.destiny2mod.Destiny2Mod.MODID, value = Dist.CLIENT, bus = EventBusSubscriber.Bus.GAME)
public final class BulletHoleRenderer {
    private static final long LIFE_MS = 60000L;
    private static final int MAX_HOLES = 256;
    private static final double SIZE = 0.055;
    private static final LinkedList<BulletHole> HOLES = new LinkedList<>();
    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(
        "destiny2_gunpack", "textures/misc/bullet_hole.png");

    /** 弹痕（可变类）：超上限后旧弹痕按顺序进入 1s 渐隐，fadeStartMs = 0 表示未开始淡出。 */
    public static final class BulletHole {
        public final Vec3 pos;
        public final Vec3 normal;
        // The decal orientation and size are fixed for the whole hit lifetime.
        private final Vec3 tangent, bitangent;
        public final long birthMs;
        public long fadeStartMs = 0;

        BulletHole(Vec3 pos, Vec3 normal, long birthMs) {
            this.pos = pos;
            this.normal = normal;
            Vec3 helper = Math.abs(normal.y) > 0.9 ? new Vec3(1, 0, 0) : new Vec3(0, 1, 0);
            Vec3 axis = helper.cross(normal).normalize();
            tangent = axis.scale(SIZE);
            bitangent = normal.cross(axis).normalize().scale(SIZE);
            this.birthMs = birthMs;
        }
    }

    /** 超限淡出时长（ms）。 */
    private static final long FADE_MS = 1000L;

    @SubscribeEvent
    public static void unload(net.neoforged.neoforge.event.level.LevelEvent.Unload event) {
        if (event.getLevel().isClientSide()) HOLES.clear();
    }

    public static void addBulletHole(Vec3 hitPos, Vec3 faceNormal) {
        if (Minecraft.getInstance().level == null || hitPos == null || faceNormal == null || faceNormal.lengthSqr() < 0.5) {
            return;
        }
        long now=System.currentTimeMillis();
        HOLES.addLast(new BulletHole(hitPos.add(faceNormal.scale(0.015)),faceNormal,now));
        // Each append moves just one live hole into the fading prefix.
        int over=HOLES.size()-MAX_HOLES;
        if(over>0)HOLES.get(over-1).fadeStartMs=now;
        // 硬性安全上限（极端连喷时防止无限堆积）
        while (HOLES.size() > MAX_HOLES * 2) {
            HOLES.removeFirst();
        }
    }

    @SubscribeEvent
    public static void onRenderLevelStage(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_TRANSLUCENT_BLOCKS || HOLES.isEmpty()) {
            return;
        }
        long now = System.currentTimeMillis();
        Vec3 cameraPos = Minecraft.getInstance().gameRenderer.getMainCamera().getPosition();
        VertexConsumer buffer = Minecraft.getInstance().renderBuffers().bufferSource()
            .getBuffer(RenderType.entityTranslucent(TEXTURE));
        boolean dirty = false;
        Iterator<BulletHole> it = HOLES.iterator();
        while (it.hasNext()) {
            BulletHole hole = it.next();
            long age = now - hole.birthMs;
            if (age > LIFE_MS) {
                it.remove();
                continue;
            }
            // 超限淡出：1s 渐隐，结束后移除
            float fadeAlpha = 1.0f;
            if (hole.fadeStartMs > 0) {
                long fade = now - hole.fadeStartMs;
                if (fade >= FADE_MS) {
                    it.remove();
                    continue;
                }
                fadeAlpha = 1.0f - fade / (float) FADE_MS;
            }
            // 不设每帧渲染配额：配额会被列表前端的旧弹痕吃光，导致最新的弹痕（列表尾部）永远不渲染。
            // 列表本身已有 256 常规 + 512 硬上限，几百个 quad 的绘制开销可忽略。
            float alpha = Math.min(1.0f, (LIFE_MS - age) / 3000.0f) * fadeAlpha;
            // 弹孔自发光（不受环境光照变暗）
            int light = net.minecraft.client.renderer.LightTexture.pack(15, 15);
            quad(buffer, hole, cameraPos, alpha, light);
            dirty = true;
        }
        if (dirty) {
            Minecraft.getInstance().renderBuffers().bufferSource().endBatch();
        }
    }

    private static void quad(VertexConsumer buffer, BulletHole hole, Vec3 camera, float alpha, int light) {
        // Subtract camera in double precision first, including at the world border.
        double x = hole.pos.x - camera.x, y = hole.pos.y - camera.y, z = hole.pos.z - camera.z;
        Vec3 t = hole.tangent, b = hole.bitangent, n = hole.normal;
        put(buffer, x-t.x-b.x, y-t.y-b.y, z-t.z-b.z, 0, 0, n, light, alpha);
        put(buffer, x+t.x-b.x, y+t.y-b.y, z+t.z-b.z, 1, 0, n, light, alpha);
        put(buffer, x+t.x+b.x, y+t.y+b.y, z+t.z+b.z, 1, 1, n, light, alpha);
        put(buffer, x-t.x+b.x, y-t.y+b.y, z-t.z+b.z, 0, 1, n, light, alpha);
    }

    private static void put(VertexConsumer b, double x, double y, double z, float u, float v, Vec3 n, int light, float a) {
        // entityTranslucent 顶点格式要求全部元素：position + uv + overlay + light + normal + color
        b.addVertex((float) x, (float) y, (float) z)
            .setUv(u, v)
            .setOverlay(net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY)
            .setLight(light)
            .setNormal((float) n.x, (float) n.y, (float) n.z)
            .setColor(0.08f, 0.08f, 0.08f, a);
    }
}
