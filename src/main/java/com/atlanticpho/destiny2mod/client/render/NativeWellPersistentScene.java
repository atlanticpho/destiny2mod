package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.ability.NativeSolarNamedGraph;
import com.atlanticpho.destiny2mod.network.WellOfRadianceFxPacket;
import com.google.gson.*;
import java.io.IOException;
import java.nio.*;
import java.util.*;
import net.minecraft.client.Minecraft;

/** Original C2F812/BFE2 continuous field, admitted once by the real MC deploy.
 * Authored repeating groups keep their clocks. The MC field owns retirement;
 * it does not recreate the short C2F688 cast scene or guess absent parent ports. */
final class NativeWellPersistentScene implements NativeThermiteSourceTimeline.Host,
        NativeSolarWarlockMeleeParticleScene.Host,NativeSolarWarlockMeleeAuxiliary.Host {
    static final int SEQUENCE=0x80C3BFE2;
    private static NativeSolarGrenadeFactory.Resources resources;
    private static NativeThermiteSourceTimeline.Plan plan;
    private static NativeSolarWork2.Definition preparedWork;
    private static NativeSolarObjectExpressions.Program workExpression;
    private static NativeSolarRoutes.Definition sourceRoutes;
    private static final Map<Integer,NativeSolarWork33.Pose> SOCKETS=new LinkedHashMap<>();
    private static Set<Integer> selected=Set.of();
    private static float[] initialChannel;
    private static int initialReferences;

    static void install(NativeSolarGrenadeFactory.Resources actual)throws IOException {
        resources=actual;
    }

    /** Pure source loading also serves the shared offline resource preflight. */
    static void loadSource(NativeSolarSourceAssets assets)throws IOException {
        NativeWellFieldGraph.loadSource(assets);
        var admission=assets.installationParameter("well_persistent_admission");
        selected=new LinkedHashSet<>();
        for(var value:admission.getAsJsonArray("selected_particle_works"))selected.add(value.getAsInt());
        NativeSolarWarlockMeleeAuxiliary.installAdditional(assets,"well_persistent_auxiliary");
        var sourceTimeline=assets.installationParameter("well_persistent_selected_timeline")
                .getAsJsonArray("sequences").get(0).getAsJsonObject();
        NativeWellFieldProjection.loadSource(assets,sourceTimeline);
        NativeWellFieldFlare.loadSource(assets);
        plan=new NativeThermiteSourceTimeline.Plan(sourceTimeline);
        
        assets.installEmitters("well_persistent_emitters");
        var channel=assets.installationParameter("well_persistent_channels");
        var work2=channel.getAsJsonObject("work2");
        workExpression=NativeSolarObjectExpressions.prepare(work2.getAsJsonObject("expression"));
        preparedWork=NativeSolarWork2.Definition.read(HexFormat.of().parseHex(work2.get("raw112").getAsString()));
        initialChannel=new float[4];for(int i=0;i<4;i++)initialChannel[i]=Float.intBitsToFloat(channel.getAsJsonArray("initial_value_bits").get(i).getAsInt());
        initialReferences=channel.get("initial_active_references").getAsInt();
        sourceRoutes=routes(assets.installationParameter("well_persistent_routes"));
        SOCKETS.clear();
        var sockets=assets.installationParameter("well_field_sockets");
        for(var value:sockets.getAsJsonArray("rows")){
            var row=value.getAsJsonObject();SOCKETS.put(hex(row.get("name").getAsString()),pose(row.getAsJsonArray("bits")));
        }
    }

    static void detach(){resources=null;}
    static void clearSource(){plan=null;sourceRoutes=null;workExpression=null;preparedWork=null;SOCKETS.clear();selected=Set.of();initialChannel=null;NativeWellFieldGraph.clearSource();NativeWellFieldProjection.clearSource();NativeWellFieldFlare.clearSource();}
    private final NativeWellOfRadianceParticles.FieldCast cast;
    private final net.minecraft.world.entity.Entity owner;
    // MC field vitality belongs to the deployed field, never the caster's HP.
    // There is currently no Well damage mutation after this server snapshot.
    final float fieldHealth,fieldMaxHealth;
    final NativeWellFieldGraph fieldGraph;
    private final NativeSolarRoutes routes;
    private final NativeSolarWarlockMeleeParticleScene scene;
    private final NativeSolarWarlockMeleeAuxiliary auxiliary;
    private final NativeThermiteSourceTimeline timeline;
    private final NativeSolarWork2.Channel local;
    private final Map<Integer,NativeSolarSequenceOwner.Callbacks> callbacks=new LinkedHashMap<>();
    private final Map<Integer,NativeSolarWork4> particleWorks=new LinkedHashMap<>();
    private final NativeSolarMcParticleScene.Inputs inputs=new Inputs();
    private final NativeSolarWork33.Pose root=new NativeSolarWork33.Pose(0,0,0,1, 0,0,0,1);
    private boolean destroyed;
    NativeSolarObjectChannels.Snapshot actualNamedSnapshot;
    long actualNamedFrame=-1,actualNamedReceiptSerial=-1;
    NativeWellFieldProjection.Stamp projectionStamp;
    NativeWellFieldFlare fieldFlare;

    NativeWellPersistentScene(NativeWellOfRadianceParticles.FieldCast cast,WellOfRadianceFxPacket deployed){
        this.cast=Objects.requireNonNull(cast);
        if(deployed.phase()!=WellOfRadianceFxPacket.DEPLOY||deployed.owner()!=cast.id.owner()
                ||deployed.fieldEvent()!=cast.id.cast())throw new IllegalArgumentException("Actual Well field deployment required");
        fieldHealth=deployed.fieldHealth();fieldMaxHealth=deployed.fieldMaxHealth();
        normalizedFieldDeficit(fieldHealth,fieldMaxHealth);
        fieldGraph=new NativeWellFieldGraph(cast.id.cast());
        owner=Objects.requireNonNull(Minecraft.getInstance().level.getEntity(cast.id.owner()),"Actual deployed Well owner is absent");
        local=new NativeSolarWork2.Channel(initialChannel,initialReferences);
        routes=new NativeSolarRoutes(sourceRoutes,new NativeSolarRoutes.Inputs(){
            @Override public NativeSolarWork33.Pose ownerPose(){return root;}
            @Override public int entityPoseRevision48(){return 0;}
            @Override public float[] actorAttachmentPosition(){return null;}
            @Override public NativeSolarRoutes.Socket bindSocket(int name,int selector){
                if(selector!=0)throw new IllegalArgumentException("Unprovided persistent Well socket selector");
                var actual=NativeSolarSocketMath.compose(root,Objects.requireNonNull(SOCKETS.get(name),"Missing original Well field socket"));
                return new NativeSolarRoutes.Socket(){
                    @Override public boolean componentPresent(){return true;}
                    @Override public boolean descriptorPresent(){return true;}
                    @Override public NativeSolarRoutes.SocketSample sample(int capacity,int mode){return new NativeSolarRoutes.SocketSample(capacity>0?List.of(actual):List.of(),null);}
                };
            }
        },resources.math());
        scene=new NativeSolarWarlockMeleeParticleScene(this,cast.batch);
        auxiliary=new NativeSolarWarlockMeleeAuxiliary(this);
        timeline=new NativeThermiteSourceTimeline(plan,cast.random.state(),this);
        timeline.start((float)Math.max(0,cast.simulationTime-cast.event.serverStart()/20.));
    }
    boolean active(){return !destroyed&&timeline.active();}
    void advance(long delta){if(!destroyed)timeline.advance(delta);}
    void close(){if(destroyed)return;destroyed=true;closeProjection();if(fieldFlare!=null)fieldFlare.close();for(var work:particleWorks.values())work.stopOriginalSlot28();timeline.stopAll();}
    double frameSeconds(){return cast.simulationTime;}
    private void closeProjection(){if(projectionStamp!=null){projectionStamp.destroy();projectionStamp=null;}}
    List<NativeSolarMcLightFrame.Input> lights(){return destroyed?List.of():auxiliary.lights();}
    @Override public NativeSolarGrenadeFactory.Resources resource(){return resources;}
    @Override public int sourceWrapper(){return 0x80C2F812;}
    @Override public NativeSolarMcSpace space(){return cast.space;}
    @Override public int ownerViewClass(){return 0;}
    @Override public int ownerViewMask(){return 255;}
    @Override public List<NativeSolarWork33.Pose> poses(int selector){return particlePoses(selector,"");}
    @Override public Object identity(){return this;}
    @Override public int scope(){return 0;}
    @Override public int sequence(){return SEQUENCE;}
    @Override public int actorId(){return 1;}
    java.util.UUID ownerUuid(){return owner.getUUID();}
    @Override public long sourceNow(){return cast.sourceNow();}
    @Override public NativeSolarMcParticleScene.Inputs inputs(){return inputs;}
    @Override public List<NativeSolarWork33.Pose> particlePoses(int selector,String particle){return routes.refreshed(selector,0,25).stream().filter(p->(p.flags0()&1)!=0).map(p->Objects.requireNonNull(p.pose())).toList();}
    @Override public float[] motion(){return new float[4];}
    @Override public NativeSolarObjectChannels.Snapshot channels(){
        var mc=Minecraft.getInstance();var viewer=mc.player;
        float relation=viewer==null?2:viewer==owner||owner.isAlliedTo(viewer)?1:0;
        float remaining=(float)Math.max(0,cast.event.serverEnd()/20.-cast.simulationTime);
        // A5B72C:15/851E80 tests this actor's player-pool local flag. The
        // deployed field is actor1; the actual player association is actor0.
        // Gameplay ownership must not turn this fixed field into that player.
        float localPlayer=cast.viewerActor()==actorId()?1:0;
        var snapshot=NativeSolarObjectChannels.writeOriginal(List.of(row(0xEC8490C7,local.value),row(0x414428AF,splat(remaining)),row(0xE729F6E8,splat(relation)),row(0x862F5E31,splat(normalizedFieldDeficit(fieldHealth,fieldMaxHealth))),row(0xDC44E70B,splat(localPlayer)),new NativeSolarObjectChannels.Row(NativeWellFieldGraph.KEY,fieldGraph.currentOriginalImport()),new NativeSolarObjectChannels.Row(NativeWellFieldGraph.GATE_KEY,fieldGraph.currentGateOriginalImport())));
        return snapshot;
    }
    /** C3A668/1724420: source selector0, flags3 => (maximum-current)/maximum. */
    static float normalizedFieldDeficit(float current,float maximum){
        if(!Float.isFinite(current)||!Float.isFinite(maximum)||maximum<=0||current<0||current>maximum)
            throw new IllegalArgumentException("Actual deployed Well field vitality required");
        return (maximum-current)/maximum;
    }
    @Override public float scalar(int key){
            return switch(key){
                case 0xEC8490C7 -> local.value[0];
                case 0x414428AF -> (float)Math.max(0,cast.event.serverEnd()/20.-cast.simulationTime);
                case 0x862F5E31 -> normalizedFieldDeficit(fieldHealth,fieldMaxHealth);
                case 0xDC44E70B -> cast.viewerActor()==actorId()?1:0;
                case NativeWellFieldGraph.KEY -> Float.intBitsToFloat(fieldGraph.currentOriginalImport().xBits());
                case NativeWellFieldGraph.GATE_KEY -> Float.intBitsToFloat(fieldGraph.currentGateOriginalImport().xBits());
                case 0xE729F6E8 -> {
                    var viewer=Minecraft.getInstance().player;
                    yield viewer==null?2:viewer==owner||owner.isAlliedTo(viewer)?1:0;
                }
                default -> throw new IllegalArgumentException("Unbound scalar "+key);
            };
        }
    @Override public float selectDuration(NativeThermiteSourceTimeline.Work work,float duration){return duration;}
    @Override public void start(NativeThermiteSourceTimeline.Work work,NativeSolarWorkClock.State clock,float elapsed){
        if(work.kind()==34&&work.index()==9){
            if(projectionStamp!=null&&!projectionStamp.destroyed)throw new IllegalStateException("Original Well projector was recreated before retirement");
            projectionStamp=NativeWellFieldProjection.spawn(this,cast.id.cast(),clock,elapsed);return;
        }
        var cb=callbacks.computeIfAbsent(work.index(),index->{
            if(work.kind()==39&&index==8){fieldFlare=new NativeWellFieldFlare(this,clock);return fieldFlare.callbacks();}
            if(work.kind()==2&&index==4)return NativeSolarWork2.callbacks(preparedWork,new NativeSolarWork2.Inputs(){
                @Override public void activateOriginalSourceChannel(int target,boolean enabled){}
                @Override public NativeSolarWork2.Channel originalOwnerChannel(int target){if(target!=0)throw new IllegalArgumentException("Unowned persistent Well local channel");return local;}
                @Override public float[] evaluateOriginal9205(float[] progress){return workExpression.evaluate(Map.of("original_progress_input0",progress));}
            });
            if(work.kind()==33&&(index==6||index==7)){
                return auxiliary.create(work,clock);
            }
            if(work.kind()!=4||!selected.contains(index))throw new IllegalArgumentException("Unselected Well persistent Work kind");

            var original=cast.batch.createWork(cast.batch.sourceDefinition(SEQUENCE,index),clock,scene);
            particleWorks.put(index,original);return original.callbacks();
        });
        if(cb.hasStart08())cb.start08(work.index(),clock,elapsed);
    }
    @Override public void end(NativeThermiteSourceTimeline.Work work,NativeSolarWorkClock.State clock){var cb=callbacks.get(work.index());if(cb!=null&&cb.hasEnd10())cb.end10(work.index(),clock);if(work.kind()==4)cast.batch.stopMcWork(this,work.index());if(work.kind()==34&&work.index()==9)closeProjection();}
    @Override public void stop(NativeThermiteSourceTimeline.Work work,NativeSolarWorkClock.State clock){var cb=callbacks.get(work.index());if(cb!=null&&cb.hasStop18())cb.stop18(work.index(),clock);if(work.kind()==4)cast.batch.stopMcWork(this,work.index());if(work.kind()==34&&work.index()==9)closeProjection();}
    @Override public void update(NativeThermiteSourceTimeline.Work work,NativeSolarWorkClock.State clock,float delta){var cb=callbacks.get(work.index());if(cb!=null&&cb.hasTick30())cb.tick30(work.index(),clock,delta);}
    @Override public void visibility(NativeThermiteSourceTimeline.Work work,NativeSolarWorkClock.State clock,boolean hidden){var cb=callbacks.get(work.index());if(cb!=null&&cb.hasVisibility48())cb.visibility48(work.index(),clock,hidden);}
    @Override public void completed(){}

    private final class Inputs implements NativeSolarMcParticleScene.Inputs {
        @Override public NativeSolarParticleCpu.Inputs cpuInputs(NativeSolarSourceAssets.Cpu cpu,NativeSolarObjectChannels.Snapshot channels,float delta){var named=NativeSolarParticleCpu.namedRows(channels);float time=(float)cast.simulationTime;return new NativeSolarParticleCpu.Inputs(Map.of(0,time,1,time),named,Map.of(),resources.math());}
        @Override public NativeSolarSourceInputs.Bounds bounds(NativeSolarSourceAssets.Cpu cpu,List<NativeSolarWork33.Pose> poses){var p=poses.getFirst().positionScale();return new NativeSolarSourceInputs.Bounds(p[0],p[1],p[2],cast.event.radius()*com.atlanticpho.destiny2mod.ability.NativeSkillMetric.SOURCE_UNITS_PER_BLOCK);}
        @Override public NativeSolarSourceInputs.View camera(){var p=cast.space.positionFromMc(Minecraft.getInstance().gameRenderer.getMainCamera().getPosition());return new NativeSolarSourceInputs.View((float)p.x,(float)p.y,(float)p.z,1);}
        @Override public NativeSolarSourceInputs.OriginalLength originalLength(){return (x,y,z)->resources.math().squareRoot(x*x+y*y+z*z);}
        @Override public float initialSceneScalar(NativeSolarSourceInputs.Bounds bounds){return NativeSolarSourceInputs.initialSceneScalar(false,null);}
        @Override public int creationFlags(NativeSolarSourceAssets.Cpu cpu,NativeSolarChildActors.Node ignored){return 0;}
        @Override public int ownerViewClass(){return 0;}
        @Override public int ownerViewMask(){return 255;}
        @Override public boolean forceVisible(int a,int b){return (a&b&0x78)!=0;}
    }
    private static NativeSolarObjectChannels.Row row(int key,float[] value){return new NativeSolarObjectChannels.Row(key,new NativeSolarNamedGraph.Vec4(Float.floatToRawIntBits(value[0]),Float.floatToRawIntBits(value[1]),Float.floatToRawIntBits(value[2]),Float.floatToRawIntBits(value[3])));}
    private static float[] splat(float value){return new float[]{value,value,value,value};}
    private static int hex(String value){return Integer.parseUnsignedInt(value,16);}
    private static NativeSolarWork33.Pose pose(JsonArray values){float[] q=new float[4],p=new float[4];for(int i=0;i<4;i++){q[i]=Float.intBitsToFloat(values.get(i).getAsInt());p[i]=Float.intBitsToFloat(values.get(i+4).getAsInt());}return new NativeSolarWork33.Pose(q,p);}
    private static NativeSolarRoutes.Definition routes(JsonObject data){
        var groups=new ArrayList<NativeSolarRoutes.Group>();for(var value:data.getAsJsonArray("groups")){var row=value.getAsJsonObject();var fields=row.getAsJsonArray("fields");groups.add(new NativeSolarRoutes.Group(row.get("offset").getAsInt(),fields.get(0).getAsInt(),fields.get(1).getAsInt(),fields.get(2).getAsInt(),fields.get(3).getAsInt(),fields.get(4).getAsInt()));}
        var routes=new ArrayList<NativeSolarRoutes.Route>();for(var value:data.getAsJsonArray("routes")){var row=value.getAsJsonObject();routes.add(new NativeSolarRoutes.Route(row.get("offset").getAsInt(),row.get("kind").getAsInt(),row.get("start").getAsInt(),row.get("count").getAsInt(),row.get("flags").getAsInt(),hex(row.get("name").getAsString()),row.get("actor").getAsInt()));}
        var flags=new ArrayList<Integer>();for(var value:data.getAsJsonArray("flags"))flags.add(value.getAsInt());return new NativeSolarRoutes.Definition(SEQUENCE,groups,routes,poses(data.getAsJsonArray("poses")),flags,poses(data.getAsJsonArray("external")));
    }
    private static List<NativeSolarWork33.Pose> poses(JsonArray rows){var result=new ArrayList<NativeSolarWork33.Pose>();for(var row:rows)result.add(pose(row.getAsJsonArray()));return result;}
}
