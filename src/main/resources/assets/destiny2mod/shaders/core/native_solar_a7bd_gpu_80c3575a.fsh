#version 330
// Explicit MC optional visibility adapter, not a native texture.
vec4 NativeMcDisabledVisibility2D(vec2 uv){return vec4(0,0,0,1);}
vec4 NativeMcDisabledVisibility3D(vec3 uv){return vec4(0);}
uniform vec4 P_cb8[8];
uniform vec4 P_cb12[13];
uniform vec4 P_cb13[2];
uniform vec4 P_cb0[106];
uniform sampler2D P_t0_s2_s;
float sourceSat(float v){return clamp(v,0.0,1.0);}
vec2 sourceSat(vec2 v){return clamp(v,0.0,1.0);}
vec3 sourceSat(vec3 v){return clamp(v,0.0,1.0);}
vec4 sourceSat(vec4 v){return clamp(v,0.0,1.0);}
float sourceCmp(bool v){return v?-1.0:0.0;}
vec2 sourceCmp(bvec2 v){return mix(vec2(0.0),vec2(-1.0),v);}
vec3 sourceCmp(bvec3 v){return mix(vec3(0.0),vec3(-1.0),v);}
vec4 sourceCmp(bvec4 v){return mix(vec4(0.0),vec4(-1.0),v);}

void d2NativePixel(vec4 v0,vec4 v1,vec4 v2,vec2 v3,vec4 v4,uint v5,out vec4 o0){

  vec4 r0,r1;
  uvec4 bitmask, uiDest;
  vec4 fDest;

  r0.xy = texture(P_t0_s2_s,v0.xy).xw;
  r0.xy = log2(r0.xy);
  r0.xy = vec2(2.20000005,2.20000005) * r0.xy;
  r0.xy = exp2(r0.xy);
  r0.x = -2.51188652e-007 + r0.x;
  r0.y = sourceSat(P_cb0[105].x * r0.y);
  r0.x = 1.00000024 * r0.x;
  r0.x = max(0.0, r0.x);
  r0.z = r0.x * r0.y;
  r0.y = sourceSat(v0.z * r0.y);
  r0.z = sourceCmp(r0.z<9.99999997e-007);
  if (r0.z != 0) discard;
  r0.z = dot(-v2.xyz, -v2.xyz);
  r0.z = sqrt(r0.z);
  r0.z = 0.015625 * r0.z;
  r0.z = min(1.0, r0.z);
  r1.z = sqrt(r0.z);
  r1.xy = P_cb12[12].zw * v4.xy;
  r0.z = NativeMcDisabledVisibility3D(r1.xyz).x;
  r0.w = NativeMcDisabledVisibility2D(r1.xy).w;
  r0.w = -1 + r0.w;
  r0.z = r0.z * r0.w + 1;
  r0.y = r0.y * r0.z;
  r1.x = 1;
  r1.yz = v3.yy;
  r0.xz = r1.xy * r0.xx;
  r1.w = P_cb13[1].w;
  r0.xz = r1.zw * r0.xz;
  r0.xz = P_cb13[1].wx * r0.xz;
  r0.x = P_cb13[1].x * r0.x;
  r0.zw = P_cb8[7].yz * r0.zz;
  r1.yz = vec2(0.287440985,0.0742139965) * r0.zw;
  r1.x = P_cb8[7].x * r0.x;
  o0.xyz = r1.xyz * r0.yyy;
  o0.w = 0;
  return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD1;
in vec4 Native_TEXCOORD2;
in vec2 Native_TEXCOORD3;
vec4 o0;
layout(location=0) out vec4 Native_SV_TARGET0;
void main(){d2NativePixel(Native_TEXCOORD0,Native_TEXCOORD1,Native_TEXCOORD2,Native_TEXCOORD3,gl_FragCoord,(gl_FrontFacing?1u:0u),o0);Native_SV_TARGET0=o0;}
