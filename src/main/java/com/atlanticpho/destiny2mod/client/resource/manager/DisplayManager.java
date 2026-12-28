package com.atlanticpho.destiny2mod.client.resource.manager;

import com.atlanticpho.destiny2mod.client.resource.pojo.display.IDisplay;
import com.atlanticpho.destiny2mod.resource.manager.JsonDataManager;
import com.atlanticpho.destiny2mod.client.render.PreparedTextureImages;
import com.atlanticpho.destiny2mod.client.resource.pojo.display.ammo.AmmoDisplay;
import com.atlanticpho.destiny2mod.client.resource.pojo.display.attachment.AttachmentDisplay;
import com.atlanticpho.destiny2mod.client.resource.pojo.display.gun.GunDisplay;
import com.google.gson.Gson;
import com.atlanticpho.destiny2mod.resource.manager.StreamingJsonDataManager;
import com.atlanticpho.destiny2mod.client.animation.ObjectAnimation;
import com.atlanticpho.destiny2mod.client.animation.gltf.AnimationStructure;
import com.atlanticpho.destiny2mod.client.animation.statemachine.NativeProgressiveDefinitions;
import com.atlanticpho.destiny2mod.client.animation.NativeGuardianBodySockets;
import com.atlanticpho.destiny2mod.client.resource.InternalAssetLoader;
import com.atlanticpho.destiny2mod.resource.CommonAssetsManager;
import java.util.List;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.Executor;
import java.util.function.Function;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.SimpleTexture;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.PreparableReloadListener;
import net.minecraft.server.packs.resources.ResourceManager;
import java.util.concurrent.CompletableFuture;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.resources.FileToIdConverter;

/** Initializes each display before the shared loader publishes its generation. */
public class DisplayManager<T extends IDisplay> extends JsonDataManager<T> {
    public DisplayManager(Class<T> dataClass, Gson pGson, String directory, String marker) {
        super(dataClass, pGson, FileToIdConverter.json(directory), marker);
    }

    public DisplayManager(Class<T> dataClass, Gson pGson, FileToIdConverter fileToIdConverter, String marker) {
        super(dataClass, pGson, fileToIdConverter, marker);
    }

    // A single dependency set for the inventory, including icons shared by several displays.
    // Keep body maps, inspect surfaces and PBR companions out of this UI lifetime.
    private record Inventory(CommonAssetsManager common,InternalAssetLoader.Prepared internal,
                             NativeGuardianBodySockets.Prepared sockets,NativeProgressiveDefinitions.Generation controls,Generation<GunDisplay> guns, Generation<AmmoDisplay> ammo,
                             Generation<AttachmentDisplay> attachments, Set<ResourceLocation> icons,
                             StreamingJsonDataManager.Generation<List<ObjectAnimation.Template>> animations,
                             Map<ResourceLocation, AnimationStructure> gltf, PreparedTextureImages.Batch images) {}

    private static final class SlotIcon extends SimpleTexture {
        SlotIcon(ResourceLocation id) { super(id); }

        @Override
        public void reset(TextureManager textures, ResourceManager resources, ResourceLocation id, Executor executor) {
            // The display listener replaces or retires this exact handle in apply.
            // A normal SimpleTexture reset would read the PNG a second time on the render thread.
        }
    }

    private static <T> void collect(Set<ResourceLocation> icons, Generation<T> displays,
                                    Function<T, ResourceLocation> slot) {
        for (T value : displays.data().values()) {
            var id = slot.apply(value);
            if (id != null) icons.add(id);
        }
    }

    public static PreparableReloadListener slotDisplays(DisplayManager<GunDisplay> guns,
                                                        DisplayManager<AmmoDisplay> ammo,
                                                        DisplayManager<AttachmentDisplay> attachments,
                                                        BedrockAnimationManager bedrock, GltfManager gltf) {
        return new PreparableReloadListener() {
            private final Map<ResourceLocation, SlotIcon> owned = new HashMap<>();

            @Override
            public CompletableFuture<Void> reload(PreparationBarrier barrier,ResourceManager resources,
                    ProfilerFiller preparationProfiler,ProfilerFiller applyProfiler,Executor background,Executor game){
                var common=CompletableFuture.supplyAsync(()->CommonAssetsManager.prepareClient(resources,preparationProfiler),background);
                return CompletableFuture.supplyAsync(()->guns.prepareStaticDefinitions(resources),background)
                    .thenCombineAsync(common,(g,index)->prepare(resources,g,index),background)
                    .thenCompose(inventory->{
                        try{
                            return barrier.wait(inventory).thenAcceptAsync(value->apply(value,resources,applyProfiler),game)
                                .whenComplete((ignored,error)->inventory.images().close());
                        }catch(RuntimeException|Error failure){
                            inventory.images().close();
                            throw failure;
                        }
                    });
            }

            private Inventory prepare(ResourceManager resources, Generation<GunDisplay> g, CommonAssetsManager common) {
                var sockets=new NativeGuardianBodySockets.Prepared(resources);
                var controls=NativeProgressiveDefinitions.prepare(resources,common,g.data(),sockets);
                var internal=InternalAssetLoader.prepare(resources,common);
                var a = ammo.prepareStaticDefinitions(resources);
                var parts = attachments.prepareStaticDefinitions(resources);
                var ids = new LinkedHashSet<ResourceLocation>();
                collect(ids, g, GunDisplay::getSlotTextureLocation);
                collect(ids, a, AmmoDisplay::getSlotTextureLocation);
                collect(ids, parts, AttachmentDisplay::getSlotTextureLocation);
                ids.removeIf(id -> resources.getResource(id).isEmpty());
                var animations = bedrock.prepareDisplayed(resources, g.data().values());
                var fallback = gltf.prepareDisplayed(resources, g.data().values(), animations.entries().keySet());
                return new Inventory(common, internal, sockets, controls, g, a, parts, ids, animations, fallback, PreparedTextureImages.preparePending(
                        resources, null, ids.toArray(ResourceLocation[]::new)));
            }

            private void apply(Inventory inventory, ResourceManager resources, ProfilerFiller profiler) {
                var textures = Minecraft.getInstance().getTextureManager();
                try (var scope = inventory.images().bind()) {
                    owned.forEach((id, icon) -> {
                        if (!inventory.icons().contains(id) && textures.getTexture(id, null) == icon)
                            textures.release(id);
                    });
                    owned.keySet().retainAll(inventory.icons());
                    for (var id : inventory.icons()) {
                        var registered = textures.getTexture(id, null);
                        var previous = owned.remove(id);
                        if (registered != null && registered != previous) continue;
                        var icon = new SlotIcon(id);
                        textures.register(id, icon);
                        if (textures.getTexture(id, null) == icon) owned.put(id, icon);
                    }
                }
                CommonAssetsManager.setClientInstance(inventory.common());
                InternalAssetLoader.apply(inventory.internal());
                NativeGuardianBodySockets.apply(inventory.sockets());
                    NativeProgressiveDefinitions.apply(inventory.controls());
                bedrock.publish(inventory.animations(), resources, profiler);
                gltf.apply(inventory.gltf(), resources, profiler);
                guns.apply(inventory.guns(), resources, profiler);
                ammo.apply(inventory.ammo(), resources, profiler);
                attachments.apply(inventory.attachments(), resources, profiler);
            }
        };
    }

    @Override
    protected Generation<T> prepare(ResourceManager manager, ProfilerFiller profiler) {
        return prepareStaticDefinitions(manager);
    }

    @Override
    protected void initialize(T data) {
        data.init();
    }
}
