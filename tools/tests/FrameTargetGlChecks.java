package com.atlanticpho.destiny2mod.client.render;

import com.mojang.blaze3d.pipeline.TextureTarget;
import com.mojang.blaze3d.systems.RenderSystem;
import org.lwjgl.glfw.GLFW;
import org.lwjgl.opengl.*;

/** Hidden GL regression for real MC targets. No game launch or input. */
public final class FrameTargetGlChecks {
    private static void check(boolean condition,String message){
        if(!condition)throw new AssertionError(message);
    }
    private static void clean(String stage){
        int error=GL11.glGetError();
        check(error==0,stage+" GL error "+Integer.toHexString(error));
    }
    private static void fill(TextureTarget target,float value){
        target.bindWrite(true);
        GL11.glClearDepth(value);
        GL11.glClear(GL11.GL_DEPTH_BUFFER_BIT);
    }
    private static void snapshot(SceneDepth copy,TextureTarget main,TextureTarget other,boolean draw){
        fill(main,.25f);
        fill(other,.75f);
        GL30.glBindFramebuffer(GL30.GL_READ_FRAMEBUFFER,main.frameBufferId);
        int prior=GL11.glGetInteger(GL11.GL_TEXTURE_BINDING_2D);
        int unpack=GL15.glGenBuffers();
        GL15.glBindBuffer(GL21.GL_PIXEL_UNPACK_BUFFER,unpack);
        RenderSystem.enableScissor(0,0,1,1);
        int result=copy.capture(main,draw);
        check(GL11.glGetInteger(GL30.GL_READ_FRAMEBUFFER_BINDING)==main.frameBufferId,"read FBO leaked");
        check(GL11.glGetInteger(GL30.GL_DRAW_FRAMEBUFFER_BINDING)==other.frameBufferId,"draw FBO leaked");
        check(GL11.glGetInteger(GL11.GL_TEXTURE_BINDING_2D)==prior,"texture binding leaked");
        check(GL11.glGetInteger(GL21.GL_PIXEL_UNPACK_BUFFER_BINDING)==unpack,"PBO binding leaked");
        check(GL11.glIsEnabled(GL11.GL_SCISSOR_TEST),"scissor leaked");
        RenderSystem.disableScissor();
        GL15.glBindBuffer(GL21.GL_PIXEL_UNPACK_BUFFER,0);
        GL15.glDeleteBuffers(unpack);
        check(result!=main.getDepthTextureId()&&result!=other.getDepthTextureId(),"depth alias");
        float[] values=new float[main.width*main.height];
        GL11.glBindTexture(GL11.GL_TEXTURE_2D,result);
        GL11.glGetTexImage(GL11.GL_TEXTURE_2D,0,GL11.GL_DEPTH_COMPONENT,GL11.GL_FLOAT,values);
        GL11.glBindTexture(GL11.GL_TEXTURE_2D,prior);
        for(float v:values)check(Math.abs(v-(draw?.75f:.25f))<.0001,"wrong snapshot "+v);
        clean("snapshot");
    }
    private static void mrt(){
        int fbo,offset,metadata,depth;
        int prior=GL11.glGetInteger(GL11.GL_TEXTURE_BINDING_2D);
        int read=GL11.glGetInteger(GL30.GL_READ_FRAMEBUFFER_BINDING);
        int draw=GL11.glGetInteger(GL30.GL_DRAW_FRAMEBUFFER_BINDING);
        try(var owned=new FrameTarget.Attachments()){
            fbo=owned.framebuffer();
            GL30.glBindFramebuffer(GL30.GL_FRAMEBUFFER,fbo);
            offset=owned.texture();
            GL11.glBindTexture(GL11.GL_TEXTURE_2D,offset);
            FrameTarget.allocateColor(9,5,GL30.GL_RGBA16F,GL11.GL_NEAREST);
            FrameTarget.attach(GL30.GL_COLOR_ATTACHMENT0,offset);
            metadata=owned.texture();
            GL11.glBindTexture(GL11.GL_TEXTURE_2D,metadata);
            FrameTarget.allocateColor(9,5,GL30.GL_RGBA32F,GL11.GL_NEAREST);
            FrameTarget.attach(GL30.GL_COLOR_ATTACHMENT1,metadata);
            depth=owned.texture();
            GL11.glBindTexture(GL11.GL_TEXTURE_2D,depth);
            SceneDepth.allocate(9,5,GL30.GL_DEPTH32F_STENCIL8);
            FrameTarget.attach(SceneDepth.attachment(GL30.GL_DEPTH32F_STENCIL8),depth);
            GL20.glDrawBuffers(new int[]{GL30.GL_COLOR_ATTACHMENT0,GL30.GL_COLOR_ATTACHMENT1});
            FrameTarget.checkDraw();
            GL30.glClearBufferfv(GL11.GL_COLOR,0,new float[]{-1.5f,2,3,4});
            GL30.glClearBufferfv(GL11.GL_COLOR,1,new float[]{100000f,2,3,4});
            float[] pixel=new float[4];
            GL11.glReadBuffer(GL30.GL_COLOR_ATTACHMENT0);
            GL11.glReadPixels(0,0,1,1,GL11.GL_RGBA,GL11.GL_FLOAT,pixel);
            check(pixel[0]==-1.5f,"signed distortion");
            GL11.glReadBuffer(GL30.GL_COLOR_ATTACHMENT1);
            GL11.glReadPixels(0,0,1,1,GL11.GL_RGBA,GL11.GL_FLOAT,pixel);
            check(pixel[0]==100000f,"32-bit metadata");
        }finally{
            FrameTarget.restore(read,draw);
            GL11.glBindTexture(GL11.GL_TEXTURE_2D,prior);
        }
        check(!GL30.glIsFramebuffer(fbo)&&!GL11.glIsTexture(offset)
            &&!GL11.glIsTexture(metadata)&&!GL11.glIsTexture(depth),"MRT leak");
        clean("MRT");
        System.out.println("PASS RGBA16F + RGBA32F + D32FS8 MRT");
    }
    private static void region(PostProcess.Bloom chain){
        var target=chain.hdr();
        target.bindWrite(true);
        RenderSystem.disableScissor();
        GL30.glClearBufferfv(GL11.GL_COLOR,0,new float[]{4,2,1,1});
        RenderSystem.viewport(1,2,13,11);
        RenderSystem.enableScissor(1,2,7,6);
        RenderSystem.depthMask(true);
        try(var ignored=new PostProcess.State()){
            PostProcess.clear(target,new ProjectileHdrRegion.Rect(3,4,8,9));
            RenderSystem.depthMask(false);
        }
        int[] box=new int[4];
        GL11.glGetIntegerv(GL11.GL_SCISSOR_BOX,box);
        check(GL11.glIsEnabled(GL11.GL_SCISSOR_TEST)&&java.util.Arrays.equals(box,new int[]{1,2,7,6}),"scissor restore");
        check(GL11.glGetBoolean(GL11.GL_DEPTH_WRITEMASK),"depth mask restore");
        GL11.glGetIntegerv(GL11.GL_VIEWPORT,box);
        check(java.util.Arrays.equals(box,new int[]{1,2,13,11}),"viewport restore");
        RenderSystem.disableScissor();
        float[] pixels=new float[target.width*target.height*4];
        GL11.glReadPixels(0,0,target.width,target.height,GL11.GL_RGBA,GL11.GL_FLOAT,pixels);
        for(int y=0;y<target.height;y++)for(int x=0;x<target.width;x++){
            float expected=x>=3&&x<8&&y>=4&&y<9?0:4;
            check(pixels[(x+y*target.width)*4]==expected,"scissor or HDR clamping");
        }
        clean("region");
    }
    private static void test(){
        try(var a=new FrameTarget(GL11.GL_RGBA8,GL11.GL_NEAREST);
            var b=new FrameTarget(GL30.GL_RGBA16F,GL11.GL_LINEAR);
            var snapshot=new SceneDepth();var bloom=new PostProcess.Bloom()){
            int id=0;
            for(int[] size:new int[][]{{37,23,0},{37,23,1},{37,23,0},{79,48,0},{1,1,0}}){
                int w=size[0],h=size[1];
                boolean stencil=size[2]!=0;
                var main=a.get(w,h,true,stencil);
                check(a.get(w,h,true,stencil)==main,"unnecessary recreation");
                var other=b.get(w,h,true,false);
                clean("allocate");
                snapshot(snapshot,main,other,false);
                if(id!=0)check(id==snapshot.texture(),"depth ID changed");
                id=snapshot.texture();
                snapshot(snapshot,main,other,true);
                int depthId=main.getDepthTextureId();
                check(a.copyDrawColor()==main.getColorTextureId(),"refraction copy");
                check(main.getDepthTextureId()==depthId,"refraction depth attachment");
                check(GL11.glGetInteger(GL30.GL_DRAW_FRAMEBUFFER_BINDING)==other.frameBufferId,"refraction FBO");
                main.bindWrite(true);
                float[] z=new float[1];
                GL11.glReadPixels(0,0,1,1,GL11.GL_DEPTH_COMPONENT,GL11.GL_FLOAT,z);
                check(Math.abs(z[0]-.25f)<.0001f,"color copy changed depth");
                check(snapshot.width()==w&&snapshot.height()==h,"wrong dimensions");
                bloom.resize(main,false);
                check(bloom.matches(main)&&bloom.first().width==Math.max(1,w/2)
                    &&bloom.second().height==Math.max(1,h/2),"bloom dimensions");
                if(w>=9)region(bloom);
                check(bloom.bindReadOnlyDepth(main),"depth borrowing failed");
                bloom.detachDepth();
                check(GL30.glGetFramebufferAttachmentParameteri(GL30.GL_DRAW_FRAMEBUFFER,GL30.GL_DEPTH_ATTACHMENT,
                    GL30.GL_FRAMEBUFFER_ATTACHMENT_OBJECT_TYPE)==GL11.GL_NONE,"depth not detached");
                int borrowed=main.getDepthTextureId();
                bloom.resize(main,true);
                check(GL11.glIsTexture(borrowed)&&bloom.hdr().getDepthTextureId()!=borrowed,"borrowed ownership");
                bloom.hdr().copyDepthFrom(main);
                main.copyDepthFrom(bloom.hdr());
                clean("round trip");
                int prior=GL11.glGetInteger(GL11.GL_TEXTURE_BINDING_2D);
                GL11.glBindTexture(GL11.GL_TEXTURE_2D,bloom.first().getColorTextureId());
                check(GL11.glGetTexLevelParameteri(GL11.GL_TEXTURE_2D,0,GL11.GL_TEXTURE_INTERNAL_FORMAT)==GL30.GL_RGBA16F,"HDR precision");
                check(GL11.glGetTexParameteri(GL11.GL_TEXTURE_2D,GL11.GL_TEXTURE_MIN_FILTER)==GL11.GL_LINEAR,"bloom filter");
                GL11.glBindTexture(GL11.GL_TEXTURE_2D,prior);
                System.out.println("PASS depth, refraction, state, borrow, scissor, HDR "+w+"x"+h+" stencil="+stencil);
            }
            int fbo=bloom.hdr().frameBufferId,texture=bloom.hdr().getColorTextureId();
            bloom.close();snapshot.close();
            check(!GL30.glIsFramebuffer(fbo)&&!GL11.glIsTexture(texture)&&!GL11.glIsTexture(id),"leak");
        }
        clean("release");
    }
    public static void main(String[] args) throws ReflectiveOperationException{
        check(GLFW.glfwInit(),"GLFW");
        GLFW.glfwWindowHint(GLFW.GLFW_VISIBLE,GLFW.GLFW_FALSE);
        GLFW.glfwWindowHint(GLFW.GLFW_FOCUSED,GLFW.GLFW_FALSE);
        GLFW.glfwWindowHint(GLFW.GLFW_CONTEXT_VERSION_MAJOR,3);
        GLFW.glfwWindowHint(GLFW.GLFW_CONTEXT_VERSION_MINOR,3);
        long window=GLFW.glfwCreateWindow(16,16,"Offscreen targets",0,0);
        check(window!=0,"hidden GL context");
        try{
            GLFW.glfwMakeContextCurrent(window);
            GL.createCapabilities();
            RenderSystem.initRenderThread();
            System.out.println(GL11.glGetString(GL11.GL_RENDERER));
            mrt();
            // This standalone JVM has no config loader. Exercise both NeoForge
            // attachment conventions without reading or writing the user's config.
            var cache=net.neoforged.neoforge.common.ModConfigSpec.ConfigValue.class.getDeclaredField("cachedValue");
            cache.setAccessible(true);
            var option=net.neoforged.neoforge.common.NeoForgeConfig.CLIENT.useCombinedDepthStencilAttachment;
            for(boolean combined:new boolean[]{true,false}){
                cache.set(option,combined);
                System.out.println("combined="+combined);
                test();
            }
            System.out.println("FrameTargetGlChecks PASS");
        }finally{
            GLFW.glfwDestroyWindow(window);
            GLFW.glfwTerminate();
        }
    }
}
