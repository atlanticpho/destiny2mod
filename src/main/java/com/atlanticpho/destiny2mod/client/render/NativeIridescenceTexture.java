package com.atlanticpho.destiny2mod.client.render;

import com.google.gson.JsonParser;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimplePreparableReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;
import org.lwjgl.opengl.*;
import org.lwjgl.system.MemoryUtil;

/** One 64 KiB source lookup shared by the native Gear shader and opaque Lens
 * programs. The resource owner validates CPU input at reload and publishes GPU
 * storage at apply; shader draws only borrow the published texture ID. */
public final class NativeIridescenceTexture extends SimplePreparableReloadListener<NativeIridescenceTexture.Prepared> implements AutoCloseable {
    public static final NativeIridescenceTexture INSTANCE=new NativeIridescenceTexture();
    public static final ResourceLocation MANIFEST=ResourceLocation.fromNamespaceAndPath("destiny2_shared","native/iridescence_lookup.json");
    record Prepared(int width,int height,byte[] pixels) {}
    private static int textureId;
    private NativeIridescenceTexture() {}
    public static boolean available(){return textureId!=0;}
    public static int getTextureId(){return textureId;}
    public static boolean bind(int unit){
        if(textureId==0)return false;
        RenderSystem.setShaderTexture(unit,textureId);return true;
    }
    @Override protected Prepared prepare(ResourceManager manager,ProfilerFiller profiler){
        try{return read(manager);}catch(IOException failure){throw new java.io.UncheckedIOException(failure);}
    }
    static Prepared read(ResourceManager manager)throws IOException{
        ResourceLocation pixels;int width,height;
        try(var reader=manager.openAsReader(MANIFEST)) {
            var json=JsonParser.parseReader(reader).getAsJsonObject();
            if(!"destiny_iridescence_lut_v1".equals(json.get("schema").getAsString())
                || !"RGBA16F".equals(json.get("format").getAsString())
                || !"little-endian".equals(json.get("byte_order").getAsString()))
                throw new IOException("Unsupported native iridescence texture format");
            pixels=ResourceLocation.parse(json.get("resource").getAsString());
            width=json.get("width").getAsInt();height=json.get("height").getAsInt();

        }catch(RuntimeException exception) { throw new IOException("Invalid iridescence manifest: "+MANIFEST,exception); }
        if(width<=0||height<=0||width>2048||height>2048)throw new IOException("Invalid iridescence lookup size");
        byte[] bytes=new byte[width*height*8];
        try(var input=manager.open(pixels)){
            if(input.readNBytes(bytes,0,bytes.length)!=bytes.length)throw new IOException("Truncated native half-float lookup: "+pixels);
        }


        return new Prepared(width,height,bytes);
    }
    @Override protected void apply(Prepared prepared,ResourceManager manager,ProfilerFiller profiler){
        RenderSystem.assertOnRenderThreadOrInit();
        int next=upload(prepared),old=textureId;textureId=next;
        if(old!=0)GlStateManager._deleteTexture(old);
    }
    private static int upload(Prepared prepared){
        ByteBuffer upload=MemoryUtil.memAlloc(prepared.pixels.length);
        int next=GL11.glGenTextures();
        int previous=GL11.glGetInteger(GL11.GL_TEXTURE_BINDING_2D);
        try(var ignored=UploadState.littleEndian16()){
            upload.put(prepared.pixels).flip();
            GlStateManager._bindTexture(next);
            GL11.glTexImage2D(GL11.GL_TEXTURE_2D,0,GL30.GL_RGBA16F,prepared.width,prepared.height,0,GL11.GL_RGBA,GL30.GL_HALF_FLOAT,upload);
            GlStateManager._texParameter(GL11.GL_TEXTURE_2D,GL11.GL_TEXTURE_MIN_FILTER,GL11.GL_LINEAR);
            GlStateManager._texParameter(GL11.GL_TEXTURE_2D,GL11.GL_TEXTURE_MAG_FILTER,GL11.GL_LINEAR);
            GlStateManager._texParameter(GL11.GL_TEXTURE_2D,GL11.GL_TEXTURE_WRAP_S,GL12.GL_CLAMP_TO_EDGE);
            GlStateManager._texParameter(GL11.GL_TEXTURE_2D,GL11.GL_TEXTURE_WRAP_T,GL12.GL_CLAMP_TO_EDGE);
            GlStateManager._texParameter(GL11.GL_TEXTURE_2D,GL12.GL_TEXTURE_BASE_LEVEL,0);
            GlStateManager._texParameter(GL11.GL_TEXTURE_2D,GL12.GL_TEXTURE_MAX_LEVEL,0);
            return next;
        }catch(RuntimeException|Error failure){GlStateManager._deleteTexture(next);throw failure;}
        finally{
            GlStateManager._bindTexture(previous);MemoryUtil.memFree(upload);
        }
    }
    @Override public void close(){if(textureId!=0){GlStateManager._deleteTexture(textureId);textureId=0;}}
}
