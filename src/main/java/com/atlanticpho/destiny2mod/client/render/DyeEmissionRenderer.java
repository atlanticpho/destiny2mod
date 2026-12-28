package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.atlanticpho.destiny2mod.client.skin.ClientSkinManager;
import com.atlanticpho.destiny2mod.client.skin.DynamicDyeEmission;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderStateShard;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterShadersEvent;
import org.lwjgl.opengl.GL15;
import java.io.IOException;
import java.nio.file.Files;
import java.util.*;

/** Additive source-dye emission on the same animated mesh, with normal scene depth testing. */
@EventBusSubscriber(modid=Destiny2Mod.MODID,value=Dist.CLIENT,bus=EventBusSubscriber.Bus.MOD)
public final class DyeEmissionRenderer {
    private static ShaderInstance shader;
    private static MultiBufferSource.BufferSource emissionBuffers;
    private static final Map<ResourceLocation,RenderType> TYPES=new HashMap<>();
    private static final Set<ResourceLocation> QUEUED=new HashSet<>();
    private DyeEmissionRenderer(){}
    @SubscribeEvent public static void register(RegisterShadersEvent event)throws IOException{
        event.registerShader(new ShaderInstance(event.getResourceProvider(),ResourceLocation.withDefaultNamespace("d2_dye_emission"),DefaultVertexFormat.NEW_ENTITY),value->{shader=value;TYPES.clear();});
    }
    public static void clear(){TYPES.clear();QUEUED.clear();}
    public static RenderType renderType(ResourceLocation color){
        var set=ClientSkinManager.forColor(color);
        if(shader==null||set==null||set.dynamicEmission()==null)return null;
        return TYPES.computeIfAbsent(color,key->{
            DynamicDyeEmission.Binding binding=set.dynamicEmission();
            return RenderType.create("destiny2mod_dye_emission_"+set.key().digest(),DefaultVertexFormat.NEW_ENTITY,VertexFormat.Mode.TRIANGLES,256,false,false,
                RenderType.CompositeState.builder()
                .setShaderState(new RenderStateShard.ShaderStateShard(()->configured(binding)))
                // Nearest is required: R is a categorical slot, GB encodes one 16-bit weight.
                .setTextureState(new RenderStateShard.TextureStateShard(binding.weights(),false,false))
                .setTransparencyState(RenderStateShard.ADDITIVE_TRANSPARENCY)
                .setDepthTestState(RenderStateShard.LEQUAL_DEPTH_TEST)
                .setCullState(RenderStateShard.NO_CULL).setWriteMaskState(RenderStateShard.COLOR_WRITE).createCompositeState(false));
        });
    }
    public static com.mojang.blaze3d.vertex.VertexConsumer buffer(RenderType type){
        if(emissionBuffers==null)emissionBuffers=MultiBufferSource.immediate(new com.mojang.blaze3d.vertex.ByteBufferBuilder(2048));
        return emissionBuffers.getBuffer(type);
    }
    public static void queued(ResourceLocation color){QUEUED.add(color);}
    private static ShaderInstance configured(DynamicDyeEmission.Binding binding){
        com.mojang.blaze3d.systems.RenderSystem.setShaderTexture(1,binding.rawColor());
        DynamicDyeEmission.configure(shader,binding);
        return shader;
    }
    public static void flush(MultiBufferSource.BufferSource buffers,ResourceLocation color){
        if(!QUEUED.remove(color))return;
        var type=renderType(color);if(type==null)return;
        emissionBuffers.endBatch(type);
    }
}
