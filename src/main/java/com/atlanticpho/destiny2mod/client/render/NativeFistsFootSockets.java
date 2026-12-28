package com.atlanticpho.destiny2mod.client.render;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;

/** C3ACBF pose9/10 are ABDE b_l_foot/b_r_foot. MC supplies its actual
 * already drawn sole frames, with the source local SRT still applied. The
 * MC sole frame is an explicit body-role bridge, not a captured D2 foot joint. */
final class NativeFistsFootSockets {
    static NativeSolarRoutes.Socket bind(AbstractClientPlayer actualActor,
            GuardianPoseSockets.View actualView,NativeSolarMcSpace actualSpace,int originalName) {
        Objects.requireNonNull(actualActor);Objects.requireNonNull(actualView);Objects.requireNonNull(actualSpace);
        if(originalName!=0xEAD60BB1&&originalName!=0x4226DCE0&&originalName!=0x7BF7A4CE)return null;
        var rows=NativeSolarSocketSources.require(0x80C3ACBF).named(originalName);
        return new NativeSolarRoutes.Socket(){
            public boolean componentPresent(){var mc=Minecraft.getInstance();return mc.level!=null&&actualActor.level()==mc.level&&mc.level.getEntity(actualActor.getId())==actualActor&&!actualActor.isRemoved()&&actualActor.isAlive();}
            public boolean descriptorPresent(){return true;}
            public boolean availableForMcRefresh(){
                if(!componentPresent())return false;
                return rows.stream().anyMatch(row->row.condition20()==0&&NativeSolarMcSockets.matchesCurrentDraw(actualActor,actualView,
                    row.poseSelector24()==9?GuardianPoseSockets.Socket.LEFT_FOOT:GuardianPoseSockets.Socket.RIGHT_FOOT));
            }
            public NativeSolarRoutes.SocketSample sample(int capacity,int mode){
                if(capacity<=0||!componentPresent())return new NativeSolarRoutes.SocketSample(List.of(),null);
                var values=new ArrayList<NativeSolarWork33.Pose>();
                for(var row:rows){
                    if(row.condition20()!=0)continue;
                    if(values.size()==capacity)break;
                    var socket=row.poseSelector24()==9?GuardianPoseSockets.Socket.LEFT_FOOT:GuardianPoseSockets.Socket.RIGHT_FOOT;
                    if(!NativeSolarMcSockets.matchesCurrentDraw(actualActor,actualView,socket))continue;
                    var foot=NativeSolarMcSockets.phaseHandPoseSnapshot(actualActor,actualView,socket,actualSpace);
                    if(foot.isPresent())values.add(NativeSolarSocketMath.compose(foot.get().pose(),row.local()));
                }
                return new NativeSolarRoutes.SocketSample(values,null);
            }
        };
    }
    private NativeFistsFootSockets(){}
}
