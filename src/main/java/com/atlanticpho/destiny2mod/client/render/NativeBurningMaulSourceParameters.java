package com.atlanticpho.destiny2mod.client.render;
import com.atlanticpho.destiny2mod.ability.NativeSolarNamedGraph;
import com.google.gson.JsonObject;
import java.io.IOException;
import java.nio.*;
import java.util.*;
/** Exact own C3B374/W2 kind3 writer. No875C constructor value is published,
 * and no5F6317D5 peer/held alias is inferred from this root-local write. */
final class NativeBurningMaulSourceParameters {
 private static final List<NativeSolarObjectChannels.Row> WRITTEN=List.of(
        new NativeSolarObjectChannels.Row(0x4F66E0DD,NativeSolarNamedGraph.Vec4.broadcastBits(0)));
    static final class State {
  private boolean bound,written;private long writes,lastSourceClock;
        void start(NativeThermiteSourceTimeline.Work work){bound=true;}
        void tick(NativeThermiteSourceTimeline.Work work,long actualSourceClock){
            if(!bound)throw new IllegalStateException("Maul Work3 must bind the actual root provider before tick");
            written=true;writes++;lastSourceClock=actualSourceClock;
        }
        void end(NativeThermiteSourceTimeline.Work work){bound=false;}
        List<NativeSolarObjectChannels.Row> rows(){return written?WRITTEN:List.of();}
        Map<String,Object> diagnostic(){return Map.of("source_work",2,"target","4F66E0DD","actual_tick_writes",writes,"last_source_clock",lastSourceClock,"available",written,"bound",bound,"held_5F_alias_provided",false);}
 }
 private NativeBurningMaulSourceParameters(){}
}
