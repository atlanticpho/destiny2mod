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
vec4 nativeValue24=((r0).wwww)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r1.z=nativeValue24.z;
vec4 nativeValue25=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue25.z;
vec4 nativeValue26=vec4(floatBitsToUint((r0).zzzz));r0.w=nativeValue26.w;
vec4 nativeValue27=((r0).wwww)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r1.w=nativeValue27.w;
vec4 nativeValue28=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue28.z;
vec4 nativeValue29=vec4(floatBitsToUint((r0).zzzz));r0.w=nativeValue29.w;
vec4 nativeValue30=((r0).wwww)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r2.x=nativeValue30.x;
vec4 nativeValue31=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue31.z;
vec4 nativeValue32=vec4(floatBitsToUint((r0).zzzz));r0.w=nativeValue32.w;
vec4 nativeValue33=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue33.z;
vec4 nativeValue34=vec4(floatBitsToUint((r0).zzzz));r3.x=nativeValue34.x;
vec4 nativeValue35=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue35.z;
vec4 nativeValue36=vec4(floatBitsToUint((r0).zzzz));r3.y=nativeValue36.y;
vec4 nativeValue37=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue37.z;
vec4 nativeValue38=vec4(floatBitsToUint((r0).zzzz));r3.z=nativeValue38.z;
vec4 nativeValue39=((r3).zzzz)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r4.x=nativeValue39.x;
vec4 nativeValue40=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue40.z;
vec4 nativeValue41=vec4(floatBitsToUint((r0).zzzz));r3.z=nativeValue41.z;
vec4 nativeValue42=((r3).zzzz)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r4.y=nativeValue42.y;
vec4 nativeValue43=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue43.z;
vec4 nativeValue44=vec4(floatBitsToUint((r0).zzzz));r3.z=nativeValue44.z;
vec4 nativeValue45=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue45.z;
vec4 nativeValue46=vec4(floatBitsToUint((r0).zzzz));r3.w=nativeValue46.w;
vec4 nativeValue47=((r3).zzzw)*(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x2f800000u,0x2f800000u)));r4.zw=nativeValue47.zw;
vec4 nativeValue48=((r3).xxxy)*(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x2f800000u,0x2f800000u)));r2.zw=nativeValue48.zw;
vec4 nativeValue49=fma((r3).xxxx,uintBitsToFloat(uvec4(0x2f226d7au,0x2ffb586du,0x2f8d793au,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0xbf76b0d9u,0xbe5793deu,0x00000000u)));r5.xyz=nativeValue49.xyz;
vec4 nativeValue50=uintBitsToFloat(uvec4(greaterThanEqual((r3).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x4f39999au,0x4f800000u,0x00000000u))))*0xffffffffu);r6.xyz=nativeValue50.xyz;
vec4 nativeValue51=uintBitsToFloat((floatBitsToUint((r6).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r6.xyz=nativeValue51.xyz;
vec4 nativeValue52=((r6).yzyy)+((r6).xyxx);r6.xy=nativeValue52.xy;
vec4 nativeValue53=((r6).xyxx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x00000000u,0x00000000u)));r6.xy=nativeValue53.xy;
vec4 nativeValue54=((r6).xyxx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x00000000u,0x00000000u)));r6.xy=nativeValue54.xy;
vec4 nativeValue55=fract((r6).xyxx);r6.xy=nativeValue55.xy;
vec4 nativeValue56=((r5).xyxx)*((r6).xyxx);r5.xy=nativeValue56.xy;
vec4 nativeValue57=((r5).xyxx)*(uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x00000000u,0x00000000u)));r5.xy=nativeValue57.xy;
vec4 nativeValue58=((r5).yyyy)+((r5).xxxx);r3.w=nativeValue58.w;
vec4 nativeValue59=sourceSat(((r3).wwww)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu))));r3.w=nativeValue59.w;
vec4 nativeValue60=fma((r3).wwww,uintBitsToFloat(uvec4(0xc1200000u,0xc1200000u,0xc1200000u,0xc1200000u)),uintBitsToFloat(uvec4(0x41700000u,0x41700000u,0x41700000u,0x41700000u)));r3.w=nativeValue60.w;
vec4 nativeValue61=((r3).xxxx)*(uintBitsToFloat(uvec4(0x2dd79421u,0x2dd79421u,0x2dd79421u,0x2dd79421u)));r5.x=nativeValue61.x;
vec4 nativeValue62=fma((r3).xxxx,uintBitsToFloat(uvec4(0xb01186f9u,0xb10714eeu,0xb30dc217u,0x00000000u)),uintBitsToFloat(uvec4(0x3facdc6eu,0x417ce49cu,0x43c1c101u,0x00000000u)));r6.xyz=nativeValue62.xyz;
vec4 nativeValue63=fma((r3).xxxx,uintBitsToFloat(uvec4(0x00000000u,0xb103d333u,0xb3aededdu,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0x3fb0eafbu,0x42d1fba2u,0x00000000u)));r7.xyz=nativeValue63.xyz;
vec4 nativeValue64=((r2).zzzz)*((r2).zzzz);r5.y=nativeValue64.y;
vec4 nativeValue65=fma((r6).xyzx,(r5).yyyy,(r7).xyzx);r6.xyz=nativeValue65.xyz;
vec4 nativeValue66=uintBitsToFloat(uvec4(greaterThanEqual((r3).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x4ec00000u,0x4f547ae1u,0x4f800000u))))*0xffffffffu);r7.xyzw=nativeValue66.xyzw;
vec4 nativeValue67=uintBitsToFloat((floatBitsToUint((r7).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r7.xyzw=nativeValue67.xyzw;
vec4 nativeValue68=((r7).yzwy)+((r7).xyzx);r7.xyz=nativeValue68.xyz;
vec4 nativeValue69=((r7).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r7.xyz=nativeValue69.xyz;
vec4 nativeValue70=((r7).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r7.xyz=nativeValue70.xyz;
vec4 nativeValue71=fract((r7).xyzx);r7.xyz=nativeValue71.xyz;
vec4 nativeValue72=((r6).xyzx)*((r7).xyzx);r6.xyz=nativeValue72.xyz;
vec4 nativeValue73=((r6).xyxx)+((r6).xyxx);r6.xy=nativeValue73.xy;
vec4 nativeValue74=((r6).yyyy)+((r6).xxxx);r3.x=nativeValue74.x;
vec4 nativeValue75=sourceSat(fma((r6).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r3).xxxx));r3.x=nativeValue75.x;
vec4 nativeValue76=fma((r3).xxxx,uintBitsToFloat(uvec4(0xc2a00000u,0xc2a00000u,0xc2a00000u,0xc2a00000u)),uintBitsToFloat(uvec4(0x42b40000u,0x42b40000u,0x42b40000u,0x42b40000u)));r3.x=nativeValue76.x;
vec4 nativeValue77=((r3).xxxx)*(uintBitsToFloat(uvec4(0x3c8ef998u,0x3c8ef998u,0x3c8ef998u,0x3c8ef998u)));r3.x=nativeValue77.x;
vec4 nativeValue78=fma((r5).zzzz,(r5).yyyy,(r5).xxxx);r5.x=nativeValue78.x;
vec4 nativeValue79=sourceMax((r5).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r5.x=nativeValue79.x;
vec4 nativeValue80=fma((r5).xxxx,uintBitsToFloat(uvec4(0xbf333333u,0xbf333333u,0xbf333333u,0xbf333333u)),uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r5.x=nativeValue80.x;
vec4 nativeValue81=((r0).wwww)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r2.y=nativeValue81.y;
vec4 nativeValue82=fma((r0).wwww,uintBitsToFloat(uvec4(0x2fc00000u,0x2fc00000u,0x2fc00000u,0x2fc00000u)),uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)));r1.y=nativeValue82.y;
vec4 nativeValue83=(uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)))+((C_cb10[0]).xxxx);r0.w=nativeValue83.w;
vec4 nativeValue84=intBitsToFloat(sourceFtoi((r0).wwww));r0.w=nativeValue84.w;
vec4 nativeValue85=fma((r3).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x2e5cbe1fu,0x309f07c0u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0xc07e0f80u,0x00000000u)));r5.yz=nativeValue85.yz;
vec4 nativeValue86=uintBitsToFloat(uvec4(greaterThanEqual((r3).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x4f55c28fu,0x4f800000u,0x00000000u))))*0xffffffffu);r6.xyz=nativeValue86.xyz;
vec4 nativeValue87=uintBitsToFloat((floatBitsToUint((r6).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r6.xyz=nativeValue87.xyz;
vec4 nativeValue88=((r6).yzyy)+((r6).xyxx);r6.xy=nativeValue88.xy;
vec4 nativeValue89=((r6).xyxx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x00000000u,0x00000000u)));r6.xy=nativeValue89.xy;
vec4 nativeValue90=((r6).xyxx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x00000000u,0x00000000u)));r6.xy=nativeValue90.xy;
vec4 nativeValue91=fract((r6).xyxx);r6.xy=nativeValue91.xy;
vec4 nativeValue92=((r5).yyzy)*((r6).xxyx);r5.yz=nativeValue92.yz;
vec4 nativeValue93=((r5).yyzy)*(uintBitsToFloat(uvec4(0x00000000u,0x40000000u,0x40000000u,0x00000000u)));r5.yz=nativeValue93.yz;
vec4 nativeValue94=((r5).zzzz)+((r5).yyyy);r3.y=nativeValue94.y;
vec4 nativeValue95=sourceSat(((r3).yyyy)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu))));r3.y=nativeValue95.y;
vec4 nativeValue96=fma((r3).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3f400000u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0x3e800000u,0x00000000u,0x00000000u)));r5.yzw=nativeValue96.yzw;
vec4 nativeValue97=((r5).wwyy)*(-((C_cb9[int(floatBitsToInt(r0).w)+32]).zxyx));r6.xyzw=nativeValue97.xyzw;
vec4 nativeValue98=fma(-((r5).wyww),-((C_cb9[int(floatBitsToInt(r0).w)+32]).yzxy),(r6).xyzx);r7.xyz=nativeValue98.xyz;
vec4 nativeValue99=-((r6).wwww);r7.w=nativeValue99.w;
vec4 nativeValue100=((r5).yzwy)*((C_cb9[int(floatBitsToInt(r0).w)+32]).wwww);r6.xyz=nativeValue100.xyz;
vec4 nativeValue101=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r6.w=nativeValue101.w;
vec4 nativeValue102=((r6).xyzw)+((r7).xyzw);r6.xyzw=nativeValue102.xyzw;
vec4 nativeValue103=((r6).yyzx)*((C_cb9[int(floatBitsToInt(r0).w)+32]).zzxy);r5.yzw=nativeValue103.yzw;
vec4 nativeValue104=fma((C_cb9[int(floatBitsToInt(r0).w)+32]).yyzx,(r6).zzxy,-((r5).yyzw));r5.yzw=nativeValue104.yzw;
vec4 nativeValue105=fma((C_cb9[int(floatBitsToInt(r0).w)+32]).wwww,(r6).xxyz,(r5).yyzw);r5.yzw=nativeValue105.yzw;
vec4 nativeValue106=fma((r6).wwww,(C_cb9[int(floatBitsToInt(r0).w)+32]).xxyz,(r5).yyzw);r5.yzw=nativeValue106.yzw;
vec4 nativeValue107=((r5).yyzw)+((C_cb9[int(floatBitsToInt(r0).w)+0]).xxyz);r5.yzw=nativeValue107.yzw;
vec4 nativeValue108=fma((r3).zzzz,uintBitsToFloat(uvec4(0x2e97b41cu,0x3066969au,0x2e3def85u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0xbf985ec4u,0x3f50841fu,0x00000000u)));r6.xyz=nativeValue108.xyz;
vec4 nativeValue109=uintBitsToFloat(uvec4(greaterThanEqual((r3).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x4eb851ecu,0x4f162fcfu,0x4f800000u))))*0xffffffffu);r7.xyzw=nativeValue109.xyzw;
vec4 nativeValue110=uintBitsToFloat((floatBitsToUint((r7).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r7.xyzw=nativeValue110.xyzw;
vec4 nativeValue111=((r7).yzwy)+((r7).xyzx);r7.xyz=nativeValue111.xyz;
vec4 nativeValue112=((r7).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r7.xyz=nativeValue112.xyz;
vec4 nativeValue113=((r7).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r7.xyz=nativeValue113.xyz;
vec4 nativeValue114=fract((r7).xyzx);r7.xyz=nativeValue114.xyz;
vec4 nativeValue115=((r6).xyzx)*((r7).xyzx);r6.xyz=nativeValue115.xyz;
vec4 nativeValue116=((r6).xxyx)+((r6).xxyx);r3.yz=nativeValue116.yz;
vec4 nativeValue117=((r3).zzzz)+((r3).yyyy);r3.y=nativeValue117.y;
vec4 nativeValue118=sourceSat(fma((r6).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r3).yyyy));r3.y=nativeValue118.y;
vec4 nativeValue119=fma((r3).yyyy,uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0xbf000000u,0xbf000000u)),uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)));r6.z=nativeValue119.z;
vec4 nativeValue120=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue120.z;
vec4 nativeValue121=vec4(floatBitsToUint((r0).zzzz));r0.z=nativeValue121.z;
vec4 nativeValue122=((r0).zzzz)*(uintBitsToFloat(uvec4(0x30c90fdbu,0x30c90fdbu,0x30c90fdbu,0x30c90fdbu)));r0.z=nativeValue122.z;
vec4 nativeAngle123=(r0).zzzz;
vec4 nativeValue123=sin(nativeAngle123);r7.x=nativeValue123.x;
vec4 nativeValue124=cos(nativeAngle123);r8.x=nativeValue124.x;
vec4 nativeValue125=((r5).xxxx)*((r7).xxxx);r7.y=nativeValue125.y;
vec4 nativeValue126=((r5).xxxx)*((r8).xxxx);r7.z=nativeValue126.z;
vec4 nativeAngle127=(r3).xxxx;
vec4 nativeValue127=sin(nativeAngle127);r3.x=nativeValue127.x;
vec4 nativeValue128=cos(nativeAngle127);r8.x=nativeValue128.x;
vec4 nativeValue129=vec4(dot(((r7).yzyy).xy,((r7).yzyy).xy));r0.z=nativeValue129.z;
vec4 nativeValue130=sqrt((r0).zzzz);r0.z=nativeValue130.z;
vec4 nativeValue131=sourceMax((r0).zzzz,uintBitsToFloat(uvec4(0x38d1b717u,0x38d1b717u,0x38d1b717u,0x38d1b717u)));r0.z=nativeValue131.z;
vec4 nativeValue132=((r7).yyzy)/((r0).zzzz);r3.yz=nativeValue132.yz;
vec4 nativeValue133=((r3).xxxx)*((r3).yyzy);r8.yz=nativeValue133.yz;
vec4 nativeValue134=((r3).wwww)*((r8).xyzx);r3.xyz=nativeValue134.xyz;
vec4 nativeValue135=((C_cb9[int(floatBitsToInt(r0).y)+0]).zxyz)*((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy);r8.xyz=nativeValue135.xyz;
vec4 nativeValue136=fma((C_cb9[int(floatBitsToInt(r0).y)+0]).yzxy,(C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz,-((r8).xyzx));r8.xyz=nativeValue136.xyz;
vec4 nativeValue137=vec4(dot(((C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx).xyz,((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx).xyz));r0.z=nativeValue137.z;
vec4 nativeValue138=-((r0).zzzz);r8.w=nativeValue138.w;
vec4 nativeValue139=(C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx;r9.xyz=nativeValue139.xyz;
vec4 nativeValue140=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r9.w=nativeValue140.w;
vec4 nativeValue141=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r9).xyzw,(r8).xyzw);r8.xyzw=nativeValue141.xyzw;
vec4 nativeValue142=((r8).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz));r9.xyz=nativeValue142.xyz;
vec4 nativeValue143=fma(-((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy),(r8).zxyz,-((r9).xyzx));r9.xyz=nativeValue143.xyz;
vec4 nativeValue144=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r8).xyzx,(r9).xyzx);r8.xyz=nativeValue144.xyz;
vec4 nativeValue145=fma((r8).wwww,-((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx),(r8).xyzx);r8.xyz=nativeValue145.xyz;
vec4 nativeValue146=((C_cb9[int(floatBitsToInt(r0).w)+32]).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz));r9.xyz=nativeValue146.xyz;
vec4 nativeValue147=fma(-((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy),(C_cb9[int(floatBitsToInt(r0).w)+32]).zxyz,-((r9).xyzx));r9.xyz=nativeValue147.xyz;
vec4 nativeValue148=vec4(dot((-((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx)).xyz,((C_cb9[int(floatBitsToInt(r0).w)+32]).xyzx).xyz));r0.z=nativeValue148.z;
vec4 nativeValue149=-((r0).zzzz);r10.w=nativeValue149.w;
vec4 nativeValue150=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(C_cb9[int(floatBitsToInt(r0).w)+32]).xyzx,(r9).xyzx);r10.xyz=nativeValue150.xyz;
vec4 nativeValue151=(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x3f800000u)))*((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzw);r9.xyzw=nativeValue151.xyzw;
vec4 nativeValue152=fma((C_cb9[int(floatBitsToInt(r0).w)+32]).wwww,(r9).xyzw,(r10).xyzw);r9.xyzw=nativeValue152.xyzw;
vec4 nativeValue153=((r5).wyzw)*((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy);r10.xyz=nativeValue153.xyz;
vec4 nativeValue154=fma((r5).zwyz,(C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz,-((r10).xyzx));r10.xyz=nativeValue154.xyz;
vec4 nativeValue155=vec4(dot(((r5).yzwy).xyz,((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx).xyz));r0.z=nativeValue155.z;
vec4 nativeValue156=-((r0).zzzz);r10.w=nativeValue156.w;
vec4 nativeValue157=((r5).yzwy)*((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww);r5.xyz=nativeValue157.xyz;
vec4 nativeValue158=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r5.w=nativeValue158.w;
vec4 nativeValue159=((r5).xyzw)+((r10).xyzw);r5.xyzw=nativeValue159.xyzw;
vec4 nativeValue160=((r5).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz));r10.xyz=nativeValue160.xyz;
vec4 nativeValue161=fma(-((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy),(r5).zxyz,-((r10).xyzx));r10.xyz=nativeValue161.xyz;
vec4 nativeValue162=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r5).xyzx,(r10).xyzx);r5.xyz=nativeValue162.xyz;
vec4 nativeValue163=fma((r5).wwww,-((C_cb9[int(floatBitsToInt(r0).y)+32]).xxyz),(r5).xxyz);r0.yzw=nativeValue163.yzw;
vec4 nativeValue164=((r0).yyzw)+(-((r8).xxyz));r0.yzw=nativeValue164.yzw;
vec4 nativeValue165=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r7.xw=nativeValue165.xw;
vec4 nativeValue166=((r7).zwyz)*(-((r9).yzxy));r5.xyz=nativeValue166.xyz;
vec4 nativeValue167=fma((r7).yzwy,-((r9).zxyz),-((r5).xyzx));r5.xyz=nativeValue167.xyz;
vec4 nativeValue168=vec4(dot(((r7).yzyy).xy,(-((r9).yzyy)).xy));r3.w=nativeValue168.w;
vec4 nativeValue169=-((r3).wwww);r5.w=nativeValue169.w;
vec4 nativeValue170=fma((r9).wwww,(r7).xyzw,(r5).xyzw);r5.xyzw=nativeValue170.xyzw;
vec4 nativeValue171=((r5).yzxy)*((r9).zxyz);r7.xyz=nativeValue171.xyz;
vec4 nativeValue172=fma((r9).yzxy,(r5).zxyz,-((r7).xyzx));r7.xyz=nativeValue172.xyz;
vec4 nativeValue173=fma((r9).wwww,(r5).xyzx,(r7).xyzx);r5.xyz=nativeValue173.xyz;
vec4 nativeValue174=fma((r5).wwww,(r9).xyzx,(r5).xyzx);r5.xyz=nativeValue174.xyz;
vec4 nativeValue175=((r0).yzwy)+((r5).xyzx);r5.xyz=nativeValue175.xyz;
vec4 nativeValue176=((r3).zzxy)*(-((r9).yyzx));r0.yzw=nativeValue176.yzw;
vec4 nativeValue177=fma((r3).yzxy,-((r9).zxyz),-((r0).yzwy));r7.xyz=nativeValue177.xyz;
vec4 nativeValue178=vec4(dot(((r3).xyzx).xyz,(-((r9).xyzx)).xyz));r0.y=nativeValue178.y;
vec4 nativeValue179=-((r0).yyyy);r7.w=nativeValue179.w;
vec4 nativeValue180=((r3).xyzx)*((r9).wwww);r3.xyz=nativeValue180.xyz;
vec4 nativeValue181=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r3.w=nativeValue181.w;
vec4 nativeValue182=((r3).xyzw)+((r7).xyzw);r3.xyzw=nativeValue182.xyzw;
vec4 nativeValue183=((r3).yyzx)*((r9).zzxy);r0.yzw=nativeValue183.yzw;
vec4 nativeValue184=fma((r9).yyzx,(r3).zzxy,-((r0).yyzw));r0.yzw=nativeValue184.yzw;
vec4 nativeValue185=fma((r9).wwww,(r3).xxyz,(r0).yyzw);r0.yzw=nativeValue185.yzw;
vec4 nativeValue186=fma((r3).wwww,(r9).xyzx,(r0).yzwy);r3.xyz=nativeValue186.xyz;
vec4 nativeValue187=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000006u,0x00000006u,0x00000006u,0x00000006u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).xxxx));r0.x=nativeValue187.x;
vec4 nativeValue188=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r3.w=nativeValue188.w;
uint nativeUavAddress189=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress189<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress189]=(r3).xyzw;
vec4 nativeValue190=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r3.xyzw=nativeValue190.xyzw;
vec4 nativeValue191=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r5.w=nativeValue191.w;
uint nativeUavAddress192=(floatBitsToUint((r3).xxxx)).x;
if(nativeUavAddress192<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress192]=(r5).xyzw;
vec4 nativeValue193=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r6.xyw=nativeValue193.xyw;
uint nativeUavAddress194=(floatBitsToUint((r3).yyyy)).x;
if(nativeUavAddress194<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress194]=(r6).xyzw;
uint nativeUavAddress195=(floatBitsToUint((r3).zzzz)).x;
if(nativeUavAddress195<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress195]=(r1).xyzw;
uint nativeUavAddress196=(floatBitsToUint((r3).wwww)).x;
if(nativeUavAddress196<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress196]=(r2).xyzw;
vec4 nativeValue197=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000005u,0x00000005u,0x00000005u,0x00000005u)))));r0.y=nativeValue197.y;
uint nativeUavAddress198=(floatBitsToUint((r0).yyyy)).x;
if(nativeUavAddress198<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress198]=(r4).xyzw;
}
return;
}

void main(){d2SourceCompute();}
