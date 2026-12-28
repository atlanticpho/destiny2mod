package com.atlanticpho.destiny2mod.client.render;

import java.io.IOException;
import java.awt.image.BufferedImage;
import java.nio.ByteBuffer;
import java.awt.image.DataBufferInt;
import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;

/** CPU adapter for dye synthesis. The offline compiler only emits BC4 and
 * single-subset BC7. Original ornament DDS never enters this decoder. */
public final class DyeBlockPixels {
    private DyeBlockPixels(){}
    public static ResourceLocation dds(ResourceLocation id){
        String path=id.getPath();
        if(!path.endsWith(".png"))throw new IllegalArgumentException(path);
        return id.withPath(path.substring(0,path.length()-4)+".dds");
    }
    public static java.util.Optional<Resource> resource(ResourceManager manager,ResourceLocation id){
        var src=manager.getResource(id);
        if(src.isPresent()||!id.getNamespace().equals("destiny2_gunpack")||!id.getPath().startsWith("textures/gun/uv/")||!id.getPath().endsWith(".png"))return src;
        return manager.getResource(dds(id));
    }
    public static boolean encoded(byte[] b){return b.length>=148&&b[0]==68&&b[1]==68&&b[2]==83&&b[3]==32;}
    private static final int[][] WEIGHTS={{0,21,43,64},{0,9,18,27,37,46,55,64},{0,4,9,13,17,21,26,30,34,38,43,47,51,55,60,64}};
    private static final class Bits {
        long lo,hi;
        int take(int n){
            int x=(int)lo&((1<<n)-1);
            lo=lo>>>n|hi<<(64-n);hi>>>=n;
            return x;
        }
    }
    public static BufferedImage decode(byte[] data)throws IOException{
        var b=ByteBuffer.wrap(data);
        var t=BlockTexture.header(b);
        var result=new BufferedImage(t.w(),t.h(),BufferedImage.TYPE_INT_ARGB);
        int[] pixels=((DataBufferInt)result.getRaster().getDataBuffer()).getData();
        b.position(148);
        decode(t,b,null,(x,y,argb)->pixels[y*t.w()+x]=argb);
        return result;
    }
    private interface Pixel { void put(int x,int y,int argb); }
    private static void decode(BlockTexture.Header t,ByteBuffer b,java.io.InputStream input,Pixel out)throws IOException{
        int w=t.w(),h=t.h();
        int[] e=new int[8],channels=new int[4],codes=new int[16];
        Bits s=new Bits();
        for(int y=0;y<h;y+=4){
            if(input!=null){
                b.clear();
                if(input.readNBytes(b.array(),0,b.capacity())!=b.capacity())throw new java.io.EOFException();
            }
            for(int x=0;x<w;x+=4){
                s.lo=b.getLong();
                if(t.fmt()==80){
                    s.hi=0;e[0]=s.take(8);e[1]=s.take(8);
                    int d=e[0]>e[1]?7:5;
                    e[6]=0;e[7]=255;
                    for(int j=1;j<d;j++)e[j+1]=((d-j)*e[0]+j*e[1])/d;
                    for(int i=0;i<16;i++){
                        int v=e[s.take(3)],px=x+(i&3),py=y+(i>>2);
                        if(px<w&&py<h)out.put(px,py,0xff000000|v*0x010101);
                    }
                    continue;
                }
                if(t.fmt()!=98)throw new IOException("Unsupported CPU surface "+t.fmt());
                s.hi=b.getLong();
                int mode=Long.numberOfTrailingZeros(s.lo);
                if(mode<4||mode>6)throw new IOException("Non-factory BC7 mode "+mode);
                s.take(mode+1);
                int rotate=mode==6?0:s.take(2),swap=mode==4?s.take(1):0;
                for(int j=0;j<8;j++){
                    int n=mode==6?7:mode==4?(j<6?5:6):(j<6?7:8);
                    int v=s.take(n);e[j]=v<<(8-n);
                    if(mode!=6)e[j]|=e[j]>>n;
                }
                if(mode==6)for(int j=0;j<2;j++){
                    int p=s.take(1);
                    for(int k=j;k<8;k+=2)e[k]|=p;
                }
                int first=mode==6?4:2,second=mode==4?3:2;
                for(int i=0;i<16;i++)codes[i]=WEIGHTS[first-2][s.take(first-(i==0?1:0))];
                for(int i=0;i<16;i++){
                    int a=codes[i],z=mode==6?a:WEIGHTS[second-2][s.take(second-(i==0?1:0))];
                    for(int j=0;j<4;j++){
                        int f=((j==3)^(swap==1))?z:a;
                        channels[j]=((64-f)*e[j*2]+f*e[j*2+1]+32)>>6;
                    }
                    if(rotate!=0){int tmp=channels[rotate-1];channels[rotate-1]=channels[3];channels[3]=tmp;}
                    int px=x+(i&3),py=y+(i>>2);
                    if(px<w&&py<h)out.put(px,py,(channels[3]<<24)|(channels[0]<<16)|(channels[1]<<8)|channels[2]);
                }
            }
        }
    }
    public static NativeImage read(Resource resource)throws IOException{
        try(var stream=new java.io.BufferedInputStream(resource.open(),148)){
            stream.mark(148);
            var header=stream.readNBytes(148);
            if(!encoded(header)){
                stream.reset();
                return NativeImage.read(stream);
            }
            var layout=BlockTexture.header(ByteBuffer.wrap(header));
            // The CPU adapter samples level zero alone. Read one BC block row
            // directly into its decoding window, leaving all lower mips unread.
            var row=ByteBuffer.allocate(BlockTexture.blocks(layout.w())*(layout.fmt()==80?8:16))
                    .order(java.nio.ByteOrder.LITTLE_ENDIAN);
            var dest=new NativeImage(layout.w(),layout.h(),false);
            try{
                decode(layout,row,stream,(x,y,argb)->dest.setPixelRGBA(x,y,(argb&0xff00ff00)|((argb&255)<<16)|((argb>>16)&255)));
                return dest;
            }catch(IOException|RuntimeException|Error failure){dest.close();throw failure;}
        }
    }
}
