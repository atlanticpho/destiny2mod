package com.atlanticpho.destiny2mod.client.render;

import com.google.gson.JsonParser;
import java.nio.file.Files;
import java.nio.file.Path;

/** Test-only bridge: production AST evaluator against extracted source VM rows. */
public final class KineticUniformCheck {
    public static void main(String[] args) throws Exception {
        var profile = JsonParser.parseString(Files.readString(Path.of(args[0]))).getAsJsonObject();
        var checks = JsonParser.parseString(Files.readString(Path.of(args[1]))).getAsJsonArray();
        float maximum = 0;
        int count = 0;
        for (var value : checks) {
            var check = value.getAsJsonObject();
            int variant = check.get("variant").getAsInt();
            float clock = (float) (check.get("seconds").getAsDouble() % 28800);
            var expressions = profile.getAsJsonArray("variants").get(variant).getAsJsonObject()
                    .getAsJsonArray("uniform_expressions");
            var expected = check.getAsJsonArray("expected");
            for (int row = 0; row < 3; row++) {
                var expression = expressions.get(row).getAsJsonObject();
                NativeParticleUniforms.validate(expression);
                var actual = NativeParticleUniforms.evaluate(expression, clock);
                for (int lane = 0; lane < 4; lane++) {
                    float error = Math.abs(actual[lane] - expected.get(row).getAsJsonArray().get(lane).getAsFloat());
                    maximum = Math.max(maximum, error);
                    if (error > 0.001f) throw new AssertionError("variant=" + variant + " clock=" + clock
                            + " row=" + row + " lane=" + lane + " error=" + error);
                    count++;
                }
            }
        }
        System.out.println("PASS kinetic production AST evaluator: checks=" + count + " max_error=" + maximum);
    }
}
