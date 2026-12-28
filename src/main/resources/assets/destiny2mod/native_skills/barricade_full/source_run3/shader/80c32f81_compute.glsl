#version 430
layout(local_size_x=64,local_size_y=1,local_size_z=1)in;
uniform vec4 C_cb0[92];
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
vec4 nativeValue10=((r0).zzzz)+((C_cb0[19]).xxxx);r1.w=nativeValue10.w;
vec4 nativeValue11=((r1).wwww)+((C_cb0[21]).xxxx);r0.z=nativeValue11.z;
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
vec4 nativeValue30=((r2).zzzz)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r3.x=nativeValue30.x;
vec4 nativeValue31=((r2).xxxy)*(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x2f800000u,0x2f800000u)));r4.zw=nativeValue31.zw;
vec4 nativeValue32=fma((r2).xxxx,uintBitsToFloat(uvec4(0xaee5106fu,0xaf96f4e0u,0xafd01a72u,0x00000000u)),uintBitsToFloat(uvec4(0x3f800000u,0x3fa23455u,0x3fd01a72u,0x00000000u)));r5.xyz=nativeValue32.xyz;
vec4 nativeValue33=uintBitsToFloat(uvec4(greaterThanEqual((r2).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x4ebaeba2u,0x4f4d9ce0u,0x4f800000u))))*0xffffffffu);r6.xyzw=nativeValue33.xyzw;
vec4 nativeValue34=uintBitsToFloat((floatBitsToUint((r6).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r6.xyzw=nativeValue34.xyzw;
vec4 nativeValue35=((r6).yzwy)+((r6).xyzx);r6.xyz=nativeValue35.xyz;
vec4 nativeValue36=((r6).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r6.xyz=nativeValue36.xyz;
vec4 nativeValue37=((r6).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r6.xyz=nativeValue37.xyz;
vec4 nativeValue38=fract((r6).xyzx);r6.xyz=nativeValue38.xyz;
vec4 nativeValue39=((r5).xyzx)*((r6).xyzx);r5.xyz=nativeValue39.xyz;
vec4 nativeValue40=((r5).xxxy)+((r5).xxxy);r2.zw=nativeValue40.zw;
vec4 nativeValue41=((r2).wwww)+((r2).zzzz);r2.z=nativeValue41.z;
vec4 nativeValue42=fma((r5).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r2).zzzz);r2.z=nativeValue42.z;
vec4 nativeValue43=sourceMin((r2).zzzz,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r2.z=nativeValue43.z;
vec4 nativeValue44=fma((r2).zzzz,uintBitsToFloat(uvec4(0x40a00000u,0x40a00000u,0x40a00000u,0x40a00000u)),uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)));r2.z=nativeValue44.z;
vec4 nativeValue45=((r0).wwww)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r4.y=nativeValue45.y;
vec4 nativeValue46=fma((r0).wwww,uintBitsToFloat(uvec4(0x2fe00000u,0xb0000000u,0x00000000u,0x2f800000u)),uintBitsToFloat(uvec4(0x3e800000u,0x3f800000u,0x00000000u,0x00000000u)));r5.xyzw=nativeValue46.xyzw;
vec4 nativeValue47=((r2).zzzz)*((r5).xxxx);r2.z=nativeValue47.z;
vec4 nativeValue48=fma((r2).xxxx,uintBitsToFloat(uvec4(0xaefcf69du,0x30067d2cu,0xaec82e23u,0x3017e42eu)),uintBitsToFloat(uvec4(0xbe923dd5u,0xc09da210u,0x3f800000u,0x3ee71690u)));r6.xyzw=nativeValue48.xyzw;
vec4 nativeValue49=fma((r6).xyxx,(r4).zzzz,(r6).zwzz);r6.xy=nativeValue49.xy;
vec4 nativeValue50=uintBitsToFloat(uvec4(greaterThanEqual((r2).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x4f155550u,0x4f800000u,0x00000000u))))*0xffffffffu);r7.xyz=nativeValue50.xyz;
vec4 nativeValue51=uintBitsToFloat((floatBitsToUint((r7).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r7.xyz=nativeValue51.xyz;
vec4 nativeValue52=((r7).yyyz)+((r7).xxxy);r6.zw=nativeValue52.zw;
vec4 nativeValue53=((r6).zzzw)+(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x358637bdu,0x358637bdu)));r6.zw=nativeValue53.zw;
vec4 nativeValue54=((r6).zzzw)*(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f000000u,0x3f000000u)));r6.zw=nativeValue54.zw;
vec4 nativeValue55=fract((r6).zzzw);r6.zw=nativeValue55.zw;
vec4 nativeValue56=((r6).xyxx)*((r6).zwzz);r6.xy=nativeValue56.xy;
vec4 nativeValue57=((r6).xyxx)+((r6).xyxx);r6.xy=nativeValue57.xy;
vec4 nativeValue58=sourceSat(((r6).yyyy)+((r6).xxxx));r2.w=nativeValue58.w;
vec4 nativeValue59=fma((r2).wwww,uintBitsToFloat(uvec4(0xc2aa0000u,0xc2aa0000u,0xc2aa0000u,0xc2aa0000u)),uintBitsToFloat(uvec4(0x42b40000u,0x42b40000u,0x42b40000u,0x42b40000u)));r2.w=nativeValue59.w;
vec4 nativeValue60=((r2).wwww)*(uintBitsToFloat(uvec4(0x3c8ef998u,0x3c8ef998u,0x3c8ef998u,0x3c8ef998u)));r2.w=nativeValue60.w;
vec4 nativeValue61=fma((r2).xxxx,uintBitsToFloat(uvec4(0xaeb0995bu,0xaf9d1748u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x3f127b3eu,0x3f800000u,0x00000000u,0x00000000u)));r6.xy=nativeValue61.xy;
vec4 nativeValue62=sourceSat(fma((r6).xxxx,(r4).zzzz,(r6).yyyy));r2.x=nativeValue62.x;
vec4 nativeValue63=(-((r2).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r2.x=nativeValue63.x;
vec4 nativeValue64=fma((r2).yyyy,uintBitsToFloat(uvec4(0x2ecccccdu,0x30b15f16u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0xc0915f16u,0x00000000u,0x00000000u)));r6.xy=nativeValue64.xy;
vec4 nativeValue65=uintBitsToFloat(uvec4(greaterThanEqual((r2).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x4f62221du,0x4f800000u,0x00000000u))))*0xffffffffu);r7.xyz=nativeValue65.xyz;
vec4 nativeValue66=uintBitsToFloat((floatBitsToUint((r7).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r7.xyz=nativeValue66.xyz;
vec4 nativeValue67=((r7).yyyz)+((r7).xxxy);r6.zw=nativeValue67.zw;
vec4 nativeValue68=((r6).zzzw)+(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x358637bdu,0x358637bdu)));r6.zw=nativeValue68.zw;
vec4 nativeValue69=((r6).zzzw)*(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f000000u,0x3f000000u)));r6.zw=nativeValue69.zw;
vec4 nativeValue70=fract((r6).zzzw);r6.zw=nativeValue70.zw;
vec4 nativeValue71=((r6).xyxx)*((r6).zwzz);r6.xy=nativeValue71.xy;
vec4 nativeValue72=((r6).xyxx)*(uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x00000000u,0x00000000u)));r6.xy=nativeValue72.xy;
vec4 nativeValue73=((r6).yyyy)+((r6).xxxx);r2.y=nativeValue73.y;
vec4 nativeValue74=sourceSat(((r2).yyyy)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu))));r2.y=nativeValue74.y;
vec4 nativeValue75=((r2).yyyy)+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r4.x=nativeValue75.x;
vec4 nativeValue76=(uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)))+((C_cb10[0]).xxxx);r2.y=nativeValue76.y;
vec4 nativeValue77=intBitsToFloat(sourceFtoi((r2).yyyy));r2.y=nativeValue77.y;
vec4 nativeValue78=((r5).wyzw)*(-((C_cb9[int(floatBitsToInt(r2).y)+32]).yzxy));r6.xyz=nativeValue78.xyz;
vec4 nativeValue79=fma((r5).zwyz,-((C_cb9[int(floatBitsToInt(r2).y)+32]).zxyz),-((r6).xyzx));r6.xyz=nativeValue79.xyz;
vec4 nativeValue80=vec4(dot(((r5).ywyy).xy,(-((C_cb9[int(floatBitsToInt(r2).y)+32]).xzxx)).xy));r5.x=nativeValue80.x;
vec4 nativeValue81=-((r5).xxxx);r6.w=nativeValue81.w;
vec4 nativeValue82=((r5).yzwy)*((C_cb9[int(floatBitsToInt(r2).y)+32]).wwww);r5.xyz=nativeValue82.xyz;
vec4 nativeValue83=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r5.w=nativeValue83.w;
vec4 nativeValue84=((r5).xyzw)+((r6).xyzw);r5.xyzw=nativeValue84.xyzw;
vec4 nativeValue85=((r5).yzxy)*((C_cb9[int(floatBitsToInt(r2).y)+32]).zxyz);r6.xyz=nativeValue85.xyz;
vec4 nativeValue86=fma((C_cb9[int(floatBitsToInt(r2).y)+32]).yzxy,(r5).zxyz,-((r6).xyzx));r6.xyz=nativeValue86.xyz;
vec4 nativeValue87=fma((C_cb9[int(floatBitsToInt(r2).y)+32]).wwww,(r5).xyzx,(r6).xyzx);r5.xyz=nativeValue87.xyz;
vec4 nativeValue88=fma((r5).wwww,(C_cb9[int(floatBitsToInt(r2).y)+32]).xyzx,(r5).xyzx);r5.xyz=nativeValue88.xyz;
vec4 nativeValue89=((r5).xyzx)+((C_cb9[int(floatBitsToInt(r2).y)+0]).xyzx);r5.xyz=nativeValue89.xyz;
vec4 nativeValue90=fma((r0).wwww,uintBitsToFloat(uvec4(0x2ed44ae8u,0x30466666u,0x2f09d8a5u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0xbf8ced91u,0x3eec4eb5u,0x00000000u)));r6.xyz=nativeValue90.xyz;
vec4 nativeValue91=uintBitsToFloat(uvec4(greaterThanEqual((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x4ed1eb85u,0x4f1c28f6u,0x4f800000u))))*0xffffffffu);r7.xyzw=nativeValue91.xyzw;
vec4 nativeValue92=uintBitsToFloat((floatBitsToUint((r7).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r7.xyzw=nativeValue92.xyzw;
vec4 nativeValue93=((r7).yzwy)+((r7).xyzx);r7.xyz=nativeValue93.xyz;
vec4 nativeValue94=((r7).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r7.xyz=nativeValue94.xyz;
vec4 nativeValue95=((r7).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r7.xyz=nativeValue95.xyz;
vec4 nativeValue96=fract((r7).xyzx);r7.xyz=nativeValue96.xyz;
vec4 nativeValue97=((r6).xyzx)*((r7).xyzx);r6.xyz=nativeValue97.xyz;
vec4 nativeValue98=((r6).xyxx)+((r6).xyxx);r6.xy=nativeValue98.xy;
vec4 nativeValue99=((r6).yyyy)+((r6).xxxx);r0.w=nativeValue99.w;
vec4 nativeValue100=sourceSat(fma((r6).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r0).wwww));r0.w=nativeValue100.w;
vec4 nativeValue101=fma((r0).wwww,uintBitsToFloat(uvec4(0x40800000u,0x40800000u,0x40800000u,0x40800000u)),uintBitsToFloat(uvec4(0xc0000000u,0xc0000000u,0xc0000000u,0xc0000000u)));r1.y=nativeValue101.y;
vec4 nativeValue102=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue102.z;
vec4 nativeValue103=vec4(floatBitsToUint((r0).zzzz));r0.z=nativeValue103.z;
vec4 nativeValue104=((r0).zzzz)*(uintBitsToFloat(uvec4(0x30c90fdbu,0x30c90fdbu,0x30c90fdbu,0x30c90fdbu)));r0.z=nativeValue104.z;
vec4 nativeAngle105=(r0).zzzz;
vec4 nativeValue105=sin(nativeAngle105);r6.x=nativeValue105.x;
vec4 nativeValue106=cos(nativeAngle105);r7.x=nativeValue106.x;
vec4 nativeValue107=((r2).xxxx)*((r6).xxxx);r6.y=nativeValue107.y;
vec4 nativeValue108=((r2).xxxx)*((r7).xxxx);r6.z=nativeValue108.z;
vec4 nativeValue109=uintBitsToFloat(uvec4(0x3dcccccdu,0x00000000u,0x00000000u,0x00000000u));r6.xw=nativeValue109.xw;
vec4 nativeValue110=((r6).xyzx)*(uintBitsToFloat(uvec4(0x00000000u,0x40000000u,0x3f800000u,0x00000000u)));r6.xyz=nativeValue110.xyz;
vec4 nativeAngle111=(r2).wwww;
vec4 nativeValue111=sin(nativeAngle111);r2.x=nativeValue111.x;
vec4 nativeValue112=cos(nativeAngle111);r7.x=nativeValue112.x;
vec4 nativeValue113=vec4(dot(((r6).yzyy).xy,((r6).yzyy).xy));r0.z=nativeValue113.z;
vec4 nativeValue114=sqrt((r0).zzzz);r0.z=nativeValue114.z;
vec4 nativeValue115=sourceMax((r0).zzzz,uintBitsToFloat(uvec4(0x38d1b717u,0x38d1b717u,0x38d1b717u,0x38d1b717u)));r0.z=nativeValue115.z;
vec4 nativeValue116=((r6).yyyz)/((r0).zzzz);r0.zw=nativeValue116.zw;
vec4 nativeValue117=((r2).xxxx)*((r0).zzwz);r7.yz=nativeValue117.yz;
vec4 nativeValue118=((r2).zzzz)*((r7).xxyz);r2.xzw=nativeValue118.xzw;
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
vec4 nativeValue130=((C_cb9[int(floatBitsToInt(r2).y)+32]).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz));r8.xyz=nativeValue130.xyz;
vec4 nativeValue131=fma(-((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy),(C_cb9[int(floatBitsToInt(r2).y)+32]).zxyz,-((r8).xyzx));r8.xyz=nativeValue131.xyz;
vec4 nativeValue132=vec4(dot((-((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx)).xyz,((C_cb9[int(floatBitsToInt(r2).y)+32]).xyzx).xyz));r0.z=nativeValue132.z;
vec4 nativeValue133=-((r0).zzzz);r9.w=nativeValue133.w;
vec4 nativeValue134=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(C_cb9[int(floatBitsToInt(r2).y)+32]).xyzx,(r8).xyzx);r9.xyz=nativeValue134.xyz;
vec4 nativeValue135=(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x3f800000u)))*((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzw);r8.xyzw=nativeValue135.xyzw;
vec4 nativeValue136=fma((C_cb9[int(floatBitsToInt(r2).y)+32]).wwww,(r8).xyzw,(r9).xyzw);r8.xyzw=nativeValue136.xyzw;
vec4 nativeValue137=((r5).zxyz)*((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy);r9.xyz=nativeValue137.xyz;
vec4 nativeValue138=fma((r5).yzxy,(C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz,-((r9).xyzx));r9.xyz=nativeValue138.xyz;
vec4 nativeValue139=vec4(dot(((r5).xyzx).xyz,((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx).xyz));r0.z=nativeValue139.z;
vec4 nativeValue140=-((r0).zzzz);r9.w=nativeValue140.w;
vec4 nativeValue141=((r5).xyzx)*((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww);r5.xyz=nativeValue141.xyz;
vec4 nativeValue142=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r5.w=nativeValue142.w;
vec4 nativeValue143=((r5).xyzw)+((r9).xyzw);r5.xyzw=nativeValue143.xyzw;
vec4 nativeValue144=((r5).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz));r9.xyz=nativeValue144.xyz;
vec4 nativeValue145=fma(-((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy),(r5).zxyz,-((r9).xyzx));r9.xyz=nativeValue145.xyz;
vec4 nativeValue146=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r5).xyzx,(r9).xyzx);r5.xyz=nativeValue146.xyz;
vec4 nativeValue147=fma((r5).wwww,-((C_cb9[int(floatBitsToInt(r0).y)+32]).xxyz),(r5).xxyz);r0.yzw=nativeValue147.yzw;
vec4 nativeValue148=((r0).yyzw)+(-((r7).xxyz));r0.yzw=nativeValue148.yzw;
vec4 nativeValue149=((r6).zxyz)*(-((r8).yzxy));r5.xyz=nativeValue149.xyz;
vec4 nativeValue150=fma((r6).yzxy,-((r8).zxyz),-((r5).xyzx));r5.xyz=nativeValue150.xyz;
vec4 nativeValue151=vec4(dot(((r6).yzyy).xy,(-((r8).yzyy)).xy));r2.y=nativeValue151.y;
vec4 nativeValue152=-((r2).yyyy);r5.w=nativeValue152.w;
vec4 nativeValue153=fma((r8).wwww,(r6).wyzw,(r5).xyzw);r5.xyzw=nativeValue153.xyzw;
vec4 nativeValue154=((r5).yzxy)*((r8).zxyz);r6.xyz=nativeValue154.xyz;
vec4 nativeValue155=fma((r8).yzxy,(r5).zxyz,-((r6).xyzx));r6.xyz=nativeValue155.xyz;
vec4 nativeValue156=fma((r8).wwww,(r5).xyzx,(r6).xyzx);r5.xyz=nativeValue156.xyz;
vec4 nativeValue157=fma((r5).wwww,(r8).xyzx,(r5).xyzx);r5.xyz=nativeValue157.xyz;
vec4 nativeValue158=((r0).yzwy)+((r5).xyzx);r5.xyz=nativeValue158.xyz;
vec4 nativeValue159=((r2).wwxz)*(-((r8).yyzx));r0.yzw=nativeValue159.yzw;
vec4 nativeValue160=fma((r2).zwxz,-((r8).zxyz),-((r0).yzwy));r6.xyz=nativeValue160.xyz;
vec4 nativeValue161=vec4(dot(((r2).xzwx).xyz,(-((r8).xyzx)).xyz));r0.y=nativeValue161.y;
vec4 nativeValue162=-((r0).yyyy);r6.w=nativeValue162.w;
vec4 nativeValue163=((r2).xzwx)*((r8).wwww);r2.xyz=nativeValue163.xyz;
vec4 nativeValue164=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.w=nativeValue164.w;
vec4 nativeValue165=((r2).xyzw)+((r6).xyzw);r2.xyzw=nativeValue165.xyzw;
vec4 nativeValue166=((r2).yyzx)*((r8).zzxy);r0.yzw=nativeValue166.yzw;
vec4 nativeValue167=fma((r8).yyzx,(r2).zzxy,-((r0).yyzw));r0.yzw=nativeValue167.yzw;
vec4 nativeValue168=fma((r8).wwww,(r2).xxyz,(r0).yyzw);r0.yzw=nativeValue168.yzw;
vec4 nativeValue169=fma((r2).wwww,(r8).xyzx,(r0).yzwy);r2.xyz=nativeValue169.xyz;
vec4 nativeValue170=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000005u,0x00000005u,0x00000005u,0x00000005u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).xxxx));r0.x=nativeValue170.x;
vec4 nativeValue171=uintBitsToFloat(uvec4(0x47c35000u,0x47c35000u,0x47c35000u,0x47c35000u));r2.w=nativeValue171.w;
uint nativeUavAddress172=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress172<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress172]=(r2).xyzw;
vec4 nativeValue173=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r2.xyzw=nativeValue173.xyzw;
vec4 nativeValue174=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r5.w=nativeValue174.w;
uint nativeUavAddress175=(floatBitsToUint((r2).xxxx)).x;
if(nativeUavAddress175<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress175]=(r5).xyzw;
vec4 nativeValue176=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.xz=nativeValue176.xz;
uint nativeUavAddress177=(floatBitsToUint((r2).yyyy)).x;
if(nativeUavAddress177<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress177]=(r1).xyzw;
uint nativeUavAddress178=(floatBitsToUint((r2).zzzz)).x;
if(nativeUavAddress178<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress178]=(r4).xyzw;
vec4 nativeValue179=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r3.yzw=nativeValue179.yzw;
uint nativeUavAddress180=(floatBitsToUint((r2).wwww)).x;
if(nativeUavAddress180<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress180]=(r3).xyzw;
}
return;
}

void main(){d2SourceCompute();}
