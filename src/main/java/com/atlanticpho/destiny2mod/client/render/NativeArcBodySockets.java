package com.atlanticpho.destiny2mod.client.render;

import java.util.ArrayList;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;

/** Selected Guardian 819C locator rows evaluated on the player pose published for this draw. */
final class NativeArcBodySockets {
    private NativeArcBodySockets() {}

    private static GuardianPoseSockets.Socket joint(int index) {
        return switch(index) {
            case 9 -> GuardianPoseSockets.Socket.LEFT_FOOT;
            case 10 -> GuardianPoseSockets.Socket.RIGHT_FOOT;
            case 11 -> GuardianPoseSockets.Socket.CHEST;
            // ABDE joints 12 and 14 parent the left and right upper arms (15 and 17).
            case 12 -> GuardianPoseSockets.Socket.LEFT_SHOULDER;
            case 14 -> GuardianPoseSockets.Socket.RIGHT_SHOULDER;
            // 6EB21EE9 selects ABDE 16 at Z=1.63, between the upper chest
            // and joint 18. The MC head pivot is at the base of the neck.
            case 16,18 -> GuardianPoseSockets.Socket.HEAD;
            case 21 -> GuardianPoseSockets.Socket.LEFT_HAND;
            case 22 -> GuardianPoseSockets.Socket.RIGHT_HAND;
            // ABDE contact joints CAA7BCC3 / EF4BAB19 below wrists 21 / 22.
            case 23 -> GuardianPoseSockets.Socket.LEFT_PALM;
            case 24 -> GuardianPoseSockets.Socket.RIGHT_PALM;
            default -> throw new IllegalArgumentException("Unmapped Guardian body locator joint "+index);
        };
    }

    static NativeSolarRoutes.Socket bind(AbstractClientPlayer player, NativeSolarMcSpace space, int name, java.util.function.Supplier<NativeSolarWork33.Pose> root,long cast,int action) {
        var rows=NativeSolarSocketSources.require(0x80C3ACBF).rows();
        int lo=0,hi=rows.size();
        while(lo<hi){int mid=(lo+hi)>>>1;if(Integer.compareUnsigned(rows.get(mid).name28(),name)<0)lo=mid+1;else hi=mid;}
        int first=lo;
        while(lo<rows.size()&&rows.get(lo).name28()==name)lo++;
        int end=lo;
        while(first<end&&rows.get(first).condition20()!=0)first++;
        int begin=first;
        // Directional dodges publish the same instance as the paid action. Tie the
        // first usable draw to that instance, then let an attached body follow its ordinary pose.
        int currentAction=com.atlanticpho.destiny2mod.client.GuardianActionClient.actionInstance(player)==cast
                ?com.atlanticpho.destiny2mod.client.GuardianActionClient.actionKind(player):0;
        return new NativeSolarRoutes.Socket() {
            private boolean awaitingFirstAction=action==0&&currentAction>0;
            private GuardianPoseSockets.View view() {
                var mc=Minecraft.getInstance();
                return mc.getCameraEntity()==player&&mc.options.getCameraType().isFirstPerson()
                        ?GuardianPoseSockets.View.FIRST_PERSON:GuardianPoseSockets.View.THIRD_PERSON;
            }
            private boolean hasPose(GuardianPoseSockets.View view,GuardianPoseSockets.Socket socket){
                if(action!=0)return NativeSolarMcSockets.phaseHandBelongsToCast(player,view,socket,cast,action);
                if(awaitingFirstAction){
                    // This latch belongs to the initial action, not to the
                    // attached body's lifetime. That action may finish while
                    // its third-person model is hidden; it cannot publish a
                    // first draw afterwards. The current draw still has to
                    // match the current action below.
                    boolean initialActionLive=com.atlanticpho.destiny2mod.client.GuardianActionClient.actionInstance(player)==cast
                            &&com.atlanticpho.destiny2mod.client.GuardianActionClient.actionKind(player)==currentAction;
                    if(initialActionLive&&!NativeSolarMcSockets.phaseHandBelongsToCast(player,view,socket,cast,currentAction))return false;
                    awaitingFirstAction=false;
                }
                return NativeSolarMcSockets.matchesCurrentDraw(player,view,socket);
            }
            public boolean componentPresent(){return !player.isRemoved();}
            public boolean descriptorPresent(){return begin<end;}
            public boolean availableForMcRefresh(){
                // B9EAF0 writes the actor frame with count zero for a missing named marker.
                if(begin==end)return true;
                var view=view();
                for(int i=begin;i<end;i++){
                    var row=rows.get(i);
                    if(row.condition20()==0&&(row.poseSelector24()==0||hasPose(view,joint(row.poseSelector24()))))return true;
                }
                return false;
            }
            public NativeSolarRoutes.SocketSample sample(int capacity,int mode){
                var view=view();
                var samples=new ArrayList<NativeSolarWork33.Pose>(Math.min(capacity,end-begin));
                for(int i=begin;i<end;i++){
                    var row=rows.get(i);
                    if(row.condition20()!=0)continue;
                    if(samples.size()>=capacity)break;
                    if(row.poseSelector24()==0){
                        samples.add(NativeSolarSocketMath.compose(root.get(),row.local()));
                        continue;
                    }
                    var socket=joint(row.poseSelector24());
                    if(hasPose(view,socket)){
                        var pose=NativeSolarMcSockets.phaseHandPose(player,view,socket,space);
                        if(pose.isPresent())samples.add(NativeSolarSocketMath.compose(pose.get(),row.local()));
                    }
                }
                return new NativeSolarRoutes.SocketSample(samples,samples.isEmpty()?root.get():null);
            }
        };
    }
}
