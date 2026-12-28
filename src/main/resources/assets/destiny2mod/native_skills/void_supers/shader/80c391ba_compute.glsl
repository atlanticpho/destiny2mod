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
vec4 r0,r1,r2,r3,r4,r5,r6,r7;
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
vec4 nativeValue27=((r0).wwww)*(uintBitsToFloat(uvec4(0x00000000u,0x2fdf3333u,0x00000000u,0x2f800000u)));r1.yw=nativeValue27.yw;
vec4 nativeValue28=fma((r0).wwww,uintBitsToFloat(uvec4(0x2e0630a9u,0x2e0630a9u,0x2e0630a9u,0x2e0630a9u)),uintBitsToFloat(uvec4(0xbf5ff291u,0xbf5ff291u,0xbf5ff291u,0xbf5ff291u)));r0.w=nativeValue28.w;
vec4 nativeValue29=((r1).wwww)*((r1).wwww);r2.x=nativeValue29.x;
vec4 nativeValue30=sourceSat(fma((r0).wwww,(r2).xxxx,(r1).yyyy));r0.w=nativeValue30.w;
vec4 nativeValue31=(-((r0).wwww))+(uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)));r0.w=nativeValue31.w;
vec4 nativeValue32=(uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)))+((C_cb10[0]).xxxx);r2.x=nativeValue32.x;
vec4 nativeValue33=intBitsToFloat(sourceFtoi((r2).xxxx));r2.x=nativeValue33.x;
vec4 nativeValue34=(uintBitsToFloat(uvec4(0x3f000000u,0x00000000u,0x00000000u,0x00000000u)))*((C_cb9[int(floatBitsToInt(r2).x)+32]).wwww);r3.xyzw=nativeValue34.xyzw;
vec4 nativeValue35=fma((C_cb9[int(floatBitsToInt(r2).x)+32]).zzyx,uintBitsToFloat(uvec4(0x80000000u,0x3f000000u,0xbf000000u,0x3f000000u)),(r3).xyzw);r3.xyzw=nativeValue35.xyzw;
vec4 nativeValue36=((r3).yyzx)*((C_cb9[int(floatBitsToInt(r2).x)+32]).zzxy);r2.yzw=nativeValue36.yzw;
vec4 nativeValue37=fma((C_cb9[int(floatBitsToInt(r2).x)+32]).yyzx,(r3).zzxy,-((r2).yyzw));r2.yzw=nativeValue37.yzw;
vec4 nativeValue38=fma((C_cb9[int(floatBitsToInt(r2).x)+32]).wwww,(r3).xxyz,(r2).yyzw);r2.yzw=nativeValue38.yzw;
vec4 nativeValue39=fma((r3).wwww,(C_cb9[int(floatBitsToInt(r2).x)+32]).xxyz,(r2).yyzw);r2.yzw=nativeValue39.yzw;
vec4 nativeValue40=((r2).yyzw)+((C_cb9[int(floatBitsToInt(r2).x)+0]).xxyz);r2.yzw=nativeValue40.yzw;
vec4 nativeValue41=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue41.z;
vec4 nativeValue42=vec4(floatBitsToUint((r0).zzzz));r3.x=nativeValue42.x;
vec4 nativeValue43=((r3).xxxx)*(uintBitsToFloat(uvec4(0x30c90fdbu,0x30c90fdbu,0x30c90fdbu,0x30c90fdbu)));r3.x=nativeValue43.x;
vec4 nativeAngle44=(r3).xxxx;
vec4 nativeValue44=sin(nativeAngle44);r3.x=nativeValue44.x;
vec4 nativeValue45=cos(nativeAngle44);r4.x=nativeValue45.x;
vec4 nativeValue46=((r0).wwww)*((r3).xxxx);r3.y=nativeValue46.y;
vec4 nativeValue47=((r0).wwww)*((r4).xxxx);r3.z=nativeValue47.z;
vec4 nativeValue48=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue48.z;
vec4 nativeValue49=vec4(floatBitsToUint((r0).zzzz));r0.w=nativeValue49.w;
vec4 nativeValue50=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue50.z;
vec4 nativeValue51=vec4(floatBitsToUint((r0).zzzz));r0.z=nativeValue51.z;
vec4 nativeValue52=((r0).zzzw)*(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x2eb2b8c7u,0x30c90fdbu)));r0.zw=nativeValue52.zw;
vec4 nativeAngle53=(r0).zzzz;
vec4 nativeValue53=sin(nativeAngle53);r4.x=nativeValue53.x;
vec4 nativeValue54=cos(nativeAngle53);r5.x=nativeValue54.x;
vec4 nativeAngle55=(r0).wwww;
vec4 nativeValue55=sin(nativeAngle55);r6.x=nativeValue55.x;
vec4 nativeValue56=cos(nativeAngle55);r7.x=nativeValue56.x;
vec4 nativeValue57=((r4).xxxx)*((r6).xxxx);r5.y=nativeValue57.y;
vec4 nativeValue58=((r4).xxxx)*((r7).xxxx);r5.z=nativeValue58.z;
vec4 nativeValue59=((r5).xyzx)+((r5).xyzx);r4.xyz=nativeValue59.xyz;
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
vec4 nativeValue71=((C_cb9[int(floatBitsToInt(r2).x)+32]).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz));r6.xyz=nativeValue71.xyz;
vec4 nativeValue72=fma(-((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy),(C_cb9[int(floatBitsToInt(r2).x)+32]).zxyz,-((r6).xyzx));r6.xyz=nativeValue72.xyz;
vec4 nativeValue73=vec4(dot((-((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx)).xyz,((C_cb9[int(floatBitsToInt(r2).x)+32]).xyzx).xyz));r0.z=nativeValue73.z;
vec4 nativeValue74=-((r0).zzzz);r7.w=nativeValue74.w;
vec4 nativeValue75=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(C_cb9[int(floatBitsToInt(r2).x)+32]).xyzx,(r6).xyzx);r7.xyz=nativeValue75.xyz;
vec4 nativeValue76=(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x3f800000u)))*((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzw);r6.xyzw=nativeValue76.xyzw;
vec4 nativeValue77=fma((C_cb9[int(floatBitsToInt(r2).x)+32]).wwww,(r6).xyzw,(r7).xyzw);r6.xyzw=nativeValue77.xyzw;
vec4 nativeValue78=((r2).wyzw)*((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy);r7.xyz=nativeValue78.xyz;
vec4 nativeValue79=fma((r2).zwyz,(C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz,-((r7).xyzx));r7.xyz=nativeValue79.xyz;
vec4 nativeValue80=vec4(dot(((r2).yzwy).xyz,((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx).xyz));r0.z=nativeValue80.z;
vec4 nativeValue81=-((r0).zzzz);r7.w=nativeValue81.w;
vec4 nativeValue82=((r2).yzwy)*((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww);r2.xyz=nativeValue82.xyz;
vec4 nativeValue83=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.w=nativeValue83.w;
vec4 nativeValue84=((r2).xyzw)+((r7).xyzw);r2.xyzw=nativeValue84.xyzw;
vec4 nativeValue85=((r2).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz));r7.xyz=nativeValue85.xyz;
vec4 nativeValue86=fma(-((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy),(r2).zxyz,-((r7).xyzx));r7.xyz=nativeValue86.xyz;
vec4 nativeValue87=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r2).xyzx,(r7).xyzx);r2.xyz=nativeValue87.xyz;
vec4 nativeValue88=fma((r2).wwww,-((C_cb9[int(floatBitsToInt(r0).y)+32]).xxyz),(r2).xxyz);r0.yzw=nativeValue88.yzw;
vec4 nativeValue89=((r0).yyzw)+(-((r5).xxyz));r0.yzw=nativeValue89.yzw;
vec4 nativeValue90=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r3.xw=nativeValue90.xw;
vec4 nativeValue91=((r3).zwyz)*(-((r6).yzxy));r2.xyz=nativeValue91.xyz;
vec4 nativeValue92=fma((r3).yzwy,-((r6).zxyz),-((r2).xyzx));r2.xyz=nativeValue92.xyz;
vec4 nativeValue93=vec4(dot(((r3).yzyy).xy,(-((r6).yzyy)).xy));r4.w=nativeValue93.w;
vec4 nativeValue94=-((r4).wwww);r2.w=nativeValue94.w;
vec4 nativeValue95=fma((r6).wwww,(r3).xyzw,(r2).xyzw);r2.xyzw=nativeValue95.xyzw;
vec4 nativeValue96=((r2).yzxy)*((r6).zxyz);r3.xyz=nativeValue96.xyz;
vec4 nativeValue97=fma((r6).yzxy,(r2).zxyz,-((r3).xyzx));r3.xyz=nativeValue97.xyz;
vec4 nativeValue98=fma((r6).wwww,(r2).xyzx,(r3).xyzx);r2.xyz=nativeValue98.xyz;
vec4 nativeValue99=fma((r2).wwww,(r6).xyzx,(r2).xyzx);r2.xyz=nativeValue99.xyz;
vec4 nativeValue100=((r0).yzwy)+((r2).xyzx);r2.xyz=nativeValue100.xyz;
vec4 nativeValue101=((r4).zzxy)*(-((r6).yyzx));r0.yzw=nativeValue101.yzw;
vec4 nativeValue102=fma((r4).yzxy,-((r6).zxyz),-((r0).yzwy));r3.xyz=nativeValue102.xyz;
vec4 nativeValue103=vec4(dot(((r4).xyzx).xyz,(-((r6).xyzx)).xyz));r0.y=nativeValue103.y;
vec4 nativeValue104=-((r0).yyyy);r3.w=nativeValue104.w;
vec4 nativeValue105=((r4).xyzx)*((r6).wwww);r4.xyz=nativeValue105.xyz;
vec4 nativeValue106=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r4.w=nativeValue106.w;
vec4 nativeValue107=((r3).xyzw)+((r4).xyzw);r3.xyzw=nativeValue107.xyzw;
vec4 nativeValue108=((r3).yyzx)*((r6).zzxy);r0.yzw=nativeValue108.yzw;
vec4 nativeValue109=fma((r6).yyzx,(r3).zzxy,-((r0).yyzw));r0.yzw=nativeValue109.yzw;
vec4 nativeValue110=fma((r6).wwww,(r3).xxyz,(r0).yyzw);r0.yzw=nativeValue110.yzw;
vec4 nativeValue111=fma((r3).wwww,(r6).xyzx,(r0).yzwy);r3.xyz=nativeValue111.xyz;
vec4 nativeValue112=uintBitsToFloat((floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx))<<(floatBitsToUint(uintBitsToFloat(uvec4(0x00000002u,0x00000002u,0x00000002u,0x00000002u)))&uvec4(31u)));r0.y=nativeValue112.y;
vec4 nativeValue113=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint((r0).xxxx)));r0.x=nativeValue113.x;
vec4 nativeValue114=(C_cb0[3]).zzzz;r3.w=nativeValue114.w;
uint nativeUavAddress115=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress115<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress115]=(r3).xyzw;
vec4 nativeValue116=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000001u,0x00000002u,0x00000003u)))));r0.yzw=nativeValue116.yzw;
vec4 nativeValue117=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.w=nativeValue117.w;
uint nativeUavAddress118=(floatBitsToUint((r0).yyyy)).x;
if(nativeUavAddress118<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress118]=(r2).xyzw;
uint nativeUavAddress119=(floatBitsToUint((r0).zzzz)).x;
if(nativeUavAddress119<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress119]=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));
vec4 nativeValue120=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.y=nativeValue120.y;
uint nativeUavAddress121=(floatBitsToUint((r0).wwww)).x;
if(nativeUavAddress121<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress121]=(r1).xyzw;
}
return;
}

void main(){d2SourceCompute();}
