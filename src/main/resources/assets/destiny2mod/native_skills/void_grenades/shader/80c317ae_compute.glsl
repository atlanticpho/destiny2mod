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
vec4 r0,r1,r2,r3,r4,r5,r6,r7,r8,r9;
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
vec4 nativeValue10=sourceLoad_t0(floatBitsToUint((r0).zzzz)).xyzw;r3.zw=nativeValue10.zw;
vec4 nativeValue11=sourceLoad_t0(floatBitsToUint((r0).wwww)).xyzw;r4.xyzw=nativeValue11.xyzw;
vec4 nativeValue12=sourceSat((r4).yyzw);r0.yzw=nativeValue12.yzw;
vec4 nativeValue13=(-((r0).yyyy))+(uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)));r5.x=nativeValue13.x;
vec4 nativeValue14=((r0).yywy)*((r0).yywy);r5.yz=nativeValue14.yz;
vec4 nativeValue15=((r5).yyyy)*((r5).xxxx);r5.x=nativeValue15.x;
vec4 nativeValue16=sourceMin((r5).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r5.x=nativeValue16.x;
vec4 nativeValue17=fma((r5).xxxx,uintBitsToFloat(uvec4(0x3f666666u,0x3f666666u,0x3f666666u,0x3f666666u)),uintBitsToFloat(uvec4(0x3dcccccdu,0x3dcccccdu,0x3dcccccdu,0x3dcccccdu)));r6.x=nativeValue17.x;
vec4 nativeValue18=fma((r0).zzzw,uintBitsToFloat(uvec4(0x3f261b5cu,0x404e38e7u,0x3f10841fu,0xbe588e37u)),uintBitsToFloat(uvec4(0x00000000u,0xbf8fd588u,0x3edef7c2u,0x3fa40d45u)));r7.xyzw=nativeValue18.xyzw;
vec4 nativeValue19=uintBitsToFloat(uvec4(greaterThanEqual((r0).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x3edf92d1u,0x3f162fcfu,0x3f800000u))))*0xffffffffu);r8.xyzw=nativeValue19.xyzw;
vec4 nativeValue20=uintBitsToFloat((floatBitsToUint((r8).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r8.xyzw=nativeValue20.xyzw;
vec4 nativeValue21=((r8).yzyw)+((r8).xyxz);r5.xyw=nativeValue21.xyw;
vec4 nativeValue22=((r5).xyxw)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x00000000u,0x358637bdu)));r5.xyw=nativeValue22.xyw;
vec4 nativeValue23=((r5).xyxw)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x00000000u,0x3f000000u)));r5.xyw=nativeValue23.xyw;
vec4 nativeValue24=fract((r5).xyxw);r5.xyw=nativeValue24.xyw;
vec4 nativeValue25=((r7).xyxz)*((r5).xyxw);r5.xyw=nativeValue25.xyw;
vec4 nativeValue26=((r5).xyxx)*(uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x00000000u,0x00000000u)));r5.xy=nativeValue26.xy;
vec4 nativeValue27=((r5).yyyy)+((r5).xxxx);r0.z=nativeValue27.z;
vec4 nativeValue28=fma((r5).wwww,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r0).zzzz);r0.z=nativeValue28.z;
vec4 nativeValue29=sourceSat(fma((r8).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r0).zzzz));r5.y=nativeValue29.y;
vec4 nativeValue30=fma((r0).yyyw,uintBitsToFloat(uvec4(0x3f2dd9d3u,0x4032f052u,0x3f1d89dfu,0xc0047dbfu)),uintBitsToFloat(uvec4(0x00000000u,0xbf720cf2u,0x3ec4ec42u,0x3f800000u)));r8.xyzw=nativeValue30.xyzw;
vec4 nativeValue31=uintBitsToFloat(uvec4(greaterThanEqual((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3ee4b189u,0x3f1c28f6u,0x3f800000u))))*0xffffffffu);r9.xyzw=nativeValue31.xyzw;
vec4 nativeValue32=uintBitsToFloat((floatBitsToUint((r9).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r9.xyzw=nativeValue32.xyzw;
vec4 nativeValue33=((r9).yzwy)+((r9).xyzx);r7.xyz=nativeValue33.xyz;
vec4 nativeValue34=((r7).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r7.xyz=nativeValue34.xyz;
vec4 nativeValue35=((r7).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r7.xyz=nativeValue35.xyz;
vec4 nativeValue36=fract((r7).xyzx);r7.xyz=nativeValue36.xyz;
vec4 nativeValue37=((r8).xyzx)*((r7).xyzx);r7.xyz=nativeValue37.xyz;
vec4 nativeValue38=((r7).xxyx)*(uintBitsToFloat(uvec4(0x00000000u,0x40000000u,0x40000000u,0x00000000u)));r0.yz=nativeValue38.yz;
vec4 nativeValue39=((r0).zzzz)+((r0).yyyy);r0.y=nativeValue39.y;
vec4 nativeValue40=fma((r7).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r0).yyyy);r0.y=nativeValue40.y;
vec4 nativeValue41=sourceSat(fma((r9).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r0).yyyy));r0.y=nativeValue41.y;
vec4 nativeValue42=fma((r0).yyyy,uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)),uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)));r0.y=nativeValue42.y;
vec4 nativeValue43=uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u));r5.x=nativeValue43.x;
vec4 nativeValue44=((r0).yyyy)*((r5).xyxx);r9.xy=nativeValue44.xy;
vec4 nativeValue45=sourceSat(fma((r7).wwww,(r5).zzzz,(r8).wwww));r0.y=nativeValue45.y;
vec4 nativeValue46=fma((r0).yyyy,uintBitsToFloat(uvec4(0x3951b71cu,0x3951b71cu,0x3951b71cu,0x3951b71cu)),uintBitsToFloat(uvec4(0x3a51b717u,0x3a51b717u,0x3a51b717u,0x3a51b717u)));r0.y=nativeValue46.y;
vec4 nativeValue47=sourceSat((r1).wwww);r0.z=nativeValue47.z;
vec4 nativeValue48=fma((r0).zzzz,uintBitsToFloat(uvec4(0xc23d3065u,0x3f10e475u,0x4050c30du,0x3fbc1744u)),uintBitsToFloat(uvec4(0x41658540u,0xc0355b85u,0x00000000u,0x3f4c5af7u)));r5.xyzw=nativeValue48.xyzw;
vec4 nativeValue49=((r0).zzzz)*((r0).zzzz);r7.x=nativeValue49.x;
vec4 nativeValue50=fma((r5).xyxx,(r7).xxxx,(r5).zwzz);r5.xy=nativeValue50.xy;
vec4 nativeValue51=uintBitsToFloat(uvec4(greaterThanEqual((r0).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3e911106u,0x3f800000u))))*0xffffffffu);r7.yzw=nativeValue51.yzw;
vec4 nativeValue52=uintBitsToFloat((floatBitsToUint((r7).yyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r7.yzw=nativeValue52.yzw;
vec4 nativeValue53=((r7).zzzw)+((r7).yyyz);r5.zw=nativeValue53.zw;
vec4 nativeValue54=((r5).zzzw)+(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x358637bdu,0x358637bdu)));r5.zw=nativeValue54.zw;
vec4 nativeValue55=((r5).zzzw)*(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f000000u,0x3f000000u)));r5.zw=nativeValue55.zw;
vec4 nativeValue56=fract((r5).zzzw);r5.zw=nativeValue56.zw;
vec4 nativeValue57=((r5).xyxx)*((r5).zwzz);r5.xy=nativeValue57.xy;
vec4 nativeValue58=((r5).xyxx)+((r5).xyxx);r5.xy=nativeValue58.xy;
vec4 nativeValue59=sourceSat(((r5).yyyy)+((r5).xxxx));r5.x=nativeValue59.x;
vec4 nativeValue60=((r0).yyyy)*((r5).xxxx);r6.y=nativeValue60.y;
vec4 nativeValue61=fma((r0).zzzz,uintBitsToFloat(uvec4(0x417ca1afu,0xbf88a7a4u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0x3f88a7a4u,0x00000000u,0x00000000u)));r5.xy=nativeValue61.xy;
vec4 nativeValue62=uintBitsToFloat(uvec4(greaterThanEqual((r0).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3d81b4bbu,0x3f800000u))))*0xffffffffu);r7.yzw=nativeValue62.yzw;
vec4 nativeValue63=uintBitsToFloat((floatBitsToUint((r7).yyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r7.yzw=nativeValue63.yzw;
vec4 nativeValue64=((r7).zzzw)+((r7).yyyz);r5.zw=nativeValue64.zw;
vec4 nativeValue65=((r5).zzzw)+(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x358637bdu,0x358637bdu)));r5.zw=nativeValue65.zw;
vec4 nativeValue66=((r5).zzzw)*(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f000000u,0x3f000000u)));r5.zw=nativeValue66.zw;
vec4 nativeValue67=fract((r5).zzzw);r5.zw=nativeValue67.zw;
vec4 nativeValue68=((r5).xyxx)*((r5).zwzz);r5.xy=nativeValue68.xy;
vec4 nativeValue69=((r5).xyxx)+((r5).xyxx);r5.xy=nativeValue69.xy;
vec4 nativeValue70=((r5).yyyy)+((r5).xxxx);r0.y=nativeValue70.y;
vec4 nativeValue71=sourceMin((r0).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r6.z=nativeValue71.z;
vec4 nativeValue72=fma((r0).wwww,uintBitsToFloat(uvec4(0x3e091212u,0x407f193bu,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0xbfd0bae9u,0x00000000u,0x00000000u)));r5.xy=nativeValue72.xy;
vec4 nativeValue73=uintBitsToFloat(uvec4(greaterThanEqual((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x3ed8bf1au,0x3f28f5c3u,0x3f800000u))))*0xffffffffu);r8.xyzw=nativeValue73.xyzw;
vec4 nativeValue74=uintBitsToFloat((floatBitsToUint((r8).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r8.xyzw=nativeValue74.xyzw;
vec4 nativeValue75=((r8).yyzw)+((r8).xxyz);r7.yzw=nativeValue75.yzw;
vec4 nativeValue76=((r7).yyzw)+(uintBitsToFloat(uvec4(0x00000000u,0x358637bdu,0x358637bdu,0x358637bdu)));r7.yzw=nativeValue76.yzw;
vec4 nativeValue77=((r7).yyzw)*(uintBitsToFloat(uvec4(0x00000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r7.yzw=nativeValue77.yzw;
vec4 nativeValue78=fract((r7).yyzw);r7.yzw=nativeValue78.yzw;
vec4 nativeValue79=((r5).xxxy)*((r7).yyyz);r0.yw=nativeValue79.yw;
vec4 nativeValue80=((r0).yyyw)*(uintBitsToFloat(uvec4(0x00000000u,0x40000000u,0x00000000u,0x40000000u)));r0.yw=nativeValue80.yw;
vec4 nativeValue81=((r0).wwww)+((r0).yyyy);r0.y=nativeValue81.y;
vec4 nativeValue82=fma((r7).wwww,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r0).yyyy);r0.y=nativeValue82.y;
vec4 nativeValue83=sourceSat(fma((r8).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r0).yyyy));r0.y=nativeValue83.y;
vec4 nativeValue84=fma((r0).yyyy,uintBitsToFloat(uvec4(0x43160000u,0x43160000u,0x43160000u,0x43160000u)),uintBitsToFloat(uvec4(0x42c80000u,0x42c80000u,0x42c80000u,0x42c80000u)));r0.y=nativeValue84.y;
vec4 nativeValue85=fma((r0).zzzz,uintBitsToFloat(uvec4(0xc357ee3fu,0xc0419cb2u,0x3fe74f9cu,0x00000000u)),uintBitsToFloat(uvec4(0x428b2ebcu,0x3fc49e13u,0x3f182d06u,0x00000000u)));r5.xyz=nativeValue85.xyz;
vec4 nativeValue86=fma((r0).zzzz,uintBitsToFloat(uvec4(0x00000000u,0xbea9ac9bu,0xbeb9f57bu,0xc0d4ca90u)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f84baa6u,0x4087f0e1u)));r7.yzw=nativeValue86.yzw;
vec4 nativeValue87=fma((r5).xyzx,(r7).xxxx,(r7).yzwy);r5.xyz=nativeValue87.xyz;
vec4 nativeValue88=uintBitsToFloat(uvec4(greaterThanEqual((r0).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x3e5a73f7u,0x3f3a06d9u,0x3f800000u))))*0xffffffffu);r7.xyzw=nativeValue88.xyzw;
vec4 nativeValue89=uintBitsToFloat((floatBitsToUint((r7).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r7.xyzw=nativeValue89.xyzw;
vec4 nativeValue90=((r7).yzwy)+((r7).xyzx);r7.xyz=nativeValue90.xyz;
vec4 nativeValue91=((r7).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r7.xyz=nativeValue91.xyz;
vec4 nativeValue92=((r7).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r7.xyz=nativeValue92.xyz;
vec4 nativeValue93=fract((r7).xyzx);r7.xyz=nativeValue93.xyz;
vec4 nativeValue94=((r5).xyzx)*((r7).xyzx);r5.xyz=nativeValue94.xyz;
vec4 nativeValue95=((r5).xxxy)+((r5).xxxy);r0.zw=nativeValue95.zw;
vec4 nativeValue96=((r0).wwww)+((r0).zzzz);r0.z=nativeValue96.z;
vec4 nativeValue97=sourceSat(fma((r5).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r0).zzzz));r0.z=nativeValue97.z;
vec4 nativeValue98=((r0).zzzz)*((r0).yyyy);r6.w=nativeValue98.w;
vec4 nativeValue99=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000006u,0x00000006u,0x00000006u,0x00000006u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).xxxx));r0.x=nativeValue99.x;
vec4 nativeValue100=(C_cb0[4]).xxxx;r9.z=nativeValue100.z;
vec4 nativeValue101=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r9.w=nativeValue101.w;
uint nativeUavAddress102=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress102<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress102]=(r9).xyzw;
vec4 nativeValue103=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r5.xyzw=nativeValue103.xyzw;
uint nativeUavAddress104=(floatBitsToUint((r5).xxxx)).x;
if(nativeUavAddress104<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress104]=(r1).xyzw;
uint nativeUavAddress105=(floatBitsToUint((r5).yyyy)).x;
if(nativeUavAddress105<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress105]=(r2).xyzw;
vec4 nativeValue106=(r9).xyxx;r3.xy=nativeValue106.xy;
uint nativeUavAddress107=(floatBitsToUint((r5).zzzz)).x;
if(nativeUavAddress107<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress107]=(r3).xyzw;
uint nativeUavAddress108=(floatBitsToUint((r5).wwww)).x;
if(nativeUavAddress108<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress108]=(r6).xyzw;
vec4 nativeValue109=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000005u,0x00000005u,0x00000005u,0x00000005u)))));r0.y=nativeValue109.y;
uint nativeUavAddress110=(floatBitsToUint((r0).yyyy)).x;
if(nativeUavAddress110<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress110]=(r4).xyzw;
}
return;
}

void main(){d2SourceCompute();}
