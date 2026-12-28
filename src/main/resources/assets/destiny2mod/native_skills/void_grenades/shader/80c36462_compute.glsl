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
vec4 nativeValue24=((r0).wwww)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r2.x=nativeValue24.x;
vec4 nativeValue25=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue25.z;
vec4 nativeValue26=vec4(floatBitsToUint((r0).zzzz));r0.w=nativeValue26.w;
vec4 nativeValue27=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue27.z;
vec4 nativeValue28=vec4(floatBitsToUint((r0).zzzz));r3.x=nativeValue28.x;
vec4 nativeValue29=((r0).wwww)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r3.y=nativeValue29.y;
vec4 nativeValue30=fma((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x2f294a3cu,0x2f000000u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0x3ead6b87u,0x3f000000u,0x00000000u)));r1.yz=nativeValue30.yz;
vec4 nativeValue31=((r3).yyyy)*((r3).yyyy);r0.w=nativeValue31.w;
vec4 nativeValue32=((r0).wwww)*((r1).yyyy);r0.w=nativeValue32.w;
vec4 nativeValue33=fma((r0).wwww,uintBitsToFloat(uvec4(0x403f5c29u,0x403f5c29u,0x403f5c29u,0x403f5c29u)),uintBitsToFloat(uvec4(0x3c23d70au,0x3c23d70au,0x3c23d70au,0x3c23d70au)));r0.w=nativeValue33.w;
vec4 nativeValue34=(uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)))+((C_cb10[0]).xxxx);r1.y=nativeValue34.y;
vec4 nativeValue35=intBitsToFloat(sourceFtoi((r1).yyyy));r1.y=nativeValue35.y;
vec4 nativeValue36=((r3).xxxx)*(uintBitsToFloat(uvec4(0x00000000u,0x2ea8f5c3u,0x2f800000u,0x00000000u)));r2.yz=nativeValue36.yz;
vec4 nativeValue37=fma((r3).xxxx,uintBitsToFloat(uvec4(0xae692817u,0xae692817u,0xae692817u,0xae692817u)),uintBitsToFloat(uvec4(0x3f65cf25u,0x3f65cf25u,0x3f65cf25u,0x3f65cf25u)));r3.x=nativeValue37.x;
vec4 nativeValue38=((r2).zzzz)*((r2).zzzz);r3.z=nativeValue38.z;
vec4 nativeValue39=fma((r3).xxxx,(r3).zzzz,(r2).yyyy);r3.x=nativeValue39.x;
vec4 nativeValue40=sourceMin((r3).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r3.x=nativeValue40.x;
vec4 nativeValue41=fma((r3).xxxx,uintBitsToFloat(uvec4(0x41080000u,0x00000000u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x3fc00000u,0x00000000u,0x00000000u,0x00000000u)));r3.xzw=nativeValue41.xzw;
vec4 nativeValue42=((r3).wwxx)*(-((C_cb9[int(floatBitsToInt(r1).y)+32]).zxyx));r4.xyzw=nativeValue42.xyzw;
vec4 nativeValue43=fma(-((r3).wxww),-((C_cb9[int(floatBitsToInt(r1).y)+32]).yzxy),(r4).xyzx);r5.xyz=nativeValue43.xyz;
vec4 nativeValue44=-((r4).wwww);r5.w=nativeValue44.w;
vec4 nativeValue45=((r3).xzwx)*((C_cb9[int(floatBitsToInt(r1).y)+32]).wwww);r4.xyz=nativeValue45.xyz;
vec4 nativeValue46=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r4.w=nativeValue46.w;
vec4 nativeValue47=((r4).xyzw)+((r5).xyzw);r4.xyzw=nativeValue47.xyzw;
vec4 nativeValue48=((r4).yyzx)*((C_cb9[int(floatBitsToInt(r1).y)+32]).zzxy);r3.xzw=nativeValue48.xzw;
vec4 nativeValue49=fma((C_cb9[int(floatBitsToInt(r1).y)+32]).yyzx,(r4).zzxy,-((r3).xxzw));r3.xzw=nativeValue49.xzw;
vec4 nativeValue50=fma((C_cb9[int(floatBitsToInt(r1).y)+32]).wwww,(r4).xxyz,(r3).xxzw);r3.xzw=nativeValue50.xzw;
vec4 nativeValue51=fma((r4).wwww,(C_cb9[int(floatBitsToInt(r1).y)+32]).xxyz,(r3).xxzw);r3.xzw=nativeValue51.xzw;
vec4 nativeValue52=((r3).xxzw)+((C_cb9[int(floatBitsToInt(r1).y)+0]).xxyz);r3.xzw=nativeValue52.xzw;
vec4 nativeValue53=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue53.z;
vec4 nativeValue54=vec4(floatBitsToUint((r0).zzzz));r0.z=nativeValue54.z;
vec4 nativeValue55=((r0).zzzz)*(uintBitsToFloat(uvec4(0x30c90fdbu,0x30c90fdbu,0x30c90fdbu,0x30c90fdbu)));r0.z=nativeValue55.z;
vec4 nativeAngle56=(r0).zzzz;
vec4 nativeValue56=sin(nativeAngle56);r4.x=nativeValue56.x;
vec4 nativeValue57=cos(nativeAngle56);r5.x=nativeValue57.x;
vec4 nativeValue58=((r0).wwww)*((r4).xxxx);r4.y=nativeValue58.y;
vec4 nativeValue59=((r0).wwww)*((r5).xxxx);r4.z=nativeValue59.z;
vec4 nativeValue60=((C_cb9[int(floatBitsToInt(r0).y)+0]).zxyz)*((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy);r5.xyz=nativeValue60.xyz;
vec4 nativeValue61=fma((C_cb9[int(floatBitsToInt(r0).y)+0]).yzxy,(C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz,-((r5).xyzx));r5.xyz=nativeValue61.xyz;
vec4 nativeValue62=vec4(dot(((C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx).xyz,((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx).xyz));r0.z=nativeValue62.z;
vec4 nativeValue63=-((r0).zzzz);r5.w=nativeValue63.w;
vec4 nativeValue64=(C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx;r6.xyz=nativeValue64.xyz;
vec4 nativeValue65=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r6.w=nativeValue65.w;
vec4 nativeValue66=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r6).xyzw,(r5).xyzw);r5.xyzw=nativeValue66.xyzw;
vec4 nativeValue67=((r5).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz));r6.xyz=nativeValue67.xyz;
vec4 nativeValue68=fma(-((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy),(r5).zxyz,-((r6).xyzx));r6.xyz=nativeValue68.xyz;
vec4 nativeValue69=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r5).xyzx,(r6).xyzx);r5.xyz=nativeValue69.xyz;
vec4 nativeValue70=fma((r5).wwww,-((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx),(r5).xyzx);r5.xyz=nativeValue70.xyz;
vec4 nativeValue71=((C_cb9[int(floatBitsToInt(r1).y)+32]).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz));r6.xyz=nativeValue71.xyz;
vec4 nativeValue72=fma(-((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy),(C_cb9[int(floatBitsToInt(r1).y)+32]).zxyz,-((r6).xyzx));r6.xyz=nativeValue72.xyz;
vec4 nativeValue73=vec4(dot((-((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx)).xyz,((C_cb9[int(floatBitsToInt(r1).y)+32]).xyzx).xyz));r0.z=nativeValue73.z;
vec4 nativeValue74=-((r0).zzzz);r7.w=nativeValue74.w;
vec4 nativeValue75=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(C_cb9[int(floatBitsToInt(r1).y)+32]).xyzx,(r6).xyzx);r7.xyz=nativeValue75.xyz;
vec4 nativeValue76=(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x3f800000u)))*((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzw);r6.xyzw=nativeValue76.xyzw;
vec4 nativeValue77=fma((C_cb9[int(floatBitsToInt(r1).y)+32]).wwww,(r6).xyzw,(r7).xyzw);r6.xyzw=nativeValue77.xyzw;
vec4 nativeValue78=((r3).wxzw)*((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy);r7.xyz=nativeValue78.xyz;
vec4 nativeValue79=fma((r3).zwxz,(C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz,-((r7).xyzx));r7.xyz=nativeValue79.xyz;
vec4 nativeValue80=vec4(dot(((r3).xzwx).xyz,((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx).xyz));r0.z=nativeValue80.z;
vec4 nativeValue81=-((r0).zzzz);r7.w=nativeValue81.w;
vec4 nativeValue82=((r3).xzwx)*((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww);r8.xyz=nativeValue82.xyz;
vec4 nativeValue83=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r8.w=nativeValue83.w;
vec4 nativeValue84=((r7).xyzw)+((r8).xyzw);r7.xyzw=nativeValue84.xyzw;
vec4 nativeValue85=((r7).yyzx)*(-((C_cb9[int(floatBitsToInt(r0).y)+32]).zzxy));r3.xzw=nativeValue85.xzw;
vec4 nativeValue86=fma(-((C_cb9[int(floatBitsToInt(r0).y)+32]).yyzx),(r7).zzxy,-((r3).xxzw));r3.xzw=nativeValue86.xzw;
vec4 nativeValue87=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r7).xxyz,(r3).xxzw);r3.xzw=nativeValue87.xzw;
vec4 nativeValue88=fma((r7).wwww,-((C_cb9[int(floatBitsToInt(r0).y)+32]).xxyz),(r3).xxzw);r0.yzw=nativeValue88.yzw;
vec4 nativeValue89=((r0).yyzw)+(-((r5).xxyz));r0.yzw=nativeValue89.yzw;
vec4 nativeValue90=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r4.xw=nativeValue90.xw;
vec4 nativeValue91=((r4).zzwy)*(-((r6).yyzx));r3.xzw=nativeValue91.xzw;
vec4 nativeValue92=fma((r4).yzwy,-((r6).zxyz),-((r3).xzwx));r5.xyz=nativeValue92.xyz;
vec4 nativeValue93=vec4(dot(((r4).yzyy).xy,(-((r6).yzyy)).xy));r1.y=nativeValue93.y;
vec4 nativeValue94=-((r1).yyyy);r5.w=nativeValue94.w;
vec4 nativeValue95=fma((r6).wwww,(r4).xyzw,(r5).xyzw);r4.xyzw=nativeValue95.xyzw;
vec4 nativeValue96=((r4).yyzx)*((r6).zzxy);r3.xzw=nativeValue96.xzw;
vec4 nativeValue97=fma((r6).yyzx,(r4).zzxy,-((r3).xxzw));r3.xzw=nativeValue97.xzw;
vec4 nativeValue98=fma((r6).wwww,(r4).xxyz,(r3).xxzw);r3.xzw=nativeValue98.xzw;
vec4 nativeValue99=fma((r4).wwww,(r6).xxyz,(r3).xxzw);r3.xzw=nativeValue99.xzw;
vec4 nativeValue100=((r0).yzwy)+((r3).xzwx);r4.xyz=nativeValue100.xyz;
vec4 nativeValue101=((r6).wwww)*(uintBitsToFloat(uvec4(0x3f800000u,0x00000000u,0x00000000u,0x00000000u)));r5.xyzw=nativeValue101.xyzw;
vec4 nativeValue102=fma((r6).zzyx,uintBitsToFloat(uvec4(0x80000000u,0x3f800000u,0xbf800000u,0x3f800000u)),(r5).xyzw);r5.xyzw=nativeValue102.xyzw;
vec4 nativeValue103=((r5).yyzx)*((r6).zzxy);r0.yzw=nativeValue103.yzw;
vec4 nativeValue104=fma((r6).yyzx,(r5).zzxy,-((r0).yyzw));r0.yzw=nativeValue104.yzw;
vec4 nativeValue105=fma((r6).wwww,(r5).xxyz,(r0).yyzw);r0.yzw=nativeValue105.yzw;
vec4 nativeValue106=fma((r5).wwww,(r6).xyzx,(r0).yzwy);r5.xyz=nativeValue106.xyz;
vec4 nativeValue107=uintBitsToFloat((floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx))<<(floatBitsToUint(uintBitsToFloat(uvec4(0x00000002u,0x00000002u,0x00000002u,0x00000002u)))&uvec4(31u)));r0.y=nativeValue107.y;
vec4 nativeValue108=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint((r0).xxxx)));r0.x=nativeValue108.x;
vec4 nativeValue109=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r5.w=nativeValue109.w;
uint nativeUavAddress110=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress110<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress110]=(r5).xyzw;
vec4 nativeValue111=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000001u,0x00000002u,0x00000003u)))));r0.yzw=nativeValue111.yzw;
vec4 nativeValue112=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r4.w=nativeValue112.w;
uint nativeUavAddress113=(floatBitsToUint((r0).yyyy)).x;
if(nativeUavAddress113<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress113]=(r4).xyzw;
vec4 nativeValue114=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.w=nativeValue114.w;
uint nativeUavAddress115=(floatBitsToUint((r0).zzzz)).x;
if(nativeUavAddress115<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress115]=(r1).wwxz;
vec4 nativeValue116=(r3).yyyy;r2.y=nativeValue116.y;
vec4 nativeValue117=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.w=nativeValue117.w;
uint nativeUavAddress118=(floatBitsToUint((r0).wwww)).x;
if(nativeUavAddress118<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress118]=(r2).xyzw;
}
return;
}

void main(){d2SourceCompute();}
