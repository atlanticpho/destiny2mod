#version 150
// Native build 86657 PS 80BFDAB4; SHA256 1d0562f898dcaa090adfb00f305eb733152a3dd3864a59429da5d0662fdc1c98
// BC4 is uploaded as GL_COMPRESSED_RED_RGTC1: sampled channels are (R,0,0,1).
uniform sampler2D NativeMask;
uniform vec4 CB13;
uniform vec4 Control;
uniform float ScalarControl;
uniform float Opacity;
in vec2 texCoord;
out vec4 fragColor;
float sat(float x) { return clamp(x,0.0,1.0); }
void main() {
  vec4 v0=vec4(texCoord,Opacity,1.0);
  vec4 v3=Control;
  vec4 r0, r1;
  r0.xy = CB13.ww;
  r0.z = 1;
  r0.xyz = v3.yyy * r0.xyz;
  r0.xyz = CB13.zzw * r0.xyz;
  r0.w = texture(NativeMask, v0.xy).x;
  r0.w = log2(r0.w);
  r0.w = 2.20000005 * r0.w;
  r0.w = exp2(r0.w);
  r1.x = sat(v0.z * r0.w);
  r1.y = CB13.z;
  r0.xyz = r1.xxy * r0.xyz;
  r1.zw = vec2(0.0669009984,0.467738986);
  fragColor.xyz = r0.xyz * r1.zwx;
  fragColor.w = 0;
}
