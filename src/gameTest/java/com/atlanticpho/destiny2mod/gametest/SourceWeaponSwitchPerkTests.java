package com.atlanticpho.destiny2mod.gametest;

import com.atlanticpho.destiny2mod.api.entity.IGunOperator;
import com.atlanticpho.destiny2mod.combat.ShotContext;
import com.atlanticpho.destiny2mod.component.*;
import com.atlanticpho.destiny2mod.item.GunEvents;
import com.atlanticpho.destiny2mod.perk.*;
import com.atlanticpho.destiny2mod.registry.ModRegistry;
import com.mojang.authlib.GameProfile;
import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.gametest.*;

/** Uses real hurt/death dispatch and IGunOperator.draw. Never calls a perk kill
 * consumer to simulate the event, and never changes a gameplay source value. */
@GameTestHolder("destiny2mod_weapon_switch") @PrefixGameTestTemplate(false)
public final class SourceWeaponSwitchPerkTests {
    @GameTest(template="empty",timeoutTicks=180) public static void discordOrdinaryRealKillThenDraw(GameTestHelper h) {
        discord(h,3978468247L,140);
    }
    @GameTest(template="empty",timeoutTicks=180) public static void discordEnhancedRealKillThenDraw(GameTestHelper h) {
        discord(h,906981559L,160);
    }
    private static void discord(GameTestHelper h,long hash,int duration) {
        var neutral=new Definition(0);var perk=new Definition(hash);Definition[] definitions={neutral,perk};
        guard(definitions,()->{
            var p=player(h);var original=gun(neutral);var ready=gun(perk);
            p.getInventory().setItem(0,original);p.getInventory().setItem(1,ready);select(p,0);tick(p);kill(h,p,original);
            long killed=p.level().getGameTime();String identity=ShotContext.weaponId(original);
            check(identity.equals(p.getPersistentData().getString("d2_x_last_kill_weapon")),"real death publishes original weapon instance");
            check(p.getData(PlayerPerkState.PLAYER_PERK_STATE.get()).weaponId().equals(identity),"real death binds old single-weapon state");
            select(p,1);
            check(p.getData(PlayerPerkState.PLAYER_PERK_STATE.get()).equals(PlayerPerkState.EMPTY),"actual draw clears old single-weapon attachment");
            check(identity.equals(p.getPersistentData().getString("d2_x_last_kill_weapon")),"actual draw preserves different-weapon kill identity");
            tick(p);long deadline=SharedPerkEffects.state(ready).getLong("batch_x_discord_until");
            check(deadline==killed+duration,"ready consumes actual kill with existing duration");
            near(SharedPerkEffects.time(ready,"aim"),.75,"Discord ADS duration reaches common consumer");
            near(SourceExpandedPerks.accuracy(ready,false),.75,"Discord accuracy reaches common consumer");
            check(!ShotContext.weaponId(ready).equals(identity),"same gun definition uses independent UUIDs");
            h.runAfterDelay(3,()->guard(definitions,()->{
                check(p.level().getGameTime()>killed,"duplicate draw is tested on a later world tick");
                IGunOperator.fromLivingEntity(p).draw(p::getMainHandItem);tick(p);
                check(SharedPerkEffects.state(ready).getLong("batch_x_discord_until")==deadline,"later duplicate draw does not extend Discord");
                select(p,0);tick(p);
                check(!SharedPerkEffects.state(ready).contains("batch_x_discord_until"),"stow still removes item buff");
                h.runAfterDelay(3,()->guard(definitions,()->{
                    select(p,1);tick(p);long rearmed=SharedPerkEffects.state(ready).getLong("batch_x_discord_until");
                    check(rearmed==p.level().getGameTime()+duration&&rearmed>deadline,"real stow/ready in opportunity may start a fresh existing-duration buff");
                    check(p.getPersistentData().getLong("d2_x_last_weapon_kill")==killed,"rearm never renews original kill opportunity");
                    // Natural clock crosses the existing 100-tick opportunity. No timestamp edits.
                    h.runAfterDelay(101,()->guard(definitions,()->{
                        check(p.level().getGameTime()-killed>100,"world time really passed the opportunity boundary");
                        select(p,0);tick(p);
                        h.runAfterDelay(2,()->guard(definitions,()->{
                            select(p,1);tick(p);
                            check(!SharedPerkEffects.state(ready).contains("batch_x_discord_until"),"expired real kill cannot rearm after actual stow/ready");
                            for(var d:definitions)d.close();h.succeed();
                        }));
                    }));
                }));
            }));
        });
    }
    @GameTest(template="empty") public static void discordSameWeaponAndExpiredHistoryDoNotTrigger(GameTestHelper h) {
        try(var perk=new Definition(3978468247L);var neutral=new Definition(0)) {
            var p=player(h);var own=gun(perk);var other=gun(neutral);
            p.getInventory().setItem(0,own);p.getInventory().setItem(1,other);select(p,0);tick(p);kill(h,p,own);
            select(p,1);tick(p);select(p,0);tick(p);
            check(!SharedPerkEffects.state(own).contains("batch_x_discord_until"),"return to exact killing UUID cannot count as another weapon");
            select(p,1);tick(p);kill(h,p,other);
            // Boundary fixture ages a real published event; no guessed native window is added.
            p.getPersistentData().putLong("d2_x_last_weapon_kill",p.level().getGameTime()-101);
            select(p,0);tick(p);
            check(!SharedPerkEffects.state(own).contains("batch_x_discord_until"),"existing 100-tick MC opportunity is not renewed by draw");
            h.succeed();
        }
    }
    @GameTest(template="empty",timeoutTicks=160) public static void assassinsBladeSurvivesRealDrawWithoutRenewal(GameTestHelper h) {
        var assassin=new Definition(354401740L);var neutral=new Definition(0);Definition[] definitions={assassin,neutral};
        guard(definitions,()->{
            var p=player(h);var sword=gun(assassin,"weapon_1270948323");var other=gun(neutral);
            p.getInventory().setItem(0,sword);p.getInventory().setItem(1,other);select(p,0);tick(p);kill(h,p,sword);
            long killed=p.level().getGameTime(),deadline=p.getPersistentData().getLong("d2_x_assassin_until");
            check(deadline==killed+100,"real sword kill creates existing five-second deadline");
            h.runAfterDelay(3,()->guard(definitions,()->{
                select(p,1);tick(p);p.setSprinting(true);
                near(SourceExpandedPerks.movementScalar(p,other),9d/8,"actual later stow/draw preserves movement");
                check(p.getPersistentData().getLong("d2_x_assassin_until")==deadline,"later draw cannot renew assassin deadline");
                h.runAfterDelay(3,()->guard(definitions,()->{
                    IGunOperator.fromLivingEntity(p).draw(p::getMainHandItem);tick(p);
                    check(p.getPersistentData().getLong("d2_x_assassin_until")==deadline,"later duplicate draw cannot renew deadline");
                    select(p,0);tick(p);
                    h.runAfterDelay(3,()->guard(definitions,()->{
                        select(p,1);tick(p);
                        check(p.getPersistentData().getLong("d2_x_assassin_until")==deadline,"real back-and-forth keeps exact original deadline");
                        h.runAfterDelay(101,()->guard(definitions,()->{
                            check(p.level().getGameTime()>deadline,"natural world clock passed assassin expiry");
                            IGunOperator.fromLivingEntity(p).draw(p::getMainHandItem);tick(p);
                            near(SourceExpandedPerks.movementScalar(p,other),1,"naturally expired player window stays expired through later draw");
                            for(var d:definitions)d.close();h.succeed();
                        }));
                    }));
                }));
            }));
        });
    }
    @GameTest(template="empty") public static void combatHistorySurvivesDrawForFrenzyAndFloating(GameTestHelper h) {
        try(var frenzy=new Definition(4104185692L);var floating=new Definition(2272927194L);var neutral=new Definition(0)) {
            var p=player(h);var attack=gun(neutral);var next=gun(frenzy,floating);
            p.getInventory().setItem(0,attack);p.getInventory().setItem(1,next);select(p,0);tick(p);
            var victim=h.spawn(EntityType.COW,new BlockPos(2,2,2));
            check(victim.hurt(ShotContext.capture(p,attack).damageSource(p.damageSources().playerAttack(p),false),1),"real gun damage accepted");
            long last=p.getPersistentData().getLong("d2_perk_combat_last");
            check(p.getPersistentData().contains("d2_perk_combat_last")&&last==p.level().getGameTime(),"real damage publishes combat clock");
            // Pre-existing elapsed progress belongs to this item. The damage and switch are real.
            var state=SourcePerkEffects.selected(next);state.putLong("batch_combat_since",last-240);state.putLong("batch_x_float_since",last-120);next.set(ModDataComponents.PERK_ACTIVE.get(),state);
            select(p,1);tick(p);
            check(p.getPersistentData().getLong("d2_perk_combat_last")==last,"draw cannot erase or restart shared combat clock");
            check(SharedPerkEffects.state(next).getLong("batch_frenzy_until")>last,"existing Frenzy elapsed progress consumes preserved combat event");
            check(SharedPerkEffects.state(next).getLong("batch_x_float_until")>last,"existing Floating elapsed progress consumes preserved combat event");
            victim.discard();h.succeed();
        }
    }
    @GameTest(template="empty") public static void identityMismatchTickKeepsOnlyExplicitPlayerHistory(GameTestHelper h) {
        try(var neutral=new Definition(0)) {
            var p=player(h);var a=gun(neutral);var b=gun(neutral);
            p.getInventory().setItem(0,a);p.getInventory().setItem(1,b);select(p,0);tick(p);kill(h,p,a);
            var before=histories(p);var data=p.getPersistentData();
            data.putDouble("d2_x_energy_fraction_grenade",.75);data.putString("d2_x_unknown_weapon_state","reject");
            var disruption=new CompoundTag();disruption.putLong("other",1000);data.put("d2_x_disruption",disruption);
            p.getInventory().selected=1;GunEvents.onPlayerTick(new PlayerTickEvent.Post(p));
            check(before.equals(histories(p)),"fallback tick preserves exact published cross-weapon histories");
            check(!data.contains("d2_x_energy_fraction_grenade")&&!data.contains("d2_x_unknown_weapon_state")&&!data.contains("d2_x_disruption"),"non-allowlisted and elemental state retain existing cleanup");
            check(p.getData(PlayerPerkState.PLAYER_PERK_STATE.get()).equals(PlayerPerkState.EMPTY),"same gun different UUID never inherits PlayerPerkState");
            h.succeed();
        }
    }
    @GameTest(template="empty") public static void deathAndLateDrawClearAllPlayerHistory(GameTestHelper h) {
        try(var assassin=new Definition(354401740L)) {
            var p=mortalPlayer(h);var a=gun(assassin,"weapon_1270948323");p.getInventory().setItem(0,a);select(p,0);tick(p);kill(h,p,a);
            check(histories(p).size()==4,"real kill establishes all four allowed history values");
            p.getAbilities().invulnerable=false;
            check(p.hurt(p.damageSources().genericKill(),Float.MAX_VALUE)&&!p.isAlive(),"actual player death is accepted");
            check(histories(p).isEmpty(),"death dispatch retains full clear contract");
            IGunOperator.fromLivingEntity(p).draw(p::getMainHandItem);
            check(histories(p).isEmpty(),"late draw cannot revive cleared dead-player histories");
            h.succeed();
        }
    }
    @GameTest(template="empty") public static void explicitFullClearStillRemovesHistories(GameTestHelper h) {
        try(var assassin=new Definition(354401740L)) {
            var p=player(h);var a=gun(assassin,"weapon_1270948323");p.getInventory().setItem(0,a);select(p,0);tick(p);kill(h,p,a);
            WeaponPerkEvents.clear(p);
            check(histories(p).isEmpty(),"login/logout/dimension/refit full cleanup API remains unchanged");h.succeed();
        }
    }
    @GameTest(template="empty") public static void sessionEventEntrypointsRetainFullCleanup(GameTestHelper h) {
        try(var assassin=new Definition(354401740L)) {
            var p=player(h);var a=gun(assassin,"weapon_1270948323");p.getInventory().setItem(0,a);select(p,0);tick(p);
            kill(h,p,a);WeaponPerkEvents.onLogin(new net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerLoggedInEvent(p));check(histories(p).isEmpty(),"login entry clears player histories");
            kill(h,p,a);WeaponPerkEvents.onLogout(new net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerLoggedOutEvent(p));check(histories(p).isEmpty(),"logout entry clears player histories");
            kill(h,p,a);WeaponPerkEvents.onDimensionChange(new net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerChangedDimensionEvent(p,net.minecraft.world.level.Level.OVERWORLD,net.minecraft.world.level.Level.NETHER));check(histories(p).isEmpty(),"dimension-change entry clears player histories");
            h.succeed();
        }
    }
    private static void guard(Definition[] definitions,Runnable test){try{test.run();}catch(Throwable e){for(var d:definitions)d.close();throw e;}}
    private static CompoundTag histories(ServerPlayer p) {
        var copy=new CompoundTag();for(String key:List.of("d2_x_last_kill_weapon","d2_x_last_weapon_kill","d2_x_assassin_until","d2_perk_combat_last")) {
            var value=p.getPersistentData().get(key);if(value!=null)copy.put(key,value.copy());
        }return copy;
    }
    private static void kill(GameTestHelper h,ServerPlayer p,ItemStack gun) {
        var target=h.spawn(EntityType.COW,new BlockPos(3,2,3));
        check(target.hurt(ShotContext.capture(p,gun).damageSource(p.damageSources().playerAttack(p),false),1000)&&!target.isAlive(),"real gun-attributed hurt/death accepted");
        target.discard();
    }
    private static void select(ServerPlayer p,int slot) {p.getInventory().selected=slot;IGunOperator.fromLivingEntity(p).draw(p::getMainHandItem);}
    private static void tick(ServerPlayer p) {SharedPerkEffects.tick(new PlayerTickEvent.Post(p));}
    private static ServerPlayer player(GameTestHelper h) {var p=new FakePlayer(h.getLevel(),new GameProfile(UUID.randomUUID(),"WeaponSwitch"));p.setPos(net.minecraft.world.phys.Vec3.atBottomCenterOf(h.absolutePos(new BlockPos(1,2,1))));return p;}
    /** NeoForge FakePlayer overrides both invulnerability and die(), so it cannot
     * exercise real death dispatch. Only its no-op network is reused here. */
    private static ServerPlayer mortalPlayer(GameTestHelper h) {
        var p=new ServerPlayer(h.getLevel().getServer(),h.getLevel(),new GameProfile(UUID.randomUUID(),"WeaponSwitchDeath"),net.minecraft.server.level.ClientInformation.createDefault());
        p.connection=new FakePlayer(h.getLevel(),p.getGameProfile()).connection;
        p.setGameMode(net.minecraft.world.level.GameType.SURVIVAL);
        try {var spawnProtection=ServerPlayer.class.getDeclaredField("spawnInvulnerableTime");spawnProtection.setAccessible(true);spawnProtection.setInt(p,0);}
        catch(ReflectiveOperationException e){throw new AssertionError(e);}
        p.setPos(net.minecraft.world.phys.Vec3.atBottomCenterOf(h.absolutePos(new BlockPos(1,2,1))));return p;
    }
    private static ItemStack gun(Definition... perks) {return gun("weapon_1345867570",perks);}
    private static ItemStack gun(Definition perk,String id) {return gun(id,perk);}
    private static ItemStack gun(String id,Definition... perks) {
        var gun=new ItemStack(ModRegistry.GENERATED_GUNS.get(id).value());
        gun.set(ModDataComponents.WEAPON_PERK_DATA.get(),new WeaponPerkData(null,null,null,List.of(ResourceLocation.parse(perks[0].id())),0,
            perks.length>1?List.of(ResourceLocation.parse(perks[1].id())):List.of(),0,List.of(),0,0,0,0,WeaponPerkData.MasterworkStat.RELOAD,List.of()));
        ShotContext.ensureWeaponId(gun);return gun;
    }
    private static void check(boolean condition,String message) {if(!condition)throw new GameTestAssertException(message);}
    private static void near(double actual,double expected,String message) {check(Math.abs(actual-expected)<1e-5,message+": "+actual+" != "+expected);}
    private static final class Definition implements AutoCloseable {
        final String name="weapon_switch_test_"+UUID.randomUUID().toString().replace("-","");final Map<String,WeaponPerk> registry;
        @SuppressWarnings("unchecked") Definition(long hash) {try{var field=WeaponPerkRegistry.class.getDeclaredField("PERKS");field.setAccessible(true);registry=(Map<String,WeaponPerk>)field.get(null);registry.put(name,new WeaponPerk(name,name,WeaponPerkSlot.PERK3,"SOURCE_METADATA",Map.of(),"test",hash));}catch(ReflectiveOperationException e){throw new AssertionError(e);}}
        String id(){return "destiny2mod:"+name;}public void close(){registry.remove(name);}
    }
}
