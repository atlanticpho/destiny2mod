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
vec4 nativeValue24=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue24.z;
vec4 nativeValue25=vec4(floatBitsToUint((r0).zzzz));r2.x=nativeValue25.x;
vec4 nativeValue26=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue26.z;
vec4 nativeValue27=vec4(floatBitsToUint((r0).zzzz));r2.y=nativeValue27.y;
vec4 nativeValue28=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue28.z;
vec4 nativeValue29=vec4(floatBitsToUint((r0).zzzz));r2.z=nativeValue29.z;
vec4 nativeValue30=((r2).xyzx)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x00000000u)));r3.xyz=nativeValue30.xyz;
vec4 nativeValue31=fma((r2).yyyy,uintBitsToFloat(uvec4(0x2f3bab54u,0x3005aa43u,0x2f22d6cbu,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0xbf13355du,0x3eba5269u,0x00000000u)));r4.xyz=nativeValue31.xyz;
vec4 nativeValue32=uintBitsToFloat(uvec4(greaterThanEqual((r2).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x4ed9363fu,0x4f257ebbu,0x4f800000u))))*0xffffffffu);r5.xyzw=nativeValue32.xyzw;
vec4 nativeValue33=uintBitsToFloat((floatBitsToUint((r5).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r5.xyzw=nativeValue33.xyzw;
vec4 nativeValue34=((r5).yzwy)+((r5).xyzx);r5.xyz=nativeValue34.xyz;
vec4 nativeValue35=((r5).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r5.xyz=nativeValue35.xyz;
vec4 nativeValue36=((r5).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r5.xyz=nativeValue36.xyz;
vec4 nativeValue37=fract((r5).xyzx);r5.xyz=nativeValue37.xyz;
vec4 nativeValue38=((r4).xyzx)*((r5).xyzx);r4.xyz=nativeValue38.xyz;
vec4 nativeValue39=((r4).xxxy)+((r4).xxxy);r2.yw=nativeValue39.yw;
vec4 nativeValue40=((r2).wwww)+((r2).yyyy);r2.y=nativeValue40.y;
vec4 nativeValue41=sourceSat(fma((r4).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r2).yyyy));r2.y=nativeValue41.y;
vec4 nativeValue42=fma((r2).yyyy,uintBitsToFloat(uvec4(0x3ca3d70au,0x3ca3d70au,0x3ca3d70au,0x3ca3d70au)),uintBitsToFloat(uvec4(0xbc23d70au,0xbc23d70au,0xbc23d70au,0xbc23d70au)));r2.y=nativeValue42.y;
vec4 nativeValue43=((r0).wwww)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r1.w=nativeValue43.w;
vec4 nativeValue44=fma((r0).wwww,uintBitsToFloat(uvec4(0x2fa70d06u,0x2e44ec63u,0x30322984u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0x3ea812e0u,0xbfe45309u,0x00000000u)));r4.xyz=nativeValue44.xyz;
vec4 nativeValue45=uintBitsToFloat(uvec4(greaterThanEqual((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x4e970a3du,0x4f50a3d7u,0x4f800000u))))*0xffffffffu);r5.xyzw=nativeValue45.xyzw;
vec4 nativeValue46=uintBitsToFloat((floatBitsToUint((r5).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r5.xyzw=nativeValue46.xyzw;
vec4 nativeValue47=((r5).yzwy)+((r5).xyzx);r5.xyz=nativeValue47.xyz;
vec4 nativeValue48=((r5).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r5.xyz=nativeValue48.xyz;
vec4 nativeValue49=((r5).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r5.xyz=nativeValue49.xyz;
vec4 nativeValue50=fract((r5).xyzx);r5.xyz=nativeValue50.xyz;
vec4 nativeValue51=((r4).xyzx)*((r5).xyzx);r4.xyz=nativeValue51.xyz;
vec4 nativeValue52=((r4).xyxx)+((r4).xyxx);r4.xy=nativeValue52.xy;
vec4 nativeValue53=((r4).yyyy)+((r4).xxxx);r2.w=nativeValue53.w;
vec4 nativeValue54=sourceSat(fma((r4).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r2).wwww));r2.w=nativeValue54.w;
vec4 nativeValue55=fma((r2).wwww,uintBitsToFloat(uvec4(0xc2200000u,0xc2200000u,0xc2200000u,0xc2200000u)),uintBitsToFloat(uvec4(0x42dc0000u,0x42dc0000u,0x42dc0000u,0x42dc0000u)));r2.w=nativeValue55.w;
vec4 nativeValue56=((r2).wwww)*(uintBitsToFloat(uvec4(0x3c8ef998u,0x3c8ef998u,0x3c8ef998u,0x3c8ef998u)));r2.w=nativeValue56.w;
vec4 nativeValue57=fma((r2).zzzz,uintBitsToFloat(uvec4(0x2eb851ecu,0x30400000u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0xc0000000u,0x00000000u,0x00000000u)));r4.xy=nativeValue57.xy;
vec4 nativeValue58=uintBitsToFloat(uvec4(greaterThanEqual((r2).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x4f41f080u,0x4f800000u,0x00000000u))))*0xffffffffu);r5.xyz=nativeValue58.xyz;
vec4 nativeValue59=uintBitsToFloat((floatBitsToUint((r5).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r5.xyz=nativeValue59.xyz;
vec4 nativeValue60=((r5).yyyz)+((r5).xxxy);r4.zw=nativeValue60.zw;
vec4 nativeValue61=((r4).zzzw)+(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x358637bdu,0x358637bdu)));r4.zw=nativeValue61.zw;
vec4 nativeValue62=((r4).zzzw)*(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f000000u,0x3f000000u)));r4.zw=nativeValue62.zw;
vec4 nativeValue63=fract((r4).zzzw);r4.zw=nativeValue63.zw;
vec4 nativeValue64=((r4).xyxx)*((r4).zwzz);r4.xy=nativeValue64.xy;
vec4 nativeValue65=((r4).xyxx)*(uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x00000000u,0x00000000u)));r4.xy=nativeValue65.xy;
vec4 nativeValue66=((r4).yyyy)+((r4).xxxx);r2.z=nativeValue66.z;
vec4 nativeValue67=sourceSat(((r2).zzzz)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu))));r2.z=nativeValue67.z;
vec4 nativeValue68=fma((r2).zzzz,uintBitsToFloat(uvec4(0x3d4ccccdu,0x3d4ccccdu,0x3d4ccccdu,0x3d4ccccdu)),uintBitsToFloat(uvec4(0x3d4ccccdu,0x3d4ccccdu,0x3d4ccccdu,0x3d4ccccdu)));r2.z=nativeValue68.z;
vec4 nativeValue69=fma((r0).wwww,uintBitsToFloat(uvec4(0x2fd47ae1u,0x2eb4f723u,0x300f0f0fu,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0x3ea73d19u,0xbf9e1e1du,0x00000000u)));r4.xyz=nativeValue69.xyz;
vec4 nativeValue70=uintBitsToFloat(uvec4(greaterThanEqual((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x4e800000u,0x4f547ae1u,0x4f800000u))))*0xffffffffu);r5.xyzw=nativeValue70.xyzw;
vec4 nativeValue71=uintBitsToFloat((floatBitsToUint((r5).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r5.xyzw=nativeValue71.xyzw;
vec4 nativeValue72=((r5).yzwy)+((r5).xyzx);r5.xyz=nativeValue72.xyz;
vec4 nativeValue73=((r5).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r5.xyz=nativeValue73.xyz;
vec4 nativeValue74=((r5).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r5.xyz=nativeValue74.xyz;
vec4 nativeValue75=fract((r5).xyzx);r5.xyz=nativeValue75.xyz;
vec4 nativeValue76=((r4).xyzx)*((r5).xyzx);r4.xyz=nativeValue76.xyz;
vec4 nativeValue77=((r4).xyxx)+((r4).xyxx);r4.xy=nativeValue77.xy;
vec4 nativeValue78=((r4).yyyy)+((r4).xxxx);r0.w=nativeValue78.w;
vec4 nativeValue79=sourceSat(fma((r4).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r0).wwww));r0.w=nativeValue79.w;
vec4 nativeValue80=((r0).wwww)+(uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)));r1.z=nativeValue80.z;
vec4 nativeValue81=(uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)))+((C_cb10[0]).xxxx);r0.w=nativeValue81.w;
vec4 nativeValue82=intBitsToFloat(sourceFtoi((r0).wwww));r0.w=nativeValue82.w;
vec4 nativeValue83=((C_cb9[int(floatBitsToInt(r0).w)+32]).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).w)+32]).zxyz));r4.xyz=nativeValue83.xyz;
vec4 nativeValue84=fma(-((C_cb9[int(floatBitsToInt(r0).w)+32]).yzxy),(C_cb9[int(floatBitsToInt(r0).w)+32]).zxyz,-((r4).xyzx));r4.xyz=nativeValue84.xyz;
vec4 nativeValue85=vec4(dot((-((C_cb9[int(floatBitsToInt(r0).w)+32]).xyzx)).xyz,((C_cb9[int(floatBitsToInt(r0).w)+32]).xyzx).xyz));r4.w=nativeValue85.w;
vec4 nativeValue86=-((r4).wwww);r5.w=nativeValue86.w;
vec4 nativeValue87=fma((C_cb9[int(floatBitsToInt(r0).w)+32]).wwww,(C_cb9[int(floatBitsToInt(r0).w)+32]).xyzx,(r4).xyzx);r5.xyz=nativeValue87.xyz;
vec4 nativeValue88=(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x3f800000u)))*((C_cb9[int(floatBitsToInt(r0).w)+32]).xyzw);r4.xyzw=nativeValue88.xyzw;
vec4 nativeValue89=fma((C_cb9[int(floatBitsToInt(r0).w)+32]).wwww,(r4).xyzw,(r5).xyzw);r4.xyzw=nativeValue89.xyzw;
vec4 nativeValue90=((r4).zxyy)*(uintBitsToFloat(uvec4(0x3f3504f3u,0x00000000u,0x00000000u,0x3f3504f3u)));r5.xyzw=nativeValue90.xyzw;
vec4 nativeValue91=fma(-((r4).yzxy),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f3504f3u,0x00000000u)),(r5).xyzx);r5.xyz=nativeValue91.xyz;
vec4 nativeValue92=-((r5).wwww);r6.w=nativeValue92.w;
vec4 nativeValue93=fma((r4).xyzx,uintBitsToFloat(uvec4(0x3f3504f4u,0x3f3504f4u,0x3f3504f4u,0x00000000u)),(r5).xyzx);r6.xyz=nativeValue93.xyz;
vec4 nativeValue94=fma((r4).wwww,uintBitsToFloat(uvec4(0x00000000u,0x3f3504f3u,0x00000000u,0x3f3504f4u)),(r6).xyzw);r4.xyzw=nativeValue94.xyzw;
vec4 nativeValue95=((r4).yzxy)*((C_cb9[int(floatBitsToInt(r0).w)+32]).zxyz);r5.xyz=nativeValue95.xyz;
vec4 nativeValue96=fma((C_cb9[int(floatBitsToInt(r0).w)+32]).yzxy,(r4).zxyz,-((r5).xyzx));r5.xyz=nativeValue96.xyz;
vec4 nativeValue97=vec4(dot(((C_cb9[int(floatBitsToInt(r0).w)+32]).xyzx).xyz,((r4).xyzx).xyz));r5.w=nativeValue97.w;
vec4 nativeValue98=-((r5).wwww);r6.w=nativeValue98.w;
vec4 nativeValue99=fma((C_cb9[int(floatBitsToInt(r0).w)+32]).wwww,(r4).xyzx,(r5).xyzx);r6.xyz=nativeValue99.xyz;
vec4 nativeValue100=fma((r4).wwww,(C_cb9[int(floatBitsToInt(r0).w)+32]).xyzw,(r6).xyzw);r4.xyzw=nativeValue100.xyzw;
vec4 nativeValue101=fma((r2).xxxx,uintBitsToFloat(uvec4(0xb972b9d6u,0xb972b9d6u,0xb972b9d6u,0xb972b9d6u)),uintBitsToFloat(uvec4(0x47b08728u,0x47b08728u,0x47b08728u,0x47b08728u)));r5.x=nativeValue101.x;
vec4 nativeValue102=uintBitsToFloat(uvec4(greaterThanEqual((r2).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x4dba2df9u,0x4dba2e7fu))))*0xffffffffu);r5.yzw=nativeValue102.yzw;
vec4 nativeValue103=uintBitsToFloat((floatBitsToUint((r5).yyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r5.yzw=nativeValue103.yzw;
vec4 nativeValue104=((r5).zzwz)+((r5).yyzy);r5.yz=nativeValue104.yz;
vec4 nativeValue105=((r5).yyzy)+(uintBitsToFloat(uvec4(0x00000000u,0x358637bdu,0x358637bdu,0x00000000u)));r5.yz=nativeValue105.yz;
vec4 nativeValue106=((r5).yyzy)*(uintBitsToFloat(uvec4(0x00000000u,0x3f000000u,0x3f000000u,0x00000000u)));r5.yz=nativeValue106.yz;
vec4 nativeValue107=fract((r5).yzyy);r6.xy=nativeValue107.xy;
vec4 nativeValue108=((r5).xxxx)*((r6).yyyy);r6.z=nativeValue108.z;
vec4 nativeValue109=((r6).xzxx)+((r6).xzxx);r5.xy=nativeValue109.xy;
vec4 nativeValue110=sourceSat(((r5).yyyy)+((r5).xxxx));r2.x=nativeValue110.x;
vec4 nativeValue111=fma((r2).xxxx,uintBitsToFloat(uvec4(0x3ecccccdu,0x3ee66666u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0xbe4ccccdu,0xbe4ccccdu,0x00000000u,0x00000000u)));r5.xyz=nativeValue111.xyz;
vec4 nativeValue112=((r5).zxyz)*(-((C_cb9[int(floatBitsToInt(r0).w)+32]).yzxy));r6.xyz=nativeValue112.xyz;
vec4 nativeValue113=fma((r5).yzxy,-((C_cb9[int(floatBitsToInt(r0).w)+32]).zxyz),-((r6).xyzx));r6.xyz=nativeValue113.xyz;
vec4 nativeValue114=vec4(dot(((r5).xyxx).xy,(-((C_cb9[int(floatBitsToInt(r0).w)+32]).xyxx)).xy));r2.x=nativeValue114.x;
vec4 nativeValue115=-((r2).xxxx);r6.w=nativeValue115.w;
vec4 nativeValue116=((r5).xyzx)*((C_cb9[int(floatBitsToInt(r0).w)+32]).wwww);r5.xyz=nativeValue116.xyz;
vec4 nativeValue117=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r5.w=nativeValue117.w;
vec4 nativeValue118=((r5).xyzw)+((r6).xyzw);r5.xyzw=nativeValue118.xyzw;
vec4 nativeValue119=((r5).yzxy)*((C_cb9[int(floatBitsToInt(r0).w)+32]).zxyz);r6.xyz=nativeValue119.xyz;
vec4 nativeValue120=fma((C_cb9[int(floatBitsToInt(r0).w)+32]).yzxy,(r5).zxyz,-((r6).xyzx));r6.xyz=nativeValue120.xyz;
vec4 nativeValue121=fma((C_cb9[int(floatBitsToInt(r0).w)+32]).wwww,(r5).xyzx,(r6).xyzx);r5.xyz=nativeValue121.xyz;
vec4 nativeValue122=fma((r5).wwww,(C_cb9[int(floatBitsToInt(r0).w)+32]).xyzx,(r5).xyzx);r5.xyz=nativeValue122.xyz;
vec4 nativeValue123=((r5).xyzx)+((C_cb9[int(floatBitsToInt(r0).w)+0]).xyzx);r5.xyz=nativeValue123.xyz;
vec4 nativeValue124=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue124.z;
vec4 nativeValue125=vec4(floatBitsToUint((r0).zzzz));r0.z=nativeValue125.z;
vec4 nativeValue126=((r0).zzzz)*(uintBitsToFloat(uvec4(0x30c90fdbu,0x30c90fdbu,0x30c90fdbu,0x30c90fdbu)));r0.z=nativeValue126.z;
vec4 nativeAngle127=(r0).zzzz;
vec4 nativeValue127=sin(nativeAngle127);r2.x=nativeValue127.x;
vec4 nativeValue128=cos(nativeAngle127);r6.x=nativeValue128.x;
vec4 nativeValue129=((r2).zzzz)*((r2).xxxx);r7.y=nativeValue129.y;
vec4 nativeValue130=((r2).zzzz)*((r6).xxxx);r7.z=nativeValue130.z;
vec4 nativeAngle131=(r2).wwww;
vec4 nativeValue131=sin(nativeAngle131);r2.x=nativeValue131.x;
vec4 nativeValue132=cos(nativeAngle131);r6.x=nativeValue132.x;
vec4 nativeValue133=vec4(dot(((r7).yzyy).xy,((r7).yzyy).xy));r0.z=nativeValue133.z;
vec4 nativeValue134=sqrt((r0).zzzz);r0.z=nativeValue134.z;
vec4 nativeValue135=sourceMax((r0).zzzz,uintBitsToFloat(uvec4(0x38d1b717u,0x38d1b717u,0x38d1b717u,0x38d1b717u)));r0.z=nativeValue135.z;
vec4 nativeValue136=((r7).yyyz)/((r0).zzzz);r0.zw=nativeValue136.zw;
vec4 nativeValue137=((r2).xxxx)*((r0).zzwz);r6.yz=nativeValue137.yz;
vec4 nativeValue138=((r2).yyyy)*((r6).xyzx);r2.xyz=nativeValue138.xyz;
vec4 nativeValue139=((C_cb9[int(floatBitsToInt(r0).y)+0]).zxyz)*((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy);r6.xyz=nativeValue139.xyz;
vec4 nativeValue140=fma((C_cb9[int(floatBitsToInt(r0).y)+0]).yzxy,(C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz,-((r6).xyzx));r6.xyz=nativeValue140.xyz;
vec4 nativeValue141=vec4(dot(((C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx).xyz,((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx).xyz));r0.z=nativeValue141.z;
vec4 nativeValue142=-((r0).zzzz);r6.w=nativeValue142.w;
vec4 nativeValue143=(C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx;r8.xyz=nativeValue143.xyz;
vec4 nativeValue144=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r8.w=nativeValue144.w;
vec4 nativeValue145=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r8).xyzw,(r6).xyzw);r6.xyzw=nativeValue145.xyzw;
vec4 nativeValue146=((r6).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz));r8.xyz=nativeValue146.xyz;
vec4 nativeValue147=fma(-((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy),(r6).zxyz,-((r8).xyzx));r8.xyz=nativeValue147.xyz;
vec4 nativeValue148=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r6).xyzx,(r8).xyzx);r6.xyz=nativeValue148.xyz;
vec4 nativeValue149=fma((r6).wwww,-((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx),(r6).xyzx);r6.xyz=nativeValue149.xyz;
vec4 nativeValue150=((r4).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz));r8.xyz=nativeValue150.xyz;
vec4 nativeValue151=fma(-((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy),(r4).zxyz,-((r8).xyzx));r8.xyz=nativeValue151.xyz;
vec4 nativeValue152=vec4(dot((-((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx)).xyz,((r4).xyzx).xyz));r0.z=nativeValue152.z;
vec4 nativeValue153=-((r0).zzzz);r9.w=nativeValue153.w;
vec4 nativeValue154=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r4).xyzx,(r8).xyzx);r9.xyz=nativeValue154.xyz;
vec4 nativeValue155=(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x3f800000u)))*((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzw);r8.xyzw=nativeValue155.xyzw;
vec4 nativeValue156=fma((r4).wwww,(r8).xyzw,(r9).xyzw);r4.xyzw=nativeValue156.xyzw;
vec4 nativeValue157=((r5).zxyz)*((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy);r8.xyz=nativeValue157.xyz;
vec4 nativeValue158=fma((r5).yzxy,(C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz,-((r8).xyzx));r8.xyz=nativeValue158.xyz;
vec4 nativeValue159=vec4(dot(((r5).xyzx).xyz,((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx).xyz));r0.z=nativeValue159.z;
vec4 nativeValue160=-((r0).zzzz);r8.w=nativeValue160.w;
vec4 nativeValue161=((r5).xyzx)*((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww);r5.xyz=nativeValue161.xyz;
vec4 nativeValue162=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r5.w=nativeValue162.w;
vec4 nativeValue163=((r5).xyzw)+((r8).xyzw);r5.xyzw=nativeValue163.xyzw;
vec4 nativeValue164=((r5).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz));r8.xyz=nativeValue164.xyz;
vec4 nativeValue165=fma(-((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy),(r5).zxyz,-((r8).xyzx));r8.xyz=nativeValue165.xyz;
vec4 nativeValue166=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r5).xyzx,(r8).xyzx);r5.xyz=nativeValue166.xyz;
vec4 nativeValue167=fma((r5).wwww,-((C_cb9[int(floatBitsToInt(r0).y)+32]).xxyz),(r5).xxyz);r0.yzw=nativeValue167.yzw;
vec4 nativeValue168=((r0).yyzw)+(-((r6).xxyz));r0.yzw=nativeValue168.yzw;
vec4 nativeValue169=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r7.xw=nativeValue169.xw;
vec4 nativeValue170=(-((r4).yzxy))*((r7).zwyz);r5.xyz=nativeValue170.xyz;
vec4 nativeValue171=fma((r7).yzwy,-((r4).zxyz),-((r5).xyzx));r5.xyz=nativeValue171.xyz;
vec4 nativeValue172=vec4(dot(((r7).yzyy).xy,(-((r4).yzyy)).xy));r2.w=nativeValue172.w;
vec4 nativeValue173=-((r2).wwww);r5.w=nativeValue173.w;
vec4 nativeValue174=fma((r4).wwww,(r7).xyzw,(r5).xyzw);r5.xyzw=nativeValue174.xyzw;
vec4 nativeValue175=((r4).zxyz)*((r5).yzxy);r6.xyz=nativeValue175.xyz;
vec4 nativeValue176=fma((r4).yzxy,(r5).zxyz,-((r6).xyzx));r6.xyz=nativeValue176.xyz;
vec4 nativeValue177=fma((r4).wwww,(r5).xyzx,(r6).xyzx);r5.xyz=nativeValue177.xyz;
vec4 nativeValue178=fma((r5).wwww,(r4).xyzx,(r5).xyzx);r5.xyz=nativeValue178.xyz;
vec4 nativeValue179=((r0).yzwy)+((r5).xyzx);r5.xyz=nativeValue179.xyz;
vec4 nativeValue180=((r2).zzxy)*(-((r4).yyzx));r0.yzw=nativeValue180.yzw;
vec4 nativeValue181=fma((r2).yzxy,-((r4).zxyz),-((r0).yzwy));r6.xyz=nativeValue181.xyz;
vec4 nativeValue182=vec4(dot(((r2).xyzx).xyz,(-((r4).xyzx)).xyz));r0.y=nativeValue182.y;
vec4 nativeValue183=-((r0).yyyy);r6.w=nativeValue183.w;
vec4 nativeValue184=((r2).xyzx)*((r4).wwww);r2.xyz=nativeValue184.xyz;
vec4 nativeValue185=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.w=nativeValue185.w;
vec4 nativeValue186=((r2).xyzw)+((r6).xyzw);r2.xyzw=nativeValue186.xyzw;
vec4 nativeValue187=((r2).yyzx)*((r4).zzxy);r0.yzw=nativeValue187.yzw;
vec4 nativeValue188=fma((r4).yyzx,(r2).zzxy,-((r0).yyzw));r0.yzw=nativeValue188.yzw;
vec4 nativeValue189=fma((r4).wwww,(r2).xxyz,(r0).yyzw);r0.yzw=nativeValue189.yzw;
vec4 nativeValue190=fma((r2).wwww,(r4).xyzx,(r0).yzwy);r2.xyz=nativeValue190.xyz;
vec4 nativeValue191=uintBitsToFloat((floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx))<<(floatBitsToUint(uintBitsToFloat(uvec4(0x00000002u,0x00000002u,0x00000002u,0x00000002u)))&uvec4(31u)));r0.y=nativeValue191.y;
vec4 nativeValue192=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint((r0).xxxx)));r0.x=nativeValue192.x;
vec4 nativeValue193=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.w=nativeValue193.w;
uint nativeUavAddress194=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress194<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress194]=(r2).xyzw;
vec4 nativeValue195=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000001u,0x00000002u,0x00000003u)))));r0.yzw=nativeValue195.yzw;
vec4 nativeValue196=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r5.w=nativeValue196.w;
uint nativeUavAddress197=(floatBitsToUint((r0).yyyy)).x;
if(nativeUavAddress197<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress197]=(r5).xyzw;
vec4 nativeValue198=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.x=nativeValue198.x;
uint nativeUavAddress199=(floatBitsToUint((r0).zzzz)).x;
if(nativeUavAddress199<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress199]=(r1).xyzw;
vec4 nativeValue200=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r3.w=nativeValue200.w;
uint nativeUavAddress201=(floatBitsToUint((r0).wwww)).x;
if(nativeUavAddress201<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress201]=(r3).xyzw;
}
return;
}

void main(){d2SourceCompute();}
