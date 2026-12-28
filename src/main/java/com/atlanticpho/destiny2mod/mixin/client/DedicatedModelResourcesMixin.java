package com.atlanticpho.destiny2mod.mixin.client;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import java.util.Map;
import java.util.LinkedHashMap;
import net.minecraft.client.resources.model.ModelManager;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** The file converter also finds our private mesh formats. Only the bakery's
 * discovery result is scoped here. The winning Resource and the entire pack
 * stack are unchanged for native consumers and resource pack replacements. */
@Mixin(ModelManager.class)
abstract class DedicatedModelResourcesMixin {
    @ModifyExpressionValue(method="lambda$loadBlockModels$7", at=@At(value="INVOKE",
            target="Lnet/minecraft/resources/FileToIdConverter;listMatchingResources(Lnet/minecraft/server/packs/resources/ResourceManager;)Ljava/util/Map;"),require=1)
    private static Map<ResourceLocation,Resource> destiny2mod$blockModels(Map<ResourceLocation,Resource> all) {
        Map<ResourceLocation,Resource> selected=null;
        for (var entry:all.entrySet()) {
            var id=entry.getKey();
            var path=id.getPath();
            boolean privateMesh=switch (id.getNamespace()) {
                case "destiny2mod" -> path.startsWith("models/ghost/") || path.startsWith("models/sparrow/")
                        || path.startsWith("models/loot/") || path.startsWith("models/effect/");
                case "destiny2_gunpack", "tacz" -> path.startsWith("models/bedrock/");
                default -> false;
            };
            if (privateMesh) {
                if(selected==null)selected=new LinkedHashMap<>(all);
                selected.remove(id);
            }
        }
        return selected==null?all:selected;
    }
}
