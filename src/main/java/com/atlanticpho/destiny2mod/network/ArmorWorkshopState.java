package com.atlanticpho.destiny2mod.network;
import net.minecraft.world.item.ItemStack;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;
public record ArmorWorkshopState(int slot,ItemStack stack,int glimmer,int cores,int prisms,int alloys,boolean station,String notice) implements CustomPacketPayload {
 public static final Type<ArmorWorkshopState> TYPE=new Type<>(ResourceLocation.parse("destiny2mod:armor_workshop_state"));
 public static final StreamCodec<RegistryFriendlyByteBuf,ArmorWorkshopState> STREAM_CODEC=new StreamCodec<>(){
  public ArmorWorkshopState decode(RegistryFriendlyByteBuf b){return new ArmorWorkshopState(b.readVarInt(),ItemStack.OPTIONAL_STREAM_CODEC.decode(b),b.readVarInt(),b.readVarInt(),b.readVarInt(),b.readVarInt(),b.readBoolean(),b.readUtf(256));}
  public void encode(RegistryFriendlyByteBuf b,ArmorWorkshopState s){b.writeVarInt(s.slot);ItemStack.OPTIONAL_STREAM_CODEC.encode(b,s.stack);b.writeVarInt(s.glimmer);b.writeVarInt(s.cores);b.writeVarInt(s.prisms);b.writeVarInt(s.alloys);b.writeBoolean(s.station);b.writeUtf(s.notice,256);}
 };
 public Type<? extends CustomPacketPayload> type(){return TYPE;}
 public static void handle(ArmorWorkshopState s,IPayloadContext c){com.atlanticpho.destiny2mod.client.gui.ArmorWorkshopScreen.receive(s);}
}
