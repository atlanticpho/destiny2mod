package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.ability.NativeSkillMetric;
import com.atlanticpho.destiny2mod.ability.NativeSolarGrenadePhaseClock;
import com.atlanticpho.destiny2mod.client.effects.GuardianElementEffects;
import com.google.gson.JsonObject;
import com.google.gson.JsonArray;
import java.io.IOException;
import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;

/** Actual Golden barrel80C38C70 ->80A5A534 ->80C354E1. The authoritative
 * hit endpoint and actual accepted held muzzle are the MC two-location adapter. Original Work4 timing,
 * CPU records, geometry3/4 and raster materials render the shot and its tail. */
public final class NativeGoldenProjectilePresentation {
    private static final Map<NativeSolarGrenadeOwner.Identity,Cast> CASTS=new LinkedHashMap<>();
    private static final Map<NativeSolarGrenadeOwner.Identity,Long> SEEN=new LinkedHashMap<>();
    private static final Map<NativeSolarGrenadeOwner.Identity,GuardianElementEffects.NativeEvent> PENDING=new LinkedHashMap<>();
    private static final Map<Integer,NativeThermiteSourceTimeline.Plan> SEQUENCES=new LinkedHashMap<>();
    private static final Map<Integer,Float> PENDING_WINDOWS=new LinkedHashMap<>();
    private static NativeSolarGrenadeFactory.Resources resources;
    private static NativeSolarRoutes.Definition contactRoutes;
    private static ClientLevel level;
    static void install(NativeSolarGrenadeFactory.Resources actual)throws IOException {
        sync();resources=actual;
    }
    static void prepareSources(NativeSolarSourceAssets assets)throws IOException {
        installScene(assets,"golden_projectile",0x80C354E1);
        installScene(assets,"golden_contact",0x80C354F7);
        contactRoutes=routes(assets.parameter("golden_contact_routes"));
    }
    static void retireSources(){SEQUENCES.clear();PENDING_WINDOWS.clear();contactRoutes=null;}
    private static void installScene(NativeSolarSourceAssets assets,String prefix,int source)throws IOException {
        var data=assets.parameter(prefix+"_timeline").getAsJsonArray("sequences");
        var sequence=data.get(0).getAsJsonObject();SEQUENCES.put(source,new NativeThermiteSourceTimeline.Plan(sequence));float maximumTail=0,serialBound=0;
        // A conservative bound for an unseen owner: this exact source has no
        // repeating groups. Sum all configured clocks, their zero-check frame
        // allowances and the largest original CPU tail; never the generic TTL.
        for(var v:sequence.getAsJsonArray("groups")){var g=v.getAsJsonObject();if(g.get("repeat_forever").getAsBoolean())throw new IOException("Golden pending bound requires its nonrepeating source");serialBound+=g.getAsJsonArray("delay_range").get(1).getAsFloat()+g.getAsJsonArray("duration_range").get(1).getAsFloat()+2f/60;}
        for(var v:sequence.getAsJsonArray("works")){var w=v.getAsJsonObject();serialBound+=w.getAsJsonArray("configured_delay_range").get(1).getAsFloat()+w.getAsJsonArray("configured_duration_range").get(1).getAsFloat()+2f/60;}
        for(var value:assets.emitterDefinitions(prefix+"_emitters")){
            for(var particle:value.particles()){var p=assets.particle(particle.particleTag());var cpu=assets.cpu(p.requireSlot(0));maximumTail=Math.max(maximumTail,cpu.sourceView().getFloat(0x128));}
        }
        PENDING_WINDOWS.put(source,serialBound+maximumTail);
    }
    static void clear(){for(var cast:CASTS.values())cast.close();CASTS.clear();SEEN.clear();PENDING.clear();resources=null;level=null;}
    private static void sync(){var current=Minecraft.getInstance().level;if(current!=level){for(var cast:CASTS.values())cast.close();CASTS.clear();SEEN.clear();PENDING.clear();level=current;}}
    /** Called by the actual packet receiver, before generic ACTIVE expiry. */
    public static void receive(GuardianElementEffects.NativeEvent event){
        sync();boolean shot="beam".equals(event.phase()),contact="impact".equals(event.phase());
        if(level==null||(!shot&&!contact)||(event.inventoryHash()!=375052468L&&event.inventoryHash()!=375052469L)
                ||(shot?event.position().distanceToSqr(event.direction()):event.direction().lengthSqr())<1e-12)return;
        var id=new NativeSolarGrenadeOwner.Identity(event.ownerId(),event.eventId());
        if(!SEEN.containsKey(id)&&!CASTS.containsKey(id))PENDING.putIfAbsent(id,event);
    }
    private static boolean firstPerson(AbstractClientPlayer owner){var mc=Minecraft.getInstance();return owner==mc.getCameraEntity()&&mc.options.getCameraType().isFirstPerson();}
    private static boolean late(Cast cast){return cast.sourceSequence==0x80C354E1&&firstPerson(cast.owner);}
    static Set<NativeSolarGrenadeOwner.Identity> firstPersonIds(){
        if(CASTS.isEmpty())return Set.of();
        sync();if(resources==null||level==null)return Set.of();
        var result=new LinkedHashSet<NativeSolarGrenadeOwner.Identity>();for(var cast:CASTS.values())if(late(cast))result.add(cast.id);return Set.copyOf(result);
    }
    static List<Cast> liveCasts(float partial){return liveCasts(partial,false);}
    static List<Cast> firstPersonCasts(float partial){return liveCasts(partial,true);}
    /** Local FP births wait until the real hand pass has captured this shot.
     * Contacts remain in the world pass; both retain their fixed birth space. */
    private static List<Cast> liveCasts(float partial,boolean firstPerson){
        if(CASTS.isEmpty()&&PENDING.isEmpty())return List.of();
        var mc=Minecraft.getInstance();sync();if(resources==null)return List.of();
        if(level==null)return List.of();
        long tick=level.getGameTime();double now=(tick+(double)partial)/20;
        SEEN.values().removeIf(until->tick>=until);
        for(var entry:List.copyOf(PENDING.entrySet())){
            var id=entry.getKey();var event=entry.getValue();if(now<event.serverStart()/20.)continue;
            if(now-event.serverStart()/20.>PENDING_WINDOWS.get("impact".equals(event.phase())?0x80C354F7:0x80C354E1)){PENDING.remove(id);SEEN.put(id,tick+1240);continue;}
            if(level.getEntity(event.ownerId()) instanceof AbstractClientPlayer owner&&owner.isAlive()&&!owner.isRemoved()){
                NativeGoldenShotMuzzle.Snapshot muzzle=null;
                if("beam".equals(event.phase())){
                    if(firstPerson(owner)!=firstPerson)continue;
                    muzzle=NativeHunterGoldenHeldSource.shotMuzzle(owner,event.inventoryHash(),event.serverStart(),firstPerson);
                    if(muzzle==null)continue;
                }else if(firstPerson)continue;
                PENDING.remove(id);SEEN.put(id,tick+1240);
                CASTS.put(id,new Cast(id,owner,event,muzzle));
            }
        }
        for(var cast:List.copyOf(CASTS.values())){
            if(cast.owner.level()!=level||!cast.owner.isAlive()||cast.owner.isRemoved()){
                cast.close();CASTS.remove(cast.id);continue;
            }
            if(late(cast)!=firstPerson)continue;
            cast.advance(now);
            if(cast.completed&&cast.batch.empty()){cast.close();CASTS.remove(cast.id);}
        }
        return CASTS.values().stream().filter(cast->late(cast)==firstPerson).toList();
    }
    static final class Cast implements NativeSolarMcParticleCollector.Source,NativeThermiteSourceTimeline.Host {
        final NativeSolarGrenadeOwner.Identity id;
        final AbstractClientPlayer owner;
        final NativeSolarMcSpace space;
        final NativeSolarWorkClock.SharedRandom random;
        final NativeSolarWarlockMeleeParticleScene.Batch batch;
        final NativeSolarWarlockMeleeParticleScene scene;
        final NativeThermiteSourceTimeline timeline;
        final Map<Integer,NativeSolarSequenceOwner.Callbacks> callbacks=new LinkedHashMap<>();
        final NativeSolarMcParticleScene.Inputs inputs=new Inputs();
        final List<NativeSolarWork33.Pose> endpoints;
        final NativeGoldenShotMuzzle.Snapshot muzzleBirth;
        final int sourceSequence;
        final NativeSolarRoutes contact;
        final float contactRadius;
        final double born;double simulationTime,frameTime,lastCollectedTime;float frameDelta;
        boolean completed;long advancedFrame=Long.MIN_VALUE;
        Cast(NativeSolarGrenadeOwner.Identity id,AbstractClientPlayer owner,GuardianElementEffects.NativeEvent event,NativeGoldenShotMuzzle.Snapshot muzzle){
            this.id=id;this.owner=owner;muzzleBirth=muzzle;
            boolean hit="impact".equals(event.phase());sourceSequence=hit?0x80C354F7:0x80C354E1;
            Vec3 origin=hit?event.position():Objects.requireNonNull(muzzle,"A Golden shot needs its actual held muzzle").point();
            space=new NativeSolarMcSpace(origin,NativeSkillMetric.SOURCE_UNITS_PER_BLOCK);
            var direction=space.directionFromMc(hit?event.direction().normalize():event.direction().subtract(origin).normalize());
            var rotation=new Quaternionf().rotationTo(1,0,0,(float)direction.x,(float)direction.y,(float)direction.z);
            var end=hit?Vec3.ZERO:space.positionFromMc(event.direction());
            float[] q={rotation.x,rotation.y,rotation.z,rotation.w};
            endpoints=List.of(new NativeSolarWork33.Pose(q,new float[]{0,0,0,1}),
                new NativeSolarWork33.Pose(q,new float[]{(float)end.x,(float)end.y,(float)end.z,1}));
            contactRadius=(float)(event.radius()*NativeSkillMetric.SOURCE_UNITS_PER_BLOCK);
            contact=hit?new NativeSolarRoutes(contactRoutes,new NativeSolarRoutes.Inputs(){
                @Override public NativeSolarWork33.Pose ownerPose(){return endpoints.getFirst();}
                @Override public int entityPoseRevision48(){return 0;}
                @Override public NativeSolarRoutes.Socket bindSocket(int name,int selector){throw new IllegalStateException("Golden contact has no named socket route");}
                @Override public float[] actorAttachmentPosition(){return null;}
            },resources.math()):null;
            random=new NativeSolarWorkClock.SharedRandom((int)(id.owner()^id.cast()));
            batch=new NativeSolarWarlockMeleeParticleScene.Batch(resources.assets(),()->{random.originalNextUpper16();return random.state();},id);
            scene=new NativeSolarWarlockMeleeParticleScene(new NativeSolarWarlockMeleeParticleScene.Host(){
                @Override public Object identity(){return Cast.this;}
                @Override public int scope(){return 1;}
                @Override public int sequence(){return sourceSequence;}
                @Override public int actorId(){return 0;}
                @Override public long sourceNow(){return Cast.this.sourceNow();}
                @Override public NativeSolarMcParticleScene.Inputs inputs(){return inputs;}
                @Override public NativeSolarObjectChannels.Snapshot channels(){return Cast.this.channels();}
                @Override public List<NativeSolarWork33.Pose> particlePoses(int selector,String particle){return Cast.this.particlePoses(selector,particle);}
                @Override public float[] motion(){return new float[4];}
            },batch);born=simulationTime=lastCollectedTime=event.serverStart()/20.;
            timeline=new NativeThermiteSourceTimeline(SEQUENCES.get(sourceSequence),(int)id.cast(),this);timeline.start(0);
        }
        @Override public NativeSolarGrenadeOwner.Identity identity(){return id;}
        @Override public NativeSkillParticleBatch particles(){return batch;}
        @Override public void refreshParticlePlacements(){batch.refreshPlacements();lastCollectedTime=frameTime;}
        @Override public float frameDeltaSeconds(float ignored){return frameDelta;}
        @Override public double frameSeconds(double ignored){return frameTime;}
        int sequence(){return sourceSequence;}
        long sourceNow(){return NativeSolarGrenadePhaseClock.toSourceTicks((float)simulationTime);}
        NativeSolarObjectChannels.Snapshot channels(){return NativeSolarObjectChannels.writeOriginal(List.of());}
        List<NativeSolarWork33.Pose> particlePoses(int selector,String particle){
            if(contact!=null)return contact.refreshed(selector,1,16).stream().filter(p->(p.flags0()&1)!=0).map(NativeSolarLightView.RoutedPose::pose).toList();
            if(selector<0||selector>1)throw new IllegalArgumentException("Unknown Golden original ray selector");return List.of(endpoints.get(selector));
        }
        NativeSolarMcSpace space(){return space;}
        void advance(double now){long frame=GuardianPoseSockets.frame();if(advancedFrame==frame)return;advancedFrame=frame;frameTime=Math.max(now,lastCollectedTime);frameDelta=(float)(frameTime-lastCollectedTime);int remaining=2400;while(simulationTime+1./60<=frameTime&&remaining-->0){simulationTime+=1./60;timeline.advance(NativeSolarGrenadePhaseClock.toSourceTicks(1f/60));}
            // A late packet must not revive an original burst after its own
            // Work end plus CPU128 tail. No record existed for this source yet.
            batch.discardExpiredBirths(sourceNow());
            batch.expireStoppedTails(sourceNow());}
        void close(){timeline.stopAll();batch.clearMcWorld();}
        @Override public float scalar(int key){throw new IllegalArgumentException("Golden shot has no declared bound channel");}
        @Override public float selectDuration(NativeThermiteSourceTimeline.Work work,float duration){return duration;}
        @Override public void start(NativeThermiteSourceTimeline.Work work,NativeSolarWorkClock.State clock,float elapsed){
            if(sequence()==0x80C354F7&&work.index()==0&&work.kind()==29&&contact!=null){
                // MC adapter: this exact impact is published after the server's
                // ray/contact operation. Complete its operation through the
                // normal owner clock; no native recipient/child is fabricated.
                // Work4 scheduling and each original CPU128 tail stay separate.
                clock.remainingTicks=0;return;
            }
            if(work.kind()!=4)return;

            var cb=batch.createWork(batch.sourceDefinition(sequence(),work.index()),clock,scene).callbacks();
            callbacks.put(work.index(),cb);cb.start08(work.index(),clock,elapsed);
        }
        @Override public void end(NativeThermiteSourceTimeline.Work work,NativeSolarWorkClock.State clock){var cb=callbacks.get(work.index());if(cb!=null&&cb.hasEnd10())cb.end10(work.index(),clock);batch.stopMcWork(this,work.index());}
        @Override public void stop(NativeThermiteSourceTimeline.Work work,NativeSolarWorkClock.State clock){var cb=callbacks.get(work.index());if(cb!=null&&cb.hasStop18())cb.stop18(work.index(),clock);batch.stopMcWork(this,work.index());}
        @Override public void update(NativeThermiteSourceTimeline.Work work,NativeSolarWorkClock.State clock,float dt){var cb=callbacks.get(work.index());if(cb!=null&&cb.hasTick30())cb.tick30(work.index(),clock,dt);}
        @Override public void visibility(NativeThermiteSourceTimeline.Work work,NativeSolarWorkClock.State clock,boolean hidden){var cb=callbacks.get(work.index());if(cb!=null&&cb.hasVisibility48())cb.visibility48(work.index(),clock,hidden);}
        @Override public void completed(){completed=true;}
        private final class Inputs implements NativeSolarMcParticleScene.Inputs {
            @Override public NativeSolarParticleCpu.Inputs cpuInputs(NativeSolarSourceAssets.Cpu source,NativeSolarObjectChannels.Snapshot channels,float dt){float time=(float)simulationTime;return new NativeSolarParticleCpu.Inputs(Map.of(0,time,1,time),Map.of(),Map.of(135,NativeSolarMcFrameBindings.sceneVector135()),resources.math());}
            @Override public NativeSolarSourceInputs.Bounds bounds(NativeSolarSourceAssets.Cpu source,List<NativeSolarWork33.Pose> poses){var p=endpoints.getLast().positionScale();float radius=contact!=null?contactRadius:(float)Math.sqrt(p[0]*p[0]+p[1]*p[1]+p[2]*p[2])*.5f;return new NativeSolarSourceInputs.Bounds(p[0]*.5f,p[1]*.5f,p[2]*.5f,radius);}
            @Override public NativeSolarSourceInputs.View camera(){var p=space.positionFromMc(Minecraft.getInstance().gameRenderer.getMainCamera().getPosition());return new NativeSolarSourceInputs.View((float)p.x,(float)p.y,(float)p.z,1);}
            @Override public NativeSolarSourceInputs.OriginalLength originalLength(){return(x,y,z)->resources.math().squareRoot(x*x+y*y+z*z);}
            @Override public float initialSceneScalar(NativeSolarSourceInputs.Bounds bounds){return NativeSolarSourceInputs.initialSceneScalar(false,null);}
            @Override public int creationFlags(NativeSolarSourceAssets.Cpu source,NativeSolarChildActors.Node ignored){return 0;}
            @Override public int ownerViewClass(){var mc=Minecraft.getInstance();return owner==mc.getCameraEntity()&&mc.options.getCameraType().isFirstPerson()?1:0;}
            @Override public int ownerViewMask(){return 255;}
            @Override public boolean forceVisible(int value,int mask){return(value&mask&0x78)!=0;}
        }
    }
    private static NativeSolarRoutes.Definition routes(JsonObject source){
        var groups=new ArrayList<NativeSolarRoutes.Group>();var routes=new ArrayList<NativeSolarRoutes.Route>();
        for(var v:source.getAsJsonArray("groups")){var row=v.getAsJsonObject();var a=row.getAsJsonArray("values");groups.add(new NativeSolarRoutes.Group(row.get("offset").getAsInt(),a.get(0).getAsInt(),a.get(1).getAsInt(),a.get(2).getAsInt(),a.get(3).getAsInt(),a.get(4).getAsInt()));}
        for(var v:source.getAsJsonArray("routes")){var row=v.getAsJsonObject();var a=row.getAsJsonArray("values");routes.add(new NativeSolarRoutes.Route(row.get("offset").getAsInt(),a.get(0).getAsInt(),a.get(1).getAsInt(),a.get(2).getAsInt(),a.get(4).getAsInt(),row.get("name").getAsInt(),row.get("actor").getAsInt()));}
        var flags=new ArrayList<Integer>();for(var v:source.getAsJsonArray("flags"))flags.add(v.getAsInt());
        return new NativeSolarRoutes.Definition(0x80C354F7,groups,routes,poses(source.getAsJsonArray("poses")),flags,poses(source.getAsJsonArray("external")));
    }
    private static List<NativeSolarWork33.Pose> poses(JsonArray rows){var result=new ArrayList<NativeSolarWork33.Pose>();for(var row:rows){var a=row.getAsJsonArray();float[] q=new float[4],p=new float[4];for(int i=0;i<4;i++){q[i]=Float.intBitsToFloat(a.get(i).getAsInt());p[i]=Float.intBitsToFloat(a.get(i+4).getAsInt());}result.add(new NativeSolarWork33.Pose(q,p));}return List.copyOf(result);}
    private NativeGoldenProjectilePresentation(){}
}
