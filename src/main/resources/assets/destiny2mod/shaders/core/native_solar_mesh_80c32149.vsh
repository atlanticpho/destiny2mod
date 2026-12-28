#version 330
uniform vec4 V_cb1[7];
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

void d2NativeVertex(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,vec3 v5,vec2 v6,vec3 v7,uint v8,uint v9,out vec4 o0,out vec4 o1,out vec4 o2,out vec4 o3,out vec4 o4,out vec4 o5){

  vec4 r0,r1,r2,r3,r4,r5,r6,r7,r8,r9;
  uvec4 bitmask, uiDest;
  vec4 fDest;

  r0.z = V_cb1[0].y;
  r0.x = V_cb1[1].y;
  r0.y = V_cb1[2].y;
  r1.xyz = V_cb1[1].xyz * v1.yyy;
  r1.xyz = V_cb1[0].xyz * v1.xxx + r1.xyz;
  r1.xyz = V_cb1[2].xyz * v1.zzz + r1.xyz;
  r1.xyz = V_cb1[3].xyz + r1.xyz;
  r1.xyz = V_cb12[7].xyz + -r1.xyz;
  r0.w = dot(r1.xyz, r1.xyz);
  r0.w = inversesqrt(r0.w);
  r1.xyz = r1.xyz * r0.www;
  r2.y = dot(r1.xyz, V_cb1[0].xyz);
  r2.z = dot(r1.xyz, V_cb1[1].xyz);
  r2.x = dot(r1.xyz, V_cb1[2].xyz);
  r1.y = V_cb1[1].z;
  r1.z = V_cb1[2].z;
  r1.x = V_cb1[0].z;
  r3.xyz = r1.xyz * r2.xyz;
  r1.xyz = r1.zxy * r2.yzx + -r3.xyz;
  r0.w = dot(r1.xyz, r1.xyz);
  r1.w = inversesqrt(r0.w);
  r0.w = sourceCmp(0.00100000005<r0.w);
  r1.xyz = r1.xyz * r1.www;
  r0.xyz = mix(r0.xyz,r1.xyz,notEqual(r0.www,vec3(0.0)));
  r1.xyz = r2.xyz * r0.xyz;
  r1.xyz = r2.zxy * r0.yzx + -r1.xyz;
  r3.x = r2.y;
  r4.x = r2.z;
  r3.z = r1.x;
  r5.w = 0;
  r0.w = V_cb0[104].x * 3.14100003;
  { float sourceAngle=r0.w; r1.x=sin(sourceAngle); r6.x=cos(sourceAngle); };
  r6.yzw = v5.xyz * V_cb1[4].xyz + V_cb1[5].xyz;
  r5.xyz = r6.xxx * r6.yzw;
  r0.w = dot(V_cb0[105].xyz, V_cb0[105].xyz);
  r0.w = inversesqrt(r0.w);
  r7.xyz = V_cb0[105].xyz * r0.www;
  r7.xyz = r7.xyz * r1.xxx;
  r8.xyz = -r7.yzx * r6.wyz;
  r8.xyz = r6.zwy * -r7.zxy + -r8.xyz;
  r0.w = dot(r6.yzw, -r7.xyz);
  r8.w = -r0.w;
  r5.xyzw = r8.xyzw + r5.xyzw;
  r6.yzw = r7.zxy * r5.yzx;
  r6.yzw = r7.yzx * r5.zxy + -r6.yzw;
  r5.xyz = r6.xxx * r5.xyz + r6.yzw;
  r5.xyz = r5.www * r7.xyz + r5.xyz;
  r5.xyz = v3.www * r5.xyz;
  r3.y = r0.z;
  r8.x = dot(r5.xyz, r3.xyz);
  r4.y = r0.x;
  r2.y = r0.y;
  r4.z = r1.y;
  r2.z = r1.z;
  r8.y = dot(r5.xyz, r4.xyz);
  r8.z = dot(r5.xyz, r2.xyz);
  r0.x = v4.y * 6.28200006 + v1.w;
  r0.x = 0.5 * r0.x;
  { float sourceAngle=r0.x; r0.x=sin(sourceAngle); r1.x=cos(sourceAngle); };
  r5.xyz = r1.xxx * r8.xyz;
  r5.w = 0;
  r0.xyz = vec3(1,0,0) * r0.xxx;
  r9.xyzw = r8.yzxx * -r0.zxzx;
  r8.xyz = -r8.zxy * -r0.zzx + r9.xyz;
  r8.w = -r9.w;
  r5.xyzw = r8.xyzw + r5.xyzw;
  r1.yzw = r5.yzx * r0.zxz;
  r1.yzw = r0.zzx * r5.zxy + -r1.yzw;
  r1.yzw = r1.xxx * r5.xyz + r1.yzw;
  r1.yzw = r5.www * r0.xzz + r1.yzw;
  r1.yzw = v1.xyz + r1.yzw;
  r5.xyz = V_cb1[1].xyz * r1.zzz;
  r5.xyz = V_cb1[0].xyz * r1.yyy + r5.xyz;
  r1.yzw = V_cb1[2].xyz * r1.www + r5.xyz;
  r1.yzw = V_cb1[3].xyz + r1.yzw;
  r5.xyzw = V_cb12[1].xyzw * r1.zzzz;
  r5.xyzw = V_cb12[0].xyzw * r1.yyyy + r5.xyzw;
  r5.xyzw = V_cb12[2].xyzw * r1.wwww + r5.xyzw;
  o2.xyz = V_cb12[7].xyz + -r1.yzw;
  r5.xyzw = V_cb12[3].xyzw + r5.xyzw;
  o0.w = r5.w;
  r0.w = V_cb0[109].x * V_cb0[13].y;
  r1.y = sourceCmp(0.999000013<v0.w);
  r0.w = (r1.y != 0.0) ? 0 : r0.w;
  o0.z = r0.w;
  r0.w = sourceCmp(r0.w<9.99999997e-007);
  o0.xy = v6.xy * V_cb1[6].xy + V_cb1[6].zw;
  r8.xyz = v7.xyz;
  r8.w = 0;
  r1.yzw = v7.zxy * -r7.yzx;
  r9.xyz = v7.yzx * -r7.zxy + -r1.yzw;
  r1.y = dot(v7.xyz, -r7.xyz);
  r9.w = -r1.y;
  r8.xyzw = r6.xxxx * r8.xyzw + r9.xyzw;
  r1.yzw = r8.yzx * r7.zxy;
  r1.yzw = r7.yzx * r8.zxy + -r1.yzw;
  r1.yzw = r6.xxx * r8.xyz + r1.yzw;
  r1.yzw = r8.www * r7.xyz + r1.yzw;
  r3.x = dot(r1.yzw, r3.xyz);
  r3.y = dot(r1.yzw, r4.xyz);
  r3.z = dot(r1.yzw, r2.xyz);
  r2.xyz = r3.xyz * r1.xxx;
  r4.xyzw = r3.yzxx * -r0.zxzx;
  r3.xyz = -r3.zxy * -r0.zzx + r4.xyz;
  r3.w = -r4.w;
  r2.w = 0;
  r2.xyzw = r3.xyzw + r2.xyzw;
  r1.yzw = r2.yzx * r0.zxz;
  r1.yzw = r0.zzx * r2.zxy + -r1.yzw;
  r1.xyz = r1.xxx * r2.xyz + r1.yzw;
  r0.xyz = r2.www * r0.xyz + r1.xyz;
  r1.xyz = V_cb1[1].xyz * r0.yyy;
  r1.xyz = V_cb1[0].xyz * r0.xxx + r1.xyz;
  o1.xyz = V_cb1[2].xyz * r0.zzz + r1.xyz;
  o3.xyz = v2.xyz;
  o3.w = v3.x;
  o4.xyz = v3.yzw;
  o4.w = v4.x;
  r0.x = sourceCmp(v4.x<9.99999997e-007);
  r0.x = float(int(r0.x) | int(r0.w));
  o5.xyzw = mix(r5.xyzw,vec4(10000,10000,-10000,1),notEqual(r0.xxxx,vec4(0.0)));
  return;
}

in vec3 Position;
in vec2 UV0;
in vec3 NativeNormal;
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
uniform vec4 V_inputs[5];
void main(){d2NativeVertex(V_inputs[0],V_inputs[1],V_inputs[2],V_inputs[3],V_inputs[4],Position,UV0,NativeNormal,uint(gl_VertexID),uint(gl_InstanceID),o0,o1,o2,o3,o4,o5);Native_TEXCOORD0=o0;Native_TEXCOORD1=o1;Native_TEXCOORD2=o2;Native_TEXCOORD3=o3;Native_TEXCOORD4=o4;gl_Position=o5;gl_Position.z=2.0*gl_Position.z-gl_Position.w;}
