package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.entity.AmmoPickupEntity;
import com.atlanticpho.destiny2mod.item.GunItem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.*;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.*;

/** Reuses the existing authored green/purple ammo mesh. The stack is a render proxy only. */
public final class AmmoPickupRenderer extends EntityRenderer<AmmoPickupEntity> {
    private final ItemStack green=new ItemStack(GunItem.ammoItemFor(com.atlanticpho.destiny2mod.component.AmmoType.SPECIAL));
    private final ItemStack purple=new ItemStack(GunItem.ammoItemFor(com.atlanticpho.destiny2mod.component.AmmoType.HEAVY));
    public AmmoPickupRenderer(EntityRendererProvider.Context context){super(context);shadowRadius=.2f;}
    @Override public void render(AmmoPickupEntity entity,float yaw,float partial,PoseStack pose,MultiBufferSource buffers,int light){
        pose.pushPose();pose.translate(0,.1+Math.sin((entity.tickCount+partial)*.07)*.035,0);
        pose.scale(4,4,4); // Authored ammo mesh is only about 2.5 model units wide.
        pose.mulPose(Axis.YP.rotationDegrees((entity.tickCount+partial)*1.5f));
        Minecraft.getInstance().getItemRenderer().renderStatic(entity.ammoType()==com.atlanticpho.destiny2mod.component.AmmoType.HEAVY?purple:green,ItemDisplayContext.GROUND,light,OverlayTexture.NO_OVERLAY,pose,buffers,entity.level(),entity.getId());
        pose.popPose();super.render(entity,yaw,partial,pose,buffers,light);
    }
    @Override public ResourceLocation getTextureLocation(AmmoPickupEntity entity){return ResourceLocation.parse("destiny2_gunpack:textures/ammo/uv/"+(entity.ammoType()==com.atlanticpho.destiny2mod.component.AmmoType.HEAVY?"heavy_ammo":"special_ammo")+".png");}
}
