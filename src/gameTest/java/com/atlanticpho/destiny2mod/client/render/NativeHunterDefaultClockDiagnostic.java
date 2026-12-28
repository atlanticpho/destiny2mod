package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.client.GuardianActionClient;
import com.atlanticpho.destiny2mod.client.NativeSkillClientClock;
import com.atlanticpho.destiny2mod.client.NativeSkillReleaseClient;
import com.google.gson.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientChatReceivedEvent;

/** Same-cast evidence for real vanilla +9/back packets and effective release.
 * A missing before-release receipt witness fails this diagnostic; it is never
 * synthesized by sending an early release or moving the real six-tick gate. */
@EventBusSubscriber(modid="destiny2mod",value=Dist.CLIENT)
public final class NativeHunterDefaultClockDiagnostic {
    private static final boolean ENABLED=Boolean.getBoolean("destiny2mod.hunterDefaultClockProbe")
        &&(Boolean.getBoolean("destiny2mod.hunterSolarKnifeFullHarness")||Boolean.getBoolean("destiny2mod.proximityKnifeFullHarness"));
    private static final class State {
        final long nonce,hash;long cast=-1,armedServer=-1,armedWorld=-1,restoredCast=-1,restoredServer=-1;boolean requested,received;
        double previousMapped=Double.NEGATIVE_INFINITY;int receivedBeforeGate,hiddenAfterGate;
        State(long nonce,long hash){this.nonce=nonce;this.hash=hash;}
    }
    private static State state;private static long nextNonce=1;
    private record Completed(long cast,long hash){}
    private static final java.util.Set<Completed> COMPLETED=new java.util.LinkedHashSet<>();
    static boolean beforePaid(long hash){
        if(!ENABLED)return true;var mc=Minecraft.getInstance();
        if(hash!=4016776973L&&hash!=4016776974L)throw new IllegalArgumentException("Only two own default Hunter actions enter this clock fixture");
        if(state==null){state=new State(nextNonce++,hash);mc.player.connection.sendCommand("d2hunterdefaultclock arm "+state.nonce);return false;}
        if(state.hash!=hash||state.requested)throw new IllegalStateException("Previous actual clock case was not completed");
        if(state.armedServer<0)return false;
        long offset=state.armedWorld-state.armedServer;
        if(offset<7||offset>11)throw new IllegalStateException("Actual +9 time packet was not observed before the paid request: "+offset);
        state.requested=true;return true;
    }
    @SubscribeEvent public static void chat(ClientChatReceivedEvent.System event){if(!ENABLED||state==null)return;var mc=Minecraft.getInstance();if(mc.level==null)return;
        String text=event.getMessage().getString();if(!text.startsWith("[HunterDefaultClock] "))return;var fields=text.split(" ");
        if(Long.parseLong(fields[2])!=state.nonce)return;
        if(fields[1].equals("ARMED")){
            if(Long.parseLong(fields[3])!=state.hash)throw new IllegalStateException("Actual clock marker belongs to a different selected item");
            state.armedServer=Long.parseLong(fields[4]);state.armedWorld=mc.level.getGameTime();
        }else if(fields[1].equals("RESTORED")){state.restoredCast=Long.parseLong(fields[3]);state.restoredServer=Long.parseLong(fields[5]);}
    }
    static JsonObject observe(AbstractClientPlayer player,long cast,long hash,float partial){
        if(!ENABLED)return null;
        if(state==null||!state.requested||state.hash!=hash||GuardianActionClient.actionInstance(player)!=cast)
            throw new IllegalStateException("Clock evidence lacks the actual requested same-item/action cast");
        if(state.cast<0)state.cast=cast;else if(state.cast!=cast)throw new IllegalStateException("Clock diagnostic crossed actual cast identities");
        if(!NativeSkillClientClock.bound(player.getId(),cast))throw new IllegalStateException("Actual own cast has no publication-bound clock");
        double mapped=NativeSkillClientClock.serverTicks(player.getId(),cast,partial);
        if(mapped+1e-7<state.previousMapped)throw new IllegalStateException("Actual source clock moved backwards through SetTime");state.previousMapped=mapped;
        long gate=NativeSkillReleaseClient.releaseServerTick(player,hash);boolean received=NativeSkillReleaseClient.releaseReceived(player,hash),hidden=NativeSkillReleaseClient.released(player,hash);
        if(state.received&&!received)throw new IllegalStateException("Actual release receipt was lost across clock correction");state.received|=received;
        if(received){if(gate<0)throw new IllegalStateException("Actual release packet lost its authority tick");
            if(mapped+1e-8<gate){if(hidden)throw new IllegalStateException("Actual authority receipt hid a same-cast pre-release hand");state.receivedBeforeGate++;}
            else{if(!hidden)throw new IllegalStateException("Actual authority release was not consumed at its mapped timestamp");state.hiddenAfterGate++;}}
        var row=new JsonObject();row.addProperty("nonce",state.nonce);row.addProperty("actual_inventory_hash",hash);row.addProperty("actual_cast",cast);
        row.addProperty("actual_ARMED_server_tick",state.armedServer);row.addProperty("actual_ARMED_client_world_tick",state.armedWorld);row.addProperty("actual_initial_raw_offset",state.armedWorld-state.armedServer);
        row.addProperty("actual_RESTORED_cast",state.restoredCast);row.addProperty("actual_RESTORED_server_tick",state.restoredServer);row.addProperty("actual_source_mapped_server_tick",mapped);
        row.addProperty("actual_release_packet_tick",gate);row.addProperty("actual_release_received",received);row.addProperty("actual_release_effective_hidden",hidden);
        row.addProperty("actual_received_before_gate_and_not_hidden_frames",state.receivedBeforeGate);row.addProperty("actual_received_after_gate_and_hidden_frames",state.hiddenAfterGate);
        row.addProperty("actual_early_release_edge_exercised",state.receivedBeforeGate>0);
        row.addProperty("require_naturally_early_release_witness",Boolean.getBoolean("destiny2mod.hunterRequireEarlyReleaseWitness"));
        row.addProperty("actual_backward_packet_after_CAST_receipt",NativeSkillClientClock.observedBackwardCorrectionSinceReceipt(player.getId(),cast,1));
        row.add("actual_source_clock",new Gson().toJsonTree(NativeSkillClientClock.diagnostic(player.getId(),cast,partial)));return row;
    }
    static void require(long cast,long hash){
        if(!ENABLED)return;var mc=Minecraft.getInstance();
        var completed=new Completed(cast,hash);if(COMPLETED.contains(completed))return;
        if(state==null||state.cast!=cast||state.hash!=hash||state.restoredCast!=cast||state.armedWorld-state.armedServer<7
                ||!NativeSkillClientClock.observedBackwardCorrectionSinceReceipt(mc.player.getId(),cast,1)
                ||Boolean.getBoolean("destiny2mod.hunterRequireEarlyReleaseWitness")&&state.receivedBeforeGate<1||state.hiddenAfterGate<1)
            throw new IllegalStateException("Actual clock case lacks real +9/back, due-release hidden, or the explicitly requested early-receipt witness");
        COMPLETED.add(completed);while(COMPLETED.size()>16)COMPLETED.remove(COMPLETED.iterator().next());state=null;
    }
    private NativeHunterDefaultClockDiagnostic(){}
}
