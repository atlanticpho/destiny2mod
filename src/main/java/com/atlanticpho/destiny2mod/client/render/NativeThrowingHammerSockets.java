package com.atlanticpho.destiny2mod.client.render;

import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;

/** Actual C38BC1 entity-pose locator; cast player pose22 is an explicit
 * MC right-hand scene bridge, using the already accepted rendered action. */
final class NativeThrowingHammerSockets {
    private static NativeSolarWork33.Pose flight;
    static void install(NativeSolarSourceAssets source)throws java.io.IOException{
        var bits=source.parameter("throwing_hammer_socket").getAsJsonArray("local_bits");
        float[] q=new float[4],p=new float[4];
        for(int i=0;i<4;i++){
            q[i]=Float.intBitsToFloat(Integer.parseUnsignedInt(bits.get(i).getAsString(),16));
            p[i]=Float.intBitsToFloat(Integer.parseUnsignedInt(bits.get(i+4).getAsString(),16));
        }
        flight=new NativeSolarWork33.Pose(q,p);
    }
    static void clear(){flight=null;}
    static NativeSolarRoutes.Socket bind(NativeThrowingHammerPresentation.Phase phase,int name,int selector){
        if(selector!=0)throw new IllegalArgumentException("Unselected Hammer socket selector");
        if(phase.sequence==0x80C34281&&name==0xF15FD254){
            return new NativeSolarRoutes.Socket(){
                @Override public boolean componentPresent(){return phase.cast.release!=null;}
                @Override public boolean descriptorPresent(){return true;}
                @Override public NativeSolarRoutes.SocketSample sample(int capacity,int mode){
                    if(capacity<=0)return new NativeSolarRoutes.SocketSample(List.of(),null);
                return new NativeSolarRoutes.SocketSample(List.of(NativeSolarSocketMath.compose(Objects.requireNonNull(phase.ownerPose),flight)),null);
                }
            };
        }
        if(phase.sequence==0x80D91C60&&name==0xBB30B1A8){
            var local=NativeSolarSocketSources.require(0x80C3ACBF).named(name,22).local();
            return new NativeSolarRoutes.Socket(){
                @Override public boolean componentPresent(){return phase.cast.owner instanceof AbstractClientPlayer;}
                @Override public boolean descriptorPresent(){return true;}
                @Override public NativeSolarRoutes.SocketSample sample(int capacity,int mode){
                    var actual=hand(phase);if(capacity<=0||actual.isEmpty())return new NativeSolarRoutes.SocketSample(List.of(),phase.ownerPose);
                    return new NativeSolarRoutes.SocketSample(List.of(NativeSolarSocketMath.compose(actual.orElseThrow(),local)),null);
                }
            };
        }
        throw new IllegalArgumentException("Unselected original Hammer named pose");
    }
    static Optional<NativeSolarWork33.Pose> hand(NativeThrowingHammerPresentation.Phase phase){
        if(!(phase.cast.owner instanceof AbstractClientPlayer player))return Optional.empty();
        var view=player==Minecraft.getInstance().getCameraEntity()&&Minecraft.getInstance().options.getCameraType().isFirstPerson()?GuardianPoseSockets.View.FIRST_PERSON:GuardianPoseSockets.View.THIRD_PERSON;
        return NativeSolarMcSockets.phaseHandPose(player,view,GuardianPoseSockets.Socket.RIGHT_HAND,phase.cast.space);
    }
    private NativeThrowingHammerSockets(){}
}
