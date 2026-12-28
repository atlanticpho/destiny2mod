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
vec4 r0,r1,r2,r3,r4,r5,r6,r7,r8,r9,r10;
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
vec4 nativeValue26=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue26.z;
vec4 nativeValue27=vec4(floatBitsToUint((r0).zzzz));r2.y=nativeValue27.y;
vec4 nativeValue28=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue28.z;
vec4 nativeValue29=vec4(floatBitsToUint((r0).zzzz));r2.z=nativeValue29.z;
vec4 nativeValue30=((r0).wwww)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r1.w=nativeValue30.w;
vec4 nativeValue31=fma((r0).wwww,uintBitsToFloat(uvec4(0x321c0000u,0x321c0000u,0x321c0000u,0x321c0000u)),uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.w=nativeValue31.w;
vec4 nativeValue32=((r2).yyzy)*(uintBitsToFloat(uvec4(0x00000000u,0x2f800000u,0x2f800000u,0x00000000u)));r3.yz=nativeValue32.yz;
vec4 nativeValue33=fma((r2).zzzz,uintBitsToFloat(uvec4(0x2efa5fa6u,0x30c55558u,0x2e4ccccdu,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0xc0a55558u,0x3d4ccccdu,0x00000000u)));r4.xyz=nativeValue33.xyz;
vec4 nativeValue34=uintBitsToFloat(uvec4(greaterThanEqual((r2).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x4f68f5c3u,0x4f800000u,0x00000000u))))*0xffffffffu);r5.xyz=nativeValue34.xyz;
vec4 nativeValue35=uintBitsToFloat((floatBitsToUint((r5).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r5.xyz=nativeValue35.xyz;
vec4 nativeValue36=((r5).yyyz)+((r5).xxxy);r2.zw=nativeValue36.zw;
vec4 nativeValue37=((r2).zzzw)+(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x358637bdu,0x358637bdu)));r2.zw=nativeValue37.zw;
vec4 nativeValue38=((r2).zzzw)*(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f000000u,0x3f000000u)));r2.zw=nativeValue38.zw;
vec4 nativeValue39=fract((r2).zzzw);r2.zw=nativeValue39.zw;
vec4 nativeValue40=((r4).xxxy)*((r2).zzzw);r2.zw=nativeValue40.zw;
vec4 nativeValue41=((r2).zzzw)*(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x40000000u,0x40000000u)));r2.zw=nativeValue41.zw;
vec4 nativeValue42=((r2).wwww)+((r2).zzzz);r2.z=nativeValue42.z;
vec4 nativeValue43=sourceSat(((r2).zzzz)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu))));r2.z=nativeValue43.z;
vec4 nativeValue44=fma((r2).zzzz,uintBitsToFloat(uvec4(0x41f00000u,0x41f00000u,0x41f00000u,0x41f00000u)),uintBitsToFloat(uvec4(0x41200000u,0x41200000u,0x41200000u,0x41200000u)));r2.z=nativeValue44.z;
vec4 nativeValue45=fma((r2).yyyy,uintBitsToFloat(uvec4(0x2f000000u,0x2f000000u,0x2f000000u,0x2f000000u)),uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r1.z=nativeValue45.z;
vec4 nativeValue46=(uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)))+((C_cb10[0]).xxxx);r2.y=nativeValue46.y;
vec4 nativeValue47=intBitsToFloat(sourceFtoi((r2).yyyy));r2.y=nativeValue47.y;
vec4 nativeValue48=((r2).xxzx)*(uintBitsToFloat(uvec4(0x2f800000u,0x00000000u,0x3c8ef998u,0x2ec104fau)));r2.xzw=nativeValue48.xzw;
vec4 nativeAngle49=(r2).wwww;
vec4 nativeValue49=sin(nativeAngle49);r4.x=nativeValue49.x;
vec4 nativeValue50=cos(nativeAngle49);r5.x=nativeValue50.x;
vec4 nativeValue51=((r4).xxxx)*(uintBitsToFloat(uvec4(0x00000000u,0x3f800000u,0x00000000u,0x00000000u)));r6.xyz=nativeValue51.xyz;
vec4 nativeValue52=((C_cb9[int(floatBitsToInt(r2).y)+32]).yzyx)*(-((C_cb9[int(floatBitsToInt(r2).y)+32]).zxzy));r4.xyw=nativeValue52.xyw;
vec4 nativeValue53=fma(-((C_cb9[int(floatBitsToInt(r2).y)+32]).yzyx),(C_cb9[int(floatBitsToInt(r2).y)+32]).zxzy,-((r4).xyxw));r4.xyw=nativeValue53.xyw;
vec4 nativeValue54=vec4(dot((-((C_cb9[int(floatBitsToInt(r2).y)+32]).xyzx)).xyz,((C_cb9[int(floatBitsToInt(r2).y)+32]).xyzx).xyz));r2.w=nativeValue54.w;
vec4 nativeValue55=-((r2).wwww);r7.w=nativeValue55.w;
vec4 nativeValue56=fma((C_cb9[int(floatBitsToInt(r2).y)+32]).wwww,(C_cb9[int(floatBitsToInt(r2).y)+32]).xyzx,(r4).xywx);r7.xyz=nativeValue56.xyz;
vec4 nativeValue57=(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x3f800000u)))*((C_cb9[int(floatBitsToInt(r2).y)+32]).xyzw);r8.xyzw=nativeValue57.xyzw;
vec4 nativeValue58=fma((C_cb9[int(floatBitsToInt(r2).y)+32]).wwww,(r8).xyzw,(r7).xyzw);r7.xyzw=nativeValue58.xyzw;
vec4 nativeValue59=((r6).yzzy)*((r7).zxyy);r8.xyzw=nativeValue59.xyzw;
vec4 nativeValue60=fma(-((r6).zzzy),(r7).yzyx,(r8).xyxz);r4.xyw=nativeValue60.xyw;
vec4 nativeValue61=-((r8).wwww);r8.w=nativeValue61.w;
vec4 nativeValue62=fma((r5).xxxx,(r7).xyzx,(r4).xywx);r8.xyz=nativeValue62.xyz;
vec4 nativeValue63=(r5).xxxx;r6.w=nativeValue63.w;
vec4 nativeValue64=fma((r7).wwww,(r6).xyzw,(r8).xyzw);r5.xyzw=nativeValue64.xyzw;
vec4 nativeValue65=((r5).yzyx)*((C_cb9[int(floatBitsToInt(r2).y)+32]).zxzy);r4.xyw=nativeValue65.xyw;
vec4 nativeValue66=fma((C_cb9[int(floatBitsToInt(r2).y)+32]).yzyx,(r5).zxzy,-((r4).xyxw));r4.xyw=nativeValue66.xyw;
vec4 nativeValue67=vec4(dot(((C_cb9[int(floatBitsToInt(r2).y)+32]).xyzx).xyz,((r5).xyzx).xyz));r2.w=nativeValue67.w;
vec4 nativeValue68=-((r2).wwww);r6.w=nativeValue68.w;
vec4 nativeValue69=fma((C_cb9[int(floatBitsToInt(r2).y)+32]).wwww,(r5).xyzx,(r4).xywx);r6.xyz=nativeValue69.xyz;
vec4 nativeValue70=fma((r5).wwww,(C_cb9[int(floatBitsToInt(r2).y)+32]).xyzw,(r6).xyzw);r5.xyzw=nativeValue70.xyzw;
vec4 nativeValue71=((r5).yzyx)*(uintBitsToFloat(uvec4(0x3e5c28f6u,0xbf400000u,0x00000000u,0x80000000u)));r4.xyw=nativeValue71.xyw;
vec4 nativeValue72=fma((r5).zxyz,uintBitsToFloat(uvec4(0x80000000u,0x3e5c28f6u,0xbf400000u,0x00000000u)),-((r4).xywx));r6.xyz=nativeValue72.xyz;
vec4 nativeValue73=vec4(dot((uintBitsToFloat(uvec4(0x3f400000u,0xbe5c28f6u,0x00000000u,0x00000000u))).xy,(-((r5).xzxx)).xy));r2.w=nativeValue73.w;
vec4 nativeValue74=-((r2).wwww);r6.w=nativeValue74.w;
vec4 nativeValue75=fma((r5).wwww,uintBitsToFloat(uvec4(0x3f400000u,0x00000000u,0xbe5c28f6u,0x00000000u)),(r6).xyzw);r6.xyzw=nativeValue75.xyzw;
vec4 nativeValue76=((r5).zxzy)*((r6).yzyx);r4.xyw=nativeValue76.xyw;
vec4 nativeValue77=fma((r5).yzyx,(r6).zxzy,-((r4).xyxw));r4.xyw=nativeValue77.xyw;
vec4 nativeValue78=fma((r5).wwww,(r6).xyxz,(r4).xyxw);r4.xyw=nativeValue78.xyw;
vec4 nativeValue79=fma((r6).wwww,(r5).xyxz,(r4).xyxw);r4.xyw=nativeValue79.xyw;
vec4 nativeValue80=((r4).xyxw)+((C_cb9[int(floatBitsToInt(r2).y)+0]).xyxz);r4.xyw=nativeValue80.xyw;
vec4 nativeValue81=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue81.z;
vec4 nativeValue82=vec4(floatBitsToUint((r0).zzzz));r2.y=nativeValue82.y;
vec4 nativeValue83=((r2).yyyy)*(uintBitsToFloat(uvec4(0x30c90fdbu,0x30c90fdbu,0x30c90fdbu,0x30c90fdbu)));r2.y=nativeValue83.y;
vec4 nativeAngle84=(r2).yyyy;
vec4 nativeValue84=sin(nativeAngle84);r6.x=nativeValue84.x;
vec4 nativeValue85=cos(nativeAngle84);r7.x=nativeValue85.x;
vec4 nativeValue86=((r4).zzzz)*((r6).xxxx);r6.y=nativeValue86.y;
vec4 nativeValue87=((r4).zzzz)*((r7).xxxx);r6.z=nativeValue87.z;
vec4 nativeValue88=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue88.z;
vec4 nativeValue89=vec4(floatBitsToUint((r0).zzzz));r2.y=nativeValue89.y;
vec4 nativeValue90=((r2).yyyy)*(uintBitsToFloat(uvec4(0x30c90fdbu,0x30c90fdbu,0x30c90fdbu,0x30c90fdbu)));r2.y=nativeValue90.y;
vec4 nativeValue91=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue91.z;
vec4 nativeValue92=vec4(floatBitsToUint((r0).zzzz));r0.z=nativeValue92.z;
vec4 nativeValue93=((r2).zzzz)*((r0).zzzz);r0.z=nativeValue93.z;
vec4 nativeValue94=((r0).zzzz)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r0.z=nativeValue94.z;
vec4 nativeAngle95=(r0).zzzz;
vec4 nativeValue95=sin(nativeAngle95);r7.x=nativeValue95.x;
vec4 nativeValue96=cos(nativeAngle95);r8.x=nativeValue96.x;
vec4 nativeAngle97=(r2).yyyy;
vec4 nativeValue97=sin(nativeAngle97);r9.x=nativeValue97.x;
vec4 nativeValue98=cos(nativeAngle97);r10.x=nativeValue98.x;
vec4 nativeValue99=((r7).xxxx)*((r9).xxxx);r8.y=nativeValue99.y;
vec4 nativeValue100=((r7).xxxx)*((r10).xxxx);r8.z=nativeValue100.z;
vec4 nativeValue101=((r0).wwww)*((r8).xxyz);r2.yzw=nativeValue101.yzw;
vec4 nativeValue102=((C_cb9[int(floatBitsToInt(r0).y)+0]).zxyz)*((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy);r7.xyz=nativeValue102.xyz;
vec4 nativeValue103=fma((C_cb9[int(floatBitsToInt(r0).y)+0]).yzxy,(C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz,-((r7).xyzx));r7.xyz=nativeValue103.xyz;
vec4 nativeValue104=vec4(dot(((C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx).xyz,((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx).xyz));r0.z=nativeValue104.z;
vec4 nativeValue105=-((r0).zzzz);r7.w=nativeValue105.w;
vec4 nativeValue106=(C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx;r8.xyz=nativeValue106.xyz;
vec4 nativeValue107=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r8.w=nativeValue107.w;
vec4 nativeValue108=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r8).xyzw,(r7).xyzw);r7.xyzw=nativeValue108.xyzw;
vec4 nativeValue109=((r7).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz));r8.xyz=nativeValue109.xyz;
vec4 nativeValue110=fma(-((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy),(r7).zxyz,-((r8).xyzx));r8.xyz=nativeValue110.xyz;
vec4 nativeValue111=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r7).xyzx,(r8).xyzx);r7.xyz=nativeValue111.xyz;
vec4 nativeValue112=fma((r7).wwww,-((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx),(r7).xyzx);r7.xyz=nativeValue112.xyz;
vec4 nativeValue113=((r5).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz));r8.xyz=nativeValue113.xyz;
vec4 nativeValue114=fma(-((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy),(r5).zxyz,-((r8).xyzx));r8.xyz=nativeValue114.xyz;
vec4 nativeValue115=vec4(dot((-((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx)).xyz,((r5).xyzx).xyz));r0.z=nativeValue115.z;
vec4 nativeValue116=-((r0).zzzz);r9.w=nativeValue116.w;
vec4 nativeValue117=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r5).xyzx,(r8).xyzx);r9.xyz=nativeValue117.xyz;
vec4 nativeValue118=(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x3f800000u)))*((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzw);r8.xyzw=nativeValue118.xyzw;
vec4 nativeValue119=fma((r5).wwww,(r8).xyzw,(r9).xyzw);r5.xyzw=nativeValue119.xyzw;
vec4 nativeValue120=((r4).wxyw)*((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy);r8.xyz=nativeValue120.xyz;
vec4 nativeValue121=fma((r4).ywxy,(C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz,-((r8).xyzx));r8.xyz=nativeValue121.xyz;
vec4 nativeValue122=vec4(dot(((r4).xywx).xyz,((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx).xyz));r0.z=nativeValue122.z;
vec4 nativeValue123=-((r0).zzzz);r8.w=nativeValue123.w;
vec4 nativeValue124=((r4).xywx)*((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww);r4.xyz=nativeValue124.xyz;
vec4 nativeValue125=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r4.w=nativeValue125.w;
vec4 nativeValue126=((r4).xyzw)+((r8).xyzw);r4.xyzw=nativeValue126.xyzw;
vec4 nativeValue127=((r4).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz));r8.xyz=nativeValue127.xyz;
vec4 nativeValue128=fma(-((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy),(r4).zxyz,-((r8).xyzx));r8.xyz=nativeValue128.xyz;
vec4 nativeValue129=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r4).xyzx,(r8).xyzx);r4.xyz=nativeValue129.xyz;
vec4 nativeValue130=fma((r4).wwww,-((C_cb9[int(floatBitsToInt(r0).y)+32]).xxyz),(r4).xxyz);r0.yzw=nativeValue130.yzw;
vec4 nativeValue131=((r0).yyzw)+(-((r7).xxyz));r0.yzw=nativeValue131.yzw;
vec4 nativeValue132=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r6.xw=nativeValue132.xw;
vec4 nativeValue133=(-((r5).yzxy))*((r6).zwyz);r4.xyz=nativeValue133.xyz;
vec4 nativeValue134=fma((r6).yzwy,-((r5).zxyz),-((r4).xyzx));r4.xyz=nativeValue134.xyz;
vec4 nativeValue135=vec4(dot(((r6).yzyy).xy,(-((r5).yzyy)).xy));r7.x=nativeValue135.x;
vec4 nativeValue136=-((r7).xxxx);r4.w=nativeValue136.w;
vec4 nativeValue137=fma((r5).wwww,(r6).xyzw,(r4).xyzw);r4.xyzw=nativeValue137.xyzw;
vec4 nativeValue138=((r4).yzxy)*((r5).zxyz);r6.xyz=nativeValue138.xyz;
vec4 nativeValue139=fma((r5).yzxy,(r4).zxyz,-((r6).xyzx));r6.xyz=nativeValue139.xyz;
vec4 nativeValue140=fma((r5).wwww,(r4).xyzx,(r6).xyzx);r4.xyz=nativeValue140.xyz;
vec4 nativeValue141=fma((r4).wwww,(r5).xyzx,(r4).xyzx);r4.xyz=nativeValue141.xyz;
vec4 nativeValue142=((r0).yzwy)+((r4).xyzx);r4.xyz=nativeValue142.xyz;
vec4 nativeValue143=((r2).wwyz)*(-((r5).yyzx));r0.yzw=nativeValue143.yzw;
vec4 nativeValue144=fma((r2).zwyz,-((r5).zxyz),-((r0).yzwy));r6.xyz=nativeValue144.xyz;
vec4 nativeValue145=vec4(dot(((r2).yzwy).xyz,(-((r5).xyzx)).xyz));r0.y=nativeValue145.y;
vec4 nativeValue146=-((r0).yyyy);r6.w=nativeValue146.w;
vec4 nativeValue147=((r2).yzwy)*((r5).wwww);r7.xyz=nativeValue147.xyz;
vec4 nativeValue148=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r7.w=nativeValue148.w;
vec4 nativeValue149=((r6).xyzw)+((r7).xyzw);r6.xyzw=nativeValue149.xyzw;
vec4 nativeValue150=((r5).zzxy)*((r6).yyzx);r0.yzw=nativeValue150.yzw;
vec4 nativeValue151=fma((r5).yyzx,(r6).zzxy,-((r0).yyzw));r0.yzw=nativeValue151.yzw;
vec4 nativeValue152=fma((r5).wwww,(r6).xxyz,(r0).yyzw);r0.yzw=nativeValue152.yzw;
vec4 nativeValue153=fma((r6).wwww,(r5).xyzx,(r0).yzwy);r5.xyz=nativeValue153.xyz;
vec4 nativeValue154=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000005u,0x00000005u,0x00000005u,0x00000005u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).xxxx));r0.x=nativeValue154.x;
vec4 nativeValue155=uintBitsToFloat(uvec4(0x47c35000u,0x47c35000u,0x47c35000u,0x47c35000u));r5.w=nativeValue155.w;
uint nativeUavAddress156=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress156<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress156]=(r5).xyzw;
vec4 nativeValue157=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r5.xyzw=nativeValue157.xyzw;
vec4 nativeValue158=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r4.w=nativeValue158.w;
uint nativeUavAddress159=(floatBitsToUint((r5).xxxx)).x;
if(nativeUavAddress159<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress159]=(r4).xyzw;
uint nativeUavAddress160=(floatBitsToUint((r5).yyyy)).x;
if(nativeUavAddress160<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress160]=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));
vec4 nativeValue161=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.y=nativeValue161.y;
uint nativeUavAddress162=(floatBitsToUint((r5).zzzz)).x;
if(nativeUavAddress162<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress162]=(r1).xyzw;
vec4 nativeValue163=(r2).xxxx;r3.x=nativeValue163.x;
vec4 nativeValue164=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r3.w=nativeValue164.w;
uint nativeUavAddress165=(floatBitsToUint((r5).wwww)).x;
if(nativeUavAddress165<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress165]=(r3).xyzw;
}
return;
}

void main(){d2SourceCompute();}
