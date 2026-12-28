#version 330
// Explicit MC optional visibility adapter, not a native texture.
vec4 NativeMcDisabledVisibility2D(vec2 uv){return vec4(0,0,0,1);}
vec4 NativeMcDisabledVisibility3D(vec3 uv){return vec4(0);}
uniform sampler2D P_t10_load;
vec4 NativeMcOpaqueDepthXYW(vec2 uv);
uniform vec4 P_cb8[8];
uniform vec4 P_cb2[6];
uniform vec4 P_cb12[13];
uniform vec4 P_cb13[2];
uniform vec4 P_cb0[101];
uniform sampler2D P_t2_s4_s;
uniform sampler2D P_t1_s4_s;
uniform sampler2D P_t0_s4_s;
float sourceSat(float v){return clamp(v,0.0,1.0);}
vec2 sourceSat(vec2 v){return clamp(v,0.0,1.0);}
vec3 sourceSat(vec3 v){return clamp(v,0.0,1.0);}
vec4 sourceSat(vec4 v){return clamp(v,0.0,1.0);}
float sourceCmp(bool v){return v?-1.0:0.0;}
vec2 sourceCmp(bvec2 v){return mix(vec2(0.0),vec2(-1.0),v);}
vec3 sourceCmp(bvec3 v){return mix(vec3(0.0),vec3(-1.0),v);}
vec4 sourceCmp(bvec4 v){return mix(vec4(0.0),vec4(-1.0),v);}

void d2NativePixel(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,vec4 v5,vec4 v6,uint v7,out vec4 o0,out vec4 o1,out vec4 o2,out vec4 o3){

  vec4 r0,r1,r2,r3,r4;
  uvec4 bitmask, uiDest;
  vec4 fDest;

  r0.xy = v0.xy * v3.xy + v3.zw;
  r0.xy = texture(P_t2_s4_s,r0.xy).xy;
  r0.xy = r0.xy * vec2(0.300000012,0.300000012) + v0.xy;
  r0.xy = vec2(-0.150000006,-0.150000006) + r0.xy;
  r0.xy = r0.xy * P_cb0[9].xy + P_cb0[9].zw;
  r0.x = texture(P_t1_s4_s,r0.xy).x;
  r0.y = texture(P_t0_s4_s,v0.xy).x;
  r0.x = r0.y * r0.x;
  r0.x = sourceSat(r0.x * v5.w + -0.00300000003);
  r0.y = -9.99999997e-007 + r0.x;
  r0.x = sourceSat(v0.z * r0.x);
  r0.y = sourceCmp(r0.y<0);
  if (r0.y != 0) discard;
  r0.yzw = P_cb13[1].www * v4.xyz;
  r0.yzw = P_cb13[1].xxx * r0.yzw;
  r0.yzw = P_cb8[7].xyz * r0.yzw;
  r1.x = dot(-v2.xyz, -v2.xyz);
  r1.x = sqrt(r1.x);
  r1.y = 0.015625 * r1.x;
  r1.y = min(1.0, r1.y);
  r2.z = sqrt(r1.y);
  r2.xy = P_cb12[12].zw * v6.xy;
  r1.y = NativeMcDisabledVisibility3D(r2.xyz).x;
  r3.xyzw = NativeMcDisabledVisibility2D(r2.xy).xyzw;
  r3.xyzw = vec4(-0,-0,-0,-1) + r3.xyzw;
  r3.xyzw = r1.yyyy * r3.xyzw + vec4(0,0,0,1);
  r0.yzw = r3.www * r0.yzw;
  r0.yzw = r0.yzw * vec3(10,10,10) + r3.xyz;

  // MC primary-target0 adapter: only additive scene environment disabled.
  r1.yz = NativeMcOpaqueDepthXYW(r2.xy).yw;
  r0.yzw = vec3(0.0) + r0.yzw;
  r1.x = -1 + r1.z;
  r1.y = sourceCmp(v0.w<r1.y);
  r1.x = P_cb2[5].x * r1.x + 1;
  r1.z = (r1.y != 0.0) ? 0 : 1;
  r1.y = (r1.y != 0.0) ? 1.000000 : 0;
  r1.x = r1.x * r1.z + r1.y;
  r2.xyzw = r1.yyyy * r0.xxxx;
  r1.xyzw = r1.xxxx * r0.xxxx;
  o0.xyz = r1.www * r0.yzw;
  o1.xyz = r2.xyz * r0.yzw;
  o0.w = r1.w;
  o2.xyzw = r1.xyzw;
  o1.w = r2.w;
  o3.xyzw = r2.xyzw;
  return;
}

// Explicit MC mapping from the actual copied opaque depth, not a fake image.
// Native VS o0.w is perspective clip-w. MC's linear view depth equals clip-w.
vec4 NativeMcOpaqueDepthXYW(vec2 uv){
 float d=texture(P_t10_load,uv).x;
 float clipW=1.0/(P_cb2[0].x+d*P_cb2[0].y);
 return vec4(clipW,clipW,0.0,1.0);
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD1;
in vec4 Native_TEXCOORD2;
in vec4 Native_TEXCOORD3;
in vec4 Native_TEXCOORD4;
in vec4 Native_TEXCOORD5;
vec4 o0;
layout(location=0) out vec4 Native_SV_TARGET0;
vec4 o1;
layout(location=1) out vec4 Native_SV_TARGET1;
vec4 o2;
layout(location=2) out vec4 Native_SV_TARGET2;
vec4 o3;
layout(location=3) out vec4 Native_SV_TARGET3;
void main(){d2NativePixel(Native_TEXCOORD0,Native_TEXCOORD1,Native_TEXCOORD2,Native_TEXCOORD3,Native_TEXCOORD4,Native_TEXCOORD5,gl_FragCoord,(gl_FrontFacing?1u:0u),o0,o1,o2,o3);Native_SV_TARGET0=o0;Native_SV_TARGET1=o1;Native_SV_TARGET2=o2;Native_SV_TARGET3=o3;}
