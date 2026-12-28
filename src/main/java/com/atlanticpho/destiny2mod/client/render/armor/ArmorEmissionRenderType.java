package com.atlanticpho.destiny2mod.client.render.armor;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.renderer.RenderStateShard;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;

/** Alpha-weighted additive emission with the same unculled quad faces as armor. */
public final class ArmorEmissionRenderType {
    private static final Map<ResourceLocation,RenderType> TYPES=new HashMap<>();
    static void clear(){TYPES.clear();}
    public static RenderType get(ResourceLocation texture) {
        return TYPES.computeIfAbsent(texture,t->RenderType.create("destiny2mod_armor_emission",
            DefaultVertexFormat.NEW_ENTITY,VertexFormat.Mode.QUADS,1536,false,true,
            RenderType.CompositeState.builder()
                .setShaderState(RenderStateShard.RENDERTYPE_EYES_SHADER)
                .setTextureState(new RenderStateShard.TextureStateShard(t,false,false))
                .setTransparencyState(RenderStateShard.LIGHTNING_TRANSPARENCY)
                .setCullState(RenderStateShard.NO_CULL)
                .setWriteMaskState(RenderStateShard.COLOR_WRITE)
                .createCompositeState(false)));
    }
    private ArmorEmissionRenderType() {}
}
