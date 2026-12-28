package com.atlanticpho.destiny2mod.enemy.walker;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;

/** Additional shared material salvage only. AmmoEconomy owns ammo, WorkshopLoot owns glimmer,
 * and MonsterDropHandler/ArmorLoot own random equipment. Never repost their events here.
 *
 * Integration contract:
 * - recordContribution AFTER accepted, positive health/armor loss (not attempted raw damage).
 * - call dropSalvage only inside dropCustomDeathLoot, while vanilla captureDrops is active.
 * - guard die BEFORE super.die with the entity's dead flag and isDeathSettled; after super.die,
 *   call finishDeath only when the entity's protected dead flag confirms accepted death.
 * - do not also point getLootTable at these tables: doing both rolls salvage twice.
 *
 * This is a per-unit ledger, not a completed multi-wave activity reward/chest system. NBT
 * markers prevent normal reload/re-entry replay, not crash-atomic world/inventory rollback.
 */
public final class WalkerRewards {
    public static final int CONTRIBUTION_TTL_TICKS = 1200;
    public static final double CONTRIBUTION_RADIUS = 96;
    public static final int MAX_CONTRIBUTORS = 64;
    private static final String DATA = "D2WalkerRewards";
    public static final ResourceKey<LootTable> STANDARD_LOOT = table("rewards/walker/standard");
    public static final ResourceKey<LootTable> ELITE_LOOT = table("rewards/walker/elite");

    public enum Outcome { CLIENT, NOT_IN_DEATH_DROP_HOOK, ALREADY_SETTLED, SUPPRESSED, NO_CONTRIBUTOR, ROLLED }
    public record Contributor(UUID playerId, double acceptedDamage, long lastHitTick) {}

    private static ResourceKey<LootTable> table(String path) {
        return ResourceKey.create(Registries.LOOT_TABLE, ResourceLocation.fromNamespaceAndPath("destiny2mod", path));
    }

    private static CompoundTag data(Mob walker) { return walker.getPersistentData().getCompound(DATA); }
    private static void store(Mob walker, CompoundTag data) { walker.getPersistentData().put(DATA, data); }

    public static boolean isDeathSettled(Mob walker) { return data(walker).getBoolean("DeathSettled"); }
    public static boolean isSalvageSettled(Mob walker) { return data(walker).getBoolean("SalvageSettled"); }
    public static boolean hasContributions(Mob walker) { return !contributions(walker).isEmpty(); }

    /** Read-only snapshot, also usable by a future encounter-wide participation resolver. */
    public static List<Contributor> contributions(Mob walker) {
        CompoundTag entries = data(walker).getCompound("Contributors");
        List<Contributor> result = new ArrayList<>();
        for (String key : entries.getAllKeys()) {
            if (!entries.contains(key, Tag.TAG_COMPOUND)) continue;
            CompoundTag entry = entries.getCompound(key);
            double amount = entry.getDouble("Damage");
            if (!Double.isFinite(amount) || amount <= 0) continue;
            try { result.add(new Contributor(UUID.fromString(key), amount, entry.getLong("LastHit"))); }
            catch (IllegalArgumentException ignored) { /* A malformed save must not invent a participant. */ }
        }
        result.sort(Comparator.comparingLong(Contributor::lastHitTick).reversed()
                .thenComparing(entry -> entry.playerId().toString()));
        return List.copyOf(result.subList(0, Math.min(MAX_CONTRIBUTORS, result.size())));
    }

    public static boolean recordContribution(Mob walker, DamageSource source, double acceptedDamage) {
        if (!(walker.level() instanceof ServerLevel server) || !walker.isAlive() || walker.isRemoved()
                || isDeathSettled(walker) || isSalvageSettled(walker)
                || !Double.isFinite(acceptedDamage) || acceptedDamage <= 0
                || source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)
                || !(source.getEntity() instanceof ServerPlayer player) || !eligiblePlayer(walker, player)) return false;
        CompoundTag root = data(walker);
        var entries=root.getCompound("Contributors");
        long now=server.getGameTime();
        String id=player.getStringUUID();
        var entry=entries.getCompound(id);
        double damage=entry.getDouble("Damage");
        if(!Double.isFinite(damage)||damage<=0||!recent(entry.getLong("LastHit"),now))damage=0;
        if(!entries.contains(id)&&entries.size()>=MAX_CONTRIBUTORS){
            String oldest=null;long tick=Long.MAX_VALUE;
            for(String key:entries.getAllKeys()){
                long last=entries.getCompound(key).getLong("LastHit");
                if(oldest==null||last<tick||last==tick&&key.compareTo(oldest)>0){oldest=key;tick=last;}
            }
            entries.remove(oldest);
        }
        entry.putDouble("Damage",Math.min(1_000_000,damage+acceptedDamage));
        entry.putLong("LastHit",now);
        entries.put(id,entry);
        root.put("Contributors",entries);
        store(walker,root);
        return true;
    }

    public static boolean recent(long lastHitTick, long now) {
        return lastHitTick >= 0 && lastHitTick <= now && now - lastHitTick <= CONTRIBUTION_TTL_TICKS;
    }

    public static boolean eligiblePlayer(Mob walker, ServerPlayer player) {
        return WalkerEncounterSupport.canView(walker, player, CONTRIBUTION_RADIUS)
                && !player.isCreative() && !player.isAlliedTo(walker) && !walker.isAlliedTo(player);
    }

    /** Optional narrow gate for the existing shared reward subscribers, to be integrated by
     * their owner: if (dead instanceof FallenWalkerEntity w && !allowsSharedRewards(w, source)) return.
     * Check event cancellation separately. Do not call a subscriber twice or credit currency here.
     * This deliberately does not test SalvageSettled: LivingDropsEvent follows the custom loot hook.
     */
    public static boolean allowsSharedRewards(Mob walker, DamageSource source) {
        return walker.level() instanceof ServerLevel server && !walker.isRemoved()
                && !isDeathSettled(walker) && server.getGameRules().getBoolean(GameRules.RULE_DOMOBLOOT)
                && !source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)
                && source.getEntity() instanceof ServerPlayer player && eligiblePlayer(walker, player);
    }

    /** Final-hit source is explicit because die runs inside hurt BEFORE a post-hurt hook returns.
     * Projectile DamageSources normally expose their owner via getEntity(), matching AmmoEconomy.
     * Environmental finishes may use a recent, still-present contributor. Cleanup /kill/void
     * never converts an old contribution into a salvage reward.
     */
    @Nullable public static ServerPlayer creditedPlayer(Mob walker, DamageSource source) {
        if (!(walker.level() instanceof ServerLevel server) || source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) return null;
        // A real accepted killing blow is sufficient, even if it was the very first hit.
        // An ineligible player/debug hit must not borrow another player's old contribution.
        if (source.getEntity() instanceof ServerPlayer player) return eligiblePlayer(walker, player) ? player : null;
        for (Contributor contributor : contributions(walker)) {
            if (!recent(contributor.lastHitTick(), server.getGameTime())) continue;
            for (ServerPlayer player : server.players()) {
                if (player.getUUID().equals(contributor.playerId()) && eligiblePlayer(walker, player)) return player;
            }
        }
        return null;
    }

    public static Outcome dropSalvage(Mob walker, DamageSource source) {
        if (!(walker.level() instanceof ServerLevel server)) return Outcome.CLIENT;
        // Requiring the capture context keeps LivingDropsEvent cancellation effective. This API
        // cannot be used as an out-of-band spawn loop after the death animation or from a command.
        if (!walker.isDeadOrDying() || walker.isRemoved() || walker.captureDrops() == null)
            return Outcome.NOT_IN_DEATH_DROP_HOOK;
        if (isSalvageSettled(walker) || isDeathSettled(walker)) return Outcome.ALREADY_SETTLED;
        CompoundTag root = data(walker);
        root.putBoolean("SalvageSettled", true); // Claim before rolling/spawning, even on a denied reward.
        root.putLong("SettledAt", server.getGameTime());
        root.putUUID("EncounterId", WalkerEncounterSupport.encounterId(walker));
        store(walker, root);
        if (!server.getGameRules().getBoolean(GameRules.RULE_DOMOBLOOT)
                || source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) return Outcome.SUPPRESSED;
        ServerPlayer credit = creditedPlayer(walker, source);
        if (credit == null) return Outcome.NO_CONTRIBUTOR;
        WalkerEncounterConfig config = WalkerEncounterSupport.config(walker);
        ResourceKey<LootTable> key = config.eliteRewards() ? ELITE_LOOT : STANDARD_LOOT;
        LootParams params = new LootParams.Builder(server)
                .withParameter(LootContextParams.THIS_ENTITY, walker)
                .withParameter(LootContextParams.ORIGIN, walker.position())
                .withParameter(LootContextParams.DAMAGE_SOURCE, source)
                .withOptionalParameter(LootContextParams.ATTACKING_ENTITY, source.getEntity())
                .withOptionalParameter(LootContextParams.DIRECT_ATTACKING_ENTITY, source.getDirectEntity())
                .withParameter(LootContextParams.LAST_DAMAGE_PLAYER, credit)
                .withLuck(credit.getLuck()).create(LootContextParamSets.ENTITY);
        server.getServer().reloadableRegistries().getLootTable(key)
                .getRandomItems(params, walker.getLootTableSeed(), stack -> com.atlanticpho.destiny2mod.loot.LootDrops.captured(walker,stack));
        return Outcome.ROLLED;
    }

    /** accepted must be the entity's protected dead flag AFTER super.die, not health <= 0.
     * A canceled LivingDeathEvent can leave health at zero without an accepted death.
     * Also call when doMobLoot=false (dropCustomDeathLoot is skipped entirely in that case).
     */
    public static boolean finishDeath(Mob walker, boolean accepted) {
        if (!(walker.level() instanceof ServerLevel) || !accepted || !walker.isDeadOrDying() || isDeathSettled(walker)) return false;
        CompoundTag root = data(walker);
        root.putBoolean("DeathSettled", true);
        root.putBoolean("SalvageSettled", true);
        root.putUUID("EncounterId", WalkerEncounterSupport.encounterId(walker));
        store(walker, root);
        return true;
    }

    private WalkerRewards() {}
}
