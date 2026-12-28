package com.atlanticpho.destiny2mod.client.render;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.client.event.RegisterShadersEvent;
import java.io.IOException;
import java.util.List;
import java.util.Objects;

/** 80C3193B / 80C3194B share a pixel program. One render type per material and reload. */
@net.neoforged.fml.common.EventBusSubscriber(modid="destiny2mod",value=net.neoforged.api.distmarker.Dist.CLIENT,
    bus=net.neoforged.fml.common.EventBusSubscriber.Bus.MOD)
public final class StasisSickleMaterial {
    private static ShaderInstance shader;
    @net.neoforged.bus.api.SubscribeEvent public static void register(RegisterShadersEvent event)throws IOException{
        event.registerShader(new ShaderInstance(event.getResourceProvider(),
                ResourceLocation.parse("destiny2mod:stasis_sickle"),DefaultVertexFormat.NEW_ENTITY),s->shader=s);
    }
    static RenderType surface(ResourceLocation base,List<ResourceLocation> maps,float radius,float centre,TextureManager tm){
        var detail=Objects.requireNonNull(tm.getTexture(maps.get(0),null));
        var noise=Objects.requireNonNull(tm.getTexture(maps.get(1),null));
        var normal=Objects.requireNonNull(tm.getTexture(maps.get(2),null));
        return RenderType.create("destiny2mod_stasis_sickle",DefaultVertexFormat.NEW_ENTITY,
                VertexFormat.Mode.TRIANGLES,65536,false,false,RenderType.CompositeState.builder()
                    .setShaderState(new RenderStateShard.ShaderStateShard(()->{
                        shader.setSampler("DetailMap",detail);
                        shader.setSampler("NoiseMap",noise);
                        shader.setSampler("NormalMap",normal);
                        shader.safeGetUniform("Shell").set(radius,centre);
                        return shader;
                    }))
                    .setTextureState(new RenderStateShard.TextureStateShard(base,false,false))
                    .setCullState(RenderStateShard.NO_CULL)
                    .setLightmapState(RenderStateShard.LIGHTMAP)
                    .createCompositeState(false));
    }
    private StasisSickleMaterial(){}
}
