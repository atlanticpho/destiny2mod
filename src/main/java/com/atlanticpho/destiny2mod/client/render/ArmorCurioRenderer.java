package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.armor.*;
import com.atlanticpho.destiny2mod.component.ModDataComponents;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.*;
import net.minecraft.client.model.geom.*;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.client.ICurioRenderer;

/** Simple attachment geometry for validating arms/body transforms before importing art. */
public final class ArmorCurioRenderer implements ICurioRenderer {
    private final ModelPart right,left,mark,cape,band;
    public ArmorCurioRenderer() {
        right=part(-3,5,-2,4,5,4,40,16,.65f);left=part(-1,5,-2,4,5,4,40,16,.65f);
        mark=part(-4,10,-2.6f,4,9,1,0,16,.1f);cape=part(-5,0,2.6f,10,20,1,0,0,0);
        band=part(-1,0,-2,4,3,4,40,16,.7f);
    }
    private static ModelPart part(float x,float y,float z,float w,float h,float d,int u,int v,float expand) {
        var mesh=new MeshDefinition();mesh.getRoot().addOrReplaceChild("part",CubeListBuilder.create().texOffs(u,v)
            .addBox(x,y,z,w,h,d,new CubeDeformation(expand)),PartPose.ZERO);
        return LayerDefinition.create(mesh,64,32).bakeRoot().getChild("part");
    }
    @Override public <T extends LivingEntity,M extends EntityModel<T>> void render(ItemStack stack,SlotContext context,PoseStack pose,
        RenderLayerParent<T,M> parent,MultiBufferSource buffers,int light,float swing,float amount,float partial,float age,float yaw,float pitch) {
        if(!(parent.getModel() instanceof HumanoidModel<?> humanoid) || context.entity().isInvisible())return;
        if(com.atlanticpho.destiny2mod.client.render.armor.ArmorPlayerLayer.art(context.entity(),stack)!=null)return;
        var data=stack.get(ModDataComponents.ARMOR_DATA.get());if(data==null)return;
        var consumer=buffers.getBuffer(RenderType.armorCutoutNoCull(ArmorVisuals.texture(data.guardianClass(),false)));
        int color=data.guardianClass()==GuardianClass.TITAN?0xffa7c8e8:0xffffffff;
        if(context.identifier().equals("gauntlet")) {
            draw(right,humanoid.rightArm,pose,consumer,light,color);draw(left,humanoid.leftArm,pose,consumer,light,color);
        } else switch(data.guardianClass()) {
            case TITAN->draw(mark,humanoid.body,pose,consumer,light,color);
            case HUNTER->draw(cape,humanoid.body,pose,consumer,light,color);
            case WARLOCK->draw(band,humanoid.leftArm,pose,consumer,light,color);
        }
    }
    private static void draw(ModelPart model,ModelPart parent,PoseStack pose,com.mojang.blaze3d.vertex.VertexConsumer buffer,int light,int color) {
        pose.pushPose();parent.translateAndRotate(pose);model.render(pose,buffer,light,OverlayTexture.NO_OVERLAY,color);pose.popPose();
    }
}
