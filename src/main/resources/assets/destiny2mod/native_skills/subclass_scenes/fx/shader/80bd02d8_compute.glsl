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
vec4 nativeValue26=((r2).xxxx)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r2.y=nativeValue26.y;
vec4 nativeValue27=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue27.z;
vec4 nativeValue28=vec4(floatBitsToUint((r0).zzzz));r3.x=nativeValue28.x;
vec4 nativeValue29=((r3).xxxx)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r2.z=nativeValue29.z;
vec4 nativeValue30=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue30.z;
vec4 nativeValue31=vec4(floatBitsToUint((r0).zzzz));r3.x=nativeValue31.x;
vec4 nativeValue32=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue32.z;
vec4 nativeValue33=vec4(floatBitsToUint((r0).zzzz));r3.y=nativeValue33.y;
vec4 nativeValue34=((r3).yyyy)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r4.x=nativeValue34.x;
vec4 nativeValue35=((r0).wwww)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r2.x=nativeValue35.x;
vec4 nativeValue36=fma((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x2e6fbefdu,0x30e2d2d2u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0xc0b83d0au,0x00000000u)));r3.yz=nativeValue36.yz;
vec4 nativeValue37=uintBitsToFloat(uvec4(greaterThanEqual((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x4f570a3du,0x4f740da2u,0x4f800000u))))*0xffffffffu);r5.xyzw=nativeValue37.xyzw;
vec4 nativeValue38=uintBitsToFloat((floatBitsToUint((r5).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r5.xyzw=nativeValue38.xyzw;
vec4 nativeValue39=((r5).yzwy)+((r5).xyzx);r5.xyz=nativeValue39.xyz;
vec4 nativeValue40=((r5).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r5.xyz=nativeValue40.xyz;
vec4 nativeValue41=((r5).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r5.xyz=nativeValue41.xyz;
vec4 nativeValue42=fract((r5).xyzx);r5.xyz=nativeValue42.xyz;
vec4 nativeValue43=((r3).yyzy)*((r5).xxyx);r3.yz=nativeValue43.yz;
vec4 nativeValue44=((r3).yyzy)+((r3).yyzy);r3.yz=nativeValue44.yz;
vec4 nativeValue45=((r3).zzzz)+((r3).yyyy);r3.y=nativeValue45.y;
vec4 nativeValue46=sourceSat(fma((r5).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r3).yyyy));r3.y=nativeValue46.y;
vec4 nativeValue47=fma((r3).yyyy,uintBitsToFloat(uvec4(0x3ee66667u,0x3ee66667u,0x3ee66667u,0x3ee66667u)),uintBitsToFloat(uvec4(0x3dcccccdu,0x3dcccccdu,0x3dcccccdu,0x3dcccccdu)));r3.y=nativeValue47.y;
vec4 nativeValue48=fma((r0).wwww,uintBitsToFloat(uvec4(0x2fa70d06u,0x2e44ec63u,0x30322984u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0x3ea812e0u,0xbfe45309u,0x00000000u)));r5.xyz=nativeValue48.xyz;
vec4 nativeValue49=uintBitsToFloat(uvec4(greaterThanEqual((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x4e970a3du,0x4f50a3d7u,0x4f800000u))))*0xffffffffu);r6.xyzw=nativeValue49.xyzw;
vec4 nativeValue50=uintBitsToFloat((floatBitsToUint((r6).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r6.xyzw=nativeValue50.xyzw;
vec4 nativeValue51=((r6).yzwy)+((r6).xyzx);r6.xyz=nativeValue51.xyz;
vec4 nativeValue52=((r6).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r6.xyz=nativeValue52.xyz;
vec4 nativeValue53=((r6).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r6.xyz=nativeValue53.xyz;
vec4 nativeValue54=fract((r6).xyzx);r6.xyz=nativeValue54.xyz;
vec4 nativeValue55=((r5).xyzx)*((r6).xyzx);r5.xyz=nativeValue55.xyz;
vec4 nativeValue56=((r5).xxxy)+((r5).xxxy);r3.zw=nativeValue56.zw;
vec4 nativeValue57=((r3).wwww)+((r3).zzzz);r0.w=nativeValue57.w;
vec4 nativeValue58=sourceSat(fma((r5).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r0).wwww));r0.w=nativeValue58.w;
vec4 nativeValue59=fma((r0).wwww,uintBitsToFloat(uvec4(0xc2200000u,0xc2200000u,0xc2200000u,0xc2200000u)),uintBitsToFloat(uvec4(0x42dc0000u,0x42dc0000u,0x42dc0000u,0x42dc0000u)));r0.w=nativeValue59.w;
vec4 nativeValue60=((r3).xxxx)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r2.w=nativeValue60.w;
vec4 nativeValue61=(uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)))+((C_cb10[0]).xxxx);r3.z=nativeValue61.z;
vec4 nativeValue62=intBitsToFloat(sourceFtoi((r3).zzzz));r3.z=nativeValue62.z;
vec4 nativeValue63=((C_cb9[int(floatBitsToInt(r3).z)+32]).yzxy)*(-((C_cb9[int(floatBitsToInt(r3).z)+32]).zxyz));r5.xyz=nativeValue63.xyz;
vec4 nativeValue64=fma(-((C_cb9[int(floatBitsToInt(r3).z)+32]).yzxy),(C_cb9[int(floatBitsToInt(r3).z)+32]).zxyz,-((r5).xyzx));r5.xyz=nativeValue64.xyz;
vec4 nativeValue65=vec4(dot((-((C_cb9[int(floatBitsToInt(r3).z)+32]).xyzx)).xyz,((C_cb9[int(floatBitsToInt(r3).z)+32]).xyzx).xyz));r3.w=nativeValue65.w;
vec4 nativeValue66=-((r3).wwww);r6.w=nativeValue66.w;
vec4 nativeValue67=fma((C_cb9[int(floatBitsToInt(r3).z)+32]).wwww,(C_cb9[int(floatBitsToInt(r3).z)+32]).xyzx,(r5).xyzx);r6.xyz=nativeValue67.xyz;
vec4 nativeValue68=(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x3f800000u)))*((C_cb9[int(floatBitsToInt(r3).z)+32]).xyzw);r5.xyzw=nativeValue68.xyzw;
vec4 nativeValue69=fma((C_cb9[int(floatBitsToInt(r3).z)+32]).wwww,(r5).xyzw,(r6).xyzw);r5.xyzw=nativeValue69.xyzw;
vec4 nativeValue70=((r5).zxyy)*(uintBitsToFloat(uvec4(0x3f3504f3u,0x00000000u,0x00000000u,0x3f3504f3u)));r6.xyzw=nativeValue70.xyzw;
vec4 nativeValue71=fma(-((r5).yzxy),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f3504f3u,0x00000000u)),(r6).xyzx);r6.xyz=nativeValue71.xyz;
vec4 nativeValue72=-((r6).wwww);r7.w=nativeValue72.w;
vec4 nativeValue73=fma((r5).xyzx,uintBitsToFloat(uvec4(0x3f3504f4u,0x3f3504f4u,0x3f3504f4u,0x00000000u)),(r6).xyzx);r7.xyz=nativeValue73.xyz;
vec4 nativeValue74=fma((r5).wwww,uintBitsToFloat(uvec4(0x00000000u,0x3f3504f3u,0x00000000u,0x3f3504f4u)),(r7).xyzw);r5.xyzw=nativeValue74.xyzw;
vec4 nativeValue75=((r5).yzxy)*((C_cb9[int(floatBitsToInt(r3).z)+32]).zxyz);r6.xyz=nativeValue75.xyz;
vec4 nativeValue76=fma((C_cb9[int(floatBitsToInt(r3).z)+32]).yzxy,(r5).zxyz,-((r6).xyzx));r6.xyz=nativeValue76.xyz;
vec4 nativeValue77=vec4(dot(((C_cb9[int(floatBitsToInt(r3).z)+32]).xyzx).xyz,((r5).xyzx).xyz));r3.w=nativeValue77.w;
vec4 nativeValue78=-((r3).wwww);r7.w=nativeValue78.w;
vec4 nativeValue79=fma((C_cb9[int(floatBitsToInt(r3).z)+32]).wwww,(r5).xyzx,(r6).xyzx);r7.xyz=nativeValue79.xyz;
vec4 nativeValue80=fma((r5).wwww,(C_cb9[int(floatBitsToInt(r3).z)+32]).xyzw,(r7).xyzw);r5.xyzw=nativeValue80.xyzw;
vec4 nativeValue81=fma((r3).xxxx,uintBitsToFloat(uvec4(0x2c23d70au,0x00000000u,0x00000000u,0xaf800000u)),uintBitsToFloat(uvec4(0x3c23d70au,0x00000000u,0x00000000u,0x3f800000u)));r3.xw=nativeValue81.xw;
vec4 nativeValue82=fma((r3).wwww,uintBitsToFloat(uvec4(0xbca3d70au,0x00000000u,0xbe99999au,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3e99999au,0x00000000u)));r6.xyz=nativeValue82.xyz;
vec4 nativeValue83=((r6).zxyz)*(-((C_cb9[int(floatBitsToInt(r3).z)+32]).yzxy));r7.xyz=nativeValue83.xyz;
vec4 nativeValue84=fma((r6).yzxy,-((C_cb9[int(floatBitsToInt(r3).z)+32]).zxyz),-((r7).xyzx));r7.xyz=nativeValue84.xyz;
vec4 nativeValue85=vec4(dot(((r6).xzxx).xy,(-((C_cb9[int(floatBitsToInt(r3).z)+32]).xzxx)).xy));r3.w=nativeValue85.w;
vec4 nativeValue86=-((r3).wwww);r7.w=nativeValue86.w;
vec4 nativeValue87=((r6).xyzx)*((C_cb9[int(floatBitsToInt(r3).z)+32]).wwww);r6.xyz=nativeValue87.xyz;
vec4 nativeValue88=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r6.w=nativeValue88.w;
vec4 nativeValue89=((r6).xyzw)+((r7).xyzw);r6.xyzw=nativeValue89.xyzw;
vec4 nativeValue90=((r6).yzxy)*((C_cb9[int(floatBitsToInt(r3).z)+32]).zxyz);r7.xyz=nativeValue90.xyz;
vec4 nativeValue91=fma((C_cb9[int(floatBitsToInt(r3).z)+32]).yzxy,(r6).zxyz,-((r7).xyzx));r7.xyz=nativeValue91.xyz;
vec4 nativeValue92=fma((C_cb9[int(floatBitsToInt(r3).z)+32]).wwww,(r6).xyzx,(r7).xyzx);r6.xyz=nativeValue92.xyz;
vec4 nativeValue93=fma((r6).wwww,(C_cb9[int(floatBitsToInt(r3).z)+32]).xyzx,(r6).xyzx);r6.xyz=nativeValue93.xyz;
vec4 nativeValue94=((r6).xyzx)+((C_cb9[int(floatBitsToInt(r3).z)+0]).xyzx);r6.xyz=nativeValue94.xyz;
vec4 nativeValue95=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue95.z;
vec4 nativeValue96=vec4(floatBitsToUint((r0).zzzz));r0.z=nativeValue96.z;
vec4 nativeValue97=((r0).zzzw)*(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x30c90fdbu,0x3c8ef998u)));r0.zw=nativeValue97.zw;
vec4 nativeAngle98=(r0).zzzz;
vec4 nativeValue98=sin(nativeAngle98);r7.x=nativeValue98.x;
vec4 nativeValue99=cos(nativeAngle98);r8.x=nativeValue99.x;
vec4 nativeValue100=((r3).xxxx)*((r7).xxxx);r7.y=nativeValue100.y;
vec4 nativeValue101=((r3).xxxx)*((r8).xxxx);r7.z=nativeValue101.z;
vec4 nativeAngle102=(r0).wwww;
vec4 nativeValue102=sin(nativeAngle102);r3.x=nativeValue102.x;
vec4 nativeValue103=cos(nativeAngle102);r8.x=nativeValue103.x;
vec4 nativeValue104=vec4(dot(((r7).yzyy).xy,((r7).yzyy).xy));r0.z=nativeValue104.z;
vec4 nativeValue105=sqrt((r0).zzzz);r0.z=nativeValue105.z;
vec4 nativeValue106=sourceMax((r0).zzzz,uintBitsToFloat(uvec4(0x38d1b717u,0x38d1b717u,0x38d1b717u,0x38d1b717u)));r0.z=nativeValue106.z;
vec4 nativeValue107=((r7).yyyz)/((r0).zzzz);r0.zw=nativeValue107.zw;
vec4 nativeValue108=((r3).xxxx)*((r0).zzwz);r8.yz=nativeValue108.yz;
vec4 nativeValue109=((r3).yyyy)*((r8).xyzx);r3.xyz=nativeValue109.xyz;
vec4 nativeValue110=((C_cb9[int(floatBitsToInt(r0).y)+0]).zxyz)*((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy);r8.xyz=nativeValue110.xyz;
vec4 nativeValue111=fma((C_cb9[int(floatBitsToInt(r0).y)+0]).yzxy,(C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz,-((r8).xyzx));r8.xyz=nativeValue111.xyz;
vec4 nativeValue112=vec4(dot(((C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx).xyz,((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx).xyz));r0.z=nativeValue112.z;
vec4 nativeValue113=-((r0).zzzz);r8.w=nativeValue113.w;
vec4 nativeValue114=(C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx;r9.xyz=nativeValue114.xyz;
vec4 nativeValue115=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r9.w=nativeValue115.w;
vec4 nativeValue116=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r9).xyzw,(r8).xyzw);r8.xyzw=nativeValue116.xyzw;
vec4 nativeValue117=((r8).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz));r9.xyz=nativeValue117.xyz;
vec4 nativeValue118=fma(-((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy),(r8).zxyz,-((r9).xyzx));r9.xyz=nativeValue118.xyz;
vec4 nativeValue119=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r8).xyzx,(r9).xyzx);r8.xyz=nativeValue119.xyz;
vec4 nativeValue120=fma((r8).wwww,-((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx),(r8).xyzx);r8.xyz=nativeValue120.xyz;
vec4 nativeValue121=((r5).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz));r9.xyz=nativeValue121.xyz;
vec4 nativeValue122=fma(-((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy),(r5).zxyz,-((r9).xyzx));r9.xyz=nativeValue122.xyz;
vec4 nativeValue123=vec4(dot((-((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx)).xyz,((r5).xyzx).xyz));r0.z=nativeValue123.z;
vec4 nativeValue124=-((r0).zzzz);r10.w=nativeValue124.w;
vec4 nativeValue125=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r5).xyzx,(r9).xyzx);r10.xyz=nativeValue125.xyz;
vec4 nativeValue126=(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x3f800000u)))*((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzw);r9.xyzw=nativeValue126.xyzw;
vec4 nativeValue127=fma((r5).wwww,(r9).xyzw,(r10).xyzw);r5.xyzw=nativeValue127.xyzw;
vec4 nativeValue128=((r6).zxyz)*((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy);r9.xyz=nativeValue128.xyz;
vec4 nativeValue129=fma((r6).yzxy,(C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz,-((r9).xyzx));r9.xyz=nativeValue129.xyz;
vec4 nativeValue130=vec4(dot(((r6).xyzx).xyz,((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx).xyz));r0.z=nativeValue130.z;
vec4 nativeValue131=-((r0).zzzz);r9.w=nativeValue131.w;
vec4 nativeValue132=((r6).xyzx)*((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww);r6.xyz=nativeValue132.xyz;
vec4 nativeValue133=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r6.w=nativeValue133.w;
vec4 nativeValue134=((r6).xyzw)+((r9).xyzw);r6.xyzw=nativeValue134.xyzw;
vec4 nativeValue135=((r6).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz));r9.xyz=nativeValue135.xyz;
vec4 nativeValue136=fma(-((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy),(r6).zxyz,-((r9).xyzx));r9.xyz=nativeValue136.xyz;
vec4 nativeValue137=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r6).xyzx,(r9).xyzx);r6.xyz=nativeValue137.xyz;
vec4 nativeValue138=fma((r6).wwww,-((C_cb9[int(floatBitsToInt(r0).y)+32]).xxyz),(r6).xxyz);r0.yzw=nativeValue138.yzw;
vec4 nativeValue139=((r0).yyzw)+(-((r8).xxyz));r0.yzw=nativeValue139.yzw;
vec4 nativeValue140=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r7.xw=nativeValue140.xw;
vec4 nativeValue141=(-((r5).yzxy))*((r7).zwyz);r6.xyz=nativeValue141.xyz;
vec4 nativeValue142=fma((r7).yzwy,-((r5).zxyz),-((r6).xyzx));r6.xyz=nativeValue142.xyz;
vec4 nativeValue143=vec4(dot(((r7).yzyy).xy,(-((r5).yzyy)).xy));r3.w=nativeValue143.w;
vec4 nativeValue144=-((r3).wwww);r6.w=nativeValue144.w;
vec4 nativeValue145=fma((r5).wwww,(r7).xyzw,(r6).xyzw);r6.xyzw=nativeValue145.xyzw;
vec4 nativeValue146=((r5).zxyz)*((r6).yzxy);r7.xyz=nativeValue146.xyz;
vec4 nativeValue147=fma((r5).yzxy,(r6).zxyz,-((r7).xyzx));r7.xyz=nativeValue147.xyz;
vec4 nativeValue148=fma((r5).wwww,(r6).xyzx,(r7).xyzx);r6.xyz=nativeValue148.xyz;
vec4 nativeValue149=fma((r6).wwww,(r5).xyzx,(r6).xyzx);r6.xyz=nativeValue149.xyz;
vec4 nativeValue150=((r0).yzwy)+((r6).xyzx);r6.xyz=nativeValue150.xyz;
vec4 nativeValue151=((r3).zzxy)*(-((r5).yyzx));r0.yzw=nativeValue151.yzw;
vec4 nativeValue152=fma((r3).yzxy,-((r5).zxyz),-((r0).yzwy));r7.xyz=nativeValue152.xyz;
vec4 nativeValue153=vec4(dot(((r3).xyzx).xyz,(-((r5).xyzx)).xyz));r0.y=nativeValue153.y;
vec4 nativeValue154=-((r0).yyyy);r7.w=nativeValue154.w;
vec4 nativeValue155=((r3).xyzx)*((r5).wwww);r3.xyz=nativeValue155.xyz;
vec4 nativeValue156=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r3.w=nativeValue156.w;
vec4 nativeValue157=((r3).xyzw)+((r7).xyzw);r3.xyzw=nativeValue157.xyzw;
vec4 nativeValue158=((r3).yyzx)*((r5).zzxy);r0.yzw=nativeValue158.yzw;
vec4 nativeValue159=fma((r5).yyzx,(r3).zzxy,-((r0).yyzw));r0.yzw=nativeValue159.yzw;
vec4 nativeValue160=fma((r5).wwww,(r3).xxyz,(r0).yyzw);r0.yzw=nativeValue160.yzw;
vec4 nativeValue161=fma((r3).wwww,(r5).xyzx,(r0).yzwy);r3.xyz=nativeValue161.xyz;
vec4 nativeValue162=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000005u,0x00000005u,0x00000005u,0x00000005u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).xxxx));r0.x=nativeValue162.x;
vec4 nativeValue163=uintBitsToFloat(uvec4(0x47c35000u,0x47c35000u,0x47c35000u,0x47c35000u));r3.w=nativeValue163.w;
uint nativeUavAddress164=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress164<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress164]=(r3).xyzw;
vec4 nativeValue165=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r3.xyzw=nativeValue165.xyzw;
vec4 nativeValue166=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r6.w=nativeValue166.w;
uint nativeUavAddress167=(floatBitsToUint((r3).xxxx)).x;
if(nativeUavAddress167<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress167]=(r6).xyzw;
vec4 nativeValue168=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.xyz=nativeValue168.xyz;
uint nativeUavAddress169=(floatBitsToUint((r3).yyyy)).x;
if(nativeUavAddress169<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress169]=(r1).xyzw;
uint nativeUavAddress170=(floatBitsToUint((r3).zzzz)).x;
if(nativeUavAddress170<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress170]=(r2).xyzw;
vec4 nativeValue171=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r4.yzw=nativeValue171.yzw;
uint nativeUavAddress172=(floatBitsToUint((r3).wwww)).x;
if(nativeUavAddress172<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress172]=(r4).xyzw;
}
return;
}

void main(){d2SourceCompute();}
