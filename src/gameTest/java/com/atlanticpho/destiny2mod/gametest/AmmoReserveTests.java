package com.atlanticpho.destiny2mod.gametest;

import com.atlanticpho.destiny2mod.component.*;
import com.atlanticpho.destiny2mod.item.*;
import com.atlanticpho.destiny2mod.entity.AmmoPickupEntity;
import com.atlanticpho.destiny2mod.enemy.EnemyEntities;
import com.atlanticpho.destiny2mod.event.WeaponAmmoPickupEvent;
import com.atlanticpho.destiny2mod.registry.ModRegistry;
import com.mojang.authlib.GameProfile;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.*;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.gametest.*;
import java.util.UUID;
import java.util.function.Consumer;

@GameTestHolder("destiny2mod")
@PrefixGameTestTemplate(false)
public final class AmmoReserveTests {
    private static void check(boolean value,String message){if(!value)throw new AssertionError(message);}
    private static ServerPlayer player(GameTestHelper h){
        var p=new FakePlayer(h.getLevel(),new GameProfile(UUID.randomUUID(),"AmmoTest")){
            @Override public boolean hasDisconnected(){return false;}
        };
        p.getInventory().clearContent();p.setGameMode(GameType.SURVIVAL);
        p.setPos(Vec3.atCenterOf(h.absolutePos(new BlockPos(1,2,1))));return p;
    }
    private static ItemStack shotgun(ServerPlayer player,int slot){
        var stack=new ItemStack(ModRegistry.MINDBENDERS_GUN.get());player.getInventory().setItem(slot,stack);
        check(GunDataAccess.ammoType(stack)==AmmoType.SPECIAL,"shotgun must consume special ammo");return stack;
    }
    private static AmmoPickupEntity brick(GameTestHelper h,ServerPlayer player,AmmoType type){
        var entity=new AmmoPickupEntity(EnemyEntities.AMMO_PICKUP.get(),h.getLevel());entity.configure(type,1);entity.setPos(player.position());
        var tag=new CompoundTag();entity.saveWithoutId(tag);tag.putInt("PickupDelay",0);entity.load(tag);entity.setNoGravity(true);return entity;
    }
    @GameTest(template="empty")
    public static void allCarriedCopiesIndependentAndFullInventory(GameTestHelper h){
        var p=player(h);var held=shotgun(p,0);var bag=shotgun(p,15);var offhand=shotgun(p,40);var armor=shotgun(p,37);
        for(int i=0;i<36;i++)if(p.getInventory().getItem(i).isEmpty())p.getInventory().setItem(i,new ItemStack(Items.STONE,64));
        AmmoEconomy.addReserve(held,17);bag.set(ModDataComponents.GUN_AMMO.get(),1);
        check(AmmoEconomy.pickup(p,AmmoType.SPECIAL,1),"full inventory still receives supplies");
        check(AmmoEconomy.count(held)==18&&AmmoEconomy.count(bag)==4&&AmmoEconomy.count(offhand)==4&&AmmoEconomy.count(armor)==4,"all carried instances gain independently");
        check(bag.get(ModDataComponents.GUN_AMMO.get())==1,"normal pickup does not fill magazine");
        check(AmmoEconomy.consume(bag,3)==3&&AmmoEconomy.count(bag)==1&&AmmoEconomy.count(held)==18,"spending one weapon cannot debit another");
        h.succeed();
    }
    @GameTest(template="empty")
    public static void instancePickupHookAndProfiles(GameTestHelper h){
        var p=player(h);var a=shotgun(p,0);var b=shotgun(p,9);
        Consumer<WeaponAmmoPickupEvent> listener=e->{if(e.getWeapon()==b)e.setAmount(e.getAmount()*2);};
        NeoForge.EVENT_BUS.addListener(listener);
        try{AmmoEconomy.pickup(p,AmmoType.SPECIAL,1);}finally{NeoForge.EVENT_BUS.unregister(listener);}
        check(AmmoEconomy.count(a)==4&&AmmoEconomy.count(b)==8,"perk pickup amount belongs to one weapon");
        var rocket=WeaponReserveRules.defaults(AmmoType.HEAVY,"rocket_launcher",1);
        var mg=WeaponReserveRules.defaults(AmmoType.HEAVY,"machine_gun",50);
        var trace=WeaponReserveRules.defaults(AmmoType.SPECIAL,"trace_rifle",100);
        check(rocket.capacity()==7&&rocket.pickup()==2&&mg.capacity()==300&&mg.pickup()==75&&trace.pickup()==50,"weapon families have distinct supply profiles");h.succeed();
    }
    @GameTest(template="empty")
    public static void rejectedPickupKeepsBrickAndSingleConsumption(GameTestHelper h){
        var p=player(h);var q=player(h);var a=shotgun(p,0);var b=shotgun(q,0);AmmoEconomy.addReserve(a,AmmoEconomy.cap(a));
        var brick=brick(h,p,AmmoType.SPECIAL);
        check(!brick.tryPickup(p)&&!brick.isRemoved(),"full weapons leave brick on ground");
        check(brick.tryPickup(q)&&brick.isRemoved()&&AmmoEconomy.count(b)==4,"eligible second player consumes brick");
        AmmoEconomy.consume(a,4);check(!brick.tryPickup(p)&&AmmoEconomy.count(a)==14,"consumed entity cannot benefit another player");
        check(!brick(h,p,AmmoType.HEAVY).tryPickup(p),"wrong ammo type never fills special guns");h.succeed();
    }
    @GameTest(template="empty")
    public static void reservesPersistAndCapacityRefundConserves(GameTestHelper h){
        var p=player(h);var a=shotgun(p,0);check(AmmoEconomy.count(a)==0,"new special guns do not manufacture reserve rounds");
        AmmoEconomy.addReserve(a,18);AmmoEconomy.refundReserve(a,2);
        var restored=ItemStack.parseOptional(h.getLevel().registryAccess(),(CompoundTag)a.save(h.getLevel().registryAccess()));
        check(AmmoEconomy.count(restored)==20,"saved gun retains its own reserve including returned rounds");
        check(AmmoEconomy.addReserve(restored,4)==0,"temporary refunded overflow cannot accept more");
        check(AmmoEconomy.consume(restored,3)==3&&AmmoEconomy.addReserve(restored,4)==1,"overflow is spent then normal cap enforced");
        check(AmmoEconomy.count(a)==20,"copy does not share mutable reserve state");h.succeed();
    }
    @GameTest(template="empty")
    public static void brickSaveDelayLifetimeAndLegacyConversion(GameTestHelper h){
        var p=player(h);var a=shotgun(p,0);var original=brick(h,p,AmmoType.HEAVY);var tag=new CompoundTag();original.saveWithoutId(tag);
        tag.putInt("PickupDelay",12);tag.putInt("Age",5999);
        var loaded=new AmmoPickupEntity(EnemyEntities.AMMO_PICKUP.get(),h.getLevel());loaded.load(tag);
        check(loaded.ammoType()==AmmoType.HEAVY&&!loaded.tryPickup(p),"save retains type and pickup delay");loaded.tick();check(loaded.isRemoved(),"save retains lifetime");
        var legacy=new ItemStack(ModRegistry.GREEN_AMMO.get(),9);var bounds=p.getBoundingBox().inflate(3);
        long before=h.getLevel().getEntitiesOfClass(AmmoPickupEntity.class,bounds).size();
        AmmoEconomy.convertLegacy(h.getLevel(),p.position(),legacy);
        check(legacy.isEmpty()&&h.getLevel().getEntitiesOfClass(AmmoPickupEntity.class,bounds).size()==before+3,"nine old rounds convert to two full bricks plus one partial brick");
        check(AmmoEconomy.count(a)==0,"conversion does not grant free inventory reserves");h.succeed();
    }
    @GameTest(template="empty")
    public static void primaryInfiniteAndPaydayUsesSuccessfulEntity(GameTestHelper h){
        var p=player(h);var gun=new ItemStack(ModRegistry.SWEET_BUSINESS_GUN.get());p.getInventory().setItem(0,gun);gun.set(ModDataComponents.GUN_AMMO.get(),1);
        check(AmmoEconomy.count(gun)==Integer.MAX_VALUE&&AmmoEconomy.consume(gun,150)==150&&!gun.has(ModDataComponents.GUN_RESERVE.get()),"primary reserve remains infinite");
        var brick=brick(h,p,AmmoType.HEAVY);check(brick.tryPickup(p),"Payday provides a real benefit even without a heavy weapon");
        check(((GunItem)gun.getItem()).getCurrentAmmoCount(gun)==GunDataAccess.magazineSize(gun),"Payday filled magazine");
        check(!brick(h,p,AmmoType.HEAVY).tryPickup(p),"full Payday cannot consume another brick");h.succeed();
    }
    @GameTest(template="empty")
    public static void canceledDropsAndMobLootRuleDoNotSpawnSupply(GameTestHelper h){
        var p=player(h);shotgun(p,0);var mob=net.minecraft.world.entity.EntityType.ZOMBIE.create(h.getLevel());mob.setPos(p.position());
        var tick=new net.neoforged.neoforge.event.tick.ServerTickEvent.Post(()->true,h.getLevel().getServer());
        p.getPersistentData().putInt("d2_special_drought",5);p.getPersistentData().putInt("d2_heavy_drought",17);
        var canceled=new net.neoforged.neoforge.event.entity.living.LivingDropsEvent(mob,p.damageSources().playerAttack(p),new java.util.ArrayList<>(),true);
        AmmoEconomy.drops(canceled);canceled.setCanceled(true);AmmoEconomy.flush(tick);
        check(p.getPersistentData().getInt("d2_special_drought")==5,"late cancellation must not advance drought or pay rewards");
        var rule=h.getLevel().getGameRules().getRule(net.minecraft.world.level.GameRules.RULE_DOMOBLOOT);boolean old=rule.get();
        try{
            rule.set(false,h.getLevel().getServer());
            AmmoEconomy.drops(new net.neoforged.neoforge.event.entity.living.LivingDropsEvent(mob,p.damageSources().playerAttack(p),new java.util.ArrayList<>(),true));AmmoEconomy.flush(tick);
            check(p.getPersistentData().getInt("d2_special_drought")==5,"mob loot rule suppresses supply");
            rule.set(true,h.getLevel().getServer());
            int before=h.getLevel().getEntitiesOfClass(AmmoPickupEntity.class,p.getBoundingBox().inflate(3)).size();
            var allowed=new net.neoforged.neoforge.event.entity.living.LivingDropsEvent(mob,p.damageSources().playerAttack(p),new java.util.ArrayList<>(),true);
            AmmoEconomy.drops(allowed);AmmoEconomy.flush(tick);AmmoEconomy.flush(tick);
            check(h.getLevel().getEntitiesOfClass(AmmoPickupEntity.class,p.getBoundingBox().inflate(3)).size()==before+2,"drought emits two custom entities once");
            check(allowed.getDrops().isEmpty(),"no inventory ammo item drops");
        }finally{rule.set(old,h.getLevel().getServer());}
        h.succeed();
    }

}
