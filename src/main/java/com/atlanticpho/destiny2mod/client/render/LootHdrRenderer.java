package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.client.compat.IrisShadowPass;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.*;
import java.io.IOException;
import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.*;
import org.joml.Matrix4f;
import org.joml.Matrix3f;
import org.lwjgl.opengl.*;

/** One HDR accumulation and bloom chain per frame, shared by all visible loot.
 * Source layers stay linear until composition. Exposure/bloom are explicit MC
 * display adapters, not a claim to reproduce Destiny's global postprocess. */
@EventBusSubscriber(modid="destiny2mod",value=Dist.CLIENT)
final class LootHdrRenderer {
    private record Draw(Entity entity,LootDropRenderer.Part[] parts,float partial,Matrix4f pose,Matrix3f normal,int light){}
    private static final List<Draw> QUEUE=new ArrayList<>();
    private static final MultiBufferSource.BufferSource BUFFERS=MultiBufferSource.immediate(new ByteBufferBuilder(131072));
    private static final PostProcess.Bloom BLOOM=new PostProcess.Bloom();
    private static ShaderInstance blur,composite;
    private static int frames;
    static void register(RegisterShadersEvent e)throws IOException{
        e.registerShader(new ShaderInstance(e.getResourceProvider(),ResourceLocation.withDefaultNamespace("d2_loot_blur"),DefaultVertexFormat.POSITION_TEX),s->blur=s);
        e.registerShader(new ShaderInstance(e.getResourceProvider(),ResourceLocation.withDefaultNamespace("d2_loot_composite"),DefaultVertexFormat.POSITION_TEX),s->composite=s);
        BLOOM.close();QUEUE.clear();frames=0;
    }
    @SubscribeEvent public static void logout(ClientPlayerNetworkEvent.LoggingOut event){
        QUEUE.clear();BLOOM.close();frames=0;
    }
    static boolean ready(){return blur!=null&&composite!=null;}
    static boolean rendered(){var main=Minecraft.getInstance().getMainRenderTarget();return frames>0&&BLOOM.matches(main);}
    static boolean enqueue(Entity e,LootDropRenderer.Part[] parts,float partial,PoseStack pose,int light){
        if(IrisShadowPass.active())return false;
        QUEUE.add(new Draw(e,parts,partial,new Matrix4f(pose.last().pose()),new Matrix3f(pose.last().normal()),light));
        return true;
    }
    @SubscribeEvent public static void render(RenderLevelStageEvent event){
        if(QUEUE.isEmpty()||IrisShadowPass.active())return;
        if(event.getStage()==RenderLevelStageEvent.Stage.AFTER_SKY){QUEUE.clear();return;}
        // Iris suppresses unknown ShaderInstances while its world pipeline is active.
        // AFTER_LEVEL is dispatched by GameRenderer after Iris finalizes LevelRenderer;
        // composing there also prevents the pack's final pass overwriting our colour.
        var stage=MeshShaders.isIrisShaderPackInUse()?RenderLevelStageEvent.Stage.AFTER_LEVEL:RenderLevelStageEvent.Stage.AFTER_PARTICLES;
        if(event.getStage()!=stage||!ready())return;
        var mc=Minecraft.getInstance();var main=mc.getMainRenderTarget();var state=new PostProcess.State();
        var previousProjection=new Matrix4f(RenderSystem.getProjectionMatrix());
        var previousSorting=RenderSystem.getVertexSorting();
        var modelView=RenderSystem.getModelViewStack();modelView.pushMatrix();
        modelView.identity().mul(event.getModelViewMatrix());RenderSystem.applyModelViewMatrix();
        RenderSystem.setProjectionMatrix(new Matrix4f(event.getProjectionMatrix()),VertexSorting.DISTANCE_TO_ORIGIN);
        try{
            if(!BLOOM.matches(main))BLOOM.resize(main,true);
            var hdr=BLOOM.hdr();
            hdr.setClearColor(0,0,0,0);hdr.clear(Minecraft.ON_OSX);hdr.copyDepthFrom(main);hdr.bindWrite(true);
            var camera=event.getCamera().getPosition();
            QUEUE.sort(Comparator.comparingDouble((Draw d)->d.entity.position().distanceToSqr(camera)).reversed());
            var pose=new PoseStack();
            for(var d:QUEUE){
                pose.last().pose().set(d.pose);pose.last().normal().set(d.normal);
                LootDropRenderer.drawLinear(d.entity,d.parts,d.partial,pose,BUFFERS,d.light);
            }
            BUFFERS.endBatch();
            // Keep native opaque interiors in the world's depth buffer.
            main.copyDepthFrom(hdr);
            BLOOM.blur(blur,null);
            main.bindWrite(true);RenderSystem.enableBlend();
            RenderSystem.blendFuncSeparate(GlStateManager.SourceFactor.ONE,GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA,GlStateManager.SourceFactor.ZERO,GlStateManager.DestFactor.ONE);
            RenderSystem.setShaderTexture(0,hdr.getColorTextureId());RenderSystem.setShaderTexture(1,BLOOM.second().getColorTextureId());PostProcess.quad(composite);
            frames++;
        }finally{
            QUEUE.clear();main.bindWrite(true);
            modelView.popMatrix();RenderSystem.applyModelViewMatrix();RenderSystem.setProjectionMatrix(previousProjection,previousSorting);
            state.close();
        }
    }
}
