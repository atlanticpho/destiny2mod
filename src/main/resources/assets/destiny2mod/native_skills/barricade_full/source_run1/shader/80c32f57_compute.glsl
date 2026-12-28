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
vec4 nativeValue10=((r0).zzzz)+((C_cb0[19]).xxxx);r1.z=nativeValue10.z;
vec4 nativeValue11=((r1).zzzz)+((C_cb0[21]).xxxx);r0.z=nativeValue11.z;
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
vec4 nativeValue26=((r2).xxxx)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r3.y=nativeValue26.y;
vec4 nativeValue27=fma((r2).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x2f4923f6u,0xaf9b6e1eu,0xaf71cbdeu)),uintBitsToFloat(uvec4(0x00000000u,0xbf1247cbu,0x3f800008u,0x3c13ff26u)));r2.yzw=nativeValue27.yzw;
vec4 nativeValue28=((r3).yyyy)*((r3).yyyy);r4.x=nativeValue28.x;
vec4 nativeValue29=fma((r2).yyyy,(r4).xxxx,(r2).zzzz);r2.y=nativeValue29.y;
vec4 nativeValue30=uintBitsToFloat(uvec4(greaterThanEqual((r2).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x458637bdu,0x4f800000u))))*0xffffffffu);r4.yzw=nativeValue30.yzw;
vec4 nativeValue31=uintBitsToFloat((floatBitsToUint((r4).yyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r4.yzw=nativeValue31.yzw;
vec4 nativeValue32=((r4).zzwz)+((r4).yyzy);r4.yz=nativeValue32.yz;
vec4 nativeValue33=((r4).yyzy)+(uintBitsToFloat(uvec4(0x00000000u,0x358637bdu,0x358637bdu,0x00000000u)));r4.yz=nativeValue33.yz;
vec4 nativeValue34=((r4).yyzy)*(uintBitsToFloat(uvec4(0x00000000u,0x3f000000u,0x3f000000u,0x00000000u)));r4.yz=nativeValue34.yz;
vec4 nativeValue35=fract((r4).yzyy);r5.xy=nativeValue35.xy;
vec4 nativeValue36=((r2).yyyy)*((r5).yyyy);r5.z=nativeValue36.z;
vec4 nativeValue37=((r5).xxzx)+((r5).xxzx);r2.yz=nativeValue37.yz;
vec4 nativeValue38=sourceSat(((r2).zzzz)+((r2).yyyy));r2.y=nativeValue38.y;
vec4 nativeValue39=fma((r2).yyyy,uintBitsToFloat(uvec4(0xbe4cccccu,0xbe4cccccu,0xbe4cccccu,0xbe4cccccu)),uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r2.y=nativeValue39.y;
vec4 nativeValue40=((r0).wwww)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r3.x=nativeValue40.x;
vec4 nativeValue41=fma((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x2f06f21fu,0x3079e79fu,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0xc039e79fu,0x00000000u)));r4.yz=nativeValue41.yz;
vec4 nativeValue42=uintBitsToFloat(uvec4(greaterThanEqual((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x4f5c28f6u,0x4f800000u,0x00000000u))))*0xffffffffu);r5.xyz=nativeValue42.xyz;
vec4 nativeValue43=uintBitsToFloat((floatBitsToUint((r5).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r5.xyz=nativeValue43.xyz;
vec4 nativeValue44=((r5).yzyy)+((r5).xyxx);r5.xy=nativeValue44.xy;
vec4 nativeValue45=((r5).xyxx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x00000000u,0x00000000u)));r5.xy=nativeValue45.xy;
vec4 nativeValue46=((r5).xyxx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x00000000u,0x00000000u)));r5.xy=nativeValue46.xy;
vec4 nativeValue47=fract((r5).xyxx);r5.xy=nativeValue47.xy;
vec4 nativeValue48=((r4).yyzy)*((r5).xxyx);r4.yz=nativeValue48.yz;
vec4 nativeValue49=((r4).yyzy)*(uintBitsToFloat(uvec4(0x00000000u,0x40000000u,0x40000000u,0x00000000u)));r4.yz=nativeValue49.yz;
vec4 nativeValue50=((r4).zzzz)+((r4).yyyy);r2.z=nativeValue50.z;
vec4 nativeValue51=sourceSat(((r2).zzzz)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu))));r2.z=nativeValue51.z;
vec4 nativeValue52=fma((r2).zzzz,uintBitsToFloat(uvec4(0x3fc00000u,0x3fc00000u,0x3fc00000u,0x3fc00000u)),uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r1.w=nativeValue52.w;
vec4 nativeValue53=(uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)))+((C_cb10[0]).xxxx);r2.z=nativeValue53.z;
vec4 nativeValue54=intBitsToFloat(sourceFtoi((r2).zzzz));r2.z=nativeValue54.z;
vec4 nativeValue55=fma((r2).xxxx,uintBitsToFloat(uvec4(0xad8420f7u,0xad8420f7u,0xad8420f7u,0xad8420f7u)),uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r2.x=nativeValue55.x;
vec4 nativeValue56=fma((r2).wwww,(r4).xxxx,(r2).xxxx);r2.x=nativeValue56.x;
vec4 nativeValue57=sourceMin((r2).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r2.x=nativeValue57.x;
vec4 nativeValue58=fma((r2).xxxx,uintBitsToFloat(uvec4(0x3e800000u,0x00000000u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0xbe800000u,0x00000000u,0x00000000u,0x00000000u)));r4.xyz=nativeValue58.xyz;
vec4 nativeValue59=((r4).zzxx)*(-((C_cb9[int(floatBitsToInt(r2).z)+32]).zxyx));r5.xyzw=nativeValue59.xyzw;
vec4 nativeValue60=fma(-((r4).zxzz),-((C_cb9[int(floatBitsToInt(r2).z)+32]).yzxy),(r5).xyzx);r6.xyz=nativeValue60.xyz;
vec4 nativeValue61=-((r5).wwww);r6.w=nativeValue61.w;
vec4 nativeValue62=((r4).xyzx)*((C_cb9[int(floatBitsToInt(r2).z)+32]).wwww);r4.xyz=nativeValue62.xyz;
vec4 nativeValue63=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r4.w=nativeValue63.w;
vec4 nativeValue64=((r4).xyzw)+((r6).xyzw);r4.xyzw=nativeValue64.xyzw;
vec4 nativeValue65=((r4).yzxy)*((C_cb9[int(floatBitsToInt(r2).z)+32]).zxyz);r5.xyz=nativeValue65.xyz;
vec4 nativeValue66=fma((C_cb9[int(floatBitsToInt(r2).z)+32]).yzxy,(r4).zxyz,-((r5).xyzx));r5.xyz=nativeValue66.xyz;
vec4 nativeValue67=fma((C_cb9[int(floatBitsToInt(r2).z)+32]).wwww,(r4).xyzx,(r5).xyzx);r4.xyz=nativeValue67.xyz;
vec4 nativeValue68=fma((r4).wwww,(C_cb9[int(floatBitsToInt(r2).z)+32]).xyzx,(r4).xyzx);r4.xyz=nativeValue68.xyz;
vec4 nativeValue69=((r4).xyzx)+((C_cb9[int(floatBitsToInt(r2).z)+0]).xyzx);r4.xyz=nativeValue69.xyz;
vec4 nativeValue70=fma((r0).wwww,uintBitsToFloat(uvec4(0x2ed44ae8u,0x30466666u,0x2f09d8a5u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0xbf8ced91u,0x3eec4eb5u,0x00000000u)));r5.xyz=nativeValue70.xyz;
vec4 nativeValue71=uintBitsToFloat(uvec4(greaterThanEqual((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x4ed1eb85u,0x4f1c28f6u,0x4f800000u))))*0xffffffffu);r6.xyzw=nativeValue71.xyzw;
vec4 nativeValue72=uintBitsToFloat((floatBitsToUint((r6).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r6.xyzw=nativeValue72.xyzw;
vec4 nativeValue73=((r6).yzwy)+((r6).xyzx);r6.xyz=nativeValue73.xyz;
vec4 nativeValue74=((r6).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r6.xyz=nativeValue74.xyz;
vec4 nativeValue75=((r6).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r6.xyz=nativeValue75.xyz;
vec4 nativeValue76=fract((r6).xyzx);r6.xyz=nativeValue76.xyz;
vec4 nativeValue77=((r5).xyzx)*((r6).xyzx);r5.xyz=nativeValue77.xyz;
vec4 nativeValue78=((r5).xxxy)+((r5).xxxy);r2.xw=nativeValue78.xw;
vec4 nativeValue79=((r2).wwww)+((r2).xxxx);r0.w=nativeValue79.w;
vec4 nativeValue80=sourceSat(fma((r5).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r0).wwww));r0.w=nativeValue80.w;
vec4 nativeValue81=fma((r0).wwww,uintBitsToFloat(uvec4(0x3f0147aeu,0x3f0147aeu,0x3f0147aeu,0x3f0147aeu)),uintBitsToFloat(uvec4(0xbe828f5cu,0xbe828f5cu,0xbe828f5cu,0xbe828f5cu)));r1.x=nativeValue81.x;
vec4 nativeValue82=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue82.z;
vec4 nativeValue83=vec4(floatBitsToUint((r0).zzzz));r0.z=nativeValue83.z;
vec4 nativeValue84=((r0).zzzz)*(uintBitsToFloat(uvec4(0x30c90fdbu,0x30c90fdbu,0x30c90fdbu,0x30c90fdbu)));r0.z=nativeValue84.z;
vec4 nativeAngle85=(r0).zzzz;
vec4 nativeValue85=sin(nativeAngle85);r2.x=nativeValue85.x;
vec4 nativeValue86=cos(nativeAngle85);r5.x=nativeValue86.x;
vec4 nativeValue87=((r2).yyyy)*((r2).xxxx);r5.y=nativeValue87.y;
vec4 nativeValue88=((r2).yyyy)*((r5).xxxx);r5.z=nativeValue88.z;
vec4 nativeValue89=((r5).yyzy)*(uintBitsToFloat(uvec4(0x00000000u,0x3f400000u,0x3fd9999au,0x00000000u)));r5.yz=nativeValue89.yz;
vec4 nativeValue90=vec4(dot(((r5).yzyy).xy,((r5).yzyy).xy));r0.z=nativeValue90.z;
vec4 nativeValue91=sqrt((r0).zzzz);r0.z=nativeValue91.z;
vec4 nativeValue92=sourceMax((r0).zzzz,uintBitsToFloat(uvec4(0x38d1b717u,0x38d1b717u,0x38d1b717u,0x38d1b717u)));r0.z=nativeValue92.z;
vec4 nativeValue93=((r5).yyyz)/((r0).zzzz);r0.zw=nativeValue93.zw;
vec4 nativeValue94=((r0).zzwz)*((C_cb0[4]).yyyy);r6.yz=nativeValue94.yz;
vec4 nativeValue95=(C_cb0[4]).yyyy;r6.x=nativeValue95.x;
vec4 nativeValue96=((r6).xyxz)*(uintBitsToFloat(uvec4(0xbefffffdu,0x3f5db3d8u,0x00000000u,0x3f5db3d8u)));r2.xyw=nativeValue96.xyw;
vec4 nativeValue97=((C_cb9[int(floatBitsToInt(r0).y)+0]).zxyz)*((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy);r6.xyz=nativeValue97.xyz;
vec4 nativeValue98=fma((C_cb9[int(floatBitsToInt(r0).y)+0]).yzxy,(C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz,-((r6).xyzx));r6.xyz=nativeValue98.xyz;
vec4 nativeValue99=vec4(dot(((C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx).xyz,((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx).xyz));r0.z=nativeValue99.z;
vec4 nativeValue100=-((r0).zzzz);r6.w=nativeValue100.w;
vec4 nativeValue101=(C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx;r7.xyz=nativeValue101.xyz;
vec4 nativeValue102=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r7.w=nativeValue102.w;
vec4 nativeValue103=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r7).xyzw,(r6).xyzw);r6.xyzw=nativeValue103.xyzw;
vec4 nativeValue104=((r6).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz));r7.xyz=nativeValue104.xyz;
vec4 nativeValue105=fma(-((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy),(r6).zxyz,-((r7).xyzx));r7.xyz=nativeValue105.xyz;
vec4 nativeValue106=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r6).xyzx,(r7).xyzx);r6.xyz=nativeValue106.xyz;
vec4 nativeValue107=fma((r6).wwww,-((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx),(r6).xyzx);r6.xyz=nativeValue107.xyz;
vec4 nativeValue108=((C_cb9[int(floatBitsToInt(r2).z)+32]).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz));r7.xyz=nativeValue108.xyz;
vec4 nativeValue109=fma(-((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy),(C_cb9[int(floatBitsToInt(r2).z)+32]).zxyz,-((r7).xyzx));r7.xyz=nativeValue109.xyz;
vec4 nativeValue110=vec4(dot((-((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx)).xyz,((C_cb9[int(floatBitsToInt(r2).z)+32]).xyzx).xyz));r0.z=nativeValue110.z;
vec4 nativeValue111=-((r0).zzzz);r8.w=nativeValue111.w;
vec4 nativeValue112=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(C_cb9[int(floatBitsToInt(r2).z)+32]).xyzx,(r7).xyzx);r8.xyz=nativeValue112.xyz;
vec4 nativeValue113=(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x3f800000u)))*((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzw);r7.xyzw=nativeValue113.xyzw;
vec4 nativeValue114=fma((C_cb9[int(floatBitsToInt(r2).z)+32]).wwww,(r7).xyzw,(r8).xyzw);r7.xyzw=nativeValue114.xyzw;
vec4 nativeValue115=((r4).zxyz)*((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy);r8.xyz=nativeValue115.xyz;
vec4 nativeValue116=fma((r4).yzxy,(C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz,-((r8).xyzx));r8.xyz=nativeValue116.xyz;
vec4 nativeValue117=vec4(dot(((r4).xyzx).xyz,((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx).xyz));r0.z=nativeValue117.z;
vec4 nativeValue118=-((r0).zzzz);r8.w=nativeValue118.w;
vec4 nativeValue119=((r4).xyzx)*((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww);r4.xyz=nativeValue119.xyz;
vec4 nativeValue120=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r4.w=nativeValue120.w;
vec4 nativeValue121=((r4).xyzw)+((r8).xyzw);r4.xyzw=nativeValue121.xyzw;
vec4 nativeValue122=((r4).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz));r8.xyz=nativeValue122.xyz;
vec4 nativeValue123=fma(-((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy),(r4).zxyz,-((r8).xyzx));r8.xyz=nativeValue123.xyz;
vec4 nativeValue124=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r4).xyzx,(r8).xyzx);r4.xyz=nativeValue124.xyz;
vec4 nativeValue125=fma((r4).wwww,-((C_cb9[int(floatBitsToInt(r0).y)+32]).xxyz),(r4).xxyz);r0.yzw=nativeValue125.yzw;
vec4 nativeValue126=((r0).yyzw)+(-((r6).xxyz));r0.yzw=nativeValue126.yzw;
vec4 nativeValue127=((r5).yzyy)*(-((r7).zxzz));r4.xy=nativeValue127.xy;
vec4 nativeValue128=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r4.z=nativeValue128.z;
vec4 nativeValue129=((r5).zzyz)*(-((r7).yyxy));r6.xz=nativeValue129.xz;
vec4 nativeValue130=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r6.y=nativeValue130.y;
vec4 nativeValue131=((r4).xyzx)+(-((r6).xyzx));r4.xyz=nativeValue131.xyz;
vec4 nativeValue132=vec4(dot(((r5).yzyy).xy,(-((r7).yzyy)).xy));r2.z=nativeValue132.z;
vec4 nativeValue133=-((r2).zzzz);r4.w=nativeValue133.w;
vec4 nativeValue134=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r5.xw=nativeValue134.xw;
vec4 nativeValue135=fma((r7).wwww,(r5).xyzw,(r4).xyzw);r4.xyzw=nativeValue135.xyzw;
vec4 nativeValue136=((r4).yzxy)*((r7).zxyz);r5.xyz=nativeValue136.xyz;
vec4 nativeValue137=fma((r7).yzxy,(r4).zxyz,-((r5).xyzx));r5.xyz=nativeValue137.xyz;
vec4 nativeValue138=fma((r7).wwww,(r4).xyzx,(r5).xyzx);r4.xyz=nativeValue138.xyz;
vec4 nativeValue139=fma((r4).wwww,(r7).xyzx,(r4).xyzx);r4.xyz=nativeValue139.xyz;
vec4 nativeValue140=((r0).yzwy)+((r4).xyzx);r4.xyz=nativeValue140.xyz;
vec4 nativeValue141=((r2).wwxy)*(-((r7).yyzx));r0.yzw=nativeValue141.yzw;
vec4 nativeValue142=fma((r2).ywxy,-((r7).zxyz),-((r0).yzwy));r5.xyz=nativeValue142.xyz;
vec4 nativeValue143=vec4(dot(((r2).xywx).xyz,(-((r7).xyzx)).xyz));r0.y=nativeValue143.y;
vec4 nativeValue144=-((r0).yyyy);r5.w=nativeValue144.w;
vec4 nativeValue145=((r2).xywx)*((r7).wwww);r2.xyz=nativeValue145.xyz;
vec4 nativeValue146=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.w=nativeValue146.w;
vec4 nativeValue147=((r2).xyzw)+((r5).xyzw);r2.xyzw=nativeValue147.xyzw;
vec4 nativeValue148=((r2).yyzx)*((r7).zzxy);r0.yzw=nativeValue148.yzw;
vec4 nativeValue149=fma((r7).yyzx,(r2).zzxy,-((r0).yyzw));r0.yzw=nativeValue149.yzw;
vec4 nativeValue150=fma((r7).wwww,(r2).xxyz,(r0).yyzw);r0.yzw=nativeValue150.yzw;
vec4 nativeValue151=fma((r2).wwww,(r7).xyzx,(r0).yzwy);r2.xyz=nativeValue151.xyz;
vec4 nativeValue152=uintBitsToFloat((floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx))<<(floatBitsToUint(uintBitsToFloat(uvec4(0x00000002u,0x00000002u,0x00000002u,0x00000002u)))&uvec4(31u)));r0.y=nativeValue152.y;
vec4 nativeValue153=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint((r0).xxxx)));r0.x=nativeValue153.x;
vec4 nativeValue154=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.w=nativeValue154.w;
uint nativeUavAddress155=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress155<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress155]=(r2).xyzw;
vec4 nativeValue156=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000001u,0x00000002u,0x00000003u)))));r0.yzw=nativeValue156.yzw;
vec4 nativeValue157=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r4.w=nativeValue157.w;
uint nativeUavAddress158=(floatBitsToUint((r0).yyyy)).x;
if(nativeUavAddress158<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress158]=(r4).xyzw;
vec4 nativeValue159=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.y=nativeValue159.y;
uint nativeUavAddress160=(floatBitsToUint((r0).zzzz)).x;
if(nativeUavAddress160<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress160]=(r1).xyzw;
vec4 nativeValue161=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r3.zw=nativeValue161.zw;
uint nativeUavAddress162=(floatBitsToUint((r0).wwww)).x;
if(nativeUavAddress162<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress162]=(r3).xyzw;
}
return;
}

void main(){d2SourceCompute();}
