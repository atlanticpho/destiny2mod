package com.atlanticpho.destiny2mod.client.render;

/** Explicit MC coverage adapter for the selected explosion spark, after its
 * original GPU prepare. C32083 writes width into row3.z; C30521 VS consumes
 * that lane for ribbon width and its authored coverage response. Source birth,
 * speed, count, lifetime, colour and length curves remain unchanged. */
final class NativeSolarSparkPresentation {
    // User rejected the fourfold width adaptation; retain original source width.
    static final float MC_INCENDIARY_WIDTH=1f;
    static final float MC_FUSION_WIDTH=1f;
    static String adapt(String wrapper,String material,String stage) {
        if(!material.equals("80C30521")||!stage.equals("Vertex"))return wrapper;
        String call="d2SourceVertex(v0,v1,v2,v3,v4,v5,v6,v7,";
        if(wrapper.indexOf(call)<0||wrapper.indexOf(call)!=wrapper.lastIndexOf(call))throw new IllegalArgumentException("Actual spark VS entry changed");
        int header=wrapper.indexOf('\n')+1;
        return wrapper.substring(0,header)+"uniform float McSolarSparkWidth;\n"
                +wrapper.substring(header).replace(call,"v3.z*=McSolarSparkWidth;"+call);
    }
    static float width(NativeSolarMcParticleCollector.Source cast,String particle) {
        if(!particle.equals("80C32085"))return 1;
        if(cast instanceof NativeIncendiaryGrenadePresentation.Cast)return MC_INCENDIARY_WIDTH;
        if(cast instanceof NativeFusionGrenadePresentation.Cast)return MC_FUSION_WIDTH;
        return 1;
    }
    private NativeSolarSparkPresentation(){}
}
