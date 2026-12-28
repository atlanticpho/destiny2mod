package com.atlanticpho.destiny2mod.client.render;
import com.google.gson.JsonObject;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.*;
import com.atlanticpho.destiny2mod.ability.NativeSolarNamedGraph;
/** Original nine action definitions plus three pinned model-linked Work16s.
 * Reading source data does not create actors or establish native authority. */
final class NativeFistsActionWork16Sources {
    private static final List<NativeSolarWork16.Definition> ORIGINAL=List.of(
        new NativeSolarWork16.Definition(0x80C3D844,29,36352,0,new NativeSolarWork16.Reference(0xFFFFFFFF,0,0xA23C2D4616C90000L),1,new float[]{Float.intBitsToFloat(0x00000000),Float.intBitsToFloat(0x00000000),Float.intBitsToFloat(0x00000000),Float.intBitsToFloat(0x00000000)},new float[]{Float.intBitsToFloat(0x00000000),Float.intBitsToFloat(0x00000000),Float.intBitsToFloat(0x00000000),Float.intBitsToFloat(0x3F800000)},Float.intBitsToFloat(0x00000000),Float.intBitsToFloat(0x00000000),Float.intBitsToFloat(0x3F800000),Float.intBitsToFloat(0x3F800000),null,List.of(),false),
        new NativeSolarWork16.Definition(0x80C3D84D,30,27744,0,new NativeSolarWork16.Reference(0xFFFFFFFF,0,0x4DC229D815970000L),6,new float[]{Float.intBitsToFloat(0x00000000),Float.intBitsToFloat(0x00000000),Float.intBitsToFloat(0x00000000),Float.intBitsToFloat(0x00000000)},new float[]{Float.intBitsToFloat(0x00000000),Float.intBitsToFloat(0x00000000),Float.intBitsToFloat(0x00000000),Float.intBitsToFloat(0x3F800000)},Float.intBitsToFloat(0x00000000),Float.intBitsToFloat(0x00000000),Float.intBitsToFloat(0x3F800000),Float.intBitsToFloat(0x3F800000),null,List.of(),false),
        new NativeSolarWork16.Definition(0x80C3D862,6,14000,2,new NativeSolarWork16.Reference(0xFFFFFFFF,0,0x906A260813560000L),1,new float[]{Float.intBitsToFloat(0x00000000),Float.intBitsToFloat(0x00000000),Float.intBitsToFloat(0x00000000),Float.intBitsToFloat(0x00000000)},new float[]{Float.intBitsToFloat(0x00000000),Float.intBitsToFloat(0x00000000),Float.intBitsToFloat(0x00000000),Float.intBitsToFloat(0x3F800000)},Float.intBitsToFloat(0x00000000),Float.intBitsToFloat(0x00000000),Float.intBitsToFloat(0x3F800000),Float.intBitsToFloat(0x3F800000),null,List.of(new NativeSolarWork16.CreationInput(0x27682C62,-1,14304,new NativeSolarNamedGraph.Vec4(0x00000000,0x00000000,0x00000000,0x00000000)),new NativeSolarWork16.CreationInput(0xB3D19BED,-1,14376,new NativeSolarNamedGraph.Vec4(0x00000000,0x00000000,0x00000000,0x00000000)),new NativeSolarWork16.CreationInput(0xA4FD57A7,6,14448),new NativeSolarWork16.CreationInput(0xC1723B76,7,14520),new NativeSolarWork16.CreationInput(0x3C90754D,8,14592),new NativeSolarWork16.CreationInput(0x3BBA9E35,9,14664)),false),
        new NativeSolarWork16.Definition(0x80C3B92F,5,10400,2,new NativeSolarWork16.Reference(0xFFFFFFFF,0,0x906A260813560000L),1,new float[]{Float.intBitsToFloat(0x00000000),Float.intBitsToFloat(0x00000000),Float.intBitsToFloat(0x00000000),Float.intBitsToFloat(0x00000000)},new float[]{Float.intBitsToFloat(0x00000000),Float.intBitsToFloat(0x00000000),Float.intBitsToFloat(0x00000000),Float.intBitsToFloat(0x3F800000)},Float.intBitsToFloat(0x00000000),Float.intBitsToFloat(0x00000000),Float.intBitsToFloat(0x3F800000),Float.intBitsToFloat(0x3F800000),null,List.of(new NativeSolarWork16.CreationInput(0x27682C62,-1,10704,new NativeSolarNamedGraph.Vec4(0x00000000,0x00000000,0x00000000,0x00000000)),new NativeSolarWork16.CreationInput(0xB3D19BED,-1,10776,new NativeSolarNamedGraph.Vec4(0x00000000,0x00000000,0x00000000,0x00000000)),new NativeSolarWork16.CreationInput(0xA4FD57A7,0,10848),new NativeSolarWork16.CreationInput(0xC1723B76,1,10920),new NativeSolarWork16.CreationInput(0x3C90754D,2,10992),new NativeSolarWork16.CreationInput(0x3BBA9E35,3,11064)),false),
        new NativeSolarWork16.Definition(0x80C32114,0,3392,0,new NativeSolarWork16.Reference(0xFFFFFFFF,0,0x5033E9923C350000L),0,new float[]{Float.intBitsToFloat(0x00000000),Float.intBitsToFloat(0x00000000),Float.intBitsToFloat(0x00000000),Float.intBitsToFloat(0x00000000)},new float[]{Float.intBitsToFloat(0x00000000),Float.intBitsToFloat(0x00000000),Float.intBitsToFloat(0x00000000),Float.intBitsToFloat(0x3F800000)},Float.intBitsToFloat(0x00000000),Float.intBitsToFloat(0x00000000),Float.intBitsToFloat(0x3F800000),Float.intBitsToFloat(0x3F800000),null,List.of(),false),
        new NativeSolarWork16.Definition(0x80C3B94E,3,14464,2,new NativeSolarWork16.Reference(0xFFFFFFFF,0,0x49806A9CDE970000L),1,new float[]{Float.intBitsToFloat(0x00000000),Float.intBitsToFloat(0x00000000),Float.intBitsToFloat(0x3F800000),Float.intBitsToFloat(0x00000000)},new float[]{Float.intBitsToFloat(0x00000000),Float.intBitsToFloat(0x00000000),Float.intBitsToFloat(0x00000000),Float.intBitsToFloat(0x3F800000)},Float.intBitsToFloat(0x00000000),Float.intBitsToFloat(0x00000000),Float.intBitsToFloat(0x3F800000),Float.intBitsToFloat(0x3F800000),null,List.of(),true),
        new NativeSolarWork16.Definition(0x80C3B94E,4,14752,2,new NativeSolarWork16.Reference(0xFFFFFFFF,0,0x49806A9CDE970000L),1,new float[]{Float.intBitsToFloat(0x00000000),Float.intBitsToFloat(0x00000000),Float.intBitsToFloat(0x3F800000),Float.intBitsToFloat(0x00000000)},new float[]{Float.intBitsToFloat(0x00000000),Float.intBitsToFloat(0x00000000),Float.intBitsToFloat(0x00000000),Float.intBitsToFloat(0x3F800000)},Float.intBitsToFloat(0x00000000),Float.intBitsToFloat(0x00000000),Float.intBitsToFloat(0x3F800000),Float.intBitsToFloat(0x3F800000),null,List.of(),true),
        new NativeSolarWork16.Definition(0x80C3B94E,6,15072,2,new NativeSolarWork16.Reference(0xFFFFFFFF,0,0xD046EEC06BBD0000L),2,new float[]{Float.intBitsToFloat(0x00000000),Float.intBitsToFloat(0x00000000),Float.intBitsToFloat(0x00000000),Float.intBitsToFloat(0x00000000)},new float[]{Float.intBitsToFloat(0x00000000),Float.intBitsToFloat(0x00000000),Float.intBitsToFloat(0x00000000),Float.intBitsToFloat(0x3F800000)},Float.intBitsToFloat(0x00000000),Float.intBitsToFloat(0x00000000),Float.intBitsToFloat(0x3F800000),Float.intBitsToFloat(0x3F800000),null,List.of(new NativeSolarWork16.CreationInput(0xB3D19BED,5,15376)),true),
        new NativeSolarWork16.Definition(0x80A5BA87,11,11696,0,new NativeSolarWork16.Reference(0xFFFFFFFF,0,0xE9624A0255090000L),1,new float[]{Float.intBitsToFloat(0x00000000),Float.intBitsToFloat(0x00000000),Float.intBitsToFloat(0x00000000),Float.intBitsToFloat(0x00000000)},new float[]{Float.intBitsToFloat(0x00000000),Float.intBitsToFloat(0x00000000),Float.intBitsToFloat(0x00000000),Float.intBitsToFloat(0x3F800000)},Float.intBitsToFloat(0x00000000),Float.intBitsToFloat(0x00000000),Float.intBitsToFloat(0x3F800000),Float.intBitsToFloat(0x3F800000),null,List.of(),false));
    record Key(int sequence,int work) {}
    private static final Map<Key,NativeSolarWork16.Definition> ORIGINAL_BY_KEY=originals();
    private static volatile Map<Key,NativeSolarWork16.Definition> installed=ORIGINAL_BY_KEY;
    private static Map<Key,NativeSolarWork16.Definition> originals(){
        var rows=new LinkedHashMap<Key,NativeSolarWork16.Definition>();
        for(var row:ORIGINAL)rows.put(new Key(row.ownerResource(),row.workIndex()),row);
        return Collections.unmodifiableMap(rows);
    }
    /** Publish all three source rows together, without allocating a child. */
    static void install(NativeSolarSourceAssets assets)throws IOException {installed=prepare(assets);}
    static void clearSources(){installed=ORIGINAL_BY_KEY;}
    static Map<Key,NativeSolarWork16.Definition> prepare(NativeSolarSourceAssets assets)throws IOException {
        var rows=new LinkedHashMap<>(ORIGINAL_BY_KEY);
        for(var value:assets.installationParameter("arc_fists_model_linked_Work16").getAsJsonArray("works")){
            var row=value.getAsJsonObject();var key=new Key(hex(row.get("sequence").getAsString()),row.get("work").getAsInt());
            rows.put(key,read(row));
        }
        return Collections.unmodifiableMap(rows);
    }
    private static NativeSolarWork16.Definition read(JsonObject row)throws IOException {
        var values=row.getAsJsonObject("values");var reference=row.getAsJsonObject("reference");
        int direct=hex(reference.get("direct").getAsString()),flags=reference.get("flags").getAsInt();
        long hash=Long.parseUnsignedLong(reference.get("hash64").getAsString(),16);
        int owner=hex(row.get("sequence").getAsString()),work=row.get("work").getAsInt();
        var entries=row.getAsJsonArray("creation_inputs");
        var inputs=new ArrayList<NativeSolarWork16.CreationInput>(entries.size());
        for(var value:entries){
            var input=value.getAsJsonObject();var bound=input.getAsJsonArray("owner_bound_indices");
            int name=hex(input.get("key").getAsString());
            int index=bound.get(0).getAsInt();
            int offset=input.get("offset").getAsInt();
            inputs.add(new NativeSolarWork16.CreationInput(name,index,offset));
        }
        var amplitude=values.getAsJsonArray("amplitude_bits");var scale=values.getAsJsonArray("scale_bits");
        return new NativeSolarWork16.Definition(owner,work,row.get("offset").getAsInt(),values.get("creation_kind").getAsInt(),
            new NativeSolarWork16.Reference(direct,flags,hash),values.get("frame_selector").getAsInt(),
            vector(values,"displacement_bits"),vector(values,"local_quaternion_bits"),
            Float.intBitsToFloat((int)amplitude.get(0).getAsLong()),Float.intBitsToFloat((int)amplitude.get(1).getAsLong()),
            Float.intBitsToFloat((int)scale.get(0).getAsLong()),Float.intBitsToFloat((int)scale.get(1).getAsLong()),null,inputs,false);
    }
    private static float[] vector(JsonObject source,String field)throws IOException {
        var values=source.getAsJsonArray(field);
        float[] out=new float[4];for(int i=0;i<4;i++)out[i]=Float.intBitsToFloat((int)values.get(i).getAsLong());return out;
    }
    private static int hex(String value){return Integer.parseUnsignedInt(value,16);}
    static NativeSolarWork16.Definition require(int sequence,int work) {
        var row=installed.get(new Key(sequence,work));
        if(row==null)throw new IllegalArgumentException("Unowned original Fists Work16");
        return row;
    }
    private NativeFistsActionWork16Sources(){}
}
