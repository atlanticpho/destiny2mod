package com.atlanticpho.destiny2mod.client.render;
import java.nio.*;
import java.nio.file.*;
import java.util.*;
import com.google.gson.JsonObject;
import net.minecraft.server.packs.resources.*;

/** Read declared catalog rows; compare resource-owned templates with source bytes. */
public final class NativeParticleWorkPreparationChecks {
    public static void main(String[] args)throws Exception {
        Path root=Path.of("src/main/resources/assets");
        ResourceProvider provider=id->{var p=root.resolve(id.getNamespace()).resolve(id.getPath());return Files.isRegularFile(p)?Optional.of(new Resource(null,()->Files.newInputStream(p))):Optional.empty();};
        var assets=NativeSolarSourceAssets.read(provider);
        var field=NativeSolarSourceAssets.class.getDeclaredField("parameters");field.setAccessible(true);
        var read=NativeSolarSourceAssets.class.getDeclaredMethod("read",JsonObject.class);read.setAccessible(true);
        int rows=0;JsonObject first=null;
        for(Object descriptor:((Map<?,?>)field.get(assets)).values()){
            if(!((JsonObject)descriptor).get("resource").getAsString().endsWith(".json"))continue;
            var parsed=com.google.gson.JsonParser.parseString(new String((byte[])read.invoke(assets,descriptor),java.nio.charset.StandardCharsets.UTF_8));
            if(!parsed.isJsonObject())continue;
            var parameter=parsed.getAsJsonObject();if(!parameter.has("works")||!parameter.get("works").isJsonArray())continue;
            var works=parameter.getAsJsonArray("works");
            for(var item:works){
                var row=item.getAsJsonObject();if(!row.has("runtime40")||!row.has("original56")||!row.has("particles"))continue;
                assets.registerParticleWork(row);
                int sequence=Integer.parseUnsignedInt(row.get("sequence").getAsString(),16),work=row.get("work_index").getAsInt();
                var initial=assets.particleWorkInitialState(sequence,work);var raw=ByteBuffer.wrap(HexFormat.of().parseHex(row.get("runtime40").getAsString())).order(ByteOrder.LITTLE_ENDIAN);
                if(initial.head().packed()!=raw.getLong(24)||Float.floatToRawIntBits(initial.startDuration())!=raw.getInt(32))throw new AssertionError("Initial source bits changed");
                if(initial!=assets.particleWorkInitialState(sequence,work))throw new AssertionError("Same resource version rebuilt its template");
                if(first==null)first=row.deepCopy();rows++;
            }
        }
        if(rows==0)throw new AssertionError("No actual source declarations checked");
        var isolated=new NativeSolarParticleDefinitions();isolated.registerInitialState(first);
        var corrupt=first.deepCopy();var bytes=HexFormat.of().parseHex(corrupt.get("runtime40").getAsString());bytes[24]^=1;corrupt.addProperty("runtime40",HexFormat.of().formatHex(bytes));
        try{isolated.registerInitialState(corrupt);throw new AssertionError("Different source initial state was accepted");}catch(IllegalArgumentException expected){}
        corrupt.addProperty("runtime40","00");try{isolated.registerInitialState(corrupt);throw new AssertionError("Truncated source initial state was accepted");}catch(IllegalArgumentException expected){}
        var next=new NativeSolarParticleDefinitions();next.registerInitialState(first);
        int seq=Integer.parseUnsignedInt(first.get("sequence").getAsString(),16),work=first.get("work_index").getAsInt();
        if(next.initialState(seq,work)==isolated.initialState(seq,work))throw new AssertionError("Resource versions share their template owner");
        System.out.println("PASS "+rows+" declared Work4 rows: source bits, per-version reuse/isolation, conflicting and truncated input rejection");
    }
}
