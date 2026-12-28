package com.atlanticpho.destiny2mod.gametest;

import com.atlanticpho.destiny2mod.ability.*;
import com.atlanticpho.destiny2mod.entity.NativeHammerOfSolFragmentEntity;
import com.atlanticpho.destiny2mod.network.*;
import com.google.gson.*;
import java.util.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;

/** Real server children and independent source-event checks; no fake collision. */
final class HammerOfSolFragmentFixtureChecks {
 static boolean changedByOwnDirect(long cast,int target){return NativeHammerOfSolFragmentDamage.diagnosticAttempts(cast).stream().anyMatch(a->a.target()==target&&a.accepted()&&a.healthBefore()!=null&&a.healthAfter()!=null&&a.healthAfter()<a.healthBefore());}
 static void requireBoundaryHealth(long cast,LivingEntity target){
  float expected=100;for(var a:NativeHammerOfSolFragmentDamage.diagnosticAttempts(cast))if(a.target()==target.getId()){
   if(a.healthBefore()==null||a.healthAfter()==null||Math.abs(a.healthBefore()-expected)>1e-5||!a.accepted()&&a.healthAfter().floatValue()!=a.healthBefore().floatValue())throw new IllegalStateException("Boundary target HP change is not fully explained by ordered true child direct events");expected=a.healthAfter();
  }
  if(Math.abs(target.getHealth()-expected)>1e-5)throw new IllegalStateException("Unknown damage changed boundary recipient HP outside parent/own child evidence");
 }
 static JsonObject check(ServerPlayer owner,String scenario,long cast,List<HammerOfSolLifecyclePacket> parent){
  var packets=NativeHammerOfSolFragmentEvents.diagnosticPackets(cast);var damage=NativeHammerOfSolFragmentDamage.diagnosticAttempts(cast);
  var end=parent.stream().filter(p->p.phase()==HammerOfSolLifecyclePacket.END).findFirst().orElseThrow();
  var contacts=parent.stream().filter(p->p.phase()==HammerOfSolLifecyclePacket.CONTACT).toList();
  if(scenario.equals("cancel")&&(!packets.isEmpty()||!damage.isEmpty()))throw new IllegalStateException("Actual pre-attack cancel leaked children or child damage");
  var allIds=new HashSet<Integer>();
  for(var contact:contacts){
   var release=parent.stream().filter(p->p.phase()==HammerOfSolLifecyclePacket.RELEASE&&p.ordinal()==contact.ordinal()&&p.projectileId()==contact.projectileId()).findFirst().orElseThrow();
   if(release.serverTick()>end.serverTick())throw new IllegalStateException("Natural END must not authorize a new parent release; only an already released real carrier may later contact");
   float elapsed=NativeHammerOfSolFragmentSource.parentElapsed(release.serverTick(),contact.serverTick());int work=NativeHammerOfSolFragmentSource.selectedWork(release.serverTick(),contact.serverTick());
   if(scenario.equals("long")&&work!=8)throw new IllegalStateException("True paid long parent did not actually reach original .69989997-second gate: "+elapsed);
   if(scenario.equals("far")&&work!=7)throw new IllegalStateException("Actual far short gate no longer selects Work7: "+elapsed);
   var births=packets.stream().filter(p->p.phase()==HammerOfSolFragmentPacket.BORN&&p.parentProjectile()==contact.projectileId()).toList();
   if(births.size()!=4||!new TreeSet<>(births.stream().map(HammerOfSolFragmentPacket::fragmentOrdinal).toList()).equals(new TreeSet<>(List.of(0,1,2,3))))throw new IllegalStateException("Each real basic CONTACT must spawn exactly four own children");
   for(var birth:births){
    if(!allIds.add(birth.entityId())||birth.entityId()==contact.projectileId()||birth.ownerId()!=owner.getId()||birth.castIdentity()!=cast||birth.parentOrdinal()!=contact.ordinal()||birth.serverTick()!=contact.serverTick()||birth.selectedWork()!=work||Float.floatToRawIntBits(birth.parentElapsedSeconds())!=Float.floatToRawIntBits(elapsed))throw new IllegalStateException("Child borrowed parent identity, foreign branch or wrong actual birth clock");
    var events=packets.stream().filter(p->p.entityId()==birth.entityId()).toList();var kinds=new HashSet<Integer>();
    for(var p:events)if(!kinds.add(p.phase())||p.parentProjectile()!=birth.parentProjectile()||p.fragmentOrdinal()!=birth.fragmentOrdinal()||p.selectedWork()!=work)throw new IllegalStateException("Repeated or changed actual child lifecycle identity");
    var removed=events.stream().filter(p->p.phase()==HammerOfSolFragmentPacket.REMOVED).findFirst().orElseThrow(()->new IllegalStateException("Actual child has no independent removal"));
    boolean explicitStop=parent.stream().anyMatch(p->p.phase()==HammerOfSolLifecyclePacket.STOP&&p.serverTick()==removed.serverTick());
    if(removed.serverTick()<birth.serverTick()||!(removed.reason().equals("source_expiry")&&removed.serverTick()-birth.serverTick()==200||removed.reason().equals("owner_stop")&&explicitStop))throw new IllegalStateException("Child was removed by a watchdog/natural budget END instead of own source expiry/explicit actual STOP: "+removed);
   }
  }
  if(packets.stream().anyMatch(p->!allIds.contains(p.entityId()))||allIds.size()!=contacts.size()*4)throw new IllegalStateException("Foreign/unselected child packet");
  var hitIds=new HashSet<Integer>();
  for(var a:damage){
   var born=packets.stream().filter(p->p.phase()==HammerOfSolFragmentPacket.BORN&&p.entityId()==a.child()).findFirst().orElseThrow();
   var hit=packets.stream().filter(p->p.phase()==HammerOfSolFragmentPacket.CONTACT&&p.entityId()==a.child()).findFirst().orElseThrow();
   if(!hitIds.add(a.child())||a.cast()!=cast||a.parent()!=born.parentProjectile()||a.parentOrdinal()!=born.parentOrdinal()||a.ordinal()!=born.fragmentOrdinal()||a.selectedWork()!=born.selectedWork()||a.event().kind()!=NativeHammerOfSolDamage.Kind.FRAGMENT_DIRECT||a.event().source()!=0x80C310C3||a.event().work()!=-1||a.event().component()!=0x80C304BF||a.event().projectile()!=a.child()||a.event().tick()!=hit.serverTick()||a.MCBaseHealth()!=4||!a.actualContactPoint().equals(hit.position()))throw new IllegalStateException("Child direct event is not its independent own C304BF true collision");
   if(a.accepted()&&(a.target()<0||a.healthBefore()==null||a.healthAfter()==null||a.healthAfter()>a.healthBefore()))throw new IllegalStateException("Accepted child hit has no real recipient/health observation");
  }
  for(var e:owner.serverLevel().getAllEntities())if(e instanceof NativeHammerOfSolFragmentEntity f&&f.castIdentity()==cast&&f.ownerId()==owner.getId())throw new IllegalStateException("Actual fragment survived its endpoint");
  var out=new JsonObject();out.add("actual_packets",new Gson().toJsonTree(packets));out.add("actual_independent_C304BF_attempts",new Gson().toJsonTree(damage));out.addProperty("actual_child_count",allIds.size());out.addProperty("actual_endpoint_child_entities",0);out.addProperty("MC_direct_base_health_max",4);out.addProperty("native_health_conversion_recovered",false);return out;
 }
 private HammerOfSolFragmentFixtureChecks(){}
}
