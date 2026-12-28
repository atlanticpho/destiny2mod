import com.atlanticpho.destiny2mod.client.resource.pojo.display.gun.*;
import com.google.gson.*;
import net.minecraft.resources.ResourceLocation;
import java.nio.file.*;

/** Compare the actual MC evaluator against decoded source expressions at several GUI scales. */
public final class VerifyHudPrograms {
    static void require(boolean condition, String reason) { if (!condition) throw new AssertionError(reason); }
    public static void main(String[] args) throws Exception {
        var gson = com.atlanticpho.destiny2mod.client.resource.ClientAssetsManager.GSON;
        var doc = JsonParser.parseString(Files.readString(Path.of(args[0]))).getAsJsonObject();
        int cases = 0, scalars = 0;
        for (var fixture : doc.getAsJsonArray("programs")) {
            var object = fixture.getAsJsonObject();
            var program = gson.fromJson(object.get("program"), ReticleProgram.class); program.init();
            for (var sample : object.getAsJsonArray("samples")) {
                var s = sample.getAsJsonObject();
                float[] actual = program.evaluate(s.get("height").getAsFloat(), s.get("bloom").getAsFloat(), s.get("fov").getAsFloat(),
                        s.has("autoAim") ? s.get("autoAim").getAsFloat() : 0f);
                var expected = s.getAsJsonArray("expected"); require(actual.length == expected.size(), "expression count");
                for (int i = 0; i < actual.length; i++) {
                    float want = expected.get(i).getAsFloat();
                    require(Float.isFinite(actual[i]) && Math.abs(actual[i] - want) <= 0.00001f * Math.max(1, Math.abs(want)),
                            program.sourceTag + " expression " + i + ": " + actual[i] + " != " + want);
                    scalars++;
                }
                cases++;
            }
            String json = "{\"crosshairs\":{\"hip\":{\"source_program\":" + object.get("program") + "},\"ads\":{\"hide\":true}}}";
            var display = gson.fromJson(json, GunDisplay.class); display.init();
            require(display.getCrosshairs().select(false,0).sourceProgram != null, "actual display loader");
            require(display.getCrosshairs().select(true,0) == null, "unknown sprint must not inherit hip");
            require(display.getCrosshairs().select(true,1).hide, "ADS takes priority");
            if (json.contains("C29096C3")) {
                try { gson.fromJson(json.replace("C29096C3", "DEADBEEF"),GunDisplay.class).init();
                    throw new AssertionError("Unknown input silently defaulted");
                } catch (IllegalArgumentException expected) {}
            }
        }
        for (int i = 1; i < args.length; i++) {
            var display = gson.fromJson(Files.readString(Path.of(args[i])), GunDisplay.class); display.init();
            var set = display.getCrosshairs(); require(set.select(false,0).sourceProgram != null,"installed source hip");
            require(set.select(false,1).layers.getFirst().sourceMesh != null,"existing ADS mesh retained");
            require(set.select(true,0)==null,"rejected shared-dot sprint binding removed");
            require(set.select(true,1)==set.select(false,1),"installed ADS priority over sprint");
        }
        System.out.println("MC HUD expression/source parity passed: " + cases + " cases, " + scalars + " scalar results; display/state/unknown-input checks passed");
    }
}
