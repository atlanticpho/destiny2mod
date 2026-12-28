package com.atlanticpho.destiny2mod.client.render;

/** MC surface shading transport for the owned A64E vertex entry. The pinned
 * d2SourceVertex body, its flat-normal extrusion and the entire PS remain
 * unchanged. Only this separate 80-byte pipeline consumes the fifth vector. */
final class NativeSongOfFlameSurfaceVertexAdapter {
    static final String ATTRIBUTE="MC_SHADING_NORMAL";
    static final String POLICY="MC_SONG_UV_METRIC_CONNECTED_FAN_SHADING_80";
    private static final String WRAPPER_SHA="46cff2e5740babaaf6fb734e8ef323ae9ac9b772fb7da7665bf10eae64159338";
    private static final String OUTPUT="Native_TEXCOORD0.xyzw=o0.xyzw;";
    private NativeSongOfFlameSurfaceVertexAdapter(){}

    static String adapt(String wrapper,NativeSolarMaterialGl.StageText source){
        var abi=source.originalAbi();var buffers=abi.getAsJsonObject("cbuffers");
        if(!"80A5A64E".equals(source.material())||!"Vertex".equals(source.stage())
                ||!"d2SourceVertex".equals(abi.get("function").getAsString())
                ||buffers.get("C_cb0").getAsInt()!=4||buffers.get("C_cb1").getAsInt()!=7||buffers.get("C_cb12").getAsInt()!=15
                ||!abi.getAsJsonObject("resources").entrySet().isEmpty())
            throw new IllegalArgumentException("Original A64E surface vertex contract changed");
        int main=wrapper.lastIndexOf("void main()");
        if(main<0||wrapper.indexOf(OUTPUT)<main||wrapper.indexOf(OUTPUT)!=wrapper.lastIndexOf(OUTPUT)
                ||!wrapper.contains("gl_Position=vec4(o6.x,o6.y,2.0*o6.z-o6.w,o6.w);")
                ||wrapper.contains("Attribute_"+ATTRIBUTE))
            throw new IllegalArgumentException("Original A64E entry transport changed");
        String declarations="/* "+POLICY+" */\nin vec4 Attribute_"+ATTRIBUTE+";\n";
        String shading="vec3 mcSongN=Attribute_"+ATTRIBUTE+".xyz;"
                +"vec3 mcSongWorld=fma(C_cb1[2].xyz,vec3(mcSongN.z),"
                +"fma(C_cb1[0].xyz,vec3(mcSongN.x),C_cb1[1].xyz*mcSongN.y));"
                +"Native_TEXCOORD0.xyzw=vec4(mcSongWorld*inversesqrt(max(dot(mcSongWorld,mcSongWorld),1e-30)),o0.w);";
        return (wrapper.substring(0,main)+declarations+wrapper.substring(main)).replace(OUTPUT,shading);
    }
}
