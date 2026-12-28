#version 330
uniform vec4 V_cb1[7];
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

void d2NativeVertex(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec3 v4,vec2 v5,vec3 v6,uint v7,uint v8,out vec4 o0,out vec3 o1,out float p1,out vec4 o2,out vec4 o3,out vec4 o4){

  vec4 r0,r1,r2,r3,r4,r5,r6,r7;
  uvec4 bitmask, uiDest;
  vec4 fDest;

  r0.w = 0;
  r1.z = V_cb1[0].y;
  r1.x = V_cb1[1].y;
  r1.y = V_cb1[2].y;
  r2.y = V_cb1[1].z;
  r2.z = V_cb1[2].z;
  r2.x = V_cb1[0].z;
  r3.y = dot(-V_cb12[6].xyz, V_cb1[0].xyz);
  r3.z = dot(-V_cb12[6].xyz, V_cb1[1].xyz);
  r3.x = dot(-V_cb12[6].xyz, V_cb1[2].xyz);
  r4.xyz = r3.xyz * r2.xyz;
  r2.xyz = r2.zxy * r3.yzx + -r4.xyz;
  r1.w = dot(r2.xyz, r2.xyz);
  r2.w = inversesqrt(r1.w);
  r1.w = sourceCmp(0.00100000005<r1.w);
  r2.xyz = r2.xyz * r2.www;
  r1.xyz = mix(r1.xyz,r2.xyz,notEqual(r1.www,vec3(0.0)));
  r2.xyz = r3.xyz * r1.xyz;
  r2.xyz = r3.zxy * r1.yzx + -r2.xyz;
  r4.x = r3.y;
  r5.x = r3.z;
  r4.z = r2.x;
  r4.y = r1.z;
  r6.xyz = v4.xyz * V_cb1[4].xyz + V_cb1[5].xyz;
  r6.xyz = v2.www * r6.xyz;
  r7.x = dot(r6.xyz, r4.xyz);
  r4.x = dot(v6.xyz, r4.xyz);
  r5.y = r1.x;
  r3.y = r1.y;
  r5.z = r2.y;
  r3.z = r2.z;
  r7.y = dot(r6.xyz, r5.xyz);
  r4.y = dot(v6.xyz, r5.xyz);
  r7.z = dot(r6.xyz, r3.xyz);
  r4.z = dot(v6.xyz, r3.xyz);
  r1.x = 0.5 * v1.w;
  { float sourceAngle=r1.x; r1.x=sin(sourceAngle); r2.x=cos(sourceAngle); };
  r0.xyz = r2.xxx * r7.xyz;
  r1.xyz = vec3(0,1,0) * r1.xxx;
  r3.xyzw = r7.yzxy * -r1.zzyy;
  r5.xyz = -r7.zxy * -r1.yzz + r3.xyz;
  r5.w = -r3.w;
  r0.xyzw = r5.xyzw + r0.xyzw;
  r2.yzw = r1.zzy * r0.yzx;
  r2.yzw = r1.yzz * r0.zxy + -r2.yzw;
  r0.xyz = r2.xxx * r0.xyz + r2.yzw;
  r0.xyz = r0.www * r1.zyz + r0.xyz;
  r0.xyz = v1.xyz + r0.xyz;
  r2.yzw = V_cb1[1].xyz * r0.yyy;
  r0.xyw = V_cb1[0].xyz * r0.xxx + r2.yzw;
  r0.xyz = V_cb1[2].xyz * r0.zzz + r0.xyw;
  r0.xyz = V_cb1[3].xyz + r0.xyz;
  r3.xyzw = V_cb12[1].xyzw * r0.yyyy;
  r3.xyzw = V_cb12[0].xyzw * r0.xxxx + r3.xyzw;
  r3.xyzw = V_cb12[2].xyzw * r0.zzzz + r3.xyzw;
  o2.xyz = V_cb12[7].xyz + -r0.xyz;
  r0.xyzw = V_cb12[3].xyzw + r3.xyzw;
  o0.w = r0.w;
  r1.w = V_cb0[113].x * V_cb0[13].y;
  r2.y = sourceCmp(0.999000013<v0.w);
  r1.w = (r2.y != 0.0) ? 0 : r1.w;
  o0.z = r1.w;
  r1.w = sourceCmp(r1.w<9.99999997e-007);
  o0.xy = v5.xy * V_cb1[6].xy + V_cb1[6].zw;
  r3.xyzw = r4.yzxy * -r1.zzyy;
  r5.xyz = -r4.zxy * -r1.yzz + r3.xyz;
  r4.xyz = r2.xxx * r4.xyz;
  r5.w = -r3.w;
  r4.w = 0;
  r3.xyzw = r5.xyzw + r4.xyzw;
  r2.yzw = r3.yzx * r1.zzy;
  r2.yzw = r1.yzz * r3.zxy + -r2.yzw;
  r2.xyz = r2.xxx * r3.xyz + r2.yzw;
  r1.xyz = r3.www * r1.xyz + r2.xyz;
  r2.xyz = V_cb1[1].xyz * r1.yyy;
  r2.xyz = V_cb1[0].xyz * r1.xxx + r2.xyz;
  o1.xyz = V_cb1[2].xyz * r1.zzz + r2.xyz;
  p1 = v3.y;
  o3.xyz = v2.yzw;
  o3.w = v3.x;
  r1.x = sourceCmp(v3.x<9.99999997e-007);
  r1.x = float(int(r1.x) | int(r1.w));
  o4.xyzw = mix(r0.xyzw,vec4(10000,10000,-10000,1),notEqual(r1.xxxx,vec4(0.0)));
  return;
}

in vec3 Position;
in vec2 UV0;
in vec3 NativeNormal;
vec4 o0;
out vec4 Native_TEXCOORD0;
vec3 o1;
out vec3 Native_TEXCOORD1;
float p1;
out float Native_TEXCOORD4;
vec4 o2;
out vec4 Native_TEXCOORD2;
vec4 o3;
out vec4 Native_TEXCOORD3;
vec4 o4;
uniform vec4 V_inputs[4];
void main(){d2NativeVertex(V_inputs[0],V_inputs[1],V_inputs[2],V_inputs[3],Position,UV0,NativeNormal,uint(gl_VertexID),uint(gl_InstanceID),o0,o1,p1,o2,o3,o4);Native_TEXCOORD0=o0;Native_TEXCOORD1=o1;Native_TEXCOORD4=p1;Native_TEXCOORD2=o2;Native_TEXCOORD3=o3;gl_Position=o4;gl_Position.z=2.0*gl_Position.z-gl_Position.w;}
