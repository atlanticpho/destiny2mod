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
vec4 nativeValue14=((r0).wwww)+((C_cb0[19]).xxxx);r1.x=nativeValue14.x;
vec4 nativeValue15=((r1).xxxx)+((C_cb0[21]).xxxx);r0.w=nativeValue15.w;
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
vec4 nativeValue28=((r2).xxxx)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r1.z=nativeValue28.z;
vec4 nativeValue29=uintBitsToFloat(floatBitsToUint((r0).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.w=nativeValue29.w;
vec4 nativeValue30=vec4(floatBitsToUint((r0).wwww));r2.x=nativeValue30.x;
vec4 nativeValue31=((r2).xxxx)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r1.w=nativeValue31.w;
vec4 nativeValue32=uintBitsToFloat(floatBitsToUint((r0).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.w=nativeValue32.w;
vec4 nativeValue33=vec4(floatBitsToUint((r0).wwww));r2.x=nativeValue33.x;
vec4 nativeValue34=uintBitsToFloat(floatBitsToUint((r0).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.w=nativeValue34.w;
vec4 nativeValue35=vec4(floatBitsToUint((r0).wwww));r2.y=nativeValue35.y;
vec4 nativeValue36=((r2).xyxx)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x00000000u,0x00000000u)));r3.xy=nativeValue36.xy;
vec4 nativeValue37=uintBitsToFloat(floatBitsToUint((r0).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.w=nativeValue37.w;
vec4 nativeValue38=vec4(floatBitsToUint((r0).wwww));r2.y=nativeValue38.y;
vec4 nativeValue39=uintBitsToFloat(floatBitsToUint((r0).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.w=nativeValue39.w;
vec4 nativeValue40=vec4(floatBitsToUint((r0).wwww));r2.z=nativeValue40.z;
vec4 nativeValue41=((r2).yyyz)*(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x2f800000u,0x2f800000u)));r3.zw=nativeValue41.zw;
vec4 nativeValue42=uintBitsToFloat(floatBitsToUint((r0).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.w=nativeValue42.w;
vec4 nativeValue43=vec4(floatBitsToUint((r0).wwww));r2.z=nativeValue43.z;
vec4 nativeValue44=((r2).zzzz)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r4.x=nativeValue44.x;
vec4 nativeValue45=uintBitsToFloat(floatBitsToUint((r0).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.w=nativeValue45.w;
vec4 nativeValue46=vec4(floatBitsToUint((r0).wwww));r2.z=nativeValue46.z;
vec4 nativeValue47=uintBitsToFloat(floatBitsToUint((r0).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.w=nativeValue47.w;
vec4 nativeValue48=vec4(floatBitsToUint((r0).wwww));r2.w=nativeValue48.w;
vec4 nativeValue49=((r2).zzwz)*(uintBitsToFloat(uvec4(0x00000000u,0x2f800000u,0x2f800000u,0x00000000u)));r4.yz=nativeValue49.yz;
vec4 nativeValue50=fma((r2).xxxx,uintBitsToFloat(uvec4(0x2f2b9ebfu,0x2fea5dc0u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0xbf54bb80u,0x00000000u,0x00000000u)));r5.xy=nativeValue50.xy;
vec4 nativeValue51=uintBitsToFloat(uvec4(greaterThanEqual((r2).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x4f374bc7u,0x4f800000u,0x00000000u))))*0xffffffffu);r6.xyz=nativeValue51.xyz;
vec4 nativeValue52=uintBitsToFloat((floatBitsToUint((r6).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r6.xyz=nativeValue52.xyz;
vec4 nativeValue53=((r6).yyyz)+((r6).xxxy);r2.xw=nativeValue53.xw;
vec4 nativeValue54=((r2).xxxw)+(uintBitsToFloat(uvec4(0x358637bdu,0x00000000u,0x00000000u,0x358637bdu)));r2.xw=nativeValue54.xw;
vec4 nativeValue55=((r2).xxxw)*(uintBitsToFloat(uvec4(0x3f000000u,0x00000000u,0x00000000u,0x3f000000u)));r2.xw=nativeValue55.xw;
vec4 nativeValue56=fract((r2).xxxw);r2.xw=nativeValue56.xw;
vec4 nativeValue57=((r5).xxxy)*((r2).xxxw);r2.xw=nativeValue57.xw;
vec4 nativeValue58=((r2).xxxw)*(uintBitsToFloat(uvec4(0x40000000u,0x00000000u,0x00000000u,0x40000000u)));r2.xw=nativeValue58.xw;
vec4 nativeValue59=((r2).wwww)+((r2).xxxx);r2.x=nativeValue59.x;
vec4 nativeValue60=sourceSat(((r2).xxxx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu))));r2.x=nativeValue60.x;
vec4 nativeValue61=fma((r2).yyyy,uintBitsToFloat(uvec4(0xb0000000u,0x3022f130u,0x304d2d7bu,0x00000000u)),uintBitsToFloat(uvec4(0x40400000u,0x3f320360u,0xc120d510u,0x00000000u)));r5.xyz=nativeValue61.xyz;
vec4 nativeValue62=((r3).zzzz)*((r3).zzzz);r2.w=nativeValue62.w;
vec4 nativeValue63=((r2).wwww)*((r5).xxxx);r5.x=nativeValue63.x;
vec4 nativeValue64=sourceMin((r5).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r5.x=nativeValue64.x;
vec4 nativeValue65=fma((r2).xxxx,uintBitsToFloat(uvec4(0x40e00000u,0x40e00000u,0x40e00000u,0x40e00000u)),uintBitsToFloat(uvec4(0xc0000000u,0xc0000000u,0xc0000000u,0xc0000000u)));r2.x=nativeValue65.x;
vec4 nativeValue66=fma((r5).xxxx,(r2).xxxx,uintBitsToFloat(uvec4(0x40a00000u,0x40a00000u,0x40a00000u,0x40a00000u)));r2.x=nativeValue66.x;
vec4 nativeValue67=((r2).yyyy)*(uintBitsToFloat(uvec4(0x2dd79421u,0x2dd79421u,0x2dd79421u,0x2dd79421u)));r5.x=nativeValue67.x;
vec4 nativeValue68=fma((r2).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3127c800u,0x2f8d793au,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0xc028f940u,0xbe5793deu,0x00000000u)));r6.xyz=nativeValue68.xyz;
vec4 nativeValue69=fma((r5).yyzy,(r2).wwww,(r6).xxyx);r5.yz=nativeValue69.yz;
vec4 nativeValue70=uintBitsToFloat(uvec4(greaterThanEqual((r2).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x4f03126fu,0x00000000u,0x4f800000u))))*0xffffffffu);r6.xyw=nativeValue70.xyw;
vec4 nativeValue71=uintBitsToFloat((floatBitsToUint((r6).xyxw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x3f800000u)))));r6.xyw=nativeValue71.xyw;
vec4 nativeValue72=((r6).ywyy)+((r6).xyxx);r6.xy=nativeValue72.xy;
vec4 nativeValue73=((r6).xyxx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x00000000u,0x00000000u)));r6.xy=nativeValue73.xy;
vec4 nativeValue74=((r6).xyxx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x00000000u,0x00000000u)));r6.xy=nativeValue74.xy;
vec4 nativeValue75=fract((r6).xyxx);r6.xy=nativeValue75.xy;
vec4 nativeValue76=((r5).yyzy)*((r6).xxyx);r5.yz=nativeValue76.yz;
vec4 nativeValue77=((r5).yyzy)*(uintBitsToFloat(uvec4(0x00000000u,0x40000000u,0x40000000u,0x00000000u)));r5.yz=nativeValue77.yz;
vec4 nativeValue78=((r5).zzzz)+((r5).yyyy);r5.y=nativeValue78.y;
vec4 nativeValue79=sourceSat(((r5).yyyy)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu))));r5.y=nativeValue79.y;
vec4 nativeValue80=fma((r5).yyyy,uintBitsToFloat(uvec4(0xc2b00000u,0xc2b00000u,0xc2b00000u,0xc2b00000u)),uintBitsToFloat(uvec4(0x42b40000u,0x42b40000u,0x42b40000u,0x42b40000u)));r5.y=nativeValue80.y;
vec4 nativeValue81=((r5).yyyy)*(uintBitsToFloat(uvec4(0x3c8ef998u,0x3c8ef998u,0x3c8ef998u,0x3c8ef998u)));r5.y=nativeValue81.y;
vec4 nativeValue82=fma((r6).zzzz,(r2).wwww,(r5).xxxx);r2.w=nativeValue82.w;
vec4 nativeValue83=sourceMax((r2).wwww,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r2.w=nativeValue83.w;
vec4 nativeValue84=fma((r2).wwww,uintBitsToFloat(uvec4(0xbecccccdu,0xbecccccdu,0xbecccccdu,0xbecccccdu)),uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r2.w=nativeValue84.w;
vec4 nativeValue85=fma((r2).yyyy,uintBitsToFloat(uvec4(0x2f400000u,0x2f400000u,0x2f400000u,0x2f400000u)),uintBitsToFloat(uvec4(0x3fc00000u,0x3fc00000u,0x3fc00000u,0x3fc00000u)));r1.y=nativeValue85.y;
vec4 nativeValue86=fma((r2).zzzz,uintBitsToFloat(uvec4(0x2e97b41cu,0x00000000u,0x3066969au,0x2e3def85u)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0xbf985ec4u,0x3f50841fu)));r5.xzw=nativeValue86.xzw;
vec4 nativeValue87=uintBitsToFloat(uvec4(greaterThanEqual((r2).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x4eb851ecu,0x4f162fcfu,0x4f800000u))))*0xffffffffu);r6.xyzw=nativeValue87.xyzw;
vec4 nativeValue88=uintBitsToFloat((floatBitsToUint((r6).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r6.xyzw=nativeValue88.xyzw;
vec4 nativeValue89=((r6).yzwy)+((r6).xyzx);r6.xyz=nativeValue89.xyz;
vec4 nativeValue90=((r6).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r6.xyz=nativeValue90.xyz;
vec4 nativeValue91=((r6).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r6.xyz=nativeValue91.xyz;
vec4 nativeValue92=fract((r6).xyzx);r6.xyz=nativeValue92.xyz;
vec4 nativeValue93=((r5).xxzw)*((r6).xxyz);r5.xzw=nativeValue93.xzw;
vec4 nativeValue94=((r5).xxzx)+((r5).xxzx);r2.yz=nativeValue94.yz;
vec4 nativeValue95=((r2).zzzz)+((r2).yyyy);r2.y=nativeValue95.y;
vec4 nativeValue96=sourceSat(fma((r5).wwww,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r2).yyyy));r2.y=nativeValue96.y;
vec4 nativeValue97=fma((r2).yyyy,uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0xbf000000u,0xbf000000u)),uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)));r6.z=nativeValue97.z;
vec4 nativeValue98=uintBitsToFloat(floatBitsToUint((r0).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.w=nativeValue98.w;
vec4 nativeValue99=vec4(floatBitsToUint((r0).wwww));r0.w=nativeValue99.w;
vec4 nativeValue100=((r0).wwww)*(uintBitsToFloat(uvec4(0x30c90fdbu,0x30c90fdbu,0x30c90fdbu,0x30c90fdbu)));r0.w=nativeValue100.w;
vec4 nativeAngle101=(r0).wwww;
vec4 nativeValue101=sin(nativeAngle101);r5.x=nativeValue101.x;
vec4 nativeValue102=cos(nativeAngle101);r7.x=nativeValue102.x;
vec4 nativeValue103=((r2).wwww)*((r5).xxxx);r8.y=nativeValue103.y;
vec4 nativeValue104=((r2).wwww)*((r7).xxxx);r8.z=nativeValue104.z;
vec4 nativeAngle105=(r5).yyyy;
vec4 nativeValue105=sin(nativeAngle105);r5.x=nativeValue105.x;
vec4 nativeValue106=cos(nativeAngle105);r7.x=nativeValue106.x;
vec4 nativeValue107=vec4(dot(((r8).yzyy).xy,((r8).yzyy).xy));r0.w=nativeValue107.w;
vec4 nativeValue108=sqrt((r0).wwww);r0.w=nativeValue108.w;
vec4 nativeValue109=sourceMax((r0).wwww,uintBitsToFloat(uvec4(0x38d1b717u,0x38d1b717u,0x38d1b717u,0x38d1b717u)));r0.w=nativeValue109.w;
vec4 nativeValue110=((r8).yyzy)/((r0).wwww);r2.yz=nativeValue110.yz;
vec4 nativeValue111=((r5).xxxx)*((r2).yyzy);r7.yz=nativeValue111.yz;
vec4 nativeValue112=((r2).xxxx)*((r7).xyzx);r2.xyz=nativeValue112.xyz;
vec4 nativeValue113=((C_cb9[int(floatBitsToInt(r0).z)+0]).zxyz)*((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy);r5.xyz=nativeValue113.xyz;
vec4 nativeValue114=fma((C_cb9[int(floatBitsToInt(r0).z)+0]).yzxy,(C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz,-((r5).xyzx));r5.xyz=nativeValue114.xyz;
vec4 nativeValue115=vec4(dot(((C_cb9[int(floatBitsToInt(r0).z)+0]).xyzx).xyz,((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx).xyz));r0.w=nativeValue115.w;
vec4 nativeValue116=-((r0).wwww);r5.w=nativeValue116.w;
vec4 nativeValue117=(C_cb9[int(floatBitsToInt(r0).z)+0]).xyzx;r7.xyz=nativeValue117.xyz;
vec4 nativeValue118=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r7.w=nativeValue118.w;
vec4 nativeValue119=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r7).xyzw,(r5).xyzw);r5.xyzw=nativeValue119.xyzw;
vec4 nativeValue120=((r5).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz));r7.xyz=nativeValue120.xyz;
vec4 nativeValue121=fma(-((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy),(r5).zxyz,-((r7).xyzx));r7.xyz=nativeValue121.xyz;
vec4 nativeValue122=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r5).xyzx,(r7).xyzx);r5.xyz=nativeValue122.xyz;
vec4 nativeValue123=fma((r5).wwww,-((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx),(r5).xyzx);r5.xyz=nativeValue123.xyz;
vec4 nativeValue124=((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz));r7.xyz=nativeValue124.xyz;
vec4 nativeValue125=fma(-((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy),(C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz,-((r7).xyzx));r7.xyz=nativeValue125.xyz;
vec4 nativeValue126=vec4(dot((-((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx)).xyz,((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx).xyz));r0.w=nativeValue126.w;
vec4 nativeValue127=-((r0).wwww);r9.w=nativeValue127.w;
vec4 nativeValue128=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx,(r7).xyzx);r9.xyz=nativeValue128.xyz;
vec4 nativeValue129=(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x3f800000u)))*((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzw);r7.xyzw=nativeValue129.xyzw;
vec4 nativeValue130=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r7).xyzw,(r9).xyzw);r7.xyzw=nativeValue130.xyzw;
vec4 nativeValue131=((C_cb9[int(floatBitsToInt(r0).y)+0]).zxyz)*((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy);r9.xyz=nativeValue131.xyz;
vec4 nativeValue132=fma((C_cb9[int(floatBitsToInt(r0).y)+0]).yzxy,(C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz,-((r9).xyzx));r9.xyz=nativeValue132.xyz;
vec4 nativeValue133=vec4(dot(((C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx).xyz,((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx).xyz));r0.w=nativeValue133.w;
vec4 nativeValue134=-((r0).wwww);r9.w=nativeValue134.w;
vec4 nativeValue135=(C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx;r10.xyz=nativeValue135.xyz;
vec4 nativeValue136=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r10.w=nativeValue136.w;
vec4 nativeValue137=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r10).xyzw,(r9).xyzw);r9.xyzw=nativeValue137.xyzw;
vec4 nativeValue138=((r9).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz));r10.xyz=nativeValue138.xyz;
vec4 nativeValue139=fma(-((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy),(r9).zxyz,-((r10).xyzx));r10.xyz=nativeValue139.xyz;
vec4 nativeValue140=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r9).xyzx,(r10).xyzx);r9.xyz=nativeValue140.xyz;
vec4 nativeValue141=fma((r9).wwww,-((C_cb9[int(floatBitsToInt(r0).z)+32]).xxyz),(r9).xxyz);r0.yzw=nativeValue141.yzw;
vec4 nativeValue142=((r0).yyzw)+(-((r5).xxyz));r0.yzw=nativeValue142.yzw;
vec4 nativeValue143=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r8.xw=nativeValue143.xw;
vec4 nativeValue144=(-((r7).yzxy))*((r8).zwyz);r5.xyz=nativeValue144.xyz;
vec4 nativeValue145=fma((r8).yzwy,-((r7).zxyz),-((r5).xyzx));r5.xyz=nativeValue145.xyz;
vec4 nativeValue146=vec4(dot(((r8).yzyy).xy,(-((r7).yzyy)).xy));r2.w=nativeValue146.w;
vec4 nativeValue147=-((r2).wwww);r5.w=nativeValue147.w;
vec4 nativeValue148=fma((r7).wwww,(r8).xyzw,(r5).xyzw);r5.xyzw=nativeValue148.xyzw;
vec4 nativeValue149=((r5).yzxy)*((r7).zxyz);r8.xyz=nativeValue149.xyz;
vec4 nativeValue150=fma((r7).yzxy,(r5).zxyz,-((r8).xyzx));r8.xyz=nativeValue150.xyz;
vec4 nativeValue151=fma((r7).wwww,(r5).xyzx,(r8).xyzx);r5.xyz=nativeValue151.xyz;
vec4 nativeValue152=fma((r5).wwww,(r7).xyzx,(r5).xyzx);r5.xyz=nativeValue152.xyz;
vec4 nativeValue153=((r0).yzwy)+((r5).xyzx);r5.xyz=nativeValue153.xyz;
vec4 nativeValue154=((r2).zzxy)*(-((r7).yyzx));r0.yzw=nativeValue154.yzw;
vec4 nativeValue155=fma((r2).yzxy,-((r7).zxyz),-((r0).yzwy));r8.xyz=nativeValue155.xyz;
vec4 nativeValue156=vec4(dot(((r2).xyzx).xyz,(-((r7).xyzx)).xyz));r0.y=nativeValue156.y;
vec4 nativeValue157=-((r0).yyyy);r8.w=nativeValue157.w;
vec4 nativeValue158=((r2).xyzx)*((r7).wwww);r2.xyz=nativeValue158.xyz;
vec4 nativeValue159=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.w=nativeValue159.w;
vec4 nativeValue160=((r2).xyzw)+((r8).xyzw);r2.xyzw=nativeValue160.xyzw;
vec4 nativeValue161=((r2).yyzx)*((r7).zzxy);r0.yzw=nativeValue161.yzw;
vec4 nativeValue162=fma((r7).yyzx,(r2).zzxy,-((r0).yyzw));r0.yzw=nativeValue162.yzw;
vec4 nativeValue163=fma((r7).wwww,(r2).xxyz,(r0).yyzw);r0.yzw=nativeValue163.yzw;
vec4 nativeValue164=fma((r2).wwww,(r7).xyzx,(r0).yzwy);r2.xyz=nativeValue164.xyz;
vec4 nativeValue165=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000006u,0x00000006u,0x00000006u,0x00000006u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).xxxx));r0.x=nativeValue165.x;
vec4 nativeValue166=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.w=nativeValue166.w;
uint nativeUavAddress167=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress167<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress167]=(r2).xyzw;
vec4 nativeValue168=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r2.xyzw=nativeValue168.xyzw;
vec4 nativeValue169=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r5.w=nativeValue169.w;
uint nativeUavAddress170=(floatBitsToUint((r2).xxxx)).x;
if(nativeUavAddress170<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress170]=(r5).xyzw;
vec4 nativeValue171=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r6.xyw=nativeValue171.xyw;
uint nativeUavAddress172=(floatBitsToUint((r2).yyyy)).x;
if(nativeUavAddress172<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress172]=(r6).xyzw;
uint nativeUavAddress173=(floatBitsToUint((r2).zzzz)).x;
if(nativeUavAddress173<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress173]=(r1).xyzw;
uint nativeUavAddress174=(floatBitsToUint((r2).wwww)).x;
if(nativeUavAddress174<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress174]=(r3).xyzw;
vec4 nativeValue175=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000005u,0x00000005u,0x00000005u,0x00000005u)))));r0.y=nativeValue175.y;
vec4 nativeValue176=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r4.w=nativeValue176.w;
uint nativeUavAddress177=(floatBitsToUint((r0).yyyy)).x;
if(nativeUavAddress177<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress177]=(r4).xyzw;
}
return;
}

void main(){d2SourceCompute();}
