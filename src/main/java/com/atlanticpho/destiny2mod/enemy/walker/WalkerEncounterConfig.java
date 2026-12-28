package com.atlanticpho.destiny2mod.enemy.walker;

import java.util.Objects;
import com.atlanticpho.destiny2mod.difficulty.EnemyRank;
import net.minecraft.nbt.CompoundTag;

/** Independent encounter choices: rank never implicitly enables wrecks or rockets.
 * No health multipliers or client model substitutions are applied by this record. */
public record WalkerEncounterConfig(EnemyRank rank, DeathProfile deathProfile,
                                    boolean sideRocketLauncher, boolean bossBar, double bossBarRadius) {
    public enum DeathProfile { STANDARD, RARE_WRECK }

    public static final WalkerEncounterConfig STANDARD =
            new WalkerEncounterConfig(EnemyRank.MINOR, DeathProfile.STANDARD, false, false, 64);
    public static final WalkerEncounterConfig ELITE =
            new WalkerEncounterConfig(EnemyRank.MAJOR, DeathProfile.STANDARD, false, true, 64);
    public static final WalkerEncounterConfig BOSS =
            new WalkerEncounterConfig(EnemyRank.BOSS, DeathProfile.STANDARD, false, true, 96);

    public WalkerEncounterConfig {
        Objects.requireNonNull(rank, "rank");
        Objects.requireNonNull(deathProfile, "deathProfile");
        if (!Double.isFinite(bossBarRadius) || bossBarRadius < 8 || bossBarRadius > 128)
            throw new IllegalArgumentException("Walker boss bar radius must be finite and between 8 and 128 blocks");
    }

    public boolean eliteRewards() { return rank != EnemyRank.MINOR; }

    /** The runtime resource pack has no verified damaged-body / detached-piece geo contract. */
    public void requireSupportedDeathProfile() {
        if (deathProfile == DeathProfile.RARE_WRECK)
            throw new IllegalArgumentException("rare_wreck is unavailable: verified damaged-body geo, detached-leg/turret assets and a wreck renderer are required; the intact Walker model is not a wreck fallback");
    }

    public CompoundTag save() {
        CompoundTag tag = new CompoundTag();
        tag.putString("Rank", rank.getSerializedName());
        tag.putString("DeathProfile", deathProfile.name());
        tag.putBoolean("SideRocketLauncher", sideRocketLauncher);
        tag.putBoolean("BossBar", bossBar);
        tag.putDouble("BossBarRadius", bossBarRadius);
        return tag;
    }

    /** Strict decoding: invalid or unsupported saved profiles must not silently become wrecks. */
    public static WalkerEncounterConfig load(CompoundTag tag) {
        EnemyRank rank = EnemyRank.byName(tag.getString("Rank"));
        if (!rank.getSerializedName().equals(tag.getString("Rank")))
            throw new IllegalArgumentException("Unknown Walker rank: " + tag.getString("Rank"));
        var result=new WalkerEncounterConfig(rank, DeathProfile.valueOf(tag.getString("DeathProfile")),
                tag.getBoolean("SideRocketLauncher"), tag.getBoolean("BossBar"), tag.getDouble("BossBarRadius"));
        result.requireSupportedDeathProfile();
        return result;
    }
}
