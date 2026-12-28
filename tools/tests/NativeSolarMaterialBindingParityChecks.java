package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.ability.NativeSolarFloatMath;
import com.google.gson.*;
import java.lang.reflect.*;
import java.nio.file.*;
import java.util.*;
import java.util.regex.*;

/** Compare uploaded constant lanes and final resource order with non-GL fixtures. */
public final class NativeSolarMaterialBindingParityChecks {
    private static int checks,samples,successes,failures;
    private static void check(boolean value,String message){checks++;if(!value)throw new AssertionError(message);}
    private static JsonObject json(Path path)throws Exception{return JsonParser.parseString(Files.readString(path)).getAsJsonObject();}
    private static String key(JsonObject input){
        String kind=input.get("kind").getAsString();
        return input.has("key")?(kind.equals("object_channel")?"":kind+":")+input.get("key").getAsString():
            input.get("extern").getAsInt()+":"+input.get("index").getAsInt()+":"+kind;
    }
    private static JsonObject material(JsonObject source){
        JsonObject result=source.deepCopy();if(!result.has("cbuffer_u32"))return result;
        JsonArray rows=new JsonArray();
        for(var row:result.getAsJsonArray("cbuffer_u32")){
            JsonArray lanes=new JsonArray();for(var lane:row.getAsJsonArray())lanes.add(Float.intBitsToFloat((int)lane.getAsLong()));rows.add(lanes);
        }
        result.add("cbuffer",rows);return result;
    }
    private static float[] vector(float sample,int length){
        float[] result=new float[length];
        if(length==16){for(int i=0;i<16;i++)result[i]=i%5==0?1:0;result[12]=sample;}
        else for(int i=0;i<length;i++)result[i]=sample+i*.0625f;
        return result;
    }
    private static NativeSolarOwnedMaterialBindings.SourceResourceView view(JsonObject abi,String kind,int slot,String marker){
        String dimension="2d",scalar="float",register=(kind.equals("uav")?"u":"t")+slot;
        if(kind.equals("uav")){
            var typed=abi.getAsJsonObject("original_typed_UAVs");
            if(typed!=null&&typed.has(register)){var value=typed.getAsJsonObject(register);dimension=value.get("dimension").getAsString();scalar=value.get("scalar_kind").getAsString();}
        }else if(abi.getAsJsonObject("resources").has(register)){
            scalar=abi.getAsJsonObject("resources").get(register).getAsString();
            var dimensions=abi.getAsJsonObject("resource_dimensions");if(dimensions!=null&&dimensions.has(register))dimension=dimensions.get(register).getAsString();
        }
        return new NativeSolarOwnedMaterialBindings.SourceResourceView(dimension,scalar,marker);
    }
    private static Map<String,Object> resources(String stage,JsonObject material,JsonObject tfx,JsonObject abi){
        Map<String,Object> result=new LinkedHashMap<>();
        for(var e:abi.getAsJsonObject("resources").entrySet()){
            int slot=Integer.parseInt(e.getKey().substring(1));result.put("frame:"+stage+":"+e.getKey(),view(abi,"texture",slot,"frame:"+e.getKey()));
        }
        if(!material.getAsJsonArray("samplers").isEmpty()){
            JsonObject sampler=material.getAsJsonArray("samplers").get(0).getAsJsonObject();
            for(var e:abi.getAsJsonObject("texture_sampler_pairs").entrySet())
                result.put("frame:"+stage+":"+e.getValue().getAsJsonObject().get("sampler").getAsString(),sampler);
        }
        for(var e:tfx.getAsJsonArray("bindings")){
            JsonObject b=e.getAsJsonObject(),expression=b.getAsJsonObject("expression");if(!expression.get("op").getAsString().equals("input"))continue;
            String provider=key(expression);int slot=b.get("encoded_target").getAsInt()&31;
            result.put(provider,view(abi,b.get("kind").getAsString(),slot,"extern:"+provider));
        }
        for(var e:material.getAsJsonArray("textures")){
            var texture=e.getAsJsonObject();if(!texture.has("srgb"))continue;
            String provider=NativeSolarOwnedMaterialBindings.materialTextureProviderKey(texture);
            result.put(provider,view(abi,"texture",texture.get("slot").getAsInt(),"static:"+provider));
        }
        return result;
    }
    private static Map<String,float[]> scalars(JsonObject tfx,float sample){
        Map<String,float[]> result=new LinkedHashMap<>();
        for(var e:tfx.getAsJsonArray("inputs")){
            var input=e.getAsJsonObject();result.put(key(input),vector(sample,input.get("kind").getAsString().equals("mat4")?16:4));
        }
        return result;
    }
    private static Map<String,float[]> buffers(JsonObject abi,float sample){
        Map<String,float[]> result=new LinkedHashMap<>();
        for(var e:abi.getAsJsonObject("cbuffers").entrySet())result.put(e.getKey(),vector(sample,e.getValue().getAsInt()*4));
        return result;
    }
    private static int bits(JsonObject source,String key){return Float.floatToRawIntBits(source.get(key).getAsFloat());}
    private static JsonArray sampler(Object value)throws Exception{
        JsonArray out=new JsonArray();
        if(value instanceof JsonObject source){
            int filter=source.get("filter").getAsInt();out.add(filter);out.add(filter==85?source.get("max_anisotropy").getAsInt():1);
            for(String key:List.of("address_u","address_v","address_w"))out.add(source.get(key).getAsInt());
            for(String key:List.of("mip_bias","min_lod","max_lod"))out.add(bits(source,key));
            for(var lane:source.getAsJsonArray("border_color"))out.add(Float.floatToRawIntBits(lane.getAsFloat()));
        }else for(String name:List.of("filter","maxAnisotropy","addressU","addressV","addressW","mipBiasBits","minLodBits","maxLodBits","border0","border1","border2","border3")){
            Method method=value.getClass().getDeclaredMethod(name);method.setAccessible(true);out.add((Integer)method.invoke(value));
        }
        return out;
    }
    private static JsonArray bindings(List<NativeSolarOwnedMaterialBindings.ResourceBinding> bindings)throws Exception{
        JsonArray out=new JsonArray();
        for(var binding:bindings){
            JsonObject row=new JsonObject();row.addProperty("kind",binding.kind());row.addProperty("stage",binding.encodedStage());row.addProperty("slot",binding.slot());
            row.add("expression",binding.originalExpression());
            if(binding.kind().equals("sampler"))row.add("sampler",sampler(binding.sourceResource()));
            else {var view=(NativeSolarOwnedMaterialBindings.SourceResourceView)binding.sourceResource();row.addProperty("dimension",view.dimension());row.addProperty("scalar",view.scalarKind());row.addProperty("fixtureBacking",view.originalBacking().toString());}
            out.add(row);
        }
        return out;
    }
    private static String snapshot(NativeSolarOwnedMaterialBindings.BoundStage bound)throws Exception{
        JsonObject out=new JsonObject(),cb=new JsonObject();
        for(var e:new TreeMap<>(bound.originalConstantBuffers()).entrySet()){
            JsonArray lanes=new JsonArray();for(float lane:e.getValue())lanes.add(Float.floatToRawIntBits(lane));cb.add(e.getKey(),lanes);
        }
        out.add("CB_rawbits",cb);
        out.add("complete_order",bindings(bound.originalResourceBindOrder()));
        return out.toString();
    }
    private static final class Binder {
        final String stage;final JsonObject material,tfx,abi;final Object prepared;final Method bind;
        Binder(String mode,String stage,JsonObject material,JsonObject tfx,JsonObject abi)throws Exception{
            this.stage=stage;this.material=material;this.tfx=tfx;this.abi=abi;
            if(mode.equals("prepared")){
                Method prepare=NativeSolarOwnedMaterialBindings.class.getDeclaredMethod("prepare",String.class,JsonObject.class,JsonObject.class,JsonObject.class);prepare.setAccessible(true);
                prepared=prepare.invoke(null,stage,material,tfx,abi);
                bind=NativeSolarOwnedMaterialBindings.class.getDeclaredMethod("bindActual",prepared.getClass(),Map.class,Map.class,Map.class,NativeSolarSourceTfx.OriginalMath.class,NativeSolarOwnedMaterialBindings.OriginalMaterialCBuffer.class);bind.setAccessible(true);
            }else {prepared=null;bind=null;}
        }
        NativeSolarOwnedMaterialBindings.BoundStage bind(Map<String,float[]> scalars,Map<String,float[]> buffers,Map<String,Object> resources,
                NativeSolarOriginalMath math,NativeSolarOwnedMaterialBindings.OriginalMaterialCBuffer gate)throws Exception{
            if(prepared==null)return NativeSolarOwnedMaterialBindings.bindActual(stage,material,tfx,abi,scalars,buffers,resources,math,gate);
            try{return (NativeSolarOwnedMaterialBindings.BoundStage)bind.invoke(null,prepared,scalars,buffers,resources,math,gate);}
            catch(InvocationTargetException error){if(error.getCause() instanceof Exception cause)throw cause;throw error;}
        }
    }
    public static void main(String[] args)throws Exception{
        Path assets=Path.of(args[0]);
        var math=new NativeSolarOriginalMath(new NativeSolarFloatMath(Path.of(args[1]).toAbsolutePath()));
        String mode=args.length==5?args[3]:args[2];
        JsonObject outputs=args.length==5?new JsonObject():null;
        Map<String,Integer> boundaries=new TreeMap<>();
        var active=NativeSolarSourceAssets.read(location->{
            var file=assets.resolve(location.getNamespace()).resolve(location.getPath());
            return Files.isRegularFile(file)?Optional.of(new net.minecraft.server.packs.resources.Resource(null,()->Files.newInputStream(file))):Optional.empty();
        });
        int stages=0;
        for(var row:active.allStages()){
                JsonObject material=material(row.materialStage()),tfx=row.tfx().deepCopy(),abi=row.abi().deepCopy();
                String stage=row.stage(),identity=row.material()+"/"+stage;stages++;
                Binder binder;
                try{binder=new Binder(mode,stage,material,tfx,abi);}catch(Exception error){throw new AssertionError("Preparation failed: "+identity,error);}
                var resources=resources(stage,material,tfx,abi);
                for(float sample:new float[]{.125f,.375f,.875f})for(boolean storage:new boolean[]{true,false}){
                    var scalars=scalars(tfx,sample);var buffers=buffers(abi,sample);
                    String test=identity+"/"+sample+"/storage="+storage;String result;boolean boundFirst=false;
                    try{
                        var gate=new NativeSolarOwnedMaterialBindings.OriginalMaterialCBuffer(storage,storage?material.get("buffer_slot").getAsInt():-1);
                        var bound=binder.bind(scalars,buffers,resources,math,gate);boundFirst=true;result="bound:"+snapshot(bound);
                        check(result.equals("bound:"+snapshot(binder.bind(scalars,buffers,resources,math,gate))),"Repeat retains native constants: "+test);
                        var plan=NativeSolarOwnedMaterialBindings.prepare(stage,material,tfx,abi);
                        var instances=new NativeSolarOwnedMaterialBindings.Instances(plan,scalars,buffers,resources,math,gate);
                        check(snapshot(bound).equals(snapshot(instances.bind(buffers))),"Initial instance equals full assembly: "+test);
                        var changed=new HashMap<String,float[]>(buffers);changed.replaceAll((k,v)->{var r=v.clone();for(int i=0;i<r.length;i++)r[i]+=.0625f;return r;});
                        check(snapshot(binder.bind(scalars,changed,resources,math,gate)).equals(snapshot(instances.bind(changed))),"Changed per-part buffers equal full assembly: "+test);
                        check(snapshot(bound).equals(snapshot(instances.bind(buffers))),"Later part cannot change prior bound stage: "+test);
                        var copied=bound.originalConstantBuffers();for(float[] values:copied.values())if(values.length>0)values[0]=Float.NaN;
                        for(var binding:bound.originalResourceBindOrder())binding.originalExpression().addProperty("diagnostic_mutation",true);
                        check(result.equals("bound:"+snapshot(bound)),"Diagnostic copies cannot change upload state: "+test);
                        successes++;
                    }catch(IllegalArgumentException | NullPointerException error){
                        if(boundFirst)throw error;
                        failures++;
                        result="source_boundary:"+error.getClass().getSimpleName()+":"+error.getMessage();
                        boundaries.merge(result,1,Integer::sum);
                    }
                    if(outputs!=null)outputs.addProperty(test,result);
                    samples++;
                }
                if(mode.equals("prepared")){
                    var scalars=scalars(tfx,.375f);var buffers=buffers(abi,.375f);
                    NativeSolarOwnedMaterialBindings.OriginalMaterialCBuffer gate=null;
                    NativeSolarOwnedMaterialBindings.BoundStage original=null;
                    try{
                        gate=new NativeSolarOwnedMaterialBindings.OriginalMaterialCBuffer(true,material.get("buffer_slot").getAsInt());
                        original=binder.bind(scalars,buffers,resources,math,gate);
                    }
                    catch(IllegalArgumentException|NullPointerException unavailable){/* Recorded source boundary above. */}
                    if(original!=null){
                        String before=snapshot(original);
                        material.add("cbuffer",new JsonArray());tfx.add("outputs",new JsonObject());abi.add("cbuffers",new JsonObject());
                        check(before.equals(snapshot(binder.bind(scalars,buffers,resources,math,gate))),"Caller JSON cannot change prepared source: "+identity);
                    }
                }
            }
        
        if(outputs!=null){
            var report=new JsonObject();
            report.addProperty("stages",stages);report.addProperty("samples",samples);
            report.addProperty("bound",successes);report.addProperty("source_boundary",failures);
            report.addProperty("ownership_checks",checks);report.add("results",outputs);
            try(var writer=Files.newBufferedWriter(Path.of(args[4]))){new Gson().toJson(report,writer);}
        }
        boundaries.entrySet().stream().sorted(Map.Entry.<String,Integer>comparingByValue().reversed()).limit(5).forEach(System.out::println);
        System.out.printf("mode=%s stages=%d samples=%d completed=%d unavailable=%d checks=%d%n",mode,stages,samples,successes,failures,checks);
    }
}
