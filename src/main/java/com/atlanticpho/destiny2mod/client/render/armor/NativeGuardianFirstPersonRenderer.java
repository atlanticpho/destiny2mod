package com.atlanticpho.destiny2mod.client.render.armor;

import com.atlanticpho.destiny2mod.armor.ArmorSlot;
import com.atlanticpho.destiny2mod.client.GuardianActionClient;
import com.atlanticpho.destiny2mod.client.animation.NativeGuardianFPAssets;
import com.atlanticpho.destiny2mod.client.render.GuardianPoseSockets;
import com.atlanticpho.destiny2mod.client.render.IrisGunHandCompat;
import com.atlanticpho.destiny2mod.client.render.NativeFirstPersonFrame;
import com.mojang.blaze3d.vertex.ByteBufferBuilder;
import com.mojang.blaze3d.vertex.PoseStack;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.PlayerSkin;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.PlayerModelPart;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.event.RenderHandEvent;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/** Independent FP source, never the body clip or the MOD's existing gun holding pose. */
public final class NativeGuardianFirstPersonRenderer {
    public record ArmCameraSample(int action,String sourceClip,float sourceTick,boolean left,
        NativeGuardianFPAssets.Pose sourcePose,String geometry,org.joml.Matrix4f parentToCamera,org.joml.Matrix4f projection,
        String actualDrawTexture,NativeGuardianFPAssets.Pose targetPose,Float targetPixelsPerSourceUnit,
        float sourceToTargetScale,String unitPolicy) {}
    /** Optional actual-hand-pass witness. Disabled in ordinary rendering. */
    private static final MultiBufferSource.BufferSource BUFFERS=MultiBufferSource.immediate(new ByteBufferBuilder(65536));
    private record SkinShape(ModelPart model) {}
    private static final Map<Integer,SkinShape> SKIN=new HashMap<>();

    public static boolean renderHand(RenderHandEvent event) {
        var mc=Minecraft.getInstance();var player=mc.player;
        if(player==null||mc.level==null||mc.getCameraEntity()!=player||!mc.options.getCameraType().isFirstPerson()
            ||!player.isAlive()||player.isRemoved()||player.isSpectator())return false;
        var golden=com.atlanticpho.destiny2mod.client.render.NativeHunterGoldenHeldSource.firstPerson(player,event.getPartialTick());
        int action;NativeGuardianFPAssets.Clip clip;float time;
        var held=com.atlanticpho.destiny2mod.client.render.NativeArcGrenadePhases.heldStage(player);
        var siphon=com.atlanticpho.destiny2mod.client.render.VoidAspectView.get(player,
                com.atlanticpho.destiny2mod.network.VoidAspectEvent.Kind.SIPHON);
        if(golden!=null){action=golden.action();clip=golden.clip();time=golden.sourceTime();}
        else if(siphon!=null){
            var start=NativeGuardianFPAssets.get(NativeGuardianFPAssets.PULL_INITIAL);
            if(start==null)return false;
            float elapsed=Math.max(0,player.level().getGameTime()-siphon.start()+event.getPartialTick());
            boolean initial=elapsed<start.end();
            action=initial?NativeGuardianFPAssets.PULL_INITIAL:NativeGuardianFPAssets.PULL_CONSUME;
            clip=initial?start:NativeGuardianFPAssets.get(action);
            if(clip==null)return false;
            // MC channel owns the end time. Preserve the full speed of the first cast.
            float remaining=siphon.end()-siphon.start()-start.end();
            time=initial?elapsed:clip.end()*Math.clamp((elapsed-start.end())/remaining,0,1);
        }
        else if(held!=com.atlanticpho.destiny2mod.network.VoidGrenadeHand.Stage.END){
            boolean consume=held==com.atlanticpho.destiny2mod.network.VoidGrenadeHand.Stage.CONSUMING;
            action=held==com.atlanticpho.destiny2mod.network.VoidGrenadeHand.Stage.CANCEL?NativeGuardianFPAssets.CHARGE_CANCEL:
                    consume?NativeGuardianFPAssets.CONSUME_LOOP:NativeGuardianFPAssets.CHARGE_LOOP;
            clip=NativeGuardianFPAssets.get(action);
            if(clip==null)return false;
            time=com.atlanticpho.destiny2mod.client.render.NativeArcGrenadePhases.heldTime(player,event.getPartialTick());
            if(action!=NativeGuardianFPAssets.CHARGE_CANCEL)time%=clip.end();
        }
        else {
            action=GuardianActionClient.actionKind(player);
            clip=NativeGuardianFPAssets.get(com.atlanticpho.destiny2mod.client.render.NativeArcGrenadePhases.chargedThrow(player)
                ?NativeGuardianFPAssets.CHARGE_EXIT:action);
            var motion=GuardianActionClient.motion(player);
            var frame=clip==null?null:GuardianActionClient.motionFrame(player,event.getPartialTick());
            if(clip==null||motion==null||frame==null||frame.definition().action()!=action||motion.definition().action()!=action||motion.duration()<=0)return false;
            float elapsed=motion.elapsedTicks(player.level().getGameTime(),event.getPartialTick());
            if(!Float.isFinite(elapsed)||elapsed<0||elapsed>=motion.duration())return false;
            time=elapsed/motion.duration()*clip.end();
        }
        // Both host hands/items are suppressed; only MAIN_HAND draws this pair.
        // No local animation identity or gameplay event is created by rendering.
        event.setCanceled(true);
        if(event.getHand()!=InteractionHand.MAIN_HAND||player.isInvisible()||IrisGunHandCompat.skipCurrentPass(ItemStack.EMPTY))return true;
        var art=ArmorPlayerLayer.art(player,ArmorPlayerLayer.visibleStack(player,ArmorSlot.GAUNTLET));
        var pose=event.getPoseStack();pose.pushPose();
        try {
            NativeFirstPersonFrame.neutralizeVanillaLook(pose,player,event.getPartialTick());
            NativeFirstPersonFrame.guardianCameraSpace(pose,clip.cameraDepth());
            // MC camera framing only. The closed hand extends beyond the native wrist.
            // Frame the closed-hand tip in the left third. Rotate the entire
            // chain around its measured tip so the elbow enters from below.
            if(action==NativeGuardianFPAssets.CHARGE_LOOP||action==NativeGuardianFPAssets.CHARGE_CANCEL){
                pose.translate(-4.2f/16,0,-11f/16);
                pose.mulPose(com.mojang.math.Axis.ZP.rotationDegrees(55));
                pose.translate(-1.854f/16,8.099f/16,8.067f/16);
            }
            if(golden!=null)com.atlanticpho.destiny2mod.client.render.NativeHunterGoldenHeldSource.firstPersonCameraSpace(pose,player,golden,event.getPartialTick());
            // MC's independent FP rig has an eye/arm parent instead of a
            // rendered torso. Publish that actual parent for the source torso
            // audio socket; keep both accepted arm poses unchanged.
            GuardianPoseSockets.capture(player,GuardianPoseSockets.View.FIRST_PERSON,
                GuardianPoseSockets.Socket.CHEST,pose,0,0,0,event.getPartialTick());
            for(boolean left:new boolean[]{true,false}){
                if(!left&&golden==null&&held!=com.atlanticpho.destiny2mod.network.VoidGrenadeHand.Stage.END)continue;
                var target=golden==null?clip.sample(left,time):com.atlanticpho.destiny2mod.client.render.NativeHunterGoldenHeldSource.firstPersonArm(left,golden);
                draw(event,player,target,left,art);

            }
            if(golden!=null||held==com.atlanticpho.destiny2mod.network.VoidGrenadeHand.Stage.END)com.atlanticpho.destiny2mod.client.render.NativeSkillMeshRenderer.firstPerson(pose,BUFFERS,event.getPackedLight(),player,clip,time,event.getPartialTick());
            BUFFERS.endBatch();
        }finally{pose.popPose();}
        return true;
    }

    private static net.minecraft.resources.ResourceLocation draw(RenderHandEvent event,AbstractClientPlayer player,NativeGuardianFPAssets.Pose value,
                             boolean left,ArmorArtAssets.Art art) {
        var pose=event.getPoseStack();
        var geometry=art==null?null:NativeGuardianFPGeometry.armor(art,left);
        var chest=ArmorPlayerLayer.art(player,ArmorPlayerLayer.visibleStack(player,ArmorSlot.CHEST));
        var sleeve=chest==null||chest.armCoverage()==0?null:NativeGuardianFPGeometry.armor(chest,left);
        // An unrecognized armor bind uses the player's skin, rather than
        // guessing a wrist origin from a different armor model.
        if(geometry==null)art=null;
        var fit=FittedArm.select(sleeve==null?null:chest,art);
        var texture=art==null?player.getSkin().texture():art.texture();
        var lowerRotation=new Quaternionf(value.upper()).mul(value.elbow());
        var shoulder=new Vector3f(value.shoulder()).div(16);
        var elbow=new Vector3f(0,value.upperLength()/16,0).rotate(value.upper()).add(shoulder);
        // The visible lower arm and hand remain one continuous surface.
        // Keep source Hand rotation on the semantic/prop frame, at its
        // actual continuous-surface palm point shared with the held source.
        pose.pushPose();
        try {
            pose.translate(elbow.x,elbow.y,elbow.z);pose.mulPose(lowerRotation);
            var palm=NativeGuardianFPGeometry.continuousPalm(value.lowerLength());
            // An MC hand is a closed cuboid. Its centre is opaque in the hand
            // pass, which runs after world particles. Extend the forearm to
            // the distal face and allow one half hand-width for the effect.
            // Keep the original wrist rotation and the shared palm untouched.
            if(left&&com.atlanticpho.destiny2mod.client.render.NativeArcGrenadePhases.heldStage(player)
                    !=com.atlanticpho.destiny2mod.network.VoidGrenadeHand.Stage.END){
                float tip=NativeGuardianFPGeometry.LOWER_PIXELS*NativeGuardianFPGeometry.lowerScale(value.lowerLength());
                float radius=art==null&&player.getSkin().model()==PlayerSkin.Model.SLIM?1.5f:2f;
                pose.pushPose();
                try{
                    pose.translate(0,(tip+radius)*NativeGuardianFPGeometry.PIXEL,0);
                    pose.mulPose(value.wrist());
                    GuardianPoseSockets.capture(player,GuardianPoseSockets.View.FIRST_PERSON,
                        GuardianPoseSockets.Socket.LEFT_HAND_EFFECT,pose,0,0,0,event.getPartialTick());
                }finally{pose.popPose();}
            }
            pose.translate(palm.x,palm.y,palm.z);pose.mulPose(value.wrist());
            GuardianPoseSockets.capture(player,GuardianPoseSockets.View.FIRST_PERSON,
                left?GuardianPoseSockets.Socket.LEFT_HAND:GuardianPoseSockets.Socket.RIGHT_HAND,pose,
                0,0,0,event.getPartialTick());
        }finally{pose.popPose();}
        for(int segment=0;segment<2;segment++) {
            pose.pushPose();
            try {
                var origin=segment==0?shoulder:elbow;
                pose.translate(origin.x,origin.y,origin.z);
                pose.mulPose(segment==0?value.upper():lowerRotation);
                if(segment==0)GuardianPoseSockets.capture(player,GuardianPoseSockets.View.FIRST_PERSON,
                    left?GuardianPoseSockets.Socket.LEFT_SHOULDER:GuardianPoseSockets.Socket.RIGHT_SHOULDER,pose,0,0,0,event.getPartialTick());
                pose.scale(1,segment==0?NativeGuardianFPGeometry.upperScale(value.upperLength()):NativeGuardianFPGeometry.lowerScale(value.lowerLength()),1);
                var piece=segment==0&&sleeve!=null?chest:art;
                var mesh=segment==0&&sleeve!=null?sleeve:geometry;
                var part=mesh==null?null:segment==0?mesh.upper():mesh.continuousForearm();
                if(part!=null&&!part.vertices().isEmpty()) {
                    var buffer=com.atlanticpho.destiny2mod.client.render.NativeSolarMcMeshCapture.hand(
                        BUFFERS.getBuffer(RenderType.entityCutoutNoCull(piece.texture())),player);
                    try(var surface=part.mesh().pose(pose.last())){
                        surface.emit(buffer,-1,OverlayTexture.NO_OVERLAY,event.getPackedLight());
                        if(piece.emissiveTexture()!=null){
                            var glow=BUFFERS.getBuffer(ArmorEmissionRenderType.get(piece.emissiveTexture()));
                            surface.emit(glow,-1,OverlayTexture.NO_OVERLAY,net.minecraft.client.renderer.LightTexture.FULL_BRIGHT);
                        }
                    }
                }else {
                    boolean slim=player.getSkin().model()==PlayerSkin.Model.SLIM;
                    var buffer=com.atlanticpho.destiny2mod.client.render.NativeSolarMcMeshCapture.hand(
                        BUFFERS.getBuffer(RenderType.entityCutoutNoCull(player.getSkin().texture())),player);
                    if(fit!=null && fit.lower()==(segment==1)){
                        var bind=(fit.lower()?chest:art).armBinds().get(left?"left_arm":"right_arm");
                        var anchor=fit.lower()?bind.forearm():bind.upper();
                        pose.translate(-anchor.x(),-anchor.y(),-anchor.z());
                        fit.draw(player,left,pose,buffer,event.getPackedLight());
                        continue;
                    }
                    // Retain all twelve texture rows as 4 upper + 8 lower.
                    // Eight lower texture rows map to one continuous 6px
                    // elbow-to-fingertip surface, with the prior total reach.
                    if(segment==1)pose.scale(1,6f/8,1);
                    skin(left,segment,slim,false).render(pose,buffer,event.getPackedLight(),OverlayTexture.NO_OVERLAY,-1);
                    if(player.isModelPartShown(left?PlayerModelPart.LEFT_SLEEVE:PlayerModelPart.RIGHT_SLEEVE))
                        skin(left,segment,slim,true).render(pose,buffer,event.getPackedLight(),OverlayTexture.NO_OVERLAY,-1);
                }
            }finally{pose.popPose();}
        }
        return texture;
    }

    static void prepareSkin(){
        for(int bits=0;bits<16;bits++)skinShape((bits&1)!=0,(bits>>1)&1,(bits&4)!=0,(bits&8)!=0);
    }
    private static ModelPart skin(boolean left,int segment,boolean slim,boolean sleeve) {
        return skinShape(left,segment,slim,sleeve).model();
    }
    private static SkinShape skinShape(boolean left,int segment,boolean slim,boolean sleeve) {
        int key=(left?1:0)|(segment<<1)|(slim?8:0)|(sleeve?16:0);
        return SKIN.computeIfAbsent(key,ignored->{
            int u=left?(sleeve?48:32):40,v=left?48:(sleeve?32:16);
            int width=slim?3:4,height=segment==0?4:8,offset=segment==1?4:0;
            var mesh=new MeshDefinition();
            mesh.getRoot().addOrReplaceChild("segment",CubeListBuilder.create().texOffs(u,v+offset)
                .addBox(-width/2f,0,-2,width,height,4,new CubeDeformation(sleeve?.25f:0)),PartPose.ZERO);
            var model=LayerDefinition.create(mesh,64,64).bakeRoot().getChild("segment");
            return new SkinShape(model);
        });
    }
    private NativeGuardianFirstPersonRenderer(){}
}
