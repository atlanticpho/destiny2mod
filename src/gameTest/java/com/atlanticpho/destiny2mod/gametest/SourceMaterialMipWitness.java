package com.atlanticpho.destiny2mod.gametest;

import com.atlanticpho.destiny2mod.client.render.NativeLensRenderer;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;
import org.lwjgl.opengl.GL14;
import org.lwjgl.opengl.GL21;
import org.lwjgl.system.MemoryUtil;

/** Diagnostic-only readback of the texture objects consumed by production.
 * Never allocates replacement textures or changes their sampling contract. */
final class SourceMaterialMipWitness {
    private SourceMaterialMipWitness(){}
    static JsonObject check(Minecraft mc,ResourceLocation location,NativeLensRenderer.Texture[] mips,
                            boolean srgb,float[] lod,boolean[] wrap,int anisotropy){
        if(mips==null||mips.length==0||lod==null||wrap==null)throw new AssertionError("Missing source mip sampler contract");
        int texture=mc.getTextureManager().getTexture(location).getId();
        if(!GL11.glIsTexture(texture))throw new AssertionError("Actual material GPU texture missing: "+location);
        int previous=GL11.glGetInteger(GL11.GL_TEXTURE_BINDING_2D);
        var result=new JsonObject();result.addProperty("texture",location.toString());result.addProperty("gl_texture_id",texture);
        var levels=new JsonArray();int width=0,height=0;
        try{
            GlStateManager._bindTexture(texture);
            for(int level=0;level<mips.length;level++){
                var base=ResourceLocation.parse(mips[level].texture);
                var asset=ResourceLocation.fromNamespaceAndPath(base.getNamespace(),"textures/"+base.getPath()+".png");
                try(var stream=mc.getResourceManager().open(asset);var source=NativeImage.read(stream)){
                    int w=GL11.glGetTexLevelParameteri(3553,level,GL11.GL_TEXTURE_WIDTH),h=GL11.glGetTexLevelParameteri(3553,level,GL11.GL_TEXTURE_HEIGHT);
                    if(level==0){width=w;height=h;}
                    int format=GL11.glGetTexLevelParameteri(3553,level,GL11.GL_TEXTURE_INTERNAL_FORMAT);
                    if(w!=source.getWidth()||h!=source.getHeight()||w!=Math.max(1,width>>level)||h!=Math.max(1,height>>level)
                        ||format!=(srgb?GL21.GL_SRGB8_ALPHA8:GL11.GL_RGBA8))throw new AssertionError("Actual original mip dimensions/format differ: "+asset);
                    var bytes=MemoryUtil.memAlloc(w*h*4).order(java.nio.ByteOrder.nativeOrder());int mismatches=0;
                    try{
                        GL11.glGetTexImage(3553,level,GL11.GL_RGBA,GL11.GL_UNSIGNED_BYTE,bytes);
                        for(int y=0;y<h;y++)for(int x=0;x<w;x++)if(source.getPixelRGBA(x,y)!=bytes.getInt((y*w+x)*4))mismatches++;
                    }finally{MemoryUtil.memFree(bytes);}
                    var row=new JsonObject();row.addProperty("level",level);row.addProperty("width",w);row.addProperty("height",h);
                    row.addProperty("internal_format",format);row.addProperty("rgba8_readback_mismatches",mismatches);levels.add(row);
                    if(mismatches!=0)throw new AssertionError("Actual GPU mip differs from original bytes: "+asset+" count="+mismatches);
                }
            }
            int maxLevel=GL11.glGetTexParameteri(3553,GL12.GL_TEXTURE_MAX_LEVEL);
            float bias=GL11.glGetTexParameterf(3553,GL14.GL_TEXTURE_LOD_BIAS),minLod=GL11.glGetTexParameterf(3553,GL12.GL_TEXTURE_MIN_LOD),maxLod=GL11.glGetTexParameterf(3553,GL12.GL_TEXTURE_MAX_LOD);
            float actualAnisotropy=GL11.glGetTexParameterf(3553,org.lwjgl.opengl.EXTTextureFilterAnisotropic.GL_TEXTURE_MAX_ANISOTROPY_EXT);
            if(maxLevel!=mips.length-1||Math.abs(bias-lod[0])>1e-6||Math.abs(minLod-lod[1])>1e-6||Math.abs(maxLod-lod[2])>1e-6
                ||GL11.glGetTexParameteri(3553,GL11.GL_TEXTURE_WRAP_S)!=(wrap[0]?GL11.GL_REPEAT:GL12.GL_CLAMP_TO_EDGE)
                ||GL11.glGetTexParameteri(3553,GL11.GL_TEXTURE_WRAP_T)!=(wrap[1]?GL11.GL_REPEAT:GL12.GL_CLAMP_TO_EDGE)
                ||GL11.glGetTexParameteri(3553,GL11.GL_TEXTURE_MIN_FILTER)!=GL11.GL_LINEAR_MIPMAP_LINEAR
                ||GL11.glGetTexParameteri(3553,GL11.GL_TEXTURE_MAG_FILTER)!=GL11.GL_LINEAR||Math.abs(actualAnisotropy-anisotropy)>1e-6)
                throw new AssertionError("Actual GPU source sampler contract differs: "+location);
            result.add("levels",levels);result.addProperty("lod_bias",bias);result.addProperty("min_lod",minLod);result.addProperty("max_lod",maxLod);
            result.addProperty("max_level",maxLevel);result.addProperty("anisotropy",actualAnisotropy);return result;
        }catch(java.io.IOException e){throw new IllegalStateException("Cannot read original mip resource",e);}
        finally{GlStateManager._bindTexture(previous);}
    }
}
