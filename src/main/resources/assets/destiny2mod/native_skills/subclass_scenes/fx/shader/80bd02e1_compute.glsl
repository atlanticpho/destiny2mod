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
vec4 nativeValue24=((r0).wwww)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r1.w=nativeValue24.w;
vec4 nativeValue25=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue25.z;
vec4 nativeValue26=vec4(floatBitsToUint((r0).zzzz));r0.w=nativeValue26.w;
vec4 nativeValue27=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue27.z;
vec4 nativeValue28=vec4(floatBitsToUint((r0).zzzz));r2.x=nativeValue28.x;
vec4 nativeValue29=((r2).xxxx)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r2.y=nativeValue29.y;
vec4 nativeValue30=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue30.z;
vec4 nativeValue31=vec4(floatBitsToUint((r0).zzzz));r3.x=nativeValue31.x;
vec4 nativeValue32=((r0).wwww)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r2.x=nativeValue32.x;
vec4 nativeValue33=fma((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x2ea84ad8u,0x3018df40u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0xbfa379d9u,0x00000000u)));r3.yz=nativeValue33.yz;
vec4 nativeValue34=uintBitsToFloat(uvec4(greaterThanEqual((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x4f1eb852u,0x4f740da2u,0x4f800000u))))*0xffffffffu);r4.xyzw=nativeValue34.xyzw;
vec4 nativeValue35=uintBitsToFloat((floatBitsToUint((r4).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r4.xyzw=nativeValue35.xyzw;
vec4 nativeValue36=((r4).yzwy)+((r4).xyzx);r4.xyz=nativeValue36.xyz;
vec4 nativeValue37=((r4).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r4.xyz=nativeValue37.xyz;
vec4 nativeValue38=((r4).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r4.xyz=nativeValue38.xyz;
vec4 nativeValue39=fract((r4).xyzx);r4.xyz=nativeValue39.xyz;
vec4 nativeValue40=((r3).yyzy)*((r4).xxyx);r3.yz=nativeValue40.yz;
vec4 nativeValue41=((r3).yyzy)+((r3).yyzy);r3.yz=nativeValue41.yz;
vec4 nativeValue42=((r3).zzzz)+((r3).yyyy);r3.y=nativeValue42.y;
vec4 nativeValue43=sourceSat(fma((r4).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r3).yyyy));r3.y=nativeValue43.y;
vec4 nativeValue44=fma((r3).yyyy,uintBitsToFloat(uvec4(0x3ee66667u,0x3ee66667u,0x3ee66667u,0x3ee66667u)),uintBitsToFloat(uvec4(0x3dcccccdu,0x3dcccccdu,0x3dcccccdu,0x3dcccccdu)));r3.y=nativeValue44.y;
vec4 nativeValue45=((r3).xxxx)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r2.z=nativeValue45.z;
vec4 nativeValue46=fma((r3).xxxx,uintBitsToFloat(uvec4(0xaf800000u,0x00000000u,0x2d23d70au,0x00000000u)),uintBitsToFloat(uvec4(0x3f800000u,0x00000000u,0x3c23d70au,0x00000000u)));r3.xz=nativeValue46.xz;
vec4 nativeValue47=vec4(dot(((r3).yyyy).xy,((r3).xxxx).xy));r3.y=nativeValue47.y;
vec4 nativeValue48=fma((r0).wwww,uintBitsToFloat(uvec4(0x2fa70d06u,0x2e44ec63u,0x30322984u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0x3ea812e0u,0xbfe45309u,0x00000000u)));r4.xyz=nativeValue48.xyz;
vec4 nativeValue49=uintBitsToFloat(uvec4(greaterThanEqual((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x4e970a3du,0x4f50a3d7u,0x4f800000u))))*0xffffffffu);r5.xyzw=nativeValue49.xyzw;
vec4 nativeValue50=uintBitsToFloat((floatBitsToUint((r5).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r5.xyzw=nativeValue50.xyzw;
vec4 nativeValue51=((r5).yzwy)+((r5).xyzx);r5.xyz=nativeValue51.xyz;
vec4 nativeValue52=((r5).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r5.xyz=nativeValue52.xyz;
vec4 nativeValue53=((r5).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r5.xyz=nativeValue53.xyz;
vec4 nativeValue54=fract((r5).xyzx);r5.xyz=nativeValue54.xyz;
vec4 nativeValue55=((r4).xyzx)*((r5).xyzx);r4.xyz=nativeValue55.xyz;
vec4 nativeValue56=((r4).xyxx)+((r4).xyxx);r4.xy=nativeValue56.xy;
vec4 nativeValue57=((r4).yyyy)+((r4).xxxx);r0.w=nativeValue57.w;
vec4 nativeValue58=sourceSat(fma((r4).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r0).wwww));r0.w=nativeValue58.w;
vec4 nativeValue59=fma((r0).wwww,uintBitsToFloat(uvec4(0xc2200000u,0xc2200000u,0xc2200000u,0xc2200000u)),uintBitsToFloat(uvec4(0x42dc0000u,0x42dc0000u,0x42dc0000u,0x42dc0000u)));r0.w=nativeValue59.w;
vec4 nativeValue60=(uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)))+((C_cb10[0]).xxxx);r3.w=nativeValue60.w;
vec4 nativeValue61=intBitsToFloat(sourceFtoi((r3).wwww));r3.w=nativeValue61.w;
vec4 nativeValue62=((C_cb9[int(floatBitsToInt(r3).w)+32]).yzxy)*(-((C_cb9[int(floatBitsToInt(r3).w)+32]).zxyz));r4.xyz=nativeValue62.xyz;
vec4 nativeValue63=fma(-((C_cb9[int(floatBitsToInt(r3).w)+32]).yzxy),(C_cb9[int(floatBitsToInt(r3).w)+32]).zxyz,-((r4).xyzx));r4.xyz=nativeValue63.xyz;
vec4 nativeValue64=vec4(dot((-((C_cb9[int(floatBitsToInt(r3).w)+32]).xyzx)).xyz,((C_cb9[int(floatBitsToInt(r3).w)+32]).xyzx).xyz));r4.w=nativeValue64.w;
vec4 nativeValue65=-((r4).wwww);r5.w=nativeValue65.w;
vec4 nativeValue66=fma((C_cb9[int(floatBitsToInt(r3).w)+32]).wwww,(C_cb9[int(floatBitsToInt(r3).w)+32]).xyzx,(r4).xyzx);r5.xyz=nativeValue66.xyz;
vec4 nativeValue67=(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x3f800000u)))*((C_cb9[int(floatBitsToInt(r3).w)+32]).xyzw);r4.xyzw=nativeValue67.xyzw;
vec4 nativeValue68=fma((C_cb9[int(floatBitsToInt(r3).w)+32]).wwww,(r4).xyzw,(r5).xyzw);r4.xyzw=nativeValue68.xyzw;
vec4 nativeValue69=((r4).zxyy)*(uintBitsToFloat(uvec4(0x3f3504f3u,0x00000000u,0x00000000u,0x3f3504f3u)));r5.xyzw=nativeValue69.xyzw;
vec4 nativeValue70=fma(-((r4).yzxy),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f3504f3u,0x00000000u)),(r5).xyzx);r5.xyz=nativeValue70.xyz;
vec4 nativeValue71=-((r5).wwww);r6.w=nativeValue71.w;
vec4 nativeValue72=fma((r4).xyzx,uintBitsToFloat(uvec4(0x3f3504f4u,0x3f3504f4u,0x3f3504f4u,0x00000000u)),(r5).xyzx);r6.xyz=nativeValue72.xyz;
vec4 nativeValue73=fma((r4).wwww,uintBitsToFloat(uvec4(0x00000000u,0x3f3504f3u,0x00000000u,0x3f3504f4u)),(r6).xyzw);r4.xyzw=nativeValue73.xyzw;
vec4 nativeValue74=((r4).yzxy)*((C_cb9[int(floatBitsToInt(r3).w)+32]).zxyz);r5.xyz=nativeValue74.xyz;
vec4 nativeValue75=fma((C_cb9[int(floatBitsToInt(r3).w)+32]).yzxy,(r4).zxyz,-((r5).xyzx));r5.xyz=nativeValue75.xyz;
vec4 nativeValue76=vec4(dot(((C_cb9[int(floatBitsToInt(r3).w)+32]).xyzx).xyz,((r4).xyzx).xyz));r5.w=nativeValue76.w;
vec4 nativeValue77=-((r5).wwww);r6.w=nativeValue77.w;
vec4 nativeValue78=fma((C_cb9[int(floatBitsToInt(r3).w)+32]).wwww,(r4).xyzx,(r5).xyzx);r6.xyz=nativeValue78.xyz;
vec4 nativeValue79=fma((r4).wwww,(C_cb9[int(floatBitsToInt(r3).w)+32]).xyzw,(r6).xyzw);r4.xyzw=nativeValue79.xyzw;
vec4 nativeValue80=fma((r3).xxxx,uintBitsToFloat(uvec4(0xba83126fu,0x00000000u,0xbe99999au,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3e99999au,0x00000000u)));r5.xyz=nativeValue80.xyz;
vec4 nativeValue81=((r5).zxyz)*(-((C_cb9[int(floatBitsToInt(r3).w)+32]).yzxy));r6.xyz=nativeValue81.xyz;
vec4 nativeValue82=fma((r5).yzxy,-((C_cb9[int(floatBitsToInt(r3).w)+32]).zxyz),-((r6).xyzx));r6.xyz=nativeValue82.xyz;
vec4 nativeValue83=vec4(dot(((r5).xzxx).xy,(-((C_cb9[int(floatBitsToInt(r3).w)+32]).xzxx)).xy));r3.x=nativeValue83.x;
vec4 nativeValue84=-((r3).xxxx);r6.w=nativeValue84.w;
vec4 nativeValue85=((r5).xyzx)*((C_cb9[int(floatBitsToInt(r3).w)+32]).wwww);r5.xyz=nativeValue85.xyz;
vec4 nativeValue86=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r5.w=nativeValue86.w;
vec4 nativeValue87=((r5).xyzw)+((r6).xyzw);r5.xyzw=nativeValue87.xyzw;
vec4 nativeValue88=((r5).yzxy)*((C_cb9[int(floatBitsToInt(r3).w)+32]).zxyz);r6.xyz=nativeValue88.xyz;
vec4 nativeValue89=fma((C_cb9[int(floatBitsToInt(r3).w)+32]).yzxy,(r5).zxyz,-((r6).xyzx));r6.xyz=nativeValue89.xyz;
vec4 nativeValue90=fma((C_cb9[int(floatBitsToInt(r3).w)+32]).wwww,(r5).xyzx,(r6).xyzx);r5.xyz=nativeValue90.xyz;
vec4 nativeValue91=fma((r5).wwww,(C_cb9[int(floatBitsToInt(r3).w)+32]).xyzx,(r5).xyzx);r5.xyz=nativeValue91.xyz;
vec4 nativeValue92=((r5).xyzx)+((C_cb9[int(floatBitsToInt(r3).w)+0]).xyzx);r5.xyz=nativeValue92.xyz;
vec4 nativeValue93=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue93.z;
vec4 nativeValue94=vec4(floatBitsToUint((r0).zzzz));r0.z=nativeValue94.z;
vec4 nativeValue95=((r0).zzzw)*(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x30c90fdbu,0x3c8ef998u)));r0.zw=nativeValue95.zw;
vec4 nativeAngle96=(r0).zzzz;
vec4 nativeValue96=sin(nativeAngle96);r3.x=nativeValue96.x;
vec4 nativeValue97=cos(nativeAngle96);r6.x=nativeValue97.x;
vec4 nativeValue98=((r3).zzzz)*((r3).xxxx);r7.y=nativeValue98.y;
vec4 nativeValue99=((r3).zzzz)*((r6).xxxx);r7.z=nativeValue99.z;
vec4 nativeAngle100=(r0).wwww;
vec4 nativeValue100=sin(nativeAngle100);r3.x=nativeValue100.x;
vec4 nativeValue101=cos(nativeAngle100);r6.x=nativeValue101.x;
vec4 nativeValue102=vec4(dot(((r7).yzyy).xy,((r7).yzyy).xy));r0.z=nativeValue102.z;
vec4 nativeValue103=sqrt((r0).zzzz);r0.z=nativeValue103.z;
vec4 nativeValue104=sourceMax((r0).zzzz,uintBitsToFloat(uvec4(0x38d1b717u,0x38d1b717u,0x38d1b717u,0x38d1b717u)));r0.z=nativeValue104.z;
vec4 nativeValue105=((r7).yyyz)/((r0).zzzz);r0.zw=nativeValue105.zw;
vec4 nativeValue106=((r3).xxxx)*((r0).zzwz);r6.yz=nativeValue106.yz;
vec4 nativeValue107=((r3).yyyy)*((r6).xyzx);r3.xyz=nativeValue107.xyz;
vec4 nativeValue108=((C_cb9[int(floatBitsToInt(r0).y)+0]).zxyz)*((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy);r6.xyz=nativeValue108.xyz;
vec4 nativeValue109=fma((C_cb9[int(floatBitsToInt(r0).y)+0]).yzxy,(C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz,-((r6).xyzx));r6.xyz=nativeValue109.xyz;
vec4 nativeValue110=vec4(dot(((C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx).xyz,((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx).xyz));r0.z=nativeValue110.z;
vec4 nativeValue111=-((r0).zzzz);r6.w=nativeValue111.w;
vec4 nativeValue112=(C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx;r8.xyz=nativeValue112.xyz;
vec4 nativeValue113=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r8.w=nativeValue113.w;
vec4 nativeValue114=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r8).xyzw,(r6).xyzw);r6.xyzw=nativeValue114.xyzw;
vec4 nativeValue115=((r6).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz));r8.xyz=nativeValue115.xyz;
vec4 nativeValue116=fma(-((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy),(r6).zxyz,-((r8).xyzx));r8.xyz=nativeValue116.xyz;
vec4 nativeValue117=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r6).xyzx,(r8).xyzx);r6.xyz=nativeValue117.xyz;
vec4 nativeValue118=fma((r6).wwww,-((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx),(r6).xyzx);r6.xyz=nativeValue118.xyz;
vec4 nativeValue119=((r4).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz));r8.xyz=nativeValue119.xyz;
vec4 nativeValue120=fma(-((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy),(r4).zxyz,-((r8).xyzx));r8.xyz=nativeValue120.xyz;
vec4 nativeValue121=vec4(dot((-((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx)).xyz,((r4).xyzx).xyz));r0.z=nativeValue121.z;
vec4 nativeValue122=-((r0).zzzz);r9.w=nativeValue122.w;
vec4 nativeValue123=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r4).xyzx,(r8).xyzx);r9.xyz=nativeValue123.xyz;
vec4 nativeValue124=(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x3f800000u)))*((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzw);r8.xyzw=nativeValue124.xyzw;
vec4 nativeValue125=fma((r4).wwww,(r8).xyzw,(r9).xyzw);r4.xyzw=nativeValue125.xyzw;
vec4 nativeValue126=((r5).zxyz)*((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy);r8.xyz=nativeValue126.xyz;
vec4 nativeValue127=fma((r5).yzxy,(C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz,-((r8).xyzx));r8.xyz=nativeValue127.xyz;
vec4 nativeValue128=vec4(dot(((r5).xyzx).xyz,((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx).xyz));r0.z=nativeValue128.z;
vec4 nativeValue129=-((r0).zzzz);r8.w=nativeValue129.w;
vec4 nativeValue130=((r5).xyzx)*((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww);r5.xyz=nativeValue130.xyz;
vec4 nativeValue131=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r5.w=nativeValue131.w;
vec4 nativeValue132=((r5).xyzw)+((r8).xyzw);r5.xyzw=nativeValue132.xyzw;
vec4 nativeValue133=((r5).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz));r8.xyz=nativeValue133.xyz;
vec4 nativeValue134=fma(-((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy),(r5).zxyz,-((r8).xyzx));r8.xyz=nativeValue134.xyz;
vec4 nativeValue135=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r5).xyzx,(r8).xyzx);r5.xyz=nativeValue135.xyz;
vec4 nativeValue136=fma((r5).wwww,-((C_cb9[int(floatBitsToInt(r0).y)+32]).xxyz),(r5).xxyz);r0.yzw=nativeValue136.yzw;
vec4 nativeValue137=((r0).yyzw)+(-((r6).xxyz));r0.yzw=nativeValue137.yzw;
vec4 nativeValue138=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r7.xw=nativeValue138.xw;
vec4 nativeValue139=(-((r4).yzxy))*((r7).zwyz);r5.xyz=nativeValue139.xyz;
vec4 nativeValue140=fma((r7).yzwy,-((r4).zxyz),-((r5).xyzx));r5.xyz=nativeValue140.xyz;
vec4 nativeValue141=vec4(dot(((r7).yzyy).xy,(-((r4).yzyy)).xy));r3.w=nativeValue141.w;
vec4 nativeValue142=-((r3).wwww);r5.w=nativeValue142.w;
vec4 nativeValue143=fma((r4).wwww,(r7).xyzw,(r5).xyzw);r5.xyzw=nativeValue143.xyzw;
vec4 nativeValue144=((r4).zxyz)*((r5).yzxy);r6.xyz=nativeValue144.xyz;
vec4 nativeValue145=fma((r4).yzxy,(r5).zxyz,-((r6).xyzx));r6.xyz=nativeValue145.xyz;
vec4 nativeValue146=fma((r4).wwww,(r5).xyzx,(r6).xyzx);r5.xyz=nativeValue146.xyz;
vec4 nativeValue147=fma((r5).wwww,(r4).xyzx,(r5).xyzx);r5.xyz=nativeValue147.xyz;
vec4 nativeValue148=((r0).yzwy)+((r5).xyzx);r5.xyz=nativeValue148.xyz;
vec4 nativeValue149=((r3).zzxy)*(-((r4).yyzx));r0.yzw=nativeValue149.yzw;
vec4 nativeValue150=fma((r3).yzxy,-((r4).zxyz),-((r0).yzwy));r6.xyz=nativeValue150.xyz;
vec4 nativeValue151=vec4(dot(((r3).xyzx).xyz,(-((r4).xyzx)).xyz));r0.y=nativeValue151.y;
vec4 nativeValue152=-((r0).yyyy);r6.w=nativeValue152.w;
vec4 nativeValue153=((r3).xyzx)*((r4).wwww);r3.xyz=nativeValue153.xyz;
vec4 nativeValue154=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r3.w=nativeValue154.w;
vec4 nativeValue155=((r3).xyzw)+((r6).xyzw);r3.xyzw=nativeValue155.xyzw;
vec4 nativeValue156=((r3).yyzx)*((r4).zzxy);r0.yzw=nativeValue156.yzw;
vec4 nativeValue157=fma((r4).yyzx,(r3).zzxy,-((r0).yyzw));r0.yzw=nativeValue157.yzw;
vec4 nativeValue158=fma((r4).wwww,(r3).xxyz,(r0).yyzw);r0.yzw=nativeValue158.yzw;
vec4 nativeValue159=fma((r3).wwww,(r4).xyzx,(r0).yzwy);r3.xyz=nativeValue159.xyz;
vec4 nativeValue160=uintBitsToFloat((floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx))<<(floatBitsToUint(uintBitsToFloat(uvec4(0x00000002u,0x00000002u,0x00000002u,0x00000002u)))&uvec4(31u)));r0.y=nativeValue160.y;
vec4 nativeValue161=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint((r0).xxxx)));r0.x=nativeValue161.x;
vec4 nativeValue162=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r3.w=nativeValue162.w;
uint nativeUavAddress163=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress163<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress163]=(r3).xyzw;
vec4 nativeValue164=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000001u,0x00000002u,0x00000003u)))));r0.yzw=nativeValue164.yzw;
vec4 nativeValue165=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r5.w=nativeValue165.w;
uint nativeUavAddress166=(floatBitsToUint((r0).yyyy)).x;
if(nativeUavAddress166<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress166]=(r5).xyzw;
vec4 nativeValue167=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.xz=nativeValue167.xz;
uint nativeUavAddress168=(floatBitsToUint((r0).zzzz)).x;
if(nativeUavAddress168<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress168]=(r1).xyzw;
vec4 nativeValue169=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.w=nativeValue169.w;
uint nativeUavAddress170=(floatBitsToUint((r0).wwww)).x;
if(nativeUavAddress170<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress170]=(r2).xyzw;
}
return;
}

void main(){d2SourceCompute();}
