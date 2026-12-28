#version 430
layout(local_size_x=64,local_size_y=1,local_size_z=1)in;
uniform vec4 C_cb0[92];
uniform vec4 C_cb9[64];
uniform vec4 C_cb10[3];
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
vec4 nativeValue4=(uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)))+((C_cb10[2]).xxxx);r0.y=nativeValue4.y;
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
vec4 nativeValue28=uintBitsToFloat(floatBitsToUint((r0).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.w=nativeValue28.w;
vec4 nativeValue29=vec4(floatBitsToUint((r0).wwww));r2.y=nativeValue29.y;
vec4 nativeValue30=uintBitsToFloat(floatBitsToUint((r0).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.w=nativeValue30.w;
vec4 nativeValue31=vec4(floatBitsToUint((r0).wwww));r2.z=nativeValue31.z;
vec4 nativeValue32=((r2).xyzx)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x00000000u)));r3.xyz=nativeValue32.xyz;
vec4 nativeValue33=uintBitsToFloat(floatBitsToUint((r0).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.w=nativeValue33.w;
vec4 nativeValue34=vec4(floatBitsToUint((r0).wwww));r2.z=nativeValue34.z;
vec4 nativeValue35=((r2).zzzz)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r3.w=nativeValue35.w;
vec4 nativeValue36=uintBitsToFloat(floatBitsToUint((r0).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.w=nativeValue36.w;
vec4 nativeValue37=vec4(floatBitsToUint((r0).wwww));r2.z=nativeValue37.z;
vec4 nativeValue38=((r2).zzzz)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r4.x=nativeValue38.x;
vec4 nativeValue39=uintBitsToFloat(floatBitsToUint((r0).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.w=nativeValue39.w;
vec4 nativeValue40=vec4(floatBitsToUint((r0).wwww));r2.z=nativeValue40.z;
vec4 nativeValue41=((r2).zzzz)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r4.y=nativeValue41.y;
vec4 nativeValue42=uintBitsToFloat(floatBitsToUint((r0).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.w=nativeValue42.w;
vec4 nativeValue43=vec4(floatBitsToUint((r0).wwww));r2.z=nativeValue43.z;
vec4 nativeValue44=((r2).zzzz)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r4.z=nativeValue44.z;
vec4 nativeValue45=uintBitsToFloat(floatBitsToUint((r0).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.w=nativeValue45.w;
vec4 nativeValue46=vec4(floatBitsToUint((r0).wwww));r2.z=nativeValue46.z;
vec4 nativeValue47=((r2).zzzz)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r4.w=nativeValue47.w;
vec4 nativeValue48=uintBitsToFloat(floatBitsToUint((r0).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.w=nativeValue48.w;
vec4 nativeValue49=vec4(floatBitsToUint((r0).wwww));r2.z=nativeValue49.z;
vec4 nativeValue50=uintBitsToFloat(floatBitsToUint((r0).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.w=nativeValue50.w;
vec4 nativeValue51=vec4(floatBitsToUint((r0).wwww));r2.w=nativeValue51.w;
vec4 nativeValue52=uintBitsToFloat(floatBitsToUint((r0).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.w=nativeValue52.w;
vec4 nativeValue53=vec4(floatBitsToUint((r0).wwww));r5.x=nativeValue53.x;
vec4 nativeValue54=((r5).xxxx)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r5.z=nativeValue54.z;
vec4 nativeValue55=((r2).zzzz)*(uintBitsToFloat(uvec4(0x2f800000u,0x303a0be9u,0x00000000u,0x00000000u)));r6.xy=nativeValue55.xy;
vec4 nativeValue56=fma((r2).zzzz,uintBitsToFloat(uvec4(0x2f84362au,0x2f84362au,0x2f84362au,0x2f84362au)),uintBitsToFloat(uvec4(0xc03c26fau,0xc03c26fau,0xc03c26fau,0xc03c26fau)));r2.z=nativeValue56.z;
vec4 nativeValue57=((r6).xxxx)*((r6).xxxx);r6.z=nativeValue57.z;
vec4 nativeValue58=sourceSat(fma((r2).zzzz,(r6).zzzz,(r6).yyyy));r2.z=nativeValue58.z;
vec4 nativeValue59=fma((r2).zzzz,uintBitsToFloat(uvec4(0x3e75c28fu,0x3e75c28fu,0x3e75c28fu,0x3e75c28fu)),uintBitsToFloat(uvec4(0x3c23d70au,0x3c23d70au,0x3c23d70au,0x3c23d70au)));r2.z=nativeValue59.z;
vec4 nativeValue60=fma((r2).xxxx,uintBitsToFloat(uvec4(0x2e75c28fu,0x2e75c28fu,0x2e75c28fu,0x2e75c28fu)),uintBitsToFloat(uvec4(0x3c23d70au,0x3c23d70au,0x3c23d70au,0x3c23d70au)));r2.x=nativeValue60.x;
vec4 nativeValue61=((r2).wwww)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r5.y=nativeValue61.y;
vec4 nativeValue62=fma((r2).wwww,uintBitsToFloat(uvec4(0x00000000u,0x2e7ef49du,0x308b0df8u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0xc0561befu,0x00000000u)));r6.yz=nativeValue62.yz;
vec4 nativeValue63=uintBitsToFloat(uvec4(greaterThanEqual((r2).wwww,uintBitsToFloat(uvec4(0x00000000u,0x4f511117u,0x4f800000u,0x00000000u))))*0xffffffffu);r7.xyz=nativeValue63.xyz;
vec4 nativeValue64=uintBitsToFloat((floatBitsToUint((r7).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r7.xyz=nativeValue64.xyz;
vec4 nativeValue65=((r7).yzyy)+((r7).xyxx);r7.xy=nativeValue65.xy;
vec4 nativeValue66=((r7).xyxx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x00000000u,0x00000000u)));r7.xy=nativeValue66.xy;
vec4 nativeValue67=((r7).xyxx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x00000000u,0x00000000u)));r7.xy=nativeValue67.xy;
vec4 nativeValue68=fract((r7).xyxx);r7.xy=nativeValue68.xy;
vec4 nativeValue69=((r6).yyzy)*((r7).xxyx);r6.yz=nativeValue69.yz;
vec4 nativeValue70=((r6).yyzy)*(uintBitsToFloat(uvec4(0x00000000u,0x40000000u,0x40000000u,0x00000000u)));r6.yz=nativeValue70.yz;
vec4 nativeValue71=((r6).zzzz)+((r6).yyyy);r2.w=nativeValue71.w;
vec4 nativeValue72=sourceSat(((r2).wwww)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu))));r2.w=nativeValue72.w;
vec4 nativeValue73=fma((r2).wwww,uintBitsToFloat(uvec4(0x40200000u,0x40200000u,0x40200000u,0x40200000u)),uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r1.w=nativeValue73.w;
vec4 nativeValue74=fma((r2).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x2ea50657u,0x3048420fu,0x2f129931u)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0xbf90e6c9u,0x3edacd9fu)));r6.yzw=nativeValue74.yzw;
vec4 nativeValue75=uintBitsToFloat(uvec4(greaterThanEqual((r2).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x4ece81aau,0x4f1c28f6u,0x4f800000u))))*0xffffffffu);r7.xyzw=nativeValue75.xyzw;
vec4 nativeValue76=uintBitsToFloat((floatBitsToUint((r7).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r7.xyzw=nativeValue76.xyzw;
vec4 nativeValue77=((r7).yzwy)+((r7).xyzx);r7.xyz=nativeValue77.xyz;
vec4 nativeValue78=((r7).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r7.xyz=nativeValue78.xyz;
vec4 nativeValue79=((r7).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r7.xyz=nativeValue79.xyz;
vec4 nativeValue80=fract((r7).xyzx);r7.xyz=nativeValue80.xyz;
vec4 nativeValue81=((r6).yyzw)*((r7).xxyz);r6.yzw=nativeValue81.yzw;
vec4 nativeValue82=((r6).yyyz)+((r6).yyyz);r2.yw=nativeValue82.yw;
vec4 nativeValue83=((r2).wwww)+((r2).yyyy);r2.y=nativeValue83.y;
vec4 nativeValue84=sourceSat(fma((r6).wwww,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r2).yyyy));r2.y=nativeValue84.y;
vec4 nativeValue85=fma((r2).yyyy,uintBitsToFloat(uvec4(0x40c00000u,0x40c00000u,0x40c00000u,0x40c00000u)),uintBitsToFloat(uvec4(0xc0400000u,0xc0400000u,0xc0400000u,0xc0400000u)));r1.x=nativeValue85.x;
vec4 nativeValue86=uintBitsToFloat(floatBitsToUint((r0).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.w=nativeValue86.w;
vec4 nativeValue87=vec4(floatBitsToUint((r0).wwww));r2.y=nativeValue87.y;
vec4 nativeValue88=((r2).yyyy)*(uintBitsToFloat(uvec4(0x30c90fdbu,0x30c90fdbu,0x30c90fdbu,0x30c90fdbu)));r2.y=nativeValue88.y;
vec4 nativeAngle89=(r2).yyyy;
vec4 nativeValue89=sin(nativeAngle89);r7.x=nativeValue89.x;
vec4 nativeValue90=cos(nativeAngle89);r8.x=nativeValue90.x;
vec4 nativeValue91=((r2).xxxx)*((r7).xxxx);r7.y=nativeValue91.y;
vec4 nativeValue92=((r2).xxxx)*((r8).xxxx);r7.z=nativeValue92.z;
vec4 nativeValue93=uintBitsToFloat(floatBitsToUint((r0).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.w=nativeValue93.w;
vec4 nativeValue94=vec4(floatBitsToUint((r0).wwww));r2.x=nativeValue94.x;
vec4 nativeValue95=((r2).xxxx)*(uintBitsToFloat(uvec4(0x30c90fdbu,0x30c90fdbu,0x30c90fdbu,0x30c90fdbu)));r2.x=nativeValue95.x;
vec4 nativeValue96=uintBitsToFloat(floatBitsToUint((r0).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.w=nativeValue96.w;
vec4 nativeValue97=vec4(floatBitsToUint((r0).wwww));r0.w=nativeValue97.w;
vec4 nativeValue98=((r0).wwww)*(uintBitsToFloat(uvec4(0x30490fdcu,0x30490fdcu,0x30490fdcu,0x30490fdcu)));r0.w=nativeValue98.w;
vec4 nativeAngle99=(r0).wwww;
vec4 nativeValue99=sin(nativeAngle99);r8.x=nativeValue99.x;
vec4 nativeValue100=cos(nativeAngle99);r9.x=nativeValue100.x;
vec4 nativeAngle101=(r2).xxxx;
vec4 nativeValue101=sin(nativeAngle101);r2.x=nativeValue101.x;
vec4 nativeValue102=cos(nativeAngle101);r10.x=nativeValue102.x;
vec4 nativeValue103=((r8).xxxx)*((r2).xxxx);r9.y=nativeValue103.y;
vec4 nativeValue104=((r8).xxxx)*((r10).xxxx);r9.z=nativeValue104.z;
vec4 nativeValue105=((r2).zzzz)*((r9).xyzx);r2.xyz=nativeValue105.xyz;
vec4 nativeValue106=((C_cb9[int(floatBitsToInt(r0).z)+0]).zzxy)*((C_cb9[int(floatBitsToInt(r0).z)+32]).yyzx);r6.yzw=nativeValue106.yzw;
vec4 nativeValue107=fma((C_cb9[int(floatBitsToInt(r0).z)+0]).yzxy,(C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz,-((r6).yzwy));r8.xyz=nativeValue107.xyz;
vec4 nativeValue108=vec4(dot(((C_cb9[int(floatBitsToInt(r0).z)+0]).xyzx).xyz,((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx).xyz));r0.w=nativeValue108.w;
vec4 nativeValue109=-((r0).wwww);r8.w=nativeValue109.w;
vec4 nativeValue110=(C_cb9[int(floatBitsToInt(r0).z)+0]).xyzx;r9.xyz=nativeValue110.xyz;
vec4 nativeValue111=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r9.w=nativeValue111.w;
vec4 nativeValue112=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r9).xyzw,(r8).xyzw);r8.xyzw=nativeValue112.xyzw;
vec4 nativeValue113=((r8).yyzx)*(-((C_cb9[int(floatBitsToInt(r0).z)+32]).zzxy));r6.yzw=nativeValue113.yzw;
vec4 nativeValue114=fma(-((C_cb9[int(floatBitsToInt(r0).z)+32]).yyzx),(r8).zzxy,-((r6).yyzw));r6.yzw=nativeValue114.yzw;
vec4 nativeValue115=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r8).xxyz,(r6).yyzw);r6.yzw=nativeValue115.yzw;
vec4 nativeValue116=fma((r8).wwww,-((C_cb9[int(floatBitsToInt(r0).z)+32]).xxyz),(r6).yyzw);r6.yzw=nativeValue116.yzw;
vec4 nativeValue117=((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz));r8.xyz=nativeValue117.xyz;
vec4 nativeValue118=fma(-((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy),(C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz,-((r8).xyzx));r8.xyz=nativeValue118.xyz;
vec4 nativeValue119=vec4(dot((-((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx)).xyz,((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx).xyz));r0.w=nativeValue119.w;
vec4 nativeValue120=-((r0).wwww);r9.w=nativeValue120.w;
vec4 nativeValue121=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx,(r8).xyzx);r9.xyz=nativeValue121.xyz;
vec4 nativeValue122=(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x3f800000u)))*((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzw);r8.xyzw=nativeValue122.xyzw;
vec4 nativeValue123=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r8).xyzw,(r9).xyzw);r8.xyzw=nativeValue123.xyzw;
vec4 nativeValue124=((C_cb9[int(floatBitsToInt(r0).y)+0]).zxyz)*((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy);r9.xyz=nativeValue124.xyz;
vec4 nativeValue125=fma((C_cb9[int(floatBitsToInt(r0).y)+0]).yzxy,(C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz,-((r9).xyzx));r9.xyz=nativeValue125.xyz;
vec4 nativeValue126=vec4(dot(((C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx).xyz,((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx).xyz));r0.w=nativeValue126.w;
vec4 nativeValue127=-((r0).wwww);r9.w=nativeValue127.w;
vec4 nativeValue128=(C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx;r10.xyz=nativeValue128.xyz;
vec4 nativeValue129=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r10.w=nativeValue129.w;
vec4 nativeValue130=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r10).xyzw,(r9).xyzw);r9.xyzw=nativeValue130.xyzw;
vec4 nativeValue131=((r9).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz));r10.xyz=nativeValue131.xyz;
vec4 nativeValue132=fma(-((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy),(r9).zxyz,-((r10).xyzx));r10.xyz=nativeValue132.xyz;
vec4 nativeValue133=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r9).xyzx,(r10).xyzx);r9.xyz=nativeValue133.xyz;
vec4 nativeValue134=fma((r9).wwww,-((C_cb9[int(floatBitsToInt(r0).z)+32]).xxyz),(r9).xxyz);r0.yzw=nativeValue134.yzw;
vec4 nativeValue135=((r0).yyzw)+(-((r6).yyzw));r0.yzw=nativeValue135.yzw;
vec4 nativeValue136=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r7.xw=nativeValue136.xw;
vec4 nativeValue137=((r7).zzwy)*(-((r8).yyzx));r6.yzw=nativeValue137.yzw;
vec4 nativeValue138=fma((r7).yzwy,-((r8).zxyz),-((r6).yzwy));r9.xyz=nativeValue138.xyz;
vec4 nativeValue139=vec4(dot(((r7).yzyy).xy,(-((r8).yzyy)).xy));r2.w=nativeValue139.w;
vec4 nativeValue140=-((r2).wwww);r9.w=nativeValue140.w;
vec4 nativeValue141=fma((r8).wwww,(r7).xyzw,(r9).xyzw);r7.xyzw=nativeValue141.xyzw;
vec4 nativeValue142=((r7).yyzx)*((r8).zzxy);r6.yzw=nativeValue142.yzw;
vec4 nativeValue143=fma((r8).yyzx,(r7).zzxy,-((r6).yyzw));r6.yzw=nativeValue143.yzw;
vec4 nativeValue144=fma((r8).wwww,(r7).xxyz,(r6).yyzw);r6.yzw=nativeValue144.yzw;
vec4 nativeValue145=fma((r7).wwww,(r8).xxyz,(r6).yyzw);r6.yzw=nativeValue145.yzw;
vec4 nativeValue146=((r0).yzwy)+((r6).yzwy);r7.xyz=nativeValue146.xyz;
vec4 nativeValue147=((r2).zzxy)*(-((r8).yyzx));r0.yzw=nativeValue147.yzw;
vec4 nativeValue148=fma((r2).yzxy,-((r8).zxyz),-((r0).yzwy));r9.xyz=nativeValue148.xyz;
vec4 nativeValue149=vec4(dot(((r2).xyzx).xyz,(-((r8).xyzx)).xyz));r0.y=nativeValue149.y;
vec4 nativeValue150=-((r0).yyyy);r9.w=nativeValue150.w;
vec4 nativeValue151=((r2).xyzx)*((r8).wwww);r2.xyz=nativeValue151.xyz;
vec4 nativeValue152=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.w=nativeValue152.w;
vec4 nativeValue153=((r2).xyzw)+((r9).xyzw);r2.xyzw=nativeValue153.xyzw;
vec4 nativeValue154=((r2).yyzx)*((r8).zzxy);r0.yzw=nativeValue154.yzw;
vec4 nativeValue155=fma((r8).yyzx,(r2).zzxy,-((r0).yyzw));r0.yzw=nativeValue155.yzw;
vec4 nativeValue156=fma((r8).wwww,(r2).xxyz,(r0).yyzw);r0.yzw=nativeValue156.yzw;
vec4 nativeValue157=fma((r2).wwww,(r8).xyzx,(r0).yzwy);r2.xyz=nativeValue157.xyz;
vec4 nativeValue158=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000006u,0x00000006u,0x00000006u,0x00000006u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).xxxx));r0.x=nativeValue158.x;
vec4 nativeValue159=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.w=nativeValue159.w;
uint nativeUavAddress160=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress160<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress160]=(r2).xyzw;
vec4 nativeValue161=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r2.xyzw=nativeValue161.xyzw;
vec4 nativeValue162=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r7.w=nativeValue162.w;
uint nativeUavAddress163=(floatBitsToUint((r2).xxxx)).x;
if(nativeUavAddress163<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress163]=(r7).xyzw;
vec4 nativeValue164=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.y=nativeValue164.y;
uint nativeUavAddress165=(floatBitsToUint((r2).yyyy)).x;
if(nativeUavAddress165<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress165]=(r1).xyzw;
uint nativeUavAddress166=(floatBitsToUint((r2).zzzz)).x;
if(nativeUavAddress166<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress166]=(r3).xyzw;
uint nativeUavAddress167=(floatBitsToUint((r2).wwww)).x;
if(nativeUavAddress167<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress167]=(r4).xyzw;
vec4 nativeValue168=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000005u,0x00000005u,0x00000005u,0x00000005u)))));r0.y=nativeValue168.y;
vec4 nativeValue169=(r6).xxxx;r5.x=nativeValue169.x;
vec4 nativeValue170=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r5.w=nativeValue170.w;
uint nativeUavAddress171=(floatBitsToUint((r0).yyyy)).x;
if(nativeUavAddress171<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress171]=(r5).xyzw;
}
return;
}

void main(){d2SourceCompute();}
