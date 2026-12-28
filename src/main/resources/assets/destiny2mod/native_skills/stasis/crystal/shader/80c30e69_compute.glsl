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
vec4 r0,r1,r2,r3,r4,r5,r6,r7,r8,r9,r10;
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
vec4 nativeValue10=((r0).zzzz)+((C_cb0[19]).xxxx);r1.y=nativeValue10.y;
vec4 nativeValue11=((r1).yyyy)+((C_cb0[21]).xxxx);r0.z=nativeValue11.z;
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
vec4 nativeValue24=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue24.z;
vec4 nativeValue25=vec4(floatBitsToUint((r0).zzzz));r2.x=nativeValue25.x;
vec4 nativeValue26=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue26.z;
vec4 nativeValue27=vec4(floatBitsToUint((r0).zzzz));r2.y=nativeValue27.y;
vec4 nativeValue28=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue28.z;
vec4 nativeValue29=vec4(floatBitsToUint((r0).zzzz));r2.z=nativeValue29.z;
vec4 nativeValue30=((r2).yyzy)*(uintBitsToFloat(uvec4(0x00000000u,0x2f800000u,0x2f800000u,0x00000000u)));r3.yz=nativeValue30.yz;
vec4 nativeValue31=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue31.z;
vec4 nativeValue32=vec4(floatBitsToUint((r0).zzzz));r2.z=nativeValue32.z;
vec4 nativeValue33=((r2).xxxz)*(uintBitsToFloat(uvec4(0x2f800000u,0x00000000u,0x00000000u,0x2f800000u)));r3.xw=nativeValue33.xw;
vec4 nativeValue34=fma((r2).xxxx,uintBitsToFloat(uvec4(0x2e750f41u,0x3013332fu,0x30bb13b4u,0x2f800000u)),uintBitsToFloat(uvec4(0x00000000u,0xbfcdbd16u,0xc09b13b4u,0x3f800000u)));r4.xyzw=nativeValue34.xyzw;
vec4 nativeValue35=uintBitsToFloat(uvec4(greaterThanEqual((r2).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x4f47ae14u,0x4f69d031u,0x4f800000u))))*0xffffffffu);r5.xyzw=nativeValue35.xyzw;
vec4 nativeValue36=uintBitsToFloat((floatBitsToUint((r5).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r5.xyzw=nativeValue36.xyzw;
vec4 nativeValue37=((r5).yyzw)+((r5).xxyz);r2.xzw=nativeValue37.xzw;
vec4 nativeValue38=((r2).xxzw)+(uintBitsToFloat(uvec4(0x358637bdu,0x00000000u,0x358637bdu,0x358637bdu)));r2.xzw=nativeValue38.xzw;
vec4 nativeValue39=((r2).xxzw)*(uintBitsToFloat(uvec4(0x3f000000u,0x00000000u,0x3f000000u,0x3f000000u)));r2.xzw=nativeValue39.xzw;
vec4 nativeValue40=fract((r2).xxzw);r2.xzw=nativeValue40.xzw;
vec4 nativeValue41=((r4).xxyz)*((r2).xxzw);r2.xzw=nativeValue41.xzw;
vec4 nativeValue42=((r2).xxzx)+((r2).xxzx);r2.xz=nativeValue42.xz;
vec4 nativeValue43=((r2).zzzz)+((r2).xxxx);r2.x=nativeValue43.x;
vec4 nativeValue44=sourceSat(fma((r2).wwww,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r2).xxxx));r2.x=nativeValue44.x;
vec4 nativeValue45=fma((r2).xxxx,uintBitsToFloat(uvec4(0x41a00000u,0x41a00000u,0x41a00000u,0x41a00000u)),uintBitsToFloat(uvec4(0x41200000u,0x41200000u,0x41200000u,0x41200000u)));r2.x=nativeValue45.x;
vec4 nativeValue46=fma((r2).yyyy,uintBitsToFloat(uvec4(0xaf000000u,0xaf666666u,0x2eda9da6u,0x00000000u)),uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3ee45e4eu,0x00000000u)));r4.xyz=nativeValue46.xyz;
vec4 nativeValue47=((r0).wwww)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r1.w=nativeValue47.w;
vec4 nativeValue48=fma((r0).wwww,uintBitsToFloat(uvec4(0x2fc00000u,0x2fc00000u,0x2fc00000u,0x2fc00000u)),uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r2.z=nativeValue48.z;
vec4 nativeValue49=((r2).xxzx)*((r4).xxyx);r2.xz=nativeValue49.xz;
vec4 nativeValue50=(uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)))+((C_cb10[0]).xxxx);r2.w=nativeValue50.w;
vec4 nativeValue51=intBitsToFloat(sourceFtoi((r2).wwww));r2.w=nativeValue51.w;
vec4 nativeValue52=((r2).yyyy)*(uintBitsToFloat(uvec4(0x2e020818u,0x2e020818u,0x2e020818u,0x2e020818u)));r2.y=nativeValue52.y;
vec4 nativeValue53=((r3).yyyy)*((r3).yyyy);r4.x=nativeValue53.x;
vec4 nativeValue54=fma((r4).zzzz,(r4).xxxx,(r2).yyyy);r2.y=nativeValue54.y;
vec4 nativeValue55=((r2).yyyy)*(uintBitsToFloat(uvec4(0x40000000u,0x00000000u,0x00000000u,0x00000000u)));r4.xyz=nativeValue55.xyz;
vec4 nativeValue56=((r4).zzxx)*(-((C_cb9[int(floatBitsToInt(r2).w)+32]).zxyx));r5.xyzw=nativeValue56.xyzw;
vec4 nativeValue57=fma(-((r4).zxzz),-((C_cb9[int(floatBitsToInt(r2).w)+32]).yzxy),(r5).xyzx);r6.xyz=nativeValue57.xyz;
vec4 nativeValue58=-((r5).wwww);r6.w=nativeValue58.w;
vec4 nativeValue59=((r4).xyzx)*((C_cb9[int(floatBitsToInt(r2).w)+32]).wwww);r5.xyz=nativeValue59.xyz;
vec4 nativeValue60=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r5.w=nativeValue60.w;
vec4 nativeValue61=((r5).xyzw)+((r6).xyzw);r5.xyzw=nativeValue61.xyzw;
vec4 nativeValue62=((r5).yzxy)*((C_cb9[int(floatBitsToInt(r2).w)+32]).zxyz);r4.xyz=nativeValue62.xyz;
vec4 nativeValue63=fma((C_cb9[int(floatBitsToInt(r2).w)+32]).yzxy,(r5).zxyz,-((r4).xyzx));r4.xyz=nativeValue63.xyz;
vec4 nativeValue64=fma((C_cb9[int(floatBitsToInt(r2).w)+32]).wwww,(r5).xyzx,(r4).xyzx);r4.xyz=nativeValue64.xyz;
vec4 nativeValue65=fma((r5).wwww,(C_cb9[int(floatBitsToInt(r2).w)+32]).xyzx,(r4).xyzx);r4.xyz=nativeValue65.xyz;
vec4 nativeValue66=((r4).xyzx)+((C_cb9[int(floatBitsToInt(r2).w)+0]).xyzx);r4.xyz=nativeValue66.xyz;
vec4 nativeValue67=fma((r0).wwww,uintBitsToFloat(uvec4(0x2ea50657u,0x3048420fu,0x2f129931u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0xbf90e6c9u,0x3edacd9fu,0x00000000u)));r5.xyz=nativeValue67.xyz;
vec4 nativeValue68=uintBitsToFloat(uvec4(greaterThanEqual((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x4ece81aau,0x4f1c28f6u,0x4f800000u))))*0xffffffffu);r6.xyzw=nativeValue68.xyzw;
vec4 nativeValue69=uintBitsToFloat((floatBitsToUint((r6).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r6.xyzw=nativeValue69.xyzw;
vec4 nativeValue70=((r6).yzwy)+((r6).xyzx);r6.xyz=nativeValue70.xyz;
vec4 nativeValue71=((r6).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r6.xyz=nativeValue71.xyz;
vec4 nativeValue72=((r6).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r6.xyz=nativeValue72.xyz;
vec4 nativeValue73=fract((r6).xyzx);r6.xyz=nativeValue73.xyz;
vec4 nativeValue74=((r5).xyzx)*((r6).xyzx);r5.xyz=nativeValue74.xyz;
vec4 nativeValue75=((r5).xyxx)+((r5).xyxx);r5.xy=nativeValue75.xy;
vec4 nativeValue76=((r5).yyyy)+((r5).xxxx);r0.w=nativeValue76.w;
vec4 nativeValue77=sourceSat(fma((r5).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r0).wwww));r0.w=nativeValue77.w;
vec4 nativeValue78=fma((r0).wwww,uintBitsToFloat(uvec4(0x40c00000u,0x40c00000u,0x40c00000u,0x40c00000u)),uintBitsToFloat(uvec4(0xc0400000u,0xc0400000u,0xc0400000u,0xc0400000u)));r5.w=nativeValue78.w;
vec4 nativeValue79=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue79.z;
vec4 nativeValue80=vec4(floatBitsToUint((r0).zzzz));r0.w=nativeValue80.w;
vec4 nativeValue81=fma((r0).wwww,uintBitsToFloat(uvec4(0x30000000u,0x30000000u,0x30000000u,0x30000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r6.x=nativeValue81.x;
vec4 nativeValue82=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue82.z;
vec4 nativeValue83=vec4(floatBitsToUint((r0).zzzz));r0.w=nativeValue83.w;
vec4 nativeValue84=fma((r0).wwww,uintBitsToFloat(uvec4(0x30000000u,0x30000000u,0x30000000u,0x30000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r6.y=nativeValue84.y;
vec4 nativeValue85=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue85.z;
vec4 nativeValue86=vec4(floatBitsToUint((r0).zzzz));r0.z=nativeValue86.z;
vec4 nativeValue87=fma((r0).zzzz,uintBitsToFloat(uvec4(0x30000000u,0x30000000u,0x30000000u,0x30000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r6.z=nativeValue87.z;
vec4 nativeValue88=vec4(dot(((r6).xyzx).xyz,((r6).xyzx).xyz));r0.z=nativeValue88.z;
vec4 nativeValue89=inversesqrt((r0).zzzz);r0.z=nativeValue89.z;
vec4 nativeValue90=((r0).zzzz)*((r6).xyzx);r6.xyz=nativeValue90.xyz;
vec4 nativeValue91=((r2).zzzz)*((r6).xyzx);r6.xyz=nativeValue91.xyz;
vec4 nativeValue92=vec4(dot(((r6).xyzx).xyz,((r6).xyzx).xyz));r0.z=nativeValue92.z;
vec4 nativeValue93=inversesqrt((r0).zzzz);r0.z=nativeValue93.z;
vec4 nativeValue94=((r0).zzzz)*((r6).xyzx);r7.xyz=nativeValue94.xyz;
vec4 nativeValue95=((r2).xxxx)*((r7).xyzx);r2.xyz=nativeValue95.xyz;
vec4 nativeValue96=((C_cb9[int(floatBitsToInt(r0).y)+0]).zxyz)*((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy);r7.xyz=nativeValue96.xyz;
vec4 nativeValue97=fma((C_cb9[int(floatBitsToInt(r0).y)+0]).yzxy,(C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz,-((r7).xyzx));r7.xyz=nativeValue97.xyz;
vec4 nativeValue98=vec4(dot(((C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx).xyz,((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx).xyz));r0.z=nativeValue98.z;
vec4 nativeValue99=-((r0).zzzz);r7.w=nativeValue99.w;
vec4 nativeValue100=(C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx;r8.xyz=nativeValue100.xyz;
vec4 nativeValue101=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r8.w=nativeValue101.w;
vec4 nativeValue102=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r8).xyzw,(r7).xyzw);r7.xyzw=nativeValue102.xyzw;
vec4 nativeValue103=((r7).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz));r8.xyz=nativeValue103.xyz;
vec4 nativeValue104=fma(-((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy),(r7).zxyz,-((r8).xyzx));r8.xyz=nativeValue104.xyz;
vec4 nativeValue105=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r7).xyzx,(r8).xyzx);r7.xyz=nativeValue105.xyz;
vec4 nativeValue106=fma((r7).wwww,-((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx),(r7).xyzx);r7.xyz=nativeValue106.xyz;
vec4 nativeValue107=((C_cb9[int(floatBitsToInt(r2).w)+32]).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz));r8.xyz=nativeValue107.xyz;
vec4 nativeValue108=fma(-((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy),(C_cb9[int(floatBitsToInt(r2).w)+32]).zxyz,-((r8).xyzx));r8.xyz=nativeValue108.xyz;
vec4 nativeValue109=vec4(dot((-((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx)).xyz,((C_cb9[int(floatBitsToInt(r2).w)+32]).xyzx).xyz));r0.z=nativeValue109.z;
vec4 nativeValue110=-((r0).zzzz);r9.w=nativeValue110.w;
vec4 nativeValue111=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(C_cb9[int(floatBitsToInt(r2).w)+32]).xyzx,(r8).xyzx);r9.xyz=nativeValue111.xyz;
vec4 nativeValue112=(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x3f800000u)))*((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzw);r8.xyzw=nativeValue112.xyzw;
vec4 nativeValue113=fma((C_cb9[int(floatBitsToInt(r2).w)+32]).wwww,(r8).xyzw,(r9).xyzw);r8.xyzw=nativeValue113.xyzw;
vec4 nativeValue114=((r4).zxyz)*((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy);r9.xyz=nativeValue114.xyz;
vec4 nativeValue115=fma((r4).yzxy,(C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz,-((r9).xyzx));r9.xyz=nativeValue115.xyz;
vec4 nativeValue116=vec4(dot(((r4).xyzx).xyz,((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx).xyz));r0.z=nativeValue116.z;
vec4 nativeValue117=-((r0).zzzz);r9.w=nativeValue117.w;
vec4 nativeValue118=((r4).xyzx)*((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww);r10.xyz=nativeValue118.xyz;
vec4 nativeValue119=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r10.w=nativeValue119.w;
vec4 nativeValue120=((r9).xyzw)+((r10).xyzw);r9.xyzw=nativeValue120.xyzw;
vec4 nativeValue121=((r9).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz));r4.xyz=nativeValue121.xyz;
vec4 nativeValue122=fma(-((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy),(r9).zxyz,-((r4).xyzx));r4.xyz=nativeValue122.xyz;
vec4 nativeValue123=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r9).xyzx,(r4).xyzx);r4.xyz=nativeValue123.xyz;
vec4 nativeValue124=fma((r9).wwww,-((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx),(r4).xyzx);r4.xyz=nativeValue124.xyz;
vec4 nativeValue125=((r4).xyzx)+(-((r7).xyzx));r4.xyz=nativeValue125.xyz;
vec4 nativeValue126=((r6).zxyz)*(-((r8).yzxy));r7.xyz=nativeValue126.xyz;
vec4 nativeValue127=fma((r6).yzxy,-((r8).zxyz),-((r7).xyzx));r7.xyz=nativeValue127.xyz;
vec4 nativeValue128=vec4(dot(((r6).xyzx).xyz,(-((r8).xyzx)).xyz));r0.z=nativeValue128.z;
vec4 nativeValue129=-((r0).zzzz);r7.w=nativeValue129.w;
vec4 nativeValue130=((r6).xyzx)*((r8).wwww);r6.xyz=nativeValue130.xyz;
vec4 nativeValue131=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r6.w=nativeValue131.w;
vec4 nativeValue132=((r6).xyzw)+((r7).xyzw);r6.xyzw=nativeValue132.xyzw;
vec4 nativeValue133=((r6).yzxy)*((r8).zxyz);r7.xyz=nativeValue133.xyz;
vec4 nativeValue134=fma((r8).yzxy,(r6).zxyz,-((r7).xyzx));r7.xyz=nativeValue134.xyz;
vec4 nativeValue135=fma((r8).wwww,(r6).xyzx,(r7).xyzx);r6.xyz=nativeValue135.xyz;
vec4 nativeValue136=fma((r6).wwww,(r8).xyzx,(r6).xyzx);r6.xyz=nativeValue136.xyz;
vec4 nativeValue137=((r4).xyzx)+((r6).xyzx);r6.xyz=nativeValue137.xyz;
vec4 nativeValue138=((r2).zxyz)*(-((r8).yzxy));r4.xyz=nativeValue138.xyz;
vec4 nativeValue139=fma((r2).yzxy,-((r8).zxyz),-((r4).xyzx));r7.xyz=nativeValue139.xyz;
vec4 nativeValue140=vec4(dot(((r2).xyzx).xyz,(-((r8).xyzx)).xyz));r0.z=nativeValue140.z;
vec4 nativeValue141=-((r0).zzzz);r7.w=nativeValue141.w;
vec4 nativeValue142=((r2).xyzx)*((r8).wwww);r2.xyz=nativeValue142.xyz;
vec4 nativeValue143=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.w=nativeValue143.w;
vec4 nativeValue144=((r2).xyzw)+((r7).xyzw);r2.xyzw=nativeValue144.xyzw;
vec4 nativeValue145=((r2).yzxy)*((r8).zxyz);r4.xyz=nativeValue145.xyz;
vec4 nativeValue146=fma((r8).yzxy,(r2).zxyz,-((r4).xyzx));r4.xyz=nativeValue146.xyz;
vec4 nativeValue147=fma((r8).wwww,(r2).xyzx,(r4).xyzx);r2.xyz=nativeValue147.xyz;
vec4 nativeValue148=fma((r2).wwww,(r8).xyzx,(r2).xyzx);r2.xyz=nativeValue148.xyz;
vec4 nativeValue149=((r6).zxyz)*(-((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy));r4.xyz=nativeValue149.xyz;
vec4 nativeValue150=fma((r6).yzxy,-((C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz),-((r4).xyzx));r7.xyz=nativeValue150.xyz;
vec4 nativeValue151=vec4(dot(((r6).xyzx).xyz,(-((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx)).xyz));r0.z=nativeValue151.z;
vec4 nativeValue152=-((r0).zzzz);r7.w=nativeValue152.w;
vec4 nativeValue153=((r6).xyzx)*((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww);r8.xyz=nativeValue153.xyz;
vec4 nativeValue154=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r8.w=nativeValue154.w;
vec4 nativeValue155=((r7).xyzw)+((r8).xyzw);r7.xyzw=nativeValue155.xyzw;
vec4 nativeValue156=((r7).yzxy)*((C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz);r4.xyz=nativeValue156.xyz;
vec4 nativeValue157=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy,(r7).zxyz,-((r4).xyzx));r4.xyz=nativeValue157.xyz;
vec4 nativeValue158=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r7).xyzx,(r4).xyzx);r4.xyz=nativeValue158.xyz;
vec4 nativeValue159=fma((r7).wwww,(C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx,(r4).xyzx);r4.xyz=nativeValue159.xyz;
vec4 nativeValue160=((r4).xxyz)+((C_cb9[int(floatBitsToInt(r0).y)+0]).xxyz);r0.yzw=nativeValue160.yzw;
vec4 nativeValue161=((r0).yyzw)+(-((C_cb12[7]).xxyz));r0.yzw=nativeValue161.yzw;
vec4 nativeValue162=vec4(dot(((r0).yzwy).xyz,((r0).yzwy).xyz));r0.y=nativeValue162.y;
vec4 nativeValue163=sqrt((r0).yyyy);r5.y=nativeValue163.y;
vec4 nativeValue164=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000005u,0x00000005u,0x00000005u,0x00000005u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).xxxx));r0.x=nativeValue164.x;
vec4 nativeValue165=uintBitsToFloat(uvec4(0x47c35000u,0x47c35000u,0x47c35000u,0x47c35000u));r2.w=nativeValue165.w;
uint nativeUavAddress166=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress166<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress166]=(r2).xyzw;
vec4 nativeValue167=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r2.xyzw=nativeValue167.xyzw;
vec4 nativeValue168=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r6.w=nativeValue168.w;
uint nativeUavAddress169=(floatBitsToUint((r2).xxxx)).x;
if(nativeUavAddress169<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress169]=(r6).xyzw;
vec4 nativeValue170=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r5.xz=nativeValue170.xz;
uint nativeUavAddress171=(floatBitsToUint((r2).yyyy)).x;
if(nativeUavAddress171<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress171]=(r5).xyzw;
vec4 nativeValue172=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.x=nativeValue172.x;
vec4 nativeValue173=(r4).wwww;r1.z=nativeValue173.z;
uint nativeUavAddress174=(floatBitsToUint((r2).zzzz)).x;
if(nativeUavAddress174<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress174]=(r1).xyzw;
uint nativeUavAddress175=(floatBitsToUint((r2).wwww)).x;
if(nativeUavAddress175<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress175]=(r3).xyzw;
}
return;
}

void main(){d2SourceCompute();}
