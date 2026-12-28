package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.network.GuardianActionIdentity;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

/** Explicit MC paid-episode quantity for the original signed2E05+6F0 reader.
 * Actual ordered host facts own this state; a transient foreground animation
 * slot and the generic cast-less budget packet do not own the paid lifetime.
 * The0/1/2 MC correspondence is separate from3509 attack-state461 and does
 * not assert original D2 input-event meanings or transition timing. */
final class NativeFistsAbilityStateQuantity {
    enum Kind { PAID_START, ACTION, NATURAL_END, HARD_STOP, OTHER }
    /** Copied only after HostFacts admits the actual packet/world/owner/order.
     * This pure record makes the accepted facts and lifecycle fold reviewable
     * without an animation, game world, clock advancement or invented packet. */
    record ActualFact(UUID ownerUuid,int ownerId,long rawPaidIdentity,long actionIdentity,
            long eventSequence,Kind kind,int mcAction,int remainingSuperTicks,long serverTick,double receivedOrdinal) {
        ActualFact {
            Objects.requireNonNull(ownerUuid);Objects.requireNonNull(kind);
            if(ownerId<0||!GuardianActionIdentity.valid(rawPaidIdentity)||!GuardianActionIdentity.valid(actionIdentity)
                    ||GuardianActionIdentity.cast(rawPaidIdentity)!=GuardianActionIdentity.cast(actionIdentity)
                    ||eventSequence<1||serverTick<0||!Double.isFinite(receivedOrdinal))
                throw new IllegalArgumentException("Actual accepted paid Fists lifecycle fact required");
        }
    }

    static final class State {
        private final Object actualWorld;private final UUID ownerUuid;private final int ownerId;
        private final long rawPaidIdentity,startSequence;private final List<Map<String,Object>> transitions=new ArrayList<>();
        private long sequence,lastActionIdentity,lastServerTick;private int lastAction,mode=1,acceptedFacts=1,ignoredAfterTerminal;
        private int remainingSuperTicks;
        private double lastReceiptOrdinal;private Kind serverTerminal;private String localStopReason="";
        State(Object world,ActualFact start){
            actualWorld=Objects.requireNonNull(world);Objects.requireNonNull(start);
            if(start.kind()!=Kind.PAID_START||start.mcAction()!=10||start.actionIdentity()!=start.rawPaidIdentity())
                throw new IllegalArgumentException("Only the actual paid root10 constructs a Fists episode");
            ownerUuid=start.ownerUuid();ownerId=start.ownerId();rawPaidIdentity=start.rawPaidIdentity();startSequence=sequence=start.eventSequence();
            lastActionIdentity=start.actionIdentity();lastAction=start.mcAction();lastServerTick=start.serverTick();lastReceiptOrdinal=start.receivedOrdinal();remainingSuperTicks=start.remainingSuperTicks();
            transition("actual_server_PAID_START",start.receivedOrdinal());
        }
        void requireActualEpisode(Object world,UUID owner,int actualOwnerId,long rawIdentity){
            if(world!=actualWorld||!ownerUuid.equals(owner)||actualOwnerId!=ownerId||rawIdentity!=rawPaidIdentity)
                throw new IllegalArgumentException("Actual Fists lifecycle episode crossed world, owner or raw paid identity");
        }
        boolean accept(Object world,ActualFact fact){
            requireActualEpisode(world,fact.ownerUuid(),fact.ownerId(),fact.rawPaidIdentity());
            if(fact.eventSequence()<=sequence)throw new IllegalStateException("Actual Fists lifecycle fact order regressed");
            if(terminal()){ignoredAfterTerminal++;return false;}
            if(fact.kind()==Kind.PAID_START)throw new IllegalArgumentException("A Fists episode cannot receive a second paid START");
            int previous=mode;
            if(fact.kind()==Kind.ACTION){
                if(fact.mcAction()==10)mode=1;
                else if(fact.mcAction()==11||fact.mcAction()==12||fact.mcAction()==13||fact.mcAction()==16)mode=2;
                else throw new IllegalArgumentException("Not an actual Fists lifecycle action: "+fact.mcAction());
                lastActionIdentity=fact.actionIdentity();lastAction=fact.mcAction();
            }else if(fact.kind()==Kind.NATURAL_END||fact.kind()==Kind.HARD_STOP){serverTerminal=fact.kind();mode=0;}
            sequence=fact.eventSequence();lastServerTick=fact.serverTick();lastReceiptOrdinal=fact.receivedOrdinal();remainingSuperTicks=fact.remainingSuperTicks();acceptedFacts++;
            if(previous!=mode)transition("actual_server_"+fact.kind(),fact.receivedOrdinal());
            return previous!=mode;
        }
        /** An observed MC owner/world retirement is a local cancellation fact,
         * not a fabricated server STOP or a guessed expiry from another cast. */
        boolean actualMcStop(String reason,double observedOrdinal){
            Objects.requireNonNull(reason);if(reason.isBlank()||!Double.isFinite(observedOrdinal))throw new IllegalArgumentException("Actual MC retirement fact required");
            if(!localStopReason.isEmpty())return false;
            int previous=mode;localStopReason=reason;mode=0;transition("actual_MC_owner_retirement",observedOrdinal);return previous!=0;
        }
        float energy(double ordinal){
            if(terminal())return 0;
            double elapsed=Math.max(0,ordinal-lastReceiptOrdinal);
            return (float)(Math.max(0,remainingSuperTicks-elapsed)/com.atlanticpho.destiny2mod.ability.FistsRules.DURATION);
        }
        boolean terminal(){return serverTerminal!=null||!localStopReason.isEmpty();}
        void observeEnergy(int remaining, double receipt) {
            remainingSuperTicks = remaining;
            lastReceiptOrdinal = receipt;
        }
        void copyEnergy(State prior) {
            observeEnergy(prior.remainingSuperTicks, prior.lastReceiptOrdinal);
        }
        private void transition(String origin,double ordinal){
            var row=new LinkedHashMap<String,Object>();row.put("origin",origin);row.put("value",mode);row.put("event_sequence",sequence);
            row.put("actual_action_identity",lastActionIdentity);row.put("actual_MC_action",lastAction);row.put("server_tick",lastServerTick);
            row.put("actual_MC_ordinal",ordinal);if(!localStopReason.isEmpty())row.put("local_stop_reason",localStopReason);transitions.add(Map.copyOf(row));
        }
        float[] vector(){return new float[]{mode,mode,mode,mode};}
        Map<String,Object> snapshot(){
            var out=new LinkedHashMap<String,Object>();out.put("key","8B399753");out.put("source_name","ability_state");
            out.put("actual_owner_uuid",ownerUuid.toString());out.put("actual_owner_id",ownerId);out.put("actual_raw_paid_identity",rawPaidIdentity);
            out.put("actual_parent_cast",GuardianActionIdentity.cast(rawPaidIdentity));out.put("actual_start_event_sequence",startSequence);
            out.put("last_actual_event_sequence",sequence);out.put("accepted_actual_facts",acceptedFacts);out.put("ignored_facts_after_terminal",ignoredAfterTerminal);
            out.put("last_actual_action_identity",lastActionIdentity);out.put("last_actual_MC_action",lastAction);out.put("last_server_tick",lastServerTick);
            out.put("last_received_MC_ordinal",lastReceiptOrdinal);out.put("value",mode);out.put("terminal",terminal());
            out.put("server_terminal_origin",serverTerminal==null?"none":serverTerminal.name());out.put("MC_local_stop_reason",localStopReason);
            out.put("actual_mode_transitions",List.copyOf(transitions));out.put("actual_world_bound_at_admission",true);
            out.put("temporary_animation_slot_is_lifetime_authority",false);out.put("generic_budget_is_episode_authority",false);
            out.put("MC_policy","actual paid START10->1; actual ordered successor ACTION11/12/13/16->2; actual END/STOP or observed MC owner retirement->0");
            out.put("native_input_event_semantics_or_transition_timing_captured",false);return Map.copyOf(out);
        }
    }
    private NativeFistsAbilityStateQuantity(){}
}
