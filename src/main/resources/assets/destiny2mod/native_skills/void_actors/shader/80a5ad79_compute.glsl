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
vec4 nativeValue24=((r0).wwww)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r1.w=nativeValue24.w;
vec4 nativeValue25=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue25.z;
vec4 nativeValue26=vec4(floatBitsToUint((r0).zzzz));r0.w=nativeValue26.w;
vec4 nativeValue27=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue27.z;
vec4 nativeValue28=vec4(floatBitsToUint((r0).zzzz));r2.x=nativeValue28.x;
vec4 nativeValue29=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue29.z;
vec4 nativeValue30=vec4(floatBitsToUint((r0).zzzz));r2.y=nativeValue30.y;
vec4 nativeValue31=((r2).xxyx)*(uintBitsToFloat(uvec4(0x00000000u,0x2f800000u,0x2f800000u,0x00000000u)));r3.yz=nativeValue31.yz;
vec4 nativeValue32=((r0).wwww)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r3.x=nativeValue32.x;
vec4 nativeValue33=fma((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x30af8af8u,0x2ed0aa00u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f17ab00u,0x00000000u)));r2.yz=nativeValue33.yz;
vec4 nativeValue34=uintBitsToFloat(uvec4(greaterThanEqual((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x4deeef1cu,0x4f800000u,0x00000000u))))*0xffffffffu);r4.xyz=nativeValue34.xyz;
vec4 nativeValue35=uintBitsToFloat((floatBitsToUint((r4).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r4.xyz=nativeValue35.xyz;
vec4 nativeValue36=((r4).yzyy)+((r4).xyxx);r4.xy=nativeValue36.xy;
vec4 nativeValue37=((r4).xyxx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x00000000u,0x00000000u)));r4.xy=nativeValue37.xy;
vec4 nativeValue38=((r4).xyxx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x00000000u,0x00000000u)));r4.xy=nativeValue38.xy;
vec4 nativeValue39=fract((r4).xyxx);r4.xy=nativeValue39.xy;
vec4 nativeValue40=((r2).yyzy)*((r4).xxyx);r2.yz=nativeValue40.yz;
vec4 nativeValue41=((r2).yyzy)*(uintBitsToFloat(uvec4(0x00000000u,0x40000000u,0x40000000u,0x00000000u)));r2.yz=nativeValue41.yz;
vec4 nativeValue42=((r2).zzzz)+((r2).yyyy);r2.y=nativeValue42.y;
vec4 nativeValue43=((r2).yyyy)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu)));r2.y=nativeValue43.y;
vec4 nativeValue44=sourceMin((r2).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r2.y=nativeValue44.y;
vec4 nativeValue45=fma((r2).yyyy,uintBitsToFloat(uvec4(0xc1a00000u,0xc1a00000u,0xc1a00000u,0xc1a00000u)),uintBitsToFloat(uvec4(0x41f00000u,0x41f00000u,0x41f00000u,0x41f00000u)));r2.y=nativeValue45.y;
vec4 nativeValue46=fma((r0).wwww,uintBitsToFloat(uvec4(0x2ec263d8u,0x30622b63u,0x3911c4f8u,0x2f38f9d3u)),uintBitsToFloat(uvec4(0x00000000u,0xc0222b63u,0xc8842a0eu,0x3e8e0c5bu)));r4.xyzw=nativeValue46.xyzw;
vec4 nativeValue47=uintBitsToFloat(uvec4(greaterThanEqual((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x4f4da73bu,0x4f800000u,0x00000000u))))*0xffffffffu);r5.xyz=nativeValue47.xyz;
vec4 nativeValue48=uintBitsToFloat((floatBitsToUint((r5).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r5.xyz=nativeValue48.xyz;
vec4 nativeValue49=((r5).yyyz)+((r5).xxxy);r2.zw=nativeValue49.zw;
vec4 nativeValue50=((r2).zzzw)+(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x358637bdu,0x358637bdu)));r2.zw=nativeValue50.zw;
vec4 nativeValue51=((r2).zzzw)*(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f000000u,0x3f000000u)));r2.zw=nativeValue51.zw;
vec4 nativeValue52=fract((r2).zzzw);r2.zw=nativeValue52.zw;
vec4 nativeValue53=((r4).xxxy)*((r2).zzzw);r2.zw=nativeValue53.zw;
vec4 nativeValue54=((r2).zzzw)*(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x40000000u,0x40000000u)));r2.zw=nativeValue54.zw;
vec4 nativeValue55=((r2).wwww)+((r2).zzzz);r2.z=nativeValue55.z;
vec4 nativeValue56=sourceSat(((r2).zzzz)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu))));r2.z=nativeValue56.z;
vec4 nativeValue57=fma((r2).zzzz,uintBitsToFloat(uvec4(0xc2480000u,0xc2480000u,0xc2480000u,0xc2480000u)),uintBitsToFloat(uvec4(0x42480000u,0x42480000u,0x42480000u,0x42480000u)));r2.z=nativeValue57.z;
vec4 nativeValue58=((r2).zzzz)*(uintBitsToFloat(uvec4(0x3c8ef998u,0x3c8ef998u,0x3c8ef998u,0x3c8ef998u)));r2.z=nativeValue58.z;
vec4 nativeValue59=uintBitsToFloat(uvec4(greaterThanEqual((r0).wwww,uintBitsToFloat(uvec4(0x4ee81b43u,0x4ee81b65u,0x4f800000u,0x00000000u))))*0xffffffffu);r5.xyz=nativeValue59.xyz;
vec4 nativeValue60=uintBitsToFloat((floatBitsToUint((r5).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r5.xyz=nativeValue60.xyz;
vec4 nativeValue61=((r5).yzyy)+((r5).xyxx);r4.xy=nativeValue61.xy;
vec4 nativeValue62=((r4).xyxx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x00000000u,0x00000000u)));r4.xy=nativeValue62.xy;
vec4 nativeValue63=((r4).xyxx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x00000000u,0x00000000u)));r4.xy=nativeValue63.xy;
vec4 nativeValue64=fract((r4).xyxx);r4.xy=nativeValue64.xy;
vec4 nativeValue65=((r4).zwzz)*((r4).xyxx);r4.xy=nativeValue65.xy;
vec4 nativeValue66=((r4).xyxx)+((r4).xyxx);r4.xy=nativeValue66.xy;
vec4 nativeValue67=sourceSat(((r4).yyyy)+((r4).xxxx));r0.w=nativeValue67.w;
vec4 nativeValue68=fma((r0).wwww,uintBitsToFloat(uvec4(0x3f4cccccu,0x3f4cccccu,0x3f4cccccu,0x3f4cccccu)),uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.z=nativeValue68.z;
vec4 nativeValue69=(uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)))+((C_cb10[0]).xxxx);r0.w=nativeValue69.w;
vec4 nativeValue70=intBitsToFloat(sourceFtoi((r0).wwww));r0.w=nativeValue70.w;
vec4 nativeValue71=fma((r2).xxxx,uintBitsToFloat(uvec4(0x2f7d70a4u,0x2db851ecu,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x3c23d70au,0x3c23d70au,0x00000000u,0x00000000u)));r4.xyz=nativeValue71.xyz;
vec4 nativeValue72=((r4).zzyy)*(-((C_cb9[int(floatBitsToInt(r0).w)+32]).zxyx));r5.xyzw=nativeValue72.xyzw;
vec4 nativeValue73=fma(-((r4).zyzz),-((C_cb9[int(floatBitsToInt(r0).w)+32]).yzxy),(r5).xyzx);r6.xyz=nativeValue73.xyz;
vec4 nativeValue74=-((r5).wwww);r6.w=nativeValue74.w;
vec4 nativeValue75=((r4).yzzy)*((C_cb9[int(floatBitsToInt(r0).w)+32]).wwww);r5.xyz=nativeValue75.xyz;
vec4 nativeValue76=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r5.w=nativeValue76.w;
vec4 nativeValue77=((r5).xyzw)+((r6).xyzw);r5.xyzw=nativeValue77.xyzw;
vec4 nativeValue78=((r5).yyzx)*((C_cb9[int(floatBitsToInt(r0).w)+32]).zzxy);r4.yzw=nativeValue78.yzw;
vec4 nativeValue79=fma((C_cb9[int(floatBitsToInt(r0).w)+32]).yyzx,(r5).zzxy,-((r4).yyzw));r4.yzw=nativeValue79.yzw;
vec4 nativeValue80=fma((C_cb9[int(floatBitsToInt(r0).w)+32]).wwww,(r5).xxyz,(r4).yyzw);r4.yzw=nativeValue80.yzw;
vec4 nativeValue81=fma((r5).wwww,(C_cb9[int(floatBitsToInt(r0).w)+32]).xxyz,(r4).yyzw);r4.yzw=nativeValue81.yzw;
vec4 nativeValue82=((r4).yyzw)+((C_cb9[int(floatBitsToInt(r0).w)+0]).xxyz);r4.yzw=nativeValue82.yzw;
vec4 nativeValue83=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue83.z;
vec4 nativeValue84=vec4(floatBitsToUint((r0).zzzz));r0.z=nativeValue84.z;
vec4 nativeValue85=((r0).zzzz)*(uintBitsToFloat(uvec4(0x30c90fdbu,0x30c90fdbu,0x30c90fdbu,0x30c90fdbu)));r0.z=nativeValue85.z;
vec4 nativeAngle86=(r0).zzzz;
vec4 nativeValue86=sin(nativeAngle86);r2.x=nativeValue86.x;
vec4 nativeValue87=cos(nativeAngle86);r5.x=nativeValue87.x;
vec4 nativeValue88=((r4).xxxx)*((r2).xxxx);r6.y=nativeValue88.y;
vec4 nativeValue89=((r4).xxxx)*((r5).xxxx);r6.z=nativeValue89.z;
vec4 nativeAngle90=(r2).zzzz;
vec4 nativeValue90=sin(nativeAngle90);r2.x=nativeValue90.x;
vec4 nativeValue91=cos(nativeAngle90);r5.x=nativeValue91.x;
vec4 nativeValue92=vec4(dot(((r6).yzyy).xy,((r6).yzyy).xy));r0.z=nativeValue92.z;
vec4 nativeValue93=sqrt((r0).zzzz);r0.z=nativeValue93.z;
vec4 nativeValue94=sourceMax((r0).zzzz,uintBitsToFloat(uvec4(0x38d1b717u,0x38d1b717u,0x38d1b717u,0x38d1b717u)));r0.z=nativeValue94.z;
vec4 nativeValue95=((r6).yyyz)/((r0).zzzz);r2.zw=nativeValue95.zw;
vec4 nativeValue96=((r2).xxxx)*((r2).zzwz);r5.yz=nativeValue96.yz;
vec4 nativeValue97=((r2).yyyy)*((r5).xyzx);r2.xyz=nativeValue97.xyz;
vec4 nativeValue98=((C_cb9[int(floatBitsToInt(r0).y)+0]).zxyz)*((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy);r5.xyz=nativeValue98.xyz;
vec4 nativeValue99=fma((C_cb9[int(floatBitsToInt(r0).y)+0]).yzxy,(C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz,-((r5).xyzx));r5.xyz=nativeValue99.xyz;
vec4 nativeValue100=vec4(dot(((C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx).xyz,((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx).xyz));r0.z=nativeValue100.z;
vec4 nativeValue101=-((r0).zzzz);r5.w=nativeValue101.w;
vec4 nativeValue102=(C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx;r7.xyz=nativeValue102.xyz;
vec4 nativeValue103=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r7.w=nativeValue103.w;
vec4 nativeValue104=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r7).xyzw,(r5).xyzw);r5.xyzw=nativeValue104.xyzw;
vec4 nativeValue105=((r5).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz));r7.xyz=nativeValue105.xyz;
vec4 nativeValue106=fma(-((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy),(r5).zxyz,-((r7).xyzx));r7.xyz=nativeValue106.xyz;
vec4 nativeValue107=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r5).xyzx,(r7).xyzx);r5.xyz=nativeValue107.xyz;
vec4 nativeValue108=fma((r5).wwww,-((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx),(r5).xyzx);r5.xyz=nativeValue108.xyz;
vec4 nativeValue109=((C_cb9[int(floatBitsToInt(r0).w)+32]).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz));r7.xyz=nativeValue109.xyz;
vec4 nativeValue110=fma(-((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy),(C_cb9[int(floatBitsToInt(r0).w)+32]).zxyz,-((r7).xyzx));r7.xyz=nativeValue110.xyz;
vec4 nativeValue111=vec4(dot((-((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx)).xyz,((C_cb9[int(floatBitsToInt(r0).w)+32]).xyzx).xyz));r0.z=nativeValue111.z;
vec4 nativeValue112=-((r0).zzzz);r8.w=nativeValue112.w;
vec4 nativeValue113=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(C_cb9[int(floatBitsToInt(r0).w)+32]).xyzx,(r7).xyzx);r8.xyz=nativeValue113.xyz;
vec4 nativeValue114=(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x3f800000u)))*((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzw);r7.xyzw=nativeValue114.xyzw;
vec4 nativeValue115=fma((C_cb9[int(floatBitsToInt(r0).w)+32]).wwww,(r7).xyzw,(r8).xyzw);r7.xyzw=nativeValue115.xyzw;
vec4 nativeValue116=((r4).wyzw)*((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy);r8.xyz=nativeValue116.xyz;
vec4 nativeValue117=fma((r4).zwyz,(C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz,-((r8).xyzx));r8.xyz=nativeValue117.xyz;
vec4 nativeValue118=vec4(dot(((r4).yzwy).xyz,((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx).xyz));r0.z=nativeValue118.z;
vec4 nativeValue119=-((r0).zzzz);r8.w=nativeValue119.w;
vec4 nativeValue120=((r4).yzwy)*((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww);r4.xyz=nativeValue120.xyz;
vec4 nativeValue121=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r4.w=nativeValue121.w;
vec4 nativeValue122=((r4).xyzw)+((r8).xyzw);r4.xyzw=nativeValue122.xyzw;
vec4 nativeValue123=((r4).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz));r8.xyz=nativeValue123.xyz;
vec4 nativeValue124=fma(-((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy),(r4).zxyz,-((r8).xyzx));r8.xyz=nativeValue124.xyz;
vec4 nativeValue125=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r4).xyzx,(r8).xyzx);r4.xyz=nativeValue125.xyz;
vec4 nativeValue126=fma((r4).wwww,-((C_cb9[int(floatBitsToInt(r0).y)+32]).xxyz),(r4).xxyz);r0.yzw=nativeValue126.yzw;
vec4 nativeValue127=((r0).yyzw)+(-((r5).xxyz));r0.yzw=nativeValue127.yzw;
vec4 nativeValue128=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r6.xw=nativeValue128.xw;
vec4 nativeValue129=((r6).zwyz)*(-((r7).yzxy));r4.xyz=nativeValue129.xyz;
vec4 nativeValue130=fma((r6).yzwy,-((r7).zxyz),-((r4).xyzx));r4.xyz=nativeValue130.xyz;
vec4 nativeValue131=vec4(dot(((r6).yzyy).xy,(-((r7).yzyy)).xy));r2.w=nativeValue131.w;
vec4 nativeValue132=-((r2).wwww);r4.w=nativeValue132.w;
vec4 nativeValue133=fma((r7).wwww,(r6).xyzw,(r4).xyzw);r4.xyzw=nativeValue133.xyzw;
vec4 nativeValue134=((r4).yzxy)*((r7).zxyz);r5.xyz=nativeValue134.xyz;
vec4 nativeValue135=fma((r7).yzxy,(r4).zxyz,-((r5).xyzx));r5.xyz=nativeValue135.xyz;
vec4 nativeValue136=fma((r7).wwww,(r4).xyzx,(r5).xyzx);r4.xyz=nativeValue136.xyz;
vec4 nativeValue137=fma((r4).wwww,(r7).xyzx,(r4).xyzx);r4.xyz=nativeValue137.xyz;
vec4 nativeValue138=((r0).yzwy)+((r4).xyzx);r4.xyz=nativeValue138.xyz;
vec4 nativeValue139=((r2).zzxy)*(-((r7).yyzx));r0.yzw=nativeValue139.yzw;
vec4 nativeValue140=fma((r2).yzxy,-((r7).zxyz),-((r0).yzwy));r5.xyz=nativeValue140.xyz;
vec4 nativeValue141=vec4(dot(((r2).xyzx).xyz,(-((r7).xyzx)).xyz));r0.y=nativeValue141.y;
vec4 nativeValue142=-((r0).yyyy);r5.w=nativeValue142.w;
vec4 nativeValue143=((r2).xyzx)*((r7).wwww);r2.xyz=nativeValue143.xyz;
vec4 nativeValue144=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.w=nativeValue144.w;
vec4 nativeValue145=((r2).xyzw)+((r5).xyzw);r2.xyzw=nativeValue145.xyzw;
vec4 nativeValue146=((r2).yyzx)*((r7).zzxy);r0.yzw=nativeValue146.yzw;
vec4 nativeValue147=fma((r7).yyzx,(r2).zzxy,-((r0).yyzw));r0.yzw=nativeValue147.yzw;
vec4 nativeValue148=fma((r7).wwww,(r2).xxyz,(r0).yyzw);r0.yzw=nativeValue148.yzw;
vec4 nativeValue149=fma((r2).wwww,(r7).xyzx,(r0).yzwy);r2.xyz=nativeValue149.xyz;
vec4 nativeValue150=uintBitsToFloat((floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx))<<(floatBitsToUint(uintBitsToFloat(uvec4(0x00000002u,0x00000002u,0x00000002u,0x00000002u)))&uvec4(31u)));r0.y=nativeValue150.y;
vec4 nativeValue151=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint((r0).xxxx)));r0.x=nativeValue151.x;
vec4 nativeValue152=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.w=nativeValue152.w;
uint nativeUavAddress153=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress153<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress153]=(r2).xyzw;
vec4 nativeValue154=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000001u,0x00000002u,0x00000003u)))));r0.yzw=nativeValue154.yzw;
vec4 nativeValue155=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r4.w=nativeValue155.w;
uint nativeUavAddress156=(floatBitsToUint((r0).yyyy)).x;
if(nativeUavAddress156<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress156]=(r4).xyzw;
vec4 nativeValue157=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.x=nativeValue157.x;
uint nativeUavAddress158=(floatBitsToUint((r0).zzzz)).x;
if(nativeUavAddress158<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress158]=(r1).xyzw;
vec4 nativeValue159=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r3.w=nativeValue159.w;
uint nativeUavAddress160=(floatBitsToUint((r0).wwww)).x;
if(nativeUavAddress160<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress160]=(r3).xyzw;
}
return;
}

void main(){d2SourceCompute();}
