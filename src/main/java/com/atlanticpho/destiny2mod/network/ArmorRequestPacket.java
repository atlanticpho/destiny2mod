package com.atlanticpho.destiny2mod.network;
import com.atlanticpho.destiny2mod.armor.*;
import com.atlanticpho.destiny2mod.light.ModAttachmentTypes;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.*;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.minecraft.server.level.ServerPlayer;
public record ArmorRequestPacket(int operation) implements CustomPacketPayload {
    public static final Type<ArmorRequestPacket> TYPE=new Type<>(ResourceLocation.parse("destiny2mod:armor_request"));
    public static final StreamCodec<ByteBuf,ArmorRequestPacket> STREAM_CODEC=StreamCodec.composite(ByteBufCodecs.VAR_INT,ArmorRequestPacket::operation,ArmorRequestPacket::new);
    @Override public Type<? extends CustomPacketPayload> type(){return TYPE;}
    public static void handle(ArmorRequestPacket packet,IPayloadContext context) {
        if(context.player() instanceof ServerPlayer p){
            boolean chosen=p.getData(ModAttachmentTypes.CLASS_CHOSEN.get());
            String notice=execute(p,packet.operation());
            if(!chosen&&p.getData(ModAttachmentTypes.CLASS_CHOSEN.get()))GuardianMovementEvents.sync(p,notice);
            NetworkHandler.sendToClientPlayer(new ArmorStatePacket(p.getData(ModAttachmentTypes.GUARDIAN_CLASS.get()),notice),p);
        }
    }
    public static String execute(ServerPlayer p,int operation) {
        return selectClass(p,operation,false);
    }
    public static String selectClass(ServerPlayer p,int operation,boolean command) {
        if(operation==0)return "";
        if(!command && p.getData(ModAttachmentTypes.CLASS_CHOSEN.get()))return "更换职业请使用 /d2 class 职业名";
        if(command && !p.onGround())return "请站在地面上切换职业";
        if(operation<1 || operation>3 || !p.isAlive() || p.isSpectator() || p.containerMenu!=p.inventoryMenu)return "当前无法选择职业";
        return ArmorEquipment.chooseClass(p,GuardianClass.values()[operation-1])?"职业已选择":"请先卸下五槽中的 D2 护甲";
    }
}
