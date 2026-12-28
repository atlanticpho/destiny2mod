package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.ability.ThundercrashRules;
import com.atlanticpho.destiny2mod.network.NativeThundercrashPhasePacket;
import java.util.ArrayDeque;
import java.util.Objects;

/** Accepted MC phase events select the actual DE87 requests. The root flight
 * sequence starts during the casting animation; FLIGHT is an input change,
 * not another instance. Damage pulses retain their own ordered event identity. */
final class NativeThundercrashPhases {
    interface Owner {
        void state(NativeThundercrashPhasePacket fact);
        void begin(int sourceSequence,NativeThundercrashPhasePacket fact,boolean restored);
        void endHead(String reason);
        void contact(NativeThundercrashPhasePacket fact);
        void endPaidOwner();
        void stop();
    }
    private final NativeThundercrashPhasePacket first;
    private final boolean restoring;
    private final ArrayDeque<NativeThundercrashPhasePacket> pending=new ArrayDeque<>();
    private NativeThundercrashPhasePacket latest;
    private long consumedSequence;
    private long impactAction;
    private boolean initialized,terminal,closed;
    private int sourceAbilityState=1;
    private double sourceStateStarted;

    /** 186E610 -> DE84 entry6 -> 2E05:54 -> 205CB0: activate only from
     * state1, then reset owner+700 alongside owner+6F0=2. This is a source
     * Work19 request, not an inference from the MC FLIGHT packet. */
    boolean activateSelectedAbility(double sourceSeconds){
        if(closed||sourceAbilityState!=1)return false;
        sourceAbilityState=2;sourceStateStarted=sourceSeconds;return true;
    }
    int sourceAbilityState(){return sourceAbilityState;}
    /** A CONTACT-only observer has no startup scene to execute Work19. Restore
     * its prepared source timestamp without replaying activation or its effects. */
    void restoreContactActivation(double sourceSeconds){
        if(first.phase()==NativeThundercrashPhasePacket.CONTACT&&!initialized&&!closed)
            sourceStateStarted=sourceSeconds;
    }
    float sourceStateSeconds(double sourceSeconds){return Math.clamp((float)(sourceSeconds-sourceStateStarted),-1e9f,1e9f);}

    NativeThundercrashPhases(NativeThundercrashPhasePacket initial){
        this(initial,false);
    }
    NativeThundercrashPhases(NativeThundercrashPhasePacket initial,boolean restoring){
        this.restoring=restoring;
        first=Objects.requireNonNull(initial);latest=initial;pending.add(initial);
        // A late tracker can start at CONTACT without receiving the root
        // sequence. Preserve that accepted already-active snapshot; ordinary
        // START/FLIGHT episodes still require the actual Work19 callback.
        if(initial.phase()==NativeThundercrashPhasePacket.CONTACT)sourceAbilityState=2;
        terminal=initial.phase()>=NativeThundercrashPhasePacket.END;
    }
    boolean accept(NativeThundercrashPhasePacket next){
        if(next.ownerId()!=first.ownerId()||!next.ownerUuid().equals(first.ownerUuid())
                ||next.paidIdentity()!=first.paidIdentity()||next.rootStart()!=first.rootStart()
                ||next.rootBody()!=first.rootBody())throw new IllegalArgumentException("Different actual Thundercrash episode");
        if(closed||terminal||next.eventSequence()<=latest.eventSequence())return false;
        latest=next;pending.add(next);terminal=next.phase()>=NativeThundercrashPhasePacket.END;return true;
    }
    NativeThundercrashPhasePacket latest(){return latest;}
    int pendingCount(){return pending.size();}
    long consumedSequence(){return consumedSequence;}
    void drain(Owner owner){
        if(closed)return;
        while(!pending.isEmpty()){
            var event=pending.removeFirst();
            owner.state(event);
            switch(event.phase()){
                case NativeThundercrashPhasePacket.START,NativeThundercrashPhasePacket.FLIGHT -> {
                    if(!initialized){
                        initialized=true;
                        owner.begin(startSequence(event.rootBody()),event,
                            restoring||event.phase()!=NativeThundercrashPhasePacket.START||event.publishedTick()>event.phaseStart());
                    }
                }
                case NativeThundercrashPhasePacket.CONTACT -> {
                    if(impactAction!=event.actionIdentity()){
                        if(initialized)owner.endHead("actual_contact_replaces_flight_request");
                        initialized=true;impactAction=event.actionIdentity();
                        owner.begin(contactSequence(event.body()),event,restoring||event.publishedTick()>event.phaseStart());
                    }
                    // Several server pulses can arrive before the next render.
                    // None may be replaced by the latest phase snapshot.
                    owner.contact(event);
                }
                case NativeThundercrashPhasePacket.END -> {
                    if(initialized)owner.endHead("actual_natural_END");
                    sourceAbilityState=0;owner.endPaidOwner();closed=true;
                }
                case NativeThundercrashPhasePacket.STOP -> {sourceAbilityState=0;owner.stop();closed=true;}
                default -> throw new IllegalArgumentException("Unknown accepted phase");
            }
            consumedSequence=event.eventSequence();
        }
    }
    void discard(){pending.clear();sourceAbilityState=0;closed=true;}
    /** C2FFFC 43B0/43E8 -> DEB0/DEB1; 4420/4458 -> DEC7/DEC8.
     * Its 44C8 natural-ending request is empty, never an invented explosion. */
    static int startSequence(int body){return switch(body){
        case ThundercrashRules.GROUND_START_BODY->0x80C3DEB0;
        case ThundercrashRules.AIR_START_BODY->0x80C3DEB1;
        default->throw new IllegalArgumentException("Unknown original start branch");
    };}
    static int contactSequence(int body){return switch(body){
        case ThundercrashRules.GROUND_CONTACT_BODY->0x80C3DEC7;
        case ThundercrashRules.OTHER_CONTACT_BODY->0x80C3DEC8;
        default->throw new IllegalArgumentException("Unknown original contact branch");
    };}
}
