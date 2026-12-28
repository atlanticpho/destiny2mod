import com.atlanticpho.destiny2mod.client.sound.NativeFutzBoxProfile;
import com.atlanticpho.destiny2mod.client.sound.NativeFutzBoxStream;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.atomic.AtomicBoolean;
import javax.sound.sampled.AudioFormat;
import net.minecraft.client.sounds.AudioStream;

public final class NativeFutzBoxStreamCheck {
    private static final class Memory implements AudioStream {
        final byte[] bytes;final AudioFormat format;int offset;boolean closed,overread;ByteBuffer latest;
        Memory(byte[] bytes,int rate,int channels){this.bytes=bytes;format=new AudioFormat(rate,16,channels,true,false);}
        public AudioFormat getFormat(){return format;}
        public ByteBuffer read(int size){
            if(closed||offset==bytes.length)return null;
            int n=Math.min(overread?size*3:size,bytes.length-offset);latest=ByteBuffer.wrap(bytes,offset,n).slice().order(ByteOrder.LITTLE_ENDIAN);offset+=n;return latest;
        }
        public void close(){closed=true;}
    }
    private static byte[] pcm(com.google.gson.JsonArray values){
        var b=ByteBuffer.allocate(values.size()*2).order(ByteOrder.LITTLE_ENDIAN);
        for(var v:values)b.putShort(v.getAsShort());return b.array();
    }
    private static void same(ByteBuffer actual,byte[] expected,int offset){
        if(actual==null)throw new AssertionError("Early source EOF");
        while(actual.hasRemaining())if(actual.get()!=expected[offset++])throw new AssertionError("PCM16 differs from original native DSP");
    }
    public static void main(String[] args)throws Exception{
        JsonObject fixture=JsonParser.parseString(Files.readString(Path.of(args[0]))).getAsJsonObject();
        var profile=new NativeFutzBoxProfile(fixture.getAsJsonObject("profile"));
        int checks=0;long frames=0;
        for(var value:fixture.getAsJsonArray("cases")){
            var row=value.getAsJsonObject();int rate=row.get("rate").getAsInt(),channels=row.get("channels").getAsInt();
            byte[] source=pcm(row.getAsJsonArray("input")),expected=pcm(row.getAsJsonArray("expected"));
            var memory=new Memory(source,rate,channels);var bypass=new AtomicBoolean(false);
            try(var stream=new NativeFutzBoxStream(memory,profile,bypass::get)){
                int offset=0;
                for(var chunk:row.getAsJsonArray("blocks")){
                    int count=chunk.getAsInt()*channels*2;var output=stream.read(count);
                    if(output.remaining()!=count)throw new AssertionError("Source read size changed");
                    same(output,expected,offset);offset+=count;
                }
                while(true){var output=stream.read(128*channels*2);if(output==null)break;
                    int count=output.remaining();same(output,expected,offset);offset+=count;}
                if(offset!=expected.length||stream.processedFrames()!=expected.length/(channels*2))throw new AssertionError("Tail drain mismatch");
                frames+=stream.processedFrames();
            }
            if(!memory.closed)throw new AssertionError("Delegate was not closed");checks++;

            // Bypassed transport stays byte-identical and adds no effect tail.
            memory=new Memory(source,rate,channels);
            try(var stream=new NativeFutzBoxStream(memory,profile,()->true)){
                var output=stream.read(source.length);
                if(output!=memory.latest)throw new AssertionError("Bypass should reuse the decoder's PCM buffer");
                same(output,source,0);
                if(stream.read(128*channels*2)!=null||stream.processedFrames()!=0)throw new AssertionError("Bypass executed DSP");
            }
            checks++;

            // Execute the original plugin's Reset semantics, which preserve
            // filter/envelope history while skipping the bypassed samples.
            memory=new Memory(source,rate,channels);bypass=new AtomicBoolean(false);
            try(var stream=new NativeFutzBoxStream(memory,profile,bypass::get)){
                int step=16*channels*2;
                stream.read(step);bypass.set(true);same(stream.read(step),source,step);
                bypass.set(false);var actual=stream.read(step);
                same(actual,pcm(row.getAsJsonArray("resume_expected")),0);
                if(stream.resets()!=2)throw new AssertionError("Unexpected source reset count");
                stream.requestStop();if(stream.read(step)!=null)throw new AssertionError("Cancelled stream continued decoding");
            }
            checks++;
        }
        // Minecraft requests one second and initially queues four buffers.
        // Both a cooperative decoder and a decoder returning larger chunks
        // must produce bounded, frame-aligned reads with identical native PCM.
        for(var value:fixture.getAsJsonArray("transport_cases")){
            var row=value.getAsJsonObject();int rate=row.get("rate").getAsInt(),channels=row.get("channels").getAsInt();
            byte[] source=pcm(row.getAsJsonArray("input")),expected=pcm(row.getAsJsonArray("expected"));
            for(boolean overread:new boolean[]{false,true}){
                var memory=new Memory(source,rate,channels);memory.overread=overread;
                try(var stream=new NativeFutzBoxStream(memory,profile,()->false)){
                    int offset=0;
                    while(true){var output=stream.read(rate*channels*2);if(output==null)break;
                        int count=output.remaining();
                        if(count>NativeFutzBoxStream.MAX_FRAMES_PER_READ*channels*2||count%(channels*2)!=0)
                            throw new AssertionError("MC prefetch was not bounded at PCM frame boundaries");
                        same(output,expected,offset);offset+=count;
                    }
                    if(offset!=expected.length)throw new AssertionError("Bounded transport dropped PCM");
                    frames+=stream.processedFrames();checks++;
                }
            }
        }
        for(double distance:new double[]{0,1.999999,2,499.999999,500,1000}){
            boolean wanted=distance<2||distance>=500;
            if(profile.bypass(distance)!=wanted)throw new AssertionError("Source constant bypass boundary changed");checks++;
        }
        System.out.println("NATIVE_FUTZBOX_PCM_STREAM_PASS checks="+checks+" frames="+frames+" native_pcm16_equal=true stereo=true bypass_reset=true close=true");
    }
}
