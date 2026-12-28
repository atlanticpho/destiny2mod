package com.atlanticpho.destiny2mod.gametest;

import com.atlanticpho.destiny2mod.api.entity.IGunOperator;
import com.atlanticpho.destiny2mod.api.item.IGun;
import com.atlanticpho.destiny2mod.combat.*;
import com.atlanticpho.destiny2mod.component.ModDataComponents;
import com.atlanticpho.destiny2mod.entity.DestinyBullet;
import com.atlanticpho.destiny2mod.entity.sync.ModSyncedEntityData;
import com.atlanticpho.destiny2mod.item.GunItem;
import com.atlanticpho.destiny2mod.light.ModAttachmentTypes;
import com.atlanticpho.destiny2mod.network.message.*;
import com.atlanticpho.destiny2mod.perk.*;
import com.atlanticpho.destiny2mod.registry.ModRegistry;
import java.util.*;
import net.minecraft.gametest.framework.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.gametest.*;

/** Actual installed ITEM -> charge/release/shot packets -> physical arrows.
 * Does not synthesize a native perfect-draw window or source weapon profile. */
@GameTestHolder("destiny2mod_volley")
@PrefixGameTestTemplate(false)
public final class SourceBowTests {
    @GameTest(template="empty") public static void sourceSyncedCapabilityOwnsStableEntityData(GameTestHelper h) {
        var profile=new com.mojang.authlib.GameProfile(UUID.randomUUID(),"SourceSyncTest");
        var first=new FakePlayer(h.getLevel(),profile);
        var holder=com.atlanticpho.destiny2mod.entity.sync.core.DataHolderCapabilityProvider.getDataHolder(first);
        check(holder!=null&&holder==com.atlanticpho.destiny2mod.entity.sync.core.DataHolderCapabilityProvider.getDataHolder(first),
            "repeated getCapability returns the entity-owned holder");
        check(holder==first.getData(ModAttachmentTypes.GUN_SYNC_DATA),"capability exposes the existing nonserialized attachment");
        ModSyncedEntityData.AIMING_PROGRESS_KEY.setValue(first,.75f);
        check(ModSyncedEntityData.AIMING_PROGRESS_KEY.getValue(first)==.75f
            &&com.atlanticpho.destiny2mod.entity.sync.core.DataHolderCapabilityProvider.getDataHolder(first)==holder,
            "aim progress survives the next capability lookup");
        check(holder.isDirty()&&!holder.gatherDirty().isEmpty(),"network dirty entries survive capability lookups");
        holder.clean();
        check(!holder.isDirty()&&ModSyncedEntityData.AIMING_PROGRESS_KEY.getValue(first)==.75f,"network clean does not erase aim progress");
        var replacement=new FakePlayer(h.getLevel(),profile);
        check(com.atlanticpho.destiny2mod.entity.sync.core.DataHolderCapabilityProvider.getDataHolder(replacement)!=holder
            &&ModSyncedEntityData.AIMING_PROGRESS_KEY.getValue(replacement)==0f,
            "replacement entity with the same player UUID starts fresh and cannot leak the previous holder");
        h.succeed();
    }
    @GameTest(template="empty") public static void sourceTrinityThreeArrowsOneAmmoAndChargedSnapshot(GameTestHelper h) throws Exception {
        exercise(h,"weapon_814876685",true,3,true);h.succeed();
    }
    @GameTest(template="empty") public static void sourceTicuuHipThreeArrowsRetainHipSnapshot(GameTestHelper h) throws Exception {
        exercise(h,"weapon_3260753130",false,3,false);h.succeed();
    }
    @GameTest(template="empty") public static void sourceTicuuAdsOneArrowRetainsAdsSnapshot(GameTestHelper h) throws Exception {
        exercise(h,"weapon_3260753130",true,1,false);h.succeed();
    }
    private static void exercise(GameTestHelper h,String weapon,boolean aim,int count,boolean lightning) throws Exception {
        var holder=ModRegistry.GENERATED_GUNS.get(weapon);check(holder!=null,"requested bow ITEM is installed: "+weapon);
        var stack=new ItemStack(holder.value());((GunItem)stack.getItem()).initializeStoredComponents(stack);
        var profile=SourceBowProfile.of(stack);check(profile!=null,"actual source bow profile: "+weapon);
        check(SourceBowCombat.arrows(stack,aim)==count,"selected original intrinsic drives arrow count");
        var player=new FakePlayer(h.getLevel(),new com.mojang.authlib.GameProfile(UUID.randomUUID(),"SourceBowTest"));
        player.setPos(Vec3.atBottomCenterOf(h.absolutePos(new net.minecraft.core.BlockPos(2,24,1))));player.setYRot(0);player.setXRot(0);
        player.getInventory().setItem(0,stack);player.getInventory().selected=0;stack.set(ModDataComponents.GUN_AMMO.get(),2);
        var operator=IGunOperator.fromLivingEntity(player);operator.getDataHolder().currentGunItem=player::getMainHandItem;
        ModSyncedEntityData.AIMING_PROGRESS_KEY.setValue(player,aim?1f:0f);
        // Deliberately stale 20 Hz perk state: accepted-shot ADS must replace it.
        var state=SourcePerkEffects.selected(stack);state.putBoolean("aim",!aim);
        if(lightning)state.putBoolean("batch_lightning_ready",true);stack.set(ModDataComponents.PERK_ACTIVE.get(),state);
        var gun=IGun.getIGunOrNull(stack);var charge=WeaponChargeProfile.of(stack);
        check(charge!=null&&charge.fireOnRelease,"bow uses hold/release, not a fixed auto-trigger charge");
        var arrows=new ArrayList<DestinyBullet>();
        java.util.function.Consumer<net.neoforged.neoforge.event.entity.EntityJoinLevelEvent> listener=event->{
            if(event.getEntity() instanceof DestinyBullet bullet&&bullet.getOwner()==player)arrows.add(bullet);
        };
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener(listener);
        try {
            String request="source-bow-"+UUID.randomUUID();
            new ClientMessageWeaponCharge(request,true,gun.getGunId(stack),0,ShotContext.weaponId(stack)).apply(player);
            var session=operator.getDataHolder().chargeSession;check(session!=null,"server accepted bow draw");
            var nanos=new java.util.concurrent.atomic.AtomicLong();var clock=new WeaponChargeClock(nanos::get);
            clock.begin(request,charge.duration(stack));var field=WeaponChargeService.Session.class.getDeclaredField("clock");field.setAccessible(true);field.set(session,clock);
            nanos.set(charge.duration(stack)*1_000_000);
            new ClientMessageWeaponCharge(request,false,gun.getGunId(stack),0,ShotContext.weaponId(stack)).apply(player);
            check(WeaponChargeService.ready(player),"server release freezes completed draw");
            var packet=new ClientMessagePlayerShoot(0,new Vec3(.2,-.3,-1.2),false,gun.getGunId(stack),0,ShotContext.weaponId(stack));packet.apply(player);
            check(arrows.size()==count&&gun.getCurrentAmmoCount(stack)==1,"one accepted release emits "+count+" arrows and consumes one ammo");
            packet.apply(player);check(arrows.size()==count&&gun.getCurrentAmmoCount(stack)==1,"replayed packet cannot emit or consume another volley");
            var contextField=DestinyBullet.class.getDeclaredField("shotContext");contextField.setAccessible(true);
            ShotContext context=null;
            for(var arrow:arrows) {
                var captured=(ShotContext)contextField.get(arrow);
                check(captured!=null&&captured.weaponId().equals(ShotContext.weaponId(stack)),"arrow retains accepted weapon identity");
                check(SharedPerkEffects.state(captured.weaponSnapshot()).getBoolean("aim")==aim,"arrow retains actual discharge ADS, not stale perk tick");
                if(lightning)check(SharedPerkEffects.state(captured.weaponSnapshot()).getBoolean("batch_lightning_shot"),"every arrow retains charged Lightning Rod");
                if(context!=null)check(captured==context,"all arrows share one accepted shot context");context=captured;
            }
            check(!SharedPerkEffects.state(stack).getBoolean("batch_lightning_ready"),"one trigger consumes charged plug once");
            check(context!=null&&!SharedPerkEffects.state(context.weaponSnapshot()).contains("perfect_draw"),"unknown native perfect-draw timing is not fabricated");
            ModSyncedEntityData.AIMING_PROGRESS_KEY.setValue(player,aim?0f:1f);
            state=SharedPerkEffects.state(stack);state.putBoolean("aim",!aim);stack.set(ModDataComponents.PERK_ACTIVE.get(),state);
            check(SharedPerkEffects.state(context.weaponSnapshot()).getBoolean("aim")==aim,"subsequent ADS cannot change arrows already in flight");
            com.atlanticpho.destiny2mod.Destiny2Mod.LOGGER.info("SOURCE_BOW_PASS weapon={} arrows={} ammo=1 immutableADS=true",weapon,count);
        } finally {
            WeaponChargeService.cancel(player);net.neoforged.neoforge.common.NeoForge.EVENT_BUS.unregister(listener);arrows.forEach(net.minecraft.world.entity.Entity::discard);
        }
    }
    private static void check(boolean value,String why){if(!value)throw new AssertionError(why);}
}
