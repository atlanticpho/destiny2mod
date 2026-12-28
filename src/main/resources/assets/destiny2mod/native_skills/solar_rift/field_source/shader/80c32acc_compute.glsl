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
vec4 nativeValue26=((r2).xxxx)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r2.x=nativeValue26.x;
vec4 nativeValue27=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue27.z;
vec4 nativeValue28=vec4(floatBitsToUint((r0).zzzz));r3.x=nativeValue28.x;
vec4 nativeValue29=((r3).xxxx)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r2.y=nativeValue29.y;
vec4 nativeValue30=fma((r3).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x2dbda166u,0x3112aaa9u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0xc102aaa9u,0x00000000u)));r3.yz=nativeValue30.yz;
vec4 nativeValue31=uintBitsToFloat(uvec4(greaterThanEqual((r3).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x4f666666u,0x4f800000u,0x00000000u))))*0xffffffffu);r4.xyz=nativeValue31.xyz;
vec4 nativeValue32=uintBitsToFloat((floatBitsToUint((r4).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r4.xyz=nativeValue32.xyz;
vec4 nativeValue33=((r4).yzyy)+((r4).xyxx);r4.xy=nativeValue33.xy;
vec4 nativeValue34=((r4).xyxx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x00000000u,0x00000000u)));r4.xy=nativeValue34.xy;
vec4 nativeValue35=((r4).xyxx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x00000000u,0x00000000u)));r4.xy=nativeValue35.xy;
vec4 nativeValue36=fract((r4).xyxx);r4.xy=nativeValue36.xy;
vec4 nativeValue37=((r3).yyzy)*((r4).xxyx);r3.yz=nativeValue37.yz;
vec4 nativeValue38=((r3).yyzy)*(uintBitsToFloat(uvec4(0x00000000u,0x40000000u,0x40000000u,0x00000000u)));r3.yz=nativeValue38.yz;
vec4 nativeValue39=((r3).zzzz)+((r3).yyyy);r3.y=nativeValue39.y;
vec4 nativeValue40=sourceSat(((r3).yyyy)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu))));r3.y=nativeValue40.y;
vec4 nativeValue41=fma((r3).yyyy,uintBitsToFloat(uvec4(0xc09ccccdu,0xc09ccccdu,0xc09ccccdu,0xc09ccccdu)),uintBitsToFloat(uvec4(0x40a00000u,0x40a00000u,0x40a00000u,0x40a00000u)));r4.x=nativeValue41.x;
vec4 nativeValue42=fma((r3).xxxx,uintBitsToFloat(uvec4(0x2ed344c3u,0xb53b132eu,0x00000000u,0xb602dcefu)),uintBitsToFloat(uvec4(0x3c587b57u,0x46079ba8u,0x00000000u,0x4528284au)));r5.xyzw=nativeValue42.xyzw;
vec4 nativeValue43=((r2).yyyy)*((r2).yyyy);r3.y=nativeValue43.y;
vec4 nativeValue44=fma((r5).xxxy,(r3).yyyy,(r5).zzzw);r3.zw=nativeValue44.zw;
vec4 nativeValue45=uintBitsToFloat(uvec4(greaterThanEqual((r3).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x4f6e147bu,0x4f800000u,0x00000000u))))*0xffffffffu);r5.xyz=nativeValue45.xyz;
vec4 nativeValue46=uintBitsToFloat((floatBitsToUint((r5).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r5.xyz=nativeValue46.xyz;
vec4 nativeValue47=((r5).yzyy)+((r5).xyxx);r5.xy=nativeValue47.xy;
vec4 nativeValue48=((r5).xyxx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x00000000u,0x00000000u)));r5.xy=nativeValue48.xy;
vec4 nativeValue49=((r5).xyxx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x00000000u,0x00000000u)));r5.xy=nativeValue49.xy;
vec4 nativeValue50=fract((r5).xyxx);r5.xy=nativeValue50.xy;
vec4 nativeValue51=((r3).zzzw)*((r5).xxxy);r3.zw=nativeValue51.zw;
vec4 nativeValue52=((r3).zzzw)*(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x40000000u,0x40000000u)));r3.zw=nativeValue52.zw;
vec4 nativeValue53=((r3).wwww)+((r3).zzzz);r3.z=nativeValue53.z;
vec4 nativeValue54=sourceSat(((r3).zzzz)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu))));r3.z=nativeValue54.z;
vec4 nativeValue55=fma((r3).zzzz,uintBitsToFloat(uvec4(0xc09ccccdu,0xc09ccccdu,0xc09ccccdu,0xc09ccccdu)),uintBitsToFloat(uvec4(0x40a00000u,0x40a00000u,0x40a00000u,0x40a00000u)));r3.z=nativeValue55.z;
vec4 nativeValue56=(uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)))+((C_cb10[0]).xxxx);r3.w=nativeValue56.w;
vec4 nativeValue57=intBitsToFloat(sourceFtoi((r3).wwww));r3.w=nativeValue57.w;
vec4 nativeValue58=fma((r3).xxxx,uintBitsToFloat(uvec4(0x2e894339u,0xb626b95au,0x2cbd0bfau,0xb6ede9f8u)),uintBitsToFloat(uvec4(0xbc55cfabu,0x46f40300u,0x00000000u,0x461a8b4au)));r5.xyzw=nativeValue58.xyzw;
vec4 nativeValue59=fma((r5).xyxx,(r3).yyyy,(r5).zwzz);r5.xy=nativeValue59.xy;
vec4 nativeValue60=uintBitsToFloat(uvec4(greaterThanEqual((r3).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x4f733333u,0x4f800000u,0x00000000u))))*0xffffffffu);r6.xyz=nativeValue60.xyz;
vec4 nativeValue61=uintBitsToFloat((floatBitsToUint((r6).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r6.xyz=nativeValue61.xyz;
vec4 nativeValue62=((r6).yzyy)+((r6).xyxx);r3.xy=nativeValue62.xy;
vec4 nativeValue63=((r3).xyxx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x00000000u,0x00000000u)));r3.xy=nativeValue63.xy;
vec4 nativeValue64=((r3).xyxx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x00000000u,0x00000000u)));r3.xy=nativeValue64.xy;
vec4 nativeValue65=fract((r3).xyxx);r3.xy=nativeValue65.xy;
vec4 nativeValue66=((r5).xyxx)*((r3).xyxx);r3.xy=nativeValue66.xy;
vec4 nativeValue67=((r3).xyxx)*(uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x00000000u,0x00000000u)));r3.xy=nativeValue67.xy;
vec4 nativeValue68=((r3).yyyy)+((r3).xxxx);r3.x=nativeValue68.x;
vec4 nativeValue69=sourceSat(((r3).xxxx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu))));r3.x=nativeValue69.x;
vec4 nativeValue70=((r3).xxxx)*(uintBitsToFloat(uvec4(0x40000000u,0x00000000u,0x00000000u,0x00000000u)));r5.xyz=nativeValue70.xyz;
vec4 nativeValue71=((r5).zzxx)*(-((C_cb9[int(floatBitsToInt(r3).w)+32]).zxyx));r6.xyzw=nativeValue71.xyzw;
vec4 nativeValue72=fma(-((r5).zxzz),-((C_cb9[int(floatBitsToInt(r3).w)+32]).yzxy),(r6).xyzx);r7.xyz=nativeValue72.xyz;
vec4 nativeValue73=-((r6).wwww);r7.w=nativeValue73.w;
vec4 nativeValue74=((r5).xyzx)*((C_cb9[int(floatBitsToInt(r3).w)+32]).wwww);r5.xyz=nativeValue74.xyz;
vec4 nativeValue75=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r5.w=nativeValue75.w;
vec4 nativeValue76=((r5).xyzw)+((r7).xyzw);r5.xyzw=nativeValue76.xyzw;
vec4 nativeValue77=((r5).yzxy)*((C_cb9[int(floatBitsToInt(r3).w)+32]).zxyz);r6.xyz=nativeValue77.xyz;
vec4 nativeValue78=fma((C_cb9[int(floatBitsToInt(r3).w)+32]).yzxy,(r5).zxyz,-((r6).xyzx));r6.xyz=nativeValue78.xyz;
vec4 nativeValue79=fma((C_cb9[int(floatBitsToInt(r3).w)+32]).wwww,(r5).xyzx,(r6).xyzx);r5.xyz=nativeValue79.xyz;
vec4 nativeValue80=fma((r5).wwww,(C_cb9[int(floatBitsToInt(r3).w)+32]).xyzx,(r5).xyzx);r5.xyz=nativeValue80.xyz;
vec4 nativeValue81=((r5).xyzx)+((C_cb9[int(floatBitsToInt(r3).w)+0]).xyzx);r5.xyz=nativeValue81.xyz;
vec4 nativeValue82=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue82.z;
vec4 nativeValue83=vec4(floatBitsToUint((r0).zzzz));r0.z=nativeValue83.z;
vec4 nativeValue84=((r0).zzzz)*(uintBitsToFloat(uvec4(0x30c90fdbu,0x30c90fdbu,0x30c90fdbu,0x30c90fdbu)));r0.z=nativeValue84.z;
vec4 nativeAngle85=(r0).zzzz;
vec4 nativeValue85=sin(nativeAngle85);r3.x=nativeValue85.x;
vec4 nativeValue86=cos(nativeAngle85);r6.x=nativeValue86.x;
vec4 nativeValue87=((r3).zzzz)*((r3).xxxx);r7.y=nativeValue87.y;
vec4 nativeValue88=((r3).zzzz)*((r6).xxxx);r7.z=nativeValue88.z;
vec4 nativeValue89=vec4(dot(((r7).yzyy).xy,((r7).yzyy).xy));r0.z=nativeValue89.z;
vec4 nativeValue90=sqrt((r0).zzzz);r0.z=nativeValue90.z;
vec4 nativeValue91=sourceMax((r0).zzzz,uintBitsToFloat(uvec4(0x38d1b717u,0x38d1b717u,0x38d1b717u,0x38d1b717u)));r0.z=nativeValue91.z;
vec4 nativeValue92=((r7).yzyy)/((r0).zzzz);r3.xy=nativeValue92.xy;
vec4 nativeValue93=((r4).xxxx)*((r3).xxyx);r4.yz=nativeValue93.yz;
vec4 nativeValue94=((r4).xyzx)*(uintBitsToFloat(uvec4(0x37dca221u,0xbf800000u,0xbf800000u,0x00000000u)));r3.xyz=nativeValue94.xyz;
vec4 nativeValue95=((C_cb9[int(floatBitsToInt(r0).y)+0]).zxyz)*((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy);r4.xyz=nativeValue95.xyz;
vec4 nativeValue96=fma((C_cb9[int(floatBitsToInt(r0).y)+0]).yzxy,(C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz,-((r4).xyzx));r4.xyz=nativeValue96.xyz;
vec4 nativeValue97=vec4(dot(((C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx).xyz,((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx).xyz));r0.z=nativeValue97.z;
vec4 nativeValue98=-((r0).zzzz);r4.w=nativeValue98.w;
vec4 nativeValue99=(C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx;r6.xyz=nativeValue99.xyz;
vec4 nativeValue100=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r6.w=nativeValue100.w;
vec4 nativeValue101=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r6).xyzw,(r4).xyzw);r4.xyzw=nativeValue101.xyzw;
vec4 nativeValue102=((r4).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz));r6.xyz=nativeValue102.xyz;
vec4 nativeValue103=fma(-((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy),(r4).zxyz,-((r6).xyzx));r6.xyz=nativeValue103.xyz;
vec4 nativeValue104=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r4).xyzx,(r6).xyzx);r4.xyz=nativeValue104.xyz;
vec4 nativeValue105=fma((r4).wwww,-((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx),(r4).xyzx);r4.xyz=nativeValue105.xyz;
vec4 nativeValue106=((C_cb9[int(floatBitsToInt(r3).w)+32]).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz));r6.xyz=nativeValue106.xyz;
vec4 nativeValue107=fma(-((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy),(C_cb9[int(floatBitsToInt(r3).w)+32]).zxyz,-((r6).xyzx));r6.xyz=nativeValue107.xyz;
vec4 nativeValue108=vec4(dot((-((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx)).xyz,((C_cb9[int(floatBitsToInt(r3).w)+32]).xyzx).xyz));r0.z=nativeValue108.z;
vec4 nativeValue109=-((r0).zzzz);r8.w=nativeValue109.w;
vec4 nativeValue110=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(C_cb9[int(floatBitsToInt(r3).w)+32]).xyzx,(r6).xyzx);r8.xyz=nativeValue110.xyz;
vec4 nativeValue111=(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x3f800000u)))*((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzw);r6.xyzw=nativeValue111.xyzw;
vec4 nativeValue112=fma((C_cb9[int(floatBitsToInt(r3).w)+32]).wwww,(r6).xyzw,(r8).xyzw);r6.xyzw=nativeValue112.xyzw;
vec4 nativeValue113=((r5).zxyz)*((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy);r8.xyz=nativeValue113.xyz;
vec4 nativeValue114=fma((r5).yzxy,(C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz,-((r8).xyzx));r8.xyz=nativeValue114.xyz;
vec4 nativeValue115=vec4(dot(((r5).xyzx).xyz,((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx).xyz));r0.z=nativeValue115.z;
vec4 nativeValue116=-((r0).zzzz);r8.w=nativeValue116.w;
vec4 nativeValue117=((r5).xyzx)*((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww);r5.xyz=nativeValue117.xyz;
vec4 nativeValue118=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r5.w=nativeValue118.w;
vec4 nativeValue119=((r5).xyzw)+((r8).xyzw);r5.xyzw=nativeValue119.xyzw;
vec4 nativeValue120=((r5).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz));r8.xyz=nativeValue120.xyz;
vec4 nativeValue121=fma(-((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy),(r5).zxyz,-((r8).xyzx));r8.xyz=nativeValue121.xyz;
vec4 nativeValue122=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r5).xyzx,(r8).xyzx);r5.xyz=nativeValue122.xyz;
vec4 nativeValue123=fma((r5).wwww,-((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx),(r5).xyzx);r5.xyz=nativeValue123.xyz;
vec4 nativeValue124=(-((r4).xyzx))+((r5).xyzx);r4.xyz=nativeValue124.xyz;
vec4 nativeValue125=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r7.xw=nativeValue125.xw;
vec4 nativeValue126=(-((r6).yzxy))*((r7).zwyz);r5.xyz=nativeValue126.xyz;
vec4 nativeValue127=fma((r7).yzwy,-((r6).zxyz),-((r5).xyzx));r5.xyz=nativeValue127.xyz;
vec4 nativeValue128=vec4(dot(((r7).yzyy).xy,(-((r6).yzyy)).xy));r0.y=nativeValue128.y;
vec4 nativeValue129=-((r0).yyyy);r5.w=nativeValue129.w;
vec4 nativeValue130=fma((r6).wwww,(r7).xyzw,(r5).xyzw);r5.xyzw=nativeValue130.xyzw;
vec4 nativeValue131=((r5).yzxy)*((r6).zxyz);r7.xyz=nativeValue131.xyz;
vec4 nativeValue132=fma((r6).yzxy,(r5).zxyz,-((r7).xyzx));r7.xyz=nativeValue132.xyz;
vec4 nativeValue133=fma((r6).wwww,(r5).xyzx,(r7).xyzx);r5.xyz=nativeValue133.xyz;
vec4 nativeValue134=fma((r5).wwww,(r6).xyzx,(r5).xyzx);r5.xyz=nativeValue134.xyz;
vec4 nativeValue135=((r4).xyzx)+((r5).xyzx);r4.xyz=nativeValue135.xyz;
vec4 nativeValue136=((r3).zxyz)*(-((r6).yzxy));r5.xyz=nativeValue136.xyz;
vec4 nativeValue137=fma((r3).yzxy,-((r6).zxyz),-((r5).xyzx));r5.xyz=nativeValue137.xyz;
vec4 nativeValue138=vec4(dot(((r3).xyzx).xyz,(-((r6).xyzx)).xyz));r0.y=nativeValue138.y;
vec4 nativeValue139=-((r0).yyyy);r5.w=nativeValue139.w;
vec4 nativeValue140=((r3).xyzx)*((r6).wwww);r3.xyz=nativeValue140.xyz;
vec4 nativeValue141=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r3.w=nativeValue141.w;
vec4 nativeValue142=((r3).xyzw)+((r5).xyzw);r3.xyzw=nativeValue142.xyzw;
vec4 nativeValue143=((r3).yzxy)*((r6).zxyz);r5.xyz=nativeValue143.xyz;
vec4 nativeValue144=fma((r6).yzxy,(r3).zxyz,-((r5).xyzx));r5.xyz=nativeValue144.xyz;
vec4 nativeValue145=fma((r6).wwww,(r3).xyzx,(r5).xyzx);r3.xyz=nativeValue145.xyz;
vec4 nativeValue146=fma((r3).wwww,(r6).xyzx,(r3).xyzx);r3.xyz=nativeValue146.xyz;
vec4 nativeValue147=uintBitsToFloat((floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx))<<(floatBitsToUint(uintBitsToFloat(uvec4(0x00000002u,0x00000002u,0x00000002u,0x00000002u)))&uvec4(31u)));r0.y=nativeValue147.y;
vec4 nativeValue148=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint((r0).xxxx)));r0.x=nativeValue148.x;
vec4 nativeValue149=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r3.w=nativeValue149.w;
uint nativeUavAddress150=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress150<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress150]=(r3).xyzw;
vec4 nativeValue151=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000000u)))));r3.xyz=nativeValue151.xyz;
vec4 nativeValue152=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r4.w=nativeValue152.w;
uint nativeUavAddress153=(floatBitsToUint((r3).xxxx)).x;
if(nativeUavAddress153<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress153]=(r4).xyzw;
vec4 nativeValue154=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.x=nativeValue154.x;
vec4 nativeValue155=fma((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x2f800000u,0x2f800000u)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f800000u,0x00000000u)));r1.zw=nativeValue155.zw;
uint nativeUavAddress156=(floatBitsToUint((r3).yyyy)).x;
if(nativeUavAddress156<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress156]=(r1).xyzw;
vec4 nativeValue157=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.zw=nativeValue157.zw;
uint nativeUavAddress158=(floatBitsToUint((r3).zzzz)).x;
if(nativeUavAddress158<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress158]=(r2).xyzw;
}
return;
}

void main(){d2SourceCompute();}
