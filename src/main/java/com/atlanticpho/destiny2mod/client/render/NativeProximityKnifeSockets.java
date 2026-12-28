package com.atlanticpho.destiny2mod.client.render;

import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;

/** Actual C34648 named rows on the real rigid carrier. A vanilla target has
 * no819C provider; retain B9F230's zero-count owner fallback in that case. */
final class NativeProximityKnifeSockets {
    static NativeSolarRoutes.Socket bind(NativeProximityKnifePresentation.Phase phase,int name,int selector){
        var row=phase.scope==1?NativeProximityKnifeRouteSources.SOCKET.named(name,0):null;
        var local=phase.scope==0&&name==0xBB30B1A8?NativeSolarSocketSources.require(0x80C3ACBF).named(name,22).local():null;
        return new NativeSolarRoutes.Socket(){
            @Override public boolean componentPresent(){return row!=null||phase.scope==0&&name==0xBB30B1A8;}
            @Override public boolean descriptorPresent(){return componentPresent();}
            @Override public NativeSolarRoutes.SocketSample sample(int capacity,int mode){
                var owner=Objects.requireNonNull(phase.ownerPose);
                if(capacity<=0)return new NativeSolarRoutes.SocketSample(List.of(),owner);
                if(row!=null)return new NativeSolarRoutes.SocketSample(List.of(NativeSolarSocketMath.compose(owner,row.local())),null);
                if(local!=null){return new NativeSolarRoutes.SocketSample(List.of(NativeSolarSocketMath.compose(owner,local)),null);}
                return new NativeSolarRoutes.SocketSample(List.of(),owner);
            }
        };
    }
    static Optional<NativeSolarWork33.Pose> hand(NativeProximityKnifePresentation.Phase phase){
        if(!(phase.cast.owner instanceof AbstractClientPlayer player))return Optional.empty();
        var view=player==Minecraft.getInstance().getCameraEntity()&&Minecraft.getInstance().options.getCameraType().isFirstPerson()?GuardianPoseSockets.View.FIRST_PERSON:GuardianPoseSockets.View.THIRD_PERSON;
        return NativeSolarMcSockets.phaseHandPose(player,view,GuardianPoseSockets.Socket.RIGHT_HAND,phase.cast.space);
    }
    private NativeProximityKnifeSockets(){}
}
