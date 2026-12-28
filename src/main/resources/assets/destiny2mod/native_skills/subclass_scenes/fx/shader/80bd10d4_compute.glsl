#version 430
layout(local_size_x=64,local_size_y=1,local_size_z=1)in;
uniform vec4 C_cb0[92];
uniform vec4 C_cb13[1];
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
vec4 nativeValue24=((r0).wwww)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r1.z=nativeValue24.z;
vec4 nativeValue25=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue25.z;
vec4 nativeValue26=vec4(floatBitsToUint((r0).zzzz));r0.w=nativeValue26.w;
vec4 nativeValue27=((r0).wwww)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r1.w=nativeValue27.w;
vec4 nativeValue28=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue28.z;
vec4 nativeValue29=vec4(floatBitsToUint((r0).zzzz));r0.w=nativeValue29.w;
vec4 nativeValue30=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue30.z;
vec4 nativeValue31=vec4(floatBitsToUint((r0).zzzz));r2.x=nativeValue31.x;
vec4 nativeValue32=((r0).wwww)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r3.z=nativeValue32.z;
vec4 nativeValue33=fma((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x2e6fbefdu,0x30e2d2d2u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0xc0b83d0au,0x00000000u)));r2.yz=nativeValue33.yz;
vec4 nativeValue34=uintBitsToFloat(uvec4(greaterThanEqual((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x4f570a3du,0x4f740da2u,0x4f800000u))))*0xffffffffu);r4.xyzw=nativeValue34.xyzw;
vec4 nativeValue35=uintBitsToFloat((floatBitsToUint((r4).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r4.xyzw=nativeValue35.xyzw;
vec4 nativeValue36=((r4).yzwy)+((r4).xyzx);r4.xyz=nativeValue36.xyz;
vec4 nativeValue37=((r4).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r4.xyz=nativeValue37.xyz;
vec4 nativeValue38=((r4).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r4.xyz=nativeValue38.xyz;
vec4 nativeValue39=fract((r4).xyzx);r4.xyz=nativeValue39.xyz;
vec4 nativeValue40=((r2).yyzy)*((r4).xxyx);r2.yz=nativeValue40.yz;
vec4 nativeValue41=((r2).yyzy)+((r2).yyzy);r2.yz=nativeValue41.yz;
vec4 nativeValue42=((r2).zzzz)+((r2).yyyy);r0.w=nativeValue42.w;
vec4 nativeValue43=sourceSat(fma((r4).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r0).wwww));r0.w=nativeValue43.w;
vec4 nativeValue44=fma((r0).wwww,uintBitsToFloat(uvec4(0x3e4ccccdu,0x3e4ccccdu,0x3e4ccccdu,0x3e4ccccdu)),uintBitsToFloat(uvec4(0xbdcccccdu,0xbdcccccdu,0xbdcccccdu,0xbdcccccdu)));r0.w=nativeValue44.w;
vec4 nativeValue45=((r2).xxxx)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r3.x=nativeValue45.x;
vec4 nativeValue46=fma((r2).xxxx,uintBitsToFloat(uvec4(0x2ced9168u,0x2ced9168u,0x2ced9168u,0x2ced9168u)),uintBitsToFloat(uvec4(0x3a83126fu,0x3a83126fu,0x3a83126fu,0x3a83126fu)));r2.x=nativeValue46.x;
vec4 nativeValue47=(uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)))+((C_cb10[0]).xxxx);r2.y=nativeValue47.y;
vec4 nativeValue48=intBitsToFloat(sourceFtoi((r2).yyyy));r2.y=nativeValue48.y;
vec4 nativeValue49=fma((C_cb13[0]).xxxx,uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)),uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)));r2.z=nativeValue49.z;
vec4 nativeValue50=roundEven((r2).zzzz);r2.w=nativeValue50.w;
vec4 nativeValue51=(-((r2).wwww))+((r2).zzzz);r2.z=nativeValue51.z;
vec4 nativeValue52=fma(abs((r2).zzzz),uintBitsToFloat(uvec4(0xc1800000u,0xc1800000u,0xc1800000u,0xc1800000u)),uintBitsToFloat(uvec4(0x41000000u,0x41000000u,0x41000000u,0x41000000u)));r2.w=nativeValue52.w;
vec4 nativeValue53=((r2).wwww)*((r2).zzzz);r2.z=nativeValue53.z;
vec4 nativeValue54=fma(abs((r2).zzzz),uintBitsToFloat(uvec4(0x3e666666u,0x3e666666u,0x3e666666u,0x3e666666u)),uintBitsToFloat(uvec4(0x3f466666u,0x3f466666u,0x3f466666u,0x3f466666u)));r2.w=nativeValue54.w;
vec4 nativeValue55=((r2).wwww)*((r2).zzzz);r2.z=nativeValue55.z;
vec4 nativeValue56=sourceSat(fma((r2).zzzz,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)),uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u))));r2.z=nativeValue56.z;
vec4 nativeValue57=((r2).zzzz)*(uintBitsToFloat(uvec4(0x40490fdau,0x40490fdau,0x40490fdau,0x40490fdau)));r2.z=nativeValue57.z;
vec4 nativeAngle58=(r2).zzzz;
vec4 nativeValue58=sin(nativeAngle58);r4.x=nativeValue58.x;
vec4 nativeValue59=cos(nativeAngle58);r5.x=nativeValue59.x;
vec4 nativeValue60=((r4).xxxx)*(uintBitsToFloat(uvec4(0x00000000u,0x3f3504f3u,0x3f3504f3u,0x00000000u)));r4.xyz=nativeValue60.xyz;
vec4 nativeValue61=fma((C_cb13[0]).xxxx,uintBitsToFloat(uvec4(0x3f828f5cu,0x3e828f5cu,0x3e0f044au,0x3d9ed77fu)),uintBitsToFloat(uvec4(0x3f6b851fu,0x3ea8f5c3u,0x3e851eb8u,0x3f0a3d71u)));r6.xyzw=nativeValue61.xyzw;
vec4 nativeValue62=fma((C_cb13[0]).xxxx,uintBitsToFloat(uvec4(0x3eea3d71u,0x3f45c28fu,0x3dc7ae14u,0x3e5eb852u)),uintBitsToFloat(uvec4(0x3df5c28fu,0x3ebd70a4u,0x3e23d70au,0x3f4a3d71u)));r7.xyzw=nativeValue62.xyzw;
vec4 nativeValue63=roundEven((r6).xyzw);r8.xyzw=nativeValue63.xyzw;
vec4 nativeValue64=((r6).xyzw)+(-((r8).xyzw));r6.xyzw=nativeValue64.xyzw;
vec4 nativeValue65=fma(abs((r6).xyzw),uintBitsToFloat(uvec4(0xc1800000u,0xc1800000u,0xc1800000u,0xc1800000u)),uintBitsToFloat(uvec4(0x41000000u,0x41000000u,0x41000000u,0x41000000u)));r8.xyzw=nativeValue65.xyzw;
vec4 nativeValue66=((r6).xyzw)*((r8).xyzw);r6.xyzw=nativeValue66.xyzw;
vec4 nativeValue67=roundEven((r7).xyzw);r8.xyzw=nativeValue67.xyzw;
vec4 nativeValue68=((r7).xyzw)+(-((r8).xyzw));r7.xyzw=nativeValue68.xyzw;
vec4 nativeValue69=fma(abs((r7).xyzw),uintBitsToFloat(uvec4(0xc1800000u,0xc1800000u,0xc1800000u,0xc1800000u)),uintBitsToFloat(uvec4(0x41000000u,0x41000000u,0x41000000u,0x41000000u)));r8.xyzw=nativeValue69.xyzw;
vec4 nativeValue70=((r7).xyzw)*((r8).xyzw);r7.xyzw=nativeValue70.xyzw;
vec4 nativeValue71=((r7).xyzw)*(uintBitsToFloat(uvec4(0x3ca3d70au,0x3ca3d70au,0x3e8f5c29u,0x3e8f5c29u)));r7.xyzw=nativeValue71.xyzw;
vec4 nativeValue72=vec4(dot(((r6).xyzw).xyzw,((r7).xyzw).xyzw));r2.z=nativeValue72.z;
vec4 nativeValue73=sourceSat(((r2).zzzz)+(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u))));r2.z=nativeValue73.z;
vec4 nativeValue74=((r2).zzzz)*(uintBitsToFloat(uvec4(0x40490fdau,0x40490fdau,0x40490fdau,0x40490fdau)));r2.z=nativeValue74.z;
vec4 nativeAngle75=(r2).zzzz;
vec4 nativeValue75=sin(nativeAngle75);r6.x=nativeValue75.x;
vec4 nativeValue76=cos(nativeAngle75);r7.x=nativeValue76.x;
vec4 nativeValue77=((r6).xxxx)*(uintBitsToFloat(uvec4(0x3f13cd3au,0x3f13cd3au,0x3f13cd3au,0x00000000u)));r6.xyz=nativeValue77.xyz;
vec4 nativeValue78=((C_cb9[int(floatBitsToInt(r2).y)+32]).yyzx)*(-((C_cb9[int(floatBitsToInt(r2).y)+32]).zzxy));r5.yzw=nativeValue78.yzw;
vec4 nativeValue79=fma(-((C_cb9[int(floatBitsToInt(r2).y)+32]).yyzx),(C_cb9[int(floatBitsToInt(r2).y)+32]).zzxy,-((r5).yyzw));r5.yzw=nativeValue79.yzw;
vec4 nativeValue80=vec4(dot((-((C_cb9[int(floatBitsToInt(r2).y)+32]).xyzx)).xyz,((C_cb9[int(floatBitsToInt(r2).y)+32]).xyzx).xyz));r2.z=nativeValue80.z;
vec4 nativeValue81=-((r2).zzzz);r8.w=nativeValue81.w;
vec4 nativeValue82=fma((C_cb9[int(floatBitsToInt(r2).y)+32]).wwww,(C_cb9[int(floatBitsToInt(r2).y)+32]).xyzx,(r5).yzwy);r8.xyz=nativeValue82.xyz;
vec4 nativeValue83=(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x3f800000u)))*((C_cb9[int(floatBitsToInt(r2).y)+32]).xyzw);r9.xyzw=nativeValue83.xyzw;
vec4 nativeValue84=fma((C_cb9[int(floatBitsToInt(r2).y)+32]).wwww,(r9).xyzw,(r8).xyzw);r8.xyzw=nativeValue84.xyzw;
vec4 nativeValue85=((r4).zzxz)*((r8).yyzx);r5.yzw=nativeValue85.yzw;
vec4 nativeValue86=fma((r4).zzzx,(r8).zzxy,-((r5).yyzw));r5.yzw=nativeValue86.yzw;
vec4 nativeValue87=vec4(dot(((r4).zzzz).xy,((r8).yzyy).xy));r2.z=nativeValue87.z;
vec4 nativeValue88=-((r2).zzzz);r9.w=nativeValue88.w;
vec4 nativeValue89=fma((r5).xxxx,(r8).xyzx,(r5).yzwy);r9.xyz=nativeValue89.xyz;
vec4 nativeValue90=(r5).xxxx;r4.w=nativeValue90.w;
vec4 nativeValue91=fma((r8).wwww,(r4).xyzw,(r9).xyzw);r4.xyzw=nativeValue91.xyzw;
vec4 nativeValue92=((r4).yzxy)*((C_cb9[int(floatBitsToInt(r2).y)+32]).zxyz);r5.xyz=nativeValue92.xyz;
vec4 nativeValue93=fma((C_cb9[int(floatBitsToInt(r2).y)+32]).yzxy,(r4).zxyz,-((r5).xyzx));r5.xyz=nativeValue93.xyz;
vec4 nativeValue94=vec4(dot(((C_cb9[int(floatBitsToInt(r2).y)+32]).xyzx).xyz,((r4).xyzx).xyz));r2.z=nativeValue94.z;
vec4 nativeValue95=-((r2).zzzz);r8.w=nativeValue95.w;
vec4 nativeValue96=fma((C_cb9[int(floatBitsToInt(r2).y)+32]).wwww,(r4).xyzx,(r5).xyzx);r8.xyz=nativeValue96.xyz;
vec4 nativeValue97=fma((r4).wwww,(C_cb9[int(floatBitsToInt(r2).y)+32]).xyzw,(r8).xyzw);r4.xyzw=nativeValue97.xyzw;
vec4 nativeValue98=(-((r4).zxyz))*((C_cb9[int(floatBitsToInt(r2).y)+32]).yzxy);r5.xyz=nativeValue98.xyz;
vec4 nativeValue99=fma(-((r4).yzxy),(C_cb9[int(floatBitsToInt(r2).y)+32]).zxyz,-((r5).xyzx));r5.xyz=nativeValue99.xyz;
vec4 nativeValue100=vec4(dot((-((r4).xyzx)).xyz,((C_cb9[int(floatBitsToInt(r2).y)+32]).xyzx).xyz));r2.z=nativeValue100.z;
vec4 nativeValue101=-((r2).zzzz);r8.w=nativeValue101.w;
vec4 nativeValue102=fma((r4).wwww,(C_cb9[int(floatBitsToInt(r2).y)+32]).xyzx,(r5).xyzx);r8.xyz=nativeValue102.xyz;
vec4 nativeValue103=((r4).xyzw)*(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x3f800000u)));r5.xyzw=nativeValue103.xyzw;
vec4 nativeValue104=fma((C_cb9[int(floatBitsToInt(r2).y)+32]).wwww,(r5).xyzw,(r8).xyzw);r5.xyzw=nativeValue104.xyzw;
vec4 nativeValue105=((r5).zzxy)*((r6).zzzz);r7.yzw=nativeValue105.yzw;
vec4 nativeValue106=fma((r6).zzzz,(r5).zzxy,-((r7).wwyz));r7.yzw=nativeValue106.yzw;
vec4 nativeValue107=vec4(dot(((r6).zzzz).xyz,((r5).xyzx).xyz));r2.z=nativeValue107.z;
vec4 nativeValue108=-((r2).zzzz);r8.w=nativeValue108.w;
vec4 nativeValue109=fma((r7).xxxx,(r5).xyzx,(r7).yzwy);r8.xyz=nativeValue109.xyz;
vec4 nativeValue110=(r7).xxxx;r6.w=nativeValue110.w;
vec4 nativeValue111=fma((r5).wwww,(r6).xyzw,(r8).xyzw);r5.xyzw=nativeValue111.xyzw;
vec4 nativeValue112=((r4).zxyz)*((r5).yzxy);r6.xyz=nativeValue112.xyz;
vec4 nativeValue113=fma((r4).yzxy,(r5).zxyz,-((r6).xyzx));r6.xyz=nativeValue113.xyz;
vec4 nativeValue114=vec4(dot(((r4).xyzx).xyz,((r5).xyzx).xyz));r2.z=nativeValue114.z;
vec4 nativeValue115=-((r2).zzzz);r7.w=nativeValue115.w;
vec4 nativeValue116=fma((r4).wwww,(r5).xyzx,(r6).xyzx);r7.xyz=nativeValue116.xyz;
vec4 nativeValue117=fma((r5).wwww,(r4).xyzw,(r7).xyzw);r4.xyzw=nativeValue117.xyzw;
vec4 nativeValue118=(uintBitsToFloat(uvec4(0x80000000u,0x3dccccceu,0x3dccccceu,0x00000000u)))*((C_cb9[int(floatBitsToInt(r2).y)+32]).yzxy);r5.xyz=nativeValue118.xyz;
vec4 nativeValue119=fma((C_cb9[int(floatBitsToInt(r2).y)+32]).zxyz,uintBitsToFloat(uvec4(0x3dccccceu,0x80000000u,0x3dccccceu,0x00000000u)),-((r5).xyzx));r5.xyz=nativeValue119.xyz;
vec4 nativeValue120=vec4(dot((uintBitsToFloat(uvec4(0xbdccccceu,0xbdccccceu,0x00000000u,0x00000000u))).xy,(-((C_cb9[int(floatBitsToInt(r2).y)+32]).xyxx)).xy));r2.z=nativeValue120.z;
vec4 nativeValue121=-((r2).zzzz);r5.w=nativeValue121.w;
vec4 nativeValue122=fma((C_cb9[int(floatBitsToInt(r2).y)+32]).wwww,uintBitsToFloat(uvec4(0xbdccccceu,0xbdccccceu,0x00000000u,0x00000000u)),(r5).xyzw);r5.xyzw=nativeValue122.xyzw;
vec4 nativeValue123=((r5).yzxy)*((C_cb9[int(floatBitsToInt(r2).y)+32]).zxyz);r6.xyz=nativeValue123.xyz;
vec4 nativeValue124=fma((C_cb9[int(floatBitsToInt(r2).y)+32]).yzxy,(r5).zxyz,-((r6).xyzx));r6.xyz=nativeValue124.xyz;
vec4 nativeValue125=fma((C_cb9[int(floatBitsToInt(r2).y)+32]).wwww,(r5).xyzx,(r6).xyzx);r5.xyz=nativeValue125.xyz;
vec4 nativeValue126=fma((r5).wwww,(C_cb9[int(floatBitsToInt(r2).y)+32]).xyzx,(r5).xyzx);r5.xyz=nativeValue126.xyz;
vec4 nativeValue127=((r5).xxyz)+((C_cb9[int(floatBitsToInt(r2).y)+0]).xxyz);r2.yzw=nativeValue127.yzw;
vec4 nativeValue128=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue128.z;
vec4 nativeValue129=vec4(floatBitsToUint((r0).zzzz));r0.z=nativeValue129.z;
vec4 nativeValue130=((r0).zzzz)*(uintBitsToFloat(uvec4(0x30c90fdbu,0x30c90fdbu,0x30c90fdbu,0x30c90fdbu)));r0.z=nativeValue130.z;
vec4 nativeAngle131=(r0).zzzz;
vec4 nativeValue131=sin(nativeAngle131);r5.x=nativeValue131.x;
vec4 nativeValue132=cos(nativeAngle131);r6.x=nativeValue132.x;
vec4 nativeValue133=((r2).xxxx)*((r5).xxxx);r5.y=nativeValue133.y;
vec4 nativeValue134=((r2).xxxx)*((r6).xxxx);r5.z=nativeValue134.z;
vec4 nativeValue135=((r0).wwww)*(uintBitsToFloat(uvec4(0x3f800000u,0x00000000u,0x00000000u,0x00000000u)));r6.xyz=nativeValue135.xyz;
vec4 nativeValue136=((C_cb9[int(floatBitsToInt(r0).y)+0]).zxyz)*((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy);r7.xyz=nativeValue136.xyz;
vec4 nativeValue137=fma((C_cb9[int(floatBitsToInt(r0).y)+0]).yzxy,(C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz,-((r7).xyzx));r7.xyz=nativeValue137.xyz;
vec4 nativeValue138=vec4(dot(((C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx).xyz,((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx).xyz));r0.z=nativeValue138.z;
vec4 nativeValue139=-((r0).zzzz);r7.w=nativeValue139.w;
vec4 nativeValue140=(C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx;r8.xyz=nativeValue140.xyz;
vec4 nativeValue141=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r8.w=nativeValue141.w;
vec4 nativeValue142=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r8).xyzw,(r7).xyzw);r7.xyzw=nativeValue142.xyzw;
vec4 nativeValue143=((r7).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz));r8.xyz=nativeValue143.xyz;
vec4 nativeValue144=fma(-((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy),(r7).zxyz,-((r8).xyzx));r8.xyz=nativeValue144.xyz;
vec4 nativeValue145=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r7).xyzx,(r8).xyzx);r7.xyz=nativeValue145.xyz;
vec4 nativeValue146=fma((r7).wwww,-((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx),(r7).xyzx);r7.xyz=nativeValue146.xyz;
vec4 nativeValue147=((r4).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz));r8.xyz=nativeValue147.xyz;
vec4 nativeValue148=fma(-((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy),(r4).zxyz,-((r8).xyzx));r8.xyz=nativeValue148.xyz;
vec4 nativeValue149=vec4(dot((-((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx)).xyz,((r4).xyzx).xyz));r0.z=nativeValue149.z;
vec4 nativeValue150=-((r0).zzzz);r9.w=nativeValue150.w;
vec4 nativeValue151=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r4).xyzx,(r8).xyzx);r9.xyz=nativeValue151.xyz;
vec4 nativeValue152=(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x3f800000u)))*((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzw);r8.xyzw=nativeValue152.xyzw;
vec4 nativeValue153=fma((r4).wwww,(r8).xyzw,(r9).xyzw);r4.xyzw=nativeValue153.xyzw;
vec4 nativeValue154=((r2).wyzw)*((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy);r8.xyz=nativeValue154.xyz;
vec4 nativeValue155=fma((r2).zwyz,(C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz,-((r8).xyzx));r8.xyz=nativeValue155.xyz;
vec4 nativeValue156=vec4(dot(((r2).yzwy).xyz,((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx).xyz));r0.z=nativeValue156.z;
vec4 nativeValue157=-((r0).zzzz);r8.w=nativeValue157.w;
vec4 nativeValue158=((r2).yzwy)*((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww);r2.xyz=nativeValue158.xyz;
vec4 nativeValue159=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.w=nativeValue159.w;
vec4 nativeValue160=((r2).xyzw)+((r8).xyzw);r2.xyzw=nativeValue160.xyzw;
vec4 nativeValue161=((r2).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz));r8.xyz=nativeValue161.xyz;
vec4 nativeValue162=fma(-((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy),(r2).zxyz,-((r8).xyzx));r8.xyz=nativeValue162.xyz;
vec4 nativeValue163=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r2).xyzx,(r8).xyzx);r2.xyz=nativeValue163.xyz;
vec4 nativeValue164=fma((r2).wwww,-((C_cb9[int(floatBitsToInt(r0).y)+32]).xxyz),(r2).xxyz);r0.yzw=nativeValue164.yzw;
vec4 nativeValue165=((r0).yyzw)+(-((r7).xxyz));r0.yzw=nativeValue165.yzw;
vec4 nativeValue166=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r5.xw=nativeValue166.xw;
vec4 nativeValue167=(-((r4).yzxy))*((r5).zwyz);r2.xyz=nativeValue167.xyz;
vec4 nativeValue168=fma((r5).yzwy,-((r4).zxyz),-((r2).xyzx));r2.xyz=nativeValue168.xyz;
vec4 nativeValue169=vec4(dot(((r5).yzyy).xy,(-((r4).yzyy)).xy));r3.y=nativeValue169.y;
vec4 nativeValue170=-((r3).yyyy);r2.w=nativeValue170.w;
vec4 nativeValue171=fma((r4).wwww,(r5).xyzw,(r2).xyzw);r2.xyzw=nativeValue171.xyzw;
vec4 nativeValue172=((r2).yzxy)*((r4).zxyz);r5.xyz=nativeValue172.xyz;
vec4 nativeValue173=fma((r4).yzxy,(r2).zxyz,-((r5).xyzx));r5.xyz=nativeValue173.xyz;
vec4 nativeValue174=fma((r4).wwww,(r2).xyzx,(r5).xyzx);r2.xyz=nativeValue174.xyz;
vec4 nativeValue175=fma((r2).wwww,(r4).xyzx,(r2).xyzx);r2.xyz=nativeValue175.xyz;
vec4 nativeValue176=((r0).yzwy)+((r2).xyzx);r2.xyz=nativeValue176.xyz;
vec4 nativeValue177=(-((r4).zxyx))*((r6).zzxx);r5.xyzw=nativeValue177.xyzw;
vec4 nativeValue178=fma(-((r6).zxzz),-((r4).yzxy),(r5).xyzx);r7.xyz=nativeValue178.xyz;
vec4 nativeValue179=-((r5).wwww);r7.w=nativeValue179.w;
vec4 nativeValue180=((r6).xyzx)*((r4).wwww);r5.xyz=nativeValue180.xyz;
vec4 nativeValue181=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r5.w=nativeValue181.w;
vec4 nativeValue182=((r5).xyzw)+((r7).xyzw);r5.xyzw=nativeValue182.xyzw;
vec4 nativeValue183=((r4).zzxy)*((r5).yyzx);r0.yzw=nativeValue183.yzw;
vec4 nativeValue184=fma((r4).yyzx,(r5).zzxy,-((r0).yyzw));r0.yzw=nativeValue184.yzw;
vec4 nativeValue185=fma((r4).wwww,(r5).xxyz,(r0).yyzw);r0.yzw=nativeValue185.yzw;
vec4 nativeValue186=fma((r5).wwww,(r4).xyzx,(r0).yzwy);r4.xyz=nativeValue186.xyz;
vec4 nativeValue187=uintBitsToFloat((floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx))<<(floatBitsToUint(uintBitsToFloat(uvec4(0x00000002u,0x00000002u,0x00000002u,0x00000002u)))&uvec4(31u)));r0.y=nativeValue187.y;
vec4 nativeValue188=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint((r0).xxxx)));r0.x=nativeValue188.x;
vec4 nativeValue189=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r4.w=nativeValue189.w;
uint nativeUavAddress190=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress190<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress190]=(r4).xyzw;
vec4 nativeValue191=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000001u,0x00000002u,0x00000003u)))));r0.yzw=nativeValue191.yzw;
vec4 nativeValue192=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.w=nativeValue192.w;
uint nativeUavAddress193=(floatBitsToUint((r0).yyyy)).x;
if(nativeUavAddress193<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress193]=(r2).xyzw;
vec4 nativeValue194=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.x=nativeValue194.x;
uint nativeUavAddress195=(floatBitsToUint((r0).zzzz)).x;
if(nativeUavAddress195<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress195]=(r1).xyzw;
vec4 nativeValue196=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r3.w=nativeValue196.w;
uint nativeUavAddress197=(floatBitsToUint((r0).wwww)).x;
if(nativeUavAddress197<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress197]=(r3).zxww;
}
return;
}

void main(){d2SourceCompute();}
