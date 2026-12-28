#version 330
uniform vec4 V_cb1[4];
uniform vec4 V_cb12[8];
uniform vec4 V_cb0[121];
float sourceSat(float v){return clamp(v,0.0,1.0);}
vec2 sourceSat(vec2 v){return clamp(v,0.0,1.0);}
vec3 sourceSat(vec3 v){return clamp(v,0.0,1.0);}
vec4 sourceSat(vec4 v){return clamp(v,0.0,1.0);}
float sourceCmp(bool v){return v?-1.0:0.0;}
vec2 sourceCmp(bvec2 v){return mix(vec2(0.0),vec2(-1.0),v);}
vec3 sourceCmp(bvec3 v){return mix(vec3(0.0),vec3(-1.0),v);}
vec4 sourceCmp(bvec4 v){return mix(vec4(0.0),vec4(-1.0),v);}

void d2NativeVertex(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,vec4 v5,vec4 v6,vec4 v7,vec4 v8,vec4 v9,uint v10,uint v11,out vec4 o0,out vec4 o1,out vec4 o2,out vec4 o3,out vec4 o4,out vec4 o5,out vec4 o6,out vec4 o7,out vec4 o8,out vec3 o9,out vec4 o10){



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
  r0.x = int(v10);
  r0.x = 0.5 + r0.x;
  r0.x = r0.x * 0.25 + -0.5;
  r0.x = roundEven(r0.x);
  r0.x = int(r0.x);
  r0.x = float(uint(r0.x) << 2u);
  r0.x = int(-r0.x) + int(v10);
  o0.xy = x1[int(r0.x)].xy;
  r0.xy = x0[int(r0.x)].xy;
  r0.z = v8.w * 6.28200006 + v5.z;
  { float sourceAngle=r0.z; r1.x=sin(sourceAngle); r2.x=cos(sourceAngle); };
  r0.zw = r1.xx * r0.yx;
  r0.y = r0.y * r2.x + r0.w;
  r0.x = r0.x * r2.x + -r0.z;
  r0.xzw = V_cb12[4].xyz * r0.xxx;
  r1.xyz = V_cb12[5].xyz * r0.yyy;
  r2.xyz = V_cb1[1].xyz * v3.yyy;
  r2.xyz = V_cb1[0].xyz * v3.xxx + r2.xyz;
  r2.xyz = V_cb1[2].xyz * v3.zzz + r2.xyz;
  r2.xyz = V_cb1[3].xyz + r2.xyz;
  r0.xyz = r0.xzw * vec3(0.100000001,0.100000001,0.100000001) + r2.xyz;
  r2.xyz = V_cb12[7].xyz + -r2.xyz;
  r0.xyz = r1.xyz * vec3(0.100000001,0.100000001,0.100000001) + r0.xyz;
  r0.w = dot(r2.xyz, r2.xyz);
  r0.w = inversesqrt(r0.w);
  r1.xyz = r2.xyz * r0.www;
  r0.xyz = r1.xyz * vec3(0.119999997,0.119999997,0.119999997) + r0.xyz;
  r1.xyzw = V_cb12[1].xyzw * r0.yyyy;
  r1.xyzw = V_cb12[0].xyzw * r0.xxxx + r1.xyzw;
  r1.xyzw = V_cb12[2].xyzw * r0.zzzz + r1.xyzw;
  o2.xyz = V_cb12[7].xyz + -r0.xyz;
  r0.xyzw = V_cb12[3].xyzw + r1.xyzw;
  o0.w = r0.w;
  r1.x = V_cb0[120].x * V_cb0[9].y;
  r1.y = sourceCmp(0.999000013<v3.w);
  r1.x = (r1.y != 0.0) ? 0 : r1.x;
  o0.z = r1.x;
  o1.xyz = V_cb12[6].xyz;
  o3.xyzw = v0.xyzw;
  o4.xyzw = v1.xyzw;
  o5.xyzw = v4.xyzw;
  o6.xy = v5.xy;
  o6.z = v2.w;
  o6.w = v6.x;
  o7.xyz = v6.yzw;
  o7.w = v7.x;
  o8.x = 0;
  o8.yzw = v7.yzw;
  o9.xyz = v8.xyz;
  r1.y = v8.y + v8.x;
  r1.xy = sourceCmp(lessThan(r1.xy,vec2(9.99999997e-007,9.99999997e-007)));
  r1.x = float(int(r1.y) | int(r1.x));
  o10.xyzw = mix(r0.xyzw,vec4(10000,10000,-10000,1),notEqual(r1.xxxx,vec4(0.0)));
  return;
}

in vec3 Position;
in vec2 UV0;
vec4 o0;
out vec4 Native_TEXCOORD0;
vec4 o1;
out vec4 Native_TEXCOORD1;
vec4 o2;
out vec4 Native_TEXCOORD2;
vec4 o3;
out vec4 Native_TEXCOORD3;
vec4 o4;
out vec4 Native_TEXCOORD4;
vec4 o5;
out vec4 Native_TEXCOORD5;
vec4 o6;
out vec4 Native_TEXCOORD6;
vec4 o7;
out vec4 Native_TEXCOORD7;
vec4 o8;
out vec4 Native_TEXCOORD8;
vec3 o9;
out vec3 Native_TEXCOORD9;
vec4 o10;
uniform vec4 V_inputs[10];
void main(){d2NativeVertex(V_inputs[0],V_inputs[1],V_inputs[2],V_inputs[3],V_inputs[4],V_inputs[5],V_inputs[6],V_inputs[7],V_inputs[8],V_inputs[9],uint(Position.x),uint(gl_InstanceID),o0,o1,o2,o3,o4,o5,o6,o7,o8,o9,o10);Native_TEXCOORD0=o0;Native_TEXCOORD1=o1;Native_TEXCOORD2=o2;Native_TEXCOORD3=o3;Native_TEXCOORD4=o4;Native_TEXCOORD5=o5;Native_TEXCOORD6=o6;Native_TEXCOORD7=o7;Native_TEXCOORD8=o8;Native_TEXCOORD9=o9;gl_Position=o10; gl_Position.z=2.0*gl_Position.z-gl_Position.w;}
