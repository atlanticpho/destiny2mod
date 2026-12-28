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
vec4 r0,r1,r2,r3,r4,r5,r6,r7,r8,r9,r10;
vec4 nativeValue0=(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)))+((C_cb0[88]).xxxx);r0.x=nativeValue0.x;
vec4 nativeValue1=uintBitsToFloat(sourceFtou((r0).xxxx));r0.x=nativeValue1.x;
vec4 nativeValue2=uintBitsToFloat(uvec4(lessThan(floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx),floatBitsToUint((r0).xxxx)))*0xffffffffu);r0.x=nativeValue2.x;
if(floatBitsToUint((r0).xxxx).x!=0u){
vec4 nativeValue3=uintBitsToFloat(sourceFtou((C_cb0[90]).xxxx));r0.x=nativeValue3.x;
vec4 nativeValue4=uintBitsToFloat(sourceFtou((C_cb0[89]).xxxx));r0.y=nativeValue4.y;
vec4 nativeValue5=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000005u,0x00000005u,0x00000005u,0x00000005u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).yyyy));r0.y=nativeValue5.y;
vec4 nativeValue6=sourceLoad_t0(floatBitsToUint((r0).yyyy)).xyzw;r1.xyzw=nativeValue6.xyzw;
vec4 nativeValue7=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r2.xyzw=nativeValue7.xyzw;
vec4 nativeValue8=sourceLoad_t0(floatBitsToUint((r2).xxxx)).xyzw;r3.xyzw=nativeValue8.xyzw;
vec4 nativeValue9=sourceLoad_t0(floatBitsToUint((r2).yyyy)).xyzw;r4.xyzw=nativeValue9.xyzw;
vec4 nativeValue10=sourceLoad_t0(floatBitsToUint((r2).zzzz)).xyzw;r5.xyzw=nativeValue10.xyzw;
vec4 nativeValue11=sourceLoad_t0(floatBitsToUint((r2).wwww)).yxzw;r2.xy=nativeValue11.xy;
vec4 nativeValue12=sourceSat((r3).wwww);r0.y=nativeValue12.y;
vec4 nativeValue13=fma((r0).yyyy,uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)),(C_cb0[4]).yyyy);r6.z=nativeValue13.z;
vec4 nativeValue14=((r0).yyyy)+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r0.z=nativeValue14.z;
vec4 nativeValue15=(-((r0).yyyy))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.w=nativeValue15.w;
vec4 nativeValue16=((r0).yyyy)*((r0).yyyy);r7.x=nativeValue16.x;
vec4 nativeValue17=fma((r0).zzzz,(r7).xxxx,(r0).wwww);r0.z=nativeValue17.z;
vec4 nativeValue18=sourceMax((r0).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r8.z=nativeValue18.z;
vec4 nativeValue19=fma((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0xbdea0ec7u,0x40033333u)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0xbef8af81u,0xc0a33331u)));r0.zw=nativeValue19.zw;
vec4 nativeValue20=((r7).xxxx)*((r0).zzzw);r0.zw=nativeValue20.zw;
vec4 nativeValue21=sourceSat(fma((r0).yyyy,uintBitsToFloat(uvec4(0x3fcccccdu,0x3fcccccdu,0x3fcccccdu,0x3fcccccdu)),(r0).zzzz));r0.z=nativeValue21.z;
vec4 nativeValue22=((r0).zzzz)*(uintBitsToFloat(uvec4(0x3ecccccdu,0x3ecccccdu,0x3ecccccdu,0x3ecccccdu)));r8.w=nativeValue22.w;
vec4 nativeValue23=fma((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x421f9cd6u,0x40917f0fu)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0xc1d6f4cau,0xc1073f61u)));r7.yzw=nativeValue23.yzw;
vec4 nativeValue24=fma((r0).yyyy,uintBitsToFloat(uvec4(0x41f04610u,0x40bcb7dfu,0x405100b4u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0x3f14cec4u,0x3f23fad3u,0x00000000u)));r9.xyz=nativeValue24.xyz;
vec4 nativeValue25=fma((r7).yyzw,(r7).xxxx,(r9).xxyz);r7.yzw=nativeValue25.yzw;
vec4 nativeValue26=uintBitsToFloat(uvec4(greaterThanEqual((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3cc06e1au,0x3e7c9646u,0x3f800000u))))*0xffffffffu);r9.xyzw=nativeValue26.xyzw;
vec4 nativeValue27=uintBitsToFloat((floatBitsToUint((r9).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r9.xyzw=nativeValue27.xyzw;
vec4 nativeValue28=((r9).yzwy)+((r9).xyzx);r9.xyz=nativeValue28.xyz;
vec4 nativeValue29=((r9).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r9.xyz=nativeValue29.xyz;
vec4 nativeValue30=((r9).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r9.xyz=nativeValue30.xyz;
vec4 nativeValue31=fract((r9).xyzx);r9.xyz=nativeValue31.xyz;
vec4 nativeValue32=((r7).yyzw)*((r9).xxyz);r7.yzw=nativeValue32.yzw;
vec4 nativeValue33=((r7).yyzy)+((r7).yyzy);r7.yz=nativeValue33.yz;
vec4 nativeValue34=((r7).zzzz)+((r7).yyyy);r0.z=nativeValue34.z;
vec4 nativeValue35=sourceSat(fma((r7).wwww,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r0).zzzz));r0.z=nativeValue35.z;
vec4 nativeValue36=fma((r0).zzzz,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)),uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r9.x=nativeValue36.x;
vec4 nativeValue37=fma((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x430b4ec3u,0xc29e4932u,0x4107f07cu)),uintBitsToFloat(uvec4(0x00000000u,0xc183a7aeu,0x425e6110u,0xc18cf510u)));r7.yzw=nativeValue37.yzw;
vec4 nativeValue38=fma((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0xc0f940a3u,0x411c02cfu,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0x3e8c89f4u,0xbf20929bu,0x00000000u)));r10.xyz=nativeValue38.xyz;
vec4 nativeValue39=fma((r7).yyzw,(r7).xxxx,(r10).xxyz);r7.yzw=nativeValue39.yzw;
vec4 nativeValue40=uintBitsToFloat(uvec4(greaterThanEqual((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3dfe481fu,0x3ec3dd98u,0x3f800000u))))*0xffffffffu);r10.xyzw=nativeValue40.xyzw;
vec4 nativeValue41=uintBitsToFloat((floatBitsToUint((r10).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r10.xyzw=nativeValue41.xyzw;
vec4 nativeValue42=((r10).yzwy)+((r10).xyzx);r10.xyz=nativeValue42.xyz;
vec4 nativeValue43=((r10).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r10.xyz=nativeValue43.xyz;
vec4 nativeValue44=((r10).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r10.xyz=nativeValue44.xyz;
vec4 nativeValue45=fract((r10).xyzx);r10.xyz=nativeValue45.xyz;
vec4 nativeValue46=((r7).yyzw)*((r10).xxyz);r7.yzw=nativeValue46.yzw;
vec4 nativeValue47=((r7).yyzy)+((r7).yyzy);r7.yz=nativeValue47.yz;
vec4 nativeValue48=((r7).zzzz)+((r7).yyyy);r0.z=nativeValue48.z;
vec4 nativeValue49=sourceSat(fma((r7).wwww,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r0).zzzz));r9.y=nativeValue49.y;
vec4 nativeValue50=fma((r0).yyyy,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),uintBitsToFloat(uvec4(0xc0400000u,0xc0400000u,0xc0400000u,0xc0400000u)));r0.z=nativeValue50.z;
vec4 nativeValue51=fma((r0).zzzz,(r7).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.z=nativeValue51.z;
vec4 nativeValue52=sourceMax((r0).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r0.z=nativeValue52.z;
vec4 nativeValue53=fma((r0).zzzz,uintBitsToFloat(uvec4(0x41100000u,0x41100000u,0x41100000u,0x41100000u)),uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.z=nativeValue53.z;
vec4 nativeValue54=((r0).zzzz)*(uintBitsToFloat(uvec4(0x41f00000u,0x41f00000u,0x41f00000u,0x41f00000u)));r9.z=nativeValue54.z;
vec4 nativeValue55=sourceSat(fma((r0).yyyy,uintBitsToFloat(uvec4(0x4081999au,0x4081999au,0x4081999au,0x4081999au)),(r0).wwww));r0.y=nativeValue55.y;
vec4 nativeValue56=fma((r0).yyyy,uintBitsToFloat(uvec4(0xbdc92ab6u,0xbdc317acu,0x3e8dcbbcu,0x00000000u)),uintBitsToFloat(uvec4(0x3e822036u,0x3e595315u,0x3f391a22u,0x00000000u)));r7.xyz=nativeValue56.xyz;
vec4 nativeValue57=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000009u,0x00000009u,0x00000009u,0x00000009u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).xxxx));r0.x=nativeValue57.x;
vec4 nativeValue58=uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x00000000u,0x00000000u));r6.xy=nativeValue58.xy;
vec4 nativeValue59=(C_cb0[2]).wwww;r6.w=nativeValue59.w;
uint nativeUavAddress60=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress60<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress60]=(r6).xyzw;
vec4 nativeValue61=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r10.xyzw=nativeValue61.xyzw;
uint nativeUavAddress62=(floatBitsToUint((r10).xxxx)).x;
if(nativeUavAddress62<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress62]=(r1).xyzw;
uint nativeUavAddress63=(floatBitsToUint((r10).yyyy)).x;
if(nativeUavAddress63<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress63]=(r3).xyzw;
uint nativeUavAddress64=(floatBitsToUint((r10).zzzz)).x;
if(nativeUavAddress64<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress64]=(r4).xyzw;
vec4 nativeValue65=(r5).zzzz;r7.w=nativeValue65.w;
uint nativeUavAddress66=(floatBitsToUint((r10).wwww)).x;
if(nativeUavAddress66<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress66]=(r7).xyzw;
vec4 nativeValue67=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000005u,0x00000006u,0x00000007u,0x00000008u)))));r1.xyzw=nativeValue67.xyzw;
vec4 nativeValue68=(r5).xyxx;r6.xy=nativeValue68.xy;
uint nativeUavAddress69=(floatBitsToUint((r1).xxxx)).x;
if(nativeUavAddress69<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress69]=(r6).xyzw;
vec4 nativeValue70=(r5).wwww;r8.x=nativeValue70.x;
vec4 nativeValue71=(r6).zzzz;r8.y=nativeValue71.y;
uint nativeUavAddress72=(floatBitsToUint((r1).yyyy)).x;
if(nativeUavAddress72<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress72]=(r8).xyzw;
vec4 nativeValue73=(r2).yyyy;r9.w=nativeValue73.w;
uint nativeUavAddress74=(floatBitsToUint((r1).zzzz)).x;
if(nativeUavAddress74<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress74]=(r9).xyzw;
vec4 nativeValue75=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.yzw=nativeValue75.yzw;
uint nativeUavAddress76=(floatBitsToUint((r1).wwww)).x;
if(nativeUavAddress76<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress76]=(r2).xyzw;
}
return;
}

void main(){d2SourceCompute();}
