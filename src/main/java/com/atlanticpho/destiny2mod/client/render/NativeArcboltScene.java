package com.atlanticpho.destiny2mod.client.render;
import com.google.gson.*;
import java.io.IOException;
import java.util.*;
/** Original G0/G4 and W5/7 only. Preserve G4 repeat and five-second source Works; primary lifetime is an explicit MC adapter. */
final class NativeArcboltScene implements NativeThermiteSourceTimeline.Host,NativeSolarWarlockMeleeParticleScene.Host {
    static final int SEQUENCE=0x80C35902;
    private static NativeThermiteSourceTimeline.Plan timelinePlan;
    private final NativeArcboltPresentation.Cast cast;
    private final NativeThermiteSourceTimeline timeline;
    private final NativeSolarWarlockMeleeParticleScene scene;
    private final Map<Integer,NativeSolarWork4> originals=new LinkedHashMap<>();
    private final Map<Integer,NativeSolarSequenceOwner.Callbacks> callbacks=new LinkedHashMap<>();
    private boolean closed,normalCarrierEnd;int starts,ends,stops;
    static void install(NativeSolarSourceAssets assets)throws IOException{
        var timelineSource=assets.parameter("arc_arcbolt_timeline").getAsJsonArray("sequences").get(0).getAsJsonObject();
        for(int i:new int[]{0,4}){
            var g=timelineSource.getAsJsonArray("groups").get(i).getAsJsonObject();var children=g.getAsJsonArray("children");var wanted=i==0?Set.of(4<<16):Set.of((5<<16)|1,(7<<16)|1);
            for(int j=children.size()-1;j>=0;j--)if(!wanted.contains(children.get(j).getAsInt()))children.remove(j);
        }
        assets.installEmitters("arc_arcbolt_emitters","arc_arcbolt_geometry");
        timelinePlan=new NativeThermiteSourceTimeline.Plan(timelineSource);
    }
    static void clearSource(){timelinePlan=null;}
    NativeArcboltScene(NativeArcboltPresentation.Cast cast){this.cast=Objects.requireNonNull(cast);scene=new NativeSolarWarlockMeleeParticleScene(this,cast.batch);timeline=new NativeThermiteSourceTimeline(Objects.requireNonNull(timelinePlan),cast.random.state(),this);timeline.start(0);}
    boolean active(){return !closed&&timeline.active();}
    void advance(long delta){if(!closed)timeline.advance(delta);}
    void endCarrier(){if(closed)return;normalCarrierEnd=true;timeline.stopAll();closed=true;}
    void close(){if(!closed)timeline.stopAll();closed=true;for(var o:originals.values())o.stopOriginalSlot28();}
    @Override public Object identity(){return this;}
    @Override public int scope(){return 0;}
    @Override public int sequence(){return SEQUENCE;}
    @Override public int actorId(){return 1;}
    @Override public long sourceNow(){return cast.sourceNow();}
    @Override public NativeSolarMcParticleScene.Inputs inputs(){return cast.inputs;}
    @Override public NativeSolarObjectChannels.Snapshot channels(){return NativeSolarObjectChannels.writeOriginal(List.of());}
    @Override public List<NativeSolarWork33.Pose> particlePoses(int selector,String particle){
        if(selector!=1)throw new IllegalArgumentException("Unselected Arcbolt pose route");
        // MC primary carrier position and fixed source-world axes are explicit placement adapters.
        return cast.primaryPose();
    }
    @Override public float[] motion(){return cast.motion();}
    @Override public float scalar(int key){throw new IllegalArgumentException("No bound named Arcbolt input "+Integer.toHexString(key));}
    @Override public float selectDuration(NativeThermiteSourceTimeline.Work w,float authored){return authored;}
    @Override public void start(NativeThermiteSourceTimeline.Work work,NativeSolarWorkClock.State clock,float elapsed){
        if(work.kind()!=4)throw new IllegalArgumentException("Unselected Arcbolt Work");
        int index=work.index();
        var original=cast.batch.createWork(cast.batch.sourceDefinition(SEQUENCE,index),clock,scene);
        originals.put(index,original);var cb=original.callbacks();callbacks.put(index,cb);
        if(cb.hasStart08())cb.start08(index,clock,elapsed);starts++;
    }
    @Override public void end(NativeThermiteSourceTimeline.Work work,NativeSolarWorkClock.State clock){var cb=callbacks.get(work.index());if(cb!=null&&cb.hasEnd10())cb.end10(work.index(),clock);cast.batch.stopMcWork(this,work.index());ends++;}
    @Override public void stop(NativeThermiteSourceTimeline.Work work,NativeSolarWorkClock.State clock){var cb=callbacks.get(work.index());if(normalCarrierEnd){if(cb!=null&&cb.hasEnd10())cb.end10(work.index(),clock);ends++;}else{if(cb!=null&&cb.hasStop18())cb.stop18(work.index(),clock);stops++;}cast.batch.stopMcWork(this,work.index());}
    @Override public void update(NativeThermiteSourceTimeline.Work work,NativeSolarWorkClock.State clock,float dt){var cb=callbacks.get(work.index());if(cb!=null&&cb.hasTick30())cb.tick30(work.index(),clock,dt);}
    @Override public void visibility(NativeThermiteSourceTimeline.Work work,NativeSolarWorkClock.State clock,boolean hidden){var cb=callbacks.get(work.index());if(cb!=null&&cb.hasVisibility48())cb.visibility48(work.index(),clock,hidden);}
    @Override public void completed(){}
}
