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
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/** Isolated development arena. Only normal paid C2S can create the grenade. */
@EventBusSubscriber(modid="destiny2mod")
public final class IncendiaryGrenadeFullFixture {
    private static final long HASH=2581086849L;
    private static final class Watch {
        final String scenario;final long start;long cast=-1,birth=-1;int bounces=-1;boolean paid;
        BarricadeEntity barrier;float barrierInitial,barrierLast;int barrierChanges;long barrierContact=-1;
        Watch(String scenario,long start){this.scenario=scenario;this.start=start;}
    }
    private static final Map<UUID,Watch> WATCHES=new HashMap<>();
    private static boolean enabled(){return Boolean.getBoolean("destiny2mod.incendiaryGrenadeFullHarness");}
    @SubscribeEvent public static void commands(RegisterCommandsEvent e){if(!enabled())return;
        var root=Commands.literal("d2incendiaryfull");
        for(String name:List.of("ground","cover","air","cancel","death","side","barrier"))root.then(Commands.literal(name).executes(c->{prepare(c.getSource().getPlayerOrException(),name);return 1;}));
        root.then(Commands.literal("view").executes(c->{var p=c.getSource().getPlayerOrException();p.teleportTo(p.serverLevel(),.5,80,.5,0,0);p.sendSystemMessage(Component.literal("[IncendiaryFixture] VIEW_READY"));return 1;}));
        root.then(Commands.literal("kill").executes(c->{var p=c.getSource().getPlayerOrException();p.setInvulnerable(false);p.hurt(p.damageSources().genericKill(),Float.MAX_VALUE);if(p.isAlive())throw new IllegalStateException("Actual caster was not killed");return 1;}));
        root.then(Commands.literal("hits").then(Commands.argument("cast",LongArgumentType.longArg(1)).executes(c->{
            var p=c.getSource().getPlayerOrException();var w=WATCHES.get(p.getUUID());long cast=LongArgumentType.getLong(c,"cast");
            if(w==null||w.cast!=cast||!w.paid)throw new IllegalStateException("Not an actual paid Incendiary cast");
            boolean normal=w.scenario.equals("ground")||w.scenario.equals("cover")||w.scenario.equals("side");int n=0;
            for(var t:p.serverLevel().getEntitiesOfClass(Zombie.class,new net.minecraft.world.phys.AABB(-20,79,-20,25,100,40),z->z.getTags().contains("incendiary_fixture"))){
                boolean expected=normal&&t.getTags().contains("incendiary_inside");n++;
                Destiny2Mod.LOGGER.info("[IncendiaryHitDiagnostic] cast={} expectedHit={} position={} bounds={} health={}/{}",cast,expected,t.position(),t.getBoundingBox(),t.getHealth(),t.getMaxHealth());
                if((t.getHealth()<t.getMaxHealth())!=expected)throw new IllegalStateException("Incendiary damage/cover boundary differs: "+t.getTags());
            }
            if(n!=3)throw new IllegalStateException("Actual target membership differs");
            if(w.barrier!=null){
                var events=NativeSolarGrenadeConstructDamage.diagnosticEvents(cast);
                if(w.barrierContact<0||w.birth<0||w.barrierChanges!=1||events.size()!=1||w.barrier.health()>=w.barrierInitial)
                    throw new IllegalStateException("Incendiary actual barrier contact or one own fuse event absent");
                var seen=events.getFirst();
                if(seen.target()!=w.barrier.getId()||seen.event().kind()!=NativeSolarGrenadeDamage.Kind.INCENDIARY||!seen.accepted()
                        ||seen.event().tick()!=w.birth+40||seen.before()!=w.barrierInitial||seen.after()!=w.barrier.health())
                    throw new IllegalStateException("Incendiary barrier used another source, early/direct damage or duplicate delivery");
                Destiny2Mod.LOGGER.info("[IncendiaryConstructDiagnostic] cast={} owner={} barrier={} contactTick={} birth={} ownEventTick={} healthChanges={} before={} after={} weight={}",cast,w.barrier.owner,w.barrier.getId(),w.barrierContact,w.birth,seen.event().tick(),w.barrierChanges,seen.before(),seen.after(),seen.weight());
            }
            p.sendSystemMessage(Component.literal("[IncendiaryFixture] HITS "+cast+" PASS"));return 1;
        })));
        e.getDispatcher().register(root);
    }
    private static void prepare(ServerPlayer p,String name){
        NativeSkillMetricChecks.check(p);
        var l=p.serverLevel();GuardianAbilities.cancel(p);NativeGrenadeGameplay.clear(p);
        p.setGameMode(GameType.SURVIVAL);p.setInvulnerable(true);p.getAbilities().flying=false;p.onUpdateAbilities();
        p.setData(ModAttachmentTypes.GUARDIAN_CLASS.get(),GuardianClass.TITAN);p.setData(ModAttachmentTypes.CLASS_CHOSEN.get(),true);
        p.setData(ModAttachmentTypes.GUARDIAN_LOADOUT.get(),GuardianLoadout.empty(GuardianClass.TITAN,GuardianElement.SOLAR));
        p.setData(ModAttachmentTypes.GRENADE_COOLDOWN.get(),0);p.setData(ModAttachmentTypes.ARC_BUSY.get(),0);p.setData(ModAttachmentTypes.ABILITY_CAST.get(),0);p.setData(ModAttachmentTypes.SUPER_ACTIVE.get(),0);
        var options=NativeGrenadeAnimations.options(GuardianClass.TITAN,GuardianElement.SOLAR);int selected=-1;
        for(int i=0;i<options.size();i++)if(options.get(i).inventoryHash()==HASH)selected=i;
        if(selected<0)throw new IllegalStateException("Actual basic Incendiary option missing");NativeGrenadeAnimations.select(p,selected);
        l.setDayTime(6000);l.setWeatherParameters(6000,0,false,false);l.getGameRules().getRule(GameRules.RULE_DOMOBSPAWNING).set(false,p.server);
        for(int x=-20;x<=24;x++)for(int z=-20;z<=40;z++){
            l.setBlock(new BlockPos(x,79,z),Blocks.SMOOTH_STONE.defaultBlockState(),2);
            for(int y=80;y<=86;y++)l.setBlock(new BlockPos(x,y,z),Blocks.AIR.defaultBlockState(),2);
        }
        NativeSolarDiagnosticFixtureCleanup.clear(l,new net.minecraft.world.phys.AABB(-20,79,-20,25,100,40));
        for(var t:l.getEntities((net.minecraft.world.entity.Entity)null,new net.minecraft.world.phys.AABB(-20,79,-20,25,100,40),x->x instanceof net.minecraft.world.entity.item.ItemEntity||x instanceof net.minecraft.world.entity.ExperienceOrb))t.discard();
        for(var wall:l.getEntitiesOfClass(BarricadeEntity.class,new net.minecraft.world.phys.AABB(-20,79,-20,25,100,40),b->b.getTags().contains("incendiary_construct_fixture")))wall.discard();
        if(name.equals("cover"))for(int z=2;z<=12;z++)for(int y=80;y<=84;y++)l.setBlock(new BlockPos(2,y,z),Blocks.STONE.defaultBlockState(),2);
        // A real stone backstop keeps reflected motion within the own source radius
        // radius by the fuse. It does not freeze or reposition the grenade.
        if(name.equals("barrier"))for(int x=-1;x<=2;x++)for(int y=80;y<=84;y++)l.setBlock(new BlockPos(x,y,-1),Blocks.STONE.defaultBlockState(),2);
        double outside=NativeSolarGrenadeDamage.incendiaryRadiusBlocks()+2;
        for(double x:new double[]{.5,name.equals("cover")?3.5:.5+outside,.5-outside}){
            var t=EntityType.HUSK.create(l);if(t==null)throw new IllegalStateException("Target allocation failed");
            t.addTag("incendiary_fixture");if(x==.5)t.addTag("incendiary_inside");t.setNoAi(true);t.setPersistenceRequired();
            t.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH).setBaseValue(1024);t.setHealth(t.getMaxHealth());
            t.moveTo(x,80,6.5,180,0);l.addFreshEntity(t);
        }
        p.teleportTo(l,.5,80,.5,0,name.equals("air")?-65:name.equals("barrier")?0:55);p.setDeltaMovement(net.minecraft.world.phys.Vec3.ZERO);p.setHealth(p.getMaxHealth());p.getFoodData().setFoodLevel(20);
        var watch=new Watch(name,l.getGameTime());
        if(name.equals("barrier")){
            var wall=new BarricadeEntity(ModRegistry.BARRICADE.get(),l);wall.owner=p.getUUID();wall.addTag("incendiary_construct_fixture");wall.setYRot(0);wall.setPos(.5,80,2.5);wall.refreshBox();l.addFreshEntity(wall);
            watch.barrier=wall;watch.barrierInitial=watch.barrierLast=wall.health();
        }
        GuardianAbilities.sync(p);WATCHES.put(p.getUUID(),watch);
        p.sendSystemMessage(Component.literal("[IncendiaryFixture] READY "+name+" "+l.getGameTime()));
    }
    @SubscribeEvent(priority=net.neoforged.bus.api.EventPriority.LOWEST) public static void tick(ServerTickEvent.Post e){if(!enabled())return;
        for(var p:e.getServer().getPlayerList().getPlayers()){
            var w=WATCHES.get(p.getUUID());if(w==null)continue;
            var a=GuardianActionAuthority.tracking(p,GuardianActionAuthority.Channel.HUNTER_THROW);if(a!=null&&w.cast<0){w.cast=a.instance();w.paid=p.getData(ModAttachmentTypes.GRENADE_COOLDOWN.get())>0;}
            if(w.barrier!=null){
                float health=w.barrier.health();var events=NativeSolarGrenadeConstructDamage.diagnosticEvents(w.cast);
                if(events.isEmpty()&&health!=w.barrierInitial)throw new IllegalStateException("Incendiary physical barrier bounce caused generic damage before its own event");
                if(health!=w.barrierLast){w.barrierChanges++;w.barrierLast=health;
                    if(events.size()!=1||p.level().getGameTime()!=events.getFirst().event().tick())
                        throw new IllegalStateException("Incendiary barrier changed outside its actual own event");
                }
            }
            for(var entity:p.serverLevel().getAllEntities())if(entity instanceof GuardianSkillProjectileEntity g&&g.getOwner()==p&&g.inventoryHash()==HASH){
                w.birth=g.birthGameTime();if(w.bounces!=g.grenadeBounceCount()){
                    if(w.barrier!=null&&g.grenadeBounceCount()>0&&w.barrierContact<0&&NativeSolarGrenadeConstructDamage.closestPoint(w.barrier,g.position()).distanceTo(g.position())<.15)w.barrierContact=p.level().getGameTime();
                    w.bounces=g.grenadeBounceCount();Destiny2Mod.LOGGER.info("[IncendiaryBounceDiagnostic] cast={} tick={} birth={} bounces={} resting={} point={} velocity={}",w.cast,p.level().getGameTime(),w.birth,w.bounces,g.isResting(),g.position(),g.getDeltaMovement());
                }
                if(p.level().getGameTime()-w.birth<40)for(var t:p.serverLevel().getEntitiesOfClass(Zombie.class,new net.minecraft.world.phys.AABB(-20,79,-20,25,100,40),z->z.getTags().contains("incendiary_fixture")))
                    if(t.getHealth()!=t.getMaxHealth())throw new IllegalStateException("Incendiary damaged a target before its actual MC fuse");
            }
        }
    }
    private IncendiaryGrenadeFullFixture(){}
}
