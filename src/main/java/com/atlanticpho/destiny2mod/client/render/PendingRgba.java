package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.mixin.client.PreparedImageAccess;
import com.mojang.blaze3d.platform.NativeImage;
import java.lang.ref.Reference;
import java.nio.ByteBuffer;
import static org.lwjgl.system.MemoryUtil.*;

/**
 * Ready RGBA for pending (not resident) SimpleTextures. Large flat regions in
 * armor, emissive, normal and specular maps need only one copy of their pixel.
 * The reload worker builds a linear copy/fill list. No PNG reader, lookup,
 * hashing or asset IO during handoff. All four bytes, including RGB under
 * transparent alpha, are preserved exactly.
 */
public final class PendingRgba implements AutoCloseable {
    final int width,height,rows;
    private final int[] boundaries;
    private final ByteBuffer storage;
    private final long[] pairs;
    private PendingRgba(int w,int h,ByteBuffer buffer,int rows,int[] boundaries,long[] pairs){
        width=w;height=h;storage=buffer;this.rows=rows;this.boundaries=boundaries;this.pairs=pairs;
    }

    private static long address(NativeImage image){
        return ((PreparedImageAccess)(Object)image).destiny2mod$rgbaAddress();
    }

    // Budgeted entity transfers and TextureManager both consume identical
    // RGBA bytes. Widen a transfer slice directly into its existing scratch.
    public static PendingRgba prepare(NativeImage image){return prepareForManager(image);}

    // TextureManager requires RGBA even for opaque RGB and two-channel
    // surfaces. Keep the authored channels, and widen directly into MC's
    // upload image. Never apply this to partly transparent/colorized runs.
    static PendingRgba prepareForManager(NativeImage image){
        return prepare(image,java.nio.ByteOrder.nativeOrder()==java.nio.ByteOrder.LITTLE_ENDIAN);
    }

    private static PendingRgba prepare(NativeImage image,boolean narrow){
        int w=image.getWidth(),h=image.getHeight();
        long bytes=4L*w*h;
        if(image.format()!=NativeImage.Format.RGBA||bytes<262144||bytes>Integer.MAX_VALUE/2)return null;
        try{
            long src=address(image);
            int rows=PreparedTextureUploads.rowsForSlice(w,4);
            int[] boundaries=new int[1+(h+rows-1)/rows];
            // Build an exact per-surface palette only for literal spans.
            // Long constant fills stay a single command. Dense images abandon
            // the probe at the first unrepresentable pair, before publication.
            var palette=new Palette();
            int size=layout(src,w,h,rows,boundaries,narrow,palette);
            if(palette.full||palette.count==0){
                if(palette.full)size=layout(src,w,h,rows,boundaries,narrow,null);
                palette=null;
            }
            if(size>bytes*7/8)return null;
            var data=memAlloc(size);
            try{
                for(int i=0;i<boundaries.length-1;i++){
                    int length=4*w*Math.min(rows,h-i*rows);
                    plan(src+4L*w*i*rows,length,memAddress(data)+boundaries[i],narrow,palette);
                }
                return new PendingRgba(w,h,data,rows,boundaries,palette==null?null:java.util.Arrays.copyOf(palette.values,palette.count));
            }catch(RuntimeException|Error e){memFree(data);throw e;}
        }finally{Reference.reachabilityFence(image);}
    }

    private static final class Palette {
        final long[] values=new long[256];
        final it.unimi.dsi.fastutil.longs.Long2IntOpenHashMap index=new it.unimi.dsi.fastutil.longs.Long2IntOpenHashMap(256);
        int count;
        boolean full;
        void admit(long pair){
            if(index.containsKey(pair))return;
            if(count==values.length){full=true;return;}
            values[count]=pair;
            index.put(pair,count++);
        }
    }

    private static int layout(long src,int w,int h,int rows,int[] boundaries,boolean narrow,Palette palette){
        int size=0;
        for(int i=0;i<boundaries.length-1;i++){
            int length=4*w*Math.min(rows,h-i*rows);
            size+=plan(src+4L*w*i*rows,length,0,narrow,palette);
            if(palette!=null&&palette.full)return 0;
            boundaries[i+1]=size;
        }
        return size;
    }

    // Positive size: copy the following byte span. Negative: repeat one RGBA.
    // Advance in 8-pixel groups so noisy images need only one comparison per group.
    private static int plan(long src,int length,long dst,boolean narrow,Palette palette){
        int out=0,raw=0;
        for(int i=0;i<=length-32;){
            long pair=memGetLong(src+i);
            if((int)pair!=(int)(pair>>>32)||memGetLong(src+i+8)!=pair||
                    memGetLong(src+i+16)!=pair||memGetLong(src+i+24)!=pair){i+=32;continue;}
            if(i>raw)out=copy(src+raw,i-raw,dst,out,narrow,palette);
            if(palette!=null&&palette.full)return 0;
            int begin=i;
            i+=32;
            while(i<=length-8&&memGetLong(src+i)==pair)i+=8;
            if(dst!=0){
                memPutInt(dst+out,begin-i);
                memPutInt(dst+out+4,(int)pair);
            }
            out+=8;raw=i;
        }
        return length>raw?copy(src+raw,length-raw,dst,out,narrow,palette):out;
    }

    // Lengths are multiples of four. The two spare low bits select the
    // memory layout of literal spans. Keep long noisy RGBA spans contiguous.
    private static final int RGB=1, RG=2, PAIRS=3;
    private static final long ALPHA=0xff000000ff000000L;
    private static final long BLUE=0x00ff000000ff0000L;

    private static int copy(long src,int length,long dst,int offset,boolean narrow,Palette palette){
        if(palette!=null&&length>=32&&(length&7)==0){
            if(dst==0){
                for(int i=0;i<length&&!palette.full;i+=8)palette.admit(memGetLong(src+i));
            }else{
                memPutInt(dst+offset,length|PAIRS);
                for(int i=0;i<length;i+=8)
                    memPutByte(dst+offset+4+(i>>>3),(byte)palette.index.get(memGetLong(src+i)));
            }
            return offset+4+(length>>>3);
        }
        if(!narrow||length<64)return literal(src,length,dst,offset,0);
        int raw=0;
        for(int i=0;i<=length-64;){
            int start=i;
            long channels=0;
            // Include exact 0xff alpha and optional exact zero blue only.
            while(i<=length-16){
                long bits=(memGetLong(src+i)^ALPHA)|(memGetLong(src+i+8)^ALPHA);
                if((bits&ALPHA)!=0)break;
                channels|=bits;
                i+=16;
            }
            if(i-start>=64){
                if(start>raw)offset=literal(src+raw,start-raw,dst,offset,0);
                offset=literal(src+start,i-start,dst,offset,(channels&BLUE)==0?RG:RGB);
                raw=i;
            }
            i+=16;
        }
        return raw<length?literal(src+raw,length-raw,dst,offset,0):offset;
    }

    private static int literal(long src,int length,long dst,int offset,int layout){
        if(dst!=0){
            memPutInt(dst+offset,length|layout);
            long p=dst+offset+4;
            if(layout==0)memCopy(src,p,length);
            else if(layout==RG){
                for(int i=0;i<length;i+=8){
                    long pair=memGetLong(src+i);
                    memPutInt(p,(int)((pair&65535)|((pair>>>16)&0xffff0000L)));
                    p+=4;
                }
            }else{
                for(int i=0;i<length;i+=16){
                    long a=memGetLong(src+i),b=memGetLong(src+i+8);
                    memPutLong(p,(a&0xffffffL)|((a>>>8)&0xffffff000000L)|(b<<48));
                    memPutInt(p+8,(int)(((b>>>16)&255)|(b>>>24&0xffffff00L)));
                    p+=12;
                }
            }
        }
        return offset+4+length-(length/4)*layout;
    }

    private static void widen(long p,long dst,int length,int layout){
        if(layout==RG){
            for(int i=0;i<length;i+=8){
                long two=Integer.toUnsignedLong(memGetInt(p));p+=4;
                memPutLong(dst+i,ALPHA|(two&65535)|((two&0xffff0000L)<<16));
            }
        }else{
            for(int i=0;i<length;i+=16){
                long a=memGetLong(p),b=Integer.toUnsignedLong(memGetInt(p+8));p+=12;
                memPutLong(dst+i,ALPHA|(a&0xffffffL)|((a<<8)&0xffffff00000000L));
                memPutLong(dst+i+8,ALPHA|(a>>>48)|((b&255)<<16)|((b&0xffffff00L)<<24));
            }
        }
    }

    NativeImage transfer(){
        var image=new NativeImage(width,height,false);
        try{
            copyTo(image,0,storage.capacity());
            return image;
        }catch(RuntimeException|Error e){image.close();throw e;}
    }

    void slice(NativeImage image,int index){
        if(image.getWidth()!=width||image.format()!=NativeImage.Format.RGBA||
                image.getHeight()<Math.min(rows,height-index*rows))throw new IllegalArgumentException();
        copyTo(image,boundaries[index],boundaries[index+1]);
    }

    private void copyTo(NativeImage image,int start,int limit){
        long dst=address(image),p=memAddress(storage)+start,end=memAddress(storage)+limit;
        try{
            while(p<end){
                int n=memGetInt(p);p+=4;
                if(n>0){
                    int layout=n&3;
                    n&=~3;
                    if(layout==PAIRS){
                        for(int i=0;i<n;i+=8)memPutLong(dst+i,pairs[memGetByte(p++)&255]);
                    }else{
                        if(layout==0)memCopy(p,dst,n);
                        else widen(p,dst,n,layout);
                        p+=n-(n/4)*layout;
                    }
                    dst+=n;
                }
                else{
                    int pixel=memGetInt(p);p+=4;
                    if((pixel&255)*0x01010101==pixel)memSet(dst,pixel&255,-n);
                    else{
                        long pair=Integer.toUnsignedLong(pixel)|((long)pixel<<32);
                        for(int j=0;j< -n;j+=8)memPutLong(dst+j,pair);
                    }
                    dst-=n;
                }
            }
        }finally{
            Reference.reachabilityFence(image);
        }
    }

    @Override public void close(){memFree(storage);}
}
