package com.atlanticpho.destiny2mod.client.gui;

import com.atlanticpho.destiny2mod.client.GuardianSkillIcons;
import com.mojang.blaze3d.pipeline.TextureTarget;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import java.io.IOException;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterShadersEvent;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL14;
import org.lwjgl.opengl.GL30;

/** CUI 80A9F490: capture the underlying menu region, recursively mix its half,
 * quarter and eighth resolutions, then apply the source horizontal/vertical kernels.
 * Shaders and coefficients belong to resource reload; targets belong to the shared
 * GUI viewport and survive menu/slot changes. The viewport transfer is the MC adapter. */
@EventBusSubscriber(modid="destiny2mod",value=Dist.CLIENT,bus=EventBusSubscriber.Bus.MOD)
public final class NativeGuiBackdrop {
    private static TextureTarget[] levels=new TextureTarget[3],scratch=new TextureTarget[3];
    private static TextureTarget original;
    private static int viewportWidth,viewportHeight;
    private static ShaderInstance shader,depthFilter;
    public record Filter(float[] wideWeights,float[] wideOffsets,float[] narrowWeights,float[] narrowOffsets,float[] mixWeights) {}
    public static Filter filter(com.google.gson.JsonObject config)throws IOException{
        var filters=config.getAsJsonObject("filters");
        var wide=filters.getAsJsonObject("4");
        var narrow=filters.getAsJsonObject("3");
        return new Filter(read(wide.getAsJsonArray("sample_weights"),7),read(wide.getAsJsonArray("sample_offsets"),7),
                read(narrow.getAsJsonArray("sample_weights"),5),read(narrow.getAsJsonArray("sample_offsets"),5),
                read(config.getAsJsonArray("recursive_weights"),5));
    }
    private NativeGuiBackdrop() {}

    @SubscribeEvent public static void register(RegisterShadersEvent event)throws IOException {
        event.registerShader(new ShaderInstance(event.getResourceProvider(),
                ResourceLocation.withDefaultNamespace("d2_menu_focus"),DefaultVertexFormat.POSITION_TEX),value->depthFilter=value);
        CharacterSubclassSelector.registerOutlineShader(event);
        NativeCharacterOptions.registerMaskShader(event);
        NativeVendorWidgets.registerRankShader(event);
        event.registerShader(new ShaderInstance(event.getResourceProvider(),
                ResourceLocation.withDefaultNamespace("d2_native_gui_backdrop"),DefaultVertexFormat.POSITION_TEX),value->shader=value);
    }
    // Apply on the cinematic quad only. World, inventory and foreground UI
    // use independent depth buffers and never enter the focus calculation.
    static void focus(NativeSubclassScene.Definition scene,TextureTarget target,boolean horizontal){
        var range=scene.focus();
        var filter=GuardianSkillIcons.menuFilter();
        float[] wideWeights=filter.wideWeights,wideOffsets=filter.wideOffsets;
        RenderSystem.setShader(()->depthFilter);
        RenderSystem.setShaderTexture(1,target.getDepthTextureId());
        depthFilter.getUniform("Focus").set(range.front(),range.start(),range.end(),range.back());
        depthFilter.getUniform("Clip").set(scene.camera().near(),scene.camera().far());
        depthFilter.getUniform("Weight").set(wideWeights[0],wideWeights[1],wideWeights[2],wideWeights[3]);
        depthFilter.getUniform("Offset").set(wideOffsets[0],wideOffsets[1],wideOffsets[2]);
        depthFilter.getUniform("Canvas").set(horizontal?1f/(scene.viewport().width()*1080):0,
                horizontal?0:1f/(scene.viewport().height()*1080));
    }
    private static float[] read(com.google.gson.JsonArray values,int count)throws IOException {
        if(values==null||values.size()!=count)throw new IOException("Invalid native GUI filter coefficient count");
        var result=new float[8];for(int i=0;i<count;i++)result[i]=values.get(i).getAsFloat();return result;
    }

    /** Called while a source page is prepared/resized, before a selection can be opened. */
    public static void prepare(){
        var main=Minecraft.getInstance().getMainRenderTarget();
        if(main.width==viewportWidth&&main.height==viewportHeight)return;
        int read=GL11.glGetInteger(GL30.GL_READ_FRAMEBUFFER_BINDING),draw=GL11.glGetInteger(GL30.GL_DRAW_FRAMEBUFFER_BINDING);
        int texture=GL11.glGetInteger(GL11.GL_TEXTURE_BINDING_2D);
        int[] viewport=new int[4];GL11.glGetIntegerv(GL11.GL_VIEWPORT,viewport);
        float[] clearColor=new float[4];GL11.glGetFloatv(GL11.GL_COLOR_CLEAR_VALUE,clearColor);
        TextureTarget staged=null;
        var down=new TextureTarget[3];
        var temp=new TextureTarget[3];
        try {
            staged=new TextureTarget(main.width,main.height,false,Minecraft.ON_OSX);
            staged.setFilterMode(GL11.GL_LINEAR);
            for(int i=0;i<3;i++){
                int width=Math.max(1,main.width>>(i+1)),height=Math.max(1,main.height>>(i+1));
                down[i]=new TextureTarget(width,height,false,Minecraft.ON_OSX);
                temp[i]=new TextureTarget(width,height,false,Minecraft.ON_OSX);
                down[i].setFilterMode(GL11.GL_LINEAR);temp[i].setFilterMode(GL11.GL_LINEAR);
            }
            var prior=original;original=staged;staged=prior;
            var priorLevels=levels;levels=down;down=priorLevels;
            var priorScratch=scratch;scratch=temp;temp=priorScratch;
            viewportWidth=main.width;viewportHeight=main.height;
        } finally {
            try {
                if(staged!=null)staged.destroyBuffers();
                for(var target:down)if(target!=null)target.destroyBuffers();
                for(var target:temp)if(target!=null)target.destroyBuffers();
            } finally {
                com.mojang.blaze3d.platform.GlStateManager._bindTexture(texture);
                GL30.glBindFramebuffer(GL30.GL_READ_FRAMEBUFFER,read);GL30.glBindFramebuffer(GL30.GL_DRAW_FRAMEBUFFER,draw);
                RenderSystem.viewport(viewport[0],viewport[1],viewport[2],viewport[3]);
                RenderSystem.clearColor(clearColor[0],clearColor[1],clearColor[2],clearColor[3]);
            }
        }
    }

    /** Coordinates use the caller's current GUI pose, just like the source bitmap. */
    public static void draw(GuiGraphics graphics,float x,float y,float width,float height){
        draw(graphics,x,y,width,height,1);
    }
    /** CUI bitmap opacity blends the filtered capture over the unfiltered region. */
    public static void draw(GuiGraphics graphics,float x,float y,float width,float height,float opacity){
        if(opacity<=0)return;
        graphics.flush();
        float[] mixWeights=GuardianSkillIcons.menuFilter().mixWeights;
        var mc=Minecraft.getInstance();var pose=graphics.pose().last().pose();
        float pixelsX=(float)viewportWidth/mc.getWindow().getGuiScaledWidth();
        float pixelsY=(float)viewportHeight/mc.getWindow().getGuiScaledHeight();
        int left=Math.clamp(Math.round((pose.m00()*x+pose.m10()*y+pose.m30())*pixelsX),0,viewportWidth);
        int top=Math.clamp(Math.round((pose.m01()*x+pose.m11()*y+pose.m31())*pixelsY),0,viewportHeight);
        int right=Math.clamp(Math.round((pose.m00()*(x+width)+pose.m10()*(y+height)+pose.m30())*pixelsX),0,viewportWidth);
        int bottom=Math.clamp(Math.round((pose.m01()*(x+width)+pose.m11()*(y+height)+pose.m31())*pixelsY),0,viewportHeight);
        int regionWidth=right-left,regionHeight=bottom-top;
        if(regionWidth<1||regionHeight<1)return;
        int read=GL11.glGetInteger(GL30.GL_READ_FRAMEBUFFER_BINDING),draw=GL11.glGetInteger(GL30.GL_DRAW_FRAMEBUFFER_BINDING);
        int[] viewport=new int[4];GL11.glGetIntegerv(GL11.GL_VIEWPORT,viewport);
        boolean depth=GL11.glIsEnabled(GL11.GL_DEPTH_TEST),cull=GL11.glIsEnabled(GL11.GL_CULL_FACE);
        boolean blend=GL11.glIsEnabled(GL11.GL_BLEND),scissor=GL11.glIsEnabled(GL11.GL_SCISSOR_TEST);
        boolean depthWrite=GL11.glGetBoolean(GL11.GL_DEPTH_WRITEMASK);
        int src=GL11.glGetInteger(GL14.GL_BLEND_SRC_RGB),dst=GL11.glGetInteger(GL14.GL_BLEND_DST_RGB);
        int srcAlpha=GL11.glGetInteger(GL14.GL_BLEND_SRC_ALPHA),dstAlpha=GL11.glGetInteger(GL14.GL_BLEND_DST_ALPHA);
        int texture0=RenderSystem.getShaderTexture(0),texture1=RenderSystem.getShaderTexture(1);
        var previousShader=RenderSystem.getShader();
        try{
            RenderSystem.disableDepthTest();RenderSystem.depthMask(false);RenderSystem.disableCull();RenderSystem.disableBlend();
            GL11.glDisable(GL11.GL_SCISSOR_TEST);
            // Native 18C1BBC caps the captured region at 1080 rows before building its levels.
            int workHeight=Math.min(1080,regionHeight);
            int workWidth=regionHeight>1080?(int)((long)regionWidth*1080/regionHeight):regionWidth;
            int halfW=Math.max(1,workWidth/2),halfH=Math.max(1,workHeight/2);
            int quarterW=Math.max(1,workWidth/4),quarterH=Math.max(1,workHeight/4);
            int eighthW=Math.max(1,workWidth/8),eighthH=Math.max(1,workHeight/8);
            if(opacity<1)blit(draw,left,viewportHeight-bottom,right,viewportHeight-top,
                    original.frameBufferId,0,0,regionWidth,regionHeight);
            blit(draw,left,viewportHeight-bottom,right,viewportHeight-top,levels[0].frameBufferId,0,0,halfW,halfH);
            blit(levels[0].frameBufferId,0,0,halfW,halfH,levels[1].frameBufferId,0,0,quarterW,quarterH);
            blit(levels[1].frameBufferId,0,0,quarterW,quarterH,levels[2].frameBufferId,0,0,eighthW,eighthH);
            filter(levels[2],scratch[2],eighthW,eighthH,true,false);
            filter(scratch[2],levels[2],eighthW,eighthH,false,false);
            mix(levels[1],levels[2],scratch[1],quarterW,quarterH,eighthW,eighthH,mixWeights[2]);
            filter(scratch[1],levels[1],quarterW,quarterH,true,true);
            filter(levels[1],scratch[1],quarterW,quarterH,false,true);
            mix(levels[0],scratch[1],scratch[0],halfW,halfH,quarterW,quarterH,mixWeights[1]);
            filter(scratch[0],levels[0],halfW,halfH,true,true);
            filter(levels[0],scratch[0],halfW,halfH,false,true);
            if(opacity>=1)blit(scratch[0].frameBufferId,0,0,halfW,halfH,draw,left,viewportHeight-bottom,right,viewportHeight-top);
            else {
                input(scratch[0],halfW,halfH,0);
                input(original,regionWidth,regionHeight,1);
                shader.getUniform("Mode").set(2);shader.getUniform("MixWeight").set(opacity);
                GL30.glBindFramebuffer(GL30.GL_DRAW_FRAMEBUFFER,draw);
                RenderSystem.viewport(left,viewportHeight-bottom,regionWidth,regionHeight);
                // Compose both captures explicitly: this shader's opaque pass
                // must not depend on ShaderInstance's cached blend state.
                drawQuad();
            }
        }finally{
            GL30.glBindFramebuffer(GL30.GL_READ_FRAMEBUFFER,read);GL30.glBindFramebuffer(GL30.GL_DRAW_FRAMEBUFFER,draw);
            RenderSystem.viewport(viewport[0],viewport[1],viewport[2],viewport[3]);
            if(scissor)GL11.glEnable(GL11.GL_SCISSOR_TEST);
            RenderSystem.depthMask(depthWrite);
            if(depth)RenderSystem.enableDepthTest();else RenderSystem.disableDepthTest();
            if(cull)RenderSystem.enableCull();else RenderSystem.disableCull();
            if(blend)RenderSystem.enableBlend();else RenderSystem.disableBlend();
            RenderSystem.blendFuncSeparate(src,dst,srcAlpha,dstAlpha);
            RenderSystem.setShaderTexture(0,texture0);RenderSystem.setShaderTexture(1,texture1);
            RenderSystem.setShader(()->previousShader);
        }
    }
    private static void blit(int source,int x0,int y0,int x1,int y1,int target,int u0,int v0,int u1,int v1){
        GL30.glBindFramebuffer(GL30.GL_READ_FRAMEBUFFER,source);GL30.glBindFramebuffer(GL30.GL_DRAW_FRAMEBUFFER,target);
        GL30.glBlitFramebuffer(x0,y0,x1,y1,u0,v0,u1,v1,GL11.GL_COLOR_BUFFER_BIT,GL11.GL_LINEAR);
    }
    private static void input(TextureTarget source,int width,int height,int slot){
        RenderSystem.setShaderTexture(slot,source.getColorTextureId());
        shader.getUniform(slot==0?"SourceSize":"SecondSize").set((float)width,(float)height);
        shader.getUniform(slot==0?"TextureSize":"SecondTextureSize").set((float)source.width,(float)source.height);
    }
    private static void filter(TextureTarget source,TextureTarget target,int width,int height,boolean horizontal,boolean wide){
        input(source,width,height,0);shader.getUniform("Mode").set(0);
        // Original D3D UV increases down; framebuffer texture V increases up in this GL pass.
        shader.getUniform("Direction").set(horizontal?1f:0f,horizontal?0f:-1f);
        var filter=GuardianSkillIcons.menuFilter();
        float[] weights=wide?filter.wideWeights:filter.narrowWeights,offsets=wide?filter.wideOffsets:filter.narrowOffsets;
        shader.getUniform("Weight0").set(weights[0],weights[1],weights[2],weights[3]);
        shader.getUniform("Weight1").set(weights[4],weights[5],weights[6],weights[7]);
        shader.getUniform("Offset0").set(offsets[0],offsets[1],offsets[2],offsets[3]);
        shader.getUniform("Offset1").set(offsets[4],offsets[5],offsets[6],offsets[7]);
        shader.getUniform("TapCount").set(wide?7:5);quad(target,width,height);
    }
    private static void mix(TextureTarget first,TextureTarget second,TextureTarget target,int width,int height,int secondWidth,int secondHeight,float weight){
        input(first,width,height,0);input(second,secondWidth,secondHeight,1);
        shader.getUniform("Mode").set(1);shader.getUniform("MixWeight").set(weight);quad(target,width,height);
    }
    private static void quad(TextureTarget target,int width,int height){
        GL30.glBindFramebuffer(GL30.GL_DRAW_FRAMEBUFFER,target.frameBufferId);RenderSystem.viewport(0,0,width,height);
        drawQuad();
    }
    private static void drawQuad(){
        RenderSystem.setShader(()->shader);
        var buffer=Tesselator.getInstance().begin(VertexFormat.Mode.QUADS,DefaultVertexFormat.POSITION_TEX);
        buffer.addVertex(-1,-1,0).setUv(0,0);buffer.addVertex(1,-1,0).setUv(1,0);
        buffer.addVertex(1,1,0).setUv(1,1);buffer.addVertex(-1,1,0).setUv(0,1);
        BufferUploader.drawWithShader(buffer.buildOrThrow());
    }
}
