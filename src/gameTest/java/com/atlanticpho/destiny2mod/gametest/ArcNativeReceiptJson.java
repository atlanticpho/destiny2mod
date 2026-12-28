package com.atlanticpho.destiny2mod.gametest;

import com.google.gson.*;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/** Observation encoding only. No original CPU, GL, pose or audio input changes.
 * Non-finite leaves retain their exact value, runtime numeric type and raw bits.
 * Finite numbers and the original receipt structure retain normal Gson encoding. */
public final class ArcNativeReceiptJson {
    private static final String MARKER="__arc_observed_nonfinite_number_v1";
    private static final String METADATA="nonfinite_original_values";
    private static final TypeAdapter<Float> FLOAT=new TypeAdapter<>(){
        public void write(JsonWriter out,Float value)throws IOException {
            if(value==null){out.nullValue();return;}
            if(Float.isFinite(value)){out.value(value);return;}
            number(out,Float.toString(value),"java.lang.Float",String.format("%08x",Float.floatToRawIntBits(value)));
        }
        public Float read(JsonReader in){throw new UnsupportedOperationException("Receipt output only");}
    };
    private static final TypeAdapter<Double> DOUBLE=new TypeAdapter<>(){
        public void write(JsonWriter out,Double value)throws IOException {
            if(value==null){out.nullValue();return;}
            if(Double.isFinite(value)){out.value(value);return;}
            number(out,Double.toString(value),"java.lang.Double",String.format("%016x",Double.doubleToRawLongBits(value)));
        }
        public Double read(JsonReader in){throw new UnsupportedOperationException("Receipt output only");}
    };
    private static final Gson OBSERVED=new GsonBuilder().registerTypeAdapter(Float.class,FLOAT)
        .registerTypeAdapter(float.class,FLOAT).registerTypeAdapter(Double.class,DOUBLE)
        .registerTypeAdapter(double.class,DOUBLE).create();
    private static final Gson JSON=new GsonBuilder().setPrettyPrinting().create();
    private static void number(JsonWriter out,String value,String type,String bits)throws IOException {
        out.beginObject();out.name(MARKER);out.beginObject();out.name("value").value(value);
        out.name("original_type").value(type);out.name("raw_bits_hex").value(bits);out.endObject();out.endObject();
    }
    private static String token(String text){return text.replace("~","~0").replace("/","~1");}
    private static JsonElement rewrite(JsonElement value,String path,List<JsonObject> values){
        if(value==null||value.isJsonNull())return JsonNull.INSTANCE;
        if(value.isJsonObject()){
            var source=value.getAsJsonObject();
            if(source.size()==1&&source.has(MARKER)){
                var row=source.getAsJsonObject(MARKER).deepCopy();row.addProperty("json_pointer",path);values.add(row);
                return new JsonPrimitive(row.get("value").getAsString());
            }
            var result=new JsonObject();for(var entry:source.entrySet())result.add(entry.getKey(),rewrite(entry.getValue(),path+"/"+token(entry.getKey()),values));return result;
        }
        if(value.isJsonArray()){
            var result=new JsonArray();int index=0;for(var item:value.getAsJsonArray())result.add(rewrite(item,path+"/"+index++,values));return result;
        }
        var primitive=value.getAsJsonPrimitive();
        // Existing JsonElement leaves bypass a Number adapter. Preserve those
        // separately; they still carry the original stored Number runtime type.
        if(primitive.isNumber()){
            Number n=primitive.getAsNumber();
            if(n instanceof Float&&!Float.isFinite(n.floatValue())||n instanceof Double&&!Double.isFinite(n.doubleValue())){
                var row=new JsonObject();row.addProperty("json_pointer",path);row.addProperty("value",n.toString());row.addProperty("original_type",n.getClass().getName());
                if(n instanceof Float f)row.addProperty("raw_bits_hex",String.format("%08x",Float.floatToRawIntBits(f)));
                else if(n instanceof Double d)row.addProperty("raw_bits_hex",String.format("%016x",Double.doubleToRawLongBits(d)));
                else row.addProperty("original_number_text",n.toString());
                values.add(row);return new JsonPrimitive(n.toString());
            }
        }
        return value.deepCopy();
    }
    public static String encode(Object receipt){
        var values=new ArrayList<JsonObject>();var encoded=rewrite(OBSERVED.toJsonTree(receipt),"",values);
        if(!encoded.isJsonObject())throw new IllegalArgumentException("Receipt root must be an object");
        var root=encoded.getAsJsonObject();if(root.has(METADATA))throw new IllegalArgumentException("Reserved receipt metadata already present");
        var metadata=new JsonArray();for(var row:values)metadata.add(row);root.add(METADATA,metadata);
        root.addProperty("nonfinite_representation","Original non-finite numeric leaves are strings; exact JSON pointer, original type and raw bits are retained above. Actual runtime inputs are unchanged.");
        return JSON.toJson(root);
    }
    private ArcNativeReceiptJson(){}
}
