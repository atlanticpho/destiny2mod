package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.ability.NativeSolarNamedGraph;
import com.atlanticpho.destiny2mod.network.SolarRiftLifecyclePacket;
import com.google.gson.*;
import java.io.IOException;
import java.util.*;
import net.minecraft.client.Minecraft;

/** The two authored Rift field actors, admitted by an actual paid MC field.
 * Current245114 resources retain their original Work/group clocks. Getter
 * arithmetic is from the retained245048 ABI; this does not execute the original
 * EA/E7 external modifier initialization or native actor/condition-volume pool. */
final class NativeSolarRiftFieldScene {
    static final int COMMON=0x80C32B1D,HEALING=0x80C32C70,EMPOWERING=0x80C32BEE;
    private static NativeSolarGrenadeFactory.Resources resources;
    private static final Map<Integer,NativeThermiteSourceTimeline.Plan> TIMELINES=new LinkedHashMap<>();
    private static final Map<Integer,NativeSolarRoutes.Definition> ROUTES=new LinkedHashMap<>();
    private static final Map<Integer,Set<Integer>> PARTICLES=new LinkedHashMap<>();
    private static long key(int sequence,int work){return Integer.toUnsignedLong(sequence)<<32|Integer.toUnsignedLong(work);}
    static int sourceWrapper(long inventory){
        if(SolarRiftLifecyclePacket.healing(inventory))return 0x80C370DC;
        if(SolarRiftLifecyclePacket.empowering(inventory))return 0x80C371D6;
        throw new IllegalArgumentException("No authored Rift actor for this inventory");
    }
    static void install(NativeSolarGrenadeFactory.Resources actual)throws IOException {
        resources=actual;
    }
    static void loadSource(NativeSolarSourceAssets assets)throws IOException {
        var admission=assets.parameter("solar_rift_admission");
        if(!"245114".equals(admission.get("source_version").getAsString())
                ||!admission.get("actual_mc_field_admission").getAsBoolean()
                ||admission.get("native_external_modifier_writer_recovered").getAsBoolean()
                ||admission.get("unknown_named_input_substituted").getAsBoolean())
            throw new IOException("Different Rift field admission boundary");
        TIMELINES.clear();ROUTES.clear();PARTICLES.clear();
        for(var value:admission.getAsJsonArray("sequences")){
            var row=value.getAsJsonObject();var selected=new LinkedHashSet<Integer>();
            for(var n:row.getAsJsonArray("selected_particle_works"))selected.add(n.getAsInt());
            PARTICLES.put(hex(row.get("sequence").getAsString()),Set.copyOf(selected));
        }
        if(!PARTICLES.keySet().equals(Set.of(COMMON,HEALING,EMPOWERING)))throw new IOException("Different Rift original sequences");
        for(var value:assets.parameter("solar_rift_timeline").getAsJsonArray("sequences")){
            var row=value.getAsJsonObject().deepCopy();int sequence=hex(row.get("sequence").getAsString());
            if(!PARTICLES.containsKey(sequence))throw new IOException("Unowned Rift timeline");
            // Keep every original node and clock. Only the explicitly withheld
            // sound/request and unbound particle Works leave child lists.
            var works=row.getAsJsonArray("works");var admitted=new HashSet<Integer>();
            for(int i=0;i<works.size();i++){
                int kind=works.get(i).getAsJsonObject().get("kind").getAsInt();
                if(kind==0||kind==23||kind==33||kind==34||kind==39||kind==4&&PARTICLES.get(sequence).contains(i))admitted.add(i);
            }
            for(var item:row.getAsJsonArray("groups")){
                var group=item.getAsJsonObject();var children=new JsonArray();
                for(var child:group.getAsJsonArray("children")){
                    int packed=child.getAsInt();if((packed&255)==0||admitted.contains(packed>>>16))children.add(child);
                }
                group.add("children",children);
            }
            TIMELINES.put(sequence,new NativeThermiteSourceTimeline.Plan(row));
        }
        if(!TIMELINES.keySet().equals(PARTICLES.keySet()))throw new IOException("Missing actual Rift timeline");
        assets.installEmitters("solar_rift_emitters","solar_rift_geometry");
        for(var value:assets.parameter("solar_rift_routes").getAsJsonArray("sequences")){
            var row=value.getAsJsonObject();var definition=routes(row);ROUTES.put(definition.sequence(),definition);
        }
        if(!ROUTES.keySet().equals(PARTICLES.keySet()))throw new IOException("Missing actual Rift routes");
        NativeSolarWarlockMeleeAuxiliary.installAdditional(assets,"solar_rift_auxiliary");
        NativeSolarRiftFieldProjection.loadSource(assets);
        NativeSolarRiftFieldFlare.loadSource(assets);
    }
    static void detach(){resources=null;}
    static void clearSource(){TIMELINES.clear();ROUTES.clear();PARTICLES.clear();NativeSolarRiftFieldProjection.clearSource();NativeSolarRiftFieldFlare.clearSource();}

    final NativeSolarRiftPresentation.FieldCast cast;
    final List<Phase> phases=new ArrayList<>();
    final Phase field;
    NativeSolarRiftFieldProjection.Stamp projectionStamp;
    boolean destroyed;
    NativeSolarObjectChannels.Snapshot actualNamedSnapshot;
    long actualNamedFrame=-1,actualNamedReceiptSerial=-1;
    NativeSolarRiftFieldScene(NativeSolarRiftPresentation.FieldCast cast,float actualFieldAgeSeconds){
        this.cast=Objects.requireNonNull(cast);
        if(resources==null||actualFieldAgeSeconds<0||!Float.isFinite(actualFieldAgeSeconds))throw new IllegalArgumentException("Installed real Rift field required");
        phases.add(new Phase(COMMON));field=new Phase(SolarRiftLifecyclePacket.healing(cast.event.inventoryHash())?HEALING:EMPOWERING);phases.add(field);
        for(var phase:phases)phase.timeline.start(actualFieldAgeSeconds);
    }
    boolean active(){return !destroyed&&phases.stream().anyMatch(p->p.timeline.active());}
    boolean released(){return phases.stream().allMatch(p->p.auxiliary.released()&&p.flares.values().stream().noneMatch(f->f.allocated));}
    void advance(long originalDeltaTicks){if(!destroyed)for(var phase:phases)if(phase.timeline.active())phase.timeline.advance(originalDeltaTicks);}
    void close(){
        if(destroyed)return;destroyed=true;
        for(var phase:phases){phase.timeline.stopAll();for(var work:phase.particleWorks.values())work.stopOriginalSlot28();for(var flare:phase.flares.values())flare.close();}
        closeProjection();
    }
    private void closeProjection(){if(projectionStamp!=null){projectionStamp.destroy();projectionStamp=null;}}
    List<NativeSolarMcLightFrame.Input> lights(){var result=new ArrayList<NativeSolarMcLightFrame.Input>();if(!destroyed)for(var p:phases)result.addAll(p.auxiliary.lights());return result;}
    List<NativeSolarMcScreenFrame.Input> screens(){var result=new ArrayList<NativeSolarMcScreenFrame.Input>();if(!destroyed)for(var p:phases)p.auxiliary.screens(result);return result;}
    List<NativeSolarWork39Render.Collected> flares(){var result=new ArrayList<NativeSolarWork39Render.Collected>();if(!destroyed)for(var p:phases)for(var flare:p.flares.values())result.addAll(flare.records());return result;}
    double frameSeconds(){return cast.simulationTime;}
    NativeSolarGrenadeFactory.Resources resource(){return resources;}
    List<NativeSolarWork33.Pose> poses(int selector){return field.particlePoses(selector,"");}
    private float relationship(){
        var mc=Minecraft.getInstance();var actualOwner=mc.level==null?null:mc.level.getEntity(cast.event.ownerId());
        boolean sameOwner=actualOwner!=null&&actualOwner.getUUID().equals(cast.event.owner());
        return mc.player==null||!sameOwner?2:mc.player==actualOwner||actualOwner.isAlliedTo(mc.player)?1:0;
    }
    NativeSolarObjectChannels.Snapshot channels(){
        float relation=relationship();
        // Current A792 selector10 selects original2EA3/B80960: remaining
        // source seconds and activity. The actual MC field deadline is the
        // explicit bridge, not an execution of native15+two modifier ports.
        float remaining=cast.remainingSeconds();
        // The field actor1 has no player-pool association. Gameplay ownership
        // does not turn it into the player's actor0 (A5B72C selector15).
        float local=cast.viewerActor()==1?1:0;
        var snapshot=NativeSolarObjectChannels.writeOriginal(List.of(row(0x0E2D352E,remaining),row(0xE729F6E8,relation),row(0xDC44E70B,local)));
        return snapshot;
    }

    final class Phase implements NativeThermiteSourceTimeline.Host,NativeSolarWarlockMeleeParticleScene.Host,NativeSolarWarlockMeleeAuxiliary.Host {
        final int sequence;
        final NativeSolarRoutes routes;
        final NativeSolarWarlockMeleeParticleScene scene;
        final NativeSolarWarlockMeleeAuxiliary auxiliary;
        final NativeThermiteSourceTimeline timeline;
        final Map<Integer,NativeSolarSequenceOwner.Callbacks> callbacks=new LinkedHashMap<>();
        final Map<Integer,NativeSolarWork4> particleWorks=new LinkedHashMap<>();
        final Map<Integer,NativeSolarRiftFieldFlare> flares=new LinkedHashMap<>();
        Phase(int sequence){
            this.sequence=sequence;
            routes=new NativeSolarRoutes(Objects.requireNonNull(ROUTES.get(sequence)),new NativeSolarRoutes.Inputs(){
                // Actual MC Rift geometry is a fixed horizontal world field.
                // Its source frame is local to the authoritative packet anchor.
                @Override public NativeSolarWork33.Pose ownerPose(){return new NativeSolarWork33.Pose(0,0,0,1, 0,0,0,1);}
                @Override public int entityPoseRevision48(){return 0;}
                @Override public float[] actorAttachmentPosition(){return null;}
                @Override public NativeSolarRoutes.Socket bindSocket(int name,int selector){throw new IllegalArgumentException("Rift source has no socket routes");}
            },resources.math());
            scene=new NativeSolarWarlockMeleeParticleScene(this,cast.batch);auxiliary=new NativeSolarWarlockMeleeAuxiliary(this);
            timeline=new NativeThermiteSourceTimeline(Objects.requireNonNull(TIMELINES.get(sequence)),cast.random.state(),this);
        }
        @Override public NativeSolarGrenadeFactory.Resources resource(){return resources;}
        @Override public int sourceWrapper(){return NativeSolarRiftFieldScene.sourceWrapper(cast.event.inventoryHash());}
        @Override public NativeSolarMcSpace space(){return cast.space;}
        @Override public int ownerViewClass(){return 0;}
        @Override public int ownerViewMask(){return 255;}
        @Override public List<NativeSolarWork33.Pose> poses(int selector){return particlePoses(selector,"");}
        @Override public Object identity(){return this;}
        @Override public int scope(){return sequence==COMMON?0:1;}
        @Override public int sequence(){return sequence;}
        @Override public int actorId(){return 1;}
        @Override public long sourceNow(){return cast.sourceNow();}
        @Override public NativeSolarMcParticleScene.Inputs inputs(){return cast.inputs;}
        @Override public List<NativeSolarWork33.Pose> particlePoses(int selector,String particle){return routes.refreshed(selector,0,25).stream().filter(p->(p.flags0()&1)!=0).map(p->Objects.requireNonNull(p.pose())).toList();}
        @Override public float[] motion(){return new float[4];}
        @Override public NativeSolarObjectChannels.Snapshot channels(){return NativeSolarRiftFieldScene.this.channels();}
        @Override public float scalar(int key){return switch(key){
            case 0x0E2D352E -> cast.remainingSeconds();
            case 0xE729F6E8 -> relationship();
            case 0xDC44E70B -> cast.viewerActor()==1?1:0;
            default -> throw new IllegalArgumentException("Unbound Rift field input "+Integer.toHexString(key));
        };}
        @Override public float selectDuration(NativeThermiteSourceTimeline.Work work,float authored){return authored;}
        @Override public void start(NativeThermiteSourceTimeline.Work work,NativeSolarWorkClock.State clock,float elapsed){
            if(work.kind()==34){
                if(projectionStamp!=null&&!projectionStamp.destroyed)throw new IllegalStateException("Rift projector recreated before retirement");
                projectionStamp=NativeSolarRiftFieldProjection.spawn(NativeSolarRiftFieldScene.this,sequence,work.index(),clock,elapsed);return;
            }
            var cb=callbacks.computeIfAbsent(work.index(),index->{
                // Kind0 has no original callbacks (zero registration table
                // entry); its complete clocks stay in the original timeline.
                if(work.kind()==0)return NativeSolarSequenceOwner.Callbacks.NONE;
                if(work.kind()==39){var flare=new NativeSolarRiftFieldFlare(this,index,clock);flares.put(index,flare);return flare.callbacks();}
                if(work.kind()==23||work.kind()==33){
                    return auxiliary.create(work,clock);
                }
                if(work.kind()!=4||!PARTICLES.get(sequence).contains(index))throw new IllegalArgumentException("Unselected Rift Work kind");

                var original=cast.batch.createWork(cast.batch.sourceDefinition(sequence,index),clock,scene);
                particleWorks.put(index,original);return original.callbacks();
            });
            if(cb.hasStart08())cb.start08(work.index(),clock,elapsed);
        }
        @Override public void end(NativeThermiteSourceTimeline.Work work,NativeSolarWorkClock.State clock){var cb=callbacks.get(work.index());if(cb!=null&&cb.hasEnd10())cb.end10(work.index(),clock);retire(work);}
        @Override public void stop(NativeThermiteSourceTimeline.Work work,NativeSolarWorkClock.State clock){var cb=callbacks.get(work.index());if(cb!=null&&cb.hasStop18())cb.stop18(work.index(),clock);retire(work);}
        private void retire(NativeThermiteSourceTimeline.Work work){if(work.kind()==4)cast.batch.stopMcWork(this,work.index());if(work.kind()==34)closeProjection();}
        @Override public void update(NativeThermiteSourceTimeline.Work work,NativeSolarWorkClock.State clock,float delta){var cb=callbacks.get(work.index());if(cb!=null&&cb.hasTick30())cb.tick30(work.index(),clock,delta);}
        @Override public void visibility(NativeThermiteSourceTimeline.Work work,NativeSolarWorkClock.State clock,boolean hidden){var cb=callbacks.get(work.index());if(cb!=null&&cb.hasVisibility48())cb.visibility48(work.index(),clock,hidden);}
        @Override public void completed(){}
    }
    private static NativeSolarObjectChannels.Row row(int key,float value){return new NativeSolarObjectChannels.Row(key,NativeSolarNamedGraph.Vec4.broadcastBits(Float.floatToRawIntBits(value)));}
    private static int hex(String value){return Integer.parseUnsignedInt(value,16);}
    private static NativeSolarWork33.Pose pose(JsonArray values){float[] q=new float[4],p=new float[4];for(int i=0;i<4;i++){q[i]=Float.intBitsToFloat(values.get(i).getAsInt());p[i]=Float.intBitsToFloat(values.get(i+4).getAsInt());}return new NativeSolarWork33.Pose(q,p);}
    private static List<NativeSolarWork33.Pose> poses(JsonArray rows){var result=new ArrayList<NativeSolarWork33.Pose>();for(var row:rows)result.add(pose(row.getAsJsonArray()));return result;}
    private static NativeSolarRoutes.Definition routes(JsonObject data){
        int seq=hex(data.get("sequence").getAsString());var groups=new ArrayList<NativeSolarRoutes.Group>();var routes=new ArrayList<NativeSolarRoutes.Route>();
        for(var value:data.getAsJsonArray("groups")){var row=value.getAsJsonObject();var a=row.getAsJsonArray("fields");groups.add(new NativeSolarRoutes.Group(row.get("offset").getAsInt(),a.get(0).getAsInt(),a.get(1).getAsInt(),a.get(2).getAsInt(),a.get(3).getAsInt(),a.get(4).getAsInt()));}
        for(var value:data.getAsJsonArray("routes")){var row=value.getAsJsonObject();routes.add(new NativeSolarRoutes.Route(row.get("offset").getAsInt(),row.get("kind").getAsInt(),row.get("start").getAsInt(),row.get("count").getAsInt(),row.get("flags").getAsInt(),hex(row.get("name").getAsString()),row.get("actor").getAsInt()));}
        var flags=new ArrayList<Integer>();for(var value:data.getAsJsonArray("flags"))flags.add(value.getAsInt());return new NativeSolarRoutes.Definition(seq,groups,routes,poses(data.getAsJsonArray("poses")),flags,poses(data.getAsJsonArray("external")));
    }
}
