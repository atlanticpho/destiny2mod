import com.atlanticpho.destiny2mod.client.sound.NativeSoundGrainSelector;
import com.google.gson.JsonParser;
import java.util.Random;

/** Exercises the actual Java selector, including original no-repeat semantics. */
public class NativeSoundGrainCheck {
    public static void main(String[] args) {
        var source=JsonParser.parseString("{\"avoid_repeat\":2,\"choices\":[{\"sound\":\"a\",\"weight\":1},{\"sound\":\"b\",\"weight\":8},{\"sound\":\"c\",\"weight\":2}]}").getAsJsonObject();
        var selector=new NativeSoundGrainSelector(source);var random=new Random(731);
        String previous="", before="";
        for(int i=0;i<1000;i++) {
            String current=selector.next(random::nextDouble);
            if(current.equals(previous)||current.equals(before))throw new AssertionError("Source avoid-repeat lost");
            before=previous;previous=current;
        }
        source.addProperty("avoid_repeat",0);
        var weighted=new NativeSoundGrainSelector(source);int heavy=0;
        for(int i=0;i<10000;i++)if(weighted.next(random::nextDouble).equals("b"))heavy++;
        if(heavy<6900||heavy>7600)throw new AssertionError("Source weighted draw lost: "+heavy);
        try {weighted.next(()->1);throw new AssertionError("Out-of-range random accepted");}
        catch(IllegalArgumentException expected){}
        source.addProperty("avoid_repeat",3);
        try {new NativeSoundGrainSelector(source);throw new AssertionError("Impossible avoid-repeat accepted");}
        catch(IllegalArgumentException expected){}
        System.out.println("PASS original grain avoid-repeat, weights and independent random calls");
    }
}
