#version 430
uniform vec4 C_cb0[4];
uniform sampler2D C_t4_s1;

float sourceMin(float a,float b){if(isnan(a))return b;if(isnan(b))return a;return a<b?a:b;}
float sourceMax(float a,float b){if(isnan(a))return b;if(isnan(b))return a;return a>=b?a:b;}
vec4 sourceMin(vec4 a,vec4 b){return vec4(sourceMin(a.x,b.x),sourceMin(a.y,b.y),sourceMin(a.z,b.z),sourceMin(a.w,b.w));}
vec4 sourceMax(vec4 a,vec4 b){return vec4(sourceMax(a.x,b.x),sourceMax(a.y,b.y),sourceMax(a.z,b.z),sourceMax(a.w,b.w));}
vec4 sourceSat(vec4 a){return sourceMin(vec4(1.0),sourceMax(vec4(0.0),a));}
int sourceFtoi(float a){if(isnan(a))return 0;if(a>=2147483648.0)return 2147483647;if(a<=-2147483648.0)return (-2147483647-1);return int(a);}
ivec4 sourceFtoi(vec4 a){return ivec4(sourceFtoi(a.x),sourceFtoi(a.y),sourceFtoi(a.z),sourceFtoi(a.w));}

void d2SourcePixel(vec4 v0,out vec4 o0){
vec4 r0,r1,r2,r3,r4;
vec4 nativeValue0=((v0).xyxx)*((C_cb0[3]).zwzz);r0.xy=nativeValue0.xy;
vec4 nativeValue1=fma(-((v0).xyxx),(C_cb0[3]).zwzz,(C_cb0[1]).xyxx);r1.xy=nativeValue1.xy;
vec4 nativeValue2=((r1).xyxx)*((C_cb0[1]).zzzz);r1.xy=nativeValue2.xy;
vec4 nativeValue3=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r1).xyxx);r2.xy=nativeValue3.xy;
vec4 nativeValue4=uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u));r2.z=nativeValue4.z;
vec4 nativeValue5=uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u));r0.z=nativeValue5.z;
vec4 nativeValue6=(-((r0).xyzx))*((r2).xyzx);r3.xyz=nativeValue6.xyz;
vec4 nativeValue7=(-((r0).xyzx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)));r4.xyz=nativeValue7.xyz;
vec4 nativeValue8=((r2).xyzx)*((r4).xyzx);r2.xyz=nativeValue8.xyz;
vec4 nativeValue9=sourceMax((r3).xyzx,(r2).xyzx);r2.xyz=nativeValue9.xyz;
vec4 nativeValue10=sourceMin((r2).yyyz,(r2).xxxx);r0.zw=nativeValue10.zw;
vec4 nativeValue11=sourceMin((r0).wwww,(r0).zzzz);r0.z=nativeValue11.z;
vec4 nativeValue12=fma((r0).zzzz,(r1).xxxy,(r0).xxxy);r0.zw=nativeValue12.zw;
vec4 nativeValue13=fma((v0).xyxx,(C_cb0[3]).zwzz,-((r0).zwzz));r1.xy=nativeValue13.xy;
vec4 nativeValue14=fma((r1).xxxy,(C_cb0[2]).zzzz,(r0).zzzw);r0.zw=nativeValue14.zw;
vec4 nativeValue15=fma(-((v0).xxxy),(C_cb0[3]).zzzw,(r0).zzzw);r0.zw=nativeValue15.zw;
vec4 nativeValue16=vec4(dot(((r0).zwzz).xy,((r0).zwzz).xy));r1.x=nativeValue16.x;
vec4 nativeValue17=sqrt((r1).xxxx);r1.x=nativeValue17.x;
vec4 nativeValue18=((r1).xxxx)*(uintBitsToFloat(uvec4(0x3e000000u,0x3e000000u,0x3e000000u,0x3e000000u)));r1.y=nativeValue18.y;
vec4 nativeValue19=((r0).zzzw)/((r1).xxxx);r0.zw=nativeValue19.zw;
vec4 nativeValue20=(-((C_cb0[2]).xxxx))+((C_cb0[2]).yyyy);r1.x=nativeValue20.x;
vec4 nativeValue21=sourceMin((r1).yyyy,(C_cb0[2]).wwww);r1.y=nativeValue21.y;
vec4 nativeValue22=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.xyzw=nativeValue22.xyzw;
vec4 nativeValue23=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.zw=nativeValue23.zw;
for(;;){
vec4 nativeValue24=uintBitsToFloat(uvec4(greaterThanEqual(floatBitsToUint((r1).wwww),floatBitsToUint(uintBitsToFloat(uvec4(0x00000009u,0x00000009u,0x00000009u,0x00000009u)))))*0xffffffffu);r3.x=nativeValue24.x;
if(floatBitsToUint((r3).xxxx).x!=0u)break;
vec4 nativeValue25=((r1).zzzz)+(-((C_cb0[2]).xxxx));r3.x=nativeValue25.x;
vec4 nativeValue26=sourceSat(((r3).xxxx)/((r1).xxxx));r3.x=nativeValue26.x;
vec4 nativeValue27=(-((r3).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r3.x=nativeValue27.x;
vec4 nativeValue28=fma((r0).zzwz,(r1).zzzz,(r0).xxyx);r3.yz=nativeValue28.yz;
vec4 nativeValue29=texture(C_t4_s1,((r3).yzyy).xy).xyzw;r4.xyzw=nativeValue29.xyzw;
vec4 nativeValue30=fma((r3).xxxx,(r4).xyzw,(r2).xyzw);r2.xyzw=nativeValue30.xyzw;
vec4 nativeValue31=((r1).yyyy)+((r1).zzzz);r1.z=nativeValue31.z;
vec4 nativeValue32=uintBitsToFloat((floatBitsToUint((r1).wwww))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000001u,0x00000001u,0x00000001u)))));r1.w=nativeValue32.w;
}
vec4 nativeValue33=((r2).xyzw)*((C_cb0[1]).wwww);o0.xyzw=nativeValue33.xyzw;
return;
}

layout(location=0) out vec4 Native_SV_TARGET0;
void main(){vec4 o0;d2SourcePixel(gl_FragCoord,o0);Native_SV_TARGET0=o0;}
