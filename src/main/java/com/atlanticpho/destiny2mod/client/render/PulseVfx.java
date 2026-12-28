package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import java.util.Random;
import com.atlanticpho.destiny2mod.ability.ArcAbilityRules;
import com.atlanticpho.destiny2mod.ability.ArcGrenadeFx;
import com.atlanticpho.destiny2mod.ability.PulseAppearance;
import com.mojang.blaze3d.platform.GlStateManager;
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
import com.mojang.brigadier.arguments.FloatArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import org.joml.Matrix4f;
import org.joml.Matrix4fStack;
import org.joml.Vector3f;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.RegisterClientCommandsEvent;
import net.neoforged.neoforge.client.event.RenderGuiEvent;

/**
 * “脉冲手雷”的自绘几何（不走 RenderType，直接手动批次 + 自定义 core shader）。照
 * {@link HealingRiftRenderer} 的约定实现，差别只在表现：脉冲是“球形爆闪 + 地面扩散环 + 放射电弧丝缕 + 屏幕微闪”。
 *
 * <h2>时序来源（重要：视觉节奏由技能规则驱动，本类不写死任何节奏数）</h2>
 * 每发的时机/半径/时长全部来自 {@link PulseAppearance}，而它只读 {@link ArcAbilityRules}：
 * <ul>
 *   <li>间隔 {@link ArcAbilityRules#PULSE_INTERVAL}、次数 {@link ArcAbilityRules#PULSE_COUNT}
 *       —— 与服务端 {@code ArcAbilities.grenade()} 里的 {@code pulseDue(g.pulseAge)} 同一组数；</li>
 *   <li><b>半径 {@link ArcAbilityRules#PULSE_RADIUS}</b> —— 与服务端 {@code ArcAbilities.pulse()}
 *       的伤害判定半径是<b>同一个常量</b>，所以“画出来的地面环外缘”永远等于“真正打得到的范围”；</li>
 *   <li>单发爆闪 {@link ArcAbilityRules#PULSE_FLASH_TICKS}、地面环扩张 {@link ArcAbilityRules#PULSE_RING_TICKS}。</li>
 * </ul>
 *
 * <h2>坐标系 / 半径（务必保持，来自裂痕踩过的坑）</h2>
 * 顶点一律是**单位圆（地面）/ 单位球（核心）**的局部坐标，摆放与半径只由
 * {@code RenderSystem.getModelViewStack()} 承载：{@code mul(pose) → scale(r,1,r)} / {@code scale(r,r,r)}
 * → {@code applyModelViewMatrix()}。原因：{@code BufferUploader.drawWithShader} 会把 {@code ModelViewMat}
 * 覆盖成 {@code RenderSystem.getModelViewMatrix()}，所以只能改矩阵栈；而 vsh 里根本没有放大几何的 uniform，
 * 想靠 {@code setFloat(shader,"Radius",...)} 放大几何是徒劳的（裂痕曾因此半径只有 1/3）。
 *
 * <h2>混合</h2>
 * 三层全部用<b>加性混合</b>（{@code SRC_ALPHA / ONE}）：参考视频里爆闪有明显的高光溢出（Bloom），
 * 加性叠加才做得出来。fsh 输出的 alpha 就是“加多少”，所以数值都取得偏小。
 */
@EventBusSubscriber(modid = Destiny2Mod.MODID, value = Dist.CLIENT)
public final class PulseVfx {

    /** 总开关（编译期常量）：false 时脉冲完全走旧粒子路径。 */
    public static final boolean ENABLED = false; // Authored skill substitute disabled; source research retained.

    /**
     * 运行期开关（{@code /d2pulse shader <bool>}）：true = 自绘着色器，false = 回退旧粒子。
     * 与 {@link #ENABLED} 二者都为 true 且 {@link PulseShaders#available()} 才走 shader。
     */
    public static volatile boolean USE_SHADER = true;

    /**
     * 脉冲视觉半径（格）——<b>直接取技能判定用的 {@link ArcAbilityRules#PULSE_RADIUS}（=3）</b>，
     * 保证“地面环外缘”和“伤害/致盲判定范围”永远同源。禁止在这里再写一个数。
     */
    public static final float PULSE_RADIUS = (float) ArcAbilityRules.PULSE_RADIUS;

    /**
     * 核心球半径系数：{@code PULSE_RADIUS * (CORE_BASE + CORE_FLASH*flash)}（静息 → 爆闪时胀大）。
     * 参考录像逐帧量出来的爆心亮团约 1.2–2 格直径（PULSE_RADIUS = 3 格），所以基准 0.42、爆闪胀到 ~0.60。
     */
    private static final float CORE_BASE = 0.42f;
    private static final float CORE_FLASH = 0.18f;

    // ------------------------------------------------------------------
    // D2 脉冲手雷的标志性元素：从核心向外/向上打出去的蓝色电弧
    // （几何是"面向相机的细带"，见 drawBolts；参考帧里同时可见 6~14 条）
    // ------------------------------------------------------------------
    /**
     * 电弧条数 / 分段 / 长度 / 抖动 —— 2026-09-17 按 <b>2K 全分辨率逐帧</b>重定：
     * 实测脉冲瞬间是"一簇又长又直、朝四面八方射出的电丝（星芒）+ 白热核"，
     * 不是短而弯的枝状弧。所以：条数翻倍、长度加长、**抖动大幅调小**（要"直"）、
     * 分段减到 6（直线不需要多段），宽度收细（细丝）。
     */
    private static final int BOLT_COUNT = 44;
    private static final int BOLT_SEGMENTS = 6;
    /** 弧长范围（单位 = PULSE_RADIUS）。 */
    private static final float BOLT_LEN_MIN = 0.55f, BOLT_LEN_MAX = 1.55f;
    /** 主弧分叉的概率（分叉 1~2 根）。 */
    private static final float BOLT_FORK_CHANCE = 0.55f;
    /** 弧的半宽系数（单位 = PULSE_RADIUS）：实测是细丝。 */
    private static final float BOLT_WIDTH = 0.022f;
    /** 侧向抖动幅度系数：0.16 → 0.055（实测电丝很直）。 */
    private static final float BOLT_JITTER = 0.055f;
    /** 电丝"往外膨胀"的幅度：脉冲越往后（arcFlash 越小）丝越长 = 尖端继续外推。 */
    private static final float BOLT_GROW_NEAR = 0.85f, BOLT_GROW_FAR = 1.75f;
    /** 脉冲后期电丝的俯仰压扁系数（1 = 全向，越小越贴地）。实测后期变成贴地扇。 */
    private static final float BOLT_FLAT_FAR = 0.45f;
    /** 电弧起点高度（局部单位，与核心球心同高）。 */
    private static final float BOLT_ORIGIN_Y = 0.05f;
    /** 核心球的抬升高度（格）：手雷本体在地面上，核心球略高一点，爆闪时再抬一点（“轻微跳动”）。 */
    private static final float CORE_LIFT = 0.12f;

    /** 地面圆盘抬离地面（防 z-fighting）。 */
    private static final float GROUND_OFFSET = 0.01f;

    /** 单位球网格精度：环数 × 经线数（爆闪是体感光斑，不需要更密）。 */
    private static final int CORE_RINGS = 16;
    private static final int CORE_SEGMENTS = 24;
    /** 地面单位圆的分段数。 */
    private static final int GROUND_SEGMENTS = 64;

    private static final float TAU = (float) (Math.PI * 2.0);

    /**
     * D2 原版特效贴图（用 {@code tools/d2_texture_finder.py install} 抠出来，只做"白遮罩 + alpha=亮度"
     * 的格式转换，图案逐像素未改）。
     *
     * <p><b>贴图用法表</b>（每条的"形状"都由 {@code build/tex_usage_probe.py} 实测得出，
     * 槽位/采样器约定对照 D2 材质文件 {@code E:\D2RIPPER\...\Materials\*.json}）：
     * <ul>
     *   <li>{@code d2_pulse_streak} = 880559869 <b>contrail_electric</b>（128×16）<br>
     *       实测：亮带沿 <b>U</b> 走向（水平相邻差 4.29 ≪ 垂直相邻差 17.50）；<b>V 方向无缝</b>
     *       （上下接缝差 0.003）；两端<b>无</b>锥度；不透明黑底。<br>
     *       用法：① 电弧层 ribbon —— U 沿弧长（滚动 = 电流流动），V 平铺 2~3 次 = 多股细丝，
     *       锥度由 shader 补；② 核心层球壳 —— 贴到球面坐标（u = 纬度 → 丝缕沿经线，
     *       v = 经度 × 8 → 绕球 8 股）。</li>
     *   <li>{@code d2_pulse_arc} = 3511312029 <b>electricity_noise</b>（128×128）<br>
     *       实测：各向同性噪声（水平/垂直结构强度 6.26/6.45，<b>无方向性</b>）、双向近无缝。<br>
     *       用法：只做地面层的碎纹/颗粒调制（两层反向漂移）；<b>不能</b>用来拉丝缕——方向性不够，
     *       沿长度滚只会得到"云雾"。</li>
     *   <li>{@code d2_pulse_glow} = 3107841013 <b>vfx_gradient_radial_a</b>（径向渐变）<br>
     *       用法：核心层中心柔光，按 {@code impact}（视射线到球心的归一化距离）取径向剖面。</li>
     *   <li>{@code d2_pulse_ground} = 1442532712 <b>energy_ring</b><br>
     *       用法：地面层地裂环，按 {@code radial} 取径向剖面（内圈碎纹 + 外缘亮边）。</li>
     * </ul>
     */
    private static final ResourceLocation TEX_ARC =
        ResourceLocation.fromNamespaceAndPath("destiny2mod", "textures/effect/d2_pulse_arc.png");
    /** D2 {@code 880559869 contrail_electric}：电弧/拖尾专用条纹贴图（用法见上表）。 */
    private static final ResourceLocation TEX_STREAK =
        ResourceLocation.fromNamespaceAndPath("destiny2mod", "textures/effect/d2_pulse_streak.png");
    private static final ResourceLocation TEX_GLOW =
        ResourceLocation.fromNamespaceAndPath("destiny2mod", "textures/effect/d2_pulse_glow.png");
    private static final ResourceLocation TEX_GROUND =
        ResourceLocation.fromNamespaceAndPath("destiny2mod", "textures/effect/d2_pulse_ground.png");

    // 屏幕闪光包络（每次脉冲的“微闪”，按到爆点的距离衰减；短暂、不常亮）
    private static final float SCREEN_FADE_IN_PER_SECOND = 14f;
    private static final float SCREEN_FADE_OUT_PER_SECOND = 7f;
    /** 世界阶段超过该时长没再上报强度（暂停 / 切维度），屏幕闪视为目标 0。 */
    private static final long SCREEN_TARGET_TIMEOUT_MS = 250L;

    private static float screenTarget;
    private static long screenTargetAt;
    private static float screenStrength;
    private static float screenSeconds;
    private static long lastFrameNanos;
    /** 帧内累积（同一渲染帧里多颗脉冲取最大值），用 2ms 时间桶近似“这一帧”。 */
    private static long screenFrameBucket = Long.MIN_VALUE;
    private static float screenFramePeak;

    // 运行期调参倍率（/d2pulse set <key> <value>），只影响画面，零副作用。
    public static volatile float FLASH_SCALE = 1f;
    /** 冲击波环（半球轮廓环）强度倍率；与地面环共用时序，只是弱一档。 */
    private static final float SHOCK_SCALE = 0.55f;
    /** 地面电浆层强度倍率（铺满判定半径的等离子盘）。 */
    private static final float PLASMA_SCALE = 0.85f;

    /**
     * 本体强度曲线的峰值补偿：{@link ArcGrenadeFx#layerIntensity} 是"归一化到 0..1 的本体曲线"，
     * 本体实际亮度是超白的（加性混合叠加），这里补回一点峰值让观感对上（可被 {@code /d2pulse set} 调）。
     */
    private static final float D2_PEAK = 1.7f;

    /**
     * 球内**弦弧**条数：本体脉冲是一整球噼啪的电丝（109 个粒子节点持续 1.5~2.0s），
     * 而不是一次性星芒 —— 所以除"从核心射出的射线弧"外，再在球面之间连一批弦弧把球体填满。
     */
    private static final int CHORD_COUNT = 30;

    /**
     * 持续电球层（本体 1.50/1.65/2.00s 的长层）的丝数：比爆发层更密、更暗，
     * 这样整套技能的寿命里球体一直在（本体长层跨脉冲重叠）。
     */
    private static final int FIELD_RAYS = 22, FIELD_CHORDS = 56;
    /** 持续层亮度倍率（比爆发层暗，靠"数量"取胜）。 */
    private static final float FIELD_SCALE = 0.42f;
    /** 弦弧端点所在球壳半径（单位 = PULSE_RADIUS）：略小于 1，让弧贴着球面内侧走。 */
    private static final float CHORD_RADIUS = 0.92f;
    /**
     * 弧根/弧尖颜色（线性值）——默认是本体 LUT 行14：根部白热 → 尖端亮青蓝。
     * 火花层会临时改成本体火花色 {@code #F0F010}（见 {@link #drawSparks}），画完立刻恢复。
     */
    private static float rampRootR = 1.00f, rampRootG = 1.00f, rampRootB = 1.00f;
    private static float rampTipR = 0.191f, rampTipG = 0.376f, rampTipB = 0.584f;

    /** 设置弧的根/尖颜色（{@link #resetRamp} 恢复本体蓝）。 */
    private static void setRamp(float rr, float rg, float rb, float tr, float tg, float tb) {
        rampRootR = rr; rampRootG = rg; rampRootB = rb;
        rampTipR = tr; rampTipG = tg; rampTipB = tb;
    }

    /** 回到本体 LUT 行14 的蓝白配色。 */
    private static void resetRamp() {
        setRamp(1.00f, 1.00f, 1.00f, 0.191f, 0.376f, 0.584f);
    }
    /**
     * 球壳竖直压扁系数。
     *
     * <p><b>注意</b>：这个 0.52 是"常驻竖直柱"那次误判一起带来的，2026-09-17 用户明确说明
     * ——脉冲本身是"从中心点往外膨胀的<b>电弧球形</b>"，不是扁的。所以这里先回到 1.0（正球），
     * 等 2K 全分辨率逐帧看完再定（不要再凭低分辨率缩略图下结论）。
     */
    private static final float CROWN_SQUASH = 1.0f;
    public static volatile float GROUND_SCALE = 1f;
    public static volatile float CORE_SCALE = 1f;
    public static volatile float SCREEN_SCALE = 1f;

    /**
     * 脉冲期间是否画手雷本体（{@code PulseGrenadeModel}）。
     *
     * <p><b>默认 false</b>：D2 里这颗手雷起爆后<b>看不到本体，只有光</b>（用户 2026-09-17 明确确认）。
     * {@code /d2pulse body true} 可以把它打开用于调试（本体随爆闪轻微跳动）。
     */
    public static volatile boolean DRAW_BODY = false;

    private PulseVfx() {
    }

    /** 本体跳动量（格）：每发爆闪把本体顶起一点点，爆闪熄灭后落回。 */
    public static float bodyLift(float ageTicks) {
        if (!Float.isFinite(ageTicks) || ageTicks < 0f) {
            return 0f;
        }
        return 0.055f * Math.max(0f, PulseAppearance.flashFade(ageTicks));
    }

    // ------------------------------------------------------------------
    // 世界阶段：地面扩散环 + 球形爆闪核心
    // ------------------------------------------------------------------

    /**
     * 绘制一发脉冲的完整世界表现（地面环 + 核心球）。调用方已经把 pose 平移到“手雷位置 - 相机”。
     *
     * @param pose              相机相对位姿（只做了 translate(origin - camera)）
     * @param ageTicks          技能已存活 tick（含 partial）——节奏全部由它经 {@link PulseAppearance} 派生
     * @param seed              稳定随机种子（实体 id），让每颗手雷的电弧丝缕不一样
     * @param distanceToCamera  手雷到摄像机的距离（格），只用于屏幕闪的距离衰减
     * @return true = 已用自绘 shader 画完，调用方必须跳过旧的 {@code SnowstormEffects} 路径；
     *         false = 环境不可用（未注册成功 / 光影下回退 / 开关关闭），调用方继续走旧路径
     */
    public static boolean drawPulse(PoseStack pose, float ageTicks, long seed, double distanceToCamera) {
        if (!ENABLED || !USE_SHADER) {
            return false;
        }
        if (!Float.isFinite(ageTicks) || !PulseAppearance.alive(ageTicks)) {
            return false;
        }
        // 环境（含光影）判定只此一处，完全交给 PulseShaders.available()（内部按 ALLOW_UNDER_IRIS 决定）。
        if (!PulseShaders.available()) {
            return false;
        }
        ShaderInstance core = PulseShaders.core();
        ShaderInstance ground = PulseShaders.ground();
        ShaderInstance bolt = PulseShaders.bolt();
        if (core == null || ground == null || bolt == null) {
            return false;
        }

        int index = PulseAppearance.index(ageTicks);
        // ===== 时序改为**本体实测值**（Destiny 2 提取，见 ArcGrenadeFx）=====
        // 关键：**不要把 2.11s 按比例压缩**（那会把 0.25s 的电弧层压成 0.7 tick＝35ms，肉眼看不到）。
        // 正确做法与本体一致：每发脉冲各起一次"本体图"，各层**按本体自己的 tick 时长**存活，
        // 超过脉冲间隔的（地面环 17t、打底 40t）截到间隔长度；长层自然跨脉冲重叠 —— D2 就是这样
        // 形成"持续噼啪的电球"的。
        float phase = PulseAppearance.phase(ageTicks);
        int interval = ArcAbilityRules.PULSE_INTERVAL;
        float d2k = ArcGrenadeFx.K_DEFAULT;
        float coreFlash = ArcGrenadeFx.layerIntensity(phase,
            Math.min(ArcGrenadeFx.LAYER_CORE_TICKS, interval), 0, d2k)
            * FLASH_SCALE * CORE_SCALE * D2_PEAK;
        float arcFlash = ArcGrenadeFx.layerIntensity(phase,
            Math.min(ArcGrenadeFx.LAYER_ARC_TICKS, interval), 1, d2k)
            * FLASH_SCALE * D2_PEAK;
        float groundFlash = ArcGrenadeFx.layerIntensity(phase,
            Math.min(ArcGrenadeFx.LAYER_SCREEN_TICKS, interval), 2, d2k)
            * FLASH_SCALE * GROUND_SCALE;
        float sparkFlash = ArcGrenadeFx.layerIntensity(phase,
            Math.min(ArcGrenadeFx.LAYER_BURST_TICKS, interval), 1, d2k)
            * FLASH_SCALE * D2_PEAK;
        float shockFlash = ArcGrenadeFx.layerIntensity(phase,
            Math.min(ArcGrenadeFx.LAYER_SCREEN_TICKS, interval), 1, d2k)
            * SHOCK_SCALE * FLASH_SCALE;
        float plasmaFlash = groundFlash * PLASMA_SCALE;
        // 本体没有"平滑球壳"这一层（那层壳的观感来自旧实现的 shell 项，已按 D2 去掉）。
        float shellFlash = 0f;
        float flash = arcFlash;                                  // 屏幕微闪跟随电弧层
        float decal = PulseAppearance.decalFade(ageTicks);       // 残留贴花：整段生命期，不按单发复位
        float glow = PulseAppearance.afterglow(ageTicks);
        float expand = PulseAppearance.ringExpand(ageTicks);
        float seconds = ageTicks / 20f;
        float seedPhase = seedPhase(seed, index);
        float burst = index == 0 ? 1f : 0f;   // 落地那一次（第一发）：额外叠一圈地裂环

        // 屏幕微闪：强度 = 本发爆闪 × 到爆点的距离衰减（唯一的“距离 → 屏幕强度”判定）
        reportScreen(flash * SCREEN_SCALE * proximity(distanceToCamera));

        float coreFlashClamped = Math.min(Math.max(coreFlash, 0f), 1.6f);
        float coreRadius = PULSE_RADIUS * (CORE_BASE + CORE_FLASH * coreFlashClamped);

        // 摆放 / 半径全部压在 ModelViewMat 上（顶点保持单位圆 / 单位球）。
        Matrix4fStack modelView = RenderSystem.getModelViewStack();
        modelView.pushMatrix();
        modelView.mul(pose.last().pose());
        RenderSystem.applyModelViewMatrix();
        try {
            // 地面环：单位圆 → 右乘 (PULSE_RADIUS, 1, PULSE_RADIUS)。Y 不缩放，抬升量保持 GROUND_OFFSET。
            modelView.pushMatrix();
            modelView.scale(PULSE_RADIUS, 1f, PULSE_RADIUS);
            RenderSystem.applyModelViewMatrix();
            try {
                drawGround(ground, seconds, groundFlash, glow, expand, burst, seedPhase, plasmaFlash);
                // 地面残留层（decal）：半径已铺满 + 整段生命期缓慢淡出，并留一点点电浆余辉（"爆炸痕迹"）。
                if (decal > 0.01f) {
                    drawGround(ground, seconds + 3.1f, decal * 0.55f, 0f, 1f, 0f, seedPhase + 0.37f,
                        decal * 0.35f);
                }
                // 电弧层和地面共用"1 单位 = PULSE_RADIUS"的局部坐标；相机位置要在同一坐标系里算，
                // 才能让细带朝向相机（见 drawBolts）。
                // ① 持续电球层：本体时间轴里 1.50/1.65/2.00s 的长层（节点最多）—— 按脉冲间隔铺满，
                //    暗一档、丝更密，保证"球一直在"（本体就是长层跨脉冲重叠成持续噼啪的球）。
                float fieldFlash = ArcGrenadeFx.layerIntensity(phase, interval, 2, d2k)
                    * FLASH_SCALE * FIELD_SCALE;
                if (fieldFlash > 0.02f) {
                    drawBolts(bolt, seconds, fieldFlash, glow, seedPhase + 0.5f, new Matrix4f(modelView),
                        FIELD_RAYS, FIELD_CHORDS);
                }
                // ② 爆发层：本体 0.25s 那条最亮的电弧层（每发脉冲"噼"一下）
                drawBolts(bolt, seconds, arcFlash, glow, seedPhase, new Matrix4f(modelView));
                // 碎屑火星层：更短更碎的电丝，独立时序（比电弧先消失）
                if (sparkFlash > 0.02f) {
                    drawSparks(bolt, seconds, sparkFlash, seedPhase + 0.61f, new Matrix4f(modelView));
                }
            } finally {
                modelView.popMatrix();
                RenderSystem.applyModelViewMatrix();
            }
            // 核心球：单位球 → 抬升 + 缩放。**竖直方向压扁**（CROWN_SQUASH）——
            // 参考录像逐帧实测（2026-09-17：60fps 连拍 37 帧）：D2 每次脉冲的主体是
            // "向外水平铺开的丝冠"（宽而扁），不是半球/球壳；白核只是中间一个小热点。
            modelView.pushMatrix();
            modelView.translate(0f, CORE_LIFT * (0.55f + 0.45f * coreFlashClamped), 0f);
            modelView.scale(coreRadius, coreRadius * CROWN_SQUASH, coreRadius);
            RenderSystem.applyModelViewMatrix();
            try {
                drawCore(core, seconds, coreFlashClamped, shellFlash, 0f, glow, seedPhase);
            } finally {
                modelView.popMatrix();
                RenderSystem.applyModelViewMatrix();
            }
            // 冲击波层：同一个 shader，但几何缩放到"扩张前缘"半径、只点亮轮廓环（Ring）——
            // 球的轮廓就是那圈向外推的冲击波。与地面环同步扩张（D2 是两者同时发生）。
            if (shockFlash > 0.02f) {
                float shockFront = 0.35f + 0.65f * expand;
                modelView.pushMatrix();
                modelView.translate(0f, CORE_LIFT * 0.45f, 0f);
                modelView.scale(PULSE_RADIUS * shockFront, PULSE_RADIUS * shockFront, PULSE_RADIUS * shockFront);
                RenderSystem.applyModelViewMatrix();
                try {
                    drawCore(core, seconds, 0f, 0f, shockFlash, 0f, seedPhase + 0.23f);
                } finally {
                    modelView.popMatrix();
                    RenderSystem.applyModelViewMatrix();
                }
            }
        } finally {
            modelView.popMatrix();
            RenderSystem.applyModelViewMatrix();
        }
        return true;
    }

    /** 每颗手雷每一发的稳定随机相位 0..1（同一种子每次渲染一致，电弧才不会逐帧乱跳）。 */
    private static float seedPhase(long seed, int index) {
        double mixed = (seed * 0.6180339887 + index * 0.317) % 1.0;
        return (float) (mixed < 0 ? mixed + 1.0 : mixed);
    }

    /**
     * 到爆点的距离 → 屏幕闪强度：{@code PULSE_RADIUS} 内满、{@code PULSE_RADIUS*2} 外为 0。
     * 与 {@link HealingRiftRenderer#proximityStrength} 同一形状，但内圈取技能半径本身。
     */
    public static float proximity(double distance) {
        if (!Double.isFinite(distance)) {
            return 0f;
        }
        float inner = PULSE_RADIUS;
        float outer = PULSE_RADIUS * 2f;
        return Mth.clamp((float) ((outer - distance) / (outer - inner)), 0f, 1f);
    }

    private static void drawGround(ShaderInstance shader, float seconds, float flash, float glow,
                                   float expand, float burst, float seed, float plasma) {
        RenderSystem.setShader(() -> shader);
        RenderSystem.setShaderColor(1f, 1f, 1f, 1f);
        // D2 原版贴图：Sampler0 = electricity_noise（颗粒调制），Sampler1 = energy_ring（地裂环剖面），
        // Sampler2 = contrail_electric（放射丝缕的形状：u=径向，v=角度×20）
        RenderSystem.setShaderTexture(0, TEX_ARC);
        RenderSystem.setShaderTexture(1, TEX_GROUND);
        RenderSystem.setShaderTexture(2, TEX_STREAK);
        setFloat(shader, "Time", seconds);
        setFloat(shader, "Flash", flash);
        setFloat(shader, "Glow", glow);
        setFloat(shader, "Plasma", plasma);
        setFloat(shader, "Expand", expand);
        // Radius 只影响 fsh 的噪声域（世界尺度），<b>不会</b>放大几何；放大几何的是上面的 ModelViewMat 缩放。
        setFloat(shader, "Radius", PULSE_RADIUS);
        setFloat(shader, "Burst", burst);
        setFloat(shader, "Seed", seed);

        beginEffectState();
        try {
            BufferBuilder builder = Tesselator.getInstance()
                .begin(VertexFormat.Mode.TRIANGLES, PulseShaders.GROUND_FORMAT);
            for (int segment = 0; segment < GROUND_SEGMENTS; segment++) {
                float a0 = segment * TAU / GROUND_SEGMENTS;
                float a1 = (segment + 1) * TAU / GROUND_SEGMENTS;
                // 局部坐标：圆心 + 单位圆上两点（fsh 用 radial > 1.0 discard，并把 local 当归一化坐标）。
                addGroundVertex(builder, 0f, 0f);
                addGroundVertex(builder, Mth.cos(a0), Mth.sin(a0));
                addGroundVertex(builder, Mth.cos(a1), Mth.sin(a1));
            }
            flush(builder);
        } finally {
            endEffectState();
        }
    }

    private static void drawCore(ShaderInstance shader, float seconds, float flash, float shell,
                                 float ringGlow, float glow, float seed) {
        RenderSystem.setShader(() -> shader);
        RenderSystem.setShaderColor(1f, 1f, 1f, 1f);
        // D2 原版贴图：Sampler0 = contrail_electric（球面坐标 → 经线丝缕），
        // Sampler1 = vfx_gradient_radial_a（中心柔光剖面）
        RenderSystem.setShaderTexture(0, TEX_STREAK);
        RenderSystem.setShaderTexture(1, TEX_GLOW);
        setFloat(shader, "Time", seconds);
        setFloat(shader, "Flash", flash);
        setFloat(shader, "Shell", shell);
        setFloat(shader, "Ring", ringGlow);
        setFloat(shader, "Glow", glow);
        setFloat(shader, "Seed", seed);

        beginEffectState();
        try {
            BufferBuilder builder = Tesselator.getInstance()
                .begin(VertexFormat.Mode.TRIANGLES, PulseShaders.CORE_FORMAT);
            for (int ring = 0; ring < CORE_RINGS; ring++) {
                float phi0 = (float) (ring * Math.PI / CORE_RINGS);
                float phi1 = (float) ((ring + 1) * Math.PI / CORE_RINGS);
                for (int segment = 0; segment < CORE_SEGMENTS; segment++) {
                    float th0 = segment * TAU / CORE_SEGMENTS;
                    float th1 = (segment + 1) * TAU / CORE_SEGMENTS;
                    addSphereVertex(builder, phi0, th0);
                    addSphereVertex(builder, phi1, th0);
                    addSphereVertex(builder, phi1, th1);
                    addSphereVertex(builder, phi0, th0);
                    addSphereVertex(builder, phi1, th1);
                    addSphereVertex(builder, phi0, th1);
                }
            }
            flush(builder);
        } finally {
            endEffectState();
        }
    }

    /**
     * 电弧层：D2 脉冲手雷最标志性的视觉 —— 从爆心向外/向上打出的蓝色电弧。
     *
     * <p>几何做法：每条弧是一串三角形组成的**面向相机的细带**（u = 沿弧长度 0..1，v = 横向 0..1）；
     * 路径 = 方向 × 长度 × t + 侧向抖动，抖动相位每 0.1 秒换一档（{@code tq}）——
     * 电弧会快速闪动，但不会逐帧乱跳（和参考录像的观感一致）。
     *
     * @param localToView 当前"局部 → 视图"矩阵（已含 PULSE_RADIUS 缩放）。用它把相机位置换算到局部坐标，
     *                    侧向向量取 cross(弧方向, 视线)，细带才会始终正对相机。
     */
    private static void drawBolts(ShaderInstance shader, float seconds, float flash, float glow,
                                  float seed, Matrix4f localToView) {
        drawBolts(shader, seconds, flash, glow, seed, localToView, BOLT_COUNT, CHORD_COUNT);
    }

    /**
     * 电弧层（可分层调用）：
     * <ul>
     *   <li><b>爆发层</b>（0.25s，本体最短最亮那层）：{@link #BOLT_COUNT} 条放射弧 + {@link #CHORD_COUNT} 条弦弧</li>
     *   <li><b>持续层</b>（本体 1.50/1.65/2.00s 的长层，跨脉冲重叠）：更密、更暗，让球在整个寿命里都在</li>
     * </ul>
     */
    private static void drawBolts(ShaderInstance shader, float seconds, float flash, float glow,
                                  float seed, Matrix4f localToView, int rays, int chords) {
        RenderSystem.setShader(() -> shader);
        RenderSystem.setShaderColor(1f, 1f, 1f, 1f);
        // 电弧层用 D2 contrail_electric 而不是 electricity_noise：
        // ribbon 的 u 沿弧长、v 横向，正好对齐这张贴图"亮带沿 U、V 可平铺"的形状。
        RenderSystem.setShaderTexture(0, TEX_STREAK);
        setFloat(shader, "Time", seconds);
        setFloat(shader, "Flash", flash);
        setFloat(shader, "Glow", glow);
        setFloat(shader, "Seed", seed);

        Vector3f camLocal = localToView.invert(new Matrix4f()).transformPosition(new Vector3f(0f, 0f, 0f));
        // 14Hz 重掷抖动相位：参考录像实测相邻帧电弧掩膜 IoU≈0（每 0.1s 完全重掷），
        // 所以这里的刷新率必须高于录像帧率；同时不是逐帧乱跳（人眼看到的是"抖动"而不是噪点）。
        long tq = (long) (seconds * 14f);

        beginEffectState();
        try {
            BufferBuilder builder = Tesselator.getInstance()
                .begin(VertexFormat.Mode.TRIANGLES, PulseShaders.CORE_FORMAT);
            long base = (long) (seed * 4096f) * 733L + 11L;
            // 膨胀：脉冲刚起时丝短、随着脉冲衰减丝继续往外推（尖端外扩）= "从中心点往外膨胀的电弧球形"
            float norm = Mth.clamp(flash, 0f, 1.6f) / 1.6f;
            float lenScale = BOLT_GROW_FAR - (BOLT_GROW_FAR - BOLT_GROW_NEAR) * norm;
            // 压扁：脉冲越往后越贴地（实测：峰值是全向星芒，0.15s 后变成贴地扇）
            float flatness = BOLT_FLAT_FAR + (1f - BOLT_FLAT_FAR) * norm;
            for (int i = 0; i < rays; i++) {
                addBolt(builder, base + i * 7919L, i, tq, camLocal, lenScale, flatness);
            }
            // 球内弦弧：两端都落在球面上，把"球体内部"填满电丝 —— 本体那种"一球电弧"的观感靠这一批。
            for (int i = 0; i < chords; i++) {
                addChord(builder, base + 500000L + i * 6151L, i, tq, camLocal, lenScale);
            }
            flush(builder);
        } finally {
            endEffectState();
        }
    }

    /**
     * 投掷飞行轨迹层：参考录像里手雷在空中飞的时候，身后拖着一条<b>蓝白电弧轨迹</b>（不是粒子尾迹）。
     *
     * <p>做法：用同一条电弧细带管线，沿速度反方向铺一条 ribbon（起点在身后 len 处、终点在手雷处），
     * 所以它天然跟着手雷动；抖动频率给低（1.6/3.4）让它像"拖尾"而不是"电弧"。
     *
     * @param camLocal 相机相对手雷的位置（局部坐标，用于让细带正对相机）
     */
    public static void drawFlightTrail(PoseStack pose, Vector3f camLocal, double vx, double vy, double vz,
                                       float timeSeconds, long seed) {
        if (!ENABLED || !USE_SHADER || !PulseShaders.available()) {
            return;
        }
        ShaderInstance bolt = PulseShaders.bolt();
        if (bolt == null) {
            return;
        }
        double speed = Math.sqrt(vx * vx + vy * vy + vz * vz);
        if (speed < 2.0e-2) {
            return;                                   // 慢到几乎没动就不画（避免出手前冒一条尾巴）
        }
        float dx = (float) (vx / speed), dy = (float) (vy / speed), dz = (float) (vz / speed);
        float len = (float) Math.min(3.0, speed * 20.0 * 0.28); // Entity velocity is blocks/tick; trail history is seconds.
        if (len < 0.15f) {
            return;
        }
        // 侧向基准（emitRibbon 还会用视线再叉乘一次，正对相机由它保证）
        float sx = (float) -Math.sin(Math.atan2(dz, dx)), sz = (float) Math.cos(Math.atan2(dz, dx));
        double ph1 = d2Rand(seed * 0.001f + 3f) * TAU, ph2 = d2Rand(seed * 0.002f + 7f) * TAU;
        RenderSystem.setShader(() -> bolt);
        RenderSystem.setShaderColor(1f, 1f, 1f, 1f);
        RenderSystem.setShaderTexture(0, TEX_STREAK);
        setFloat(bolt, "Time", timeSeconds);
        setFloat(bolt, "Flash", 1.05f);               // 轨迹常亮（不参与脉冲包络）
        setFloat(bolt, "Glow", 0.35f);
        setFloat(bolt, "Seed", shortSeed(seed));
        Matrix4fStack flightView = RenderSystem.getModelViewStack();
        flightView.pushMatrix();
        flightView.mul(pose.last().pose());
        RenderSystem.applyModelViewMatrix();
        beginEffectState();
        try {
            BufferBuilder builder = Tesselator.getInstance()
                .begin(VertexFormat.Mode.TRIANGLES, PulseShaders.CORE_FORMAT);
            // 起点 = 手雷身后 len 处 → 终点 = 手雷位置（u=0 在尾、u=1 在头，正好迎着运动方向）
            emitRibbon(builder, camLocal, -dx * len, -dy * len, -dz * len, dx, dy, dz, len, 0.045f,
                sx, sz, 1.6, 3.4, ph1, ph2, d2Rand(seed * 0.003f) * 6.2831855f);
            flush(builder);
        } finally {
            endEffectState();
            flightView.popMatrix();
            RenderSystem.applyModelViewMatrix();
        }
    }

    /** 把 long 种子压成 0..1（shader 里只用它做相位扰动）。 */
    private static float shortSeed(long seed) {
        return (float) ((seed & 0xFFFFL) / 65535.0);
    }

    /** 碎屑火星层：条数 / 长度 / 半宽 / 起点（与电弧层完全独立的一套参数）。 */
    private static final int SPARK_COUNT = 20;
    /** 离子飞溅的起点半径（单位 = PULSE_RADIUS）。 */
    private static final float SPARK_ORIGIN = 0.22f;
    private static final float SPARK_LEN_MIN = 0.06f, SPARK_LEN_MAX = 0.26f, SPARK_WIDTH = 0.012f;

    /**
     * 碎屑火星层：与电弧层共用同一条细带管线与贴图，但参数完全不同 ——
     * 更短、更细、抖动相对更大、方向更随机（允许向下/向外溅），读起来是"火星"不是"电弧"。
     * 时序也独立：{@link PulseAppearance#sparkEnvelope} 比电弧先消失。
     */
    private static void drawSparks(ShaderInstance shader, float seconds, float flash,
                                   float seed, Matrix4f localToView) {
        RenderSystem.setShader(() -> shader);
        RenderSystem.setShaderColor(1f, 1f, 1f, 1f);
        RenderSystem.setShaderTexture(0, TEX_STREAK);
        setFloat(shader, "Time", seconds);
        setFloat(shader, "Flash", flash);
        setFloat(shader, "Glow", 0f);
        setFloat(shader, "Seed", seed);
        Vector3f camLocal = localToView.invert(new Matrix4f()).transformPosition(new Vector3f(0f, 0f, 0f));
        // 火星重掷更快（18Hz），比电弧的 14Hz 更"爆"
        long tq = (long) (seconds * 18f);
        // 火花用**本体火花色**（#{@code F0F010}，取自本体贴图 80D8A36A 主色，线性值 0.941/0.941/0.063）
        setRamp(0.941f, 0.941f, 0.063f, 0.941f, 0.941f, 0.063f);
        beginEffectState();
        try {
            BufferBuilder builder = Tesselator.getInstance()
                .begin(VertexFormat.Mode.TRIANGLES, PulseShaders.CORE_FORMAT);
            long base = (long) (seed * 8191f) * 131L + 5L;
            Random rnd = new Random(0L);
            for (int i = 0; i < SPARK_COUNT; i++) {
                rnd.setSeed(base + i * 6079L);
                double yaw = rnd.nextDouble() * TAU;
                double pitch = rnd.nextDouble() * 1.15 - 0.25;      // 允许负俯仰：向下溅
                float len = SPARK_LEN_MIN + rnd.nextFloat() * (SPARK_LEN_MAX - SPARK_LEN_MIN);
                float halfW = SPARK_WIDTH * (0.5f + rnd.nextFloat());
                double cosP = Math.cos(pitch), sinP = Math.sin(pitch);
                float dx = (float) (Math.cos(yaw) * cosP), dy = (float) sinP, dz = (float) (Math.sin(yaw) * cosP);
                float sx = (float) -Math.sin(yaw), sz = (float) Math.cos(yaw);
                double f1 = 4.5 + rnd.nextDouble() * 3.0, f2 = 9.0 + rnd.nextDouble() * 4.0;
                double ph1 = rnd.nextDouble() * TAU, ph2 = rnd.nextDouble() * TAU;
                float phase = d2Rand(tq * 17.0f + i * 11.0f) * 6.2831855f;
                // 起点从中心往外挪一点（0.22R）：读起来是"离子层从壳上往外飞溅"，而不是从圆心冒出来
                emitRibbon(builder, camLocal, dx * SPARK_ORIGIN, BOLT_ORIGIN_Y + dy * SPARK_ORIGIN,
                    dz * SPARK_ORIGIN, dx, dy, dz, len, halfW,
                    sx, sz, f1, f2, ph1, ph2, phase);
            }
            flush(builder);
        } finally {
            endEffectState();
            resetRamp();      // 火花层临时改过配色，画完立刻回到本体蓝白
        }
    }

    // ------------------------------------------------------------------
    // D2 TFX 字节码原函数（照抄 Charm 导出的 D2 着色函数库，不再自创近似）
    //   Charm_Latest/Exporters/Sbox/TFXFunctions.hlsl
    //     * bytecode_op_jitter   (第 114 行) —— 粒子/电弧的"抖动"
    //     * bytecode_op_wander   (第 132 行) —— 更慢的"游走"
    //     * bytecode_op_rand     (第 144 行) —— 由索引掷 0..1 随机数
    // ------------------------------------------------------------------

    /**
     * D2 <b>jitter</b> op：输入推进 → 4 个不同频率的"三角波近似正弦"叠加 + hermite 平滑，
     * 输出 0..1 的平滑随机抖动。D2 里电弧/粒子的抖动就是这一支函数（不是随便凑的正弦）。
     */
    private static float d2Jitter(float x) {
        final float[] freq = {4.67f, 2.99f, 1.08f, 1.35f};
        final float[] offs = {0.52f, 0.37f, 0.16f, 0.79f};
        float v = 0.5f;
        for (int i = 0; i < 4; i++) {
            float a = x * freq[i] + offs[i];
            a -= Math.round(a);                     // wrap 到 [-0.5, 0.5]
            float ma = Math.abs(a) * -16f + 8f;     // 三角波近似 sin(2πa)
            v += a * 0.25f * ma;                    // dot(sa, ma)
        }
        float v2 = v * v;
        return (-2f * v + 3f) * v2;                 // hermite 平滑 3v² - 2v³
    }

    /** D2 <b>wander</b> op：两支不同频率的伪正弦相乘再求和，得到比 jitter 更慢、更大幅的游走。 */
    private static float d2Wander(float x) {
        final float[] f0 = {4.08f, 1.02f, 3f / 5.37f, 3f / 9.67f};
        final float[] o0 = {0.92f, 0.33f, 0.26f, 0.54f};
        final float[] f1 = {1.83f, 3.09f, 0.39f, 0.87f};
        final float[] o1 = {0.12f, 0.37f, 0.16f, 0.79f};
        final float[] sc = {0.02f, 0.02f, 0.28f, 0.28f};
        float sum = 0f;
        for (int i = 0; i < 4; i++) {
            float a = x * f0[i] + o0[i];
            a -= Math.round(a);
            float s0 = a * (Math.abs(a) * -16f + 8f);
            float b = x * f1[i] + o1[i];
            b -= Math.round(b);
            float s1 = (b * (Math.abs(b) * -16f + 8f)) * sc[i];
            sum += s0 * s1;
        }
        return 0.5f + sum;
    }

    /**
     * D2 <b>rand</b> op：由任意浮点索引得到 0..1 随机数（常数是 1/(质数/1000000) 的四项和）。
     * D2 里每颗粒子的随机都走这个函数，所以这里也用它给每条弧掷相位/参数。
     */
    private static float d2Rand(float x) {
        float v0 = (float) Math.floor(x);
        float val = v0 * (1f / 1.043501f + 1f / 0.794471f + 1f / 0.113777f + 1f / 0.015101f);
        val -= (float) Math.floor(val);
        val = val * val * 251f;
        return val - (float) Math.floor(val);
    }

    /** 生成一条电弧：主弧 + 0~2 根分叉（D2 的电弧是树枝状，不是单根平滑曲线）。 */
    private static void addBolt(VertexConsumer out, long seedBits, int bolt, long tq, Vector3f camLocal,
                                float lenScale, float flatness) {
        Random rnd = new Random(seedBits);
        double yaw = rnd.nextDouble() * TAU;
        // 实测（2026-09-17，2K 原生 12 帧）：脉冲瞬间电丝朝**四面八方**射（含向上穿进天空、
        // 向下扎到地面）；随着脉冲推进，整簇逐渐**压扁成贴地铺开的扇/冠**（宽而扁）。
        // 所以俯仰 = 全向 × flatness（flatness 从 1 → 0.45 表示逐渐压平）。
        double pitch = (-0.75 + rnd.nextDouble() * 1.65) * flatness;
        float len = (BOLT_LEN_MIN + rnd.nextFloat() * (BOLT_LEN_MAX - BOLT_LEN_MIN)) * lenScale;
        float halfW = BOLT_WIDTH * (0.55f + rnd.nextFloat() * 0.9f);
        double cosP = Math.cos(pitch), sinP = Math.sin(pitch);
        float dx = (float) (Math.cos(yaw) * cosP), dy = (float) sinP, dz = (float) (Math.sin(yaw) * cosP);
        float sx = (float) -Math.sin(yaw), sz = (float) Math.cos(yaw);
        double f1 = 2.6 + rnd.nextDouble() * 2.2, f2 = 5.5 + rnd.nextDouble() * 3.5;
        double ph1 = rnd.nextDouble() * TAU, ph2 = rnd.nextDouble() * TAU;
        // 每次"重掷"（14Hz）用 D2 的 rand op 重新掷相位：D2 里每颗粒子/每段弧的随机都来自它。
        float phase = d2Rand(tq * 13.0f + bolt * 7.0f) * 6.2831855f;

        emitRibbon(out, camLocal, 0f, 0f, 0f, dx, dy, dz, len, halfW, sx, sz, f1, f2, ph1, ph2, phase);

        // 分叉：从主弧 25%~65% 处岔出去，长度约主弧的 1/3
        int forks = rnd.nextFloat() < BOLT_FORK_CHANCE ? (rnd.nextFloat() < 0.35f ? 2 : 1) : 0;
        for (int f = 0; f < forks; f++) {
            float t0 = 0.25f + rnd.nextFloat() * 0.40f;
            float off0 = BOLT_JITTER * (float) (Math.sin(t0 * f1 + phase + ph1) * 0.75
                                               + Math.sin(t0 * f2 - phase + ph2) * 0.35) * (1f - 0.55f * t0);
            float ox = dx * len * t0 + sx * off0;
            float oy = BOLT_ORIGIN_Y + dy * len * t0;
            float oz = dz * len * t0 + sz * off0;
            // 分叉方向 = 主方向随机偏转（水平/俯仰各偏一点）
            double spin = (rnd.nextDouble() - 0.5) * 1.4;
            double tilt = (rnd.nextDouble() - 0.5) * 0.8;
            float kx = dx * (float) Math.cos(spin) - dz * (float) Math.sin(spin);
            float kz = dx * (float) Math.sin(spin) + dz * (float) Math.cos(spin);
            float ky = Mth.clamp(dy + (float) tilt * 0.5f, 0.05f, 0.98f);
            float kl = Mth.sqrt(kx * kx + ky * ky + kz * kz);
            kx /= kl; ky /= kl; kz /= kl;
            float klen = len * (0.30f + rnd.nextFloat() * 0.25f);
            float ph1k = (float) (rnd.nextDouble() * TAU), ph2k = (float) (rnd.nextDouble() * TAU);
            emitRibbon(out, camLocal, ox, oy, oz, kx, ky, kz, klen, halfW * 0.55f,
                sx, sz, f1 * 1.3, f2 * 1.15, ph1k, ph2k, phase + 2.1f * (f + 1));
        }
    }

    /** 把一条弧（起点 + 方向 + 长度 + 抖动参数）发射成面向相机的细带三角形。 */
    private static void emitRibbon(VertexConsumer out, Vector3f camLocal,
                                   float ox, float oy, float oz,
                                   float dx, float dy, float dz, float len, float halfW,
                                   float sx, float sz, double f1, double f2, double ph1, double ph2,
                                   float phase) {
        float pax = 0f, pay = 0f, paz = 0f, pbx = 0f, pby = 0f, pbz = 0f, pt = -1f;
        for (int s = 0; s <= BOLT_SEGMENTS; s++) {
            float t = (float) s / BOLT_SEGMENTS;
            // 横向抖动 = D2 的 jitter + wander 两个 op（原式见上面 d2Jitter/d2Wander）：
            //   jitter 负责"电弧自身的锯齿形变"，wander 负责"整条弧缓慢漂移"，
            //   权重 0.75/0.35 与原来一致，只有函数换成了 D2 的。
            float j1 = 2f * d2Jitter((float) (t * f1 + phase + ph1)) - 1f;
            float j2 = 2f * d2Wander((float) (t * f2 + phase + ph2)) - 1f;
            float off = BOLT_JITTER * (j1 * 0.75f + j2 * 0.35f) * (1f - 0.55f * t);
            float cx = ox + dx * len * t + sx * off;
            float cy = oy + dy * len * t;
            float cz = oz + dz * len * t + sz * off;
            // 侧向 = cross(弧方向, 视线方向) → 细带始终正对相机
            float vx = camLocal.x - cx, vy = camLocal.y - cy, vz = camLocal.z - cz;
            float vl = Mth.sqrt(vx * vx + vy * vy + vz * vz);
            if (vl > 1.0e-5f) {
                vx /= vl; vy /= vl; vz /= vl;
            }
            float sxs = dy * vz - dz * vy, sys = dz * vx - dx * vz, szs = dx * vy - dy * vx;
            float sl = Mth.sqrt(sxs * sxs + sys * sys + szs * szs);
            if (sl < 1.0e-4f) {
                sxs = 1f; sys = 0f; szs = 0f; sl = 1f;
            }
            sxs /= sl; sys /= sl; szs /= sl;
            float w = halfW * (1f - 0.72f * t);
            float ax = cx - sxs * w, ay = cy - sys * w, az = cz - szs * w;
            float bx = cx + sxs * w, by = cy + sys * w, bz = cz + szs * w;
            // 本体 LUT 行14 的渐变灌进顶点色：根部（近爆心）白热 → 尖端亮青蓝。
            // bolt.fsh 是 `mix(iceBlue, paleWhite, ...) * vertexColor.rgb`，所以这里就是"本体配色"。
            float cr = rampRootR + (rampTipR - rampRootR) * t;
            float cg = rampRootG + (rampTipG - rampRootG) * t;
            float cb = rampRootB + (rampTipB - rampRootB) * t;
            if (pt >= 0f) {
                boltVertex(out, pax, pay, paz, pt, 0f, cr, cg, cb);
                boltVertex(out, pbx, pby, pbz, pt, 1f, cr, cg, cb);
                boltVertex(out, bx, by, bz, t, 1f, cr, cg, cb);
                boltVertex(out, pax, pay, paz, pt, 0f, cr, cg, cb);
                boltVertex(out, bx, by, bz, t, 1f, cr, cg, cb);
                boltVertex(out, ax, ay, az, t, 0f, cr, cg, cb);
            }
            pax = ax; pay = ay; paz = az;
            pbx = bx; pby = by; pbz = bz; pt = t;
        }
    }

    private static void boltVertex(VertexConsumer out, float x, float y, float z, float u, float v) {
        out.addVertex(x, y, z).setColor(1f, 1f, 1f, 1f).setUv(u, v);
    }

    private static void boltVertex(VertexConsumer out, float x, float y, float z, float u, float v,
                                   float r, float g, float b) {
        out.addVertex(x, y, z).setColor(r, g, b, 1f).setUv(u, v);
    }

    /**
     * 球内弦弧：在球壳上随机取两点，连一条带抖动的电丝（两端都在球面 → 丝填满球体内部）。
     *
     * <p>本体依据：{@code arc_grenades} 图里 109 个粒子节点在 1.5~2.0s 内持续存在，
     * 说明脉冲不是"一瞬星芒"而是一整球持续噼啪的电丝 —— 射线弧（{@link #addBolt}）只负责外围，
     * 球体内部靠这一批弦弧填。
     */
    private static void addChord(VertexConsumer out, long seedBits, int chord, long tq, Vector3f camLocal,
                                 float lenScale) {
        Random rnd = new Random(seedBits);
        float[] a = spherePoint(rnd, CHORD_RADIUS * lenScale);
        float[] b = spherePoint(rnd, CHORD_RADIUS * lenScale);
        float dx = b[0] - a[0], dy = b[1] - a[1], dz = b[2] - a[2];
        float len = Mth.sqrt(dx * dx + dy * dy + dz * dz);
        if (len < 1.0e-3f) {
            return;
        }
        dx /= len; dy /= len; dz /= len;
        // 侧向（用于横向抖动）：取与弧方向垂直、且大致水平的向量
        float sx = -dz, sz = dx;
        float sl = Mth.sqrt(sx * sx + sz * sz);
        if (sl < 1.0e-4f) {
            sx = 1f; sz = 0f; sl = 1f;
        }
        sx /= sl; sz /= sl;
        float halfW = BOLT_WIDTH * (0.5f + rnd.nextFloat() * 0.7f) * 0.85f;
        double f1 = 3.2 + rnd.nextDouble() * 2.6, f2 = 6.5 + rnd.nextDouble() * 3.5;
        double ph1 = rnd.nextDouble() * TAU, ph2 = rnd.nextDouble() * TAU;
        float phase = d2Rand(tq * 13.0f + chord * 5.0f) * 6.2831855f;
        emitRibbon(out, camLocal, a[0], a[1], a[2], dx, dy, dz, len, halfW, sx, sz, f1, f2, ph1, ph2, phase);
    }

    /** 均匀球面随机点（单位向量 × r）。 */
    private static float[] spherePoint(Random rnd, float r) {
        double yaw = rnd.nextDouble() * TAU;
        double pitch = Math.acos(1.0 - 2.0 * rnd.nextDouble()) - Math.PI / 2.0;
        float cp = (float) Math.cos(pitch);
        return new float[]{(float) (Math.cos(yaw) * cp) * r, (float) Math.sin(pitch) * r,
            (float) (Math.sin(yaw) * cp) * r};
    }

    private static void addGroundVertex(VertexConsumer out, float x, float z) {
        // 地面格式是 Position + Color + UV0，三个元素必须按格式顺序写全（漏写抛 Missing elements in vertex）。
        out.addVertex(x, GROUND_OFFSET, z).setColor(1f, 1f, 1f, 1f)
            .setUv(x * 0.5f + 0.5f, z * 0.5f + 0.5f);
    }

    private static void addSphereVertex(VertexConsumer out, float phi, float theta) {
        float sinPhi = Mth.sin(phi);
        // 单位球（半径 1）；真实半径由 ModelViewMat 的等比缩放承载。
        // UV = 球面参数（经度 theta / 纬度 phi），直接当 D2 原版贴图的"球面坐标"用。
        out.addVertex(sinPhi * Mth.cos(theta), Mth.cos(phi), sinPhi * Mth.sin(theta))
            .setColor(1f, 1f, 1f, 1f)
            .setUv(theta / TAU, phi / (float) Math.PI);
    }

    private static void flush(BufferBuilder builder) {
        MeshData mesh = builder.build();
        if (mesh == null) {
            return;
        }
        // drawWithShader 会取 RenderSystem.getShader()，并自行 setDefaultUniforms + apply，
        // 于是上面 setFloat 写入的自定义 uniform（Time/Flash/Glow/Expand/Radius/Burst/Seed）会一起上传。
        BufferUploader.drawWithShader(mesh);
    }

    /** 加性混合 + 关闭深度写入（爆闪要“发光叠加”，不是盖一层半透明白）。 */
    private static void beginEffectState() {
        RenderSystem.enableBlend();
        RenderSystem.blendFuncSeparate(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE,
            GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ONE);
        RenderSystem.disableCull();
        RenderSystem.enableDepthTest();
        RenderSystem.depthMask(false);
    }

    private static void endEffectState() {
        RenderSystem.depthMask(true);
        RenderSystem.enableCull();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableBlend();
    }

    // ------------------------------------------------------------------
    // 屏幕阶段：全屏微闪（RenderGuiEvent.Post）
    // ------------------------------------------------------------------

    /** 世界阶段每帧调用（同一帧多颗脉冲取最大值）：上报屏幕闪强度 0..1。 */
    private static void reportScreen(float strength) {
        long bucket = System.nanoTime() / 2_000_000L;
        if (bucket != screenFrameBucket) {
            screenFrameBucket = bucket;
            screenFramePeak = 0f;
        }
        screenFramePeak = Math.max(screenFramePeak, Mth.clamp(strength, 0f, 1f));
        screenTarget = screenFramePeak;
        screenTargetAt = System.currentTimeMillis();
    }

    /**
     * 全屏微闪 pass。挂 {@code RenderGuiEvent.Post}：此时投影是 GUI 正交矩阵、modelview 是
     * {@code translation(0,0,-11000)}，按 GUI 缩放坐标写整屏四边形即可，screen.vsh 的 uv0 天然 0..1。
     * 淡入快（14/s）、淡出稍慢（7/s），保证是“闪一下”而不是常亮。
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

    /** 全屏四边形 pass（Strength / Time / Aspect）；一键关闭：{@link #USE_SHADER} / {@link #ENABLED}。 */
    public static void drawScreen(float strength, float aspect) {
        if (!ENABLED || !USE_SHADER || strength <= 0.001f) {
            return;
        }
        if (!PulseShaders.available()) {
            return;
        }
        ShaderInstance shader = PulseShaders.screen();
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
        // 屏幕层是**压暗 + 蓝染**（参考录像实测脉冲瞬间画面变暗），所以用普通 alpha 混合，
        // 不是加色 —— 加色只能让画面更亮，永远做不出"天空区 48 → 22"那种压暗。
        RenderSystem.blendFuncSeparate(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA,
            GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA);
        RenderSystem.disableCull();
        RenderSystem.disableDepthTest();
        RenderSystem.depthMask(false);
        try {
            BufferBuilder builder = Tesselator.getInstance()
                .begin(VertexFormat.Mode.QUADS, PulseShaders.SCREEN_FORMAT);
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
            RenderSystem.defaultBlendFunc();
            RenderSystem.disableBlend();
        }
    }

    // ------------------------------------------------------------------
    // 开关与诊断
    // ------------------------------------------------------------------

    @SubscribeEvent
    public static void commands(RegisterClientCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("d2pulse")
            .then(Commands.literal("shader")
                .then(Commands.argument("enabled", BoolArgumentType.bool()).executes(context -> {
                    USE_SHADER = BoolArgumentType.getBool(context, "enabled");
                    screenTarget = 0f;
                    screenStrength = 0f;
                    message(USE_SHADER
                        ? "[D2 脉冲] 已切到自绘着色器（核心球 / 地面环 / 屏幕闪）。"
                        : "[D2 脉冲] 已回退旧粒子路径（SnowstormEffects）。");
                    return 1;
                })))
            .then(Commands.literal("body")
                .then(Commands.argument("visible", BoolArgumentType.bool()).executes(context -> {
                    DRAW_BODY = BoolArgumentType.getBool(context, "visible");
                    message(DRAW_BODY
                        ? "[D2 脉冲] 脉冲期间显示手雷本体（随爆闪轻微跳动）。"
                        : "[D2 脉冲] 脉冲期间隐藏手雷本体（只留核心球光斑）。");
                    return 1;
                })))
            .then(Commands.literal("set")
                .then(Commands.argument("key", StringArgumentType.word())
                    .then(Commands.argument("value", FloatArgumentType.floatArg(0f, 4f)).executes(context -> {
                        String key = StringArgumentType.getString(context, "key");
                        float value = FloatArgumentType.getFloat(context, "value");
                        if ("flash".equals(key)) {
                            FLASH_SCALE = value;
                        } else if ("glow".equals(key)) {
                            GROUND_SCALE = value;
                        } else if ("core".equals(key)) {
                            CORE_SCALE = value;
                        } else if ("screen".equals(key)) {
                            SCREEN_SCALE = value;
                        } else {
                            message("[D2 脉冲] 未知参数 " + key + "（可用：flash / glow / core / screen）");
                            return 0;
                        }
                        message("[D2 脉冲] " + key + " 倍率 = " + f3(value));
                        return 1;
                    })))
                .then(Commands.literal("reset").executes(context -> {
                    FLASH_SCALE = 1f;
                    GROUND_SCALE = 1f;
                    CORE_SCALE = 1f;
                    SCREEN_SCALE = 1f;
                    message("[D2 脉冲] 调参倍率已复位为 1.0");
                    return 1;
                })))
            .then(Commands.literal("status").executes(context -> {
                message(status());
                return 1;
            }))
            .then(Commands.literal("probe").executes(context -> {
                message(probe());
                return 1;
            })));
    }

    @SubscribeEvent
    public static void logout(ClientPlayerNetworkEvent.LoggingOut event) {
        screenStrength = 0f;
        screenTarget = 0f;
        screenFramePeak = 0f;
        screenFrameBucket = Long.MIN_VALUE;
        lastFrameNanos = 0L;
    }

    /** 诊断：当前开关与三层半径（单位：格）。 */
    public static String status() {
        return "[D2 脉冲] 生效=" + (ENABLED && USE_SHADER && PulseShaders.available())
            + "；enabled=" + ENABLED + ", useShader=" + USE_SHADER + ", " + PulseShaders.status()
            + "；屏幕强度=" + f3(screenStrength)
            + "；本体=" + DRAW_BODY
            + "；倍率 flash=" + f3(FLASH_SCALE) + " glow=" + f3(GROUND_SCALE)
            + " core=" + f3(CORE_SCALE) + " screen=" + f3(SCREEN_SCALE);
    }

    /** 半径/节奏核对文本（{@code /d2pulse probe}）。 */
    public static String probe() {
        float ringEdge = PULSE_RADIUS;
        float corePeak = PULSE_RADIUS * (CORE_BASE + CORE_FLASH * 1f);
        float screenInner = PULSE_RADIUS;
        float screenOuter = PULSE_RADIUS * 2f;
        return "[D2 脉冲] 半径/节奏核对（单位：格、tick）："
            + "技能判定半径 PULSE_RADIUS=" + f3(PULSE_RADIUS)
            + "；地面环外缘=Expand×" + f3(ringEdge) + "（铺满时直径 " + f3(ringEdge * 2f) + "）"
            + "；核心球半径=静息 " + f3(PULSE_RADIUS * CORE_BASE) + " → 爆闪 " + f3(corePeak)
            + "；屏幕闪 inner=" + f3(screenInner) + " outer=" + f3(screenOuter)
            + "；节奏 PULSE_INTERVAL=" + ArcAbilityRules.PULSE_INTERVAL
            + " ×PULSE_COUNT=" + ArcAbilityRules.PULSE_COUNT
            + "（共 " + ArcAbilityRules.PULSE_INTERVAL * ArcAbilityRules.PULSE_COUNT + " tick）"
            + "；单发爆闪 PULSE_FLASH_TICKS=" + ArcAbilityRules.PULSE_FLASH_TICKS
            + "、地面环 PULSE_RING_TICKS=" + ArcAbilityRules.PULSE_RING_TICKS
            + "；几何缩放=ModelViewMat(半径) 已启用。";
    }

    private static String f3(float value) {
        return String.format(java.util.Locale.ROOT, "%.3f", value);
    }

    private static void message(String text) {
        var player = Minecraft.getInstance().player;
        if (player != null) {
            player.displayClientMessage(Component.literal(text), false);
        }
    }

    /** 判空后写 uniform：shader 里没有该名字时静默跳过。 */
    private static void setFloat(ShaderInstance shader, String name, float value) {
        Uniform uniform = shader.getUniform(name);
        if (uniform != null) {
            uniform.set(value);
        }
    }
}
