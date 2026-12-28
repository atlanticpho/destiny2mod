package com.atlanticpho.destiny2mod.client.render;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/** Actual819C/8202 named-row queries and cached descriptors. Unregistered. */
final class NativeSolarSockets {
    static final int EMPTY_NAME=0x811C9DC5;
    record Row(int sourceOffset,int condition20,int poseSelector24,int name28,
               NativeSolarWork33.Pose local) {}
    record PoseRequirement(int count,int format,int flags) {}
    record Definition(int componentTag,int sourceRowSchema,int sourceName,PoseRequirement requirement,
                      List<Row> rows,java.util.Map<Integer,List<Row>> named) {
        Definition(int componentTag,int sourceRowSchema,int sourceName,PoseRequirement requirement,List<Row> rows){
            this(componentTag,sourceRowSchema,sourceName,requirement,List.copyOf(rows),group(rows));
        }
        private static java.util.Map<Integer,List<Row>> group(List<Row> rows){
            var result=new java.util.HashMap<Integer,List<Row>>();
            for(var row:rows)result.computeIfAbsent(row.name28(),ignored->new ArrayList<>()).add(row);
            result.replaceAll((name,group)->List.copyOf(group));
            return java.util.Map.copyOf(result);
        }
        List<Row> named(int name){return named.getOrDefault(name,List.of());}
        Row named(int name,int selector){
            for(var row:named(name))if(row.poseSelector24()==selector)return row;
            return null;
        }
    }
    interface PoseProvider {
        /**233ED0 validates the actual9A9D source requirement before publication. */
        boolean admitsOriginal(PoseRequirement requirement);
        /** Actual bound9A9D interface:6D1F40, orF427A0 for option bit4. */
        NativeSolarWork33.Pose readOriginalPose(int selector,int originalMode,boolean alternateF427A0);
    }
    interface Scene {
        /** Actual635DF0(actor,3) query:819E through819C getterCE9560. */
        Model originalSocketComponent(int actualEntity);
        /**1646550/B9D2B0 use C0/decryptedD0, without79C230 adjustment. */
        NativeSolarWork33.Pose originalEntityPose(int actualEntity);
        /** ActualD7470 result for the model component owner24. */
        boolean originalComponentOwnerInactive(int actualComponentOwner);
        /** DEE10 reads this component header20-relative bitset, not actor9779 tags. */
        boolean originalRootBit(int actualComponentOwner,int actualComponentTag,int originalIndex);
        int originalEntityFlags4(int actualEntity);
        /** B9E110 tail-calls10F0210 after unlinking a live entity whose flag4bit2 is clear. */
        void invalidateOriginalEntitySockets10F0210(int actualEntity);
    }
    static final class Model {
        final Definition source;
        final int componentOwner24,rootEntity2C;
        final PoseProvider poses;
        Model first80,next90;
        boolean linkedA0;
        Model(Definition source,int actualComponentOwner,int actualEntity,PoseProvider boundPoses) {
            this.source=Objects.requireNonNull(source);componentOwner24=actualComponentOwner;
            rootEntity2C=actualEntity;poses=Objects.requireNonNull(boundPoses);
            if(!poses.admitsOriginal(source.requirement()))throw new IllegalArgumentException("Original socket pose binding rejected by233ED0");
            first80=this; //B9DC90 resolves this/root24 into80/88.
        }
        /** B9D910 takes the actualDD3E0 iteration order supplied by the caller. */
        void linkOriginalOrder(List<Model> actualEntityComponents) {
            for(Model candidate:actualEntityComponents) {
                if(!candidate.linkedA0 || candidate.source.sourceName()!=source.sourceName()
                        || candidate.source.sourceRowSchema()!=source.sourceRowSchema())continue;
                next90=candidate.first80;
                for(Model current=candidate.first80;current!=null;current=current.next90)current.first80=this;
                break;
            }
            linkedA0=true;
        }
    }
    private record Descriptor(int owner,Model model,int rowOrSentinel) {}
    private record Sample(NativeSolarWork33.Pose pose,Descriptor descriptor) {}
    private record Query(List<Sample> found,Sample writtenWhenZero) {
        Query { found=List.copyOf(found); }
        Sample firstWritten() {
            if(!found.isEmpty())return found.getFirst();
            if(writtenWhenZero==null)throw new IllegalStateException("Original socket query did not initialize its output");
            return writtenWhenZero;
        }
    }
    private final Scene scene;
    NativeSolarSockets(Scene actualScene) { scene=Objects.requireNonNull(actualScene); }

    /** Original8202 callback3 B9E110, including its linked-list write order. */
    void unlinkOriginal(Model removed) {
        Model current=Objects.requireNonNull(removed.first80);
        Model first=current==removed?removed.next90:removed.first80;
        current.first80=first;
        while(current.next90!=null) {
            Model next=current.next90;
            if(next==removed) { current.next90=removed.next90;break; }
            next.first80=first;current=next;
        }
        if(removed.rootEntity2C!=-1 && (scene.originalEntityFlags4(removed.rootEntity2C)&4)==0)
            scene.invalidateOriginalEntitySockets10F0210(removed.rootEntity2C);
    }

    /** E26D20 copies the first written descriptor even when B9F230 returned0. */
    NativeSolarRoutes.Socket bind(int actualEntity,int originalName,int originalMode) {
        return new Bound(initial(actualEntity,originalName,1,originalMode).firstWritten().descriptor());
    }
    record AudioSelection(int componentOwner,NativeSolarRoutes.Socket socket) {}
    /**AAAC70 only copies the descriptor after a positive B9F230 result. */
    AudioSelection selectOriginalAudioSocket(int actualEntity,int originalName) {
        Query query=initial(actualEntity,originalName,1,0);
        if(query.found().isEmpty())return null;
        Descriptor descriptor=query.found().getFirst().descriptor();
        //The three owned Work6 socket routes all use a real nonempty name.
        if(descriptor.model()==null)throw new IllegalStateException("Original empty-name audio owner needs B9EDB0's entity4C branch");
        return new AudioSelection(descriptor.model().componentOwner24,new Bound(descriptor));
    }
    private final class Bound implements NativeSolarRoutes.Socket {
        private final Descriptor source;
        private final int first,last;
        private Bound(Descriptor source) {
            this.source=source;
            int start=source.rowOrSentinel(),end=start+1;
            if(source.model()!=null){
                var rows=source.model().source.rows();
                int name=rows.get(start).name28();
                while(start>0&&rows.get(start-1).name28()==name)start--;
                while(end<rows.size()&&rows.get(end).name28()==name)end++;
            }
            first=start;last=end;
        }
        @Override public boolean componentPresent() { return source.owner()!=-1; }
        @Override public boolean descriptorPresent() { return source.rowOrSentinel()!=-1; }
        @Override public NativeSolarRoutes.SocketSample sample(int capacity,int sourceMode) {
            if(source.model()==null){
                var pose=scene.originalEntityPose(source.owner());
                return source.rowOrSentinel()==0xF00DFEED?new NativeSolarRoutes.SocketSample(List.of(pose),null)
                    :new NativeSolarRoutes.SocketSample(List.of(),pose);
            }
            if(capacity<0)throw new IllegalArgumentException("Negative socket output capacity");
            var model=source.model();
            var poses=new ArrayList<NativeSolarWork33.Pose>(Math.min(capacity,last-first));
            for(int row=first;row<last&&poses.size()<capacity;row++){
                var entry=model.source.rows().get(row);
                if(scene.originalRootBit(model.componentOwner24,model.source.componentTag(),entry.condition20()))
                    poses.add(composePose(model,entry,sourceMode));
            }
            return new NativeSolarRoutes.SocketSample(poses,poses.isEmpty()?composePose(model,model.source.rows().get(first),sourceMode):null);
        }
    }
    private Query initial(int entity,int name,int capacity,int mode) {
        if(name==EMPTY_NAME)return fallback(entity,true);
        Model component=scene.originalSocketComponent(entity);
        if(component==null)return fallback(entity,false);
        Query last=new Query(List.of(),null);
        for(Model model=component.first80;model!=null;model=model.next90) {
            if(scene.originalComponentOwnerInactive(model.componentOwner24))continue;
            last=queryModel(model,name,capacity,mode);
            if(!last.found().isEmpty())return last;
        }
        return last;
    }
    /**16463A0 bounds, thenB9C510/B9CD60 condition and forced-first fallback. */
    private Query queryModel(Model model,int name,int capacity,int mode) {
        if(capacity<0)throw new IllegalArgumentException("Negative socket output capacity");
        List<Row> rows=model.source.rows();int first=0,last=rows.size();
        if(name!=EMPTY_NAME) {
            int lo=0,hi=rows.size();
            while(lo<hi){int mid=(lo+hi)>>>1;if(Integer.compareUnsigned(rows.get(mid).name28(),name)<0)lo=mid+1;else hi=mid;}
            first=lo;hi=rows.size();
            while(lo<hi){int mid=(lo+hi)>>>1;if(Integer.compareUnsigned(rows.get(mid).name28(),name)<=0)lo=mid+1;else hi=mid;}
            last=lo;
        }
        if(first==last)return fallback(model.rootEntity2C,false);
        List<Sample> found=new ArrayList<>();
        for(int row=first;row<last && found.size()<capacity;row++) {
            if(scene.originalRootBit(model.componentOwner24,model.source.componentTag(),rows.get(row).condition20()))found.add(compose(model,row,mode));
        }
        return new Query(found,found.isEmpty()?compose(model,first,mode):null);
    }
    private Sample compose(Model model,int index,int mode) {
        return new Sample(composePose(model,model.source.rows().get(index),mode),new Descriptor(model.componentOwner24,model,index));
    }
    private NativeSolarWork33.Pose composePose(Model model,Row row,int mode){
        var parent=model.poses.readOriginalPose(row.poseSelector24(),mode&~16,(mode&16)!=0);
        return NativeSolarSocketMath.compose(parent,row.local());
    }
    private Query fallback(int actualEntity,boolean validEmptyName) {
        Sample value=new Sample(scene.originalEntityPose(actualEntity),
                new Descriptor(actualEntity,null,validEmptyName?0xF00DFEED:0xFEEDF00D));
        return validEmptyName?new Query(List.of(value),null):new Query(List.of(),value);
    }
}
