package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.resource.manager.PreparedContent;
import com.mojang.blaze3d.systems.RenderSystem;
import it.unimi.dsi.fastutil.ints.IntArrayList;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import static org.lwjgl.system.MemoryUtil.*;

/**
 * Prepared BC blocks. Repeated blocks are compared byte for byte at reload.
 * Raw levels are GL-ready views. A sparse level has a fixed scatter list
 * and shares one transfer area with other levels of the same size class.
 * Only the GL thread uses that area, and only until the upload returns.
 */
final class BlockTransfer {
    private static final PreparedContent<ByteBuffer> windows=new PreparedContent<>();
    private static final PreparedContent<ByteBuffer> fills=new PreparedContent<>();
    private final ByteBuffer data,window,fill;
    private final long fillA,fillB;
    private final int[] runs;
    private final int stride;

    private BlockTransfer(ByteBuffer data,int[] runs,int length,int stride,ByteBuffer fill){
        this.fill=fill;
        fillA=fill==null?0:memGetLong(memAddress(fill));
        fillB=fill==null?0:memGetLong(memAddress(fill)+8);
        this.data=data.asReadOnlyBuffer();
        this.runs=runs;
        this.stride=stride;
        if(runs==null)window=null;
        else{
            int capacity=Integer.highestOneBit(length-1)<<1;
            var storage=windows.resolve(Integer.toString(capacity),()->ByteBuffer.allocateDirect(capacity));
            window=storage.slice(0,length);
        }
    }

    static BlockTransfer prepare(ByteBuffer input,int stride){
        int length=input.remaining();
        var src=input.slice().order(ByteOrder.LITTLE_ENDIAN);
        var spans=new IntArrayList();
        int raw=0,size=0,longest=0;
        long first=0,second=0;
        // Skip short repeats: keeping the bytes beats another copy command.
        for(int i=0;i<=length-128;){
            long a=src.getLong(i),b=src.getLong(i+8);
            if(src.getLong(i+16)!=a||src.getLong(i+24)!=b||
                    src.getLong(i+32)!=a||src.getLong(i+40)!=b||
                    (stride==8&&a!=b)){i+=32;continue;}
            int end=i+48;
            while(end<=length-16&&src.getLong(end)==a&&src.getLong(end+8)==b)end+=16;
            if(end-i<128){i=end;continue;}
            if(i>raw){spans.add(i-raw);size+=i-raw;}
            if(end-i>longest){longest=end-i;first=a;second=b;}
            spans.add(i-end);
            size+=stride;
            i=raw=end;
        }
        if(raw<length){spans.add(length-raw);size+=length-raw;}
        // Keep a dense level when its scatter would trade many short
        // copies for little space. Long uniform runs are still worthwhile
        // on partially occupied atlas rows. Include the run table itself.
        long saved=length-size-spans.size()*4L;
        if(saved<length/4 && (saved<length/16 || saved<256L*spans.size()))
            return new BlockTransfer(ByteBuffer.allocateDirect(length).put(src).flip(),null,length,stride,null);
        // Most sparse mips repeat the same authored BC block for many rows.
        // Materialize a shared copy source in prepare, avoiding a per-block
        // Java store loop on the first GL submission. No texture IDs involved.
        ByteBuffer template=null;
        if(longest==length || (length-size>=65536 && longest>=512)){
            int count=longest==length?length:Math.min(16384,Integer.highestOneBit(longest-1)<<1);
            long lo=first,hi=second;
            template=fills.resolve(count+"/"+lo+"/"+hi,()->{
                var block=ByteBuffer.allocateDirect(count).order(ByteOrder.LITTLE_ENDIAN);
                while(block.hasRemaining())block.putLong(lo).putLong(hi);
                return block.flip().asReadOnlyBuffer();
            });
            if(longest==length)return new BlockTransfer(template,null,length,stride,null);
        }
        var out=ByteBuffer.allocateDirect(size);
        int at=0;
        for(int i=0;i<spans.size();i++){
            int n=spans.getInt(i);
            out.put(out.position(),src,at,n>0?n:stride);
            out.position(out.position()+(n>0?n:stride));
            at+=Math.abs(n);
        }
        return new BlockTransfer(out.flip(),spans.toIntArray(),length,stride,template);
    }

    int storedBytes(){return data.capacity()+(runs==null?0:runs.length*4);}
    ByteBuffer forUpload(){
        if(window==null)return data;
        RenderSystem.assertOnRenderThreadOrInit();
        copyInto(window.clear());
        window.flip();
        return window;
    }
    void copyInto(ByteBuffer target){
        if(runs==null){target.put(data.duplicate());return;}
        try{
            scatter(memAddress(data),memAddress(target));
            target.position(target.limit());
        }finally{
            java.lang.ref.Reference.reachabilityFence(data);
            java.lang.ref.Reference.reachabilityFence(fill);
            java.lang.ref.Reference.reachabilityFence(target);
        }
    }

    private void scatter(long p,long dest){
        long repeated=fill==null?0:memAddress(fill);
        int extent=fill==null?0:fill.capacity();
        for(int n:runs){
            if(n>0){
                memCopy(p,dest,n);p+=n;dest+=n;
            }else{
                long a=memGetLong(p),b=stride==8?a:memGetLong(p+8);
                if(repeated!=0&&a==fillA&&b==fillB){
                    int at=0;
                    while(at+extent< -n){memCopy(repeated,dest+at,extent);at+=extent;}
                    memCopy(repeated,dest+at,-n-at);
                }else if(a==b&&a==(a&255)*0x0101010101010101L)memSet(dest,(int)a&255,-n);
                else {
                    memPutLong(dest,a);memPutLong(dest+8,b);
                    for(int written=16;written< -n;){
                        int copy=Math.min(written,-n-written);
                        memCopy(dest,dest+written,copy);written+=copy;
                    }
                }
                p+=stride;dest-=n;
            }
        }
    }
}