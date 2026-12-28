package com.atlanticpho.destiny2mod.client.render;

import com.google.gson.JsonParser;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceProvider;

/** Reload handoff, shader identity and scratch lifetime without a GL context. */
public final class NativeSolarPreparedShaderChecks {
    private static void check(boolean ok){if(!ok)throw new AssertionError();}
    private static Object field(Object instance,String name)throws Exception{
        var f=instance.getClass().getDeclaredField(name);
        f.setAccessible(true);
        return f.get(instance);
    }
    private static void expressions(){
        var defaults=JsonParser.parseString("[[0,0,0,0]]").getAsJsonArray();
        var program=JsonParser.parseString("""
            {"outputs":{"0":{"type":"vec4","expression":{"op":"mad","args":[
                {"op":"multiply","args":[{"op":"input","kind":"vec4","key":"x"},{"op":"input","kind":"vec4","key":"y"}]},
                {"op":"add","args":[{"op":"input","kind":"vec4","key":"y"},{"op":"input","kind":"vec4","key":"x"}]},
                {"op":"negate","arg":{"op":"input","kind":"vec4","key":"x"}}]}}}}
            """).getAsJsonObject();
        var compiled=NativeSolarSourceTfx.prepare(defaults,program);
        var x=new float[]{1,2,-3,4};var y=new float[]{2,3,4,5};
        var providers=Map.of("vec4:x",x,"vec4:y",y);
        var first=NativeSolarSourceTfx.bind(compiled,providers,null);
        try{NativeSolarSourceTfx.bind(compiled,Map.of(),null);throw new AssertionError();}
        catch(IllegalArgumentException expected){check(expected.getMessage().contains("provider"));}
        var nested=new HashMap<String,float[]>(providers){
            @Override public float[] get(Object key){
                NativeSolarSourceTfx.bind(compiled,Map.of("vec4:x",y,"vec4:y",y),null);
                return super.get(key);
            }
        };
        var second=NativeSolarSourceTfx.bind(compiled,nested,null);
        for(int i=0;i<4;i++)check(first[i]==x[i]*y[i]*(x[i]+y[i])-x[i]);
        check(first!=second&&Arrays.equals(first,second));
        second[0]=0;
        check(Arrays.equals(first,NativeSolarSourceTfx.bind(compiled,providers,null)));
    }
    @SuppressWarnings("unchecked")
    public static void main(String[] args)throws Exception{
        expressions();
        Path root=Path.of(args[0]);
        Map<String,Integer> counts=new HashMap<>();
        ResourceProvider provider=id->{
            Path path=root.resolve(id.getNamespace()).resolve(id.getPath());
            if(!Files.isRegularFile(path))return Optional.empty();
            return Optional.of(new Resource(null,()->{
                counts.merge(id.toString(),1,Integer::sum);
                return Files.newInputStream(path);
            }));
        };
        var first=NativeSolarSourceAssets.read(provider);
        first.prepareFlareShaders();
        var source=first.shaderSources;
        var entries=(Map<Object,Object>)field(source,"entries");
        check(entries.size()>1);
        var cpuRows=(Map<String,com.google.gson.JsonObject>)field(first,"cpus");
        String tag=cpuRows.keySet().iterator().next();
        var cpu=first.cpu(tag);
        var deps=first.installation();
        // No GPU links took place. No prepared candidate is an installed program.
        check(deps.shaders().entries().isEmpty()&&source.characters()==0);
        counts.clear();
        var next=NativeSolarSourceAssets.read(provider);
        next.prepareInstallation(deps);
        var before=next.resourceSnapshot();
        var updated=next.cpu(tag);
        check(before.equals(next.resourceSnapshot()));
        check(updated!=cpu&&field(updated,"program")!=field(cpu,"program"));
        var binary=cpu.originalSource();
        check(Arrays.equals(updated.originalSource(),binary));
        binary[0]^=1;
        check(updated.originalSource()[0]!=binary[0]);
        for(String attr:List.of("source","AST"))
            check(counts.get(cpuRows.get(tag).getAsJsonObject(attr).get("resource").getAsString())==1);
        next.prepareFlareShaders();
        check(next.shaderSources.adaptations()==source.adaptations());
        check(next.installation().shaders().entries().isEmpty());
        System.out.println("PASS loose shader retirement, independent CPU replay and reentrant TFX");
    }
}
