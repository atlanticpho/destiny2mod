package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.ability.NativeSolarFloatMath;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/** All six frozen Work1D start/tick/end callbacks with their actual shared clock. Unregistered. */
final class NativeSolarWork29 extends NativeSolarSequenceOwner.Callbacks {
    /** Record+00 is the actual target point; +10 is the emission origin from28AD20. */
    record Candidate(int target,float[] point00,float[] origin10,float weight28,float distance2c,
                     float value30,boolean special41,boolean blocked42) {
        Candidate {
            if(point00.length!=4||origin10.length!=4)throw new IllegalArgumentException("Original float4 required");
        }
    }
    record Query(List<Candidate> targets,float aggregateWeight,int originalPolicy304,
                 long actualNow181b60,boolean priority854870) {
    }
    interface Scene extends NativeSolarWork29Dispatch.Scene,NativeSolarWork29Presentation.Scene {
        /** Actual frame/9138 sphere/914C filter/442BC0 falloff sampling, in source result order. */
        Query queryOriginal1726180(NativeSolarWork29 work);
        /** Actual source+1D8 presentation branch after query/queue construction, including empty queries. */
        default void finishOriginalQuery17270c5(NativeSolarWork29 work,Query query) {
            NativeSolarWork29Presentation.finish(work,work.math,this);
        }
        int actualSequenceEntity2c(NativeSolarWork29 work);
        int actualOwnerActor24(NativeSolarWork29 work);
        /**172A2B6/172A466 OR entity+4 with2000 when the actual entity exists. */
        void markOriginalEntity2000(NativeSolarWork29 work);
    }
    final NativeSolarWorkClock.State clock;
    final NativeSolarWork29Dispatch.Work source;
    private final NativeSolarWork29Queues queues;
    private final Scene scene;
    private final NativeSolarWorkClock.SharedRandom random;
    private final NativeSolarFloatMath math;
    private final List<NativeSolarWork29Queues.Job> local2c=new ArrayList<>(),local30=new ArrayList<>();
    float elapsed20,aggregate24,repeat28;
    int shared34,shared38;
    boolean processingShared3c;

    NativeSolarWork29(NativeSolarWork29Dispatch.Work definition,NativeSolarSequenceFactory.WorkRow row,
                     NativeSolarWorkClock.State actualClock,NativeSolarWork29Queues actualPools,
                     NativeSolarWorkClock.SharedRandom actualRandom,NativeSolarFloatMath actualMath,Scene actualScene) {
        source=definition;
        ByteBuffer runtime=row.runtime();
        elapsed20=runtime.getFloat(0x20);aggregate24=runtime.getFloat(0x24);repeat28=runtime.getFloat(0x28);
        shared34=runtime.getInt(0x34);shared38=runtime.getInt(0x38);processingShared3c=runtime.get(0x3c)!=0;
        clock=Objects.requireNonNull(actualClock);queues=Objects.requireNonNull(actualPools);
        random=Objects.requireNonNull(actualRandom);math=Objects.requireNonNull(actualMath);scene=Objects.requireNonNull(actualScene);
    }
    @Override int slots(){return START|END|STOP|TICK;}
    NativeSolarSequenceOwner.Callbacks callbacks(){return this;}
    @Override void start08(int i,NativeSolarWorkClock.State s,float elapsed){check(i,s);startOriginal172a1d0();}
    @Override void end10(int i,NativeSolarWorkClock.State s){check(i,s);endOriginal172a070();}
    @Override void stop18(int i,NativeSolarWorkClock.State s){check(i,s);endOriginal172a070();}
    @Override void tick30(int i,NativeSolarWorkClock.State s,float dt){check(i,s);tickOriginal172a2f0(dt);}
    private void check(int index,NativeSolarWorkClock.State state) {
        if(index!=source.workIndex()||state!=clock)throw new IllegalArgumentException("Callback must share its original work clock");
    }
    private void startOriginal172a1d0() {
        repeat28=0.0f; // All actual84 intervals are zero;512/513 are also clear.
        Query query=Objects.requireNonNull(scene.queryOriginal1726180(this));
        int policy=query.originalPolicy304();
        boolean local=policy>=0&&policy<2&&policy==1;
        for(var target:query.targets()) {
            if(target.blocked42())continue;
            if(!queues.enqueue(this,target,query.actualNow181b60(),query.priority854870(),local)
                    &&target.special41())dispatchOriginal17291b0(target,target.target());
        }
        if(hasLocal()||shared34!=0||shared38!=0) { elapsed20=0.0f;aggregate24=query.aggregateWeight(); }
        scene.finishOriginalQuery17270c5(this,query);
        if(hasLocal())scene.markOriginalEntity2000(this);
        else if(shared34==0&&shared38==0)clock.remainingTicks=0L;
    }
    private void tickOriginal172a2f0(float actualDeltaSeconds) {
        if(!hasLocal())return; // Source84=0 excludes the independent repeat branch.
        elapsed20=actualDeltaSeconds+elapsed20;
        int specialLimit=source.sequence()==0x80c3115e?4:2;
        int normalLimit=source.sequence()==0x80c3115e?6:4;
        queues.drainOriginalLocal(this,specialLimit,normalLimit);
        if(!hasLocal())clock.remainingTicks=0L; // Every frozen source4CA is1.
        else scene.markOriginalEntity2000(this);
    }
    private void endOriginal172a070() {
        if(hasLocal()) {
            elapsed20=Float.MAX_VALUE;
            queues.drainOriginalLocal(this,Integer.MAX_VALUE,Integer.MAX_VALUE);
        } else if(shared34!=0||shared38!=0)queues.finishOriginalShared(this);
    }
    /** Registered slot28 uses the same original172A070 queue drain as end10/stop18. */
    void destroyOriginal172a070() { endOriginal172a070(); }
    void dispatchOriginal17291b0(Candidate target,int actualTarget) {
        // Source80 bit0 is clear in all six works. Still preserve MULSS by1.
        var actor=new NativeSolarWork29Actor.Contact(actualTarget,scene.actualOwnerActor24(this),
                target.origin10(),target.point00(),1.0f*target.weight28());
        var contact=new NativeSolarWork29Dispatch.Contact(actor,scene.actualSequenceEntity2c(this),
                target.value30(),1.0f,-1.0f,false);
        NativeSolarWork29Dispatch.selectedContact(source,contact,random,math,scene);
    }
    List<NativeSolarWork29Queues.Job> localQueue(boolean special) { return special?local2c:local30; }
    private boolean hasLocal() { return !local2c.isEmpty()||!local30.isEmpty(); }
    void changeOriginalSharedCount(boolean special,int delta) {
        if(special)shared34+=delta;else shared38+=delta;
    }
}
