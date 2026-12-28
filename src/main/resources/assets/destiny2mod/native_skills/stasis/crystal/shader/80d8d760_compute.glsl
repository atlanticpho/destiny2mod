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
vec4 r0,r1,r2,r3,r4,r5,r6,r7,r8,r9,r10,r11;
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
vec4 nativeValue9=sourceLoad_t0(floatBitsToUint((r0).zzzz)).zxyw;r0.yz=nativeValue9.yz;
vec4 nativeValue10=sourceSat((r1).wwww);r0.w=nativeValue10.w;
vec4 nativeValue11=fma((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x441e469cu,0x417f8180u,0x3fb9b5e1u)),uintBitsToFloat(uvec4(0x00000000u,0xc2c7f110u,0xc1279530u,0xc025f9a0u)));r3.xyzw=nativeValue11.xyzw;
vec4 nativeValue12=fma((r0).wwww,uintBitsToFloat(uvec4(0x4184a764u,0x40ffd076u,0x40684029u,0x400c8fa8u)),uintBitsToFloat(uvec4(0x00000000u,0x3d4f9c20u,0x3dfb7bf2u,0x3e574b40u)));r4.xyzw=nativeValue12.xyzw;
vec4 nativeValue13=fma((r0).wwww,uintBitsToFloat(uvec4(0x3e1da09du,0xbe9693c0u,0x3fc14489u,0x3efe4b88u)),uintBitsToFloat(uvec4(0xbf785c25u,0x3e457ffau,0x3e9ddfa8u,0x3f1ac83fu)));r5.xyzw=nativeValue13.xyzw;
vec4 nativeValue14=((r0).wwww)*((r0).wwww);r6.x=nativeValue14.x;
vec4 nativeValue15=fma((r3).xyzw,(r6).xxxx,(r4).xyzw);r3.xyzw=nativeValue15.xyzw;
vec4 nativeValue16=fma((r5).xyxx,(r6).xxxx,(r5).zwzz);r4.xy=nativeValue16.xy;
vec4 nativeValue17=uintBitsToFloat(uvec4(greaterThanEqual((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x3bb60f1bu,0x3d638eb0u,0x3e4ccccdu))))*0xffffffffu);r5.xyzw=nativeValue17.xyzw;
vec4 nativeValue18=uintBitsToFloat((floatBitsToUint((r5).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r5.xyzw=nativeValue18.xyzw;
vec4 nativeValue19=uintBitsToFloat(uvec4(greaterThanEqual((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x3edb05b8u,0x3f5ddde3u,0x3f800000u))))*0xffffffffu);r6.yzw=nativeValue19.yzw;
vec4 nativeValue20=uintBitsToFloat((floatBitsToUint((r6).yzyw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x3f800000u)))));r7.xyw=nativeValue20.xyw;
vec4 nativeValue21=((r5).yzwy)+((r5).xyzx);r5.xyz=nativeValue21.xyz;
vec4 nativeValue22=((r5).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r5.xyz=nativeValue22.xyz;
vec4 nativeValue23=((r5).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r5.xyz=nativeValue23.xyz;
vec4 nativeValue24=fract((r5).xyzx);r5.xyz=nativeValue24.xyz;
vec4 nativeValue25=((r3).xyzx)*((r5).xyzx);r3.xyz=nativeValue25.xyz;
vec4 nativeValue26=((r7).ywwy)+((r7).xywx);r5.xyz=nativeValue26.xyz;
vec4 nativeValue27=((r5).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r5.xyz=nativeValue27.xyz;
vec4 nativeValue28=((r5).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r5.xyz=nativeValue28.xyz;
vec4 nativeValue29=fract((r5).xyzx);r5.xyz=nativeValue29.xyz;
vec4 nativeValue30=((r4).xyxx)*((r5).xyxx);r4.xy=nativeValue30.xy;
vec4 nativeValue31=uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u));r4.z=nativeValue31.z;
vec4 nativeValue32=((r3).xyxx)*((r4).zzzz);r3.xy=nativeValue32.xy;
vec4 nativeValue33=((r4).xyxx)*(uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x00000000u,0x00000000u)));r4.xy=nativeValue33.xy;
vec4 nativeValue34=((r3).yyyy)+((r3).xxxx);r3.x=nativeValue34.x;
vec4 nativeValue35=fma((r4).zzzz,(r3).zzzz,(r3).xxxx);r3.x=nativeValue35.x;
vec4 nativeValue36=fma((r3).wwww,(r5).wwww,(r3).xxxx);r3.x=nativeValue36.x;
vec4 nativeValue37=((r4).yyyy)+((r4).xxxx);r3.y=nativeValue37.y;
vec4 nativeValue38=fma((r5).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r3).yyyy);r3.y=nativeValue38.y;
vec4 nativeValue39=fma((r7).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r3).yyyy);r3.y=nativeValue39.y;
vec4 nativeValue40=sourceSat(mix((r3).xxxx,(r3).yyyy,notEqual(floatBitsToUint((r6).yyyy),uvec4(0u))));r3.x=nativeValue40.x;
vec4 nativeValue41=fma((r3).xxxx,uintBitsToFloat(uvec4(0x3f333333u,0x3f333333u,0x3f333333u,0x3f333333u)),uintBitsToFloat(uvec4(0x3d4ccccdu,0x3d4ccccdu,0x3d4ccccdu,0x3d4ccccdu)));r3.w=nativeValue41.w;
vec4 nativeValue42=fma((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0xc3b19d60u,0xc1b26780u,0xc04e12e0u)),uintBitsToFloat(uvec4(0x00000000u,0x42a4c654u,0x41871ed0u,0x40d96af0u)));r4.xyzw=nativeValue42.xyzw;
vec4 nativeValue43=fma((r0).wwww,uintBitsToFloat(uvec4(0xc1465a8bu,0xc1226600u,0xc0bb96d1u,0xc0821b9bu)),uintBitsToFloat(uvec4(0x3f800000u,0x3f7218bdu,0x3f5a25fau,0x3f3e9531u)));r5.xyzw=nativeValue43.xyzw;
vec4 nativeValue44=fma((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x3fde0dfeu,0xc00c7ac0u,0x3c753826u)),uintBitsToFloat(uvec4(0x00000000u,0x3fc597ffu,0x3f053c79u,0x3f7c2b1fu)));r6.yzw=nativeValue44.yzw;
vec4 nativeValue45=fma((r4).xyzw,(r6).xxxx,(r5).xyzw);r4.xyzw=nativeValue45.xyzw;
vec4 nativeValue46=fma((r6).yyyy,(r6).xxxx,(r6).zzzz);r5.x=nativeValue46.x;
vec4 nativeValue47=uintBitsToFloat(uvec4(greaterThanEqual((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x3c80c954u,0x3d97c88eu,0x3e412dfdu))))*0xffffffffu);r7.xyzw=nativeValue47.xyzw;
vec4 nativeValue48=uintBitsToFloat((floatBitsToUint((r7).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r7.xyzw=nativeValue48.xyzw;
vec4 nativeValue49=uintBitsToFloat(uvec4(greaterThanEqual((r0).wwww,uintBitsToFloat(uvec4(0x3eb23b58u,0x3ecefa83u,0x3f7d27d4u,0x3f800000u))))*0xffffffffu);r8.xyzw=nativeValue49.xyzw;
vec4 nativeValue50=uintBitsToFloat((floatBitsToUint((r8).xwyz))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r9.xyzw=nativeValue50.xyzw;
vec4 nativeValue51=((r7).yyzw)+((r7).xxyz);r5.yzw=nativeValue51.yzw;
vec4 nativeValue52=((r5).yyzw)+(uintBitsToFloat(uvec4(0x00000000u,0x358637bdu,0x358637bdu,0x358637bdu)));r5.yzw=nativeValue52.yzw;
vec4 nativeValue53=((r5).yyzw)*(uintBitsToFloat(uvec4(0x00000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r5.yzw=nativeValue53.yzw;
vec4 nativeValue54=fract((r5).yyzw);r5.yzw=nativeValue54.yzw;
vec4 nativeValue55=((r4).xyzx)*((r5).yzwy);r4.xyz=nativeValue55.xyz;
vec4 nativeValue56=((r9).zzyy)+((r9).xxwy);r5.yzw=nativeValue56.yzw;
vec4 nativeValue57=((r5).yyzw)+(uintBitsToFloat(uvec4(0x00000000u,0x358637bdu,0x358637bdu,0x358637bdu)));r5.yzw=nativeValue57.yzw;
vec4 nativeValue58=((r5).yyzw)*(uintBitsToFloat(uvec4(0x00000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r5.yzw=nativeValue58.yzw;
vec4 nativeValue59=fract((r5).yyzw);r5.yzw=nativeValue59.yzw;
vec4 nativeValue60=uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u));r6.y=nativeValue60.y;
vec4 nativeValue61=((r4).xyxx)*((r6).yyyy);r4.xy=nativeValue61.xy;
vec4 nativeValue62=vec4(dot(((r5).yyyy).xy,((r5).xxxx).xy));r5.x=nativeValue62.x;
vec4 nativeValue63=((r4).yyyy)+((r4).xxxx);r4.x=nativeValue63.x;
vec4 nativeValue64=fma((r6).yyyy,(r4).zzzz,(r4).xxxx);r4.x=nativeValue64.x;
vec4 nativeValue65=fma((r4).wwww,(r7).wwww,(r4).xxxx);r4.x=nativeValue65.x;
vec4 nativeValue66=sourceSat(mix((r4).xxxx,(r5).xxxx,notEqual(floatBitsToUint((r8).xxxx),uvec4(0u))));r4.x=nativeValue66.x;
vec4 nativeValue67=((r4).xxxx)*(uintBitsToFloat(uvec4(0x3fc76c8bu,0x3fc76c8bu,0x3fc76c8bu,0x3fc76c8bu)));r7.x=nativeValue67.x;
vec4 nativeValue68=fma((r0).wwww,uintBitsToFloat(uvec4(0x3fbf1972u,0xc090d9cfu,0xc006b65fu,0x3fc8840eu)),uintBitsToFloat(uvec4(0x3fa9e005u,0x40e743bfu,0x3fe36dfcu,0xc0beed48u)));r10.xyzw=nativeValue68.xyzw;
vec4 nativeValue69=fma((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0xbfee8b7eu,0x3fedb5bfu,0x40e7c101u)),uintBitsToFloat(uvec4(0x00000000u,0x3e43e89bu,0xbf1c3b0cu,0xbfebd04au)));r11.xyzw=nativeValue69.xyzw;
vec4 nativeValue70=fma((r10).xyzw,(r6).xxxx,(r11).xyzw);r10.xyzw=nativeValue70.xyzw;
vec4 nativeValue71=uintBitsToFloat(uvec4(greaterThanEqual((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x3e911106u,0x3f071c76u,0x3f416c1eu))))*0xffffffffu);r11.xyzw=nativeValue71.xyzw;
vec4 nativeValue72=uintBitsToFloat((floatBitsToUint((r11).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r11.xyzw=nativeValue72.xyzw;
vec4 nativeValue73=((r11).yyzw)+((r11).xxyz);r4.yzw=nativeValue73.yzw;
vec4 nativeValue74=((r4).yyzw)+(uintBitsToFloat(uvec4(0x00000000u,0x358637bdu,0x358637bdu,0x358637bdu)));r4.yzw=nativeValue74.yzw;
vec4 nativeValue75=((r4).yyzw)*(uintBitsToFloat(uvec4(0x00000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r4.yzw=nativeValue75.yzw;
vec4 nativeValue76=fract((r4).yyzw);r4.yzw=nativeValue76.yzw;
vec4 nativeValue77=((r10).xxyz)*((r4).yyzw);r4.yzw=nativeValue77.yzw;
vec4 nativeValue78=((r6).wwww)*((r5).zzzz);r5.x=nativeValue78.x;
vec4 nativeValue79=uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u));r5.y=nativeValue79.y;
vec4 nativeValue80=((r4).yyzy)*((r5).yyyy);r4.yz=nativeValue80.yz;
vec4 nativeValue81=((r5).xxxx)*(uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)));r5.x=nativeValue81.x;
vec4 nativeValue82=((r4).zzzz)+((r4).yyyy);r4.y=nativeValue82.y;
vec4 nativeValue83=fma((r5).yyyy,(r4).wwww,(r4).yyyy);r4.y=nativeValue83.y;
vec4 nativeValue84=fma((r10).wwww,(r11).wwww,(r4).yyyy);r4.y=nativeValue84.y;
vec4 nativeValue85=fma((r5).wwww,uintBitsToFloat(uvec4(0x40800000u,0x40800000u,0x40800000u,0x40800000u)),(r5).xxxx);r4.z=nativeValue85.z;
vec4 nativeValue86=fma((r9).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r4).zzzz);r4.z=nativeValue86.z;
vec4 nativeValue87=sourceSat(mix((r4).yyyy,(r4).zzzz,notEqual(floatBitsToUint((r8).zzzz),uvec4(0u))));r4.y=nativeValue87.y;
vec4 nativeValue88=((r4).yyyy)+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r4.y=nativeValue88.y;
vec4 nativeValue89=fma((r4).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0xbf000000u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0x3f000000u,0x00000000u,0x00000000u)));r3.xy=nativeValue89.xy;
vec4 nativeValue90=fma((r0).wwww,uintBitsToFloat(uvec4(0x42e51780u,0x42cea0c0u,0x4293e000u,0x00000000u)),uintBitsToFloat(uvec4(0xc2603930u,0xc2593540u,0xc2360ed0u,0x00000000u)));r5.xyzw=nativeValue90.xyzw;
vec4 nativeValue91=fma((r0).wwww,uintBitsToFloat(uvec4(0x41341b1au,0x413166e0u,0x4122ad60u,0x3f9f35c2u)),uintBitsToFloat(uvec4(0x00000000u,0x3bab14ecu,0x3d1cf67bu,0x3f1a20bcu)));r8.xyzw=nativeValue91.xyzw;
vec4 nativeValue92=fma((r0).wwww,uintBitsToFloat(uvec4(0x4086867fu,0x3e2f4e44u,0x4019c854u,0x3f1d3826u)),uintBitsToFloat(uvec4(0xc0a6f67fu,0xbf0c152bu,0x3f0921ffu,0x3f430974u)));r9.xyzw=nativeValue92.xyzw;
vec4 nativeValue93=fma((r5).xyzw,(r6).xxxx,(r8).xyzw);r5.xyzw=nativeValue93.xyzw;
vec4 nativeValue94=fma((r9).xxyx,(r6).xxxx,(r9).zzwz);r4.yz=nativeValue94.yz;
vec4 nativeValue95=uintBitsToFloat(uvec4(greaterThanEqual((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x3d3fc86du,0x3db9e9d1u,0x3e18a505u))))*0xffffffffu);r8.xyzw=nativeValue95.xyzw;
vec4 nativeValue96=uintBitsToFloat((floatBitsToUint((r8).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r8.xyzw=nativeValue96.xyzw;
vec4 nativeValue97=uintBitsToFloat(uvec4(greaterThanEqual((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x3e3020c5u,0x3ed9999au,0x3f800000u))))*0xffffffffu);r6.yzw=nativeValue97.yzw;
vec4 nativeValue98=uintBitsToFloat((floatBitsToUint((r6).yzyw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x3f800000u)))));r9.xyw=nativeValue98.xyw;
vec4 nativeValue99=((r8).yzwy)+((r8).xyzx);r8.xyz=nativeValue99.xyz;
vec4 nativeValue100=((r8).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r8.xyz=nativeValue100.xyz;
vec4 nativeValue101=((r8).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r8.xyz=nativeValue101.xyz;
vec4 nativeValue102=fract((r8).xyzx);r8.xyz=nativeValue102.xyz;
vec4 nativeValue103=((r5).xyzx)*((r8).xyzx);r5.xyz=nativeValue103.xyz;
vec4 nativeValue104=((r9).ywwy)+((r9).xywx);r8.xyz=nativeValue104.xyz;
vec4 nativeValue105=((r8).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r8.xyz=nativeValue105.xyz;
vec4 nativeValue106=((r8).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r8.xyz=nativeValue106.xyz;
vec4 nativeValue107=fract((r8).xyzx);r8.xyz=nativeValue107.xyz;
vec4 nativeValue108=((r4).yyzy)*((r8).xxyx);r4.yz=nativeValue108.yz;
vec4 nativeValue109=uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u));r4.w=nativeValue109.w;
vec4 nativeValue110=((r5).xyxx)*((r4).wwww);r5.xy=nativeValue110.xy;
vec4 nativeValue111=((r4).yyzy)*(uintBitsToFloat(uvec4(0x00000000u,0x40000000u,0x40000000u,0x00000000u)));r4.yz=nativeValue111.yz;
vec4 nativeValue112=((r5).yyyy)+((r5).xxxx);r5.x=nativeValue112.x;
vec4 nativeValue113=fma((r4).wwww,(r5).zzzz,(r5).xxxx);r4.w=nativeValue113.w;
vec4 nativeValue114=fma((r5).wwww,(r8).wwww,(r4).wwww);r4.w=nativeValue114.w;
vec4 nativeValue115=((r4).zzzz)+((r4).yyyy);r4.y=nativeValue115.y;
vec4 nativeValue116=fma((r8).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r4).yyyy);r4.y=nativeValue116.y;
vec4 nativeValue117=fma((r9).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r4).yyyy);r4.y=nativeValue117.y;
vec4 nativeValue118=sourceSat(mix((r4).wwww,(r4).yyyy,notEqual(floatBitsToUint((r6).yyyy),uvec4(0u))));r4.y=nativeValue118.y;
vec4 nativeValue119=fma((r4).yyyy,uintBitsToFloat(uvec4(0x3f333333u,0x3f333333u,0x3f333333u,0x00000000u)),uintBitsToFloat(uvec4(0x3e99999au,0x3e99999au,0x3e99999au,0x00000000u)));r5.xyz=nativeValue119.xyz;
vec4 nativeValue120=fma((r0).wwww,uintBitsToFloat(uvec4(0x42250218u,0xbe08dc55u,0xbfcd92b0u,0xbf1fd135u)),uintBitsToFloat(uvec4(0xc186a358u,0x3efd51d7u,0x3f800011u,0x3e86bebeu)));r8.xyzw=nativeValue120.xyzw;
vec4 nativeValue121=fma((r8).xxyx,(r6).xxxx,(r8).zzwz);r4.yz=nativeValue121.yz;
vec4 nativeValue122=uintBitsToFloat(uvec4(greaterThanEqual((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x358637bdu,0x3e9c28f6u,0x3f800000u))))*0xffffffffu);r8.xyzw=nativeValue122.xyzw;
vec4 nativeValue123=uintBitsToFloat((floatBitsToUint((r8).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r8.xyzw=nativeValue123.xyzw;
vec4 nativeValue124=((r8).yyzw)+((r8).xxyz);r6.yzw=nativeValue124.yzw;
vec4 nativeValue125=((r6).yyzw)+(uintBitsToFloat(uvec4(0x00000000u,0x358637bdu,0x358637bdu,0x358637bdu)));r6.yzw=nativeValue125.yzw;
vec4 nativeValue126=((r6).yyzw)*(uintBitsToFloat(uvec4(0x00000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r6.yzw=nativeValue126.yzw;
vec4 nativeValue127=fract((r6).yyzw);r6.yzw=nativeValue127.yzw;
vec4 nativeValue128=((r4).yyyz)*((r6).zzzw);r6.zw=nativeValue128.zw;
vec4 nativeValue129=((r6).yyzy)+((r6).yyzy);r4.yz=nativeValue129.yz;
vec4 nativeValue130=((r4).zzzz)+((r4).yyyy);r4.y=nativeValue130.y;
vec4 nativeValue131=sourceSat(fma((r6).wwww,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r4).yyyy));r8.x=nativeValue131.x;
vec4 nativeValue132=fma((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x44a41c1au,0xbccc3a00u,0x3ab19a41u)),uintBitsToFloat(uvec4(0x00000000u,0xc35d5740u,0x3e0fce31u,0x3d6a9824u)));r4.yzw=nativeValue132.yzw;
vec4 nativeValue133=fma((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0xbe518a44u,0xbdf2eb5fu)),uintBitsToFloat(uvec4(0x00000000u,0x3f800000u,0x3db6aa4cu,0x3d75b1c8u)));r6.yzw=nativeValue133.yzw;
vec4 nativeValue134=fma((r4).yyzw,(r6).xxxx,(r6).yyzw);r4.yzw=nativeValue134.yzw;
vec4 nativeValue135=uintBitsToFloat(uvec4(greaterThanEqual((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x3de56042u,0x3f61b08au,0x3f800000u))))*0xffffffffu);r6.xyzw=nativeValue135.xyzw;
vec4 nativeValue136=uintBitsToFloat((floatBitsToUint((r6).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r6.xyzw=nativeValue136.xyzw;
vec4 nativeValue137=((r6).yzwy)+((r6).xyzx);r6.xyz=nativeValue137.xyz;
vec4 nativeValue138=((r6).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r6.xyz=nativeValue138.xyz;
vec4 nativeValue139=((r6).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r6.xyz=nativeValue139.xyz;
vec4 nativeValue140=fract((r6).xyzx);r6.xyz=nativeValue140.xyz;
vec4 nativeValue141=((r4).yyzw)*((r6).xxyz);r4.yzw=nativeValue141.yzw;
vec4 nativeValue142=((r4).yyzy)+((r4).yyzy);r4.yz=nativeValue142.yz;
vec4 nativeValue143=((r4).zzzz)+((r4).yyyy);r0.w=nativeValue143.w;
vec4 nativeValue144=sourceSat(fma((r4).wwww,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r0).wwww));r0.w=nativeValue144.w;
vec4 nativeValue145=((r0).wwww)+(uintBitsToFloat(uvec4(0x00000000u,0x80000000u,0xbf000000u,0x00000000u)));r4.yz=nativeValue145.yz;
vec4 nativeValue146=sourceSat(((r4).yyzy)+((r4).yyzy));r4.yz=nativeValue146.yz;
vec4 nativeValue147=((r4).yyzy)*(uintBitsToFloat(uvec4(0x00000000u,0x41100000u,0x42b40000u,0x00000000u)));r4.yz=nativeValue147.yz;
vec4 nativeValue148=vec4(dot((uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x00000000u))).xy,((r4).yzyy).xy));r0.w=nativeValue148.w;
vec4 nativeValue149=((r0).wwww)+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r8.y=nativeValue149.y;
vec4 nativeValue150=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000007u,0x00000007u,0x00000007u,0x00000007u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).xxxx));r0.x=nativeValue150.x;
uint nativeUavAddress151=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress151<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress151]=uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x00000000u));
vec4 nativeValue152=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r6.xyzw=nativeValue152.xyzw;
vec4 nativeValue153=fma(-((r4).xxxx),uintBitsToFloat(uvec4(0x3f476c8bu,0x3f476c8bu,0x3f476c8bu,0x3f476c8bu)),uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r7.z=nativeValue153.z;
uint nativeUavAddress154=(floatBitsToUint((r6).xxxx)).x;
if(nativeUavAddress154<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress154]=(r7).xxzz;
uint nativeUavAddress155=(floatBitsToUint((r6).yyyy)).x;
if(nativeUavAddress155<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress155]=(r1).xyzw;
uint nativeUavAddress156=(floatBitsToUint((r6).zzzz)).x;
if(nativeUavAddress156<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress156]=(r2).xyzw;
vec4 nativeValue157=(r0).yyyy;r5.w=nativeValue157.w;
uint nativeUavAddress158=(floatBitsToUint((r6).wwww)).x;
if(nativeUavAddress158<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress158]=(r5).xyzw;
vec4 nativeValue159=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000005u,0x00000000u,0x00000006u)))));r0.yw=nativeValue159.yw;
vec4 nativeValue160=(r0).zzzz;r3.z=nativeValue160.z;
uint nativeUavAddress161=(floatBitsToUint((r0).yyyy)).x;
if(nativeUavAddress161<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress161]=(r3).xyzw;
vec4 nativeValue162=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r8.zw=nativeValue162.zw;
uint nativeUavAddress163=(floatBitsToUint((r0).wwww)).x;
if(nativeUavAddress163<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress163]=(r8).xyzw;
}
return;
}

void main(){d2SourceCompute();}
