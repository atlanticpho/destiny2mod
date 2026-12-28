package com.atlanticpho.destiny2mod.menu;
import io.netty.buffer.ByteBuf;
import net.minecraft.nbt.*;
import net.minecraft.network.codec.*;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.network.handling.IPayloadContext;
public record CatalogSourcePacket(CompoundTag data) implements CustomPacketPayload {
    public static final int PAGE_SIZE=3;
    public static final Type<CatalogSourcePacket> TYPE=new Type<>(ResourceLocation.parse("destiny2mod:catalog_sources"));
    public static final StreamCodec<ByteBuf,CatalogSourcePacket> CODEC=StreamCodec.composite(ByteBufCodecs.COMPOUND_TAG,CatalogSourcePacket::data,CatalogSourcePacket::new);
    public Type<? extends CustomPacketPayload> type(){return TYPE;}
    public static void handle(CatalogSourcePacket packet,IPayloadContext ctx){com.atlanticpho.destiny2mod.client.gui.CatalogSources.receive(packet.data);}
    public record Query(String item,int page,int sequence) implements CustomPacketPayload {
        public static final Type<Query> TYPE=new Type<>(ResourceLocation.parse("destiny2mod:catalog_sources_query"));
        public static final StreamCodec<ByteBuf,Query> CODEC=StreamCodec.composite(ByteBufCodecs.stringUtf8(128),Query::item,ByteBufCodecs.VAR_INT,Query::page,ByteBufCodecs.VAR_INT,Query::sequence,Query::new);
        public Type<? extends CustomPacketPayload> type(){return TYPE;}
        public static void handle(Query q,IPayloadContext ctx){
            if(!(ctx.player() instanceof net.minecraft.server.level.ServerPlayer p))return;
            var id=ResourceLocation.tryParse(q.item);if(id==null)return;var item=BuiltInRegistries.ITEM.getOptional(id);
            if(item.isEmpty()||!GuardianMenuData.catalogItem(item.get()))return;
            var rows=CatalogSourceIndex.describe(p.server,item.get());
            var quests=FtbQuestSources.describe(p,item.get());
            int total=rows.size()+quests.size();
            int pages=Math.max(1,(total+PAGE_SIZE-1)/PAGE_SIZE),page=Math.clamp(q.page,0,pages-1);
            var tag=new CompoundTag();tag.putString("Item",q.item);tag.putInt("Sequence",q.sequence);tag.putInt("Page",page);tag.putInt("Pages",pages);tag.putInt("Total",total);
            var list=new ListTag();for(int i=page*PAGE_SIZE;i<Math.min(total,(page+1)*PAGE_SIZE);i++){
                var row=i<rows.size()?rows.get(i):quests.get(i-rows.size());var t=new CompoundTag();t.putString("Kind",row.kind());t.putString("Title",Component.Serializer.toJson(row.title(),p.registryAccess()));t.putString("Detail",row.detail());t.putString("Reference",row.reference());list.add(t);
            }tag.put("Rows",list);com.atlanticpho.destiny2mod.network.NetworkHandler.sendToClientPlayer(new CatalogSourcePacket(tag),p);
}
    }
}
