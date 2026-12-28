package com.atlanticpho.destiny2mod.client.render;
import com.google.gson.*;
import java.io.IOException;
import java.util.*;
/** Exact Flashbang parallel G0/G1 and original W3/4/5; non-particle gameplay Works stay with MC. */
final class NativeArcFlashbangScene implements NativeThermiteSourceTimeline.Host,NativeSolarWarlockMeleeParticleScene.Host {
    static final int SEQUENCE=0x80C43D9B;
    private static NativeThermiteSourceTimeline.Plan timelinePlan;
    private final NativeArcFlashbangPresentation.Cast cast;
    private final NativeThermiteSourceTimeline timeline;
    private final NativeSolarWarlockMeleeParticleScene scene;
    private final Map<Integer,NativeSolarWork4> originals=new LinkedHashMap<>();
    private final Map<Integer,NativeSolarSequenceOwner.Callbacks> callbacks=new LinkedHashMap<>();
    private boolean closed;int starts,ends;
    static void install(NativeSolarSourceAssets assets)throws IOException{
        var timelineSource=assets.parameter("arc_flashbang_timeline").getAsJsonArray("sequences").get(0).getAsJsonObject();
        for(int i=0;i<2;i++){
            var g=timelineSource.getAsJsonArray("groups").get(i).getAsJsonObject();var children=g.getAsJsonArray("children");var wanted=i==0?Set.of(1<<16):Set.of((3<<16)|1,(4<<16)|1,(5<<16)|1);
            for(int j=children.size()-1;j>=0;j--)if(!wanted.contains(children.get(j).getAsInt()))children.remove(j);
        }
        assets.installEmitters("arc_flashbang_emitters","arc_flashbang_geometry");
        timelinePlan=new NativeThermiteSourceTimeline.Plan(timelineSource);
    }
    static void clearSource(){timelinePlan=null;}
    NativeArcFlashbangScene(NativeArcFlashbangPresentation.Cast cast){this.cast=Objects.requireNonNull(cast);scene=new NativeSolarWarlockMeleeParticleScene(this,cast.batch);timeline=new NativeThermiteSourceTimeline(Objects.requireNonNull(timelinePlan),cast.random.state(),this);timeline.start(0);}
    boolean active(){return !closed&&timeline.active();}
    void advance(long delta){if(!closed)timeline.advance(delta);}
    void close(){if(closed)return;closed=true;timeline.stopAll();for(var o:originals.values())o.stopOriginalSlot28();}
    @Override public Object identity(){return this;}
    @Override public int scope(){return 0;}
    @Override public int sequence(){return SEQUENCE;}
    @Override public int actorId(){return 1;}
    @Override public long sourceNow(){return cast.sourceNow();}
    @Override public NativeSolarMcParticleScene.Inputs inputs(){return cast.inputs;}
    @Override public NativeSolarObjectChannels.Snapshot channels(){return NativeSolarObjectChannels.writeOriginal(List.of());}
    @Override public List<NativeSolarWork33.Pose> particlePoses(int selector,String particle){
        if(selector!=1&&selector!=2)throw new IllegalArgumentException("Unselected Flashbang pose");
        // Source route1 is the actor pose. This MC actor is fixed at space origin
        // with world axes; route2 is the original explicit identity route.
        return List.of(new NativeSolarWork33.Pose(0,0,0,1, 0,0,0,1));
    }
    @Override public float[] motion(){return new float[4];}
    @Override public float scalar(int key){throw new IllegalArgumentException("No bound named Flashbang input "+Integer.toHexString(key));}
    @Override public float selectDuration(NativeThermiteSourceTimeline.Work w,float authored){return authored;}
    @Override public void start(NativeThermiteSourceTimeline.Work work,NativeSolarWorkClock.State clock,float elapsed){
        if(work.kind()!=4)throw new IllegalArgumentException("Unselected Flashbang Work");
        int index=work.index();
        var original=cast.batch.createWork(cast.batch.sourceDefinition(SEQUENCE,index),clock,scene);
        originals.put(index,original);var cb=original.callbacks();callbacks.put(index,cb);
        if(cb.hasStart08())cb.start08(index,clock,elapsed);starts++;
    }
    @Override public void end(NativeThermiteSourceTimeline.Work work,NativeSolarWorkClock.State clock){var cb=callbacks.get(work.index());if(cb!=null&&cb.hasEnd10())cb.end10(work.index(),clock);cast.batch.stopMcWork(this,work.index());ends++;}
    @Override public void stop(NativeThermiteSourceTimeline.Work work,NativeSolarWorkClock.State clock){var cb=callbacks.get(work.index());if(cb!=null&&cb.hasStop18())cb.stop18(work.index(),clock);cast.batch.stopMcWork(this,work.index());}
    @Override public void update(NativeThermiteSourceTimeline.Work work,NativeSolarWorkClock.State clock,float dt){var cb=callbacks.get(work.index());if(cb!=null&&cb.hasTick30())cb.tick30(work.index(),clock,dt);}
    @Override public void visibility(NativeThermiteSourceTimeline.Work work,NativeSolarWorkClock.State clock,boolean hidden){var cb=callbacks.get(work.index());if(cb!=null&&cb.hasVisibility48())cb.visibility48(work.index(),clock,hidden);}
    @Override public void completed(){}
}
