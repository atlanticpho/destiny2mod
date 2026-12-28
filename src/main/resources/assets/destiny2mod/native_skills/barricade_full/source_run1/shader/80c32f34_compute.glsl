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
vec4 r0,r1,r2,r3,r4,r5,r6,r7,r8;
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
vec4 nativeValue26=((r2).xxxx)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r2.x=nativeValue26.x;
vec4 nativeValue27=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue27.z;
vec4 nativeValue28=vec4(floatBitsToUint((r0).zzzz));r3.x=nativeValue28.x;
vec4 nativeValue29=((r3).xxxx)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r2.y=nativeValue29.y;
vec4 nativeValue30=fma((r3).xxxx,uintBitsToFloat(uvec4(0x00000000u,0xaee5106fu,0xaf96f4e0u,0xafd01a72u)),uintBitsToFloat(uvec4(0x00000000u,0x3f800000u,0x3fa23455u,0x3fd01a72u)));r3.yzw=nativeValue30.yzw;
vec4 nativeValue31=uintBitsToFloat(uvec4(greaterThanEqual((r3).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x4ebaeba2u,0x4f4d9ce0u,0x4f800000u))))*0xffffffffu);r4.xyzw=nativeValue31.xyzw;
vec4 nativeValue32=uintBitsToFloat((floatBitsToUint((r4).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r4.xyzw=nativeValue32.xyzw;
vec4 nativeValue33=((r4).yzwy)+((r4).xyzx);r4.xyz=nativeValue33.xyz;
vec4 nativeValue34=((r4).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r4.xyz=nativeValue34.xyz;
vec4 nativeValue35=((r4).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r4.xyz=nativeValue35.xyz;
vec4 nativeValue36=fract((r4).xyzx);r4.xyz=nativeValue36.xyz;
vec4 nativeValue37=((r3).yyzw)*((r4).xxyz);r3.yzw=nativeValue37.yzw;
vec4 nativeValue38=((r3).yyzy)+((r3).yyzy);r3.yz=nativeValue38.yz;
vec4 nativeValue39=((r3).zzzz)+((r3).yyyy);r3.y=nativeValue39.y;
vec4 nativeValue40=fma((r3).wwww,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r3).yyyy);r3.y=nativeValue40.y;
vec4 nativeValue41=sourceMin((r3).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r3.y=nativeValue41.y;
vec4 nativeValue42=fma((r3).yyyy,uintBitsToFloat(uvec4(0x40400000u,0x40400000u,0x40400000u,0x40400000u)),uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)));r3.y=nativeValue42.y;
vec4 nativeValue43=fma((r3).xxxx,uintBitsToFloat(uvec4(0xaefcf69du,0x30067d2cu,0xaec82e23u,0x3017e42eu)),uintBitsToFloat(uvec4(0xbe923dd5u,0xc09da210u,0x3f800000u,0x3ee71690u)));r4.xyzw=nativeValue43.xyzw;
vec4 nativeValue44=((r2).yyyy)*((r2).yyyy);r3.z=nativeValue44.z;
vec4 nativeValue45=fma((r4).xyxx,(r3).zzzz,(r4).zwzz);r4.xy=nativeValue45.xy;
vec4 nativeValue46=uintBitsToFloat(uvec4(greaterThanEqual((r3).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x4f155550u,0x4f800000u,0x00000000u))))*0xffffffffu);r5.xyz=nativeValue46.xyz;
vec4 nativeValue47=uintBitsToFloat((floatBitsToUint((r5).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r5.xyz=nativeValue47.xyz;
vec4 nativeValue48=((r5).yyyz)+((r5).xxxy);r4.zw=nativeValue48.zw;
vec4 nativeValue49=((r4).zzzw)+(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x358637bdu,0x358637bdu)));r4.zw=nativeValue49.zw;
vec4 nativeValue50=((r4).zzzw)*(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f000000u,0x3f000000u)));r4.zw=nativeValue50.zw;
vec4 nativeValue51=fract((r4).zzzw);r4.zw=nativeValue51.zw;
vec4 nativeValue52=((r4).xyxx)*((r4).zwzz);r4.xy=nativeValue52.xy;
vec4 nativeValue53=((r4).xyxx)+((r4).xyxx);r4.xy=nativeValue53.xy;
vec4 nativeValue54=sourceSat(((r4).yyyy)+((r4).xxxx));r3.w=nativeValue54.w;
vec4 nativeValue55=fma((r3).wwww,uintBitsToFloat(uvec4(0xc20c0000u,0xc20c0000u,0xc20c0000u,0xc20c0000u)),uintBitsToFloat(uvec4(0x42200000u,0x42200000u,0x42200000u,0x42200000u)));r3.w=nativeValue55.w;
vec4 nativeValue56=((r3).wwww)*(uintBitsToFloat(uvec4(0x3c8ef998u,0x3c8ef998u,0x3c8ef998u,0x3c8ef998u)));r3.w=nativeValue56.w;
vec4 nativeValue57=fma((r3).xxxx,uintBitsToFloat(uvec4(0x3000cbb8u,0xb02f9aaeu,0xb01d5554u,0xafd7ba56u)),uintBitsToFloat(uvec4(0x40175d79u,0x4069dc27u,0x3f800000u,0x3f466eb9u)));r4.xyzw=nativeValue57.xyzw;
vec4 nativeValue58=fma((r4).xyxx,(r3).zzzz,(r4).zwzz);r4.xy=nativeValue58.xy;
vec4 nativeValue59=uintBitsToFloat(uvec4(greaterThanEqual((r3).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x4eae147bu,0x4f800000u,0x00000000u))))*0xffffffffu);r5.xyz=nativeValue59.xyz;
vec4 nativeValue60=uintBitsToFloat((floatBitsToUint((r5).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r5.xyz=nativeValue60.xyz;
vec4 nativeValue61=((r5).yyyz)+((r5).xxxy);r4.zw=nativeValue61.zw;
vec4 nativeValue62=((r4).zzzw)+(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x358637bdu,0x358637bdu)));r4.zw=nativeValue62.zw;
vec4 nativeValue63=((r4).zzzw)*(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f000000u,0x3f000000u)));r4.zw=nativeValue63.zw;
vec4 nativeValue64=fract((r4).zzzw);r4.zw=nativeValue64.zw;
vec4 nativeValue65=((r4).xyxx)*((r4).zwzz);r4.xy=nativeValue65.xy;
vec4 nativeValue66=((r4).xyxx)+((r4).xyxx);r4.xy=nativeValue66.xy;
vec4 nativeValue67=sourceSat(((r4).yyyy)+((r4).xxxx));r4.x=nativeValue67.x;
vec4 nativeValue68=(-((r4).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r4.x=nativeValue68.x;
vec4 nativeValue69=((r0).wwww)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r1.w=nativeValue69.w;
vec4 nativeValue70=fma((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x2f06f21fu,0x3079e79fu,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0xc039e79fu,0x00000000u)));r4.yz=nativeValue70.yz;
vec4 nativeValue71=uintBitsToFloat(uvec4(greaterThanEqual((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x4f5c28f6u,0x4f800000u,0x00000000u))))*0xffffffffu);r5.xyz=nativeValue71.xyz;
vec4 nativeValue72=uintBitsToFloat((floatBitsToUint((r5).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r5.xyz=nativeValue72.xyz;
vec4 nativeValue73=((r5).yzyy)+((r5).xyxx);r5.xy=nativeValue73.xy;
vec4 nativeValue74=((r5).xyxx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x00000000u,0x00000000u)));r5.xy=nativeValue74.xy;
vec4 nativeValue75=((r5).xyxx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x00000000u,0x00000000u)));r5.xy=nativeValue75.xy;
vec4 nativeValue76=fract((r5).xyxx);r5.xy=nativeValue76.xy;
vec4 nativeValue77=((r4).yyzy)*((r5).xxyx);r4.yz=nativeValue77.yz;
vec4 nativeValue78=((r4).yyzy)*(uintBitsToFloat(uvec4(0x00000000u,0x40000000u,0x40000000u,0x00000000u)));r4.yz=nativeValue78.yz;
vec4 nativeValue79=((r4).zzzz)+((r4).yyyy);r0.w=nativeValue79.w;
vec4 nativeValue80=sourceSat(((r0).wwww)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu))));r0.w=nativeValue80.w;
vec4 nativeValue81=fma((r0).wwww,uintBitsToFloat(uvec4(0x3fd33333u,0x3fd33333u,0x3fd33333u,0x3fd33333u)),uintBitsToFloat(uvec4(0x3eb33333u,0x3eb33333u,0x3eb33333u,0x3eb33333u)));r1.z=nativeValue81.z;
vec4 nativeValue82=(uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)))+((C_cb10[0]).xxxx);r0.w=nativeValue82.w;
vec4 nativeValue83=intBitsToFloat(sourceFtoi((r0).wwww));r0.w=nativeValue83.w;
vec4 nativeValue84=fma((r3).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x2d40e6b0u,0xae3c14c6u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0xbf5d0939u,0x3f800000u,0x00000000u)));r4.yz=nativeValue84.yz;
vec4 nativeValue85=fma((r4).yyyy,(r3).zzzz,(r4).zzzz);r3.x=nativeValue85.x;
vec4 nativeValue86=sourceMax((r3).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r3.x=nativeValue86.x;
vec4 nativeValue87=fma((r3).xxxx,uintBitsToFloat(uvec4(0x00000000u,0xbf000000u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0xbf266666u)));r4.yzw=nativeValue87.yzw;
vec4 nativeValue88=((r4).yyzw)+((C_cb9[int(floatBitsToInt(r0).w)+0]).xxyz);r4.yzw=nativeValue88.yzw;
vec4 nativeValue89=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue89.z;
vec4 nativeValue90=vec4(floatBitsToUint((r0).zzzz));r0.z=nativeValue90.z;
vec4 nativeValue91=((r0).zzzz)*(uintBitsToFloat(uvec4(0x30c90fdbu,0x30c90fdbu,0x30c90fdbu,0x30c90fdbu)));r0.z=nativeValue91.z;
vec4 nativeAngle92=(r0).zzzz;
vec4 nativeValue92=sin(nativeAngle92);r3.x=nativeValue92.x;
vec4 nativeValue93=cos(nativeAngle92);r5.x=nativeValue93.x;
vec4 nativeValue94=((r4).xxxx)*((r3).xxxx);r6.y=nativeValue94.y;
vec4 nativeValue95=((r4).xxxx)*((r5).xxxx);r6.z=nativeValue95.z;
vec4 nativeValue96=uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u));r6.x=nativeValue96.x;
vec4 nativeValue97=((r6).xyzx)*(uintBitsToFloat(uvec4(0x00000000u,0x40000000u,0x3f800000u,0x00000000u)));r5.xyz=nativeValue97.xyz;
vec4 nativeAngle98=(r3).wwww;
vec4 nativeValue98=sin(nativeAngle98);r3.x=nativeValue98.x;
vec4 nativeValue99=cos(nativeAngle98);r6.x=nativeValue99.x;
vec4 nativeValue100=vec4(dot(((r5).yzyy).xy,((r5).yzyy).xy));r0.z=nativeValue100.z;
vec4 nativeValue101=sqrt((r0).zzzz);r0.z=nativeValue101.z;
vec4 nativeValue102=sourceMax((r0).zzzz,uintBitsToFloat(uvec4(0x38d1b717u,0x38d1b717u,0x38d1b717u,0x38d1b717u)));r0.z=nativeValue102.z;
vec4 nativeValue103=((r5).yyyz)/((r0).zzzz);r3.zw=nativeValue103.zw;
vec4 nativeValue104=((r3).xxxx)*((r3).zzwz);r6.yz=nativeValue104.yz;
vec4 nativeValue105=((r3).yyyy)*((r6).xyzx);r3.xyz=nativeValue105.xyz;
vec4 nativeValue106=((C_cb9[int(floatBitsToInt(r0).y)+0]).zxyz)*((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy);r6.xyz=nativeValue106.xyz;
vec4 nativeValue107=fma((C_cb9[int(floatBitsToInt(r0).y)+0]).yzxy,(C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz,-((r6).xyzx));r6.xyz=nativeValue107.xyz;
vec4 nativeValue108=vec4(dot(((C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx).xyz,((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx).xyz));r0.z=nativeValue108.z;
vec4 nativeValue109=-((r0).zzzz);r6.w=nativeValue109.w;
vec4 nativeValue110=(C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx;r7.xyz=nativeValue110.xyz;
vec4 nativeValue111=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r7.w=nativeValue111.w;
vec4 nativeValue112=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r7).xyzw,(r6).xyzw);r6.xyzw=nativeValue112.xyzw;
vec4 nativeValue113=((r6).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz));r7.xyz=nativeValue113.xyz;
vec4 nativeValue114=fma(-((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy),(r6).zxyz,-((r7).xyzx));r7.xyz=nativeValue114.xyz;
vec4 nativeValue115=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r6).xyzx,(r7).xyzx);r6.xyz=nativeValue115.xyz;
vec4 nativeValue116=fma((r6).wwww,-((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx),(r6).xyzx);r6.xyz=nativeValue116.xyz;
vec4 nativeValue117=((C_cb9[int(floatBitsToInt(r0).w)+32]).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz));r7.xyz=nativeValue117.xyz;
vec4 nativeValue118=fma(-((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy),(C_cb9[int(floatBitsToInt(r0).w)+32]).zxyz,-((r7).xyzx));r7.xyz=nativeValue118.xyz;
vec4 nativeValue119=vec4(dot((-((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx)).xyz,((C_cb9[int(floatBitsToInt(r0).w)+32]).xyzx).xyz));r0.z=nativeValue119.z;
vec4 nativeValue120=-((r0).zzzz);r8.w=nativeValue120.w;
vec4 nativeValue121=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(C_cb9[int(floatBitsToInt(r0).w)+32]).xyzx,(r7).xyzx);r8.xyz=nativeValue121.xyz;
vec4 nativeValue122=(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x3f800000u)))*((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzw);r7.xyzw=nativeValue122.xyzw;
vec4 nativeValue123=fma((C_cb9[int(floatBitsToInt(r0).w)+32]).wwww,(r7).xyzw,(r8).xyzw);r7.xyzw=nativeValue123.xyzw;
vec4 nativeValue124=((r4).wyzw)*((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy);r8.xyz=nativeValue124.xyz;
vec4 nativeValue125=fma((r4).zwyz,(C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz,-((r8).xyzx));r8.xyz=nativeValue125.xyz;
vec4 nativeValue126=vec4(dot(((r4).yzwy).xyz,((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx).xyz));r0.z=nativeValue126.z;
vec4 nativeValue127=-((r0).zzzz);r8.w=nativeValue127.w;
vec4 nativeValue128=((r4).yzwy)*((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww);r4.xyz=nativeValue128.xyz;
vec4 nativeValue129=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r4.w=nativeValue129.w;
vec4 nativeValue130=((r4).xyzw)+((r8).xyzw);r4.xyzw=nativeValue130.xyzw;
vec4 nativeValue131=((r4).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz));r8.xyz=nativeValue131.xyz;
vec4 nativeValue132=fma(-((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy),(r4).zxyz,-((r8).xyzx));r8.xyz=nativeValue132.xyz;
vec4 nativeValue133=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r4).xyzx,(r8).xyzx);r4.xyz=nativeValue133.xyz;
vec4 nativeValue134=fma((r4).wwww,-((C_cb9[int(floatBitsToInt(r0).y)+32]).xxyz),(r4).xxyz);r0.yzw=nativeValue134.yzw;
vec4 nativeValue135=((r0).yyzw)+(-((r6).xxyz));r0.yzw=nativeValue135.yzw;
vec4 nativeValue136=((r5).zxyz)*(-((r7).yzxy));r4.xyz=nativeValue136.xyz;
vec4 nativeValue137=fma((r5).yzxy,-((r7).zxyz),-((r4).xyzx));r4.xyz=nativeValue137.xyz;
vec4 nativeValue138=vec4(dot(((r5).yzyy).xy,(-((r7).yzyy)).xy));r3.w=nativeValue138.w;
vec4 nativeValue139=-((r3).wwww);r4.w=nativeValue139.w;
vec4 nativeValue140=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r5.w=nativeValue140.w;
vec4 nativeValue141=fma((r7).wwww,(r5).wyzw,(r4).xyzw);r4.xyzw=nativeValue141.xyzw;
vec4 nativeValue142=((r4).yzxy)*((r7).zxyz);r5.xyz=nativeValue142.xyz;
vec4 nativeValue143=fma((r7).yzxy,(r4).zxyz,-((r5).xyzx));r5.xyz=nativeValue143.xyz;
vec4 nativeValue144=fma((r7).wwww,(r4).xyzx,(r5).xyzx);r4.xyz=nativeValue144.xyz;
vec4 nativeValue145=fma((r4).wwww,(r7).xyzx,(r4).xyzx);r4.xyz=nativeValue145.xyz;
vec4 nativeValue146=((r0).yzwy)+((r4).xyzx);r4.xyz=nativeValue146.xyz;
vec4 nativeValue147=((r3).zzxy)*(-((r7).yyzx));r0.yzw=nativeValue147.yzw;
vec4 nativeValue148=fma((r3).yzxy,-((r7).zxyz),-((r0).yzwy));r5.xyz=nativeValue148.xyz;
vec4 nativeValue149=vec4(dot(((r3).xyzx).xyz,(-((r7).xyzx)).xyz));r0.y=nativeValue149.y;
vec4 nativeValue150=-((r0).yyyy);r5.w=nativeValue150.w;
vec4 nativeValue151=((r3).xyzx)*((r7).wwww);r3.xyz=nativeValue151.xyz;
vec4 nativeValue152=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r3.w=nativeValue152.w;
vec4 nativeValue153=((r3).xyzw)+((r5).xyzw);r3.xyzw=nativeValue153.xyzw;
vec4 nativeValue154=((r3).yyzx)*((r7).zzxy);r0.yzw=nativeValue154.yzw;
vec4 nativeValue155=fma((r7).yyzx,(r3).zzxy,-((r0).yyzw));r0.yzw=nativeValue155.yzw;
vec4 nativeValue156=fma((r7).wwww,(r3).xxyz,(r0).yyzw);r0.yzw=nativeValue156.yzw;
vec4 nativeValue157=fma((r3).wwww,(r7).xyzx,(r0).yzwy);r3.xyz=nativeValue157.xyz;
vec4 nativeValue158=uintBitsToFloat((floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx))<<(floatBitsToUint(uintBitsToFloat(uvec4(0x00000002u,0x00000002u,0x00000002u,0x00000002u)))&uvec4(31u)));r0.y=nativeValue158.y;
vec4 nativeValue159=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint((r0).xxxx)));r0.x=nativeValue159.x;
vec4 nativeValue160=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r3.w=nativeValue160.w;
uint nativeUavAddress161=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress161<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress161]=(r3).xyzw;
vec4 nativeValue162=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000001u,0x00000002u,0x00000003u)))));r0.yzw=nativeValue162.yzw;
vec4 nativeValue163=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r4.w=nativeValue163.w;
uint nativeUavAddress164=(floatBitsToUint((r0).yyyy)).x;
if(nativeUavAddress164<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress164]=(r4).xyzw;
vec4 nativeValue165=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.x=nativeValue165.x;
uint nativeUavAddress166=(floatBitsToUint((r0).zzzz)).x;
if(nativeUavAddress166<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress166]=(r1).xyzw;
vec4 nativeValue167=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.zw=nativeValue167.zw;
uint nativeUavAddress168=(floatBitsToUint((r0).wwww)).x;
if(nativeUavAddress168<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress168]=(r2).xyzw;
}
return;
}

void main(){d2SourceCompute();}
