package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.ability.NativeSkillMetric;
import com.atlanticpho.destiny2mod.ability.NativeSolarGrenadePhaseClock;
import com.atlanticpho.destiny2mod.ability.NativeSolarNamedGraph;
import com.atlanticpho.destiny2mod.client.NativeSkillClientClock;
import com.google.gson.JsonObject;
import java.io.IOException;
import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

/** Own paid119 CAST scene. A declared layer and a supplied runtime input are
 * separate admission conditions; the roaming association lives until END. */
public final class NativeBurningMaulPresentation {
    private static final java.util.HexFormat CHANNEL_HEX=java.util.HexFormat.of().withUpperCase();
 private record Event(int phase,int owner,long cast,long tick,long published,Vec3 position,Vec3 forward){}
 private static final Map<NativeSolarGrenadeOwner.Identity,List<Event>> EVENTS=new LinkedHashMap<>();
 private static final Map<NativeSolarGrenadeOwner.Identity,List<com.atlanticpho.destiny2mod.network.BurningMaulActorPacket>> ACTORS=new LinkedHashMap<>();
 private static final Map<NativeSolarGrenadeOwner.Identity,List<com.atlanticpho.destiny2mod.network.BurningMaulWavePacket>> WAVES=new LinkedHashMap<>();
 private static final Map<NativeSolarGrenadeOwner.Identity,Cast> CASTS=new LinkedHashMap<>();
 private static final Map<NativeSolarGrenadeOwner.Identity,String> RETIRED=new LinkedHashMap<>();
 private static final Map<Integer,JsonObject> WORK_INPUTS=new LinkedHashMap<>();
 private static final Map<Integer,NativeThermiteSourceTimeline.Plan> PLANS=new LinkedHashMap<>();
 private static final Map<Integer,Integer> DYNAMIC=new LinkedHashMap<>();
 private static final Map<Long,JsonObject> SETTERS=new LinkedHashMap<>();
 private static NativeSolarGrenadeFactory.Resources resources;private static ClientLevel level;
 public static boolean enabled(){return NativeBurningMaulSourceAssetPins.RUNTIME_ADMITTED;}
 static void install(NativeSolarGrenadeFactory.Resources r)throws IOException{
        resources=r;
    }
    static void prepareSources(NativeSolarSourceAssets assets)throws IOException {
        if(!enabled())return;
        loadSource(assets);
    }
    static void retireSources(){WORK_INPUTS.clear();PLANS.clear();DYNAMIC.clear();SETTERS.clear();}
 static void loadSource(NativeSolarSourceAssets assets)throws IOException {
  WORK_INPUTS.clear();PLANS.clear();DYNAMIC.clear();SETTERS.clear();
  var SEQUENCES=new LinkedHashMap<Integer,JsonObject>();
        var sequence=assets.installationParameter("burning_maul_timeline").getAsJsonArray("sequences").get(0).getAsJsonObject();

  for(var value:assets.parameter("burning_maul_work_inputs").getAsJsonArray("works")){var row=value.getAsJsonObject();WORK_INPUTS.put(row.get("work").getAsInt(),row);}
  assets.installEmitters("burning_maul_emitters",(seq,work)->{var requirement=particleRequirement(seq,work);return requirement==null||!requirement.get("withheld_for_missing_named_inputs").getAsBoolean();},"burning_maul_geometry");
  var sustain=assets.parameter("burning_maul_sustain");
        for(var value:sustain.getAsJsonArray("works"))assets.registerParticleWork(value.getAsJsonObject());
  NativeBurningMaulMode2Inputs.install(assets);
  SEQUENCES.put(0x80C3B374,sequence);
  for(var v:assets.parameter("burning_maul_contact_timeline").getAsJsonArray("sequences")){var row=v.getAsJsonObject();SEQUENCES.put(hex(row.get("sequence").getAsString()),row);}
  assets.installEmitters("burning_maul_contact_emitters","burning_maul_contact_geometry");
  var dynamic=assets.parameter("burning_maul_contact_dynamic");
  int resolved=hex(dynamic.get("resolved_resource_for_all_bitsets").getAsString());
  DYNAMIC.put(0,resolved);
  assets.registerDynamicParticleCandidates(hex(dynamic.get("sequence").getAsString()),dynamic.get("slot").getAsInt(),dynamic.getAsJsonArray("candidates"));
  for(var v:assets.parameter("burning_maul_windup_timeline").getAsJsonArray("sequences")){var row=v.getAsJsonObject();SEQUENCES.put(hex(row.get("sequence").getAsString()),row);}
  for(var v:assets.parameter("burning_maul_windup_setters").getAsJsonArray("works")){var row=v.getAsJsonObject();
   SETTERS.put(key(hex(row.get("sequence").getAsString()),row.get("work").getAsInt()),row);
  }
  for(var v:assets.parameter("burning_maul_attack_fx_timeline").getAsJsonArray("sequences")){var row=v.getAsJsonObject();SEQUENCES.put(hex(row.get("sequence").getAsString()),row);}
  assets.installEmitters("burning_maul_attack_fx_emitters","burning_maul_attack_fx_geometry");
  var waveDynamic=assets.parameter("burning_maul_attack_fx_dynamic");
  var candidates=waveDynamic.getAsJsonArray("entries").get(0).getAsJsonObject().getAsJsonArray("candidates");
  assets.registerDynamicParticleCandidates(hex(waveDynamic.get("sequence").getAsString()),waveDynamic.getAsJsonArray("entries").get(0).getAsJsonObject().get("index").getAsInt(),candidates);
  for(var v:assets.installationParameter("burning_maul_terminal_timeline").getAsJsonArray("sequences")){var row=v.getAsJsonObject();SEQUENCES.put(hex(row.get("sequence").getAsString()),row);}
  var terminalWorks=new LinkedHashSet<Integer>();
  for(String parameter : List.of("burning_maul_terminal_emitters","burning_maul_terminal_group_emitters")) {
   for(var row : assets.emitterDefinitions(parameter)) {
    int work=row.workIndex();
    terminalWorks.add(work);
   }
  }
  for(var entry:SEQUENCES.entrySet()){
      int tag=entry.getKey();var source=entry.getValue();
      if(tag==0x80C3B374)source=NativeBurningMaulSelection.visibleTimeline(source);
      PLANS.put(tag,tag==0x80C3B48B?NativeBurningMaulTerminalSelection.prepare(source,terminalWorks)
            :new NativeThermiteSourceTimeline.Plan(source));
  }
  NativeBurningMaulRouteSources.install(assets);NativeBurningMaulAuxiliary.lightDefinitions(assets);
 }
 static JsonObject particleRequirement(int sequence,int work){
  return sequence==0x80C3B374&&work!=44&&work!=45&&!NativeBurningMaulMode2Inputs.admits(work)?Objects.requireNonNull(WORK_INPUTS.get(work)):null;
 }
 static void clear(){for(var c:CASTS.values())c.close();CASTS.clear();EVENTS.clear();ACTORS.clear();WAVES.clear();RETIRED.clear();resources=null;level=null;}
 private static void sync(){var actual=Minecraft.getInstance().level;if(actual!=level){for(var c:CASTS.values())c.close();CASTS.clear();EVENTS.clear();ACTORS.clear();WAVES.clear();RETIRED.clear();level=actual;}}
 /** Packet adapter phases: CAST0, CAST_END1, END2, STOP3, actual paid HELD4.
  * Only HELD witnesses the paid release; CAST_END remains the short clip end. */
 public static void receive(int phase,int owner,long cast,long serverTick,long publishedTick,Vec3 position,Vec3 forward){
  if(!enabled())return;sync();if(level==null||phase<0||phase>4||owner<0||cast<=0||serverTick<0||publishedTick<serverTick||!finite(position)||!finite(forward))return;
  var id=new NativeSolarGrenadeOwner.Identity(owner,cast);if(RETIRED.containsKey(id))return;
  if(phase==0&&!NativeSkillClientClock.bind(owner,cast,serverTick,publishedTick,NativeBurningMaulPresentation.class,()->EVENTS.containsKey(id)))return;
  if(NativeSkillClientClock.bound(owner,cast))NativeSkillClientClock.observePublication(owner,cast,publishedTick);
  if(!EVENTS.containsKey(id)&&EVENTS.size()>=256)retire(EVENTS.keySet().iterator().next(),"capacity");
  var list=EVENTS.computeIfAbsent(id,k->new ArrayList<>());if(list.stream().noneMatch(e->e.phase==phase&&e.tick==serverTick))list.add(new Event(phase,owner,cast,serverTick,publishedTick,position,forward));
 }
 public static void receiveActor(com.atlanticpho.destiny2mod.network.BurningMaulActorPacket p){
  if(!enabled())return;sync();if(level==null||!(p.stage()==com.atlanticpho.destiny2mod.network.BurningMaulActorPacket.FEEDBACK&&p.definition()==0x80D9087A
      ||p.stage()==com.atlanticpho.destiny2mod.network.BurningMaulActorPacket.START&&(p.action()==183&&p.definition()==0x80C2F312||p.action()==185&&p.definition()==0x80C2F32B)
      ||p.stage()==com.atlanticpho.destiny2mod.network.BurningMaulActorPacket.HIT&&(p.action()==182&&p.definition()==0x80C2F30B||p.action()==184&&p.definition()==0x80C2F325)))return;
  var id=new NativeSolarGrenadeOwner.Identity(p.ownerId(),p.cast());if(RETIRED.containsKey(id))return;
  if(NativeSkillClientClock.bound(p.ownerId(),p.cast()))NativeSkillClientClock.observePublication(p.ownerId(),p.cast(),p.serverPublishedTick());
  if(!ACTORS.containsKey(id)&&ACTORS.size()>=256)return;
  var list=ACTORS.computeIfAbsent(id,k->new ArrayList<>());
  if(list.stream().noneMatch(e->e.attack()==p.attack()&&e.stage()==p.stage()&&e.definition()==p.definition()&&e.ordinal()==p.ordinal())){list.add(p);var current=CASTS.get(id);if(current!=null)current.pendingActors.add(p);}
 }
 public static void receiveWave(com.atlanticpho.destiny2mod.network.BurningMaulWavePacket packet){
  if(!enabled()||!packet.valid())return;sync();if(level==null)return;
  var id=new NativeSolarGrenadeOwner.Identity(packet.ownerId(),packet.cast());if(RETIRED.containsKey(id))return;
  if(NativeSkillClientClock.bound(id.owner(),id.cast()))NativeSkillClientClock.observePublication(id.owner(),id.cast(),packet.serverPublishedTick());
  if(!WAVES.containsKey(id)&&WAVES.size()>=256)return;var rows=WAVES.computeIfAbsent(id,k->new ArrayList<>());
  if(rows.stream().noneMatch(p->p.attack()==packet.attack()&&p.stage()==packet.stage()&&p.ordinal()==packet.ordinal()&&p.sourceAgeSeconds()==packet.sourceAgeSeconds())){
        rows.add(packet);
        var current=CASTS.get(id);
        if(current!=null){
            current.pendingWaves.add(packet);
            var track=current.movingWaves.get(packet.attack());
            if(track!=null)track.add(packet);
        }
    }
 }
 /** Interpolate only between real authority samples. The source moving getter
  * is transported separately from geometry and is never normalized to one. */
 static final class WaveTrack {
  final Cast cast;final long attack;final double born;
  WaveTrack(Cast cast,com.atlanticpho.destiny2mod.network.BurningMaulWavePacket p){this.cast=cast;attack=p.attack();born=p.sourceBornTick()/20.;for(var packet:WAVES.getOrDefault(cast.id,List.of()))add(packet);}
  final List<com.atlanticpho.destiny2mod.network.BurningMaulWavePacket> samples=new ArrayList<>();
    void add(com.atlanticpho.destiny2mod.network.BurningMaulWavePacket p){
        if(p.attack()!=attack||p.stage()==2)return;
        int i=samples.size();
        while(i>0&&samples.get(i-1).sourceAgeSeconds()>p.sourceAgeSeconds())i--;
        samples.add(i,p);
    }
    com.atlanticpho.destiny2mod.network.BurningMaulWavePacket at(){var selected=samples.getFirst();for(var p:samples)if(born+p.sourceAgeSeconds()<=cast.simulationTime+1e-7)selected=p;return selected;}
  boolean stopped(){var p=at();return p.stage()==3&&born+p.sourceAgeSeconds()<=cast.simulationTime+1e-7;}
  NativeSolarWork33.Pose pose(){var before=at();var after=before;for(var p:samples)if(p.sourceAgeSeconds()>before.sourceAgeSeconds()){after=p;break;}
   double span=after.sourceAgeSeconds()-before.sourceAgeSeconds();double blend=span>0?Math.clamp((cast.simulationTime-born-before.sourceAgeSeconds())/span,0d,1d):0;
   return cast.actorPose(before.position().lerp(after.position(),blend),before.forward(),before.normal());
  }
  float[] motion(){if(stopped())return new float[4];var before=at();var after=before;for(var p:samples)if(p.sourceAgeSeconds()>before.sourceAgeSeconds()){after=p;break;}
   if(after==before)for(var p:samples)if(p.sourceAgeSeconds()<after.sourceAgeSeconds())before=p;
   double dt=after.sourceAgeSeconds()-before.sourceAgeSeconds();var v=dt>1e-8?cast.space.vectorFromMc(after.position().subtract(before.position()).scale(1/dt)):Vec3.ZERO;
   return new float[]{(float)v.x,(float)v.y,(float)v.z,0};
  }
 }

 static String diagnosticRetirement(NativeSolarGrenadeOwner.Identity id){return RETIRED.get(id);}
 static boolean hasActiveMcSurface(AbstractClientPlayer player){return CASTS.values().stream().anyMatch(c->c.owner==player&&c.phases.stream().anyMatch(p->!p.materials.isEmpty()));}
 record BodyOverlay(Cast cast,int sequence,int work,int sourceStage,String material,Map<String,float[]> inputs){}
 static List<BodyOverlay> bodyOverlays(AbstractClientPlayer player){var out=new ArrayList<BodyOverlay>();for(var c:CASTS.values())if(c.owner==player)for(var p:c.phases)for(var e:p.materials.entrySet()){
  var clock=e.getValue();var values=new LinkedHashMap<String,float[]>();for(var channel:p.channels().rows())values.put(CHANNEL_HEX.toHexDigits(channel.name()),new float[]{Float.intBitsToFloat(channel.value().xBits()),Float.intBitsToFloat(channel.value().yBits()),Float.intBitsToFloat(channel.value().zBits()),Float.intBitsToFloat(channel.value().wBits())});
  float age=clock.selectedDuration>0?Math.clamp(1-NativeSolarWorkClock.ticksToSeconds(clock.remainingTicks)/clock.selectedDuration,0,1):0;
  NativeSolarMcFrameBindings.scalar(values,"44:0:float",age);NativeSolarMcFrameBindings.scalar(values,"44:1:float",1);
  var inputs=values;
  out.add(new BodyOverlay(c,p.sequence,e.getKey(),7,"80A5A8D3",inputs));
  out.add(new BodyOverlay(c,p.sequence,e.getKey(),8,"80C36A7B",inputs));
 }return out;}
 private static void retire(NativeSolarGrenadeOwner.Identity id,String reason){var c=CASTS.remove(id);if(c!=null)c.close();EVENTS.remove(id);ACTORS.remove(id);WAVES.remove(id);RETIRED.put(id,reason);while(RETIRED.size()>512)RETIRED.remove(RETIRED.keySet().iterator().next());}
 static List<Cast> liveCasts(float partial){
        if(CASTS.isEmpty()&&EVENTS.isEmpty())return List.of();
  if(!enabled()||resources==null)return List.of();sync();if(level==null)return List.of();
  for(var row:List.copyOf(EVENTS.entrySet())){
   var accepted=row.getValue().stream().filter(e->e.phase==0).min(Comparator.comparingLong(Event::tick)).orElse(null);if(accepted==null)continue;
   var owner=level.getEntity(row.getKey().owner());var old=CASTS.get(row.getKey());
   if(old!=null&&(old.owner.isRemoved()||!old.owner.isAlive()||old.owner.level()!=level)){retire(row.getKey(),"owner_removed");continue;}
   if(owner==null)continue;if(owner.isRemoved()||!owner.isAlive()){retire(row.getKey(),"owner_removed");continue;}
   var frame=NativeSkillClientClock.frame(row.getKey().owner(),row.getKey().cast(),partial);
   var c=old;
   if(c==null){c=new Cast(row.getKey(),owner,accepted,frame.serverSeconds());CASTS.put(row.getKey(),c);}
   c.clockFrame=frame;c.admit(row.getValue());c.advance(frame.serverSeconds());
   if(c.drained())retire(c.id,"source_tail_retired");
   else if(c.ended!=null&&frame.serverSeconds()>c.ended.tick/20.+30)retire(c.id,"source_tail_watchdog");
  }
  return List.copyOf(CASTS.values());
 }
 static final class Cast implements NativeSolarMcParticleCollector.Source {
  final NativeSolarGrenadeOwner.Identity id;final Entity owner;final NativeSolarMcSpace space;final Event accepted;
  final NativeBurningMaulParticleScene.Batch batch;final NativeSolarWorkClock.SharedRandom random;
  final List<Phase> phases=new ArrayList<>();final com.atlanticpho.destiny2mod.ability.NativeSolarActorState.Registry registry=new com.atlanticpho.destiny2mod.ability.NativeSolarActorState.Registry();
  final List<com.atlanticpho.destiny2mod.network.BurningMaulActorPacket> pendingActors=new ArrayList<>();
  final List<com.atlanticpho.destiny2mod.network.BurningMaulWavePacket> pendingWaves=new ArrayList<>();
  final Set<String> terminals=new HashSet<>();
  final Map<Long,WaveTrack> movingWaves=new LinkedHashMap<>();
  final NativeSolarMcParticleScene.Inputs inputs=new Inputs();final NativeBurningMaulSourceParameters.State parameters=new NativeBurningMaulSourceParameters.State();final NativeBurningMaulMode2Inputs.State mode2Inputs=new NativeBurningMaulMode2Inputs.State();NativeSkillClientClock.FrameTime clockFrame;double simulationTime;Event ended,castEnded,released;
  Cast(NativeSolarGrenadeOwner.Identity id,Entity owner,Event accepted,double now){this.id=id;this.owner=owner;this.accepted=accepted;space=new NativeSolarMcSpace(accepted.position,NativeSkillMetric.SOURCE_UNITS_PER_BLOCK);simulationTime=Math.max(accepted.tick/20.,now);admit(EVENTS.getOrDefault(id,List.of()));pendingActors.addAll(ACTORS.getOrDefault(id,List.of()));pendingWaves.addAll(WAVES.getOrDefault(id,List.of()));random=new NativeSolarWorkClock.SharedRandom((int)(id.cast()^id.owner()));batch=new NativeBurningMaulParticleScene.Batch(resources.assets(),()->{random.originalNextUpper16();return random.state();},id);registry.publish(0,1,0,-1,0,null);var phase=new Phase(this,accepted.tick/20.);phases.add(phase);phase.timeline.start((float)Math.max(0,simulationTime-phase.born));}
  NativeSolarGrenadeFactory.Resources resource(){return resources;}NativeSolarMcSpace space(){return space;}
  int viewerActor(){return owner==Minecraft.getInstance().player?0:-1;}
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
  long sourceNow(){return NativeSolarGrenadePhaseClock.toSourceTicks((float)simulationTime);}
  @Override public NativeSolarGrenadeOwner.Identity identity(){return id;}@Override public NativeSkillParticleBatch particles(){return batch;}
  @Override public float frameDeltaSeconds(float ignored){return clockFrame.deltaSeconds();}@Override public double frameSeconds(double ignored){return clockFrame.serverSeconds();}
  @Override public void refreshParticlePlacements(){batch.refreshPlacements();}
  void admit(List<Event> events){if(ended==null)ended=events.stream().filter(e->e.phase==2||e.phase==3).min(Comparator.comparingLong(Event::tick)).orElse(null);if(castEnded==null)castEnded=events.stream().filter(e->e.phase==1).findFirst().orElse(null);if(released==null)released=events.stream().filter(e->e.phase==4).min(Comparator.comparingLong(Event::tick)).orElse(null);}
  /** Original B05580 reads the signed enum, never a normalized strength.
   * MC adapter: paid CAST1 -> real successful release2 -> actual END/STOP0. */
  int mode6F0(){if(ended!=null&&simulationTime>=ended.tick/20.)return 0;return released!=null&&simulationTime>=released.tick/20.?2:1;}
  void admitActors(){for(var it=pendingActors.iterator();it.hasNext();){var packet=it.next();
   if(simulationTime<packet.serverTick()/20.)continue;
   it.remove();
   if(ended!=null&&packet.serverTick()>ended.tick)continue;
   var actual=actorPose(packet.position(),packet.forward(),packet.normal());
   int seq=switch(packet.definition()){case 0x80D9087A->0x80D918A8;case 0x80C2F312->0x80C3B40E;case 0x80C2F32B->0x80C3B4A2;case 0x80C2F30B->0x80C3B408;case 0x80C2F325->0x80C3B4A1;default->throw new IllegalStateException("Unselected Maul actor definition");};
   boolean follow=packet.stage()==com.atlanticpho.destiny2mod.network.BurningMaulActorPacket.START||packet.stage()==com.atlanticpho.destiny2mod.network.BurningMaulActorPacket.HIT;
   var p=new Phase(this,packet.serverTick()/20.,seq,phases.size(),follow?()->actorPose(owner.getPosition(Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(false)),owner.getLookAngle(),new Vec3(0,1,0)):null,follow?null:actual);p.sourceAction=packet.action();p.sourceAttack=packet.attack();phases.add(p);
   p.timeline.start((float)Math.max(0,simulationTime-p.born));
  }}
  void admitWaves(){for(var it=pendingWaves.iterator();it.hasNext();){var packet=it.next();
   double at=packet.sourceBornTick()/20.+packet.sourceAgeSeconds();if(simulationTime+1e-7<at)continue;
    it.remove();
   if(packet.stage()==com.atlanticpho.destiny2mod.network.BurningMaulWavePacket.DISTANCE&&packet.ordinal()==5){
    if(!terminals.add("terminal:"+packet.attack()+":"+packet.ordinal()))continue;
    var actual=actorPose(packet.position(),packet.forward(),packet.normal());var phase=new Phase(this,at,0x80C3B48B,phases.size(),null,actual);phase.sourceAction=185;phase.sourceAttack=packet.attack();phases.add(phase);phase.timeline.start((float)Math.max(0,simulationTime-at));continue;
   }
   if(packet.stage()!=com.atlanticpho.destiny2mod.network.BurningMaulWavePacket.BORN)continue;
   if(movingWaves.containsKey(packet.attack()))continue;
   if(ended!=null&&at>ended.tick/20.)continue;
   var track=new WaveTrack(this,packet);movingWaves.put(packet.attack(),track);
   var phase=new Phase(this,track.born,0x80C3B41E,phases.size(),track::pose,null);phase.sourceAction=185;phase.sourceAttack=packet.attack();phase.wave=track;phases.add(phase);
   phase.timeline.start((float)Math.max(0,simulationTime-phase.born));
  }}
  NativeSolarWork33.Pose actorPose(Vec3 at,Vec3 forward,Vec3 normal){
   var p=space.positionFromMc(at);var z=space.directionFromMc(normal).normalize();var x=space.directionFromMc(forward);x=x.subtract(z.scale(x.dot(z)));
   if(x.lengthSqr()<1e-12){x=Math.abs(z.x)<.8?new Vec3(1,0,0):new Vec3(0,1,0);x=x.subtract(z.scale(x.dot(z)));}x=x.normalize();var y=z.cross(x).normalize();
   var q=new org.joml.Quaternionf().setFromNormalized(new org.joml.Matrix3f((float)x.x,(float)x.y,(float)x.z,(float)y.x,(float)y.y,(float)y.z,(float)z.x,(float)z.y,(float)z.z));
   return new NativeSolarWork33.Pose(q.x,q.y,q.z,q.w, (float)p.x,(float)p.y,(float)p.z,1);
  }
  void advance(double now){int limit=7200;while(simulationTime+1./60<=now&&limit-->0){simulationTime+=1./60;if(!pendingActors.isEmpty())admitActors();if(!pendingWaves.isEmpty())admitWaves();for(var p:phases)p.advance();if(ended!=null&&simulationTime>=ended.tick/20.)for(var p:phases)p.stop();}batch.expireStoppedTails(sourceNow());}
  boolean drained(){return ended!=null&&simulationTime>=ended.tick/20.&&batch.empty()&&phases.stream().allMatch(p->!p.timeline.active()&&p.auxiliary.released()&&p.audio.idle());}
  void close(){for(var p:phases){p.stop();p.audio.close();}batch.clearMcWorld();}
  float relationship(){var viewer=Minecraft.getInstance().player;return viewer==null?2:viewer==owner||viewer.isAlliedTo(owner)?1:0;}
  private final class Inputs implements NativeSolarMcParticleScene.Inputs {
   @Override public NativeSolarParticleCpu.Inputs cpuInputs(NativeSolarSourceAssets.Cpu cpu,NativeSolarObjectChannels.Snapshot channels,float dt){var named=new LinkedHashMap<String,Float>();for(var r:channels.rows())named.put(CHANNEL_HEX.toHexDigits(r.name()),Float.intBitsToFloat(r.value().xBits()));float s=(float)simulationTime;return new NativeSolarParticleCpu.Inputs(Map.of(0,s,1,s),named,Map.of(135,NativeSolarMcFrameBindings.sceneVector135()),resources.math());}
   @Override public NativeSolarSourceInputs.Bounds bounds(NativeSolarSourceAssets.Cpu cpu,List<NativeSolarWork33.Pose> poses){var p=poses.isEmpty()?new float[4]:poses.getFirst().positionScale();var box=owner.getBoundingBox();double x=box.getXsize(),y=box.getYsize(),z=box.getZsize();float radius=(float)(Math.sqrt(x*x+y*y+z*z)*.5*space.unitsPerBlock());return new NativeSolarSourceInputs.Bounds(p[0],p[1],p[2],radius);}
   @Override public NativeSolarSourceInputs.View camera(){var p=space.positionFromMc(Minecraft.getInstance().gameRenderer.getMainCamera().getPosition());return new NativeSolarSourceInputs.View((float)p.x,(float)p.y,(float)p.z,1);}
   @Override public NativeSolarSourceInputs.OriginalLength originalLength(){return(x,y,z)->resources.math().squareRoot(x*x+y*y+z*z);}
   @Override public float initialSceneScalar(NativeSolarSourceInputs.Bounds b){return NativeSolarSourceInputs.initialSceneScalar(false,null);}
   //MC envelope: no host compound/bounds merge request. Original CPU44 bits
   //are independently copied by the allocator; this0 is not native live state.
   @Override public int creationFlags(NativeSolarSourceAssets.Cpu cpu,NativeSolarChildActors.Node ignored){return 0;}
   @Override public int ownerViewClass(){return owner==Minecraft.getInstance().getCameraEntity()&&Minecraft.getInstance().options.getCameraType().isFirstPerson()?1:0;}
   @Override public int ownerViewMask(){return 255;}@Override public boolean forceVisible(int a,int b){return(a&b&0x78)!=0;}
  }
 }
 static final class Phase implements NativeThermiteSourceTimeline.Host {
  final Cast cast;final int sequence,scope,actorId;final double born;double advancedThrough;
  final java.util.function.Supplier<NativeSolarWork33.Pose> placement;
  final NativeSolarWork33.Pose fixedPose;
  final NativeThermiteSourceTimeline timeline;final NativeBurningMaulParticleScene scene;final NativeBurningMaulAuxiliary auxiliary;final NativeSolarRoutes routes;final NativeTitanSuperAudio audio;
  final Map<Integer,NativeSolarSequenceOwner.Callbacks> callbacks=new LinkedHashMap<>();final Map<Integer,String> rejectedWorks=new LinkedHashMap<>();
  final Map<Integer,NativeSolarWorkClock.State> pending=new LinkedHashMap<>(),materials=new LinkedHashMap<>();NativeSolarWork33.Pose ownerPose;int revision,sourceAction;long sourceAttack;WaveTrack wave;boolean stopped;
  final Set<Integer> boundSetters=new HashSet<>();final Map<Integer,NativeSolarObjectChannels.Row> parameterWrites=new LinkedHashMap<>();
  Phase(Cast c,double born){this(c,born,0x80C3B374,0,null,null);}
  Phase(Cast c,double born,int selectedSequence,int phaseScope,java.util.function.Supplier<NativeSolarWork33.Pose> placement,NativeSolarWork33.Pose fixedPose){this.fixedPose=fixedPose;cast=c;this.born=born;advancedThrough=c.simulationTime;sequence=selectedSequence;scope=phaseScope;actorId=phaseScope+1;this.placement=placement;c.registry.publish(actorId,actorId+1L,0,0,0,null);scene=new NativeBurningMaulParticleScene(this,c.batch);auxiliary=new NativeBurningMaulAuxiliary(this);
   audio=NativeTitanSuperAudio.maul(this);routes=new NativeSolarRoutes(NativeBurningMaulRouteSources.require(sequence),new NativeSolarRoutes.Inputs(){@Override public NativeSolarWork33.Pose ownerPose(){return Objects.requireNonNull(ownerPose);}@Override public int entityPoseRevision48(){return revision;}@Override public NativeSolarRoutes.Socket bindSocket(int name,int selector){return NativeBurningMaulSockets.bind(Phase.this,name,selector);}@Override public float[] actorAttachmentPosition(){return null;}},resources.math());
   timeline=new NativeThermiteSourceTimeline(PLANS.get(sequence),(int)c.id.cast(),this);
  }
  void advance(){if(cast.simulationTime<=advancedThrough+1e-9)return;float elapsed=(float)(cast.simulationTime-advancedThrough);advancedThrough=cast.simulationTime;audio.frame(elapsed);if(stopped)return;if(wave!=null&&wave.stopped()){stop();return;}for(var e:List.copyOf(pending.entrySet()))if(!posesForWork(e.getKey()).isEmpty()){pending.remove(e.getKey());startWork4(e.getKey(),e.getValue());}timeline.advance(NativeSolarGrenadePhaseClock.toSourceTicks(1f/60));if(!timeline.active())stopped=true;}
  void stop(){audio.retire();if(stopped)return;stopped=true;pending.clear();timeline.stopAll();}
  List<NativeSolarWork33.Pose> mcPose(){return List.of(fixedPose!=null?fixedPose:placement==null?NativeBurningMaulSockets.root(this):Objects.requireNonNull(placement.get(),"Actual Maul actor pose required"));}
  List<NativeSolarWork33.Pose> poses(int selector){ownerPose=mcPose().getFirst();revision++;return routes.refreshed(selector,0,25).stream().filter(r->(r.flags0()&1)!=0).map(r->Objects.requireNonNull(r.pose())).toList();}
  List<NativeSolarWork33.Pose> particlePoses(int selector,String particle){return poses(selector);}
  List<NativeSolarWork33.Pose> posesForWork(int work){if(sequence==0x80C3B374&&NativeBurningMaulMode2Inputs.admits(work)&&!cast.mode2Inputs.available(cast))return List.of();var r=cast.batch.sourceDefinition(sequence,work);for(var e:r.particles())for(int selector:e.selectors())if(poses(selector).isEmpty())return List.of();return mcPose();}
  float[] motion(){if(wave!=null)return wave.motion();var v=placement==null?cast.space.vectorFromMc(cast.owner.getDeltaMovement().scale(20)):Vec3.ZERO;return new float[]{(float)v.x,(float)v.y,(float)v.z,0};}
  int dynamicParticle(int index){if(sequence==0x80C3B41E&&index==0)return 0x80C338E3;if(sequence!=0x80D918A8)throw new IllegalArgumentException("No actual dynamic source for this Maul sequence");return Objects.requireNonNull(DYNAMIC.get(index),"Unknown Maul dynamic index");}
  NativeSolarObjectChannels.Snapshot channels(){int value=Float.floatToRawIntBits(cast.relationship());var rows=new ArrayList<NativeSolarObjectChannels.Row>();rows.add(new NativeSolarObjectChannels.Row(0xE729F6E8,new NativeSolarNamedGraph.Vec4(value,value,value,value)));if(sequence==0x80C3B48B){
   var viewer=Minecraft.getInstance().player;
   if(viewer!=null)rows.add(new NativeSolarObjectChannels.Row(0xDC44E70B,NativeSolarNamedGraph.Vec4.broadcastBits(Float.floatToRawIntBits(cast.owner==viewer?1f:0f))));
  }if(sequence==0x80C3B374){rows.add(new NativeSolarObjectChannels.Row(0x8B399753,NativeSolarNamedGraph.Vec4.broadcastBits(Float.floatToRawIntBits(cast.mode6F0()))));cast.mode2Inputs.append(cast,rows);}for(var row:cast.parameters.rows())if(!parameterWrites.containsKey(row.name()))rows.add(row);rows.addAll(parameterWrites.values());if(wave!=null){int moving=Float.floatToRawIntBits(wave.stopped()?0f:1000f);rows.add(new NativeSolarObjectChannels.Row(0x414428AF,new NativeSolarNamedGraph.Vec4(moving,moving,moving,moving)));}return NativeSolarObjectChannels.writeOriginal(rows);}
  @Override public float scalar(int key){return Float.intBitsToFloat(channels().query(key).orElseThrow(()->new IllegalStateException("Required Maul named input "+Integer.toHexString(key))).xBits());}
  @Override public float selectDuration(NativeThermiteSourceTimeline.Work w,float authored){return authored;}
  @Override public void start(NativeThermiteSourceTimeline.Work w,NativeSolarWorkClock.State clock,float elapsed){
   if(w.kind()==3){if(sequence==0x80C3B374)cast.parameters.start(w);else{if(!SETTERS.containsKey(key(sequence,w.index()))){rejectedWorks.put(w.index(),"REQUIRED_INPUT_UNAVAILABLE: ORIGINAL_BUSINESS_SETTER_BOUND_VALUE; NO_VALUE_ASSIGNED");return;}boundSetters.add(w.index());}return;}
   if(w.kind()==4){var requirement=particleRequirement(sequence,w.index());if(requirement!=null&&requirement.get("withheld_for_missing_named_inputs").getAsBoolean()){rejectedWorks.put(w.index(),"required_named_inputs:"+requirement.getAsJsonArray("required_named_inputs"));return;}if(posesForWork(w.index()).isEmpty()){pending.put(w.index(),clock);return;}startWork4(w.index(),clock);}
   else if(w.kind()==6){var cb=callbacks.computeIfAbsent(w.index(),k->audio.create(w.index()));if(cb.hasStart08())cb.start08(w.index(),clock,elapsed);}
   else if(w.kind()==23||w.kind()==33||w.kind()==39){var cb=callbacks.computeIfAbsent(w.index(),k->auxiliary.create(w,clock));if(cb.hasStart08())cb.start08(w.index(),clock,elapsed);}
   else if(w.kind()==29){/* Authority executes the original selected damage Work; client never applies damage. */}
   else if(w.kind()==5){if(w.index()!=30)throw new IllegalStateException("Unselected Maul surface Work");materials.put(w.index(),clock);}
   else if(!Set.of(0,2,6,13,14,18,19,21).contains(w.kind()))throw new IllegalStateException("Unselected Maul work kind "+w.kind());
  }
  private void startWork4(int work,NativeSolarWorkClock.State clock){var cb=callbacks.computeIfAbsent(work,k->cast.batch.createWork(cast.batch.sourceDefinition(sequence,work),clock,scene).callbacks());cb.start08(work,clock,Math.max(0,clock.selectedDuration-NativeSolarWorkClock.ticksToSeconds(clock.remainingTicks)));}
  @Override public void end(NativeThermiteSourceTimeline.Work w,NativeSolarWorkClock.State c){if(w.kind()==3){if(sequence==0x80C3B374)cast.parameters.end(w);else boundSetters.remove(w.index());return;}pending.remove(w.index());materials.remove(w.index());var cb=callbacks.get(w.index());if(cb!=null&&cb.hasEnd10())cb.end10(w.index(),c);}
  @Override public void stop(NativeThermiteSourceTimeline.Work w,NativeSolarWorkClock.State c){if(w.kind()==3){if(sequence==0x80C3B374)cast.parameters.end(w);else boundSetters.remove(w.index());return;}pending.remove(w.index());materials.remove(w.index());var cb=callbacks.get(w.index());if(cb!=null&&cb.hasStop18())cb.stop18(w.index(),c);}
  @Override public void update(NativeThermiteSourceTimeline.Work w,NativeSolarWorkClock.State c,float dt){if(w.kind()==3){if(sequence==0x80C3B374)cast.parameters.tick(w,cast.sourceNow());else if(boundSetters.contains(w.index())){var row=Objects.requireNonNull(SETTERS.get(key(sequence,w.index())));var b=row.getAsJsonArray("constant_bits").get(0).getAsJsonArray();parameterWrites.put(0x4F66E0DD,new NativeSolarObjectChannels.Row(0x4F66E0DD,new NativeSolarNamedGraph.Vec4(b.get(0).getAsInt(),b.get(1).getAsInt(),b.get(2).getAsInt(),b.get(3).getAsInt())));}return;}var cb=callbacks.get(w.index());if(cb!=null&&cb.hasTick30())cb.tick30(w.index(),c,dt);}
  @Override public void visibility(NativeThermiteSourceTimeline.Work w,NativeSolarWorkClock.State c,boolean visible){var cb=callbacks.get(w.index());if(cb!=null&&cb.hasVisibility48())cb.visibility48(w.index(),c,visible);}
  @Override public void completed(){}
 }
 private static long key(int a,int b){return Integer.toUnsignedLong(a)<<32|Integer.toUnsignedLong(b);}private static int hex(String s){return Integer.parseUnsignedInt(s,16);}
 private static boolean finite(Vec3 p){return p!=null&&Double.isFinite(p.x)&&Double.isFinite(p.y)&&Double.isFinite(p.z);}
 private NativeBurningMaulPresentation(){}
}
