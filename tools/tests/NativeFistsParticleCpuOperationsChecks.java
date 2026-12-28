package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.ability.NativeSolarFloatMath;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceProvider;

/** Execute every actual Fists CPU expression with explicit operation-fixture
 * inputs. Source constants/defaults are retained; this is interpreter coverage,
 * not MC particle birth, physics, draw or visual acceptance. */
public final class NativeFistsParticleCpuOperationsChecks {
    private static int checks,executedNodes;
    private static final Map<String,Integer> operations=new TreeMap<>();
    private static void check(boolean condition,String message){
        checks++;if(!condition)throw new AssertionError(message);
    }
    private static Object evaluate(NativeSolarParticleCpu.State state,JsonObject node,
                                   NativeSolarParticleCpu.Inputs inputs,String location)throws Exception{
        try{return NativeSolarParticleCpu.compile(node,0).evaluate(state,inputs);}
        catch(RuntimeException error){throw new AssertionError(location+": "+node.get("op"),error);}
    }
    private static JsonObject json(Path path)throws Exception{
        return JsonParser.parseString(Files.readString(path)).getAsJsonObject();
    }
    private static void nodes(JsonElement value,List<JsonObject> result){
        if(value==null||value.isJsonNull())return;
        if(value.isJsonObject()){
            var object=value.getAsJsonObject();if(object.has("op"))result.add(object);
            for(var child:object.entrySet())nodes(child.getValue(),result);
        }else if(value.isJsonArray())for(var child:value.getAsJsonArray())nodes(child,result);
    }
    private static JsonObject constant(float[] value){
        var result=new JsonObject();result.addProperty("op","constant");var values=new JsonArray();
        for(float lane:value)values.add(lane);result.add("value",values);return result;
    }
    private static float[] bits(JsonArray value){
        float[] out=new float[4];for(int i=0;i<4;i++)out[i]=Float.intBitsToFloat(Integer.parseUnsignedInt(value.get(i).getAsString(),16));return out;
    }
    private static void sameBits(float[] actual,JsonObject fixture,String label){
        var expected=bits(fixture.getAsJsonArray("output_bits"));
        for(int lane=0;lane<4;lane++)check(Float.isNaN(expected[lane])?Float.isNaN(actual[lane])
            :Float.floatToRawIntBits(expected[lane])==Float.floatToRawIntBits(actual[lane]),label+" lane"+lane);
    }
    private static void fixtures(Path file,String op,NativeSolarParticleCpu.State state,
                                 NativeSolarParticleCpu.Inputs inputs)throws Exception{
        for(var value:json(file).getAsJsonArray("fixtures")){
            var fixture=value.getAsJsonObject();var node=new JsonObject();node.addProperty("op",op);
            node.add("arg",constant(bits(fixture.getAsJsonArray("input_bits"))));
            if(fixture.has("constant_bits")){
                var constants=new JsonArray();
                for(var row:fixture.getAsJsonArray("constant_bits")){
                    var original=new JsonArray();for(float lane:bits(row.getAsJsonArray()))original.add(lane);constants.add(original);
                }
                node.add("constants",constants);
            }
            int before=state.originalSeed();
            var actual=(float[])evaluate(state,node,inputs,"independent existing "+op+" fixture");
            sameBits(actual,fixture,op+" existing analytic/native anchor");
            check(state.originalSeed()==before,op+" mutated the emitter's independent LCG seed");
        }
    }
    public static void main(String[] args)throws Exception{
        if(args.length!=3)throw new IllegalArgumentException("Actual math DLL, existing gradient8 fixtures and indexed-random fixtures required");
        var math=new NativeSolarFloatMath(Path.of(args[0]).toAbsolutePath());
        Path root=Path.of("src/main/resources/assets");
        ResourceProvider provider=location->{
            Path file=root.resolve(location.getNamespace()).resolve(location.getPath());
            return Files.isRegularFile(file)?Optional.of(new Resource(null,()->Files.newInputStream(file))):Optional.empty();
        };
        var assets=NativeSolarSourceAssets.read(provider);
        var particles=new LinkedHashMap<String,String>();
        for(String catalog:List.of("fists_whole","fists_model_linked"))
            for(var value:json(root.resolve("destiny2mod/native_skills/arc/"+catalog+"/catalog.json")).getAsJsonArray("particles")){
                var particle=value.getAsJsonObject();String tag=particle.get("tag").getAsString();
                String cpu=particle.getAsJsonObject("slots").get("0").getAsString();
                String old=particles.putIfAbsent(tag,cpu);check(old==null||old.equals(cpu),"Conflicting source particle CPU");
            }
        check(particles.size()==148,"Current complete Fists particle source scope changed");
        var programs=new LinkedHashMap<String,JsonObject>();
        for(var cpu:particles.values())programs.computeIfAbsent(cpu,key->{
            try{return assets.cpu(key).originalAst();}catch(Exception error){throw new IllegalStateException(error);}
        });
        check(programs.size()==143,"Current complete Fists CPU source scope changed");
        NativeSolarParticleCpu.State fixtureState=null;NativeSolarParticleCpu.Inputs fixtureInputs=null;
        int gradientNodes=0,indexedNodes=0;
        for(var source:programs.entrySet()){
            JsonObject program=source.getValue();check(program.getAsJsonArray("stages").size()==8,"Incomplete source stages");
            var allNodes=new ArrayList<JsonObject>();nodes(program.get("stages"),allNodes);
            var host=new LinkedHashMap<Integer,Float>();var channels=new LinkedHashMap<String,Float>();
            var scene=new LinkedHashMap<Integer,float[]>();
            for(var node:allNodes)switch(node.get("op").getAsString()){
                case "host_scalar"->host.put(node.get("index").getAsInt(),.25f);
                case "channel"->channels.put(node.get("key").getAsString(),.5f);
                case "scene_vector"->scene.put(node.get("index").getAsInt(),new float[]{.25f,.5f,.75f,1});
            }
            var inputs=new NativeSolarParticleCpu.Inputs(host,channels,scene,math);
            var transform=new NativeSolarParticleCpu.Transform(new float[]{.25f,.5f,.75f,1},new float[]{0,0,0,1});
            var state=new NativeSolarParticleCpu.State(program,0x12345678,Map.of(),Map.of(0,transform));
            for(var node:allNodes)if(node.get("op").getAsString().equals("read")){
                var a=node.getAsJsonArray("address");int bank=a.get(0).getAsInt(),row=a.get(1).getAsInt();
                // Actual authored constants/defaults keep their source values.
                // Other bank reads receive explicit, named operation fixtures.
                if(bank!=3&&bank!=6)state.supplyOriginalRow(bank,row,new float[]{.25f,.5f,.75f,1});
            }
            for(int stage=0;stage<8;stage++)for(var value:program.getAsJsonArray("stages").get(stage).getAsJsonArray()){
                var write=value.getAsJsonObject();var expressionNodes=new ArrayList<JsonObject>();nodes(write.get("expression"),expressionNodes);
                for(var node:expressionNodes){
                    String op=node.get("op").getAsString();operations.merge(op,1,Integer::sum);
                    if(op.equals("gradient8"))gradientNodes++;if(op.equals("indexed_random"))indexedNodes++;
                    int seed=state.originalSeed();
                    Object result=evaluate(state,node,inputs,source.getKey()+" stage"+stage+" source instruction"+write.get("offset"));
                    check(result instanceof float[]||result instanceof NativeSolarParticleCpu.Transform,"Source expression returned an unknown value type");
                    if(op.equals("indexed_random"))check(state.originalSeed()==seed,"Actual indexed-random AST consumed LCG state");
                    executedNodes++;
                }
            }
            if(fixtureState==null){fixtureState=state;fixtureInputs=inputs;}
        }
        check(operations.size()==37,"Actual CPU operation scope changed");
        check(gradientNodes==8&&indexedNodes==2,"Actual missing-operation source scope changed");
        fixtures(Path.of(args[1]),"gradient8",fixtureState,fixtureInputs);
        fixtures(Path.of(args[2]),"indexed_random",fixtureState,fixtureInputs);
        var indexed=new JsonObject();indexed.addProperty("op","indexed_random");
        float[][] values={{.125f,0,0,0},{.875f,2,3,4},{1.125f,0,0,0}};float[][] actual=new float[3][];
        for(int i=0;i<3;i++){indexed.add("arg",constant(values[i]));actual[i]=(float[])evaluate(fixtureState,indexed,fixtureInputs,"indexed source bucket boundary");}
        check(java.util.Arrays.equals(actual[0],actual[1]),"Indexed curve varies inside one source floor bucket");
        check(!java.util.Arrays.equals(actual[0],actual[2]),"Indexed curve did not change at the actual next floor bucket");
        System.out.println("PASS NativeFistsParticleCpuOperationsChecks: "+checks+" checks; 148 particles /143 CPUs /8 stages /"
            +executedNodes+" actual expression nodes /37 operations; all8 gradient8 and2 indexed_random nodes executed, existing native/analytic anchors; operation-fixture inputs only, client=false visual_acceptance=false");
        System.out.println("FISTS_CPU_ACTUAL_OPS "+operations);
    }
}
