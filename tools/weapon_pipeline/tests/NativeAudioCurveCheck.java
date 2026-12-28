import com.atlanticpho.destiny2mod.client.sound.NativeAudioCurve;
import com.google.gson.*;
import java.nio.file.*;

/** Cross-language check against unchanged current original setup/converter. */
public final class NativeAudioCurveCheck {
    public static void main(String[] args)throws Exception{
        var fixture=JsonParser.parseString(Files.readString(Path.of(args[0]))).getAsJsonObject();int checks=0;
        for(var element:fixture.getAsJsonArray("curves")){
            var row=element.getAsJsonObject();var description=row.deepCopy();
            description.addProperty("schema",1);description.addProperty("parameter",String.format("%08X",row.get("parameter").getAsLong()));
            // All source property curves use the same converter; filter enums
            // unrelated to voice gain/pitch only for this isolated math check.
            description.addProperty("property",0);description.addProperty("accumulation",2);
            var curve=new NativeAudioCurve(description);
            for(var item:row.getAsJsonArray("samples")){
                var sample=item.getAsJsonObject();float input=sample.get("input").getAsFloat(),actual=curve.sample(input);
                int expected=sample.get("bits").getAsInt();
                if(Float.floatToRawIntBits(actual)!=expected)throw new AssertionError(
                    row.get("parameter")+" input="+input+" expected="+Float.intBitsToFloat(expected)+" actual="+actual+" scaling="+row.get("scaling"));
                checks++;
            }
        }
        var report=new JsonObject();report.addProperty("passed",true);report.addProperty("bit_exact_samples",checks);
        report.addProperty("current_original_table_setup_and_converter",true);report.addProperty("actual_game_producers_executed",false);
        Files.writeString(Path.of(args[1]),new GsonBuilder().setPrettyPrinting().create().toJson(report));System.out.println(report);
    }
}
