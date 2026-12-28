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
public final class HealingGrenadeFullFixture {
    private static final long HASH=1841016428L;
    private static final AABB ARENA=new AABB(-20,79,-20,25,100,40);
    private static final class Watch {final String scenario;long cast=-1;boolean paid,moved,restoration;Watch(String s){scenario=s;}}
    private static final Map<UUID,Watch> WATCHES=new HashMap<>();
    private static boolean enabled(){return Boolean.getBoolean("destiny2mod.healingGrenadeFullHarness");}
    @SubscribeEvent public static void commands(RegisterCommandsEvent e){if(!enabled())return;
        var root=Commands.literal("d2healingfull");
        for(String s:List.of("ground","side","cover","ally","pickup","cancel","death"))root.then(Commands.literal(s).executes(c->{prepare(c.getSource().getPlayerOrException(),s);return 1;}));
        root.then(Commands.literal("view").executes(c->{var p=c.getSource().getPlayerOrException();p.teleportTo(p.serverLevel(),.5,80,.5,0,35);p.sendSystemMessage(Component.literal("[HealingFixture] VIEW_READY"));return 1;}));
        root.then(Commands.literal("kill").executes(c->{var p=c.getSource().getPlayerOrException();p.setInvulnerable(false);p.hurt(p.damageSources().genericKill(),Float.MAX_VALUE);if(p.isAlive())throw new IllegalStateException("Actual caster survived");return 1;}));
        root.then(Commands.literal("check").then(Commands.argument("cast",LongArgumentType.longArg(1)).executes(c->{check(c.getSource().getPlayerOrException(),LongArgumentType.getLong(c,"cast"));return 1;})));
        e.getDispatcher().register(root);
    }
    private static void prepare(ServerPlayer p,String name){var l=p.serverLevel();GuardianAbilities.cancel(p);NativeGrenadeGameplay.clear(p);
        p.setGameMode(GameType.SURVIVAL);p.setInvulnerable(true);p.getAbilities().flying=false;p.onUpdateAbilities();
        p.setData(ModAttachmentTypes.GUARDIAN_CLASS.get(),GuardianClass.TITAN);p.setData(ModAttachmentTypes.CLASS_CHOSEN.get(),true);
        p.setData(ModAttachmentTypes.GUARDIAN_LOADOUT.get(),GuardianLoadout.empty(GuardianClass.TITAN,GuardianElement.SOLAR));
        p.setData(ModAttachmentTypes.GRENADE_COOLDOWN.get(),0);p.setData(ModAttachmentTypes.ARC_BUSY.get(),0);p.setData(ModAttachmentTypes.ABILITY_CAST.get(),0);p.setData(ModAttachmentTypes.SUPER_ACTIVE.get(),0);
        var options=NativeGrenadeAnimations.options(GuardianClass.TITAN,GuardianElement.SOLAR);int selected=-1;for(int i=0;i<options.size();i++)if(options.get(i).inventoryHash()==HASH)selected=i;
        if(selected<0)throw new IllegalStateException("Basic Healing selection absent");NativeGrenadeAnimations.select(p,selected);
        l.setDayTime(6000);l.setWeatherParameters(6000,0,false,false);l.getGameRules().getRule(GameRules.RULE_DOMOBSPAWNING).set(false,p.server);
        for(int x=-20;x<=24;x++)for(int z=-20;z<=40;z++){l.setBlock(new BlockPos(x,79,z),Blocks.SMOOTH_STONE.defaultBlockState(),2);for(int y=80;y<=88;y++)l.setBlock(new BlockPos(x,y,z),Blocks.AIR.defaultBlockState(),2);}
        for(var t:l.getEntitiesOfClass(net.minecraft.world.entity.Mob.class,ARENA))if(t.getTags().stream().anyMatch(s->Set.of("healing_fixture","incendiary_fixture","solar_full_fixture","firebolt_fixture","fusion_fixture","thermite_fixture").contains(s)))t.discard();
        var board=l.getScoreboard();var team=board.getPlayerTeam("d2_healing_fixture");if(team==null)team=board.addPlayerTeam("d2_healing_fixture");board.addPlayerToTeam(p.getScoreboardName(),team);
        if(name.equals("cover"))for(int z=0;z<=12;z++)for(int y=80;y<=84;y++)l.setBlock(new BlockPos(2,y,z),Blocks.STONE.defaultBlockState(),2);
        // Keep the hostile boundary target beside the flight axis, so the
        // FP view can inspect the orb rather than the hostile's front face.
        double[][] locations={{.5,4.5},{3.3,3},{-4.5,4.5},{1.4,2}};
        for(int i=0;i<locations.length;i++){var t=(net.minecraft.world.entity.Mob)(i==3?EntityType.HUSK.create(l):EntityType.VILLAGER.create(l));if(t==null)throw new IllegalStateException("Fixture target missing");t.addTag("healing_fixture");t.addTag(i==3?"healing_enemy":"healing_ally");t.setNoAi(true);t.setPersistenceRequired();t.setHealth(8);t.moveTo(locations[i][0],80,locations[i][1],180,0);l.addFreshEntity(t);if(i<3)board.addPlayerToTeam(t.getScoreboardName(),team);}
        p.removeAllEffects();p.teleportTo(l,.5,80,.5,0,name.equals("ally")?0:35);p.setDeltaMovement(Vec3.ZERO);p.setHealth(8);p.getFoodData().setFoodLevel(6);
        GuardianAbilities.sync(p);WATCHES.put(p.getUUID(),new Watch(name));p.sendSystemMessage(Component.literal("[HealingFixture] READY "+name+" "+l.getGameTime()));
    }
    @SubscribeEvent public static void tick(ServerTickEvent.Post e){if(!enabled())return;for(var p:e.getServer().getPlayerList().getPlayers()){
        var w=WATCHES.get(p.getUUID());if(w==null)continue;var action=GuardianActionAuthority.tracking(p,GuardianActionAuthority.Channel.HUNTER_THROW);
        if(action!=null&&w.cast<0){w.cast=action.instance();w.paid=p.getData(ModAttachmentTypes.GRENADE_COOLDOWN.get())>0;}
        var field=NativeHealingGrenadeEvents.diagnosticPacket(w.cast,2);var pickup=NativeHealingGrenadeEvents.diagnosticPacket(w.cast,6);
        if(w.scenario.equals("pickup")&&field!=null&&!w.moved&&p.level().getGameTime()-field.serverTick()>=40){w.moved=true;var q=field.position();p.teleportTo(p.serverLevel(),q.x,80,q.z,0,35);}
        if(pickup!=null&&!w.restoration){var target=p.serverLevel().getEntity(pickup.recipientId());if(!(target instanceof net.minecraft.world.entity.LivingEntity living)||!living.hasEffect(MobEffects.REGENERATION))throw new IllegalStateException("Healing actual pickup omitted restoration");w.restoration=true;}
    }}
    private static void check(ServerPlayer p,long cast){var w=WATCHES.get(p.getUUID());if(w==null||w.cast!=cast||!w.paid)throw new IllegalStateException("Healing check is not a paid cast");
        var field=NativeHealingGrenadeEvents.diagnosticPacket(cast,2);if(field==null)throw new IllegalStateException("Healing never contacted");int count=0;
        for(var t:p.serverLevel().getEntitiesOfClass(net.minecraft.world.entity.LivingEntity.class,ARENA,z->z.getTags().contains("healing_fixture"))){count++;
            boolean expected=t.getTags().contains("healing_ally")&&t.getBoundingBox().distanceToSqr(field.position())<=9&&MeleeCombat.visible(p,field.position().add(field.normal().scale(.1)),t.getBoundingBox().getCenter());
            Destiny2Mod.LOGGER.info("[HealingBoundaryDiagnostic] cast={} ally={} expectedCure={} point={} health={}",cast,t.getTags().contains("healing_ally"),expected,t.position(),t.getHealth());
            if((t.getHealth()>8)!=expected||t.getHealth()<8)throw new IllegalStateException("Healing cure/cover/enemy boundary differs");
        }
        boolean expectedPickup=w.scenario.equals("pickup")||w.scenario.equals("ally");if(count!=4||w.restoration!=expectedPickup)throw new IllegalStateException("Healing pickup or target membership differs");
        boolean interrupt=w.scenario.equals("cancel")||w.scenario.equals("death");if(NativeHealingGrenadeEvents.diagnosticPacket(cast,interrupt?4:5)==null)throw new IllegalStateException("Healing terminal callback absent");
        if(p.serverLevel().getEntitiesOfClass(GuardianSkillProjectileEntity.class,ARENA,g->g.getOwner()==p&&g.inventoryHash()==HASH&&g.castIdentity()==cast).size()!=0)throw new IllegalStateException("Healing actual entity remained");
        p.sendSystemMessage(Component.literal("[HealingFixture] CHECK "+cast+" PASS"));
    }
    private HealingGrenadeFullFixture(){}
}
