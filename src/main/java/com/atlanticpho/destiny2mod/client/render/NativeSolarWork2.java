package com.atlanticpho.destiny2mod.client.render;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.Objects;

/** Original91D1 local-channel work. Source conversion only; not registered. */
final class NativeSolarWork2 extends NativeSolarSequenceOwner.Callbacks {
    record Definition(int targetIndex28, boolean clearOnForcedStop24) {
        static Definition read(byte[] sourceRecord) {
            if (sourceRecord.length != 112 || (sourceRecord[28] & 255) != 2
                    || (sourceRecord[32] & 255) != 255)
                throw new IllegalArgumentException("Complete owned91D1 with local selectorFF required");
            return new Definition(ByteBuffer.wrap(sourceRecord).order(ByteOrder.LITTLE_ENDIAN).getInt(40),
                    sourceRecord[36] != 0);
        }
    }

    /** Actual ownerF8 row40: float4 at+20, active references at+30. */
    static final class Channel {
        final float[] value;
        int activeReferences;

        Channel(float[] originalValue, int originalActiveReferences) {
            if (originalValue.length != 4) throw new IllegalArgumentException("Original channel float4 required");
            value = originalValue.clone();
            activeReferences = originalActiveReferences;
        }
    }

    interface Inputs {
        /** Actual E01B0 -> DFF00 ->1448EB0 publication for source+200 row38. */
        void activateOriginalSourceChannel(int targetIndex, boolean enabled);
        Channel originalOwnerChannel(int targetIndex);
        /**
         * Original10EF890/443750 for this work's9205 at+30. The progress is
         * input0; subsequent inputs are the actual owner108 imported float4s.
         */
        float[] evaluateOriginal9205(float[] progressInput0);
    }

    private final Definition definition;private final Inputs inputs;
    private NativeSolarWork2(Definition definition,Inputs inputs){
        super(START|END|STOP|TICK);this.definition=Objects.requireNonNull(definition);this.inputs=Objects.requireNonNull(inputs);
    }
    static NativeSolarSequenceOwner.Callbacks callbacks(Definition definition,Inputs inputs){return new NativeSolarWork2(definition,inputs);}
    private boolean active;
    @Override void start08(int i,NativeSolarWorkClock.State s,float elapsed){
        if(active){tick(definition,s,inputs);return;}
        start(definition,s,inputs);active=true;
    }
    @Override void end10(int i,NativeSolarWorkClock.State s){if(active){active=false;finish(definition,inputs);}}
    @Override void stop18(int i,NativeSolarWorkClock.State s){if(active){active=false;forceStop(definition,inputs);}}
    @Override void tick30(int i,NativeSolarWorkClock.State s,float dt){tick(definition,s,inputs);}

    /**1647980: enable the actual consumer, increment reference count, then evaluate. */
    static void start(Definition definition, NativeSolarWorkClock.State clock, Inputs inputs) {
        if (definition.targetIndex28() == -1) return;
        var channel=inputs.originalOwnerChannel(definition.targetIndex28());
        inputs.activateOriginalSourceChannel(definition.targetIndex28(), true);
        channel.activeReferences++;
        try { tick(definition, clock, inputs); }
        catch(RuntimeException|Error failure){
            if(--channel.activeReferences==0)inputs.activateOriginalSourceChannel(definition.targetIndex28(),false);
            throw failure;
        }
    }

    /**1647B20: duration<=0 uses progress0; callbacks precede this frame's clock subtraction. */
    static void tick(Definition definition, NativeSolarWorkClock.State clock, Inputs inputs) {
        if (definition.targetIndex28() == -1) return;
        float progress = 0.0f;
        if (clock.selectedDuration > 0.0f) {
            float remaining = NativeSolarWorkClock.ticksToSeconds(clock.remainingTicks);
            float candidate = 1.0f - remaining / clock.selectedDuration;
            // MAXSS(candidate,0), followed by COMISS(candidate-1,0)/JB.
            candidate = candidate > 0.0f ? candidate : 0.0f;
            progress = candidate - 1.0f < 0.0f ? candidate : 1.0f;
        }
        float[] value = inputs.evaluateOriginal9205(new float[]{progress, progress, progress, progress});
        if (value == null || value.length != 4)
            throw new IllegalArgumentException("Original9205 result must be float4");
        //10EF9BE..10EFA21: one nonfinite lane clears the entire returned vector.
        boolean finite = true;
        for (float lane : value) finite &= Float.isFinite(lane);
        Channel channel = inputs.originalOwnerChannel(definition.targetIndex28());
        for (int lane = 0; lane < 4; lane++) channel.value[lane] = finite ? value[lane] : 0.0f;
        // All three owned definitions have selector20=FF: no D7F60/D58C0 external publication.
    }

    /**1647AA0: decrement only; natural completion retains the final value. */
    static void finish(Definition definition, Inputs inputs) {
        if (definition.targetIndex28() != -1)
            inputs.originalOwnerChannel(definition.targetIndex28()).activeReferences--;
    }

    /**1647740: optional zero precedes the same reference decrement. */
    static void forceStop(Definition definition, Inputs inputs) {
        if (definition.clearOnForcedStop24() && definition.targetIndex28() != -1) {
            Channel channel = inputs.originalOwnerChannel(definition.targetIndex28());
            for (int lane = 0; lane < 4; lane++) channel.value[lane] = 0.0f;
        }
        finish(definition, inputs);
    }

    /**16477D0: seek changes clock first, then applies only running-state transitions. */
    static boolean seek(Definition definition, int sourceFlags, NativeSolarWorkClock.State clock,
                        float seconds, Inputs inputs) {
        int oldState = clock.clockState;
        long oldTicks=clock.remainingTicks;
        var result = NativeSolarWorkClock.seek(sourceFlags, clock.selectedDelay, clock.selectedDuration, seconds);
        clock.remainingTicks = result.remainingTicks();
        clock.clockState = result.state();
        if (oldState == 1 && clock.clockState != 1) forceStop(definition, inputs);
        else if (oldState != 1 && clock.clockState == 1) {
            try { start(definition, clock, inputs); }
            catch(RuntimeException|Error failure){clock.clockState=oldState;clock.remainingTicks=oldTicks;throw failure;}
        }
        return result.pending();
    }
}
