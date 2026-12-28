package com.atlanticpho.destiny2mod.ability;

/**
 * 脉冲手雷的**共享视觉时序**：既给旧的粒子路径（{@link #alive}/{@link #radius}/{@link #flash}/{@link #shellAlpha}），
 * 也给自绘 core shader 路径（{@link #index}/{@link #flashFade}/{@link #ringExpand}/{@link #afterglow}）。
 *
 * <p><b>单一数值来源</b>：所有间隔 / 次数 / 半径都只从 {@link ArcAbilityRules} 读，本类不写死任何节奏数：
 * <ul>
 *   <li>脉冲间隔 {@link ArcAbilityRules#PULSE_INTERVAL}、总数 {@link ArcAbilityRules#PULSE_COUNT}</li>
 *   <li>影响半径 {@link ArcAbilityRules#PULSE_RADIUS}（= 服务端 {@code ArcAbilities.pulse()} 的判定半径）</li>
 *   <li>单发爆闪时长 {@link ArcAbilityRules#PULSE_FLASH_TICKS}、地面环扩张时长 {@link ArcAbilityRules#PULSE_RING_TICKS}</li>
 * </ul>
 */
public final class PulseAppearance {
    /**
     * 爆闪冲顶耗时（tick）。
     * 参考录像实测：单发爆闪在 1 帧（0.1s）内就已成型（上一帧 0.5 万像素 → 峰值帧 46.5 万像素），
     * 所以冲顶取 1 tick（≈"瞬间"），而不是原来那种需要 1.5 tick 的渐起。
     */
    private static final float RISE_TICKS=1f;
    /** 逐发峰值衰减量：第 0 发最强，之后每发弱一点（“余威递减”）。 */
    private static final float FADE_PER_PULSE=0.09f;
    /** 最后一发的峰值倍率（“最后一发更强，然后熄灭”）。 */
    private static final float LAST_PEAK=1.35f;

    public static float phase(float age){return age%ArcAbilityRules.PULSE_INTERVAL;}
    public static float radius(float age){return (float)ArcAbilityRules.PULSE_RADIUS*(float)Math.sqrt(Math.clamp(phase(age)/10f,0,1));}
    public static float flash(float age){return Math.max(0,1-phase(age)/4f);}
    public static float shellAlpha(float age){return Math.max(0,1-phase(age)/12f);}
    public static boolean alive(float age){return age>=0&&age<ArcAbilityRules.PULSE_COUNT*ArcAbilityRules.PULSE_INTERVAL;}

    /** 当前是第几发脉冲（0 基）；越界时钳到最后一发。 */
    public static int index(float age){
        return Math.min(ArcAbilityRules.PULSE_COUNT-1,Math.max(0,(int)(age/ArcAbilityRules.PULSE_INTERVAL)));
    }

    /**
     * 单发爆闪包络：{@link #RISE_TICKS} tick 冲顶，随后在
     * {@link ArcAbilityRules#PULSE_FLASH_TICKS} 内二次衰减归零（≈0.3s，对齐参考视频的单发时长）。
     * 峰值随发数递减，**最后一发反而更亮**（收尾一击）。返回值约 0..1.35。
     */
    public static float flashFade(float age){
        int index=index(age);
        float peak=index>=ArcAbilityRules.PULSE_COUNT-1?LAST_PEAK:1f-FADE_PER_PULSE*index;
        float p=phase(age);
        float span=Math.max(0.001f,(float)ArcAbilityRules.PULSE_FLASH_TICKS-RISE_TICKS);
        float rise=Math.clamp(p/RISE_TICKS,0f,1f);
        float fall=Math.clamp(1f-(p-RISE_TICKS)/span,0f,1f);
        return peak*rise*fall*fall;
    }

    // ------------------------------------------------------------------
    // 分层时序（sequencer）
    //
    // D2 的技能特效不是一个包络，而是"一次脉冲事件 → 一连串发射器，各自有自己的
    // 起/持/落时长"（TFX 里就是 Sequencer + 多个 Particle/Expression 节点）。
    // 所以下面按层给时序，而不是像原来那样所有层共用 flashFade。
    // 时长取值的依据：参考录像单发脉冲实测约 0.35s（细丝 0.1s 步长上 100%→25%→9%→1%），
    // 慢层（球壳/地面）拖到 0.5~0.7s，正好在下一次脉冲（PULSE_INTERVAL）前收干净。
    // ------------------------------------------------------------------

    /** 单发脉冲内 rise → hold → decay 的分层包络（单位 tick），返回 0..1。 */
    public static float envelope(float age, float rise, float hold, float decay) {
        float p = phase(age);
        if (rise > 0f && p < rise) {
            return p / rise;
        }
        if (p < rise + hold) {
            return 1f;
        }
        float d = (p - rise - hold) / Math.max(decay, 0.001f);
        return d >= 1f ? 0f : 1f - d;
    }

    /** 逐发峰值：第 0 发最强，之后递减，最后一发反而更亮（收尾一击）。 */
    public static float pulsePeak(float age) {
        int index = index(age);
        return index >= ArcAbilityRules.PULSE_COUNT - 1 ? LAST_PEAK : 1f - FADE_PER_PULSE * index;
    }

    /** 爆心白核：最尖（1 / 0 / 3 tick）—— 只在脉冲瞬间存在。 */
    public static float coreEnvelope(float age) {
        return pulsePeak(age) * envelope(age, 1f, 0f, 3f);
    }

    /** 球壳丝缕：慢起慢落（2 / 3 / 8 tick）—— 脉冲之间能看到壳体在"呼吸"。 */
    public static float shellEnvelope(float age) {
        return pulsePeak(age) * envelope(age, 2f, 3f, 8f);
    }

    /** 电弧：起 1、无保持、落 5 tick —— 比白核活得久一点，是"电"的主体。 */
    public static float arcEnvelope(float age) {
        return pulsePeak(age) * envelope(age, 1f, 0f, 5f);
    }

    /** 地面扩散环：起 1、持 2、落 8 tick。 */
    public static float groundEnvelope(float age) {
        return pulsePeak(age) * envelope(age, 1f, 2f, 8f);
    }

    /** 碎屑火星：最碎最短（1 / 0 / 4 tick）。 */
    public static float sparkEnvelope(float age) {
        return pulsePeak(age) * envelope(age, 1f, 0f, 4f);
    }

    /**
     * 地面残留（贴花/余辉）：<b>不按单发脉冲复位</b>，整段技能生命周期内缓慢衰减，
     * 所以它是"层"而不是"包络" —— D2 里这类是 decal 发射器，活到技能结束。
     */
    public static float decalFade(float age) {
        float life = ArcAbilityRules.PULSE_COUNT * ArcAbilityRules.PULSE_INTERVAL;
        return Math.clamp(1f - age / Math.max(1f, life), 0f, 1f);
    }

    /**
     * 地面扩散环的扩张进度 0..1：在 {@link ArcAbilityRules#PULSE_RING_TICKS} tick 内从圆心铺到
     * {@link ArcAbilityRules#PULSE_RADIUS} 格（视觉半径 = 技能判定半径，同一个常量）。
     */
    public static float ringExpand(float age){
        return (float)Math.clamp(phase(age)/(double)ArcAbilityRules.PULSE_RING_TICKS,0d,1d);
    }

    /**
     * 慢衰减余辉 0..1：环铺满后线性淡出，到下一次脉冲（{@link ArcAbilityRules#PULSE_INTERVAL}）前正好归零 ——
     * 这样每发脉冲之间不会留下常亮的地面圆盘（参考视频里地面只有“微弱环/丝缕”）。
     */
    public static float afterglow(float age){
        float span=Math.max(1f,(float)ArcAbilityRules.PULSE_INTERVAL-ArcAbilityRules.PULSE_RING_TICKS);
        return Math.clamp(1f-(phase(age)-ArcAbilityRules.PULSE_RING_TICKS)/span,0f,1f);
    }

    private PulseAppearance(){}
}
