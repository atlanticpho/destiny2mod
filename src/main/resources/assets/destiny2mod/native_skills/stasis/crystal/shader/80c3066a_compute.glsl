#version 430
layout(local_size_x=64,local_size_y=1,local_size_z=1)in;
uniform vec4 C_cb0[160];
uniform vec4 C_cb12[8];
uniform vec4 C_cb9[64];
uniform vec4 C_cb10[3];
layout(std430,binding=0)writeonly buffer OriginalUav_u0{vec4 nativeU_u0[];};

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
vec4 nativeValue0=(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)))+((C_cb0[89]).xxxx);r0.x=nativeValue0.x;
vec4 nativeValue1=uintBitsToFloat(sourceFtou((r0).xxxx));r0.x=nativeValue1.x;
vec4 nativeValue2=uintBitsToFloat(uvec4(lessThan(floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx),floatBitsToUint((r0).xxxx)))*0xffffffffu);r0.x=nativeValue2.x;
if(floatBitsToUint((r0).xxxx).x!=0u){
vec4 nativeValue3=uintBitsToFloat(sourceFtou((C_cb0[91]).xxxx));r0.x=nativeValue3.x;
vec4 nativeValue4=(uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)))+((C_cb10[2]).xxxx);r0.y=nativeValue4.y;
vec4 nativeValue5=intBitsToFloat(sourceFtoi((r0).yyyy));r0.y=nativeValue5.y;
vec4 nativeValue6=intBitsToFloat(sourceFtoi((C_cb0[23]).xxxx));r0.z=nativeValue6.z;
vec4 nativeValue7=uintBitsToFloat((floatBitsToUint((r0).zzzz))+(floatBitsToUint((r0).yyyy)));r0.y=nativeValue7.y;
vec4 nativeValue8=(uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)))+((C_cb10[1]).xxxx);r0.z=nativeValue8.z;
vec4 nativeValue9=uintBitsToFloat(uvec4(lessThan((C_cb0[23]).xxxx,(C_cb0[24]).xxxx))*0xffffffffu);r0.w=nativeValue9.w;
vec4 nativeValue10=uintBitsToFloat((floatBitsToUint((r0).wwww))&(floatBitsToUint((C_cb0[23]).xxxx)));r0.w=nativeValue10.w;
vec4 nativeValue11=intBitsToFloat(sourceFtoi((r0).zzzw));r0.zw=nativeValue11.zw;
vec4 nativeValue12=uintBitsToFloat((floatBitsToUint((r0).wwww))+(floatBitsToUint((r0).zzzz)));r0.z=nativeValue12.z;
vec4 nativeValue13=vec4(floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx));r0.w=nativeValue13.w;
vec4 nativeValue14=((r0).wwww)+((C_cb0[19]).xxxx);r1.y=nativeValue14.y;
vec4 nativeValue15=((r1).yyyy)+((C_cb0[21]).xxxx);r2.x=nativeValue15.x;
vec4 nativeValue16=uintBitsToFloat(sourceFtou((r2).xxxx));r2.x=nativeValue16.x;
vec4 nativeValue17=uintBitsToFloat((floatBitsToUint((r2).xxxx))^(floatBitsToUint(uintBitsToFloat(uvec4(0x0000003du,0x0000003du,0x0000003du,0x0000003du)))));r2.y=nativeValue17.y;
vec4 nativeValue18=uintBitsToFloat((floatBitsToUint((r2).xxxx))>>(floatBitsToUint(uintBitsToFloat(uvec4(0x00000010u,0x00000010u,0x00000010u,0x00000010u)))&uvec4(31u)));r2.x=nativeValue18.x;
vec4 nativeValue19=uintBitsToFloat((floatBitsToUint((r2).xxxx))^(floatBitsToUint((r2).yyyy)));r2.x=nativeValue19.x;
vec4 nativeValue20=uintBitsToFloat(floatBitsToUint((r2).xxxx)*floatBitsToUint(uintBitsToFloat(uvec4(0x00000009u,0x00000009u,0x00000009u,0x00000009u))));r2.x=nativeValue20.x;
vec4 nativeValue21=uintBitsToFloat((floatBitsToUint((r2).xxxx))>>(floatBitsToUint(uintBitsToFloat(uvec4(0x00000004u,0x00000004u,0x00000004u,0x00000004u)))&uvec4(31u)));r2.y=nativeValue21.y;
vec4 nativeValue22=uintBitsToFloat((floatBitsToUint((r2).yyyy))^(floatBitsToUint((r2).xxxx)));r2.x=nativeValue22.x;
vec4 nativeValue23=uintBitsToFloat(floatBitsToUint((r2).xxxx)*floatBitsToUint(uintBitsToFloat(uvec4(0x27d4eb2du,0x27d4eb2du,0x27d4eb2du,0x27d4eb2du))));r2.x=nativeValue23.x;
vec4 nativeValue24=uintBitsToFloat((floatBitsToUint((r2).xxxx))>>(floatBitsToUint(uintBitsToFloat(uvec4(0x0000000fu,0x0000000fu,0x0000000fu,0x0000000fu)))&uvec4(31u)));r2.y=nativeValue24.y;
vec4 nativeValue25=uintBitsToFloat((floatBitsToUint((r2).yyyy))^(floatBitsToUint((r2).xxxx)));r2.x=nativeValue25.x;
vec4 nativeValue26=uintBitsToFloat(floatBitsToUint((r2).xxxx)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r2.x=nativeValue26.x;
vec4 nativeValue27=vec4(floatBitsToUint((r2).xxxx));r2.y=nativeValue27.y;
vec4 nativeValue28=uintBitsToFloat(floatBitsToUint((r2).xxxx)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r2.x=nativeValue28.x;
vec4 nativeValue29=vec4(floatBitsToUint((r2).xxxx));r2.z=nativeValue29.z;
vec4 nativeValue30=uintBitsToFloat(floatBitsToUint((r2).xxxx)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r2.x=nativeValue30.x;
vec4 nativeValue31=vec4(floatBitsToUint((r2).xxxx));r2.w=nativeValue31.w;
vec4 nativeValue32=((r2).zwzz)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x00000000u,0x00000000u)));r3.xy=nativeValue32.xy;
vec4 nativeValue33=uintBitsToFloat(floatBitsToUint((r2).xxxx)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r2.x=nativeValue33.x;
vec4 nativeValue34=vec4(floatBitsToUint((r2).xxxx));r2.w=nativeValue34.w;
vec4 nativeValue35=uintBitsToFloat(floatBitsToUint((r2).xxxx)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r2.x=nativeValue35.x;
vec4 nativeValue36=vec4(floatBitsToUint((r2).xxxx));r4.x=nativeValue36.x;
vec4 nativeValue37=((r4).xxxx)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r3.w=nativeValue37.w;
vec4 nativeValue38=sourceSat((C_cb0[3]).zzzz);r4.x=nativeValue38.x;
vec4 nativeValue39=fma((r4).xxxx,uintBitsToFloat(uvec4(0x3fcdea0cu,0xc27e7fdau,0x400aaaacu,0xc315788eu)),uintBitsToFloat(uvec4(0xc03cef6bu,0x432a355cu,0x00000000u,0x422f8c9bu)));r5.xyzw=nativeValue39.xyzw;
vec4 nativeValue40=((r4).xxxx)*((r4).xxxx);r4.y=nativeValue40.y;
vec4 nativeValue41=fma((r5).xxyx,(r4).yyyy,(r5).zzwz);r4.yz=nativeValue41.yz;
vec4 nativeValue42=uintBitsToFloat(uvec4(greaterThanEqual((r4).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x3f4b851fu,0x3f800000u,0x00000000u))))*0xffffffffu);r5.xyz=nativeValue42.xyz;
vec4 nativeValue43=uintBitsToFloat((floatBitsToUint((r5).xyxz))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x3f800000u)))));r5.xyw=nativeValue43.xyw;
vec4 nativeValue44=((r5).ywwy)+((r5).xywx);r5.xyz=nativeValue44.xyz;
vec4 nativeValue45=((r5).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r5.xyz=nativeValue45.xyz;
vec4 nativeValue46=((r5).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r5.xyz=nativeValue46.xyz;
vec4 nativeValue47=fract((r5).xyzx);r5.xyz=nativeValue47.xyz;
vec4 nativeValue48=((r4).yzyy)*((r5).xyxx);r4.xy=nativeValue48.xy;
vec4 nativeValue49=((r4).xyxx)*(uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x00000000u,0x00000000u)));r4.xy=nativeValue49.xy;
vec4 nativeValue50=((r4).yyyy)+((r4).xxxx);r4.x=nativeValue50.x;
vec4 nativeValue51=fma((r5).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r4).xxxx);r4.x=nativeValue51.x;
vec4 nativeValue52=sourceSat(fma((r5).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r4).xxxx));r4.x=nativeValue52.x;
vec4 nativeValue53=fma((r4).xxxx,uintBitsToFloat(uvec4(0xc1600000u,0xc1600000u,0xc1600000u,0xc1600000u)),uintBitsToFloat(uvec4(0x41b00000u,0x41b00000u,0x41b00000u,0x41b00000u)));r4.x=nativeValue53.x;
vec4 nativeValue54=fma((r2).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x2e709cc3u,0x3113c3c6u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0xc103c3c6u,0x00000000u)));r4.yz=nativeValue54.yz;
vec4 nativeValue55=uintBitsToFloat(uvec4(greaterThanEqual((r2).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x4f6a3d71u,0x4f800000u,0x00000000u))))*0xffffffffu);r5.xyz=nativeValue55.xyz;
vec4 nativeValue56=uintBitsToFloat((floatBitsToUint((r5).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r5.xyz=nativeValue56.xyz;
vec4 nativeValue57=((r5).yzyy)+((r5).xyxx);r5.xy=nativeValue57.xy;
vec4 nativeValue58=((r5).xyxx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x00000000u,0x00000000u)));r5.xy=nativeValue58.xy;
vec4 nativeValue59=((r5).xyxx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x00000000u,0x00000000u)));r5.xy=nativeValue59.xy;
vec4 nativeValue60=fract((r5).xyxx);r5.xy=nativeValue60.xy;
vec4 nativeValue61=((r4).yyzy)*((r5).xxyx);r4.yz=nativeValue61.yz;
vec4 nativeValue62=((r4).yyzy)*(uintBitsToFloat(uvec4(0x00000000u,0x40000000u,0x40000000u,0x00000000u)));r4.yz=nativeValue62.yz;
vec4 nativeValue63=((r4).zzzz)+((r4).yyyy);r2.z=nativeValue63.z;
vec4 nativeValue64=sourceSat(((r2).zzzz)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu))));r2.z=nativeValue64.z;
vec4 nativeValue65=fma((r2).zzzz,uintBitsToFloat(uvec4(0x3fe00000u,0x3fe00000u,0x3fe00000u,0x3fe00000u)),uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)));r2.z=nativeValue65.z;
vec4 nativeValue66=((r2).zzzz)*((r4).xxxx);r2.z=nativeValue66.z;
vec4 nativeValue67=((r2).yyyy)*(uintBitsToFloat(uvec4(0x2f800000u,0x2eb2120eu,0x00000000u,0x00000000u)));r4.xy=nativeValue67.xy;
vec4 nativeValue68=fma((r2).yyyy,uintBitsToFloat(uvec4(0x2fa200dau,0x2fa200dau,0x2fa200dau,0x2fa200dau)),uintBitsToFloat(uvec4(0xbf1d0abbu,0xbf1d0abbu,0xbf1d0abbu,0xbf1d0abbu)));r4.z=nativeValue68.z;
vec4 nativeValue69=((r4).xxxx)*((r4).xxxx);r4.w=nativeValue69.w;
vec4 nativeValue70=fma((r4).zzzz,(r4).wwww,(r4).yyyy);r4.y=nativeValue70.y;
vec4 nativeValue71=sourceMax((r4).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r4.y=nativeValue71.y;
vec4 nativeValue72=fma((r4).yyyy,uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)),uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)));r4.y=nativeValue72.y;
vec4 nativeValue73=((r3).yyyy)*((r4).yyyy);r4.y=nativeValue73.y;
vec4 nativeValue74=((r2).wwww)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r3.z=nativeValue74.z;
vec4 nativeValue75=fma((r2).wwww,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x2ecccccdu,0x30b15f16u)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0xc0915f16u)));r4.zw=nativeValue75.zw;
vec4 nativeValue76=uintBitsToFloat(uvec4(greaterThanEqual((r2).wwww,uintBitsToFloat(uvec4(0x00000000u,0x4f62221du,0x4f800000u,0x00000000u))))*0xffffffffu);r5.xyz=nativeValue76.xyz;
vec4 nativeValue77=uintBitsToFloat((floatBitsToUint((r5).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r5.xyz=nativeValue77.xyz;
vec4 nativeValue78=((r5).yzyy)+((r5).xyxx);r5.xy=nativeValue78.xy;
vec4 nativeValue79=((r5).xyxx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x00000000u,0x00000000u)));r5.xy=nativeValue79.xy;
vec4 nativeValue80=((r5).xyxx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x00000000u,0x00000000u)));r5.xy=nativeValue80.xy;
vec4 nativeValue81=fract((r5).xyxx);r5.xy=nativeValue81.xy;
vec4 nativeValue82=((r4).zzzw)*((r5).xxxy);r4.zw=nativeValue82.zw;
vec4 nativeValue83=((r4).zzzw)*(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x40000000u,0x40000000u)));r4.zw=nativeValue83.zw;
vec4 nativeValue84=((r4).wwww)+((r4).zzzz);r2.w=nativeValue84.w;
vec4 nativeValue85=sourceSat(((r2).wwww)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu))));r2.w=nativeValue85.w;
vec4 nativeValue86=fma((r2).wwww,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)));r1.z=nativeValue86.z;
vec4 nativeValue87=fma((r2).yyyy,uintBitsToFloat(uvec4(0x2ea50657u,0x3048420fu,0x2f129931u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0xbf90e6c9u,0x3edacd9fu,0x00000000u)));r5.xyz=nativeValue87.xyz;
vec4 nativeValue88=uintBitsToFloat(uvec4(greaterThanEqual((r2).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x4ece81aau,0x4f1c28f6u,0x4f800000u))))*0xffffffffu);r6.xyzw=nativeValue88.xyzw;
vec4 nativeValue89=uintBitsToFloat((floatBitsToUint((r6).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r6.xyzw=nativeValue89.xyzw;
vec4 nativeValue90=((r6).yzwy)+((r6).xyzx);r6.xyz=nativeValue90.xyz;
vec4 nativeValue91=((r6).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r6.xyz=nativeValue91.xyz;
vec4 nativeValue92=((r6).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r6.xyz=nativeValue92.xyz;
vec4 nativeValue93=fract((r6).xyzx);r6.xyz=nativeValue93.xyz;
vec4 nativeValue94=((r5).xyzx)*((r6).xyzx);r5.xyz=nativeValue94.xyz;
vec4 nativeValue95=((r5).xxxy)+((r5).xxxy);r2.yw=nativeValue95.yw;
vec4 nativeValue96=((r2).wwww)+((r2).yyyy);r2.y=nativeValue96.y;
vec4 nativeValue97=sourceSat(fma((r5).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r2).yyyy));r2.y=nativeValue97.y;
vec4 nativeValue98=fma((r2).yyyy,uintBitsToFloat(uvec4(0x40c00000u,0x40c00000u,0x40c00000u,0x40c00000u)),uintBitsToFloat(uvec4(0xc0400000u,0xc0400000u,0xc0400000u,0xc0400000u)));r5.w=nativeValue98.w;
vec4 nativeValue99=((r0).wwww)+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.w=nativeValue99.w;
vec4 nativeValue100=((r0).wwww)/((C_cb0[89]).xxxx);r0.w=nativeValue100.w;
vec4 nativeValue101=(-((r0).wwww))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r2.y=nativeValue101.y;
vec4 nativeValue102=((r2).yyyy)*((C_cb0[22]).xxxx);r2.y=nativeValue102.y;
vec4 nativeValue103=((r2).yyyy)/((r1).zzzz);r5.z=nativeValue103.z;
vec4 nativeValue104=uintBitsToFloat(floatBitsToUint((r2).xxxx)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r2.x=nativeValue104.x;
vec4 nativeValue105=vec4(floatBitsToUint((r2).xxxx));r2.x=nativeValue105.x;
vec4 nativeValue106=((r2).xxxx)*(uintBitsToFloat(uvec4(0x30c90fdbu,0x30c90fdbu,0x30c90fdbu,0x30c90fdbu)));r2.x=nativeValue106.x;
vec4 nativeAngle107=(r2).xxxx;
vec4 nativeValue107=sin(nativeAngle107);r2.x=nativeValue107.x;
vec4 nativeValue108=cos(nativeAngle107);r6.x=nativeValue108.x;
vec4 nativeValue109=((r4).yyyy)*((r2).xxxx);r7.y=nativeValue109.y;
vec4 nativeValue110=((r4).yyyy)*((r6).xxxx);r7.z=nativeValue110.z;
vec4 nativeAngle111=(C_cb0[4]).yyyy;
vec4 nativeValue111=sin(nativeAngle111);r2.x=nativeValue111.x;
vec4 nativeValue112=cos(nativeAngle111);r6.x=nativeValue112.x;
vec4 nativeValue113=vec4(dot(((r7).yzyy).xy,((r7).yzyy).xy));r2.y=nativeValue113.y;
vec4 nativeValue114=sqrt((r2).yyyy);r2.y=nativeValue114.y;
vec4 nativeValue115=sourceMax((r2).yyyy,uintBitsToFloat(uvec4(0x38d1b717u,0x38d1b717u,0x38d1b717u,0x38d1b717u)));r2.y=nativeValue115.y;
vec4 nativeValue116=((r7).yyyz)/((r2).yyyy);r2.yw=nativeValue116.yw;
vec4 nativeValue117=((r2).xxxx)*((r2).yywy);r6.yz=nativeValue117.yz;
vec4 nativeValue118=((r2).zzzz)*((r6).xyzx);r2.xyz=nativeValue118.xyz;
vec4 nativeValue119=uintBitsToFloat(uvec4(lessThan((C_cb0[154]).xxxx,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u))))*0xffffffffu);r2.w=nativeValue119.w;
if(floatBitsToUint((r2).wwww).x!=0u){
vec4 nativeValue120=(C_cb9[int(floatBitsToInt(r0).y)+32]).xyzw;r6.xyzw=nativeValue120.xyzw;
vec4 nativeValue121=(C_cb9[int(floatBitsToInt(r0).y)+0]).xxyz;r4.yzw=nativeValue121.yzw;
}else{
vec4 nativeValue122=uintBitsToFloat(uvec4(lessThan((C_cb0[154]).xxxx,uintBitsToFloat(uvec4(0x3fc00000u,0x3fc00000u,0x3fc00000u,0x3fc00000u))))*0xffffffffu);r2.w=nativeValue122.w;
if(floatBitsToUint((r2).wwww).x!=0u){
vec4 nativeValue123=(-((C_cb0[157]).xyzx))+((C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx);r8.xyz=nativeValue123.xyz;
vec4 nativeValue124=fma((r0).wwww,(r8).xxyz,(C_cb0[157]).xxyz);r4.yzw=nativeValue124.yzw;
vec4 nativeValue125=(-((C_cb0[156]).xyzw))+((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzw);r8.xyzw=nativeValue125.xyzw;
vec4 nativeValue126=fma((r0).wwww,(r8).xyzw,(C_cb0[156]).xyzw);r8.xyzw=nativeValue126.xyzw;
vec4 nativeValue127=vec4(dot(((r8).xyzw).xyzw,((r8).xyzw).xyzw));r2.w=nativeValue127.w;
vec4 nativeValue128=inversesqrt((r2).wwww);r2.w=nativeValue128.w;
vec4 nativeValue129=((r2).wwww)*((r8).xyzw);r6.xyzw=nativeValue129.xyzw;
}else{
vec4 nativeValue130=(-((C_cb0[157]).xyzx))+((C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx);r8.xyz=nativeValue130.xyz;
vec4 nativeValue131=((C_cb0[157]).xyzx)+(-((C_cb0[158]).xyzx));r9.xyz=nativeValue131.xyz;
vec4 nativeValue132=vec4(dot(((r8).xyzx).xyz,((r8).xyzx).xyz));r2.w=nativeValue132.w;
vec4 nativeValue133=sqrt((r2).wwww);r2.w=nativeValue133.w;
vec4 nativeValue134=sourceMax((r2).wwww,uintBitsToFloat(uvec4(0x3727c5acu,0x3727c5acu,0x3727c5acu,0x3727c5acu)));r2.w=nativeValue134.w;
vec4 nativeValue135=((r8).xyzx)/((r2).wwww);r8.xyz=nativeValue135.xyz;
vec4 nativeValue136=vec4(dot(((r9).xyzx).xyz,((r8).xyzx).xyz));r8.w=nativeValue136.w;
vec4 nativeValue137=((r8).wwww)+((r8).wwww);r8.w=nativeValue137.w;
vec4 nativeValue138=fma((r8).wwww,(r8).xyzx,-((r9).xyzx));r8.xyz=nativeValue138.xyz;
vec4 nativeValue139=vec4(dot(((r8).xyzx).xyz,((r8).xyzx).xyz));r8.w=nativeValue139.w;
vec4 nativeValue140=sqrt((r8).wwww);r8.w=nativeValue140.w;
vec4 nativeValue141=sourceMax((r8).wwww,uintBitsToFloat(uvec4(0x3727c5acu,0x3727c5acu,0x3727c5acu,0x3727c5acu)));r8.w=nativeValue141.w;
vec4 nativeValue142=((r8).xyzx)/((r8).wwww);r8.xyz=nativeValue142.xyz;
vec4 nativeValue143=fma((r8).xyzx,(r2).wwww,(C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx);r8.xyz=nativeValue143.xyz;
vec4 nativeValue144=((r8).xyzx)+(-((C_cb0[157]).xyzx));r8.xyz=nativeValue144.xyz;
vec4 nativeValue145=((r8).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r8.xyz=nativeValue145.xyz;
vec4 nativeValue146=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x40200000u,0x40200000u,0x40200000u,0x40200000u)),(C_cb0[154]).xxxx))*0xffffffffu);r2.w=nativeValue146.w;
if(floatBitsToUint((r2).wwww).x!=0u){
vec4 nativeValue147=vec4(dot(((r9).xyzx).xyz,((r9).xyzx).xyz));r2.w=nativeValue147.w;
vec4 nativeValue148=sqrt((r2).wwww);r2.w=nativeValue148.w;
vec4 nativeValue149=sourceMax((r2).wwww,uintBitsToFloat(uvec4(0x3727c5acu,0x3727c5acu,0x3727c5acu,0x3727c5acu)));r2.w=nativeValue149.w;
vec4 nativeValue150=((C_cb0[158]).xyzx)+(-((C_cb0[159]).xyzx));r10.xyz=nativeValue150.xyz;
vec4 nativeValue151=((r9).xyzx)/((r2).wwww);r11.xyz=nativeValue151.xyz;
vec4 nativeValue152=vec4(dot(((r10).xyzx).xyz,((r11).xyzx).xyz));r8.w=nativeValue152.w;
vec4 nativeValue153=((r8).wwww)+((r8).wwww);r8.w=nativeValue153.w;
vec4 nativeValue154=fma((r8).wwww,(r11).xyzx,-((r10).xyzx));r10.xyz=nativeValue154.xyz;
vec4 nativeValue155=vec4(dot(((r10).xyzx).xyz,((r10).xyzx).xyz));r8.w=nativeValue155.w;
vec4 nativeValue156=sqrt((r8).wwww);r8.w=nativeValue156.w;
vec4 nativeValue157=sourceMax((r8).wwww,uintBitsToFloat(uvec4(0x3727c5acu,0x3727c5acu,0x3727c5acu,0x3727c5acu)));r8.w=nativeValue157.w;
vec4 nativeValue158=((r10).xyzx)/((r8).wwww);r10.xyz=nativeValue158.xyz;
vec4 nativeValue159=fma((r10).xyzx,(r2).wwww,(C_cb0[157]).xyzx);r10.xyz=nativeValue159.xyz;
vec4 nativeValue160=((r10).xyzx)+(-((C_cb0[158]).xyzx));r10.xyz=nativeValue160.xyz;
vec4 nativeValue161=((r10).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r9.xyz=nativeValue161.xyz;
}
vec4 nativeValue162=((r0).wwww)*((r0).wwww);r2.w=nativeValue162.w;
vec4 nativeValue163=((r0).wwww)*((r2).wwww);r8.w=nativeValue163.w;
vec4 nativeValue164=((r2).wwww)*(uintBitsToFloat(uvec4(0x40400000u,0x40400000u,0x40400000u,0x40400000u)));r9.w=nativeValue164.w;
vec4 nativeValue165=fma((r8).wwww,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),-((r9).wwww));r10.x=nativeValue165.x;
vec4 nativeValue166=((r10).xxxx)+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r10.x=nativeValue166.x;
vec4 nativeValue167=fma((r8).wwww,uintBitsToFloat(uvec4(0xc0000000u,0xc0000000u,0xc0000000u,0xc0000000u)),(r9).wwww);r9.w=nativeValue167.w;
vec4 nativeValue168=fma(-((r2).wwww),uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r8).wwww);r8.w=nativeValue168.w;
vec4 nativeValue169=((r0).wwww)+((r8).wwww);r8.w=nativeValue169.w;
vec4 nativeValue170=fma((r2).wwww,(r0).wwww,-((r2).wwww));r2.w=nativeValue170.w;
vec4 nativeValue171=((r9).wwww)*((C_cb9[int(floatBitsToInt(r0).y)+0]).xxyz);r10.yzw=nativeValue171.yzw;
vec4 nativeValue172=fma((r10).xxxx,(C_cb0[157]).xyzx,(r10).yzwy);r10.xyz=nativeValue172.xyz;
vec4 nativeValue173=fma((r8).wwww,(r9).xyzx,(r10).xyzx);r9.xyz=nativeValue173.xyz;
vec4 nativeValue174=fma((r2).wwww,(r8).xxyz,(r9).xxyz);r4.yzw=nativeValue174.yzw;
vec4 nativeValue175=(-((C_cb0[156]).xyzw))+((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzw);r8.xyzw=nativeValue175.xyzw;
vec4 nativeValue176=fma((r0).wwww,(r8).xyzw,(C_cb0[156]).xyzw);r8.xyzw=nativeValue176.xyzw;
vec4 nativeValue177=vec4(dot(((r8).xyzw).xyzw,((r8).xyzw).xyzw));r0.y=nativeValue177.y;
vec4 nativeValue178=inversesqrt((r0).yyyy);r0.y=nativeValue178.y;
vec4 nativeValue179=((r0).yyyy)*((r8).xyzw);r6.xyzw=nativeValue179.xyzw;
}
}
vec4 nativeValue180=((C_cb9[int(floatBitsToInt(r0).z)+0]).zxyz)*((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy);r8.xyz=nativeValue180.xyz;
vec4 nativeValue181=fma((C_cb9[int(floatBitsToInt(r0).z)+0]).yzxy,(C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz,-((r8).xyzx));r8.xyz=nativeValue181.xyz;
vec4 nativeValue182=vec4(dot(((C_cb9[int(floatBitsToInt(r0).z)+0]).xyzx).xyz,((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx).xyz));r0.y=nativeValue182.y;
vec4 nativeValue183=-((r0).yyyy);r8.w=nativeValue183.w;
vec4 nativeValue184=(C_cb9[int(floatBitsToInt(r0).z)+0]).xyzx;r9.xyz=nativeValue184.xyz;
vec4 nativeValue185=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r9.w=nativeValue185.w;
vec4 nativeValue186=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r9).xyzw,(r8).xyzw);r8.xyzw=nativeValue186.xyzw;
vec4 nativeValue187=((r8).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz));r9.xyz=nativeValue187.xyz;
vec4 nativeValue188=fma(-((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy),(r8).zxyz,-((r9).xyzx));r9.xyz=nativeValue188.xyz;
vec4 nativeValue189=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r8).xyzx,(r9).xyzx);r8.xyz=nativeValue189.xyz;
vec4 nativeValue190=fma((r8).wwww,-((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx),(r8).xyzx);r8.xyz=nativeValue190.xyz;
vec4 nativeValue191=((r6).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz));r9.xyz=nativeValue191.xyz;
vec4 nativeValue192=fma(-((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy),(r6).zxyz,-((r9).xyzx));r9.xyz=nativeValue192.xyz;
vec4 nativeValue193=vec4(dot((-((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx)).xyz,((r6).xyzx).xyz));r0.y=nativeValue193.y;
vec4 nativeValue194=-((r0).yyyy);r10.w=nativeValue194.w;
vec4 nativeValue195=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r6).xyzx,(r9).xyzx);r10.xyz=nativeValue195.xyz;
vec4 nativeValue196=(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x3f800000u)))*((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzw);r9.xyzw=nativeValue196.xyzw;
vec4 nativeValue197=fma((r6).wwww,(r9).xyzw,(r10).xyzw);r6.xyzw=nativeValue197.xyzw;
vec4 nativeValue198=((r4).wyzw)*((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy);r9.xyz=nativeValue198.xyz;
vec4 nativeValue199=fma((r4).zwyz,(C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz,-((r9).xyzx));r9.xyz=nativeValue199.xyz;
vec4 nativeValue200=vec4(dot(((r4).yzwy).xyz,((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx).xyz));r0.y=nativeValue200.y;
vec4 nativeValue201=-((r0).yyyy);r9.w=nativeValue201.w;
vec4 nativeValue202=((r4).yzwy)*((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww);r10.xyz=nativeValue202.xyz;
vec4 nativeValue203=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r10.w=nativeValue203.w;
vec4 nativeValue204=((r9).xyzw)+((r10).xyzw);r9.xyzw=nativeValue204.xyzw;
vec4 nativeValue205=((r9).yyzx)*(-((C_cb9[int(floatBitsToInt(r0).z)+32]).zzxy));r4.yzw=nativeValue205.yzw;
vec4 nativeValue206=fma(-((C_cb9[int(floatBitsToInt(r0).z)+32]).yyzx),(r9).zzxy,-((r4).yyzw));r4.yzw=nativeValue206.yzw;
vec4 nativeValue207=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r9).xxyz,(r4).yyzw);r4.yzw=nativeValue207.yzw;
vec4 nativeValue208=fma((r9).wwww,-((C_cb9[int(floatBitsToInt(r0).z)+32]).xxyz),(r4).yyzw);r4.yzw=nativeValue208.yzw;
vec4 nativeValue209=((r4).yyzw)+(-((r8).xxyz));r4.yzw=nativeValue209.yzw;
vec4 nativeValue210=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r7.xw=nativeValue210.xw;
vec4 nativeValue211=(-((r6).yzxy))*((r7).zwyz);r8.xyz=nativeValue211.xyz;
vec4 nativeValue212=fma((r7).yzwy,-((r6).zxyz),-((r8).xyzx));r8.xyz=nativeValue212.xyz;
vec4 nativeValue213=vec4(dot(((r7).yzyy).xy,(-((r6).yzyy)).xy));r0.y=nativeValue213.y;
vec4 nativeValue214=-((r0).yyyy);r8.w=nativeValue214.w;
vec4 nativeValue215=fma((r6).wwww,(r7).xyzw,(r8).xyzw);r7.xyzw=nativeValue215.xyzw;
vec4 nativeValue216=((r6).zxyz)*((r7).yzxy);r8.xyz=nativeValue216.xyz;
vec4 nativeValue217=fma((r6).yzxy,(r7).zxyz,-((r8).xyzx));r8.xyz=nativeValue217.xyz;
vec4 nativeValue218=fma((r6).wwww,(r7).xyzx,(r8).xyzx);r7.xyz=nativeValue218.xyz;
vec4 nativeValue219=fma((r7).wwww,(r6).xyzx,(r7).xyzx);r7.xyz=nativeValue219.xyz;
vec4 nativeValue220=((r4).yzwy)+((r7).xyzx);r7.xyz=nativeValue220.xyz;
vec4 nativeValue221=((r2).zzxy)*(-((r6).yyzx));r4.yzw=nativeValue221.yzw;
vec4 nativeValue222=fma((r2).yzxy,-((r6).zxyz),-((r4).yzwy));r8.xyz=nativeValue222.xyz;
vec4 nativeValue223=vec4(dot(((r2).xyzx).xyz,(-((r6).xyzx)).xyz));r0.y=nativeValue223.y;
vec4 nativeValue224=-((r0).yyyy);r8.w=nativeValue224.w;
vec4 nativeValue225=((r2).xyzx)*((r6).wwww);r2.xyz=nativeValue225.xyz;
vec4 nativeValue226=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.w=nativeValue226.w;
vec4 nativeValue227=((r2).xyzw)+((r8).xyzw);r2.xyzw=nativeValue227.xyzw;
vec4 nativeValue228=((r2).yyzx)*((r6).zzxy);r4.yzw=nativeValue228.yzw;
vec4 nativeValue229=fma((r6).yyzx,(r2).zzxy,-((r4).yyzw));r4.yzw=nativeValue229.yzw;
vec4 nativeValue230=fma((r6).wwww,(r2).xyzx,(r4).yzwy);r2.xyz=nativeValue230.xyz;
vec4 nativeValue231=fma((r2).wwww,(r6).xyzx,(r2).xyzx);r2.xyz=nativeValue231.xyz;
vec4 nativeValue232=((r7).zzxy)*(-((C_cb9[int(floatBitsToInt(r0).z)+32]).yyzx));r4.yzw=nativeValue232.yzw;
vec4 nativeValue233=fma((r7).yzxy,-((C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz),-((r4).yzwy));r6.xyz=nativeValue233.xyz;
vec4 nativeValue234=vec4(dot(((r7).xyzx).xyz,(-((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx)).xyz));r0.y=nativeValue234.y;
vec4 nativeValue235=-((r0).yyyy);r6.w=nativeValue235.w;
vec4 nativeValue236=((r7).xyzx)*((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww);r8.xyz=nativeValue236.xyz;
vec4 nativeValue237=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r8.w=nativeValue237.w;
vec4 nativeValue238=((r6).xyzw)+((r8).xyzw);r6.xyzw=nativeValue238.xyzw;
vec4 nativeValue239=((r6).yyzx)*((C_cb9[int(floatBitsToInt(r0).z)+32]).zzxy);r4.yzw=nativeValue239.yzw;
vec4 nativeValue240=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).yyzx,(r6).zzxy,-((r4).yyzw));r4.yzw=nativeValue240.yzw;
vec4 nativeValue241=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r6).xxyz,(r4).yyzw);r4.yzw=nativeValue241.yzw;
vec4 nativeValue242=fma((r6).wwww,(C_cb9[int(floatBitsToInt(r0).z)+32]).xxyz,(r4).yyzw);r4.yzw=nativeValue242.yzw;
vec4 nativeValue243=((r4).yyzw)+((C_cb9[int(floatBitsToInt(r0).z)+0]).xxyz);r0.yzw=nativeValue243.yzw;
vec4 nativeValue244=((r0).yyzw)+(-((C_cb12[7]).xxyz));r0.yzw=nativeValue244.yzw;
vec4 nativeValue245=vec4(dot(((r0).yzwy).xyz,((r0).yzwy).xyz));r0.y=nativeValue245.y;
vec4 nativeValue246=sqrt((r0).yyyy);r5.y=nativeValue246.y;
vec4 nativeValue247=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000005u,0x00000005u,0x00000005u,0x00000005u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).xxxx));r0.x=nativeValue247.x;
vec4 nativeValue248=uintBitsToFloat(uvec4(0x47c35000u,0x47c35000u,0x47c35000u,0x47c35000u));r2.w=nativeValue248.w;
uint nativeUavAddress249=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress249<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress249]=(r2).xyzw;
vec4 nativeValue250=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r2.xyzw=nativeValue250.xyzw;
vec4 nativeValue251=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r7.w=nativeValue251.w;
uint nativeUavAddress252=(floatBitsToUint((r2).xxxx)).x;
if(nativeUavAddress252<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress252]=(r7).xyzw;
vec4 nativeValue253=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r5.x=nativeValue253.x;
uint nativeUavAddress254=(floatBitsToUint((r2).yyyy)).x;
if(nativeUavAddress254<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress254]=(r5).xyzw;
vec4 nativeValue255=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.x=nativeValue255.x;
vec4 nativeValue256=(r4).xxxx;r1.w=nativeValue256.w;
uint nativeUavAddress257=(floatBitsToUint((r2).zzzz)).x;
if(nativeUavAddress257<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress257]=(r1).xyzw;
uint nativeUavAddress258=(floatBitsToUint((r2).wwww)).x;
if(nativeUavAddress258<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress258]=(r3).xyzw;
}
return;
}

void main(){d2SourceCompute();}
