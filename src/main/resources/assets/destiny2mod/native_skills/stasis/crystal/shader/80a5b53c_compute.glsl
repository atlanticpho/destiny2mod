#version 430
layout(local_size_x=64,local_size_y=1,local_size_z=1)in;
uniform vec4 C_cb0[92];
uniform vec4 C_cb12[8];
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
vec4 r0,r1,r2,r3,r4,r5,r6;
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
vec4 nativeValue26=((r2).xxxx)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r1.w=nativeValue26.w;
vec4 nativeValue27=fma((r2).xxxx,uintBitsToFloat(uvec4(0xb188e068u,0xb232b693u,0x3222b575u,0x30ef9090u)),uintBitsToFloat(uvec4(0x4134326du,0x423bc5b8u,0xc2a11b0eu,0xc1643788u)));r3.xyzw=nativeValue27.xyzw;
vec4 nativeValue28=fma((r2).xxxx,uintBitsToFloat(uvec4(0x2cae4d1au,0xb1579cdau,0x32480457u,0x30c22c91u)),uintBitsToFloat(uvec4(0x00000000u,0x3fcb22afu,0xc10f2cf8u,0x3f35907eu)));r4.xyzw=nativeValue28.xyzw;
vec4 nativeValue29=fma((r3).xyzw,(r1).wwww,(r4).xyzw);r3.xyzw=nativeValue29.xyzw;
vec4 nativeValue30=uintBitsToFloat(uvec4(greaterThanEqual((r2).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x4e8f5c29u,0x4efe4b23u,0x4f35c28fu))))*0xffffffffu);r4.xyzw=nativeValue30.xyzw;
vec4 nativeValue31=uintBitsToFloat((floatBitsToUint((r4).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r4.xyzw=nativeValue31.xyzw;
vec4 nativeValue32=((r4).yyzw)+((r4).xxyz);r2.yzw=nativeValue32.yzw;
vec4 nativeValue33=((r2).yyzw)+(uintBitsToFloat(uvec4(0x00000000u,0x358637bdu,0x358637bdu,0x358637bdu)));r2.yzw=nativeValue33.yzw;
vec4 nativeValue34=((r2).yyzw)*(uintBitsToFloat(uvec4(0x00000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r2.yzw=nativeValue34.yzw;
vec4 nativeValue35=fract((r2).yyzw);r2.yzw=nativeValue35.yzw;
vec4 nativeValue36=((r3).xxyz)*((r2).yyzw);r2.yzw=nativeValue36.yzw;
vec4 nativeValue37=uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u));r3.x=nativeValue37.x;
vec4 nativeValue38=((r2).yyzy)*((r3).xxxx);r2.yz=nativeValue38.yz;
vec4 nativeValue39=((r2).zzzz)+((r2).yyyy);r2.y=nativeValue39.y;
vec4 nativeValue40=fma((r3).xxxx,(r2).wwww,(r2).yyyy);r2.y=nativeValue40.y;
vec4 nativeValue41=sourceSat(fma((r3).wwww,(r4).wwww,(r2).yyyy));r2.y=nativeValue41.y;
vec4 nativeValue42=fma((r2).yyyy,uintBitsToFloat(uvec4(0x41a00000u,0x41a00000u,0x41a00000u,0x41a00000u)),uintBitsToFloat(uvec4(0x41200000u,0x41200000u,0x41200000u,0x41200000u)));r2.y=nativeValue42.y;
vec4 nativeValue43=uintBitsToFloat(uvec4(greaterThanEqual((r2).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x4f000000u,0x4f800000u,0x00000000u))))*0xffffffffu);r3.xyz=nativeValue43.xyz;
vec4 nativeValue44=uintBitsToFloat((floatBitsToUint((r3).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r3.xyz=nativeValue44.xyz;
vec4 nativeValue45=((r3).yyyz)+((r3).xxxy);r2.zw=nativeValue45.zw;
vec4 nativeValue46=((r2).zzzw)+(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x358637bdu,0x358637bdu)));r2.zw=nativeValue46.zw;
vec4 nativeValue47=((r2).zzzw)*(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f000000u,0x3f000000u)));r2.zw=nativeValue47.zw;
vec4 nativeValue48=fract((r2).zzzw);r2.zw=nativeValue48.zw;
vec4 nativeValue49=((r1).wwww)*((r2).zzzw);r2.zw=nativeValue49.zw;
vec4 nativeValue50=((r2).zzzw)*(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x40000000u,0x40000000u)));r2.zw=nativeValue50.zw;
vec4 nativeValue51=((r2).wwww)+((r2).zzzz);r2.z=nativeValue51.z;
vec4 nativeValue52=((r2).zzzz)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu)));r2.z=nativeValue52.z;
vec4 nativeValue53=sourceMin((r2).zzzz,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r2.z=nativeValue53.z;
vec4 nativeValue54=fma((r2).zzzz,uintBitsToFloat(uvec4(0xc0800000u,0xc0800000u,0xc0800000u,0xc0800000u)),uintBitsToFloat(uvec4(0x42b80000u,0x42b80000u,0x42b80000u,0x42b80000u)));r2.z=nativeValue54.z;
vec4 nativeValue55=((r2).zzzz)*(uintBitsToFloat(uvec4(0x3c8ef998u,0x3c8ef998u,0x3c8ef998u,0x3c8ef998u)));r2.z=nativeValue55.z;
vec4 nativeValue56=fma((r2).xxxx,uintBitsToFloat(uvec4(0xaffafaf8u,0x30029cbbu,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x3f800000u,0xbf853975u,0x00000000u,0x00000000u)));r3.xy=nativeValue56.xy;
vec4 nativeValue57=uintBitsToFloat(uvec4(greaterThanEqual((r2).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x4f028f5cu,0x4f800000u,0x00000000u))))*0xffffffffu);r4.xyz=nativeValue57.xyz;
vec4 nativeValue58=uintBitsToFloat((floatBitsToUint((r4).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r4.xyz=nativeValue58.xyz;
vec4 nativeValue59=((r4).yyyz)+((r4).xxxy);r3.zw=nativeValue59.zw;
vec4 nativeValue60=((r3).zzzw)+(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x358637bdu,0x358637bdu)));r3.zw=nativeValue60.zw;
vec4 nativeValue61=((r3).zzzw)*(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f000000u,0x3f000000u)));r3.zw=nativeValue61.zw;
vec4 nativeValue62=fract((r3).zzzw);r3.zw=nativeValue62.zw;
vec4 nativeValue63=((r3).xyxx)*((r3).zwzz);r3.xy=nativeValue63.xy;
vec4 nativeValue64=((r3).xyxx)*(uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x00000000u,0x00000000u)));r3.xy=nativeValue64.xy;
vec4 nativeValue65=((r3).yyyy)+((r3).xxxx);r2.w=nativeValue65.w;
vec4 nativeValue66=sourceSat(((r2).wwww)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu))));r2.w=nativeValue66.w;
vec4 nativeValue67=fma((r2).wwww,uintBitsToFloat(uvec4(0x3f866666u,0x3f866666u,0x3f866666u,0x3f866666u)),uintBitsToFloat(uvec4(0x3e99999au,0x3e99999au,0x3e99999au,0x3e99999au)));r2.w=nativeValue67.w;
vec4 nativeValue68=((r0).wwww)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r1.z=nativeValue68.z;
vec4 nativeValue69=fma((r0).wwww,uintBitsToFloat(uvec4(0x2eea1c8au,0x30b6b5adu,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0xc096b5adu,0x00000000u,0x00000000u)));r3.xy=nativeValue69.xy;
vec4 nativeValue70=uintBitsToFloat(uvec4(greaterThanEqual((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x4f658bf8u,0x4f800000u,0x00000000u))))*0xffffffffu);r4.xyz=nativeValue70.xyz;
vec4 nativeValue71=uintBitsToFloat((floatBitsToUint((r4).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r4.xyz=nativeValue71.xyz;
vec4 nativeValue72=((r4).yyyz)+((r4).xxxy);r3.zw=nativeValue72.zw;
vec4 nativeValue73=((r3).zzzw)+(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x358637bdu,0x358637bdu)));r3.zw=nativeValue73.zw;
vec4 nativeValue74=((r3).zzzw)*(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f000000u,0x3f000000u)));r3.zw=nativeValue74.zw;
vec4 nativeValue75=fract((r3).zzzw);r3.zw=nativeValue75.zw;
vec4 nativeValue76=((r3).xyxx)*((r3).zwzz);r3.xy=nativeValue76.xy;
vec4 nativeValue77=((r3).xyxx)*(uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x00000000u,0x00000000u)));r3.xy=nativeValue77.xy;
vec4 nativeValue78=((r3).yyyy)+((r3).xxxx);r0.w=nativeValue78.w;
vec4 nativeValue79=sourceSat(((r0).wwww)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu))));r0.w=nativeValue79.w;
vec4 nativeValue80=fma((r0).wwww,uintBitsToFloat(uvec4(0x3e99999au,0x3e99999au,0x3e99999au,0x3e99999au)),uintBitsToFloat(uvec4(0x3f333333u,0x3f333333u,0x3f333333u,0x3f333333u)));r0.w=nativeValue80.w;
vec4 nativeValue81=((r0).wwww)*((r2).wwww);r1.y=nativeValue81.y;
vec4 nativeValue82=(uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)))+((C_cb10[0]).xxxx);r0.w=nativeValue82.w;
vec4 nativeValue83=intBitsToFloat(sourceFtoi((r0).wwww));r0.w=nativeValue83.w;
vec4 nativeValue84=fma((r2).xxxx,uintBitsToFloat(uvec4(0x3003e0f8u,0x2e3ab218u,0x301e304du,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0x3ed391f7u,0xbfbc609au,0x00000000u)));r3.xyz=nativeValue84.xyz;
vec4 nativeValue85=uintBitsToFloat(uvec4(greaterThanEqual((r2).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x4e6147aeu,0x4f52c5f4u,0x4f800000u))))*0xffffffffu);r4.xyzw=nativeValue85.xyzw;
vec4 nativeValue86=uintBitsToFloat((floatBitsToUint((r4).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r4.xyzw=nativeValue86.xyzw;
vec4 nativeValue87=((r4).yzwy)+((r4).xyzx);r4.xyz=nativeValue87.xyz;
vec4 nativeValue88=((r4).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r4.xyz=nativeValue88.xyz;
vec4 nativeValue89=((r4).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r4.xyz=nativeValue89.xyz;
vec4 nativeValue90=fract((r4).xyzx);r4.xyz=nativeValue90.xyz;
vec4 nativeValue91=((r3).xyzx)*((r4).xyzx);r3.xyz=nativeValue91.xyz;
vec4 nativeValue92=((r3).xxxy)+((r3).xxxy);r2.xw=nativeValue92.xw;
vec4 nativeValue93=((r2).wwww)+((r2).xxxx);r2.x=nativeValue93.x;
vec4 nativeValue94=sourceSat(fma((r3).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r2).xxxx));r2.x=nativeValue94.x;
vec4 nativeValue95=fma((r2).xxxx,uintBitsToFloat(uvec4(0x40000000u,0x00000000u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0xbf800000u,0x00000000u,0x00000000u,0x00000000u)));r3.xyz=nativeValue95.xyz;
vec4 nativeValue96=((r3).zzxx)*(-((C_cb9[int(floatBitsToInt(r0).w)+32]).zxyx));r4.xyzw=nativeValue96.xyzw;
vec4 nativeValue97=fma(-((r3).zxzz),-((C_cb9[int(floatBitsToInt(r0).w)+32]).yzxy),(r4).xyzx);r5.xyz=nativeValue97.xyz;
vec4 nativeValue98=-((r4).wwww);r5.w=nativeValue98.w;
vec4 nativeValue99=((r3).xyzx)*((C_cb9[int(floatBitsToInt(r0).w)+32]).wwww);r3.xyz=nativeValue99.xyz;
vec4 nativeValue100=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r3.w=nativeValue100.w;
vec4 nativeValue101=((r3).xyzw)+((r5).xyzw);r3.xyzw=nativeValue101.xyzw;
vec4 nativeValue102=((r3).yzxy)*((C_cb9[int(floatBitsToInt(r0).w)+32]).zxyz);r4.xyz=nativeValue102.xyz;
vec4 nativeValue103=fma((C_cb9[int(floatBitsToInt(r0).w)+32]).yzxy,(r3).zxyz,-((r4).xyzx));r4.xyz=nativeValue103.xyz;
vec4 nativeValue104=fma((C_cb9[int(floatBitsToInt(r0).w)+32]).wwww,(r3).xyzx,(r4).xyzx);r3.xyz=nativeValue104.xyz;
vec4 nativeValue105=fma((r3).wwww,(C_cb9[int(floatBitsToInt(r0).w)+32]).xyzx,(r3).xyzx);r3.xyz=nativeValue105.xyz;
vec4 nativeValue106=((r3).xyzx)+((C_cb9[int(floatBitsToInt(r0).w)+0]).xyzx);r3.xyz=nativeValue106.xyz;
vec4 nativeValue107=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue107.z;
vec4 nativeValue108=vec4(floatBitsToUint((r0).zzzz));r0.z=nativeValue108.z;
vec4 nativeValue109=((r0).zzzz)*(uintBitsToFloat(uvec4(0x30c90fdbu,0x30c90fdbu,0x30c90fdbu,0x30c90fdbu)));r0.z=nativeValue109.z;
vec4 nativeAngle110=(r0).zzzz;
vec4 nativeValue110=sin(nativeAngle110);r2.x=nativeValue110.x;
vec4 nativeValue111=cos(nativeAngle110);r4.x=nativeValue111.x;
vec4 nativeAngle112=(r2).zzzz;
vec4 nativeValue112=sin(nativeAngle112);r5.x=nativeValue112.x;
vec4 nativeValue113=cos(nativeAngle112);r6.x=nativeValue113.x;
vec4 nativeValue114=((r4).xxxx)*((r4).xxxx);r0.z=nativeValue114.z;
vec4 nativeValue115=fma((r2).xxxx,(r2).xxxx,(r0).zzzz);r0.z=nativeValue115.z;
vec4 nativeValue116=sqrt((r0).zzzz);r0.z=nativeValue116.z;
vec4 nativeValue117=sourceMax((r0).zzzz,uintBitsToFloat(uvec4(0x38d1b717u,0x38d1b717u,0x38d1b717u,0x38d1b717u)));r0.z=nativeValue117.z;
vec4 nativeValue118=((r2).xxxx)/((r0).zzzz);r2.z=nativeValue118.z;
vec4 nativeValue119=((r4).xxxx)/((r0).zzzz);r0.z=nativeValue119.z;
vec4 nativeValue120=((r5).xxxx)*((r2).zzzz);r6.y=nativeValue120.y;
vec4 nativeValue121=((r5).xxxx)*((r0).zzzz);r6.z=nativeValue121.z;
vec4 nativeValue122=((r2).yyyy)*((r6).xxyz);r2.yzw=nativeValue122.yzw;
vec4 nativeValue123=((C_cb9[int(floatBitsToInt(r0).y)+0]).zzxy)*((C_cb9[int(floatBitsToInt(r0).y)+32]).yyzx);r4.yzw=nativeValue123.yzw;
vec4 nativeValue124=fma((C_cb9[int(floatBitsToInt(r0).y)+0]).yzxy,(C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz,-((r4).yzwy));r5.xyz=nativeValue124.xyz;
vec4 nativeValue125=vec4(dot(((C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx).xyz,((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx).xyz));r0.z=nativeValue125.z;
vec4 nativeValue126=-((r0).zzzz);r5.w=nativeValue126.w;
vec4 nativeValue127=(C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx;r6.xyz=nativeValue127.xyz;
vec4 nativeValue128=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r6.w=nativeValue128.w;
vec4 nativeValue129=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r6).xyzw,(r5).xyzw);r5.xyzw=nativeValue129.xyzw;
vec4 nativeValue130=((r5).yyzx)*(-((C_cb9[int(floatBitsToInt(r0).y)+32]).zzxy));r4.yzw=nativeValue130.yzw;
vec4 nativeValue131=fma(-((C_cb9[int(floatBitsToInt(r0).y)+32]).yyzx),(r5).zzxy,-((r4).yyzw));r4.yzw=nativeValue131.yzw;
vec4 nativeValue132=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r5).xxyz,(r4).yyzw);r4.yzw=nativeValue132.yzw;
vec4 nativeValue133=fma((r5).wwww,-((C_cb9[int(floatBitsToInt(r0).y)+32]).xxyz),(r4).yyzw);r4.yzw=nativeValue133.yzw;
vec4 nativeValue134=((C_cb9[int(floatBitsToInt(r0).w)+32]).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz));r5.xyz=nativeValue134.xyz;
vec4 nativeValue135=fma(-((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy),(C_cb9[int(floatBitsToInt(r0).w)+32]).zxyz,-((r5).xyzx));r5.xyz=nativeValue135.xyz;
vec4 nativeValue136=vec4(dot((-((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx)).xyz,((C_cb9[int(floatBitsToInt(r0).w)+32]).xyzx).xyz));r0.z=nativeValue136.z;
vec4 nativeValue137=-((r0).zzzz);r6.w=nativeValue137.w;
vec4 nativeValue138=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(C_cb9[int(floatBitsToInt(r0).w)+32]).xyzx,(r5).xyzx);r6.xyz=nativeValue138.xyz;
vec4 nativeValue139=(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x3f800000u)))*((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzw);r5.xyzw=nativeValue139.xyzw;
vec4 nativeValue140=fma((C_cb9[int(floatBitsToInt(r0).w)+32]).wwww,(r5).xyzw,(r6).xyzw);r5.xyzw=nativeValue140.xyzw;
vec4 nativeValue141=((r3).zxyz)*((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy);r6.xyz=nativeValue141.xyz;
vec4 nativeValue142=fma((r3).yzxy,(C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz,-((r6).xyzx));r6.xyz=nativeValue142.xyz;
vec4 nativeValue143=vec4(dot(((r3).xyzx).xyz,((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx).xyz));r0.z=nativeValue143.z;
vec4 nativeValue144=-((r0).zzzz);r6.w=nativeValue144.w;
vec4 nativeValue145=((r3).xyzx)*((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww);r3.xyz=nativeValue145.xyz;
vec4 nativeValue146=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r3.w=nativeValue146.w;
vec4 nativeValue147=((r3).xyzw)+((r6).xyzw);r3.xyzw=nativeValue147.xyzw;
vec4 nativeValue148=((r3).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz));r6.xyz=nativeValue148.xyz;
vec4 nativeValue149=fma(-((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy),(r3).zxyz,-((r6).xyzx));r6.xyz=nativeValue149.xyz;
vec4 nativeValue150=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r3).xyzx,(r6).xyzx);r3.xyz=nativeValue150.xyz;
vec4 nativeValue151=fma((r3).wwww,-((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx),(r3).xyzx);r3.xyz=nativeValue151.xyz;
vec4 nativeValue152=((r3).xyzx)+(-((r4).yzwy));r3.xyz=nativeValue152.xyz;
vec4 nativeValue153=(r2).xxxx;r6.y=nativeValue153.y;
vec4 nativeValue154=(r4).xxxx;r6.z=nativeValue154.z;
vec4 nativeValue155=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r6.xw=nativeValue155.xw;
vec4 nativeValue156=(-((r5).yzxy))*((r6).zwyz);r4.xyz=nativeValue156.xyz;
vec4 nativeValue157=fma((r6).yzwy,-((r5).zxyz),-((r4).xyzx));r4.xyz=nativeValue157.xyz;
vec4 nativeValue158=vec4(dot(((r6).yzyy).xy,(-((r5).yzyy)).xy));r0.z=nativeValue158.z;
vec4 nativeValue159=-((r0).zzzz);r4.w=nativeValue159.w;
vec4 nativeValue160=fma((r5).wwww,(r6).xyzw,(r4).xyzw);r4.xyzw=nativeValue160.xyzw;
vec4 nativeValue161=((r4).yzxy)*((r5).zxyz);r6.xyz=nativeValue161.xyz;
vec4 nativeValue162=fma((r5).yzxy,(r4).zxyz,-((r6).xyzx));r6.xyz=nativeValue162.xyz;
vec4 nativeValue163=fma((r5).wwww,(r4).xyzx,(r6).xyzx);r4.xyz=nativeValue163.xyz;
vec4 nativeValue164=fma((r4).wwww,(r5).xyzx,(r4).xyzx);r4.xyz=nativeValue164.xyz;
vec4 nativeValue165=((r3).xyzx)+((r4).xyzx);r3.xyz=nativeValue165.xyz;
vec4 nativeValue166=((r2).wyzw)*(-((r5).yzxy));r4.xyz=nativeValue166.xyz;
vec4 nativeValue167=fma((r2).zwyz,-((r5).zxyz),-((r4).xyzx));r4.xyz=nativeValue167.xyz;
vec4 nativeValue168=vec4(dot(((r2).yzwy).xyz,(-((r5).xyzx)).xyz));r0.z=nativeValue168.z;
vec4 nativeValue169=-((r0).zzzz);r4.w=nativeValue169.w;
vec4 nativeValue170=((r2).yzwy)*((r5).wwww);r2.xyz=nativeValue170.xyz;
vec4 nativeValue171=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.w=nativeValue171.w;
vec4 nativeValue172=((r2).xyzw)+((r4).xyzw);r2.xyzw=nativeValue172.xyzw;
vec4 nativeValue173=((r2).yzxy)*((r5).zxyz);r4.xyz=nativeValue173.xyz;
vec4 nativeValue174=fma((r5).yzxy,(r2).zxyz,-((r4).xyzx));r4.xyz=nativeValue174.xyz;
vec4 nativeValue175=fma((r5).wwww,(r2).xyzx,(r4).xyzx);r2.xyz=nativeValue175.xyz;
vec4 nativeValue176=fma((r2).wwww,(r5).xyzx,(r2).xyzx);r2.xyz=nativeValue176.xyz;
vec4 nativeValue177=((r3).zxyz)*(-((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy));r4.xyz=nativeValue177.xyz;
vec4 nativeValue178=fma((r3).yzxy,-((C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz),-((r4).xyzx));r4.xyz=nativeValue178.xyz;
vec4 nativeValue179=vec4(dot(((r3).xyzx).xyz,(-((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx)).xyz));r0.z=nativeValue179.z;
vec4 nativeValue180=-((r0).zzzz);r4.w=nativeValue180.w;
vec4 nativeValue181=((r3).xyzx)*((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww);r5.xyz=nativeValue181.xyz;
vec4 nativeValue182=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r5.w=nativeValue182.w;
vec4 nativeValue183=((r4).xyzw)+((r5).xyzw);r4.xyzw=nativeValue183.xyzw;
vec4 nativeValue184=((r4).yzxy)*((C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz);r5.xyz=nativeValue184.xyz;
vec4 nativeValue185=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy,(r4).zxyz,-((r5).xyzx));r5.xyz=nativeValue185.xyz;
vec4 nativeValue186=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r4).xyzx,(r5).xyzx);r4.xyz=nativeValue186.xyz;
vec4 nativeValue187=fma((r4).wwww,(C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx,(r4).xyzx);r4.xyz=nativeValue187.xyz;
vec4 nativeValue188=((r4).xxyz)+((C_cb9[int(floatBitsToInt(r0).y)+0]).xxyz);r0.yzw=nativeValue188.yzw;
vec4 nativeValue189=((r0).yyzw)+(-((C_cb12[7]).xxyz));r0.yzw=nativeValue189.yzw;
vec4 nativeValue190=vec4(dot(((r0).yzwy).xyz,((r0).yzwy).xyz));r0.y=nativeValue190.y;
vec4 nativeValue191=sqrt((r0).yyyy);r4.x=nativeValue191.x;
vec4 nativeValue192=uintBitsToFloat((floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx))<<(floatBitsToUint(uintBitsToFloat(uvec4(0x00000002u,0x00000002u,0x00000002u,0x00000002u)))&uvec4(31u)));r0.y=nativeValue192.y;
vec4 nativeValue193=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint((r0).xxxx)));r0.x=nativeValue193.x;
vec4 nativeValue194=uintBitsToFloat(uvec4(0x47c35000u,0x47c35000u,0x47c35000u,0x47c35000u));r2.w=nativeValue194.w;
uint nativeUavAddress195=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress195<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress195]=(r2).xyzw;
vec4 nativeValue196=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000001u,0x00000002u,0x00000003u)))));r0.yzw=nativeValue196.yzw;
vec4 nativeValue197=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r3.w=nativeValue197.w;
uint nativeUavAddress198=(floatBitsToUint((r0).yyyy)).x;
if(nativeUavAddress198<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress198]=(r3).xyzw;
vec4 nativeValue199=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r4.yzw=nativeValue199.yzw;
uint nativeUavAddress200=(floatBitsToUint((r0).zzzz)).x;
if(nativeUavAddress200<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress200]=(r4).xyzw;
uint nativeUavAddress201=(floatBitsToUint((r0).wwww)).x;
if(nativeUavAddress201<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress201]=(r1).xyzw;
}
return;
}

void main(){d2SourceCompute();}
