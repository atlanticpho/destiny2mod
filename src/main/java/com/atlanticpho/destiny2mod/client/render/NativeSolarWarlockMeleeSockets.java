package com.atlanticpho.destiny2mod.client.render;

import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;

/** Source named routes with explicit MC attachments on the accepted real action.
 * ABDE12/14 correspondence remains unknown; MC left/right hand are adapters. */
final class NativeSolarWarlockMeleeSockets {
    static Optional<NativeSolarWork33.Pose> hand(NativeSolarWarlockMeleePresentation.Phase phase){return capture(phase,GuardianPoseSockets.Socket.RIGHT_HAND);}
    private static Optional<NativeSolarWork33.Pose> capture(NativeSolarWarlockMeleePresentation.Phase phase,GuardianPoseSockets.Socket socket){if(!(phase.cast.owner instanceof AbstractClientPlayer player))return Optional.empty();var view=player==Minecraft.getInstance().getCameraEntity()&&Minecraft.getInstance().options.getCameraType().isFirstPerson()?GuardianPoseSockets.View.FIRST_PERSON:GuardianPoseSockets.View.THIRD_PERSON;int action=phase.cast.accepted.inventoryHash()==com.atlanticpho.destiny2mod.network.SolarWarlockMeleeLifecyclePacket.CELESTIAL?64:65;if(!NativeSolarMcSockets.phaseHandBelongsToCast(player,view,socket,phase.cast.id.cast(),action))return Optional.empty();return NativeSolarMcSockets.phaseHandPose(player,view,socket,phase.cast.space);}
    static NativeSolarRoutes.Socket bind(NativeSolarWarlockMeleePresentation.Phase phase,int name,int selector){if(selector<0||selector>1||name!=0xBB30B1A8&&name!=0x0EAB1902&&name!=0x6DFE676D)throw new IllegalArgumentException("Unselected Warlock melee named route");var source=NativeSolarSocketSources.require(0x80C3ACBF).named(name);return new NativeSolarRoutes.Socket(){@Override public boolean componentPresent(){return phase.cast.owner instanceof AbstractClientPlayer;}@Override public boolean descriptorPresent(){return !source.isEmpty();}@Override public NativeSolarRoutes.SocketSample sample(int capacity,int mode){var result=new ArrayList<NativeSolarWork33.Pose>();for(var row:source){if(result.size()>=capacity)break;var socket=name==0x6DFE676D?GuardianPoseSockets.Socket.CHEST:name==0x0EAB1902&&row.poseSelector24()==14?GuardianPoseSockets.Socket.LEFT_HAND:GuardianPoseSockets.Socket.RIGHT_HAND;var actual=capture(phase,socket);if(actual.isEmpty())continue;result.add(NativeSolarSocketMath.compose(actual.orElseThrow(),row.local()));}return new NativeSolarRoutes.SocketSample(result,phase.ownerPose);}};}
    private NativeSolarWarlockMeleeSockets(){}
}
