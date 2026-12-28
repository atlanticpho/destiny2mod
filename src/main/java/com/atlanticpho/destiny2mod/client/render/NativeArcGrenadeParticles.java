package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.ability.*;
import com.google.gson.JsonObject;
import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;

/** Per-instance original Work4 state in a fixed world space; a moving carrier
 * changes the owner pose without translating particles it already shed. */
final class NativeArcGrenadeParticles implements NativeSolarWarlockMeleeParticleScene.Host,
        NativeSolarMcParticleCollector.SequenceSource,NativeSolarMcParticleScene.Inputs,NativeSolarRoutes.Inputs,NativeGrenadeAuxiliary.Host {
    private NativeSolarObjectChannels.Snapshot channels;
    private final NativeSolarObjectChannels.Snapshot distanceChannels;
    long inventory;
    // Runtime owner, also for shared movement/grenade sequences.
    boolean aspectOwner;
    private final boolean trackedTargetDistance;
    private final NativeSolarDynamicParticles dynamicParticles;
    public int originalDynamicParticle(int index){var slots=definition.constantParticleSlots();return slots.length==0?dynamicParticles.originalParticle198(index):slots[index];}
    private static final Map<Integer,float[]> SCENE_VECTORS=Map.of(135,NativeSolarMcFrameBindings.sceneVector135());
    private float previousDistance=Float.NaN;
    private Map<String,Float> named;
    private long recipientExpiry=-1;
    private float recipientSeconds;
    private String originalTimerName;
    private Map<Integer,NativeSolarNamedGraph.Vec4> recipientValues;
    final NativeSolarMcSpace space;
    final NativeSolarGrenadeFactory.Resources resources;
    final NativeSolarGrenadeOwner.Identity id;
    final NativeSolarWarlockMeleeParticleScene.Batch batch;
    final NativeSolarWarlockMeleeParticleScene scene;
    final NativeSolarWorkClock.SharedRandom random;
    final NativeSolarRoutes routes;
    final NativeGrenadeAuxiliary auxiliary;
    boolean particleViewAvailable=true;
    final com.atlanticpho.destiny2mod.ability.NativeSolarActorState.Registry registry;
    final Entity owner;
    public NativeSolarGrenadeFactory.Resources resource(){return resources;}
    public NativeSolarMcSpace space(){return space;}
    public List<NativeSolarWork33.Pose> poses(int selector){return particlePoses(selector,null);}
    public NativeSolarLightView.RoutedPose resolve(int selector,int mode){return routes.screenPlacement(selector,mode);}
    int viewerActor(){
        var mc=Minecraft.getInstance();
        return (recipient==null?owner:recipient)==(sequence==0x80C36470?mc.getCameraEntity():mc.player)?actorId():-1;
    }
    final Map<Integer,NativeSolarWork4> works=new HashMap<>();
    // A network publication can precede the first player model submission. Only Works
    // actually waiting for that player's captured joints subscribe to the draw.
    private static final Map<Entity,Set<NativeArcGrenadeParticles>> waitingActors=new IdentityHashMap<>();
    private final Map<Integer,NativeSolarSequenceOwner.PoseCallbacks> pendingPoses=new HashMap<>();
    final int sequence;
    private final Map<Integer,List<NativeSolarWork33.Pose>> rootSockets;
    final Entity carrier;
    final NativeArcGrenadePhases.Definition definition;
    private final Map<String,float[]> materialInputs=new HashMap<>();
    boolean rigidOverlayVisible;
    int opaqueFlightDraws,transparentFlightDraws;
    private Entity beamTarget,recipient;
    private Vec3 beamOrigin;
    NativeChainLightningBeam chainBeam;
    private Vec3 point,velocity=Vec3.ZERO;
    private final Quaternionf rotation=new Quaternionf();
    private NativeSolarWork33.Pose pose;
    private int revision;
    boolean flightEnded;
    private long now;
    private double renderTime=Double.NaN;
    private float renderDelta;
    NativeArcGrenadeParticles(Entity owner,long paid,Entity carrier,Vec3 position,NativeSolarGrenadeFactory.Resources resources,
                              NativeArcGrenadePhases.Definition definition,int allocationSeed){
        this.definition=definition;this.owner=owner;aspectOwner=definition.arcAspect();
        auxiliary=definition.auxiliaryWorks().isEmpty()?null:new NativeGrenadeAuxiliary(this);
        registry=auxiliary==null?null:actorRegistry(actorId(),allocationSeed,owner.getId());
        if(definition.rigidModel()!=null)for(var row:definition.channels().rows()){
            var v=row.value();
            materialInputs.put(HexFormat.of().withUpperCase().toHexDigits(row.name()),new float[]{Float.intBitsToFloat(v.xBits()),
                    Float.intBitsToFloat(v.yBits()),Float.intBitsToFloat(v.zBits()),Float.intBitsToFloat(v.wBits())});
        }
        this.resources=resources;this.carrier=carrier;sequence=definition.sequence();
        if(definition.rigidModel()!=null)
            NativeSolarMcFrameBindings.scalar(materialInputs,"E729F6E8",NativeFistsFactionRelationship.sample(owner,Minecraft.getInstance().player).value());
        if(definition.rigidOverlay()!=null){
            NativeSolarMcFrameBindings.scalar(materialInputs,"44:1:float",definition.rigidOverlay().strength());
            NativeSolarMcFrameBindings.scalar(materialInputs,"E729F6E8",
                    NativeFistsFactionRelationship.sample(owner,Minecraft.getInstance().player).value());
        }
        dynamicParticles=resources.assets().grenadeParticleSelector(sequence,this);
        rootSockets=definition.rootSockets();
        trackedTargetDistance=definition.trackedTargetDistance();
        channels=definition.channels();
        named=trackedTargetDistance||definition.clock()!=null||definition.projectileSpeedInput()?new HashMap<>(definition.named()):definition.named();
        // Moving void super actors consume the same live observer ports as their parent.
        boolean superFlight=carrier instanceof com.atlanticpho.destiny2mod.entity.GuardianSkillProjectileEntity projectile
                &&com.atlanticpho.destiny2mod.network.NativeArcAbilityAudioPacket.voidSuper(projectile.inventoryHash());
        if(carrier==null||superFlight){
            var viewer=Minecraft.getInstance().player;
            float relationship=NativeFistsFactionRelationship.sample(owner,viewer).value();
            if(named==definition.named())named=new HashMap<>(named);
            if(definition.guardianBody())named.put("D3583E54",NativeFistsBodyMaterialInputs.originalActorUniqueId(owner.getId()));
            named.put("E729F6E8",relationship);
            named.put("DC44E70B",owner==viewer?1f:0f);
            var rows=new ArrayList<NativeSolarObjectChannels.Row>();
            for(var entry:named.entrySet()){
                int hash=Integer.parseUnsignedInt(entry.getKey(),16);
                var channelValue=channels.query(hash);
                var vector=channelValue.isPresent()?channelValue.get():NativeSolarNamedGraph.Vec4.broadcastBits(Float.floatToRawIntBits(entry.getValue()));
                rows.add(new NativeSolarObjectChannels.Row(hash,vector));
            }
            int n=rows.size();channels=NativeSolarObjectChannels.writeOriginal(rows);
        }
        distanceChannels=superFlight?channels:definition.channels();
        if(definition.guardianBody()){
            var actorChannels=channels;
            // Guardian Work23 parameters sample the same selected actor's current
            // source-space speed as its posed materials, also for public timer-only phases.
            channels=NativeSolarObjectChannels.strictLazy(key->key==0x5C6FEDF6
                    ?NativeSolarNamedGraph.Vec4.broadcastBits(Float.floatToRawIntBits(
                            NativeFistsNamedSemanticInputs.mcEntityPhysics(owner,originalLength()).sourceLinearSpeed()))
                    :actorChannels.originalOp92(key));
        }
        if(definition.projectileSpeedInput()){
            var base=channels;
            channels=NativeSolarObjectChannels.strictLazy(key->key==0x69420EF1
                    ?NativeSolarNamedGraph.Vec4.broadcastBits(Float.floatToRawIntBits(named.get("69420EF1"))):base.originalOp92(key));
        }
        if(definition.actionActor()!=0&&named.containsKey("68B203A3")){
            var base=channels;
            channels=NativeSolarObjectChannels.strictLazy(key->{
                var name=switch(key){
                    case 0x68B203A3 -> "68B203A3";
                    case 0xA069DD59 -> "A069DD59";
                    case 0xF945EB1F -> "F945EB1F";
                    case 0x1161C1AC -> "1161C1AC";
                    case 0x5C6FEDF6 -> "5C6FEDF6";
                    case 0x6A68789F -> "6A68789F";
                    case 0x23022F41 -> "23022F41";
                    default -> null;
                };
                Float value=name==null?null:named.get(name);
                return value==null?base.originalOp92(key):NativeSolarNamedGraph.Vec4.broadcastBits(Float.floatToRawIntBits(value));
            });
        }
        if(sequence==0x80C3CB7D||sequence==0x80C3CBF0||sequence==0x80C3CBBB){
            var base=channels;
            channels=NativeSolarObjectChannels.strictLazy(key->{
                String name=switch(key){
                    case 0xA20BC4EB -> "A20BC4EB";
                    case 0xC4450C81 -> "C4450C81";
                    case 0x6E7BF60F -> "6E7BF60F";
                    case 0x3AD25823 -> "3AD25823";
                    case 0x11BEAB47 -> "11BEAB47";
                    case 0xBBE0B10F -> "BBE0B10F";
                    default -> null;
                };
                if(name==null||!named.containsKey(name))return base.originalOp92(key);
                return NativeSolarNamedGraph.Vec4.broadcastBits(Float.floatToRawIntBits(named.get(name)));
            });
        }
        id=new NativeSolarGrenadeOwner.Identity(owner.getId(),paid);space=new NativeSolarMcSpace(position,NativeSkillMetric.SOURCE_UNITS_PER_BLOCK);
        random=new NativeSolarWorkClock.SharedRandom((int)(paid^sequence^allocationSeed));
        batch=new NativeSolarWarlockMeleeParticleScene.Batch(resources.assets(),()->{random.originalNextUpper16();return random.state();},id);
        this.routes=new NativeSolarRoutes(definition.routes(),this,resources.math());
        updatePose(position);scene=new NativeSolarWarlockMeleeParticleScene(this,batch);
    }
    static NativeSolarActorState.Registry actorRegistry(int actor,long allocation,int entity){
        var actors=new NativeSolarActorState.Registry();
        actors.publish(actor,allocation,0,-1,0,null,entity);
        return actors;
    }
    NativeSolarSequenceOwner.Callbacks start(int work,NativeSolarWorkClock.State clock){
        // The source sequence owns one Work runtime across group repetitions.
        // Its weak head permits the original restart branch to retain the emitter.
        var original=works.computeIfAbsent(work,index->batch.createWork(batch.sourceDefinition(sequence,index),clock,scene));
        if((!definition.guardianBody()&&definition.actionActor()==0&&sequence!=0x80C33654&&sequence!=0x80C36277&&!winterStaff())||!awaitingModelDraw(work))return original.callbacks();
        var waiting=NativeSolarSequenceOwner.awaitPose(original.callbacks(),index->!awaitingModelDraw(index),work);
        pendingPoses.put(work,waiting);
        waitingActors.computeIfAbsent(owner,key->new LinkedHashSet<>()).add(this);
        return waiting;
    }
    void time(long value){
        now=value;
        if(recipientExpiry>=0)sampleRecipientTimer();
        if(recipientValues!=null)sampleRecipientImports();
        batch.expireStoppedTails(now);
    }
    private boolean awaitingModelDraw(int work){
        for(var particle:batch.sourceDefinition(sequence,work).particles())
            for(int selector:particle.selectors())
                if(routes.awaitingModelDraw(selector))return true;
        return false;
    }
    static void modelPosePublished(Entity owner){
        var scenes=waitingActors.get(owner);
        if(scenes==null)return;
        for(var it=scenes.iterator();it.hasNext();){
            var scene=it.next();
            scene.revision++; // The new drawn joint invalidates the route cache that saw the previous frame.
            scene.pendingPoses.values().removeIf(callback->!callback.modelPosePublished());
            if(scene.pendingPoses.isEmpty())it.remove();
        }
        if(scenes.isEmpty())waitingActors.remove(owner);
    }
    private void unsubscribe(){
        var scenes=waitingActors.get(owner);
        if(scenes!=null&&scenes.remove(this)&&scenes.isEmpty())waitingActors.remove(owner);
    }
    void stop(int work){
        if(pendingPoses.remove(work)!=null&&pendingPoses.isEmpty())unsubscribe();
        batch.stopMcWork(id,work);
    }
    void detachCarrier(){
        // A removed MC projectile is a lost attachment (registry +28). Slot18 stops
        // emission but leaves the long-lived, definitionFlags44 bit 0 cores visible.
        // Source detachment releases those cores only. World trails keep CPU128.
        flightEnded=true;
        works.values().forEach(NativeSolarWork4::stopOriginalSlot28);
    }
    void close(){
        if(!pendingPoses.isEmpty()){pendingPoses.clear();unsubscribe();}
        detachCarrier();batch.clearMcWorld();
    }
    static float guidanceDistance(Entity carrier,Vec3 point){
        int id=carrier instanceof PulseGrenadeEntity projectile?projectile.guidanceTargetId():
                ((com.atlanticpho.destiny2mod.entity.GuardianSkillProjectileEntity)carrier).guidanceTargetId();
        Entity target=id<0?null:carrier.level().getEntity(id);
        return target==null||target.isRemoved()?0:(float)(point.distanceTo(target.getBoundingBox().getCenter())*NativeSkillMetric.SOURCE_UNITS_PER_BLOCK);
    }
    float motionFraction(){return named.get("69420EF1");}
    float namedDistance(){return previousDistance;}
    void flightClock(float elapsed,float duration){
        float t=Math.max(0,elapsed);
        boolean changed=writeClockInput("C4173DA8",duration==0?0:t/duration);
        changed|=writeClockInput("31786B3A",t>0?1:0);
        if(!changed)return;
        var rows=new ArrayList<NativeSolarObjectChannels.Row>(definition.channels().rows().size());
        for(var row:definition.channels().rows()){
            if(row.name()==0xC4173DA8||row.name()==0x31786B3A){
                float value=named.get(row.name()==0xC4173DA8?"C4173DA8":"31786B3A");
                rows.add(new NativeSolarObjectChannels.Row(row.name(),NativeSolarNamedGraph.Vec4.broadcastBits(Float.floatToRawIntBits(value))));
            }else rows.add(row);
        }
        int n=rows.size();channels=NativeSolarObjectChannels.writeOriginal(rows);
    }
    void crystalInput(String key,float value){if(writeClockInput(key,value))revision++;}
    private boolean writeClockInput(String key,float value){
        Float previous=named.get(key);
        if(previous==null||previous==value)return false;
        named.put(key,value);
        float[] vector=materialInputs.get(key);
        if(vector!=null)Arrays.fill(vector,value);
        return true;
    }
    private boolean followsActionActor(){
        return definition.actionActor()!=0&&owner instanceof net.minecraft.world.entity.LivingEntity actor
                &&com.atlanticpho.destiny2mod.client.GuardianActionClient.actionInstance(actor)==id.cast()
                &&com.atlanticpho.destiny2mod.client.GuardianActionClient.actionKind(actor)==definition.actionActor();
    }
    void mortarChannels(SolarHellionChannels inputs){
        if(sequence==0x80C3CB7D)writeClockInput("11BEAB47",inputs.visibility());
        if(sequence==0x80C3CBBB)writeClockInput("3AD25823",inputs.shot());
    }
    void mortarInputs(float remaining,float flash,float progress){
        writeClockInput("BBE0B10F",owner.isInvisible()?1:0);
        writeClockInput("A20BC4EB",remaining);
        writeClockInput("C4450C81",flash);
        writeClockInput("6E7BF60F",progress);
    }
    void chargeInputs(float strength,float elapsed){
        writeClockInput("68B203A3",strength);
        if(definition.actionActor()==14){
            writeClockInput("F945EB1F",1);
            writeClockInput("A069DD59",elapsed);
            writeClockInput("1161C1AC",elapsed);
        }
    }
    void fixedDirection(Vec3 incoming){
        if(incoming.lengthSqr()==0)return;
        var direction=space.directionFromMc(incoming).normalize();
        rotation.rotationTo(1,0,0,(float)direction.x,(float)direction.y,(float)direction.z);
        updatePose(point);
    }
    void contactFrame(Vec3 normal){
        fixedDirection(normal);
        // The contact actor owns route 13. The MC adapter supplies the real
        // projectile contact transform in its own space (10EDBE0 slot 0).
        routes.storeOriginalExternalPose(13,pose);
    }
    void recipient(Entity selected,float flashStrength,long lifetime){
        timedRecipient(selected,lifetime);
        if(lifetime>=0){
            var base=channels;
            channels=NativeSolarObjectChannels.strictLazy(key->key==0x42AAE780
                    ?NativeSolarNamedGraph.Vec4.broadcastBits(Float.floatToRawIntBits(flashStrength)):base.originalOp92(key));
        }
    }
    void timedRecipient(Entity selected,long lifetime){
        timedRecipient(selected,lifetime,0x414428AF);
    }
    void timedRecipient(Entity selected,long lifetime,int timerChannel){
        recipient=selected;
        if(!definition.recipientImports().isEmpty()&&selected instanceof net.minecraft.client.player.AbstractClientPlayer){
            var initialized=channels;
            recipientValues=new HashMap<>();
            sampleRecipientImports();
            channels=NativeSolarObjectChannels.strictLazy(key->{
                var supplied=recipientValues.get(key);
                return supplied==null?initialized.originalOp92(key):supplied;
            });
        }
        if(registry!=null)registry.require(actorId()).storeOriginalEntity2C(selected.getId());
        bindTimer(lifetime,timerChannel);
    }
    // A world field exposes the same countdown without importing a recipient.
    // Assigning a recipient here would move its render pose to that entity.
    void renewStatus(long expiry){
        recipientExpiry=expiry;
        sampleRecipientTimer();
    }
    void fieldTimer(long lifetime){bindTimer(lifetime,0x414428AF);}
    private void bindTimer(long lifetime,int timerChannel){
        if(lifetime>=0){
            recipientExpiry=lifetime;
            originalTimerName=timerChannel==0x414428AF?null:Integer.toHexString(timerChannel).toUpperCase(Locale.ROOT);
            sampleRecipientTimer();
            var base=channels;
            channels=NativeSolarObjectChannels.strictLazy(key->key==0x414428AF || key==timerChannel
                    ?NativeSolarNamedGraph.Vec4.broadcastBits(Float.floatToRawIntBits(recipientSeconds))
                    :base.originalOp92(key));
        }
    }
    float fieldSeconds(){return recipientSeconds;}
    private void sampleRecipientTimer(){
        recipientSeconds=NativeSolarWorkClock.ticksToSeconds(Math.max(0,recipientExpiry-now));
        named.put("414428AF",recipientSeconds);
        if(sequence==0x80C340AE)Arrays.fill(materialInputs.get("414428AF"),recipientSeconds);
        if(originalTimerName!=null)named.put(originalTimerName,recipientSeconds);
    }
    private void sampleRecipientImports(){
        var player=(net.minecraft.client.player.AbstractClientPlayer)recipient;
        var parent=NativeFistsPlayerParentChannels.publishedContext(player);
        if(parent==null)return;
        for(var input:definition.recipientImports().entrySet()){
            var supplied=parent.exportedValue(input.getKey());
            if(supplied==null)continue; // E17A0 leaves the current local slot intact on an export miss.
            var value=NativeSolarGraphExpressions.raw(supplied);
            for(var alias:input.getValue()){
                recipientValues.put(Integer.parseUnsignedInt(alias,16),value);
                named.put(alias,supplied[0]);
            }
        }
    }
    void chainEndpoints(Vec3 marker,Vec3 projectile){
        Vec3 axis=space.directionFromMc(projectile.subtract(marker));
        NativeChainLightningBeam.orientMarker(rotation,axis);
        updatePose(projectile);
        var start=space.positionFromMc(marker);
        routes.storeOriginalExternalPose(14,new NativeSolarWork33.Pose(pose.rotation(),
                new float[]{(float)start.x,(float)start.y,(float)start.z,1}));
        // D860A8 / D860E3 use opposite forward and side axes with the same up axis.
        routes.storeOriginalExternalPose(15,new NativeSolarWork33.Pose(
                new float[]{rotation.y,-rotation.x,rotation.w,-rotation.z},pose.positionScale()));
    }
    void beam(Entity selected,Vec3 origin){
        beamTarget=selected;beamOrigin=origin;
        updatePose(selected.position());
    }
    void independentActorFrame(){
        var base=channels;
        var source=pose.positionScale();source[3]=1;
        var vector=NativeSolarGraphExpressions.raw(source);
        channels=NativeSolarObjectChannels.strictLazy(key->key==0xA7A7FE43?vector:base.originalOp92(key));
        named.put("A7A7FE43",source[0]);
    }
    /** One binding per owner; both CPU programs and material expressions read
     * the same live scalar storage rather than a construction-time snapshot. */
    void bindDynamicScalars(Map<Integer,String> keys){
        var base=channels;
        channels=NativeSolarObjectChannels.strictLazy(key->{
            var name=keys.get(key);
            return name==null?base.originalOp92(key):NativeSolarNamedGraph.Vec4.broadcastBits(Float.floatToRawIntBits(named.get(name)));
        });
    }
    // MC adapter for the original super-energy port. Instant casts have
    // no roaming reservoir after payment. Never read a subsequent cast.
    float superEnergy(){
        if(!(owner instanceof net.minecraft.world.entity.LivingEntity living))return 0;
        var state=com.atlanticpho.destiny2mod.client.NativeRoamingSuperClient.state(living);
        if(state==null||state.inventoryHash()!=inventory||state.castId()!=id.cast()||state.maximum()==0)return 0;
        long elapsed=Math.max(0,owner.level().getGameTime()-state.serverTick());
        return Math.clamp((state.remaining()-elapsed)/(float)state.maximum(),0f,1f);
    }
    private float superPhase;
    void superState(float state){
        if(superPhase==0){
            var original=channels;
            channels=NativeSolarObjectChannels.strictLazy(key->{
                if(key==0x5033FF29)return NativeSolarNamedGraph.Vec4.broadcastBits(Float.floatToRawIntBits(superEnergy()));
                if(key==0xBBE0B10F)return NativeSolarNamedGraph.Vec4.broadcastBits(Float.floatToRawIntBits(owner.isInvisible()?1f:0f));
                if(key==0x8B399753)return NativeSolarNamedGraph.Vec4.broadcastBits(Float.floatToRawIntBits(superPhase));
                if(key==0xD16E1FA3&&sequence==0x80C3B6E8)
                    return NativeSolarNamedGraph.Vec4.broadcastBits(Float.floatToRawIntBits(Math.clamp(superPhase,0f,1f)));
                return original.originalOp92(key);
            });
        }
        superPhase=state;
        named.put("8B399753",state);
        if(sequence==0x80C3B6E8)named.put("D16E1FA3",Math.clamp(state,0f,1f));
    }
    // MC adapter: accepted frontal damage supplies the normalized guard
    // value. Only update an instance when a new block arrives.
    void localWrite(String name,float[] value){
        if(definition.rigidModel()!=null)System.arraycopy(value,0,materialInputs.get(name),0,4);
        scalar(name,value[0]);
    }
    void guardAmount(float amount,int actor){
        scalar("2750200B",amount);
        scalar("98377E21",1-amount);
        scalar("C8AAA48A",amount);
        scalar("B6362D8F",actor==0x80C31A59?amount:0);
        scalar("9D16778B",actor==0x80C31A65?1:0);
        if(actor==0x80C31A64){
            NativeSolarMcFrameBindings.scalar(materialInputs,"2750200B",amount);
            NativeSolarMcFrameBindings.scalar(materialInputs,"98377E21",1-amount);
            NativeSolarMcFrameBindings.scalar(materialInputs,"C8AAA48A",amount);
        }
    }
    void scalar(String key,float value){named.put(key,value);}
    void beamEndpoint(Vec3 endpoint,Vec3 direction){
        var delta=space.vectorFromMc(direction);
        var p=space.positionFromMc(endpoint);
        float[] q=NativeSolarSpawnTransform.fromBeamTargetDelta(new float[]{(float)delta.x,(float)delta.y,(float)delta.z,0},resources.math());
        routes.storeOriginalExternalPose(7,new NativeSolarWork33.Pose(q,new float[]{(float)p.x,(float)p.y,(float)p.z,1}));
        revision++;
    }
    void fixedRotation(NativeSolarWork33.Pose frame){
        var q=frame.rotation();rotation.set(q[0],q[1],q[2],q[3]);updatePose(point);
    }
    Vec3 heldPose(NativeSolarWork33.Pose joint){
        var q=joint.rotation();rotation.set(q[0],q[1],q[2],q[3]);
        var pos=joint.positionScale();
        updatePose(space.positionToMc(new Vec3(pos[0],pos[1],pos[2])));
        return point;
    }
    void updatePose(Vec3 next){
        point=next;
        if(definition.actionActor()!=0||sequence==0x80C311D2){
            if(named.containsKey("5C6FEDF6"))
                writeClockInput("5C6FEDF6",NativeFistsNamedSemanticInputs.mcEntityPhysics(owner,originalLength()).sourceLinearSpeed());
            if(named.containsKey("6A68789F"))writeClockInput("6A68789F",owner.onGround()?0f:1f);
            if(named.containsKey("23022F41")&&owner instanceof net.minecraft.world.entity.LivingEntity actor){
                float fraction=com.atlanticpho.destiny2mod.client.SuperClient.charge(actor)
                        /(float)com.atlanticpho.destiny2mod.ability.FistsRules.CHARGE;
                writeClockInput("23022F41",fraction);
            }
        }
        if(trackedTargetDistance){
            float distance=guidanceDistance(carrier,next);
            if(distance!=previousDistance){
                previousDistance=distance;named.put("FF04497C",distance);
                var value=NativeSolarNamedGraph.Vec4.broadcastBits(Float.floatToRawIntBits(distance));
                var rows=new ArrayList<>(distanceChannels.rows());
                rows.removeIf(r->r.name()==0xFF04497C);
                rows.add(new NativeSolarObjectChannels.Row(0xFF04497C,value));
                if(definition.distanceGate()!=null){
                    float enabled=definition.distanceGate().evaluate(Map.of("FF04497C",new float[]{distance,distance,distance,distance}))[0];
                    named.put("118C9247",enabled);
                    rows.removeIf(r->r.name()==0x118C9247);
                    rows.add(new NativeSolarObjectChannels.Row(0x118C9247,NativeSolarNamedGraph.Vec4.broadcastBits(Float.floatToRawIntBits(enabled))));
                }
                int n=rows.size();
                channels=NativeSolarObjectChannels.writeOriginal(rows);
            }
        }
        if(carrier!=null&&!carrier.isRemoved()){
            if(definition.projectileSpeedInput()){
                var projectile=(com.atlanticpho.destiny2mod.entity.GuardianSkillProjectileEntity)carrier;
                double speed=projectile.inventoryHash()==com.atlanticpho.destiny2mod.ability.SolarPassives.GAMBLE
                        ?com.atlanticpho.destiny2mod.ability.SolarPassives.GAMBLE_SPEED
                        :NativeMeleeGameplay.profile(projectile.inventoryHash()).speed();
                named.put("69420EF1",(float)Math.clamp(carrier.getDeltaMovement().length()/speed,0,1));
            }
            if(carrier instanceof com.atlanticpho.destiny2mod.entity.GuardianSkillProjectileEntity projectile
                    &&projectile.isResting()&&definition.clock()!=null&&definition.clock().retain_at_attachment()){
                var normal=space.directionFromMc(projectile.getLookAngle()).normalize();
                rotation.rotationTo(1,0,0,(float)normal.x,(float)normal.y,(float)normal.z);
                velocity=Vec3.ZERO;
            }else velocity=space.vectorFromMc(carrier.getDeltaMovement());
            if(velocity.lengthSqr()>1e-10){var direction=velocity.normalize();rotation.rotationTo(1,0,0,(float)direction.x,(float)direction.y,(float)direction.z);}
        }else if(definition.guardianBody()&&owner instanceof net.minecraft.world.entity.LivingEntity player){
            velocity=space.vectorFromMc(player.getDeltaMovement());
            var facing=space.directionFromMc(Vec3.directionFromRotation(0,player.yBodyRot));
            rotation.rotationTo(1,0,0,(float)facing.x,(float)facing.y,(float)facing.z);
        }else if(definition.actionActor()!=0){
            velocity=space.vectorFromMc(owner.getDeltaMovement());
        }else velocity=Vec3.ZERO;
        if(beamTarget!=null){
            var axis=space.directionFromMc(beamTarget.getBoundingBox().getCenter().subtract(beamOrigin)).normalize();
            if(axis.lengthSqr()>0)rotation.rotationTo(1,0,0,(float)axis.x,(float)axis.y,(float)axis.z);
        }
        var p=space.positionFromMc(next);
        pose=new NativeSolarWork33.Pose(rotation.x,rotation.y,rotation.z,rotation.w, (float)p.x,(float)p.y,(float)p.z,1);revision++;
        // B2E530 publishes selector 5 (external slot zero) from the action owner root and aim.
        if(definition.actionActor()!=0)routes.storeOriginalExternalPose(5,pose);
        if(sequence==0x80A5B3F3||sequence==0x80C31035||sequence==0x80A5B48B||sequence==0x80A5B46C)
            routes.storeOriginalExternalPose(13,pose);
        if(sequence==0x80C32DF1||sequence==0x80C32295||sequence==0x80C362B4||sequence==0x80C32ECA||sequence==0x80C3369F||sequence==0x80C33DED)
            routes.storeOriginalExternalPose(13,pose);
        if(beamOrigin!=null){
            var source=space.positionFromMc(beamOrigin);
            routes.storeOriginalExternalPose(13,new NativeSolarWork33.Pose(pose.rotation(),new float[]{(float)source.x,(float)source.y,(float)source.z,1}));
        }
    }
    void materialProgress(float progress){
        Arrays.fill(materialInputs.get("7E7164D0"),progress);
        named.put("7E7164D0",progress);
    }
    boolean hasFlightModel(){
        if(!flightEnded&&carrier==null&&definition.rigidModel()!=null)return true;
        if(flightEnded||definition.rigidModel()==null||carrier==null||carrier.isRemoved()||carrier.isInvisible())return false;
        if(carrier instanceof PulseGrenadeEntity pulse)return !pulse.detonated();
        var projectile=(com.atlanticpho.destiny2mod.entity.GuardianSkillProjectileEntity)carrier;
        var mc=Minecraft.getInstance();
        return (!projectile.isResting()||definition.clock()!=null&&definition.clock().retain_at_attachment())&&!(mc.options.getCameraType().isFirstPerson()&&mc.getCameraEntity()==projectile.getOwner()
                &&mc.gameRenderer.getMainCamera().getPosition().distanceToSqr(point)<.75*.75);
    }
    void drawFlightModel(NativeSolarMcMeshRenderer meshes,NativeSolarMcSharedBindings.Frame frame,
                         NativeSolarMcFrameTargets targets,NativeSolarMcFrameTargets.Target scene,boolean transparent)throws java.io.IOException{
        if(!hasFlightModel()||!transparent&&!definition.sourceOpaqueModel())return;
        var modelPose=rigidPose();
        var additions=rigidOverlayVisible?definition.rigidOverlay().stages():Map.<Integer,String>of();
        int submitted=meshes.rigidSource(definition.rigidModel(),modelPose,materialInputs,additions,frame,targets,scene,transparent,null);
    }
    NativeSolarMcFrameTargets.Target distortion(NativeSolarMcMeshRenderer meshes,NativeSolarMcSharedBindings.Frame frame,
            NativeSolarMcFrameTargets targets,NativeSolarMcFrameTargets.Target previous)throws java.io.IOException{
        return sequence==0x80C359C9&&hasFlightModel()?meshes.rigidSourceDistortion(definition.rigidModel(),rigidPose(),
                materialInputs,frame,targets,previous,null):previous;
    }
    private float fieldScale=1;
    void fitWard(float radius){
        // Source 80C384A3 +80, outer sphere. Gameplay radius belongs to the MC field.
        fieldScale=com.atlanticpho.destiny2mod.ability.NativeSkillMetric.sourceUnits(radius)/2.555130958557129f;
    }
    private NativeSolarWork33.Pose rigidPose(){
        if(carrier==null){
            float[] transform=pose.positionScale().clone();
            transform[3]*=fieldScale;
            return new NativeSolarWork33.Pose(pose.rotation(),transform);
        }
        var delta=carrier instanceof com.atlanticpho.destiny2mod.entity.GuardianSkillProjectileEntity projectile&&projectile.isResting()
                ?Vec3.ZERO:carrier.getDeltaMovement();
        var mcRotation=new Quaternionf();
        if(delta.lengthSqr()>1e-8)mcRotation.rotationTo(new org.joml.Vector3f(0,0,-1),delta.normalize().toVector3f());
        else if(carrier instanceof com.atlanticpho.destiny2mod.entity.GuardianSkillProjectileEntity)
            mcRotation.rotationTo(new org.joml.Vector3f(0,0,-1),carrier.getLookAngle().toVector3f());
        // Match the resident opaque mesh: source (x,y,z) -> MC (y,-z,-x),
        // rotate in MC, then express the result in the shared Z-up frame.
        var q=new Quaternionf().rotationX((float)Math.PI/2).mul(mcRotation).mul(MODEL_TO_MC);
        return new NativeSolarWork33.Pose(new float[]{q.x,q.y,q.z,q.w},pose.positionScale());
    }
    private static final Quaternionf MODEL_TO_MC=new Quaternionf().setFromNormalized(
            new org.joml.Matrix3f(0,0,-1,1,0,0,0,-1,0));
    void renderFrame(float partial){
        var level=Minecraft.getInstance().level;
        if(followsActionActor()){
            var aim=space.directionFromMc(owner.getViewVector(partial)).normalize();
            rotation.rotationTo(1,0,0,(float)aim.x,(float)aim.y,(float)aim.z);
            updatePose(owner.getPosition(partial));
        }
        if(carrier!=null&&!carrier.isRemoved())updatePose(carrier.getPosition(partial));
        if(recipient!=null&&!recipient.isRemoved())updatePose(recipient.getPosition(partial));
        double t=(level.getGameTime()+partial)/20.;
        // This flight may open and close particle Works between two world draws.
        // Its first submission has a known start time even on that short flight.
        if(Double.isNaN(renderTime))renderTime=chainBeam==null?t:chainBeam.startTick/20d;
        renderDelta=(float)Math.max(0,t-renderTime);
        renderTime=t;
    }
    public float frameDeltaSeconds(float shared){return renderDelta;}
    public double frameSeconds(double shared){return renderTime;}
    public NativeSolarGrenadeOwner.Identity identity(){return id;}
    public NativeSkillParticleBatch particles(){return batch;}
    public void refreshParticlePlacements(){batch.refreshPlacements();}
    public int scope(){return 0;}

    public int sequence(){return sequence;}
    public int actorId(){return 1;}
    @Override public double currentSeconds(){return NativeSolarWorkClock.ticksToSeconds(now);}
    public long sourceNow(){return now;}
    public NativeSolarMcParticleScene.Inputs inputs(){return this;}
    public NativeSolarObjectChannels.Snapshot channels(){return channels;}
    public List<NativeSolarWork33.Pose> particlePoses(int selector,String particle){
        var poses=new ArrayList<NativeSolarWork33.Pose>();
        int capacity=definition.guardianBody()?definition.routes().groups().get(selector).count():1;
        for(var routed:routes.refreshed(selector,0,capacity))if((routed.flags0()&1)!=0)poses.add(routed.pose());
        return poses;
    }
    public float[] motion(){return new float[]{(float)velocity.x*20,(float)velocity.y*20,(float)velocity.z*20,0};}
    public NativeSolarWork33.Pose ownerPose(){return pose;}
    public int entityPoseRevision48(){return revision;}
    private boolean winterStaff(){return sequence==0x80C3197D||sequence==0x80C319D6||sequence==0x80C31A7B;}
    public NativeSolarRoutes.Socket bindSocket(int name,int selector){
        // Shiver Strike contact 39842 has no model. Route 13 is the fixed
        // impact, while its kind-2 BB30B1A8 and 6DFE676D are guardian sockets.
        // Only the latter follow the attacker. Do not turn the whole phase
        // into an attached body or reinterpret the impact id as a cast id.
        if(sequence==0x80C31761&&owner instanceof net.minecraft.client.player.AbstractClientPlayer striker)
            return NativeArcBodySockets.bind(striker,space,name,this::ownerPose,0,0);
        if(sequence==0x80C31019||sequence==0x80C30FFE||sequence==0x80C3102F||sequence==0x80A5B978||sequence==0x80A5B46C){
            // MC recipient skeleton adapter. Non-guardian bodies use their actual
            // bounds and yaw, not the casting player's hand or a grenade locator.
            if(owner instanceof net.minecraft.client.player.AbstractClientPlayer player&&name!=0xCD887E07)
                return NativeArcBodySockets.bind(player,space,name,this::ownerPose,id.cast(),0);
            return new NativeSolarRoutes.Socket(){
                public boolean componentPresent(){return !owner.isRemoved();}
                public boolean descriptorPresent(){return true;}
                public NativeSolarRoutes.SocketSample sample(int capacity,int mode){
                    double side=switch(name){
                        case 0x98DA9A6B -> .5;
                        case 0xBB30B1A8 -> -.5;
                        default -> 0;
                    };
                    double yaw=Math.toRadians(owner instanceof net.minecraft.world.entity.LivingEntity e?e.yBodyRot:owner.getYRot());
                    var pos=pose.positionScale();
                    var delta=space.directionFromMc(new Vec3(side*Math.cos(yaw)*owner.getBbWidth(),
                            name==0xCD887E07?owner.getEyeHeight():owner.getBbHeight()*(side==0?.72:.54),
                            side*Math.sin(yaw)*owner.getBbWidth()));
                    var sample=new NativeSolarWork33.Pose(pose.rotation(),new float[]{pos[0]+(float)delta.x,pos[1]+(float)delta.y,pos[2]+(float)delta.z,1});
                    return new NativeSolarRoutes.SocketSample(capacity>0?List.of(sample):List.of(),pose);
                }
            };
        }
        if(winterStaff()&&owner instanceof net.minecraft.client.player.AbstractClientPlayer player){
            var local=rootSockets.get(name).getFirst();
            var state=com.atlanticpho.destiny2mod.client.NativeRoamingSuperClient.state(player);
            boolean melee=sequence==0x80C31A7B;
            long cast=melee?id.cast():state==null?0:state.castId();
            return new NativeSolarRoutes.Socket(){
                private NativeSkillHeldSourceCapture.Held draw(){
                    var mc=net.minecraft.client.Minecraft.getInstance();
                    var view=mc.getCameraEntity()==player&&mc.options.getCameraType().isFirstPerson()
                            ?NativeSkillMeshAssets.View.FP:NativeSkillMeshAssets.View.TP;
                    var held=NativeSkillHeldSourceCapture.current(player,melee?2543177538L:3683904166L,view);
                    return held!=null&&held.cast()==cast?held:null;
                }
                public boolean componentPresent(){return !player.isRemoved();}
                public boolean descriptorPresent(){return true;}
                public boolean availableForMcRefresh(){return draw()!=null;}
                public NativeSolarRoutes.SocketSample sample(int capacity,int mode){
                    var tip=NativeArcStaffEnergySource.heldSocket(draw(),local,space);
                    return new NativeSolarRoutes.SocketSample(tip==null?List.of():List.of(tip),pose);
                }
            };
        }
        if(sequence==0x80C32DF1||sequence==0x80C32295){
            var source=NativeSolarSocketSources.require(0x80C3ACBF).rows().stream().filter(r->r.name28()==name).toList();
            return new NativeSolarRoutes.Socket(){
                public boolean componentPresent(){return owner instanceof net.minecraft.client.player.AbstractClientPlayer;}
                public boolean descriptorPresent(){return !source.isEmpty();}
                public NativeSolarRoutes.SocketSample sample(int capacity,int mode){
                    var result=new ArrayList<NativeSolarWork33.Pose>();
                    if(owner instanceof net.minecraft.client.player.AbstractClientPlayer player){
                        var mc=Minecraft.getInstance();
                        var view=player==mc.getCameraEntity()&&mc.options.getCameraType().isFirstPerson()
                            ?GuardianPoseSockets.View.FIRST_PERSON:GuardianPoseSockets.View.THIRD_PERSON;
                        for(var row:source){
                            if(result.size()>=capacity)break;
                            var socket=name==0x6DFE676D?GuardianPoseSockets.Socket.CHEST:
                                name==0x98DA9A6B||name==0x0EAB1902&&row.poseSelector24()==14
                                ?GuardianPoseSockets.Socket.LEFT_HAND:GuardianPoseSockets.Socket.RIGHT_HAND;
                            var sampled=NativeSolarMcSockets.phaseHandPose(player,view,socket,space);
                            if(sampled.isPresent())result.add(NativeSolarSocketMath.compose(sampled.get(),row.local()));
                        }
                    }
                    return new NativeSolarRoutes.SocketSample(result,pose);
                }
            };
        }
        if(sequence==0x80C33654||sequence==0x80C36277){
            var local=rootSockets.get(name).getFirst();
            var player=(net.minecraft.client.player.AbstractClientPlayer)owner;
            return new NativeSolarRoutes.Socket(){
                public boolean componentPresent(){return !player.isRemoved();}
                public boolean descriptorPresent(){return true;}
                public boolean availableForMcRefresh(){
                    var held=NativeSkillHeldSourceCapture.current(player,NativeArcStaffEnergySource.INVENTORY,NativeSkillMeshAssets.View.TP);
                    return held!=null&&held.cast()==id.cast();
                }
                public NativeSolarRoutes.SocketSample sample(int capacity,int mode){
                    var tip=NativeArcStaffEnergySource.socket(player,id.cast(),local,space);
                    return new NativeSolarRoutes.SocketSample(tip==null?List.of():List.of(tip),pose);
                }
            };
        }
        if(definition.guardianBody()||definition.actionActor()!=0)
            return NativeArcBodySockets.bind((net.minecraft.client.player.AbstractClientPlayer)owner,space,name,this::ownerPose,id.cast(),definition.actionActor());
        var locals=Objects.requireNonNull(rootSockets.get(name),"Missing grenade model locator");
        return new NativeSolarRoutes.Socket(){
            public boolean componentPresent(){return true;}
            public boolean descriptorPresent(){return true;}
            public NativeSolarRoutes.SocketSample sample(int capacity,int mode){
                int count=Math.min(capacity,locals.size());
                var world=new ArrayList<NativeSolarWork33.Pose>(count);
                for(int i=0;i<count;i++)world.add(NativeSolarSocketMath.compose(pose,locals.get(i)));
                return new NativeSolarRoutes.SocketSample(world,pose);
            }
        };
    }
    // Route 5 reads the scene interface at query time. As in the thrown
    // hammer adapter this is camera-space, independent of the hit anchor.
    @Override public NativeSolarWork33.Pose sceneInterfacePose(int mode){
        if(mode!=0)throw new IllegalStateException("Unbound Arc scene-interface mode "+mode);
        var camera=Minecraft.getInstance().gameRenderer.getMainCamera();
        var q=camera.rotation();
        var p=space.positionFromMc(camera.getPosition());
        return new NativeSolarWork33.Pose(q.x,-q.z,q.y,q.w, (float)p.x,(float)p.y,(float)p.z,1);
    }
    public float[] actorAttachmentPosition(){
        // The paired launchers use kind 9, unlike the ground wave (kind 0).
        Entity actor=sequence==0x80C32EDB?owner:recipient;
        if(actor==null)return null;
        var point=space.positionFromMc(actor.getBoundingBox().getCenter());
        return new float[]{(float)point.x,(float)point.y,(float)point.z};
    }
    public NativeSolarParticleCpu.Inputs cpuInputs(NativeSolarSourceAssets.Cpu cpu,NativeSolarObjectChannels.Snapshot channels,float dt){
        return particleInputs(named);
    }
    private NativeSolarParticleCpu.Inputs particleInputs(Map<String,Float> values){
        var clock=NativeFistsSourceHostScalars.mcWorld(Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(false));
        // Snare contact has one emitter. Its two UV lanes consume wander(host4).
        // MC supplies the phase animation clock. The native producer remains unknown.
        var scalars=sequence==0x80C3DD43
                ?Map.of(0,clock.host0(),1,clock.host1(),4,NativeSolarWorkClock.ticksToSeconds(now))
                :clock.scalars();
        return new NativeSolarParticleCpu.Inputs(scalars,values,SCENE_VECTORS,resources.math());
    }
    public NativeSolarParticleCpu.Inputs cpuInputs(NativeSolarSourceAssets.Cpu cpu,NativeSolarObjectChannels.Snapshot channels,float dt,
            NativeSolarSourceInputs.Bounds bounds,int flags){
        // Source camera distance also occurs on grenade impact emitters.
        var keys=cpu.channelKeys();
        boolean airborne=keys.contains("6A68789F"),speed=keys.contains("5C6FEDF6"),distance=keys.contains("3557489A");
        boolean invisibility=(definition.guardianBody()||sequence==0x80C33654||sequence==0x80C36277)&&keys.contains("BBE0B10F");
        // 80C34DC9 +13792, W5 -> 80C34DC8 / 80C34245. The camera offset consumes
        // fp_iron_sight. Sample the viewing player's fractional ADS, not the victim's.
        boolean cameraAim=sequence==0x80C34DC9&&keys.contains("43A361CE");
        if(!airborne&&!speed&&!distance&&!invisibility&&!cameraAim)return particleInputs(named);
        var values=new HashMap<>(named);
        if(cameraAim){
            var mc=Minecraft.getInstance();
            float aim=mc.options.getCameraType().isFirstPerson()&&mc.getCameraEntity()==mc.player&&mc.player!=null
                    ?com.atlanticpho.destiny2mod.api.client.gameplay.IClientPlayerGunOperator.fromLocalPlayer(mc.player)
                        .getClientAimingProgress(mc.getTimer().getGameTimeDeltaPartialTick(true)):0f;
            values.put("43A361CE",aim);
        }
        if(invisibility)values.put("BBE0B10F",owner.isInvisible()?1f:0f);
        if(airborne)values.put("6A68789F",owner.onGround()?0f:1f);
        if(speed)values.put("5C6FEDF6",NativeFistsNamedSemanticInputs.mcEntityPhysics(owner,originalLength()).sourceLinearSpeed());
        if(distance)values.put("3557489A",NativeSolarSourceInputs.distance(cpu.distanceProgram(),bounds,camera(),flags,originalLength()).scaledSurfaceDistance());
        return particleInputs(values);
    }
    public NativeSolarSourceInputs.Bounds bounds(NativeSolarSourceAssets.Cpu cpu,NativeSolarParticleLocations.Bound actual){
        if(definition.guardianBody())return NativeFistsSourceBounds.current(cpu,actual,resources.math());
        return bounds(cpu,actual.birthInputs());
    }
    public NativeSolarSourceInputs.Bounds initialBounds(NativeSolarSourceAssets.Cpu cpu,NativeSolarParticleLocations.Bound actual){
        // D84B50@D84E02 initializes the spatial history to zero. A derived
        // endpoint does not exist until its emitter stage writes it.
        if(definition.guardianBody()&&NativeFistsSourceBounds.usesDerivedEndpoints(actual.source()))
            return new NativeSolarSourceInputs.Bounds(0,0,0,0);
        return bounds(cpu,actual);
    }
    public NativeSolarSourceInputs.Bounds bounds(NativeSolarSourceAssets.Cpu cpu,NativeSolarParticleLocations.Bound actual,NativeSolarParticleCpu.State state){
        return definition.guardianBody()?NativeFistsSourceBounds.current(cpu,actual,state,resources.math()):bounds(cpu,actual);
    }
    public NativeSolarSourceInputs.Bounds bounds(NativeSolarSourceAssets.Cpu cpu,List<NativeSolarWork33.Pose> poses){
        var p=space.positionFromMc(point);return new NativeSolarSourceInputs.Bounds((float)p.x,(float)p.y,(float)p.z,0);
    }
    public NativeSolarSourceInputs.View camera(){
        var p=space.positionFromMc(Minecraft.getInstance().gameRenderer.getMainCamera().getPosition());
        return new NativeSolarSourceInputs.View((float)p.x,(float)p.y,(float)p.z,1);
    }
    public NativeSolarSourceInputs.OriginalLength originalLength(){return(x,y,z)->resources.math().squareRoot(x*x+y*y+z*z);}
    public float initialSceneScalar(NativeSolarSourceInputs.Bounds b){return NativeSolarSourceInputs.initialSceneScalar(false,null);}
    public int creationFlags(NativeSolarSourceAssets.Cpu c,NativeSolarChildActors.Node n){return definition.guardianBody()?NativeFistsSourceBounds.creationFlags(c):0;}
    public int ownerViewClass(){return 0;}
    public int ownerViewMask(){return 255;}
    public boolean forceVisible(int value,int mask){return(value&mask&0x78)!=0;}
}
