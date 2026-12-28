package com.atlanticpho.destiny2mod.client.render;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.*;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.client.event.RegisterShadersEvent;
import org.joml.*;
import org.lwjgl.opengl.*;

/** Original mesh/normal/depth field; host scene resolve happens before the HUD. */
final class NativeLensDistortion {
    static final class Layer {
        String program,material;String[] bones;
        boolean runtime_enabled;
        boolean enabled(){return runtime_enabled;}
        float strength,depth_scale,depth_bias,model_units_per_metre;
    }
    private record Draw(Layer layer,Matrix4f pose,Matrix3f normal,Matrix4f projection,float[] vertices,int[] indices){}
    private static final List<Draw> queue=new ArrayList<>();
    private static ShaderInstance fieldShader,resolveShader;
    private static final FrameTarget SCENE=new FrameTarget(GL11.GL_RGBA8,GL11.GL_NEAREST);
    private static final FrameTarget FIELD=new FrameTarget(GL30.GL_RGBA16F,GL11.GL_NEAREST);
    private static final SceneDepth WORLD=new SceneDepth(),HAND=new SceneDepth();
    private static final Matrix4f worldProjection=new Matrix4f();
    private static boolean depthReady;
    private NativeLensDistortion(){}
    static void begin(){queue.clear();depthReady=false;}
    static void worldProjection(Matrix4f projection){worldProjection.set(projection);}
    static int worldDepthTexture(){return WORLD.texture();}
    static boolean hasWorldDepth(){return depthReady;}
    static int captureHandDepth(){return HAND.capture();}
    static Matrix4f inverseWorldProjection(){return new Matrix4f(worldProjection).invert();}
    static void captureWorldDepth(){
        if(depthReady)return;
        WORLD.captureDraw();
        depthReady=true;
    }
    static void register(RegisterShadersEvent event)throws IOException{
        queue.clear();release();
        event.registerShader(new ShaderInstance(event.getResourceProvider(),ResourceLocation.withDefaultNamespace("d2_lens_distortion"),DefaultVertexFormat.NEW_ENTITY),s->fieldShader=s);
        event.registerShader(new ShaderInstance(event.getResourceProvider(),ResourceLocation.withDefaultNamespace("d2_lens_distortion_resolve"),DefaultVertexFormat.POSITION_TEX),s->resolveShader=s);
    }
    static void capture(Layer layer,PoseStack.Pose pose,float[] vertices,int[] indices){
        var matrix=new Matrix4f(RenderSystem.getModelViewMatrix()).mul(pose.pose());
        queue.add(new Draw(layer,matrix,new Matrix3f(matrix).invert().transpose(),new Matrix4f(RenderSystem.getProjectionMatrix()),vertices,indices));
    }
    static void finish(){
        if(queue.isEmpty()||fieldShader==null||resolveShader==null)return;
        var main=Minecraft.getInstance().getMainRenderTarget();
        var state=new PostProcess.State();
        var projection=new Matrix4f(RenderSystem.getProjectionMatrix());
        var sorting=RenderSystem.getVertexSorting();
        var mv=RenderSystem.getModelViewStack();mv.pushMatrix();mv.identity();RenderSystem.applyModelViewMatrix();
        try{
            var scene=SCENE.get(main.width,main.height,false,false);
            var field=FIELD.get(main.width,main.height,true,main.isStencilEnabled());
            FrameTarget.blit(main.frameBufferId,scene.frameBufferId,main.width,main.height,GL11.GL_COLOR_BUFFER_BIT);
            field.setClearColor(0,0,0,0);field.clear(Minecraft.ON_OSX);field.copyDepthFrom(main);field.bindWrite(true);
            RenderSystem.enableDepthTest();RenderSystem.depthFunc(GL11.GL_LEQUAL);RenderSystem.depthMask(false);RenderSystem.disableCull();RenderSystem.enableBlend();
            RenderSystem.blendEquation(GL14.GL_MAX);RenderSystem.blendFunc(GL11.GL_ONE,GL11.GL_ONE);
            RenderSystem.setShader(()->fieldShader);RenderSystem.setShaderTexture(0,WORLD.texture());
            fieldShader.safeGetUniform("InverseProjection").set(new Matrix4f(worldProjection).invert());
            fieldShader.safeGetUniform("ScreenSize").set((float)main.width,(float)main.height);
            var n=new Vector3f();
            for(var d:queue){
                RenderSystem.setProjectionMatrix(d.projection,VertexSorting.DISTANCE_TO_ORIGIN);
                fieldShader.safeGetUniform("Parameters").set(d.layer.strength,d.layer.depth_scale,d.layer.depth_bias,16f/d.layer.model_units_per_metre);
                var b=Tesselator.getInstance().begin(VertexFormat.Mode.TRIANGLES,DefaultVertexFormat.NEW_ENTITY);
                for(int index:d.indices){int k=index*8;var v=d.vertices;n.set(v[k+5],v[k+6],v[k+7]).mul(d.normal).normalize();
                    b.addVertex(d.pose,v[k]/16f,v[k+1]/16f,v[k+2]/16f).setColor(255,255,255,255).setUv(0,0).setOverlay(0).setLight(0xf000f0).setNormal(n.x,n.y,n.z);
                }
                BufferUploader.drawWithShader(b.buildOrThrow());
            }

            main.bindWrite(true);RenderSystem.disableDepthTest();RenderSystem.disableBlend();
            RenderSystem.setShaderTexture(0,scene.getColorTextureId());RenderSystem.setShaderTexture(1,field.getColorTextureId());
            // D2's final compositor multiplies (positive-negative) by cb0[28].xy.
            // Host adapter uses viewport-height units, keeping the warp isotropic.
            resolveShader.safeGetUniform("ResolveScale").set((float)main.height/main.width,1f);
            PostProcess.quad(resolveShader);
        }finally{
            queue.clear();main.bindWrite(true);mv.popMatrix();RenderSystem.applyModelViewMatrix();RenderSystem.setProjectionMatrix(projection,sorting);
            state.close();
        }
    }
    static void release(){
        SCENE.close();
        FIELD.close();
        WORLD.close();
        HAND.close();
        depthReady=false;
        queue.clear();
    }
}
