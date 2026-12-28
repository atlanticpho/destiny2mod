#version 430
layout(local_size_x=64,local_size_y=1,local_size_z=1)in;
uniform vec4 C_cb0[153];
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
vec4 r0,r1,r2,r3,r4,r5,r6,r7,r8,r9;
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
vec4 nativeValue26=((r2).xxxx)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r2.y=nativeValue26.y;
vec4 nativeValue27=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue27.z;
vec4 nativeValue28=vec4(floatBitsToUint((r0).zzzz));r3.x=nativeValue28.x;
vec4 nativeValue29=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue29.z;
vec4 nativeValue30=vec4(floatBitsToUint((r0).zzzz));r3.y=nativeValue30.y;
vec4 nativeValue31=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue31.z;
vec4 nativeValue32=vec4(floatBitsToUint((r0).zzzz));r3.z=nativeValue32.z;
vec4 nativeValue33=((r0).wwww)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r2.x=nativeValue33.x;
vec4 nativeValue34=fma((r0).wwww,uintBitsToFloat(uvec4(0x2eede050u,0x2f967c8du,0x2fc50d7cu,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0xbe892210u,0xbf0a1af8u,0x00000000u)));r4.xyz=nativeValue34.xyz;
vec4 nativeValue35=uintBitsToFloat(uvec4(greaterThanEqual((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x4ec0da7fu,0x4f3f2592u,0x4f800000u))))*0xffffffffu);r5.xyzw=nativeValue35.xyzw;
vec4 nativeValue36=uintBitsToFloat((floatBitsToUint((r5).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r5.xyzw=nativeValue36.xyzw;
vec4 nativeValue37=((r5).yzwy)+((r5).xyzx);r5.xyz=nativeValue37.xyz;
vec4 nativeValue38=((r5).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r5.xyz=nativeValue38.xyz;
vec4 nativeValue39=((r5).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r5.xyz=nativeValue39.xyz;
vec4 nativeValue40=fract((r5).xyzx);r5.xyz=nativeValue40.xyz;
vec4 nativeValue41=((r4).xyzx)*((r5).xyzx);r4.xyz=nativeValue41.xyz;
vec4 nativeValue42=((r4).xyxx)+((r4).xyxx);r4.xy=nativeValue42.xy;
vec4 nativeValue43=((r4).yyyy)+((r4).xxxx);r0.w=nativeValue43.w;
vec4 nativeValue44=sourceSat(fma((r4).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r0).wwww));r0.w=nativeValue44.w;
vec4 nativeValue45=fma((r0).wwww,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)),uintBitsToFloat(uvec4(0xbe800000u,0xbe800000u,0xbe800000u,0xbe800000u)));r0.w=nativeValue45.w;
vec4 nativeValue46=((r3).xxxy)*(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x2f800000u,0x2f800000u)));r2.zw=nativeValue46.zw;
vec4 nativeValue47=fma((r3).yyyy,uintBitsToFloat(uvec4(0x2fb512bau,0x2f000000u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0x3f000000u,0x00000000u,0x00000000u)));r4.xy=nativeValue47.xy;
vec4 nativeValue48=uintBitsToFloat(uvec4(greaterThanEqual((r3).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x4f0bf25eu,0x4f800000u,0x00000000u))))*0xffffffffu);r5.xyz=nativeValue48.xyz;
vec4 nativeValue49=uintBitsToFloat((floatBitsToUint((r5).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r5.xyz=nativeValue49.xyz;
vec4 nativeValue50=((r5).yyyz)+((r5).xxxy);r3.yw=nativeValue50.yw;
vec4 nativeValue51=((r3).yyyw)+(uintBitsToFloat(uvec4(0x00000000u,0x358637bdu,0x00000000u,0x358637bdu)));r3.yw=nativeValue51.yw;
vec4 nativeValue52=((r3).yyyw)*(uintBitsToFloat(uvec4(0x00000000u,0x3f000000u,0x00000000u,0x3f000000u)));r3.yw=nativeValue52.yw;
vec4 nativeValue53=fract((r3).yyyw);r3.yw=nativeValue53.yw;
vec4 nativeValue54=((r4).xxxy)*((r3).yyyw);r3.yw=nativeValue54.yw;
vec4 nativeValue55=((r3).yyyw)*(uintBitsToFloat(uvec4(0x00000000u,0x40000000u,0x00000000u,0x40000000u)));r3.yw=nativeValue55.yw;
vec4 nativeValue56=((r3).wwww)+((r3).yyyy);r3.y=nativeValue56.y;
vec4 nativeValue57=((r3).yyyy)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu)));r3.y=nativeValue57.y;
vec4 nativeValue58=sourceMin((r3).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r3.y=nativeValue58.y;
vec4 nativeValue59=fma((r3).yyyy,uintBitsToFloat(uvec4(0x3dccccceu,0x3dccccceu,0x3dccccceu,0x3dccccceu)),uintBitsToFloat(uvec4(0x3e4ccccdu,0x3e4ccccdu,0x3e4ccccdu,0x3e4ccccdu)));r3.y=nativeValue59.y;
vec4 nativeValue60=fma((r3).xxxx,uintBitsToFloat(uvec4(0x2fa00000u,0x30f5c28fu,0x2ec91383u,0x00000000u)),uintBitsToFloat(uvec4(0x3e800000u,0x00000000u,0x3f1b763eu,0x00000000u)));r4.xyz=nativeValue60.xyz;
vec4 nativeValue61=uintBitsToFloat(uvec4(greaterThanEqual((r3).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x4daaaa7eu,0x4f800000u,0x00000000u))))*0xffffffffu);r5.xyz=nativeValue61.xyz;
vec4 nativeValue62=uintBitsToFloat((floatBitsToUint((r5).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r5.xyz=nativeValue62.xyz;
vec4 nativeValue63=((r5).yzyy)+((r5).xyxx);r5.xy=nativeValue63.xy;
vec4 nativeValue64=((r5).xyxx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x00000000u,0x00000000u)));r5.xy=nativeValue64.xy;
vec4 nativeValue65=((r5).xyxx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x00000000u,0x00000000u)));r5.xy=nativeValue65.xy;
vec4 nativeValue66=fract((r5).xyxx);r5.xy=nativeValue66.xy;
vec4 nativeValue67=((r4).yyzy)*((r5).xxyx);r4.yz=nativeValue67.yz;
vec4 nativeValue68=((r4).yyzy)*(uintBitsToFloat(uvec4(0x00000000u,0x40000000u,0x40000000u,0x00000000u)));r4.yz=nativeValue68.yz;
vec4 nativeValue69=((r4).zzzz)+((r4).yyyy);r3.w=nativeValue69.w;
vec4 nativeValue70=((r3).wwww)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu)));r3.w=nativeValue70.w;
vec4 nativeValue71=sourceMin((r3).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r3.w=nativeValue71.w;
vec4 nativeValue72=fma((r3).wwww,uintBitsToFloat(uvec4(0xc0400000u,0xc0400000u,0xc0400000u,0xc0400000u)),uintBitsToFloat(uvec4(0x40800000u,0x40800000u,0x40800000u,0x40800000u)));r1.w=nativeValue72.w;
vec4 nativeValue73=fma((r3).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x2f000000u)),uintBitsToFloat(uvec4(0x00000000u,0x3f800000u,0x3f800000u,0x3f800000u)));r4.yzw=nativeValue73.yzw;
vec4 nativeValue74=(uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)))+((C_cb10[0]).xxxx);r3.x=nativeValue74.x;
vec4 nativeValue75=intBitsToFloat(sourceFtoi((r3).xxxx));r3.x=nativeValue75.x;
vec4 nativeValue76=((r3).zzzz)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r5.x=nativeValue76.x;
vec4 nativeValue77=fma((r3).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x305def7cu,0x2eb6db73u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f249247u,0x00000000u)));r5.yz=nativeValue77.yz;
vec4 nativeValue78=uintBitsToFloat(uvec4(greaterThanEqual((r3).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x4e53a084u,0x4f800000u,0x00000000u))))*0xffffffffu);r6.xyz=nativeValue78.xyz;
vec4 nativeValue79=uintBitsToFloat((floatBitsToUint((r6).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r6.xyz=nativeValue79.xyz;
vec4 nativeValue80=((r6).yyyz)+((r6).xxxy);r3.zw=nativeValue80.zw;
vec4 nativeValue81=((r3).zzzw)+(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x358637bdu,0x358637bdu)));r3.zw=nativeValue81.zw;
vec4 nativeValue82=((r3).zzzw)*(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f000000u,0x3f000000u)));r3.zw=nativeValue82.zw;
vec4 nativeValue83=fract((r3).zzzw);r3.zw=nativeValue83.zw;
vec4 nativeValue84=((r5).yyyz)*((r3).zzzw);r3.zw=nativeValue84.zw;
vec4 nativeValue85=((r3).zzzw)*(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x40000000u,0x40000000u)));r3.zw=nativeValue85.zw;
vec4 nativeValue86=((r3).wwww)+((r3).zzzz);r3.z=nativeValue86.z;
vec4 nativeValue87=((r3).zzzz)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu)));r3.z=nativeValue87.z;
vec4 nativeValue88=sourceMin((r3).zzzz,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r3.z=nativeValue88.z;
vec4 nativeValue89=((r3).zzzz)*(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f000000u,0x00000000u)));r6.xyz=nativeValue89.xyz;
vec4 nativeValue90=((r6).yzyz)*(-((C_cb9[int(floatBitsToInt(r3).x)+32]).zxyz));r7.xyzw=nativeValue90.xyzw;
vec4 nativeValue91=fma(-((r6).zyyz),-((C_cb9[int(floatBitsToInt(r3).x)+32]).yzxy),(r7).xyzx);r8.xyz=nativeValue91.xyz;
vec4 nativeValue92=-((r7).wwww);r8.w=nativeValue92.w;
vec4 nativeValue93=((r6).xyzx)*((C_cb9[int(floatBitsToInt(r3).x)+32]).wwww);r6.xyz=nativeValue93.xyz;
vec4 nativeValue94=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r6.w=nativeValue94.w;
vec4 nativeValue95=((r6).xyzw)+((r8).xyzw);r6.xyzw=nativeValue95.xyzw;
vec4 nativeValue96=((r6).yzxy)*((C_cb9[int(floatBitsToInt(r3).x)+32]).zxyz);r7.xyz=nativeValue96.xyz;
vec4 nativeValue97=fma((C_cb9[int(floatBitsToInt(r3).x)+32]).yzxy,(r6).zxyz,-((r7).xyzx));r7.xyz=nativeValue97.xyz;
vec4 nativeValue98=fma((C_cb9[int(floatBitsToInt(r3).x)+32]).wwww,(r6).xyzx,(r7).xyzx);r6.xyz=nativeValue98.xyz;
vec4 nativeValue99=fma((r6).wwww,(C_cb9[int(floatBitsToInt(r3).x)+32]).xyzx,(r6).xyzx);r6.xyz=nativeValue99.xyz;
vec4 nativeValue100=((r6).xyzx)+((C_cb9[int(floatBitsToInt(r3).x)+0]).xyzx);r6.xyz=nativeValue100.xyz;
vec4 nativeValue101=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue101.z;
vec4 nativeValue102=vec4(floatBitsToUint((r0).zzzz));r3.z=nativeValue102.z;
vec4 nativeValue103=fma((r3).zzzz,uintBitsToFloat(uvec4(0x30000000u,0x30000000u,0x30000000u,0x30000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r7.x=nativeValue103.x;
vec4 nativeValue104=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue104.z;
vec4 nativeValue105=vec4(floatBitsToUint((r0).zzzz));r3.z=nativeValue105.z;
vec4 nativeValue106=fma((r3).zzzz,uintBitsToFloat(uvec4(0x30000000u,0x30000000u,0x30000000u,0x30000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r7.y=nativeValue106.y;
vec4 nativeValue107=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue107.z;
vec4 nativeValue108=vec4(floatBitsToUint((r0).zzzz));r0.z=nativeValue108.z;
vec4 nativeValue109=fma((r0).zzzz,uintBitsToFloat(uvec4(0x30000000u,0x30000000u,0x30000000u,0x30000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r7.z=nativeValue109.z;
vec4 nativeValue110=vec4(dot(((r7).xyzx).xyz,((r7).xyzx).xyz));r0.z=nativeValue110.z;
vec4 nativeValue111=inversesqrt((r0).zzzz);r0.z=nativeValue111.z;
vec4 nativeValue112=((r0).zzzz)*((r7).xyzx);r7.xyz=nativeValue112.xyz;
vec4 nativeValue113=((r3).yyyy)*((r7).xxyz);r3.yzw=nativeValue113.yzw;
vec4 nativeValue114=((r4).yyzw)*((r3).yyzw);r3.yzw=nativeValue114.yzw;
vec4 nativeValue115=vec4(dot(((r3).yzwy).xyz,((r3).yzwy).xyz));r0.z=nativeValue115.z;
vec4 nativeValue116=inversesqrt((r0).zzzz);r0.z=nativeValue116.z;
vec4 nativeValue117=((r0).zzzz)*((r3).yyzw);r4.yzw=nativeValue117.yzw;
vec4 nativeValue118=((r0).wwww)*((r4).yyzw);r4.yzw=nativeValue118.yzw;
vec4 nativeValue119=((C_cb9[int(floatBitsToInt(r0).y)+0]).zxyz)*((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy);r7.xyz=nativeValue119.xyz;
vec4 nativeValue120=fma((C_cb9[int(floatBitsToInt(r0).y)+0]).yzxy,(C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz,-((r7).xyzx));r7.xyz=nativeValue120.xyz;
vec4 nativeValue121=vec4(dot(((C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx).xyz,((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx).xyz));r0.z=nativeValue121.z;
vec4 nativeValue122=-((r0).zzzz);r7.w=nativeValue122.w;
vec4 nativeValue123=(C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx;r8.xyz=nativeValue123.xyz;
vec4 nativeValue124=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r8.w=nativeValue124.w;
vec4 nativeValue125=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r8).xyzw,(r7).xyzw);r7.xyzw=nativeValue125.xyzw;
vec4 nativeValue126=((r7).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz));r8.xyz=nativeValue126.xyz;
vec4 nativeValue127=fma(-((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy),(r7).zxyz,-((r8).xyzx));r8.xyz=nativeValue127.xyz;
vec4 nativeValue128=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r7).xyzx,(r8).xyzx);r7.xyz=nativeValue128.xyz;
vec4 nativeValue129=fma((r7).wwww,-((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx),(r7).xyzx);r7.xyz=nativeValue129.xyz;
vec4 nativeValue130=((C_cb9[int(floatBitsToInt(r3).x)+32]).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz));r8.xyz=nativeValue130.xyz;
vec4 nativeValue131=fma(-((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy),(C_cb9[int(floatBitsToInt(r3).x)+32]).zxyz,-((r8).xyzx));r8.xyz=nativeValue131.xyz;
vec4 nativeValue132=vec4(dot((-((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx)).xyz,((C_cb9[int(floatBitsToInt(r3).x)+32]).xyzx).xyz));r0.z=nativeValue132.z;
vec4 nativeValue133=-((r0).zzzz);r9.w=nativeValue133.w;
vec4 nativeValue134=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(C_cb9[int(floatBitsToInt(r3).x)+32]).xyzx,(r8).xyzx);r9.xyz=nativeValue134.xyz;
vec4 nativeValue135=(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x3f800000u)))*((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzw);r8.xyzw=nativeValue135.xyzw;
vec4 nativeValue136=fma((C_cb9[int(floatBitsToInt(r3).x)+32]).wwww,(r8).xyzw,(r9).xyzw);r8.xyzw=nativeValue136.xyzw;
vec4 nativeValue137=((r6).zxyz)*((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy);r9.xyz=nativeValue137.xyz;
vec4 nativeValue138=fma((r6).yzxy,(C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz,-((r9).xyzx));r9.xyz=nativeValue138.xyz;
vec4 nativeValue139=vec4(dot(((r6).xyzx).xyz,((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx).xyz));r0.z=nativeValue139.z;
vec4 nativeValue140=-((r0).zzzz);r9.w=nativeValue140.w;
vec4 nativeValue141=((r6).xyzx)*((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww);r6.xyz=nativeValue141.xyz;
vec4 nativeValue142=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r6.w=nativeValue142.w;
vec4 nativeValue143=((r6).xyzw)+((r9).xyzw);r6.xyzw=nativeValue143.xyzw;
vec4 nativeValue144=((r6).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz));r9.xyz=nativeValue144.xyz;
vec4 nativeValue145=fma(-((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy),(r6).zxyz,-((r9).xyzx));r9.xyz=nativeValue145.xyz;
vec4 nativeValue146=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r6).xyzx,(r9).xyzx);r6.xyz=nativeValue146.xyz;
vec4 nativeValue147=fma((r6).wwww,-((C_cb9[int(floatBitsToInt(r0).y)+32]).xxyz),(r6).xxyz);r0.yzw=nativeValue147.yzw;
vec4 nativeValue148=((r0).yyzw)+(-((r7).xxyz));r0.yzw=nativeValue148.yzw;
vec4 nativeValue149=((r3).wyzw)*(-((r8).yzxy));r6.xyz=nativeValue149.xyz;
vec4 nativeValue150=fma((r3).zwyz,-((r8).zxyz),-((r6).xyzx));r6.xyz=nativeValue150.xyz;
vec4 nativeValue151=vec4(dot(((r3).yzwy).xyz,(-((r8).xyzx)).xyz));r3.x=nativeValue151.x;
vec4 nativeValue152=-((r3).xxxx);r6.w=nativeValue152.w;
vec4 nativeValue153=((r3).yzwy)*((r8).wwww);r3.xyz=nativeValue153.xyz;
vec4 nativeValue154=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r3.w=nativeValue154.w;
vec4 nativeValue155=((r3).xyzw)+((r6).xyzw);r3.xyzw=nativeValue155.xyzw;
vec4 nativeValue156=((r3).yzxy)*((r8).zxyz);r6.xyz=nativeValue156.xyz;
vec4 nativeValue157=fma((r8).yzxy,(r3).zxyz,-((r6).xyzx));r6.xyz=nativeValue157.xyz;
vec4 nativeValue158=fma((r8).wwww,(r3).xyzx,(r6).xyzx);r3.xyz=nativeValue158.xyz;
vec4 nativeValue159=fma((r3).wwww,(r8).xyzx,(r3).xyzx);r3.xyz=nativeValue159.xyz;
vec4 nativeValue160=((r0).yzwy)+((r3).xyzx);r3.xyz=nativeValue160.xyz;
vec4 nativeValue161=((r4).wwyz)*(-((r8).yyzx));r0.yzw=nativeValue161.yzw;
vec4 nativeValue162=fma((r4).zwyz,-((r8).zxyz),-((r0).yzwy));r6.xyz=nativeValue162.xyz;
vec4 nativeValue163=vec4(dot(((r4).yzwy).xyz,(-((r8).xyzx)).xyz));r0.y=nativeValue163.y;
vec4 nativeValue164=-((r0).yyyy);r6.w=nativeValue164.w;
vec4 nativeValue165=((r4).yzwy)*((r8).wwww);r7.xyz=nativeValue165.xyz;
vec4 nativeValue166=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r7.w=nativeValue166.w;
vec4 nativeValue167=((r6).xyzw)+((r7).xyzw);r6.xyzw=nativeValue167.xyzw;
vec4 nativeValue168=((r6).yyzx)*((r8).zzxy);r0.yzw=nativeValue168.yzw;
vec4 nativeValue169=fma((r8).yyzx,(r6).zzxy,-((r0).yyzw));r0.yzw=nativeValue169.yzw;
vec4 nativeValue170=fma((r8).wwww,(r6).xxyz,(r0).yyzw);r0.yzw=nativeValue170.yzw;
vec4 nativeValue171=fma((r6).wwww,(r8).xxyz,(r0).yyzw);r0.yzw=nativeValue171.yzw;
vec4 nativeValue172=fma((C_cb0[152]).xyzx,(r4).xxxx,(r0).yzwy);r4.xyz=nativeValue172.xyz;
vec4 nativeValue173=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000005u,0x00000005u,0x00000005u,0x00000005u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).xxxx));r0.x=nativeValue173.x;
vec4 nativeValue174=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r4.w=nativeValue174.w;
uint nativeUavAddress175=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress175<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress175]=(r4).xyzw;
vec4 nativeValue176=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r4.xyzw=nativeValue176.xyzw;
vec4 nativeValue177=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r3.w=nativeValue177.w;
uint nativeUavAddress178=(floatBitsToUint((r4).xxxx)).x;
if(nativeUavAddress178<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress178]=(r3).xyzw;
vec4 nativeValue179=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.xz=nativeValue179.xz;
uint nativeUavAddress180=(floatBitsToUint((r4).yyyy)).x;
if(nativeUavAddress180<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress180]=(r1).xyzw;
uint nativeUavAddress181=(floatBitsToUint((r4).zzzz)).x;
if(nativeUavAddress181<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress181]=(r2).xyzw;
vec4 nativeValue182=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r5.w=nativeValue182.w;
uint nativeUavAddress183=(floatBitsToUint((r4).wwww)).x;
if(nativeUavAddress183<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress183]=(r5).xwww;
}
return;
}

void main(){d2SourceCompute();}
