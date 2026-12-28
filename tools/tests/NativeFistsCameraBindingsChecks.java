package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.ability.NativeSolarNamedGraph;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.HexFormat;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Executes the nine original FOV programs to check operand-to-bound routing.
 * Explicit float4 probes test the binding contract, not an MC namespace or renderer. */
public final class NativeFistsCameraBindingsChecks {
    private static final String SOURCE_SHA256="dcefe1ec64382ab34f8321a6258b447c82b8a1bc529f23b400f068f982ca102a";
    private static int checks;
    private static void check(boolean value,String message){checks++;if(!value)throw new AssertionError(message);}
    private static void bits(float value,int expected,String message){
        check(Float.floatToRawIntBits(value)==expected,message+": "+Integer.toHexString(Float.floatToRawIntBits(value)));
    }
    private static float[] vector(float value){return new float[]{value,value,value,value};}
    private static List<NativeSolarNamedGraph.Vec4> constants(JsonObject row){
        var result=new ArrayList<NativeSolarNamedGraph.Vec4>();
        for(var raw:row.getAsJsonArray("constants_bits")){
            var v=raw.getAsJsonArray();check(v.size()==4,"Source constant must remain float4");
            result.add(new NativeSolarNamedGraph.Vec4((int)v.get(0).getAsLong(),(int)v.get(1).getAsLong(),
                (int)v.get(2).getAsLong(),(int)v.get(3).getAsLong()));
        }
        return List.copyOf(result);
    }
    private static float sample(JsonObject row,float elapsed){
        int sequence=Integer.parseUnsignedInt(row.get("sequence").getAsString(),16),work=row.get("work").getAsInt();
        String source=row.get("sequence").getAsString()+"/W"+work;
        var bindings=new ArrayList<Integer>();for(var index:row.getAsJsonArray("source_binding_indices"))bindings.add(index.getAsInt());
        boolean persistent=sequence==0x80C3D844;
        check(bindings.equals(persistent?List.of(7):sequence==0x80C3D862||sequence==0x80C3D860||sequence==0x80C3D876?List.of(0):List.of()),
            source+" retains its original bound-index array, including unused entries");
        var slots=new ArrayList<Integer>();
        // Ask the real evaluator which operands it consumes; do not copy its VM.
        var direct=NativeSolarGraphExpressions.evaluate(HexFormat.of().parseHex(row.get("program").getAsString()),constants(row),slot->{
            slots.add(slot);
            if(slot==0)return vector(elapsed);
            check(slot>0&&slot<=bindings.size(),source+" external input slot has no source_binding_indices entry: "+slot);
            check(persistent&&slot==1&&bindings.get(slot-1)==7,source+" unexpected external input slot: "+slot);
            return vector(3f); // Explicit nonzero bound7 probe; never a missing-input fallback.
        });
        check(slots.equals(persistent?List.of(1):sequence==0x80C3D863||sequence==0x80C3D899?List.of(0):List.of()),
            source+" consumed the wrong original program operands: "+slots);
        var requested=new ArrayList<Integer>();
        float actual=NativeFistsCameraFov.originalProgram(sequence,work,elapsed,bound->{
            requested.add(bound);
            check(bound!=0x735808D8,source+" leaked the channel hash instead of the original bound index");
            check(persistent&&bound==7,source+" unexpected external bound request: "+bound);
            return vector(3f);
        });
        check(requested.equals(persistent?List.of(7):List.of()),source+" external bound requests differ: "+requested);
        check(Float.isFinite(actual),source+" produced an invalid FOV");
        bits(actual,Float.floatToRawIntBits(direct[0]),source+" changed while resolving its actual bound operand");
        return actual;
    }
    public static void main(String[] args)throws Exception {
        byte[] bytes;
        try(var input=NativeFistsCameraFov.class.getResourceAsStream("/data/destiny2mod/native_fists_action_camera_fov.json")){
            if(input==null)throw new AssertionError("Original FOV resource missing from the production classpath");
            bytes=input.readAllBytes();
        }
        check(HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(bytes)).equals(SOURCE_SHA256),
            "Original nine-program resource bytes changed");
        var root=JsonParser.parseString(new String(bytes,StandardCharsets.UTF_8)).getAsJsonObject();
        check(root.get("schema").getAsInt()==1&&root.getAsJsonArray("rows").size()==9,"Original nine-program scope changed");
        var rows=new LinkedHashMap<Integer,JsonObject>();
        for(var raw:root.getAsJsonArray("rows")){
            var row=raw.getAsJsonObject();int sequence=Integer.parseUnsignedInt(row.get("sequence").getAsString(),16);
            check(rows.put(sequence,row)==null,"Duplicate original FOV sequence");
        }
        var works=Map.of(0x80C3D844,57,0x80C3D84D,0,0x80C3D862,0,0x80C3D863,0,0x80C3B92F,0,0x80C3D860,1,
            0x80C3D876,0,0x80C3D899,1,0x80C3D89A,0);
        check(rows.keySet().equals(works.keySet()),"Original FOV sequence set changed");
        for(var entry:rows.entrySet()){
            check(entry.getValue().get("work").getAsInt()==works.get(entry.getKey()),"Original FOV Work changed");
            sample(entry.getValue(),.1f);
        }
        bits(sample(rows.get(0x80C3D84D),.37f),0x00000000,"D84D must preserve the zero/no-override sentinel");
        bits(sample(rows.get(0x80C3D862),.37f),0x42AA0000,"D862 constant must not consume its unused bound0");
        bits(sample(rows.get(0x80C3D860),.37f),0x42AA0000,"Startup constant must not consume its unused bound0");
        bits(sample(rows.get(0x80C3B92F),.37f),0x42B40000,"B92F constant changed");
        bits(sample(rows.get(0x80C3D863),0f),0x42900000,"D863 must consume implicit selected-view time0");
        bits(sample(rows.get(0x80C3D863),.2f),0x42B40000,"D863 must advance using implicit selected-view time");
        bits(sample(rows.get(0x80C3D876),.37f),0x42AA0000,"D876 constant must not consume its unused bound0");
        bits(sample(rows.get(0x80C3D89A),.37f),0x42B40000,"D89A constant changed");
        bits(sample(rows.get(0x80C3D899),0f),0x42900000,"D899 must consume its selected-view time");
        bits(sample(rows.get(0x80C3D899),.2f),0x42B40000,"D899 must advance using its own selected-view time");
        var prepared=NativeFistsActionCamera.prepareDefinitions();
        check(prepared.get("source_requests").equals(9),"Original camera request/track prewarm incomplete");
        check(Boolean.FALSE.equals(prepared.get("Work_started")),"Camera prewarm started a Work");
        System.out.println("PASS NativeFistsCameraBindingsChecks: "+checks+" checks; nine original programs, native bound7, implicit elapsed, unused bound0 and source track prewarm; extra6077_controls_restored=false");
    }
}
