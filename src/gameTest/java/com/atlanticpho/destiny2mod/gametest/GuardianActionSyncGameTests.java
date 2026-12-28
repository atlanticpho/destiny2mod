package com.atlanticpho.destiny2mod.gametest;

import com.atlanticpho.destiny2mod.ability.*;
import com.atlanticpho.destiny2mod.armor.GuardianClass;
import com.atlanticpho.destiny2mod.light.ModAttachmentTypes;
import com.atlanticpho.destiny2mod.network.GuardianActionPacket;
import com.mojang.authlib.GameProfile;
import java.util.UUID;
import java.util.function.Consumer;
import java.util.function.Function;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.gametest.*;

/** Real server action state and tracking packets; not a multiplayer visual acceptance test. */
@GameTestHolder("destiny2mod_guardian_action_sync")
@PrefixGameTestTemplate(false)
public final class GuardianActionSyncGameTests {
    @GameTest(template="empty",timeoutTicks=40)
    public static void thrusterTrackingKeepsAcceptedStart(GameTestHelper h){
        var p=player(h,GuardianClass.TITAN);p.setOnGround(true);p.setData(ModAttachmentTypes.THRUSTER.get(),true);
        ArcMobility.thrust(p,1,0);
        stableAcrossTick(h,p,22,ArcMobility::trackingAction,x->ArcMobility.tick(new PlayerTickEvent.Post(x)),x->{
            ArcMobility.cancel(x);check(ArcMobility.trackingAction(x)==null,"cancelled thruster is not replayed");
        });
    }

    @GameTest(template="empty",timeoutTicks=40)
    public static void superTrackingKeepsStartAndUsesNewPhase(GameTestHelper h){
        var p=player(h,GuardianClass.TITAN);p.setData(ModAttachmentTypes.SUPER_CHARGE.get(),FistsRules.CHARGE);
        FistsAbilities.request(p,3);
        stableAcrossTick(h,p,10,FistsAbilities::trackingAction,x->FistsAbilities.tick(new PlayerTickEvent.Post(x)),x->{
            for(int i=0;i<FistsRules.CAST;i++)FistsAbilities.tick(new PlayerTickEvent.Post(x));
            var idle=FistsAbilities.trackingAction(x);
            check(idle!=null&&idle.action()==13&&idle.start()==x.level().getGameTime(),"positive control: real super phase transition records its own send time");
            FistsAbilities.cancel(x);check(FistsAbilities.trackingAction(x)==null,"cancelled super is not replayed");
        });
    }

    @GameTest(template="empty",timeoutTicks=40)
    public static void warlockTrackingKeepsStartAndUsesNewPhase(GameTestHelper h){
        var p=player(h,GuardianClass.WARLOCK);p.setData(ModAttachmentTypes.SUPER_CHARGE.get(),FistsRules.CHARGE);
        ArcClassAbilities.request(p,3);
        stableAcrossTick(h,p,31,ArcClassAbilities::trackingAction,x->ArcClassAbilities.tick(new PlayerTickEvent.Post(x)),x->{
            for(int i=0;i<21;i++)ArcClassAbilities.tick(new PlayerTickEvent.Post(x));
            var idle=ArcClassAbilities.trackingAction(x);
            check(idle!=null&&idle.action()==32&&idle.start()==x.level().getGameTime(),"positive control: real warlock super phase records its own send time");
            ArcClassAbilities.cancel(x);check(ArcClassAbilities.trackingAction(x)==null,"cancelled warlock action is not replayed");
        });
    }

    @GameTest(template="empty",timeoutTicks=40)
    public static void barricadeTrackingKeepsStartAndReleasesInstances(GameTestHelper h){
        for(int x=-2;x<=6;x++)for(int z=-2;z<=6;z++)h.setBlock(new BlockPos(x,21,z),Blocks.STONE);
        var p=player(h,GuardianClass.TITAN);p.setOnGround(true);
        int before=barriers(p);
        GuardianAbilities.request(p,0);
        stableAcrossTick(h,p,3,GuardianAbilities::trackingAction,x->GuardianAbilities.tick(new PlayerTickEvent.Post(x)),x->{
            for(int i=0;i<AbilityRules.CAST;i++)GuardianAbilities.tick(new PlayerTickEvent.Post(x));
            check(barriers(x)==before+1,"positive control: valid original cast really deploys exactly one server barricade");
            check(x.getData(ModAttachmentTypes.ABILITY_COOLDOWN.get())>0,"positive control: successful deployment really spends class energy");
            check(GuardianAbilities.trackingAction(x)==null,"finished cast releases its original packet");
            x.setData(ModAttachmentTypes.ABILITY_COOLDOWN.get(),0);GuardianAbilities.request(x,0);
            check(GuardianAbilities.trackingAction(x)!=null,"positive control: next barricade cast has a packet");
            var replacement=player(h,GuardianClass.TITAN,x.getUUID());replacement.setOnGround(true);
            replacement.setData(ModAttachmentTypes.ABILITY_CAST.get(),AbilityRules.CAST);
            replacement.setData(ModAttachmentTypes.ABILITY_COOLDOWN.get(),173);
            check(GuardianAbilities.trackingAction(replacement)==null,"same UUID cannot adopt the previous player's cast packet");
            check(x.getData(ModAttachmentTypes.ABILITY_CAST.get())>0,"read-only replacement observation does not mutate old cast ownership");
            GuardianAbilities.tick(new PlayerTickEvent.Post(replacement));
            check(barriers(replacement)==before,"instance takeover by a real player tick removes the retired owner's deployed barricade");
            check(GuardianAbilities.trackingAction(x)==null,"replacement tick releases the prior packet record");
            check(x.getData(ModAttachmentTypes.ABILITY_CAST.get())==0,"replacement tick clears the old owner's pending release");
            GuardianAbilities.tick(new PlayerTickEvent.Post(replacement));
            check(replacement.getData(ModAttachmentTypes.ABILITY_CAST.get())==0,"copied attachment counter without an owned record is cleared");
            int energy=replacement.getData(ModAttachmentTypes.ABILITY_COOLDOWN.get());
            for(int i=0;i<AbilityRules.CAST+2;i++)GuardianAbilities.tick(new PlayerTickEvent.Post(x));
            check(barriers(x)==before,"retired old instance cannot deploy a late second barricade");
            check(x.getData(ModAttachmentTypes.ABILITY_COOLDOWN.get())==0,"retired pending release does not consume class energy");
            check(replacement.getData(ModAttachmentTypes.ABILITY_COOLDOWN.get())==energy,"old instance ticks do not change replacement energy");
            replacement.setData(ModAttachmentTypes.ABILITY_COOLDOWN.get(),0);GuardianAbilities.request(replacement,0);
            var fresh=GuardianAbilities.trackingAction(replacement);
            check(fresh!=null,"positive control: replacement can initiate its own fresh cast");
            GuardianAbilities.tick(new PlayerTickEvent.Post(x));GuardianAbilities.trackingAction(x);
            check(fresh.equals(GuardianAbilities.trackingAction(replacement)),"late old-instance callbacks do not evict the fresh replacement cast");
            GuardianAbilities.cancel(x);GuardianAbilities.cancel(replacement);
        });
    }

    @GameTest(template="empty")
    public static void orphanBarricadeCounterCannotRelease(GameTestHelper h){
        for(int x=-2;x<=6;x++)for(int z=-2;z<=6;z++)h.setBlock(new BlockPos(x,21,z),Blocks.STONE);
        var p=player(h,GuardianClass.TITAN);p.setOnGround(true);
        int before=barriers(p);
        p.setData(ModAttachmentTypes.ABILITY_CAST.get(),AbilityRules.CAST-AbilityRules.DEPLOY_TICK+1);
        for(int i=0;i<AbilityRules.CAST+2;i++)GuardianAbilities.tick(new PlayerTickEvent.Post(p));
        check(p.getData(ModAttachmentTypes.ABILITY_CAST.get())==0,"orphan cast counter is cleared before its deployment event");
        check(barriers(p)==before,"counter alone cannot authorize an actual barricade release");
        check(p.getData(ModAttachmentTypes.ABILITY_COOLDOWN.get())==0,"orphan release never spends class energy");
        check(GuardianAbilities.trackingAction(p)==null,"orphan counter never becomes a tracking packet");
        GuardianAbilities.cancel(p);h.succeed();
    }

    private static void stableAcrossTick(GameTestHelper h,ServerPlayer p,int kind,
            Function<ServerPlayer,GuardianActionPacket> packet,Consumer<ServerPlayer> tick,Consumer<ServerPlayer> finish){
        long start=p.level().getGameTime();var accepted=packet.apply(p);
        check(accepted!=null&&accepted.action()==kind&&accepted.start()==start,"positive control: real request emits the expected action and accepted start");
        tick.accept(p);
        check(p.level().getGameTime()==start,"fixture advances player phase within the same server tick");
        check(accepted.equals(packet.apply(p)),"tracking after same-tick player phase advance retains the original packet identity");
        h.startSequence().thenWaitUntil(()->check(p.level().getGameTime()>start,"wait for next actual server tick"))
            .thenExecute(()->{
                tick.accept(p);
                check(accepted.equals(packet.apply(p)),"tracking in a later server tick retains the accepted start");
                var duplicate=packet.apply(p);
                check(accepted.equals(duplicate),"repeated tracking snapshots are stable");
                finish.accept(p);
            }).thenSucceed();
    }
    private static ServerPlayer player(GameTestHelper h,GuardianClass kind){return player(h,kind,UUID.randomUUID());}
    private static int barriers(ServerPlayer p){return p.serverLevel().getEntitiesOfClass(BarricadeEntity.class,p.getBoundingBox().inflate(64),b->p.getUUID().equals(b.owner)).size();}
    private static ServerPlayer player(GameTestHelper h,GuardianClass kind,UUID id){
        var p=new FakePlayer(h.getLevel(),new GameProfile(id,"GuardianActionSync"));
        p.setPos(Vec3.atBottomCenterOf(h.absolutePos(new BlockPos(2,22,1))));p.setXRot(0);p.setYRot(0);
        p.setData(ModAttachmentTypes.CLASS_CHOSEN.get(),true);p.setData(ModAttachmentTypes.GUARDIAN_CLASS.get(),kind);return p;
    }
    private static void check(boolean condition,String why){if(!condition)throw new GameTestAssertException(why);}
}
