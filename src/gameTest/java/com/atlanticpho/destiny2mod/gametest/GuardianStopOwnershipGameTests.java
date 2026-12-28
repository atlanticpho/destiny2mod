package com.atlanticpho.destiny2mod.gametest;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.atlanticpho.destiny2mod.ability.*;
import com.atlanticpho.destiny2mod.armor.*;
import com.atlanticpho.destiny2mod.client.animation.GuardianActionSequence;
import com.atlanticpho.destiny2mod.light.ModAttachmentTypes;
import com.atlanticpho.destiny2mod.network.GuardianActionPacket;
import com.google.gson.GsonBuilder;
import com.mojang.authlib.GameProfile;
import java.nio.file.*;
import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.*;
import net.minecraft.network.Connection;
import net.minecraft.network.PacketSendListener;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.network.protocol.common.ClientboundCustomPayloadPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.*;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.gametest.*;

/** Captures actual production sends; uses the same client acceptance state machine, not a copied one. */
@GameTestHolder("destiny2mod_guardian_stopownership")
@PrefixGameTestTemplate(false)
public final class GuardianStopOwnershipGameTests {
    private static final class RecordingListener extends ServerGamePacketListenerImpl {
        final List<GuardianActionPacket> actions=new ArrayList<>();
        RecordingListener(ServerPlayer p){super(p.server,new Connection(PacketFlow.SERVERBOUND),p,CommonListenerCookie.createInitial(p.getGameProfile(),false));}
        @Override public void send(Packet<?> packet){record(packet);}
        @Override public void send(Packet<?> packet,PacketSendListener listener){record(packet);}
        private void record(Packet<?> packet){
            if(packet instanceof ClientboundCustomPayloadPacket custom&&custom.payload() instanceof GuardianActionPacket action)actions.add(action);
        }
        GuardianActionPacket last(){check(!actions.isEmpty(),"production sent an action packet");return actions.getLast();}
    }
    private record Fixture(ServerPlayer player,RecordingListener listener){}

    @GameTest(template="empty")
    public static void liftLandingCannotStopReplacementThrow(GameTestHelper h){
        var f=player(h);var p=f.player();
        try{
            var lift=lift(f);var sequence=new GuardianActionSequence();
            check(sequence.accept(lift.action(),lift.start(),lift.duration(),p.level().getGameTime(),0),"positive: actual accepted lift reaches client sequence");
            GuardianAbilities.request(p,AbilitySlot.GRENADE.ordinal());var throwing=f.listener().last();
            check(throwing.action()==6&&p.getData(ModAttachmentTypes.ARC_BUSY.get())==ArcAbilityRules.THROW_TICKS,"positive: real airborne grenade replaces the lift visual");
            check(p.getData(ModAttachmentTypes.ROCKET_LIFT_TICKS.get())>0,"fixture reaches real overlapping lift propulsion and grenade state");
            check(sequence.accept(throwing.action(),throwing.start(),throwing.duration(),p.level().getGameTime(),5),"positive: actual grenade packet replaces lift in client sequence");
            int spent=p.getData(ModAttachmentTypes.GRENADE_COOLDOWN.get());
            p.setOnGround(true);RocketLiftEvents.pre(new PlayerTickEvent.Pre(p));var stop=f.listener().last();
            check(stop.action()!=6,"production lift landing emitted its own stop packet");
            boolean endsThrow=acceptStop(sequence,stop,throwing.action(),throwing.start());
            check(p.getData(ModAttachmentTypes.ROCKET_LIFT_TICKS.get())==0,"positive: actual landing ends lift propulsion");
            check(p.getData(ModAttachmentTypes.ARC_BUSY.get())==ArcAbilityRules.THROW_TICKS,"landing does not cancel the server grenade action");
            int before=grenades(p);
            for(int i=0;i<ArcAbilityRules.RELEASE_TICK;i++)ArcAbilities.tick(new PlayerTickEvent.Post(p));
            boolean released=grenades(p)==before+1;
            record("lift-then-grenade-landing",f,Map.of("stop_would_end_replacement_throw",endsThrow,"actual_grenade_released",released,
                "spent_cooldown",spent,"remaining_cooldown",p.getData(ModAttachmentTypes.GRENADE_COOLDOWN.get())));
            check(released,"positive: server reaches the real grenade release after landing");
            check(p.getData(ModAttachmentTypes.GRENADE_COOLDOWN.get())>0&&p.getData(ModAttachmentTypes.GRENADE_COOLDOWN.get())<=spent,"landing does not refund or double-spend grenade energy");
            check(!endsThrow,"lift landing stop must not end the replacement grenade visual while its real server release continues");
        }finally{GuardianAbilities.cancel(p);p.discard();}
        h.succeed();
    }

    @GameTest(template="empty")
    public static void ownLiftLandingStillStopsItsVisual(GameTestHelper h){
        var f=player(h);var p=f.player();
        try{
            var lift=lift(f);var sequence=new GuardianActionSequence();
            check(sequence.accept(5,lift.start(),lift.duration(),p.level().getGameTime(),0),"positive: own lift is accepted");
            p.setOnGround(true);RocketLiftEvents.pre(new PlayerTickEvent.Pre(p));var stop=f.listener().last();
            boolean endsLift=acceptStop(sequence,stop,5,lift.start());
            record("own-lift-landing",f,Map.of("stop_ends_own_lift",endsLift,"remaining_lift_ticks",p.getData(ModAttachmentTypes.ROCKET_LIFT_TICKS.get())));
            check(endsLift,"positive: normal landing still ends its matching lift visual");
            check(p.getData(ModAttachmentTypes.ROCKET_LIFT_TICKS.get())==0,"positive: normal landing clears real propulsion");
        }finally{GuardianAbilities.cancel(p);p.discard();}
        h.succeed();
    }

    @GameTest(template="empty")
    public static void landingStopBeforeLiftStartCannotReviveIt(GameTestHelper h){
        var f=player(h);var p=f.player();
        try{
            var lift=lift(f);p.setOnGround(true);RocketLiftEvents.pre(new PlayerTickEvent.Pre(p));var stop=f.listener().last();
            var sequence=new GuardianActionSequence();boolean endsUnrelated=acceptStop(sequence,stop,6,lift.start());
            boolean revived=sequence.accept(5,lift.start(),lift.duration(),p.level().getGameTime(),0);
            boolean acceptsThrow=sequence.accept(6,lift.start(),ArcAbilityRules.THROW_TICKS,p.level().getGameTime(),0);
            record("stop-before-lift-start",f,Map.of("stop_ends_unrelated_throw",endsUnrelated,"late_lift_start_revived",revived,"same_tick_throw_accepted",acceptsThrow));
            check(!endsUnrelated,"reordered lift stop cannot end an unrelated current throw");
            check(!revived,"actual landing stop tombstone must reject its delayed lift start");
            check(acceptsThrow,"positive: lift tombstone does not reject a same-tick grenade start");
        }finally{GuardianAbilities.cancel(p);p.discard();}
        h.succeed();
    }

    private static boolean acceptStop(GuardianActionSequence sequence,GuardianActionPacket stop,int current,long start){
        if(stop.action()==GuardianActionPacket.STOP_LIFT)return sequence.acceptsLiftStop(stop.start(),current,start);
        if(stop.action()==GuardianActionPacket.STOP)return sequence.acceptsStop(stop.start());
        if(stop.action()==GuardianActionPacket.STOP_SLIDE)return sequence.acceptsSlideStop(stop.start(),current,start);
        throw new GameTestAssertException("Unknown stop type in captured production packet: "+stop.action());
    }
    private static GuardianActionPacket lift(Fixture f){
        var p=f.player();GuardianMovementEvents.requestJump(p);var packet=f.listener().last();
        check(packet.action()==5&&packet.start()==p.getData(ModAttachmentTypes.LAST_AIR_JUMP.get()),"positive: real accepted lift packet retains LAST_AIR_JUMP start");
        check(p.getData(ModAttachmentTypes.ROCKET_LIFT_TICKS.get())==RocketLiftRules.POWERED_TICKS,"positive: actual lift propulsion budget is active");return packet;
    }
    private static Fixture player(GameTestHelper h){
        var p=new FakePlayer(h.getLevel(),new GameProfile(UUID.randomUUID(),"GuardianStopOwner"));
        p.setPos(Vec3.atBottomCenterOf(h.absolutePos(new BlockPos(2,22,1))));p.setYRot(0);p.setXRot(0);p.setOnGround(false);
        p.setData(ModAttachmentTypes.CLASS_CHOSEN.get(),true);p.setData(ModAttachmentTypes.GUARDIAN_CLASS.get(),GuardianClass.TITAN);
        p.setData(ModAttachmentTypes.GUARDIAN_LOADOUT.get(),GuardianLoadout.empty(GuardianClass.TITAN,GuardianElement.ARC));
        p.setData(ModAttachmentTypes.LAST_AIR_JUMP.get(),p.level().getGameTime()-10);
        var listener=new RecordingListener(p);p.connection=listener;
        // broadcastAndSend only forwards self packets for an entity in ChunkMap's tracking table.
        h.getLevel().addNewPlayer(p);return new Fixture(p,listener);
    }
    private static int grenades(ServerPlayer p){return p.serverLevel().getEntitiesOfClass(PulseGrenadeEntity.class,p.getBoundingBox().inflate(16)).size();}
    private static void record(String scenario,Fixture f,Map<String,Object> facts){
        var receipt=new LinkedHashMap<String,Object>();receipt.put("scenario",scenario);receipt.put("packets",f.listener().actions);receipt.put("facts",facts);
        receipt.put("server_release_timing","existing MOD adaptation; no native source event claim");
        try{var dir=Path.of("stopownership-evidence");Files.createDirectories(dir);
            Files.writeString(dir.resolve(scenario+"-"+System.currentTimeMillis()+".json"),new GsonBuilder().setPrettyPrinting().create().toJson(receipt));}
        catch(java.io.IOException error){throw new AssertionError(error);}
        Destiny2Mod.LOGGER.info("[GuardianStopOwnershipGameTests] {} {} packets={}",scenario,facts,f.listener().actions);
    }
    private static void check(boolean value,String why){if(!value)throw new GameTestAssertException(why);}
    private GuardianStopOwnershipGameTests(){}
}
