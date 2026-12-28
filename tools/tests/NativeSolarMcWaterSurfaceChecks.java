package com.atlanticpho.destiny2mod.client.render;

import net.minecraft.world.phys.Vec3;

/** Current original-water reader/actual-MC-coordinate checks; no world or GL. */
public final class NativeSolarMcWaterSurfaceChecks {
    public static void main(String[] args) {
        equal(NativeSolarMcWaterSurfaceGeometry.sectionWorld(-1, 15.25f), -.75, "negative section origin");
        equal(NativeSolarMcWaterSurfaceGeometry.sectionWorld(-17, 15.25f), -16.75, "previous negative section");
        equal(NativeSolarMcWaterSurfaceGeometry.sectionWorld(32, .25f), 32.25, "positive section origin");
        var a = new Vec3(0, .8, 0); var b = new Vec3(0, .7, 1); var c = new Vec3(1, .9, 1);
        require(NativeSolarMcWaterSurfaceGeometry.upward(a, b, c), "actual uneven upper quad");
        require(!NativeSolarMcWaterSurfaceGeometry.upward(a, c, b), "reverse upper face excluded");
        require(!NativeSolarMcWaterSurfaceGeometry.upward(new Vec3(0, 0, 0), new Vec3(0, 1, 0), new Vec3(0, 1, 1)), "side normal is not a top selector");
        float[] mapping = {30, 50, .05f, .05f};
        float[] uv = NativeSolarMcWaterSurfaceReceiver.originalUv(mapping, 20, 35, false);
        equal(uv[0], .75, "original source XY swapped U"); equal(uv[1], .5, "original source V");
        float[] framebuffer = NativeSolarMcWaterSurfaceReceiver.originalUv(mapping, 25, 35, true);
        equal(framebuffer[0], .75, "framebuffer U unchanged"); equal(framebuffer[1], .75, "only framebuffer V flipped");
        var neutral = NativeSolarMcWaterSurfaceReceiver.originalSlopeNormal(.5f, .5f);
        equal(neutral[0], 0, "neutral X"); equal(neutral[1], 0, "neutral Y"); equal(neutral[2], 1, "neutral source up");
        var tangent = NativeSolarMcWaterSurfaceReceiver.originalSlopeNormal(1, .5f);
        equal(tangent[0], 0, "selected source tangent not X"); equal(tangent[1], Math.sqrt(.5), "selected source tangent +Y");
        var bitangent = NativeSolarMcWaterSurfaceReceiver.originalSlopeNormal(.5f, 0);
        equal(bitangent[0], -Math.sqrt(.5), "selected source bitangent +X with signed value"); equal(bitangent[1], 0, "bitangent not Y");
        System.out.println("Native MC water surface: section/winding/source-reader checks passed; no world, shader or pixel acceptance");
    }

    private static void equal(double actual, double expected, String message) {
        require(Math.abs(actual - expected) < 1e-6, message + ": " + actual + " != " + expected);
    }
    private static void require(boolean condition, String message) { if (!condition) throw new AssertionError(message); }
}
