package com.atlanticpho.destiny2mod.client;

import com.atlanticpho.destiny2mod.ability.NativeSuperAnimations;
import com.atlanticpho.destiny2mod.network.BladeBarrageSalvoPacket;
import com.atlanticpho.destiny2mod.network.GuardianActionIdentity;
import java.lang.ref.WeakReference;
import java.util.HashMap;
import java.util.Map;
import java.util.ArrayDeque;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;

/** MC display: the existing own-source right-hand fan represents the next
 * unlaunched fan. Fan0 leaves it held; actual final fan1 retires it. This does
 * not infer a second native actor, left-hand selector or native visibility. */
@EventBusSubscriber(modid="destiny2mod",value=Dist.CLIENT)
public final class NativeBladeBarrageSalvoClient {
    private static final long INVENTORY=375052471L;
    private record Key(int owner,long identity) {}
    private static final class Salvos {
        WeakReference<AbstractClientPlayer> owner;
        final long received;
        final BladeBarrageSalvoPacket[] packets=new BladeBarrageSalvoPacket[2];
        boolean bound;
        int highest=-1;
        Salvos(AbstractClientPlayer owner,long now){if(owner!=null)this.owner=new WeakReference<>(owner);received=now;}
    }
    public record Phase(long identity,int highestSalvo,long firstTick,long finalTick,boolean held) {}
    private static final Map<Key,Salvos> STATES=new HashMap<>();
    private static ClientLevel world;
    private static void updateWorld(ClientLevel level){if(world!=level){STATES.clear();world=level;}}
    public static void receive(BladeBarrageSalvoPacket packet){
        var mc=Minecraft.getInstance();updateWorld(mc.level);
        if(mc.level==null||packet.ownerId()<0||!GuardianActionIdentity.valid(packet.castIdentity())
            ||packet.salvoIndex()<0||packet.salvoIndex()>1||packet.lastSalvo()!=(packet.salvoIndex()==1)||packet.serverTick()<0)return;
        var entity=mc.level.getEntity(packet.ownerId());
        if(entity!=null&&!(entity instanceof AbstractClientPlayer))return;
        var player=entity instanceof AbstractClientPlayer p?p:null;
        if(player!=null&&(!player.isAlive()||player.isRemoved()))return;
        var key=new Key(packet.ownerId(),packet.castIdentity());var state=STATES.get(key);
        if(state!=null&&state.owner!=null&&state.owner.get()!=player){STATES.remove(key);return;}
        if(state==null){state=new Salvos(player,mc.level.getGameTime());STATES.put(key,state);}
        else if(state.owner==null&&player!=null)state.owner=new WeakReference<>(player);
        // Duplicate or reordered fan0 cannot reopen a completed cast.
        if(state.packets[packet.salvoIndex()]!=null)return;
        var preceding=state.packets[1-packet.salvoIndex()];
        if(preceding!=null&&(packet.salvoIndex()==0?packet.serverTick()>preceding.serverTick():packet.serverTick()<preceding.serverTick()))return;
        state.packets[packet.salvoIndex()]=packet;state.highest=Math.max(state.highest,packet.salvoIndex());
    }
    private static Salvos current(AbstractClientPlayer player){
        var mc=Minecraft.getInstance();updateWorld(mc.level);
        if(mc.level==null||player.level()!=mc.level||mc.level.getEntity(player.getId())!=player||!player.isAlive()||player.isRemoved())return null;
        var entry=NativeSuperAnimations.action(GuardianActionClient.actionKind(player));
        if(entry==null||entry.inventoryHash()!=INVENTORY)return null;
        long identity=GuardianActionClient.actionInstance(player);
        var state=STATES.get(new Key(player.getId(),identity));
        if(state==null)return null;
        if(state.owner==null)state.owner=new WeakReference<>(player);
        else if(state.owner.get()!=player)return null;
        state.bound=true;
        return state;
    }
    /** The ordinary release retires fan0. Only an actually observed first
     * launch proves that a second display fan should remain until final launch. */
    public static boolean heldReleased(AbstractClientPlayer player,boolean ordinaryRelease){
        var state=current(player);return state==null?ordinaryRelease:state.highest>=1;
    }
    public static Phase phase(AbstractClientPlayer player){
        var state=current(player);if(state==null)return null;
        return new Phase(GuardianActionClient.actionInstance(player),state.highest,
            state.packets[0]==null?-1:state.packets[0].serverTick(),state.packets[1]==null?-1:state.packets[1].serverTick(),state.highest<1);
    }
    @SubscribeEvent public static void tick(ClientTickEvent.Pre event){
        var mc=Minecraft.getInstance();updateWorld(mc.level);if(mc.level==null)return;
        long now=mc.level.getGameTime();
        STATES.entrySet().removeIf(e->{
            var state=e.getValue();var entity=mc.level.getEntity(e.getKey().owner());
            if(state.owner!=null){var owner=state.owner.get();if(owner==null||owner!=entity||!owner.isAlive()||owner.isRemoved()||owner.level()!=mc.level)return true;}
            else if(entity instanceof AbstractClientPlayer owner)state.owner=new WeakReference<>(owner);
            else if(entity!=null)return true;
            if(entity instanceof AbstractClientPlayer owner && GuardianActionClient.actionInstance(owner)==e.getKey().identity()){
                state.bound=true;
                return false;
            }
            return state.bound||now-state.received< -2||now-state.received>=260;
        });
    }
    @SubscribeEvent public static void logout(ClientPlayerNetworkEvent.LoggingOut event){STATES.clear();world=null;}
    private NativeBladeBarrageSalvoClient(){}
}
