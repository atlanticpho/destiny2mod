#version 330
// Explicit MC optional visibility adapter, not a native texture.
vec4 NativeMcDisabledVisibility2D(vec2 uv){return vec4(0,0,0,1);}
vec4 NativeMcDisabledVisibility3D(vec3 uv){return vec4(0);}
uniform vec4 P_cb8[8];
uniform vec4 P_cb2[1];
uniform vec4 P_cb12[13];
uniform vec4 P_cb13[2];
uniform sampler2D P_t2_s1_s;
uniform sampler2D P_t1_s1_s;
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

void d2NativePixel(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,vec4 v5,vec2 v6,vec4 v7,uint v8,out vec4 o0){

  vec4 r0,r1,r2,r3;
  uvec4 bitmask, uiDest;
  vec4 fDest;

  r0.xy = vec2(-0.5,-0.5) + v0.xy;
  r0.z = dot(r0.xy, r0.xy);
  r0.z = r0.z * r0.z;
  r0.z = v5.z * r0.z;
  r0.xy = r0.xy * r0.zz + v0.xy;
  r0.xy = vec2(-0.5,-0.5) + r0.xy;
  r0.z = abs(r0.x) + -abs(r0.y);
  r0.w = abs(r0.x) + abs(r0.y);
  r0.z = r0.z / r0.w;
  r0.z = -1 + r0.z;
  r1.xy = sourceCmp(lessThan(vec2(0,0),r0.xy));
  r1.zw = sourceCmp(lessThan(r0.xy,vec2(0,0)));
  r0.y = dot(abs(r0.xy), abs(r0.xy));
  r1.xy = ivec2(-r1.xy) + ivec2(r1.zw);
  r1.xy = ivec2(r1.xy);
  r0.z = r0.z * r1.y + 2;
  r0.z = r1.x * r0.z;
  r0.z = 0.125 * r0.z;
  r0.x = fract(r0.z);
  r0.xy = r0.xy * v3.xy + v3.zw;
  r0.xyz = texture(P_t2_s1_s,r0.xy).xyz;
  r0.xyz = vec3(-2.51188652e-007,-2.51188652e-007,-2.51188652e-007) + r0.xyz;
  r0.xyz = vec3(1.00000024,1.00000024,1.00000024) * r0.xyz;
  r0.xyz = max(vec3(0,0,0), r0.xyz);
  r1.xy = v0.xy * vec2(2.20000005,2.20000005) + vec2(-0.600000024,-0.600000024);
  r0.w = texture(P_t1_s1_s,r1.xy).x;
  r0.w = log2(r0.w);
  r0.w = 2.20000005 * r0.w;
  r0.w = exp2(r0.w);
  r1.x = texture(P_t0_s1_s,v0.xy).x;
  r1.x = log2(r1.x);
  r1.x = 2.20000005 * r1.x;
  r1.x = exp2(r1.x);
  r0.w = r1.x * r0.w;
  r1.x = sourceSat(v6.x * r0.w);
  r1.yz = r0.ww * vec2(0.300000012,-0.800000012) + vec2(0.5,0.800000012);
  r2.xyz = r1.xxx * r0.xyz;
  r0.xyz = v4.xyz * r0.xyz;
  r0.xyz = v6.yyy * r0.xyz;
  r0.xyz = P_cb13[1].www * r0.xyz;
  r0.xyz = P_cb13[1].xxx * r0.xyz;
  r0.xyz = P_cb8[7].xyz * r0.xyz;
  r0.w = sourceSat(v0.z * r1.x);
  r2.xyz = sourceCmp(lessThan(r2.xyz,vec3(9.99999997e-007,9.99999997e-007,9.99999997e-007)));
  r1.x = (r2.y != 0.0) ? r2.x : 0;
  r1.x = (r2.z != 0.0) ? r1.x : 0;
  if (r1.x != 0) discard;
  r1.x = v5.w * r1.y;
  r1.y = r1.z * v5.w + v0.w;
  r2.zw = vec2(0,0);
  r3.xy = P_cb12[12].zw * v7.xy;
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
  o0.xyz = r0.xyz * r0.www;
  o0.w = 0;
  return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD1;
in vec4 Native_TEXCOORD2;
in vec4 Native_TEXCOORD3;
in vec4 Native_TEXCOORD4;
in vec4 Native_TEXCOORD5;
in vec2 Native_TEXCOORD6;
vec4 o0;
layout(location=0) out vec4 Native_SV_TARGET0;
void main(){d2NativePixel(Native_TEXCOORD0,Native_TEXCOORD1,Native_TEXCOORD2,Native_TEXCOORD3,Native_TEXCOORD4,Native_TEXCOORD5,Native_TEXCOORD6,gl_FragCoord,(gl_FrontFacing?1u:0u),o0);Native_SV_TARGET0=o0;}
