#version 330
// Explicit MC optional visibility adapter, not a native texture.
vec4 NativeMcDisabledVisibility2D(vec2 uv){return vec4(0,0,0,1);}
vec4 NativeMcDisabledVisibility3D(vec3 uv){return vec4(0);}
uniform vec4 P_cb8[8];
uniform vec4 P_cb2[1];
uniform vec4 P_cb12[13];
uniform vec4 P_cb13[2];
uniform vec4 P_cb0[103];
uniform sampler2D P_t2_s2_s;
uniform sampler2D P_t0_s2_s;
uniform sampler2D P_t1_s3_s;
uniform sampler2D P_t10_load;
float sourceSat(float v){return clamp(v,0.0,1.0);}
vec2 sourceSat(vec2 v){return clamp(v,0.0,1.0);}
vec3 sourceSat(vec3 v){return clamp(v,0.0,1.0);}
vec4 sourceSat(vec4 v){return clamp(v,0.0,1.0);}
float sourceCmp(bool v){return v?-1.0:0.0;}
vec2 sourceCmp(bvec2 v){return mix(vec2(0.0),vec2(-1.0),v);}
vec3 sourceCmp(bvec3 v){return mix(vec3(0.0),vec3(-1.0),v);}
vec4 sourceCmp(bvec4 v){return mix(vec4(0.0),vec4(-1.0),v);}

void d2NativePixel(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,vec4 v5,vec4 v6,vec4 v7,vec2 v8,vec4 v9,uint v10,out vec4 o0){

  vec4 r0,r1,r2,r3,r4;
  uvec4 bitmask, uiDest;
  vec4 fDest;

  r0.xy = v0.xy * v4.xy + v4.zw;
  r0.xy = texture(P_t2_s2_s,r0.xy).xy;
  r0.xy = r0.xy * v7.yy + v0.xy;
  r0.xy = v7.yy * vec2(-0.5,-0.5) + r0.xy;
  r0.xy = r0.xy * v3.xy + v3.zw;
  r0.x = texture(P_t0_s2_s,r0.xy).x;
  r0.z = dot(v1.xyz, v1.xyz);
  r0.z = inversesqrt(r0.z);
  r1.xyz = v1.xyz * r0.zzz;
  r0.z = dot(v2.xyz, v2.xyz);
  r0.z = inversesqrt(r0.z);
  r2.xyz = v2.xyz * r0.zzz;
  r0.z = dot(r2.xyz, r1.xyz);
  r0.w = r0.z * r0.z;
  r0.z = min(1.0, abs(r0.z));
  r0.z = 1 + -r0.z;
  r0.z = -r0.z * r0.z + 1;
  r0.z = r0.z * -6.79578686 + 6.79578686;
  r0.z = min(1.0, r0.z);
  r1.xyzw = r0.zzzz * vec4(-0.878202021,-0.198529005,-0.0231810007,0) + P_cb0[102].xyzw;
  r0.z = sourceSat(r0.w * 1.56054902 + -0.262484014);
  r0.w = r0.z * 0.100000001 + v0.w;
  r2.zw = vec2(0,0);
  r3.xy = P_cb12[12].zw * v9.xy;
  r4.xy = P_cb12[12].xy * r3.xy;
  r2.xy = ivec2(r4.xy);
  r2.x = texelFetch(P_t10_load,ivec2((r2.xyz).xy),int((r2.xyz).z)).x;
  r2.x = r2.x * P_cb2[0].y + P_cb2[0].x;
  r2.x = 1 / r2.x;
  r0.w = r2.x + -r0.w;
  r2.x = 0.5 * r0.z;
  r0.z = sourceSat(v8.y * r0.z);
  r0.w = sourceSat(r0.w / r2.x);
  r0.w = 1 + -r0.w;
  r0.y = v7.z + r0.w;
  r2.xyz = texture(P_t1_s3_s,r0.xy).xyz;
  r0.x = max(0.00100000005, v7.w);
  r0.x = log2(r0.x);
  r0.x = 2.20000005 * r0.x;
  r0.x = exp2(r0.x);
  r2.xyz = r2.xyz + -r0.xxx;
  r0.xw = vec2(1,1) + -r0.xw;
  r0.x = max(9.99999975e-006, r0.x);
  r2.xyz = r2.xyz / r0.xxx;
  r2.xyz = max(vec3(0,0,0), r2.xyz);
  r4.xyz = r2.xyz * r0.zzz;
  r2.xyz = v5.xyz * r2.xyz;
  r2.xyz = P_cb0[11].zzz * r2.xyz;
  r2.w = sourceSat(v0.z * r0.z);
  r1.xyzw = r2.xyzw * r1.xyzw;
  r0.xyz = sourceCmp(lessThan(r4.xyz,vec3(9.99999997e-007,9.99999997e-007,9.99999997e-007)));
  r0.x = (r0.y != 0.0) ? r0.x : 0;
  r0.x = (r0.z != 0.0) ? r0.x : 0;
  if (r0.x != 0) discard;
  r0.x = dot(-v2.xyz, -v2.xyz);
  r0.x = sqrt(r0.x);
  r0.x = 0.015625 * r0.x;
  r0.x = min(1.0, r0.x);
  r3.z = sqrt(r0.x);
  r0.x = NativeMcDisabledVisibility3D(r3.xyz).x;
  r0.y = NativeMcDisabledVisibility2D(r3.xy).w;
  r0.y = -1 + r0.y;
  r0.x = r0.x * r0.y + 1;
  r0.x = r1.w * r0.x;
  r1.xyz = P_cb13[1].www * r1.xyz;
  r1.xyz = P_cb13[1].xxx * r1.xyz;
  r1.xyz = P_cb8[7].xyz * r1.xyz;
  r0.x = r0.x * r0.w;
  o0.xyz = r1.xyz * r0.xxx;
  o0.w = 0;
  return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD1;
in vec4 Native_TEXCOORD2;
in vec4 Native_TEXCOORD3;
in vec4 Native_TEXCOORD4;
in vec4 Native_TEXCOORD5;
in vec4 Native_TEXCOORD6;
in vec4 Native_TEXCOORD7;
in vec2 Native_TEXCOORD8;
vec4 o0;
layout(location=0) out vec4 Native_SV_TARGET0;
void main(){d2NativePixel(Native_TEXCOORD0,Native_TEXCOORD1,Native_TEXCOORD2,Native_TEXCOORD3,Native_TEXCOORD4,Native_TEXCOORD5,Native_TEXCOORD6,Native_TEXCOORD7,Native_TEXCOORD8,gl_FragCoord,(gl_FrontFacing?1u:0u),o0);Native_SV_TARGET0=o0;}
