#version 150
// Original 80A9F4C8 / 80A9F4C6. Node88's t0 is the original 1x1 white
// bitmap80A9F496, so only t1 (80A9F57D) needs a physical sampler here.
uniform sampler2D Sampler0;
uniform vec4 MaskRange;
uniform float MaskAlphaFloor;
in vec2 uv;
in vec4 tint;
out vec4 fragColor;
void main(){
    vec4 mask=texture(Sampler0,uv);
    vec2 r=clamp((mask.aa-MaskRange.xz)/(MaskRange.yw-MaskRange.xz),0.0,1.0);
    r=r*r*(vec2(3.0)-2.0*r);
    float alpha=mask.a<=MaskRange.y?r.x:1.0-r.y;
    vec3 rgb=mask.rgb*max(MaskAlphaFloor,alpha);
    fragColor=vec4(rgb*tint.rgb*tint.a,alpha*tint.a);
}
