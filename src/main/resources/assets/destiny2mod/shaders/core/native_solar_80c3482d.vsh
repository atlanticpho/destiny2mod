#version 330
uniform vec4 V_cb1[4];
uniform vec4 V_cb12[8];
uniform vec4 V_cb0[110];
float sourceSat(float v){return clamp(v,0.0,1.0);}
vec2 sourceSat(vec2 v){return clamp(v,0.0,1.0);}
vec3 sourceSat(vec3 v){return clamp(v,0.0,1.0);}
vec4 sourceSat(vec4 v){return clamp(v,0.0,1.0);}
float sourceCmp(bool v){return v?-1.0:0.0;}
vec2 sourceCmp(bvec2 v){return mix(vec2(0.0),vec2(-1.0),v);}
vec3 sourceCmp(bvec3 v){return mix(vec3(0.0),vec3(-1.0),v);}
vec4 sourceCmp(bvec4 v){return mix(vec4(0.0),vec4(-1.0),v);}

void d2NativeVertex(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,vec4 v5,vec4 v6,uint v7,uint v8,out vec4 o0,out vec4 o1,out vec4 o2,out vec4 o3,out vec4 o4,out vec3 o5,out vec4 o6){



  vec4 r0,r1,r2,r3,r4;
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
  r0.xy = vec2(0,0.699999988) + r0.yx;
  r0.xy = v3.yx * r0.xy;
  { float sourceAngle=v2.w; r1.x=sin(sourceAngle); r2.x=cos(sourceAngle); };
  r0.zw = r1.xx * r0.xy;
  r0.y = r0.y * r2.x + -r0.z;
  r0.x = r0.x * r2.x + r0.w;
  r1.xyz = V_cb1[1].zxy * v1.yyy;
  r1.xyz = V_cb1[0].zxy * v1.xxx + r1.xyz;
  r1.xyz = V_cb1[2].zxy * v1.zzz + r1.xyz;
  r0.z = dot(r1.xyz, r1.xyz);
  r0.z = inversesqrt(r0.z);
  r1.xyz = r1.xyz * r0.zzz;
  r0.yzw = r1.yzx * r0.yyy;
  r2.xyz = V_cb1[1].xyz * v2.yyy;
  r2.xyz = V_cb1[0].xyz * v2.xxx + r2.xyz;
  r2.xyz = V_cb1[2].xyz * v2.zzz + r2.xyz;
  r2.xyz = V_cb1[3].xyz + r2.xyz;
  r0.yzw = r0.yzw * vec3(0.25,0.25,0.25) + r2.xyz;
  r2.xyz = V_cb12[7].xyz + -r2.xyz;
  r3.xyz = r2.xyz * r1.xyz;
  r3.xyz = r2.zxy * r1.yzx + -r3.xyz;
  r1.w = dot(r3.xyz, r3.xyz);
  r1.w = inversesqrt(r1.w);
  r3.xyz = r3.xyz * r1.www;
  r4.xyz = r3.zxy * r0.xxx;
  r0.xyz = r4.xyz * vec3(0.25,0.25,0.25) + r0.yzw;
  r4.xyzw = V_cb12[1].xyzw * r0.yyyy;
  r4.xyzw = V_cb12[0].xyzw * r0.xxxx + r4.xyzw;
  r4.xyzw = V_cb12[2].xyzw * r0.zzzz + r4.xyzw;
  o2.xyz = V_cb12[7].xyz + -r0.xyz;
  r0.xyzw = V_cb12[3].xyzw + r4.xyzw;
  o0.w = r0.w;
  r1.w = dot(r2.xyz, r2.xyz);
  r2.w = inversesqrt(r1.w);
  r1.w = sqrt(r1.w);
  r2.xyz = r2.xyz * r2.www;
  r2.x = dot(r2.zxy, r1.xyz);
  r2.x = -0.965925813 + abs(r2.x);
  r2.x = sourceSat(-16.7734413 * r2.x);
  r2.y = r1.w * 0.200000003 + -1;
  r1.w = 10000 + -r1.w;
  r1.w = sourceSat(min(r2.y, r1.w));
  r1.w = r1.w * r2.x;
  r1.w = V_cb0[9].y * r1.w;
  r1.w = V_cb0[109].x * r1.w;
  r2.x = sourceCmp(0.999000013<v1.w);
  r1.w = (r2.x != 0.0) ? 0 : r1.w;
  o0.z = r1.w;
  r2.xyz = r3.xyz * r1.xyz;
  o1.xyz = r1.zxy * r3.yzx + -r2.xyz;
  o3.xyzw = v0.xyzw;
  o4.xyzw = v4.xyzw;
  o5.xyz = v5.xyz;
  r1.x = v5.y + v5.x;
  r1.xw = sourceCmp(lessThan(r1.xw,vec2(9.99999997e-007,9.99999997e-007)));
  r1.x = float(int(r1.x) | int(r1.w));
  o6.xyzw = mix(r0.xyzw,vec4(10000,10000,-10000,1),notEqual(r1.xxxx,vec4(0.0)));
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
vec3 o5;
out vec3 Native_TEXCOORD5;
vec4 o6;
uniform vec4 V_inputs[7];
void main(){d2NativeVertex(V_inputs[0],V_inputs[1],V_inputs[2],V_inputs[3],V_inputs[4],V_inputs[5],V_inputs[6],uint(Position.x),uint(gl_InstanceID),o0,o1,o2,o3,o4,o5,o6);Native_TEXCOORD0=o0;Native_TEXCOORD1=o1;Native_TEXCOORD2=o2;Native_TEXCOORD3=o3;Native_TEXCOORD4=o4;Native_TEXCOORD5=o5;gl_Position=o6; gl_Position.z=2.0*gl_Position.z-gl_Position.w;}
