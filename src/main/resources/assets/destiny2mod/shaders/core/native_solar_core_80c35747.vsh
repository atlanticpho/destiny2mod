#version 330
uniform vec4 V_cb1[4];
uniform vec4 V_cb12[8];
uniform vec4 V_cb0[122];
float sourceSat(float v){return clamp(v,0.0,1.0);}
vec2 sourceSat(vec2 v){return clamp(v,0.0,1.0);}
vec3 sourceSat(vec3 v){return clamp(v,0.0,1.0);}
vec4 sourceSat(vec4 v){return clamp(v,0.0,1.0);}
float sourceCmp(bool v){return v?-1.0:0.0;}
vec2 sourceCmp(bvec2 v){return mix(vec2(0.0),vec2(-1.0),v);}
vec3 sourceCmp(bvec3 v){return mix(vec3(0.0),vec3(-1.0),v);}
vec4 sourceCmp(bvec4 v){return mix(vec4(0.0),vec4(-1.0),v);}

void d2NativeVertex(vec4 v0,vec4 v1,vec4 v2,vec4 v3,uint v4,uint v5,out vec4 o0,out vec4 o1,out vec4 o2,out vec2 o3,out vec4 o4){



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
  r0.x = int(v4);
  r0.x = 0.5 + r0.x;
  r0.x = r0.x * 0.25 + -0.5;
  r0.x = roundEven(r0.x);
  r0.x = int(r0.x);
  r0.x = float(uint(r0.x) << 2u);
  r0.x = int(-r0.x) + int(v4);
  o0.xy = x1[int(r0.x)].xy;
  r0.xy = x0[int(r0.x)].xy;
  r0.xy = vec2(0,1) + r0.yx;
  r0.xy = v2.yx * r0.xy;
  { float sourceAngle=v1.w; r1.x=sin(sourceAngle); r2.x=cos(sourceAngle); };
  r0.zw = r1.xx * r0.xy;
  r0.y = r0.y * r2.x + -r0.z;
  r0.x = r0.x * r2.x + r0.w;
  r1.xyz = V_cb1[1].zxy * v0.yyy;
  r1.xyz = V_cb1[0].zxy * v0.xxx + r1.xyz;
  r1.xyz = V_cb1[2].zxy * v0.zzz + r1.xyz;
  r0.z = dot(r1.xyz, r1.xyz);
  r0.z = inversesqrt(r0.z);
  r1.xyz = r1.xyz * r0.zzz;
  r0.yzw = r1.yzx * r0.yyy;
  r2.xyz = V_cb1[1].xyz * v1.yyy;
  r2.xyz = V_cb1[0].xyz * v1.xxx + r2.xyz;
  r2.xyz = V_cb1[2].xyz * v1.zzz + r2.xyz;
  r2.xyz = V_cb1[3].xyz + r2.xyz;
  r0.yzw = r0.yzw * vec3(0.699999988,0.699999988,0.699999988) + r2.xyz;
  r2.xyz = V_cb12[7].xyz + -r2.xyz;
  r3.xyz = r2.xyz * r1.xyz;
  r3.xyz = r2.zxy * r1.yzx + -r3.xyz;
  r1.w = dot(r3.xyz, r3.xyz);
  r1.w = inversesqrt(r1.w);
  r3.xyz = r3.xyz * r1.www;
  r4.xyz = r3.zxy * r0.xxx;
  r0.xyz = r4.xyz * vec3(0.699999988,0.699999988,0.699999988) + r0.yzw;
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
  r2.y = r1.w * 0.5 + -1;
  r1.w = 10000 + -r1.w;
  r1.w = sourceSat(min(r2.y, r1.w));
  r1.w = r1.w * r2.x;
  r1.w = V_cb0[10].w * r1.w;
  r1.w = V_cb0[121].x * r1.w;
  r2.x = sourceCmp(0.999000013<v0.w);
  r1.w = (r2.x != 0.0) ? 0 : r1.w;
  o0.z = r1.w;
  r2.xyz = r3.xyz * r1.xyz;
  o1.xyz = r1.zxy * r3.yzx + -r2.xyz;
  o3.xy = v3.xy;
  r1.x = v3.y + v3.x;
  r1.xw = sourceCmp(lessThan(r1.xw,vec2(9.99999997e-007,9.99999997e-007)));
  r1.x = float(int(r1.x) | int(r1.w));
  o4.xyzw = mix(r0.xyzw,vec4(10000,10000,-10000,1),notEqual(r1.xxxx,vec4(0.0)));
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
vec2 o3;
out vec2 Native_TEXCOORD3;
vec4 o4;
uniform vec4 V_inputs[4];
void main(){d2NativeVertex(V_inputs[0],V_inputs[1],V_inputs[2],V_inputs[3],uint(Position.x),uint(gl_InstanceID),o0,o1,o2,o3,o4);Native_TEXCOORD0=o0;Native_TEXCOORD1=o1;Native_TEXCOORD2=o2;Native_TEXCOORD3=o3;gl_Position=o4;gl_Position.z=2.0*gl_Position.z-gl_Position.w;}
