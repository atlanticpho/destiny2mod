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
vec4 nativeValue10=sourceLoad_t0(floatBitsToUint((r0).zzzz)).xyzw;r3.xyzw=nativeValue10.xyzw;
vec4 nativeValue11=sourceLoad_t0(floatBitsToUint((r0).wwww)).xyzw;r4.x=nativeValue11.x;
vec4 nativeValue12=sourceSat((r3).wwww);r0.y=nativeValue12.y;
vec4 nativeValue13=((r0).yyyy)+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.z=nativeValue13.z;
vec4 nativeValue14=sourceSat((r1).wwww);r0.w=nativeValue14.w;
vec4 nativeValue15=fma((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x441e469cu,0x417f8180u,0x3fb9b5e1u)),uintBitsToFloat(uvec4(0x00000000u,0xc2c7f110u,0xc1279530u,0xc025f9a0u)));r5.xyzw=nativeValue15.xyzw;
vec4 nativeValue16=fma((r0).wwww,uintBitsToFloat(uvec4(0x4184a764u,0x40ffd076u,0x40684029u,0x400c8fa8u)),uintBitsToFloat(uvec4(0x00000000u,0x3d4f9c20u,0x3dfb7bf2u,0x3e574b40u)));r6.xyzw=nativeValue16.xyzw;
vec4 nativeValue17=fma((r0).wwww,uintBitsToFloat(uvec4(0x3e1da09du,0xbe9693c0u,0x3fc14489u,0x3efe4b88u)),uintBitsToFloat(uvec4(0xbf785c25u,0x3e457ffau,0x3e9ddfa8u,0x3f1ac83fu)));r7.xyzw=nativeValue17.xyzw;
vec4 nativeValue18=((r0).wwww)*((r0).wwww);r8.x=nativeValue18.x;
vec4 nativeValue19=fma((r5).xyzw,(r8).xxxx,(r6).xyzw);r5.xyzw=nativeValue19.xyzw;
vec4 nativeValue20=fma((r7).xyxx,(r8).xxxx,(r7).zwzz);r6.xy=nativeValue20.xy;
vec4 nativeValue21=uintBitsToFloat(uvec4(greaterThanEqual((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x3bb60f1bu,0x3d638eb0u,0x3e4ccccdu))))*0xffffffffu);r7.xyzw=nativeValue21.xyzw;
vec4 nativeValue22=uintBitsToFloat((floatBitsToUint((r7).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r7.xyzw=nativeValue22.xyzw;
vec4 nativeValue23=uintBitsToFloat(uvec4(greaterThanEqual((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x3edb05b8u,0x3f5ddde3u,0x3f800000u))))*0xffffffffu);r8.yzw=nativeValue23.yzw;
vec4 nativeValue24=uintBitsToFloat((floatBitsToUint((r8).yzyw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x3f800000u)))));r9.xyw=nativeValue24.xyw;
vec4 nativeValue25=((r7).yzwy)+((r7).xyzx);r7.xyz=nativeValue25.xyz;
vec4 nativeValue26=((r7).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r7.xyz=nativeValue26.xyz;
vec4 nativeValue27=((r7).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r7.xyz=nativeValue27.xyz;
vec4 nativeValue28=fract((r7).xyzx);r7.xyz=nativeValue28.xyz;
vec4 nativeValue29=((r5).xyzx)*((r7).xyzx);r5.xyz=nativeValue29.xyz;
vec4 nativeValue30=((r9).ywwy)+((r9).xywx);r7.xyz=nativeValue30.xyz;
vec4 nativeValue31=((r7).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r7.xyz=nativeValue31.xyz;
vec4 nativeValue32=((r7).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r7.xyz=nativeValue32.xyz;
vec4 nativeValue33=fract((r7).xyzx);r7.xyz=nativeValue33.xyz;
vec4 nativeValue34=((r6).xyxx)*((r7).xyxx);r6.xy=nativeValue34.xy;
vec4 nativeValue35=uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u));r6.z=nativeValue35.z;
vec4 nativeValue36=((r5).xyxx)*((r6).zzzz);r5.xy=nativeValue36.xy;
vec4 nativeValue37=((r6).xyxx)*(uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x00000000u,0x00000000u)));r6.xy=nativeValue37.xy;
vec4 nativeValue38=((r5).yyyy)+((r5).xxxx);r5.x=nativeValue38.x;
vec4 nativeValue39=fma((r6).zzzz,(r5).zzzz,(r5).xxxx);r5.x=nativeValue39.x;
vec4 nativeValue40=fma((r5).wwww,(r7).wwww,(r5).xxxx);r5.x=nativeValue40.x;
vec4 nativeValue41=((r6).yyyy)+((r6).xxxx);r5.y=nativeValue41.y;
vec4 nativeValue42=fma((r7).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r5).yyyy);r5.y=nativeValue42.y;
vec4 nativeValue43=fma((r9).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r5).yyyy);r5.y=nativeValue43.y;
vec4 nativeValue44=sourceSat(mix((r5).xxxx,(r5).yyyy,notEqual(floatBitsToUint((r8).yyyy),uvec4(0u))));r5.x=nativeValue44.x;
vec4 nativeValue45=(-((r5).xxxx))+(uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)));r5.y=nativeValue45.y;
vec4 nativeValue46=((r0).zzzz)*((r5).yyyy);r6.z=nativeValue46.z;
vec4 nativeValue47=fma((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0xc0b4965fu,0xbe669be1u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0x3f800000u,0x3e669be1u,0x00000000u)));r5.yz=nativeValue47.yz;
vec4 nativeValue48=uintBitsToFloat(uvec4(greaterThanEqual((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3e126e98u,0x3f800000u,0x00000000u))))*0xffffffffu);r7.xyz=nativeValue48.xyz;
vec4 nativeValue49=uintBitsToFloat((floatBitsToUint((r7).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r7.xyz=nativeValue49.xyz;
vec4 nativeValue50=((r7).yyzy)+((r7).xxyx);r0.yz=nativeValue50.yz;
vec4 nativeValue51=((r0).yyzy)+(uintBitsToFloat(uvec4(0x00000000u,0x358637bdu,0x358637bdu,0x00000000u)));r0.yz=nativeValue51.yz;
vec4 nativeValue52=((r0).yyzy)*(uintBitsToFloat(uvec4(0x00000000u,0x3f000000u,0x3f000000u,0x00000000u)));r0.yz=nativeValue52.yz;
vec4 nativeValue53=fract((r0).yyzy);r0.yz=nativeValue53.yz;
vec4 nativeValue54=((r5).yyzy)*((r0).yyzy);r0.yz=nativeValue54.yz;
vec4 nativeValue55=((r0).yyzy)+((r0).yyzy);r0.yz=nativeValue55.yz;
vec4 nativeValue56=sourceSat(((r0).zzzz)+((r0).yyyy));r0.y=nativeValue56.y;
vec4 nativeValue57=fma((r0).yyyy,uintBitsToFloat(uvec4(0x3ba3d70au,0x3ba3d70au,0x3ba3d70au,0x3ba3d70au)),uintBitsToFloat(uvec4(0x3ba3d70au,0x3ba3d70au,0x3ba3d70au,0x3ba3d70au)));r0.y=nativeValue57.y;
vec4 nativeValue58=((r5).xxxx)*((r0).yyyy);r0.y=nativeValue58.y;
vec4 nativeValue59=((r0).yyyy)*(uintBitsToFloat(uvec4(0x40200000u,0x40200000u,0x40200000u,0x40200000u)));r0.y=nativeValue59.y;
vec4 nativeValue60=sourceSat(fma((C_cb0[7]).wwww,uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)),uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0xbf000000u,0xbf000000u))));r0.z=nativeValue60.z;
vec4 nativeValue61=fma((r0).zzzz,uintBitsToFloat(uvec4(0x3f400000u,0x3f400000u,0x3f400000u,0x3f400000u)),uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)));r0.z=nativeValue61.z;
vec4 nativeValue62=((r0).zzzz)*((r0).yyyy);r6.w=nativeValue62.w;
vec4 nativeValue63=sourceSat((C_cb0[3]).xxxx);r0.y=nativeValue63.y;
vec4 nativeValue64=fma((r0).yyyy,uintBitsToFloat(uvec4(0xbf0253cau,0xbf0253cau,0xbf0253cau,0xbf0253cau)),uintBitsToFloat(uvec4(0x3fc129e5u,0x3fc129e5u,0x3fc129e5u,0x3fc129e5u)));r0.z=nativeValue64.z;
vec4 nativeValue65=((r0).yyyy)*((r0).yyyy);r0.y=nativeValue65.y;
vec4 nativeValue66=((r0).yyyy)*((r0).zzzz);r0.y=nativeValue66.y;
vec4 nativeValue67=sourceMin((r0).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue67.y;
vec4 nativeValue68=sourceSat(((C_cb0[4]).xxxx)+((C_cb0[4]).xxxx));r0.z=nativeValue68.z;
vec4 nativeValue69=fma((r0).zzzz,uintBitsToFloat(uvec4(0x3fbf1972u,0xc090d9cfu,0xc006b65fu,0x3fc8840eu)),uintBitsToFloat(uvec4(0x3fa9e005u,0x40e743bfu,0x3fe36dfcu,0xc0beed48u)));r5.xyzw=nativeValue69.xyzw;
vec4 nativeValue70=fma((r0).zzzz,uintBitsToFloat(uvec4(0x00000000u,0xbfee8b7eu,0x3fedb5bfu,0x40e7c101u)),uintBitsToFloat(uvec4(0x00000000u,0x3e43e89bu,0xbf1c3b0cu,0xbfebd04au)));r7.xyzw=nativeValue70.xyzw;
vec4 nativeValue71=fma((r0).zzzz,uintBitsToFloat(uvec4(0x3c753826u,0x3c753826u,0x3c753826u,0x3c753826u)),uintBitsToFloat(uvec4(0x3f7c2b1fu,0x3f7c2b1fu,0x3f7c2b1fu,0x3f7c2b1fu)));r8.y=nativeValue71.y;
vec4 nativeValue72=((r0).zzzz)*((r0).zzzz);r8.z=nativeValue72.z;
vec4 nativeValue73=fma((r5).xyzw,(r8).zzzz,(r7).xyzw);r5.xyzw=nativeValue73.xyzw;
vec4 nativeValue74=uintBitsToFloat(uvec4(greaterThanEqual((r0).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x3e911106u,0x3f071c76u,0x3f416c1eu))))*0xffffffffu);r7.xyzw=nativeValue74.xyzw;
vec4 nativeValue75=uintBitsToFloat((floatBitsToUint((r7).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r7.xyzw=nativeValue75.xyzw;
vec4 nativeValue76=uintBitsToFloat(uvec4(greaterThanEqual((r0).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f7d27d4u,0x3f800000u))))*0xffffffffu);r8.zw=nativeValue76.zw;
vec4 nativeValue77=uintBitsToFloat((floatBitsToUint((r8).zwzz))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x00000000u)))));r9.xy=nativeValue77.xy;
vec4 nativeValue78=((r7).yzwy)+((r7).xyzx);r7.xyz=nativeValue78.xyz;
vec4 nativeValue79=((r7).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r7.xyz=nativeValue79.xyz;
vec4 nativeValue80=((r7).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r7.xyz=nativeValue80.xyz;
vec4 nativeValue81=fract((r7).xyzx);r7.xyz=nativeValue81.xyz;
vec4 nativeValue82=((r5).xyzx)*((r7).xyzx);r5.xyz=nativeValue82.xyz;
vec4 nativeValue83=((r9).yyyy)+((r9).xyxx);r7.xy=nativeValue83.xy;
vec4 nativeValue84=((r7).xyxx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x00000000u,0x00000000u)));r7.xy=nativeValue84.xy;
vec4 nativeValue85=((r7).xyxx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x00000000u,0x00000000u)));r7.xy=nativeValue85.xy;
vec4 nativeValue86=fract((r7).xyxx);r7.xy=nativeValue86.xy;
vec4 nativeValue87=((r8).yyyy)*((r7).xxxx);r0.z=nativeValue87.z;
vec4 nativeValue88=uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u));r7.x=nativeValue88.x;
vec4 nativeValue89=((r5).xyxx)*((r7).xxxx);r5.xy=nativeValue89.xy;
vec4 nativeValue90=((r0).zzzz)*(uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)));r0.z=nativeValue90.z;
vec4 nativeValue91=((r5).yyyy)+((r5).xxxx);r5.x=nativeValue91.x;
vec4 nativeValue92=fma((r7).xxxx,(r5).zzzz,(r5).xxxx);r5.x=nativeValue92.x;
vec4 nativeValue93=fma((r5).wwww,(r7).wwww,(r5).xxxx);r5.x=nativeValue93.x;
vec4 nativeValue94=fma((r7).yyyy,uintBitsToFloat(uvec4(0x40800000u,0x40800000u,0x40800000u,0x40800000u)),(r0).zzzz);r0.z=nativeValue94.z;
vec4 nativeValue95=fma((r9).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r0).zzzz);r0.z=nativeValue95.z;
vec4 nativeValue96=sourceSat(mix((r5).xxxx,(r0).zzzz,notEqual(floatBitsToUint((r8).zzzz),uvec4(0u))));r0.z=nativeValue96.z;
vec4 nativeValue97=((r0).zzzz)*((r0).yyyy);r0.y=nativeValue97.y;
vec4 nativeValue98=fma((r0).wwww,uintBitsToFloat(uvec4(0x3fbf1972u,0xc090d9cfu,0xc006b65fu,0x3fc8840eu)),uintBitsToFloat(uvec4(0x3fa9e005u,0x40e743bfu,0x3fe36dfcu,0xc0beed48u)));r5.xyzw=nativeValue98.xyzw;
vec4 nativeValue99=fma((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0xbfee8b7eu,0x3fedb5bfu,0x40e7c101u)),uintBitsToFloat(uvec4(0x00000000u,0x3e43e89bu,0xbf1c3b0cu,0xbfebd04au)));r7.xyzw=nativeValue99.xyzw;
vec4 nativeValue100=fma((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x3c753826u,0xc67c123cu,0xbfb432c2u)),uintBitsToFloat(uvec4(0x00000000u,0x3f7c2b1fu,0x4497a830u,0x3ee18f3fu)));r8.yzw=nativeValue100.yzw;
vec4 nativeValue101=fma((r5).xyzw,(r8).xxxx,(r7).xyzw);r5.xyzw=nativeValue101.xyzw;
vec4 nativeValue102=uintBitsToFloat(uvec4(greaterThanEqual((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x3e911106u,0x3f071c76u,0x3f416c1eu))))*0xffffffffu);r7.xyzw=nativeValue102.xyzw;
vec4 nativeValue103=uintBitsToFloat((floatBitsToUint((r7).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r7.xyzw=nativeValue103.xyzw;
vec4 nativeValue104=uintBitsToFloat(uvec4(greaterThanEqual((r0).wwww,uintBitsToFloat(uvec4(0x3f7d27d4u,0x3f800000u,0x00000000u,0x00000000u))))*0xffffffffu);r9.xy=nativeValue104.xy;
vec4 nativeValue105=uintBitsToFloat((floatBitsToUint((r9).xxyx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x3f800000u,0x3f800000u,0x00000000u)))));r9.yz=nativeValue105.yz;
vec4 nativeValue106=((r7).yzwy)+((r7).xyzx);r7.xyz=nativeValue106.xyz;
vec4 nativeValue107=((r7).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r7.xyz=nativeValue107.xyz;
vec4 nativeValue108=((r7).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r7.xyz=nativeValue108.xyz;
vec4 nativeValue109=fract((r7).xyzx);r7.xyz=nativeValue109.xyz;
vec4 nativeValue110=((r5).xyzx)*((r7).xyzx);r5.xyz=nativeValue110.xyz;
vec4 nativeValue111=((r9).zzzz)+((r9).yzyy);r7.xy=nativeValue111.xy;
vec4 nativeValue112=((r7).xyxx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x00000000u,0x00000000u)));r7.xy=nativeValue112.xy;
vec4 nativeValue113=((r7).xyxx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x00000000u,0x00000000u)));r7.xy=nativeValue113.xy;
vec4 nativeValue114=fract((r7).xyxx);r7.xy=nativeValue114.xy;
vec4 nativeValue115=((r8).yyyy)*((r7).xxxx);r0.z=nativeValue115.z;
vec4 nativeValue116=uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u));r7.x=nativeValue116.x;
vec4 nativeValue117=((r5).xyxx)*((r7).xxxx);r5.xy=nativeValue117.xy;
vec4 nativeValue118=((r0).zzzz)*(uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)));r0.z=nativeValue118.z;
vec4 nativeValue119=((r5).yyyy)+((r5).xxxx);r5.x=nativeValue119.x;
vec4 nativeValue120=fma((r7).xxxx,(r5).zzzz,(r5).xxxx);r5.x=nativeValue120.x;
vec4 nativeValue121=fma((r5).wwww,(r7).wwww,(r5).xxxx);r5.x=nativeValue121.x;
vec4 nativeValue122=fma((r7).yyyy,uintBitsToFloat(uvec4(0x40800000u,0x40800000u,0x40800000u,0x40800000u)),(r0).zzzz);r0.z=nativeValue122.z;
vec4 nativeValue123=fma((r9).zzzz,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r0).zzzz);r0.z=nativeValue123.z;
vec4 nativeValue124=sourceSat(mix((r5).xxxx,(r0).zzzz,notEqual(floatBitsToUint((r9).xxxx),uvec4(0u))));r0.z=nativeValue124.z;
vec4 nativeValue125=((r0).zzzz)*((r0).yyyy);r5.x=nativeValue125.x;
vec4 nativeValue126=sourceSat((r4).xxxx);r0.y=nativeValue126.y;
vec4 nativeValue127=fma((r0).yyyy,uintBitsToFloat(uvec4(0x3dd529feu,0x414dc36fu,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0xc13dc36fu,0x00000000u,0x00000000u)));r7.xy=nativeValue127.xy;
vec4 nativeValue128=uintBitsToFloat(uvec4(greaterThanEqual((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3f6e0525u,0x3f800000u,0x00000000u))))*0xffffffffu);r9.xyz=nativeValue128.xyz;
vec4 nativeValue129=uintBitsToFloat((floatBitsToUint((r9).xyxz))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x3f800000u)))));r9.xyw=nativeValue129.xyw;
vec4 nativeValue130=((r9).ywwy)+((r9).xywx);r9.xyz=nativeValue130.xyz;
vec4 nativeValue131=((r9).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r9.xyz=nativeValue131.xyz;
vec4 nativeValue132=((r9).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r9.xyz=nativeValue132.xyz;
vec4 nativeValue133=fract((r9).xyzx);r9.xyz=nativeValue133.xyz;
vec4 nativeValue134=((r7).xxyx)*((r9).xxyx);r0.yz=nativeValue134.yz;
vec4 nativeValue135=((r0).yyzy)*(uintBitsToFloat(uvec4(0x00000000u,0x40000000u,0x40000000u,0x00000000u)));r0.yz=nativeValue135.yz;
vec4 nativeValue136=((r0).zzzz)+((r0).yyyy);r0.y=nativeValue136.y;
vec4 nativeValue137=fma((r9).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r0).yyyy);r0.y=nativeValue137.y;
vec4 nativeValue138=sourceSat(fma((r9).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r0).yyyy));r0.y=nativeValue138.y;
vec4 nativeValue139=fma((r0).yyyy,uintBitsToFloat(uvec4(0x43d20000u,0x43d20000u,0x43d20000u,0x43d20000u)),uintBitsToFloat(uvec4(0x42a00000u,0x42a00000u,0x42a00000u,0x42a00000u)));r0.y=nativeValue139.y;
vec4 nativeValue140=fma((r0).wwww,uintBitsToFloat(uvec4(0xbea9ac9bu,0xbd09331au,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0x3f80188bu,0x00000000u,0x00000000u)));r7.xy=nativeValue140.xy;
vec4 nativeValue141=fma((r8).zwzz,(r8).xxxx,(r7).xyxx);r7.xy=nativeValue141.xy;
vec4 nativeValue142=uintBitsToFloat(uvec4(greaterThanEqual((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x3d4ccccdu,0x3f800000u,0x00000000u))))*0xffffffffu);r8.xyz=nativeValue142.xyz;
vec4 nativeValue143=uintBitsToFloat((floatBitsToUint((r8).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r8.xyz=nativeValue143.xyz;
vec4 nativeValue144=((r8).yyyz)+((r8).xxxy);r0.zw=nativeValue144.zw;
vec4 nativeValue145=((r0).zzzw)+(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x358637bdu,0x358637bdu)));r0.zw=nativeValue145.zw;
vec4 nativeValue146=((r0).zzzw)*(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f000000u,0x3f000000u)));r0.zw=nativeValue146.zw;
vec4 nativeValue147=fract((r0).zzzw);r0.zw=nativeValue147.zw;
vec4 nativeValue148=((r7).xxxy)*((r0).zzzw);r0.zw=nativeValue148.zw;
vec4 nativeValue149=((r0).zzzw)+((r0).zzzw);r0.zw=nativeValue149.zw;
vec4 nativeValue150=sourceSat(((r0).wwww)+((r0).zzzz));r0.z=nativeValue150.z;
vec4 nativeValue151=((r0).zzzz)*((r0).yyyy);r5.y=nativeValue151.y;
vec4 nativeValue152=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000005u,0x00000005u,0x00000005u,0x00000005u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).xxxx));r0.x=nativeValue152.x;
uint nativeUavAddress153=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress153<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress153]=(r1).xyzw;
vec4 nativeValue154=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r1.xyzw=nativeValue154.xyzw;
uint nativeUavAddress155=(floatBitsToUint((r1).xxxx)).x;
if(nativeUavAddress155<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress155]=(r2).xyzw;
vec4 nativeValue156=(r3).xyxx;r6.xy=nativeValue156.xy;
uint nativeUavAddress157=(floatBitsToUint((r1).yyyy)).x;
if(nativeUavAddress157<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress157]=(r6).xyzw;
vec4 nativeValue158=(r3).zzzw;r5.zw=nativeValue158.zw;
uint nativeUavAddress159=(floatBitsToUint((r1).zzzz)).x;
if(nativeUavAddress159<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress159]=(r5).xyzw;
vec4 nativeValue160=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r4.yzw=nativeValue160.yzw;
uint nativeUavAddress161=(floatBitsToUint((r1).wwww)).x;
if(nativeUavAddress161<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress161]=(r4).xyzw;
}
return;
}

void main(){d2SourceCompute();}
