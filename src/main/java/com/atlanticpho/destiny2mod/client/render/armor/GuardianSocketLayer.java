package com.atlanticpho.destiny2mod.client.render.armor;

import com.atlanticpho.destiny2mod.client.render.GuardianPoseSockets;
import com.atlanticpho.destiny2mod.client.render.GuardianPoseSockets.Socket;
import com.atlanticpho.destiny2mod.client.render.GuardianPoseSockets.View;
import com.atlanticpho.destiny2mod.compat.playeranimator.ArmorAnimatorBridge;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterClientReloadListenersEvent;

/** Reads the already posed model; follows the same rigid hinges as equipped armor and the staff. */
@EventBusSubscriber(modid="destiny2mod",value=Dist.CLIENT,bus=EventBusSubscriber.Bus.MOD)
public final class GuardianSocketLayer extends RenderLayer<AbstractClientPlayer,PlayerModel<AbstractClientPlayer>> {
    public GuardianSocketLayer(RenderLayerParent<AbstractClientPlayer,PlayerModel<AbstractClientPlayer>> parent) {
        super(parent);ArmorAnimatorBridge.disableAutomaticBodyBend(this);
    }
    @SubscribeEvent public static void layers(EntityRenderersEvent.AddLayers event) {
        for(var skin:event.getSkins()){
            PlayerRenderer renderer=event.getSkin(skin);
            if(renderer!=null)renderer.addLayer(new GuardianSocketLayer(renderer));
        }
    }
    @SubscribeEvent public static void reload(RegisterClientReloadListenersEvent event) {
        event.registerReloadListener((net.minecraft.server.packs.resources.ResourceManagerReloadListener)manager->GuardianPoseSockets.clear());
    }
    @Override public void render(PoseStack pose,MultiBufferSource buffers,int light,AbstractClientPlayer actor,
                                 float swing,float amount,float partial,float age,float yaw,float pitch) {
        if(!GuardianPoseSockets.thirdPersonPass(actor))return;
        ArmorAnimatorBridge.prepare(actor,partial);
        ArmorAnimatorBridge.disableAutomaticBodyBend(this);
        var model=getParentModel();
        // Source bone2 is read from this same completed arrival frame; no
        // pelvis/CHEST alias and no extra animation sampling for particles.
        com.atlanticpho.destiny2mod.client.render.NativeStormsEdgeSocketSource.captureThirdPerson(actor,pose);
        com.atlanticpho.destiny2mod.client.render.NativeSolarMcMeshCapture.body(pose,model,actor,light);
        pose.pushPose();
        try {
            model.body.translateAndRotate(pose);
            ArmorAnimatorBridge.bend(pose,actor,"body",.375f);
            // MC torso anchor for the source upper-spine socket. This reads
            // the same posed body as the armor; it does not change its pose.
            GuardianPoseSockets.captureVisible(actor,View.THIRD_PERSON,Socket.CHEST,pose,0,.25,0,partial);
        } finally { pose.popPose(); }
        // Exact final posed MC head, using the same waist hierarchy as the
        // visible helmet. HEAD is an explicit MC role, not a native bone claim.
        pose.pushPose();
        try {
            if(!ArmorAnimatorBridge.localCast(actor))ArmorAnimatorBridge.bend(pose,actor,"body",.375f);
            model.head.translateAndRotate(pose);
            GuardianPoseSockets.captureVisible(actor,View.THIRD_PERSON,Socket.HEAD,pose,0,0,0,partial);
        } finally { pose.popPose(); }
        limb(pose,actor,model.leftArm,"left_arm",Socket.LEFT_SHOULDER,Socket.LEFT_HAND,partial);
        limb(pose,actor,model.rightArm,"right_arm",Socket.RIGHT_SHOULDER,Socket.RIGHT_HAND,partial);
        limb(pose,actor,model.leftLeg,"left_leg",null,Socket.LEFT_FOOT,partial);
        limb(pose,actor,model.rightLeg,"right_leg",null,Socket.RIGHT_FOOT,partial);
    }
    private static void limb(PoseStack pose,AbstractClientPlayer actor,ModelPart part,String bone,
                             Socket shoulder,Socket endpoint,float partial) {
        pose.pushPose();
        try{
            boolean arm=shoulder!=null;
            if(arm&&!ArmorAnimatorBridge.localCast(actor))ArmorAnimatorBridge.bend(pose,actor,"body",.375f);
            part.translateAndRotate(pose);
            if(arm){
                var actual=com.atlanticpho.destiny2mod.client.mobility.NativeHunterGoldenThirdPersonHands.actualShoulderPixels(actor,part);
                GuardianPoseSockets.captureVisible(actor,View.THIRD_PERSON,shoulder,pose,actual==null?0:actual.x/16,
                    actual==null?0:actual.y/16,actual==null?0:actual.z/16,partial);
            }
            ArmorAnimatorBridge.bend(pose,actor,bone,arm?.25f:.375f);
            // Actual posed skin/armor hand starts at8px and ends at10px below
            // this arm pivot. Keep the proximal wrist separate from palm9.
            if(arm)GuardianPoseSockets.captureVisible(actor,View.THIRD_PERSON,
                endpoint==Socket.LEFT_HAND?Socket.LEFT_WRIST:Socket.RIGHT_WRIST,pose,0,.5,0,partial);
            if(arm){
                boolean left=endpoint==Socket.LEFT_HAND;
                // Golden two-segment skin returns the physical continuous
                // lower-surface P9, with the same forearm/elbow basis. Source
                // Hand semantics never rotate this visible geometry point.
                var palm=com.atlanticpho.destiny2mod.client.mobility.NativeHunterGoldenThirdPersonHands.actualPalmPixels(actor,part);
                if(palm==null)palm=com.atlanticpho.destiny2mod.client.render.NativeGuardianHandGeometry.palmPixels(actor,left);
                if(palm!=null)GuardianPoseSockets.captureVisible(actor,View.THIRD_PERSON,left?Socket.LEFT_PALM:Socket.RIGHT_PALM,
                    pose,palm.x/16,palm.y/16,palm.z/16,partial);
                if(left&&palm!=null&&com.atlanticpho.destiny2mod.client.render.NativeArcGrenadePhases.heldStage(actor)
                        !=com.atlanticpho.destiny2mod.network.VoidGrenadeHand.Stage.END){
                    // From the centre to the outboard surface, then the same
                    // half-width clearance as the first-person effect socket.
                    boolean slim=actor.getSkin().model()==net.minecraft.client.resources.PlayerSkin.Model.SLIM
                        &&ArmorPlayerLayer.art(actor,ArmorPlayerLayer.visibleStack(actor,
                            com.atlanticpho.destiny2mod.armor.ArmorSlot.GAUNTLET))==null;
                    float half=slim?1.5f:2f;
                    GuardianPoseSockets.captureVisible(actor,View.THIRD_PERSON,Socket.LEFT_HAND_EFFECT,pose,
                        (palm.x+2*half)/16,palm.y/16,palm.z/16,partial);
                }
            }
            // Existing rig grip = 9 px below shoulder; foot anchor = the sole, 12 px below hip.
            GuardianPoseSockets.captureVisible(actor,View.THIRD_PERSON,endpoint,pose,0,arm?.5625:.75,0,partial);
        }finally{pose.popPose();}
    }
}
