package com.atlanticpho.destiny2mod.client;

import com.atlanticpho.destiny2mod.network.VoidCloakPacket;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.world.entity.player.Player;
import java.util.Collections;
import java.util.Set;
import java.util.WeakHashMap;

public final class VoidCloakClient {
    // A replacement player or a reused network id never inherits this marker.
    private static final Set<Player> CLOAKED=Collections.newSetFromMap(new WeakHashMap<>());
    public static void receive(VoidCloakPacket packet){
        var world=Minecraft.getInstance().level;
        if(world!=null&&world.getEntity(packet.entityId()) instanceof AbstractClientPlayer player){
            if(packet.active())CLOAKED.add(player);
            else CLOAKED.remove(player);
        }
    }
    public static boolean active(net.minecraft.world.entity.LivingEntity actor){
        return actor instanceof Player player&&player.isInvisible()&&CLOAKED.contains(player);
    }
    public static boolean visibleToViewer(net.minecraft.world.entity.LivingEntity actor){
        if(!active(actor))return false;
        var viewer=Minecraft.getInstance().player;
        return viewer!=null&&(actor==viewer||actor.isAlliedTo(viewer));
    }
    public static final int SKIN=0x609F82F8;
    private VoidCloakClient(){}
}
