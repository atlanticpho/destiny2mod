package com.atlanticpho.destiny2mod.client.sanctuary;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.atlanticpho.destiny2mod.client.render.PreparedTextureImages;
import com.atlanticpho.destiny2mod.sanctuary.SanctuaryNpcEntity;
import com.atlanticpho.destiny2mod.sanctuary.SanctuaryNpcRegistry;
import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimplePreparableReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;

/** The registry defines the CPU inputs. Only NPCs in the client level need a GPU texture. */
@EventBusSubscriber(modid=Destiny2Mod.MODID,value=Dist.CLIENT)
public final class NpcTextures extends SimplePreparableReloadListener<Map<ResourceLocation,PreparedTextureImages.Batch>> {
    private static volatile Map<ResourceLocation,PreparedTextureImages.Batch> pending = new java.util.concurrent.ConcurrentHashMap<>();

    static ResourceLocation texture(String id) {
        return ResourceLocation.fromNamespaceAndPath(Destiny2Mod.MODID,"textures/entity/npc/"+id+".png");
    }

    @Override protected Map<ResourceLocation,PreparedTextureImages.Batch> prepare(ResourceManager manager, ProfilerFiller profiler) {
        var previous = pending;
        var next = new java.util.concurrent.ConcurrentHashMap<ResourceLocation,PreparedTextureImages.Batch>();
        try {
            for (String key : SanctuaryNpcRegistry.IDS) {
                var id = texture(key);
                next.put(id,PreparedTextureImages.preparePending(manager,previous.get(id),id));
            }
            PreparedTextureImages.stageResets(manager,next);
            return next;
        } catch (RuntimeException | Error error) {
            next.values().forEach(PreparedTextureImages.Batch::close);
            throw error;
        }
    }

    @Override protected void apply(Map<ResourceLocation,PreparedTextureImages.Batch> next, ResourceManager manager, ProfilerFiller profiler) {
        PreparedTextureImages.finishResets(manager,next);
        pending.values().forEach(PreparedTextureImages.Batch::close);
        pending = next;
        var level = Minecraft.getInstance().level;
        if (level != null) for (var entity : level.entitiesForRendering())
            if (entity instanceof SanctuaryNpcEntity npc) prepareDisplay(npc);
    }

    @SubscribeEvent public static void onJoin(EntityJoinLevelEvent event) {
        if (event.getLevel() instanceof ClientLevel && event.getEntity() instanceof SanctuaryNpcEntity npc)
            prepareDisplay(npc);
    }

    private static void prepareDisplay(SanctuaryNpcEntity npc) {
        var id = texture(npc.characterId());
        var batch = pending.get(id);
        if (batch == null) return;
        try (var scope = batch.bind()) {
            Minecraft.getInstance().getTextureManager().getTexture(id);
        }
        if (pending.remove(id, batch)) batch.close();
    }
}
