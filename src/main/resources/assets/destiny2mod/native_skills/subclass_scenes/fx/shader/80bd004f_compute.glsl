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
vec4 nativeValue24=((r0).wwww)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r2.x=nativeValue24.x;
vec4 nativeValue25=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue25.z;
vec4 nativeValue26=vec4(floatBitsToUint((r0).zzzz));r0.w=nativeValue26.w;
vec4 nativeValue27=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue27.z;
vec4 nativeValue28=vec4(floatBitsToUint((r0).zzzz));r3.x=nativeValue28.x;
vec4 nativeValue29=((r3).xxxx)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r2.z=nativeValue29.z;
vec4 nativeValue30=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue30.z;
vec4 nativeValue31=vec4(floatBitsToUint((r0).zzzz));r3.x=nativeValue31.x;
vec4 nativeValue32=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue32.z;
vec4 nativeValue33=vec4(floatBitsToUint((r0).zzzz));r3.y=nativeValue33.y;
vec4 nativeValue34=((r3).yyyy)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r4.x=nativeValue34.x;
vec4 nativeValue35=((r0).wwww)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r2.y=nativeValue35.y;
vec4 nativeValue36=fma((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x2fa70d06u,0x2e44ec63u,0x30322984u)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3ea812e0u,0xbfe45309u)));r3.yzw=nativeValue36.yzw;
vec4 nativeValue37=uintBitsToFloat(uvec4(greaterThanEqual((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x4e970a3du,0x4f50a3d7u,0x4f800000u))))*0xffffffffu);r5.xyzw=nativeValue37.xyzw;
vec4 nativeValue38=uintBitsToFloat((floatBitsToUint((r5).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r5.xyzw=nativeValue38.xyzw;
vec4 nativeValue39=((r5).yzwy)+((r5).xyzx);r5.xyz=nativeValue39.xyz;
vec4 nativeValue40=((r5).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r5.xyz=nativeValue40.xyz;
vec4 nativeValue41=((r5).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r5.xyz=nativeValue41.xyz;
vec4 nativeValue42=fract((r5).xyzx);r5.xyz=nativeValue42.xyz;
vec4 nativeValue43=((r3).yyzw)*((r5).xxyz);r3.yzw=nativeValue43.yzw;
vec4 nativeValue44=((r3).yyzy)+((r3).yyzy);r3.yz=nativeValue44.yz;
vec4 nativeValue45=((r3).zzzz)+((r3).yyyy);r3.y=nativeValue45.y;
vec4 nativeValue46=sourceSat(fma((r3).wwww,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r3).yyyy));r3.y=nativeValue46.y;
vec4 nativeValue47=fma((r3).yyyy,uintBitsToFloat(uvec4(0xc2200000u,0xc2200000u,0xc2200000u,0xc2200000u)),uintBitsToFloat(uvec4(0x42dc0000u,0x42dc0000u,0x42dc0000u,0x42dc0000u)));r3.y=nativeValue47.y;
vec4 nativeValue48=((r3).yyyy)*(uintBitsToFloat(uvec4(0x3c8ef998u,0x3c8ef998u,0x3c8ef998u,0x3c8ef998u)));r3.y=nativeValue48.y;
vec4 nativeValue49=((r3).xxxx)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r2.w=nativeValue49.w;
vec4 nativeValue50=fma((r0).wwww,uintBitsToFloat(uvec4(0x2fd47ae1u,0x2eb4f723u,0x300f0f0fu,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0x3ea73d19u,0xbf9e1e1du,0x00000000u)));r5.xyz=nativeValue50.xyz;
vec4 nativeValue51=uintBitsToFloat(uvec4(greaterThanEqual((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x4e800000u,0x4f547ae1u,0x4f800000u))))*0xffffffffu);r6.xyzw=nativeValue51.xyzw;
vec4 nativeValue52=uintBitsToFloat((floatBitsToUint((r6).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r6.xyzw=nativeValue52.xyzw;
vec4 nativeValue53=((r6).yzwy)+((r6).xyzx);r6.xyz=nativeValue53.xyz;
vec4 nativeValue54=((r6).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r6.xyz=nativeValue54.xyz;
vec4 nativeValue55=((r6).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r6.xyz=nativeValue55.xyz;
vec4 nativeValue56=fract((r6).xyzx);r6.xyz=nativeValue56.xyz;
vec4 nativeValue57=((r5).xyzx)*((r6).xyzx);r5.xyz=nativeValue57.xyz;
vec4 nativeValue58=((r5).xxxy)+((r5).xxxy);r3.zw=nativeValue58.zw;
vec4 nativeValue59=((r3).wwww)+((r3).zzzz);r0.w=nativeValue59.w;
vec4 nativeValue60=sourceSat(fma((r5).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r0).wwww));r0.w=nativeValue60.w;
vec4 nativeValue61=((r0).wwww)+(uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)));r1.w=nativeValue61.w;
vec4 nativeValue62=(uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)))+((C_cb10[0]).xxxx);r0.w=nativeValue62.w;
vec4 nativeValue63=intBitsToFloat(sourceFtoi((r0).wwww));r0.w=nativeValue63.w;
vec4 nativeValue64=((C_cb9[int(floatBitsToInt(r0).w)+32]).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).w)+32]).zxyz));r5.xyz=nativeValue64.xyz;
vec4 nativeValue65=fma(-((C_cb9[int(floatBitsToInt(r0).w)+32]).yzxy),(C_cb9[int(floatBitsToInt(r0).w)+32]).zxyz,-((r5).xyzx));r5.xyz=nativeValue65.xyz;
vec4 nativeValue66=vec4(dot((-((C_cb9[int(floatBitsToInt(r0).w)+32]).xyzx)).xyz,((C_cb9[int(floatBitsToInt(r0).w)+32]).xyzx).xyz));r3.z=nativeValue66.z;
vec4 nativeValue67=-((r3).zzzz);r6.w=nativeValue67.w;
vec4 nativeValue68=fma((C_cb9[int(floatBitsToInt(r0).w)+32]).wwww,(C_cb9[int(floatBitsToInt(r0).w)+32]).xyzx,(r5).xyzx);r6.xyz=nativeValue68.xyz;
vec4 nativeValue69=(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x3f800000u)))*((C_cb9[int(floatBitsToInt(r0).w)+32]).xyzw);r5.xyzw=nativeValue69.xyzw;
vec4 nativeValue70=fma((C_cb9[int(floatBitsToInt(r0).w)+32]).wwww,(r5).xyzw,(r6).xyzw);r5.xyzw=nativeValue70.xyzw;
vec4 nativeValue71=((r5).zxyy)*(uintBitsToFloat(uvec4(0x3f3504f3u,0x00000000u,0x00000000u,0x3f3504f3u)));r6.xyzw=nativeValue71.xyzw;
vec4 nativeValue72=fma(-((r5).yzxy),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f3504f3u,0x00000000u)),(r6).xyzx);r6.xyz=nativeValue72.xyz;
vec4 nativeValue73=-((r6).wwww);r7.w=nativeValue73.w;
vec4 nativeValue74=fma((r5).xyzx,uintBitsToFloat(uvec4(0x3f3504f4u,0x3f3504f4u,0x3f3504f4u,0x00000000u)),(r6).xyzx);r7.xyz=nativeValue74.xyz;
vec4 nativeValue75=fma((r5).wwww,uintBitsToFloat(uvec4(0x00000000u,0x3f3504f3u,0x00000000u,0x3f3504f4u)),(r7).xyzw);r5.xyzw=nativeValue75.xyzw;
vec4 nativeValue76=((r5).yzxy)*((C_cb9[int(floatBitsToInt(r0).w)+32]).zxyz);r6.xyz=nativeValue76.xyz;
vec4 nativeValue77=fma((C_cb9[int(floatBitsToInt(r0).w)+32]).yzxy,(r5).zxyz,-((r6).xyzx));r6.xyz=nativeValue77.xyz;
vec4 nativeValue78=vec4(dot(((C_cb9[int(floatBitsToInt(r0).w)+32]).xyzx).xyz,((r5).xyzx).xyz));r3.z=nativeValue78.z;
vec4 nativeValue79=-((r3).zzzz);r7.w=nativeValue79.w;
vec4 nativeValue80=fma((C_cb9[int(floatBitsToInt(r0).w)+32]).wwww,(r5).xyzx,(r6).xyzx);r7.xyz=nativeValue80.xyz;
vec4 nativeValue81=fma((r5).wwww,(C_cb9[int(floatBitsToInt(r0).w)+32]).xyzw,(r7).xyzw);r5.xyzw=nativeValue81.xyzw;
vec4 nativeValue82=fma((r3).xxxx,uintBitsToFloat(uvec4(0x2d23d70au,0x00000000u,0xaf800000u,0x00000000u)),uintBitsToFloat(uvec4(0x3c23d70au,0x00000000u,0x3f800000u,0x00000000u)));r3.xz=nativeValue82.xz;
vec4 nativeValue83=fma((r3).zzzz,uintBitsToFloat(uvec4(0xbd4ccccdu,0x00000000u,0xbecccccdu,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3e99999au,0x00000000u)));r6.xyz=nativeValue83.xyz;
vec4 nativeValue84=((r6).zxyz)*(-((C_cb9[int(floatBitsToInt(r0).w)+32]).yzxy));r7.xyz=nativeValue84.xyz;
vec4 nativeValue85=fma((r6).yzxy,-((C_cb9[int(floatBitsToInt(r0).w)+32]).zxyz),-((r7).xyzx));r7.xyz=nativeValue85.xyz;
vec4 nativeValue86=vec4(dot(((r6).xzxx).xy,(-((C_cb9[int(floatBitsToInt(r0).w)+32]).xzxx)).xy));r3.z=nativeValue86.z;
vec4 nativeValue87=-((r3).zzzz);r7.w=nativeValue87.w;
vec4 nativeValue88=((r6).xyzx)*((C_cb9[int(floatBitsToInt(r0).w)+32]).wwww);r6.xyz=nativeValue88.xyz;
vec4 nativeValue89=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r6.w=nativeValue89.w;
vec4 nativeValue90=((r6).xyzw)+((r7).xyzw);r6.xyzw=nativeValue90.xyzw;
vec4 nativeValue91=((r6).yzxy)*((C_cb9[int(floatBitsToInt(r0).w)+32]).zxyz);r7.xyz=nativeValue91.xyz;
vec4 nativeValue92=fma((C_cb9[int(floatBitsToInt(r0).w)+32]).yzxy,(r6).zxyz,-((r7).xyzx));r7.xyz=nativeValue92.xyz;
vec4 nativeValue93=fma((C_cb9[int(floatBitsToInt(r0).w)+32]).wwww,(r6).xyzx,(r7).xyzx);r6.xyz=nativeValue93.xyz;
vec4 nativeValue94=fma((r6).wwww,(C_cb9[int(floatBitsToInt(r0).w)+32]).xyzx,(r6).xyzx);r6.xyz=nativeValue94.xyz;
vec4 nativeValue95=((r6).xyzx)+((C_cb9[int(floatBitsToInt(r0).w)+0]).xyzx);r6.xyz=nativeValue95.xyz;
vec4 nativeValue96=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue96.z;
vec4 nativeValue97=vec4(floatBitsToUint((r0).zzzz));r0.z=nativeValue97.z;
vec4 nativeValue98=((r0).zzzz)*(uintBitsToFloat(uvec4(0x30c90fdbu,0x30c90fdbu,0x30c90fdbu,0x30c90fdbu)));r0.z=nativeValue98.z;
vec4 nativeAngle99=(r0).zzzz;
vec4 nativeValue99=sin(nativeAngle99);r7.x=nativeValue99.x;
vec4 nativeValue100=cos(nativeAngle99);r8.x=nativeValue100.x;
vec4 nativeValue101=((r3).xxxx)*((r7).xxxx);r7.y=nativeValue101.y;
vec4 nativeValue102=((r3).xxxx)*((r8).xxxx);r7.z=nativeValue102.z;
vec4 nativeAngle103=(r3).yyyy;
vec4 nativeValue103=sin(nativeAngle103);r3.x=nativeValue103.x;
vec4 nativeValue104=cos(nativeAngle103);r8.x=nativeValue104.x;
vec4 nativeValue105=vec4(dot(((r7).yzyy).xy,((r7).yzyy).xy));r0.z=nativeValue105.z;
vec4 nativeValue106=sqrt((r0).zzzz);r0.z=nativeValue106.z;
vec4 nativeValue107=sourceMax((r0).zzzz,uintBitsToFloat(uvec4(0x38d1b717u,0x38d1b717u,0x38d1b717u,0x38d1b717u)));r0.z=nativeValue107.z;
vec4 nativeValue108=((r7).yyyz)/((r0).zzzz);r0.zw=nativeValue108.zw;
vec4 nativeValue109=((r3).xxxx)*((r0).zzwz);r8.yz=nativeValue109.yz;
vec4 nativeValue110=((r8).xyzx)*(uintBitsToFloat(uvec4(0x3c23d70au,0x3c23d70au,0x3c23d70au,0x00000000u)));r3.xyz=nativeValue110.xyz;
vec4 nativeValue111=((C_cb9[int(floatBitsToInt(r0).y)+0]).zxyz)*((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy);r8.xyz=nativeValue111.xyz;
vec4 nativeValue112=fma((C_cb9[int(floatBitsToInt(r0).y)+0]).yzxy,(C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz,-((r8).xyzx));r8.xyz=nativeValue112.xyz;
vec4 nativeValue113=vec4(dot(((C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx).xyz,((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx).xyz));r0.z=nativeValue113.z;
vec4 nativeValue114=-((r0).zzzz);r8.w=nativeValue114.w;
vec4 nativeValue115=(C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx;r9.xyz=nativeValue115.xyz;
vec4 nativeValue116=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r9.w=nativeValue116.w;
vec4 nativeValue117=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r9).xyzw,(r8).xyzw);r8.xyzw=nativeValue117.xyzw;
vec4 nativeValue118=((r8).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz));r9.xyz=nativeValue118.xyz;
vec4 nativeValue119=fma(-((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy),(r8).zxyz,-((r9).xyzx));r9.xyz=nativeValue119.xyz;
vec4 nativeValue120=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r8).xyzx,(r9).xyzx);r8.xyz=nativeValue120.xyz;
vec4 nativeValue121=fma((r8).wwww,-((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx),(r8).xyzx);r8.xyz=nativeValue121.xyz;
vec4 nativeValue122=((r5).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz));r9.xyz=nativeValue122.xyz;
vec4 nativeValue123=fma(-((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy),(r5).zxyz,-((r9).xyzx));r9.xyz=nativeValue123.xyz;
vec4 nativeValue124=vec4(dot((-((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx)).xyz,((r5).xyzx).xyz));r0.z=nativeValue124.z;
vec4 nativeValue125=-((r0).zzzz);r10.w=nativeValue125.w;
vec4 nativeValue126=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r5).xyzx,(r9).xyzx);r10.xyz=nativeValue126.xyz;
vec4 nativeValue127=(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x3f800000u)))*((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzw);r9.xyzw=nativeValue127.xyzw;
vec4 nativeValue128=fma((r5).wwww,(r9).xyzw,(r10).xyzw);r5.xyzw=nativeValue128.xyzw;
vec4 nativeValue129=((r6).zxyz)*((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy);r9.xyz=nativeValue129.xyz;
vec4 nativeValue130=fma((r6).yzxy,(C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz,-((r9).xyzx));r9.xyz=nativeValue130.xyz;
vec4 nativeValue131=vec4(dot(((r6).xyzx).xyz,((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx).xyz));r0.z=nativeValue131.z;
vec4 nativeValue132=-((r0).zzzz);r9.w=nativeValue132.w;
vec4 nativeValue133=((r6).xyzx)*((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww);r6.xyz=nativeValue133.xyz;
vec4 nativeValue134=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r6.w=nativeValue134.w;
vec4 nativeValue135=((r6).xyzw)+((r9).xyzw);r6.xyzw=nativeValue135.xyzw;
vec4 nativeValue136=((r6).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz));r9.xyz=nativeValue136.xyz;
vec4 nativeValue137=fma(-((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy),(r6).zxyz,-((r9).xyzx));r9.xyz=nativeValue137.xyz;
vec4 nativeValue138=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r6).xyzx,(r9).xyzx);r6.xyz=nativeValue138.xyz;
vec4 nativeValue139=fma((r6).wwww,-((C_cb9[int(floatBitsToInt(r0).y)+32]).xxyz),(r6).xxyz);r0.yzw=nativeValue139.yzw;
vec4 nativeValue140=((r0).yyzw)+(-((r8).xxyz));r0.yzw=nativeValue140.yzw;
vec4 nativeValue141=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r7.xw=nativeValue141.xw;
vec4 nativeValue142=(-((r5).yzxy))*((r7).zwyz);r6.xyz=nativeValue142.xyz;
vec4 nativeValue143=fma((r7).yzwy,-((r5).zxyz),-((r6).xyzx));r6.xyz=nativeValue143.xyz;
vec4 nativeValue144=vec4(dot(((r7).yzyy).xy,(-((r5).yzyy)).xy));r3.w=nativeValue144.w;
vec4 nativeValue145=-((r3).wwww);r6.w=nativeValue145.w;
vec4 nativeValue146=fma((r5).wwww,(r7).xyzw,(r6).xyzw);r6.xyzw=nativeValue146.xyzw;
vec4 nativeValue147=((r5).zxyz)*((r6).yzxy);r7.xyz=nativeValue147.xyz;
vec4 nativeValue148=fma((r5).yzxy,(r6).zxyz,-((r7).xyzx));r7.xyz=nativeValue148.xyz;
vec4 nativeValue149=fma((r5).wwww,(r6).xyzx,(r7).xyzx);r6.xyz=nativeValue149.xyz;
vec4 nativeValue150=fma((r6).wwww,(r5).xyzx,(r6).xyzx);r6.xyz=nativeValue150.xyz;
vec4 nativeValue151=((r0).yzwy)+((r6).xyzx);r6.xyz=nativeValue151.xyz;
vec4 nativeValue152=((r3).zzxy)*(-((r5).yyzx));r0.yzw=nativeValue152.yzw;
vec4 nativeValue153=fma((r3).yzxy,-((r5).zxyz),-((r0).yzwy));r7.xyz=nativeValue153.xyz;
vec4 nativeValue154=vec4(dot(((r3).xyzx).xyz,(-((r5).xyzx)).xyz));r0.y=nativeValue154.y;
vec4 nativeValue155=-((r0).yyyy);r7.w=nativeValue155.w;
vec4 nativeValue156=((r3).xyzx)*((r5).wwww);r3.xyz=nativeValue156.xyz;
vec4 nativeValue157=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r3.w=nativeValue157.w;
vec4 nativeValue158=((r3).xyzw)+((r7).xyzw);r3.xyzw=nativeValue158.xyzw;
vec4 nativeValue159=((r3).yyzx)*((r5).zzxy);r0.yzw=nativeValue159.yzw;
vec4 nativeValue160=fma((r5).yyzx,(r3).zzxy,-((r0).yyzw));r0.yzw=nativeValue160.yzw;
vec4 nativeValue161=fma((r5).wwww,(r3).xxyz,(r0).yyzw);r0.yzw=nativeValue161.yzw;
vec4 nativeValue162=fma((r3).wwww,(r5).xyzx,(r0).yzwy);r3.xyz=nativeValue162.xyz;
vec4 nativeValue163=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000005u,0x00000005u,0x00000005u,0x00000005u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).xxxx));r0.x=nativeValue163.x;
vec4 nativeValue164=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r3.w=nativeValue164.w;
uint nativeUavAddress165=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress165<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress165]=(r3).xyzw;
vec4 nativeValue166=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r3.xyzw=nativeValue166.xyzw;
vec4 nativeValue167=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r6.w=nativeValue167.w;
uint nativeUavAddress168=(floatBitsToUint((r3).xxxx)).x;
if(nativeUavAddress168<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress168]=(r6).xyzw;
vec4 nativeValue169=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.xz=nativeValue169.xz;
uint nativeUavAddress170=(floatBitsToUint((r3).yyyy)).x;
if(nativeUavAddress170<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress170]=(r1).xyzw;
uint nativeUavAddress171=(floatBitsToUint((r3).zzzz)).x;
if(nativeUavAddress171<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress171]=(r2).xyzw;
vec4 nativeValue172=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r4.yzw=nativeValue172.yzw;
uint nativeUavAddress173=(floatBitsToUint((r3).wwww)).x;
if(nativeUavAddress173<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress173]=(r4).xyzw;
}
return;
}

void main(){d2SourceCompute();}
