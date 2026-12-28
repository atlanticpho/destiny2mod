#version 330
uniform vec4 V_cb1[4];
uniform vec4 V_cb12[8];
uniform vec4 V_cb0[114];
float sourceSat(float v){return clamp(v,0.0,1.0);}
vec2 sourceSat(vec2 v){return clamp(v,0.0,1.0);}
vec3 sourceSat(vec3 v){return clamp(v,0.0,1.0);}
vec4 sourceSat(vec4 v){return clamp(v,0.0,1.0);}
float sourceCmp(bool v){return v?-1.0:0.0;}
vec2 sourceCmp(bvec2 v){return mix(vec2(0.0),vec2(-1.0),v);}
vec3 sourceCmp(bvec3 v){return mix(vec3(0.0),vec3(-1.0),v);}
vec4 sourceCmp(bvec4 v){return mix(vec4(0.0),vec4(-1.0),v);}

void d2NativeVertex(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,vec4 v5,vec4 v6,uint v7,uint v8,out vec4 o0,out vec3 o1,out float p1,out vec4 o2,out vec4 o3,out vec4 o4,out vec4 o5,out vec4 o6){



  vec4 r0,r1,r2;
  uvec4 bitmask, uiDest;
  vec4 fDest;

  vec4 x0[4];
  vec4 x1[4];
  x0[0].xy = vec2(-1,1);
  x0[1].xy = vec2(-1,-1);
  x0[2].xy = vec2(1,1);
  x0[3].xy = vec2(1,-1);
  x1[0].xy = vec2(0,0);
  x1[1].xy = vec2(0,1);
  x1[2].xy = vec2(1,0);
  x1[3].xy = vec2(1,1);
  r0.x = int(v7);
  r0.x = 0.5 + r0.x;
  r0.x = r0.x * 0.25 + -0.5;
  r0.x = roundEven(r0.x);
  r0.x = int(r0.x);
  r0.x = float(uint(r0.x) << 2u);
  r0.x = int(-r0.x) + int(v7);
  o0.xy = x1[int(r0.x)].xy;
  r0.xy = x0[int(r0.x)].xy;
  r0.z = v5.z * 6.28200006 + v2.w;
  { float sourceAngle=r0.z; r1.x=sin(sourceAngle); r2.x=cos(sourceAngle); };
  r0.zw = r1.xx * r0.yx;
  r0.y = r0.y * r2.x + r0.w;
  r0.x = r0.x * r2.x + -r0.z;
  r1.xyz = V_cb1[1].xyz * v2.yyy;
  r1.xyz = V_cb1[0].xyz * v2.xxx + r1.xyz;
  r1.xyz = V_cb1[2].xyz * v2.zzz + r1.xyz;
  r1.xyz = V_cb1[3].xyz + r1.xyz;
  r2.xyz = V_cb12[4].xyz * v4.www;
  r0.xzw = r2.xyz * r0.xxx + r1.xyz;
  r1.xyz = V_cb12[7].xyz + -r1.xyz;
  r2.xyz = V_cb12[5].xyz * v4.www;
  r0.xyz = r2.xyz * r0.yyy + r0.xzw;
  r0.w = dot(r1.xyz, r1.xyz);
  r1.w = inversesqrt(r0.w);
  r0.w = sqrt(r0.w);
  r1.xyz = r1.xyz * r1.www;
  r1.w = 0.25 * v4.w;
  r0.xyz = r1.xyz * r1.www + r0.xyz;
  r1.xyzw = V_cb12[1].xyzw * r0.yyyy;
  r1.xyzw = V_cb12[0].xyzw * r0.xxxx + r1.xyzw;
  r1.xyzw = V_cb12[2].xyzw * r0.zzzz + r1.xyzw;
  o2.xyz = V_cb12[7].xyz + -r0.xyz;
  r1.xyzw = V_cb12[3].xyzw + r1.xyzw;
  o0.w = r1.w;
  r0.x = 999.999939 * r0.w;
  r0.y = 10000 + -r0.w;
  r0.x = sourceSat(min(r0.x, r0.y));
  r0.x = V_cb0[9].y * r0.x;
  r0.x = V_cb0[113].x * r0.x;
  r0.y = sourceCmp(0.999000013<v1.w);
  r0.x = (r0.y != 0.0) ? 0 : r0.x;
  o0.z = r0.x;
  r0.x = sourceCmp(r0.x<9.99999997e-007);
  o1.xyz = V_cb12[6].xyz;
  p1 = v5.y;
  o3.xyzw = v0.xyzw;
  o4.xyz = v3.xyz;
  o4.w = v4.z;
  o5.xyz = v4.xyw;
  o5.w = v5.x;
  r0.y = sourceCmp(v5.x<9.99999997e-007);
  r0.x = float(int(r0.y) | int(r0.x));
  o6.xyzw = mix(r1.xyzw,vec4(10000,10000,-10000,1),notEqual(r0.xxxx,vec4(0.0)));
  return;
}

in vec3 Position;
in vec2 UV0;
vec4 o0;
out vec4 Native_TEXCOORD0;
vec3 o1;
out vec3 Native_TEXCOORD1;
float p1;
out float Native_TEXCOORD6;
vec4 o2;
out vec4 Native_TEXCOORD2;
vec4 o3;
out vec4 Native_TEXCOORD3;
vec4 o4;
out vec4 Native_TEXCOORD4;
vec4 o5;
out vec4 Native_TEXCOORD5;
vec4 o6;
uniform vec4 V_inputs[7];
void main(){d2NativeVertex(V_inputs[0],V_inputs[1],V_inputs[2],V_inputs[3],V_inputs[4],V_inputs[5],V_inputs[6],uint(Position.x),uint(gl_InstanceID),o0,o1,p1,o2,o3,o4,o5,o6);Native_TEXCOORD0=o0;Native_TEXCOORD1=o1;Native_TEXCOORD6=p1;Native_TEXCOORD2=o2;Native_TEXCOORD3=o3;Native_TEXCOORD4=o4;Native_TEXCOORD5=o5;gl_Position=o6; gl_Position.z=2.0*gl_Position.z-gl_Position.w;}
