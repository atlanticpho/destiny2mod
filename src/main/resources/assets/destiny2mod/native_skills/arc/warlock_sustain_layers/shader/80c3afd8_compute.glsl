#version 430
layout(local_size_x=64,local_size_y=1,local_size_z=1)in;
uniform vec4 C_cb0[125];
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
vec4 r0,r1,r2,r3,r4,r5,r6,r7,r8;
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
vec4 nativeValue14=((r0).wwww)+((C_cb0[19]).xxxx);r1.y=nativeValue14.y;
vec4 nativeValue15=((r1).yyyy)+((C_cb0[21]).xxxx);r0.w=nativeValue15.w;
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
vec4 nativeValue30=((r2).yyyy)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r3.x=nativeValue30.x;
vec4 nativeValue31=uintBitsToFloat(floatBitsToUint((r0).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.w=nativeValue31.w;
vec4 nativeValue32=vec4(floatBitsToUint((r0).wwww));r2.y=nativeValue32.y;
vec4 nativeValue33=uintBitsToFloat(floatBitsToUint((r0).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.w=nativeValue33.w;
vec4 nativeValue34=vec4(floatBitsToUint((r0).wwww));r2.z=nativeValue34.z;
vec4 nativeValue35=((r2).yyzy)*(uintBitsToFloat(uvec4(0x00000000u,0x2f800000u,0x2f800000u,0x00000000u)));r3.yz=nativeValue35.yz;
vec4 nativeValue36=uintBitsToFloat(floatBitsToUint((r0).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.w=nativeValue36.w;
vec4 nativeValue37=vec4(floatBitsToUint((r0).wwww));r2.z=nativeValue37.z;
vec4 nativeValue38=fma((r2).yyyy,uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)),(r3).zzzz);r2.y=nativeValue38.y;
vec4 nativeValue39=((r2).yyyy)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r2.w=nativeValue39.w;
vec4 nativeValue40=fma((r2).yyyy,uintBitsToFloat(uvec4(0x3ed2a6c2u,0xc156260cu,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0xbe48c6d6u,0x428295f4u,0x00000000u,0x00000000u)));r4.xy=nativeValue40.xy;
vec4 nativeValue41=fma((r2).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3e000000u,0xc1c91ec0u)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x414c176cu)));r4.zw=nativeValue41.zw;
vec4 nativeValue42=((r2).wwww)*((r2).wwww);r2.w=nativeValue42.w;
vec4 nativeValue43=fma((r4).xyxx,(r2).wwww,(r4).zwzz);r4.xy=nativeValue43.xy;
vec4 nativeValue44=uintBitsToFloat(uvec4(greaterThanEqual((r2).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3faaaab0u,0x40000000u,0x00000000u))))*0xffffffffu);r5.xyz=nativeValue44.xyz;
vec4 nativeValue45=uintBitsToFloat((floatBitsToUint((r5).xyxz))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x3f800000u)))));r5.xyw=nativeValue45.xyw;
vec4 nativeValue46=((r5).ywwy)+((r5).xywx);r5.xyz=nativeValue46.xyz;
vec4 nativeValue47=((r5).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r5.xyz=nativeValue47.xyz;
vec4 nativeValue48=((r5).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r5.xyz=nativeValue48.xyz;
vec4 nativeValue49=fract((r5).xyzx);r5.xyz=nativeValue49.xyz;
vec4 nativeValue50=((r4).xxxy)*((r5).xxxy);r2.yw=nativeValue50.yw;
vec4 nativeValue51=((r2).yyyw)*(uintBitsToFloat(uvec4(0x00000000u,0x40000000u,0x00000000u,0x40000000u)));r2.yw=nativeValue51.yw;
vec4 nativeValue52=((r2).wwww)+((r2).yyyy);r2.y=nativeValue52.y;
vec4 nativeValue53=fma((r5).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r2).yyyy);r2.y=nativeValue53.y;
vec4 nativeValue54=sourceSat(fma((r5).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r2).yyyy));r2.y=nativeValue54.y;
vec4 nativeValue55=fma((r2).yyyy,uintBitsToFloat(uvec4(0x41c00000u,0x41c00000u,0x41c00000u,0x41c00000u)),uintBitsToFloat(uvec4(0x40c00000u,0x40c00000u,0x40c00000u,0x40c00000u)));r2.y=nativeValue55.y;
vec4 nativeValue56=((r2).xxxx)*(uintBitsToFloat(uvec4(0xae800000u,0x00000000u,0x2e851eb8u,0x2f800000u)));r1.xzw=nativeValue56.xzw;
vec4 nativeValue57=fma((r2).xxxx,uintBitsToFloat(uvec4(0x2f4860ddu,0x2f4860ddu,0x2f4860ddu,0x2f4860ddu)),uintBitsToFloat(uvec4(0xbd2f038eu,0xbd2f038eu,0xbd2f038eu,0xbd2f038eu)));r2.x=nativeValue57.x;
vec4 nativeValue58=((r1).wwww)*((r1).wwww);r2.w=nativeValue58.w;
vec4 nativeValue59=fma((r2).xxxx,(r2).wwww,(r1).zzzz);r2.x=nativeValue59.x;
vec4 nativeValue60=sourceMax((r2).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r2.x=nativeValue60.x;
vec4 nativeValue61=fma((r2).xxxx,uintBitsToFloat(uvec4(0x3fc00000u,0x3fc00000u,0x3fc00000u,0x3fc00000u)),uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r2.x=nativeValue61.x;
vec4 nativeValue62=((r2).zzzz)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r3.w=nativeValue62.w;
vec4 nativeValue63=fma((r2).zzzz,uintBitsToFloat(uvec4(0x310f13b1u,0x2e8acb86u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0xbf3ec4e7u,0x3f3a9a3du,0x00000000u,0x00000000u)));r4.xy=nativeValue63.xy;
vec4 nativeValue64=uintBitsToFloat(uvec4(greaterThanEqual((r2).zzzz,uintBitsToFloat(uvec4(0x4daaaa7eu,0x4e2e147bu,0x4f800000u,0x00000000u))))*0xffffffffu);r5.xyz=nativeValue64.xyz;
vec4 nativeValue65=uintBitsToFloat((floatBitsToUint((r5).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r5.xyz=nativeValue65.xyz;
vec4 nativeValue66=((r5).yyyz)+((r5).xxxy);r2.zw=nativeValue66.zw;
vec4 nativeValue67=((r2).zzzw)+(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x358637bdu,0x358637bdu)));r2.zw=nativeValue67.zw;
vec4 nativeValue68=((r2).zzzw)*(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f000000u,0x3f000000u)));r2.zw=nativeValue68.zw;
vec4 nativeValue69=fract((r2).zzzw);r2.zw=nativeValue69.zw;
vec4 nativeValue70=((r4).xxxy)*((r2).zzzw);r2.zw=nativeValue70.zw;
vec4 nativeValue71=((r2).zzzw)+((r2).zzzw);r2.zw=nativeValue71.zw;
vec4 nativeValue72=sourceSat(((r2).wwww)+((r2).zzzz));r2.z=nativeValue72.z;
vec4 nativeValue73=fma((r2).zzzz,uintBitsToFloat(uvec4(0x3f400000u,0x3f400000u,0x3f400000u,0x3f400000u)),uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)));r2.z=nativeValue73.z;
vec4 nativeValue74=sourceSat((C_cb0[3]).zzzz);r2.w=nativeValue74.w;
vec4 nativeValue75=fma((r2).wwww,uintBitsToFloat(uvec4(0xbf43bbf9u,0xc0324923u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x40233826u,0x3f800000u,0x00000000u,0x00000000u)));r4.xy=nativeValue75.xy;
vec4 nativeValue76=((r2).wwww)*((r2).wwww);r2.w=nativeValue76.w;
vec4 nativeValue77=sourceSat(fma((r4).xxxx,(r2).wwww,(r4).yyyy));r2.w=nativeValue77.w;
vec4 nativeValue78=fma((r2).wwww,uintBitsToFloat(uvec4(0x3f7d70a4u,0x3f7d70a4u,0x3f7d70a4u,0x3f7d70a4u)),uintBitsToFloat(uvec4(0x3c23d70au,0x3c23d70au,0x3c23d70au,0x3c23d70au)));r2.w=nativeValue78.w;
vec4 nativeValue79=((r2).wwww)*((r2).zzzz);r1.z=nativeValue79.z;
vec4 nativeValue80=uintBitsToFloat(floatBitsToUint((r0).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.w=nativeValue80.w;
vec4 nativeValue81=vec4(floatBitsToUint((r0).wwww));r2.z=nativeValue81.z;
vec4 nativeValue82=fma((r2).zzzz,uintBitsToFloat(uvec4(0x30000000u,0x30000000u,0x30000000u,0x30000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r4.x=nativeValue82.x;
vec4 nativeValue83=uintBitsToFloat(floatBitsToUint((r0).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.w=nativeValue83.w;
vec4 nativeValue84=vec4(floatBitsToUint((r0).wwww));r2.z=nativeValue84.z;
vec4 nativeValue85=fma((r2).zzzz,uintBitsToFloat(uvec4(0x30000000u,0x30000000u,0x30000000u,0x30000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r4.y=nativeValue85.y;
vec4 nativeValue86=uintBitsToFloat(floatBitsToUint((r0).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.w=nativeValue86.w;
vec4 nativeValue87=vec4(floatBitsToUint((r0).wwww));r0.w=nativeValue87.w;
vec4 nativeValue88=fma((r0).wwww,uintBitsToFloat(uvec4(0x30000000u,0x30000000u,0x30000000u,0x30000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r4.z=nativeValue88.z;
vec4 nativeValue89=vec4(dot(((r4).xyzx).xyz,((r4).xyzx).xyz));r0.w=nativeValue89.w;
vec4 nativeValue90=inversesqrt((r0).wwww);r0.w=nativeValue90.w;
vec4 nativeValue91=((r0).wwww)*((r4).xyzx);r4.xyz=nativeValue91.xyz;
vec4 nativeValue92=((r2).xxxx)*((r4).xxyz);r2.xzw=nativeValue92.xzw;
vec4 nativeValue93=vec4(dot(((r2).xzwx).xyz,((r2).xzwx).xyz));r0.w=nativeValue93.w;
vec4 nativeValue94=inversesqrt((r0).wwww);r0.w=nativeValue94.w;
vec4 nativeValue95=((r0).wwww)*((r2).xzwx);r4.xyz=nativeValue95.xyz;
vec4 nativeValue96=((r2).yyyy)*((r4).xyzx);r4.xyz=nativeValue96.xyz;
vec4 nativeValue97=((C_cb9[int(floatBitsToInt(r0).z)+0]).zxyz)*((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy);r5.xyz=nativeValue97.xyz;
vec4 nativeValue98=fma((C_cb9[int(floatBitsToInt(r0).z)+0]).yzxy,(C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz,-((r5).xyzx));r5.xyz=nativeValue98.xyz;
vec4 nativeValue99=vec4(dot(((C_cb9[int(floatBitsToInt(r0).z)+0]).xyzx).xyz,((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx).xyz));r0.w=nativeValue99.w;
vec4 nativeValue100=-((r0).wwww);r5.w=nativeValue100.w;
vec4 nativeValue101=(C_cb9[int(floatBitsToInt(r0).z)+0]).xyzx;r6.xyz=nativeValue101.xyz;
vec4 nativeValue102=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r6.w=nativeValue102.w;
vec4 nativeValue103=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r6).xyzw,(r5).xyzw);r5.xyzw=nativeValue103.xyzw;
vec4 nativeValue104=((r5).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz));r6.xyz=nativeValue104.xyz;
vec4 nativeValue105=fma(-((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy),(r5).zxyz,-((r6).xyzx));r6.xyz=nativeValue105.xyz;
vec4 nativeValue106=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r5).xyzx,(r6).xyzx);r5.xyz=nativeValue106.xyz;
vec4 nativeValue107=fma((r5).wwww,-((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx),(r5).xyzx);r5.xyz=nativeValue107.xyz;
vec4 nativeValue108=((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz));r6.xyz=nativeValue108.xyz;
vec4 nativeValue109=fma(-((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy),(C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz,-((r6).xyzx));r6.xyz=nativeValue109.xyz;
vec4 nativeValue110=vec4(dot((-((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx)).xyz,((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx).xyz));r0.w=nativeValue110.w;
vec4 nativeValue111=-((r0).wwww);r7.w=nativeValue111.w;
vec4 nativeValue112=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx,(r6).xyzx);r7.xyz=nativeValue112.xyz;
vec4 nativeValue113=(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x3f800000u)))*((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzw);r6.xyzw=nativeValue113.xyzw;
vec4 nativeValue114=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r6).xyzw,(r7).xyzw);r6.xyzw=nativeValue114.xyzw;
vec4 nativeValue115=((C_cb9[int(floatBitsToInt(r0).y)+0]).zxyz)*((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy);r7.xyz=nativeValue115.xyz;
vec4 nativeValue116=fma((C_cb9[int(floatBitsToInt(r0).y)+0]).yzxy,(C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz,-((r7).xyzx));r7.xyz=nativeValue116.xyz;
vec4 nativeValue117=vec4(dot(((C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx).xyz,((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx).xyz));r0.w=nativeValue117.w;
vec4 nativeValue118=-((r0).wwww);r7.w=nativeValue118.w;
vec4 nativeValue119=(C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx;r8.xyz=nativeValue119.xyz;
vec4 nativeValue120=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r8.w=nativeValue120.w;
vec4 nativeValue121=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r8).xyzw,(r7).xyzw);r7.xyzw=nativeValue121.xyzw;
vec4 nativeValue122=((r7).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz));r8.xyz=nativeValue122.xyz;
vec4 nativeValue123=fma(-((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy),(r7).zxyz,-((r8).xyzx));r8.xyz=nativeValue123.xyz;
vec4 nativeValue124=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r7).xyzx,(r8).xyzx);r7.xyz=nativeValue124.xyz;
vec4 nativeValue125=fma((r7).wwww,-((C_cb9[int(floatBitsToInt(r0).z)+32]).xxyz),(r7).xxyz);r0.yzw=nativeValue125.yzw;
vec4 nativeValue126=((r0).yyzw)+(-((r5).xxyz));r0.yzw=nativeValue126.yzw;
vec4 nativeValue127=((r2).wxzw)*(-((r6).yzxy));r5.xyz=nativeValue127.xyz;
vec4 nativeValue128=fma((r2).zwxz,-((r6).zxyz),-((r5).xyzx));r5.xyz=nativeValue128.xyz;
vec4 nativeValue129=vec4(dot(((r2).xzwx).xyz,(-((r6).xyzx)).xyz));r2.y=nativeValue129.y;
vec4 nativeValue130=-((r2).yyyy);r5.w=nativeValue130.w;
vec4 nativeValue131=((r2).xzwx)*((r6).wwww);r2.xyz=nativeValue131.xyz;
vec4 nativeValue132=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.w=nativeValue132.w;
vec4 nativeValue133=((r2).xyzw)+((r5).xyzw);r2.xyzw=nativeValue133.xyzw;
vec4 nativeValue134=((r2).yzxy)*((r6).zxyz);r5.xyz=nativeValue134.xyz;
vec4 nativeValue135=fma((r6).yzxy,(r2).zxyz,-((r5).xyzx));r5.xyz=nativeValue135.xyz;
vec4 nativeValue136=fma((r6).wwww,(r2).xyzx,(r5).xyzx);r2.xyz=nativeValue136.xyz;
vec4 nativeValue137=fma((r2).wwww,(r6).xyzx,(r2).xyzx);r2.xyz=nativeValue137.xyz;
vec4 nativeValue138=((r0).yzwy)+((r2).xyzx);r2.xyz=nativeValue138.xyz;
vec4 nativeValue139=((r4).zzxy)*(-((r6).yyzx));r0.yzw=nativeValue139.yzw;
vec4 nativeValue140=fma((r4).yzxy,-((r6).zxyz),-((r0).yzwy));r5.xyz=nativeValue140.xyz;
vec4 nativeValue141=vec4(dot(((r4).xyzx).xyz,(-((r6).xyzx)).xyz));r0.y=nativeValue141.y;
vec4 nativeValue142=-((r0).yyyy);r5.w=nativeValue142.w;
vec4 nativeValue143=((r4).xyzx)*((r6).wwww);r4.xyz=nativeValue143.xyz;
vec4 nativeValue144=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r4.w=nativeValue144.w;
vec4 nativeValue145=((r4).xyzw)+((r5).xyzw);r4.xyzw=nativeValue145.xyzw;
vec4 nativeValue146=((r4).yyzx)*((r6).zzxy);r0.yzw=nativeValue146.yzw;
vec4 nativeValue147=fma((r6).yyzx,(r4).zzxy,-((r0).yyzw));r0.yzw=nativeValue147.yzw;
vec4 nativeValue148=fma((r6).wwww,(r4).xxyz,(r0).yyzw);r0.yzw=nativeValue148.yzw;
vec4 nativeValue149=fma((r4).wwww,(r6).xxyz,(r0).yyzw);r0.yzw=nativeValue149.yzw;
vec4 nativeValue150=fma((C_cb0[124]).xyzx,(r1).xxxx,(r0).yzwy);r4.xyz=nativeValue150.xyz;
vec4 nativeValue151=uintBitsToFloat((floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx))<<(floatBitsToUint(uintBitsToFloat(uvec4(0x00000002u,0x00000002u,0x00000002u,0x00000002u)))&uvec4(31u)));r0.y=nativeValue151.y;
vec4 nativeValue152=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint((r0).xxxx)));r0.x=nativeValue152.x;
vec4 nativeValue153=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r4.w=nativeValue153.w;
uint nativeUavAddress154=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress154<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress154]=(r4).xyzw;
vec4 nativeValue155=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000001u,0x00000002u,0x00000003u)))));r0.yzw=nativeValue155.yzw;
vec4 nativeValue156=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.w=nativeValue156.w;
uint nativeUavAddress157=(floatBitsToUint((r0).yyyy)).x;
if(nativeUavAddress157<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress157]=(r2).xyzw;
vec4 nativeValue158=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.x=nativeValue158.x;
uint nativeUavAddress159=(floatBitsToUint((r0).zzzz)).x;
if(nativeUavAddress159<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress159]=(r1).xyzw;
uint nativeUavAddress160=(floatBitsToUint((r0).wwww)).x;
if(nativeUavAddress160<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress160]=(r3).xyzw;
}
return;
}

void main(){d2SourceCompute();}
