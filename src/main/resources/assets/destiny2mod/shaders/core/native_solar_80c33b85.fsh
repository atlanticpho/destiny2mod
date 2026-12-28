#version 330
// MC adaptation: optional screen/distance occlusion disabled explicitly.
// Values below are adapter provider values, never generated native textures.
vec4 NativeMcDisabledVisibility2D(vec2 uv){return vec4(0.0,0.0,0.0,1.0);}
vec4 NativeMcDisabledVisibility3D(vec3 uv){return vec4(0.0);}
uniform vec4 P_cb8[8];
uniform vec4 P_cb2[1];
uniform vec4 P_cb12[13];
uniform vec4 P_cb13[2];
uniform vec4 P_cb0[108];
uniform sampler2D P_t3_s2_s;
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

void d2NativePixel(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,vec4 v5,vec4 v6,vec4 v7,vec4 v8,vec3 v9,vec4 v10,uint v11,out vec4 o0){

  vec4 r0,r1,r2,r3;
  uvec4 bitmask, uiDest;
  vec4 fDest;

  r0.xy = v0.xy * v4.xy + v4.zw;
  r0.xy = texture(P_t3_s2_s,r0.xy).xy;
  r0.xy = r0.xy * v7.ww + v0.xy;
  r0.xy = v7.ww * vec2(-0.5,-0.5) + r0.xy;
  r0.z = P_cb0[107].x * v8.y;
  r0.z = floor(r0.z);
  r0.zw = P_cb0[104].xy * r0.zz;
  r0.xy = r0.xy * P_cb0[103].xy + r0.zw;
  r0.x = texture(P_t2_s2_s,r0.xy).x;
  r0.x = log2(r0.x);
  r0.x = 2.20000005 * r0.x;
  r0.x = exp2(r0.x);
  r0.x = sourceSat(r0.x * v9.y + v9.x);
  r0.yz = v0.xy * v3.xy + v3.zw;
  r0.y = texture(P_t0_s2_s,r0.yz).x;
  r1.zw = vec2(0,0);
  r2.xy = P_cb12[12].zw * v10.xy;
  r3.xy = P_cb12[12].xy * r2.xy;
  r1.xy = ivec2(r3.xy);
  r0.w = texelFetch(P_t10_load,ivec2((r1.xyz).xy),int((r1.xyz).z)).x;
  r0.w = r0.w * P_cb2[0].y + P_cb2[0].x;
  r0.w = 1 / r0.w;
  r0.w = -v0.w + r0.w;
  r0.w = sourceSat(uintBitsToFloat(0x7f800000u) * r0.w);
  r0.w = 1 + -r0.w;
  r0.z = v8.z + r0.w;
  r1.xyz = texture(P_t1_s3_s,r0.yz).xyz;
  r0.y = max(0.00100000005, v8.w);
  r0.y = log2(r0.y);
  r0.y = 2.20000005 * r0.y;
  r0.y = exp2(r0.y);
  r1.xyz = r1.xyz + -r0.yyy;
  r0.yw = vec2(1,1) + -r0.yw;
  r0.y = max(9.99999975e-006, r0.y);
  r1.xyz = r1.xyz / r0.yyy;
  r1.xyz = max(vec3(0,0,0), r1.xyz);
  r3.xyz = r1.xyz * r0.xxx;
  r0.x = sourceSat(v0.z * r0.x);
  r3.xyz = sourceCmp(lessThan(r3.xyz,vec3(9.99999997e-007,9.99999997e-007,9.99999997e-007)));
  r0.y = (r3.y != 0.0) ? r3.x : 0;
  r0.y = (r3.z != 0.0) ? r0.y : 0;
  if (r0.y != 0) discard;
  r0.y = dot(-v2.xyz, -v2.xyz);
  r0.y = sqrt(r0.y);
  r0.y = 0.015625 * r0.y;
  r0.y = min(1.0, r0.y);
  r2.z = sqrt(r0.y);
  r0.y = NativeMcDisabledVisibility3D(r2.xyz).x;
  r0.z = NativeMcDisabledVisibility2D(r2.xy).w;
  r0.z = -1 + r0.z;
  r0.y = r0.y * r0.z + 1;
  r0.x = r0.x * r0.y;
  r0.x = r0.x * r0.w;
  r2.x = 1;
  r2.yz = v9.zz;
  r0.yzw = r2.xyz * r1.xyz;
  r1.x = v9.z;
  r1.yz = P_cb13[1].ww;
  r0.yzw = r1.xyz * r0.yzw;
  r0.yzw = P_cb13[1].wxx * r0.yzw;
  r0.y = P_cb13[1].x * r0.y;
  r0.zw = P_cb8[7].yz * r0.zw;
  r1.yz = vec2(0.288691998,0.0733409971) * r0.zw;
  r1.x = P_cb8[7].x * r0.y;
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
in vec4 Native_TEXCOORD8;
in vec3 Native_TEXCOORD9;
vec4 o0;
layout(location=0) out vec4 Native_SV_TARGET0;
void main(){d2NativePixel(Native_TEXCOORD0,Native_TEXCOORD1,Native_TEXCOORD2,Native_TEXCOORD3,Native_TEXCOORD4,Native_TEXCOORD5,Native_TEXCOORD6,Native_TEXCOORD7,Native_TEXCOORD8,Native_TEXCOORD9,gl_FragCoord,(gl_FrontFacing?1u:0u),o0);Native_SV_TARGET0=o0;}
