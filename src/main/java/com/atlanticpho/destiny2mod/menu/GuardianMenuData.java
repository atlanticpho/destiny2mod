package com.atlanticpho.destiny2mod.menu;
import net.minecraft.resources.ResourceLocation;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.atlanticpho.destiny2mod.ability.WeakIdentityMap;
import com.atlanticpho.destiny2mod.light.*;
import com.atlanticpho.destiny2mod.network.NetworkHandler;
import com.atlanticpho.destiny2mod.workshop.Workshop;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingEquipmentChangeEvent;
import net.neoforged.neoforge.event.entity.player.ItemEntityPickupEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import java.util.*;

/** Server-owned wallet snapshot and item discovery; never creates inventory items. */
@EventBusSubscriber(modid=Destiny2Mod.MODID)
public final class GuardianMenuData {
    private static final WeakIdentityMap<ServerPlayer,QueryScopes> QUERIES=new WeakIdentityMap<>();
    /** Every real view opening receives a snapshot; duplicate requests from
     * the same active view retain the existing ten-tick limit. */
    static final class QueryScopes {
        private final long[] last={Long.MIN_VALUE,Long.MIN_VALUE};
        private int visibleScope=-1;
        int visibleScope(){return visibleScope;}
        boolean accept(int scope,long tick){
            if(scope==-1){visibleScope=-1;return false;}
            if(scope<0||scope>=last.length)return false;
            boolean changed=visibleScope!=scope;
            visibleScope=scope;
            if(!changed&&last[scope]!=Long.MIN_VALUE&&tick-last[scope]<10)return false;
            last[scope]=tick;return true;
        }
    }
    public static boolean catalogItem(Item item) {
        var id=BuiltInRegistries.ITEM.getKey(item);String path=id.getPath();
        return id.getNamespace().equals(Destiny2Mod.MODID) && !path.startsWith("destiny_")
            && !path.contains("spawn_egg") && !path.endsWith("_spawn") && !path.equals("attachment");
    }
    private static void discover(ServerPlayer p,Set<String> known,ItemStack stack){
        com.atlanticpho.destiny2mod.armor.ArmorProgress.received(p,stack);
        if(!stack.isEmpty()&&catalogItem(stack.getItem()))known.add(BuiltInRegistries.ITEM.getKey(stack.getItem()).toString());
    }
    /** Transactions already own the decoded stack; do not deserialize storage again. */
    public static void discover(ServerPlayer p,ItemStack stack){
        com.atlanticpho.destiny2mod.armor.ArmorProgress.received(p,stack);
        if(stack.isEmpty()||!catalogItem(stack.getItem()))return;
        String id=BuiltInRegistries.ITEM.getKey(stack.getItem()).toString();
        var known=p.getData(ModAttachmentTypes.DISCOVERED_ITEMS.get());if(known.contains(id))return;
        var next=new ArrayList<>(known);next.add(id);p.setData(ModAttachmentTypes.DISCOVERED_ITEMS.get(),List.copyOf(next));
        discoveryChanged(p);
    }
    public static void discover(ServerPlayer p){discover(p,false,true);}
    private static void discover(ServerPlayer p,boolean includeStored,boolean publish){
        var known=p.getData(ModAttachmentTypes.DISCOVERED_ITEMS.get());var next=new LinkedHashSet<>(known);
        Set<ResourceLocation> held=includeStored?new HashSet<>():Set.of();
        for(int i=0;i<p.getInventory().getContainerSize();i++){
            var stack=p.getInventory().getItem(i);
            discover(p,next,stack);
            if(includeStored&&!stack.isEmpty())held.add(BuiltInRegistries.ITEM.getKey(stack.getItem()));
        }
        if(includeStored)restoreCards(p,held);
        for(var stack:com.atlanticpho.destiny2mod.armor.ArmorEquipment.validEquipment(p).values())
            discover(p,next,stack);
        // Existing saved storage is reconciled once on login. Subsequent
        // storage writes publish discovery using the actual transaction stack.
        if(includeStored){
            var armory=p.getData(ModAttachmentTypes.ARMORY.get());
            for(String key:armory.getAllKeys())discover(p,next,ArmoryService.read(p,armory,key));
        }
        if(next.size()!=known.size()){
            p.setData(ModAttachmentTypes.DISCOVERED_ITEMS.get(),List.copyOf(next));
            if(publish)discoveryChanged(p);
        }
    }
    private static GuardianNamecards.State cards(ServerPlayer p){return p.getData(ModAttachmentTypes.NAMECARDS.get());}
    private static void changeCards(ServerPlayer p,GuardianNamecards.State next){
        if(next==cards(p))return;
        p.setData(ModAttachmentTypes.NAMECARDS.get(),next);
        sendCards(p,next);
    }
    private static void sendCards(ServerPlayer p,GuardianNamecards.State value){
        var tag=new CompoundTag();tag.put("Namecards",value.snapshot());
        NetworkHandler.sendToClientPlayer(new GuardianMenuPacket(tag),p);
    }
    public static void selectedClass(ServerPlayer p){
        var item=GuardianNamecards.initial(p.getData(ModAttachmentTypes.GUARDIAN_CLASS.get()).getSerializedName());
        changeCards(p,cards(p).grant(item));
    }
    public static void claimedWeekly(ServerPlayer p,String key){
        var reward=GuardianNamecards.weekly(key);
        if(reward!=null)changeCards(p,cards(p).grant(reward));
    }
    static void equipCard(ServerPlayer p,String id){
        changeCards(p,cards(p).equip(id));
    }
    @SubscribeEvent public static void earned(net.neoforged.neoforge.event.entity.player.AdvancementEvent.AdvancementEarnEvent event){
        if(event.getEntity() instanceof ServerPlayer p){
            var reward=GuardianNamecards.ADVANCEMENTS.get(event.getAdvancement().id());
            if(reward!=null)changeCards(p,cards(p).grant(reward));
        }
    }
    private static void restoreCards(ServerPlayer p,Set<ResourceLocation> held){
        var before=cards(p);
        var first=p.getData(ModAttachmentTypes.CLASS_CHOSEN.get())
                ?GuardianNamecards.initial(p.getData(ModAttachmentTypes.GUARDIAN_CLASS.get()).getSerializedName()):null;
        var manager=p.serverLevel().getServer().getAdvancements();
        var next=before.restore(first,id->{
            var definition=manager.get(id);
            return definition!=null&&p.getAdvancements().getOrStartProgress(definition).isDone();
        },held);
        if(next!=before)p.setData(ModAttachmentTypes.NAMECARDS.get(),next);
        sendCards(p,next);
    }
    @SubscribeEvent public static void login(PlayerEvent.PlayerLoggedInEvent event){
        if(event.getEntity() instanceof ServerPlayer p){QUERIES.remove(p);discover(p,true,true);}
    }
    @SubscribeEvent public static void logout(PlayerEvent.PlayerLoggedOutEvent event){
        if(event.getEntity() instanceof ServerPlayer p)QUERIES.remove(p);
    }
    @SubscribeEvent public static void pickup(ItemEntityPickupEvent.Post event){
        if(event.getPlayer() instanceof ServerPlayer p)discover(p,event.getOriginalStack());
    }
    @SubscribeEvent public static void crafted(PlayerEvent.ItemCraftedEvent event){
        if(event.getEntity() instanceof ServerPlayer p)discover(p,event.getCrafting());
    }
    @SubscribeEvent public static void smelted(PlayerEvent.ItemSmeltedEvent event){
        if(event.getEntity() instanceof ServerPlayer p)discover(p,event.getSmelting());
    }
    @SubscribeEvent public static void equipped(LivingEquipmentChangeEvent event){
        if(event.getEntity() instanceof ServerPlayer p)discover(p,event.getTo());
    }
    public static void query(ServerPlayer p){query(p,0);}
    static int visibleScope(ServerPlayer p){var state=QUERIES.get(p);return state==null?-1:state.visibleScope();}
    /** A committed pickup refreshes only a view which is actually open. */
    static void storageChanged(ServerPlayer p){int scope=visibleScope(p);if(scope>=0)ArmoryService.sync(p,"",scope);}
    static CompoundTag walletSnapshot(int glimmer,int dust){
        var tag=new CompoundTag();tag.putInt("Glimmer",glimmer);tag.putInt("Dust",dust);return tag;
    }
    public static void walletChanged(ServerPlayer p){
        com.atlanticpho.destiny2mod.sanctuary.SanctuaryVendorService.walletChanged(p);
        NetworkHandler.sendToClientPlayer(new GuardianMenuPacket(walletSnapshot(Workshop.balance(p),p.getData(ModAttachmentTypes.BRIGHT_DUST.get()))),p);
    }
    private static void putDiscovered(ServerPlayer p,CompoundTag tag){
        var list=new ListTag();for(String id:p.getData(ModAttachmentTypes.DISCOVERED_ITEMS.get()))list.add(StringTag.valueOf(id));tag.put("Discovered",list);
    }
    private static void discoveryChanged(ServerPlayer p){
        if(visibleScope(p)<0)return;
        var tag=new CompoundTag();putDiscovered(p,tag);NetworkHandler.sendToClientPlayer(new GuardianMenuPacket(tag),p);
    }
    public static void query(ServerPlayer p,int scope){
        if(!QUERIES.computeIfAbsent(p,ignored->new QueryScopes()).accept(scope,p.tickCount))return;
        discover(p,false,false);
        var tag=walletSnapshot(Workshop.balance(p),p.getData(ModAttachmentTypes.BRIGHT_DUST.get()));
        tag.putInt("Light",LightLevelCalculator.computeLightLevel(p));tag.putInt("Cap",PlayerLightData.getCap(p));
        putDiscovered(p,tag);tag.put("Namecards",cards(p).snapshot());
        NetworkHandler.sendToClientPlayer(new GuardianMenuPacket(tag),p);ArmoryService.sync(p,"",scope);
    }
    private GuardianMenuData(){}
}
