package com.atlanticpho.destiny2mod.gametest;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.atlanticpho.destiny2mod.ability.*;
import com.atlanticpho.destiny2mod.armor.GuardianClass;
import com.atlanticpho.destiny2mod.entity.GuardianSkillProjectileEntity;
import com.atlanticpho.destiny2mod.light.ModAttachmentTypes;
import com.atlanticpho.destiny2mod.network.HammerStrikeLifecyclePacket;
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
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/** A dedicated diagnostic world. Only the real client slot2 request may create
 * the cast. Sprint continuity, health/cone geometry and release5 are MC policies;
 * C3750D ownership is asserted independently from those policy values. */
@EventBusSubscriber(modid="destiny2mod")
public final class HammerStrikeFullFixture {
    private static final long HASH=852252788L;
    private static final int ACTION=178;
    private static final String CLIP="native_245048_hammer_strike_a8f0";
    private static final class Watch {
        final String scenario;final Vec3 sprintOrigin;final Vec3 expectedDirection;
        long readyTick=-1,cast=-1,start=-1,deathTick=-1;boolean paid,aborted;
        Vec3 acceptedPosition;Husk primary,secondary,reference;
        Watch(String scenario,Vec3 origin,Vec3 direction){this.scenario=scenario;sprintOrigin=origin;expectedDirection=direction;}
    }
    private static final Map<UUID,Watch> WATCHES=new HashMap<>();
    private static boolean enabled(){return Boolean.getBoolean("destiny2mod.hammerStrikeFullHarness");}
    @SubscribeEvent public static void commands(RegisterCommandsEvent e){if(!enabled())return;
        var root=Commands.literal("d2hammerstrikefull");
        for(var scenario:List.of("normal","cover","miss","cancel","death","direction"))
            root.then(Commands.literal(scenario).executes(c->{prepare(c.getSource().getPlayerOrException(),scenario);return 1;}));
        root.then(Commands.literal("abort").executes(c->{var p=c.getSource().getPlayerOrException();var w=required(p);
            if(w.cast<=0||p.level().getGameTime()>=w.start+profile().releaseTick())throw new IllegalStateException("Cancellation did not reach the server before actual release");
            w.aborted=true;NativeMeleeAnimations.cancel(p);return 1;}));
        root.then(Commands.literal("kill").executes(c->{var p=c.getSource().getPlayerOrException();var w=required(p);
            if(w.cast<=0||NativeHammerStrikeEvents.diagnosticPacket(w.cast,HammerStrikeLifecyclePacket.RELEASE)==null)throw new IllegalStateException("Owner death must follow a real release");
            kill(p,w);return 1;}));
        root.then(Commands.literal("view").executes(c->{var p=c.getSource().getPlayerOrException();var w=required(p);
            p.setInvulnerable(true);var v=w.acceptedPosition==null?w.sprintOrigin:w.acceptedPosition;
            p.teleportTo(p.serverLevel(),v.x,80,v.z,w.scenario.equals("direction")?90:0,0);
            p.sendSystemMessage(Component.literal("[HammerStrikeFixture] VIEW_READY"));return 1;}));
        root.then(Commands.literal("check").executes(c->{check(c.getSource().getPlayerOrException());return 1;}));
        e.getDispatcher().register(root);
    }
    private static Watch required(ServerPlayer p){return Objects.requireNonNull(WATCHES.get(p.getUUID()),"Missing dedicated Hammer Strike fixture");}
    private static NativeMeleeGameplay.Profile profile(){return Objects.requireNonNull(NativeMeleeGameplay.profile(HASH));}
    private static void prepare(ServerPlayer p,String scenario){var level=p.serverLevel();GuardianAbilities.cancel(p);NativeMeleeGameplay.clear(p);
        p.setGameMode(GameType.SURVIVAL);p.setInvulnerable(true);p.getAbilities().flying=false;p.onUpdateAbilities();
        p.setData(ModAttachmentTypes.GUARDIAN_CLASS.get(),GuardianClass.TITAN);p.setData(ModAttachmentTypes.CLASS_CHOSEN.get(),true);
        p.setData(ModAttachmentTypes.GUARDIAN_LOADOUT.get(),GuardianLoadout.empty(GuardianClass.TITAN,GuardianElement.SOLAR));
        p.setData(ModAttachmentTypes.MELEE_COOLDOWN.get(),0);p.setData(ModAttachmentTypes.ARC_BUSY.get(),0);p.setData(ModAttachmentTypes.ABILITY_CAST.get(),0);p.setData(ModAttachmentTypes.SUPER_ACTIVE.get(),0);
        var options=NativeMeleeAnimations.options(GuardianClass.TITAN,GuardianElement.SOLAR);int selected=-1;
        for(int i=0;i<options.size();i++)if(options.get(i).inventoryHash()==HASH)selected=i;
        if(selected<0)throw new IllegalStateException("Missing actual Hammer Strike selection");NativeMeleeAnimations.select(p,selected);
        var entry=NativeMeleeAnimations.selected(p);
        if(entry.action()!=ACTION||!entry.clip().equals(CLIP)||profile().mode()!=NativeMeleeGameplay.Mode.HAMMER_STRIKE)throw new IllegalStateException("Actual selected action/hash/clip/mode differs");
        level.setDayTime(6000);level.setWeatherParameters(6000,0,false,false);level.getGameRules().getRule(GameRules.RULE_DOMOBSPAWNING).set(false,p.server);
        for(int x=-24;x<=16;x++)for(int z=-18;z<=20;z++){level.setBlock(new BlockPos(x,79,z),Blocks.SMOOTH_STONE.defaultBlockState(),2);for(int y=80;y<=87;y++)level.setBlock(new BlockPos(x,y,z),Blocks.AIR.defaultBlockState(),2);}
        var diagnosticTags=Set.of("solar_warlock_melee_fixture","hunter_solar_knife_fixture","proximity_knife_fixture","proximity_knife_construct_fixture",
            "hammer_fixture","hammer_strike_fixture","tripmine_fixture","incendiary_fixture","solar_full_fixture","firebolt_fixture","fusion_fixture",
            "thermite_fixture","swarm_fixture","healing_fixture","barricade_fixture","tripmine_construct_fixture","fusion_construct_fixture","incendiary_construct_fixture");
        for(var entity:level.getEntities((Entity)null,new AABB(-32,70,-32,32,110,32),x->x.getTags().stream().anyMatch(diagnosticTags::contains)||x instanceof GuardianSkillProjectileEntity g&&g.inventoryHash()==HASH))entity.discard();
        float yaw=scenario.equals("direction")?90:0;var origin=new Vec3(.5,80,-10.5);var direction=scenario.equals("direction")?new Vec3(-1,0,0):new Vec3(0,0,1);
        p.teleportTo(level,origin.x,origin.y,origin.z,yaw,0);p.setDeltaMovement(Vec3.ZERO);p.setSprinting(false);p.setHealth(p.getMaxHealth());p.getFoodData().setFoodLevel(20);
        WATCHES.put(p.getUUID(),new Watch(scenario,origin,direction));GuardianAbilities.sync(p);
        p.sendSystemMessage(Component.literal("[HammerStrikeFixture] READY "+scenario));
    }
    @SubscribeEvent public static void tick(ServerTickEvent.Post e){if(!enabled())return;for(var p:e.getServer().getPlayerList().getPlayers()){
        var w=WATCHES.get(p.getUUID());if(w==null)continue;
        if(w.readyTick<0&&NativeMeleeGameplay.ready(p,profile())){
            if(!p.isSprinting()||p.position().subtract(w.sprintOrigin).horizontalDistanceSqr()<Math.pow(NativeMeleeGameplay.SPRINT_MIN_DISTANCE*profile().mechanics().sprintTicks(),2))throw new IllegalStateException("Real moving sprint prerequisite was bypassed");
            w.readyTick=p.level().getGameTime();p.sendSystemMessage(Component.literal("[HammerStrikeFixture] SPRINT_READY "+w.readyTick));
        }
        var action=GuardianActionAuthority.tracking(p,GuardianActionAuthority.Channel.HUNTER_THROW);
        if(w.cast<0&&action!=null){
            if(w.readyTick<0||action.action()!=ACTION||NativeMeleeAnimations.selected(p).inventoryHash()!=HASH)throw new IllegalStateException("Wrong action or paid request bypassed the real sprint acknowledgement");
            w.cast=action.instance();w.start=action.start();w.paid=p.getData(ModAttachmentTypes.MELEE_COOLDOWN.get())>0;w.acceptedPosition=p.position();
            if(!w.paid)throw new IllegalStateException("Actual slot2 cast did not spend melee energy");
            var actual=p.getLookAngle().multiply(1,0,1).normalize();if(actual.dot(w.expectedDirection)<.999)throw new IllegalStateException("Accepted direction differs from actual requested orientation");
            // Spawn after real acceptance so fixture geometry cannot interrupt the prerequisite sprint.
            if(w.scenario.equals("normal")||w.scenario.equals("direction")||w.scenario.equals("cover")){
                w.primary=target(p,w.acceptedPosition.add(actual.scale(3.2)));w.secondary=target(p,w.acceptedPosition.add(actual.scale(5.2)));
            }
            var right=new Vec3(actual.z,0,-actual.x);w.reference=target(p,w.acceptedPosition.add(actual.scale(3)).add(right.scale(6)));
            var reference=BlockPos.containing(w.acceptedPosition.add(actual.scale(2)).add(right.scale(-3)));p.serverLevel().setBlock(reference,Blocks.STONE.defaultBlockState(),2);
            if(w.scenario.equals("cover")){
                var centre=BlockPos.containing(w.acceptedPosition.add(actual.scale(1.8)));
                for(int side=-2;side<=2;side++)for(int y=80;y<=84;y++){int x=centre.getX()+(int)right.x*side,z=centre.getZ()+(int)right.z*side;p.serverLevel().setBlock(new BlockPos(x,y,z),Blocks.STONE.defaultBlockState(),2);}
            }
            p.sendSystemMessage(Component.literal("[HammerStrikeFixture] PAID "+w.cast+" "+w.start));
        }
        if(w.cast>0&&p.level().getGameTime()-w.start<=profile().releaseTick()+profile().dashTicks()+2)Destiny2Mod.LOGGER.info("[HammerStrikeFixtureMotion] scenario={} tick={} age={} position={} delta={} expectedPrimary={} primaryPosition={} release={} contact={} dashEnd={}",w.scenario,p.level().getGameTime(),p.level().getGameTime()-w.start,p.position(),p.getDeltaMovement(),w.primary==null?-1:w.primary.getId(),w.primary==null?null:w.primary.position(),packet(w,HammerStrikeLifecyclePacket.RELEASE),packet(w,HammerStrikeLifecyclePacket.CONTACT),packet(w,HammerStrikeLifecyclePacket.DASH_END));
        // These are actual server cancellation/death operations, scheduled from
        // the accepted cast clock. Rendering latency must not turn a supposed
        // pre-release test into a cancellation after release5.
        if(w.cast>0&&w.scenario.equals("cancel")&&!w.aborted&&p.level().getGameTime()>=w.start+2){
            if(packet(w,HammerStrikeLifecyclePacket.RELEASE)!=null)throw new IllegalStateException("Scheduled pre-release cancel missed its actual server window");
            w.aborted=true;NativeMeleeAnimations.cancel(p);p.sendSystemMessage(Component.literal("[HammerStrikeFixture] ABORTED "+p.level().getGameTime()));
        }
        if(w.cast>0&&w.scenario.equals("death")&&w.deathTick<0&&p.level().getGameTime()>=w.start+profile().releaseTick()+2)kill(p,w);
    }}
    private static void kill(ServerPlayer p,Watch w){w.deathTick=p.level().getGameTime();p.setInvulnerable(false);p.hurt(p.damageSources().genericKill(),Float.MAX_VALUE);if(p.isAlive())throw new IllegalStateException("Caster did not actually die");p.sendSystemMessage(Component.literal("[HammerStrikeFixture] DEAD "+w.deathTick));}
    private static Husk target(ServerPlayer p,Vec3 point){var m=Objects.requireNonNull(EntityType.HUSK.create(p.serverLevel()));m.addTag("hammer_strike_fixture");m.setNoAi(true);m.setPersistenceRequired();m.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH).setBaseValue(150);m.setHealth(150);m.moveTo(point.x,point.y,point.z,180,0);p.serverLevel().addFreshEntity(m);return m;}
    private static HammerStrikeLifecyclePacket packet(Watch w,int phase){return NativeHammerStrikeEvents.diagnosticPacket(w.cast,phase);}
    private static void check(ServerPlayer p){var w=required(p);if(w.cast<=0||!w.paid||w.readyTick<0)throw new IllegalStateException("No actual paid, sprint-qualified slot2 cast");
        var accepted=Objects.requireNonNull(packet(w,HammerStrikeLifecyclePacket.CAST),"Missing accepted own event");
        if(accepted.castIdentity()!=w.cast||accepted.serverTick()!=w.start||accepted.deadline()!=w.start+NativeMeleeAnimations.action(ACTION).duration())throw new IllegalStateException("Accepted cast identity/action clock differs");
        var release=packet(w,HammerStrikeLifecyclePacket.RELEASE);var contact=packet(w,HammerStrikeLifecyclePacket.CONTACT);var end=packet(w,HammerStrikeLifecyclePacket.CAST_END);var stop=packet(w,HammerStrikeLifecyclePacket.STOP);var dashEnd=packet(w,HammerStrikeLifecyclePacket.DASH_END);
        var events=NativeHammerStrikeDamage.diagnosticEvents(w.cast);
        Destiny2Mod.LOGGER.info("[HammerStrikeFixturePrecheck] scenario={} cast={} expectedPrimary={} accepted={} release={} contact={} dashEnd={} end={} stop={} ownDamage={}",w.scenario,w.cast,w.primary==null?-1:w.primary.getId(),accepted,release,contact,dashEnd,end,stop,events);
        if(w.scenario.equals("cancel")){
            if(!w.aborted||release!=null||contact!=null||stop==null||end==null||end.serverTick()>=w.start+profile().releaseTick()||!events.isEmpty())throw new IllegalStateException("Pre-release cancellation leaked a dash/contact/damage event");
        }else{
            if(release==null||!release.released()||release.serverTick()!=w.start+profile().releaseTick()||release.direction().dot(w.expectedDirection)<.999)throw new IllegalStateException("Actual release clock/direction differs from selected MC policy");
            if(w.scenario.equals("death")){
                // STOP is authoritative even if the invalid owner removes its
                // event scope before the action cleanup can publish CAST_END.
                if(w.deathTick<release.serverTick()||stop==null||stop.serverTick()<w.deathTick||stop.serverTick()>w.deathTick+2||stop.serverTick()>=release.deadline())throw new IllegalStateException("Actual owner death did not stop its cast within2ticks before transport deadline");
            }else if(dashEnd==null||end==null||end.serverTick()!=accepted.deadline()||stop!=null)throw new IllegalStateException("Normal dash/action termination used a cancellation or timeout");
            boolean hit=w.scenario.equals("normal")||w.scenario.equals("direction");
            if(hit){
                if(contact==null||!contact.hitAccepted()||contact.targetId()!=w.primary.getId()||contact.serverTick()<release.serverTick()||contact.serverTick()>release.serverTick()+profile().dashTicks()+1)throw new IllegalStateException("Real swept contact was not accepted on the expected primary");
                if(w.primary.getHealth()>=150||w.secondary.getHealth()>=150)throw new IllegalStateException("Real primary/behind-cone health delivery missing");
                long primary=events.stream().filter(r->r.target()==w.primary.getId()&&r.event().role()==NativeHammerStrikeDamage.Role.PRIMARY&&r.accepted()&&r.after()<r.before()).count();
                long secondary=events.stream().filter(r->r.target()==w.secondary.getId()&&r.event().role()==NativeHammerStrikeDamage.Role.BEHIND_CONE&&r.accepted()&&r.after()<r.before()).count();
                if(primary!=1||secondary!=1||events.size()!=2)throw new IllegalStateException("Own accepted primary/cone event missing or duplicated: "+events);
            }else if(contact!=null||!events.isEmpty()||w.primary!=null&&(w.primary.getHealth()!=150||w.secondary.getHealth()!=150))throw new IllegalStateException("Miss, cover or death emitted an unexpected contact/health event");
        }
        for(var r:events)if(r.event().cast()!=w.cast||r.event().component()!=0x80C3750D||r.event().sequence()!=0x80C326A3||r.event().work()!=3)throw new IllegalStateException("Hammer Strike reused another skill's damage event");
        if(w.reference!=null&&w.reference.getHealth()!=150)throw new IllegalStateException("Own MC cone hit the off-axis scale reference");
        var tracking=GuardianActionAuthority.tracking(p,GuardianActionAuthority.Channel.HUNTER_THROW);if(tracking!=null&&tracking.instance()==w.cast)throw new IllegalStateException("Actual action survived its tested lifecycle");
        for(var entity:p.serverLevel().getAllEntities())if(entity instanceof GuardianSkillProjectileEntity g&&g.inventoryHash()==HASH&&g.castIdentity()==w.cast)throw new IllegalStateException("Shoulder charge unexpectedly created a generic physical projectile");
        Destiny2Mod.LOGGER.info("[HammerStrikeFixture] scenario={} hash={} cast={} paid={} sprintReady={} start={} acceptedPosition={} release={} contact={} dashEnd={} end={} stop={} deathTick={} ownDamage={} MC_adapter=true nativeQueryRecovered=false",w.scenario,HASH,w.cast,w.paid,w.readyTick,w.start,w.acceptedPosition,release,contact,dashEnd,end,stop,w.deathTick,events);
        p.sendSystemMessage(Component.literal("[HammerStrikeFixture] CHECK "+w.cast+" PASS"));
    }
    private HammerStrikeFullFixture(){}
}
