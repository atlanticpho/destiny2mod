// Complete source three-texture PS arithmetic under explicit MC scene inputs:
// exposure = atmosphere = 1, volume = 0. MC depth/fog remains the enclosing pass.
// Inputs are original mip-chain samples decoded from sRGB before filtering.
vec4 sourceDivinityCooldown(vec2 uv){
    vec4 value=sourceLinearMip(Sampler2,uv*Cb12.xy+Cb12.zw,FlowLod2,FlowWrap2)*Cb13.x+Cb13.y;
    float noise=sourceLinearMip(Sampler3,uv*Cb14.xy+Cb14.zw,FlowLod3,FlowWrap3).x*Cb15.x+Cb15.y;
    value*=noise;
    value*=(sourceLinearMip(Sampler1,uv*Cb10.xy+Cb10.zw,FlowLod1,FlowWrap1)*Cb11.x+Cb11.y)*Cb9;
    value.rgb*=Cb16.x;
    return vec4(value.rgb*value.a,value.a*clamp(Cb3.x,0.0,1.0));
}
