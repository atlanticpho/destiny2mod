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
vec4 nativeValue27=((r0).wwww)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r2.x=nativeValue27.x;
vec4 nativeValue28=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue28.z;
vec4 nativeValue29=vec4(floatBitsToUint((r0).zzzz));r0.w=nativeValue29.w;
vec4 nativeValue30=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue30.z;
vec4 nativeValue31=vec4(floatBitsToUint((r0).zzzz));r3.x=nativeValue31.x;
vec4 nativeValue32=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue32.z;
vec4 nativeValue33=vec4(floatBitsToUint((r0).zzzz));r3.y=nativeValue33.y;
vec4 nativeValue34=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue34.z;
vec4 nativeValue35=vec4(floatBitsToUint((r0).zzzz));r3.z=nativeValue35.z;
vec4 nativeValue36=((r3).zzzz)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r4.x=nativeValue36.x;
vec4 nativeValue37=((r0).wwww)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r2.y=nativeValue37.y;
vec4 nativeValue38=fma((r0).wwww,uintBitsToFloat(uvec4(0x2f5d1740u,0x2f5d1740u,0x2f5d1740u,0x2f5d1740u)),uintBitsToFloat(uvec4(0x3e0ba301u,0x3e0ba301u,0x3e0ba301u,0x3e0ba301u)));r0.w=nativeValue38.w;
vec4 nativeValue39=((r2).yyyy)*((r2).yyyy);r3.z=nativeValue39.z;
vec4 nativeValue40=((r0).wwww)*((r3).zzzz);r0.w=nativeValue40.w;
vec4 nativeValue41=fma((r0).wwww,uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)),uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r0.w=nativeValue41.w;
vec4 nativeValue42=((r3).xxxy)*(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x2f800000u,0x2f800000u)));r2.zw=nativeValue42.zw;
vec4 nativeValue43=fma((r3).yyyy,uintBitsToFloat(uvec4(0x2fc00000u,0x2fc00000u,0x2fc00000u,0x2fc00000u)),uintBitsToFloat(uvec4(0x40400000u,0x40400000u,0x40400000u,0x40400000u)));r1.z=nativeValue43.z;
vec4 nativeValue44=(uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)))+((C_cb10[0]).xxxx);r3.y=nativeValue44.y;
vec4 nativeValue45=intBitsToFloat(sourceFtoi((r3).yyyy));r3.y=nativeValue45.y;
vec4 nativeValue46=fma((r3).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x2f000000u)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0xbf000000u)));r3.xzw=nativeValue46.xzw;
vec4 nativeValue47=((r3).xxzw)+((C_cb9[int(floatBitsToInt(r3).y)+0]).xxyz);r3.xzw=nativeValue47.xzw;
vec4 nativeValue48=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue48.z;
vec4 nativeValue49=vec4(floatBitsToUint((r0).zzzz));r0.z=nativeValue49.z;
vec4 nativeValue50=((r0).zzzz)*(uintBitsToFloat(uvec4(0x30c90fdbu,0x30c90fdbu,0x30c90fdbu,0x30c90fdbu)));r0.z=nativeValue50.z;
vec4 nativeAngle51=(r0).zzzz;
vec4 nativeValue51=sin(nativeAngle51);r5.x=nativeValue51.x;
vec4 nativeValue52=cos(nativeAngle51);r6.x=nativeValue52.x;
vec4 nativeValue53=((r0).wwww)*((r5).xxxx);r5.y=nativeValue53.y;
vec4 nativeValue54=((r0).wwww)*((r6).xxxx);r5.z=nativeValue54.z;
vec4 nativeValue55=vec4(dot(((r5).yzyy).xy,((r5).yzyy).xy));r0.z=nativeValue55.z;
vec4 nativeValue56=inversesqrt((r0).zzzz);r6.x=nativeValue56.x;
vec4 nativeValue57=((r5).yyzy)*((r6).xxxx);r6.yz=nativeValue57.yz;
vec4 nativeValue58=((r6).xyzx)*(uintBitsToFloat(uvec4(0x80000000u,0xbf000000u,0xbf000000u,0x00000000u)));r6.xyz=nativeValue58.xyz;
vec4 nativeValue59=((C_cb9[int(floatBitsToInt(r0).y)+0]).zxyz)*((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy);r7.xyz=nativeValue59.xyz;
vec4 nativeValue60=fma((C_cb9[int(floatBitsToInt(r0).y)+0]).yzxy,(C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz,-((r7).xyzx));r7.xyz=nativeValue60.xyz;
vec4 nativeValue61=vec4(dot(((C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx).xyz,((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx).xyz));r0.z=nativeValue61.z;
vec4 nativeValue62=-((r0).zzzz);r7.w=nativeValue62.w;
vec4 nativeValue63=(C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx;r8.xyz=nativeValue63.xyz;
vec4 nativeValue64=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r8.w=nativeValue64.w;
vec4 nativeValue65=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r8).xyzw,(r7).xyzw);r7.xyzw=nativeValue65.xyzw;
vec4 nativeValue66=((r7).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz));r8.xyz=nativeValue66.xyz;
vec4 nativeValue67=fma(-((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy),(r7).zxyz,-((r8).xyzx));r8.xyz=nativeValue67.xyz;
vec4 nativeValue68=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r7).xyzx,(r8).xyzx);r7.xyz=nativeValue68.xyz;
vec4 nativeValue69=fma((r7).wwww,-((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx),(r7).xyzx);r7.xyz=nativeValue69.xyz;
vec4 nativeValue70=((C_cb9[int(floatBitsToInt(r3).y)+32]).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz));r8.xyz=nativeValue70.xyz;
vec4 nativeValue71=fma(-((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy),(C_cb9[int(floatBitsToInt(r3).y)+32]).zxyz,-((r8).xyzx));r8.xyz=nativeValue71.xyz;
vec4 nativeValue72=vec4(dot((-((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx)).xyz,((C_cb9[int(floatBitsToInt(r3).y)+32]).xyzx).xyz));r0.z=nativeValue72.z;
vec4 nativeValue73=-((r0).zzzz);r9.w=nativeValue73.w;
vec4 nativeValue74=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(C_cb9[int(floatBitsToInt(r3).y)+32]).xyzx,(r8).xyzx);r9.xyz=nativeValue74.xyz;
vec4 nativeValue75=(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x3f800000u)))*((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzw);r8.xyzw=nativeValue75.xyzw;
vec4 nativeValue76=fma((C_cb9[int(floatBitsToInt(r3).y)+32]).wwww,(r8).xyzw,(r9).xyzw);r8.xyzw=nativeValue76.xyzw;
vec4 nativeValue77=((r3).wxzw)*((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy);r9.xyz=nativeValue77.xyz;
vec4 nativeValue78=fma((r3).zwxz,(C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz,-((r9).xyzx));r9.xyz=nativeValue78.xyz;
vec4 nativeValue79=vec4(dot(((r3).xzwx).xyz,((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx).xyz));r0.z=nativeValue79.z;
vec4 nativeValue80=-((r0).zzzz);r9.w=nativeValue80.w;
vec4 nativeValue81=((r3).xzwx)*((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww);r3.xyz=nativeValue81.xyz;
vec4 nativeValue82=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r3.w=nativeValue82.w;
vec4 nativeValue83=((r3).xyzw)+((r9).xyzw);r3.xyzw=nativeValue83.xyzw;
vec4 nativeValue84=((r3).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz));r9.xyz=nativeValue84.xyz;
vec4 nativeValue85=fma(-((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy),(r3).zxyz,-((r9).xyzx));r9.xyz=nativeValue85.xyz;
vec4 nativeValue86=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r3).xyzx,(r9).xyzx);r3.xyz=nativeValue86.xyz;
vec4 nativeValue87=fma((r3).wwww,-((C_cb9[int(floatBitsToInt(r0).y)+32]).xxyz),(r3).xxyz);r0.yzw=nativeValue87.yzw;
vec4 nativeValue88=((r0).yyzw)+(-((r7).xxyz));r0.yzw=nativeValue88.yzw;
vec4 nativeValue89=((r5).yzyy)*(-((r8).zxzz));r3.xy=nativeValue89.xy;
vec4 nativeValue90=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r3.z=nativeValue90.z;
vec4 nativeValue91=((r5).zzyz)*(-((r8).yyxy));r7.xz=nativeValue91.xz;
vec4 nativeValue92=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r7.y=nativeValue92.y;
vec4 nativeValue93=((r3).xyzx)+(-((r7).xyzx));r3.xyz=nativeValue93.xyz;
vec4 nativeValue94=vec4(dot(((r5).yzyy).xy,(-((r8).yzyy)).xy));r6.w=nativeValue94.w;
vec4 nativeValue95=-((r6).wwww);r3.w=nativeValue95.w;
vec4 nativeValue96=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r5.xw=nativeValue96.xw;
vec4 nativeValue97=fma((r8).wwww,(r5).xyzw,(r3).xyzw);r3.xyzw=nativeValue97.xyzw;
vec4 nativeValue98=((r3).yzxy)*((r8).zxyz);r5.xyz=nativeValue98.xyz;
vec4 nativeValue99=fma((r8).yzxy,(r3).zxyz,-((r5).xyzx));r5.xyz=nativeValue99.xyz;
vec4 nativeValue100=fma((r8).wwww,(r3).xyzx,(r5).xyzx);r3.xyz=nativeValue100.xyz;
vec4 nativeValue101=fma((r3).wwww,(r8).xyzx,(r3).xyzx);r3.xyz=nativeValue101.xyz;
vec4 nativeValue102=((r0).yzwy)+((r3).xyzx);r3.xyz=nativeValue102.xyz;
vec4 nativeValue103=((r6).zzxy)*(-((r8).yyzx));r0.yzw=nativeValue103.yzw;
vec4 nativeValue104=fma((r6).yzxy,-((r8).zxyz),-((r0).yzwy));r5.xyz=nativeValue104.xyz;
vec4 nativeValue105=vec4(dot(((r6).yzyy).xy,(-((r8).yzyy)).xy));r0.y=nativeValue105.y;
vec4 nativeValue106=-((r0).yyyy);r5.w=nativeValue106.w;
vec4 nativeValue107=((r6).xyzx)*((r8).wwww);r6.xyz=nativeValue107.xyz;
vec4 nativeValue108=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r6.w=nativeValue108.w;
vec4 nativeValue109=((r5).xyzw)+((r6).xyzw);r5.xyzw=nativeValue109.xyzw;
vec4 nativeValue110=((r5).yyzx)*((r8).zzxy);r0.yzw=nativeValue110.yzw;
vec4 nativeValue111=fma((r8).yyzx,(r5).zzxy,-((r0).yyzw));r0.yzw=nativeValue111.yzw;
vec4 nativeValue112=fma((r8).wwww,(r5).xxyz,(r0).yyzw);r0.yzw=nativeValue112.yzw;
vec4 nativeValue113=fma((r5).wwww,(r8).xyzx,(r0).yzwy);r5.xyz=nativeValue113.xyz;
vec4 nativeValue114=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000005u,0x00000005u,0x00000005u,0x00000005u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).xxxx));r0.x=nativeValue114.x;
vec4 nativeValue115=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r5.w=nativeValue115.w;
uint nativeUavAddress116=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress116<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress116]=(r5).xyzw;
vec4 nativeValue117=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r5.xyzw=nativeValue117.xyzw;
vec4 nativeValue118=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r3.w=nativeValue118.w;
uint nativeUavAddress119=(floatBitsToUint((r5).xxxx)).x;
if(nativeUavAddress119<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress119]=(r3).xyzw;
vec4 nativeValue120=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.x=nativeValue120.x;
uint nativeUavAddress121=(floatBitsToUint((r5).yyyy)).x;
if(nativeUavAddress121<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress121]=(r1).xyzw;
uint nativeUavAddress122=(floatBitsToUint((r5).zzzz)).x;
if(nativeUavAddress122<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress122]=(r2).xyzw;
vec4 nativeValue123=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r4.yzw=nativeValue123.yzw;
uint nativeUavAddress124=(floatBitsToUint((r5).wwww)).x;
if(nativeUavAddress124<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress124]=(r4).xyzw;
}
return;
}

void main(){d2SourceCompute();}
