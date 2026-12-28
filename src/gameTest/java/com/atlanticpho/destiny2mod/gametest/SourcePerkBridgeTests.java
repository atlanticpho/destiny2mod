package com.atlanticpho.destiny2mod.gametest;

import com.atlanticpho.destiny2mod.combat.*;
import com.atlanticpho.destiny2mod.component.*;
import com.atlanticpho.destiny2mod.light.ModAttachmentTypes;
import com.atlanticpho.destiny2mod.item.GunItem;
import com.atlanticpho.destiny2mod.registry.ModRegistry;
import com.mojang.authlib.GameProfile;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.*;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.gametest.*;

/** Actual damage, shield and lifecycle consumers, independent of metadata-only tests. */
@GameTestHolder("destiny2mod_perks") @PrefixGameTestTemplate(false)
public final class SourcePerkBridgeTests {
    @GameTest(template="empty") public static void triggerMustMatchSlotAndWeaponInstance(GameTestHelper h){
        var p=player(h);var gun=equip(p);var id=((GunItem)gun.getItem()).getGunId(gun);String instance=ShotContext.weaponId(gun);
        WeaponTriggerState.accept(p,true,id,0,"stale");check(!WeaponTriggerState.held(p),"stale instance cannot hold trigger");
        WeaponTriggerState.accept(p,true,id,0,instance);check(WeaponTriggerState.held(p),"matching real instance is held");
        p.getInventory().selected=1;check(!WeaponTriggerState.held(p),"slot change cancels held input");
        p.getInventory().selected=0;WeaponTriggerState.accept(p,true,id,0,instance);
        h.runAfterDelay(13,()->{check(!WeaponTriggerState.held(p),"lost heartbeat expires without firing");SourcePerkBridge.clear(p);h.succeed();});
    }
    @GameTest(template="empty") public static void voidOvershieldIsIndependentAndOnlyProtectsItsDamagePortion(GameTestHelper h){
        var p=player(h);p.setHealth(10);p.setData(ModAttachmentTypes.PLAYER_SHIELD.get(),7f);var bridge=new SourcePerkBridge();bridge.overshield(p,45,200);
        check(p.hurt(p.damageSources().generic(),2),"real incoming damage accepted");
        near(p.getHealth(),10,"void shield prevents health damage");near(p.getData(ModAttachmentTypes.PLAYER_SHIELD.get()),7,"normal guardian shield remains separate");
        near(SourcePerkBridge.overshieldAmount(p),3.9,"70 percent source PvE resistance applies to void shield only");
        SourcePerkBridge.clear(p);near(SourcePerkBridge.overshieldAmount(p),0,"logout/death cleanup removes independent shield");h.succeed();
    }
    @GameTest(template="empty") public static void normalShieldHitStopsRegenerationEvenWithZeroHealthDamage(GameTestHelper h){
        var p=player(h);p.setHealth(10);p.setData(ModAttachmentTypes.PLAYER_SHIELD.get(),7f);new SourcePerkBridge().regenerate(p);
        check(p.hurt(p.damageSources().generic(),2),"real shield hit accepted");SourcePerkBridge.tickPlayer(p);
        near(p.getHealth(),10,"shield-only hit also interrupts regeneration");near(p.getData(ModAttachmentTypes.PLAYER_SHIELD.get()),5,"normal shield absorbs exact incoming amount");SourcePerkBridge.clear(p);h.succeed();
    }
    @GameTest(template="empty") public static void originalScorchDelayIsNonlethalAndClearsWithOwner(GameTestHelper h){
        var p=player(h);var shot=ShotContext.capture(p,equip(p));var target=h.spawn(EntityType.COW,new BlockPos(2,2,2));target.setNoAi(true);target.setHealth(10);
        new SourcePerkBridge().scorch(p,shot,target,10);near(target.getHealth(),10,"applying stacks is not an immediate burn");
        h.runAfterDelay(11,()->{check(target.isAlive()&&target.getHealth()<10,"original half-second tick deals nonlethal actual damage");SourcePerkBridge.clear(p);check(!new SourcePerkBridge().scorched(target),"owner cleanup removes attributed scorch");h.succeed();});
    }
    @GameTest(template="empty") public static void suppressionPreventsActualAbilityEligibilityAndTargeting(GameTestHelper h){
        var p=player(h);var target=h.spawn(EntityType.ZOMBIE,new BlockPos(2,2,2));new SourcePerkBridge().suppress(p,target);target.setTarget(p);
        check(SourcePerkBridge.suppressed(target)&&target.getTarget()==null,"suppressed actual mob cannot retarget owner");
        var other=player(h);new SourcePerkBridge().suppress(p,other);check(!com.atlanticpho.destiny2mod.ability.ArcClassAbilities.eligible(other),"suppression gates ability entry");SourcePerkBridge.clear(p);SourcePerkBridge.clear(other);h.succeed();
    }
    @GameTest(template="empty") public static void pendingSynchronizationSurvivesAnUnsynchronizedWrite(GameTestHelper h){
        var p=player(h);var holder=new com.atlanticpho.destiny2mod.entity.sync.core.DataHolder();
        holder.set(p,com.atlanticpho.destiny2mod.entity.sync.ModSyncedEntityData.AIMING_PROGRESS_KEY,1f);
        var local=com.atlanticpho.destiny2mod.entity.sync.core.SyncedDataKey.builder(com.atlanticpho.destiny2mod.entity.sync.core.SyncedClassKey.LIVING_ENTITY,com.atlanticpho.destiny2mod.entity.sync.core.Serializers.FLOAT)
            .id(net.minecraft.resources.ResourceLocation.parse("destiny2mod:bridge_local_test")).defaultValueSupplier(()->0f)
            .syncMode(com.atlanticpho.destiny2mod.entity.sync.core.SyncedDataKey.SyncMode.NONE).build();
        holder.set(p,local,2f);check(holder.isDirty()&&holder.gatherDirty().size()==1,"local write must not erase pending ADS synchronization");holder.clean();check(!holder.isDirty(),"explicit dispatch clean resets pending state");h.succeed();
    }
    @GameTest(template="empty") public static void boltChargeWaitsForNextAcceptedDamageAndUsesSelectedAbilityChunk(GameTestHelper h){
        var p=player(h);var gun=equip(p);var shot=ShotContext.capture(p,gun);var bridge=new SourcePerkBridge();
        check(!gun.has(ModDataComponents.WEAPON_TYPE.get())&&com.atlanticpho.destiny2mod.perk.SharedPerkEffects.type(gun)==WeaponType.GRENADE_LAUNCHER,"legacy weapon type resolves its actual resource index without stored metadata");
        p.setData(ModAttachmentTypes.MELEE_COOLDOWN.get(),600);bridge.boltCharge(p,1);
        check(p.getData(ModAttachmentTypes.MELEE_COOLDOWN.get())==588,"Seismic source .8 chunk scales 2.5 percent return");
        var target=h.spawn(EntityType.COW,new BlockPos(2,2,2));target.setNoAi(true);target.invulnerableTime=0;target.hurt(shot.damageSource(p.damageSources().playerAttack(p),false),1);
        h.runAfterDelay(2,()->{target.invulnerableTime=0;target.hurt(shot.damageSource(p.damageSources().playerAttack(p),false),1);check(bridge.boltCharges(p)==1,"two grenade-launcher instances arm next damage, not immediate stack");});
        h.runAfterDelay(4,()->{target.invulnerableTime=0;target.hurt(p.damageSources().playerAttack(p),1);check(bridge.boltCharges(p)==2,"next accepted non-weapon damage grants the armed stack");SourcePerkBridge.clear(p);h.succeed();});
    }
    @GameTest(template="empty") public static void cureHealsAcrossTwoTicksAndRejectsRepeatedActivation(GameTestHelper h){
        var p=player(h);p.setHealth(10);var bridge=new SourcePerkBridge();bridge.cure(p,1);SourcePerkBridge.tickPlayer(p);near(p.getHealth(),13,"first half of source0.1second Cure");bridge.cure(p,1);
        h.runAfterDelay(1,()->{SourcePerkBridge.tickPlayer(p);near(p.getHealth(),16,"second half completes exactly60sourceHP with no duplicate proc");SourcePerkBridge.clear(p);h.succeed();});
    }
    private static net.minecraft.server.level.ServerPlayer player(GameTestHelper h){
        var profile=new GameProfile(UUID.randomUUID(),"PerkBridge");
        var transport=new FakePlayer(h.getLevel(),profile);
        var p=new net.minecraft.server.level.ServerPlayer(h.getLevel().getServer(),h.getLevel(),profile,net.minecraft.server.level.ClientInformation.createDefault());
        p.connection=transport.connection;p.setGameMode(net.minecraft.world.level.GameType.SURVIVAL);
        try{var immunity=net.minecraft.server.level.ServerPlayer.class.getDeclaredField("spawnInvulnerableTime");immunity.setAccessible(true);immunity.setInt(p,0);}catch(ReflectiveOperationException e){throw new AssertionError(e);}
        p.setPos(net.minecraft.world.phys.Vec3.atBottomCenterOf(h.absolutePos(new BlockPos(1,2,1))));return p;
    }
    private static ItemStack equip(net.minecraft.server.level.ServerPlayer p){var gun=new ItemStack(ModRegistry.MOUNTAINTOP_GUN.get());((GunItem)gun.getItem()).initializeStoredComponents(gun);ShotContext.ensureWeaponId(gun);p.getInventory().setItem(0,gun);p.getInventory().selected=0;return gun;}
    private static void check(boolean c,String why){if(!c)throw new AssertionError(why);}
    private static void near(double a,double b,String why){check(Math.abs(a-b)<1e-4,why+": "+a+" != "+b);}
}
