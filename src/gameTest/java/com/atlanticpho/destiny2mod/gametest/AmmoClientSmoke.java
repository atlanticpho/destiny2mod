package com.atlanticpho.destiny2mod.gametest;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.atlanticpho.destiny2mod.component.*;
import com.atlanticpho.destiny2mod.entity.AmmoPickupEntity;
import com.atlanticpho.destiny2mod.item.AmmoEconomy;
import com.atlanticpho.destiny2mod.registry.ModRegistry;
import net.minecraft.client.*;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;

/** Opt-in, existing disposable Fallen preview world only; excluded from production jar. */
@EventBusSubscriber(modid=Destiny2Mod.MODID,value=Dist.CLIENT)
public final class AmmoClientSmoke {
    private static boolean prepared;private static volatile boolean ready;private static int ticks,startup;
    @SubscribeEvent public static void tick(ClientTickEvent.Post event){
        if(!Boolean.getBoolean("destiny2mod.ammoClientSmoke"))return;
        var mc=Minecraft.getInstance();mc.noRender=false;mc.options.pauseOnLostFocus=false;
        if(mc.screen instanceof net.minecraft.client.gui.screens.AccessibilityOnboardingScreen){mc.screen.onClose();return;}
        if(mc.player==null||mc.level==null||mc.getSingleplayerServer()==null){if(++startup>2400){Destiny2Mod.LOGGER.error("[AmmoSmoke] startup timeout");mc.stop();}return;}
        mc.options.hideGui=false;if(mc.screen!=null)mc.setScreen(null);
        if(!prepared){
            prepared=true;mc.options.renderDistance().set(6);mc.options.framerateLimit().set(60);mc.options.fov().set(65);mc.options.setCameraType(CameraType.FIRST_PERSON);
            mc.options.tutorialStep=net.minecraft.client.tutorial.TutorialSteps.NONE;mc.getTutorial().setStep(net.minecraft.client.tutorial.TutorialSteps.NONE);
            var id=mc.player.getUUID();mc.getSingleplayerServer().execute(()->{
                var p=mc.getSingleplayerServer().getPlayerList().getPlayer(id);var level=p.serverLevel();level.setDayTime(6000);level.setWeatherParameters(6000,0,false,false);
                var old=new java.util.ArrayList<net.minecraft.world.entity.Entity>();for(var e:level.getAllEntities())if(!(e instanceof net.minecraft.server.level.ServerPlayer))old.add(e);old.forEach(net.minecraft.world.entity.Entity::discard);
                for(int x=-8;x<=8;x++)for(int z=-8;z<=8;z++){level.setBlock(new BlockPos(x,79,z),Blocks.SMOOTH_STONE.defaultBlockState(),2);for(int y=80;y<=85;y++)level.setBlock(new BlockPos(x,y,z),Blocks.AIR.defaultBlockState(),2);}
                p.setGameMode(GameType.CREATIVE);p.setData(com.atlanticpho.destiny2mod.light.ModAttachmentTypes.CLASS_CHOSEN.get(),true);p.getInventory().clearContent();p.getInventory().selected=0;
                for(int slot:new int[]{0,9}){var gun=new ItemStack(ModRegistry.MINDBENDERS_GUN.get());gun.set(ModDataComponents.GUN_AMMO.get(),slot==0?2:3);p.getInventory().setItem(slot,gun);}
                p.getInventory().setItem(10,new ItemStack(ModRegistry.SUNSHOT_GUN.get()));p.teleportTo(level,0,80,4,180,25);
                AmmoPickupEntity.spawn(level,new Vec3(-.8,80,.5),AmmoType.SPECIAL,1);AmmoPickupEntity.spawn(level,new Vec3(.8,80,.5),AmmoType.HEAVY,1);
                p.inventoryMenu.broadcastChanges();ready=true;
            });return;
        }
        if(!ready)return;ticks++;
        if(ticks==80)capture(mc,"before");
        if(ticks==110){var id=mc.player.getUUID();mc.getSingleplayerServer().execute(()->{
            var p=mc.getSingleplayerServer().getPlayerList().getPlayer(id);var level=p.serverLevel();
            for(var e:level.getAllEntities())if(e instanceof AmmoPickupEntity ammo&&ammo.ammoType()==AmmoType.SPECIAL){p.teleportTo(level,e.getX(),80,e.getZ()+.2,180,30);break;}
        });}
        if(ticks==165){
            int a=AmmoEconomy.count(mc.player.getInventory().getItem(0)),b=AmmoEconomy.count(mc.player.getInventory().getItem(9));
            long bricks=java.util.stream.StreamSupport.stream(mc.level.entitiesForRendering().spliterator(),false).filter(e->e instanceof AmmoPickupEntity).count();
            Destiny2Mod.LOGGER.info("[AmmoSmoke] client reserves={}/{} remainingBricks={} magazines={}/{}",a,b,bricks,mc.player.getInventory().getItem(0).get(ModDataComponents.GUN_AMMO.get()),mc.player.getInventory().getItem(9).get(ModDataComponents.GUN_AMMO.get()));
            if(a!=4||b!=4||bricks!=1)Destiny2Mod.LOGGER.error("[AmmoSmoke] FAILED client pickup/sync");else Destiny2Mod.LOGGER.info("[AmmoSmoke] PASS client pickup/sync");
            capture(mc,"after");
        }
        if(ticks==190)mc.stop();
    }
    private static void capture(Minecraft mc,String name){Screenshot.grab(mc.gameDirectory,"ammo-"+name+".png",mc.getMainRenderTarget(),message->Destiny2Mod.LOGGER.info("[AmmoSmoke] screenshot {}",name));}
}
