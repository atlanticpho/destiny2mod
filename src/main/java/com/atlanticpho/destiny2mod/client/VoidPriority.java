package com.atlanticpho.destiny2mod.client;

import com.atlanticpho.destiny2mod.network.VoidPriorityPacket;
import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.level.LevelEvent;

@EventBusSubscriber(modid="destiny2mod",value=Dist.CLIENT)
public final class VoidPriority {
    private static final Map<UUID,UUID> MARKS=new HashMap<>();
    private static final Map<UUID,Integer> COUNTS=new HashMap<>();
    public static void receive(VoidPriorityPacket packet){
        boolean clear=packet.target().equals(VoidPriorityPacket.CLEAR);
        if(!clear&&Minecraft.getInstance().level==null)return;
        var previous=clear?MARKS.remove(packet.owner()):MARKS.put(packet.owner(),packet.target());
        if(previous!=null)COUNTS.computeIfPresent(previous,(id,count)->count==1?null:count-1);
        if(!clear)COUNTS.merge(packet.target(),1,Integer::sum);
    }
    public static boolean marked(Entity entity){return COUNTS.containsKey(entity.getUUID());}
    @SubscribeEvent public static void unload(LevelEvent.Unload event){
        if(event.getLevel().isClientSide()){MARKS.clear();COUNTS.clear();}
    }
    private VoidPriority(){}
}
