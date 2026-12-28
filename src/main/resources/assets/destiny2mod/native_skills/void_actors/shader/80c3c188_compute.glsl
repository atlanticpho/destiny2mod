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
vec4 r0,r1,r2,r3,r4,r5,r6,r7,r8,r9,r10,r11;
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
vec4 nativeValue24=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue24.z;
vec4 nativeValue25=vec4(floatBitsToUint((r0).zzzz));r2.x=nativeValue25.x;
vec4 nativeValue26=((r2).xxxx)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r2.y=nativeValue26.y;
vec4 nativeValue27=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue27.z;
vec4 nativeValue28=vec4(floatBitsToUint((r0).zzzz));r3.x=nativeValue28.x;
vec4 nativeValue29=((r3).xxxx)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r2.z=nativeValue29.z;
vec4 nativeValue30=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue30.z;
vec4 nativeValue31=vec4(floatBitsToUint((r0).zzzz));r3.x=nativeValue31.x;
vec4 nativeValue32=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue32.z;
vec4 nativeValue33=vec4(floatBitsToUint((r0).zzzz));r3.y=nativeValue33.y;
vec4 nativeValue34=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue34.z;
vec4 nativeValue35=vec4(floatBitsToUint((r0).zzzz));r3.z=nativeValue35.z;
vec4 nativeValue36=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue36.z;
vec4 nativeValue37=vec4(floatBitsToUint((r0).zzzz));r3.w=nativeValue37.w;
vec4 nativeValue38=((r3).yywy)*(uintBitsToFloat(uvec4(0x2f800000u,0x00000000u,0x2f800000u,0x00000000u)));r4.xz=nativeValue38.xz;
vec4 nativeValue39=((r3).xxxx)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r2.w=nativeValue39.w;
vec4 nativeValue40=fma((r3).xxxx,uintBitsToFloat(uvec4(0x2f40547au,0x2fa633beu,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0xbe98cef6u,0x00000000u,0x00000000u)));r5.xy=nativeValue40.xy;
vec4 nativeValue41=uintBitsToFloat(uvec4(greaterThanEqual((r3).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x4f0ba2f0u,0x4f800000u,0x00000000u))))*0xffffffffu);r6.xyz=nativeValue41.xyz;
vec4 nativeValue42=uintBitsToFloat((floatBitsToUint((r6).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r6.xyz=nativeValue42.xyz;
vec4 nativeValue43=((r6).yyyz)+((r6).xxxy);r3.xw=nativeValue43.xw;
vec4 nativeValue44=((r3).xxxw)+(uintBitsToFloat(uvec4(0x358637bdu,0x00000000u,0x00000000u,0x358637bdu)));r3.xw=nativeValue44.xw;
vec4 nativeValue45=((r3).xxxw)*(uintBitsToFloat(uvec4(0x3f000000u,0x00000000u,0x00000000u,0x3f000000u)));r3.xw=nativeValue45.xw;
vec4 nativeValue46=fract((r3).xxxw);r3.xw=nativeValue46.xw;
vec4 nativeValue47=((r5).xxxy)*((r3).xxxw);r3.xw=nativeValue47.xw;
vec4 nativeValue48=((r3).xxxw)*(uintBitsToFloat(uvec4(0x40000000u,0x00000000u,0x00000000u,0x40000000u)));r3.xw=nativeValue48.xw;
vec4 nativeValue49=((r3).wwww)+((r3).xxxx);r3.x=nativeValue49.x;
vec4 nativeValue50=sourceSat(((r3).xxxx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu))));r3.x=nativeValue50.x;
vec4 nativeValue51=fma((r3).xxxx,uintBitsToFloat(uvec4(0x42480000u,0x42480000u,0x42480000u,0x42480000u)),uintBitsToFloat(uvec4(0x41200000u,0x41200000u,0x41200000u,0x41200000u)));r5.x=nativeValue51.x;
vec4 nativeValue52=((r0).wwww)*(uintBitsToFloat(uvec4(0x2f800000u,0x00000000u,0x00000000u,0x300ae45cu)));r3.xw=nativeValue52.xw;
vec4 nativeValue53=fma((r0).wwww,uintBitsToFloat(uvec4(0x2e2e45c3u,0x2e2e45c3u,0x2e2e45c3u,0x2e2e45c3u)),uintBitsToFloat(uvec4(0xbfab9179u,0xbfab9179u,0xbfab9179u,0xbfab9179u)));r0.w=nativeValue53.w;
vec4 nativeValue54=((r3).xxxx)*((r3).xxxx);r6.x=nativeValue54.x;
vec4 nativeValue55=sourceSat(fma((r0).wwww,(r6).xxxx,(r3).wwww));r0.w=nativeValue55.w;
vec4 nativeValue56=((r0).wwww)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r3.w=nativeValue56.w;
vec4 nativeValue57=fma((r3).yyyy,uintBitsToFloat(uvec4(0x2e85b7f1u,0x2e85b7f1u,0x2e85b7f1u,0x2e85b7f1u)),uintBitsToFloat(uvec4(0x3f3d2407u,0x3f3d2407u,0x3f3d2407u,0x3f3d2407u)));r3.y=nativeValue57.y;
vec4 nativeValue58=((r4).xxxx)*((r4).xxxx);r6.x=nativeValue58.x;
vec4 nativeValue59=((r3).yyyy)*((r6).xxxx);r3.y=nativeValue59.y;
vec4 nativeValue60=((r0).wwww)*((r3).yyyy);r0.w=nativeValue60.w;
vec4 nativeValue61=((r0).wwww)*(uintBitsToFloat(uvec4(0x40c00000u,0x40c00000u,0x40c00000u,0x40c00000u)));r0.w=nativeValue61.w;
vec4 nativeValue62=((r3).zzzz)*(uintBitsToFloat(uvec4(0x2f800000u,0x2d8d3e0cu,0x00000000u,0x00000000u)));r6.xy=nativeValue62.xy;
vec4 nativeValue63=fma((r3).zzzz,uintBitsToFloat(uvec4(0x2f7df666u,0x2f7df666u,0x2f7df666u,0x2f7df666u)),uintBitsToFloat(uvec4(0xbd79e27au,0xbd79e27au,0xbd79e27au,0xbd79e27au)));r3.z=nativeValue63.z;
vec4 nativeValue64=((r6).xxxx)*((r6).xxxx);r6.z=nativeValue64.z;
vec4 nativeValue65=fma((r3).zzzz,(r6).zzzz,(r6).yyyy);r3.z=nativeValue65.z;
vec4 nativeValue66=sourceMax((r3).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r3.z=nativeValue66.z;
vec4 nativeValue67=fma((r3).zzzz,uintBitsToFloat(uvec4(0x3f2b851eu,0x3f2b851eu,0x3f2b851eu,0x3f2b851eu)),uintBitsToFloat(uvec4(0x3ea8f5c3u,0x3ea8f5c3u,0x3ea8f5c3u,0x3ea8f5c3u)));r3.z=nativeValue67.z;
vec4 nativeValue68=((r3).zzzz)*(uintBitsToFloat(uvec4(0x3f4ccccdu,0x3f4ccccdu,0x3f4ccccdu,0x3f4ccccdu)));r1.w=nativeValue68.w;
vec4 nativeValue69=(uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)))+((C_cb10[0]).xxxx);r3.z=nativeValue69.z;
vec4 nativeValue70=intBitsToFloat(sourceFtoi((r3).zzzz));r3.z=nativeValue70.z;
vec4 nativeValue71=((C_cb9[int(floatBitsToInt(r3).z)+32]).yyzx)*(-((C_cb9[int(floatBitsToInt(r3).z)+32]).zzxy));r6.yzw=nativeValue71.yzw;
vec4 nativeValue72=fma(-((C_cb9[int(floatBitsToInt(r3).z)+32]).yyzx),(C_cb9[int(floatBitsToInt(r3).z)+32]).zzxy,-((r6).yyzw));r6.yzw=nativeValue72.yzw;
vec4 nativeValue73=vec4(dot((-((C_cb9[int(floatBitsToInt(r3).z)+32]).xyzx)).xyz,((C_cb9[int(floatBitsToInt(r3).z)+32]).xyzx).xyz));r7.x=nativeValue73.x;
vec4 nativeValue74=-((r7).xxxx);r7.w=nativeValue74.w;
vec4 nativeValue75=fma((C_cb9[int(floatBitsToInt(r3).z)+32]).wwww,(C_cb9[int(floatBitsToInt(r3).z)+32]).xyzx,(r6).yzwy);r7.xyz=nativeValue75.xyz;
vec4 nativeValue76=(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x3f800000u)))*((C_cb9[int(floatBitsToInt(r3).z)+32]).xyzw);r8.xyzw=nativeValue76.xyzw;
vec4 nativeValue77=fma((C_cb9[int(floatBitsToInt(r3).z)+32]).wwww,(r8).xyzw,(r7).xyzw);r7.xyzw=nativeValue77.xyzw;
vec4 nativeValue78=((r7).zxyz)*(uintBitsToFloat(uvec4(0x00000000u,0x3ee87171u,0x00000000u,0x3ee87171u)));r8.xyzw=nativeValue78.xyzw;
vec4 nativeValue79=fma(-((r7).yyzx),uintBitsToFloat(uvec4(0x00000000u,0x3ee87171u,0x00000000u,0x00000000u)),(r8).xxyz);r6.yzw=nativeValue79.yzw;
vec4 nativeValue80=-((r8).wwww);r8.w=nativeValue80.w;
vec4 nativeValue81=fma((r7).xyzx,uintBitsToFloat(uvec4(0x3f641901u,0x3f641901u,0x3f641901u,0x00000000u)),(r6).yzwy);r8.xyz=nativeValue81.xyz;
vec4 nativeValue82=fma((r7).wwww,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3ee87171u,0x3f641901u)),(r8).xyzw);r7.xyzw=nativeValue82.xyzw;
vec4 nativeValue83=((r7).yyzx)*((C_cb9[int(floatBitsToInt(r3).z)+32]).zzxy);r6.yzw=nativeValue83.yzw;
vec4 nativeValue84=fma((C_cb9[int(floatBitsToInt(r3).z)+32]).yyzx,(r7).zzxy,-((r6).yyzw));r6.yzw=nativeValue84.yzw;
vec4 nativeValue85=vec4(dot(((C_cb9[int(floatBitsToInt(r3).z)+32]).xyzx).xyz,((r7).xyzx).xyz));r8.x=nativeValue85.x;
vec4 nativeValue86=-((r8).xxxx);r8.w=nativeValue86.w;
vec4 nativeValue87=fma((C_cb9[int(floatBitsToInt(r3).z)+32]).wwww,(r7).xyzx,(r6).yzwy);r8.xyz=nativeValue87.xyz;
vec4 nativeValue88=fma((r7).wwww,(C_cb9[int(floatBitsToInt(r3).z)+32]).xyzw,(r8).xyzw);r7.xyzw=nativeValue88.xyzw;
vec4 nativeValue89=((r3).yyyy)*(uintBitsToFloat(uvec4(0x00000000u,0x40c00000u,0x00000000u,0x00000000u)));r6.yzw=nativeValue89.yzw;
vec4 nativeValue90=(-((r7).zxyx))*((r6).wwyy);r8.xyzw=nativeValue90.xyzw;
vec4 nativeValue91=fma(-((r6).wyww),-((r7).yzxy),(r8).xyzx);r9.xyz=nativeValue91.xyz;
vec4 nativeValue92=-((r8).wwww);r9.w=nativeValue92.w;
vec4 nativeValue93=((r6).yzwy)*((r7).wwww);r8.xyz=nativeValue93.xyz;
vec4 nativeValue94=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r8.w=nativeValue94.w;
vec4 nativeValue95=((r8).xyzw)+((r9).xyzw);r8.xyzw=nativeValue95.xyzw;
vec4 nativeValue96=((r7).zzxy)*((r8).yyzx);r6.yzw=nativeValue96.yzw;
vec4 nativeValue97=fma((r7).yyzx,(r8).zzxy,-((r6).yyzw));r6.yzw=nativeValue97.yzw;
vec4 nativeValue98=fma((r7).wwww,(r8).xxyz,(r6).yyzw);r6.yzw=nativeValue98.yzw;
vec4 nativeValue99=fma((r8).wwww,(r7).xxyz,(r6).yyzw);r6.yzw=nativeValue99.yzw;
vec4 nativeValue100=((r6).yyzw)+((C_cb9[int(floatBitsToInt(r3).z)+0]).xxyz);r6.yzw=nativeValue100.yzw;
vec4 nativeValue101=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue101.z;
vec4 nativeValue102=vec4(floatBitsToUint((r0).zzzz));r3.y=nativeValue102.y;
vec4 nativeValue103=((r3).yyyy)*(uintBitsToFloat(uvec4(0x30c90fdbu,0x30c90fdbu,0x30c90fdbu,0x30c90fdbu)));r3.y=nativeValue103.y;
vec4 nativeAngle104=(r3).yyyy;
vec4 nativeValue104=sin(nativeAngle104);r8.x=nativeValue104.x;
vec4 nativeValue105=cos(nativeAngle104);r9.x=nativeValue105.x;
vec4 nativeValue106=((r0).wwww)*((r8).xxxx);r5.y=nativeValue106.y;
vec4 nativeValue107=((r0).wwww)*((r9).xxxx);r5.z=nativeValue107.z;
vec4 nativeValue108=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue108.z;
vec4 nativeValue109=vec4(floatBitsToUint((r0).zzzz));r0.w=nativeValue109.w;
vec4 nativeValue110=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue110.z;
vec4 nativeValue111=vec4(floatBitsToUint((r0).zzzz));r0.z=nativeValue111.z;
vec4 nativeValue112=((r0).zzzw)*(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x2c8ef998u,0x30c90fdbu)));r0.zw=nativeValue112.zw;
vec4 nativeAngle113=(r0).zzzz;
vec4 nativeValue113=sin(nativeAngle113);r8.x=nativeValue113.x;
vec4 nativeValue114=cos(nativeAngle113);r9.x=nativeValue114.x;
vec4 nativeAngle115=(r0).wwww;
vec4 nativeValue115=sin(nativeAngle115);r10.x=nativeValue115.x;
vec4 nativeValue116=cos(nativeAngle115);r11.x=nativeValue116.x;
vec4 nativeValue117=((r8).xxxx)*((r10).xxxx);r9.y=nativeValue117.y;
vec4 nativeValue118=((r8).xxxx)*((r11).xxxx);r9.z=nativeValue118.z;
vec4 nativeValue119=((r5).xxxx)*((r9).xyzx);r8.xyz=nativeValue119.xyz;
vec4 nativeValue120=vec4(dot(((r5).yzyy).xy,((r5).yzyy).xy));r0.z=nativeValue120.z;
vec4 nativeValue121=inversesqrt((r0).zzzz);r0.z=nativeValue121.z;
vec4 nativeValue122=((r0).zzzz)*((r5).xyzx);r9.xyz=nativeValue122.xyz;
vec4 nativeValue123=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r5.w=nativeValue123.w;
vec4 nativeValue124=fma((r9).xyzx,(r5).wxxw,-((r8).xyzx));r9.xyz=nativeValue124.xyz;
vec4 nativeValue125=fma((r3).wwww,(r9).xxyz,(r8).xxyz);r3.yzw=nativeValue125.yzw;
vec4 nativeValue126=((C_cb9[int(floatBitsToInt(r0).y)+0]).zxyz)*((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy);r8.xyz=nativeValue126.xyz;
vec4 nativeValue127=fma((C_cb9[int(floatBitsToInt(r0).y)+0]).yzxy,(C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz,-((r8).xyzx));r8.xyz=nativeValue127.xyz;
vec4 nativeValue128=vec4(dot(((C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx).xyz,((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx).xyz));r0.z=nativeValue128.z;
vec4 nativeValue129=-((r0).zzzz);r8.w=nativeValue129.w;
vec4 nativeValue130=(C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx;r9.xyz=nativeValue130.xyz;
vec4 nativeValue131=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r9.w=nativeValue131.w;
vec4 nativeValue132=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r9).xyzw,(r8).xyzw);r8.xyzw=nativeValue132.xyzw;
vec4 nativeValue133=((r8).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz));r9.xyz=nativeValue133.xyz;
vec4 nativeValue134=fma(-((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy),(r8).zxyz,-((r9).xyzx));r9.xyz=nativeValue134.xyz;
vec4 nativeValue135=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r8).xyzx,(r9).xyzx);r8.xyz=nativeValue135.xyz;
vec4 nativeValue136=fma((r8).wwww,-((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx),(r8).xyzx);r8.xyz=nativeValue136.xyz;
vec4 nativeValue137=((r7).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz));r9.xyz=nativeValue137.xyz;
vec4 nativeValue138=fma(-((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy),(r7).zxyz,-((r9).xyzx));r9.xyz=nativeValue138.xyz;
vec4 nativeValue139=vec4(dot((-((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx)).xyz,((r7).xyzx).xyz));r0.z=nativeValue139.z;
vec4 nativeValue140=-((r0).zzzz);r10.w=nativeValue140.w;
vec4 nativeValue141=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r7).xyzx,(r9).xyzx);r10.xyz=nativeValue141.xyz;
vec4 nativeValue142=(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x3f800000u)))*((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzw);r9.xyzw=nativeValue142.xyzw;
vec4 nativeValue143=fma((r7).wwww,(r9).xyzw,(r10).xyzw);r7.xyzw=nativeValue143.xyzw;
vec4 nativeValue144=((r6).wyzw)*((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy);r9.xyz=nativeValue144.xyz;
vec4 nativeValue145=fma((r6).zwyz,(C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz,-((r9).xyzx));r9.xyz=nativeValue145.xyz;
vec4 nativeValue146=vec4(dot(((r6).yzwy).xyz,((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx).xyz));r0.z=nativeValue146.z;
vec4 nativeValue147=-((r0).zzzz);r9.w=nativeValue147.w;
vec4 nativeValue148=((r6).yzwy)*((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww);r10.xyz=nativeValue148.xyz;
vec4 nativeValue149=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r10.w=nativeValue149.w;
vec4 nativeValue150=((r9).xyzw)+((r10).xyzw);r9.xyzw=nativeValue150.xyzw;
vec4 nativeValue151=((r9).yyzx)*(-((C_cb9[int(floatBitsToInt(r0).y)+32]).zzxy));r6.yzw=nativeValue151.yzw;
vec4 nativeValue152=fma(-((C_cb9[int(floatBitsToInt(r0).y)+32]).yyzx),(r9).zzxy,-((r6).yyzw));r6.yzw=nativeValue152.yzw;
vec4 nativeValue153=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r9).xxyz,(r6).yyzw);r6.yzw=nativeValue153.yzw;
vec4 nativeValue154=fma((r9).wwww,-((C_cb9[int(floatBitsToInt(r0).y)+32]).xxyz),(r6).yyzw);r6.yzw=nativeValue154.yzw;
vec4 nativeValue155=((r6).yyzw)+(-((r8).xxyz));r6.yzw=nativeValue155.yzw;
vec4 nativeValue156=((r5).zwyz)*(-((r7).yzxy));r8.xyz=nativeValue156.xyz;
vec4 nativeValue157=fma((r5).yzwy,-((r7).zxyz),-((r8).xyzx));r8.xyz=nativeValue157.xyz;
vec4 nativeValue158=vec4(dot(((r5).yzyy).xy,(-((r7).yzyy)).xy));r0.z=nativeValue158.z;
vec4 nativeValue159=-((r0).zzzz);r8.w=nativeValue159.w;
vec4 nativeValue160=fma((r7).wwww,(r5).wyzw,(r8).xyzw);r5.xyzw=nativeValue160.xyzw;
vec4 nativeValue161=((r5).yzxy)*((r7).zxyz);r8.xyz=nativeValue161.xyz;
vec4 nativeValue162=fma((r7).yzxy,(r5).zxyz,-((r8).xyzx));r8.xyz=nativeValue162.xyz;
vec4 nativeValue163=fma((r7).wwww,(r5).xyzx,(r8).xyzx);r5.xyz=nativeValue163.xyz;
vec4 nativeValue164=fma((r5).wwww,(r7).xyzx,(r5).xyzx);r5.xyz=nativeValue164.xyz;
vec4 nativeValue165=((r6).yzwy)+((r5).xyzx);r5.xyz=nativeValue165.xyz;
vec4 nativeValue166=((r3).wwyz)*(-((r7).yyzx));r6.yzw=nativeValue166.yzw;
vec4 nativeValue167=fma((r3).zwyz,-((r7).zxyz),-((r6).yzwy));r8.xyz=nativeValue167.xyz;
vec4 nativeValue168=vec4(dot(((r3).yzwy).xyz,(-((r7).xyzx)).xyz));r0.z=nativeValue168.z;
vec4 nativeValue169=-((r0).zzzz);r8.w=nativeValue169.w;
vec4 nativeValue170=((r3).yzwy)*((r7).wwww);r9.xyz=nativeValue170.xyz;
vec4 nativeValue171=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r9.w=nativeValue171.w;
vec4 nativeValue172=((r8).xyzw)+((r9).xyzw);r8.xyzw=nativeValue172.xyzw;
vec4 nativeValue173=((r7).zzxy)*((r8).yyzx);r3.yzw=nativeValue173.yzw;
vec4 nativeValue174=fma((r7).yyzx,(r8).zzxy,-((r3).yyzw));r3.yzw=nativeValue174.yzw;
vec4 nativeValue175=fma((r7).wwww,(r8).xxyz,(r3).yyzw);r3.yzw=nativeValue175.yzw;
vec4 nativeValue176=fma((r8).wwww,(r7).xyzx,(r3).yzwy);r7.xyz=nativeValue176.xyz;
vec4 nativeValue177=((r5).zzxy)*(-((C_cb9[int(floatBitsToInt(r0).y)+32]).yyzx));r3.yzw=nativeValue177.yzw;
vec4 nativeValue178=fma((r5).yzxy,-((C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz),-((r3).yzwy));r8.xyz=nativeValue178.xyz;
vec4 nativeValue179=vec4(dot(((r5).xyzx).xyz,(-((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx)).xyz));r0.z=nativeValue179.z;
vec4 nativeValue180=-((r0).zzzz);r8.w=nativeValue180.w;
vec4 nativeValue181=((r5).xyzx)*((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww);r9.xyz=nativeValue181.xyz;
vec4 nativeValue182=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r9.w=nativeValue182.w;
vec4 nativeValue183=((r8).xyzw)+((r9).xyzw);r8.xyzw=nativeValue183.xyzw;
vec4 nativeValue184=((r8).yyzx)*((C_cb9[int(floatBitsToInt(r0).y)+32]).zzxy);r3.yzw=nativeValue184.yzw;
vec4 nativeValue185=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).yyzx,(r8).zzxy,-((r3).yyzw));r3.yzw=nativeValue185.yzw;
vec4 nativeValue186=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r8).xxyz,(r3).yyzw);r3.yzw=nativeValue186.yzw;
vec4 nativeValue187=fma((r8).wwww,(C_cb9[int(floatBitsToInt(r0).y)+32]).xxyz,(r3).yyzw);r3.yzw=nativeValue187.yzw;
vec4 nativeValue188=((r3).yyzw)+((C_cb9[int(floatBitsToInt(r0).y)+0]).xxyz);r0.yzw=nativeValue188.yzw;
vec4 nativeValue189=((r0).yyzw)+(-((C_cb12[7]).xxyz));r0.yzw=nativeValue189.yzw;
vec4 nativeValue190=vec4(dot(((r0).yzwy).xyz,((r0).yzwy).xyz));r0.y=nativeValue190.y;
vec4 nativeValue191=sqrt((r0).yyyy);r7.w=nativeValue191.w;
vec4 nativeValue192=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000005u,0x00000005u,0x00000005u,0x00000005u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).xxxx));r0.x=nativeValue192.x;
uint nativeUavAddress193=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress193<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress193]=(r7).xyzw;
vec4 nativeValue194=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r7.xyzw=nativeValue194.xyzw;
vec4 nativeValue195=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r5.w=nativeValue195.w;
uint nativeUavAddress196=(floatBitsToUint((r7).xxxx)).x;
if(nativeUavAddress196<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress196]=(r5).xyzw;
vec4 nativeValue197=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.xy=nativeValue197.xy;
uint nativeUavAddress198=(floatBitsToUint((r7).yyyy)).x;
if(nativeUavAddress198<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress198]=(r1).xyzw;
vec4 nativeValue199=(r3).xxxx;r2.x=nativeValue199.x;
uint nativeUavAddress200=(floatBitsToUint((r7).zzzz)).x;
if(nativeUavAddress200<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress200]=(r2).xyzw;
vec4 nativeValue201=(r6).xxxx;r4.y=nativeValue201.y;
vec4 nativeValue202=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r4.w=nativeValue202.w;
uint nativeUavAddress203=(floatBitsToUint((r7).wwww)).x;
if(nativeUavAddress203<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress203]=(r4).xyzw;
}
return;
}

void main(){d2SourceCompute();}
