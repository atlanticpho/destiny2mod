package com.atlanticpho.destiny2mod.gametest;

import com.atlanticpho.destiny2mod.ability.*;
import com.atlanticpho.destiny2mod.armor.GuardianClass;
import com.atlanticpho.destiny2mod.light.ModAttachmentTypes;
import com.mojang.authlib.GameProfile;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.gametest.*;

/** Same UUID and entity ID as real respawn; runs real service entry points and server entities. */
@GameTestHolder("destiny2mod_guardian_action_sync")
@PrefixGameTestTemplate(false)
public final class GuardianOwnershipGameTests {
    @GameTest(template="empty")
    public static void sameIdBarricadeSurvivesRetiredCallbacks(GameTestHelper h){
        floor(h);var old=player(h,GuardianClass.TITAN);old.setOnGround(true);
        GuardianAbilities.request(old,0);check(GuardianAbilities.trackingAction(old)!=null,"positive control: old barricade starts");
        var fresh=replacement(h,old);fresh.setOnGround(true);GuardianAbilities.request(fresh,0);
        var packet=GuardianAbilities.trackingAction(fresh);
        check(packet!=null,"positive control: equal-ID replacement is not blocked by retired membership");
        for(int i=0;i<AbilityRules.CAST;i++)GuardianAbilities.tick(post(fresh));
        check(barriers(fresh)==1,"positive control: replacement really deploys one barricade");
        int energy=fresh.getData(ModAttachmentTypes.ABILITY_COOLDOWN.get());
        oldCallbacks(old);
        check(barriers(fresh)==1,"retired cancel/tick/logout cannot discard the replacement's actual entity");
        check(fresh.getData(ModAttachmentTypes.ABILITY_COOLDOWN.get())==energy,"retired callbacks do not change replacement class energy");
        fresh.setData(ModAttachmentTypes.ABILITY_COOLDOWN.get(),0);GuardianAbilities.request(fresh,0);
        packet=GuardianAbilities.trackingAction(fresh);check(packet!=null,"positive control: another fresh cast remains legal");
        oldCallbacks(old);
        check(packet.equals(GuardianAbilities.trackingAction(fresh)),"retired callbacks do not remove the replacement's pending packet");
        GuardianAbilities.cancel(fresh);
        check(barriers(fresh)==0&&GuardianAbilities.trackingAction(fresh)==null,"positive control: actual owner cancellation removes entity and cast");
        h.succeed();
    }

    @GameTest(template="empty")
    public static void crossSkillOldBarricadeCannotCancelFreshThruster(GameTestHelper h){
        floor(h);var old=player(h,GuardianClass.TITAN);old.setOnGround(true);GuardianAbilities.request(old,0);
        check(GuardianAbilities.trackingAction(old)!=null,"positive control: original owner only has a barricade state");
        var fresh=replacement(h,old);fresh.setOnGround(true);fresh.setData(ModAttachmentTypes.THRUSTER.get(),true);
        ArcMobility.thrust(fresh,1,0);var packet=ArcMobility.trackingAction(fresh);
        check(packet!=null,"positive control: replacement starts a real thruster in another subsystem");
        int energy=fresh.getData(ModAttachmentTypes.ABILITY_COOLDOWN.get());
        oldCallbacks(old);
        check(packet.equals(ArcMobility.trackingAction(fresh)),"old instance with no prior mobility state cannot evict the new thruster");
        check(fresh.getData(ModAttachmentTypes.ABILITY_COOLDOWN.get())==energy,"old cross-skill callbacks do not change new thruster energy");
        ArcMobility.tick(post(fresh));
        check(fresh.getDeltaMovement().horizontalDistanceSqr()>0,"positive control: new thruster still produces authoritative movement");
        check(packet.equals(ArcMobility.trackingAction(fresh)),"new movement tick keeps the original start");
        ArcMobility.cancel(fresh);check(ArcMobility.trackingAction(fresh)==null,"positive control: actual thruster owner can cancel");
        GuardianAbilities.cancel(fresh);h.succeed();
    }

    @GameTest(template="empty")
    public static void grenadeRetiredCallbacksKeepNewReleaseAndEntity(GameTestHelper h){
        var old=player(h,GuardianClass.TITAN);ArcAbilities.request(old,AbilitySlot.GRENADE.ordinal());
        check(old.getData(ModAttachmentTypes.ARC_BUSY.get())>0,"positive control: old grenade is pending");
        var fresh=replacement(h,old);ArcAbilities.request(fresh,AbilitySlot.GRENADE.ordinal());
        check(fresh.getData(ModAttachmentTypes.ARC_BUSY.get())==ArcAbilityRules.THROW_TICKS,"positive control: replacement has its own pending grenade");
        int energy=fresh.getData(ModAttachmentTypes.GRENADE_COOLDOWN.get()),before=grenades(fresh);
        oldCallbacks(old);
        check(fresh.getData(ModAttachmentTypes.GRENADE_COOLDOWN.get())==energy,"old callbacks do not alter new grenade energy");
        for(int i=0;i<ArcAbilityRules.RELEASE_TICK;i++)ArcAbilities.tick(post(fresh));
        check(grenades(fresh)==before+1,"positive control: replacement still reaches its actual grenade release");
        energy=fresh.getData(ModAttachmentTypes.GRENADE_COOLDOWN.get());oldCallbacks(old);
        check(grenades(fresh)==before+1,"old cancellation cannot discard the replacement's grenade entity");
        check(fresh.getData(ModAttachmentTypes.GRENADE_COOLDOWN.get())==energy,"old callbacks do not add a grenade charge or consume it again");
        ArcAbilities.cancel(fresh);check(grenades(fresh)==before,"positive control: current grenade owner cancels its entities");
        GuardianAbilities.cancel(fresh);h.succeed();
    }

    @GameTest(template="empty")
    public static void fistsRetiredCallbacksKeepNewEnergyAndMobility(GameTestHelper h){
        var old=player(h,GuardianClass.TITAN);old.setData(ModAttachmentTypes.SUPER_CHARGE.get(),FistsRules.CHARGE);FistsAbilities.request(old,3);
        check(FistsAbilities.trackingAction(old)!=null,"positive control: original titan super starts");
        var fresh=replacement(h,old);double baseline=fresh.getAttribute(Attributes.MOVEMENT_SPEED).getValue();
        fresh.setData(ModAttachmentTypes.SUPER_CHARGE.get(),FistsRules.CHARGE);FistsAbilities.request(fresh,3);
        var packet=FistsAbilities.trackingAction(fresh);check(packet!=null,"positive control: replacement starts a fresh titan super");
        int energy=fresh.getData(ModAttachmentTypes.SUPER_ACTIVE.get());oldCallbacks(old);
        check(packet.equals(FistsAbilities.trackingAction(fresh)),"retired titan cancel/tick/logout preserves new super packet");
        check(fresh.getData(ModAttachmentTypes.SUPER_ACTIVE.get())==energy,"retired callbacks cannot spend replacement super energy");
        check(fresh.getAttribute(Attributes.MOVEMENT_SPEED).getValue()>baseline,"replacement retains its own mobility modifier");
        FistsAbilities.tick(post(fresh));check(fresh.getData(ModAttachmentTypes.SUPER_ACTIVE.get())==energy-1,"positive control: replacement super advances normally");
        FistsAbilities.cancel(fresh);
        check(FistsAbilities.trackingAction(fresh)==null&&fresh.getData(ModAttachmentTypes.SUPER_ACTIVE.get())==0,"positive control: current super owner can stop");
        check(Math.abs(fresh.getAttribute(Attributes.MOVEMENT_SPEED).getValue()-baseline)<1e-6,"current owner cancellation restores mobility");
        GuardianAbilities.cancel(fresh);h.succeed();
    }

    @GameTest(template="empty")
    public static void warlockRetiredCallbacksKeepNewPhase(GameTestHelper h){
        var old=player(h,GuardianClass.WARLOCK);old.setData(ModAttachmentTypes.SUPER_CHARGE.get(),FistsRules.CHARGE);ArcClassAbilities.request(old,3);
        check(ArcClassAbilities.trackingAction(old)!=null,"positive control: original warlock super starts");
        var fresh=replacement(h,old);fresh.setData(ModAttachmentTypes.SUPER_CHARGE.get(),FistsRules.CHARGE);ArcClassAbilities.request(fresh,3);
        var packet=ArcClassAbilities.trackingAction(fresh);check(packet!=null,"positive control: replacement warlock starts a fresh cast");
        int energy=fresh.getData(ModAttachmentTypes.SUPER_ACTIVE.get());oldCallbacks(old);
        ArcClassAbilities.release(old,5);ArcClassAbilities.refreshHold(old,5);
        check(packet.equals(ArcClassAbilities.trackingAction(fresh)),"retired warlock callbacks cannot change new action phase or start");
        check(fresh.getData(ModAttachmentTypes.SUPER_ACTIVE.get())==energy,"retired warlock callbacks cannot consume new energy");
        ArcClassAbilities.tick(post(fresh));check(fresh.getData(ModAttachmentTypes.SUPER_ACTIVE.get())==energy-1,"positive control: new warlock super advances");
        ArcClassAbilities.cancel(fresh);check(ArcClassAbilities.trackingAction(fresh)==null,"positive control: current warlock cancels its own action");
        GuardianAbilities.cancel(fresh);h.succeed();
    }

    @GameTest(template="empty")
    public static void hunterIndependentLogoutKeepsNewStaff(GameTestHelper h){
        var old=player(h,GuardianClass.HUNTER);old.setData(ModAttachmentTypes.SUPER_CHARGE.get(),FistsRules.CHARGE);ArcClassAbilities.request(old,3);
        var fresh=replacement(h,old);fresh.setData(ModAttachmentTypes.SUPER_CHARGE.get(),FistsRules.CHARGE);ArcClassAbilities.request(fresh,3);
        var packet=ArcClassAbilities.trackingAction(fresh);check(packet!=null,"positive control: equal-ID hunter starts a fresh staff");
        int energy=fresh.getData(ModAttachmentTypes.SUPER_ACTIVE.get());oldCallbacks(old);
        check(packet.equals(ArcClassAbilities.trackingAction(fresh)),"independent old hunter logout cannot remove new class state");
        check(fresh.getData(ModAttachmentTypes.SUPER_ACTIVE.get())==energy,"old hunter logout preserves new super energy");
        ArcClassAbilities.tick(post(fresh));check(fresh.getData(ModAttachmentTypes.SUPER_ACTIVE.get())==energy-1,"positive control: new staff super still advances");
        ArcClassAbilities.cancel(fresh);check(ArcClassAbilities.trackingAction(fresh)==null,"positive control: current hunter can cancel staff");
        GuardianAbilities.cancel(fresh);h.succeed();
    }

    @GameTest(template="empty",timeoutTicks=50)
    public static void hunterRetiredCallbacksKeepNewSkipTimeline(GameTestHelper h){
        var old=player(h,GuardianClass.HUNTER);HunterSkills.skip(old);
        check(hunterState(old)!=null,"positive control: old skip timeline exists");
        var fresh=replacement(h,old);HunterSkills.skip(fresh);var state=hunterState(fresh);
        check(state!=null,"positive control: replacement has its own skip simulation");
        int energy=fresh.getData(ModAttachmentTypes.GRENADE_COOLDOWN.get());long start=fresh.level().getGameTime();oldCallbacks(old);
        check(hunterState(fresh)==state,"old independent cancel/tick/logout cannot remove replacement hunter simulation");
        check(fresh.getData(ModAttachmentTypes.GRENADE_COOLDOWN.get())==energy,"retired hunter callbacks preserve new grenade energy");
        h.startSequence().thenWaitUntil(()->check(fresh.level().getGameTime()-start>=HunterActionRules.SKIP_RELEASE,"wait for actual skip release time"))
            .thenExecute(()->{
                HunterSkills.tick(post(fresh));
                check(hunterBolts(state)>0,"positive control: surviving replacement timeline releases a real server-simulated skip projectile");
                check(fresh.getData(ModAttachmentTypes.ARC_BUSY.get())<HunterActionRules.SKIP_TICKS,"replacement timeline advances against actual server time");
                oldCallbacks(old);check(hunterState(fresh)==state&&hunterBolts(state)>0,"retired callbacks do not remove released replacement projectiles");
                HunterSkills.cancel(fresh);check(hunterState(fresh)==null&&fresh.getData(ModAttachmentTypes.ARC_BUSY.get())==0,"positive control: current hunter cancels timeline and projectiles");
                GuardianAbilities.cancel(fresh);
            }).thenSucceed();
    }

    @GameTest(template="empty",timeoutTicks=200)
    public static void currentOwnerDeathAndDimensionStillCleanBarriers(GameTestHelper h){
        floor(h);var p=player(h,GuardianClass.TITAN);p.setOnGround(true);
        var other=h.getLevel().getServer().getLevel(Level.NETHER);
        check(other!=null&&other!=h.getLevel(),"fixture has a genuinely different ServerLevel");
        var pos=new BlockPos(0,64,0);var chunk=new net.minecraft.world.level.ChunkPos(pos);
        // Explicit test setup only; the production cleanup must never request/load a chunk.
        var ticket=net.minecraft.server.level.TicketType.PORTAL;
        other.getChunkSource().addRegionTicket(ticket,chunk,3,pos,true);
        // ENTITY_TICKING requires a radius-two FULL neighbourhood. GameTest runs ticks
        // without real-time pacing, so finish that generation before starting its deadline.
        for(int x=-2;x<=2;x++)for(int z=-2;z<=2;z++)other.getChunk(chunk.x+x,chunk.z+z);
        h.startSequence().thenWaitUntil(()->check(other.isPositionEntityTicking(pos),"wait for the foreign test chunk to track entities"))
            .thenExecute(()->{
                BarricadeEntity foreign=null,foreignDeath=null,unrelated=null;
                try{
                    deploy(p);check(barriers(p)==1,"positive control: first current-owner barricade really exists");
                    foreign=foreignBarrier(other,p.getUUID(),pos);
                    unrelated=foreignBarrier(other,UUID.randomUUID(),pos.offset(4,0,0));
                    check(other.getEntity(foreign.getId())==foreign&&other.getEntity(unrelated.getId())==unrelated,
                        "positive control: both foreign-world barricades are loaded server entities");
                    // The callback describes the player's actual current destination. The
                    // separately loaded foreign barriers still prove cross-world cleanup.
                    GuardianAbilities.dimension(new PlayerEvent.PlayerChangedDimensionEvent(p,other.dimension(),p.serverLevel().dimension()));
                    check(barriers(p)==0&&foreign.isRemoved()&&GuardianAbilities.trackingAction(p)==null,
                        "dimension cleanup removes the current owner's loaded barricades in both actual worlds");
                    check(!unrelated.isRemoved()&&other.getEntity(unrelated.getId())==unrelated,
                        "dimension cleanup preserves another owner's foreign-world barricade");
                    p.setData(ModAttachmentTypes.ABILITY_COOLDOWN.get(),0);deploy(p);
                    foreignDeath=foreignBarrier(other,p.getUUID(),pos);
                    check(barriers(p)==1&&other.getEntity(foreignDeath.getId())==foreignDeath,
                        "positive control: current owner can create new loaded barricades after dimension cleanup");
                    GuardianAbilities.death(new net.neoforged.neoforge.event.entity.living.LivingDeathEvent(p,p.damageSources().generic()));
                    check(barriers(p)==0&&foreignDeath.isRemoved()&&p.getData(ModAttachmentTypes.ABILITY_CAST.get())==0,
                        "current owner's death cleanup removes loaded entities across worlds");
                    check(!unrelated.isRemoved(),"death cleanup also preserves the unrelated owner");
                }finally{
                    if(foreign!=null)foreign.discard();if(foreignDeath!=null)foreignDeath.discard();if(unrelated!=null)unrelated.discard();
                    other.getChunkSource().removeRegionTicket(ticket,chunk,3,pos,true);
                    GuardianAbilities.cancel(p);
                }
            }).thenSucceed();
    }

    private static void oldCallbacks(ServerPlayer old){
        GuardianAbilities.cancel(old);ArcAbilities.cancel(old);ArcMobility.cancel(old);FistsAbilities.cancel(old);ArcClassAbilities.cancel(old);HunterSkills.cancel(old);
        GuardianAbilities.tick(post(old));ArcAbilities.tick(post(old));ArcMobility.tick(post(old));FistsAbilities.tick(post(old));ArcClassAbilities.tick(post(old));HunterSkills.tick(post(old));
        var logout=new PlayerEvent.PlayerLoggedOutEvent(old);HunterSkills.logout(logout);ArcClassAbilities.hunterLogout(logout);GuardianAbilities.logout(logout);
        GuardianAbilities.dimension(new PlayerEvent.PlayerChangedDimensionEvent(old,Level.OVERWORLD,Level.NETHER));
    }
    private static void deploy(ServerPlayer p){GuardianAbilities.request(p,0);for(int i=0;i<AbilityRules.CAST;i++)GuardianAbilities.tick(post(p));}
    private static BarricadeEntity foreignBarrier(net.minecraft.server.level.ServerLevel level,UUID owner,BlockPos pos){
        var barrier=new BarricadeEntity(com.atlanticpho.destiny2mod.registry.ModRegistry.BARRICADE.get(),level);
        barrier.owner=owner;barrier.setPos(Vec3.atBottomCenterOf(pos));
        check(level.addFreshEntity(barrier),"foreign-world barricade is accepted by the actual server level");return barrier;
    }
    private static void floor(GameTestHelper h){for(int x=-2;x<=6;x++)for(int z=-2;z<=6;z++)h.setBlock(new BlockPos(x,21,z),Blocks.STONE);}
    private static PlayerTickEvent.Post post(ServerPlayer p){return new PlayerTickEvent.Post(p);}
    private static int barriers(ServerPlayer p){return p.serverLevel().getEntitiesOfClass(BarricadeEntity.class,p.getBoundingBox().inflate(64),b->p.getUUID().equals(b.owner)).size();}
    private static int grenades(ServerPlayer p){return p.serverLevel().getEntitiesOfClass(PulseGrenadeEntity.class,p.getBoundingBox().inflate(16)).size();}
    private static ServerPlayer replacement(GameTestHelper h,ServerPlayer old){
        var p=player(h,old.getData(ModAttachmentTypes.GUARDIAN_CLASS.get()),old.getUUID());p.setId(old.getId());
        check(p!=old&&p.equals(old),"fixture reproduces different ServerPlayer objects with equal real-respawn entity IDs");return p;
    }
    private static ServerPlayer player(GameTestHelper h,GuardianClass kind){return player(h,kind,UUID.randomUUID());}
    private static ServerPlayer player(GameTestHelper h,GuardianClass kind,UUID id){
        var p=new FakePlayer(h.getLevel(),new GameProfile(id,"GuardianOwnership"));
        p.setPos(Vec3.atBottomCenterOf(h.absolutePos(new BlockPos(2,22,1))));p.setXRot(0);p.setYRot(0);
        p.setData(ModAttachmentTypes.CLASS_CHOSEN.get(),true);p.setData(ModAttachmentTypes.GUARDIAN_CLASS.get(),kind);return p;
    }
    // Skip bolts are server-simulated records rather than world entities; inspect that real simulation.
    private static Object hunterState(ServerPlayer p){
        try{var field=HunterSkills.class.getDeclaredField("STATES");field.setAccessible(true);return ((Map<?,?>)field.get(null)).get(p.getUUID());}
        catch(ReflectiveOperationException e){throw new AssertionError(e);}
    }
    private static int hunterBolts(Object state){
        try{var field=state.getClass().getDeclaredField("bolts");field.setAccessible(true);return ((List<?>)field.get(state)).size();}
        catch(ReflectiveOperationException e){throw new AssertionError(e);}
    }
    private static void check(boolean value,String why){if(!value)throw new GameTestAssertException(why);}
}
