package com.atlanticpho.destiny2mod.gametest;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.atlanticpho.destiny2mod.enemy.fallen.*;
import net.minecraft.client.*;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import java.util.*;

/** Opt-in disposable test world. Not included in the production jar. */
@EventBusSubscriber(modid=Destiny2Mod.MODID,value=Dist.CLIENT)
public final class FallenClientSmoke {
    private static boolean prepared;private static volatile boolean ready;private static int ticks,startup;private static volatile UUID actor;
    private static final List<FallenVariant> VARIANTS=new ArrayList<>(FallenVariant.ALL.values());
    private static final Set<String> landingSeen=new HashSet<>(),landingFinished=new HashSet<>();
    private static int landingFrames;
    private static final Set<String> combatSeen=new HashSet<>(),gaitSeen=new HashSet<>(),flinchSeen=new HashSet<>();
    private static int gripShotFrames,gripReturnFrames;private static boolean gripWasShooting,gripReturned;
    @SubscribeEvent public static void tick(ClientTickEvent.Post event){
        if(!Boolean.getBoolean("destiny2mod.fallenClientSmoke"))return;var mc=Minecraft.getInstance();mc.noRender=false;mc.options.pauseOnLostFocus=false;
        if(mc.screen instanceof net.minecraft.client.gui.screens.AccessibilityOnboardingScreen){mc.screen.onClose();return;}
        if(mc.player==null||mc.level==null||mc.getSingleplayerServer()==null){if(++startup>2400){Destiny2Mod.LOGGER.error("[FallenSmoke] startup timeout");mc.stop();}return;}
        mc.options.hideGui=true;if(mc.screen!=null)mc.setScreen(null);
        if(!prepared){
            prepared=true;mc.options.renderDistance().set(6);mc.options.framerateLimit().set(60);mc.options.fov().set(60);mc.options.tutorialStep=net.minecraft.client.tutorial.TutorialSteps.NONE;mc.getTutorial().setStep(net.minecraft.client.tutorial.TutorialSteps.NONE);
            UUID playerId=mc.player.getUUID();mc.getSingleplayerServer().execute(()->{
                var player=mc.getSingleplayerServer().getPlayerList().getPlayer(playerId);var level=player.serverLevel();level.setDayTime(6000);level.setWeatherParameters(6000,0,false,false);
                var old=new ArrayList<net.minecraft.world.entity.Entity>();for(var e:level.getAllEntities())if(!(e instanceof ServerPlayer))old.add(e);old.forEach(net.minecraft.world.entity.Entity::discard);
                for(int x=-35;x<=35;x++)for(int z=-35;z<=35;z++){level.setBlock(new BlockPos(x,79,z),Blocks.SMOOTH_STONE.defaultBlockState(),2);for(int y=80;y<=108;y++)if(!level.getBlockState(new BlockPos(x,y,z)).isAir())level.setBlock(new BlockPos(x,y,z),Blocks.AIR.defaultBlockState(),2);}
                player.setGameMode(GameType.SPECTATOR);player.setData(com.atlanticpho.destiny2mod.light.ModAttachmentTypes.CLASS_CHOSEN.get(),true);camera(player,new Vec3(6,84,9),new Vec3(0,82,0));ready=true;
            });return;
        }
        if(!ready)return;ticks++;
        if(Boolean.getBoolean("destiny2mod.fallenGripSmoke")){grip(mc);return;}
        if(Boolean.getBoolean("destiny2mod.fallenCombatSmoke")){combat(mc);return;}
        if(Boolean.getBoolean("destiny2mod.fallenLandingSmoke")){landing(mc);return;}
        if(Boolean.getBoolean("destiny2mod.fallenDetailSmoke")){detail(mc);return;}
        int index=(ticks-1)/40;
        if(index<VARIANTS.size()&&(ticks-1)%40==0){
            var v=VARIANTS.get(index);var id=mc.player.getUUID();mc.getSingleplayerServer().execute(()->{
                var player=mc.getSingleplayerServer().getPlayerList().getPlayer(id);var level=player.serverLevel();if(actor!=null&&level.getEntity(actor)!=null)level.getEntity(actor).discard();
                var unit=FallenRegistry.type(v.species()).get().create(level);unit.moveTo(0,80,0,0,0);unit.setVariant(v);unit.setNoAi(true);unit.setPersistenceRequired();level.addFreshEntity(unit);actor=unit.getUUID();
                camera(player,new Vec3(5,83.5,8),new Vec3(0,v.species().equals("captain")?82.3:81.7,0));Destiny2Mod.LOGGER.info("[FallenSmoke] variant {}",v.id());
            });
        }
        if(index<VARIANTS.size()&&(ticks-1)%40==30)capture(mc,"variant-"+VARIANTS.get(index).id());
        if(ticks==890){var id=mc.player.getUUID();mc.getSingleplayerServer().execute(()->{
            var p=mc.getSingleplayerServer().getPlayerList().getPlayer(id);var level=p.serverLevel();if(actor!=null&&level.getEntity(actor)!=null)level.getEntity(actor).discard();
            var c=FallenRegistry.type("captain").get().create(level);c.setVariant(FallenVariant.defaultFor("captain"));c.moveTo(0,80,0,0,0);c.setNoAi(true);level.addFreshEntity(c);actor=c.getUUID();camera(p,new Vec3(0,84,-7),new Vec3(0,83,0));
        });}
        if(ticks==920)capture(mc,"captain-back");
        if(ticks==940){var id=mc.player.getUUID();mc.getSingleplayerServer().execute(()->{
            var p=mc.getSingleplayerServer().getPlayerList().getPlayer(id);var level=p.serverLevel();if(actor!=null&&level.getEntity(actor)!=null)level.getEntity(actor).discard();
            int ground=FallenDeployment.deploy(level,FallenVariant.defaultFor("wretch"),new Vec3(-6,80,0),0,3,FallenDeployment.Mode.GROUND);
            int ship=FallenDeployment.deploy(level,FallenVariant.defaultFor("dreg"),new Vec3(6,80,0),0,3,FallenDeployment.Mode.SHIP);
            camera(p,new Vec3(21,92,23),new Vec3(0,86,0));Destiny2Mod.LOGGER.info("[FallenSmoke] deployment ground={} ship={}",ground,ship);
        });}
        if(ticks==960||ticks==1020||ticks==1100||ticks==1190)capture(mc,"delivery-"+ticks);
        if(ticks==1210){
            long units=java.util.stream.StreamSupport.stream(mc.level.entitiesForRendering().spliterator(),false).filter(e->e instanceof FallenInfantryEntity).count();
            Destiny2Mod.LOGGER.info("[FallenSmoke] deployment variants={} deployedClientEntities={}",VARIANTS.size(),units);
            var id=mc.player.getUUID();mc.getSingleplayerServer().execute(()->{
                var player=mc.getSingleplayerServer().getPlayerList().getPlayer(id);var level=player.serverLevel();
                var old=new ArrayList<net.minecraft.world.entity.Entity>();for(var e:level.getAllEntities())if(e instanceof FallenInfantryEntity)old.add(e);old.forEach(net.minecraft.world.entity.Entity::discard);
                int i=0;for(String key:List.of("captain_80a6dfdc","dreg_80a6db7c","wretch_80a6dced")){
                    var v=FallenVariant.ALL.get(key);var u=FallenRegistry.type(v.species()).get().create(level);u.setVariant(v);u.moveTo((i-1)*12,80,0,0,0);u.setPersistenceRequired();level.addFreshEntity(u);
                    var target=net.minecraft.world.entity.EntityType.IRON_GOLEM.create(level);target.setNoAi(true);target.moveTo((i-1)*12,80,v.melee()?2.5:12,0,0);target.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH).setBaseValue(1000);target.setHealth(1000);target.setCustomName(net.minecraft.network.chat.Component.literal("test_"+key));level.addFreshEntity(target);u.setTarget(target);i++;
                }
                camera(player,new Vec3(-6,85,9),new Vec3(-12,82,2));
            });
        }
        if(ticks==1240||ticks==1270||ticks==1320)capture(mc,"combat-"+ticks);
        if(ticks==1380){var id=mc.player.getUUID();mc.getSingleplayerServer().execute(()->camera(mc.getSingleplayerServer().getPlayerList().getPlayer(id),new Vec3(5,85,18),new Vec3(0,82,6)));}
        if(ticks==1430)capture(mc,"combat-ranged");
        if(ticks==1480){var id=mc.player.getUUID();mc.getSingleplayerServer().execute(()->{
            var level=mc.getSingleplayerServer().getPlayerList().getPlayer(id).serverLevel();int damaged=0;
            for(var e:level.getAllEntities())if(e instanceof net.minecraft.world.entity.animal.IronGolem target&&target.hasCustomName()){
                Destiny2Mod.LOGGER.info("[FallenSmoke] combat target={} hp={}",target.getName().getString(),target.getHealth());if(target.getHealth()<1000)damaged++;
            }
            Destiny2Mod.LOGGER.info("[FallenSmoke] COMPLETE variants={} damagedTargets={}",VARIANTS.size(),damaged);
            if(damaged<3)Destiny2Mod.LOGGER.error("[FallenSmoke] COMBAT COVERAGE FAILED");
        });}
        if(ticks==1500)mc.stop();
    }
    private static void capture(Minecraft mc,String name){Screenshot.grab(mc.gameDirectory,"fallen-"+name+".png",mc.getMainRenderTarget(),message->Destiny2Mod.LOGGER.info("[FallenSmoke] screenshot {}",name));}
    private static void grip(Minecraft mc) {
        var keys=List.of("dreg_80a6d81f","dreg_80a6db7c","captain_80a6d809");
        int index=(ticks-1)/110,frame=(ticks-1)%110;
        if(index>=keys.size()){Destiny2Mod.LOGGER.info("[FallenSmoke] GRIP TRANSITIONS COMPLETE cases=3");mc.stop();return;}
        String key=keys.get(index);
        if(frame==0){
            gripShotFrames=gripReturnFrames=0;gripWasShooting=gripReturned=false;
            var id=mc.player.getUUID();mc.getSingleplayerServer().execute(()->{
                var player=mc.getSingleplayerServer().getPlayerList().getPlayer(id);var level=player.serverLevel();
                var old=new ArrayList<net.minecraft.world.entity.Entity>();for(var e:level.getAllEntities())if(!(e instanceof ServerPlayer))old.add(e);old.forEach(net.minecraft.world.entity.Entity::discard);
                var v=FallenVariant.ALL.get(key);var u=FallenRegistry.type(v.species()).get().create(level);u.setVariant(v);u.moveTo(0,80,0,0,0);u.setNoAi(true);u.setPersistenceRequired();level.addFreshEntity(u);actor=u.getUUID();
                double height=v.species().equals("captain")?2.7:1.6;
                camera(player,new Vec3(1.3,80+height+.35,2.8),new Vec3(-.12,80+height,.65));
            });
        }
        if(frame==15)capture(mc,"grip-"+key+"-idle");
        if(frame==20){var id=mc.player.getUUID();mc.getSingleplayerServer().execute(()->{
            var level=mc.getSingleplayerServer().getPlayerList().getPlayer(id).serverLevel();
            if(level.getEntity(actor) instanceof FallenInfantryEntity u){
                var target=net.minecraft.world.entity.EntityType.IRON_GOLEM.create(level);target.setNoAi(true);target.moveTo(0,80,10,0,0);level.addFreshEntity(target);u.setNoAi(false);u.setTarget(target);
            }
        });}
        for(var e:mc.level.entitiesForRendering())if(e instanceof FallenInfantryEntity u&&u.getUUID().equals(actor)) {
            if(u.combatAction()==2){
                gripWasShooting=true;
                if(gripShotFrames<6)capture(mc,"grip-"+key+"-enter-"+gripShotFrames++);
            } else if(gripWasShooting&&!gripReturned&&u.combatAction()==0)gripReturned=true;
            if(gripReturned&&gripReturnFrames<8)capture(mc,"grip-"+key+"-return-"+gripReturnFrames++);
        }
    }
    private static void combat(Minecraft mc) {
        int index=(ticks-1)/130,frame=(ticks-1)%130;
        if(index>=VARIANTS.size()) {
            Destiny2Mod.LOGGER.info("[FallenSmoke] NATIVE COMBAT COMPLETE variants={} attacks={} gaits={} flinches={}",VARIANTS.size(),combatSeen.size(),gaitSeen.size(),flinchSeen.size());
            if(combatSeen.size()!=22||flinchSeen.size()!=22)Destiny2Mod.LOGGER.error("[FallenSmoke] NATIVE COMBAT COVERAGE FAILED");
            mc.stop();return;
        }
        var variant=VARIANTS.get(index);
        if(frame==0){var id=mc.player.getUUID();mc.getSingleplayerServer().execute(()->{
            var player=mc.getSingleplayerServer().getPlayerList().getPlayer(id);var level=player.serverLevel();
            var old=new ArrayList<net.minecraft.world.entity.Entity>();for(var e:level.getAllEntities())if(!(e instanceof ServerPlayer))old.add(e);old.forEach(net.minecraft.world.entity.Entity::discard);
            var u=FallenRegistry.type(variant.species()).get().create(level);u.setVariant(variant);u.moveTo(0,80,0,0,0);u.setPersistenceRequired();level.addFreshEntity(u);actor=u.getUUID();
            var target=net.minecraft.world.entity.EntityType.IRON_GOLEM.create(level);target.setNoAi(true);target.moveTo(0,80,variant.melee()?6:12,0,0);target.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH).setBaseValue(1000);target.setHealth(1000);level.addFreshEntity(target);u.setTarget(target);
            camera(player,new Vec3(5,83.4,7),new Vec3(0,variant.species().equals("captain")?82.3:81.5,2));
        });}
        if(frame==95){var id=mc.player.getUUID();mc.getSingleplayerServer().execute(()->{
            var level=mc.getSingleplayerServer().getPlayerList().getPlayer(id).serverLevel();
            if(level.getEntity(actor) instanceof FallenInfantryEntity u&&u.getTarget()!=null)u.hurt(level.damageSources().mobAttack(u.getTarget()),1);
        });}
        for(var e:mc.level.entitiesForRendering())if(e instanceof FallenInfantryEntity u&&u.getUUID().equals(actor)) {
            if(u.poseClip().contains(".move_")&&gaitSeen.add(variant.id()))capture(mc,"native-gait-"+variant.id());
            if(u.combatAction()==(variant.melee()?1:2)&&u.poseSeconds(0)>.16&&combatSeen.add(variant.id())) {
                capture(mc,"native-action-"+variant.id());Destiny2Mod.LOGGER.info("[FallenSmoke] native action {} {}",variant.id(),u.poseClip());
            }
            if(u.combatAction()==3&&u.poseSeconds(0)>.16&&flinchSeen.add(variant.id()))capture(mc,"native-flinch-"+variant.id());
        }
    }
    private static void landing(Minecraft mc){
        var variants=VARIANTS.stream().filter(v->FallenAssets.variant(v).roles().containsKey("airborne_land_high")).toList();
        int index=(ticks-1)/60;
        if(index>=variants.size()){
            Destiny2Mod.LOGGER.info("[FallenSmoke] LANDING COMPLETE mapped={} played={} finished={}",variants.size(),landingSeen.size(),landingFinished.size());
            if(landingSeen.size()!=18||landingFinished.size()!=18)Destiny2Mod.LOGGER.error("[FallenSmoke] LANDING COVERAGE FAILED");
            mc.stop();return;
        }
        if((ticks-1)%60==0){
            landingFrames=0;var v=variants.get(index);var id=mc.player.getUUID();
            mc.getSingleplayerServer().execute(()->{
                var p=mc.getSingleplayerServer().getPlayerList().getPlayer(id);var level=p.serverLevel();
                if(actor!=null&&level.getEntity(actor)!=null)level.getEntity(actor).discard();
                var u=FallenRegistry.type(v.species()).get().create(level);u.setVariant(v);u.moveTo(0,81.5,0,0,0);u.setPersistenceRequired();
                u.beginDelivery(UUID.randomUUID(),1);level.addFreshEntity(u);actor=u.getUUID();
                camera(p,new Vec3(4,83.2,5),new Vec3(0,v.species().equals("captain")?81.9:81.2,0));
            });
        }
        // Let entity tracking and the first model/texture load complete while
        // mounted, so a short native landing cannot end before it is visible.
        if((ticks-1)%60==25){var id=mc.player.getUUID();mc.getSingleplayerServer().execute(()->{
            var level=mc.getSingleplayerServer().getPlayerList().getPlayer(id).serverLevel();
            if(level.getEntity(actor) instanceof FallenInfantryEntity u)u.releaseDelivery();
        });}
        for(var e:mc.level.entitiesForRendering())if(e instanceof FallenInfantryEntity u&&u.getUUID().equals(actor)){
            if(u.deliveryPhase()==4){
                if(landingSeen.add(u.variant().id()))Destiny2Mod.LOGGER.info("[FallenSmoke] landing {} clip={}",u.variant().id(),u.poseClip());
                if(++landingFrames==4)capture(mc,"native-landing-"+u.variant().id());
            }else if(u.deliveryPhase()==0&&landingSeen.contains(u.variant().id()))landingFinished.add(u.variant().id());
        }
    }
    private static void detail(Minecraft mc){
        if(ticks==1){var id=mc.player.getUUID();mc.getSingleplayerServer().execute(()->{
            var p=mc.getSingleplayerServer().getPlayerList().getPlayer(id);var level=p.serverLevel();var u=FallenRegistry.type("captain").get().create(level);u.setVariant(FallenVariant.defaultFor("captain"));u.moveTo(0,80,0,0,0);u.setNoAi(true);level.addFreshEntity(u);actor=u.getUUID();camera(p,new Vec3(0,82.8,3.8),new Vec3(0,82.8,0));
        });}
        if(ticks==40)capture(mc,"detail-captain-chest");
        if(ticks==50){var id=mc.player.getUUID();mc.getSingleplayerServer().execute(()->camera(mc.getSingleplayerServer().getPlayerList().getPlayer(id),new Vec3(0,83.2,-3.2),new Vec3(0,83.0,0)));}
        if(ticks==80)capture(mc,"detail-captain-fur");
        if(ticks==90){var id=mc.player.getUUID();mc.getSingleplayerServer().execute(()->{
            var p=mc.getSingleplayerServer().getPlayerList().getPlayer(id);var level=p.serverLevel();if(actor!=null&&level.getEntity(actor)!=null)level.getEntity(actor).discard();
            var count=FallenDeployment.deploy(level,FallenVariant.defaultFor("wretch"),new Vec3(0,80,0),0,3,FallenDeployment.Mode.GROUND);camera(p,new Vec3(4,82,6),new Vec3(0,81.5,0));Destiny2Mod.LOGGER.info("[FallenSmoke] final ground deploy={}",count);
        });}
        if(ticks==110)capture(mc,"detail-portal");
        if(ticks==160){var id=mc.player.getUUID();mc.getSingleplayerServer().execute(()->{
            var p=mc.getSingleplayerServer().getPlayerList().getPlayer(id);var level=p.serverLevel();var u=FallenRegistry.type("captain").get().create(level);u.setVariant(FallenVariant.ALL.get("captain_80a6dfdc"));u.moveTo(12,80,0,0,0);level.addFreshEntity(u);
            var t=net.minecraft.world.entity.EntityType.IRON_GOLEM.create(level);t.setNoAi(true);t.moveTo(12,80,2.5,0,0);level.addFreshEntity(t);u.setTarget(t);camera(p,new Vec3(16,83.3,5),new Vec3(12,82,1));
        });}
        if(ticks==179||ticks==194||ticks==209)capture(mc,"detail-native-attack-"+ticks);
        if(ticks==230){var id=mc.player.getUUID();mc.getSingleplayerServer().execute(()->{
            var p=mc.getSingleplayerServer().getPlayerList().getPlayer(id);var level=p.serverLevel();
            int n=FallenDeployment.deploy(level,FallenVariant.defaultFor("captain"),new Vec3(-12,80,0),0,3,FallenDeployment.Mode.SHIP);
            camera(p,new Vec3(6,97,24),new Vec3(-12,89,0));Destiny2Mod.LOGGER.info("[FallenSmoke] measured mount ship={}",n);
        });}
        if(ticks==305||ticks==355)capture(mc,"detail-ship-"+ticks);
        if(ticks==410){Destiny2Mod.LOGGER.info("[FallenSmoke] DETAIL COMPLETE");mc.stop();}
    }
    private static void camera(ServerPlayer player,Vec3 from,Vec3 to){Vec3 d=to.subtract(from);player.teleportTo(player.serverLevel(),from.x,from.y-player.getEyeHeight(),from.z,(float)Math.toDegrees(Math.atan2(-d.x,d.z)),(float)-Math.toDegrees(Math.atan2(d.y,Math.hypot(d.x,d.z))));}
}
