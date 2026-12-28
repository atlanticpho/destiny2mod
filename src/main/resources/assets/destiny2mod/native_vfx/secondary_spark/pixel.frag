#version 430 core
// Generated from native DXBC; raw uint registers preserve integer/float bit aliasing.
uvec4 selectBits(uvec4 a,uvec4 b,bvec4 c) { return uvec4(c.x?b.x:a.x,c.y?b.y:a.y,c.z?b.z:a.z,c.w?b.w:a.w); }
uvec4 mask(bvec4 v) { return selectBits(uvec4(0),uvec4(0xffffffffu),v); }
float uintEven(uint v) { int e=findMSB(v); if(e<=23) return float(v); uint shift=uint(e-23); uint m=v>>shift; uint tail=v&((1u<<shift)-1u); uint midpoint=1u<<(shift-1u); if(tail>midpoint || (tail==midpoint && (m&1u)!=0u)) ++m; return uintBitsToFloat((uint(e+126)<<23)+m); }
vec4 uintToFloatEven(uvec4 v) { return vec4(uintEven(v.x),uintEven(v.y),uintEven(v.z),uintEven(v.w)); }
layout(std430,binding=0) readonly buffer InputParticles { vec4 particleIn[]; };
uniform vec4 ps_cb13[2];
uniform sampler2D t0;
in vec4 NativeV0;
in vec4 NativeV1;
in vec4 NativeV2;
in vec4 NativeV3;
out vec4 NativeTarget;
void main() {
uvec4 v0=floatBitsToUint(NativeV0);
uvec4 v1=floatBitsToUint(NativeV1);
uvec4 v2=floatBitsToUint(NativeV2);
uvec4 v3=floatBitsToUint(NativeV3);
uvec4 o0;
uvec4 r0;
  precise vec4 f1 = texture(t0,(uintBitsToFloat(v0.xyxx)).xy).xyzw;
  uvec4 z1 = floatBitsToUint(f1);
  r0.xyzw = z1.xyzw;
  precise vec4 f2 = log2(uintBitsToFloat(r0.xyzw));
  uvec4 z2 = floatBitsToUint(f2);
  r0.xyzw = z2.xyzw;
  precise vec4 f3 = (uintBitsToFloat(r0.xyzw) * uintBitsToFloat(uvec4(0x400ccccdu,0x400ccccdu,0x400ccccdu,0x400ccccdu)));
  uvec4 z3 = floatBitsToUint(f3);
  r0.xyzw = z3.xyzw;
  precise vec4 f4 = exp2(uintBitsToFloat(r0.xyzw));
  uvec4 z4 = floatBitsToUint(f4);
  r0.xyzw = z4.xyzw;
  precise vec4 f5 = (uintBitsToFloat(r0.xyzx) + uintBitsToFloat(uvec4(0xb486db1bu,0xb486db1bu,0xb486db1bu,0x00000000u)));
  uvec4 z5 = floatBitsToUint(f5);
  r0.xyz = z5.xyz;
  precise vec4 f6 = clamp((uintBitsToFloat(r0.wwww) * uintBitsToFloat(v0.zzzz)),0.0,1.0);
  uvec4 z6 = floatBitsToUint(f6);
  r0.w = z6.w;
  precise vec4 f7 = (uintBitsToFloat(r0.xyzx) * uintBitsToFloat(uvec4(0x3f800002u,0x3f800002u,0x3f800002u,0x00000000u)));
  uvec4 z7 = floatBitsToUint(f7);
  r0.xyz = z7.xyz;
  precise vec4 f8 = max(uintBitsToFloat(r0.xyzx),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));
  uvec4 z8 = floatBitsToUint(f8);
  r0.xyz = z8.xyz;
  precise vec4 f9 = (uintBitsToFloat(r0.xyzx) * uintBitsToFloat(v3.xyzx));
  uvec4 z9 = floatBitsToUint(f9);
  r0.xyz = z9.xyz;
  precise vec4 f10 = (uintBitsToFloat(r0.xyzx) * uintBitsToFloat(v1.wwww));
  uvec4 z10 = floatBitsToUint(f10);
  r0.xyz = z10.xyz;
  precise vec4 f11 = (uintBitsToFloat(r0.xyzx) * uintBitsToFloat(floatBitsToUint(ps_cb13[1]).wwww));
  uvec4 z11 = floatBitsToUint(f11);
  r0.xyz = z11.xyz;
  precise vec4 f12 = (uintBitsToFloat(r0.xyzx) * uintBitsToFloat(floatBitsToUint(ps_cb13[1]).zzzz));
  uvec4 z12 = floatBitsToUint(f12);
  r0.xyz = z12.xyz;
  precise vec4 f13 = (uintBitsToFloat(r0.wwww) * uintBitsToFloat(r0.xyzx));
  uvec4 z13 = floatBitsToUint(f13);
  o0.xyz = z13.xyz;
  uvec4 z14 = uvec4(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));
  o0.w = z14.w;
NativeTarget=uintBitsToFloat(o0);
}
