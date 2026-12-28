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
vec4 nativeValue31=uintBitsToFloat(floatBitsToUint((r0).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.w=nativeValue31.w;
vec4 nativeValue32=vec4(floatBitsToUint((r0).wwww));r3.y=nativeValue32.y;
vec4 nativeValue33=((r3).xxyx)*(uintBitsToFloat(uvec4(0x00000000u,0x2f800000u,0x2f800000u,0x00000000u)));r2.yz=nativeValue33.yz;
vec4 nativeValue34=uintBitsToFloat(floatBitsToUint((r0).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.w=nativeValue34.w;
vec4 nativeValue35=vec4(floatBitsToUint((r0).wwww));r3.y=nativeValue35.y;
vec4 nativeValue36=((r3).yyyy)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r2.w=nativeValue36.w;
vec4 nativeValue37=uintBitsToFloat(floatBitsToUint((r0).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.w=nativeValue37.w;
vec4 nativeValue38=vec4(floatBitsToUint((r0).wwww));r3.y=nativeValue38.y;
vec4 nativeValue39=((r3).yyyy)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r4.x=nativeValue39.x;
vec4 nativeValue40=uintBitsToFloat(floatBitsToUint((r0).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.w=nativeValue40.w;
vec4 nativeValue41=vec4(floatBitsToUint((r0).wwww));r3.y=nativeValue41.y;
vec4 nativeValue42=((r3).yyyy)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r4.y=nativeValue42.y;
vec4 nativeValue43=uintBitsToFloat(floatBitsToUint((r0).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.w=nativeValue43.w;
vec4 nativeValue44=vec4(floatBitsToUint((r0).wwww));r3.y=nativeValue44.y;
vec4 nativeValue45=((r3).yyyy)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r4.z=nativeValue45.z;
vec4 nativeValue46=uintBitsToFloat(floatBitsToUint((r0).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.w=nativeValue46.w;
vec4 nativeValue47=vec4(floatBitsToUint((r0).wwww));r3.y=nativeValue47.y;
vec4 nativeValue48=((r3).yyyy)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r4.w=nativeValue48.w;
vec4 nativeValue49=uintBitsToFloat(floatBitsToUint((r0).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.w=nativeValue49.w;
vec4 nativeValue50=vec4(floatBitsToUint((r0).wwww));r3.y=nativeValue50.y;
vec4 nativeValue51=uintBitsToFloat(floatBitsToUint((r0).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.w=nativeValue51.w;
vec4 nativeValue52=vec4(floatBitsToUint((r0).wwww));r3.z=nativeValue52.z;
vec4 nativeValue53=((r3).yzyy)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x00000000u,0x00000000u)));r5.xy=nativeValue53.xy;
vec4 nativeValue54=fma((r3).yyyy,uintBitsToFloat(uvec4(0x2e750f41u,0x3013332fu,0x30bb13b4u,0x2f800000u)),uintBitsToFloat(uvec4(0x00000000u,0xbfcdbd16u,0xc09b13b4u,0x3f800000u)));r6.xyzw=nativeValue54.xyzw;
vec4 nativeValue55=uintBitsToFloat(uvec4(greaterThanEqual((r3).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x4f47ae14u,0x4f69d031u,0x4f800000u))))*0xffffffffu);r7.xyzw=nativeValue55.xyzw;
vec4 nativeValue56=uintBitsToFloat((floatBitsToUint((r7).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r7.xyzw=nativeValue56.xyzw;
vec4 nativeValue57=((r7).yyzw)+((r7).xxyz);r3.yzw=nativeValue57.yzw;
vec4 nativeValue58=((r3).yyzw)+(uintBitsToFloat(uvec4(0x00000000u,0x358637bdu,0x358637bdu,0x358637bdu)));r3.yzw=nativeValue58.yzw;
vec4 nativeValue59=((r3).yyzw)*(uintBitsToFloat(uvec4(0x00000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r3.yzw=nativeValue59.yzw;
vec4 nativeValue60=fract((r3).yyzw);r3.yzw=nativeValue60.yzw;
vec4 nativeValue61=((r6).xxyz)*((r3).yyzw);r3.yzw=nativeValue61.yzw;
vec4 nativeValue62=((r3).yyzy)+((r3).yyzy);r3.yz=nativeValue62.yz;
vec4 nativeValue63=((r3).zzzz)+((r3).yyyy);r3.y=nativeValue63.y;
vec4 nativeValue64=sourceSat(fma((r3).wwww,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r3).yyyy));r3.y=nativeValue64.y;
vec4 nativeValue65=fma((r3).yyyy,uintBitsToFloat(uvec4(0x41200000u,0x41200000u,0x41200000u,0x41200000u)),uintBitsToFloat(uvec4(0x40a00000u,0x40a00000u,0x40a00000u,0x40a00000u)));r3.y=nativeValue65.y;
vec4 nativeValue66=sourceSat((C_cb0[3]).wwww);r3.z=nativeValue66.z;
vec4 nativeValue67=fma((r3).zzzz,uintBitsToFloat(uvec4(0xbfcc8d4cu,0xc0653593u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x4085be1fu,0x3f800000u,0x00000000u,0x00000000u)));r6.xy=nativeValue67.xy;
vec4 nativeValue68=((r3).zzzz)*((r3).zzzz);r3.z=nativeValue68.z;
vec4 nativeValue69=sourceSat(fma((r6).xxxx,(r3).zzzz,(r6).yyyy));r3.z=nativeValue69.z;
vec4 nativeValue70=((r2).yyyy)*((r3).zzzz);r3.z=nativeValue70.z;
vec4 nativeValue71=fma((r3).xxxx,uintBitsToFloat(uvec4(0x2ea50657u,0x3048420fu,0x2f129931u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0xbf90e6c9u,0x3edacd9fu,0x00000000u)));r6.xyz=nativeValue71.xyz;
vec4 nativeValue72=uintBitsToFloat(uvec4(greaterThanEqual((r3).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x4ece81aau,0x4f1c28f6u,0x4f800000u))))*0xffffffffu);r7.xyzw=nativeValue72.xyzw;
vec4 nativeValue73=uintBitsToFloat((floatBitsToUint((r7).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r7.xyzw=nativeValue73.xyzw;
vec4 nativeValue74=((r7).yzwy)+((r7).xyzx);r7.xyz=nativeValue74.xyz;
vec4 nativeValue75=((r7).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r7.xyz=nativeValue75.xyz;
vec4 nativeValue76=((r7).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r7.xyz=nativeValue76.xyz;
vec4 nativeValue77=fract((r7).xyzx);r7.xyz=nativeValue77.xyz;
vec4 nativeValue78=((r6).xyzx)*((r7).xyzx);r6.xyz=nativeValue78.xyz;
vec4 nativeValue79=((r6).xxxy)+((r6).xxxy);r3.xw=nativeValue79.xw;
vec4 nativeValue80=((r3).wwww)+((r3).xxxx);r3.x=nativeValue80.x;
vec4 nativeValue81=sourceSat(fma((r6).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r3).xxxx));r3.x=nativeValue81.x;
vec4 nativeValue82=fma((r3).xxxx,uintBitsToFloat(uvec4(0x40c00000u,0x40c00000u,0x40c00000u,0x40c00000u)),uintBitsToFloat(uvec4(0xc0400000u,0xc0400000u,0xc0400000u,0xc0400000u)));r1.x=nativeValue82.x;
vec4 nativeValue83=uintBitsToFloat(floatBitsToUint((r0).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.w=nativeValue83.w;
vec4 nativeValue84=vec4(floatBitsToUint((r0).wwww));r3.x=nativeValue84.x;
vec4 nativeValue85=fma((r3).xxxx,uintBitsToFloat(uvec4(0x30000000u,0x30000000u,0x30000000u,0x30000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r6.x=nativeValue85.x;
vec4 nativeValue86=uintBitsToFloat(floatBitsToUint((r0).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.w=nativeValue86.w;
vec4 nativeValue87=vec4(floatBitsToUint((r0).wwww));r3.x=nativeValue87.x;
vec4 nativeValue88=fma((r3).xxxx,uintBitsToFloat(uvec4(0x30000000u,0x30000000u,0x30000000u,0x30000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r6.y=nativeValue88.y;
vec4 nativeValue89=uintBitsToFloat(floatBitsToUint((r0).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.w=nativeValue89.w;
vec4 nativeValue90=vec4(floatBitsToUint((r0).wwww));r0.w=nativeValue90.w;
vec4 nativeValue91=fma((r0).wwww,uintBitsToFloat(uvec4(0x30000000u,0x30000000u,0x30000000u,0x30000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r6.z=nativeValue91.z;
vec4 nativeValue92=vec4(dot(((r6).xyzx).xyz,((r6).xyzx).xyz));r0.w=nativeValue92.w;
vec4 nativeValue93=inversesqrt((r0).wwww);r0.w=nativeValue93.w;
vec4 nativeValue94=((r0).wwww)*((r6).xyzx);r6.xyz=nativeValue94.xyz;
vec4 nativeValue95=sourceMax((r3).zzzz,uintBitsToFloat(uvec4(0x3a83126fu,0x3a83126fu,0x3a83126fu,0x3a83126fu)));r0.w=nativeValue95.w;
vec4 nativeValue96=((r0).wwww)*((r6).xxyz);r3.xzw=nativeValue96.xzw;
vec4 nativeValue97=vec4(dot(((r3).xzwx).xyz,((r3).xzwx).xyz));r0.w=nativeValue97.w;
vec4 nativeValue98=inversesqrt((r0).wwww);r0.w=nativeValue98.w;
vec4 nativeValue99=((r0).wwww)*((r3).xzwx);r6.xyz=nativeValue99.xyz;
vec4 nativeValue100=((r3).yyyy)*((r6).xyzx);r6.xyz=nativeValue100.xyz;
vec4 nativeValue101=((C_cb9[int(floatBitsToInt(r0).z)+0]).zxyz)*((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy);r7.xyz=nativeValue101.xyz;
vec4 nativeValue102=fma((C_cb9[int(floatBitsToInt(r0).z)+0]).yzxy,(C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz,-((r7).xyzx));r7.xyz=nativeValue102.xyz;
vec4 nativeValue103=vec4(dot(((C_cb9[int(floatBitsToInt(r0).z)+0]).xyzx).xyz,((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx).xyz));r0.w=nativeValue103.w;
vec4 nativeValue104=-((r0).wwww);r7.w=nativeValue104.w;
vec4 nativeValue105=(C_cb9[int(floatBitsToInt(r0).z)+0]).xyzx;r8.xyz=nativeValue105.xyz;
vec4 nativeValue106=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r8.w=nativeValue106.w;
vec4 nativeValue107=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r8).xyzw,(r7).xyzw);r7.xyzw=nativeValue107.xyzw;
vec4 nativeValue108=((r7).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz));r8.xyz=nativeValue108.xyz;
vec4 nativeValue109=fma(-((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy),(r7).zxyz,-((r8).xyzx));r8.xyz=nativeValue109.xyz;
vec4 nativeValue110=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r7).xyzx,(r8).xyzx);r7.xyz=nativeValue110.xyz;
vec4 nativeValue111=fma((r7).wwww,-((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx),(r7).xyzx);r7.xyz=nativeValue111.xyz;
vec4 nativeValue112=((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz));r8.xyz=nativeValue112.xyz;
vec4 nativeValue113=fma(-((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy),(C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz,-((r8).xyzx));r8.xyz=nativeValue113.xyz;
vec4 nativeValue114=vec4(dot((-((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx)).xyz,((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx).xyz));r0.w=nativeValue114.w;
vec4 nativeValue115=-((r0).wwww);r9.w=nativeValue115.w;
vec4 nativeValue116=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx,(r8).xyzx);r9.xyz=nativeValue116.xyz;
vec4 nativeValue117=(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x3f800000u)))*((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzw);r8.xyzw=nativeValue117.xyzw;
vec4 nativeValue118=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r8).xyzw,(r9).xyzw);r8.xyzw=nativeValue118.xyzw;
vec4 nativeValue119=((C_cb9[int(floatBitsToInt(r0).y)+0]).zxyz)*((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy);r9.xyz=nativeValue119.xyz;
vec4 nativeValue120=fma((C_cb9[int(floatBitsToInt(r0).y)+0]).yzxy,(C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz,-((r9).xyzx));r9.xyz=nativeValue120.xyz;
vec4 nativeValue121=vec4(dot(((C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx).xyz,((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx).xyz));r0.w=nativeValue121.w;
vec4 nativeValue122=-((r0).wwww);r9.w=nativeValue122.w;
vec4 nativeValue123=(C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx;r10.xyz=nativeValue123.xyz;
vec4 nativeValue124=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r10.w=nativeValue124.w;
vec4 nativeValue125=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r10).xyzw,(r9).xyzw);r9.xyzw=nativeValue125.xyzw;
vec4 nativeValue126=((r9).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz));r10.xyz=nativeValue126.xyz;
vec4 nativeValue127=fma(-((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy),(r9).zxyz,-((r10).xyzx));r10.xyz=nativeValue127.xyz;
vec4 nativeValue128=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r9).xyzx,(r10).xyzx);r9.xyz=nativeValue128.xyz;
vec4 nativeValue129=fma((r9).wwww,-((C_cb9[int(floatBitsToInt(r0).z)+32]).xxyz),(r9).xxyz);r0.yzw=nativeValue129.yzw;
vec4 nativeValue130=((r0).yyzw)+(-((r7).xxyz));r0.yzw=nativeValue130.yzw;
vec4 nativeValue131=((r3).wxzw)*(-((r8).yzxy));r7.xyz=nativeValue131.xyz;
vec4 nativeValue132=fma((r3).zwxz,-((r8).zxyz),-((r7).xyzx));r7.xyz=nativeValue132.xyz;
vec4 nativeValue133=vec4(dot(((r3).xzwx).xyz,(-((r8).xyzx)).xyz));r3.y=nativeValue133.y;
vec4 nativeValue134=-((r3).yyyy);r7.w=nativeValue134.w;
vec4 nativeValue135=((r3).xzwx)*((r8).wwww);r3.xyz=nativeValue135.xyz;
vec4 nativeValue136=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r3.w=nativeValue136.w;
vec4 nativeValue137=((r3).xyzw)+((r7).xyzw);r3.xyzw=nativeValue137.xyzw;
vec4 nativeValue138=((r3).yzxy)*((r8).zxyz);r7.xyz=nativeValue138.xyz;
vec4 nativeValue139=fma((r8).yzxy,(r3).zxyz,-((r7).xyzx));r7.xyz=nativeValue139.xyz;
vec4 nativeValue140=fma((r8).wwww,(r3).xyzx,(r7).xyzx);r3.xyz=nativeValue140.xyz;
vec4 nativeValue141=fma((r3).wwww,(r8).xyzx,(r3).xyzx);r3.xyz=nativeValue141.xyz;
vec4 nativeValue142=((r0).yzwy)+((r3).xyzx);r3.xyz=nativeValue142.xyz;
vec4 nativeValue143=((r6).zzxy)*(-((r8).yyzx));r0.yzw=nativeValue143.yzw;
vec4 nativeValue144=fma((r6).yzxy,-((r8).zxyz),-((r0).yzwy));r7.xyz=nativeValue144.xyz;
vec4 nativeValue145=vec4(dot(((r6).xyzx).xyz,(-((r8).xyzx)).xyz));r0.y=nativeValue145.y;
vec4 nativeValue146=-((r0).yyyy);r7.w=nativeValue146.w;
vec4 nativeValue147=((r6).xyzx)*((r8).wwww);r9.xyz=nativeValue147.xyz;
vec4 nativeValue148=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r9.w=nativeValue148.w;
vec4 nativeValue149=((r7).xyzw)+((r9).xyzw);r7.xyzw=nativeValue149.xyzw;
vec4 nativeValue150=((r7).yyzx)*((r8).zzxy);r0.yzw=nativeValue150.yzw;
vec4 nativeValue151=fma((r8).yyzx,(r7).zzxy,-((r0).yyzw));r0.yzw=nativeValue151.yzw;
vec4 nativeValue152=fma((r8).wwww,(r7).xxyz,(r0).yyzw);r0.yzw=nativeValue152.yzw;
vec4 nativeValue153=fma((r7).wwww,(r8).xyzx,(r0).yzwy);r7.xyz=nativeValue153.xyz;
vec4 nativeValue154=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000006u,0x00000006u,0x00000006u,0x00000006u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).xxxx));r0.x=nativeValue154.x;
vec4 nativeValue155=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r7.w=nativeValue155.w;
uint nativeUavAddress156=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress156<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress156]=(r7).xyzw;
vec4 nativeValue157=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r7.xyzw=nativeValue157.xyzw;
vec4 nativeValue158=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r3.w=nativeValue158.w;
uint nativeUavAddress159=(floatBitsToUint((r7).xxxx)).x;
if(nativeUavAddress159<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress159]=(r3).xyzw;
vec4 nativeValue160=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.y=nativeValue160.y;
vec4 nativeValue161=(r6).wwww;r1.w=nativeValue161.w;
uint nativeUavAddress162=(floatBitsToUint((r7).yyyy)).x;
if(nativeUavAddress162<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress162]=(r1).xyzw;
uint nativeUavAddress163=(floatBitsToUint((r7).zzzz)).x;
if(nativeUavAddress163<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress163]=(r2).xyzw;
uint nativeUavAddress164=(floatBitsToUint((r7).wwww)).x;
if(nativeUavAddress164<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress164]=(r4).xyzw;
vec4 nativeValue165=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000005u,0x00000005u,0x00000005u,0x00000005u)))));r0.y=nativeValue165.y;
vec4 nativeValue166=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r5.zw=nativeValue166.zw;
uint nativeUavAddress167=(floatBitsToUint((r0).yyyy)).x;
if(nativeUavAddress167<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress167]=(r5).xyzw;
}
return;
}

void main(){d2SourceCompute();}
