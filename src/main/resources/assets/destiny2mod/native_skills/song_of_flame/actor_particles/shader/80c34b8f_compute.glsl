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
vec4 nativeValue5=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000003u,0x00000003u,0x00000003u,0x00000003u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).yyyy));r0.y=nativeValue5.y;
vec4 nativeValue6=sourceLoad_t0(floatBitsToUint((r0).yyyy)).xyzw;r1.xyzw=nativeValue6.xyzw;
vec4 nativeValue7=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000001u,0x00000002u,0x00000000u)))));r0.yz=nativeValue7.yz;
vec4 nativeValue8=sourceLoad_t0(floatBitsToUint((r0).yyyy)).xyzw;r2.xyzw=nativeValue8.xyzw;
vec4 nativeValue9=sourceLoad_t0(floatBitsToUint((r0).zzzz)).xyzw;r3.xyzw=nativeValue9.xyzw;
vec4 nativeValue10=sourceSat((r3).zzww);r4.xyzw=nativeValue10.xyzw;
vec4 nativeValue11=fma((r4).yyyy,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue11.y;
vec4 nativeValue12=sourceSat((r1).wwww);r0.z=nativeValue12.z;
vec4 nativeValue13=fma((r0).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x441e469cu,0x417f8180u,0x3fb9b5e1u)),uintBitsToFloat(uvec4(0x00000000u,0xc2c7f110u,0xc1279530u,0xc025f9a0u)));r5.xyzw=nativeValue13.xyzw;
vec4 nativeValue14=fma((r0).zzzz,uintBitsToFloat(uvec4(0x4184a764u,0x40ffd076u,0x40684029u,0x400c8fa8u)),uintBitsToFloat(uvec4(0x00000000u,0x3d4f9c20u,0x3dfb7bf2u,0x3e574b40u)));r6.xyzw=nativeValue14.xyzw;
vec4 nativeValue15=fma((r0).zzzz,uintBitsToFloat(uvec4(0x3e1da09du,0xbe9693c0u,0x3fc14489u,0x3efe4b88u)),uintBitsToFloat(uvec4(0xbf785c25u,0x3e457ffau,0x3e9ddfa8u,0x3f1ac83fu)));r7.xyzw=nativeValue15.xyzw;
vec4 nativeValue16=((r0).zzzz)*((r0).zzzz);r0.w=nativeValue16.w;
vec4 nativeValue17=fma((r5).xyzw,(r0).wwww,(r6).xyzw);r5.xyzw=nativeValue17.xyzw;
vec4 nativeValue18=fma((r7).xyxx,(r0).wwww,(r7).zwzz);r6.xy=nativeValue18.xy;
vec4 nativeValue19=uintBitsToFloat(uvec4(greaterThanEqual((r0).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x3bb60f1bu,0x3d638eb0u,0x3e4ccccdu))))*0xffffffffu);r7.xyzw=nativeValue19.xyzw;
vec4 nativeValue20=uintBitsToFloat((floatBitsToUint((r7).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r7.xyzw=nativeValue20.xyzw;
vec4 nativeValue21=uintBitsToFloat(uvec4(greaterThanEqual((r0).zzzz,uintBitsToFloat(uvec4(0x3edb05b8u,0x3f5ddde3u,0x3f800000u,0x00000000u))))*0xffffffffu);r8.xyz=nativeValue21.xyz;
vec4 nativeValue22=uintBitsToFloat((floatBitsToUint((r8).xyxz))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x3f800000u)))));r9.xyw=nativeValue22.xyw;
vec4 nativeValue23=((r7).yzwy)+((r7).xyzx);r7.xyz=nativeValue23.xyz;
vec4 nativeValue24=((r7).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r7.xyz=nativeValue24.xyz;
vec4 nativeValue25=((r7).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r7.xyz=nativeValue25.xyz;
vec4 nativeValue26=fract((r7).xyzx);r7.xyz=nativeValue26.xyz;
vec4 nativeValue27=((r5).xyzx)*((r7).xyzx);r5.xyz=nativeValue27.xyz;
vec4 nativeValue28=((r9).ywwy)+((r9).xywx);r7.xyz=nativeValue28.xyz;
vec4 nativeValue29=((r7).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r7.xyz=nativeValue29.xyz;
vec4 nativeValue30=((r7).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r7.xyz=nativeValue30.xyz;
vec4 nativeValue31=fract((r7).xyzx);r7.xyz=nativeValue31.xyz;
vec4 nativeValue32=((r6).xyxx)*((r7).xyxx);r6.xy=nativeValue32.xy;
vec4 nativeValue33=uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u));r6.z=nativeValue33.z;
vec4 nativeValue34=((r5).xyxx)*((r6).zzzz);r5.xy=nativeValue34.xy;
vec4 nativeValue35=((r6).xyxx)*(uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x00000000u,0x00000000u)));r6.xy=nativeValue35.xy;
vec4 nativeValue36=((r5).yyyy)+((r5).xxxx);r5.x=nativeValue36.x;
vec4 nativeValue37=fma((r6).zzzz,(r5).zzzz,(r5).xxxx);r5.x=nativeValue37.x;
vec4 nativeValue38=fma((r5).wwww,(r7).wwww,(r5).xxxx);r5.x=nativeValue38.x;
vec4 nativeValue39=((r6).yyyy)+((r6).xxxx);r5.y=nativeValue39.y;
vec4 nativeValue40=fma((r7).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r5).yyyy);r5.y=nativeValue40.y;
vec4 nativeValue41=fma((r9).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r5).yyyy);r5.y=nativeValue41.y;
vec4 nativeValue42=sourceSat(mix((r5).xxxx,(r5).yyyy,notEqual(floatBitsToUint((r8).xxxx),uvec4(0u))));r5.x=nativeValue42.x;
vec4 nativeValue43=fma((r5).xxxx,uintBitsToFloat(uvec4(0xc21c0000u,0xc21c0000u,0xc21c0000u,0xc21c0000u)),uintBitsToFloat(uvec4(0x42200000u,0x42200000u,0x42200000u,0x42200000u)));r5.y=nativeValue43.y;
vec4 nativeValue44=((r0).yyyy)*((r5).yyyy);r6.z=nativeValue44.z;
vec4 nativeValue45=fma((r4).xyzw,uintBitsToFloat(uvec4(0xc0b4965fu,0xbe669be1u,0x3dfbd599u,0x40b2c1cau)),uintBitsToFloat(uvec4(0x3f800000u,0x3e669be1u,0x00000000u,0xc092c1cau)));r7.xyzw=nativeValue45.xyzw;
vec4 nativeValue46=uintBitsToFloat(uvec4(greaterThanEqual((r4).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3e126e98u,0x3f800000u,0x00000000u))))*0xffffffffu);r4.xyz=nativeValue46.xyz;
vec4 nativeValue47=uintBitsToFloat((floatBitsToUint((r4).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r4.xyz=nativeValue47.xyz;
vec4 nativeValue48=((r4).yzyy)+((r4).xyxx);r4.xy=nativeValue48.xy;
vec4 nativeValue49=((r4).xyxx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x00000000u,0x00000000u)));r4.xy=nativeValue49.xy;
vec4 nativeValue50=((r4).xyxx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x00000000u,0x00000000u)));r4.xy=nativeValue50.xy;
vec4 nativeValue51=fract((r4).xyxx);r4.xy=nativeValue51.xy;
vec4 nativeValue52=((r7).xyxx)*((r4).xyxx);r4.xy=nativeValue52.xy;
vec4 nativeValue53=((r4).xyxx)+((r4).xyxx);r4.xy=nativeValue53.xy;
vec4 nativeValue54=sourceSat(((r4).yyyy)+((r4).xxxx));r0.y=nativeValue54.y;
vec4 nativeValue55=fma((r0).yyyy,uintBitsToFloat(uvec4(0x3ba3d70au,0x3ba3d70au,0x3ba3d70au,0x3ba3d70au)),uintBitsToFloat(uvec4(0x3ba3d70au,0x3ba3d70au,0x3ba3d70au,0x3ba3d70au)));r0.y=nativeValue55.y;
vec4 nativeValue56=((r5).xxxx)*((r0).yyyy);r0.y=nativeValue56.y;
vec4 nativeValue57=((r0).yyyy)*(uintBitsToFloat(uvec4(0x40200000u,0x40200000u,0x40200000u,0x40200000u)));r0.y=nativeValue57.y;
vec4 nativeValue58=sourceSat((uintBitsToFloat(uvec4(0x3e2aaac1u,0x3e2aaac1u,0x3e2aaac1u,0x3e2aaac1u)))*((C_cb0[8]).xxxx));r4.x=nativeValue58.x;
vec4 nativeValue59=fma((r4).xxxx,uintBitsToFloat(uvec4(0x3f7ae148u,0x3f7ae148u,0x3f7ae148u,0x3f7ae148u)),uintBitsToFloat(uvec4(0x3ca3d70au,0x3ca3d70au,0x3ca3d70au,0x3ca3d70au)));r4.x=nativeValue59.x;
vec4 nativeValue60=((r0).yyyy)*((r4).xxxx);r6.w=nativeValue60.w;
vec4 nativeValue61=sourceSat((C_cb0[3]).xxxx);r0.y=nativeValue61.y;
vec4 nativeValue62=fma((r0).yyyy,uintBitsToFloat(uvec4(0xbf0253cau,0xbf0253cau,0xbf0253cau,0xbf0253cau)),uintBitsToFloat(uvec4(0x3fc129e5u,0x3fc129e5u,0x3fc129e5u,0x3fc129e5u)));r4.x=nativeValue62.x;
vec4 nativeValue63=((r0).yyyy)*((r0).yyyy);r0.y=nativeValue63.y;
vec4 nativeValue64=((r0).yyyy)*((r4).xxxx);r0.y=nativeValue64.y;
vec4 nativeValue65=sourceMin((r0).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue65.y;
vec4 nativeValue66=sourceSat(((C_cb0[4]).xxxx)+((C_cb0[4]).xxxx));r4.x=nativeValue66.x;
vec4 nativeValue67=fma((r4).xxxx,uintBitsToFloat(uvec4(0x3fbf1972u,0xc090d9cfu,0xc006b65fu,0x3fc8840eu)),uintBitsToFloat(uvec4(0x3fa9e005u,0x40e743bfu,0x3fe36dfcu,0xc0beed48u)));r5.xyzw=nativeValue67.xyzw;
vec4 nativeValue68=fma((r4).xxxx,uintBitsToFloat(uvec4(0x00000000u,0xbfee8b7eu,0x3fedb5bfu,0x40e7c101u)),uintBitsToFloat(uvec4(0x00000000u,0x3e43e89bu,0xbf1c3b0cu,0xbfebd04au)));r8.xyzw=nativeValue68.xyzw;
vec4 nativeValue69=fma((r4).xxxx,uintBitsToFloat(uvec4(0x3c753826u,0x3c753826u,0x3c753826u,0x3c753826u)),uintBitsToFloat(uvec4(0x3f7c2b1fu,0x3f7c2b1fu,0x3f7c2b1fu,0x3f7c2b1fu)));r4.y=nativeValue69.y;
vec4 nativeValue70=((r4).xxxx)*((r4).xxxx);r4.z=nativeValue70.z;
vec4 nativeValue71=fma((r5).xyzw,(r4).zzzz,(r8).xyzw);r5.xyzw=nativeValue71.xyzw;
vec4 nativeValue72=uintBitsToFloat(uvec4(greaterThanEqual((r4).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x3e911106u,0x3f071c76u,0x3f416c1eu))))*0xffffffffu);r8.xyzw=nativeValue72.xyzw;
vec4 nativeValue73=uintBitsToFloat((floatBitsToUint((r8).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r8.xyzw=nativeValue73.xyzw;
vec4 nativeValue74=uintBitsToFloat(uvec4(greaterThanEqual((r4).xxxx,uintBitsToFloat(uvec4(0x3f7d27d4u,0x00000000u,0x3f800000u,0x00000000u))))*0xffffffffu);r4.xz=nativeValue74.xz;
vec4 nativeValue75=uintBitsToFloat((floatBitsToUint((r4).xzxx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x00000000u)))));r7.xy=nativeValue75.xy;
vec4 nativeValue76=((r8).yzwy)+((r8).xyzx);r8.xyz=nativeValue76.xyz;
vec4 nativeValue77=((r8).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r8.xyz=nativeValue77.xyz;
vec4 nativeValue78=((r8).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r8.xyz=nativeValue78.xyz;
vec4 nativeValue79=fract((r8).xyzx);r8.xyz=nativeValue79.xyz;
vec4 nativeValue80=((r5).xyzx)*((r8).xyzx);r5.xyz=nativeValue80.xyz;
vec4 nativeValue81=((r7).yyyy)+((r7).xyxx);r8.xy=nativeValue81.xy;
vec4 nativeValue82=((r8).xyxx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x00000000u,0x00000000u)));r8.xy=nativeValue82.xy;
vec4 nativeValue83=((r8).xyxx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x00000000u,0x00000000u)));r8.xy=nativeValue83.xy;
vec4 nativeValue84=fract((r8).xyxx);r8.xy=nativeValue84.xy;
vec4 nativeValue85=((r4).yyyy)*((r8).xxxx);r4.y=nativeValue85.y;
vec4 nativeValue86=uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u));r4.z=nativeValue86.z;
vec4 nativeValue87=((r5).xyxx)*((r4).zzzz);r5.xy=nativeValue87.xy;
vec4 nativeValue88=((r4).yyyy)*(uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)));r4.y=nativeValue88.y;
vec4 nativeValue89=((r5).yyyy)+((r5).xxxx);r5.x=nativeValue89.x;
vec4 nativeValue90=fma((r4).zzzz,(r5).zzzz,(r5).xxxx);r4.z=nativeValue90.z;
vec4 nativeValue91=fma((r5).wwww,(r8).wwww,(r4).zzzz);r4.z=nativeValue91.z;
vec4 nativeValue92=fma((r8).yyyy,uintBitsToFloat(uvec4(0x40800000u,0x40800000u,0x40800000u,0x40800000u)),(r4).yyyy);r4.y=nativeValue92.y;
vec4 nativeValue93=fma((r7).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r4).yyyy);r4.y=nativeValue93.y;
vec4 nativeValue94=sourceSat(mix((r4).zzzz,(r4).yyyy,notEqual(floatBitsToUint((r4).xxxx),uvec4(0u))));r4.x=nativeValue94.x;
vec4 nativeValue95=((r0).yyyy)*((r4).xxxx);r0.y=nativeValue95.y;
vec4 nativeValue96=fma((r0).zzzz,uintBitsToFloat(uvec4(0x3fbf1972u,0xc090d9cfu,0xc006b65fu,0x3fc8840eu)),uintBitsToFloat(uvec4(0x3fa9e005u,0x40e743bfu,0x3fe36dfcu,0xc0beed48u)));r5.xyzw=nativeValue96.xyzw;
vec4 nativeValue97=fma((r0).zzzz,uintBitsToFloat(uvec4(0x00000000u,0xbfee8b7eu,0x3fedb5bfu,0x40e7c101u)),uintBitsToFloat(uvec4(0x00000000u,0x3e43e89bu,0xbf1c3b0cu,0xbfebd04au)));r8.xyzw=nativeValue97.xyzw;
vec4 nativeValue98=fma((r0).zzzz,uintBitsToFloat(uvec4(0x3c753826u,0xc51c1f49u,0xc01fa926u,0x41a7cecfu)),uintBitsToFloat(uvec4(0x3f7c2b1fu,0x43afbe9au,0x3faa68c2u,0xc245d32bu)));r9.xyzw=nativeValue98.xyzw;
vec4 nativeValue99=fma((r5).xyzw,(r0).wwww,(r8).xyzw);r5.xyzw=nativeValue99.xyzw;
vec4 nativeValue100=uintBitsToFloat(uvec4(greaterThanEqual((r0).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x3e911106u,0x3f071c76u,0x3f416c1eu))))*0xffffffffu);r8.xyzw=nativeValue100.xyzw;
vec4 nativeValue101=uintBitsToFloat((floatBitsToUint((r8).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r8.xyzw=nativeValue101.xyzw;
vec4 nativeValue102=uintBitsToFloat(uvec4(greaterThanEqual((r0).zzzz,uintBitsToFloat(uvec4(0x3f7d27d4u,0x3f800000u,0x00000000u,0x00000000u))))*0xffffffffu);r4.xy=nativeValue102.xy;
vec4 nativeValue103=uintBitsToFloat((floatBitsToUint((r4).xxyx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x3f800000u,0x3f800000u,0x00000000u)))));r4.yz=nativeValue103.yz;
vec4 nativeValue104=((r8).yzwy)+((r8).xyzx);r8.xyz=nativeValue104.xyz;
vec4 nativeValue105=((r8).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r8.xyz=nativeValue105.xyz;
vec4 nativeValue106=((r8).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r8.xyz=nativeValue106.xyz;
vec4 nativeValue107=fract((r8).xyzx);r8.xyz=nativeValue107.xyz;
vec4 nativeValue108=((r5).xyzx)*((r8).xyzx);r5.xyz=nativeValue108.xyz;
vec4 nativeValue109=((r4).zzzz)+((r4).yzyy);r7.xy=nativeValue109.xy;
vec4 nativeValue110=((r7).xyxx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x00000000u,0x00000000u)));r7.xy=nativeValue110.xy;
vec4 nativeValue111=((r7).xyxx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x00000000u,0x00000000u)));r7.xy=nativeValue111.xy;
vec4 nativeValue112=fract((r7).xyxx);r7.xy=nativeValue112.xy;
vec4 nativeValue113=((r9).xxxx)*((r7).xxxx);r4.y=nativeValue113.y;
vec4 nativeValue114=uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u));r7.x=nativeValue114.x;
vec4 nativeValue115=((r5).xyxx)*((r7).xxxx);r5.xy=nativeValue115.xy;
vec4 nativeValue116=((r4).yyyy)*(uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)));r4.y=nativeValue116.y;
vec4 nativeValue117=((r5).yyyy)+((r5).xxxx);r5.x=nativeValue117.x;
vec4 nativeValue118=fma((r7).xxxx,(r5).zzzz,(r5).xxxx);r5.x=nativeValue118.x;
vec4 nativeValue119=fma((r5).wwww,(r8).wwww,(r5).xxxx);r5.x=nativeValue119.x;
vec4 nativeValue120=fma((r7).yyyy,uintBitsToFloat(uvec4(0x40800000u,0x40800000u,0x40800000u,0x40800000u)),(r4).yyyy);r4.y=nativeValue120.y;
vec4 nativeValue121=fma((r4).zzzz,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r4).yyyy);r4.y=nativeValue121.y;
vec4 nativeValue122=sourceSat(mix((r5).xxxx,(r4).yyyy,notEqual(floatBitsToUint((r4).xxxx),uvec4(0u))));r4.x=nativeValue122.x;
vec4 nativeValue123=((r0).yyyy)*((r4).xxxx);r5.x=nativeValue123.x;
vec4 nativeValue124=uintBitsToFloat(uvec4(greaterThanEqual((r4).wwww,uintBitsToFloat(uvec4(0x00000000u,0x3f56e72eu,0x3f800000u,0x00000000u))))*0xffffffffu);r4.xyz=nativeValue124.xyz;
vec4 nativeValue125=uintBitsToFloat((floatBitsToUint((r4).xyxz))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x3f800000u)))));r4.xyw=nativeValue125.xyw;
vec4 nativeValue126=((r4).ywwy)+((r4).xywx);r4.xyz=nativeValue126.xyz;
vec4 nativeValue127=((r4).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r4.xyz=nativeValue127.xyz;
vec4 nativeValue128=((r4).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r4.xyz=nativeValue128.xyz;
vec4 nativeValue129=fract((r4).xyzx);r4.xyz=nativeValue129.xyz;
vec4 nativeValue130=((r7).zwzz)*((r4).xyxx);r4.xy=nativeValue130.xy;
vec4 nativeValue131=((r4).xyxx)*(uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x00000000u,0x00000000u)));r4.xy=nativeValue131.xy;
vec4 nativeValue132=((r4).yyyy)+((r4).xxxx);r0.y=nativeValue132.y;
vec4 nativeValue133=fma((r4).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r0).yyyy);r0.y=nativeValue133.y;
vec4 nativeValue134=sourceSat(fma((r4).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r0).yyyy));r0.y=nativeValue134.y;
vec4 nativeValue135=fma((r0).yyyy,uintBitsToFloat(uvec4(0x41a00000u,0x41a00000u,0x41a00000u,0x41a00000u)),uintBitsToFloat(uvec4(0x41200000u,0x41200000u,0x41200000u,0x41200000u)));r0.y=nativeValue135.y;
vec4 nativeValue136=fma((r0).zzzz,uintBitsToFloat(uvec4(0xbea9ac9bu,0xbe3bb7fau,0x420fc7b4u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0x3f80f71au,0xc0eedf7fu,0x00000000u)));r4.xyz=nativeValue136.xyz;
vec4 nativeValue137=fma((r9).yzwy,(r0).wwww,(r4).xyzx);r4.xyz=nativeValue137.xyz;
vec4 nativeValue138=uintBitsToFloat(uvec4(greaterThanEqual((r0).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x3dbf255fu,0x3f22fc9cu,0x3f800000u))))*0xffffffffu);r7.xyzw=nativeValue138.xyzw;
vec4 nativeValue139=uintBitsToFloat((floatBitsToUint((r7).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r7.xyzw=nativeValue139.xyzw;
vec4 nativeValue140=((r7).yzwy)+((r7).xyzx);r7.xyz=nativeValue140.xyz;
vec4 nativeValue141=((r7).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r7.xyz=nativeValue141.xyz;
vec4 nativeValue142=((r7).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r7.xyz=nativeValue142.xyz;
vec4 nativeValue143=fract((r7).xyzx);r7.xyz=nativeValue143.xyz;
vec4 nativeValue144=((r4).xyzx)*((r7).xyzx);r4.xyz=nativeValue144.xyz;
vec4 nativeValue145=((r4).xxxy)+((r4).xxxy);r0.zw=nativeValue145.zw;
vec4 nativeValue146=((r0).wwww)+((r0).zzzz);r0.z=nativeValue146.z;
vec4 nativeValue147=sourceSat(fma((r4).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r0).zzzz));r0.z=nativeValue147.z;
vec4 nativeValue148=((r0).zzzz)*((r0).yyyy);r5.y=nativeValue148.y;
vec4 nativeValue149=uintBitsToFloat((floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx))<<(floatBitsToUint(uintBitsToFloat(uvec4(0x00000002u,0x00000002u,0x00000002u,0x00000002u)))&uvec4(31u)));r0.y=nativeValue149.y;
vec4 nativeValue150=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint((r0).xxxx)));r0.x=nativeValue150.x;
uint nativeUavAddress151=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress151<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress151]=(r1).xyzw;
vec4 nativeValue152=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000001u,0x00000002u,0x00000003u)))));r0.yzw=nativeValue152.yzw;
uint nativeUavAddress153=(floatBitsToUint((r0).yyyy)).x;
if(nativeUavAddress153<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress153]=(r2).xyzw;
vec4 nativeValue154=(r3).xyxx;r6.xy=nativeValue154.xy;
uint nativeUavAddress155=(floatBitsToUint((r0).zzzz)).x;
if(nativeUavAddress155<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress155]=(r6).xyzw;
vec4 nativeValue156=(r3).zzzw;r5.zw=nativeValue156.zw;
uint nativeUavAddress157=(floatBitsToUint((r0).wwww)).x;
if(nativeUavAddress157<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress157]=(r5).xyzw;
}
return;
}

void main(){d2SourceCompute();}
