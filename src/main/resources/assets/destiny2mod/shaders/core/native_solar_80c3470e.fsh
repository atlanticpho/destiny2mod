#version 330
uniform vec4 P_cb8[8];
uniform vec4 P_cb2[1];
uniform vec4 P_cb12[13];
uniform vec4 P_cb13[2];
uniform vec4 P_cb0[98];
uniform sampler2D P_t0_s1_s;
uniform sampler2D P_t1_s1_s;
uniform sampler2D P_t2_s1_s;
uniform sampler2D P_t10_load;
float sourceSat(float v){return clamp(v,0.0,1.0);}
vec2 sourceSat(vec2 v){return clamp(v,0.0,1.0);}
vec3 sourceSat(vec3 v){return clamp(v,0.0,1.0);}
vec4 sourceSat(vec4 v){return clamp(v,0.0,1.0);}
float sourceCmp(bool v){return v?-1.0:0.0;}
vec2 sourceCmp(bvec2 v){return mix(vec2(0.0),vec2(-1.0),v);}
vec3 sourceCmp(bvec3 v){return mix(vec3(0.0),vec3(-1.0),v);}
vec4 sourceCmp(bvec4 v){return mix(vec4(0.0),vec4(-1.0),v);}

void d2NativePixel(vec4 v0,vec3 v1,float w1,vec4 v2,vec4 v3,vec4 v4,vec4 v5,vec4 v6,uint v7,out vec4 o0){

  vec4 r0,r1,r2,r3;
  uvec4 bitmask, uiDest;
  vec4 fDest;

  r0.xy = vec2(-0.5,-0.5) + v0.xy;
  r0.z = dot(r0.xy, r0.xy);
  r0.z = r0.z * r0.z;
  r0.z = -10 * r0.z;
  r0.zw = r0.xy * r0.zz + v0.xy;
  r0.zw = vec2(-0.5,-0.5) + r0.zw;
  r1.x = abs(r0.z) + -abs(r0.w);
  r1.y = abs(r0.z) + abs(r0.w);
  r1.x = r1.x / r1.y;
  r1.x = -1 + r1.x;
  r1.yz = sourceCmp(lessThan(vec2(0,0),r0.zw));
  r2.xy = sourceCmp(lessThan(r0.zw,vec2(0,0)));
  r3.y = dot(abs(r0.zw), abs(r0.zw));
  r0.zw = ivec2(-r1.yz) + ivec2(r2.xy);
  r0.zw = ivec2(r0.zw);
  r0.w = r1.x * r0.w + 2;
  r0.z = r0.z * r0.w;
  r0.z = 0.125 * r0.z;
  r3.x = fract(r0.z);
  r0.zw = r3.xy * v3.xy + v3.zw;
  r0.z = texture(P_t0_s1_s,r0.zw).x;
  r0.z = log2(r0.z);
  r0.z = 2.20000005 * r0.z;
  r0.z = exp2(r0.z);
  r0.z = -2.51188652e-007 + r0.z;
  r0.z = 1.00000024 * r0.z;
  r0.z = max(0.0, r0.z);
  r1.xyz = v4.xyz * r0.zzz;
  r1.xyz = vec3(w1) * r1.xyz;
  r1.xyz = P_cb13[1].www * r1.xyz;
  r1.xyz = P_cb13[1].xxx * r1.xyz;
  r0.z = dot(vec2(-1,-8.74227766e-008), r0.xy);
  r0.x = dot(vec2(8.74227766e-008,-1), r0.xy);
  r0.y = 0.5 + r0.x;
  r0.x = 0.5 + r0.z;
  r0.x = texture(P_t1_s1_s,r0.xy).x;
  r0.x = log2(r0.x);
  r0.x = 2.20000005 * r0.x;
  r0.x = exp2(r0.x);
  r0.y = texture(P_t2_s1_s,v0.xy).x;
  r0.y = log2(r0.y);
  r0.y = 2.20000005 * r0.y;
  r0.y = exp2(r0.y);
  r0.x = r0.x * r0.y;
  r0.y = sourceSat(v5.w * r0.x);
  r0.xz = r0.xx * vec2(0.300000012,-0.800000012) + vec2(0.5,0.800000012);
  r0.y = sourceSat(v0.z * r0.y);
  r0.w = dot(P_cb8[7].xyz, vec3(0.300000012,0.589999974,0.109999999));
  r0.y = r0.y * r0.w;
  r0.z = r0.z * v5.z + v0.w;
  r0.x = v5.z * r0.x;
  r2.xy = P_cb12[12].zw * v6.xy;
  r2.xy = P_cb12[12].xy * r2.xy;
  r2.xy = ivec2(r2.xy);
  r2.zw = vec2(0,0);
  r0.w = texelFetch(P_t10_load,ivec2((r2.xyz).xy),int((r2.xyz).z)).x;
  r0.w = r0.w * P_cb2[0].y + P_cb2[0].x;
  r0.w = 1 / r0.w;
  r0.z = r0.w + -r0.z;
  r0.x = sourceSat(r0.z / r0.x);
  r0.x = 1 + -r0.x;
  r0.x = 1 + -r0.x;
  r0.x = r0.y * r0.x;
  o0.xyz = r1.xyz * r0.xxx;
  r0.y = sourceSat(P_cb0[97].x);
  o0.w = r0.x * r0.y;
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
