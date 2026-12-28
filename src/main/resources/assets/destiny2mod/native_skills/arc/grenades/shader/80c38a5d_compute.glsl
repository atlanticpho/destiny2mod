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
vec4 r0,r1,r2,r3,r4,r5,r6,r7,r8,r9,r10,r11,r12;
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
vec4 nativeValue10=((r0).zzzz)+((C_cb0[19]).xxxx);r1.w=nativeValue10.w;
vec4 nativeValue11=((r1).wwww)+((C_cb0[21]).xxxx);r0.z=nativeValue11.z;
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
vec4 nativeValue24=((r0).wwww)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r2.y=nativeValue24.y;
vec4 nativeValue25=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue25.z;
vec4 nativeValue26=vec4(floatBitsToUint((r0).zzzz));r0.w=nativeValue26.w;
vec4 nativeValue27=((r0).wwww)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r2.z=nativeValue27.z;
vec4 nativeValue28=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue28.z;
vec4 nativeValue29=vec4(floatBitsToUint((r0).zzzz));r0.w=nativeValue29.w;
vec4 nativeValue30=((r0).wwww)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r2.w=nativeValue30.w;
vec4 nativeValue31=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue31.z;
vec4 nativeValue32=vec4(floatBitsToUint((r0).zzzz));r0.w=nativeValue32.w;
vec4 nativeValue33=((r0).wwww)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r3.x=nativeValue33.x;
vec4 nativeValue34=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue34.z;
vec4 nativeValue35=vec4(floatBitsToUint((r0).zzzz));r4.x=nativeValue35.x;
vec4 nativeValue36=((r4).xxxx)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r3.y=nativeValue36.y;
vec4 nativeValue37=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue37.z;
vec4 nativeValue38=vec4(floatBitsToUint((r0).zzzz));r4.x=nativeValue38.x;
vec4 nativeValue39=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue39.z;
vec4 nativeValue40=vec4(floatBitsToUint((r0).zzzz));r4.y=nativeValue40.y;
vec4 nativeValue41=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue41.z;
vec4 nativeValue42=vec4(floatBitsToUint((r0).zzzz));r4.z=nativeValue42.z;
vec4 nativeValue43=((r4).zzzz)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r5.x=nativeValue43.x;
vec4 nativeValue44=fma((r0).wwww,uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)),(r3).yyyy);r0.w=nativeValue44.w;
vec4 nativeValue45=((r0).wwww)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r4.z=nativeValue45.z;
vec4 nativeValue46=fma((r0).wwww,uintBitsToFloat(uvec4(0x3ed2a6c2u,0xc156260cu,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0xbe48c6d6u,0x428295f4u,0x00000000u,0x00000000u)));r6.xy=nativeValue46.xy;
vec4 nativeValue47=fma((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3e000000u,0xc1c91ec0u)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x414c176cu)));r6.zw=nativeValue47.zw;
vec4 nativeValue48=((r4).zzzz)*((r4).zzzz);r4.z=nativeValue48.z;
vec4 nativeValue49=fma((r6).xxxy,(r4).zzzz,(r6).zzzw);r4.zw=nativeValue49.zw;
vec4 nativeValue50=uintBitsToFloat(uvec4(greaterThanEqual((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x3faaaab0u,0x40000000u,0x00000000u))))*0xffffffffu);r6.xyz=nativeValue50.xyz;
vec4 nativeValue51=uintBitsToFloat((floatBitsToUint((r6).xyxz))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x3f800000u)))));r6.xyw=nativeValue51.xyw;
vec4 nativeValue52=((r6).ywwy)+((r6).xywx);r6.xyz=nativeValue52.xyz;
vec4 nativeValue53=((r6).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r6.xyz=nativeValue53.xyz;
vec4 nativeValue54=((r6).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r6.xyz=nativeValue54.xyz;
vec4 nativeValue55=fract((r6).xyzx);r6.xyz=nativeValue55.xyz;
vec4 nativeValue56=((r4).zzzw)*((r6).xxxy);r4.zw=nativeValue56.zw;
vec4 nativeValue57=((r4).zzzw)*(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x40000000u,0x40000000u)));r4.zw=nativeValue57.zw;
vec4 nativeValue58=((r4).wwww)+((r4).zzzz);r0.w=nativeValue58.w;
vec4 nativeValue59=fma((r6).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r0).wwww);r0.w=nativeValue59.w;
vec4 nativeValue60=sourceSat(fma((r6).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r0).wwww));r0.w=nativeValue60.w;
vec4 nativeValue61=fma((r0).wwww,uintBitsToFloat(uvec4(0x40800000u,0x40800000u,0x40800000u,0x40800000u)),uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.w=nativeValue61.w;
vec4 nativeValue62=((r4).xxxx)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r3.z=nativeValue62.z;
vec4 nativeValue63=fma((r4).xxxx,uintBitsToFloat(uvec4(0x30000000u,0x00000000u,0xaed6b5b3u,0x00000000u)),uintBitsToFloat(uvec4(0xc0400000u,0x00000000u,0x3fb5ad6du,0x00000000u)));r4.xz=nativeValue63.xz;
vec4 nativeValue64=((r3).zzzz)*((r3).zzzz);r4.w=nativeValue64.w;
vec4 nativeValue65=((r4).wwww)*((r4).zzzz);r4.z=nativeValue65.z;
vec4 nativeValue66=fma((r4).xxxx,(r4).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r4.x=nativeValue66.x;
vec4 nativeValue67=sourceMax((r4).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r4.x=nativeValue67.x;
vec4 nativeValue68=fma((r4).xxxx,uintBitsToFloat(uvec4(0x3e4cccccu,0x3e4cccccu,0x3e4cccccu,0x3e4cccccu)),uintBitsToFloat(uvec4(0x3f4ccccdu,0x3f4ccccdu,0x3f4ccccdu,0x3f4ccccdu)));r4.x=nativeValue68.x;
vec4 nativeValue69=((r0).wwww)*((r4).xxxx);r0.w=nativeValue69.w;
vec4 nativeValue70=sourceMin((r4).zzzz,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r4.x=nativeValue70.x;
vec4 nativeValue71=((r4).xxyy)*(uintBitsToFloat(uvec4(0x3e8609feu,0x00000000u,0x2f800000u,0x2e52d2bbu)));r4.xzw=nativeValue71.xzw;
vec4 nativeValue72=fma((r4).yyyy,uintBitsToFloat(uvec4(0xae6a64c3u,0xae6a64c3u,0xae6a64c3u,0xae6a64c3u)),uintBitsToFloat(uvec4(0x3f82f241u,0x3f82f241u,0x3f82f241u,0x3f82f241u)));r4.y=nativeValue72.y;
vec4 nativeValue73=((r4).zzzz)*((r4).zzzz);r6.x=nativeValue73.x;
vec4 nativeValue74=fma((r4).yyyy,(r6).xxxx,(r4).wwww);r4.y=nativeValue74.y;
vec4 nativeValue75=sourceMin((r4).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r4.y=nativeValue75.y;
vec4 nativeValue76=fma((r4).yyyy,uintBitsToFloat(uvec4(0x40200000u,0x40200000u,0x40200000u,0x40200000u)),uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r2.x=nativeValue76.x;
vec4 nativeValue77=(uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)))+((C_cb10[0]).xxxx);r4.y=nativeValue77.y;
vec4 nativeValue78=intBitsToFloat(sourceFtoi((r4).yyyy));r4.y=nativeValue78.y;
vec4 nativeValue79=((r3).xyxx)+((C_cb0[4]).xyxx);r6.xy=nativeValue79.xy;
vec4 nativeValue80=fma((r6).xyxx,uintBitsToFloat(uvec4(0x41978fdeu,0x40dffd7au,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x40500000u,0x3e088872u,0x00000000u,0x00000000u)));r6.xy=nativeValue80.xy;
vec4 nativeValue81=floor((r6).xyxx);r6.xy=nativeValue81.xy;
vec4 nativeValue82=vec4(dot(((r6).xxxx).xyzw,(uintBitsToFloat(uvec4(0x3f7553f7u,0x3fa11d0eu,0x410ca03fu,0x4284710au))).xyzw));r4.w=nativeValue82.w;
vec4 nativeValue83=fract((r4).wwww);r4.w=nativeValue83.w;
vec4 nativeValue84=((r4).wwww)*((r4).wwww);r4.w=nativeValue84.w;
vec4 nativeValue85=((r4).wwww)*(uintBitsToFloat(uvec4(0x437b0000u,0x437b0000u,0x437b0000u,0x437b0000u)));r4.w=nativeValue85.w;
vec4 nativeValue86=fract((r4).wwww);r4.w=nativeValue86.w;
vec4 nativeValue87=fma((r4).wwww,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)),uintBitsToFloat(uvec4(0xbe800000u,0xbe800000u,0xbe800000u,0xbe800000u)));r4.w=nativeValue87.w;
vec4 nativeValue88=((r4).wwww)*(uintBitsToFloat(uvec4(0x40490fdau,0x40490fdau,0x40490fdau,0x40490fdau)));r4.w=nativeValue88.w;
vec4 nativeAngle89=(r4).wwww;
vec4 nativeValue89=sin(nativeAngle89);r6.x=nativeValue89.x;
vec4 nativeValue90=cos(nativeAngle89);r7.x=nativeValue90.x;
vec4 nativeValue91=((r6).xxxx)*(uintBitsToFloat(uvec4(0x00000000u,0x3f800000u,0x00000000u,0x00000000u)));r8.xyz=nativeValue91.xyz;
vec4 nativeValue92=vec4(dot(((r6).yyyy).xyzw,(uintBitsToFloat(uvec4(0x3f7553f7u,0x3fa11d0eu,0x410ca03fu,0x4284710au))).xyzw));r4.w=nativeValue92.w;
vec4 nativeValue93=fract((r4).wwww);r4.w=nativeValue93.w;
vec4 nativeValue94=((r4).wwww)*((r4).wwww);r4.w=nativeValue94.w;
vec4 nativeValue95=((r4).wwww)*(uintBitsToFloat(uvec4(0x437b0000u,0x437b0000u,0x437b0000u,0x437b0000u)));r4.w=nativeValue95.w;
vec4 nativeValue96=fract((r4).wwww);r4.w=nativeValue96.w;
vec4 nativeValue97=fma((r4).wwww,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)),uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0xbf000000u,0xbf000000u)));r4.w=nativeValue97.w;
vec4 nativeValue98=((r4).wwww)*(uintBitsToFloat(uvec4(0x40490fdau,0x40490fdau,0x40490fdau,0x40490fdau)));r4.w=nativeValue98.w;
vec4 nativeAngle99=(r4).wwww;
vec4 nativeValue99=sin(nativeAngle99);r6.x=nativeValue99.x;
vec4 nativeValue100=cos(nativeAngle99);r9.x=nativeValue100.x;
vec4 nativeValue101=((r6).xxxx)*(uintBitsToFloat(uvec4(0x3f800000u,0x00000000u,0x00000000u,0x00000000u)));r6.xyz=nativeValue101.xyz;
vec4 nativeValue102=((C_cb9[int(floatBitsToInt(r4).y)+32]).yyzx)*(-((C_cb9[int(floatBitsToInt(r4).y)+32]).zzxy));r7.yzw=nativeValue102.yzw;
vec4 nativeValue103=fma(-((C_cb9[int(floatBitsToInt(r4).y)+32]).yyzx),(C_cb9[int(floatBitsToInt(r4).y)+32]).zzxy,-((r7).yyzw));r7.yzw=nativeValue103.yzw;
vec4 nativeValue104=vec4(dot((-((C_cb9[int(floatBitsToInt(r4).y)+32]).xyzx)).xyz,((C_cb9[int(floatBitsToInt(r4).y)+32]).xyzx).xyz));r4.w=nativeValue104.w;
vec4 nativeValue105=-((r4).wwww);r10.w=nativeValue105.w;
vec4 nativeValue106=fma((C_cb9[int(floatBitsToInt(r4).y)+32]).wwww,(C_cb9[int(floatBitsToInt(r4).y)+32]).xyzx,(r7).yzwy);r10.xyz=nativeValue106.xyz;
vec4 nativeValue107=(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x3f800000u)))*((C_cb9[int(floatBitsToInt(r4).y)+32]).xyzw);r11.xyzw=nativeValue107.xyzw;
vec4 nativeValue108=fma((C_cb9[int(floatBitsToInt(r4).y)+32]).wwww,(r11).xyzw,(r10).xyzw);r10.xyzw=nativeValue108.xyzw;
vec4 nativeValue109=((r8).yzzy)*((r10).zxyy);r12.xyzw=nativeValue109.xyzw;
vec4 nativeValue110=fma(-((r8).zzzy),(r10).yyzx,(r12).xxyz);r7.yzw=nativeValue110.yzw;
vec4 nativeValue111=-((r12).wwww);r12.w=nativeValue111.w;
vec4 nativeValue112=fma((r7).xxxx,(r10).xyzx,(r7).yzwy);r12.xyz=nativeValue112.xyz;
vec4 nativeValue113=(r7).xxxx;r8.w=nativeValue113.w;
vec4 nativeValue114=fma((r10).wwww,(r8).xyzw,(r12).xyzw);r7.xyzw=nativeValue114.xyzw;
vec4 nativeValue115=((r7).yzxy)*((C_cb9[int(floatBitsToInt(r4).y)+32]).zxyz);r8.xyz=nativeValue115.xyz;
vec4 nativeValue116=fma((C_cb9[int(floatBitsToInt(r4).y)+32]).yzxy,(r7).zxyz,-((r8).xyzx));r8.xyz=nativeValue116.xyz;
vec4 nativeValue117=vec4(dot(((C_cb9[int(floatBitsToInt(r4).y)+32]).xyzx).xyz,((r7).xyzx).xyz));r4.w=nativeValue117.w;
vec4 nativeValue118=-((r4).wwww);r10.w=nativeValue118.w;
vec4 nativeValue119=fma((C_cb9[int(floatBitsToInt(r4).y)+32]).wwww,(r7).xyzx,(r8).xyzx);r10.xyz=nativeValue119.xyz;
vec4 nativeValue120=fma((r7).wwww,(C_cb9[int(floatBitsToInt(r4).y)+32]).xyzw,(r10).xyzw);r7.xyzw=nativeValue120.xyzw;
vec4 nativeValue121=((r7).yzxy)*(-((C_cb9[int(floatBitsToInt(r4).y)+32]).zxyz));r8.xyz=nativeValue121.xyz;
vec4 nativeValue122=fma(-((C_cb9[int(floatBitsToInt(r4).y)+32]).yzxy),(r7).zxyz,-((r8).xyzx));r8.xyz=nativeValue122.xyz;
vec4 nativeValue123=vec4(dot((-((C_cb9[int(floatBitsToInt(r4).y)+32]).xyzx)).xyz,((r7).xyzx).xyz));r4.w=nativeValue123.w;
vec4 nativeValue124=-((r4).wwww);r10.w=nativeValue124.w;
vec4 nativeValue125=fma((C_cb9[int(floatBitsToInt(r4).y)+32]).wwww,(r7).xyzx,(r8).xyzx);r10.xyz=nativeValue125.xyz;
vec4 nativeValue126=fma((r7).wwww,(r11).xyzw,(r10).xyzw);r7.xyzw=nativeValue126.xyzw;
vec4 nativeValue127=((r6).zzxx)*((r7).zxyx);r8.xyzw=nativeValue127.xyzw;
vec4 nativeValue128=fma(-((r6).zxzz),(r7).yzxy,(r8).xyzx);r8.xyz=nativeValue128.xyz;
vec4 nativeValue129=-((r8).wwww);r10.w=nativeValue129.w;
vec4 nativeValue130=fma((r9).xxxx,(r7).xyzx,(r8).xyzx);r10.xyz=nativeValue130.xyz;
vec4 nativeValue131=(r9).xxxx;r6.w=nativeValue131.w;
vec4 nativeValue132=fma((r7).wwww,(r6).xyzw,(r10).xyzw);r6.xyzw=nativeValue132.xyzw;
vec4 nativeValue133=((r6).yzxy)*((C_cb9[int(floatBitsToInt(r4).y)+32]).zxyz);r7.xyz=nativeValue133.xyz;
vec4 nativeValue134=fma((C_cb9[int(floatBitsToInt(r4).y)+32]).yzxy,(r6).zxyz,-((r7).xyzx));r7.xyz=nativeValue134.xyz;
vec4 nativeValue135=vec4(dot(((C_cb9[int(floatBitsToInt(r4).y)+32]).xyzx).xyz,((r6).xyzx).xyz));r4.w=nativeValue135.w;
vec4 nativeValue136=-((r4).wwww);r8.w=nativeValue136.w;
vec4 nativeValue137=fma((C_cb9[int(floatBitsToInt(r4).y)+32]).wwww,(r6).xyzx,(r7).xyzx);r8.xyz=nativeValue137.xyz;
vec4 nativeValue138=fma((r6).wwww,(C_cb9[int(floatBitsToInt(r4).y)+32]).xyzw,(r8).xyzw);r6.xyzw=nativeValue138.xyzw;
vec4 nativeValue139=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue139.z;
vec4 nativeValue140=vec4(floatBitsToUint((r0).zzzz));r4.w=nativeValue140.w;
vec4 nativeValue141=((r4).wwww)*(uintBitsToFloat(uvec4(0x30c90fdbu,0x30c90fdbu,0x30c90fdbu,0x30c90fdbu)));r4.w=nativeValue141.w;
vec4 nativeValue142=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue142.z;
vec4 nativeValue143=vec4(floatBitsToUint((r0).zzzz));r0.z=nativeValue143.z;
vec4 nativeValue144=((r4).xxxx)*((r0).zzzz);r0.z=nativeValue144.z;
vec4 nativeValue145=((r0).zzzz)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r0.z=nativeValue145.z;
vec4 nativeAngle146=(r0).zzzz;
vec4 nativeValue146=sin(nativeAngle146);r4.x=nativeValue146.x;
vec4 nativeValue147=cos(nativeAngle146);r7.x=nativeValue147.x;
vec4 nativeAngle148=(r4).wwww;
vec4 nativeValue148=sin(nativeAngle148);r8.x=nativeValue148.x;
vec4 nativeValue149=cos(nativeAngle148);r9.x=nativeValue149.x;
vec4 nativeValue150=((r4).xxxx)*((r8).xxxx);r7.y=nativeValue150.y;
vec4 nativeValue151=((r4).xxxx)*((r9).xxxx);r7.z=nativeValue151.z;
vec4 nativeValue152=((r0).wwww)*((r7).xyzx);r7.xyz=nativeValue152.xyz;
vec4 nativeValue153=((C_cb9[int(floatBitsToInt(r0).y)+0]).zxyz)*((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy);r8.xyz=nativeValue153.xyz;
vec4 nativeValue154=fma((C_cb9[int(floatBitsToInt(r0).y)+0]).yzxy,(C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz,-((r8).xyzx));r8.xyz=nativeValue154.xyz;
vec4 nativeValue155=vec4(dot(((C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx).xyz,((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx).xyz));r0.z=nativeValue155.z;
vec4 nativeValue156=-((r0).zzzz);r8.w=nativeValue156.w;
vec4 nativeValue157=(C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx;r9.xyz=nativeValue157.xyz;
vec4 nativeValue158=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r9.w=nativeValue158.w;
vec4 nativeValue159=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r9).xyzw,(r8).xyzw);r8.xyzw=nativeValue159.xyzw;
vec4 nativeValue160=((r8).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz));r9.xyz=nativeValue160.xyz;
vec4 nativeValue161=fma(-((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy),(r8).zxyz,-((r9).xyzx));r9.xyz=nativeValue161.xyz;
vec4 nativeValue162=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r8).xyzx,(r9).xyzx);r8.xyz=nativeValue162.xyz;
vec4 nativeValue163=fma((r8).wwww,-((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx),(r8).xyzx);r8.xyz=nativeValue163.xyz;
vec4 nativeValue164=((r6).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz));r9.xyz=nativeValue164.xyz;
vec4 nativeValue165=fma(-((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy),(r6).zxyz,-((r9).xyzx));r9.xyz=nativeValue165.xyz;
vec4 nativeValue166=vec4(dot((-((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx)).xyz,((r6).xyzx).xyz));r0.z=nativeValue166.z;
vec4 nativeValue167=-((r0).zzzz);r10.w=nativeValue167.w;
vec4 nativeValue168=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r6).xyzx,(r9).xyzx);r10.xyz=nativeValue168.xyz;
vec4 nativeValue169=(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x3f800000u)))*((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzw);r9.xyzw=nativeValue169.xyzw;
vec4 nativeValue170=fma((r6).wwww,(r9).xyzw,(r10).xyzw);r6.xyzw=nativeValue170.xyzw;
vec4 nativeValue171=((C_cb9[int(floatBitsToInt(r4).y)+0]).zxyz)*((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy);r9.xyz=nativeValue171.xyz;
vec4 nativeValue172=fma((C_cb9[int(floatBitsToInt(r4).y)+0]).yzxy,(C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz,-((r9).xyzx));r9.xyz=nativeValue172.xyz;
vec4 nativeValue173=vec4(dot(((C_cb9[int(floatBitsToInt(r4).y)+0]).xyzx).xyz,((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx).xyz));r0.z=nativeValue173.z;
vec4 nativeValue174=-((r0).zzzz);r9.w=nativeValue174.w;
vec4 nativeValue175=(C_cb9[int(floatBitsToInt(r4).y)+0]).xyzx;r10.xyz=nativeValue175.xyz;
vec4 nativeValue176=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r10.w=nativeValue176.w;
vec4 nativeValue177=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r10).xyzw,(r9).xyzw);r9.xyzw=nativeValue177.xyzw;
vec4 nativeValue178=((r9).yzyx)*(-((C_cb9[int(floatBitsToInt(r0).y)+32]).zxzy));r4.xyw=nativeValue178.xyw;
vec4 nativeValue179=fma(-((C_cb9[int(floatBitsToInt(r0).y)+32]).yzyx),(r9).zxzy,-((r4).xyxw));r4.xyw=nativeValue179.xyw;
vec4 nativeValue180=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r9).xyxz,(r4).xyxw);r4.xyw=nativeValue180.xyw;
vec4 nativeValue181=fma((r9).wwww,-((C_cb9[int(floatBitsToInt(r0).y)+32]).xxyz),(r4).xxyw);r0.yzw=nativeValue181.yzw;
vec4 nativeValue182=((r0).yzwy)+(-((r8).xyzx));r8.xyz=nativeValue182.xyz;
vec4 nativeValue183=(-((r6).yyzx))*((r7).zzxy);r0.yzw=nativeValue183.yzw;
vec4 nativeValue184=fma((r7).yzxy,-((r6).zxyz),-((r0).yzwy));r9.xyz=nativeValue184.xyz;
vec4 nativeValue185=vec4(dot(((r7).xyzx).xyz,(-((r6).xyzx)).xyz));r0.y=nativeValue185.y;
vec4 nativeValue186=-((r0).yyyy);r9.w=nativeValue186.w;
vec4 nativeValue187=((r7).xyzx)*((r6).wwww);r7.xyz=nativeValue187.xyz;
vec4 nativeValue188=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r7.w=nativeValue188.w;
vec4 nativeValue189=((r7).xyzw)+((r9).xyzw);r7.xyzw=nativeValue189.xyzw;
vec4 nativeValue190=((r6).zzxy)*((r7).yyzx);r0.yzw=nativeValue190.yzw;
vec4 nativeValue191=fma((r6).yyzx,(r7).zzxy,-((r0).yyzw));r0.yzw=nativeValue191.yzw;
vec4 nativeValue192=fma((r6).wwww,(r7).xxyz,(r0).yyzw);r0.yzw=nativeValue192.yzw;
vec4 nativeValue193=fma((r7).wwww,(r6).xyzx,(r0).yzwy);r6.xyz=nativeValue193.xyz;
vec4 nativeValue194=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000006u,0x00000006u,0x00000006u,0x00000006u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).xxxx));r0.x=nativeValue194.x;
vec4 nativeValue195=uintBitsToFloat(uvec4(0x47c35000u,0x47c35000u,0x47c35000u,0x47c35000u));r6.w=nativeValue195.w;
uint nativeUavAddress196=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress196<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress196]=(r6).xyzw;
vec4 nativeValue197=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r6.xyzw=nativeValue197.xyzw;
vec4 nativeValue198=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r8.w=nativeValue198.w;
uint nativeUavAddress199=(floatBitsToUint((r6).xxxx)).x;
if(nativeUavAddress199<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress199]=(r8).xyzw;
vec4 nativeValue200=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.xyz=nativeValue200.xyz;
uint nativeUavAddress201=(floatBitsToUint((r6).yyyy)).x;
if(nativeUavAddress201<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress201]=(r1).xyzw;
uint nativeUavAddress202=(floatBitsToUint((r6).zzzz)).x;
if(nativeUavAddress202<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress202]=(r2).xyzw;
vec4 nativeValue203=(r4).zzzz;r3.w=nativeValue203.w;
uint nativeUavAddress204=(floatBitsToUint((r6).wwww)).x;
if(nativeUavAddress204<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress204]=(r3).xyzw;
vec4 nativeValue205=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000005u,0x00000005u,0x00000005u,0x00000005u)))));r0.y=nativeValue205.y;
vec4 nativeValue206=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r5.yzw=nativeValue206.yzw;
uint nativeUavAddress207=(floatBitsToUint((r0).yyyy)).x;
if(nativeUavAddress207<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress207]=(r5).xyzw;
}
return;
}

void main(){d2SourceCompute();}
