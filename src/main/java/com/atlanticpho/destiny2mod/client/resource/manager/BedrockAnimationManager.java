package com.atlanticpho.destiny2mod.client.resource.manager;


import com.atlanticpho.destiny2mod.client.animation.BedrockAnimationReader;
import com.atlanticpho.destiny2mod.client.animation.ObjectAnimation;
import java.util.List;
import com.atlanticpho.destiny2mod.resource.manager.StreamingJsonDataManager;
import com.atlanticpho.destiny2mod.client.resource.pojo.display.gun.GunDisplay;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import net.minecraft.resources.FileToIdConverter;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;

/** The display's animation/default_animation are the runtime lookup roots. */
public final class BedrockAnimationManager extends StreamingJsonDataManager<List<ObjectAnimation.Template>> {
    private static final FileToIdConverter ANIMATIONS = new FileToIdConverter("animations", ".animation.json");

    public BedrockAnimationManager() {
        super(reader -> BedrockAnimationReader.read(reader).stream().map(ObjectAnimation.Template::new).toList(),
                ANIMATIONS, "BedrockAnimationLoader", true);
    }

    @Override
    protected List<ObjectAnimation.Template> decode(Resource resource,java.io.Reader reader) {
        if(!"mod/destiny2mod".equals(resource.sourcePackId()))return super.decode(resource,reader);
        return BedrockAnimationReader.readBundled(reader).stream().map(ObjectAnimation.Template::new).toList();
    }

    Generation<List<ObjectAnimation.Template>> prepareDisplayed(ResourceManager manager, Iterable<GunDisplay> displays) {
        Set<ResourceLocation> referenced = new HashSet<>();
        for (var display : displays) {
            if (display.getAnimationLocation() == null) continue;
            referenced.add(display.getAnimationLocation());
            if (display.getDefaultAnimation() != null) referenced.add(display.getDefaultAnimation());
        }
        Map<ResourceLocation, Resource> resources = new LinkedHashMap<>();
        for (var id : referenced) {
            var file = ANIMATIONS.idToFile(id);
            var source=manager.getResource(file);
            if(source.isPresent())resources.put(file,source.get());
        }
        return prepareResources(resources);
    }

    void publish(Generation<List<ObjectAnimation.Template>> generation, ResourceManager manager,
                 net.minecraft.util.profiling.ProfilerFiller profiler) {
        apply(generation, manager, profiler);
    }
}
