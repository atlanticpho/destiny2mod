package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.ability.NativeSolarNamedGraph;
import java.io.*;
import java.util.*;

/** Individually admitted inputs. The flight19 constructor/reset baseline has
 * an actual native reader; receiver templates and the cast19 parent remain
 * separate. MC does not deliver the conditional46CF/479 parameter event. */
final class NativeHunterSolarKnifeInputs {
    private final Map<Long,NativeSolarNamedGraph.Vec4> TEMPLATES=new HashMap<>();
    private final Map<Integer,Float> FLIGHT19=new HashMap<>();
    NativeHunterSolarKnifeInputs(com.google.gson.JsonObject contract){
            for(var v:contract.getAsJsonArray("named_resource_templates")){
                var row=v.getAsJsonObject();int graph=hex(row.get("graph").getAsString()),name=hex(row.get("key").getAsString());String policy=row.get("mc_policy").getAsString();
                if(name==0xD3583E54&&!policy.equals("MC_NO_RESPONSE_RETAIN_RESOURCE_TEMPLATE_POLICY")||name==0x790D7C72&&!policy.equals("MC_UNMODIFIED_PARENT_TEMPLATE_POLICY")||name!=0xD3583E54&&name!=0x790D7C72)throw new IllegalStateException("Unadmitted Hunter named-input template policy");
                if(TEMPLATES.put(key(graph,name),bits(row.getAsJsonArray("initial_bits")))!=null)throw new IllegalStateException("Ambiguous selected source named input");
            }
            for(var v:contract.getAsJsonArray("flight_19_constructor_baselines")){
                var row=v.getAsJsonObject();int graph=hex(row.get("graph").getAsString());
                String provider=graph==0x80C33F4A?"80C37821":graph==0x80C3DCFE?"80C34E2A":"";
                if(!row.get("key").getAsString().equals("19C4F9C0")||!row.get("provider").getAsString().equals(provider)
                    ||!row.get("native_owner").getAsString().equals("8080875C")||row.get("native_selector").getAsInt()!=1
                    ||!row.get("native_constructor").getAsString().equals("01649C30")||!row.get("native_getter").getAsString().equals("016CADA0")
                    ||row.get("initial_value_offset").getAsInt()!=0x4B0||!row.get("mc_policy").getAsString().equals("MC_SOURCE_CONSTRUCTOR_RESET_BASELINE_WITHOUT_CONDITIONAL_EVENT"))throw new IllegalStateException("Unadmitted actual Hunter flight19 reader/baseline policy");
                var value=bits(row.getAsJsonArray("initial_bits"));
            if(value.xBits()!=value.yBits()||value.xBits()!=value.zBits()||value.xBits()!=value.wBits())throw new IllegalStateException("This scalar bound requires its actual source broadcast baseline");
            if(FLIGHT19.put(graph,Float.intBitsToFloat(value.xBits()))!=null)throw new IllegalStateException("Ambiguous actual Hunter flight19 provider");
            }
            if(contract.getAsJsonObject("flight_19_conditional_event").get("MC_delivers_conditional_event").getAsBoolean())throw new IllegalStateException("The MC bridge has no source46CF/479 event producer");
            if(FLIGHT19.size()!=2)throw new IllegalStateException("Both selected Hunter flight19 providers are required");
    }
    float flightBaseline(NativeHunterSolarKnifePresentation.Phase phase){
        if(phase.scope!=1)throw new IllegalArgumentException("Own flight19 baseline cannot replace the unknown cast parent");
        return FLIGHT19.get(phase.cast.profile.trick()?0x80C3DCFE:0x80C33F4A);
    }
    void append(NativeHunterSolarKnifePresentation.Phase phase,List<NativeSolarObjectChannels.Row> rows){
        if(phase.scope!=1)return;
        int graph=phase.cast.profile.trick()?0x80C3DCFE:0x80C33F4A;rows.add(new NativeSolarObjectChannels.Row(0xD3583E54,Objects.requireNonNull(TEMPLATES.get(key(graph,0xD3583E54)),"Missing individually selected source receiver template")));if(phase.cast.profile.trick())rows.add(new NativeSolarObjectChannels.Row(0x790D7C72,Objects.requireNonNull(TEMPLATES.get(key(graph,0x790D7C72)),"Missing selected Trick original parent template policy")));
    }
    private static NativeSolarNamedGraph.Vec4 bits(com.google.gson.JsonArray row){
        if(row.size()!=4)throw new IllegalStateException("Source resource float4 bits required");
        return new NativeSolarNamedGraph.Vec4((int)row.get(0).getAsLong(),(int)row.get(1).getAsLong(),(int)row.get(2).getAsLong(),(int)row.get(3).getAsLong());
    }
    private static int hex(String v){return Integer.parseUnsignedInt(v,16);}
    private static long key(int graph,int name){return Integer.toUnsignedLong(graph)<<32|Integer.toUnsignedLong(name);}
    float[] receiver(int graph){
        var value=TEMPLATES.get(key(graph,0xD3583E54));
        return new float[]{Float.intBitsToFloat(value.xBits()),Float.intBitsToFloat(value.yBits()),Float.intBitsToFloat(value.zBits()),Float.intBitsToFloat(value.wBits())};
    }
}
