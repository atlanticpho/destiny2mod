package com.atlanticpho.destiny2mod.client;

import com.atlanticpho.destiny2mod.ability.NativeHunterGoldenActions;
import com.atlanticpho.destiny2mod.network.GoldenGunAimPacket;
import com.atlanticpho.destiny2mod.network.GuardianActionIdentity;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;

/** Golden's local use-key and cast-scoped remote ADS; ordinary gun ADS never owns this super. */
@EventBusSubscriber(modid="destiny2mod",value=Dist.CLIENT)
public final class NativeHunterGoldenAim {
    private static final Map<Integer,GoldenGunAimPacket> STATES=new HashMap<>();
    private static Object world;
    private static void ensureWorld(){var level=Minecraft.getInstance().level;if(world!=level){STATES.clear();world=level;}}
    public static void clear(){STATES.clear();world=null;}
    public static void receive(GoldenGunAimPacket packet){
        ensureWorld();if(world==null)return;
        var old=STATES.get(packet.entityId());
        if(old!=null&&(GuardianActionIdentity.cast(packet.castId())<GuardianActionIdentity.cast(old.castId())
            ||packet.castId()==old.castId()&&packet.serverTick()<old.serverTick()))return;
        STATES.put(packet.entityId(),packet);
    }
    public static boolean aiming(Player player){
        ensureWorld();var active=NativeRoamingSuperClient.state(player);
        if(active==null||!NativeHunterGoldenActions.owns(active.inventoryHash()))return false;
        var mc=Minecraft.getInstance();
        if(player==mc.player)return mc.screen==null&&mc.options.keyUse.isDown();
        var state=STATES.get(player.getId());
        return state!=null&&state.castId()==active.castId()&&state.aiming();
    }
    @SubscribeEvent public static void left(net.neoforged.neoforge.event.entity.EntityLeaveLevelEvent event){
        if(event.getLevel()==world&&event.getEntity() instanceof Player player)STATES.remove(player.getId());
    }
    @SubscribeEvent public static void logout(net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent.LoggingOut event){clear();}
    private NativeHunterGoldenAim(){}
}
