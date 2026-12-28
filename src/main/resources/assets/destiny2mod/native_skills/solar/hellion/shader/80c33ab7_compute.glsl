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
vec4 nativeValue26=((r2).xxxx)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r3.x=nativeValue26.x;
vec4 nativeValue27=fma((r2).xxxx,uintBitsToFloat(uvec4(0x30200000u,0x30200000u,0x30200000u,0x30200000u)),uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r2.x=nativeValue27.x;
vec4 nativeValue28=(uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)))+((C_cb10[0]).xxxx);r2.y=nativeValue28.y;
vec4 nativeValue29=intBitsToFloat(sourceFtoi((r2).yyyy));r2.y=nativeValue29.y;
vec4 nativeValue30=fma((r0).wwww,uintBitsToFloat(uvec4(0x30000000u,0x00000000u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0xbf000000u,0x00000000u,0x00000000u,0x00000000u)));r4.xyz=nativeValue30.xyz;
vec4 nativeValue31=((r4).zzxx)*(-((C_cb9[int(floatBitsToInt(r2).y)+32]).zxyx));r5.xyzw=nativeValue31.xyzw;
vec4 nativeValue32=fma(-((r4).zxzz),-((C_cb9[int(floatBitsToInt(r2).y)+32]).yzxy),(r5).xyzx);r6.xyz=nativeValue32.xyz;
vec4 nativeValue33=-((r5).wwww);r6.w=nativeValue33.w;
vec4 nativeValue34=((r4).xyzx)*((C_cb9[int(floatBitsToInt(r2).y)+32]).wwww);r4.xyz=nativeValue34.xyz;
vec4 nativeValue35=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r4.w=nativeValue35.w;
vec4 nativeValue36=((r4).xyzw)+((r6).xyzw);r4.xyzw=nativeValue36.xyzw;
vec4 nativeValue37=((r4).yzxy)*((C_cb9[int(floatBitsToInt(r2).y)+32]).zxyz);r5.xyz=nativeValue37.xyz;
vec4 nativeValue38=fma((C_cb9[int(floatBitsToInt(r2).y)+32]).yzxy,(r4).zxyz,-((r5).xyzx));r5.xyz=nativeValue38.xyz;
vec4 nativeValue39=fma((C_cb9[int(floatBitsToInt(r2).y)+32]).wwww,(r4).xyzx,(r5).xyzx);r4.xyz=nativeValue39.xyz;
vec4 nativeValue40=fma((r4).wwww,(C_cb9[int(floatBitsToInt(r2).y)+32]).xyzx,(r4).xyzx);r4.xyz=nativeValue40.xyz;
vec4 nativeValue41=((r4).xyzx)+((C_cb9[int(floatBitsToInt(r2).y)+0]).xyzx);r4.xyz=nativeValue41.xyz;
vec4 nativeValue42=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue42.z;
vec4 nativeValue43=vec4(floatBitsToUint((r0).zzzz));r0.z=nativeValue43.z;
vec4 nativeValue44=((r0).zzzz)*(uintBitsToFloat(uvec4(0x30c90fdbu,0x30c90fdbu,0x30c90fdbu,0x30c90fdbu)));r0.z=nativeValue44.z;
vec4 nativeAngle45=(r0).zzzz;
vec4 nativeValue45=sin(nativeAngle45);r5.x=nativeValue45.x;
vec4 nativeValue46=cos(nativeAngle45);r6.x=nativeValue46.x;
vec4 nativeValue47=((r2).xxxx)*((r5).xxxx);r5.y=nativeValue47.y;
vec4 nativeValue48=((r2).xxxx)*((r6).xxxx);r5.z=nativeValue48.z;
vec4 nativeValue49=vec4(dot(((r5).yzyy).xy,((r5).yzyy).xy));r0.z=nativeValue49.z;
vec4 nativeValue50=sqrt((r0).zzzz);r0.z=nativeValue50.z;
vec4 nativeValue51=sourceMax((r0).zzzz,uintBitsToFloat(uvec4(0x38d1b717u,0x38d1b717u,0x38d1b717u,0x38d1b717u)));r0.z=nativeValue51.z;
vec4 nativeValue52=((r5).yyzy)/((r0).zzzz);r6.yz=nativeValue52.yz;
vec4 nativeValue53=uintBitsToFloat(uvec4(0x3dcccccdu,0x3dcccccdu,0x3dcccccdu,0x3dcccccdu));r6.x=nativeValue53.x;
vec4 nativeValue54=((r6).xyzx)*(uintBitsToFloat(uvec4(0xbf800000u,0x36b081b4u,0x36b081b4u,0x00000000u)));r6.xyz=nativeValue54.xyz;
vec4 nativeValue55=((C_cb9[int(floatBitsToInt(r0).y)+0]).zzxy)*((C_cb9[int(floatBitsToInt(r0).y)+32]).yyzx);r2.xzw=nativeValue55.xzw;
vec4 nativeValue56=fma((C_cb9[int(floatBitsToInt(r0).y)+0]).yzxy,(C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz,-((r2).xzwx));r7.xyz=nativeValue56.xyz;
vec4 nativeValue57=vec4(dot(((C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx).xyz,((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx).xyz));r0.z=nativeValue57.z;
vec4 nativeValue58=-((r0).zzzz);r7.w=nativeValue58.w;
vec4 nativeValue59=(C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx;r8.xyz=nativeValue59.xyz;
vec4 nativeValue60=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r8.w=nativeValue60.w;
vec4 nativeValue61=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r8).xyzw,(r7).xyzw);r7.xyzw=nativeValue61.xyzw;
vec4 nativeValue62=((r7).yyzx)*(-((C_cb9[int(floatBitsToInt(r0).y)+32]).zzxy));r2.xzw=nativeValue62.xzw;
vec4 nativeValue63=fma(-((C_cb9[int(floatBitsToInt(r0).y)+32]).yyzx),(r7).zzxy,-((r2).xxzw));r2.xzw=nativeValue63.xzw;
vec4 nativeValue64=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r7).xxyz,(r2).xxzw);r2.xzw=nativeValue64.xzw;
vec4 nativeValue65=fma((r7).wwww,-((C_cb9[int(floatBitsToInt(r0).y)+32]).xxyz),(r2).xxzw);r2.xzw=nativeValue65.xzw;
vec4 nativeValue66=((C_cb9[int(floatBitsToInt(r2).y)+32]).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz));r7.xyz=nativeValue66.xyz;
vec4 nativeValue67=fma(-((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy),(C_cb9[int(floatBitsToInt(r2).y)+32]).zxyz,-((r7).xyzx));r7.xyz=nativeValue67.xyz;
vec4 nativeValue68=vec4(dot((-((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx)).xyz,((C_cb9[int(floatBitsToInt(r2).y)+32]).xyzx).xyz));r0.z=nativeValue68.z;
vec4 nativeValue69=-((r0).zzzz);r8.w=nativeValue69.w;
vec4 nativeValue70=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(C_cb9[int(floatBitsToInt(r2).y)+32]).xyzx,(r7).xyzx);r8.xyz=nativeValue70.xyz;
vec4 nativeValue71=(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x3f800000u)))*((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzw);r7.xyzw=nativeValue71.xyzw;
vec4 nativeValue72=fma((C_cb9[int(floatBitsToInt(r2).y)+32]).wwww,(r7).xyzw,(r8).xyzw);r7.xyzw=nativeValue72.xyzw;
vec4 nativeValue73=((r4).zxyz)*((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy);r8.xyz=nativeValue73.xyz;
vec4 nativeValue74=fma((r4).yzxy,(C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz,-((r8).xyzx));r8.xyz=nativeValue74.xyz;
vec4 nativeValue75=vec4(dot(((r4).xyzx).xyz,((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx).xyz));r0.z=nativeValue75.z;
vec4 nativeValue76=-((r0).zzzz);r8.w=nativeValue76.w;
vec4 nativeValue77=((r4).xyzx)*((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww);r4.xyz=nativeValue77.xyz;
vec4 nativeValue78=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r4.w=nativeValue78.w;
vec4 nativeValue79=((r4).xyzw)+((r8).xyzw);r4.xyzw=nativeValue79.xyzw;
vec4 nativeValue80=((r4).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz));r8.xyz=nativeValue80.xyz;
vec4 nativeValue81=fma(-((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy),(r4).zxyz,-((r8).xyzx));r8.xyz=nativeValue81.xyz;
vec4 nativeValue82=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r4).xyzx,(r8).xyzx);r4.xyz=nativeValue82.xyz;
vec4 nativeValue83=fma((r4).wwww,-((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx),(r4).xyzx);r4.xyz=nativeValue83.xyz;
vec4 nativeValue84=(-((r2).xzwx))+((r4).xyzx);r2.xyz=nativeValue84.xyz;
vec4 nativeValue85=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r5.xw=nativeValue85.xw;
vec4 nativeValue86=((r5).zwyz)*(-((r7).yzxy));r4.xyz=nativeValue86.xyz;
vec4 nativeValue87=fma((r5).yzwy,-((r7).zxyz),-((r4).xyzx));r4.xyz=nativeValue87.xyz;
vec4 nativeValue88=vec4(dot(((r5).yzyy).xy,(-((r7).yzyy)).xy));r0.y=nativeValue88.y;
vec4 nativeValue89=-((r0).yyyy);r4.w=nativeValue89.w;
vec4 nativeValue90=fma((r7).wwww,(r5).xyzw,(r4).xyzw);r4.xyzw=nativeValue90.xyzw;
vec4 nativeValue91=((r4).yzxy)*((r7).zxyz);r5.xyz=nativeValue91.xyz;
vec4 nativeValue92=fma((r7).yzxy,(r4).zxyz,-((r5).xyzx));r5.xyz=nativeValue92.xyz;
vec4 nativeValue93=fma((r7).wwww,(r4).xyzx,(r5).xyzx);r4.xyz=nativeValue93.xyz;
vec4 nativeValue94=fma((r4).wwww,(r7).xyzx,(r4).xyzx);r4.xyz=nativeValue94.xyz;
vec4 nativeValue95=((r2).xyzx)+((r4).xyzx);r2.xyz=nativeValue95.xyz;
vec4 nativeValue96=((r6).zxyz)*(-((r7).yzxy));r4.xyz=nativeValue96.xyz;
vec4 nativeValue97=fma((r6).yzxy,-((r7).zxyz),-((r4).xyzx));r4.xyz=nativeValue97.xyz;
vec4 nativeValue98=vec4(dot(((r6).xyzx).xyz,(-((r7).xyzx)).xyz));r0.y=nativeValue98.y;
vec4 nativeValue99=-((r0).yyyy);r4.w=nativeValue99.w;
vec4 nativeValue100=uintBitsToFloat(uvec4(0xbdcccccdu,0x00000000u,0x00000000u,0x00000000u));r6.xw=nativeValue100.xw;
vec4 nativeValue101=fma((r7).wwww,(r6).xyzw,(r4).xyzw);r4.xyzw=nativeValue101.xyzw;
vec4 nativeValue102=((r4).yzxy)*((r7).zxyz);r5.xyz=nativeValue102.xyz;
vec4 nativeValue103=fma((r7).yzxy,(r4).zxyz,-((r5).xyzx));r5.xyz=nativeValue103.xyz;
vec4 nativeValue104=fma((r7).wwww,(r4).xyzx,(r5).xyzx);r4.xyz=nativeValue104.xyz;
vec4 nativeValue105=fma((r4).wwww,(r7).xyzx,(r4).xyzx);r4.xyz=nativeValue105.xyz;
vec4 nativeValue106=uintBitsToFloat((floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx))<<(floatBitsToUint(uintBitsToFloat(uvec4(0x00000002u,0x00000002u,0x00000002u,0x00000002u)))&uvec4(31u)));r0.y=nativeValue106.y;
vec4 nativeValue107=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint((r0).xxxx)));r0.x=nativeValue107.x;
vec4 nativeValue108=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r4.w=nativeValue108.w;
uint nativeUavAddress109=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress109<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress109]=(r4).xyzw;
vec4 nativeValue110=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000000u)))));r4.xyz=nativeValue110.xyz;
vec4 nativeValue111=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.w=nativeValue111.w;
uint nativeUavAddress112=(floatBitsToUint((r4).xxxx)).x;
if(nativeUavAddress112<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress112]=(r2).xyzw;
vec4 nativeValue113=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.x=nativeValue113.x;
vec4 nativeValue114=fma((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x30000000u,0x2f800000u)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x40400000u,0x00000000u)));r1.zw=nativeValue114.zw;
uint nativeUavAddress115=(floatBitsToUint((r4).yyyy)).x;
if(nativeUavAddress115<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress115]=(r1).xyzw;
vec4 nativeValue116=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r3.z=nativeValue116.z;
uint nativeUavAddress117=(floatBitsToUint((r4).zzzz)).x;
if(nativeUavAddress117<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress117]=(r3).xzzz;
}
return;
}

void main(){d2SourceCompute();}
