package com.atlanticpho.destiny2mod.client.render;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.systems.RenderSystem;
import java.nio.ByteOrder;
import org.lwjgl.glfw.GLFW;
import org.lwjgl.opengl.*;
import org.lwjgl.system.MemoryUtil;

/** Real driver texel/metadata parity and ownership across partial transfers. */
public final class PreparedTextureUploadChecks {
    private static int checks;
    private static void check(boolean value,String message){checks++;if(!value)throw new AssertionError(message);}
    private static int pixel(int x,int y){return 0xff000000|((x*7)&255)<<16|((y*13)&255)<<8|((x+y)&255);}
    private static NativeImage image(int width,int height){
        var image=new NativeImage(width,height,false);
        for(int y=0;y<height;y++)for(int x=0;x<width;x++)image.setPixelRGBA(x,y,pixel(x,y));
        return image;
    }
    private static void closed(NativeImage image){
        try{image.getPixelRGBA(0,0);throw new AssertionError("owned image not released");}
        catch(IllegalStateException expected){checks++;}
    }
    private static void checkMipPublication(){
        int texture=GL11.glGenTextures();
        try(var batch=new PreparedTextureUploads.Batch()){
            int[] mip=new int[128*128];
            for(int y=0;y<128;y++)for(int x=0;x<128;x++)mip[y*128+x]=pixel(x*8,y*8);
            new WeaponBodyMips.Tail(3,128,128,mip,null,null,null).upload(texture,true,false);
            check(GL11.glGetError()==GL11.GL_NO_ERROR,"source mip upload");
            int fb=GL30.glGenFramebuffers();
            try{
                GL30.glBindFramebuffer(GL30.GL_READ_FRAMEBUFFER,fb);
                GL30.glFramebufferTexture2D(GL30.GL_READ_FRAMEBUFFER,GL30.GL_COLOR_ATTACHMENT0,GL11.GL_TEXTURE_2D,texture,3);
                check(GL30.glCheckFramebufferStatus(GL30.GL_READ_FRAMEBUFFER)==GL30.GL_FRAMEBUFFER_COMPLETE,"source mip readable");
                var texel=org.lwjgl.BufferUtils.createByteBuffer(4);
                GL11.glReadPixels(50,36,1,1,GL11.GL_RGBA,GL11.GL_UNSIGNED_BYTE,texel);
                check(texel.getInt(0)==mip[36*128+50],"original source mip visible before level zero");
            }finally{GL30.glBindFramebuffer(GL30.GL_READ_FRAMEBUFFER,0);GL30.glDeleteFramebuffers(fb);}
            batch.refine(image(1024,1024),texture,true,false,()->true);
            while(batch.pending()){
                check(GL11.glGetTexParameteri(GL11.GL_TEXTURE_2D,GL12.GL_TEXTURE_BASE_LEVEL)==3,"partial level zero must remain invisible");
                advance(batch);
            }
            check(GL11.glGetTexParameteri(GL11.GL_TEXTURE_2D,GL12.GL_TEXTURE_BASE_LEVEL)==0,"full source published");
            var read=MemoryUtil.memAlloc(4*1024*1024).order(ByteOrder.nativeOrder());
            try{
                GL11.glGetTexImage(GL11.GL_TEXTURE_2D,0,GL11.GL_RGBA,GL11.GL_UNSIGNED_BYTE,read);
                for(int y=0;y<1024;y++)for(int x=0;x<1024;x++)
                    check(read.getInt(4*(y*1024+x))==pixel(x,y),"full source texel");
            }finally{MemoryUtil.memFree(read);}
        }finally{com.mojang.blaze3d.platform.GlStateManager._deleteTexture(texture);}
    }
    private static boolean advance(PreparedTextureUploads.Batch batch){
        try(var state=UploadState.textures()){return batch.advance(state);}
    }
    public static void main(String[] args){
        check(GLFW.glfwInit(),"GLFW");GLFW.glfwWindowHint(GLFW.GLFW_VISIBLE,GLFW.GLFW_FALSE);
        GLFW.glfwWindowHint(GLFW.GLFW_CONTEXT_VERSION_MAJOR,3);GLFW.glfwWindowHint(GLFW.GLFW_CONTEXT_VERSION_MINOR,3);
        GLFW.glfwWindowHint(GLFW.GLFW_OPENGL_PROFILE,GLFW.GLFW_OPENGL_CORE_PROFILE);
        long window=GLFW.glfwCreateWindow(32,32,"prepared transfers",0,0);check(window!=0,"hidden GL context");
        try{
            GLFW.glfwMakeContextCurrent(window);GL.createCapabilities();RenderSystem.initRenderThread();
            checkMipPublication();
            int texture=GL11.glGenTextures();
            try(var batch=new PreparedTextureUploads.Batch()){
                var input=image(257,1100);
                try(var scope=batch.bind()){
                    check(PreparedTextureUploads.current()==batch,"active owner");
                    try(var child=new PreparedTextureUploads.Batch();var nested=child.bind()){check(PreparedTextureUploads.current()==child,"nested owner");}
                    check(PreparedTextureUploads.current()==batch,"outer owner restored");
                    batch.simple(input,texture,true,true);
                }
                check(PreparedTextureUploads.current()==null,"scope cleared");
                check(batch.slices()==0&&batch.pending(),"enqueue performs no transfer");
                advance(batch);check(batch.slices()==0&&batch.pending(),"allocation is its own step");
                advance(batch);check(batch.slices()==1&&batch.pending(),"first transfer bounded below entire image");
                check(input.getPixelRGBA(0,1099)==pixel(0,1099),"image alive between steps");
                while(advance(batch)){}
                check(batch.bytes()==257L*1100*4&&batch.slices()==3,"all bytes transferred once across nondivisible row boundary");
                closed(input);
                GL11.glBindTexture(GL11.GL_TEXTURE_2D,texture);
                check(GL11.glGetTexParameteri(GL11.GL_TEXTURE_2D,GL11.GL_TEXTURE_MIN_FILTER)==GL11.GL_LINEAR,"original blur");
                check(GL11.glGetTexParameteri(GL11.GL_TEXTURE_2D,GL11.GL_TEXTURE_WRAP_S)==GL12.GL_CLAMP_TO_EDGE,"original clamp");
                check(GL11.glGetTexParameteri(GL11.GL_TEXTURE_2D,GL12.GL_TEXTURE_MAX_LEVEL)==0,"original simple mip count");
                var bytes=MemoryUtil.memAlloc(257*1100*4).order(ByteOrder.nativeOrder());
                try{
                    GL11.glPixelStorei(GL11.GL_PACK_ALIGNMENT,1);
                    GL11.glGetTexImage(GL11.GL_TEXTURE_2D,0,GL11.GL_RGBA,GL11.GL_UNSIGNED_BYTE,bytes);
                    for(int y=0;y<1100;y++)for(int x=0;x<257;x++)check(bytes.getInt((y*257+x)*4)==pixel(x,y),"exact row/source offset texel");
                }finally{MemoryUtil.memFree(bytes);}
            }finally{GL11.glDeleteTextures(texture);}
            var canceled=image(1,1);var cancel=new PreparedTextureUploads.Batch();cancel.simple(canceled,0,false,false);cancel.close();cancel.close();closed(canceled);
            var borrowed=image(1,1);var borrow=new PreparedTextureUploads.Batch();borrow.image(borrowed,0,0,GL11.GL_RGBA8,false,false,false);borrow.close();
            check(borrowed.getPixelRGBA(0,0)==pixel(0,0),"raw mip owner retained on cancellation");borrowed.close();
            Object shared=new Object();int[] retired={0};
            try(var producer=new PreparedTextureUploads.Batch();var consumer=new PreparedTextureUploads.Batch()){
                try(var scope=producer.bind()){producer.after(()->{});producer.texture(shared,()->retired[0]++);}
                try(var scope=consumer.bind()){consumer.texture(shared,()->{throw new AssertionError("borrower retired owner");});}
                check(consumer.pending()&&!advance(consumer),"registered shared texture waits for its producer without blocking");
                check(advance(producer)&&!producer.pending()&&!consumer.pending(),"shared readiness follows actual transfer completion");
            }
            check(retired[0]==0,"completed original texture stays with its resource owner");
            try(var producer=new PreparedTextureUploads.Batch();var consumer=new PreparedTextureUploads.Batch()){
                try(var scope=producer.bind()){producer.after(()->{});producer.texture(shared,()->retired[0]++);}
                try(var scope=consumer.bind()){consumer.texture(shared,()->{});}
                producer.close();check(retired[0]==1,"partial storage retired exactly once");
                try{consumer.pending();throw new AssertionError("canceled shared transfer became ready");}catch(IllegalStateException expected){checks++;}
            }
            var dynamicPixels=image(257,1100);
            try(var batch=new PreparedTextureUploads.Batch()){
                PreparedDynamicTexture dynamic;
                try(var scope=batch.bind()){dynamic=new PreparedDynamicTexture(dynamicPixels);}
                try{
                    check(batch.pending()&&batch.slices()==0,"dynamic image transfer deferred");
                    while(advance(batch)){}
                    check(dynamic.getPixels()==dynamicPixels&&dynamicPixels.getPixelRGBA(0,1099)==pixel(0,1099),"dynamic texture keeps original pixel ownership");
                    try(var copies=new PreparedTextureUploads.Batch()){
                        SourceAtlasTexture copy;
                        try(var scope=copies.bind()){
                            copy=new SourceAtlasTexture(dynamic);
                            check(!PreparedTextureUploads.ready(copy),"private copy not ready on storage registration");
                        }
                        try{
                            while(advance(copies)){}
                            check(PreparedTextureUploads.ready(copy),"private copy ready after complete transfer");
                            GL11.glBindTexture(GL11.GL_TEXTURE_2D,copy.getId());
                            var pixels=MemoryUtil.memAlloc(257*1100*4).order(ByteOrder.nativeOrder());
                            try{
                                GL11.glGetTexImage(GL11.GL_TEXTURE_2D,0,GL11.GL_RGBA,GL11.GL_UNSIGNED_BYTE,pixels);
                                for(int y=0;y<1100;y++)for(int x=0;x<257;x++)check(pixels.getInt((y*257+x)*4)==pixel(x,y),"private GPU copy preserves exact texels across rows");
                            }finally{MemoryUtil.memFree(pixels);}
                        }finally{copy.close();}
                    }
                    check(dynamic.getPixels()==dynamicPixels&&GL11.glIsTexture(dynamic.getId()),"private copy never retires its borrowed factory source");
                    var cancelCopy=new PreparedTextureUploads.Batch();SourceAtlasTexture abandoned;
                    int hostRead=GL11.glGetInteger(GL30.GL_READ_FRAMEBUFFER_BINDING);
                    try(var scope=cancelCopy.bind()){abandoned=new SourceAtlasTexture(dynamic);}
                    int abandonedId=abandoned.getId();cancelCopy.close();cancelCopy.close();
                    check(!GL11.glIsTexture(abandonedId)&&GL11.glIsTexture(dynamic.getId()),"cancel retires private storage and keeps borrowed source");
                    check(GL11.glGetInteger(GL30.GL_READ_FRAMEBUFFER_BINDING)==hostRead,"private copy cancellation preserves host framebuffer");
                }catch(java.io.IOException failure){throw new AssertionError(failure);}
                finally{dynamic.close();}
            }
            closed(dynamicPixels);
            var defaultPixels=new NativeImage(1,1,false);defaultPixels.setPixelRGBA(0,0,0xffe19247);
            var defaultChannel=new PreparedDynamicTexture(defaultPixels);
            try(var copies=new PreparedTextureUploads.Batch()){
                GL11.glEnable(GL11.GL_SCISSOR_TEST);GL11.glScissor(3,2,1,1);
                int hostDraw=GL11.glGetInteger(GL30.GL_DRAW_FRAMEBUFFER_BINDING);
                SourceAtlasTexture expanded;
                try(var scope=copies.bind()){expanded=new SourceAtlasTexture(defaultChannel,17,11);}
                try{
                    while(advance(copies)){}
                    check(expanded.width()==17&&expanded.height()==11,"Iris constant input expands to the writable colour atlas dimensions");
                    check(GL11.glIsEnabled(GL11.GL_SCISSOR_TEST)&&GL11.glGetInteger(GL30.GL_DRAW_FRAMEBUFFER_BINDING)==hostDraw,"GPU expansion restores host draw state");
                    GL11.glBindTexture(GL11.GL_TEXTURE_2D,expanded.getId());var pixels=MemoryUtil.memAlloc(17*11*4).order(ByteOrder.nativeOrder());
                    try{
                        GL11.glGetTexImage(GL11.GL_TEXTURE_2D,0,GL11.GL_RGBA,GL11.GL_UNSIGNED_BYTE,pixels);
                        for(int i=0;i<17*11;i++)check(pixels.getInt(i*4)==0xffe19247,"constant companion content covers every writable texel");
                    }finally{MemoryUtil.memFree(pixels);}
                }finally{expanded.close();GL11.glDisable(GL11.GL_SCISSOR_TEST);}
                check(GL11.glIsTexture(defaultChannel.getId()),"private atlas never owns Iris default input");
            }catch(java.io.IOException failure){throw new AssertionError(failure);}
            finally{defaultChannel.close();}
            check(GL11.glGetError()==GL11.GL_NO_ERROR,"no GL errors");
            System.out.println("PreparedTextureUploadChecks PASS checks="+checks+" actual_GL=true actual_client=false");
        }finally{GLFW.glfwDestroyWindow(window);GLFW.glfwTerminate();}
    }
}
