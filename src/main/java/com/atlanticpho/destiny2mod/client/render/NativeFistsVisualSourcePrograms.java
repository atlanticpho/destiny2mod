package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.ability.NativeSolarFloatMath;
import com.google.gson.JsonObject;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HexFormat;
import java.util.IdentityHashMap;
import java.util.Map;
import java.util.Objects;

/** Actual current Object bytecode over actual context dependencies. Each
 * channel keeps its own history and uses its source interpolation parameters.
 * This helper does not fabricate an absent source leaf or its publisher. */
final class NativeFistsVisualSourcePrograms implements NativeFistsVisualChannels.OriginalExpression {
    @FunctionalInterface interface FrameDelta {
        /** The actual source owner's frame delta in seconds, never world age. */
        float seconds(NativeFistsVisualChannels.Context actualContext);
    }
    private static final float EPSILON=Float.intBitsToFloat(0x38D1B717);
    private static final class State {float[] value,velocity;long frame=Long.MIN_VALUE;State(float[] value,float[] velocity){this.value=value;this.velocity=velocity;}}
    private final NativeSolarFloatMath math;
    private final FrameDelta delta;
    private final Map<NativeFistsVisualChannels.Context,Map<String,State>> states=new IdentityHashMap<>();
    NativeFistsVisualSourcePrograms(NativeSolarFloatMath actualSourceMath,FrameDelta actualSourceFrameDelta){math=Objects.requireNonNull(actualSourceMath);delta=Objects.requireNonNull(actualSourceFrameDelta);}
    void retireActualContext(NativeFistsVisualChannels.Context actualContext){states.remove(actualContext);}
    /** Immutable executable channel data, built by the source graph loader. */
    static final class Program {
        private final JsonObject original;
        final byte[] code;
        final java.util.List<com.atlanticpho.destiny2mod.ability.NativeSolarNamedGraph.Vec4> constants;
        final java.util.List<String> inputs;
        final String key;
        final int mode;
        final float[] parameters,initial,velocity;
        final boolean resetOpposing;
        Program(JsonObject channel){
            original=channel;
            code=HexFormat.of().parseHex(channel.get("bytecode").getAsString());
            var rows=new ArrayList<com.atlanticpho.destiny2mod.ability.NativeSolarNamedGraph.Vec4>();
            for(var raw:channel.getAsJsonArray("constants")){
                var c=raw.getAsJsonArray();if(c.size()!=4)throw new IllegalArgumentException("Original float4 constant required");
                rows.add(new com.atlanticpho.destiny2mod.ability.NativeSolarNamedGraph.Vec4(
                        Float.floatToRawIntBits(c.get(0).getAsFloat()),Float.floatToRawIntBits(c.get(1).getAsFloat()),
                        Float.floatToRawIntBits(c.get(2).getAsFloat()),Float.floatToRawIntBits(c.get(3).getAsFloat())));
            }
            constants=java.util.List.copyOf(rows);var names=new ArrayList<String>();
            for(var raw:channel.getAsJsonArray("inputs"))names.add(raw.getAsString());inputs=java.util.List.copyOf(names);
            var interpolation=channel.getAsJsonObject("interpolation");
            mode=interpolation==null?-1:interpolation.get("mode").getAsInt();
            key=mode==-1?null:channel.get("hash").getAsString();
            if(mode==-1){parameters=initial=velocity=null;resetOpposing=false;}
            else {
                var spec=interpolation.getAsJsonObject("spec");
                parameters=mode==4?pair(spec,"accelerations"):mode==2?pair(spec,"rates"):mode==7?pair(spec,"half_lives"):null;
                resetOpposing=mode==4&&spec.get("reset_opposing_velocity").getAsBoolean();
                initial=bits(channel,"runtime_initial_bits");velocity=values(interpolation,"initial");
            }
        }
        JsonObject sourceCopy(){return original.deepCopy();}
    }
    /** Standalone source probes may provide a different channel on each call. */
    @Override public float[] evaluate(NativeFistsVisualChannels.Context actual,JsonObject channel,Map<String,float[]> dependencies){
        return evaluate(actual,new Program(channel),dependencies);
    }
    @Override public float[] evaluate(NativeFistsVisualChannels.Context actual,Program program,Map<String,float[]> actualDependencies){
        float[] target=NativeSolarGraphExpressions.evaluate(program.code,program.constants,index->{
            if(index<0||index>=program.inputs.size())throw new IllegalArgumentException("Original graph input index");
            return Objects.requireNonNull(actualDependencies.get(program.inputs.get(index)),"Missing actual original graph dependency");
        });
        // The original computed-stage invalid-vector branch is independent of
        // missing providers, which already throw before bytecode evaluation.
        boolean finite=true;for(float f:target)finite&=Float.isFinite(f);if(!finite)target=new float[4];
        if(program.mode==-1){for(int i=0;i<4;i++)target[i]=min(max(target[i],-1.0e9f),1.0e9f);return target;}
        int mode=program.mode;float[] parameters=program.parameters;
        if(program.resetOpposing)throw new IllegalArgumentException("Unclosed opposing-velocity reset branch");
        if(parameters==null)throw new IllegalArgumentException("Unclosed current Fists interpolator mode");
        var byKey=states.computeIfAbsent(actual,k->new HashMap<>());var state=byKey.get(program.key);
        boolean first=state==null;
        if(first){state=new State(program.initial.clone(),program.velocity.clone());byKey.put(program.key,state);}
        if(state.frame==actual.actualFrame())return state.value.clone();
        float dt=first?0f:delta.seconds(actual);if(!Float.isFinite(dt)||dt<0f)throw new IllegalArgumentException("Actual nonnegative original frame delta required");
        if(mode==4)stepMode4(state,target,dt,parameters[0],parameters[1]);
        else if(mode==2)stepMode2(state,target,dt,parameters[0],parameters[1]);
        else stepMode7(state,target,dt,parameters[0],parameters[1]);
        state.frame=actual.actualFrame();return state.value.clone();
    }
    /** CurrentD09620 case4 ->14451C0 ->9AFEA0. Preserve SQRTPS through the
     * existing source math bridge, IEEE float steps and original SSE min/max. */
    private void stepMode4(State state,float[] target,float dt,float rise,float fall){
        float[] selected=new float[4];boolean zero=true;
        for(int i=0;i<4;i++){selected[i]=target[i]>state.value[i]?rise:fall;zero&=max(0f-selected[i],selected[i])<=EPSILON;}
        if(zero){state.value=target.clone();state.velocity=new float[4];return;}
        if(!(EPSILON<dt))return;
        float inverseDt=1f/dt;
        for(int i=0;i<4;i++){
            float before=state.value[i],v=state.velocity[i],difference=target[i]-before,a=selected[i];
            if(v*difference<0f)a=max(rise,fall);
            float twice=2f*a,magnitude=max(0f-difference,difference);
            float desired=math.squareRoot(magnitude*twice);if(!(0f<=difference))desired=0f-desired;
            float wanted=(desired-v)*inverseDt;
            float acceleration=min(max(wanted,0f-a),a);
            float nextVelocity=min(max(dt*acceleration+v,-Float.MAX_VALUE),Float.MAX_VALUE);
            float next=min(max(((0.5f*acceleration)*dt+nextVelocity)*dt+before,-Float.MAX_VALUE),Float.MAX_VALUE);
            boolean done=max(0f-wanted,wanted)<=twice&&(target[i]-next)*difference<=EPSILON;
            state.value[i]=done?target[i]:next;state.velocity[i]=done?0f:nextVelocity;
        }
    }
    /** CurrentD097CC ->9AA510: previous + clamp(target-previous,
     * -dt*selectedRate, dt*selectedRate), preserving the SSE order. */
    private static void stepMode2(State state,float[] target,float dt,float rise,float fall){
        for(int i=0;i<4;i++){
            float before=state.value[i],difference=target[i]-before;
            float rate=difference>0f?rise:fall,maximum=dt*rate;
            state.value[i]=min(max(difference,0f-maximum),maximum)+before;
        }
    }
    /** CurrentD09620 case7 atD09A24: two source half-lives, native expf,
     * strict target>previous lane selection, then float4-wide epsilon snap.
     * The response coefficients are serialized editor values; the actual
     * current runtime reads the cached half-lives at+20h/+24h. */
    private void stepMode7(State state,float[] target,float dt,float riseHalfLife,float fallHalfLife){
        float scaledDt=dt*Float.intBitsToFloat(0xBF317218);
        float rise=riseHalfLife>0f?1f-math.exponential(scaledDt/riseHalfLife):1f;
        float fall=fallHalfLife>0f?1f-math.exponential(scaledDt/fallHalfLife):1f;
        boolean active=false;
        for(int i=0;i<4;i++){
            float difference=target[i]-state.value[i];
            float alpha=difference>0f?rise:fall;
            float next=alpha*difference+state.value[i];
            state.value[i]=next;
            float remaining=target[i]==next?0f:target[i]-next;
            active|=!(max(0f-remaining,remaining)<=EPSILON);
        }
        if(!active)state.value=target.clone();
    }
    private static float[] values(JsonObject source,String name){var a=source.getAsJsonArray(name);if(a==null||a.size()!=4)throw new IllegalArgumentException("Complete original float4 "+name+" required");float[] v=new float[4];for(int i=0;i<4;i++)v[i]=a.get(i).getAsFloat();return v;}
    private static float[] pair(JsonObject source,String name){var a=source.getAsJsonArray(name);if(a==null||a.size()!=2)throw new IllegalArgumentException("Original rise/fall pair required: "+name);return new float[]{a.get(0).getAsFloat(),a.get(1).getAsFloat()};}
    private static float[] bits(JsonObject source,String name){var a=source.getAsJsonArray(name);if(a==null||a.size()!=4)throw new IllegalArgumentException("Complete original state bits required");float[] v=new float[4];for(int i=0;i<4;i++)v[i]=Float.intBitsToFloat((int)Long.parseUnsignedLong(a.get(i).getAsString(),16));return v;}
    private static float min(float a,float b){return a<b?a:b;}
    private static float max(float a,float b){return a>b?a:b;}
}
