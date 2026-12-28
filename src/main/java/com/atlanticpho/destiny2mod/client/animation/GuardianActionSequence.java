package com.atlanticpho.destiny2mod.client.animation;

/** Remembers accepted packets after their visual action ends, so delayed duplicates cannot replay it. */
public final class GuardianActionSequence {
    private long start = Long.MIN_VALUE;
    private final java.util.BitSet acceptedAtStart = new java.util.BitSet();
    private long stoppedSlideStart = Long.MIN_VALUE;
    private long stoppedLiftStart = Long.MIN_VALUE;
    private long stormAttackStart = Long.MIN_VALUE;
    private long acceptedIdentity,acceptedPublication,clearCast;
    private final java.util.Map<Long,Long> stoppedCasts=new java.util.HashMap<>();

    private boolean liveCast(long identity){
        long cast=com.atlanticpho.destiny2mod.network.GuardianActionIdentity.cast(identity);
        return com.atlanticpho.destiny2mod.network.GuardianActionIdentity.valid(identity)
            &&cast>clearCast&&!stoppedCasts.containsKey(cast);
    }

    /** A companion packet can arrive before START, including a tracking replay
     * for a replacement entity. STOP and CLEAR retire that same opportunity. */
    public boolean awaitingStart(long identity,boolean newTrackingActor){
        return liveCast(identity)&&(com.atlanticpho.destiny2mod.network.GuardianActionIdentity.publication(identity)>acceptedPublication
            ||newTrackingActor&&identity==acceptedIdentity);
    }

    /** Production v19 ordering: publication orders visuals, while STOP targets only one cast. */
    public boolean acceptOwned(int incoming,long incomingStart,int duration,long now,int currentAction,long identity){
        long publication=com.atlanticpho.destiny2mod.network.GuardianActionIdentity.publication(identity);
        if(!awaitingStart(identity,false)||!GuardianActionDefinitions.supported(incoming)||duration<1)return false;
        double elapsed=(double)now-incomingStart;if(elapsed < -2||elapsed>=duration)return false;
        acceptedIdentity=identity;acceptedPublication=publication;
        // All valid stages of a canceled cast precede its cached STOP publication.
        // Once a later START was accepted, its publication high-water rejects those packets.
        stoppedCasts.entrySet().removeIf(e->e.getValue()<acceptedPublication);
        return true;
    }
    /** STOP retires the whole cast, including stages whose START is still in transit. */
    public boolean acceptsOwnedStop(long identity,long currentIdentity){
        if(!com.atlanticpho.destiny2mod.network.GuardianActionIdentity.valid(identity))return false;
        long cast=com.atlanticpho.destiny2mod.network.GuardianActionIdentity.cast(identity);
        long publication=com.atlanticpho.destiny2mod.network.GuardianActionIdentity.publication(identity);
        if(cast>clearCast&&publication>=acceptedPublication)stoppedCasts.merge(cast,publication,Math::max);
        return currentIdentity>0&&cast==com.atlanticpho.destiny2mod.network.GuardianActionIdentity.cast(currentIdentity);
    }
    /** Only an actual new tracking entity may resume the identical original, unexpired packet. */
    public boolean resumeOwned(int action,long start,int duration,long now,long identity){
        double elapsed=(double)now-start;
        return identity==acceptedIdentity&&liveCast(identity)
            &&GuardianActionDefinitions.supported(action)&&duration>=1&&elapsed>=-2&&elapsed<duration;
    }
    /** A server lifecycle barrier cannot cancel a cast created after that barrier. */
    public boolean acceptsClear(long barrier){
        if(!com.atlanticpho.destiny2mod.network.GuardianActionIdentity.valid(barrier))return false;
        long cast=com.atlanticpho.destiny2mod.network.GuardianActionIdentity.cast(barrier);
        clearCast=Math.max(clearCast,cast);stoppedCasts.keySet().removeIf(id->id<=clearCast);
        return cast>=com.atlanticpho.destiny2mod.network.GuardianActionIdentity.cast(acceptedIdentity);
    }

    public boolean accept(int incoming, long incomingStart, int duration, long now, int currentAction) {
        if (!GuardianActionDefinitions.supported(incoming) || duration < 1) return false;
        // Subtraction via double also rejects malicious long overflow without wrapping to a valid age.
        double elapsed = (double) now - incomingStart;
        if (elapsed < -2 || elapsed >= duration) return false;
        if (incoming == com.atlanticpho.destiny2mod.network.GuardianActionPacket.SLIDE
            && incomingStart <= stoppedSlideStart) return false;
        if (incoming == com.atlanticpho.destiny2mod.network.GuardianActionPacket.ROCKET_LIFT
            && incomingStart <= stoppedLiftStart) return false;
        if (incomingStart < start || incomingStart == start && acceptedAtStart.get(incoming)) return false;
        if (incoming == 33 && (currentAction == 36 ||
            stormAttackStart != Long.MIN_VALUE && incomingStart - (double) stormAttackStart < 20)) return false;
        if (incomingStart > start) acceptedAtStart.clear();
        start = incomingStart;
        acceptedAtStart.set(incoming);
        if (incoming == 33) stormAttackStart = incomingStart;
        return true;
    }

    /** Older timestamped stops cannot cancel a replacement. Legacy zero timestamps remain supported. */
    public boolean acceptsStop(long stopStart) {
        if(stopStart == 0)return true;
        if(stopStart < start)return false;
        if(stopStart > start){start=stopStart;acceptedAtStart.clear();}
        return true;
    }

    /** Retire the exact slide even if its start packet has not arrived yet. */
    public boolean acceptsSlideStop(long stopStart, int currentAction, long currentStart) {
        stoppedSlideStart = Math.max(stoppedSlideStart, stopStart);
        return currentAction == com.atlanticpho.destiny2mod.network.GuardianActionPacket.SLIDE
            && currentStart == stopStart;
    }

    /** Retire only the accepted lift, even when landing arrives before its start packet. */
    public boolean acceptsLiftStop(long stopStart, int currentAction, long currentStart) {
        stoppedLiftStart = Math.max(stoppedLiftStart, stopStart);
        return currentAction == com.atlanticpho.destiny2mod.network.GuardianActionPacket.ROCKET_LIFT
            && currentStart == stopStart;
    }
}
