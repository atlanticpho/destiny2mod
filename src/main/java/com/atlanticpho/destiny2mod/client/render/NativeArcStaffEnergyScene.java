package com.atlanticpho.destiny2mod.client.render;

import com.google.gson.*;
import java.io.IOException;
import java.util.*;

/** Exact constant G0->G1->W0, G0->G3->W5/W6/W7/W8 and G0->G4->W12 projection. Other native Works and gates
 * remain declared in source.json and are never selected by this adapter. */
final class NativeArcStaffEnergyScene implements NativeThermiteSourceTimeline.Host,NativeSolarWarlockMeleeParticleScene.Host {
    static final int SEQUENCE=0x80C3A431;
    private static NativeThermiteSourceTimeline.Plan timelinePlan,bodyTimelinePlan;
    private static NativeFistsBodyMaterialStack.SourceDefinition bodyDefinition;
    private final NativeArcStaffEnergyPresentation.Cast cast;
    private final NativeThermiteSourceTimeline timeline;
    private final NativeThermiteSourceTimeline bodyTimeline;
    private NativeFistsBodyMaterialStack.Unit bodyMaterial;
    private final NativeSolarWarlockMeleeParticleScene scene;
    private final Map<Integer,NativeSolarWork4> originals=new LinkedHashMap<>();
    private final Map<Integer,NativeSolarSequenceOwner.Callbacks> callbacks=new LinkedHashMap<>();
    int starts0,starts5,starts6,starts7,starts8,starts12;boolean closed;
    private NativeSolarWorkClock.State heldMaterialClock;
    static void install(NativeSolarSourceAssets assets)throws IOException{
        bodyDefinition=NativeFistsBodyMaterialStack.prepare(assets.parameter("arc_staff_body_work41"),assets);
        var bodyTimelineSource=assets.parameter("arc_staff_body_timeline");
        var bodyPath=List.of(0,1,12,13,14,15,16);
        for(var value:bodyTimelineSource.getAsJsonArray("groups")){
            var g=value.getAsJsonObject();int index=g.get("index").getAsInt(),position=bodyPath.indexOf(index);
            if(position<0){g.add("children",new JsonArray());continue;}
            var children=g.getAsJsonArray("children");
            int selected=position==bodyPath.size()-1?(41<<16)|1:bodyPath.get(position+1)<<16;
            for(int j=children.size()-1;j>=0;j--)if(children.get(j).getAsInt()!=selected)children.remove(j);
        }
        var timelineSource=assets.parameter("arc_staff_energy_timeline").getAsJsonArray("sequences").get(0).getAsJsonObject();
        for(int i=0;i<timelineSource.getAsJsonArray("groups").size();i++){
            var g=timelineSource.getAsJsonArray("groups").get(i).getAsJsonObject();var selected=g.getAsJsonArray("children");
            var required=i==0?Set.of(1<<16,3<<16,4<<16):i==1?Set.of(1):i==3?Set.of((5<<16)|1,(6<<16)|1,(7<<16)|1,(8<<16)|1):i==4?Set.of((12<<16)|1):Set.<Integer>of();
            for(int j=selected.size()-1;j>=0;j--)if(!required.contains(selected.get(j).getAsInt()))selected.remove(j);
        }
        
        assets.installEmitters("arc_staff_energy_emitters");
        timelinePlan=new NativeThermiteSourceTimeline.Plan(timelineSource);
        bodyTimelinePlan=new NativeThermiteSourceTimeline.Plan(bodyTimelineSource);
    }
    NativeArcStaffEnergyScene(NativeArcStaffEnergyPresentation.Cast cast){
        this.cast=cast;scene=new NativeSolarWarlockMeleeParticleScene(this,cast.batch);
        timeline=new NativeThermiteSourceTimeline(Objects.requireNonNull(timelinePlan),cast.random.state(),this);timeline.start((float)cast.age);
        bodyTimeline=new NativeThermiteSourceTimeline(Objects.requireNonNull(bodyTimelinePlan),cast.random.state(),this);bodyTimeline.start((float)cast.age);
    }
    static Collection<String> materialDependencies(){return bodyDefinition.posedMaterials().values();}
    void advance(long delta){if(!closed){timeline.advance(delta);bodyTimeline.advance(delta);}}
    void close(){if(closed)return;closed=true;timeline.stopAll();bodyTimeline.stopAll();if(bodyMaterial!=null)bodyMaterial.end("actual_Staff_paid_owner_end");for(var w:originals.values())w.stopOriginalSlot28();}
    Map<String,Object> bodySnapshot(){return bodyMaterial==null?Map.of("active",false):bodyMaterial.snapshot();}
    NativeSolarWorkClock.State heldMaterialClock(){return heldMaterialClock;}
    @Override public Object identity(){return this;}
    @Override public int scope(){return 0;}
    @Override public int sequence(){return SEQUENCE;}
    @Override public int actorId(){return cast.owner.getId();}
    @Override public long sourceNow(){return cast.sourceNow();}
    @Override public NativeSolarMcParticleScene.Inputs inputs(){return cast.inputs;}
    @Override public NativeSolarObjectChannels.Snapshot channels(){return NativeSolarObjectChannels.writeOriginal(List.of());}
    @Override public List<NativeSolarWork33.Pose> particlePoses(int selector,String particle){
        return switch(selector){case 2,3->cast.socket(selector);case 5->List.of(new NativeSolarWork33.Pose(0,0,0,1, 0,0,0,1));default->throw new IllegalArgumentException("Unselected Staff route");};
    }
    @Override public float[] motion(){return new float[4];}
    @Override public float scalar(int key){
        // Both original1 and2 enter this gate. The MC accepted paid Staff
        // episode supplies active1; attack publications keep that same owner.
        if(key==0x8B399753)return closed?0:1;
        throw new IllegalArgumentException("Unbound selected Staff group input");
    }
    @Override public float selectDuration(NativeThermiteSourceTimeline.Work work,float authored){return authored;}
    @Override public void start(NativeThermiteSourceTimeline.Work work,NativeSolarWorkClock.State clock,float elapsed){
        if(work.index()==0&&work.kind()==5){heldMaterialClock=clock;starts0++;return;}
        if(work.index()==41&&work.kind()==5){
            bodyMaterial=new NativeFistsBodyMaterialStack.Unit(cast.identity.cast(),bodyDefinition);
            var target=new NativeFistsBodyMaterialStack.Target(cast.owner,cast.owner,cast.space(),"MC_Staff_paid_"+cast.identity.cast(),
                "source_80C3A39D_Work41",NativeFistsBodyMaterialStack.SourceOrigin.ROOT_CONTROLLED_ACTOR,false);
            bodyMaterial.start(target,clock,cast::bodyInputs);return;
        }
        if(work.kind()!=4)throw new IllegalArgumentException("Unselected Staff Work");
        
        var w=cast.batch.createWork(cast.batch.sourceDefinition(SEQUENCE,work.index()),clock,scene);
        originals.put(work.index(),w);var cb=w.callbacks();callbacks.put(work.index(),cb);if(cb.hasStart08())cb.start08(work.index(),clock,elapsed);
        switch(work.index()){case 5->starts5++;case 6->starts6++;case 7->starts7++;case 8->starts8++;case 12->starts12++;default->throw new IllegalArgumentException("Unselected Staff Work");}
    }
    @Override public void end(NativeThermiteSourceTimeline.Work work,NativeSolarWorkClock.State clock){if(work.index()==0){heldMaterialClock=null;return;}if(work.index()==41){bodyMaterial.end("source_Work41_end");return;}var cb=callbacks.get(work.index());if(cb!=null&&cb.hasEnd10())cb.end10(work.index(),clock);cast.batch.stopMcWork(this,work.index());}
    @Override public void stop(NativeThermiteSourceTimeline.Work work,NativeSolarWorkClock.State clock){if(work.index()==0){heldMaterialClock=null;return;}if(work.index()==41){bodyMaterial.end("source_Work41_stop");return;}var cb=callbacks.get(work.index());if(cb!=null&&cb.hasStop18())cb.stop18(work.index(),clock);cast.batch.stopMcWork(this,work.index());}
    @Override public void update(NativeThermiteSourceTimeline.Work work,NativeSolarWorkClock.State clock,float dt){var cb=callbacks.get(work.index());if(cb!=null&&cb.hasTick30())cb.tick30(work.index(),clock,dt);}
    @Override public void visibility(NativeThermiteSourceTimeline.Work work,NativeSolarWorkClock.State clock,boolean hidden){var cb=callbacks.get(work.index());if(cb!=null&&cb.hasVisibility48())cb.visibility48(work.index(),clock,hidden);}
    @Override public void completed(){}
}
