package com.atlanticpho.destiny2mod.client.render;

/** Current native actor getter 59. MC supplies its actual world view direction;
 * this does not infer the original live parent-handle or actor aim overrides. */
public final class NativeActorMaterialInputs {
    public static final class Profile {}
    /** Inverse of the existing model importer [source.y,source.z,-source.x].
     * Unit world directions have no model scale and are never hand-mirrored. */
    public static float[] fromMinecraft(double x,double y,double z) {
        return fromSource((float)-z,(float)x,(float)y);
    }
    public static float[] fromSource(float x,float y,float z) {
        if(!Float.isFinite(x)||!Float.isFinite(y)||!Float.isFinite(z))throw new IllegalArgumentException("Actor direction");
        // 22EFF0 explicitly masks Z before its horizontal length. Preserve the
        // two angle lanes; splatting would lose pitch and fabricate Z/W values.
        float horizontal=(float)Math.sqrt(x*x+y*y);
        return new float[]{(float)Math.atan2(y,x),(float)Math.atan2(-z,horizontal),0,0};
    }
    private NativeActorMaterialInputs() {}
}
