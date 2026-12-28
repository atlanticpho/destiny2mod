package com.atlanticpho.destiny2mod.client.render;

import com.google.gson.*;
import java.io.IOException;
import java.util.*;

/** Arrival actor 80C34AF5. Project the authored group tree onto bundled Work4
 * nodes during reload, keeping its sibling order, delays and lifetime. */
final class NativeStormsEdgeParticleScene implements NativeThermiteSourceTimeline.Host,NativeSolarWarlockMeleeParticleScene.Host {
    static final int SEQUENCE=0x80C34AF5,WORK=3,PARTICLE=0x80C34A99;
    private static NativeThermiteSourceTimeline.Plan timelineSource;
    private static Set<Integer> selectedWorks=Set.of();
    private final NativeStormsEdgeParticlePresentation.Cast cast;
    private final NativeThermiteSourceTimeline timeline;
    private final NativeSolarWarlockMeleeParticleScene scene;
    private final Map<Integer,NativeSolarWork4> originals=new LinkedHashMap<>();
    private final Map<Integer,NativeSolarSequenceOwner.Callbacks> callbacks=new LinkedHashMap<>();
    private final NativeSolarObjectChannels.Snapshot channels=NativeSolarObjectChannels.writeOriginal(List.of());
    private boolean closed;
    int starts,ends,work8Starts,work8Ends;
    record Prepared(NativeStormsEdgeSocketSource.Prepared sockets,NativeThermiteSourceTimeline.Plan timeline,Set<Integer> selected,
                    NativeSolarWork33.Pose chest,NativeSolarWork33.Pose palm){}
    private static NativeSolarWork33.Pose socket(int offset,int name,int selector)throws IOException{
        return NativeSolarSocketSources.require(0x80C3ACBF).rows().stream()
                .filter(r->r.sourceOffset()==offset&&r.name28()==name&&r.poseSelector24()==selector&&r.condition20()==0)
                .findFirst().orElseThrow(()->new IOException("Missing Storm attachment at "+offset)).local();
    }
    static Prepared prepare(NativeSolarSourceAssets assets)throws IOException {
        var admission=assets.parameter("arc_storm_particle_admission");
        var timelineSource=assets.parameter("arc_storm_particle_timeline").getAsJsonArray("sequences").get(0).getAsJsonObject();
        var groups=timelineSource.getAsJsonArray("groups");
        var selected=new TreeSet<Integer>();
        for(var e:admission.getAsJsonArray("selected_particle_works"))
            selected.add(e.getAsInt());
        var ancestors=new HashSet<Integer>();
        assets.installEmitters("arc_storm_particle_emitters","arc_storm_particle_geometry");
        var works=timelineSource.getAsJsonArray("works");
        for(int index:selected){
            int group=works.get(index).getAsJsonObject().get("parent").getAsInt();
            while(group>=0&&ancestors.add(group))group=groups.get(group).getAsJsonObject().get("parent").getAsInt();
        }
        return new Prepared(NativeStormsEdgeSocketSource.read(assets),new NativeThermiteSourceTimeline.Plan(timelineSource,false,selected,ancestors),Set.copyOf(selected),socket(1504,0x6DFE676D,11),socket(1840,0x746FFE9C,24));
    }
    static Set<Integer> selectedWorks(){return selectedWorks;}
    static void clear(){timelineSource=null;selectedWorks=Set.of();}
    static void install(Prepared prepared){NativeStormsEdgeSocketSource.install(prepared.sockets());timelineSource=prepared.timeline();selectedWorks=prepared.selected();}
    NativeStormsEdgeParticleScene(NativeStormsEdgeParticlePresentation.Cast cast){
        this.cast=Objects.requireNonNull(cast);scene=new NativeSolarWarlockMeleeParticleScene(this,cast.batch);
        timeline=new NativeThermiteSourceTimeline(Objects.requireNonNull(timelineSource),cast.random.state(),this);
        timeline.start(0);
    }
    boolean active(){return !closed&&timeline.active();}
    void advance(long delta){if(!closed)timeline.advance(delta);}
    void close(){if(closed)return;closed=true;timeline.stopAll();for(var original:originals.values())original.stopOriginalSlot28();}
    @Override public Object identity(){return this;}
    @Override public int scope(){return 0;}
    @Override public int sequence(){return SEQUENCE;}
    @Override public int actorId(){return 1;}
    @Override public long sourceNow(){return cast.sourceNow();}
    @Override public NativeSolarMcParticleScene.Inputs inputs(){return cast.inputs;}
    @Override public NativeSolarObjectChannels.Snapshot channels(){return channels;}
    @Override public List<NativeSolarWork33.Pose> particlePoses(int selector,String particle){
        return switch(selector){
            case 1->cast.chestPoses();
            case 4->cast.socket2Poses();
            case 5->cast.axisPoses;
            case 6->cast.originPoses;
            case 10->cast.palmPoses();
            case 2->List.of(new NativeSolarWork33.Pose(0,0,0,1, 0,0,0,1));
            default->throw new IllegalArgumentException("Unselected Storm route");
        };
    }
    @Override public float[] motion(){return new float[4];}
    @Override public float scalar(int key){throw new IllegalArgumentException("Unbound Storm particle input "+Integer.toHexString(key));}
    @Override public float selectDuration(NativeThermiteSourceTimeline.Work work,float authored){return authored;}
    @Override public void start(NativeThermiteSourceTimeline.Work work,NativeSolarWorkClock.State clock,float elapsed){
        if(!selectedWorks.contains(work.index())||work.kind()!=4)throw new IllegalArgumentException("Unselected Storm Work");
        int index=work.index();
        var original=cast.batch.createWork(cast.batch.sourceDefinition(SEQUENCE,index),clock,scene);
        originals.put(index,original);var cb=original.callbacks();callbacks.put(index,cb);
        if(cb.hasStart08())cb.start08(index,clock,elapsed);cast.recordStart(index);if(index==3)starts++;else if(index==8)work8Starts++;
    }
    @Override public void end(NativeThermiteSourceTimeline.Work work,NativeSolarWorkClock.State clock){var cb=callbacks.get(work.index());if(cb!=null&&cb.hasEnd10())cb.end10(work.index(),clock);cast.batch.stopMcWork(this,work.index());if(work.index()==3)ends++;else if(work.index()==8)work8Ends++;}
    @Override public void stop(NativeThermiteSourceTimeline.Work work,NativeSolarWorkClock.State clock){var cb=callbacks.get(work.index());if(cb!=null&&cb.hasStop18())cb.stop18(work.index(),clock);cast.batch.stopMcWork(this,work.index());}
    @Override public void update(NativeThermiteSourceTimeline.Work work,NativeSolarWorkClock.State clock,float dt){var cb=callbacks.get(work.index());if(cb!=null&&cb.hasTick30())cb.tick30(work.index(),clock,dt);}
    @Override public void visibility(NativeThermiteSourceTimeline.Work work,NativeSolarWorkClock.State clock,boolean hidden){var cb=callbacks.get(work.index());if(cb!=null&&cb.hasVisibility48())cb.visibility48(work.index(),clock,hidden);}
    @Override public void completed(){}
}
