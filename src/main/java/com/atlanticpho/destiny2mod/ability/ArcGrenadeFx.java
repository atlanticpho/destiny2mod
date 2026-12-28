package com.atlanticpho.destiny2mod.ability;

/**
 * 电弧手雷的**游戏本体实测视觉数据**（直接解析 Destiny 2 本体包 {@code w64_sr_fx_*.pkg} 得到，
 * 不是从录像反推、也不是从 wiki 抄的）。
 *
 * <p>数据来源与推导链：
 * <ol>
 *   <li>共用渲染图 {@code arc_grenades}（技术 tag {@code 80D8282A}）：135 个特效节点，
 *       总时长 <b>2.11 s</b>，节点分四类 —— 粒子系统 109 / 全屏效果 15 / 光 8 / 镜头光斑 3；</li>
 *   <li>每颗手雷的动画在各自的 FX 图里（18 个变体），由 <b>GlobalChannel</b> 通道节点驱动；
 *       18 个变体只有 8 种通道，<b>差异只在 1 个常量 k</b>（1/3 或 1/6）；</li>
 *   <li>通道表达式用序列器 VM 反编译 + {@code helpers.rs} 公式求值（见下 {@link #cubic}/{@link #gradient4}）。</li>
 * </ol>
 *
 * <p>本类只描述"长什么样、什么时候出现"，不参与伤害/致盲判定；
 * 玩法节奏（12 tick 一发、共 9 发）仍然只在 {@link ArcAbilityRules} 里。
 */
public final class ArcGrenadeFx {

    // ==================================================================
    // 1. 时长（本体：最长效果 2.00 s，整图跨度 2.11 s）
    // ==================================================================

    /** 整图跨度（本体：最长节点 2.00s + 收尾）。 */
    public static final int DURATION_TICKS = 43;

    /** 打底粒子层：本体 2.00 / 1.65 / 1.50 s。 */
    public static final int LAYER_FIELD_TICKS = 40, LAYER_CLOUD_TICKS = 33, LAYER_SHELL_TICKS = 30;
    /** 动态光：本体 1.40 s（另有 6 个 0.132 s 的瞬时闪光）。 */
    public static final int LAYER_LIGHT_TICKS = 28, LAYER_FLASH_TICKS = 2;
    /** 全屏效果：本体 0.85 / 0.70 / 0.65 / 0.30 / 0.25 s。 */
    public static final int LAYER_SCREEN_TICKS = 17, LAYER_SCREEN_SHORT_TICKS = 13;
    /** 镜头光斑：本体 0.52 s。 */
    public static final int LAYER_FLARE_TICKS = 10;
    /** 爆心 / 峰值爆发 / 电弧主体（本体 0.35 / 0.30 / 0.25 s）。 */
    public static final int LAYER_CORE_TICKS = 7, LAYER_BURST_TICKS = 6, LAYER_ARC_TICKS = 5;
    /** 细丝最细的一档（本体 0.0985 s ≈ 2 tick）。 */
    public static final int LAYER_TWITCH_TICKS = 2;

    // ==================================================================
    // 2. 曲线（本体序列器 VM：cubic / spline4 / gradient4）
    // ==================================================================

    /**
     * 单段三次多项式，对应本体 {@code cubic} 操作码：
     * {@code high = c3*v + c2; low = c1*v + c0; 结果 = high*v² + low}。
     *
     * <p>本实现按常数项在前传参，cubic(v,0,0,1,0) 为 v²，cubic(v,k,0,0,0) 为常数 k。
     */
    public static float cubic(float v, float c0, float c1, float c2, float c3) {
        float high = c3 * v + c2;
        float low = c1 * v + c0;
        return high * v * v + low;
    }

    /**
     * 4 段分段三次（本体 {@code spline4}）：每段用 c0..c3 的同名分量作系数，
     * 段边界 = c4 的四个分量。本体里 {@code #4251} 那条通道用的就是它。
     */
    public static float spline4(float v, float[] c0, float[] c1, float[] c2, float[] c3, float[] thresholds) {
        for (int i = 0; i < 4; i++) {
            float high = c3[i] * v + c2[i];
            float low = c1[i] * v + c0[i];
            float lo = i > 0 ? thresholds[i - 1] : -Float.MAX_VALUE;
            float hi = i < 3 ? thresholds[i] : Float.MAX_VALUE;
            if (v >= lo && v < hi) {
                return high * v * v + low;
            }
        }
        return 0f;
    }

    /**
     * 4 段颜色/数值渐变（本体 {@code gradient4}）：返回 base + Σ 各段值 × 段内百分比。
     *
     * @param stops 依次为 base、段1..段4 的值（每项 4 分量）
     * @param thresholds 四个段起点（本体实例：0, 1/3, 2/3, 1）
     */
    public static float[] gradient4(float x, float[][] stops, float[] thresholds) {
        float[] out = stops[0].clone();
        for (int i = 0; i < 4; i++) {
            float lo = thresholds[i];
            float hi = i < 3 ? thresholds[i + 1] : 1f;
            float span = hi - lo;
            float p = span == 0f ? 0f : clamp01((x - lo) / span);
            for (int c = 0; c < 4; c++) {
                out[c] += stops[i + 1][c] * p;
            }
        }
        return out;
    }

    // ==================================================================
    // 3. 两条实际用到的通道（本体里 18 个变体全靠它们）
    // ==================================================================

    /**
     * 通道 {@code 5CD7727C} —— <b>进度斜坡</b>：{@code read(v) → saturate → cubic(0,0,1,0)}。
     * 按当前 c0 优先实现求值为饱和进度的平方。
     *
     * @param t 0..1 的效果进度
     */
    public static float ramp(float t) {
        return clamp01(cubic(clamp01(t), 0f, 0f, 1f, 0f));
    }

    /**
     * 通道 {@code 1C57EBBA} —— <b>强度曲线</b>（本体唯一的变体差异）：
     * {@code read(v) → ×k → saturate → cubic(k,0,0,0) → saturate} 按当前 c0 优先实现返回饱和后的 k。
     *
     * <p>本体 18 个变体里 12 个用 {@code k = 1/6}、2 个用 {@code k = 1/3}，
     * 其余是带主色/尺寸的特化版本。
     *
     * @param t 0..1 的效果进度
     * @param k 变体常量（1/6 或 1/3）
     */
    public static float power(float t, float k) {
        float v = clamp01(k * clamp01(t));
        return clamp01(cubic(v, k, 0f, 0f, 0f));
    }

    /**
     * 通道 {@code 1C57EBBA} 末端接的渐变：黑 → 白，阈值 {@code (0, 1/3, 2/3, 1)}。
     * 本体求值：t=0→0、0.25→0.75、0.5→1.5、0.75→2.25、1→3（超白，用于加性混合的过曝）。
     */
    public static float gradientAlpha(float t) {
        float x=clamp01(t);
        float first=1f/3f, second=2f/3f;
        // Only lane 0 is read. Its fourth interval has zero width.
        return clamp01(x/first)+clamp01((x-first)/(second-first))+clamp01((x-second)/(1f-second));
    }

    // ==================================================================
    // 4. 颜色（本体常量，线性空间）
    // ==================================================================

    /** 蓝色渐变 LUT（本体 {@code 80D8D7D7} 第 14 行，t=0→1）。 */
    public static final int[] RAMP_RGB = {0x040607, 0x506C8E, 0x526ACB, 0x79A5C9};

    /** 按 t 在 {@link #RAMP_RGB} 上取色（线性插值，返回 0xRRGGBB）。 */
    public static int rampColor(float t) {
        float x = clamp01(t) * (RAMP_RGB.length - 1);
        int i = Math.min(RAMP_RGB.length - 2, (int) x);
        float f = x - i;
        int a = RAMP_RGB[i], b = RAMP_RGB[i + 1];
        int r = (int) (((a >> 16 & 255) * (1 - f)) + ((b >> 16 & 255) * f));
        int g = (int) (((a >> 8 & 255) * (1 - f)) + ((b >> 8 & 255) * f));
        int bl = (int) (((a & 255) * (1 - f)) + ((b & 255) * f));
        return r << 16 | g << 8 | bl;
    }

    // ==================================================================
    // 5. 变体参数（18 个变体 → 5 种手雷）
    // ==================================================================

    /**
     * 各手雷的强度常量 k。
     *
     * <p>本体 18 个变体图里：{@code k = 1/6} 的 12 个是主力（脉冲型），{@code k = 1/3} 的 2 个更快更冲。
     * 这里按"手感强度"映射到本模组的 5 种手雷（风暴/闪电更强 → 1/3）。
     */
    public static float variantK(ArcLoadout.Grenade g) {
        return switch (g) {
            case FLASHBANG, LIGHTNING, STORM -> 1f / 3f;
            case PULSE, SKIP -> 1f / 6f;
        };
    }

    /**
     * 各手雷的整体尺寸倍率：本体里有 {@code const(1.5,1.5,1.5,1.5)} 的特化变体，
     * 强效手雷给 1.5，普通给 1.0。
     */
    public static float variantScale(ArcLoadout.Grenade g) {
        return switch (g) {
            case LIGHTNING, STORM -> 1.5f;
            default -> 1f;
        };
    }

    // ==================================================================
    // 6. 分层脉冲参数
    // ==================================================================

    /** 主力变体常量：本体 18 个变体里 12 个用 {@code k = 1/6}。 */
    public static final float K_DEFAULT = 1f / 6f;

    /**
     * 本体某一层在"时间轴 tick"处的强度 0..1。
     *
     * @param timelineTicks {@link #toTimelineTicks} 换算出的本体时间轴位置
     * @param lifeTicks     该层存活 tick（本体节点时长）
     * @param shape         0 尖峰（爆闪）/ 1 慢起慢落（球形鼓胀）/ 2 线性（打底）
     */
    public static float layerIntensity(float timelineTicks, int lifeTicks, int shape, float k) {
        float t = timelineTicks / Math.max(1f, lifeTicks);
        if (t < 0f || t > 1f) {
            return 0f;
        }
        float base = switch (shape) {
            case 0 -> (1f - t) * (1f - t);
            case 1 -> (float) Math.sin(Math.PI * t);
            default -> 1f - t;
        };
        // 本体通道：进度斜坡 ramp(1-t) 与强度曲线 power(1-t,k) 共同决定亮度
        return base * (0.35f + 0.65f * power(1f - t, k)) * ramp(1f - t);
    }

    /**
     * 把"一次脉冲内的相位 tick"换算到本体时间轴 tick。
     *
     * <p>本体整图 {@link #DURATION_TICKS}=43 tick（2.11s），而本模组一次脉冲只有
     * {@link ArcAbilityRules#PULSE_INTERVAL}=12 tick —— 这里按比例压缩，
     * <b>保持各层的相对先后与占比</b>（这是本体数据结构里最值钱的部分）。
     */
    public static float toTimelineTicks(float phaseTicks, int intervalTicks) {
        return phaseTicks * DURATION_TICKS / Math.max(1f, intervalTicks);
    }

    // ==================================================================

    private static float clamp01(float v) {
        return v < 0f ? 0f : (v > 1f ? 1f : v);
    }

    private ArcGrenadeFx() {}
}
