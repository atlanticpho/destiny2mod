package com.atlanticpho.destiny2mod.client.render;

import com.google.gson.*;
import java.nio.file.*;
import java.util.*;

/** Executes the production scoped state and its actual view identity key. */
public final class NativeMaterialScopeChecks {
    private static int checks;
    private static double maximumError;
    private static void check(boolean value,String message){checks++;if(!value)throw new AssertionError(message);}
    private static void close(float value,float expected,String message){maximumError=Math.max(maximumError,Math.abs(value-expected));check(Math.abs(value-expected)<2e-6,message+": "+value+" != "+expected);}
    private static float value(Map<String,float[]> output){return output.get("64590948")[0];}
    public static void main(String[] args)throws Exception{
        var gson=new Gson();var graph=gson.fromJson(Files.readString(Path.of(args[0])),NativeMaterialObjectScope.Graph.class);
        graph.validate();var fp=new NativeMaterialObjectScope.State(graph);var world=new NativeMaterialObjectScope.State(graph);
        close(value(fp.step(42,0,1f/60,0)),0,"HIP initializes neutral");
        for(int n=1;n<=8;n++){
            close(value(fp.step(42,0,1f/60,1)),Math.min(1,n*8f/60),"Original rise step "+n);
            close(value(world.step(1,1,1f/60,0)),0,"World does not receive first-person ADS "+n);
        }
        for(int n=1;n<=24;n++)close(value(fp.step(42,0,1f/60,0)),Math.max(0,1-n*2.5f/60),"Original release step "+n);
        var fractional=new NativeMaterialObjectScope.State(graph);
        for(int n=0;n<4;n++)fractional.step(0,0,1f/60,.37f);
        close(value(fractional.step(0,0,0,.37f)),.37f,"Fractional ADS is preserved");
        var a=new NativeMaterialObjectScope.State(graph);var b=new NativeMaterialObjectScope.State(graph);
        for(int n=0;n<90;n++){
            float aim=n<30?.6f:0;
            var av=a.step(0,0,1f/60,aim);var bv=b.step(90,1,1f/60,aim);
            close(value(av),value(bv),"Ammo/firing do not substitute the original parent input");
            var snapshot=a.snapshot();var source=snapshot.get(graph.objects[0].id).get("64590948");var imported=snapshot.get(graph.objects[1].id).get("64590948");
            close(source[0],imported[0],"Original namespace copies this step's interpolated output");
            av.get("64590948")[0]=999;source[0]=888;
            close(value(a.step(0,0,0,aim)),value(bv),"Returned values/snapshots cannot mutate source state");
        }
        close(value(new NativeMaterialObjectScope.State(graph).step(0,0,1f/60,0)),0,"New instance never inherits ADS state");
        var view=NativeMaterialObjectScope.class.getDeclaredMethod("view",NativeMaterialObjectScope.Graph.class,boolean.class);view.setAccessible(true);
        check(!view.invoke(null,graph,true).equals(view.invoke(null,graph,false)),"FP and world actual session keys are distinct");
        var control=gson.fromJson(Files.readString(Path.of(args[1])),JsonObject.class).getAsJsonArray("layers").asList().stream().map(JsonElement::getAsJsonObject).filter(x->x.has("gear_variant")&&x.get("gear_variant").getAsInt()==56).findFirst().orElseThrow();
        var firing=gson.fromJson(control.getAsJsonObject("object_scope"),NativeMaterialObjectScope.Graph.class);firing.validate();
        check(view.invoke(null,firing,true).equals(view.invoke(null,firing,false)),"Existing firing scope still evaluates once per object step");
        var bad=gson.fromJson(gson.toJson(graph),NativeMaterialObjectScope.Graph.class);bad.objects[0].engine_inputs=Map.of("64590948","mc_fp_iron_sight");
        boolean rejected=false;try{bad.validate();}catch(IllegalArgumentException expected){rejected=true;}check(rejected,"Host ADS cannot be reassigned to arbitrary output key");
        System.out.println(gson.toJson(Map.of("status","passed","checks",checks,"maximum_error",maximumError,"source_rise",8,"source_fall",2.5,"client_visual_verified",false)));
    }
}
