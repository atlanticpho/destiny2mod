package com.atlanticpho.destiny2mod.client.render;

import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.renderer.texture.DynamicTexture;

/** DynamicTexture keeps its original CPU pixels and immediate storage. Only
 * the upload is sliced when its real resource owner has bound a transfer batch. */
public class PreparedDynamicTexture extends DynamicTexture {
    public PreparedDynamicTexture(NativeImage pixels){super(pixels);}
    boolean owns(NativeImage image,int texture){return id==texture&&getPixels()==image;}
    @Override public void upload(){
        var batch=PreparedTextureUploads.current();var image=getPixels();
        if(batch==null||image==null){super.upload();return;}
        batch.dynamic(this,image,getId());
    }
}
