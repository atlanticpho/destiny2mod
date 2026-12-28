package com.atlanticpho.destiny2mod.client.render;
import com.atlanticpho.destiny2mod.ability.*;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.entity.*;
import net.minecraft.resources.ResourceLocation;

public final class BarricadeRenderer extends EntityRenderer<BarricadeEntity> {
    public BarricadeRenderer(EntityRendererProvider.Context c){super(c);}
    @Override public ResourceLocation getTextureLocation(BarricadeEntity e){return BarricadeRenderTypes.TEXTURE;}

}
