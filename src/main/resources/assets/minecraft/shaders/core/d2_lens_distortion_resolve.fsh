#version 150
// Native screen_area_global_lut3d_distort: subtract negative field channels,
// scale by the viewport adapter, then sample scene color. HDR LUT is host-owned.
uniform sampler2D Sampler0;
uniform sampler2D Sampler1;
uniform vec2 ResolveScale;
in vec2 texCoord;
out vec4 fragColor;
void main(){
    vec4 field=texture(Sampler1,texCoord);
    fragColor=texture(Sampler0,clamp(texCoord+(field.xy-field.zw)*ResolveScale,vec2(0.0),vec2(1.0)));
}
