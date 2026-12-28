#version 330
// Explicit MC optional visibility adapter, not a native texture.
vec4 NativeMcDisabledVisibility2D(vec2 uv){return vec4(0,0,0,1);}
vec4 NativeMcDisabledVisibility3D(vec3 uv){return vec4(0);}
uniform vec4 P_cb8[8];
uniform vec4 P_cb2[1];
uniform vec4 P_cb12[13];
uniform vec4 P_cb13[2];
uniform vec4 P_cb0[102];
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

void d2NativePixel(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,vec4 v5,uint v6,out vec4 o0){

  vec4 r0,r1,r2,r3;
  uvec4 bitmask, uiDest;
  vec4 fDest;

  r0.zw = vec2(0,0);
  r1.xy = P_cb12[12].zw * v5.xy;
  r2.xy = P_cb12[12].xy * r1.xy;
  r0.xy = ivec2(r2.xy);
  r0.x = texelFetch(P_t10_load,ivec2((r0.xyz).xy),int((r0.xyz).z)).x;
  r0.x = r0.x * P_cb2[0].y + P_cb2[0].x;
  r0.x = 1 / r0.x;
  r0.yz = v0.xy * P_cb0[10].xy + P_cb0[10].zw;
  r0.yz = texture(P_t2_s2_s,r0.yz).xy;
  r0.yz = r0.yz * v3.ww + v0.xy;
  r0.yz = v3.ww * vec2(-0.5,-0.5) + r0.yz;
  r0.yz = r0.yz * P_cb0[9].xy + P_cb0[9].zw;
  r0.yw = texture(P_t0_s2_s,r0.yz).xw;
  r1.w = r0.w * 0.433999985 + v0.w;
  r0.x = -r1.w + r0.x;
  r1.w = 0.0960000008 * r0.w;
  r0.x = sourceSat(r0.x / r1.w);
  r0.x = 1 + -r0.x;
  r0.z = v4.x + r0.x;
  r0.w = sourceSat(v4.w * r0.w);
  r2.xyz = texture(P_t1_s3_s,r0.yz).xyz;
  r0.y = max(0.00100000005, v4.y);
  r0.y = log2(r0.y);
  r0.y = 2.20000005 * r0.y;
  r0.y = exp2(r0.y);
  r2.xyz = r2.xyz + -r0.yyy;
  r0.xy = vec2(1,1) + -r0.xy;
  r0.y = max(9.99999975e-006, r0.y);
  r2.xyz = r2.xyz / r0.yyy;
  r2.xyz = max(vec3(0,0,0), r2.xyz);
  r3.xyz = r2.xyz * r0.www;
  r2.xyz = v3.xyz * r2.xyz;
  r2.xyz = P_cb0[15].xxx * r2.xyz;
  r2.w = sourceSat(v0.z * r0.w);
  r0.yzw = sourceCmp(lessThan(r3.xyz,vec3(9.99999997e-007,9.99999997e-007,9.99999997e-007)));
  r0.y = (r0.z != 0.0) ? r0.y : 0;
  r0.y = (r0.w != 0.0) ? r0.y : 0;
  if (r0.y != 0) discard;
  r0.y = dot(-v2.xyz, -v2.xyz);
  r0.y = sqrt(r0.y);
  r0.y = 0.015625 * r0.y;
  r0.y = min(1.0, r0.y);
  r1.z = sqrt(r0.y);
  r0.y = NativeMcDisabledVisibility3D(r1.xyz).x;
  r0.z = NativeMcDisabledVisibility2D(r1.xy).w;
  r0.z = -1 + r0.z;
  r0.y = r0.y * r0.z + 1;
  r0.z = dot(v1.xyz, v1.xyz);
  r0.z = inversesqrt(r0.z);
  r1.xyz = v1.xyz * r0.zzz;
  r0.z = dot(v2.xyz, v2.xyz);
  r0.z = inversesqrt(r0.z);
  r3.xyz = v2.xyz * r0.zzz;
  r0.z = dot(r3.xyz, r1.xyz);
  r0.z = min(1.0, abs(r0.z));
  r0.z = 1 + -r0.z;
  r0.z = -r0.z * r0.z + 1;
  r0.z = sourceSat(r0.z * -2.65216804 + 2.50629902);
  r1.xyzw = r0.zzzz * vec4(0,-0.265482992,-0.119718,1) + P_cb0[101].xyzw;
  r1.xyzw = r2.xyzw * r1.xyzw;
  r0.y = r1.w * r0.y;
  r1.xyz = P_cb13[1].www * r1.xyz;
  r1.xyz = P_cb13[1].xxx * r1.xyz;
  r1.xyz = P_cb8[7].xyz * r1.xyz;
  r0.x = r0.y * r0.x;
  o0.xyz = r1.xyz * r0.xxx;
  o0.w = 0;
  return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD1;
in vec4 Native_TEXCOORD2;
in vec4 Native_TEXCOORD3;
in vec4 Native_TEXCOORD4;
vec4 o0;
layout(location=0) out vec4 Native_SV_TARGET0;
void main(){d2NativePixel(Native_TEXCOORD0,Native_TEXCOORD1,Native_TEXCOORD2,Native_TEXCOORD3,Native_TEXCOORD4,gl_FragCoord,(gl_FrontFacing?1u:0u),o0);Native_SV_TARGET0=o0;}
