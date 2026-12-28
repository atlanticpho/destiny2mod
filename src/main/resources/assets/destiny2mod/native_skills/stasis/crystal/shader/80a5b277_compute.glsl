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
vec4 r0,r1,r2,r3,r4,r5;
vec4 nativeValue0=(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)))+((C_cb0[88]).xxxx);r0.x=nativeValue0.x;
vec4 nativeValue1=uintBitsToFloat(sourceFtou((r0).xxxx));r0.x=nativeValue1.x;
vec4 nativeValue2=uintBitsToFloat(uvec4(lessThan(floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx),floatBitsToUint((r0).xxxx)))*0xffffffffu);r0.x=nativeValue2.x;
if(floatBitsToUint((r0).xxxx).x!=0u){
vec4 nativeValue3=uintBitsToFloat(sourceFtou((C_cb0[90]).xxxx));r0.x=nativeValue3.x;
vec4 nativeValue4=uintBitsToFloat(sourceFtou((C_cb0[89]).xxxx));r0.y=nativeValue4.y;
vec4 nativeValue5=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000003u,0x00000003u,0x00000003u,0x00000003u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).yyyy));r0.y=nativeValue5.y;
vec4 nativeValue6=sourceLoad_t0(floatBitsToUint((r0).yyyy)).xyzw;r1.xyzw=nativeValue6.xyzw;
vec4 nativeValue7=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000001u,0x00000002u,0x00000000u)))));r0.yz=nativeValue7.yz;
vec4 nativeValue8=sourceLoad_t0(floatBitsToUint((r0).yyyy)).xyzw;r2.xyzw=nativeValue8.xyzw;
vec4 nativeValue9=sourceLoad_t0(floatBitsToUint((r0).zzzz)).zwxy;r3.zw=nativeValue9.zw;
vec4 nativeValue10=sourceSat((r1).wwww);r0.y=nativeValue10.y;
vec4 nativeValue11=((r0).yyyy)*(uintBitsToFloat(uvec4(0x40280000u,0x40280000u,0x40280000u,0x40280000u)));r0.z=nativeValue11.z;
vec4 nativeValue12=fma((r0).yyyy,uintBitsToFloat(uvec4(0x3f200000u,0x3f200000u,0x3f200000u,0x3f200000u)),uintBitsToFloat(uvec4(0xc0100000u,0xc0100000u,0xc0100000u,0xc0100000u)));r0.w=nativeValue12.w;
vec4 nativeValue13=((r0).yyyy)*((r0).yyyy);r4.x=nativeValue13.x;
vec4 nativeValue14=sourceSat(fma((r0).wwww,(r4).xxxx,(r0).zzzz));r0.z=nativeValue14.z;
vec4 nativeValue15=fma((r0).zzzz,uintBitsToFloat(uvec4(0x3f560418u,0x3f560418u,0x3f560418u,0x3f560418u)),uintBitsToFloat(uvec4(0x3f5374bcu,0x3f5374bcu,0x3f5374bcu,0x3f5374bcu)));r0.z=nativeValue15.z;
vec4 nativeValue16=fma((r0).zzzz,uintBitsToFloat(uvec4(0x3f800000u,0xbf000000u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0x3f000000u,0x00000000u,0x00000000u)));r3.xy=nativeValue16.xy;
vec4 nativeValue17=fma((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0xc43b6a54u,0x43be73beu,0x3f6b12f5u)),uintBitsToFloat(uvec4(0x00000000u,0x431c12efu,0xc3442a6bu,0xbef94163u)));r4.yzw=nativeValue17.yzw;
vec4 nativeValue18=fma((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x42052a04u,0xbfe3fbb5u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0xbf5b38e7u,0x3facc29cu,0x00000000u)));r5.xyz=nativeValue18.xyz;
vec4 nativeValue19=fma((r4).yzwy,(r4).xxxx,(r5).xyzx);r4.xyz=nativeValue19.xyz;
vec4 nativeValue20=uintBitsToFloat(uvec4(greaterThanEqual((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3e0a3d71u,0x3e428f5cu,0x3f800000u))))*0xffffffffu);r5.xyzw=nativeValue20.xyzw;
vec4 nativeValue21=uintBitsToFloat((floatBitsToUint((r5).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r5.xyzw=nativeValue21.xyzw;
vec4 nativeValue22=((r5).yyzw)+((r5).xxyz);r0.yzw=nativeValue22.yzw;
vec4 nativeValue23=((r0).yyzw)+(uintBitsToFloat(uvec4(0x00000000u,0x358637bdu,0x358637bdu,0x358637bdu)));r0.yzw=nativeValue23.yzw;
vec4 nativeValue24=((r0).yyzw)*(uintBitsToFloat(uvec4(0x00000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r0.yzw=nativeValue24.yzw;
vec4 nativeValue25=fract((r0).yyzw);r0.yzw=nativeValue25.yzw;
vec4 nativeValue26=((r4).xxyz)*((r0).yyzw);r0.yzw=nativeValue26.yzw;
vec4 nativeValue27=((r0).yyzy)+((r0).yyzy);r0.yz=nativeValue27.yz;
vec4 nativeValue28=((r0).zzzz)+((r0).yyyy);r0.y=nativeValue28.y;
vec4 nativeValue29=sourceSat(fma((r0).wwww,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r0).yyyy));r4.x=nativeValue29.x;
vec4 nativeValue30=uintBitsToFloat((floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx))<<(floatBitsToUint(uintBitsToFloat(uvec4(0x00000002u,0x00000002u,0x00000002u,0x00000002u)))&uvec4(31u)));r0.y=nativeValue30.y;
vec4 nativeValue31=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint((r0).xxxx)));r0.x=nativeValue31.x;
uint nativeUavAddress32=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress32<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress32]=(r1).xyzw;
vec4 nativeValue33=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000001u,0x00000002u,0x00000003u)))));r0.yzw=nativeValue33.yzw;
uint nativeUavAddress34=(floatBitsToUint((r0).yyyy)).x;
if(nativeUavAddress34<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress34]=(r2).xyzw;
uint nativeUavAddress35=(floatBitsToUint((r0).zzzz)).x;
if(nativeUavAddress35<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress35]=(r3).xyzw;
vec4 nativeValue36=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r4.yzw=nativeValue36.yzw;
uint nativeUavAddress37=(floatBitsToUint((r0).wwww)).x;
if(nativeUavAddress37<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress37]=(r4).xyzw;
}
return;
}

void main(){d2SourceCompute();}
