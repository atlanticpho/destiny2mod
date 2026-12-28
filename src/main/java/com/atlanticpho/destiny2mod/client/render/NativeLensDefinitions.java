package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.resource.manager.ResourceNumbers;

import com.atlanticpho.destiny2mod.client.NativeResourceIndex;
import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.google.gson.Gson;
import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimplePreparableReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterClientReloadListenersEvent;

/** Resource-owned, CPU-only lens definitions. Shader and draw owners are separate. */
@EventBusSubscriber(modid=Destiny2Mod.MODID,value=Dist.CLIENT,bus=EventBusSubscriber.Bus.MOD)
public final class NativeLensDefinitions extends SimplePreparableReloadListener<NativeLensDefinitions.Prepared> {
    private static final String DIRECTORY="native/",SUFFIX="_lens.json";
    private static final Gson GSON=ResourceNumbers.arrays(new com.google.gson.GsonBuilder()).create();
    private static volatile Prepared current=new Prepared(Map.of(),Map.of(),new NativeBowCubeTexture.Batch());

    /** Gson DTOs are exclusively created here and borrowed read-only by the
     * render package. Mutable per-actor graphs and draw constants own their
     * state separately. Authored cube pixels belong to this definition generation. */
    static final class Prepared {
        private final Map<ResourceLocation,NativeLensRenderer.Profile> profiles;
        private final Map<ResourceLocation,String> rejected;
        private final NativeBowCubeTexture.Batch cubes;
        private Prepared(Map<ResourceLocation,NativeLensRenderer.Profile> profiles,Map<ResourceLocation,String> rejected,NativeBowCubeTexture.Batch cubes){
            this.cubes=cubes;
            this.profiles=Map.copyOf(profiles);this.rejected=Map.copyOf(rejected);
        }
    }
    @SubscribeEvent public static void register(RegisterClientReloadListenersEvent event){
        event.registerReloadListener(new NativeLensDefinitions());
    }
    static NativeLensRenderer.Profile profile(ResourceLocation id){return current.profiles.get(id);}

    static void uploadCubes(java.util.Collection<NativeBowCubeTexture.Source> sources){current.cubes.upload(sources);}
    static void closeCubes(){current.cubes.close();}

    // Lens authored curves and tangent rows are read-only after validation.
    // Share equal values within the new resource batch, never GL or frame state.
    private static final class Tables {
        private final it.unimi.dsi.fastutil.objects.ObjectOpenCustomHashSet<float[]> rows=
                new it.unimi.dsi.fastutil.objects.ObjectOpenCustomHashSet<>(it.unimi.dsi.fastutil.floats.FloatArrays.HASH_STRATEGY);
        void share(float[][] data){
            if(data!=null)for(int i=0;i<data.length;i++)if(data[i]!=null)data[i]=rows.addOrGet(data[i]);
        }
        void share(NativeLensRenderer.Layer layer){
            layer.ads_gain=rows.addOrGet(layer.ads_gain);
            share(layer.cbuffer);
            share(layer.source_gear_constants);
            if(layer.tangents!=null)layer.tangents.values().forEach(this::share);
            if(layer.dynamic_constants!=null)layer.dynamic_constants.values().forEach(this::share);
            if(layer.rounds_loaded_constants!=null)layer.rounds_loaded_constants.values().forEach(this::share);
        }
    }
    @Override protected Prepared prepare(ResourceManager resources,ProfilerFiller profiler){
        var tables=new Tables();
        var cubes=new NativeBowCubeTexture.Batch();
        var profiles=new LinkedHashMap<ResourceLocation,NativeLensRenderer.Profile>();
        var rejected=new LinkedHashMap<ResourceLocation,String>();
        // ResourceManager resolves pack priority before parsing. A malformed
        // optional override remains absent, rather than reviving a lower pack.
        for(var entry:NativeResourceIndex.json(resources,id->id.getPath().endsWith(SUFFIX)).entrySet()){
            var source=entry.getKey();
            try{
                String path=source.getPath();
                var id=ResourceLocation.fromNamespaceAndPath(source.getNamespace(),
                    path.substring(DIRECTORY.length(),path.length()-SUFFIX.length()));
                NativeLensRenderer.Profile profile;
                try(var reader=entry.getValue().openAsReader()){
                    profile=GSON.fromJson(reader,NativeLensRenderer.Profile.class);
                }
                NativeLensRenderer.prepare(profile);
                for(var layer:profile.layers){
                    if(layer.cubeSource!=null)cubes.add(resources,layer.cubeSource);
                    if(SourceOpaquePbrAtlas.supports(layer))SourceOpaquePbrAtlas.compileInputs(layer);
                    tables.share(layer);
                }
                profiles.put(id,profile);
            }catch(IOException|RuntimeException error){
                rejected.put(source,error.toString());
                Destiny2Mod.LOGGER.warn("Invalid optional native lens profile {}; omitted from this resource generation",source,error);
            }
        }
        return new Prepared(profiles,rejected,cubes);
    }
    @Override protected void apply(Prepared prepared,ResourceManager resources,ProfilerFiller profiler){
        var previous=current;current=prepared;previous.cubes.close();
        Destiny2Mod.LOGGER.info("[NativeLensDefinitions] published={}, rejected_optional={}",prepared.profiles.size(),prepared.rejected.size());
    }
}
