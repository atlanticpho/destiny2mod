import com.atlanticpho.destiny2mod.client.sound.NativeFutzBoxKernel;
import com.google.gson.*;
import java.nio.file.*;
import java.util.*;

/** Runs production DSP against float32 output from unmodified native DSP. */
public final class NativeFutzBoxCheck {
    private static float[] values(JsonArray array){
        float[] result=new float[array.size()];
        for(int i=0;i<result.length;i++)result[i]=Float.intBitsToFloat((int)array.get(i).getAsLong());
        return result;
    }
    public static void main(String[] args)throws Exception{
        var root=JsonParser.parseString(Files.readString(Path.of(args[0]))).getAsJsonObject();
        int count=0,frames=0;
        for(var row:root.getAsJsonArray("cases")){
            var test=row.getAsJsonObject();var configuration=test.getAsJsonObject("configuration");
            var kernel=new NativeFutzBoxKernel(values(configuration.getAsJsonArray("filter_state_bits")),values(configuration.getAsJsonArray("shaper_state_bits")));
            float[] input=values(test.getAsJsonArray("input_bits"));
            int at=0;
            for(var block:test.getAsJsonArray("blocks")){
                int n=block.getAsInt();kernel.process(input,at,n,1);at+=n;
            }
            if(at!=input.length)throw new AssertionError("Incomplete streaming fixture");
            var expected=test.getAsJsonArray("expected_bits");
            for(int i=0;i<input.length;i++){
                int actual=Float.floatToRawIntBits(input[i]),original=(int)expected.get(i).getAsLong();
                if(actual!=original)throw new AssertionError(test.get("name")+" frame="+i+" actual="+Integer.toHexString(actual)+" original="+Integer.toHexString(original));
            }
            // Strided channels must keep independent state and the same result.
            float[] stereo=new float[input.length*2];float[] raw=values(test.getAsJsonArray("input_bits"));
            for(int i=0;i<raw.length;i++){stereo[i*2]=raw[i];stereo[i*2+1]=-raw[i];}
            var left=new NativeFutzBoxKernel(values(configuration.getAsJsonArray("filter_state_bits")),values(configuration.getAsJsonArray("shaper_state_bits")));
            left.process(stereo,0,input.length,2);
            for(int i=0;i<input.length;i++){
                if(Float.floatToRawIntBits(stereo[i*2])!=Float.floatToRawIntBits(input[i]))throw new AssertionError("Strided output changed");
                if(Float.floatToRawIntBits(stereo[i*2+1])!=Float.floatToRawIntBits(-raw[i]))throw new AssertionError("Other channel was modified");
            }
            count++;frames+=input.length;
        }
        System.out.println("NATIVE_FUTZBOX_KERNEL_PASS cases="+count+" frames="+frames+" all_f32_bits_equal=true independent_stereo=true");
    }
}
