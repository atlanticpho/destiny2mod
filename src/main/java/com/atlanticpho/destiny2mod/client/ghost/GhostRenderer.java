package com.atlanticpho.destiny2mod.client.ghost;

import com.atlanticpho.destiny2mod.ghost.GhostEntity;
import com.atlanticpho.destiny2mod.client.render.MeshRenderTypes;
import com.mojang.blaze3d.vertex.*;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.entity.*;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import java.lang.Math;

/** Original Generalist Shell rigid skin; no replacement procedural shell or bone motion. */
public final class GhostRenderer extends EntityRenderer<GhostEntity> {
    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath("destiny2mod", "textures/entity/ghost/generalist.png");
    private static final ResourceLocation GLOW = ResourceLocation.fromNamespaceAndPath("destiny2mod", "textures/entity/ghost/generalist_glow.png");
    public GhostRenderer(EntityRendererProvider.Context context) { super(context); }
    @Override public ResourceLocation getTextureLocation(GhostEntity entity) { return TEXTURE; }
    @Override public void render(GhostEntity ghost, float yaw, float partial, PoseStack stack, MultiBufferSource buffers, int light) {
        if (GhostHands.ownsProjection(ghost) || GhostThirdPerson.ownsProjection(ghost,partial)) return;
        var model = GhostNativeAssets.current(); if (model == null) return;
        var frame=GhostWorldPose.sample(ghost,model,partial);
        var playback = frame.playback();
        var sample = frame.pose();
        int eyelid = Math.round(model.eyes().get(playback.role()).sample(playback.seconds(), playback.loop()) * 65535);
        stack.pushPose();try {
        stack.translate(frame.offset().x,frame.offset().y,frame.offset().z);
        stack.mulPose(frame.rotation());
        stack.scale(model.scale(), model.scale(), model.scale());
        renderCollectionPose(ghost.collectionAppearance(), model, sample, eyelid, stack, buffers, light);
        }finally{stack.popPose();}
        super.render(ghost, yaw, partial, stack, buffers, light);
    }
    /** Shared original mesh/material path for world and camera-relative joint poses. */
    public void renderCollectionPose(String id,GhostNativeAssets.Model model,GhostNativeAssets.Pose sample,int eyelid,
                                     PoseStack stack,MultiBufferSource buffers,int light){
        if(id.isEmpty())renderPose(model,sample,eyelid,stack,buffers,light);
        else com.atlanticpho.destiny2mod.client.collection.CollectionAssets.draw(id,stack,buffers,light,sample,eyelid);
    }
    public void renderPose(GhostNativeAssets.Model model, GhostNativeAssets.Pose sample, int eyelid,
                           PoseStack stack, MultiBufferSource buffers, int light) {
        try(var frame=model.geometry().pose(stack.last(),sample.transforms(),sample.normals(),true)){
            frame.emit(buffers.getBuffer(MeshRenderTypes.entityCutoutTriangles(TEXTURE)),-1,OverlayTexture.NO_OVERLAY,light);
            frame.emit(buffers.getBuffer(MeshRenderTypes.emissiveTriangles(GLOW)),-1,OverlayTexture.NO_OVERLAY,LightTexture.FULL_BRIGHT);
            for(var layer:model.layers()){
                if(layer.eye()&&GhostEyeMaterial.ready()){
                    frame.eye(buffers.getBuffer(GhostEyeMaterial.TYPE),layer.range(),eyelid);
                }else{
                    var type=layer.emissive()?MeshRenderTypes.emissiveTriangles(layer.texture()):MeshRenderTypes.entityCutoutTriangles(layer.texture());
                    frame.emit(buffers.getBuffer(type),null,0,-1,OverlayTexture.NO_OVERLAY,
                        layer.emissive()?LightTexture.FULL_BRIGHT:light,layer.range());
                }
            }
        }
    }
}
