package com.atlanticpho.destiny2mod.gametest;

import com.atlanticpho.destiny2mod.enemy.EnemyEntities;
import com.atlanticpho.destiny2mod.enemy.fallen.*;
import com.atlanticpho.destiny2mod.enemy.walker.WalkerCombatRules;
import com.atlanticpho.destiny2mod.enemy.skiff.SkiffFlightPlan;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.gametest.framework.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.*;
import java.util.*;

@GameTestHolder("destiny2mod_walker")
@PrefixGameTestTemplate(false)
public final class FallenIntegrationTests {
    @GameTest(template="empty",timeoutTicks=20)
    public static void pikeCrewAndDismount(GameTestHelper h){
        var level=h.getLevel();
        for(boolean heavy:List.of(false,true)){
            var bike=(heavy?com.atlanticpho.destiny2mod.mobility.MobilityEntities.HEAVY_PIKE
                    :com.atlanticpho.destiny2mod.mobility.MobilityEntities.PIKE).get().create(level);
            var driver=FallenRegistry.type(heavy?"vandal":"dreg").get().create(level);
            var other=FallenRegistry.type("dreg").get().create(level);
            h.assertTrue(driver.startRiding(bike)&&driver.getUUID().equals(bike.ownerId()),"Crew takes pilot slot");
            h.assertTrue(!other.startRiding(bike),"Single pilot only");
            var seat=FallenAssets.clip(driver.variant(),heavy?"mc.heavy_pike":"mc.pike");
            h.assertTrue(seat.frames()[0].length==77,"Seat matches infantry rig");
            driver.stopRiding();
            h.assertTrue(!bike.isVehicle()&&bike.ownerId()==null&&driver.poseClip().startsWith("native."),
                    "Dismount returns control and restores infantry pose");
        }
        h.succeed();
    }

    @GameTest(template="empty",timeoutTicks=20)
    public static void originalStateChoicesAndLoopBoundaries(GameTestHelper h){
        var rifle=FallenVariant.ALL.get("dreg_80a6d81f");var data=FallenAssets.variant(rifle);
        h.assertTrue(data.roles().get("idle").length==3,"Three original rifle idle choices recovered from motion set");
        h.assertTrue(data.idle().equals("native.idle.80C1A913"),"Idle selected by original motion table");
        h.assertTrue(!FallenAssets.choose(rifle,"idle",0,"").equals(FallenAssets.choose(rifle,"idle",.999,"")),"Cumulative source probabilities select distinct clips");
        var idle=FallenAssets.clip(rifle,data.idle());
        h.assertTrue(idle.loop()&&Math.abs(idle.playbackSeconds(idle.length()+.25)-.25)<.000001,"Native loop flag wraps at source duration");
        for(String key:List.of("captain_80a6dfdc","marauder_80a6dfdc")){
            var v=FallenVariant.ALL.get(key);var first=FallenAssets.choose(v,"melee",0,"");var second=FallenAssets.choose(v,"melee",.999,"");
            h.assertTrue(!first.isEmpty()&&!first.equals(second),"Both original melee choices are playable: "+key);
            for(String name:List.of(first,second)){
                var clip=FallenAssets.clip(v,name);
                h.assertTrue(!clip.loop()&&clip.playbackSeconds(clip.length()+10)==clip.length(),"Attack stops at original final frame");
                h.assertTrue(FallenAssets.variant(v).sockets().containsKey(name),"Each attack has its own native weapon socket");
            }
        }
        for(var v:FallenVariant.ALL.values())for(var choices:FallenAssets.variant(v).roles().values())for(var c:choices){
            h.assertTrue(c.weight()>0&&c.clip().startsWith("native."),"Single-frame poses cannot be promoted to native actions");
            h.assertTrue(FallenAssets.clip(v,c.clip()).length()>0,"Mapped original clip has a duration");
        }
        h.assertTrue(!FallenAssets.variant(FallenVariant.defaultFor("wretch")).roles().containsKey("idle"),"Unresolved staff replacement layer must not use rifle idle");
        h.succeed();
    }
    @GameTest(template="empty",timeoutTicks=20)
    public static void nativeAirborneReturnsToIdleAfterLanding(GameTestHelper h){
        var v=FallenVariant.ALL.get("dreg_80a6d81f");var u=FallenRegistry.type("dreg").get().create(h.getLevel());u.setVariant(v);
        h.assertTrue(u.beginDelivery(UUID.randomUUID(),1),"Attach cargo");
        h.assertTrue(u.poseSeconds(.7F)==0,"Mounted geometry retains its measured pose");
        u.releaseDelivery();String airborne=u.poseClip();
        h.assertTrue(FallenAssets.hasRole(v,"airborne",airborne),"Release uses the original floor/weapon airborne branch");
        u.releaseDelivery();h.assertTrue(u.poseClip().equals(airborne),"Duplicate release does not change animation");
        var restored=FallenRegistry.type("dreg").get().create(h.getLevel());restored.load(u.saveWithoutId(new CompoundTag()));
        h.assertTrue(restored.deliveryPhase()==2&&restored.poseClip().equals(airborne),"Falling save resumes the safe airborne clip");
        u.finishGroundDelivery();h.assertTrue(u.poseClip().equals(FallenAssets.variant(v).idle()),"Landing exits the airborne clip");
        h.succeed();
    }
    @GameTest(template="empty",timeoutTicks=20)
    public static void allVariantsEggsAndNativeSamplesRoundTrip(GameTestHelper h){
        h.assertTrue(FallenVariant.ALL.size()==22&&FallenRegistry.EGGS.size()==25,"22 variants plus Walker/Skiff/portal eggs");
        for(var v:FallenVariant.ALL.values()){
            var mob=FallenRegistry.type(v.species()).get().create(h.getLevel());mob.setVariant(v);mob.setHealth(17);
            var saved=mob.saveWithoutId(new CompoundTag());var restored=FallenRegistry.type(v.species()).get().create(h.getLevel());restored.load(saved);
            h.assertTrue(restored.variant().equals(v)&&restored.getHealth()==17,"Variant/health persist: "+v.id());
            var item=FallenRegistry.EGGS.get("fallen_"+v.id()+"_spawn_egg").get();
            h.assertTrue(item.getDefaultInstance().get(DataComponents.ENTITY_DATA).copyTag().getString("Variant").equals(v.id()),"Egg selects weapon variant");
            var data=FallenAssets.variant(v);var bank=FallenAssets.bank(v.species());h.assertTrue(bank.names().length==77,"Original skeleton retained");
            String exit=FallenAssets.choose(v,"skiff_exit",0,"");
            h.assertTrue(!exit.isEmpty()&&!FallenAssets.clip(v,exit).loop(),"Single-play exit for "+v.id());
            for(String name:List.of(data.idle(),data.walk(),exit)){
                var clip=FallenAssets.clip(v,name);for(int bone=0;bone<77;bone++)for(float value:clip.bone(bone,clip.length()*.37))h.assertTrue(Float.isFinite(value),"Finite native pose");
            }
            h.assertTrue(Double.isFinite(mob.muzzleWorld().length()),"Finite socket");
        }h.succeed();
    }
    @GameTest(template="empty",timeoutTicks=20)
    public static void captainShieldAndFactionRules(GameTestHelper h){
        var captain=FallenRegistry.type("captain").get().create(h.getLevel());captain.setVariant(FallenVariant.defaultFor("captain"));
        var dreg=FallenRegistry.type("dreg").get().create(h.getLevel());dreg.setVariant(FallenVariant.defaultFor("dreg"));
        var enemy=EntityType.IRON_GOLEM.create(h.getLevel());
        h.assertTrue(captain.shield()==40,"Captain starts with shield");float hp=captain.getHealth();
        captain.hurt(h.getLevel().damageSources().mobAttack(enemy),12);
        h.assertTrue(captain.shield()==28&&captain.getHealth()==hp,"Shield absorbs before health");
        h.assertTrue(!captain.hurt(h.getLevel().damageSources().mobAttack(dreg),100),"Fallen friendly fire rejected");
        h.assertTrue(!WalkerCombatRules.canDamage(captain,captain.getUUID(),"",dreg),"Projectile and splash faction filter");
        h.assertTrue(WalkerCombatRules.canDamage(captain,captain.getUUID(),"",enemy),"Enemy can be damaged");h.succeed();
    }
    @GameTest(template="empty",timeoutTicks=20)
    public static void infantryShipPersistsAndReleasesOnce(GameTestHelper h){
        var level=h.getLevel();var ship=EnemyEntities.FALLEN_SKIFF.get().create(level);var units=new ArrayList<FallenInfantryEntity>();
        Vec3 p=Vec3.atBottomCenterOf(h.absolutePos(new BlockPos(2,12,2)));
        for(int x=-3;x<=3;x++)for(int z=-3;z<=3;z++)level.getChunk(BlockPos.containing(p.add(x*16,0,z*16)));
        for(String species:List.of("captain","dreg","wretch")){var u=FallenRegistry.type(species).get().create(level);u.setVariant(FallenVariant.defaultFor(species));u.setPos(p);level.addFreshEntity(u);units.add(u);}
        h.assertTrue(ship.configureInfantryDrop(p,0,units),"Skiff accepts group");
        for(var u:units){h.assertTrue(!u.combatReady()&&u.isNoAi()&&u.isNoGravity(),"Cargo cannot fight");h.assertTrue(FallenAssets.hasRole(u.variant(),"skiff_exit",u.poseClip())&&u.poseSeconds(0)==0,"Mounted exit held on frame zero");}
        for(int t=0;t<60;t++)ship.tick();
        var saved=ship.saveWithoutId(new CompoundTag());var resumed=EnemyEntities.FALLEN_SKIFF.get().create(level);resumed.load(saved);
        for(int t=60;t<=SkiffFlightPlan.APPROACH_TICKS+20;t++)resumed.tick();
        h.assertTrue(!resumed.hasReleasedCargo()&&resumed.infantry(),"Infantry mounts survive reload");
        for(var u:units)h.assertTrue(u.deliveryPhase()==1&&u.poseSeconds(0)>0,"Original exit underway");
        for(int t=SkiffFlightPlan.APPROACH_TICKS+21;t<=SkiffFlightPlan.LAST_EXIT;t++)resumed.tick();
        h.assertTrue(resumed.hasReleasedCargo(),"Released at boundary");
        for(var u:units)h.assertTrue(u.deliveryPhase()==2&&!u.isNoGravity()&&!u.combatReady(),"Falling phase still cannot fight");
        var released=resumed.saveWithoutId(new CompoundTag());var again=EnemyEntities.FALLEN_SKIFF.get().create(level);again.load(released);again.tick();
        h.assertTrue(again.hasReleasedCargo(),"Release remains committed across reload");
        for(int i=0;i<units.size();i++){
            var u=units.get(i);var landing=p.add(i*4,0,0);
            for(int x=-2;x<=2;x++)for(int z=-2;z<=2;z++)level.setBlock(BlockPos.containing(landing.add(x,-1,z)),Blocks.STONE.defaultBlockState(),2);
            u.setPos(landing);u.setDeltaMovement(0,-.08,0);u.tick();
            boolean nativeLanding=FallenAssets.variant(u.variant()).roles().containsKey("airborne_land_high");
            h.assertTrue(nativeLanding?u.deliveryPhase()==4&&!u.combatReady():u.combatReady(),"Original landing plays before combat; unavailable clips retain fallback");
            u.discard();
        }h.succeed();
    }
    @GameTest(template="empty",timeoutTicks=25)
    public static void originalLandingSelectionAndReloadedRootMotion(GameTestHelper h){
        int mapped=0;
        for(var variant:FallenVariant.ALL.values()){
            var role=FallenAssets.choose(variant,"airborne_land_high",0,"");
            if(role.isEmpty())continue;
            mapped++;String expected=variant.family().equals("sword")?"80FEF5AB":variant.family().equals("pistol")?"80FEF6C4":"80FEF5AE";
            h.assertTrue(role.equals("native.airborne_land_high."+expected),"Original weapon/floor selector chooses landing");
            var clip=FallenAssets.clip(variant,role);
            h.assertTrue(!clip.loop()&&clip.length()>=.5&&clip.length()<.54,"Full non-looping source landing duration");
        }
        h.assertTrue(mapped==18,"Only the 18 verified weapon variants receive landing clips");
        var v=FallenVariant.defaultFor("dreg");var level=h.getLevel();
        Vec3 origin=Vec3.atBottomCenterOf(h.absolutePos(new BlockPos(3,40,3)));
        for(int x=-3;x<=3;x++)for(int z=-3;z<=4;z++)level.setBlock(BlockPos.containing(origin.add(x,-1,z)),Blocks.STONE.defaultBlockState(),2);
        var u=FallenRegistry.type("dreg").get().create(level);u.setVariant(v);u.moveTo(origin.x,origin.y,origin.z,0,0);u.setPersistenceRequired();level.addFreshEntity(u);
        u.beginDelivery(UUID.randomUUID(),1);u.releaseDelivery();u.setDeltaMovement(0,-.08,0);u.tick();
        h.assertTrue(u.deliveryPhase()==4&&!u.combatReady(),"Landing phase holds combat until source clip finishes");
        String clip=u.poseClip();u.releaseDelivery();h.assertTrue(u.poseClip().equals(clip)&&u.deliveryPhase()==4,"Duplicate carrier release cannot restart landing");
        var resumed=new FallenInfantryEntity[1];
        h.runAfterDelay(5,()->{
            var saved=u.saveWithoutId(new CompoundTag());u.discard();
            var r=FallenRegistry.type("dreg").get().create(level);r.load(saved);resumed[0]=r;level.addFreshEntity(r);
            h.assertTrue(r.deliveryPhase()==4&&r.poseClip().equals(clip)&&r.poseSeconds(0)>.1,"Read restores actual landing progress");
            var p=r.position();r.tick();r.tick();
            h.assertTrue(r.position().subtract(p).multiply(1,0,1).length()<.00001,"Same-tick reload cannot replay consumed root motion");
        });
        h.runAfterDelay(12,()->{
            var r=resumed[0];float[] end=FallenAssets.clip(v,clip).root(10);
            h.assertTrue(r.combatReady()&&!r.isNoAi(),"Combat resumes after the complete native landing");
            h.assertTrue(!r.poseClip().equals(clip),"Landing exits to idle once");
            h.assertTrue(Math.abs(r.getZ()-origin.z-end[2])<.02,"Saved/reloaded root displacement applied exactly once");
            r.discard();h.succeed();
        });
    }
    @GameTest(template="empty",timeoutTicks=20)
    public static void releasedCargoActuallyFallsAndResumesAfterReload(GameTestHelper h){
        var level=h.getLevel();Vec3 ground=Vec3.atBottomCenterOf(h.absolutePos(new BlockPos(3,40,3)));
        for(int x=-3;x<=3;x++)for(int z=-3;z<=4;z++)level.setBlock(BlockPos.containing(ground.add(x,-1,z)),Blocks.STONE.defaultBlockState(),2);
        var u=FallenRegistry.type("dreg").get().create(level);u.setVariant(FallenVariant.defaultFor("dreg"));u.moveTo(ground.x,ground.y+1.5,ground.z,0,0);u.setPersistenceRequired();level.addFreshEntity(u);
        u.beginDelivery(UUID.randomUUID(),1);u.releaseDelivery();
        var resumed=new FallenInfantryEntity[1];
        h.runAfterDelay(3,()->{
            h.assertTrue(u.getY()<ground.y+1.45&&u.deliveryPhase()==2&&u.isNoAi()&&!u.combatReady(),"Released NoAI cargo must actually fall under server gravity");
            var saved=u.saveWithoutId(new CompoundTag());u.discard();var r=FallenRegistry.type("dreg").get().create(level);r.load(saved);level.addFreshEntity(r);resumed[0]=r;
        });
        h.runAfterDelay(9,()->h.assertTrue(resumed[0].deliveryPhase()==4,"Real collision, without forcing onGround, enters the native landing"));
        h.runAfterDelay(19,()->{
            var r=resumed[0];h.assertTrue(r.combatReady()&&Math.abs(r.getY()-ground.y)<.001,"Saved falling cargo lands and finishes its native recovery");
            r.discard();h.succeed();
        });
    }
    @GameTest(template="empty",timeoutTicks=20)
    public static void landingRootMotionRespectsWallsAtEveryHeading(GameTestHelper h){
        var level=h.getLevel();var units=new ArrayList<FallenInfantryEntity>();var origins=new ArrayList<Vec3>();var directions=new ArrayList<Vec3>();
        for(int i=0;i<4;i++){
            Vec3 origin=Vec3.atBottomCenterOf(h.absolutePos(new BlockPos(i*8,40,3)));
            float yaw=i*90;Vec3 direction=new Vec3(0,0,1).yRot((float)-Math.toRadians(yaw));
            for(int x=-3;x<=3;x++)for(int z=-3;z<=3;z++)level.setBlock(BlockPos.containing(origin.add(x,-1,z)),Blocks.STONE.defaultBlockState(),2);
            for(int y=0;y<4;y++)level.setBlock(BlockPos.containing(origin.add(direction).add(0,y,0)),Blocks.STONE.defaultBlockState(),2);
            var u=FallenRegistry.type("dreg").get().create(level);u.setVariant(FallenVariant.defaultFor("dreg"));u.moveTo(origin.x,origin.y,origin.z,yaw,0);u.setPersistenceRequired();level.addFreshEntity(u);
            u.beginDelivery(UUID.randomUUID(),1);u.releaseDelivery();u.setOnGround(true);u.tick();
            units.add(u);origins.add(origin);directions.add(direction);
        }
        h.runAfterDelay(10,()->{
            for(int i=0;i<units.size();i++){
                var u=units.get(i);double forward=u.position().subtract(origins.get(i)).dot(directions.get(i));
                h.assertTrue(forward>0&&forward<.3,"Native forward root moves up to the wall without passing through it: heading "+i);
                h.assertTrue(level.noCollision(u),"Landing collision bounds remain outside blocks");u.discard();
            }h.succeed();
        });
    }
    @GameTest(template="empty",timeoutTicks=20)
    public static void unsupportedLandingAndInvalidSavedClipDoNotStick(GameTestHelper h){
        var level=h.getLevel();var staff=FallenRegistry.type("wretch").get().create(level);staff.setVariant(FallenVariant.defaultFor("wretch"));
        var ground=Vec3.atBottomCenterOf(h.absolutePos(new BlockPos(3,40,3)));staff.setPos(ground);
        for(int x=-1;x<=1;x++)for(int z=-1;z<=1;z++)level.setBlock(BlockPos.containing(ground.add(x,-1,z)),Blocks.STONE.defaultBlockState(),2);
        staff.beginDelivery(UUID.randomUUID(),1);staff.releaseDelivery();staff.setDeltaMovement(0,-.08,0);staff.tick();
        h.assertTrue(staff.combatReady(),"Undecoded staff landing must not freeze delivery");
        var saved=staff.saveWithoutId(new CompoundTag());saved.putInt("FallenDelivery",4);saved.putString("FallenClip","native.airborne_land_high.80FEF5AE");
        var restored=FallenRegistry.type("wretch").get().create(level);restored.load(saved);
        h.assertTrue(restored.combatReady()&&!restored.isNoAi(),"Incompatible saved landing cannot substitute a rifle animation");
        h.succeed();
    }
    @GameTest(template="empty",timeoutTicks=20)
    public static void portalSaveDoesNotRepeatSpawnedMembers(GameTestHelper h){
        var level=h.getLevel();var p=Vec3.atBottomCenterOf(h.absolutePos(new BlockPos(2,15,2)));
        for(int x=-6;x<=6;x++)for(int z=-6;z<=6;z++)level.setBlock(BlockPos.containing(p.add(x,-1,z)),Blocks.STONE.defaultBlockState(),2);
        var portal=FallenRegistry.PORTAL.get().create(level);portal.setPos(p);portal.configure(FallenVariant.defaultFor("wretch"),3);
        for(int i=0;i<37;i++)portal.tick();h.assertTrue(portal.spawnedCount()==1,"First queued member spawned");
        var saved=portal.saveWithoutId(new CompoundTag());var resumed=FallenRegistry.PORTAL.get().create(level);resumed.load(saved);
        for(int i=0;i<40;i++)resumed.tick();h.assertTrue(resumed.spawnedCount()==3&&resumed.remainingCount()==0,"Only remaining two spawn after reload");
        var members=level.getEntitiesOfClass(FallenInfantryEntity.class,portal.getBoundingBox().inflate(8));h.assertTrue(members.size()==3,"Exactly three actual members");members.forEach(FallenInfantryEntity::discard);h.succeed();
    }
    @GameTest(template="empty",timeoutTicks=20)
    public static void blockedPortalCannotSpawnInsideSolidBlocks(GameTestHelper h){
        var level=h.getLevel();var p=Vec3.atBottomCenterOf(h.absolutePos(new BlockPos(2,30,2)));
        for(int x=-6;x<=6;x++)for(int z=-6;z<=6;z++)for(int y=-6;y<=7;y++)level.setBlock(BlockPos.containing(p.add(x,y,z)),Blocks.STONE.defaultBlockState(),2);
        var portal=FallenRegistry.PORTAL.get().create(level);portal.setPos(p);portal.configure(FallenVariant.defaultFor("dreg"),2);
        for(int i=0;i<100;i++)portal.tick();h.assertTrue(portal.spawnedCount()==0,"No wall spawning");h.succeed();
    }
}
