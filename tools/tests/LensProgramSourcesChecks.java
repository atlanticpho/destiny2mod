package com.atlanticpho.destiny2mod.client.render;

import com.mojang.blaze3d.preprocessor.GlslPreprocessor;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.Optional;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceProvider;

/** Verify every GLSL string including #line, chunk boundaries and custom overrides. */
public final class LensProgramSourcesChecks {
    private static GlslPreprocessor preprocessor(Path assets) {
        return new GlslPreprocessor() {
            private final HashSet<String> imports = new HashSet<>();
            @Override public String applyImport(boolean local, String file) {
                if (local) throw new AssertionError("Unexpected local import " + file);
                if (!imports.add(file)) return null;
                try {
                    return Files.readString(assets.resolve("minecraft/shaders/include").resolve(file));
                } catch (java.io.IOException error) {
                    throw new AssertionError(file, error);
                }
            }
        };
    }

    public static void main(String[] args) throws Exception {
        Path assets = Path.of(args[0]);
        String[] pack = {"mod/destiny2mod"};
        ResourceProvider provider = id -> {
            Path file = assets.resolve(id.getNamespace()).resolve(id.getPath());
            if (!Files.exists(file)) return Optional.empty();
            return Optional.of(new Resource(null, () -> Files.newInputStream(file)) {
                @Override public String sourcePackId() { return pack[0]; }
            });
        };
        var programs = NativeLensRenderer.forwardPrograms(provider);
        try (var batch = new LensProgramSources(provider)) {
            for (var entry : programs.entrySet()) {
                String source = Files.readString(assets.resolve("minecraft/shaders/core/" + entry.getValue().getPath() + ".fsh"));
                var baseline = preprocessor(assets).process(source);
                var processor = preprocessor(assets);
                batch.select(entry.getKey(),entry.getValue());
                var actual = LensProgramSources.process(processor,source,() -> processor.process(source));
                if (!baseline.equals(actual)) throw new AssertionError("Source mismatch " + entry.getValue());
                for (boolean override : new boolean[]{false,true}) {
                    pack[0] = override ? "alternate" : "mod/destiny2mod";
                    batch.select(entry.getKey(),entry.getValue());
                    var marker = java.util.List.of("custom");
                    if (LensProgramSources.process(processor,override ? source : source+"\n",() -> marker) != marker)
                        throw new AssertionError("Overrode pack or unexpected wrapper");
                }
                pack[0] = "mod/destiny2mod";
            }
            if (batch.reused()!=programs.size()-1) throw new AssertionError("reuse count "+batch.reused());
            System.out.println("PASS programs="+programs.size()+" reused="+batch.reused());
        }
    }
}
