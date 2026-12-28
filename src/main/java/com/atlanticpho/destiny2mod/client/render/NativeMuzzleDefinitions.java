package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.resource.manager.ResourceNumbers;

import com.atlanticpho.destiny2mod.client.NativeResourceIndex;
import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.google.gson.Gson;
import java.io.Reader;
import java.util.Arrays;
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

/** Pure source muzzle definitions, owned by the resource generation rather
 * than the first weapon draw. Shader targets and shot state have other owners. */
@EventBusSubscriber(modid=Destiny2Mod.MODID,value=Dist.CLIENT,bus=EventBusSubscriber.Bus.MOD)
public final class NativeMuzzleDefinitions extends SimplePreparableReloadListener<NativeMuzzleDefinitions.Prepared> {
    private static final String DIRECTORY="native/",SUFFIX="_muzzle_flash.json";
    private static volatile Prepared current=new Prepared(Map.of(),Map.of(),0,0);

    /** DTO graphs are exclusively built here and borrowed read-only by both
     * muzzle consumers. sample/evaluate results and all shot state are separate. */
    static final class Prepared {
        private final Map<ResourceLocation,NativeMuzzleFlash.Profile> profiles;
        private final Map<ResourceLocation,String> rejected;
        private final long prepareNanos,layers;
        private Prepared(Map<ResourceLocation,NativeMuzzleFlash.Profile> profiles,Map<ResourceLocation,String> rejected,
                         long prepareNanos,long layers){
            this.profiles=Map.copyOf(profiles);this.rejected=Map.copyOf(rejected);
            this.prepareNanos=prepareNanos;this.layers=layers;
        }
    }

    @SubscribeEvent public static void register(RegisterClientReloadListenersEvent event){
        event.registerReloadListener(new NativeMuzzleDefinitions());
    }
    static NativeMuzzleFlash.Profile profile(ResourceLocation id){return current.profiles.get(id);}


    private static final String LINKS="_muzzle_links.json";
    private record Binding(String definition,int index,int node,String view,String particle,String material,
                           Float minimum_gain){
        boolean matches(NativeMuzzleFlash.Layer layer){
            return index==layer.node && view.equals(layer.view) && particle.equals(layer.particle)
                && material.equals(layer.material);
        }
    }
    record Bindings(int schema,float units_per_metre,Binding[] links,NativeMuzzleFlash.Layer[] layers){}
    private static NativeMuzzleFlash.Profile bind(Bindings data,String namespace,Map<ResourceLocation,NativeMuzzleFlash.Profile> compiled){
        if(data.schema!=1||!Float.isFinite(data.units_per_metre)||data.units_per_metre<=0||data.links.length==0)
            throw new IllegalArgumentException("Invalid muzzle bindings");
        var output=new NativeMuzzleFlash.Profile();
        output.units_per_metre=data.units_per_metre;output.schema=1;
        var used=new java.util.HashSet<Integer>();
        int i=0;
        // A local ordinary flash can coexist with conditional links. Only
        // source tracks are shared. Each binding owns its mask pool and gate.
        if(data.layers!=null){
            output.layers=data.layers;
            for(var layer:data.layers)if(layer.node<0||!used.add(layer.node))
                throw new IllegalArgumentException("Duplicate sequence work "+layer.node);
            i=data.layers.length;
            output.layers=Arrays.copyOf(data.layers,i+data.links.length);
        }else output.layers=new NativeMuzzleFlash.Layer[data.links.length];
        for(var link:data.links){
            var source=compiled.get(ResourceLocation.fromNamespaceAndPath(namespace,link.definition));
            if(source==null||link.node<0||!used.add(link.node))throw new IllegalArgumentException("Unresolved muzzle source "+link);
            NativeMuzzleFlash.Layer layer=null;
            for(var candidate:source.layers)if(link.matches(candidate)){layer=candidate;break;}
            if(layer==null)throw new IllegalArgumentException("Incompatible muzzle source "+link);
            var bound=layer.atNode(link.node);
            // Threshold belongs to the destination sequence, not the shared shader.
            bound.minimum_gain=link.minimum_gain==null?0:link.minimum_gain;
            if(!Float.isFinite(bound.minimum_gain)||bound.minimum_gain!=0&&bound.gain_channel==null)
                throw new IllegalArgumentException("Missing input for muzzle gate");
            output.layers[i++]=bound;
        }
        return output;
    }

    @Override protected Prepared prepare(ResourceManager resources,ProfilerFiller profiler){
        long started=System.nanoTime(),layers=0;
        var profiles=new LinkedHashMap<ResourceLocation,NativeMuzzleFlash.Profile>();
        var rejected=new LinkedHashMap<ResourceLocation,String>();
        var curves=new EffectCurveReader(resources,"muzzle");
        // Pack priority is resolved by ResourceManager. An invalid optional top
        // resource stays absent; a lower-priority definition is never revived.
        for(var entry:NativeResourceIndex.json(resources,id->id.getPath().endsWith(SUFFIX)).entrySet()){
            var source=entry.getKey();
            ResourceLocation id;
            NativeMuzzleFlash.Profile profile;
            try {
                var resource=entry.getValue();
                String path=source.getPath();
                id=ResourceLocation.fromNamespaceAndPath(source.getNamespace(),
                    path.substring(DIRECTORY.length(),path.length()-SUFFIX.length()));
                profile=curves.read(source,resource,NativeMuzzleFlash.Profile.class);
            }catch(Exception error){
                rejected.put(source,error.toString());
                Destiny2Mod.LOGGER.warn("Invalid optional native muzzle profile {}; omitted from this resource generation",source,error);
                continue;
            }
            profiles.put(id,profile);layers+=profile.layers.length;
        }
        // One level only. Neither resource enumeration order nor a cycle can change binding.
        var compiled=Map.copyOf(profiles);
        for(var entry:NativeResourceIndex.json(resources,id->id.getPath().endsWith(LINKS)).entrySet()){
            var source=entry.getKey();
            var path=source.getPath();
            var id=ResourceLocation.fromNamespaceAndPath(source.getNamespace(),
                path.substring(DIRECTORY.length(),path.length()-LINKS.length()));
            if(resources.getResource(id.withPath(DIRECTORY+id.getPath()+SUFFIX)).isPresent())continue;
            NativeMuzzleFlash.Profile profile;
            try{
                profile=bind(curves.read(source,entry.getValue(),Bindings.class),id.getNamespace(),compiled);
            }catch(Exception error){
                rejected.put(source,error.toString());
                Destiny2Mod.LOGGER.warn("Invalid native muzzle links {}",source,error);
                continue;
            }
            profiles.put(id,profile);layers+=profile.layers.length;
        }
        return new Prepared(profiles,rejected,System.nanoTime()-started,layers);
    }

    @Override protected void apply(Prepared prepared,ResourceManager resources,ProfilerFiller profiler){
        current=prepared;
        Destiny2Mod.LOGGER.info("[NativeMuzzleDefinitions] published={}, rejected_optional={}, layers={}, prepare_ms={}",
            prepared.profiles.size(),prepared.rejected.size(),prepared.layers,prepared.prepareNanos*1e-6);
    }
}
