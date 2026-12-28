package com.atlanticpho.destiny2mod.client;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.function.Predicate;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.MultiPackResourceManager;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;

/** The reload creates a new pack manager even for the same set of packs.
 * Share its directory walk, including unopened resources, never streams or parsed documents. */
public final class NativeResourceIndex {
    private static final Map<MultiPackResourceManager,Map<ResourceLocation,Resource>> directories=new WeakHashMap<>();

    private NativeResourceIndex() {}

    // Both listeners enumerate the same very large tree. Keep only the union
    // of their discovery predicates, in pack order, for this pack manager.
    private static final Map<MultiPackResourceManager,Map<ResourceLocation,Resource>> skills=new WeakHashMap<>();
    public static boolean audio(ResourceLocation id){
        String path=id.getPath();
        return path.endsWith(".json")&&path.indexOf("audio",path.lastIndexOf('/')+1)>=0;
    }
    private static boolean controls(ResourceLocation id){
        String path=id.getPath();
        return path.endsWith("_controls.json")||path.endsWith("/aim.json");
    }
    public static Map<ResourceLocation,Resource> skillAudio(ResourceManager manager){
        return skills(manager,NativeResourceIndex::audio);
    }
    public static Map<ResourceLocation,Resource> skillControls(ResourceManager manager){
        return skills(manager,NativeResourceIndex::controls);
    }
    private static Map<ResourceLocation,Resource> skills(ResourceManager manager,Predicate<ResourceLocation> test){
        if(!(manager instanceof MultiPackResourceManager packs))
            return manager.listResources("native_skills",test);
        Map<ResourceLocation,Resource> ids;
        synchronized(skills){
            ids=skills.computeIfAbsent(packs,p->p.listResources("native_skills",
                    id->audio(id)||controls(id)));
        }
        var selected=new LinkedHashMap<ResourceLocation,Resource>();
        ids.forEach((id,resource)->{if(test.test(id))selected.put(id,resource);});
        return selected;
    }

    public static Map<ResourceLocation,Resource> json(ResourceManager manager,Predicate<ResourceLocation> selector){
        if(!(manager instanceof MultiPackResourceManager packs))
            return manager.listResources("native",id->id.getPath().endsWith(".json")&&selector.test(id));
        Map<ResourceLocation,Resource> ids;
        synchronized(directories){
            ids=directories.computeIfAbsent(packs,p->p.listResources("native",id->id.getPath().endsWith(".json")));
        }
        var selected=new LinkedHashMap<ResourceLocation,Resource>();
        ids.forEach((id,resource)->{if(selector.test(id))selected.put(id,resource);});
        return selected;
    }
}
