package com.atlanticpho.destiny2mod.client.animation.statemachine;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Function;
import net.minecraft.resources.ResourceLocation;

/** Real display -> profile -> binary dependency test. Controllers and grid
 * sampling run after the input provider is closed to further reads. */
public final class NativeThermalDefinitionCheck {
    private static void check(boolean value,String why){if(!value)throw new AssertionError(why);}
    private static Path path(Path assets,String resource){var id=ResourceLocation.parse(resource);return assets.resolve(id.getNamespace()).resolve(id.getPath());}
    private static JsonObject json(Path assets,String resource){try{return JsonParser.parseString(Files.readString(path(assets,resource))).getAsJsonObject();}catch(Exception error){throw new IllegalStateException(resource,error);}}
    private static Object field(Object owner,String name)throws Exception{var field=owner.getClass().getDeclaredField(name);field.setAccessible(true);return field.get(owner);}

    public static void main(String[] args)throws Exception{
        Path assets=Path.of(args[0]);String displayId=args[1];var display=json(assets,displayId);
        String profileId=GunAnimationStateMachines.nativeProfileReference(display.get("state_machine").getAsString(),display.getAsJsonObject("state_machine_param"));
        check(profileId!=null,"Display does not reference a native runtime");var id=ResourceLocation.parse(profileId);
        var document=json(assets,id.getNamespace()+":native/"+id.getPath()+"_runtime.json");
        check(document.has("current_thermal_complete"),"Actual referenced profile has no thermal grids");
        var bundle=document.getAsJsonObject("current_thermal_complete");var frozen=new AtomicBoolean();var reads=new AtomicInteger();
        Function<String,byte[]> payloads=resource->{
            check(!frozen.get(),"Thermal runtime reopened a source payload");reads.incrementAndGet();
            try{return Files.readAllBytes(path(assets,resource));}catch(Exception error){throw new IllegalStateException(resource,error);}
        };
        NativeControlPosePlayer.Resources curves=(location)->new NativeControlClip(json(assets,location));
        var prepared=NativeProgressiveDefinitions.prepareGeneration(Map.of(displayId,display),Map.of(),
            selected->{check(selected.equals(profileId),"Prepared an unrelated profile");return document;},(gun,source)->null,curves,payloads);
        var definition=prepared.firstPerson().get(profileId).profile().thermalComplete;
        check(definition!=null&&reads.get()==bundle.getAsJsonArray("grids").size(),"Referenced grids were not completely prepared");
        int preparedReads=reads.get();frozen.set(true);
        var first=new NativeThermalCompletePoses(definition);var second=new NativeThermalCompletePoses(definition);
        check(field(first,"grids")==field(second,"grids"),"Instances duplicated immutable grids");
        check(field(first,"filtered")!=field(second,"filtered")&&field(first,"velocity")!=field(second,"velocity"),"Instances share mutable thermal state");
        var grids=(Map<?,?>)field(first,"grids");long components=0;
        for(var element:bundle.getAsJsonArray("grids")){
            var row=element.getAsJsonObject();var grid=grids.get(row.get("name").getAsString());
            var sample=grid.getClass().getDeclaredMethod("sample",Map.class);sample.setAccessible(true);
            var bytes=Files.readAllBytes(path(assets,row.get("resource").getAsString()));var raw=ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN).asFloatBuffer();
            int bones=row.getAsJsonArray("bones").size();
            for(float endpoint:new float[]{0,1}){
                var inputs=new HashMap<String,Float>();row.getAsJsonObject("axes").keySet().forEach(axis->inputs.put(axis,endpoint));
                var actual=(float[][])sample.invoke(grid,inputs);int point=endpoint==0?0:row.get("points").getAsInt()-1;
                for(int bone=0;bone<bones;bone++)for(int channel=0;channel<10;channel++){
                    check(Float.floatToIntBits(actual[bone][channel])==Float.floatToIntBits(raw.get((point*bones+bone)*10+channel)),"Prepared grid changed an original source knot");components++;
                }
            }
        }
        check(reads.get()==preparedReads,"Sampling performed deferred resource I/O");frozen.set(false);
        var next=NativeProgressiveDefinitions.prepareGeneration(Map.of(displayId,display),Map.of(),selected->document,(gun,source)->null,curves,payloads);
        check(next.firstPerson().get(profileId).profile().thermalComplete!=definition,"Reload retained previous definition owner");
        var corrupt=(Function<String,byte[]>)(resource->{var bytes=payloads.apply(resource);bytes[0]^=1;return bytes;});
        try{NativeProgressiveDefinitions.prepareGeneration(Map.of(displayId,display),Map.of(),selected->document,(gun,source)->null,curves,corrupt);throw new AssertionError("Changed payload survived preparation");}
        catch(IllegalArgumentException expected){}
        System.out.println("PASS actual display/profile thermal grids="+grids.size()+" source_knot_components="+components+"; controllers share prepared inputs and keep separate state; no sample I/O; reload and corrupt-input checks");
    }
}
