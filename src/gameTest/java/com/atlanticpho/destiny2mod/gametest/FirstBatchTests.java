package com.atlanticpho.destiny2mod.gametest;

import com.atlanticpho.destiny2mod.api.TimelessAPI;
import com.atlanticpho.destiny2mod.api.entity.ShootResult;
import com.atlanticpho.destiny2mod.api.item.IGun;
import com.atlanticpho.destiny2mod.combat.ServerShotClock;
import com.atlanticpho.destiny2mod.combat.ShotContext;
import com.atlanticpho.destiny2mod.component.*;
import com.atlanticpho.destiny2mod.entity.DestinyBullet;
import com.atlanticpho.destiny2mod.entity.shooter.*;
import com.atlanticpho.destiny2mod.equipment.EquipmentGenerator;
import com.atlanticpho.destiny2mod.infusion.InfusionConfig;
import com.atlanticpho.destiny2mod.item.*;
import com.atlanticpho.destiny2mod.menu.InfusionMenu;
import com.atlanticpho.destiny2mod.perk.*;
import com.atlanticpho.destiny2mod.registry.ModRegistry;
import com.mojang.authlib.GameProfile;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder("destiny2mod")
@PrefixGameTestTemplate(false)
public final class FirstBatchTests {
    private static void check(boolean value, String message) {
        if (!value) throw new AssertionError(message);
    }
    private static void near(float value, float expected, String message) {
        check(Math.abs(value - expected) < .001f, message + ": " + value + " != " + expected);
    }
    private static ServerPlayer player(GameTestHelper h) {
        ServerPlayer p = new net.neoforged.neoforge.common.util.FakePlayer(h.getLevel(),
                new GameProfile(UUID.randomUUID(), "D2Regression")) {
            @Override public boolean hasDisconnected() { return false; }
        };
        p.getInventory().clearContent();
        p.setGameMode(GameType.SURVIVAL);
        p.setPos(Vec3.atCenterOf(h.absolutePos(new BlockPos(1, 2, 1))));
        WeaponPerkEvents.clear(p);
        return p;
    }
    private static ItemStack gun(ServerPlayer p, boolean shotgun, String... traits) {
        ItemStack gun = new ItemStack(shotgun ? ModRegistry.MINDBENDERS_GUN.get() : ModRegistry.SWEET_BUSINESS_GUN.get());
        ResourceLocation first = traits.length > 0 ? ResourceLocation.parse("destiny2mod:" + traits[0]) : null;
        ResourceLocation second = traits.length > 1 ? ResourceLocation.parse("destiny2mod:" + traits[1]) : null;
        gun.set(ModDataComponents.WEAPON_PERK_DATA.get(), new WeaponPerkData(null, null, null,
            first == null ? List.of() : List.of(first), 0, second == null ? List.of() : List.of(second), 0,
            List.of(), 0, 0, 0, 0, WeaponPerkData.MasterworkStat.STABILITY, List.of()));
        ShotContext.ensureWeaponId(gun);
        p.getInventory().setItem(p.getInventory().selected, gun);
        return gun;
    }
    private static LivingEntity cow(GameTestHelper h) {
        return h.spawn(EntityType.COW, new BlockPos(2, 2, 2));
    }
    private static void kill(GameTestHelper h, ServerPlayer p, ShotContext shot, boolean precision) {
        LivingEntity target = cow(h);
        check(target.hurt(shot.damageSource(p.damageSources().playerAttack(p), precision), 1000), "gun hit accepted");
        check(!target.isAlive(), "target died");
    }
    private static int kills(ItemStack gun) {
        return gun.get(ModDataComponents.WEAPON_PERK_DATA.get()).masterworkKills();
    }

    @GameTest(template = "empty")
    public static void generatedLightAndPersistence(GameTestHelper h) {
        boolean business = false, mindbender = false;
        for (int i = 0; i < 128; i++) {
            ItemStack item = EquipmentGenerator.generateFixedLight(Rarity.LEGENDARY, SlotType.WEAPON, 1734);
            check(item.get(ModDataComponents.LIGHT_LEVEL.get()) == 1734, "generated gun loses light");
            ShotContext.ensureWeaponId(item);
            ItemStack restored = ItemStack.parseOptional(h.getLevel().registryAccess(), (net.minecraft.nbt.CompoundTag) item.save(h.getLevel().registryAccess()));
            check(restored.get(ModDataComponents.LIGHT_LEVEL.get()) == 1734, "light survives NBT");
            check(ShotContext.weaponId(restored).equals(ShotContext.weaponId(item)), "identity survives NBT");
            business |= item.is(ModRegistry.SWEET_BUSINESS_GUN.get());
            mindbender |= item.is(ModRegistry.MINDBENDERS_GUN.get());
        }
        check(business && mindbender, "both generated gun types exercised");
        h.succeed();
    }

    @GameTest(template = "empty", timeoutTicks = 140)
    public static void killClipRequiresKillAndConsumesWindow(GameTestHelper h) {
        ServerPlayer p = player(h);
        ItemStack gun = gun(p, false, "kill_clip");
        check(WeaponPerkRegistry.getPerk("kill_clip") != null, "perk definitions loaded");
        near(GunDataAccess.perkDamageMultiplier(gun, p), 1, "dormant kill clip");
        WeaponPerkEvents.onReloadFinished(p, gun);
        near(GunDataAccess.perkDamageMultiplier(gun, p), 1, "reload without kill");
        kill(h, p, ShotContext.capture(p, gun), false);
        near(GunDataAccess.perkDamageMultiplier(gun, p), 1, "kill alone does not activate");
        WeaponPerkEvents.onReloadFinished(p, gun);
        near(GunDataAccess.perkDamageMultiplier(gun, p), 1.30f, "one conditional bonus only");
        long until = WeaponPerkEvents.stateFor(p, gun).killClipUntil();
        WeaponPerkEvents.onReloadFinished(p, gun);
        check(WeaponPerkEvents.stateFor(p, gun).killClipUntil() == until, "reload cannot reuse kill");
        h.runAfterDelay(101, () -> {
            near(GunDataAccess.perkDamageMultiplier(gun, p), 1, "buff expires");
            h.succeed();
        });
    }

    @GameTest(template = "empty", timeoutTicks = 140)
    public static void expiredKillDoesNotAuthorizeReload(GameTestHelper h) {
        ServerPlayer p = player(h);
        ItemStack gun = gun(p, true, "kill_clip");
        kill(h, p, ShotContext.capture(p, gun), false);
        h.runAfterDelay(101, () -> {
            WeaponPerkEvents.onReloadFinished(p, gun);
            near(GunDataAccess.perkDamageMultiplier(gun, p), 1, "expired kill window");
            h.succeed();
        });
    }

    @GameTest(template = "empty")
    public static void delayedKillBelongsToOriginalWeapon(GameTestHelper h) {
        ServerPlayer p = player(h);
        ItemStack a = gun(p, true, "rampage", "outlaw");
        ShotContext shot = ShotContext.capture(p, a);
        p.getInventory().setItem(9, a);
        ItemStack b = gun(p, false, "rampage", "outlaw");
        LivingEntity target = cow(h);
        TestBullet bullet = new TestBullet(p, 1000);
        bullet.setShotContext(shot);
        bullet.impact(target, true);
        check(!target.isAlive(), "actual projectile path kills");
        check(kills(a) == 1 && kills(b) == 0, "masterwork belongs to A");
        near(GunDataAccess.perkDamageMultiplier(b, p), 1, "B receives no A rampage");
        check(WeaponPerkEvents.stateFor(p, b).outlawUntil() == 0, "B receives no A precision buff");
        h.succeed();
    }

    @GameTest(template = "empty")
    public static void precisionAndOrdinaryKillsDoNotLeak(GameTestHelper h) {
        ServerPlayer p = player(h);
        ItemStack gun = gun(p, false, "outlaw", "rampage");
        ShotContext shot = ShotContext.capture(p, gun);
        LivingEntity survivor = cow(h);
        survivor.hurt(shot.damageSource(p.damageSources().playerAttack(p), true), 1);
        kill(h, p, shot, false);
        check(WeaponPerkEvents.stateFor(p, gun).outlawUntil() == 0, "previous head hit not reused");
        near(GunDataAccess.perkDamageMultiplier(gun, p), 1.11f, "one rampage stack");
        cow(h).hurt(p.damageSources().playerAttack(p), 1000);
        check(kills(gun) == 1, "melee kill does not count");
        near(GunDataAccess.perkDamageMultiplier(gun, p), 1.11f, "melee does not stack rampage");
        kill(h, p, shot, true);
        check(WeaponPerkEvents.stateFor(p, gun).outlawUntil() > h.getLevel().getGameTime(), "actual precision kill activates outlaw");
        h.succeed();
    }

    @GameTest(template = "empty")
    public static void oneForAllCountsDistinctTargets(GameTestHelper h) {
        ServerPlayer p = player(h);
        ItemStack gun = gun(p, false, "one_for_all");
        ShotContext shot = ShotContext.capture(p, gun);
        LivingEntity a = cow(h), b = cow(h), c = cow(h);
        near(GunDataAccess.perkDamageMultiplier(gun, p), 1, "dormant OFA");
        WeaponPerkEvents.onHit(p, shot, a);
        WeaponPerkEvents.onHit(p, shot, a);
        WeaponPerkEvents.onHit(p, shot, b);
        near(GunDataAccess.perkDamageMultiplier(gun, p), 1, "repeat target doesn't count twice");
        WeaponPerkEvents.onHit(p, shot, c);
        near(GunDataAccess.perkDamageMultiplier(gun, p), 1.35f, "OFA applies exactly once");
        h.succeed();
    }

    @GameTest(template = "empty")
    public static void serverClockAndRejectedShots(GameTestHelper h) {
        AtomicLong now = new AtomicLong(0);
        ServerShotClock clock = new ServerShotClock(now::get);
        check(clock.remainingMillis(100) == 0, "first shot ready");
        clock.accept(100);
        for (int i = 0; i < 1000; i++) check(clock.remainingMillis(100) == 50, "spam never advances clock");
        now.set(49_000_000);
        check(clock.remainingMillis(100) == 1, "early shot rejected");
        now.set(100_000_000);
        check(clock.remainingMillis(100) == 0, "exact deadline accepted");

        ServerPlayer p = player(h);
        ItemStack gun = gun(p, false);
        IGun ig = IGun.getIGunOrNull(gun);
        check(TimelessAPI.getCommonGunIndex(ig.getGunId(gun)).isPresent(), "server gun data loaded");
        ShooterDataHolder data = new ShooterDataHolder();
        data.currentGunItem = p::getMainHandItem;
        data.drawTimestamp = 0;
        LivingEntityShoot shoot = new LivingEntityShoot(p, data, new LivingEntityDrawGun(p, data));
        ig.setCurrentAmmoCount(gun, 3);
        check(shoot.shoot(() -> 0f, () -> 0f, Long.MAX_VALUE) == ShootResult.SUCCESS, "first shot accepts arbitrary ignored timestamp");
        check(ig.getCurrentAmmoCount(gun) == 2, "one shot consumes exactly one");
        check(shoot.shoot(() -> 0f, () -> 0f, Long.MIN_VALUE) == ShootResult.COOL_DOWN, "backward timestamp cannot fire");
        check(shoot.shoot(() -> 0f, () -> 0f, Long.MAX_VALUE) == ShootResult.COOL_DOWN, "forward timestamp cannot fire");
        check(ig.getCurrentAmmoCount(gun) == 2, "rejections consume nothing");
        ShooterDataHolder emptyData = new ShooterDataHolder();
        emptyData.currentGunItem = p::getMainHandItem;
        ig.setCurrentAmmoCount(gun, 0);
        ig.setBulletInBarrel(gun, true);
        LivingEntityShoot emptyShoot = new LivingEntityShoot(p, emptyData, new LivingEntityDrawGun(p, emptyData));
        check(emptyShoot.shoot(() -> 0f, () -> 0f, 0) == ShootResult.NO_AMMO, "stale barrel flag cannot authorize empty shot");
        h.succeed();
    }

    @GameTest(template = "empty")
    public static void survivalInfusionIsSingleTransaction(GameTestHelper h) {
        ServerPlayer p = player(h);
        for (boolean shotgun : new boolean[]{false, true}) {
            ItemStack target = gun(p, shotgun);
            target.set(ModDataComponents.LIGHT_LEVEL.get(), 1200);
            target.set(ModDataComponents.RARITY.get(), Rarity.LEGENDARY);
            ItemStack material = target.copy();
            material.set(ModDataComponents.LIGHT_LEVEL.get(), 1400);
            p.experienceLevel = 100;
            InfusionMenu menu = new InfusionMenu(42, p.getInventory());
            p.containerMenu = menu;
            p.getInventory().setItem(p.getInventory().selected, ItemStack.EMPTY);
            menu.getSlot(0).set(target);
            menu.getSlot(1).set(material);
            menu.getSlot(2).set(new ItemStack(InfusionConfig.materialItem(), InfusionConfig.materialCount() + 1));
            check(menu.getSlot(0).mayPlace(target), "gun accepted by infusion slot");
            menu.infuse(p);
            check(target.get(ModDataComponents.LIGHT_LEVEL.get()) == 1400, "infusion changes light");
            check(menu.getSlot(1).getItem().isEmpty(), "material consumed");
            check(menu.getSlot(2).getItem().getCount() == 1, "exact currency consumed");
            check(p.experienceLevel == 100 - InfusionConfig.xpCost(), "survival XP consumed");
            menu.infuse(p);
            check(p.experienceLevel == 100 - InfusionConfig.xpCost(), "replay does not charge twice");
            check(menu.getSlot(2).getItem().getCount() == 1, "replay preserves currency");
            String returnedId = ShotContext.weaponId(target);
            menu.removed(p);
            check(p.getInventory().items.stream().anyMatch(item -> !item.isEmpty()
                && returnedId.equals(ShotContext.weaponId(item))
                && item.getOrDefault(ModDataComponents.LIGHT_LEVEL.get(), 0) == 1400), "closing returns target");
        }
        h.succeed();
    }

    private static final class TestBullet extends DestinyBullet {
        TestBullet(ServerPlayer p, float damage) { super(p.level(), p, damage, 1, 0, 20); }
        void impact(LivingEntity target, boolean head) {
            onHitEntity(new EntityHitResult(target, target.position().add(0, target.getBbHeight() * (head ? .9 : .2), 0)));
        }
    }

    @GameTest(template = "empty")
    public static void bothGunsHaveServerDataAndFire(GameTestHelper h) {
        for (boolean shotgun : new boolean[]{false, true}) {
            ServerPlayer p = player(h);
            ItemStack gun = gun(p, shotgun);
            IGun ig = IGun.getIGunOrNull(gun);
            check(TimelessAPI.getCommonGunIndex(ig.getGunId(gun)).isPresent(), "missing server gun data: " + ig.getGunId(gun));
            ig.setCurrentAmmoCount(gun, 3);
            ShooterDataHolder data = new ShooterDataHolder();
            data.currentGunItem = p::getMainHandItem;
            data.drawTimestamp = 0;
            LivingEntityShoot shoot = new LivingEntityShoot(p, data, new LivingEntityDrawGun(p, data));
            check(shoot.shoot(() -> 0f, () -> 0f, 0) == ShootResult.SUCCESS, "gun fires: " + ig.getGunId(gun));
            check(ig.getCurrentAmmoCount(gun) == 2, "each gun consumes one round");
        }
        h.succeed();
    }

    @GameTest(template = "empty")
    public static void headMultiplierIsShotSnapshot(GameTestHelper h) {
        ServerPlayer p = player(h);
        ItemStack a = gun(p, true);
        ShotContext actual = ShotContext.capture(p, a);
        ShotContext shot = new ShotContext(actual.shooterId(), actual.weaponId(), actual.weaponSnapshot(), 3, 0);
        p.getInventory().setItem(9, a);
        gun(p, false);
        LivingEntity target = cow(h);
        TestBullet bullet = new TestBullet(p, 1);
        bullet.setShotContext(shot);
        float before = target.getHealth();
        bullet.impact(target, true);
        near(before - target.getHealth(), 3, "projectile uses captured head multiplier");
        h.succeed();
    }

    @GameTest(template = "empty")
    public static void previousSlowShotCannotBeBypassedBySwap(GameTestHelper h) {
        AtomicLong now = new AtomicLong(0);
        ServerShotClock clock = new ServerShotClock(now::get);
        clock.accept(1000);
        now.set(100_000_000);
        check(clock.remainingMillis(50) == 850, "fast weapon cannot erase slow weapon cooldown");
        now.set(1_000_000_000);
        check(clock.remainingMillis(50) == 0, "previous cooldown eventually expires");
        h.succeed();
    }

    @GameTest(template = "empty")
    public static void arrivalToleranceDoesNotAccumulate(GameTestHelper h) {
        AtomicLong now = new AtomicLong(0);
        ServerShotClock clock = new ServerShotClock(now::get);
        int accepted = 0;
        for (int ms = 0; ms <= 10_000; ms++) {
            now.set(ms * 1_000_000L);
            if (clock.remainingMillis(100) == 0) {
                clock.accept(100);
                accepted++;
            }
        }
        check(accepted == 101, "50ms jitter must not increase sustained 10Hz rate: " + accepted);
        h.succeed();
    }

    @GameTest(template = "empty")
    public static void cancelledAndInvalidShotsDoNotMutateAmmo(GameTestHelper h) {
        ServerPlayer p = player(h);
        ItemStack gun = gun(p, false);
        IGun ig = IGun.getIGunOrNull(gun);
        ig.setCurrentAmmoCount(gun, 4);
        ShooterDataHolder data = new ShooterDataHolder();
        data.currentGunItem = p::getMainHandItem;
        data.drawTimestamp = 0;
        LivingEntityShoot shoot = new LivingEntityShoot(p, data, new LivingEntityDrawGun(p, data));
        data.reloadStateType = com.atlanticpho.destiny2mod.api.entity.ReloadState.StateType.EMPTY_RELOAD_FEEDING;
        check(shoot.shoot(() -> 0f, () -> 0f, 0) == ShootResult.IS_RELOADING, "magazine reload rejects fire");
        data.reloadStateType = com.atlanticpho.destiny2mod.api.entity.ReloadState.StateType.NOT_RELOADING;
        data.isBolting = true;
        check(shoot.shoot(() -> 0f, () -> 0f, 0) == ShootResult.IS_BOLTING, "bolt rejects fire");
        data.isBolting = false;
        data.sprintTimeS = 1;
        check(shoot.shoot(() -> 0f, () -> 0f, 0) == ShootResult.IS_SPRINTING, "sprint rejects fire");
        data.sprintTimeS = 0;
        java.util.function.Consumer<com.atlanticpho.destiny2mod.api.event.common.GunShootEvent> cancel = event -> {
            if (event.getShooter() == p) event.setCanceled(true);
        };
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener(net.neoforged.bus.api.EventPriority.HIGHEST,
            false, com.atlanticpho.destiny2mod.api.event.common.GunShootEvent.class, cancel);
        try {
            check(shoot.shoot(() -> 0f, () -> 0f, 0) == ShootResult.FORGE_EVENT_CANCEL, "cancel event rejects fire");
        } finally { net.neoforged.neoforge.common.NeoForge.EVENT_BUS.unregister(cancel); }
        check(ig.getCurrentAmmoCount(gun) == 4 && data.shootTimestamp == -1, "all rejected shots preserve state");
        h.succeed();
    }

    @GameTest(template = "empty")
    public static void invalidInfusionLeavesItemsUntouched(GameTestHelper h) {
        ServerPlayer p = player(h);
        ItemStack target = gun(p, false);
        target.set(ModDataComponents.RARITY.get(), Rarity.LEGENDARY);
        target.set(ModDataComponents.LIGHT_LEVEL.get(), 1200);
        ItemStack material = target.copy();
        material.set(ModDataComponents.LIGHT_LEVEL.get(), 1400);
        InfusionMenu menu = new InfusionMenu(43, p.getInventory());
        p.containerMenu = menu;
        menu.getSlot(0).set(target);
        menu.getSlot(1).set(material);
        menu.getSlot(2).set(new ItemStack(net.minecraft.world.item.Items.DIRT, 64));
        p.experienceLevel = 100;
        menu.infuse(p);
        check(target.get(ModDataComponents.LIGHT_LEVEL.get()) == 1200 && !material.isEmpty(), "wrong currency rejected");
        check(p.experienceLevel == 100, "wrong currency consumes no XP");
        menu.getSlot(2).set(new ItemStack(InfusionConfig.materialItem(), InfusionConfig.materialCount()));
        p.experienceLevel = 0;
        menu.infuse(p);
        check(target.get(ModDataComponents.LIGHT_LEVEL.get()) == 1200 && !menu.getSlot(1).getItem().isEmpty(), "insufficient XP preserves equipment");
        p.containerMenu = p.inventoryMenu;
        p.experienceLevel = 100;
        menu.infuse(p);
        check(target.get(ModDataComponents.LIGHT_LEVEL.get()) == 1200, "closed menu cannot execute");
        h.succeed();
    }

    @GameTest(template = "empty", timeoutTicks = 160)
    public static void survivalReloadConsumesOnlyMissingRounds(GameTestHelper h) {
        ServerPlayer business = player(h), shotgun = player(h);
        ItemStack a = gun(business, false), b = gun(shotgun, true);
        for (ServerPlayer p : new ServerPlayer[]{business, shotgun}) {
            ItemStack stack = p.getMainHandItem();
            IGun.getIGunOrNull(stack).setCurrentAmmoCount(stack, GunDataAccess.magazineSize(stack) - 2);
            AmmoEconomy.addReserve(stack,10);
            GunItem.reload(p, stack);
        }
        for (int tick = 1; tick <= 130; tick++) h.runAfterDelay(tick, () -> {
            GunItem.tickReload(business, a);
            GunItem.tickReload(shotgun, b);
        });
        h.runAfterDelay(131, () -> {
            for (ServerPlayer p : new ServerPlayer[]{business, shotgun}) {
                ItemStack stack = p.getMainHandItem();
                check(IGun.getIGunOrNull(stack).getCurrentAmmoCount(stack) == GunDataAccess.magazineSize(stack), "survival reload fills missing rounds");
                check(AmmoEconomy.count(stack) == (AmmoEconomy.infinite(GunDataAccess.ammoType(stack))?Integer.MAX_VALUE:8), "survival reload consumes exactly two");
                GunItem.tickReload(p, stack);
                check(AmmoEconomy.count(stack) == (AmmoEconomy.infinite(GunDataAccess.ammoType(stack))?Integer.MAX_VALUE:8), "finished reload cannot charge again");
            }
            h.succeed();
        });
    }

    @GameTest(template = "empty", timeoutTicks = 40)
    public static void shotgunPelletsTotalEightyDamage(GameTestHelper h) {
        ServerPlayer p = player(h);
        ItemStack gun = gun(p, true);
        p.setYRot(0);
        p.setXRot(20);
        LivingEntity target = h.spawn(EntityType.COW, new BlockPos(1, 2, 3));
        target.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH).setBaseValue(200);
        target.setHealth(200);
        ((net.minecraft.world.entity.Mob) target).setNoAi(true);
        ShooterDataHolder data = new ShooterDataHolder();
        data.currentGunItem = p::getMainHandItem;
        data.drawTimestamp = 0;
        LivingEntityShoot shoot = new LivingEntityShoot(p, data, new LivingEntityDrawGun(p, data));
        check(shoot.shoot(p::getXRot, p::getYRot, 0) == ShootResult.SUCCESS, "shotgun fired");
        var bullets = h.getLevel().getEntitiesOfClass(DestinyBullet.class,
            p.getBoundingBox().inflate(3), bullet -> bullet.getOwner() == p);
        check(bullets.size() == 9, "one trigger produces nine simultaneous pellets");
        h.runAfterDelay(4, () -> {
            near(200 - target.getHealth(), 80, "all body pellets deal configured total damage without invulnerability loss");
            h.succeed();
        });
    }
}
