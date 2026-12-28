package com.atlanticpho.destiny2mod.ability;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**95B630/951DE0/952000 for the five owned B11F definitions. */
public final class NativeSolarB11FAdmission {
    private NativeSolarB11FAdmission() {}
    /** The actual DD590/29CB80/233590 query results, in their original iterator order. */
    public record Existing(int effectKey,int originalPriority,int componentOwner24) {}
    public record Input(int selectedTarget20,int pendingComponentOwner24,int actualTargetFlags4,
                        boolean interface9RejectsKey,boolean use952000OnlyBranch,
                        boolean actual1743860) {}
    public record Result(boolean admitted,int count174,boolean pauseLifetime,
                         List<Integer> relatedOwners) {
        public Result { relatedOwners=List.copyOf(relatedOwners); }
    }
    public interface Scene {
        List<Existing> orderedOriginalEffects(int actualTarget20);
        boolean originalAuthority799720(int actualComponentOwner);
        void removeOriginal63C100(int actualTarget20,int actualComponentOwner);
        void dirtyPendingComponentOwner();
    }

    public static Result preinitialize(int originalComponentTag,Input actual,Scene scene) {
        Objects.requireNonNull(actual);Objects.requireNonNull(scene);
        var source=NativeSolarB11FLifecycle.source(originalComponentTag);
        if(actual.selectedTarget20()==-1||actual.interface9RejectsKey())
            return new Result(false,0,false,List.of());
        List<Existing> entries=List.copyOf(scene.orderedOriginalEffects(actual.selectedTarget20()));
        List<Integer> related=new ArrayList<>(),removable=new ArrayList<>();
        boolean admitted=true,pause=false;
        if(actual.use952000OnlyBranch()) {
            //95B807..B86E: no cap/flag1/flag4 branch for this exact original scene decision.
            for(var entry:entries) if(entry.effectKey()==source.effectKey()
                    &&entry.componentOwner24()!=actual.pendingComponentOwner24()&&related.size()<32)
                related.add(entry.componentOwner24());
        } else if((actual.actualTargetFlags4()&4)!=0) {
            admitted=false;
        } else {
            int matching=0,eligible=0;
            for(var entry:entries) if(entry.effectKey()==source.effectKey()) {
                matching++;
                if(related.size()<32)related.add(entry.componentOwner24());
                //All five literal definition1C priorities=0 and byte15=0: equal priority is not replaceable.
                if(entry.originalPriority()<0) {
                    eligible++;
                    if(removable.size()<16)removable.add(entry.componentOwner24());
                }
            }
            eligible=Math.min(eligible,removable.size());
            int previousCapacity=source.maximumCount()-1;
            int toRemove=0;
            if(Integer.compareUnsigned(matching,previousCapacity)>0) {
                int excess=matching-previousCapacity;
                toRemove=Integer.compareUnsigned(excess,eligible)>0?eligible:excess;
                if(excess!=toRemove)admitted=false;
            }
            if(admitted&&(source.effectFlags()&1)!=0&&actual.actual1743860())admitted=false;
            if(admitted) {
                pause=(source.effectFlags()&4)!=0;
                //95BA00 visits the retained candidate prefix backwards and can fail after earlier removals.
                for(int index=toRemove-1;index>=0;index--) {
                    int owner=removable.get(index);
                    if(!scene.originalAuthority799720(owner)) { admitted=false;break; }
                    scene.removeOriginal63C100(actual.selectedTarget20(),owner);
                }
            }
        }
        scene.dirtyPendingComponentOwner();
        return new Result(admitted,related.size()+1,pause,related);
    }
}
