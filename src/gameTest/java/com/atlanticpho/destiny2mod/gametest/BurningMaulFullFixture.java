package com.atlanticpho.destiny2mod.gametest;

import com.atlanticpho.destiny2mod.ability.*;
import com.atlanticpho.destiny2mod.armor.GuardianClass;
import com.atlanticpho.destiny2mod.light.ModAttachmentTypes;
import com.atlanticpho.destiny2mod.network.BurningMaulLifecyclePacket;
import java.util.*;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.*;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;

/** Real normal-kernel paid development fixture. Assertions cover lifecycle
 * transport and the implemented cast/held subset, never native attack closure. */
@EventBusSubscriber(modid="destiny2mod")
public final class BurningMaulFullFixture {
    private static final long HASH=2747500760L;
    private static final class Watch {final long prepared;long cast=-1;boolean paid,held,checked;final Map<String,UUID> sentinelIds=new HashMap<>();Watch(long at){prepared=at;}}
    private static final Map<UUID,Watch> WATCHES=new HashMap<>();
    private static final Map<Long,List<NativeBurningMaulHitActions.Event>> ACTUAL_DAMAGE_SOURCES=new HashMap<>();
    private static boolean enabled(){return Boolean.getBoolean("destiny2mod.burningMaulFullHarness");}
    private static void say(ServerPlayer p,String text){p.sendSystemMessage(Component.literal("[BurningMaulFixture] "+text));}
    @SubscribeEvent public static void actualDamage(net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent event){
        if(!enabled()||!(event.getSource()instanceof com.atlanticpho.destiny2mod.armor.ArmorEffects.AbilityDamageSource source)
            ||source.burningMaulEvent==null)return;
        if(source.stat!=com.atlanticpho.destiny2mod.armor.ArmorStat.SUPER||source.grenadeEvent!=null||source.hammerEvent!=null
            ||source.hammerStrikeEvent!=null||source.proximityKnifeEvent!=null||source.hunterSolarKnifeEvent!=null||source.hammerOfSolEvent!=null)
            throw new IllegalStateException("Maul reused another ability damage-event channel");
        ACTUAL_DAMAGE_SOURCES.computeIfAbsent(source.burningMaulEvent.cast(),k->new ArrayList<>()).add(source.burningMaulEvent);
    }
    @SubscribeEvent public static void commands(net.neoforged.neoforge.event.RegisterCommandsEvent event){if(!enabled())return;
        event.getDispatcher().register(Commands.literal("d2maulfull").then(Commands.literal("prepare").executes(c->{prepare(c.getSource().getPlayerOrException());return 1;}))
            .then(Commands.literal("check").executes(c->{check(c.getSource().getPlayerOrException());return 1;})));
    }
    private static void prepare(ServerPlayer p){
        GuardianAbilities.cancel(p);NativeSkillMetricChecks.check(p);var level=p.serverLevel();
        p.setGameMode(GameType.SURVIVAL);p.setInvulnerable(true);p.getAbilities().flying=false;p.onUpdateAbilities();
        p.setData(ModAttachmentTypes.CLASS_CHOSEN.get(),true);p.setData(ModAttachmentTypes.GUARDIAN_CLASS.get(),GuardianClass.TITAN);
        p.setData(ModAttachmentTypes.GUARDIAN_LOADOUT.get(),GuardianLoadout.empty(GuardianClass.TITAN,GuardianElement.SOLAR));
        p.setData(ModAttachmentTypes.MELEE_COOLDOWN.get(),0);p.setData(ModAttachmentTypes.ARC_BUSY.get(),0);p.setData(ModAttachmentTypes.ABILITY_CAST.get(),0);
        p.setData(ModAttachmentTypes.SUPER_ACTIVE.get(),0);p.setData(ModAttachmentTypes.SUPER_CHARGE.get(),FistsRules.CHARGE);
        var options=NativeSuperAnimations.options(GuardianClass.TITAN,GuardianElement.SOLAR);int choice=-1;
        for(int i=0;i<options.size();i++)if(options.get(i).inventoryHash()==HASH)choice=i;
        if(choice<0||FistsRules.CHARGE!=7200)throw new IllegalStateException("Own Maul/paid charge unavailable");
        NativeSuperAnimations.select(p,choice+NativeSuperAnimations.offset(GuardianClass.TITAN,GuardianElement.SOLAR));
        level.setDayTime(6000);level.setWeatherParameters(6000,0,false,false);level.getGameRules().getRule(GameRules.RULE_DOMOBSPAWNING).set(false,p.server);
        for(int x=-12;x<=12;x++)for(int z=-8;z<=32;z++){
            level.setBlock(new BlockPos(x,79,z),Blocks.SMOOTH_STONE.defaultBlockState(),2);
            for(int y=80;y<=90;y++)level.setBlock(new BlockPos(x,y,z),Blocks.AIR.defaultBlockState(),2);
        }
        NativeSolarDiagnosticFixtureCleanup.clear(level,new AABB(-16,76,-12,16,96,40));
        for(Vec3 at:List.of(new Vec3(-3.5,80,3),new Vec3(1,80,2.8),new Vec3(7,80,8))){
            var mob=Objects.requireNonNull(EntityType.HUSK.create(level));mob.addTag("burning_maul_fixture");mob.setNoAi(true);mob.setPersistenceRequired();
            mob.getAttribute(Attributes.MAX_HEALTH).setBaseValue(1000);mob.setHealth(1000);mob.moveTo(at.x,at.y,at.z,180,0);level.addFreshEntity(mob);
        }
        // One real loaded enemy spans both the grounded and jumped MC query
        // heights. Its fixed fixture position does not modify the source rays.
        var contactTarget=Objects.requireNonNull(EntityType.HUSK.create(level));
        contactTarget.addTag("burning_maul_fixture");contactTarget.setNoAi(true);contactTarget.setNoGravity(true);contactTarget.setPersistenceRequired();
        contactTarget.getAttribute(Attributes.MAX_HEALTH).setBaseValue(1000);contactTarget.setHealth(1000);
        contactTarget.moveTo(.5,81,2.5,180,0);level.addFreshEntity(contactTarget);
        for(var row:List.of(Map.entry("maul_region_inside",new Vec3(2.2,80,.5)),Map.entry("maul_region_outside",new Vec3(.5+NativeSkillMetric.blocks(3)+.32,80,.5)),Map.entry("maul_region_occluded",new Vec3(-1.7,80,.5)))){
            var target=Objects.requireNonNull(EntityType.HUSK.create(level));target.addTag("burning_maul_fixture");target.addTag(row.getKey());target.setNoAi(true);target.setPersistenceRequired();target.getAttribute(Attributes.MAX_HEALTH).setBaseValue(1000);target.setHealth(1000);target.moveTo(row.getValue().x,row.getValue().y,row.getValue().z,180,0);level.addFreshEntity(target);
        }
        level.setBlock(new BlockPos(-1,80,0),Blocks.STONE.defaultBlockState(),2);level.setBlock(new BlockPos(-1,81,0),Blocks.STONE.defaultBlockState(),2);
        level.setBlock(new BlockPos(-2,80,4),Blocks.STONE.defaultBlockState(),2);
        p.teleportTo(level,.5,80,.5,0,0);p.setDeltaMovement(Vec3.ZERO);p.setHealth(p.getMaxHealth());p.getFoodData().setFoodLevel(20);
        var watch=new Watch(level.getGameTime());for(var target:level.getEntitiesOfClass(net.minecraft.world.entity.monster.Husk.class,new AABB(-12,79,-8,12,90,32)))for(String tag:List.of("maul_region_inside","maul_region_outside","maul_region_occluded"))if(target.getTags().contains(tag))watch.sentinelIds.put(tag,target.getUUID());
        WATCHES.put(p.getUUID(),watch);GuardianAbilities.sync(p);say(p,"READY");
    }
    @SubscribeEvent public static void tick(net.neoforged.neoforge.event.tick.ServerTickEvent.Post event){if(!enabled())return;
        for(var p:event.getServer().getPlayerList().getPlayers()){
            var w=WATCHES.get(p.getUUID());if(w==null||w.checked)continue;
            if(w.cast<0){var action=GuardianActionAuthority.tracking(p,GuardianActionAuthority.Channel.HUNTER_THROW);
                if(action==null||action.action()!=119||action.start()<w.prepared)continue;
                var actual=NativeBurningMaulEvents.diagnosticPackets(action.instance()).stream().filter(e->e.phase()==BurningMaulLifecyclePacket.CAST).findFirst().orElse(null);
                if(actual==null)continue;int charge=p.getData(ModAttachmentTypes.SUPER_CHARGE.get());
                if(charge<0||charge>=8||action.duration()!=26)throw new IllegalStateException("Actual own paid119/26tick contract differs");
                w.cast=action.instance();w.paid=true;say(p,"PAID "+w.cast+" "+action.start()+" "+charge);
            }
            var state=NativeRoamingSupers.trackingState(p);if(state!=null&&state.inventoryHash()==HASH&&state.castIdentity()==w.cast)w.held=true;
        }
    }
    private static void check(ServerPlayer p){var w=Objects.requireNonNull(WATCHES.get(p.getUUID()));
        if(!w.paid||!w.held||w.cast<=0||NativeRoamingSupers.owns(p))throw new IllegalStateException("Paid Maul has not completed");
        var events=NativeBurningMaulEvents.diagnosticPackets(w.cast);
        for(int phase:new int[]{0,1,2,3,4,6})if(events.stream().filter(e->e.phase()==phase&&e.ownerId()==p.getId()).count()!=(phase==2||phase==3?2:1))
            throw new IllegalStateException("Actual own Maul lifecycle phase missing/duplicated "+phase);
        if(events.stream().anyMatch(e->e.phase()==BurningMaulLifecyclePacket.STOP))throw new IllegalStateException("Natural Maul incorrectly stopped");
        var attacks=NativeBurningMaulAttackActions.diagnostic(w.cast);
        if(attacks.size()!=4||attacks.get(0).secondary()||!attacks.get(1).secondary()||attacks.get(2).secondary()||!attacks.get(3).secondary()
            ||!attacks.stream().map(NativeBurningMaulAttackActions.Attack::action).toList().equals(List.of(184,185,182,183))
            ||!attacks.stream().map(NativeBurningMaulAttackActions.Attack::duration).toList().equals(List.of(40,47,16,17))
            ||!attacks.stream().map(NativeBurningMaulAttackActions.Attack::upwardContact).toList().equals(List.of(true,true,false,false))
            ||attacks.stream().anyMatch(a->a.parent()!=w.cast||a.identity()==w.cast)
            ||attacks.stream().map(NativeBurningMaulAttackActions.Attack::identity).distinct().count()!=4)throw new IllegalStateException("Actual Maul attack identities/requests incomplete "+attacks);
        var held=events.stream().filter(e->e.phase()==1).findFirst().orElseThrow();var end=events.stream().filter(e->e.phase()==4).findFirst().orElseThrow();
        var contacts=NativeBurningMaulHitActions.diagnostic(w.cast);
        if(contacts.size()!=4)throw new IllegalStateException("Missing actual one-shot selected source contacts "+contacts);
        for(var a:attacks){
            var selected=NativeBurningMaulHitSource.hit(a.action());
            var row=contacts.stream().filter(h->h.event().attack()==a.identity()).toList();
            int delay=a.action()==183?12:a.action()==185?4:0;
            if(row.size()!=1||row.getFirst().event().tick()-a.start()!=delay
                ||row.getFirst().event().sourceComponent()!=0x80C2F285||row.getFirst().event().cast()!=w.cast
                ||row.getFirst().targetQuery()!=selected.hasTargetQuery()
                ||!selected.hasTargetQuery()&&(row.getFirst().accepted()||row.getFirst().target()!=-1))
                throw new IllegalStateException("Actual source clock/query/sentinel/identity differs "+a+" "+row);
            if(selected.hasTargetQuery()&&!row.getFirst().accepted())throw new IllegalStateException("Real grounded/air collider enemy contact missing "+row);
            if(a.action()==182&&row.getFirst().event().damageOverride()!=0x80C2F283
                ||a.action()==184&&(row.getFirst().event().damageOverride()!=-1||row.getFirst().event().ownerContextOffset()!=-1))
                throw new IllegalStateException("Independent source override/owner context reused "+row);
        }
        var actorPackets=NativeBurningMaulEvents.diagnosticActors(w.cast);
        if(actorPackets.size()!=8||actorPackets.stream().filter(e->e.stage()==2&&e.definition()==0x80D9087A).count()!=4
            ||actorPackets.stream().filter(e->e.stage()==0&&(e.action()==183&&e.definition()==0x80C2F312||e.action()==185&&e.definition()==0x80C2F32B)).count()!=2
            ||actorPackets.stream().filter(e->e.stage()==1&&(e.action()==182&&e.definition()==0x80C2F30B||e.action()==184&&e.definition()==0x80C2F325)).count()!=2
            ||actorPackets.stream().map(e->e.attack()).distinct().count()!=4)throw new IllegalStateException("Actual own event5 feedback missing/duplicated "+actorPackets);
        var actualDamage=ACTUAL_DAMAGE_SOURCES.getOrDefault(w.cast,List.of());
        if(actualDamage.stream().filter(e->e.sourceComponent()==0x80C2F285).count()!=2||actualDamage.stream().anyMatch(e->e.action()!=182&&e.action()!=184&&!(e.action()==185&&e.sourceComponent()==0x80C3B4AC&&e.damageOverride()==0x80C2F314))
            ||actualDamage.stream().noneMatch(e->e.damageOverride()==0x80C2F2FF))
            throw new IllegalStateException("Actual incoming Maul damage sources differ "+actualDamage);
        com.atlanticpho.destiny2mod.Destiny2Mod.LOGGER.info("[BurningMaulFixture] actual_selected_contacts={} actual_damage_events={}",contacts,actualDamage);
        var pulses=NativeBurningMaulRegions.diagnostic(w.cast);var attempts=NativeBurningMaulRegions.diagnosticAttempts(w.cast);
        for(int action:new int[]{182,184})if(pulses.stream().filter(e->e.action()==action).count()<4||attempts.stream().noneMatch(e->e.event().action()==action&&e.accepted()))throw new IllegalStateException("Actual source spin pulses/enemy damage absent "+pulses);
        for(var sentinel:w.sentinelIds.entrySet()){
            var entity=p.serverLevel().getEntity(sentinel.getValue());if(entity==null)throw new IllegalStateException("Missing actual spin sentinel UUID "+sentinel);
            boolean accepted=attempts.stream().anyMatch(a->a.target()==entity.getId()&&a.accepted());
            if(!sentinel.getKey().equals("maul_region_inside")&&accepted)throw new IllegalStateException("Own spin query crossed its cylinder/wall UUID "+sentinel);
            if(sentinel.getKey().equals("maul_region_inside")&&!accepted)throw new IllegalStateException("Own spin did not accept actual flank UUID "+sentinel);
        }
        var heavyAttack=attacks.stream().filter(a->a.action()==185).findFirst().orElseThrow();
        var heavy=NativeBurningMaulHeavyRegions.diagnostic(w.cast);var heavyAttempts=NativeBurningMaulHeavyRegions.diagnosticAttempts(w.cast);
        if(heavy.size()!=1||heavy.getFirst().event().attack()!=heavyAttack.identity()||heavy.getFirst().sourceWork()!=1
            ||heavy.getFirst().event().sourceComponent()!=0x80C3B4AC||heavy.getFirst().event().damageOverride()!=0x80C2F314
            ||heavyAttempts.stream().noneMatch(a->a.accepted())||actualDamage.stream().noneMatch(e->e.action()==185&&e.damageOverride()==0x80C2F314))
            throw new IllegalStateException("Actual own heavy Work1/C2F314 damage missing "+heavy+" "+heavyAttempts);
        var waves=NativeBurningMaulWaveActions.diagnosticPackets(w.cast);
        var birth=waves.stream().filter(e->e.stage()==com.atlanticpho.destiny2mod.network.BurningMaulWavePacket.BORN).toList();
        var distance=waves.stream().filter(e->e.stage()==com.atlanticpho.destiny2mod.network.BurningMaulWavePacket.DISTANCE).sorted(Comparator.comparingInt(e->e.ordinal())).toList();
        var stops=waves.stream().filter(e->e.stage()==com.atlanticpho.destiny2mod.network.BurningMaulWavePacket.STOP).toList();
        if(birth.size()!=1||distance.size()!=6||stops.size()!=1)throw new IllegalStateException("Actual source moving-wave birth/six-distance/stop missing "+waves);
        double actualCreationAge=(birth.getFirst().sourceBornTick()-heavyAttack.start()-4)/20d;
        // Actual source callback is sampled on the existing 1/60 interpreter, not a second authored-delay timer.
        if(actualCreationAge+1e-7<NativeBurningMaulWaveSource.delaySeconds()||Math.abs(actualCreationAge-17d/60)>1e-7||birth.getFirst().attack()!=heavyAttack.identity()||birth.getFirst().definition()!=0x80C2F31F
            ||stops.getFirst().stopReason()!=com.atlanticpho.destiny2mod.network.BurningMaulWavePacket.DISTANCE_LIMIT||Math.abs(stops.getFirst().travelledSource()-24)>1e-4)
            throw new IllegalStateException("Actual Work2 cursor creation/24-unit endpoint differs "+birth+" "+stops);
        for(int i=0;i<6;i++){var row=distance.get(i);if(row.ordinal()!=i||row.attack()!=heavyAttack.identity()||row.cast()!=w.cast||!row.valid()
            ||row.travelledSource()!=(i+1)*4f||row.definition()!=(i==5?0x80C30557:0x80D8749B)
            ||Math.abs(row.sourceAgeSeconds()-(i+1)*4d/18)>2e-4)throw new IllegalStateException("Actual source distance/child clock differs "+row);}
        if(NativeBurningMaulWaveActions.diagnosticRetirements(w.cast).stream().noneMatch(r->r.attack()==heavyAttack.identity()&&r.distanceEvents()==6&&r.reason()==com.atlanticpho.destiny2mod.network.BurningMaulWavePacket.DISTANCE_LIMIT))throw new IllegalStateException("Wave did not naturally retire after six source distance events");
        com.atlanticpho.destiny2mod.Destiny2Mod.LOGGER.info("[BurningMaulFixture] actual_heavy={} heavy_attempts={} wave_packets={} wave_retirements={}",heavy,heavyAttempts,waves,NativeBurningMaulWaveActions.diagnosticRetirements(w.cast));
        com.atlanticpho.destiny2mod.Destiny2Mod.LOGGER.info("[BurningMaulFixture] actual_regions={} region_attempts={}",pulses,attempts);
        var profile=NativeRoamingSupers.profile(HASH);
        if(end.serverTick()-held.serverTick()!=profile.durationTicks()-2*profile.primaryCost()-2*profile.secondaryCost())throw new IllegalStateException("Maul actual natural budget endpoint differs");
        w.checked=true;say(p,"CHECK "+w.cast+" IMPLEMENTED_SUBSET_PASS WHOLE_SKILL_INCOMPLETE");
    }
    private BurningMaulFullFixture(){}
}
