package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.resource.manager.PreparedContent;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.ArrayList;
import it.unimi.dsi.fastutil.floats.FloatConsumer;
import net.minecraft.client.sounds.JOrbisAudioStream;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceProvider;

/** Immutable 48 kHz signed PCM. Voice cursors, looping and mixing stay per playback. */
final class PreparedAudioClip {
    private static final int LIMIT = 16 * 1024 * 1024;
    private static final PreparedContent<PreparedAudioClip> ENCODED = new PreparedContent<>();
    // Bound each retained array to 256 KiB, below the G1 humongous
    // threshold even with 1 MiB regions. No padding on the last block.
    private static final int BLOCK_SHIFT=17, BLOCK_SAMPLES=1<<BLOCK_SHIFT;
    private final Block[] blocks;

    // Each page has its own absolute anchors. A seek touches one page;
    // interpolation across the edge uses the other half of the voice window.
    // All arithmetic is reversible modulo 2^16, including full-scale changes.
    private static final int SHIFT=6, RUN=1<<SHIFT;
    private static final class Block {
        final short[] wide;
        final int[] words,starts;

        private static int width(int mask){return 33-Integer.numberOfLeadingZeros(mask);}
        Block(short[] samples,int length,int lanes) {
            int[] index=new int[(length+RUN-1)>>>SHIFT];
            int bits=0;
            for(int i=0;i<length;i+=RUN){
                int end=Math.min(i+RUN,length),raw=0,delta=0,curve=0;
                for(int j=i;j<end;j++){
                    int v=samples[j];raw|=v^(v>>31);
                    if(j-i<lanes)continue;
                    int d=(short)(v-samples[j-lanes]);delta|=d^(d>>31);
                    if(j-i<2*lanes)continue;
                    int dd=(short)(d-samples[j-lanes]+samples[j-2*lanes]);curve|=dd^(dd>>31);
                }
                int n=end-i,w=width(raw),cost=w*n,order=0;
                int linear=lanes*16+(n-lanes)*width(delta);
                int quadratic=2*lanes*16+(n-2*lanes)*width(curve);
                if(n>lanes&&linear<cost){order=1;cost=linear;w=width(delta);}
                if(n>2*lanes&&quadratic<cost){order=2;cost=quadratic;w=width(curve);}
                index[i>>>SHIFT]=(bits<<7)|(order<<5)|w;
                bits+=cost;
            }
            int count=((bits+31)>>>5)+1;
            if((count+index.length)*Integer.BYTES+48>=length*Short.BYTES){
                wide=java.util.Arrays.copyOf(samples,length);words=null;starts=null;return;
            }
            wide=null;starts=index;words=new int[count];
            long pending=0;
            int filled=0,out=0;
            for(int i=0;i<length;i+=RUN){
                int entry=index[i>>>SHIFT],order=entry>>>5&3;
                int end=Math.min(i+RUN,length);
                for(int j=i;j<end;j++){
                    int v=samples[j],w=16;
                    if(j-i>=order*lanes){
                        w=entry&31;
                        if(order>0)v-=samples[j-lanes];
                        if(order==2)v+=samples[j-2*lanes]-samples[j-lanes];
                    }
                    pending|=(long)(v&((1<<w)-1))<<filled;
                    filled+=w;
                    if(filled>=32){words[out++]=(int)pending;pending>>>=32;filled-=32;}
                }
            }
            if(filled!=0)words[out]=(int)pending;
        }

        private int signed(int bit,int shift){
            int i=bit>>>5;
            int value=(int)((Integer.toUnsignedLong(words[i])|((long)words[i+1]<<32))>>>(bit&31));
            return (value<<shift)>>shift;
        }
        void read(int base,int n,int lanes,short[] dst,int at){
            if(wide!=null){System.arraycopy(wide,base,dst,at,n);return;}
            int entry=starts[base>>>SHIFT],bit=entry>>>7,order=entry>>>5&3;
            int width=entry&31,shift=32-width,end=at+n;
            for(int k=0;k<order*lanes;k++,bit+=16)dst[at++]=(short)signed(bit,16);
            if(order==0){
                for(;at<end;at++,bit+=width)dst[at]=(short)signed(bit,shift);
            }else if(order==1){
                for(;at<end;at++,bit+=width)dst[at]=(short)(dst[at-lanes]+signed(bit,shift));
            }else{
                for(;at<end;at++,bit+=width)dst[at]=(short)(2*dst[at-lanes]-dst[at-2*lanes]+signed(bit,shift));
            }
        }
    }
    private final int frames;
    final int channels;

    private PreparedAudioClip(ArrayList<ByteBuffer> pages, int bytes, int channels, short[] scratch) {
        this.channels=channels;
        int count=bytes/Short.BYTES;
        frames=count/channels;
        blocks=new Block[(count+BLOCK_SAMPLES-1)>>>BLOCK_SHIFT];
        for(int at=0;at<count;at+=BLOCK_SAMPLES){
            int length=Math.min(BLOCK_SAMPLES,count-at);
            for(int offset=0;offset<length;offset+=Decoder.PAGE/Short.BYTES){
                var page=pages.get((at+offset)*Short.BYTES/Decoder.PAGE);
                page.flip().asShortBuffer().get(scratch,offset,page.remaining()/Short.BYTES);
            }
            blocks[at>>>BLOCK_SHIFT]=new Block(scratch,length,channels);
        }
    }

    int frames() { return frames; }
    // Single-consumer cursor, never shared across voices or overlap lanes.
    static final class Reader {
        private final short[] pcm=new short[2*RUN];
        private PreparedAudioClip current;
        private int even=-1,odd=-1;
        private int position(PreparedAudioClip clip,int index){
            int base=index&-RUN;
            int at=index&RUN;
            if(clip!=current||(at==0?even:odd)!=base){
                if(clip!=current){current=clip;even=odd=-1;}
                clip.blocks[base>>>BLOCK_SHIFT].read(base&(BLOCK_SAMPLES-1),
                        Math.min(RUN,clip.frames*clip.channels-base),clip.channels,pcm,at);
                if(at==0)even=base;else odd=base;
            }
            return index&(2*RUN-1);
        }
        short sample(PreparedAudioClip clip,int index){return pcm[position(clip,index)];}
        float interpolate(PreparedAudioClip clip,int frame,float fraction,int outputs,int channel){
            int lanes=clip.channels;
            int index=frame*lanes+(lanes==1?0:channel);
            int at=position(clip,index);
            // Adjacent samples inside the same page require no second lookup.
            boolean mono=lanes==2&&outputs==1;
            float a=mono?(pcm[at]+pcm[at+1])*.5f:pcm[at];
            if(fraction==0||frame==clip.frames-1)return a;
            int next=(index&(RUN-1))+lanes<RUN?at+lanes:position(clip,index+lanes);
            float b=mono?(pcm[next]+pcm[next+1])*.5f:pcm[next];
            return a+(b-a)*fraction;
        }
    }

    static PreparedAudioClip prepare(ResourceProvider provider, ResourceLocation id) throws IOException {
        return new Decoder().prepare(provider,id);
    }

    // One scratch owner per preparation pass. FloatSampleSource.read(size)
    // allocates size+8192 direct bytes even for a single short sound. Consume
    // the same decoder chunks in bounded pages, never retained by a voice.
    static final class Decoder implements FloatConsumer {
        private static final int PAGE=32768;
        private final ArrayList<ByteBuffer> pages=new ArrayList<>();
        // Reuse the signed conversion window for every block in this load.
        private short[] samples;
        private int size;
        private ByteBuffer current;

        @Override public void accept(float value){
            if(size>=LIMIT)return;
            if(current==null||!current.hasRemaining()){
                int page=size/PAGE;
                if(page==pages.size())pages.add(ByteBuffer.allocate(PAGE).order(ByteOrder.LITTLE_ENDIAN));
                current=pages.get(page).clear();
            }
            // Preserve MC ChunkedSampleByteBuf's signed PCM rounding and saturation.
            current.putShort((short)Math.clamp((int)(value*32767.5F-0.5F),-32768,32767));
            size+=Short.BYTES;
        }

        PreparedAudioClip prepare(ResourceProvider provider, ResourceLocation id) throws IOException {
            var resource=provider.getResourceOrThrow(id);
            if(ModelBlocks.installed(resource))return ENCODED.resolve(id.toString(),()->decode(id,resource));
            return decode(id,resource);
        }

        private PreparedAudioClip decode(ResourceLocation id,net.minecraft.server.packs.resources.Resource resource)throws IOException{
            try(var input=resource.open();var decoder=new JOrbisAudioStream(input)){
                var format = decoder.getFormat();
                int channels = format.getChannels();
                if ((channels != 1 && channels != 2) || format.getSampleRate() != 48000
                        || format.getSampleSizeInBits() != 16 || format.isBigEndian())
                    throw new IOException("Unexpected converted source PCM format: " + id);
                size=0;
                current=null;
                while(size<LIMIT&&decoder.readChunk(this)) { /* read one complete packet */ }
                if(size>=LIMIT||size==0||size%(2*channels)!=0)
                    throw new IOException("Invalid or oversized source PCM: "+id);
                            if(samples==null)samples=new short[BLOCK_SAMPLES];
                            return new PreparedAudioClip(pages,size,channels,samples);
            }
        }
    }

    static long decodes() { return ENCODED.builds(); }
    static long reused() { return ENCODED.hits(); }
}
