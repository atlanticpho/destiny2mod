package com.atlanticpho.destiny2mod.perk;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.function.Supplier;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

/**
 * 玩家武器 Trait 运行时状态（W4.2 事件型 Trait）。
 * 服务端计算伤害和换弹，客户端 PerkTraitHud 使用同步的增益层数、武器身份和截止时间。
 * - 狂暴 rampage：击杀叠层（max 3），持续 RAMPAGE_TICKS，伤害倍率 = 1 + 0.11×层数
 * - 杀戮弹夹 kill_clip：有效击杀后五秒内完成换弹激活，机会只消费一次；持续 KILL_CLIP_TICKS
 * - 不法之徒 outlaw：精准击杀后换弹加速 40%（持续一段时间）
 * - 以一敌百 one_for_all：连续命中 3 个不同目标 → 激活 +35%
 * - lastShotPrecision：仅保留旧存档字段；精准击杀使用每次伤害的 GunDamageSource
 * - weaponId：运行时增益绑定的武器实例；切枪/登录/换维度清空
 * - oneForAllTargets：一敌百当前累积命中的目标 UUID 集合（命中 3 个不同目标后清空重计）
 */
public record PlayerPerkState(
    int rampageStacks, long rampageUntil,
    long killClipUntil,
    long outlawUntil,
    long oneForAllUntil,
    long oneForAllWindowUntil,
    boolean lastShotPrecision,
    List<UUID> oneForAllTargets,
    String weaponId,
    long killClipReadyUntil
) {
    public static final long RAMPAGE_TICKS = 20 * 4;      // 4 秒
    public static final long KILL_CLIP_TICKS = 20 * 5;    // 5 秒
    public static final long KILL_CLIP_RELOAD_WINDOW_TICKS = 20 * 5;
    public static final long OUTLAW_TICKS = 20 * 6;       // 6 秒
    public static final long ONE_FOR_ALL_TICKS = 20 * 8;  // 8 秒
    /** 一敌百触发所需的不同目标数（D2：命中 3 个不同目标）。 */
    public static final int ONE_FOR_ALL_TARGET_COUNT = 3;
    /** 一敌百目标累积窗口（ticks），超过则重置计数。 */
    public static final long ONE_FOR_ALL_WINDOW_TICKS = 20 * 3;

    public static final PlayerPerkState EMPTY =
        new PlayerPerkState(0, 0L, 0L, 0L, 0L, 0L, false, List.of(), "", 0L);

    public PlayerPerkState forWeapon(String id) {
        return new PlayerPerkState(0, 0, 0, 0, 0, 0, false, List.of(), id, 0);
    }

    public static final Codec<PlayerPerkState> CODEC = RecordCodecBuilder.create(inst -> inst.group(
        Codec.INT.optionalFieldOf("rampage_stacks", 0).forGetter(PlayerPerkState::rampageStacks),
        Codec.LONG.optionalFieldOf("rampage_until", 0L).forGetter(PlayerPerkState::rampageUntil),
        Codec.LONG.optionalFieldOf("kill_clip_until", 0L).forGetter(PlayerPerkState::killClipUntil),
        Codec.LONG.optionalFieldOf("outlaw_until", 0L).forGetter(PlayerPerkState::outlawUntil),
        Codec.LONG.optionalFieldOf("one_for_all_until", 0L).forGetter(PlayerPerkState::oneForAllUntil),
        Codec.LONG.optionalFieldOf("one_for_all_window_until", 0L).forGetter(PlayerPerkState::oneForAllWindowUntil),
        Codec.BOOL.optionalFieldOf("last_shot_precision", false).forGetter(PlayerPerkState::lastShotPrecision),
        Codec.STRING.listOf().optionalFieldOf("one_for_all_targets", List.of())
            .forGetter(s -> s.oneForAllTargets().stream().map(UUID::toString).toList()),
        Codec.STRING.optionalFieldOf("weapon_id", "").forGetter(PlayerPerkState::weaponId),
        Codec.LONG.optionalFieldOf("kill_clip_ready_until", 0L).forGetter(PlayerPerkState::killClipReadyUntil)
    ).apply(inst, (rs, ru, kc, ou, ofa, ofaw, precision, targets, weapon, ready) ->
        new PlayerPerkState(rs, ru, kc, ou, ofa, ofaw, precision,
            targets.stream().map(UUID::fromString).toList(), weapon, ready)));

    public static final StreamCodec<ByteBuf, PlayerPerkState> STREAM_CODEC =
        ByteBufCodecs.fromCodec(CODEC);

    public static final DeferredRegister<AttachmentType<?>> ATTACHMENT_TYPES =
        DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, Destiny2Mod.MODID);

    public static final Supplier<AttachmentType<PlayerPerkState>> PLAYER_PERK_STATE =
        ATTACHMENT_TYPES.register("player_perk_state",
            () -> AttachmentType.<PlayerPerkState>builder(() -> EMPTY)
                .serialize(CODEC)
                .sync(STREAM_CODEC)
                .build());

    /** 便捷：一敌百目标集合可变副本。 */
    public List<UUID> targetsCopy() {
        return new ArrayList<>(this.oneForAllTargets());
    }
}
