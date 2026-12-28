#version 330
// Explicit MC optional visibility adapter, not a native texture.
vec4 NativeMcDisabledVisibility2D(vec2 uv){return vec4(0,0,0,1);}
vec4 NativeMcDisabledVisibility3D(vec3 uv){return vec4(0);}
uniform vec4 P_cb8[8];
uniform vec4 P_cb2[1];
uniform vec4 P_cb12[13];
uniform vec4 P_cb13[2];
uniform vec4 P_cb0[98];
uniform sampler2D P_t10_load;
float sourceSat(float v){return clamp(v,0.0,1.0);}
vec2 sourceSat(vec2 v){return clamp(v,0.0,1.0);}
vec3 sourceSat(vec3 v){return clamp(v,0.0,1.0);}
vec4 sourceSat(vec4 v){return clamp(v,0.0,1.0);}
float sourceCmp(bool v){return v?-1.0:0.0;}
vec2 sourceCmp(bvec2 v){return mix(vec2(0.0),vec2(-1.0),v);}
vec3 sourceCmp(bvec3 v){return mix(vec3(0.0),vec3(-1.0),v);}
vec4 sourceCmp(bvec4 v){return mix(vec4(0.0),vec4(-1.0),v);}

void d2NativePixel(vec4 v0,vec3 v1,float w1,vec3 v2,vec4 v3,uint v4,out vec4 o0){

  vec4 r0,r1;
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
  r0.y = sourceSat(w1 * r0.x);
  r0.x = -2.51188652e-007 + r0.x;
  r0.x = 1.00000024 * r0.x;
  r0.x = max(0.0, r0.x);
  r0.y = sourceSat(v0.z * r0.y);
  r0.z = dot(P_cb8[7].xyz, vec3(0.300000012,0.589999974,0.109999999));
  r0.y = r0.y * r0.z;
  r0.z = dot(-v2.xyz, -v2.xyz);
  r0.z = sqrt(r0.z);
  r0.z = 0.015625 * r0.z;
  r0.z = min(1.0, r0.z);
  r1.z = sqrt(r0.z);
  r1.xy = P_cb12[12].zw * v3.xy;
  r0.z = NativeMcDisabledVisibility3D(r1.xyz).x;
  r0.w = NativeMcDisabledVisibility2D(r1.xy).w;
  r1.xy = P_cb12[12].xy * r1.xy;
  r1.xy = ivec2(r1.xy);
  r0.w = -1 + r0.w;
  r0.z = r0.z * r0.w + 1;
  r0.y = r0.y * r0.z;
  r1.zw = vec2(0,0);
  r0.z = texelFetch(P_t10_load,ivec2((r1.xyz).xy),int((r1.xyz).z)).x;
  r0.z = r0.z * P_cb2[0].y + P_cb2[0].x;
  r0.z = 1 / r0.z;
  r0.z = -v0.w + r0.z;
  r0.z = sourceSat(0.5 * r0.z);
  r0.z = 1 + -r0.z;
  r0.z = 1 + -r0.z;
  r0.y = r0.y * r0.z;
  r1.x = 1;
  r1.yz = P_cb13[1].ww;
  r0.xzw = r1.xyz * r0.xxx;
  r0.xzw = P_cb13[1].wxx * r0.xzw;
  r1.x = P_cb13[1].x;
  r1.yz = vec2(0.288691998,0.0733409971);
  r0.xzw = r1.xyz * r0.xzw;
  o0.xyz = r0.xzw * r0.yyy;
  r0.x = sourceSat(P_cb0[97].x);
  o0.w = r0.y * r0.x;
  return;
}

in vec4 Native_TEXCOORD0;
in vec3 Native_TEXCOORD1;
in float Native_TEXCOORD3;
in vec3 Native_TEXCOORD2;
vec4 o0;
layout(location=0) out vec4 Native_SV_TARGET0;
void main(){d2NativePixel(Native_TEXCOORD0,Native_TEXCOORD1,Native_TEXCOORD3,Native_TEXCOORD2,gl_FragCoord,(gl_FrontFacing?1u:0u),o0);Native_SV_TARGET0=o0;}
