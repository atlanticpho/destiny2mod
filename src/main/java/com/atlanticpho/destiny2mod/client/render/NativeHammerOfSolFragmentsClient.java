package com.atlanticpho.destiny2mod.client.render;
import com.atlanticpho.destiny2mod.client.NativeSkillClientClock;
import com.atlanticpho.destiny2mod.entity.NativeHammerOfSolFragmentEntity;
import com.atlanticpho.destiny2mod.network.HammerOfSolFragmentPacket;
import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.phys.Vec3;

/** Actual paid child packet/entity bridge. The caller's continuous HOS source
 * clock admits events only when due. No private tick or historical pose replay. */
public final class NativeHammerOfSolFragmentsClient {
 private static final Map<NativeSolarGrenadeOwner.Identity,Map<Integer,State>> CASTS=new LinkedHashMap<>();private static ClientLevel level;
 private static final Map<NativeSolarGrenadeOwner.Identity,Map<Integer,Integer>> REQUESTS=new LinkedHashMap<>();
 private static final class State {final Map<Integer,HammerOfSolFragmentPacket> packets=new LinkedHashMap<>();boolean born,removed;Vec3 actualLast,actualVelocity;}
 static void sync(){var l=Minecraft.getInstance().level;if(level!=l){CASTS.clear();REQUESTS.clear();level=l;}}
 public static void receive(HammerOfSolFragmentPacket p){sync();if(level==null||p.ownerId()<0||p.castIdentity()<=0||p.parentOrdinal()<0||p.parentProjectile()<0||p.fragmentOrdinal()<0||p.fragmentOrdinal()>=4||p.entityId()<0||p.phase()<0||p.phase()>2||p.serverTick()<0||p.serverPublishedTick()<p.serverTick()||!finite(p.position())||!finite(p.velocitySource())||!finite(p.perpendicularMc()))return;
  if((p.selectedWork()!=7&&p.selectedWork()!=8)||!Float.isFinite(p.parentElapsedSeconds())||p.parentElapsedSeconds()<0||(p.parentElapsedSeconds()<com.atlanticpho.destiny2mod.ability.NativeHammerOfSolFragmentSource.CONTACT_ELAPSED_THRESHOLD?7:8)!=p.selectedWork())return;
  var id=new NativeSolarGrenadeOwner.Identity(p.ownerId(),p.castIdentity());if(!CASTS.containsKey(id)&&CASTS.size()>=256)retire(CASTS.keySet().iterator().next());var s=CASTS.computeIfAbsent(id,k->new LinkedHashMap<>()).computeIfAbsent(p.entityId(),k->new State());
  for(var old:s.packets.values())if(old.parentOrdinal()!=p.parentOrdinal()||old.parentProjectile()!=p.parentProjectile()||old.fragmentOrdinal()!=p.fragmentOrdinal()||old.selectedWork()!=p.selectedWork()||Float.floatToRawIntBits(old.parentElapsedSeconds())!=Float.floatToRawIntBits(p.parentElapsedSeconds()))throw new IllegalStateException("Actual fragment identity changed within one cast");
  s.packets.putIfAbsent(p.phase(),p);
  if(NativeSkillClientClock.bound(p.ownerId(),p.castIdentity()))NativeSkillClientClock.observePublication(p.ownerId(),p.castIdentity(),p.serverPublishedTick());
 }
 static void request(NativeHammerOfSolPresentation.Phase phase,int work){
  if(phase.sequence!=0x80C3D664||phase.scope!=4||(work!=7&&work!=8))throw new IllegalArgumentException("Only own basic Work7/8 bridge admitted");
  var release=phase.cast.event(com.atlanticpho.destiny2mod.network.HammerOfSolLifecyclePacket.RELEASE,phase.ordinal);var contact=phase.cast.event(com.atlanticpho.destiny2mod.network.HammerOfSolLifecyclePacket.CONTACT,phase.ordinal);
  if(release==null||contact==null||release.projectileId()!=phase.projectileId||contact.projectileId()!=phase.projectileId||work!=com.atlanticpho.destiny2mod.ability.NativeHammerOfSolFragmentSource.selectedWork(release.serverTick(),contact.serverTick()))throw new IllegalStateException("Original elapsed branch differs from actual authority parent events");
  Integer old=REQUESTS.computeIfAbsent(phase.cast.id,k->new LinkedHashMap<>()).putIfAbsent(phase.projectileId,work);if(old!=null&&old!=work)throw new IllegalStateException("Mutually exclusive original child work selected twice");
 }
 static void due(NativeHammerOfSolPresentation.Cast cast){sync();for(var entry:CASTS.getOrDefault(cast.id,Map.of()).entrySet()){
  var s=entry.getValue();var born=s.packets.get(HammerOfSolFragmentPacket.BORN);if(born==null||born.serverTick()/20.>cast.simulationTime+1e-8)continue;
  if(!s.born){var parent=cast.event(com.atlanticpho.destiny2mod.network.HammerOfSolLifecyclePacket.CONTACT,born.parentOrdinal());var release=cast.event(com.atlanticpho.destiny2mod.network.HammerOfSolLifecyclePacket.RELEASE,born.parentOrdinal());if(parent==null||release==null||parent.projectileId()!=born.parentProjectile()||release.projectileId()!=born.parentProjectile()||parent.serverTick()!=born.serverTick()||Float.floatToRawIntBits(com.atlanticpho.destiny2mod.ability.NativeHammerOfSolFragmentSource.parentElapsed(release.serverTick(),parent.serverTick()))!=Float.floatToRawIntBits(born.parentElapsedSeconds()))throw new IllegalStateException("Source child requires actual same paid parent RELEASE/CONTACT");
   Integer request=REQUESTS.getOrDefault(cast.id,Map.of()).get(born.parentProjectile());if(request==null)continue;if(request!=born.selectedWork())throw new IllegalStateException("Native Work7/8 request and actual server creation disagree");
   NativeSkillClientClock.observePublication(cast.id.owner(),cast.id.cast(),born.serverPublishedTick());s.born=true;cast.add(0x80C3D666,5,born.serverTick()/20.,born.parentOrdinal(),born.entityId(),born.fragmentOrdinal());
   // Own C310C8 declares these two sequences in parallel. Start its original
   // sound on the same real child birth/pose, never on a guessed impact.
   cast.add(0x80C3D668,5,born.serverTick()/20.,born.parentOrdinal(),born.entityId(),born.fragmentOrdinal());
  }
  var removed=s.packets.get(HammerOfSolFragmentPacket.REMOVED);if(!s.removed&&removed!=null&&removed.serverTick()/20.<=cast.simulationTime+1e-8){s.removed=true;NativeSkillClientClock.observePublication(cast.id.owner(),cast.id.cast(),removed.serverPublishedTick());for(var p:cast.phases)if(p.scope==5&&p.projectileId==removed.entityId())p.stop();}
 }}
 static boolean retired(NativeHammerOfSolPresentation.Cast cast){for(var s:CASTS.getOrDefault(cast.id,Map.of()).values())if(s.packets.containsKey(HammerOfSolFragmentPacket.BORN)&&!s.removed)return false;return true;}
 static List<NativeSolarWork33.Pose> poses(NativeHammerOfSolPresentation.Phase phase){sync();var s=CASTS.getOrDefault(phase.cast.id,Map.of()).get(phase.projectileId);if(s==null)return List.of();var born=s.packets.get(HammerOfSolFragmentPacket.BORN);if(born==null||born.serverTick()/20.>phase.cast.simulationTime+1e-8)return List.of();
  Vec3 point;var e=level.getEntity(born.entityId());
  if(e instanceof NativeHammerOfSolFragmentEntity actual&&actual.ownerId()==phase.cast.id.owner()&&actual.castIdentity()==phase.cast.id.cast()&&actual.parentProjectile()==born.parentProjectile()&&actual.fragmentOrdinal()==born.fragmentOrdinal()){point=actual.getPosition(Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(false));s.actualLast=point;}
  else if(s.actualLast!=null)point=s.actualLast;
  else point=born.position(); // Actual server-created entity birth pose, never a fabricated flight preview.
  var d=phase.cast.space.directionFromMc(com.atlanticpho.destiny2mod.ability.NativeHammerOfSolFragmentSource.mc(born.velocitySource())).normalize();var up=phase.cast.space.directionFromMc(born.perpendicularMc());
  float[] q=NativeSolarSpawnTransform.fromDirection(new float[]{(float)d.x,(float)d.y,(float)d.z,0},new float[]{(float)up.x,(float)up.y,(float)up.z,0},phase.cast.resource().math());var p=phase.cast.space.positionFromMc(point);
  return List.of(new NativeSolarWork33.Pose(q,new float[]{(float)p.x,(float)p.y,(float)p.z,1}));
 }
 static float[] motion(NativeHammerOfSolPresentation.Phase phase){var s=CASTS.getOrDefault(phase.cast.id,Map.of()).get(phase.projectileId);if(s==null)throw new IllegalStateException("Actual own fragment state required");var born=s.packets.get(HammerOfSolFragmentPacket.BORN);var e=level.getEntity(phase.projectileId);Vec3 v;if(e instanceof NativeHammerOfSolFragmentEntity actual&&actual.castIdentity()==phase.cast.id.cast()&&actual.ownerId()==phase.cast.id.owner()){v=actual.getDeltaMovement();s.actualVelocity=v;}else if(s.actualVelocity!=null)v=s.actualVelocity;else v=com.atlanticpho.destiny2mod.ability.NativeHammerOfSolFragmentSource.mc(born.velocitySource()).scale(1/(20.*com.atlanticpho.destiny2mod.ability.NativeSkillMetric.SOURCE_UNITS_PER_BLOCK));var source=phase.cast.space.vectorFromMc(v.scale(20));return new float[]{(float)source.x,(float)source.y,(float)source.z,0};}
 static void retire(NativeSolarGrenadeOwner.Identity id){CASTS.remove(id);REQUESTS.remove(id);}
    static void clear(){CASTS.clear();REQUESTS.clear();level=null;}
 private static boolean finite(Vec3 v){return Double.isFinite(v.x)&&Double.isFinite(v.y)&&Double.isFinite(v.z);}
 private NativeHammerOfSolFragmentsClient(){}
}
