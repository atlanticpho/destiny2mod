package com.atlanticpho.destiny2mod.gametest;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.atlanticpho.destiny2mod.ability.*;
import com.atlanticpho.destiny2mod.armor.GuardianClass;
import com.atlanticpho.destiny2mod.entity.GuardianSkillProjectileEntity;
import com.atlanticpho.destiny2mod.light.ModAttachmentTypes;
import com.atlanticpho.destiny2mod.registry.ModRegistry;
import com.mojang.brigadier.arguments.LongArgumentType;
import java.util.*;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.*;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/** Isolated fixture only; every skill starts through normal paid AbilityRequestPacket. */
@EventBusSubscriber(modid="destiny2mod")
public final class TripmineGrenadeFullFixture {
    private static final long HASH=2946990961L;
    private static final AABB ARENA=new AABB(-20,79,-20,25,100,40);
    private static final Set<String> DIAGNOSTIC_TAGS=NativeSolarDiagnosticFixtureCleanup.TAGS;
    private static AABB arena(String scenario){return scenario.equals("worldspace")?ARENA.move(224,0,-160):ARENA;}
    private static final class Watch {
        final String scenario;long cast=-1;boolean paid,moved,deployedRest,gateReleased,tailObserved,fieldDiagnosed;
        final Set<Integer> targetIds=new LinkedHashSet<>();
        ServerPlayer guardian;double guardianMaxBase;float guardianHealth,guardianShield;
        BarricadeEntity barrier;float barrierInitialHealth,barrierLastHealth;int barrierHealthChanges;
        Watch(String s){scenario=s;}
    }
    private static final Map<UUID,Watch> WATCHES=new HashMap<>();
    private static boolean enabled(){return Boolean.getBoolean("destiny2mod.tripmineGrenadeFullHarness");}
    @SubscribeEvent public static void commands(RegisterCommandsEvent e){if(!enabled())return;
        var root=Commands.literal("d2tripminefull");
        for(String s:List.of("ground","wall","overview","walloverview","barrier","worldspace","timeout","cancel","death","expiry","early","edge","cover","ally","guardian"))root.then(Commands.literal(s).executes(c->{prepare(c.getSource().getPlayerOrException(),s);return 1;}));
        root.then(Commands.literal("view").executes(c->{var p=c.getSource().getPlayerOrException();p.teleportTo(p.serverLevel(),.5,80,.5,0,35);p.sendSystemMessage(Component.literal("[TripmineFixture] VIEW_READY"));return 1;}));
        root.then(Commands.literal("kill").executes(c->{var p=c.getSource().getPlayerOrException();p.setInvulnerable(false);p.hurt(p.damageSources().genericKill(),Float.MAX_VALUE);if(p.isAlive())throw new IllegalStateException("Actual caster survived");return 1;}));
        root.then(Commands.literal("check").then(Commands.argument("cast",LongArgumentType.longArg(1)).executes(c->{check(c.getSource().getPlayerOrException(),LongArgumentType.getLong(c,"cast"));return 1;})));
        root.then(Commands.literal("observer").executes(c->{var p=c.getSource().getPlayerOrException();
            if(!p.getGameProfile().getName().equals("SolarObserver"))throw new IllegalStateException("Unexpected development observer");
            p.setGameMode(GameType.SURVIVAL);p.setInvulnerable(true);p.setNoGravity(true);p.setData(ModAttachmentTypes.CLASS_CHOSEN.get(),true);p.setData(ModAttachmentTypes.GUARDIAN_CLASS.get(),GuardianClass.TITAN);
            p.teleportTo(p.serverLevel(),-5.5,82,2.5,-67.38f,17.32f);p.setDeltaMovement(Vec3.ZERO);GuardianAbilities.sync(p);
            for(var viewer:p.server.getPlayerList().getPlayers())viewer.sendSystemMessage(Component.literal("[TripmineFixture] OBSERVER_READY"));return 1;}));
        root.then(Commands.literal("observer_done").executes(c->{if(!c.getSource().getPlayerOrException().getGameProfile().getName().equals("SolarObserver"))throw new IllegalStateException("Unexpected development observer");
            for(var viewer:c.getSource().getServer().getPlayerList().getPlayers())viewer.sendSystemMessage(Component.literal("[TripmineFixture] OBSERVER_DONE"));return 1;}));
        e.getDispatcher().register(root);
    }
    private static void prepare(ServerPlayer p,String name){var l=p.serverLevel();GuardianAbilities.cancel(p);NativeGrenadeGameplay.clear(p);
        NativeTripminePolicyProbe.verify();
        var previousWatch=WATCHES.get(p.getUUID());if(previousWatch!=null)for(int id:previousWatch.targetIds){
            var target=l.getEntity(id);if(target!=null&&target.getTags().contains("tripmine_fixture")){if(target instanceof ServerPlayer){target.removeTag("tripmine_fixture");for(int i=0;i<3;i++)target.removeTag("tripmine_target"+i);}else target.discard();}
        }
        var board=l.getScoreboard();var previous=board.getPlayerTeam("tripmine_fixture_allies");if(previous!=null)board.removePlayerTeam(previous);
        p.setGameMode(GameType.SURVIVAL);p.setInvulnerable(true);p.setNoGravity(name.equals("expiry"));p.getAbilities().flying=false;p.onUpdateAbilities();
        p.setData(ModAttachmentTypes.GUARDIAN_CLASS.get(),GuardianClass.TITAN);p.setData(ModAttachmentTypes.CLASS_CHOSEN.get(),true);
        p.setData(ModAttachmentTypes.GUARDIAN_LOADOUT.get(),GuardianLoadout.empty(GuardianClass.TITAN,GuardianElement.SOLAR));
        p.setData(ModAttachmentTypes.GRENADE_COOLDOWN.get(),0);p.setData(ModAttachmentTypes.ARC_BUSY.get(),0);p.setData(ModAttachmentTypes.ABILITY_CAST.get(),0);p.setData(ModAttachmentTypes.SUPER_ACTIVE.get(),0);
        var options=NativeGrenadeAnimations.options(GuardianClass.TITAN,GuardianElement.SOLAR);int selected=-1;for(int i=0;i<options.size();i++)if(options.get(i).inventoryHash()==HASH)selected=i;
        if(selected<0)throw new IllegalStateException("Basic Tripmine selection absent");NativeGrenadeAnimations.select(p,selected);
        l.setDayTime(6000);l.setWeatherParameters(6000,0,false,false);l.getGameRules().getRule(GameRules.RULE_DOMOBSPAWNING).set(false,p.server);
        int ox=name.equals("worldspace")?224:0,oz=name.equals("worldspace")?-160:0;
        for(int x=-20;x<=24;x++)for(int z=-20;z<=40;z++){l.setBlock(new BlockPos(x+ox,79,z+oz),Blocks.SMOOTH_STONE.defaultBlockState(),2);for(int y=80;y<=88;y++)l.setBlock(new BlockPos(x+ox,y,z+oz),Blocks.AIR.defaultBlockState(),2);}
        for(var entity:l.getEntities((net.minecraft.world.entity.Entity)null,arena(name),v->!(v instanceof net.minecraft.world.entity.player.Player)
                &&(v.getTags().stream().anyMatch(DIAGNOSTIC_TAGS::contains)||v.getTags().contains("hammer_of_sol_fixture")))){
            Destiny2Mod.LOGGER.info("[TripmineFixtureCleanup] scenario={} id={} type={} tags={} position={}",name,entity.getId(),net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType()),entity.getTags(),entity.position());
            entity.discard();
        }
        if(Set.of("wall","walloverview","worldspace","edge","cover","ally","guardian").contains(name))for(int x=-2;x<=2;x++)for(int y=80;y<=84;y++)l.setBlock(new BlockPos(x+ox,y,5+oz),Blocks.STONE.defaultBlockState(),2);
        var watch=new Watch(name);
        for(int i=0;i<3;i++){
            if(i==0&&name.equals("guardian")){
                var target=p.server.getPlayerList().getPlayerByName("SolarObserver");if(target==null||target==p||target.serverLevel()!=l||target instanceof net.neoforged.neoforge.common.util.FakePlayer)throw new IllegalStateException("Real online SolarObserver Guardian recipient is required");
                watch.guardian=target;watch.guardianMaxBase=target.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH).getBaseValue();watch.guardianHealth=target.getHealth();watch.guardianShield=target.getData(ModAttachmentTypes.PLAYER_SHIELD.get());
                target.setGameMode(GameType.SURVIVAL);target.setInvulnerable(false);target.setNoGravity(true);target.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH).setBaseValue(100);target.setHealth(100);target.setData(ModAttachmentTypes.CLASS_CHOSEN.get(),true);target.setData(ModAttachmentTypes.GUARDIAN_CLASS.get(),GuardianClass.TITAN);
                target.setData(ModAttachmentTypes.PLAYER_SHIELD.get(),com.atlanticpho.destiny2mod.armor.GuardianMovementEvents.MAX_SHIELD);target.addTag("tripmine_fixture");target.addTag("tripmine_target0");target.teleportTo(l,7+ox,80,5+oz,180,0);target.setDeltaMovement(Vec3.ZERO);GuardianAbilities.sync(target);watch.targetIds.add(target.getId());continue;
            }
            var target=EntityType.HUSK.create(l);if(target==null)throw new IllegalStateException("Target absent");target.addTag("tripmine_fixture");target.addTag("tripmine_target"+i);target.setNoAi(true);target.setNoGravity(true);target.setPersistenceRequired();target.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH).setBaseValue(100);target.setHealth(100);target.moveTo(7+i*2+ox,80,5+oz,180,0);l.addFreshEntity(target);watch.targetIds.add(target.getId());}
        p.removeAllEffects();p.teleportTo(l,.5+ox,name.equals("expiry")?160:80,.5+oz,0,Set.of("wall","walloverview","barrier","worldspace","expiry","edge","cover","ally","guardian").contains(name)?0:35);p.setDeltaMovement(Vec3.ZERO);p.setHealth(20);p.getFoodData().setFoodLevel(20);
        if(name.equals("barrier")){
            var wall=new BarricadeEntity(ModRegistry.BARRICADE.get(),l);wall.owner=p.getUUID();wall.addTag("tripmine_construct_fixture");
            wall.setYRot(0);wall.setPos(.5,80,2.5);wall.refreshBox();l.addFreshEntity(wall);
            watch.barrier=wall;watch.barrierInitialHealth=watch.barrierLastHealth=wall.health();
        }
        GuardianAbilities.sync(p);WATCHES.put(p.getUUID(),watch);p.sendSystemMessage(Component.literal("[TripmineFixture] READY "+name+" "+l.getGameTime()));
    }
    @SubscribeEvent(priority=net.neoforged.bus.api.EventPriority.LOWEST) public static void tick(ServerTickEvent.Post e){if(!enabled())return;for(var p:e.getServer().getPlayerList().getPlayers()){
        var w=WATCHES.get(p.getUUID());if(w==null)continue;var action=GuardianActionAuthority.tracking(p,GuardianActionAuthority.Channel.HUNTER_THROW);
        if(action!=null&&w.cast<0){w.cast=action.instance();w.paid=p.getData(ModAttachmentTypes.GRENADE_COOLDOWN.get())>0;}
        var field=NativeTripmineGrenadeEvents.diagnosticPacket(w.cast,2);
        if(field!=null&&!w.fieldDiagnosed){
            w.fieldDiagnosed=true;var query=new NativeTripmineMcTrigger(field.position(),field.normal());var chosen=query.firstEligible(p,field.normal());
            Destiny2Mod.LOGGER.info("[TripmineFixtureFirstField] cast={} tick={} fieldTick={} position={} normal={} selectedMCRecipient={} triggerAlreadyReceived={}",w.cast,p.level().getGameTime(),field.serverTick(),field.position(),field.normal(),chosen==null?-1:chosen.getId(),NativeTripmineGrenadeEvents.diagnosticPacket(w.cast,6)!=null);
            for(var target:p.serverLevel().getEntitiesOfClass(net.minecraft.world.entity.LivingEntity.class,query.bounds()))
                Destiny2Mod.LOGGER.info("[TripmineFixtureFieldCandidate] cast={} id={} type={} tags={} position={} bounds={} intersects={} health={}",w.cast,target.getId(),net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getKey(target.getType()),target.getTags(),target.position(),target.getBoundingBox(),query.intersects(target.getBoundingBox()),target.getHealth());
            for(var wall:p.serverLevel().getEntitiesOfClass(BarricadeEntity.class,arena(w.scenario)))
                Destiny2Mod.LOGGER.info("[TripmineFixtureFieldBarrier] cast={} id={} tags={} position={} bounds={} removed={} health={} sourceStableGeometry={}",w.cast,wall.getId(),wall.getTags(),wall.position(),wall.getBoundingBox(),wall.isRemoved(),wall.health(),wall.nativeStableGeometryEnabled());
        }
        if(w.barrier!=null){
            float health=w.barrier.health();var damage=NativeTripmineGrenadeEvents.diagnosticPacket(w.cast,8);
            if(health!=w.barrierLastHealth){
                w.barrierHealthChanges++;w.barrierLastHealth=health;
                if(damage==null||damage.serverTick()!=p.level().getGameTime())throw new IllegalStateException("Tripmine barrier lost health at physical contact or outside its independent event tick");
            }
            if(damage==null&&health!=w.barrierInitialHealth)throw new IllegalStateException("Tripmine parent/trigger cue still uses generic barrier damage");
        }
        if(field!=null&&!w.deployedRest){var entity=p.serverLevel().getEntity(field.projectileId());
            if(entity instanceof GuardianSkillProjectileEntity g&&g.isResting()&&g.castIdentity()==w.cast&&g.position().distanceToSqr(field.position())<.001)w.deployedRest=true;}
        long fieldAge=field==null?-1:p.level().getGameTime()-field.serverTick();
        if(field!=null&&!w.moved&&fieldAge>=(w.scenario.equals("early")?0:80)&&!Set.of("timeout","cancel","death").contains(w.scenario)){
            w.moved=true;var q=field.position();var n=field.normal();
            for(int targetId:w.targetIds){var entity=p.serverLevel().getEntity(targetId);if(!(entity instanceof net.minecraft.world.entity.LivingEntity target)||!target.getTags().contains("tripmine_fixture"))throw new IllegalStateException("Exact Tripmine target missing before placement");
                int index=target.getTags().contains("tripmine_target0")?0:target.getTags().contains("tripmine_target1")?1:2;
                // Preserve the original fixture's physical source samples.
                // Its previous 2/3/4.35/8-block points used the retired U=2
                // adapter; time, target dimensions and MC block cover stay MC.
                double sourceDistance=index==0?(w.scenario.equals("edge")?8.7:w.scenario.equals("cover")?6:4):index==1?16:-4;
                var point=q.add(n.scale(NativeSkillMetric.blocks(sourceDistance)));
                if(target instanceof ServerPlayer actual)actual.teleportTo(p.serverLevel(),point.x,point.y-target.getBbHeight()/2,point.z,180,0);else target.moveTo(point.x,point.y-target.getBbHeight()/2,point.z,180,0);
                Destiny2Mod.LOGGER.info("[TripmineFixtureSourceSample] cast={} target={} index={} distanceSource={} field={} normal={} center={} metric={}",
                        w.cast,target.getId(),index,sourceDistance,q,n,point,NativeSkillMetric.SOURCE_UNITS_PER_BLOCK);
                if(index==0&&w.scenario.equals("ally")){var team=p.serverLevel().getScoreboard().addPlayerTeam("tripmine_fixture_allies");team.setAllowFriendlyFire(false);p.serverLevel().getScoreboard().addPlayerToTeam(p.getScoreboardName(),team);p.serverLevel().getScoreboard().addPlayerToTeam(target.getScoreboardName(),team);}
            }
            if(w.scenario.equals("cover"))cover(p,q,n,true);
        }
        if(field!=null&&Set.of("cover","ally").contains(w.scenario)&&fieldAge>=85&&fieldAge<120&&NativeTripmineGrenadeEvents.diagnosticPacket(w.cast,6)!=null)throw new IllegalStateException("Tripmine ignored real cover/team gate");
        if(field!=null&&Set.of("cover","ally").contains(w.scenario)&&fieldAge>=120&&!w.gateReleased){
            w.gateReleased=true;
            if(w.scenario.equals("cover"))cover(p,field.position(),field.normal(),false);
            else {var team=p.serverLevel().getScoreboard().getPlayerTeam("tripmine_fixture_allies");if(team!=null)p.serverLevel().getScoreboard().removePlayerTeam(team);}
        }
        var burst=NativeTripmineGrenadeEvents.diagnosticPacket(w.cast,6);
        if(burst!=null){long elapsed=p.level().getGameTime()-burst.serverTick();if(elapsed>0&&elapsed<14){
            if(field==null||p.serverLevel().getEntity(field.projectileId())==null||NativeTripmineGrenadeEvents.diagnosticPacket(w.cast,5)!=null)throw new IllegalStateException("Tripmine parent retired before source post-burst clock");w.tailObserved=true;
            if(NativeTripmineGrenadeEvents.diagnosticPacket(w.cast,8)!=null||!SolarGrenadeDamageEventDiagnostic.events(w.cast).isEmpty())throw new IllegalStateException("Tripmine dealt damage during its trigger cue");
        }
        }
    }}
    private static void check(ServerPlayer p,long cast){var w=WATCHES.get(p.getUUID());if(w==null||w.cast!=cast||!w.paid)throw new IllegalStateException("Tripmine check is not a paid cast");
        var field=NativeTripmineGrenadeEvents.diagnosticPacket(cast,2);
        if(w.scenario.equals("expiry")){
            var release=NativeTripmineGrenadeEvents.diagnosticPacket(cast,1);
            if(field!=null||release==null||NativeTripmineGrenadeEvents.diagnosticPacket(cast,7)!=null||NativeTripmineGrenadeEvents.diagnosticPacket(cast,6)!=null||NativeTripmineGrenadeEvents.diagnosticPacket(cast,4)==null||p.serverLevel().getEntity(release.projectileId())!=null)throw new IllegalStateException("Tripmine in-flight expiry created a field or retained an entity");
            p.setNoGravity(false);p.teleportTo(p.serverLevel(),.5,80,.5,0,35);p.setDeltaMovement(Vec3.ZERO);p.sendSystemMessage(Component.literal("[TripmineFixture] CHECK "+cast+" PASS"));return;
        }
        if(field==null)throw new IllegalStateException("Tripmine never contacted");int count=0;
        if(!w.deployedRest||NativeTripmineGrenadeEvents.diagnosticPacket(cast,7)==null)throw new IllegalStateException("Tripmine actual deployed entity or arming callback absent");
        if(NativeTripmineGrenadeEvents.diagnosticPacket(cast,7).serverTick()!=field.serverTick()||field.armingTicks()!=0)throw new IllegalStateException("Tripmine retained old12tick arming delay");
        boolean triggered=!Set.of("timeout","cancel","death").contains(w.scenario);
        var burst=NativeTripmineGrenadeEvents.diagnosticPacket(cast,6);
        if((burst!=null)!=triggered)throw new IllegalStateException("Tripmine detonation boundary differs");
        if(triggered){var stop=NativeTripmineGrenadeEvents.diagnosticPacket(cast,5);
            if(!w.tailObserved||stop==null||stop.serverTick()-burst.serverTick()!=14)throw new IllegalStateException("Tripmine source parent tail differs");
            var damage=NativeTripmineGrenadeEvents.diagnosticPacket(cast,8);
            if(damage==null||damage.serverTick()-burst.serverTick()!=14||damage.serverTick()!=stop.serverTick())throw new IllegalStateException("Tripmine own delayed damage event absent");
            var ownEvents=SolarGrenadeDamageEventDiagnostic.events(cast);
            // This observer records one NeoForge Post damage event per actual
            // recipient, not one controller invocation. Preserve and audit all
            // recipients while requiring the exact three fixture samples.
            var fixtureEvents=ownEvents.stream().filter(event->w.targetIds.contains(event.target())).toList();
            var perTarget=new HashSet<Integer>();boolean duplicate=false;
            for(var event:ownEvents)if(event.tick()!=damage.serverTick()||!perTarget.add(event.target()))duplicate=true;
            int expectedTarget=w.targetIds.iterator().next();
            Destiny2Mod.LOGGER.info("[TripmineFixtureActualDamageTargets] cast={} expectedTick={} exactFixtureIds={} allActualRecipientEvents={} exactFixtureRecipientEvents={}",
                cast,damage.serverTick(),w.targetIds,ownEvents,fixtureEvents);
            if(duplicate||fixtureEvents.size()!=1||fixtureEvents.getFirst().target()!=expectedTarget)
                throw new IllegalStateException("Tripmine duplicate, early or missing exact fixture damage event: scenario="+w.scenario+" expectedTick="+damage.serverTick()+" allActual="+ownEvents+" fixtureActual="+fixtureEvents+" field="+field.position()+" normal="+field.normal()+" metric="+NativeSkillMetric.SOURCE_UNITS_PER_BLOCK);
            if(w.scenario.equals("early")&&burst.serverTick()-field.serverTick()>=12)throw new IllegalStateException("Tripmine source query still gated by old arming timer");
            if(Set.of("cover","ally").contains(w.scenario)&&burst.serverTick()-field.serverTick()<120)throw new IllegalStateException("Tripmine triggered before actual gate release");
        }
        // The source back-face sample can be below ARENA.minY after being
        // placed at -4 source units from a ground support. Audit the exact
        // three entities created for this case, not a spatial query that drops
        // that required negative sample or admits another case's tagged mob.
        for(int targetId:w.targetIds){var entity=p.serverLevel().getEntity(targetId);
            if(!(entity instanceof net.minecraft.world.entity.LivingEntity target)||!target.getTags().contains("tripmine_fixture"))
                throw new IllegalStateException("Tripmine exact fixture target missing: "+targetId);
            for(int role=0;role<3;role++)if(target.getTags().contains("tripmine_target"+role)!=(role==count))
                throw new IllegalStateException("Tripmine exact target role differs: "+targetId+" expected="+count);
            count++;
            // Fixture samples: target0 admitted ahead, target1 beyond the
            // source damage cap, target2 behind the support. The edge case's
            // target0 retains source distance8.7, beyond the retired adapter's
            // sphere but inside this actual independent source damage event.
            boolean expected=triggered&&target.getTags().contains("tripmine_target0");
            Destiny2Mod.LOGGER.info("[TripmineBoundaryDiagnostic] cast={} tags={} expectedHit={} position={} health={}",cast,target.getTags(),expected,target.position(),target.getHealth());
            if(w.scenario.equals("guardian")&&target==w.guardian){
                var actual=NativeTripmineRecipientEvents.diagnosticPackets(cast).stream().filter(x->x.targetId()==targetId&&x.targetUuid().equals(target.getUUID())).toList();
                if(actual.size()!=1||actual.getFirst().serverTick()!=NativeTripmineGrenadeEvents.diagnosticPacket(cast,8).serverTick()
                    ||!(actual.getFirst().shieldBefore()>actual.getFirst().shieldAfter()||actual.getFirst().overshieldBefore()>actual.getFirst().overshieldAfter())
                    ||actual.getFirst().healthBefore()!=actual.getFirst().healthAfter()||target.getHealth()!=100)
                    throw new IllegalStateException("Real Guardian shield-absorbed own C2E137 recipient not proved: "+actual);
            }else if((target.getHealth()<100)!=expected)throw new IllegalStateException("Tripmine damage boundary differs: target="+target.getId()+" tags="+target.getTags()+" expectedHit="+expected+" position="+target.position()+" health="+target.getHealth()+" field="+field.position()+" normal="+field.normal());
        }
        if(count!=3)throw new IllegalStateException("Tripmine fixture target membership differs");
        if(w.barrier!=null){
            var damage=NativeTripmineGrenadeEvents.diagnosticPacket(cast,8);var events=NativeSolarGrenadeConstructDamage.diagnosticEvents(cast);
            if(!p.getUUID().equals(w.barrier.owner)||NativeSolarGrenadeConstructDamage.closestPoint(w.barrier,field.position()).distanceTo(field.position())>.1)
                throw new IllegalStateException("Paid Tripmine did not actually contact its owner barrier");
            if(Math.abs(field.normal().y)>1e-6||Math.abs(field.normal().z)<.999)
                throw new IllegalStateException("Tripmine did not inherit the actual pane surface normal");
            if(w.barrierHealthChanges!=1||w.barrier.health()>=w.barrierInitialHealth||events.size()!=1)
                throw new IllegalStateException("Tripmine barrier own event missing or duplicated");
            var event=events.getFirst();
            if(event.target()!=w.barrier.getId()||event.event().kind()!=NativeSolarGrenadeDamage.Kind.TRIPMINE||event.event().tick()!=damage.serverTick()||!event.accepted())
                throw new IllegalStateException("Tripmine barrier received another skill event or wrong source tick");
            // This fixture deliberately retains the legacy MC pane receiver.
            // It checks the paid Tripmine's independent damage timing; actual
            // source-stable curved surfaces have their own barricade fixture.
            Destiny2Mod.LOGGER.info("[TripmineConstructDiagnostic] cast={} barrier={} owner={} physicalContactTick={} triggerTick={} ownEventTick={} healthChanges={} before={} after={} weight={} sourceStableGeometry={}",cast,w.barrier.getId(),w.barrier.owner,field.serverTick(),burst.serverTick(),event.event().tick(),w.barrierHealthChanges,event.before(),event.after(),event.weight(),w.barrier.nativeStableGeometryEnabled());
        }
        boolean interrupt=w.scenario.equals("cancel")||w.scenario.equals("death");if(NativeTripmineGrenadeEvents.diagnosticPacket(cast,interrupt?4:5)==null)throw new IllegalStateException("Tripmine terminal callback absent");
        if(p.serverLevel().getEntitiesOfClass(GuardianSkillProjectileEntity.class,arena(w.scenario),g->g.getOwner()==p&&g.inventoryHash()==HASH&&g.castIdentity()==cast).size()!=0)throw new IllegalStateException("Tripmine actual entity remained");
        if(w.guardian!=null){var target=w.guardian;target.removeTag("tripmine_fixture");target.removeTag("tripmine_target0");target.setInvulnerable(true);target.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH).setBaseValue(w.guardianMaxBase);target.setHealth(Math.min(w.guardianHealth,target.getMaxHealth()));target.setData(ModAttachmentTypes.PLAYER_SHIELD.get(),w.guardianShield);GuardianAbilities.sync(target);}
        p.sendSystemMessage(Component.literal("[TripmineFixture] CHECK "+cast+" PASS"));
    }
    private static void cover(ServerPlayer p,Vec3 point,Vec3 normal,boolean present){
        var block=BlockPos.containing(point.add(normal));
        for(int a=-1;a<=1;a++)for(int b=-1;b<=1;b++){
            var pos=Math.abs(normal.y)>.9?block.offset(a,0,b):Math.abs(normal.x)>.9?block.offset(0,a,b):block.offset(a,b,0);
            p.serverLevel().setBlock(pos,(present?Blocks.STONE:Blocks.AIR).defaultBlockState(),2);
        }
    }
    private TripmineGrenadeFullFixture(){}
}
