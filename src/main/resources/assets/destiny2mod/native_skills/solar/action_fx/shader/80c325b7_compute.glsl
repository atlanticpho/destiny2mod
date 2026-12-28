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
vec4 nativeValue32=((r0).wwww)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r1.w=nativeValue32.w;
vec4 nativeValue33=fma((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x2e2e6d16u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0x3e44ccabu,0x00000000u,0x00000000u)));r3.yzw=nativeValue33.yzw;
vec4 nativeValue34=fma((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x3071741du,0x30333344u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0xc0306a83u,0xbfe66688u,0x00000000u)));r4.xyz=nativeValue34.xyz;
vec4 nativeValue35=((r1).wwww)*((r1).wwww);r4.w=nativeValue35.w;
vec4 nativeValue36=fma((r3).yyzw,(r4).wwww,(r4).xxyz);r3.yzw=nativeValue36.yzw;
vec4 nativeValue37=uintBitsToFloat(uvec4(greaterThanEqual((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x4f489d8cu,0x4f7bbbb6u,0x4f800000u))))*0xffffffffu);r4.xyzw=nativeValue37.xyzw;
vec4 nativeValue38=uintBitsToFloat((floatBitsToUint((r4).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r4.xyzw=nativeValue38.xyzw;
vec4 nativeValue39=((r4).yzwy)+((r4).xyzx);r4.xyz=nativeValue39.xyz;
vec4 nativeValue40=((r4).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r4.xyz=nativeValue40.xyz;
vec4 nativeValue41=((r4).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r4.xyz=nativeValue41.xyz;
vec4 nativeValue42=fract((r4).xyzx);r4.xyz=nativeValue42.xyz;
vec4 nativeValue43=((r3).yyzw)*((r4).xxyz);r3.yzw=nativeValue43.yzw;
vec4 nativeValue44=((r3).yyzy)+((r3).yyzy);r3.yz=nativeValue44.yz;
vec4 nativeValue45=((r3).zzzz)+((r3).yyyy);r3.y=nativeValue45.y;
vec4 nativeValue46=sourceSat(fma((r3).wwww,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r3).yyyy));r4.x=nativeValue46.x;
vec4 nativeValue47=((r3).xxxx)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r2.z=nativeValue47.z;
vec4 nativeValue48=fma((r3).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x2f000000u,0xaf000000u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0xbf800000u,0x3f800000u,0x00000000u)));r3.yz=nativeValue48.yz;
vec4 nativeValue49=((r2).zzzz)*((r2).zzzz);r3.w=nativeValue49.w;
vec4 nativeValue50=fma((r3).yyyy,(r3).wwww,(r3).zzzz);r3.y=nativeValue50.y;
vec4 nativeValue51=sourceMax((r3).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r3.y=nativeValue51.y;
vec4 nativeValue52=fma((r3).yyyy,uintBitsToFloat(uvec4(0xc0c00000u,0xc0c00000u,0xc0c00000u,0xc0c00000u)),uintBitsToFloat(uvec4(0x40c00000u,0x40c00000u,0x40c00000u,0x40c00000u)));r3.y=nativeValue52.y;
vec4 nativeValue53=fma((r0).wwww,uintBitsToFloat(uvec4(0x2eeaaa9fu,0x309f1c71u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0xc07e38e3u,0x00000000u,0x00000000u)));r5.xy=nativeValue53.xy;
vec4 nativeValue54=uintBitsToFloat(uvec4(greaterThanEqual((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x4f6147aeu,0x4f800000u,0x00000000u))))*0xffffffffu);r6.xyz=nativeValue54.xyz;
vec4 nativeValue55=uintBitsToFloat((floatBitsToUint((r6).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r6.xyz=nativeValue55.xyz;
vec4 nativeValue56=((r6).yyyz)+((r6).xxxy);r5.zw=nativeValue56.zw;
vec4 nativeValue57=((r5).zzzw)+(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x358637bdu,0x358637bdu)));r5.zw=nativeValue57.zw;
vec4 nativeValue58=((r5).zzzw)*(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f000000u,0x3f000000u)));r5.zw=nativeValue58.zw;
vec4 nativeValue59=fract((r5).zzzw);r5.zw=nativeValue59.zw;
vec4 nativeValue60=((r5).xyxx)*((r5).zwzz);r5.xy=nativeValue60.xy;
vec4 nativeValue61=((r5).xyxx)*(uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x00000000u,0x00000000u)));r5.xy=nativeValue61.xy;
vec4 nativeValue62=((r5).yyyy)+((r5).xxxx);r0.w=nativeValue62.w;
vec4 nativeValue63=sourceSat(((r0).wwww)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu))));r0.w=nativeValue63.w;
vec4 nativeValue64=fma((r0).wwww,uintBitsToFloat(uvec4(0xc0000000u,0xc0000000u,0xc0000000u,0xc0000000u)),uintBitsToFloat(uvec4(0x40800000u,0x40800000u,0x40800000u,0x40800000u)));r1.z=nativeValue64.z;
vec4 nativeValue65=(uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)))+((C_cb10[0]).xxxx);r0.w=nativeValue65.w;
vec4 nativeValue66=intBitsToFloat(sourceFtoi((r0).wwww));r0.w=nativeValue66.w;
vec4 nativeValue67=fma((r3).xxxx,uintBitsToFloat(uvec4(0xb283fb74u,0x2f28d2a2u,0xb1d01c3cu,0x00000000u)),uintBitsToFloat(uvec4(0x41c5f92du,0xbf3b7d95u,0x429bac90u,0x00000000u)));r5.xyz=nativeValue67.xyz;
vec4 nativeValue68=fma((r3).xxxx,uintBitsToFloat(uvec4(0xb0147ae1u,0x2e5203a3u,0xb2902c14u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0xbc8bb4d5u,0x41aa1a3eu,0x00000000u)));r6.xyz=nativeValue68.xyz;
vec4 nativeValue69=fma((r5).xyzx,(r3).wwww,(r6).xyzx);r5.xyz=nativeValue69.xyz;
vec4 nativeValue70=uintBitsToFloat(uvec4(greaterThanEqual((r3).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x4e400000u,0x4f3c4ec6u,0x4f800000u))))*0xffffffffu);r6.xyzw=nativeValue70.xyzw;
vec4 nativeValue71=uintBitsToFloat((floatBitsToUint((r6).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r6.xyzw=nativeValue71.xyzw;
vec4 nativeValue72=((r6).yyzw)+((r6).xxyz);r3.xzw=nativeValue72.xzw;
vec4 nativeValue73=((r3).xxzw)+(uintBitsToFloat(uvec4(0x358637bdu,0x00000000u,0x358637bdu,0x358637bdu)));r3.xzw=nativeValue73.xzw;
vec4 nativeValue74=((r3).xxzw)*(uintBitsToFloat(uvec4(0x3f000000u,0x00000000u,0x3f000000u,0x3f000000u)));r3.xzw=nativeValue74.xzw;
vec4 nativeValue75=fract((r3).xxzw);r3.xzw=nativeValue75.xzw;
vec4 nativeValue76=((r5).xxyz)*((r3).xxzw);r3.xzw=nativeValue76.xzw;
vec4 nativeValue77=((r3).xxzx)+((r3).xxzx);r3.xz=nativeValue77.xz;
vec4 nativeValue78=((r3).zzzz)+((r3).xxxx);r3.x=nativeValue78.x;
vec4 nativeValue79=sourceSat(fma((r3).wwww,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r3).xxxx));r3.x=nativeValue79.x;
vec4 nativeValue80=fma((r3).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x3f800000u)),(C_cb9[int(floatBitsToInt(r0).w)+0]).xxyz);r3.xzw=nativeValue80.xzw;
vec4 nativeValue81=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue81.z;
vec4 nativeValue82=vec4(floatBitsToUint((r0).zzzz));r0.z=nativeValue82.z;
vec4 nativeValue83=((r0).zzzz)*(uintBitsToFloat(uvec4(0x30c90fdbu,0x30c90fdbu,0x30c90fdbu,0x30c90fdbu)));r0.z=nativeValue83.z;
vec4 nativeAngle84=(r0).zzzz;
vec4 nativeValue84=sin(nativeAngle84);r5.x=nativeValue84.x;
vec4 nativeValue85=cos(nativeAngle84);r6.x=nativeValue85.x;
vec4 nativeValue86=((r3).yyyy)*((r5).xxxx);r5.y=nativeValue86.y;
vec4 nativeValue87=((r3).yyyy)*((r6).xxxx);r5.z=nativeValue87.z;
vec4 nativeValue88=vec4(dot(((r5).yzyy).xy,((r5).yzyy).xy));r0.z=nativeValue88.z;
vec4 nativeValue89=sqrt((r0).zzzz);r0.z=nativeValue89.z;
vec4 nativeValue90=sourceMax((r0).zzzz,uintBitsToFloat(uvec4(0x38d1b717u,0x38d1b717u,0x38d1b717u,0x38d1b717u)));r0.z=nativeValue90.z;
vec4 nativeValue91=((r5).yyzy)/((r0).zzzz);r6.yz=nativeValue91.yz;
vec4 nativeValue92=uintBitsToFloat(uvec4(0x39ced7ffu,0x39ced7ffu,0x39ced7ffu,0x39ced7ffu));r6.x=nativeValue92.x;
vec4 nativeValue93=((r4).xxxx)*(uintBitsToFloat(uvec4(0x00000000u,0x41700000u,0x41700000u,0x00000000u)));r4.yz=nativeValue93.yz;
vec4 nativeValue94=((r4).xyzx)*((r6).xyzx);r4.xyz=nativeValue94.xyz;
vec4 nativeValue95=((C_cb9[int(floatBitsToInt(r0).y)+0]).zxyz)*((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy);r6.xyz=nativeValue95.xyz;
vec4 nativeValue96=fma((C_cb9[int(floatBitsToInt(r0).y)+0]).yzxy,(C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz,-((r6).xyzx));r6.xyz=nativeValue96.xyz;
vec4 nativeValue97=vec4(dot(((C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx).xyz,((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx).xyz));r0.z=nativeValue97.z;
vec4 nativeValue98=-((r0).zzzz);r6.w=nativeValue98.w;
vec4 nativeValue99=(C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx;r7.xyz=nativeValue99.xyz;
vec4 nativeValue100=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r7.w=nativeValue100.w;
vec4 nativeValue101=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r7).xyzw,(r6).xyzw);r6.xyzw=nativeValue101.xyzw;
vec4 nativeValue102=((r6).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz));r7.xyz=nativeValue102.xyz;
vec4 nativeValue103=fma(-((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy),(r6).zxyz,-((r7).xyzx));r7.xyz=nativeValue103.xyz;
vec4 nativeValue104=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r6).xyzx,(r7).xyzx);r6.xyz=nativeValue104.xyz;
vec4 nativeValue105=fma((r6).wwww,-((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx),(r6).xyzx);r6.xyz=nativeValue105.xyz;
vec4 nativeValue106=((C_cb9[int(floatBitsToInt(r0).w)+32]).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz));r7.xyz=nativeValue106.xyz;
vec4 nativeValue107=fma(-((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy),(C_cb9[int(floatBitsToInt(r0).w)+32]).zxyz,-((r7).xyzx));r7.xyz=nativeValue107.xyz;
vec4 nativeValue108=vec4(dot((-((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx)).xyz,((C_cb9[int(floatBitsToInt(r0).w)+32]).xyzx).xyz));r0.z=nativeValue108.z;
vec4 nativeValue109=-((r0).zzzz);r8.w=nativeValue109.w;
vec4 nativeValue110=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(C_cb9[int(floatBitsToInt(r0).w)+32]).xyzx,(r7).xyzx);r8.xyz=nativeValue110.xyz;
vec4 nativeValue111=(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x3f800000u)))*((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzw);r7.xyzw=nativeValue111.xyzw;
vec4 nativeValue112=fma((C_cb9[int(floatBitsToInt(r0).w)+32]).wwww,(r7).xyzw,(r8).xyzw);r7.xyzw=nativeValue112.xyzw;
vec4 nativeValue113=((r3).wxzw)*((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy);r8.xyz=nativeValue113.xyz;
vec4 nativeValue114=fma((r3).zwxz,(C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz,-((r8).xyzx));r8.xyz=nativeValue114.xyz;
vec4 nativeValue115=vec4(dot(((r3).xzwx).xyz,((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx).xyz));r0.z=nativeValue115.z;
vec4 nativeValue116=-((r0).zzzz);r8.w=nativeValue116.w;
vec4 nativeValue117=((r3).xzwx)*((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww);r3.xyz=nativeValue117.xyz;
vec4 nativeValue118=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r3.w=nativeValue118.w;
vec4 nativeValue119=((r3).xyzw)+((r8).xyzw);r3.xyzw=nativeValue119.xyzw;
vec4 nativeValue120=((r3).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz));r8.xyz=nativeValue120.xyz;
vec4 nativeValue121=fma(-((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy),(r3).zxyz,-((r8).xyzx));r8.xyz=nativeValue121.xyz;
vec4 nativeValue122=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r3).xyzx,(r8).xyzx);r3.xyz=nativeValue122.xyz;
vec4 nativeValue123=fma((r3).wwww,-((C_cb9[int(floatBitsToInt(r0).y)+32]).xxyz),(r3).xxyz);r0.yzw=nativeValue123.yzw;
vec4 nativeValue124=((r0).yyzw)+(-((r6).xxyz));r0.yzw=nativeValue124.yzw;
vec4 nativeValue125=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r5.xw=nativeValue125.xw;
vec4 nativeValue126=((r5).zwyz)*(-((r7).yzxy));r3.xyz=nativeValue126.xyz;
vec4 nativeValue127=fma((r5).yzwy,-((r7).zxyz),-((r3).xyzx));r3.xyz=nativeValue127.xyz;
vec4 nativeValue128=vec4(dot(((r5).yzyy).xy,(-((r7).yzyy)).xy));r4.w=nativeValue128.w;
vec4 nativeValue129=-((r4).wwww);r3.w=nativeValue129.w;
vec4 nativeValue130=fma((r7).wwww,(r5).xyzw,(r3).xyzw);r3.xyzw=nativeValue130.xyzw;
vec4 nativeValue131=((r3).yzxy)*((r7).zxyz);r5.xyz=nativeValue131.xyz;
vec4 nativeValue132=fma((r7).yzxy,(r3).zxyz,-((r5).xyzx));r5.xyz=nativeValue132.xyz;
vec4 nativeValue133=fma((r7).wwww,(r3).xyzx,(r5).xyzx);r3.xyz=nativeValue133.xyz;
vec4 nativeValue134=fma((r3).wwww,(r7).xyzx,(r3).xyzx);r3.xyz=nativeValue134.xyz;
vec4 nativeValue135=((r0).yzwy)+((r3).xyzx);r3.xyz=nativeValue135.xyz;
vec4 nativeValue136=((r4).zzxy)*(-((r7).yyzx));r0.yzw=nativeValue136.yzw;
vec4 nativeValue137=fma((r4).yzxy,-((r7).zxyz),-((r0).yzwy));r5.xyz=nativeValue137.xyz;
vec4 nativeValue138=vec4(dot(((r4).xyzx).xyz,(-((r7).xyzx)).xyz));r0.y=nativeValue138.y;
vec4 nativeValue139=-((r0).yyyy);r5.w=nativeValue139.w;
vec4 nativeValue140=((r4).xyzx)*((r7).wwww);r4.xyz=nativeValue140.xyz;
vec4 nativeValue141=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r4.w=nativeValue141.w;
vec4 nativeValue142=((r4).xyzw)+((r5).xyzw);r4.xyzw=nativeValue142.xyzw;
vec4 nativeValue143=((r4).yyzx)*((r7).zzxy);r0.yzw=nativeValue143.yzw;
vec4 nativeValue144=fma((r7).yyzx,(r4).zzxy,-((r0).yyzw));r0.yzw=nativeValue144.yzw;
vec4 nativeValue145=fma((r7).wwww,(r4).xxyz,(r0).yyzw);r0.yzw=nativeValue145.yzw;
vec4 nativeValue146=fma((r4).wwww,(r7).xyzx,(r0).yzwy);r4.xyz=nativeValue146.xyz;
vec4 nativeValue147=uintBitsToFloat((floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx))<<(floatBitsToUint(uintBitsToFloat(uvec4(0x00000002u,0x00000002u,0x00000002u,0x00000002u)))&uvec4(31u)));r0.y=nativeValue147.y;
vec4 nativeValue148=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint((r0).xxxx)));r0.x=nativeValue148.x;
vec4 nativeValue149=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r4.w=nativeValue149.w;
uint nativeUavAddress150=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress150<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress150]=(r4).xyzw;
vec4 nativeValue151=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000001u,0x00000002u,0x00000003u)))));r0.yzw=nativeValue151.yzw;
vec4 nativeValue152=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r3.w=nativeValue152.w;
uint nativeUavAddress153=(floatBitsToUint((r0).yyyy)).x;
if(nativeUavAddress153<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress153]=(r3).xyzw;
vec4 nativeValue154=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.x=nativeValue154.x;
uint nativeUavAddress155=(floatBitsToUint((r0).zzzz)).x;
if(nativeUavAddress155<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress155]=(r1).xyzw;
vec4 nativeValue156=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.w=nativeValue156.w;
uint nativeUavAddress157=(floatBitsToUint((r0).wwww)).x;
if(nativeUavAddress157<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress157]=(r2).xyzw;
}
return;
}

void main(){d2SourceCompute();}
