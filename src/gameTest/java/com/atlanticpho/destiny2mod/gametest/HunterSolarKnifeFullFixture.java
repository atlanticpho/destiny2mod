package com.atlanticpho.destiny2mod.gametest;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.atlanticpho.destiny2mod.ability.*;
import com.atlanticpho.destiny2mod.armor.*;
import com.atlanticpho.destiny2mod.entity.GuardianSkillProjectileEntity;
import com.atlanticpho.destiny2mod.light.ModAttachmentTypes;
import com.atlanticpho.destiny2mod.network.HunterSolarKnifeLifecyclePacket;
import java.util.*;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.monster.Husk;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.*;
import net.neoforged.bus.api.*;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/** Actual paid slot2 actions, ordinary tagged enemies and swept MC collisions.
 * No synthetic event/contact, free cast or particle injection is admitted. */
@EventBusSubscriber(modid="destiny2mod")
public final class HunterSolarKnifeFullFixture {
    public static final List<String> CASES=List.of("light_ground","light_castflow","light_enemy","light_side","light_cancel","light_death","weighted_ground","weighted_precision","trick_ground","trick_enemy","trick_side");
    private record Hit(int target,NativeHunterSolarKnifeDamage.Event event,float damage){}
    private static final class Watch {
        final String scenario;final long hash;long cast=-1,start=-1;boolean paid,aborted,radiant,refilled;
        final Map<String,Husk> targets=new LinkedHashMap<>();final List<Hit> hits=new ArrayList<>();
        Watch(String name){scenario=name;hash=name.startsWith("light_")?4016776974L:name.startsWith("weighted_")?4016776975L:4016776972L;}
    }
    private static final Map<UUID,Watch> WATCHES=new HashMap<>();
    private static boolean enabled(){return Boolean.getBoolean("destiny2mod.hunterSolarKnifeFullHarness");}
    @SubscribeEvent public static void commands(RegisterCommandsEvent e){if(!enabled())return;var root=Commands.literal("d2hunterknifefull");for(var name:CASES)root.then(Commands.literal(name).executes(c->{prepare(c.getSource().getPlayerOrException(),name);return 1;}));
        root.then(Commands.literal("abort").executes(c->{var p=c.getSource().getPlayerOrException();required(p).aborted=true;NativeMeleeAnimations.cancel(p);return 1;}));
        root.then(Commands.literal("kill").executes(c->{var p=c.getSource().getPlayerOrException();required(p).aborted=true;p.setInvulnerable(false);p.hurt(p.damageSources().genericKill(),Float.MAX_VALUE);if(p.isAlive())throw new IllegalStateException("Actual Hunter knife owner death failed");return 1;}));
        root.then(Commands.literal("check").executes(c->{check(c.getSource().getPlayerOrException());return 1;}));e.getDispatcher().register(root);
    }
    private static Watch required(ServerPlayer p){return Objects.requireNonNull(WATCHES.get(p.getUUID()),"Missing paid Hunter knife fixture");}
    private static Husk target(ServerPlayer p,Watch w,String key,double x,double z,float health){var mob=Objects.requireNonNull(EntityType.HUSK.create(p.serverLevel()));mob.addTag("hunter_solar_knife_fixture");mob.addTag("hunter_knife_"+key);mob.setNoAi(true);mob.setPersistenceRequired();mob.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH).setBaseValue(100);mob.setHealth(health);mob.moveTo(x,80,z,180,0);p.serverLevel().addFreshEntity(mob);w.targets.put(key,mob);return mob;}
    private static void prepare(ServerPlayer p,String name){
        // An earlier suite can leave a genuinely dead player in this shared
        // diagnostic world. Setting its health does not perform vanilla
        // respawn or clear its removed identity. Require that real transition.
        if(!p.isAlive()||p.isRemoved()){p.sendSystemMessage(Component.literal("[HunterKnifeFixture] RESPAWN_REQUIRED"));return;}
        var level=p.serverLevel();GuardianAbilities.cancel(p);p.setGameMode(GameType.SURVIVAL);p.setInvulnerable(true);p.getAbilities().flying=false;p.onUpdateAbilities();
        p.setData(ModAttachmentTypes.GUARDIAN_CLASS.get(),GuardianClass.HUNTER);p.setData(ModAttachmentTypes.CLASS_CHOSEN.get(),true);p.setData(ModAttachmentTypes.GUARDIAN_LOADOUT.get(),GuardianLoadout.empty(GuardianClass.HUNTER,GuardianElement.SOLAR));p.setData(ModAttachmentTypes.MELEE_COOLDOWN.get(),0);p.setData(ModAttachmentTypes.ABILITY_COOLDOWN.get(),200);p.setData(ModAttachmentTypes.ARC_BUSY.get(),0);p.setData(ModAttachmentTypes.ABILITY_CAST.get(),0);p.setData(ModAttachmentTypes.SUPER_ACTIVE.get(),0);
        var watch=new Watch(name);var options=NativeMeleeAnimations.options(GuardianClass.HUNTER,GuardianElement.SOLAR);int selected=-1;for(int i=0;i<options.size();i++)if(options.get(i).inventoryHash()==watch.hash)selected=i;if(selected<0)throw new IllegalStateException("Missing selected Hunter knife actual action "+watch.hash);NativeMeleeAnimations.select(p,selected);
        level.setDayTime(6000);level.setWeatherParameters(6000,0,false,false);level.getGameRules().getRule(GameRules.RULE_DOMOBSPAWNING).set(false,p.server);for(int x=-16;x<=16;x++)for(int z=-12;z<=50;z++){level.setBlock(new BlockPos(x,79,z),Blocks.SMOOTH_STONE.defaultBlockState(),2);for(int y=80;y<=100;y++)level.setBlock(new BlockPos(x,y,z),Blocks.AIR.defaultBlockState(),2);}
        var tags=Set.of("solar_warlock_melee_fixture","hunter_solar_knife_fixture","proximity_knife_fixture","proximity_knife_construct_fixture","hammer_fixture","hammer_strike_fixture","tripmine_fixture","incendiary_fixture","solar_full_fixture","firebolt_fixture","fusion_fixture","thermite_fixture","swarm_fixture","healing_fixture","barricade_fixture","tripmine_construct_fixture","fusion_construct_fixture","incendiary_construct_fixture");for(var entity:level.getEntities((Entity)null,new AABB(-20,79,-20,20,110,55),v->v.getTags().stream().anyMatch(tags::contains)||v instanceof GuardianSkillProjectileEntity g&&HunterSolarKnifeLifecyclePacket.owns(g.inventoryHash())))entity.discard();
        boolean enemy=name.endsWith("enemy")||name.endsWith("precision");if(enemy){target(p,watch,"direct",.5,5,name.endsWith("precision")?1:100);if(watch.hash==4016776972L){target(p,watch,"left",-.3,5,100);target(p,watch,"right",1.3,5,100);}target(p,watch,"neighbor",3,5,100);}
        if(name.equals("light_castflow"))for(int x=-4;x<=4;x++)for(int y=80;y<=95;y++)level.setBlock(new BlockPos(x,y,18),Blocks.STONE.defaultBlockState(),2);
        level.setBlock(new BlockPos(-3,80,4),Blocks.STONE.defaultBlockState(),2);p.teleportTo(level,.5,80,.5,0,name.equals("light_castflow")?-15:enemy?-5:35);p.setDeltaMovement(Vec3.ZERO);p.setHealth(p.getMaxHealth());p.getFoodData().setFoodLevel(20);WATCHES.put(p.getUUID(),watch);GuardianAbilities.sync(p);p.sendSystemMessage(Component.literal("[HunterKnifeFixture] READY "+name));
    }
    @SubscribeEvent(priority=EventPriority.LOWEST) public static void damage(LivingDamageEvent.Post e){if(!enabled()||!(e.getSource()instanceof ArmorEffects.AbilityDamageSource source)||source.hunterSolarKnifeEvent==null)return;for(var w:WATCHES.values())if(w.cast==source.hunterSolarKnifeEvent.cast())w.hits.add(new Hit(e.getEntity().getId(),source.hunterSolarKnifeEvent,e.getNewDamage()));}
    @SubscribeEvent(priority=EventPriority.LOWEST) public static void tick(ServerTickEvent.Post e){if(!enabled())return;for(var p:e.getServer().getPlayerList().getPlayers()){var w=WATCHES.get(p.getUUID());if(w==null)continue;var action=GuardianActionAuthority.tracking(p,GuardianActionAuthority.Channel.HUNTER_THROW);if(w.cast<0&&action!=null){w.cast=action.instance();w.start=action.start();w.paid=p.getData(ModAttachmentTypes.MELEE_COOLDOWN.get())>0;int expected=w.hash==4016776974L?180:w.hash==4016776975L?61:62;if(!w.paid||action.action()!=expected)throw new IllegalStateException("Selected paid Hunter action/accepted baseline mismatch: "+action);p.sendSystemMessage(Component.literal("[HunterKnifeFixture] PAID "+w.cast+" "+w.start));}
        if(!w.hits.isEmpty()){if(w.hash==4016776974L&&NativeMeleeStatuses.radiant(p))w.radiant=true;if(w.hash==4016776975L&&p.getData(ModAttachmentTypes.ABILITY_COOLDOWN.get())==0)w.refilled=true;}
    }}
    private static void check(ServerPlayer p){var w=required(p);if(w.cast<=0||!w.paid)throw new IllegalStateException("No actual paid Hunter knife action");var packets=NativeHunterSolarKnifeEvents.diagnosticPackets(w.cast);var releases=packets.stream().filter(v->v.phase()==1).toList();var contacts=packets.stream().filter(v->v.phase()==3).toList();var removed=packets.stream().filter(v->v.phase()==4).toList();boolean interrupted=w.scenario.endsWith("cancel")||w.scenario.endsWith("death");for(var entity:p.serverLevel().getAllEntities())if(entity instanceof GuardianSkillProjectileEntity g&&g.castIdentity()==w.cast&&g.inventoryHash()==w.hash)throw new IllegalStateException("Actual Hunter knife carrier survived endpoint");
        if(interrupted){if(!w.aborted||!releases.isEmpty()||!contacts.isEmpty()||!w.hits.isEmpty()||packets.stream().noneMatch(v->v.phase()==5))throw new IllegalStateException("Pre-release interrupt leaked actual Hunter carrier/contact/damage");}
        else{var ended=packets.stream().filter(v->v.phase()==2).findFirst().orElseThrow();if(w.hash==4016776972L&&ended.deadline()<ended.serverTick()+201+20)throw new IllegalStateException("Trick MC transport cut selected C33B67 original201tick source tail before explicit20tick delivery grace");var profile=NativeMeleeGameplay.profile(w.hash);if(releases.size()!=profile.projectiles()||contacts.size()!=profile.projectiles()||removed.size()!=profile.projectiles()||packets.stream().noneMatch(v->v.phase()==2))throw new IllegalStateException("Actual per-ordinal release/contact/removal incomplete: "+packets);for(var release:releases){if(release.serverTick()!=w.start+profile.releaseTick())throw new IllegalStateException("Accepted action and MC release clock disagree");if(contacts.stream().noneMatch(v->v.ordinal()==release.ordinal()&&v.projectileId()==release.projectileId()&&v.serverTick()>=release.serverTick())||removed.stream().noneMatch(v->v.ordinal()==release.ordinal()&&v.projectileId()==release.projectileId()))throw new IllegalStateException("Carrier ordinal identity changed across real stages");}
            if(w.scenario.endsWith("enemy")||w.scenario.endsWith("precision")){if(w.hits.isEmpty()||w.hits.stream().anyMatch(h->h.event.inventoryHash()!=w.hash||h.event.cast()!=w.cast||contacts.stream().noneMatch(v->v.serverTick()==h.event.tick())))throw new IllegalStateException("Own independent direct damage did not follow actual contact tick");var neighbor=w.targets.get("neighbor");if(neighbor.getHealth()!=100||w.hits.stream().anyMatch(h->h.target==neighbor.getId()))throw new IllegalStateException("Source Work0 contact wrongly became MC area damage");if(w.scenario.endsWith("precision")&&(!w.refilled||w.targets.get("direct").isAlive()||w.hits.stream().noneMatch(h->h.event.mcPrecision())))throw new IllegalStateException("Accepted Weighted MC precision/class recharge behavior regressed");if(w.hash==4016776974L&&!w.radiant)throw new IllegalStateException("Accepted Lightweight precise radiant behavior regressed");}
            else if(!w.hits.isEmpty())throw new IllegalStateException("Ground-only source contact generated invented living damage");
        }
        Destiny2Mod.LOGGER.info("[HunterKnifeDevelopment] scenario={} hash={} cast={} packets={} ownDirect={} postDamage={} radiant={} classRefill={} nativeParentInputsOpen=true visualAcceptance=false",w.scenario,w.hash,w.cast,packets,NativeHunterSolarKnifeDamage.diagnosticEvents(w.cast),w.hits,w.radiant,w.refilled);p.sendSystemMessage(Component.literal("[HunterKnifeFixture] CHECK "+w.cast+" PASS"));
    }
    private HunterSolarKnifeFullFixture(){}
}
