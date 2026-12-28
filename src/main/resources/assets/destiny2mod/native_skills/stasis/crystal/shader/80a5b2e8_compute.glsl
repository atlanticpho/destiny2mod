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
vec4 nativeValue32=((r2).xyxw)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x303a0be9u,0x2f800000u)));r3.xyzw=nativeValue32.xyzw;
vec4 nativeValue33=fma((r2).xxxx,uintBitsToFloat(uvec4(0x2f84362au,0xb116aaaau,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0xc03c26fau,0x4116aaaau,0x00000000u,0x00000000u)));r4.xy=nativeValue33.xy;
vec4 nativeValue34=((r3).xxxx)*((r3).xxxx);r2.w=nativeValue34.w;
vec4 nativeValue35=sourceSat(fma((r4).xxxx,(r2).wwww,(r3).zzzz));r2.w=nativeValue35.w;
vec4 nativeValue36=(-((r2).wwww))+(uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)));r2.w=nativeValue36.w;
vec4 nativeValue37=fma((r2).xxxx,uintBitsToFloat(uvec4(0x30c78787u,0x303c0000u,0x00000000u,0xb0167c89u)),uintBitsToFloat(uvec4(0x00000000u,0x3e8f850eu,0x3f800000u,0x40319e06u)));r5.xyzw=nativeValue37.xyzw;
vec4 nativeValue38=uintBitsToFloat(uvec4(greaterThanEqual((r2).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x4dae147bu,0x4e7ae148u,0x4f4147aeu))))*0xffffffffu);r6.xyzw=nativeValue38.xyzw;
vec4 nativeValue39=uintBitsToFloat((floatBitsToUint((r6).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r6.xyzw=nativeValue39.xyzw;
vec4 nativeValue40=uintBitsToFloat(uvec4(greaterThanEqual((r2).xxxx,uintBitsToFloat(uvec4(0x4f70a3d7u,0x4f70a3d7u,0x4f70a3d7u,0x4f70a3d7u))))*0xffffffffu);r4.x=nativeValue40.x;
vec4 nativeValue41=((r6).yzwy)+((r6).xyzx);r6.xyz=nativeValue41.xyz;
vec4 nativeValue42=((r6).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r6.xyz=nativeValue42.xyz;
vec4 nativeValue43=((r6).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r6.xyz=nativeValue43.xyz;
vec4 nativeValue44=fract((r6).xyzx);r6.xyz=nativeValue44.xyz;
vec4 nativeValue45=((r5).xyzx)*((r6).xyzx);r5.xyz=nativeValue45.xyz;
vec4 nativeValue46=mix(uintBitsToFloat(uvec4(0x350637bdu,0x350637bdu,0x350637bdu,0x350637bdu)),uintBitsToFloat(uvec4(0x3f000008u,0x3f000008u,0x3f000008u,0x3f000008u)),notEqual(floatBitsToUint((r4).xxxx),uvec4(0u)));r4.z=nativeValue46.z;
vec4 nativeValue47=uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u));r4.w=nativeValue47.w;
vec4 nativeValue48=((r5).xyxx)*((r4).wwww);r5.xy=nativeValue48.xy;
vec4 nativeValue49=vec4(dot(((r4).zzzz).xy,((r4).yyyy).xy));r4.y=nativeValue49.y;
vec4 nativeValue50=((r5).yyyy)+((r5).xxxx);r4.z=nativeValue50.z;
vec4 nativeValue51=fma((r4).wwww,(r5).zzzz,(r4).zzzz);r4.z=nativeValue51.z;
vec4 nativeValue52=fma((r5).wwww,(r6).wwww,(r4).zzzz);r4.z=nativeValue52.z;
vec4 nativeValue53=mix((r4).zzzz,(r4).yyyy,notEqual(floatBitsToUint((r4).xxxx),uvec4(0u)));r4.x=nativeValue53.x;
vec4 nativeValue54=sourceMin((r4).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r4.x=nativeValue54.x;
vec4 nativeValue55=fma((r4).xxxx,uintBitsToFloat(uvec4(0x3f7eb852u,0x3f7eb852u,0x3f7eb852u,0x3f7eb852u)),uintBitsToFloat(uvec4(0x3ba3d70au,0x3ba3d70au,0x3ba3d70au,0x3ba3d70au)));r4.x=nativeValue55.x;
vec4 nativeValue56=fma((r2).yyyy,uintBitsToFloat(uvec4(0x2f4ccccdu,0x2f4ccccdu,0x2f4ccccdu,0x2f4ccccdu)),uintBitsToFloat(uvec4(0x3e4ccccdu,0x3e4ccccdu,0x3e4ccccdu,0x3e4ccccdu)));r2.y=nativeValue56.y;
vec4 nativeValue57=((r2).yyyy)*((r4).xxxx);r2.y=nativeValue57.y;
vec4 nativeValue58=((r2).zzzz)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r3.z=nativeValue58.z;
vec4 nativeValue59=fma((r2).zzzz,uintBitsToFloat(uvec4(0x2e7ef49du,0x308b0df8u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0xc0561befu,0x00000000u,0x00000000u)));r4.xy=nativeValue59.xy;
vec4 nativeValue60=uintBitsToFloat(uvec4(greaterThanEqual((r2).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x4f511117u,0x4f800000u,0x00000000u))))*0xffffffffu);r5.xyz=nativeValue60.xyz;
vec4 nativeValue61=uintBitsToFloat((floatBitsToUint((r5).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r5.xyz=nativeValue61.xyz;
vec4 nativeValue62=((r5).yyyz)+((r5).xxxy);r4.zw=nativeValue62.zw;
vec4 nativeValue63=((r4).zzzw)+(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x358637bdu,0x358637bdu)));r4.zw=nativeValue63.zw;
vec4 nativeValue64=((r4).zzzw)*(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f000000u,0x3f000000u)));r4.zw=nativeValue64.zw;
vec4 nativeValue65=fract((r4).zzzw);r4.zw=nativeValue65.zw;
vec4 nativeValue66=((r4).xyxx)*((r4).zwzz);r4.xy=nativeValue66.xy;
vec4 nativeValue67=((r4).xyxx)*(uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x00000000u,0x00000000u)));r4.xy=nativeValue67.xy;
vec4 nativeValue68=((r4).yyyy)+((r4).xxxx);r2.z=nativeValue68.z;
vec4 nativeValue69=sourceSat(((r2).zzzz)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu))));r2.z=nativeValue69.z;
vec4 nativeValue70=fma((r2).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.z=nativeValue70.z;
vec4 nativeValue71=(uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)))+((C_cb10[0]).xxxx);r2.z=nativeValue71.z;
vec4 nativeValue72=intBitsToFloat(sourceFtoi((r2).zzzz));r2.z=nativeValue72.z;
vec4 nativeValue73=((r2).xxxx)*(uintBitsToFloat(uvec4(0x30400000u,0x00000000u,0x00000000u,0x00000000u)));r4.xyz=nativeValue73.xyz;
vec4 nativeValue74=((r4).zzxx)*(-((C_cb9[int(floatBitsToInt(r2).z)+32]).zxyx));r5.xyzw=nativeValue74.xyzw;
vec4 nativeValue75=fma(-((r4).zxzz),-((C_cb9[int(floatBitsToInt(r2).z)+32]).yzxy),(r5).xyzx);r6.xyz=nativeValue75.xyz;
vec4 nativeValue76=-((r5).wwww);r6.w=nativeValue76.w;
vec4 nativeValue77=((r4).xyzx)*((C_cb9[int(floatBitsToInt(r2).z)+32]).wwww);r4.xyz=nativeValue77.xyz;
vec4 nativeValue78=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r4.w=nativeValue78.w;
vec4 nativeValue79=((r4).xyzw)+((r6).xyzw);r4.xyzw=nativeValue79.xyzw;
vec4 nativeValue80=((r4).yzxy)*((C_cb9[int(floatBitsToInt(r2).z)+32]).zxyz);r5.xyz=nativeValue80.xyz;
vec4 nativeValue81=fma((C_cb9[int(floatBitsToInt(r2).z)+32]).yzxy,(r4).zxyz,-((r5).xyzx));r5.xyz=nativeValue81.xyz;
vec4 nativeValue82=fma((C_cb9[int(floatBitsToInt(r2).z)+32]).wwww,(r4).xyzx,(r5).xyzx);r4.xyz=nativeValue82.xyz;
vec4 nativeValue83=fma((r4).wwww,(C_cb9[int(floatBitsToInt(r2).z)+32]).xyzx,(r4).xyzx);r4.xyz=nativeValue83.xyz;
vec4 nativeValue84=((r4).xyzx)+((C_cb9[int(floatBitsToInt(r2).z)+0]).xyzx);r4.xyz=nativeValue84.xyz;
vec4 nativeValue85=((r0).wwww)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r1.w=nativeValue85.w;
vec4 nativeValue86=fma((r0).wwww,uintBitsToFloat(uvec4(0x2ea50657u,0x3048420fu,0x2f129931u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0xbf90e6c9u,0x3edacd9fu,0x00000000u)));r5.xyz=nativeValue86.xyz;
vec4 nativeValue87=uintBitsToFloat(uvec4(greaterThanEqual((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x4ece81aau,0x4f1c28f6u,0x4f800000u))))*0xffffffffu);r6.xyzw=nativeValue87.xyzw;
vec4 nativeValue88=uintBitsToFloat((floatBitsToUint((r6).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r6.xyzw=nativeValue88.xyzw;
vec4 nativeValue89=((r6).yzwy)+((r6).xyzx);r6.xyz=nativeValue89.xyz;
vec4 nativeValue90=((r6).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r6.xyz=nativeValue90.xyz;
vec4 nativeValue91=((r6).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r6.xyz=nativeValue91.xyz;
vec4 nativeValue92=fract((r6).xyzx);r6.xyz=nativeValue92.xyz;
vec4 nativeValue93=((r5).xyzx)*((r6).xyzx);r5.xyz=nativeValue93.xyz;
vec4 nativeValue94=((r5).xyxx)+((r5).xyxx);r5.xy=nativeValue94.xy;
vec4 nativeValue95=((r5).yyyy)+((r5).xxxx);r0.w=nativeValue95.w;
vec4 nativeValue96=sourceSat(fma((r5).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r0).wwww));r0.w=nativeValue96.w;
vec4 nativeValue97=fma((r0).wwww,uintBitsToFloat(uvec4(0x40c00000u,0x40c00000u,0x40c00000u,0x40c00000u)),uintBitsToFloat(uvec4(0xc0400000u,0xc0400000u,0xc0400000u,0xc0400000u)));r5.w=nativeValue97.w;
vec4 nativeValue98=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue98.z;
vec4 nativeValue99=vec4(floatBitsToUint((r0).zzzz));r0.w=nativeValue99.w;
vec4 nativeValue100=((r0).wwww)*(uintBitsToFloat(uvec4(0x30c90fdbu,0x30c90fdbu,0x30c90fdbu,0x30c90fdbu)));r0.w=nativeValue100.w;
vec4 nativeAngle101=(r0).wwww;
vec4 nativeValue101=sin(nativeAngle101);r2.x=nativeValue101.x;
vec4 nativeValue102=cos(nativeAngle101);r6.x=nativeValue102.x;
vec4 nativeValue103=((r2).yyyy)*((r2).xxxx);r7.y=nativeValue103.y;
vec4 nativeValue104=((r2).yyyy)*((r6).xxxx);r7.z=nativeValue104.z;
vec4 nativeValue105=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue105.z;
vec4 nativeValue106=vec4(floatBitsToUint((r0).zzzz));r0.w=nativeValue106.w;
vec4 nativeValue107=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue107.z;
vec4 nativeValue108=vec4(floatBitsToUint((r0).zzzz));r0.z=nativeValue108.z;
vec4 nativeValue109=((r0).zzzw)*(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x30490fdcu,0x30c90fdbu)));r0.zw=nativeValue109.zw;
vec4 nativeAngle110=(r0).zzzz;
vec4 nativeValue110=sin(nativeAngle110);r2.x=nativeValue110.x;
vec4 nativeValue111=cos(nativeAngle110);r6.x=nativeValue111.x;
vec4 nativeAngle112=(r0).wwww;
vec4 nativeValue112=sin(nativeAngle112);r8.x=nativeValue112.x;
vec4 nativeValue113=cos(nativeAngle112);r9.x=nativeValue113.x;
vec4 nativeValue114=((r2).xxxx)*((r8).xxxx);r6.y=nativeValue114.y;
vec4 nativeValue115=((r2).xxxx)*((r9).xxxx);r6.z=nativeValue115.z;
vec4 nativeValue116=((r2).wwww)*((r6).xyxz);r2.xyw=nativeValue116.xyw;
vec4 nativeValue117=((C_cb9[int(floatBitsToInt(r0).y)+0]).zxyz)*((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy);r6.xyz=nativeValue117.xyz;
vec4 nativeValue118=fma((C_cb9[int(floatBitsToInt(r0).y)+0]).yzxy,(C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz,-((r6).xyzx));r6.xyz=nativeValue118.xyz;
vec4 nativeValue119=vec4(dot(((C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx).xyz,((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx).xyz));r0.z=nativeValue119.z;
vec4 nativeValue120=-((r0).zzzz);r6.w=nativeValue120.w;
vec4 nativeValue121=(C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx;r8.xyz=nativeValue121.xyz;
vec4 nativeValue122=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r8.w=nativeValue122.w;
vec4 nativeValue123=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r8).xyzw,(r6).xyzw);r6.xyzw=nativeValue123.xyzw;
vec4 nativeValue124=((r6).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz));r8.xyz=nativeValue124.xyz;
vec4 nativeValue125=fma(-((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy),(r6).zxyz,-((r8).xyzx));r8.xyz=nativeValue125.xyz;
vec4 nativeValue126=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r6).xyzx,(r8).xyzx);r6.xyz=nativeValue126.xyz;
vec4 nativeValue127=fma((r6).wwww,-((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx),(r6).xyzx);r6.xyz=nativeValue127.xyz;
vec4 nativeValue128=((C_cb9[int(floatBitsToInt(r2).z)+32]).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz));r8.xyz=nativeValue128.xyz;
vec4 nativeValue129=fma(-((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy),(C_cb9[int(floatBitsToInt(r2).z)+32]).zxyz,-((r8).xyzx));r8.xyz=nativeValue129.xyz;
vec4 nativeValue130=vec4(dot((-((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx)).xyz,((C_cb9[int(floatBitsToInt(r2).z)+32]).xyzx).xyz));r0.z=nativeValue130.z;
vec4 nativeValue131=-((r0).zzzz);r9.w=nativeValue131.w;
vec4 nativeValue132=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(C_cb9[int(floatBitsToInt(r2).z)+32]).xyzx,(r8).xyzx);r9.xyz=nativeValue132.xyz;
vec4 nativeValue133=(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x3f800000u)))*((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzw);r8.xyzw=nativeValue133.xyzw;
vec4 nativeValue134=fma((C_cb9[int(floatBitsToInt(r2).z)+32]).wwww,(r8).xyzw,(r9).xyzw);r8.xyzw=nativeValue134.xyzw;
vec4 nativeValue135=((r4).zxyz)*((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy);r9.xyz=nativeValue135.xyz;
vec4 nativeValue136=fma((r4).yzxy,(C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz,-((r9).xyzx));r9.xyz=nativeValue136.xyz;
vec4 nativeValue137=vec4(dot(((r4).xyzx).xyz,((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx).xyz));r0.z=nativeValue137.z;
vec4 nativeValue138=-((r0).zzzz);r9.w=nativeValue138.w;
vec4 nativeValue139=((r4).xyzx)*((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww);r4.xyz=nativeValue139.xyz;
vec4 nativeValue140=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r4.w=nativeValue140.w;
vec4 nativeValue141=((r4).xyzw)+((r9).xyzw);r4.xyzw=nativeValue141.xyzw;
vec4 nativeValue142=((r4).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz));r9.xyz=nativeValue142.xyz;
vec4 nativeValue143=fma(-((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy),(r4).zxyz,-((r9).xyzx));r9.xyz=nativeValue143.xyz;
vec4 nativeValue144=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r4).xyzx,(r9).xyzx);r4.xyz=nativeValue144.xyz;
vec4 nativeValue145=fma((r4).wwww,-((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx),(r4).xyzx);r4.xyz=nativeValue145.xyz;
vec4 nativeValue146=((r4).xyzx)+(-((r6).xyzx));r4.xyz=nativeValue146.xyz;
vec4 nativeValue147=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r7.xw=nativeValue147.xw;
vec4 nativeValue148=((r7).zwyz)*(-((r8).yzxy));r6.xyz=nativeValue148.xyz;
vec4 nativeValue149=fma((r7).yzwy,-((r8).zxyz),-((r6).xyzx));r6.xyz=nativeValue149.xyz;
vec4 nativeValue150=vec4(dot(((r7).yzyy).xy,(-((r8).yzyy)).xy));r0.z=nativeValue150.z;
vec4 nativeValue151=-((r0).zzzz);r6.w=nativeValue151.w;
vec4 nativeValue152=fma((r8).wwww,(r7).xyzw,(r6).xyzw);r6.xyzw=nativeValue152.xyzw;
vec4 nativeValue153=((r6).yzxy)*((r8).zxyz);r7.xyz=nativeValue153.xyz;
vec4 nativeValue154=fma((r8).yzxy,(r6).zxyz,-((r7).xyzx));r7.xyz=nativeValue154.xyz;
vec4 nativeValue155=fma((r8).wwww,(r6).xyzx,(r7).xyzx);r6.xyz=nativeValue155.xyz;
vec4 nativeValue156=fma((r6).wwww,(r8).xyzx,(r6).xyzx);r6.xyz=nativeValue156.xyz;
vec4 nativeValue157=((r4).xyzx)+((r6).xyzx);r4.xyz=nativeValue157.xyz;
vec4 nativeValue158=((r2).wxyw)*(-((r8).yzxy));r6.xyz=nativeValue158.xyz;
vec4 nativeValue159=fma((r2).ywxy,-((r8).zxyz),-((r6).xyzx));r6.xyz=nativeValue159.xyz;
vec4 nativeValue160=vec4(dot(((r2).xywx).xyz,(-((r8).xyzx)).xyz));r0.z=nativeValue160.z;
vec4 nativeValue161=-((r0).zzzz);r6.w=nativeValue161.w;
vec4 nativeValue162=((r2).xywx)*((r8).wwww);r2.xyz=nativeValue162.xyz;
vec4 nativeValue163=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.w=nativeValue163.w;
vec4 nativeValue164=((r2).xyzw)+((r6).xyzw);r2.xyzw=nativeValue164.xyzw;
vec4 nativeValue165=((r2).yzxy)*((r8).zxyz);r6.xyz=nativeValue165.xyz;
vec4 nativeValue166=fma((r8).yzxy,(r2).zxyz,-((r6).xyzx));r6.xyz=nativeValue166.xyz;
vec4 nativeValue167=fma((r8).wwww,(r2).xyzx,(r6).xyzx);r2.xyz=nativeValue167.xyz;
vec4 nativeValue168=fma((r2).wwww,(r8).xyzx,(r2).xyzx);r2.xyz=nativeValue168.xyz;
vec4 nativeValue169=((r4).zxyz)*(-((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy));r6.xyz=nativeValue169.xyz;
vec4 nativeValue170=fma((r4).yzxy,-((C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz),-((r6).xyzx));r6.xyz=nativeValue170.xyz;
vec4 nativeValue171=vec4(dot(((r4).xyzx).xyz,(-((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx)).xyz));r0.z=nativeValue171.z;
vec4 nativeValue172=-((r0).zzzz);r6.w=nativeValue172.w;
vec4 nativeValue173=((r4).xyzx)*((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww);r7.xyz=nativeValue173.xyz;
vec4 nativeValue174=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r7.w=nativeValue174.w;
vec4 nativeValue175=((r6).xyzw)+((r7).xyzw);r6.xyzw=nativeValue175.xyzw;
vec4 nativeValue176=((r6).yzxy)*((C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz);r7.xyz=nativeValue176.xyz;
vec4 nativeValue177=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy,(r6).zxyz,-((r7).xyzx));r7.xyz=nativeValue177.xyz;
vec4 nativeValue178=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r6).xyzx,(r7).xyzx);r6.xyz=nativeValue178.xyz;
vec4 nativeValue179=fma((r6).wwww,(C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx,(r6).xyzx);r6.xyz=nativeValue179.xyz;
vec4 nativeValue180=((r6).xxyz)+((C_cb9[int(floatBitsToInt(r0).y)+0]).xxyz);r0.yzw=nativeValue180.yzw;
vec4 nativeValue181=((r0).yyzw)+(-((C_cb12[7]).xxyz));r0.yzw=nativeValue181.yzw;
vec4 nativeValue182=vec4(dot(((r0).yzwy).xyz,((r0).yzwy).xyz));r0.y=nativeValue182.y;
vec4 nativeValue183=sqrt((r0).yyyy);r5.y=nativeValue183.y;
vec4 nativeValue184=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000005u,0x00000005u,0x00000005u,0x00000005u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).xxxx));r0.x=nativeValue184.x;
vec4 nativeValue185=uintBitsToFloat(uvec4(0x47c35000u,0x47c35000u,0x47c35000u,0x47c35000u));r2.w=nativeValue185.w;
uint nativeUavAddress186=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress186<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress186]=(r2).xyzw;
vec4 nativeValue187=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r2.xyzw=nativeValue187.xyzw;
vec4 nativeValue188=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r4.w=nativeValue188.w;
uint nativeUavAddress189=(floatBitsToUint((r2).xxxx)).x;
if(nativeUavAddress189<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress189]=(r4).xyzw;
vec4 nativeValue190=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r5.xz=nativeValue190.xz;
uint nativeUavAddress191=(floatBitsToUint((r2).yyyy)).x;
if(nativeUavAddress191<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress191]=(r5).xyzw;
vec4 nativeValue192=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.x=nativeValue192.x;
uint nativeUavAddress193=(floatBitsToUint((r2).zzzz)).x;
if(nativeUavAddress193<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress193]=(r1).xyzw;
uint nativeUavAddress194=(floatBitsToUint((r2).wwww)).x;
if(nativeUavAddress194<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress194]=(r3).xyzw;
}
return;
}

void main(){d2SourceCompute();}
