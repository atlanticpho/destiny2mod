#version 330
// MC adaptation: optional screen/distance occlusion disabled explicitly.
// Values below are adapter provider values, never generated native textures.
vec4 NativeMcDisabledVisibility2D(vec2 uv){return vec4(0.0,0.0,0.0,1.0);}
vec4 NativeMcDisabledVisibility3D(vec3 uv){return vec4(0.0);}
uniform vec4 P_cb8[8];
uniform vec4 P_cb2[1];
uniform vec4 P_cb12[13];
uniform vec4 P_cb13[2];
uniform sampler2D P_t0_s2_s;
uniform sampler2D P_t1_s2_s;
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
  r0.z = -28 * r0.z;
  r0.xy = r0.xy * r0.zz + v0.xy;
  r1.y = v5.x;
  r1.x = v4.w;
  r0.zw = r1.xy + r0.yx;
  r1.xy = roundEven(r0.zw);
  r0.zw = -r1.xy + r0.zw;
  r1.xy = abs(r0.zw) * vec2(-16,-16) + vec2(8,8);
  r0.zw = r1.xy * r0.zw;
  r1.xy = abs(r0.zw) * vec2(0.224999994,0.224999994) + vec2(0.774999976,0.774999976);
  r0.zw = r1.xy * r0.zw;
  r0.xy = r0.zw * vec2(0.100000001,0.100000001) + r0.xy;
  r0.xy = r0.xy * v3.xy + v3.zw;
  r0.xyz = texture(P_t0_s2_s,r0.xy).xyz;
  r0.w = max(0.00100000005, v5.y);
  r0.w = log2(r0.w);
  r0.w = 2.20000005 * r0.w;
  r0.w = exp2(r0.w);
  r0.xyz = r0.xyz + -r0.www;
  r0.w = 1 + -r0.w;
  r0.w = max(9.99999975e-006, r0.w);
  r0.xyz = r0.xyz / r0.www;
  r0.xyz = max(vec3(0,0,0), r0.xyz);
  r0.w = texture(P_t1_s2_s,v0.xy).x;
  r0.w = log2(r0.w);
  r0.w = 2.20000005 * r0.w;
  r0.w = exp2(r0.w);
  r1.x = sourceSat(v5.w * r0.w);
  r1.yz = r0.ww * vec2(0.300000012,-0.800000012) + vec2(0.5,0.800000012);
  r2.xyz = r1.xxx * r0.xyz;
  r0.w = sourceSat(v0.z * r1.x);
  r2.xyz = sourceCmp(lessThan(r2.xyz,vec3(9.99999997e-007,9.99999997e-007,9.99999997e-007)));
  r1.x = (r2.y != 0.0) ? r2.x : 0;
  r1.x = (r2.z != 0.0) ? r1.x : 0;
  if (r1.x != 0) discard;
  r1.x = v5.z * r1.y;
  r1.y = r1.z * v5.z + v0.w;
  r2.zw = vec2(0,0);
  r3.xy = P_cb12[12].zw * v6.xy;
  r1.zw = P_cb12[12].xy * r3.xy;
  r2.xy = ivec2(r1.zw);
  r1.z = texelFetch(P_t10_load,ivec2((r2.xyz).xy),int((r2.xyz).z)).x;
  r1.z = r1.z * P_cb2[0].y + P_cb2[0].x;
  r1.z = 1 / r1.z;
  r1.y = r1.z + -r1.y;
  r1.x = sourceSat(r1.y / r1.x);
  r1.x = 1 + -r1.x;
  r1.x = 1 + -r1.x;
  r1.y = dot(-v2.xyz, -v2.xyz);
  r1.y = sqrt(r1.y);
  r1.y = 0.015625 * r1.y;
  r1.y = min(1.0, r1.y);
  r3.z = sqrt(r1.y);
  r1.y = NativeMcDisabledVisibility3D(r3.xyz).x;
  r1.z = NativeMcDisabledVisibility2D(r3.xy).w;
  r1.z = -1 + r1.z;
  r1.y = r1.y * r1.z + 1;
  r0.w = r1.y * r0.w;
  r0.w = r0.w * r1.x;
  r1.x = 1;
  r1.yz = vec2(w1);
  r0.xyz = r1.xyz * r0.xyz;
  r1.x = w1;
  r1.yz = P_cb13[1].ww;
  r0.xyz = r1.xyz * r0.xyz;
  r0.xyz = P_cb13[1].wxx * r0.xyz;
  r0.x = P_cb13[1].x * r0.x;
  r0.yz = P_cb8[7].yz * r0.yz;
  r1.yz = vec2(0.73803401,0.274996996) * r0.yz;
  r1.x = P_cb8[7].x * r0.x;
  o0.xyz = r1.xyz * r0.www;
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
