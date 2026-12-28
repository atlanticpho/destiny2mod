package com.atlanticpho.destiny2mod.gametest;

import com.atlanticpho.destiny2mod.ability.*;
import com.atlanticpho.destiny2mod.armor.GuardianClass;
import com.atlanticpho.destiny2mod.entity.GuardianSkillProjectileEntity;
import com.atlanticpho.destiny2mod.light.ModAttachmentTypes;
import java.util.*;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.*;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.*;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/** Opt-in normal paid actions for the independent source renderers. No preview
 * or fake carrier is created. Energy refill and an explicit final owner cancel
 * are development setup/cleanup; the actual action spends its normal cost. */
@EventBusSubscriber(modid="destiny2mod")
public final class NativeSkillMetricExtraFixture {
    private static final class Watch {
        final String scenario;final long hash,prepared;final Set<Integer> carriers=new TreeSet<>();
        long cast=-1,start=-1,roamingTick=-1;int roamingRemaining,spentCharge,spentCooldown;boolean paid,finished,budgetSpent;
        Watch(String s,long tick){scenario=s;prepared=tick;hash=s.equals("shield")?4220332374L:s.equals("silence")?2625980631L:2747500761L;}
    }
    private static final Map<UUID,Watch> WATCHES=new HashMap<>();
    private static boolean enabled(){return Boolean.getBoolean("destiny2mod.nativeSkillMetricExtraHarness");}
    private static void say(ServerPlayer p,String s){p.sendSystemMessage(Component.literal("[MetricExtraFixture] "+s));}
    @SubscribeEvent public static void commands(RegisterCommandsEvent e){if(!enabled())return;
        var root=Commands.literal("d2metricextra");
        for(String s:List.of("shield","silence","hammer"))root.then(Commands.literal(s).executes(c->{prepare(c.getSource().getPlayerOrException(),s);return 1;}));
        root.then(Commands.literal("finish").executes(c->{finish(c.getSource().getPlayerOrException());return 1;}));
        root.then(Commands.literal("check").executes(c->{check(c.getSource().getPlayerOrException());return 1;}));e.getDispatcher().register(root);
    }
    private static void prepare(ServerPlayer p,String scenario){NativeSkillMetricChecks.check(p);GuardianAbilities.cancel(p);var level=p.serverLevel();
        p.setGameMode(GameType.SURVIVAL);p.setInvulnerable(true);p.getAbilities().flying=false;p.onUpdateAbilities();
        var kind=scenario.equals("silence")?GuardianClass.HUNTER:GuardianClass.TITAN;
        var element=scenario.equals("shield")?GuardianElement.VOID:scenario.equals("silence")?GuardianElement.STASIS:GuardianElement.SOLAR;
        p.setData(ModAttachmentTypes.GUARDIAN_CLASS.get(),kind);p.setData(ModAttachmentTypes.CLASS_CHOSEN.get(),true);
        p.setData(ModAttachmentTypes.GUARDIAN_LOADOUT.get(),GuardianLoadout.empty(kind,element));
        p.setData(ModAttachmentTypes.MELEE_COOLDOWN.get(),0);p.setData(ModAttachmentTypes.ARC_BUSY.get(),0);p.setData(ModAttachmentTypes.ABILITY_CAST.get(),0);
        p.setData(ModAttachmentTypes.SUPER_ACTIVE.get(),0);p.setData(ModAttachmentTypes.SUPER_CHARGE.get(),FistsRules.CHARGE);
        var w=new Watch(scenario,level.getGameTime());int selected=-1;
        var options=scenario.equals("shield")?NativeMeleeAnimations.options(kind,element):NativeSuperAnimations.options(kind,element);
        for(int i=0;i<options.size();i++)if(options.get(i).inventoryHash()==w.hash)selected=i;
        if(selected<0)throw new IllegalStateException("Missing actual normal metric test action "+w.hash);
        if(scenario.equals("shield"))NativeMeleeAnimations.select(p,selected);else NativeSuperAnimations.select(p,selected+NativeSuperAnimations.offset(kind,element));
        level.setDayTime(6000);level.setWeatherParameters(6000,0,false,false);level.getGameRules().getRule(GameRules.RULE_DOMOBSPAWNING).set(false,p.server);
        for(int x=-25;x<=25;x++)for(int z=-8;z<=60;z++){level.setBlock(new BlockPos(x,79,z),Blocks.SMOOTH_STONE.defaultBlockState(),2);for(int y=80;y<=89;y++)level.setBlock(new BlockPos(x,y,z),Blocks.AIR.defaultBlockState(),2);}
        var fixtureTags=Set.of("native_metric_extra_fixture","solar_warlock_melee_fixture","hunter_solar_knife_fixture","proximity_knife_fixture","proximity_knife_construct_fixture","hammer_fixture","hammer_strike_fixture","tripmine_fixture","incendiary_fixture","solar_full_fixture","firebolt_fixture","fusion_fixture","thermite_fixture","swarm_fixture","healing_fixture","barricade_fixture","tripmine_construct_fixture","fusion_construct_fixture","incendiary_construct_fixture");
        for(var entity:level.getEntities((Entity)null,new AABB(-30,65,-20,30,110,100),v->(v instanceof Mob||v instanceof net.minecraft.world.entity.item.ItemEntity)&&v.getTags().stream().anyMatch(fixtureTags::contains)))entity.discard();
        // The reference body and block stay beside the real flight corridor.
        var mob=Objects.requireNonNull(EntityType.HUSK.create(level));mob.addTag("native_metric_extra_fixture");mob.setNoAi(true);mob.setPersistenceRequired();mob.moveTo(3.5,80,6,180,0);level.addFreshEntity(mob);
        level.setBlock(new BlockPos(2,80,6),Blocks.STONE.defaultBlockState(),2);
        for(int x=-8;x<=8;x++)for(int y=80;y<=87;y++)level.setBlock(new BlockPos(x,y,55),Blocks.STONE.defaultBlockState(),2);
        p.teleportTo(level,.5,80,.5,0,-3);p.setDeltaMovement(Vec3.ZERO);p.setHealth(p.getMaxHealth());p.getFoodData().setFoodLevel(20);
        WATCHES.put(p.getUUID(),w);GuardianAbilities.sync(p);say(p,"READY "+scenario);
    }
    @SubscribeEvent public static void tick(ServerTickEvent.Post e){if(!enabled())return;for(var p:e.getServer().getPlayerList().getPlayers()){
        var w=WATCHES.get(p.getUUID());if(w==null||w.finished)continue;long now=p.level().getGameTime();
        if(!w.paid){var action=GuardianActionAuthority.tracking(p,GuardianActionAuthority.Channel.HUNTER_THROW);
            var selected=w.scenario.equals("shield")?NativeMeleeAnimations.selected(p):NativeSuperAnimations.selected(p);
            if(action==null||selected==null||selected.inventoryHash()!=w.hash||action.action()!=selected.action()||action.start()<w.prepared)continue;
            w.cast=action.instance();w.start=action.start();w.spentCharge=FistsRules.CHARGE-p.getData(ModAttachmentTypes.SUPER_CHARGE.get());w.spentCooldown=p.getData(ModAttachmentTypes.MELEE_COOLDOWN.get());
            w.paid=w.scenario.equals("shield")?w.spentCooldown>0:w.spentCharge>0;
            if(!w.paid)throw new IllegalStateException("Actual metric action did not spend normal energy");say(p,"PAID "+w.cast+" "+w.start+" "+w.spentCharge+" "+w.spentCooldown);
        }
        var roaming=NativeRoamingSupers.trackingState(p);
        if(w.scenario.equals("hammer")&&roaming!=null&&roaming.inventoryHash()==w.hash&&w.roamingTick<0){w.roamingTick=now;w.roamingRemaining=roaming.remainingTicks();say(p,"ROAMING_READY "+w.cast+" "+now);}
        for(var entity:p.serverLevel().getAllEntities())if(entity instanceof GuardianSkillProjectileEntity g&&g.getOwner()==p&&g.inventoryHash()==w.hash&&g.castIdentity()==w.cast){
            if(w.carriers.add(g.getId())){
                if(g.birthGameTime()<w.start)throw new IllegalStateException("Foreign metric carrier birth");
                if(w.scenario.equals("hammer")){var actual=Objects.requireNonNull(NativeRoamingSupers.trackingState(p));
                    w.budgetSpent=w.roamingTick>=0&&actual.remainingTicks()<=w.roamingRemaining-(now-w.roamingTick)-NativeRoamingSupers.profile(w.hash).primaryCost();
                    if(!w.budgetSpent)throw new IllegalStateException("Actual hammer primary did not spend roaming budget");}
                say(p,"PROJECTILE "+g.getId()+" "+g.birthGameTime()+" "+w.hash+" "+w.cast);
            }
        }
    }}
    private static boolean carrierAlive(ServerPlayer p,Watch w){return w.carriers.stream().anyMatch(id->p.serverLevel().getEntity(id) instanceof GuardianSkillProjectileEntity g&&!g.isRemoved());}
    private static void finish(ServerPlayer p){var w=Objects.requireNonNull(WATCHES.get(p.getUUID()));
        if(!w.paid||w.carriers.isEmpty()||carrierAlive(p,w))throw new IllegalStateException("Actual metric carriers must retire before final owner cleanup");
        GuardianAbilities.cancel(p);w.finished=true;say(p,"CLEANUP "+w.cast+" normal_owner_cancel_after_real_carrier_retirement");
    }
    private static void check(ServerPlayer p){var w=Objects.requireNonNull(WATCHES.get(p.getUUID()));
        if(!w.paid||!w.finished||w.carriers.isEmpty()||carrierAlive(p,w)||NativeRoamingSupers.owns(p)||w.scenario.equals("hammer")&&!w.budgetSpent)throw new IllegalStateException("Incomplete real paid metric flow");
        com.atlanticpho.destiny2mod.Destiny2Mod.LOGGER.info("[MetricExtraFixture] scenario={} hash={} cast={} normalChargeSpent={} meleeCooldown={} actualCarrierIds={} actualHammerBudgetSpent={} cleanup=normal_owner_cancel_after_real_carrier_retirement development=true visualAcceptance=false",w.scenario,w.hash,w.cast,w.spentCharge,w.spentCooldown,w.carriers,w.budgetSpent);
        say(p,"CHECK "+w.cast+" PASS");
    }
    private NativeSkillMetricExtraFixture(){}
}
