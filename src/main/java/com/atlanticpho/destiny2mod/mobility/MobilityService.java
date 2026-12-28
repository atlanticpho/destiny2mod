package com.atlanticpho.destiny2mod.mobility;
import java.util.*;
import com.atlanticpho.destiny2mod.config.sync.SyncConfig;
import com.atlanticpho.destiny2mod.ghost.GhostService;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.*;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
@EventBusSubscriber(modid="destiny2mod")
public final class MobilityService {
 private static final Map<UUID,SparrowEntity> ACTIVE=new HashMap<>();
 private static final Map<UUID,Long> COOLDOWN=new HashMap<>();
 public static SparrowEntity current(ServerPlayer p){var e=ACTIVE.get(p.getUUID());return e!=null&&!e.isRemoved()&&e.level()==p.level()?e:null;}
 public static String blocked(ServerPlayer p){
  String reason=riderBlocked(p);if(!reason.isEmpty())return reason;
  long now=p.server.overworld().getGameTime();if(now<COOLDOWN.getOrDefault(p.getUUID(),0L))return "快雀召唤冷却中";
  return "";
 }
 private static String riderBlocked(ServerPlayer p){
  if(!p.isAlive()||p.isSpectator()||p.isPassenger()||p.isSleeping()||p.isFallFlying()||p.isInWater()||p.isInLava()||!p.onGround())return "请在平坦地面召唤快雀";
  if(p.containerMenu!=p.inventoryMenu||p.isUsingItem())return "当前操作中不能召唤快雀";
  if(p.getData(com.atlanticpho.destiny2mod.light.ModAttachmentTypes.ARC_BUSY.get())>0||p.getData(com.atlanticpho.destiny2mod.light.ModAttachmentTypes.SUPER_ACTIVE.get())>0||p.getData(com.atlanticpho.destiny2mod.light.ModAttachmentTypes.ABILITY_CAST.get())>0)return "施放技能期间不能骑乘快雀";
  var op=com.atlanticpho.destiny2mod.api.entity.IGunOperator.fromLivingEntity(p);
  if(op.getSynShootCoolDown()>0||op.getSynDrawCoolDown()>0||op.getSynIsBolting()||op.getSynReloadState().getStateType()!=com.atlanticpho.destiny2mod.api.entity.ReloadState.StateType.NOT_RELOADING)return "开火或换弹期间不能召唤快雀";
  return "";
 }
 /** Same owned, visible target on client and server; clients never supply an entity id. */
 public static SparrowEntity parkedTarget(net.minecraft.world.entity.player.Player p){
  if(p.isPassenger()||!p.isAlive()||p.isSpectator())return null;
  Vec3 start=p.getEyePosition(),end=start.add(p.getLookAngle().scale(4));
  var hit=p.level().clip(new net.minecraft.world.level.ClipContext(start,end,net.minecraft.world.level.ClipContext.Block.COLLIDER,net.minecraft.world.level.ClipContext.Fluid.NONE,p));
  double closest=start.distanceToSqr(hit.getLocation());SparrowEntity target=null;
  for(var vehicle:p.level().getEntitiesOfClass(SparrowEntity.class,new AABB(start,end).inflate(.1),s->!s.isRemoved()&&s.getPassengers().isEmpty()&&s.accepts(p))){
   var box=vehicle.getBoundingBox();var point=box.contains(start)?Optional.of(start):box.clip(start,end);
   if(point.isPresent()&&start.distanceToSqr(point.get())<closest){closest=start.distanceToSqr(point.get());target=vehicle;}
  }return target;
 }
 public static boolean interactParked(ServerPlayer p){
  var vehicle=parkedTarget(p);if(vehicle==null)return false;
  return mount(p,vehicle);
 }
 static boolean mount(ServerPlayer p,SparrowEntity vehicle){
  String reason=riderBlocked(p);
  if(reason.isEmpty()&&GhostService.current(p)!=null)reason=ghostBlocked(p);
  if(reason.isEmpty()&&(!vehicle.onGround()||!p.level().noCollision(vehicle,vehicle.getBoundingBox())))reason="快雀尚未停稳或骑乘空间不足";
  if(reason.isEmpty()&&p.startRiding(vehicle)){vehicle.park();EmoteService.cancel(p);GhostService.clear(p);return true;}
  p.displayClientMessage(Component.literal(reason.isEmpty()?"无法骑乘":reason),true);return true;
 }
 private static String ghostBlocked(ServerPlayer p){
  var ghost=GhostService.current(p);
  if(ghost==null)return "先唤出机灵，再召唤快雀";
  if(ghost.phase()==com.atlanticpho.destiny2mod.ghost.GhostEntity.RECALLING)return "机灵正在收回";
  var task=com.atlanticpho.destiny2mod.ghost.GhostInteraction.Context.server(p);
  if(task!=null&&task.scanning()&&!task.complete())return "扫描中，请先收回机灵结束扫描";
  return "";
 }
 public static void request(ServerPlayer p,MobilityRequest request){
  if(request.action()==MobilityRequest.FIRE){
   if(p.getVehicle() instanceof PikeEntity vehicle)vehicle.fire(p,request.boost());
   return;
  }
  if(request.action()==MobilityRequest.GESTURE){if(p.getVehicle() instanceof SparrowEntity s)s.gesture(p,request.forward());return;}
  if(request.action()==MobilityRequest.INPUT){if(p.getVehicle() instanceof SparrowEntity s)s.input(p,request.forward(),request.turn(),request.boost(),request.brake(),request.dodge());return;}
  if(request.action()==MobilityRequest.DISMOUNT){if(p.getVehicle() instanceof SparrowEntity s)s.requestDismount(p);return;}
  if(request.action()==MobilityRequest.RECALL){clearVehicle(p);return;}
  if(request.action()!=MobilityRequest.SUMMON)return;
  String reason=ghostBlocked(p);if(reason.isEmpty())reason=summon(p);if(!reason.isEmpty())p.displayClientMessage(Component.literal(reason),true);
 }
 public static String availability(ServerPlayer p){
  String reason=blocked(p);if(!reason.isEmpty())return reason;
  var level=p.serverLevel();Vec3 pos=spawnPosition(p);if(pos==null)return "前方没有可停靠的地面";
  var body=SparrowEntity.footprint(pos,p.getYRot(),2);
  if(!level.hasChunksAt(BlockPos.containing(body.minX,body.minY,body.minZ),BlockPos.containing(body.maxX,body.maxY,body.maxZ))||!level.getWorldBorder().isWithinBounds(body)||!level.noCollision(p,body)||!level.getFluidState(BlockPos.containing(pos)).isEmpty())return "前方没有足够的骑乘空间";
  var sight=level.clip(new net.minecraft.world.level.ClipContext(p.getEyePosition(),pos.add(0,.8,0),net.minecraft.world.level.ClipContext.Block.COLLIDER,net.minecraft.world.level.ClipContext.Fluid.NONE,p));
  if(sight.getType()!=HitResult.Type.MISS)return "前方被障碍物阻挡";
  return "";
 }
 private static Vec3 spawnPosition(ServerPlayer p){
  Vec3 center=p.position().add(Vec3.directionFromRotation(0,p.getYRot()).scale(3));
  if(!p.level().hasChunkAt(BlockPos.containing(center)))return null;
  var hit=p.level().clip(new net.minecraft.world.level.ClipContext(center.add(0,1.05,0),center.add(0,-1.25,0),net.minecraft.world.level.ClipContext.Block.COLLIDER,net.minecraft.world.level.ClipContext.Fluid.NONE,p));
  return hit.getType()==HitResult.Type.BLOCK&&hit.getDirection()==net.minecraft.core.Direction.UP?hit.getLocation():null;
 }
 public static String summon(ServerPlayer p){
  String reason=availability(p);if(!reason.isEmpty())return reason;
  var level=p.serverLevel();Vec3 pos=spawnPosition(p);if(pos==null)return "前方没有可停靠的地面";
  var entity=new SparrowEntity(MobilityEntities.SPARROW.get(),level);entity.configure(p);entity.setPos(pos);entity.setBoundingBox(SparrowEntity.footprint(pos,p.getYRot(),SparrowEntity.BODY_HEIGHT));entity.setOnGround(true);
  if(!level.addFreshEntity(entity))return "快雀召唤失败";
  if(!p.startRiding(entity)){entity.discard();return "无法骑乘";}
  clearVehicle(p);EmoteService.cancel(p);GhostService.clear(p);
  ACTIVE.put(p.getUUID(),entity);COOLDOWN.put(p.getUUID(),p.server.overworld().getGameTime()+SyncConfig.SPARROW_COOLDOWN.get());return "";
 }
 public static void clearVehicle(ServerPlayer p){var e=ACTIVE.remove(p.getUUID());if(e!=null){e.ejectPassengers();e.discard();}}
 @SubscribeEvent public static void status(net.neoforged.neoforge.event.tick.ServerTickEvent.Post event){
  if(event.getServer().overworld().getGameTime()%10!=0)return;
  ACTIVE.values().removeIf(net.minecraft.world.entity.Entity::isRemoved);
  for(var p:event.getServer().getPlayerList().getPlayers()){
   var ghost=GhostService.current(p);
   if(ghost!=null){String reason=ghostBlocked(p);net.neoforged.neoforge.network.PacketDistributor.sendToPlayer(p,new MobilityStatus(ghost.getId(),reason.isEmpty()?availability(p):reason));}
  }
 }
 @SubscribeEvent public static void logout(PlayerEvent.PlayerLoggedOutEvent event){if(event.getEntity() instanceof ServerPlayer p){clearVehicle(p);COOLDOWN.remove(p.getUUID());}}
 @SubscribeEvent public static void dimension(PlayerEvent.PlayerChangedDimensionEvent event){if(event.getEntity() instanceof ServerPlayer p)clearVehicle(p);}
 @SubscribeEvent public static void death(LivingDeathEvent event){if(!event.isCanceled()&&event.getEntity() instanceof ServerPlayer p)clearVehicle(p);}
 @SubscribeEvent public static void stop(ServerStoppedEvent event){ACTIVE.clear();COOLDOWN.clear();}
}
