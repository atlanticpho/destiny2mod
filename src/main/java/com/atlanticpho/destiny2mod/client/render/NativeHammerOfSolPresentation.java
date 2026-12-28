package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.ability.NativeSkillMetric;
import com.atlanticpho.destiny2mod.ability.NativeSolarGrenadePhaseClock;
import com.atlanticpho.destiny2mod.ability.NativeSolarNamedGraph;
import com.atlanticpho.destiny2mod.client.GuardianActionClient;
import com.atlanticpho.destiny2mod.client.NativeRoamingSuperClient;
import com.atlanticpho.destiny2mod.client.NativeSkillClientClock;
import com.atlanticpho.destiny2mod.network.HammerOfSolLifecyclePacket;
import com.atlanticpho.destiny2mod.entity.GuardianSkillProjectileEntity;
import com.google.gson.JsonObject;
import java.io.IOException;
import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/** Own CAST/HELD source scenes on one actual paid MC roaming-super identity.
 * The MC host does not fabricate native state inputs or an FP attachment. */
public final class NativeHammerOfSolPresentation {
    private static final java.util.HexFormat CHANNEL_HEX=java.util.HexFormat.of().withUpperCase();
 static final long INVENTORY_HASH=2747500761L;
 private static final Map<NativeSolarGrenadeOwner.Identity,Cast> CASTS=new LinkedHashMap<>();
 private static final Map<NativeSolarGrenadeOwner.Identity,Map<Long,HammerOfSolLifecyclePacket>> PACKETS=new LinkedHashMap<>();
 private static final Map<NativeSolarGrenadeOwner.Identity,Long> TOMBSTONES=new LinkedHashMap<>();

 private static final Map<Integer,NativeThermiteSourceTimeline.Plan> SEQUENCES=new LinkedHashMap<>();
 private static NativeSolarGrenadeFactory.Resources resources;private static ClientLevel level;
 public static boolean enabled(){return NativeHammerOfSolCastHeldSourceAssetPins.RUNTIME_ADMITTED;}
 static NativeSolarSuperSustain sustain(int owner,long identity){
  var cast=CASTS.get(new NativeSolarGrenadeOwner.Identity(owner,identity));
  return cast==null?null:cast.sustain;
 }

 static void install(NativeSolarGrenadeFactory.Resources r)throws IOException{
        resources=r;
    }
    static void prepareSources(NativeSolarSourceAssets assets)throws IOException {
        if(!enabled())return;
        loadSource(assets);
    }
    static void retireSources(){SEQUENCES.clear();}
 static void loadSource(NativeSolarSourceAssets assets)throws IOException {
  SEQUENCES.clear();NativeHammerOfSolInputs.install(assets);
  var selectedSequences=new LinkedHashMap<Integer,JsonObject>();
  for(String prefix:List.of("hammer_of_sol_cast_held_","hammer_of_sol_attack_")){
   for(var v:assets.parameter(prefix+"timeline").getAsJsonArray("sequences")){var x=v.getAsJsonObject();int tag=hex(x.get("sequence").getAsString());var selected=NativeHammerOfSolInputs.runtimeTimeline(x);var old=selectedSequences.putIfAbsent(tag,selected);if(old!=null&&!old.equals(selected))throw new IOException("Conflicting own Hammer of Sol sequence");}
   assets.installEmitters(prefix+"emitters",(seq,work)->NativeHammerOfSolInputs.admitParticle(seq,work)&&!NativeHammerOfSolInputs.needsUnrecoveredInput(seq,work),prefix+"geometry");
  }
  selectedSequences.forEach((tag,row)->SEQUENCES.put(tag,new NativeThermiteSourceTimeline.Plan(row)));
 }
 static void clear(){NativeHammerOfSolFragmentsClient.clear();for(var c:CASTS.values())c.close();CASTS.clear();PACKETS.clear();TOMBSTONES.clear();resources=null;level=null;}
 private static void sync(){var actual=Minecraft.getInstance().level;if(actual!=level){NativeHammerOfSolFragmentsClient.sync();for(var c:CASTS.values())c.close();CASTS.clear();PACKETS.clear();TOMBSTONES.clear();level=actual;}if(level!=null)TOMBSTONES.entrySet().removeIf(e->e.getValue()<level.getGameTime());}
 public static void receive(HammerOfSolLifecyclePacket p){
  if(!enabled())return;sync();if(level==null||p.ownerId()<0||p.castIdentity()<=0||p.phase()<0||p.phase()>HammerOfSolLifecyclePacket.REGION_COMPLETED||p.deadline()<p.serverTick()||p.serverPublishedTick()<p.serverTick()||!finite(p.position())||!finite(p.direction())||!finite(p.normal()))return;
  com.atlanticpho.destiny2mod.client.SuperClient.hammerLifecycle(p);
  var id=new NativeSolarGrenadeOwner.Identity(p.ownerId(),p.castIdentity());if(TOMBSTONES.containsKey(id))return;
  if(p.phase()==HammerOfSolLifecyclePacket.CAST&&!NativeSkillClientClock.bind(p.ownerId(),p.castIdentity(),p.serverTick(),p.serverPublishedTick(),NativeHammerOfSolPresentation.class,()->PACKETS.containsKey(id)))return;
  if(!PACKETS.containsKey(id)&&PACKETS.size()>=256)retire(PACKETS.keySet().iterator().next(),"capacity");
  if(PACKETS.computeIfAbsent(id,k->new LinkedHashMap<>()).putIfAbsent(key(p.phase(),p.ordinal()),p)==null){var active=CASTS.get(id);if(active!=null)active.pendingEvents.add(p);}
  if(NativeSkillClientClock.bound(p.ownerId(),p.castIdentity()))NativeSkillClientClock.observePublication(p.ownerId(),p.castIdentity(),
      PACKETS.get(id).values().stream().mapToLong(HammerOfSolLifecyclePacket::serverPublishedTick).max().orElseThrow());
  if(p.phase()==HammerOfSolLifecyclePacket.STOP)retire(id,"server_stop");
 }
 static boolean heldSourceActive(int owner,long cast){
  sync();if(resources==null||level==null)return false;var id=new NativeSolarGrenadeOwner.Identity(owner,cast);var events=PACKETS.get(id);
  if(events==null||events.values().stream().noneMatch(p->p.phase()==HammerOfSolLifecyclePacket.HELD)||events.values().stream().anyMatch(p->p.phase()==HammerOfSolLifecyclePacket.END||p.phase()==HammerOfSolLifecyclePacket.STOP))return false;
  var entity=level.getEntity(owner);if(!(entity instanceof LivingEntity living)||entity.isRemoved()||!entity.isAlive())return false;var state=NativeRoamingSuperClient.state(living);
  return state!=null&&state.inventoryHash()==INVENTORY_HASH&&state.castId()==cast&&state.remaining()>0&&state.maximum()>0;
 }
 static Map<String,float[]> heldSourceInputs(int owner,long cast){
  if(!heldSourceActive(owner,cast))throw new IllegalStateException("Actual same-cast roaming state required for held inputs");
  var state=Objects.requireNonNull(NativeRoamingSuperClient.state((LivingEntity)level.getEntity(owner)));
  float ratio=(float)state.remaining()/state.maximum();if(!Float.isFinite(ratio)||ratio<0||ratio>1)throw new IllegalStateException("Actual MC remaining fraction invalid");
  return Map.of("4474A41E",new float[]{ratio,ratio,ratio,ratio});
 }
 private static void retire(NativeSolarGrenadeOwner.Identity id,String reason){NativeHammerOfSolFragmentsClient.retire(id);var c=CASTS.remove(id);if(c!=null)c.close();PACKETS.remove(id);if(level!=null)TOMBSTONES.put(id,level.getGameTime()+2000);while(TOMBSTONES.size()>1024)TOMBSTONES.remove(TOMBSTONES.keySet().iterator().next());}
 static List<Cast> liveCasts(float partial){
        if(CASTS.isEmpty()&&PACKETS.isEmpty())return List.of();
  if(!enabled()||resources==null)return List.of();sync();if(level==null)return List.of();
  for(var row:List.copyOf(PACKETS.entrySet())){var start=row.getValue().values().stream().filter(p->p.phase()==HammerOfSolLifecyclePacket.CAST).findFirst().orElse(null);if(start==null){
            if(row.getValue().values().stream().allMatch(p->level.getGameTime()>p.deadline()))retire(row.getKey(),"orphan_deadline");
            continue;
        }
   var owner=level.getEntity(row.getKey().owner());if(owner==null){if(CASTS.containsKey(row.getKey())||row.getValue().values().stream().allMatch(p->level.getGameTime()>p.deadline()))retire(row.getKey(),"owner_unloaded");continue;}var frame=NativeSkillClientClock.frame(row.getKey().owner(),row.getKey().cast(),partial);
   if(!owner.isAlive()||owner.isRemoved()){retire(row.getKey(),"owner_removed");continue;}
   long deadline=row.getValue().values().stream().mapToLong(HammerOfSolLifecyclePacket::deadline).max().orElse(start.deadline());
   if(frame.serverSeconds()>deadline/20.+5){retire(row.getKey(),"source_tail_watchdog");continue;}
   var c=CASTS.computeIfAbsent(row.getKey(),id->{var created=new Cast(id,owner,start);created.pendingEvents.addAll(row.getValue().values());return created;});c.clockFrame=frame;c.advance(frame.serverSeconds());if(c.sourceDrained())retire(row.getKey(),"source_tail_retired");
  }
  return List.copyOf(CASTS.values());
 }
 static final class Cast implements NativeSolarMcParticleCollector.Source {
  final NativeSolarSuperSustain sustain;
  final NativeSolarGrenadeOwner.Identity id;final Entity owner;final NativeSolarMcSpace space;
  final HammerOfSolLifecyclePacket accepted;final NativeHammerOfSolParticleScene.Batch batch;final NativeSolarWorkClock.SharedRandom random;
  final NativeSolarMcParticleScene.Inputs inputs=new Inputs();final List<Phase> phases=new ArrayList<>();
  final com.atlanticpho.destiny2mod.ability.NativeSolarActorState.Registry registry=new com.atlanticpho.destiny2mod.ability.NativeSolarActorState.Registry();
  final PriorityQueue<HammerOfSolLifecyclePacket> pendingEvents=new PriorityQueue<>(Comparator.comparingLong(HammerOfSolLifecyclePacket::serverTick).thenComparingInt(HammerOfSolLifecyclePacket::phase).thenComparingInt(HammerOfSolLifecyclePacket::ordinal));NativeSkillClientClock.FrameTime clockFrame;double simulationTime;int nextActor=1;boolean naturalEnd;HammerOfSolLifecyclePacket held,end;
  Cast(NativeSolarGrenadeOwner.Identity id,Entity owner,HammerOfSolLifecyclePacket start){this.id=id;this.owner=owner;accepted=start;sustain=new NativeSolarSuperSustain(owner,id.cast(),INVENTORY_HASH,0x80C3D634);space=new NativeSolarMcSpace(start.position(),NativeSkillMetric.SOURCE_UNITS_PER_BLOCK);random=new NativeSolarWorkClock.SharedRandom((int)(id.cast()^id.owner()));batch=new NativeHammerOfSolParticleScene.Batch(resources.assets(),()->{random.originalNextUpper16();return random.state();},id);simulationTime=start.serverTick()/20.;registry.publish(0,1,0,-1,0,null);add(0x80C3D634,0,simulationTime,-1,-1,-1);}
  NativeSolarGrenadeFactory.Resources resource(){return resources;}
  HammerOfSolLifecyclePacket event(int phase,int ordinal){return PACKETS.getOrDefault(id,Map.of()).get(key(phase,ordinal));}
  float materialBudgetFraction(){
   if(end!=null)return 0; // Actual authority has ended this MC budget, not an absent native input.
   if(owner instanceof LivingEntity living){var state=NativeRoamingSuperClient.state(living);if(state!=null&&state.inventoryHash()==INVENTORY_HASH&&state.castId()==id.cast()&&state.maximum()>0)return checkedFraction(state.remaining(),state.maximum());}
   var latest=events().stream().filter(p->p.serverTick()/20.<=simulationTime+1e-8&&p.maximumBudget()>0).max(Comparator.comparingLong(HammerOfSolLifecyclePacket::serverTick).thenComparingInt(HammerOfSolLifecyclePacket::phase)).orElseThrow(()->new IllegalStateException("Actual server budget required; no zero fallback"));
   return checkedFraction(latest.remainingBudget(),latest.maximumBudget());
  }
  private float checkedFraction(int remaining,int maximum){float f=(float)remaining/maximum;if(remaining<0||maximum<=0||f<0||f>1||!Float.isFinite(f))throw new IllegalStateException("Actual MC super budget fraction outside policy");return f;}

  NativeSolarMcSpace space(){return space;}
  int viewerActor(){return owner==Minecraft.getInstance().player?0:-1;}
  long sourceNow(){return NativeSolarGrenadePhaseClock.toSourceTicks((float)simulationTime);}
  @Override public NativeSolarGrenadeOwner.Identity identity(){return id;}
  @Override public NativeSkillParticleBatch particles(){return batch;}
  @Override public void refreshParticlePlacements(){batch.refreshPlacements();}
  @Override public float frameDeltaSeconds(float ignored){return Objects.requireNonNull(clockFrame).deltaSeconds();}
  @Override public double frameSeconds(double ignored){return Objects.requireNonNull(clockFrame).serverSeconds();}
  List<NativeSolarMcLightFrame.Input> lights(){
            var result=new ArrayList<NativeSolarMcLightFrame.Input>();
            for(var p:phases)p.auxiliary.lights(result);
            return List.copyOf(result);
        }
  List<NativeSolarMcScreenFrame.Input> screens(){
            var result=new ArrayList<NativeSolarMcScreenFrame.Input>();
            for(var p:phases)p.auxiliary.screens(result);
            return result;
        }
  List<HammerOfSolLifecyclePacket> events(){return List.copyOf(PACKETS.getOrDefault(id,Map.of()).values());}

  /** Received authority does not run ahead of this cast's continuous source clock. */
  void dueEvents(){while(!pendingEvents.isEmpty()&&pendingEvents.peek().serverTick()/20.<=simulationTime+1e-8){var p=pendingEvents.remove();
    switch(p.phase()){
     case HammerOfSolLifecyclePacket.HELD->{held=p;add(0x80C33606,1,p.serverTick()/20.,-1,-1,-1);}
     case HammerOfSolLifecyclePacket.ATTACK->add(0x80C3D644,2,p.serverTick()/20.,p.ordinal(),-1,-1);
     case HammerOfSolLifecyclePacket.RELEASE->{add(0x80C3D65A,3,p.serverTick()/20.,p.ordinal(),p.projectileId(),-1);add(0x80C35DC6,3,p.serverTick()/20.,p.ordinal(),p.projectileId(),-1);}
     case HammerOfSolLifecyclePacket.CONTACT->{for(var phase:phases)if(phase.scope==3&&phase.ordinal==p.ordinal()&&phase.projectileId==p.projectileId())phase.stop();add(0x80C3D664,4,p.serverTick()/20.,p.ordinal(),p.projectileId(),p.targetId());}
     case HammerOfSolLifecyclePacket.REMOVED->{for(var phase:phases)if(phase.scope==3&&phase.ordinal==p.ordinal()&&phase.projectileId==p.projectileId())phase.stop();}
     case HammerOfSolLifecyclePacket.CAST_END->{for(var phase:phases)if(phase.scope==0)phase.stop();}
     case HammerOfSolLifecyclePacket.END->{sustain.end();end=p;naturalEnd=true;for(var phase:phases)if(phase.scope<=2)phase.stop();}
     default->{}
    }
   }
   NativeHammerOfSolFragmentsClient.due(this);
  }
  void add(int sequence,int scope,double born,int ordinal,int projectile,int target){var phase=new Phase(this,sequence,scope,born,nextActor++,ordinal,projectile,target);phases.add(phase);phase.initialElapsedSeconds=(float)Math.max(0,simulationTime-born);phase.timeline.start(phase.initialElapsedSeconds);}
  void close(){sustain.close();for(var p:phases){p.stop();p.audio.close();}batch.clearMcWorld();phases.clear();}
  boolean carriersRetired(){if(!naturalEnd)return false;for(var p:events())if(p.phase()==HammerOfSolLifecyclePacket.RELEASE){var removed=event(HammerOfSolLifecyclePacket.REMOVED,p.ordinal());if(removed==null||removed.projectileId()!=p.projectileId()||removed.serverTick()<p.serverTick()||simulationTime+1e-8<removed.serverTick()/20.)return false;}return true;}
  boolean sourceDrained(){return naturalEnd&&sustain.idle()&&carriersRetired()&&NativeHammerOfSolFragmentsClient.retired(this)&&batch.empty()&&phases.stream().allMatch(p->!p.timeline.active()&&p.auxiliary.released()&&p.audio.idle());}
  void advance(double now){int limit=2400;dueEvents();while(simulationTime+1./60<=now&&limit-->0){simulationTime+=1./60;dueEvents();sustain.frame(relationship());for(int phaseIndex=0,phaseCount=phases.size();phaseIndex<phaseCount;phaseIndex++){var p=phases.get(phaseIndex);p.advance();}}batch.expireStoppedTails(sourceNow());}
  float relationship(){var viewer=Minecraft.getInstance().player;return viewer==null?2:viewer==owner||viewer.isAlliedTo(owner)?1:0;}
  private final class Inputs implements NativeSolarMcParticleScene.Inputs {
   @Override public NativeSolarParticleCpu.Inputs cpuInputs(NativeSolarSourceAssets.Cpu cpu,NativeSolarObjectChannels.Snapshot channels,float dt){var values=new HashMap<String,Float>();for(var r:channels.rows())values.put(CHANNEL_HEX.toHexDigits(r.name()),Float.intBitsToFloat(r.value().xBits()));float s=(float)simulationTime;return new NativeSolarParticleCpu.Inputs(Map.of(0,s,1,s),values,Map.of(135,NativeSolarMcFrameBindings.sceneVector135()),resources.math());}
   @Override public NativeSolarSourceInputs.Bounds bounds(NativeSolarSourceAssets.Cpu cpu,List<NativeSolarWork33.Pose> poses){if(poses.isEmpty())return new NativeSolarSourceInputs.Bounds(0,0,0,0);var p=poses.getFirst().positionScale();return new NativeSolarSourceInputs.Bounds(p[0],p[1],p[2],3);}
   @Override public NativeSolarSourceInputs.View camera(){var p=space.positionFromMc(Minecraft.getInstance().gameRenderer.getMainCamera().getPosition());return new NativeSolarSourceInputs.View((float)p.x,(float)p.y,(float)p.z,1);}
   @Override public NativeSolarSourceInputs.OriginalLength originalLength(){return (x,y,z)->resources.math().squareRoot(x*x+y*y+z*z);}
   @Override public float initialSceneScalar(NativeSolarSourceInputs.Bounds b){return NativeSolarSourceInputs.initialSceneScalar(false,null);}
   @Override public int creationFlags(NativeSolarSourceAssets.Cpu cpu,NativeSolarChildActors.Node ignored){return 0;}
   @Override public int ownerViewClass(){return owner==Minecraft.getInstance().getCameraEntity()&&Minecraft.getInstance().options.getCameraType().isFirstPerson()?1:0;}
   @Override public int ownerViewMask(){return 255;}
   @Override public boolean forceVisible(int a,int b){return(a&b&0x78)!=0;}
  }
 }
 static final class Phase implements NativeThermiteSourceTimeline.Host {
  final Cast cast;final int sequence,scope,actorId,ordinal,projectileId,targetId;final double born;
  final NativeThermiteSourceTimeline timeline;final NativeHammerOfSolParticleScene scene;final NativeHammerOfSolAuxiliary auxiliary;final NativeSolarRoutes routes;final NativeTitanSuperAudio audio;
  final Map<Integer,NativeSolarSequenceOwner.Callbacks> callbacks=new LinkedHashMap<>();final Map<Integer,String> rejectedWorks=new LinkedHashMap<>();
  final Map<Integer,String> rejectedGroups;final Map<Integer,List<NativeSolarWork33.Pose>> lastActualRoutes=new LinkedHashMap<>();NativeSolarWork33.Pose ownerPose;boolean stopped;int revision;double previousAge;float initialElapsedSeconds;Vec3 lastPoint,lastDirection,lastVelocity;
  private record Pending(NativeThermiteSourceTimeline.Work work,NativeSolarWorkClock.State clock,float elapsed){}
  private final Map<Integer,Pending> pending=new LinkedHashMap<>();
  Phase(Cast c,int sequence,int scope,double born,int actor,int ordinal,int projectile,int target){cast=c;this.sequence=sequence;this.scope=scope;this.born=born;actorId=actor;this.ordinal=ordinal;projectileId=projectile;targetId=target;
   rejectedGroups=NativeHammerOfSolInputs.blockedGroups(sequence);scene=new NativeHammerOfSolParticleScene(this,c.batch);auxiliary=new NativeHammerOfSolAuxiliary(this);audio=NativeTitanSuperAudio.hammer(this);c.registry.publish(actor,actor+1L,0,0,0,null);
   routes=new NativeSolarRoutes(sequence==0x80C3D634||sequence==0x80C33606?NativeHammerOfSolCastHeldRouteSources.require(sequence):NativeHammerOfSolAttackRouteSources.require(sequence),new NativeSolarRoutes.Inputs(){
    @Override public NativeSolarWork33.Pose ownerPose(){return Objects.requireNonNull(ownerPose);}
    @Override public int entityPoseRevision48(){return revision;}
    @Override public NativeSolarRoutes.Socket bindSocket(int name,int selector){return NativeHammerOfSolSockets.bind(Phase.this,name,selector);}
    @Override public float[] actorAttachmentPosition(){return null;}
    @Override public NativeSolarWork33.Pose sceneInterfacePose(int mode){if(mode!=0)throw new IllegalStateException("Unrecovered source scene-interface mode1 provider");var camera=Minecraft.getInstance().gameRenderer.getMainCamera();var q=camera.rotation();var point=cast.space.positionFromMc(camera.getPosition());return new NativeSolarWork33.Pose(q.x,-q.z,q.y,q.w, (float)point.x,(float)point.y,(float)point.z,1);}
   },resources.math());
   timeline=new NativeThermiteSourceTimeline(Objects.requireNonNull(SEQUENCES.get(sequence)),actor,this);
  }
  void advance(){double age=Math.max(0,cast.simulationTime-born);if(age<=previousAge)return;audio.frame((float)(age-previousAge));previousAge=age;if(stopped)return;
   for(var p:List.copyOf(pending.values()))if(actualPlacementAvailable(p.work)){pending.remove(p.work.index());start(p.work,p.clock,p.elapsed);}
   timeline.advance(NativeSolarGrenadePhaseClock.toSourceTicks(1f/60));if(!timeline.active())stopped=true;
  }
  void stop(){audio.retire();if(stopped)return;for(int selector:List.copyOf(lastActualRoutes.keySet()))poses(selector);stopped=true;timeline.stopAll();pending.clear();}
  List<NativeSolarWork33.Pose> mcPose(){
   if(scope==5)return NativeHammerOfSolFragmentsClient.poses(this);
   if(scope==1||scope==2){if(scope==2&&(!(cast.owner instanceof LivingEntity living)||actionIdentity()<=0||GuardianActionClient.actionInstance(living)!=actionIdentity()||GuardianActionClient.actionKind(living)!=181))return List.of();var held=NativeSkillHeldSourceCapture.current(NativeSkillMeshAssets.View.TP).stream().filter(h->h.ownerId()==cast.id.owner()&&h.inventoryHash()==INVENTORY_HASH&&h.cast()==cast.id.cast()&&h.level()==level&&h.frame()==GuardianPoseSockets.frame()&&(scope!=2||h.actionKind()==181)).findFirst();
    if(held.isEmpty()||!heldSourceActive(cast.id.owner(),cast.id.cast()))return List.of();float[] m=NativeHammerOfSolHeldSource.sourceModelToSourceWorld(held.orElseThrow(),cast.space);var matrix=new Matrix4f().set(m);var q=matrix.getUnnormalizedRotation(new Quaternionf()).normalize();var p=matrix.getTranslation(new Vector3f());var scale=matrix.getScale(new Vector3f());if(!q.isFinite()||!scale.isFinite())return List.of();return List.of(new NativeSolarWork33.Pose(q.x,q.y,q.z,q.w, p.x,p.y,p.z,scale.x));
   }
   if(scope>=3){var release=cast.event(HammerOfSolLifecyclePacket.RELEASE,ordinal);if(release==null||release.projectileId()!=projectileId)return List.of();var contact=cast.event(HammerOfSolLifecyclePacket.CONTACT,ordinal);Vec3 point,direction;
    if(contact!=null&&cast.simulationTime+1e-8>=contact.serverTick()/20.){point=contact.position();direction=contact.direction();}
    else{var actual=level.getEntity(projectileId);if(actual instanceof GuardianSkillProjectileEntity p&&p.inventoryHash()==INVENTORY_HASH&&p.castIdentity()==cast.id.cast()&&p.getOwner()!=null&&p.getOwner().getId()==cast.id.owner()){point=p.getPosition(Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(false));var velocity=p.getDeltaMovement();direction=velocity.lengthSqr()>1e-10?velocity.normalize():release.direction();lastVelocity=velocity;}
     // RELEASE contains the real authority spawn pose. It is valid even if
     // vanilla's tracked entity arrives a frame later; no predicted carrier
     // or fabricated past hand pose is substituted for that real event.
     else{point=lastPoint!=null?lastPoint:release.position();direction=lastDirection!=null?lastDirection:release.direction();}}
    lastPoint=point;lastDirection=direction;var p=cast.space.positionFromMc(point);var d=cast.space.directionFromMc(direction).normalize();var q=d.lengthSqr()>1e-10?new Quaternionf().rotationTo(1,0,0,(float)d.x,(float)d.y,(float)d.z):new Quaternionf();return List.of(new NativeSolarWork33.Pose(q.x,q.y,q.z,q.w, (float)p.x,(float)p.y,(float)p.z,1));
   }
   long identity=actionIdentity();int action=scope==2?181:86;
   if(!(cast.owner instanceof LivingEntity living)||identity<=0||GuardianActionClient.actionInstance(living)!=identity||GuardianActionClient.actionKind(living)!=action)return List.of();
   var point=cast.space.positionFromMc(cast.owner.getPosition(Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(false)));var dir=cast.space.directionFromMc(cast.owner.getLookAngle().multiply(1,0,1)).normalize();var q=dir.lengthSqr()<1e-9?new Quaternionf():new Quaternionf().rotationTo(1,0,0,(float)dir.x,(float)dir.y,(float)dir.z);
   return List.of(new NativeSolarWork33.Pose(q.x,q.y,q.z,q.w, (float)point.x,(float)point.y,(float)point.z,1));
  }
  List<NativeSolarWork33.Pose> poses(int selector){if(stopped)return lastActualRoutes.getOrDefault(selector,List.of());var actual=mcPose();if(actual.isEmpty())return List.of();ownerPose=actual.getFirst();revision++;routes.storeOriginalExternalPose(0,ownerPose);
   var result=routes.refreshed(selector,0,25).stream().filter(r->(r.flags0()&1)!=0&&r.pose()!=null).map(NativeSolarLightView.RoutedPose::pose).toList();if(!result.isEmpty())lastActualRoutes.put(selector,result);return result;
  }
  List<NativeSolarWork33.Pose> particlePoses(int selector,String particle){return poses(selector);}
  HammerOfSolLifecyclePacket actualEvent(){return scope==2?cast.event(HammerOfSolLifecyclePacket.ATTACK,ordinal):scope>=3?cast.event(HammerOfSolLifecyclePacket.RELEASE,ordinal):cast.accepted;}
  long actionIdentity(){var p=actualEvent();return p==null?0:p.actionIdentity();}
  float[] motion(){if(scope==5)return NativeHammerOfSolFragmentsClient.motion(this);Vec3 actual;if(scope<3)actual=cast.owner.getDeltaMovement();else if(stopped||scope>=4)actual=Vec3.ZERO;else{var e=level.getEntity(projectileId);actual=e instanceof GuardianSkillProjectileEntity p&&p.inventoryHash()==INVENTORY_HASH&&p.castIdentity()==cast.id.cast()?p.getDeltaMovement():lastVelocity;if(actual==null)throw new IllegalStateException("Actual carrier velocity unavailable; no guessed launch speed");}var v=cast.space.vectorFromMc(actual.scale(20));return new float[]{(float)v.x,(float)v.y,(float)v.z,0};}
  NativeSolarObjectChannels.Snapshot channels(){var rows=new ArrayList<NativeSolarObjectChannels.Row>();float relation=cast.relationship();rows.add(new NativeSolarObjectChannels.Row(0xE729F6E8,bits(relation)));if(scope>=3){rows.add(new NativeSolarObjectChannels.Row(0xDC44E70B,bits(cast.owner==Minecraft.getInstance().player?1f:0f)));rows.add(new NativeSolarObjectChannels.Row(0x4474A41E,bits(cast.materialBudgetFraction())));}NativeHammerOfSolInputs.append(this,rows);return NativeSolarObjectChannels.writeOriginal(rows);}
  @Override public float scalar(int key){return Float.intBitsToFloat(channels().originalOp92(key).xBits());}
  @Override public float selectDuration(NativeThermiteSourceTimeline.Work work,float authored){return authored;}
  private boolean actualPlacementAvailable(NativeThermiteSourceTimeline.Work work){if(work.kind()!=4)return !mcPose().isEmpty();var data=cast.batch.sourceDefinition(sequence,work.index());for(var row:data.particles())for(int selector:row.selectors())if(poses(selector).isEmpty())return false;return true;}
  @Override public void start(NativeThermiteSourceTimeline.Work work,NativeSolarWorkClock.State clock,float elapsed){
   if(sequence==0x80C3D664&&scope==4&&work.kind()==16&&(work.index()==7||work.index()==8)){NativeHammerOfSolFragmentsClient.request(this,work.index());return;}
   if(NativeHammerOfSolInputs.needsUnrecoveredInput(sequence,work.index())){rejectedWorks.put(work.index(),"Native named producer unavailable; source Work not presented, no zero input");return;}
   if(work.kind()==4){if(!NativeHammerOfSolInputs.admitParticle(sequence,work.index())){rejectedWorks.put(work.index(),"Outside explicit own initial/held source subset");return;}if(!actualPlacementAvailable(work)){pending.put(work.index(),new Pending(work,clock,elapsed));return;}
    var cb=callbacks.get(work.index());if(cb==null){
     var def=cast.batch.sourceDefinition(sequence,work.index());cb=cast.batch.createWork(def,clock,scene).callbacks();callbacks.put(work.index(),cb);}cb.start08(work.index(),clock,elapsed);
   }else if(work.kind()==6){var cb=callbacks.computeIfAbsent(work.index(),k->audio.create(work.index()));if(cb.hasStart08())cb.start08(work.index(),clock,elapsed);}
   else if(work.kind()==23||work.kind()==33||work.kind()==39){var cb=callbacks.computeIfAbsent(work.index(),k->auxiliary.create(work,clock));if(cb.hasStart08())cb.start08(work.index(),clock,elapsed);}
   else rejectedWorks.put(work.index(),"No original business/runtime callback asserted by this MC visual host");
  }
  @Override public void end(NativeThermiteSourceTimeline.Work work,NativeSolarWorkClock.State clock){pending.remove(work.index());var cb=callbacks.get(work.index());if(cb!=null&&cb.hasEnd10())cb.end10(work.index(),clock);if(work.kind()==4)cast.batch.stopMcWork(this,work.index());}
  @Override public void stop(NativeThermiteSourceTimeline.Work work,NativeSolarWorkClock.State clock){pending.remove(work.index());var cb=callbacks.get(work.index());if(cb!=null&&cb.hasStop18())cb.stop18(work.index(),clock);if(work.kind()==4)cast.batch.stopMcWork(this,work.index());}
  @Override public void update(NativeThermiteSourceTimeline.Work work,NativeSolarWorkClock.State clock,float dt){
   if(sequence==0x80C3D664&&scope==4&&work.index()==0&&work.kind()==29){
    // This source Work waits for an asynchronous authority operation. Complete
    // only from this actual carrier's returned own MC region event; this does
    // not provide the native recipient/business interfaces or open their gates.
    var contact=cast.event(HammerOfSolLifecyclePacket.CONTACT,ordinal);
    var done=cast.event(HammerOfSolLifecyclePacket.REGION_COMPLETED,ordinal);
    if(contact!=null&&done!=null&&contact.projectileId()==projectileId&&done.projectileId()==projectileId
       &&done.serverTick()>=contact.serverTick()&&born==contact.serverTick()/20.
       &&cast.simulationTime+1e-8>=done.serverTick()/20.)clock.remainingTicks=0;
   }
   var cb=callbacks.get(work.index());if(cb!=null&&cb.hasTick30())cb.tick30(work.index(),clock,dt);}
  @Override public void visibility(NativeThermiteSourceTimeline.Work work,NativeSolarWorkClock.State clock,boolean value){var cb=callbacks.get(work.index());if(cb!=null&&cb.hasVisibility48())cb.visibility48(work.index(),clock,value);}
  @Override public void completed(){}
 }
 private static NativeSolarNamedGraph.Vec4 bits(float v){int b=Float.floatToRawIntBits(v);return new NativeSolarNamedGraph.Vec4(b,b,b,b);}
 private static long key(int a,int b){return Integer.toUnsignedLong(a)<<32|Integer.toUnsignedLong(b);}
 private static int hex(String value){return Integer.parseUnsignedInt(value,16);}
 private static boolean finite(Vec3 p){return Double.isFinite(p.x)&&Double.isFinite(p.y)&&Double.isFinite(p.z);}
 private NativeHammerOfSolPresentation(){}
}
