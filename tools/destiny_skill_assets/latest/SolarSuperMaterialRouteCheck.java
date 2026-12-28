package com.atlanticpho.destiny2mod.client.render;

import com.google.gson.*;
import java.nio.file.*;
import java.util.*;
import net.minecraft.server.packs.resources.*;

/** Tool-only checks of the real body/held/Work5 call arguments. It invokes
 * the same source-route contract used by the renderer without a GL device. */
public final class SolarSuperMaterialRouteCheck {
    static void check(NativeSolarSourceAssets assets)throws Exception {
        var calls=new LinkedHashMap<String,String>();
        // Actual Session bodyOverlays consumers: Blade Work5 stages7/8,
        // Song primary stage7, plus the existing shared Maul surface path.
        body(calls,"80A5BE79",7,"Blade_body");body(calls,"80A5BE7E",8,"Blade_body");
        body(calls,"80C301C6",7,"Song_primary_body");body(calls,"80A5A8D3",7,"Maul_body");body(calls,"80C36A7B",8,"Maul_body");
        body(calls,"80C3A6F1",7,"existing_recipient_body");
        for(var value:assets.parameter("hammer_strike_body_overrides").getAsJsonArray("works"))body(calls,value.getAsJsonObject().get("material").getAsString(),7,"existing_strike_body");
        // Match sourceModel's actual LOD0 pass0/7 selection. Golden's source
        // palette adapter explicitly admits these four materials; unresolved
        // object inputs on33426 are not claimed as supplied by this ABI check.
        model(calls,assets,"80C3342C",Set.of("80C33417","80C3341F","80C33424","80C33426"));
        model(calls,assets,"80CEEFD7",null);model(calls,assets,"80C34CE1",null);model(calls,assets,"80C3BDCF",null);
        rigid(calls,"80CECD62",0,"Blade_fan_replacement");rigid(calls,"80CECD62",7,"Blade_fan_replacement");rigid(calls,"80CECD6C",7,"Blade_fan_addition");
        for(var value:assets.parameter("well_field_overlays").getAsJsonArray("works")){var row=value.getAsJsonObject();
            rigid(calls,row.get("replacement_stage0").getAsString(),0,"Well_Work5_replacement");
            if(row.has("additional_stage7")&&!row.get("additional_stage7").isJsonNull())rigid(calls,row.get("additional_stage7").getAsString(),7,"Well_Work5_addition");}
        var failures=new ArrayList<String>();int posed=0,rigid=0;
        for(var call:calls.entrySet())try{
            var key=call.getKey().split(":");String tag=key[0];int stage=Integer.parseInt(key[1]);boolean captured=Boolean.parseBoolean(key[2]);
            var route=NativeSolarMcMeshRenderer.sourceRoute(assets,tag,stage,captured);if(captured)posed++;else rigid++;
            System.out.println("SOURCE_MATERIAL_ROUTE material="+tag+" stage="+stage+" posed="+captured+" callers="+call.getValue()+
                " rigid_rows="+route.rigidRows()+" rigid_clip_offset="+route.rigidClipOffset()+" declared_MRT="+route.colourTargets()+
                " no_colour_writes="+route.noColourWrites()+" radial_depth_slot="+route.radialDepthSlot()+" GL=false");
        }catch(Throwable error){failures.add(call.getKey()+": "+error);}
        // The crashing actual caller must be admitted by source ABI, while a
        // colour material must never enter the signed distortion API.
        try{NativeSolarMcMeshRenderer.sourceRoute(assets,"80A5BE79",8,true);throw new IllegalStateException("Colour PS incorrectly admitted as distortion");}
        catch(java.io.IOException expected){}
        for(String failure:failures)System.out.println("SOURCE_MATERIAL_ROUTE_FAILURE "+failure);
        System.out.println("SOLAR_SUPER_MATERIAL_ROUTE_INVENTORY calls="+calls.size()+" posed="+posed+" held_or_fan="+rigid+" failures="+failures.size()+
            " wrong_API_rejected=true runtime_named_inputs_executed=false GL=false client=false visual=false");
        if(!failures.isEmpty())throw new IllegalStateException("Actual body/held/Work5 source call routes failed: "+failures.size());
    }
    private static void model(Map<String,String> calls,NativeSolarSourceAssets assets,String tag,Set<String> admitted)throws Exception{
        for(var mesh:assets.model(tag).getAsJsonArray("meshes"))for(var value:mesh.getAsJsonObject().getAsJsonArray("parts")){var part=value.getAsJsonObject();
            if(!part.get("lod").getAsString().endsWith("0"))continue;int stage=part.get("render_stage").getAsInt();if(stage!=0&&stage!=7)continue;
            String material=part.get("material").getAsString();if(admitted!=null&&!admitted.contains(material))continue;rigid(calls,material,stage,"held_"+tag);}
    }
    private static void body(Map<String,String> calls,String material,int stage,String caller){add(calls,material,stage,true,caller);}
    private static void rigid(Map<String,String> calls,String material,int stage,String caller){add(calls,material,stage,false,caller);}
    private static void add(Map<String,String> calls,String material,int stage,boolean posed,String caller){calls.merge(material+":"+stage+":"+posed,caller,(a,b)->a+","+b);}
    public static void main(String[] args)throws Exception{
        if(args.length!=1)throw new IllegalArgumentException("Actual resource root required");Path root=Path.of(args[0]);
        ResourceProvider provider=id->{Path file=root.resolve("assets").resolve(id.getNamespace()).resolve(id.getPath());
            return Files.isRegularFile(file)?Optional.of(new Resource(null,()->Files.newInputStream(file))):Optional.empty();};
        check(NativeSolarSourceAssets.read(provider));
    }
    private SolarSuperMaterialRouteCheck(){}
}
