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
vec4 nativeValue30=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue30.z;
vec4 nativeValue31=vec4(floatBitsToUint((r0).zzzz));r2.w=nativeValue31.w;
vec4 nativeValue32=((r2).xyzw)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r3.xyzw=nativeValue32.xyzw;
vec4 nativeValue33=fma((r2).xxxx,uintBitsToFloat(uvec4(0x302aaaacu,0x2e7c9de0u,0x308db6dfu,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0x3eb9da9du,0xc05b6dbdu,0x00000000u)));r4.xyz=nativeValue33.xyz;
vec4 nativeValue34=uintBitsToFloat(uvec4(greaterThanEqual((r2).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x4e19999au,0x4f681b54u,0x4f800000u))))*0xffffffffu);r5.xyzw=nativeValue34.xyzw;
vec4 nativeValue35=uintBitsToFloat((floatBitsToUint((r5).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r5.xyzw=nativeValue35.xyzw;
vec4 nativeValue36=((r5).yzwy)+((r5).xyzx);r5.xyz=nativeValue36.xyz;
vec4 nativeValue37=((r5).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r5.xyz=nativeValue37.xyz;
vec4 nativeValue38=((r5).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r5.xyz=nativeValue38.xyz;
vec4 nativeValue39=fract((r5).xyzx);r5.xyz=nativeValue39.xyz;
vec4 nativeValue40=((r4).xyzx)*((r5).xyzx);r4.xyz=nativeValue40.xyz;
vec4 nativeValue41=((r4).xxxy)+((r4).xxxy);r2.xw=nativeValue41.xw;
vec4 nativeValue42=((r2).wwww)+((r2).xxxx);r2.x=nativeValue42.x;
vec4 nativeValue43=sourceSat(fma((r4).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r2).xxxx));r2.x=nativeValue43.x;
vec4 nativeValue44=fma((r2).xxxx,uintBitsToFloat(uvec4(0x3ecccccdu,0x3ecccccdu,0x3ecccccdu,0x3ecccccdu)),uintBitsToFloat(uvec4(0x3dcccccdu,0x3dcccccdu,0x3dcccccdu,0x3dcccccdu)));r2.x=nativeValue44.x;
vec4 nativeValue45=fma((r2).yyyy,uintBitsToFloat(uvec4(0x305c71c5u,0x2de38e2au,0x308ffffeu,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0x3ee66666u,0xc05ffffcu,0x00000000u)));r4.xyz=nativeValue45.xyz;
vec4 nativeValue46=uintBitsToFloat(uvec4(greaterThanEqual((r2).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x4e0a3d71u,0x4f666666u,0x4f800000u))))*0xffffffffu);r5.xyzw=nativeValue46.xyzw;
vec4 nativeValue47=uintBitsToFloat((floatBitsToUint((r5).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r5.xyzw=nativeValue47.xyzw;
vec4 nativeValue48=((r5).yzwy)+((r5).xyzx);r5.xyz=nativeValue48.xyz;
vec4 nativeValue49=((r5).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r5.xyz=nativeValue49.xyz;
vec4 nativeValue50=((r5).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r5.xyz=nativeValue50.xyz;
vec4 nativeValue51=fract((r5).xyzx);r5.xyz=nativeValue51.xyz;
vec4 nativeValue52=((r4).xyzx)*((r5).xyzx);r4.xyz=nativeValue52.xyz;
vec4 nativeValue53=((r4).xxxy)+((r4).xxxy);r2.yw=nativeValue53.yw;
vec4 nativeValue54=((r2).wwww)+((r2).yyyy);r2.y=nativeValue54.y;
vec4 nativeValue55=sourceSat(fma((r4).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r2).yyyy));r2.y=nativeValue55.y;
vec4 nativeValue56=((r2).yyyy)+(uintBitsToFloat(uvec4(0x00000000u,0x80000000u,0x00000000u,0xbf000000u)));r2.yw=nativeValue56.yw;
vec4 nativeValue57=sourceSat(((r2).yyyw)+((r2).yyyw));r2.yw=nativeValue57.yw;
vec4 nativeValue58=((r2).yyyw)*(uintBitsToFloat(uvec4(0x00000000u,0xc2b40000u,0x00000000u,0xc2b40000u)));r2.yw=nativeValue58.yw;
vec4 nativeValue59=vec4(dot((uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x00000000u))).xy,((r2).ywyy).xy));r2.y=nativeValue59.y;
vec4 nativeValue60=((r2).yyyy)+(uintBitsToFloat(uvec4(0x43340000u,0x43340000u,0x43340000u,0x43340000u)));r2.y=nativeValue60.y;
vec4 nativeValue61=((r2).yyyy)*(uintBitsToFloat(uvec4(0x3c8ef998u,0x3c8ef998u,0x3c8ef998u,0x3c8ef998u)));r2.y=nativeValue61.y;
vec4 nativeValue62=fma((r2).zzzz,uintBitsToFloat(uvec4(0x2ecccccdu,0x30b15f16u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0xc0915f16u,0x00000000u,0x00000000u)));r4.xy=nativeValue62.xy;
vec4 nativeValue63=uintBitsToFloat(uvec4(greaterThanEqual((r2).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x4f62221du,0x4f800000u,0x00000000u))))*0xffffffffu);r5.xyz=nativeValue63.xyz;
vec4 nativeValue64=uintBitsToFloat((floatBitsToUint((r5).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r5.xyz=nativeValue64.xyz;
vec4 nativeValue65=((r5).yyyz)+((r5).xxxy);r4.zw=nativeValue65.zw;
vec4 nativeValue66=((r4).zzzw)+(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x358637bdu,0x358637bdu)));r4.zw=nativeValue66.zw;
vec4 nativeValue67=((r4).zzzw)*(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f000000u,0x3f000000u)));r4.zw=nativeValue67.zw;
vec4 nativeValue68=fract((r4).zzzw);r4.zw=nativeValue68.zw;
vec4 nativeValue69=((r4).xyxx)*((r4).zwzz);r4.xy=nativeValue69.xy;
vec4 nativeValue70=((r4).xyxx)*(uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x00000000u,0x00000000u)));r4.xy=nativeValue70.xy;
vec4 nativeValue71=((r4).yyyy)+((r4).xxxx);r2.w=nativeValue71.w;
vec4 nativeValue72=sourceSat(((r2).wwww)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu))));r2.w=nativeValue72.w;
vec4 nativeValue73=fma((r2).wwww,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),uintBitsToFloat(uvec4(0x40800000u,0x40800000u,0x40800000u,0x40800000u)));r1.z=nativeValue73.z;
vec4 nativeValue74=(uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)))+((C_cb10[0]).xxxx);r2.w=nativeValue74.w;
vec4 nativeValue75=intBitsToFloat(sourceFtoi((r2).wwww));r2.w=nativeValue75.w;
vec4 nativeValue76=fma((r2).zzzz,uintBitsToFloat(uvec4(0x2e4ccccdu,0x00000000u,0x2fcccccdu,0x00000000u)),uintBitsToFloat(uvec4(0xbdcccccdu,0x00000000u,0xbf4ccccdu,0x00000000u)));r4.xyzw=nativeValue76.xyzw;
vec4 nativeValue77=sourceSat((C_cb0[2]).zzzz);r2.z=nativeValue77.z;
vec4 nativeValue78=((r2).zzzz)*(uintBitsToFloat(uvec4(0x403262aeu,0x403262aeu,0x403262aeu,0x403262aeu)));r5.x=nativeValue78.x;
vec4 nativeValue79=fma((r2).zzzz,uintBitsToFloat(uvec4(0x3f498ab9u,0x3f498ab9u,0x3f498ab9u,0x3f498ab9u)),uintBitsToFloat(uvec4(0xc024c55du,0xc024c55du,0xc024c55du,0xc024c55du)));r5.y=nativeValue79.y;
vec4 nativeValue80=((r2).zzzz)*((r2).zzzz);r2.z=nativeValue80.z;
vec4 nativeValue81=sourceSat(fma((r5).yyyy,(r2).zzzz,(r5).xxxx));r2.z=nativeValue81.z;
vec4 nativeValue82=(-((r4).xyyx))+((r4).zwwz);r5.xyz=nativeValue82.xyz;
vec4 nativeValue83=fma((r2).zzzz,(r5).xyzx,(r4).xyyx);r4.xyz=nativeValue83.xyz;
vec4 nativeValue84=((r4).zzxx)*(-((C_cb9[int(floatBitsToInt(r2).w)+32]).zxyx));r5.xyzw=nativeValue84.xyzw;
vec4 nativeValue85=fma(-((r4).zxzz),-((C_cb9[int(floatBitsToInt(r2).w)+32]).yzxy),(r5).xyzx);r6.xyz=nativeValue85.xyz;
vec4 nativeValue86=-((r5).wwww);r6.w=nativeValue86.w;
vec4 nativeValue87=((r4).xyzx)*((C_cb9[int(floatBitsToInt(r2).w)+32]).wwww);r4.xyz=nativeValue87.xyz;
vec4 nativeValue88=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r4.w=nativeValue88.w;
vec4 nativeValue89=((r4).xyzw)+((r6).xyzw);r4.xyzw=nativeValue89.xyzw;
vec4 nativeValue90=((r4).yzxy)*((C_cb9[int(floatBitsToInt(r2).w)+32]).zxyz);r5.xyz=nativeValue90.xyz;
vec4 nativeValue91=fma((C_cb9[int(floatBitsToInt(r2).w)+32]).yzxy,(r4).zxyz,-((r5).xyzx));r5.xyz=nativeValue91.xyz;
vec4 nativeValue92=fma((C_cb9[int(floatBitsToInt(r2).w)+32]).wwww,(r4).xyzx,(r5).xyzx);r4.xyz=nativeValue92.xyz;
vec4 nativeValue93=fma((r4).wwww,(C_cb9[int(floatBitsToInt(r2).w)+32]).xyzx,(r4).xyzx);r4.xyz=nativeValue93.xyz;
vec4 nativeValue94=((r4).xyzx)+((C_cb9[int(floatBitsToInt(r2).w)+0]).xyzx);r4.xyz=nativeValue94.xyz;
vec4 nativeValue95=((r0).wwww)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r1.w=nativeValue95.w;
vec4 nativeValue96=fma((r0).wwww,uintBitsToFloat(uvec4(0x2ea50657u,0x3048420fu,0x2f129931u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0xbf90e6c9u,0x3edacd9fu,0x00000000u)));r5.xyz=nativeValue96.xyz;
vec4 nativeValue97=uintBitsToFloat(uvec4(greaterThanEqual((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x4ece81aau,0x4f1c28f6u,0x4f800000u))))*0xffffffffu);r6.xyzw=nativeValue97.xyzw;
vec4 nativeValue98=uintBitsToFloat((floatBitsToUint((r6).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r6.xyzw=nativeValue98.xyzw;
vec4 nativeValue99=((r6).yzwy)+((r6).xyzx);r6.xyz=nativeValue99.xyz;
vec4 nativeValue100=((r6).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r6.xyz=nativeValue100.xyz;
vec4 nativeValue101=((r6).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r6.xyz=nativeValue101.xyz;
vec4 nativeValue102=fract((r6).xyzx);r6.xyz=nativeValue102.xyz;
vec4 nativeValue103=((r5).xyzx)*((r6).xyzx);r5.xyz=nativeValue103.xyz;
vec4 nativeValue104=((r5).xyxx)+((r5).xyxx);r5.xy=nativeValue104.xy;
vec4 nativeValue105=((r5).yyyy)+((r5).xxxx);r0.w=nativeValue105.w;
vec4 nativeValue106=sourceSat(fma((r5).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r0).wwww));r0.w=nativeValue106.w;
vec4 nativeValue107=fma((r0).wwww,uintBitsToFloat(uvec4(0x40c00000u,0x40c00000u,0x40c00000u,0x40c00000u)),uintBitsToFloat(uvec4(0xc0400000u,0xc0400000u,0xc0400000u,0xc0400000u)));r5.w=nativeValue107.w;
vec4 nativeValue108=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue108.z;
vec4 nativeValue109=vec4(floatBitsToUint((r0).zzzz));r0.z=nativeValue109.z;
vec4 nativeValue110=((r0).zzzz)*(uintBitsToFloat(uvec4(0x30c90fdbu,0x30c90fdbu,0x30c90fdbu,0x30c90fdbu)));r0.z=nativeValue110.z;
vec4 nativeAngle111=(r0).zzzz;
vec4 nativeValue111=sin(nativeAngle111);r6.x=nativeValue111.x;
vec4 nativeValue112=cos(nativeAngle111);r7.x=nativeValue112.x;
vec4 nativeValue113=((r6).xxxx)*(uintBitsToFloat(uvec4(0x3c23d70au,0x3c23d70au,0x3c23d70au,0x3c23d70au)));r6.y=nativeValue113.y;
vec4 nativeValue114=((r7).xxxx)*(uintBitsToFloat(uvec4(0x3c23d70au,0x3c23d70au,0x3c23d70au,0x3c23d70au)));r6.z=nativeValue114.z;
vec4 nativeAngle115=(r2).yyyy;
vec4 nativeValue115=sin(nativeAngle115);r7.x=nativeValue115.x;
vec4 nativeValue116=cos(nativeAngle115);r8.x=nativeValue116.x;
vec4 nativeValue117=vec4(dot(((r6).yzyy).xy,((r6).yzyy).xy));r0.z=nativeValue117.z;
vec4 nativeValue118=sqrt((r0).zzzz);r0.z=nativeValue118.z;
vec4 nativeValue119=sourceMax((r0).zzzz,uintBitsToFloat(uvec4(0x38d1b717u,0x38d1b717u,0x38d1b717u,0x38d1b717u)));r0.z=nativeValue119.z;
vec4 nativeValue120=((r6).yyyz)/((r0).zzzz);r0.zw=nativeValue120.zw;
vec4 nativeValue121=((r7).xxxx)*((r0).zzwz);r8.yz=nativeValue121.yz;
vec4 nativeValue122=((r2).xxxx)*((r8).xyzx);r2.xyz=nativeValue122.xyz;
vec4 nativeValue123=((C_cb9[int(floatBitsToInt(r0).y)+0]).zxyz)*((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy);r7.xyz=nativeValue123.xyz;
vec4 nativeValue124=fma((C_cb9[int(floatBitsToInt(r0).y)+0]).yzxy,(C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz,-((r7).xyzx));r7.xyz=nativeValue124.xyz;
vec4 nativeValue125=vec4(dot(((C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx).xyz,((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx).xyz));r0.z=nativeValue125.z;
vec4 nativeValue126=-((r0).zzzz);r7.w=nativeValue126.w;
vec4 nativeValue127=(C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx;r8.xyz=nativeValue127.xyz;
vec4 nativeValue128=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r8.w=nativeValue128.w;
vec4 nativeValue129=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r8).xyzw,(r7).xyzw);r7.xyzw=nativeValue129.xyzw;
vec4 nativeValue130=((r7).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz));r8.xyz=nativeValue130.xyz;
vec4 nativeValue131=fma(-((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy),(r7).zxyz,-((r8).xyzx));r8.xyz=nativeValue131.xyz;
vec4 nativeValue132=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r7).xyzx,(r8).xyzx);r7.xyz=nativeValue132.xyz;
vec4 nativeValue133=fma((r7).wwww,-((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx),(r7).xyzx);r7.xyz=nativeValue133.xyz;
vec4 nativeValue134=((C_cb9[int(floatBitsToInt(r2).w)+32]).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz));r8.xyz=nativeValue134.xyz;
vec4 nativeValue135=fma(-((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy),(C_cb9[int(floatBitsToInt(r2).w)+32]).zxyz,-((r8).xyzx));r8.xyz=nativeValue135.xyz;
vec4 nativeValue136=vec4(dot((-((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx)).xyz,((C_cb9[int(floatBitsToInt(r2).w)+32]).xyzx).xyz));r0.z=nativeValue136.z;
vec4 nativeValue137=-((r0).zzzz);r9.w=nativeValue137.w;
vec4 nativeValue138=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(C_cb9[int(floatBitsToInt(r2).w)+32]).xyzx,(r8).xyzx);r9.xyz=nativeValue138.xyz;
vec4 nativeValue139=(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x3f800000u)))*((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzw);r8.xyzw=nativeValue139.xyzw;
vec4 nativeValue140=fma((C_cb9[int(floatBitsToInt(r2).w)+32]).wwww,(r8).xyzw,(r9).xyzw);r8.xyzw=nativeValue140.xyzw;
vec4 nativeValue141=((r4).zxyz)*((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy);r9.xyz=nativeValue141.xyz;
vec4 nativeValue142=fma((r4).yzxy,(C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz,-((r9).xyzx));r9.xyz=nativeValue142.xyz;
vec4 nativeValue143=vec4(dot(((r4).xyzx).xyz,((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx).xyz));r0.z=nativeValue143.z;
vec4 nativeValue144=-((r0).zzzz);r9.w=nativeValue144.w;
vec4 nativeValue145=((r4).xyzx)*((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww);r4.xyz=nativeValue145.xyz;
vec4 nativeValue146=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r4.w=nativeValue146.w;
vec4 nativeValue147=((r4).xyzw)+((r9).xyzw);r4.xyzw=nativeValue147.xyzw;
vec4 nativeValue148=((r4).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz));r9.xyz=nativeValue148.xyz;
vec4 nativeValue149=fma(-((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy),(r4).zxyz,-((r9).xyzx));r9.xyz=nativeValue149.xyz;
vec4 nativeValue150=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r4).xyzx,(r9).xyzx);r4.xyz=nativeValue150.xyz;
vec4 nativeValue151=fma((r4).wwww,-((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx),(r4).xyzx);r4.xyz=nativeValue151.xyz;
vec4 nativeValue152=((r4).xyzx)+(-((r7).xyzx));r4.xyz=nativeValue152.xyz;
vec4 nativeValue153=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r6.xw=nativeValue153.xw;
vec4 nativeValue154=((r6).zwyz)*(-((r8).yzxy));r7.xyz=nativeValue154.xyz;
vec4 nativeValue155=fma((r6).yzwy,-((r8).zxyz),-((r7).xyzx));r7.xyz=nativeValue155.xyz;
vec4 nativeValue156=vec4(dot(((r6).yzyy).xy,(-((r8).yzyy)).xy));r0.z=nativeValue156.z;
vec4 nativeValue157=-((r0).zzzz);r7.w=nativeValue157.w;
vec4 nativeValue158=fma((r8).wwww,(r6).xyzw,(r7).xyzw);r6.xyzw=nativeValue158.xyzw;
vec4 nativeValue159=((r6).yzxy)*((r8).zxyz);r7.xyz=nativeValue159.xyz;
vec4 nativeValue160=fma((r8).yzxy,(r6).zxyz,-((r7).xyzx));r7.xyz=nativeValue160.xyz;
vec4 nativeValue161=fma((r8).wwww,(r6).xyzx,(r7).xyzx);r6.xyz=nativeValue161.xyz;
vec4 nativeValue162=fma((r6).wwww,(r8).xyzx,(r6).xyzx);r6.xyz=nativeValue162.xyz;
vec4 nativeValue163=((r4).xyzx)+((r6).xyzx);r4.xyz=nativeValue163.xyz;
vec4 nativeValue164=((r2).zxyz)*(-((r8).yzxy));r6.xyz=nativeValue164.xyz;
vec4 nativeValue165=fma((r2).yzxy,-((r8).zxyz),-((r6).xyzx));r6.xyz=nativeValue165.xyz;
vec4 nativeValue166=vec4(dot(((r2).xyzx).xyz,(-((r8).xyzx)).xyz));r0.z=nativeValue166.z;
vec4 nativeValue167=-((r0).zzzz);r6.w=nativeValue167.w;
vec4 nativeValue168=((r2).xyzx)*((r8).wwww);r2.xyz=nativeValue168.xyz;
vec4 nativeValue169=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.w=nativeValue169.w;
vec4 nativeValue170=((r2).xyzw)+((r6).xyzw);r2.xyzw=nativeValue170.xyzw;
vec4 nativeValue171=((r2).yzxy)*((r8).zxyz);r6.xyz=nativeValue171.xyz;
vec4 nativeValue172=fma((r8).yzxy,(r2).zxyz,-((r6).xyzx));r6.xyz=nativeValue172.xyz;
vec4 nativeValue173=fma((r8).wwww,(r2).xyzx,(r6).xyzx);r2.xyz=nativeValue173.xyz;
vec4 nativeValue174=fma((r2).wwww,(r8).xyzx,(r2).xyzx);r2.xyz=nativeValue174.xyz;
vec4 nativeValue175=((r4).zxyz)*(-((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy));r6.xyz=nativeValue175.xyz;
vec4 nativeValue176=fma((r4).yzxy,-((C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz),-((r6).xyzx));r6.xyz=nativeValue176.xyz;
vec4 nativeValue177=vec4(dot(((r4).xyzx).xyz,(-((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx)).xyz));r0.z=nativeValue177.z;
vec4 nativeValue178=-((r0).zzzz);r6.w=nativeValue178.w;
vec4 nativeValue179=((r4).xyzx)*((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww);r7.xyz=nativeValue179.xyz;
vec4 nativeValue180=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r7.w=nativeValue180.w;
vec4 nativeValue181=((r6).xyzw)+((r7).xyzw);r6.xyzw=nativeValue181.xyzw;
vec4 nativeValue182=((r6).yzxy)*((C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz);r7.xyz=nativeValue182.xyz;
vec4 nativeValue183=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy,(r6).zxyz,-((r7).xyzx));r7.xyz=nativeValue183.xyz;
vec4 nativeValue184=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r6).xyzx,(r7).xyzx);r6.xyz=nativeValue184.xyz;
vec4 nativeValue185=fma((r6).wwww,(C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx,(r6).xyzx);r6.xyz=nativeValue185.xyz;
vec4 nativeValue186=((r6).xxyz)+((C_cb9[int(floatBitsToInt(r0).y)+0]).xxyz);r0.yzw=nativeValue186.yzw;
vec4 nativeValue187=((r0).yyzw)+(-((C_cb12[7]).xxyz));r0.yzw=nativeValue187.yzw;
vec4 nativeValue188=vec4(dot(((r0).yzwy).xyz,((r0).yzwy).xyz));r0.y=nativeValue188.y;
vec4 nativeValue189=sqrt((r0).yyyy);r5.y=nativeValue189.y;
vec4 nativeValue190=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000005u,0x00000005u,0x00000005u,0x00000005u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).xxxx));r0.x=nativeValue190.x;
vec4 nativeValue191=uintBitsToFloat(uvec4(0x47c35000u,0x47c35000u,0x47c35000u,0x47c35000u));r2.w=nativeValue191.w;
uint nativeUavAddress192=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress192<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress192]=(r2).xyzw;
vec4 nativeValue193=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r2.xyzw=nativeValue193.xyzw;
vec4 nativeValue194=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r4.w=nativeValue194.w;
uint nativeUavAddress195=(floatBitsToUint((r2).xxxx)).x;
if(nativeUavAddress195<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress195]=(r4).xyzw;
vec4 nativeValue196=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r5.xz=nativeValue196.xz;
uint nativeUavAddress197=(floatBitsToUint((r2).yyyy)).x;
if(nativeUavAddress197<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress197]=(r5).xyzw;
vec4 nativeValue198=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.x=nativeValue198.x;
uint nativeUavAddress199=(floatBitsToUint((r2).zzzz)).x;
if(nativeUavAddress199<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress199]=(r1).xyzw;
uint nativeUavAddress200=(floatBitsToUint((r2).wwww)).x;
if(nativeUavAddress200<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress200]=(r3).xyzw;
}
return;
}

void main(){d2SourceCompute();}
