#version 330
uniform vec4 V_cb1[4];
uniform vec4 V_cb12[8];
uniform vec4 V_cb0[105];
float sourceSat(float v){return clamp(v,0.0,1.0);}
vec2 sourceSat(vec2 v){return clamp(v,0.0,1.0);}
vec3 sourceSat(vec3 v){return clamp(v,0.0,1.0);}
vec4 sourceSat(vec4 v){return clamp(v,0.0,1.0);}
float sourceCmp(bool v){return v?-1.0:0.0;}
vec2 sourceCmp(bvec2 v){return mix(vec2(0.0),vec2(-1.0),v);}
vec3 sourceCmp(bvec3 v){return mix(vec3(0.0),vec3(-1.0),v);}
vec4 sourceCmp(bvec4 v){return mix(vec4(0.0),vec4(-1.0),v);}

void d2NativeVertex(vec4 v0,vec4 v1,vec4 v2,uint v3,uint v4,out vec4 o0,out vec3 o1,out float p1,out vec3 o2,out vec4 o3){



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
  r0.x = int(v3);
  r0.x = 0.5 + r0.x;
  r0.x = r0.x * 0.25 + -0.5;
  r0.x = roundEven(r0.x);
  r0.x = int(r0.x);
  r0.x = float(uint(r0.x) << 2u);
  r0.x = int(-r0.x) + int(v3);
  o0.xy = x1[int(r0.x)].xy;
  r0.xy = x0[int(r0.x)].xy;
  { float sourceAngle=v1.w; r1.x=sin(sourceAngle); r2.x=cos(sourceAngle); };
  r0.zw = r1.xx * -r0.yx;
  r0.y = -r0.y * r2.x + r0.w;
  r0.x = -r0.x * r2.x + -r0.z;
  r1.xyz = V_cb1[1].xyz * v1.yyy;
  r1.xyz = V_cb1[0].xyz * v1.xxx + r1.xyz;
  r1.xyz = V_cb1[2].xyz * v1.zzz + r1.xyz;
  r1.xyz = V_cb1[3].xyz + r1.xyz;
  r0.xzw = r0.xxx * vec3(0,-7,0) + r1.xyz;
  r1.x = V_cb12[7].z + -r1.z;
  r0.xyz = r0.yyy * vec3(7,0,0) + r0.xzw;
  r2.xyzw = V_cb12[1].xyzw * r0.yyyy;
  r2.xyzw = V_cb12[0].xyzw * r0.xxxx + r2.xyzw;
  r2.xyzw = V_cb12[2].xyzw * r0.zzzz + r2.xyzw;
  o2.xyz = V_cb12[7].xyz + -r0.xyz;
  r0.xyzw = V_cb12[3].xyzw + r2.xyzw;
  o0.w = r0.w;
  r1.y = V_cb0[104].x * V_cb0[16].y;
  r1.z = sourceCmp(0.999000013<v0.w);
  r1.y = (r1.z != 0.0) ? 0 : r1.y;
  o0.z = r1.y;
  r1.z = sourceCmp(0<r1.x);
  r1.xy = sourceCmp(lessThan(r1.xy,vec2(0,9.99999997e-007)));
  r1.x = int(-r1.z) + int(r1.x);
  r1.x = int(r1.x);
  o1.xyz = vec3(0,0,1) * r1.xxx;
  p1 = v2.y;
  r1.x = sourceCmp(v2.y<9.99999997e-007);
  r1.x = float(int(r1.x) | int(r1.y));
  o3.xyzw = mix(r0.xyzw,vec4(10000,10000,-10000,1),notEqual(r1.xxxx,vec4(0.0)));
  return;
}

in vec3 Position;
in vec2 UV0;
vec4 o0;
out vec4 Native_TEXCOORD0;
vec3 o1;
out vec3 Native_TEXCOORD1;
float p1;
out float Native_TEXCOORD3;
vec3 o2;
out vec3 Native_TEXCOORD2;
vec4 o3;
uniform vec4 V_inputs[3];
void main(){d2NativeVertex(V_inputs[0],V_inputs[1],V_inputs[2],uint(Position.x),uint(gl_InstanceID),o0,o1,p1,o2,o3);Native_TEXCOORD0=o0;Native_TEXCOORD1=o1;Native_TEXCOORD3=p1;Native_TEXCOORD2=o2;gl_Position=o3; gl_Position.z=2.0*gl_Position.z-gl_Position.w;}
