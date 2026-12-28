package com.atlanticpho.destiny2mod.client;

import com.atlanticpho.destiny2mod.armor.GuardianClass;
import com.atlanticpho.destiny2mod.light.ModAttachmentTypes;
import com.atlanticpho.destiny2mod.network.GuardianGlideInputPacket;
import com.atlanticpho.destiny2mod.network.NetworkHandler;
import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;

/** Publish only real key transitions for the exact accepted glide identity.
 * The server chooses motion using its accepted movement and normal view yaw. */
@EventBusSubscriber(modid="destiny2mod",value=Dist.CLIENT)
public final class WarlockGlideInputClient {
    private static Object owner,level;
    private static long instance,start;
    private static int forward,left;
    @SubscribeEvent public static void tick(ClientTickEvent.Pre event){
        var mc=Minecraft.getInstance();var player=mc.player;
        if(player==null||mc.level==null||mc.getConnection()==null||!player.isAlive()||player.isRemoved()
            ||player.getData(ModAttachmentTypes.GUARDIAN_CLASS.get())!=GuardianClass.WARLOCK){clear();return;}
        var motion=GuardianActionClient.airMovementMotion(player);long current=GuardianActionClient.airMovementInstance(player);
        if(motion==null||motion.definition().action()!=38||current<=0||player.onGround()
            ||player.level().getGameTime()<motion.start()||player.level().getGameTime()>=motion.start()+motion.duration()){
            clear();return;
        }
        int nextForward=mc.screen==null?(mc.options.keyUp.isDown()?1:0)-(mc.options.keyDown.isDown()?1:0):0;
        int nextLeft=mc.screen==null?(mc.options.keyLeft.isDown()?1:0)-(mc.options.keyRight.isDown()?1:0):0;
        if(owner!=player||level!=mc.level||instance!=current||start!=motion.start()||forward!=nextForward||left!=nextLeft){
            NetworkHandler.sendToServer(new GuardianGlideInputPacket(current,motion.start(),nextForward,nextLeft));
            owner=player;level=mc.level;instance=current;start=motion.start();forward=nextForward;left=nextLeft;
        }
    }
    @SubscribeEvent public static void logout(ClientPlayerNetworkEvent.LoggingOut event){clear();}
    private static void clear(){owner=null;level=null;instance=0;start=0;forward=0;left=0;}
    private WarlockGlideInputClient(){}
}
