#version 330
// Explicit MC optional visibility adapter, not a native texture.
vec4 NativeMcDisabledVisibility2D(vec2 uv){return vec4(0,0,0,1);}
vec4 NativeMcDisabledVisibility3D(vec3 uv){return vec4(0);}
uniform vec4 P_cb8[8];
uniform vec4 P_cb12[13];
uniform vec4 P_cb13[2];
uniform vec4 P_cb0[101];
uniform sampler2D P_t2_s3_s;
uniform sampler2D P_t1_s3_s;
uniform sampler2D P_t0_s3_s;
float sourceSat(float v){return clamp(v,0.0,1.0);}
vec2 sourceSat(vec2 v){return clamp(v,0.0,1.0);}
vec3 sourceSat(vec3 v){return clamp(v,0.0,1.0);}
vec4 sourceSat(vec4 v){return clamp(v,0.0,1.0);}
float sourceCmp(bool v){return v?-1.0:0.0;}
vec2 sourceCmp(bvec2 v){return mix(vec2(0.0),vec2(-1.0),v);}
vec3 sourceCmp(bvec3 v){return mix(vec3(0.0),vec3(-1.0),v);}
vec4 sourceCmp(bvec4 v){return mix(vec4(0.0),vec4(-1.0),v);}

void d2NativePixel(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,vec4 v5,vec4 v6,vec4 v7,vec3 v8,vec4 v9,uint v10,out vec4 o0){

  vec4 r0,r1,r2,r3;
  uvec4 bitmask, uiDest;
  vec4 fDest;

  r0.xy = v0.xy * P_cb0[9].xy + P_cb0[9].zw;
  r0.xy = texture(P_t2_s3_s,r0.xy).xy;
  r0.xy = r0.xy * vec2(0.200000003,0.200000003) + v0.xy;
  r0.xy = vec2(-0.100000001,-0.100000001) + r0.xy;
  r0.x = texture(P_t1_s3_s,r0.xy).x;
  r0.x = sourceSat(r0.x * v8.z + v8.y);
  r0.y = -9.99999997e-007 + r0.x;
  r0.x = sourceSat(v0.z * r0.x);
  r0.y = sourceCmp(r0.y<0);
  if (r0.y != 0) discard;
  r0.yz = v0.xy * v4.xy + v4.zw;
  r0.yz = texture(P_t2_s3_s,r0.yz).xy;
  r0.yz = r0.yz * vec2(0.200000003,0.200000003) + v0.xy;
  r0.yz = vec2(-0.100000001,-0.100000001) + r0.yz;
  r0.yz = r0.yz * v3.xy + v3.zw;
  r0.yzw = texture(P_t0_s3_s,r0.yz).xyz;
  r1.x = max(0.00100000005, v7.w);
  r1.x = log2(r1.x);
  r1.x = 2.20000005 * r1.x;
  r1.x = exp2(r1.x);
  r0.yzw = -r1.xxx + r0.yzw;
  r1.x = 1 + -r1.x;
  r1.x = max(9.99999975e-006, r1.x);
  r0.yzw = r0.yzw / r1.xxx;
  r0.yzw = max(vec3(0,0,0), r0.yzw);
  r0.yzw = v5.xyz * r0.yzw;
  r0.yzw = P_cb13[1].www * r0.yzw;
  r0.yzw = P_cb13[1].xxx * r0.yzw;
  r0.yzw = P_cb8[7].xyz * r0.yzw;
  r1.x = dot(-v2.xyz, -v2.xyz);
  r1.x = sqrt(r1.x);
  r1.y = 0.015625 * r1.x;
  r1.y = min(1.0, r1.y);
  r2.z = sqrt(r1.y);
  r2.xy = P_cb12[12].zw * v9.xy;
  r1.y = NativeMcDisabledVisibility3D(r2.xyz).x;
  r3.xyzw = NativeMcDisabledVisibility2D(r2.xy).xyzw;
  r3.xyzw = vec4(-0,-0,-0,-1) + r3.xyzw;
  r3.xyzw = r1.yyyy * r3.xyzw + vec4(0,0,0,1);
  r0.yzw = r3.www * r0.yzw;
  r0.yzw = r0.yzw * vec3(1000,1000,1000) + r3.xyz;

  // Explicit MC adaptation: unbound additive scene environment term disabled.
  // Original source t11/t13 block is archived; no black/white fake textures.
  r0.yzw = vec3(0.0) + r0.yzw;
  o0.xyz = r0.yzw * r0.xxx;
  o0.w = r0.x;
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
in vec3 Native_TEXCOORD8;
vec4 o0;
layout(location=0) out vec4 Native_SV_TARGET0;
void main(){d2NativePixel(Native_TEXCOORD0,Native_TEXCOORD1,Native_TEXCOORD2,Native_TEXCOORD3,Native_TEXCOORD4,Native_TEXCOORD5,Native_TEXCOORD6,Native_TEXCOORD7,Native_TEXCOORD8,gl_FragCoord,(gl_FrontFacing?1u:0u),o0);Native_SV_TARGET0=o0;}
