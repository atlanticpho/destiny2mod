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
vec4 r0,r1,r2,r3,r4,r5,r6,r7,r8,r9,r10,r11,r12;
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
vec4 nativeValue26=((r2).xxxx)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r2.z=nativeValue26.z;
vec4 nativeValue27=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue27.z;
vec4 nativeValue28=vec4(floatBitsToUint((r0).zzzz));r3.x=nativeValue28.x;
vec4 nativeValue29=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue29.z;
vec4 nativeValue30=vec4(floatBitsToUint((r0).zzzz));r3.y=nativeValue30.y;
vec4 nativeValue31=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue31.z;
vec4 nativeValue32=vec4(floatBitsToUint((r0).zzzz));r3.z=nativeValue32.z;
vec4 nativeValue33=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue33.z;
vec4 nativeValue34=vec4(floatBitsToUint((r0).zzzz));r3.w=nativeValue34.w;
vec4 nativeValue35=((r3).xxxx)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r2.w=nativeValue35.w;
vec4 nativeValue36=fma((r3).xxxx,uintBitsToFloat(uvec4(0x321c0000u,0x321c0000u,0x321c0000u,0x321c0000u)),uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r3.x=nativeValue36.x;
vec4 nativeValue37=((r3).yzwy)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x00000000u)));r4.xyz=nativeValue37.xyz;
vec4 nativeValue38=fma((r3).yyyy,uintBitsToFloat(uvec4(0x2efa5fa6u,0x30c55558u,0x2e4ccccdu,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0xc0a55558u,0x3d4ccccdu,0x00000000u)));r5.xyz=nativeValue38.xyz;
vec4 nativeValue39=uintBitsToFloat(uvec4(greaterThanEqual((r3).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x4f68f5c3u,0x4f800000u,0x00000000u))))*0xffffffffu);r6.xyz=nativeValue39.xyz;
vec4 nativeValue40=uintBitsToFloat((floatBitsToUint((r6).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r6.xyz=nativeValue40.xyz;
vec4 nativeValue41=((r6).yyyz)+((r6).xxxy);r3.yw=nativeValue41.yw;
vec4 nativeValue42=((r3).yyyw)+(uintBitsToFloat(uvec4(0x00000000u,0x358637bdu,0x00000000u,0x358637bdu)));r3.yw=nativeValue42.yw;
vec4 nativeValue43=((r3).yyyw)*(uintBitsToFloat(uvec4(0x00000000u,0x3f000000u,0x00000000u,0x3f000000u)));r3.yw=nativeValue43.yw;
vec4 nativeValue44=fract((r3).yyyw);r3.yw=nativeValue44.yw;
vec4 nativeValue45=((r5).xxxy)*((r3).yyyw);r3.yw=nativeValue45.yw;
vec4 nativeValue46=((r3).yyyw)*(uintBitsToFloat(uvec4(0x00000000u,0x40000000u,0x00000000u,0x40000000u)));r3.yw=nativeValue46.yw;
vec4 nativeValue47=((r3).wwww)+((r3).yyyy);r3.y=nativeValue47.y;
vec4 nativeValue48=sourceSat(((r3).yyyy)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu))));r3.y=nativeValue48.y;
vec4 nativeValue49=fma((r3).yyyy,uintBitsToFloat(uvec4(0x41f00000u,0x41f00000u,0x41f00000u,0x41f00000u)),uintBitsToFloat(uvec4(0x41200000u,0x41200000u,0x41200000u,0x41200000u)));r3.y=nativeValue49.y;
vec4 nativeValue50=((r3).yyyy)*(uintBitsToFloat(uvec4(0x3c8ef998u,0x3c8ef998u,0x3c8ef998u,0x3c8ef998u)));r3.y=nativeValue50.y;
vec4 nativeValue51=fma((r3).zzzz,uintBitsToFloat(uvec4(0x30a00000u,0x30a00000u,0x30a00000u,0x30a00000u)),uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r2.x=nativeValue51.x;
vec4 nativeValue52=(uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)))+((C_cb10[0]).xxxx);r3.z=nativeValue52.z;
vec4 nativeValue53=intBitsToFloat(sourceFtoi((r3).zzzz));r3.z=nativeValue53.z;
vec4 nativeValue54=((r0).wwww)*(uintBitsToFloat(uvec4(0x2f800000u,0x2ec104fau,0x00000000u,0x00000000u)));r5.xy=nativeValue54.xy;
vec4 nativeAngle55=(r5).yyyy;
vec4 nativeValue55=sin(nativeAngle55);r6.x=nativeValue55.x;
vec4 nativeValue56=cos(nativeAngle55);r7.x=nativeValue56.x;
vec4 nativeValue57=((r6).xxxx)*(uintBitsToFloat(uvec4(0x00000000u,0x3f800000u,0x00000000u,0x00000000u)));r6.xyz=nativeValue57.xyz;
vec4 nativeValue58=((C_cb9[int(floatBitsToInt(r3).z)+32]).yyzx)*(-((C_cb9[int(floatBitsToInt(r3).z)+32]).zzxy));r7.yzw=nativeValue58.yzw;
vec4 nativeValue59=fma(-((C_cb9[int(floatBitsToInt(r3).z)+32]).yyzx),(C_cb9[int(floatBitsToInt(r3).z)+32]).zzxy,-((r7).yyzw));r7.yzw=nativeValue59.yzw;
vec4 nativeValue60=vec4(dot((-((C_cb9[int(floatBitsToInt(r3).z)+32]).xyzx)).xyz,((C_cb9[int(floatBitsToInt(r3).z)+32]).xyzx).xyz));r0.w=nativeValue60.w;
vec4 nativeValue61=-((r0).wwww);r8.w=nativeValue61.w;
vec4 nativeValue62=fma((C_cb9[int(floatBitsToInt(r3).z)+32]).wwww,(C_cb9[int(floatBitsToInt(r3).z)+32]).xyzx,(r7).yzwy);r8.xyz=nativeValue62.xyz;
vec4 nativeValue63=(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x3f800000u)))*((C_cb9[int(floatBitsToInt(r3).z)+32]).xyzw);r9.xyzw=nativeValue63.xyzw;
vec4 nativeValue64=fma((C_cb9[int(floatBitsToInt(r3).z)+32]).wwww,(r9).xyzw,(r8).xyzw);r8.xyzw=nativeValue64.xyzw;
vec4 nativeValue65=((r6).yzzy)*((r8).zxyy);r9.xyzw=nativeValue65.xyzw;
vec4 nativeValue66=fma(-((r6).zzzy),(r8).yyzx,(r9).xxyz);r7.yzw=nativeValue66.yzw;
vec4 nativeValue67=-((r9).wwww);r9.w=nativeValue67.w;
vec4 nativeValue68=fma((r7).xxxx,(r8).xyzx,(r7).yzwy);r9.xyz=nativeValue68.xyz;
vec4 nativeValue69=(r7).xxxx;r6.w=nativeValue69.w;
vec4 nativeValue70=fma((r8).wwww,(r6).xyzw,(r9).xyzw);r6.xyzw=nativeValue70.xyzw;
vec4 nativeValue71=((r6).yzxy)*((C_cb9[int(floatBitsToInt(r3).z)+32]).zxyz);r7.xyz=nativeValue71.xyz;
vec4 nativeValue72=fma((C_cb9[int(floatBitsToInt(r3).z)+32]).yzxy,(r6).zxyz,-((r7).xyzx));r7.xyz=nativeValue72.xyz;
vec4 nativeValue73=vec4(dot(((C_cb9[int(floatBitsToInt(r3).z)+32]).xyzx).xyz,((r6).xyzx).xyz));r0.w=nativeValue73.w;
vec4 nativeValue74=-((r0).wwww);r8.w=nativeValue74.w;
vec4 nativeValue75=fma((C_cb9[int(floatBitsToInt(r3).z)+32]).wwww,(r6).xyzx,(r7).xyzx);r8.xyz=nativeValue75.xyz;
vec4 nativeValue76=fma((r6).wwww,(C_cb9[int(floatBitsToInt(r3).z)+32]).xyzw,(r8).xyzw);r6.xyzw=nativeValue76.xyzw;
vec4 nativeValue77=((r6).yzxy)*(uintBitsToFloat(uvec4(0x3e5c28f6u,0xbf400000u,0x80000000u,0x00000000u)));r7.xyz=nativeValue77.xyz;
vec4 nativeValue78=fma((r6).zxyz,uintBitsToFloat(uvec4(0x80000000u,0x3e5c28f6u,0xbf400000u,0x00000000u)),-((r7).xyzx));r7.xyz=nativeValue78.xyz;
vec4 nativeValue79=vec4(dot((uintBitsToFloat(uvec4(0x3f400000u,0xbe5c28f6u,0x00000000u,0x00000000u))).xy,(-((r6).xzxx)).xy));r0.w=nativeValue79.w;
vec4 nativeValue80=-((r0).wwww);r7.w=nativeValue80.w;
vec4 nativeValue81=fma((r6).wwww,uintBitsToFloat(uvec4(0x3f400000u,0x00000000u,0xbe5c28f6u,0x00000000u)),(r7).xyzw);r7.xyzw=nativeValue81.xyzw;
vec4 nativeValue82=((r6).zxyz)*((r7).yzxy);r8.xyz=nativeValue82.xyz;
vec4 nativeValue83=fma((r6).yzxy,(r7).zxyz,-((r8).xyzx));r8.xyz=nativeValue83.xyz;
vec4 nativeValue84=fma((r6).wwww,(r7).xyzx,(r8).xyzx);r7.xyz=nativeValue84.xyz;
vec4 nativeValue85=fma((r7).wwww,(r6).xyzx,(r7).xyzx);r7.xyz=nativeValue85.xyz;
vec4 nativeValue86=((r7).xyzx)+((C_cb9[int(floatBitsToInt(r3).z)+0]).xyzx);r7.xyz=nativeValue86.xyz;
vec4 nativeValue87=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue87.z;
vec4 nativeValue88=vec4(floatBitsToUint((r0).zzzz));r0.w=nativeValue88.w;
vec4 nativeValue89=((r0).wwww)*(uintBitsToFloat(uvec4(0x30c90fdbu,0x30c90fdbu,0x30c90fdbu,0x30c90fdbu)));r0.w=nativeValue89.w;
vec4 nativeAngle90=(r0).wwww;
vec4 nativeValue90=sin(nativeAngle90);r8.x=nativeValue90.x;
vec4 nativeValue91=cos(nativeAngle90);r9.x=nativeValue91.x;
vec4 nativeValue92=((r5).zzzz)*((r8).xxxx);r8.y=nativeValue92.y;
vec4 nativeValue93=((r5).zzzz)*((r9).xxxx);r8.z=nativeValue93.z;
vec4 nativeValue94=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue94.z;
vec4 nativeValue95=vec4(floatBitsToUint((r0).zzzz));r0.w=nativeValue95.w;
vec4 nativeValue96=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue96.z;
vec4 nativeValue97=vec4(floatBitsToUint((r0).zzzz));r0.z=nativeValue97.z;
vec4 nativeValue98=((r3).yyyy)*((r0).zzzz);r0.z=nativeValue98.z;
vec4 nativeValue99=((r0).zzzw)*(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x2f800000u,0x30c90fdbu)));r0.zw=nativeValue99.zw;
vec4 nativeAngle100=(r0).zzzz;
vec4 nativeValue100=sin(nativeAngle100);r9.x=nativeValue100.x;
vec4 nativeValue101=cos(nativeAngle100);r10.x=nativeValue101.x;
vec4 nativeAngle102=(r0).wwww;
vec4 nativeValue102=sin(nativeAngle102);r11.x=nativeValue102.x;
vec4 nativeValue103=cos(nativeAngle102);r12.x=nativeValue103.x;
vec4 nativeValue104=((r9).xxxx)*((r11).xxxx);r10.y=nativeValue104.y;
vec4 nativeValue105=((r9).xxxx)*((r12).xxxx);r10.z=nativeValue105.z;
vec4 nativeValue106=((r3).xxxx)*((r10).xyzx);r3.xyz=nativeValue106.xyz;
vec4 nativeValue107=((C_cb9[int(floatBitsToInt(r0).y)+0]).zzxy)*((C_cb9[int(floatBitsToInt(r0).y)+32]).yyzx);r5.yzw=nativeValue107.yzw;
vec4 nativeValue108=fma((C_cb9[int(floatBitsToInt(r0).y)+0]).yzxy,(C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz,-((r5).yzwy));r9.xyz=nativeValue108.xyz;
vec4 nativeValue109=vec4(dot(((C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx).xyz,((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx).xyz));r0.z=nativeValue109.z;
vec4 nativeValue110=-((r0).zzzz);r9.w=nativeValue110.w;
vec4 nativeValue111=(C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx;r10.xyz=nativeValue111.xyz;
vec4 nativeValue112=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r10.w=nativeValue112.w;
vec4 nativeValue113=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r10).xyzw,(r9).xyzw);r9.xyzw=nativeValue113.xyzw;
vec4 nativeValue114=((r9).yyzx)*(-((C_cb9[int(floatBitsToInt(r0).y)+32]).zzxy));r5.yzw=nativeValue114.yzw;
vec4 nativeValue115=fma(-((C_cb9[int(floatBitsToInt(r0).y)+32]).yyzx),(r9).zzxy,-((r5).yyzw));r5.yzw=nativeValue115.yzw;
vec4 nativeValue116=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r9).xxyz,(r5).yyzw);r5.yzw=nativeValue116.yzw;
vec4 nativeValue117=fma((r9).wwww,-((C_cb9[int(floatBitsToInt(r0).y)+32]).xxyz),(r5).yyzw);r5.yzw=nativeValue117.yzw;
vec4 nativeValue118=((r6).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz));r9.xyz=nativeValue118.xyz;
vec4 nativeValue119=fma(-((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy),(r6).zxyz,-((r9).xyzx));r9.xyz=nativeValue119.xyz;
vec4 nativeValue120=vec4(dot((-((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx)).xyz,((r6).xyzx).xyz));r0.z=nativeValue120.z;
vec4 nativeValue121=-((r0).zzzz);r10.w=nativeValue121.w;
vec4 nativeValue122=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r6).xyzx,(r9).xyzx);r10.xyz=nativeValue122.xyz;
vec4 nativeValue123=(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x3f800000u)))*((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzw);r9.xyzw=nativeValue123.xyzw;
vec4 nativeValue124=fma((r6).wwww,(r9).xyzw,(r10).xyzw);r6.xyzw=nativeValue124.xyzw;
vec4 nativeValue125=((r7).zxyz)*((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy);r9.xyz=nativeValue125.xyz;
vec4 nativeValue126=fma((r7).yzxy,(C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz,-((r9).xyzx));r9.xyz=nativeValue126.xyz;
vec4 nativeValue127=vec4(dot(((r7).xyzx).xyz,((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx).xyz));r0.z=nativeValue127.z;
vec4 nativeValue128=-((r0).zzzz);r9.w=nativeValue128.w;
vec4 nativeValue129=((r7).xyzx)*((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww);r7.xyz=nativeValue129.xyz;
vec4 nativeValue130=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r7.w=nativeValue130.w;
vec4 nativeValue131=((r7).xyzw)+((r9).xyzw);r7.xyzw=nativeValue131.xyzw;
vec4 nativeValue132=((r7).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz));r9.xyz=nativeValue132.xyz;
vec4 nativeValue133=fma(-((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy),(r7).zxyz,-((r9).xyzx));r9.xyz=nativeValue133.xyz;
vec4 nativeValue134=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r7).xyzx,(r9).xyzx);r7.xyz=nativeValue134.xyz;
vec4 nativeValue135=fma((r7).wwww,-((C_cb9[int(floatBitsToInt(r0).y)+32]).xxyz),(r7).xxyz);r0.yzw=nativeValue135.yzw;
vec4 nativeValue136=((r0).yyzw)+(-((r5).yyzw));r0.yzw=nativeValue136.yzw;
vec4 nativeValue137=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r8.xw=nativeValue137.xw;
vec4 nativeValue138=(-((r6).yyzx))*((r8).zzwy);r5.yzw=nativeValue138.yzw;
vec4 nativeValue139=fma((r8).yzwy,-((r6).zxyz),-((r5).yzwy));r7.xyz=nativeValue139.xyz;
vec4 nativeValue140=vec4(dot(((r8).yzyy).xy,(-((r6).yzyy)).xy));r3.w=nativeValue140.w;
vec4 nativeValue141=-((r3).wwww);r7.w=nativeValue141.w;
vec4 nativeValue142=fma((r6).wwww,(r8).xyzw,(r7).xyzw);r7.xyzw=nativeValue142.xyzw;
vec4 nativeValue143=((r6).zzxy)*((r7).yyzx);r5.yzw=nativeValue143.yzw;
vec4 nativeValue144=fma((r6).yyzx,(r7).zzxy,-((r5).yyzw));r5.yzw=nativeValue144.yzw;
vec4 nativeValue145=fma((r6).wwww,(r7).xxyz,(r5).yyzw);r5.yzw=nativeValue145.yzw;
vec4 nativeValue146=fma((r7).wwww,(r6).xxyz,(r5).yyzw);r5.yzw=nativeValue146.yzw;
vec4 nativeValue147=((r0).yzwy)+((r5).yzwy);r7.xyz=nativeValue147.xyz;
vec4 nativeValue148=((r3).zzxy)*(-((r6).yyzx));r0.yzw=nativeValue148.yzw;
vec4 nativeValue149=fma((r3).yzxy,-((r6).zxyz),-((r0).yzwy));r8.xyz=nativeValue149.xyz;
vec4 nativeValue150=vec4(dot(((r3).xyzx).xyz,(-((r6).xyzx)).xyz));r0.y=nativeValue150.y;
vec4 nativeValue151=-((r0).yyyy);r8.w=nativeValue151.w;
vec4 nativeValue152=((r3).xyzx)*((r6).wwww);r3.xyz=nativeValue152.xyz;
vec4 nativeValue153=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r3.w=nativeValue153.w;
vec4 nativeValue154=((r3).xyzw)+((r8).xyzw);r3.xyzw=nativeValue154.xyzw;
vec4 nativeValue155=((r3).yyzx)*((r6).zzxy);r0.yzw=nativeValue155.yzw;
vec4 nativeValue156=fma((r6).yyzx,(r3).zzxy,-((r0).yyzw));r0.yzw=nativeValue156.yzw;
vec4 nativeValue157=fma((r6).wwww,(r3).xxyz,(r0).yyzw);r0.yzw=nativeValue157.yzw;
vec4 nativeValue158=fma((r3).wwww,(r6).xyzx,(r0).yzwy);r3.xyz=nativeValue158.xyz;
vec4 nativeValue159=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000005u,0x00000005u,0x00000005u,0x00000005u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).xxxx));r0.x=nativeValue159.x;
vec4 nativeValue160=uintBitsToFloat(uvec4(0x47c35000u,0x47c35000u,0x47c35000u,0x47c35000u));r3.w=nativeValue160.w;
uint nativeUavAddress161=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress161<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress161]=(r3).xyzw;
vec4 nativeValue162=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r3.xyzw=nativeValue162.xyzw;
vec4 nativeValue163=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r7.w=nativeValue163.w;
uint nativeUavAddress164=(floatBitsToUint((r3).xxxx)).x;
if(nativeUavAddress164<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress164]=(r7).xyzw;
vec4 nativeValue165=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.xyz=nativeValue165.xyz;
uint nativeUavAddress166=(floatBitsToUint((r3).yyyy)).x;
if(nativeUavAddress166<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress166]=(r1).xyzw;
vec4 nativeValue167=(r5).xxxx;r2.y=nativeValue167.y;
uint nativeUavAddress168=(floatBitsToUint((r3).zzzz)).x;
if(nativeUavAddress168<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress168]=(r2).xyzw;
vec4 nativeValue169=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r4.w=nativeValue169.w;
uint nativeUavAddress170=(floatBitsToUint((r3).wwww)).x;
if(nativeUavAddress170<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress170]=(r4).xyzw;
}
return;
}

void main(){d2SourceCompute();}
