package com.atlanticpho.destiny2mod.client.render;

import com.mojang.blaze3d.preprocessor.GlslPreprocessor;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceProvider;

/**
 * One register event, one shader provider. Mojang expands imports and emits
 * line markers before the GL compiler interprets any defines. All generated
 * wrappers have exactly the same import, directory and line count.
 */
public final class LensProgramSources implements AutoCloseable {
    private static final ThreadLocal<LensProgramSources> ACTIVE = new ThreadLocal<>();
    private static final String PREFIX = "#version 150\n#define D2_CURRENT_FORWARD 1\n#define D2_CURRENT_VARIANT ";
    private static final String IMPORT = "\n#moj_import <destiny2_lens_core.glsl>\n";
    private final LensProgramSources parent;
    private final ResourceProvider provider;
    private final boolean coreBundled;
    private String expected;
    private Class<?> processor;
    private List<String> template;
    private String tail;
    private int reused;

    LensProgramSources(ResourceProvider provider) {
        this.provider = provider;
        coreBundled = bundled("shaders/include/destiny2_lens_core.glsl");
        parent = ACTIVE.get();
        ACTIVE.set(this);
    }

    void select(int variant, ResourceLocation program) {
        expected = null;
        if (!program.equals(ResourceLocation.withDefaultNamespace("d2_lens_current_" + variant))) return;
        String base = "shaders/core/" + program.getPath();
        if (coreBundled && bundled(base + ".json") && bundled(base + ".fsh"))
            expected = PREFIX + variant + IMPORT;
    }

    private boolean bundled(String path) {
        return provider.getResource(ResourceLocation.withDefaultNamespace(path))
            .filter(resource -> "mod/destiny2mod".equals(resource.sourcePackId())).isPresent();
    }

    public static List<String> process(GlslPreprocessor preprocessor, String source, Supplier<List<String>> expand) {
        var batch = ACTIVE.get();
        if (batch == null || !source.equals(batch.expected)) return expand.get();
        batch.expected = null;
        return batch.expand(preprocessor.getClass(), source, expand);
    }

    private List<String> expand(Class<?> type, String source, Supplier<List<String>> expand) {
        String header = source.substring(0,source.length() - IMPORT.length());
        if (template != null && type == processor) {
            var result = new ArrayList<>(template);
            result.set(0,header + tail);
            reused++;
            return result;
        }
        var result = expand.get();
        if (!result.isEmpty() && result.getFirst().startsWith(header + "\n")) {
            template = List.copyOf(result);
            tail = result.getFirst().substring(header.length());
            processor = type;
        }
        return result;
    }

    int reused() { return reused; }

    @Override public void close() {
        if (parent == null) ACTIVE.remove();
        else ACTIVE.set(parent);
    }
}
