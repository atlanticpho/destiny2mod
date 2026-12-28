package com.atlanticpho.destiny2mod.client.ghost;

import com.atlanticpho.destiny2mod.client.mobility.EmoteClient;
import com.atlanticpho.destiny2mod.compat.playeranimator.ArmorAnimatorBridge;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;

/** Draw the shared Generalist mesh at the same articulated wrist as skin and armor. */
public final class GhostPlayerLayer extends RenderLayer<AbstractClientPlayer,PlayerModel<AbstractClientPlayer>> {
    public GhostPlayerLayer(RenderLayerParent<AbstractClientPlayer,PlayerModel<AbstractClientPlayer>> parent){super(parent);ArmorAnimatorBridge.disableAutomaticBodyBend(this);}
    @Override public void render(PoseStack pose,MultiBufferSource buffers,int light,AbstractClientPlayer player,
            float swing,float amount,float partial,float age,float yaw,float pitch){
        var held=GhostThirdPerson.held(player,partial);
        if(held==null||EmoteClient.sample(player,partial)!=null)return;
        var model=GhostNativeAssets.current();if(model==null)return;
        if(!(Minecraft.getInstance().getEntityRenderDispatcher().getRenderer(held.ghost()) instanceof GhostRenderer renderer))return;
        var sample=GhostThirdPerson.sample(held);if(sample==null)return;
        var playback=GhostPlayback.sample(held.ghost(),model,partial);
        pose.pushPose();
        try{
            ArmorAnimatorBridge.disableAutomaticBodyBend(this);
            getParentModel().leftArm.translateAndRotate(pose);
            pose.translate(0,.25,0);
            var joint=EmoteClient.joint(sample,"leftArm");if(joint!=null)pose.mulPose(joint);
            pose.mulPose(GhostThirdPerson.attachment(held).transforms()[0]);
            // Match the existing world projection's MC display scale; do not
            // scale the source hand-to-Ghost hover offset along with the mesh.
            pose.scale(model.scale(),model.scale(),model.scale());
            var shellPose=model.clips().get(playback.role()).sample((float)playback.seconds(),playback.loop());
            com.atlanticpho.destiny2mod.client.mobility.NativePresentationEffects.captureHeld(held.ghost(),pose,shellPose,partial);
            renderer.renderCollectionPose(held.ghost().collectionAppearance(),model,shellPose,
                Math.round(model.eyes().get(playback.role()).sample(playback.seconds(),playback.loop())*65535),pose,buffers,light);
        }finally{pose.popPose();}
    }
}
