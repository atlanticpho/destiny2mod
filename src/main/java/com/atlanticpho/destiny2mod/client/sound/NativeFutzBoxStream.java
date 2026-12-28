package com.atlanticpho.destiny2mod.client.sound;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.function.BooleanSupplier;
import java.util.concurrent.atomic.AtomicLong;
import javax.sound.sampled.AudioFormat;
import net.minecraft.client.sounds.AudioStream;

/** Per-channel original DSP on the normal OGG decoder's PCM stream.
 * Signed PCM16 conversion and bounded EOF draining are host transport adapters;
 * the source float32 DSP arithmetic and state are preserved between reads. */
public final class NativeFutzBoxStream implements AudioStream {
    /** MC queues four one-second requests by default. Bound this stream's
     * transport latency so listener-distance updates can reach audible PCM;
     * 2048 is an MC queue adapter, not the original Wwise processing quantum. */
    public static final int MAX_FRAMES_PER_READ=2048;
    private static final AtomicLong OPENED=new AtomicLong(),PROCESSED=new AtomicLong(),BYPASSED=new AtomicLong(),CLOSED=new AtomicLong();
    private final AudioStream source;
    private final AudioFormat format;
    private final NativeFutzBoxProfile.Format coefficients;
    private final BooleanSupplier bypass;
    private final Runnable onClose;
    private final NativeFutzBoxKernel[] kernels;
    private float[] scratch=new float[0];
    private ByteBuffer pending;
    private int tail;
    private boolean ended,wasBypassed=true;
    private volatile boolean stopping,closed;
    private volatile long processedFrames,bypassedFrames,resets;

    public NativeFutzBoxStream(AudioStream source,NativeFutzBoxProfile profile,BooleanSupplier bypass){
        this(source,profile,bypass,()->{});
    }
    public NativeFutzBoxStream(AudioStream source,NativeFutzBoxProfile profile,BooleanSupplier bypass,Runnable onClose){
        this.source=source;this.format=source.getFormat();this.bypass=bypass;this.onClose=onClose;
        if(!AudioFormat.Encoding.PCM_SIGNED.equals(format.getEncoding())
            ||format.getSampleSizeInBits()!=16||format.isBigEndian()
            ||format.getChannels()<1||format.getChannels()>2||format.getFrameSize()!=format.getChannels()*2
            ||!Float.isFinite(format.getSampleRate())||format.getSampleRate()!=(int)format.getSampleRate())
            throw new IllegalArgumentException("Unsupported normal OGG PCM format for original DSP");
        coefficients=profile.format((int)format.getSampleRate());
        kernels=new NativeFutzBoxKernel[format.getChannels()];
        reset();OPENED.incrementAndGet();
    }
    private void reset(){for(int i=0;i<kernels.length;i++)kernels[i]=coefficients.kernel();resets++;}
    @Override public AudioFormat getFormat(){return format;}
    @Override public synchronized ByteBuffer read(int size)throws IOException{
        if(stopping||closed)return null;
        int frameSize=format.getFrameSize();
        if(size<=0||size%frameSize!=0)throw new IllegalArgumentException("Unaligned DSP PCM read");
        size=Math.min(size,MAX_FRAMES_PER_READ*frameSize);
        boolean disabled=bypass.getAsBoolean();
        if(disabled&&!wasBypassed){for(var kernel:kernels)kernel.resetOnBypass();resets++;}
        wasBypassed=disabled;
        ByteBuffer input=null;
        if(!ended){
            if(pending==null||!pending.hasRemaining())pending=source.read(size);
            if(pending==null||!pending.hasRemaining()){
                ended=true;tail=disabled?0:coefficients.tailFrames();input=null;
            }else{
                if(pending.remaining()%frameSize!=0)throw new IOException("OGG returned partial PCM frame");
                if(pending.remaining()<=size){input=pending;pending=null;}
                else{input=pending.slice().order(ByteOrder.LITTLE_ENDIAN);input.limit(size);pending.position(pending.position()+size);}
            }
        }
        int count;
        if(input==null){
            if(disabled||tail==0)return null;
            int zeros=Math.min(tail,size/frameSize);tail-=zeros;
            count=zeros*kernels.length;
            if(scratch.length<count)scratch=new float[count];
            else java.util.Arrays.fill(scratch,0,count,0f);
        } else {
            count=input.remaining()/2;
            if(disabled){bypassedFrames+=count/kernels.length;BYPASSED.addAndGet(count/kernels.length);return input;}
            if(scratch.length<count)scratch=new float[count];
            var samples=input.duplicate().order(ByteOrder.LITTLE_ENDIAN);
            for(int i=0;i<count;i++)scratch[i]=samples.getShort()/32768f;
        }
        int frames=count/kernels.length;
        for(int channel=0;channel<kernels.length;channel++)kernels[channel].process(scratch,channel,frames,kernels.length);
        var output=ByteBuffer.allocateDirect(count*2).order(ByteOrder.LITTLE_ENDIAN);
        for(int i=0;i<count;i++){
            float value=scratch[i]*32768f;
            output.putShort((short)Math.max(Short.MIN_VALUE,Math.min(Short.MAX_VALUE,Math.round(value))));
        }
        processedFrames+=frames;PROCESSED.addAndGet(frames);return output.flip();
    }
    public void requestStop(){stopping=true;}
    @Override public void close()throws IOException{
        boolean released=false;
        try{
            synchronized(this){
                if(closed)return;closed=true;stopping=true;pending=null;released=true;
                CLOSED.incrementAndGet();source.close();
            }
        }finally{if(released)onClose.run();}
    }
    public long processedFrames(){return processedFrames;}
    public long bypassedFrames(){return bypassedFrames;}
    public long resets(){return resets;}
    public boolean closed(){return closed;}
    public static long[] counters(){return new long[]{OPENED.get(),PROCESSED.get(),BYPASSED.get(),CLOSED.get()};}
}
