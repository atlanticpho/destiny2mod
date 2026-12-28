package com.atlanticpho.destiny2mod.client;

import com.atlanticpho.destiny2mod.network.GuardianCameraViewPacket;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;

/** Publishes mode transitions, and orders a transition before a combat request. */
@EventBusSubscriber(modid="destiny2mod",value=Dist.CLIENT)
public final class NativeThirdPersonViewClient {
    private static Object owner,level;
    private static boolean sent,shoulder;
    public static void publish(){
        var mc=Minecraft.getInstance();
        if(mc.player==null||mc.level==null||mc.getConnection()==null){clear();return;}
        boolean current=mc.options.getCameraType()==CameraType.THIRD_PERSON_BACK&&mc.getCameraEntity()==mc.player;
        if(!sent||owner!=mc.player||level!=mc.level||shoulder!=current){
            PacketDistributor.sendToServer(new GuardianCameraViewPacket(current));
            owner=mc.player;level=mc.level;sent=true;shoulder=current;
        }
    }
    @SubscribeEvent public static void tick(ClientTickEvent.Post event){publish();}
    @SubscribeEvent public static void logout(ClientPlayerNetworkEvent.LoggingOut event){clear();}
    private static void clear(){owner=null;level=null;sent=false;shoulder=false;}
    private NativeThirdPersonViewClient(){}
}
