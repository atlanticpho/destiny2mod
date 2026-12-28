package com.atlanticpho.destiny2mod.mobility;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;
public record MobilityRequest(int action,int forward,int turn,boolean boost,boolean brake,int dodge) implements CustomPacketPayload {
 public MobilityRequest(int action,int forward,int turn,boolean boost){this(action,forward,turn,boost,false,0);}
 public static final int SUMMON=0,RECALL=1,INPUT=2,DISMOUNT=3,GESTURE=4,FIRE=5;
 public static final Type<MobilityRequest> TYPE=new Type<>(ResourceLocation.parse("destiny2mod:mobility"));
 public static final StreamCodec<RegistryFriendlyByteBuf,MobilityRequest> CODEC=StreamCodec.of((b,p)->{b.writeByte(p.action);b.writeByte(p.forward);b.writeByte(p.turn);b.writeBoolean(p.boost);b.writeBoolean(p.brake);b.writeByte(p.dodge);},b->new MobilityRequest(b.readUnsignedByte(),b.readByte(),b.readByte(),b.readBoolean(),b.readBoolean(),b.readByte()));
 @Override public Type<? extends CustomPacketPayload> type(){return TYPE;}
 public static void handle(MobilityRequest request,IPayloadContext context){if(context.player() instanceof ServerPlayer p)MobilityService.request(p,request);}
}
