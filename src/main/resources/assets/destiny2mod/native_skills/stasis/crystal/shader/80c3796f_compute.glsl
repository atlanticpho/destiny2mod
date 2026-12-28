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
vec4 r0,r1,r2,r3,r4,r5,r6,r7,r8,r9,r10,r11;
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
vec4 nativeValue24=((r0).wwww)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r2.x=nativeValue24.x;
vec4 nativeValue25=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue25.z;
vec4 nativeValue26=vec4(floatBitsToUint((r0).zzzz));r0.w=nativeValue26.w;
vec4 nativeValue27=((r0).wwww)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r2.y=nativeValue27.y;
vec4 nativeValue28=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue28.z;
vec4 nativeValue29=vec4(floatBitsToUint((r0).zzzz));r0.w=nativeValue29.w;
vec4 nativeValue30=((r0).wwww)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r2.z=nativeValue30.z;
vec4 nativeValue31=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue31.z;
vec4 nativeValue32=vec4(floatBitsToUint((r0).zzzz));r0.w=nativeValue32.w;
vec4 nativeValue33=((r0).wwww)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r2.w=nativeValue33.w;
vec4 nativeValue34=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue34.z;
vec4 nativeValue35=vec4(floatBitsToUint((r0).zzzz));r0.w=nativeValue35.w;
vec4 nativeValue36=((r0).wwww)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r3.x=nativeValue36.x;
vec4 nativeValue37=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue37.z;
vec4 nativeValue38=vec4(floatBitsToUint((r0).zzzz));r0.w=nativeValue38.w;
vec4 nativeValue39=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue39.z;
vec4 nativeValue40=vec4(floatBitsToUint((r0).zzzz));r4.x=nativeValue40.x;
vec4 nativeValue41=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue41.z;
vec4 nativeValue42=vec4(floatBitsToUint((r0).zzzz));r4.y=nativeValue42.y;
vec4 nativeValue43=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue43.z;
vec4 nativeValue44=vec4(floatBitsToUint((r0).zzzz));r4.z=nativeValue44.z;
vec4 nativeValue45=((r4).zzzz)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r5.x=nativeValue45.x;
vec4 nativeValue46=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue46.z;
vec4 nativeValue47=vec4(floatBitsToUint((r0).zzzz));r4.z=nativeValue47.z;
vec4 nativeValue48=((r4).zzzz)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r5.y=nativeValue48.y;
vec4 nativeValue49=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue49.z;
vec4 nativeValue50=vec4(floatBitsToUint((r0).zzzz));r4.z=nativeValue50.z;
vec4 nativeValue51=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue51.z;
vec4 nativeValue52=vec4(floatBitsToUint((r0).zzzz));r4.w=nativeValue52.w;
vec4 nativeValue53=((r4).zzzw)*(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x2f800000u,0x2f800000u)));r5.zw=nativeValue53.zw;
vec4 nativeValue54=((r0).wwww)*(uintBitsToFloat(uvec4(0x00000000u,0x2f800000u,0x3075c87eu,0x00000000u)));r3.yz=nativeValue54.yz;
vec4 nativeValue55=fma((r0).wwww,uintBitsToFloat(uvec4(0x2feb90fbu,0x2feb90fbu,0x2feb90fbu,0x2feb90fbu)),uintBitsToFloat(uvec4(0xc095c87eu,0xc095c87eu,0xc095c87eu,0xc095c87eu)));r0.w=nativeValue55.w;
vec4 nativeValue56=((r3).yyyy)*((r3).yyyy);r4.w=nativeValue56.w;
vec4 nativeValue57=sourceSat(fma((r0).wwww,(r4).wwww,(r3).zzzz));r0.w=nativeValue57.w;
vec4 nativeValue58=fma((r0).wwww,uintBitsToFloat(uvec4(0x3dcccccdu,0x3dcccccdu,0x3dcccccdu,0x3dcccccdu)),uintBitsToFloat(uvec4(0x3dcccccdu,0x3dcccccdu,0x3dcccccdu,0x3dcccccdu)));r6.x=nativeValue58.x;
vec4 nativeValue59=fma((r4).yyyy,uintBitsToFloat(uvec4(0x2fc00000u,0x2fc00000u,0x2fc00000u,0x2fc00000u)),uintBitsToFloat(uvec4(0x3fc00000u,0x3fc00000u,0x3fc00000u,0x3fc00000u)));r1.w=nativeValue59.w;
vec4 nativeValue60=(uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)))+((C_cb10[0]).xxxx);r0.w=nativeValue60.w;
vec4 nativeValue61=intBitsToFloat(sourceFtoi((r0).wwww));r0.w=nativeValue61.w;
vec4 nativeValue62=((r4).xxxy)*(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x2f800000u,0x2f800000u)));r3.zw=nativeValue62.zw;
vec4 nativeValue63=fma((r4).xxxx,uintBitsToFloat(uvec4(0x2fc00000u,0x00000000u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0xbf000000u,0x00000000u,0x00000000u,0x00000000u)));r4.xyw=nativeValue63.xyw;
vec4 nativeValue64=((r4).wwxx)*(-((C_cb9[int(floatBitsToInt(r0).w)+32]).zxyx));r7.xyzw=nativeValue64.xyzw;
vec4 nativeValue65=fma(-((r4).wxww),-((C_cb9[int(floatBitsToInt(r0).w)+32]).yzxy),(r7).xyzx);r8.xyz=nativeValue65.xyz;
vec4 nativeValue66=-((r7).wwww);r8.w=nativeValue66.w;
vec4 nativeValue67=((r4).xywx)*((C_cb9[int(floatBitsToInt(r0).w)+32]).wwww);r7.xyz=nativeValue67.xyz;
vec4 nativeValue68=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r7.w=nativeValue68.w;
vec4 nativeValue69=((r7).xyzw)+((r8).xyzw);r7.xyzw=nativeValue69.xyzw;
vec4 nativeValue70=((r7).yzyx)*((C_cb9[int(floatBitsToInt(r0).w)+32]).zxzy);r4.xyw=nativeValue70.xyw;
vec4 nativeValue71=fma((C_cb9[int(floatBitsToInt(r0).w)+32]).yzyx,(r7).zxzy,-((r4).xyxw));r4.xyw=nativeValue71.xyw;
vec4 nativeValue72=fma((C_cb9[int(floatBitsToInt(r0).w)+32]).wwww,(r7).xyxz,(r4).xyxw);r4.xyw=nativeValue72.xyw;
vec4 nativeValue73=fma((r7).wwww,(C_cb9[int(floatBitsToInt(r0).w)+32]).xyxz,(r4).xyxw);r4.xyw=nativeValue73.xyw;
vec4 nativeValue74=((r4).xyxw)+((C_cb9[int(floatBitsToInt(r0).w)+0]).xyxz);r4.xyw=nativeValue74.xyw;
vec4 nativeValue75=fma((r4).zzzz,uintBitsToFloat(uvec4(0x2e97b41cu,0x3066969au,0x2e3def85u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0xbf985ec4u,0x3f50841fu,0x00000000u)));r7.xyz=nativeValue75.xyz;
vec4 nativeValue76=uintBitsToFloat(uvec4(greaterThanEqual((r4).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x4eb851ecu,0x4f162fcfu,0x4f800000u))))*0xffffffffu);r8.xyzw=nativeValue76.xyzw;
vec4 nativeValue77=uintBitsToFloat((floatBitsToUint((r8).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r8.xyzw=nativeValue77.xyzw;
vec4 nativeValue78=((r8).yzwy)+((r8).xyzx);r8.xyz=nativeValue78.xyz;
vec4 nativeValue79=((r8).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r8.xyz=nativeValue79.xyz;
vec4 nativeValue80=((r8).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r8.xyz=nativeValue80.xyz;
vec4 nativeValue81=fract((r8).xyzx);r8.xyz=nativeValue81.xyz;
vec4 nativeValue82=((r7).xyzx)*((r8).xyzx);r7.xyz=nativeValue82.xyz;
vec4 nativeValue83=((r7).xyxx)+((r7).xyxx);r7.xy=nativeValue83.xy;
vec4 nativeValue84=((r7).yyyy)+((r7).xxxx);r4.z=nativeValue84.z;
vec4 nativeValue85=sourceSat(fma((r7).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r4).zzzz));r4.z=nativeValue85.z;
vec4 nativeValue86=fma((r4).zzzz,uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0xbf000000u,0xbf000000u)),uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)));r7.z=nativeValue86.z;
vec4 nativeValue87=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue87.z;
vec4 nativeValue88=vec4(floatBitsToUint((r0).zzzz));r0.z=nativeValue88.z;
vec4 nativeValue89=((r0).zzzz)*(uintBitsToFloat(uvec4(0x30c90fdbu,0x30c90fdbu,0x30c90fdbu,0x30c90fdbu)));r0.z=nativeValue89.z;
vec4 nativeAngle90=(r0).zzzz;
vec4 nativeValue90=sin(nativeAngle90);r8.x=nativeValue90.x;
vec4 nativeValue91=cos(nativeAngle90);r9.x=nativeValue91.x;
vec4 nativeValue92=((r8).xxxx)*(uintBitsToFloat(uvec4(0x3dcccccdu,0x3dcccccdu,0x3dcccccdu,0x3dcccccdu)));r6.y=nativeValue92.y;
vec4 nativeValue93=((r9).xxxx)*(uintBitsToFloat(uvec4(0x3dcccccdu,0x3dcccccdu,0x3dcccccdu,0x3dcccccdu)));r6.z=nativeValue93.z;
vec4 nativeValue94=vec4(dot(((r6).yzyy).xy,((r6).yzyy).xy));r0.z=nativeValue94.z;
vec4 nativeValue95=inversesqrt((r0).zzzz);r0.z=nativeValue95.z;
vec4 nativeValue96=((r0).zzzz)*((r6).xyzx);r8.xyz=nativeValue96.xyz;
vec4 nativeValue97=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r6.w=nativeValue97.w;
vec4 nativeValue98=((r6).wxxw)*((r8).xyzx);r8.xyz=nativeValue98.xyz;
vec4 nativeValue99=((C_cb9[int(floatBitsToInt(r0).y)+0]).zxyz)*((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy);r9.xyz=nativeValue99.xyz;
vec4 nativeValue100=fma((C_cb9[int(floatBitsToInt(r0).y)+0]).yzxy,(C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz,-((r9).xyzx));r9.xyz=nativeValue100.xyz;
vec4 nativeValue101=vec4(dot(((C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx).xyz,((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx).xyz));r0.z=nativeValue101.z;
vec4 nativeValue102=-((r0).zzzz);r9.w=nativeValue102.w;
vec4 nativeValue103=(C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx;r10.xyz=nativeValue103.xyz;
vec4 nativeValue104=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r10.w=nativeValue104.w;
vec4 nativeValue105=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r10).xyzw,(r9).xyzw);r9.xyzw=nativeValue105.xyzw;
vec4 nativeValue106=((r9).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz));r10.xyz=nativeValue106.xyz;
vec4 nativeValue107=fma(-((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy),(r9).zxyz,-((r10).xyzx));r10.xyz=nativeValue107.xyz;
vec4 nativeValue108=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r9).xyzx,(r10).xyzx);r9.xyz=nativeValue108.xyz;
vec4 nativeValue109=fma((r9).wwww,-((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx),(r9).xyzx);r9.xyz=nativeValue109.xyz;
vec4 nativeValue110=((C_cb9[int(floatBitsToInt(r0).w)+32]).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz));r10.xyz=nativeValue110.xyz;
vec4 nativeValue111=fma(-((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy),(C_cb9[int(floatBitsToInt(r0).w)+32]).zxyz,-((r10).xyzx));r10.xyz=nativeValue111.xyz;
vec4 nativeValue112=vec4(dot((-((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx)).xyz,((C_cb9[int(floatBitsToInt(r0).w)+32]).xyzx).xyz));r0.z=nativeValue112.z;
vec4 nativeValue113=-((r0).zzzz);r11.w=nativeValue113.w;
vec4 nativeValue114=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(C_cb9[int(floatBitsToInt(r0).w)+32]).xyzx,(r10).xyzx);r11.xyz=nativeValue114.xyz;
vec4 nativeValue115=(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x3f800000u)))*((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzw);r10.xyzw=nativeValue115.xyzw;
vec4 nativeValue116=fma((C_cb9[int(floatBitsToInt(r0).w)+32]).wwww,(r10).xyzw,(r11).xyzw);r10.xyzw=nativeValue116.xyzw;
vec4 nativeValue117=((r4).wxyw)*((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy);r11.xyz=nativeValue117.xyz;
vec4 nativeValue118=fma((r4).ywxy,(C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz,-((r11).xyzx));r11.xyz=nativeValue118.xyz;
vec4 nativeValue119=vec4(dot(((r4).xywx).xyz,((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx).xyz));r0.z=nativeValue119.z;
vec4 nativeValue120=-((r0).zzzz);r11.w=nativeValue120.w;
vec4 nativeValue121=((r4).xywx)*((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww);r4.xyz=nativeValue121.xyz;
vec4 nativeValue122=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r4.w=nativeValue122.w;
vec4 nativeValue123=((r4).xyzw)+((r11).xyzw);r4.xyzw=nativeValue123.xyzw;
vec4 nativeValue124=((r4).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz));r11.xyz=nativeValue124.xyz;
vec4 nativeValue125=fma(-((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy),(r4).zxyz,-((r11).xyzx));r11.xyz=nativeValue125.xyz;
vec4 nativeValue126=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r4).xyzx,(r11).xyzx);r4.xyz=nativeValue126.xyz;
vec4 nativeValue127=fma((r4).wwww,-((C_cb9[int(floatBitsToInt(r0).y)+32]).xxyz),(r4).xxyz);r0.yzw=nativeValue127.yzw;
vec4 nativeValue128=((r0).yyzw)+(-((r9).xxyz));r0.yzw=nativeValue128.yzw;
vec4 nativeValue129=((r6).zwyz)*(-((r10).yzxy));r4.xyz=nativeValue129.xyz;
vec4 nativeValue130=fma((r6).yzwy,-((r10).zxyz),-((r4).xyzx));r4.xyz=nativeValue130.xyz;
vec4 nativeValue131=vec4(dot(((r6).yzyy).xy,(-((r10).yzyy)).xy));r6.x=nativeValue131.x;
vec4 nativeValue132=-((r6).xxxx);r4.w=nativeValue132.w;
vec4 nativeValue133=fma((r10).wwww,(r6).wyzw,(r4).xyzw);r4.xyzw=nativeValue133.xyzw;
vec4 nativeValue134=((r4).yzxy)*((r10).zxyz);r6.xyz=nativeValue134.xyz;
vec4 nativeValue135=fma((r10).yzxy,(r4).zxyz,-((r6).xyzx));r6.xyz=nativeValue135.xyz;
vec4 nativeValue136=fma((r10).wwww,(r4).xyzx,(r6).xyzx);r4.xyz=nativeValue136.xyz;
vec4 nativeValue137=fma((r4).wwww,(r10).xyzx,(r4).xyzx);r4.xyz=nativeValue137.xyz;
vec4 nativeValue138=((r0).yzwy)+((r4).xyzx);r4.xyz=nativeValue138.xyz;
vec4 nativeValue139=((r8).zzxy)*(-((r10).yyzx));r0.yzw=nativeValue139.yzw;
vec4 nativeValue140=fma((r8).yzxy,-((r10).zxyz),-((r0).yzwy));r6.xyz=nativeValue140.xyz;
vec4 nativeValue141=vec4(dot(((r8).yzyy).xy,(-((r10).yzyy)).xy));r0.y=nativeValue141.y;
vec4 nativeValue142=-((r0).yyyy);r6.w=nativeValue142.w;
vec4 nativeValue143=((r8).xyzx)*((r10).wwww);r8.xyz=nativeValue143.xyz;
vec4 nativeValue144=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r8.w=nativeValue144.w;
vec4 nativeValue145=((r6).xyzw)+((r8).xyzw);r6.xyzw=nativeValue145.xyzw;
vec4 nativeValue146=((r6).yyzx)*((r10).zzxy);r0.yzw=nativeValue146.yzw;
vec4 nativeValue147=fma((r10).yyzx,(r6).zzxy,-((r0).yyzw));r0.yzw=nativeValue147.yzw;
vec4 nativeValue148=fma((r10).wwww,(r6).xxyz,(r0).yyzw);r0.yzw=nativeValue148.yzw;
vec4 nativeValue149=fma((r6).wwww,(r10).xyzx,(r0).yzwy);r6.xyz=nativeValue149.xyz;
vec4 nativeValue150=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000007u,0x00000007u,0x00000007u,0x00000007u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).xxxx));r0.x=nativeValue150.x;
vec4 nativeValue151=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r6.w=nativeValue151.w;
uint nativeUavAddress152=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress152<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress152]=(r6).xyzw;
vec4 nativeValue153=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r6.xyzw=nativeValue153.xyzw;
vec4 nativeValue154=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r4.w=nativeValue154.w;
uint nativeUavAddress155=(floatBitsToUint((r6).xxxx)).x;
if(nativeUavAddress155<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress155]=(r4).xyzw;
vec4 nativeValue156=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r7.xyw=nativeValue156.xyw;
uint nativeUavAddress157=(floatBitsToUint((r6).yyyy)).x;
if(nativeUavAddress157<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress157]=(r7).xyzw;
vec4 nativeValue158=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.yz=nativeValue158.yz;
uint nativeUavAddress159=(floatBitsToUint((r6).zzzz)).x;
if(nativeUavAddress159<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress159]=(r1).xyzw;
uint nativeUavAddress160=(floatBitsToUint((r6).wwww)).x;
if(nativeUavAddress160<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress160]=(r2).xyzw;
vec4 nativeValue161=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000005u,0x00000006u,0x00000000u)))));r0.yz=nativeValue161.yz;
uint nativeUavAddress162=(floatBitsToUint((r0).yyyy)).x;
if(nativeUavAddress162<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress162]=(r3).xyzw;
uint nativeUavAddress163=(floatBitsToUint((r0).zzzz)).x;
if(nativeUavAddress163<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress163]=(r5).xyzw;
}
return;
}

void main(){d2SourceCompute();}
