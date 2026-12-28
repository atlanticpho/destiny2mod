package com.atlanticpho.destiny2mod.client.render;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import net.minecraft.world.entity.LivingEntity;

/** Work65 calls the actual player's original two-entry named input-context
 * tag storage. MC's existing accepted input/gameplay authority remains active;
 * the native remapping/navigation engine is not recreated here. */
final class NativeFistsControlTagWork65 {
    static final int SEQUENCE=0x80C3D844,WORK=59,SOURCE_OFFSET=59636,ORIGINAL_NAME=0xD337E570;
    static final class Unit {
        private final LivingEntity owner;
        private final long actualAllocation,rawPaid;
        private final NativeSolarWorkClock.State clock;
        private NativeFistsControlTagStorage.State storage;

        private int starts,ends,stops;
        Unit(int sequence,NativeThermiteSourceTimeline.Work original,NativeSolarWorkClock.State actualClock,
                LivingEntity actualOwner,long allocation,long paid){
            if(sequence!=SEQUENCE||original.kind()!=65||original.index()!=WORK
                    ||original.source().get("offset").getAsInt()!=SOURCE_OFFSET
                    ||!original.source().get("flags").getAsString().equals("00000008"))
                throw new IllegalArgumentException("Actual original D844 Work59 indefinite input tag required");
            owner=Objects.requireNonNull(actualOwner);actualAllocation=allocation;rawPaid=paid;clock=Objects.requireNonNull(actualClock);
        }
        NativeSolarSequenceOwner.Callbacks callbacks(){
            return new NativeSolarSequenceOwner.Callbacks(null,(i,s,t)->{
                identity(i,s);starts++;change(true,"START",t);
            },(i,s)->{identity(i,s);ends++;change(false,"END",null);},
            (i,s)->{identity(i,s);stops++;change(false,"STOP",null);},null,null);
        }
        private void identity(int work,NativeSolarWorkClock.State state){if(work!=WORK||state!=clock)throw new IllegalArgumentException("Crossed actual Work65 callback");}
        private void change(boolean enabled,String operation,Float elapsed){
            // One actual native player controller is shared by its genuine
            // simultaneous source requests, not copied per paid/phase.
            if(storage==null)storage=NativeFistsControlTagStorage.forActualPlayer(owner);
            storage.actualChange(ORIGINAL_NAME,enabled);

        }
        Map<String,Object> snapshot(){
            var row=new LinkedHashMap<String,Object>();row.put("source_sequence","80C3D844");row.put("source_work",WORK);row.put("source_offset",SOURCE_OFFSET);
            row.put("original_name","D337E570");row.put("actual_start_callbacks",starts);row.put("actual_end_callbacks",ends);row.put("actual_stop_callbacks",stops);
            row.put("actual_input_tag_storage",storage==null?Map.of("no_actual_callback_yet",true):storage.snapshot());
            row.put("source_clock",Map.of("selected_duration",clock.selectedDuration,"remaining_source_ticks",clock.remainingTicks,"state",clock.clockState));
            row.put("native_named_tag_counter_semantics",true);row.put("native_remapping_navigation_engine_recreated",false);
            row.put("MC_input_gameplay_authority","existing accepted FistsAbilities and GuardianActionClient action rules");return Map.copyOf(row);
        }
    }
    private NativeFistsControlTagWork65(){}
}
