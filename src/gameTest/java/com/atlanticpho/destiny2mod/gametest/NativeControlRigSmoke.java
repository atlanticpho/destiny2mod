package com.atlanticpho.destiny2mod.gametest;

import com.atlanticpho.destiny2mod.client.animation.statemachine.NativeControlRig;
import com.google.gson.*;

import java.nio.file.Files;
import java.nio.file.Path;

/** Comparison against object poses executed by the original x64 rig routine. */
public final class NativeControlRigSmoke {
    private NativeControlRigSmoke() { }

    public static void main(String[] args) throws Exception {
        Path input = Path.of(args[0]);
        JsonObject document = JsonParser.parseString(Files.readString(input)).getAsJsonObject();
        int samples = 0, transforms = 0;
        double maximum = 0;
        for (JsonElement e : document.getAsJsonArray("fixtures")) {
            JsonObject fixture = e.getAsJsonObject();
            NativeControlRig rig = NativeControlRig.fromJson(fixture.getAsJsonObject("rig"));
            for (JsonElement sampleElement : fixture.getAsJsonArray("samples")) {
                JsonObject sample = sampleElement.getAsJsonObject();
                double[][] actual = rig.evaluate(matrix(sample.getAsJsonArray("controls")));
                double[][] expected = matrix(sample.getAsJsonArray("expected_object_poses"));
                for (int i = 0; i < actual.length; i++) {
                    for (int j = 0; j < 8; j++) {
                        double error = Math.abs(actual[i][j] - expected[i][j]);
                        if (!(error <= 3e-6)) throw new AssertionError("Native F61420 mismatch: "
                                + sample.get("label") + ", bone=" + i + ", component=" + j + ", error=" + error);
                        maximum = Math.max(maximum, error);
                    }
                }
                samples++;
                transforms += actual.length;
            }
        }
        // Do not silently execute an unsupported source reference program.
        JsonObject unsupported = document.getAsJsonArray("fixtures").get(0).getAsJsonObject()
                .getAsJsonObject("rig").deepCopy();
        JsonObject descriptor = unsupported.getAsJsonArray("descriptors").get(0).getAsJsonObject();
        String raw = descriptor.get("raw_hex").getAsString();
        descriptor.addProperty("raw_hex", raw.substring(0, 16) + "06" + raw.substring(18));
        try {
            NativeControlRig.fromJson(unsupported);
            throw new AssertionError("Unsupported reference mode was accepted");
        } catch (IllegalArgumentException expected) { }
        JsonObject result = new JsonObject();
        result.addProperty("passed", true);
        result.addProperty("weapons", document.getAsJsonArray("weapons").size());
        result.addProperty("unique_rigs", document.getAsJsonArray("fixtures").size());
        result.addProperty("samples", samples);
        result.addProperty("transforms", transforms);
        result.addProperty("maximum_absolute_error", maximum);
        Files.writeString(Path.of(args[1]), new GsonBuilder().setPrettyPrinting().create().toJson(result));
        System.out.println(result);
    }

    private static double[][] matrix(JsonArray array) {
        double[][] result = new double[array.size()][];
        for (int i = 0; i < array.size(); i++) {
            JsonArray row = array.get(i).getAsJsonArray();
            result[i] = new double[row.size()];
            for (int j = 0; j < row.size(); j++) result[i][j] = row.get(j).getAsDouble();
        }
        return result;
    }
}
