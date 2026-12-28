package com.atlanticpho.destiny2mod.client.skin;

import com.google.gson.*;
import java.nio.file.*;

/** Compare actual latest preset TFX at noninteger times with the source decoder's reference. */
public final class DynamicDyeChecks {
    private static JsonObject read(String path)throws Exception{return JsonParser.parseString(Files.readString(Path.of(path))).getAsJsonObject();}
    private static void check(boolean value,String text){if(!value)throw new AssertionError(text);}
    public static void main(String[] args)throws Exception{
        var preset=read("src/main/resources/assets/destiny2_shared/shaders/1781477733.json");
        var manifest=read("src/main/resources/assets/destiny2_gunpack/textures/gun/uv/weapon_1392919471.dye.json");
        var program=DynamicDyeEmission.compile(manifest,preset,13.5f);
        var reference=read("tools/tests/fixtures/dye-1781477733.json").getAsJsonObject("samples");
        int cases=0;double error=0;
        for(String channel:new String[]{"Weapon1","Weapon3"})for(var sample:reference.getAsJsonObject(channel).entrySet()){
            double time=Double.parseDouble(sample.getKey());var actual=program.evaluate(time);int slot=channel.equals("Weapon1")?0:4;
            for(int part=0;part<2;part++){
                var expected=sample.getValue().getAsJsonObject().getAsJsonArray(part==0?"4":"13");
                for(int c=0;c<4;c++)error=Math.max(error,Math.abs(actual[slot+part][c]-expected.get(c).getAsDouble()));
                cases++;
            }
        }
        check(error<2e-6,"Original TFX mismatch "+error);
        check(Math.abs(program.evaluate(.25)[0][0]-program.evaluate(.75)[0][0])>.1,"Dynamic colors were frozen");
        check(Math.abs(program.evaluate(0)[0][0]-program.evaluate(4)[0][0])<1e-6,"Source quarter rotation per second changed");
        var restored=DynamicDyeEmission.read(program.toJson());
        check(restored.weightScale()==13.5f,"Cache lost emission HDR scale");
        check(restored.evaluate(.5)[0][0]==program.evaluate(.5)[0][0],"Cache froze or changed TFX");
        var locked=manifest.deepCopy();
        var original=locked.getAsJsonArray("default_dyes").get(0).getAsJsonObject();
        original.addProperty("locked",true);original.remove("tfx");
        var fixed=DynamicDyeEmission.compile(locked,preset,1);
        check(fixed.evaluate(.25)[0][0]==fixed.evaluate(.75)[0][0],"Locked default dye replaced by preset");
        var frameProgram=program.toJson();var input=new JsonObject();input.addProperty("op","input");input.addProperty("kind","float");input.addProperty("extern",1);input.addProperty("index",1);
        frameProgram.getAsJsonArray("colors").set(0,input);
        check(DynamicDyeEmission.read(frameProgram).evaluate(.375)[0][0]==.375f,"Frame 1:1 adapter changed");
        input.addProperty("index",0);
        check(DynamicDyeEmission.read(frameProgram).evaluate(.625)[0][0]==.625f,"Frame 1:0 adapter changed");
        var result=new JsonObject();result.addProperty("passed",true);result.addProperty("source_tfx_cases",cases);result.addProperty("max_abs_error",error);
        result.addProperty("noninteger_dynamic",true);result.addProperty("locked_default",true);result.addProperty("cache_expression_roundtrip",true);
        if(args.length>0)Files.writeString(Path.of(args[0]),new GsonBuilder().setPrettyPrinting().create().toJson(result));
        System.out.println("DYNAMIC_DYE_CHECKS_PASS cases="+cases+" error="+error+" frozen=false locked=true cache=true");
    }
}
