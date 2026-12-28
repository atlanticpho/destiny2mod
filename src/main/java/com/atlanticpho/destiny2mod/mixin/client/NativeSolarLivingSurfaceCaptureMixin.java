package com.atlanticpho.destiny2mod.mixin.client;

import com.atlanticpho.destiny2mod.client.render.NativeSolarMcMeshCapture;
import com.atlanticpho.destiny2mod.client.VoidCloakClient;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** The actual vanilla/NeoForge Living body draw, after setupAnim and all body
 * transforms. Its original consumer still receives every vertex. Players keep
 * their existing socket-layer and hand-capture paths; Song also captures its
 * actual paid-owner body. */
@Mixin(LivingEntityRenderer.class)
abstract class NativeSolarLivingSurfaceCaptureMixin {
    // Keep the full third-person rig, equipment and sockets in the same
    // model space. This MC visual clearance does not move the collision box.
    @org.spongepowered.asm.mixin.injection.Inject(method="render(Lnet/minecraft/world/entity/LivingEntity;FFLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V",
        at=@At(value="INVOKE",target="Lcom/mojang/blaze3d/vertex/PoseStack;pushPose()V",ordinal=0,shift=At.Shift.AFTER))
    private void destiny2mod$warpHeight(LivingEntity actor,float yaw,float partial,PoseStack pose,MultiBufferSource buffers,
            int light,org.spongepowered.asm.mixin.injection.callback.CallbackInfo ci){
        if(!(actor instanceof net.minecraft.client.player.AbstractClientPlayer player)
                ||!com.atlanticpho.destiny2mod.client.render.GuardianPoseSockets.worldPass())return;
        var state=com.atlanticpho.destiny2mod.client.NativeRoamingSuperClient.state(player);
        if(state!=null&&state.inventoryHash()==1656118680L){
            float ramp=Math.clamp((state.maximum()-state.remaining()+partial)/6f,0,1);
            pose.translate(0,.32f*ramp,0);
        }
    }
    // Keep gameplay invisibility. Request vanilla's translucent model pass
    // for the owner and allies, retaining animation, sockets and body surfaces.
    @WrapOperation(method="render(Lnet/minecraft/world/entity/LivingEntity;FFLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V",
        at=@At(value="INVOKE",target="Lnet/minecraft/world/entity/LivingEntity;isInvisibleTo(Lnet/minecraft/world/entity/player/Player;)Z"))
    private boolean destiny2mod$voidCloak(LivingEntity actor,net.minecraft.world.entity.player.Player viewer,Operation<Boolean> original){
        return !(VoidCloakClient.active(actor)&&(actor==viewer||actor.isAlliedTo(viewer)))&&original.call(actor,viewer);
    }

    @WrapOperation(method="render(Lnet/minecraft/world/entity/LivingEntity;FFLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V",
        at=@At(value="INVOKE",target="Lnet/minecraft/client/model/EntityModel;renderToBuffer(Lcom/mojang/blaze3d/vertex/PoseStack;Lcom/mojang/blaze3d/vertex/VertexConsumer;III)V"))
    private void destiny2mod$captureLivingSurface(EntityModel<?> model,PoseStack modelPose,VertexConsumer original,
            int modelLight,int overlay,int colour,Operation<Void> draw,LivingEntity actor,float yaw,float partial,
            PoseStack entityPose,MultiBufferSource buffers,int packedLight) {
        // MC skin opacity is independent of the source overlay intensity.
        if(VoidCloakClient.visibleToViewer(actor))colour=VoidCloakClient.SKIN;
        var capture=NativeSolarMcMeshCapture.living(original,actor);
        try{draw.call(model,modelPose,capture,modelLight,overlay,colour);}
        finally{NativeSolarMcMeshCapture.finishLivingCapture(capture);}
    }
}
