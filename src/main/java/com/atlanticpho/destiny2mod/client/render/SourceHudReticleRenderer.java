package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.client.resource.pojo.display.gun.ReticleProgram;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.*;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.Minecraft;
import org.joml.Matrix4f;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL14;
import org.lwjgl.opengl.GL20;

/** MC coverage for original weapon line/radial bindings; not a Destiny HUD runtime. */
public final class SourceHudReticleRenderer {
    private static final float[] COS=new float[65],SIN=new float[65];
    static {for(int i=0;i<=64;i++){double a=i*Math.PI/32;COS[i]=(float)Math.cos(a);SIN[i]=(float)Math.sin(a);}}
    private SourceHudReticleRenderer() {}

    public static void draw(GuiGraphics graphics, ReticleProgram program, float bloom, float fovRadians) {
        draw(graphics,program,bloom,fovRadians,0,null);
    }

    public static void draw(GuiGraphics graphics,ReticleProgram program,float bloom,float fovRadians,float autoAim) {
        draw(graphics,program,bloom,fovRadians,autoAim,null);
    }

    /** A receipt exists only after the original CUI's actual GL submissions.
     * It reports submitted coverage, not GPU pixels or visual acceptance. */
    public record DrawReceipt(int originalPrimitives,int drawCalls,float centerX,float centerY,
                              int viewportWidth,int viewportHeight,float guiScale){}
    private static final class Submitted {int primitives,calls;float x=Float.NaN,y=Float.NaN;}
    public static DrawReceipt drawWithReceipt(GuiGraphics graphics,ReticleProgram program,float bloom,float fovRadians){
        var submitted=new Submitted();draw(graphics,program,bloom,fovRadians,0,submitted);
        return new DrawReceipt(submitted.primitives,submitted.calls,submitted.x,submitted.y,
            graphics.guiWidth(),graphics.guiHeight(),(float)Minecraft.getInstance().getWindow().getGuiScale());
    }

    private static void draw(GuiGraphics graphics, ReticleProgram program, float bloom, float fovRadians,float autoAim,Submitted submitted) {
        float[] v = program.evaluate(graphics.guiHeight(), bloom, fovRadians, autoAim);
        float guiScale = (float)Minecraft.getInstance().getWindow().getGuiScale();
        graphics.flush();
        var previous = RenderSystem.getShader(); int texture = RenderSystem.getShaderTexture(0);
        boolean blend = GL11.glIsEnabled(GL11.GL_BLEND), depth = GL11.glIsEnabled(GL11.GL_DEPTH_TEST);
        boolean cull = GL11.glIsEnabled(GL11.GL_CULL_FACE);
        int srcRgb = GL11.glGetInteger(GL14.GL_BLEND_SRC_RGB), dstRgb = GL11.glGetInteger(GL14.GL_BLEND_DST_RGB);
        int srcA = GL11.glGetInteger(GL14.GL_BLEND_SRC_ALPHA), dstA = GL11.glGetInteger(GL14.GL_BLEND_DST_ALPHA);
        int eqRgb = GL11.glGetInteger(GL20.GL_BLEND_EQUATION_RGB), eqA = GL11.glGetInteger(GL20.GL_BLEND_EQUATION_ALPHA);
        try {
            RenderSystem.enableBlend(); RenderSystem.defaultBlendFunc();
            RenderSystem.blendEquation(GL14.GL_FUNC_ADD);
            RenderSystem.disableDepthTest(); RenderSystem.disableCull();
            var pose=new Matrix4f();
            for (var p : program.primitives) {
                float opacity = Math.clamp(v[p.opacity], 0, 1), thickness = v[p.thickness];
                if (opacity <= 0 || thickness <= 0) continue;
                int alpha = Math.round(opacity * 255);
                int count = Math.max(1, p.symmetry);
                float centerX=graphics.guiWidth()/2f+program.alignOrigin(v[p.origin[0]],guiScale);
                float centerY=graphics.guiHeight()/2f+program.alignOrigin(v[p.origin[1]],guiScale);
                boolean line=p.kind.equals("line_segment"),textured=p.texture!=null;
                float x0=0,y0=0,x1=0,y1=0,nx=0,ny=0,rx=0,ry=0;
                if(line){
                    x0=v[p.start[0]];y0=v[p.start[1]];x1=v[p.end[0]];y1=v[p.end[1]];
                    float dx=x1-x0,dy=y1-y0,length=(float)Math.hypot(dx,dy);
                    if(length<.0001f)continue;
                    nx=-dy/length*thickness/2;ny=dx/length*thickness/2;
                }else{
                    float expansion=p.sizeMode==0?thickness/2:0;
                    rx=v[p.halfExtent[0]]+expansion;ry=v[p.halfExtent[1]]+expansion;
                    if(rx<=0||ry<=0||rx>graphics.guiHeight()||ry>graphics.guiHeight())continue;
                }
                if(textured){RenderSystem.setShader(GameRenderer::getPositionTexColorShader);RenderSystem.setShaderTexture(0,p.texture);}
                else RenderSystem.setShader(GameRenderer::getPositionColorShader);
                var b=Tesselator.getInstance().begin(VertexFormat.Mode.QUADS,textured?DefaultVertexFormat.POSITION_TEX_COLOR:DefaultVertexFormat.POSITION_COLOR);
                for(int i=0;i<count;i++){
                    float rotation=(float)Math.toRadians(v[p.rotation]+i*360f/count);
                    for(int mx=0;mx<=(p.mirrorX?1:0);mx++)for(int my=0;my<=(p.mirrorY?1:0);my++){
                        pose.set(graphics.pose().last().pose()).translate(centerX,centerY,0).rotateZ(rotation).scale(mx==0?1:-1,my==0?1:-1,1);
                        if(line)line(b,pose,x0,y0,x1,y1,nx,ny,alpha,textured);
                        else radial(b,pose,rx,ry,thickness,alpha,textured);
                    }
                }
                BufferUploader.drawWithShader(b.buildOrThrow());
                if(submitted!=null){submitted.calls++;submitted.primitives++;if(Float.isNaN(submitted.x)){submitted.x=centerX;submitted.y=centerY;}}
            }
        } finally {
            RenderSystem.setShader(() -> previous); RenderSystem.setShaderTexture(0, texture);
            RenderSystem.blendFuncSeparate(srcRgb, dstRgb, srcA, dstA);
            GL20.glBlendEquationSeparate(eqRgb, eqA);
            if (blend) RenderSystem.enableBlend(); else RenderSystem.disableBlend();
            if (depth) RenderSystem.enableDepthTest(); else RenderSystem.disableDepthTest();
            if (cull) RenderSystem.enableCull(); else RenderSystem.disableCull();
        }
    }

    private static void line(BufferBuilder strip,Matrix4f pose,float x0,float y0,float x1,float y1,float nx,float ny,int alpha,boolean textured){
        if(textured){
            strip.addVertex(pose, x0 + nx, y0 + ny, 0).setUv(0,1).setColor(255,255,255,alpha);
            strip.addVertex(pose, x1 + nx, y1 + ny, 0).setUv(1,1).setColor(255,255,255,alpha);
            strip.addVertex(pose, x1 - nx, y1 - ny, 0).setUv(1,0).setColor(255,255,255,alpha);
            strip.addVertex(pose, x0 - nx, y0 - ny, 0).setUv(0,0).setColor(255,255,255,alpha);
            return;
        }
        var b=strip;
        b.addVertex(pose, x0 + nx, y0 + ny, 0).setColor(255, 255, 255, alpha);
        b.addVertex(pose, x1 + nx, y1 + ny, 0).setColor(255, 255, 255, alpha);
        b.addVertex(pose, x1 - nx, y1 - ny, 0).setColor(255, 255, 255, alpha);
        b.addVertex(pose, x0 - nx, y0 - ny, 0).setColor(255, 255, 255, alpha);
    }

    private static void radial(BufferBuilder b,Matrix4f pose,float rx,float ry,float width,int alpha,boolean textured){
        float innerX = Math.max(0, rx - width), innerY = Math.max(0, ry - width);
        // The original image is an angular mask over the ring, not a rectangular sprite.
        for (int i = 0; i < 64; i++) {
            int a=i,z=i+1;
            point(b, pose, COS[a] * rx, SIN[a] * ry, rx, ry, alpha, textured);
            point(b, pose, COS[z] * rx, SIN[z] * ry, rx, ry, alpha, textured);
            point(b, pose, COS[z] * innerX, SIN[z] * innerY, rx, ry, alpha, textured);
            point(b, pose, COS[a] * innerX, SIN[a] * innerY, rx, ry, alpha, textured);
        }
    }

    private static void point(BufferBuilder b, Matrix4f pose, float x, float y, float rx, float ry, int alpha, boolean textured) {
        b.addVertex(pose, x, y, 0);
        if (textured) b.setUv(x / (2 * rx) + .5f, y / (2 * ry) + .5f);
        b.setColor(255, 255, 255, alpha);
    }
}
