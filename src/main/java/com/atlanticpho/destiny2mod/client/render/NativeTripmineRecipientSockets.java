package com.atlanticpho.destiny2mod.client.render;
import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
/** Actual Guardian chest pose on this authoritative recipient. No pose on a different entity. */
final class NativeTripmineRecipientSockets {
 static NativeSolarRoutes.Socket bind(NativeTripmineGrenadePresentation.Phase phase,int name,int selector){
  if(name!=0x6DFE676D||selector!=0||phase.recipient==null)throw new IllegalArgumentException("Unknown Tripmine recipient socket");
  var rows=NativeSolarSocketSources.require(0x80C3ACBF).named(name);
  return new NativeSolarRoutes.Socket(){
   @Override public boolean componentPresent(){return target() instanceof AbstractClientPlayer;}
   @Override public boolean descriptorPresent(){return !rows.isEmpty();}
   private net.minecraft.world.entity.Entity target(){var mc=Minecraft.getInstance();var target=mc.level==null?null:mc.level.getEntity(phase.recipient.packet().targetId());return target!=null&&target.getUUID().equals(phase.recipient.packet().targetUuid())?target:null;}
   @Override public NativeSolarRoutes.SocketSample sample(int capacity,int mode){var out=new ArrayList<NativeSolarWork33.Pose>();var target=target();
    if(target instanceof AbstractClientPlayer player){
     var view=player==Minecraft.getInstance().getCameraEntity()&&Minecraft.getInstance().options.getCameraType().isFirstPerson()?GuardianPoseSockets.View.FIRST_PERSON:GuardianPoseSockets.View.THIRD_PERSON;
     var actual=NativeSolarMcSockets.phaseHandPose(player,view,GuardianPoseSockets.Socket.CHEST,phase.cast.space);
     for(var row:rows){if(out.size()>=capacity)break;if(actual.isPresent())out.add(NativeSolarSocketMath.compose(actual.orElseThrow(),row.local()));}
    }
    return new NativeSolarRoutes.SocketSample(out,phase.ownerPose);
   }
  };
 }
 private NativeTripmineRecipientSockets(){}
}
