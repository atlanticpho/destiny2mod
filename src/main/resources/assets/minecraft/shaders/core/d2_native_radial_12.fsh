#version 150
// D2 build 86657: material 80B35DDD, PS 80B35DD8.
// DXBC SHA256 2a2fedb22956b426261081c0a611df27bdb6dc200afe27c4f018e3098dfde197
// Arithmetic is translated verbatim. D3D top-left UV is flipped only at the GL sampler.
uniform sampler2D Scene;
uniform vec4 CB1;
uniform vec4 CB2;
uniform vec4 CB3;
uniform vec4 CB4;
uniform vec4 CB5;
uniform vec4 CB6;
uniform vec4 CB7;
uniform vec4 CB9;
uniform vec4 CB10;
out vec4 fragColor;
vec4 scene(vec2 uv) { return texture(Scene, vec2(uv.x, 1.0 - uv.y)); }
void main() {
  vec4 v0 = vec4(gl_FragCoord.x, 1.0 / CB10.w - gl_FragCoord.y, 0.0, 1.0);
  vec4 r0, r1, r2, r3, r4;
  r0.z = 2;
  r1.z = 0.5;
  r1.xy = CB10.zw * v0.xy;
  r2.xyz = vec3(1,1,1) + -r1.xyz;
  r3.xy = -r1.xy * CB3.zz + CB3.xy;
  r0.xy = vec2(1,1) / r3.xy;
  r2.xyz = r2.xyz * r0.xyz;
  r0.xyz = -r1.xyz * r0.xyz;
  r0.xyz = max(r2.xyz, r0.xyz);
  r0.xy = min(r0.xx, r0.yz);
  r0.x = min(r0.x, r0.y);
  r0.xy = r0.xx * r3.xy;
  r0.xy = CB1.xx * r0.xy;
  r0.z = dot(r0.xy, r0.xy);
  r0.xy = CB4.xx * r0.xy;
  r0.z = sqrt(r0.z);
  r0.w = 9.99999997e-007 + r0.z;
  r0.z = min(CB2.x, r0.z);
  r0.xy = r0.xy / r0.ww;
  r0.xy = r0.xy * r0.zz;
  r0.zw = v0.xy * CB10.zw + r0.xy;
  r2.xyzw = scene(r0.zw).xyzw;
  r2.xyzw = CB5.yyyy * r2.xyzw;
  r3.xyzw = scene(r1.xy).xyzw;
  r2.xyzw = CB5.xxxx * r3.xyzw + r2.xyzw;
  r0.zw = r0.xy * vec2(2,2) + r1.xy;
  r3.xyzw = scene(r0.zw).xyzw;
  r2.xyzw = CB5.zzzz * r3.xyzw + r2.xyzw;
  r3.xyzw = r0.xyxy * vec4(3,3,4,4) + r1.xyxy;
  r4.xyzw = scene(r3.xy).xyzw;
  r3.xyzw = scene(r3.zw).xyzw;
  r2.xyzw = CB5.wwww * r4.xyzw + r2.xyzw;
  r2.xyzw = CB6.xxxx * r3.xyzw + r2.xyzw;
  r3.xyzw = r0.xyxy * vec4(5,5,6,6) + r1.xyxy;
  r4.xyzw = scene(r3.xy).xyzw;
  r3.xyzw = scene(r3.zw).xyzw;
  r2.xyzw = CB6.yyyy * r4.xyzw + r2.xyzw;
  r2.xyzw = CB6.zzzz * r3.xyzw + r2.xyzw;
  r3.xyzw = r0.xyxy * vec4(7,7,8,8) + r1.xyxy;
  r4.xyzw = scene(r3.xy).xyzw;
  r3.xyzw = scene(r3.zw).xyzw;
  r2.xyzw = CB6.wwww * r4.xyzw + r2.xyzw;
  r2.xyzw = CB7.xxxx * r3.xyzw + r2.xyzw;
  r3.xyzw = r0.xyxy * vec4(9,9,10,10) + r1.xyxy;
  r0.xy = r0.xy * vec2(11,11) + r1.xy;
  r0.xyzw = scene(r0.xy).xyzw;
  r1.xyzw = scene(r3.xy).xyzw;
  r3.xyzw = scene(r3.zw).xyzw;
  r1.xyzw = CB7.yyyy * r1.xyzw + r2.xyzw;
  r1.xyzw = CB7.zzzz * r3.xyzw + r1.xyzw;
  r0.xyzw = CB7.wwww * r0.xyzw + r1.xyzw;
  fragColor = CB9.xxxx * r0.xyzw;
}
