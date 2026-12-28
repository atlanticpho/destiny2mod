package com.atlanticpho.destiny2mod.gametest;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.atlanticpho.destiny2mod.ability.*;
import com.atlanticpho.destiny2mod.armor.GuardianClass;
import com.atlanticpho.destiny2mod.light.ModAttachmentTypes;
import com.atlanticpho.destiny2mod.network.BarricadeLifecyclePacket;
import java.util.*;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/** Dedicated development world; the construct can only come from paid slot0. */
@EventBusSubscriber(modid="destiny2mod")
public final class BarricadeFullFixture {
    private static final class Watch {
        final String scenario;final long hash;long cast=-1,start=-1,deathTick=-1;boolean paid,aborted,geometry;
        Watch(String scenario){this.scenario=scenario;hash=scenario.startsWith("rally")?2495523341L:2495523340L;}
    }
    private static final Map<UUID,Watch> WATCHES=new HashMap<>();
    private static boolean enabled(){return Boolean.getBoolean("destiny2mod.barricadeFullHarness");}
    @SubscribeEvent public static void commands(RegisterCommandsEvent e){if(!enabled())return;
        var root=Commands.literal("d2barricadefull");
        for(String kind:List.of("tower_natural","rally_natural","tower_destroy","rally_destroy","tower_cancel","rally_death","tower_side","rally_side"))
            root.then(Commands.literal(kind).executes(c->{prepare(c.getSource().getPlayerOrException(),kind);return 1;}));
        root.then(Commands.literal("abort").executes(c->{var p=c.getSource().getPlayerOrException();var w=required(p);if(w.cast<=0)throw new IllegalStateException("No paid cast to abort");NativeMeleeAnimations.cancel(p);w.aborted=true;return 1;}));
        for(String command:List.of("wound","break"))root.then(Commands.literal(command).executes(c->{var p=c.getSource().getPlayerOrException();var w=required(p);var barrier=barrier(p,w);
            if(barrier==null)throw new IllegalStateException("Missing actual paid barrier before "+command);
            if(!barrier.hurt(p.damageSources().generic(),command.equals("wound")?40:220))throw new IllegalStateException("Actual construct rejected diagnostic damage");return 1;}));
        root.then(Commands.literal("kill").executes(c->{var p=c.getSource().getPlayerOrException();var w=required(p);w.deathTick=p.serverLevel().getGameTime();p.setInvulnerable(false);p.hurt(p.damageSources().genericKill(),Float.MAX_VALUE);if(p.isAlive())throw new IllegalStateException("Caster did not actually die");p.sendSystemMessage(Component.literal("[BarricadeFixture] DEAD "+w.deathTick));return 1;}));
        root.then(Commands.literal("view").executes(c->{var p=c.getSource().getPlayerOrException();p.teleportTo(p.serverLevel(),.5,80,-5.5,0,2);p.sendSystemMessage(Component.literal("[BarricadeFixture] VIEW_READY"));return 1;}));
        root.then(Commands.literal("check").executes(c->{check(c.getSource().getPlayerOrException());return 1;}));e.getDispatcher().register(root);
    }
    private static Watch required(ServerPlayer p){return Objects.requireNonNull(WATCHES.get(p.getUUID()),"Missing dedicated fixture watch");}
    private static BarricadeEntity barrier(ServerPlayer p,Watch w){for(var e:p.serverLevel().getAllEntities())if(e instanceof BarricadeEntity b&&b.sourceCast()==w.cast)return b;return null;}
    private static void prepare(ServerPlayer p,String scenario){NativeSkillMetricChecks.check(p);NativeBarricadeStableGeometryTests.verify();var level=p.serverLevel();GuardianAbilities.cancel(p);NativeClassGameplay.clear(p);
        p.setGameMode(GameType.SURVIVAL);p.setInvulnerable(true);p.getAbilities().flying=false;p.onUpdateAbilities();
        p.setData(ModAttachmentTypes.GUARDIAN_CLASS.get(),GuardianClass.TITAN);p.setData(ModAttachmentTypes.CLASS_CHOSEN.get(),true);
        p.setData(ModAttachmentTypes.GUARDIAN_LOADOUT.get(),GuardianLoadout.empty(GuardianClass.TITAN,GuardianElement.SOLAR));
        p.setData(ModAttachmentTypes.ABILITY_COOLDOWN.get(),0);p.setData(ModAttachmentTypes.ARC_BUSY.get(),0);p.setData(ModAttachmentTypes.ABILITY_CAST.get(),0);p.setData(ModAttachmentTypes.SUPER_ACTIVE.get(),0);
        var w=new Watch(scenario);var options=NativeClassAnimations.options(GuardianClass.TITAN,GuardianElement.SOLAR);int index=-1;
        for(int i=0;i<options.size();i++)if(options.get(i).entry()!=null&&options.get(i).entry().inventoryHash()==w.hash)index=i;
        if(index<0)throw new IllegalStateException("Missing real basic barricade selection");NativeClassAnimations.select(p,index);
        level.setDayTime(6000);level.setWeatherParameters(6000,0,false,false);level.getGameRules().getRule(GameRules.RULE_DOMOBSPAWNING).set(false,p.server);
        for(int x=-12;x<=12;x++)for(int z=-12;z<=16;z++){level.setBlock(new BlockPos(x,79,z),Blocks.SMOOTH_STONE.defaultBlockState(),2);for(int y=80;y<=86;y++)level.setBlock(new BlockPos(x,y,z),Blocks.AIR.defaultBlockState(),2);}
        for(var entity:level.getEntities((net.minecraft.world.entity.Entity)null,new net.minecraft.world.phys.AABB(-20,79,-20,25,100,40),e->e instanceof net.minecraft.world.entity.Mob||e instanceof BarricadeEntity))
            if(entity instanceof BarricadeEntity||entity.getTags().stream().anyMatch(tag->tag.endsWith("fixture")))entity.discard();
        var reference=EntityType.HUSK.create(level);if(reference==null)throw new IllegalStateException("Reference allocation failed");reference.addTag("barricade_fixture");reference.setNoAi(true);reference.setPersistenceRequired();reference.moveTo(3.5,80,3,180,0);level.addFreshEntity(reference);
        level.setBlock(new BlockPos(-3,80,2),Blocks.STONE.defaultBlockState(),2);
        p.teleportTo(level,.5,80,.5,0,0);p.setDeltaMovement(Vec3.ZERO);p.setHealth(p.getMaxHealth());p.getFoodData().setFoodLevel(20);
        WATCHES.put(p.getUUID(),w);GuardianAbilities.sync(p);p.sendSystemMessage(Component.literal("[BarricadeFixture] READY "+scenario));
    }
    @SubscribeEvent public static void tick(ServerTickEvent.Post e){if(!enabled())return;for(var p:e.getServer().getPlayerList().getPlayers()){
        var w=WATCHES.get(p.getUUID());if(w==null)continue;var a=GuardianActionAuthority.tracking(p,GuardianActionAuthority.Channel.HUNTER_THROW);
        if(w.cast<0&&a!=null){w.cast=a.instance();w.start=a.start();w.paid=p.getData(ModAttachmentTypes.ABILITY_COOLDOWN.get())>0;
            if(!w.paid)throw new IllegalStateException("Barricade cast did not spend class energy");p.sendSystemMessage(Component.literal("[BarricadeFixture] PAID "+w.cast+" "+w.start));}
        var b=barrier(p,w);if(b!=null&&p.level().getGameTime()<w.start+14)throw new IllegalStateException("Barrier appeared before actual class release");
        if(b!=null&&!w.geometry){checkGeometry(p,w,b);w.geometry=true;p.sendSystemMessage(Component.literal("[BarricadeFixture] GEOMETRY "+w.cast+" PASS"));}
    }}
    private static void checkGeometry(ServerPlayer p,Watch w,BarricadeEntity b){
        if(!b.nativeStableGeometryEnabled()||b.sourceHash()!=w.hash)throw new IllegalStateException("Actual paid Solar construct did not bind stable indexed geometry");
        double y=NativeSkillMetric.blocks(b.rally()?1.1:1.25);var origin=b.position();float yaw=b.getYRot();
        var from=BarricadeGeometry.world(new Vec3(0,y,NativeSkillMetric.blocks(-3d)),origin,yaw);var to=BarricadeGeometry.world(new Vec3(0,y,NativeSkillMetric.blocks(4d)),origin,yaw);
        var hit=b.clip(from,to).orElseThrow(()->new IllegalStateException("Actual paid construct central source surface missing"));
        var trace=BarricadeEntity.trace(p.serverLevel(),from,to);
        if(trace==null||trace.getEntity()!=b||trace.getLocation().distanceTo(hit)>1e-7)throw new IllegalStateException("Real entity broad-phase trace did not choose the nearest source face");
        double z=NativeSkillMetric.sourceUnits(BarricadeGeometry.local(hit,origin,yaw).z);
        if(Math.abs(z-(b.rally()?.8173622456:1.7092214863))>1e-5)throw new IllegalStateException("Actual paid ray differs from the untouched original source surface: "+z);
        if(b.rally()){
            if(sourceRay(b,0,1.34).isPresent()||sourceRay(b,1.7,1.34).isEmpty()||sourceRay(b,2.24,1.34).isPresent())throw new IllegalStateException("Actual paid rally notch/shoulder/outer-tip boundary disagrees with selected source geometry");
            var current=BarricadeGeometry.world(new Vec3(0,NativeSkillMetric.blocks(1.34),NativeSkillMetric.blocks(4d)),origin,yaw);var previous=BarricadeGeometry.world(new Vec3(0,NativeSkillMetric.blocks(1.34),NativeSkillMetric.blocks(-3d)),origin,yaw);
            if(b.touches(new net.minecraft.world.phys.AABB(current.subtract(.005,.005,.005),current.add(.005,.005,.005)),previous))throw new IllegalStateException("Actual paid rally body sweep filled the firing opening");
        }
        if(actualRay(b,b.wallWidth()/2+.1,.5).isPresent())throw new IllegalStateException("Actual paid ray outside source width unexpectedly hit");
        var bound=NativeBarricadeGeometry.localBounds(w.hash);
        if(bound.minY>=0||b.wallHeight()<=0||Math.abs(b.wallHeight()-bound.maxY)>1e-7)throw new IllegalStateException("Actual source origin was lifted or dimensions use a second fit");
        var closest=NativeBarricadeGeometry.closestPoint(w.hash,origin,yaw,hit);
        if(closest.distanceTo(hit)>1e-6)throw new IllegalStateException("Damage closest point does not use the actual same source surface");
        var reference=p.serverLevel().getEntitiesOfClass(net.minecraft.world.entity.monster.Husk.class,new net.minecraft.world.phys.AABB(-12,79,-12,12,86,16),e->e.getTags().contains("barricade_fixture")).stream().findFirst().orElseThrow();
        if(p.serverLevel().getBlockState(new BlockPos(-3,80,2)).getBlock()!=Blocks.STONE)throw new IllegalStateException("MC block scale reference missing");
        Destiny2Mod.LOGGER.info("[BarricadeGeometryDiagnostic] cast={} hash={} yaw={} bounds={} centralHitLocal={} MCReferenceHuskBounds={} oneBlockReference={} policy=MC_STABLE_RENDER_SURFACE nativePhysicsRecovered=false",w.cast,w.hash,yaw,b.getBoundingBox(),BarricadeGeometry.local(hit,origin,yaw),reference.getBoundingBox(),new BlockPos(-3,80,2));
    }
    private static Optional<Vec3> actualRay(BarricadeEntity b,double x,double y){return b.clip(BarricadeGeometry.world(new Vec3(x,y,-2),b.position(),b.getYRot()),BarricadeGeometry.world(new Vec3(x,y,2),b.position(),b.getYRot()));}
    private static Optional<Vec3> sourceRay(BarricadeEntity b,double x,double y){return b.clip(BarricadeGeometry.world(new Vec3(NativeSkillMetric.blocks(x),NativeSkillMetric.blocks(y),NativeSkillMetric.blocks(-3d)),b.position(),b.getYRot()),BarricadeGeometry.world(new Vec3(NativeSkillMetric.blocks(x),NativeSkillMetric.blocks(y),NativeSkillMetric.blocks(4d)),b.position(),b.getYRot()));}
    private static void check(ServerPlayer p){var w=required(p);if(w.cast<=0||!w.paid)throw new IllegalStateException("Missing actual paid slot0 cast");
        if(barrier(p,w)!=null)throw new IllegalStateException("Paid barricade survived the fixture lifecycle");var history=NativeBarricadeEvents.diagnosticEvents(w.cast);
        if(w.scenario.endsWith("cancel")){if(!w.aborted||!history.isEmpty())throw new IllegalStateException("Pre-release cancellation created a barrier");}
        else {if(!w.geometry)throw new IllegalStateException("Actual paid indexed-geometry/ray assertions did not execute");var placed=history.stream().filter(r->r.kind()==0).toList();var terminal=history.stream().filter(r->r.kind()==2).toList();
            if(placed.size()!=1||terminal.size()!=1)throw new IllegalStateException("Construct birth/terminal event duplicated or missing: "+history);
            var first=placed.getFirst();var last=terminal.getFirst();
            // Independent source timer C32F1E is20s; class cast14 remains MC.
            if(first.inventoryHash()!=w.hash||first.birthTick()!=w.start+14||first.deadline()!=first.birthTick()+400||first.health()!=200)
                throw new IllegalStateException("Paid construct clocks/HP/hash do not match actual selected profile");
            if(w.scenario.endsWith("natural")||w.scenario.endsWith("side")){if(last.serverTick()!=first.deadline())throw new IllegalStateException("Construct natural deadline changed");}
            if(w.scenario.endsWith("destroy")&&(last.health()!=0||history.stream().noneMatch(r->r.kind()==1&&r.health()==160)))throw new IllegalStateException("Actual construct wound/destruction state missing");
            if(w.scenario.endsWith("death")&&(w.deathTick<first.birthTick()||last.serverTick()<w.deathTick||last.serverTick()>w.deathTick+2||last.serverTick()>=first.deadline()))throw new IllegalStateException("Owner death did not retire the actual barrier within2 ticks before its natural deadline");
            Destiny2Mod.LOGGER.info("[BarricadeLifecycleDiagnostic] scenario={} cast={} start={} placed={} terminal={} death={} history={}",w.scenario,w.cast,w.start,first.birthTick(),last.serverTick(),w.deathTick,history);
        }
        p.sendSystemMessage(Component.literal("[BarricadeFixture] CHECK "+w.cast+" PASS"));
    }
    private BarricadeFullFixture(){}
}
