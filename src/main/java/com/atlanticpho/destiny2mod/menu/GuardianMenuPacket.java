package com.atlanticpho.destiny2mod.menu;
import io.netty.buffer.ByteBuf;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.codec.*;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;
public record GuardianMenuPacket(CompoundTag data) implements CustomPacketPayload {
    public static final Type<GuardianMenuPacket> TYPE=new Type<>(ResourceLocation.parse("destiny2mod:guardian_menu"));
    public static final StreamCodec<ByteBuf,GuardianMenuPacket> CODEC=StreamCodec.composite(ByteBufCodecs.COMPOUND_TAG,GuardianMenuPacket::data,GuardianMenuPacket::new);
    public Type<? extends CustomPacketPayload> type(){return TYPE;}
    private static final java.util.Set<String> OVERVIEW=java.util.Set.of("Glimmer","Dust","Light","Cap","Discovered");
    /** Packets contain complete values for the overview fields they name.
     * A wallet change must not erase the independently delivered discovery list. */
    public static CompoundTag mergeOverview(CompoundTag current,CompoundTag update){
        var result=new CompoundTag();
        if(current!=null)for(String key:current.getAllKeys())
            if(!update.contains(key)||!OVERVIEW.contains(key))result.put(key,current.get(key).copy());
        for(String key:OVERVIEW)
            if(update.contains(key))result.put(key,update.get(key).copy());
        return result;
    }
    public static void handle(GuardianMenuPacket packet,IPayloadContext ctx){com.atlanticpho.destiny2mod.client.gui.GuardianMenuSession.receive(packet.data());}
    /** The client can request an owned ID only. No grant fields are accepted. */
    public record EquipNamecard(String id) implements CustomPacketPayload {
        public static final Type<EquipNamecard> TYPE=new Type<>(ResourceLocation.parse("destiny2mod:equip_namecard"));
        public static final StreamCodec<ByteBuf,EquipNamecard> CODEC=StreamCodec.composite(
                ByteBufCodecs.stringUtf8(64),EquipNamecard::id,EquipNamecard::new);
        public Type<? extends CustomPacketPayload> type(){return TYPE;}
        public static void handle(EquipNamecard packet,IPayloadContext ctx){
            if(ctx.player() instanceof net.minecraft.server.level.ServerPlayer p)
                GuardianMenuData.equipCard(p,packet.id());
        }
    }
    /** -1 releases the visible view, 0 opens the overview, 1 opens the vault. */
    public record Query(int scope) implements CustomPacketPayload {
        public static final Type<Query> TYPE=new Type<>(ResourceLocation.parse("destiny2mod:guardian_menu_query"));
        public static final StreamCodec<ByteBuf,Query> CODEC=StreamCodec.composite(ByteBufCodecs.VAR_INT,Query::scope,Query::new);
        public Type<? extends CustomPacketPayload> type(){return TYPE;}
        public static void handle(Query packet,IPayloadContext ctx){if(ctx.player() instanceof net.minecraft.server.level.ServerPlayer p)GuardianMenuData.query(p,packet.scope());}
    }
}
