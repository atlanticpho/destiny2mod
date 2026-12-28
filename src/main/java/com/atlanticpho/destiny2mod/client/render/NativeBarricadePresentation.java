package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.ability.NativeSolarGrenadePhaseClock;
import com.atlanticpho.destiny2mod.ability.NativeSolarNamedGraph;
import com.atlanticpho.destiny2mod.ability.NativeSkillMetric;
import com.atlanticpho.destiny2mod.ability.NativeTitanBarricadeSources;
import com.google.gson.JsonObject;
import java.io.IOException;
import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Quaternionf;

/** Actual paid MC barricade placement owns one source world presentation.
 * Its original model/materials and basic birth/sustain/end Work clocks are
 * reused. MC supplies health, lifetime, the common metric and explicit inputs
 * below; unresolved source parent/modifier producers remain distinct. */
public final class NativeBarricadePresentation {
    /** kind:0 placed,1 actual hurt,2 terminal. Positions are absolute MC world
     * coordinates; serverTick is this event's actual tick, never packet age. */
    public record Event(int ownerId,long castIdentity,long inventoryHash,int barrierId,int kind,
                        long serverTick,long birthTick,long deadline,Vec3 position,Vec3 normal,
                        float health,float maxHealth,float width,float height) {}
    /** Deliberate MC interfaces. No absent-provider default is accepted here.
     * The original A7/DC44/875C production meanings have not been proved. */
    public record McInputs(float semanticUnknownA7McPolicy,float semanticUnknownDc44McPolicy,
                           float semanticUnknown1212McPolicy,float semanticUnknownA16McPolicy) {
        public McInputs {if(!Float.isFinite(semanticUnknownA7McPolicy)||semanticUnknownA7McPolicy<=0||!Float.isFinite(semanticUnknownDc44McPolicy)
            ||!Float.isFinite(semanticUnknown1212McPolicy)||!Float.isFinite(semanticUnknownA16McPolicy))throw new IllegalArgumentException("Explicit finite MC barricade inputs required");}
    }
    private static final Map<NativeSolarGrenadeOwner.Identity,Cast> CASTS=new LinkedHashMap<>();
    private static final Map<NativeSolarGrenadeOwner.Identity,NavigableMap<Long,Event>> EVENTS=new LinkedHashMap<>();
    private static final Map<NativeSolarGrenadeOwner.Identity,Long> TOMBSTONES=new LinkedHashMap<>();

    /** MC fault guard only: source tails reach5.05s, beyond the previous4s guard. */
    private static final double MC_TAIL_WATCHDOG_SECONDS=15;
    private static final Map<Integer,NativeThermiteSourceTimeline.Plan> sequences=new HashMap<>();
    private record WorkInput(int sequence,int target,int name,String key,NativeSolarWork2.Definition definition,
                             NativeSolarObjectExpressions.Program expression){}
    private record ChannelTemplate(float[] initial,int references){}
    private static final Map<Long,WorkInput> work2=new HashMap<>();
    private static final Map<Long,ChannelTemplate> channelTemplates=new HashMap<>();
    private static final Map<Integer,NativeSolarNamedGraph.Vec4> conditionalReceivers=new HashMap<>();
    private static final Map<Integer,JsonObject> terminalContracts=new HashMap<>();
    private static NativeSolarGrenadeFactory.Resources resources;
    private static ClientLevel level;
    private static McInputs configuredInputs;
    static final float SOURCE_UNITS_PER_BLOCK=NativeSkillMetric.SOURCE_UNITS_PER_BLOCK;
    static boolean enabled(){return NativeBarricadeSourceAssetPins.RUNTIME_ADMITTED;}
    public static void configureMcInputs(McInputs values){configuredInputs=Objects.requireNonNull(values);}

    static void install(NativeSolarGrenadeFactory.Resources value)throws IOException {
        resources=value;
    }
    static void prepareSources(NativeSolarSourceAssets assets)throws IOException {
        if(!enabled())return;
        for(var v:assets.parameter("barricade_timeline").getAsJsonArray("sequences")){
            var row=v.getAsJsonObject();sequences.put(hex(row.get("sequence").getAsString()),new NativeThermiteSourceTimeline.Plan(row));}
        assets.installEmitters("barricade_emitters");
        var source=assets.parameter("barricade_work2");
        for(var v:source.getAsJsonArray("works")){
            var row=v.getAsJsonObject();
            int seq=hex(row.get("sequence").getAsString());
            String name=row.get("key").getAsString();
            work2.put(key(seq,row.get("work").getAsInt()),new WorkInput(seq,row.get("target").getAsInt(),hex(name),name,
                    NativeSolarWork2.Definition.read(HexFormat.of().parseHex(row.get("raw112").getAsString())),
                    NativeSolarObjectExpressions.prepare(row.getAsJsonObject("expression"))));
        }
        for(var v:source.getAsJsonArray("channels")){
            var row=v.getAsJsonObject();channelTemplates.put(key(hex(row.get("sequence").getAsString()),row.get("index").getAsInt()),new ChannelTemplate(vector(sourceBits(row)),row.get("initial_active_references").getAsInt()));}
        for(var v:assets.parameter("barricade_runtime_inputs").getAsJsonArray("conditional_receivers")){
            var row=v.getAsJsonObject();conditionalReceivers.put(hex(row.get("sequence").getAsString()),sourceBits(row));}
        for(var v:assets.parameter("barricade_terminal_surfaces").getAsJsonArray("children")){
            var row=v.getAsJsonObject();terminalContracts.put(hex(row.get("wrapper").getAsString()),row);}
    }
    static void retireSources(){sequences.clear();work2.clear();channelTemplates.clear();conditionalReceivers.clear();terminalContracts.clear();}
    static void clear(){for(var c:CASTS.values())c.close();CASTS.clear();EVENTS.clear();TOMBSTONES.clear();resources=null;level=null;}
    private static void sync(){var actual=Minecraft.getInstance().level;if(actual!=level){for(var c:CASTS.values())c.close();CASTS.clear();EVENTS.clear();TOMBSTONES.clear();level=actual;}
        if(level!=null)TOMBSTONES.entrySet().removeIf(e->e.getValue()<level.getGameTime());}
    public static void receive(Event e){if(!enabled())return;sync();if(level==null||e.castIdentity()<=0||e.ownerId()<0||e.barrierId()<0||e.kind()<0||e.kind()>2
        ||!NativeTitanBarricadeSources.supports(e.inventoryHash())||e.birthTick()>e.serverTick()||e.deadline()<e.birthTick()
        ||!finite(e.position())||!finite(e.normal())||!Float.isFinite(e.health())||!Float.isFinite(e.maxHealth())||e.maxHealth()<=0
        ||!Float.isFinite(e.width())||e.width()<=0||!Float.isFinite(e.height())||e.height()<=0)return;
        var id=new NativeSolarGrenadeOwner.Identity(e.ownerId(),e.castIdentity());if(TOMBSTONES.containsKey(id))return;
        if(!EVENTS.containsKey(id)&&EVENTS.size()>=256)retire(EVENTS.keySet().iterator().next(),"capacity");
        var rows=EVENTS.computeIfAbsent(id,k->new TreeMap<>());long eventKey=e.serverTick()*4+e.kind();
        var previous=rows.get(eventKey);
        // Several real damage sources may hurt the shield in one tick. Keep
        // the lowest authoritative HP for that HURT, including after the
        // simulation cursor consumed its first packet. A terminal is final.
        if(previous==null||e.kind()==1&&e.health()<previous.health()){
            rows.put(eventKey,e);var cast=CASTS.get(id);
            if(cast!=null&&cast.terminal==null&&e.kind()==1&&eventKey<=cast.consumed
                    &&e.serverTick()>=cast.latest.serverTick()&&e.health()<cast.latest.health())cast.latest=e;}
        if(rows.size()>1024)throw new IllegalStateException("Barricade event history exceeded its bounded MC lifetime");}
    private static void retire(NativeSolarGrenadeOwner.Identity id,String reason){var c=CASTS.remove(id);if(c!=null)c.close();EVENTS.remove(id);if(level!=null)TOMBSTONES.put(id,level.getGameTime()+1200);
        while(TOMBSTONES.size()>1024)TOMBSTONES.remove(TOMBSTONES.keySet().iterator().next());}
    static List<Cast> liveCasts(float partial){
        if(CASTS.isEmpty()&&EVENTS.isEmpty())return List.of();if(!enabled()||resources==null)return List.of();sync();if(level==null)return List.of();double now=(level.getGameTime()+partial)/20.0;
        for(var row:List.copyOf(EVENTS.entrySet())){
            var c=CASTS.get(row.getKey());
            var placed=c==null?row.getValue().values().stream().filter(e->e.kind()==0).findFirst().orElse(null):c.placed;
            if(placed==null){
                if(now>row.getValue().lastEntry().getValue().deadline()/20.0+MC_TAIL_WATCHDOG_SECONDS)
                    retire(row.getKey(),"missing_creation");
                continue;
            }
            if(c==null){var owner=level.getEntity(row.getKey().owner());
                c=new Cast(row.getKey(),owner,placed,Objects.requireNonNull(configuredInputs,"MC barricade inputs must be explicitly configured"));CASTS.put(row.getKey(),c);}
            c.advance(now,row.getValue());
            if(c.sourceDrained())retire(row.getKey(),"source_tail_retired");
            else if(now>Math.max(placed.deadline()/20.0,c.terminal==null?0:c.terminal.serverTick()/20.0)+MC_TAIL_WATCHDOG_SECONDS)
                retire(row.getKey(),"source_tail_watchdog");
        }return List.copyOf(CASTS.values());}

    static final class Cast implements NativeSolarMcParticleCollector.Source {
        final NativeSolarGrenadeOwner.Identity id;final Entity owner;final Event placed;final McInputs mcInputs;
        final NativeSolarMcSpace space;final NativeBarricadeParticleScene.Batch batch;
        final NativeSolarWorkClock.SharedRandom random;final NativeSolarMcParticleScene.Inputs inputs=new Inputs();
        final com.atlanticpho.destiny2mod.ability.NativeSolarActorState.Registry registry=new com.atlanticpho.destiny2mod.ability.NativeSolarActorState.Registry();
        final List<Phase> phases=new ArrayList<>();final Phase phase;
        TerminalSurface terminalSurface;
        final NativeSolarNamedGraph.Vec4 conditionalReceiver;
        Vec3 wallPoint;
        int poseRevision;
        Event latest,terminal;double simulationTime;long consumed=-1;float smoothedHealth;
        Cast(NativeSolarGrenadeOwner.Identity id,Entity owner,Event placed,McInputs mcInputs){this.id=id;this.owner=owner;this.placed=placed;this.mcInputs=mcInputs;latest=placed;wallPoint=placed.position();
            space=new NativeSolarMcSpace(placed.position(),SOURCE_UNITS_PER_BLOCK);random=new NativeSolarWorkClock.SharedRandom((int)(id.cast()^id.owner()));
            batch=new NativeBarricadeParticleScene.Batch(resources.assets(),()->{random.originalNextUpper16();return random.state();},id);
            simulationTime=placed.birthTick()/20.0;registry.publish(0,1,0,-1,0,null);registry.publish(1,2,0,0,0,null);
            int sequence=NativeTitanBarricadeSources.require(placed.inventoryHash()).sequence();
            conditionalReceiver=Objects.requireNonNull(conditionalReceivers.get(sequence),"Barricade source receiver is not staged");
            phase=new Phase(this,sequence);phases.add(phase);phase.timeline.start(0);}
        NativeSolarGrenadeFactory.Resources resource(){return resources;}
        @Override public NativeSolarGrenadeOwner.Identity identity(){return id;}
        @Override public NativeSkillParticleBatch particles(){return batch;}
        @Override public void refreshParticlePlacements(){batch.refreshPlacements();}
        void relocate(Vec3 point){
            if(!wallPoint.equals(point)){wallPoint=point;poseRevision++;}
        }
        NativeSolarMcSpace space(){return space;}
        int viewerActor(){return owner!=null&&owner==Minecraft.getInstance().player?0:-1;}
        long sourceNow(){return NativeSolarGrenadePhaseClock.toSourceTicks((float)simulationTime);}
        List<NativeSolarMcLightFrame.Input> lights(){return phase.auxiliary.lights();}
        List<NativeSolarMcScreenFrame.Input> screens(){return phase.auxiliary.screens();}
        void advance(double now,NavigableMap<Long,Event> history){int limit=2400;
            if(terminal==null&&level.getEntity(placed.barrierId()) instanceof com.atlanticpho.destiny2mod.ability.BarricadeEntity wall)
                relocate(wall.position());
            while(simulationTime+1.0/60<=now&&limit-->0){simulationTime+=1.0/60;
                for(var row:history.tailMap(consumed,false).entrySet()){
                    if(row.getValue().serverTick()/20.0>simulationTime)break;latest=row.getValue();consumed=row.getKey();
                    if(latest.kind()==2&&terminal==null){terminal=latest;relocate(terminal.position());phase.stopSustain();}}
                // Original8767 interpolator mode2, rise/fall2 per second. The
                // target is explicitly MC health/maxHealth, not a native unit.
                float target=health();smoothedHealth+=Math.clamp(target-smoothedHealth,-2f/60,2f/60);
                boolean existingTerminal=terminalSurface!=null;
                phase.advance(NativeSolarGrenadePhaseClock.toSourceTicks(1f/60));
                if(existingTerminal)terminalSurface.advance(NativeSolarGrenadePhaseClock.toSourceTicks(1f/60));
            }batch.expireStoppedTails(sourceNow());}
        boolean sourceDrained(){return terminal!=null&&phase.stopped&&!phase.timeline.active()&&phase.auxiliary.released()&&batch.empty()&&(terminalSurface==null||!terminalSurface.alive);}
        float health(){return terminal!=null?0:Math.clamp(latest.health()/latest.maxHealth(),0,1);}
        float relationship(){var viewer=Minecraft.getInstance().player;return owner!=null&&(viewer==owner||viewer!=null&&viewer.isAlliedTo(owner))?1:0;}
        boolean terminalSurfaceVisible(){return terminalSurface!=null&&terminalSurface.alive;}
        double terminalSurfaceAge(){return terminalSurface==null?-1:simulationTime-terminalSurface.started;}
        boolean surfaceVisible(){return terminalSurfaceVisible()||terminal==null&&!phase.stopped;}
        boolean distortionVisible(){return terminal==null&&!phase.stopped;}
        String modelTag(){return terminalSurfaceVisible()?terminalSurface.contract.get("model").getAsString():NativeTitanBarricadeSources.require(placed.inventoryHash()).model();}
        Map<String,float[]> surfaceInputs(){if(terminalSurfaceVisible())return terminalSurface.inputs();var rows=new LinkedHashMap<String,float[]>();var actual=phase.channels();
            for(var row:actual.rows())rows.put(java.util.HexFormat.of().withUpperCase().toHexDigits(row.name()),vector(row.value()));
            // The TFX map carries an op92 *read result*, not a graph write.
            // Keep A32 absent from the graph/payload; invoke its real52742D
            // missing-name branch here, where the C330FC material consumes it.
            rows.put("A32F6358",vector(actual.originalOp92(0xA32F6358)));return Map.copyOf(rows);}
        /** Original model coordinates and origin remain intact. The shared
         * frame applies the one character-relative metric isotropically. */
        float[] mcModelToWorld(NativeSolarWork33.Pose actual){var pose=terminalSurfaceVisible()?terminalSurface.creationPose:actual;var q=pose.rotation();var p=pose.positionScale();
            return new Matrix4f().translate(p[0],p[1],p[2]).rotate(new Quaternionf(q[0],q[1],q[2],q[3])).scale(p[3]).get(new float[16]);}
        void close(){phase.stop();if(terminalSurface!=null)terminalSurface.stop();batch.clearMcWorld();}
        void createTerminalSurface(NativeThermiteSourceTimeline.Work work){
            if(terminalSurface!=null)return;
            int wrapper=hex(work.source().getAsJsonObject("declared_child").get("wrapper").getAsString());
            var contract=Objects.requireNonNull(terminalContracts.get(wrapper),"Selected barricade terminal child is not staged");
            int selector=contract.get("frame_selector").getAsInt();var actual=phase.poses(selector);
            if(contract.get("creation_kind").getAsInt()!=2||contract.get("selected_route_kind").getAsInt()!=0||actual.size()!=1)
                throw new IllegalArgumentException("Selected barricade child is not the single actual owner-frame creation");
            terminalSurface=new TerminalSurface(this,contract,actual.getFirst());terminalSurface.timeline.start(0);
        }
        private final class Inputs implements NativeSolarMcParticleScene.Inputs {
            @Override public NativeSolarParticleCpu.Inputs cpuInputs(NativeSolarSourceAssets.Cpu cpu,NativeSolarObjectChannels.Snapshot channels,float dt){var named=NativeSolarParticleCpu.namedRows(channels);float seconds=(float)simulationTime;
                return new NativeSolarParticleCpu.Inputs(Map.of(0,seconds,1,seconds),named,Map.of(135,NativeSolarMcFrameBindings.sceneVector135()),resources.math());}
            @Override public NativeSolarSourceInputs.Bounds bounds(NativeSolarSourceAssets.Cpu cpu,List<NativeSolarWork33.Pose> poses){var p=poses.getFirst().positionScale();return new NativeSolarSourceInputs.Bounds(p[0],p[1],p[2],placed.width()*SOURCE_UNITS_PER_BLOCK);}
            @Override public NativeSolarSourceInputs.View camera(){var p=space.positionFromMc(Minecraft.getInstance().gameRenderer.getMainCamera().getPosition());return new NativeSolarSourceInputs.View((float)p.x,(float)p.y,(float)p.z,1);}
            @Override public NativeSolarSourceInputs.OriginalLength originalLength(){return(x,y,z)->resources.math().squareRoot(x*x+y*y+z*z);}
            @Override public float initialSceneScalar(NativeSolarSourceInputs.Bounds bounds){return NativeSolarSourceInputs.initialSceneScalar(false,null);}
            @Override public int creationFlags(NativeSolarSourceAssets.Cpu cpu,NativeSolarChildActors.Node node){return 0;}
            @Override public int ownerViewClass(){return 0;}
            @Override public int ownerViewMask(){return 255;}
            @Override public boolean forceVisible(int a,int b){return(a&b&0x78)!=0;}
        }
    }

    static final class Phase implements NativeThermiteSourceTimeline.Host {
        final Cast cast;final int sequence,scope=1,actorId=1;
        final NativeThermiteSourceTimeline timeline;final NativeBarricadeParticleScene scene;final NativeBarricadeAuxiliary auxiliary;
        final NativeSolarRoutes routes;final NativeSolarSockets sockets;final NativeSolarSockets.Model socketModel;
        final Map<Integer,NativeSolarSequenceOwner.Callbacks> callbacks=new LinkedHashMap<>();
        final Map<Integer,NativeSolarWork2.Channel> localChannels=new HashMap<>();boolean stopped,terminalBranchLatched;
        Phase(Cast cast,int sequence){this.cast=cast;this.sequence=sequence;scene=new NativeBarricadeParticleScene(this,cast.batch);auxiliary=new NativeBarricadeAuxiliary(this);
            int component=sequence==0x80C33171?0x80C37465:0x80C37404;
            var source=NativeBarricadeSocketSources.require(component);
            // Source819D binds C3A559:9AA9 entity pose (no bones). Socket
            // translations share the untouched model origin and common metric.
            socketModel=new NativeSolarSockets.Model(source,1,1,new NativeSolarEntityPose(cast.registry,1,new NativeSolarEntityPose.Scene(){
                @Override public NativeSolarWork33.Pose originalC0D0(int entity){return pose();}
                @Override public NativeSolarEntityPose.Adjustment originalAdjustment(int entity){throw new IllegalStateException("MC barricade has no source bit21 adjustment");}}));
            socketModel.linkOriginalOrder(List.of(socketModel));
            sockets=new NativeSolarSockets(new NativeSolarSockets.Scene(){
                @Override public NativeSolarSockets.Model originalSocketComponent(int entity){if(entity!=1)throw new IllegalArgumentException("Foreign barricade socket entity");return socketModel;}
                @Override public NativeSolarWork33.Pose originalEntityPose(int entity){return pose();}
                @Override public boolean originalComponentOwnerInactive(int entity){return stopped;}
                // All selected source rows use condition0, the base root bit.
                // MC explicitly admits this owned base component; extensions
                // and unrelated source condition indices are never admitted.
                @Override public boolean originalRootBit(int owner,int tag,int index){if(owner!=1||tag!=component||index!=0)throw new IllegalArgumentException("Unbound barricade socket condition");return !stopped;}
                @Override public int originalEntityFlags4(int entity){return cast.registry.require(1).flags4();}
                @Override public void invalidateOriginalEntitySockets10F0210(int entity){}});
            routes=new NativeSolarRoutes(NativeBarricadeRouteSources.require(sequence),new NativeSolarRoutes.Inputs(){
                @Override public NativeSolarWork33.Pose ownerPose(){return pose();}
                @Override public int entityPoseRevision48(){return cast.poseRevision;}
                @Override public NativeSolarRoutes.Socket bindSocket(int name,int selector){return sockets.bind(1,name,selector);}
                @Override public float[] actorAttachmentPosition(){return null;}},cast.resource().math());
            timeline=new NativeThermiteSourceTimeline(Objects.requireNonNull(sequences.get(sequence)),(int)cast.id.cast(),this);}
        boolean targetBolt(){return false;}
        Quaternionf quaternion(){var d=cast.space.directionFromMc(cast.placed.normal()).normalize();return new Quaternionf().rotationTo(1,0,0,(float)d.x,(float)d.y,(float)d.z);}
        NativeSolarWork33.Pose pose(){var q=quaternion();
            var point=cast.space.positionFromMc(cast.wallPoint);
            return new NativeSolarWork33.Pose(q.x,q.y,q.z,q.w, (float)point.x,(float)point.y,(float)point.z,1);}
        List<NativeSolarWork33.Pose> poses(int selector){return routes.refreshed(selector,0,25).stream().filter(r->(r.flags0()&1)!=0&&r.pose()!=null).map(NativeSolarLightView.RoutedPose::pose).toList();}
        NativeSolarLightView.RoutedPose route(int selector,int mode){routes.refreshOriginalCache();return routes.resolve(selector,mode);}
        List<NativeSolarWork33.Pose> particlePoses(int selector,String tag){return poses(selector);}
        float[] motion(){return new float[4];}
        NativeSolarObjectChannels.Snapshot channels(){var rows=new ArrayList<NativeSolarObjectChannels.Row>();
            add(rows,0xB03893DF,cast.health());add(rows,0x8767AD1C,cast.smoothedHealth);add(rows,0xE729F6E8,cast.relationship());
            add(rows,0x414428AF,(float)Math.max(0,cast.placed.deadline()/20.0-cast.simulationTime));
            add(rows,0xA7A7FE43,cast.mcInputs.semanticUnknownA7McPolicy());add(rows,0xDC44E70B,cast.mcInputs.semanticUnknownDc44McPolicy());
            add(rows,0x1212F42C,cast.mcInputs.semanticUnknown1212McPolicy());add(rows,0xA16E5919,cast.mcInputs.semanticUnknownA16McPolicy());
            // These are separate absent creation paths: no MC parent A32
            // publisher, and no selected C332FC/330D2 conditional Work65/55.
            // Keep the original receiver values; do not call them native constants.
            // A32 is intentionally absent: the original op92 consumer has its
            // own missing-name path. A real parent value is not overwritten.
            rows.add(new NativeSolarObjectChannels.Row(0xC4CB9B3E,cast.conditionalReceiver));
            for(var row:work2.values())if(row.sequence==sequence){int target=row.target;var ch=localChannels.get(target);if(ch!=null)rows.add(new NativeSolarObjectChannels.Row(row.name,bits(ch.value)));}
            return NativeSolarObjectChannels.writeOriginal(rows);}
        @Override public float scalar(int key){return Float.intBitsToFloat(channels().originalOp92(key).xBits());}
        @Override public float selectDuration(NativeThermiteSourceTimeline.Work work,float authored){return authored;}
        @Override public void start(NativeThermiteSourceTimeline.Work work,NativeSolarWorkClock.State clock,float elapsed){
            if(work.kind()==4){var cb=callbacks.get(work.index());if(cb==null){
                var def=cast.batch.sourceDefinition(sequence,work.index());
                cb=cast.batch.createWork(def,clock,scene).callbacks();callbacks.put(work.index(),cb);}
                cb.start08(work.index(),clock,elapsed);}
            else if(work.kind()==23||work.kind()==33){var cb=callbacks.computeIfAbsent(work.index(),i->auxiliary.create(work,clock));if(cb.hasStart08())cb.start08(work.index(),clock,elapsed);}
            else if(work.kind()==2){var data=Objects.requireNonNull(work2.get(key(sequence,work.index())));int target=data.target;var channel=localChannels.computeIfAbsent(target,i->{
                var original=Objects.requireNonNull(channelTemplates.get(key(sequence,i)));return new NativeSolarWork2.Channel(original.initial,original.references);});
                var cb=NativeSolarWork2.callbacks(data.definition,new NativeSolarWork2.Inputs(){
                    @Override public void activateOriginalSourceChannel(int index,boolean enabled){if(index!=target)throw new IllegalArgumentException("Barricade Work2 target differs");}
                    @Override public NativeSolarWork2.Channel originalOwnerChannel(int index){if(index!=target)throw new IllegalArgumentException("Barricade Work2 target differs");return channel;}
                    @Override public float[] evaluateOriginal9205(float[] progress){return data.expression.evaluate(Map.of("original_progress_input0",progress));}});
                callbacks.put(work.index(),cb);cb.start08(work.index(),clock,elapsed);}
            else if(work.kind()==6){
                NativeArcSkillAudio.placedWork(cast.placed.inventoryHash(),sequence,work.index(),
                        cast.owner,cast.id.cast(),cast.wallPoint,0);
            }
            else if(work.kind()==16){cast.createTerminalSurface(work);clock.remainingTicks=0;}
        }
        @Override public void end(NativeThermiteSourceTimeline.Work w,NativeSolarWorkClock.State s){var cb=callbacks.get(w.index());if(cb!=null&&cb.hasEnd10())cb.end10(w.index(),s);if(w.kind()==4)cast.batch.stopMcWork(this,w.index());}
        @Override public void stop(NativeThermiteSourceTimeline.Work w,NativeSolarWorkClock.State s){var cb=callbacks.get(w.index());if(cb!=null&&cb.hasStop18())cb.stop18(w.index(),s);if(w.kind()==4)cast.batch.stopMcWork(this,w.index());}
        @Override public void update(NativeThermiteSourceTimeline.Work w,NativeSolarWorkClock.State s,float dt){var cb=callbacks.get(w.index());if(cb!=null&&cb.hasTick30())cb.tick30(w.index(),s,dt);}
        @Override public void visibility(NativeThermiteSourceTimeline.Work w,NativeSolarWorkClock.State s,boolean hidden){var cb=callbacks.get(w.index());if(cb!=null&&cb.hasVisibility48())cb.visibility48(w.index(),s,hidden);}
        @Override public void completed(){}
        void stopSustain(){timeline.stopSubtree(false,3);}
        void advance(long delta){
            if(stopped)return;timeline.advance(delta);
            if(cast.terminal!=null){
                // Both selected source sequences have the same G5 latch:
                // B038 below.0001 starts W18 and G6 once (restart=false).
                // Its indefinite gate does not naturally finish at HP0.
                boolean endingActive=timeline.subtreeActive(true,18)||timeline.subtreeActive(false,6);
                if(endingActive)terminalBranchLatched=true;
                else if(terminalBranchLatched){
                    // Explicit MC owner removal closes the spent latch and
                    // other owner-bound Works only after actual end clocks.
                    // CPU records and the independent0.4s child remain alive.
                    timeline.stopSubtree(false,5);stop();
                }
            }
        }
        void stop(){if(stopped)return;stopped=true;timeline.stopAll();}
    }
    /** Work28's actual visible child. Its four1-second Work2 declarations
     * do not set actor lifetime: the independently bound2EA3 remaining getter
     * is a source constant0.4s and feeds the child's3FCB5CF1 material input. */
    static final class TerminalSurface implements NativeThermiteSourceTimeline.Host {
        final Cast cast;final JsonObject contract;final int sequence;final double started;
        final NativeSolarWork33.Pose creationPose;
        final NativeThermiteSourceTimeline timeline;
        final Map<Integer,NativeSolarWork2.Channel> channels=new HashMap<>();
        final Map<Integer,NativeSolarSequenceOwner.Callbacks> callbacks=new HashMap<>();
        long remaining;boolean alive=true;
        TerminalSurface(Cast cast,JsonObject contract,NativeSolarWork33.Pose creationPose){this.cast=cast;this.contract=contract;this.creationPose=creationPose;started=cast.simulationTime;
            sequence=hex(contract.get("sequence").getAsString());remaining=NativeSolarGrenadePhaseClock.toSourceTicks(contract.get("lifetime_seconds").getAsFloat());
            timeline=new NativeThermiteSourceTimeline(Objects.requireNonNull(sequences.get(sequence)),(int)cast.id.cast(),this);}
        void advance(long dt){if(!alive)return;remaining-=Long.compareUnsigned(dt,remaining)>0?remaining:dt;
            if(remaining==0){stop();return;}timeline.advance(dt);}
        void stop(){if(!alive)return;alive=false;timeline.stopAll();}
        Map<String,float[]> inputs(){var values=new HashMap<String,float[]>();
            put(values,"A7A7FE43",cast.mcInputs.semanticUnknownA7McPolicy());put(values,"A16E5919",cast.mcInputs.semanticUnknownA16McPolicy());
            put(values,"1212F42C",cast.mcInputs.semanticUnknown1212McPolicy());put(values,"E729F6E8",cast.relationship());
            // The child imports the dying parent's B038=0. Its own original
            // mode2 interpolator starts0 and targets0; no parent smoothing is copied.
            put(values,"B03893DF",0);put(values,"8767AD1C",0);
            put(values,"3FCB5CF1",NativeSolarWorkClock.ticksToSeconds(remaining));
            for(var row:work2.values())if(row.sequence==sequence){var ch=channels.get(row.target);
                if(ch!=null)values.put(row.key,ch.value.clone());}
            return Map.copyOf(values);}
        @Override public float scalar(int key){
            NativeSolarWork2.Channel active=null;
            for(var row:work2.values())if(row.sequence==sequence&&row.name==key){
                var ch=channels.get(row.target);
                if(ch!=null)active=ch;
            }
            if(active!=null)return active.value[0];
            return switch(key){
                case 0xA7A7FE43 -> cast.mcInputs.semanticUnknownA7McPolicy();
                case 0xA16E5919 -> cast.mcInputs.semanticUnknownA16McPolicy();
                case 0x1212F42C -> cast.mcInputs.semanticUnknown1212McPolicy();
                case 0xE729F6E8 -> cast.relationship();
                case 0xB03893DF,0x8767AD1C -> 0;
                case 0x3FCB5CF1 -> NativeSolarWorkClock.ticksToSeconds(remaining);
                default -> throw new IllegalArgumentException("Unbound terminal source scalar");
            };
        }
        @Override public float selectDuration(NativeThermiteSourceTimeline.Work work,float authored){return authored;}
        @Override public void start(NativeThermiteSourceTimeline.Work work,NativeSolarWorkClock.State clock,float elapsed){
            if(work.kind()!=2)throw new IllegalArgumentException("Unexpected terminal child work");
            var row=Objects.requireNonNull(work2.get(key(sequence,work.index())));int target=row.target;
            var ch=channels.computeIfAbsent(target,index->{var original=Objects.requireNonNull(channelTemplates.get(key(sequence,index)));
                return new NativeSolarWork2.Channel(original.initial,original.references);});
            var cb=NativeSolarWork2.callbacks(row.definition,new NativeSolarWork2.Inputs(){
                @Override public void activateOriginalSourceChannel(int index,boolean enabled){if(index!=target)throw new IllegalArgumentException("Foreign terminal channel");}
                @Override public NativeSolarWork2.Channel originalOwnerChannel(int index){if(index!=target)throw new IllegalArgumentException("Foreign terminal channel");return ch;}
                @Override public float[] evaluateOriginal9205(float[] progress){return row.expression.evaluate(Map.of("original_progress_input0",progress));}});
            callbacks.put(work.index(),cb);cb.start08(work.index(),clock,elapsed);}
        @Override public void end(NativeThermiteSourceTimeline.Work work,NativeSolarWorkClock.State clock){var cb=callbacks.get(work.index());if(cb!=null&&cb.hasEnd10())cb.end10(work.index(),clock);}
        @Override public void stop(NativeThermiteSourceTimeline.Work work,NativeSolarWorkClock.State clock){var cb=callbacks.get(work.index());if(cb!=null&&cb.hasStop18())cb.stop18(work.index(),clock);}
        @Override public void update(NativeThermiteSourceTimeline.Work work,NativeSolarWorkClock.State clock,float dt){var cb=callbacks.get(work.index());if(cb!=null&&cb.hasTick30())cb.tick30(work.index(),clock,dt);}
        @Override public void visibility(NativeThermiteSourceTimeline.Work work,NativeSolarWorkClock.State clock,boolean hidden){}
        @Override public void completed(){}
    }
    private static void put(Map<String,float[]> values,String key,float value){values.put(key,new float[]{value,value,value,value});}
    private static long key(int seq,int work){return Integer.toUnsignedLong(seq)<<32|Integer.toUnsignedLong(work);}
    private static int hex(String s){return Integer.parseUnsignedInt(s,16);}
    private static NativeSolarNamedGraph.Vec4 sourceBits(JsonObject row){var b=row.getAsJsonArray("initial_value_bits");if(b.size()!=4)throw new IllegalArgumentException("Source receiver must retain four raw lanes");return new NativeSolarNamedGraph.Vec4(b.get(0).getAsInt(),b.get(1).getAsInt(),b.get(2).getAsInt(),b.get(3).getAsInt());}
    private static boolean finite(Vec3 v){return Double.isFinite(v.x)&&Double.isFinite(v.y)&&Double.isFinite(v.z);}
    private static NativeSolarNamedGraph.Vec4 bits(float[] v){return new NativeSolarNamedGraph.Vec4(Float.floatToRawIntBits(v[0]),Float.floatToRawIntBits(v[1]),Float.floatToRawIntBits(v[2]),Float.floatToRawIntBits(v[3]));}
    private static float[] vector(NativeSolarNamedGraph.Vec4 v){return new float[]{Float.intBitsToFloat(v.xBits()),Float.intBitsToFloat(v.yBits()),Float.intBitsToFloat(v.zBits()),Float.intBitsToFloat(v.wBits())};}
    private static void add(List<NativeSolarObjectChannels.Row> to,int key,float value){to.add(new NativeSolarObjectChannels.Row(key,NativeSolarNamedGraph.Vec4.broadcastBits(Float.floatToRawIntBits(value))));}
    private NativeBarricadePresentation(){}
}
