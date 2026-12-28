package com.atlanticpho.destiny2mod.client.render;

/**
 * Unregistered source translation of current-build 52D190 state selection.
 * Descriptor bytes are retained separately by close_solar_render_states.py.
 * This class creates no graphics objects and supplies no pass defaults.
 */
public final class NativeSolarRenderStates {
    private NativeSolarRenderStates() {}

    public record Indices(int blend, int depthStencil, int rasterizer, int depthBias) {}

    /** Material selection precedes the explicit pass override, independently per byte. */
    public static Indices resolve(int passDefaults, int materialSelectors, int passOverride) {
        int selected = replaceSelectedBytes(passDefaults, materialSelectors);
        selected = replaceSelectedBytes(selected, passOverride) & 0x7f7f7f7f;
        return new Indices(selected & 0x7f, (selected >>> 8) & 0x7f,
                (selected >>> 16) & 0x7f, (selected >>> 24) & 0x7f);
    }

    private static int replaceSelectedBytes(int previous, int selector) {
        int mask = ((selector >>> 7) & 0x01010101) * 0xff;
        return previous ^ ((previous ^ selector) & mask);
    }
}
