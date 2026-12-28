#version 330
// Explicit MC optional visibility adapter, not a native texture.
vec4 NativeMcDisabledVisibility2D(vec2 uv){return vec4(0,0,0,1);}
vec4 NativeMcDisabledVisibility3D(vec3 uv){return vec4(0);}
uniform vec4 P_cb8[8];
uniform vec4 P_cb2[1];
uniform vec4 P_cb12[13];
uniform vec4 P_cb13[2];
uniform vec4 P_cb0[112];
uniform sampler2D P_t1_s1_s;
uniform sampler2D P_t2_s1_s;
uniform sampler2D P_t0_s1_s;
uniform sampler2D P_t10_load;
float sourceSat(float v){return clamp(v,0.0,1.0);}
vec2 sourceSat(vec2 v){return clamp(v,0.0,1.0);}
vec3 sourceSat(vec3 v){return clamp(v,0.0,1.0);}
vec4 sourceSat(vec4 v){return clamp(v,0.0,1.0);}
float sourceCmp(bool v){return v?-1.0:0.0;}
vec2 sourceCmp(bvec2 v){return mix(vec2(0.0),vec2(-1.0),v);}
vec3 sourceCmp(bvec3 v){return mix(vec3(0.0),vec3(-1.0),v);}
vec4 sourceCmp(bvec4 v){return mix(vec4(0.0),vec4(-1.0),v);}

void d2NativePixel(vec4 v0,vec3 v1,float w1,vec4 v2,vec4 v3,vec4 v4,uint v5,out vec4 o0){

  vec4 r0,r1,r2,r3;
  uvec4 bitmask, uiDest;
  vec4 fDest;

  r0.x = dot(v1.xyz, v1.xyz);
  r0.x = inversesqrt(r0.x);
  r0.xyz = v1.xyz * r0.xxx;
  r0.w = dot(v2.xyz, v2.xyz);
  r0.w = inversesqrt(r0.w);
  r1.xyz = v2.xyz * r0.www;
  r0.x = dot(r1.xyz, r0.xyz);
  r0.x = r0.x * r0.x;
  r0.xy = vec2(12.6582289,5.7471261) * r0.xx;
  r0.xy = min(vec2(1,1), r0.xy);
  r0.zw = v0.xy * P_cb0[12].xy + P_cb0[12].zw;
  r0.zw = texture(P_t1_s1_s,r0.zw).xy;
  r0.zw = vec2(-0.5,-0.5) + r0.zw;
  r0.zw = r0.zw * P_cb0[99].xx + v0.xy;
  r0.zw = r0.zw * P_cb0[11].xy + P_cb0[11].zw;
  r0.z = texture(P_t2_s1_s,r0.zw).x;
  r1.x = sourceSat(r0.z * 0.776000023 + 0.112000003);
  r2.zw = vec2(0,0);
  r3.xy = P_cb12[12].zw * v4.xy;
  r0.zw = P_cb12[12].xy * r3.xy;
  r2.xy = ivec2(r0.zw);
  r0.z = texelFetch(P_t10_load,ivec2((r2.xyz).xy),int((r2.xyz).z)).x;
  r0.z = r0.z * P_cb2[0].y + P_cb2[0].x;
  r0.z = 1 / r0.z;
  r0.z = -v0.w + r0.z;
  r0.z = sourceSat(5 * r0.z);
  r0.x = r0.z * r0.x;
  r0.w = P_cb0[106].x + -P_cb0[15].y;
  r0.w = v3.y * r0.w + P_cb0[15].y;
  r1.y = r0.x * r0.w;
  r1.xyz = texture(P_t0_s1_s,r1.xy).xyz;
  r0.x = sourceSat(r0.z * r0.y + r1.x);
  r0.yzw = P_cb0[97].xyz * r1.xyz + vec3(-2.51188652e-007,-2.51188652e-007,-2.51188652e-007);
  r0.yzw = vec3(1.00000024,1.00000024,1.00000024) * r0.yzw;
  r0.yzw = max(vec3(0,0,0), r0.yzw);
  r0.yzw = vec3(w1) * r0.yzw;
  r0.yzw = P_cb13[1].www * r0.yzw;
  r0.yzw = P_cb13[1].xxx * r0.yzw;
  r0.yzw = P_cb8[7].xyz * r0.yzw;
  r0.x = sourceSat(v3.w * r0.x);
  r1.x = -9.99999997e-007 + r0.x;
  r0.x = sourceSat(v0.z * r0.x);
  r1.x = sourceCmp(r1.x<0);
  if (r1.x != 0) discard;
  r1.x = dot(-v2.xyz, -v2.xyz);
  r1.x = sqrt(r1.x);
  r1.y = 0.015625 * r1.x;

  r1.y = min(1.0, r1.y);
  r3.z = sqrt(r1.y);
  r1.y = NativeMcDisabledVisibility3D(r3.xyz).x;
  r2.xyzw = NativeMcDisabledVisibility2D(r3.xy).xyzw;
  r2.xyzw = vec4(-0,-0,-0,-1) + r2.xyzw;
  r2.xyzw = r1.yyyy * r2.xyzw + vec4(0,0,0,1);
  r0.yzw = r0.yzw * r2.www + r2.xyz;
  // MC: source additive environment term unavailable; no replacement texture.

  o0.xyz = r0.yzw * r0.xxx;
  o0.w = r0.x;
  return;
}

in vec4 Native_TEXCOORD0;
in vec3 Native_TEXCOORD1;
in float Native_TEXCOORD4;
in vec4 Native_TEXCOORD2;
in vec4 Native_TEXCOORD3;
vec4 o0;
layout(location=0) out vec4 Native_SV_TARGET0;
void main(){d2NativePixel(Native_TEXCOORD0,Native_TEXCOORD1,Native_TEXCOORD4,Native_TEXCOORD2,Native_TEXCOORD3,gl_FragCoord,(gl_FrontFacing?1u:0u),o0);Native_SV_TARGET0=o0;}
