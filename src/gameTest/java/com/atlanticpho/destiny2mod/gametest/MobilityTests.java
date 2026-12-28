package com.atlanticpho.destiny2mod.gametest;
import com.atlanticpho.destiny2mod.mobility.*;
import com.atlanticpho.destiny2mod.ghost.*;
import com.mojang.authlib.GameProfile;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.*;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.gametest.*;
@GameTestHolder("destiny2mod_mobility")
@PrefixGameTestTemplate(false)
public final class MobilityTests {
 @GameTest(template="empty") public static void mountDismountPhaseAuthority(GameTestHelper h){
  var p=player(h);try{
   check(MobilityService.summon(p).isEmpty(),"transition summon");var vehicle=MobilityService.current(p);
   check(vehicle.ridePhase()==SparrowEntity.MOUNTING,"mount phase missing");vehicle.input(p,1,0,true);check(!vehicle.boosting(),"input active during entry");
   for(int i=0;i<SparrowEntity.TRANSITION_TICKS;i++)vehicle.tick();check(vehicle.ridePhase()==0,"entry never finishes");
   var other=new FakePlayer(h.getLevel(),new GameProfile(UUID.randomUUID(),"ForeignExit"));vehicle.requestDismount(other);check(vehicle.ridePhase()==0,"foreign exit accepted");
   vehicle.requestDismount(p);check(p.isPassenger()&&vehicle.ridePhase()==SparrowEntity.DISMOUNTING,"exit skips animation");
   for(int i=0;i<6;i++){vehicle.requestDismount(p);vehicle.tick();}check(p.isPassenger(),"exit detaches early");
   for(int i=0;i<6;i++)vehicle.tick();check(!p.isPassenger()&&vehicle.ridePhase()==0&&!vehicle.boosting(),"exit completion or repeat input broken");
  }finally{MobilityService.clearVehicle(p);p.discard();}h.succeed();
 }
 private static void check(boolean b,String message){if(!b)throw new AssertionError(message);}
 private static net.minecraft.server.level.ServerPlayer player(GameTestHelper h){
  for(int x=-3;x<18;x++)for(int z=-3;z<18;z++)h.setBlock(new BlockPos(x,1,z),Blocks.STONE);
  var p=new net.minecraft.server.level.ServerPlayer(h.getLevel().getServer(),h.getLevel(),new GameProfile(UUID.randomUUID(),"MobilityTest"),net.minecraft.server.level.ClientInformation.createDefault());p.connection=new FakePlayer(h.getLevel(),p.getGameProfile()).connection;p.setGameMode(GameType.SURVIVAL);p.setPos(Vec3.atBottomCenterOf(h.absolutePos(new BlockPos(5,2,5))));p.setYRot(0);p.setOnGround(true);h.getLevel().addNewPlayer(p);return p;
 }
 @GameTest(template="empty") public static void summonOwnershipRecallAndDuplicate(GameTestHelper h){
  var p=player(h);try{String reason=MobilityService.summon(p);check(reason.isEmpty(),"valid ground summon: "+reason);var s=MobilityService.current(p);for(int settle=0;settle<SparrowEntity.TRANSITION_TICKS;settle++)s.tick();check(s!=null&&p.getVehicle()==s,"mount created");
   check(!MobilityService.summon(p).isEmpty()&&MobilityService.current(p)==s,"duplicate vehicle");
   var other=new net.minecraft.server.level.ServerPlayer(h.getLevel().getServer(),h.getLevel(),new GameProfile(UUID.randomUUID(),"OtherRider"),net.minecraft.server.level.ClientInformation.createDefault());
   other.connection=new FakePlayer(h.getLevel(),other.getGameProfile()).connection;
   p.stopRiding();check(!other.startRiding(s),"foreign rider allowed on empty vehicle");check(p.startRiding(s),"owner cannot remount");
   MobilityService.clearVehicle(p);check(s.isRemoved()&&!p.isPassenger(),"recall must dismount and remove");
  }finally{MobilityService.clearVehicle(p);p.discard();}h.succeed();
 }
 @GameTest(template="empty") public static void blockedSpaceAndInvalidState(GameTestHelper h){
  var p=player(h);try{
   h.setBlock(new BlockPos(5,3,8),Blocks.STONE);check(!MobilityService.summon(p).isEmpty()&&MobilityService.current(p)==null,"blocked rider headroom");
   h.setBlock(new BlockPos(5,3,8),Blocks.AIR);p.setOnGround(false);check(!MobilityService.summon(p).isEmpty(),"air summon");
   p.setOnGround(true);p.setGameMode(GameType.SPECTATOR);check(!MobilityService.summon(p).isEmpty(),"spectator summon");
  }finally{MobilityService.clearVehicle(p);p.discard();}h.succeed();
 }
 @GameTest(template="empty") public static void boundedDrivingAndWallCollision(GameTestHelper h){
  var p=player(h);try{
   String reason=MobilityService.summon(p);check(reason.isEmpty(),"summon: "+reason);var s=MobilityService.current(p);for(int settle=0;settle<SparrowEntity.TRANSITION_TICKS;settle++)s.tick();var before=s.position();
   for(int i=0;i<8;i++){s.input(p,127,0,true);s.tick();}
   check(s.position().distanceTo(before)>0&&s.position().distanceTo(before)<9,"bounded forward input");
   var pos=BlockPos.containing(s.position().add(0,0,2));for(int x=-3;x<=3;x++)for(int y=0;y<3;y++)h.getLevel().setBlockAndUpdate(pos.offset(x,y,0),Blocks.STONE.defaultBlockState());
   for(int i=0;i<20;i++){s.input(p,1,0,true);s.tick();}
   check(s.getZ()+1.6<=pos.getZ()+.06,"vehicle tunnels through wall");
   p.stopRiding();for(int i=0;i<101;i++)s.tick();check(s.isRemoved(),"unattended vehicle not removed");
  }finally{MobilityService.clearVehicle(p);p.discard();}h.succeed();
 }
 @GameTest(template="empty",timeoutTicks=60) public static void driverGestureAuthorityAndLifetime(GameTestHelper h){
  var p=player(h);check(MobilityService.summon(p).isEmpty(),"gesture summon");var s=MobilityService.current(p);for(int settle=0;settle<SparrowEntity.TRANSITION_TICKS;settle++)s.tick();
  try{
   s.gesture(p,127);check(s.gesture()==-1,"unknown gesture accepted");
   var other=new FakePlayer(h.getLevel(),new GameProfile(UUID.randomUUID(),"OtherGesture"));s.gesture(other,0);check(s.gesture()==-1,"foreign gesture accepted");
   MobilityService.request(p,new MobilityRequest(MobilityRequest.GESTURE,0,0,false));check(s.gesture()==0,"owner gesture packet rejected");
   long started=s.gestureStarted();s.gesture(p,1);check(s.gesture()==0&&s.gestureStarted()==started,"repeated gesture interrupts or restarts animation");
  }catch(Throwable e){MobilityService.clearVehicle(p);p.discard();throw e;}
  h.runAfterDelay(30,()->{try{
   s.tick();check(s.gesture()==-1,"gesture does not expire");s.gesture(p,3);check(s.gesture()==3,"next gesture rejected");
   p.stopRiding();check(s.gesture()==-1,"dismount leaves gesture active");s.gesture(p,0);check(s.gesture()==-1,"unmounted owner can gesture");
  }finally{MobilityService.clearVehicle(p);p.discard();}h.succeed();});
 }
 @GameTest(template="empty",timeoutTicks=40) public static void inputTimeoutAndNonOwnerControls(GameTestHelper h){
  var p=player(h);String reason=MobilityService.summon(p);check(reason.isEmpty(),reason);var s=MobilityService.current(p);for(int settle=0;settle<SparrowEntity.TRANSITION_TICKS;settle++)s.tick();
  s.input(p,1,0,true);check(s.boosting(),"owner boost rejected");
  var other=new FakePlayer(h.getLevel(),new GameProfile(UUID.randomUUID(),"OtherInput"));s.input(other,-1,1,false);check(s.boosting(),"foreign controls changed vehicle");
  // TestServer's synthetic players do not guarantee entity simulation tickets.
  h.runAfterDelay(12,()->{try{s.tick();check(!s.boosting(),"stale input retains boost");}finally{MobilityService.clearVehicle(p);p.discard();}h.succeed();});
 }
 @GameTest(template="empty") public static void damageAndDestructionDoNotDuplicateItems(GameTestHelper h){
  var p=player(h);try{String reason=MobilityService.summon(p);check(reason.isEmpty(),"summon: "+reason);var s=MobilityService.current(p);for(int settle=0;settle<SparrowEntity.TRANSITION_TICKS;settle++)s.tick();s.hurt(h.getLevel().damageSources().generic(),100);check(s.isRemoved()&&!p.isPassenger(),"destruction cleanup");check(p.getInventory().isEmpty(),"vehicle creates inventory item");}finally{MobilityService.clearVehicle(p);p.discard();}h.succeed();
 }
 @GameTest(template="empty") public static void emoteValidationAndCancellation(GameTestHelper h){
  var p=player(h);try{
   EmoteService.request(p,55);check(!EmoteService.active(p),"unknown emote accepted");
   p.setOnGround(false);EmoteService.request(p,EmoteService.SIT);check(!EmoteService.active(p),"airborne emote accepted");p.setOnGround(true);
   EmoteService.request(p,EmoteService.SIT);check(EmoteService.active(p),"valid emote rejected");
   EmoteService.request(p,-2);check(!EmoteService.active(p),"immediate cancel failed");
   var reason=MobilityService.summon(p);check(reason.isEmpty(),reason);EmoteService.request(p,EmoteService.WAVE);check(!EmoteService.active(p),"riding emote accepted");
  }finally{EmoteService.cancel(p);MobilityService.clearVehicle(p);p.discard();}h.succeed();
 }
 private static void terrain(GameTestHelper h,net.minecraft.world.level.block.state.BlockState obstacle,double rise,boolean ceiling){
  var p=player(h);try{
   check(MobilityService.summon(p).isEmpty(),"terrain summon");var s=MobilityService.current(p);for(int settle=0;settle<SparrowEntity.TRANSITION_TICKS;settle++)s.tick();double startY=s.getY();
   for(int x=2;x<=9;x++)for(int z=11;z<=17;z++)h.setBlock(new BlockPos(x,2,z),obstacle);
   if(ceiling)for(int x=2;x<=9;x++)for(int z=9;z<=17;z++)h.setBlock(new BlockPos(x,4,z),Blocks.STONE);
   for(int i=0;i<17;i++){s.input(p,1,0,true);s.tick();check(h.getLevel().noCollision(s,s.getBoundingBox()),"terrain clips chassis/rider");}
   if(ceiling)check(s.getZ()+1.65<=h.absolutePos(new BlockPos(5,2,11)).getZ()+.01,"step tunnels through low roof");
   else{check(s.getY()>=startY+rise-.01,"failed to climb terrain: "+s.position());check(s.getZ()>h.absolutePos(new BlockPos(5,2,11)).getZ(),"stuck at step");}
  }finally{MobilityService.clearVehicle(p);p.discard();}h.succeed();
 }
 @GameTest(template="empty") public static void climbsSingleBlock(GameTestHelper h){terrain(h,Blocks.STONE.defaultBlockState(),1,false);}
 @GameTest(template="empty") public static void climbsSlabs(GameTestHelper h){terrain(h,Blocks.STONE_SLAB.defaultBlockState(),.5,false);}
 @GameTest(template="empty") public static void climbsStairs(GameTestHelper h){terrain(h,Blocks.STONE_STAIRS.defaultBlockState().setValue(net.minecraft.world.level.block.StairBlock.FACING,net.minecraft.core.Direction.SOUTH),1,false);}
 @GameTest(template="empty") public static void lowRoofPreventsClimbing(GameTestHelper h){terrain(h,Blocks.STONE.defaultBlockState(),1,true);}
 @GameTest(template="empty") public static void mouseHeadingStrafeBoostBrakeAndDodge(GameTestHelper h){
  var p=player(h);try{
   check(MobilityService.summon(p).isEmpty(),"control summon");var s=MobilityService.current(p);for(int settle=0;settle<SparrowEntity.TRANSITION_TICKS;settle++)s.tick();Vec3 start=s.position();
   p.setYRot(90);for(int i=0;i<15;i++){s.input(p,0,0,false);s.tick();}
   check(Math.abs(s.getYRot()-90)<.01,"vehicle ignores mouse heading");
   check(s.position().distanceTo(start)<.01,"mouse rotation translates vehicle");
   s.input(p,0,1,false);s.tick();check(s.getZ()<start.z&&Math.abs(s.getYRot()-90)<.01,"A/D rotates instead of strafing");
   for(int i=0;i<8;i++){s.input(p,0,0,true);s.tick();}check(s.getX()<start.x-.8,"RMB alone must propel vehicle");
   s.input(p,1,0,true,true,0);s.tick();check(!s.boosting(),"brake loses to boost");
   for(int i=0;i<10;i++){s.input(p,1,0,true,true,0);s.tick();}
   Vec3 stopped=s.position();s.input(p,1,0,true,true,0);s.tick();check(s.position().distanceTo(stopped)<.001,"brake cannot stop W+boost");
   double z=s.getZ();for(int i=0;i<8;i++){s.input(p,0,0,false,false,127);s.tick();}
   check(z-s.getZ()>.5&&z-s.getZ()<2.5,"dodge missing or repeated packets bypass cooldown");
  }finally{MobilityService.clearVehicle(p);p.discard();}h.succeed();
 }
 @GameTest(template="empty") public static void fallsOffLedge(GameTestHelper h){
  var p=player(h);try{
   check(MobilityService.summon(p).isEmpty(),"ledge summon");var s=MobilityService.current(p);for(int settle=0;settle<SparrowEntity.TRANSITION_TICKS;settle++)s.tick();double y=s.getY();
   for(int x=-3;x<18;x++)for(int z=10;z<18;z++)h.setBlock(new BlockPos(x,1,z),Blocks.AIR);
   for(int i=0;i<23;i++){s.input(p,1,0,false);s.tick();}
   check(s.getY()<y-.5,"vehicle hovers indefinitely over a cliff");
  }finally{MobilityService.clearVehicle(p);p.discard();}h.succeed();
 }
 @GameTest(template="empty") public static void summonOnSlabSurface(GameTestHelper h){
  var p=player(h);try{
   for(int x=3;x<=7;x++)for(int z=6;z<=10;z++)h.setBlock(new BlockPos(x,2,z),Blocks.STONE_SLAB);
   check(MobilityService.summon(p).isEmpty(),"slab summon rejected");check(Math.abs(MobilityService.current(p).getY()-h.absolutePos(new BlockPos(5,2,8)).getY()-.5)<.001,"spawn ignores collision shape height");
  }finally{MobilityService.clearVehicle(p);p.discard();}h.succeed();
 }
 @GameTest(template="empty") public static void ghostInteractSummonsOnce(GameTestHelper h){
  var p=player(h);try{
   GhostService.request(p,GhostRequest.INTERACT);check(MobilityService.current(p)==null,"E without Ghost summons a vehicle");
   GhostService.clear(p);GhostService.request(p,GhostRequest.TOGGLE);check(GhostService.current(p)!=null,"Tab summons Ghost");
   GhostService.request(p,GhostRequest.INTERACT);var s=MobilityService.current(p);for(int settle=0;settle<SparrowEntity.TRANSITION_TICKS;settle++)s.tick();check(s!=null&&p.getVehicle()==s&&GhostService.current(p)==null,"Tab then E did not summon and ride");
   GhostService.request(p,GhostRequest.INTERACT);check(MobilityService.current(p)==s&&p.getVehicle()==s,"duplicate E recalls or replaces vehicle");
  }finally{GhostService.clear(p);MobilityService.clearVehicle(p);p.discard();}h.succeed();
 }
 @GameTest(template="empty") public static void stationInteractionWinsOverSparrow(GameTestHelper h){
  var p=player(h);var marker=new com.atlanticpho.destiny2mod.patrol.PatrolStationEntity(com.atlanticpho.destiny2mod.enemy.EnemyEntities.PATROL_STATION.get(),h.getLevel());
  try{
   marker.configure(UUID.randomUUID(),1,0,null);marker.setPos(p.position().add(0,0,2));h.getLevel().addFreshEntity(marker);p.setXRot(20);
   GhostService.summon(p);check(GhostInteraction.target(p)==marker,"fixture must aim at station");
   GhostService.request(p,GhostRequest.INTERACT);check(MobilityService.current(p)==null&&GhostService.current(p)!=null,"unavailable station accidentally summons Sparrow");
  }finally{marker.discard();GhostService.clear(p);MobilityService.clearVehicle(p);p.discard();}h.succeed();
 }
 @GameTest(template="empty") public static void parkedRemountPreservesVehicleAndDamage(GameTestHelper h){
  var p=player(h);try{
   check(MobilityService.summon(p).isEmpty(),"remount summon");var s=MobilityService.current(p);for(int settle=0;settle<SparrowEntity.TRANSITION_TICKS;settle++)s.tick();
   s.hurt(h.getLevel().damageSources().generic(),10);check(Math.abs(s.healthFraction()-.75f)<.001,"durability not updated");
   for(int i=0;i<5;i++){s.input(p,1,0,true);s.tick();}check(s.groundSpeed()>0,"authoritative speed missing");
   p.stopRiding();Vec3 parked=s.position();for(int i=0;i<4;i++)s.tick();check(s.position().distanceTo(parked)<.001&&!s.boosting(),"empty vehicle keeps driving");
   p.setPos(s.getX()-1.4,s.getY(),s.getZ());p.setYRot(-90);p.setXRot(15);p.setOnGround(true);
   check(MobilityService.parkedTarget(p)==s,"owned parked target missing");GhostService.request(p,GhostRequest.INTERACT);
   check(p.getVehicle()==s&&MobilityService.current(p)==s&&Math.abs(s.healthFraction()-.75f)<.001,"E remount replaced or repaired vehicle");
  }finally{GhostService.clear(p);MobilityService.clearVehicle(p);p.discard();}h.succeed();
 }
 @GameTest(template="empty") public static void parkedTargetRequiresOwnershipAndSight(GameTestHelper h){
  var p=player(h);try{
   check(MobilityService.summon(p).isEmpty(),"parked sight summon");var s=MobilityService.current(p);for(int settle=0;settle<SparrowEntity.TRANSITION_TICKS;settle++)s.tick();p.stopRiding();
   p.setPos(s.getX()-2,s.getY(),s.getZ());p.setYRot(-90);p.setXRot(0);
   check(MobilityService.parkedTarget(p)==s,"clear remount ray");
   var other=new FakePlayer(h.getLevel(),new GameProfile(UUID.randomUUID(),"Foreign"));other.setPos(p.position());other.setYRot(p.getYRot());
   check(MobilityService.parkedTarget(other)==null,"foreign vehicle interact");
   var wall=BlockPos.containing(s.position().add(-1,0,0));h.getLevel().setBlockAndUpdate(wall.above(),Blocks.STONE.defaultBlockState());
   check(MobilityService.parkedTarget(p)==null,"remount through a solid wall");
  }finally{MobilityService.clearVehicle(p);p.discard();}h.succeed();
 }
 @GameTest(template="empty") public static void safeDismountAvoidsWallAndRoof(GameTestHelper h){
  var p=player(h);try{
   check(MobilityService.summon(p).isEmpty(),"exit summon");var s=MobilityService.current(p);for(int settle=0;settle<SparrowEntity.TRANSITION_TICKS;settle++)s.tick();var wall=BlockPos.containing(s.position().add(-1,0,0));
   for(int y=0;y<3;y++)for(int z=-1;z<=1;z++)h.getLevel().setBlockAndUpdate(wall.offset(0,y,z),Blocks.STONE.defaultBlockState());
   Vec3 exit=s.getDismountLocationForPassenger(p);check(exit.x>s.getX(),"exit selected obstructed side");
   check(h.getLevel().noCollision(p,p.getDimensions(net.minecraft.world.entity.Pose.STANDING).makeBoundingBox(exit)),"exit puts player in blocks");
  }finally{MobilityService.clearVehicle(p);p.discard();}h.succeed();
 }
 @GameTest(template="empty") public static void cannotSummonThroughWallOrRecallingGhost(GameTestHelper h){
  var p=player(h);try{
   var wall=BlockPos.containing(p.position().add(0,0,1));for(int y=0;y<3;y++)h.getLevel().setBlockAndUpdate(wall.above(y),Blocks.STONE.defaultBlockState());
   check(!MobilityService.summon(p).isEmpty(),"summons through intervening wall");
   for(int y=0;y<3;y++)h.getLevel().setBlockAndUpdate(wall.above(y),Blocks.AIR.defaultBlockState());
   var ghost=GhostService.summon(p);ghost.recall();MobilityService.request(p,new MobilityRequest(MobilityRequest.SUMMON,0,0,false));check(MobilityService.current(p)==null,"recalling Ghost still permits summon");
  }finally{GhostService.clear(p);MobilityService.clearVehicle(p);p.discard();}h.succeed();
 }
 @GameTest(template="empty") public static void abilityCastCannotBeBypassedByMounting(GameTestHelper h){
  var p=player(h);try{
   p.setData(com.atlanticpho.destiny2mod.light.ModAttachmentTypes.SUPER_ACTIVE.get(),10);check(!MobilityService.summon(p).isEmpty(),"mount during super");p.setData(com.atlanticpho.destiny2mod.light.ModAttachmentTypes.SUPER_ACTIVE.get(),0);
   p.setData(com.atlanticpho.destiny2mod.light.ModAttachmentTypes.ABILITY_CAST.get(),10);check(!MobilityService.summon(p).isEmpty(),"mount during class cast");p.setData(com.atlanticpho.destiny2mod.light.ModAttachmentTypes.ABILITY_CAST.get(),0);
   p.setData(com.atlanticpho.destiny2mod.light.ModAttachmentTypes.ARC_BUSY.get(),10);check(!MobilityService.summon(p).isEmpty(),"mount during arc cast");
   check(MobilityService.current(p)==null,"busy cast created a vehicle");
  }finally{MobilityService.clearVehicle(p);p.discard();}h.succeed();
 }
 @GameTest(template="empty") public static void eCannotDiscardAnActiveScan(GameTestHelper h){
  var p=player(h);var data=com.atlanticpho.destiny2mod.patrol.PatrolData.get(h.getLevel());
  try{
   var task=new com.atlanticpho.destiny2mod.patrol.PatrolData.Task(p.getUUID(),UUID.randomUUID(),1);task.scanning=true;task.scanTicks=100;data.tasks.put(p.getUUID(),task);
   GhostService.summon(p);GhostService.request(p,GhostRequest.INTERACT);
   check(MobilityService.current(p)==null&&GhostService.current(p)!=null&&task.scanning&&task.scanTicks==100,"blank E discards scan to summon Sparrow");
   check(MobilityService.summon(p).isEmpty(),"parked scan fixture");var s=MobilityService.current(p);for(int settle=0;settle<SparrowEntity.TRANSITION_TICKS;settle++)s.tick();p.stopRiding();
   p.setPos(s.getX()-1.4,s.getY(),s.getZ());p.setYRot(-90);p.setXRot(15);p.setOnGround(true);
   task.scanning=true;task.scanTicks=100;GhostService.summon(p);
   check(MobilityService.interactParked(p),"parked scan target missing");
   check(!p.isPassenger()&&MobilityService.current(p)==s&&GhostService.current(p)!=null&&task.scanning&&task.scanTicks==100,"parked E discards active scan");
  }finally{data.tasks.remove(p.getUUID());GhostService.clear(p);MobilityService.clearVehicle(p);p.discard();}h.succeed();
 }
}
