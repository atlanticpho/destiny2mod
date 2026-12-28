package com.atlanticpho.destiny2mod.mixin.client;


import com.atlanticpho.destiny2mod.client.render.enemy.WalkerModel;

import com.atlanticpho.destiny2mod.client.sanctuary.NpcGeometry;
import com.atlanticpho.destiny2mod.client.sanctuary.NpcMeshFactory;
import com.atlanticpho.destiny2mod.sanctuary.SanctuaryNpcRegistry;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.loading.object.BakedModelFactory;
import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import software.bernie.geckolib.cache.GeckoLibCache;

/** Keep custom gun and Ghost formats out of the GeckoLib animation baker. */
@Mixin(value = GeckoLibCache.class, remap = false)
public abstract class GeckoLibGunAnimationIsolationMixin {
    @Unique
    private static final Logger destiny2mod$animationIsolationLog = LogManager.getLogger("Destiny2GunAnimationIsolation");

    @Unique
    private static String destiny2mod$npc(ResourceLocation id, String prefix, String suffix) {
        String path = id.getPath();
        if (!"destiny2mod".equals(id.getNamespace()) || !path.startsWith(prefix) || !path.endsWith(suffix))
            return null;
        String name = path.substring(prefix.length(), path.length() - suffix.length());
        return SanctuaryNpcRegistry.IDS.contains(name) ? name : null;
    }

    @Inject(method = "lambda$loadModels$5", at = @At("HEAD"), cancellable = true)
    private static void destiny2mod$prepareNpc(ResourceManager manager, ResourceLocation id,
            CallbackInfoReturnable<BakedGeoModel> cir) {
        if (destiny2mod$npc(id, "geo/npc/", ".geo.json") == null
                || !(BakedModelFactory.getForNamespace(id.getNamespace()) instanceof NpcMeshFactory factory)) return;
        var resource = manager.getResource(id).orElseThrow();
        if ("mod/destiny2mod".equals(resource.sourcePackId()))
            cir.setReturnValue(NpcGeometry.prepare(id.toString(),resource, factory));
    }



    // GeckoLib 4.9.2 submits baking futures after this discovery lambda returns.
    // registerNamespaceExclusion checks only after those futures are submitted.
    @Inject(method = "lambda$loadResources$7", at = @At("RETURN"), cancellable = true)
    private static void destiny2mod$excludeGunAnimationResources(ResourceManager manager, String assetType,
            CallbackInfoReturnable<Map<ResourceLocation, Resource>> cir) {
        Map<ResourceLocation, Resource> discovered = cir.getReturnValue();
        // Both live Walker types use CompanyRenderer's binary parts and tracks.
        // The legacy pair remains available to tools but has no GeckoLib consumer.
        var legacy = "animations".equals(assetType) ? WalkerModel.ANIMATIONS : WalkerModel.GEO;
        var original = discovered.get(legacy);
        boolean bundledLegacy = original != null && "mod/destiny2mod".equals(original.sourcePackId());
        if (bundledLegacy && !"animations".equals(assetType)) {
            discovered = new LinkedHashMap<>(discovered);
            discovered.remove(legacy);
            cir.setReturnValue(discovered);
            destiny2mod$animationIsolationLog.info("[GeckoLibIsolation] skipped unused bundled {}", legacy);
        }
        if (!"animations".equals(assetType)) return;
        Map<ResourceLocation, Resource> retained = new LinkedHashMap<>();
        int excluded = 0;
        int ghostMetadata = 0;
        int modAnimations = 0;
        int unusedNpcIdle = 0;
        for (var entry : discovered.entrySet()) {
            if (bundledLegacy && legacy.equals(entry.getKey())) continue;
            String namespace = entry.getKey().getNamespace();
            if ("destiny2_gunpack".equals(namespace) || "tacz".equals(namespace)) {
                excluded++;
                continue;
            }
            // Ghost's native/audio/eye files have their own loaders and no
            // Bedrock "animations" object. Baking one aborts cache population,
            // leaving valid NPC animations unavailable too.
            if ("destiny2mod".equals(namespace)
                    && entry.getKey().getPath().startsWith("animations/ghost/")
                    && !entry.getKey().getPath().endsWith(".animation.json")) {
                ghostMetadata++;
                continue;
            }
            // SanctuaryNpcRenderer requests npc_static and plays the binary
            // actions. The export files contain idle and optional vendor tracks.
            String npc = destiny2mod$npc(entry.getKey(), "animations/npc/", ".animation.json");
            if (npc != null && "mod/destiny2mod".equals(entry.getValue().sourcePackId())
                    && manager.getResource(ResourceLocation.fromNamespaceAndPath(namespace,
                        "sanctuary/actions/" + npc + ".bin")).isPresent()) {
                unusedNpcIdle++;
                continue;
            }
            retained.put(entry.getKey(), entry.getValue());
            if ("destiny2mod".equals(namespace)) modAnimations++;
        }
        destiny2mod$animationIsolationLog.info(
            "[GeckoLibIsolation] animations discovered={}, excluded_gunpack_tacz={}, excluded_ghost_metadata={}, unused_npc_idle={}, retained={}, retained_destiny2mod={}; custom formats use their own loaders",
            discovered.size(), excluded, ghostMetadata, unusedNpcIdle, retained.size(), modAnimations);
        if (bundledLegacy || excluded != 0 || ghostMetadata != 0 || unusedNpcIdle != 0) cir.setReturnValue(retained);
    }
}
