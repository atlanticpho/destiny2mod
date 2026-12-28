package com.atlanticpho.destiny2mod.gametest;

import com.atlanticpho.destiny2mod.api.TimelessAPI;
import com.atlanticpho.destiny2mod.api.entity.IGunOperator;
import com.atlanticpho.destiny2mod.api.item.IGun;
import com.atlanticpho.destiny2mod.combat.*;
import com.atlanticpho.destiny2mod.component.ModDataComponents;
import com.atlanticpho.destiny2mod.entity.DestinyBullet;
import com.atlanticpho.destiny2mod.network.message.*;
import com.atlanticpho.destiny2mod.registry.ModRegistry;
import com.atlanticpho.destiny2mod.resource.pojo.data.gun.GunData;
import net.minecraft.gametest.framework.*;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.gametest.*;

/** Synthetic profiles test the adapter, never claim an exported fusion weapon. */
@GameTestHolder("destiny2mod_volley")
@PrefixGameTestTemplate(false)
public final class WeaponVolleyTests {
    static void check(boolean value,String message){if(!value)throw new AssertionError(message);}
    static void clock(Object session,String field,Object value) throws Exception {
        var f=session.getClass().getDeclaredField(field);f.setAccessible(true);f.set(session,value);
    }
    @GameTest(template="empty",timeoutTicks=100)
    public static void renderedBarrelCannotSpawnBeyondSolidWall(GameTestHelper h) {
        var p=new net.neoforged.neoforge.common.util.FakePlayer(h.getLevel(),
            new com.mojang.authlib.GameProfile(java.util.UUID.randomUUID(),"MuzzleWallTest"));
        var base=h.absolutePos(new net.minecraft.core.BlockPos(2,10,2));
        p.setPos(net.minecraft.world.phys.Vec3.atBottomCenterOf(base));p.setXRot(0);p.setYRot(0);
        var offset=new net.minecraft.world.phys.Vec3(.2,-.3,-4);
        var expected=p.getEyePosition().add(ProjectileMuzzle.worldOffset(offset,0,0));
        check(ProjectileMuzzle.origin(p,offset,false).distanceTo(expected)<1e-8,"Unobstructed barrel moved");
        var wall=base.offset(0,1,2);
        h.getLevel().setBlockAndUpdate(wall,net.minecraft.world.level.block.Blocks.STONE.defaultBlockState());
        var clipped=ProjectileMuzzle.origin(p,offset,false);
        check(clipped.z<wall.getZ()&&clipped.z>wall.getZ()-.01,"Barrel tunneled through the wall");
        check(ProjectileMuzzle.valid(new net.minecraft.world.phys.Vec3(1.806,-.421,-1.634)),"Authored wide-FOV rocket barrel rejected");
        check(!ProjectileMuzzle.valid(new net.minecraft.world.phys.Vec3(0,0,-5.1))&&!ProjectileMuzzle.valid(new net.minecraft.world.phys.Vec3(Double.NaN,0,-1)),"Unbounded packet accepted");
        h.succeed();
    }
    /** Uses the installed source-derived Eyes profile, including its one-round magazine. */
    @GameTest(template="empty",timeoutTicks=100)
    public static void sourceRocketVolleyEmitsSixRocketsForOneRound(GameTestHelper h) throws Exception {
        var holder=ModRegistry.GENERATED_GUNS.get("weapon_2399110176");
        check(holder!=null,"Requested Eyes of Tomorrow ITEM is not installed");
        var stack=new ItemStack(holder.value());ShotContext.ensureWeaponId(stack);
        var gun=IGun.getIGunOrNull(stack);stack.set(ModDataComponents.GUN_AMMO.get(),1);
        var data=TimelessAPI.getCommonGunIndex(gun.getGunId(stack)).orElseThrow().getGunData();
        var source=data.getSourceRocketVolley();check(source!=null,"Missing source rocket barrel program");
        check(source.projectileCount==6&&Math.abs(source.intervalMillis-1000.0/6)<1e-8,"Decoded barrel count/cadence changed");
        var p=new net.neoforged.neoforge.common.util.FakePlayer(h.getLevel(),
            new com.mojang.authlib.GameProfile(java.util.UUID.randomUUID(),"SourceRocketTest"));
        p.setPos(net.minecraft.world.phys.Vec3.atBottomCenterOf(h.absolutePos(new net.minecraft.core.BlockPos(2,28,1))));
        p.getInventory().setItem(0,stack);p.getInventory().selected=0;
        var op=IGunOperator.fromLivingEntity(p);op.getDataHolder().currentGunItem=p::getMainHandItem;
        java.util.List<com.atlanticpho.destiny2mod.entity.MountaintopGrenade> emitted=new java.util.ArrayList<>();
        java.util.function.Consumer<net.neoforged.neoforge.event.entity.EntityJoinLevelEvent> listener=e->{
            if(e.getEntity() instanceof com.atlanticpho.destiny2mod.entity.MountaintopGrenade b&&b.getOwner()==p)emitted.add(b);
        };
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener(listener);
        try {
            var muzzle=new net.minecraft.world.phys.Vec3(.2,-.3,-1.2);
            var packet=new ClientMessagePlayerShoot(0,muzzle,false,gun.getGunId(stack),0,ShotContext.weaponId(stack));
            packet.apply(p);
            check(emitted.size()==1&&gun.getCurrentAmmoCount(stack)==0&&WeaponVolleyService.active(p),"First rocket/one-round consumption failed");
            packet.apply(p);check(emitted.size()==1&&gun.getCurrentAmmoCount(stack)==0,"Duplicate shot packet emitted rockets");
            var time=new java.util.concurrent.atomic.AtomicLong();
            var timer=new WeaponVolleyClock(source.projectileCount,source.intervalMillis,time::get);timer.drain();
            clock(op.getDataHolder().volleySession,"clock",timer);
            time.set(166_000_000);WeaponVolleyService.tickPlayer(p);check(emitted.size()==1,"166.67 ms deadline rounded down");
            p.setYRot(90);time.set(167_000_000);WeaponVolleyService.tickPlayer(p);
            check(emitted.size()==2,"Second original barrel deadline missing");
            check(emitted.get(1).position().distanceTo(p.getEyePosition().add(ProjectileMuzzle.worldOffset(muzzle,p.getXRot(),p.getYRot())))<1e-5,
                "Deferred rocket left the accepted muzzle");
            time.set(834_000_000);WeaponVolleyService.tickPlayer(p);
            check(emitted.size()==6&&!WeaponVolleyService.active(p)&&gun.getCurrentAmmoCount(stack)==0,"Six physical rockets did not complete atomically");
            WeaponVolleyService.tickPlayer(p);check(emitted.size()==6,"Finished volley replayed");
            check(emitted.stream().allMatch(b->b.gunId().equals(gun.getGunId(stack))),"Rocket resource identity lost");
            check(op.getDataHolder().shotMuzzleViewOffset==null,"Rocket volley leaked muzzle input");
            com.atlanticpho.destiny2mod.Destiny2Mod.LOGGER.info("SOURCE_ROCKET_VOLLEY_PASS rockets=6 ammo=1 sourceCadence=true muzzle=true");
        } finally {
            WeaponVolleyService.cancel(p);net.neoforged.neoforge.common.NeoForge.EVENT_BUS.unregister(listener);
            emitted.forEach(net.minecraft.world.entity.Entity::discard);
        }
        h.succeed();
    }
    @GameTest(template="empty",timeoutTicks=100)
    public static void chargeDischargesOneRoundIntoTimedPhysicalProjectiles(GameTestHelper h) throws Exception {
        var stack=new ItemStack(ModRegistry.SWEET_BUSINESS_GUN.get());
        ShotContext.ensureWeaponId(stack);stack.set(ModDataComponents.GUN_AMMO.get(),2);
        var gun=IGun.getIGunOrNull(stack);
        var data=TimelessAPI.getCommonGunIndex(gun.getGunId(stack)).orElseThrow().getGunData();
        var cf=GunData.class.getDeclaredField("chargeTrigger");cf.setAccessible(true);var oldCharge=cf.get(data);
        var vf=GunData.class.getDeclaredField("timedVolley");vf.setAccessible(true);var oldVolley=vf.get(data);
        // This synthetic volley has no source fire recovery clip. Do not inherit
        // the newly imported Sweet Business clip delay into its reload contract.
        var rf=GunData.class.getDeclaredField("nativeFireRecoveryTicks");rf.setAccessible(true);var oldRecovery=rf.get(data);
        var charge=new WeaponChargeProfile();charge.durationMillis=150;
        var volley=new WeaponVolleyProfile();volley.projectileCount=7;volley.intervalMillis=1000.0/30;
        cf.set(data,charge);vf.set(data,volley);rf.set(data,0);
        var p=new net.neoforged.neoforge.common.util.FakePlayer(h.getLevel(),
            new com.mojang.authlib.GameProfile(java.util.UUID.randomUUID(),"VolleyTest"));
        p.setPos(net.minecraft.world.phys.Vec3.atBottomCenterOf(h.absolutePos(new net.minecraft.core.BlockPos(2,22,1))));
        p.getInventory().setItem(0,stack);p.getInventory().selected=0;
        var op=IGunOperator.fromLivingEntity(p);op.getDataHolder().currentGunItem=p::getMainHandItem;
        java.util.List<DestinyBullet> emitted=new java.util.ArrayList<>();
        java.util.function.Consumer<net.neoforged.neoforge.event.entity.EntityJoinLevelEvent> listener=e->{
            if(e.getEntity() instanceof DestinyBullet b && b.getOwner()==p)emitted.add(b);
        };
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener(listener);
        try {
            var begin=new ClientMessageWeaponCharge("volley-test",true,gun.getGunId(stack),0,ShotContext.weaponId(stack));
            begin.apply(p);check(op.getDataHolder().chargeSession!=null,"charge did not begin");
            var time=new java.util.concurrent.atomic.AtomicLong();var chargeClock=new WeaponChargeClock(time::get);
            chargeClock.begin(begin.request(),150);clock(op.getDataHolder().chargeSession,"clock",chargeClock);
            time.set(150_000_000);
            var muzzleOffset=new net.minecraft.world.phys.Vec3(.2,-.3,-1.2);
            var packet=new ClientMessagePlayerShoot(0,muzzleOffset,false,gun.getGunId(stack),0,ShotContext.weaponId(stack));
            packet.apply(p);
            check(gun.getCurrentAmmoCount(stack)==1,"volley must consume exactly one round");
            check(emitted.size()==1,"first shot should emit one physical projectile");
            check(WeaponVolleyService.active(p),"volley ended after first bolt");
            packet.apply(p);check(gun.getCurrentAmmoCount(stack)==1&&emitted.size()==1,"duplicate packet began a second volley");
            var timer=new WeaponVolleyClock(7,1000.0/30,time::get);timer.drain();
            clock(op.getDataHolder().volleySession,"clock",timer);
            p.setYRot(90);time.addAndGet(50_000_000);WeaponVolleyService.tickPlayer(p);
            check(emitted.size()==2,"33 ms cadence rounded to one bolt per tick");
            check(emitted.get(1).position().distanceTo(p.getEyePosition().add(ProjectileMuzzle.worldOffset(muzzleOffset,p.getXRot(),p.getYRot())))<0.00001,
                "later bolt lost the accepted muzzle offset");
            check(op.getDataHolder().shotMuzzleViewOffset==null,"volley leaked its muzzle sample into another shot");
            check(emitted.get(0).getDeltaMovement().normalize().dot(emitted.get(1).getDeltaMovement().normalize())<0.5,
                "later projectile retained the first bolt's direction");
            time.addAndGet(50_000_000);WeaponVolleyService.tickPlayer(p);check(emitted.size()==4,"tick must catch up two deadlines");
            time.addAndGet(100_000_000);WeaponVolleyService.tickPlayer(p);
            check(emitted.size()==7&&!WeaponVolleyService.active(p),"volley count or completion incorrect");
            WeaponVolleyService.tickPlayer(p);check(emitted.size()==7&&gun.getCurrentAmmoCount(stack)==1,"completion replay or per-bolt ammo consumption");
            var damage=DestinyBullet.class.getDeclaredField("damage");damage.setAccessible(true);
            double total=0;for(var b:emitted)total+=damage.getFloat(b);
            float expected=com.atlanticpho.destiny2mod.item.GunDataAccess.baseDamage(stack)
                *com.atlanticpho.destiny2mod.item.GunDataAccess.perkDamageMultiplier(stack,p);
            check(Math.abs(total-expected)<0.0001,"whole-volley damage multiplied by projectile count");

            // Last magazine round: completion must precede automatic reload.
            ((com.atlanticpho.destiny2mod.item.GunItem)stack.getItem()).shoot(op.getDataHolder(),stack,p::getXRot,p::getYRot,p);
            check(gun.getCurrentAmmoCount(stack)==0&&WeaponVolleyService.active(p),"last-round volley cancelled by auto reload");
            check(p.getData(com.atlanticpho.destiny2mod.light.ModAttachmentTypes.GUN_RELOAD_UNTIL.get())<=p.level().getGameTime(),"auto reload began before last bolt");
            int before=emitted.size();p.getInventory().selected=1;time.addAndGet(1_000_000_000);
            WeaponVolleyService.tickPlayer(p);check(!WeaponVolleyService.active(p)&&emitted.size()==before,"swapping weapons leaked remaining bolts");
            p.getInventory().selected=0;
            stack.set(ModDataComponents.GUN_AMMO.get(),1);
            ((com.atlanticpho.destiny2mod.item.GunItem)stack.getItem()).shoot(op.getDataHolder(),stack,p::getXRot,p::getYRot,p);
            var lastTimer=new WeaponVolleyClock(7,1000.0/30,time::get);lastTimer.drain();
            clock(op.getDataHolder().volleySession,"clock",lastTimer);
            time.addAndGet(200_000_000);WeaponVolleyService.tickPlayer(p);
            check(!WeaponVolleyService.active(p)&&gun.getCurrentAmmoCount(stack)==0,"last-round completion consumed extra ammo");
            check(p.getData(com.atlanticpho.destiny2mod.light.ModAttachmentTypes.GUN_RELOAD_UNTIL.get())>p.level().getGameTime(),"completion did not trigger empty-magazine reload");
            ((com.atlanticpho.destiny2mod.item.GunItem)stack.getItem()).interruptReload(op.getDataHolder(),stack,p);
            var count=new int[2];
            for(String interrupt:new String[]{"reload","draw","melee","death","ability"}) {
                p.setHealth(20);op.getDataHolder().drawTimestamp=-1;op.getDataHolder().meleeTimestamp=-1;
                WeaponVolleyService.begin(p,stack,volley,()->count[0]++,()->count[1]++);
                int at=count[0];
                switch(interrupt) {
                    case "reload" -> com.atlanticpho.destiny2mod.item.GunItem.reload(p,stack);
                    case "draw" -> op.draw(p::getMainHandItem);
                    case "melee" -> WeaponChargeService.cancel(p);
                    case "death" -> p.setHealth(0);
                    case "ability" -> p.setData(com.atlanticpho.destiny2mod.light.ModAttachmentTypes.ARC_BUSY.get(),10);
                }
                WeaponVolleyService.tickPlayer(p);
                check(!WeaponVolleyService.active(p)&&count[0]==at&&count[1]==0,"interruption failed: "+interrupt);
                p.setData(com.atlanticpho.destiny2mod.light.ModAttachmentTypes.ARC_BUSY.get(),0);
                p.setData(com.atlanticpho.destiny2mod.light.ModAttachmentTypes.GUN_RELOAD_UNTIL.get(),0L);
            }
            com.atlanticpho.destiny2mod.Destiny2Mod.LOGGER.info("WEAPON_VOLLEY_SERVER_PASS projectiles=7 ammo=1 damage={} fractionalCadence=true swapCancel=true",total);
        } finally {
            cf.set(data,oldCharge);vf.set(data,oldVolley);rf.set(data,oldRecovery);WeaponVolleyService.cancel(p);
            net.neoforged.neoforge.common.NeoForge.EVENT_BUS.unregister(listener);
            for(var b:emitted)b.discard();
        }
        h.succeed();
    }
}
