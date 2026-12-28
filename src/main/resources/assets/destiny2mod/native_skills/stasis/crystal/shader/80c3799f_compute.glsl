#version 430
layout(local_size_x=64,local_size_y=1,local_size_z=1)in;
uniform vec4 C_cb0[92];
uniform vec4 C_cb12[8];
uniform vec4 C_cb9[64];
uniform vec4 C_cb10[2];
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
vec4 nativeValue4=(uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)))+((C_cb10[1]).xxxx);r0.y=nativeValue4.y;
vec4 nativeValue5=uintBitsToFloat(uvec4(lessThan((C_cb0[23]).xxxx,(C_cb0[24]).xxxx))*0xffffffffu);r0.z=nativeValue5.z;
vec4 nativeValue6=uintBitsToFloat((floatBitsToUint((r0).zzzz))&(floatBitsToUint((C_cb0[23]).xxxx)));r0.z=nativeValue6.z;
vec4 nativeValue7=intBitsToFloat(sourceFtoi((r0).yyzy));r0.yz=nativeValue7.yz;
vec4 nativeValue8=uintBitsToFloat((floatBitsToUint((r0).zzzz))+(floatBitsToUint((r0).yyyy)));r0.y=nativeValue8.y;
vec4 nativeValue9=vec4(floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx));r0.z=nativeValue9.z;
vec4 nativeValue10=((r0).zzzz)+((C_cb0[19]).xxxx);r1.y=nativeValue10.y;
vec4 nativeValue11=((r1).yyyy)+((C_cb0[21]).xxxx);r0.z=nativeValue11.z;
vec4 nativeValue12=uintBitsToFloat(sourceFtou((r0).zzzz));r0.z=nativeValue12.z;
vec4 nativeValue13=uintBitsToFloat((floatBitsToUint((r0).zzzz))^(floatBitsToUint(uintBitsToFloat(uvec4(0x0000003du,0x0000003du,0x0000003du,0x0000003du)))));r0.w=nativeValue13.w;
vec4 nativeValue14=uintBitsToFloat((floatBitsToUint((r0).zzzz))>>(floatBitsToUint(uintBitsToFloat(uvec4(0x00000010u,0x00000010u,0x00000010u,0x00000010u)))&uvec4(31u)));r0.z=nativeValue14.z;
vec4 nativeValue15=uintBitsToFloat((floatBitsToUint((r0).zzzz))^(floatBitsToUint((r0).wwww)));r0.z=nativeValue15.z;
vec4 nativeValue16=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x00000009u,0x00000009u,0x00000009u,0x00000009u))));r0.z=nativeValue16.z;
vec4 nativeValue17=uintBitsToFloat((floatBitsToUint((r0).zzzz))>>(floatBitsToUint(uintBitsToFloat(uvec4(0x00000004u,0x00000004u,0x00000004u,0x00000004u)))&uvec4(31u)));r0.w=nativeValue17.w;
vec4 nativeValue18=uintBitsToFloat((floatBitsToUint((r0).wwww))^(floatBitsToUint((r0).zzzz)));r0.z=nativeValue18.z;
vec4 nativeValue19=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x27d4eb2du,0x27d4eb2du,0x27d4eb2du,0x27d4eb2du))));r0.z=nativeValue19.z;
vec4 nativeValue20=uintBitsToFloat((floatBitsToUint((r0).zzzz))>>(floatBitsToUint(uintBitsToFloat(uvec4(0x0000000fu,0x0000000fu,0x0000000fu,0x0000000fu)))&uvec4(31u)));r0.w=nativeValue20.w;
vec4 nativeValue21=uintBitsToFloat((floatBitsToUint((r0).wwww))^(floatBitsToUint((r0).zzzz)));r0.z=nativeValue21.z;
vec4 nativeValue22=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue22.z;
vec4 nativeValue23=vec4(floatBitsToUint((r0).zzzz));r0.w=nativeValue23.w;
vec4 nativeValue24=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue24.z;
vec4 nativeValue25=vec4(floatBitsToUint((r0).zzzz));r2.x=nativeValue25.x;
vec4 nativeValue26=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue26.z;
vec4 nativeValue27=vec4(floatBitsToUint((r0).zzzz));r2.y=nativeValue27.y;
vec4 nativeValue28=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue28.z;
vec4 nativeValue29=vec4(floatBitsToUint((r0).zzzz));r2.z=nativeValue29.z;
vec4 nativeValue30=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue30.z;
vec4 nativeValue31=vec4(floatBitsToUint((r0).zzzz));r2.w=nativeValue31.w;
vec4 nativeValue32=((r2).yyzw)*(uintBitsToFloat(uvec4(0x00000000u,0x2f800000u,0x2f800000u,0x2f800000u)));r3.yzw=nativeValue32.yzw;
vec4 nativeValue33=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue33.z;
vec4 nativeValue34=vec4(floatBitsToUint((r0).zzzz));r2.w=nativeValue34.w;
vec4 nativeValue35=((r2).wwww)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r4.x=nativeValue35.x;
vec4 nativeValue36=((r2).xxxx)*(uintBitsToFloat(uvec4(0x2f800000u,0x303a0be9u,0x2f800008u,0x00000000u)));r5.xyz=nativeValue36.xyz;
vec4 nativeValue37=fma((r2).xxxx,uintBitsToFloat(uvec4(0x2f84362au,0x2f84362au,0x2f84362au,0x2f84362au)),uintBitsToFloat(uvec4(0xc03c26fau,0xc03c26fau,0xc03c26fau,0xc03c26fau)));r2.w=nativeValue37.w;
vec4 nativeValue38=((r5).xxxx)*((r5).xxxx);r5.w=nativeValue38.w;
vec4 nativeValue39=sourceSat(fma((r2).wwww,(r5).wwww,(r5).yyyy));r2.w=nativeValue39.w;
vec4 nativeValue40=(-((r2).wwww))+(uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)));r2.w=nativeValue40.w;
vec4 nativeValue41=uintBitsToFloat(uvec4(greaterThanEqual((r2).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x4f7fffefu,0x4f800000u,0x00000000u))))*0xffffffffu);r6.xyz=nativeValue41.xyz;
vec4 nativeValue42=uintBitsToFloat((floatBitsToUint((r6).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r6.xyz=nativeValue42.xyz;
vec4 nativeValue43=((r6).yyyz)+((r6).xxxy);r5.yw=nativeValue43.yw;
vec4 nativeValue44=((r5).yyyw)+(uintBitsToFloat(uvec4(0x00000000u,0x358637bdu,0x00000000u,0x358637bdu)));r5.yw=nativeValue44.yw;
vec4 nativeValue45=((r5).yyyw)*(uintBitsToFloat(uvec4(0x00000000u,0x3f000000u,0x00000000u,0x3f000000u)));r5.yw=nativeValue45.yw;
vec4 nativeValue46=fract((r5).yywy);r6.yz=nativeValue46.yz;
vec4 nativeValue47=((r5).zzzz)*((r6).yyyy);r6.x=nativeValue47.x;
vec4 nativeValue48=((r6).xxzx)*(uintBitsToFloat(uvec4(0x00000000u,0x40000000u,0x40000000u,0x00000000u)));r5.yz=nativeValue48.yz;
vec4 nativeValue49=((r5).zzzz)+((r5).yyyy);r2.x=nativeValue49.x;
vec4 nativeValue50=((r2).xxxx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu)));r2.x=nativeValue50.x;
vec4 nativeValue51=sourceMin((r2).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r2.x=nativeValue51.x;
vec4 nativeValue52=fma((r2).xxxx,uintBitsToFloat(uvec4(0x3dc28f5cu,0x3dc28f5cu,0x3dc28f5cu,0x3dc28f5cu)),uintBitsToFloat(uvec4(0x3ba3d70au,0x3ba3d70au,0x3ba3d70au,0x3ba3d70au)));r2.x=nativeValue52.x;
vec4 nativeValue53=fma((r2).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x2e7ef49du,0x308b0df8u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0xc0561befu,0x00000000u)));r5.yz=nativeValue53.yz;
vec4 nativeValue54=uintBitsToFloat(uvec4(greaterThanEqual((r2).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x4f511117u,0x4f800000u,0x00000000u))))*0xffffffffu);r6.xyz=nativeValue54.xyz;
vec4 nativeValue55=uintBitsToFloat((floatBitsToUint((r6).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r6.xyz=nativeValue55.xyz;
vec4 nativeValue56=((r6).yzyy)+((r6).xyxx);r6.xy=nativeValue56.xy;
vec4 nativeValue57=((r6).xyxx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x00000000u,0x00000000u)));r6.xy=nativeValue57.xy;
vec4 nativeValue58=((r6).xyxx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x00000000u,0x00000000u)));r6.xy=nativeValue58.xy;
vec4 nativeValue59=fract((r6).xyxx);r6.xy=nativeValue59.xy;
vec4 nativeValue60=((r5).yyzy)*((r6).xxyx);r5.yz=nativeValue60.yz;
vec4 nativeValue61=((r5).yyzy)*(uintBitsToFloat(uvec4(0x00000000u,0x40000000u,0x40000000u,0x00000000u)));r5.yz=nativeValue61.yz;
vec4 nativeValue62=((r5).zzzz)+((r5).yyyy);r2.z=nativeValue62.z;
vec4 nativeValue63=sourceSat(((r2).zzzz)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu))));r2.z=nativeValue63.z;
vec4 nativeValue64=fma((r2).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.z=nativeValue64.z;
vec4 nativeValue65=(uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)))+((C_cb10[0]).xxxx);r2.z=nativeValue65.z;
vec4 nativeValue66=intBitsToFloat(sourceFtoi((r2).zzzz));r2.z=nativeValue66.z;
vec4 nativeValue67=fma((r2).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x2fc00000u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0xbf000000u,0x00000000u,0x00000000u)));r5.yzw=nativeValue67.yzw;
vec4 nativeValue68=((r5).wwyy)*(-((C_cb9[int(floatBitsToInt(r2).z)+32]).zxyx));r6.xyzw=nativeValue68.xyzw;
vec4 nativeValue69=fma(-((r5).wyww),-((C_cb9[int(floatBitsToInt(r2).z)+32]).yzxy),(r6).xyzx);r7.xyz=nativeValue69.xyz;
vec4 nativeValue70=-((r6).wwww);r7.w=nativeValue70.w;
vec4 nativeValue71=((r5).yzwy)*((C_cb9[int(floatBitsToInt(r2).z)+32]).wwww);r6.xyz=nativeValue71.xyz;
vec4 nativeValue72=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r6.w=nativeValue72.w;
vec4 nativeValue73=((r6).xyzw)+((r7).xyzw);r6.xyzw=nativeValue73.xyzw;
vec4 nativeValue74=((r6).yyzx)*((C_cb9[int(floatBitsToInt(r2).z)+32]).zzxy);r5.yzw=nativeValue74.yzw;
vec4 nativeValue75=fma((C_cb9[int(floatBitsToInt(r2).z)+32]).yyzx,(r6).zzxy,-((r5).yyzw));r5.yzw=nativeValue75.yzw;
vec4 nativeValue76=fma((C_cb9[int(floatBitsToInt(r2).z)+32]).wwww,(r6).xxyz,(r5).yyzw);r5.yzw=nativeValue76.yzw;
vec4 nativeValue77=fma((r6).wwww,(C_cb9[int(floatBitsToInt(r2).z)+32]).xxyz,(r5).yyzw);r5.yzw=nativeValue77.yzw;
vec4 nativeValue78=((r5).yyzw)+((C_cb9[int(floatBitsToInt(r2).z)+0]).xxyz);r5.yzw=nativeValue78.yzw;
vec4 nativeValue79=((r0).wwww)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r1.w=nativeValue79.w;
vec4 nativeValue80=fma((r0).wwww,uintBitsToFloat(uvec4(0x2ea50657u,0x3048420fu,0x2f129931u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0xbf90e6c9u,0x3edacd9fu,0x00000000u)));r6.xyz=nativeValue80.xyz;
vec4 nativeValue81=uintBitsToFloat(uvec4(greaterThanEqual((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x4ece81aau,0x4f1c28f6u,0x4f800000u))))*0xffffffffu);r7.xyzw=nativeValue81.xyzw;
vec4 nativeValue82=uintBitsToFloat((floatBitsToUint((r7).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r7.xyzw=nativeValue82.xyzw;
vec4 nativeValue83=((r7).yzwy)+((r7).xyzx);r7.xyz=nativeValue83.xyz;
vec4 nativeValue84=((r7).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r7.xyz=nativeValue84.xyz;
vec4 nativeValue85=((r7).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r7.xyz=nativeValue85.xyz;
vec4 nativeValue86=fract((r7).xyzx);r7.xyz=nativeValue86.xyz;
vec4 nativeValue87=((r6).xyzx)*((r7).xyzx);r6.xyz=nativeValue87.xyz;
vec4 nativeValue88=((r6).xyxx)+((r6).xyxx);r6.xy=nativeValue88.xy;
vec4 nativeValue89=((r6).yyyy)+((r6).xxxx);r0.w=nativeValue89.w;
vec4 nativeValue90=sourceSat(fma((r6).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r0).wwww));r0.w=nativeValue90.w;
vec4 nativeValue91=fma((r0).wwww,uintBitsToFloat(uvec4(0x40c00000u,0x40c00000u,0x40c00000u,0x40c00000u)),uintBitsToFloat(uvec4(0xc0400000u,0xc0400000u,0xc0400000u,0xc0400000u)));r6.w=nativeValue91.w;
vec4 nativeValue92=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue92.z;
vec4 nativeValue93=vec4(floatBitsToUint((r0).zzzz));r0.w=nativeValue93.w;
vec4 nativeValue94=((r0).wwww)*(uintBitsToFloat(uvec4(0x30c90fdbu,0x30c90fdbu,0x30c90fdbu,0x30c90fdbu)));r0.w=nativeValue94.w;
vec4 nativeAngle95=(r0).wwww;
vec4 nativeValue95=sin(nativeAngle95);r7.x=nativeValue95.x;
vec4 nativeValue96=cos(nativeAngle95);r8.x=nativeValue96.x;
vec4 nativeValue97=((r2).xxxx)*((r7).xxxx);r7.y=nativeValue97.y;
vec4 nativeValue98=((r2).xxxx)*((r8).xxxx);r7.z=nativeValue98.z;
vec4 nativeValue99=uintBitsToFloat(uvec4(0x3f800000u,0x00000000u,0x00000000u,0x00000000u));r7.xw=nativeValue99.xw;
vec4 nativeValue100=((r7).xyzx)*(uintBitsToFloat(uvec4(0x00000000u,0x40000000u,0x3f800000u,0x00000000u)));r7.xyz=nativeValue100.xyz;
vec4 nativeValue101=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue101.z;
vec4 nativeValue102=vec4(floatBitsToUint((r0).zzzz));r0.w=nativeValue102.w;
vec4 nativeValue103=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue103.z;
vec4 nativeValue104=vec4(floatBitsToUint((r0).zzzz));r0.z=nativeValue104.z;
vec4 nativeValue105=((r0).zzzw)*(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x30490fdcu,0x30c90fdbu)));r0.zw=nativeValue105.zw;
vec4 nativeAngle106=(r0).zzzz;
vec4 nativeValue106=sin(nativeAngle106);r2.x=nativeValue106.x;
vec4 nativeValue107=cos(nativeAngle106);r8.x=nativeValue107.x;
vec4 nativeAngle108=(r0).wwww;
vec4 nativeValue108=sin(nativeAngle108);r9.x=nativeValue108.x;
vec4 nativeValue109=cos(nativeAngle108);r10.x=nativeValue109.x;
vec4 nativeValue110=((r2).xxxx)*((r9).xxxx);r8.y=nativeValue110.y;
vec4 nativeValue111=((r2).xxxx)*((r10).xxxx);r8.z=nativeValue111.z;
vec4 nativeValue112=((r2).wwww)*((r8).xyxz);r2.xyw=nativeValue112.xyw;
vec4 nativeValue113=((C_cb9[int(floatBitsToInt(r0).y)+0]).zxyz)*((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy);r8.xyz=nativeValue113.xyz;
vec4 nativeValue114=fma((C_cb9[int(floatBitsToInt(r0).y)+0]).yzxy,(C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz,-((r8).xyzx));r8.xyz=nativeValue114.xyz;
vec4 nativeValue115=vec4(dot(((C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx).xyz,((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx).xyz));r0.z=nativeValue115.z;
vec4 nativeValue116=-((r0).zzzz);r8.w=nativeValue116.w;
vec4 nativeValue117=(C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx;r9.xyz=nativeValue117.xyz;
vec4 nativeValue118=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r9.w=nativeValue118.w;
vec4 nativeValue119=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r9).xyzw,(r8).xyzw);r8.xyzw=nativeValue119.xyzw;
vec4 nativeValue120=((r8).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz));r9.xyz=nativeValue120.xyz;
vec4 nativeValue121=fma(-((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy),(r8).zxyz,-((r9).xyzx));r9.xyz=nativeValue121.xyz;
vec4 nativeValue122=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r8).xyzx,(r9).xyzx);r8.xyz=nativeValue122.xyz;
vec4 nativeValue123=fma((r8).wwww,-((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx),(r8).xyzx);r8.xyz=nativeValue123.xyz;
vec4 nativeValue124=((C_cb9[int(floatBitsToInt(r2).z)+32]).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz));r9.xyz=nativeValue124.xyz;
vec4 nativeValue125=fma(-((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy),(C_cb9[int(floatBitsToInt(r2).z)+32]).zxyz,-((r9).xyzx));r9.xyz=nativeValue125.xyz;
vec4 nativeValue126=vec4(dot((-((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx)).xyz,((C_cb9[int(floatBitsToInt(r2).z)+32]).xyzx).xyz));r0.z=nativeValue126.z;
vec4 nativeValue127=-((r0).zzzz);r10.w=nativeValue127.w;
vec4 nativeValue128=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(C_cb9[int(floatBitsToInt(r2).z)+32]).xyzx,(r9).xyzx);r10.xyz=nativeValue128.xyz;
vec4 nativeValue129=(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x3f800000u)))*((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzw);r9.xyzw=nativeValue129.xyzw;
vec4 nativeValue130=fma((C_cb9[int(floatBitsToInt(r2).z)+32]).wwww,(r9).xyzw,(r10).xyzw);r9.xyzw=nativeValue130.xyzw;
vec4 nativeValue131=((r5).wyzw)*((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy);r10.xyz=nativeValue131.xyz;
vec4 nativeValue132=fma((r5).zwyz,(C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz,-((r10).xyzx));r10.xyz=nativeValue132.xyz;
vec4 nativeValue133=vec4(dot(((r5).yzwy).xyz,((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx).xyz));r0.z=nativeValue133.z;
vec4 nativeValue134=-((r0).zzzz);r10.w=nativeValue134.w;
vec4 nativeValue135=((r5).yzwy)*((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww);r11.xyz=nativeValue135.xyz;
vec4 nativeValue136=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r11.w=nativeValue136.w;
vec4 nativeValue137=((r10).xyzw)+((r11).xyzw);r10.xyzw=nativeValue137.xyzw;
vec4 nativeValue138=((r10).yyzx)*(-((C_cb9[int(floatBitsToInt(r0).y)+32]).zzxy));r5.yzw=nativeValue138.yzw;
vec4 nativeValue139=fma(-((C_cb9[int(floatBitsToInt(r0).y)+32]).yyzx),(r10).zzxy,-((r5).yyzw));r5.yzw=nativeValue139.yzw;
vec4 nativeValue140=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r10).xxyz,(r5).yyzw);r5.yzw=nativeValue140.yzw;
vec4 nativeValue141=fma((r10).wwww,-((C_cb9[int(floatBitsToInt(r0).y)+32]).xxyz),(r5).yyzw);r5.yzw=nativeValue141.yzw;
vec4 nativeValue142=((r5).yyzw)+(-((r8).xxyz));r5.yzw=nativeValue142.yzw;
vec4 nativeValue143=((r7).zxyz)*(-((r9).yzxy));r8.xyz=nativeValue143.xyz;
vec4 nativeValue144=fma((r7).yzxy,-((r9).zxyz),-((r8).xyzx));r8.xyz=nativeValue144.xyz;
vec4 nativeValue145=vec4(dot(((r7).yzyy).xy,(-((r9).yzyy)).xy));r0.z=nativeValue145.z;
vec4 nativeValue146=-((r0).zzzz);r8.w=nativeValue146.w;
vec4 nativeValue147=fma((r9).wwww,(r7).wyzw,(r8).xyzw);r7.xyzw=nativeValue147.xyzw;
vec4 nativeValue148=((r7).yzxy)*((r9).zxyz);r8.xyz=nativeValue148.xyz;
vec4 nativeValue149=fma((r9).yzxy,(r7).zxyz,-((r8).xyzx));r8.xyz=nativeValue149.xyz;
vec4 nativeValue150=fma((r9).wwww,(r7).xyzx,(r8).xyzx);r7.xyz=nativeValue150.xyz;
vec4 nativeValue151=fma((r7).wwww,(r9).xyzx,(r7).xyzx);r7.xyz=nativeValue151.xyz;
vec4 nativeValue152=((r5).yzwy)+((r7).xyzx);r7.xyz=nativeValue152.xyz;
vec4 nativeValue153=((r2).wwxy)*(-((r9).yyzx));r5.yzw=nativeValue153.yzw;
vec4 nativeValue154=fma((r2).ywxy,-((r9).zxyz),-((r5).yzwy));r8.xyz=nativeValue154.xyz;
vec4 nativeValue155=vec4(dot(((r2).xywx).xyz,(-((r9).xyzx)).xyz));r0.z=nativeValue155.z;
vec4 nativeValue156=-((r0).zzzz);r8.w=nativeValue156.w;
vec4 nativeValue157=((r2).xywx)*((r9).wwww);r2.xyz=nativeValue157.xyz;
vec4 nativeValue158=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.w=nativeValue158.w;
vec4 nativeValue159=((r2).xyzw)+((r8).xyzw);r2.xyzw=nativeValue159.xyzw;
vec4 nativeValue160=((r2).yyzx)*((r9).zzxy);r5.yzw=nativeValue160.yzw;
vec4 nativeValue161=fma((r9).yyzx,(r2).zzxy,-((r5).yyzw));r5.yzw=nativeValue161.yzw;
vec4 nativeValue162=fma((r9).wwww,(r2).xyzx,(r5).yzwy);r2.xyz=nativeValue162.xyz;
vec4 nativeValue163=fma((r2).wwww,(r9).xyzx,(r2).xyzx);r2.xyz=nativeValue163.xyz;
vec4 nativeValue164=((r7).zzxy)*(-((C_cb9[int(floatBitsToInt(r0).y)+32]).yyzx));r5.yzw=nativeValue164.yzw;
vec4 nativeValue165=fma((r7).yzxy,-((C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz),-((r5).yzwy));r8.xyz=nativeValue165.xyz;
vec4 nativeValue166=vec4(dot(((r7).xyzx).xyz,(-((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx)).xyz));r0.z=nativeValue166.z;
vec4 nativeValue167=-((r0).zzzz);r8.w=nativeValue167.w;
vec4 nativeValue168=((r7).xyzx)*((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww);r9.xyz=nativeValue168.xyz;
vec4 nativeValue169=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r9.w=nativeValue169.w;
vec4 nativeValue170=((r8).xyzw)+((r9).xyzw);r8.xyzw=nativeValue170.xyzw;
vec4 nativeValue171=((r8).yyzx)*((C_cb9[int(floatBitsToInt(r0).y)+32]).zzxy);r5.yzw=nativeValue171.yzw;
vec4 nativeValue172=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).yyzx,(r8).zzxy,-((r5).yyzw));r5.yzw=nativeValue172.yzw;
vec4 nativeValue173=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r8).xxyz,(r5).yyzw);r5.yzw=nativeValue173.yzw;
vec4 nativeValue174=fma((r8).wwww,(C_cb9[int(floatBitsToInt(r0).y)+32]).xxyz,(r5).yyzw);r5.yzw=nativeValue174.yzw;
vec4 nativeValue175=((r5).yyzw)+((C_cb9[int(floatBitsToInt(r0).y)+0]).xxyz);r0.yzw=nativeValue175.yzw;
vec4 nativeValue176=((r0).yyzw)+(-((C_cb12[7]).xxyz));r0.yzw=nativeValue176.yzw;
vec4 nativeValue177=vec4(dot(((r0).yzwy).xyz,((r0).yzwy).xyz));r0.y=nativeValue177.y;
vec4 nativeValue178=sqrt((r0).yyyy);r6.y=nativeValue178.y;
vec4 nativeValue179=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000006u,0x00000006u,0x00000006u,0x00000006u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).xxxx));r0.x=nativeValue179.x;
vec4 nativeValue180=uintBitsToFloat(uvec4(0x47c35000u,0x47c35000u,0x47c35000u,0x47c35000u));r2.w=nativeValue180.w;
uint nativeUavAddress181=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress181<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress181]=(r2).xyzw;
vec4 nativeValue182=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r2.xyzw=nativeValue182.xyzw;
vec4 nativeValue183=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r7.w=nativeValue183.w;
uint nativeUavAddress184=(floatBitsToUint((r2).xxxx)).x;
if(nativeUavAddress184<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress184]=(r7).xyzw;
vec4 nativeValue185=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r6.xz=nativeValue185.xz;
uint nativeUavAddress186=(floatBitsToUint((r2).yyyy)).x;
if(nativeUavAddress186<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress186]=(r6).xyzw;
vec4 nativeValue187=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.x=nativeValue187.x;
uint nativeUavAddress188=(floatBitsToUint((r2).zzzz)).x;
if(nativeUavAddress188<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress188]=(r1).xyzw;
vec4 nativeValue189=(r5).xxxx;r3.x=nativeValue189.x;
uint nativeUavAddress190=(floatBitsToUint((r2).wwww)).x;
if(nativeUavAddress190<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress190]=(r3).xyzw;
vec4 nativeValue191=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000005u,0x00000005u,0x00000005u,0x00000005u)))));r0.y=nativeValue191.y;
vec4 nativeValue192=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r4.yzw=nativeValue192.yzw;
uint nativeUavAddress193=(floatBitsToUint((r0).yyyy)).x;
if(nativeUavAddress193<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress193]=(r4).xyzw;
}
return;
}

void main(){d2SourceCompute();}
