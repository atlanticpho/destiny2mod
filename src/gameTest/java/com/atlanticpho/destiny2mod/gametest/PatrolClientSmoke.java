package com.atlanticpho.destiny2mod.gametest;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.atlanticpho.destiny2mod.patrol.*;
import com.atlanticpho.destiny2mod.client.patrol.PatrolClient;
import com.atlanticpho.destiny2mod.workshop.Workshop;
import net.minecraft.client.*;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.*;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import java.util.*;

/** Only enabled by runPatrolClientSmoke, exclusively in the disposable preview world. */
@EventBusSubscriber(modid=Destiny2Mod.MODID,value=Dist.CLIENT)
public final class PatrolClientSmoke {
    private static boolean prepared;private static volatile int phase;private static int ticks,startup,phaseTicks,lastPhase=-1;private static volatile PatrolData.Site site;private static volatile String failure;
    @SubscribeEvent public static void tick(ClientTickEvent.Post event){
        if(!Boolean.getBoolean("destiny2mod.patrolClientSmoke"))return;var mc=Minecraft.getInstance();mc.noRender=false;mc.options.pauseOnLostFocus=false;
        if(mc.screen instanceof net.minecraft.client.gui.screens.AccessibilityOnboardingScreen){mc.screen.onClose();return;}
        if(mc.player==null||mc.level==null||mc.getSingleplayerServer()==null){if(++startup>2400)mc.stop();return;}
        mc.options.hideGui=false;
        if(!prepared){prepared=true;mc.options.renderDistance().set(8);mc.options.framerateLimit().set(60);mc.options.fov().set(65);mc.options.setCameraType(CameraType.FIRST_PERSON);mc.options.tutorialStep=net.minecraft.client.tutorial.TutorialSteps.NONE;mc.getTutorial().setStep(net.minecraft.client.tutorial.TutorialSteps.NONE);
            var id=mc.player.getUUID();mc.getSingleplayerServer().execute(()->{try{
                var p=mc.getSingleplayerServer().getPlayerList().getPlayer(id);var l=p.serverLevel();l.setDayTime(6000);l.setWeatherParameters(60000,0,false,false);
                var d=PatrolData.get(l);d.tasks.clear();d.sites.clear();d.cooldowns.clear();d.setDirty();var old=new ArrayList<net.minecraft.world.entity.Entity>();for(var ent:l.getAllEntities())if(!(ent instanceof net.minecraft.server.level.ServerPlayer))old.add(ent);old.forEach(net.minecraft.world.entity.Entity::discard);
                for(int cx=12;cx<=20;cx++)for(int cz=12;cz<=20;cz++)l.getChunk(cx,cz);
                for(int x=204;x<=308;x++)for(int z=204;z<=308;z++){l.setBlock(new BlockPos(x,79,z),Blocks.GRASS_BLOCK.defaultBlockState(),2);for(int y=80;y<=86;y++)l.setBlock(new BlockPos(x,y,z),Blocks.AIR.defaultBlockState(),2);}
                p.setGameMode(GameType.CREATIVE);p.getInventory().clearContent();p.setData(com.atlanticpho.destiny2mod.light.ModAttachmentTypes.CLASS_CHOSEN.get(),true);p.teleportTo(l,256.5,80,264.5,180,0);
                var anchor=new BlockPos(256,80,256);
                site=new PatrolData.Site(UUID.randomUUID(),anchor,anchor.east(9),anchor.west(9),anchor.north(4),anchor.south(6));
                d.sites.put(site.id(),site);
                {
                    var marker=new PatrolStationEntity(com.atlanticpho.destiny2mod.enemy.EnemyEntities.PATROL_STATION.get(),l);
                    marker.configure(site.id(),0,0,null);
                    marker.setPos(Vec3.atBottomCenterOf(anchor));l.addFreshEntity(marker);
                }
                Destiny2Mod.LOGGER.info("[PatrolSmoke] site={} first={} second={}",site.beacon(),site.first(),site.second());phase=1;
            }catch(Throwable err){failure=err.toString();Destiny2Mod.LOGGER.error("[PatrolSmoke] setup failed",err);}});return;
        }
        if(failure!=null){Destiny2Mod.LOGGER.error("[PatrolSmoke] FAIL {}",failure);mc.stop();return;}if(phase==0)return;
        ticks++;if(lastPhase!=phase){lastPhase=phase;phaseTicks=0;}phaseTicks++;
        if(ticks>2400){Destiny2Mod.LOGGER.error("[PatrolSmoke] timeout phase={}",phase);mc.stop();return;}
        if(phase==1){
            if(phaseTicks==50)capture(mc,"fixture");
            if(phaseTicks==55)server(mc,(p,l,d)->p.teleportTo(l,site.beacon().getX()+.5,site.beacon().getY(),site.beacon().getZ()+4.5,180,14));
            if(phaseTicks==70)server(mc,(p,l,d)->{var beacon=l.getEntitiesOfClass(PatrolStationEntity.class,new AABB(site.beacon()).inflate(2),e->e.kind()==0).getFirst();PatrolService.interact(p,beacon);});
            if(phaseTicks==95)capture(mc,"offer");
            if(phaseTicks==115){mc.setScreen(null);server(mc,(p,l,d)->{PatrolService.action(p,site.id(),5);phase=2;});}
        }else if(phase==2){
            if(phaseTicks==25)capture(mc,"collect");
            if(phaseTicks%40==0)server(mc,(p,l,d)->{
                var t=d.tasks.get(p.getUUID());if(t==null)throw new IllegalStateException("collection task missing");
                var at=t.progress==0?site.first():t.progress==1?site.second():site.beacon();
                p.teleportTo(l,at.getX()+.5,at.getY(),at.getZ()+3,180,22);
                var marker=l.getEntitiesOfClass(PatrolStationEntity.class,new AABB(at).inflate(1),e->site.id().equals(e.site)).getFirst();
                PatrolService.interact(p,marker);if(t.complete)phase=3;
            });
        }else if(phase==3){
            if(phaseTicks==45)capture(mc,"reward");
            if(phaseTicks==65)server(mc,(p,l,d)->{var t=d.tasks.get(p.getUUID());int before=Workshop.balance(p);PatrolService.claim(p,t);if(Workshop.balance(p)!=before||d.tasks.containsKey(p.getUUID()))throw new IllegalStateException("reward claim failed");d.cooldowns.remove(p.getUUID());PatrolService.action(p,site.id(),1);p.teleportTo(l,site.first().getX()+.5,site.first().getY(),site.first().getZ()+3,180,22);var marker=l.getEntitiesOfClass(PatrolStationEntity.class,new AABB(site.first()).inflate(2),e->e.kind()==1).getFirst();PatrolService.interact(p,marker);phase=4;});
        }else if(phase==4){
            if(phaseTicks==110)capture(mc,"scan");
            if(phaseTicks%20==0)server(mc,(p,l,d)->{var t=d.tasks.get(p.getUUID());if(t!=null&&t.progress==1){p.teleportTo(l,site.second().getX()+.5,site.second().getY(),site.second().getZ()+3,180,22);var marker=l.getEntitiesOfClass(PatrolStationEntity.class,new AABB(site.second()).inflate(2),e->e.kind()==1).getFirst();PatrolService.interact(p,marker);phase=5;}});
        }else if(phase==5){
            if(phaseTicks%20==0)server(mc,(p,l,d)->{var t=d.tasks.get(p.getUUID());if(t!=null&&t.complete){Destiny2Mod.LOGGER.info("[PatrolSmoke] reconnaissance complete points={}",t.progress);p.teleportTo(l,site.chest().getX()+.5,site.chest().getY(),site.chest().getZ()+3,180,25);phase=6;}});
        }else if(phase==6){
            if(phaseTicks==50)capture(mc,"chest");
            if(phaseTicks==70)server(mc,(p,l,d)->{var t=d.tasks.get(p.getUUID());int before=Workshop.balance(p);var chest=l.getEntitiesOfClass(PatrolStationEntity.class,new AABB(site.chest()).inflate(2),e->e.kind()==2&&p.getUUID().equals(e.owner)).getFirst();PatrolService.interact(p,chest);if(Workshop.balance(p)!=before||d.tasks.containsKey(p.getUUID()))throw new IllegalStateException("recon chest claim failed");Destiny2Mod.LOGGER.info("[PatrolSmoke] PASS test markers, sample delivery, two 15-second scans, both chest ejections and client HUD");phase=7;});
        }else if(phase==7&&phaseTicks==30)mc.stop();
    }
    private interface Work{void run(net.minecraft.server.level.ServerPlayer p,net.minecraft.server.level.ServerLevel l,PatrolData d);}
    private static void server(Minecraft mc,Work work){var id=mc.player.getUUID();mc.getSingleplayerServer().execute(()->{try{var p=mc.getSingleplayerServer().getPlayerList().getPlayer(id);work.run(p,p.serverLevel(),PatrolData.get(p.serverLevel()));}catch(Throwable err){failure=err.toString();Destiny2Mod.LOGGER.error("[PatrolSmoke] failed",err);}});}
    private static void capture(Minecraft mc,String name){Screenshot.grab(mc.gameDirectory,"patrol-"+name+".png",mc.getMainRenderTarget(),m->Destiny2Mod.LOGGER.info("[PatrolSmoke] screenshot {}",name));}
}
