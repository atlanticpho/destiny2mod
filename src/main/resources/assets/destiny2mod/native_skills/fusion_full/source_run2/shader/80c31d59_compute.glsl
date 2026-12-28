#version 430
layout(local_size_x=64,local_size_y=1,local_size_z=1)in;
uniform vec4 C_cb0[91];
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
vec4 nativeValue0=(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)))+((C_cb0[88]).xxxx);r0.x=nativeValue0.x;
vec4 nativeValue1=uintBitsToFloat(sourceFtou((r0).xxxx));r0.x=nativeValue1.x;
vec4 nativeValue2=uintBitsToFloat(uvec4(lessThan(floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx),floatBitsToUint((r0).xxxx)))*0xffffffffu);r0.x=nativeValue2.x;
if(floatBitsToUint((r0).xxxx).x!=0u){
vec4 nativeValue3=uintBitsToFloat(sourceFtou((C_cb0[90]).xxxx));r0.x=nativeValue3.x;
vec4 nativeValue4=uintBitsToFloat(sourceFtou((C_cb0[89]).xxxx));r0.y=nativeValue4.y;
vec4 nativeValue5=uintBitsToFloat((floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx))<<(floatBitsToUint(uintBitsToFloat(uvec4(0x00000002u,0x00000002u,0x00000002u,0x00000002u)))&uvec4(31u)));r0.z=nativeValue5.z;
vec4 nativeValue6=uintBitsToFloat((floatBitsToUint((r0).zzzz))+(floatBitsToUint((r0).yyyy)));r0.y=nativeValue6.y;
vec4 nativeValue7=sourceLoad_t0(floatBitsToUint((r0).yyyy)).xyzw;r1.xyzw=nativeValue7.xyzw;
vec4 nativeValue8=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000001u,0x00000002u,0x00000003u)))));r0.yzw=nativeValue8.yzw;
vec4 nativeValue9=sourceLoad_t0(floatBitsToUint((r0).yyyy)).xyzw;r2.xyzw=nativeValue9.xyzw;
vec4 nativeValue10=sourceLoad_t0(floatBitsToUint((r0).zzzz)).xyzw;r3.xyzw=nativeValue10.xyzw;
vec4 nativeValue11=sourceLoad_t0(floatBitsToUint((r0).wwww)).xyzw;r4.xyz=nativeValue11.xyz;
vec4 nativeValue12=sourceSat((r2).wwww);r0.y=nativeValue12.y;
vec4 nativeValue13=fma((r0).yyyy,uintBitsToFloat(uvec4(0xbf0ba2f0u,0xbf04826bu,0xc01c71c9u,0x3f355550u)),uintBitsToFloat(uvec4(0x3fc5d178u,0x3ffb24c8u,0x3f800000u,0x3e955561u)));r5.xyzw=nativeValue13.xyzw;
vec4 nativeValue14=((r0).yyyy)*((r0).yyyy);r0.z=nativeValue14.z;
vec4 nativeValue15=((r0).zzzz)*((r5).xxxw);r5.xw=nativeValue15.xw;
vec4 nativeValue16=sourceMin((r5).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.w=nativeValue16.w;
vec4 nativeValue17=fma((r0).wwww,uintBitsToFloat(uvec4(0xbee6e97au,0xbee6e97au,0xbee6e97au,0xbee6e97au)),uintBitsToFloat(uvec4(0x3f0b851fu,0x3f0b851fu,0x3f0b851fu,0x3f0b851fu)));r6.w=nativeValue17.w;
vec4 nativeValue18=sourceSat(fma((r5).yyyy,(r0).zzzz,(r5).zzzz));r0.w=nativeValue18.w;
vec4 nativeValue19=fma((r0).wwww,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r7.x=nativeValue19.x;
vec4 nativeValue20=fma((r5).wwww,uintBitsToFloat(uvec4(0xbe47ae15u,0xbe47ae15u,0xbe47ae15u,0xbe47ae15u)),uintBitsToFloat(uvec4(0xbba3d70au,0xbba3d70au,0xbba3d70au,0xbba3d70au)));r7.y=nativeValue20.y;
vec4 nativeValue21=fma((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f2a582eu,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0xbf6b3908u,0x00000000u)));r5.xyz=nativeValue21.xyz;
vec4 nativeValue22=fma((r0).yyyy,uintBitsToFloat(uvec4(0x41960000u,0xc070e7dau,0xbe22595cu,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0x3f99b257u,0x3ed2ee85u,0x00000000u)));r8.xyz=nativeValue22.xyz;
vec4 nativeValue23=fma((r5).xyzx,(r0).zzzz,(r8).xyzx);r5.xyz=nativeValue23.xyz;
vec4 nativeValue24=uintBitsToFloat(uvec4(greaterThanEqual((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3d5a73b4u,0x3e6b851fu,0x3f800000u))))*0xffffffffu);r8.xyzw=nativeValue24.xyzw;
vec4 nativeValue25=uintBitsToFloat((floatBitsToUint((r8).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r8.xyzw=nativeValue25.xyzw;
vec4 nativeValue26=((r8).yyzw)+((r8).xxyz);r0.yzw=nativeValue26.yzw;
vec4 nativeValue27=((r0).yyzw)+(uintBitsToFloat(uvec4(0x00000000u,0x358637bdu,0x358637bdu,0x358637bdu)));r0.yzw=nativeValue27.yzw;
vec4 nativeValue28=((r0).yyzw)*(uintBitsToFloat(uvec4(0x00000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r0.yzw=nativeValue28.yzw;
vec4 nativeValue29=fract((r0).yyzw);r0.yzw=nativeValue29.yzw;
vec4 nativeValue30=((r5).xxyz)*((r0).yyzw);r0.yzw=nativeValue30.yzw;
vec4 nativeValue31=((r0).yyzy)+((r0).yyzy);r0.yz=nativeValue31.yz;
vec4 nativeValue32=((r0).zzzz)+((r0).yyyy);r0.y=nativeValue32.y;
vec4 nativeValue33=sourceSat(fma((r0).wwww,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r0).yyyy));r0.y=nativeValue33.y;
vec4 nativeValue34=((r0).yyyy)*(uintBitsToFloat(uvec4(0x43fa0000u,0x43fa0000u,0x43fa0000u,0x43fa0000u)));r7.z=nativeValue34.z;
vec4 nativeValue35=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000005u,0x00000005u,0x00000005u,0x00000005u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).xxxx));r0.x=nativeValue35.x;
uint nativeUavAddress36=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress36<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress36]=(r1).xyzw;
vec4 nativeValue37=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r1.xyzw=nativeValue37.xyzw;
uint nativeUavAddress38=(floatBitsToUint((r1).xxxx)).x;
if(nativeUavAddress38<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress38]=(r2).xyzw;
vec4 nativeValue39=(r3).xyzx;r6.xyz=nativeValue39.xyz;
uint nativeUavAddress40=(floatBitsToUint((r1).yyyy)).x;
if(nativeUavAddress40<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress40]=(r6).xyzw;
vec4 nativeValue41=(r3).wwww;r7.w=nativeValue41.w;
uint nativeUavAddress42=(floatBitsToUint((r1).zzzz)).x;
if(nativeUavAddress42<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress42]=(r7).xyzw;
vec4 nativeValue43=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r4.w=nativeValue43.w;
uint nativeUavAddress44=(floatBitsToUint((r1).wwww)).x;
if(nativeUavAddress44<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress44]=(r4).xyzw;
}
return;
}

void main(){d2SourceCompute();}
