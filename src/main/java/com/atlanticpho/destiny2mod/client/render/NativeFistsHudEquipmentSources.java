package com.atlanticpho.destiny2mod.client.render;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.nio.charset.StandardCharsets;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.HexFormat;
import java.util.LinkedHashMap;
import java.util.Map;
/** Original Work14/18/19 declarations, separate from live action-registry values. */
final class NativeFistsHudEquipmentSources {
    private static final java.util.HexFormat HEX=java.util.HexFormat.of().withUpperCase();
    private static JsonObject DATA;
    static void install(NativeSolarSourceAssets assets)throws java.io.IOException {
        var data=load();
        for(var value:assets.installationParameter("arc_fists_model_linked_Work_contracts").getAsJsonArray("works")){
            var original=value.getAsJsonObject();int kind=original.get("kind").getAsInt();
            if(kind!=14&&kind!=18&&kind!=19)continue;
            byte[] bytes=HexFormat.of().parseHex(original.get("original_work_bytes").getAsString());
            var raw=ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN);
            var row=new JsonObject();row.add("sequence",original.get("sequence"));row.add("work",original.get("work"));
            row.addProperty("kind",kind);row.add("offset",original.get("source_offset"));
            row.add("original_bytes",original.get("original_work_bytes"));row.addProperty("flags",HEX.toHexDigits(raw.getInt(8)));
            var duration=new com.google.gson.JsonArray();duration.add(raw.getFloat(20));duration.add(raw.getFloat(24));row.add("duration",duration);
            if(kind==14){
                String tag=HEX.toHexDigits(raw.getInt(32));HUD(tag,data);row.addProperty("HUD_resource",tag);
            }else if(kind==18){
                row.addProperty("source_hold_last",bytes[0x2A]!=0);
                row.addProperty("actor_selector",Byte.toUnsignedInt(bytes[32]));row.addProperty("action",HEX.toHexDigits(raw.getInt(36)));
                var flags=new com.google.gson.JsonArray();flags.add(Byte.toUnsignedInt(bytes[40]));flags.add(Byte.toUnsignedInt(bytes[41]));row.add("callback_flags28_29",flags);
            }else{
                // The immutable32-byte Work is not its runtime3727. Read the
                // complete pinned source runtime, including selector+18.
                var runtime=original.getAsJsonObject("original_runtime");
                byte[] component=assets.originalResource(original.get("sequence").getAsString());int offset=runtime.get("offset").getAsInt();
                if(offset<0||offset>component.length-28)
                    throw new java.io.IOException("Complete original kind19 runtime required");
                int selector=Byte.toUnsignedInt(component[offset+24]);
                row.addProperty("immutable_byte18_not_runtime_selector",Byte.toUnsignedInt(bytes[24]));
                row.addProperty("runtime_initial_selector18",selector);row.addProperty("runtime_selector_live_publisher_recovered",false);
                var source=runtime;source.addProperty("raw",HexFormat.of().formatHex(component,offset,offset+28));row.add("actual_runtime_initial",source);
            }
            data.getAsJsonArray("works").add(row);
        }
        DATA=data;
    }
    static void clearSources(){DATA=null;}
    private static void prepareActionRows(JsonObject data){for(var entry:data.getAsJsonArray("works")){var row=entry.getAsJsonObject();if(row.get("kind").getAsInt()==18)row.addProperty("source_hold_last",HexFormat.of().parseHex(row.get("original_bytes").getAsString())[0x2A]!=0);}}
    private static JsonObject load(){try(var in=NativeFistsHudEquipmentSources.class.getResourceAsStream("/data/destiny2mod/native_fists_HUD_equipment.json")){if(in==null)throw new IllegalStateException("Complete Fists HUD/equipment sources required");var value=JsonParser.parseString(new String(in.readAllBytes(),StandardCharsets.UTF_8)).getAsJsonObject();if(value.getAsJsonArray("works").size()!=22||value.getAsJsonArray("HUD_resources").size()!=3)throw new IllegalStateException("Different original Fists HUD/equipment coverage");prepareActionRows(value);return value;}catch(java.io.IOException e){throw new IllegalStateException(e);}}
    static JsonObject require(int sequence,int work,int kind){for(var value:DATA.getAsJsonArray("works")){var r=value.getAsJsonObject();if(Integer.parseUnsignedInt(r.get("sequence").getAsString(),16)==sequence&&r.get("work").getAsInt()==work&&r.get("kind").getAsInt()==kind)return r;}throw new IllegalArgumentException("Foreign original Fists HUD/equipment Work");}
    private static JsonObject HUD(String tag,JsonObject data){for(var value:data.getAsJsonArray("HUD_resources")){var r=value.getAsJsonObject();if(r.get("tag").getAsString().equals(tag))return r;}throw new IllegalArgumentException("Foreign original Fists HUD resource");}
    static JsonObject HUD(int tag){return HUD(HEX.toHexDigits(tag),DATA);}
    private NativeFistsHudEquipmentSources(){}
}
