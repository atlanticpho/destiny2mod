#version 150
// Native build 86657 PS 815282A3; SHA256 6032d44d5a77e04119a9c7adc9d989244ca5c67a603aa0dd2d03cb9d3c4887f3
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
  r0.xyzw = texture(NativeMask, v0.xy).xyzw;
  r0.xyzw = log2(r0.xyzw);
  r0.xyzw = vec4(2.20000005,2.20000005,2.20000005,2.20000005) * r0.xyzw;
  r0.xyzw = exp2(r0.xyzw);
  r0.xyz = vec3(-2.51188652e-007,-2.51188652e-007,-2.51188652e-007) + r0.xyz;
  r0.w = sat(v0.z * r0.w);
  r0.xyz = vec3(1.00000024,1.00000024,1.00000024) * r0.xyz;
  r0.xyz = max(vec3(0,0,0), r0.xyz);
  r0.xyz = v3.xyz * r0.xyz;
  r0.xyz = vec3(ScalarControl) * r0.xyz;
  r0.xyz = CB13.www * r0.xyz;
  r0.xyz = CB13.zzz * r0.xyz;
  fragColor.xyz = r0.xyz * r0.www;
  fragColor.w = 0;
}
