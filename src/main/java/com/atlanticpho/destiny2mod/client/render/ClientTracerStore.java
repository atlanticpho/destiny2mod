package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.atlanticpho.destiny2mod.client.resource.InternalAssetLoader;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.atlanticpho.destiny2mod.network.ServerMessageTracer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;

import java.util.Iterator;
import java.util.LinkedList;

/**
 * 客户端本地曳光存储（TACZ EntityKineticBullet 曳光的实体无关替代）。
 * 服务端射击时广播弹道参数（起点/方向/弹速/最大距离），客户端据此本地模拟：
 * 弹头以弹速推进，曳光为弹头后方一段发光拖尾（默认弹体模型拉伸），命中点后快速淡出。
 * 一/三人称均可见（RenderLevelStageEvent 世界阶段渲染，与实体同步解耦）。
 */
@EventBusSubscriber(modid = Destiny2Mod.MODID, value = Dist.CLIENT)
public final class ClientTracerStore {
    private record Tracer(Vec3 origin, Vec3 dir, float speedBpt, double maxDist, long birthMs,
                          int shooterId, ResourceLocation gunId) {
    }

    // The existing ammo model is an MC presentation of a clipped server
    // segment, independent of the source impact emitter.
    private static final class Pellet {
        final ServerMessageTracer step;
        long frame=Long.MIN_VALUE;
        double head;
        Pellet(ServerMessageTracer step){this.step=step;}
    }
    private static final java.util.ArrayList<Pellet> pellets=new java.util.ArrayList<>();
    public static long pelletDraws;
    private static final LinkedList<Tracer> TRACERS = new LinkedList<>();
    private static final int MAX_TRACERS = 64;
    private static net.minecraft.client.multiplayer.ClientLevel level;
    /** 拖尾最大长度（格）。 */
    private static final double TRAIL_LEN = 3.0;
    /** 曳光颜色（与弹药配置 tracer_color #f1c421 一致）。 */
    private static final float R = 0.945f, G = 0.769f, B = 0.129f;
    /** 默认弹体模型沿 Z 的几何长度（bedrock 单位 /16）。 */
    private static final float MODEL_Z = 0.40625f;
    /** 曳光截面半宽。 */
    private static final float HALF_WIDTH = 0.03f;

    private ClientTracerStore() {
    }

    public static void add(ServerMessageTracer shot) {
        clearChangedLevel();
        if(level==null || !Double.isFinite(shot.origin().lengthSqr())
            || !Double.isFinite(shot.dir().lengthSqr()) || shot.dir().lengthSqr()<1e-12
            || !Float.isFinite(shot.speed()) || !Double.isFinite(shot.maxDist()) || shot.maxDist()<=0)return;
        var impact=NativeWeaponEffectDefinitions.perk(shot.gunId());
        if(impact!=null&&impact.pellets&&shot.speed()>0){
            pellets.add(new Pellet(shot));return;
        }
        if(NativeBeamEffects.add(shot)||NativeProjectileEffects.addTracer(shot))return;
        TRACERS.addLast(new Tracer(shot.origin(),shot.dir().normalize(),shot.speed(),shot.maxDist(),
            System.currentTimeMillis(),shot.shooterId(),shot.gunId()));
        while (TRACERS.size() > MAX_TRACERS) {
            TRACERS.removeFirst();
        }
    }

    @SubscribeEvent
    public static void unload(net.neoforged.neoforge.event.level.LevelEvent.Unload event) {
        if (event.getLevel() == level) {
            TRACERS.clear();
            pellets.clear();
            level = null;
        }
    }

    private static void clearChangedLevel() {
        var current=Minecraft.getInstance().level;
        if(level!=current){TRACERS.clear();pellets.clear();level=current;}
    }

    @SubscribeEvent
    public static void onRenderLevelStage(RenderLevelStageEvent event) {
        clearChangedLevel();
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_TRANSLUCENT_BLOCKS || (TRACERS.isEmpty()&&pellets.isEmpty())) {
            return;
        }
        var modelOpt = InternalAssetLoader.getBedrockModel(InternalAssetLoader.DEFAULT_BULLET_MODEL);
        if (modelOpt.isEmpty()) pellets.clear();
        long now = System.currentTimeMillis();
        Vec3 cameraPos = Minecraft.getInstance().gameRenderer.getMainCamera().getPosition();
        int light = LightTexture.pack(15, 15);
        if(!pellets.isEmpty()){
            long tick=Minecraft.getInstance().level.getGameTime();
            float partial=event.getPartialTick().getGameTimeDeltaPartialTick(false);
            pellets.removeIf(p->p.frame!=Long.MIN_VALUE&&p.frame!=tick);
            for(var p:pellets){
                p.frame=tick;
                var step=p.step;
                double head=Math.min(step.maxDist(),partial*step.speed());
                // A single rendered frame may cover a whole segment.
                if(head<.001&&p.head==0)head=step.maxDist();
                head=p.head=Math.max(p.head,head);
                if(head<=0)continue;
                double tail=Math.max(0,head-TRAIL_LEN);
                draw(modelOpt.get(),step.origin(),step.dir(),tail,head-tail,cameraPos,1,light);
                pelletDraws++;
            }
        }
        Iterator<Tracer> it = TRACERS.iterator();
        while (it.hasNext()) {
            Tracer t = it.next();
            long age = now - t.birthMs();
            double blocksPerMs = t.speedBpt() / 50.0;
            boolean instant = t.speedBpt() <= 0;
            double travelMs = instant ? 0 : t.maxDist() / blocksPerMs;
            double headDist = instant ? t.maxDist() : Math.min(t.maxDist(), blocksPerMs * age);
            double alpha;
            if (instant) {
                alpha = 1.0 - age / 120.0;
            } else if (age < travelMs) {
                alpha = 1.0;
            } else {
                // 弹头到达命中点后 60ms 开始 120ms 淡出
                alpha = 1.0 - (age - travelMs - 60) / 120.0;
            }
            if (alpha <= 0 || age > travelMs + 300) {
                it.remove();
                continue;
            }
            double tailDist = Math.max(0, headDist - TRAIL_LEN);
            double len = headDist - tailDist;
            if (modelOpt.isEmpty() || len < 0.05) {
                continue;
            }
            draw(modelOpt.get(),t.origin(),t.dir(),tailDist,len,cameraPos,alpha,light);
        }
    }
    private static void draw(com.atlanticpho.destiny2mod.client.bedrock.BedrockModel model,Vec3 origin,Vec3 seg,double tailDist,double len,Vec3 cameraPos,double alpha,int light) {
        Vec3 tail=origin.add(seg.scale(tailDist)).subtract(cameraPos);
        // 旋转：四元数最短弧旋转直接把模型 +z 轴对齐到弹道方向。
        // （手工 yaw/pitch 欧拉角在 JOML 右手系下绕 +X 的 y 分量为 -sinφ，符号极易写错，
        //   且对非水平弹道表现俯仰镜像——改用 rotationTo 一劳永逸。）
        org.joml.Quaternionf align = new org.joml.Quaternionf().rotationTo(
            new org.joml.Vector3f(0, 0, 1),
            new org.joml.Vector3f((float) seg.x, (float) seg.y, (float) seg.z).normalize());
        PoseStack pose = new PoseStack();
        pose.translate(tail.x, tail.y, tail.z);
        pose.mulPose(align);
        pose.scale(HALF_WIDTH, HALF_WIDTH, (float) (len / MODEL_Z));
        // 模型 z 从 -0.03125 起：沿 +z 平移半个负偏移，使段严格从 tail 到 head
        pose.translate(0, 0, 0.03125f);
        RenderType renderType = RenderType.entityTranslucentEmissive(InternalAssetLoader.DEFAULT_BULLET_TEXTURE, true);
        model.render(pose, net.minecraft.world.item.ItemDisplayContext.NONE, renderType, light,
            OverlayTexture.NO_OVERLAY, R, G, B, (float) Math.min(1.0, alpha));
    }
}
