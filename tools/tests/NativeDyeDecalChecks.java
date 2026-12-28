package com.atlanticpho.destiny2mod.client.shader;

import com.google.gson.*;
import java.awt.image.BufferedImage;
import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.util.zip.DeflaterOutputStream;

/** Run with main classes + Gson. No game, GL or installed dye-result cache required. */
public final class NativeDyeDecalChecks {
    private static byte[] sample(int index,float value)throws IOException{
        var data=new ByteArrayOutputStream();
        try(var out=new DataOutputStream(new DeflaterOutputStream(data))){
            out.writeInt(0x44324431);out.writeInt(2);out.writeInt(1);out.writeInt(1);out.writeInt(index);
            for(float x:new float[]{value,.4f,.5f,.7f,1,1})out.writeFloat(x);
            out.writeByte(1);
        }
        return data.toByteArray();
    }
    private static JsonObject descriptor(){
        return JsonParser.parseString("""
            {"width":4,"height":3,"gutter":1,"schema":"destiny_native_dye_v1","charts":[],
             "inputs":{"albedo":"a","slots":"b","normal":"c","gstack":"d"},
             "factory":{"color":"f","normal":"g","specular":"h","emission":"i"},
             "decal_inputs":[{"rect":[1,1,2,1],"slot":1,"resource":"test:chart","uv":[0,0,1,1],
                              "smooth":true,"wear":false}]}
            """).getAsJsonObject();
    }
    private static void check(boolean ok){if(!ok)throw new AssertionError();}
    private static BufferedImage blank(String ignored){return new BufferedImage(4,3,BufferedImage.TYPE_INT_ARGB);}
    public static void main(String[] args)throws Exception{
        var source=descriptor();
        var inputs=NativeDyeDecals.prepare(source,p->new ByteArrayInputStream(sample(0,.3f)));
        var changed=NativeDyeDecals.prepare(source,p->new ByteArrayInputStream(sample(0,.1f)));
        check(!inputs.getFirst().hash().equals(changed.getFirst().hash()));
        for(var bad:List.of(sample(2,.1f),sample(0,Float.NaN),new byte[0])){
            try{
                NativeDyeDecals.prepare(source,p->new ByteArrayInputStream(bad));
                throw new AssertionError("Accepted corrupt decal");
            }catch(IOException expected){}
        }
        var preset=new JsonObject();preset.addProperty("schema",NativeDyeSynth.SCHEMA);var rows=new JsonArray();preset.add("dyes",rows);
        for(String name:List.of("Weapon1","Weapon2","Weapon3","ArmorPlate","ArmorSuit","ArmorCloth")){
            var row=new JsonObject();rows.add(row);row.addProperty("channel",name);
            var fields=new JsonObject();row.add("fields",fields);
            for(var field:NativeDyeFields.NAMES)fields.add(field,JsonParser.parseString("[0,0,0,0]"));
            fields.add("SecondaryAlbedoTint",JsonParser.parseString(name.startsWith("Armor")?"[0,1,0,0]":"[1,0,0,0]"));
            row.add("textures",JsonParser.parseString("[\"d\",\"n\"]"));
        }
        for(int family=0;family<2;family++){
            var m=source.deepCopy();var defaults=new JsonArray();m.add("default_dyes",defaults);
            m.addProperty("dye_family",family==0?"weapon":"armor");
            for(int i=0;i<3;i++)defaults.add(rows.get(family*3+i).deepCopy());
            var first=defaults.get(0).getAsJsonObject();
            first.getAsJsonObject("fields").add("SecondaryAlbedoTint",JsonParser.parseString("[0,0,1,0]"));
            for(boolean locked:List.of(false,true)){
                first.addProperty("locked",locked);
                var out=NativeDyeSynth.synthesize(m,preset,NativeDyeDecalChecks::blank,NativeDyeDecalChecks::blank,inputs);
                int pixel=out.color().getRGB(1,1);
                check((pixel>>>24)==255 && (pixel&0xffffff)==(locked?255:family==0?0xff0000:0xff00));
                check(out.rawColor().getRGB(1,1)==pixel && out.color().getRGB(0,0)==pixel);
                check(out.color().getRGB(2,1)==0 && out.color().getRGB(3,2)==0);
            }
        }
        // Exactly the selected slot and its guards become live. An unrelated
        // animation, a locked override or a static preset must leave the map alone.
        for(int family=0;family<2;family++){
            var m=source.deepCopy();var defaults=new JsonArray();m.add("default_dyes",defaults);
            m.addProperty("dye_family",family==0?"weapon":"armor");
            for(int i=0;i<3;i++)defaults.add(rows.get(family*3+i).deepCopy());
            var animated=preset.deepCopy();
            var target=animated.getAsJsonArray("dyes").get(family*3).getAsJsonObject();
            for(String field:List.of("PrimaryAlbedoTint","SecondaryAlbedoTint","DetailDiffuseTransform","SecondaryWearRemap")){
                target.add("tfx",JsonParser.parseString("""
                    {"Pixel":{"outputs":{"0":{"field":"FIELD",
                    "expression":{"op":"input","kind":"float","extern":1,"index":0}}}}}
                    """.replace("FIELD",field)));
                for(boolean locked:List.of(false,true)){
                    defaults.get(0).getAsJsonObject().addProperty("locked",locked);
                    var recipes=new ArrayList<float[]>();
                    float[] map=new float[4*3*4];
                    NativeDyeDecals.mapDynamic(inputs,recipes,128,map,4,1,NativeDyeFields.selected(m,animated));
                    boolean live=!locked&&(field.equals("SecondaryAlbedoTint")||field.equals("DetailDiffuseTransform"));
                    check(recipes.size()==(live?2:0));
                    for(int i=0;i<12;i++){
                        boolean written=live&&i%4<2;
                        check(map[i*4+3]==(written?-(64+32+8+1):0));
                        if(written)check(Math.abs((int)map[i*4]/4096/4095f-.3f)<.00013f);
                    }
                }
            }
        }
        int count=0;
        var root=Path.of("src/main/resources/assets");
        try(var files=Files.walk(root)){
            for(var path:files.filter(f->f.toString().endsWith(".dye.json")).toList()){
                var m=JsonParser.parseString(Files.readString(path)).getAsJsonObject();
                check(!m.has("decal_by_preset_sha256")&&!m.has("selected_decals"));
                count+=NativeDyeDecals.prepare(m,p->Files.newInputStream(root.resolve(p.replace(':','/')))).size();
            }
        }
        check(count>0);
        System.out.println("PASS weapon/armor, overrides, locks, gutters, corruption, content identity, installed decals="+count);
    }
}

