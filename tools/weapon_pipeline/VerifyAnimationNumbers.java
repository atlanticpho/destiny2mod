import com.atlanticpho.destiny2mod.client.animation.BedrockAnimationReader;
import com.google.gson.JsonParser;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.TreeMap;

/** Check the exported XYZ vectors, time order and units at the playback boundary. */
public final class VerifyAnimationNumbers {
    public static void main(String[] args) throws Exception {
        Path file=Path.of(args[0]);
        var source=JsonParser.parseString(Files.readString(file)).getAsJsonObject().getAsJsonObject("animations");
        int checked=0;
        try(var input=Files.newBufferedReader(file)){
            for(var clip:BedrockAnimationReader.read(input)){
                var bones=source.getAsJsonObject(clip.name).getAsJsonObject("bones");
                for(var bone:clip.getChannels().entrySet()){
                    for(var channel:bone.getValue()){
                        String name=switch(channel.type){
                            case TRANSLATION -> "position";
                            case ROTATION -> "rotation";
                            case SCALE -> "scale";
                        };
                        var keys=new TreeMap<Double,com.google.gson.JsonElement>();
                        var values=bones.getAsJsonObject(bone.getKey()).getAsJsonObject(name);
                        for(var e:values.entrySet())keys.put(Double.parseDouble(e.getKey()),e.getValue());
                        var track=channel.content;
                        if(track.keyframeTimeS.length!=keys.size())throw new AssertionError("key count");
                        int row=0;
                        for(var key:keys.entrySet()){
                            if(track.keyframeTimeS[row]!=key.getKey().floatValue())throw new AssertionError("key time");
                            for(int i=0;i<3;i++){
                                float x=key.getValue().getAsJsonArray().get(i).getAsFloat();
                                float expected=switch(channel.type){
                                    case TRANSLATION -> x/16;
                                    case ROTATION -> (float)Math.toRadians(x);
                                    case SCALE -> x;
                                };
                                if(Float.floatToIntBits(expected)!=Float.floatToIntBits(track.xyz[3*row+i]))
                                    throw new AssertionError(clip.name+"/"+bone.getKey()+"/"+key.getKey());
                                checked++;
                            }
                            row++;
                        }
                    }
                }
            }
        }
        if(checked==0)throw new AssertionError("No animated vectors");
        System.out.println("PASS actual gun-pack deserializer: "+checked+" values");
    }
}
