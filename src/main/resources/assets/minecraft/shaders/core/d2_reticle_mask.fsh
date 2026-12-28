#version 150
// Source PS bytecode SHA256:
// 69793bb69221899ccd558bfc14d6174bdac9b4ad44886fe3784eb815e1456bba
// Explicit MC adapter: unoccluded screen-space layer, exposure=1, HDR disabled.
uniform sampler2D Sampler0;
uniform sampler2D Sampler1;
uniform vec3 RedTint;
uniform vec3 GreenTint;
uniform vec3 BlueTint;
uniform vec3 AlphaWeights;
uniform vec4 Control;
uniform vec4 Parameters; // opacity, gain, source sRGB flag, exposure
uniform float AffineMode;
uniform vec4 Affine; // red bias/scale, blue alpha bias/scale
uniform vec4 LayerColor;
uniform vec3 FlowTint;
uniform vec3 FlowInfo; // sRGB, source wrap U, source wrap V
uniform vec4 FlowCb7,FlowCb8,FlowCb9,FlowCb10,FlowCb11,FlowCb12,FlowCb13,FlowCb14,FlowCb15,FlowCb16;
in vec2 texCoord;
out vec4 fragColor;
vec3 readMask(ivec2 p, ivec2 size) {
    vec3 c = texelFetch(Sampler0, clamp(p, ivec2(0), size-ivec2(1)), 0).rgb;
    if (Parameters.z > 0.5)
        c = mix(c/12.92, pow((c+0.055)/1.055,vec3(2.4)), greaterThan(c,vec3(0.04045)));
    return c;
}
vec3 flowTexel(ivec2 p,ivec2 size){
    ivec2 address=ivec2(mix(vec2(clamp(p,ivec2(0),size-ivec2(1))),mod(vec2(p),vec2(size)),FlowInfo.yz));
    vec3 c=texelFetch(Sampler1,address,0).rgb;
    if(FlowInfo.x>0.5)c=mix(c/12.92,pow((c+0.055)/1.055,vec3(2.4)),greaterThan(c,vec3(0.04045)));
    return c;
}
vec3 flowSample(vec2 uv){
    ivec2 size=textureSize(Sampler1,0);vec2 p=uv*vec2(size)-.5;ivec2 b=ivec2(floor(p));vec2 f=fract(p);
    return mix(mix(flowTexel(b,size),flowTexel(b+ivec2(1,0),size),f.x),mix(flowTexel(b+ivec2(0,1),size),flowTexel(b+ivec2(1,1),size),f.x),f.y);
}
void main() {
    // Decode sRGB before filtering, as an sRGB SRV does. Do not mutate or
    // duplicate a shared PNG just because a material has a different tint.
    ivec2 size = textureSize(Sampler0,0);
    vec2 p = texCoord*vec2(size)-0.5;
    ivec2 base = ivec2(floor(p)); vec2 f = fract(p);
    vec3 mask = mix(mix(readMask(base,size),readMask(base+ivec2(1,0),size),f.x),
                    mix(readMask(base+ivec2(0,1),size),readMask(base+ivec2(1,1),size),f.x),f.y);
    float coverage = mask.b*Control.a;
    vec3 color = RedTint*mask.r + GreenTint*mask.g;
    if (AffineMode>2.5) {
        coverage=dot(mask,AlphaWeights)*Control.a;
        color+=BlueTint*mask.b;
    } else if (AffineMode>0.5) {
        coverage=clamp(Affine.z+Affine.w*clamp(mask.b,0.0,1.0),0.0,1.0)*Control.a;
        if (coverage<0.000001) discard;
        color=vec3(Affine.x+Affine.y*mask.r)+RedTint+GreenTint*clamp(mask.g,0.0,1.0);
        if(AffineMode>1.5){
            // PS 6d4f23b3: three independent source TFX affine UV transforms.
            float r=flowSample(vec2(dot(FlowCb8.xy,texCoord)+FlowCb8.z,dot(FlowCb9.xy,texCoord)+FlowCb9.z)).r;
            float g=flowSample(vec2(dot(FlowCb11.xy,texCoord)+FlowCb11.z,dot(FlowCb12.xy,texCoord)+FlowCb12.z)).g;
            float b=flowSample(vec2(dot(FlowCb14.xy,texCoord)+FlowCb14.z,dot(FlowCb15.xy,texCoord)+FlowCb15.z)).b;
            float flow=(FlowCb10.x+FlowCb10.y*r)+(FlowCb13.x+FlowCb13.y*g)+(FlowCb16.x+FlowCb16.y*b);
            color+=FlowTint*FlowCb7.x*flow;
        }
    }
    vec3 rgb = color*Control.rgb*Parameters.y*Parameters.w*coverage;
    fragColor = vec4(rgb*LayerColor.rgb*LayerColor.a,
                     coverage*clamp(Parameters.x,0.0,1.0)*LayerColor.a);
}
