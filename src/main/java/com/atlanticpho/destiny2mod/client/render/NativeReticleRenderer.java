package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.atlanticpho.destiny2mod.client.resource.pojo.display.gun.CrosshairSet;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.*;
import java.io.IOException;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterShadersEvent;
import net.neoforged.neoforge.client.event.RenderFrameEvent;
import org.joml.Matrix4f;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL14;
import org.lwjgl.opengl.GL20;

/** MC screen-space/SDR adapter for decoded source reticle material parameters.
 * This pass does not impersonate Destiny's engine-owned scope visibility texture.
 */
@EventBusSubscriber(modid=Destiny2Mod.MODID, value=Dist.CLIENT, bus=EventBusSubscriber.Bus.MOD)
public final class NativeReticleRenderer {
    private static final String[] FLOW_ROWS={"FlowCb7","FlowCb8","FlowCb9","FlowCb10","FlowCb11","FlowCb12","FlowCb13","FlowCb14","FlowCb15","FlowCb16"};
    /** Observation only; unset in normal play. Runs after the actual GL draw. */
    private static ShaderInstance shader;
    private static final Matrix4f worldProjection=new Matrix4f();
    private static boolean projectionReady;
    private NativeReticleRenderer() {}

    /** Copy before vanilla mutates its matrix with camera bob and screen effects. */
    public static void captureLens(Matrix4f projection) {
        worldProjection.set(projection);projectionReady=worldProjection.isFinite();
    }

    @EventBusSubscriber(modid=Destiny2Mod.MODID,value=Dist.CLIENT)
    public static final class ProjectionCapture {
        @SubscribeEvent public static void beginFrame(RenderFrameEvent.Pre event) { projectionReady=false; AdsReticleMotion.beginFrame(); }
    }

    @SubscribeEvent
    public static void register(RegisterShadersEvent event) throws IOException {
        shader=null;
        event.registerShader(new ShaderInstance(event.getResourceProvider(),
                ResourceLocation.withDefaultNamespace("d2_reticle_mask"),DefaultVertexFormat.POSITION_TEX),s->shader=s);
    }

    private static final float[] BLUE={0,0,0},ALPHA={0,0,1},AFFINE={0,0,0,1};
    public static float arrowLoad(){
        var viewer=Minecraft.getInstance().player;
        float arrowLoad=0;
        if(viewer!=null) {
            var held=viewer.getMainHandItem();
            var gun=com.atlanticpho.destiny2mod.api.item.IGun.getIGunOrNull(held);
            // Heat weapons feed directly from reserve; their magazine count is
            // deliberately zero. Bind the source bolt-load channel to that
            // actual ammunition supply instead of hiding Heirloom's reticle.
            if(gun!=null)arrowLoad=(com.atlanticpho.destiny2mod.combat.HeatWeapons.isHeat(held)
                ?com.atlanticpho.destiny2mod.item.AmmoEconomy.count(held)>0
                :gun.getCurrentAmmoCount(held)>0)?1:0;
        }
        return arrowLoad;
    }
    public static boolean draw(GuiGraphics graphics,CrosshairSet.Layer layer,float aimProgress,float arrowLoad){
        if(shader==null||layer.nativeMaterial==null)return false;
        var material=layer.nativeMaterial;
        float[] control=material.evaluate(aimProgress,arrowLoad);
        if(control[3]<=0)return true;
        float[] points=null;
        if(layer.sourceMesh!=null) {
            var mc=Minecraft.getInstance();
            if(!projectionReady || mc.level==null || !mc.options.getCameraType().isFirstPerson())return false;
            points=layer.sourceMesh.project(worldProjection,graphics.guiWidth(),graphics.guiHeight());
            if(points==null)return false;
            if(aimProgress>.9f) {
                var motion=AdsReticleMotion.offset(layer.sourceMesh.depthOffset);
                // A recoil pose behind the near plane must not snap back to center.
                if(motion==null && AdsReticleMotion.hasCapture())return true;
                if(motion!=null) {
                    float dx=motion.x*graphics.guiWidth()*.5f,dy=-motion.y*graphics.guiHeight()*.5f;
                    for(int i=0;i<points.length;i+=2){points[i]+=dx;points[i+1]+=dy;}
                    AdsReticleMotion.applied++;AdsReticleMotion.lastX=dx;AdsReticleMotion.lastY=dy;
                    AdsReticleMotion.appliedThisFrame=true;
                }
            }
        }
        graphics.flush();
        var previous=RenderSystem.getShader();int previousTexture=RenderSystem.getShaderTexture(0),previousFlowTexture=RenderSystem.getShaderTexture(1);
        boolean blend=GL11.glIsEnabled(GL11.GL_BLEND),depth=GL11.glIsEnabled(GL11.GL_DEPTH_TEST);
        boolean cull=GL11.glIsEnabled(GL11.GL_CULL_FACE),depthMask=GL11.glGetBoolean(GL11.GL_DEPTH_WRITEMASK);
        int sourceRgb=GL11.glGetInteger(GL14.GL_BLEND_SRC_RGB),destRgb=GL11.glGetInteger(GL14.GL_BLEND_DST_RGB);
        int sourceAlpha=GL11.glGetInteger(GL14.GL_BLEND_SRC_ALPHA),destAlpha=GL11.glGetInteger(GL14.GL_BLEND_DST_ALPHA);
        int equationRgb=GL11.glGetInteger(GL20.GL_BLEND_EQUATION_RGB),equationAlpha=GL11.glGetInteger(GL20.GL_BLEND_EQUATION_ALPHA);
        try {
            RenderSystem.enableBlend();RenderSystem.disableDepthTest();RenderSystem.depthMask(false);RenderSystem.disableCull();
            RenderSystem.blendEquation(GL14.GL_FUNC_ADD);
            RenderSystem.blendFuncSeparate(GlStateManager.SourceFactor.ONE,GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA,
                    GlStateManager.SourceFactor.ONE,GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA);
            RenderSystem.setShader(()->shader);RenderSystem.setShaderTexture(0,layer.texture);
            shader.safeGetUniform("RedTint").set(material.redTint[0],material.redTint[1],material.redTint[2]);
            shader.safeGetUniform("GreenTint").set(material.greenTint[0],material.greenTint[1],material.greenTint[2]);
            shader.safeGetUniform("Control").set(control[0],control[1],control[2],control[3]);
            shader.safeGetUniform("Parameters").set(material.opacity,material.gain,material.srgb?1:0,1);
            shader.safeGetUniform("AffineMode").set(material.isWeighted()?3f:material.isFlow()?2f:material.isAffine()?1f:0f);
            float[] blue=material.isWeighted()?material.blueTint:BLUE;
            float[] alphaWeights=material.isWeighted()?material.alphaWeights:ALPHA;
            shader.safeGetUniform("BlueTint").set(blue[0],blue[1],blue[2]);
            shader.safeGetUniform("AlphaWeights").set(alphaWeights[0],alphaWeights[1],alphaWeights[2]);
            float[] affine=material.isAffine()?material.affine:AFFINE;
            shader.safeGetUniform("Affine").set(affine[0],affine[1],affine[2],affine[3]);
            shader.safeGetUniform("LayerColor").set(layer.color[0],layer.color[1],layer.color[2],layer.color[3]);
            if(material.isFlow()) {
                var mc=Minecraft.getInstance();
                RenderSystem.setShaderTexture(1,material.flowImage());
                shader.safeGetUniform("FlowTint").set(material.flowColor[0],material.flowColor[1],material.flowColor[2]);
                shader.safeGetUniform("FlowInfo").set(material.flowSrgb?1f:0f,material.flowWrap[0]?1f:0f,material.flowWrap[1]?1f:0f);
                double seconds=mc.level==null?0:(mc.level.getGameTime()+mc.getTimer().getGameTimeDeltaPartialTick(true))/20.;
                float motion=0;
                if(mc.player!=null){
                    // Source channel is saturate(look+movement). Its external
                    // input units are unknown; MC uses radians per tick and
                    // normalized movement keys, explicitly separate from TFX.
                    double yaw=Math.toRadians(net.minecraft.util.Mth.wrapDegrees(mc.player.getYRot()-mc.player.yRotO))/material.motionParameters[0];
                    double pitch=Math.toRadians(mc.player.getXRot()-mc.player.xRotO)/material.motionParameters[1];
                    double movement=Math.min(1,Math.hypot(mc.player.xxa,mc.player.zza))*material.motionParameters[2];
                    motion=(float)Math.clamp(Math.hypot(yaw,pitch)+movement,0,1);
                }
                var rows=material.evaluateFlow(seconds,aimProgress,motion);
                for(int j=0;j<rows.length;j++){var v=rows[j];shader.safeGetUniform(FLOW_ROWS[j]).set(v[0],v[1],v[2],v[3]);}
            }
            var pose=graphics.pose().last().pose();
            if(layer.sourceMesh!=null) {
                var mesh=Tesselator.getInstance().begin(VertexFormat.Mode.TRIANGLES,DefaultVertexFormat.POSITION_TEX);
                for(var triangle:layer.sourceMesh.triangles)for(int v:triangle)
                    mesh.addVertex(pose,points[2*v],points[2*v+1],0).setUv(layer.sourceMesh.uv[v][0],layer.sourceMesh.uv[v][1]);
                BufferUploader.drawWithShader(mesh.buildOrThrow());

            } else {
            float x=(graphics.guiWidth()-layer.size[0])/2f+layer.offset[0],y=(graphics.guiHeight()-layer.size[1])/2f+layer.offset[1];
            float u0=(float)layer.uv[0]/layer.textureSize[0],v0=(float)layer.uv[1]/layer.textureSize[1];
            float u1=(float)(layer.uv[0]+layer.uv[2])/layer.textureSize[0],v1=(float)(layer.uv[1]+layer.uv[3])/layer.textureSize[1];
            var mesh=Tesselator.getInstance().begin(VertexFormat.Mode.QUADS,DefaultVertexFormat.POSITION_TEX);
            mesh.addVertex(pose,x,y+layer.size[1],0).setUv(u0,v1);
            mesh.addVertex(pose,x+layer.size[0],y+layer.size[1],0).setUv(u1,v1);
            mesh.addVertex(pose,x+layer.size[0],y,0).setUv(u1,v0);
            mesh.addVertex(pose,x,y,0).setUv(u0,v0);
            BufferUploader.drawWithShader(mesh.buildOrThrow());
            }
            return true;
        } finally {
            RenderSystem.setShader(()->previous);RenderSystem.setShaderTexture(0,previousTexture);RenderSystem.setShaderTexture(1,previousFlowTexture);
            RenderSystem.blendFuncSeparate(sourceRgb,destRgb,sourceAlpha,destAlpha);
            GL20.glBlendEquationSeparate(equationRgb,equationAlpha);
            RenderSystem.depthMask(depthMask);
            if(blend)RenderSystem.enableBlend();else RenderSystem.disableBlend();
            if(depth)RenderSystem.enableDepthTest();else RenderSystem.disableDepthTest();
            if(cull)RenderSystem.enableCull();else RenderSystem.disableCull();
        }
    }
}
