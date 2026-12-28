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
vec4 nativeValue4=(uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)))+((C_cb10[1]).xxxx);r0.y=nativeValue4.y;
vec4 nativeValue5=uintBitsToFloat(uvec4(lessThan((C_cb0[23]).xxxx,(C_cb0[24]).xxxx))*0xffffffffu);r0.z=nativeValue5.z;
vec4 nativeValue6=uintBitsToFloat((floatBitsToUint((r0).zzzz))&(floatBitsToUint((C_cb0[23]).xxxx)));r0.z=nativeValue6.z;
vec4 nativeValue7=intBitsToFloat(sourceFtoi((r0).yyzy));r0.yz=nativeValue7.yz;
vec4 nativeValue8=uintBitsToFloat((floatBitsToUint((r0).zzzz))+(floatBitsToUint((r0).yyyy)));r0.y=nativeValue8.y;
vec4 nativeValue9=vec4(floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx));r0.z=nativeValue9.z;
vec4 nativeValue10=((r0).zzzz)+((C_cb0[19]).xxxx);r1.z=nativeValue10.z;
vec4 nativeValue11=((r1).zzzz)+((C_cb0[21]).xxxx);r0.z=nativeValue11.z;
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
vec4 nativeValue30=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue30.z;
vec4 nativeValue31=vec4(floatBitsToUint((r0).zzzz));r3.x=nativeValue31.x;
vec4 nativeValue32=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue32.z;
vec4 nativeValue33=vec4(floatBitsToUint((r0).zzzz));r3.y=nativeValue33.y;
vec4 nativeValue34=((r3).xyxx)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x00000000u,0x00000000u)));r4.xy=nativeValue34.xy;
vec4 nativeValue35=fma((r3).xxxx,uintBitsToFloat(uvec4(0x302aaaacu,0x2e7c9de0u,0x308db6dfu,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0x3eb9da9du,0xc05b6dbdu,0x00000000u)));r5.xyz=nativeValue35.xyz;
vec4 nativeValue36=uintBitsToFloat(uvec4(greaterThanEqual((r3).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x4e19999au,0x4f681b54u,0x4f800000u))))*0xffffffffu);r6.xyzw=nativeValue36.xyzw;
vec4 nativeValue37=uintBitsToFloat((floatBitsToUint((r6).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r6.xyzw=nativeValue37.xyzw;
vec4 nativeValue38=((r6).yyzw)+((r6).xxyz);r3.xzw=nativeValue38.xzw;
vec4 nativeValue39=((r3).xxzw)+(uintBitsToFloat(uvec4(0x358637bdu,0x00000000u,0x358637bdu,0x358637bdu)));r3.xzw=nativeValue39.xzw;
vec4 nativeValue40=((r3).xxzw)*(uintBitsToFloat(uvec4(0x3f000000u,0x00000000u,0x3f000000u,0x3f000000u)));r3.xzw=nativeValue40.xzw;
vec4 nativeValue41=fract((r3).xxzw);r3.xzw=nativeValue41.xzw;
vec4 nativeValue42=((r5).xxyz)*((r3).xxzw);r3.xzw=nativeValue42.xzw;
vec4 nativeValue43=((r3).xxzx)+((r3).xxzx);r3.xz=nativeValue43.xz;
vec4 nativeValue44=((r3).zzzz)+((r3).xxxx);r3.x=nativeValue44.x;
vec4 nativeValue45=sourceSat(fma((r3).wwww,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r3).xxxx));r3.x=nativeValue45.x;
vec4 nativeValue46=fma((r3).xxxx,uintBitsToFloat(uvec4(0x409ccccdu,0x409ccccdu,0x409ccccdu,0x409ccccdu)),uintBitsToFloat(uvec4(0x3dcccccdu,0x3dcccccdu,0x3dcccccdu,0x3dcccccdu)));r3.x=nativeValue46.x;
vec4 nativeValue47=((r0).wwww)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r2.w=nativeValue47.w;
vec4 nativeValue48=fma((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x2febebeau,0x2f10cee6u)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x3ede6235u)));r3.zw=nativeValue48.zw;
vec4 nativeValue49=uintBitsToFloat(uvec4(greaterThanEqual((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x4eae147bu,0x4f800000u,0x00000000u))))*0xffffffffu);r5.xyz=nativeValue49.xyz;
vec4 nativeValue50=uintBitsToFloat((floatBitsToUint((r5).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r5.xyz=nativeValue50.xyz;
vec4 nativeValue51=((r5).yzyy)+((r5).xyxx);r5.xy=nativeValue51.xy;
vec4 nativeValue52=((r5).xyxx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x00000000u,0x00000000u)));r5.xy=nativeValue52.xy;
vec4 nativeValue53=((r5).xyxx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x00000000u,0x00000000u)));r5.xy=nativeValue53.xy;
vec4 nativeValue54=fract((r5).xyxx);r5.xy=nativeValue54.xy;
vec4 nativeValue55=((r3).zzzw)*((r5).xxxy);r3.zw=nativeValue55.zw;
vec4 nativeValue56=((r3).zzzw)*(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x40000000u,0x40000000u)));r3.zw=nativeValue56.zw;
vec4 nativeValue57=((r3).wwww)+((r3).zzzz);r3.z=nativeValue57.z;
vec4 nativeValue58=((r3).zzzz)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu)));r3.z=nativeValue58.z;
vec4 nativeValue59=sourceMin((r3).zzzz,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r3.z=nativeValue59.z;
vec4 nativeValue60=fma((r3).zzzz,uintBitsToFloat(uvec4(0xc2f00000u,0xc2f00000u,0xc2f00000u,0xc2f00000u)),uintBitsToFloat(uvec4(0x42f00000u,0x42f00000u,0x42f00000u,0x42f00000u)));r3.z=nativeValue60.z;
vec4 nativeValue61=fma((r3).yyyy,uintBitsToFloat(uvec4(0x2fff309cu,0xb000685eu,0x2f800000u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0x4000685eu,0xbf000000u,0x00000000u)));r5.xyzw=nativeValue61.xyzw;
vec4 nativeValue62=uintBitsToFloat(uvec4(greaterThanEqual((r3).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x4f006801u,0x4f800000u,0x00000000u))))*0xffffffffu);r6.xyz=nativeValue62.xyz;
vec4 nativeValue63=uintBitsToFloat((floatBitsToUint((r6).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r6.xyz=nativeValue63.xyz;
vec4 nativeValue64=((r6).yyyz)+((r6).xxxy);r3.yw=nativeValue64.yw;
vec4 nativeValue65=((r3).yyyw)+(uintBitsToFloat(uvec4(0x00000000u,0x358637bdu,0x00000000u,0x358637bdu)));r3.yw=nativeValue65.yw;
vec4 nativeValue66=((r3).yyzw)*(uintBitsToFloat(uvec4(0x00000000u,0x3f000000u,0x3c8ef998u,0x3f000000u)));r3.yzw=nativeValue66.yzw;
vec4 nativeValue67=fract((r3).yyyw);r3.yw=nativeValue67.yw;
vec4 nativeValue68=((r5).xxxy)*((r3).yyyw);r3.yw=nativeValue68.yw;
vec4 nativeValue69=((r3).yyyw)+((r3).yyyw);r3.yw=nativeValue69.yw;
vec4 nativeValue70=((r3).wwww)+((r3).yyyy);r3.y=nativeValue70.y;
vec4 nativeValue71=sourceMin((r3).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r3.y=nativeValue71.y;
vec4 nativeValue72=fma((r3).yyyy,uintBitsToFloat(uvec4(0x3e199998u,0x3e199998u,0x3e199998u,0x3e199998u)),uintBitsToFloat(uvec4(0x3e99999au,0x3e99999au,0x3e99999au,0x3e99999au)));r3.y=nativeValue72.y;
vec4 nativeValue73=fma((r0).wwww,uintBitsToFloat(uvec4(0x309b3333u,0x2f127d24u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0x3edb05b8u,0x00000000u,0x00000000u)));r5.xy=nativeValue73.xy;
vec4 nativeValue74=uintBitsToFloat(uvec4(greaterThanEqual((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x4dcccccdu,0x4f800000u,0x00000000u))))*0xffffffffu);r6.xyz=nativeValue74.xyz;
vec4 nativeValue75=uintBitsToFloat((floatBitsToUint((r6).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r6.xyz=nativeValue75.xyz;
vec4 nativeValue76=((r6).yzyy)+((r6).xyxx);r6.xy=nativeValue76.xy;
vec4 nativeValue77=((r6).xyxx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x00000000u,0x00000000u)));r6.xy=nativeValue77.xy;
vec4 nativeValue78=((r6).xyxx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x00000000u,0x00000000u)));r6.xy=nativeValue78.xy;
vec4 nativeValue79=fract((r6).xyxx);r6.xy=nativeValue79.xy;
vec4 nativeValue80=((r5).xyxx)*((r6).xyxx);r5.xy=nativeValue80.xy;
vec4 nativeValue81=((r5).xyxx)*(uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x00000000u,0x00000000u)));r5.xy=nativeValue81.xy;
vec4 nativeValue82=((r5).yyyy)+((r5).xxxx);r0.w=nativeValue82.w;
vec4 nativeValue83=((r0).wwww)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu)));r0.w=nativeValue83.w;
vec4 nativeValue84=sourceMin((r0).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.w=nativeValue84.w;
vec4 nativeValue85=fma((r0).wwww,uintBitsToFloat(uvec4(0xc0200000u,0xc0200000u,0xc0200000u,0xc0200000u)),uintBitsToFloat(uvec4(0x40600000u,0x40600000u,0x40600000u,0x40600000u)));r2.x=nativeValue85.x;
vec4 nativeValue86=(uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)))+((C_cb10[0]).xxxx);r0.w=nativeValue86.w;
vec4 nativeValue87=intBitsToFloat(sourceFtoi((r0).wwww));r0.w=nativeValue87.w;
vec4 nativeValue88=((r5).wwzz)*(-((C_cb9[int(floatBitsToInt(r0).w)+32]).zxyx));r6.xyzw=nativeValue88.xyzw;
vec4 nativeValue89=fma(-((r5).wzww),-((C_cb9[int(floatBitsToInt(r0).w)+32]).yzxy),(r6).xyzx);r7.xyz=nativeValue89.xyz;
vec4 nativeValue90=-((r6).wwww);r7.w=nativeValue90.w;
vec4 nativeValue91=((r5).zwwz)*((C_cb9[int(floatBitsToInt(r0).w)+32]).wwww);r5.xyz=nativeValue91.xyz;
vec4 nativeValue92=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r5.w=nativeValue92.w;
vec4 nativeValue93=((r5).xyzw)+((r7).xyzw);r5.xyzw=nativeValue93.xyzw;
vec4 nativeValue94=((r5).yzxy)*((C_cb9[int(floatBitsToInt(r0).w)+32]).zxyz);r6.xyz=nativeValue94.xyz;
vec4 nativeValue95=fma((C_cb9[int(floatBitsToInt(r0).w)+32]).yzxy,(r5).zxyz,-((r6).xyzx));r6.xyz=nativeValue95.xyz;
vec4 nativeValue96=fma((C_cb9[int(floatBitsToInt(r0).w)+32]).wwww,(r5).xyzx,(r6).xyzx);r5.xyz=nativeValue96.xyz;
vec4 nativeValue97=fma((r5).wwww,(C_cb9[int(floatBitsToInt(r0).w)+32]).xyzx,(r5).xyzx);r5.xyz=nativeValue97.xyz;
vec4 nativeValue98=((r5).xyzx)+((C_cb9[int(floatBitsToInt(r0).w)+0]).xyzx);r5.xyz=nativeValue98.xyz;
vec4 nativeValue99=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue99.z;
vec4 nativeValue100=vec4(floatBitsToUint((r0).zzzz));r0.z=nativeValue100.z;
vec4 nativeValue101=((r0).zzzz)*(uintBitsToFloat(uvec4(0x30c90fdbu,0x30c90fdbu,0x30c90fdbu,0x30c90fdbu)));r0.z=nativeValue101.z;
vec4 nativeAngle102=(r0).zzzz;
vec4 nativeValue102=sin(nativeAngle102);r6.x=nativeValue102.x;
vec4 nativeValue103=cos(nativeAngle102);r7.x=nativeValue103.x;
vec4 nativeValue104=((r3).yyyy)*((r6).xxxx);r6.y=nativeValue104.y;
vec4 nativeValue105=((r3).yyyy)*((r7).xxxx);r6.z=nativeValue105.z;
vec4 nativeValue106=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r6.xw=nativeValue106.xw;
vec4 nativeValue107=((r6).xyzx)*((C_cb0[1]).xyzx);r6.xyz=nativeValue107.xyz;
vec4 nativeAngle108=(r3).zzzz;
vec4 nativeValue108=sin(nativeAngle108);r7.x=nativeValue108.x;
vec4 nativeValue109=cos(nativeAngle108);r8.x=nativeValue109.x;
vec4 nativeValue110=vec4(dot(((r6).yzyy).xy,((r6).yzyy).xy));r0.z=nativeValue110.z;
vec4 nativeValue111=sqrt((r0).zzzz);r0.z=nativeValue111.z;
vec4 nativeValue112=sourceMax((r0).zzzz,uintBitsToFloat(uvec4(0x38d1b717u,0x38d1b717u,0x38d1b717u,0x38d1b717u)));r0.z=nativeValue112.z;
vec4 nativeValue113=((r6).yyzy)/((r0).zzzz);r3.yz=nativeValue113.yz;
vec4 nativeValue114=((r7).xxxx)*((r3).yyzy);r8.yz=nativeValue114.yz;
vec4 nativeValue115=((r3).xxxx)*((r8).xyzx);r3.xyz=nativeValue115.xyz;
vec4 nativeValue116=((C_cb9[int(floatBitsToInt(r0).y)+0]).zxyz)*((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy);r7.xyz=nativeValue116.xyz;
vec4 nativeValue117=fma((C_cb9[int(floatBitsToInt(r0).y)+0]).yzxy,(C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz,-((r7).xyzx));r7.xyz=nativeValue117.xyz;
vec4 nativeValue118=vec4(dot(((C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx).xyz,((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx).xyz));r0.z=nativeValue118.z;
vec4 nativeValue119=-((r0).zzzz);r7.w=nativeValue119.w;
vec4 nativeValue120=(C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx;r8.xyz=nativeValue120.xyz;
vec4 nativeValue121=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r8.w=nativeValue121.w;
vec4 nativeValue122=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r8).xyzw,(r7).xyzw);r7.xyzw=nativeValue122.xyzw;
vec4 nativeValue123=((r7).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz));r8.xyz=nativeValue123.xyz;
vec4 nativeValue124=fma(-((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy),(r7).zxyz,-((r8).xyzx));r8.xyz=nativeValue124.xyz;
vec4 nativeValue125=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r7).xyzx,(r8).xyzx);r7.xyz=nativeValue125.xyz;
vec4 nativeValue126=fma((r7).wwww,-((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx),(r7).xyzx);r7.xyz=nativeValue126.xyz;
vec4 nativeValue127=((C_cb9[int(floatBitsToInt(r0).w)+32]).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz));r8.xyz=nativeValue127.xyz;
vec4 nativeValue128=fma(-((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy),(C_cb9[int(floatBitsToInt(r0).w)+32]).zxyz,-((r8).xyzx));r8.xyz=nativeValue128.xyz;
vec4 nativeValue129=vec4(dot((-((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx)).xyz,((C_cb9[int(floatBitsToInt(r0).w)+32]).xyzx).xyz));r0.z=nativeValue129.z;
vec4 nativeValue130=-((r0).zzzz);r9.w=nativeValue130.w;
vec4 nativeValue131=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(C_cb9[int(floatBitsToInt(r0).w)+32]).xyzx,(r8).xyzx);r9.xyz=nativeValue131.xyz;
vec4 nativeValue132=(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x3f800000u)))*((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzw);r8.xyzw=nativeValue132.xyzw;
vec4 nativeValue133=fma((C_cb9[int(floatBitsToInt(r0).w)+32]).wwww,(r8).xyzw,(r9).xyzw);r8.xyzw=nativeValue133.xyzw;
vec4 nativeValue134=((r5).zxyz)*((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy);r9.xyz=nativeValue134.xyz;
vec4 nativeValue135=fma((r5).yzxy,(C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz,-((r9).xyzx));r9.xyz=nativeValue135.xyz;
vec4 nativeValue136=vec4(dot(((r5).xyzx).xyz,((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx).xyz));r0.z=nativeValue136.z;
vec4 nativeValue137=-((r0).zzzz);r9.w=nativeValue137.w;
vec4 nativeValue138=((r5).xyzx)*((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww);r5.xyz=nativeValue138.xyz;
vec4 nativeValue139=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r5.w=nativeValue139.w;
vec4 nativeValue140=((r5).xyzw)+((r9).xyzw);r5.xyzw=nativeValue140.xyzw;
vec4 nativeValue141=((r5).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz));r9.xyz=nativeValue141.xyz;
vec4 nativeValue142=fma(-((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy),(r5).zxyz,-((r9).xyzx));r9.xyz=nativeValue142.xyz;
vec4 nativeValue143=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r5).xyzx,(r9).xyzx);r5.xyz=nativeValue143.xyz;
vec4 nativeValue144=fma((r5).wwww,-((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx),(r5).xyzx);r5.xyz=nativeValue144.xyz;
vec4 nativeValue145=((r5).xyzx)+(-((r7).xyzx));r5.xyz=nativeValue145.xyz;
vec4 nativeValue146=((r6).zxyz)*(-((r8).yzxy));r7.xyz=nativeValue146.xyz;
vec4 nativeValue147=fma((r6).yzxy,-((r8).zxyz),-((r7).xyzx));r7.xyz=nativeValue147.xyz;
vec4 nativeValue148=vec4(dot(((r6).yzyy).xy,(-((r8).yzyy)).xy));r0.z=nativeValue148.z;
vec4 nativeValue149=-((r0).zzzz);r7.w=nativeValue149.w;
vec4 nativeValue150=((r6).xyzx)*((r8).wwww);r6.xyz=nativeValue150.xyz;
vec4 nativeValue151=((r6).xyzw)+((r7).xyzw);r6.xyzw=nativeValue151.xyzw;
vec4 nativeValue152=((r6).yzxy)*((r8).zxyz);r7.xyz=nativeValue152.xyz;
vec4 nativeValue153=fma((r8).yzxy,(r6).zxyz,-((r7).xyzx));r7.xyz=nativeValue153.xyz;
vec4 nativeValue154=fma((r8).wwww,(r6).xyzx,(r7).xyzx);r6.xyz=nativeValue154.xyz;
vec4 nativeValue155=fma((r6).wwww,(r8).xyzx,(r6).xyzx);r6.xyz=nativeValue155.xyz;
vec4 nativeValue156=((r5).xyzx)+((r6).xyzx);r5.xyz=nativeValue156.xyz;
vec4 nativeValue157=((r3).zxyz)*(-((r8).yzxy));r6.xyz=nativeValue157.xyz;
vec4 nativeValue158=fma((r3).yzxy,-((r8).zxyz),-((r6).xyzx));r6.xyz=nativeValue158.xyz;
vec4 nativeValue159=vec4(dot(((r3).xyzx).xyz,(-((r8).xyzx)).xyz));r0.z=nativeValue159.z;
vec4 nativeValue160=-((r0).zzzz);r6.w=nativeValue160.w;
vec4 nativeValue161=((r3).xyzx)*((r8).wwww);r3.xyz=nativeValue161.xyz;
vec4 nativeValue162=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r3.w=nativeValue162.w;
vec4 nativeValue163=((r3).xyzw)+((r6).xyzw);r3.xyzw=nativeValue163.xyzw;
vec4 nativeValue164=((r3).yzxy)*((r8).zxyz);r6.xyz=nativeValue164.xyz;
vec4 nativeValue165=fma((r8).yzxy,(r3).zxyz,-((r6).xyzx));r6.xyz=nativeValue165.xyz;
vec4 nativeValue166=fma((r8).wwww,(r3).xyzx,(r6).xyzx);r3.xyz=nativeValue166.xyz;
vec4 nativeValue167=fma((r3).wwww,(r8).xyzx,(r3).xyzx);r3.xyz=nativeValue167.xyz;
vec4 nativeValue168=((r5).zxyz)*(-((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy));r6.xyz=nativeValue168.xyz;
vec4 nativeValue169=fma((r5).yzxy,-((C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz),-((r6).xyzx));r6.xyz=nativeValue169.xyz;
vec4 nativeValue170=vec4(dot(((r5).xyzx).xyz,(-((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx)).xyz));r0.z=nativeValue170.z;
vec4 nativeValue171=-((r0).zzzz);r6.w=nativeValue171.w;
vec4 nativeValue172=((r5).xyzx)*((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww);r7.xyz=nativeValue172.xyz;
vec4 nativeValue173=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r7.w=nativeValue173.w;
vec4 nativeValue174=((r6).xyzw)+((r7).xyzw);r6.xyzw=nativeValue174.xyzw;
vec4 nativeValue175=((r6).yzxy)*((C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz);r7.xyz=nativeValue175.xyz;
vec4 nativeValue176=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy,(r6).zxyz,-((r7).xyzx));r7.xyz=nativeValue176.xyz;
vec4 nativeValue177=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r6).xyzx,(r7).xyzx);r6.xyz=nativeValue177.xyz;
vec4 nativeValue178=fma((r6).wwww,(C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx,(r6).xyzx);r6.xyz=nativeValue178.xyz;
vec4 nativeValue179=((r6).xxyz)+((C_cb9[int(floatBitsToInt(r0).y)+0]).xxyz);r0.yzw=nativeValue179.yzw;
vec4 nativeValue180=((r0).yyzw)+(-((C_cb12[7]).xxyz));r0.yzw=nativeValue180.yzw;
vec4 nativeValue181=vec4(dot(((r0).yzwy).xyz,((r0).yzwy).xyz));r0.y=nativeValue181.y;
vec4 nativeValue182=sqrt((r0).yyyy);r3.w=nativeValue182.w;
vec4 nativeValue183=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000005u,0x00000005u,0x00000005u,0x00000005u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).xxxx));r0.x=nativeValue183.x;
uint nativeUavAddress184=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress184<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress184]=(r3).xyzw;
vec4 nativeValue185=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r3.xyzw=nativeValue185.xyzw;
vec4 nativeValue186=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r5.w=nativeValue186.w;
uint nativeUavAddress187=(floatBitsToUint((r3).xxxx)).x;
if(nativeUavAddress187<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress187]=(r5).xyzw;
vec4 nativeValue188=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.xyw=nativeValue188.xyw;
uint nativeUavAddress189=(floatBitsToUint((r3).yyyy)).x;
if(nativeUavAddress189<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress189]=(r1).xyzw;
uint nativeUavAddress190=(floatBitsToUint((r3).zzzz)).x;
if(nativeUavAddress190<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress190]=(r2).xyzw;
vec4 nativeValue191=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r4.zw=nativeValue191.zw;
uint nativeUavAddress192=(floatBitsToUint((r3).wwww)).x;
if(nativeUavAddress192<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress192]=(r4).xyzw;
}
return;
}

void main(){d2SourceCompute();}
