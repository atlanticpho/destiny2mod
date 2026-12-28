package com.atlanticpho.destiny2mod.client.shader;

import com.google.gson.JsonObject;
import java.awt.image.BufferedImage;
import java.io.*;
import java.util.*;
import java.util.zip.InflaterInputStream;
import static com.atlanticpho.destiny2mod.client.shader.NativeDyeSynth.*;

/** Material-owned decal samples, shared across dye families and selections. No GPU resources. */
public final class NativeDyeDecals {
    private NativeDyeDecals() {}
    @FunctionalInterface public interface Loader { InputStream open(String path) throws IOException; }

    /** Immutable after resource preparation. The signed pixel index also carries the dye mask. */
    public static final class Input {
        private final int x,y,w,h,slot;
        private final boolean wear,smooth;
        private final double u,v,du,dv;
        private final int[] pixels;
        private final float[] samples;

        private Input(JsonObject tile, int width, int height, int gutter, Loader loader) throws IOException {
            int[] rect=ints(tile.getAsJsonArray("rect"));
            double[] uv=vector(tile.getAsJsonArray("uv"));
            if(rect.length!=4 || uv.length!=4)throw new IOException("Invalid decal coordinates");
            x=rect[0];y=rect[1];w=rect[2];h=rect[3];
            slot=tile.get("slot").getAsInt();
            if(slot<0 || slot>=6 || width<=0 || height<=0 || gutter<0 || w<=0 || h<=0 ||
                x<gutter || y<gutter || (long)x+w+gutter>width || (long)y+h+gutter>height ||
                (long)w*h>8192L*8192)throw new IOException("Invalid decal bounds or slot");
            wear=tile.get("wear").getAsBoolean();smooth=tile.get("smooth").getAsBoolean();
            u=uv[0];v=uv[1];du=uv[2]/w;dv=uv[3]/h;
            String path=tile.get("resource").getAsString();
            try(var stream=loader.open(path);
                var inflater=new InflaterInputStream(stream);
                var in=new DataInputStream(new BufferedInputStream(inflater,65536))){
                in.skipNBytes(12); // D2D1 header and dimensions
                int count=in.readInt();
                if(count<0 || count>w*h)throw new IOException("Invalid decal coverage "+path);
                pixels=new int[count];samples=new float[count*6];
                int last=-1;
                for(int i=0;i<count;i++){
                    int p=in.readInt();
                    if(p<=last || p>=w*h)throw new IOException("Invalid decal pixel "+path);
                    last=p;
                    for(int j=0;j<6;j++){
                        samples[i*6+j]=in.readFloat();
                    }
                    int mask=in.readUnsignedByte();
                    pixels[i]=mask==1?p:~p;
                }
            }
        }
    }

    public static List<Input> prepare(JsonObject manifest, Loader loader)throws IOException{
        if(!manifest.has("decal_inputs"))return List.of();
        var entries=manifest.getAsJsonArray("decal_inputs");
        var inputs=new ArrayList<Input>(entries.size());
        for(var e:entries){
            inputs.add(new Input(e.getAsJsonObject(),manifest.get("width").getAsInt(),
                manifest.get("height").getAsInt(),manifest.get("gutter").getAsInt(),loader));
        }
        return inputs;
    }

    // Two UNORM12 values are exactly representable as one float32 integer. Keep
    // linear RGB, original gloss, opacity and wear in the existing UV map. Its
    // negative fourth component identifies a decal; positive IDs remain Gear.
    private static float pair(float a,float b){
        return Math.round(a*4095f)*4096+Math.round(b*4095f);
    }

    public static void mapDynamic(List<Input> inputs, List<float[]> recipes, int maxRows,
                                  java.nio.FloatBuffer map, int width, int margin, JsonObject[] rows)throws IOException{
        // Three flags per slot, two slots per dye. Read each output once.
        long outputs=0;
        for(int i=0;i<rows.length;i++){
            var tfx=rows[i].getAsJsonObject("tfx");
            if(tfx==null)continue;
            var pixel=tfx.getAsJsonObject("Pixel");
            if(pixel==null)continue;
            var fields=pixel.getAsJsonObject("outputs");
            if(fields==null)continue;
            for(var entry:fields.entrySet()){
                long mask=switch(entry.getValue().getAsJsonObject().get("field").getAsString()){
                    case "PrimaryWearRemap" -> 1;
                    case "PrimaryMaterialParams","PrimaryAlbedoTint" -> 2;
                    case "PrimaryRoughnessRemap" -> 4;
                    case "SecondaryWearRemap" -> 1<<3;
                    case "SecondaryMaterialParams","SecondaryAlbedoTint" -> 2<<3;
                    case "SecondaryRoughnessRemap" -> 4<<3;
                    case "DetailDiffuseTransform" -> 4|(4<<3);
                    default -> 0;
                };
                outputs|=mask<<(6*i);
            }
        }
        for(var t:inputs){
            if(t.pixels.length==0)continue;
            long flags=outputs>>>(3*t.slot);
            boolean wear=t.wear && (flags&1)!=0;
            boolean enabled=(flags&2)!=0 || t.smooth && (flags&4)!=0;
            if(!enabled&&!wear)continue;
            // UV0 is independent of the body UV convention. Clamp guards to
            // the actual edge pixel so animated patterns never bleed across islands.
            int first=0;
            if(!wear)while(first<t.pixels.length&&t.pixels[first]<0)first++;
            if(first==t.pixels.length)continue;
            int recipe=recipes.size();
            if(recipe+2>maxRows)throw new IOException("Too many live decal recipes");
            recipes.add(new float[]{t.x,t.y,t.w-1,t.h-1});
            recipes.add(new float[]{(float)t.u,(float)t.v,(float)t.du,(float)t.dv});
            int tag=(recipe+1)*64+t.slot+(t.smooth?8:0)+(t.wear?16:0);
            for(int i=first;i<t.pixels.length;i++){
                int index=t.pixels[i];
                if(index<0&&!wear)continue;
                int offset=index<0?~index:index, col=offset%t.w, row=offset/t.w;
                int k=i*6;
                float a=pair(t.samples[k],t.samples[k+1]);
                float b=pair(t.samples[k+2],t.samples[k+3]);
                float d=pair(t.samples[k+4],t.samples[k+5]);
                for(int y=row-(row==0?margin:0);y<=row+(row==t.h-1?margin:0);y++){
                    for(int x=col-(col==0?margin:0);x<=col+(col==t.w-1?margin:0);x++){
                        int pos=((t.y+y)*width+t.x+x)*4;
                    map.put(pos,a).put(pos+1,b).put(pos+2,d).put(pos+3,-(tag+(index>=0?32:0)));
                    }
                }
            }
        }
    }

    // D3D UV0 is already top-down. Only the detail alpha, never its sRGB channels, enters gloss.
    private static double alpha(BufferedImage image,double u,double v){
        int w=image.getWidth(),h=image.getHeight();
        double x=u*w-.5,y=v*h-.5;
        int ix=(int)Math.floor(x),iy=(int)Math.floor(y);
        int x0=Math.floorMod(ix,w),y0=Math.floorMod(iy,h),x1=(x0+1)%w,y1=(y0+1)%h;
        return mix(mix(image.getRGB(x0,y0)>>>24,image.getRGB(x1,y0)>>>24,x-ix),
                   mix(image.getRGB(x0,y1)>>>24,image.getRGB(x1,y1)>>>24,x-ix),y-iy)/255.;
    }

    private static int channel(double value,double tint,boolean enabled,double scale){
        return (int)Math.round(sat(srgb((enabled?overlay(value,tint):value)*scale))*255);
    }

    /** Sparse samples but dense replacement, including transparent texels and atlas gutters.
     * One row of scratch storage per channel, independent of chart height. */
    static void apply(Input input,Dye[] dyes,int margin,BufferedImage color,BufferedImage spec,
                      BufferedImage material,BufferedImage raw){
        Dye dye=dyes[input.slot/2];
        Surface s=input.slot%2==0?dye.primary():dye.secondary();
        double[] tint=s.tint(),dd=dye.diffuseTransform(),wear=s.wear();
        double weight=sat(s.params()[2]),metal=sat(s.params()[3]);
        int stride=input.w+2*margin;
        int[] rgb=new int[stride],gloss=new int[stride],info=new int[stride];
        float[] f=input.samples;
        int i=0;
        for(int row=0;row<input.h;row++){
            Arrays.fill(rgb,0);Arrays.fill(gloss,0xff000a00);Arrays.fill(info,128);
            while(i<input.pixels.length){
                int p=input.pixels[i];
                boolean enabled=p>=0;
                int col=(enabled?p:~p)-row*input.w;
                if(col>=input.w)break;
                int j=6*i++,k=col+margin;
                float a=f[j+4];
                if(input.wear)a=(float)sat(a*(wear[2]+wear[3]*sat(wear[0]+wear[1]*f[j+5])));
                if(a==0)continue;
                // Source MRT stores inverse transmission in float32, then unpremultiplies.
                float coverage=1f-(1f-a);
                double scale=a/Math.max(coverage,1e-10);
                int opacity=Math.round(coverage*255)<<24;
                rgb[k]=opacity | channel(f[j],tint[0],enabled,scale)<<16 |
                    channel(f[j+1],tint[1],enabled,scale)<<8 | channel(f[j+2],tint[2],enabled,scale);
                double m=enabled?sat(metal*scale):0;
                info[k]=opacity | (int)Math.round(m*255)<<8 | 128;
                double smooth=0;
                if(input.smooth){
                    smooth=f[j+3];
                    if(enabled){
                        double u=input.u+(col+.5)*input.du,v=input.v+(row+.5)*input.dv;
                        double detail=alpha(dye.diffuse(),u*dd[0]+dd[2],v*dd[1]+dd[3]);
                        smooth=remap(mix(smooth,detail,weight),s.roughness());
                    }
                    double side=.5*(scale-1),z=(.875+.125*smooth)*scale-.5;
                    smooth=sat((Math.sqrt(2*side*side+z*z)-.375)*8);
                }
                gloss[k]=0xff000000 | (int)Math.round(smooth*255)<<16 | (m>=.5?255:10)<<8;
            }
            pad(rgb,margin);pad(gloss,margin);pad(info,margin);
            int x=input.x-margin;
            for(int y=input.y+row-(row==0?margin:0);y<=input.y+row+(row==input.h-1?margin:0);y++){
                color.setRGB(x,y,stride,1,rgb,0,stride);
                raw.setRGB(x,y,stride,1,rgb,0,stride);
                spec.setRGB(x,y,stride,1,gloss,0,stride);
                material.setRGB(x,y,stride,1,info,0,stride);
            }
        }
    }

    private static void pad(int[] row,int margin){
        Arrays.fill(row,0,margin,row[margin]);
        Arrays.fill(row,row.length-margin,row.length,row[row.length-margin-1]);
    }
}
