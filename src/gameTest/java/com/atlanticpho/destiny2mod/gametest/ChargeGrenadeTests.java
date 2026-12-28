package com.atlanticpho.destiny2mod.gametest;

import com.atlanticpho.destiny2mod.api.TimelessAPI;
import com.atlanticpho.destiny2mod.api.entity.IGunOperator;
import com.atlanticpho.destiny2mod.api.item.IGun;
import com.atlanticpho.destiny2mod.combat.*;
import com.atlanticpho.destiny2mod.component.ModDataComponents;
import com.atlanticpho.destiny2mod.entity.*;
import com.atlanticpho.destiny2mod.item.AmmoEconomy;
import com.atlanticpho.destiny2mod.network.message.ClientMessageWeaponCharge;
import com.atlanticpho.destiny2mod.registry.ModRegistry;
import com.atlanticpho.destiny2mod.resource.pojo.data.gun.GunData;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.*;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.*;
import net.neoforged.neoforge.gametest.*;

/** Isolated namespace: temporary test profiles are always restored. */
@GameTestHolder("destiny2mod_chargegrenade")
@PrefixGameTestTemplate(false)
public final class ChargeGrenadeTests {
    private static void check(boolean value,String message){if(!value)throw new AssertionError(message);}
    private static SourceChargeGrenade profile(){return new com.google.gson.Gson().fromJson("""
        {"schema":1,"parameter_source":"minecraft_adapter","crystal_count":5,"crystal_spacing":0.85,
         "crystal_lifetime_ticks":200,"crystal_health":6,"freeze_ticks":40,"freeze_radius":3.5,
         "shatter_radius":3,"shatter_damage":8,"uncharged_crystal_multiplier":3,
         "rapid_shatter_count":3,"rapid_shatter_window_ticks":40,"refill_rounds":1}
        """,SourceChargeGrenade.class);}
    @GameTest(template="empty",timeoutTicks=80)
    public static void installedSalvationDispatchesBothPhysicalBranchesAndConsumesOnce(GameTestHelper h) throws Exception {
        var item=ModRegistry.GENERATED_GUNS.get("weapon_370712896");
        check(item!=null,"latest Salvation item was not registered");
        var clockField=WeaponChargeService.Session.class.getDeclaredField("clock");clockField.setAccessible(true);
        var branchField=MountaintopGrenade.class.getDeclaredField("chargedCrystal");branchField.setAccessible(true);
        for(boolean full:new boolean[]{false,true}) {
            var player=new net.neoforged.neoforge.common.util.FakePlayer(h.getLevel(),
                new com.mojang.authlib.GameProfile(java.util.UUID.randomUUID(),full?"SalvationFull":"SalvationTap"));
            player.setPos(Vec3.atBottomCenterOf(h.absolutePos(new BlockPos(2,50,2))));
            var stack=new ItemStack(item.value());ShotContext.ensureWeaponId(stack);stack.set(ModDataComponents.GUN_AMMO.get(),2);
            player.getInventory().setItem(0,stack);player.getInventory().selected=0;
            var op=IGunOperator.fromLivingEntity(player);op.getDataHolder().currentGunItem=player::getMainHandItem;
            var gun=IGun.getIGunOrNull(stack);var profile=WeaponChargeProfile.of(stack);
            check(profile!=null&&profile.fireOnRelease&&SourceChargeGrenade.of(stack)!=null,"installed config lost charged-crystal dispatch");
            var request=new ClientMessageWeaponCharge(java.util.UUID.randomUUID().toString(),true,gun.getGunId(stack),0,ShotContext.weaponId(stack));
            request.apply(player);check(op.getDataHolder().chargeSession!=null,"actual Salvation charge was rejected");
            var now=new java.util.concurrent.atomic.AtomicLong();var clock=new WeaponChargeClock(now::get);clock.begin(request.request(),profile.duration(stack));
            clockField.set(op.getDataHolder().chargeSession,clock);
            now.set(profile.duration(stack)*(full?1_000_000L:200_000L));
            new ClientMessageWeaponCharge(request.request(),false,request.gunId(),0,request.instance()).apply(player);
            var shot=new com.atlanticpho.destiny2mod.network.message.ClientMessagePlayerShoot(0,null,false,request.gunId(),0,request.instance());
            shot.apply(player);
            check(gun.getCurrentAmmoCount(stack)==1,"actual release did not consume exactly one round");
            var entities=new java.util.ArrayList<MountaintopGrenade>();
            for(var entity:h.getLevel().getAllEntities())if(entity instanceof MountaintopGrenade grenade&&grenade.getOwner()==player)entities.add(grenade);
            check(entities.size()==1,"actual release did not create exactly one physical grenade");
            check(branchField.getBoolean(entities.get(0))==full,"accepted charge fraction was lost before grenade launch");
            check(op.getDataHolder().shotChargeFraction==0,"accepted shot left charge state for a later gun");
            shot.apply(player);check(gun.getCurrentAmmoCount(stack)==1,"replayed release consumed a second round");
            for(var entity:entities)entity.discard();WeaponChargeService.cancel(player);
        }
        com.atlanticpho.destiny2mod.Destiny2Mod.LOGGER.info("SALVATION_INSTALLED_BRANCHES_PASS");h.succeed();
    }
    @GameTest(template="empty",timeoutTicks=80)
    public static void releaseSelectsServerChargeAndCrystalsFreezeShatterRefill(GameTestHelper h) throws Exception {
        var level=h.getLevel();var profile=profile();
        var player=new net.neoforged.neoforge.common.util.FakePlayer(level,
            new com.mojang.authlib.GameProfile(java.util.UUID.randomUUID(),"ChargeGrenadeTest"));
        Vec3 origin=Vec3.atBottomCenterOf(h.absolutePos(new BlockPos(8,22,8)));
        player.setPos(origin.add(0,0,-10));
        var stack=new ItemStack(ModRegistry.MOUNTAINTOP_GUN.get());ShotContext.ensureWeaponId(stack);
        stack.set(ModDataComponents.GUN_AMMO.get(),1);stack.set(ModDataComponents.GUN_RESERVE.get(),2);
        player.getInventory().setItem(0,stack);player.getInventory().selected=0;
        var op=IGunOperator.fromLivingEntity(player);op.getDataHolder().currentGunItem=player::getMainHandItem;
        var gun=IGun.getIGunOrNull(stack);var data=TimelessAPI.getCommonGunIndex(gun.getGunId(stack)).orElseThrow().getGunData();
        var triggerField=GunData.class.getDeclaredField("chargeTrigger");triggerField.setAccessible(true);var oldTrigger=triggerField.get(data);
        var profileField=GunData.class.getDeclaredField("sourceChargeGrenade");profileField.setAccessible(true);var oldProfile=profileField.get(data);
        var trigger=new com.google.gson.Gson().fromJson("{\"schema\":1,\"duration_ms\":1000,\"fire_on_release\":true}",WeaponChargeProfile.class);
        var made=new java.util.ArrayList<StasisCrystalEntity>();net.minecraft.world.entity.monster.Zombie target=null;
        try {
            triggerField.set(data,trigger);profileField.set(data,profile);
            var begin=new ClientMessageWeaponCharge("release-test",true,gun.getGunId(stack),0,ShotContext.weaponId(stack));begin.apply(player);
            check(op.getDataHolder().chargeSession!=null,"release-charge did not begin");
            var now=new java.util.concurrent.atomic.AtomicLong();var clock=new WeaponChargeClock(now::get);clock.begin(begin.request(),1000);
            var clockField=WeaponChargeService.Session.class.getDeclaredField("clock");clockField.setAccessible(true);clockField.set(op.getDataHolder().chargeSession,clock);
            now.set(500_000_000);check(!WeaponChargeService.ready(player),"holding prematurely authorized firing");
            var release=new ClientMessageWeaponCharge(begin.request(),false,begin.gunId(),0,begin.instance());release.apply(player);
            now.set(2_000_000_000);release.apply(player);
            double fraction=WeaponChargeService.consumeForShot(player);
            check(fraction==.5&&!SourceChargeGrenade.charged(fraction),"late/replayed release changed partial charge to full");
            check(!WeaponChargeService.ready(player),"consumed release could be replayed");
            begin.apply(player);var fullClock=new WeaponChargeClock(now::get);fullClock.begin(begin.request(),1000);
            clockField.set(op.getDataHolder().chargeSession,fullClock);now.addAndGet(1_000_000_000);
            check(!WeaponChargeService.ready(player),"full hold auto-fired instead of awaiting release");release.apply(player);
            check(SourceChargeGrenade.charged(WeaponChargeService.consumeForShot(player)),"full release selected uncharged branch");
            for(int x=-4;x<=4;x++)for(int z=-2;z<=3;z++)level.setBlock(BlockPos.containing(origin).offset(x,-1,z),Blocks.STONE.defaultBlockState(),3);
            target=EntityType.ZOMBIE.create(level);target.setPos(origin.add(0,0,2));target.setNoAi(true);level.addFreshEntity(target);
            var projectile=new MountaintopGrenade(ModRegistry.MOUNTAINTOP_GRENADE.get(),level);projectile.setPos(origin);projectile.setDeltaMovement(0,0,1);
            int count=StasisCrystalCombat.chargedImpact(level,projectile,player,origin.add(0,.04,0),profile);
            made.addAll(level.getEntitiesOfClass(StasisCrystalEntity.class,new AABB(origin,origin).inflate(4)));
            check(count==5&&made.size()==5,"full branch did not create five solid temporary crystal entities");
            check(StasisCrystalCombat.frozen(target),"charged impact failed to freeze a nearby enemy");
            var pre=new net.neoforged.neoforge.event.tick.EntityTickEvent.Pre(target);StasisCrystalCombat.tick(pre);
            check(!pre.isCanceled(),"freeze must preserve base status/death ticks");
            var frozenPosition=target.position();target.move(net.minecraft.world.entity.MoverType.SELF,new Vec3(1,0,0));
            check(target.position().equals(frozenPosition),"frozen mob physically moved");
            var shot=ShotContext.capture(player,stack);var source=shot.damageSource(level.damageSources().playerAttack(player),false);
            stack.set(ModDataComponents.GUN_AMMO.get(),0);
            for(int i=0;i<3;i++)check(made.get(i).hurt(source,profile.crystalHealth),"crystal rejected damage");
            check(gun.getCurrentAmmoCount(stack)==1&&AmmoEconomy.count(stack)==1,"rapid shatter did not transfer exactly one reserve round");
            check(!made.get(0).hurt(source,99),"destroyed crystal triggered twice");
            // ServerLevel owns tickCount advancement, not Entity.tick().
            var expiring=made.get(3);expiring.tickCount=profile.crystalLifetimeTicks;expiring.tick();
            check(!expiring.isAlive(),"temporary crystal survived its lifetime");
            check(level.getBlockState(BlockPos.containing(origin).below()).is(Blocks.STONE),"construct altered terrain");
            com.atlanticpho.destiny2mod.Destiny2Mod.LOGGER.info("CHARGE_GRENADE_RUNTIME_PASS");
        } finally {
            triggerField.set(data,oldTrigger);profileField.set(data,oldProfile);WeaponChargeService.cancel(player);
            for(var crystal:made)crystal.discard();if(target!=null)target.discard();
        }
        h.succeed();
    }
}
