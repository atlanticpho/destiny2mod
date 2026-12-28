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
vec4 nativeValue5=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000006u,0x00000006u,0x00000006u,0x00000006u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).yyyy));r0.y=nativeValue5.y;
vec4 nativeValue6=sourceLoad_t0(floatBitsToUint((r0).yyyy)).xyzw;r1.xyzw=nativeValue6.xyzw;
vec4 nativeValue7=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r2.xyzw=nativeValue7.xyzw;
vec4 nativeValue8=sourceLoad_t0(floatBitsToUint((r2).xxxx)).xyzw;r3.xyzw=nativeValue8.xyzw;
vec4 nativeValue9=sourceLoad_t0(floatBitsToUint((r2).yyyy)).xyzw;r4.xyzw=nativeValue9.xyzw;
vec4 nativeValue10=sourceLoad_t0(floatBitsToUint((r2).zzzz)).zwxy;r5.xyw=nativeValue10.xyw;
vec4 nativeValue11=sourceLoad_t0(floatBitsToUint((r2).wwww)).xyzw;r2.xyzw=nativeValue11.xyzw;
vec4 nativeValue12=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000005u,0x00000005u,0x00000005u,0x00000005u)))));r0.y=nativeValue12.y;
vec4 nativeValue13=sourceLoad_t0(floatBitsToUint((r0).yyyy)).yzxw;r6.z=nativeValue13.z;
vec4 nativeValue14=sourceSat((r5).xxyx);r7.xz=nativeValue14.xz;
vec4 nativeValue15=fma((r7).zzzz,uintBitsToFloat(uvec4(0x00000000u,0xc0e9c71du,0xbe0f8402u,0x3f333334u)),uintBitsToFloat(uvec4(0x00000000u,0x3f800000u,0x3e0f8402u,0x3f000000u)));r0.yzw=nativeValue15.yzw;
vec4 nativeValue16=uintBitsToFloat(uvec4(greaterThanEqual((r7).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x3df5c28fu,0x3f800000u,0x00000000u))))*0xffffffffu);r8.xyz=nativeValue16.xyz;
vec4 nativeValue17=uintBitsToFloat((floatBitsToUint((r8).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r8.xyz=nativeValue17.xyz;
vec4 nativeValue18=((r8).yzyy)+((r8).xyxx);r8.xy=nativeValue18.xy;
vec4 nativeValue19=((r8).xyxx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x00000000u,0x00000000u)));r8.xy=nativeValue19.xy;
vec4 nativeValue20=((r8).xyxx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x00000000u,0x00000000u)));r8.xy=nativeValue20.xy;
vec4 nativeValue21=fract((r8).xyxx);r8.xy=nativeValue21.xy;
vec4 nativeValue22=((r0).yyzy)*((r8).xxyx);r0.yz=nativeValue22.yz;
vec4 nativeValue23=((r0).yyzy)+((r0).yyzy);r0.yz=nativeValue23.yz;
vec4 nativeValue24=sourceSat(((r0).zzzz)+((r0).yyyy));r0.y=nativeValue24.y;
vec4 nativeValue25=fma((r0).yyyy,uintBitsToFloat(uvec4(0x3f3851ecu,0x3f3851ecu,0x3f3851ecu,0x3f3851ecu)),uintBitsToFloat(uvec4(0x3da3d70au,0x3da3d70au,0x3da3d70au,0x3da3d70au)));r0.y=nativeValue25.y;
vec4 nativeValue26=sourceSat((r4).xxxx);r0.z=nativeValue26.z;
vec4 nativeValue27=fma((r0).zzzz,uintBitsToFloat(uvec4(0xbfc21084u,0xc4179155u,0x3eee4de4u,0x3e0924afu)),uintBitsToFloat(uvec4(0x3f042108u,0x41ff2ed0u,0x3d8a02b8u,0xbf91248du)));r8.xyzw=nativeValue27.xyzw;
vec4 nativeValue28=((r0).zzzz)*((r0).zzzz);r9.x=nativeValue28.x;
vec4 nativeValue29=((r8).wwww)*((r9).xxxx);r8.w=nativeValue29.w;
vec4 nativeValue30=fma((r8).xxxx,(r9).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r8.x=nativeValue30.x;
vec4 nativeValue31=sourceMin((r8).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r8.x=nativeValue31.x;
vec4 nativeValue32=fma((r8).xxxx,uintBitsToFloat(uvec4(0x3f400000u,0x3f400000u,0x3f400000u,0x3f400000u)),uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)));r8.x=nativeValue32.x;
vec4 nativeValue33=((r0).yyyy)*((r8).xxxx);r10.z=nativeValue33.z;
vec4 nativeValue34=sourceSat(fma((r3).wwww,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)),uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0xbf000000u,0xbf000000u))));r0.y=nativeValue34.y;
vec4 nativeValue35=fma((r0).yyyy,uintBitsToFloat(uvec4(0x3f59999au,0x3f59999au,0x3f59999au,0x3f59999au)),uintBitsToFloat(uvec4(0x3e19999au,0x3e19999au,0x3e19999au,0x3e19999au)));r0.y=nativeValue35.y;
vec4 nativeValue36=((r0).yyyy)*((r0).wwww);r10.w=nativeValue36.w;
vec4 nativeValue37=fma((r7).xxxx,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),uintBitsToFloat(uvec4(0xc0400000u,0xc0400000u,0xc0400000u,0xc0400000u)));r0.y=nativeValue37.y;
vec4 nativeValue38=((r7).xxxx)*((r7).xxxx);r0.w=nativeValue38.w;
vec4 nativeValue39=fma((r0).yyyy,(r0).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue39.y;
vec4 nativeValue40=sourceMax((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r0.y=nativeValue40.y;
vec4 nativeValue41=fma((r0).yyyy,uintBitsToFloat(uvec4(0x3d3851ecu,0x3d3851ecu,0x3d3851ecu,0x3d3851ecu)),uintBitsToFloat(uvec4(0x3ba3d70au,0x3ba3d70au,0x3ba3d70au,0x3ba3d70au)));r0.y=nativeValue41.y;
vec4 nativeValue42=sourceSat(fma((C_cb0[4]).yyyy,uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u))));r8.x=nativeValue42.x;
vec4 nativeValue43=fma((r8).xxxx,uintBitsToFloat(uvec4(0x3f19999au,0x3f19999au,0x3f19999au,0x3f19999au)),uintBitsToFloat(uvec4(0x3ecccccdu,0x3ecccccdu,0x3ecccccdu,0x3ecccccdu)));r8.x=nativeValue43.x;
vec4 nativeValue44=((r0).yyyy)*((r8).xxxx);r0.y=nativeValue44.y;
vec4 nativeValue45=fma((r0).zzzz,uintBitsToFloat(uvec4(0x405ddddfu,0xbfd3a733u,0x00000000u,0x423a96c1u)),uintBitsToFloat(uvec4(0x3f503697u,0x3f8f738eu,0x00000000u,0xc2e6e75bu)));r11.xyzw=nativeValue45.xyzw;
vec4 nativeValue46=fma((r8).yzyy,(r9).xxxx,(r11).xyxx);r8.xy=nativeValue46.xy;
vec4 nativeValue47=uintBitsToFloat(uvec4(greaterThanEqual((r0).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3d962f9du,0x3f800000u))))*0xffffffffu);r9.yzw=nativeValue47.yzw;
vec4 nativeValue48=uintBitsToFloat((floatBitsToUint((r9).yyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r9.yzw=nativeValue48.yzw;
vec4 nativeValue49=((r9).zzwz)+((r9).yyzy);r9.yz=nativeValue49.yz;
vec4 nativeValue50=((r9).yyzy)+(uintBitsToFloat(uvec4(0x00000000u,0x358637bdu,0x358637bdu,0x00000000u)));r9.yz=nativeValue50.yz;
vec4 nativeValue51=((r9).yyzy)*(uintBitsToFloat(uvec4(0x00000000u,0x3f000000u,0x3f000000u,0x00000000u)));r9.yz=nativeValue51.yz;
vec4 nativeValue52=fract((r9).yyzy);r9.yz=nativeValue52.yz;
vec4 nativeValue53=((r8).xyxx)*((r9).yzyy);r8.xy=nativeValue53.xy;
vec4 nativeValue54=((r8).xyxx)+((r8).xyxx);r8.xy=nativeValue54.xy;
vec4 nativeValue55=sourceSat(((r8).yyyy)+((r8).xxxx));r8.x=nativeValue55.x;
vec4 nativeValue56=fma((r8).xxxx,uintBitsToFloat(uvec4(0x3f7fbe77u,0x3f7fbe77u,0x3f7fbe77u,0x3f7fbe77u)),uintBitsToFloat(uvec4(0x3a83126fu,0x3a83126fu,0x3a83126fu,0x3a83126fu)));r8.x=nativeValue56.x;
vec4 nativeValue57=((r0).yyyy)*((r8).xxxx);r12.x=nativeValue57.x;
vec4 nativeValue58=fma((r0).zzzz,uintBitsToFloat(uvec4(0x41da2e8cu,0x42b5ec95u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0xc1b1426au,0x00000000u,0x00000000u)));r8.xy=nativeValue58.xy;
vec4 nativeValue59=fma((r11).zwzz,(r9).xxxx,(r8).xyxx);r8.xy=nativeValue59.xy;
vec4 nativeValue60=uintBitsToFloat(uvec4(greaterThanEqual((r0).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x3d163023u,0x3f266666u,0x3f800000u))))*0xffffffffu);r9.xyzw=nativeValue60.xyzw;
vec4 nativeValue61=uintBitsToFloat((floatBitsToUint((r9).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r9.xyzw=nativeValue61.xyzw;
vec4 nativeValue62=((r9).yzwy)+((r9).xyzx);r9.xyz=nativeValue62.xyz;
vec4 nativeValue63=((r9).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r9.xyz=nativeValue63.xyz;
vec4 nativeValue64=((r9).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r9.xyz=nativeValue64.xyz;
vec4 nativeValue65=fract((r9).xyzx);r9.xyz=nativeValue65.xyz;
vec4 nativeValue66=((r8).xxyx)*((r9).xxzx);r9.xz=nativeValue66.xz;
vec4 nativeValue67=((r9).xyxx)+((r9).xyxx);r8.xy=nativeValue67.xy;
vec4 nativeValue68=((r8).yyyy)+((r8).xxxx);r0.y=nativeValue68.y;
vec4 nativeValue69=sourceSat(fma((r9).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r0).yyyy));r0.y=nativeValue69.y;
vec4 nativeValue70=((r0).yyyy)+((r0).yyyy);r12.y=nativeValue70.y;
vec4 nativeValue71=fma((r7).xxxx,uintBitsToFloat(uvec4(0xbeb24788u,0xc43b961eu,0x00000000u,0xc4f3d48cu)),uintBitsToFloat(uvec4(0x3ee7c372u,0x45034d1du,0x00000000u,0x44164ac0u)));r9.xyzw=nativeValue71.xyzw;
vec4 nativeValue72=fma((r9).xxxy,(r0).wwww,(r9).zzzw);r0.yw=nativeValue72.yw;
vec4 nativeValue73=uintBitsToFloat(uvec4(greaterThanEqual((r7).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x3f5ddde3u,0x3f800000u,0x00000000u))))*0xffffffffu);r8.xyz=nativeValue73.xyz;
vec4 nativeValue74=uintBitsToFloat((floatBitsToUint((r8).xyxz))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x3f800000u)))));r9.xyw=nativeValue74.xyw;
vec4 nativeValue75=((r9).ywwy)+((r9).xywx);r8.xyz=nativeValue75.xyz;
vec4 nativeValue76=((r8).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r8.xyz=nativeValue76.xyz;
vec4 nativeValue77=((r8).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r8.xyz=nativeValue77.xyz;
vec4 nativeValue78=fract((r8).xyzx);r8.xyz=nativeValue78.xyz;
vec4 nativeValue79=((r0).yyyw)*((r8).xxxy);r0.yw=nativeValue79.yw;
vec4 nativeValue80=((r0).yyyw)*(uintBitsToFloat(uvec4(0x00000000u,0x40000000u,0x00000000u,0x40000000u)));r0.yw=nativeValue80.yw;
vec4 nativeValue81=((r0).wwww)+((r0).yyyy);r0.y=nativeValue81.y;
vec4 nativeValue82=fma((r8).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r0).yyyy);r0.y=nativeValue82.y;
vec4 nativeValue83=sourceSat(fma((r9).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r0).yyyy));r0.y=nativeValue83.y;
vec4 nativeValue84=fma((r0).yyyy,uintBitsToFloat(uvec4(0x421f0000u,0x421f0000u,0x421f0000u,0x421f0000u)),uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)));r0.y=nativeValue84.y;
vec4 nativeValue85=sourceSat((r1).wwww);r0.w=nativeValue85.w;
vec4 nativeValue86=fma((r0).wwww,uintBitsToFloat(uvec4(0x4173c76cu,0x3dc09bb7u,0x00000000u,0xbebcedb3u)),uintBitsToFloat(uvec4(0xc1343558u,0x3cc219ebu,0x3f800000u,0x3e80a548u)));r9.xyzw=nativeValue86.xyzw;
vec4 nativeValue87=((r0).wwww)*((r0).wwww);r8.x=nativeValue87.x;
vec4 nativeValue88=fma((r9).xyxx,(r8).xxxx,(r9).zwzz);r8.xy=nativeValue88.xy;
vec4 nativeValue89=uintBitsToFloat(uvec4(greaterThanEqual((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x3ef5c28fu,0x3f800000u,0x00000000u))))*0xffffffffu);r9.xyz=nativeValue89.xyz;
vec4 nativeValue90=uintBitsToFloat((floatBitsToUint((r9).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r9.xyz=nativeValue90.xyz;
vec4 nativeValue91=((r9).yzyy)+((r9).xyxx);r9.xy=nativeValue91.xy;
vec4 nativeValue92=((r9).xyxx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x00000000u,0x00000000u)));r9.xy=nativeValue92.xy;
vec4 nativeValue93=((r9).xyxx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x00000000u,0x00000000u)));r9.xy=nativeValue93.xy;
vec4 nativeValue94=fract((r9).xyxx);r9.xy=nativeValue94.xy;
vec4 nativeValue95=((r8).xyxx)*((r9).xyxx);r8.xy=nativeValue95.xy;
vec4 nativeValue96=((r8).xyxx)+((r8).xyxx);r8.xy=nativeValue96.xy;
vec4 nativeValue97=sourceSat(((r8).yyyy)+((r8).xxxx));r0.w=nativeValue97.w;
vec4 nativeValue98=fma((r0).wwww,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)),uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r0.w=nativeValue98.w;
vec4 nativeValue99=((r0).wwww)*((r0).yyyy);r12.z=nativeValue99.z;
vec4 nativeValue100=sourceSat(fma((r0).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r8).wwww));r0.y=nativeValue100.y;
vec4 nativeValue101=fma((r0).yyyy,uintBitsToFloat(uvec4(0x3d801366u,0x3c8cb07cu,0xbe7a0cf2u,0x00000000u)),uintBitsToFloat(uvec4(0x3e03c0c2u,0x3dd1a438u,0x3f26c41eu,0x00000000u)));r8.xyz=nativeValue101.xyz;
vec4 nativeValue102=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000009u,0x00000009u,0x00000009u,0x00000009u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).xxxx));r0.x=nativeValue102.x;
vec4 nativeValue103=uintBitsToFloat(uvec4(0x3eb33333u,0x3eb33333u,0x3eb33333u,0x3eb33333u));r7.w=nativeValue103.w;
vec4 nativeValue104=(C_cb0[5]).xxxx;r7.y=nativeValue104.y;
uint nativeUavAddress105=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress105<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress105]=(r7).wwxy;
vec4 nativeValue106=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r9.xyzw=nativeValue106.xyzw;
uint nativeUavAddress107=(floatBitsToUint((r9).xxxx)).x;
if(nativeUavAddress107<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress107]=(r1).xyzw;
uint nativeUavAddress108=(floatBitsToUint((r9).yyyy)).x;
if(nativeUavAddress108<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress108]=(r3).xyzw;
vec4 nativeValue109=(r4).xxxx;r8.w=nativeValue109.w;
uint nativeUavAddress110=(floatBitsToUint((r9).zzzz)).x;
if(nativeUavAddress110<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress110]=(r8).xyzw;
vec4 nativeValue111=(r4).yyyz;r7.zw=nativeValue111.zw;
uint nativeUavAddress112=(floatBitsToUint((r9).wwww)).x;
if(nativeUavAddress112<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress112]=(r7).xyzw;
vec4 nativeValue113=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000005u,0x00000006u,0x00000007u,0x00000008u)))));r1.xyzw=nativeValue113.xyzw;
vec4 nativeValue114=(r4).wwww;r10.x=nativeValue114.x;
vec4 nativeValue115=(r7).xxxx;r10.y=nativeValue115.y;
uint nativeUavAddress116=(floatBitsToUint((r1).xxxx)).x;
if(nativeUavAddress116<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress116]=(r10).xyzw;
vec4 nativeValue117=(r5).wwww;r12.w=nativeValue117.w;
uint nativeUavAddress118=(floatBitsToUint((r1).yyyy)).x;
if(nativeUavAddress118<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress118]=(r12).xyzw;
vec4 nativeValue119=(r2).xxxy;r5.zw=nativeValue119.zw;
uint nativeUavAddress120=(floatBitsToUint((r1).zzzz)).x;
if(nativeUavAddress120<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress120]=(r5).xyzw;
vec4 nativeValue121=(r2).zwzz;r6.xy=nativeValue121.xy;
vec4 nativeValue122=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r6.w=nativeValue122.w;
uint nativeUavAddress123=(floatBitsToUint((r1).wwww)).x;
if(nativeUavAddress123<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress123]=(r6).xyzw;
}
return;
}

void main(){d2SourceCompute();}
