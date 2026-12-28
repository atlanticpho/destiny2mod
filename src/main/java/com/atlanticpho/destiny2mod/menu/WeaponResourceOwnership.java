package com.atlanticpho.destiny2mod.menu;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.atlanticpho.destiny2mod.ability.WeakIdentityMap;
import com.atlanticpho.destiny2mod.api.item.IGun;
import com.atlanticpho.destiny2mod.combat.ShotContext;
import com.atlanticpho.destiny2mod.light.ModAttachmentTypes;
import com.atlanticpho.destiny2mod.network.NetworkHandler;
import com.atlanticpho.destiny2mod.network.WeaponResourceOwnersPacket;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.entity.living.LivingEquipmentChangeEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/** Actual inventory and Armory transactions own private rendering resources.
 * Storage is decoded at login and real commits, not during tick or UI queries. */
@EventBusSubscriber(modid=Destiny2Mod.MODID)
public final class WeaponResourceOwnership {
    private static final WeakIdentityMap<ServerPlayer,State> PLAYERS=new WeakIdentityMap<>();
    private static final class State {
        boolean inventoryDirty=true,storageDirty=true,published;
        long revision;
        final java.util.Map<String,String> stored=new java.util.LinkedHashMap<>();
        Set<String> sent=Set.of();String carried="";
        void replace(String key,ItemStack item){
            String id=IGun.getIGunOrNull(item)==null?"":ShotContext.weaponId(item);
            if(id.isEmpty())stored.remove(key);else stored.put(key,id);
        }
    }
    private WeaponResourceOwnership(){}
    public static void inventoryChanged(Player player){
        if(player instanceof ServerPlayer server)PLAYERS.computeIfAbsent(server,ignored->new State()).inventoryDirty=true;
    }
    static void storageChanged(ServerPlayer player,String key,ItemStack item){
        if(!key.startsWith("v")&&!key.startsWith("r"))return;
        var state=PLAYERS.computeIfAbsent(player,ignored->new State());
        if(state.storageDirty)return;
        state.replace(key,item);
        state.inventoryDirty=true;
    }
    private static void add(Set<String> result,ItemStack stack){
        if(IGun.getIGunOrNull(stack)==null)return;
        var id=ShotContext.weaponId(stack);if(!id.isEmpty())result.add(id);
    }
    @SubscribeEvent public static void login(PlayerEvent.PlayerLoggedInEvent event){
        if(event.getEntity() instanceof ServerPlayer player)PLAYERS.put(player,new State());
    }
    @SubscribeEvent public static void logout(PlayerEvent.PlayerLoggedOutEvent event){
        if(event.getEntity() instanceof ServerPlayer player)PLAYERS.remove(player);
    }
    @SubscribeEvent public static void clone(PlayerEvent.Clone event){
        if(event.getEntity() instanceof ServerPlayer player){
            var previous=event.getOriginal() instanceof ServerPlayer original?PLAYERS.remove(original):null;
            var next=new State();if(previous!=null)next.revision=previous.revision;PLAYERS.put(player,next);
        }
    }
    @SubscribeEvent public static void equipped(LivingEquipmentChangeEvent event){
        if(event.getEntity() instanceof ServerPlayer player
                &&!ShotContext.weaponId(event.getFrom()).equals(ShotContext.weaponId(event.getTo())))inventoryChanged(player);
    }
    @SubscribeEvent public static void tick(PlayerTickEvent.Post event){
        if(!(event.getEntity() instanceof ServerPlayer player))return;
        var state=PLAYERS.computeIfAbsent(player,ignored->new State());
        var cursor=player.containerMenu.getCarried();var carried=IGun.getIGunOrNull(cursor)==null?"":ShotContext.weaponId(cursor);
        if(!state.carried.equals(carried)){state.carried=carried;state.inventoryDirty=true;}
        if(!state.inventoryDirty&&!state.storageDirty)return;
        if(state.storageDirty){
            var data=player.getData(ModAttachmentTypes.ARMORY.get());
            for(var key:data.getAllKeys())state.replace(key,ArmoryService.read(player,data,key));
            state.storageDirty=false;
        }
        var owned=new LinkedHashSet<>(state.stored.values());
        for(var stack:player.getInventory().items)add(owned,stack);
        for(var stack:player.getInventory().offhand)add(owned,stack);
        add(owned,cursor);
        state.inventoryDirty=false;
        if(state.published&&state.sent.equals(owned))return;
        state.sent=Set.copyOf(owned);state.published=true;
        NetworkHandler.sendToClientPlayer(new WeaponResourceOwnersPacket(player.getUUID(),++state.revision,List.copyOf(owned)),player);
    }
}
