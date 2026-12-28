package com.atlanticpho.destiny2mod.gametest;

import com.atlanticpho.destiny2mod.combat.*;
import com.atlanticpho.destiny2mod.component.ModDataComponents;
import com.atlanticpho.destiny2mod.item.GunItem;
import com.atlanticpho.destiny2mod.perk.*;
import com.atlanticpho.destiny2mod.registry.ModRegistry;
import com.mojang.authlib.GameProfile;
import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.*;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.gametest.*;

@GameTestHolder("destiny2mod_ntte")
@PrefixGameTestTemplate(false)
public final class SourceNtteTests {
    public static void check(boolean b,String why){if(!b)throw new AssertionError(why);}
    public static ItemStack equip(ServerPlayer p){
        var gun=new ItemStack(ModRegistry.GENERATED_GUNS.get("weapon_1594120904").value());
        ((GunItem)gun.getItem()).initializeStoredComponents(gun);ShotContext.ensureWeaponId(gun);
        gun.set(ModDataComponents.GUN_AMMO.get(),0);p.getInventory().setItem(0,gun);p.getInventory().selected=0;return gun;
    }
    private static ServerPlayer player(GameTestHelper h){return new FakePlayer(h.getLevel(),new GameProfile(UUID.randomUUID(),"NtteStatusTest"));}
    public static void open(ServerPlayer p,ItemStack gun,net.minecraft.world.entity.LivingEntity target){
        for(int i=0;i<10;i++)NoTimeToExplainEffects.hit(p,ShotContext.capture(p,gun),target,true);
        check(NoTimeToExplainEffects.active(p)&&NoTimeToExplainEffects.stacks(gun)==10,"ten accepted original-weapon hits activate Time Slip");
    }
    private static Object portal(ServerPlayer p)throws Exception{
        var field=NoTimeToExplainEffects.class.getDeclaredField("PORTALS");field.setAccessible(true);return ((Map<?,?>)field.get(null)).get(p);
    }
    private static long deadline(ServerPlayer p)throws Exception{var f=portal(p).getClass().getDeclaredField("until");f.setAccessible(true);return f.getLong(portal(p));}
    @GameTest(template="empty") public static void actualRegistryKeywordsAndPvpExclusion(GameTestHelper h){
        var p=player(h);var gun=equip(p);var target=h.spawn(EntityType.COW,new BlockPos(2,2,2));
        target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN,200,3));target.setTicksFrozen(100);
        NoTimeToExplainEffects.hit(p,ShotContext.capture(p,gun),target,false);
        check(NoTimeToExplainEffects.stacks(gun)==0&&gun.get(ModDataComponents.GUN_AMMO.get())==0,"vanilla slowness and powder snow cannot impersonate Stasis");
        target.addEffect(new MobEffectInstance(StasisStatusEffects.SLOW,200));
        check(StasisStatusEffects.slowed(target),"registered effect belongs to the data-driven Stasis keyword tag");
        NoTimeToExplainEffects.hit(p,ShotContext.capture(p,gun),target,false);
        check(NoTimeToExplainEffects.stacks(gun)==1&&gun.get(ModDataComponents.GUN_AMMO.get())==1,"actual Stasis-slow body hit refunds and counts");
        var victim=player(h);victim.addEffect(new MobEffectInstance(StasisStatusEffects.SLOW,200));
        NoTimeToExplainEffects.hit(p,ShotContext.capture(p,gun),victim,false);
        check(NoTimeToExplainEffects.stacks(gun)==1,"Stasis body-hit exception is PvE only");
        NoTimeToExplainEffects.hit(p,ShotContext.capture(p,gun),victim,true);
        check(NoTimeToExplainEffects.stacks(gun)==2,"PvP precision still qualifies independently of status");
        target.removeEffect(StasisStatusEffects.SLOW);NoTimeToExplainEffects.hit(p,ShotContext.capture(p,gun),target,false);
        check(NoTimeToExplainEffects.stacks(gun)==2&&!StasisStatusEffects.slowed(target),"removing semantic status ends eligibility immediately");h.succeed();
    }
    @GameTest(template="empty") public static void expiryBeforePostTickCannotReuseTenStacks(GameTestHelper h)throws Exception{
        var p=player(h);var gun=equip(p);var target=h.spawn(EntityType.COW,new BlockPos(2,2,2));open(p,gun,target);
        var portal=portal(p);var f=portal.getClass().getDeclaredField("until");f.setAccessible(true);f.setLong(portal,p.level().getGameTime());
        // Deliberately invoke the accepted impact before the cleanup Post event.
        NoTimeToExplainEffects.hit(p,ShotContext.capture(p,gun),target,true);
        check(!NoTimeToExplainEffects.active(p)&&NoTimeToExplainEffects.stacks(gun)==1,"expiry-boundary hit starts at one, never resurrects expired ten stacks");h.succeed();
    }
    @GameTest(template="empty") public static void extensionSecondaryAndSelectedIdentity(GameTestHelper h)throws Exception{
        var p=player(h);var gun=equip(p);var target=h.spawn(EntityType.COW,new BlockPos(2,2,2));open(p,gun,target);long end=deadline(p);
        target.addEffect(new MobEffectInstance(StasisStatusEffects.SLOW,200));
        NoTimeToExplainEffects.hit(p,ShotContext.capture(p,gun),target,false);check(deadline(p)==end,"slow body hits do not extend active portal");
        NoTimeToExplainEffects.hit(p,ShotContext.capture(p,gun),target,true);check(deadline(p)==end+20,"precision extends by the existing published one-second adapter");
        var secondary=gun.copy();var state=SharedPerkEffects.state(secondary);state.putBoolean("time_slip_projectile",true);secondary.set(ModDataComponents.PERK_ACTIVE.get(),state);
        int ammo=gun.get(ModDataComponents.GUN_AMMO.get());NoTimeToExplainEffects.hit(p,ShotContext.capture(p,secondary),target,true);
        check(deadline(p)==end+20&&gun.get(ModDataComponents.GUN_AMMO.get())==ammo,"portal bullet cannot recursively refund or extend");
        gun.remove(ModDataComponents.WEAPON_PERK_DATA.get());check(!NoTimeToExplainEffects.active(p)&&NoTimeToExplainEffects.stacks(gun)==0,"selection change invalidates active source and clears original stacks");h.succeed();
    }
    @GameTest(template="empty",timeoutTicks=20) public static void statusExpiryAndFrozenKillingHit(GameTestHelper h){
        var p=player(h);var gun=equip(p);var target=h.spawn(EntityType.COW,new BlockPos(2,2,2));
        target.addEffect(new MobEffectInstance(StasisStatusEffects.SLOW,2));
        h.runAfterDelay(4,()->{
            check(!StasisStatusEffects.slowed(target),"actual entity ticking expires semantic slow");
            StasisCrystalCombat.freeze(target,0);check(!StasisCrystalCombat.frozen(target),"zero-duration freeze cannot create stale state");
            StasisCrystalCombat.freeze(target,20);target.setHealth(0);
            NoTimeToExplainEffects.hit(p,ShotContext.capture(p,gun),target,false);
            check(NoTimeToExplainEffects.stacks(gun)==1,"accepted killing body hit retains its Stasis freeze eligibility");
            StasisCrystalCombat.tick(new net.neoforged.neoforge.event.tick.EntityTickEvent.Pre(target));
            check(!StasisCrystalCombat.frozen(target),"death cleanup removes frozen state after accepted impact");h.succeed();
        });
    }
    @GameTest(template="empty") public static void ambiguousCloneAndSlotReset(GameTestHelper h){
        var p=player(h);var gun=equip(p);var target=h.spawn(EntityType.COW,new BlockPos(2,2,2));open(p,gun,target);
        p.getInventory().setItem(1,gun.copy());check(!NoTimeToExplainEffects.active(p),"ambiguous same-UUID creative copy cannot own an active portal");
        p.getInventory().setItem(1,ItemStack.EMPTY);NoTimeToExplainEffects.clear(p);
        var state=SharedPerkEffects.state(gun);state.putInt("rewind_again_stacks",0);gun.set(ModDataComponents.PERK_ACTIVE.get(),state);open(p,gun,target);
        p.getInventory().selected=1;check(!NoTimeToExplainEffects.active(p)&&NoTimeToExplainEffects.stacks(gun)==0,"stow synchronously clears original-instance stacks");h.succeed();
    }
    @GameTest(template="empty",timeoutTicks=40) public static void frozenMobKeepsStatusAndDeathTicks(GameTestHelper h){
        var target=h.spawn(EntityType.ZOMBIE,new BlockPos(2,3,2));target.setNoGravity(true);
        target.addEffect(new MobEffectInstance(StasisStatusEffects.SLOW,2));StasisCrystalCombat.freeze(target,10);
        var start=target.position();int ticks=target.tickCount;target.invulnerableTime=6;
        target.setDeltaMovement(1,0,0);target.move(net.minecraft.world.entity.MoverType.SELF,new net.minecraft.world.phys.Vec3(1,0,0));
        check(target.position().equals(start),"freeze blocks physical displacement without saving NoAI");
        h.runAfterDelay(4,()->{
            check(StasisCrystalCombat.frozen(target)&&target.position().equals(start),"actual freeze holds position and remains active");
            check(target.tickCount>ticks&&!StasisStatusEffects.slowed(target)&&target.invulnerableTime<6,"base ticks and status/invulnerability expiry continue while AI is frozen");
            check(!target.isNoAi(),"freeze did not persist an AI-disabled flag");
            target.setHealth(0);
        });
        h.runAfterDelay(26,()->{check(target.isRemoved(),"dead frozen mob completes ordinary death/removal ticks");h.succeed();});
    }
}
