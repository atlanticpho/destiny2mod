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
public final class FireboltGrenadeFullFixture {
    private static final long HASH=2202441959L;
    private static final class Watch {
        final String scenario;final long start;long cast=-1,birth=-1,contact=-1;int bounces=-1;boolean paid;
        Watch(String scenario,long start){this.scenario=scenario;this.start=start;}
    }
    private static final Map<UUID,Watch> WATCHES=new HashMap<>();
    private static boolean enabled(){return Boolean.getBoolean("destiny2mod.fireboltGrenadeFullHarness");}
    @SubscribeEvent public static void commands(RegisterCommandsEvent e){if(!enabled())return;
        var root=Commands.literal("d2fireboltfull");
        for(String name:List.of("ground","cover","air","cancel","death","side"))root.then(Commands.literal(name).executes(c->{prepare(c.getSource().getPlayerOrException(),name);return 1;}));
        root.then(Commands.literal("view").executes(c->{var p=c.getSource().getPlayerOrException();p.teleportTo(p.serverLevel(),.5,80,.5,0,0);p.sendSystemMessage(Component.literal("[FireboltFixture] VIEW_READY"));return 1;}));
        root.then(Commands.literal("kill").executes(c->{var p=c.getSource().getPlayerOrException();p.setInvulnerable(false);p.hurt(p.damageSources().genericKill(),Float.MAX_VALUE);if(p.isAlive())throw new IllegalStateException("Actual caster was not killed");return 1;}));
        root.then(Commands.literal("hits").then(Commands.argument("cast",LongArgumentType.longArg(1)).executes(c->{
            var p=c.getSource().getPlayerOrException();var w=WATCHES.get(p.getUUID());long cast=LongArgumentType.getLong(c,"cast");
            if(w==null||w.cast!=cast||!w.paid)throw new IllegalStateException("Not an actual paid Firebolt cast");
            for(var entity:p.serverLevel().getAllEntities())if(entity instanceof GuardianSkillProjectileEntity g&&g.inventoryHash()==HASH&&g.getOwner()!=null&&g.getOwner().getUUID().equals(p.getUUID()))throw new IllegalStateException("Actual Firebolt projectile remained after retirement");
            boolean normal=w.scenario.equals("ground")||w.scenario.equals("cover")||w.scenario.equals("side");int n=0,expectedEvents=0;
            var events=SolarGrenadeDamageEventDiagnostic.events(cast);
            for(var t:p.serverLevel().getEntitiesOfClass(Zombie.class,new net.minecraft.world.phys.AABB(-20,79,-20,25,100,40),z->z.getTags().contains("firebolt_fixture"))){
                boolean expected=normal&&t.getTags().contains("firebolt_inside")||w.scenario.equals("air")&&t.getTags().contains("firebolt_air_inside");n++;
                Destiny2Mod.LOGGER.info("[FireboltHitDiagnostic] cast={} expectedHit={} position={} bounds={} health={}/{}",cast,expected,t.position(),t.getBoundingBox(),t.getHealth(),t.getMaxHealth());
                long count=events.stream().filter(hit->hit.target()==t.getId()).count();
                if(expected)expectedEvents++;
                if((t.getHealth()<t.getMaxHealth())!=expected||count!=(expected?1:0))
                    throw new IllegalStateException("Firebolt own contact event/cover boundary differs: "+t.getTags()+" events="+count);
            }
            if(n!=5)throw new IllegalStateException("Actual target membership differs");
            if(events.size()!=expectedEvents||events.stream().anyMatch(hit->hit.damage()<=0))
                throw new IllegalStateException("Firebolt emitted duplicate, nonpositive or unintended own damage events");
            p.sendSystemMessage(Component.literal("[FireboltFixture] HITS "+cast+" PASS"));return 1;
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
        if(selected<0)throw new IllegalStateException("Actual basic Firebolt option missing");NativeGrenadeAnimations.select(p,selected);
        l.setDayTime(6000);l.setWeatherParameters(6000,0,false,false);l.getGameRules().getRule(GameRules.RULE_DOMOBSPAWNING).set(false,p.server);
        for(int x=-20;x<=24;x++)for(int z=-20;z<=40;z++){
            l.setBlock(new BlockPos(x,79,z),Blocks.SMOOTH_STONE.defaultBlockState(),2);
            for(int y=80;y<=86;y++)l.setBlock(new BlockPos(x,y,z),Blocks.AIR.defaultBlockState(),2);
        }
        NativeSolarDiagnosticFixtureCleanup.clear(l,new net.minecraft.world.phys.AABB(-20,79,-20,25,100,40));
        for(var t:l.getEntities((net.minecraft.world.entity.Entity)null,new net.minecraft.world.phys.AABB(-20,79,-20,25,100,40),x->x instanceof net.minecraft.world.entity.item.ItemEntity||x instanceof net.minecraft.world.entity.ExperienceOrb))t.discard();
        if(name.equals("cover"))for(int z=2;z<=12;z++)for(int y=80;y<=84;y++)l.setBlock(new BlockPos(2,y,z),Blocks.STONE.defaultBlockState(),2);
        // Three nearest visible targets; an extra visible in-range target
        // must remain untouched because the MC query is capped at three.
        double[][] targets={{.5,4.5,1},{-2,4.5,1},{name.equals("cover")?3.5:2,4.5,name.equals("cover")?0:1},{.5,6.5,name.equals("cover")?1:0},{.5,10.5,0}};
        for(var row:targets){
            var t=EntityType.HUSK.create(l);if(t==null)throw new IllegalStateException("Target allocation failed");
            t.addTag("firebolt_fixture");if(row[1]==10.5)t.addTag("firebolt_air_inside");if(row[2]==1)t.addTag("firebolt_inside");t.setNoAi(true);t.setPersistenceRequired();
            t.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH).setBaseValue(1024);t.setHealth(t.getMaxHealth());
            t.moveTo(row[0],80,row[1],180,0);l.addFreshEntity(t);
        }
        p.teleportTo(l,.5,80,.5,0,name.equals("air")?-65:List.of("cancel","death").contains(name)?-35:55);p.setDeltaMovement(net.minecraft.world.phys.Vec3.ZERO);p.setHealth(p.getMaxHealth());p.getFoodData().setFoodLevel(20);
        GuardianAbilities.sync(p);WATCHES.put(p.getUUID(),new Watch(name,l.getGameTime()));
        p.sendSystemMessage(Component.literal("[FireboltFixture] READY "+name+" "+l.getGameTime()));
    }
    @SubscribeEvent public static void tick(ServerTickEvent.Post e){if(!enabled())return;
        for(var p:e.getServer().getPlayerList().getPlayers()){
            var w=WATCHES.get(p.getUUID());if(w==null)continue;
            var a=GuardianActionAuthority.tracking(p,GuardianActionAuthority.Channel.HUNTER_THROW);if(a!=null&&w.cast<0){w.cast=a.instance();w.paid=p.getData(ModAttachmentTypes.GRENADE_COOLDOWN.get())>0;}
            for(var entity:p.serverLevel().getAllEntities())if(entity instanceof GuardianSkillProjectileEntity g&&g.getOwner()==p&&g.inventoryHash()==HASH){
                w.birth=g.birthGameTime();
                if(!g.isDerivedProjectile()&&g.isResting()&&w.contact<0)w.contact=p.level().getGameTime();
                if(w.contact>=0&&p.level().getGameTime()<w.contact+8&&!SolarGrenadeDamageEventDiagnostic.events(w.cast).isEmpty())
                    throw new IllegalStateException("Firebolt own damage event before MC scan/real bolt hit");
                Destiny2Mod.LOGGER.info("[FireboltProjectileDiagnostic] cast={} tick={} id={} child={} resting={} birth={} position={} velocity={}",w.cast,p.level().getGameTime(),g.getId(),g.isDerivedProjectile(),g.isResting(),w.birth,g.position(),g.getDeltaMovement());
            }
        }
    }
    private FireboltGrenadeFullFixture(){}
}
