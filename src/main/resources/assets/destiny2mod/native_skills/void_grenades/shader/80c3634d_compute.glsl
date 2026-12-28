#version 430
layout(local_size_x=64,local_size_y=1,local_size_z=1)in;
uniform vec4 C_cb0[92];
uniform vec4 C_cb9[64];
uniform vec4 C_cb10[3];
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
vec4 r0,r1,r2,r3,r4,r5,r6,r7;
vec4 nativeValue0=(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)))+((C_cb0[89]).xxxx);r0.x=nativeValue0.x;
vec4 nativeValue1=uintBitsToFloat(sourceFtou((r0).xxxx));r0.x=nativeValue1.x;
vec4 nativeValue2=uintBitsToFloat(uvec4(lessThan(floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx),floatBitsToUint((r0).xxxx)))*0xffffffffu);r0.x=nativeValue2.x;
if(floatBitsToUint((r0).xxxx).x!=0u){
vec4 nativeValue3=uintBitsToFloat(sourceFtou((C_cb0[91]).xxxx));r0.x=nativeValue3.x;
vec4 nativeValue4=(uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)))+((C_cb10[2]).xxxx);r0.y=nativeValue4.y;
vec4 nativeValue5=intBitsToFloat(sourceFtoi((r0).yyyy));r0.y=nativeValue5.y;
vec4 nativeValue6=intBitsToFloat(sourceFtoi((C_cb0[23]).xxxx));r0.z=nativeValue6.z;
vec4 nativeValue7=uintBitsToFloat((floatBitsToUint((r0).zzzz))+(floatBitsToUint((r0).yyyy)));r0.y=nativeValue7.y;
vec4 nativeValue8=(uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)))+((C_cb10[1]).xxxx);r0.z=nativeValue8.z;
vec4 nativeValue9=uintBitsToFloat(uvec4(lessThan((C_cb0[23]).xxxx,(C_cb0[24]).xxxx))*0xffffffffu);r0.w=nativeValue9.w;
vec4 nativeValue10=uintBitsToFloat((floatBitsToUint((r0).wwww))&(floatBitsToUint((C_cb0[23]).xxxx)));r0.w=nativeValue10.w;
vec4 nativeValue11=intBitsToFloat(sourceFtoi((r0).zzzw));r0.zw=nativeValue11.zw;
vec4 nativeValue12=uintBitsToFloat((floatBitsToUint((r0).wwww))+(floatBitsToUint((r0).zzzz)));r0.z=nativeValue12.z;
vec4 nativeValue13=vec4(floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx));r0.w=nativeValue13.w;
vec4 nativeValue14=((r0).wwww)+((C_cb0[19]).xxxx);r1.y=nativeValue14.y;
vec4 nativeValue15=((r1).yyyy)+((C_cb0[21]).xxxx);r0.w=nativeValue15.w;
vec4 nativeValue16=uintBitsToFloat(sourceFtou((r0).wwww));r0.w=nativeValue16.w;
vec4 nativeValue17=uintBitsToFloat((floatBitsToUint((r0).wwww))^(floatBitsToUint(uintBitsToFloat(uvec4(0x0000003du,0x0000003du,0x0000003du,0x0000003du)))));r2.x=nativeValue17.x;
vec4 nativeValue18=uintBitsToFloat((floatBitsToUint((r0).wwww))>>(floatBitsToUint(uintBitsToFloat(uvec4(0x00000010u,0x00000010u,0x00000010u,0x00000010u)))&uvec4(31u)));r0.w=nativeValue18.w;
vec4 nativeValue19=uintBitsToFloat((floatBitsToUint((r0).wwww))^(floatBitsToUint((r2).xxxx)));r0.w=nativeValue19.w;
vec4 nativeValue20=uintBitsToFloat(floatBitsToUint((r0).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x00000009u,0x00000009u,0x00000009u,0x00000009u))));r0.w=nativeValue20.w;
vec4 nativeValue21=uintBitsToFloat((floatBitsToUint((r0).wwww))>>(floatBitsToUint(uintBitsToFloat(uvec4(0x00000004u,0x00000004u,0x00000004u,0x00000004u)))&uvec4(31u)));r2.x=nativeValue21.x;
vec4 nativeValue22=uintBitsToFloat((floatBitsToUint((r0).wwww))^(floatBitsToUint((r2).xxxx)));r0.w=nativeValue22.w;
vec4 nativeValue23=uintBitsToFloat(floatBitsToUint((r0).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x27d4eb2du,0x27d4eb2du,0x27d4eb2du,0x27d4eb2du))));r0.w=nativeValue23.w;
vec4 nativeValue24=uintBitsToFloat((floatBitsToUint((r0).wwww))>>(floatBitsToUint(uintBitsToFloat(uvec4(0x0000000fu,0x0000000fu,0x0000000fu,0x0000000fu)))&uvec4(31u)));r2.x=nativeValue24.x;
vec4 nativeValue25=uintBitsToFloat((floatBitsToUint((r0).wwww))^(floatBitsToUint((r2).xxxx)));r0.w=nativeValue25.w;
vec4 nativeValue26=uintBitsToFloat(floatBitsToUint((r0).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.w=nativeValue26.w;
vec4 nativeValue27=vec4(floatBitsToUint((r0).wwww));r2.x=nativeValue27.x;
vec4 nativeValue28=fma((r2).xxxx,uintBitsToFloat(uvec4(0x2f0e147bu,0x300ca6b5u,0xb1f00000u,0xaecccccdu)),uintBitsToFloat(uvec4(0x00000000u,0xbf8c2cc3u,0x41200000u,0x3f000000u)));r3.xyzw=nativeValue28.xyzw;
vec4 nativeValue29=uintBitsToFloat(uvec4(greaterThanEqual((r2).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x4f2aaab0u,0x4f740da2u,0x4f800000u))))*0xffffffffu);r4.xyzw=nativeValue29.xyzw;
vec4 nativeValue30=uintBitsToFloat((floatBitsToUint((r4).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r4.xyzw=nativeValue30.xyzw;
vec4 nativeValue31=((r4).yyzw)+((r4).xxyz);r2.yzw=nativeValue31.yzw;
vec4 nativeValue32=((r2).yyzw)+(uintBitsToFloat(uvec4(0x00000000u,0x358637bdu,0x358637bdu,0x358637bdu)));r2.yzw=nativeValue32.yzw;
vec4 nativeValue33=((r2).yyzw)*(uintBitsToFloat(uvec4(0x00000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r2.yzw=nativeValue33.yzw;
vec4 nativeValue34=fract((r2).yyzw);r2.yzw=nativeValue34.yzw;
vec4 nativeValue35=((r3).xxyx)*((r2).yyzy);r2.yz=nativeValue35.yz;
vec4 nativeValue36=((r2).yyzy)+((r2).yyzy);r2.yz=nativeValue36.yz;
vec4 nativeValue37=((r2).zzzz)+((r2).yyyy);r2.y=nativeValue37.y;
vec4 nativeValue38=sourceSat(fma((r2).wwww,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r2).yyyy));r2.y=nativeValue38.y;
vec4 nativeValue39=fma((r2).yyyy,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r2.y=nativeValue39.y;
vec4 nativeValue40=((r3).zzzz)*(uintBitsToFloat(uvec4(0x3c8ef998u,0x3c8ef998u,0x3c8ef998u,0x3c8ef998u)));r2.z=nativeValue40.z;
vec4 nativeValue41=uintBitsToFloat(floatBitsToUint((r0).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.w=nativeValue41.w;
vec4 nativeValue42=vec4(floatBitsToUint((r0).wwww));r0.w=nativeValue42.w;
vec4 nativeValue43=((r0).wwww)*(uintBitsToFloat(uvec4(0x30c90fdbu,0x30c90fdbu,0x30c90fdbu,0x30c90fdbu)));r0.w=nativeValue43.w;
vec4 nativeAngle44=(r0).wwww;
vec4 nativeValue44=sin(nativeAngle44);r3.x=nativeValue44.x;
vec4 nativeValue45=cos(nativeAngle44);r4.x=nativeValue45.x;
vec4 nativeValue46=((r3).wwww)*((r3).xxxx);r5.y=nativeValue46.y;
vec4 nativeValue47=((r3).wwww)*((r4).xxxx);r5.z=nativeValue47.z;
vec4 nativeAngle48=(r2).zzzz;
vec4 nativeValue48=sin(nativeAngle48);r3.x=nativeValue48.x;
vec4 nativeValue49=cos(nativeAngle48);r4.x=nativeValue49.x;
vec4 nativeValue50=vec4(dot(((r5).yzyy).xy,((r5).yzyy).xy));r0.w=nativeValue50.w;
vec4 nativeValue51=sqrt((r0).wwww);r0.w=nativeValue51.w;
vec4 nativeValue52=sourceMax((r0).wwww,uintBitsToFloat(uvec4(0x38d1b717u,0x38d1b717u,0x38d1b717u,0x38d1b717u)));r0.w=nativeValue52.w;
vec4 nativeValue53=((r5).yyyz)/((r0).wwww);r2.zw=nativeValue53.zw;
vec4 nativeValue54=((r3).xxxx)*((r2).zzwz);r4.yz=nativeValue54.yz;
vec4 nativeValue55=((r2).yyyy)*((r4).xxyz);r2.yzw=nativeValue55.yzw;
vec4 nativeValue56=((C_cb9[int(floatBitsToInt(r0).z)+0]).zxyz)*((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy);r3.xyz=nativeValue56.xyz;
vec4 nativeValue57=fma((C_cb9[int(floatBitsToInt(r0).z)+0]).yzxy,(C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz,-((r3).xyzx));r3.xyz=nativeValue57.xyz;
vec4 nativeValue58=vec4(dot(((C_cb9[int(floatBitsToInt(r0).z)+0]).xyzx).xyz,((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx).xyz));r0.w=nativeValue58.w;
vec4 nativeValue59=-((r0).wwww);r3.w=nativeValue59.w;
vec4 nativeValue60=(C_cb9[int(floatBitsToInt(r0).z)+0]).xyzx;r4.xyz=nativeValue60.xyz;
vec4 nativeValue61=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r4.w=nativeValue61.w;
vec4 nativeValue62=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r4).xyzw,(r3).xyzw);r3.xyzw=nativeValue62.xyzw;
vec4 nativeValue63=((r3).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz));r4.xyz=nativeValue63.xyz;
vec4 nativeValue64=fma(-((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy),(r3).zxyz,-((r4).xyzx));r4.xyz=nativeValue64.xyz;
vec4 nativeValue65=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r3).xyzx,(r4).xyzx);r3.xyz=nativeValue65.xyz;
vec4 nativeValue66=fma((r3).wwww,-((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx),(r3).xyzx);r3.xyz=nativeValue66.xyz;
vec4 nativeValue67=((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz));r4.xyz=nativeValue67.xyz;
vec4 nativeValue68=fma(-((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy),(C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz,-((r4).xyzx));r4.xyz=nativeValue68.xyz;
vec4 nativeValue69=vec4(dot((-((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx)).xyz,((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx).xyz));r0.w=nativeValue69.w;
vec4 nativeValue70=-((r0).wwww);r6.w=nativeValue70.w;
vec4 nativeValue71=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx,(r4).xyzx);r6.xyz=nativeValue71.xyz;
vec4 nativeValue72=(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x3f800000u)))*((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzw);r4.xyzw=nativeValue72.xyzw;
vec4 nativeValue73=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r4).xyzw,(r6).xyzw);r4.xyzw=nativeValue73.xyzw;
vec4 nativeValue74=((C_cb9[int(floatBitsToInt(r0).y)+0]).zxyz)*((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy);r6.xyz=nativeValue74.xyz;
vec4 nativeValue75=fma((C_cb9[int(floatBitsToInt(r0).y)+0]).yzxy,(C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz,-((r6).xyzx));r6.xyz=nativeValue75.xyz;
vec4 nativeValue76=vec4(dot(((C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx).xyz,((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx).xyz));r0.w=nativeValue76.w;
vec4 nativeValue77=-((r0).wwww);r6.w=nativeValue77.w;
vec4 nativeValue78=(C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx;r7.xyz=nativeValue78.xyz;
vec4 nativeValue79=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r7.w=nativeValue79.w;
vec4 nativeValue80=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r7).xyzw,(r6).xyzw);r6.xyzw=nativeValue80.xyzw;
vec4 nativeValue81=((r6).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz));r7.xyz=nativeValue81.xyz;
vec4 nativeValue82=fma(-((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy),(r6).zxyz,-((r7).xyzx));r7.xyz=nativeValue82.xyz;
vec4 nativeValue83=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r6).xyzx,(r7).xyzx);r6.xyz=nativeValue83.xyz;
vec4 nativeValue84=fma((r6).wwww,-((C_cb9[int(floatBitsToInt(r0).z)+32]).xxyz),(r6).xxyz);r0.yzw=nativeValue84.yzw;
vec4 nativeValue85=((r0).yyzw)+(-((r3).xxyz));r0.yzw=nativeValue85.yzw;
vec4 nativeValue86=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r5.xw=nativeValue86.xw;
vec4 nativeValue87=(-((r4).yzxy))*((r5).zwyz);r3.xyz=nativeValue87.xyz;
vec4 nativeValue88=fma((r5).yzwy,-((r4).zxyz),-((r3).xyzx));r3.xyz=nativeValue88.xyz;
vec4 nativeValue89=vec4(dot(((r5).yzyy).xy,(-((r4).yzyy)).xy));r6.x=nativeValue89.x;
vec4 nativeValue90=-((r6).xxxx);r3.w=nativeValue90.w;
vec4 nativeValue91=fma((r4).wwww,(r5).xyzw,(r3).xyzw);r3.xyzw=nativeValue91.xyzw;
vec4 nativeValue92=((r3).yzxy)*((r4).zxyz);r5.xyz=nativeValue92.xyz;
vec4 nativeValue93=fma((r4).yzxy,(r3).zxyz,-((r5).xyzx));r5.xyz=nativeValue93.xyz;
vec4 nativeValue94=fma((r4).wwww,(r3).xyzx,(r5).xyzx);r3.xyz=nativeValue94.xyz;
vec4 nativeValue95=fma((r3).wwww,(r4).xyzx,(r3).xyzx);r3.xyz=nativeValue95.xyz;
vec4 nativeValue96=((r0).yzwy)+((r3).xyzx);r3.xyz=nativeValue96.xyz;
vec4 nativeValue97=((r2).wwyz)*(-((r4).yyzx));r0.yzw=nativeValue97.yzw;
vec4 nativeValue98=fma((r2).zwyz,-((r4).zxyz),-((r0).yzwy));r5.xyz=nativeValue98.xyz;
vec4 nativeValue99=vec4(dot(((r2).yzwy).xyz,(-((r4).xyzx)).xyz));r0.y=nativeValue99.y;
vec4 nativeValue100=-((r0).yyyy);r5.w=nativeValue100.w;
vec4 nativeValue101=((r2).yzwy)*((r4).wwww);r6.xyz=nativeValue101.xyz;
vec4 nativeValue102=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r6.w=nativeValue102.w;
vec4 nativeValue103=((r5).xyzw)+((r6).xyzw);r5.xyzw=nativeValue103.xyzw;
vec4 nativeValue104=((r4).zzxy)*((r5).yyzx);r0.yzw=nativeValue104.yzw;
vec4 nativeValue105=fma((r4).yyzx,(r5).zzxy,-((r0).yyzw));r0.yzw=nativeValue105.yzw;
vec4 nativeValue106=fma((r4).wwww,(r5).xxyz,(r0).yyzw);r0.yzw=nativeValue106.yzw;
vec4 nativeValue107=fma((r5).wwww,(r4).xyzx,(r0).yzwy);r4.xyz=nativeValue107.xyz;
vec4 nativeValue108=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000003u,0x00000003u,0x00000003u,0x00000003u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).xxxx));r0.x=nativeValue108.x;
vec4 nativeValue109=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r4.w=nativeValue109.w;
uint nativeUavAddress110=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress110<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress110]=(r4).xyzw;
vec4 nativeValue111=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000001u,0x00000002u,0x00000000u)))));r0.yz=nativeValue111.yz;
vec4 nativeValue112=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r3.w=nativeValue112.w;
uint nativeUavAddress113=(floatBitsToUint((r0).yyyy)).x;
if(nativeUavAddress113<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress113]=(r3).xyzw;
vec4 nativeValue114=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.x=nativeValue114.x;
vec4 nativeValue115=fma((r2).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x2fc00000u,0x2f800000u)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x40200000u,0x00000000u)));r1.zw=nativeValue115.zw;
uint nativeUavAddress116=(floatBitsToUint((r0).zzzz)).x;
if(nativeUavAddress116<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress116]=(r1).xyzw;
}
return;
}

void main(){d2SourceCompute();}
