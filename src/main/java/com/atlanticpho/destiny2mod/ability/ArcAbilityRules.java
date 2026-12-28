package com.atlanticpho.destiny2mod.ability;

/** Minecraft sample balance; durations are server ticks, distances are blocks. */
public final class ArcAbilityRules {
    public static final int GRENADE_COOLDOWN=900, MELEE_COOLDOWN=600;
    public static final int THROW_TICKS=26, RELEASE_TICK=7, SPRINT_TICKS=30, DASH_START=2, DASH_TICKS=8, STRIKE_TICKS=22;
    /**
     * 脉冲手雷的节奏 —— 取自命运 2 的**真实数值**（非视频）：
     * <ul>
     *   <li>D2 Wiki（数据挖掘页）：撞击即爆、<b>6 次爆炸、总跨 3.75s</b>；</li>
     *   <li>本地官方 Manifest：{@code 1713935764} = Pulse Grenade / Arc Grenade / {@code shared.arc.grenades}，
     *       描述 "periodically damages targets within its explosion radius"（无数值）；</li>
     *   <li>参考录像逐帧实测：峰到峰 0.70s（{@code build/pulse_extract/spec.txt}），与 0.75s 一致（10fps 采样误差）。</li>
     * </ul>
     * 所以：首爆在撞击瞬间（age=0），此后每 {@code 15 tick = 0.75s} 一发，共 6 发 →
     * 0 / 0.75 / 1.5 / 2.25 / 3.0 / <b>3.75s</b>，总寿命 {@code 15*6 = 90 tick = 4.5s}。
     * 客户端视觉（PulseAppearance/PulseVfx）全部从这里取，不另写常量。
     */
    /**
     * 脉冲节奏：<b>按参考录像实测改</b>（2026-09-17，60fps 录像逐帧量）——
     * 间隔 0.617s ≈ 12 tick，从落地起爆一直脉冲到约 9.0s，约 9 发（12×9 = 108 tick = 5.4s）。
     * 旧值 15/6（0.75s×6=4.5s）是照 wiki 描述写的，与实机不符。
     */
    public static final int PULSE_INTERVAL=12, PULSE_COUNT=9, BLIND_TICKS=60;
    public static final double PULSE_RADIUS=3, BLAST_RADIUS=2.5, DASH_SPEED=.65;
    /**
     * 脉冲手雷的**视觉包络**（只描述画面，不参与伤害/致盲判定，也不改 {@link #pulseDue} 的节奏）：
     * 单发爆闪在 {@link #PULSE_FLASH_TICKS} tick 内冲顶再熄灭，地面扩散环在 {@link #PULSE_RING_TICKS} tick
     * 内从圆心铺到 {@link #PULSE_RADIUS} 格。与 {@link #RIFT_RADIUS}/{@link #RIFT_TICKS} 同一约定：
     * <b>视觉半径与节奏只从这里取</b>，客户端（{@code PulseAppearance}/{@code PulseVfx}）不得另写常量。
     */
    public static final int PULSE_FLASH_TICKS=6, PULSE_RING_TICKS=10;
    public static final float PULSE_DAMAGE=4, STRIKE_DAMAGE=10, SPLASH_DAMAGE=4;
    public static final int SLIDE_GRACE=10;
    /**
     * 连锁闪电（术士充能近战）：打击距离比普通近战更远（4.5 格），先震颤主目标，
     * 再从主目标身上向附近目标连锁；**增幅**状态下多放出一串。
     */
    public static final int CHAIN_CAST_TICKS=16, CHAIN_STRIKE_TICK=9, CHAIN_COUNT=3, CHAIN_AMP_TICKS=160;
    /** 裂痕（治愈/强化）：生效半径（格）与持续 tick —— **技能逻辑与视觉共用这一个数**。 */
    public static final int RIFT_RADIUS=3, RIFT_TICKS=240;
    /**
     * 超能"按住"：`storm_attack_hold`（10 tick 轻微摆动）**只发一次**、时长给足，
     * 客户端把它设为 `loop` 自己首尾循环 —— 所以是"持续保持姿态"，而不是被反复重启。
     */
    public static final int HOLD_TICKS=200;
    public static final double CHAIN_RANGE=4.5, CHAIN_JUMP_RADIUS=6;
    public static final float CHAIN_DAMAGE=12, CHAIN_JUMP_DAMAGE=6;
    /**
     * 风暴手雷：落地一次爆炸 → 地面出现冲击光斑（落雷**前**就有）→ **500ms 后开始落雷**：
     * 半径 **4 格**内随机落点，短时间内**分 3 波**共落 **15–20 道**（每波 5–7 道，同一 tick 全部结算）。
     * **没有铺平的地面电场**；地面只有落雷处的冲击光斑。
     */
    public static final int STORM_DELAY=10, STORM_WAVES=3, STORM_WAVE_INTERVAL=3;
    /** 一颗风暴手雷的落雷总数（按波数均分，余数给前几波），用户要求 12–17 道。 */
    public static final int STORM_BOLTS_MIN=12, STORM_BOLTS_MAX=17;
    /** 实体/时序的存活长度：延迟 + 3 波 + 收尾。 */
    public static final int STORM_TICKS=STORM_DELAY+STORM_WAVES*STORM_WAVE_INTERVAL+6;
    public static final double STORM_RADIUS=5, STORM_STRIKE_RADIUS=1.6;
    public static final float STORM_STRIKE_DAMAGE=3;
    public static int chainBranches(boolean amplified){return amplified?2:1;}
    public static int missCooldown(){return 200;}
    public static boolean canUse(boolean eligible,int cooldown,int busy){return eligible&&cooldown==0&&busy==0;}
    public static boolean charged(int sprintTicks){return sprintTicks>=SPRINT_TICKS;}
    public static boolean pulseDue(int age){return age>=0&&age<PULSE_INTERVAL*PULSE_COUNT&&age%PULSE_INTERVAL==0;}
    private ArcAbilityRules(){}
}
