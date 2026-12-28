package com.atlanticpho.destiny2mod.client.render;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import org.lwjgl.opengl.*;
import org.lwjgl.system.MemoryUtil;

/** Original BC1 sRGB/BC4/BC5 blocks or RGBA8 sRGB bytes, with hardware decoding. */
final class NativeDdsTexture extends AbstractTexture {
    static NativeDdsTexture bc4(ResourceLocation resource){return new NativeDdsTexture(resource,80);}
    private final ResourceLocation resource;
    private final int format;
    NativeDdsTexture(ResourceLocation resource,int format) {
        if(format!=72 && format!=80 && format!=83 && format!=29)throw new IllegalArgumentException("Expected BC1 sRGB, BC4/BC5 UNORM or RGBA8 sRGB");
        this.resource=resource;this.format=format;
    }
    @Override public void load(ResourceManager manager) throws IOException {
        RenderSystem.assertOnRenderThreadOrInit();
        byte[] data;try(var input=manager.open(resource)){data=input.readAllBytes();}
        ByteBuffer header=ByteBuffer.wrap(data).order(ByteOrder.LITTLE_ENDIAN);
        if(data.length<148 || header.getInt(0)!=0x20534444 || header.getInt(4)!=124
            || header.getInt(84)!=0x30315844 || header.getInt(128)!=format || header.getInt(132)!=3
            || header.getInt(136)!=0 || header.getInt(140)!=1)throw new IOException("Invalid native DDS: "+resource);
        int height=header.getInt(12),width=header.getInt(16);
        if(width<=0 || height<=0 || width>4096 || height>4096)throw new IOException("Invalid DDS dimensions");
        if(format==72 && !GL.getCapabilities().GL_EXT_texture_compression_s3tc)throw new IOException("Native BC1 requires S3TC support");
        int bytes=format==29?width*height*4:((width+3)/4)*((height+3)/4)*(format==80 || format==72?8:16);
        if(data.length<148+bytes)throw new IOException("Truncated native DDS payload");
        ByteBuffer blocks=MemoryUtil.memAlloc(bytes);int previous=GL11.glGetInteger(GL11.GL_TEXTURE_BINDING_2D);
        var caps=GL.getCapabilities();
        boolean blockStore=format!=29&&(caps.OpenGL42||caps.GL_ARB_compressed_texture_pixel_storage);
        try(var ignored=blockStore?UploadState.blocks():UploadState.packed2D()) {
            blocks.put(data,148,bytes).flip();GlStateManager._bindTexture(getId());
            if(format==29)GL11.glTexImage2D(GL11.GL_TEXTURE_2D,0,GL21.GL_SRGB8_ALPHA8,width,height,0,GL11.GL_RGBA,GL11.GL_UNSIGNED_BYTE,blocks);
            else GL13.glCompressedTexImage2D(GL11.GL_TEXTURE_2D,0,format==72?EXTTextureSRGB.GL_COMPRESSED_SRGB_ALPHA_S3TC_DXT1_EXT:format==80?GL30.GL_COMPRESSED_RED_RGTC1:GL30.GL_COMPRESSED_RG_RGTC2,width,height,0,blocks);
            GlStateManager._texParameter(GL11.GL_TEXTURE_2D,GL11.GL_TEXTURE_MIN_FILTER,GL11.GL_LINEAR);
            GlStateManager._texParameter(GL11.GL_TEXTURE_2D,GL11.GL_TEXTURE_MAG_FILTER,GL11.GL_LINEAR);
            GlStateManager._texParameter(GL11.GL_TEXTURE_2D,GL11.GL_TEXTURE_WRAP_S,GL11.GL_REPEAT);
            GlStateManager._texParameter(GL11.GL_TEXTURE_2D,GL11.GL_TEXTURE_WRAP_T,GL11.GL_REPEAT);
            // Only the verified top mip is installed. Native -0.5 bias has no effect at level 0.
            GlStateManager._texParameter(GL11.GL_TEXTURE_2D,GL12.GL_TEXTURE_MAX_LEVEL,0);
        } finally {
            MemoryUtil.memFree(blocks);GlStateManager._bindTexture(previous);
        }
    }
}
