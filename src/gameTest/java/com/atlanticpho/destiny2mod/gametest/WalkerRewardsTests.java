package com.atlanticpho.destiny2mod.gametest;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Consumer;
import java.util.stream.Collectors;
import com.mojang.authlib.GameProfile;
import com.google.gson.JsonObject;
import com.atlanticpho.destiny2mod.difficulty.DifficultyConfig;
import com.atlanticpho.destiny2mod.difficulty.EnemyAttachmentTypes;
import com.atlanticpho.destiny2mod.difficulty.EnemyRank;
import com.atlanticpho.destiny2mod.enemy.EnemyEntities;
import com.atlanticpho.destiny2mod.enemy.walker.FallenWalkerEntity;
import com.atlanticpho.destiny2mod.enemy.walker.WalkerEncounterConfig;
import com.atlanticpho.destiny2mod.enemy.walker.WalkerEncounterSupport;
import com.atlanticpho.destiny2mod.enemy.walker.WalkerRewards;
import com.atlanticpho.destiny2mod.light.ModAttachmentTypes;
import com.atlanticpho.destiny2mod.workshop.Workshop;
import com.atlanticpho.destiny2mod.workshop.WorkshopRules;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/** Helper contract tests: no entity hooks/commands/registration are installed by this class.
 * Execute with the existing runWalkerGameTest after the main agent reserves Gradle.
 */
@GameTestHolder("destiny2mod_walker")
@PrefixGameTestTemplate(false)
public final class WalkerRewardsTests {
    private static void check(boolean value, String message) { if (!value) throw new AssertionError(message); }

    private static FallenWalkerEntity walker(GameTestHelper helper) {
        FallenWalkerEntity walker = EnemyEntities.FALLEN_WALKER.get().create(helper.getLevel());
        check(walker != null, "Walker factory");
        walker.setPos(Vec3.atCenterOf(helper.absolutePos(new BlockPos(1, 2, 1))));
        walker.setNoAi(true);
        return walker;
    }

    private static ServerPlayer player(GameTestHelper helper) {
        ServerPlayer player = new FakePlayer(helper.getLevel(), new GameProfile(UUID.randomUUID(), "WalkerRewards")) {
            @Override public boolean hasDisconnected() { return false; }
        };
        player.setPos(Vec3.atCenterOf(helper.absolutePos(new BlockPos(2, 2, 1))));
        player.setGameMode(GameType.SURVIVAL);
        return player;
    }

    /** Keep real ServerLevel membership/tracking, but use NeoForge's supported fake packet
     * listener instead of PlayerList.placeNewPlayer and its unnegotiated login/datapack sync.
     * No production network errors are caught or suppressed by this fixture.
     */
    private static ServerPlayer worldPlayer(GameTestHelper helper, Vec3 position) {
        ServerPlayer player = player(helper);
        player.setPos(position);
        try {
            helper.getLevel().addNewPlayer(player);
            check(helper.getLevel().players().contains(player), "FakePlayer is tracked by the real ServerLevel");
            return player;
        } catch (RuntimeException | Error failure) {
            helper.getLevel().removePlayerImmediately(player, Entity.RemovalReason.DISCARDED);
            throw failure;
        }
    }

    private static int count(Collection<ItemEntity> drops, Item item) {
        return drops.stream().filter(drop -> drop.getItem().is(item)).mapToInt(drop -> drop.getItem().getCount()).sum();
    }

    private static Collection<ItemEntity> capture(FallenWalkerEntity walker) {
        Collection<ItemEntity> drops = new ArrayList<>();
        walker.setHealth(0); // Model the accepted vanilla drop hook, without firing unrelated global kill handlers.
        walker.captureDrops(drops);
        return drops;
    }

    @GameTest(template = "empty")
    public static void standardSalvageOnceWithoutAmmoOrGlimmer(GameTestHelper helper) {
        FallenWalkerEntity walker = walker(helper);
        ServerPlayer player = player(helper);
        DamageSource source = player.damageSources().playerAttack(player);
        check(WalkerRewards.recordContribution(walker, source, 5), "Accepted positive damage recorded");
        check(WalkerRewards.dropSalvage(walker, source) == WalkerRewards.Outcome.NOT_IN_DEATH_DROP_HOOK,
                "A live/uncaptured entity cannot be used to farm loot");
        check(!WalkerRewards.isSalvageSettled(walker), "Invalid call does not consume a real future death");
        int balance = Workshop.balance(player);
        var drops = capture(walker);
        try {
            check(WalkerRewards.dropSalvage(walker, source) == WalkerRewards.Outcome.ROLLED, "Table rolled");
            check(count(drops, Items.IRON_INGOT) >= 2 && count(drops, Items.IRON_INGOT) <= 4, "Standard iron range");
            check(count(drops, Items.COPPER_INGOT) >= 1 && count(drops, Items.REDSTONE) >= 1, "Base salvage present");
            check(drops.stream().allMatch(drop -> drop.getItem().is(Items.IRON_INGOT)
                    || drop.getItem().is(Items.COPPER_INGOT) || drop.getItem().is(Items.REDSTONE)
                    || drop.getItem().is(Workshop.material("enhancement_core"))), "No ammo, guns or duplicate equipment pool");
            int size = drops.size();
            check(WalkerRewards.dropSalvage(walker, source) == WalkerRewards.Outcome.ALREADY_SETTLED && drops.size() == size,
                    "Repeated hook does not add loot");
            check(Workshop.balance(player) == balance && !player.getPersistentData().contains("d2_special_drought")
                    && !player.getPersistentData().contains("d2_heavy_drought"), "Shared currency/ammo state untouched");
            check(!WalkerRewards.finishDeath(walker, false), "Canceled/unaccepted death cannot settle");
            check(WalkerRewards.finishDeath(walker, true) && !WalkerRewards.finishDeath(walker, true), "Accepted death settles once");
        } finally { walker.captureDrops(null); }
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void persistedSettlementAndCanceledDropsDoNotReplay(GameTestHelper helper) {
        FallenWalkerEntity walker = walker(helper);
        ServerPlayer player = player(helper);
        DamageSource source = player.damageSources().playerAttack(player);
        var drops = capture(walker);
        check(WalkerRewards.dropSalvage(walker, source) == WalkerRewards.Outcome.ROLLED, "Direct final hitter is eligible before post-hurt hook");
        drops.clear(); // A canceled LivingDropsEvent discards this captured list, not the settlement marker.
        walker.captureDrops(null);
        FallenWalkerEntity restored = walker(helper);
        restored.load(walker.saveWithoutId(new CompoundTag()));
        Collection<ItemEntity> retry = capture(restored);
        try {
            check(WalkerRewards.isSalvageSettled(restored), "Persistent marker survives entity NBT");
            check(WalkerRewards.dropSalvage(restored, source) == WalkerRewards.Outcome.ALREADY_SETTLED && retry.isEmpty(),
                    "Canceled drops cannot be rerolled by reload/re-entry");
            WalkerRewards.finishDeath(restored, true);
            check(WalkerRewards.isDeathSettled(restored), "Post-death marker independent of animation");
        } finally { restored.captureDrops(null); }
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void mobLootAndCleanupRules(GameTestHelper helper) {
        var rule = helper.getLevel().getGameRules().getRule(GameRules.RULE_DOMOBLOOT);
        boolean previous = rule.get();
        try {
            rule.set(false, helper.getLevel().getServer());
            var walker = walker(helper);
            var player = player(helper);
            check(!WalkerRewards.allowsSharedRewards(walker, player.damageSources().playerAttack(player)),
                    "Shared subscriber gate also respects doMobLoot");
            var drops = capture(walker);
            try {
                check(WalkerRewards.dropSalvage(walker, player.damageSources().playerAttack(player)) == WalkerRewards.Outcome.SUPPRESSED,
                        "doMobLoot=false suppresses helper salvage");
                check(drops.isEmpty(), "No material entities created");
            } finally { walker.captureDrops(null); }
            // Vanilla skips the custom-drop hook altogether when doMobLoot=false.
            var skipped = walker(helper);
            skipped.setHealth(0);
            check(WalkerRewards.finishDeath(skipped, true) && WalkerRewards.isSalvageSettled(skipped),
                    "Accepted deaths without a drop hook still consume settlement");
        } finally { rule.set(previous, helper.getLevel().getServer()); }
        var cleaned = walker(helper);
        var player = player(helper);
        WalkerRewards.recordContribution(cleaned, player.damageSources().playerAttack(player), 10);
        var drops = capture(cleaned);
        try {
            check(WalkerRewards.dropSalvage(cleaned, cleaned.damageSources().fellOutOfWorld()) == WalkerRewards.Outcome.SUPPRESSED,
                    "Cleanup cannot cash out an earlier contribution");
            check(drops.isEmpty(), "No cleanup salvage");
        } finally { cleaned.captureDrops(null); }
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void contributionEligibilityAndBounds(GameTestHelper helper) {
        var walker = walker(helper);
        var player = player(helper);
        var source = player.damageSources().playerAttack(player);
        check(!WalkerRewards.recordContribution(walker, source, 0)
                && !WalkerRewards.recordContribution(walker, source, -1)
                && !WalkerRewards.recordContribution(walker, source, Double.NaN), "Rejected/invalid damage not credited");
        player.setGameMode(GameType.CREATIVE);
        check(!WalkerRewards.recordContribution(walker, source, 10), "Creative attacks do not qualify");
        check(WalkerRewards.creditedPlayer(walker, source) == null && !WalkerRewards.allowsSharedRewards(walker, source),
                "Creative final hit is not an eligible killing blow");
        player.setGameMode(GameType.SPECTATOR);
        check(!WalkerRewards.recordContribution(walker, source, 10), "Spectators do not qualify");
        player.setGameMode(GameType.SURVIVAL);
        player.setPos(walker.getX() + 97, walker.getY(), walker.getZ());
        check(!WalkerRewards.recordContribution(walker, source, 10), "Distant players do not qualify");
        player.setPos(walker.position());
        check(WalkerRewards.recordContribution(walker, source, 3), "Valid contribution");
        check(WalkerRewards.recordContribution(walker, source, 2), "Repeated actual damage accumulates");
        check(WalkerRewards.contributions(walker).getFirst().acceptedDamage() == 5, "Damage sum");
        FallenWalkerEntity restored = walker(helper);
        restored.load(walker.saveWithoutId(new CompoundTag()));
        check(WalkerRewards.contributions(restored).equals(WalkerRewards.contributions(walker)), "Contribution NBT round-trip");
        for (int i = 0; i < WalkerRewards.MAX_CONTRIBUTORS + 3; i++) {
            var another = player(helper);
            WalkerRewards.recordContribution(walker, another.damageSources().playerAttack(another), 1);
        }
        check(WalkerRewards.contributions(walker).size() == WalkerRewards.MAX_CONTRIBUTORS, "Bounded persistent roster");
        check(WalkerRewards.recent(1000, 2200) && !WalkerRewards.recent(999, 2200)
                && !WalkerRewards.recent(2300, 2200) && !WalkerRewards.recent(-1, 0), "TTL boundary and invalid clock values");
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void environmentalDeathWithoutCombatHasNoSalvage(GameTestHelper helper) {
        var walker = walker(helper);
        var drops = capture(walker);
        try {
            check(WalkerRewards.dropSalvage(walker, walker.damageSources().generic()) == WalkerRewards.Outcome.NO_CONTRIBUTOR,
                    "Environmental death is not free encounter loot");
            check(drops.isEmpty(), "No items without a combat contributor");
        } finally { walker.captureDrops(null); }
        helper.succeed();
    }

    /** Integration regression: requires Linnaeus's real entity drop/death hooks, not a manual
     * call to the helper. die is nested inside the first super.hurt; no prior contribution exists.
     */
    @GameTest(template = "empty")
    public static void firstHitLethalAndRepeatedDie(GameTestHelper helper) {
        FallenWalkerEntity walker = walker(helper);
        ServerPlayer player = player(helper);
        DamageSource source = player.damageSources().playerAttack(player);
        check(WalkerRewards.contributions(walker).isEmpty(), "No pre-hit contribution to rescue the test");
        check(helper.getLevel().addFreshEntity(walker), "Walker enters level");
        walker.setHealth(1);
        var area = walker.getBoundingBox().inflate(4);
        Set<UUID> before = helper.getLevel().getEntitiesOfClass(ItemEntity.class, area).stream()
                .map(ItemEntity::getUUID).collect(Collectors.toSet());
        AtomicInteger deathEvents = new AtomicInteger();
        Consumer<LivingDeathEvent> countDeaths = event -> {
            if (event.getEntity() == walker) deathEvents.incrementAndGet();
        };
        NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, false, LivingDeathEvent.class, countDeaths);
        int originalBalance = Workshop.balance(player);
        try {
            check(walker.hurt(source, 10000), "First hit accepted");
            check(walker.isDeadOrDying() && WalkerRewards.isDeathSettled(walker), "Real accepted death settled by entity hook");
            var emitted = helper.getLevel().getEntitiesOfClass(ItemEntity.class, area, drop -> !before.contains(drop.getUUID()));
            check(count(emitted, Items.IRON_INGOT) >= 2 && count(emitted, Items.COPPER_INGOT) >= 1,
                    "First-hit kill receives material loot before post-hurt bookkeeping");
            com.atlanticpho.destiny2mod.workshop.WorkshopLoot.flush(new net.neoforged.neoforge.event.tick.ServerTickEvent.Post(()->true,helper.getLevel().getServer()));
            var currency=helper.getLevel().getEntitiesOfClass(com.atlanticpho.destiny2mod.loot.GlimmerPickupEntity.class,area,e->player.getUUID().equals(e.owner()));
            check(Workshop.balance(player)==originalBalance&&currency.size()==1&&currency.getFirst().amount()==WorkshopRules.server.killGlimmer(),"Exactly one physical kill glimmer reward, no credit before touch");
            int emittedCount = emitted.size();
            int balance = Workshop.balance(player);
            walker.die(source);
            walker.die(source);
            com.atlanticpho.destiny2mod.workshop.WorkshopLoot.flush(new net.neoforged.neoforge.event.tick.ServerTickEvent.Post(()->true,helper.getLevel().getServer()));
            check(helper.getLevel().getEntitiesOfClass(com.atlanticpho.destiny2mod.loot.GlimmerPickupEntity.class,area,e->player.getUUID().equals(e.owner())).size()==1,"repeated death creates no second currency block");
            check(deathEvents.get() == 1, "Repeated die must be guarded BEFORE super.die posts its death event");
            check(Workshop.balance(player) == balance, "Repeated die does not re-credit shared glimmer");
            check(helper.getLevel().getEntitiesOfClass(ItemEntity.class, area, drop -> !before.contains(drop.getUUID())).size() == emittedCount,
                    "Repeated die does not reroll salvage or shared equipment");
        } finally {
            NeoForge.EVENT_BUS.unregister(countDeaths);
            helper.getLevel().getEntitiesOfClass(ItemEntity.class, area, drop -> !before.contains(drop.getUUID())).forEach(ItemEntity::discard);
            helper.getLevel().getEntitiesOfClass(com.atlanticpho.destiny2mod.loot.GlimmerPickupEntity.class,area,e->player.getUUID().equals(e.owner())).forEach(Entity::discard);
            walker.discard();
        }
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void actualDeathWithMobLootDisabledSuppressesSharedGlimmer(GameTestHelper helper) {
        var rule = helper.getLevel().getGameRules().getRule(GameRules.RULE_DOMOBLOOT);
        boolean previous = rule.get();
        FallenWalkerEntity walker = walker(helper);
        ServerPlayer player = player(helper);
        DamageSource source = player.damageSources().playerAttack(player);
        var area = walker.getBoundingBox().inflate(4);
        Set<UUID> before = helper.getLevel().getEntitiesOfClass(ItemEntity.class, area).stream()
                .map(ItemEntity::getUUID).collect(Collectors.toSet());
        AtomicInteger deathEvents = new AtomicInteger();
        Consumer<LivingDeathEvent> countDeaths = event -> {
            if (event.getEntity() == walker) deathEvents.incrementAndGet();
        };
        NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, false, LivingDeathEvent.class, countDeaths);
        int balance = Workshop.balance(player);
        try {
            rule.set(false, helper.getLevel().getServer());
            check(helper.getLevel().addFreshEntity(walker), "Walker enters level for real death");
            walker.setHealth(1);
            check(WalkerRewards.creditedPlayer(walker, source) == player,
                    "Survival killing blow is eligible; doMobLoot alone suppresses the reward");
            // Exercise entity hooks and registered global subscribers; never invoke onKill or finishDeath directly.
            check(walker.hurt(source, 10000), "Real lethal player hit accepted with doMobLoot disabled");
            check(walker.isDeadOrDying() && deathEvents.get() == 1, "Real uncanceled death event reached subscribers");
            check(WalkerRewards.isDeathSettled(walker) && WalkerRewards.isSalvageSettled(walker),
                    "Entity settles death even though vanilla skips custom loot");
            check(Workshop.balance(player) == balance, "Registered WorkshopLoot handler grants no shared glimmer");
            check(helper.getLevel().getEntitiesOfClass(ItemEntity.class, area, drop -> !before.contains(drop.getUUID())).isEmpty(),
                    "Real death emits no salvage or shared reward items");
            rule.set(true, helper.getLevel().getServer());
            walker.die(source);
            walker.die(source);
            check(deathEvents.get() == 1 && Workshop.balance(player) == balance,
                    "Re-enabling loot and repeating die cannot replay a suppressed shared reward");
            check(helper.getLevel().getEntitiesOfClass(ItemEntity.class, area, drop -> !before.contains(drop.getUUID())).isEmpty(),
                    "Re-enabling loot cannot replay suppressed item drops");
        } finally {
            rule.set(previous, helper.getLevel().getServer());
            NeoForge.EVENT_BUS.unregister(countDeaths);
            helper.getLevel().getEntitiesOfClass(ItemEntity.class, area, drop -> !before.contains(drop.getUUID())).forEach(ItemEntity::discard);
            walker.discard();
        }
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void configuredBossAndEliteRetainRankOnRealJoin(GameTestHelper helper) throws ReflectiveOperationException {
        check(helper.getLevel().getServer().isSameThread(), "Configuration fixture runs synchronously on the server thread");
        var rootField = DifficultyConfig.class.getDeclaredField("root");
        rootField.setAccessible(true);
        JsonObject original = (JsonObject) rootField.get(null);
        check(original != null, "Production difficulty configuration was loaded");
        JsonObject empty = original.deepCopy();
        empty.add("fixed_entity_light", new JsonObject());
        empty.add("fixed_dimension_light", new JsonObject());
        ServerPlayer nearby = worldPlayer(helper, Vec3.atCenterOf(helper.absolutePos(new BlockPos(1, 2, 1))));
        nearby.setData(ModAttachmentTypes.PLAYER_HIGH_LIGHT.get(), 1200);
        nearby.setData(ModAttachmentTypes.PLAYER_HIGH_LIGHT_TIME.get(), helper.getLevel().getGameTime());
        try {
            // No scheduling, ticking or waits in this scope: other server tests cannot
            // interleave their joins with this copied, test-only configuration.
            rootField.set(null, empty);
            assertConfiguredRanksOnRealJoin(helper, 0);

            JsonObject fixed = empty.deepCopy();
            String walkerId = net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE
                    .getKey(EnemyEntities.FALLEN_WALKER.get()).toString();
            fixed.getAsJsonObject("fixed_entity_light").addProperty(walkerId, 1200);
            rootField.set(null, fixed);
            assertConfiguredRanksOnRealJoin(helper, 1200);
        } finally {
            try { rootField.set(null, original); }
            finally { helper.getLevel().removePlayerImmediately(nearby, Entity.RemovalReason.DISCARDED); }
        }
        check(rootField.get(null) == original, "Original difficulty configuration object restored");
        helper.succeed();
    }

    private static void assertConfiguredRanksOnRealJoin(GameTestHelper helper, int expectedLight) {
        for (WalkerEncounterConfig config : new WalkerEncounterConfig[] { WalkerEncounterConfig.ELITE, WalkerEncounterConfig.BOSS }) {
            var walker = walker(helper);
            WalkerEncounterSupport.configure(walker, UUID.randomUUID(), config);
            EnemyAttachmentTypes.setLight(walker, 0);
            try {
                check(helper.getLevel().addFreshEntity(walker), "Configured Walker joins level");
                check(EnemyAttachmentTypes.getLight(walker) == expectedLight, expectedLight == 0
                        ? "Empty fixed mappings keep light zero despite nearby player power"
                        : "Real join handler assigned first configured light level 1200");
                check(EnemyAttachmentTypes.getRank(walker) == config.rank(), "Join preserves preconfigured MAJOR/BOSS at light " + expectedLight);
                // Intentionally do not call support.tick: that would hide a broken join handler.
                check(WalkerEncounterSupport.config(walker).bossBar(), "Elite/boss command profile enables boss bar");
            } finally { walker.discard(); }
        }
    }

    @GameTest(template = "empty")
    public static void eliteConfigIsExplicitAndWreckIsUnavailable(GameTestHelper helper) {
        var walker = walker(helper);
        walker.setCustomName(Component.literal("Named ordinary Walker"));
        check(!WalkerEncounterSupport.config(walker).eliteRewards(), "Naming is not an elite flag in this helper");
        UUID encounterId = UUID.randomUUID();
        WalkerEncounterSupport.configure(walker, encounterId, WalkerEncounterConfig.ELITE);
        check(EnemyAttachmentTypes.getRank(walker) == EnemyRank.MAJOR, "Existing rank attachment reused");
        var saved = walker.saveWithoutId(new CompoundTag());
        var restored = walker(helper);
        restored.load(saved);
        check(WalkerEncounterSupport.config(restored).equals(WalkerEncounterConfig.ELITE)
                && WalkerEncounterSupport.encounterId(restored).equals(encounterId), "Config and encounter identity persisted");
        EnemyAttachmentTypes.setRank(restored, EnemyRank.MINOR);
        try (var support = new WalkerEncounterSupport()) {
            support.tick(restored, false);
            check(EnemyAttachmentTypes.getRank(restored) == EnemyRank.MAJOR, "Explicit rank survives a generic join assignment");
        }
        var rare = new WalkerEncounterConfig(EnemyRank.BOSS, WalkerEncounterConfig.DeathProfile.RARE_WRECK, true, true, 64);
        boolean rejected = false;
        try { WalkerEncounterSupport.configure(restored, UUID.randomUUID(), rare); }
        catch (IllegalArgumentException expected) { rejected = expected.getMessage().contains("geo"); }
        check(rejected && WalkerEncounterSupport.config(restored).equals(WalkerEncounterConfig.ELITE),
                "Unavailable wreck rejected before mutation; intact geo is not substituted");
        var player = player(helper);
        var source = player.damageSources().playerAttack(player);
        WalkerRewards.recordContribution(restored, source, 5);
        boolean locked = false;
        try { WalkerEncounterSupport.configure(restored, encounterId, WalkerEncounterConfig.BOSS); }
        catch (IllegalStateException expected) { locked = true; }
        check(locked, "Reward tier cannot change after participation begins");
        var drops = capture(restored);
        try {
            check(WalkerRewards.dropSalvage(restored, source) == WalkerRewards.Outcome.ROLLED, "Elite table loaded");
            int cores = count(drops, Workshop.material("enhancement_core"));
            check(cores >= 1 && cores <= 2 && count(drops, Items.IRON_INGOT) >= 6, "Elite material range");
        } finally { restored.captureDrops(null); }
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void bossBarNearbyMembershipAndCleanup(GameTestHelper helper) {
        var walker = walker(helper);
        WalkerEncounterSupport.configure(walker, UUID.randomUUID(), WalkerEncounterConfig.BOSS);
        ServerPlayer observer = worldPlayer(helper, walker.position());
        try (var support = new WalkerEncounterSupport()) {
            support.tick(walker, true);
            check(support.viewerCount() >= 1, "Nearby observer receives boss bar without contributing damage");
            int nearCount = support.viewerCount();
            check(WalkerEncounterSupport.canView(walker, observer, 96), "Nearby viewer");
            observer.setPos(walker.getX() + 200, walker.getY(), walker.getZ());
            check(!WalkerEncounterSupport.canView(walker, observer, 96), "Leaving radius is ineligible");
            support.tick(walker, true);
            check(support.viewerCount() == nearCount - 1, "Moving away removes the actual observer, without waiting for close");
            support.close();
            check(support.viewerCount() == 0, "Removal/unload cleanup forgets all viewers");
            observer.setPos(walker.position());
            support.tick(walker, true);
            check(support.viewerCount() >= 1, "Re-enter can rebuild membership");
            support.tick(walker, false);
            check(support.viewerCount() == 0, "Transport/inactive state hides bar");
            walker.setHealth(0);
            support.tick(walker, true);
            check(support.viewerCount() == 0, "Death clears bar immediately");
        } finally {
            helper.getLevel().removePlayerImmediately(observer, Entity.RemovalReason.DISCARDED);
        }
        check(WalkerEncounterSupport.healthProgress(300, 600) == 0.5F
                && WalkerEncounterSupport.healthProgress(Float.NaN, 600) == 0
                && WalkerEncounterSupport.healthProgress(900, 600) == 1
                && WalkerEncounterSupport.healthProgress(100, 0) == 0, "Safe normalized boss health");
        helper.succeed();
    }
}
