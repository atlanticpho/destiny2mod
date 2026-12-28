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
vec4 nativeValue35=fma((r0).wwww,uintBitsToFloat(uvec4(0xb1700000u,0xb0000000u,0x2ca3d70au,0x00000000u)),uintBitsToFloat(uvec4(0x42be0000u,0x40400000u,0xbc23d70au,0x00000000u)));r4.xyz=nativeValue35.xyz;
vec4 nativeValue36=((r1).wwww)*((r4).yyyy);r3.z=nativeValue36.z;
vec4 nativeValue37=sourceMin((r3).zzzz,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r3.z=nativeValue37.z;
vec4 nativeValue38=fma((r3).zzzz,uintBitsToFloat(uvec4(0x3d4cccceu,0x3d4cccceu,0x3d4cccceu,0x3d4cccceu)),uintBitsToFloat(uvec4(0x3dcccccdu,0x3dcccccdu,0x3dcccccdu,0x3dcccccdu)));r3.z=nativeValue38.z;
vec4 nativeValue39=fma((r3).yyyy,uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)),uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.z=nativeValue39.z;
vec4 nativeValue40=(uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)))+((C_cb10[0]).xxxx);r3.y=nativeValue40.y;
vec4 nativeValue41=intBitsToFloat(sourceFtoi((r3).yyyy));r3.y=nativeValue41.y;
vec4 nativeValue42=((r4).xzxx)*(uintBitsToFloat(uvec4(0x3c8ef998u,0x40490fdau,0x00000000u,0x00000000u)));r4.xy=nativeValue42.xy;
vec4 nativeAngle43=(r4).yyyy;
vec4 nativeValue43=sin(nativeAngle43);r5.x=nativeValue43.x;
vec4 nativeValue44=cos(nativeAngle43);r6.x=nativeValue44.x;
vec4 nativeValue45=((r5).xxxx)*(uintBitsToFloat(uvec4(0x00000000u,0x3f800000u,0x00000000u,0x00000000u)));r5.xyz=nativeValue45.xyz;
vec4 nativeValue46=((C_cb9[int(floatBitsToInt(r3).y)+32]).yyzx)*(-((C_cb9[int(floatBitsToInt(r3).y)+32]).zzxy));r4.yzw=nativeValue46.yzw;
vec4 nativeValue47=fma(-((C_cb9[int(floatBitsToInt(r3).y)+32]).yyzx),(C_cb9[int(floatBitsToInt(r3).y)+32]).zzxy,-((r4).yyzw));r4.yzw=nativeValue47.yzw;
vec4 nativeValue48=vec4(dot((-((C_cb9[int(floatBitsToInt(r3).y)+32]).xyzx)).xyz,((C_cb9[int(floatBitsToInt(r3).y)+32]).xyzx).xyz));r3.w=nativeValue48.w;
vec4 nativeValue49=-((r3).wwww);r7.w=nativeValue49.w;
vec4 nativeValue50=fma((C_cb9[int(floatBitsToInt(r3).y)+32]).wwww,(C_cb9[int(floatBitsToInt(r3).y)+32]).xyzx,(r4).yzwy);r7.xyz=nativeValue50.xyz;
vec4 nativeValue51=(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x3f800000u)))*((C_cb9[int(floatBitsToInt(r3).y)+32]).xyzw);r8.xyzw=nativeValue51.xyzw;
vec4 nativeValue52=fma((C_cb9[int(floatBitsToInt(r3).y)+32]).wwww,(r8).xyzw,(r7).xyzw);r7.xyzw=nativeValue52.xyzw;
vec4 nativeValue53=((r5).yzzy)*((r7).zxyy);r8.xyzw=nativeValue53.xyzw;
vec4 nativeValue54=fma(-((r5).zzzy),(r7).yyzx,(r8).xxyz);r4.yzw=nativeValue54.yzw;
vec4 nativeValue55=-((r8).wwww);r8.w=nativeValue55.w;
vec4 nativeValue56=fma((r6).xxxx,(r7).xyzx,(r4).yzwy);r8.xyz=nativeValue56.xyz;
vec4 nativeValue57=(r6).xxxx;r5.w=nativeValue57.w;
vec4 nativeValue58=fma((r7).wwww,(r5).xyzw,(r8).xyzw);r5.xyzw=nativeValue58.xyzw;
vec4 nativeValue59=((r5).yyzx)*((C_cb9[int(floatBitsToInt(r3).y)+32]).zzxy);r4.yzw=nativeValue59.yzw;
vec4 nativeValue60=fma((C_cb9[int(floatBitsToInt(r3).y)+32]).yyzx,(r5).zzxy,-((r4).yyzw));r4.yzw=nativeValue60.yzw;
vec4 nativeValue61=vec4(dot(((C_cb9[int(floatBitsToInt(r3).y)+32]).xyzx).xyz,((r5).xyzx).xyz));r3.w=nativeValue61.w;
vec4 nativeValue62=-((r3).wwww);r6.w=nativeValue62.w;
vec4 nativeValue63=fma((C_cb9[int(floatBitsToInt(r3).y)+32]).wwww,(r5).xyzx,(r4).yzwy);r6.xyz=nativeValue63.xyz;
vec4 nativeValue64=fma((r5).wwww,(C_cb9[int(floatBitsToInt(r3).y)+32]).xyzw,(r6).xyzw);r5.xyzw=nativeValue64.xyzw;
vec4 nativeValue65=fma((r3).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x2f800000u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0xbf000000u,0x00000000u,0x00000000u)));r4.yzw=nativeValue65.yzw;
vec4 nativeValue66=((r4).wwyy)*(-((C_cb9[int(floatBitsToInt(r3).y)+32]).zxyx));r6.xyzw=nativeValue66.xyzw;
vec4 nativeValue67=fma(-((r4).wyww),-((C_cb9[int(floatBitsToInt(r3).y)+32]).yzxy),(r6).xyzx);r7.xyz=nativeValue67.xyz;
vec4 nativeValue68=-((r6).wwww);r7.w=nativeValue68.w;
vec4 nativeValue69=((r4).yzwy)*((C_cb9[int(floatBitsToInt(r3).y)+32]).wwww);r6.xyz=nativeValue69.xyz;
vec4 nativeValue70=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r6.w=nativeValue70.w;
vec4 nativeValue71=((r6).xyzw)+((r7).xyzw);r6.xyzw=nativeValue71.xyzw;
vec4 nativeValue72=((r6).yyzx)*((C_cb9[int(floatBitsToInt(r3).y)+32]).zzxy);r4.yzw=nativeValue72.yzw;
vec4 nativeValue73=fma((C_cb9[int(floatBitsToInt(r3).y)+32]).yyzx,(r6).zzxy,-((r4).yyzw));r4.yzw=nativeValue73.yzw;
vec4 nativeValue74=fma((C_cb9[int(floatBitsToInt(r3).y)+32]).wwww,(r6).xxyz,(r4).yyzw);r4.yzw=nativeValue74.yzw;
vec4 nativeValue75=fma((r6).wwww,(C_cb9[int(floatBitsToInt(r3).y)+32]).xxyz,(r4).yyzw);r4.yzw=nativeValue75.yzw;
vec4 nativeValue76=((r4).yzyw)+((C_cb9[int(floatBitsToInt(r3).y)+0]).xyxz);r3.xyw=nativeValue76.xyw;
vec4 nativeValue77=fma((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x2ea50657u,0x3048420fu,0x2f129931u)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0xbf90e6c9u,0x3edacd9fu)));r4.yzw=nativeValue77.yzw;
vec4 nativeValue78=uintBitsToFloat(uvec4(greaterThanEqual((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x4ece81aau,0x4f1c28f6u,0x4f800000u))))*0xffffffffu);r6.xyzw=nativeValue78.xyzw;
vec4 nativeValue79=uintBitsToFloat((floatBitsToUint((r6).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r6.xyzw=nativeValue79.xyzw;
vec4 nativeValue80=((r6).yzwy)+((r6).xyzx);r6.xyz=nativeValue80.xyz;
vec4 nativeValue81=((r6).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r6.xyz=nativeValue81.xyz;
vec4 nativeValue82=((r6).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r6.xyz=nativeValue82.xyz;
vec4 nativeValue83=fract((r6).xyzx);r6.xyz=nativeValue83.xyz;
vec4 nativeValue84=((r4).yyzw)*((r6).xxyz);r4.yzw=nativeValue84.yzw;
vec4 nativeValue85=((r4).yyzy)+((r4).yyzy);r4.yz=nativeValue85.yz;
vec4 nativeValue86=((r4).zzzz)+((r4).yyyy);r0.w=nativeValue86.w;
vec4 nativeValue87=sourceSat(fma((r4).wwww,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r0).wwww));r0.w=nativeValue87.w;
vec4 nativeValue88=fma((r0).wwww,uintBitsToFloat(uvec4(0x40c00000u,0x40c00000u,0x40c00000u,0x40c00000u)),uintBitsToFloat(uvec4(0xc0400000u,0xc0400000u,0xc0400000u,0xc0400000u)));r6.w=nativeValue88.w;
vec4 nativeValue89=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue89.z;
vec4 nativeValue90=vec4(floatBitsToUint((r0).zzzz));r0.z=nativeValue90.z;
vec4 nativeValue91=((r0).zzzz)*(uintBitsToFloat(uvec4(0x30c90fdbu,0x30c90fdbu,0x30c90fdbu,0x30c90fdbu)));r0.z=nativeValue91.z;
vec4 nativeAngle92=(r0).zzzz;
vec4 nativeValue92=sin(nativeAngle92);r7.x=nativeValue92.x;
vec4 nativeValue93=cos(nativeAngle92);r8.x=nativeValue93.x;
vec4 nativeValue94=((r3).zzzz)*((r7).xxxx);r7.y=nativeValue94.y;
vec4 nativeValue95=((r3).zzzz)*((r8).xxxx);r7.z=nativeValue95.z;
vec4 nativeAngle96=(r4).xxxx;
vec4 nativeValue96=sin(nativeAngle96);r4.x=nativeValue96.x;
vec4 nativeValue97=cos(nativeAngle96);r8.x=nativeValue97.x;
vec4 nativeValue98=vec4(dot(((r7).yzyy).xy,((r7).yzyy).xy));r0.z=nativeValue98.z;
vec4 nativeValue99=sqrt((r0).zzzz);r0.z=nativeValue99.z;
vec4 nativeValue100=sourceMax((r0).zzzz,uintBitsToFloat(uvec4(0x38d1b717u,0x38d1b717u,0x38d1b717u,0x38d1b717u)));r0.z=nativeValue100.z;
vec4 nativeValue101=((r7).yyyz)/((r0).zzzz);r0.zw=nativeValue101.zw;
vec4 nativeValue102=((r4).xxxx)*((r0).zzwz);r8.yz=nativeValue102.yz;
vec4 nativeValue103=((r8).xyzx)*(uintBitsToFloat(uvec4(0x3dcccccdu,0x3dcccccdu,0x3dcccccdu,0x00000000u)));r4.xyz=nativeValue103.xyz;
vec4 nativeValue104=((C_cb9[int(floatBitsToInt(r0).y)+0]).zxyz)*((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy);r8.xyz=nativeValue104.xyz;
vec4 nativeValue105=fma((C_cb9[int(floatBitsToInt(r0).y)+0]).yzxy,(C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz,-((r8).xyzx));r8.xyz=nativeValue105.xyz;
vec4 nativeValue106=vec4(dot(((C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx).xyz,((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx).xyz));r0.z=nativeValue106.z;
vec4 nativeValue107=-((r0).zzzz);r8.w=nativeValue107.w;
vec4 nativeValue108=(C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx;r9.xyz=nativeValue108.xyz;
vec4 nativeValue109=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r9.w=nativeValue109.w;
vec4 nativeValue110=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r9).xyzw,(r8).xyzw);r8.xyzw=nativeValue110.xyzw;
vec4 nativeValue111=((r8).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz));r9.xyz=nativeValue111.xyz;
vec4 nativeValue112=fma(-((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy),(r8).zxyz,-((r9).xyzx));r9.xyz=nativeValue112.xyz;
vec4 nativeValue113=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r8).xyzx,(r9).xyzx);r8.xyz=nativeValue113.xyz;
vec4 nativeValue114=fma((r8).wwww,-((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx),(r8).xyzx);r8.xyz=nativeValue114.xyz;
vec4 nativeValue115=((r5).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz));r9.xyz=nativeValue115.xyz;
vec4 nativeValue116=fma(-((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy),(r5).zxyz,-((r9).xyzx));r9.xyz=nativeValue116.xyz;
vec4 nativeValue117=vec4(dot((-((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx)).xyz,((r5).xyzx).xyz));r0.z=nativeValue117.z;
vec4 nativeValue118=-((r0).zzzz);r10.w=nativeValue118.w;
vec4 nativeValue119=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r5).xyzx,(r9).xyzx);r10.xyz=nativeValue119.xyz;
vec4 nativeValue120=(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x3f800000u)))*((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzw);r9.xyzw=nativeValue120.xyzw;
vec4 nativeValue121=fma((r5).wwww,(r9).xyzw,(r10).xyzw);r5.xyzw=nativeValue121.xyzw;
vec4 nativeValue122=((r3).wxyw)*((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy);r9.xyz=nativeValue122.xyz;
vec4 nativeValue123=fma((r3).ywxy,(C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz,-((r9).xyzx));r9.xyz=nativeValue123.xyz;
vec4 nativeValue124=vec4(dot(((r3).xywx).xyz,((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx).xyz));r0.z=nativeValue124.z;
vec4 nativeValue125=-((r0).zzzz);r9.w=nativeValue125.w;
vec4 nativeValue126=((r3).xywx)*((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww);r3.xyz=nativeValue126.xyz;
vec4 nativeValue127=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r3.w=nativeValue127.w;
vec4 nativeValue128=((r3).xyzw)+((r9).xyzw);r3.xyzw=nativeValue128.xyzw;
vec4 nativeValue129=((r3).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz));r9.xyz=nativeValue129.xyz;
vec4 nativeValue130=fma(-((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy),(r3).zxyz,-((r9).xyzx));r9.xyz=nativeValue130.xyz;
vec4 nativeValue131=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r3).xyzx,(r9).xyzx);r3.xyz=nativeValue131.xyz;
vec4 nativeValue132=fma((r3).wwww,-((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx),(r3).xyzx);r3.xyz=nativeValue132.xyz;
vec4 nativeValue133=((r3).xyzx)+(-((r8).xyzx));r3.xyz=nativeValue133.xyz;
vec4 nativeValue134=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r7.xw=nativeValue134.xw;
vec4 nativeValue135=(-((r5).yzxy))*((r7).zwyz);r8.xyz=nativeValue135.xyz;
vec4 nativeValue136=fma((r7).yzwy,-((r5).zxyz),-((r8).xyzx));r8.xyz=nativeValue136.xyz;
vec4 nativeValue137=vec4(dot(((r7).yzyy).xy,(-((r5).yzyy)).xy));r0.z=nativeValue137.z;
vec4 nativeValue138=-((r0).zzzz);r8.w=nativeValue138.w;
vec4 nativeValue139=fma((r5).wwww,(r7).xyzw,(r8).xyzw);r7.xyzw=nativeValue139.xyzw;
vec4 nativeValue140=((r5).zxyz)*((r7).yzxy);r8.xyz=nativeValue140.xyz;
vec4 nativeValue141=fma((r5).yzxy,(r7).zxyz,-((r8).xyzx));r8.xyz=nativeValue141.xyz;
vec4 nativeValue142=fma((r5).wwww,(r7).xyzx,(r8).xyzx);r7.xyz=nativeValue142.xyz;
vec4 nativeValue143=fma((r7).wwww,(r5).xyzx,(r7).xyzx);r7.xyz=nativeValue143.xyz;
vec4 nativeValue144=((r3).xyzx)+((r7).xyzx);r3.xyz=nativeValue144.xyz;
vec4 nativeValue145=((r4).zxyz)*(-((r5).yzxy));r7.xyz=nativeValue145.xyz;
vec4 nativeValue146=fma((r4).yzxy,-((r5).zxyz),-((r7).xyzx));r7.xyz=nativeValue146.xyz;
vec4 nativeValue147=vec4(dot(((r4).xyzx).xyz,(-((r5).xyzx)).xyz));r0.z=nativeValue147.z;
vec4 nativeValue148=-((r0).zzzz);r7.w=nativeValue148.w;
vec4 nativeValue149=((r4).xyzx)*((r5).wwww);r4.xyz=nativeValue149.xyz;
vec4 nativeValue150=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r4.w=nativeValue150.w;
vec4 nativeValue151=((r4).xyzw)+((r7).xyzw);r4.xyzw=nativeValue151.xyzw;
vec4 nativeValue152=((r4).yzxy)*((r5).zxyz);r7.xyz=nativeValue152.xyz;
vec4 nativeValue153=fma((r5).yzxy,(r4).zxyz,-((r7).xyzx));r7.xyz=nativeValue153.xyz;
vec4 nativeValue154=fma((r5).wwww,(r4).xyzx,(r7).xyzx);r4.xyz=nativeValue154.xyz;
vec4 nativeValue155=fma((r4).wwww,(r5).xyzx,(r4).xyzx);r4.xyz=nativeValue155.xyz;
vec4 nativeValue156=((r3).zxyz)*(-((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy));r5.xyz=nativeValue156.xyz;
vec4 nativeValue157=fma((r3).yzxy,-((C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz),-((r5).xyzx));r5.xyz=nativeValue157.xyz;
vec4 nativeValue158=vec4(dot(((r3).xyzx).xyz,(-((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx)).xyz));r0.z=nativeValue158.z;
vec4 nativeValue159=-((r0).zzzz);r5.w=nativeValue159.w;
vec4 nativeValue160=((r3).xyzx)*((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww);r7.xyz=nativeValue160.xyz;
vec4 nativeValue161=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r7.w=nativeValue161.w;
vec4 nativeValue162=((r5).xyzw)+((r7).xyzw);r5.xyzw=nativeValue162.xyzw;
vec4 nativeValue163=((r5).yzxy)*((C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz);r7.xyz=nativeValue163.xyz;
vec4 nativeValue164=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy,(r5).zxyz,-((r7).xyzx));r7.xyz=nativeValue164.xyz;
vec4 nativeValue165=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r5).xyzx,(r7).xyzx);r5.xyz=nativeValue165.xyz;
vec4 nativeValue166=fma((r5).wwww,(C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx,(r5).xyzx);r5.xyz=nativeValue166.xyz;
vec4 nativeValue167=((r5).xxyz)+((C_cb9[int(floatBitsToInt(r0).y)+0]).xxyz);r0.yzw=nativeValue167.yzw;
vec4 nativeValue168=((r0).yyzw)+(-((C_cb12[7]).xxyz));r0.yzw=nativeValue168.yzw;
vec4 nativeValue169=vec4(dot(((r0).yzwy).xyz,((r0).yzwy).xyz));r0.y=nativeValue169.y;
vec4 nativeValue170=sqrt((r0).yyyy);r6.y=nativeValue170.y;
vec4 nativeValue171=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000005u,0x00000005u,0x00000005u,0x00000005u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).xxxx));r0.x=nativeValue171.x;
vec4 nativeValue172=uintBitsToFloat(uvec4(0x47c35000u,0x47c35000u,0x47c35000u,0x47c35000u));r4.w=nativeValue172.w;
uint nativeUavAddress173=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress173<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress173]=(r4).xyzw;
vec4 nativeValue174=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r4.xyzw=nativeValue174.xyzw;
vec4 nativeValue175=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r3.w=nativeValue175.w;
uint nativeUavAddress176=(floatBitsToUint((r4).xxxx)).x;
if(nativeUavAddress176<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress176]=(r3).xyzw;
vec4 nativeValue177=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r6.xz=nativeValue177.xz;
uint nativeUavAddress178=(floatBitsToUint((r4).yyyy)).x;
if(nativeUavAddress178<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress178]=(r6).xyzw;
vec4 nativeValue179=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.x=nativeValue179.x;
uint nativeUavAddress180=(floatBitsToUint((r4).zzzz)).x;
if(nativeUavAddress180<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress180]=(r1).xyzw;
uint nativeUavAddress181=(floatBitsToUint((r4).wwww)).x;
if(nativeUavAddress181<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress181]=(r2).xyzw;
}
return;
}

void main(){d2SourceCompute();}
