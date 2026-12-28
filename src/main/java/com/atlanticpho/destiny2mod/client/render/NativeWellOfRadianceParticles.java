package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.ability.NativeSkillMetric;
import com.atlanticpho.destiny2mod.ability.NativeSolarGrenadePhaseClock;
import com.atlanticpho.destiny2mod.client.effects.GuardianElementEffects;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import java.io.IOException;
import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.AbstractClientPlayer;
import com.atlanticpho.destiny2mod.client.NativeSkillClientClock;
import com.atlanticpho.destiny2mod.network.WellOfRadianceFxPacket;

/** Original placed Well actor's six Work4s. MC admits the scene once for an
 * actual deployed field; authored delays, durations and particle tails remain
 * independent of the longer gameplay field lifetime. */
public final class NativeWellOfRadianceParticles {
    private static final int SEQUENCE=0x80C3BE47;
    private static final Map<NativeSolarGrenadeOwner.Identity,FieldCast> CASTS=new LinkedHashMap<>();
    private static final Map<NativeSolarGrenadeOwner.Identity,NativeWellBdcaScene> STARTS=new LinkedHashMap<>();
    private static final class Accepted {
        WellOfRadianceFxPacket start,deploy;
        boolean stopped,ended,drained;
    }
    private static final Map<NativeSolarGrenadeOwner.Identity,Accepted> ACCEPTED=new LinkedHashMap<>();
    private static final Map<Integer,NativeSolarWork33.Pose> SOCKETS=new LinkedHashMap<>();
    private static final Map<Integer,JsonObject> OVERLAYS=new LinkedHashMap<>();
    private static NativeSolarGrenadeFactory.Resources resources;
    private static NativeThermiteSourceTimeline.Plan sourceTimeline;
    private static NativeSolarRoutes.Definition sourceRoutes;
    private static ClientLevel level;

    /** Preserve accepted packets across the menu Session's first world-bound
     * replacement. Live source actors are deliberately not transferred. */
    static Runnable preservePending(ClientLevel actual){
        if(actual==null||level!=actual)return ()->{};
        var pending=new LinkedHashMap<NativeSolarGrenadeOwner.Identity,Accepted>();
        ACCEPTED.forEach((id,event)->{
            var copy=new Accepted();copy.start=event.start;copy.deploy=event.deploy;
            copy.stopped=event.stopped;copy.ended=event.ended;copy.drained=event.drained;
            pending.put(id,copy);
        });
        return ()->{
            if(Minecraft.getInstance().level!=actual)return;
            level=actual;ACCEPTED.putAll(pending);
        };
    }
    static void install(NativeSolarGrenadeFactory.Resources actual,NativeSolarMcMeshRenderer meshes)throws IOException {
        // START can arrive before the lazy source Session is constructed.
        // Preserve its paid event; installation only replaces source consumers.
        var restore=preservePending(Minecraft.getInstance().level);clear();restore.run();
        resources=Objects.requireNonNull(actual);
        NativeWellBdcaScene.install(actual,meshes);
        for(var entry:OVERLAYS.entrySet()){
            var overlay=entry.getValue();
            meshes.bindMaterial(NativeWellOfRadiancePresentation.SWORD,overlay.get("replacement_stage0").getAsString());
            if(entry.getKey()==3)meshes.bindMaterial(NativeWellOfRadiancePresentation.SWORD,overlay.get("additional_stage7").getAsString());
        }
        NativeWellPersistentScene.install(actual);
    }
    static void prepareSources(NativeSolarSourceAssets assets)throws IOException {
        NativeWellBdcaScene.loadSource(assets);
        var timelines=assets.parameter("well_field_timeline").getAsJsonArray("sequences");
        sourceTimeline=new NativeThermiteSourceTimeline.Plan(timelines.get(0).getAsJsonObject());
        assets.installEmitters("well_field_emitters");
        var row=assets.parameter("well_field_routes");var groups=new ArrayList<NativeSolarRoutes.Group>();
        for(var value:row.getAsJsonArray("groups")){var g=value.getAsJsonObject();var a=g.getAsJsonArray("fields");groups.add(new NativeSolarRoutes.Group(g.get("offset").getAsInt(),a.get(0).getAsInt(),a.get(1).getAsInt(),a.get(2).getAsInt(),a.get(3).getAsInt(),a.get(4).getAsInt()));}
        var routes=new ArrayList<NativeSolarRoutes.Route>();
        for(var value:row.getAsJsonArray("routes")){var r=value.getAsJsonObject();routes.add(new NativeSolarRoutes.Route(r.get("offset").getAsInt(),r.get("kind").getAsInt(),r.get("start").getAsInt(),r.get("count").getAsInt(),r.get("flags").getAsInt(),hex(r.get("name").getAsString()),r.get("actor").getAsInt()));}
        var flags=new ArrayList<Integer>();for(var f:row.getAsJsonArray("flags"))flags.add(f.getAsInt());
        sourceRoutes=new NativeSolarRoutes.Definition(SEQUENCE,groups,routes,poses(row.getAsJsonArray("poses")),flags,poses(row.getAsJsonArray("external")));
        var sockets=assets.parameter("well_field_sockets");
        for(var value:sockets.getAsJsonArray("rows")){var socket=value.getAsJsonObject();SOCKETS.put(hex(socket.get("name").getAsString()),pose(socket.getAsJsonArray("bits")));}
        for(var value:assets.parameter("well_field_overlays").getAsJsonArray("works")){
            var overlay=value.getAsJsonObject();int work=overlay.get("work").getAsInt();
            OVERLAYS.put(work,overlay);
        }
        NativeWellPersistentScene.loadSource(assets);
    }
    static void retireSources(){
        SOCKETS.clear();OVERLAYS.clear();sourceTimeline=null;sourceRoutes=null;
        NativeWellBdcaScene.clearSource();NativeWellPersistentScene.clearSource();
    }
    static void clear(){for(var cast:CASTS.values())cast.close();for(var cast:STARTS.values())cast.close();CASTS.clear();STARTS.clear();ACCEPTED.clear();NativeWellBdcaScene.detach();NativeWellPersistentScene.detach();resources=null;level=null;}
    /** Original BDCA replaces only these old unconditional field births. BE47
     * remains a separate deployed-actor phase and is not a continuous loop. */
    static boolean ownsLegacyBirth(long inventory,String phase,String particle){return resources!=null&&inventory==WellOfRadianceFxPacket.INVENTORY&&"field_start".equals(phase)
        &&Set.of("80C3BD8F","80C3BDA2","80C3BDAA","80C3BDAF","80C3BDB5","80A5B6AA","80A5B6AF","80A5B6B8","80A5B6BC","80A5B6C1").contains(particle);}
    static boolean hasActiveMcSurface(net.minecraft.world.entity.LivingEntity owner){return STARTS.values().stream().anyMatch(cast->cast.owner==owner&&cast.hasBodySurface());}
    /** Client-main-thread accepted paid lifecycle, never a guessed action108. */
    public static void receive(WellOfRadianceFxPacket packet){
        var actual=Minecraft.getInstance().level;if(actual==null)return;
        if(level!=actual){for(var cast:CASTS.values())cast.close();for(var cast:STARTS.values())cast.close();CASTS.clear();STARTS.clear();ACCEPTED.clear();level=actual;}
        var id=new NativeSolarGrenadeOwner.Identity(packet.owner(),packet.cast());
        var state=ACCEPTED.computeIfAbsent(id,key->new Accepted());
        if(packet.phase()==WellOfRadianceFxPacket.STOP){state.stopped=true;var cast=STARTS.remove(id);if(cast!=null)cast.close();
            if(state.deploy!=null){var field=CASTS.remove(new NativeSolarGrenadeOwner.Identity(id.owner(),state.deploy.fieldEvent()));if(field!=null)field.close();}return;}
        if(state.stopped)return;
        if(packet.phase()==WellOfRadianceFxPacket.START){
            if(state.start!=null){if(!state.drained)NativeSkillClientClock.observePublication(packet.owner(),packet.cast(),packet.publishedTick());return;}
            if(!NativeSkillClientClock.bind(packet.owner(),packet.cast(),packet.acceptedStart(),packet.publishedTick(),NativeWellOfRadianceParticles.class,()->ACCEPTED.get(id)==state&&!state.drained&&!state.stopped))return;
            state.start=packet;
        }else if(packet.phase()==WellOfRadianceFxPacket.DEPLOY)state.deploy=packet;
        else if(packet.phase()==WellOfRadianceFxPacket.END){state.ended=true;if(state.deploy!=null){var field=CASTS.get(new NativeSolarGrenadeOwner.Identity(id.owner(),state.deploy.fieldEvent()));if(field!=null)field.endPersistent();}}
        if(packet.phase()==WellOfRadianceFxPacket.START||packet.phase()==WellOfRadianceFxPacket.DEPLOY){
            ACCEPTED.entrySet().removeIf(entry->entry.getKey().owner()==id.owner()&&entry.getKey().cast()<id.cast()
                &&(entry.getValue().stopped||(entry.getValue().drained||entry.getValue().start==null)&&entry.getValue().ended));
        }
        if(state.start!=null&&!state.drained)NativeSkillClientClock.observePublication(packet.owner(),packet.cast(),packet.publishedTick());
    }
    record Materials(Map<Integer,String> replacements,Map<Integer,String> additions,Map<String,float[]> inputs){}
    static Materials materials(GuardianElementEffects.NativeEvent event){
        var cast=CASTS.get(new NativeSolarGrenadeOwner.Identity(event.ownerId(),event.eventId()));
        if(cast==null||cast.event.serverStart()!=event.serverStart()||cast.phase.activeMaterialWorks.isEmpty())return new Materials(Map.of(),Map.of(),Map.of());
        var active=cast.phase.activeMaterialWorks.entrySet().iterator().next();var definition=Objects.requireNonNull(OVERLAYS.get(active.getKey()));var clock=active.getValue();
        float remaining=NativeSolarWorkClock.ticksToSeconds(clock.remainingTicks),age=clock.selectedDuration>0?Math.clamp(1-remaining/clock.selectedDuration,0,1):0;
        var inputs=new HashMap<String,float[]>();NativeSolarMcFrameBindings.scalar(inputs,"44:0:float",age);NativeSolarMcFrameBindings.scalar(inputs,"44:1:float",1);
        return new Materials(Map.of(0,definition.get("replacement_stage0").getAsString()),active.getKey()==3?Map.of(7,definition.get("additional_stage7").getAsString()):Map.of(),inputs);
    }

    static List<Cast> liveCasts(float partial){return liveCasts(partial,NativeWellOfRadiancePresentation.liveFields());}
    static List<Cast> liveCasts(float partial,List<NativeWellOfRadiancePresentation.Field> fields){
        var actual=Minecraft.getInstance().level;
        if(actual!=level){for(var cast:CASTS.values())cast.close();for(var cast:STARTS.values())cast.close();CASTS.clear();STARTS.clear();ACCEPTED.clear();level=actual;}
        boolean pending=false;
        for(var accepted:ACCEPTED.values())if(accepted.start!=null&&!accepted.stopped&&!accepted.drained){pending=true;break;}
        if(fields.isEmpty()&&CASTS.isEmpty()&&STARTS.isEmpty()&&!pending)return List.of();
        if(resources==null||level==null)return List.of();
        var live=new HashSet<NativeSolarGrenadeOwner.Identity>();
        double now=(level.getGameTime()+(double)partial)/20.;
        for(var field:fields){
            var event=field.event();var id=new NativeSolarGrenadeOwner.Identity(event.ownerId(),event.eventId());live.add(id);
            boolean stopped=false;
            for(var a:ACCEPTED.values())if(a.stopped&&a.deploy!=null&&a.deploy.owner()==id.owner()&&a.deploy.fieldEvent()==id.cast()){stopped=true;break;}
            if(stopped)continue;
            var previous=CASTS.get(id);
            if(previous!=null&&previous.event.serverStart()!=event.serverStart()){previous.close();CASTS.remove(id);previous=null;}
            var cast=previous;
            if(cast==null){cast=new FieldCast(id,event,now);CASTS.put(id,cast);}
            for(var accepted:ACCEPTED.values())if(!accepted.stopped&&!accepted.ended&&accepted.deploy!=null
                    &&accepted.deploy.owner()==id.owner()&&accepted.deploy.fieldEvent()==id.cast())cast.attachPersistent(accepted.deploy);
            cast.advance(now);
        }
        for(var key:List.copyOf(CASTS.keySet()))if(!live.contains(key))CASTS.remove(key).close();
        for(var entry:ACCEPTED.entrySet()){
            var id=entry.getKey();var accepted=entry.getValue();
            if(accepted.start==null||accepted.stopped||accepted.drained)continue;
            var entity=level.getEntity(id.owner());
            if(!(entity instanceof AbstractClientPlayer owner)||!owner.isAlive()||owner.isRemoved()){
                var cast=STARTS.remove(id);if(cast!=null)cast.close();accepted.drained=true;continue;
            }
            var cast=STARTS.computeIfAbsent(id,key->new NativeWellBdcaScene(key,owner,accepted.start));
            cast.ended=accepted.ended;
            cast.advance(NativeSkillClientClock.frame(id.owner(),id.cast(),partial).serverSeconds());
            if(cast.drained()){STARTS.remove(id);accepted.drained=true;}
        }
        var result=new ArrayList<Cast>(CASTS.size()+STARTS.size());result.addAll(CASTS.values());result.addAll(STARTS.values());return result;
    }

    static abstract class Cast implements NativeSolarMcParticleCollector.Source {
        abstract NativeSolarMcSpace space();
        abstract void advance(double sourceSeconds);
        abstract void close();
    }
    static final class FieldCast extends Cast {
        final NativeSolarGrenadeOwner.Identity id;
        final GuardianElementEffects.NativeEvent event;
        final NativeSolarMcSpace space;
        final NativeSolarWarlockMeleeParticleScene.Batch batch;
        final com.atlanticpho.destiny2mod.ability.NativeSolarActorState.Registry registry=new com.atlanticpho.destiny2mod.ability.NativeSolarActorState.Registry();
        final NativeSolarWorkClock.SharedRandom random;
        final NativeSolarMcParticleScene.Inputs inputs=new Inputs();
        final Phase phase;
        NativeWellPersistentScene persistent;
        boolean persistentEnded;
        double simulationTime,frameTime,lastFrameTime=Double.NaN;
        float delta;
        FieldCast(NativeSolarGrenadeOwner.Identity id,GuardianElementEffects.NativeEvent event,double now){
            this.id=id;this.event=event;space=new NativeSolarMcSpace(event.position(),NativeSkillMetric.SOURCE_UNITS_PER_BLOCK);
            // Explicit MC allocations: this fixed world field is a separate
            // root. Gameplay ownership does not make it the viewer's attached
            // first-person actor in the original 3C light-view traversal.
            registry.publish(0,1,0,-1,0,null);registry.publish(1,2,0,-1,0x80C2F812,null);
            random=new NativeSolarWorkClock.SharedRandom((int)(id.owner()^id.cast()));
            batch=new NativeSolarWarlockMeleeParticleScene.Batch(resources.assets(),()->{random.originalNextUpper16();return random.state();},id);
            double start=event.serverStart()/20.;
            simulationTime=Math.max(start,now);
            phase=new Phase(this);phase.timeline.start((float)(simulationTime-start));
        }
        @Override public NativeSolarGrenadeOwner.Identity identity(){return id;}
        @Override public NativeSkillParticleBatch particles(){return batch;}
        @Override public float frameDeltaSeconds(float ignored){return delta;}
        @Override public double frameSeconds(double ignored){return frameTime;}
        @Override public void refreshParticlePlacements(){batch.refreshPlacements();}
        NativeSolarMcSpace space(){return space;}
        long sourceNow(){return NativeSolarGrenadePhaseClock.toSourceTicks((float)simulationTime);}
        int viewerActor(){return Minecraft.getInstance().level.getEntity(id.owner())==Minecraft.getInstance().player?0:-1;}
        List<NativeSolarMcLightFrame.Input> lights(){return persistent==null?List.of():persistent.lights();}
        void attachPersistent(WellOfRadianceFxPacket deployed){
            if(persistent==null&&!persistentEnded&&Minecraft.getInstance().level.getEntity(id.owner())!=null)
                persistent=new NativeWellPersistentScene(this,deployed);
        }
        void endPersistent(){persistentEnded=true;if(persistent!=null)persistent.close();}
        void advance(double now){
            frameTime=Math.max(now,Double.isNaN(lastFrameTime)?now:lastFrameTime);delta=Double.isNaN(lastFrameTime)?0:(float)(frameTime-lastFrameTime);lastFrameTime=frameTime;
            while(simulationTime+1./60<=frameTime&&(phase.timeline.active()||persistent!=null&&persistent.active())){
                simulationTime+=1./60;long step=NativeSolarGrenadePhaseClock.toSourceTicks(1f/60);
                if(phase.timeline.active())phase.timeline.advance(step);
                if(persistent!=null&&persistent.active())persistent.advance(step);
            }
            // Tails use the same actual field clock after the short source
            // sequence drains. This advances retirement, never new emission.
            if(!phase.timeline.active()&&(persistent==null||!persistent.active()))simulationTime=frameTime;
            batch.expireStoppedTails(sourceNow());
        }
        void close(){endPersistent();phase.timeline.stopAll();batch.clearMcWorld();}
        private final class Inputs implements NativeSolarMcParticleScene.Inputs {
            @Override public NativeSolarParticleCpu.Inputs cpuInputs(NativeSolarSourceAssets.Cpu cpu,NativeSolarObjectChannels.Snapshot channels,float dt){
                float time=(float)simulationTime;return new NativeSolarParticleCpu.Inputs(Map.of(0,time,1,time),Map.of(),Map.of(135,NativeSolarMcFrameBindings.sceneVector135()),resources.math());
            }
            @Override public NativeSolarSourceInputs.Bounds bounds(NativeSolarSourceAssets.Cpu cpu,List<NativeSolarWork33.Pose> poses){var p=poses.getFirst().positionScale();return new NativeSolarSourceInputs.Bounds(p[0],p[1],p[2],event.radius()*NativeSkillMetric.SOURCE_UNITS_PER_BLOCK);}
            @Override public NativeSolarSourceInputs.View camera(){var p=space.positionFromMc(Minecraft.getInstance().gameRenderer.getMainCamera().getPosition());return new NativeSolarSourceInputs.View((float)p.x,(float)p.y,(float)p.z,1);}
            @Override public NativeSolarSourceInputs.OriginalLength originalLength(){return (x,y,z)->resources.math().squareRoot(x*x+y*y+z*z);}
            @Override public float initialSceneScalar(NativeSolarSourceInputs.Bounds b){return NativeSolarSourceInputs.initialSceneScalar(false,null);}
            @Override public int creationFlags(NativeSolarSourceAssets.Cpu cpu,NativeSolarChildActors.Node ignored){return 0;}
            @Override public int ownerViewClass(){return 0;}
            @Override public int ownerViewMask(){return 255;}
            @Override public boolean forceVisible(int a,int b){return (a&b&0x78)!=0;}
        }
    }

    private static final class Phase implements NativeThermiteSourceTimeline.Host,NativeSolarWarlockMeleeParticleScene.Host {
        final FieldCast cast;final NativeThermiteSourceTimeline timeline;final NativeSolarRoutes routes;
        final NativeSolarWarlockMeleeParticleScene scene;
        final Map<Integer,NativeSolarSequenceOwner.Callbacks> callbacks=new LinkedHashMap<>();
        final Map<Integer,NativeSolarWorkClock.State> activeMaterialWorks=new LinkedHashMap<>();
        final NativeSolarWork33.Pose root=new NativeSolarWork33.Pose(0,0,0,1, 0,0,0,1);
        Phase(FieldCast cast){
            this.cast=cast;
            routes=new NativeSolarRoutes(sourceRoutes,new NativeSolarRoutes.Inputs(){
                @Override public NativeSolarWork33.Pose ownerPose(){return root;}
                @Override public int entityPoseRevision48(){return 0;}
                @Override public float[] actorAttachmentPosition(){return null;}
                @Override public NativeSolarRoutes.Socket bindSocket(int name,int selector){
                    if(selector!=0)throw new IllegalArgumentException("Unprovided Well socket source selector");
                    var local=Objects.requireNonNull(SOCKETS.get(name),"Missing original Well sword socket");
                    var actual=NativeSolarSocketMath.compose(root,local);
                    return new NativeSolarRoutes.Socket(){
                        @Override public boolean componentPresent(){return true;}
                        @Override public boolean descriptorPresent(){return true;}
                        @Override public NativeSolarRoutes.SocketSample sample(int capacity,int sourceMode){return new NativeSolarRoutes.SocketSample(capacity>0?List.of(actual):List.of(),null);}
                    };
                }
            },resources.math());
            scene=new NativeSolarWarlockMeleeParticleScene(this,cast.batch);
            timeline=new NativeThermiteSourceTimeline(sourceTimeline,cast.random.state(),this);
        }
        @Override public Object identity(){return this;}
        @Override public int scope(){return 0;}
        @Override public int sequence(){return SEQUENCE;}
        @Override public int actorId(){return 1;}
        @Override public long sourceNow(){return cast.sourceNow();}
        @Override public NativeSolarMcParticleScene.Inputs inputs(){return cast.inputs;}
        @Override public NativeSolarObjectChannels.Snapshot channels(){return NativeSolarObjectChannels.writeOriginal(List.of());}
        @Override public List<NativeSolarWork33.Pose> particlePoses(int selector,String particle){return routes.refreshed(selector,0,25).stream().filter(p->(p.flags0()&1)!=0).map(p->Objects.requireNonNull(p.pose())).toList();}
        @Override public float[] motion(){return new float[4];} // Actual placed field has a fixed root, not actor movement.
        @Override public float scalar(int key){throw new IllegalArgumentException("Well source scene has no bound channel "+Integer.toHexString(key));}
        @Override public float selectDuration(NativeThermiteSourceTimeline.Work work,float duration){return duration;}
        @Override public void start(NativeThermiteSourceTimeline.Work work,NativeSolarWorkClock.State clock,float elapsed){
            if(work.kind()==5){activeMaterialWorks.put(work.index(),clock);return;}
            if(work.kind()!=4)throw new IllegalArgumentException("Unselected Well source Work kind "+work.kind());
            var cb=callbacks.computeIfAbsent(work.index(),key->{

                return cast.batch.createWork(cast.batch.sourceDefinition(SEQUENCE,key),clock,scene).callbacks();
            });cb.start08(work.index(),clock,elapsed);
        }
        @Override public void end(NativeThermiteSourceTimeline.Work w,NativeSolarWorkClock.State s){var cb=callbacks.get(w.index());if(cb!=null&&cb.hasEnd10())cb.end10(w.index(),s);if(w.kind()==4)cast.batch.stopMcWork(this,w.index());activeMaterialWorks.remove(w.index());}
        @Override public void stop(NativeThermiteSourceTimeline.Work w,NativeSolarWorkClock.State s){var cb=callbacks.get(w.index());if(cb!=null&&cb.hasStop18())cb.stop18(w.index(),s);if(w.kind()==4)cast.batch.stopMcWork(this,w.index());activeMaterialWorks.remove(w.index());}
        @Override public void update(NativeThermiteSourceTimeline.Work w,NativeSolarWorkClock.State s,float dt){var cb=callbacks.get(w.index());if(cb!=null&&cb.hasTick30())cb.tick30(w.index(),s,dt);}
        @Override public void visibility(NativeThermiteSourceTimeline.Work w,NativeSolarWorkClock.State s,boolean hidden){var cb=callbacks.get(w.index());if(cb!=null&&cb.hasVisibility48())cb.visibility48(w.index(),s,hidden);}
        @Override public void completed(){}
    }
    private static int hex(String value){return Integer.parseUnsignedInt(value,16);}
    private static NativeSolarWork33.Pose pose(JsonArray values){float[] q=new float[4],p=new float[4];for(int i=0;i<4;i++){q[i]=Float.intBitsToFloat((int)values.get(i).getAsLong());p[i]=Float.intBitsToFloat((int)values.get(i+4).getAsLong());}return new NativeSolarWork33.Pose(q,p);}
    private static List<NativeSolarWork33.Pose> poses(JsonArray values){var result=new ArrayList<NativeSolarWork33.Pose>();for(var value:values)result.add(pose(value.getAsJsonArray()));return result;}
    private NativeWellOfRadianceParticles(){}
}
