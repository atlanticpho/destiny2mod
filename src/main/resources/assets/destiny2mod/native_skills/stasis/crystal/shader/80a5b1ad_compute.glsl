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
vec4 nativeValue24=((r0).wwww)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r1.z=nativeValue24.z;
vec4 nativeValue25=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue25.z;
vec4 nativeValue26=vec4(floatBitsToUint((r0).zzzz));r0.w=nativeValue26.w;
vec4 nativeValue27=((r0).wwww)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r1.w=nativeValue27.w;
vec4 nativeValue28=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue28.z;
vec4 nativeValue29=vec4(floatBitsToUint((r0).zzzz));r0.w=nativeValue29.w;
vec4 nativeValue30=((r0).wwww)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r2.x=nativeValue30.x;
vec4 nativeValue31=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue31.z;
vec4 nativeValue32=vec4(floatBitsToUint((r0).zzzz));r0.w=nativeValue32.w;
vec4 nativeValue33=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue33.z;
vec4 nativeValue34=vec4(floatBitsToUint((r0).zzzz));r3.x=nativeValue34.x;
vec4 nativeValue35=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue35.z;
vec4 nativeValue36=vec4(floatBitsToUint((r0).zzzz));r3.y=nativeValue36.y;
vec4 nativeValue37=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue37.z;
vec4 nativeValue38=vec4(floatBitsToUint((r0).zzzz));r3.z=nativeValue38.z;
vec4 nativeValue39=((r3).zzzz)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r4.x=nativeValue39.x;
vec4 nativeValue40=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue40.z;
vec4 nativeValue41=vec4(floatBitsToUint((r0).zzzz));r3.z=nativeValue41.z;
vec4 nativeValue42=((r3).zzzz)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r4.y=nativeValue42.y;
vec4 nativeValue43=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue43.z;
vec4 nativeValue44=vec4(floatBitsToUint((r0).zzzz));r3.z=nativeValue44.z;
vec4 nativeValue45=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue45.z;
vec4 nativeValue46=vec4(floatBitsToUint((r0).zzzz));r3.w=nativeValue46.w;
vec4 nativeValue47=((r3).zzzw)*(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x2f800000u,0x2f800000u)));r4.zw=nativeValue47.zw;
vec4 nativeValue48=((r0).wwww)*(uintBitsToFloat(uvec4(0x00000000u,0x2f800000u,0x3075c87eu,0x00000000u)));r2.yz=nativeValue48.yz;
vec4 nativeValue49=fma((r0).wwww,uintBitsToFloat(uvec4(0x2feb90fbu,0x2feb90fbu,0x2feb90fbu,0x2feb90fbu)),uintBitsToFloat(uvec4(0xc095c87eu,0xc095c87eu,0xc095c87eu,0xc095c87eu)));r0.w=nativeValue49.w;
vec4 nativeValue50=((r2).yyyy)*((r2).yyyy);r3.w=nativeValue50.w;
vec4 nativeValue51=sourceSat(fma((r0).wwww,(r3).wwww,(r2).zzzz));r0.w=nativeValue51.w;
vec4 nativeValue52=fma((r0).wwww,uintBitsToFloat(uvec4(0xc0a00000u,0xc0a00000u,0xc0a00000u,0xc0a00000u)),uintBitsToFloat(uvec4(0x41200000u,0x41200000u,0x41200000u,0x41200000u)));r5.x=nativeValue52.x;
vec4 nativeValue53=((r3).xxxx)*(uintBitsToFloat(uvec4(0x2f800000u,0x2e698b2fu,0x00000000u,0x00000000u)));r6.xy=nativeValue53.xy;
vec4 nativeValue54=((r3).yyyy)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r2.w=nativeValue54.w;
vec4 nativeValue55=fma((r3).yyyy,uintBitsToFloat(uvec4(0x2f000000u,0x2f000000u,0x2f000000u,0x2f000000u)),uintBitsToFloat(uvec4(0x3fc00000u,0x3fc00000u,0x3fc00000u,0x3fc00000u)));r1.y=nativeValue55.y;
vec4 nativeValue56=(uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)))+((C_cb10[0]).xxxx);r0.w=nativeValue56.w;
vec4 nativeValue57=intBitsToFloat(sourceFtoi((r0).wwww));r0.w=nativeValue57.w;
vec4 nativeValue58=fma((r3).xxxx,uintBitsToFloat(uvec4(0xae19999au,0x2f00343bu,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x3e800000u,0x3e8ad1f2u,0x00000000u,0x00000000u)));r3.xy=nativeValue58.xy;
vec4 nativeValue59=((r6).xxxx)*((r6).xxxx);r3.w=nativeValue59.w;
vec4 nativeValue60=fma((r3).yyyy,(r3).wwww,(r6).yyyy);r3.y=nativeValue60.y;
vec4 nativeValue61=fma((r3).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3f000000u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0xbf000000u,0x00000000u,0x00000000u)));r6.yzw=nativeValue61.yzw;
vec4 nativeValue62=((r6).wwyy)*(-((C_cb9[int(floatBitsToInt(r0).w)+32]).zxyx));r7.xyzw=nativeValue62.xyzw;
vec4 nativeValue63=fma(-((r6).wyww),-((C_cb9[int(floatBitsToInt(r0).w)+32]).yzxy),(r7).xyzx);r8.xyz=nativeValue63.xyz;
vec4 nativeValue64=-((r7).wwww);r8.w=nativeValue64.w;
vec4 nativeValue65=((r6).yzwy)*((C_cb9[int(floatBitsToInt(r0).w)+32]).wwww);r7.xyz=nativeValue65.xyz;
vec4 nativeValue66=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r7.w=nativeValue66.w;
vec4 nativeValue67=((r7).xyzw)+((r8).xyzw);r7.xyzw=nativeValue67.xyzw;
vec4 nativeValue68=((r7).yyzx)*((C_cb9[int(floatBitsToInt(r0).w)+32]).zzxy);r6.yzw=nativeValue68.yzw;
vec4 nativeValue69=fma((C_cb9[int(floatBitsToInt(r0).w)+32]).yyzx,(r7).zzxy,-((r6).yyzw));r6.yzw=nativeValue69.yzw;
vec4 nativeValue70=fma((C_cb9[int(floatBitsToInt(r0).w)+32]).wwww,(r7).xxyz,(r6).yyzw);r6.yzw=nativeValue70.yzw;
vec4 nativeValue71=fma((r7).wwww,(C_cb9[int(floatBitsToInt(r0).w)+32]).xxyz,(r6).yyzw);r6.yzw=nativeValue71.yzw;
vec4 nativeValue72=((r6).yyzw)+((C_cb9[int(floatBitsToInt(r0).w)+0]).xxyz);r6.yzw=nativeValue72.yzw;
vec4 nativeValue73=fma((r3).zzzz,uintBitsToFloat(uvec4(0x2e97b41cu,0x3066969au,0x2e3def85u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0xbf985ec4u,0x3f50841fu,0x00000000u)));r7.xyz=nativeValue73.xyz;
vec4 nativeValue74=uintBitsToFloat(uvec4(greaterThanEqual((r3).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x4eb851ecu,0x4f162fcfu,0x4f800000u))))*0xffffffffu);r8.xyzw=nativeValue74.xyzw;
vec4 nativeValue75=uintBitsToFloat((floatBitsToUint((r8).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r8.xyzw=nativeValue75.xyzw;
vec4 nativeValue76=((r8).yyzw)+((r8).xxyz);r3.yzw=nativeValue76.yzw;
vec4 nativeValue77=((r3).yyzw)+(uintBitsToFloat(uvec4(0x00000000u,0x358637bdu,0x358637bdu,0x358637bdu)));r3.yzw=nativeValue77.yzw;
vec4 nativeValue78=((r3).yyzw)*(uintBitsToFloat(uvec4(0x00000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r3.yzw=nativeValue78.yzw;
vec4 nativeValue79=fract((r3).yyzw);r3.yzw=nativeValue79.yzw;
vec4 nativeValue80=((r7).xxyz)*((r3).yyzw);r3.yzw=nativeValue80.yzw;
vec4 nativeValue81=((r3).yyzy)+((r3).yyzy);r3.yz=nativeValue81.yz;
vec4 nativeValue82=((r3).zzzz)+((r3).yyyy);r3.y=nativeValue82.y;
vec4 nativeValue83=sourceSat(fma((r3).wwww,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r3).yyyy));r3.y=nativeValue83.y;
vec4 nativeValue84=fma((r3).yyyy,uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0xbf000000u,0xbf000000u)),uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)));r7.z=nativeValue84.z;
vec4 nativeValue85=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue85.z;
vec4 nativeValue86=vec4(floatBitsToUint((r0).zzzz));r0.z=nativeValue86.z;
vec4 nativeValue87=((r0).zzzz)*(uintBitsToFloat(uvec4(0x30c90fdbu,0x30c90fdbu,0x30c90fdbu,0x30c90fdbu)));r0.z=nativeValue87.z;
vec4 nativeAngle88=(r0).zzzz;
vec4 nativeValue88=sin(nativeAngle88);r8.x=nativeValue88.x;
vec4 nativeValue89=cos(nativeAngle88);r9.x=nativeValue89.x;
vec4 nativeValue90=((r3).xxxx)*((r8).xxxx);r5.y=nativeValue90.y;
vec4 nativeValue91=((r3).xxxx)*((r9).xxxx);r5.z=nativeValue91.z;
vec4 nativeValue92=vec4(dot(((r5).yzyy).xy,((r5).yzyy).xy));r0.z=nativeValue92.z;
vec4 nativeValue93=inversesqrt((r0).zzzz);r0.z=nativeValue93.z;
vec4 nativeValue94=((r0).zzzz)*((r5).xyzx);r3.xyz=nativeValue94.xyz;
vec4 nativeValue95=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r5.w=nativeValue95.w;
vec4 nativeValue96=((r5).wxxw)*((r3).xyzx);r3.xyz=nativeValue96.xyz;
vec4 nativeValue97=((C_cb9[int(floatBitsToInt(r0).y)+0]).zxyz)*((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy);r8.xyz=nativeValue97.xyz;
vec4 nativeValue98=fma((C_cb9[int(floatBitsToInt(r0).y)+0]).yzxy,(C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz,-((r8).xyzx));r8.xyz=nativeValue98.xyz;
vec4 nativeValue99=vec4(dot(((C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx).xyz,((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx).xyz));r0.z=nativeValue99.z;
vec4 nativeValue100=-((r0).zzzz);r8.w=nativeValue100.w;
vec4 nativeValue101=(C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx;r9.xyz=nativeValue101.xyz;
vec4 nativeValue102=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r9.w=nativeValue102.w;
vec4 nativeValue103=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r9).xyzw,(r8).xyzw);r8.xyzw=nativeValue103.xyzw;
vec4 nativeValue104=((r8).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz));r9.xyz=nativeValue104.xyz;
vec4 nativeValue105=fma(-((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy),(r8).zxyz,-((r9).xyzx));r9.xyz=nativeValue105.xyz;
vec4 nativeValue106=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r8).xyzx,(r9).xyzx);r8.xyz=nativeValue106.xyz;
vec4 nativeValue107=fma((r8).wwww,-((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx),(r8).xyzx);r8.xyz=nativeValue107.xyz;
vec4 nativeValue108=((C_cb9[int(floatBitsToInt(r0).w)+32]).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz));r9.xyz=nativeValue108.xyz;
vec4 nativeValue109=fma(-((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy),(C_cb9[int(floatBitsToInt(r0).w)+32]).zxyz,-((r9).xyzx));r9.xyz=nativeValue109.xyz;
vec4 nativeValue110=vec4(dot((-((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx)).xyz,((C_cb9[int(floatBitsToInt(r0).w)+32]).xyzx).xyz));r0.z=nativeValue110.z;
vec4 nativeValue111=-((r0).zzzz);r10.w=nativeValue111.w;
vec4 nativeValue112=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(C_cb9[int(floatBitsToInt(r0).w)+32]).xyzx,(r9).xyzx);r10.xyz=nativeValue112.xyz;
vec4 nativeValue113=(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x3f800000u)))*((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzw);r9.xyzw=nativeValue113.xyzw;
vec4 nativeValue114=fma((C_cb9[int(floatBitsToInt(r0).w)+32]).wwww,(r9).xyzw,(r10).xyzw);r9.xyzw=nativeValue114.xyzw;
vec4 nativeValue115=((r6).wyzw)*((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy);r10.xyz=nativeValue115.xyz;
vec4 nativeValue116=fma((r6).zwyz,(C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz,-((r10).xyzx));r10.xyz=nativeValue116.xyz;
vec4 nativeValue117=vec4(dot(((r6).yzwy).xyz,((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx).xyz));r0.z=nativeValue117.z;
vec4 nativeValue118=-((r0).zzzz);r10.w=nativeValue118.w;
vec4 nativeValue119=((r6).yzwy)*((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww);r11.xyz=nativeValue119.xyz;
vec4 nativeValue120=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r11.w=nativeValue120.w;
vec4 nativeValue121=((r10).xyzw)+((r11).xyzw);r10.xyzw=nativeValue121.xyzw;
vec4 nativeValue122=((r10).yyzx)*(-((C_cb9[int(floatBitsToInt(r0).y)+32]).zzxy));r6.yzw=nativeValue122.yzw;
vec4 nativeValue123=fma(-((C_cb9[int(floatBitsToInt(r0).y)+32]).yyzx),(r10).zzxy,-((r6).yyzw));r6.yzw=nativeValue123.yzw;
vec4 nativeValue124=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r10).xxyz,(r6).yyzw);r6.yzw=nativeValue124.yzw;
vec4 nativeValue125=fma((r10).wwww,-((C_cb9[int(floatBitsToInt(r0).y)+32]).xxyz),(r6).yyzw);r0.yzw=nativeValue125.yzw;
vec4 nativeValue126=((r0).yyzw)+(-((r8).xxyz));r0.yzw=nativeValue126.yzw;
vec4 nativeValue127=((r5).zzwy)*(-((r9).yyzx));r6.yzw=nativeValue127.yzw;
vec4 nativeValue128=fma((r5).yzwy,-((r9).zxyz),-((r6).yzwy));r8.xyz=nativeValue128.xyz;
vec4 nativeValue129=vec4(dot(((r5).yzyy).xy,(-((r9).yzyy)).xy));r3.w=nativeValue129.w;
vec4 nativeValue130=-((r3).wwww);r8.w=nativeValue130.w;
vec4 nativeValue131=fma((r9).wwww,(r5).wyzw,(r8).xyzw);r5.xyzw=nativeValue131.xyzw;
vec4 nativeValue132=((r5).yyzx)*((r9).zzxy);r6.yzw=nativeValue132.yzw;
vec4 nativeValue133=fma((r9).yyzx,(r5).zzxy,-((r6).yyzw));r6.yzw=nativeValue133.yzw;
vec4 nativeValue134=fma((r9).wwww,(r5).xyzx,(r6).yzwy);r5.xyz=nativeValue134.xyz;
vec4 nativeValue135=fma((r5).wwww,(r9).xyzx,(r5).xyzx);r5.xyz=nativeValue135.xyz;
vec4 nativeValue136=((r0).yzwy)+((r5).xyzx);r5.xyz=nativeValue136.xyz;
vec4 nativeValue137=((r3).zzxy)*(-((r9).yyzx));r0.yzw=nativeValue137.yzw;
vec4 nativeValue138=fma((r3).yzxy,-((r9).zxyz),-((r0).yzwy));r8.xyz=nativeValue138.xyz;
vec4 nativeValue139=vec4(dot(((r3).yzyy).xy,(-((r9).yzyy)).xy));r0.y=nativeValue139.y;
vec4 nativeValue140=-((r0).yyyy);r8.w=nativeValue140.w;
vec4 nativeValue141=((r3).xyzx)*((r9).wwww);r3.xyz=nativeValue141.xyz;
vec4 nativeValue142=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r3.w=nativeValue142.w;
vec4 nativeValue143=((r3).xyzw)+((r8).xyzw);r3.xyzw=nativeValue143.xyzw;
vec4 nativeValue144=((r3).yyzx)*((r9).zzxy);r0.yzw=nativeValue144.yzw;
vec4 nativeValue145=fma((r9).yyzx,(r3).zzxy,-((r0).yyzw));r0.yzw=nativeValue145.yzw;
vec4 nativeValue146=fma((r9).wwww,(r3).xxyz,(r0).yyzw);r0.yzw=nativeValue146.yzw;
vec4 nativeValue147=fma((r3).wwww,(r9).xyzx,(r0).yzwy);r3.xyz=nativeValue147.xyz;
vec4 nativeValue148=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000006u,0x00000006u,0x00000006u,0x00000006u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).xxxx));r0.x=nativeValue148.x;
vec4 nativeValue149=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r3.w=nativeValue149.w;
uint nativeUavAddress150=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress150<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress150]=(r3).xyzw;
vec4 nativeValue151=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r3.xyzw=nativeValue151.xyzw;
vec4 nativeValue152=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r5.w=nativeValue152.w;
uint nativeUavAddress153=(floatBitsToUint((r3).xxxx)).x;
if(nativeUavAddress153<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress153]=(r5).xyzw;
vec4 nativeValue154=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r7.xyw=nativeValue154.xyw;
uint nativeUavAddress155=(floatBitsToUint((r3).yyyy)).x;
if(nativeUavAddress155<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress155]=(r7).xyzw;
uint nativeUavAddress156=(floatBitsToUint((r3).zzzz)).x;
if(nativeUavAddress156<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress156]=(r1).xyzw;
vec4 nativeValue157=(r6).xxxx;r2.z=nativeValue157.z;
uint nativeUavAddress158=(floatBitsToUint((r3).wwww)).x;
if(nativeUavAddress158<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress158]=(r2).xyzw;
vec4 nativeValue159=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000005u,0x00000005u,0x00000005u,0x00000005u)))));r0.y=nativeValue159.y;
uint nativeUavAddress160=(floatBitsToUint((r0).yyyy)).x;
if(nativeUavAddress160<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress160]=(r4).xyzw;
}
return;
}

void main(){d2SourceCompute();}
