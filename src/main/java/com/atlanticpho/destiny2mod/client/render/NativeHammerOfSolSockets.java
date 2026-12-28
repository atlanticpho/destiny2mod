package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.client.GuardianActionClient;
import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;

/** Own C38C27 locator and exact C3ACBF local transforms. Source pose21/22
 * correspond to explicit MC left/right hand adapters; no native rig equivalence
 * is inferred. Actual rendered capture must belong to this paid cast/action. */
final class NativeHammerOfSolSockets {
 static NativeSolarRoutes.Socket bind(NativeHammerOfSolPresentation.Phase phase,int name,int selector){
  if(selector!=0)throw new IllegalArgumentException("Unselected Hammer of Sol socket selector");
  if(phase.sequence==0x80C33606){
   var row=NativeHammerOfSolCastHeldRouteSources.HELD_SOCKET.rows().stream().filter(r->r.name28()==name&&r.poseSelector24()==0).findFirst().orElseThrow();
   return new NativeSolarRoutes.Socket(){
    @Override public boolean componentPresent(){return NativeHammerOfSolPresentation.heldSourceActive(phase.cast.id.owner(),phase.cast.id.cast());}
    @Override public boolean descriptorPresent(){return true;}
    @Override public NativeSolarRoutes.SocketSample sample(int capacity,int mode){
     if(capacity<=0||phase.ownerPose==null||!componentPresent())return new NativeSolarRoutes.SocketSample(List.of(),phase.ownerPose);
     return new NativeSolarRoutes.SocketSample(List.of(NativeSolarSocketMath.compose(phase.ownerPose,row.local())),null);
    }
   };
  }
  if(phase.sequence==0x80C3D65A){
   var row=NativeHammerOfSolAttackRouteSources.socketForSequence(phase.sequence).rows().stream().filter(r->r.name28()==name&&r.poseSelector24()==0).findFirst().orElseThrow();
   return new NativeSolarRoutes.Socket(){
    @Override public boolean componentPresent(){var release=phase.cast.event(com.atlanticpho.destiny2mod.network.HammerOfSolLifecyclePacket.RELEASE,phase.ordinal);return release!=null&&release.projectileId()==phase.projectileId;}
    @Override public boolean descriptorPresent(){return true;}
    @Override public NativeSolarRoutes.SocketSample sample(int capacity,int mode){if(capacity<=0||phase.ownerPose==null||!componentPresent())return new NativeSolarRoutes.SocketSample(List.of(),phase.ownerPose);return new NativeSolarRoutes.SocketSample(List.of(NativeSolarSocketMath.compose(phase.ownerPose,row.local())),null);}
   };
  }
  if(phase.sequence!=0x80C3D634)throw new IllegalArgumentException("Unselected Hammer of Sol source socket");
  int sourcePose=switch(name){case 0xBB30B1A8->22;case 0x98DA9A6B->21;case 0x6DFE676D->11;default->throw new IllegalArgumentException("Unselected cast named socket");};
  var local=NativeSolarSocketSources.require(0x80C3ACBF).rows().stream().filter(r->r.name28()==name&&r.poseSelector24()==sourcePose).findFirst().orElseThrow().local();
  var socket=switch(sourcePose){case 22->GuardianPoseSockets.Socket.RIGHT_HAND;case 21->GuardianPoseSockets.Socket.LEFT_HAND;default->GuardianPoseSockets.Socket.CHEST;};
  return new NativeSolarRoutes.Socket(){
   @Override public boolean componentPresent(){return phase.cast.owner instanceof AbstractClientPlayer;}
   @Override public boolean descriptorPresent(){return true;}
   @Override public NativeSolarRoutes.SocketSample sample(int capacity,int mode){
    var actual=actual(phase,socket);if(capacity<=0||actual.isEmpty())return new NativeSolarRoutes.SocketSample(List.of(),phase.ownerPose);
    return new NativeSolarRoutes.SocketSample(List.of(NativeSolarSocketMath.compose(actual.orElseThrow(),local)),null);
   }
  };
 }
 static Optional<NativeSolarWork33.Pose> hand(NativeHammerOfSolPresentation.Phase phase){return actual(phase,GuardianPoseSockets.Socket.RIGHT_HAND);}
 private static Optional<NativeSolarWork33.Pose> actual(NativeHammerOfSolPresentation.Phase phase,GuardianPoseSockets.Socket socket){
  if(!(phase.cast.owner instanceof AbstractClientPlayer player))return Optional.empty();
  var view=player==Minecraft.getInstance().getCameraEntity()&&Minecraft.getInstance().options.getCameraType().isFirstPerson()?GuardianPoseSockets.View.FIRST_PERSON:GuardianPoseSockets.View.THIRD_PERSON;
  int kind=GuardianActionClient.actionKind(player);
  if(kind!=(phase.scope==2?181:86)||!NativeSolarMcSockets.phaseHandBelongsToCast(player,view,socket,phase.actionIdentity(),kind))return Optional.empty();
  return NativeSolarMcSockets.phaseHandPose(player,view,socket,phase.cast.space);
 }
 private NativeHammerOfSolSockets(){}
}
