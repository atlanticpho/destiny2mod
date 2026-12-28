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
vec4 nativeValue44=((r4).xxxx)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r3.w=nativeValue44.w;
vec4 nativeValue45=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue45.z;
vec4 nativeValue46=vec4(floatBitsToUint((r0).zzzz));r4.x=nativeValue46.x;
vec4 nativeValue47=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue47.z;
vec4 nativeValue48=vec4(floatBitsToUint((r0).zzzz));r4.y=nativeValue48.y;
vec4 nativeValue49=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue49.z;
vec4 nativeValue50=vec4(floatBitsToUint((r0).zzzz));r4.z=nativeValue50.z;
vec4 nativeValue51=((r4).xxzx)*(uintBitsToFloat(uvec4(0x2f800000u,0x00000000u,0x2f800000u,0x00000000u)));r5.xz=nativeValue51.xz;
vec4 nativeValue52=fma((r4).xxxx,uintBitsToFloat(uvec4(0x2e750f41u,0x3013332fu,0x30bb13b4u,0x2f800000u)),uintBitsToFloat(uvec4(0x00000000u,0xbfcdbd16u,0xc09b13b4u,0x3f800000u)));r6.xyzw=nativeValue52.xyzw;
vec4 nativeValue53=uintBitsToFloat(uvec4(greaterThanEqual((r4).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x4f47ae14u,0x4f69d031u,0x4f800000u))))*0xffffffffu);r7.xyzw=nativeValue53.xyzw;
vec4 nativeValue54=uintBitsToFloat((floatBitsToUint((r7).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r7.xyzw=nativeValue54.xyzw;
vec4 nativeValue55=((r7).yyzw)+((r7).xxyz);r4.xzw=nativeValue55.xzw;
vec4 nativeValue56=((r4).xxzw)+(uintBitsToFloat(uvec4(0x358637bdu,0x00000000u,0x358637bdu,0x358637bdu)));r4.xzw=nativeValue56.xzw;
vec4 nativeValue57=((r4).xxzw)*(uintBitsToFloat(uvec4(0x3f000000u,0x00000000u,0x3f000000u,0x3f000000u)));r4.xzw=nativeValue57.xzw;
vec4 nativeValue58=fract((r4).xxzw);r4.xzw=nativeValue58.xzw;
vec4 nativeValue59=((r6).xxyz)*((r4).xxzw);r4.xzw=nativeValue59.xzw;
vec4 nativeValue60=((r4).xxzx)+((r4).xxzx);r4.xz=nativeValue60.xz;
vec4 nativeValue61=((r4).zzzz)+((r4).xxxx);r4.x=nativeValue61.x;
vec4 nativeValue62=sourceSat(fma((r4).wwww,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r4).xxxx));r4.x=nativeValue62.x;
vec4 nativeValue63=fma((r4).xxxx,uintBitsToFloat(uvec4(0x41880000u,0x41880000u,0x41880000u,0x41880000u)),uintBitsToFloat(uvec4(0x40400000u,0x40400000u,0x40400000u,0x40400000u)));r4.x=nativeValue63.x;
vec4 nativeValue64=sourceSat((C_cb0[2]).wwww);r4.z=nativeValue64.z;
vec4 nativeValue65=fma((r4).zzzz,uintBitsToFloat(uvec4(0xc0986187u,0xc0986187u,0xc0986187u,0xc0986187u)),uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r4.w=nativeValue65.w;
vec4 nativeValue66=uintBitsToFloat(uvec4(greaterThanEqual((r4).zzzz,uintBitsToFloat(uvec4(0x3e570a3du,0x3e570a3du,0x3e570a3du,0x3e570a3du))))*0xffffffffu);r4.z=nativeValue66.z;
vec4 nativeValue67=mix(uintBitsToFloat(uvec4(0x3f000008u,0x3f000008u,0x3f000008u,0x3f000008u)),uintBitsToFloat(uvec4(0x35000000u,0x35000000u,0x35000000u,0x35000000u)),notEqual(floatBitsToUint((r4).zzzz),uvec4(0u)));r4.z=nativeValue67.z;
vec4 nativeValue68=sourceSat(vec4(dot(((r4).zzzz).xy,((r4).wwww).xy)));r4.z=nativeValue68.z;
vec4 nativeValue69=((r4).zzzz)*((r4).xxxx);r4.x=nativeValue69.x;
vec4 nativeValue70=((r0).wwww)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r2.y=nativeValue70.y;
vec4 nativeValue71=fma((r0).wwww,uintBitsToFloat(uvec4(0x2f000000u,0x2f000000u,0x2f000000u,0x2f000000u)),uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r4.z=nativeValue71.z;
vec4 nativeValue72=((r4).yyyy)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f000000u,0x00000000u,0x00000000u)));r6.xyz=nativeValue72.xyz;
vec4 nativeValue73=fma((r4).yyyy,uintBitsToFloat(uvec4(0xaf666666u,0xaf666666u,0xaf666666u,0xaf666666u)),uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r4.y=nativeValue73.y;
vec4 nativeValue74=((r4).yyyy)*((r4).zzzz);r4.y=nativeValue74.y;
vec4 nativeValue75=(uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)))+((C_cb10[0]).xxxx);r4.z=nativeValue75.z;
vec4 nativeValue76=intBitsToFloat(sourceFtoi((r4).zzzz));r4.z=nativeValue76.z;
vec4 nativeValue77=((r6).zzyy)*(-((C_cb9[int(floatBitsToInt(r4).z)+32]).zxyx));r7.xyzw=nativeValue77.xyzw;
vec4 nativeValue78=fma(-((r6).zyzz),-((C_cb9[int(floatBitsToInt(r4).z)+32]).yzxy),(r7).xyzx);r8.xyz=nativeValue78.xyz;
vec4 nativeValue79=-((r7).wwww);r8.w=nativeValue79.w;
vec4 nativeValue80=((r6).yzzy)*((C_cb9[int(floatBitsToInt(r4).z)+32]).wwww);r7.xyz=nativeValue80.xyz;
vec4 nativeValue81=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r7.w=nativeValue81.w;
vec4 nativeValue82=((r7).xyzw)+((r8).xyzw);r7.xyzw=nativeValue82.xyzw;
vec4 nativeValue83=((r7).yzxy)*((C_cb9[int(floatBitsToInt(r4).z)+32]).zxyz);r8.xyz=nativeValue83.xyz;
vec4 nativeValue84=fma((C_cb9[int(floatBitsToInt(r4).z)+32]).yzxy,(r7).zxyz,-((r8).xyzx));r8.xyz=nativeValue84.xyz;
vec4 nativeValue85=fma((C_cb9[int(floatBitsToInt(r4).z)+32]).wwww,(r7).xyzx,(r8).xyzx);r7.xyz=nativeValue85.xyz;
vec4 nativeValue86=fma((r7).wwww,(C_cb9[int(floatBitsToInt(r4).z)+32]).xyzx,(r7).xyzx);r7.xyz=nativeValue86.xyz;
vec4 nativeValue87=((r7).xyzx)+((C_cb9[int(floatBitsToInt(r4).z)+0]).xyzx);r7.xyz=nativeValue87.xyz;
vec4 nativeValue88=fma((r0).wwww,uintBitsToFloat(uvec4(0x2ea50657u,0x3048420fu,0x2f129931u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0xbf90e6c9u,0x3edacd9fu,0x00000000u)));r8.xyz=nativeValue88.xyz;
vec4 nativeValue89=uintBitsToFloat(uvec4(greaterThanEqual((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x4ece81aau,0x4f1c28f6u,0x4f800000u))))*0xffffffffu);r9.xyzw=nativeValue89.xyzw;
vec4 nativeValue90=uintBitsToFloat((floatBitsToUint((r9).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r9.xyzw=nativeValue90.xyzw;
vec4 nativeValue91=((r9).yzwy)+((r9).xyzx);r9.xyz=nativeValue91.xyz;
vec4 nativeValue92=((r9).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r9.xyz=nativeValue92.xyz;
vec4 nativeValue93=((r9).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r9.xyz=nativeValue93.xyz;
vec4 nativeValue94=fract((r9).xyzx);r9.xyz=nativeValue94.xyz;
vec4 nativeValue95=((r8).xyzx)*((r9).xyzx);r8.xyz=nativeValue95.xyz;
vec4 nativeValue96=((r8).xxyx)+((r8).xxyx);r6.yz=nativeValue96.yz;
vec4 nativeValue97=((r6).zzzz)+((r6).yyyy);r0.w=nativeValue97.w;
vec4 nativeValue98=sourceSat(fma((r8).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r0).wwww));r0.w=nativeValue98.w;
vec4 nativeValue99=fma((r0).wwww,uintBitsToFloat(uvec4(0x40c00000u,0x40c00000u,0x40c00000u,0x40c00000u)),uintBitsToFloat(uvec4(0xc0400000u,0xc0400000u,0xc0400000u,0xc0400000u)));r1.x=nativeValue99.x;
vec4 nativeValue100=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue100.z;
vec4 nativeValue101=vec4(floatBitsToUint((r0).zzzz));r0.w=nativeValue101.w;
vec4 nativeValue102=fma((r0).wwww,uintBitsToFloat(uvec4(0x30000000u,0x30000000u,0x30000000u,0x30000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r8.x=nativeValue102.x;
vec4 nativeValue103=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue103.z;
vec4 nativeValue104=vec4(floatBitsToUint((r0).zzzz));r0.w=nativeValue104.w;
vec4 nativeValue105=fma((r0).wwww,uintBitsToFloat(uvec4(0x30000000u,0x30000000u,0x30000000u,0x30000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r8.y=nativeValue105.y;
vec4 nativeValue106=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue106.z;
vec4 nativeValue107=vec4(floatBitsToUint((r0).zzzz));r0.z=nativeValue107.z;
vec4 nativeValue108=fma((r0).zzzz,uintBitsToFloat(uvec4(0x30000000u,0x30000000u,0x30000000u,0x30000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r8.z=nativeValue108.z;
vec4 nativeValue109=vec4(dot(((r8).xyzx).xyz,((r8).xyzx).xyz));r0.z=nativeValue109.z;
vec4 nativeValue110=inversesqrt((r0).zzzz);r0.z=nativeValue110.z;
vec4 nativeValue111=((r0).zzzz)*((r8).xyzx);r8.xyz=nativeValue111.xyz;
vec4 nativeValue112=((r4).yyyy)*((r8).xyzx);r8.xyz=nativeValue112.xyz;
vec4 nativeValue113=vec4(dot(((r8).xyzx).xyz,((r8).xyzx).xyz));r0.z=nativeValue113.z;
vec4 nativeValue114=inversesqrt((r0).zzzz);r0.z=nativeValue114.z;
vec4 nativeValue115=((r0).zzzz)*((r8).xyzx);r9.xyz=nativeValue115.xyz;
vec4 nativeValue116=((r4).xxxx)*((r9).xyxz);r4.xyw=nativeValue116.xyw;
vec4 nativeValue117=((C_cb9[int(floatBitsToInt(r0).y)+0]).zxyz)*((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy);r9.xyz=nativeValue117.xyz;
vec4 nativeValue118=fma((C_cb9[int(floatBitsToInt(r0).y)+0]).yzxy,(C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz,-((r9).xyzx));r9.xyz=nativeValue118.xyz;
vec4 nativeValue119=vec4(dot(((C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx).xyz,((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx).xyz));r0.z=nativeValue119.z;
vec4 nativeValue120=-((r0).zzzz);r9.w=nativeValue120.w;
vec4 nativeValue121=(C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx;r10.xyz=nativeValue121.xyz;
vec4 nativeValue122=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r10.w=nativeValue122.w;
vec4 nativeValue123=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r10).xyzw,(r9).xyzw);r9.xyzw=nativeValue123.xyzw;
vec4 nativeValue124=((r9).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz));r10.xyz=nativeValue124.xyz;
vec4 nativeValue125=fma(-((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy),(r9).zxyz,-((r10).xyzx));r10.xyz=nativeValue125.xyz;
vec4 nativeValue126=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r9).xyzx,(r10).xyzx);r9.xyz=nativeValue126.xyz;
vec4 nativeValue127=fma((r9).wwww,-((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx),(r9).xyzx);r9.xyz=nativeValue127.xyz;
vec4 nativeValue128=((C_cb9[int(floatBitsToInt(r4).z)+32]).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz));r10.xyz=nativeValue128.xyz;
vec4 nativeValue129=fma(-((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy),(C_cb9[int(floatBitsToInt(r4).z)+32]).zxyz,-((r10).xyzx));r10.xyz=nativeValue129.xyz;
vec4 nativeValue130=vec4(dot((-((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx)).xyz,((C_cb9[int(floatBitsToInt(r4).z)+32]).xyzx).xyz));r0.z=nativeValue130.z;
vec4 nativeValue131=-((r0).zzzz);r11.w=nativeValue131.w;
vec4 nativeValue132=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(C_cb9[int(floatBitsToInt(r4).z)+32]).xyzx,(r10).xyzx);r11.xyz=nativeValue132.xyz;
vec4 nativeValue133=(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x3f800000u)))*((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzw);r10.xyzw=nativeValue133.xyzw;
vec4 nativeValue134=fma((C_cb9[int(floatBitsToInt(r4).z)+32]).wwww,(r10).xyzw,(r11).xyzw);r10.xyzw=nativeValue134.xyzw;
vec4 nativeValue135=((r7).zxyz)*((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy);r11.xyz=nativeValue135.xyz;
vec4 nativeValue136=fma((r7).yzxy,(C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz,-((r11).xyzx));r11.xyz=nativeValue136.xyz;
vec4 nativeValue137=vec4(dot(((r7).xyzx).xyz,((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx).xyz));r0.z=nativeValue137.z;
vec4 nativeValue138=-((r0).zzzz);r11.w=nativeValue138.w;
vec4 nativeValue139=((r7).xyzx)*((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww);r7.xyz=nativeValue139.xyz;
vec4 nativeValue140=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r7.w=nativeValue140.w;
vec4 nativeValue141=((r7).xyzw)+((r11).xyzw);r7.xyzw=nativeValue141.xyzw;
vec4 nativeValue142=((r7).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz));r11.xyz=nativeValue142.xyz;
vec4 nativeValue143=fma(-((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy),(r7).zxyz,-((r11).xyzx));r11.xyz=nativeValue143.xyz;
vec4 nativeValue144=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r7).xyzx,(r11).xyzx);r7.xyz=nativeValue144.xyz;
vec4 nativeValue145=fma((r7).wwww,-((C_cb9[int(floatBitsToInt(r0).y)+32]).xxyz),(r7).xxyz);r0.yzw=nativeValue145.yzw;
vec4 nativeValue146=((r0).yyzw)+(-((r9).xxyz));r0.yzw=nativeValue146.yzw;
vec4 nativeValue147=((r8).zxyz)*(-((r10).yzxy));r7.xyz=nativeValue147.xyz;
vec4 nativeValue148=fma((r8).yzxy,-((r10).zxyz),-((r7).xyzx));r7.xyz=nativeValue148.xyz;
vec4 nativeValue149=vec4(dot(((r8).xyzx).xyz,(-((r10).xyzx)).xyz));r4.z=nativeValue149.z;
vec4 nativeValue150=-((r4).zzzz);r7.w=nativeValue150.w;
vec4 nativeValue151=((r8).xyzx)*((r10).wwww);r8.xyz=nativeValue151.xyz;
vec4 nativeValue152=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r8.w=nativeValue152.w;
vec4 nativeValue153=((r7).xyzw)+((r8).xyzw);r7.xyzw=nativeValue153.xyzw;
vec4 nativeValue154=((r7).yzxy)*((r10).zxyz);r8.xyz=nativeValue154.xyz;
vec4 nativeValue155=fma((r10).yzxy,(r7).zxyz,-((r8).xyzx));r8.xyz=nativeValue155.xyz;
vec4 nativeValue156=fma((r10).wwww,(r7).xyzx,(r8).xyzx);r7.xyz=nativeValue156.xyz;
vec4 nativeValue157=fma((r7).wwww,(r10).xyzx,(r7).xyzx);r7.xyz=nativeValue157.xyz;
vec4 nativeValue158=((r0).yzwy)+((r7).xyzx);r7.xyz=nativeValue158.xyz;
vec4 nativeValue159=((r4).wwxy)*(-((r10).yyzx));r0.yzw=nativeValue159.yzw;
vec4 nativeValue160=fma((r4).ywxy,-((r10).zxyz),-((r0).yzwy));r8.xyz=nativeValue160.xyz;
vec4 nativeValue161=vec4(dot(((r4).xywx).xyz,(-((r10).xyzx)).xyz));r0.y=nativeValue161.y;
vec4 nativeValue162=-((r0).yyyy);r8.w=nativeValue162.w;
vec4 nativeValue163=((r4).xywx)*((r10).wwww);r4.xyz=nativeValue163.xyz;
vec4 nativeValue164=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r4.w=nativeValue164.w;
vec4 nativeValue165=((r4).xyzw)+((r8).xyzw);r4.xyzw=nativeValue165.xyzw;
vec4 nativeValue166=((r4).yyzx)*((r10).zzxy);r0.yzw=nativeValue166.yzw;
vec4 nativeValue167=fma((r10).yyzx,(r4).zzxy,-((r0).yyzw));r0.yzw=nativeValue167.yzw;
vec4 nativeValue168=fma((r10).wwww,(r4).xxyz,(r0).yyzw);r0.yzw=nativeValue168.yzw;
vec4 nativeValue169=fma((r4).wwww,(r10).xyzx,(r0).yzwy);r4.xyz=nativeValue169.xyz;
vec4 nativeValue170=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000006u,0x00000006u,0x00000006u,0x00000006u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).xxxx));r0.x=nativeValue170.x;
vec4 nativeValue171=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r4.w=nativeValue171.w;
uint nativeUavAddress172=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress172<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress172]=(r4).xyzw;
vec4 nativeValue173=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r4.xyzw=nativeValue173.xyzw;
vec4 nativeValue174=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r7.w=nativeValue174.w;
uint nativeUavAddress175=(floatBitsToUint((r4).xxxx)).x;
if(nativeUavAddress175<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress175]=(r7).xyzw;
vec4 nativeValue176=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.y=nativeValue176.y;
vec4 nativeValue177=(r6).wwww;r1.w=nativeValue177.w;
uint nativeUavAddress178=(floatBitsToUint((r4).yyyy)).x;
if(nativeUavAddress178<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress178]=(r1).xyzw;
uint nativeUavAddress179=(floatBitsToUint((r4).zzzz)).x;
if(nativeUavAddress179<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress179]=(r2).xyzw;
uint nativeUavAddress180=(floatBitsToUint((r4).wwww)).x;
if(nativeUavAddress180<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress180]=(r3).xyzw;
vec4 nativeValue181=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000005u,0x00000005u,0x00000005u,0x00000005u)))));r0.y=nativeValue181.y;
vec4 nativeValue182=(r6).xxxx;r5.y=nativeValue182.y;
vec4 nativeValue183=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r5.w=nativeValue183.w;
uint nativeUavAddress184=(floatBitsToUint((r0).yyyy)).x;
if(nativeUavAddress184<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress184]=(r5).xyzw;
}
return;
}

void main(){d2SourceCompute();}
