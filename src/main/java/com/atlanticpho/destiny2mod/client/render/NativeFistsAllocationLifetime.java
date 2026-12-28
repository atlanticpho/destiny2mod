package com.atlanticpho.destiny2mod.client.render;

import com.google.gson.JsonObject;
import java.util.ArrayList;
import java.util.HexFormat;
import java.util.Map;
import java.util.Objects;

/** One actual B11F timer. Current824FF0/824F30 use float673200 and unsigned
 * counters; a negative duration with source90=1 disables the timer. */
final class NativeFistsAllocationLifetime {
    private static final java.util.HexFormat HEX=java.util.HexFormat.of().withUpperCase();
    static final class Definition {
        final byte[] code;final java.util.List<com.atlanticpho.destiny2mod.ability.NativeSolarNamedGraph.Vec4> constants;
        final String[] bindings;final int flag,offset;
        Definition(JsonObject source){
            var curve=source.getAsJsonObject("source_curve");code=HexFormat.of().parseHex(curve.get("bytecode").getAsString());
            var rows=new ArrayList<com.atlanticpho.destiny2mod.ability.NativeSolarNamedGraph.Vec4>();
            for(var raw:curve.getAsJsonArray("constants_bits")){var row=raw.getAsJsonArray();float[] v=new float[4];for(int i=0;i<4;i++)v[i]=Float.intBitsToFloat((int)row.get(i).getAsLong());rows.add(NativeSolarGraphExpressions.raw(v));}
            constants=java.util.List.copyOf(rows);var inputs=curve.getAsJsonArray("bindings");bindings=new String[inputs.size()];
            for(int i=0;i<bindings.length;i++){
                var raw=java.nio.ByteBuffer.wrap(HexFormat.of().parseHex(inputs.get(i).getAsJsonObject().get("raw40").getAsString())).order(java.nio.ByteOrder.LITTLE_ENDIAN);
                bindings[i]=HEX.toHexDigits(raw.getInt(32));
            }
            flag=source.get("source_flag90").getAsInt();offset=source.get("source_definition_offset").getAsInt();
        }
        float duration(java.util.function.Function<String,float[]> inputs){
            float[] value=NativeSolarGraphExpressions.evaluate(code,constants,index->{
                if(index<=0||index>bindings.length)throw new IllegalArgumentException("Unbound actual original child lifetime input "+index);
                return inputs.apply(bindings[index-1]);
            });
            boolean finite=true;for(float v:value)finite&=Float.isFinite(v);if(!finite)value=new float[4];
            return value[0];
        }
    }
    private final Definition original;
    private final double actualBirthOrdinal;
    private boolean initialized,enabled,expired;
    private long remaining,previousElapsed;
    private float authoredDuration;
    NativeFistsAllocationLifetime(JsonObject source,double actualAllocationBirthOrdinal){this(new Definition(source),actualAllocationBirthOrdinal);}
    NativeFistsAllocationLifetime(Definition source,double actualAllocationBirthOrdinal){original=Objects.requireNonNull(source);actualBirthOrdinal=actualAllocationBirthOrdinal;}
    void frame(NativeFistsVisualChannels.Context context,double actualOrdinal){
        if(!initialized){
            authoredDuration=original.duration(context::value);enabled=authoredDuration>0f;
            remaining=enabled?toCounter(authoredDuration):0;
            expired=!enabled&&original.flag==0;
            initialized=true;
        }
        long elapsed=toCounter((float)Math.max(0,(actualOrdinal-actualBirthOrdinal)/20.0));
        if(Long.compareUnsigned(elapsed,previousElapsed)<0)throw new IllegalStateException("Actual child clock regressed");
        long delta=elapsed-previousElapsed;previousElapsed=elapsed;
        if(enabled&&!expired){long consumed=Long.compareUnsigned(delta,remaining)<0?delta:remaining;remaining-=consumed;if(remaining==0)expired=true;}
    }
    float[] remaining(NativeFistsVisualChannels.Context context,double actualOrdinal){frame(context,actualOrdinal);float seconds=fromCounter(remaining);return new float[]{seconds,seconds,seconds,seconds};}
    boolean expired(){return initialized&&expired;}
    Map<String,Object> snapshot(){return Map.of("original_definition_offset",original.offset,"actual_birth_MC_ordinal",actualBirthOrdinal,"initialized",initialized,"original_duration",authoredDuration,"timer_enabled",enabled,"remaining_unsigned_counter",Long.toUnsignedString(remaining),"remaining_source_seconds",fromCounter(remaining),"source_flag90",original.flag,"expired",expired);}
    static long toCounter(float seconds){float value=(seconds>0f?seconds:0f)*673200f;float split=0x1.0p63f;return value<split?(long)value:((long)(value-split))^Long.MIN_VALUE;}
    static float fromCounter(long value){float converted=value>=0?(float)value:(float)((value>>>1)|(value&1))*2f;return converted/673200f;}
}
