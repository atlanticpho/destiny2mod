package com.atlanticpho.destiny2mod.gametest;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.atlanticpho.destiny2mod.ability.*;
import com.atlanticpho.destiny2mod.armor.GuardianClass;
import com.atlanticpho.destiny2mod.entity.GuardianSkillProjectileEntity;
import com.atlanticpho.destiny2mod.light.ModAttachmentTypes;
import com.mojang.brigadier.arguments.LongArgumentType;
import java.util.*;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/** Isolated development arena. Only normal paid C2S can create the grenade. */
@EventBusSubscriber(modid="destiny2mod")
public final class SwarmGrenadeFullFixture {
    private static final long HASH=3199702642L;
    private static final class Watch {
        final String scenario;final long start;long cast=-1,birth=-1,contact=-1;int bounces=-1;boolean paid,acquired;
        int policyStage,observer=-1;long stageTick,queryMark;boolean policyDone;
        Zombie first,second,regionCovered,coverControl;boolean coverDiagnosed;final Set<BlockPos> queryWall=new HashSet<>();
        Watch(String scenario,long start){this.scenario=scenario;this.start=start;}
    }
    private static final Map<UUID,Watch> WATCHES=new HashMap<>();
    private static boolean enabled(){return Boolean.getBoolean("destiny2mod.swarmGrenadeFullHarness");}
    @SubscribeEvent public static void commands(RegisterCommandsEvent e){if(!enabled())return;
        var root=Commands.literal("d2swarmfull");
        for(String name:List.of("ground","cover","air","cancel","death","side","idle","acquire","entity","moving","live_cancel","live_death","retarget","occluded","region"))root.then(Commands.literal(name).executes(c->{prepare(c.getSource().getPlayerOrException(),name);return 1;}));
        root.then(Commands.literal("view").executes(c->{var p=c.getSource().getPlayerOrException();p.teleportTo(p.serverLevel(),.5,80,.5,0,0);p.sendSystemMessage(Component.literal("[SwarmFixture] VIEW_READY"));return 1;}));
        root.then(Commands.literal("kill").executes(c->{var p=c.getSource().getPlayerOrException();p.setInvulnerable(false);p.hurt(p.damageSources().genericKill(),Float.MAX_VALUE);if(p.isAlive())throw new IllegalStateException("Actual caster was not killed");return 1;}));
        root.then(Commands.literal("hits").then(Commands.argument("cast",LongArgumentType.longArg(1)).executes(c->{
            var p=c.getSource().getPlayerOrException();var w=WATCHES.get(p.getUUID());long cast=LongArgumentType.getLong(c,"cast");
            if(w==null||w.cast!=cast||!w.paid)throw new IllegalStateException("Not an actual paid Swarm cast");
            for(var entity:p.serverLevel().getAllEntities())if(entity instanceof GuardianSkillProjectileEntity g&&g.inventoryHash()==HASH&&g.getOwner()!=null&&g.getOwner().getUUID().equals(p.getUUID()))throw new IllegalStateException("Actual Swarm projectile remained after retirement");
            var attempts=NativeSwarmGrenadeDamage.diagnosticAttempts(cast);
            var once=new HashSet<String>();var acceptedEvents=new HashMap<String,Integer>();
            for(var attempt:attempts){
                if(!once.add(attempt.child()+":"+attempt.target()))throw new IllegalStateException("One Swarm child delivered its contact region twice to the same actor");
                if(attempt.work()!=16||Math.abs(attempt.radiusSource()-Float.intBitsToFloat(0x3fb33333))>1e-6)
                    throw new IllegalStateException("Ordinary MC absence selected an invented native category/tag branch or query scale");
                if(attempt.accepted())acceptedEvents.merge(attempt.target()+":"+attempt.tick(),1,Integer::sum);
                Destiny2Mod.LOGGER.info("[SwarmOwnRegionDiagnostic] cast={} tick={} child={} directContactTarget={} target={} work={} sourceDistance={} sourceRadius={} weight={} accepted={}",cast,attempt.tick(),attempt.child(),attempt.directContactTarget(),attempt.target(),attempt.work(),attempt.distanceSource(),attempt.radiusSource(),attempt.weight(),attempt.accepted());
            }
            var observedEvents=new HashMap<String,Integer>();
            for(var event:SolarGrenadeDamageEventDiagnostic.events(cast))observedEvents.merge(event.target()+":"+event.tick(),1,Integer::sum);
            if(!acceptedEvents.equals(observedEvents))throw new IllegalStateException("Actual Swarm health events differ from the independently selected contact recipients");
            if(w.scenario.equals("region")&&attempts.stream().noneMatch(a->a.accepted()&&a.directContactTarget()>=0&&a.target()!=a.directContactTarget()
                    &&a.target()==w.second.getId()&&w.second.getTags().contains("swarm_region_neighbor")&&a.weight()>0&&a.weight()<.99f))
                throw new IllegalStateException("Paid Swarm region case did not observe the tagged neighbor receiving source falloff from a different actual swept recipient");
            boolean policy=policy(w.scenario);
            if(policy&&!w.policyDone)throw new IllegalStateException("Actual paid source target-policy sequence did not complete");
            boolean normal=policy||w.scenario.equals("region")||w.scenario.equals("ground")||w.scenario.equals("cover")||w.scenario.equals("side")||w.scenario.equals("acquire")||w.scenario.equals("moving")||w.scenario.equals("entity");int n=0;
            if(normal||w.scenario.equals("idle"))for(int i=0;i<NativeSwarmGrenadeEvents.MAX_DRONES;i++){
                var launch=NativeSwarmGrenadeEvents.diagnosticPacket(cast,8+i);var removed=NativeSwarmGrenadeEvents.diagnosticPacket(cast,48+i);
                if(launch==null||removed==null||launch.projectileId()!=removed.projectileId())throw new IllegalStateException("Actual nine Swarm child associations were not completed");
                if(w.scenario.equals("idle")&&NativeSwarmGrenadeEvents.diagnosticPacket(cast,32+i)!=null)throw new IllegalStateException("Idle lifespan removal manufactured a contact");
            }
            for(var t:p.serverLevel().getEntitiesOfClass(Zombie.class,new net.minecraft.world.phys.AABB(-20,79,-20,150,150,150),z->z.getTags().contains("swarm_fixture"))){
                boolean expected=normal&&t.getTags().contains("swarm_inside")||w.scenario.equals("air")&&t.getTags().contains("swarm_air_inside")
                    ||w.scenario.equals("region")&&t.getTags().contains("swarm_region_neighbor");n++;
                boolean optional=policy&&t==w.second;
                Destiny2Mod.LOGGER.info("[SwarmHitDiagnostic] cast={} id={} tags={} expectedHit={} eligibleSecondary={} position={} bounds={} health={}/{} metric={}",cast,t.getId(),t.getTags(),expected,optional,t.position(),t.getBoundingBox(),t.getHealth(),t.getMaxHealth(),NativeSkillMetric.SOURCE_UNITS_PER_BLOCK);
                // The policy case deliberately exposes two legal hostile
                // actors. Other children may contact the initially selected
                // secondary while the observed child completes replacement.
                if(!optional&&(t.getHealth()<t.getMaxHealth())!=expected)throw new IllegalStateException("Swarm damage/cover boundary differs: id="+t.getId()+" tags="+t.getTags()+" expected="+expected+" position="+t.position()+" health="+t.getHealth()+"/"+t.getMaxHealth());
            }
            if(w.scenario.startsWith("live_")&&NativeSwarmGrenadeEvents.diagnosticPacket(cast,4)==null)throw new IllegalStateException("Actual deployed swarm did not publish forced STOP");
            if(n!=(w.scenario.equals("retarget")?4:5))throw new IllegalStateException("Actual target membership differs");
            p.sendSystemMessage(Component.literal("[SwarmFixture] HITS "+cast+" PASS"));return 1;
        })));
        e.getDispatcher().register(root);
    }
    private static void prepare(ServerPlayer p,String name){
        var l=p.serverLevel();GuardianAbilities.cancel(p);NativeGrenadeGameplay.clear(p);
        p.setGameMode(GameType.SURVIVAL);p.setInvulnerable(true);p.getAbilities().flying=false;p.onUpdateAbilities();
        p.setData(ModAttachmentTypes.GUARDIAN_CLASS.get(),GuardianClass.TITAN);p.setData(ModAttachmentTypes.CLASS_CHOSEN.get(),true);
        p.setData(ModAttachmentTypes.GUARDIAN_LOADOUT.get(),GuardianLoadout.empty(GuardianClass.TITAN,GuardianElement.SOLAR));
        p.setData(ModAttachmentTypes.GRENADE_COOLDOWN.get(),0);p.setData(ModAttachmentTypes.ARC_BUSY.get(),0);p.setData(ModAttachmentTypes.ABILITY_CAST.get(),0);p.setData(ModAttachmentTypes.SUPER_ACTIVE.get(),0);
        var options=NativeGrenadeAnimations.options(GuardianClass.TITAN,GuardianElement.SOLAR);int selected=-1;
        for(int i=0;i<options.size();i++)if(options.get(i).inventoryHash()==HASH)selected=i;
        if(selected<0)throw new IllegalStateException("Actual basic Swarm option missing");NativeGrenadeAnimations.select(p,selected);
        l.setDayTime(6000);l.setWeatherParameters(6000,0,false,false);l.getGameRules().getRule(GameRules.RULE_DOMOBSPAWNING).set(false,p.server);
        for(int x=-20;x<=24;x++)for(int z=-20;z<=40;z++){
            l.setBlock(new BlockPos(x,79,z),Blocks.SMOOTH_STONE.defaultBlockState(),2);
            for(int y=80;y<=86;y++)l.setBlock(new BlockPos(x,y,z),Blocks.AIR.defaultBlockState(),2);
        }
        NativeSolarDiagnosticFixtureCleanup.clear(l,new net.minecraft.world.phys.AABB(-20,79,-20,150,150,150));
        for(var t:l.getEntities((net.minecraft.world.entity.Entity)null,new net.minecraft.world.phys.AABB(-20,79,-20,25,100,40),x->x instanceof net.minecraft.world.entity.item.ItemEntity||x instanceof net.minecraft.world.entity.ExperienceOrb))t.discard();
        // Source sphere6 through NativeSkillMetric. Side/far targets and cover must
        // remain outside actual acquisition/contact, not just a number check.
        double[][] targets={{-12,5,0},{.5,5.5,1},{12,5,0},{name.equals("cover")?3.5:.5,name.equals("cover")?5:-12,0},{.5,13.5,0}};
        if(name.equals("idle")||policy(name)||name.equals("region"))for(var row:targets){row[0]+=100;row[1]+=100;}
        var watch=new Watch(name,l.getGameTime());
        int targetOrdinal=0;
        for(var row:targets){
            var t=EntityType.HUSK.create(l);if(t==null)throw new IllegalStateException("Target allocation failed");
            t.addTag("swarm_fixture");if(row[2]==1)t.addTag("swarm_air_inside");if(row[2]==1)t.addTag("swarm_inside");t.setNoAi(true);t.setPersistenceRequired();
            t.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH).setBaseValue(1024);t.setHealth(t.getMaxHealth());
            if(policy(name)||name.equals("region")){t.setNoGravity(true);if(row[2]==1)watch.first=t;else if(watch.second==null)watch.second=t;}
            if(name.equals("region")){
                if(targetOrdinal==0)t.addTag("swarm_region_neighbor");
                else if(targetOrdinal==1)t.addTag("swarm_region_direct");
                else if(targetOrdinal==3){t.addTag("swarm_region_covered");watch.regionCovered=t;}
                else t.addTag("swarm_region_far");
            }
            if(name.equals("cover")&&targetOrdinal==3){t.addTag("swarm_covered");watch.coverControl=t;t.setNoGravity(true);}
            t.moveTo(row[0],80,(name.equals("idle")||name.equals("acquire")||name.startsWith("live_"))&&row[2]==1?13.5:row[1],180,0);l.addFreshEntity(t);
            targetOrdinal++;
        }
        if(name.equals("cover")){
            // This is an MC visibility control, not a wall that constrains
            // the source steering path. With the current common metric the
            // real nine-child launch can go around/above the old finite
            // x2/z2..12/y80..84 panel and legitimately contact its far side.
            // A sealed shell guarantees actual occlusion while its two-cell
            // interior keeps the unchanged MC actor clear of suffocation.
            var cage=new BlockPos(3,80,5);
            for(int dx=-1;dx<=1;dx++)for(int dz=-1;dz<=1;dz++)for(int dy=-1;dy<=2;dy++){
                boolean shell=dx!=0||dz!=0||dy==-1||dy==2;
                l.setBlock(cage.offset(dx,dy,dz),(shell?Blocks.STONE:Blocks.AIR).defaultBlockState(),2);
            }
            watch.coverControl.teleportTo(cage.getX()+.5,cage.getY(),cage.getZ()+.5);
            watch.coverControl.setDeltaMovement(net.minecraft.world.phys.Vec3.ZERO);
            if(l.getBlockCollisions(watch.coverControl,watch.coverControl.getBoundingBox()).iterator().hasNext())throw new IllegalStateException("Swarm covered control intersects its actual stone shell");
            Destiny2Mod.LOGGER.info("[SwarmCoverFixture] target={} tags={} interiorOrigin={} shellMin={} shellMax={} position={} bounds={} metric={}",watch.coverControl.getId(),watch.coverControl.getTags(),cage,cage.offset(-1,-1,-1),cage.offset(1,2,1),watch.coverControl.position(),watch.coverControl.getBoundingBox(),NativeSkillMetric.SOURCE_UNITS_PER_BLOCK);
        }
        p.teleportTo(l,.5,80,.5,0,name.equals("air")?-65:name.equals("entity")?0:List.of("cancel","death").contains(name)?-35:55);p.setDeltaMovement(net.minecraft.world.phys.Vec3.ZERO);p.setHealth(p.getMaxHealth());p.getFoodData().setFoodLevel(20);
        GuardianAbilities.sync(p);WATCHES.put(p.getUUID(),watch);
        p.sendSystemMessage(Component.literal("[SwarmFixture] READY "+name+" "+l.getGameTime()));
    }
    @SubscribeEvent public static void tick(ServerTickEvent.Post e){if(!enabled())return;
        for(var p:e.getServer().getPlayerList().getPlayers()){
            var w=WATCHES.get(p.getUUID());if(w==null)continue;
            var a=GuardianActionAuthority.tracking(p,GuardianActionAuthority.Channel.HUNTER_THROW);if(a!=null&&w.cast<0){w.cast=a.instance();w.paid=p.getData(ModAttachmentTypes.GRENADE_COOLDOWN.get())>0;}
            var field=w.cast<0?null:NativeSwarmGrenadeEvents.diagnosticPacket(w.cast,2);
            if(field!=null&&w.scenario.equals("cover")&&!w.coverDiagnosed){
                w.coverDiagnosed=true;
                if(w.coverControl==null||p.serverLevel().getBlockCollisions(w.coverControl,w.coverControl.getBoundingBox()).iterator().hasNext())throw new IllegalStateException("Actual Swarm covered control was absent or inside solid stone");
                boolean visible=MeleeCombat.visible(p,field.position(),w.coverControl.getBoundingBox().getCenter());
                Destiny2Mod.LOGGER.info("[SwarmCoverActualField] cast={} tick={} fieldTick={} field={} target={} tags={} position={} bounds={} visible={} health={}",w.cast,p.level().getGameTime(),field.serverTick(),field.position(),w.coverControl.getId(),w.coverControl.getTags(),w.coverControl.position(),w.coverControl.getBoundingBox(),visible,w.coverControl.getHealth());
                if(visible)throw new IllegalStateException("Actual Swarm cover control is visible from the real deployment point");
            }
            if(field!=null&&w.scenario.equals("region")&&!w.acquired&&p.level().getGameTime()-field.serverTick()>=2){
                var launch=NativeSwarmGrenadeEvents.diagnosticPacket(w.cast,12);var drone=launch==null?null:p.serverLevel().getEntity(launch.projectileId());
                if(!(drone instanceof GuardianSkillProjectileEntity child))throw new IllegalStateException("Actual central Swarm child retired before region fixture placement");
                var velocity=child.getDeltaMovement();var forward=velocity.lengthSqr()>1e-8?velocity.normalize():new net.minecraft.world.phys.Vec3(0,0,1);
                var centre=child.position().add(forward.scale(.6));centre=new net.minecraft.world.phys.Vec3(centre.x,Math.max(80.95,centre.y),centre.z);
                var right=forward.cross(new net.minecraft.world.phys.Vec3(0,1,0));if(right.lengthSqr()<1e-8)right=new net.minecraft.world.phys.Vec3(1,0,0);else right=right.normalize();
                place(w.first,centre);place(w.second,centre.add(right.scale(.75)));
                // Keep a separately tagged real occluded collider and two
                // far actors as strict no-damage controls. The stone shell
                // has a two-cell-high empty interior, so it cannot injure
                // the target by suffocation or become a false damage signal.
                var cage=BlockPos.containing(centre.subtract(right.scale(4)));
                for(int dx=-1;dx<=1;dx++)for(int dz=-1;dz<=1;dz++)for(int dy=-1;dy<=2;dy++){
                    boolean shell=dx!=0||dz!=0||dy==-1||dy==2;
                    p.serverLevel().setBlock(cage.offset(dx,dy,dz),(shell?Blocks.STONE:Blocks.AIR).defaultBlockState(),2);
                }
                w.regionCovered.teleportTo(cage.getX()+.5,cage.getY(),cage.getZ()+.5);w.regionCovered.setDeltaMovement(net.minecraft.world.phys.Vec3.ZERO);
                if(MeleeCombat.visible(p,centre,w.regionCovered.getBoundingBox().getCenter()))throw new IllegalStateException("Region fixture's actual covered control is visible through stone");
                w.acquired=true;
                Destiny2Mod.LOGGER.info("[SwarmRegionPlacement] cast={} actualChild={} tick={} point={} velocity={} directCentre={} neighborCentre={}",w.cast,child.getId(),p.level().getGameTime(),child.position(),velocity,w.first.getBoundingBox().getCenter(),w.second.getBoundingBox().getCenter());
            }
            if(field!=null&&policy(w.scenario)&&!w.policyDone)policyTick(p,w,field.serverTick());
            if(field!=null&&(w.scenario.equals("idle")||w.scenario.equals("acquire"))){
                long age=p.level().getGameTime()-field.serverTick();
                if(age>=2&&age<=4)for(int i=0;i<NativeSwarmGrenadeEvents.MAX_DRONES;i++){
                    var launch=NativeSwarmGrenadeEvents.diagnosticPacket(w.cast,8+i);
                    var drone=launch==null?null:p.serverLevel().getEntity(launch.projectileId());
                    if(!(drone instanceof GuardianSkillProjectileEntity g)||g.swarmTracking()||g.position().distanceTo(launch.position())<.4)throw new IllegalStateException("Unacquired source drone did not continue its launch motion");
                }
                if(w.scenario.equals("acquire")&&!w.acquired&&age>=5){
                    w.acquired=true;
                    for(var target:p.serverLevel().getEntitiesOfClass(Zombie.class,new net.minecraft.world.phys.AABB(-20,79,-20,25,100,40),z->z.getTags().contains("swarm_fixture")&&z.getTags().contains("swarm_inside")))target.teleportTo(.5,80.5,5.5);
                    Destiny2Mod.LOGGER.info("[SwarmAcquireDiagnostic] cast={} fieldAge={} moved_actual_target_into_range",w.cast,age);
                }
            }
            if(field!=null&&w.scenario.equals("moving")){
                long age=p.level().getGameTime()-field.serverTick();
                if(age==18||age==30){
                    for(var t:p.serverLevel().getEntitiesOfClass(Zombie.class,new net.minecraft.world.phys.AABB(-20,79,-20,25,100,40),z->z.getTags().contains("swarm_fixture")&&z.getTags().contains("swarm_inside")))t.teleportTo(age==18?3.5:-2.5,80,7.5);
                    Destiny2Mod.LOGGER.info("[SwarmMovingDiagnostic] cast={} fieldAge={} moved_actual_target",w.cast,age);
                }
            }
            for(var entity:p.serverLevel().getAllEntities())if(entity instanceof GuardianSkillProjectileEntity g&&g.getOwner()==p&&g.inventoryHash()==HASH){
                w.birth=g.birthGameTime();
                if(!g.isDerivedProjectile()&&g.isResting()&&w.contact<0)w.contact=p.level().getGameTime();
                Destiny2Mod.LOGGER.info("[SwarmProjectileDiagnostic] cast={} tick={} id={} child={} resting={} birth={} position={} velocity={} tracking={} activeSeconds={} target={} queries={} decision={}",w.cast,p.level().getGameTime(),g.getId(),g.isDerivedProjectile(),g.isResting(),w.birth,g.position(),g.getDeltaMovement(),g.swarmTracking(),g.swarmActiveSeconds(),g.swarmTargetId(),g.swarmQueryCount(),g.swarmTargetDecision());
            }
        }
    }
    private static boolean policy(String name){return name.equals("retarget")||name.equals("occluded");}
    private static void place(Zombie t,net.minecraft.world.phys.Vec3 centre){t.teleportTo(centre.x,centre.y-t.getBbHeight()/2,centre.z);t.setDeltaMovement(net.minecraft.world.phys.Vec3.ZERO);}
    private static void policyTick(ServerPlayer p,Watch w,long fieldTick){
        long now=p.level().getGameTime();if(now-fieldTick<2)return;
        if(w.observer<0){var launch=NativeSwarmGrenadeEvents.diagnosticPacket(w.cast,12);if(launch==null)throw new IllegalStateException("Actual central source child missing");w.observer=launch.projectileId();w.stageTick=now;}
        var entity=p.serverLevel().getEntity(w.observer);
        if(!(entity instanceof GuardianSkillProjectileEntity g))throw new IllegalStateException("Paid policy observer contacted before controlled sequence completed");
        if(now-w.stageTick>12)throw new IllegalStateException("Actual Swarm policy stage timeout "+w.scenario+" "+w.policyStage);
        var here=g.position();
        if(w.policyStage==0){
            // Physical body boundary: centre outside3 can intersect sphere3;
            // a farther collider must be excluded. Test actual world actors.
            place(w.first,here.add(3.2,0,0));place(w.second,here.add(-3.4,0,0));
            var members=new HashSet<net.minecraft.world.entity.LivingEntity>();
            for(var c:new NativeSwarmMcTargets(p,here).sphere(6))members.add(c.actor());
            if(!members.contains(w.first)||members.contains(w.second))throw new IllegalStateException("Actual source sphere/body boundary differs");
            w.policyStage=1;w.stageTick=now;policyEvent(w,g,"actual_MC_collider_sphere_boundary");
            if(w.scenario.equals("occluded")){
                int x=net.minecraft.util.Mth.floor(here.x+1),z=net.minecraft.util.Mth.floor(here.z),y=net.minecraft.util.Mth.floor(here.y);
                for(int by=y-2;by<=y+4;by++)for(int bz=z-1;bz<=z+1;bz++){var at=new BlockPos(x,by,bz);w.queryWall.add(at);p.serverLevel().setBlock(at,Blocks.STONE.defaultBlockState(),2);}
            }
        }
        if(w.policyStage==1){
            place(w.first,here.add(2.2,0,0));place(w.second,here.add(-2.8,0,0));
            int expected=w.scenario.equals("occluded")?w.second.getId():w.first.getId();
            if(w.scenario.equals("occluded")&&(MeleeCombat.visible(p,here,NativeSwarmMcTargets.sample(w.first))||!MeleeCombat.visible(p,here,NativeSwarmMcTargets.sample(w.second))))throw new IllegalStateException("Controlled actual world occlusion did not match fixture geometry");
            if(g.swarmTargetId()==expected){w.policyStage=2;w.stageTick=now;policyEvent(w,g,"actual_initial_selection");for(var at:w.queryWall)p.serverLevel().setBlock(at,Blocks.AIR.defaultBlockState(),2);w.queryWall.clear();}
        }
        if(w.policyStage==2){
            boolean occluded=w.scenario.equals("occluded");
            place(w.first,here.add(occluded?1.7:2.7,0,0));place(w.second,here.add(occluded?-2.8:-1.7,0,0));
            int expected=occluded?w.first.getId():w.second.getId();
            if(g.swarmTargetId()==expected){policyEvent(w,g,"actual_periodic_replacement");w.stageTick=now;
                if(occluded){w.policyDone=true;policyEvent(w,g,"actual_source_policy_sequence_PASS");return;}
                w.policyStage=3;w.queryMark=g.swarmQueryCount();place(w.first,here.add(30,0,0));place(w.second,here.add(-30,0,0));
            }
        }
        if(w.policyStage==3&&g.swarmQueryCount()>w.queryMark){
            if(g.swarmTargetId()!=w.second.getId()||!g.swarmTargetDecision().equals("retained_after_empty"))throw new IllegalStateException("Actual empty source query did not retain valid old actor");
            policyEvent(w,g,"actual_empty_query_retained_actor");w.second.setHealth(0);w.policyStage=4;w.stageTick=now;
        }else if(w.policyStage==4){
            if(g.swarmTargetId()!=-1)throw new IllegalStateException("Actual dead actor retained by source selector");
            policyEvent(w,g,"actual_target_death_cleared");place(w.first,here.add(1.7,0,0));w.policyStage=5;w.stageTick=now;
        }else if(w.policyStage==5){
            place(w.first,here.add(1.7,0,0));
            if(g.swarmTargetId()==w.first.getId()){w.policyDone=true;policyEvent(w,g,"actual_source_policy_sequence_PASS");}
        }
    }
    private static void policyEvent(Watch w,GuardianSkillProjectileEntity g,String event){Destiny2Mod.LOGGER.info("[SwarmSourcePolicyDiagnostic] case={} cast={} event={} tick={} observer={} target={} queries={} decision={} activeSeconds={} position={}",w.scenario,w.cast,event,g.level().getGameTime(),g.getId(),g.swarmTargetId(),g.swarmQueryCount(),g.swarmTargetDecision(),g.swarmActiveSeconds(),g.position());}
    private SwarmGrenadeFullFixture(){}
}
