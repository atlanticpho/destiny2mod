package com.atlanticpho.destiny2mod.gametest;

import com.atlanticpho.destiny2mod.api.entity.IGunOperator;
import com.atlanticpho.destiny2mod.api.entity.ShootResult;
import com.atlanticpho.destiny2mod.combat.ShotContext;
import com.atlanticpho.destiny2mod.component.ModDataComponents;
import com.atlanticpho.destiny2mod.component.WeaponPerkData;
import com.atlanticpho.destiny2mod.item.GunDataAccess;
import com.atlanticpho.destiny2mod.item.GunItem;
import com.atlanticpho.destiny2mod.light.ModAttachmentTypes;
import java.util.UUID;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.*;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.gametest.*;

@GameTestHolder("destiny2mod_reloaddeadline")
@PrefixGameTestTemplate(false)
public final class SourceReloadDeadlineTests {
    // Ordinary whole-magazine content contracts. Bow re-nock and native
    // per-round phases retain their own consumers and are excluded here.
    private static final java.util.Set<Long> EXPECTED_SOURCE_HASHES = java.util.Set.of(
        370712896L,531591352L,531591353L,
        1310413524L,1310413525L,1345867570L,1363238943L,1392919471L,
        1393021133L,1393021134L,1393021135L,1594120904L,1946491241L,
        2037589099L,2213848862L,2213848863L,2399110176L,
        2605790032L,2605790033L,2605790034L,2694044460L,2694044461L,2694044462L,
        2907129557L,2936850734L,2936850735L,2990047042L,
        3185293912L,3185293913L,3185293914L,3185293915L,
        3246523828L,3246523829L,3246523831L,
        3281285075L,3354242550L,3361694400L,3361694401L,3361694402L,3361694403L,
        3504336176L,3627718344L,3993415705L,4103414242L,4230965989L);
    private static void check(boolean value, String text) { if (!value) throw new AssertionError(text); }

    /** Isolated server clock port: move only this player's frozen plan as a
     * unit. The actual client fixture never modifies any timestamp. */
    static void moveToPhase(net.minecraft.server.level.ServerPlayer player,String phase,boolean before) {
        var plan=player.getPersistentData().getCompound("d2_magazine_reload");long now=player.level().getGameTime();
        if(!plan.contains(phase)){player.setData(ModAttachmentTypes.GUN_RELOAD_UNTIL.get(),now+(before?1:0));return;}
        long delta=now+(before?1:0)-plan.getLong(phase);
        for(String field:new String[]{"start","feed","ready","end"})plan.putLong(field,plan.getLong(field)+delta);
        player.setData(ModAttachmentTypes.GUN_RELOAD_UNTIL.get(),plan.getLong("ready"));
    }

    @GameTest(template="empty", timeoutTicks=100)
    public static void cancelInputSettlesDueMagazineFeedBeforePlayerTick(GameTestHelper h) {
        int cases=0;
        for (var item : BuiltInRegistries.ITEM) {
            if (!(item instanceof GunItem gun)) continue;
            if (item instanceof com.atlanticpho.destiny2mod.item.SourceSwordItem) continue; // Reserve-backed melee has no magazine feed.
            var stack=new ItemStack(item);gun.initializeStoredComponents(stack);
            var definition=GunDataAccess.gunData(stack).orElse(null);
            if(definition==null || definition.getSegmentedReload()!=null
                || definition.getBolt()==com.atlanticpho.destiny2mod.resource.pojo.data.gun.Bolt.MANUAL_ACTION)continue;
            var player=new net.neoforged.neoforge.common.util.FakePlayer(h.getLevel(),
                new com.mojang.authlib.GameProfile(UUID.randomUUID(),"ReloadCancel"));
            ShotContext.ensureWeaponId(stack);stack.set(ModDataComponents.GUN_AMMO.get(),0);
            int capacity=GunDataAccess.magazineSize(stack);
            stack.set(ModDataComponents.GUN_RESERVE.get(),capacity);
            player.getInventory().setItem(0,stack);player.getInventory().selected=0;
            var operator=IGunOperator.fromLivingEntity(player);
            operator.getDataHolder().currentGunItem=player::getMainHandItem;
            GunItem.reload(player,stack);
            moveToPhase(player,"feed",true);
            operator.cancelReload();
            check(gun.getCurrentAmmoCount(stack)==0,"Early explicit cancellation must not invent ammunition: "+gun.getGunId(stack)
                +" ammo="+gun.getCurrentAmmoCount(stack)+" capacity="+capacity);
            GunItem.reload(player,stack);
            moveToPhase(player,"feed",false);
            operator.cancelReload();
            check(gun.getCurrentAmmoCount(stack)==capacity,"Due feed lost to cancel input: "+gun.getGunId(stack));
            int reserve=stack.getOrDefault(ModDataComponents.GUN_RESERVE.get(),0);
            operator.cancelReload();GunItem.tickReload(player,stack);
            check(gun.getCurrentAmmoCount(stack)==capacity
                &&stack.getOrDefault(ModDataComponents.GUN_RESERVE.get(),0)==reserve,"Completion must be idempotent");
            player.getInventory().clearContent();cases++;
        }
        check(cases>20,"Common magazine coverage unexpectedly small: "+cases);
        com.mojang.logging.LogUtils.getLogger().info("[SourceReloadDeadline] PASS {} magazine weapons: before/at completion cancel without regular tick, once-only feed",cases);
        h.succeed();
    }

    @GameTest(template="empty", timeoutTicks=100)
    public static void ownedTablesFeedAtDeadlineWithDynamicSpeed(GameTestHelper h) {
        int weapons = 0, cases = 0;
        var sourceOwners = new java.util.TreeMap<Long,java.util.List<String>>();
        for (var item : BuiltInRegistries.ITEM) {
            if (!(item instanceof GunItem gun)) continue;
            var prototype = new ItemStack(item); gun.initializeStoredComponents(prototype);
            if (!Double.isFinite(GunDataAccess.originalReloadSeconds(prototype))
                    || !GunDataAccess.hasNativeMagazineCompletion(prototype)) continue;
            long sourceHash=GunDataAccess.gunData(prototype).orElseThrow().getSourceInventoryHash();
            sourceOwners.computeIfAbsent(sourceHash,ignored->new java.util.ArrayList<>())
                .add(BuiltInRegistries.ITEM.getKey(item).toString());
            weapons++;
            for (boolean tactical : new boolean[]{false,true}) for (int tier : new int[]{0,10}) {
                var player = new net.neoforged.neoforge.common.util.FakePlayer(h.getLevel(),
                    new com.mojang.authlib.GameProfile(UUID.randomUUID(),"ReloadClock"));
                var stack = prototype.copy(); ShotContext.ensureWeaponId(stack);
                int capacity = GunDataAccess.magazineSize(stack), initial = tactical ? Math.min(1,capacity-1) : 0;
                String label="weapon="+BuiltInRegistries.ITEM.getKey(item)+" tactical="+tactical+" tier="+tier+" capacity="+capacity;
                int expectedReserve=com.atlanticpho.destiny2mod.item.AmmoEconomy.infinite(GunDataAccess.ammoType(stack))?capacity:initial;
                stack.set(ModDataComponents.GUN_AMMO.get(),initial);
                gun.setBulletInBarrel(stack,false);
                stack.set(ModDataComponents.GUN_RESERVE.get(),capacity);
                var perks = WeaponPerkData.empty().withMasterworkStat(WeaponPerkData.MasterworkStat.RELOAD);
                stack.set(ModDataComponents.WEAPON_PERK_DATA.get(),perks);
                double original = GunDataAccess.originalReloadSeconds(stack);
                int normalTicks = GunDataAccess.reloadTicks(stack,player);
                stack.set(ModDataComponents.WEAPON_PERK_DATA.get(),perks.withMasterwork(tier,0,0));
                check(GunDataAccess.originalReloadSeconds(stack)==original,"Speed must not change original clock");
                int expected = GunDataAccess.reloadTicks(stack,player);
                if (tier==10) check(expected<normalTicks,"Real reload masterwork must shorten gameplay deadline");
                player.getInventory().setItem(0,stack);player.getInventory().selected=0;
                var operator=IGunOperator.fromLivingEntity(player);var holder=operator.getDataHolder();
                holder.currentGunItem=player::getMainHandItem;
                GunItem.reload(player,stack);
                check(stack.get(ModDataComponents.GUN_RELOAD_DURATION.get())==expected,"Server sends actual modified duration");
                int expectedFeed=GunDataAccess.magazineFeedTicks(stack,expected),expectedReady=GunDataAccess.magazineReadyTicks(stack,expected);
                var plan=player.getPersistentData().getCompound("d2_magazine_reload");
                check(plan.getLong("feed")==player.level().getGameTime()+expectedFeed
                    &&plan.getLong("end")==player.level().getGameTime()+expected
                    &&player.getData(ModAttachmentTypes.GUN_RELOAD_UNTIL.get())==player.level().getGameTime()+expectedReady,
                    "Owned content independently governs feed/readiness/full server deadlines");
                moveToPhase(player,"feed",true);
                holder.reloadStateType=gun.tickReload(holder,stack,player).getStateType();
                check(stack.get(ModDataComponents.GUN_AMMO.get())==initial,"No feed before original insertion deadline");
                if (GunDataAccess.gunData(stack).orElseThrow().getSourceInventoryHash()==4230965989L)
                    check(operator.shoot(()->0f,()->0f)==ShootResult.IS_RELOADING,"Real attack remains locked before completion");
                moveToPhase(player,"feed",false);
                holder.reloadStateType=gun.tickReload(holder,stack,player).getStateType();
                check(stack.get(ModDataComponents.GUN_AMMO.get())==capacity,label+" feed on exact insertion deadline; ammo="+stack.get(ModDataComponents.GUN_AMMO.get()));
                check(stack.get(ModDataComponents.GUN_RESERVE.get())==expectedReserve,
                    label+" reserve="+stack.get(ModDataComponents.GUN_RESERVE.get())+" expected="+expectedReserve+" (primary reserves are infinite)");
                if(expectedFeed<expectedReady){
                    check(holder.reloadStateType.isReloading(),"Filled magazine remains blocked until independent readiness");
                    if(sourceHash==4230965989L)check(operator.shoot(()->0f,()->0f)==ShootResult.IS_RELOADING,"Real filled-magazine attack waits for readiness");
                    moveToPhase(player,"ready",true);holder.reloadStateType=gun.tickReload(holder,stack,player).getStateType();
                    check(holder.reloadStateType.isReloading()&&stack.get(ModDataComponents.GUN_AMMO.get())==capacity,"Readiness remains locked on its preceding tick");
                }
                moveToPhase(player,"ready",false);holder.reloadStateType=gun.tickReload(holder,stack,player).getStateType();
                check(!holder.reloadStateType.isReloading(),"Gameplay attack lock ends at readiness independently of full clip tail");
                GunItem.tickReload(player,stack);
                check(stack.get(ModDataComponents.GUN_RESERVE.get())==expectedReserve,label+" deadline is idempotent");
                if (GunDataAccess.gunData(stack).orElseThrow().getSourceInventoryHash()==4230965989L) {
                    check(operator.shoot(()->0f,()->0f)==ShootResult.SUCCESS,"Real shot accepted at completion");
                    check(stack.get(ModDataComponents.GUN_AMMO.get())==capacity-1,"Accepted shot consumes fed round");
                }
                player.getInventory().clearContent();cases++;
            }
        }
        check(sourceOwners.keySet().equals(EXPECTED_SOURCE_HASHES)&&cases==weapons*4,
            "Owned table coverage changed: sources="+sourceOwners.size()+" registered="+weapons+" cases="+cases+" owners="+sourceOwners);
        var aliases=sourceOwners.entrySet().stream().filter(e->e.getValue().size()>1).toList();
        com.mojang.logging.LogUtils.getLogger().info(
            "[SourceReloadDeadline] PASS {} unique owned tables / {} unique boundaries; all {} registered items / {} boundaries; real Commem attack lock/unlock; aliases={}",
            sourceOwners.size(),sourceOwners.size()*4,weapons,cases,aliases);
        h.succeed();
    }
}
