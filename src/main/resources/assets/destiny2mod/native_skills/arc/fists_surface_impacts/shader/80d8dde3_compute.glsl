#version 430
layout(local_size_x=64,local_size_y=1,local_size_z=1)in;
uniform vec4 C_cb0[91];
uniform vec4 C_cb13[1];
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
vec4 r0,r1,r2,r3,r4,r5,r6,r7,r8,r9,r10,r11,r12,r13,r14;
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
vec4 nativeValue9=sourceLoad_t0(floatBitsToUint((r2).yyyy)).xyzw;r4.zw=nativeValue9.zw;
vec4 nativeValue10=sourceLoad_t0(floatBitsToUint((r2).zzzz)).zwxy;r5.xyzw=nativeValue10.xyzw;
vec4 nativeValue11=sourceLoad_t0(floatBitsToUint((r2).wwww)).zwxy;r2.xyzw=nativeValue11.xyzw;
vec4 nativeValue12=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000005u,0x00000005u,0x00000005u,0x00000005u)))));r0.y=nativeValue12.y;
vec4 nativeValue13=sourceLoad_t0(floatBitsToUint((r0).yyyy)).zwxy;r6.xyzw=nativeValue13.xyzw;
vec4 nativeValue14=sourceSat((r5).xxxx);r0.y=nativeValue14.y;
vec4 nativeValue15=fma((r0).yyyy,uintBitsToFloat(uvec4(0x3ee66668u,0x3ee66668u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x3f400000u,0x3f400000u,0x00000000u,0x00000000u)));r7.xy=nativeValue15.xy;
vec4 nativeValue16=sourceSat((r3).wwww);r0.y=nativeValue16.y;
vec4 nativeValue17=fma((r0).yyyy,uintBitsToFloat(uvec4(0xc0a7e2d0u,0x3d80e0ebu,0x40a80000u,0x3f7c891au)),uintBitsToFloat(uvec4(0xc100241cu,0xbf126ecau,0x00000000u,0x3f05c982u)));r8.xyzw=nativeValue17.xyzw;
vec4 nativeValue18=((r0).yyyy)*((r0).yyyy);r0.z=nativeValue18.z;
vec4 nativeValue19=fma((r8).xyxx,(r0).zzzz,(r8).zwzz);r8.xy=nativeValue19.xy;
vec4 nativeValue20=uintBitsToFloat(uvec4(greaterThanEqual((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3e6b851fu,0x3f800000u,0x00000000u))))*0xffffffffu);r9.xyz=nativeValue20.xyz;
vec4 nativeValue21=uintBitsToFloat((floatBitsToUint((r9).xyxz))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x3f800000u)))));r9.xyw=nativeValue21.xyw;
vec4 nativeValue22=((r9).ywwy)+((r9).xywx);r9.xyz=nativeValue22.xyz;
vec4 nativeValue23=((r9).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r9.xyz=nativeValue23.xyz;
vec4 nativeValue24=((r9).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r9.xyz=nativeValue24.xyz;
vec4 nativeValue25=fract((r9).xyzx);r9.xyz=nativeValue25.xyz;
vec4 nativeValue26=((r8).xyxx)*((r9).xyxx);r8.xy=nativeValue26.xy;
vec4 nativeValue27=((r8).xyxx)*(uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x00000000u,0x00000000u)));r8.xy=nativeValue27.xy;
vec4 nativeValue28=((r8).yyyy)+((r8).xxxx);r0.w=nativeValue28.w;
vec4 nativeValue29=fma((r9).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r0).wwww);r0.w=nativeValue29.w;
vec4 nativeValue30=sourceSat(fma((r9).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r0).wwww));r7.z=nativeValue30.z;
vec4 nativeValue31=fma((r0).yyyy,uintBitsToFloat(uvec4(0x41031670u,0x3ea685bau,0x40accccdu,0x3fb744ccu)),uintBitsToFloat(uvec4(0xc13e7418u,0xbf9a148cu,0x00000000u,0x3ee4b945u)));r8.xyzw=nativeValue31.xyzw;
vec4 nativeValue32=fma((r8).xyxx,(r0).zzzz,(r8).zwzz);r8.xy=nativeValue32.xy;
vec4 nativeValue33=uintBitsToFloat(uvec4(greaterThanEqual((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3e851eb8u,0x3f800000u,0x00000000u))))*0xffffffffu);r9.xyz=nativeValue33.xyz;
vec4 nativeValue34=uintBitsToFloat((floatBitsToUint((r9).xyxz))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x3f800000u)))));r9.xyw=nativeValue34.xyw;
vec4 nativeValue35=((r9).ywwy)+((r9).xywx);r9.xyz=nativeValue35.xyz;
vec4 nativeValue36=((r9).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r9.xyz=nativeValue36.xyz;
vec4 nativeValue37=((r9).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r9.xyz=nativeValue37.xyz;
vec4 nativeValue38=fract((r9).xyzx);r9.xyz=nativeValue38.xyz;
vec4 nativeValue39=((r8).xyxx)*((r9).xyxx);r8.xy=nativeValue39.xy;
vec4 nativeValue40=((r8).xyxx)*(uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x00000000u,0x00000000u)));r8.xy=nativeValue40.xy;
vec4 nativeValue41=((r8).yyyy)+((r8).xxxx);r0.w=nativeValue41.w;
vec4 nativeValue42=fma((r9).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r0).wwww);r0.w=nativeValue42.w;
vec4 nativeValue43=sourceSat(fma((r9).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r0).wwww));r0.w=nativeValue43.w;
vec4 nativeValue44=fma((r0).wwww,uintBitsToFloat(uvec4(0xbdcccccdu,0xbdcccccdu,0xbdcccccdu,0xbdcccccdu)),uintBitsToFloat(uvec4(0x3e4ccccdu,0x3e4ccccdu,0x3e4ccccdu,0x3e4ccccdu)));r8.w=nativeValue44.w;
vec4 nativeValue45=sourceSat((r2).zwxz);r9.xyz=nativeValue45.xyz;
vec4 nativeValue46=fma((r0).yyyy,uintBitsToFloat(uvec4(0xc3a2f52au,0x3f1e29a6u,0x41107ae1u,0x3fb37681u)),uintBitsToFloat(uvec4(0x4171df80u,0xbfd05a81u,0x00000000u,0x3f1b9e5au)));r10.xyzw=nativeValue46.xyzw;
vec4 nativeValue47=fma((r10).xyxx,(r0).zzzz,(r10).zwzz);r10.xy=nativeValue47.xy;
vec4 nativeValue48=uintBitsToFloat(uvec4(greaterThanEqual((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3ddb16c2u,0x3f800000u,0x00000000u))))*0xffffffffu);r11.xyz=nativeValue48.xyz;
vec4 nativeValue49=uintBitsToFloat((floatBitsToUint((r11).xyxz))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x3f800000u)))));r11.xyw=nativeValue49.xyw;
vec4 nativeValue50=((r11).ywwy)+((r11).xywx);r11.xyz=nativeValue50.xyz;
vec4 nativeValue51=((r11).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r11.xyz=nativeValue51.xyz;
vec4 nativeValue52=((r11).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r11.xyz=nativeValue52.xyz;
vec4 nativeValue53=fract((r11).xyzx);r11.xyz=nativeValue53.xyz;
vec4 nativeValue54=((r10).xyxx)*((r11).xyxx);r10.xy=nativeValue54.xy;
vec4 nativeValue55=((r10).xyxx)*(uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x00000000u,0x00000000u)));r10.xy=nativeValue55.xy;
vec4 nativeValue56=((r10).yyyy)+((r10).xxxx);r0.w=nativeValue56.w;
vec4 nativeValue57=fma((r11).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r0).wwww);r0.w=nativeValue57.w;
vec4 nativeValue58=sourceSat(fma((r11).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r0).wwww));r0.w=nativeValue58.w;
vec4 nativeValue59=((r0).wwww)*(uintBitsToFloat(uvec4(0x3c23d70au,0x3c23d70au,0x3c23d70au,0x3c23d70au)));r10.z=nativeValue59.z;
vec4 nativeValue60=(uintBitsToFloat(uvec4(0x3c23d70au,0x3dcccccdu,0x00000000u,0x00000000u)))*((C_cb13[0]).yyyy);r11.xy=nativeValue60.xy;
vec4 nativeValue61=fract((r11).xyxx);r11.xy=nativeValue61.xy;
vec4 nativeValue62=((r9).yyyy)+(-((r11).xxxx));r10.w=nativeValue62.w;
vec4 nativeValue63=fma((r0).yyyy,uintBitsToFloat(uvec4(0xbf26bae0u,0xc02dcf7du,0xc127f100u,0x3f1152a0u)),uintBitsToFloat(uvec4(0x40177e35u,0x3f800000u,0xc1dab31cu,0xbfc72da1u)));r12.xyzw=nativeValue63.xyzw;
vec4 nativeValue64=sourceSat(fma((r12).xxxx,(r0).zzzz,(r12).yyyy));r0.w=nativeValue64.w;
vec4 nativeValue65=fma((r0).wwww,uintBitsToFloat(uvec4(0x3f733333u,0x3f733333u,0x3f733333u,0x3f733333u)),uintBitsToFloat(uvec4(0x3d4ccccdu,0x3d4ccccdu,0x3d4ccccdu,0x3d4ccccdu)));r13.z=nativeValue65.z;
vec4 nativeValue66=fma((r0).yyyy,uintBitsToFloat(uvec4(0x41107ae2u,0x3fbb67c3u,0xbf95233eu,0xbf707c20u)),uintBitsToFloat(uvec4(0x00000000u,0x3f06391du,0x400a919fu,0xbd783dffu)));r14.xyzw=nativeValue66.xyzw;
vec4 nativeValue67=fma((r12).zzwz,(r0).zzzz,(r14).xxyx);r11.xz=nativeValue67.xz;
vec4 nativeValue68=uintBitsToFloat(uvec4(greaterThanEqual((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3e0a3d71u,0x3f800000u,0x00000000u))))*0xffffffffu);r12.xyz=nativeValue68.xyz;
vec4 nativeValue69=uintBitsToFloat((floatBitsToUint((r12).xyxz))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x3f800000u)))));r12.xyw=nativeValue69.xyw;
vec4 nativeValue70=((r12).ywwy)+((r12).xywx);r12.xyz=nativeValue70.xyz;
vec4 nativeValue71=((r12).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r12.xyz=nativeValue71.xyz;
vec4 nativeValue72=((r12).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r12.xyz=nativeValue72.xyz;
vec4 nativeValue73=fract((r12).xyzx);r12.xyz=nativeValue73.xyz;
vec4 nativeValue74=((r11).xxzx)*((r12).xxyx);r11.xz=nativeValue74.xz;
vec4 nativeValue75=((r11).xxzx)*(uintBitsToFloat(uvec4(0x40000000u,0x00000000u,0x40000000u,0x00000000u)));r11.xz=nativeValue75.xz;
vec4 nativeValue76=((r11).zzzz)+((r11).xxxx);r0.w=nativeValue76.w;
vec4 nativeValue77=fma((r12).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r0).wwww);r0.w=nativeValue77.w;
vec4 nativeValue78=sourceSat(fma((r12).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r0).wwww));r0.w=nativeValue78.w;
vec4 nativeValue79=((r0).wwww)*(uintBitsToFloat(uvec4(0x3f333333u,0x3f333333u,0x3f333333u,0x3f333333u)));r12.z=nativeValue79.z;
vec4 nativeValue80=((r9).yyyy)+((r11).yyyy);r12.w=nativeValue80.w;
vec4 nativeValue81=((r0).zzzz)*((r14).zzzz);r0.w=nativeValue81.w;
vec4 nativeValue82=sourceMin((r0).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.w=nativeValue82.w;
vec4 nativeValue83=((r0).wwww)+(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r0.w=nativeValue83.w;
vec4 nativeValue84=fma((r0).wwww,uintBitsToFloat(uvec4(0x3f800000u,0xbfc00000u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0x3fc00000u,0x00000000u,0x00000000u)));r4.xy=nativeValue84.xy;
vec4 nativeValue85=fma((r9).xzxx,uintBitsToFloat(uvec4(0x3e19999au,0xbfda5a57u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x3dcccccdu,0x402d2d2cu,0x00000000u,0x00000000u)));r13.xy=nativeValue85.xy;
vec4 nativeValue86=((r9).zzzz)*((r9).zzzz);r0.w=nativeValue86.w;
vec4 nativeValue87=((r0).wwww)*((r13).yyyy);r0.w=nativeValue87.w;
vec4 nativeValue88=sourceMin((r0).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.w=nativeValue88.w;
vec4 nativeValue89=fma((r0).wwww,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)),uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.w=nativeValue89.w;
vec4 nativeValue90=fma((r0).yyyy,uintBitsToFloat(uvec4(0xc1db7a98u,0x3f0b1ee2u,0x40c00000u,0x3fbf9dd4u)),uintBitsToFloat(uvec4(0xc0cf684fu,0xbfc37e89u,0x00000000u,0x3ef944edu)));r9.xyzw=nativeValue90.xyzw;
vec4 nativeValue91=fma((r9).xyxx,(r0).zzzz,(r9).zwzz);r9.xy=nativeValue91.xy;
vec4 nativeValue92=uintBitsToFloat(uvec4(greaterThanEqual((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3e3851ecu,0x3f800000u,0x00000000u))))*0xffffffffu);r11.xyz=nativeValue92.xyz;
vec4 nativeValue93=uintBitsToFloat((floatBitsToUint((r11).xyxz))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x3f800000u)))));r11.xyw=nativeValue93.xyw;
vec4 nativeValue94=((r11).ywwy)+((r11).xywx);r11.xyz=nativeValue94.xyz;
vec4 nativeValue95=((r11).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r11.xyz=nativeValue95.xyz;
vec4 nativeValue96=((r11).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r11.xyz=nativeValue96.xyz;
vec4 nativeValue97=fract((r11).xyzx);r11.xyz=nativeValue97.xyz;
vec4 nativeValue98=((r9).xyxx)*((r11).xyxx);r9.xy=nativeValue98.xy;
vec4 nativeValue99=((r9).xyxx)*(uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x00000000u,0x00000000u)));r9.xy=nativeValue99.xy;
vec4 nativeValue100=((r9).yyyy)+((r9).xxxx);r9.x=nativeValue100.x;
vec4 nativeValue101=fma((r11).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r9).xxxx);r9.x=nativeValue101.x;
vec4 nativeValue102=sourceSat(fma((r11).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r9).xxxx));r9.x=nativeValue102.x;
vec4 nativeValue103=((r0).wwww)*((r9).xxxx);r9.x=nativeValue103.x;
vec4 nativeValue104=fma((r14).wwww,(r0).zzzz,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.z=nativeValue104.z;
vec4 nativeValue105=uintBitsToFloat(uvec4(greaterThanEqual((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x358637bdu,0x3f800000u,0x00000000u))))*0xffffffffu);r11.xyz=nativeValue105.xyz;
vec4 nativeValue106=uintBitsToFloat((floatBitsToUint((r11).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r11.xyz=nativeValue106.xyz;
vec4 nativeValue107=((r11).yyyz)+((r11).xxxy);r0.yw=nativeValue107.yw;
vec4 nativeValue108=((r0).yyyw)+(uintBitsToFloat(uvec4(0x00000000u,0x358637bdu,0x00000000u,0x358637bdu)));r0.yw=nativeValue108.yw;
vec4 nativeValue109=((r0).yyyw)*(uintBitsToFloat(uvec4(0x00000000u,0x3f000000u,0x00000000u,0x3f000000u)));r0.yw=nativeValue109.yw;
vec4 nativeValue110=fract((r0).ywyy);r11.xy=nativeValue110.xy;
vec4 nativeValue111=((r0).zzzz)*((r11).yyyy);r11.z=nativeValue111.z;
vec4 nativeValue112=((r11).xxzx)+((r11).xxzx);r0.yz=nativeValue112.yz;
vec4 nativeValue113=((r0).zzzz)+((r0).yyyy);r0.y=nativeValue113.y;
vec4 nativeValue114=sourceMin((r0).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r9.y=nativeValue114.y;
vec4 nativeValue115=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x0000000fu,0x0000000fu,0x0000000fu,0x0000000fu)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).xxxx));r0.x=nativeValue115.x;
vec4 nativeValue116=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r7.w=nativeValue116.w;
uint nativeUavAddress117=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress117<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress117]=(r7).yyzw;
vec4 nativeValue118=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r11.xyzw=nativeValue118.xyzw;
vec4 nativeValue119=uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x00000000u,0x00000000u));r10.xy=nativeValue119.xy;
uint nativeUavAddress120=(floatBitsToUint((r11).xxxx)).x;
if(nativeUavAddress120<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress120]=(r10).yyzw;
vec4 nativeValue121=uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x00000000u,0x00000000u));r12.xy=nativeValue121.xy;
uint nativeUavAddress122=(floatBitsToUint((r11).yyyy)).x;
if(nativeUavAddress122<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress122]=(r12).yyzw;
uint nativeUavAddress123=(floatBitsToUint((r11).zzzz)).x;
if(nativeUavAddress123<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress123]=(r10).xyzw;
uint nativeUavAddress124=(floatBitsToUint((r11).wwww)).x;
if(nativeUavAddress124<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress124]=(r12).xyzw;
vec4 nativeValue125=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000005u,0x00000006u,0x00000007u,0x00000008u)))));r10.xyzw=nativeValue125.xyzw;
uint nativeUavAddress126=(floatBitsToUint((r10).xxxx)).x;
if(nativeUavAddress126<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress126]=(r1).xyzw;
uint nativeUavAddress127=(floatBitsToUint((r10).yyyy)).x;
if(nativeUavAddress127<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress127]=(r3).xyzw;
uint nativeUavAddress128=(floatBitsToUint((r10).zzzz)).x;
if(nativeUavAddress128<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress128]=(r7).xyzw;
uint nativeUavAddress129=(floatBitsToUint((r10).wwww)).x;
if(nativeUavAddress129<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress129]=(r4).xyzw;
vec4 nativeValue130=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000009u,0x0000000au,0x0000000bu,0x0000000cu)))));r1.xyzw=nativeValue130.xyzw;
vec4 nativeValue131=(r5).zzzz;r8.x=nativeValue131.x;
vec4 nativeValue132=(r7).zzyz;r8.yz=nativeValue132.yz;
uint nativeUavAddress133=(floatBitsToUint((r1).xxxx)).x;
if(nativeUavAddress133<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress133]=(r8).xyzw;
vec4 nativeValue134=(r5).yyyy;r13.w=nativeValue134.w;
uint nativeUavAddress135=(floatBitsToUint((r1).yyyy)).x;
if(nativeUavAddress135<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress135]=(r13).wxzz;
vec4 nativeValue136=(r5).wwww;r9.z=nativeValue136.z;
vec4 nativeValue137=(r6).yyyy;r9.w=nativeValue137.w;
uint nativeUavAddress138=(floatBitsToUint((r1).zzzz)).x;
if(nativeUavAddress138<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress138]=(r9).xyzw;
vec4 nativeValue139=(r2).zzzw;r5.zw=nativeValue139.zw;
uint nativeUavAddress140=(floatBitsToUint((r1).wwww)).x;
if(nativeUavAddress140<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress140]=(r5).xyzw;
vec4 nativeValue141=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x0000000du,0x0000000eu,0x00000000u)))));r0.yz=nativeValue141.yz;
vec4 nativeValue142=(r6).zzzw;r2.zw=nativeValue142.zw;
uint nativeUavAddress143=(floatBitsToUint((r0).yyyy)).x;
if(nativeUavAddress143<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress143]=(r2).xyzw;
vec4 nativeValue144=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r6.zw=nativeValue144.zw;
uint nativeUavAddress145=(floatBitsToUint((r0).zzzz)).x;
if(nativeUavAddress145<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress145]=(r6).xyzw;
}
return;
}

void main(){d2SourceCompute();}
