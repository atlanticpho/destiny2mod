package com.atlanticpho.destiny2mod.client.render;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Predicate;

/** Original1726180/1725CA0/1725740 dual target pools. Unregistered. */
final class NativeSolarWork29Queues {
    /** Capacity and budget come from actual scene initialization, never snapshot BSS. */
    record Settings(int capacity,int processed0,int limit4) {
        Settings { if(capacity<0)throw new IllegalArgumentException("Negative original pool capacity"); }
    }
    interface Scene {
        NativeSolarChildActors.Weak originalTargetWeak(int actualTarget);
        int resolveOriginalTargetWeak(NativeSolarChildActors.Weak target);
        int actualEntityFlags4(int actualTarget);
        int actualEntityByte8(int actualTarget);
        /**1726D11..D46 reads this actual actor bit only after successful queue allocation. */
        boolean originalPriority32a3680(int actualTarget);
    }
    static final class Job {
        final NativeSolarWork29 owner;
        final NativeSolarWork29.Candidate source;
        final NativeSolarChildActors.Weak target50;
        final long deadline20;
        final float relativeDeadline38;
        final boolean priority44;
        final boolean priority43;
        final boolean local;
        boolean allocated=true;
        Job(NativeSolarWork29 owner,NativeSolarWork29.Candidate source,
            NativeSolarChildActors.Weak target,long deadline,boolean priority43,boolean priority44,boolean local) {
            this.owner=owner;this.source=source;target50=Objects.requireNonNull(target);
            deadline20=deadline;relativeDeadline38=0.0f;this.priority43=priority43;this.priority44=priority44;this.local=local;
        }
    }
    private static final class Pool {
        final int capacity;
        int allocated,processed0,limit4;
        final List<Job> shared=new ArrayList<>();
        Pool(Settings settings) { capacity=settings.capacity();processed0=settings.processed0();limit4=settings.limit4(); }
    }
    private final Pool special,normal;
    private final Scene scene;

    NativeSolarWork29Queues(Settings actualSpecial,Settings actualNormal,Scene actualScene) {
        special=new Pool(Objects.requireNonNull(actualSpecial));normal=new Pool(Objects.requireNonNull(actualNormal));
        scene=Objects.requireNonNull(actualScene);
    }
    /** Called at the source scene's actual counter-write phase, not by each Work instance. */
    void storeOriginalProcessed0(boolean specialPool,int value) { pool(specialPool).processed0=value; }
    void storeOriginalLimit4(boolean specialPool,int value) { pool(specialPool).limit4=value; }
    int originalProcessed0(boolean specialPool) { return pool(specialPool).processed0; }

    /** Source88 is exactly zero in all six definitions, so delay38=0 and deadline20=now. */
    boolean enqueue(NativeSolarWork29 owner,NativeSolarWork29.Candidate source,long actualNow,
                    boolean priority44,boolean local) {
        Pool pool=pool(source.special41());
        if(pool.allocated>=pool.capacity)return false;
        Job job=new Job(owner,source,scene.originalTargetWeak(source.target()),actualNow,
                scene.originalPriority32a3680(source.target()),priority44,local);
        pool.allocated++;
        List<Job> queue=local?owner.localQueue(source.special41()):pool.shared;
        int at=0;
        while(at<queue.size()&&(local?queue.get(at).source.distance2c()<source.distance2c()
                :beforeOriginal1727db0(queue.get(at),job)))at++;
        // Strict comparators insert a new equal-key record before the old record.
        queue.add(at,job);
        if(!local)owner.changeOriginalSharedCount(source.special41(),1);
        return true;
    }
    private static boolean beforeOriginal1727db0(Job old,Job next) {
        if(old.priority43!=next.priority43)return old.priority43;
        if(old.priority44!=next.priority44)return old.priority44;
        if(next.deadline20==-1L)return false;
        return old.deadline20==-1L||Long.compareUnsigned(old.deadline20,next.deadline20)<0;
    }
    private static boolean dueOriginal17294f0(Job job,long now) {
        return now==-1L?job.deadline20==-1L
                :job.deadline20==-1L||Long.compareUnsigned(job.deadline20,now)<=0;
    }
    /** Original1725740 snapshots matching weak records before it dispatches any of them. */
    int pumpOriginalShared(boolean specialPool,long actualNow) {
        return flush(pool(specialPool),job->dueOriginal17294f0(job,actualNow),false);
    }
    void finishOriginalShared(NativeSolarWork29 owner) {
        Predicate<Job> exactOwner=job->job.owner==owner;
        flush(special,exactOwner,true);
        flush(normal,exactOwner,true);
    }
    private int flush(Pool pool,Predicate<Job> predicate,boolean force) {
        List<Job> snapshot=pool.shared.stream().filter(predicate).toList();
        int consumed=0;
        for(Job job:snapshot) {
            if(!job.allocated)continue;
            var owner=job.owner;
            boolean wasProcessing=owner.processingShared3c;
            owner.processingShared3c=true;
            release(job,pool.shared);
            try {
            int target=scene.resolveOriginalTargetWeak(job.target50);
            if(target!=-1&&(scene.actualEntityFlags4(target)&4)==0) {
                int cost=scene.actualEntityByte8(target)==0x0c&&!job.source.special41()?2:1;
                pool.processed0+=cost;consumed+=cost;
                owner.dispatchOriginal17291b0(job.source,target);
            }
            } finally {
                owner.processingShared3c=wasProcessing;
            // Invalid targets cost zero here; original still removes/decrements their record.
            if(owner.shared34==0&&owner.shared38==0)owner.clock.remainingTicks=0L;
            }
            // The original budget guard runs after a record, including when limit was already reached.
            if(!force&&pool.processed0>=pool.limit4)break;
        }
        return consumed;
    }
    void drainOriginalLocal(NativeSolarWork29 owner,int specialLimit,int normalLimit) {
        drainLocal(owner,true,specialLimit);
        drainLocal(owner,false,normalLimit);
    }
    private void drainLocal(NativeSolarWork29 owner,boolean isSpecial,int limit) {
        List<Job> queue=owner.localQueue(isSpecial);
        int consumed=0;
        while(!queue.isEmpty()&&consumed<limit) {
            Job job=queue.getFirst();
            if(!(owner.elapsed20>job.relativeDeadline38))break;
            release(job,queue);
            int target=scene.resolveOriginalTargetWeak(job.target50);
            int extra=0;
            if(target!=-1&&(scene.actualEntityFlags4(target)&4)==0) {
                owner.dispatchOriginal17291b0(job.source,target);
                //1726118 reads byte8 after dispatch, unlike the shared pool's pre-dispatch read.
                if(!isSpecial&&scene.actualEntityByte8(target)==0x0c)extra=1;
            }
            consumed+=1+extra; // Even an invalid local target consumes one.
        }
    }
    private void release(Job job,List<Job> queue) {
        if(!job.allocated)return;
        queue.remove(job);job.allocated=false;
        pool(job.source.special41()).allocated--;
        if(!job.local)job.owner.changeOriginalSharedCount(job.source.special41(),-1);
    }
    private Pool pool(boolean isSpecial) { return isSpecial?special:normal; }
}
