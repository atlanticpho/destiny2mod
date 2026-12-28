package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.atlanticpho.destiny2mod.client.ArcClassVisuals;
import com.mojang.blaze3d.shaders.Uniform;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.brigadier.arguments.BoolArgumentType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import org.joml.Matrix4fStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.RegisterClientCommandsEvent;
import net.neoforged.neoforge.client.event.RenderGuiEvent;

/**
 * “治愈裂痕”的几何绘制（不走 RenderType，直接手动批次 + 自定义 core shader）。
 *
 * <p>几何由三部分组成（三种 shader 见 {@link RiftShaders}）：
 * <ol>
 *   <li><b>地面圆盘</b>：在 XZ 平面上画一个<b>单位圆</b>三角形列（{@link VertexFormat.Mode#TRIANGLES}）。
 *       fsh 里做的是 {@code radial = length(groundPos.xz); if (radial > 1.0) discard; worldPosition = localPosition * Radius}；
 *       fsh 里那条外缘光环是 {@code ringRadius = 0.972 + (ringNoise-0.5)*0.030}（见 {@link #GROUND_RING_RADIUS}）。
 *       分两遍绘制：{@code Layer=0}（保留外缘光环，fsh 里 {@code ring *= 1-smoothstep(0.02,0.48,Layer)}）
 *       与 {@code Layer=1}（叠加雾体、降 alpha）。{@code Layer} 是 per-draw uniform，无法逐顶点变化，
 *       所以用两遍同几何不同 Layer 实现“内圈/外圈两层”。
 *       <p><b>修正（2026-09-16，半径只有应有值 1/3 的 bug）</b>：vsh 里
 *       {@code gl_Position = ProjMat * ModelViewMat * Position}，<b>vsh 根本没有声明 Radius</b>
 *       （参考实现 {@code destiny2-mod-1.0.0} 的 vsh 也没有），所以 {@code Radius} uniform
 *       只影响 fsh 的噪声域（{@code worldPosition}）和 discard 判定，<b>不会把几何放大</b>。
 *       之前只 {@code setFloat(shader,"Radius",r)} 而没有缩放几何，于是地面盘的顶点被画在
 *       真实 1 格半径上（外缘光环 0.972 格 → 直径 1.94 格），而技能半径是 3 格 —— 这就是
 *       “地面环只有期望一半/三分之一”的根因。真实半径现在由 {@link #drawWorld} 往
 *       {@code ModelViewMat} 里写一个 {@code (worldRadius,1,worldRadius)} 的缩放来承载
 *       （几何仍是单位圆，fsh 的 radial/discard 判定与噪声域都不受影响）。</li>
 *   <li><b>竖直涡流</b>：环带（圆柱壁）式竖条。绕圆心排 {@value #VORTEX_STRANDS} 根条带 × {@value #VORTEX_SHELLS} 层壳，
 *       每根是切向四边形。UV0 约定：<b>v=0 在顶部、v=1 在底部</b>，因为 fsh 用
 *       {@code height = 1.0 - uv.y}，且 {@code width = mix(0.30,0.92,height)} 是“底部窄、顶部宽”的上升锥形。</li>
 *   <li><b>全屏雾</b>：挂在 {@code RenderGuiEvent.Post} 的整屏四边形 pass，仅当玩家站在裂痕范围内才淡入。</li>
 * </ol>
 *
 * <h2>坐标系约定（务必保持）</h2>
 * 世界两层的顶点一律是<b>裂痕局部坐标</b>（地面 = XZ 单位圆，涡流 = 以裂痕圆心为原点），
 * 摆放位置由 {@code ModelViewMat} 承载：{@link #drawWorld} 把调用方 pose 乘进
 * {@code RenderSystem.getModelViewStack()} 后 {@code applyModelViewMatrix()}。
 * 因为 {@code BufferUploader.drawWithShader} 会把 {@code ModelViewMat} 覆盖成
 * {@code RenderSystem.getModelViewMatrix()}（1.21.1 源码），所以只能改矩阵栈，改 uniform 无效；
 * 而 vsh 里 {@code groundPos = Position} 直接被 fsh 当局部坐标用，顶点一旦先乘 pose
 * 就会被误当成相机相对坐标（radial 恒 &gt; 1 → 整片 discard，只剩脚下一小块）。
 *
 * <p>调用方：{@code client/ArcClassVisuals} 在 {@code RenderLevelStageEvent.AFTER_PARTICLES} 阶段，
 * 对 {@code ArcVisualPacket.kind()==0}（healing_rift）先尝试 {@link #drawWorld}；
 * 返回 false（{@link #ENABLED}/{@link #USE_SHADER} 开关关闭、{@link RiftShaders#available()} 为 false）
 * 时继续走旧的 {@code SnowstormEffects} 粒子路径。光影下走 shader 还是回退由
 * {@link RiftShaders#ALLOW_UNDER_IRIS} 单独决定，本类不再另作判定。
 */
@EventBusSubscriber(modid = Destiny2Mod.MODID, value = Dist.CLIENT)
public final class HealingRiftRenderer {

    /** 总开关（编译期常量）：false 时治愈裂痕完全走旧粒子路径。 */
    public static final boolean ENABLED = false; // Authored skill substitute disabled; source research retained.

    /**
     * 运行期开关（{@code /d2rift shader <bool>}）：true = 自绘着色器，false = 回退旧粒子。
     * 与 {@link #ENABLED} 二者都为 true 且 {@link RiftShaders#available()} 才走 shader。
     */
    public static volatile boolean USE_SHADER = true;

    /**
     * 治愈裂痕半径（方块）。{@code ArcVisualPacket} 不带半径，所以直接取技能判定用的
     * {@code ArcAbilityRules.RIFT_RADIUS}（=3），保证“伤害/治疗判定范围”和“画出来的地面盘”永远同源。
     * 满扩张时：地面盘顶点外缘 = RIFT_RADIUS 格，fsh 外缘光环 ≈ 0.972×RIFT_RADIUS 格。
     * （参考实现 destiny2-mod 1.0.0 用的是 6 —— {@code healing_rift_ground.json} 的 Radius 默认值也是 6；
     * 本模组的裂痕半径确认为 3，视觉不能沿用 6，否则又差一倍。诊断见 {@link #probe()}。）
     */
    public static final float RIFT_RADIUS = (float)com.atlanticpho.destiny2mod.ability.ArcAbilityRules.RIFT_RADIUS;

    /** 半径扩张时长（tick）的<b>设计上限</b>：寿命够长（≥32 tick）时用它，否则按寿命压缩（见 {@link #expandWindowTicks(int)}）。 */
    private static final float EXPAND_TICKS = 16.0f;

    /**
     * fsh 外缘光环的中心径向系数，对应 {@code d2_healing_rift_ground.fsh} 的
     * {@code ringRadius = 0.972 + (ringNoise-0.5)*0.030}。
     * <b>只用于诊断/核对世界半径</b>（{@link #probe()}），画面真正生效的是 fsh 里那一行；
     * 改 fsh 的这一行必须同步改这里，否则核对数值会骗人。
     */
    private static final float GROUND_RING_RADIUS = 0.972f;
    /** 外缘光环的径向抖动半幅（fsh 里 {@code (ringNoise-0.5)*0.030} 的 ±0.015）。 */
    private static final float GROUND_RING_JITTER = 0.015f;
    /** 满半径日志的最小间隔（ns）：避免每帧刷屏，同时保证一次裂痕至少留一条证据。 */
    private static final long FULL_RADIUS_LOG_INTERVAL_NANOS = 5_000_000_000L;
    private static long lastFullRadiusLogNanos;

    private static final int DISK_SEGMENTS = 64;
    private static final int VORTEX_STRANDS = 12;
    private static final int VORTEX_SHELLS = 2;

    /** 地面圆盘抬离地面的高度（防 z-fighting）。 */
    private static final float GROUND_OFFSET = 0.01f;
    /** 单位圆边缘半径，留一点点余量避免浮点误差触发 fsh 的 radial > 1.0 discard。 */
    private static final float EDGE = 1.0f;

    private static final float TAU = (float) (Math.PI * 2.0);

    private static final float SCREEN_FADE_IN_PER_SECOND = 2.6f;
    private static final float SCREEN_FADE_OUT_PER_SECOND = 4.2f;
    /** 世界阶段超过该时长没再上报强度（例如暂停、切维度），屏幕雾视为目标 0。 */
    private static final long SCREEN_TARGET_TIMEOUT_MS = 250L;

    private static float screenTarget;
    private static long screenTargetAt;
    private static float screenStrength;
    private static float screenSeconds;
    private static long lastFrameNanos;

    private HealingRiftRenderer() {
    }

    // ------------------------------------------------------------------
    // 世界阶段：地面圆盘 + 竖直涡流
    // ------------------------------------------------------------------

    /**
     * 在已按“裂痕中心 - 相机”平移好的 pose 下绘制地面与涡流。
     *
     * @param pose          调用方已经 translate 到裂痕中心的位姿（世界阶段相机相对坐标）
     * @param buffers       沿用调用方的 MultiBufferSource（本实现不写入，保留是为了与旧路径同签名便于切换）
     * @param elapsedTicks  技能已存活 tick（含 partial）
     * @param expandTicks   扩张窗口（tick）：由调用方在<b>特效创建时</b>用 {@link #expandWindowTicks(int)}
     *                      算好后<b>冻结</b>传入。必须冻结而不是每次按当前寿命重算 —— 合并续期会让寿命变长，
     *                      重算会让窗口从 6 涨到 16，expand 在 age∈[旧窗口,新窗口) 期间回落（半径回缩帧）。
     * @param radius        目标半径（方块），满扩张时的世界半径
     * @param intensity     生命期淡入淡出系数 0..1（由 {@link #lifeIntensity} 计算）
     * @return true = 已用 shader 绘制，调用方应跳过旧粒子；false = 不可用，调用方回退
     */
    public static boolean drawWorld(PoseStack pose, MultiBufferSource buffers, float elapsedTicks,
                                    float expandTicks, float radius, float intensity) {
        if (!ENABLED || !USE_SHADER) {
            return false;
        }
        if (!Float.isFinite(elapsedTicks) || elapsedTicks < 0f) {
            return false;
        }
        // 环境（含光影）判定只此一处：完全交给 RiftShaders.available()，它内部按 ALLOW_UNDER_IRIS
        // 决定光影下走 shader 还是回退。这里曾经还额外判了一次 MeshShaders.isIrisShaderPackInUse()，
        // 那会让 ALLOW_UNDER_IRIS=true 在光影下形同虚设、永远回退旧粒子。
        if (!RiftShaders.available()) {
            return false;
        }
        ShaderInstance ground = RiftShaders.ground();
        ShaderInstance vortex = RiftShaders.vortex();
        if (ground == null || vortex == null) {
            return false;
        }
        float strength = Mth.clamp(intensity, 0f, 1f);
        if (strength <= 0.001f) {
            return false;
        }
        float expandWindow = Math.max(0.001f, expandTicks);
        float expand = Mth.clamp(elapsedTicks / expandWindow, 0f, 1f);
        expand = expand * expand * (3f - 2f * expand); // smoothstep
        float worldRadius = Math.max(0.05f, radius * expand);
        float seconds = elapsedTicks / 20f;
        if (expand >= 1f) {
            // 一次性（节流）证据：满扩张时地面环的真实世界半径，用于实测核对。
            logFullExpansion(worldRadius);
        }

        // 世界摆放（放到裂痕中心）交给 ModelViewMat，顶点上传的是“裂痕局部坐标”：
        // 地面是 XZ 平面单位圆、涡流以裂痕圆心为原点。这里把调用方 pose 乘进 RenderSystem 的
        // 模型视图矩阵栈——BufferUploader.drawWithShader 会把 ModelViewMat 覆盖成
        // RenderSystem.getModelViewMatrix()，所以只能改这个栈（与 LevelRenderer 渲染实体、
        // GameRenderer 渲染 GUI 完全同一套路），改 shader 的 uniform 是无效的。
        //
        // 反例（之前就是这样）：顶点先乘 pose 上传成“相机相对坐标”，vsh 的 groundPos = Position
        // 拿到的就是相机相对坐标，fsh 的 radial = length(groundPos.xz) 于是变成“离摄像机的水平距离”，
        // radial > 1.0 全部 discard —— 只剩玩家脚下约 1 格内的碎片，表现就是“光环跟着玩家走、
        // 走出半径就消失”。
        Matrix4fStack modelView = RenderSystem.getModelViewStack();
        modelView.pushMatrix();
        modelView.mul(pose.last().pose());
        RenderSystem.applyModelViewMatrix();
        try {
            // 地面圆盘：几何是单位圆，vsh 不乘 Radius（Radius 只管 fsh 噪声域），
            // 所以“真实半径”必须靠这里再右乘一个 (worldRadius,1,worldRadius) 缩放。
            // 右乘 = 在局部空间缩放，先缩单位圆再平移/旋转，位置不受影响；y 不缩放，抬升量保持 0.01 格。
            // 涡流的顶点本来就是按 radius 生成的世界坐标，所以下面画涡流前必须把这个缩放弹掉。
            modelView.pushMatrix();
            modelView.scale(worldRadius, 1f, worldRadius);
            RenderSystem.applyModelViewMatrix();
            try {
                drawGround(ground, worldRadius, seconds, strength);
            } finally {
                modelView.popMatrix();
                RenderSystem.applyModelViewMatrix();
            }
            drawVortex(vortex, worldRadius, seconds, strength);
        } finally {
            modelView.popMatrix();
            RenderSystem.applyModelViewMatrix();
        }
        return true;
    }

    /**
     * 半径扩张窗口（tick）：保证 expand 在特效寿命内真的能到 1.0。
     *
     * <p>治愈裂痕的特效包由服务端每 10 tick 重发一次、每包 duration = 12 tick
     * （{@code ArcClassAbilities} 里 {@code fx(p, riftStyle==0?0:1, s.rift, 12)}），
     * 而原来固定用 {@code EXPAND_TICKS=16} —— <b>12 &lt; 16，所以地面盘一辈子也走不到满半径</b>，
     * 最多到 smoothstep(12/16)=0.84（半径 2.53 格）。这里改成“最多占寿命的一半”，
     * 于是 12 tick 的包在 6 tick 就走满（后面 6 tick 以满半径显示并淡出），
     * 寿命 ≥32 tick 的调用方仍然用设计值 {@link #EXPAND_TICKS}（16 tick）。
     *
     * <p>调用方（{@code ArcClassVisuals}）在<b>特效创建时</b>调用一次并把结果冻结进特效对象，
     * 之后不再重算：治愈裂痕合并续期后寿命会从 12 涨到 240+，若每次都重算，
     * 窗口会 6→11→16 地涨，expand 在中间那几 tick 反而回落（半径回缩帧）。
     */
    public static float expandWindowTicks(int durationTicks) {
        float life = Mth.clamp((float) durationTicks, 1f, 1200f);
        return Mth.clamp(life * 0.5f, 2f, EXPAND_TICKS);
    }

    /** 满扩张时的一条证据日志（按 {@link #FULL_RADIUS_LOG_INTERVAL_NANOS} 节流，避免刷屏）。 */
    private static void logFullExpansion(float worldRadius) {
        long now = System.nanoTime();
        if (now - lastFullRadiusLogNanos < FULL_RADIUS_LOG_INTERVAL_NANOS) {
            return;
        }
        lastFullRadiusLogNanos = now;
        Destiny2Mod.LOGGER.info("[D2-rift] 满扩张 ground: Radius(uniform)={} 格；顶点外缘={} 格（直径 {}）；"
                + "fsh 外缘光环={} 格（直径 {}，抖动 {}~{}）",
            f3(worldRadius), f3(EDGE * worldRadius), f3(EDGE * worldRadius * 2f),
            f3(GROUND_RING_RADIUS * worldRadius), f3(GROUND_RING_RADIUS * worldRadius * 2f),
            f3((GROUND_RING_RADIUS - GROUND_RING_JITTER) * worldRadius),
            f3((GROUND_RING_RADIUS + GROUND_RING_JITTER) * worldRadius));
    }

    /** 满扩张（expand = 1）时的全套半径核对文本；{@code /d2rift probe} 会原样打印。 */
    public static String probe() {
        float edge = EDGE * RIFT_RADIUS;
        float ring = GROUND_RING_RADIUS * RIFT_RADIUS;
        float ringJitter = GROUND_RING_JITTER * RIFT_RADIUS;
        int lastShell = VORTEX_SHELLS - 1;
        float vortex = RIFT_RADIUS * (0.30f + 0.13f * lastShell + 0.20f - 0.05f * lastShell);
        return "[D2-rift] 半径核对（满扩张 expand=1，单位：格）："
            + "技能半径 RIFT_RADIUS=" + f3(RIFT_RADIUS)
            + "；地面盘顶点外缘=" + f3(edge) + "（直径 " + f3(edge * 2f) + "）"
            + "；fsh 外缘光环=" + f3(ring) + "（直径 " + f3(ring * 2f) + "，抖动 "
            + f3(ring - ringJitter) + "~" + f3(ring + ringJitter) + "）"
            + "；地面盘可见外缘(fsh interiorEdge 在 radial 0.94→1.0 淡出)=" + f3(edge)
            + "；涡流外缘=" + f3(vortex) + "（直径 " + f3(vortex * 2f) + "）"
            + "；扩张窗口：寿命 12 tick → " + f3(expandWindowTicks(12)) + " tick"
            + "，寿命 60 tick → " + f3(expandWindowTicks(60)) + " tick"
            + "，寿命 ≥32 tick → 设计值 " + f3(EXPAND_TICKS) + " tick"
            + "；几何缩放=" + (ENABLED ? "ModelViewMat(worldRadius,1,worldRadius) 已启用" : "关闭");
    }

    private static String f3(float value) {
        return String.format(java.util.Locale.ROOT, "%.3f", value);
    }

    private static void drawGround(ShaderInstance shader, float radius, float seconds, float strength) {
        RenderSystem.setShader(() -> shader);
        RenderSystem.setShaderColor(1f, 1f, 1f, 1f);
        setFloat(shader, "Time", seconds);
        setFloat(shader, "Intensity", strength);
        // fsh: worldPosition = localPosition * Radius（localPosition 是归一化的 -1..1），
        // 这里传的必须是“真实世界半径”，否则噪声域会和画面对不上。但请记住：
        // Radius <b>不会</b>放大几何（vsh 里根本没有 Radius），放大几何的是 drawWorld 里
        // 加在 ModelViewMat 上的 (radius,1,radius) 缩放 —— 两者必须同时存在、且取同一个值。
        setFloat(shader, "Radius", radius);

        beginEffectState();
        try {
            for (int layer = 0; layer < 2; layer++) {
                setFloat(shader, "Layer", layer);
                float alpha = layer == 0 ? 1f : 0.55f;
                BufferBuilder builder = Tesselator.getInstance()
                    .begin(VertexFormat.Mode.TRIANGLES, RiftShaders.GROUND_FORMAT);
                for (int segment = 0; segment < DISK_SEGMENTS; segment++) {
                    float a0 = segment * TAU / DISK_SEGMENTS;
                    float a1 = (segment + 1) * TAU / DISK_SEGMENTS;
                    // 局部坐标：圆心 + 单位圆上两点。几何<b>必须</b>保持单位圆（fsh 用 radial>1.0 discard
                    // 判定外缘、并把 local 当归一化坐标做噪声），真实半径由 drawWorld 的 ModelViewMat 缩放承载。
                    addGroundVertex(builder, 0f, 0f, alpha);
                    addGroundVertex(builder, Mth.cos(a0) * EDGE, Mth.sin(a0) * EDGE, alpha);
                    addGroundVertex(builder, Mth.cos(a1) * EDGE, Mth.sin(a1) * EDGE, alpha);
                }
                flush(builder);
            }
        } finally {
            endEffectState();
        }
    }

    private static void drawVortex(ShaderInstance shader, float radius, float seconds, float strength) {
        RenderSystem.setShader(() -> shader);
        RenderSystem.setShaderColor(1f, 1f, 1f, 1f);
        setFloat(shader, "Time", seconds);
        setFloat(shader, "Intensity", strength);

        beginEffectState();
        try {
            BufferBuilder builder = Tesselator.getInstance()
                .begin(VertexFormat.Mode.QUADS, RiftShaders.VORTEX_FORMAT);
            for (int shell = 0; shell < VORTEX_SHELLS; shell++) {
                float shellRadius = radius * (0.30f + 0.13f * shell);
                float halfWidth = radius * (0.20f - 0.05f * shell);
                float baseHeight = radius * (0.66f + 0.16f * shell);
                for (int strand = 0; strand < VORTEX_STRANDS; strand++) {
                    float angle = strand * TAU / VORTEX_STRANDS + shell * 0.21f;
                    float cos = Mth.cos(angle);
                    float sin = Mth.sin(angle);
                    float centreX = cos * shellRadius;
                    float centreZ = sin * shellRadius;
                    // 切向方向 = 圆柱壁；两根条带之间不封口，保留雾气感
                    float tangentX = -sin * halfWidth;
                    float tangentZ = cos * halfWidth;
                    float height = baseHeight * (0.82f + 0.18f * hash(strand, shell));
                    float shade = 0.72f + 0.28f * hash(strand * 31, shell * 17);
                    float baseY = 0.02f;
                    float topY = baseY + height;
                    // v=0 在顶、v=1 在底（fsh 的 height = 1 - uv.y 决定锥形收敛方向）
                    addVortexVertex(builder, centreX - tangentX, baseY, centreZ - tangentZ, 0f, 1f, shade);
                    addVortexVertex(builder, centreX + tangentX, baseY, centreZ + tangentZ, 1f, 1f, shade);
                    addVortexVertex(builder, centreX + tangentX, topY, centreZ + tangentZ, 1f, 0f, shade);
                    addVortexVertex(builder, centreX - tangentX, topY, centreZ - tangentZ, 0f, 0f, shade);
                }
            }
            flush(builder);
        } finally {
            endEffectState();
        }
    }

    private static void addGroundVertex(VertexConsumer out, float x, float z, float alpha) {
        // 裂痕局部坐标：XZ 平面的单位圆，y 抬 GROUND_OFFSET 防 z-fighting。
        // fsh 把 groundPos.xz 当归一化局部坐标（radial > 1.0 discard，worldPosition = local * Radius），
        // 所以这里给的就是单位圆坐标，绝不能乘 pose（否则 groundPos 变成相机相对坐标，见 drawWorld 注释）。
        // 地面格式是 Position + Color，两个元素都必须写全，否则 BufferBuilder 抛 Missing elements in vertex。
        out.addVertex(x, GROUND_OFFSET, z).setColor(1f, 1f, 1f, alpha);
    }

    private static void addVortexVertex(VertexConsumer out, float x, float y, float z, float u, float v, float shade) {
        // 裂痕局部坐标：以裂痕圆心为原点、y 向上。vortex 格式是 Position + UV0 + Color，三个元素都要写全。
        out.addVertex(x, y, z).setColor(shade, shade, shade, 1f).setUv(u, v);
    }

    private static void flush(BufferBuilder builder) {
        MeshData mesh = builder.build();
        if (mesh == null) {
            return;
        }
        // BufferUploader.drawWithShader 会取 RenderSystem.getShader()，并自行 setDefaultUniforms + apply，
        // 于是我们之前 setFloat 写入的自定义 uniform（Time/Intensity/Radius/Layer）会在这时一起上传。
        BufferUploader.drawWithShader(mesh);
    }

    private static void beginEffectState() {
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableCull();
        RenderSystem.enableDepthTest();
        RenderSystem.depthMask(false);
    }

    private static void endEffectState() {
        RenderSystem.depthMask(true);
        RenderSystem.enableCull();
        RenderSystem.disableBlend();
    }

    // ------------------------------------------------------------------
    // 屏幕阶段：全屏雾（RenderGuiEvent.Post）
    // ------------------------------------------------------------------

    /**
     * 世界阶段每帧调用一次：上报“玩家站在裂痕内”的强度 0..1（无裂痕传 0）。
     * 屏幕 pass 只在技能持续期间、且玩家确实在范围内时淡入。
     */
    public static void setScreenTarget(float strength) {
        screenTarget = Mth.clamp(Float.isFinite(strength) ? strength : 0f, 0f, 1f);
        screenTargetAt = System.currentTimeMillis();
    }

    /** 玩家到裂痕中心的距离 → 屏幕雾强度：{@code radius*0.55} 内满、{@code radius*1.15} 外为 0。 */
    public static float proximityStrength(float distance, float radius) {
        if (!Float.isFinite(distance)) {
            return 0f;
        }
        float inner = radius * 0.55f;
        float outer = radius * 1.15f;
        return Mth.clamp((outer - distance) / Math.max(0.001f, outer - inner), 0f, 1f);
    }

    /** 技能生命期强度：前 5 tick 淡入、最后 8 tick 淡出。 */
    public static float lifeIntensity(float elapsedTicks, int durationTicks) {
        if (!Float.isFinite(elapsedTicks) || elapsedTicks < 0f) {
            return 0f;
        }
        float fadeIn = Mth.clamp(elapsedTicks / 5f, 0f, 1f);
        float fadeOut = Mth.clamp((durationTicks - elapsedTicks) / 8f, 0f, 1f);
        return Math.min(fadeIn, fadeOut);
    }

    /**
     * 全屏雾 pass。挂载点选 {@code RenderGuiEvent.Post}：此时 RenderSystem 的投影矩阵是
     * {@code GameRenderer} 为 GUI 设置的 (0,0)-(guiWidth,guiHeight) 正交矩阵、modelview 是
     * {@code translation(0,0,-11000)}，所以按 GUI 缩放坐标写一个整屏四边形即可正确覆盖屏幕，
     * 且 screen.vsh 的 {@code uv0} 天然是 0..1。
     */
    @SubscribeEvent
    public static void onRenderGui(RenderGuiEvent.Post event) {
        long nowNanos = System.nanoTime();
        float deltaSeconds = lastFrameNanos == 0L ? 0f
            : Math.min(0.25f, (nowNanos - lastFrameNanos) / 1.0e9f);
        lastFrameNanos = nowNanos;
        screenSeconds += deltaSeconds;

        Minecraft minecraft = Minecraft.getInstance();
        if (!ENABLED || !USE_SHADER || minecraft.level == null || minecraft.player == null
            || minecraft.options.hideGui) {
            screenStrength = 0f;
            screenTarget = 0f;
            return;
        }

        float target = System.currentTimeMillis() - screenTargetAt > SCREEN_TARGET_TIMEOUT_MS ? 0f : screenTarget;
        float rate = target > screenStrength ? SCREEN_FADE_IN_PER_SECOND : SCREEN_FADE_OUT_PER_SECOND;
        float step = rate * deltaSeconds;
        if (Math.abs(target - screenStrength) <= step) {
            screenStrength = target;
        } else {
            screenStrength += Math.signum(target - screenStrength) * step;
        }
        if (screenStrength <= 0.001f) {
            screenStrength = 0f;
            return;
        }

        var window = minecraft.getWindow();
        float aspect = window.getHeight() > 0 ? (float) window.getWidth() / window.getHeight() : 16f / 9f;
        drawScreen(screenStrength, aspect);
    }

    /** 全屏四边形 pass（Strength / Time / Aspect）。一键关闭：{@link #USE_SHADER} / {@link #ENABLED}。 */
    public static void drawScreen(float strength, float aspect) {
        if (!ENABLED || !USE_SHADER || strength <= 0.001f) {
            return;
        }
        // 光影策略同样收敛到 RiftShaders.available() 一处，不再单独判 Iris。
        if (!RiftShaders.available()) {
            return;
        }
        ShaderInstance shader = RiftShaders.screen();
        if (shader == null) {
            return;
        }
        Minecraft minecraft = Minecraft.getInstance();
        float width = minecraft.getWindow().getGuiScaledWidth();
        float height = minecraft.getWindow().getGuiScaledHeight();
        if (width <= 0f || height <= 0f) {
            return;
        }

        RenderSystem.setShader(() -> shader);
        RenderSystem.setShaderColor(1f, 1f, 1f, 1f);
        setFloat(shader, "Strength", Mth.clamp(strength, 0f, 1f));
        setFloat(shader, "Time", screenSeconds);
        setFloat(shader, "Aspect", Float.isFinite(aspect) && aspect > 0f ? aspect : 1.7777778f);

        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableCull();
        RenderSystem.disableDepthTest();
        RenderSystem.depthMask(false);
        try {
            BufferBuilder builder = Tesselator.getInstance()
                .begin(VertexFormat.Mode.QUADS, RiftShaders.SCREEN_FORMAT);
            // 屏幕格式是 Position + UV0
            builder.addVertex(0f, 0f, 0f).setUv(0f, 0f);
            builder.addVertex(0f, height, 0f).setUv(0f, 1f);
            builder.addVertex(width, height, 0f).setUv(1f, 1f);
            builder.addVertex(width, 0f, 0f).setUv(1f, 0f);
            flush(builder);
        } finally {
            RenderSystem.depthMask(true);
            RenderSystem.enableDepthTest();
            RenderSystem.enableCull();
            RenderSystem.disableBlend();
        }
    }

    // ------------------------------------------------------------------
    // 开关与诊断
    // ------------------------------------------------------------------

    @SubscribeEvent
    public static void commands(RegisterClientCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("d2rift")
            .then(Commands.literal("shader")
                .then(Commands.argument("enabled", BoolArgumentType.bool()).executes(context -> {
                    USE_SHADER = BoolArgumentType.getBool(context, "enabled");
                    screenTarget = 0f;
                    screenStrength = 0f;
                    message(USE_SHADER
                        ? "[D2 裂痕] 已切到自绘着色器（地面/涡流/屏幕雾）。"
                        : "[D2 裂痕] 已回退旧粒子路径（SnowstormEffects）。");
                    return 1;
                })))
            .then(Commands.literal("probe").executes(context -> {
                message(probe());
                return 1;
            }))
            .then(Commands.literal("status").executes(context -> {
                message("[D2 裂痕] 生效=" + (ENABLED && USE_SHADER && RiftShaders.available())
                    + "；enabled=" + ENABLED + ", useShader=" + USE_SHADER
                    + ", " + RiftShaders.status()
                    + "；屏幕强度=" + String.format(java.util.Locale.ROOT, "%.3f", screenStrength)
                    + "；" + ArcClassVisuals.riftDiagnostics());
                return 1;
            })));
    }

    @SubscribeEvent
    public static void logout(ClientPlayerNetworkEvent.LoggingOut event) {
        screenStrength = 0f;
        screenTarget = 0f;
        lastFrameNanos = 0L;
    }

    private static void message(String text) {
        var player = Minecraft.getInstance().player;
        if (player != null) {
            player.displayClientMessage(Component.literal(text), false);
        }
    }

    /** 判空后写 uniform：shader 里没有该名字（例如被其它着色器包替换）时静默跳过。 */
    private static void setFloat(ShaderInstance shader, String name, float value) {
        Uniform uniform = shader.getUniform(name);
        if (uniform != null) {
            uniform.set(value);
        }
    }

    /** 顶点级确定性伪随机（0..1），用于让每根条带的宽度/亮度略有差异。 */
    private static float hash(int a, int b) {
        int h = a * 374761393 + b * 668265263;
        h = (h ^ (h >>> 13)) * 1274126177;
        h ^= h >>> 16;
        return (h & 0x7FFFFFFF) / (float) Integer.MAX_VALUE;
    }
}
