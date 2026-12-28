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
vec4 nativeValue5=intBitsToFloat(sourceFtoi((r0).yyyy));r0.y=nativeValue5.y;
vec4 nativeValue6=intBitsToFloat(sourceFtoi((C_cb0[23]).xxxx));r0.z=nativeValue6.z;
vec4 nativeValue7=uintBitsToFloat((floatBitsToUint((r0).zzzz))+(floatBitsToUint((r0).yyyy)));r0.y=nativeValue7.y;
vec4 nativeValue8=(uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)))+((C_cb10[0]).xxxx);r0.z=nativeValue8.z;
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
vec4 nativeValue28=((r2).xxxx)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r1.w=nativeValue28.w;
vec4 nativeValue29=uintBitsToFloat(floatBitsToUint((r0).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.w=nativeValue29.w;
vec4 nativeValue30=vec4(floatBitsToUint((r0).wwww));r2.x=nativeValue30.x;
vec4 nativeValue31=((r2).xxxx)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r2.x=nativeValue31.x;
vec4 nativeValue32=uintBitsToFloat(floatBitsToUint((r0).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.w=nativeValue32.w;
vec4 nativeValue33=vec4(floatBitsToUint((r0).wwww));r3.x=nativeValue33.x;
vec4 nativeValue34=((r3).xxxx)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r2.y=nativeValue34.y;
vec4 nativeValue35=uintBitsToFloat(floatBitsToUint((r0).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.w=nativeValue35.w;
vec4 nativeValue36=vec4(floatBitsToUint((r0).wwww));r3.x=nativeValue36.x;
vec4 nativeValue37=((r3).xxxx)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r2.z=nativeValue37.z;
vec4 nativeValue38=uintBitsToFloat(floatBitsToUint((r0).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.w=nativeValue38.w;
vec4 nativeValue39=vec4(floatBitsToUint((r0).wwww));r3.x=nativeValue39.x;
vec4 nativeValue40=((r3).xxxx)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r2.w=nativeValue40.w;
vec4 nativeValue41=fma((r3).xxxx,uintBitsToFloat(uvec4(0x31200000u,0x31200000u,0x31200000u,0x31200000u)),uintBitsToFloat(uvec4(0x40c00000u,0x40c00000u,0x40c00000u,0x40c00000u)));r3.x=nativeValue41.x;
vec4 nativeValue42=sourceSat((C_cb0[3]).zzzz);r3.y=nativeValue42.y;
vec4 nativeValue43=fma((r3).yyyy,uintBitsToFloat(uvec4(0x3f34e821u,0x400e8ba4u,0xbfe822b4u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0xbf11fa66u,0x4011d3e9u,0x00000000u)));r4.xyz=nativeValue43.xyz;
vec4 nativeValue44=uintBitsToFloat(uvec4(greaterThanEqual((r3).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3ec00000u,0x3f347ae1u,0x3f800000u))))*0xffffffffu);r5.xyzw=nativeValue44.xyzw;
vec4 nativeValue45=uintBitsToFloat((floatBitsToUint((r5).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r5.xyzw=nativeValue45.xyzw;
vec4 nativeValue46=((r5).yyzw)+((r5).xxyz);r3.yzw=nativeValue46.yzw;
vec4 nativeValue47=((r3).yyzw)+(uintBitsToFloat(uvec4(0x00000000u,0x358637bdu,0x358637bdu,0x358637bdu)));r3.yzw=nativeValue47.yzw;
vec4 nativeValue48=((r3).yyzw)*(uintBitsToFloat(uvec4(0x00000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r3.yzw=nativeValue48.yzw;
vec4 nativeValue49=fract((r3).yyzw);r3.yzw=nativeValue49.yzw;
vec4 nativeValue50=((r4).xxyz)*((r3).yyzw);r3.yzw=nativeValue50.yzw;
vec4 nativeValue51=((r3).yyzy)*(uintBitsToFloat(uvec4(0x00000000u,0x40000000u,0x40000000u,0x00000000u)));r3.yz=nativeValue51.yz;
vec4 nativeValue52=((r3).zzzz)+((r3).yyyy);r3.y=nativeValue52.y;
vec4 nativeValue53=fma((r3).wwww,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r3).yyyy);r3.y=nativeValue53.y;
vec4 nativeValue54=sourceSat(fma((r5).wwww,uintBitsToFloat(uvec4(0x3eee147bu,0x3eee147bu,0x3eee147bu,0x3eee147bu)),(r3).yyyy));r3.y=nativeValue54.y;
vec4 nativeValue55=(-((r3).xxxx))+(uintBitsToFloat(uvec4(0x42700000u,0x42700000u,0x42700000u,0x42700000u)));r3.z=nativeValue55.z;
vec4 nativeValue56=fma((r3).yyyy,(r3).zzzz,(r3).xxxx);r3.x=nativeValue56.x;
vec4 nativeValue57=((r3).xxxx)*(uintBitsToFloat(uvec4(0x3c8ef998u,0x3c8ef998u,0x3c8ef998u,0x3c8ef998u)));r3.x=nativeValue57.x;
vec4 nativeValue58=uintBitsToFloat(floatBitsToUint((r0).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.w=nativeValue58.w;
vec4 nativeValue59=vec4(floatBitsToUint((r0).wwww));r0.w=nativeValue59.w;
vec4 nativeValue60=((r0).wwww)*(uintBitsToFloat(uvec4(0x30c90fdbu,0x30c90fdbu,0x30c90fdbu,0x30c90fdbu)));r0.w=nativeValue60.w;
vec4 nativeAngle61=(r0).wwww;
vec4 nativeValue61=sin(nativeAngle61);r4.x=nativeValue61.x;
vec4 nativeValue62=cos(nativeAngle61);r5.x=nativeValue62.x;
vec4 nativeValue63=((r4).xxxx)*((C_cb0[4]).xxxx);r4.y=nativeValue63.y;
vec4 nativeValue64=((r5).xxxx)*((C_cb0[4]).xxxx);r4.z=nativeValue64.z;
vec4 nativeAngle65=(r3).xxxx;
vec4 nativeValue65=sin(nativeAngle65);r3.x=nativeValue65.x;
vec4 nativeValue66=cos(nativeAngle65);r5.x=nativeValue66.x;
vec4 nativeValue67=vec4(dot(((r4).yzyy).xy,((r4).yzyy).xy));r0.w=nativeValue67.w;
vec4 nativeValue68=sqrt((r0).wwww);r0.w=nativeValue68.w;
vec4 nativeValue69=sourceMax((r0).wwww,uintBitsToFloat(uvec4(0x38d1b717u,0x38d1b717u,0x38d1b717u,0x38d1b717u)));r0.w=nativeValue69.w;
vec4 nativeValue70=((r4).yyzy)/((r0).wwww);r3.yz=nativeValue70.yz;
vec4 nativeValue71=((r3).xxxx)*((r3).yyzy);r5.yz=nativeValue71.yz;
vec4 nativeValue72=((r5).xyzx)*(uintBitsToFloat(uvec4(0x3c23d70au,0x3c23d70au,0x3c23d70au,0x00000000u)));r3.xyz=nativeValue72.xyz;
vec4 nativeValue73=((C_cb9[int(floatBitsToInt(r0).z)+0]).zxyz)*((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy);r5.xyz=nativeValue73.xyz;
vec4 nativeValue74=fma((C_cb9[int(floatBitsToInt(r0).z)+0]).yzxy,(C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz,-((r5).xyzx));r5.xyz=nativeValue74.xyz;
vec4 nativeValue75=vec4(dot(((C_cb9[int(floatBitsToInt(r0).z)+0]).xyzx).xyz,((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx).xyz));r0.w=nativeValue75.w;
vec4 nativeValue76=-((r0).wwww);r5.w=nativeValue76.w;
vec4 nativeValue77=(C_cb9[int(floatBitsToInt(r0).z)+0]).xyzx;r6.xyz=nativeValue77.xyz;
vec4 nativeValue78=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r6.w=nativeValue78.w;
vec4 nativeValue79=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r6).xyzw,(r5).xyzw);r5.xyzw=nativeValue79.xyzw;
vec4 nativeValue80=((r5).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz));r6.xyz=nativeValue80.xyz;
vec4 nativeValue81=fma(-((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy),(r5).zxyz,-((r6).xyzx));r6.xyz=nativeValue81.xyz;
vec4 nativeValue82=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r5).xyzx,(r6).xyzx);r5.xyz=nativeValue82.xyz;
vec4 nativeValue83=fma((r5).wwww,-((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx),(r5).xyzx);r5.xyz=nativeValue83.xyz;
vec4 nativeValue84=((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz));r6.xyz=nativeValue84.xyz;
vec4 nativeValue85=fma(-((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy),(C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz,-((r6).xyzx));r6.xyz=nativeValue85.xyz;
vec4 nativeValue86=vec4(dot((-((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx)).xyz,((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx).xyz));r0.w=nativeValue86.w;
vec4 nativeValue87=-((r0).wwww);r7.w=nativeValue87.w;
vec4 nativeValue88=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx,(r6).xyzx);r7.xyz=nativeValue88.xyz;
vec4 nativeValue89=(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x3f800000u)))*((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzw);r6.xyzw=nativeValue89.xyzw;
vec4 nativeValue90=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r6).xyzw,(r7).xyzw);r6.xyzw=nativeValue90.xyzw;
vec4 nativeValue91=((C_cb9[int(floatBitsToInt(r0).y)+0]).zxyz)*((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy);r7.xyz=nativeValue91.xyz;
vec4 nativeValue92=fma((C_cb9[int(floatBitsToInt(r0).y)+0]).yzxy,(C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz,-((r7).xyzx));r7.xyz=nativeValue92.xyz;
vec4 nativeValue93=vec4(dot(((C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx).xyz,((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx).xyz));r0.w=nativeValue93.w;
vec4 nativeValue94=-((r0).wwww);r7.w=nativeValue94.w;
vec4 nativeValue95=(C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx;r8.xyz=nativeValue95.xyz;
vec4 nativeValue96=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r8.w=nativeValue96.w;
vec4 nativeValue97=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r8).xyzw,(r7).xyzw);r7.xyzw=nativeValue97.xyzw;
vec4 nativeValue98=((r7).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz));r8.xyz=nativeValue98.xyz;
vec4 nativeValue99=fma(-((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy),(r7).zxyz,-((r8).xyzx));r8.xyz=nativeValue99.xyz;
vec4 nativeValue100=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r7).xyzx,(r8).xyzx);r7.xyz=nativeValue100.xyz;
vec4 nativeValue101=fma((r7).wwww,-((C_cb9[int(floatBitsToInt(r0).z)+32]).xxyz),(r7).xxyz);r0.yzw=nativeValue101.yzw;
vec4 nativeValue102=((r0).yyzw)+(-((r5).xxyz));r0.yzw=nativeValue102.yzw;
vec4 nativeValue103=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r4.xw=nativeValue103.xw;
vec4 nativeValue104=((r4).zwyz)*(-((r6).yzxy));r5.xyz=nativeValue104.xyz;
vec4 nativeValue105=fma((r4).yzwy,-((r6).zxyz),-((r5).xyzx));r5.xyz=nativeValue105.xyz;
vec4 nativeValue106=vec4(dot(((r4).yzyy).xy,(-((r6).yzyy)).xy));r3.w=nativeValue106.w;
vec4 nativeValue107=-((r3).wwww);r5.w=nativeValue107.w;
vec4 nativeValue108=fma((r6).wwww,(r4).xyzw,(r5).xyzw);r4.xyzw=nativeValue108.xyzw;
vec4 nativeValue109=((r4).yzxy)*((r6).zxyz);r5.xyz=nativeValue109.xyz;
vec4 nativeValue110=fma((r6).yzxy,(r4).zxyz,-((r5).xyzx));r5.xyz=nativeValue110.xyz;
vec4 nativeValue111=fma((r6).wwww,(r4).xyzx,(r5).xyzx);r4.xyz=nativeValue111.xyz;
vec4 nativeValue112=fma((r4).wwww,(r6).xyzx,(r4).xyzx);r4.xyz=nativeValue112.xyz;
vec4 nativeValue113=((r0).yzwy)+((r4).xyzx);r4.xyz=nativeValue113.xyz;
vec4 nativeValue114=((r3).zzxy)*(-((r6).yyzx));r0.yzw=nativeValue114.yzw;
vec4 nativeValue115=fma((r3).yzxy,-((r6).zxyz),-((r0).yzwy));r5.xyz=nativeValue115.xyz;
vec4 nativeValue116=vec4(dot(((r3).xyzx).xyz,(-((r6).xyzx)).xyz));r0.y=nativeValue116.y;
vec4 nativeValue117=-((r0).yyyy);r5.w=nativeValue117.w;
vec4 nativeValue118=((r3).xyzx)*((r6).wwww);r3.xyz=nativeValue118.xyz;
vec4 nativeValue119=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r3.w=nativeValue119.w;
vec4 nativeValue120=((r3).xyzw)+((r5).xyzw);r3.xyzw=nativeValue120.xyzw;
vec4 nativeValue121=((r3).yyzx)*((r6).zzxy);r0.yzw=nativeValue121.yzw;
vec4 nativeValue122=fma((r6).yyzx,(r3).zzxy,-((r0).yyzw));r0.yzw=nativeValue122.yzw;
vec4 nativeValue123=fma((r6).wwww,(r3).xxyz,(r0).yyzw);r0.yzw=nativeValue123.yzw;
vec4 nativeValue124=fma((r3).wwww,(r6).xyzx,(r0).yzwy);r3.xyz=nativeValue124.xyz;
vec4 nativeValue125=uintBitsToFloat((floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx))<<(floatBitsToUint(uintBitsToFloat(uvec4(0x00000002u,0x00000002u,0x00000002u,0x00000002u)))&uvec4(31u)));r0.y=nativeValue125.y;
vec4 nativeValue126=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint((r0).xxxx)));r0.x=nativeValue126.x;
vec4 nativeValue127=(C_cb0[3]).zzzz;r3.w=nativeValue127.w;
uint nativeUavAddress128=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress128<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress128]=(r3).xyzw;
vec4 nativeValue129=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000001u,0x00000002u,0x00000003u)))));r0.yzw=nativeValue129.yzw;
vec4 nativeValue130=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r4.w=nativeValue130.w;
uint nativeUavAddress131=(floatBitsToUint((r0).yyyy)).x;
if(nativeUavAddress131<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress131]=(r4).xyzw;
vec4 nativeValue132=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.xy=nativeValue132.xy;
uint nativeUavAddress133=(floatBitsToUint((r0).zzzz)).x;
if(nativeUavAddress133<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress133]=(r1).xyzw;
uint nativeUavAddress134=(floatBitsToUint((r0).wwww)).x;
if(nativeUavAddress134<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress134]=(r2).xyzw;
}
return;
}

void main(){d2SourceCompute();}
