package com.atlanticpho.destiny2mod.combat;

import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

/** The client's BACK/first-person choice; never a client supplied camera transform. */
@EventBusSubscriber(modid="destiny2mod")
public final class NativeThirdPersonView {
    private static final Map<ServerPlayer,Level> SHOULDER=new WeakHashMap<>();
    public static void receive(ServerPlayer player,boolean shoulder){
        if(shoulder)SHOULDER.put(player,player.level());else SHOULDER.remove(player);
    }
    public static boolean isShoulder(LivingEntity actor){
        return actor instanceof ServerPlayer player&&SHOULDER.get(player)==player.level();
    }
    @SubscribeEvent public static void logout(PlayerEvent.PlayerLoggedOutEvent event){SHOULDER.remove(event.getEntity());}
    @SubscribeEvent public static void dimension(PlayerEvent.PlayerChangedDimensionEvent event){SHOULDER.remove(event.getEntity());}
    private NativeThirdPersonView(){}
}
