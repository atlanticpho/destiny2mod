package com.atlanticpho.destiny2mod.client.render;

import java.util.*;

/** Each unresolved parent input has an explicit, separate MC caller policy.
 * This does not recover its original producer or turn unknown into absence. */
final class NativeProximityKnifeInputs {
    enum Unmodified19Policy { MC_UNMODIFIED_ZERO }
    enum TargetWeightPolicy { MC_ACCEPTED_RESPONSE_ACTIVE_ONE }
    enum TargetRelationPolicy { MC_VIEWER_OWNER_RELATION }
    enum AudioGatePolicy { MC_AUDIO_UNAVAILABLE_ZERO }
    static Map<Integer,Float> values(NativeProximityKnifePresentation.Phase phase){
        var values=new LinkedHashMap<Integer,Float>();
        // Parent19 controls authored trail colour/size and the cast audio gate.
        // Its live875C producer is unknown; this value is a named MC base policy.
        values.put(0x19C4F9C0,switch(Unmodified19Policy.MC_UNMODIFIED_ZERO){case MC_UNMODIFIED_ZERO->0f;});
        if(phase.scope==3){
            values.put(0x9EAFCBCF,switch(TargetRelationPolicy.MC_VIEWER_OWNER_RELATION){case MC_VIEWER_OWNER_RELATION->phase.cast.relationship();});
            values.put(0x23F78DB7,switch(TargetWeightPolicy.MC_ACCEPTED_RESPONSE_ACTIVE_ONE){case MC_ACCEPTED_RESPONSE_ACTIVE_ONE->1f;});
            values.put(0x8A4DE2D7,switch(AudioGatePolicy.MC_AUDIO_UNAVAILABLE_ZERO){case MC_AUDIO_UNAVAILABLE_ZERO->0f;});
            //MC_TARGET_RESPONSE_REMAINING_SECONDS bridges the actual bounded
            //MC response lifetime. Native B80960 reads timerA0, not the source
            //expression -1; native start/message-writer timing remains unknown.
            values.put(0x414428AF,(float)Math.max(0,NativeProximityKnifePresentation.MC_TARGET_RESPONSE_WINDOW_SECONDS-(phase.cast.simulationTime-phase.born)));
            //D358 is a receiver, separate from the inherited parent imports.
            //No response message is synthesized by the MC bridge.
        }
        return values;
    }
    private NativeProximityKnifeInputs(){}
}
