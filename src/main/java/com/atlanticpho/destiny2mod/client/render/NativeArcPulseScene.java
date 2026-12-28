package com.atlanticpho.destiny2mod.client.render;
import com.google.gson.*;
import java.io.IOException;
import java.util.*;
/** Exact Pulse G0 serial / G1-G3 parallel ancestry and all four direct particle Works.
 * Child/gameplay requests are separate from this paid-impact presentation. */
final class NativeArcPulseScene implements NativeSolarRoutes.Inputs,NativeThermiteSourceTimeline.Host,NativeSolarWarlockMeleeParticleScene.Host {
    static final int SEQUENCE=0x80C38922;
    private static NativeThermiteSourceTimeline.Plan timelinePlan;
    private final NativeArcPulsePresentation.Cast cast;
    private final NativeThermiteSourceTimeline timeline;
    private final NativeSolarWarlockMeleeParticleScene scene;
    private final Map<Integer,NativeSolarWork4> originals=new LinkedHashMap<>();
    private final Map<Integer,NativeSolarSequenceOwner.Callbacks> callbacks=new LinkedHashMap<>();
    private boolean closed;int starts,ends;
    private static NativeSolarRoutes.Definition routeSource;
    private final NativeSolarRoutes routes;
    static void install(NativeSolarSourceAssets assets)throws IOException{
        var timelineSource=assets.parameter("arc_pulse_timeline").getAsJsonArray("sequences").get(0).getAsJsonObject();
        for(int i=0;i<4;i++){
            var g=timelineSource.getAsJsonArray("groups").get(i).getAsJsonObject();var children=g.getAsJsonArray("children");
            // Preserve declared kind0 serial G0 and parallel G1/G2/G3.
            // W0 creates the independent field before G1. This bridge omits W6,
            // and sibling G4. W1/W2 consume the verified shared clock provider.
            var wanted=i==0?Set.of(1,1<<16):i==1?Set.of(2<<16):i==2?Set.of(3<<16):Set.of((1<<16)|1,(2<<16)|1,(3<<16)|1,(4<<16)|1);
            for(int j=children.size()-1;j>=0;j--)if(!wanted.contains(children.get(j).getAsInt()))children.remove(j);
        }
        assets.installEmitters("arc_pulse_emitters");
        var source=assets.parameter("arc_pulse_routes");
        var groups=new ArrayList<NativeSolarRoutes.Group>();for(var v:source.getAsJsonArray("groups")){var g=v.getAsJsonObject();var f=g.getAsJsonArray("fields");groups.add(new NativeSolarRoutes.Group(g.get("offset").getAsInt(),f.get(0).getAsInt(),f.get(1).getAsInt(),f.get(2).getAsInt(),f.get(3).getAsInt(),f.get(4).getAsInt()));}
        var bounded=new ArrayList<NativeSolarRoutes.Route>();int local=0;
        // Retain selected source pose offsets/names/kinds/flags. Rebase only
        // firstRoute into this bounded projection; route0 attachment is unused.
        for(int selector:List.of(1,2)){
            var row=source.getAsJsonArray("routes").get(selector).getAsJsonObject();var g=groups.get(selector);
            bounded.add(new NativeSolarRoutes.Route(row.get("offset").getAsInt(),row.get("kind").getAsInt(),row.get("start").getAsInt(),row.get("count").getAsInt(),row.get("flags").getAsInt(),Integer.parseUnsignedInt(row.get("name").getAsString(),16),row.get("actor").getAsInt()));groups.set(selector,new NativeSolarRoutes.Group(g.sourceOffset(),g.start(),g.count(),local++,1,g.flags()));
        }
        var flags=new ArrayList<Integer>();for(var value:source.getAsJsonArray("flags"))flags.add(value.getAsInt());routeSource=new NativeSolarRoutes.Definition(SEQUENCE,groups,bounded,poses(source.getAsJsonArray("poses")),flags,poses(source.getAsJsonArray("external")));
        timelinePlan=new NativeThermiteSourceTimeline.Plan(timelineSource);
    }
    private static List<NativeSolarWork33.Pose> poses(JsonArray rows){var result=new ArrayList<NativeSolarWork33.Pose>();for(var row:rows){var a=row.getAsJsonArray();float[] q=new float[4],p=new float[4];for(int i=0;i<4;i++){q[i]=Float.intBitsToFloat(a.get(i).getAsInt());p[i]=Float.intBitsToFloat(a.get(i+4).getAsInt());}result.add(new NativeSolarWork33.Pose(q,p));}return result;}
    static void clearSource(){timelinePlan=null;routeSource=null;}
    NativeArcPulseScene(NativeArcPulsePresentation.Cast cast){this.cast=Objects.requireNonNull(cast);
        routes=new NativeSolarRoutes(Objects.requireNonNull(routeSource),this,NativeArcPulsePresentation.math());
        scene=new NativeSolarWarlockMeleeParticleScene(this,cast.batch);timeline=new NativeThermiteSourceTimeline(Objects.requireNonNull(timelinePlan),cast.random.state(),this);timeline.start(0);
    }
    // Kind0 is the actual MC detonation owner in its fixed local space;
    // kind1 remains the original explicit identity route.
    @Override public NativeSolarWork33.Pose ownerPose(){return new NativeSolarWork33.Pose(0,0,0,1, 0,0,0,1);}
    @Override public int entityPoseRevision48(){return 0;}
    @Override public NativeSolarRoutes.Socket bindSocket(int name,int selector){throw new IllegalStateException("No named Pulse socket selected");}
    @Override public float[] actorAttachmentPosition(){throw new IllegalStateException("Pulse attachment route0 is not selected");}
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
        if(selector!=1&&selector!=2)throw new IllegalArgumentException("Unselected Pulse pose");var result=new ArrayList<NativeSolarWork33.Pose>();for(var row:routes.refreshed(selector,0,1))if((row.flags0()&1)!=0)result.add(Objects.requireNonNull(row.pose()));return List.copyOf(result);
    }
    @Override public float[] motion(){return new float[4];}
    @Override public float scalar(int key){throw new IllegalArgumentException("No bound named Pulse input "+Integer.toHexString(key));}
    @Override public float selectDuration(NativeThermiteSourceTimeline.Work w,float authored){return authored;}
    @Override public void start(NativeThermiteSourceTimeline.Work work,NativeSolarWorkClock.State clock,float elapsed){
        if(work.kind()==16){cast.createChild(work.index());return;}
        if(work.kind()!=4)throw new IllegalArgumentException("Unselected Pulse Work");
        int index=work.index();
        var original=cast.batch.createWork(cast.batch.sourceDefinition(SEQUENCE,index),clock,scene);
        originals.put(index,original);var cb=original.callbacks();callbacks.put(index,cb);
        if(cb.hasStart08())cb.start08(index,clock,elapsed);starts++;
    }
    @Override public void end(NativeThermiteSourceTimeline.Work work,NativeSolarWorkClock.State clock){if(work.kind()!=4)return;var cb=callbacks.get(work.index());if(cb!=null&&cb.hasEnd10())cb.end10(work.index(),clock);cast.batch.stopMcWork(this,work.index());ends++;}
    @Override public void stop(NativeThermiteSourceTimeline.Work work,NativeSolarWorkClock.State clock){if(work.kind()!=4)return;var cb=callbacks.get(work.index());if(cb!=null&&cb.hasStop18())cb.stop18(work.index(),clock);cast.batch.stopMcWork(this,work.index());}
    @Override public void update(NativeThermiteSourceTimeline.Work work,NativeSolarWorkClock.State clock,float dt){var cb=callbacks.get(work.index());if(cb!=null&&cb.hasTick30())cb.tick30(work.index(),clock,dt);}
    @Override public void visibility(NativeThermiteSourceTimeline.Work work,NativeSolarWorkClock.State clock,boolean hidden){var cb=callbacks.get(work.index());if(cb!=null&&cb.hasVisibility48())cb.visibility48(work.index(),clock,hidden);}
    @Override public void completed(){}
}
