import com.atlanticpho.destiny2mod.client.sound.NativeAudioCurve;
import com.atlanticpho.destiny2mod.client.sound.NativeAudioRtpcMix;
import com.google.gson.*;
import java.nio.file.*;
import java.util.*;

/** Production curve/mix consumers against actual installed source descriptors. */
public final class NativeAudioListenerCheck {
    private static int cases,curves;
    private static void check(boolean value,String message){if(!value)throw new AssertionError(message);}
    private static void walk(JsonElement element){
        if(element.isJsonArray()){for(var item:element.getAsJsonArray())walk(item);return;}
        if(!element.isJsonObject())return;
        var object=element.getAsJsonObject();
        if(object.has("volume_db")&&object.has("rtpc_curves")){
            var mix=new NativeAudioRtpcMix(object);boolean position=false;
            for(var item:object.getAsJsonArray("rtpc_curves")){
                var row=item.getAsJsonObject();if(row.get("property").getAsInt()==42){position=true;curves++;
                    var curve=new NativeAudioCurve(row);
                    check(curve.sample(0)==100&&curve.sample(.5f)==100&&curve.sample(1)==0,"original constant type-blend endpoints");
                }
            }
            if(position)for(int local=0;local<=1;local++)for(int relation=0;relation<=2;relation++){
                final int own=local,team=relation;
                mix.update(hash->switch(hash){case "39FD3B24"->own;case "E729F6E8"->team;default->1;});
                check(mix.positioningBlend()==(local==1?0:100),"type-blend isolated from gain/pitch");
                check(Float.isFinite(mix.gain())&&mix.gain()>0&&Float.isFinite(mix.pitch()),"finite original audible voice");cases++;
            }
        }
        for(var entry:object.entrySet())if(!entry.getKey().equals("source_xml"))walk(entry.getValue());
    }
    public static void main(String[]args)throws Exception{
        var root=JsonParser.parseString(Files.readString(Path.of(args[0]))).getAsJsonObject();
        walk(root.getAsJsonObject("sequence_gates").get("voices"));
        check(curves==10&&cases==60,"actual source positioning descriptors and relation fixtures");
        System.out.println("BUSINESS_AUDIO_LISTENER_JAVA passed "+cases+" original voice mixes; "+curves+" source type-blend curves");
    }
}
