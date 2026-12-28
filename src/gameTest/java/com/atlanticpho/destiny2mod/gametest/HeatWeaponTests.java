package com.atlanticpho.destiny2mod.gametest;

import com.atlanticpho.destiny2mod.combat.*;
import com.atlanticpho.destiny2mod.component.ModDataComponents;
import com.atlanticpho.destiny2mod.item.*;
import com.atlanticpho.destiny2mod.registry.ModRegistry;
import net.minecraft.gametest.framework.*;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.gametest.*;
import net.neoforged.neoforge.common.util.FakePlayer;
import com.mojang.authlib.GameProfile;
import java.util.UUID;

/** Deliberate synthetic tuning fixtures, never evidence that a Renegades gun was installed. */
@GameTestHolder("destiny2mod_rocket")
@PrefixGameTestTemplate(false)
public final class HeatWeaponTests {
    private static HeatWeaponProfile fixture(boolean dynamic){
        var p=new HeatWeaponProfile();p.schema=1;p.parameterSource="minecraft_adapter";
        p.archetype=dynamic?"dynamic":"balanced";p.heatPerShot=.25f;p.passivePerTick=.01f;p.ventPerTick=.025f;
        p.coolingDelayTicks=4;p.perfectVentThreshold=.9f;p.perfectVentMultiplier=4;
        p.limiterThreshold=.125f;p.limiterTicks=100;p.limiterHeatMultiplier=.5f;return p;
    }
    @GameTest(template="empty") public static void heatOverheatCannotBeClearedBySpamOrStow(GameTestHelper h){
        var p=fixture(true);var s=HeatWeaponState.COLD;
        for(int i=0;i<4;i++)s=s.shot(p);
        check(s.heat()==1&&s.blocked(),"four paid fixture shots force an overheat");
        check(s.shot(p).equals(s)&&s.reload(p).equals(s),"fire/R spam cannot skip forced vent");
        s=s.tick(p,false);check(s.blocked()&&s.heat()>.9f,"switching keeps forced vent and residual heat");
        for(int i=0;i<39;i++)s=s.tick(p,false);
        check(s.equals(HeatWeaponState.COLD),"forced vent eventually releases while stowed");
        var hot=new HeatWeaponState(.5f,HeatWeaponState.READY,0,0).reload(p);
        var stowed=hot.tick(p,false);check(!stowed.venting()&&stowed.heat()>.4f,"manual vent cancels on stow without clearing heat");
        h.succeed();
    }
    @GameTest(template="empty") public static void heatRewardWindowsAndCoolingDelay(GameTestHelper h){
        var dynamic=fixture(true);var balanced=fixture(false);
        var s=new HeatWeaponState(.95f,0,0,0).reload(balanced);
        check(s.mode()==HeatWeaponState.PERFECT_VENT,"balanced high heat opens fast vent");
        check(Math.abs(s.tick(balanced,true).heat()-.85f)<1e-6,"perfect vent rate applied");
        check(new HeatWeaponState(.8f,0,0,0).reload(balanced).mode()==HeatWeaponState.VENTING,"early vent has no perfect reward");
        var low=new HeatWeaponState(.1f,HeatWeaponState.VENTING,0,0);
        var ready=low.reload(dynamic);check(ready.limiter()==100&&!ready.venting(),"R in low window awards limiter");
        check(Math.abs(low.shot(dynamic).heat()-.225f)<1e-6,"firing in manual low window uses reduced shot heat");
        check(new HeatWeaponState(.1f,HeatWeaponState.OVERHEATED,0,0).shot(dynamic).blocked(),"forced vent requires R or full cooldown");
        check(ready.tick(dynamic,false).limiter()==0,"stowing clears limiter");
        var shot=HeatWeaponState.COLD.shot(dynamic);for(int i=0;i<4;i++)shot=shot.tick(dynamic,true);
        check(shot.heat()==.25f,"passive cooling waits for full delay");
        check(shot.tick(dynamic,true).heat()<.25f,"passive cooling then begins");
        h.succeed();
    }
    @GameTest(template="empty") public static void heatReservePaymentIdentityAndPersistence(GameTestHelper h) throws Exception {
        var stack=new ItemStack(ModRegistry.MINDBENDERS_GUN.get());
        var data=GunDataAccess.gunData(stack).orElseThrow();
        var field=data.getClass().getDeclaredField("heatWeapon");field.setAccessible(true);var previous=field.get(data);
        var p=new FakePlayer(h.getLevel(),new GameProfile(UUID.randomUUID(),"HeatFixture"));
        try{
            field.set(data,fixture(true));p.getInventory().setItem(0,stack);p.getInventory().selected=0;ShotContext.ensureWeaponId(stack);
            check(!AmmoEconomy.infinite(GunDataAccess.ammoType(stack)),"fixture uses real special reserves");
            stack.set(ModDataComponents.GUN_AMMO.get(),99);stack.set(ModDataComponents.GUN_RESERVE.get(),2);
            check(HeatWeapons.accepted(p,stack)&&AmmoEconomy.count(stack)==1,"first shot consumes reserve directly");
            check(HeatWeapons.accepted(p,stack)&&AmmoEconomy.count(stack)==0,"second shot pays last reserve");
            var before=HeatWeapons.state(stack);check(!HeatWeapons.accepted(p,stack)&&HeatWeapons.state(stack).equals(before),"empty reserve never fires despite stale magazine");
            check(((GunItem)stack.getItem()).getCurrentAmmoCount(stack)==0,"heat gun exposes no magazine");
            ((GunItem)stack.getItem()).setCurrentAmmoCount(stack,200);check(AmmoEconomy.count(stack)==0,"magazine refill cannot invent reserves");
            var restored=ItemStack.parseOptional(h.getLevel().registryAccess(),(net.minecraft.nbt.CompoundTag)stack.save(h.getLevel().registryAccess()));
            check(HeatWeapons.state(restored).equals(before),"save/load preserves heat per physical stack");
            var other=new ItemStack(stack.getItem());ShotContext.ensureWeaponId(other);p.getInventory().setItem(1,other);
            check(HeatWeapons.state(other).equals(HeatWeaponState.COLD),"same gun type has independent heat");
            check(!HeatWeapons.accepted(p,other),"stowed instance cannot accept a shot");
            new com.atlanticpho.destiny2mod.network.message.ClientMessagePlayerReloadGun(
                WeaponActionIdentity.of(stack,0),"heat").apply(p);
            check(HeatWeapons.state(stack).venting()&&AmmoEconomy.count(stack)==0,"R vents even with zero reserve");
            p.getInventory().selected=1;
            new com.atlanticpho.destiny2mod.network.message.ClientMessagePlayerReloadGun(
                WeaponActionIdentity.of(stack,0),"heat").apply(p);
            check(HeatWeapons.state(other).equals(HeatWeaponState.COLD),"stale reload packet cannot change newly selected copy");
        }finally{field.set(data,previous);}
        h.succeed();
    }
    /** Real owned rates/socket data on an isolated existing item. This validates
     * source-parameter consumption, not the fourteen new weapon packages. */
    @GameTest(template="empty") public static void heatOwnedCurvesFollowEveryBatteryAndRemainPerStack(GameTestHelper h) throws Exception {
        var gun=new ItemStack(ModRegistry.MINDBENDERS_GUN.get());var data=GunDataAccess.gunData(gun).orElseThrow();
        var heatField=data.getClass().getDeclaredField("heatWeapon");heatField.setAccessible(true);
        var statsField=data.getClass().getDeclaredField("nativePerkStats");statsField.setAccessible(true);
        var oldHeat=heatField.get(data);var oldStats=statsField.get(data);
        var registry=com.atlanticpho.destiny2mod.perk.WeaponPerkRegistry.class;
        var parse=registry.getDeclaredMethod("parsePool",String.class,java.util.Map.class);parse.setAccessible(true);
        var perks=registry.getDeclaredField("PERKS");perks.setAccessible(true);
        @SuppressWarnings("unchecked") var definitions=(java.util.Map<String,com.atlanticpho.destiny2mod.perk.WeaponPerk>)perks.get(null);
        var oldDefinitions=new java.util.HashMap<>(definitions);
        try(var stream=HeatWeaponTests.class.getResourceAsStream("/heat_native_source_fixtures.json")){
            check(stream!=null,"owned heat source fixtures present");
            var root=com.google.gson.JsonParser.parseReader(new java.io.InputStreamReader(stream,java.nio.charset.StandardCharsets.UTF_8)).getAsJsonObject();
            var rows=root.getAsJsonArray("weapon_source_fixtures");check(rows.size()==12,"all twelve owned heat profiles included");
            var gson=new com.google.gson.Gson();int variants=0,changed=0;
            for(var element:rows){
                var row=element.getAsJsonObject();var profile=fixture(true);profile.useSourceHeatCurves=true;profile.useSourceVentCurve=true;
                heatField.set(data,profile);statsField.set(data,gson.fromJson(row.get("stats"),com.atlanticpho.destiny2mod.perk.NativePerkStats.class));
                parse.invoke(null,gson.toJson(row.get("perk_pool")),definitions);
                gun.remove(ModDataComponents.WEAPON_PERK_DATA.get());
                var initial=HeatWeapons.profile(gun);
                check(Math.abs(initial.heatPerShot-row.get("initial_heat").getAsDouble())<1e-6,"owned initial heat uses investment values");
                check(Math.abs(initial.passivePerTick*20-row.get("initial_cooling").getAsDouble())<1e-6,"cooling seconds converted to ticks exactly once");
                check(Math.abs(initial.ventPerTick*20*row.get("initial_active_vent_seconds").getAsDouble()-1)<1e-6,"active vent uses native reload curve and zero heat target");
                var independent=new ItemStack(gun.getItem());
                for(var variant:row.getAsJsonArray("batteries")){
                    var battery=variant.getAsJsonObject();var id=net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("destiny2mod",battery.get("perk").getAsString());
                    gun.set(ModDataComponents.WEAPON_PERK_DATA.get(),new com.atlanticpho.destiny2mod.component.WeaponPerkData(
                        null,null,id,java.util.List.of(),0,java.util.List.of(),0,java.util.List.of(),0,0,0,0,
                        com.atlanticpho.destiny2mod.component.WeaponPerkData.MasterworkStat.RANGE,java.util.List.of()));
                    var selected=HeatWeapons.profile(gun);
                    check(Math.abs(selected.heatPerShot-battery.get("heat").getAsDouble())<1e-6,"selected source battery changes shot heat");
                    check(Math.abs(selected.passivePerTick*20-battery.get("cooling").getAsDouble())<1e-6,"selected source battery changes passive cooling");
                    check(Math.abs(selected.ventPerTick*20*battery.get("active_vent_seconds").getAsDouble()-1)<1e-6,"source reload changes active vent duration");
                    check(Math.abs(HeatWeapons.profile(independent).heatPerShot-initial.heatPerShot)<1e-6,"selected battery cannot mutate another stack");
                    check(Math.abs(HeatWeapons.profile(independent).ventPerTick-initial.ventPerTick)<1e-6,"selected battery cannot change another copy's vent timing");
                    check(profile.heatPerShot==.25f&&profile.passivePerTick==.01f&&profile.ventPerTick==.025f,"shared gun tuning never mutated");
                    if(Math.abs(selected.heatPerShot-initial.heatPerShot)>1e-6||Math.abs(selected.passivePerTick-initial.passivePerTick)>1e-6)changed++;
                    variants++;
                }
            }
            check(variants>=12&&changed>0,"actual source battery choices exercise changed rates");
        }finally{heatField.set(data,oldHeat);statsField.set(data,oldStats);definitions.clear();definitions.putAll(oldDefinitions);}
        h.succeed();
    }
    @GameTest(template="empty") public static void heatAnimationPhasesHaveAuthoritativeDeadlines(GameTestHelper h){
        var p=fixture(true);p.ventEnterTicks=3;p.ventExitTicks=2;p.overheatReleaseThreshold=.15f;
        var state=new HeatWeaponState(.2f,HeatWeaponState.READY,0,0).reload(p);
        check(state.blocked()&&"vent_enter".equals(state.animationStage()),"manual vent enters a non-skippable opening action");
        for(int i=0;i<3;i++){
            check(state.shot(p).equals(state)&&state.reload(p).equals(state),"input cannot skip opening frames");
            state=state.tick(p,true);check(Math.abs(state.heat()-.2f)<1e-6,"opening does not consume active cooling time");
        }
        check("vent_loop".equals(state.animationStage())&&!state.blocked(),"active loop begins at opening deadline");
        for(int i=0;i<8;i++)state=state.tick(p,true);
        check(state.heat()==0&&state.blocked()&&"vent_exit".equals(state.animationStage()),"zero heat dispatches a complete closing action");
        check(state.shot(p).equals(state),"closing cannot be skipped by fire");
        state=state.tick(p,true);check(state.blocked(),"closing lasts its full authoritative duration");
        state=state.tick(p,true);check(!state.blocked()&&state.animationStage()==null,"ready resumes at closing deadline");
        var overheat=new HeatWeaponState(.9f,HeatWeaponState.READY,0,0).shot(p);
        check(overheat.overheated(),"overheat opening retains forced status");
        for(int i=0;i<3;i++)overheat=overheat.tick(p,false);
        check(overheat.overheated()&&overheat.heat()==1,"stowing cannot erase forced opening");
        for(int i=0;i<40&&overheat.overheated();i++)overheat=overheat.tick(p,false);
        check(!overheat.blocked()&&overheat.heat()<.15f&&overheat.limiter()==0,"stowed forced recovery uses source release threshold without a reward");
        var canceled=new HeatWeaponState(.5f,HeatWeaponState.READY,0,0).reload(p).tick(p,false);
        check(!canceled.venting()&&canceled.heat()>.4f,"manual opening cancels safely when stowed");
        h.succeed();
    }
    private static void check(boolean ok,String message){if(!ok)throw new AssertionError(message);}
}
