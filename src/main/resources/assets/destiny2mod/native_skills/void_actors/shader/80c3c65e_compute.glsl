#version 430
layout(local_size_x=64,local_size_y=1,local_size_z=1)in;
uniform vec4 C_cb0[92];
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
vec4 r0,r1,r2,r3,r4,r5,r6,r7,r8,r9;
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
vec4 nativeValue14=((r0).wwww)+((C_cb0[19]).xxxx);r1.z=nativeValue14.z;
vec4 nativeValue15=((r1).zzzz)+((C_cb0[21]).xxxx);r0.w=nativeValue15.w;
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
vec4 nativeValue28=((r2).xxxx)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r2.x=nativeValue28.x;
vec4 nativeValue29=uintBitsToFloat(floatBitsToUint((r0).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.w=nativeValue29.w;
vec4 nativeValue30=vec4(floatBitsToUint((r0).wwww));r3.x=nativeValue30.x;
vec4 nativeValue31=((r3).xxxx)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r2.y=nativeValue31.y;
vec4 nativeValue32=uintBitsToFloat(floatBitsToUint((r0).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.w=nativeValue32.w;
vec4 nativeValue33=vec4(floatBitsToUint((r0).wwww));r3.x=nativeValue33.x;
vec4 nativeValue34=((r3).xxxx)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r2.z=nativeValue34.z;
vec4 nativeValue35=uintBitsToFloat(floatBitsToUint((r0).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.w=nativeValue35.w;
vec4 nativeValue36=vec4(floatBitsToUint((r0).wwww));r3.x=nativeValue36.x;
vec4 nativeValue37=uintBitsToFloat(floatBitsToUint((r0).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.w=nativeValue37.w;
vec4 nativeValue38=vec4(floatBitsToUint((r0).wwww));r3.y=nativeValue38.y;
vec4 nativeValue39=uintBitsToFloat(floatBitsToUint((r0).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.w=nativeValue39.w;
vec4 nativeValue40=vec4(floatBitsToUint((r0).wwww));r3.z=nativeValue40.z;
vec4 nativeValue41=((r3).xxxx)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r2.w=nativeValue41.w;
vec4 nativeValue42=fma((r3).xxxx,uintBitsToFloat(uvec4(0x2eda2af5u,0x2ff96356u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0xbf72c6acu,0x00000000u,0x00000000u)));r4.xy=nativeValue42.xy;
vec4 nativeValue43=uintBitsToFloat(uvec4(greaterThanEqual((r3).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x4f1f7c9au,0x4f800000u,0x00000000u))))*0xffffffffu);r5.xyz=nativeValue43.xyz;
vec4 nativeValue44=uintBitsToFloat((floatBitsToUint((r5).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r5.xyz=nativeValue44.xyz;
vec4 nativeValue45=((r5).yyyz)+((r5).xxxy);r3.xw=nativeValue45.xw;
vec4 nativeValue46=((r3).xxxw)+(uintBitsToFloat(uvec4(0x358637bdu,0x00000000u,0x00000000u,0x358637bdu)));r3.xw=nativeValue46.xw;
vec4 nativeValue47=((r3).xxxw)*(uintBitsToFloat(uvec4(0x3f000000u,0x00000000u,0x00000000u,0x3f000000u)));r3.xw=nativeValue47.xw;
vec4 nativeValue48=fract((r3).xxxw);r3.xw=nativeValue48.xw;
vec4 nativeValue49=((r4).xxxy)*((r3).xxxw);r3.xw=nativeValue49.xw;
vec4 nativeValue50=((r3).xxxw)*(uintBitsToFloat(uvec4(0x40000000u,0x00000000u,0x00000000u,0x40000000u)));r3.xw=nativeValue50.xw;
vec4 nativeValue51=((r3).wwww)+((r3).xxxx);r3.x=nativeValue51.x;
vec4 nativeValue52=sourceSat(((r3).xxxx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu))));r3.x=nativeValue52.x;
vec4 nativeValue53=fma((r3).xxxx,uintBitsToFloat(uvec4(0x3f2b851eu,0x3f2b851eu,0x3f2b851eu,0x3f2b851eu)),uintBitsToFloat(uvec4(0x3ea8f5c3u,0x3ea8f5c3u,0x3ea8f5c3u,0x3ea8f5c3u)));r3.x=nativeValue53.x;
vec4 nativeValue54=sourceSat((uintBitsToFloat(uvec4(0x40800000u,0x40800000u,0x40800000u,0x40800000u)))*((C_cb0[6]).zzzz));r3.w=nativeValue54.w;
vec4 nativeValue55=((r3).wwww)*(uintBitsToFloat(uvec4(0x3de28912u,0x3de28912u,0x3de28912u,0x3de28912u)));r4.x=nativeValue55.x;
vec4 nativeValue56=fma((r3).wwww,uintBitsToFloat(uvec4(0xbf2ad2aau,0xbf2ad2aau,0xbf2ad2aau,0xbf2ad2aau)),uintBitsToFloat(uvec4(0x3fc740bcu,0x3fc740bcu,0x3fc740bcu,0x3fc740bcu)));r4.y=nativeValue56.y;
vec4 nativeValue57=((r3).wwww)*((r3).wwww);r3.w=nativeValue57.w;
vec4 nativeValue58=fma((r4).yyyy,(r3).wwww,(r4).xxxx);r3.w=nativeValue58.w;
vec4 nativeValue59=sourceMin((r3).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r3.w=nativeValue59.w;
vec4 nativeValue60=fma((r3).wwww,uintBitsToFloat(uvec4(0xc1100000u,0xc1100000u,0xc1100000u,0xc1100000u)),uintBitsToFloat(uvec4(0x41200000u,0x41200000u,0x41200000u,0x41200000u)));r3.w=nativeValue60.w;
vec4 nativeValue61=sourceSat((C_cb0[5]).xxxx);r4.x=nativeValue61.x;
vec4 nativeValue62=fma((r4).xxxx,uintBitsToFloat(uvec4(0xc12eeae5u,0xbe53a57fu,0x00000000u,0x3fdc35dfu)),uintBitsToFloat(uvec4(0x41041e9cu,0xbf0cd7cfu,0x00000000u,0x3d155715u)));r5.xyzw=nativeValue62.xyzw;
vec4 nativeValue63=((r4).xxxx)*((r4).xxxx);r4.y=nativeValue63.y;
vec4 nativeValue64=fma((r5).xxyx,(r4).yyyy,(r5).zzwz);r4.yz=nativeValue64.yz;
vec4 nativeValue65=uintBitsToFloat(uvec4(greaterThanEqual((r4).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x3ed72629u,0x3f800000u,0x00000000u))))*0xffffffffu);r5.xyz=nativeValue65.xyz;
vec4 nativeValue66=uintBitsToFloat((floatBitsToUint((r5).xyxz))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x3f800000u)))));r5.xyw=nativeValue66.xyw;
vec4 nativeValue67=((r5).ywwy)+((r5).xywx);r5.xyz=nativeValue67.xyz;
vec4 nativeValue68=((r5).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r5.xyz=nativeValue68.xyz;
vec4 nativeValue69=((r5).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r5.xyz=nativeValue69.xyz;
vec4 nativeValue70=fract((r5).xyzx);r5.xyz=nativeValue70.xyz;
vec4 nativeValue71=((r4).yzyy)*((r5).xyxx);r4.xy=nativeValue71.xy;
vec4 nativeValue72=((r4).xyxx)*(uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x00000000u,0x00000000u)));r4.xy=nativeValue72.xy;
vec4 nativeValue73=((r4).yyyy)+((r4).xxxx);r4.x=nativeValue73.x;
vec4 nativeValue74=fma((r5).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r4).xxxx);r4.x=nativeValue74.x;
vec4 nativeValue75=sourceSat(fma((r5).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r4).xxxx));r4.x=nativeValue75.x;
vec4 nativeValue76=fma((r4).xxxx,uintBitsToFloat(uvec4(0x42440000u,0x42440000u,0x42440000u,0x42440000u)),uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r4.x=nativeValue76.x;
vec4 nativeValue77=((r3).wwww)*((r4).xxxx);r3.w=nativeValue77.w;
vec4 nativeValue78=((r3).wwww)*((r3).xxxx);r3.x=nativeValue78.x;
vec4 nativeValue79=((r3).yzzy)*(uintBitsToFloat(uvec4(0x2f800000u,0x2d8d3e0cu,0x2f800000u,0x00000000u)));r4.xyz=nativeValue79.xyz;
vec4 nativeValue80=fma((r3).yyyy,uintBitsToFloat(uvec4(0x2e628284u,0x2e628284u,0x2e628284u,0x2e628284u)),uintBitsToFloat(uvec4(0x3f475f5fu,0x3f475f5fu,0x3f475f5fu,0x3f475f5fu)));r3.y=nativeValue80.y;
vec4 nativeValue81=((r4).xxxx)*((r4).xxxx);r3.w=nativeValue81.w;
vec4 nativeValue82=((r3).wwww)*((r3).yyyy);r3.y=nativeValue82.y;
vec4 nativeValue83=((r3).yyyy)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r3.y=nativeValue83.y;
vec4 nativeValue84=fma((r3).zzzz,uintBitsToFloat(uvec4(0x2f7df666u,0x2f7df666u,0x2f7df666u,0x2f7df666u)),uintBitsToFloat(uvec4(0xbd79e27au,0xbd79e27au,0xbd79e27au,0xbd79e27au)));r3.z=nativeValue84.z;
vec4 nativeValue85=((r4).zzzz)*((r4).zzzz);r3.w=nativeValue85.w;
vec4 nativeValue86=fma((r3).zzzz,(r3).wwww,(r4).yyyy);r3.z=nativeValue86.z;
vec4 nativeValue87=sourceMax((r3).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r3.z=nativeValue87.z;
vec4 nativeValue88=fma((r3).zzzz,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)),uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r3.z=nativeValue88.z;
vec4 nativeValue89=sourceSat((C_cb0[6]).zzzz);r3.w=nativeValue89.w;
vec4 nativeValue90=fma((r3).wwww,uintBitsToFloat(uvec4(0xc0000000u,0xc0000000u,0xc0000000u,0xc0000000u)),uintBitsToFloat(uvec4(0x40400000u,0x40400000u,0x40400000u,0x40400000u)));r4.y=nativeValue90.y;
vec4 nativeValue91=((r3).wwww)*((r3).wwww);r3.w=nativeValue91.w;
vec4 nativeValue92=((r3).wwww)*((r4).yyyy);r3.w=nativeValue92.w;
vec4 nativeValue93=sourceMin((r3).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r3.w=nativeValue93.w;
vec4 nativeValue94=fma((r3).wwww,uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0xbf000000u,0xbf000000u)),uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r3.w=nativeValue94.w;
vec4 nativeValue95=((r3).wwww)*((r3).zzzz);r3.z=nativeValue95.z;
vec4 nativeValue96=((r3).zzzz)*(uintBitsToFloat(uvec4(0x3f4ccccdu,0x3f4ccccdu,0x3f4ccccdu,0x3f4ccccdu)));r1.w=nativeValue96.w;
vec4 nativeValue97=uintBitsToFloat(floatBitsToUint((r0).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.w=nativeValue97.w;
vec4 nativeValue98=vec4(floatBitsToUint((r0).wwww));r3.z=nativeValue98.z;
vec4 nativeValue99=fma((r3).zzzz,uintBitsToFloat(uvec4(0x30000000u,0x30000000u,0x30000000u,0x30000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r5.x=nativeValue99.x;
vec4 nativeValue100=uintBitsToFloat(floatBitsToUint((r0).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.w=nativeValue100.w;
vec4 nativeValue101=vec4(floatBitsToUint((r0).wwww));r3.z=nativeValue101.z;
vec4 nativeValue102=fma((r3).zzzz,uintBitsToFloat(uvec4(0x30000000u,0x30000000u,0x30000000u,0x30000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r5.y=nativeValue102.y;
vec4 nativeValue103=uintBitsToFloat(floatBitsToUint((r0).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.w=nativeValue103.w;
vec4 nativeValue104=vec4(floatBitsToUint((r0).wwww));r0.w=nativeValue104.w;
vec4 nativeValue105=fma((r0).wwww,uintBitsToFloat(uvec4(0x30000000u,0x30000000u,0x30000000u,0x30000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r5.z=nativeValue105.z;
vec4 nativeValue106=vec4(dot(((r5).xyzx).xyz,((r5).xyzx).xyz));r0.w=nativeValue106.w;
vec4 nativeValue107=inversesqrt((r0).wwww);r0.w=nativeValue107.w;
vec4 nativeValue108=((r0).wwww)*((r5).xyzx);r5.xyz=nativeValue108.xyz;
vec4 nativeValue109=sourceMax((r3).yyyy,uintBitsToFloat(uvec4(0x3a83126fu,0x3a83126fu,0x3a83126fu,0x3a83126fu)));r0.w=nativeValue109.w;
vec4 nativeValue110=((r0).wwww)*((r5).xxyz);r3.yzw=nativeValue110.yzw;
vec4 nativeValue111=vec4(dot(((r3).yzwy).xyz,((r3).yzwy).xyz));r0.w=nativeValue111.w;
vec4 nativeValue112=inversesqrt((r0).wwww);r0.w=nativeValue112.w;
vec4 nativeValue113=((r0).wwww)*((r3).yzwy);r5.xyz=nativeValue113.xyz;
vec4 nativeValue114=((r3).xxxx)*((r5).xyzx);r5.xyz=nativeValue114.xyz;
vec4 nativeValue115=((C_cb9[int(floatBitsToInt(r0).z)+0]).zxyz)*((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy);r6.xyz=nativeValue115.xyz;
vec4 nativeValue116=fma((C_cb9[int(floatBitsToInt(r0).z)+0]).yzxy,(C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz,-((r6).xyzx));r6.xyz=nativeValue116.xyz;
vec4 nativeValue117=vec4(dot(((C_cb9[int(floatBitsToInt(r0).z)+0]).xyzx).xyz,((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx).xyz));r0.w=nativeValue117.w;
vec4 nativeValue118=-((r0).wwww);r6.w=nativeValue118.w;
vec4 nativeValue119=(C_cb9[int(floatBitsToInt(r0).z)+0]).xyzx;r7.xyz=nativeValue119.xyz;
vec4 nativeValue120=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r7.w=nativeValue120.w;
vec4 nativeValue121=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r7).xyzw,(r6).xyzw);r6.xyzw=nativeValue121.xyzw;
vec4 nativeValue122=((r6).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz));r7.xyz=nativeValue122.xyz;
vec4 nativeValue123=fma(-((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy),(r6).zxyz,-((r7).xyzx));r7.xyz=nativeValue123.xyz;
vec4 nativeValue124=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r6).xyzx,(r7).xyzx);r6.xyz=nativeValue124.xyz;
vec4 nativeValue125=fma((r6).wwww,-((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx),(r6).xyzx);r6.xyz=nativeValue125.xyz;
vec4 nativeValue126=((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz));r7.xyz=nativeValue126.xyz;
vec4 nativeValue127=fma(-((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy),(C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz,-((r7).xyzx));r7.xyz=nativeValue127.xyz;
vec4 nativeValue128=vec4(dot((-((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx)).xyz,((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx).xyz));r0.w=nativeValue128.w;
vec4 nativeValue129=-((r0).wwww);r8.w=nativeValue129.w;
vec4 nativeValue130=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx,(r7).xyzx);r8.xyz=nativeValue130.xyz;
vec4 nativeValue131=(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x3f800000u)))*((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzw);r7.xyzw=nativeValue131.xyzw;
vec4 nativeValue132=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r7).xyzw,(r8).xyzw);r7.xyzw=nativeValue132.xyzw;
vec4 nativeValue133=((C_cb9[int(floatBitsToInt(r0).y)+0]).zxyz)*((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy);r8.xyz=nativeValue133.xyz;
vec4 nativeValue134=fma((C_cb9[int(floatBitsToInt(r0).y)+0]).yzxy,(C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz,-((r8).xyzx));r8.xyz=nativeValue134.xyz;
vec4 nativeValue135=vec4(dot(((C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx).xyz,((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx).xyz));r0.w=nativeValue135.w;
vec4 nativeValue136=-((r0).wwww);r8.w=nativeValue136.w;
vec4 nativeValue137=(C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx;r9.xyz=nativeValue137.xyz;
vec4 nativeValue138=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r9.w=nativeValue138.w;
vec4 nativeValue139=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r9).xyzw,(r8).xyzw);r8.xyzw=nativeValue139.xyzw;
vec4 nativeValue140=((r8).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz));r9.xyz=nativeValue140.xyz;
vec4 nativeValue141=fma(-((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy),(r8).zxyz,-((r9).xyzx));r9.xyz=nativeValue141.xyz;
vec4 nativeValue142=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r8).xyzx,(r9).xyzx);r8.xyz=nativeValue142.xyz;
vec4 nativeValue143=fma((r8).wwww,-((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx),(r8).xyzx);r8.xyz=nativeValue143.xyz;
vec4 nativeValue144=(-((r6).xyzx))+((r8).xyzx);r6.xyz=nativeValue144.xyz;
vec4 nativeValue145=((r3).wyzw)*(-((r7).yzxy));r8.xyz=nativeValue145.xyz;
vec4 nativeValue146=fma((r3).zwyz,-((r7).zxyz),-((r8).xyzx));r8.xyz=nativeValue146.xyz;
vec4 nativeValue147=vec4(dot(((r3).yzwy).xyz,(-((r7).xyzx)).xyz));r0.y=nativeValue147.y;
vec4 nativeValue148=-((r0).yyyy);r8.w=nativeValue148.w;
vec4 nativeValue149=((r3).yzwy)*((r7).wwww);r3.xyz=nativeValue149.xyz;
vec4 nativeValue150=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r3.w=nativeValue150.w;
vec4 nativeValue151=((r3).xyzw)+((r8).xyzw);r3.xyzw=nativeValue151.xyzw;
vec4 nativeValue152=((r3).yzxy)*((r7).zxyz);r8.xyz=nativeValue152.xyz;
vec4 nativeValue153=fma((r7).yzxy,(r3).zxyz,-((r8).xyzx));r8.xyz=nativeValue153.xyz;
vec4 nativeValue154=fma((r7).wwww,(r3).xyzx,(r8).xyzx);r3.xyz=nativeValue154.xyz;
vec4 nativeValue155=fma((r3).wwww,(r7).xyzx,(r3).xyzx);r3.xyz=nativeValue155.xyz;
vec4 nativeValue156=((r6).xyzx)+((r3).xyzx);r3.xyz=nativeValue156.xyz;
vec4 nativeValue157=((r5).zxyz)*(-((r7).yzxy));r6.xyz=nativeValue157.xyz;
vec4 nativeValue158=fma((r5).yzxy,-((r7).zxyz),-((r6).xyzx));r6.xyz=nativeValue158.xyz;
vec4 nativeValue159=vec4(dot(((r5).xyzx).xyz,(-((r7).xyzx)).xyz));r0.y=nativeValue159.y;
vec4 nativeValue160=-((r0).yyyy);r6.w=nativeValue160.w;
vec4 nativeValue161=((r5).xyzx)*((r7).wwww);r5.xyz=nativeValue161.xyz;
vec4 nativeValue162=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r5.w=nativeValue162.w;
vec4 nativeValue163=((r5).xyzw)+((r6).xyzw);r5.xyzw=nativeValue163.xyzw;
vec4 nativeValue164=((r5).yzxy)*((r7).zxyz);r6.xyz=nativeValue164.xyz;
vec4 nativeValue165=fma((r7).yzxy,(r5).zxyz,-((r6).xyzx));r6.xyz=nativeValue165.xyz;
vec4 nativeValue166=fma((r7).wwww,(r5).xyzx,(r6).xyzx);r5.xyz=nativeValue166.xyz;
vec4 nativeValue167=fma((r5).wwww,(r7).xyzx,(r5).xyzx);r5.xyz=nativeValue167.xyz;
vec4 nativeValue168=((r3).zxyz)*(-((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy));r6.xyz=nativeValue168.xyz;
vec4 nativeValue169=fma((r3).yzxy,-((C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz),-((r6).xyzx));r6.xyz=nativeValue169.xyz;
vec4 nativeValue170=vec4(dot(((r3).xyzx).xyz,(-((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx)).xyz));r0.y=nativeValue170.y;
vec4 nativeValue171=-((r0).yyyy);r6.w=nativeValue171.w;
vec4 nativeValue172=((r3).xyzx)*((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww);r7.xyz=nativeValue172.xyz;
vec4 nativeValue173=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r7.w=nativeValue173.w;
vec4 nativeValue174=((r6).xyzw)+((r7).xyzw);r6.xyzw=nativeValue174.xyzw;
vec4 nativeValue175=((r6).yzxy)*((C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz);r7.xyz=nativeValue175.xyz;
vec4 nativeValue176=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy,(r6).zxyz,-((r7).xyzx));r7.xyz=nativeValue176.xyz;
vec4 nativeValue177=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r6).xyzx,(r7).xyzx);r6.xyz=nativeValue177.xyz;
vec4 nativeValue178=fma((r6).wwww,(C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx,(r6).xyzx);r6.xyz=nativeValue178.xyz;
vec4 nativeValue179=((r6).xxyz)+((C_cb9[int(floatBitsToInt(r0).z)+0]).xxyz);r0.yzw=nativeValue179.yzw;
vec4 nativeValue180=((r0).yyzw)+(-((C_cb12[7]).xxyz));r0.yzw=nativeValue180.yzw;
vec4 nativeValue181=vec4(dot(((r0).yzwy).xyz,((r0).yzwy).xyz));r0.y=nativeValue181.y;
vec4 nativeValue182=sqrt((r0).yyyy);r5.w=nativeValue182.w;
vec4 nativeValue183=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000005u,0x00000005u,0x00000005u,0x00000005u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).xxxx));r0.x=nativeValue183.x;
uint nativeUavAddress184=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress184<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress184]=(r5).xyzw;
vec4 nativeValue185=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r5.xyzw=nativeValue185.xyzw;
vec4 nativeValue186=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r3.w=nativeValue186.w;
uint nativeUavAddress187=(floatBitsToUint((r5).xxxx)).x;
if(nativeUavAddress187<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress187]=(r3).xyzw;
vec4 nativeValue188=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.xy=nativeValue188.xy;
uint nativeUavAddress189=(floatBitsToUint((r5).yyyy)).x;
if(nativeUavAddress189<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress189]=(r1).xyzw;
uint nativeUavAddress190=(floatBitsToUint((r5).zzzz)).x;
if(nativeUavAddress190<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress190]=(r2).xyzw;
vec4 nativeValue191=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r4.w=nativeValue191.w;
uint nativeUavAddress192=(floatBitsToUint((r5).wwww)).x;
if(nativeUavAddress192<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress192]=(r4).xzww;
}
return;
}

void main(){d2SourceCompute();}
