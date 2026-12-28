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
vec4 r0,r1,r2,r3,r4,r5,r6,r7,r8,r9;
vec4 nativeValue0=(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)))+((C_cb0[89]).xxxx);r0.x=nativeValue0.x;
vec4 nativeValue1=uintBitsToFloat(sourceFtou((r0).xxxx));r0.x=nativeValue1.x;
vec4 nativeValue2=uintBitsToFloat(uvec4(lessThan(floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx),floatBitsToUint((r0).xxxx)))*0xffffffffu);r0.x=nativeValue2.x;
if(floatBitsToUint((r0).xxxx).x!=0u){
vec4 nativeValue3=uintBitsToFloat(sourceFtou((C_cb0[91]).xxxx));r0.x=nativeValue3.x;
vec4 nativeValue4=(uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)))+((C_cb10[0]).xxxx);r0.y=nativeValue4.y;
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
vec4 nativeValue15=((r1).yyyy)+((C_cb0[21]).xxxx);r0.w=nativeValue15.w;
vec4 nativeValue16=uintBitsToFloat(sourceFtou((r0).wwww));r0.w=nativeValue16.w;
vec4 nativeValue17=uintBitsToFloat((floatBitsToUint((r0).wwww))^(floatBitsToUint(uintBitsToFloat(uvec4(0x0000003du,0x0000003du,0x0000003du,0x0000003du)))));r2.x=nativeValue17.x;
vec4 nativeValue18=uintBitsToFloat((floatBitsToUint((r0).wwww))>>(floatBitsToUint(uintBitsToFloat(uvec4(0x00000010u,0x00000010u,0x00000010u,0x00000010u)))&uvec4(31u)));r0.w=nativeValue18.w;
vec4 nativeValue19=uintBitsToFloat((floatBitsToUint((r0).wwww))^(floatBitsToUint((r2).xxxx)));r0.w=nativeValue19.w;
vec4 nativeValue20=uintBitsToFloat(floatBitsToUint((r0).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x00000009u,0x00000009u,0x00000009u,0x00000009u))));r0.w=nativeValue20.w;
vec4 nativeValue21=uintBitsToFloat((floatBitsToUint((r0).wwww))>>(floatBitsToUint(uintBitsToFloat(uvec4(0x00000004u,0x00000004u,0x00000004u,0x00000004u)))&uvec4(31u)));r2.x=nativeValue21.x;
vec4 nativeValue22=uintBitsToFloat((floatBitsToUint((r0).wwww))^(floatBitsToUint((r2).xxxx)));r0.w=nativeValue22.w;
vec4 nativeValue23=uintBitsToFloat(floatBitsToUint((r0).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x27d4eb2du,0x27d4eb2du,0x27d4eb2du,0x27d4eb2du))));r0.w=nativeValue23.w;
vec4 nativeValue24=uintBitsToFloat((floatBitsToUint((r0).wwww))>>(floatBitsToUint(uintBitsToFloat(uvec4(0x0000000fu,0x0000000fu,0x0000000fu,0x0000000fu)))&uvec4(31u)));r2.x=nativeValue24.x;
vec4 nativeValue25=uintBitsToFloat((floatBitsToUint((r0).wwww))^(floatBitsToUint((r2).xxxx)));r0.w=nativeValue25.w;
vec4 nativeValue26=uintBitsToFloat(floatBitsToUint((r0).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.w=nativeValue26.w;
vec4 nativeValue27=vec4(floatBitsToUint((r0).wwww));r2.x=nativeValue27.x;
vec4 nativeValue28=uintBitsToFloat(floatBitsToUint((r0).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.w=nativeValue28.w;
vec4 nativeValue29=vec4(floatBitsToUint((r0).wwww));r2.y=nativeValue29.y;
vec4 nativeValue30=uintBitsToFloat(floatBitsToUint((r0).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.w=nativeValue30.w;
vec4 nativeValue31=vec4(floatBitsToUint((r0).wwww));r2.z=nativeValue31.z;
vec4 nativeValue32=uintBitsToFloat(floatBitsToUint((r0).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.w=nativeValue32.w;
vec4 nativeValue33=vec4(floatBitsToUint((r0).wwww));r2.w=nativeValue33.w;
vec4 nativeValue34=((r2).zzwz)*(uintBitsToFloat(uvec4(0x00000000u,0x2f800000u,0x2f800000u,0x00000000u)));r3.yz=nativeValue34.yz;
vec4 nativeValue35=uintBitsToFloat(floatBitsToUint((r0).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.w=nativeValue35.w;
vec4 nativeValue36=vec4(floatBitsToUint((r0).wwww));r2.w=nativeValue36.w;
vec4 nativeValue37=((r2).xxxx)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r1.w=nativeValue37.w;
vec4 nativeValue38=fma((r2).xxxx,uintBitsToFloat(uvec4(0x30400000u,0x2d0b4396u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0xc0000000u,0x3a83126fu,0x00000000u,0x00000000u)));r4.xy=nativeValue38.xy;
vec4 nativeValue39=((r2).yyyw)*(uintBitsToFloat(uvec4(0x2f800000u,0x00000000u,0x00000000u,0x2f800000u)));r3.xw=nativeValue39.xw;
vec4 nativeValue40=fma((r2).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x30000000u,0x00000000u,0xaf9782a1u)),uintBitsToFloat(uvec4(0x00000000u,0xc0400000u,0x00000000u,0x400bc151u)));r2.yw=nativeValue40.yw;
vec4 nativeValue41=((r3).xxxx)*((r3).xxxx);r4.z=nativeValue41.z;
vec4 nativeValue42=((r2).wwww)*((r4).zzzz);r2.w=nativeValue42.w;
vec4 nativeValue43=fma((r2).yyyy,(r4).zzzz,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r2.y=nativeValue43.y;
vec4 nativeValue44=sourceMax((r2).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r2.y=nativeValue44.y;
vec4 nativeValue45=(-((r4).xxxx))+(uintBitsToFloat(uvec4(0x41a00000u,0x41a00000u,0x41a00000u,0x41a00000u)));r4.z=nativeValue45.z;
vec4 nativeValue46=fma((r2).yyyy,(r4).zzzz,(r4).xxxx);r2.y=nativeValue46.y;
vec4 nativeValue47=sourceMin((r2).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r2.w=nativeValue47.w;
vec4 nativeValue48=fma((r2).wwww,uintBitsToFloat(uvec4(0x425c0000u,0x425c0000u,0x425c0000u,0x425c0000u)),uintBitsToFloat(uvec4(0x40a00000u,0x40a00000u,0x40a00000u,0x40a00000u)));r2.w=nativeValue48.w;
vec4 nativeValue49=fma((r2).zzzz,uintBitsToFloat(uvec4(0x2ecccccdu,0x00000000u,0x30b15f16u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0xc0915f16u,0x00000000u)));r4.xz=nativeValue49.xz;
vec4 nativeValue50=uintBitsToFloat(uvec4(greaterThanEqual((r2).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x4f62221du,0x4f800000u,0x00000000u))))*0xffffffffu);r5.xyz=nativeValue50.xyz;
vec4 nativeValue51=uintBitsToFloat((floatBitsToUint((r5).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r5.xyz=nativeValue51.xyz;
vec4 nativeValue52=((r5).yzyy)+((r5).xyxx);r5.xy=nativeValue52.xy;
vec4 nativeValue53=((r5).xyxx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x00000000u,0x00000000u)));r5.xy=nativeValue53.xy;
vec4 nativeValue54=((r5).xyxx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x00000000u,0x00000000u)));r5.xy=nativeValue54.xy;
vec4 nativeValue55=fract((r5).xyxx);r5.xy=nativeValue55.xy;
vec4 nativeValue56=((r4).xxzx)*((r5).xxyx);r4.xz=nativeValue56.xz;
vec4 nativeValue57=((r4).xxzx)*(uintBitsToFloat(uvec4(0x40000000u,0x00000000u,0x40000000u,0x00000000u)));r4.xz=nativeValue57.xz;
vec4 nativeValue58=((r4).zzzz)+((r4).xxxx);r2.z=nativeValue58.z;
vec4 nativeValue59=sourceSat(((r2).zzzz)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu))));r2.z=nativeValue59.z;
vec4 nativeValue60=fma((r2).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),uintBitsToFloat(uvec4(0x40800000u,0x40800000u,0x40800000u,0x40800000u)));r1.z=nativeValue60.z;
vec4 nativeValue61=fma((r2).xxxx,uintBitsToFloat(uvec4(0x2ea50657u,0x00000000u,0x3048420fu,0x2f129931u)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0xbf90e6c9u,0x3edacd9fu)));r4.xzw=nativeValue61.xzw;
vec4 nativeValue62=uintBitsToFloat(uvec4(greaterThanEqual((r2).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x4ece81aau,0x4f1c28f6u,0x4f800000u))))*0xffffffffu);r5.xyzw=nativeValue62.xyzw;
vec4 nativeValue63=uintBitsToFloat((floatBitsToUint((r5).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r5.xyzw=nativeValue63.xyzw;
vec4 nativeValue64=((r5).yzwy)+((r5).xyzx);r5.xyz=nativeValue64.xyz;
vec4 nativeValue65=((r5).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r5.xyz=nativeValue65.xyz;
vec4 nativeValue66=((r5).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r5.xyz=nativeValue66.xyz;
vec4 nativeValue67=fract((r5).xyzx);r5.xyz=nativeValue67.xyz;
vec4 nativeValue68=((r4).xxzw)*((r5).xxyz);r4.xzw=nativeValue68.xzw;
vec4 nativeValue69=((r4).xxzx)+((r4).xxzx);r2.xz=nativeValue69.xz;
vec4 nativeValue70=((r2).zzzz)+((r2).xxxx);r2.x=nativeValue70.x;
vec4 nativeValue71=sourceSat(fma((r4).wwww,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r2).xxxx));r2.x=nativeValue71.x;
vec4 nativeValue72=fma((r2).xxxx,uintBitsToFloat(uvec4(0x40c00000u,0x40c00000u,0x40c00000u,0x40c00000u)),uintBitsToFloat(uvec4(0xc0400000u,0xc0400000u,0xc0400000u,0xc0400000u)));r5.w=nativeValue72.w;
vec4 nativeValue73=uintBitsToFloat(floatBitsToUint((r0).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.w=nativeValue73.w;
vec4 nativeValue74=vec4(floatBitsToUint((r0).wwww));r2.x=nativeValue74.x;
vec4 nativeValue75=((r2).xxxw)*(uintBitsToFloat(uvec4(0x30c90fdbu,0x00000000u,0x00000000u,0x3c8ef998u)));r2.xw=nativeValue75.xw;
vec4 nativeAngle76=(r2).xxxx;
vec4 nativeValue76=sin(nativeAngle76);r2.x=nativeValue76.x;
vec4 nativeValue77=cos(nativeAngle76);r4.x=nativeValue77.x;
vec4 nativeValue78=((r4).yyyy)*((r2).xxxx);r6.y=nativeValue78.y;
vec4 nativeValue79=((r4).yyyy)*((r4).xxxx);r6.z=nativeValue79.z;
vec4 nativeValue80=uintBitsToFloat(floatBitsToUint((r0).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.w=nativeValue80.w;
vec4 nativeValue81=vec4(floatBitsToUint((r0).wwww));r2.x=nativeValue81.x;
vec4 nativeValue82=((r2).xxxx)*(uintBitsToFloat(uvec4(0x30c90fdbu,0x30c90fdbu,0x30c90fdbu,0x30c90fdbu)));r2.x=nativeValue82.x;
vec4 nativeValue83=uintBitsToFloat(floatBitsToUint((r0).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.w=nativeValue83.w;
vec4 nativeValue84=vec4(floatBitsToUint((r0).wwww));r0.w=nativeValue84.w;
vec4 nativeValue85=((r2).wwww)*((r0).wwww);r0.w=nativeValue85.w;
vec4 nativeValue86=((r0).wwww)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r0.w=nativeValue86.w;
vec4 nativeAngle87=(r0).wwww;
vec4 nativeValue87=sin(nativeAngle87);r4.x=nativeValue87.x;
vec4 nativeValue88=cos(nativeAngle87);r7.x=nativeValue88.x;
vec4 nativeAngle89=(r2).xxxx;
vec4 nativeValue89=sin(nativeAngle89);r2.x=nativeValue89.x;
vec4 nativeValue90=cos(nativeAngle89);r8.x=nativeValue90.x;
vec4 nativeValue91=((r4).xxxx)*((r2).xxxx);r7.y=nativeValue91.y;
vec4 nativeValue92=((r4).xxxx)*((r8).xxxx);r7.z=nativeValue92.z;
vec4 nativeValue93=((r2).yyyy)*((r7).xyzx);r2.xyz=nativeValue93.xyz;
vec4 nativeValue94=((C_cb9[int(floatBitsToInt(r0).z)+0]).zxyz)*((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy);r4.xyz=nativeValue94.xyz;
vec4 nativeValue95=fma((C_cb9[int(floatBitsToInt(r0).z)+0]).yzxy,(C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz,-((r4).xyzx));r4.xyz=nativeValue95.xyz;
vec4 nativeValue96=vec4(dot(((C_cb9[int(floatBitsToInt(r0).z)+0]).xyzx).xyz,((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx).xyz));r0.w=nativeValue96.w;
vec4 nativeValue97=-((r0).wwww);r4.w=nativeValue97.w;
vec4 nativeValue98=(C_cb9[int(floatBitsToInt(r0).z)+0]).xyzx;r7.xyz=nativeValue98.xyz;
vec4 nativeValue99=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r7.w=nativeValue99.w;
vec4 nativeValue100=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r7).xyzw,(r4).xyzw);r4.xyzw=nativeValue100.xyzw;
vec4 nativeValue101=((r4).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz));r7.xyz=nativeValue101.xyz;
vec4 nativeValue102=fma(-((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy),(r4).zxyz,-((r7).xyzx));r7.xyz=nativeValue102.xyz;
vec4 nativeValue103=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r4).xyzx,(r7).xyzx);r4.xyz=nativeValue103.xyz;
vec4 nativeValue104=fma((r4).wwww,-((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx),(r4).xyzx);r4.xyz=nativeValue104.xyz;
vec4 nativeValue105=((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz));r7.xyz=nativeValue105.xyz;
vec4 nativeValue106=fma(-((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy),(C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz,-((r7).xyzx));r7.xyz=nativeValue106.xyz;
vec4 nativeValue107=vec4(dot((-((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx)).xyz,((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx).xyz));r0.w=nativeValue107.w;
vec4 nativeValue108=-((r0).wwww);r8.w=nativeValue108.w;
vec4 nativeValue109=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx,(r7).xyzx);r8.xyz=nativeValue109.xyz;
vec4 nativeValue110=(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x3f800000u)))*((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzw);r7.xyzw=nativeValue110.xyzw;
vec4 nativeValue111=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r7).xyzw,(r8).xyzw);r7.xyzw=nativeValue111.xyzw;
vec4 nativeValue112=((C_cb9[int(floatBitsToInt(r0).y)+0]).zxyz)*((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy);r8.xyz=nativeValue112.xyz;
vec4 nativeValue113=fma((C_cb9[int(floatBitsToInt(r0).y)+0]).yzxy,(C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz,-((r8).xyzx));r8.xyz=nativeValue113.xyz;
vec4 nativeValue114=vec4(dot(((C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx).xyz,((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx).xyz));r0.w=nativeValue114.w;
vec4 nativeValue115=-((r0).wwww);r8.w=nativeValue115.w;
vec4 nativeValue116=(C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx;r9.xyz=nativeValue116.xyz;
vec4 nativeValue117=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r9.w=nativeValue117.w;
vec4 nativeValue118=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r9).xyzw,(r8).xyzw);r8.xyzw=nativeValue118.xyzw;
vec4 nativeValue119=((r8).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz));r9.xyz=nativeValue119.xyz;
vec4 nativeValue120=fma(-((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy),(r8).zxyz,-((r9).xyzx));r9.xyz=nativeValue120.xyz;
vec4 nativeValue121=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r8).xyzx,(r9).xyzx);r8.xyz=nativeValue121.xyz;
vec4 nativeValue122=fma((r8).wwww,-((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx),(r8).xyzx);r8.xyz=nativeValue122.xyz;
vec4 nativeValue123=(-((r4).xyzx))+((r8).xyzx);r4.xyz=nativeValue123.xyz;
vec4 nativeValue124=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r6.xw=nativeValue124.xw;
vec4 nativeValue125=((r6).zwyz)*(-((r7).yzxy));r8.xyz=nativeValue125.xyz;
vec4 nativeValue126=fma((r6).yzwy,-((r7).zxyz),-((r8).xyzx));r8.xyz=nativeValue126.xyz;
vec4 nativeValue127=vec4(dot(((r6).yzyy).xy,(-((r7).yzyy)).xy));r0.y=nativeValue127.y;
vec4 nativeValue128=-((r0).yyyy);r8.w=nativeValue128.w;
vec4 nativeValue129=fma((r7).wwww,(r6).xyzw,(r8).xyzw);r6.xyzw=nativeValue129.xyzw;
vec4 nativeValue130=((r6).yzxy)*((r7).zxyz);r8.xyz=nativeValue130.xyz;
vec4 nativeValue131=fma((r7).yzxy,(r6).zxyz,-((r8).xyzx));r8.xyz=nativeValue131.xyz;
vec4 nativeValue132=fma((r7).wwww,(r6).xyzx,(r8).xyzx);r6.xyz=nativeValue132.xyz;
vec4 nativeValue133=fma((r6).wwww,(r7).xyzx,(r6).xyzx);r6.xyz=nativeValue133.xyz;
vec4 nativeValue134=((r4).xyzx)+((r6).xyzx);r4.xyz=nativeValue134.xyz;
vec4 nativeValue135=((r2).zxyz)*(-((r7).yzxy));r6.xyz=nativeValue135.xyz;
vec4 nativeValue136=fma((r2).yzxy,-((r7).zxyz),-((r6).xyzx));r6.xyz=nativeValue136.xyz;
vec4 nativeValue137=vec4(dot(((r2).xyzx).xyz,(-((r7).xyzx)).xyz));r0.y=nativeValue137.y;
vec4 nativeValue138=-((r0).yyyy);r6.w=nativeValue138.w;
vec4 nativeValue139=((r2).xyzx)*((r7).wwww);r2.xyz=nativeValue139.xyz;
vec4 nativeValue140=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.w=nativeValue140.w;
vec4 nativeValue141=((r2).xyzw)+((r6).xyzw);r2.xyzw=nativeValue141.xyzw;
vec4 nativeValue142=((r2).yzxy)*((r7).zxyz);r6.xyz=nativeValue142.xyz;
vec4 nativeValue143=fma((r7).yzxy,(r2).zxyz,-((r6).xyzx));r6.xyz=nativeValue143.xyz;
vec4 nativeValue144=fma((r7).wwww,(r2).xyzx,(r6).xyzx);r2.xyz=nativeValue144.xyz;
vec4 nativeValue145=fma((r2).wwww,(r7).xyzx,(r2).xyzx);r2.xyz=nativeValue145.xyz;
vec4 nativeValue146=((r4).zxyz)*(-((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy));r6.xyz=nativeValue146.xyz;
vec4 nativeValue147=fma((r4).yzxy,-((C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz),-((r6).xyzx));r6.xyz=nativeValue147.xyz;
vec4 nativeValue148=vec4(dot(((r4).xyzx).xyz,(-((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx)).xyz));r0.y=nativeValue148.y;
vec4 nativeValue149=-((r0).yyyy);r6.w=nativeValue149.w;
vec4 nativeValue150=((r4).xyzx)*((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww);r7.xyz=nativeValue150.xyz;
vec4 nativeValue151=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r7.w=nativeValue151.w;
vec4 nativeValue152=((r6).xyzw)+((r7).xyzw);r6.xyzw=nativeValue152.xyzw;
vec4 nativeValue153=((r6).yzxy)*((C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz);r7.xyz=nativeValue153.xyz;
vec4 nativeValue154=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy,(r6).zxyz,-((r7).xyzx));r7.xyz=nativeValue154.xyz;
vec4 nativeValue155=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r6).xyzx,(r7).xyzx);r6.xyz=nativeValue155.xyz;
vec4 nativeValue156=fma((r6).wwww,(C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx,(r6).xyzx);r6.xyz=nativeValue156.xyz;
vec4 nativeValue157=((r6).xxyz)+((C_cb9[int(floatBitsToInt(r0).z)+0]).xxyz);r0.yzw=nativeValue157.yzw;
vec4 nativeValue158=((r0).yyzw)+(-((C_cb12[7]).xxyz));r0.yzw=nativeValue158.yzw;
vec4 nativeValue159=vec4(dot(((r0).yzwy).xyz,((r0).yzwy).xyz));r0.y=nativeValue159.y;
vec4 nativeValue160=sqrt((r0).yyyy);r5.y=nativeValue160.y;
vec4 nativeValue161=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000005u,0x00000005u,0x00000005u,0x00000005u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).xxxx));r0.x=nativeValue161.x;
vec4 nativeValue162=uintBitsToFloat(uvec4(0x47c35000u,0x47c35000u,0x47c35000u,0x47c35000u));r2.w=nativeValue162.w;
uint nativeUavAddress163=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress163<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress163]=(r2).xyzw;
vec4 nativeValue164=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r2.xyzw=nativeValue164.xyzw;
vec4 nativeValue165=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r4.w=nativeValue165.w;
uint nativeUavAddress166=(floatBitsToUint((r2).xxxx)).x;
if(nativeUavAddress166<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress166]=(r4).xyzw;
vec4 nativeValue167=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r5.xz=nativeValue167.xz;
uint nativeUavAddress168=(floatBitsToUint((r2).yyyy)).x;
if(nativeUavAddress168<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress168]=(r5).xyzw;
vec4 nativeValue169=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.x=nativeValue169.x;
uint nativeUavAddress170=(floatBitsToUint((r2).zzzz)).x;
if(nativeUavAddress170<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress170]=(r1).xyzw;
uint nativeUavAddress171=(floatBitsToUint((r2).wwww)).x;
if(nativeUavAddress171<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress171]=(r3).xyzw;
}
return;
}

void main(){d2SourceCompute();}
