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
vec4 r0,r1,r2,r3,r4,r5,r6,r7,r8,r9,r10,r11,r12;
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
vec4 nativeValue11=sourceLoad_t0(floatBitsToUint((r0).wwww)).xyzw;r4.xy=nativeValue11.xy;
vec4 nativeValue12=sourceSat((r1).wwww);r0.y=nativeValue12.y;
vec4 nativeValue13=sourceSat((r3).wwww);r0.z=nativeValue13.z;
vec4 nativeValue14=fma((r0).zzzz,uintBitsToFloat(uvec4(0x401c5d18u,0x3eca5ca3u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0x3f1ad1afu,0x00000000u,0x00000000u)));r5.xy=nativeValue14.xy;
vec4 nativeValue15=uintBitsToFloat(uvec4(greaterThanEqual((r0).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x3e9731d3u,0x3f800000u,0x00000000u))))*0xffffffffu);r6.xyz=nativeValue15.xyz;
vec4 nativeValue16=uintBitsToFloat((floatBitsToUint((r6).xyxz))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x3f800000u)))));r6.xyw=nativeValue16.xyw;
vec4 nativeValue17=((r6).ywwy)+((r6).xywx);r6.xyz=nativeValue17.xyz;
vec4 nativeValue18=((r6).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r6.xyz=nativeValue18.xyz;
vec4 nativeValue19=((r6).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r6.xyz=nativeValue19.xyz;
vec4 nativeValue20=fract((r6).xyzx);r6.xyz=nativeValue20.xyz;
vec4 nativeValue21=((r5).xxxy)*((r6).xxxy);r0.zw=nativeValue21.zw;
vec4 nativeValue22=((r0).zzzw)*(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x40000000u,0x40000000u)));r0.zw=nativeValue22.zw;
vec4 nativeValue23=((r0).wwww)+((r0).zzzz);r0.z=nativeValue23.z;
vec4 nativeValue24=fma((r6).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r0).zzzz);r0.z=nativeValue24.z;
vec4 nativeValue25=fma((r6).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r0).zzzz);r0.z=nativeValue25.z;
vec4 nativeValue26=sourceMin((r0).zzzz,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.z=nativeValue26.z;
vec4 nativeValue27=fma((r0).zzzz,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)),uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r0.z=nativeValue27.z;
vec4 nativeValue28=((r0).zzzz)*((r0).yyyy);r5.z=nativeValue28.z;
vec4 nativeValue29=sourceSat((r4).xxxx);r0.z=nativeValue29.z;
vec4 nativeValue30=fma((r0).zzzz,uintBitsToFloat(uvec4(0x3d860a20u,0x416c5b6eu,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0xc15c5b6eu,0x00000000u,0x00000000u)));r6.xy=nativeValue30.xy;
vec4 nativeValue31=uintBitsToFloat(uvec4(greaterThanEqual((r0).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x3f6fbb84u,0x3f800000u,0x00000000u))))*0xffffffffu);r7.xyz=nativeValue31.xyz;
vec4 nativeValue32=uintBitsToFloat((floatBitsToUint((r7).xyxz))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x3f800000u)))));r7.xyw=nativeValue32.xyw;
vec4 nativeValue33=((r7).ywwy)+((r7).xywx);r7.xyz=nativeValue33.xyz;
vec4 nativeValue34=((r7).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r7.xyz=nativeValue34.xyz;
vec4 nativeValue35=((r7).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r7.xyz=nativeValue35.xyz;
vec4 nativeValue36=fract((r7).xyzx);r7.xyz=nativeValue36.xyz;
vec4 nativeValue37=((r6).xxxy)*((r7).xxxy);r0.zw=nativeValue37.zw;
vec4 nativeValue38=((r0).zzzw)*(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x40000000u,0x40000000u)));r0.zw=nativeValue38.zw;
vec4 nativeValue39=((r0).wwww)+((r0).zzzz);r0.z=nativeValue39.z;
vec4 nativeValue40=fma((r7).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r0).zzzz);r0.z=nativeValue40.z;
vec4 nativeValue41=sourceSat(fma((r7).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r0).zzzz));r0.z=nativeValue41.z;
vec4 nativeValue42=fma((r0).zzzz,uintBitsToFloat(uvec4(0x3ac49ba5u,0x3ac49ba5u,0x3ac49ba5u,0x3ac49ba5u)),uintBitsToFloat(uvec4(0x3a83126fu,0x3a83126fu,0x3a83126fu,0x3a83126fu)));r5.w=nativeValue42.w;
vec4 nativeValue43=fma((r0).yyyy,uintBitsToFloat(uvec4(0xc4ed8000u,0x402f953eu,0x3f800000u,0x3f52b314u)),uintBitsToFloat(uvec4(0x438c0000u,0xc090db21u,0x00000000u,0x3f75d0eau)));r6.xyzw=nativeValue43.xyzw;
vec4 nativeValue44=((r0).yyyy)*((r0).yyyy);r0.z=nativeValue44.z;
vec4 nativeValue45=fma((r6).xyxx,(r0).zzzz,(r6).zwzz);r6.xy=nativeValue45.xy;
vec4 nativeValue46=uintBitsToFloat(uvec4(greaterThanEqual((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3dcccccdu,0x3f800000u,0x00000000u))))*0xffffffffu);r7.xyz=nativeValue46.xyz;
vec4 nativeValue47=uintBitsToFloat((floatBitsToUint((r7).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r7.xyz=nativeValue47.xyz;
vec4 nativeValue48=((r7).yyyz)+((r7).xxxy);r6.zw=nativeValue48.zw;
vec4 nativeValue49=((r6).zzzw)+(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x358637bdu,0x358637bdu)));r6.zw=nativeValue49.zw;
vec4 nativeValue50=((r6).zzzw)*(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f000000u,0x3f000000u)));r6.zw=nativeValue50.zw;
vec4 nativeValue51=fract((r6).zzzw);r6.zw=nativeValue51.zw;
vec4 nativeValue52=((r6).xyxx)*((r6).zwzz);r6.xy=nativeValue52.xy;
vec4 nativeValue53=((r6).xyxx)+((r6).xyxx);r6.xy=nativeValue53.xy;
vec4 nativeValue54=sourceSat(((r6).yyyy)+((r6).xxxx));r6.x=nativeValue54.x;
vec4 nativeValue55=fma((r0).yyyy,uintBitsToFloat(uvec4(0x413d1850u,0x42c83130u,0xc3cc44b8u,0x4295e868u)),uintBitsToFloat(uvec4(0x3f9e8399u,0xc2395840u,0x43b433b0u,0xc2d00680u)));r7.xyzw=nativeValue55.xyzw;
vec4 nativeValue56=fma((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x41099678u,0xc2c6e148u,0x424233dcu)),uintBitsToFloat(uvec4(0x00000000u,0xbf056b33u,0x41101d88u,0xc0d40ad9u)));r8.xyzw=nativeValue56.xyzw;
vec4 nativeValue57=fma((r7).xyzw,(r0).zzzz,(r8).xyzw);r7.xyzw=nativeValue57.xyzw;
vec4 nativeValue58=uintBitsToFloat(uvec4(greaterThanEqual((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3e360b70u,0x3e8e38ebu,0x3ead82dcu))))*0xffffffffu);r8.xyzw=nativeValue58.xyzw;
vec4 nativeValue59=uintBitsToFloat((floatBitsToUint((r8).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r8.xyzw=nativeValue59.xyzw;
vec4 nativeValue60=((r8).yzwy)+((r8).xyzx);r8.xyz=nativeValue60.xyz;
vec4 nativeValue61=((r8).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r8.xyz=nativeValue61.xyz;
vec4 nativeValue62=((r8).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r8.xyz=nativeValue62.xyz;
vec4 nativeValue63=fract((r8).xyzx);r8.xyz=nativeValue63.xyz;
vec4 nativeValue64=((r7).xyzx)*((r8).xyzx);r7.xyz=nativeValue64.xyz;
vec4 nativeValue65=uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u));r0.w=nativeValue65.w;
vec4 nativeValue66=((r7).xyxx)*((r0).wwww);r7.xy=nativeValue66.xy;
vec4 nativeValue67=((r7).yyyy)+((r7).xxxx);r7.x=nativeValue67.x;
vec4 nativeValue68=fma((r0).wwww,(r7).zzzz,(r7).xxxx);r0.w=nativeValue68.w;
vec4 nativeValue69=fma((r7).wwww,(r8).wwww,(r0).wwww);r0.w=nativeValue69.w;
vec4 nativeValue70=fma((r0).yyyy,uintBitsToFloat(uvec4(0x414f17d0u,0xc20626c4u,0xc2c07f40u,0x438f0ce0u)),uintBitsToFloat(uvec4(0xc1b73cc0u,0x4241c3f0u,0x431f11e0u,0xc415a2b0u)));r7.xyzw=nativeValue70.xyzw;
vec4 nativeValue71=fma((r0).yyyy,uintBitsToFloat(uvec4(0x41535410u,0xc1ba6310u,0xc2b05320u,0x43cd61f0u)),uintBitsToFloat(uvec4(0xbfbf715cu,0x409764e9u,0x418aefa0u,0xc2b79880u)));r8.xyzw=nativeValue71.xyzw;
vec4 nativeValue72=fma((r0).yyyy,uintBitsToFloat(uvec4(0xc28f8848u,0xc11f15cdu,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x433ab918u,0x41fa769cu,0x00000000u,0x00000000u)));r9.xyz=nativeValue72.xyz;
vec4 nativeValue73=fma((r0).yyyy,uintBitsToFloat(uvec4(0xc3230f60u,0xc2032fbau,0xbbbf3bebu,0x00000000u)),uintBitsToFloat(uvec4(0x423f5720u,0x4136e741u,0x3bbf3bebu,0x00000000u)));r10.xyz=nativeValue73.xyz;
vec4 nativeValue74=fma((r7).xyzw,(r0).zzzz,(r8).xyzw);r7.xyzw=nativeValue74.xyzw;
vec4 nativeValue75=fma((r9).xyzx,(r0).zzzz,(r10).xyzx);r8.xyz=nativeValue75.xyz;
vec4 nativeValue76=uintBitsToFloat(uvec4(greaterThanEqual((r0).yyyy,uintBitsToFloat(uvec4(0x3ee7d285u,0x3f000000u,0x3f20b60fu,0x3f31c715u))))*0xffffffffu);r9.xyzw=nativeValue76.xyzw;
vec4 nativeValue77=uintBitsToFloat((floatBitsToUint((r9).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r10.xyzw=nativeValue77.xyzw;
vec4 nativeValue78=uintBitsToFloat(uvec4(greaterThanEqual((r0).yyyy,uintBitsToFloat(uvec4(0x3f400000u,0x3f582d7bu,0x3f7f49f1u,0x3f800000u))))*0xffffffffu);r11.xyzw=nativeValue78.xyzw;
vec4 nativeValue79=uintBitsToFloat((floatBitsToUint((r11).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r12.xyzw=nativeValue79.xyzw;
vec4 nativeValue80=((r10).yyzw)+((r10).xxyz);r9.yzw=nativeValue80.yzw;
vec4 nativeValue81=((r9).yyzw)+(uintBitsToFloat(uvec4(0x00000000u,0x358637bdu,0x358637bdu,0x358637bdu)));r9.yzw=nativeValue81.yzw;
vec4 nativeValue82=((r9).yyzw)*(uintBitsToFloat(uvec4(0x00000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r9.yzw=nativeValue82.yzw;
vec4 nativeValue83=fract((r9).yyzw);r9.yzw=nativeValue83.yzw;
vec4 nativeValue84=((r7).xyzx)*((r9).yzwy);r7.xyz=nativeValue84.xyz;
vec4 nativeValue85=((r12).yyzw)+((r12).xxyz);r9.yzw=nativeValue85.yzw;
vec4 nativeValue86=((r9).yyzw)+(uintBitsToFloat(uvec4(0x00000000u,0x358637bdu,0x358637bdu,0x358637bdu)));r9.yzw=nativeValue86.yzw;
vec4 nativeValue87=((r9).yyzw)*(uintBitsToFloat(uvec4(0x00000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r9.yzw=nativeValue87.yzw;
vec4 nativeValue88=fract((r9).yyzw);r9.yzw=nativeValue88.yzw;
vec4 nativeValue89=((r8).xyzx)*((r9).yzwy);r8.xyz=nativeValue89.xyz;
vec4 nativeValue90=uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u));r0.y=nativeValue90.y;
vec4 nativeValue91=((r7).xyxx)*((r0).yyyy);r7.xy=nativeValue91.xy;
vec4 nativeValue92=((r8).xyxx)+((r8).xyxx);r8.xy=nativeValue92.xy;
vec4 nativeValue93=((r7).yyyy)+((r7).xxxx);r0.z=nativeValue93.z;
vec4 nativeValue94=fma((r0).yyyy,(r7).zzzz,(r0).zzzz);r0.y=nativeValue94.y;
vec4 nativeValue95=fma((r7).wwww,(r10).wwww,(r0).yyyy);r0.y=nativeValue95.y;
vec4 nativeValue96=((r8).yyyy)+((r8).xxxx);r0.z=nativeValue96.z;
vec4 nativeValue97=fma((r8).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r0).zzzz);r0.z=nativeValue97.z;
vec4 nativeValue98=mix((r0).wwww,(r0).yyyy,notEqual(floatBitsToUint((r9).xxxx),uvec4(0u)));r0.y=nativeValue98.y;
vec4 nativeValue99=sourceSat(mix((r0).yyyy,(r0).zzzz,notEqual(floatBitsToUint((r11).xxxx),uvec4(0u))));r0.y=nativeValue99.y;
vec4 nativeValue100=fma((r0).yyyy,uintBitsToFloat(uvec4(0x43870000u,0x43870000u,0x43870000u,0x43870000u)),uintBitsToFloat(uvec4(0x41f00000u,0x41f00000u,0x41f00000u,0x41f00000u)));r6.y=nativeValue100.y;
vec4 nativeValue101=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000005u,0x00000005u,0x00000005u,0x00000005u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).xxxx));r0.x=nativeValue101.x;
uint nativeUavAddress102=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress102<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress102]=(r1).xyzw;
vec4 nativeValue103=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r1.xyzw=nativeValue103.xyzw;
uint nativeUavAddress104=(floatBitsToUint((r1).xxxx)).x;
if(nativeUavAddress104<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress104]=(r2).xyzw;
vec4 nativeValue105=(r3).xyxx;r5.xy=nativeValue105.xy;
uint nativeUavAddress106=(floatBitsToUint((r1).yyyy)).x;
if(nativeUavAddress106<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress106]=(r5).xyzw;
vec4 nativeValue107=(r3).zzzw;r6.zw=nativeValue107.zw;
uint nativeUavAddress108=(floatBitsToUint((r1).zzzz)).x;
if(nativeUavAddress108<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress108]=(r6).xyzw;
vec4 nativeValue109=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r4.zw=nativeValue109.zw;
uint nativeUavAddress110=(floatBitsToUint((r1).wwww)).x;
if(nativeUavAddress110<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress110]=(r4).xyzw;
}
return;
}

void main(){d2SourceCompute();}
