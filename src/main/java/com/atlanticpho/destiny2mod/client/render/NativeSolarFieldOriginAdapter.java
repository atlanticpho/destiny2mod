package com.atlanticpho.destiny2mod.client.render;

/** Coordinate transport at the two authored category22 outputs. The retained
 * DXBC body still produces position*weight; an MC cast-local origin is added
 * only where that result enters the shared field framebuffer.
 */
final class NativeSolarFieldOriginAdapter {
    static String adapt(String wrapper,String stage,boolean fieldTransport) {
        if(!fieldTransport||!stage.equals("Pixel"))return wrapper;
        var output=java.util.regex.Pattern.compile("\\bNative_SV_TARGET0\\s*\\.\\s*xyzw\\s*=\\s*o0\\s*\\.\\s*xyzw\\s*;");
        var weight=java.util.regex.Pattern.compile("\\bNative_SV_TARGET1\\s*\\.\\s*xyzw\\s*=\\s*o1\\s*\\.\\s*xyzw\\s*;");
        if(!output.matcher(wrapper).find()||!weight.matcher(wrapper).find())
            throw new IllegalArgumentException("Original two-output particle field interface changed");
        int firstLine=wrapper.indexOf('\n')+1;
        if(firstLine<=0)throw new IllegalArgumentException("Original GLSL version header missing");
        wrapper=wrapper.substring(0,firstLine)+"uniform vec3 SourceMcFieldOriginShift;\n"+wrapper.substring(firstLine);
        return output.matcher(wrapper).replaceAll("o0.xyz+=SourceMcFieldOriginShift*o1.w;$0");
    }
    private NativeSolarFieldOriginAdapter(){}
}
