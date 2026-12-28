#version 330
// MC adaptation: optional screen/distance occlusion disabled explicitly.
// Values below are adapter provider values, never generated native textures.
vec4 NativeMcDisabledVisibility2D(vec2 uv){return vec4(0.0,0.0,0.0,1.0);}
vec4 NativeMcDisabledVisibility3D(vec3 uv){return vec4(0.0);}
uniform vec4 P_cb8[8];
uniform vec4 P_cb2[1];
uniform vec4 P_cb12[13];
uniform vec4 P_cb13[2];
uniform sampler2D P_t10_load;
float sourceSat(float v){return clamp(v,0.0,1.0);}
vec2 sourceSat(vec2 v){return clamp(v,0.0,1.0);}
vec3 sourceSat(vec3 v){return clamp(v,0.0,1.0);}
vec4 sourceSat(vec4 v){return clamp(v,0.0,1.0);}
float sourceCmp(bool v){return v?-1.0:0.0;}
vec2 sourceCmp(bvec2 v){return mix(vec2(0.0),vec2(-1.0),v);}
vec3 sourceCmp(bvec3 v){return mix(vec3(0.0),vec3(-1.0),v);}
vec4 sourceCmp(bvec4 v){return mix(vec4(0.0),vec4(-1.0),v);}

void d2NativePixel(vec4 v0,vec4 v1,vec4 v2,vec3 v3,vec4 v4,uint v5,out vec4 o0){

  vec4 r0,r1,r2,r3;
  uvec4 bitmask, uiDest;
  vec4 fDest;

  r0.xy = v0.xy * vec2(2,2) + vec2(-1,-1);
  r0.x = dot(r0.xy, r0.xy);
  r0.x = sqrt(r0.x);
  r0.x = 1 + -r0.x;
  r0.x = max(0.0, r0.x);
  r0.y = r0.x * r0.x;
  r0.x = r0.y * r0.x;
  r0.y = 3 * r0.y;
  r0.x = r0.x * -2 + r0.y;
  r0.y = -2.51188652e-007 + r0.x;
  r0.y = 1.00000024 * r0.y;
  r0.y = max(0.0, r0.y);
  r0.z = sourceSat(r0.x * v3.z + v3.y);
  r0.xw = vec2(2,1) + -r0.xx;
  r1.x = r0.y * r0.z;
  r0.z = sourceSat(v0.z * r0.z);
  r1.x = sourceCmp(r1.x<9.99999997e-007);
  if (r1.x != 0) discard;
  r0.x = v3.x * r0.x;
  r0.w = r0.w * v3.x + v0.w;
  r1.zw = vec2(0,0);
  r2.xy = P_cb12[12].zw * v4.xy;
  r3.xy = P_cb12[12].xy * r2.xy;
  r1.xy = ivec2(r3.xy);
  r1.x = texelFetch(P_t10_load,ivec2((r1.xyz).xy),int((r1.xyz).z)).x;
  r1.x = r1.x * P_cb2[0].y + P_cb2[0].x;
  r1.x = 1 / r1.x;
  r0.w = r1.x + -r0.w;
  r0.x = sourceSat(r0.w / r0.x);
  r0.x = 1 + -r0.x;
  r0.x = 1 + -r0.x;
  r0.w = dot(-v2.xyz, -v2.xyz);
  r0.w = sqrt(r0.w);
  r0.w = 0.015625 * r0.w;
  r0.w = min(1.0, r0.w);
  r2.z = sqrt(r0.w);
  r0.w = NativeMcDisabledVisibility3D(r2.xyz).x;
  r1.x = NativeMcDisabledVisibility2D(r2.xy).w;
  r1.x = -1 + r1.x;
  r0.w = r0.w * r1.x + 1;
  r0.z = r0.z * r0.w;
  r0.x = r0.z * r0.x;
  r1.x = P_cb13[1].w;
  r1.y = 1;
  r0.yz = r1.xy * r0.yy;
  r0.yz = P_cb13[1].xw * r0.yz;
  r0.yw = P_cb8[7].xy * r0.yy;
  r0.z = P_cb13[1].x * r0.z;
  r1.z = P_cb8[7].z * r0.z;
  r1.xy = vec2(0.228873,0.592715025) * r0.yw;
  o0.xyz = r1.xyz * r0.xxx;
  o0.w = 0;
  return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD1;
in vec4 Native_TEXCOORD2;
in vec3 Native_TEXCOORD3;
vec4 o0;
layout(location=0) out vec4 Native_SV_TARGET0;
void main(){d2NativePixel(Native_TEXCOORD0,Native_TEXCOORD1,Native_TEXCOORD2,Native_TEXCOORD3,gl_FragCoord,(gl_FrontFacing?1u:0u),o0);Native_SV_TARGET0=o0;}
