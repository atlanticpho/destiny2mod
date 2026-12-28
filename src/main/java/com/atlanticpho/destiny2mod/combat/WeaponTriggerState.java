package com.atlanticpho.destiny2mod.combat;

import com.atlanticpho.destiny2mod.network.message.ClientMessagePlayerShoot;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;

/** Trigger state is an input, never authorization to fire or award hit progress. */
@net.neoforged.fml.common.EventBusSubscriber(modid="destiny2mod")
public final class WeaponTriggerState {
    private record Held(ResourceLocation gun,int slot,String instance,net.minecraft.world.level.Level level,long until){}
    private static final Map<ServerPlayer,Held> STATES=new WeakHashMap<>();
    public static void accept(ServerPlayer p,boolean down,ResourceLocation gun,int slot,String instance) {
        if(!down){var old=STATES.get(p);if(old!=null&&old.gun.equals(gun)&&old.slot==slot&&old.instance.equals(instance))clear(p);return;}
        if(!p.isAlive()||p.isSpectator()||!ClientMessagePlayerShoot.matchesWeapon(p,gun,slot,instance))return;
        var level=p.level();
        var held=new Held(gun,slot,instance,level,level.getGameTime()+12);
        STATES.put(p,held);
        com.atlanticpho.destiny2mod.network.NetworkHandler.sendToTrackingEntity(packet(p,held,true),p);
    }
    public static boolean held(ServerPlayer p) {
        var s=STATES.get(p);if(s==null)return false;
        boolean valid=p.isAlive()&&!p.isSpectator()&&s.level==p.level()&&s.until>=p.level().getGameTime()
            &&ClientMessagePlayerShoot.matchesWeapon(p,s.gun,s.slot,s.instance);
        if(!valid)clear(p);return valid;
    }
    private static com.atlanticpho.destiny2mod.network.ServerWeaponTriggerPacket packet(ServerPlayer p,Held s,boolean down){
        return new com.atlanticpho.destiny2mod.network.ServerWeaponTriggerPacket(p.getId(),p.getUUID(),down,s.gun,s.slot,s.instance);
    }
    public static void clear(ServerPlayer p){var old=STATES.remove(p);if(old!=null)
        com.atlanticpho.destiny2mod.network.NetworkHandler.sendToTrackingEntity(packet(p,old,false),p);}
    @net.neoforged.bus.api.SubscribeEvent public static void tick(net.neoforged.neoforge.event.tick.PlayerTickEvent.Post event){
        if(event.getEntity() instanceof ServerPlayer p)held(p);
    }
    @net.neoforged.bus.api.SubscribeEvent public static void tracking(net.neoforged.neoforge.event.entity.player.PlayerEvent.StartTracking event){
        if(event.getEntity() instanceof ServerPlayer viewer&&event.getTarget() instanceof ServerPlayer owner&&held(owner))
            com.atlanticpho.destiny2mod.network.NetworkHandler.sendToClientPlayer(packet(owner,STATES.get(owner),true),viewer);
    }
    private WeaponTriggerState(){}
}
