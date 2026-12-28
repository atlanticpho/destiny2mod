#version 430
layout(local_size_x=64,local_size_y=1,local_size_z=1)in;
uniform vec4 C_cb0[92];
uniform vec4 C_cb12[8];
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
vec4 r0,r1,r2,r3,r4,r5,r6,r7,r8,r9;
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
vec4 nativeValue14=((r0).wwww)+((C_cb0[19]).xxxx);r1.z=nativeValue14.z;
vec4 nativeValue15=((r1).zzzz)+((C_cb0[21]).xxxx);r0.w=nativeValue15.w;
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
vec4 nativeValue28=uintBitsToFloat(floatBitsToUint((r0).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.w=nativeValue28.w;
vec4 nativeValue29=vec4(floatBitsToUint((r0).wwww));r2.y=nativeValue29.y;
vec4 nativeValue30=((r2).yyyy)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r3.z=nativeValue30.z;
vec4 nativeValue31=uintBitsToFloat(floatBitsToUint((r0).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.w=nativeValue31.w;
vec4 nativeValue32=vec4(floatBitsToUint((r0).wwww));r2.y=nativeValue32.y;
vec4 nativeValue33=((r2).yyyy)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r3.w=nativeValue33.w;
vec4 nativeValue34=uintBitsToFloat(floatBitsToUint((r0).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.w=nativeValue34.w;
vec4 nativeValue35=vec4(floatBitsToUint((r0).wwww));r2.y=nativeValue35.y;
vec4 nativeValue36=((r2).yyyy)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r4.x=nativeValue36.x;
vec4 nativeValue37=uintBitsToFloat(floatBitsToUint((r0).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.w=nativeValue37.w;
vec4 nativeValue38=vec4(floatBitsToUint((r0).wwww));r2.y=nativeValue38.y;
vec4 nativeValue39=((r2).yyyy)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r4.y=nativeValue39.y;
vec4 nativeValue40=fma((r2).yyyy,uintBitsToFloat(uvec4(0x00000000u,0xb1000000u,0xb1f00000u,0xafb33333u)),uintBitsToFloat(uvec4(0x00000000u,0x41200000u,0x42b40000u,0x3fc00000u)));r2.yzw=nativeValue40.yzw;
vec4 nativeValue41=((r2).zzzz)*(uintBitsToFloat(uvec4(0x3c8ef998u,0x3c8ef998u,0x3c8ef998u,0x3c8ef998u)));r2.z=nativeValue41.z;
vec4 nativeValue42=uintBitsToFloat(floatBitsToUint((r0).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.w=nativeValue42.w;
vec4 nativeValue43=vec4(floatBitsToUint((r0).wwww));r0.w=nativeValue43.w;
vec4 nativeValue44=((r0).wwww)*(uintBitsToFloat(uvec4(0x30c90fdbu,0x30c90fdbu,0x30c90fdbu,0x30c90fdbu)));r0.w=nativeValue44.w;
vec4 nativeAngle45=(r0).wwww;
vec4 nativeValue45=sin(nativeAngle45);r5.x=nativeValue45.x;
vec4 nativeValue46=cos(nativeAngle45);r6.x=nativeValue46.x;
vec4 nativeValue47=((r2).wwww)*((r5).xxxx);r5.y=nativeValue47.y;
vec4 nativeValue48=((r2).wwww)*((r6).xxxx);r5.z=nativeValue48.z;
vec4 nativeAngle49=(r2).zzzz;
vec4 nativeValue49=sin(nativeAngle49);r6.x=nativeValue49.x;
vec4 nativeValue50=cos(nativeAngle49);r7.x=nativeValue50.x;
vec4 nativeValue51=vec4(dot(((r5).yzyy).xy,((r5).yzyy).xy));r0.w=nativeValue51.w;
vec4 nativeValue52=sqrt((r0).wwww);r0.w=nativeValue52.w;
vec4 nativeValue53=sourceMax((r0).wwww,uintBitsToFloat(uvec4(0x38d1b717u,0x38d1b717u,0x38d1b717u,0x38d1b717u)));r0.w=nativeValue53.w;
vec4 nativeValue54=((r5).yyyz)/((r0).wwww);r2.zw=nativeValue54.zw;
vec4 nativeValue55=((r6).xxxx)*((r2).zzwz);r7.yz=nativeValue55.yz;
vec4 nativeValue56=((r2).yyyy)*((r7).xxyz);r2.yzw=nativeValue56.yzw;
vec4 nativeValue57=((C_cb9[int(floatBitsToInt(r0).z)+0]).zxyz)*((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy);r6.xyz=nativeValue57.xyz;
vec4 nativeValue58=fma((C_cb9[int(floatBitsToInt(r0).z)+0]).yzxy,(C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz,-((r6).xyzx));r6.xyz=nativeValue58.xyz;
vec4 nativeValue59=vec4(dot(((C_cb9[int(floatBitsToInt(r0).z)+0]).xyzx).xyz,((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx).xyz));r0.w=nativeValue59.w;
vec4 nativeValue60=-((r0).wwww);r6.w=nativeValue60.w;
vec4 nativeValue61=(C_cb9[int(floatBitsToInt(r0).z)+0]).xyzx;r7.xyz=nativeValue61.xyz;
vec4 nativeValue62=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r7.w=nativeValue62.w;
vec4 nativeValue63=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r7).xyzw,(r6).xyzw);r6.xyzw=nativeValue63.xyzw;
vec4 nativeValue64=((r6).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz));r7.xyz=nativeValue64.xyz;
vec4 nativeValue65=fma(-((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy),(r6).zxyz,-((r7).xyzx));r7.xyz=nativeValue65.xyz;
vec4 nativeValue66=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r6).xyzx,(r7).xyzx);r6.xyz=nativeValue66.xyz;
vec4 nativeValue67=fma((r6).wwww,-((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx),(r6).xyzx);r6.xyz=nativeValue67.xyz;
vec4 nativeValue68=((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz));r7.xyz=nativeValue68.xyz;
vec4 nativeValue69=fma(-((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy),(C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz,-((r7).xyzx));r7.xyz=nativeValue69.xyz;
vec4 nativeValue70=vec4(dot((-((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx)).xyz,((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx).xyz));r0.w=nativeValue70.w;
vec4 nativeValue71=-((r0).wwww);r8.w=nativeValue71.w;
vec4 nativeValue72=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx,(r7).xyzx);r8.xyz=nativeValue72.xyz;
vec4 nativeValue73=(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x3f800000u)))*((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzw);r7.xyzw=nativeValue73.xyzw;
vec4 nativeValue74=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r7).xyzw,(r8).xyzw);r7.xyzw=nativeValue74.xyzw;
vec4 nativeValue75=((C_cb9[int(floatBitsToInt(r0).y)+0]).zxyz)*((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy);r8.xyz=nativeValue75.xyz;
vec4 nativeValue76=fma((C_cb9[int(floatBitsToInt(r0).y)+0]).yzxy,(C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz,-((r8).xyzx));r8.xyz=nativeValue76.xyz;
vec4 nativeValue77=vec4(dot(((C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx).xyz,((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx).xyz));r0.w=nativeValue77.w;
vec4 nativeValue78=-((r0).wwww);r8.w=nativeValue78.w;
vec4 nativeValue79=(C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx;r9.xyz=nativeValue79.xyz;
vec4 nativeValue80=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r9.w=nativeValue80.w;
vec4 nativeValue81=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r9).xyzw,(r8).xyzw);r8.xyzw=nativeValue81.xyzw;
vec4 nativeValue82=((r8).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz));r9.xyz=nativeValue82.xyz;
vec4 nativeValue83=fma(-((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy),(r8).zxyz,-((r9).xyzx));r9.xyz=nativeValue83.xyz;
vec4 nativeValue84=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r8).xyzx,(r9).xyzx);r8.xyz=nativeValue84.xyz;
vec4 nativeValue85=fma((r8).wwww,-((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx),(r8).xyzx);r8.xyz=nativeValue85.xyz;
vec4 nativeValue86=(-((r6).xyzx))+((r8).xyzx);r6.xyz=nativeValue86.xyz;
vec4 nativeValue87=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r5.xw=nativeValue87.xw;
vec4 nativeValue88=((r5).zwyz)*(-((r7).yzxy));r8.xyz=nativeValue88.xyz;
vec4 nativeValue89=fma((r5).yzwy,-((r7).zxyz),-((r8).xyzx));r8.xyz=nativeValue89.xyz;
vec4 nativeValue90=vec4(dot(((r5).yzyy).xy,(-((r7).yzyy)).xy));r0.y=nativeValue90.y;
vec4 nativeValue91=-((r0).yyyy);r8.w=nativeValue91.w;
vec4 nativeValue92=fma((r7).wwww,(r5).xyzw,(r8).xyzw);r5.xyzw=nativeValue92.xyzw;
vec4 nativeValue93=((r5).yzxy)*((r7).zxyz);r8.xyz=nativeValue93.xyz;
vec4 nativeValue94=fma((r7).yzxy,(r5).zxyz,-((r8).xyzx));r8.xyz=nativeValue94.xyz;
vec4 nativeValue95=fma((r7).wwww,(r5).xyzx,(r8).xyzx);r5.xyz=nativeValue95.xyz;
vec4 nativeValue96=fma((r5).wwww,(r7).xyzx,(r5).xyzx);r5.xyz=nativeValue96.xyz;
vec4 nativeValue97=((r6).xyzx)+((r5).xyzx);r5.xyz=nativeValue97.xyz;
vec4 nativeValue98=((r2).wyzw)*(-((r7).yzxy));r6.xyz=nativeValue98.xyz;
vec4 nativeValue99=fma((r2).zwyz,-((r7).zxyz),-((r6).xyzx));r6.xyz=nativeValue99.xyz;
vec4 nativeValue100=vec4(dot(((r2).yzwy).xyz,(-((r7).xyzx)).xyz));r0.y=nativeValue100.y;
vec4 nativeValue101=-((r0).yyyy);r6.w=nativeValue101.w;
vec4 nativeValue102=((r2).yzwy)*((r7).wwww);r8.xyz=nativeValue102.xyz;
vec4 nativeValue103=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r8.w=nativeValue103.w;
vec4 nativeValue104=((r6).xyzw)+((r8).xyzw);r6.xyzw=nativeValue104.xyzw;
vec4 nativeValue105=((r6).yyzx)*((r7).zzxy);r2.yzw=nativeValue105.yzw;
vec4 nativeValue106=fma((r7).yyzx,(r6).zzxy,-((r2).yyzw));r2.yzw=nativeValue106.yzw;
vec4 nativeValue107=fma((r7).wwww,(r6).xxyz,(r2).yyzw);r2.yzw=nativeValue107.yzw;
vec4 nativeValue108=fma((r6).wwww,(r7).xyzx,(r2).yzwy);r6.xyz=nativeValue108.xyz;
vec4 nativeValue109=((r5).zzxy)*(-((C_cb9[int(floatBitsToInt(r0).z)+32]).yyzx));r2.yzw=nativeValue109.yzw;
vec4 nativeValue110=fma((r5).yzxy,-((C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz),-((r2).yzwy));r7.xyz=nativeValue110.xyz;
vec4 nativeValue111=vec4(dot(((r5).xyzx).xyz,(-((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx)).xyz));r0.y=nativeValue111.y;
vec4 nativeValue112=-((r0).yyyy);r7.w=nativeValue112.w;
vec4 nativeValue113=((r5).xyzx)*((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww);r8.xyz=nativeValue113.xyz;
vec4 nativeValue114=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r8.w=nativeValue114.w;
vec4 nativeValue115=((r7).xyzw)+((r8).xyzw);r7.xyzw=nativeValue115.xyzw;
vec4 nativeValue116=((r7).yyzx)*((C_cb9[int(floatBitsToInt(r0).z)+32]).zzxy);r2.yzw=nativeValue116.yzw;
vec4 nativeValue117=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).yyzx,(r7).zzxy,-((r2).yyzw));r2.yzw=nativeValue117.yzw;
vec4 nativeValue118=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r7).xxyz,(r2).yyzw);r2.yzw=nativeValue118.yzw;
vec4 nativeValue119=fma((r7).wwww,(C_cb9[int(floatBitsToInt(r0).z)+32]).xxyz,(r2).yyzw);r2.yzw=nativeValue119.yzw;
vec4 nativeValue120=((r2).yyzw)+((C_cb9[int(floatBitsToInt(r0).z)+0]).xxyz);r0.yzw=nativeValue120.yzw;
vec4 nativeValue121=((r0).yyzw)+(-((C_cb12[7]).xxyz));r0.yzw=nativeValue121.yzw;
vec4 nativeValue122=vec4(dot(((r0).yzwy).xyz,((r0).yzwy).xyz));r0.y=nativeValue122.y;
vec4 nativeValue123=sqrt((r0).yyyy);r6.w=nativeValue123.w;
vec4 nativeValue124=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000005u,0x00000005u,0x00000005u,0x00000005u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).xxxx));r0.x=nativeValue124.x;
uint nativeUavAddress125=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress125<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress125]=(r6).xyzw;
vec4 nativeValue126=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r6.xyzw=nativeValue126.xyzw;
vec4 nativeValue127=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r5.w=nativeValue127.w;
uint nativeUavAddress128=(floatBitsToUint((r6).xxxx)).x;
if(nativeUavAddress128<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress128]=(r5).xyzw;
vec4 nativeValue129=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.xyw=nativeValue129.xyw;
uint nativeUavAddress130=(floatBitsToUint((r6).yyyy)).x;
if(nativeUavAddress130<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress130]=(r1).xyzw;
vec4 nativeValue131=fma((r2).xxxx,uintBitsToFloat(uvec4(0x30200000u,0x2f800000u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x3f800000u,0x00000000u,0x00000000u,0x00000000u)));r3.xy=nativeValue131.xy;
uint nativeUavAddress132=(floatBitsToUint((r6).zzzz)).x;
if(nativeUavAddress132<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress132]=(r3).xyzw;
vec4 nativeValue133=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r4.zw=nativeValue133.zw;
uint nativeUavAddress134=(floatBitsToUint((r6).wwww)).x;
if(nativeUavAddress134<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress134]=(r4).xyzw;
}
return;
}

void main(){d2SourceCompute();}
