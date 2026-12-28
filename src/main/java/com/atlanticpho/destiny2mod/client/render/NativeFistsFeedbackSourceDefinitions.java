package com.atlanticpho.destiny2mod.client.render;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;

/** Exact current245114 typed fields, including all five31DE child families.
 * Every float is preserved as source bits; no category, clock or strength is
 * invented by the data loader. See the source manifest for the raw resources. */
final class NativeFistsFeedbackSourceDefinitions {
    private static Map<Integer,Definition> ALL;
    static void prepare(){ALL=load();}
    private static Map<Integer,Definition> load(){
        try(var in=NativeFistsFeedbackSourceDefinitions.class.getResourceAsStream("/data/destiny2mod/native_fists_feedback_sources.json")){
            if(in==null)throw new IllegalStateException("Complete original Fists feedback definitions required");
            var root=JsonParser.parseReader(new java.io.InputStreamReader(in,StandardCharsets.UTF_8)).getAsJsonObject();var out=new LinkedHashMap<Integer,Definition>();
            for(var item:root.getAsJsonArray("definitions")){var row=item.getAsJsonObject();out.put(Integer.parseUnsignedInt(row.get("tag").getAsString(),16),decode(row));}return Map.copyOf(out);
        }catch(java.io.IOException e){throw new IllegalStateException("Cannot load original Fists feedback sources",e);}
    }
    static Definition require(int tag,String schema){return java.util.Objects.requireNonNull(ALL.get(tag));}
    interface Definition {}
    record Row(int mode,int flags,int bank,int vector,int channels,int rgb,int direction){}
    record RequestRows(boolean loop,java.util.List<Row> rows) implements Definition {}
    record Bank(float duration,int mode,float[] amplitudes,int[] signs,int[][] offsets){}
    record Banks(float context,Bank[] banks) implements Definition {}
    record VectorSource(float[] durations,int[] offsets,float[] scalars) implements Definition {}
    record DirectionSource(float duration,int modeC,int modeD,float[] angles,int offset) implements Definition {}
    record Device(float duration) implements Definition {}
    private static int[] ints(com.google.gson.JsonArray a){
        int[] v=new int[a.size()];for(int i=0;i<v.length;i++)v[i]=a.get(i).getAsInt();return v;
    }
    private static float[] floats(com.google.gson.JsonArray a){
        float[] v=new float[a.size()];for(int i=0;i<v.length;i++)v[i]=bits(a,i);return v;
    }
    static Definition decode(JsonObject row){
        return switch(row.get("schema").getAsString()){
            case "808031DE" -> {
                var rows=new java.util.ArrayList<Row>();
                for(var item:row.getAsJsonArray("rows")){
                    var r=item.getAsJsonObject();int mode=r.get("mode").getAsInt();
                    if(mode!=1)rows.add(new Row(mode,r.get("flags").getAsInt(),tag(r,4),tag(r,8),tag(r,12),tag(r,16),tag(r,20)));
                }
                yield new RequestRows(row.get("source18").getAsInt()!=0,java.util.List.copyOf(rows));
            }
            case "808031D8" -> {
                var banks=new Bank[2];
                for(int i=0;i<2;i++){
                    var b=row.getAsJsonArray("banks").get(i).getAsJsonObject();var offsets=new int[3][];
                    for(int c=0;c<3;c++)offsets[c]=ints(b.getAsJsonArray("channel_curve_offsets").get(c).getAsJsonArray());
                    banks[i]=new Bank(bits(b.get("duration_bits").getAsString()),b.get("mode").getAsInt(),
                            floats(b.getAsJsonArray("channel_amplitude_bits")),ints(b.getAsJsonArray("random_sign_source_bytes")),offsets);
                }
                yield new Banks(bits(row.getAsJsonArray("source_context8"),0),banks);
            }
            case "808031C2" -> new VectorSource(floats(row.getAsJsonArray("duration_bits")),ints(row.getAsJsonArray("curve_offsets")),floats(row.getAsJsonArray("original_scalar_bits_48_through5C")));
            case "808031C7" -> new DirectionSource(bits(row.get("duration_bits").getAsString()),row.get("modeC").getAsInt(),row.get("modeD").getAsInt(),floats(row.getAsJsonArray("angle_bits")),row.get("curve_offset").getAsInt());
            case "808031CE" -> new Device(bits(row.getAsJsonArray("original_header_words8"),1));
            case "808031D3" -> {
                var d=floats(row.getAsJsonArray("channel_duration_bits"));
                float lower=d[0]-d[1]>=0?d[0]:d[1],upper=d[2]-d[3]>=0?d[2]:d[3];
                yield new Device(lower-upper>=0?lower:upper);
            }
            default -> throw new IllegalArgumentException("Unknown feedback definition");
        };
    }
    static float bits(String value){return Float.intBitsToFloat(Integer.parseUnsignedInt(value,16));}
    static float bits(com.google.gson.JsonArray values,int index){return bits(values.get(index).getAsString());}
    static int tag(JsonObject row,int field){for(var value:row.getAsJsonArray("resources")){var r=value.getAsJsonObject();if(r.get("field").getAsInt()==field)return Integer.parseUnsignedInt(r.get("tag").getAsString(),16);}throw new IllegalArgumentException("Original31DE child field missing");}
    private NativeFistsFeedbackSourceDefinitions(){}
}
