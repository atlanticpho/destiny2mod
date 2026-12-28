#version 430
layout(local_size_x=64,local_size_y=1,local_size_z=1)in;
uniform vec4 C_cb0[138];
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
vec4 r0,r1,r2,r3,r4,r5,r6,r7,r8,r9,r10,r11;
vec4 nativeValue0=(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)))+((C_cb0[89]).xxxx);r0.x=nativeValue0.x;
vec4 nativeValue1=uintBitsToFloat(sourceFtou((r0).xxxx));r0.x=nativeValue1.x;
vec4 nativeValue2=uintBitsToFloat(uvec4(lessThan(floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx),floatBitsToUint((r0).xxxx)))*0xffffffffu);r0.x=nativeValue2.x;
if(floatBitsToUint((r0).xxxx).x!=0u){
vec4 nativeValue3=uintBitsToFloat(sourceFtou((C_cb0[91]).xxxx));r0.x=nativeValue3.x;
vec4 nativeValue4=(uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)))+((C_cb10[0]).xxxx);r0.y=nativeValue4.y;
vec4 nativeValue5=intBitsToFloat(sourceFtoi((r0).yyyy));r0.y=nativeValue5.y;
vec4 nativeValue6=intBitsToFloat(sourceFtoi((C_cb0[23]).xxxx));r0.z=nativeValue6.z;
vec4 nativeValue7=uintBitsToFloat((floatBitsToUint((r0).zzzz))+(floatBitsToUint((r0).yyyy)));r0.y=nativeValue7.y;
vec4 nativeValue8=(uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)))+((C_cb10[1]).xxxx);r0.z=nativeValue8.z;
vec4 nativeValue9=uintBitsToFloat(uvec4(lessThan((C_cb0[23]).xxxx,(C_cb0[24]).xxxx))*0xffffffffu);r0.w=nativeValue9.w;
vec4 nativeValue10=uintBitsToFloat((floatBitsToUint((r0).wwww))&(floatBitsToUint((C_cb0[23]).xxxx)));r0.w=nativeValue10.w;
vec4 nativeValue11=intBitsToFloat(sourceFtoi((r0).zzzw));r0.zw=nativeValue11.zw;
vec4 nativeValue12=uintBitsToFloat((floatBitsToUint((r0).wwww))+(floatBitsToUint((r0).zzzz)));r0.z=nativeValue12.z;
vec4 nativeValue13=vec4(floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx));r0.w=nativeValue13.w;
vec4 nativeValue14=((r0).wwww)+((C_cb0[19]).xxxx);r1.w=nativeValue14.w;
vec4 nativeValue15=((r1).wwww)+((C_cb0[21]).xxxx);r0.w=nativeValue15.w;
vec4 nativeValue16=uintBitsToFloat(sourceFtou((r0).wwww));r0.w=nativeValue16.w;
vec4 nativeValue17=uintBitsToFloat((floatBitsToUint((r0).wwww))^(floatBitsToUint(uintBitsToFloat(uvec4(0x0000003du,0x0000003du,0x0000003du,0x0000003du)))));r2.x=nativeValue17.x;
vec4 nativeValue18=uintBitsToFloat((floatBitsToUint((r0).wwww))>>(floatBitsToUint(uintBitsToFloat(uvec4(0x00000010u,0x00000010u,0x00000010u,0x00000010u)))&uvec4(31u)));r0.w=nativeValue18.w;
vec4 nativeValue19=uintBitsToFloat((floatBitsToUint((r0).wwww))^(floatBitsToUint((r2).xxxx)));r0.w=nativeValue19.w;
vec4 nativeValue20=uintBitsToFloat(floatBitsToUint((r0).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x00000009u,0x00000009u,0x00000009u,0x00000009u))));r0.w=nativeValue20.w;
vec4 nativeValue21=uintBitsToFloat((floatBitsToUint((r0).wwww))>>(floatBitsToUint(uintBitsToFloat(uvec4(0x00000004u,0x00000004u,0x00000004u,0x00000004u)))&uvec4(31u)));r2.x=nativeValue21.x;
vec4 nativeValue22=uintBitsToFloat((floatBitsToUint((r0).wwww))^(floatBitsToUint((r2).xxxx)));r0.w=nativeValue22.w;
vec4 nativeValue23=uintBitsToFloat(floatBitsToUint((r0).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x27d4eb2du,0x27d4eb2du,0x27d4eb2du,0x27d4eb2du))));r0.w=nativeValue23.w;
vec4 nativeValue24=uintBitsToFloat((floatBitsToUint((r0).wwww))>>(floatBitsToUint(uintBitsToFloat(uvec4(0x0000000fu,0x0000000fu,0x0000000fu,0x0000000fu)))&uvec4(31u)));r2.x=nativeValue24.x;
vec4 nativeValue25=uintBitsToFloat((floatBitsToUint((r0).wwww))^(floatBitsToUint((r2).xxxx)));r0.w=nativeValue25.w;
vec4 nativeValue26=uintBitsToFloat(floatBitsToUint((r0).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.w=nativeValue26.w;
vec4 nativeValue27=vec4(floatBitsToUint((r0).wwww));r2.x=nativeValue27.x;
vec4 nativeValue28=((r2).xxxx)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r2.z=nativeValue28.z;
vec4 nativeValue29=uintBitsToFloat(floatBitsToUint((r0).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.w=nativeValue29.w;
vec4 nativeValue30=vec4(floatBitsToUint((r0).wwww));r3.x=nativeValue30.x;
vec4 nativeValue31=uintBitsToFloat(floatBitsToUint((r0).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.w=nativeValue31.w;
vec4 nativeValue32=vec4(floatBitsToUint((r0).wwww));r3.y=nativeValue32.y;
vec4 nativeValue33=uintBitsToFloat(floatBitsToUint((r0).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.w=nativeValue33.w;
vec4 nativeValue34=vec4(floatBitsToUint((r0).wwww));r3.z=nativeValue34.z;
vec4 nativeValue35=uintBitsToFloat(floatBitsToUint((r0).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.w=nativeValue35.w;
vec4 nativeValue36=vec4(floatBitsToUint((r0).wwww));r3.w=nativeValue36.w;
vec4 nativeValue37=((r3).zzwz)*(uintBitsToFloat(uvec4(0x00000000u,0x2f800000u,0x2f800000u,0x00000000u)));r4.yz=nativeValue37.yz;
vec4 nativeValue38=uintBitsToFloat(floatBitsToUint((r0).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.w=nativeValue38.w;
vec4 nativeValue39=vec4(floatBitsToUint((r0).wwww));r3.w=nativeValue39.w;
vec4 nativeValue40=uintBitsToFloat(floatBitsToUint((r0).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.w=nativeValue40.w;
vec4 nativeValue41=vec4(floatBitsToUint((r0).wwww));r5.x=nativeValue41.x;
vec4 nativeValue42=((r3).yyyy)*(uintBitsToFloat(uvec4(0x00000000u,0x2f800000u,0xaf800000u,0x00000000u)));r5.yz=nativeValue42.yz;
vec4 nativeValue43=fma((r3).zzzz,uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)),(r4).zzzz);r3.y=nativeValue43.y;
vec4 nativeValue44=((r3).yyyy)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r3.z=nativeValue44.z;
vec4 nativeValue45=fma((r3).yyyy,uintBitsToFloat(uvec4(0x3ed2a6c2u,0xc156260cu,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0xbe48c6d6u,0x428295f4u,0x00000000u,0x00000000u)));r6.xy=nativeValue45.xy;
vec4 nativeValue46=fma((r3).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3e000000u,0xc1c91ec0u)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x414c176cu)));r6.zw=nativeValue46.zw;
vec4 nativeValue47=((r3).zzzz)*((r3).zzzz);r3.z=nativeValue47.z;
vec4 nativeValue48=fma((r6).xyxx,(r3).zzzz,(r6).zwzz);r6.xy=nativeValue48.xy;
vec4 nativeValue49=uintBitsToFloat(uvec4(greaterThanEqual((r3).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3faaaab0u,0x40000000u,0x00000000u))))*0xffffffffu);r7.xyz=nativeValue49.xyz;
vec4 nativeValue50=uintBitsToFloat((floatBitsToUint((r7).xyxz))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x3f800000u)))));r7.xyw=nativeValue50.xyw;
vec4 nativeValue51=((r7).ywwy)+((r7).xywx);r7.xyz=nativeValue51.xyz;
vec4 nativeValue52=((r7).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r7.xyz=nativeValue52.xyz;
vec4 nativeValue53=((r7).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r7.xyz=nativeValue53.xyz;
vec4 nativeValue54=fract((r7).xyzx);r7.xyz=nativeValue54.xyz;
vec4 nativeValue55=((r6).xxyx)*((r7).xxyx);r3.yz=nativeValue55.yz;
vec4 nativeValue56=((r3).yyzy)*(uintBitsToFloat(uvec4(0x00000000u,0x40000000u,0x40000000u,0x00000000u)));r3.yz=nativeValue56.yz;
vec4 nativeValue57=((r3).zzzz)+((r3).yyyy);r3.y=nativeValue57.y;
vec4 nativeValue58=fma((r7).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r3).yyyy);r3.y=nativeValue58.y;
vec4 nativeValue59=sourceSat(fma((r7).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r3).yyyy));r3.y=nativeValue59.y;
vec4 nativeValue60=fma((r3).yyyy,uintBitsToFloat(uvec4(0x4029999au,0x4029999au,0x4029999au,0x4029999au)),uintBitsToFloat(uvec4(0x3f19999au,0x3f19999au,0x3f19999au,0x3f19999au)));r3.y=nativeValue60.y;
vec4 nativeValue61=((r3).wwww)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r4.w=nativeValue61.w;
vec4 nativeValue62=fma((r3).wwww,uintBitsToFloat(uvec4(0x30000000u,0x30000000u,0x30000000u,0x30000000u)),uintBitsToFloat(uvec4(0xc0400000u,0xc0400000u,0xc0400000u,0xc0400000u)));r3.z=nativeValue62.z;
vec4 nativeValue63=fma((r3).zzzz,(r4).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r3.z=nativeValue63.z;
vec4 nativeValue64=sourceMax((r3).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r3.z=nativeValue64.z;
vec4 nativeValue65=fma((r3).zzzz,uintBitsToFloat(uvec4(0x3e4cccccu,0x3e4cccccu,0x3e4cccccu,0x3e4cccccu)),uintBitsToFloat(uvec4(0x3f4ccccdu,0x3f4ccccdu,0x3f4ccccdu,0x3f4ccccdu)));r3.z=nativeValue65.z;
vec4 nativeValue66=((r3).zzzz)*((r3).yyyy);r3.y=nativeValue66.y;
vec4 nativeValue67=((r3).xxxx)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r2.w=nativeValue67.w;
vec4 nativeValue68=fma((r3).xxxx,uintBitsToFloat(uvec4(0xad999998u,0xad999998u,0xad999998u,0xad999998u)),uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r3.x=nativeValue68.x;
vec4 nativeValue69=sourceSat((C_cb0[5]).wwww);r3.z=nativeValue69.z;
vec4 nativeValue70=fma((r3).zzzz,uintBitsToFloat(uvec4(0x3e73992du,0x3e1bd380u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0xbfb1ed96u,0x3f800000u,0x00000000u,0x00000000u)));r6.xy=nativeValue70.xy;
vec4 nativeValue71=((r3).zzzz)*((r3).zzzz);r3.z=nativeValue71.z;
vec4 nativeValue72=sourceSat(fma((r6).xxxx,(r3).zzzz,(r6).yyyy));r3.z=nativeValue72.z;
vec4 nativeValue73=fma((r3).zzzz,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)),uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r3.z=nativeValue73.z;
vec4 nativeValue74=((r3).zzzz)*((r3).xxxx);r3.x=nativeValue74.x;
vec4 nativeValue75=fma((r5).xxxx,uintBitsToFloat(uvec4(0xb1970d74u,0x2fb6caacu,0xb2d0240cu,0x00000000u)),uintBitsToFloat(uvec4(0x40bb4e14u,0xc033f280u,0x438e0296u,0x00000000u)));r6.xyz=nativeValue75.xyz;
vec4 nativeValue76=((r5).xxxx)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r7.x=nativeValue76.x;
vec4 nativeValue77=fma((r5).xxxx,uintBitsToFloat(uvec4(0x2f800000u,0x2ffd55a4u,0xb37ed444u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0xbc3d273du,0x4297c23eu,0x00000000u)));r8.xyz=nativeValue77.xyz;
vec4 nativeValue78=fma((r6).xyzx,(r7).xxxx,(r8).xyzx);r6.xyz=nativeValue78.xyz;
vec4 nativeValue79=uintBitsToFloat(uvec4(greaterThanEqual((r5).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x4e53a084u,0x4f4e81bau,0x4f800000u))))*0xffffffffu);r8.xyzw=nativeValue79.xyzw;
vec4 nativeValue80=uintBitsToFloat((floatBitsToUint((r8).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r8.xyzw=nativeValue80.xyzw;
vec4 nativeValue81=((r8).yzwy)+((r8).xyzx);r8.xyz=nativeValue81.xyz;
vec4 nativeValue82=((r8).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r8.xyz=nativeValue82.xyz;
vec4 nativeValue83=((r8).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r8.xyz=nativeValue83.xyz;
vec4 nativeValue84=fract((r8).xyzx);r8.xyz=nativeValue84.xyz;
vec4 nativeValue85=((r6).xyzx)*((r8).xyzx);r6.xyz=nativeValue85.xyz;
vec4 nativeValue86=((r6).xxxy)+((r6).xxxy);r3.zw=nativeValue86.zw;
vec4 nativeValue87=((r3).wwww)+((r3).zzzz);r3.z=nativeValue87.z;
vec4 nativeValue88=sourceSat(fma((r6).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r3).zzzz));r3.z=nativeValue88.z;
vec4 nativeValue89=fma((r3).zzzz,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)),uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r2.y=nativeValue89.y;
vec4 nativeValue90=uintBitsToFloat(floatBitsToUint((r0).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.w=nativeValue90.w;
vec4 nativeValue91=vec4(floatBitsToUint((r0).wwww));r3.z=nativeValue91.z;
vec4 nativeValue92=fma((r3).zzzz,uintBitsToFloat(uvec4(0x30000000u,0x30000000u,0x30000000u,0x30000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r6.x=nativeValue92.x;
vec4 nativeValue93=uintBitsToFloat(floatBitsToUint((r0).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.w=nativeValue93.w;
vec4 nativeValue94=vec4(floatBitsToUint((r0).wwww));r3.z=nativeValue94.z;
vec4 nativeValue95=fma((r3).zzzz,uintBitsToFloat(uvec4(0x30000000u,0x30000000u,0x30000000u,0x30000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r6.y=nativeValue95.y;
vec4 nativeValue96=uintBitsToFloat(floatBitsToUint((r0).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.w=nativeValue96.w;
vec4 nativeValue97=vec4(floatBitsToUint((r0).wwww));r0.w=nativeValue97.w;
vec4 nativeValue98=fma((r0).wwww,uintBitsToFloat(uvec4(0x30000000u,0x30000000u,0x30000000u,0x30000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r6.z=nativeValue98.z;
vec4 nativeValue99=vec4(dot(((r6).xyzx).xyz,((r6).xyzx).xyz));r0.w=nativeValue99.w;
vec4 nativeValue100=inversesqrt((r0).wwww);r0.w=nativeValue100.w;
vec4 nativeValue101=((r0).wwww)*((r6).xyzx);r6.xyz=nativeValue101.xyz;
vec4 nativeValue102=((r3).xxxx)*((r6).xxyz);r3.xzw=nativeValue102.xzw;
vec4 nativeValue103=vec4(dot(((r3).xzwx).xyz,((r3).xzwx).xyz));r0.w=nativeValue103.w;
vec4 nativeValue104=inversesqrt((r0).wwww);r0.w=nativeValue104.w;
vec4 nativeValue105=((r0).wwww)*((r3).xzwx);r6.xyz=nativeValue105.xyz;
vec4 nativeValue106=((r3).yyyy)*((r6).xyzx);r6.xyz=nativeValue106.xyz;
vec4 nativeValue107=((C_cb9[int(floatBitsToInt(r0).z)+0]).zxyz)*((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy);r8.xyz=nativeValue107.xyz;
vec4 nativeValue108=fma((C_cb9[int(floatBitsToInt(r0).z)+0]).yzxy,(C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz,-((r8).xyzx));r8.xyz=nativeValue108.xyz;
vec4 nativeValue109=vec4(dot(((C_cb9[int(floatBitsToInt(r0).z)+0]).xyzx).xyz,((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx).xyz));r0.w=nativeValue109.w;
vec4 nativeValue110=-((r0).wwww);r8.w=nativeValue110.w;
vec4 nativeValue111=(C_cb9[int(floatBitsToInt(r0).z)+0]).xyzx;r9.xyz=nativeValue111.xyz;
vec4 nativeValue112=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r9.w=nativeValue112.w;
vec4 nativeValue113=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r9).xyzw,(r8).xyzw);r8.xyzw=nativeValue113.xyzw;
vec4 nativeValue114=((r8).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz));r9.xyz=nativeValue114.xyz;
vec4 nativeValue115=fma(-((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy),(r8).zxyz,-((r9).xyzx));r9.xyz=nativeValue115.xyz;
vec4 nativeValue116=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r8).xyzx,(r9).xyzx);r8.xyz=nativeValue116.xyz;
vec4 nativeValue117=fma((r8).wwww,-((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx),(r8).xyzx);r8.xyz=nativeValue117.xyz;
vec4 nativeValue118=((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz));r9.xyz=nativeValue118.xyz;
vec4 nativeValue119=fma(-((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy),(C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz,-((r9).xyzx));r9.xyz=nativeValue119.xyz;
vec4 nativeValue120=vec4(dot((-((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx)).xyz,((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx).xyz));r0.w=nativeValue120.w;
vec4 nativeValue121=-((r0).wwww);r10.w=nativeValue121.w;
vec4 nativeValue122=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx,(r9).xyzx);r10.xyz=nativeValue122.xyz;
vec4 nativeValue123=(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x3f800000u)))*((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzw);r9.xyzw=nativeValue123.xyzw;
vec4 nativeValue124=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r9).xyzw,(r10).xyzw);r9.xyzw=nativeValue124.xyzw;
vec4 nativeValue125=((C_cb9[int(floatBitsToInt(r0).y)+0]).zxyz)*((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy);r10.xyz=nativeValue125.xyz;
vec4 nativeValue126=fma((C_cb9[int(floatBitsToInt(r0).y)+0]).yzxy,(C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz,-((r10).xyzx));r10.xyz=nativeValue126.xyz;
vec4 nativeValue127=vec4(dot(((C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx).xyz,((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx).xyz));r0.w=nativeValue127.w;
vec4 nativeValue128=-((r0).wwww);r10.w=nativeValue128.w;
vec4 nativeValue129=(C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx;r11.xyz=nativeValue129.xyz;
vec4 nativeValue130=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r11.w=nativeValue130.w;
vec4 nativeValue131=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r11).xyzw,(r10).xyzw);r10.xyzw=nativeValue131.xyzw;
vec4 nativeValue132=((r10).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz));r11.xyz=nativeValue132.xyz;
vec4 nativeValue133=fma(-((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy),(r10).zxyz,-((r11).xyzx));r11.xyz=nativeValue133.xyz;
vec4 nativeValue134=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r10).xyzx,(r11).xyzx);r10.xyz=nativeValue134.xyz;
vec4 nativeValue135=fma((r10).wwww,-((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx),(r10).xyzx);r10.xyz=nativeValue135.xyz;
vec4 nativeValue136=(-((r8).xyzx))+((r10).xyzx);r8.xyz=nativeValue136.xyz;
vec4 nativeValue137=((r3).wxzw)*(-((r9).yzxy));r10.xyz=nativeValue137.xyz;
vec4 nativeValue138=fma((r3).zwxz,-((r9).zxyz),-((r10).xyzx));r10.xyz=nativeValue138.xyz;
vec4 nativeValue139=vec4(dot(((r3).xzwx).xyz,(-((r9).xyzx)).xyz));r0.y=nativeValue139.y;
vec4 nativeValue140=-((r0).yyyy);r10.w=nativeValue140.w;
vec4 nativeValue141=((r3).xzwx)*((r9).wwww);r3.xyz=nativeValue141.xyz;
vec4 nativeValue142=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r3.w=nativeValue142.w;
vec4 nativeValue143=((r3).xyzw)+((r10).xyzw);r3.xyzw=nativeValue143.xyzw;
vec4 nativeValue144=((r3).yzxy)*((r9).zxyz);r10.xyz=nativeValue144.xyz;
vec4 nativeValue145=fma((r9).yzxy,(r3).zxyz,-((r10).xyzx));r10.xyz=nativeValue145.xyz;
vec4 nativeValue146=fma((r9).wwww,(r3).xyzx,(r10).xyzx);r3.xyz=nativeValue146.xyz;
vec4 nativeValue147=fma((r3).wwww,(r9).xyzx,(r3).xyzx);r3.xyz=nativeValue147.xyz;
vec4 nativeValue148=((r8).xyzx)+((r3).xyzx);r3.xyz=nativeValue148.xyz;
vec4 nativeValue149=((r6).zxyz)*(-((r9).yzxy));r8.xyz=nativeValue149.xyz;
vec4 nativeValue150=fma((r6).yzxy,-((r9).zxyz),-((r8).xyzx));r8.xyz=nativeValue150.xyz;
vec4 nativeValue151=vec4(dot(((r6).xyzx).xyz,(-((r9).xyzx)).xyz));r0.y=nativeValue151.y;
vec4 nativeValue152=-((r0).yyyy);r8.w=nativeValue152.w;
vec4 nativeValue153=((r6).xyzx)*((r9).wwww);r6.xyz=nativeValue153.xyz;
vec4 nativeValue154=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r6.w=nativeValue154.w;
vec4 nativeValue155=((r6).xyzw)+((r8).xyzw);r6.xyzw=nativeValue155.xyzw;
vec4 nativeValue156=((r6).yzxy)*((r9).zxyz);r8.xyz=nativeValue156.xyz;
vec4 nativeValue157=fma((r9).yzxy,(r6).zxyz,-((r8).xyzx));r8.xyz=nativeValue157.xyz;
vec4 nativeValue158=fma((r9).wwww,(r6).xyzx,(r8).xyzx);r6.xyz=nativeValue158.xyz;
vec4 nativeValue159=fma((r6).wwww,(r9).xyzx,(r6).xyzx);r6.xyz=nativeValue159.xyz;
vec4 nativeValue160=fma((C_cb0[137]).xyzx,(r5).zzzz,(r6).xyzx);r6.xyz=nativeValue160.xyz;
vec4 nativeValue161=((r3).zzxy)*(-((C_cb9[int(floatBitsToInt(r0).z)+32]).yyzx));r5.xzw=nativeValue161.xzw;
vec4 nativeValue162=fma((r3).yzxy,-((C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz),-((r5).xzwx));r8.xyz=nativeValue162.xyz;
vec4 nativeValue163=vec4(dot(((r3).xyzx).xyz,(-((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx)).xyz));r0.y=nativeValue163.y;
vec4 nativeValue164=-((r0).yyyy);r8.w=nativeValue164.w;
vec4 nativeValue165=((r3).xyzx)*((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww);r9.xyz=nativeValue165.xyz;
vec4 nativeValue166=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r9.w=nativeValue166.w;
vec4 nativeValue167=((r8).xyzw)+((r9).xyzw);r8.xyzw=nativeValue167.xyzw;
vec4 nativeValue168=((r8).yyzx)*((C_cb9[int(floatBitsToInt(r0).z)+32]).zzxy);r5.xzw=nativeValue168.xzw;
vec4 nativeValue169=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).yyzx,(r8).zzxy,-((r5).xxzw));r5.xzw=nativeValue169.xzw;
vec4 nativeValue170=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r8).xxyz,(r5).xxzw);r5.xzw=nativeValue170.xzw;
vec4 nativeValue171=fma((r8).wwww,(C_cb9[int(floatBitsToInt(r0).z)+32]).xxyz,(r5).xxzw);r5.xzw=nativeValue171.xzw;
vec4 nativeValue172=((r5).xxzw)+((C_cb9[int(floatBitsToInt(r0).z)+0]).xxyz);r0.yzw=nativeValue172.yzw;
vec4 nativeValue173=((r0).yyzw)+(-((C_cb12[7]).xxyz));r0.yzw=nativeValue173.yzw;
vec4 nativeValue174=vec4(dot(((r0).yzwy).xyz,((r0).yzwy).xyz));r0.y=nativeValue174.y;
vec4 nativeValue175=sqrt((r0).yyyy);r3.w=nativeValue175.w;
vec4 nativeValue176=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000006u,0x00000006u,0x00000006u,0x00000006u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).xxxx));r0.x=nativeValue176.x;
vec4 nativeValue177=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r6.w=nativeValue177.w;
uint nativeUavAddress178=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress178<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress178]=(r6).xyzw;
vec4 nativeValue179=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r6.xyzw=nativeValue179.xyzw;
uint nativeUavAddress180=(floatBitsToUint((r6).xxxx)).x;
if(nativeUavAddress180<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress180]=(r3).xyzw;
vec4 nativeValue181=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.xyz=nativeValue181.xyz;
uint nativeUavAddress182=(floatBitsToUint((r6).yyyy)).x;
if(nativeUavAddress182<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress182]=(r1).xyzw;
vec4 nativeValue183=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.x=nativeValue183.x;
uint nativeUavAddress184=(floatBitsToUint((r6).zzzz)).x;
if(nativeUavAddress184<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress184]=(r2).xyzw;
vec4 nativeValue185=(r5).yyyy;r4.x=nativeValue185.x;
uint nativeUavAddress186=(floatBitsToUint((r6).wwww)).x;
if(nativeUavAddress186<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress186]=(r4).xyzw;
vec4 nativeValue187=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000005u,0x00000005u,0x00000005u,0x00000005u)))));r0.y=nativeValue187.y;
vec4 nativeValue188=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r7.w=nativeValue188.w;
uint nativeUavAddress189=(floatBitsToUint((r0).yyyy)).x;
if(nativeUavAddress189<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress189]=(r7).xwww;
}
return;
}

void main(){d2SourceCompute();}
