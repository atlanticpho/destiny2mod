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
vec4 nativeValue28=((r2).xxxx)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r2.y=nativeValue28.y;
vec4 nativeValue29=uintBitsToFloat(floatBitsToUint((r0).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.w=nativeValue29.w;
vec4 nativeValue30=vec4(floatBitsToUint((r0).wwww));r3.x=nativeValue30.x;
vec4 nativeValue31=((r3).xxxx)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r2.z=nativeValue31.z;
vec4 nativeValue32=uintBitsToFloat(floatBitsToUint((r0).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.w=nativeValue32.w;
vec4 nativeValue33=vec4(floatBitsToUint((r0).wwww));r3.x=nativeValue33.x;
vec4 nativeValue34=((r3).xxxx)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r2.w=nativeValue34.w;
vec4 nativeValue35=uintBitsToFloat(floatBitsToUint((r0).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.w=nativeValue35.w;
vec4 nativeValue36=vec4(floatBitsToUint((r0).wwww));r3.x=nativeValue36.x;
vec4 nativeValue37=uintBitsToFloat(floatBitsToUint((r0).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.w=nativeValue37.w;
vec4 nativeValue38=vec4(floatBitsToUint((r0).wwww));r3.y=nativeValue38.y;
vec4 nativeValue39=((r3).yyyy)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r4.y=nativeValue39.y;
vec4 nativeValue40=uintBitsToFloat(floatBitsToUint((r0).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.w=nativeValue40.w;
vec4 nativeValue41=vec4(floatBitsToUint((r0).wwww));r3.y=nativeValue41.y;
vec4 nativeValue42=uintBitsToFloat(floatBitsToUint((r0).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.w=nativeValue42.w;
vec4 nativeValue43=vec4(floatBitsToUint((r0).wwww));r3.z=nativeValue43.z;
vec4 nativeValue44=((r3).yyyz)*(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x2f800000u,0x2f800000u)));r4.zw=nativeValue44.zw;
vec4 nativeValue45=fma((r3).yyyy,uintBitsToFloat(uvec4(0x2e750f41u,0x3013332fu,0x30bb13b4u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0xbfcdbd16u,0xc09b13b4u,0x00000000u)));r5.xyz=nativeValue45.xyz;
vec4 nativeValue46=uintBitsToFloat(uvec4(greaterThanEqual((r3).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x4f47ae14u,0x4f69d031u,0x4f800000u))))*0xffffffffu);r6.xyzw=nativeValue46.xyzw;
vec4 nativeValue47=uintBitsToFloat((floatBitsToUint((r6).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r6.xyzw=nativeValue47.xyzw;
vec4 nativeValue48=((r6).yzwy)+((r6).xyzx);r6.xyz=nativeValue48.xyz;
vec4 nativeValue49=((r6).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r6.xyz=nativeValue49.xyz;
vec4 nativeValue50=((r6).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r6.xyz=nativeValue50.xyz;
vec4 nativeValue51=fract((r6).xyzx);r6.xyz=nativeValue51.xyz;
vec4 nativeValue52=((r5).xyzx)*((r6).xyzx);r5.xyz=nativeValue52.xyz;
vec4 nativeValue53=((r5).xxxy)+((r5).xxxy);r3.zw=nativeValue53.zw;
vec4 nativeValue54=((r3).wwww)+((r3).zzzz);r3.z=nativeValue54.z;
vec4 nativeValue55=sourceSat(fma((r5).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r3).zzzz));r3.z=nativeValue55.z;
vec4 nativeValue56=fma((r3).zzzz,uintBitsToFloat(uvec4(0x40c00000u,0x40c00000u,0x40c00000u,0x40c00000u)),uintBitsToFloat(uvec4(0x40400000u,0x40400000u,0x40400000u,0x40400000u)));r3.z=nativeValue56.z;
vec4 nativeValue57=((r3).xxxx)*(uintBitsToFloat(uvec4(0x2f800000u,0x2fc00000u,0x00000000u,0x00000000u)));r5.xy=nativeValue57.xy;
vec4 nativeValue58=sourceSat((C_cb0[3]).wwww);r3.w=nativeValue58.w;
vec4 nativeValue59=fma((r3).wwww,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0xbfcc8d4cu,0xc0653593u)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x4085be1fu,0x3f800000u)));r5.zw=nativeValue59.zw;
vec4 nativeValue60=((r3).wwww)*((r3).wwww);r3.w=nativeValue60.w;
vec4 nativeValue61=sourceSat(fma((r5).zzzz,(r3).wwww,(r5).wwww));r3.w=nativeValue61.w;
vec4 nativeValue62=((r3).wwww)*((r5).yyyy);r3.w=nativeValue62.w;
vec4 nativeValue63=fma((r3).yyyy,uintBitsToFloat(uvec4(0x30000000u,0x30000000u,0x30000000u,0x30000000u)),uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r2.x=nativeValue63.x;
vec4 nativeValue64=fma((r3).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x2ea50657u,0x3048420fu,0x2f129931u)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0xbf90e6c9u,0x3edacd9fu)));r5.yzw=nativeValue64.yzw;
vec4 nativeValue65=uintBitsToFloat(uvec4(greaterThanEqual((r3).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x4ece81aau,0x4f1c28f6u,0x4f800000u))))*0xffffffffu);r6.xyzw=nativeValue65.xyzw;
vec4 nativeValue66=uintBitsToFloat((floatBitsToUint((r6).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r6.xyzw=nativeValue66.xyzw;
vec4 nativeValue67=((r6).yzwy)+((r6).xyzx);r6.xyz=nativeValue67.xyz;
vec4 nativeValue68=((r6).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r6.xyz=nativeValue68.xyz;
vec4 nativeValue69=((r6).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r6.xyz=nativeValue69.xyz;
vec4 nativeValue70=fract((r6).xyzx);r6.xyz=nativeValue70.xyz;
vec4 nativeValue71=((r5).yyzw)*((r6).xxyz);r5.yzw=nativeValue71.yzw;
vec4 nativeValue72=((r5).yzyy)+((r5).yzyy);r3.xy=nativeValue72.xy;
vec4 nativeValue73=((r3).yyyy)+((r3).xxxx);r3.x=nativeValue73.x;
vec4 nativeValue74=sourceSat(fma((r5).wwww,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r3).xxxx));r3.x=nativeValue74.x;
vec4 nativeValue75=fma((r3).xxxx,uintBitsToFloat(uvec4(0x41200000u,0x41200000u,0x41200000u,0x41200000u)),uintBitsToFloat(uvec4(0xc0a00000u,0xc0a00000u,0xc0a00000u,0xc0a00000u)));r1.y=nativeValue75.y;
vec4 nativeValue76=uintBitsToFloat(floatBitsToUint((r0).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.w=nativeValue76.w;
vec4 nativeValue77=vec4(floatBitsToUint((r0).wwww));r3.x=nativeValue77.x;
vec4 nativeValue78=fma((r3).xxxx,uintBitsToFloat(uvec4(0x30000000u,0x30000000u,0x30000000u,0x30000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r6.x=nativeValue78.x;
vec4 nativeValue79=uintBitsToFloat(floatBitsToUint((r0).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.w=nativeValue79.w;
vec4 nativeValue80=vec4(floatBitsToUint((r0).wwww));r3.x=nativeValue80.x;
vec4 nativeValue81=fma((r3).xxxx,uintBitsToFloat(uvec4(0x30000000u,0x30000000u,0x30000000u,0x30000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r6.y=nativeValue81.y;
vec4 nativeValue82=uintBitsToFloat(floatBitsToUint((r0).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.w=nativeValue82.w;
vec4 nativeValue83=vec4(floatBitsToUint((r0).wwww));r0.w=nativeValue83.w;
vec4 nativeValue84=fma((r0).wwww,uintBitsToFloat(uvec4(0x30000000u,0x30000000u,0x30000000u,0x30000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r6.z=nativeValue84.z;
vec4 nativeValue85=vec4(dot(((r6).xyzx).xyz,((r6).xyzx).xyz));r0.w=nativeValue85.w;
vec4 nativeValue86=inversesqrt((r0).wwww);r0.w=nativeValue86.w;
vec4 nativeValue87=((r0).wwww)*((r6).xxyz);r5.yzw=nativeValue87.yzw;
vec4 nativeValue88=sourceMax((r3).wwww,uintBitsToFloat(uvec4(0x3a83126fu,0x3a83126fu,0x3a83126fu,0x3a83126fu)));r0.w=nativeValue88.w;
vec4 nativeValue89=((r0).wwww)*((r5).yzyw);r3.xyw=nativeValue89.xyw;
vec4 nativeValue90=vec4(dot(((r3).xywx).xyz,((r3).xywx).xyz));r0.w=nativeValue90.w;
vec4 nativeValue91=inversesqrt((r0).wwww);r0.w=nativeValue91.w;
vec4 nativeValue92=((r0).wwww)*((r3).xxyw);r5.yzw=nativeValue92.yzw;
vec4 nativeValue93=((r3).zzzz)*((r5).yyzw);r5.yzw=nativeValue93.yzw;
vec4 nativeValue94=((C_cb9[int(floatBitsToInt(r0).z)+0]).zxyz)*((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy);r6.xyz=nativeValue94.xyz;
vec4 nativeValue95=fma((C_cb9[int(floatBitsToInt(r0).z)+0]).yzxy,(C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz,-((r6).xyzx));r6.xyz=nativeValue95.xyz;
vec4 nativeValue96=vec4(dot(((C_cb9[int(floatBitsToInt(r0).z)+0]).xyzx).xyz,((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx).xyz));r0.w=nativeValue96.w;
vec4 nativeValue97=-((r0).wwww);r6.w=nativeValue97.w;
vec4 nativeValue98=(C_cb9[int(floatBitsToInt(r0).z)+0]).xyzx;r7.xyz=nativeValue98.xyz;
vec4 nativeValue99=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r7.w=nativeValue99.w;
vec4 nativeValue100=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r7).xyzw,(r6).xyzw);r6.xyzw=nativeValue100.xyzw;
vec4 nativeValue101=((r6).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz));r7.xyz=nativeValue101.xyz;
vec4 nativeValue102=fma(-((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy),(r6).zxyz,-((r7).xyzx));r7.xyz=nativeValue102.xyz;
vec4 nativeValue103=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r6).xyzx,(r7).xyzx);r6.xyz=nativeValue103.xyz;
vec4 nativeValue104=fma((r6).wwww,-((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx),(r6).xyzx);r6.xyz=nativeValue104.xyz;
vec4 nativeValue105=((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz));r7.xyz=nativeValue105.xyz;
vec4 nativeValue106=fma(-((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy),(C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz,-((r7).xyzx));r7.xyz=nativeValue106.xyz;
vec4 nativeValue107=vec4(dot((-((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx)).xyz,((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx).xyz));r0.w=nativeValue107.w;
vec4 nativeValue108=-((r0).wwww);r8.w=nativeValue108.w;
vec4 nativeValue109=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx,(r7).xyzx);r8.xyz=nativeValue109.xyz;
vec4 nativeValue110=(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x3f800000u)))*((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzw);r7.xyzw=nativeValue110.xyzw;
vec4 nativeValue111=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r7).xyzw,(r8).xyzw);r7.xyzw=nativeValue111.xyzw;
vec4 nativeValue112=((C_cb9[int(floatBitsToInt(r0).y)+0]).zxyz)*((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy);r8.xyz=nativeValue112.xyz;
vec4 nativeValue113=fma((C_cb9[int(floatBitsToInt(r0).y)+0]).yzxy,(C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz,-((r8).xyzx));r8.xyz=nativeValue113.xyz;
vec4 nativeValue114=vec4(dot(((C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx).xyz,((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx).xyz));r0.w=nativeValue114.w;
vec4 nativeValue115=-((r0).wwww);r8.w=nativeValue115.w;
vec4 nativeValue116=(C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx;r9.xyz=nativeValue116.xyz;
vec4 nativeValue117=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r9.w=nativeValue117.w;
vec4 nativeValue118=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r9).xyzw,(r8).xyzw);r8.xyzw=nativeValue118.xyzw;
vec4 nativeValue119=((r8).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz));r9.xyz=nativeValue119.xyz;
vec4 nativeValue120=fma(-((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy),(r8).zxyz,-((r9).xyzx));r9.xyz=nativeValue120.xyz;
vec4 nativeValue121=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r8).xyzx,(r9).xyzx);r8.xyz=nativeValue121.xyz;
vec4 nativeValue122=fma((r8).wwww,-((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx),(r8).xyzx);r8.xyz=nativeValue122.xyz;
vec4 nativeValue123=(-((r6).xyzx))+((r8).xyzx);r6.xyz=nativeValue123.xyz;
vec4 nativeValue124=((r3).wxyw)*(-((r7).yzxy));r8.xyz=nativeValue124.xyz;
vec4 nativeValue125=fma((r3).ywxy,-((r7).zxyz),-((r8).xyzx));r8.xyz=nativeValue125.xyz;
vec4 nativeValue126=vec4(dot(((r3).xywx).xyz,(-((r7).xyzx)).xyz));r0.y=nativeValue126.y;
vec4 nativeValue127=-((r0).yyyy);r8.w=nativeValue127.w;
vec4 nativeValue128=((r3).xywx)*((r7).wwww);r3.xyz=nativeValue128.xyz;
vec4 nativeValue129=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r3.w=nativeValue129.w;
vec4 nativeValue130=((r3).xyzw)+((r8).xyzw);r3.xyzw=nativeValue130.xyzw;
vec4 nativeValue131=((r3).yzxy)*((r7).zxyz);r8.xyz=nativeValue131.xyz;
vec4 nativeValue132=fma((r7).yzxy,(r3).zxyz,-((r8).xyzx));r8.xyz=nativeValue132.xyz;
vec4 nativeValue133=fma((r7).wwww,(r3).xyzx,(r8).xyzx);r3.xyz=nativeValue133.xyz;
vec4 nativeValue134=fma((r3).wwww,(r7).xyzx,(r3).xyzx);r3.xyz=nativeValue134.xyz;
vec4 nativeValue135=((r6).xyzx)+((r3).xyzx);r3.xyz=nativeValue135.xyz;
vec4 nativeValue136=((r5).wyzw)*(-((r7).yzxy));r6.xyz=nativeValue136.xyz;
vec4 nativeValue137=fma((r5).zwyz,-((r7).zxyz),-((r6).xyzx));r6.xyz=nativeValue137.xyz;
vec4 nativeValue138=vec4(dot(((r5).yzwy).xyz,(-((r7).xyzx)).xyz));r0.y=nativeValue138.y;
vec4 nativeValue139=-((r0).yyyy);r6.w=nativeValue139.w;
vec4 nativeValue140=((r5).yzwy)*((r7).wwww);r8.xyz=nativeValue140.xyz;
vec4 nativeValue141=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r8.w=nativeValue141.w;
vec4 nativeValue142=((r6).xyzw)+((r8).xyzw);r6.xyzw=nativeValue142.xyzw;
vec4 nativeValue143=((r6).yyzx)*((r7).zzxy);r5.yzw=nativeValue143.yzw;
vec4 nativeValue144=fma((r7).yyzx,(r6).zzxy,-((r5).yyzw));r5.yzw=nativeValue144.yzw;
vec4 nativeValue145=fma((r7).wwww,(r6).xxyz,(r5).yyzw);r5.yzw=nativeValue145.yzw;
vec4 nativeValue146=fma((r6).wwww,(r7).xyzx,(r5).yzwy);r6.xyz=nativeValue146.xyz;
vec4 nativeValue147=((r3).zzxy)*(-((C_cb9[int(floatBitsToInt(r0).z)+32]).yyzx));r5.yzw=nativeValue147.yzw;
vec4 nativeValue148=fma((r3).yzxy,-((C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz),-((r5).yzwy));r7.xyz=nativeValue148.xyz;
vec4 nativeValue149=vec4(dot(((r3).xyzx).xyz,(-((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx)).xyz));r0.y=nativeValue149.y;
vec4 nativeValue150=-((r0).yyyy);r7.w=nativeValue150.w;
vec4 nativeValue151=((r3).xyzx)*((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww);r8.xyz=nativeValue151.xyz;
vec4 nativeValue152=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r8.w=nativeValue152.w;
vec4 nativeValue153=((r7).xyzw)+((r8).xyzw);r7.xyzw=nativeValue153.xyzw;
vec4 nativeValue154=((r7).yyzx)*((C_cb9[int(floatBitsToInt(r0).z)+32]).zzxy);r5.yzw=nativeValue154.yzw;
vec4 nativeValue155=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).yyzx,(r7).zzxy,-((r5).yyzw));r5.yzw=nativeValue155.yzw;
vec4 nativeValue156=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r7).xxyz,(r5).yyzw);r5.yzw=nativeValue156.yzw;
vec4 nativeValue157=fma((r7).wwww,(C_cb9[int(floatBitsToInt(r0).z)+32]).xxyz,(r5).yyzw);r5.yzw=nativeValue157.yzw;
vec4 nativeValue158=((r5).yyzw)+((C_cb9[int(floatBitsToInt(r0).z)+0]).xxyz);r0.yzw=nativeValue158.yzw;
vec4 nativeValue159=((r0).yyzw)+(-((C_cb12[7]).xxyz));r0.yzw=nativeValue159.yzw;
vec4 nativeValue160=vec4(dot(((r0).yzwy).xyz,((r0).yzwy).xyz));r0.y=nativeValue160.y;
vec4 nativeValue161=sqrt((r0).yyyy);r3.w=nativeValue161.w;
vec4 nativeValue162=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000005u,0x00000005u,0x00000005u,0x00000005u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).xxxx));r0.x=nativeValue162.x;
vec4 nativeValue163=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r6.w=nativeValue163.w;
uint nativeUavAddress164=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress164<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress164]=(r6).xyzw;
vec4 nativeValue165=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r6.xyzw=nativeValue165.xyzw;
uint nativeUavAddress166=(floatBitsToUint((r6).xxxx)).x;
if(nativeUavAddress166<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress166]=(r3).xyzw;
vec4 nativeValue167=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.xz=nativeValue167.xz;
uint nativeUavAddress168=(floatBitsToUint((r6).yyyy)).x;
if(nativeUavAddress168<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress168]=(r1).xyzw;
uint nativeUavAddress169=(floatBitsToUint((r6).zzzz)).x;
if(nativeUavAddress169<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress169]=(r2).xyzw;
vec4 nativeValue170=(r5).xxxx;r4.x=nativeValue170.x;
uint nativeUavAddress171=(floatBitsToUint((r6).wwww)).x;
if(nativeUavAddress171<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress171]=(r4).xyzw;
}
return;
}

void main(){d2SourceCompute();}
