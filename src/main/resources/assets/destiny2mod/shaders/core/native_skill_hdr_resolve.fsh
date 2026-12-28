#version 150
uniform sampler2D SourceHdr;
uniform float McExposure;
in vec2 texCoord;
out vec4 fragColor;
// MC color-range resolve, not the Destiny tone mapper. The original PS and
// accumulated alpha are untouched. Max-channel Reinhard preserves RGB ratios
// without clamping each high-HDR channel independently to white. No gamma/bloom.
void main(){
    vec4 source=texture(SourceHdr,texCoord);
    vec3 exposed=source.rgb*McExposure;
    float peak=max(max(max(exposed.r,exposed.g),exposed.b),0.0);
    fragColor=vec4(exposed/(1.0+peak),source.a);
}
