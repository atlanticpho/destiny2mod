package com.atlanticpho.destiny2mod.client.render;

/** MC compile-input lowering of the proved zero-w C3A83E position path,
 * limited to the exact original C3421A/C34220 Vertex wrappers and ABI.
 * The complete original d2SourceVertex still executes, retaining all original
 * varyings. The runtime v0.w==0 guard only overwrites its selected bone0 o5;
 * every nonzero/NaN w retains the complete original position result.
 * Original resources/inputs and the existing GL Y/Z transport are unchanged.
 * This is not native palette recovery or an assertion about an OOB root cause.
 * Current model/palette validation remains independently in HeldSource. */
final class NativeHammerOfSolBoneZeroPosition {
    private static final String CALL="d2SourceVertex(v0,v1,v2,v3,v4,o0,o1,o2,o3,o4,o5);";
    // Literal source nativeValue58..76 selected-bone0 position dataflow.
    // Keep the source fma, add, dot4, mul, fma, fma, add order. Do not replace
    // dot with a new hand-associated scalar sum or fuse the final add.
    static final String LOWERING="""

/* MC_SELECTED_C34226_ZERO_W_POSITION_LOWERING; original varyings retained. */
if(v0.w==0.0){
if(C_cb0[3].x<uintBitsToFloat(0x358637bdu)){
    o5=uintBitsToFloat(uvec4(0x00000000u));
}else{
    vec4 mcHosBone0R4=C_cb1[8];
    vec4 mcHosBone0R5=C_cb1[9];
    vec4 mcHosBone0R6=C_cb1[10];
    vec3 mcHosBone0R3=vec3(C_cb1[8].w,C_cb1[9].w,C_cb1[10].w);
    vec4 mcHosBone0R0;
    mcHosBone0R0.xyz=fma((v0).xyzx,(C_cb1[5]).wwww,(C_cb1[5]).xyzx).xyz;
    vec3 mcHosBone0R1=mcHosBone0R3+C_cb12[15].xyz;
    mcHosBone0R4.w=mcHosBone0R1.x;
    mcHosBone0R0.w=uintBitsToFloat(0x3f800000u);
    vec3 mcHosBone0R2;
    mcHosBone0R2.x=dot(mcHosBone0R4,mcHosBone0R0);
    mcHosBone0R5.w=mcHosBone0R1.y;
    mcHosBone0R2.y=dot(mcHosBone0R5,mcHosBone0R0);
    mcHosBone0R6.w=mcHosBone0R1.z;
    mcHosBone0R2.z=dot(mcHosBone0R6,mcHosBone0R0);
    mcHosBone0R0=mcHosBone0R2.yyyy*C_cb12[1];
    mcHosBone0R0=fma(C_cb12[0],mcHosBone0R2.xxxx,mcHosBone0R0);
    mcHosBone0R0=fma(C_cb12[2],mcHosBone0R2.zzzz,mcHosBone0R0);
    o5=mcHosBone0R0+C_cb12[14];
}
}
""";

    private NativeHammerOfSolBoneZeroPosition(){}

    static String adapt(String wrapper,String material,String stage){
        if(!"Vertex".equals(stage)||!("80C3421A".equals(material)||"80C34220".equals(material)))return wrapper;
        return wrapper.replace(CALL,CALL+LOWERING);
    }
}
