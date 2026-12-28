#version 430
layout(local_size_x=64,local_size_y=1,local_size_z=1)in;
uniform vec4 C_cb0[148];
uniform vec4 C_cb9[64];
uniform vec4 C_cb10[1];
layout(std430,binding=0)writeonly buffer OriginalUav_u0{vec4 nativeU_u0[];};
uniform samplerBuffer C_t0_load;uniform vec4 C_t0_outOfBounds;
vec4 sourceLoad_t0(uvec4 address){if(address.x>=uint(textureSize(C_t0_load)))return C_t0_outOfBounds;return texelFetch(C_t0_load,int(address.x));}

float sourceMin(float a,float b){if(isnan(a))return b;if(isnan(b))return a;return a<b?a:b;}
float sourceMax(float a,float b){if(isnan(a))return b;if(isnan(b))return a;return a>=b?a:b;}
vec4 sourceMin(vec4 a,vec4 b){return vec4(sourceMin(a.x,b.x),sourceMin(a.y,b.y),sourceMin(a.z,b.z),sourceMin(a.w,b.w));}
vec4 sourceMax(vec4 a,vec4 b){return vec4(sourceMax(a.x,b.x),sourceMax(a.y,b.y),sourceMax(a.z,b.z),sourceMax(a.w,b.w));}
vec4 sourceSat(vec4 a){return sourceMin(vec4(1.0),sourceMax(vec4(0.0),a));}
int sourceFtoi(float a){if(isnan(a))return 0;if(a>=2147483648.0)return 2147483647;if(a<=-2147483648.0)return (-2147483647-1);return int(a);}
ivec4 sourceFtoi(vec4 a){return ivec4(sourceFtoi(a.x),sourceFtoi(a.y),sourceFtoi(a.z),sourceFtoi(a.w));}
uint sourceFtou(float a){if(isnan(a)||a<=0.0)return 0u;if(a>=4294967296.0)return 0xffffffffu;return uint(a);}
uvec4 sourceFtou(vec4 a){return uvec4(sourceFtou(a.x),sourceFtou(a.y),sourceFtou(a.z),sourceFtou(a.w));}
uint sourceUdiv(uint a,uint b){return b==0u?0xffffffffu:a/b;}
uint sourceUrem(uint a,uint b){return b==0u?0xffffffffu:a%b;}
uvec4 sourceUdiv(uvec4 a,uvec4 b){return uvec4(sourceUdiv(a.x,b.x),sourceUdiv(a.y,b.y),sourceUdiv(a.z,b.z),sourceUdiv(a.w,b.w));}
uvec4 sourceUrem(uvec4 a,uvec4 b){return uvec4(sourceUrem(a.x,b.x),sourceUrem(a.y,b.y),sourceUrem(a.z,b.z),sourceUrem(a.w,b.w));}
uint sourceBfi(uint width,uint offset,uint insertValue,uint original){width&=31u;offset&=31u;uint mask=width==0u?0u:((1u<<width)-1u)<<offset;return (original&~mask)|((insertValue<<offset)&mask);}
uvec4 sourceBfi(uvec4 w,uvec4 o,uvec4 i,uvec4 b){return uvec4(sourceBfi(w.x,o.x,i.x,b.x),sourceBfi(w.y,o.y,i.y,b.y),sourceBfi(w.z,o.z,i.z,b.z),sourceBfi(w.w,o.w,i.w,b.w));}

void d2SourceCompute(){
vec4 r0,r1,r2,r3,r4,r5,r6,r7,r8;
vec4 nativeValue0=(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)))+((C_cb0[89]).xxxx);r0.x=nativeValue0.x;
vec4 nativeValue1=uintBitsToFloat(sourceFtou((r0).xxxx));r0.x=nativeValue1.x;
vec4 nativeValue2=uintBitsToFloat(uvec4(lessThan(floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx),floatBitsToUint((r0).xxxx)))*0xffffffffu);r0.x=nativeValue2.x;
if(floatBitsToUint((r0).xxxx).x!=0u){
vec4 nativeValue3=uintBitsToFloat(sourceFtou((C_cb0[91]).xxxx));r0.x=nativeValue3.x;
vec4 nativeValue4=uintBitsToFloat(sourceFtou((C_cb0[90]).xxxx));r0.y=nativeValue4.y;
vec4 nativeValue5=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000003u,0x00000003u,0x00000003u,0x00000003u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).yyyy));r0.y=nativeValue5.y;
vec4 nativeValue6=sourceLoad_t0(floatBitsToUint((r0).yyyy)).xyzw;r1.xyzw=nativeValue6.xyzw;
vec4 nativeValue7=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000001u,0x00000002u,0x00000000u)))));r0.yz=nativeValue7.yz;
vec4 nativeValue8=sourceLoad_t0(floatBitsToUint((r0).yyyy)).xyzw;r2.xyzw=nativeValue8.xyzw;
vec4 nativeValue9=sourceLoad_t0(floatBitsToUint((r0).zzzz)).xyzw;r3.xyzw=nativeValue9.xyzw;
vec4 nativeValue10=(uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)))+((C_cb10[0]).xxxx);r0.y=nativeValue10.y;
vec4 nativeValue11=intBitsToFloat(sourceFtoi((r0).yyyy));r0.y=nativeValue11.y;
vec4 nativeValue12=(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x42c80000u,0xc0a00000u)))*((C_cb0[22]).xxxx);r0.zw=nativeValue12.zw;
vec4 nativeValue13=fma((C_cb0[22]).xxxx,uintBitsToFloat(uvec4(0x3fc4ec4fu,0x3fc4ec4fu,0x3fc4ec4fu,0x3fc4ec4fu)),(r1).wwww);r4.w=nativeValue13.w;
vec4 nativeValue14=(uintBitsToFloat(uvec4(0x3f800000u,0xbf800000u,0x3f800000u,0x00000000u)))*((C_cb9[int(floatBitsToInt(r0).y)+32]).zywz);r5.xyz=nativeValue14.xyz;
vec4 nativeValue15=((r5).xyzx)*((C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz);r5.xyz=nativeValue15.xyz;
vec4 nativeValue16=(uintBitsToFloat(uvec4(0xbf800000u,0x3f800000u,0x3f800000u,0x00000000u)))*((C_cb9[int(floatBitsToInt(r0).y)+32]).ywzy);r6.xyz=nativeValue16.xyz;
vec4 nativeValue17=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy,(r6).xyzx,-((r5).xyzx));r5.xyz=nativeValue17.xyz;
vec4 nativeValue18=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0xbf800000u,0x00000000u)))*((C_cb9[int(floatBitsToInt(r0).y)+32]).wzyw);r6.xyz=nativeValue18.xyz;
vec4 nativeValue19=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r6).xyzx,(r5).xyzx);r5.xyz=nativeValue19.xyz;
vec4 nativeValue20=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).xxxx,(C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx,(r5).xyzx);r5.xyz=nativeValue20.xyz;
vec4 nativeValue21=((r5).yyyy)*((C_cb0[26]).zxyz);r6.xyz=nativeValue21.xyz;
vec4 nativeValue22=fma((C_cb0[25]).zxzy,(r5).xxxx,(r6).xyxz);r5.xyw=nativeValue22.xyw;
vec4 nativeValue23=fma((C_cb0[27]).zxyz,(r5).zzzz,(r5).xywx);r5.xyz=nativeValue23.xyz;
vec4 nativeValue24=((C_cb0[26]).yzxy)*((C_cb9[int(floatBitsToInt(r0).y)+0]).yyyy);r6.xyz=nativeValue24.xyz;
vec4 nativeValue25=fma((C_cb0[25]).yzxy,(C_cb9[int(floatBitsToInt(r0).y)+0]).xxxx,(r6).xyzx);r6.xyz=nativeValue25.xyz;
vec4 nativeValue26=fma((C_cb0[27]).yzxy,(C_cb9[int(floatBitsToInt(r0).y)+0]).zzzz,(r6).xyzx);r6.xyz=nativeValue26.xyz;
vec4 nativeValue27=((r6).xyzx)+((C_cb0[28]).yzxy);r6.xyz=nativeValue27.xyz;
vec4 nativeValue28=((r2).yzxy)+(-((r6).xyzx));r6.xyz=nativeValue28.xyz;
vec4 nativeValue29=vec4(dot(((r6).xyzx).xyz,((r6).xyzx).xyz));r0.y=nativeValue29.y;
vec4 nativeValue30=sqrt((r0).yyyy);r0.y=nativeValue30.y;
vec4 nativeValue31=((r0).yyyy)+(uintBitsToFloat(uvec4(0xbdcccccdu,0xbdcccccdu,0xbdcccccdu,0xbdcccccdu)));r0.y=nativeValue31.y;
vec4 nativeValue32=vec4(dot((-((r6).xyzx)).xyz,(-((r6).xyzx)).xyz));r1.w=nativeValue32.w;
vec4 nativeValue33=inversesqrt((r1).wwww);r1.w=nativeValue33.w;
vec4 nativeValue34=((r1).wwww)*(-((r6).zxyz));r7.xyz=nativeValue34.xyz;
vec4 nativeValue35=((r0).zzzz)*((r7).xyzx);r7.xyz=nativeValue35.xyz;
vec4 nativeValue36=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),(r0).yyyy))*0xffffffffu);r0.z=nativeValue36.z;
vec4 nativeValue37=uintBitsToFloat(uvec4(lessThan((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r0.y=nativeValue37.y;
vec4 nativeValue38=uintBitsToFloat(((uvec4(0u)-floatBitsToUint((r0).zzzz)))+(floatBitsToUint((r0).yyyy)));r0.y=nativeValue38.y;
vec4 nativeValue39=vec4(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r0).yyyy))));r0.y=nativeValue39.y;
vec4 nativeValue40=((r5).xyzx)*((r6).xyzx);r8.xyz=nativeValue40.xyz;
vec4 nativeValue41=fma((r5).zxyz,(r6).yzxy,-((r8).xyzx));r5.xyz=nativeValue41.xyz;
vec4 nativeValue42=vec4(dot(((r5).xyzx).xyz,((r5).xyzx).xyz));r0.z=nativeValue42.z;
vec4 nativeValue43=inversesqrt((r0).zzzz);r0.z=nativeValue43.z;
vec4 nativeValue44=((r0).zzzz)*((r5).xyzx);r5.xyz=nativeValue44.xyz;
vec4 nativeValue45=((r0).wwww)*((r5).xyzx);r5.xyz=nativeValue45.xyz;
vec4 nativeValue46=fma((r7).xxyz,(r0).yyyy,(r5).xxyz);r0.yzw=nativeValue46.yzw;
vec4 nativeValue47=((r0).yyzw)+((r1).xxyz);r0.yzw=nativeValue47.yzw;
vec4 nativeValue48=sourceSat((C_cb0[147]).xxxx);r1.x=nativeValue48.x;
vec4 nativeValue49=(-((r1).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.x=nativeValue49.x;
vec4 nativeValue50=((r0).yzwy)*((r1).xxxx);r4.xyz=nativeValue50.xyz;
vec4 nativeValue51=fma((r4).xyzx,(C_cb0[135]).xxxx,(r2).xyzx);r2.xyz=nativeValue51.xyz;
vec4 nativeValue52=((r2).wwww)*((C_cb0[147]).xxxx);r0.y=nativeValue52.y;
vec4 nativeValue53=fma((r0).yyyy,uintBitsToFloat(uvec4(0x40c90fdbu,0x40c90fdbu,0x40c90fdbu,0x40c90fdbu)),(r3).xxxx);r3.x=nativeValue53.x;
vec4 nativeValue54=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000003u,0x00000003u,0x00000003u,0x00000003u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).xxxx));r0.x=nativeValue54.x;
uint nativeUavAddress55=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress55<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress55]=(r4).xyzw;
vec4 nativeValue56=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000001u,0x00000002u,0x00000000u)))));r0.yz=nativeValue56.yz;
uint nativeUavAddress57=(floatBitsToUint((r0).yyyy)).x;
if(nativeUavAddress57<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress57]=(r2).xyzw;
uint nativeUavAddress58=(floatBitsToUint((r0).zzzz)).x;
if(nativeUavAddress58<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress58]=(r3).xyzw;
}
return;
}

void main(){d2SourceCompute();}
