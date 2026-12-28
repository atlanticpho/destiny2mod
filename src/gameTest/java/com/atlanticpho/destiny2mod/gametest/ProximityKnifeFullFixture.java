package com.atlanticpho.destiny2mod.gametest;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.atlanticpho.destiny2mod.ability.*;
import com.atlanticpho.destiny2mod.armor.*;
import com.atlanticpho.destiny2mod.entity.GuardianSkillProjectileEntity;
import com.atlanticpho.destiny2mod.light.ModAttachmentTypes;
import com.atlanticpho.destiny2mod.network.ProximityKnifeLifecyclePacket;
import com.atlanticpho.destiny2mod.registry.ModRegistry;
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

/** Normal paid slot2 only. Real carrier contacts seed tagged ordinary enemies;
 * no fake collision, query recipient, lifecycle packet or free cast is injected. */
@EventBusSubscriber(modid="destiny2mod")
public final class ProximityKnifeFullFixture {
    private static final long HASH=4016776973L;
    private record Hit(int target,NativeProximityKnifeDamage.Event event,float amount){}
    private static final class Watch {
        final String scenario;long cast=-1,start=-1;boolean paid,aborted,seeded;
        final Map<String,Husk> targets=new LinkedHashMap<>();final List<Hit> hits=new ArrayList<>();
        BarricadeEntity barrier;float barrierInitialHealth;long barrierCreated=-1;
        Watch(String scenario){this.scenario=scenario;}
    }
    private static final Map<UUID,Watch> WATCHES=new HashMap<>();
    private static boolean enabled(){return Boolean.getBoolean("destiny2mod.proximityKnifeFullHarness");}
    @SubscribeEvent public static void commands(RegisterCommandsEvent event){if(!enabled())return;
        var root=Commands.literal("d2proxknife");for(var scenario:List.of("ground","enemy","barrier","empty","region","cover","timeout","cancel","death","side"))root.then(Commands.literal(scenario).executes(c->{prepare(c.getSource().getPlayerOrException(),scenario);return 1;}));
        root.then(Commands.literal("abort").executes(c->{var p=c.getSource().getPlayerOrException();required(p).aborted=true;NativeMeleeAnimations.cancel(p);return 1;}));
        root.then(Commands.literal("kill").executes(c->{var p=c.getSource().getPlayerOrException();required(p).aborted=true;p.setInvulnerable(false);p.hurt(p.damageSources().genericKill(),Float.MAX_VALUE);if(p.isAlive())throw new IllegalStateException("Real owner death failed");return 1;}));
        root.then(Commands.literal("check").executes(c->{check(c.getSource().getPlayerOrException());return 1;}));event.getDispatcher().register(root);
    }
    private static Watch required(ServerPlayer p){return Objects.requireNonNull(WATCHES.get(p.getUUID()),"Missing Proximity development fixture");}
    private static ProximityKnifeLifecyclePacket packet(Watch w,int phase){return NativeProximityKnifeEvents.diagnosticPackets(w.cast).stream().filter(p->p.phase()==phase).findFirst().orElse(null);}
    private static Husk target(ServerPlayer owner,Watch watch,String key,Vec3 point){var mob=Objects.requireNonNull(EntityType.HUSK.create(owner.serverLevel()));mob.addTag("proximity_knife_fixture");mob.addTag("prox_"+key);mob.setNoAi(true);mob.setPersistenceRequired();mob.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH).setBaseValue(100);mob.setHealth(100);mob.moveTo(point.x,80,point.z,180,0);owner.serverLevel().addFreshEntity(mob);watch.targets.put(key,mob);return mob;}
    private static void prepare(ServerPlayer owner,String scenario){if(!owner.isAlive()||owner.isRemoved()){owner.sendSystemMessage(Component.literal("[ProxKnifeFixture] RESPAWN_REQUIRED"));return;}var level=owner.serverLevel();GuardianAbilities.cancel(owner);NativeProximityKnifeGameplay.clear(owner);
        owner.setGameMode(GameType.SURVIVAL);owner.setInvulnerable(true);owner.getAbilities().flying=false;owner.onUpdateAbilities();owner.setData(ModAttachmentTypes.GUARDIAN_CLASS.get(),GuardianClass.HUNTER);owner.setData(ModAttachmentTypes.CLASS_CHOSEN.get(),true);owner.setData(ModAttachmentTypes.GUARDIAN_LOADOUT.get(),GuardianLoadout.empty(GuardianClass.HUNTER,GuardianElement.SOLAR));
        owner.setData(ModAttachmentTypes.MELEE_COOLDOWN.get(),0);owner.setData(ModAttachmentTypes.ARC_BUSY.get(),0);owner.setData(ModAttachmentTypes.ABILITY_CAST.get(),0);owner.setData(ModAttachmentTypes.SUPER_ACTIVE.get(),0);
        var options=NativeMeleeAnimations.options(GuardianClass.HUNTER,GuardianElement.SOLAR);int selected=-1;for(int i=0;i<options.size();i++)if(options.get(i).inventoryHash()==HASH)selected=i;if(selected<0)throw new IllegalStateException("Actual Proximity action missing");NativeMeleeAnimations.select(owner,selected);
        level.setDayTime(6000);level.setWeatherParameters(6000,0,false,false);level.getGameRules().getRule(GameRules.RULE_DOMOBSPAWNING).set(false,owner.server);
        for(int x=-16;x<=16;x++)for(int z=-12;z<=40;z++){level.setBlock(new BlockPos(x,79,z),Blocks.SMOOTH_STONE.defaultBlockState(),2);for(int y=80;y<=100;y++)level.setBlock(new BlockPos(x,y,z),Blocks.AIR.defaultBlockState(),2);}
        var tags=Set.of("solar_warlock_melee_fixture","hunter_solar_knife_fixture","proximity_knife_fixture","proximity_knife_construct_fixture","hammer_fixture","hammer_strike_fixture","tripmine_fixture","incendiary_fixture","solar_full_fixture","firebolt_fixture","fusion_fixture","thermite_fixture","swarm_fixture","healing_fixture","barricade_fixture","tripmine_construct_fixture","fusion_construct_fixture","incendiary_construct_fixture");
        for(var entity:level.getEntities((Entity)null,new AABB(-20,79,-20,20,110,45),e->e.getTags().stream().anyMatch(tags::contains)||e instanceof GuardianSkillProjectileEntity p&&p.inventoryHash()==HASH))entity.discard();
        var watch=new Watch(scenario);if(scenario.equals("enemy"))target(owner,watch,"direct",new Vec3(.5,80,5));
        level.setBlock(new BlockPos(-3,80,4),Blocks.STONE.defaultBlockState(),2);owner.teleportTo(level,.5,80,.5,0,Set.of("enemy","barrier").contains(scenario)?0:35);owner.setDeltaMovement(Vec3.ZERO);owner.setHealth(owner.getMaxHealth());owner.getFoodData().setFoodLevel(20);WATCHES.put(owner.getUUID(),watch);GuardianAbilities.sync(owner);owner.sendSystemMessage(Component.literal("[ProxKnifeFixture] READY "+scenario));
    }
    /** The real Hunter owner cannot sustain a Titan construct. The dedicated
     * tagged pane exists for the actual pre-eye swept contact, then follows the
     * unchanged owner-class removal rule next tick. No synthetic hit is sent. */
    @SubscribeEvent public static void joining(net.neoforged.neoforge.event.entity.EntityJoinLevelEvent event){if(!enabled()||event.getLevel().isClientSide||!(event.getEntity()instanceof GuardianSkillProjectileEntity carrier)||carrier.inventoryHash()!=HASH||!(carrier.getOwner()instanceof ServerPlayer owner))return;var watch=WATCHES.get(owner.getUUID());if(watch==null||!watch.scenario.equals("barrier")||watch.barrier!=null)return;
        var wall=new BarricadeEntity(ModRegistry.BARRICADE.get(),owner.serverLevel());wall.owner=owner.getUUID();wall.addTag("proximity_knife_construct_fixture");wall.setYRot(owner.getYRot());var point=owner.position().add(owner.getLookAngle().scale(.18));wall.setPos(point.x,owner.getY(),point.z);wall.refreshBox();owner.serverLevel().addFreshEntity(wall);watch.barrier=wall;watch.barrierInitialHealth=wall.health();watch.barrierCreated=owner.level().getGameTime();
    }
    @SubscribeEvent(priority=EventPriority.LOWEST) public static void damage(LivingDamageEvent.Post event){if(!enabled()||!(event.getSource()instanceof ArmorEffects.AbilityDamageSource source)||source.proximityKnifeEvent==null)return;for(var watch:WATCHES.values())if(watch.cast==source.proximityKnifeEvent.cast())watch.hits.add(new Hit(event.getEntity().getId(),source.proximityKnifeEvent,event.getNewDamage()));}
    @SubscribeEvent(priority=EventPriority.LOWEST) public static void tick(ServerTickEvent.Post event){if(!enabled())return;for(var owner:event.getServer().getPlayerList().getPlayers()){
        var watch=WATCHES.get(owner.getUUID());if(watch==null)continue;var action=GuardianActionAuthority.tracking(owner,GuardianActionAuthority.Channel.HUNTER_THROW);
        if(watch.cast<0&&action!=null){watch.cast=action.instance();watch.start=action.start();watch.paid=owner.getData(ModAttachmentTypes.MELEE_COOLDOWN.get())>0;if(!watch.paid)throw new IllegalStateException("Proximity cast did not spend real melee energy");owner.sendSystemMessage(Component.literal("[ProxKnifeFixture] PAID "+watch.cast+" "+watch.start));}
        if(watch.barrier!=null&&watch.barrier.health()!=watch.barrierInitialHealth)throw new IllegalStateException("Proximity knife surface contact still entered generic construct direct+splash health damage");
        // Actual target removal after the real convex trigger leaves an empty
        // region at the later business event; no query/hit is manufactured.
        if(watch.scenario.equals("empty")&&packet(watch,ProximityKnifeLifecyclePacket.TRIGGERED)!=null)for(var target:watch.targets.values())if(!target.isRemoved())target.discard();
        var contact=packet(watch,ProximityKnifeLifecyclePacket.ATTACHED);if(contact==null||watch.seeded||Set.of("timeout","cancel","death").contains(watch.scenario))continue;watch.seeded=true;
        var normal=contact.normal().normalize();var lateral=normal.cross(new Vec3(0,1,0));if(lateral.lengthSqr()<1e-8)lateral=new Vec3(1,0,0);else lateral=lateral.normalize();
        target(owner,watch,"trigger",contact.position().add(normal.scale(.9)));
        double regionRadiusMC=NativeProximityKnifeSourcePolicy.REGION_RADIUS_SOURCE*NativeProximityKnifeGameplay.EXPLICIT_MC_QUERY_SCALE/NativeProximityKnifeSourcePolicy.SOURCE_UNITS_PER_BLOCK;
        var outside=target(owner,watch,"outside",contact.position().add(lateral.scale(regionRadiusMC+1)));
        // This MC no-hit control must remain outside the source sphere after
        // the common metric conversion. The retired fixed3.8-block point is
        // inside today's6-source-unit region. Include the actual MC collider,
        // rather than comparing only its centre with the effect radius.
        double colliderMarginMC=Math.hypot(outside.getBoundingBox().getXsize()/2,outside.getBoundingBox().getZsize()/2);
        double numericMarginMC=.25;
        var outsidePoint=contact.position().add(lateral.scale(regionRadiusMC+colliderMarginMC+numericMarginMC));
        outside.teleportTo(outsidePoint.x,80,outsidePoint.z);outside.setDeltaMovement(Vec3.ZERO);
        double closestMC=Math.sqrt(outside.getBoundingBox().distanceToSqr(contact.position()));
        Destiny2Mod.LOGGER.info("[ProxKnifeOutsideFixture] cast={} tick={} origin={} normal={} lateral={} radiusSource={} explicitMCQueryScale={} metric={} radiusMC={} colliderMarginMC={} numericMarginMC={} target={} position={} bounds={} closestMC={}",watch.cast,owner.level().getGameTime(),contact.position(),normal,lateral,NativeProximityKnifeSourcePolicy.REGION_RADIUS_SOURCE,NativeProximityKnifeGameplay.EXPLICIT_MC_QUERY_SCALE,NativeProximityKnifeSourcePolicy.SOURCE_UNITS_PER_BLOCK,regionRadiusMC,colliderMarginMC,numericMarginMC,outside.getId(),outside.position(),outside.getBoundingBox(),closestMC);
        if(!(closestMC>regionRadiusMC))throw new IllegalStateException("Actual Proximity outside control is inside the source-derived MC sphere");
        if(Set.of("region","cover","side").contains(watch.scenario))target(owner,watch,"region_neighbor",contact.position().add(lateral.scale(2.35)));
        if(watch.scenario.equals("cover")){target(owner,watch,"covered",contact.position().add(lateral.scale(-1.8)));var block=BlockPos.containing(contact.position().add(lateral.scale(-.9)));for(int y=0;y<3;y++)for(int side=-1;side<=1;side++)owner.serverLevel().setBlock(block.offset(Math.abs(lateral.x)>.5?0:side,y,Math.abs(lateral.x)>.5?side:0),Blocks.STONE.defaultBlockState(),2);}
    }}
    private static void check(ServerPlayer owner){var w=required(owner);if(w.cast<=0||!w.paid)throw new IllegalStateException("No actual paid Proximity cast");var release=packet(w,1);var contact=packet(w,3);var trigger=packet(w,5);var detonation=packet(w,6);var stop=packet(w,7);
        if(NativeProximityKnifeGameplay.diagnosticTraps(w.cast)!=0)throw new IllegalStateException("Attached trap survived terminal/cleanup");for(var entity:owner.serverLevel().getAllEntities())if(entity instanceof GuardianSkillProjectileEntity p&&p.castIdentity()==w.cast&&p.inventoryHash()==HASH)throw new IllegalStateException("Actual Proximity carrier survived terminal");
        var completed=packet(w,ProximityKnifeLifecyclePacket.REGION_COMPLETED);boolean interrupted=Set.of("cancel","death").contains(w.scenario);
        if(interrupted){if(!w.aborted||release!=null||contact!=null||trigger!=null||detonation!=null||completed!=null||stop==null||!w.hits.isEmpty())throw new IllegalStateException("Pre-release interrupt leaked carrier, query or damage");}
        else{if(release==null||contact==null||release.serverTick()!=w.start+6)throw new IllegalStateException("Actual action/release/contact incomplete");
            if(w.scenario.equals("timeout")){if(trigger!=null||detonation!=null||completed!=null||stop==null||stop.serverTick()!=contact.serverTick()+200||!w.hits.isEmpty())throw new IllegalStateException("MC attached lifetime/quiet timeout produced false burst");}
            else{var armed=packet(w,4);if(armed==null||armed.serverTick()!=contact.serverTick()+8||trigger==null||trigger.serverTick()<armed.serverTick()||detonation==null||detonation.serverTick()!=trigger.serverTick()+8)throw new IllegalStateException("Actual convex query/MC arm/source .4f clock incomplete: "+NativeProximityKnifeEvents.diagnosticPackets(w.cast));
                if(completed==null||completed.serverTick()!=detonation.serverTick()||NativeProximityKnifeEvents.diagnosticPackets(w.cast).stream().filter(p->p.phase()==ProximityKnifeLifecyclePacket.REGION_COMPLETED).count()!=1)throw new IllegalStateException("Actual region normal-return completion missing or duplicated");
                if(w.scenario.equals("barrier")){if(w.barrier==null||!owner.getUUID().equals(w.barrier.owner)||w.barrier.health()!=w.barrierInitialHealth||w.barrierCreated!=release.serverTick()||contact.serverTick()!=release.serverTick()||NativeSolarGrenadeConstructDamage.closestPoint(w.barrier,contact.position()).distanceTo(contact.position())>.1||Math.abs(contact.normal().y)>1e-6||Math.abs(contact.normal().z)<.999)throw new IllegalStateException("Actual same-release swept owner-pane attachment was not preserved independently of its one-tick fixture lifetime");}
                var accepted=NativeProximityKnifeDamage.diagnosticAttempts(w.cast);var near=w.targets.get("trigger");if(w.scenario.equals("empty")){if(!accepted.isEmpty()||!w.hits.isEmpty())throw new IllegalStateException("Empty completed region invented recipient damage");}else if(near==null||accepted.stream().noneMatch(r->r.target()==near.getId()&&r.accepted()))throw new IllegalStateException("True convex trigger target did not receive independent region event");
                for(var hit:w.hits)if(hit.event.kind()==NativeProximityKnifeDamage.Kind.REGION&&hit.event.tick()!=detonation.serverTick())throw new IllegalStateException("Region hurt occurred outside own event tick");
                for(var group:w.hits.stream().filter(h->h.event.kind()==NativeProximityKnifeDamage.Kind.REGION).collect(java.util.stream.Collectors.groupingBy(Hit::target)).values())if(group.size()!=1)throw new IllegalStateException("One source region event hit same target repeatedly");
                for(var key:List.of("outside","covered")){var target=w.targets.get(key);
                    if(target!=null){double radiusMC=NativeProximityKnifeSourcePolicy.REGION_RADIUS_SOURCE*NativeProximityKnifeGameplay.EXPLICIT_MC_QUERY_SCALE/NativeProximityKnifeSourcePolicy.SOURCE_UNITS_PER_BLOCK;double closestMC=Math.sqrt(target.getBoundingBox().distanceToSqr(detonation.position()));
                        Destiny2Mod.LOGGER.info("[ProxKnifeBoundaryCheck] cast={} control={} target={} actualEventOrigin={} position={} bounds={} closestMC={} radiusMC={} health={} accepted={}",w.cast,key,target.getId(),detonation.position(),target.position(),target.getBoundingBox(),closestMC,radiusMC,target.getHealth(),accepted.stream().anyMatch(r->r.target()==target.getId()&&r.accepted()));
                        if(key.equals("outside")&&!(closestMC>radiusMC))throw new IllegalStateException("Proximity outside fixture moved inside actual independent event radius: target="+target.getId()+" distance="+closestMC+" radius="+radiusMC);
                        if(accepted.stream().anyMatch(r->r.target()==target.getId()&&r.accepted())||w.hits.stream().anyMatch(r->r.target()==target.getId())||target.getHealth()!=100)throw new IllegalStateException("Own region crossed radius/cover boundary: "+key+" target="+target.getId()+" distance="+closestMC+" radius="+radiusMC+" health="+target.getHealth());
                    }
                }
                var neighbor=w.targets.get("region_neighbor");if(neighbor!=null&&accepted.stream().noneMatch(r->r.target()==neighbor.getId()&&r.accepted()&&r.weight()>0&&r.weight()<.99f))throw new IllegalStateException("Real neighbor did not exercise original own falloff");
                if(w.scenario.equals("enemy")){var direct=w.targets.get("direct");if(contact.anchorId()!=direct.getId()||w.hits.stream().noneMatch(h->h.target==direct.getId()&&h.event.kind()==NativeProximityKnifeDamage.Kind.DIRECT)||w.hits.stream().noneMatch(h->h.target==direct.getId()&&h.event.kind()==NativeProximityKnifeDamage.Kind.REGION))throw new IllegalStateException("Real enemy attach/direct/independent region stages incomplete");}
            }
        }
        Destiny2Mod.LOGGER.info("[ProximityKnifeDevelopment] scenario={} cast={} packets={} hits={} region={} sourceInputsUnresolved=true visualAcceptance=false",w.scenario,w.cast,NativeProximityKnifeEvents.diagnosticPackets(w.cast),w.hits,NativeProximityKnifeDamage.diagnosticAttempts(w.cast));owner.sendSystemMessage(Component.literal("[ProxKnifeFixture] CHECK "+w.cast+" PASS"));
    }
    private ProximityKnifeFullFixture(){}
}
