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
vec4 nativeValue24=((r0).wwww)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r1.z=nativeValue24.z;
vec4 nativeValue25=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue25.z;
vec4 nativeValue26=vec4(floatBitsToUint((r0).zzzz));r0.w=nativeValue26.w;
vec4 nativeValue27=((r0).wwww)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r1.w=nativeValue27.w;
vec4 nativeValue28=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue28.z;
vec4 nativeValue29=vec4(floatBitsToUint((r0).zzzz));r0.w=nativeValue29.w;
vec4 nativeValue30=((r0).wwww)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r2.x=nativeValue30.x;
vec4 nativeValue31=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue31.z;
vec4 nativeValue32=vec4(floatBitsToUint((r0).zzzz));r0.w=nativeValue32.w;
vec4 nativeValue33=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue33.z;
vec4 nativeValue34=vec4(floatBitsToUint((r0).zzzz));r3.x=nativeValue34.x;
vec4 nativeValue35=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue35.z;
vec4 nativeValue36=vec4(floatBitsToUint((r0).zzzz));r3.y=nativeValue36.y;
vec4 nativeValue37=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue37.z;
vec4 nativeValue38=vec4(floatBitsToUint((r0).zzzz));r3.z=nativeValue38.z;
vec4 nativeValue39=((r3).zzzz)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r4.x=nativeValue39.x;
vec4 nativeValue40=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue40.z;
vec4 nativeValue41=vec4(floatBitsToUint((r0).zzzz));r3.z=nativeValue41.z;
vec4 nativeValue42=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue42.z;
vec4 nativeValue43=vec4(floatBitsToUint((r0).zzzz));r3.w=nativeValue43.w;
vec4 nativeValue44=((r3).zzwz)*(uintBitsToFloat(uvec4(0x00000000u,0x2f800000u,0x2f800000u,0x00000000u)));r4.yz=nativeValue44.yz;
vec4 nativeValue45=((r3).xxxy)*(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x2f800000u,0x2f800000u)));r2.zw=nativeValue45.zw;
vec4 nativeValue46=fma((r3).xxxx,uintBitsToFloat(uvec4(0x2fde9bd0u,0x30132060u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0xbf3d37a0u,0xbfa640c0u,0x00000000u,0x00000000u)));r5.xy=nativeValue46.xy;
vec4 nativeValue47=uintBitsToFloat(uvec4(greaterThanEqual((r3).xxxx,uintBitsToFloat(uvec4(0x4ed9999au,0x00000000u,0x00000000u,0x4f10a3d7u))))*0xffffffffu);r3.xw=nativeValue47.xw;
vec4 nativeValue48=mix(uintBitsToFloat(uvec4(0x350637bdu,0x00000000u,0x00000000u,0x350637bdu)),uintBitsToFloat(uvec4(0x3f000008u,0x00000000u,0x00000000u,0x3f000008u)),notEqual(floatBitsToUint((r3).xxxw),uvec4(0u)));r3.xw=nativeValue48.xw;
vec4 nativeValue49=((r5).xxxy)*((r3).xxxw);r3.xw=nativeValue49.xw;
vec4 nativeValue50=sourceSat(fma((r3).xxxw,uintBitsToFloat(uvec4(0x40000000u,0x00000000u,0x00000000u,0x40000000u)),uintBitsToFloat(uvec4(0x358637bdu,0x00000000u,0x00000000u,0x358637bdu))));r3.xw=nativeValue50.xw;
vec4 nativeValue51=fma((r3).xxxw,uintBitsToFloat(uvec4(0xc0400000u,0x00000000u,0x00000000u,0xc1200000u)),uintBitsToFloat(uvec4(0x40c00000u,0x00000000u,0x00000000u,0x42a00000u)));r3.xw=nativeValue51.xw;
vec4 nativeValue52=((r3).wwww)*(uintBitsToFloat(uvec4(0x3c8ef998u,0x3c8ef998u,0x3c8ef998u,0x3c8ef998u)));r3.w=nativeValue52.w;
vec4 nativeValue53=((r0).wwww)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r2.y=nativeValue53.y;
vec4 nativeValue54=fma((r0).wwww,uintBitsToFloat(uvec4(0x304b6db5u,0x2ec0d4bbu,0x303c71c9u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0x3ec8d802u,0xbff8e393u,0x00000000u)));r5.xyz=nativeValue54.xyz;
vec4 nativeValue55=uintBitsToFloat(uvec4(greaterThanEqual((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x4e0f5c29u,0x4f68f5c3u,0x4f800000u))))*0xffffffffu);r6.xyzw=nativeValue55.xyzw;
vec4 nativeValue56=uintBitsToFloat((floatBitsToUint((r6).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r6.xyzw=nativeValue56.xyzw;
vec4 nativeValue57=((r6).yzwy)+((r6).xyzx);r6.xyz=nativeValue57.xyz;
vec4 nativeValue58=((r6).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r6.xyz=nativeValue58.xyz;
vec4 nativeValue59=((r6).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r6.xyz=nativeValue59.xyz;
vec4 nativeValue60=fract((r6).xyzx);r6.xyz=nativeValue60.xyz;
vec4 nativeValue61=((r5).xyzx)*((r6).xyzx);r5.xyz=nativeValue61.xyz;
vec4 nativeValue62=((r5).xyxx)+((r5).xyxx);r5.xy=nativeValue62.xy;
vec4 nativeValue63=((r5).yyyy)+((r5).xxxx);r5.x=nativeValue63.x;
vec4 nativeValue64=sourceSat(fma((r5).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r5).xxxx));r5.x=nativeValue64.x;
vec4 nativeValue65=fma((r5).xxxx,uintBitsToFloat(uvec4(0x40400000u,0x40400000u,0x40400000u,0x40400000u)),uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)));r5.x=nativeValue65.x;
vec4 nativeValue66=fma((r3).yyyy,uintBitsToFloat(uvec4(0x2f000000u,0x2f000000u,0x2f000000u,0x2f000000u)),uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r1.y=nativeValue66.y;
vec4 nativeValue67=(uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)))+((C_cb10[0]).xxxx);r3.y=nativeValue67.y;
vec4 nativeValue68=intBitsToFloat(sourceFtoi((r3).yyyy));r3.y=nativeValue68.y;
vec4 nativeValue69=fma((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x30c00000u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0xc0400000u,0x00000000u,0x00000000u)));r5.yzw=nativeValue69.yzw;
vec4 nativeValue70=((r5).wwyy)*(-((C_cb9[int(floatBitsToInt(r3).y)+32]).zxyx));r6.xyzw=nativeValue70.xyzw;
vec4 nativeValue71=fma(-((r5).wyww),-((C_cb9[int(floatBitsToInt(r3).y)+32]).yzxy),(r6).xyzx);r7.xyz=nativeValue71.xyz;
vec4 nativeValue72=-((r6).wwww);r7.w=nativeValue72.w;
vec4 nativeValue73=((r5).yzwy)*((C_cb9[int(floatBitsToInt(r3).y)+32]).wwww);r6.xyz=nativeValue73.xyz;
vec4 nativeValue74=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r6.w=nativeValue74.w;
vec4 nativeValue75=((r6).xyzw)+((r7).xyzw);r6.xyzw=nativeValue75.xyzw;
vec4 nativeValue76=((r6).yyzx)*((C_cb9[int(floatBitsToInt(r3).y)+32]).zzxy);r5.yzw=nativeValue76.yzw;
vec4 nativeValue77=fma((C_cb9[int(floatBitsToInt(r3).y)+32]).yyzx,(r6).zzxy,-((r5).yyzw));r5.yzw=nativeValue77.yzw;
vec4 nativeValue78=fma((C_cb9[int(floatBitsToInt(r3).y)+32]).wwww,(r6).xxyz,(r5).yyzw);r5.yzw=nativeValue78.yzw;
vec4 nativeValue79=fma((r6).wwww,(C_cb9[int(floatBitsToInt(r3).y)+32]).xxyz,(r5).yyzw);r5.yzw=nativeValue79.yzw;
vec4 nativeValue80=((r5).yyzw)+((C_cb9[int(floatBitsToInt(r3).y)+0]).xxyz);r5.yzw=nativeValue80.yzw;
vec4 nativeValue81=fma((r3).zzzz,uintBitsToFloat(uvec4(0x2e97b41cu,0x3066969au,0x2e3def85u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0xbf985ec4u,0x3f50841fu,0x00000000u)));r6.xyz=nativeValue81.xyz;
vec4 nativeValue82=uintBitsToFloat(uvec4(greaterThanEqual((r3).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x4eb851ecu,0x4f162fcfu,0x4f800000u))))*0xffffffffu);r7.xyzw=nativeValue82.xyzw;
vec4 nativeValue83=uintBitsToFloat((floatBitsToUint((r7).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r7.xyzw=nativeValue83.xyzw;
vec4 nativeValue84=((r7).yzwy)+((r7).xyzx);r7.xyz=nativeValue84.xyz;
vec4 nativeValue85=((r7).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r7.xyz=nativeValue85.xyz;
vec4 nativeValue86=((r7).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r7.xyz=nativeValue86.xyz;
vec4 nativeValue87=fract((r7).xyzx);r7.xyz=nativeValue87.xyz;
vec4 nativeValue88=((r6).xyzx)*((r7).xyzx);r6.xyz=nativeValue88.xyz;
vec4 nativeValue89=((r6).xyxx)+((r6).xyxx);r6.xy=nativeValue89.xy;
vec4 nativeValue90=((r6).yyyy)+((r6).xxxx);r0.w=nativeValue90.w;
vec4 nativeValue91=sourceSat(fma((r6).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r0).wwww));r0.w=nativeValue91.w;
vec4 nativeValue92=fma((r0).wwww,uintBitsToFloat(uvec4(0xbe4ccccdu,0xbe4ccccdu,0xbe4ccccdu,0xbe4ccccdu)),uintBitsToFloat(uvec4(0x3dcccccdu,0x3dcccccdu,0x3dcccccdu,0x3dcccccdu)));r6.z=nativeValue92.z;
vec4 nativeValue93=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue93.z;
vec4 nativeValue94=vec4(floatBitsToUint((r0).zzzz));r0.z=nativeValue94.z;
vec4 nativeValue95=((r0).zzzz)*(uintBitsToFloat(uvec4(0x30c90fdbu,0x30c90fdbu,0x30c90fdbu,0x30c90fdbu)));r0.z=nativeValue95.z;
vec4 nativeAngle96=(r0).zzzz;
vec4 nativeValue96=sin(nativeAngle96);r7.x=nativeValue96.x;
vec4 nativeValue97=cos(nativeAngle96);r8.x=nativeValue97.x;
vec4 nativeValue98=((r5).xxxx)*((r7).xxxx);r7.y=nativeValue98.y;
vec4 nativeValue99=((r5).xxxx)*((r8).xxxx);r7.z=nativeValue99.z;
vec4 nativeAngle100=(r3).wwww;
vec4 nativeValue100=sin(nativeAngle100);r5.x=nativeValue100.x;
vec4 nativeValue101=cos(nativeAngle100);r8.x=nativeValue101.x;
vec4 nativeValue102=vec4(dot(((r7).yzyy).xy,((r7).yzyy).xy));r0.z=nativeValue102.z;
vec4 nativeValue103=sqrt((r0).zzzz);r0.z=nativeValue103.z;
vec4 nativeValue104=sourceMax((r0).zzzz,uintBitsToFloat(uvec4(0x38d1b717u,0x38d1b717u,0x38d1b717u,0x38d1b717u)));r0.z=nativeValue104.z;
vec4 nativeValue105=((r7).yyyz)/((r0).zzzz);r0.zw=nativeValue105.zw;
vec4 nativeValue106=((r5).xxxx)*((r0).zzwz);r8.yz=nativeValue106.yz;
vec4 nativeValue107=((r3).xxxx)*((r8).xxyz);r3.xzw=nativeValue107.xzw;
vec4 nativeValue108=((C_cb9[int(floatBitsToInt(r0).y)+0]).zxyz)*((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy);r8.xyz=nativeValue108.xyz;
vec4 nativeValue109=fma((C_cb9[int(floatBitsToInt(r0).y)+0]).yzxy,(C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz,-((r8).xyzx));r8.xyz=nativeValue109.xyz;
vec4 nativeValue110=vec4(dot(((C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx).xyz,((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx).xyz));r0.z=nativeValue110.z;
vec4 nativeValue111=-((r0).zzzz);r8.w=nativeValue111.w;
vec4 nativeValue112=(C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx;r9.xyz=nativeValue112.xyz;
vec4 nativeValue113=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r9.w=nativeValue113.w;
vec4 nativeValue114=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r9).xyzw,(r8).xyzw);r8.xyzw=nativeValue114.xyzw;
vec4 nativeValue115=((r8).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz));r9.xyz=nativeValue115.xyz;
vec4 nativeValue116=fma(-((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy),(r8).zxyz,-((r9).xyzx));r9.xyz=nativeValue116.xyz;
vec4 nativeValue117=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r8).xyzx,(r9).xyzx);r8.xyz=nativeValue117.xyz;
vec4 nativeValue118=fma((r8).wwww,-((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx),(r8).xyzx);r8.xyz=nativeValue118.xyz;
vec4 nativeValue119=((C_cb9[int(floatBitsToInt(r3).y)+32]).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz));r9.xyz=nativeValue119.xyz;
vec4 nativeValue120=fma(-((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy),(C_cb9[int(floatBitsToInt(r3).y)+32]).zxyz,-((r9).xyzx));r9.xyz=nativeValue120.xyz;
vec4 nativeValue121=vec4(dot((-((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx)).xyz,((C_cb9[int(floatBitsToInt(r3).y)+32]).xyzx).xyz));r0.z=nativeValue121.z;
vec4 nativeValue122=-((r0).zzzz);r10.w=nativeValue122.w;
vec4 nativeValue123=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(C_cb9[int(floatBitsToInt(r3).y)+32]).xyzx,(r9).xyzx);r10.xyz=nativeValue123.xyz;
vec4 nativeValue124=(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x3f800000u)))*((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzw);r9.xyzw=nativeValue124.xyzw;
vec4 nativeValue125=fma((C_cb9[int(floatBitsToInt(r3).y)+32]).wwww,(r9).xyzw,(r10).xyzw);r9.xyzw=nativeValue125.xyzw;
vec4 nativeValue126=((r5).wyzw)*((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy);r10.xyz=nativeValue126.xyz;
vec4 nativeValue127=fma((r5).zwyz,(C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz,-((r10).xyzx));r10.xyz=nativeValue127.xyz;
vec4 nativeValue128=vec4(dot(((r5).yzwy).xyz,((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx).xyz));r0.z=nativeValue128.z;
vec4 nativeValue129=-((r0).zzzz);r10.w=nativeValue129.w;
vec4 nativeValue130=((r5).yzwy)*((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww);r5.xyz=nativeValue130.xyz;
vec4 nativeValue131=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r5.w=nativeValue131.w;
vec4 nativeValue132=((r5).xyzw)+((r10).xyzw);r5.xyzw=nativeValue132.xyzw;
vec4 nativeValue133=((r5).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz));r10.xyz=nativeValue133.xyz;
vec4 nativeValue134=fma(-((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy),(r5).zxyz,-((r10).xyzx));r10.xyz=nativeValue134.xyz;
vec4 nativeValue135=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r5).xyzx,(r10).xyzx);r5.xyz=nativeValue135.xyz;
vec4 nativeValue136=fma((r5).wwww,-((C_cb9[int(floatBitsToInt(r0).y)+32]).xxyz),(r5).xxyz);r0.yzw=nativeValue136.yzw;
vec4 nativeValue137=((r0).yyzw)+(-((r8).xxyz));r0.yzw=nativeValue137.yzw;
vec4 nativeValue138=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r7.xw=nativeValue138.xw;
vec4 nativeValue139=((r7).zwyz)*(-((r9).yzxy));r5.xyz=nativeValue139.xyz;
vec4 nativeValue140=fma((r7).yzwy,-((r9).zxyz),-((r5).xyzx));r5.xyz=nativeValue140.xyz;
vec4 nativeValue141=vec4(dot(((r7).yzyy).xy,(-((r9).yzyy)).xy));r3.y=nativeValue141.y;
vec4 nativeValue142=-((r3).yyyy);r5.w=nativeValue142.w;
vec4 nativeValue143=fma((r9).wwww,(r7).xyzw,(r5).xyzw);r5.xyzw=nativeValue143.xyzw;
vec4 nativeValue144=((r5).yzxy)*((r9).zxyz);r7.xyz=nativeValue144.xyz;
vec4 nativeValue145=fma((r9).yzxy,(r5).zxyz,-((r7).xyzx));r7.xyz=nativeValue145.xyz;
vec4 nativeValue146=fma((r9).wwww,(r5).xyzx,(r7).xyzx);r5.xyz=nativeValue146.xyz;
vec4 nativeValue147=fma((r5).wwww,(r9).xyzx,(r5).xyzx);r5.xyz=nativeValue147.xyz;
vec4 nativeValue148=((r0).yzwy)+((r5).xyzx);r5.xyz=nativeValue148.xyz;
vec4 nativeValue149=((r3).wwxz)*(-((r9).yyzx));r0.yzw=nativeValue149.yzw;
vec4 nativeValue150=fma((r3).zwxz,-((r9).zxyz),-((r0).yzwy));r7.xyz=nativeValue150.xyz;
vec4 nativeValue151=vec4(dot(((r3).xzwx).xyz,(-((r9).xyzx)).xyz));r0.y=nativeValue151.y;
vec4 nativeValue152=-((r0).yyyy);r7.w=nativeValue152.w;
vec4 nativeValue153=((r3).xzwx)*((r9).wwww);r3.xyz=nativeValue153.xyz;
vec4 nativeValue154=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r3.w=nativeValue154.w;
vec4 nativeValue155=((r3).xyzw)+((r7).xyzw);r3.xyzw=nativeValue155.xyzw;
vec4 nativeValue156=((r3).yyzx)*((r9).zzxy);r0.yzw=nativeValue156.yzw;
vec4 nativeValue157=fma((r9).yyzx,(r3).zzxy,-((r0).yyzw));r0.yzw=nativeValue157.yzw;
vec4 nativeValue158=fma((r9).wwww,(r3).xxyz,(r0).yyzw);r0.yzw=nativeValue158.yzw;
vec4 nativeValue159=fma((r3).wwww,(r9).xyzx,(r0).yzwy);r3.xyz=nativeValue159.xyz;
vec4 nativeValue160=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000006u,0x00000006u,0x00000006u,0x00000006u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).xxxx));r0.x=nativeValue160.x;
vec4 nativeValue161=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r3.w=nativeValue161.w;
uint nativeUavAddress162=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress162<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress162]=(r3).xyzw;
vec4 nativeValue163=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r3.xyzw=nativeValue163.xyzw;
vec4 nativeValue164=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r5.w=nativeValue164.w;
uint nativeUavAddress165=(floatBitsToUint((r3).xxxx)).x;
if(nativeUavAddress165<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress165]=(r5).xyzw;
vec4 nativeValue166=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r6.xyw=nativeValue166.xyw;
uint nativeUavAddress167=(floatBitsToUint((r3).yyyy)).x;
if(nativeUavAddress167<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress167]=(r6).xyzw;
uint nativeUavAddress168=(floatBitsToUint((r3).zzzz)).x;
if(nativeUavAddress168<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress168]=(r1).xyzw;
uint nativeUavAddress169=(floatBitsToUint((r3).wwww)).x;
if(nativeUavAddress169<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress169]=(r2).xyzw;
vec4 nativeValue170=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000005u,0x00000005u,0x00000005u,0x00000005u)))));r0.y=nativeValue170.y;
vec4 nativeValue171=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r4.w=nativeValue171.w;
uint nativeUavAddress172=(floatBitsToUint((r0).yyyy)).x;
if(nativeUavAddress172<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress172]=(r4).xyzw;
}
return;
}

void main(){d2SourceCompute();}
