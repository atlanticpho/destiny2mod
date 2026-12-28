package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.client.NativeResourceIndex;
import com.atlanticpho.destiny2mod.Destiny2Mod;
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

/** Static mechanical geometry programs and firing-provider expressions share a
 * resource generation. Their live vent clocks, owners and shots do not. */
@EventBusSubscriber(modid=Destiny2Mod.MODID,value=Dist.CLIENT,bus=EventBusSubscriber.Bus.MOD)
public final class NativeWeaponDynamicDefinitions extends SimplePreparableReloadListener<NativeWeaponDynamicDefinitions.Prepared> {
    private static volatile Prepared current=new Prepared(Map.of(),Map.of(),Map.of());
    record Prepared(Map<ResourceLocation,NativeThermalWeaponParts.Profile> thermal,
                    Map<ResourceLocation,NativeMaterialFiringInput.Definition> firing,
                    Map<ResourceLocation,String> rejected){
        Prepared {thermal=Map.copyOf(thermal);firing=Map.copyOf(firing);rejected=Map.copyOf(rejected);}
    }
    @SubscribeEvent public static void register(RegisterClientReloadListenersEvent event){event.registerReloadListener(new NativeWeaponDynamicDefinitions());}
    static NativeThermalWeaponParts.Profile thermal(ResourceLocation gun){return gun==null?null:current.thermal.get(gun);}
    static NativeMaterialFiringInput.Definition firing(ResourceLocation gun){return gun==null?null:current.firing.get(gun);}
    @Override protected Prepared prepare(ResourceManager resources,ProfilerFiller profiler){
        var thermal=new LinkedHashMap<ResourceLocation,NativeThermalWeaponParts.Profile>();
        var firing=new LinkedHashMap<ResourceLocation,NativeMaterialFiringInput.Definition>();
        var rejected=new LinkedHashMap<ResourceLocation,String>();String suffix="_thermal_parts.json";
        for(var entry:NativeResourceIndex.json(resources,id->id.getPath().endsWith(suffix)).entrySet()){
            var source=entry.getKey();var path=source.getPath();
            try(var reader=entry.getValue().openAsReader()){
                var id=ResourceLocation.fromNamespaceAndPath(source.getNamespace(),path.substring("native/".length(),path.length()-suffix.length()));
                thermal.put(id,NativeThermalWeaponParts.read(reader));
            }catch(Exception error){rejected.put(source,error.toString());Destiny2Mod.LOGGER.error("Invalid source thermal parts {}",source,error);}
        }
        for(var entry:resources.listResources("native_material_firing",id->id.getPath().endsWith(".json")).entrySet()){
            var source=entry.getKey();var path=source.getPath();
            try(var reader=entry.getValue().openAsReader()){
                var id=ResourceLocation.fromNamespaceAndPath(source.getNamespace(),path.substring("native_material_firing/".length(),path.length()-".json".length()));
                firing.put(id,NativeMaterialFiringInput.read(reader));
            }catch(Exception error){rejected.put(source,error.toString());Destiny2Mod.LOGGER.error("Invalid native material firing profile {}",source,error);}
        }
        return new Prepared(thermal,firing,rejected);
    }
    @Override protected void apply(Prepared prepared,ResourceManager resources,ProfilerFiller profiler){
        current=prepared;NativeThermalWeaponParts.clear();NativeMaterialFiringInput.clear();
        Destiny2Mod.LOGGER.info("[NativeWeaponDynamicDefinitions] thermal={}, firing={}, rejected_optional={}",prepared.thermal.size(),prepared.firing.size(),prepared.rejected.size());
    }
}
