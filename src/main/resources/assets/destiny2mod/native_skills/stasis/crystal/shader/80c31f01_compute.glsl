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
vec4 nativeValue27=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue27.z;
vec4 nativeValue28=vec4(floatBitsToUint((r0).zzzz));r3.x=nativeValue28.x;
vec4 nativeValue29=((r3).xxxx)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r2.w=nativeValue29.w;
vec4 nativeValue30=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue30.z;
vec4 nativeValue31=vec4(floatBitsToUint((r0).zzzz));r3.x=nativeValue31.x;
vec4 nativeValue32=((r3).xxxx)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r3.x=nativeValue32.x;
vec4 nativeValue33=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue33.z;
vec4 nativeValue34=vec4(floatBitsToUint((r0).zzzz));r4.x=nativeValue34.x;
vec4 nativeValue35=((r4).xxxx)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r3.y=nativeValue35.y;
vec4 nativeValue36=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue36.z;
vec4 nativeValue37=vec4(floatBitsToUint((r0).zzzz));r4.x=nativeValue37.x;
vec4 nativeValue38=((r4).xxxx)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r3.z=nativeValue38.z;
vec4 nativeValue39=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue39.z;
vec4 nativeValue40=vec4(floatBitsToUint((r0).zzzz));r4.x=nativeValue40.x;
vec4 nativeValue41=((r4).xxxx)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r3.w=nativeValue41.w;
vec4 nativeValue42=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue42.z;
vec4 nativeValue43=vec4(floatBitsToUint((r0).zzzz));r4.x=nativeValue43.x;
vec4 nativeValue44=((r4).xxxx)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r4.x=nativeValue44.x;
vec4 nativeValue45=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue45.z;
vec4 nativeValue46=vec4(floatBitsToUint((r0).zzzz));r5.x=nativeValue46.x;
vec4 nativeValue47=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue47.z;
vec4 nativeValue48=vec4(floatBitsToUint((r0).zzzz));r5.y=nativeValue48.y;
vec4 nativeValue49=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue49.z;
vec4 nativeValue50=vec4(floatBitsToUint((r0).zzzz));r5.z=nativeValue50.z;
vec4 nativeValue51=((r5).yyyz)*(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x2f800000u,0x2f800000u)));r4.zw=nativeValue51.zw;
vec4 nativeValue52=((r0).wwww)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r2.z=nativeValue52.z;
vec4 nativeValue53=fma((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0xb1700000u,0x2ca3d70au)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x42be0000u,0xbc23d70au)));r5.zw=nativeValue53.zw;
vec4 nativeValue54=fma((r5).yyyy,uintBitsToFloat(uvec4(0x30900000u,0x30900000u,0x30900000u,0x30900000u)),uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r2.x=nativeValue54.x;
vec4 nativeValue55=(uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)))+((C_cb10[0]).xxxx);r5.y=nativeValue55.y;
vec4 nativeValue56=intBitsToFloat(sourceFtoi((r5).yyyy));r5.y=nativeValue56.y;
vec4 nativeValue57=((r5).zzzw)*(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3c8ef998u,0x40490fdau)));r5.zw=nativeValue57.zw;
vec4 nativeAngle58=(r5).wwww;
vec4 nativeValue58=sin(nativeAngle58);r6.x=nativeValue58.x;
vec4 nativeValue59=cos(nativeAngle58);r7.x=nativeValue59.x;
vec4 nativeValue60=((r6).xxxx)*(uintBitsToFloat(uvec4(0x00000000u,0x3f800000u,0x00000000u,0x00000000u)));r6.xyz=nativeValue60.xyz;
vec4 nativeValue61=((C_cb9[int(floatBitsToInt(r5).y)+32]).yyzx)*(-((C_cb9[int(floatBitsToInt(r5).y)+32]).zzxy));r7.yzw=nativeValue61.yzw;
vec4 nativeValue62=fma(-((C_cb9[int(floatBitsToInt(r5).y)+32]).yyzx),(C_cb9[int(floatBitsToInt(r5).y)+32]).zzxy,-((r7).yyzw));r7.yzw=nativeValue62.yzw;
vec4 nativeValue63=vec4(dot((-((C_cb9[int(floatBitsToInt(r5).y)+32]).xyzx)).xyz,((C_cb9[int(floatBitsToInt(r5).y)+32]).xyzx).xyz));r5.w=nativeValue63.w;
vec4 nativeValue64=-((r5).wwww);r8.w=nativeValue64.w;
vec4 nativeValue65=fma((C_cb9[int(floatBitsToInt(r5).y)+32]).wwww,(C_cb9[int(floatBitsToInt(r5).y)+32]).xyzx,(r7).yzwy);r8.xyz=nativeValue65.xyz;
vec4 nativeValue66=(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x3f800000u)))*((C_cb9[int(floatBitsToInt(r5).y)+32]).xyzw);r9.xyzw=nativeValue66.xyzw;
vec4 nativeValue67=fma((C_cb9[int(floatBitsToInt(r5).y)+32]).wwww,(r9).xyzw,(r8).xyzw);r8.xyzw=nativeValue67.xyzw;
vec4 nativeValue68=((r6).yzzy)*((r8).zxyy);r9.xyzw=nativeValue68.xyzw;
vec4 nativeValue69=fma(-((r6).zzzy),(r8).yyzx,(r9).xxyz);r7.yzw=nativeValue69.yzw;
vec4 nativeValue70=-((r9).wwww);r9.w=nativeValue70.w;
vec4 nativeValue71=fma((r7).xxxx,(r8).xyzx,(r7).yzwy);r9.xyz=nativeValue71.xyz;
vec4 nativeValue72=(r7).xxxx;r6.w=nativeValue72.w;
vec4 nativeValue73=fma((r8).wwww,(r6).xyzw,(r9).xyzw);r6.xyzw=nativeValue73.xyzw;
vec4 nativeValue74=((r6).yzxy)*((C_cb9[int(floatBitsToInt(r5).y)+32]).zxyz);r7.xyz=nativeValue74.xyz;
vec4 nativeValue75=fma((C_cb9[int(floatBitsToInt(r5).y)+32]).yzxy,(r6).zxyz,-((r7).xyzx));r7.xyz=nativeValue75.xyz;
vec4 nativeValue76=vec4(dot(((C_cb9[int(floatBitsToInt(r5).y)+32]).xyzx).xyz,((r6).xyzx).xyz));r5.w=nativeValue76.w;
vec4 nativeValue77=-((r5).wwww);r8.w=nativeValue77.w;
vec4 nativeValue78=fma((C_cb9[int(floatBitsToInt(r5).y)+32]).wwww,(r6).xyzx,(r7).xyzx);r8.xyz=nativeValue78.xyz;
vec4 nativeValue79=fma((r6).wwww,(C_cb9[int(floatBitsToInt(r5).y)+32]).xyzw,(r8).xyzw);r6.xyzw=nativeValue79.xyzw;
vec4 nativeValue80=((r5).xxxx)*(uintBitsToFloat(uvec4(0x2f800000u,0x30a00000u,0x00000000u,0x00000000u)));r7.xyz=nativeValue80.xyz;
vec4 nativeValue81=sourceSat((C_cb0[2]).zzzz);r5.x=nativeValue81.x;
vec4 nativeValue82=((r5).xxxx)*(uintBitsToFloat(uvec4(0x3e59df55u,0x3e59df55u,0x3e59df55u,0x3e59df55u)));r5.w=nativeValue82.w;
vec4 nativeValue83=fma((r5).xxxx,uintBitsToFloat(uvec4(0x3f81a249u,0x3f81a249u,0x3f81a249u,0x3f81a249u)),uintBitsToFloat(uvec4(0xbe66f199u,0xbe66f199u,0xbe66f199u,0xbe66f199u)));r7.w=nativeValue83.w;
vec4 nativeValue84=((r5).xxxx)*((r5).xxxx);r5.x=nativeValue84.x;
vec4 nativeValue85=sourceSat(fma((r7).wwww,(r5).xxxx,(r5).wwww));r5.x=nativeValue85.x;
vec4 nativeValue86=((r5).xxxx)*((r7).yyzz);r7.yzw=nativeValue86.yzw;
vec4 nativeValue87=((r7).wwyy)*(-((C_cb9[int(floatBitsToInt(r5).y)+32]).zxyx));r8.xyzw=nativeValue87.xyzw;
vec4 nativeValue88=fma(-((r7).wyww),-((C_cb9[int(floatBitsToInt(r5).y)+32]).yzxy),(r8).xyzx);r9.xyz=nativeValue88.xyz;
vec4 nativeValue89=-((r8).wwww);r9.w=nativeValue89.w;
vec4 nativeValue90=((r7).yzwy)*((C_cb9[int(floatBitsToInt(r5).y)+32]).wwww);r8.xyz=nativeValue90.xyz;
vec4 nativeValue91=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r8.w=nativeValue91.w;
vec4 nativeValue92=((r8).xyzw)+((r9).xyzw);r8.xyzw=nativeValue92.xyzw;
vec4 nativeValue93=((r8).yyzx)*((C_cb9[int(floatBitsToInt(r5).y)+32]).zzxy);r7.yzw=nativeValue93.yzw;
vec4 nativeValue94=fma((C_cb9[int(floatBitsToInt(r5).y)+32]).yyzx,(r8).zzxy,-((r7).yyzw));r7.yzw=nativeValue94.yzw;
vec4 nativeValue95=fma((C_cb9[int(floatBitsToInt(r5).y)+32]).wwww,(r8).xxyz,(r7).yyzw);r7.yzw=nativeValue95.yzw;
vec4 nativeValue96=fma((r8).wwww,(C_cb9[int(floatBitsToInt(r5).y)+32]).xxyz,(r7).yyzw);r7.yzw=nativeValue96.yzw;
vec4 nativeValue97=((r7).yzyw)+((C_cb9[int(floatBitsToInt(r5).y)+0]).xyxz);r5.xyw=nativeValue97.xyw;
vec4 nativeValue98=fma((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x2ea50657u,0x3048420fu,0x2f129931u)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0xbf90e6c9u,0x3edacd9fu)));r7.yzw=nativeValue98.yzw;
vec4 nativeValue99=uintBitsToFloat(uvec4(greaterThanEqual((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x4ece81aau,0x4f1c28f6u,0x4f800000u))))*0xffffffffu);r8.xyzw=nativeValue99.xyzw;
vec4 nativeValue100=uintBitsToFloat((floatBitsToUint((r8).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r8.xyzw=nativeValue100.xyzw;
vec4 nativeValue101=((r8).yzwy)+((r8).xyzx);r8.xyz=nativeValue101.xyz;
vec4 nativeValue102=((r8).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r8.xyz=nativeValue102.xyz;
vec4 nativeValue103=((r8).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r8.xyz=nativeValue103.xyz;
vec4 nativeValue104=fract((r8).xyzx);r8.xyz=nativeValue104.xyz;
vec4 nativeValue105=((r7).yyzw)*((r8).xxyz);r7.yzw=nativeValue105.yzw;
vec4 nativeValue106=((r7).yyzy)+((r7).yyzy);r7.yz=nativeValue106.yz;
vec4 nativeValue107=((r7).zzzz)+((r7).yyyy);r0.w=nativeValue107.w;
vec4 nativeValue108=sourceSat(fma((r7).wwww,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r0).wwww));r0.w=nativeValue108.w;
vec4 nativeValue109=fma((r0).wwww,uintBitsToFloat(uvec4(0x40c00000u,0x40c00000u,0x40c00000u,0x40c00000u)),uintBitsToFloat(uvec4(0xc0400000u,0xc0400000u,0xc0400000u,0xc0400000u)));r1.y=nativeValue109.y;
vec4 nativeValue110=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue110.z;
vec4 nativeValue111=vec4(floatBitsToUint((r0).zzzz));r0.z=nativeValue111.z;
vec4 nativeValue112=((r0).zzzz)*(uintBitsToFloat(uvec4(0x30c90fdbu,0x30c90fdbu,0x30c90fdbu,0x30c90fdbu)));r0.z=nativeValue112.z;
vec4 nativeAngle113=(r0).zzzz;
vec4 nativeValue113=sin(nativeAngle113);r8.x=nativeValue113.x;
vec4 nativeValue114=cos(nativeAngle113);r9.x=nativeValue114.x;
vec4 nativeValue115=((r8).xxxx)*((C_cb0[3]).xxxx);r8.y=nativeValue115.y;
vec4 nativeValue116=((r9).xxxx)*((C_cb0[3]).xxxx);r8.z=nativeValue116.z;
vec4 nativeAngle117=(r5).zzzz;
vec4 nativeValue117=sin(nativeAngle117);r9.x=nativeValue117.x;
vec4 nativeValue118=cos(nativeAngle117);r10.x=nativeValue118.x;
vec4 nativeValue119=vec4(dot(((r8).yzyy).xy,((r8).yzyy).xy));r0.z=nativeValue119.z;
vec4 nativeValue120=sqrt((r0).zzzz);r0.z=nativeValue120.z;
vec4 nativeValue121=sourceMax((r0).zzzz,uintBitsToFloat(uvec4(0x38d1b717u,0x38d1b717u,0x38d1b717u,0x38d1b717u)));r0.z=nativeValue121.z;
vec4 nativeValue122=((r8).yyyz)/((r0).zzzz);r0.zw=nativeValue122.zw;
vec4 nativeValue123=((r9).xxxx)*((r0).zzwz);r10.yz=nativeValue123.yz;
vec4 nativeValue124=((r10).xxyz)*(uintBitsToFloat(uvec4(0x00000000u,0x41300000u,0x41300000u,0x41300000u)));r7.yzw=nativeValue124.yzw;
vec4 nativeValue125=((C_cb9[int(floatBitsToInt(r0).y)+0]).zxyz)*((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy);r9.xyz=nativeValue125.xyz;
vec4 nativeValue126=fma((C_cb9[int(floatBitsToInt(r0).y)+0]).yzxy,(C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz,-((r9).xyzx));r9.xyz=nativeValue126.xyz;
vec4 nativeValue127=vec4(dot(((C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx).xyz,((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx).xyz));r0.z=nativeValue127.z;
vec4 nativeValue128=-((r0).zzzz);r9.w=nativeValue128.w;
vec4 nativeValue129=(C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx;r10.xyz=nativeValue129.xyz;
vec4 nativeValue130=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r10.w=nativeValue130.w;
vec4 nativeValue131=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r10).xyzw,(r9).xyzw);r9.xyzw=nativeValue131.xyzw;
vec4 nativeValue132=((r9).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz));r10.xyz=nativeValue132.xyz;
vec4 nativeValue133=fma(-((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy),(r9).zxyz,-((r10).xyzx));r10.xyz=nativeValue133.xyz;
vec4 nativeValue134=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r9).xyzx,(r10).xyzx);r9.xyz=nativeValue134.xyz;
vec4 nativeValue135=fma((r9).wwww,-((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx),(r9).xyzx);r9.xyz=nativeValue135.xyz;
vec4 nativeValue136=((r6).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz));r10.xyz=nativeValue136.xyz;
vec4 nativeValue137=fma(-((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy),(r6).zxyz,-((r10).xyzx));r10.xyz=nativeValue137.xyz;
vec4 nativeValue138=vec4(dot((-((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx)).xyz,((r6).xyzx).xyz));r0.z=nativeValue138.z;
vec4 nativeValue139=-((r0).zzzz);r11.w=nativeValue139.w;
vec4 nativeValue140=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r6).xyzx,(r10).xyzx);r11.xyz=nativeValue140.xyz;
vec4 nativeValue141=(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x3f800000u)))*((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzw);r10.xyzw=nativeValue141.xyzw;
vec4 nativeValue142=fma((r6).wwww,(r10).xyzw,(r11).xyzw);r6.xyzw=nativeValue142.xyzw;
vec4 nativeValue143=((r5).wxyw)*((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy);r10.xyz=nativeValue143.xyz;
vec4 nativeValue144=fma((r5).ywxy,(C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz,-((r10).xyzx));r10.xyz=nativeValue144.xyz;
vec4 nativeValue145=vec4(dot(((r5).xywx).xyz,((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx).xyz));r0.z=nativeValue145.z;
vec4 nativeValue146=-((r0).zzzz);r10.w=nativeValue146.w;
vec4 nativeValue147=((r5).xywx)*((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww);r5.xyz=nativeValue147.xyz;
vec4 nativeValue148=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r5.w=nativeValue148.w;
vec4 nativeValue149=((r5).xyzw)+((r10).xyzw);r5.xyzw=nativeValue149.xyzw;
vec4 nativeValue150=((r5).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz));r10.xyz=nativeValue150.xyz;
vec4 nativeValue151=fma(-((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy),(r5).zxyz,-((r10).xyzx));r10.xyz=nativeValue151.xyz;
vec4 nativeValue152=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r5).xyzx,(r10).xyzx);r5.xyz=nativeValue152.xyz;
vec4 nativeValue153=fma((r5).wwww,-((C_cb9[int(floatBitsToInt(r0).y)+32]).xxyz),(r5).xxyz);r0.yzw=nativeValue153.yzw;
vec4 nativeValue154=((r0).yyzw)+(-((r9).xxyz));r0.yzw=nativeValue154.yzw;
vec4 nativeValue155=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r8.xw=nativeValue155.xw;
vec4 nativeValue156=(-((r6).yzxy))*((r8).zwyz);r5.xyz=nativeValue156.xyz;
vec4 nativeValue157=fma((r8).yzwy,-((r6).zxyz),-((r5).xyzx));r5.xyz=nativeValue157.xyz;
vec4 nativeValue158=vec4(dot(((r8).yzyy).xy,(-((r6).yzyy)).xy));r9.x=nativeValue158.x;
vec4 nativeValue159=-((r9).xxxx);r5.w=nativeValue159.w;
vec4 nativeValue160=fma((r6).wwww,(r8).xyzw,(r5).xyzw);r5.xyzw=nativeValue160.xyzw;
vec4 nativeValue161=((r5).yzxy)*((r6).zxyz);r8.xyz=nativeValue161.xyz;
vec4 nativeValue162=fma((r6).yzxy,(r5).zxyz,-((r8).xyzx));r8.xyz=nativeValue162.xyz;
vec4 nativeValue163=fma((r6).wwww,(r5).xyzx,(r8).xyzx);r5.xyz=nativeValue163.xyz;
vec4 nativeValue164=fma((r5).wwww,(r6).xyzx,(r5).xyzx);r5.xyz=nativeValue164.xyz;
vec4 nativeValue165=((r0).yzwy)+((r5).xyzx);r5.xyz=nativeValue165.xyz;
vec4 nativeValue166=(-((r6).yyzx))*((r7).wwyz);r0.yzw=nativeValue166.yzw;
vec4 nativeValue167=fma((r7).zwyz,-((r6).zxyz),-((r0).yzwy));r8.xyz=nativeValue167.xyz;
vec4 nativeValue168=vec4(dot(((r7).yzwy).xyz,(-((r6).xyzx)).xyz));r0.y=nativeValue168.y;
vec4 nativeValue169=-((r0).yyyy);r8.w=nativeValue169.w;
vec4 nativeValue170=((r7).yzwy)*((r6).wwww);r9.xyz=nativeValue170.xyz;
vec4 nativeValue171=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r9.w=nativeValue171.w;
vec4 nativeValue172=((r8).xyzw)+((r9).xyzw);r8.xyzw=nativeValue172.xyzw;
vec4 nativeValue173=((r6).zzxy)*((r8).yyzx);r0.yzw=nativeValue173.yzw;
vec4 nativeValue174=fma((r6).yyzx,(r8).zzxy,-((r0).yyzw));r0.yzw=nativeValue174.yzw;
vec4 nativeValue175=fma((r6).wwww,(r8).xxyz,(r0).yyzw);r0.yzw=nativeValue175.yzw;
vec4 nativeValue176=fma((r8).wwww,(r6).xyzx,(r0).yzwy);r6.xyz=nativeValue176.xyz;
vec4 nativeValue177=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000006u,0x00000006u,0x00000006u,0x00000006u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).xxxx));r0.x=nativeValue177.x;
vec4 nativeValue178=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r6.w=nativeValue178.w;
uint nativeUavAddress179=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress179<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress179]=(r6).xyzw;
vec4 nativeValue180=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r6.xyzw=nativeValue180.xyzw;
vec4 nativeValue181=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r5.w=nativeValue181.w;
uint nativeUavAddress182=(floatBitsToUint((r6).xxxx)).x;
if(nativeUavAddress182<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress182]=(r5).xyzw;
vec4 nativeValue183=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.xz=nativeValue183.xz;
uint nativeUavAddress184=(floatBitsToUint((r6).yyyy)).x;
if(nativeUavAddress184<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress184]=(r1).xyzw;
uint nativeUavAddress185=(floatBitsToUint((r6).zzzz)).x;
if(nativeUavAddress185<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress185]=(r2).xyzw;
uint nativeUavAddress186=(floatBitsToUint((r6).wwww)).x;
if(nativeUavAddress186<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress186]=(r3).xyzw;
vec4 nativeValue187=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000005u,0x00000005u,0x00000005u,0x00000005u)))));r0.y=nativeValue187.y;
vec4 nativeValue188=(r7).xxxx;r4.y=nativeValue188.y;
uint nativeUavAddress189=(floatBitsToUint((r0).yyyy)).x;
if(nativeUavAddress189<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress189]=(r4).xyzw;
}
return;
}

void main(){d2SourceCompute();}
