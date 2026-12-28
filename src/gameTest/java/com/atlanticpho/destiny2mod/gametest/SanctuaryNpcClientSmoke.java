package com.atlanticpho.destiny2mod.gametest;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.atlanticpho.destiny2mod.sanctuary.*;
import com.atlanticpho.destiny2mod.client.sanctuary.SanctuaryNpcRenderer;
import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;

/** Disposable copied world, opt-in only, excluded from the release JAR. */
@EventBusSubscriber(modid=Destiny2Mod.MODID,value=Dist.CLIENT)
public final class SanctuaryNpcClientSmoke {
    private static boolean prepared;
    private static volatile boolean ready;
    private static volatile UUID actor;
    private static int startup,characterIndex,characterFrame;
    private static final Set<String> seen=new HashSet<>(),moving=new HashSet<>();
    private static final Map<String,double[]> previous=new HashMap<>();
    @SubscribeEvent public static void tick(ClientTickEvent.Post event) {
        if(!Boolean.getBoolean("destiny2mod.npcSmoke"))return;
        var mc=Minecraft.getInstance();mc.noRender=false;mc.options.pauseOnLostFocus=false;
        if(mc.screen instanceof net.minecraft.client.gui.screens.AccessibilityOnboardingScreen){mc.screen.onClose();return;}
        if(mc.level==null||mc.player==null||mc.getSingleplayerServer()==null){if(++startup>2400){Destiny2Mod.LOGGER.error("[NpcSmoke] startup timeout");mc.stop();}return;}
        mc.options.hideGui=true;if(mc.screen!=null)mc.setScreen(null);
        if(!prepared) {
            prepared=true;mc.options.renderDistance().set(4);mc.options.framerateLimit().set(60);mc.options.fov().set(50);
            var playerId=mc.player.getUUID();mc.getSingleplayerServer().execute(()->{
                var player=mc.getSingleplayerServer().getPlayerList().getPlayer(playerId);var level=player.serverLevel();
                level.setDayTime(6000);level.setWeatherParameters(6000,0,false,false);
                var old=new ArrayList<net.minecraft.world.entity.Entity>();for(var e:level.getAllEntities())if(!(e instanceof ServerPlayer))old.add(e);old.forEach(net.minecraft.world.entity.Entity::discard);
                for(int x=-12;x<=12;x++)for(int z=-12;z<=12;z++){level.setBlock(new BlockPos(x,79,z),Blocks.SMOOTH_STONE.defaultBlockState(),2);for(int y=80;y<88;y++)level.setBlock(new BlockPos(x,y,z),Blocks.AIR.defaultBlockState(),2);}
                player.setGameMode(GameType.SPECTATOR);player.setData(com.atlanticpho.destiny2mod.light.ModAttachmentTypes.CLASS_CHOSEN.get(),true);
                camera(player,new Vec3(3,82.3,5),new Vec3(0,81,0));ready=true;
            });return;
        }
        if(!ready)return;
        int index=characterIndex,frame=characterFrame++;
        if(index>=SanctuaryNpcRegistry.IDS.size()) {
            Destiny2Mod.LOGGER.info("[NpcSmoke] COMPLETE rendered={} animated={} expected=16",seen.size(),moving.size());
            if(seen.size()!=16||moving.size()!=16)Destiny2Mod.LOGGER.error("[NpcSmoke] COVERAGE FAILED");
            mc.stop();return;
        }
        String id=SanctuaryNpcRegistry.IDS.get(index);
        // Observe at least two full source cycles, including Shaxx's 9 s loop.
        if(characterFrame >= (id.equals("shaxx") ? 400 : 160)) {
            characterFrame=0;characterIndex++;
        }
        if(frame==0) {
            var playerId=mc.player.getUUID();mc.getSingleplayerServer().execute(()->{
                var player=mc.getSingleplayerServer().getPlayerList().getPlayer(playerId);var level=player.serverLevel();
                if(actor!=null&&level.getEntity(actor)!=null)level.getEntity(actor).discard();
                var npc=SanctuaryNpcRegistry.TYPES.get(id).get().create(level);npc.moveTo(0,80,0,0,0);level.addFreshEntity(npc);actor=npc.getUUID();
                camera(player,new Vec3(2.8,82.1,5),new Vec3(0,81,0));Destiny2Mod.LOGGER.info("[NpcSmoke] character {}",id);
            });
        }
        for(var e:mc.level.entitiesForRendering())if(e instanceof SanctuaryNpcEntity npc&&e.getUUID().equals(actor)) {
            if(mc.getEntityRenderDispatcher().getRenderer(npc) instanceof SanctuaryNpcRenderer renderer) {
                var bone=renderer.getGeoModel().getAnimationProcessor().getBone("body");
                if(bone!=null) {
                    seen.add(id);double[] now={bone.getRotX(),bone.getRotY(),bone.getRotZ()};
                    var before=previous.putIfAbsent(id,now);
                    if(before!=null&&Math.abs(now[0]-before[0])+Math.abs(now[1]-before[1])+Math.abs(now[2]-before[2])>.001)moving.add(id);
                }
            }
        }
        if(frame==35||frame==100||frame==145)Screenshot.grab(mc.gameDirectory,"npc-"+id+"-"+frame+".png",mc.getMainRenderTarget(),m->{});
        if(frame==70||frame==115) {
            var playerId=mc.player.getUUID();var from=frame==70?new Vec3(-5,81.5,0):new Vec3(2.8,82.1,-5);
            mc.getSingleplayerServer().execute(()->camera(mc.getSingleplayerServer().getPlayerList().getPlayer(playerId),from,new Vec3(0,81,0)));
        }
    }
    private static void camera(ServerPlayer player,Vec3 from,Vec3 to) {
        var d=to.subtract(from);player.teleportTo(player.serverLevel(),from.x,from.y-player.getEyeHeight(),from.z,(float)Math.toDegrees(Math.atan2(-d.x,d.z)),(float)-Math.toDegrees(Math.atan2(d.y,Math.hypot(d.x,d.z))));
    }
}
