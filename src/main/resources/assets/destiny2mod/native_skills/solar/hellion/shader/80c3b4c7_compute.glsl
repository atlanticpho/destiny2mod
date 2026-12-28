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
vec4 nativeValue26=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue26.z;
vec4 nativeValue27=vec4(floatBitsToUint((r0).zzzz));r2.y=nativeValue27.y;
vec4 nativeValue28=((r2).xxyx)*(uintBitsToFloat(uvec4(0x2f800000u,0x00000000u,0x2f800000u,0x00000000u)));r3.xz=nativeValue28.xz;
vec4 nativeValue29=fma((r2).xxxx,uintBitsToFloat(uvec4(0x2f90e7d5u,0x2f90e7d5u,0x2f90e7d5u,0x2f90e7d5u)),uintBitsToFloat(uvec4(0xbe073eabu,0xbe073eabu,0xbe073eabu,0xbe073eabu)));r2.y=nativeValue29.y;
vec4 nativeValue30=uintBitsToFloat(uvec4(greaterThanEqual((r2).xxxx,uintBitsToFloat(uvec4(0x4deeef1cu,0x4deeef1cu,0x4deeef1cu,0x4deeef1cu))))*0xffffffffu);r2.x=nativeValue30.x;
vec4 nativeValue31=mix(uintBitsToFloat(uvec4(0x350637bdu,0x350637bdu,0x350637bdu,0x350637bdu)),uintBitsToFloat(uvec4(0x3f000008u,0x3f000008u,0x3f000008u,0x3f000008u)),notEqual(floatBitsToUint((r2).xxxx),uvec4(0u)));r2.x=nativeValue31.x;
vec4 nativeValue32=((r2).yyyy)*((r2).xxxx);r2.x=nativeValue32.x;
vec4 nativeValue33=sourceSat(fma((r2).xxxx,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu))));r2.x=nativeValue33.x;
vec4 nativeValue34=fma((r2).xxxx,uintBitsToFloat(uvec4(0x42c60000u,0x42c60000u,0x42c60000u,0x42c60000u)),uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r2.x=nativeValue34.x;
vec4 nativeValue35=((r0).wwww)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r1.w=nativeValue35.w;
vec4 nativeValue36=fma((r0).wwww,uintBitsToFloat(uvec4(0x2f0e88f0u,0x30af684fu,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0xc08f684fu,0x00000000u,0x00000000u)));r4.xy=nativeValue36.xy;
vec4 nativeValue37=uintBitsToFloat(uvec4(greaterThanEqual((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x4f68f5c3u,0x4f800000u,0x00000000u))))*0xffffffffu);r5.xyz=nativeValue37.xyz;
vec4 nativeValue38=uintBitsToFloat((floatBitsToUint((r5).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r5.xyz=nativeValue38.xyz;
vec4 nativeValue39=((r5).yyyz)+((r5).xxxy);r4.zw=nativeValue39.zw;
vec4 nativeValue40=((r4).zzzw)+(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x358637bdu,0x358637bdu)));r4.zw=nativeValue40.zw;
vec4 nativeValue41=((r4).zzzw)*(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f000000u,0x3f000000u)));r4.zw=nativeValue41.zw;
vec4 nativeValue42=fract((r4).zzzw);r4.zw=nativeValue42.zw;
vec4 nativeValue43=((r4).xyxx)*((r4).zwzz);r4.xy=nativeValue43.xy;
vec4 nativeValue44=((r4).xyxx)*(uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x00000000u,0x00000000u)));r4.xy=nativeValue44.xy;
vec4 nativeValue45=((r4).yyyy)+((r4).xxxx);r2.w=nativeValue45.w;
vec4 nativeValue46=sourceSat(((r2).wwww)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu))));r2.w=nativeValue46.w;
vec4 nativeValue47=((r2).wwww)+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.z=nativeValue47.z;
vec4 nativeValue48=(uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)))+((C_cb10[0]).xxxx);r2.w=nativeValue48.w;
vec4 nativeValue49=intBitsToFloat(sourceFtoi((r2).wwww));r2.w=nativeValue49.w;
vec4 nativeValue50=fma((r0).wwww,uintBitsToFloat(uvec4(0x2f400000u,0x00000000u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0xbe800000u,0x00000000u,0x00000000u,0x00000000u)));r4.xyz=nativeValue50.xyz;
vec4 nativeValue51=((r4).zzxx)*(-((C_cb9[int(floatBitsToInt(r2).w)+32]).zxyx));r5.xyzw=nativeValue51.xyzw;
vec4 nativeValue52=fma(-((r4).zxzz),-((C_cb9[int(floatBitsToInt(r2).w)+32]).yzxy),(r5).xyzx);r6.xyz=nativeValue52.xyz;
vec4 nativeValue53=-((r5).wwww);r6.w=nativeValue53.w;
vec4 nativeValue54=((r4).xyzx)*((C_cb9[int(floatBitsToInt(r2).w)+32]).wwww);r4.xyz=nativeValue54.xyz;
vec4 nativeValue55=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r4.w=nativeValue55.w;
vec4 nativeValue56=((r4).xyzw)+((r6).xyzw);r4.xyzw=nativeValue56.xyzw;
vec4 nativeValue57=((r4).yzxy)*((C_cb9[int(floatBitsToInt(r2).w)+32]).zxyz);r5.xyz=nativeValue57.xyz;
vec4 nativeValue58=fma((C_cb9[int(floatBitsToInt(r2).w)+32]).yzxy,(r4).zxyz,-((r5).xyzx));r5.xyz=nativeValue58.xyz;
vec4 nativeValue59=fma((C_cb9[int(floatBitsToInt(r2).w)+32]).wwww,(r4).xyzx,(r5).xyzx);r4.xyz=nativeValue59.xyz;
vec4 nativeValue60=fma((r4).wwww,(C_cb9[int(floatBitsToInt(r2).w)+32]).xyzx,(r4).xyzx);r4.xyz=nativeValue60.xyz;
vec4 nativeValue61=((r4).xyzx)+((C_cb9[int(floatBitsToInt(r2).w)+0]).xyzx);r4.xyz=nativeValue61.xyz;
vec4 nativeValue62=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue62.z;
vec4 nativeValue63=vec4(floatBitsToUint((r0).zzzz));r0.z=nativeValue63.z;
vec4 nativeValue64=((r0).zzzz)*(uintBitsToFloat(uvec4(0x30c90fdbu,0x30c90fdbu,0x30c90fdbu,0x30c90fdbu)));r0.z=nativeValue64.z;
vec4 nativeAngle65=(r0).zzzz;
vec4 nativeValue65=sin(nativeAngle65);r5.x=nativeValue65.x;
vec4 nativeValue66=cos(nativeAngle65);r6.x=nativeValue66.x;
vec4 nativeValue67=((r5).xxxx)*(uintBitsToFloat(uvec4(0x3c23d70au,0x3c23d70au,0x3c23d70au,0x3c23d70au)));r5.y=nativeValue67.y;
vec4 nativeValue68=((r6).xxxx)*(uintBitsToFloat(uvec4(0x3c23d70au,0x3c23d70au,0x3c23d70au,0x3c23d70au)));r5.z=nativeValue68.z;
vec4 nativeValue69=vec4(dot(((r5).yzyy).xy,((r5).yzyy).xy));r0.z=nativeValue69.z;
vec4 nativeValue70=sqrt((r0).zzzz);r0.z=nativeValue70.z;
vec4 nativeValue71=sourceMax((r0).zzzz,uintBitsToFloat(uvec4(0x38d1b717u,0x38d1b717u,0x38d1b717u,0x38d1b717u)));r0.z=nativeValue71.z;
vec4 nativeValue72=((r5).yyyz)/((r0).zzzz);r0.zw=nativeValue72.zw;
vec4 nativeValue73=((r2).xxxx)*((r0).zzwz);r2.yz=nativeValue73.yz;
vec4 nativeValue74=((r2).xyzx)*(uintBitsToFloat(uvec4(0xbefffc00u,0x3f5db4ffu,0x3f5db4ffu,0x00000000u)));r2.xyz=nativeValue74.xyz;
vec4 nativeValue75=((C_cb9[int(floatBitsToInt(r0).y)+0]).zxyz)*((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy);r6.xyz=nativeValue75.xyz;
vec4 nativeValue76=fma((C_cb9[int(floatBitsToInt(r0).y)+0]).yzxy,(C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz,-((r6).xyzx));r6.xyz=nativeValue76.xyz;
vec4 nativeValue77=vec4(dot(((C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx).xyz,((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx).xyz));r0.z=nativeValue77.z;
vec4 nativeValue78=-((r0).zzzz);r6.w=nativeValue78.w;
vec4 nativeValue79=(C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx;r7.xyz=nativeValue79.xyz;
vec4 nativeValue80=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r7.w=nativeValue80.w;
vec4 nativeValue81=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r7).xyzw,(r6).xyzw);r6.xyzw=nativeValue81.xyzw;
vec4 nativeValue82=((r6).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz));r7.xyz=nativeValue82.xyz;
vec4 nativeValue83=fma(-((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy),(r6).zxyz,-((r7).xyzx));r7.xyz=nativeValue83.xyz;
vec4 nativeValue84=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r6).xyzx,(r7).xyzx);r6.xyz=nativeValue84.xyz;
vec4 nativeValue85=fma((r6).wwww,-((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx),(r6).xyzx);r6.xyz=nativeValue85.xyz;
vec4 nativeValue86=((C_cb9[int(floatBitsToInt(r2).w)+32]).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz));r7.xyz=nativeValue86.xyz;
vec4 nativeValue87=fma(-((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy),(C_cb9[int(floatBitsToInt(r2).w)+32]).zxyz,-((r7).xyzx));r7.xyz=nativeValue87.xyz;
vec4 nativeValue88=vec4(dot((-((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx)).xyz,((C_cb9[int(floatBitsToInt(r2).w)+32]).xyzx).xyz));r0.z=nativeValue88.z;
vec4 nativeValue89=-((r0).zzzz);r8.w=nativeValue89.w;
vec4 nativeValue90=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(C_cb9[int(floatBitsToInt(r2).w)+32]).xyzx,(r7).xyzx);r8.xyz=nativeValue90.xyz;
vec4 nativeValue91=(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x3f800000u)))*((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzw);r7.xyzw=nativeValue91.xyzw;
vec4 nativeValue92=fma((C_cb9[int(floatBitsToInt(r2).w)+32]).wwww,(r7).xyzw,(r8).xyzw);r7.xyzw=nativeValue92.xyzw;
vec4 nativeValue93=((r4).zxyz)*((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy);r8.xyz=nativeValue93.xyz;
vec4 nativeValue94=fma((r4).yzxy,(C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz,-((r8).xyzx));r8.xyz=nativeValue94.xyz;
vec4 nativeValue95=vec4(dot(((r4).xyzx).xyz,((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx).xyz));r0.z=nativeValue95.z;
vec4 nativeValue96=-((r0).zzzz);r8.w=nativeValue96.w;
vec4 nativeValue97=((r4).xyzx)*((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww);r4.xyz=nativeValue97.xyz;
vec4 nativeValue98=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r4.w=nativeValue98.w;
vec4 nativeValue99=((r4).xyzw)+((r8).xyzw);r4.xyzw=nativeValue99.xyzw;
vec4 nativeValue100=((r4).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz));r8.xyz=nativeValue100.xyz;
vec4 nativeValue101=fma(-((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy),(r4).zxyz,-((r8).xyzx));r8.xyz=nativeValue101.xyz;
vec4 nativeValue102=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r4).xyzx,(r8).xyzx);r4.xyz=nativeValue102.xyz;
vec4 nativeValue103=fma((r4).wwww,-((C_cb9[int(floatBitsToInt(r0).y)+32]).xxyz),(r4).xxyz);r0.yzw=nativeValue103.yzw;
vec4 nativeValue104=((r0).yyzw)+(-((r6).xxyz));r0.yzw=nativeValue104.yzw;
vec4 nativeValue105=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r5.xw=nativeValue105.xw;
vec4 nativeValue106=((r5).zwyz)*(-((r7).yzxy));r4.xyz=nativeValue106.xyz;
vec4 nativeValue107=fma((r5).yzwy,-((r7).zxyz),-((r4).xyzx));r4.xyz=nativeValue107.xyz;
vec4 nativeValue108=vec4(dot(((r5).yzyy).xy,(-((r7).yzyy)).xy));r2.w=nativeValue108.w;
vec4 nativeValue109=-((r2).wwww);r4.w=nativeValue109.w;
vec4 nativeValue110=fma((r7).wwww,(r5).xyzw,(r4).xyzw);r4.xyzw=nativeValue110.xyzw;
vec4 nativeValue111=((r4).yzxy)*((r7).zxyz);r5.xyz=nativeValue111.xyz;
vec4 nativeValue112=fma((r7).yzxy,(r4).zxyz,-((r5).xyzx));r5.xyz=nativeValue112.xyz;
vec4 nativeValue113=fma((r7).wwww,(r4).xyzx,(r5).xyzx);r4.xyz=nativeValue113.xyz;
vec4 nativeValue114=fma((r4).wwww,(r7).xyzx,(r4).xyzx);r4.xyz=nativeValue114.xyz;
vec4 nativeValue115=((r0).yzwy)+((r4).xyzx);r4.xyz=nativeValue115.xyz;
vec4 nativeValue116=((r2).zzxy)*(-((r7).yyzx));r0.yzw=nativeValue116.yzw;
vec4 nativeValue117=fma((r2).yzxy,-((r7).zxyz),-((r0).yzwy));r5.xyz=nativeValue117.xyz;
vec4 nativeValue118=vec4(dot(((r2).xyzx).xyz,(-((r7).xyzx)).xyz));r0.y=nativeValue118.y;
vec4 nativeValue119=-((r0).yyyy);r5.w=nativeValue119.w;
vec4 nativeValue120=((r2).xyzx)*((r7).wwww);r2.xyz=nativeValue120.xyz;
vec4 nativeValue121=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.w=nativeValue121.w;
vec4 nativeValue122=((r2).xyzw)+((r5).xyzw);r2.xyzw=nativeValue122.xyzw;
vec4 nativeValue123=((r2).yyzx)*((r7).zzxy);r0.yzw=nativeValue123.yzw;
vec4 nativeValue124=fma((r7).yyzx,(r2).zzxy,-((r0).yyzw));r0.yzw=nativeValue124.yzw;
vec4 nativeValue125=fma((r7).wwww,(r2).xxyz,(r0).yyzw);r0.yzw=nativeValue125.yzw;
vec4 nativeValue126=fma((r2).wwww,(r7).xyzx,(r0).yzwy);r2.xyz=nativeValue126.xyz;
vec4 nativeValue127=uintBitsToFloat((floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx))<<(floatBitsToUint(uintBitsToFloat(uvec4(0x00000002u,0x00000002u,0x00000002u,0x00000002u)))&uvec4(31u)));r0.y=nativeValue127.y;
vec4 nativeValue128=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint((r0).xxxx)));r0.x=nativeValue128.x;
vec4 nativeValue129=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.w=nativeValue129.w;
uint nativeUavAddress130=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress130<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress130]=(r2).xyzw;
vec4 nativeValue131=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000001u,0x00000002u,0x00000003u)))));r0.yzw=nativeValue131.yzw;
vec4 nativeValue132=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r4.w=nativeValue132.w;
uint nativeUavAddress133=(floatBitsToUint((r0).yyyy)).x;
if(nativeUavAddress133<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress133]=(r4).xyzw;
vec4 nativeValue134=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.x=nativeValue134.x;
uint nativeUavAddress135=(floatBitsToUint((r0).zzzz)).x;
if(nativeUavAddress135<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress135]=(r1).xyzw;
vec4 nativeValue136=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r3.w=nativeValue136.w;
uint nativeUavAddress137=(floatBitsToUint((r0).wwww)).x;
if(nativeUavAddress137<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress137]=(r3).xzww;
}
return;
}

void main(){d2SourceCompute();}
