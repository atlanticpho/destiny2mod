package com.atlanticpho.destiny2mod.gametest;

import com.atlanticpho.destiny2mod.api.TimelessAPI;
import com.atlanticpho.destiny2mod.api.entity.IGunOperator;
import com.atlanticpho.destiny2mod.api.item.IGun;
import com.atlanticpho.destiny2mod.combat.*;
import com.atlanticpho.destiny2mod.component.ModDataComponents;
import com.atlanticpho.destiny2mod.network.message.*;
import com.atlanticpho.destiny2mod.registry.ModRegistry;
import com.atlanticpho.destiny2mod.resource.pojo.data.gun.GunData;
import net.minecraft.gametest.framework.*;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.gametest.*;

/** Run in its own namespace: the temporary profile is restored before completion. */
@GameTestHolder("destiny2mod_charge")
@PrefixGameTestTemplate(false)
public final class WeaponChargeTests {
    static void check(boolean b,String message) { if(!b)throw new AssertionError(message); }
    @GameTest(template="empty",timeoutTicks=100)
    public static void chargeRequiresServerTimeAndCannotReplayOrSurviveInterruptions(GameTestHelper h) throws Exception {
        var p=new net.neoforged.neoforge.common.util.FakePlayer(h.getLevel(),
            new com.mojang.authlib.GameProfile(java.util.UUID.randomUUID(),"ChargeTest"));
        p.setPos(net.minecraft.world.phys.Vec3.atBottomCenterOf(h.absolutePos(new net.minecraft.core.BlockPos(2,22,1))));
        var stack=new ItemStack(ModRegistry.SWEET_BUSINESS_GUN.get());
        ShotContext.ensureWeaponId(stack); stack.set(ModDataComponents.GUN_AMMO.get(),10);
        p.getInventory().setItem(0,stack);p.getInventory().selected=0;
        var op=IGunOperator.fromLivingEntity(p);op.getDataHolder().currentGunItem=p::getMainHandItem;
        var gun=IGun.getIGunOrNull(stack);var data=TimelessAPI.getCommonGunIndex(gun.getGunId(stack)).orElseThrow().getGunData();
        var field=GunData.class.getDeclaredField("chargeTrigger");field.setAccessible(true);var previous=field.get(data);
        var profile=new com.google.gson.Gson().fromJson("{\"schema\":1,\"duration_ms\":150,\"repeat\":false}",WeaponChargeProfile.class);
        field.set(data,profile);
        Runnable restore=()->{try{field.set(data,previous);op.getDataHolder().chargeSession=null;}catch(Exception e){throw new RuntimeException(e);}};
        var shot=new ClientMessagePlayerShoot(999999999L,null,false,gun.getGunId(stack),0,ShotContext.weaponId(stack));
        var begin=new ClientMessageWeaponCharge("test-charge",true,gun.getGunId(stack),0,ShotContext.weaponId(stack));
        try {
            var buf=new FriendlyByteBuf(io.netty.buffer.Unpooled.buffer());
            try {ClientMessageWeaponCharge.CODEC.encode(buf,begin);check(begin.equals(ClientMessageWeaponCharge.CODEC.decode(buf)),"charge packet round trip");}
            finally {buf.release();}
            var chargeMasterwork=com.atlanticpho.destiny2mod.component.WeaponPerkData.empty()
                .withMasterwork(10,0,0).withMasterworkStat(com.atlanticpho.destiny2mod.component.WeaponPerkData.MasterworkStat.CHARGE_TIME);
            stack.set(ModDataComponents.WEAPON_PERK_DATA.get(),chargeMasterwork);
            check(profile.duration(stack)==138,"existing MC masterwork time multiplier not applied");
            stack.remove(ModDataComponents.WEAPON_PERK_DATA.get());
            stack.set(ModDataComponents.GUN_AMMO.get(),0);begin.apply(p);
            check(op.getDataHolder().chargeSession==null,"empty magazine began charge");
            stack.set(ModDataComponents.GUN_AMMO.get(),10);
            shot.apply(p);check(gun.getCurrentAmmoCount(stack)==10,"unrequested charge fired");
            begin.apply(p);check(op.getDataHolder().chargeSession!=null,"valid charge failed to start");
            var session=op.getDataHolder().chargeSession;begin.apply(p);check(session==op.getDataHolder().chargeSession,"duplicate begin restarted charge");
            shot.apply(p);check(gun.getCurrentAmmoCount(stack)==10,"client timestamp bypassed charge");
            new ClientMessageWeaponCharge("test-charge",false,begin.gunId(),0,begin.instance()).apply(p);
            check(op.getDataHolder().chargeSession==null,"release failed to cancel");
            begin.apply(p);op.getDataHolder().reloadStateType=com.atlanticpho.destiny2mod.api.entity.ReloadState.StateType.TACTICAL_RELOAD_FEEDING;
            WeaponChargeService.tick(new net.neoforged.neoforge.event.tick.PlayerTickEvent.Post(p));
            check(op.getDataHolder().chargeSession==null,"reload failed to cancel charge");
            op.getDataHolder().reloadStateType=com.atlanticpho.destiny2mod.api.entity.ReloadState.StateType.NOT_RELOADING;
            begin.apply(p);stack.set(ModDataComponents.WEAPON_PERK_DATA.get(),chargeMasterwork);
            WeaponChargeService.tick(new net.neoforged.neoforge.event.tick.PlayerTickEvent.Post(p));
            check(op.getDataHolder().chargeSession==null,"perk changes retained a stale charge timer");
            stack.remove(ModDataComponents.WEAPON_PERK_DATA.get());
            begin.apply(p);check(op.getDataHolder().chargeSession!=null,"release prevented recharging");
            p.getInventory().selected=1;
            WeaponChargeService.tick(new net.neoforged.neoforge.event.tick.PlayerTickEvent.Post(p));
            check(op.getDataHolder().chargeSession==null,"slot change retained session");
            p.getInventory().selected=0;begin.apply(p);op.draw(p::getMainHandItem);
            check(op.getDataHolder().chargeSession==null,"draw failed to cancel immediately");
            op.getDataHolder().drawTimestamp=-1;begin.apply(p);
            check(op.getDataHolder().chargeSession!=null,"new charge after draw failed");
            // GameTestServer advances ticks faster than wall time. Inject only the
            // monotonic clock; exercise the real packet, service and shot paths.
            var now=new java.util.concurrent.atomic.AtomicLong();var clock=new WeaponChargeClock(now::get);
            clock.begin(begin.request(),150);
            var clockField=WeaponChargeService.Session.class.getDeclaredField("clock");clockField.setAccessible(true);
            clockField.set(op.getDataHolder().chargeSession,clock);now.set(150_000_000);
        } catch(Throwable e) {restore.run();throw e;}
        h.runAfterDelay(8,()->{
            try {
                check(WeaponChargeService.ready(p),"elapsed server charge not ready");
                shot.apply(p);check(gun.getCurrentAmmoCount(stack)==9,"completed charge failed to consume one round");
                check(op.getDataHolder().chargeSession==null,"accepted shot retained charge");
                shot.apply(p);check(gun.getCurrentAmmoCount(stack)==9,"duplicate discharge consumed ammo");
                // Force a fresh authoritative draw cooldown while the synchronized
                // value is still zero; a high-RPM shot cooldown can expire during logging.
                op.getDataHolder().drawTimestamp=System.currentTimeMillis();
                begin.apply(p);check(op.getDataHolder().chargeSession==null,"charge used stale synchronized cooldown");
                check(data.getChargeTrigger().duration(stack)==150,"duration changed without a modifier");
                com.atlanticpho.destiny2mod.Destiny2Mod.LOGGER.info("WEAPON_CHARGE_SERVER_PASS");
            } finally {restore.run();}
            h.succeed();
        });
    }
}
