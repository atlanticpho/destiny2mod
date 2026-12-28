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
vec4 r0,r1,r2,r3,r4,r5,r6,r7,r8;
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
vec4 nativeValue24=((r0).wwww)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r2.y=nativeValue24.y;
vec4 nativeValue25=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue25.z;
vec4 nativeValue26=vec4(floatBitsToUint((r0).zzzz));r0.w=nativeValue26.w;
vec4 nativeValue27=((r0).wwww)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r2.z=nativeValue27.z;
vec4 nativeValue28=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue28.z;
vec4 nativeValue29=vec4(floatBitsToUint((r0).zzzz));r0.w=nativeValue29.w;
vec4 nativeValue30=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue30.z;
vec4 nativeValue31=vec4(floatBitsToUint((r0).zzzz));r3.x=nativeValue31.x;
vec4 nativeValue32=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue32.z;
vec4 nativeValue33=vec4(floatBitsToUint((r0).zzzz));r3.y=nativeValue33.y;
vec4 nativeValue34=((r3).xyxx)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x00000000u,0x00000000u)));r4.xy=nativeValue34.xy;
vec4 nativeValue35=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue35.z;
vec4 nativeValue36=vec4(floatBitsToUint((r0).zzzz));r3.y=nativeValue36.y;
vec4 nativeValue37=((r3).yyyy)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r4.z=nativeValue37.z;
vec4 nativeValue38=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue38.z;
vec4 nativeValue39=vec4(floatBitsToUint((r0).zzzz));r3.y=nativeValue39.y;
vec4 nativeValue40=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue40.z;
vec4 nativeValue41=vec4(floatBitsToUint((r0).zzzz));r0.z=nativeValue41.z;
vec4 nativeValue42=((r0).zzzz)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r5.x=nativeValue42.x;
vec4 nativeValue43=(uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)))+((C_cb10[0]).xxxx);r0.z=nativeValue43.z;
vec4 nativeValue44=intBitsToFloat(sourceFtoi((r0).zzzz));r0.z=nativeValue44.z;
vec4 nativeValue45=fma((r3).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x2e19999au,0x00000000u)),uintBitsToFloat(uvec4(0xbca3d70au,0x00000000u,0xbdcccccdu,0x00000000u)));r6.xyz=nativeValue45.xyz;
vec4 nativeValue46=((r6).zzxy)*(-((C_cb9[int(floatBitsToInt(r0).z)+32]).yyzx));r3.xzw=nativeValue46.xzw;
vec4 nativeValue47=fma((r6).yzxy,-((C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz),-((r3).xzwx));r7.xyz=nativeValue47.xyz;
vec4 nativeValue48=vec4(dot(((r6).xzxx).xy,(-((C_cb9[int(floatBitsToInt(r0).z)+32]).xzxx)).xy));r3.x=nativeValue48.x;
vec4 nativeValue49=-((r3).xxxx);r7.w=nativeValue49.w;
vec4 nativeValue50=uintBitsToFloat(uvec4(0xbca3d70au,0x00000000u,0x00000000u,0x00000000u));r6.xyw=nativeValue50.xyw;
vec4 nativeValue51=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r6).xyzw,(r7).xyzw);r6.xyzw=nativeValue51.xyzw;
vec4 nativeValue52=((r6).yyzx)*((C_cb9[int(floatBitsToInt(r0).z)+32]).zzxy);r3.xzw=nativeValue52.xzw;
vec4 nativeValue53=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).yyzx,(r6).zzxy,-((r3).xxzw));r3.xzw=nativeValue53.xzw;
vec4 nativeValue54=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r6).xxyz,(r3).xxzw);r3.xzw=nativeValue54.xzw;
vec4 nativeValue55=fma((r6).wwww,(C_cb9[int(floatBitsToInt(r0).z)+32]).xxyz,(r3).xxzw);r3.xzw=nativeValue55.xzw;
vec4 nativeValue56=((r3).xxzw)+((C_cb9[int(floatBitsToInt(r0).z)+0]).xxyz);r3.xzw=nativeValue56.xzw;
vec4 nativeValue57=((r3).yyyy)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r4.w=nativeValue57.w;
vec4 nativeValue58=fma((r3).yyyy,uintBitsToFloat(uvec4(0x2e97b41cu,0x3066969au,0x2e3def85u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0xbf985ec4u,0x3f50841fu,0x00000000u)));r6.xyz=nativeValue58.xyz;
vec4 nativeValue59=uintBitsToFloat(uvec4(greaterThanEqual((r3).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x4eb851ecu,0x4f162fcfu,0x4f800000u))))*0xffffffffu);r7.xyzw=nativeValue59.xyzw;
vec4 nativeValue60=uintBitsToFloat((floatBitsToUint((r7).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r7.xyzw=nativeValue60.xyzw;
vec4 nativeValue61=((r7).yzwy)+((r7).xyzx);r7.xyz=nativeValue61.xyz;
vec4 nativeValue62=((r7).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r7.xyz=nativeValue62.xyz;
vec4 nativeValue63=((r7).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r7.xyz=nativeValue63.xyz;
vec4 nativeValue64=fract((r7).xyzx);r7.xyz=nativeValue64.xyz;
vec4 nativeValue65=((r6).xyzx)*((r7).xyzx);r6.xyz=nativeValue65.xyz;
vec4 nativeValue66=((r6).xyxx)+((r6).xyxx);r6.xy=nativeValue66.xy;
vec4 nativeValue67=((r6).yyyy)+((r6).xxxx);r3.y=nativeValue67.y;
vec4 nativeValue68=sourceSat(fma((r6).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r3).yyyy));r3.y=nativeValue68.y;
vec4 nativeValue69=fma((r3).yyyy,uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0xbf000000u,0xbf000000u)),uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)));r1.x=nativeValue69.x;
vec4 nativeValue70=((C_cb9[int(floatBitsToInt(r0).y)+0]).zxyz)*((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy);r6.xyz=nativeValue70.xyz;
vec4 nativeValue71=fma((C_cb9[int(floatBitsToInt(r0).y)+0]).yzxy,(C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz,-((r6).xyzx));r6.xyz=nativeValue71.xyz;
vec4 nativeValue72=vec4(dot(((C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx).xyz,((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx).xyz));r3.y=nativeValue72.y;
vec4 nativeValue73=-((r3).yyyy);r6.w=nativeValue73.w;
vec4 nativeValue74=(C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx;r7.xyz=nativeValue74.xyz;
vec4 nativeValue75=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r7.w=nativeValue75.w;
vec4 nativeValue76=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r7).xyzw,(r6).xyzw);r6.xyzw=nativeValue76.xyzw;
vec4 nativeValue77=((r6).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz));r7.xyz=nativeValue77.xyz;
vec4 nativeValue78=fma(-((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy),(r6).zxyz,-((r7).xyzx));r7.xyz=nativeValue78.xyz;
vec4 nativeValue79=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r6).xyzx,(r7).xyzx);r6.xyz=nativeValue79.xyz;
vec4 nativeValue80=fma((r6).wwww,-((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx),(r6).xyzx);r6.xyz=nativeValue80.xyz;
vec4 nativeValue81=((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz));r7.xyz=nativeValue81.xyz;
vec4 nativeValue82=fma(-((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy),(C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz,-((r7).xyzx));r7.xyz=nativeValue82.xyz;
vec4 nativeValue83=vec4(dot((-((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx)).xyz,((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx).xyz));r3.y=nativeValue83.y;
vec4 nativeValue84=-((r3).yyyy);r8.w=nativeValue84.w;
vec4 nativeValue85=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx,(r7).xyzx);r8.xyz=nativeValue85.xyz;
vec4 nativeValue86=(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x3f800000u)))*((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzw);r7.xyzw=nativeValue86.xyzw;
vec4 nativeValue87=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r7).xyzw,(r8).xyzw);r7.xyzw=nativeValue87.xyzw;
vec4 nativeValue88=((r3).wxzw)*((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy);r8.xyz=nativeValue88.xyz;
vec4 nativeValue89=fma((r3).zwxz,(C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz,-((r8).xyzx));r8.xyz=nativeValue89.xyz;
vec4 nativeValue90=vec4(dot(((r3).xzwx).xyz,((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx).xyz));r0.z=nativeValue90.z;
vec4 nativeValue91=-((r0).zzzz);r8.w=nativeValue91.w;
vec4 nativeValue92=((r3).xzwx)*((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww);r3.xyz=nativeValue92.xyz;
vec4 nativeValue93=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r3.w=nativeValue93.w;
vec4 nativeValue94=((r3).xyzw)+((r8).xyzw);r3.xyzw=nativeValue94.xyzw;
vec4 nativeValue95=((r3).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz));r8.xyz=nativeValue95.xyz;
vec4 nativeValue96=fma(-((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy),(r3).zxyz,-((r8).xyzx));r8.xyz=nativeValue96.xyz;
vec4 nativeValue97=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r3).xyzx,(r8).xyzx);r3.xyz=nativeValue97.xyz;
vec4 nativeValue98=fma((r3).wwww,-((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx),(r3).xyzx);r3.xyz=nativeValue98.xyz;
vec4 nativeValue99=((r3).xyzx)+(-((r6).xyzx));r3.xyz=nativeValue99.xyz;
vec4 nativeValue100=((r7).wwww)*(uintBitsToFloat(uvec4(0x3dcccccdu,0x00000000u,0x00000000u,0x00000000u)));r6.xyzw=nativeValue100.xyzw;
vec4 nativeValue101=fma((r7).zzyx,uintBitsToFloat(uvec4(0x80000000u,0x3dcccccdu,0xbdcccccdu,0x3dcccccdu)),(r6).xyzw);r6.xyzw=nativeValue101.xyzw;
vec4 nativeValue102=((r6).yzxy)*((r7).zxyz);r8.xyz=nativeValue102.xyz;
vec4 nativeValue103=fma((r7).yzxy,(r6).zxyz,-((r8).xyzx));r8.xyz=nativeValue103.xyz;
vec4 nativeValue104=fma((r7).wwww,(r6).xyzx,(r8).xyzx);r6.xyz=nativeValue104.xyz;
vec4 nativeValue105=fma((r6).wwww,(r7).xyzx,(r6).xyzx);r6.xyz=nativeValue105.xyz;
vec4 nativeValue106=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000007u,0x00000007u,0x00000007u,0x00000007u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).xxxx));r0.x=nativeValue106.x;
vec4 nativeValue107=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r6.w=nativeValue107.w;
uint nativeUavAddress108=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress108<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress108]=(r6).xyzw;
vec4 nativeValue109=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r6.xyzw=nativeValue109.xyzw;
vec4 nativeValue110=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r3.w=nativeValue110.w;
uint nativeUavAddress111=(floatBitsToUint((r6).xxxx)).x;
if(nativeUavAddress111<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress111]=(r3).xyzw;
uint nativeUavAddress112=(floatBitsToUint((r6).yyyy)).x;
if(nativeUavAddress112<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress112]=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));
vec4 nativeValue113=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.yw=nativeValue113.yw;
uint nativeUavAddress114=(floatBitsToUint((r6).zzzz)).x;
if(nativeUavAddress114<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress114]=(r1).xyzw;
vec4 nativeValue115=fma((r0).wwww,uintBitsToFloat(uvec4(0xb0400000u,0x00000000u,0x00000000u,0x2f800000u)),uintBitsToFloat(uvec4(0x41000000u,0x00000000u,0x00000000u,0x00000000u)));r2.xw=nativeValue115.xw;
uint nativeUavAddress116=(floatBitsToUint((r6).wwww)).x;
if(nativeUavAddress116<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress116]=(r2).xyzw;
vec4 nativeValue117=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000005u,0x00000006u,0x00000000u)))));r0.yz=nativeValue117.yz;
uint nativeUavAddress118=(floatBitsToUint((r0).yyyy)).x;
if(nativeUavAddress118<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress118]=(r4).xyzw;
vec4 nativeValue119=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r5.yzw=nativeValue119.yzw;
uint nativeUavAddress120=(floatBitsToUint((r0).zzzz)).x;
if(nativeUavAddress120<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress120]=(r5).xyzw;
}
return;
}

void main(){d2SourceCompute();}
