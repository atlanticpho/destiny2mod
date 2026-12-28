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
vec4 nativeValue24=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue24.z;
vec4 nativeValue25=vec4(floatBitsToUint((r0).zzzz));r2.x=nativeValue25.x;
vec4 nativeValue26=((r2).xxxx)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r2.x=nativeValue26.x;
vec4 nativeValue27=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue27.z;
vec4 nativeValue28=vec4(floatBitsToUint((r0).zzzz));r3.x=nativeValue28.x;
vec4 nativeValue29=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue29.z;
vec4 nativeValue30=vec4(floatBitsToUint((r0).zzzz));r3.y=nativeValue30.y;
vec4 nativeValue31=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue31.z;
vec4 nativeValue32=vec4(floatBitsToUint((r0).zzzz));r3.z=nativeValue32.z;
vec4 nativeValue33=((r3).xxyz)*(uintBitsToFloat(uvec4(0x00000000u,0x2f800000u,0x2f800000u,0x2f800000u)));r2.yzw=nativeValue33.yzw;
vec4 nativeValue34=((r0).wwww)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r1.w=nativeValue34.w;
vec4 nativeValue35=fma((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0xb1700000u,0x2ca3d70au)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x42be0000u,0xbc23d70au)));r3.zw=nativeValue35.zw;
vec4 nativeValue36=fma((r3).yyyy,uintBitsToFloat(uvec4(0x30400000u,0x30400000u,0x30400000u,0x30400000u)),uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)));r1.z=nativeValue36.z;
vec4 nativeValue37=(uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)))+((C_cb10[0]).xxxx);r3.y=nativeValue37.y;
vec4 nativeValue38=intBitsToFloat(sourceFtoi((r3).yyyy));r3.y=nativeValue38.y;
vec4 nativeValue39=((r3).zzzw)*(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3c8ef998u,0x40490fdau)));r3.zw=nativeValue39.zw;
vec4 nativeAngle40=(r3).wwww;
vec4 nativeValue40=sin(nativeAngle40);r4.x=nativeValue40.x;
vec4 nativeValue41=cos(nativeAngle40);r5.x=nativeValue41.x;
vec4 nativeValue42=((r4).xxxx)*(uintBitsToFloat(uvec4(0x00000000u,0x3f800000u,0x00000000u,0x00000000u)));r4.xyz=nativeValue42.xyz;
vec4 nativeValue43=((C_cb9[int(floatBitsToInt(r3).y)+32]).yyzx)*(-((C_cb9[int(floatBitsToInt(r3).y)+32]).zzxy));r5.yzw=nativeValue43.yzw;
vec4 nativeValue44=fma(-((C_cb9[int(floatBitsToInt(r3).y)+32]).yyzx),(C_cb9[int(floatBitsToInt(r3).y)+32]).zzxy,-((r5).yyzw));r5.yzw=nativeValue44.yzw;
vec4 nativeValue45=vec4(dot((-((C_cb9[int(floatBitsToInt(r3).y)+32]).xyzx)).xyz,((C_cb9[int(floatBitsToInt(r3).y)+32]).xyzx).xyz));r3.w=nativeValue45.w;
vec4 nativeValue46=-((r3).wwww);r6.w=nativeValue46.w;
vec4 nativeValue47=fma((C_cb9[int(floatBitsToInt(r3).y)+32]).wwww,(C_cb9[int(floatBitsToInt(r3).y)+32]).xyzx,(r5).yzwy);r6.xyz=nativeValue47.xyz;
vec4 nativeValue48=(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x3f800000u)))*((C_cb9[int(floatBitsToInt(r3).y)+32]).xyzw);r7.xyzw=nativeValue48.xyzw;
vec4 nativeValue49=fma((C_cb9[int(floatBitsToInt(r3).y)+32]).wwww,(r7).xyzw,(r6).xyzw);r6.xyzw=nativeValue49.xyzw;
vec4 nativeValue50=((r4).yzzy)*((r6).zxyy);r7.xyzw=nativeValue50.xyzw;
vec4 nativeValue51=fma(-((r4).zzzy),(r6).yyzx,(r7).xxyz);r5.yzw=nativeValue51.yzw;
vec4 nativeValue52=-((r7).wwww);r7.w=nativeValue52.w;
vec4 nativeValue53=fma((r5).xxxx,(r6).xyzx,(r5).yzwy);r7.xyz=nativeValue53.xyz;
vec4 nativeValue54=(r5).xxxx;r4.w=nativeValue54.w;
vec4 nativeValue55=fma((r6).wwww,(r4).xyzw,(r7).xyzw);r4.xyzw=nativeValue55.xyzw;
vec4 nativeValue56=((r4).yzxy)*((C_cb9[int(floatBitsToInt(r3).y)+32]).zxyz);r5.xyz=nativeValue56.xyz;
vec4 nativeValue57=fma((C_cb9[int(floatBitsToInt(r3).y)+32]).yzxy,(r4).zxyz,-((r5).xyzx));r5.xyz=nativeValue57.xyz;
vec4 nativeValue58=vec4(dot(((C_cb9[int(floatBitsToInt(r3).y)+32]).xyzx).xyz,((r4).xyzx).xyz));r3.w=nativeValue58.w;
vec4 nativeValue59=-((r3).wwww);r6.w=nativeValue59.w;
vec4 nativeValue60=fma((C_cb9[int(floatBitsToInt(r3).y)+32]).wwww,(r4).xyzx,(r5).xyzx);r6.xyz=nativeValue60.xyz;
vec4 nativeValue61=fma((r4).wwww,(C_cb9[int(floatBitsToInt(r3).y)+32]).xyzw,(r6).xyzw);r4.xyzw=nativeValue61.xyzw;
vec4 nativeValue62=fma((r3).xxxx,uintBitsToFloat(uvec4(0x31200000u,0x00000000u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0xc0a00000u,0x00000000u,0x00000000u,0x00000000u)));r5.xyz=nativeValue62.xyz;
vec4 nativeValue63=sourceSat((C_cb0[2]).wwww);r3.x=nativeValue63.x;
vec4 nativeValue64=((r3).xxxx)*(uintBitsToFloat(uvec4(0x3e59df55u,0x3e59df55u,0x3e59df55u,0x3e59df55u)));r3.w=nativeValue64.w;
vec4 nativeValue65=fma((r3).xxxx,uintBitsToFloat(uvec4(0x3f81a249u,0x3f81a249u,0x3f81a249u,0x3f81a249u)),uintBitsToFloat(uvec4(0xbe66f199u,0xbe66f199u,0xbe66f199u,0xbe66f199u)));r5.w=nativeValue65.w;
vec4 nativeValue66=((r3).xxxx)*((r3).xxxx);r3.x=nativeValue66.x;
vec4 nativeValue67=sourceSat(fma((r5).wwww,(r3).xxxx,(r3).wwww));r3.x=nativeValue67.x;
vec4 nativeValue68=((r3).xxxx)*((r5).xyzx);r5.xyz=nativeValue68.xyz;
vec4 nativeValue69=((r5).zzxx)*(-((C_cb9[int(floatBitsToInt(r3).y)+32]).zxyx));r6.xyzw=nativeValue69.xyzw;
vec4 nativeValue70=fma(-((r5).zxzz),-((C_cb9[int(floatBitsToInt(r3).y)+32]).yzxy),(r6).xyzx);r7.xyz=nativeValue70.xyz;
vec4 nativeValue71=-((r6).wwww);r7.w=nativeValue71.w;
vec4 nativeValue72=((r5).xyzx)*((C_cb9[int(floatBitsToInt(r3).y)+32]).wwww);r5.xyz=nativeValue72.xyz;
vec4 nativeValue73=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r5.w=nativeValue73.w;
vec4 nativeValue74=((r5).xyzw)+((r7).xyzw);r5.xyzw=nativeValue74.xyzw;
vec4 nativeValue75=((r5).yzxy)*((C_cb9[int(floatBitsToInt(r3).y)+32]).zxyz);r6.xyz=nativeValue75.xyz;
vec4 nativeValue76=fma((C_cb9[int(floatBitsToInt(r3).y)+32]).yzxy,(r5).zxyz,-((r6).xyzx));r6.xyz=nativeValue76.xyz;
vec4 nativeValue77=fma((C_cb9[int(floatBitsToInt(r3).y)+32]).wwww,(r5).xyzx,(r6).xyzx);r5.xyz=nativeValue77.xyz;
vec4 nativeValue78=fma((r5).wwww,(C_cb9[int(floatBitsToInt(r3).y)+32]).xyzx,(r5).xyzx);r5.xyz=nativeValue78.xyz;
vec4 nativeValue79=((r5).xyxz)+((C_cb9[int(floatBitsToInt(r3).y)+0]).xyxz);r3.xyw=nativeValue79.xyw;
vec4 nativeValue80=fma((r0).wwww,uintBitsToFloat(uvec4(0x2ea50657u,0x3048420fu,0x2f129931u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0xbf90e6c9u,0x3edacd9fu,0x00000000u)));r5.xyz=nativeValue80.xyz;
vec4 nativeValue81=uintBitsToFloat(uvec4(greaterThanEqual((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x4ece81aau,0x4f1c28f6u,0x4f800000u))))*0xffffffffu);r6.xyzw=nativeValue81.xyzw;
vec4 nativeValue82=uintBitsToFloat((floatBitsToUint((r6).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r6.xyzw=nativeValue82.xyzw;
vec4 nativeValue83=((r6).yzwy)+((r6).xyzx);r6.xyz=nativeValue83.xyz;
vec4 nativeValue84=((r6).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r6.xyz=nativeValue84.xyz;
vec4 nativeValue85=((r6).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r6.xyz=nativeValue85.xyz;
vec4 nativeValue86=fract((r6).xyzx);r6.xyz=nativeValue86.xyz;
vec4 nativeValue87=((r5).xyzx)*((r6).xyzx);r5.xyz=nativeValue87.xyz;
vec4 nativeValue88=((r5).xyxx)+((r5).xyxx);r5.xy=nativeValue88.xy;
vec4 nativeValue89=((r5).yyyy)+((r5).xxxx);r0.w=nativeValue89.w;
vec4 nativeValue90=sourceSat(fma((r5).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r0).wwww));r0.w=nativeValue90.w;
vec4 nativeValue91=fma((r0).wwww,uintBitsToFloat(uvec4(0x40c00000u,0x40c00000u,0x40c00000u,0x40c00000u)),uintBitsToFloat(uvec4(0xc0400000u,0xc0400000u,0xc0400000u,0xc0400000u)));r5.w=nativeValue91.w;
vec4 nativeValue92=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue92.z;
vec4 nativeValue93=vec4(floatBitsToUint((r0).zzzz));r0.z=nativeValue93.z;
vec4 nativeValue94=((r0).zzzz)*(uintBitsToFloat(uvec4(0x30c90fdbu,0x30c90fdbu,0x30c90fdbu,0x30c90fdbu)));r0.z=nativeValue94.z;
vec4 nativeAngle95=(r0).zzzz;
vec4 nativeValue95=sin(nativeAngle95);r6.x=nativeValue95.x;
vec4 nativeValue96=cos(nativeAngle95);r7.x=nativeValue96.x;
vec4 nativeValue97=((r6).xxxx)*((C_cb0[3]).zzzz);r6.y=nativeValue97.y;
vec4 nativeValue98=((r7).xxxx)*((C_cb0[3]).zzzz);r6.z=nativeValue98.z;
vec4 nativeAngle99=(r3).zzzz;
vec4 nativeValue99=sin(nativeAngle99);r7.x=nativeValue99.x;
vec4 nativeValue100=cos(nativeAngle99);r8.x=nativeValue100.x;
vec4 nativeValue101=vec4(dot(((r6).yzyy).xy,((r6).yzyy).xy));r0.z=nativeValue101.z;
vec4 nativeValue102=sqrt((r0).zzzz);r0.z=nativeValue102.z;
vec4 nativeValue103=sourceMax((r0).zzzz,uintBitsToFloat(uvec4(0x38d1b717u,0x38d1b717u,0x38d1b717u,0x38d1b717u)));r0.z=nativeValue103.z;
vec4 nativeValue104=((r6).yyyz)/((r0).zzzz);r0.zw=nativeValue104.zw;
vec4 nativeValue105=((r7).xxxx)*((r0).zzwz);r8.yz=nativeValue105.yz;
vec4 nativeValue106=((r8).xyzx)*(uintBitsToFloat(uvec4(0x41300000u,0x41300000u,0x41300000u,0x00000000u)));r7.xyz=nativeValue106.xyz;
vec4 nativeValue107=((C_cb9[int(floatBitsToInt(r0).y)+0]).zxyz)*((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy);r8.xyz=nativeValue107.xyz;
vec4 nativeValue108=fma((C_cb9[int(floatBitsToInt(r0).y)+0]).yzxy,(C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz,-((r8).xyzx));r8.xyz=nativeValue108.xyz;
vec4 nativeValue109=vec4(dot(((C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx).xyz,((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx).xyz));r0.z=nativeValue109.z;
vec4 nativeValue110=-((r0).zzzz);r8.w=nativeValue110.w;
vec4 nativeValue111=(C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx;r9.xyz=nativeValue111.xyz;
vec4 nativeValue112=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r9.w=nativeValue112.w;
vec4 nativeValue113=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r9).xyzw,(r8).xyzw);r8.xyzw=nativeValue113.xyzw;
vec4 nativeValue114=((r8).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz));r9.xyz=nativeValue114.xyz;
vec4 nativeValue115=fma(-((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy),(r8).zxyz,-((r9).xyzx));r9.xyz=nativeValue115.xyz;
vec4 nativeValue116=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r8).xyzx,(r9).xyzx);r8.xyz=nativeValue116.xyz;
vec4 nativeValue117=fma((r8).wwww,-((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx),(r8).xyzx);r8.xyz=nativeValue117.xyz;
vec4 nativeValue118=((r4).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz));r9.xyz=nativeValue118.xyz;
vec4 nativeValue119=fma(-((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy),(r4).zxyz,-((r9).xyzx));r9.xyz=nativeValue119.xyz;
vec4 nativeValue120=vec4(dot((-((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx)).xyz,((r4).xyzx).xyz));r0.z=nativeValue120.z;
vec4 nativeValue121=-((r0).zzzz);r10.w=nativeValue121.w;
vec4 nativeValue122=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r4).xyzx,(r9).xyzx);r10.xyz=nativeValue122.xyz;
vec4 nativeValue123=(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x3f800000u)))*((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzw);r9.xyzw=nativeValue123.xyzw;
vec4 nativeValue124=fma((r4).wwww,(r9).xyzw,(r10).xyzw);r4.xyzw=nativeValue124.xyzw;
vec4 nativeValue125=((r3).wxyw)*((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy);r9.xyz=nativeValue125.xyz;
vec4 nativeValue126=fma((r3).ywxy,(C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz,-((r9).xyzx));r9.xyz=nativeValue126.xyz;
vec4 nativeValue127=vec4(dot(((r3).xywx).xyz,((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx).xyz));r0.z=nativeValue127.z;
vec4 nativeValue128=-((r0).zzzz);r9.w=nativeValue128.w;
vec4 nativeValue129=((r3).xywx)*((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww);r3.xyz=nativeValue129.xyz;
vec4 nativeValue130=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r3.w=nativeValue130.w;
vec4 nativeValue131=((r3).xyzw)+((r9).xyzw);r3.xyzw=nativeValue131.xyzw;
vec4 nativeValue132=((r3).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz));r9.xyz=nativeValue132.xyz;
vec4 nativeValue133=fma(-((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy),(r3).zxyz,-((r9).xyzx));r9.xyz=nativeValue133.xyz;
vec4 nativeValue134=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r3).xyzx,(r9).xyzx);r3.xyz=nativeValue134.xyz;
vec4 nativeValue135=fma((r3).wwww,-((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx),(r3).xyzx);r3.xyz=nativeValue135.xyz;
vec4 nativeValue136=((r3).xyzx)+(-((r8).xyzx));r3.xyz=nativeValue136.xyz;
vec4 nativeValue137=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r6.xw=nativeValue137.xw;
vec4 nativeValue138=(-((r4).yzxy))*((r6).zwyz);r8.xyz=nativeValue138.xyz;
vec4 nativeValue139=fma((r6).yzwy,-((r4).zxyz),-((r8).xyzx));r8.xyz=nativeValue139.xyz;
vec4 nativeValue140=vec4(dot(((r6).yzyy).xy,(-((r4).yzyy)).xy));r0.z=nativeValue140.z;
vec4 nativeValue141=-((r0).zzzz);r8.w=nativeValue141.w;
vec4 nativeValue142=fma((r4).wwww,(r6).xyzw,(r8).xyzw);r6.xyzw=nativeValue142.xyzw;
vec4 nativeValue143=((r4).zxyz)*((r6).yzxy);r8.xyz=nativeValue143.xyz;
vec4 nativeValue144=fma((r4).yzxy,(r6).zxyz,-((r8).xyzx));r8.xyz=nativeValue144.xyz;
vec4 nativeValue145=fma((r4).wwww,(r6).xyzx,(r8).xyzx);r6.xyz=nativeValue145.xyz;
vec4 nativeValue146=fma((r6).wwww,(r4).xyzx,(r6).xyzx);r6.xyz=nativeValue146.xyz;
vec4 nativeValue147=((r3).xyzx)+((r6).xyzx);r3.xyz=nativeValue147.xyz;
vec4 nativeValue148=(-((r4).yzxy))*((r7).zxyz);r6.xyz=nativeValue148.xyz;
vec4 nativeValue149=fma((r7).yzxy,-((r4).zxyz),-((r6).xyzx));r6.xyz=nativeValue149.xyz;
vec4 nativeValue150=vec4(dot(((r7).xyzx).xyz,(-((r4).xyzx)).xyz));r0.z=nativeValue150.z;
vec4 nativeValue151=-((r0).zzzz);r6.w=nativeValue151.w;
vec4 nativeValue152=((r7).xyzx)*((r4).wwww);r7.xyz=nativeValue152.xyz;
vec4 nativeValue153=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r7.w=nativeValue153.w;
vec4 nativeValue154=((r6).xyzw)+((r7).xyzw);r6.xyzw=nativeValue154.xyzw;
vec4 nativeValue155=((r4).zxyz)*((r6).yzxy);r7.xyz=nativeValue155.xyz;
vec4 nativeValue156=fma((r4).yzxy,(r6).zxyz,-((r7).xyzx));r7.xyz=nativeValue156.xyz;
vec4 nativeValue157=fma((r4).wwww,(r6).xyzx,(r7).xyzx);r6.xyz=nativeValue157.xyz;
vec4 nativeValue158=fma((r6).wwww,(r4).xyzx,(r6).xyzx);r4.xyz=nativeValue158.xyz;
vec4 nativeValue159=((r3).zxyz)*(-((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy));r6.xyz=nativeValue159.xyz;
vec4 nativeValue160=fma((r3).yzxy,-((C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz),-((r6).xyzx));r6.xyz=nativeValue160.xyz;
vec4 nativeValue161=vec4(dot(((r3).xyzx).xyz,(-((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx)).xyz));r0.z=nativeValue161.z;
vec4 nativeValue162=-((r0).zzzz);r6.w=nativeValue162.w;
vec4 nativeValue163=((r3).xyzx)*((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww);r7.xyz=nativeValue163.xyz;
vec4 nativeValue164=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r7.w=nativeValue164.w;
vec4 nativeValue165=((r6).xyzw)+((r7).xyzw);r6.xyzw=nativeValue165.xyzw;
vec4 nativeValue166=((r6).yzxy)*((C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz);r7.xyz=nativeValue166.xyz;
vec4 nativeValue167=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy,(r6).zxyz,-((r7).xyzx));r7.xyz=nativeValue167.xyz;
vec4 nativeValue168=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r6).xyzx,(r7).xyzx);r6.xyz=nativeValue168.xyz;
vec4 nativeValue169=fma((r6).wwww,(C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx,(r6).xyzx);r6.xyz=nativeValue169.xyz;
vec4 nativeValue170=((r6).xxyz)+((C_cb9[int(floatBitsToInt(r0).y)+0]).xxyz);r0.yzw=nativeValue170.yzw;
vec4 nativeValue171=((r0).yyzw)+(-((C_cb12[7]).xxyz));r0.yzw=nativeValue171.yzw;
vec4 nativeValue172=vec4(dot(((r0).yzwy).xyz,((r0).yzwy).xyz));r0.y=nativeValue172.y;
vec4 nativeValue173=sqrt((r0).yyyy);r5.y=nativeValue173.y;
vec4 nativeValue174=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000005u,0x00000005u,0x00000005u,0x00000005u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).xxxx));r0.x=nativeValue174.x;
vec4 nativeValue175=uintBitsToFloat(uvec4(0x47c35000u,0x47c35000u,0x47c35000u,0x47c35000u));r4.w=nativeValue175.w;
uint nativeUavAddress176=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress176<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress176]=(r4).xyzw;
vec4 nativeValue177=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r4.xyzw=nativeValue177.xyzw;
vec4 nativeValue178=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r3.w=nativeValue178.w;
uint nativeUavAddress179=(floatBitsToUint((r4).xxxx)).x;
if(nativeUavAddress179<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress179]=(r3).xyzw;
vec4 nativeValue180=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r5.xz=nativeValue180.xz;
uint nativeUavAddress181=(floatBitsToUint((r4).yyyy)).x;
if(nativeUavAddress181<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress181]=(r5).xyzw;
vec4 nativeValue182=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.x=nativeValue182.x;
uint nativeUavAddress183=(floatBitsToUint((r4).zzzz)).x;
if(nativeUavAddress183<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress183]=(r1).xyzw;
uint nativeUavAddress184=(floatBitsToUint((r4).wwww)).x;
if(nativeUavAddress184<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress184]=(r2).xyzw;
}
return;
}

void main(){d2SourceCompute();}
