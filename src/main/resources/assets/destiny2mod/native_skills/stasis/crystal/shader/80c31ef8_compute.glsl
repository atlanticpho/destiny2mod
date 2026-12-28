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
vec4 nativeValue42=((r3).zzzz)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r4.y=nativeValue42.y;
vec4 nativeValue43=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue43.z;
vec4 nativeValue44=vec4(floatBitsToUint((r0).zzzz));r3.z=nativeValue44.z;
vec4 nativeValue45=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue45.z;
vec4 nativeValue46=vec4(floatBitsToUint((r0).zzzz));r3.w=nativeValue46.w;
vec4 nativeValue47=((r3).zzzw)*(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x2f800000u,0x2f800000u)));r4.zw=nativeValue47.zw;
vec4 nativeValue48=((r0).wwww)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r2.y=nativeValue48.y;
vec4 nativeValue49=fma((r0).wwww,uintBitsToFloat(uvec4(0x2fde9bd0u,0x30132060u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0xbf3d37a0u,0xbfa640c0u,0x00000000u,0x00000000u)));r5.xy=nativeValue49.xy;
vec4 nativeValue50=uintBitsToFloat(uvec4(greaterThanEqual((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x4ed9999au,0x4f10a3d7u))))*0xffffffffu);r5.zw=nativeValue50.zw;
vec4 nativeValue51=mix(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x350637bdu,0x350637bdu)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f000008u,0x3f000008u)),notEqual(floatBitsToUint((r5).zzzw),uvec4(0u)));r5.zw=nativeValue51.zw;
vec4 nativeValue52=((r5).xyxx)*((r5).zwzz);r5.xy=nativeValue52.xy;
vec4 nativeValue53=sourceSat(fma((r5).xyxx,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x00000000u,0x00000000u))));r5.xy=nativeValue53.xy;
vec4 nativeValue54=fma((r5).xyxx,uintBitsToFloat(uvec4(0xc0400000u,0xc1200000u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x40c00000u,0x42a00000u,0x00000000u,0x00000000u)));r5.xy=nativeValue54.xy;
vec4 nativeValue55=((r5).yyyy)*(uintBitsToFloat(uvec4(0x3c8ef998u,0x3c8ef998u,0x3c8ef998u,0x3c8ef998u)));r0.w=nativeValue55.w;
vec4 nativeValue56=((r3).yyyy)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r2.w=nativeValue56.w;
vec4 nativeValue57=fma((r3).yyyy,uintBitsToFloat(uvec4(0x2f000000u,0x2f000000u,0x2f000000u,0x2f000000u)),uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r1.y=nativeValue57.y;
vec4 nativeValue58=(uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)))+((C_cb10[0]).xxxx);r3.y=nativeValue58.y;
vec4 nativeValue59=intBitsToFloat(sourceFtoi((r3).yyyy));r3.y=nativeValue59.y;
vec4 nativeValue60=((r3).xxxx)*(uintBitsToFloat(uvec4(0x00000000u,0x2f800000u,0x30a00000u,0x00000000u)));r5.yzw=nativeValue60.yzw;
vec4 nativeValue61=sourceSat((C_cb0[2]).zzzz);r3.x=nativeValue61.x;
vec4 nativeValue62=((r3).xxxx)*(uintBitsToFloat(uvec4(0x3e59df55u,0x3e59df55u,0x3e59df55u,0x3e59df55u)));r3.w=nativeValue62.w;
vec4 nativeValue63=fma((r3).xxxx,uintBitsToFloat(uvec4(0x3f81a249u,0x3f81a249u,0x3f81a249u,0x3f81a249u)),uintBitsToFloat(uvec4(0xbe66f199u,0xbe66f199u,0xbe66f199u,0xbe66f199u)));r6.x=nativeValue63.x;
vec4 nativeValue64=((r3).xxxx)*((r3).xxxx);r3.x=nativeValue64.x;
vec4 nativeValue65=sourceSat(fma((r6).xxxx,(r3).xxxx,(r3).wwww));r3.x=nativeValue65.x;
vec4 nativeValue66=((r3).xxxx)*((r5).zwwz);r6.xyz=nativeValue66.xyz;
vec4 nativeValue67=((r6).zzxx)*(-((C_cb9[int(floatBitsToInt(r3).y)+32]).zxyx));r7.xyzw=nativeValue67.xyzw;
vec4 nativeValue68=fma(-((r6).zxzz),-((C_cb9[int(floatBitsToInt(r3).y)+32]).yzxy),(r7).xyzx);r8.xyz=nativeValue68.xyz;
vec4 nativeValue69=-((r7).wwww);r8.w=nativeValue69.w;
vec4 nativeValue70=((r6).xyzx)*((C_cb9[int(floatBitsToInt(r3).y)+32]).wwww);r6.xyz=nativeValue70.xyz;
vec4 nativeValue71=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r6.w=nativeValue71.w;
vec4 nativeValue72=((r6).xyzw)+((r8).xyzw);r6.xyzw=nativeValue72.xyzw;
vec4 nativeValue73=((r6).yzxy)*((C_cb9[int(floatBitsToInt(r3).y)+32]).zxyz);r7.xyz=nativeValue73.xyz;
vec4 nativeValue74=fma((C_cb9[int(floatBitsToInt(r3).y)+32]).yzxy,(r6).zxyz,-((r7).xyzx));r7.xyz=nativeValue74.xyz;
vec4 nativeValue75=fma((C_cb9[int(floatBitsToInt(r3).y)+32]).wwww,(r6).xyzx,(r7).xyzx);r6.xyz=nativeValue75.xyz;
vec4 nativeValue76=fma((r6).wwww,(C_cb9[int(floatBitsToInt(r3).y)+32]).xyzx,(r6).xyzx);r6.xyz=nativeValue76.xyz;
vec4 nativeValue77=((r6).xyzx)+((C_cb9[int(floatBitsToInt(r3).y)+0]).xyzx);r6.xyz=nativeValue77.xyz;
vec4 nativeValue78=fma((r3).zzzz,uintBitsToFloat(uvec4(0x2e97b41cu,0x3066969au,0x2e3def85u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0xbf985ec4u,0x3f50841fu,0x00000000u)));r7.xyz=nativeValue78.xyz;
vec4 nativeValue79=uintBitsToFloat(uvec4(greaterThanEqual((r3).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x4eb851ecu,0x4f162fcfu,0x4f800000u))))*0xffffffffu);r8.xyzw=nativeValue79.xyzw;
vec4 nativeValue80=uintBitsToFloat((floatBitsToUint((r8).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r8.xyzw=nativeValue80.xyzw;
vec4 nativeValue81=((r8).yyzw)+((r8).xxyz);r3.xzw=nativeValue81.xzw;
vec4 nativeValue82=((r3).xxzw)+(uintBitsToFloat(uvec4(0x358637bdu,0x00000000u,0x358637bdu,0x358637bdu)));r3.xzw=nativeValue82.xzw;
vec4 nativeValue83=((r3).xxzw)*(uintBitsToFloat(uvec4(0x3f000000u,0x00000000u,0x3f000000u,0x3f000000u)));r3.xzw=nativeValue83.xzw;
vec4 nativeValue84=fract((r3).xxzw);r3.xzw=nativeValue84.xzw;
vec4 nativeValue85=((r7).xxyz)*((r3).xxzw);r3.xzw=nativeValue85.xzw;
vec4 nativeValue86=((r3).xxzx)+((r3).xxzx);r3.xz=nativeValue86.xz;
vec4 nativeValue87=((r3).zzzz)+((r3).xxxx);r3.x=nativeValue87.x;
vec4 nativeValue88=sourceSat(fma((r3).wwww,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r3).xxxx));r3.x=nativeValue88.x;
vec4 nativeValue89=fma((r3).xxxx,uintBitsToFloat(uvec4(0xbe4ccccdu,0xbe4ccccdu,0xbe4ccccdu,0xbe4ccccdu)),uintBitsToFloat(uvec4(0x3dcccccdu,0x3dcccccdu,0x3dcccccdu,0x3dcccccdu)));r7.z=nativeValue89.z;
vec4 nativeValue90=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue90.z;
vec4 nativeValue91=vec4(floatBitsToUint((r0).zzzz));r0.z=nativeValue91.z;
vec4 nativeValue92=((r0).zzzz)*(uintBitsToFloat(uvec4(0x30c90fdbu,0x30c90fdbu,0x30c90fdbu,0x30c90fdbu)));r0.z=nativeValue92.z;
vec4 nativeAngle93=(r0).zzzz;
vec4 nativeValue93=sin(nativeAngle93);r3.x=nativeValue93.x;
vec4 nativeValue94=cos(nativeAngle93);r8.x=nativeValue94.x;
vec4 nativeValue95=((r3).xxxx)*((C_cb0[3]).yyyy);r9.y=nativeValue95.y;
vec4 nativeValue96=((r8).xxxx)*((C_cb0[3]).yyyy);r9.z=nativeValue96.z;
vec4 nativeAngle97=(r0).wwww;
vec4 nativeValue97=sin(nativeAngle97);r3.x=nativeValue97.x;
vec4 nativeValue98=cos(nativeAngle97);r8.x=nativeValue98.x;
vec4 nativeValue99=vec4(dot(((r9).yzyy).xy,((r9).yzyy).xy));r0.z=nativeValue99.z;
vec4 nativeValue100=sqrt((r0).zzzz);r0.z=nativeValue100.z;
vec4 nativeValue101=sourceMax((r0).zzzz,uintBitsToFloat(uvec4(0x38d1b717u,0x38d1b717u,0x38d1b717u,0x38d1b717u)));r0.z=nativeValue101.z;
vec4 nativeValue102=((r9).yyyz)/((r0).zzzz);r0.zw=nativeValue102.zw;
vec4 nativeValue103=((r3).xxxx)*((r0).zzwz);r8.yz=nativeValue103.yz;
vec4 nativeValue104=((r5).xxxx)*((r8).xxyz);r3.xzw=nativeValue104.xzw;
vec4 nativeValue105=((C_cb9[int(floatBitsToInt(r0).y)+0]).zzxy)*((C_cb9[int(floatBitsToInt(r0).y)+32]).yyzx);r5.xzw=nativeValue105.xzw;
vec4 nativeValue106=fma((C_cb9[int(floatBitsToInt(r0).y)+0]).yzxy,(C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz,-((r5).xzwx));r8.xyz=nativeValue106.xyz;
vec4 nativeValue107=vec4(dot(((C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx).xyz,((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx).xyz));r0.z=nativeValue107.z;
vec4 nativeValue108=-((r0).zzzz);r8.w=nativeValue108.w;
vec4 nativeValue109=(C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx;r10.xyz=nativeValue109.xyz;
vec4 nativeValue110=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r10.w=nativeValue110.w;
vec4 nativeValue111=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r10).xyzw,(r8).xyzw);r8.xyzw=nativeValue111.xyzw;
vec4 nativeValue112=((r8).yyzx)*(-((C_cb9[int(floatBitsToInt(r0).y)+32]).zzxy));r5.xzw=nativeValue112.xzw;
vec4 nativeValue113=fma(-((C_cb9[int(floatBitsToInt(r0).y)+32]).yyzx),(r8).zzxy,-((r5).xxzw));r5.xzw=nativeValue113.xzw;
vec4 nativeValue114=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r8).xxyz,(r5).xxzw);r5.xzw=nativeValue114.xzw;
vec4 nativeValue115=fma((r8).wwww,-((C_cb9[int(floatBitsToInt(r0).y)+32]).xxyz),(r5).xxzw);r5.xzw=nativeValue115.xzw;
vec4 nativeValue116=((C_cb9[int(floatBitsToInt(r3).y)+32]).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz));r8.xyz=nativeValue116.xyz;
vec4 nativeValue117=fma(-((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy),(C_cb9[int(floatBitsToInt(r3).y)+32]).zxyz,-((r8).xyzx));r8.xyz=nativeValue117.xyz;
vec4 nativeValue118=vec4(dot((-((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx)).xyz,((C_cb9[int(floatBitsToInt(r3).y)+32]).xyzx).xyz));r0.z=nativeValue118.z;
vec4 nativeValue119=-((r0).zzzz);r10.w=nativeValue119.w;
vec4 nativeValue120=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(C_cb9[int(floatBitsToInt(r3).y)+32]).xyzx,(r8).xyzx);r10.xyz=nativeValue120.xyz;
vec4 nativeValue121=(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x3f800000u)))*((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzw);r8.xyzw=nativeValue121.xyzw;
vec4 nativeValue122=fma((C_cb9[int(floatBitsToInt(r3).y)+32]).wwww,(r8).xyzw,(r10).xyzw);r8.xyzw=nativeValue122.xyzw;
vec4 nativeValue123=((r6).zxyz)*((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy);r10.xyz=nativeValue123.xyz;
vec4 nativeValue124=fma((r6).yzxy,(C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz,-((r10).xyzx));r10.xyz=nativeValue124.xyz;
vec4 nativeValue125=vec4(dot(((r6).xyzx).xyz,((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx).xyz));r0.z=nativeValue125.z;
vec4 nativeValue126=-((r0).zzzz);r10.w=nativeValue126.w;
vec4 nativeValue127=((r6).xyzx)*((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww);r6.xyz=nativeValue127.xyz;
vec4 nativeValue128=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r6.w=nativeValue128.w;
vec4 nativeValue129=((r6).xyzw)+((r10).xyzw);r6.xyzw=nativeValue129.xyzw;
vec4 nativeValue130=((r6).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz));r10.xyz=nativeValue130.xyz;
vec4 nativeValue131=fma(-((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy),(r6).zxyz,-((r10).xyzx));r10.xyz=nativeValue131.xyz;
vec4 nativeValue132=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r6).xyzx,(r10).xyzx);r6.xyz=nativeValue132.xyz;
vec4 nativeValue133=fma((r6).wwww,-((C_cb9[int(floatBitsToInt(r0).y)+32]).xxyz),(r6).xxyz);r0.yzw=nativeValue133.yzw;
vec4 nativeValue134=((r0).yyzw)+(-((r5).xxzw));r0.yzw=nativeValue134.yzw;
vec4 nativeValue135=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r9.xw=nativeValue135.xw;
vec4 nativeValue136=(-((r8).yyzx))*((r9).zzwy);r5.xzw=nativeValue136.xzw;
vec4 nativeValue137=fma((r9).yzwy,-((r8).zxyz),-((r5).xzwx));r6.xyz=nativeValue137.xyz;
vec4 nativeValue138=vec4(dot(((r9).yzyy).xy,(-((r8).yzyy)).xy));r3.y=nativeValue138.y;
vec4 nativeValue139=-((r3).yyyy);r6.w=nativeValue139.w;
vec4 nativeValue140=fma((r8).wwww,(r9).xyzw,(r6).xyzw);r6.xyzw=nativeValue140.xyzw;
vec4 nativeValue141=((r6).yyzx)*((r8).zzxy);r5.xzw=nativeValue141.xzw;
vec4 nativeValue142=fma((r8).yyzx,(r6).zzxy,-((r5).xxzw));r5.xzw=nativeValue142.xzw;
vec4 nativeValue143=fma((r8).wwww,(r6).xxyz,(r5).xxzw);r5.xzw=nativeValue143.xzw;
vec4 nativeValue144=fma((r6).wwww,(r8).xxyz,(r5).xxzw);r5.xzw=nativeValue144.xzw;
vec4 nativeValue145=((r0).yzwy)+((r5).xzwx);r6.xyz=nativeValue145.xyz;
vec4 nativeValue146=((r3).wwxz)*(-((r8).yyzx));r0.yzw=nativeValue146.yzw;
vec4 nativeValue147=fma((r3).zwxz,-((r8).zxyz),-((r0).yzwy));r9.xyz=nativeValue147.xyz;
vec4 nativeValue148=vec4(dot(((r3).xzwx).xyz,(-((r8).xyzx)).xyz));r0.y=nativeValue148.y;
vec4 nativeValue149=-((r0).yyyy);r9.w=nativeValue149.w;
vec4 nativeValue150=((r3).xzwx)*((r8).wwww);r3.xyz=nativeValue150.xyz;
vec4 nativeValue151=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r3.w=nativeValue151.w;
vec4 nativeValue152=((r3).xyzw)+((r9).xyzw);r3.xyzw=nativeValue152.xyzw;
vec4 nativeValue153=((r3).yyzx)*((r8).zzxy);r0.yzw=nativeValue153.yzw;
vec4 nativeValue154=fma((r8).yyzx,(r3).zzxy,-((r0).yyzw));r0.yzw=nativeValue154.yzw;
vec4 nativeValue155=fma((r8).wwww,(r3).xxyz,(r0).yyzw);r0.yzw=nativeValue155.yzw;
vec4 nativeValue156=fma((r3).wwww,(r8).xyzx,(r0).yzwy);r3.xyz=nativeValue156.xyz;
vec4 nativeValue157=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000006u,0x00000006u,0x00000006u,0x00000006u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).xxxx));r0.x=nativeValue157.x;
vec4 nativeValue158=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r3.w=nativeValue158.w;
uint nativeUavAddress159=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress159<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress159]=(r3).xyzw;
vec4 nativeValue160=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r3.xyzw=nativeValue160.xyzw;
vec4 nativeValue161=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r6.w=nativeValue161.w;
uint nativeUavAddress162=(floatBitsToUint((r3).xxxx)).x;
if(nativeUavAddress162<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress162]=(r6).xyzw;
vec4 nativeValue163=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r7.xyw=nativeValue163.xyw;
uint nativeUavAddress164=(floatBitsToUint((r3).yyyy)).x;
if(nativeUavAddress164<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress164]=(r7).xyzw;
uint nativeUavAddress165=(floatBitsToUint((r3).zzzz)).x;
if(nativeUavAddress165<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress165]=(r1).xyzw;
vec4 nativeValue166=(r5).yyyy;r2.z=nativeValue166.z;
uint nativeUavAddress167=(floatBitsToUint((r3).wwww)).x;
if(nativeUavAddress167<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress167]=(r2).xyzw;
vec4 nativeValue168=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000005u,0x00000005u,0x00000005u,0x00000005u)))));r0.y=nativeValue168.y;
uint nativeUavAddress169=(floatBitsToUint((r0).yyyy)).x;
if(nativeUavAddress169<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress169]=(r4).xyzw;
}
return;
}

void main(){d2SourceCompute();}
