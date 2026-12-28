package com.atlanticpho.destiny2mod.client;

import com.atlanticpho.destiny2mod.network.StormsEdgeStatePacket;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;

/** Owner-only paid recast window. The client cannot grant an extra throw. */
@EventBusSubscriber(modid="destiny2mod",value=Dist.CLIENT)
public final class NativeStormsEdgeClient {
    private static ClientLevel world;
    private static StormsEdgeStatePacket state;
    private static long received;
    public static void receive(StormsEdgeStatePacket packet){
        var mc=Minecraft.getInstance();
        if(mc.level==null||mc.player==null||packet.ownerId()!=mc.player.getId())return;
        if(world!=mc.level){state=null;world=mc.level;}
        if(state!=null&&(packet.sessionId()<state.sessionId()
            ||packet.sessionId()==state.sessionId()&&(packet.serverTick()<state.serverTick()
                ||state.remainingTicks()==0||packet.equals(state))))return;
        state=packet;received=mc.level.getGameTime();
    }
    public static int remaining(){
        var mc=Minecraft.getInstance();
        if(state==null||mc.level!=world||mc.player==null||!mc.player.isAlive()
            ||state.ownerId()!=mc.player.getId())return 0;
        var selected=SuperClient.importedSelection();
        if(selected==null||selected.inventoryHash()!=3769507635L)return 0;
        return (int)Math.max(0,state.remainingTicks()-Math.max(0,mc.level.getGameTime()-received));
    }
    public static boolean ready(){return remaining()>0&&state.ready()&&state.throwsRemaining()>0;}
    public static int throwsRemaining(){return remaining()>0?state.throwsRemaining():0;}
    @SubscribeEvent public static void logout(ClientPlayerNetworkEvent.LoggingOut event){state=null;world=null;received=0;}
    private NativeStormsEdgeClient(){}
}
