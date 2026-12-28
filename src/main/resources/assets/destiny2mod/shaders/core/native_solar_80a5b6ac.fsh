#version 330
uniform vec4 P_cb12[8];
uniform vec4 P_cb0[3];
uniform sampler2D P_t0_s1_s;
float sourceSat(float v){return clamp(v,0.0,1.0);}
vec2 sourceSat(vec2 v){return clamp(v,0.0,1.0);}
vec3 sourceSat(vec3 v){return clamp(v,0.0,1.0);}
vec4 sourceSat(vec4 v){return clamp(v,0.0,1.0);}
float sourceCmp(bool v){return v?-1.0:0.0;}
vec2 sourceCmp(bvec2 v){return mix(vec2(0.0),vec2(-1.0),v);}
vec3 sourceCmp(bvec3 v){return mix(vec3(0.0),vec3(-1.0),v);}
vec4 sourceCmp(bvec4 v){return mix(vec4(0.0),vec4(-1.0),v);}

void d2NativePixel(vec4 v0,vec3 v1,float w1,vec3 v2,vec4 v3,uint v4,out vec4 o0,out vec4 o1){

  vec4 r0,r1;
  uvec4 bitmask, uiDest;
  vec4 fDest;

  r0.xyzw = texture(P_t0_s1_s,v0.xy).xyzw;
  r0.w = sourceSat(w1 * r0.w);
  r0.xyz = vec3(-2.51188652e-007,-2.51188652e-007,-2.51188652e-007) + r0.xyz;
  r0.xyz = vec3(1.00000024,1.00000024,1.00000024) * r0.xyz;
  r0.xyz = max(vec3(0,0,0), r0.xyz);
  r0.xyz = r0.xyz * vec3(2,2,2) + vec3(-1,-1,-1);
  r1.x = -9.99999997e-007 + r0.w;
  r0.w = sourceSat(v0.z * r0.w);
  r1.x = sourceCmp(r1.x<0);
  if (r1.x != 0) discard;
  r1.xyzw = P_cb0[1].xyxy * r0.yyyy;
  r1.xyzw = P_cb0[0].xyxy * r0.xxxx + r1.xyzw;
  r1.xyzw = P_cb0[2].xyxy * r0.zzzz + r1.xyzw;
  r1.xyzw = r1.xyzw * r0.wwww;
  r0.x = sourceCmp(r0.w<0.00100000005);
  o0.xyzw = sourceSat(vec4(1,1,-1,-1) * r1.xyzw);
  r1.x = P_cb12[7].z + -v2.z;
  r1.yzw = vec3(0.300000012,1,0);
  o1.xyzw = mix(r1.xyzw,vec4(0,0,0,0),notEqual(r0.xxxx,vec4(0.0)));
  return;
}

in vec4 Native_TEXCOORD0;
in vec3 Native_TEXCOORD1;
in float Native_TEXCOORD3;
in vec3 Native_TEXCOORD2;
vec4 o0;
layout(location=0) out vec4 Native_SV_TARGET0;
vec4 o1;
layout(location=1) out vec4 Native_SV_TARGET1;
void main(){d2NativePixel(Native_TEXCOORD0,Native_TEXCOORD1,Native_TEXCOORD3,Native_TEXCOORD2,gl_FragCoord,(gl_FrontFacing?1u:0u),o0,o1);Native_SV_TARGET0=o0;Native_SV_TARGET1=o1;}
