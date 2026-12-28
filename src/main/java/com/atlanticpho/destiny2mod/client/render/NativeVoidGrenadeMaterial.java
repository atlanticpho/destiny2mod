package com.atlanticpho.destiny2mod.client.render;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.renderer.RenderStateShard;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.client.event.RegisterShadersEvent;
import java.io.IOException;

/** 80C3A1A2 surface. Images belong to NativeSkillMeshAssets, programs to GameRenderer. */
@net.neoforged.fml.common.EventBusSubscriber(modid="destiny2mod",value=net.neoforged.api.distmarker.Dist.CLIENT,
    bus=net.neoforged.fml.common.EventBusSubscriber.Bus.MOD)
public final class NativeVoidGrenadeMaterial {
    private static ShaderInstance shader;
    private static java.util.Map<ResourceLocation,RenderType> surfaces=java.util.Map.of();

    @net.neoforged.bus.api.SubscribeEvent public static void register(RegisterShadersEvent event)throws IOException {
        event.registerShader(new ShaderInstance(event.getResourceProvider(),
            ResourceLocation.parse("destiny2mod:void_grenade"),DefaultVertexFormat.NEW_ENTITY),s->shader=s);
    }

    static void apply(java.util.Map<ResourceLocation,ResourceLocation> maps,TextureManager textures){
        var prepared=new java.util.HashMap<ResourceLocation,RenderType>();
        maps.forEach((base,id)->{
            var normal=java.util.Objects.requireNonNull(textures.getTexture(id,null));
            prepared.put(base,RenderType.create("destiny2mod_void_grenade",DefaultVertexFormat.NEW_ENTITY,
                VertexFormat.Mode.TRIANGLES,256,true,false,RenderType.CompositeState.builder()
                    .setShaderState(new RenderStateShard.ShaderStateShard(()->{
                        shader.setSampler("NormalMap",normal);
                        return shader;
                    }))
                    .setTextureState(new RenderStateShard.TextureStateShard(base,false,false))
                    .setCullState(RenderStateShard.NO_CULL)
                    .setLightmapState(RenderStateShard.LIGHTMAP)
                    .createCompositeState(false)));
        });
        surfaces=java.util.Map.copyOf(prepared);
    }
    static RenderType select(ResourceLocation texture){return java.util.Objects.requireNonNull(surfaces.get(texture));}
    private NativeVoidGrenadeMaterial(){}
}
