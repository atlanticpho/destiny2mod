package com.atlanticpho.destiny2mod.client.render;

/** Explicit MC presentation policy, separate from the retained source data.
 * C32709 is selected by C394DC Work8 and writes premultiplied colour/alpha.
 * The source baseline's dark overlapping sprites dominate the narrow MC fire
 * line in captured frames. Keep
 * source births, shape, lifetime, colour and curves; reduce only this smoke's
 * optical coverage. This weight is a MOD design choice, not a native value. */
final class NativeThermiteParticlePresentation {
    static final float MC_SMOKE_COVERAGE=.25f;
    static float[] grade(String material) {return null;}
    static String adapt(String wrapper,String material,String stage) {
        if(!material.equals("80C32709")||!stage.equals("Pixel"))return wrapper;
        String output="Native_SV_TARGET0.xyzw=o0.xyzw;";
        if(!wrapper.contains(output))throw new IllegalArgumentException("Selected smoke output contract changed");
        return wrapper.replace(output,output+"Native_SV_TARGET0*="+MC_SMOKE_COVERAGE+";");
    }
    private NativeThermiteParticlePresentation(){}
}
