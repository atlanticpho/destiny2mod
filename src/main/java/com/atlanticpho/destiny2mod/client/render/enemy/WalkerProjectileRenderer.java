package com.atlanticpho.destiny2mod.client.render.enemy;

import com.atlanticpho.destiny2mod.client.effects.WalkerEffects;
import com.atlanticpho.destiny2mod.enemy.walker.WalkerProjectileEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/** Full-bright volume core and helical wake follow the actual projectile trajectory. */
public final class WalkerProjectileRenderer extends EntityRenderer<WalkerProjectileEntity> {
    private static final ResourceLocation TEXTURE=ResourceLocation.fromNamespaceAndPath("destiny2mod","textures/effects/geometry_white.png");
    public WalkerProjectileRenderer(EntityRendererProvider.Context context){super(context);shadowRadius=0;}
    @Override public ResourceLocation getTextureLocation(WalkerProjectileEntity entity){return TEXTURE;}
    @Override public void render(WalkerProjectileEntity entity,float yaw,float partialTick,PoseStack pose,MultiBufferSource buffers,int light) {
        var direction=entity.getDeltaMovement().normalize();
        if(direction.lengthSqr()<.1)return;
        pose.pushPose();
        pose.mulPose(new Quaternionf().rotationTo(new Vector3f(0,0,1),new Vector3f((float)direction.x,(float)direction.y,(float)direction.z)));
        double distance=entity.distanceToSqr(entityRenderDispatcher.camera.getPosition());
        WalkerEffects.projectile(pose,buffers,entity.getKind().ordinal(),(entity.tickCount+partialTick)/20.,distance>32*32?8:16);
        pose.popPose();
    }
}
