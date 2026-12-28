package com.atlanticpho.destiny2mod.client.render;

import java.util.function.Consumer;
import net.minecraft.resources.ResourceLocation;

/** Actual deferred Lens SimpleTexture reads. NativeMipTexture consumers keep
 * their existing raw mip decoder and are deliberately not image requests. */
final class NativeLensTextureReads {
    private NativeLensTextureReads(){}
    static boolean gear(NativeLensRenderer.Layer l){return "d2_lens_gear_cube_v1".equals(l.program);}
    static boolean pattern(NativeLensRenderer.Layer l){return "d2_lens_gear_pattern_v1".equals(l.program);}
    static boolean flow(NativeLensRenderer.Layer l){return "d2_gear_flow_v1".equals(l.program);}
    static boolean directGstack(NativeLensRenderer.Layer l){return "d2_emissive_mask_v1".equals(l.program)||flow(l)||"d2_body_gear_add_v1".equals(l.program)||"d2_body_gear_depth_v1".equals(l.program);}
    static boolean usesTextures(NativeLensRenderer.Layer l){return !pattern(l)||l.gear_variant!=46;}
    static boolean linearMask(NativeLensRenderer.Layer l){return pattern(l)&&(l.gear_variant==16||l.gear_variant==48||l.gear_variant==57);}
    static boolean nativeCube(NativeLensRenderer.Layer l){return l.gear_variant==54||l.gear_variant==55;}
    static boolean gearNormals(NativeLensRenderer.Layer l){return gear(l)||pattern(l)&&switch(l.gear_variant){case 26,31,46,48,53,56,57,58,59->false;default->l.gear_variant<36||l.gear_variant>=40;};}
    static boolean patternFlow(NativeLensRenderer.Layer l){return pattern(l)&&switch(l.gear_variant){case 26,27,32,34,52,56->true;default->false;};}
    static boolean linearFlow(NativeLensRenderer.Layer l){return l.gear_variant==52||l.gear_variant==56;}
    static boolean normal59(NativeLensRenderer.Layer l){return pattern(l)&&l.gear_variant==59;}
    static boolean gstack43(NativeLensRenderer.Layer l){return pattern(l)&&l.gear_variant==43;}
    static boolean detailNormals(NativeLensRenderer.Layer l){return pattern(l)&&(l.gear_variant==54||l.gear_variant==55);}
    static boolean patternTextures(NativeLensRenderer.Layer l){return pattern(l)&&(l.gear_variant==44||l.gear_variant==45||l.gear_variant>=60);}
    static boolean directSample(NativeLensRenderer.Texture t){return t.mips==null||t.mips.length<2;}
    static ResourceLocation texture(NativeLensRenderer.Texture t){
        var id=ResourceLocation.parse(t.texture);
        return ResourceLocation.fromNamespaceAndPath(id.getNamespace(),"textures/"+id.getPath()+".png");
    }
    private static void sampled(NativeLensRenderer.Texture t,int anisotropy,Consumer<ResourceLocation> read){
        if(anisotropy==0&&directSample(t))read.accept(texture(t));
    }
    /** Inputs which affect the selected shader branch. Intermediate bindings
     * overwritten before a draw are not resource dependencies. */
    static void directReads(NativeLensRenderer.Layer l,ResourceLocation color,ResourceLocation normal,Consumer<ResourceLocation> read){
        if(!usesTextures(l))return;
        if(!linearMask(l)){if(l.mask_lod==null)read.accept(color);else sampled(l.mask,l.mask_anisotropy,read);}
        if(!nativeCube(l))for(var face:l.faces)sampled(face,0,read);
        if(directGstack(l))read.accept(texture(l.gstack));
        if(flow(l))for(var t:l.flow_textures)sampled(t,0,read);
        if(gearNormals(l)){
            // This is the captured normal RL, not sampledTexture(normal).
            if(!detailNormals(l))read.accept(normal);
            if(!gstack43(l))if(l.gstack_anisotropy>0)sampled(l.gstack,l.gstack_anisotropy,read);else read.accept(texture(l.gstack));
        }
        if(patternFlow(l)&&!linearFlow(l))for(var t:l.flow_textures)sampled(t,0,read);
        if(pattern(l)&&l.pattern_aux!=null)sampled(l.pattern_aux,0,read);
        if(normal59(l)){sampled(l.gstack,0,read);sampled(l.normal,0,read);}
        if(gstack43(l))sampled(l.gstack,0,read);
        if(detailNormals(l))sampled(l.normal,l.normal_anisotropy,read);
        // detail_normal is always an anisotropic NativeMipTexture view.
        if(patternTextures(l))for(var t:l.pattern_textures)sampled(t,0,read);
    }
    private static void mipSample(NativeLensRenderer.Texture texture,Consumer<NativeMipTexture.Sampler> read){
        var sampler=NativeMipTexture.sampled(texture);if(sampler!=null)read.accept(sampler);
    }
    private static void mipSample(NativeLensRenderer.Texture texture,boolean srgb,float[] lod,int anisotropy,boolean[] wrap,Consumer<NativeMipTexture.Sampler> read){
        var sampler=NativeMipTexture.sampled(texture,srgb,lod,anisotropy,wrap);if(sampler!=null)read.accept(sampler);
    }
    /** Every actual raw authored-mip consumer, in binding order. Captured
     * normal/color SimpleTextures remain in directReads, not this raw decoder. */
    static void mipReads(NativeLensRenderer.Layer l,Consumer<NativeMipTexture.Sampler> read){
        if(!usesTextures(l))return;
        if(linearMask(l))read.accept(NativeMipTexture.nativeLinear(l.mask,l.mask_srgb,l.pattern_wrap));
        else if(l.mask_lod!=null)mipSample(l.mask,l.mask_srgb,l.mask_lod,l.mask_anisotropy,l.pattern_wrap,read);
        if(!nativeCube(l))for(var face:l.faces)mipSample(face,read);
        if(flow(l))for(var texture:l.flow_textures)mipSample(texture,read);
        if(gearNormals(l)&&!gstack43(l)&&l.gstack_anisotropy>0)mipSample(l.gstack,false,l.gstack_lod,l.gstack_anisotropy,l.pattern_wrap,read);
        if(patternFlow(l))for(int index=0;index<3;index++){
            if(linearFlow(l))read.accept(NativeMipTexture.nativeLinear(l.flow_textures[index],l.flow_srgb[index],l.flow_wrap[index]));
            else mipSample(l.flow_textures[index],read);
        }
        if(pattern(l)&&l.pattern_aux!=null)mipSample(l.pattern_aux,read);
        if(normal59(l)){mipSample(l.gstack,read);mipSample(l.normal,read);}
        if(gstack43(l))mipSample(l.gstack,read);
        if(pattern(l)&&l.gear_variant==48){
            read.accept(NativeMipTexture.nativeLinear(l.gstack,l.gstack_srgb,l.pattern_wrap));
        }
        if(pattern(l)&&l.gear_variant==53)read.accept(NativeMipTexture.nativeLinear(l.flow_textures[0],l.flow_srgb[0],l.flow_wrap[0]));
        if(detailNormals(l)){
            mipSample(l.normal,false,l.normal_lod,l.normal_anisotropy,l.pattern_wrap,read);
            mipSample(l.detail_normal,l.detail_normal_srgb,l.detail_normal_lod,1,l.detail_normal_wrap,read);
        }
        if(patternTextures(l))for(var texture:l.pattern_textures)mipSample(texture,read);
    }
}
