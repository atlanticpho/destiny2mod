package com.atlanticpho.destiny2mod.network;
import com.atlanticpho.destiny2mod.armor.*;
import com.atlanticpho.destiny2mod.component.ModDataComponents;
import com.atlanticpho.destiny2mod.workshop.Workshop;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.*;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;
public record ArmorWorkshopRequest(int slot,String id,int revision,int operation,int argument,int donor) implements CustomPacketPayload {
 public static final Type<ArmorWorkshopRequest> TYPE=new Type<>(ResourceLocation.parse("destiny2mod:armor_workshop_request"));
 public static final StreamCodec<ByteBuf,ArmorWorkshopRequest> STREAM_CODEC=StreamCodec.composite(ByteBufCodecs.VAR_INT,ArmorWorkshopRequest::slot,ByteBufCodecs.stringUtf8(64),ArmorWorkshopRequest::id,ByteBufCodecs.VAR_INT,ArmorWorkshopRequest::revision,ByteBufCodecs.VAR_INT,ArmorWorkshopRequest::operation,ByteBufCodecs.VAR_INT,ArmorWorkshopRequest::argument,ByteBufCodecs.VAR_INT,ArmorWorkshopRequest::donor,ArmorWorkshopRequest::new);
 public Type<? extends CustomPacketPayload> type(){return TYPE;}
 public static void handle(ArmorWorkshopRequest q,IPayloadContext ctx){if(ctx.player() instanceof ServerPlayer p){
  var notice=ArmorWorkshop.execute(p,q.slot,q.id,q.revision,q.operation,q.argument,q.donor);
  var s=ArmorWorkshop.stack(p,q.slot);
  var core=Workshop.material("enhancement_core");
  var prism=Workshop.material("enhancement_prism");
  var alloy=Workshop.material("ascendant_alloy");
  int cores=0,prisms=0,alloys=0;
  var inventory=p.getInventory();
  for(int i=0;i<inventory.getContainerSize();i++){
      var item=inventory.getItem(i);
      if(item.is(core))cores+=item.getCount();
      else if(item.is(prism))prisms+=item.getCount();
      else if(item.is(alloy))alloys+=item.getCount();
  }
  NetworkHandler.sendToClientPlayer(new ArmorWorkshopState(q.slot,s.copy(),Workshop.balance(p),
          cores,prisms,alloys,Workshop.nearStation(p),notice),p);
 }}
}
