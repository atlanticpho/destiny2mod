package com.atlanticpho.destiny2mod.gametest;

import com.atlanticpho.destiny2mod.combat.*;
import com.atlanticpho.destiny2mod.component.*;
import com.atlanticpho.destiny2mod.entity.DivinityCageEntity;
import com.atlanticpho.destiny2mod.item.GunItem;
import com.atlanticpho.destiny2mod.light.ModAttachmentTypes;
import com.atlanticpho.destiny2mod.perk.*;
import com.atlanticpho.destiny2mod.registry.ModRegistry;
import com.mojang.authlib.GameProfile;
import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.entity.projectile.Arrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.*;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.gametest.*;

/** Real GunItem.shoot -> trace -> accepted damage -> attached entity. */
@GameTestHolder("destiny2mod_divinity") @PrefixGameTestTemplate(false)
public final class SourceDivinityTests {
    @GameTest(template="empty",timeoutTicks=100)
    public static void divinityRealHitsBuildAttachGraceResumeAndExpire(GameTestHelper h){
        var p=player(h);var gun=equip(p,"weapon_4103414242");var target=target(h,p.position().add(0,0,5));
        for(int i=0;i<10;i++){int number=i;h.runAfterDelay(i*2,()->{
            shoot(p,gun,target);
            check(SourceDivinityCombat.active(target)==(number==9),"only ten accepted PvE hits establish the actual sphere; hit="+(number+1));
        });}
        h.runAfterDelay(20,()->{
            var cage=SourceDivinityCombat.cage(target);check(cage!=null&&cage.target()==target,"spawned network entity attaches to exact target id");
            target.setPos(target.position().add(2,0,0));cage.tick();
            check(cage.center().distanceTo(target.getBoundingBox().getCenter())<1e-8&&cage.position().add(0,cage.radius(),0).distanceTo(cage.center())<1e-8,"sphere follows moving host, not the old impact point");
            check(new SourcePerkBridge().debuffCount(target)==1,"Judgment enters shared debuff consumers exactly once");
        });
        h.runAfterDelay(40,()->{
            check(SourceDivinityCombat.active(target),"twenty-two-tick firing gap remains within 1.25 second cage linger");
            shoot(p,gun,target);check(SourceDivinityCombat.active(target),"one accepted hit during linger maintains cage without rebuilding ten hits");
        });
        h.runAfterDelay(64,()->check(SourceDivinityCombat.active(target),"last tick before exact linger deadline remains active"));
        h.runAfterDelay(66,()->{
            check(!SourceDivinityCombat.active(target),"sphere expires after last accepted hit plus twenty-five ticks");
            check(p.level().getEntitiesOfClass(DivinityCageEntity.class,target.getBoundingBox().inflate(2)).isEmpty(),"expired sphere is removed from world, not only a map");
            SourceDivinityCombat.clear(p);target.discard();h.succeed();
        });
    }
    @GameTest(template="empty",timeoutTicks=80)
    public static void divinityBuildupGapTargetSwitchAndSolidCover(GameTestHelper h){
        var p=player(h);var gun=equip(p,"weapon_4103414242");var first=target(h,p.position().add(0,0,5));var other=target(h,p.position().add(3,0,5));
        for(int i=0;i<4;i++)h.runAfterDelay(i*2,()->shoot(p,gun,first));
        h.runAfterDelay(12,()->{shoot(p,gun,first);check(SourceDivinityCombat.buildup(p,gun,first)==1,"more than 0.15 second hit gap resets incomplete buildup");});
        h.runAfterDelay(14,()->{shoot(p,gun,other);check(SourceDivinityCombat.buildup(p,gun,other)==1&&SourceDivinityCombat.buildup(p,gun,first)==0,"switching targets cannot reuse partial progress");});
        for(int i=0;i<10;i++)h.runAfterDelay(16+i*2,()->shoot(p,gun,first));
        h.runAfterDelay(36,()->{
            var cage=SourceDivinityCombat.cage(first);check(cage!=null,"continued real hits establish sphere after target switch");
            Vec3 center=cage.center(),from=center.add(0,0,-3),to=center.add(0,0,3);
            var trace=WeaponShotGeometry.trace(p,from,to);
            check(trace instanceof EntityHitResult hit&&hit.getEntity()==cage,"actual gun geometry selects the precision sphere before host body");
            Vec3 rim=center.add(.48,0,0);
            var rimTrace=WeaponShotGeometry.trace(p,rim.add(0,0,-3),rim.add(0,0,3));
            check(rimTrace instanceof EntityHitResult hit&&hit.getEntity()==cage,"sphere rim wins over its host body without aim-assist inflation stealing the hit");
            Vec3 corner=center.add(cage.radius()*.95,cage.radius()*.95,0);
            check(WeaponShotGeometry.clipSphere(corner.add(0,0,-3),corner.add(0,0,3),center,cage.radius()).isEmpty(),"sphere corners are not the enclosing cube hitbox");
            check(WeaponShotGeometry.trace(p,corner.add(0,0,-3),corner.add(0,0,3)).getType()==HitResult.Type.MISS,"actual trace excludes the sphere AABB corner and uninflated host");
            var wall=BlockPos.containing(center.add(0,0,-1.5));h.getLevel().setBlockAndUpdate(wall,Blocks.STONE.defaultBlockState());
            check(WeaponShotGeometry.trace(p,from,to) instanceof BlockHitResult,"solid wall truncates weakpoint trace");
            h.getLevel().setBlockAndUpdate(wall,Blocks.AIR.defaultBlockState());
            SourceDivinityCombat.clear(p);first.discard();other.discard();h.succeed();
        });
    }
    @GameTest(template="empty",timeoutTicks=80)
    public static void divinityTwoOwnersSharedWeakpointAndPrecisionAreIndependent(GameTestHelper h){
        var first=player(h);var second=player(h);var a=equip(first,"weapon_4103414242");var b=equip(second,"weapon_4103414242");
        var target=target(h,first.position().add(0,0,5));
        for(int i=0;i<5;i++)h.runAfterDelay(i*2,()->{shoot(first,a,target);shoot(second,b,target);check(!SourceDivinityCombat.active(target),"five hits each from two owners cannot combine into ten");});
        for(int i=0;i<5;i++)h.runAfterDelay(10+i*2,()->shoot(first,a,target));
        h.runAfterDelay(20,()->{
            var cage=SourceDivinityCombat.cage(target);check(cage!=null,"first owner independently reaches ten hits");
            var ordinary=equip(second,"weapon_4230965989");var shot=ShotContext.capture(second,ordinary);
            check(shot.headMultiplier()>1,"ally fixture has an actual precision-capable gun");
            target.setHealth(1024);float before=target.getHealth();float expected=PerkBallistics.direct(shot,target,2,true)*1.15f;
            check(cage.hurt(shot.damageSource(second.damageSources().playerAttack(second),false),2),"second player's real weapon impact to attached sphere is accepted");
            near(before-target.getHealth(),expected,"shared sphere routes actual target-profile precision and fifteen percent weaken exactly once");
            target.setHealth(1024);before=target.getHealth();float body=shot.impactDamage(target,2,false);
            target.invulnerableTime=0;target.hurt(shot.damageSource(second.damageSources().playerAttack(second),false),body);
            near(before-target.getHealth(),body*1.15f,"ordinary host body hit remains body damage plus weaken");
            check(!ExoticWeaponEffects.precision(shot,target,false),"ordinary body cannot grant precision perk triggers just because a cage exists");
            var divinity=ShotContext.capture(first,a);target.setHealth(1024);before=target.getHealth();target.invulnerableTime=0;
            target.hurt(divinity.damageSource(first.damageSources().playerAttack(first),false),1);
            near(before-target.getHealth(),1.30f,"Divinity receives thirty percent instead of stacking fifteen and thirty");
            SourceDivinityCombat.clear(first);check(!SourceDivinityCombat.active(target),"another user's partial buildup cannot inherit removed owner's cage");
            SourceDivinityCombat.clear(second);target.discard();h.succeed();
        });
    }
    @GameTest(template="empty",timeoutTicks=80)
    public static void divinityEstablishedOwnersShareOneEntityAndLeaveIndependently(GameTestHelper h){
        var first=player(h);var second=player(h);var a=equip(first,"weapon_4103414242");var b=equip(second,"weapon_4103414242");
        var target=target(h,first.position().add(0,0,5));
        for(int i=0;i<10;i++)h.runAfterDelay(i*2,()->{shoot(first,a,target);shoot(second,b,target);});
        h.runAfterDelay(20,()->{
            var cage=SourceDivinityCombat.cage(target);check(cage!=null,"each independent owner established same target");
            check(target.level().getEntitiesOfClass(DivinityCageEntity.class,target.getBoundingBox().inflate(2)).size()==1,"two owners share exactly one attached entity without stacked weaken");
            SourceDivinityCombat.clear(first);check(SourceDivinityCombat.active(target)&&SourceDivinityCombat.cage(target)==cage,"one owner's exit cannot erase other owner's established contribution");
            var shot=ShotContext.capture(first,a);var forged=new ShotContext(UUID.randomUUID(),shot.weaponId(),shot.weaponSnapshot(),shot.headMultiplier(),shot.playerLight());
            check(!cage.hurt(forged.damageSource(first.damageSources().playerAttack(first),false),1),"forged snapshot shooter cannot route cage damage or steal hit ownership");
            SourceDivinityCombat.clear(second);check(!SourceDivinityCombat.active(target)&&cage.isRemoved(),"last owner cleanup removes shared weakpoint entity");
            target.discard();h.succeed();
        });
    }
    @GameTest(template="empty",timeoutTicks=190)
    public static void divinityPenanceActualFirstAndRepeatTimers(GameTestHelper h){
        var p=player(h);var gun=equip(p,"weapon_4103414242");var target=target(h,p.position().add(0,0,5));
        final long[] firstPulse={Long.MIN_VALUE};
        for(int i=0;i<=78;i++){int tick=i*2;h.runAfterDelay(tick,()->{
            target.setHealth(1024);float before=target.getHealth();shoot(p,gun,target);float lost=before-target.getHealth();
            if(tick==76){check(SourceDivinityCombat.cage(target).pulse()==Long.MIN_VALUE&&lost<10,"first Penance cannot trigger before three seconds of maintained cage");}
            if(tick==78){firstPulse[0]=SourceDivinityCombat.cage(target).pulse();check(firstPulse[0]==p.level().getGameTime()&&lost>900&&target.isAlive(),"first eligible real hit emits one 1060-source Penance plus thirty percent weaken");}
            if(tick==136)check(SourceDivinityCombat.cage(target).pulse()==firstPulse[0]&&lost<10,"repeat Penance cannot trigger before three seconds");
            if(tick==138)check(SourceDivinityCombat.cage(target).pulse()==p.level().getGameTime()&&lost>900,"repeat deadline emits second Penance without recursive buildup");
        });}
        h.runAfterDelay(158,()->{SourceDivinityCombat.clear(p);target.discard();h.succeed();});
    }
    @GameTest(template="empty",timeoutTicks=130)
    public static void divinityPulseWhileBeamPaused(GameTestHelper h){
        var p=player(h);var gun=equip(p,"weapon_4103414242");var target=target(h,p.position().add(0,0,5));
        for(int i=0;i<=34;i++)h.runAfterDelay(i*2,()->{
            target.setHealth(1024);shoot(p,gun,target);
        });
        h.runAfterDelay(76,()->{
            check(SourceDivinityCombat.cage(target).pulse()==Long.MIN_VALUE,"no early trigger during grace");
            target.setHealth(1024);
        });
        h.runAfterDelay(81,()->{
            var cage=SourceDivinityCombat.cage(target);
            check(cage!=null&&cage.pulse()-cage.born()==60&&target.getHealth()<124,
                "the live group dispatches once even without a new beam hit");
            SourceDivinityCombat.clear(p);target.discard();h.succeed();
        });
    }
    // The no-drop assertion scans a 12-block radius. Run it outside the
    // neighboring fixtures that intentionally create item and XP drops.
    @GameTest(template="empty",timeoutTicks=150,batch="divinity_no_drops")
    public static void divinityTrainingPenanceHasNoLootXpOrProgress(GameTestHelper h){
        var p=player(h);var gun=equip(p,"weapon_4103414242");var target=target(h,p.position().add(0,0,5));
        target.getPersistentData().putBoolean("D2RangeTarget",true);target.addTag("D2RangeTarget");
        gun.set(ModDataComponents.CATALYST_KILLS.get(),10);p.setData(ModAttachmentTypes.GLIMMER.get(),10000);int xp=p.totalExperience;
        for(int i=0;i<=39;i++){int tick=i*2;h.runAfterDelay(tick,()->{
            check(!target.isRemoved(),"training target remains alive before scheduled Penance");target.setHealth(tick==78?60:1024);shoot(p,gun,target);
        });}
        h.runAfterDelay(80,()->{
            check(target.isRemoved(),"real Penance kills/discards training fixture through normal training guard");
            check(gun.getOrDefault(ModDataComponents.CATALYST_KILLS.get(),0)==10&&p.totalExperience==xp&&p.getData(ModAttachmentTypes.GLIMMER.get())==10000,"training Penance cannot award catalyst progress, XP or currency");
            check(h.getLevel().getEntitiesOfClass(ItemEntity.class,p.getBoundingBox().inflate(12)).isEmpty()
                &&h.getLevel().getEntitiesOfClass(ExperienceOrb.class,p.getBoundingBox().inflate(12)).isEmpty(),"training cage/Penance create no item or XP entities");
            SourceDivinityCombat.clear(p);h.succeed();
        });
    }
    // Keep this unshielded flight lane out of other tests’ line of fire.
    @GameTest(template="empty",batch="divinity_vanillapiercingarrow",timeoutTicks=70)
    public static void divinityVanillaPiercingArrowCountsCageAndHostOnce(GameTestHelper h){
        var p=player(h);var gun=equip(p,"weapon_4103414242");var chunks=new FlightChunks(h.getLevel(),p.position(),p.position().add(0,0,12));
        var host=projectileTarget(h,p.position().add(0,0,5));
        var behind=projectileTarget(h,host.position().add(0,0,2));var third=projectileTarget(h,host.position().add(0,0,4));
        final FlightArrow[] arrow={null};final int[] expectedFirst={-1};
        for(int i=0;i<10;i++)h.runAfterDelay(i*2,()->shoot(p,gun,host));
        h.runAfterDelay(20,flightChecked(chunks,()->{
            check(SourceDivinityCombat.cage(host)!=null,"actual Divinity shots establish cage before vanilla arrow flight");
            expectedFirst[0]=SourceDivinityCombat.cage(host).getId();
            prepareFlight("arrow-before",host,behind,third);
            arrow[0]=new FlightArrow(h.getLevel(),p,host);
            var arrowData=new net.minecraft.nbt.CompoundTag();arrow[0].addAdditionalSaveData(arrowData);
            arrowData.putByte("PierceLevel",(byte)1);arrow[0].readAdditionalSaveData(arrowData);
            check(arrow[0].getPierceLevel()==1,"vanilla persisted PierceLevel creates a real Piercing I arrow");
            arrow[0].setBaseDamage(2);arrow[0].setNoGravity(true);
            arrow[0].setPos(host.getBoundingBox().getCenter().add(0,0,-2));arrow[0].setDeltaMovement(new Vec3(0,0,1));
            check(h.getLevel().isPositionEntityTicking(arrow[0].blockPosition()),"arrow lane chunk is ENTITY_TICKING before real flight");
            check(h.getLevel().addFreshEntity(arrow[0]),"actual vanilla arrow is accepted by ServerLevel.addFreshEntity");
            projectileState("arrow-added",arrow[0]);
            arrow[0].candidateState("arrow-added");
        }));
        h.runAfterDelay(32,()->{
            try {
            flightState("arrow-after",host,behind,third);
            projectileState("arrow-after",arrow[0]);check(arrow[0].tickCount>0,"arrow must receive natural server entity ticks");
            check(arrow[0].firstEntity==expectedFirst[0],"real Piercing I arrow first impact must be the attached sphere, actual="+arrow[0].firstEntity+" expected="+expectedFirst[0]);
            near(1024-host.getHealth(),2*1.15f,"real Piercing I arrow damages cage host once, without a second body impact");
            check(behind.getHealth()<1024,"real Piercing I arrow retains its second logical-target budget for target behind cage host");
            check(third.getHealth()==1024,"Piercing I still stops after two logical targets rather than granting extra budget");
            h.succeed();
            } finally {if(arrow[0]!=null)arrow[0].discard();SourceDivinityCombat.clear(p);host.discard();behind.discard();third.discard();chunks.close();}
        });
    }
    // Keep this unshielded flight lane out of other tests’ line of fire.
    @GameTest(template="empty",batch="divinity_armorpiercingbullet",timeoutTicks=70)
    public static void divinityArmorPiercingBulletCountsCageAndHostOnce(GameTestHelper h){
        var p=player(h);var gun=equip(p,"weapon_4103414242");var chunks=new FlightChunks(h.getLevel(),p.position(),p.position().add(0,0,12));
        var host=projectileTarget(h,p.position().add(0,0,5));
        var behind=projectileTarget(h,host.position().add(0,0,2));var third=projectileTarget(h,host.position().add(0,0,4));
        final FlightBullet[] bullet={null};final float[] expected={0};final int[] expectedFirst={-1};
        for(int i=0;i<10;i++)h.runAfterDelay(i*2,()->shoot(p,gun,host));
        h.runAfterDelay(20,flightChecked(chunks,()->{
            check(SourceDivinityCombat.cage(host)!=null,"actual Divinity shots establish cage before AP bullet flight");
            expectedFirst[0]=SourceDivinityCombat.cage(host).getId();
            var ordinary=equip(p,"weapon_4230965989");
            ordinary.set(ModDataComponents.WEAPON_PERK_DATA.get(),new WeaponPerkData(null,null,
                ResourceLocation.parse("destiny2mod:source_1968497646"),List.of(),0,List.of(),0,List.of(),0,0,0,0,WeaponPerkData.MasterworkStat.RANGE,List.of()));
            check(PerkBallistics.piercing(ordinary),"bullet fixture selects actual original armor-piercing-rounds identity");
            var shot=ShotContext.capture(p,ordinary);check(shot.headMultiplier()>1,"AP bullet retains precision-capable shot snapshot");
            expected[0]=PerkBallistics.direct(shot,host,2,true)*1.15f;prepareFlight("bullet-before",host,behind,third);
            bullet[0]=new FlightBullet(h.getLevel(),p,host);
            bullet[0].setShotContext(shot);bullet[0].setPos(host.getBoundingBox().getCenter().add(0,0,-2));bullet[0].setDeltaMovement(new Vec3(0,0,1));
            check(h.getLevel().isPositionEntityTicking(bullet[0].blockPosition()),"bullet lane chunk is ENTITY_TICKING before real flight");
            check(h.getLevel().addFreshEntity(bullet[0]),"actual AP bullet is accepted by ServerLevel.addFreshEntity");
            projectileState("bullet-added",bullet[0]);
            bullet[0].candidateState("bullet-added");
        }));
        h.runAfterDelay(32,()->{
            try {
            flightState("bullet-after",host,behind,third);
            projectileState("bullet-after",bullet[0]);check(bullet[0].tickCount>0,"bullet must receive natural server entity ticks");
            check(bullet[0].firstEntity==expectedFirst[0],"real AP bullet first impact must be the attached sphere, actual="+bullet[0].firstEntity+" expected="+expectedFirst[0]);
            near(1024-host.getHealth(),expected[0],"real AP bullet applies sphere precision once and excludes its host from repeat body damage");
            check(behind.getHealth()<1024,"real AP bullet continues from sphere to the target behind its host");
            check(third.getHealth()==1024&&bullet[0].isRemoved(),"AP bullet preserves one-extra-target limit and then discards");
            h.succeed();
            } finally {if(bullet[0]!=null)bullet[0].discard();SourceDivinityCombat.clear(p);host.discard();behind.discard();third.discard();chunks.close();}
        });
    }
    private static final Map<net.minecraft.server.level.ServerLevel,Map<Long,ForcedFlightChunk>> FLIGHT_CHUNKS=new WeakHashMap<>();
    private static final class ForcedFlightChunk {int users;boolean previouslyForced;}
    /** Per-lane chunk leases preserve existing GameTest tickets and other
     * concurrent flight fixtures that happen to share the same chunk. */
    private static final class FlightChunks implements AutoCloseable {
        final net.minecraft.server.level.ServerLevel level;final Set<Long> chunks=new HashSet<>();boolean closed;
        FlightChunks(net.minecraft.server.level.ServerLevel level,Vec3 from,Vec3 to){
            this.level=level;var shared=FLIGHT_CHUNKS.computeIfAbsent(level,key->new HashMap<>());
            int minX=Math.floorDiv((int)Math.floor(Math.min(from.x,to.x)-1),16),maxX=Math.floorDiv((int)Math.floor(Math.max(from.x,to.x)+1),16);
            int minZ=Math.floorDiv((int)Math.floor(Math.min(from.z,to.z)-1),16),maxZ=Math.floorDiv((int)Math.floor(Math.max(from.z,to.z)+1),16);
            for(int x=minX;x<=maxX;x++)for(int z=minZ;z<=maxZ;z++){
                long key=net.minecraft.world.level.ChunkPos.asLong(x,z);chunks.add(key);
                var state=shared.computeIfAbsent(key,id->{var value=new ForcedFlightChunk();value.previouslyForced=level.getForcedChunks().contains(id);return value;});
                state.users++;level.setChunkForced(x,z,true);level.getChunk(x,z);
            }
        }
        @Override public void close(){
            if(closed)return;closed=true;var shared=FLIGHT_CHUNKS.get(level);if(shared==null)return;
            for(long key:chunks){var state=shared.get(key);if(state!=null&&--state.users==0){
                if(!state.previouslyForced)level.setChunkForced(net.minecraft.world.level.ChunkPos.getX(key),net.minecraft.world.level.ChunkPos.getZ(key),false);
                shared.remove(key);
            }}
            if(shared.isEmpty())FLIGHT_CHUNKS.remove(level);
        }
    }
    private static Runnable flightChecked(FlightChunks chunks,Runnable action){return ()->{try{action.run();}catch(RuntimeException|Error failure){chunks.close();throw failure;}};}
    private static void projectileState(String phase,Entity entity){
        com.atlanticpho.destiny2mod.Destiny2Mod.LOGGER.info("[DivinityFlight] {} projectile={} age={} removed={} reason={} position={} motion={} entityTicking={}",
            phase,entity.getId(),entity.tickCount,entity.isRemoved(),entity.getRemovalReason(),entity.position(),entity.getDeltaMovement(),
            entity.level() instanceof net.minecraft.server.level.ServerLevel server&&server.isPositionEntityTicking(entity.blockPosition()));
    }
    private static Zombie projectileTarget(GameTestHelper h,Vec3 pos){
        var value=target(h,pos);
        // A non-armour head item blocks vanilla Zombie sunburn without
        // changing the zero-armour projectile damage expectation.
        value.setItemSlot(EquipmentSlot.HEAD,new ItemStack(Items.CARVED_PUMPKIN));return value;
    }
    private static void prepareFlight(String phase,Zombie... targets){
        for(var target:targets){target.setHealth(1024);target.invulnerableTime=0;target.setRemainingFireTicks(0);}
        flightState(phase,targets);
    }
    private static void flightState(String phase,Zombie... targets){
        for(var target:targets){var cage=SourceDivinityCombat.cage(target);
            com.atlanticpho.destiny2mod.Destiny2Mod.LOGGER.info("[DivinityFlight] {} target={} health={} fire={} position={} cage={}",
                phase,target.getId(),target.getHealth(),target.getRemainingFireTicks(),target.position(),cage==null?-1:cage.getId());
        }
    }
    private static void flightHit(String phase,Entity entity){
        var host=entity instanceof DivinityCageEntity cage?cage.target():entity instanceof LivingEntity living?living:null;
        com.atlanticpho.destiny2mod.Destiny2Mod.LOGGER.info("[DivinityFlight] {} actual={} kind={} logical={} hostHealth={} fire={} position={}",
            phase,entity.getId(),entity.getClass().getSimpleName(),SourceDivinityCombat.projectileTargetId(entity),
            host==null?-1:host.getHealth(),entity.getRemainingFireTicks(),entity.position());
    }
    /** Read both the combat-owned reference and the actual world query. A query
     * that accidentally excludes the sphere must not hide it from diagnostics. */
    private static void flightCageState(String phase,Entity projectile,LivingEntity host,java.util.function.Predicate<Entity> canHit){
        Vec3 from=projectile.position(),to=from.add(projectile.getDeltaMovement());
        var block=projectile.level().clip(new net.minecraft.world.level.ClipContext(from,to,
            net.minecraft.world.level.ClipContext.Block.COLLIDER,net.minecraft.world.level.ClipContext.Fluid.NONE,projectile));
        if(block.getType()!=HitResult.Type.MISS)to=block.getLocation();
        AABB search=projectile.getBoundingBox().expandTowards(projectile.getDeltaMovement()).inflate(1);
        var all=projectile.level().getEntities(projectile,search,entity->true);
        var accepted=projectile.level().getEntities(projectile,search,canHit);
        var cage=SourceDivinityCombat.cage(host);
        com.atlanticpho.destiny2mod.Destiny2Mod.LOGGER.info("[DivinityFlight] {} candidate-query projectile={} host={} search={} all={} accepted={} cage={}",
            phase,projectile.getId(),host.getId(),search,all.stream().map(Entity::getId).toList(),accepted.stream().map(Entity::getId).toList(),cage==null?-1:cage.getId());
        if(cage==null)return;
        var sphere=WeaponShotGeometry.clipSphere(from,to,cage.center(),cage.radius());
        var body=host.getBoundingBox().clip(from,to);var inflatedBody=host.getBoundingBox().inflate(.3).clip(from,to);
        com.atlanticpho.destiny2mod.Destiny2Mod.LOGGER.info("[DivinityFlight] {} cage-state projectile={} cage={} age={} removed={} alive={} pickable={} projectileEligible={} canHit={} worldIdentity={} hostIdentity={} center={} bbox={} intersectsSearch={} queryContains={} until={} gameTime={} sphereEntry={} sphereDistance={} bodyEntry={} bodyDistance={} inflatedBodyEntry={}",
            phase,projectile.getId(),cage.getId(),cage.tickCount,cage.isRemoved(),cage.isAlive(),cage.isPickable(),cage.canBeHitByProjectile(),canHit.test(cage),
            projectile.level().getEntity(cage.getId())==cage,cage.target()==host,cage.center(),cage.getBoundingBox(),search.intersects(cage.getBoundingBox()),all.contains(cage),cage.until(),projectile.level().getGameTime(),
            sphere,sphere.map(from::distanceTo).orElse(-1.0),body,body.map(from::distanceTo).orElse(-1.0),inflatedBody);
    }
    private static final class FlightArrow extends Arrow {
        final LivingEntity host;int firstEntity=-1;
        FlightArrow(net.minecraft.world.level.Level level,LivingEntity owner,LivingEntity host){super(level,owner,new ItemStack(Items.ARROW),null);this.host=host;}
        void candidateState(String phase){flightCageState(phase,this,host,this::canHitEntity);}
        @Override public void tick(){projectileState("arrow-natural-tick",this);candidateState("arrow-natural-tick");super.tick();}
        @Override protected void onHitEntity(EntityHitResult hit){
            if(firstEntity<0)firstEntity=hit.getEntity().getId();
            flightHit("arrow-natural-hit-before",hit.getEntity());super.onHitEntity(hit);flightHit("arrow-natural-hit-after",hit.getEntity());
        }
    }
    private static final class FlightBullet extends com.atlanticpho.destiny2mod.entity.DestinyBullet {
        final LivingEntity host;int firstEntity=-1;
        FlightBullet(net.minecraft.world.level.Level level,LivingEntity owner,LivingEntity host){super(level,owner,2,1,0,40);this.host=host;}
        void candidateState(String phase){flightCageState(phase,this,host,this::canHitEntity);}
        @Override public void tick(){
            projectileState("bullet-natural-tick",this);
            candidateState("bullet-natural-tick");
            var trace=net.minecraft.world.entity.projectile.ProjectileUtil.getHitResultOnMoveVector(this,this::canHitEntity);
            if(trace instanceof EntityHitResult hit)flightHit("bullet-ProjectileUtil-move",hit.getEntity());
            super.tick();
        }
        @Override protected void onHitEntity(EntityHitResult hit){
            if(firstEntity<0)firstEntity=hit.getEntity().getId();
            flightHit("bullet-natural-hit-before",hit.getEntity());super.onHitEntity(hit);flightHit("bullet-natural-hit-after",hit.getEntity());
        }
    }
    private static ServerPlayer player(GameTestHelper h){var p=new FakePlayer(h.getLevel(),new GameProfile(UUID.randomUUID(),"DivinityTest"));p.setPos(Vec3.atBottomCenterOf(h.absolutePos(new BlockPos(2,22,1))));return p;}
    private static ItemStack equip(ServerPlayer p,String id){var gun=new ItemStack(ModRegistry.GENERATED_GUNS.get(id).value());((GunItem)gun.getItem()).initializeStoredComponents(gun);gun.set(ModDataComponents.GUN_AMMO.get(),200);p.getInventory().selected=0;p.getInventory().setItem(0,gun);return gun;}
    private static Zombie target(GameTestHelper h,Vec3 pos){
        var target=h.spawn(EntityType.ZOMBIE,new BlockPos(1,22,1));target.setPos(pos);target.setNoAi(true);target.setNoGravity(true);
        target.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH).setBaseValue(1024);target.setHealth(1024);
        target.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.ARMOR).setBaseValue(0);
        target.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.KNOCKBACK_RESISTANCE).setBaseValue(1);return target;
    }
    private static void shoot(ServerPlayer p,ItemStack gun,Zombie target){var d=target.getBoundingBox().getCenter().subtract(p.getEyePosition());p.setYRot((float)Math.toDegrees(Math.atan2(-d.x,d.z)));p.setXRot((float)Math.toDegrees(Math.atan2(-d.y,d.horizontalDistance())));((GunItem)gun.getItem()).shoot(null,gun,p::getXRot,p::getYRot,p);}
    private static void check(boolean value,String why){if(!value)throw new GameTestAssertException(why);}
    private static void near(float actual,float expected,String why){check(Math.abs(actual-expected)<.0002,why+": "+actual+" != "+expected);}
}
