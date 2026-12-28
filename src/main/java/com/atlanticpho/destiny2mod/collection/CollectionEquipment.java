package com.atlanticpho.destiny2mod.collection;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

/** Selection belongs to the player. Live entities own their replicated display IDs. */
@EventBusSubscriber(modid="destiny2mod")
public final class CollectionEquipment {
    private static final String PREFIX="destiny2mod.collection.";
    private record State(String ghost,String sparrow,String ship) implements CustomPacketPayload {
        static final Type<State> TYPE=new Type<>(ResourceLocation.fromNamespaceAndPath("destiny2mod","collection_state"));
        static final StreamCodec<FriendlyByteBuf,State> CODEC=StreamCodec.of(
            (b,v)->b.writeUtf(v.ghost,128).writeUtf(v.sparrow,128).writeUtf(v.ship,128),
            b->new State(b.readUtf(128),b.readUtf(128),b.readUtf(128)));
        @Override public Type<State> type(){return TYPE;}
        static State read(Player p){
            return new State(CollectionCatalogue.appearance(p,"ghost"),CollectionCatalogue.appearance(p,"sparrow"),CollectionCatalogue.appearance(p,"ship"));
        }
        void apply(Player p){
            var tag=p.getPersistentData();
            tag.putString(PREFIX+"ghost",ghost);
            tag.putString(PREFIX+"sparrow",sparrow);
            tag.putString(PREFIX+"ship",ship);
        }
    }
    public record Select(String id) implements CustomPacketPayload {
        static final Type<Select> TYPE=new Type<>(ResourceLocation.fromNamespaceAndPath("destiny2mod","collection_select"));
        static final StreamCodec<FriendlyByteBuf,Select> CODEC=StreamCodec.of((b,v)->b.writeUtf(v.id,128),b->new Select(b.readUtf(128)));
        @Override public Type<Select> type(){return TYPE;}
    }
    public static void register(PayloadRegistrar registrar){
        registrar.playToClient(State.TYPE,State.CODEC,(v,c)->v.apply(c.player()));
        registrar.playToServer(Select.TYPE,Select.CODEC,(v,c)->{
            var entry=CollectionCatalogue.ENTRIES.get(CollectionCatalogue.base(v.id));
            if(!CollectionCatalogue.base(v.id).equals(v.id)&&!CollectionCatalogue.supported(CollectionCatalogue.dye(v.id)))return;
            if(c.player() instanceof ServerPlayer p&&entry!=null&&owned(p,entry))equip(p,entry,v.id);
        });
    }
    public static boolean owned(Player p,CollectionCatalogue.Entry entry){
        var inv=p.getInventory();
        for(int i=0;i<inv.getContainerSize();i++){
            var stack=inv.getItem(i);
            if(!stack.isEmpty()&&stack.getItem() instanceof CollectionItem item&&item.entry()==entry)return true;
        }
        return false;
    }
    static void equip(ServerPlayer p,CollectionCatalogue.Entry entry){
        String last=CollectionCatalogue.appearance(p,entry.kind());
        equip(p,entry,CollectionCatalogue.base(last).equals(entry.id())?last:entry.id());
    }
    private static void equip(ServerPlayer p,CollectionCatalogue.Entry entry,String appearance){
        if(p.isSpectator()||!p.isAlive()||entry.kind().equals("emote"))return;
        p.getPersistentData().putString(PREFIX+entry.kind(),appearance);
        if(entry.kind().equals("sparrow")){
            var vehicle=com.atlanticpho.destiny2mod.mobility.MobilityService.current(p);
            if(vehicle!=null)vehicle.collectionId(appearance);
        }
        if(entry.kind().equals("ghost")){
            var ghost=com.atlanticpho.destiny2mod.ghost.GhostService.current(p);
            if(ghost!=null)ghost.collectionId(appearance);
        }
        sync(p);
        p.displayClientMessage(net.minecraft.network.chat.Component.literal("已装备："+entry.name()),true);
    }
    private static void sync(Player p){
        if(p instanceof ServerPlayer server)PacketDistributor.sendToPlayer(server,State.read(p));
    }
    @SubscribeEvent public static void clonePlayer(PlayerEvent.Clone e){State.read(e.getOriginal()).apply(e.getEntity());}
    @SubscribeEvent public static void login(PlayerEvent.PlayerLoggedInEvent e){sync(e.getEntity());}
    @SubscribeEvent public static void respawn(PlayerEvent.PlayerRespawnEvent e){sync(e.getEntity());}
    @SubscribeEvent public static void dimension(PlayerEvent.PlayerChangedDimensionEvent e){sync(e.getEntity());}
    private CollectionEquipment(){}
}
