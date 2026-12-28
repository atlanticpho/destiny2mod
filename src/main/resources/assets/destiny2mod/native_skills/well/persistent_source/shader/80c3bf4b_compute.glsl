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
vec4 nativeValue30=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue30.z;
vec4 nativeValue31=vec4(floatBitsToUint((r0).zzzz));r3.x=nativeValue31.x;
vec4 nativeValue32=((r3).xxxx)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r2.z=nativeValue32.z;
vec4 nativeValue33=fma((r3).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x2f000000u,0xaf000000u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0xbf800000u,0x3f800000u,0x00000000u)));r3.yz=nativeValue33.yz;
vec4 nativeValue34=((r2).zzzz)*((r2).zzzz);r3.w=nativeValue34.w;
vec4 nativeValue35=fma((r3).yyyy,(r3).wwww,(r3).zzzz);r3.y=nativeValue35.y;
vec4 nativeValue36=sourceMax((r3).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r3.y=nativeValue36.y;
vec4 nativeValue37=fma((r3).yyyy,uintBitsToFloat(uvec4(0xc0b66666u,0xc0b66666u,0xc0b66666u,0xc0b66666u)),uintBitsToFloat(uvec4(0x40c00000u,0x40c00000u,0x40c00000u,0x40c00000u)));r3.y=nativeValue37.y;
vec4 nativeValue38=((r0).wwww)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r1.w=nativeValue38.w;
vec4 nativeValue39=fma((r0).wwww,uintBitsToFloat(uvec4(0x2eeaaa9fu,0x309f1c71u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0xc07e38e3u,0x00000000u,0x00000000u)));r4.xy=nativeValue39.xy;
vec4 nativeValue40=uintBitsToFloat(uvec4(greaterThanEqual((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x4f6147aeu,0x4f800000u,0x00000000u))))*0xffffffffu);r5.xyz=nativeValue40.xyz;
vec4 nativeValue41=uintBitsToFloat((floatBitsToUint((r5).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r5.xyz=nativeValue41.xyz;
vec4 nativeValue42=((r5).yyyz)+((r5).xxxy);r4.zw=nativeValue42.zw;
vec4 nativeValue43=((r4).zzzw)+(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x358637bdu,0x358637bdu)));r4.zw=nativeValue43.zw;
vec4 nativeValue44=((r4).zzzw)*(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f000000u,0x3f000000u)));r4.zw=nativeValue44.zw;
vec4 nativeValue45=fract((r4).zzzw);r4.zw=nativeValue45.zw;
vec4 nativeValue46=((r4).xyxx)*((r4).zwzz);r4.xy=nativeValue46.xy;
vec4 nativeValue47=((r4).xyxx)*(uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x00000000u,0x00000000u)));r4.xy=nativeValue47.xy;
vec4 nativeValue48=((r4).yyyy)+((r4).xxxx);r3.z=nativeValue48.z;
vec4 nativeValue49=sourceSat(((r3).zzzz)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu))));r3.z=nativeValue49.z;
vec4 nativeValue50=fma((r3).zzzz,uintBitsToFloat(uvec4(0xc0000000u,0xc0000000u,0xc0000000u,0xc0000000u)),uintBitsToFloat(uvec4(0x40800000u,0x40800000u,0x40800000u,0x40800000u)));r1.z=nativeValue50.z;
vec4 nativeValue51=(uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)))+((C_cb10[0]).xxxx);r3.z=nativeValue51.z;
vec4 nativeValue52=intBitsToFloat(sourceFtoi((r3).zzzz));r3.z=nativeValue52.z;
vec4 nativeValue53=fma((r0).wwww,uintBitsToFloat(uvec4(0x2fa5a5a9u,0x2e8f2fbau,0x2fd80000u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0x3eb098b3u,0xbf300000u,0x00000000u)));r4.xyz=nativeValue53.xyz;
vec4 nativeValue54=uintBitsToFloat(uvec4(greaterThanEqual((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x4eae147bu,0x4f3bbbb6u,0x4f800000u))))*0xffffffffu);r5.xyzw=nativeValue54.xyzw;
vec4 nativeValue55=uintBitsToFloat((floatBitsToUint((r5).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r5.xyzw=nativeValue55.xyzw;
vec4 nativeValue56=((r5).yzwy)+((r5).xyzx);r5.xyz=nativeValue56.xyz;
vec4 nativeValue57=((r5).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r5.xyz=nativeValue57.xyz;
vec4 nativeValue58=((r5).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r5.xyz=nativeValue58.xyz;
vec4 nativeValue59=fract((r5).xyzx);r5.xyz=nativeValue59.xyz;
vec4 nativeValue60=((r4).xyzx)*((r5).xyzx);r4.xyz=nativeValue60.xyz;
vec4 nativeValue61=((r4).xyxx)+((r4).xyxx);r4.xy=nativeValue61.xy;
vec4 nativeValue62=((r4).yyyy)+((r4).xxxx);r0.w=nativeValue62.w;
vec4 nativeValue63=sourceSat(fma((r4).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r0).wwww));r0.w=nativeValue63.w;
vec4 nativeValue64=fma((r3).xxxx,uintBitsToFloat(uvec4(0xb4ce5a2eu,0x2f7562e1u,0x2f9777e2u,0x00000000u)),uintBitsToFloat(uvec4(0x435f5a14u,0xbfe6d23du,0xc10a0068u,0x00000000u)));r4.xyz=nativeValue64.xyz;
vec4 nativeValue65=fma((r3).xxxx,uintBitsToFloat(uvec4(0x30147ae1u,0x2f975d35u,0x312d33e8u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0x3f397cc4u,0xc0311266u,0x00000000u)));r5.xyz=nativeValue65.xyz;
vec4 nativeValue66=fma((r4).xyzx,(r3).wwww,(r5).xyzx);r4.xyz=nativeValue66.xyz;
vec4 nativeValue67=uintBitsToFloat(uvec4(greaterThanEqual((r3).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x4dbf255fu,0x4f3bbbb6u,0x4f800000u))))*0xffffffffu);r5.xyzw=nativeValue67.xyzw;
vec4 nativeValue68=uintBitsToFloat((floatBitsToUint((r5).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r5.xyzw=nativeValue68.xyzw;
vec4 nativeValue69=((r5).yzwy)+((r5).xyzx);r5.xyz=nativeValue69.xyz;
vec4 nativeValue70=((r5).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r5.xyz=nativeValue70.xyz;
vec4 nativeValue71=((r5).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r5.xyz=nativeValue71.xyz;
vec4 nativeValue72=fract((r5).xyzx);r5.xyz=nativeValue72.xyz;
vec4 nativeValue73=((r4).xyzx)*((r5).xyzx);r4.xyz=nativeValue73.xyz;
vec4 nativeValue74=((r4).xxxy)+((r4).xxxy);r3.xw=nativeValue74.xw;
vec4 nativeValue75=((r3).wwww)+((r3).xxxx);r3.x=nativeValue75.x;
vec4 nativeValue76=sourceSat(fma((r4).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r3).xxxx));r3.x=nativeValue76.x;
vec4 nativeValue77=fma((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f333333u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0xc04ccccdu,0x00000000u)));r4.xyz=nativeValue77.xyz;
vec4 nativeValue78=fma((r3).xxxx,(r4).xyzx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x40400000u,0x00000000u)));r4.xyz=nativeValue78.xyz;
vec4 nativeValue79=((r4).xyzx)+((C_cb9[int(floatBitsToInt(r3).z)+0]).xyzx);r4.xyz=nativeValue79.xyz;
vec4 nativeValue80=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue80.z;
vec4 nativeValue81=vec4(floatBitsToUint((r0).zzzz));r0.z=nativeValue81.z;
vec4 nativeValue82=((r0).zzzz)*(uintBitsToFloat(uvec4(0x30c90fdbu,0x30c90fdbu,0x30c90fdbu,0x30c90fdbu)));r0.z=nativeValue82.z;
vec4 nativeAngle83=(r0).zzzz;
vec4 nativeValue83=sin(nativeAngle83);r3.x=nativeValue83.x;
vec4 nativeValue84=cos(nativeAngle83);r5.x=nativeValue84.x;
vec4 nativeValue85=((r3).yyyy)*((r3).xxxx);r6.y=nativeValue85.y;
vec4 nativeValue86=((r3).yyyy)*((r5).xxxx);r6.z=nativeValue86.z;
vec4 nativeValue87=vec4(dot(((r6).yzyy).xy,((r6).yzyy).xy));r0.z=nativeValue87.z;
vec4 nativeValue88=sqrt((r0).zzzz);r0.z=nativeValue88.z;
vec4 nativeValue89=sourceMax((r0).zzzz,uintBitsToFloat(uvec4(0x38d1b717u,0x38d1b717u,0x38d1b717u,0x38d1b717u)));r0.z=nativeValue89.z;
vec4 nativeValue90=((r6).yyzy)/((r0).zzzz);r5.yz=nativeValue90.yz;
vec4 nativeValue91=((C_cb9[int(floatBitsToInt(r0).y)+0]).zxzy)*((C_cb9[int(floatBitsToInt(r0).y)+32]).yzyx);r3.xyw=nativeValue91.xyw;
vec4 nativeValue92=fma((C_cb9[int(floatBitsToInt(r0).y)+0]).yzxy,(C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz,-((r3).xywx));r7.xyz=nativeValue92.xyz;
vec4 nativeValue93=vec4(dot(((C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx).xyz,((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx).xyz));r0.z=nativeValue93.z;
vec4 nativeValue94=-((r0).zzzz);r7.w=nativeValue94.w;
vec4 nativeValue95=(C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx;r8.xyz=nativeValue95.xyz;
vec4 nativeValue96=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r8.w=nativeValue96.w;
vec4 nativeValue97=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r8).xyzw,(r7).xyzw);r7.xyzw=nativeValue97.xyzw;
vec4 nativeValue98=((r7).yzyx)*(-((C_cb9[int(floatBitsToInt(r0).y)+32]).zxzy));r3.xyw=nativeValue98.xyw;
vec4 nativeValue99=fma(-((C_cb9[int(floatBitsToInt(r0).y)+32]).yzyx),(r7).zxzy,-((r3).xyxw));r3.xyw=nativeValue99.xyw;
vec4 nativeValue100=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r7).xyxz,(r3).xyxw);r3.xyw=nativeValue100.xyw;
vec4 nativeValue101=fma((r7).wwww,-((C_cb9[int(floatBitsToInt(r0).y)+32]).xyxz),(r3).xyxw);r3.xyw=nativeValue101.xyw;
vec4 nativeValue102=((C_cb9[int(floatBitsToInt(r3).z)+32]).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz));r7.xyz=nativeValue102.xyz;
vec4 nativeValue103=fma(-((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy),(C_cb9[int(floatBitsToInt(r3).z)+32]).zxyz,-((r7).xyzx));r7.xyz=nativeValue103.xyz;
vec4 nativeValue104=vec4(dot((-((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx)).xyz,((C_cb9[int(floatBitsToInt(r3).z)+32]).xyzx).xyz));r0.z=nativeValue104.z;
vec4 nativeValue105=-((r0).zzzz);r8.w=nativeValue105.w;
vec4 nativeValue106=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(C_cb9[int(floatBitsToInt(r3).z)+32]).xyzx,(r7).xyzx);r8.xyz=nativeValue106.xyz;
vec4 nativeValue107=(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x3f800000u)))*((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzw);r7.xyzw=nativeValue107.xyzw;
vec4 nativeValue108=fma((C_cb9[int(floatBitsToInt(r3).z)+32]).wwww,(r7).xyzw,(r8).xyzw);r7.xyzw=nativeValue108.xyzw;
vec4 nativeValue109=((r4).zxyz)*((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy);r8.xyz=nativeValue109.xyz;
vec4 nativeValue110=fma((r4).yzxy,(C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz,-((r8).xyzx));r8.xyz=nativeValue110.xyz;
vec4 nativeValue111=vec4(dot(((r4).xyzx).xyz,((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx).xyz));r0.z=nativeValue111.z;
vec4 nativeValue112=-((r0).zzzz);r8.w=nativeValue112.w;
vec4 nativeValue113=((r4).xyzx)*((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww);r4.xyz=nativeValue113.xyz;
vec4 nativeValue114=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r4.w=nativeValue114.w;
vec4 nativeValue115=((r4).xyzw)+((r8).xyzw);r4.xyzw=nativeValue115.xyzw;
vec4 nativeValue116=((r4).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz));r8.xyz=nativeValue116.xyz;
vec4 nativeValue117=fma(-((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy),(r4).zxyz,-((r8).xyzx));r8.xyz=nativeValue117.xyz;
vec4 nativeValue118=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r4).xyzx,(r8).xyzx);r4.xyz=nativeValue118.xyz;
vec4 nativeValue119=fma((r4).wwww,-((C_cb9[int(floatBitsToInt(r0).y)+32]).xxyz),(r4).xxyz);r0.yzw=nativeValue119.yzw;
vec4 nativeValue120=((r0).yyzw)+(-((r3).xxyw));r0.yzw=nativeValue120.yzw;
vec4 nativeValue121=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r6.xw=nativeValue121.xw;
vec4 nativeValue122=((r6).zwyz)*(-((r7).yzxy));r3.xyz=nativeValue122.xyz;
vec4 nativeValue123=fma((r6).yzwy,-((r7).zxyz),-((r3).xyzx));r3.xyz=nativeValue123.xyz;
vec4 nativeValue124=vec4(dot(((r6).yzyy).xy,(-((r7).yzyy)).xy));r4.x=nativeValue124.x;
vec4 nativeValue125=-((r4).xxxx);r3.w=nativeValue125.w;
vec4 nativeValue126=fma((r7).wwww,(r6).xyzw,(r3).xyzw);r3.xyzw=nativeValue126.xyzw;
vec4 nativeValue127=((r3).yzxy)*((r7).zxyz);r4.xyz=nativeValue127.xyz;
vec4 nativeValue128=fma((r7).yzxy,(r3).zxyz,-((r4).xyzx));r4.xyz=nativeValue128.xyz;
vec4 nativeValue129=fma((r7).wwww,(r3).xyzx,(r4).xyzx);r3.xyz=nativeValue129.xyz;
vec4 nativeValue130=fma((r3).wwww,(r7).xyzx,(r3).xyzx);r3.xyz=nativeValue130.xyz;
vec4 nativeValue131=((r0).yzwy)+((r3).xyzx);r3.xyz=nativeValue131.xyz;
vec4 nativeValue132=uintBitsToFloat(uvec4(0x37dca221u,0x37dca221u,0x37dca221u,0x37dca221u));r5.x=nativeValue132.x;
vec4 nativeValue133=((r5).zzxy)*(-((r7).yyzx));r0.yzw=nativeValue133.yzw;
vec4 nativeValue134=fma((r5).yzxy,-((r7).zxyz),-((r0).yzwy));r4.xyz=nativeValue134.xyz;
vec4 nativeValue135=vec4(dot(((r5).xyzx).xyz,(-((r7).xyzx)).xyz));r0.y=nativeValue135.y;
vec4 nativeValue136=-((r0).yyyy);r4.w=nativeValue136.w;
vec4 nativeValue137=((r7).wwww)*(uintBitsToFloat(uvec4(0x37dca221u,0x00000000u,0x00000000u,0x00000000u)));r6.xw=nativeValue137.xw;
vec4 nativeValue138=((r5).yyzy)*((r7).wwww);r6.yz=nativeValue138.yz;
vec4 nativeValue139=((r4).xyzw)+((r6).xyzw);r4.xyzw=nativeValue139.xyzw;
vec4 nativeValue140=((r4).yyzx)*((r7).zzxy);r0.yzw=nativeValue140.yzw;
vec4 nativeValue141=fma((r7).yyzx,(r4).zzxy,-((r0).yyzw));r0.yzw=nativeValue141.yzw;
vec4 nativeValue142=fma((r7).wwww,(r4).xxyz,(r0).yyzw);r0.yzw=nativeValue142.yzw;
vec4 nativeValue143=fma((r4).wwww,(r7).xyzx,(r0).yzwy);r4.xyz=nativeValue143.xyz;
vec4 nativeValue144=uintBitsToFloat((floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx))<<(floatBitsToUint(uintBitsToFloat(uvec4(0x00000002u,0x00000002u,0x00000002u,0x00000002u)))&uvec4(31u)));r0.y=nativeValue144.y;
vec4 nativeValue145=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint((r0).xxxx)));r0.x=nativeValue145.x;
vec4 nativeValue146=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r4.w=nativeValue146.w;
uint nativeUavAddress147=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress147<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress147]=(r4).xyzw;
vec4 nativeValue148=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000001u,0x00000002u,0x00000003u)))));r0.yzw=nativeValue148.yzw;
vec4 nativeValue149=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r3.w=nativeValue149.w;
uint nativeUavAddress150=(floatBitsToUint((r0).yyyy)).x;
if(nativeUavAddress150<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress150]=(r3).xyzw;
vec4 nativeValue151=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.x=nativeValue151.x;
uint nativeUavAddress152=(floatBitsToUint((r0).zzzz)).x;
if(nativeUavAddress152<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress152]=(r1).xyzw;
vec4 nativeValue153=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.w=nativeValue153.w;
uint nativeUavAddress154=(floatBitsToUint((r0).wwww)).x;
if(nativeUavAddress154<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress154]=(r2).xyzw;
}
return;
}

void main(){d2SourceCompute();}
