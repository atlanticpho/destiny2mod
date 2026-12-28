package com.atlanticpho.destiny2mod.gametest;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.atlanticpho.destiny2mod.ability.*;
import com.atlanticpho.destiny2mod.armor.*;
import com.atlanticpho.destiny2mod.client.animation.GuardianActionSequence;
import com.atlanticpho.destiny2mod.light.ModAttachmentTypes;
import com.atlanticpho.destiny2mod.network.*;
import com.google.gson.GsonBuilder;
import com.mojang.authlib.GameProfile;
import io.netty.buffer.Unpooled;
import java.nio.file.*;
import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.*;
import net.minecraft.network.*;
import net.minecraft.network.protocol.*;
import net.minecraft.network.protocol.common.ClientboundCustomPayloadPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.gametest.*;

/** Actual production senders and receiver, with deliberately reordered captured wire packets. */
@GameTestHolder("destiny2mod_guardian_action_instance")
@PrefixGameTestTemplate(false)
public final class GuardianActionInstanceGameTests {
    private static final class RecordingListener extends ServerGamePacketListenerImpl {
        final List<GuardianActionPacket> packets=new ArrayList<>();
        RecordingListener(ServerPlayer p){super(p.server,new Connection(PacketFlow.SERVERBOUND),p,CommonListenerCookie.createInitial(p.getGameProfile(),false));}
        @Override public void send(Packet<?> packet){record(packet);}
        @Override public void send(Packet<?> packet,PacketSendListener listener){record(packet);}
        private void record(Packet<?> packet){if(packet instanceof ClientboundCustomPayloadPacket custom&&custom.payload() instanceof GuardianActionPacket action)packets.add(action);}
        GuardianActionPacket last(){check(!packets.isEmpty(),"actual action packet exists");return packets.getLast();}
        GuardianActionPacket last(int action){return packets.stream().filter(p->p.action()==action).reduce((a,b)->b).orElseThrow(()->new GameTestAssertException("Missing actual action "+action));}
    }
    private record Fixture(ServerPlayer p,RecordingListener listener){}
    private static boolean accept(GuardianActionSequence s,GuardianActionPacket p,long now){return s.acceptOwned(p.action(),p.start(),p.duration(),now,0,p.instance());}
    private static long cast(GuardianActionPacket p){return GuardianActionIdentity.cast(p.instance());}
    private static long revision(GuardianActionPacket p){return GuardianActionIdentity.publication(p.instance());}

    @GameTest(template="empty") public static void sameTickRecastSurvivesOldStopAndReleasesOnce(GameTestHelper h){
        var f=player(h,GuardianClass.TITAN,null);var p=f.p();
        try{
            ArcAbilities.request(p,1);var a=f.listener().last(6);ArcAbilities.cancel(p);var stop=f.listener().last(0);
            p.setData(ModAttachmentTypes.GRENADE_COOLDOWN.get(),0); // isolated fixture replenishes charge for a real second request
            ArcAbilities.request(p,1);var b=f.listener().last(6);
            check(a.start()==b.start()&&a.action()==b.action()&&cast(a)!=cast(b),"two real same-tick/same-kind releases have different casts");
            var sequence=new GuardianActionSequence();check(accept(sequence,a,p.level().getGameTime()),"positive old throw");check(accept(sequence,b,p.level().getGameTime()),"positive fresh throw");
            check(!sequence.acceptsOwnedStop(stop.instance(),b.instance()),"old real STOP cannot end fresh throw");
            int before=grenades(p);for(int i=0;i<ArcAbilityRules.RELEASE_TICK;i++)ArcAbilities.tick(new PlayerTickEvent.Post(p));
            check(grenades(p)==before+1,"only the fresh server throw releases, canceled throw produces no late grenade");
            ArcAbilities.cancel(p);var ownStop=f.listener().last(0);check(sequence.acceptsOwnedStop(ownStop.instance(),b.instance()),"positive own STOP still ends fresh cast");
            record("same-tick-recast",f);
        }finally{cleanup(p);}h.succeed();
    }
    @GameTest(template="empty") public static void stopBeforeDelayedStartCannotRevive(GameTestHelper h){
        var f=player(h,GuardianClass.TITAN,null);var p=f.p();
        try{ArcAbilities.request(p,1);var a=f.listener().last(6);ArcAbilities.cancel(p);var stop=f.listener().last(0);
            var sequence=new GuardianActionSequence();check(!sequence.acceptsOwnedStop(stop.instance(),0),"STOP first has no current model");check(!accept(sequence,a,p.level().getGameTime()),"late canceled START is rejected");
            p.setData(ModAttachmentTypes.GRENADE_COOLDOWN.get(),0);ArcAbilities.request(p,1);check(accept(sequence,f.listener().last(6),p.level().getGameTime()),"positive fresh unrelated cast still starts");record("stop-before-start",f);
        }finally{cleanup(p);}h.succeed();
    }
    @GameTest(template="empty") public static void olderGlideLandingSurvivesNewerThrowStop(GameTestHelper h){
        var f=player(h,GuardianClass.WARLOCK,null);var p=f.p();
        try{check(ArcClassAbilities.jump(p),"positive actual Warlock glide request");var glide=f.listener().last(38);
            ArcAbilities.request(p,1);var throwing=f.listener().last(6);ArcAbilities.cancel(p);var stop=f.listener().last(0);
            p.setOnGround(true);ArcClassAbilities.tick(new PlayerTickEvent.Post(p));var landing=f.listener().last(39);
            check(cast(glide)==cast(landing)&&revision(landing)>revision(throwing),"older real glide cast advances with a later publication after throw cancellation");
            var sequence=new GuardianActionSequence();check(accept(sequence,glide,p.level().getGameTime()),"positive glide");check(accept(sequence,throwing,p.level().getGameTime()),"positive throw");
            check(sequence.acceptsOwnedStop(stop.instance(),throwing.instance()),"positive throw STOP");check(accept(sequence,landing,p.level().getGameTime()),"single-cast STOP must not retire older still-valid glide landing");record("glide-throw-landing",f);
        }finally{cleanup(p);}h.succeed();
    }
    @GameTest(template="empty") public static void thunderChargeReleaseShareCastAndCannotRollBack(GameTestHelper h){
        var f=player(h,GuardianClass.TITAN,null);var p=f.p();
        try{p.setOnGround(true);p.setData(ModAttachmentTypes.ARC_MELEE.get(),ArcLoadout.Melee.THUNDERCLAP.ordinal());
            ArcAbilities.thunder(p,false);var charge=f.listener().last(14);ArcAbilities.thunder(p,true);var release=f.listener().last(15);
            check(cast(charge)==cast(release)&&revision(release)>revision(charge),"actual charge/release remain one cast with strict stage order");
            var sequence=new GuardianActionSequence();check(accept(sequence,release,p.level().getGameTime()),"positive release accepted even when charge is delayed");check(!accept(sequence,charge,p.level().getGameTime()),"late charge cannot roll release backward");
            ArcAbilities.cancel(p);var stop=f.listener().last(0);check(sequence.acceptsOwnedStop(stop.instance(),release.instance()),"positive same-cast cancel");check(!accept(sequence,release,p.level().getGameTime()),"canceled release cannot revive");record("thunder-stages",f);
        }finally{cleanup(p);}h.succeed();
    }
    @GameTest(template="empty") public static void retiredPlayerCannotMintBarrierAgainstReplacement(GameTestHelper h){
        var old=player(h,GuardianClass.TITAN,null);var replacement=player(h,GuardianClass.TITAN,old.p().getUUID());
        try{ArcAbilities.request(old.p(),1);ArcAbilities.request(replacement.p(),1);var b=replacement.listener().last(6);
            int oldCount=old.listener().packets.size(),newCount=replacement.listener().packets.size();
            GuardianAbilities.cancel(old.p());GuardianAbilities.logout(new PlayerEvent.PlayerLoggedOutEvent(old.p()));
            check(old.listener().packets.size()==oldCount&&replacement.listener().packets.size()==newCount,"old callbacks cannot publish larger barriers or target replacement packets");
            check(GuardianActionAuthority.trackingPackets(replacement.p()).contains(b),"positive replacement retains exact original packet");
            GuardianAbilities.cancel(replacement.p());var clear=replacement.listener().last(GuardianActionPacket.CLEAR_ALL);
            var sequence=new GuardianActionSequence();check(accept(sequence,b,replacement.p().level().getGameTime()),"positive replacement accepted");check(sequence.acceptsClear(clear.instance()),"positive current-owner lifecycle clear works");check(!accept(sequence,b,replacement.p().level().getGameTime()),"clear-before-delayed-duplicate prevents resurrection");
            replacement.p().setData(ModAttachmentTypes.GRENADE_COOLDOWN.get(),0);ArcAbilities.request(replacement.p(),1);var fresh=replacement.listener().last(6);
            check(accept(sequence,fresh,replacement.p().level().getGameTime()),"positive fresh post-barrier release");check(!sequence.acceptsClear(clear.instance()),"old barrier cannot clear a newer release");record("replacement-barrier",replacement);
        }finally{cleanup(old.p());cleanup(replacement.p());}h.succeed();
    }
    @GameTest(template="empty") public static void trackingReplaysOriginalAndMissedStopWithoutAllocating(GameTestHelper h){
        var f=player(h,GuardianClass.TITAN,null);var p=f.p();
        try{ArcAbilities.request(p,1);var start=f.listener().last(6);var first=GuardianActionAuthority.trackingPackets(p);var second=GuardianActionAuthority.trackingPackets(p);
            check(first.equals(second)&&first.contains(start),"read-only tracking preserves original identity, start and publication");
            ArcAbilities.cancel(p);var stop=f.listener().last(0);var replay=GuardianActionAuthority.trackingPackets(p);check(replay.contains(stop)&&!replay.contains(start),"observer that missed cancellation receives original STOP, not old START");
            var sequence=new GuardianActionSequence();sequence.acceptsOwnedStop(stop.instance(),0);check(!accept(sequence,start,p.level().getGameTime()),"tracking STOP before delayed START prevents resurrection");
            GuardianAbilities.cancel(p);var barrier=f.listener().last(GuardianActionPacket.CLEAR_ALL);check(GuardianActionAuthority.trackingPackets(p).equals(List.of(barrier)),"force-clear barrier retained for later tracking without minting a new one");record("tracking-controls",f);
        }finally{cleanup(p);}h.succeed();
    }
    @GameTest(template="empty") public static void staleWorldEventCannotCreateNewBarrier(GameTestHelper h){
        var f=player(h,GuardianClass.TITAN,null);var p=f.p();
        try{ArcAbilities.request(p,1);var start=f.listener().last(6);int count=f.listener().packets.size();
            GuardianAbilities.dimension(new PlayerEvent.PlayerChangedDimensionEvent(p,p.serverLevel().dimension(),Level.NETHER));
            check(f.listener().packets.size()==count&&GuardianActionAuthority.trackingPackets(p).contains(start),"old-world destination mismatch cannot mint a force-clear barrier");
            GuardianAbilities.dimension(new PlayerEvent.PlayerChangedDimensionEvent(p,Level.NETHER,p.serverLevel().dimension()));
            check(f.listener().last().action()==GuardianActionPacket.CLEAR_ALL,"positive actual-current-world callback clears the cast");record("dimension-event-gate",f);
        }finally{cleanup(p);}h.succeed();
    }
    @GameTest(template="empty") public static void liftControlKeepsIdentityAndDoesNotStopThrow(GameTestHelper h){
        var f=player(h,GuardianClass.TITAN,null);var p=f.p();
        try{GuardianMovementEvents.requestJump(p);var lift=f.listener().last(5);ArcAbilities.request(p,1);var throwing=f.listener().last(6);
            p.setOnGround(true);RocketLiftEvents.pre(new PlayerTickEvent.Pre(p));var stop=f.listener().last(GuardianActionPacket.STOP_LIFT);
            check(stop.instance()==lift.instance()&&stop.start()==lift.start(),"STOP_LIFT50 remains compatible with exact original lift");
            var sequence=new GuardianActionSequence();check(accept(sequence,lift,p.level().getGameTime()),"positive lift");check(accept(sequence,throwing,p.level().getGameTime()),"positive throw");check(!sequence.acceptsOwnedStop(stop.instance(),throwing.instance()),"lift stop cannot cancel newer throw");record("lift-control",f);
        }finally{cleanup(p);}h.succeed();
    }
    @GameTest(template="empty") public static void slideControlStopsOnlyItsCast(GameTestHelper h){
        var f=player(h,GuardianClass.TITAN,null);var p=f.p();
        try{p.setOnGround(true);p.setSprinting(true);p.setDeltaMovement(0,0,.3);GuardianSlideEvents.request(p,1);var slide=f.listener().last(2);
            GuardianSlideEvents.request(p,0);var stop=f.listener().last(GuardianActionPacket.STOP_SLIDE);ArcAbilities.request(p,1);var throwing=f.listener().last(6);
            var sequence=new GuardianActionSequence();check(accept(sequence,slide,p.level().getGameTime()),"positive slide");check(sequence.acceptsOwnedStop(stop.instance(),slide.instance()),"positive own slide STOP");check(accept(sequence,throwing,p.level().getGameTime()),"positive later throw");check(!sequence.acceptsOwnedStop(stop.instance(),throwing.instance()),"late slide stop cannot end replacement");record("slide-control",f);
        }finally{cleanup(p);}h.succeed();
    }
    @GameTest(template="empty") public static void sevenFieldWireRoundTripsMaximumIdentity(GameTestHelper h){
        var packet=new GuardianActionPacket(123,6,9876543210L,26,.125f,-.75f,GuardianActionIdentity.of(GuardianActionIdentity.MAX_CAST,GuardianActionIdentity.MAX_PUBLICATION));
        var buffer=Unpooled.buffer();try{GuardianActionPacket.STREAM_CODEC.encode(buffer,packet);check(packet.equals(GuardianActionPacket.STREAM_CODEC.decode(buffer))&&!buffer.isReadable(),"actual seven-field VAR_LONG wire roundtrip retains all fields at positive long maximum");}
        finally{buffer.release();}h.succeed();
    }
    private static Fixture player(GameTestHelper h,GuardianClass kind,UUID uuid){
        var p=new FakePlayer(h.getLevel(),new GameProfile(uuid==null?UUID.randomUUID():uuid,"GuardianInstance"));
        h.setBlock(new BlockPos(2,0,1),Blocks.STONE);p.setPos(Vec3.atBottomCenterOf(h.absolutePos(new BlockPos(2,1,1))));p.setYRot(0);p.setXRot(0);p.setOnGround(false);
        p.setData(ModAttachmentTypes.CLASS_CHOSEN.get(),true);p.setData(ModAttachmentTypes.GUARDIAN_CLASS.get(),kind);
        p.setData(ModAttachmentTypes.GUARDIAN_LOADOUT.get(),GuardianLoadout.empty(kind,GuardianElement.ARC));p.setData(ModAttachmentTypes.LAST_AIR_JUMP.get(),p.level().getGameTime()-10);
        var listener=new RecordingListener(p);p.connection=listener;h.getLevel().addNewPlayer(p);return new Fixture(p,listener);
    }
    private static int grenades(ServerPlayer p){return p.serverLevel().getEntitiesOfClass(PulseGrenadeEntity.class,p.getBoundingBox().inflate(16)).size();}
    private static void cleanup(ServerPlayer p){GuardianAbilities.cancel(p);p.discard();}
    private static void record(String scenario,Fixture f){try{var dir=Path.of("action-instance-evidence");Files.createDirectories(dir);var data=new LinkedHashMap<String,Object>();data.put("scenario",scenario);data.put("packets",f.listener().packets);data.put("native_skill_sample",false);data.put("real_multiplayer_verified",false);data.put("release_times","existing MOD adaptation");Files.writeString(dir.resolve(scenario+"-"+System.currentTimeMillis()+".json"),new GsonBuilder().setPrettyPrinting().create().toJson(data));}
        catch(java.io.IOException e){throw new AssertionError(e);}Destiny2Mod.LOGGER.info("[GuardianActionInstanceGameTests] {} {}",scenario,f.listener().packets);}
    private static void check(boolean value,String why){if(!value)throw new GameTestAssertException(why);}
    private GuardianActionInstanceGameTests(){}
}
