package com.atlanticpho.destiny2mod.client.render;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import net.minecraft.resources.ResourceLocation;

/** Actual held-source inputs and CPU geometry binding. No GL or client claim. */
public final class NativeHeldAndMechanicalPreparationChecks {
    private static int checks;
    private static void check(boolean yes,String why){checks++;if(!yes)throw new AssertionError(why);}
    private static Path asset(Path resources,String location){var id=ResourceLocation.parse(location);return resources.resolve("assets").resolve(id.getNamespace()).resolve(id.getPath());}
    private static JsonObject json(Path file)throws Exception{return JsonParser.parseString(Files.readString(file)).getAsJsonObject();}
    private static void knife(Path root)throws Exception{
        var catalog=json(asset(root,NativeHunterSolarKnifeSourceAssetPins.CATALOG));
        var parameters=catalog.getAsJsonObject("parameters");
        var inputs=json(asset(root,parameters.getAsJsonObject("hunter_solar_knife_inputs").get("resource").getAsString()));
        var works=json(asset(root,parameters.getAsJsonObject("hunter_solar_knife_work2").get("resource").getAsString()));
        var expectedTemplates=new LinkedHashMap<String,float[]>();
        for(var item:inputs.getAsJsonArray("named_resource_templates")){
            var row=item.getAsJsonObject();if(!row.get("key").getAsString().equals("D3583E54"))continue;
            var bits=row.getAsJsonArray("initial_bits");float[] vector=new float[4];for(int i=0;i<4;i++)vector[i]=Float.intBitsToFloat((int)bits.get(i).getAsLong());
            expectedTemplates.put(row.get("graph").getAsString(),vector);
        }
        JsonObject curve=null;
        for(var item:works.getAsJsonArray("works")){var row=item.getAsJsonObject();if(row.get("sequence").getAsString().equals("80C3DCFD")&&row.get("work").getAsInt()==2)curve=row.deepCopy();}
        check(curve!=null,"actual held Trick curve found");
        float duration=ByteBuffer.wrap(HexFormat.of().parseHex(curve.get("raw112").getAsString())).order(ByteOrder.LITTLE_ENDIAN).getFloat(20);
        var reads=new AtomicInteger();var deny=new AtomicBoolean();
        NativeHunterSolarKnifeHeldSource.Source source=path->{if(deny.get())throw new AssertionError("held draw reopened source policy");reads.incrementAndGet();return Files.readAllBytes(root.resolve(path.substring(1)));};
        var prepared=NativeHunterSolarKnifeHeldSource.prepare(inputs,works,source);
        check(reads.get()==2,"both policy/provenance files prepared once");deny.set(true);
        inputs.entrySet().clear();works.entrySet().clear(); // runtime cannot decode raw112 or reselect JSON rows.
        NativeHunterSolarKnifeHeldSource.install(prepared);
        for(var entry:expectedTemplates.entrySet()){
            check(Arrays.equals(prepared.receiver(entry.getKey()),entry.getValue()),"prepared receiver preserves original float bits");
            var changed=prepared.receiver(entry.getKey());changed[0]++;
            check(Arrays.equals(prepared.receiver(entry.getKey()),entry.getValue()),"live input vectors cannot mutate shared receiver source");
        }
        for(float ticks:new float[]{0,1,10,20,duration*20,duration*30}){
            float progress=Math.clamp(ticks/20f/duration,0,1);
            var expected=NativeSolarObjectExpressions.evaluate(curve.getAsJsonObject("expression"),Map.of("original_progress_input0",new float[]{progress,progress,progress,progress}));
            check(Arrays.equals(prepared.trick(ticks),expected),"prepared held curve preserves actual action-clock expression result");
        }
        try{prepared.trick(Float.NaN);throw new AssertionError("invalid live action time accepted");}catch(IllegalArgumentException expected){checks++;}
        check(reads.get()==2,"runtime held inputs perform no source I/O or record decoding");
    }
    private static NativeObjectChannels.Expression input(String key){var e=new NativeObjectChannels.Expression();e.op="input";e.kind="object_channel";e.key=key;return e;}
    private static void mechanical(){
        var p=new NativeMechanicalDeformation();p.program="gated_translation";p.units_per_metre=2;p.constants=new float[][]{new float[4],new float[4],new float[4]};
        p.expressions=Map.of("0",input("direction"),"1",input("gate"));
        var mesh=new NativeMechanicalDeformation.Mesh();p.meshes=Map.of("actual_bone",mesh);p.prepare();
        float[] source={3,5,7,.1f,.2f,0,1,0,11,13,17,.3f,.4f,1,0,0};var original=source.clone();var binding=p.bind("actual_bone",source);
        var neutral=Map.of("direction",new float[]{1,2,3,0},"gate",new float[4]);
        check(binding.apply(neutral)==source,"neutral binding returns the original array without scanning/copying vertices");
        try{binding.apply(Map.of("gate",new float[4]));throw new AssertionError("neutral state skipped real dynamic expression input");}catch(NullPointerException expected){checks++;}
        check(binding.apply(Map.of("direction",new float[4],"gate",new float[]{1,0,0,0}))==source,"zero live translation returns before the vertex loop");
        var actual=binding.apply(Map.of("direction",new float[]{1,2,3,0},"gate",new float[]{1,0,0,0}));
        check(actual!=source,"nonzero live translation produces independent output");
        check(actual[0]==7&&actual[1]==-1&&actual[2]==5&&actual[8]==15&&actual[9]==7&&actual[10]==15,"original source-axis translation and units preserved");
        for(int i=0;i<source.length;i++)if(i%8>=3)check(actual[i]==source[i],"translation preserves UV and normal attributes");
        check(Arrays.equals(source,original),"deformation never replaces or mutates resource geometry");
        check(p.bind("unowned_bone",source)==null,"foreign bone does not acquire a mechanical program");
    }
    private static int[] actualMechanical(Path root)throws Exception{
        int profiles=0,meshes=0,vertices=0;
        try(var paths=Files.walk(root.resolve("assets"))){
            for(var file:paths.filter(Files::isRegularFile).filter(p->p.getFileName().toString().endsWith("_thermal_parts.json")).toList()){
                NativeThermalWeaponParts.Profile profile;try(var reader=Files.newBufferedReader(file)){profile=NativeThermalWeaponParts.read(reader);}profiles++;
                if(profile.deformations==null)continue;
                // The source coordinates belong only to this offline fixture.
                var deform=JsonParser.parseString(Files.readString(file)).getAsJsonObject().getAsJsonArray("deformations");
                for(int j=0;j<profile.deformations.length;j++){
                    var program=profile.deformations[j];
                    var authored=deform.get(j).getAsJsonObject().getAsJsonObject("meshes");
                    for(var bone:program.meshes.keySet()){
                        var points=authored.getAsJsonObject(bone).getAsJsonArray("positions");
                        var source=new float[points.size()*8];
                        for(int i=0;i<points.size();i++){
                            for(int lane=0;lane<3;lane++)source[i*8+lane]=points.get(i).getAsJsonArray().get(lane).getAsFloat();
                            source[i*8+6]=1;
                        }
                        check(program.bind(bone,source).program()==program,"actual mesh selects its owning program");
                        meshes++;vertices+=points.size();
                    }
                }
            }
        }
        check(profiles>0&&meshes>0&&vertices>0,"actual mechanical definitions covered");return new int[]{profiles,meshes,vertices};
    }
    public static void main(String[] args)throws Exception{
        if(args.length!=1)throw new IllegalArgumentException("src/main/resources");var root=Path.of(args[0]);knife(root);mechanical();var counts=actualMechanical(root);
        System.out.println("NativeHeldAndMechanicalPreparationChecks PASS checks="+checks+" actual_thermal_profiles="+counts[0]+" actual_mechanical_meshes="+counts[1]+" source_vertices="+counts[2]+" render_IO=0 actual_client=false");
    }
}
