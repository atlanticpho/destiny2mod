package com.atlanticpho.destiny2mod.client.render;

import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;

/** Named source chest route on the actual accepted MC posed model. The action
 * creation frame uses the existing rendered right-hand bridge; no camera pose
 * or zero-position substitute is admitted when that capture is unavailable. */
final class NativeHammerStrikeSockets {
    static Optional<NativeSolarWork33.Pose> hand(NativeHammerStrikePresentation.Phase p){return capture(p,GuardianPoseSockets.Socket.RIGHT_HAND);}
    private static Optional<NativeSolarWork33.Pose> capture(NativeHammerStrikePresentation.Phase p,GuardianPoseSockets.Socket socket){if(!(p.cast.owner instanceof AbstractClientPlayer player))return Optional.empty();var mc=Minecraft.getInstance();var view=player==mc.getCameraEntity()&&mc.options.getCameraType().isFirstPerson()?GuardianPoseSockets.View.FIRST_PERSON:GuardianPoseSockets.View.THIRD_PERSON;if(!p.cast.started&&!NativeSolarMcSockets.phaseHandBelongsToCast(player,view,socket,p.cast.id.cast(),
                com.atlanticpho.destiny2mod.client.GuardianActionClient.actionKind(player)))return Optional.empty();
        return NativeSolarMcSockets.phaseHandPose(player,view,socket,p.cast.space);}
    static NativeSolarRoutes.Socket bind(NativeHammerStrikePresentation.Phase p,int name,int selector){if(name!=0x6DFE676D||selector!=0)throw new IllegalArgumentException("Unselected Hammer Strike socket");var rows=NativeSolarSocketSources.require(0x80C3ACBF).rows().stream().filter(r->r.name28()==name).toList();return new NativeSolarRoutes.Socket(){@Override public boolean componentPresent(){return p.cast.owner instanceof AbstractClientPlayer;}@Override public boolean descriptorPresent(){return !rows.isEmpty();}@Override public NativeSolarRoutes.SocketSample sample(int capacity,int mode){var out=new ArrayList<NativeSolarWork33.Pose>();for(var row:rows){if(out.size()>=capacity)break;var actual=capture(p,GuardianPoseSockets.Socket.CHEST);if(actual.isPresent())out.add(NativeSolarSocketMath.compose(actual.orElseThrow(),row.local()));}return new NativeSolarRoutes.SocketSample(out,p.ownerPose);}};}
    private NativeHammerStrikeSockets(){}
}
