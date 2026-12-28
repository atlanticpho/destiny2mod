package com.atlanticpho.destiny2mod.client.render;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.sun.management.ThreadMXBean;
import java.lang.management.ManagementFactory;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

/** Runs the production lazy holder against current production sampler records.
 * No texture upload, OpenGL, client launch, or substitute effect resources.
 */
public final class NativeEffectSamplerBindingChecks {
    private record SamplerKey(List<String> levels,boolean srgb,List<Float> lod,
                              int anisotropy,List<Boolean> wrap) {}
    private static volatile int sink;

    private static SamplerKey key(JsonObject source) {
        var levels=new ArrayList<String>();
        for(var mip:source.getAsJsonArray("mips")){
            var id=mip.getAsJsonObject().get("texture").getAsString().split(":",2);
            levels.add(id[0]+":textures/"+id[1]+".png");
        }
        var lod=new ArrayList<Float>();for(var value:source.getAsJsonArray("lod"))lod.add(value.getAsFloat());
        var wrap=new ArrayList<Boolean>();for(var value:source.getAsJsonArray("wrap"))wrap.add(value.getAsBoolean());
        return new SamplerKey(List.copyOf(levels),source.get("srgb").getAsBoolean(),List.copyOf(lod),1,List.copyOf(wrap));
    }

    public static void main(String[] args)throws Exception {
        var holders=new ArrayList<NativeEffectSamplerBindings<JsonObject,SamplerKey>>();
        var calls=new AtomicInteger();int profiles=0,layers=0,slots=0;
        try(var files=Files.list(Path.of(args[0]).resolve("destiny2_gunpack/native"))){
            for(var file:files.filter(p->p.toString().endsWith("_projectile_effects.json")||p.toString().endsWith("_beam_effects.json")).sorted().toList()){
                boolean beam=file.toString().endsWith("_beam_effects.json");profiles++;
                var profile=JsonParser.parseString(Files.readString(file)).getAsJsonObject();
                for(var value:profile.getAsJsonArray("layers")){
                    var layer=value.getAsJsonObject();layers++;
                    JsonObject[] sources;
                    if(layer.has("textures")){
                        var array=layer.getAsJsonArray("textures");sources=new JsonObject[array.size()];
                        for(int i=0;i<sources.length;i++)sources[i]=array.get(i).getAsJsonObject();
                    }else sources=new JsonObject[]{layer.getAsJsonObject("texture")};
                    // The renderer's primary beam sampler is the explicit texture,
                    // including when it differs from the array's first element.
                    if(beam)sources[0]=layer.getAsJsonObject("texture");
                    var bindings=new NativeEffectSamplerBindings<>(sources,source->{calls.incrementAndGet();return key(source);});
                    if(bindings.resolutions()!=0)throw new AssertionError("Eager sampler resolution");
                    for(int i=0;i<sources.length;i++){
                        var expected=key(sources[i]);var actual=bindings.get(i);
                        if(!expected.equals(actual)||bindings.get(i)!=actual)throw new AssertionError("Sampler changed or not retained");
                    }
                    if(bindings.resolutions()!=sources.length)throw new AssertionError("Not exactly once per slot");
                    slots+=sources.length;holders.add(bindings);
                }
            }
        }
        if(profiles!=36||holders.isEmpty()||calls.get()!=slots)throw new AssertionError("Current production profile coverage changed");

        // A fresh profile after reload must resolve anew. Source-array mutation
        // outside the holder must not change the retained profile's inputs.
        String[] source={"old"};var isolated=new NativeEffectSamplerBindings<>(source,String::toUpperCase);
        source[0]="new";if(!"OLD".equals(isolated.get(0)))throw new AssertionError("Mutable source-array leak");
        var reloaded=new NativeEffectSamplerBindings<>(source,String::toUpperCase);
        if(!"NEW".equals(reloaded.get(0)))throw new AssertionError("Reload inherited stale binding");
        var failures=new AtomicInteger();var retried=new NativeEffectSamplerBindings<>(source,s->{if(failures.getAndIncrement()==0)throw new IllegalStateException("upload failed");return s;});
        try{retried.get(0);throw new AssertionError("Failure swallowed");}catch(IllegalStateException expected){}
        if(retried.resolutions()!=0||!"new".equals(retried.get(0))||retried.resolutions()!=1)throw new AssertionError("Failed resolution cached");

        // Warm and measure the actual production holder only. This is a JVM
        // allocation control, not an FPS/GPU benchmark or an old exporter path.
        var hot=holders.getFirst();int iterations=2_000_000,checksum=0;
        for(int i=0;i<iterations;i++)checksum+=System.identityHashCode(hot.get(0));sink=checksum;
        var bean=(ThreadMXBean)ManagementFactory.getThreadMXBean();
        if(!bean.isThreadAllocatedMemoryEnabled())bean.setThreadAllocatedMemoryEnabled(true);
        long thread=Thread.currentThread().threadId(),before=bean.getThreadAllocatedBytes(thread),start=System.nanoTime();
        for(int i=0;i<iterations;i++)checksum+=System.identityHashCode(hot.get(0));
        long elapsed=System.nanoTime()-start,allocated=bean.getThreadAllocatedBytes(thread)-before;sink=checksum;
        if(allocated>1024||calls.get()!=slots)throw new AssertionError("Warm holder allocates or resolves again: "+allocated);
        System.out.printf(java.util.Locale.ROOT,"{\"status\":\"PASS\",\"current_profiles\":%d,\"layers\":%d,\"sampler_slots\":%d,\"resolver_calls\":%d,\"warm_gets\":%d,\"warm_allocated_bytes\":%d,\"warm_ns_per_get\":%.3f,\"lazy_reload_failure_controls\":true,\"fps_or_gpu_claim\":false}%n",profiles,layers,slots,calls.get(),iterations,allocated,(double)elapsed/iterations);
    }
}
