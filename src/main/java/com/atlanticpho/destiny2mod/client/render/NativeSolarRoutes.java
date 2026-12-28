package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.ability.NativeSolarFloatMath;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/** Owned10F0060/10EC450 route cache and E25EF0/E272E0 consumers. Unregistered. */
final class NativeSolarRoutes implements NativeSolarLightView.Routes {
    private static final int[] EXTERNAL_SLOT_2203270={0,1,2,3,0,0,0,0,1,2,0,1,0,0,1,2,3,0,1,0};
    record Group(int sourceOffset,int start,int count,int firstRoute,int routeCount,int flags) {}
    record Route(int sourceOffset,int kind,int start,int count,int flags,int name,int actorSelector) {}
    record Definition(int sequence,List<Group> groups,List<Route> routes,
                      List<NativeSolarWork33.Pose> initialPoses,List<Integer> initialFlags,
                      List<NativeSolarWork33.Pose> initialExternalPoses) {
        Definition {
            groups=List.copyOf(groups);routes=List.copyOf(routes);initialPoses=List.copyOf(initialPoses);
            initialFlags=List.copyOf(initialFlags);initialExternalPoses=List.copyOf(initialExternalPoses);
        }
    }
    static Definition read(com.google.gson.JsonObject row){
        var groups=new ArrayList<NativeSolarRoutes.Group>(row.getAsJsonArray("groups").size());
        for(var item:row.getAsJsonArray("groups")){
            var g=item.getAsJsonObject();var f=g.getAsJsonArray("fields");
            groups.add(new NativeSolarRoutes.Group(g.get("offset").getAsInt(),f.get(0).getAsInt(),f.get(1).getAsInt(),f.get(2).getAsInt(),f.get(3).getAsInt(),f.get(4).getAsInt()));
        }
        var routes=new ArrayList<NativeSolarRoutes.Route>(row.getAsJsonArray("routes").size());
        for(var item:row.getAsJsonArray("routes")){
            var r=item.getAsJsonObject();routes.add(new NativeSolarRoutes.Route(r.get("offset").getAsInt(),r.get("kind").getAsInt(),r.get("start").getAsInt(),r.get("count").getAsInt(),r.get("flags").getAsInt(),Integer.parseUnsignedInt(r.get("name").getAsString(),16),r.get("actor").getAsInt()));
        }
        var flags=new ArrayList<Integer>(row.getAsJsonArray("flags").size());
        for(var f:row.getAsJsonArray("flags"))flags.add(f.getAsInt());
        return new NativeSolarRoutes.Definition(Integer.parseUnsignedInt(row.get("sequence").getAsString(),16),groups,routes,poses(row.getAsJsonArray("poses")),flags,poses(row.getAsJsonArray("external")));
    }
    private static List<NativeSolarWork33.Pose> poses(com.google.gson.JsonArray rows){
        var result=new ArrayList<NativeSolarWork33.Pose>(rows.size());
        for(var item:rows){
            var row=item.getAsJsonArray();
            result.add(NativeSolarWork33.Pose.fromBits(
                    (int)row.get(0).getAsLong(),(int)row.get(1).getAsLong(),
                    (int)row.get(2).getAsLong(),(int)row.get(3).getAsLong(),
                    (int)row.get(4).getAsLong(),(int)row.get(5).getAsLong(),
                    (int)row.get(6).getAsLong(),(int)row.get(7).getAsLong()));
        }
        return result;
    }
    /** B9EAF0 can write a fallback pose while returning zero; preserve both. */
    record SocketSample(List<NativeSolarWork33.Pose> poses,NativeSolarWork33.Pose zeroCountPose) {
        SocketSample { poses=List.copyOf(poses); }
    }
    interface Socket {
        boolean componentPresent();
        boolean descriptorPresent();
        /** Opt-in MC posed-location transport. Existing source socket providers
         * keep the original native fallback path. A temporarily undrawn MC
         * adapter retains this route's actual cache and denies new births. */
        default boolean availableForMcRefresh(){return true;}
        SocketSample sample(int capacity,int sourceMode);
    }
    interface Inputs {
        /** Actual owner70/80 after10E87E0, including an admitted148 pose interface. */
        NativeSolarWork33.Pose ownerPose();
        /** The actual entity2C pose revision48; component owner identity is separate. */
        int entityPoseRevision48();
        /** E26D20/B9F230, named original socket with selector0 (kinds2/4) or1 (kind3). */
        Socket bindSocket(int originalName,int originalSelector);
        /** Actual278370/actor254/2724D0 result; null is the source absent branch. */
        float[] actorAttachmentPosition();
        /** E27787 ->141AFF0 -> scene interface+68. A separate actual view
         * provider, never the owner frame or an offline zero global. */
        default NativeSolarWork33.Pose sceneInterfacePose(int sourceMode){
            throw new IllegalStateException("Source route5 requires its actual scene interface pose");
        }
    }

    private final Definition definition;
    private final Inputs inputs;
    private final NativeSolarFloatMath math;
    private final NativeSolarWork33.Pose[] poses, external;
    private final int[] flags;
    private final Socket[] sockets;
    private int cachedRevision2D0=-1;
    private int externalWritten60;

    NativeSolarRoutes(Definition source,Inputs actualInputs,NativeSolarFloatMath originalMath) {
        definition=Objects.requireNonNull(source);inputs=Objects.requireNonNull(actualInputs);
        math=Objects.requireNonNull(originalMath);
        poses=source.initialPoses().toArray(NativeSolarWork33.Pose[]::new);
        external=source.initialExternalPoses().toArray(NativeSolarWork33.Pose[]::new);
        var initialFlags=source.initialFlags();
        flags=new int[initialFlags.size()];
        for(int i=0;i<flags.length;i++)flags[i]=initialFlags.get(i);
        sockets=new Socket[source.routes().size()];
        rebindSockets();
    }

    /**10EDD30 also invalidates2D0; socket rebind is independent of view sampling. */
    void rebindSockets() {
        for(int i=0;i<sockets.length;i++) {
            Route row=definition.routes().get(i);
            if(row.kind()==2 || row.kind()==3 || row.kind()==4)
                sockets[i]=Objects.requireNonNull(inputs.bindSocket(row.name(),row.kind()==3?1:0));
        }
        cachedRevision2D0=-1;
    }

    /**10EDBE0/E26ED0;10F0CC0 invokes this for each actual9479 owner on an actor. */
    void storeOriginalExternalPose(int selector,NativeSolarWork33.Pose pose) {
        if(selector<0 || selector>=EXTERNAL_SLOT_2203270.length)throw new IllegalArgumentException("Source external selector outside2203270 table");
        int slot=EXTERNAL_SLOT_2203270[selector];
        if(slot<external.length) {
            externalWritten60|=1<<selector;
            external[slot]=Objects.requireNonNull(pose);
        }
        cachedRevision2D0=-1;
    }
    /**1627520 called by10EAF00 on a previously initialized sequence owner. */
    void clearExternalPublicationMask() { externalWritten60=0; }
    int originalCachedRevision2D0() { return cachedRevision2D0; }

    boolean awaitingModelDraw(int selector){
        var group=definition.groups().get(selector);
        for(int i=group.firstRoute();i<group.firstRoute()+group.routeCount();i++){
            var socket=sockets[i];
            if(socket!=null&&socket.descriptorPresent()&&!socket.availableForMcRefresh())return true;
        }
        return false;
    }

    /**459780; all owned route selectors areFF, so E27080 visits every row. */
    void refreshOriginalCache() {
        int revision=inputs.entityPoseRevision48();
        if(revision==cachedRevision2D0)return;
        for(int i=0;i<definition.routes().size();i++) refresh(i);
        cachedRevision2D0=revision;
    }

    /** 772E54 and 76CAA8 each request one cached pose and read its position without
     * testing the particle-valid flag. An undrawn matching model joint still has no MC sample. */
    NativeSolarLightView.RoutedPose screenPlacement(int selector,int mode){
        if(awaitingModelDraw(selector))return new NativeSolarLightView.RoutedPose(0,0,null);
        refreshOriginalCache();
        var pose=first(selector,mode);
        return pose==null?new NativeSolarLightView.RoutedPose(0,0,null):pose;
    }
    /**10F0060 refreshes first;10EC450 below deliberately does not. */
    List<NativeSolarLightView.RoutedPose> refreshed(int selector,int mode,int capacity) {
        refreshOriginalCache();return query(selector,mode,capacity);
    }
    @Override public NativeSolarLightView.RoutedPose resolve(int selector,int mode) {
        var result=first(selector,mode);
        //The light callers do not initialize their output flag word before
        //10EC450. Never manufacture a pose/flag value if the source wrote none.
        if(result==null)throw new IllegalStateException("Original light route produced no initialized output");
        return result;
    }
    private NativeSolarLightView.RoutedPose first(int selector,int mode){
        var group=definition.groups().get(selector);
        if((group.flags()&((mode&1)!=0?8:16))!=0){
            int i=group.start();
            return group.count()==0?null:routed(flags[i],poses[i]);
        }
        var rows=query(selector,mode,1);
        return rows.isEmpty()?null:rows.getFirst();
    }

    List<NativeSolarLightView.RoutedPose> query(int selector,int mode,int capacity) {
        if(capacity<0)throw new IllegalArgumentException("Negative source capacity");
        Group group=definition.groups().get(selector);
        int cacheBit=(mode&1)!=0?8:16;
        List<NativeSolarLightView.RoutedPose> result=new ArrayList<>();
        if((group.flags()&cacheBit)!=0) {
            copy(result,group.start(),Math.min(group.count(),capacity));return List.copyOf(result);
        }
        for(int i=group.firstRoute();i<group.firstRoute()+group.routeCount() && result.size()<capacity;i++) {
            Route row=definition.routes().get(i);int count=Math.min(row.count(),capacity-result.size());
            if((row.flags()&cacheBit)!=0 || row.kind()==4 && (mode&1)==0)copy(result,row.start(),count);
            else if(row.kind()==3 || row.kind()==4) {
                Socket socket=sockets[i];
                if(!socket.componentPresent() || !socket.descriptorPresent())continue;
                SocketSample sample=socket.sample(count,3);
                if(sample.poses().size()>count)throw new IllegalStateException("Source socket exceeded capacity");
                for(int k=0;k<count;k++) {
                    int sourceFlags=flags[row.start()+k];
                    if(k<sample.poses().size())result.add(routed(sourceFlags|0x101,sample.poses().get(k)));
                    else result.add(routed(sourceFlags&0x1FE,null));
                }
            } else if(row.kind()==25&&(mode&2)==0){
                // E2799E/E279F9 samples the current external target at query time.
                for(int k=0;k<count;k++)result.add(routed(flags[row.start()+k]|1,external[0]));
            } else if(row.kind()==5){
                // E27787/E27814 writes one pose and copies this route's flag
                // word. The refresh/rebind switches deliberately do nothing.
                if(count>0)result.add(routed(flags[row.start()],inputs.sceneInterfacePose(mode)));
            } else throw new IllegalStateException("Untranslated non-owned uncached route kind"+row.kind());
        }
        return List.copyOf(result);
    }

    private void refresh(int index) {
        Route row=definition.routes().get(index);
        switch(row.kind()) {
            case 0 -> repeat(row,inputs.ownerPose());
            case 1 -> repeat(row,NativeSolarWork33.Pose.IDENTITY);
            case 2,3,4 -> {
                if(!sockets[index].availableForMcRefresh()){
                    for(int j=0;j<row.count();j++)flags[row.start()+j]&=0xFFFE;
                    break; // Retain the existing source cache; do not manufacture a native fallback pose.
                }
                SocketSample sample=sockets[index].sample(row.count(),row.kind()==3?1:0);
                int found=sample.poses().size();
                if(found>row.count())throw new IllegalStateException("Source socket exceeded capacity");
                if(found==0 && row.kind()!=3)poses[row.start()]=Objects.requireNonNull(sample.zeroCountPose());
                for(int j=0;j<found;j++){poses[row.start()+j]=sample.poses().get(j);flags[row.start()+j]|=1;}
                for(int j=found;j<row.count();j++)flags[row.start()+j]&=0xFFFE;
            }
            case 5 -> { /* E26CB0[5]=E26948: retain the source cache template. */ }
            case 9 -> {
                NativeSolarWork33.Pose pose=inputs.ownerPose();float[] position=pose.positionScale();
                float[] attachment=inputs.actorAttachmentPosition();
                if(attachment!=null)for(int i=0;i<3;i++)position[i]=attachment[i];
                repeat(row,new NativeSolarWork33.Pose(pose.rotation(),position));
            }
            case 10,11,12 -> {
                NativeSolarWork33.Pose pose=inputs.ownerPose();float[][] axes=NativeSolarRouteMath.axes(pose.rotation());
                float[][] selected;
                if(row.kind()==10)selected=new float[][]{negative(axes[0]),negative(axes[1])};
                else if(row.kind()==11)selected=NativeSolarRouteMath.kind11Axes(axes[0],axes[1]);
                else selected=NativeSolarRouteMath.kind12Axes(axes[0],axes[1]);
                repeat(row,new NativeSolarWork33.Pose(NativeSolarSpawnTransform.fromOriginalFirstTwoAxes(selected[0],selected[1],math),pose.positionScale()));
            }
            // E26CB0 dispatches these route kinds to E268B1.
            case 13,14,15,16,25 -> {repeat(row,external[(row.kind()-13)&3]);for(int i=0;i<row.count();i++)flags[row.start()+i]|=1;}
            default -> throw new IllegalStateException("Untranslated owned source route"+row.kind());
        }
        if((row.flags()&128)!=0)for(int i=row.start();i<row.start()+row.count();i++) {
            if((flags[i]&1)==0)continue;
            float[][] axes=NativeSolarRouteMath.uprightAxes(poses[i].rotation());
            poses[i]=new NativeSolarWork33.Pose(NativeSolarSpawnTransform.fromOriginalFirstTwoAxes(axes[0],axes[1],math),poses[i].positionScale());
        }
    }
    private void repeat(Route row,NativeSolarWork33.Pose pose) { for(int i=0;i<row.count();i++)poses[row.start()+i]=pose; }
    private void copy(List<NativeSolarLightView.RoutedPose> result,int start,int count) {
        for(int i=0;i<count;i++)result.add(routed(flags[start+i],poses[start+i]));
    }
    private static NativeSolarLightView.RoutedPose routed(int flags,NativeSolarWork33.Pose pose) {
        return new NativeSolarLightView.RoutedPose(flags&255,(flags>>>8)&255,pose);
    }
    private static float[] negative(float[] a) { return new float[]{0.0f-a[0],0.0f-a[1],0.0f-a[2],0.0f-a[3]}; }
}
