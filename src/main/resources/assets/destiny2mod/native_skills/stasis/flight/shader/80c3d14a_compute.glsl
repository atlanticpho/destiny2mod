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
vec4 r0,r1,r2,r3,r4,r5,r6,r7,r8,r9,r10;
vec4 nativeValue0=(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)))+((C_cb0[89]).xxxx);r0.x=nativeValue0.x;
vec4 nativeValue1=uintBitsToFloat(sourceFtou((r0).xxxx));r0.x=nativeValue1.x;
vec4 nativeValue2=uintBitsToFloat(uvec4(lessThan(floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx),floatBitsToUint((r0).xxxx)))*0xffffffffu);r0.x=nativeValue2.x;
if(floatBitsToUint((r0).xxxx).x!=0u){
vec4 nativeValue3=uintBitsToFloat(sourceFtou((C_cb0[91]).xxxx));r0.x=nativeValue3.x;
vec4 nativeValue4=(uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)))+((C_cb10[0]).xxxx);r0.y=nativeValue4.y;
vec4 nativeValue5=intBitsToFloat(sourceFtoi((r0).yyyy));r0.y=nativeValue5.y;
vec4 nativeValue6=intBitsToFloat(sourceFtoi((C_cb0[23]).xxxx));r0.z=nativeValue6.z;
vec4 nativeValue7=uintBitsToFloat((floatBitsToUint((r0).zzzz))+(floatBitsToUint((r0).yyyy)));r0.y=nativeValue7.y;
vec4 nativeValue8=(uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)))+((C_cb10[1]).xxxx);r0.z=nativeValue8.z;
vec4 nativeValue9=uintBitsToFloat(uvec4(lessThan((C_cb0[23]).xxxx,(C_cb0[24]).xxxx))*0xffffffffu);r0.w=nativeValue9.w;
vec4 nativeValue10=uintBitsToFloat((floatBitsToUint((r0).wwww))&(floatBitsToUint((C_cb0[23]).xxxx)));r0.w=nativeValue10.w;
vec4 nativeValue11=intBitsToFloat(sourceFtoi((r0).zzzw));r0.zw=nativeValue11.zw;
vec4 nativeValue12=uintBitsToFloat((floatBitsToUint((r0).wwww))+(floatBitsToUint((r0).zzzz)));r0.z=nativeValue12.z;
vec4 nativeValue13=vec4(floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx));r0.w=nativeValue13.w;
vec4 nativeValue14=((r0).wwww)+((C_cb0[19]).xxxx);r1.x=nativeValue14.x;
vec4 nativeValue15=((r1).xxxx)+((C_cb0[21]).xxxx);r0.w=nativeValue15.w;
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
vec4 nativeValue28=((r2).xxxx)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r1.z=nativeValue28.z;
vec4 nativeValue29=uintBitsToFloat(floatBitsToUint((r0).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.w=nativeValue29.w;
vec4 nativeValue30=vec4(floatBitsToUint((r0).wwww));r2.x=nativeValue30.x;
vec4 nativeValue31=((r2).xxxx)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r1.w=nativeValue31.w;
vec4 nativeValue32=uintBitsToFloat(floatBitsToUint((r0).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.w=nativeValue32.w;
vec4 nativeValue33=vec4(floatBitsToUint((r0).wwww));r2.x=nativeValue33.x;
vec4 nativeValue34=((r2).xxxx)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r2.x=nativeValue34.x;
vec4 nativeValue35=uintBitsToFloat(floatBitsToUint((r0).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.w=nativeValue35.w;
vec4 nativeValue36=vec4(floatBitsToUint((r0).wwww));r3.x=nativeValue36.x;
vec4 nativeValue37=uintBitsToFloat(floatBitsToUint((r0).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.w=nativeValue37.w;
vec4 nativeValue38=vec4(floatBitsToUint((r0).wwww));r3.y=nativeValue38.y;
vec4 nativeValue39=uintBitsToFloat(floatBitsToUint((r0).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.w=nativeValue39.w;
vec4 nativeValue40=vec4(floatBitsToUint((r0).wwww));r3.z=nativeValue40.z;
vec4 nativeValue41=((r3).yyyz)*(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x2f800000u,0x2f800000u)));r2.zw=nativeValue41.zw;
vec4 nativeValue42=uintBitsToFloat(floatBitsToUint((r0).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.w=nativeValue42.w;
vec4 nativeValue43=vec4(floatBitsToUint((r0).wwww));r3.z=nativeValue43.z;
vec4 nativeValue44=((r3).zzzz)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r4.x=nativeValue44.x;
vec4 nativeValue45=uintBitsToFloat(floatBitsToUint((r0).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.w=nativeValue45.w;
vec4 nativeValue46=vec4(floatBitsToUint((r0).wwww));r3.z=nativeValue46.z;
vec4 nativeValue47=uintBitsToFloat(floatBitsToUint((r0).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.w=nativeValue47.w;
vec4 nativeValue48=vec4(floatBitsToUint((r0).wwww));r3.w=nativeValue48.w;
vec4 nativeValue49=((r3).zzwz)*(uintBitsToFloat(uvec4(0x00000000u,0x2f800000u,0x2f800000u,0x00000000u)));r4.yz=nativeValue49.yz;
vec4 nativeValue50=((r3).xxxx)*(uintBitsToFloat(uvec4(0x2f800000u,0x3075c87eu,0x2e4ccccdu,0x00000000u)));r5.xyz=nativeValue50.xyz;
vec4 nativeValue51=fma((r3).xxxx,uintBitsToFloat(uvec4(0x2feb90fbu,0x2feb90fbu,0x2feb90fbu,0x2feb90fbu)),uintBitsToFloat(uvec4(0xc095c87eu,0xc095c87eu,0xc095c87eu,0xc095c87eu)));r3.x=nativeValue51.x;
vec4 nativeValue52=((r5).xxxx)*((r5).xxxx);r3.w=nativeValue52.w;
vec4 nativeValue53=sourceSat(fma((r3).xxxx,(r3).wwww,(r5).yyyy));r3.x=nativeValue53.x;
vec4 nativeValue54=((r3).xxxx)+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r6.x=nativeValue54.x;
vec4 nativeValue55=fma((r3).yyyy,uintBitsToFloat(uvec4(0x2f000000u,0x2f000000u,0x2f000000u,0x2f000000u)),uintBitsToFloat(uvec4(0x3fc00000u,0x3fc00000u,0x3fc00000u,0x3fc00000u)));r1.y=nativeValue55.y;
vec4 nativeValue56=fma((r3).zzzz,uintBitsToFloat(uvec4(0x2e97b41cu,0x3066969au,0x00000000u,0x2e3def85u)),uintBitsToFloat(uvec4(0x00000000u,0xbf985ec4u,0x00000000u,0x3f50841fu)));r3.xyw=nativeValue56.xyw;
vec4 nativeValue57=uintBitsToFloat(uvec4(greaterThanEqual((r3).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x4eb851ecu,0x4f162fcfu,0x4f800000u))))*0xffffffffu);r7.xyzw=nativeValue57.xyzw;
vec4 nativeValue58=uintBitsToFloat((floatBitsToUint((r7).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r7.xyzw=nativeValue58.xyzw;
vec4 nativeValue59=((r7).yzwy)+((r7).xyzx);r7.xyz=nativeValue59.xyz;
vec4 nativeValue60=((r7).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r7.xyz=nativeValue60.xyz;
vec4 nativeValue61=((r7).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r7.xyz=nativeValue61.xyz;
vec4 nativeValue62=fract((r7).xyzx);r7.xyz=nativeValue62.xyz;
vec4 nativeValue63=((r3).xywx)*((r7).xyzx);r3.xyz=nativeValue63.xyz;
vec4 nativeValue64=((r3).xyxx)+((r3).xyxx);r3.xy=nativeValue64.xy;
vec4 nativeValue65=((r3).yyyy)+((r3).xxxx);r3.x=nativeValue65.x;
vec4 nativeValue66=sourceSat(fma((r3).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r3).xxxx));r3.x=nativeValue66.x;
vec4 nativeValue67=fma((r3).xxxx,uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0xbf000000u,0xbf000000u)),uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)));r3.z=nativeValue67.z;
vec4 nativeValue68=uintBitsToFloat(floatBitsToUint((r0).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.w=nativeValue68.w;
vec4 nativeValue69=vec4(floatBitsToUint((r0).wwww));r0.w=nativeValue69.w;
vec4 nativeValue70=((r0).wwww)*(uintBitsToFloat(uvec4(0x30c90fdbu,0x30c90fdbu,0x30c90fdbu,0x30c90fdbu)));r0.w=nativeValue70.w;
vec4 nativeAngle71=(r0).wwww;
vec4 nativeValue71=sin(nativeAngle71);r7.x=nativeValue71.x;
vec4 nativeValue72=cos(nativeAngle71);r8.x=nativeValue72.x;
vec4 nativeValue73=((r5).zzzz)*((r7).xxxx);r7.y=nativeValue73.y;
vec4 nativeValue74=((r5).zzzz)*((r8).xxxx);r7.z=nativeValue74.z;
vec4 nativeValue75=vec4(dot(((r7).yzyy).xy,((r7).yzyy).xy));r0.w=nativeValue75.w;
vec4 nativeValue76=sqrt((r0).wwww);r0.w=nativeValue76.w;
vec4 nativeValue77=sourceMax((r0).wwww,uintBitsToFloat(uvec4(0x38d1b717u,0x38d1b717u,0x38d1b717u,0x38d1b717u)));r0.w=nativeValue77.w;
vec4 nativeValue78=((r7).yyzy)/((r0).wwww);r5.yz=nativeValue78.yz;
vec4 nativeValue79=((r6).xxxx)*((r5).yyzy);r6.yz=nativeValue79.yz;
vec4 nativeValue80=((r6).xxyz)*(uintBitsToFloat(uvec4(0x00000000u,0x3f248db6u,0x3f441b81u,0x3f441b81u)));r5.yzw=nativeValue80.yzw;
vec4 nativeValue81=((C_cb9[int(floatBitsToInt(r0).z)+0]).zxyz)*((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy);r6.xyz=nativeValue81.xyz;
vec4 nativeValue82=fma((C_cb9[int(floatBitsToInt(r0).z)+0]).yzxy,(C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz,-((r6).xyzx));r6.xyz=nativeValue82.xyz;
vec4 nativeValue83=vec4(dot(((C_cb9[int(floatBitsToInt(r0).z)+0]).xyzx).xyz,((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx).xyz));r0.w=nativeValue83.w;
vec4 nativeValue84=-((r0).wwww);r6.w=nativeValue84.w;
vec4 nativeValue85=(C_cb9[int(floatBitsToInt(r0).z)+0]).xyzx;r8.xyz=nativeValue85.xyz;
vec4 nativeValue86=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r8.w=nativeValue86.w;
vec4 nativeValue87=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r8).xyzw,(r6).xyzw);r6.xyzw=nativeValue87.xyzw;
vec4 nativeValue88=((r6).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz));r8.xyz=nativeValue88.xyz;
vec4 nativeValue89=fma(-((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy),(r6).zxyz,-((r8).xyzx));r8.xyz=nativeValue89.xyz;
vec4 nativeValue90=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r6).xyzx,(r8).xyzx);r6.xyz=nativeValue90.xyz;
vec4 nativeValue91=fma((r6).wwww,-((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx),(r6).xyzx);r6.xyz=nativeValue91.xyz;
vec4 nativeValue92=((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz));r8.xyz=nativeValue92.xyz;
vec4 nativeValue93=fma(-((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy),(C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz,-((r8).xyzx));r8.xyz=nativeValue93.xyz;
vec4 nativeValue94=vec4(dot((-((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx)).xyz,((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx).xyz));r0.w=nativeValue94.w;
vec4 nativeValue95=-((r0).wwww);r9.w=nativeValue95.w;
vec4 nativeValue96=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx,(r8).xyzx);r9.xyz=nativeValue96.xyz;
vec4 nativeValue97=(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x3f800000u)))*((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzw);r8.xyzw=nativeValue97.xyzw;
vec4 nativeValue98=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r8).xyzw,(r9).xyzw);r8.xyzw=nativeValue98.xyzw;
vec4 nativeValue99=((C_cb9[int(floatBitsToInt(r0).y)+0]).zxyz)*((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy);r9.xyz=nativeValue99.xyz;
vec4 nativeValue100=fma((C_cb9[int(floatBitsToInt(r0).y)+0]).yzxy,(C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz,-((r9).xyzx));r9.xyz=nativeValue100.xyz;
vec4 nativeValue101=vec4(dot(((C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx).xyz,((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx).xyz));r0.w=nativeValue101.w;
vec4 nativeValue102=-((r0).wwww);r9.w=nativeValue102.w;
vec4 nativeValue103=(C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx;r10.xyz=nativeValue103.xyz;
vec4 nativeValue104=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r10.w=nativeValue104.w;
vec4 nativeValue105=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r10).xyzw,(r9).xyzw);r9.xyzw=nativeValue105.xyzw;
vec4 nativeValue106=((r9).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz));r10.xyz=nativeValue106.xyz;
vec4 nativeValue107=fma(-((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy),(r9).zxyz,-((r10).xyzx));r10.xyz=nativeValue107.xyz;
vec4 nativeValue108=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r9).xyzx,(r10).xyzx);r9.xyz=nativeValue108.xyz;
vec4 nativeValue109=fma((r9).wwww,-((C_cb9[int(floatBitsToInt(r0).z)+32]).xxyz),(r9).xxyz);r0.yzw=nativeValue109.yzw;
vec4 nativeValue110=((r0).yyzw)+(-((r6).xxyz));r0.yzw=nativeValue110.yzw;
vec4 nativeValue111=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r7.xw=nativeValue111.xw;
vec4 nativeValue112=((r7).zwyz)*(-((r8).yzxy));r6.xyz=nativeValue112.xyz;
vec4 nativeValue113=fma((r7).yzwy,-((r8).zxyz),-((r6).xyzx));r6.xyz=nativeValue113.xyz;
vec4 nativeValue114=vec4(dot(((r7).yzyy).xy,(-((r8).yzyy)).xy));r9.x=nativeValue114.x;
vec4 nativeValue115=-((r9).xxxx);r6.w=nativeValue115.w;
vec4 nativeValue116=fma((r8).wwww,(r7).xyzw,(r6).xyzw);r6.xyzw=nativeValue116.xyzw;
vec4 nativeValue117=((r6).yzxy)*((r8).zxyz);r7.xyz=nativeValue117.xyz;
vec4 nativeValue118=fma((r8).yzxy,(r6).zxyz,-((r7).xyzx));r7.xyz=nativeValue118.xyz;
vec4 nativeValue119=fma((r8).wwww,(r6).xyzx,(r7).xyzx);r6.xyz=nativeValue119.xyz;
vec4 nativeValue120=fma((r6).wwww,(r8).xyzx,(r6).xyzx);r6.xyz=nativeValue120.xyz;
vec4 nativeValue121=((r0).yzwy)+((r6).xyzx);r6.xyz=nativeValue121.xyz;
vec4 nativeValue122=((r5).wwyz)*(-((r8).yyzx));r0.yzw=nativeValue122.yzw;
vec4 nativeValue123=fma((r5).zwyz,-((r8).zxyz),-((r0).yzwy));r7.xyz=nativeValue123.xyz;
vec4 nativeValue124=vec4(dot(((r5).yzwy).xyz,(-((r8).xyzx)).xyz));r0.y=nativeValue124.y;
vec4 nativeValue125=-((r0).yyyy);r7.w=nativeValue125.w;
vec4 nativeValue126=((r5).yzwy)*((r8).wwww);r9.xyz=nativeValue126.xyz;
vec4 nativeValue127=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r9.w=nativeValue127.w;
vec4 nativeValue128=((r7).xyzw)+((r9).xyzw);r7.xyzw=nativeValue128.xyzw;
vec4 nativeValue129=((r7).yyzx)*((r8).zzxy);r0.yzw=nativeValue129.yzw;
vec4 nativeValue130=fma((r8).yyzx,(r7).zzxy,-((r0).yyzw));r0.yzw=nativeValue130.yzw;
vec4 nativeValue131=fma((r8).wwww,(r7).xxyz,(r0).yyzw);r0.yzw=nativeValue131.yzw;
vec4 nativeValue132=fma((r7).wwww,(r8).xyzx,(r0).yzwy);r7.xyz=nativeValue132.xyz;
vec4 nativeValue133=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000006u,0x00000006u,0x00000006u,0x00000006u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).xxxx));r0.x=nativeValue133.x;
vec4 nativeValue134=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r7.w=nativeValue134.w;
uint nativeUavAddress135=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress135<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress135]=(r7).xyzw;
vec4 nativeValue136=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r7.xyzw=nativeValue136.xyzw;
vec4 nativeValue137=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r6.w=nativeValue137.w;
uint nativeUavAddress138=(floatBitsToUint((r7).xxxx)).x;
if(nativeUavAddress138<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress138]=(r6).xyzw;
vec4 nativeValue139=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r3.xyw=nativeValue139.xyw;
uint nativeUavAddress140=(floatBitsToUint((r7).yyyy)).x;
if(nativeUavAddress140<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress140]=(r3).xyzw;
uint nativeUavAddress141=(floatBitsToUint((r7).zzzz)).x;
if(nativeUavAddress141<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress141]=(r1).xyzw;
vec4 nativeValue142=(r5).xxxx;r2.y=nativeValue142.y;
uint nativeUavAddress143=(floatBitsToUint((r7).wwww)).x;
if(nativeUavAddress143<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress143]=(r2).xyzw;
vec4 nativeValue144=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000005u,0x00000005u,0x00000005u,0x00000005u)))));r0.y=nativeValue144.y;
vec4 nativeValue145=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r4.w=nativeValue145.w;
uint nativeUavAddress146=(floatBitsToUint((r0).yyyy)).x;
if(nativeUavAddress146<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress146]=(r4).xyzw;
}
return;
}

void main(){d2SourceCompute();}
