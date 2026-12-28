package com.atlanticpho.destiny2mod.ability;

import java.util.ArrayList;
import java.util.Collections;

/** Selected C3B0E5/2040 ->2031/2026 policy, called before C30451 motion.
 * The host supplies actors, their real geometry/target samples and collision
 * tests. Query timing, filtering, ranking and target replacement live here. */
public final class NativeSwarmTargeting<T> {
    public interface World<T> {
        boolean validRetainedTarget(T actor);
        Iterable<Candidate<T>> sphere(float sourceRadius);
        default void collect(float radius,ArrayList<Candidate<T>> candidates){
            for(var c:sphere(radius))if(validRetainedTarget(c.actor())&&admitted(c))candidates.add(c);
        }
        boolean reachable(Candidate<T> candidate);
    }
    public record Candidate<T>(T actor,float sampleDistance,NativeSwarmSourceTargeting.Facts facts) {}
    static boolean admitted(Candidate<?> c){
        return NativeSwarmSourceTargeting.accepts(c.facts())&&Float.isFinite(c.sampleDistance())&&c.sampleDistance()>=0&&c.sampleDistance()<NativeSwarmSourceTargeting.MAX_SAMPLE_DISTANCE;
    }
    private T target;
    private long deadline=-1,queries;
    private String decision="unqueried";
    public T target(){return target;}
    public long queries(){return queries;}
    public long deadline(){return deadline;}
    public String decision(){return decision;}

    public T step(long sourceTime,World<T> world){
        // C9262..C92D2: relationship/retirement invalidation is independent
        // of the query deadline. Occlusion and acquisition radius are not
        // retained-target invalidation tests.
        if(target!=null&&!world.validRetainedTarget(target)){target=null;decision="invalidated";}
        if(deadline>=0&&sourceTime<deadline)return target;
        deadline=sourceTime+NativeSwarmSourceTargeting.REFRESH_CLOCK_TICKS;queries++;
        var candidates=new ArrayList<Candidate<T>>();
        world.collect(NativeSwarmSourceTargeting.RADIUS*NativeSwarmSourceTargeting.QUERY_SCALE,candidates);
        sort(candidates,0,candidates.size()-1);
        for(var c:candidates)if(world.reachable(c)){
            decision=c.actor()==target?"kept_best":"selected";target=c.actor();return target;
        }
        // C99D2..C99E4 clears only with a populated steering observer list.
        // This selected C30451 list is empty (B8590 reads runtime1C0).
        decision=target==null?"empty":"retained_after_empty";
        return target;
    }

    // B5E40: ascending score; selection sort up to8, otherwise middle-pivot
    // partition. Equal scores do not acquire an invented UUID preference.
    private static <T> void sort(ArrayList<Candidate<T>> a,int lo,int hi){
        if(hi-lo<1)return;
        if(hi-lo+1<=8){
            for(int end=hi;end>lo;end--){int max=lo;
                for(int i=lo+1;i<=end;i++)if(a.get(i).sampleDistance()>a.get(max).sampleDistance())max=i;
                Collections.swap(a,max,end);
            }return;
        }
        Collections.swap(a,lo,lo+(hi-lo+1)/2);
        float pivot=a.get(lo).sampleDistance();int left=lo,right=hi+1;
        while(true){
            do{left++;}while(left<=hi&&a.get(left).sampleDistance()<=pivot);
            do{right--;}while(right>lo&&a.get(right).sampleDistance()>=pivot);
            if(right<left)break;
            Collections.swap(a,left,right);
        }
        Collections.swap(a,lo,right);
        sort(a,lo,right-1);sort(a,left,hi);
    }
}
