#version 330
// Explicit MC optional visibility adapter, not a native texture.
vec4 NativeMcDisabledVisibility2D(vec2 uv){return vec4(0,0,0,1);}
vec4 NativeMcDisabledVisibility3D(vec3 uv){return vec4(0);}
uniform vec4 P_cb8[8];
uniform vec4 P_cb2[1];
uniform vec4 P_cb12[13];
uniform vec4 P_cb13[2];
uniform vec4 P_cb0[98];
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

void d2NativePixel(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,vec3 v5,vec4 v6,uint v7,out vec4 o0){

  vec4 r0,r1,r2;
  uvec4 bitmask, uiDest;
  vec4 fDest;

  r0.x = texture(P_t2_s2_s,v0.xy).x;
  r0.x = log2(r0.x);
  r0.x = 2.20000005 * r0.x;
  r0.x = exp2(r0.x);
  r0.x = sourceSat(v5.z * r0.x);
  r0.x = sourceSat(v0.z * r0.x);
  r0.y = dot(P_cb8[7].xyz, vec3(0.300000012,0.589999974,0.109999999));
  r0.x = r0.x * r0.y;
  r0.y = dot(-v2.xyz, -v2.xyz);
  r0.y = sqrt(r0.y);
  r0.y = 0.015625 * r0.y;
  r0.y = min(1.0, r0.y);
  r1.z = sqrt(r0.y);
  r1.xy = P_cb12[12].zw * v6.xy;
  r0.y = NativeMcDisabledVisibility3D(r1.xyz).x;
  r0.z = NativeMcDisabledVisibility2D(r1.xy).w;
  r1.xy = P_cb12[12].xy * r1.xy;
  r1.xy = ivec2(r1.xy);
  r0.z = -1 + r0.z;
  r0.y = r0.y * r0.z + 1;
  r0.x = r0.x * r0.y;
  r1.zw = vec2(0,0);
  r0.y = texelFetch(P_t10_load,ivec2((r1.xyz).xy),int((r1.xyz).z)).x;
  r0.y = r0.y * P_cb2[0].y + P_cb2[0].x;
  r0.y = 1 / r0.y;
  r0.y = -v0.w + r0.y;
  r0.y = sourceSat(6.66666651 * r0.y);
  r1.y = 1 + -r0.y;
  r0.y = 1 + -r1.y;
  r0.x = r0.x * r0.y;
  r0.yz = vec2(-0.5,-0.5) + v0.xy;
  r0.w = dot(r0.yz, r0.yz);
  r0.w = r0.w * r0.w;
  r0.w = 50 * r0.w;
  r0.yz = r0.yz * r0.ww + v0.xy;
  r1.zw = v5.xy + r0.zy;
  r2.xy = roundEven(r1.zw);
  r1.zw = -r2.xy + r1.zw;
  r2.xy = abs(r1.zw) * vec2(-16,-16) + vec2(8,8);
  r1.zw = r2.xy * r1.zw;
  r2.xy = abs(r1.zw) * vec2(0.224999994,0.224999994) + vec2(0.774999976,0.774999976);
  r1.zw = r2.xy * r1.zw;
  r0.yz = r1.zw * vec2(0.100000001,0.100000001) + r0.yz;
  r0.yz = r0.yz * v3.xy + v3.zw;
  r1.x = texture(P_t0_s2_s,r0.yz).x;
  r0.yzw = texture(P_t1_s3_s,r1.xy).xyz;
  r0.yzw = vec3(-2.51188652e-007,-2.51188652e-007,-2.51188652e-007) + r0.yzw;
  r0.yzw = vec3(1.00000024,1.00000024,1.00000024) * r0.yzw;
  r0.yzw = max(vec3(0,0,0), r0.yzw);
  r0.yzw = P_cb13[1].www * r0.yzw;
  r0.yzw = P_cb13[1].xxx * r0.yzw;
  r0.yzw = vec3(50,50,50) * r0.yzw;
  o0.xyz = r0.yzw * r0.xxx;
  r0.y = sourceSat(P_cb0[97].x);
  o0.w = r0.x * r0.y;
  return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD1;
in vec4 Native_TEXCOORD2;
in vec4 Native_TEXCOORD3;
in vec4 Native_TEXCOORD4;
in vec3 Native_TEXCOORD5;
vec4 o0;
layout(location=0) out vec4 Native_SV_TARGET0;
void main(){d2NativePixel(Native_TEXCOORD0,Native_TEXCOORD1,Native_TEXCOORD2,Native_TEXCOORD3,Native_TEXCOORD4,Native_TEXCOORD5,gl_FragCoord,(gl_FrontFacing?1u:0u),o0);Native_SV_TARGET0=o0;}
