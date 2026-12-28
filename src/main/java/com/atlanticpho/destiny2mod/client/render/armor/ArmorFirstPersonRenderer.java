package com.atlanticpho.destiny2mod.client.render.armor;

import com.atlanticpho.destiny2mod.armor.ArmorSlot;
import com.atlanticpho.destiny2mod.client.GuardianActionClient;
import com.atlanticpho.destiny2mod.compat.playeranimator.ArmorAnimatorBridge;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.HumanoidArm;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.*;

/** Uses the same equipped art as third person. Never renders a second full player. */
@EventBusSubscriber(modid="destiny2mod",value=Dist.CLIENT)
public final class ArmorFirstPersonRenderer {
    private static PlayerModel<AbstractClientPlayer> legs;
    static void prepareLegs(){
        legs=new PlayerModel<>(Minecraft.getInstance().getEntityModels().bakeLayer(ModelLayers.PLAYER),false);
    }

    @SubscribeEvent public static void arm(RenderArmEvent event) {
        var player=event.getPlayer();
        if(player.isInvisible()||player.isSpectator())return;
        var art=ArmorPlayerLayer.art(player,ArmorPlayerLayer.visibleStack(player,ArmorSlot.GAUNTLET));
        var chest=ArmorPlayerLayer.art(player,ArmorPlayerLayer.visibleStack(player,ArmorSlot.CHEST));
        int coverage=(art==null?0:art.armCoverage())|(chest==null?0:chest.armCoverage());
        if(coverage==0)return;
        String bone=event.getArm()==HumanoidArm.RIGHT?"right_arm":"left_arm";
        var pose=event.getPoseStack();
        pose.pushPose();
        try {
            // The caller already supplies the weapon/vanilla hand transform. Use the
            // vanilla shoulder pivot, never the third-person action's arm translation.
            pose.translate(event.getArm()==HumanoidArm.RIGHT?-.3125:.3125,.125,0);
            var fit=FittedArm.select(chest,art);
            if(fit!=null) {
                boolean left=event.getArm()==HumanoidArm.LEFT;
                var buffer=event.getMultiBufferSource().getBuffer(RenderType.entityCutoutNoCull(player.getSkin().texture()));
                fit.draw(player,left,pose,com.atlanticpho.destiny2mod.client.render.NativeSolarMcMeshCapture.armorHand(buffer,player),event.getPackedLight());
            }else if(coverage!=3 && Minecraft.getInstance().getEntityRenderDispatcher().getRenderer(player) instanceof net.minecraft.client.renderer.entity.player.PlayerRenderer renderer) {
                boolean left=event.getArm()==HumanoidArm.LEFT;
                var model=renderer.getModel();
                var buffer=event.getMultiBufferSource().getBuffer(RenderType.entityCutoutNoCull(player.getSkin().texture()));
                com.atlanticpho.destiny2mod.client.mobility.EmoteSkinParts.armHalfLocal(left?model.leftArm:model.rightArm,coverage==1,pose,buffer,event.getPackedLight(),OverlayTexture.NO_OVERLAY);
                if(player.isModelPartShown(left?net.minecraft.world.entity.player.PlayerModelPart.LEFT_SLEEVE:net.minecraft.world.entity.player.PlayerModelPart.RIGHT_SLEEVE))
                    com.atlanticpho.destiny2mod.client.mobility.EmoteSkinParts.armHalfLocal(left?model.leftSleeve:model.rightSleeve,coverage==1,pose,buffer,event.getPackedLight(),OverlayTexture.NO_OVERLAY);
            }
        var joint=bone.equals("left_arm")?ArcFirstPersonRenderer.hunterElbow(Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(false)):null;
        for(int i=0;i<2;i++){
            var piece=i==0?chest:art;
            if(piece==null||piece.armCoverage()==0)continue;
            for(var batch:piece.batches())if(batch.bone().equals(bone)){
                pose.pushPose();try{
                    if(joint!=null&&batch.segment().equals("lower")){
                        pose.translate(0,.25,0);pose.mulPose(joint);pose.translate(0,-.25,0);
                }
                var matrix=pose.last();
                var buffer=event.getMultiBufferSource().getBuffer(RenderType.entityCutoutNoCull(piece.texture()));
                buffer=com.atlanticpho.destiny2mod.client.render.NativeSolarMcMeshCapture.armorHand(buffer,player);
                try(var mesh=batch.mesh().pose(matrix)){
                    mesh.emit(buffer,-1,OverlayTexture.NO_OVERLAY,event.getPackedLight());
                    if(piece.emissiveTexture()!=null){
                        var glow=event.getMultiBufferSource().getBuffer(ArmorEmissionRenderType.get(piece.emissiveTexture()));
                        mesh.emit(glow,-1,OverlayTexture.NO_OVERLAY,LightTexture.FULL_BRIGHT);
                    }
                }
                }finally{pose.popPose();}
            }
        }
        } finally {pose.popPose();}
        event.setCanceled(true);
    }

    @SubscribeEvent public static void slideLegs(RenderLevelStageEvent event) {
        if(event.getStage()!=RenderLevelStageEvent.Stage.AFTER_ENTITIES)return;
        var mc=Minecraft.getInstance();var player=mc.player;
        if(player==null||!mc.options.getCameraType().isFirstPerson()||event.getCamera().getEntity()!=player
            ||player.isInvisible()||player.isSpectator()||player.isPassenger()
            ||!GuardianActionClient.suppressSwimAnimation(player)
            ||!com.atlanticpho.destiny2mod.armor.GuardianSlideEvents.isSliding(player)
            ||player.getDeltaMovement().horizontalDistanceSqr()<.0004)return;

        float partial=event.getPartialTick().getGameTimeDeltaPartialTick(false);
        var slide=player.getData(com.atlanticpho.destiny2mod.light.ModAttachmentTypes.SLIDE_STATE.get());
        // GuardianClipTransform blends back to standing over the last three ticks.
        if(player.level().getGameTime()-slide.start+partial>=com.atlanticpho.destiny2mod.armor.SlideRules.DURATION-3)return;
        ArmorAnimatorBridge.prepare(player,partial);
        legs.crouching=false;legs.swimAmount=0;legs.attackTime=0;legs.riding=false;
        legs.setupAnim(player,player.walkAnimation.position(partial),player.walkAnimation.speed(partial),player.tickCount+partial,0,0);
        var pose=event.getPoseStack();var camera=event.getCamera().getPosition();
        var buffers=mc.renderBuffers().bufferSource();
        int light=mc.getEntityRenderDispatcher().getPackedLightCoords(player,partial);
        pose.pushPose();
        try {
            pose.translate(Mth.lerp(partial,player.xOld,player.getX())-camera.x,
                Mth.lerp(partial,player.yOld,player.getY())-camera.y,
                Mth.lerp(partial,player.zOld,player.getZ())-camera.z);
            pose.mulPose(Axis.YP.rotationDegrees(180-Mth.rotLerp(partial,player.yBodyRotO,player.yBodyRot)));
            pose.scale(-1,-1,1);pose.translate(0,-1.501,0);
            // First-person framing only; preserve complete geometry and world poses.
            // Infer the transition from the already animated hip, including early release.
            float seated=Mth.clamp((legs.rightLeg.y-12f)/9.5f,0,1);
            // Recenter the legs under the player: remove most of the old forward
            // offset while keeping the reduced size to avoid near-plane obstruction.
            pose.translate(0,.04f*seated,-.05f*seated);
            float size=1-.42f*seated;
            pose.translate(0,1.35,0);pose.scale(size,size,size);pose.translate(0,-1.35,0);
            if(ArmorPlayerLayer.art(player,ArmorPlayerLayer.visibleStack(player,ArmorSlot.LEGS))==null) {
                var buffer=buffers.getBuffer(RenderType.entityCutoutNoCull(player.getSkin().texture()));
                legs.rightLeg.render(pose,buffer,light,OverlayTexture.NO_OVERLAY);
                legs.leftLeg.render(pose,buffer,light,OverlayTexture.NO_OVERLAY);
                legs.rightPants.render(pose,buffer,light,OverlayTexture.NO_OVERLAY);
                legs.leftPants.render(pose,buffer,light,OverlayTexture.NO_OVERLAY);
            }
            ArmorPlayerLayer.renderLegs(pose,buffers,light,player,legs);
        } finally { pose.popPose(); }
        buffers.endBatch();
    }
}
