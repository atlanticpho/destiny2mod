import com.atlanticpho.destiny2mod.client.animation.GuardianActivityPlayback;
import com.google.gson.JsonParser;
import java.nio.file.*;

public final class GuardianActivityPlaybackChecks {
    private static int checks;
    private static void close(float actual,float expected){checks++;if(Math.abs(actual-expected)>2e-6)throw new AssertionError(actual+" != "+expected);}
    public static void main(String[] args)throws Exception{
        var events=JsonParser.parseString(Files.readString(Path.of(args[0]))).getAsJsonObject().getAsJsonArray("events");
        var state=new GuardianActivityPlayback<Integer>();
        for(var item:events){var event=item.getAsJsonObject();double time=event.get("time").getAsDouble();
            if(event.get("op").getAsString().equals("select"))state.select(event.get("id").getAsInt(),event.get("group").getAsInt(),time);else state.advance(time);
            var oracle=event.getAsJsonObject("expected");
            close(state.previousWeight(),oracle.get("previous_weight").getAsFloat());
            close(state.currentWeight(),1-oracle.get("previous_weight").getAsFloat());
            close(state.currentClass(),oracle.get("current_class").getAsInt());
            close(state.previousClass(),oracle.get("previous_class").getAsInt());
            close(state.secondaryWeight(),oracle.get("secondary_weight").getAsFloat());
            float before=state.previousWeight();state.advance(time);state.advance(time-.01);close(state.previousWeight(),before);
        }
        System.out.println("PASS "+checks+" checks against 40 original setter/decay/producer/group events, including interrupted transitions and nonadvancing probes");
    }
}
