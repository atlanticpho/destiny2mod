package com.atlanticpho.destiny2mod.gametest;

import com.atlanticpho.destiny2mod.ability.*;
import com.atlanticpho.destiny2mod.armor.*;
import com.atlanticpho.destiny2mod.combat.*;
import com.atlanticpho.destiny2mod.entity.GuardianSkillProjectileEntity;
import com.atlanticpho.destiny2mod.light.ModAttachmentTypes;
import com.atlanticpho.destiny2mod.registry.ModRegistry;
import com.mojang.authlib.GameProfile;
import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.gametest.*;

/** Production damage events, swept knife/grenade collision and live server
 * cooldowns. No original VFX or multiplayer-rendering acceptance is implied. */
@GameTestHolder("destiny2mod_native_melee") @PrefixGameTestTemplate(false)
public final class SolarGameplayContinuationTests {
    @GameTest(template="empty",timeoutTicks=30)
    public static void solarWeaponGrantsUseStrongestAndOtherOwnersSurviveCleanup(GameTestHelper h){
        var hunter=player(h,GuardianClass.HUNTER,180);var first=player(h,GuardianClass.WARLOCK,180);var second=player(h,GuardianClass.WARLOCK,180);
        first.setPos(hunter.position().add(1,0,0));second.setPos(hunter.position().add(-1,0,0));
        var team=team(h,hunter,first,second);var target=target(h,hunter.position().add(0,0,3));var floors=new ArrayList<BlockPos>();
        try{
            float baseline=gunDamage(hunter,target);check(baseline>0,"unbuffed production gun damage positive control");
            precisionKnife(hunter,target,6101);check(NativeMeleeStatuses.radiant(hunter),"real lightweight collision grants radiance");
            well(first,floors);well(second,floors);
            near(gunDamage(hunter,target),baseline*1.25f,"Lightweight and two Wells use one strongest multiplier");
            NativeRoamingSupers.clear(first);
            near(gunDamage(hunter,target),baseline*1.25f,"retiring one Well keeps the other Well and melee grant");
            NativeMeleeGameplay.clear(hunter);
            near(gunDamage(hunter,target),baseline*1.25f,"retiring melee radiance keeps the surviving Well");
            NativeRoamingSupers.clear(second);
            near(gunDamage(hunter,target),baseline,"last native grant retirement returns to original damage");
            h.succeed();
        }finally{floors.forEach(p->h.getLevel().setBlockAndUpdate(p,Blocks.AIR.defaultBlockState()));cleanup(hunter);cleanup(first);cleanup(second);target.discard();h.getLevel().getScoreboard().removePlayerTeam(team);}
    }
    @GameTest(template="empty",timeoutTicks=125)
    public static void goldenGunUsesLightweightPrecisionRadiance(GameTestHelper h){
        var hunter=player(h,GuardianClass.HUNTER,190);configureSuper(hunter,375052469L);var target=target(h,hunter.position().add(0,0,6));aim(hunter,target.getBoundingBox().getCenter());
        try{
            hunter.setData(ModAttachmentTypes.SUPER_CHARGE.get(),FistsRules.CHARGE);
            NativeMeleeAnimations.requestAction(hunter,NativeSuperAnimations.selected(hunter));
            check(GuardianActionAuthority.tracking(hunter,GuardianActionAuthority.Channel.HUNTER_THROW)!=null,"real Golden action accepted");
            NativeHunterSolarSuperTests.pump(h,hunter);
            h.runAfterDelay(NativeHunterSolarSuperTests.readyDelay(hunter),()->{try{
                check(NativeRoamingSupers.owns(hunter),"real scheduled Golden release exists");float health=target.getHealth();NativeRoamingSupers.request(hunter,5);float baseline=health-target.getHealth();
                check(baseline>0,"unbuffed Golden Gun positive control");
                h.runAfterDelay(8,()->{
                    try{precisionKnife(hunter,target,6202);check(NativeMeleeStatuses.radiant(hunter),"real lightweight hit remains an independent grant during Golden Gun");
                        aim(hunter,target.getBoundingBox().getCenter());target.invulnerableTime=0;float before=target.getHealth();NativeRoamingSupers.request(hunter,5);
                        near(before-target.getHealth(),baseline*1.25f,"Golden Gun consumes the actual lightweight radiance multiplier");h.succeed();
                    }finally{cleanup(hunter);target.discard();}
                });
            }catch(Throwable ex){cleanup(hunter);target.discard();throw ex;}});
        }catch(Throwable ex){cleanup(hunter);target.discard();throw ex;}
    }
    @GameTest(template="empty",timeoutTicks=75)
    public static void songRecoveryIncludesAlliedClassCooldownAndDoesNotStack(GameTestHelper h){
        var first=player(h,GuardianClass.WARLOCK,200);var second=player(h,GuardianClass.WARLOCK,200);second.setPos(first.position().add(1,0,0));
        var ally=player(h,GuardianClass.HUNTER,200);ally.setPos(first.position().add(-1,0,0));
        var outside=player(h,GuardianClass.HUNTER,200);outside.setPos(first.position().add(12,0,0));
        var blocked=player(h,GuardianClass.HUNTER,200);blocked.setPos(first.position().add(0,0,4));var team=team(h,first,second,ally,outside,blocked);
        var walls=new ArrayList<BlockPos>();for(int x=-2;x<=2;x++)for(int y=0;y<3;y++){var p=BlockPos.containing(first.position().add(x,y,2));walls.add(p);h.getLevel().setBlockAndUpdate(p,Blocks.STONE.defaultBlockState());}
        Runnable finish=()->{walls.forEach(p->h.getLevel().setBlockAndUpdate(p,Blocks.AIR.defaultBlockState()));for(var p:List.of(first,second,ally,outside,blocked))cleanup(p);h.getLevel().getScoreboard().removePlayerTeam(team);};
        try{
            configureSuper(first,2274196884L);configureSuper(second,2274196884L);activate(first,2274196884L);activate(second,2274196884L);
            int delay=(int)(10-h.getLevel().getGameTime()%10);
            h.runAfterDelay(delay,()->{
                resetCooldowns(ally,outside,blocked);
                h.runAfterDelay(1,()->{
                    try{
                        cooldownDifference(ally,outside,10,"two overlapping Songs grant one recovery pulse for every ability");
                        cooldownDifference(blocked,outside,0,"solid cover blocks allied recovery");
                        var snapshot=NativeRoamingSupers.trackingSong(first);
                        check(snapshot!=null&&snapshot.phase()==com.atlanticpho.destiny2mod.network.SongOfFlameFxPacket.RESUME
                            &&snapshot.sourceTick()<snapshot.publicationTick(),"late Song tracking carries the original release clock");
                        NativeRoamingSupers.clear(first);
                        check(NativeRoamingSupers.trackingSong(first)==null,"retired Song cannot resume for a new observer");
                        h.runAfterDelay(9,()->{resetCooldowns(ally,outside,blocked);h.runAfterDelay(1,()->{
                            try{cooldownDifference(ally,outside,10,"second owner's independent Song survives first owner cleanup");NativeRoamingSupers.clear(second);
                                h.runAfterDelay(9,()->{resetCooldowns(ally,outside,blocked);h.runAfterDelay(1,()->{
                                    try{cooldownDifference(ally,outside,0,"retiring the last Song stops every extra cooldown recovery");h.succeed();}finally{finish.run();}
                                });});
                            }catch(Throwable ex){finish.run();throw ex;}
                        });});
                    }catch(Throwable ex){finish.run();throw ex;}
                });
            });
        }catch(Throwable ex){finish.run();throw ex;}
    }
    @GameTest(template="empty",timeoutTicks=35)
    public static void healingGrenadeTreatsProtectedPlayersAsAllies(GameTestHelper h){
        var owner=player(h,GuardianClass.HUNTER,210);var friend=player(h,GuardianClass.HUNTER,210);friend.setPos(owner.position().add(0,0,2));friend.setHealth(4);friend.getFoodData().setFoodLevel(0);
        try{
            var options=NativeGrenadeAnimations.options(GuardianClass.HUNTER,GuardianElement.SOLAR);for(int i=0;i<options.size();i++)if(options.get(i).inventoryHash()==1841016428L)NativeGrenadeAnimations.select(owner,i);
            aim(owner,friend.getBoundingBox().getCenter());NativeGrenadeGameplay.release(owner,1841016428L,6401);
            var flights=projectiles(owner,"grenade");check(flights.size()==1,"normal healing grenade release creates one server transport");var grenade=flights.getFirst();
            for(int tick=0;tick<20&&!grenade.isRemoved()&&!grenade.isResting();tick++)grenade.tick();
            check(grenade.isResting()&&!grenade.isRemoved(),"allied-body collision retains the physical healing carrier pending pickup");
            check(grenade.getZ()>=friend.getBoundingBox().minZ-.3,"healing grenade leaves the thrower's body and reaches the protected ally");
            h.runAfterDelay(2,()->{
                try{check(!owner.isAlliedTo(friend)&&!owner.canHarmPlayer(friend),"protected player fixture has no scoreboard team");
                    check(friend.getHealth()>4&&grenade.isRemoved(),"allied pickup heals and retires the carrier");h.succeed();
                }finally{cleanup(owner);cleanup(friend);}
            });
        }catch(Throwable ex){cleanup(owner);cleanup(friend);throw ex;}
    }
    @GameTest(template="empty",timeoutTicks=45)
    public static void bladeBarrageDistinctServerKnivesDamageOnceEach(GameTestHelper h){
        NativeHunterSolarSuperTests.bladeTwoFansOwnTwelveIndependentCollisionsAndDuplicateCallbacksAreIgnored(h);
    }
    @GameTest(template="empty",timeoutTicks=155)
    public static void marksmanPrecisionOrbsRequirePaidShotAndDeduplicatePenetrationAndKills(GameTestHelper h){
        NativeHunterSolarSuperTests.marksmanPaidPrecisionPenetrationEmitsOneOrbPerShot(h);
    }
    @GameTest(template="empty")
    public static void sourceImpactTerminalCodecPreservesPhaseIndicesAndProtocolFloor(GameTestHelper h){
        var phases=com.atlanticpho.destiny2mod.network.GuardianElementEffectPacket.PHASES;
        check(phases.equals(List.of("impact","field_start","field_stop","super_start","super_stop","beam","impact_stop","impact_child","impact_guided","field_charged","void_contact","field_trap","field_actor","void_shield_modified","impact_winter","wrath_prepare","wrath_hit","splinter_contact","splinter_stick","splinter_attached","splinter_attached_winter","splinter_crystal","splinter_crystal_winter")),"Winter modifier retains index 14 with staff and splinter events appended");
        for(var phase:phases){var bytes=io.netty.buffer.Unpooled.buffer();try{
            var packet=new com.atlanticpho.destiny2mod.network.GuardianElementEffectPacket(1,2202441959L,GuardianElement.SOLAR,phase,Vec3.ZERO,Vec3.ZERO,2,phase.endsWith("_stop")?0:12,6701,100);
            com.atlanticpho.destiny2mod.network.GuardianElementEffectPacket.STREAM_CODEC.encode(bytes,packet);
            check(packet.equals(com.atlanticpho.destiny2mod.network.GuardianElementEffectPacket.STREAM_CODEC.decode(bytes)),"round-trip exact phase and identity "+phase);
        }finally{bytes.release();}}
        var invalid=io.netty.buffer.Unpooled.buffer();try{
            net.minecraft.network.codec.ByteBufCodecs.VAR_INT.encode(invalid,1);net.minecraft.network.codec.ByteBufCodecs.VAR_LONG.encode(invalid,2202441959L);
            net.minecraft.network.codec.ByteBufCodecs.VAR_INT.encode(invalid,GuardianElement.SOLAR.ordinal());net.minecraft.network.codec.ByteBufCodecs.VAR_INT.encode(invalid,phases.size());
            boolean rejected=false;try{com.atlanticpho.destiny2mod.network.GuardianElementEffectPacket.STREAM_CODEC.decode(invalid);}catch(io.netty.handler.codec.DecoderException expected){rejected=true;}
            check(rejected,"first unknown phase index is rejected");
        }finally{invalid.release();}
        try{var version=com.atlanticpho.destiny2mod.network.NetworkHandler.class.getDeclaredField("PROTOCOL_VERSION");version.setAccessible(true);check(Integer.parseInt((String)version.get(null))>=69,"Winter impact requires protocol 69");}
        catch(ReflectiveOperationException ex){throw new GameTestAssertException("Cannot inspect actual protocol version: "+ex);}
        h.succeed();
    }
    @GameTest(template="empty")
    public static void sourceImpactSurvivesBodyEndAndClearPublishesExactTerminal(GameTestHelper h){
        var owner=player(h,GuardianClass.HUNTER,240);long id=GuardianElementFx.nextId();
        try{
            var entry=NativeMeleeAnimations.options(GuardianClass.HUNTER,GuardianElement.SOLAR).getFirst();NativeMeleeAnimations.requestPreview(owner,entry);
            GuardianElementFx.sourceImpact(owner,2202441959L,GuardianElement.SOLAR,owner.position().add(0,0,4),new Vec3(0,0,1),3,12,100,id);
            NativeMeleeAnimations.cancel(owner);
            var terminal=GuardianElementFx.clear(owner);check(terminal.size()==1,"normal body-animation end leaves released impact in the server source ledger");
            var packet=terminal.getFirst();check(packet.phase().equals("impact_stop")&&packet.ownerId()==owner.getId()&&packet.eventId()==id&&packet.inventoryHash()==2202441959L&&packet.durationTicks()==0,
                "explicit clear publishes exact same owner/hash/event identity with terminal phase");
            check(GuardianElementFx.clear(owner).isEmpty(),"repeated clear cannot publish a duplicate terminal");
            GuardianElementFx.sourceImpact(owner,2202441959L,GuardianElement.SOLAR,owner.position(),Vec3.ZERO,3,12,100,GuardianElementFx.nextId());
            check(GuardianLoadouts.selectElement(owner,GuardianElement.VOID).accepted(),"normal server element selection succeeds after body end");
            check(GuardianElementFx.clear(owner).isEmpty(),"element selection already retires the released impact scope");
            boolean rejected=false;try{GuardianElementFx.sourceImpact(owner,3969294337L,GuardianElement.SOLAR,owner.position(),Vec3.ZERO,3,12,100,GuardianElementFx.nextId());}catch(IllegalArgumentException expected){rejected=true;}
            check(rejected,"cancelable-impact entry cannot admit another skill or replace its field lifecycle");h.succeed();
        }finally{cleanup(owner);}
    }
    private static ServerPlayer player(GameTestHelper h,GuardianClass kind,int height){
        var owner=new FakePlayer(h.getLevel(),new GameProfile(UUID.randomUUID(),"Solar"+UUID.randomUUID().toString().substring(0,8))){
            @Override public boolean hasDisconnected(){return false;}
            @Override public boolean canHarmPlayer(Player other){return false;}
        };
        owner.setGameMode(GameType.SURVIVAL);owner.setNoGravity(true);owner.setPos(Vec3.atBottomCenterOf(h.absolutePos(new BlockPos(2,height,1))));owner.setYRot(0);owner.setXRot(0);
        owner.setData(ModAttachmentTypes.CLASS_CHOSEN.get(),true);owner.setData(ModAttachmentTypes.GUARDIAN_CLASS.get(),kind);owner.setData(ModAttachmentTypes.GUARDIAN_LOADOUT.get(),GuardianLoadout.empty(kind,GuardianElement.SOLAR));h.getLevel().addNewPlayer(owner);return owner;
    }
    private static net.minecraft.world.scores.PlayerTeam team(GameTestHelper h,ServerPlayer... players){var team=h.getLevel().getScoreboard().addPlayerTeam("solar_"+UUID.randomUUID().toString().substring(0,8));for(var p:players)h.getLevel().getScoreboard().addPlayerToTeam(p.getScoreboardName(),team);return team;}
    private static void configureSuper(ServerPlayer p,long hash){var options=NativeSuperAnimations.options(p.getData(ModAttachmentTypes.GUARDIAN_CLASS.get()),GuardianElement.SOLAR);for(int i=0;i<options.size();i++)if(options.get(i).inventoryHash()==hash){NativeSuperAnimations.select(p,i);return;}throw new GameTestAssertException("missing super "+hash);}
    private static void activate(ServerPlayer p,long hash){long cast=NativeRoamingSuperTests.actionIdentity(p);p.setData(ModAttachmentTypes.SUPER_CHARGE.get(),FistsRules.CHARGE);var profile=NativeRoamingSupers.profile(hash);check(NativeRoamingSupers.ready(p,profile),"paid super positive control");NativeRoamingSupers.spend(p,profile);NativeRoamingSupers.release(p,hash,cast);check(NativeRoamingSupers.owns(p),"super actually released");}
    private static void well(ServerPlayer p,List<BlockPos> floors){var floor=BlockPos.containing(p.position()).below();floors.add(floor);p.serverLevel().setBlockAndUpdate(floor,Blocks.STONE.defaultBlockState());configureSuper(p,2274196887L);activate(p,2274196887L);}
    private static LivingEntity target(GameTestHelper h,Vec3 at){var target=EntityType.IRON_GOLEM.create(h.getLevel());target.setNoAi(true);target.setNoGravity(true);target.setPos(at);target.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH).setBaseValue(1000);target.setHealth(1000);h.getLevel().addFreshEntity(target);return target;}
    private static float gunDamage(ServerPlayer p,LivingEntity target){target.invulnerableTime=0;float before=target.getHealth();var shot=new ShotContext(p.getUUID(),"solar-regression",new ItemStack(ModRegistry.SWEET_BUSINESS_GUN.get()),1,0);check(target.hurt(shot.damageSource(p.damageSources().playerAttack(p),false),8),"production gun hit accepted");return before-target.getHealth();}
    private static void precisionKnife(ServerPlayer p,LivingEntity target,long cast){target.invulnerableTime=0;var profile=NativeMeleeGameplay.profile(4016776974L);Vec3 origin=target.position().add(0,target.getBbHeight()*.94,-2);var knife=GuardianSkillProjectileEntity.spawn(p,profile.inventoryHash(),origin,new Vec3(0,0,profile.speed()),profile.payload(),cast);for(int tick=0;tick<8&&!knife.isRemoved();tick++)knife.tick();check(knife.isRemoved(),"real knife transport collided");}
    private static List<GuardianSkillProjectileEntity> projectiles(ServerPlayer p,String kind){var result=new ArrayList<GuardianSkillProjectileEntity>();for(var e:p.serverLevel().getAllEntities())if(e instanceof GuardianSkillProjectileEntity projectile&&projectile.getOwner()==p&&!projectile.isRemoved()&&projectile.payload()!=null&&projectile.payload().kind().equals(kind))result.add(projectile);return result;}
    private static List<OrbOfPower> orbs(ServerPlayer owner){return owner.serverLevel().getEntitiesOfClass(OrbOfPower.class,owner.getBoundingBox().inflate(96),orb->owner.getUUID().equals(orb.creator())&&!orb.isRemoved());}
    private static void aim(ServerPlayer p,Vec3 at){Vec3 d=at.subtract(p.getEyePosition());p.setYRot((float)Math.toDegrees(Math.atan2(-d.x,d.z)));p.setXRot((float)Math.toDegrees(Math.atan2(-d.y,d.horizontalDistance())));}
    private static void resetCooldowns(ServerPlayer... players){for(var p:players){p.setData(ModAttachmentTypes.MELEE_COOLDOWN.get(),1000);p.setData(ModAttachmentTypes.GRENADE_COOLDOWN.get(),1000);p.setData(ModAttachmentTypes.ABILITY_COOLDOWN.get(),1000);}}
    private static void cooldownDifference(ServerPlayer actual,ServerPlayer control,int expected,String message){check(control.getData(ModAttachmentTypes.MELEE_COOLDOWN.get())-actual.getData(ModAttachmentTypes.MELEE_COOLDOWN.get())==expected,message+" (melee)");check(control.getData(ModAttachmentTypes.GRENADE_COOLDOWN.get())-actual.getData(ModAttachmentTypes.GRENADE_COOLDOWN.get())==expected,message+" (grenade)");check(control.getData(ModAttachmentTypes.ABILITY_COOLDOWN.get())-actual.getData(ModAttachmentTypes.ABILITY_COOLDOWN.get())==expected,message+" (class)");}
    private static void cleanup(ServerPlayer p){GuardianAbilities.cancel(p);SkillElementCombat.clear(p);SourcePerkBridge.clear(p);p.discard();}
    private static void near(float actual,float expected,String message){check(Math.abs(actual-expected)<.005f,message+": actual="+actual+", expected="+expected);}
    private static void check(boolean value,String message){if(!value)throw new GameTestAssertException(message);}
    @GameTest(template="empty",timeoutTicks=40)
    public static void solarMixedScorchBothOrders(GameTestHelper h){
        var p=player(h,GuardianClass.HUNTER,211);
        var bridge=new SourcePerkBridge();
        var shot=new ShotContext(p.getUUID(),"solar-mixed",new ItemStack(ModRegistry.SWEET_BUSINESS_GUN.get()),1,0);
        try{
            for(int i=0;i<2;i++){
                var mob=target(h,p.position().add(0,0,2));
                try{
                    if(i==0)bridge.scorch(p,shot,mob,60);
                    SkillElementCombat.scorch(p,mob,39,ArmorStat.MELEE);
                    if(i==1)bridge.scorch(p,shot,mob,60);
                    check(bridge.scorched(mob)&&mob.getHealth()==1000,"99 stacks do not ignite");
                    if(i==0)SkillElementCombat.scorch(p,mob,1,ArmorStat.MELEE);
                    else bridge.scorch(p,shot,mob,1);
                    check(!bridge.scorched(mob)&&mob.getHealth()<1000,"both owners consumed and ignition actually damaged target "+i);
                }finally{mob.discard();}
            }
            h.succeed();
        }finally{cleanup(p);}
    }
    @GameTest(template="empty",timeoutTicks=40)
    public static void solarWispChangesCarrierAndExcludesPriorTarget(GameTestHelper h){
        var p=player(h,GuardianClass.WARLOCK,202);
        var first=target(h,p.position().add(0,0,3));var second=target(h,p.position().add(3,0,3));
        try{
            configureSuper(p,2274196884L);activate(p,2274196884L);
            aim(p,first.getBoundingBox().getCenter());NativeRoamingSupers.request(p,1);
            var children=projectiles(p,"super_child");check(children.size()==1,"one wisp");
            var initial=children.getFirst();
            for(int i=0;i<15&&!initial.isRemoved();i++)initial.tick();
            check(first.getHealth()<1000&&initial.isRemoved(),"first contact and retirement");
            var follow=projectiles(p,"super_child");check(follow.size()==1,"one continuation");
            var next=follow.getFirst();check(next.getId()!=initial.getId()&&next.castIdentity()==initial.castIdentity(),"cast ownership");
            float health=first.getHealth();
            for(int i=0;i<15&&!next.isRemoved();i++)next.tick();
            check(second.getHealth()<1000&&first.getHealth()==health&&next.isRemoved(),"second contact excludes first");
            check(projectiles(p,"super_child").isEmpty(),"no target left");h.succeed();
        }finally{first.discard();second.discard();cleanup(p);}
    }
    @GameTest(template="empty",timeoutTicks=40)
    public static void solarFragmentEffectsAreConditional(GameTestHelper h){
        var p=player(h,GuardianClass.HUNTER,205);
        var mob=target(h,p.position().add(0,0,2));
        try{
            SkillElementCombat.scorch(p,mob,20,ArmorStat.MELEE);
            check(SkillElementCombat.scorchTotal(mob)==20,"unequipped stacks");
            var l=new GuardianLoadout(GuardianClass.HUNTER,GuardianElement.SOLAR,List.of(3066103998L,3066103999L),List.of(1051276349L,362132288L));
            check(GuardianSkillDefinitions.valid(l),"valid Solar loadout");p.setData(ModAttachmentTypes.GUARDIAN_LOADOUT.get(),l);
            SkillElementCombat.scorch(p,mob,20,ArmorStat.MELEE);
            check(SkillElementCombat.scorchTotal(mob)==50,"Ashes affects new contributions only");
            check(!NativeClassGameplay.radiant(p),"scorch alone does not trigger Torches");
            SkillElementCombat.hurt(p,mob,ArmorStat.MELEE,GuardianElement.SOLAR,2,p);
            check(NativeClassGameplay.radiant(p),"charged melee hit applies radiant");
            ArmorEffects.classCast(p);check(SolarPassives.reload(p)>0,"class activation grants reload");h.succeed();
        }finally{mob.discard();cleanup(p);}
    }
    @GameTest(template="empty",timeoutTicks=40)
    public static void solarRallyOnlyGrantsScorchBehindOwnedWall(GameTestHelper h){
        var p=player(h,GuardianClass.TITAN,208);
        var start=p.position();
        var floor=new java.util.HashMap<BlockPos,net.minecraft.world.level.block.state.BlockState>();
        for(int x=-2;x<=2;x++)for(int z=0;z<=3;z++){
            var pos=p.blockPosition().offset(x,-1,z);floor.put(pos,h.getLevel().getBlockState(pos));
            h.getLevel().setBlock(pos,net.minecraft.world.level.block.Blocks.STONE.defaultBlockState(),2);
        }
        var equipped=new GuardianLoadout(GuardianClass.TITAN,GuardianElement.SOLAR,List.of(2984351207L,0L),List.of());
        var victim=target(h,start.add(0,0,5));
        try{
            p.setData(ModAttachmentTypes.GUARDIAN_LOADOUT.get(),equipped);p.setOnGround(true);
            NativeClassGameplay.release(p,2495523341L,1250L);
            check(!BarricadeEntity.rallyCover(p),"Solar wall must not grant Arc cover");
            p.setPos(start.add(0,0,2));gunDamage(p,victim);
            check(!SkillElementCombat.scorched(victim),"no frontal scorch");
            p.setPos(start);gunDamage(p,victim);
            check(SkillElementCombat.scorchTotal(victim)==10,"owned Solar cover grants scorch");
            p.setData(ModAttachmentTypes.GUARDIAN_LOADOUT.get(),GuardianLoadout.empty(GuardianClass.TITAN,GuardianElement.SOLAR));
            gunDamage(p,victim);check(SkillElementCombat.scorchTotal(victim)==10,"unequipped wall cannot grant additional scorch");
            h.succeed();
        }finally{victim.discard();cleanup(p);floor.forEach((pos,block)->h.getLevel().setBlock(pos,block,2));}
    }
    @GameTest(template="empty",timeoutTicks=40)
    public static void solarIgnitionCharChainsAtThreshold(GameTestHelper h){
        var p=player(h,GuardianClass.HUNTER,211);
        // Keep all three recipients inside this test's ticking chunk even when
        // the randomly placed structure abuts the simulation boundary.
        var chunk=p.chunkPosition();
        var start=new Vec3(chunk.getMinBlockX()+8.5,p.getY(),chunk.getMinBlockZ()+4.5);
        p.setPos(start);
        var first=target(h,start.add(0,0,1));
        var second=target(h,start.add(0,0,4));
        var distant=target(h,start.add(0,0,7));
        try{
            p.setData(ModAttachmentTypes.GUARDIAN_LOADOUT.get(),new GuardianLoadout(GuardianClass.HUNTER,
                GuardianElement.SOLAR,List.of(3066103998L,0L),List.of(362132291L)));
            SkillElementCombat.scorch(p,second,80,ArmorStat.MELEE);
            float before=distant.getHealth();SkillElementCombat.ignite(p,first,ArmorStat.GRENADE);
            check(distant.getHealth()<before,"Char chain beyond first radius: first="+first.getHealth()
                +" second="+second.getHealth()+" scorch="+SkillElementCombat.scorchTotal(second)
                +" distant="+distant.getHealth()+" scorch="+SkillElementCombat.scorchTotal(distant));
            check(SkillElementCombat.scorchTotal(distant)==20,"single downstream Char application");
            h.succeed();
        }finally{first.discard();second.discard();distant.discard();cleanup(p);}
    }
    @GameTest(template="empty",timeoutTicks=40)
    public static void solarBeamsImprovesTrackingOnPaidWisp(GameTestHelper h){
        var p=player(h,GuardianClass.WARLOCK,213);
        try{
            p.setData(ModAttachmentTypes.GUARDIAN_LOADOUT.get(),new GuardianLoadout(GuardianClass.WARLOCK,
                GuardianElement.SOLAR,List.of(83039193L,0L),List.of(362132295L)));
            configureSuper(p,2274196884L);activate(p,2274196884L);NativeRoamingSupers.request(p,1);
            var children=projectiles(p,"super_child");check(children.size()==1,"one wisp with Beams");
            var shot=children.getFirst().payload();
            check(shot.trackingRadius()==14&&shot.trackingTurn()==.14,"Beams modifies actual steering");h.succeed();
        }finally{cleanup(p);}
    }
    @GameTest(template="empty",timeoutTicks=40)
    public static void solarWonderSpawnsOneOrbForDoubleIgnitionKill(GameTestHelper h){
        var p=player(h,GuardianClass.HUNTER,216);
        // The 4-block target can otherwise land in a neighbouring, non-ticking
        // chunk. Keep the same distances and independently check world visibility.
        var chunk=p.chunkPosition();
        var start=new Vec3(chunk.getMinBlockX()+8.5,p.getY(),chunk.getMinBlockZ()+4.5);
        p.setPos(start);
        var first=target(h,start.add(0,0,2));var second=target(h,start.add(0,0,4));
        try{
            var registered=h.getLevel().getEntitiesOfClass(LivingEntity.class,
                first.getBoundingBox().minmax(second.getBoundingBox()));
            check(registered.contains(first)&&registered.contains(second),"both ignition targets must be registered");
            p.setData(ModAttachmentTypes.GUARDIAN_LOADOUT.get(),new GuardianLoadout(GuardianClass.HUNTER,
                GuardianElement.SOLAR,List.of(3066103998L,0L),List.of(1051276350L)));
            first.setHealth(1);second.setHealth(1);SkillElementCombat.ignite(p,first,ArmorStat.CLASS);
            check(first.isDeadOrDying()&&second.isDeadOrDying(),"two ignition kills");
            var drops=orbs(p);
            // The independent generic ability kill also creates one normal orb on the first kill.
            check(drops.size()==2&&drops.stream().anyMatch(orb->orb.distanceToSqr(first)<1)
                &&drops.stream().anyMatch(orb->orb.distanceToSqr(second)<1),"one ordinary ability orb plus one Wonder orb, got "+drops.size());
            h.succeed();
        }finally{for(var orb:orbs(p))orb.discard();first.discard();second.discard();cleanup(p);}
    }
    private SolarGameplayContinuationTests(){}
}
