package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.ability.NativeSolarGrenadePhaseClock;
import com.atlanticpho.destiny2mod.client.NativeSkillClientClock;
import java.util.Map;
import net.minecraft.client.Minecraft;

/** Current245114 CPU VM51 reads host0/1 from190D290->1904FB0.
 * Their normal clock-present values are global source-clock seconds modulo
 * 28800, independent of this cast/Work/active state. MC's monotonic world
 * ordinal and its epoch/presence are explicit adapters, not native session data.
 */
final class NativeFistsSourceHostScalars {
    private static final float PERIOD_SECONDS=28800.0f;
    private static final long PERIOD_TICKS=NativeSolarGrenadePhaseClock.toSourceTicks(PERIOD_SECONDS);
    record Sample(double actualMcOrdinal,long bridgedSourceTicks,float host0,float host1) {
        Map<Integer,Float> scalars(){return Map.of(0,host0,1,host1);}
    }
    /** Exact normal clock-present branch. The unsigned native DIV remainder
     * is below28800s; its conversion uses the original673200 clock rate. */
    static float originalClockPresent(long actualClockTicks){
        long remainder=Long.remainderUnsigned(actualClockTicks,PERIOD_TICKS);
        return (float)remainder/NativeSolarGrenadePhaseClock.SOURCE_UNITS_TO_TICKS;
    }
    /** Current1904FB0 writes the second unsigned clock remainder to+20;
     * current5AB220 copies that value to actual Frame extern1 float3. */
    static float originalFrameFloat3(long actualClockTicks){
        long period=NativeSolarGrenadePhaseClock.toSourceTicks(420.0f);
        long remainder=Long.remainderUnsigned(actualClockTicks,period);
        return (float)remainder/NativeSolarGrenadePhaseClock.SOURCE_UNITS_TO_TICKS;
    }
    static Sample mcWorld(float actualPartialTick){
        if(Minecraft.getInstance().level==null)throw new IllegalStateException("Actual MC world clock required");
        double ordinal=NativeSkillClientClock.eventOrdinal(actualPartialTick);
        if(!Double.isFinite(ordinal)||ordinal<0)throw new IllegalStateException("Actual monotonic MC ordinal required");
        // MC ticks -> current source-clock ticks. This bridge is shared across
        // casts and freeze-preserving under MC pause; no cast-age zero/reset.
        long ticks=(long)(ordinal*(NativeSolarGrenadePhaseClock.SOURCE_UNITS_TO_TICKS/20.0));
        float normal=originalClockPresent(ticks);
        return new Sample(ordinal,ticks,normal,normal);
    }
    private NativeFistsSourceHostScalars(){}
}
