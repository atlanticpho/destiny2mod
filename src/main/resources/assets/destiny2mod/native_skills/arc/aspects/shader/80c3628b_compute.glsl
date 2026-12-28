#version 430
layout(local_size_x=64,local_size_y=1,local_size_z=1)in;
uniform vec4 C_cb0[143];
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
vec4 nativeValue26=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue26.z;
vec4 nativeValue27=vec4(floatBitsToUint((r0).zzzz));r2.y=nativeValue27.y;
vec4 nativeValue28=((r0).wwww)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r1.w=nativeValue28.w;
vec4 nativeValue29=fma((r0).wwww,uintBitsToFloat(uvec4(0x2f2ab314u,0x2e3bf2b2u,0x307a70bdu,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0x3e032f45u,0xc03a70bdu,0x00000000u)));r3.xyz=nativeValue29.xyz;
vec4 nativeValue30=uintBitsToFloat(uvec4(greaterThanEqual((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x4e87bb51u,0x4f50c06au,0x4f800000u))))*0xffffffffu);r4.xyzw=nativeValue30.xyzw;
vec4 nativeValue31=uintBitsToFloat((floatBitsToUint((r4).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r4.xyzw=nativeValue31.xyzw;
vec4 nativeValue32=((r4).yzwy)+((r4).xyzx);r4.xyz=nativeValue32.xyz;
vec4 nativeValue33=((r4).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r4.xyz=nativeValue33.xyz;
vec4 nativeValue34=((r4).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r4.xyz=nativeValue34.xyz;
vec4 nativeValue35=fract((r4).xyzx);r4.xyz=nativeValue35.xyz;
vec4 nativeValue36=((r3).xyzx)*((r4).xyzx);r3.xyz=nativeValue36.xyz;
vec4 nativeValue37=((r3).xxxy)+((r3).xxxy);r2.zw=nativeValue37.zw;
vec4 nativeValue38=((r2).wwww)+((r2).zzzz);r0.w=nativeValue38.w;
vec4 nativeValue39=sourceSat(fma((r3).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r0).wwww));r0.w=nativeValue39.w;
vec4 nativeValue40=((r0).wwww)*(uintBitsToFloat(uvec4(0x3fa00000u,0x3fa00000u,0x3fa00000u,0x3fa00000u)));r0.w=nativeValue40.w;
vec4 nativeValue41=((r2).xxyx)*(uintBitsToFloat(uvec4(0x2f800000u,0x00000000u,0x2f800000u,0x00000000u)));r3.xz=nativeValue41.xz;
vec4 nativeValue42=fma((r2).yyyy,uintBitsToFloat(uvec4(0x2fca404au,0x2fca404au,0x2fca404au,0x2fca404au)),uintBitsToFloat(uvec4(0xbfca404au,0xbfca404au,0xbfca404au,0xbfca404au)));r2.y=nativeValue42.y;
vec4 nativeValue43=fma((r2).yyyy,(r3).zzzz,(r3).zzzz);r2.y=nativeValue43.y;
vec4 nativeValue44=sourceMax((r2).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r2.y=nativeValue44.y;
vec4 nativeValue45=fma((r2).yyyy,uintBitsToFloat(uvec4(0x3fe00000u,0x3fe00000u,0x3fe00000u,0x3fe00000u)),uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)));r1.z=nativeValue45.z;
vec4 nativeValue46=(uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)))+((C_cb10[0]).xxxx);r2.y=nativeValue46.y;
vec4 nativeValue47=intBitsToFloat(sourceFtoi((r2).yyyy));r2.y=nativeValue47.y;
vec4 nativeValue48=((C_cb9[int(floatBitsToInt(r2).y)+32]).yzxy)*(-((C_cb9[int(floatBitsToInt(r2).y)+32]).zxyz));r4.xyz=nativeValue48.xyz;
vec4 nativeValue49=fma(-((C_cb9[int(floatBitsToInt(r2).y)+32]).yzxy),(C_cb9[int(floatBitsToInt(r2).y)+32]).zxyz,-((r4).xyzx));r4.xyz=nativeValue49.xyz;
vec4 nativeValue50=vec4(dot((-((C_cb9[int(floatBitsToInt(r2).y)+32]).xyzx)).xyz,((C_cb9[int(floatBitsToInt(r2).y)+32]).xyzx).xyz));r2.z=nativeValue50.z;
vec4 nativeValue51=-((r2).zzzz);r5.w=nativeValue51.w;
vec4 nativeValue52=fma((C_cb9[int(floatBitsToInt(r2).y)+32]).wwww,(C_cb9[int(floatBitsToInt(r2).y)+32]).xyzx,(r4).xyzx);r5.xyz=nativeValue52.xyz;
vec4 nativeValue53=(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x3f800000u)))*((C_cb9[int(floatBitsToInt(r2).y)+32]).xyzw);r4.xyzw=nativeValue53.xyzw;
vec4 nativeValue54=fma((C_cb9[int(floatBitsToInt(r2).y)+32]).wwww,(r4).xyzw,(r5).xyzw);r4.xyzw=nativeValue54.xyzw;
vec4 nativeValue55=(r4).xyzx;r5.xyz=nativeValue55.xyz;
vec4 nativeValue56=uintBitsToFloat(uvec4(0x80000000u,0x80000000u,0x80000000u,0x80000000u));r5.w=nativeValue56.w;
vec4 nativeValue57=fma((r4).wwww,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x3f800000u)),(r5).xyzw);r4.xyzw=nativeValue57.xyzw;
vec4 nativeValue58=((r4).yzxy)*((C_cb9[int(floatBitsToInt(r2).y)+32]).zxyz);r5.xyz=nativeValue58.xyz;
vec4 nativeValue59=fma((C_cb9[int(floatBitsToInt(r2).y)+32]).yzxy,(r4).zxyz,-((r5).xyzx));r5.xyz=nativeValue59.xyz;
vec4 nativeValue60=vec4(dot(((C_cb9[int(floatBitsToInt(r2).y)+32]).xyzx).xyz,((r4).xyzx).xyz));r2.z=nativeValue60.z;
vec4 nativeValue61=-((r2).zzzz);r6.w=nativeValue61.w;
vec4 nativeValue62=fma((C_cb9[int(floatBitsToInt(r2).y)+32]).wwww,(r4).xyzx,(r5).xyzx);r6.xyz=nativeValue62.xyz;
vec4 nativeValue63=fma((r4).wwww,(C_cb9[int(floatBitsToInt(r2).y)+32]).xyzw,(r6).xyzw);r4.xyzw=nativeValue63.xyzw;
vec4 nativeValue64=fma((r2).xxxx,uintBitsToFloat(uvec4(0x2f800000u,0x00000000u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0xbf800000u,0x00000000u,0x00000000u,0x00000000u)));r2.xzw=nativeValue64.xzw;
vec4 nativeValue65=((r2).wwxx)*(-((C_cb9[int(floatBitsToInt(r2).y)+32]).zxyx));r5.xyzw=nativeValue65.xyzw;
vec4 nativeValue66=fma(-((r2).wxww),-((C_cb9[int(floatBitsToInt(r2).y)+32]).yzxy),(r5).xyzx);r6.xyz=nativeValue66.xyz;
vec4 nativeValue67=-((r5).wwww);r6.w=nativeValue67.w;
vec4 nativeValue68=((r2).xzwx)*((C_cb9[int(floatBitsToInt(r2).y)+32]).wwww);r5.xyz=nativeValue68.xyz;
vec4 nativeValue69=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r5.w=nativeValue69.w;
vec4 nativeValue70=((r5).xyzw)+((r6).xyzw);r5.xyzw=nativeValue70.xyzw;
vec4 nativeValue71=((r5).yyzx)*((C_cb9[int(floatBitsToInt(r2).y)+32]).zzxy);r2.xzw=nativeValue71.xzw;
vec4 nativeValue72=fma((C_cb9[int(floatBitsToInt(r2).y)+32]).yyzx,(r5).zzxy,-((r2).xxzw));r2.xzw=nativeValue72.xzw;
vec4 nativeValue73=fma((C_cb9[int(floatBitsToInt(r2).y)+32]).wwww,(r5).xxyz,(r2).xxzw);r2.xzw=nativeValue73.xzw;
vec4 nativeValue74=fma((r5).wwww,(C_cb9[int(floatBitsToInt(r2).y)+32]).xxyz,(r2).xxzw);r2.xzw=nativeValue74.xzw;
vec4 nativeValue75=((r2).xzwx)+((C_cb9[int(floatBitsToInt(r2).y)+0]).xyzx);r2.xyz=nativeValue75.xyz;
vec4 nativeValue76=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue76.z;
vec4 nativeValue77=vec4(floatBitsToUint((r0).zzzz));r0.z=nativeValue77.z;
vec4 nativeValue78=((r0).zzzz)*(uintBitsToFloat(uvec4(0x30c90fdbu,0x30c90fdbu,0x30c90fdbu,0x30c90fdbu)));r0.z=nativeValue78.z;
vec4 nativeAngle79=(r0).zzzz;
vec4 nativeValue79=sin(nativeAngle79);r5.x=nativeValue79.x;
vec4 nativeValue80=cos(nativeAngle79);r6.x=nativeValue80.x;
vec4 nativeValue81=((r0).wwww)*((r5).xxxx);r5.y=nativeValue81.y;
vec4 nativeValue82=((r0).wwww)*((r6).xxxx);r5.z=nativeValue82.z;
vec4 nativeValue83=uintBitsToFloat(uvec4(0x3f800000u,0x00000000u,0x00000000u,0x00000000u));r5.xw=nativeValue83.xw;
vec4 nativeValue84=((r5).xyzx)*(uintBitsToFloat(uvec4(0x00000000u,0x3f800000u,0x3f000000u,0x00000000u)));r5.xyz=nativeValue84.xyz;
vec4 nativeValue85=((C_cb9[int(floatBitsToInt(r0).y)+0]).zxyz)*((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy);r6.xyz=nativeValue85.xyz;
vec4 nativeValue86=fma((C_cb9[int(floatBitsToInt(r0).y)+0]).yzxy,(C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz,-((r6).xyzx));r6.xyz=nativeValue86.xyz;
vec4 nativeValue87=vec4(dot(((C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx).xyz,((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx).xyz));r0.z=nativeValue87.z;
vec4 nativeValue88=-((r0).zzzz);r6.w=nativeValue88.w;
vec4 nativeValue89=(C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx;r7.xyz=nativeValue89.xyz;
vec4 nativeValue90=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r7.w=nativeValue90.w;
vec4 nativeValue91=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r7).xyzw,(r6).xyzw);r6.xyzw=nativeValue91.xyzw;
vec4 nativeValue92=((r6).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz));r7.xyz=nativeValue92.xyz;
vec4 nativeValue93=fma(-((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy),(r6).zxyz,-((r7).xyzx));r7.xyz=nativeValue93.xyz;
vec4 nativeValue94=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r6).xyzx,(r7).xyzx);r6.xyz=nativeValue94.xyz;
vec4 nativeValue95=fma((r6).wwww,-((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx),(r6).xyzx);r6.xyz=nativeValue95.xyz;
vec4 nativeValue96=((r4).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz));r7.xyz=nativeValue96.xyz;
vec4 nativeValue97=fma(-((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy),(r4).zxyz,-((r7).xyzx));r7.xyz=nativeValue97.xyz;
vec4 nativeValue98=vec4(dot((-((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx)).xyz,((r4).xyzx).xyz));r0.z=nativeValue98.z;
vec4 nativeValue99=-((r0).zzzz);r8.w=nativeValue99.w;
vec4 nativeValue100=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r4).xyzx,(r7).xyzx);r8.xyz=nativeValue100.xyz;
vec4 nativeValue101=(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x3f800000u)))*((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzw);r7.xyzw=nativeValue101.xyzw;
vec4 nativeValue102=fma((r4).wwww,(r7).xyzw,(r8).xyzw);r4.xyzw=nativeValue102.xyzw;
vec4 nativeValue103=((r2).zxyz)*((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy);r7.xyz=nativeValue103.xyz;
vec4 nativeValue104=fma((r2).yzxy,(C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz,-((r7).xyzx));r7.xyz=nativeValue104.xyz;
vec4 nativeValue105=vec4(dot(((r2).xyzx).xyz,((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx).xyz));r0.z=nativeValue105.z;
vec4 nativeValue106=-((r0).zzzz);r7.w=nativeValue106.w;
vec4 nativeValue107=((r2).xyzx)*((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww);r2.xyz=nativeValue107.xyz;
vec4 nativeValue108=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.w=nativeValue108.w;
vec4 nativeValue109=((r2).xyzw)+((r7).xyzw);r2.xyzw=nativeValue109.xyzw;
vec4 nativeValue110=((r2).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz));r7.xyz=nativeValue110.xyz;
vec4 nativeValue111=fma(-((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy),(r2).zxyz,-((r7).xyzx));r7.xyz=nativeValue111.xyz;
vec4 nativeValue112=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r2).xyzx,(r7).xyzx);r2.xyz=nativeValue112.xyz;
vec4 nativeValue113=fma((r2).wwww,-((C_cb9[int(floatBitsToInt(r0).y)+32]).xxyz),(r2).xxyz);r0.yzw=nativeValue113.yzw;
vec4 nativeValue114=((r0).yyzw)+(-((r6).xxyz));r0.yzw=nativeValue114.yzw;
vec4 nativeValue115=(-((r4).yzxy))*((r5).zxyz);r2.xyz=nativeValue115.xyz;
vec4 nativeValue116=fma((r5).yzxy,-((r4).zxyz),-((r2).xyzx));r2.xyz=nativeValue116.xyz;
vec4 nativeValue117=vec4(dot(((r5).yzyy).xy,(-((r4).yzyy)).xy));r3.y=nativeValue117.y;
vec4 nativeValue118=-((r3).yyyy);r2.w=nativeValue118.w;
vec4 nativeValue119=fma((r4).wwww,(r5).wyzw,(r2).xyzw);r2.xyzw=nativeValue119.xyzw;
vec4 nativeValue120=((r2).yzxy)*((r4).zxyz);r5.xyz=nativeValue120.xyz;
vec4 nativeValue121=fma((r4).yzxy,(r2).zxyz,-((r5).xyzx));r5.xyz=nativeValue121.xyz;
vec4 nativeValue122=fma((r4).wwww,(r2).xyzx,(r5).xyzx);r2.xyz=nativeValue122.xyz;
vec4 nativeValue123=fma((r2).wwww,(r4).xyzx,(r2).xyzx);r2.xyz=nativeValue123.xyz;
vec4 nativeValue124=((r0).yzwy)+((r2).xyzx);r2.xyz=nativeValue124.xyz;
vec4 nativeValue125=uintBitsToFloat((floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx))<<(floatBitsToUint(uintBitsToFloat(uvec4(0x00000002u,0x00000002u,0x00000002u,0x00000002u)))&uvec4(31u)));r0.y=nativeValue125.y;
vec4 nativeValue126=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint((r0).xxxx)));r0.x=nativeValue126.x;
vec4 nativeValue127=(uintBitsToFloat(uvec4(0x3e99999au,0x3e99999au,0x3e99999au,0x00000000u)))*((C_cb0[142]).xyzx);r4.xyz=nativeValue127.xyz;
vec4 nativeValue128=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r4.w=nativeValue128.w;
uint nativeUavAddress129=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress129<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress129]=(r4).xyzw;
vec4 nativeValue130=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000001u,0x00000002u,0x00000003u)))));r0.yzw=nativeValue130.yzw;
vec4 nativeValue131=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.w=nativeValue131.w;
uint nativeUavAddress132=(floatBitsToUint((r0).yyyy)).x;
if(nativeUavAddress132<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress132]=(r2).xyzw;
vec4 nativeValue133=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.x=nativeValue133.x;
uint nativeUavAddress134=(floatBitsToUint((r0).zzzz)).x;
if(nativeUavAddress134<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress134]=(r1).xyzw;
vec4 nativeValue135=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r3.w=nativeValue135.w;
uint nativeUavAddress136=(floatBitsToUint((r0).wwww)).x;
if(nativeUavAddress136<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress136]=(r3).xzww;
}
return;
}

void main(){d2SourceCompute();}
