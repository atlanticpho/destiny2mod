package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.resource.manager.GeometryReader;
import com.atlanticpho.destiny2mod.resource.manager.ResourceNumbers;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import java.io.UncheckedIOException;
import com.google.gson.GsonBuilder;
import com.google.gson.TypeAdapter;
import com.google.gson.reflect.TypeToken;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import com.google.gson.stream.JsonWriter;
import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.server.packs.resources.Resource;

/** One streaming reader per profile, including nested samples and uniform arrays. */
final class EffectCurveReader {
    // Gson's generic Map adapter promotes a field name via JsonReader's private
    // lexer. Read prism constant names directly from the geometry token stream.
    private static final Gson PROFILES=ResourceNumbers.arrays(new GsonBuilder())
            .registerTypeAdapter(new TypeToken<Map<String,float[]>>(){}.getType(),
                new TypeAdapter<Map<String,float[]>>(){
                    @Override public Map<String,float[]> read(JsonReader in)throws IOException{
                        var constants=new LinkedHashMap<String,float[]>();
                        in.beginObject();
                        while(in.hasNext()){
                            String key=in.nextName();
                            constants.put(key,ResourceNumbers.floats(in,true));
                        }
                        in.endObject();
                        return constants;
                    }
                    @Override public void write(JsonWriter out,Map<String,float[]> data){
                        throw new UnsupportedOperationException();
                    }
                }.nullSafe()).create();

    private record Table(NativeMuzzleFlash.Track[] tracks,JsonObject[] uniforms){}
    private final Gson packed;

    EffectCurveReader(ResourceManager manager,String group){
        var table=manager.getResource(ResourceLocation.fromNamespaceAndPath("destiny2mod","effect_curves/"+group+".d2c"));
        try{
            packed=table.isEmpty()?null:bindings(decode(table.get(),PROFILES,Table.class));
        }catch(IOException e){throw new UncheckedIOException(e);}
    }

    // The build has already resolved duplicate curves. References go directly
    // into the final arrays. The resolver dies with this preparation.
    private static Gson bindings(Table table){
        return PROFILES.newBuilder()
                .registerTypeAdapter(NativeMuzzleFlash.Track.class,new TypeAdapter<NativeMuzzleFlash.Track>(){
                    public NativeMuzzleFlash.Track read(JsonReader in)throws IOException{
                        return table.tracks[in.nextInt()];
                    }
                    public void write(JsonWriter out,NativeMuzzleFlash.Track value){throw new UnsupportedOperationException();}
                }.nullSafe())
                .registerTypeAdapter(JsonObject[].class,new TypeAdapter<JsonObject[]>(){
                    public JsonObject[] read(JsonReader in)throws IOException{
                        int[] indices=ResourceNumbers.ints(in);
                        var values=new JsonObject[indices.length];
                        for(int i=0;i<indices.length;i++)values[i]=table.uniforms[indices[i]];
                        return values;
                    }
                    public void write(JsonWriter out,JsonObject[] value){throw new UnsupportedOperationException();}
                }.nullSafe()).create();
    }

    <T> T read(ResourceLocation id,Resource resource,Class<T> type)throws IOException{
        if(packed!=null && id.getNamespace().equals("destiny2_gunpack") && ModelBlocks.installed(resource))
            return decode(resource,packed,type);
        try(var input=resource.openAsReader()){return PROFILES.fromJson(input,type);}
    }
    private static <T> T decode(Resource resource,Gson gson,Class<T> type)throws IOException{
        try(var input=resource.openAsReader()){
            var reader=new GeometryReader(input);
            T value=gson.fromJson(reader,type);
            if(reader.peek()!=JsonToken.END_DOCUMENT)throw new IOException("Unexpected data after effect profile");
            return value;
        }
    }
}
