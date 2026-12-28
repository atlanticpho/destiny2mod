package com.atlanticpho.destiny2mod.client.render;

import java.io.IOException;
import java.lang.ref.WeakReference;
import java.util.WeakHashMap;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.ResourceProvider;
import net.minecraft.server.packs.resources.SimplePreparableReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;

/**
 * The vanilla shader listener applies before mod listeners, but after every
 * preparation has reached the MC reload barrier. The barrier holds the CPU
 * result strongly until our apply. The table only transports it to the earlier
 * shader callback for the exact same pack manager. Aborted generations cannot
 * retain either a manager or an asset graph here.
 */
abstract class PreparedShaderInputs<T> extends SimplePreparableReloadListener<T> {
    private final WeakHashMap<ResourceManager,WeakReference<T>> prepared=new WeakHashMap<>();

    protected abstract T load(ResourceManager manager,ProfilerFiller profiler);

    @Override protected final T prepare(ResourceManager manager,ProfilerFiller profiler){
        var inputs=load(manager,profiler);
        synchronized(prepared){prepared.put(manager,new WeakReference<>(inputs));}
        return inputs;
    }

    final T take(ResourceProvider provider)throws IOException{
        var original=provider instanceof GameRenderer.ResourceCache cache?cache.original():provider;
        synchronized(prepared){
            var reference=prepared.remove(original);
            var inputs=reference==null?null:reference.get();
            if(inputs==null)throw new IOException("Missing prepared shader inputs for "+getClass().getName());
            return inputs;
        }
    }

    @Override protected final void apply(T inputs,ResourceManager manager,ProfilerFiller profiler){
        synchronized(prepared){
            if(prepared.remove(manager)==null)installed(inputs);
        }
    }

    protected void installed(T inputs){}
}
