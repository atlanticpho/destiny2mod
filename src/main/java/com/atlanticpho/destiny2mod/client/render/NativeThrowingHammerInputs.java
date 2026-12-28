package com.atlanticpho.destiny2mod.client.render;

import java.util.*;
import java.io.IOException;
import com.atlanticpho.destiny2mod.ability.NativeSolarNamedGraph;

/** Deliberately typed MC policies for three unresolved native leaf producers.
 * Consumers and original expressions are retained; none is called a native
 * reconstructed provider. No generic missing-channel zero provider exists. */
final class NativeThrowingHammerInputs {
    enum Intensity { UNMODIFIED }
    enum MarkerGate { REMAIN_WHILE_AVAILABLE }
    enum TerminalOffset { NORMALIZED_BURST_AGE }
    enum ModelHeat { REST_AGE_NORMALIZED }
    record Policy(Intensity intensity,MarkerGate marker,TerminalOffset terminal,ModelHeat heat){Policy{Objects.requireNonNull(intensity);Objects.requireNonNull(marker);Objects.requireNonNull(terminal);Objects.requireNonNull(heat);}}
    private static float intensity;
    static void install(NativeSolarSourceAssets assets)throws IOException{
        var source=assets.parameter("throwing_hammer_policy").getAsJsonObject("graph_intensity");var intensityCode=HexFormat.of().parseHex(source.get("bytecode").getAsString());
        var result=new ArrayList<NativeSolarNamedGraph.Vec4>();for(var item:source.getAsJsonArray("constant_bits")){var a=item.getAsJsonArray();result.add(new NativeSolarNamedGraph.Vec4(hex(a.get(0).getAsString()),hex(a.get(1).getAsString()),hex(a.get(2).getAsString()),hex(a.get(3).getAsString())));}
        intensity=NativeSolarGraphExpressions.evaluate(intensityCode,result,i->{if(i!=0)throw new IllegalArgumentException("Unselected Hammer graph input");return new float[4];})[0];
    }
    static Map<Integer,Float> values(NativeThrowingHammerPresentation.Phase phase){
        var cast=phase.cast;var result=new LinkedHashMap<Integer,Float>();Objects.requireNonNull(cast.policy);
        switch(phase.sequence){
            case 0x80C34281,0x80C34286 -> {
                // Actual MC contact accumulator; native actor classifier has
                // no identical MC category and is not inferred from a name.
                boolean contact=cast.contact!=null&&cast.simulationTime>=cast.contact.serverTick()/20.;
                result.put(0xB785655A,contact&&cast.contact.entityContact()?1f:0f);
                float d216=switch(cast.policy.intensity()){case UNMODIFIED->0;};
                result.put(0xD2163A00,d216);result.put(0x790D7C72,intensity);
                result.put(0x4474A41E,switch(cast.policy.heat()){case REST_AGE_NORMALIZED->cast.contact==null?0:(float)Math.clamp((cast.simulationTime-cast.contact.serverTick()/20.)/10,0,1);});
            }
            case 0x80D91881 -> {
                result.put(0x6A1C27EE,switch(cast.policy.marker()){case REMAIN_WHILE_AVAILABLE->0f;});
                // Source414428AF is an inherited scalar, MC marker alpha1 is
                // explicit. Parent producer correspondence remains unknown.
                result.put(0x414428AF,1f);
            }
            case 0x80C34299 -> result.put(0x43A361CE,switch(cast.policy.terminal()){case NORMALIZED_BURST_AGE->(float)Math.clamp((cast.simulationTime-phase.born)/.5,0,1);});
            default -> { }
        }
        return result;
    }
    static void workStarted(NativeThrowingHammerPresentation.Phase phase,NativeThermiteSourceTimeline.Work work,NativeSolarWorkClock.State clock){
        switch(work.kind()){
            // Original selected child and terminal damage/end are published
            // by the server's one actual contact timeline. Client callbacks
            // cannot create duplicates or apply health damage.
            case 0,3,6,16,29,30,38 -> { }
            // C3429C selected schema8375/Work40; the source contract pins
            // its original file and offset3436. Its receiver is unresolved;
            // the MC scene does not supply that interface or fabricate VFX.
            case 40 -> { }
            default -> throw new IllegalStateException("Unselected Hammer Work kind "+work.kind());
        }
    }
    private static int hex(String text){return Integer.parseUnsignedInt(text,16);}
    private NativeThrowingHammerInputs(){}
}
