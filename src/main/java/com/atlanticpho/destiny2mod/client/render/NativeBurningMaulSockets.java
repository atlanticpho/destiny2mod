package com.atlanticpho.destiny2mod.client.render;
import com.atlanticpho.destiny2mod.client.GuardianActionClient;
import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;
/** Source names retain original C3ACBF local transforms. MC hand/chest are
 * explicit final-render retargets; source rig compatibility is not inferred. */
final class NativeBurningMaulSockets {
 static NativeSolarWork33.Pose root(NativeBurningMaulPresentation.Phase p){
  var mc=Minecraft.getInstance();float partial=mc.getTimer().getGameTimeDeltaPartialTick(false);
  Vec3 actual=p.cast.owner.getPosition(partial);var v=p.cast.space.positionFromMc(actual);
  var direction=p.cast.space.directionFromMc(p.cast.owner.getLookAngle().multiply(1,0,1)).normalize();
  var q=direction.lengthSqr()<1e-9?new Quaternionf():new Quaternionf().rotationTo(1,0,0,(float)direction.x,(float)direction.y,(float)direction.z);
  return new NativeSolarWork33.Pose(q.x,q.y,q.z,q.w, (float)v.x,(float)v.y,(float)v.z,1);
 }
 static NativeSolarRoutes.Socket bind(NativeBurningMaulPresentation.Phase phase,int name,int selector){
  if(selector!=0)throw new IllegalArgumentException("Unselected Maul source socket selector");
  int sourcePose=switch(name){case 0x973771A3->0;case 0x6DFE676D->11;case 0xBB30B1A8->22;case 0x98DA9A6B->21;default->throw new IllegalArgumentException("Unselected Maul socket "+Integer.toHexString(name));};
  var local=NativeSolarSocketSources.require(0x80C3ACBF).rows().stream().filter(r->r.name28()==name&&r.poseSelector24()==sourcePose).findFirst().orElseThrow().local();
  return new NativeSolarRoutes.Socket(){
   @Override public boolean componentPresent(){return phase.cast.owner instanceof AbstractClientPlayer;}
   @Override public boolean descriptorPresent(){return true;}
   @Override public NativeSolarRoutes.SocketSample sample(int capacity,int mode){
    if(capacity<=0)return new NativeSolarRoutes.SocketSample(List.of(),phase.ownerPose);
    if(sourcePose==0)return new NativeSolarRoutes.SocketSample(List.of(NativeSolarSocketMath.compose(root(phase),local)),null);
    if(!(phase.cast.owner instanceof AbstractClientPlayer player))return new NativeSolarRoutes.SocketSample(List.of(),phase.ownerPose);
    var view=player==Minecraft.getInstance().getCameraEntity()&&Minecraft.getInstance().options.getCameraType().isFirstPerson()?GuardianPoseSockets.View.FIRST_PERSON:GuardianPoseSockets.View.THIRD_PERSON;
    var socket=switch(sourcePose){case 22->GuardianPoseSockets.Socket.RIGHT_HAND;case 21->GuardianPoseSockets.Socket.LEFT_HAND;default->GuardianPoseSockets.Socket.CHEST;};
    // Each source phase reads its actual paid body draw. The attack has an
    // independent identity and must not reuse the119 cast-end hand frame.
    int action=phase.sourceAction==0?119:phase.sourceAction;long identity=phase.sourceAttack==0?phase.cast.id.cast():phase.sourceAttack;
    boolean roaming=phase.sequence==0x80C3B374&&phase.cast.mode6F0()==2
        &&NativeBurningMaulHeldSource.ready(player.getId(),phase.cast.id.cast());
    // The sustained body follows the actual current paid roaming draw, also
    // at idle0/0. It must not require the already-finished short119 action.
    boolean actual=roaming?NativeSolarMcSockets.matchesCurrentDraw(player,view,socket)
        :GuardianActionClient.actionKind(player)==action&&NativeSolarMcSockets.phaseHandBelongsToCast(player,view,socket,identity,action);
    if(!actual)return new NativeSolarRoutes.SocketSample(List.of(),phase.ownerPose);
    var pose=NativeSolarMcSockets.phaseHandPose(player,view,socket,phase.cast.space);
    return pose.isEmpty()?new NativeSolarRoutes.SocketSample(List.of(),phase.ownerPose):new NativeSolarRoutes.SocketSample(List.of(NativeSolarSocketMath.compose(pose.orElseThrow(),local)),null);
   }
  };
 }
 private NativeBurningMaulSockets(){}
}
