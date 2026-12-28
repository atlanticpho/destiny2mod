package com.atlanticpho.destiny2mod.client.skin;

import com.mojang.blaze3d.platform.NativeImage;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import javax.imageio.ImageIO;
import net.minecraft.resources.ResourceLocation;

/** CPU-prepared pixels, owned here until a texture constructor accepts them. */
final class SkinUploadImages implements AutoCloseable {
    private final Map<ResourceLocation,NativeImage> images=new LinkedHashMap<>();

    void add(ResourceLocation location,BufferedImage source)throws IOException {
        images.put(location,copy(source));
    }
    long storageBytes(ResourceLocation red1,ResourceLocation red2){
        long bytes=0;
        for(var entry:images.entrySet()){
            NativeImage image=entry.getValue();
            int size=entry.getKey().equals(red1)||entry.getKey().equals(red2)?1:4;
            bytes+=(long)image.getWidth()*image.getHeight()*size;
        }
        return bytes;
    }
    List<ResourceLocation> locations(){return List.copyOf(images.keySet());}

    /** A failed constructor leaves the pixels owned by this preparation. */
    <T> T transfer(ResourceLocation location,Function<NativeImage,T> receiver){
        NativeImage pixels=images.get(location);
        T result=receiver.apply(pixels);
        images.remove(location);
        return result;
    }
    @Override public void close(){images.values().forEach(NativeImage::close);images.clear();}

    static NativeImage copy(BufferedImage source)throws IOException {
        // These formats already expose unpremultiplied 8-bit sRGB samples. A
        // PNG round trip writes the same channel bytes, including hidden RGB.
        switch(source.getType()){
            case BufferedImage.TYPE_INT_ARGB,BufferedImage.TYPE_INT_RGB,BufferedImage.TYPE_INT_BGR,
                 BufferedImage.TYPE_3BYTE_BGR,BufferedImage.TYPE_4BYTE_ABGR -> {return copyArgb(source);}
            case BufferedImage.TYPE_BYTE_GRAY, BufferedImage.TYPE_USHORT_GRAY -> {
                var pixels = new NativeImage(source.getWidth(),source.getHeight(),false);
                try {
                    var raster=source.getRaster();
                    int shift=source.getType()==BufferedImage.TYPE_USHORT_GRAY?8:0;
                    for(int y=0;y<source.getHeight();y++)for(int x=0;x<source.getWidth();x++){
                        int gray=raster.getSample(x,y,0)>>>shift;
                        pixels.setPixelRGBA(x,y,0xff000000|gray*0x10101);
                    }
                    return pixels;
                }catch(RuntimeException|Error failure){pixels.close();throw failure;}
            }
            case BufferedImage.TYPE_BYTE_INDEXED, BufferedImage.TYPE_BYTE_BINARY -> { return copyArgb(source); }
            case BufferedImage.TYPE_INT_ARGB_PRE, BufferedImage.TYPE_4BYTE_ABGR_PRE -> {return copyPremultiplied(source);}
            default -> {
                // Packed 5/6-bit and custom ColorModels have PNG sample rules
                // different from getRGB's colour conversion. Preserve the old
                // decoder semantics here on the preparation worker as well.
                var encoded=new ByteArrayOutputStream(){
                    ByteArrayInputStream input(){return new ByteArrayInputStream(buf,0,count);}
                };
                ImageIO.write(source,"png",encoded);
                return NativeImage.read(encoded.input());
            }
        }
    }
    // Match PNGImageWriter's straight-alpha conversion on a private row.
    // ColorModel.coerceData mutates its raster, never give it the source.
    private static NativeImage copyPremultiplied(BufferedImage source){
        int w=source.getWidth(),h=source.getHeight();
        var raster=source.getRaster();
        var row=raster.createCompatibleWritableRaster(w,1);
        int[] rgba=new int[w*4];
        var pixels=new NativeImage(w,h,false);
        try{
            for(int y=0;y<h;y++){
                raster.getPixels(0,y,w,1,rgba);
                row.setPixels(0,0,w,1,rgba);
                source.getColorModel().coerceData(row,false);
                row.getPixels(0,0,w,1,rgba);
                for(int x=0,i=0;x<w;x++,i+=4)
                    pixels.setPixelRGBA(x,y,rgba[i]|rgba[i+1]<<8|rgba[i+2]<<16|rgba[i+3]<<24);
            }
            return pixels;
        }catch(RuntimeException|Error failure){pixels.close();throw failure;}
    }
    private static NativeImage copyArgb(BufferedImage source){
        var pixels=new NativeImage(source.getWidth(),source.getHeight(),false);
        try{
            int[] row=new int[source.getWidth()];
            for(int y=0;y<source.getHeight();y++){
                source.getRGB(0,y,row.length,1,row,0,row.length);
                for(int x=0;x<row.length;x++){
                    int argb=row[x];
                    int abgr=(argb&0xff00ff00)|((argb>>>16)&0xff)|((argb&0xff)<<16);
                    pixels.setPixelRGBA(x,y,abgr);
                }
            }
            return pixels;
        }catch(RuntimeException|Error error){pixels.close();throw error;}
    }
}
