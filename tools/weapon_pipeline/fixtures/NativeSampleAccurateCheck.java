import com.atlanticpho.destiny2mod.client.sound.NativeSampleAccurateStream;
import com.atlanticpho.destiny2mod.client.sound.NativeSoundGrainSelector;
import com.google.gson.JsonParser;
import java.util.Map;
import javax.sound.sampled.AudioFormat;

/** Byte-exact seam checks on the production stream with independent fixture
 * PCM, including boundaries inside host reads and queued versus played. */
public final class NativeSampleAccurateCheck {
    private static void check(boolean value,String why){if(!value)throw new AssertionError(why);}
    private static NativeSoundGrainSelector selector(){return new NativeSoundGrainSelector(JsonParser.parseString(
        "{\"avoid_repeat\":1,\"choices\":[{\"sound\":\"a\",\"weight\":3},{\"sound\":\"b\",\"weight\":7}]}"
    ).getAsJsonObject());}
    private static byte[] pcm(int frames,int channels,int start){
        byte[] bytes=new byte[frames*channels*2];
        for(int i=0;i<frames*channels;i++){short value=(short)(start+i);bytes[2*i]=(byte)value;bytes[2*i+1]=(byte)(value>>8);}
        return bytes;
    }
    public static void main(String[] args)throws Exception{
        long checked=0,completed=0;
        for(int channels=1;channels<=2;channels++){
            var format=new AudioFormat(48000,16,channels,true,false);
            byte[] a=pcm(7,channels,0x1234),b=pcm(11,channels,-0x4321);
            var selector=selector();String first=selector.next(()->0);
            var stream=new NativeSampleAccurateStream(Map.of("a",new NativeSampleAccurateStream.Clip(format,a),
                "b",new NativeSampleAccurateStream.Clip(format,b)),selector,first,()->.5);
            long consumed=0;int[] sizes={1,7,16,13,512,3,4096};int period=a.length+b.length;
            for(int read=0;read<1000;read++){
                int size=sizes[read%sizes.length]*format.getFrameSize();var actual=stream.read(size);
                check(actual.remaining()==size,"Short read inserts a seam");
                for(int i=0;i<size;i++){
                    int position=(int)(consumed++%period);byte expected=position<a.length?a[position]:b[position-a.length];
                    check(actual.get()==expected,"PCM byte changed at seam "+consumed);checked++;
                }
                check(stream.completedGrains()==completed,"Lookahead counted as played");
                stream.processed(size);stream.channelState(true,false,4);
                long whole=consumed/period,partial=consumed%period;
                long minimum=whole*2+(partial>=a.length?1:0);
                check(stream.completedGrains()==minimum,"Wrong actual completed grain count");
                completed=stream.completedGrains();
            }
            check(stream.playingChecks()==1000&&stream.underruns()==0,"Actual channel state lost");
            stream.requestStop();stream.channelState(false,true,4);check(stream.underruns()==0,"Intentional stop counted as underrun");
            check(stream.read(format.getFrameSize())==null,"Stopped stream supplies stale audio");stream.close();
            check(stream.read(format.getFrameSize())==null,"Closed stream still queues audio");completed=0;
        }
        var format=new AudioFormat(48000,16,1,true,false);var selection=selector();
        var stream=new NativeSampleAccurateStream(Map.of("a",new NativeSampleAccurateStream.Clip(format,pcm(7,1,100)),
            "b",new NativeSampleAccurateStream.Clip(format,pcm(11,1,300))),selection,selection.next(()->0),()->.5);
        try{stream.read(3);throw new AssertionError("Unaligned read accepted");}catch(IllegalArgumentException expected){}
        try{new NativeSampleAccurateStream(Map.of("a",new NativeSampleAccurateStream.Clip(format,pcm(7,1,100)),
            "b",new NativeSampleAccurateStream.Clip(new AudioFormat(44100,16,1,true,false),pcm(11,1,300))),selector(),"a",()->.5);
            throw new AssertionError("Resampling invented");}catch(IllegalArgumentException expected){}
        stream.close();
        // Two voices share a prepared playlist, never a position or stop signal.
        var bank=new NativeSampleAccurateStream.Playlist(Map.of(
            "a",new NativeSampleAccurateStream.Clip(format,pcm(7,1,100)),
            "b",new NativeSampleAccurateStream.Clip(format,pcm(11,1,300))));
        var left=selector();var right=selector();
        var a=new NativeSampleAccurateStream(bank,left,left.next(()->0),()->.5);
        var b=new NativeSampleAccurateStream(bank,right,right.next(()->0),()->.5);
        var head=a.read(14);a.close();
        check(head.equals(b.read(14)),"Shared playlist leaked position or stop across voices");
        check(b.read(22).equals(java.nio.ByteBuffer.wrap(pcm(11,1,300))),"Second clip lost after peer stopped");
        b.close();
        var isolatedSelector=new NativeSoundGrainSelector(JsonParser.parseString(
            "{\"avoid_repeat\":1,\"choices\":[{\"sound\":\"a\",\"weight\":1},{\"sound\":\"b\",\"weight\":1},{\"sound\":\"bad\",\"weight\":1}]}"
        ).getAsJsonObject());
        var isolated=new NativeSampleAccurateStream(bank,isolatedSelector,isolatedSelector.next(()->0),()->0);
        check(isolated.read(360).remaining()==360,"Unused missing alternative muted valid playlist");
        isolated.close();
        System.out.println("PASS byte_exact_pcm_seams="+checked+" mono/stereo variable reads, played/lookahead, stop and mismatched formats");
    }
}
