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
vec4 nativeValue24=((r0).wwww)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r2.y=nativeValue24.y;
vec4 nativeValue25=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue25.z;
vec4 nativeValue26=vec4(floatBitsToUint((r0).zzzz));r0.w=nativeValue26.w;
vec4 nativeValue27=((r0).wwww)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r2.z=nativeValue27.z;
vec4 nativeValue28=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue28.z;
vec4 nativeValue29=vec4(floatBitsToUint((r0).zzzz));r0.w=nativeValue29.w;
vec4 nativeValue30=((r0).wwww)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r2.w=nativeValue30.w;
vec4 nativeValue31=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue31.z;
vec4 nativeValue32=vec4(floatBitsToUint((r0).zzzz));r0.w=nativeValue32.w;
vec4 nativeValue33=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue33.z;
vec4 nativeValue34=vec4(floatBitsToUint((r0).zzzz));r3.x=nativeValue34.x;
vec4 nativeValue35=((r3).xxxx)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r3.y=nativeValue35.y;
vec4 nativeValue36=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue36.z;
vec4 nativeValue37=vec4(floatBitsToUint((r0).zzzz));r4.x=nativeValue37.x;
vec4 nativeValue38=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue38.z;
vec4 nativeValue39=vec4(floatBitsToUint((r0).zzzz));r4.y=nativeValue39.y;
vec4 nativeValue40=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue40.z;
vec4 nativeValue41=vec4(floatBitsToUint((r0).zzzz));r4.z=nativeValue41.z;
vec4 nativeValue42=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue42.z;
vec4 nativeValue43=vec4(floatBitsToUint((r0).zzzz));r4.w=nativeValue43.w;
vec4 nativeValue44=((r4).xxxx)*(uintBitsToFloat(uvec4(0x2f800000u,0x302f286bu,0x00000000u,0x00000000u)));r5.xy=nativeValue44.xy;
vec4 nativeValue45=fma((r4).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x2f4eead9u,0x2e81bac3u)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0xc022e322u,0x3ebc8a59u)));r5.zw=nativeValue45.zw;
vec4 nativeValue46=((r5).xxxx)*((r5).xxxx);r6.x=nativeValue46.x;
vec4 nativeValue47=((r5).wwww)*((r6).xxxx);r5.w=nativeValue47.w;
vec4 nativeValue48=sourceSat(fma((r5).zzzz,(r6).xxxx,(r5).yyyy));r5.y=nativeValue48.y;
vec4 nativeValue49=fma((r5).yyyy,uintBitsToFloat(uvec4(0xc1500000u,0xc1500000u,0xc1500000u,0xc1500000u)),uintBitsToFloat(uvec4(0x41700000u,0x41700000u,0x41700000u,0x41700000u)));r5.y=nativeValue49.y;
vec4 nativeValue50=((r4).yyyy)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r3.w=nativeValue50.w;
vec4 nativeValue51=fma((r4).yyyy,uintBitsToFloat(uvec4(0x3974898du,0x3974898du,0x3974898du,0x3974898du)),uintBitsToFloat(uvec4(0xc85c1565u,0xc85c1565u,0xc85c1565u,0xc85c1565u)));r5.z=nativeValue51.z;
vec4 nativeValue52=uintBitsToFloat(uvec4(greaterThanEqual((r4).yyyy,uintBitsToFloat(uvec4(0x4e666666u,0x4e6666aau,0x4f800000u,0x00000000u))))*0xffffffffu);r6.xyz=nativeValue52.xyz;
vec4 nativeValue53=uintBitsToFloat((floatBitsToUint((r6).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r6.xyz=nativeValue53.xyz;
vec4 nativeValue54=((r6).yzyy)+((r6).xyxx);r6.xy=nativeValue54.xy;
vec4 nativeValue55=((r6).xyxx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x00000000u,0x00000000u)));r6.xy=nativeValue55.xy;
vec4 nativeValue56=((r6).xyxx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x00000000u,0x00000000u)));r6.xy=nativeValue56.xy;
vec4 nativeValue57=fract((r6).xxyx);r6.yz=nativeValue57.yz;
vec4 nativeValue58=((r5).zzzz)*((r6).yyyy);r6.x=nativeValue58.x;
vec4 nativeValue59=((r6).xzxx)+((r6).xzxx);r6.xy=nativeValue59.xy;
vec4 nativeValue60=sourceSat(((r6).yyyy)+((r6).xxxx));r4.y=nativeValue60.y;
vec4 nativeValue61=fma((r4).yyyy,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r4.y=nativeValue61.y;
vec4 nativeValue62=((r4).yyyy)*((r5).yyyy);r4.y=nativeValue62.y;
vec4 nativeValue63=fma((r4).xxxx,uintBitsToFloat(uvec4(0x2ec1bac3u,0x2ec1bac3u,0x2ec1bac3u,0x2ec1bac3u)),(r5).wwww);r4.x=nativeValue63.x;
vec4 nativeValue64=fma((r4).xxxx,uintBitsToFloat(uvec4(0xc1980000u,0xc1980000u,0xc1980000u,0xc1980000u)),uintBitsToFloat(uvec4(0x41a00000u,0x41a00000u,0x41a00000u,0x41a00000u)));r4.x=nativeValue64.x;
vec4 nativeValue65=((r4).xxxx)*(uintBitsToFloat(uvec4(0x3c8ef998u,0x3c8ef998u,0x3c8ef998u,0x3c8ef998u)));r4.x=nativeValue65.x;
vec4 nativeValue66=((r0).wwww)*(uintBitsToFloat(uvec4(0x2f800000u,0x00000000u,0x2eb2120eu,0x00000000u)));r3.xz=nativeValue66.xz;
vec4 nativeValue67=fma((r0).wwww,uintBitsToFloat(uvec4(0x2fa200dau,0x2fa200dau,0x2fa200dau,0x2fa200dau)),uintBitsToFloat(uvec4(0xbf1d0abbu,0xbf1d0abbu,0xbf1d0abbu,0xbf1d0abbu)));r5.y=nativeValue67.y;
vec4 nativeValue68=((r3).xxxx)*((r3).xxxx);r5.z=nativeValue68.z;
vec4 nativeValue69=fma((r5).yyyy,(r5).zzzz,(r3).zzzz);r5.y=nativeValue69.y;
vec4 nativeValue70=sourceMax((r5).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r5.y=nativeValue70.y;
vec4 nativeValue71=fma((r5).yyyy,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)),uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r5.y=nativeValue71.y;
vec4 nativeValue72=((r5).xxxx)*((r5).yyyy);r5.y=nativeValue72.y;
vec4 nativeValue73=((r4).zzwz)*(uintBitsToFloat(uvec4(0x2f800000u,0x00000000u,0x2f800000u,0x00000000u)));r6.xz=nativeValue73.xz;
vec4 nativeValue74=fma((r4).wwww,uintBitsToFloat(uvec4(0x30000000u,0x30000000u,0x30000000u,0x30000000u)),uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r2.x=nativeValue74.x;
vec4 nativeValue75=(uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)))+((C_cb10[0]).xxxx);r4.w=nativeValue75.w;
vec4 nativeValue76=intBitsToFloat(sourceFtoi((r4).wwww));r4.w=nativeValue76.w;
vec4 nativeValue77=fma((r4).zzzz,uintBitsToFloat(uvec4(0x2fcffff8u,0x2fcffff8u,0x2fcffff8u,0x2fcffff8u)),uintBitsToFloat(uvec4(0xbfcffff8u,0xbfcffff8u,0xbfcffff8u,0xbfcffff8u)));r4.z=nativeValue77.z;
vec4 nativeValue78=((r6).xxxx)*((r6).xxxx);r5.z=nativeValue78.z;
vec4 nativeValue79=fma((r4).zzzz,(r5).zzzz,(r6).xxxx);r4.z=nativeValue79.z;
vec4 nativeValue80=sourceMax((r4).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r4.z=nativeValue80.z;
vec4 nativeValue81=((r4).zzzz)*(uintBitsToFloat(uvec4(0x3f800000u,0x00000000u,0x00000000u,0x00000000u)));r7.xyz=nativeValue81.xyz;
vec4 nativeValue82=((r7).zzxx)*(-((C_cb9[int(floatBitsToInt(r4).w)+32]).zxyx));r8.xyzw=nativeValue82.xyzw;
vec4 nativeValue83=fma(-((r7).zxzz),-((C_cb9[int(floatBitsToInt(r4).w)+32]).yzxy),(r8).xyzx);r9.xyz=nativeValue83.xyz;
vec4 nativeValue84=-((r8).wwww);r9.w=nativeValue84.w;
vec4 nativeValue85=((r7).xyzx)*((C_cb9[int(floatBitsToInt(r4).w)+32]).wwww);r7.xyz=nativeValue85.xyz;
vec4 nativeValue86=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r7.w=nativeValue86.w;
vec4 nativeValue87=((r7).xyzw)+((r9).xyzw);r7.xyzw=nativeValue87.xyzw;
vec4 nativeValue88=((r7).yzxy)*((C_cb9[int(floatBitsToInt(r4).w)+32]).zxyz);r8.xyz=nativeValue88.xyz;
vec4 nativeValue89=fma((C_cb9[int(floatBitsToInt(r4).w)+32]).yzxy,(r7).zxyz,-((r8).xyzx));r8.xyz=nativeValue89.xyz;
vec4 nativeValue90=fma((C_cb9[int(floatBitsToInt(r4).w)+32]).wwww,(r7).xyzx,(r8).xyzx);r7.xyz=nativeValue90.xyz;
vec4 nativeValue91=fma((r7).wwww,(C_cb9[int(floatBitsToInt(r4).w)+32]).xyzx,(r7).xyzx);r7.xyz=nativeValue91.xyz;
vec4 nativeValue92=((r7).xyzx)+((C_cb9[int(floatBitsToInt(r4).w)+0]).xyzx);r7.xyz=nativeValue92.xyz;
vec4 nativeValue93=fma((r0).wwww,uintBitsToFloat(uvec4(0x2ea50657u,0x3048420fu,0x2f129931u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0xbf90e6c9u,0x3edacd9fu,0x00000000u)));r8.xyz=nativeValue93.xyz;
vec4 nativeValue94=uintBitsToFloat(uvec4(greaterThanEqual((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x4ece81aau,0x4f1c28f6u,0x4f800000u))))*0xffffffffu);r9.xyzw=nativeValue94.xyzw;
vec4 nativeValue95=uintBitsToFloat((floatBitsToUint((r9).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r9.xyzw=nativeValue95.xyzw;
vec4 nativeValue96=((r9).yzwy)+((r9).xyzx);r9.xyz=nativeValue96.xyz;
vec4 nativeValue97=((r9).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r9.xyz=nativeValue97.xyz;
vec4 nativeValue98=((r9).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r9.xyz=nativeValue98.xyz;
vec4 nativeValue99=fract((r9).xyzx);r9.xyz=nativeValue99.xyz;
vec4 nativeValue100=((r8).xyzx)*((r9).xyzx);r8.xyz=nativeValue100.xyz;
vec4 nativeValue101=((r8).xxxy)+((r8).xxxy);r5.zw=nativeValue101.zw;
vec4 nativeValue102=((r5).wwww)+((r5).zzzz);r0.w=nativeValue102.w;
vec4 nativeValue103=sourceSat(fma((r8).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r0).wwww));r0.w=nativeValue103.w;
vec4 nativeValue104=fma((r0).wwww,uintBitsToFloat(uvec4(0x41200000u,0x41200000u,0x41200000u,0x41200000u)),uintBitsToFloat(uvec4(0xc0a00000u,0xc0a00000u,0xc0a00000u,0xc0a00000u)));r1.y=nativeValue104.y;
vec4 nativeValue105=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue105.z;
vec4 nativeValue106=vec4(floatBitsToUint((r0).zzzz));r0.z=nativeValue106.z;
vec4 nativeValue107=((r0).zzzz)*(uintBitsToFloat(uvec4(0x30c90fdbu,0x30c90fdbu,0x30c90fdbu,0x30c90fdbu)));r0.z=nativeValue107.z;
vec4 nativeAngle108=(r0).zzzz;
vec4 nativeValue108=sin(nativeAngle108);r8.x=nativeValue108.x;
vec4 nativeValue109=cos(nativeAngle108);r9.x=nativeValue109.x;
vec4 nativeValue110=((r5).yyyy)*((r8).xxxx);r8.y=nativeValue110.y;
vec4 nativeValue111=((r5).yyyy)*((r9).xxxx);r8.z=nativeValue111.z;
vec4 nativeAngle112=(r4).xxxx;
vec4 nativeValue112=sin(nativeAngle112);r4.x=nativeValue112.x;
vec4 nativeValue113=cos(nativeAngle112);r9.x=nativeValue113.x;
vec4 nativeValue114=vec4(dot(((r8).yzyy).xy,((r8).yzyy).xy));r0.z=nativeValue114.z;
vec4 nativeValue115=sqrt((r0).zzzz);r0.z=nativeValue115.z;
vec4 nativeValue116=sourceMax((r0).zzzz,uintBitsToFloat(uvec4(0x38d1b717u,0x38d1b717u,0x38d1b717u,0x38d1b717u)));r0.z=nativeValue116.z;
vec4 nativeValue117=((r8).yyyz)/((r0).zzzz);r0.zw=nativeValue117.zw;
vec4 nativeValue118=((r4).xxxx)*((r0).zzwz);r9.yz=nativeValue118.yz;
vec4 nativeValue119=((r4).yyyy)*((r9).xyzx);r4.xyz=nativeValue119.xyz;
vec4 nativeValue120=((C_cb9[int(floatBitsToInt(r0).y)+0]).zzxy)*((C_cb9[int(floatBitsToInt(r0).y)+32]).yyzx);r5.yzw=nativeValue120.yzw;
vec4 nativeValue121=fma((C_cb9[int(floatBitsToInt(r0).y)+0]).yzxy,(C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz,-((r5).yzwy));r9.xyz=nativeValue121.xyz;
vec4 nativeValue122=vec4(dot(((C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx).xyz,((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx).xyz));r0.z=nativeValue122.z;
vec4 nativeValue123=-((r0).zzzz);r9.w=nativeValue123.w;
vec4 nativeValue124=(C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx;r10.xyz=nativeValue124.xyz;
vec4 nativeValue125=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r10.w=nativeValue125.w;
vec4 nativeValue126=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r10).xyzw,(r9).xyzw);r9.xyzw=nativeValue126.xyzw;
vec4 nativeValue127=((r9).yyzx)*(-((C_cb9[int(floatBitsToInt(r0).y)+32]).zzxy));r5.yzw=nativeValue127.yzw;
vec4 nativeValue128=fma(-((C_cb9[int(floatBitsToInt(r0).y)+32]).yyzx),(r9).zzxy,-((r5).yyzw));r5.yzw=nativeValue128.yzw;
vec4 nativeValue129=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r9).xxyz,(r5).yyzw);r5.yzw=nativeValue129.yzw;
vec4 nativeValue130=fma((r9).wwww,-((C_cb9[int(floatBitsToInt(r0).y)+32]).xxyz),(r5).yyzw);r5.yzw=nativeValue130.yzw;
vec4 nativeValue131=((C_cb9[int(floatBitsToInt(r4).w)+32]).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz));r9.xyz=nativeValue131.xyz;
vec4 nativeValue132=fma(-((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy),(C_cb9[int(floatBitsToInt(r4).w)+32]).zxyz,-((r9).xyzx));r9.xyz=nativeValue132.xyz;
vec4 nativeValue133=vec4(dot((-((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx)).xyz,((C_cb9[int(floatBitsToInt(r4).w)+32]).xyzx).xyz));r0.z=nativeValue133.z;
vec4 nativeValue134=-((r0).zzzz);r10.w=nativeValue134.w;
vec4 nativeValue135=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(C_cb9[int(floatBitsToInt(r4).w)+32]).xyzx,(r9).xyzx);r10.xyz=nativeValue135.xyz;
vec4 nativeValue136=(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x3f800000u)))*((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzw);r9.xyzw=nativeValue136.xyzw;
vec4 nativeValue137=fma((C_cb9[int(floatBitsToInt(r4).w)+32]).wwww,(r9).xyzw,(r10).xyzw);r9.xyzw=nativeValue137.xyzw;
vec4 nativeValue138=((r7).zxyz)*((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy);r10.xyz=nativeValue138.xyz;
vec4 nativeValue139=fma((r7).yzxy,(C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz,-((r10).xyzx));r10.xyz=nativeValue139.xyz;
vec4 nativeValue140=vec4(dot(((r7).xyzx).xyz,((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx).xyz));r0.z=nativeValue140.z;
vec4 nativeValue141=-((r0).zzzz);r10.w=nativeValue141.w;
vec4 nativeValue142=((r7).xyzx)*((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww);r7.xyz=nativeValue142.xyz;
vec4 nativeValue143=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r7.w=nativeValue143.w;
vec4 nativeValue144=((r7).xyzw)+((r10).xyzw);r7.xyzw=nativeValue144.xyzw;
vec4 nativeValue145=((r7).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz));r10.xyz=nativeValue145.xyz;
vec4 nativeValue146=fma(-((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy),(r7).zxyz,-((r10).xyzx));r10.xyz=nativeValue146.xyz;
vec4 nativeValue147=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r7).xyzx,(r10).xyzx);r7.xyz=nativeValue147.xyz;
vec4 nativeValue148=fma((r7).wwww,-((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx),(r7).xyzx);r7.xyz=nativeValue148.xyz;
vec4 nativeValue149=(-((r5).yyzw))+((r7).xxyz);r5.yzw=nativeValue149.yzw;
vec4 nativeValue150=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r8.xw=nativeValue150.xw;
vec4 nativeValue151=((r8).zwyz)*(-((r9).yzxy));r7.xyz=nativeValue151.xyz;
vec4 nativeValue152=fma((r8).yzwy,-((r9).zxyz),-((r7).xyzx));r7.xyz=nativeValue152.xyz;
vec4 nativeValue153=vec4(dot(((r8).yzyy).xy,(-((r9).yzyy)).xy));r0.z=nativeValue153.z;
vec4 nativeValue154=-((r0).zzzz);r7.w=nativeValue154.w;
vec4 nativeValue155=fma((r9).wwww,(r8).xyzw,(r7).xyzw);r7.xyzw=nativeValue155.xyzw;
vec4 nativeValue156=((r7).yzxy)*((r9).zxyz);r8.xyz=nativeValue156.xyz;
vec4 nativeValue157=fma((r9).yzxy,(r7).zxyz,-((r8).xyzx));r8.xyz=nativeValue157.xyz;
vec4 nativeValue158=fma((r9).wwww,(r7).xyzx,(r8).xyzx);r7.xyz=nativeValue158.xyz;
vec4 nativeValue159=fma((r7).wwww,(r9).xyzx,(r7).xyzx);r7.xyz=nativeValue159.xyz;
vec4 nativeValue160=((r5).yzwy)+((r7).xyzx);r7.xyz=nativeValue160.xyz;
vec4 nativeValue161=((r4).zzxy)*(-((r9).yyzx));r5.yzw=nativeValue161.yzw;
vec4 nativeValue162=fma((r4).yzxy,-((r9).zxyz),-((r5).yzwy));r8.xyz=nativeValue162.xyz;
vec4 nativeValue163=vec4(dot(((r4).xyzx).xyz,(-((r9).xyzx)).xyz));r0.z=nativeValue163.z;
vec4 nativeValue164=-((r0).zzzz);r8.w=nativeValue164.w;
vec4 nativeValue165=((r4).xyzx)*((r9).wwww);r4.xyz=nativeValue165.xyz;
vec4 nativeValue166=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r4.w=nativeValue166.w;
vec4 nativeValue167=((r4).xyzw)+((r8).xyzw);r4.xyzw=nativeValue167.xyzw;
vec4 nativeValue168=((r4).yyzx)*((r9).zzxy);r5.yzw=nativeValue168.yzw;
vec4 nativeValue169=fma((r9).yyzx,(r4).zzxy,-((r5).yyzw));r5.yzw=nativeValue169.yzw;
vec4 nativeValue170=fma((r9).wwww,(r4).xyzx,(r5).yzwy);r4.xyz=nativeValue170.xyz;
vec4 nativeValue171=fma((r4).wwww,(r9).xyzx,(r4).xyzx);r4.xyz=nativeValue171.xyz;
vec4 nativeValue172=((r7).zzxy)*(-((C_cb9[int(floatBitsToInt(r0).y)+32]).yyzx));r5.yzw=nativeValue172.yzw;
vec4 nativeValue173=fma((r7).yzxy,-((C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz),-((r5).yzwy));r8.xyz=nativeValue173.xyz;
vec4 nativeValue174=vec4(dot(((r7).xyzx).xyz,(-((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx)).xyz));r0.z=nativeValue174.z;
vec4 nativeValue175=-((r0).zzzz);r8.w=nativeValue175.w;
vec4 nativeValue176=((r7).xyzx)*((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww);r9.xyz=nativeValue176.xyz;
vec4 nativeValue177=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r9.w=nativeValue177.w;
vec4 nativeValue178=((r8).xyzw)+((r9).xyzw);r8.xyzw=nativeValue178.xyzw;
vec4 nativeValue179=((r8).yyzx)*((C_cb9[int(floatBitsToInt(r0).y)+32]).zzxy);r5.yzw=nativeValue179.yzw;
vec4 nativeValue180=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).yyzx,(r8).zzxy,-((r5).yyzw));r5.yzw=nativeValue180.yzw;
vec4 nativeValue181=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r8).xxyz,(r5).yyzw);r5.yzw=nativeValue181.yzw;
vec4 nativeValue182=fma((r8).wwww,(C_cb9[int(floatBitsToInt(r0).y)+32]).xxyz,(r5).yyzw);r5.yzw=nativeValue182.yzw;
vec4 nativeValue183=((r5).yyzw)+((C_cb9[int(floatBitsToInt(r0).y)+0]).xxyz);r0.yzw=nativeValue183.yzw;
vec4 nativeValue184=((r0).yyzw)+(-((C_cb12[7]).xxyz));r0.yzw=nativeValue184.yzw;
vec4 nativeValue185=vec4(dot(((r0).yzwy).xyz,((r0).yzwy).xyz));r0.y=nativeValue185.y;
vec4 nativeValue186=sqrt((r0).yyyy);r7.w=nativeValue186.w;
vec4 nativeValue187=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000006u,0x00000006u,0x00000006u,0x00000006u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).xxxx));r0.x=nativeValue187.x;
vec4 nativeValue188=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r4.w=nativeValue188.w;
uint nativeUavAddress189=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress189<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress189]=(r4).xyzw;
vec4 nativeValue190=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r4.xyzw=nativeValue190.xyzw;
uint nativeUavAddress191=(floatBitsToUint((r4).xxxx)).x;
if(nativeUavAddress191<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress191]=(r7).xyzw;
vec4 nativeValue192=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.xz=nativeValue192.xz;
uint nativeUavAddress193=(floatBitsToUint((r4).yyyy)).x;
if(nativeUavAddress193<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress193]=(r1).xyzw;
uint nativeUavAddress194=(floatBitsToUint((r4).zzzz)).x;
if(nativeUavAddress194<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress194]=(r2).xyzw;
vec4 nativeValue195=(r5).xxxx;r3.z=nativeValue195.z;
uint nativeUavAddress196=(floatBitsToUint((r4).wwww)).x;
if(nativeUavAddress196<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress196]=(r3).xyzw;
vec4 nativeValue197=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000005u,0x00000005u,0x00000005u,0x00000005u)))));r0.y=nativeValue197.y;
vec4 nativeValue198=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r6.w=nativeValue198.w;
uint nativeUavAddress199=(floatBitsToUint((r0).yyyy)).x;
if(nativeUavAddress199<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress199]=(r6).xzww;
}
return;
}

void main(){d2SourceCompute();}
