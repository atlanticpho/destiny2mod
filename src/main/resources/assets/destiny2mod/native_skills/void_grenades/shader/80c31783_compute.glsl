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
vec4 nativeValue9=sourceLoad_t0(floatBitsToUint((r2).yyyy)).xyzw;r4.zw=nativeValue9.zw;
vec4 nativeValue10=sourceLoad_t0(floatBitsToUint((r2).zzzz)).xyzw;r5.xyzw=nativeValue10.xyzw;
vec4 nativeValue11=sourceLoad_t0(floatBitsToUint((r2).wwww)).xyzw;r2.x=nativeValue11.x;
vec4 nativeValue12=sourceSat((r5).zzwz);r0.yz=nativeValue12.yz;
vec4 nativeValue13=(-((r0).yyyy))+(uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)));r0.w=nativeValue13.w;
vec4 nativeValue14=((r0).yyyy)*((r0).yyyy);r6.x=nativeValue14.x;
vec4 nativeValue15=((r0).wwww)*((r6).xxxx);r0.w=nativeValue15.w;
vec4 nativeValue16=sourceMin((r0).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.w=nativeValue16.w;
vec4 nativeValue17=fma((r0).wwww,uintBitsToFloat(uvec4(0x3f666666u,0x3f666666u,0x3f666666u,0x3f666666u)),uintBitsToFloat(uvec4(0x3dcccccdu,0x3dcccccdu,0x3dcccccdu,0x3dcccccdu)));r6.y=nativeValue17.y;
vec4 nativeValue18=fma((r0).zzzz,uintBitsToFloat(uvec4(0x3f261b5cu,0x404e38e7u,0x3f10841fu,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0xbf8fd588u,0x3edef7c2u,0x00000000u)));r7.xyz=nativeValue18.xyz;
vec4 nativeValue19=uintBitsToFloat(uvec4(greaterThanEqual((r0).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x3edf92d1u,0x3f162fcfu,0x3f800000u))))*0xffffffffu);r8.xyzw=nativeValue19.xyzw;
vec4 nativeValue20=uintBitsToFloat((floatBitsToUint((r8).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r8.xyzw=nativeValue20.xyzw;
vec4 nativeValue21=((r8).yzwy)+((r8).xyzx);r8.xyz=nativeValue21.xyz;
vec4 nativeValue22=((r8).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r8.xyz=nativeValue22.xyz;
vec4 nativeValue23=((r8).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r8.xyz=nativeValue23.xyz;
vec4 nativeValue24=fract((r8).xyzx);r8.xyz=nativeValue24.xyz;
vec4 nativeValue25=((r7).xyzx)*((r8).xyzx);r7.xyz=nativeValue25.xyz;
vec4 nativeValue26=((r7).xxxy)*(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x40000000u,0x40000000u)));r0.zw=nativeValue26.zw;
vec4 nativeValue27=((r0).wwww)+((r0).zzzz);r0.z=nativeValue27.z;
vec4 nativeValue28=fma((r7).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r0).zzzz);r0.z=nativeValue28.z;
vec4 nativeValue29=sourceSat(fma((r8).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r0).zzzz));r7.y=nativeValue29.y;
vec4 nativeValue30=fma((r0).yyyy,uintBitsToFloat(uvec4(0x3f2dd9d3u,0x4032f052u,0x3f1d89dfu,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0xbf720cf2u,0x3ec4ec42u,0x00000000u)));r8.xyz=nativeValue30.xyz;
vec4 nativeValue31=uintBitsToFloat(uvec4(greaterThanEqual((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3ee4b189u,0x3f1c28f6u,0x3f800000u))))*0xffffffffu);r9.xyzw=nativeValue31.xyzw;
vec4 nativeValue32=uintBitsToFloat((floatBitsToUint((r9).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r9.xyzw=nativeValue32.xyzw;
vec4 nativeValue33=((r9).yyzw)+((r9).xxyz);r0.yzw=nativeValue33.yzw;
vec4 nativeValue34=((r0).yyzw)+(uintBitsToFloat(uvec4(0x00000000u,0x358637bdu,0x358637bdu,0x358637bdu)));r0.yzw=nativeValue34.yzw;
vec4 nativeValue35=((r0).yyzw)*(uintBitsToFloat(uvec4(0x00000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r0.yzw=nativeValue35.yzw;
vec4 nativeValue36=fract((r0).yyzw);r0.yzw=nativeValue36.yzw;
vec4 nativeValue37=((r8).xxyz)*((r0).yyzw);r0.yzw=nativeValue37.yzw;
vec4 nativeValue38=((r0).yyzy)*(uintBitsToFloat(uvec4(0x00000000u,0x40000000u,0x40000000u,0x00000000u)));r0.yz=nativeValue38.yz;
vec4 nativeValue39=((r0).zzzz)+((r0).yyyy);r0.y=nativeValue39.y;
vec4 nativeValue40=fma((r0).wwww,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r0).yyyy);r0.y=nativeValue40.y;
vec4 nativeValue41=sourceSat(fma((r9).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r0).yyyy));r0.y=nativeValue41.y;
vec4 nativeValue42=fma((r0).yyyy,uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)),uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)));r0.y=nativeValue42.y;
vec4 nativeValue43=uintBitsToFloat(uvec4(0x3f800000u,0x00000000u,0x00000000u,0x00000000u));r7.xw=nativeValue43.xw;
vec4 nativeValue44=((r0).yyyy)*((r7).xyxx);r7.xy=nativeValue44.xy;
vec4 nativeValue45=sourceSat((r2).xxxx);r0.y=nativeValue45.y;
vec4 nativeValue46=fma((r0).yyyy,uintBitsToFloat(uvec4(0xbe588e37u,0xc0047dbfu,0x3e091212u,0x407f193bu)),uintBitsToFloat(uvec4(0x3fa40d45u,0x3f800000u,0x00000000u,0xbfd0bae9u)));r8.xyzw=nativeValue46.xyzw;
vec4 nativeValue47=((r0).yyyy)*((r0).yyyy);r0.z=nativeValue47.z;
vec4 nativeValue48=sourceSat(fma((r8).xxxx,(r0).zzzz,(r8).yyyy));r0.z=nativeValue48.z;
vec4 nativeValue49=fma((r0).zzzz,uintBitsToFloat(uvec4(0x3951b71cu,0x3951b71cu,0x3951b71cu,0x3951b71cu)),uintBitsToFloat(uvec4(0x3a51b717u,0x3a51b717u,0x3a51b717u,0x3a51b717u)));r0.z=nativeValue49.z;
vec4 nativeValue50=sourceSat((r3).wwww);r0.w=nativeValue50.w;
vec4 nativeValue51=fma((r0).wwww,uintBitsToFloat(uvec4(0xc23d3065u,0x3f10e475u,0x4050c30du,0x3fbc1744u)),uintBitsToFloat(uvec4(0x41658540u,0xc0355b85u,0x00000000u,0x3f4c5af7u)));r9.xyzw=nativeValue51.xyzw;
vec4 nativeValue52=((r0).wwww)*((r0).wwww);r8.x=nativeValue52.x;
vec4 nativeValue53=fma((r9).xyxx,(r8).xxxx,(r9).zwzz);r9.xy=nativeValue53.xy;
vec4 nativeValue54=uintBitsToFloat(uvec4(greaterThanEqual((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x3e911106u,0x3f800000u,0x00000000u))))*0xffffffffu);r10.xyz=nativeValue54.xyz;
vec4 nativeValue55=uintBitsToFloat((floatBitsToUint((r10).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r10.xyz=nativeValue55.xyz;
vec4 nativeValue56=((r10).yyyz)+((r10).xxxy);r9.zw=nativeValue56.zw;
vec4 nativeValue57=((r9).zzzw)+(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x358637bdu,0x358637bdu)));r9.zw=nativeValue57.zw;
vec4 nativeValue58=((r9).zzzw)*(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f000000u,0x3f000000u)));r9.zw=nativeValue58.zw;
vec4 nativeValue59=fract((r9).zzzw);r9.zw=nativeValue59.zw;
vec4 nativeValue60=((r9).xyxx)*((r9).zwzz);r9.xy=nativeValue60.xy;
vec4 nativeValue61=((r9).xyxx)+((r9).xyxx);r9.xy=nativeValue61.xy;
vec4 nativeValue62=sourceSat(((r9).yyyy)+((r9).xxxx));r8.y=nativeValue62.y;
vec4 nativeValue63=((r0).zzzz)*((r8).yyyy);r6.z=nativeValue63.z;
vec4 nativeValue64=sourceSat(((r1).wwww)*(uintBitsToFloat(uvec4(0x3f8e38e3u,0x3f8e38e3u,0x3f8e38e3u,0x3f8e38e3u))));r0.z=nativeValue64.z;
vec4 nativeValue65=fma((r0).zzzz,uintBitsToFloat(uvec4(0x417ca1afu,0xbf88a7a4u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0x3f88a7a4u,0x00000000u,0x00000000u)));r9.xy=nativeValue65.xy;
vec4 nativeValue66=uintBitsToFloat(uvec4(greaterThanEqual((r0).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x3d81b4bbu,0x3f800000u,0x00000000u))))*0xffffffffu);r10.xyz=nativeValue66.xyz;
vec4 nativeValue67=uintBitsToFloat((floatBitsToUint((r10).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r10.xyz=nativeValue67.xyz;
vec4 nativeValue68=((r10).yyyz)+((r10).xxxy);r9.zw=nativeValue68.zw;
vec4 nativeValue69=((r9).zzzw)+(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x358637bdu,0x358637bdu)));r9.zw=nativeValue69.zw;
vec4 nativeValue70=((r9).zzzw)*(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f000000u,0x3f000000u)));r9.zw=nativeValue70.zw;
vec4 nativeValue71=fract((r9).zzzw);r9.zw=nativeValue71.zw;
vec4 nativeValue72=((r9).xyxx)*((r9).zwzz);r9.xy=nativeValue72.xy;
vec4 nativeValue73=((r9).xyxx)+((r9).xyxx);r9.xy=nativeValue73.xy;
vec4 nativeValue74=((r9).yyyy)+((r9).xxxx);r0.z=nativeValue74.z;
vec4 nativeValue75=sourceMin((r0).zzzz,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r6.w=nativeValue75.w;
vec4 nativeValue76=uintBitsToFloat(uvec4(greaterThanEqual((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3ed8bf1au,0x3f28f5c3u,0x3f800000u))))*0xffffffffu);r9.xyzw=nativeValue76.xyzw;
vec4 nativeValue77=uintBitsToFloat((floatBitsToUint((r9).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r9.xyzw=nativeValue77.xyzw;
vec4 nativeValue78=((r9).yzwy)+((r9).xyzx);r9.xyz=nativeValue78.xyz;
vec4 nativeValue79=((r9).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r9.xyz=nativeValue79.xyz;
vec4 nativeValue80=((r9).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r9.xyz=nativeValue80.xyz;
vec4 nativeValue81=fract((r9).xyzx);r9.xyz=nativeValue81.xyz;
vec4 nativeValue82=((r8).zzwz)*((r9).xxyx);r0.yz=nativeValue82.yz;
vec4 nativeValue83=((r0).yyzy)*(uintBitsToFloat(uvec4(0x00000000u,0x40000000u,0x40000000u,0x00000000u)));r0.yz=nativeValue83.yz;
vec4 nativeValue84=((r0).zzzz)+((r0).yyyy);r0.y=nativeValue84.y;
vec4 nativeValue85=fma((r9).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r0).yyyy);r0.y=nativeValue85.y;
vec4 nativeValue86=sourceSat(fma((r9).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r0).yyyy));r0.y=nativeValue86.y;
vec4 nativeValue87=fma((r0).yyyy,uintBitsToFloat(uvec4(0x44610000u,0x44610000u,0x44610000u,0x44610000u)),uintBitsToFloat(uvec4(0x42c80000u,0x42c80000u,0x42c80000u,0x42c80000u)));r0.y=nativeValue87.y;
vec4 nativeValue88=fma((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0xc357ee3fu,0xc0419cb2u,0x3fe74f9cu)),uintBitsToFloat(uvec4(0x00000000u,0x428b2ebcu,0x3fc49e13u,0x3f182d06u)));r8.yzw=nativeValue88.yzw;
vec4 nativeValue89=fma((r0).wwww,uintBitsToFloat(uvec4(0xbea9ac9bu,0xbeb9f57bu,0xc0d4ca90u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0x3f84baa6u,0x4087f0e1u,0x00000000u)));r9.xyz=nativeValue89.xyz;
vec4 nativeValue90=fma((r8).yzwy,(r8).xxxx,(r9).xyzx);r8.xyz=nativeValue90.xyz;
vec4 nativeValue91=uintBitsToFloat(uvec4(greaterThanEqual((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x3e5a73f7u,0x3f3a06d9u,0x3f800000u))))*0xffffffffu);r9.xyzw=nativeValue91.xyzw;
vec4 nativeValue92=uintBitsToFloat((floatBitsToUint((r9).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r9.xyzw=nativeValue92.xyzw;
vec4 nativeValue93=((r9).yzwy)+((r9).xyzx);r9.xyz=nativeValue93.xyz;
vec4 nativeValue94=((r9).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r9.xyz=nativeValue94.xyz;
vec4 nativeValue95=((r9).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r9.xyz=nativeValue95.xyz;
vec4 nativeValue96=fract((r9).xyzx);r9.xyz=nativeValue96.xyz;
vec4 nativeValue97=((r8).xyzx)*((r9).xyzx);r8.xyz=nativeValue97.xyz;
vec4 nativeValue98=((r8).xxxy)+((r8).xxxy);r0.zw=nativeValue98.zw;
vec4 nativeValue99=((r0).wwww)+((r0).zzzz);r0.z=nativeValue99.z;
vec4 nativeValue100=sourceSat(fma((r8).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r0).zzzz));r0.z=nativeValue100.z;
vec4 nativeValue101=((r0).zzzz)*((r0).yyyy);r8.x=nativeValue101.x;
vec4 nativeValue102=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000007u,0x00000007u,0x00000007u,0x00000007u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).xxxx));r0.x=nativeValue102.x;
vec4 nativeValue103=(C_cb0[4]).xxxx;r7.z=nativeValue103.z;
uint nativeUavAddress104=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress104<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress104]=(r7).xyzw;
vec4 nativeValue105=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r9.xyzw=nativeValue105.xyzw;
uint nativeUavAddress106=(floatBitsToUint((r9).xxxx)).x;
if(nativeUavAddress106<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress106]=(r1).xyzw;
uint nativeUavAddress107=(floatBitsToUint((r9).yyyy)).x;
if(nativeUavAddress107<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress107]=(r3).xyzw;
vec4 nativeValue108=(r7).xyxx;r4.xy=nativeValue108.xy;
uint nativeUavAddress109=(floatBitsToUint((r9).zzzz)).x;
if(nativeUavAddress109<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress109]=(r4).xyzw;
vec4 nativeValue110=(r5).xxxx;r6.x=nativeValue110.x;
uint nativeUavAddress111=(floatBitsToUint((r9).wwww)).x;
if(nativeUavAddress111<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress111]=(r6).xyzw;
vec4 nativeValue112=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000005u,0x00000006u,0x00000000u)))));r0.yz=nativeValue112.yz;
vec4 nativeValue113=(r5).yyzw;r8.yzw=nativeValue113.yzw;
uint nativeUavAddress114=(floatBitsToUint((r0).yyyy)).x;
if(nativeUavAddress114<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress114]=(r8).xyzw;
vec4 nativeValue115=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.yzw=nativeValue115.yzw;
uint nativeUavAddress116=(floatBitsToUint((r0).zzzz)).x;
if(nativeUavAddress116<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress116]=(r2).xyzw;
}
return;
}

void main(){d2SourceCompute();}
