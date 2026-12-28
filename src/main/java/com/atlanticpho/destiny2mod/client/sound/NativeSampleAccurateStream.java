package com.atlanticpho.destiny2mod.client.sound;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.ArrayDeque;
import java.util.Map;
import java.util.function.DoubleSupplier;
import javax.sound.sampled.AudioFormat;
import net.minecraft.client.sounds.AudioStream;

/** A continuous host PCM stream for source mode 4 playlists with identical
 * voice parameters. OGG decoder output is concatenated at frame boundaries;
 * there is no render-clock scheduling, inserted silence or crossfade. */
public final class NativeSampleAccurateStream implements AudioStream {
    public record Clip(AudioFormat format, ByteBuffer pcm) {
        public Clip(AudioFormat format,byte[] data){this(format,ByteBuffer.wrap(data));}
        public Clip {
            if (!AudioFormat.Encoding.PCM_SIGNED.equals(format.getEncoding())
                || format.getSampleSizeInBits()!=16 || format.isBigEndian()
                || format.getChannels()<1 || format.getChannels()>2
                || format.getFrameSize()!=format.getChannels()*2
                || !Float.isFinite(format.getSampleRate()) || format.getSampleRate()<=0
                || !pcm.hasRemaining() || pcm.remaining()%format.getFrameSize()!=0)
                throw new IllegalArgumentException("Unsupported source playlist PCM format");
            pcm=pcm.slice().asReadOnlyBuffer();
        }
    }
    public static final class Playlist {
        private final Map<String,Clip> clips;
        private long starts;
        public Playlist(Map<String,Clip> clips){
            this.clips=Map.copyOf(clips);
            AudioFormat format=null;
            for(var clip:clips.values()){
                if(format==null)format=clip.format();
                else if(!sameFormat(format,clip.format()))
                    throw new IllegalArgumentException("Source playlist PCM formats differ");
            }
        }
        void count(long[] totals){
            totals[0]++;totals[1]+=starts;totals[2]+=clips.size();
            for(var clip:clips.values())totals[3]+=clip.pcm().limit();
        }
    }
    private final Playlist playlist;
    private final NativeSoundGrainSelector selector;
    private final DoubleSupplier random;
    private final AudioFormat format;
    private final ArrayDeque<Long> boundaries=new ArrayDeque<>();
    private Clip current;
    private int offset;
    private long writtenBytes,processedBytes;
    private volatile long queuedGrains=1,completedGrains,processedFrames,playingChecks,underruns;
    private volatile boolean stopping,closed;
    private boolean played;

    public NativeSampleAccurateStream(Map<String,Clip> clips,NativeSoundGrainSelector selector,
                                     String first,DoubleSupplier random) {
        this(new Playlist(clips),selector,first,random);
    }
    public NativeSampleAccurateStream(Playlist playlist,NativeSoundGrainSelector selector,
                                      String first,DoubleSupplier random){
        this.playlist=playlist;this.selector=selector;this.random=random;
        current=playlist.clips.get(first);
        if(current==null)throw new IllegalArgumentException("Missing source playlist clip: "+first);
        format=current.format();
        playlist.starts++;
    }
    private static boolean sameFormat(AudioFormat a,AudioFormat b){
        return a.getEncoding().equals(b.getEncoding())&&a.getSampleRate()==b.getSampleRate()
            &&a.getSampleSizeInBits()==b.getSampleSizeInBits()&&a.getChannels()==b.getChannels()
            &&a.getFrameSize()==b.getFrameSize()&&a.isBigEndian()==b.isBigEndian();
    }
    @Override public AudioFormat getFormat(){return format;}
    @Override public ByteBuffer read(int size)throws IOException{
        if(closed||stopping)return null;
        if(size<=0||size%format.getFrameSize()!=0)throw new IllegalArgumentException("Unaligned PCM read");
        var result=ByteBuffer.allocateDirect(size).order(ByteOrder.LITTLE_ENDIAN);
        while(result.hasRemaining()&&!closed&&!stopping){
            if(offset==current.pcm().limit()){
                current=playlist.clips.get(selector.next(random));
                if(current==null)throw new IOException("Selected source playlist clip failed");
                offset=0;queuedGrains++;
            }
            int count=Math.min(result.remaining(),current.pcm().limit()-offset);
            int position=result.position();
            result.put(position,current.pcm(),offset,count);
            result.position(position+count);offset+=count;
            synchronized(this){
                writtenBytes+=count;
                if(offset==current.pcm().limit())boundaries.addLast(writtenBytes);
            }
        }
        return closed||stopping?null:result.flip();
    }
    /** Only fully processed OpenAL buffers count as played, never lookahead. */
    public synchronized void processed(long bytes){
        if(closed||stopping)return;
        processedBytes=Math.min(writtenBytes,processedBytes+bytes);
        processedFrames=processedBytes/format.getFrameSize();
        while(!boundaries.isEmpty()&&boundaries.peekFirst()<=processedBytes){boundaries.removeFirst();completedGrains++;}
    }
    public synchronized void channelState(boolean playing,boolean stopped,int queued){
        if(closed||stopping)return;
        if(playing){played=true;playingChecks++;}
        else if(played&&stopped&&queued>0)underruns++;
    }
    public void requestStop(){stopping=true;}
    @Override public void close(){closed=true;requestStop();}
    public long queuedGrains(){return queuedGrains;}
    public long completedGrains(){return completedGrains;}
    public long processedFrames(){return processedFrames;}
    public long playingChecks(){return playingChecks;}
    public long underruns(){return underruns;}
}
