package com.atlanticpho.destiny2mod.client.render;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HexFormat;
import java.util.Set;

/** Actual Work34 source declarations drive both draw selection and preparation. */
public final class NativeFistsProjectionPreparationChecks {
    private static int checks;
    private static void check(boolean value,String message) {
        checks++;
        if(!value)throw new AssertionError(message);
    }
    public static void main(String[] args)throws Exception {
        if(args.length!=1)throw new IllegalArgumentException("Actual Work34 parameter JSON required");
        JsonObject source=JsonParser.parseString(Files.readString(Path.of(args[0]))).getAsJsonObject();
        NativeFistsSurfaceProjection.install(source);
        var baseline=NativeFistsSurfaceProjection.requiredMaterials();
        check(baseline.equals(Set.of("80D89CA9","80D89CAA","80D89CAD","80D89CAE","80D8DB85","80D93A03")),
                "All six current source-selected projection materials must remain prepared");

        // A valid content change needs no matching Java material admission entry.
        var next=source.deepCopy();
        var resources=next.getAsJsonObject("resources");
        String first=resources.keySet().iterator().next();
        var row=resources.getAsJsonObject(first);
        byte[] raw=HexFormat.of().parseHex(row.get("original112").getAsString());
        ByteBuffer.wrap(raw).order(ByteOrder.LITTLE_ENDIAN).putInt(4,0x12345678);
        row.addProperty("original112",HexFormat.of().formatHex(raw));
        NativeFistsSurfaceProjection.install(next);
        var selected=NativeFistsSurfaceProjection.requiredMaterials();
        check(selected.contains("12345678"),"Preparation follows the actual referenced resource, without a fixed Java list");
        row.addProperty("original112","");
        check(NativeFistsSurfaceProjection.requiredMaterials()==selected,"Published definitions do not retain caller JSON");

        var unreferenced=source.deepCopy();
        unreferenced.getAsJsonObject("resources").add("12345678",new JsonObject());
        NativeFistsSurfaceProjection.install(unreferenced);
        check(NativeFistsSurfaceProjection.requiredMaterials().equals(baseline),"Unconsumed resource declarations do not enter preparation");
        selected=NativeFistsSurfaceProjection.requiredMaterials();

        var missing=source.deepCopy();
        missing.getAsJsonObject("resources").remove(first);
        try {
            NativeFistsSurfaceProjection.install(missing);
            throw new AssertionError("Referenced missing resource must fail before publication");
        }catch(java.io.IOException expected) {
            check(NativeFistsSurfaceProjection.requiredMaterials()==selected,"Failed preparation retains the complete preceding generation");
        }
        try {
            selected.add("mutation");
            throw new AssertionError("Published material inventory must be immutable");
        }catch(UnsupportedOperationException expected) {checks++;}

        NativeFistsSurfaceProjection.clearSources();
        check(NativeFistsSurfaceProjection.requiredMaterials().isEmpty(),"Resource retirement releases the published definition owner");
        System.out.println("NativeFistsProjectionPreparationChecks "+checks+" PASS");
    }
}
