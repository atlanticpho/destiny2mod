#version 330
// Explicit MC optional visibility adapter, not a native texture.
vec4 NativeMcDisabledVisibility2D(vec2 uv){return vec4(0,0,0,1);}
vec4 NativeMcDisabledVisibility3D(vec3 uv){return vec4(0);}
uniform vec4 P_cb8[8];
uniform vec4 P_cb12[13];
uniform vec4 P_cb13[2];
uniform vec4 P_cb0[133];
uniform sampler2D P_t1_s2_s;
uniform sampler2D P_t0_s2_s;
float sourceSat(float v){return clamp(v,0.0,1.0);}
vec2 sourceSat(vec2 v){return clamp(v,0.0,1.0);}
vec3 sourceSat(vec3 v){return clamp(v,0.0,1.0);}
vec4 sourceSat(vec4 v){return clamp(v,0.0,1.0);}
float sourceCmp(bool v){return v?-1.0:0.0;}
vec2 sourceCmp(bvec2 v){return mix(vec2(0.0),vec2(-1.0),v);}
vec3 sourceCmp(bvec3 v){return mix(vec3(0.0),vec3(-1.0),v);}
vec4 sourceCmp(bvec4 v){return mix(vec4(0.0),vec4(-1.0),v);}

void d2NativePixel(vec4 v0,vec3 v1,float w1,vec4 v2,vec4 v3,vec4 v4,vec4 v5,vec4 v6,uint v7,out vec4 o0){

  vec4 r0,r1,r2;
  uvec4 bitmask, uiDest;
  vec4 fDest;

  r0.xy = v0.xy * v3.xy + v3.zw;
  r0.xy = texture(P_t1_s2_s,r0.xy).xy;
  r0.xy = r0.xy * vec2(0.300000012,0.300000012) + v0.xy;
  r0.xy = vec2(-0.150000006,-0.150000006) + r0.xy;
  r0.xy = texture(P_t0_s2_s,r0.xy).xw;
  r0.xy = log2(r0.xy);
  r0.xy = vec2(2.20000005,2.20000005) * r0.xy;
  r0.xy = exp2(r0.xy);
  r0.z = max(0.00100000005, v5.z);
  r0.z = log2(r0.z);
  r0.z = 2.20000005 * r0.z;
  r0.z = exp2(r0.z);
  r0.x = r0.x + -r0.z;
  r0.y = sourceSat(P_cb0[132].x * r0.y);
  r0.z = 1 + -r0.z;
  r0.z = max(9.99999975e-006, r0.z);
  r0.x = r0.x / r0.z;
  r0.x = max(0.0, r0.x);
  r0.z = r0.x * r0.y;
  r1.xyz = v4.xyz * r0.xxx;
  r1.xyz = vec3(w1) * r1.xyz;
  r1.xyz = P_cb13[1].www * r1.xyz;
  r1.xyz = P_cb13[1].xxx * r1.xyz;
  r1.xyz = P_cb8[7].xyz * r1.xyz;
  r0.x = sourceSat(v0.z * r0.y);
  r0.y = sourceCmp(r0.z<9.99999997e-007);
  if (r0.y != 0) discard;
  r0.y = dot(-v2.xyz, -v2.xyz);
  r0.y = sqrt(r0.y);
  r0.y = 0.015625 * r0.y;
  r0.y = min(1.0, r0.y);
  r2.z = sqrt(r0.y);
  r2.xy = P_cb12[12].zw * v6.xy;
  r0.y = NativeMcDisabledVisibility3D(r2.xyz).x;
  r0.z = NativeMcDisabledVisibility2D(r2.xy).w;
  r0.z = -1 + r0.z;
  r0.y = r0.y * r0.z + 1;
  r0.x = r0.x * r0.y;
  o0.xyz = r1.xyz * r0.xxx;
  o0.w = 0;
  return;
}

in vec4 Native_TEXCOORD0;
in vec3 Native_TEXCOORD1;
in float Native_TEXCOORD6;
in vec4 Native_TEXCOORD2;
in vec4 Native_TEXCOORD3;
in vec4 Native_TEXCOORD4;
in vec4 Native_TEXCOORD5;
vec4 o0;
layout(location=0) out vec4 Native_SV_TARGET0;
void main(){d2NativePixel(Native_TEXCOORD0,Native_TEXCOORD1,Native_TEXCOORD6,Native_TEXCOORD2,Native_TEXCOORD3,Native_TEXCOORD4,Native_TEXCOORD5,gl_FragCoord,(gl_FrontFacing?1u:0u),o0);Native_SV_TARGET0=o0;}
