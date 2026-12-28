package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.ability.NativeSolarFloatMath;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.util.HexFormat;
import java.util.LinkedHashMap;
import java.util.Map;

/** Actual new source interpolation specs over explicit target probes. This
 * checks parameter dispatch/history, not native business input publication. */
public final class NativeFistsInterpolationChecks {
    private static int checks;
    private static void check(boolean value,String message){checks++;if(!value)throw new AssertionError(message);}
    private static void bits(float actual,int expected,String message){
        check(Float.floatToRawIntBits(actual)==expected,message+": "+Integer.toHexString(Float.floatToRawIntBits(actual)));
    }
    private static JsonObject probe(JsonObject original,float target){
        return probe(original,new float[]{target,target,target,target});
    }
    private static JsonObject probe(JsonObject original,float[] target){
        var channel=original.deepCopy();channel.addProperty("bytecode","42004c00");
        var constant=new JsonArray();for(float lane:target)constant.add(lane);
        var constants=new JsonArray();constants.add(constant);channel.add("constants",constants);
        channel.add("inputs",new JsonArray());return channel;
    }
    private static NativeFistsVisualChannels.Context context(String name,NativeFistsVisualSourcePrograms programs){
        var graph=new JsonObject();graph.addProperty("component","80C3D8B0");graph.add("channels",new JsonObject());
        var tables=new JsonObject();tables.add("local",new JsonArray());tables.add("parent",new JsonArray());
        graph.add("namespace_tables",tables);
        return new NativeFistsVisualChannels.Context(name,0x80C3D8B0,graph,null,Map.of(),(c,k)->null,programs);
    }
    private static float sample(NativeFistsVisualSourcePrograms programs,NativeFistsVisualChannels.Context context,
                                JsonObject source,long frame,float target){
        context.beginFrame(frame);var value=programs.evaluate(context,probe(source,target),Map.of());
        for(int lane=1;lane<4;lane++)bits(value[lane],Float.floatToRawIntBits(value[0]),"Probe lane order differs");
        return value[0];
    }
    public static void main(String[] args)throws Exception{
        if(args.length!=3)throw new IllegalArgumentException("Current source graph JSON, its SHA256 and source math DLL required");
        byte[] bytes=Files.readAllBytes(Path.of(args[0]));
        check(HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(bytes)).equals(args[1]),"Source graph bytes differ");
        var root=JsonParser.parseString(new String(bytes,java.nio.charset.StandardCharsets.UTF_8)).getAsJsonObject();
        Map<String,JsonObject> channels=new LinkedHashMap<>();
        for(var raw:root.getAsJsonArray("graphs")){
            var graph=raw.getAsJsonObject();
            for(var entry:graph.getAsJsonObject("channels").entrySet())
                channels.put(graph.get("component").getAsString()+":"+entry.getKey(),entry.getValue().getAsJsonObject());
        }
        var math=new NativeSolarFloatMath(Path.of(args[2]).toAbsolutePath());
        float[] dt={.125f};int[] deltaReads={0};
        var programs=new NativeFistsVisualSourcePrograms(math,actual->{deltaReads[0]++;return dt[0];});
        var rise=channels.get("80C3D8B0:CD59DC04");var gate=channels.get("80C3D8B0:5E48E410");
        check(rise!=null&&gate!=null,"Actual model-linked mode4 rows absent");
        var sharedJson=new JsonObject();sharedJson.addProperty("component","80C3D8B0");
        var sharedChannels=new JsonObject();sharedChannels.add("CD59DC04",probe(rise,1f));sharedJson.add("channels",sharedChannels);
        var sharedTables=new JsonObject();sharedTables.add("local",new JsonArray());sharedTables.add("parent",new JsonArray());
        sharedJson.add("namespace_tables",sharedTables);
        var sharedGraph=new NativeFistsVisualChannels.Graph(sharedJson);
        var sharedA=new NativeFistsVisualChannels.Context("shared-definition:A",0x80C3D8B0,sharedGraph,null,Map.of(),(c,k)->null,programs);
        var sharedB=new NativeFistsVisualChannels.Context("shared-definition:B",0x80C3D8B0,sharedGraph,null,Map.of(),(c,k)->null,programs);
        sharedA.beginFrame(0);bits(sharedA.value("CD59DC04")[0],0,"Shared graph owner A initial history");
        sharedA.beginFrame(1);bits(sharedA.value("CD59DC04")[0],0x3cc00000,"Shared graph owner A advance");
        sharedB.beginFrame(20);bits(sharedB.value("CD59DC04")[0],0,"Shared graph leaked owner A history into owner B");
        sharedB.beginFrame(21);bits(sharedB.value("CD59DC04")[0],0x3cc00000,"Shared graph owner B advance");
        programs.retireActualContext(sharedA);
        sharedA.beginFrame(2);bits(sharedA.value("CD59DC04")[0],0,"Retired shared graph owner A history survived");
        bits(sharedB.value("CD59DC04")[0],0x3cc00000,"Retiring owner A changed owner B");
        var a=context("probe:source1/16",programs);var b=context("probe:source4over9/16",programs);
        bits(sample(programs,a,rise,0,1f),0,"Original initial mode4 value");
        bits(sample(programs,b,gate,0,1f),0,"Independent original initial mode4 value");
        // With dt=1/8 the actual clamped accelerations have exact dyadic
        // steps for1 and the recovered float32 step for4/9. Old16/64 dispatch
        // would produce.375 for both instead.
        bits(sample(programs,a,rise,1,1f),0x3cc00000,"Original acceleration1 was replaced");
        bits(sample(programs,b,gate,1,1f),0x3c2aaaab,"Original acceleration4/9 was replaced");
        int reads=deltaReads[0];sample(programs,a,rise,1,-1f);
        check(deltaReads[0]==reads,"Same-frame read advanced the interpolator twice");
        // Independent source-instruction reference: from zero velocity,
        // dt=1/8 and the declared falling acceleration16, the clamped first
        // step is -(3/2)*16*(1/8)^2=-3/8. Test unequal lane directions too;
        // this must neither reuse the rise coefficient nor old fall64.
        JsonObject[] mode4={rise,gate};int[] riseBits={0x3cc00000,0x3c2aaaab};
        for(int row=0;row<mode4.length;row++){
            var falling=context("probe:mixed-source-fall16:"+row,programs);
            var mixed=probe(mode4[row],new float[]{-1f,1f,-2f,2f});
            falling.beginFrame(0);
            for(float lane:programs.evaluate(falling,mixed,Map.of()))bits(lane,0,"Original mixed mode4 initialization");
            falling.beginFrame(1);var result=programs.evaluate(falling,mixed,Map.of());
            bits(result[0],0xbec00000,"Actual source falling acceleration16 lane0");
            bits(result[1],riseBits[row],"Actual source separate rising acceleration lane1");
            bits(result[2],0xbec00000,"Actual source falling acceleration16 lane2");
            bits(result[3],riseBits[row],"Actual source separate rising acceleration lane3");
        }
        for(String key:new String[]{"00CB6A0B","C74A4432"}){
            var source=channels.get("80C3D89B:"+key);check(source!=null,"Actual mode7 row absent");
            var actual=context("probe:half-life:"+key,programs);
            bits(sample(programs,actual,source,0,1f),0,"Positive half-life changed the zero-delta initial state");
            dt[0]=source.getAsJsonObject("interpolation").getAsJsonObject("spec").getAsJsonArray("half_lives").get(0).getAsFloat();
            check(Math.abs(sample(programs,actual,source,1,1f)-.5f)<1e-6f,"Actual recovered half-life was not consumed");
            // One actual falling half-life halves the remaining difference:
            // .5 + .5*(-1.5)=-.25, independently of the rise half-life.
            dt[0]=source.getAsJsonObject("interpolation").getAsJsonObject("spec").getAsJsonArray("half_lives").get(1).getAsFloat();
            check(Math.abs(sample(programs,actual,source,2,-1f)+.25f)<1e-6f,"Actual separate falling half-life was not consumed");
        }
        var instant=channels.get("80C3D89B:CD6FA091");check(instant!=null,"Actual zero-rise half-life row absent");
        var actual=context("probe:instant-rise",programs);
        bits(sample(programs,actual,instant,0,1f),0x3f800000,"Original zero half-life must select alpha1 even at zero delta");
        dt[0]=instant.getAsJsonObject("interpolation").getAsJsonObject("spec").getAsJsonArray("half_lives").get(1).getAsFloat();
        check(Math.abs(sample(programs,actual,instant,1,-1f))<1e-6f,"Original separate falling half-life was replaced");
        programs.retireActualContext(a);dt[0]=.125f;
        bits(sample(programs,a,rise,2,1f),0,"Retired context revived its interpolation history");
        System.out.println("PASS NativeFistsInterpolationChecks: "+checks+" checks; five current source specs, native math, unequal rates, zero half-life, frame and allocation isolation; business_inputs_verified=false");
    }
}
