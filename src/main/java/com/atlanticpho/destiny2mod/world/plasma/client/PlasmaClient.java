package com.atlanticpho.destiny2mod.world.plasma.client;

import com.atlanticpho.destiny2mod.world.plasma.VexPlasma;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.extensions.common.IClientFluidTypeExtensions;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;

public final class PlasmaClient {
    private PlasmaClient() {}
    private static final ResourceLocation STILL = texture("still");
    private static final ResourceLocation FLOW = texture("flow");

    private static ResourceLocation texture(String suffix) {
        return ResourceLocation.fromNamespaceAndPath(VexPlasma.MOD_ID, "block/" + VexPlasma.ID + "_" + suffix);
    }

    public static void register(IEventBus modBus) {
        modBus.addListener(PlasmaClient::textures);
        modBus.addListener(PlasmaClient::layers);
    }

    private static void textures(RegisterClientExtensionsEvent event) {
        event.registerFluidType(new IClientFluidTypeExtensions() {
            @Override public ResourceLocation getStillTexture() { return STILL; }
            @Override public ResourceLocation getFlowingTexture() { return FLOW; }
        }, VexPlasma.TYPE.get());
    }

    private static void layers(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            ItemBlockRenderTypes.setRenderLayer(VexPlasma.SOURCE.get(), RenderType.translucent());
            ItemBlockRenderTypes.setRenderLayer(VexPlasma.FLOWING.get(), RenderType.translucent());
        });
    }
}

