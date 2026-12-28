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
vec4 nativeValue10=((r0).zzzz)+((C_cb0[19]).xxxx);r1.x=nativeValue10.x;
vec4 nativeValue11=((r1).xxxx)+((C_cb0[21]).xxxx);r0.z=nativeValue11.z;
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
vec4 nativeValue24=((r0).wwww)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r1.z=nativeValue24.z;
vec4 nativeValue25=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue25.z;
vec4 nativeValue26=vec4(floatBitsToUint((r0).zzzz));r0.w=nativeValue26.w;
vec4 nativeValue27=((r0).wwww)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r1.w=nativeValue27.w;
vec4 nativeValue28=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue28.z;
vec4 nativeValue29=vec4(floatBitsToUint((r0).zzzz));r0.w=nativeValue29.w;
vec4 nativeValue30=((r0).wwww)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r2.x=nativeValue30.x;
vec4 nativeValue31=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue31.z;
vec4 nativeValue32=vec4(floatBitsToUint((r0).zzzz));r0.w=nativeValue32.w;
vec4 nativeValue33=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue33.z;
vec4 nativeValue34=vec4(floatBitsToUint((r0).zzzz));r3.x=nativeValue34.x;
vec4 nativeValue35=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue35.z;
vec4 nativeValue36=vec4(floatBitsToUint((r0).zzzz));r3.y=nativeValue36.y;
vec4 nativeValue37=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue37.z;
vec4 nativeValue38=vec4(floatBitsToUint((r0).zzzz));r3.z=nativeValue38.z;
vec4 nativeValue39=((r3).zzzz)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r4.x=nativeValue39.x;
vec4 nativeValue40=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue40.z;
vec4 nativeValue41=vec4(floatBitsToUint((r0).zzzz));r3.z=nativeValue41.z;
vec4 nativeValue42=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue42.z;
vec4 nativeValue43=vec4(floatBitsToUint((r0).zzzz));r3.w=nativeValue43.w;
vec4 nativeValue44=((r0).wwww)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r2.y=nativeValue44.y;
vec4 nativeValue45=fma((r0).wwww,uintBitsToFloat(uvec4(0x2fde9bd0u,0x30132060u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0xbf3d37a0u,0xbfa640c0u,0x00000000u,0x00000000u)));r5.xy=nativeValue45.xy;
vec4 nativeValue46=uintBitsToFloat(uvec4(greaterThanEqual((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x4ed9999au,0x4f10a3d7u))))*0xffffffffu);r5.zw=nativeValue46.zw;
vec4 nativeValue47=mix(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x350637bdu,0x350637bdu)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f000008u,0x3f000008u)),notEqual(floatBitsToUint((r5).zzzw),uvec4(0u)));r5.zw=nativeValue47.zw;
vec4 nativeValue48=((r5).xyxx)*((r5).zwzz);r5.xy=nativeValue48.xy;
vec4 nativeValue49=sourceSat(fma((r5).xyxx,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x00000000u,0x00000000u))));r5.xy=nativeValue49.xy;
vec4 nativeValue50=fma((r5).xyxx,uintBitsToFloat(uvec4(0xc0000000u,0xc1200000u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x40400000u,0x42a00000u,0x00000000u,0x00000000u)));r5.xy=nativeValue50.xy;
vec4 nativeValue51=((r5).yyyy)*(uintBitsToFloat(uvec4(0x3c8ef998u,0x3c8ef998u,0x3c8ef998u,0x3c8ef998u)));r0.w=nativeValue51.w;
vec4 nativeValue52=((r3).yyyy)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r2.w=nativeValue52.w;
vec4 nativeValue53=fma((r3).yyyy,uintBitsToFloat(uvec4(0x2f000000u,0x2f000000u,0x2f000000u,0x2f000000u)),uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r1.y=nativeValue53.y;
vec4 nativeValue54=(uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)))+((C_cb10[0]).xxxx);r3.y=nativeValue54.y;
vec4 nativeValue55=intBitsToFloat(sourceFtoi((r3).yyyy));r3.y=nativeValue55.y;
vec4 nativeValue56=((r3).xxxx)*(uintBitsToFloat(uvec4(0x00000000u,0x2f800000u,0x00000000u,0x00000000u)));r5.yzw=nativeValue56.yzw;
vec4 nativeValue57=sourceSat((C_cb0[2]).zzzz);r3.x=nativeValue57.x;
vec4 nativeValue58=fma((r3).xxxx,uintBitsToFloat(uvec4(0xbf81a249u,0xc033332fu,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x40340453u,0x3f800000u,0x00000000u,0x00000000u)));r6.xy=nativeValue58.xy;
vec4 nativeValue59=((r3).xxxx)*((r3).xxxx);r3.x=nativeValue59.x;
vec4 nativeValue60=sourceSat(fma((r6).xxxx,(r3).xxxx,(r6).yyyy));r3.x=nativeValue60.x;
vec4 nativeValue61=((r3).xxxx)*((r5).yzwy);r6.xyz=nativeValue61.xyz;
vec4 nativeValue62=((r6).zzxx)*(-((C_cb9[int(floatBitsToInt(r3).y)+32]).zxyx));r7.xyzw=nativeValue62.xyzw;
vec4 nativeValue63=fma(-((r6).zxzz),-((C_cb9[int(floatBitsToInt(r3).y)+32]).yzxy),(r7).xyzx);r8.xyz=nativeValue63.xyz;
vec4 nativeValue64=-((r7).wwww);r8.w=nativeValue64.w;
vec4 nativeValue65=((r6).xyzx)*((C_cb9[int(floatBitsToInt(r3).y)+32]).wwww);r6.xyz=nativeValue65.xyz;
vec4 nativeValue66=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r6.w=nativeValue66.w;
vec4 nativeValue67=((r6).xyzw)+((r8).xyzw);r6.xyzw=nativeValue67.xyzw;
vec4 nativeValue68=((r6).yzxy)*((C_cb9[int(floatBitsToInt(r3).y)+32]).zxyz);r7.xyz=nativeValue68.xyz;
vec4 nativeValue69=fma((C_cb9[int(floatBitsToInt(r3).y)+32]).yzxy,(r6).zxyz,-((r7).xyzx));r7.xyz=nativeValue69.xyz;
vec4 nativeValue70=fma((C_cb9[int(floatBitsToInt(r3).y)+32]).wwww,(r6).xyzx,(r7).xyzx);r6.xyz=nativeValue70.xyz;
vec4 nativeValue71=fma((r6).wwww,(C_cb9[int(floatBitsToInt(r3).y)+32]).xyzx,(r6).xyzx);r6.xyz=nativeValue71.xyz;
vec4 nativeValue72=((r6).xyzx)+((C_cb9[int(floatBitsToInt(r3).y)+0]).xyzx);r6.xyz=nativeValue72.xyz;
vec4 nativeValue73=((r3).zzwz)*(uintBitsToFloat(uvec4(0x00000000u,0x2f800000u,0x2f800000u,0x00000000u)));r4.yz=nativeValue73.yz;
vec4 nativeValue74=fma((r3).zzzz,uintBitsToFloat(uvec4(0x2e97b41cu,0x3066969au,0x2e3def85u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0xbf985ec4u,0x3f50841fu,0x00000000u)));r7.xyz=nativeValue74.xyz;
vec4 nativeValue75=uintBitsToFloat(uvec4(greaterThanEqual((r3).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x4eb851ecu,0x4f162fcfu,0x4f800000u))))*0xffffffffu);r8.xyzw=nativeValue75.xyzw;
vec4 nativeValue76=uintBitsToFloat((floatBitsToUint((r8).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r8.xyzw=nativeValue76.xyzw;
vec4 nativeValue77=((r8).yyzw)+((r8).xxyz);r3.xzw=nativeValue77.xzw;
vec4 nativeValue78=((r3).xxzw)+(uintBitsToFloat(uvec4(0x358637bdu,0x00000000u,0x358637bdu,0x358637bdu)));r3.xzw=nativeValue78.xzw;
vec4 nativeValue79=((r3).xxzw)*(uintBitsToFloat(uvec4(0x3f000000u,0x00000000u,0x3f000000u,0x3f000000u)));r3.xzw=nativeValue79.xzw;
vec4 nativeValue80=fract((r3).xxzw);r3.xzw=nativeValue80.xzw;
vec4 nativeValue81=((r7).xxyz)*((r3).xxzw);r3.xzw=nativeValue81.xzw;
vec4 nativeValue82=((r3).xxzx)+((r3).xxzx);r3.xz=nativeValue82.xz;
vec4 nativeValue83=((r3).zzzz)+((r3).xxxx);r3.x=nativeValue83.x;
vec4 nativeValue84=sourceSat(fma((r3).wwww,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r3).xxxx));r3.x=nativeValue84.x;
vec4 nativeValue85=fma((r3).xxxx,uintBitsToFloat(uvec4(0xbe4ccccdu,0xbe4ccccdu,0xbe4ccccdu,0xbe4ccccdu)),uintBitsToFloat(uvec4(0x3dcccccdu,0x3dcccccdu,0x3dcccccdu,0x3dcccccdu)));r7.z=nativeValue85.z;
vec4 nativeValue86=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue86.z;
vec4 nativeValue87=vec4(floatBitsToUint((r0).zzzz));r0.z=nativeValue87.z;
vec4 nativeValue88=((r0).zzzz)*(uintBitsToFloat(uvec4(0x30c90fdbu,0x30c90fdbu,0x30c90fdbu,0x30c90fdbu)));r0.z=nativeValue88.z;
vec4 nativeAngle89=(r0).zzzz;
vec4 nativeValue89=sin(nativeAngle89);r3.x=nativeValue89.x;
vec4 nativeValue90=cos(nativeAngle89);r8.x=nativeValue90.x;
vec4 nativeValue91=((r3).xxxx)*((C_cb0[3]).yyyy);r9.y=nativeValue91.y;
vec4 nativeValue92=((r8).xxxx)*((C_cb0[3]).yyyy);r9.z=nativeValue92.z;
vec4 nativeAngle93=(r0).wwww;
vec4 nativeValue93=sin(nativeAngle93);r3.x=nativeValue93.x;
vec4 nativeValue94=cos(nativeAngle93);r8.x=nativeValue94.x;
vec4 nativeValue95=vec4(dot(((r9).yzyy).xy,((r9).yzyy).xy));r0.z=nativeValue95.z;
vec4 nativeValue96=sqrt((r0).zzzz);r0.z=nativeValue96.z;
vec4 nativeValue97=sourceMax((r0).zzzz,uintBitsToFloat(uvec4(0x38d1b717u,0x38d1b717u,0x38d1b717u,0x38d1b717u)));r0.z=nativeValue97.z;
vec4 nativeValue98=((r9).yyyz)/((r0).zzzz);r0.zw=nativeValue98.zw;
vec4 nativeValue99=((r3).xxxx)*((r0).zzwz);r8.yz=nativeValue99.yz;
vec4 nativeValue100=((r5).xxxx)*((r8).xxyz);r3.xzw=nativeValue100.xzw;
vec4 nativeValue101=((C_cb9[int(floatBitsToInt(r0).y)+0]).zzxy)*((C_cb9[int(floatBitsToInt(r0).y)+32]).yyzx);r5.xzw=nativeValue101.xzw;
vec4 nativeValue102=fma((C_cb9[int(floatBitsToInt(r0).y)+0]).yzxy,(C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz,-((r5).xzwx));r8.xyz=nativeValue102.xyz;
vec4 nativeValue103=vec4(dot(((C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx).xyz,((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx).xyz));r0.z=nativeValue103.z;
vec4 nativeValue104=-((r0).zzzz);r8.w=nativeValue104.w;
vec4 nativeValue105=(C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx;r10.xyz=nativeValue105.xyz;
vec4 nativeValue106=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r10.w=nativeValue106.w;
vec4 nativeValue107=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r10).xyzw,(r8).xyzw);r8.xyzw=nativeValue107.xyzw;
vec4 nativeValue108=((r8).yyzx)*(-((C_cb9[int(floatBitsToInt(r0).y)+32]).zzxy));r5.xzw=nativeValue108.xzw;
vec4 nativeValue109=fma(-((C_cb9[int(floatBitsToInt(r0).y)+32]).yyzx),(r8).zzxy,-((r5).xxzw));r5.xzw=nativeValue109.xzw;
vec4 nativeValue110=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r8).xxyz,(r5).xxzw);r5.xzw=nativeValue110.xzw;
vec4 nativeValue111=fma((r8).wwww,-((C_cb9[int(floatBitsToInt(r0).y)+32]).xxyz),(r5).xxzw);r5.xzw=nativeValue111.xzw;
vec4 nativeValue112=((C_cb9[int(floatBitsToInt(r3).y)+32]).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz));r8.xyz=nativeValue112.xyz;
vec4 nativeValue113=fma(-((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy),(C_cb9[int(floatBitsToInt(r3).y)+32]).zxyz,-((r8).xyzx));r8.xyz=nativeValue113.xyz;
vec4 nativeValue114=vec4(dot((-((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx)).xyz,((C_cb9[int(floatBitsToInt(r3).y)+32]).xyzx).xyz));r0.z=nativeValue114.z;
vec4 nativeValue115=-((r0).zzzz);r10.w=nativeValue115.w;
vec4 nativeValue116=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(C_cb9[int(floatBitsToInt(r3).y)+32]).xyzx,(r8).xyzx);r10.xyz=nativeValue116.xyz;
vec4 nativeValue117=(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x3f800000u)))*((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzw);r8.xyzw=nativeValue117.xyzw;
vec4 nativeValue118=fma((C_cb9[int(floatBitsToInt(r3).y)+32]).wwww,(r8).xyzw,(r10).xyzw);r8.xyzw=nativeValue118.xyzw;
vec4 nativeValue119=((r6).zxyz)*((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy);r10.xyz=nativeValue119.xyz;
vec4 nativeValue120=fma((r6).yzxy,(C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz,-((r10).xyzx));r10.xyz=nativeValue120.xyz;
vec4 nativeValue121=vec4(dot(((r6).xyzx).xyz,((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx).xyz));r0.z=nativeValue121.z;
vec4 nativeValue122=-((r0).zzzz);r10.w=nativeValue122.w;
vec4 nativeValue123=((r6).xyzx)*((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww);r6.xyz=nativeValue123.xyz;
vec4 nativeValue124=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r6.w=nativeValue124.w;
vec4 nativeValue125=((r6).xyzw)+((r10).xyzw);r6.xyzw=nativeValue125.xyzw;
vec4 nativeValue126=((r6).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz));r10.xyz=nativeValue126.xyz;
vec4 nativeValue127=fma(-((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy),(r6).zxyz,-((r10).xyzx));r10.xyz=nativeValue127.xyz;
vec4 nativeValue128=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r6).xyzx,(r10).xyzx);r6.xyz=nativeValue128.xyz;
vec4 nativeValue129=fma((r6).wwww,-((C_cb9[int(floatBitsToInt(r0).y)+32]).xxyz),(r6).xxyz);r0.yzw=nativeValue129.yzw;
vec4 nativeValue130=((r0).yyzw)+(-((r5).xxzw));r0.yzw=nativeValue130.yzw;
vec4 nativeValue131=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r9.xw=nativeValue131.xw;
vec4 nativeValue132=(-((r8).yyzx))*((r9).zzwy);r5.xzw=nativeValue132.xzw;
vec4 nativeValue133=fma((r9).yzwy,-((r8).zxyz),-((r5).xzwx));r6.xyz=nativeValue133.xyz;
vec4 nativeValue134=vec4(dot(((r9).yzyy).xy,(-((r8).yzyy)).xy));r3.y=nativeValue134.y;
vec4 nativeValue135=-((r3).yyyy);r6.w=nativeValue135.w;
vec4 nativeValue136=fma((r8).wwww,(r9).xyzw,(r6).xyzw);r6.xyzw=nativeValue136.xyzw;
vec4 nativeValue137=((r6).yyzx)*((r8).zzxy);r5.xzw=nativeValue137.xzw;
vec4 nativeValue138=fma((r8).yyzx,(r6).zzxy,-((r5).xxzw));r5.xzw=nativeValue138.xzw;
vec4 nativeValue139=fma((r8).wwww,(r6).xxyz,(r5).xxzw);r5.xzw=nativeValue139.xzw;
vec4 nativeValue140=fma((r6).wwww,(r8).xxyz,(r5).xxzw);r5.xzw=nativeValue140.xzw;
vec4 nativeValue141=((r0).yzwy)+((r5).xzwx);r6.xyz=nativeValue141.xyz;
vec4 nativeValue142=((r3).wwxz)*(-((r8).yyzx));r0.yzw=nativeValue142.yzw;
vec4 nativeValue143=fma((r3).zwxz,-((r8).zxyz),-((r0).yzwy));r9.xyz=nativeValue143.xyz;
vec4 nativeValue144=vec4(dot(((r3).xzwx).xyz,(-((r8).xyzx)).xyz));r0.y=nativeValue144.y;
vec4 nativeValue145=-((r0).yyyy);r9.w=nativeValue145.w;
vec4 nativeValue146=((r3).xzwx)*((r8).wwww);r3.xyz=nativeValue146.xyz;
vec4 nativeValue147=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r3.w=nativeValue147.w;
vec4 nativeValue148=((r3).xyzw)+((r9).xyzw);r3.xyzw=nativeValue148.xyzw;
vec4 nativeValue149=((r3).yyzx)*((r8).zzxy);r0.yzw=nativeValue149.yzw;
vec4 nativeValue150=fma((r8).yyzx,(r3).zzxy,-((r0).yyzw));r0.yzw=nativeValue150.yzw;
vec4 nativeValue151=fma((r8).wwww,(r3).xxyz,(r0).yyzw);r0.yzw=nativeValue151.yzw;
vec4 nativeValue152=fma((r3).wwww,(r8).xyzx,(r0).yzwy);r3.xyz=nativeValue152.xyz;
vec4 nativeValue153=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000006u,0x00000006u,0x00000006u,0x00000006u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).xxxx));r0.x=nativeValue153.x;
vec4 nativeValue154=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r3.w=nativeValue154.w;
uint nativeUavAddress155=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress155<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress155]=(r3).xyzw;
vec4 nativeValue156=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r3.xyzw=nativeValue156.xyzw;
vec4 nativeValue157=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r6.w=nativeValue157.w;
uint nativeUavAddress158=(floatBitsToUint((r3).xxxx)).x;
if(nativeUavAddress158<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress158]=(r6).xyzw;
vec4 nativeValue159=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r7.xyw=nativeValue159.xyw;
uint nativeUavAddress160=(floatBitsToUint((r3).yyyy)).x;
if(nativeUavAddress160<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress160]=(r7).xyzw;
uint nativeUavAddress161=(floatBitsToUint((r3).zzzz)).x;
if(nativeUavAddress161<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress161]=(r1).xyzw;
vec4 nativeValue162=(r5).yyyy;r2.z=nativeValue162.z;
uint nativeUavAddress163=(floatBitsToUint((r3).wwww)).x;
if(nativeUavAddress163<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress163]=(r2).xyzw;
vec4 nativeValue164=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000005u,0x00000005u,0x00000005u,0x00000005u)))));r0.y=nativeValue164.y;
vec4 nativeValue165=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r4.w=nativeValue165.w;
uint nativeUavAddress166=(floatBitsToUint((r0).yyyy)).x;
if(nativeUavAddress166<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress166]=(r4).xyzw;
}
return;
}

void main(){d2SourceCompute();}
