package com.atlanticpho.destiny2mod.ability;
import com.atlanticpho.destiny2mod.entity.NativeHammerOfSolFragmentEntity;
import com.atlanticpho.destiny2mod.network.*;
import java.util.*;
import net.minecraft.server.level.*;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;

/** Only NativeHammerOfSolEvents' actual paid CONTACT calls this server bridge.
 * It selects basic G8/G9 and actual elapsed G10/W7 or G11/W8, not all children. */
@EventBusSubscriber(modid="destiny2mod")
public final class NativeHammerOfSolFragmentEvents {
 private record Cast(UUID owner,long cast){}
 private record Contact(Cast cast,int parent){}
 private static final Set<Contact> STARTED=new LinkedHashSet<>();private static final Set<Cast> STOPPED=new LinkedHashSet<>();private static final Map<Cast,List<NativeHammerOfSolFragmentEntity>> CHILDREN=new HashMap<>();
 private static final class History {
        final List<HammerOfSolFragmentPacket> rows=new ArrayList<>();
        final CastDelivery delivery=new CastDelivery();
    }
    private static final Map<Cast,History> PACKETS=new LinkedHashMap<>();
 public static List<HammerOfSolFragmentPacket> diagnosticPackets(long cast){return PACKETS.entrySet().stream().filter(e->e.getKey().cast==cast).flatMap(e->e.getValue().rows.stream()).toList();}
 public static boolean active(ServerPlayer p,long cast){return CHILDREN.containsKey(new Cast(p.getUUID(),cast));}
 public static void contact(ServerPlayer owner,long cast,int parentOrdinal,int parent,long releaseTick,long contactTick,Vec3 point,Vec3 incoming,Vec3 normal){
  if(cast<=0||parentOrdinal<0||parent<0||!owner.isAlive()||owner.hasDisconnected())return;
  var key=new Cast(owner.getUUID(),cast);if(STOPPED.contains(key)||!STARTED.add(new Contact(key,parent)))return;
  if(contactTick!=owner.serverLevel().getGameTime())throw new IllegalStateException("Fragment selection requires actual same-tick parent collision");
  float elapsed=NativeHammerOfSolFragmentSource.parentElapsed(releaseTick,contactTick);int work=NativeHammerOfSolFragmentSource.selectedWork(releaseTick,contactTick);
  // MC seed policy is per actual paid contact. The original global160E8E0
  // state is not claimed recovered; every source LCG draw/order is retained.
  int seed=(int)(cast^(cast>>>32)^owner.getUUID().hashCode()^(long)parent*0x9E3779B9L);
  for(var birth:NativeHammerOfSolFragmentSource.births(incoming,seed)){
   var child=new NativeHammerOfSolFragmentEntity(NativeHammerOfSolFragmentEntity.registeredType(),owner.serverLevel());child.initialize(owner,cast,parentOrdinal,parent,work,elapsed,birth.ordinal(),point.add(birth.displacementMc()).add(normal.scale(.001)),birth.velocitySource(),birth.perpendicularMc());
   if(owner.serverLevel().addFreshEntity(child)){CHILDREN.computeIfAbsent(key,k->new ArrayList<>()).add(child);publish(key,child,HammerOfSolFragmentPacket.BORN,"source_W"+work+"_created_F4B"+(int)NativeHammerOfSolFragmentSource.creationF4b(work));}
  }
 }
 /** Explicit STOP/owner invalidation only. Natural budget END does not call this. */
 public static void ownerEnded(ServerPlayer owner,long cast){var key=new Cast(owner.getUUID(),cast);STOPPED.add(key);while(STOPPED.size()>256)STOPPED.remove(STOPPED.iterator().next());
    // Detach before retire invokes removed on each fragment.
    var children=CHILDREN.remove(key);
    if(children!=null)for(var child:children)child.retire("owner_stop");
 }
 public static void contact(NativeHammerOfSolFragmentEntity child){publish(new Cast(child.ownerUuid(),child.castIdentity()),child,HammerOfSolFragmentPacket.CONTACT,"MC_STOP_ON_FIRST_REAL_COLLISION;ownC304BF_MC4;C339B8_business_unprovided");}
    public static void removed(NativeHammerOfSolFragmentEntity child,String reason){
        var key=new Cast(child.ownerUuid(),child.castIdentity());
        publish(key,child,HammerOfSolFragmentPacket.REMOVED,reason);
        var children=CHILDREN.get(key);
        if(children!=null&&children.remove(child)&&children.isEmpty()){
            CHILDREN.remove(key);
        }
    }
 private static void publish(Cast key,NativeHammerOfSolFragmentEntity e,int phase,String reason){if(!(e.level()instanceof ServerLevel level)||e.ownerUuid()==null)return;var p=level.getServer().getPlayerList().getPlayer(e.ownerUuid());var history=PACKETS.computeIfAbsent(key,k->new History());var rows=history.rows;
  for(int i=0;i<rows.size();i++){
   var row=rows.get(i);
   if(row.entityId()==e.getId()&&row.phase()==phase)return;
  }
  var packet=new HammerOfSolFragmentPacket(e.ownerId(),e.castIdentity(),e.parentOrdinal(),e.parentProjectile(),e.selectedWork(),e.parentElapsedSeconds(),e.fragmentOrdinal(),e.getId(),phase,level.getGameTime(),level.getGameTime(),e.position(),e.launchSource(),e.perpendicularMc(),reason);rows.add(packet);
  while(PACKETS.size()>256)PACKETS.remove(PACKETS.keySet().iterator().next());while(STARTED.size()>2048)STARTED.remove(STARTED.iterator().next());
  java.util.function.BiConsumer<ServerPlayer,HammerOfSolFragmentPacket> send=(v,x)->NetworkHandler.sendToClientPlayer(x.publishedAt(level.getGameTime()),v);
  for(var viewer:level.players())if(!(viewer instanceof net.neoforged.neoforge.common.util.FakePlayer)&&viewer.connection.hasChannel(HammerOfSolFragmentPacket.TYPE)&&(viewer==p||viewer.distanceToSqr(e.position())<96*96))history.delivery.publish(viewer,rows,packet,send);
 }
    @SubscribeEvent public static void tracking(net.neoforged.neoforge.event.entity.player.PlayerEvent.StartTracking ev){
        if(!(ev.getEntity()instanceof ServerPlayer p)||!(ev.getTarget()instanceof NativeHammerOfSolFragmentEntity e)
                ||e.ownerUuid()==null||!p.connection.hasChannel(HammerOfSolFragmentPacket.TYPE))return;
        var history=PACKETS.get(new Cast(e.ownerUuid(),e.castIdentity()));
        if(history!=null)history.delivery.catchUp(p,history.rows,
                (viewer,packet)->NetworkHandler.sendToClientPlayer(packet.publishedAt(viewer.serverLevel().getGameTime()),viewer));
    }
 @SubscribeEvent public static void stopped(net.neoforged.neoforge.event.server.ServerStoppedEvent e){STOPPED.clear();STARTED.clear();PACKETS.clear();CHILDREN.clear();NativeHammerOfSolFragmentDamage.clear();}
 private NativeHammerOfSolFragmentEvents(){}
}
