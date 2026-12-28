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
vec4 r0,r1,r2,r3,r4,r5,r6,r7,r8,r9,r10;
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
vec4 nativeValue10=((r0).zzzz)+((C_cb0[19]).xxxx);r1.z=nativeValue10.z;
vec4 nativeValue11=((r1).zzzz)+((C_cb0[21]).xxxx);r0.z=nativeValue11.z;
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
vec4 nativeValue24=((r0).wwww)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r2.x=nativeValue24.x;
vec4 nativeValue25=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue25.z;
vec4 nativeValue26=vec4(floatBitsToUint((r0).zzzz));r0.w=nativeValue26.w;
vec4 nativeValue27=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue27.z;
vec4 nativeValue28=vec4(floatBitsToUint((r0).zzzz));r3.x=nativeValue28.x;
vec4 nativeValue29=((r3).xxxx)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r2.z=nativeValue29.z;
vec4 nativeValue30=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue30.z;
vec4 nativeValue31=vec4(floatBitsToUint((r0).zzzz));r3.x=nativeValue31.x;
vec4 nativeValue32=((r3).xxxx)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r2.w=nativeValue32.w;
vec4 nativeValue33=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue33.z;
vec4 nativeValue34=vec4(floatBitsToUint((r0).zzzz));r3.x=nativeValue34.x;
vec4 nativeValue35=((r3).xxxx)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r3.x=nativeValue35.x;
vec4 nativeValue36=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue36.z;
vec4 nativeValue37=vec4(floatBitsToUint((r0).zzzz));r4.x=nativeValue37.x;
vec4 nativeValue38=((r4).xxxx)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r3.y=nativeValue38.y;
vec4 nativeValue39=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue39.z;
vec4 nativeValue40=vec4(floatBitsToUint((r0).zzzz));r4.x=nativeValue40.x;
vec4 nativeValue41=((r4).xxxx)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r3.z=nativeValue41.z;
vec4 nativeValue42=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue42.z;
vec4 nativeValue43=vec4(floatBitsToUint((r0).zzzz));r4.x=nativeValue43.x;
vec4 nativeValue44=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue44.z;
vec4 nativeValue45=vec4(floatBitsToUint((r0).zzzz));r4.y=nativeValue45.y;
vec4 nativeValue46=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue46.z;
vec4 nativeValue47=vec4(floatBitsToUint((r0).zzzz));r4.z=nativeValue47.z;
vec4 nativeValue48=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue48.z;
vec4 nativeValue49=vec4(floatBitsToUint((r0).zzzz));r4.w=nativeValue49.w;
vec4 nativeValue50=((r4).yzwy)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x00000000u)));r5.xyz=nativeValue50.xyz;
vec4 nativeValue51=((r4).xxxx)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r3.w=nativeValue51.w;
vec4 nativeValue52=fma((r4).xxxx,uintBitsToFloat(uvec4(0x2e750f41u,0x3013332fu,0x30bb13b4u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0xbfcdbd16u,0xc09b13b4u,0x00000000u)));r6.xyz=nativeValue52.xyz;
vec4 nativeValue53=uintBitsToFloat(uvec4(greaterThanEqual((r4).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x4f47ae14u,0x4f69d031u,0x4f800000u))))*0xffffffffu);r7.xyzw=nativeValue53.xyzw;
vec4 nativeValue54=uintBitsToFloat((floatBitsToUint((r7).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r7.xyzw=nativeValue54.xyzw;
vec4 nativeValue55=((r7).yzwy)+((r7).xyzx);r7.xyz=nativeValue55.xyz;
vec4 nativeValue56=((r7).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r7.xyz=nativeValue56.xyz;
vec4 nativeValue57=((r7).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r7.xyz=nativeValue57.xyz;
vec4 nativeValue58=fract((r7).xyzx);r7.xyz=nativeValue58.xyz;
vec4 nativeValue59=((r6).xyzx)*((r7).xyzx);r6.xyz=nativeValue59.xyz;
vec4 nativeValue60=((r6).xyxx)+((r6).xyxx);r6.xy=nativeValue60.xy;
vec4 nativeValue61=((r6).yyyy)+((r6).xxxx);r4.w=nativeValue61.w;
vec4 nativeValue62=sourceSat(fma((r6).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r4).wwww));r4.w=nativeValue62.w;
vec4 nativeValue63=fma((r4).wwww,uintBitsToFloat(uvec4(0xc0400000u,0xc0400000u,0xc0400000u,0xc0400000u)),uintBitsToFloat(uvec4(0x40800000u,0x40800000u,0x40800000u,0x40800000u)));r4.w=nativeValue63.w;
vec4 nativeValue64=fma((r4).xxxx,uintBitsToFloat(uvec4(0xb2480000u,0xb2480000u,0xb2480000u,0xb2480000u)),uintBitsToFloat(uvec4(0x42700000u,0x42700000u,0x42700000u,0x42700000u)));r4.x=nativeValue64.x;
vec4 nativeValue65=((r4).xxxx)*(uintBitsToFloat(uvec4(0x3c8ef998u,0x3c8ef998u,0x3c8ef998u,0x3c8ef998u)));r4.x=nativeValue65.x;
vec4 nativeValue66=((r0).wwww)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r2.y=nativeValue66.y;
vec4 nativeValue67=fma((r0).wwww,uintBitsToFloat(uvec4(0x2f000000u,0x2f000000u,0x2f000000u,0x2f000000u)),uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r6.x=nativeValue67.x;
vec4 nativeValue68=fma((r4).yyyy,uintBitsToFloat(uvec4(0x00000000u,0xae19999au,0x2fba2e88u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0x3e800000u,0xbfba2e88u,0x00000000u)));r6.yz=nativeValue68.yz;
vec4 nativeValue69=((r6).yyyy)*((r6).xxxx);r4.y=nativeValue69.y;
vec4 nativeValue70=fma((r4).zzzz,uintBitsToFloat(uvec4(0x30000000u,0x30000000u,0x30000000u,0x30000000u)),uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)));r1.w=nativeValue70.w;
vec4 nativeValue71=(uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)))+((C_cb10[0]).xxxx);r4.z=nativeValue71.z;
vec4 nativeValue72=intBitsToFloat(sourceFtoi((r4).zzzz));r4.z=nativeValue72.z;
vec4 nativeValue73=((r5).xxxx)*((r5).xxxx);r6.x=nativeValue73.x;
vec4 nativeValue74=fma((r6).zzzz,(r6).xxxx,(r5).xxxx);r6.x=nativeValue74.x;
vec4 nativeValue75=sourceMax((r6).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r6.x=nativeValue75.x;
vec4 nativeValue76=fma((r6).xxxx,uintBitsToFloat(uvec4(0x3fc00000u,0x00000000u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0xbf800000u,0x00000000u,0x00000000u,0x00000000u)));r6.xyz=nativeValue76.xyz;
vec4 nativeValue77=((r6).zzxx)*(-((C_cb9[int(floatBitsToInt(r4).z)+32]).zxyx));r7.xyzw=nativeValue77.xyzw;
vec4 nativeValue78=fma(-((r6).zxzz),-((C_cb9[int(floatBitsToInt(r4).z)+32]).yzxy),(r7).xyzx);r8.xyz=nativeValue78.xyz;
vec4 nativeValue79=-((r7).wwww);r8.w=nativeValue79.w;
vec4 nativeValue80=((r6).xyzx)*((C_cb9[int(floatBitsToInt(r4).z)+32]).wwww);r6.xyz=nativeValue80.xyz;
vec4 nativeValue81=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r6.w=nativeValue81.w;
vec4 nativeValue82=((r6).xyzw)+((r8).xyzw);r6.xyzw=nativeValue82.xyzw;
vec4 nativeValue83=((r6).yzxy)*((C_cb9[int(floatBitsToInt(r4).z)+32]).zxyz);r7.xyz=nativeValue83.xyz;
vec4 nativeValue84=fma((C_cb9[int(floatBitsToInt(r4).z)+32]).yzxy,(r6).zxyz,-((r7).xyzx));r7.xyz=nativeValue84.xyz;
vec4 nativeValue85=fma((C_cb9[int(floatBitsToInt(r4).z)+32]).wwww,(r6).xyzx,(r7).xyzx);r6.xyz=nativeValue85.xyz;
vec4 nativeValue86=fma((r6).wwww,(C_cb9[int(floatBitsToInt(r4).z)+32]).xyzx,(r6).xyzx);r6.xyz=nativeValue86.xyz;
vec4 nativeValue87=((r6).xyzx)+((C_cb9[int(floatBitsToInt(r4).z)+0]).xyzx);r6.xyz=nativeValue87.xyz;
vec4 nativeValue88=fma((r0).wwww,uintBitsToFloat(uvec4(0x2ea50657u,0x3048420fu,0x2f129931u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0xbf90e6c9u,0x3edacd9fu,0x00000000u)));r7.xyz=nativeValue88.xyz;
vec4 nativeValue89=uintBitsToFloat(uvec4(greaterThanEqual((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x4ece81aau,0x4f1c28f6u,0x4f800000u))))*0xffffffffu);r8.xyzw=nativeValue89.xyzw;
vec4 nativeValue90=uintBitsToFloat((floatBitsToUint((r8).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r8.xyzw=nativeValue90.xyzw;
vec4 nativeValue91=((r8).yzwy)+((r8).xyzx);r8.xyz=nativeValue91.xyz;
vec4 nativeValue92=((r8).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r8.xyz=nativeValue92.xyz;
vec4 nativeValue93=((r8).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r8.xyz=nativeValue93.xyz;
vec4 nativeValue94=fract((r8).xyzx);r8.xyz=nativeValue94.xyz;
vec4 nativeValue95=((r7).xyzx)*((r8).xyzx);r7.xyz=nativeValue95.xyz;
vec4 nativeValue96=((r7).xyxx)+((r7).xyxx);r7.xy=nativeValue96.xy;
vec4 nativeValue97=((r7).yyyy)+((r7).xxxx);r0.w=nativeValue97.w;
vec4 nativeValue98=sourceSat(fma((r7).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r0).wwww));r0.w=nativeValue98.w;
vec4 nativeValue99=fma((r0).wwww,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r1.x=nativeValue99.x;
vec4 nativeValue100=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue100.z;
vec4 nativeValue101=vec4(floatBitsToUint((r0).zzzz));r0.z=nativeValue101.z;
vec4 nativeValue102=((r0).zzzz)*(uintBitsToFloat(uvec4(0x30c90fdbu,0x30c90fdbu,0x30c90fdbu,0x30c90fdbu)));r0.z=nativeValue102.z;
vec4 nativeAngle103=(r0).zzzz;
vec4 nativeValue103=sin(nativeAngle103);r7.x=nativeValue103.x;
vec4 nativeValue104=cos(nativeAngle103);r8.x=nativeValue104.x;
vec4 nativeValue105=((r4).yyyy)*((r7).xxxx);r7.y=nativeValue105.y;
vec4 nativeValue106=((r4).yyyy)*((r8).xxxx);r7.z=nativeValue106.z;
vec4 nativeAngle107=(r4).xxxx;
vec4 nativeValue107=sin(nativeAngle107);r4.x=nativeValue107.x;
vec4 nativeValue108=cos(nativeAngle107);r8.x=nativeValue108.x;
vec4 nativeValue109=vec4(dot(((r7).yzyy).xy,((r7).yzyy).xy));r0.z=nativeValue109.z;
vec4 nativeValue110=sqrt((r0).zzzz);r0.z=nativeValue110.z;
vec4 nativeValue111=sourceMax((r0).zzzz,uintBitsToFloat(uvec4(0x38d1b717u,0x38d1b717u,0x38d1b717u,0x38d1b717u)));r0.z=nativeValue111.z;
vec4 nativeValue112=((r7).yyyz)/((r0).zzzz);r0.zw=nativeValue112.zw;
vec4 nativeValue113=((r4).xxxx)*((r0).zzwz);r8.yz=nativeValue113.yz;
vec4 nativeValue114=((r4).wwww)*((r8).xyxz);r4.xyw=nativeValue114.xyw;
vec4 nativeValue115=((C_cb9[int(floatBitsToInt(r0).y)+0]).zxyz)*((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy);r8.xyz=nativeValue115.xyz;
vec4 nativeValue116=fma((C_cb9[int(floatBitsToInt(r0).y)+0]).yzxy,(C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz,-((r8).xyzx));r8.xyz=nativeValue116.xyz;
vec4 nativeValue117=vec4(dot(((C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx).xyz,((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx).xyz));r0.z=nativeValue117.z;
vec4 nativeValue118=-((r0).zzzz);r8.w=nativeValue118.w;
vec4 nativeValue119=(C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx;r9.xyz=nativeValue119.xyz;
vec4 nativeValue120=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r9.w=nativeValue120.w;
vec4 nativeValue121=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r9).xyzw,(r8).xyzw);r8.xyzw=nativeValue121.xyzw;
vec4 nativeValue122=((r8).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz));r9.xyz=nativeValue122.xyz;
vec4 nativeValue123=fma(-((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy),(r8).zxyz,-((r9).xyzx));r9.xyz=nativeValue123.xyz;
vec4 nativeValue124=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r8).xyzx,(r9).xyzx);r8.xyz=nativeValue124.xyz;
vec4 nativeValue125=fma((r8).wwww,-((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx),(r8).xyzx);r8.xyz=nativeValue125.xyz;
vec4 nativeValue126=((C_cb9[int(floatBitsToInt(r4).z)+32]).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz));r9.xyz=nativeValue126.xyz;
vec4 nativeValue127=fma(-((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy),(C_cb9[int(floatBitsToInt(r4).z)+32]).zxyz,-((r9).xyzx));r9.xyz=nativeValue127.xyz;
vec4 nativeValue128=vec4(dot((-((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx)).xyz,((C_cb9[int(floatBitsToInt(r4).z)+32]).xyzx).xyz));r0.z=nativeValue128.z;
vec4 nativeValue129=-((r0).zzzz);r10.w=nativeValue129.w;
vec4 nativeValue130=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(C_cb9[int(floatBitsToInt(r4).z)+32]).xyzx,(r9).xyzx);r10.xyz=nativeValue130.xyz;
vec4 nativeValue131=(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x3f800000u)))*((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzw);r9.xyzw=nativeValue131.xyzw;
vec4 nativeValue132=fma((C_cb9[int(floatBitsToInt(r4).z)+32]).wwww,(r9).xyzw,(r10).xyzw);r9.xyzw=nativeValue132.xyzw;
vec4 nativeValue133=((r6).zxyz)*((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy);r10.xyz=nativeValue133.xyz;
vec4 nativeValue134=fma((r6).yzxy,(C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz,-((r10).xyzx));r10.xyz=nativeValue134.xyz;
vec4 nativeValue135=vec4(dot(((r6).xyzx).xyz,((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx).xyz));r0.z=nativeValue135.z;
vec4 nativeValue136=-((r0).zzzz);r10.w=nativeValue136.w;
vec4 nativeValue137=((r6).xyzx)*((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww);r6.xyz=nativeValue137.xyz;
vec4 nativeValue138=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r6.w=nativeValue138.w;
vec4 nativeValue139=((r6).xyzw)+((r10).xyzw);r6.xyzw=nativeValue139.xyzw;
vec4 nativeValue140=((r6).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz));r10.xyz=nativeValue140.xyz;
vec4 nativeValue141=fma(-((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy),(r6).zxyz,-((r10).xyzx));r10.xyz=nativeValue141.xyz;
vec4 nativeValue142=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r6).xyzx,(r10).xyzx);r6.xyz=nativeValue142.xyz;
vec4 nativeValue143=fma((r6).wwww,-((C_cb9[int(floatBitsToInt(r0).y)+32]).xxyz),(r6).xxyz);r0.yzw=nativeValue143.yzw;
vec4 nativeValue144=((r0).yyzw)+(-((r8).xxyz));r0.yzw=nativeValue144.yzw;
vec4 nativeValue145=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r7.xw=nativeValue145.xw;
vec4 nativeValue146=((r7).zwyz)*(-((r9).yzxy));r6.xyz=nativeValue146.xyz;
vec4 nativeValue147=fma((r7).yzwy,-((r9).zxyz),-((r6).xyzx));r6.xyz=nativeValue147.xyz;
vec4 nativeValue148=vec4(dot(((r7).yzyy).xy,(-((r9).yzyy)).xy));r4.z=nativeValue148.z;
vec4 nativeValue149=-((r4).zzzz);r6.w=nativeValue149.w;
vec4 nativeValue150=fma((r9).wwww,(r7).xyzw,(r6).xyzw);r6.xyzw=nativeValue150.xyzw;
vec4 nativeValue151=((r6).yzxy)*((r9).zxyz);r7.xyz=nativeValue151.xyz;
vec4 nativeValue152=fma((r9).yzxy,(r6).zxyz,-((r7).xyzx));r7.xyz=nativeValue152.xyz;
vec4 nativeValue153=fma((r9).wwww,(r6).xyzx,(r7).xyzx);r6.xyz=nativeValue153.xyz;
vec4 nativeValue154=fma((r6).wwww,(r9).xyzx,(r6).xyzx);r6.xyz=nativeValue154.xyz;
vec4 nativeValue155=((r0).yzwy)+((r6).xyzx);r6.xyz=nativeValue155.xyz;
vec4 nativeValue156=((r4).wwxy)*(-((r9).yyzx));r0.yzw=nativeValue156.yzw;
vec4 nativeValue157=fma((r4).ywxy,-((r9).zxyz),-((r0).yzwy));r7.xyz=nativeValue157.xyz;
vec4 nativeValue158=vec4(dot(((r4).xywx).xyz,(-((r9).xyzx)).xyz));r0.y=nativeValue158.y;
vec4 nativeValue159=-((r0).yyyy);r7.w=nativeValue159.w;
vec4 nativeValue160=((r4).xywx)*((r9).wwww);r4.xyz=nativeValue160.xyz;
vec4 nativeValue161=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r4.w=nativeValue161.w;
vec4 nativeValue162=((r4).xyzw)+((r7).xyzw);r4.xyzw=nativeValue162.xyzw;
vec4 nativeValue163=((r4).yyzx)*((r9).zzxy);r0.yzw=nativeValue163.yzw;
vec4 nativeValue164=fma((r9).yyzx,(r4).zzxy,-((r0).yyzw));r0.yzw=nativeValue164.yzw;
vec4 nativeValue165=fma((r9).wwww,(r4).xxyz,(r0).yyzw);r0.yzw=nativeValue165.yzw;
vec4 nativeValue166=fma((r4).wwww,(r9).xyzx,(r0).yzwy);r4.xyz=nativeValue166.xyz;
vec4 nativeValue167=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000006u,0x00000006u,0x00000006u,0x00000006u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).xxxx));r0.x=nativeValue167.x;
vec4 nativeValue168=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r4.w=nativeValue168.w;
uint nativeUavAddress169=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress169<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress169]=(r4).xyzw;
vec4 nativeValue170=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r4.xyzw=nativeValue170.xyzw;
vec4 nativeValue171=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r6.w=nativeValue171.w;
uint nativeUavAddress172=(floatBitsToUint((r4).xxxx)).x;
if(nativeUavAddress172<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress172]=(r6).xyzw;
vec4 nativeValue173=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.y=nativeValue173.y;
uint nativeUavAddress174=(floatBitsToUint((r4).yyyy)).x;
if(nativeUavAddress174<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress174]=(r1).xyzw;
uint nativeUavAddress175=(floatBitsToUint((r4).zzzz)).x;
if(nativeUavAddress175<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress175]=(r2).xyzw;
uint nativeUavAddress176=(floatBitsToUint((r4).wwww)).x;
if(nativeUavAddress176<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress176]=(r3).xyzw;
vec4 nativeValue177=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000005u,0x00000005u,0x00000005u,0x00000005u)))));r0.y=nativeValue177.y;
vec4 nativeValue178=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r5.w=nativeValue178.w;
uint nativeUavAddress179=(floatBitsToUint((r0).yyyy)).x;
if(nativeUavAddress179<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress179]=(r5).xyzw;
}
return;
}

void main(){d2SourceCompute();}
