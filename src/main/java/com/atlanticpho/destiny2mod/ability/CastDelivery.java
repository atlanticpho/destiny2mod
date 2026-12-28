package com.atlanticpho.destiny2mod.ability;

import java.util.Collection;
import java.util.function.BiConsumer;
import net.minecraft.server.level.ServerPlayer;

/** Cursor for one append-only cast history. A new player instance needs a fresh replay. */
final class CastDelivery {
    private final WeakIdentityMap<ServerPlayer,Integer> delivered=new WeakIdentityMap<>();
    boolean includes(ServerPlayer viewer){return delivered.get(viewer)!=null;}
    <T> void catchUp(ServerPlayer viewer,Collection<T> history,BiConsumer<ServerPlayer,T> send){
        int count=delivered.getOrDefault(viewer,0);
        if(count==history.size())return;
        int index=0;
        for(var event:history)if(index++>=count)send.accept(viewer,event);
        delivered.put(viewer,history.size());
    }
    <T> void publish(ServerPlayer viewer,Collection<T> history,T latest,BiConsumer<ServerPlayer,T> send){
        int count=delivered.getOrDefault(viewer,0);
        if(count+1==history.size())send.accept(viewer,latest);
        else {catchUp(viewer,history,send);return;}
        delivered.put(viewer,history.size());
    }
}
