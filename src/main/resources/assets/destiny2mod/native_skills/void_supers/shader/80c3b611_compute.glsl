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
vec4 r0,r1,r2,r3,r4,r5,r6,r7;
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
vec4 nativeValue10=sourceLoad_t0(floatBitsToUint((r0).zzzz)).zwxy;r3.xy=nativeValue10.xy;
vec4 nativeValue11=sourceLoad_t0(floatBitsToUint((r0).wwww)).yxzw;r0.yzw=nativeValue11.yzw;
vec4 nativeValue12=sourceSat((r0).zzzz);r4.z=nativeValue12.z;
vec4 nativeValue13=sourceSat((r2).wwww);r5.x=nativeValue13.x;
vec4 nativeValue14=fma((r5).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x4111745du,0xc0a6c4ebu,0xbe0a1f08u)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3fc960e1u,0x3e0a1f08u)));r5.yzw=nativeValue14.yzw;
vec4 nativeValue15=uintBitsToFloat(uvec4(greaterThanEqual((r5).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x3de147aeu,0x3e911106u,0x3f800000u))))*0xffffffffu);r6.xyzw=nativeValue15.xyzw;
vec4 nativeValue16=uintBitsToFloat((floatBitsToUint((r6).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r6.xyzw=nativeValue16.xyzw;
vec4 nativeValue17=((r6).yzwy)+((r6).xyzx);r6.xyz=nativeValue17.xyz;
vec4 nativeValue18=((r6).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r6.xyz=nativeValue18.xyz;
vec4 nativeValue19=((r6).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r6.xyz=nativeValue19.xyz;
vec4 nativeValue20=fract((r6).xyzx);r6.xyz=nativeValue20.xyz;
vec4 nativeValue21=((r5).yyzw)*((r6).xxyz);r5.yzw=nativeValue21.yzw;
vec4 nativeValue22=((r5).yyzy)+((r5).yyzy);r5.yz=nativeValue22.yz;
vec4 nativeValue23=((r5).zzzz)+((r5).yyyy);r5.y=nativeValue23.y;
vec4 nativeValue24=sourceSat(fma((r5).wwww,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r5).yyyy));r5.y=nativeValue24.y;
vec4 nativeValue25=((r5).yyyy)*(uintBitsToFloat(uvec4(0x3d4ccccdu,0x3d4ccccdu,0x3d4ccccdu,0x3d4ccccdu)));r6.z=nativeValue25.z;
vec4 nativeValue26=fma((r5).xxxx,uintBitsToFloat(uvec4(0x00000000u,0xc4ba074fu,0x43758b2cu,0xbd14d2f6u)),uintBitsToFloat(uvec4(0x00000000u,0x4376f74au,0xc312dceau,0x3ea91d15u)));r5.yzw=nativeValue26.yzw;
vec4 nativeValue27=fma((r5).xxxx,uintBitsToFloat(uvec4(0xbd4ec52au,0x41b3466cu,0xbf0d3587u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0xbc30e5e6u,0x3e83e857u,0x00000000u)));r7.xyz=nativeValue27.xyz;
vec4 nativeValue28=((r5).xxxx)*((r5).xxxx);r7.w=nativeValue28.w;
vec4 nativeValue29=fma((r5).yyzw,(r7).wwww,(r7).xxyz);r5.yzw=nativeValue29.yzw;
vec4 nativeValue30=uintBitsToFloat(uvec4(greaterThanEqual((r5).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x3de81b22u,0x3e962fbeu,0x3f800000u))))*0xffffffffu);r7.xyzw=nativeValue30.xyzw;
vec4 nativeValue31=uintBitsToFloat((floatBitsToUint((r7).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r7.xyzw=nativeValue31.xyzw;
vec4 nativeValue32=((r7).yzwy)+((r7).xyzx);r7.xyz=nativeValue32.xyz;
vec4 nativeValue33=((r7).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r7.xyz=nativeValue33.xyz;
vec4 nativeValue34=((r7).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r7.xyz=nativeValue34.xyz;
vec4 nativeValue35=fract((r7).xyzx);r7.xyz=nativeValue35.xyz;
vec4 nativeValue36=((r5).yzwy)*((r7).xyzx);r5.xyz=nativeValue36.xyz;
vec4 nativeValue37=((r5).xyxx)+((r5).xyxx);r5.xy=nativeValue37.xy;
vec4 nativeValue38=((r5).yyyy)+((r5).xxxx);r5.x=nativeValue38.x;
vec4 nativeValue39=sourceSat(fma((r5).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r5).xxxx));r5.x=nativeValue39.x;
vec4 nativeValue40=fma((r5).xxxx,uintBitsToFloat(uvec4(0x43790000u,0x43790000u,0x43790000u,0x43790000u)),uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r5.x=nativeValue40.x;
vec4 nativeValue41=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000007u,0x00000007u,0x00000007u,0x00000007u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).xxxx));r0.x=nativeValue41.x;
vec4 nativeValue42=fma((r4).zzzz,uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x3f400000u,0x3f400000u,0x00000000u,0x00000000u)));r4.xy=nativeValue42.xy;
vec4 nativeValue43=(C_cb0[2]).wwww;r4.w=nativeValue43.w;
uint nativeUavAddress44=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress44<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress44]=(r4).yyzw;
vec4 nativeValue45=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r7.xyzw=nativeValue45.xyzw;
uint nativeUavAddress46=(floatBitsToUint((r7).xxxx)).x;
if(nativeUavAddress46<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress46]=(r1).xyzw;
uint nativeUavAddress47=(floatBitsToUint((r7).yyyy)).x;
if(nativeUavAddress47<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress47]=(r2).xyzw;
uint nativeUavAddress48=(floatBitsToUint((r7).zzzz)).x;
if(nativeUavAddress48<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress48]=(r4).xyzw;
vec4 nativeValue49=(r0).yyyy;r3.z=nativeValue49.z;
vec4 nativeValue50=(r4).zzzz;r3.w=nativeValue50.w;
uint nativeUavAddress51=(floatBitsToUint((r7).wwww)).x;
if(nativeUavAddress51<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress51]=(r3).xyzw;
vec4 nativeValue52=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000005u,0x00000006u,0x00000000u,0x00000000u)))));r1.xy=nativeValue52.xy;
vec4 nativeValue53=fma((r4).zzzz,uintBitsToFloat(uvec4(0x3e800000u,0x40000000u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x3f400000u,0x3f800000u,0x00000000u,0x00000000u)));r6.xy=nativeValue53.xy;
vec4 nativeValue54=uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u));r6.w=nativeValue54.w;
uint nativeUavAddress55=(floatBitsToUint((r1).xxxx)).x;
if(nativeUavAddress55<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress55]=(r6).xyzw;
vec4 nativeValue56=(r0).zzwz;r5.yz=nativeValue56.yz;
vec4 nativeValue57=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r5.w=nativeValue57.w;
uint nativeUavAddress58=(floatBitsToUint((r1).yyyy)).x;
if(nativeUavAddress58<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress58]=(r5).xyzw;
}
return;
}

void main(){d2SourceCompute();}
