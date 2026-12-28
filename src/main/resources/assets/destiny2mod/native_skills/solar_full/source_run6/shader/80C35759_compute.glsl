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
vec4 nativeValue9=sourceLoad_t0(floatBitsToUint((r0).zzzz)).zxyw;r3.xyz=nativeValue9.xyz;
vec4 nativeValue10=sourceSat((C_cb0[3]).wwww);r0.y=nativeValue10.y;
vec4 nativeValue11=fma((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0xbffae148u,0xc07d70a4u)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x409d70a4u,0x3f800000u)));r0.zw=nativeValue11.zw;
vec4 nativeValue12=((r0).yyyy)*((r0).yyyy);r0.y=nativeValue12.y;
vec4 nativeValue13=sourceSat(fma((r0).zzzz,(r0).yyyy,(r0).wwww));r0.y=nativeValue13.y;
vec4 nativeValue14=fma((r0).yyyy,uintBitsToFloat(uvec4(0xbba3d70au,0xbba3d70au,0xbba3d70au,0xbba3d70au)),uintBitsToFloat(uvec4(0x3c75c28fu,0x3c75c28fu,0x3c75c28fu,0x3c75c28fu)));r0.y=nativeValue14.y;
vec4 nativeValue15=sourceSat((r1).wwww);r0.z=nativeValue15.z;
vec4 nativeValue16=fma((r0).zzzz,uintBitsToFloat(uvec4(0x4169e5f8u,0xc300631bu,0x406222e2u,0x00000000u)),uintBitsToFloat(uvec4(0xc172072cu,0x4312dee4u,0xc0951168u,0x00000000u)));r4.xyz=nativeValue16.xyz;
vec4 nativeValue17=fma((r0).zzzz,uintBitsToFloat(uvec4(0x40aa0000u,0xc2524336u,0xbfa445ddu,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0x40d4c012u,0x401a22e6u,0x00000000u)));r5.xyz=nativeValue17.xyz;
vec4 nativeValue18=((r0).zzzz)*((r0).zzzz);r0.w=nativeValue18.w;
vec4 nativeValue19=fma((r4).xyzx,(r0).wwww,(r5).xyzx);r4.xyz=nativeValue19.xyz;
vec4 nativeValue20=uintBitsToFloat(uvec4(greaterThanEqual((r0).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x3e947ae1u,0x3f0369cbu,0x3f800000u))))*0xffffffffu);r5.xyzw=nativeValue20.xyzw;
vec4 nativeValue21=uintBitsToFloat((floatBitsToUint((r5).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r5.xyzw=nativeValue21.xyzw;
vec4 nativeValue22=((r5).yzwy)+((r5).xyzx);r5.xyz=nativeValue22.xyz;
vec4 nativeValue23=((r5).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r5.xyz=nativeValue23.xyz;
vec4 nativeValue24=((r5).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r5.xyz=nativeValue24.xyz;
vec4 nativeValue25=fract((r5).xyzx);r5.xyz=nativeValue25.xyz;
vec4 nativeValue26=((r4).xyzx)*((r5).xyzx);r4.xyz=nativeValue26.xyz;
vec4 nativeValue27=((r4).xyxx)+((r4).xyxx);r4.xy=nativeValue27.xy;
vec4 nativeValue28=((r4).yyyy)+((r4).xxxx);r4.x=nativeValue28.x;
vec4 nativeValue29=sourceSat(fma((r4).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r4).xxxx));r4.x=nativeValue29.x;
vec4 nativeValue30=((r0).yyyy)*((r4).xxxx);r0.y=nativeValue30.y;
vec4 nativeValue31=sourceSat(fma((C_cb0[3]).yyyy,uintBitsToFloat(uvec4(0x3e4ccccdu,0x3e4ccccdu,0x3e4ccccdu,0x3e4ccccdu)),uintBitsToFloat(uvec4(0xbf19999au,0xbf19999au,0xbf19999au,0xbf19999au))));r4.x=nativeValue31.x;
vec4 nativeValue32=fma((r4).xxxx,uintBitsToFloat(uvec4(0x3f666666u,0x3f666666u,0x3f666666u,0x3f666666u)),uintBitsToFloat(uvec4(0x3dcccccdu,0x3dcccccdu,0x3dcccccdu,0x3dcccccdu)));r4.x=nativeValue32.x;
vec4 nativeValue33=((r0).yyyy)*((r4).xxxx);r4.z=nativeValue33.z;
vec4 nativeValue34=fma((r0).zzzz,uintBitsToFloat(uvec4(0x400f38b0u,0xc064fd82u,0x40952492u,0xbf2c5f7cu)),uintBitsToFloat(uvec4(0xc0ce3418u,0x405298f2u,0x00000000u,0x3f75f202u)));r5.xyzw=nativeValue34.xyzw;
vec4 nativeValue35=fma((r5).xxxy,(r0).wwww,(r5).zzzw);r0.yw=nativeValue35.yw;
vec4 nativeValue36=uintBitsToFloat(uvec4(greaterThanEqual((r0).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x3ef7776cu,0x3f800000u,0x00000000u))))*0xffffffffu);r5.xyz=nativeValue36.xyz;
vec4 nativeValue37=uintBitsToFloat((floatBitsToUint((r5).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r5.xyz=nativeValue37.xyz;
vec4 nativeValue38=((r5).yzyy)+((r5).xyxx);r5.xy=nativeValue38.xy;
vec4 nativeValue39=((r5).xyxx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x00000000u,0x00000000u)));r5.xy=nativeValue39.xy;
vec4 nativeValue40=((r5).xyxx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x00000000u,0x00000000u)));r5.xy=nativeValue40.xy;
vec4 nativeValue41=fract((r5).xyxx);r5.xy=nativeValue41.xy;
vec4 nativeValue42=((r0).yywy)*((r5).xxyx);r0.yz=nativeValue42.yz;
vec4 nativeValue43=((r0).yyzy)+((r0).yyzy);r0.yz=nativeValue43.yz;
vec4 nativeValue44=sourceSat(((r0).zzzz)+((r0).yyyy));r0.y=nativeValue44.y;
vec4 nativeValue45=((r0).yyyy)*(uintBitsToFloat(uvec4(0x42c80000u,0x42c80000u,0x42c80000u,0x42c80000u)));r4.w=nativeValue45.w;
vec4 nativeValue46=uintBitsToFloat((floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx))<<(floatBitsToUint(uintBitsToFloat(uvec4(0x00000002u,0x00000002u,0x00000002u,0x00000002u)))&uvec4(31u)));r0.y=nativeValue46.y;
vec4 nativeValue47=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint((r0).xxxx)));r0.x=nativeValue47.x;
uint nativeUavAddress48=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress48<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress48]=(r1).xyzw;
vec4 nativeValue49=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000001u,0x00000002u,0x00000003u)))));r0.yzw=nativeValue49.yzw;
uint nativeUavAddress50=(floatBitsToUint((r0).yyyy)).x;
if(nativeUavAddress50<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress50]=(r2).xyzw;
vec4 nativeValue51=(r3).yzyy;r4.xy=nativeValue51.xy;
uint nativeUavAddress52=(floatBitsToUint((r0).zzzz)).x;
if(nativeUavAddress52<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress52]=(r4).xyzw;
vec4 nativeValue53=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r3.yzw=nativeValue53.yzw;
uint nativeUavAddress54=(floatBitsToUint((r0).wwww)).x;
if(nativeUavAddress54<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress54]=(r3).xyzw;
}
return;
}

void main(){d2SourceCompute();}
