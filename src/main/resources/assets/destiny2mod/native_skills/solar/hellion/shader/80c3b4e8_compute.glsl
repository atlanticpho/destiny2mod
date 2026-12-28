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
vec4 nativeValue24=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue24.z;
vec4 nativeValue25=vec4(floatBitsToUint((r0).zzzz));r2.x=nativeValue25.x;
vec4 nativeValue26=((r2).xxxx)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r2.y=nativeValue26.y;
vec4 nativeValue27=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue27.z;
vec4 nativeValue28=vec4(floatBitsToUint((r0).zzzz));r3.x=nativeValue28.x;
vec4 nativeValue29=((r3).xxxx)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r2.z=nativeValue29.z;
vec4 nativeValue30=((r0).wwww)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r2.x=nativeValue30.x;
vec4 nativeValue31=fma((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x2f000000u,0x30000000u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0x3f000000u,0x40000000u,0x00000000u)));r1.yz=nativeValue31.yz;
vec4 nativeValue32=(uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)))+((C_cb10[0]).xxxx);r3.x=nativeValue32.x;
vec4 nativeValue33=intBitsToFloat(sourceFtoi((r3).xxxx));r3.x=nativeValue33.x;
vec4 nativeValue34=fma((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x2f5b6db9u,0x2fe00000u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0xbf400000u,0x00000000u)));r3.yz=nativeValue34.yz;
vec4 nativeValue35=uintBitsToFloat(uvec4(greaterThanEqual((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x4f570a3du,0x4f800000u,0x00000000u))))*0xffffffffu);r4.xyz=nativeValue35.xyz;
vec4 nativeValue36=uintBitsToFloat((floatBitsToUint((r4).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r4.xyz=nativeValue36.xyz;
vec4 nativeValue37=((r4).yzyy)+((r4).xyxx);r4.xy=nativeValue37.xy;
vec4 nativeValue38=((r4).xyxx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x00000000u,0x00000000u)));r4.xy=nativeValue38.xy;
vec4 nativeValue39=((r4).xyxx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x00000000u,0x00000000u)));r4.xy=nativeValue39.xy;
vec4 nativeValue40=fract((r4).xyxx);r4.xy=nativeValue40.xy;
vec4 nativeValue41=((r3).yyzy)*((r4).xxyx);r3.yz=nativeValue41.yz;
vec4 nativeValue42=((r3).yyzy)*(uintBitsToFloat(uvec4(0x00000000u,0x40000000u,0x40000000u,0x00000000u)));r3.yz=nativeValue42.yz;
vec4 nativeValue43=((r3).zzzz)+((r3).yyyy);r0.w=nativeValue43.w;
vec4 nativeValue44=sourceSat(((r0).wwww)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu))));r0.w=nativeValue44.w;
vec4 nativeValue45=fma((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x3f400000u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0xbe800000u,0x00000000u,0x00000000u)));r3.yzw=nativeValue45.yzw;
vec4 nativeValue46=((r3).wwyy)*(-((C_cb9[int(floatBitsToInt(r3).x)+32]).zxyx));r4.xyzw=nativeValue46.xyzw;
vec4 nativeValue47=fma(-((r3).wyww),-((C_cb9[int(floatBitsToInt(r3).x)+32]).yzxy),(r4).xyzx);r5.xyz=nativeValue47.xyz;
vec4 nativeValue48=-((r4).wwww);r5.w=nativeValue48.w;
vec4 nativeValue49=((r3).yzwy)*((C_cb9[int(floatBitsToInt(r3).x)+32]).wwww);r4.xyz=nativeValue49.xyz;
vec4 nativeValue50=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r4.w=nativeValue50.w;
vec4 nativeValue51=((r4).xyzw)+((r5).xyzw);r4.xyzw=nativeValue51.xyzw;
vec4 nativeValue52=((r4).yyzx)*((C_cb9[int(floatBitsToInt(r3).x)+32]).zzxy);r3.yzw=nativeValue52.yzw;
vec4 nativeValue53=fma((C_cb9[int(floatBitsToInt(r3).x)+32]).yyzx,(r4).zzxy,-((r3).yyzw));r3.yzw=nativeValue53.yzw;
vec4 nativeValue54=fma((C_cb9[int(floatBitsToInt(r3).x)+32]).wwww,(r4).xxyz,(r3).yyzw);r3.yzw=nativeValue54.yzw;
vec4 nativeValue55=fma((r4).wwww,(C_cb9[int(floatBitsToInt(r3).x)+32]).xxyz,(r3).yyzw);r3.yzw=nativeValue55.yzw;
vec4 nativeValue56=((r3).yyzw)+((C_cb9[int(floatBitsToInt(r3).x)+0]).xxyz);r3.yzw=nativeValue56.yzw;
vec4 nativeValue57=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue57.z;
vec4 nativeValue58=vec4(floatBitsToUint((r0).zzzz));r0.z=nativeValue58.z;
vec4 nativeValue59=((r0).zzzz)*(uintBitsToFloat(uvec4(0x30c90fdbu,0x30c90fdbu,0x30c90fdbu,0x30c90fdbu)));r0.z=nativeValue59.z;
vec4 nativeAngle60=(r0).zzzz;
vec4 nativeValue60=sin(nativeAngle60);r4.x=nativeValue60.x;
vec4 nativeValue61=cos(nativeAngle60);r5.x=nativeValue61.x;
vec4 nativeValue62=((r1).yyyy)*((r4).xxxx);r4.y=nativeValue62.y;
vec4 nativeValue63=((r1).yyyy)*((r5).xxxx);r4.z=nativeValue63.z;
vec4 nativeValue64=vec4(dot(((r4).yzyy).xy,((r4).yzyy).xy));r0.z=nativeValue64.z;
vec4 nativeValue65=sqrt((r0).zzzz);r0.z=nativeValue65.z;
vec4 nativeValue66=sourceMax((r0).zzzz,uintBitsToFloat(uvec4(0x38d1b717u,0x38d1b717u,0x38d1b717u,0x38d1b717u)));r0.z=nativeValue66.z;
vec4 nativeValue67=((r4).yyzy)/((r0).zzzz);r5.yz=nativeValue67.yz;
vec4 nativeValue68=uintBitsToFloat(uvec4(0x41200000u,0x41200000u,0x41200000u,0x41200000u));r5.x=nativeValue68.x;
vec4 nativeValue69=((r5).xyzx)*(uintBitsToFloat(uvec4(0x34af7259u,0x41200000u,0x41200000u,0x00000000u)));r5.xyz=nativeValue69.xyz;
vec4 nativeValue70=((C_cb9[int(floatBitsToInt(r0).y)+0]).zxyz)*((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy);r6.xyz=nativeValue70.xyz;
vec4 nativeValue71=fma((C_cb9[int(floatBitsToInt(r0).y)+0]).yzxy,(C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz,-((r6).xyzx));r6.xyz=nativeValue71.xyz;
vec4 nativeValue72=vec4(dot(((C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx).xyz,((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx).xyz));r0.z=nativeValue72.z;
vec4 nativeValue73=-((r0).zzzz);r6.w=nativeValue73.w;
vec4 nativeValue74=(C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx;r7.xyz=nativeValue74.xyz;
vec4 nativeValue75=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r7.w=nativeValue75.w;
vec4 nativeValue76=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r7).xyzw,(r6).xyzw);r6.xyzw=nativeValue76.xyzw;
vec4 nativeValue77=((r6).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz));r7.xyz=nativeValue77.xyz;
vec4 nativeValue78=fma(-((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy),(r6).zxyz,-((r7).xyzx));r7.xyz=nativeValue78.xyz;
vec4 nativeValue79=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r6).xyzx,(r7).xyzx);r6.xyz=nativeValue79.xyz;
vec4 nativeValue80=fma((r6).wwww,-((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx),(r6).xyzx);r6.xyz=nativeValue80.xyz;
vec4 nativeValue81=((C_cb9[int(floatBitsToInt(r3).x)+32]).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz));r7.xyz=nativeValue81.xyz;
vec4 nativeValue82=fma(-((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy),(C_cb9[int(floatBitsToInt(r3).x)+32]).zxyz,-((r7).xyzx));r7.xyz=nativeValue82.xyz;
vec4 nativeValue83=vec4(dot((-((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx)).xyz,((C_cb9[int(floatBitsToInt(r3).x)+32]).xyzx).xyz));r0.z=nativeValue83.z;
vec4 nativeValue84=-((r0).zzzz);r8.w=nativeValue84.w;
vec4 nativeValue85=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(C_cb9[int(floatBitsToInt(r3).x)+32]).xyzx,(r7).xyzx);r8.xyz=nativeValue85.xyz;
vec4 nativeValue86=(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x3f800000u)))*((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzw);r7.xyzw=nativeValue86.xyzw;
vec4 nativeValue87=fma((C_cb9[int(floatBitsToInt(r3).x)+32]).wwww,(r7).xyzw,(r8).xyzw);r7.xyzw=nativeValue87.xyzw;
vec4 nativeValue88=((r3).wyzw)*((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy);r8.xyz=nativeValue88.xyz;
vec4 nativeValue89=fma((r3).zwyz,(C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz,-((r8).xyzx));r8.xyz=nativeValue89.xyz;
vec4 nativeValue90=vec4(dot(((r3).yzwy).xyz,((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx).xyz));r0.z=nativeValue90.z;
vec4 nativeValue91=-((r0).zzzz);r8.w=nativeValue91.w;
vec4 nativeValue92=((r3).yzwy)*((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww);r3.xyz=nativeValue92.xyz;
vec4 nativeValue93=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r3.w=nativeValue93.w;
vec4 nativeValue94=((r3).xyzw)+((r8).xyzw);r3.xyzw=nativeValue94.xyzw;
vec4 nativeValue95=((r3).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz));r8.xyz=nativeValue95.xyz;
vec4 nativeValue96=fma(-((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy),(r3).zxyz,-((r8).xyzx));r8.xyz=nativeValue96.xyz;
vec4 nativeValue97=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r3).xyzx,(r8).xyzx);r3.xyz=nativeValue97.xyz;
vec4 nativeValue98=fma((r3).wwww,-((C_cb9[int(floatBitsToInt(r0).y)+32]).xxyz),(r3).xxyz);r0.yzw=nativeValue98.yzw;
vec4 nativeValue99=((r0).yyzw)+(-((r6).xxyz));r0.yzw=nativeValue99.yzw;
vec4 nativeValue100=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r4.xw=nativeValue100.xw;
vec4 nativeValue101=((r4).zwyz)*(-((r7).yzxy));r3.xyz=nativeValue101.xyz;
vec4 nativeValue102=fma((r4).yzwy,-((r7).zxyz),-((r3).xyzx));r3.xyz=nativeValue102.xyz;
vec4 nativeValue103=vec4(dot(((r4).yzyy).xy,(-((r7).yzyy)).xy));r1.y=nativeValue103.y;
vec4 nativeValue104=-((r1).yyyy);r3.w=nativeValue104.w;
vec4 nativeValue105=fma((r7).wwww,(r4).xyzw,(r3).xyzw);r3.xyzw=nativeValue105.xyzw;
vec4 nativeValue106=((r3).yzxy)*((r7).zxyz);r4.xyz=nativeValue106.xyz;
vec4 nativeValue107=fma((r7).yzxy,(r3).zxyz,-((r4).xyzx));r4.xyz=nativeValue107.xyz;
vec4 nativeValue108=fma((r7).wwww,(r3).xyzx,(r4).xyzx);r3.xyz=nativeValue108.xyz;
vec4 nativeValue109=fma((r3).wwww,(r7).xyzx,(r3).xyzx);r3.xyz=nativeValue109.xyz;
vec4 nativeValue110=((r0).yzwy)+((r3).xyzx);r3.xyz=nativeValue110.xyz;
vec4 nativeValue111=((r5).zzxy)*(-((r7).yyzx));r0.yzw=nativeValue111.yzw;
vec4 nativeValue112=fma((r5).yzxy,-((r7).zxyz),-((r0).yzwy));r4.xyz=nativeValue112.xyz;
vec4 nativeValue113=vec4(dot(((r5).xyzx).xyz,(-((r7).xyzx)).xyz));r0.y=nativeValue113.y;
vec4 nativeValue114=-((r0).yyyy);r4.w=nativeValue114.w;
vec4 nativeValue115=uintBitsToFloat(uvec4(0x365b4eefu,0x00000000u,0x00000000u,0x00000000u));r5.xw=nativeValue115.xw;
vec4 nativeValue116=fma((r7).wwww,(r5).xyzw,(r4).xyzw);r4.xyzw=nativeValue116.xyzw;
vec4 nativeValue117=((r4).yyzx)*((r7).zzxy);r0.yzw=nativeValue117.yzw;
vec4 nativeValue118=fma((r7).yyzx,(r4).zzxy,-((r0).yyzw));r0.yzw=nativeValue118.yzw;
vec4 nativeValue119=fma((r7).wwww,(r4).xxyz,(r0).yyzw);r0.yzw=nativeValue119.yzw;
vec4 nativeValue120=fma((r4).wwww,(r7).xyzx,(r0).yzwy);r4.xyz=nativeValue120.xyz;
vec4 nativeValue121=uintBitsToFloat((floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx))<<(floatBitsToUint(uintBitsToFloat(uvec4(0x00000002u,0x00000002u,0x00000002u,0x00000002u)))&uvec4(31u)));r0.y=nativeValue121.y;
vec4 nativeValue122=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint((r0).xxxx)));r0.x=nativeValue122.x;
vec4 nativeValue123=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r4.w=nativeValue123.w;
uint nativeUavAddress124=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress124<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress124]=(r4).xyzw;
vec4 nativeValue125=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000001u,0x00000002u,0x00000003u)))));r0.yzw=nativeValue125.yzw;
vec4 nativeValue126=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r3.w=nativeValue126.w;
uint nativeUavAddress127=(floatBitsToUint((r0).yyyy)).x;
if(nativeUavAddress127<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress127]=(r3).xyzw;
vec4 nativeValue128=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.w=nativeValue128.w;
uint nativeUavAddress129=(floatBitsToUint((r0).zzzz)).x;
if(nativeUavAddress129<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress129]=(r1).wwxz;
vec4 nativeValue130=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.w=nativeValue130.w;
uint nativeUavAddress131=(floatBitsToUint((r0).wwww)).x;
if(nativeUavAddress131<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress131]=(r2).xyzw;
}
return;
}

void main(){d2SourceCompute();}
