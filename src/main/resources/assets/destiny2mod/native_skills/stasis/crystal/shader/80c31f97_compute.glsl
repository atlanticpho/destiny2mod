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
vec4 nativeValue10=((r0).zzzz)+((C_cb0[19]).xxxx);r1.w=nativeValue10.w;
vec4 nativeValue11=((r1).wwww)+((C_cb0[21]).xxxx);r0.z=nativeValue11.z;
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
vec4 nativeValue27=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue27.z;
vec4 nativeValue28=vec4(floatBitsToUint((r0).zzzz));r3.x=nativeValue28.x;
vec4 nativeValue29=((r3).xxxx)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r2.w=nativeValue29.w;
vec4 nativeValue30=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue30.z;
vec4 nativeValue31=vec4(floatBitsToUint((r0).zzzz));r3.x=nativeValue31.x;
vec4 nativeValue32=((r3).xxxx)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r3.x=nativeValue32.x;
vec4 nativeValue33=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue33.z;
vec4 nativeValue34=vec4(floatBitsToUint((r0).zzzz));r4.x=nativeValue34.x;
vec4 nativeValue35=((r4).xxxx)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r3.y=nativeValue35.y;
vec4 nativeValue36=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue36.z;
vec4 nativeValue37=vec4(floatBitsToUint((r0).zzzz));r4.x=nativeValue37.x;
vec4 nativeValue38=((r4).xxxx)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r3.z=nativeValue38.z;
vec4 nativeValue39=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue39.z;
vec4 nativeValue40=vec4(floatBitsToUint((r0).zzzz));r4.x=nativeValue40.x;
vec4 nativeValue41=((r4).xxxx)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r3.w=nativeValue41.w;
vec4 nativeValue42=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue42.z;
vec4 nativeValue43=vec4(floatBitsToUint((r0).zzzz));r4.x=nativeValue43.x;
vec4 nativeValue44=((r4).xxxx)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r4.x=nativeValue44.x;
vec4 nativeValue45=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue45.z;
vec4 nativeValue46=vec4(floatBitsToUint((r0).zzzz));r5.x=nativeValue46.x;
vec4 nativeValue47=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue47.z;
vec4 nativeValue48=vec4(floatBitsToUint((r0).zzzz));r5.y=nativeValue48.y;
vec4 nativeValue49=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue49.z;
vec4 nativeValue50=vec4(floatBitsToUint((r0).zzzz));r5.z=nativeValue50.z;
vec4 nativeValue51=((r5).xxyz)*(uintBitsToFloat(uvec4(0x00000000u,0x2f800000u,0x2f800000u,0x2f800000u)));r4.yzw=nativeValue51.yzw;
vec4 nativeValue52=((r0).wwww)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r2.z=nativeValue52.z;
vec4 nativeValue53=fma((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0xb1700000u,0x2ca3d70au)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x42be0000u,0xbc23d70au)));r5.zw=nativeValue53.zw;
vec4 nativeValue54=fma((r0).wwww,uintBitsToFloat(uvec4(0x2f82192au,0x2f205a0cu,0x2fd80000u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0x3df39f34u,0xbf300000u,0x00000000u)));r6.xyz=nativeValue54.xyz;
vec4 nativeValue55=uintBitsToFloat(uvec4(greaterThanEqual((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x4e9c28f6u,0x4f428f5cu,0x4f800000u))))*0xffffffffu);r7.xyzw=nativeValue55.xyzw;
vec4 nativeValue56=uintBitsToFloat((floatBitsToUint((r7).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r7.xyzw=nativeValue56.xyzw;
vec4 nativeValue57=((r7).yzwy)+((r7).xyzx);r7.xyz=nativeValue57.xyz;
vec4 nativeValue58=((r7).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r7.xyz=nativeValue58.xyz;
vec4 nativeValue59=((r7).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r7.xyz=nativeValue59.xyz;
vec4 nativeValue60=fract((r7).xyzx);r7.xyz=nativeValue60.xyz;
vec4 nativeValue61=((r6).xyzx)*((r7).xyzx);r6.xyz=nativeValue61.xyz;
vec4 nativeValue62=((r6).xyxx)+((r6).xyxx);r6.xy=nativeValue62.xy;
vec4 nativeValue63=((r6).yyyy)+((r6).xxxx);r6.x=nativeValue63.x;
vec4 nativeValue64=sourceSat(fma((r6).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r6).xxxx));r6.x=nativeValue64.x;
vec4 nativeValue65=fma((r6).xxxx,uintBitsToFloat(uvec4(0x40bccccdu,0x40bccccdu,0x40bccccdu,0x40bccccdu)),uintBitsToFloat(uvec4(0x3dcccccdu,0x3dcccccdu,0x3dcccccdu,0x3dcccccdu)));r6.x=nativeValue65.x;
vec4 nativeValue66=fma((r5).yyyy,uintBitsToFloat(uvec4(0x30000000u,0x30000000u,0x30000000u,0x30000000u)),uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r2.x=nativeValue66.x;
vec4 nativeValue67=(uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)))+((C_cb10[0]).xxxx);r5.y=nativeValue67.y;
vec4 nativeValue68=intBitsToFloat(sourceFtoi((r5).yyyy));r5.y=nativeValue68.y;
vec4 nativeValue69=((r5).zzzw)*(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3c8ef998u,0x40490fdau)));r5.zw=nativeValue69.zw;
vec4 nativeAngle70=(r5).wwww;
vec4 nativeValue70=sin(nativeAngle70);r7.x=nativeValue70.x;
vec4 nativeValue71=cos(nativeAngle70);r8.x=nativeValue71.x;
vec4 nativeValue72=((r7).xxxx)*(uintBitsToFloat(uvec4(0x00000000u,0x3f800000u,0x00000000u,0x00000000u)));r7.xyz=nativeValue72.xyz;
vec4 nativeValue73=((C_cb9[int(floatBitsToInt(r5).y)+32]).yyzx)*(-((C_cb9[int(floatBitsToInt(r5).y)+32]).zzxy));r6.yzw=nativeValue73.yzw;
vec4 nativeValue74=fma(-((C_cb9[int(floatBitsToInt(r5).y)+32]).yyzx),(C_cb9[int(floatBitsToInt(r5).y)+32]).zzxy,-((r6).yyzw));r6.yzw=nativeValue74.yzw;
vec4 nativeValue75=vec4(dot((-((C_cb9[int(floatBitsToInt(r5).y)+32]).xyzx)).xyz,((C_cb9[int(floatBitsToInt(r5).y)+32]).xyzx).xyz));r5.w=nativeValue75.w;
vec4 nativeValue76=-((r5).wwww);r9.w=nativeValue76.w;
vec4 nativeValue77=fma((C_cb9[int(floatBitsToInt(r5).y)+32]).wwww,(C_cb9[int(floatBitsToInt(r5).y)+32]).xyzx,(r6).yzwy);r9.xyz=nativeValue77.xyz;
vec4 nativeValue78=(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x3f800000u)))*((C_cb9[int(floatBitsToInt(r5).y)+32]).xyzw);r10.xyzw=nativeValue78.xyzw;
vec4 nativeValue79=fma((C_cb9[int(floatBitsToInt(r5).y)+32]).wwww,(r10).xyzw,(r9).xyzw);r9.xyzw=nativeValue79.xyzw;
vec4 nativeValue80=((r7).yzzy)*((r9).zxyy);r10.xyzw=nativeValue80.xyzw;
vec4 nativeValue81=fma(-((r7).zzzy),(r9).yyzx,(r10).xxyz);r6.yzw=nativeValue81.yzw;
vec4 nativeValue82=-((r10).wwww);r10.w=nativeValue82.w;
vec4 nativeValue83=fma((r8).xxxx,(r9).xyzx,(r6).yzwy);r10.xyz=nativeValue83.xyz;
vec4 nativeValue84=(r8).xxxx;r7.w=nativeValue84.w;
vec4 nativeValue85=fma((r9).wwww,(r7).xyzw,(r10).xyzw);r7.xyzw=nativeValue85.xyzw;
vec4 nativeValue86=((r7).yyzx)*((C_cb9[int(floatBitsToInt(r5).y)+32]).zzxy);r6.yzw=nativeValue86.yzw;
vec4 nativeValue87=fma((C_cb9[int(floatBitsToInt(r5).y)+32]).yyzx,(r7).zzxy,-((r6).yyzw));r6.yzw=nativeValue87.yzw;
vec4 nativeValue88=vec4(dot(((C_cb9[int(floatBitsToInt(r5).y)+32]).xyzx).xyz,((r7).xyzx).xyz));r5.w=nativeValue88.w;
vec4 nativeValue89=-((r5).wwww);r8.w=nativeValue89.w;
vec4 nativeValue90=fma((C_cb9[int(floatBitsToInt(r5).y)+32]).wwww,(r7).xyzx,(r6).yzwy);r8.xyz=nativeValue90.xyz;
vec4 nativeValue91=fma((r7).wwww,(C_cb9[int(floatBitsToInt(r5).y)+32]).xyzw,(r8).xyzw);r7.xyzw=nativeValue91.xyzw;
vec4 nativeValue92=fma((r5).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x30c00000u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0xc0400000u,0x00000000u,0x00000000u)));r6.yzw=nativeValue92.yzw;
vec4 nativeValue93=((r6).wwyy)*(-((C_cb9[int(floatBitsToInt(r5).y)+32]).zxyx));r8.xyzw=nativeValue93.xyzw;
vec4 nativeValue94=fma(-((r6).wyww),-((C_cb9[int(floatBitsToInt(r5).y)+32]).yzxy),(r8).xyzx);r9.xyz=nativeValue94.xyz;
vec4 nativeValue95=-((r8).wwww);r9.w=nativeValue95.w;
vec4 nativeValue96=((r6).yzwy)*((C_cb9[int(floatBitsToInt(r5).y)+32]).wwww);r8.xyz=nativeValue96.xyz;
vec4 nativeValue97=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r8.w=nativeValue97.w;
vec4 nativeValue98=((r8).xyzw)+((r9).xyzw);r8.xyzw=nativeValue98.xyzw;
vec4 nativeValue99=((r8).yyzx)*((C_cb9[int(floatBitsToInt(r5).y)+32]).zzxy);r6.yzw=nativeValue99.yzw;
vec4 nativeValue100=fma((C_cb9[int(floatBitsToInt(r5).y)+32]).yyzx,(r8).zzxy,-((r6).yyzw));r6.yzw=nativeValue100.yzw;
vec4 nativeValue101=fma((C_cb9[int(floatBitsToInt(r5).y)+32]).wwww,(r8).xxyz,(r6).yyzw);r6.yzw=nativeValue101.yzw;
vec4 nativeValue102=fma((r8).wwww,(C_cb9[int(floatBitsToInt(r5).y)+32]).xxyz,(r6).yyzw);r6.yzw=nativeValue102.yzw;
vec4 nativeValue103=((r6).yzyw)+((C_cb9[int(floatBitsToInt(r5).y)+0]).xyxz);r5.xyw=nativeValue103.xyw;
vec4 nativeValue104=fma((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x2ea50657u,0x3048420fu,0x2f129931u)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0xbf90e6c9u,0x3edacd9fu)));r6.yzw=nativeValue104.yzw;
vec4 nativeValue105=uintBitsToFloat(uvec4(greaterThanEqual((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x4ece81aau,0x4f1c28f6u,0x4f800000u))))*0xffffffffu);r8.xyzw=nativeValue105.xyzw;
vec4 nativeValue106=uintBitsToFloat((floatBitsToUint((r8).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r8.xyzw=nativeValue106.xyzw;
vec4 nativeValue107=((r8).yzwy)+((r8).xyzx);r8.xyz=nativeValue107.xyz;
vec4 nativeValue108=((r8).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r8.xyz=nativeValue108.xyz;
vec4 nativeValue109=((r8).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r8.xyz=nativeValue109.xyz;
vec4 nativeValue110=fract((r8).xyzx);r8.xyz=nativeValue110.xyz;
vec4 nativeValue111=((r6).yyzw)*((r8).xxyz);r6.yzw=nativeValue111.yzw;
vec4 nativeValue112=((r6).yyzy)+((r6).yyzy);r6.yz=nativeValue112.yz;
vec4 nativeValue113=((r6).zzzz)+((r6).yyyy);r0.w=nativeValue113.w;
vec4 nativeValue114=sourceSat(fma((r6).wwww,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r0).wwww));r0.w=nativeValue114.w;
vec4 nativeValue115=fma((r0).wwww,uintBitsToFloat(uvec4(0x40c00000u,0x40c00000u,0x40c00000u,0x40c00000u)),uintBitsToFloat(uvec4(0xc0400000u,0xc0400000u,0xc0400000u,0xc0400000u)));r1.y=nativeValue115.y;
vec4 nativeValue116=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue116.z;
vec4 nativeValue117=vec4(floatBitsToUint((r0).zzzz));r0.z=nativeValue117.z;
vec4 nativeValue118=((r0).zzzz)*(uintBitsToFloat(uvec4(0x30c90fdbu,0x30c90fdbu,0x30c90fdbu,0x30c90fdbu)));r0.z=nativeValue118.z;
vec4 nativeAngle119=(r0).zzzz;
vec4 nativeValue119=sin(nativeAngle119);r8.x=nativeValue119.x;
vec4 nativeValue120=cos(nativeAngle119);r9.x=nativeValue120.x;
vec4 nativeValue121=((r6).xxxx)*((r8).xxxx);r8.y=nativeValue121.y;
vec4 nativeValue122=((r6).xxxx)*((r9).xxxx);r8.z=nativeValue122.z;
vec4 nativeAngle123=(r5).zzzz;
vec4 nativeValue123=sin(nativeAngle123);r6.x=nativeValue123.x;
vec4 nativeValue124=cos(nativeAngle123);r9.x=nativeValue124.x;
vec4 nativeValue125=vec4(dot(((r8).yzyy).xy,((r8).yzyy).xy));r0.z=nativeValue125.z;
vec4 nativeValue126=sqrt((r0).zzzz);r0.z=nativeValue126.z;
vec4 nativeValue127=sourceMax((r0).zzzz,uintBitsToFloat(uvec4(0x38d1b717u,0x38d1b717u,0x38d1b717u,0x38d1b717u)));r0.z=nativeValue127.z;
vec4 nativeValue128=((r8).yyyz)/((r0).zzzz);r0.zw=nativeValue128.zw;
vec4 nativeValue129=((r6).xxxx)*((r0).zzwz);r9.yz=nativeValue129.yz;
vec4 nativeValue130=((r9).xyzx)*(uintBitsToFloat(uvec4(0x41300000u,0x41300000u,0x41300000u,0x00000000u)));r6.xyz=nativeValue130.xyz;
vec4 nativeValue131=((C_cb9[int(floatBitsToInt(r0).y)+0]).zxyz)*((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy);r9.xyz=nativeValue131.xyz;
vec4 nativeValue132=fma((C_cb9[int(floatBitsToInt(r0).y)+0]).yzxy,(C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz,-((r9).xyzx));r9.xyz=nativeValue132.xyz;
vec4 nativeValue133=vec4(dot(((C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx).xyz,((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx).xyz));r0.z=nativeValue133.z;
vec4 nativeValue134=-((r0).zzzz);r9.w=nativeValue134.w;
vec4 nativeValue135=(C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx;r10.xyz=nativeValue135.xyz;
vec4 nativeValue136=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r10.w=nativeValue136.w;
vec4 nativeValue137=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r10).xyzw,(r9).xyzw);r9.xyzw=nativeValue137.xyzw;
vec4 nativeValue138=((r9).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz));r10.xyz=nativeValue138.xyz;
vec4 nativeValue139=fma(-((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy),(r9).zxyz,-((r10).xyzx));r10.xyz=nativeValue139.xyz;
vec4 nativeValue140=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r9).xyzx,(r10).xyzx);r9.xyz=nativeValue140.xyz;
vec4 nativeValue141=fma((r9).wwww,-((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx),(r9).xyzx);r9.xyz=nativeValue141.xyz;
vec4 nativeValue142=((r7).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz));r10.xyz=nativeValue142.xyz;
vec4 nativeValue143=fma(-((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy),(r7).zxyz,-((r10).xyzx));r10.xyz=nativeValue143.xyz;
vec4 nativeValue144=vec4(dot((-((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx)).xyz,((r7).xyzx).xyz));r0.z=nativeValue144.z;
vec4 nativeValue145=-((r0).zzzz);r11.w=nativeValue145.w;
vec4 nativeValue146=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r7).xyzx,(r10).xyzx);r11.xyz=nativeValue146.xyz;
vec4 nativeValue147=(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x3f800000u)))*((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzw);r10.xyzw=nativeValue147.xyzw;
vec4 nativeValue148=fma((r7).wwww,(r10).xyzw,(r11).xyzw);r7.xyzw=nativeValue148.xyzw;
vec4 nativeValue149=((r5).wxyw)*((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy);r10.xyz=nativeValue149.xyz;
vec4 nativeValue150=fma((r5).ywxy,(C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz,-((r10).xyzx));r10.xyz=nativeValue150.xyz;
vec4 nativeValue151=vec4(dot(((r5).xywx).xyz,((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx).xyz));r0.z=nativeValue151.z;
vec4 nativeValue152=-((r0).zzzz);r10.w=nativeValue152.w;
vec4 nativeValue153=((r5).xywx)*((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww);r5.xyz=nativeValue153.xyz;
vec4 nativeValue154=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r5.w=nativeValue154.w;
vec4 nativeValue155=((r5).xyzw)+((r10).xyzw);r5.xyzw=nativeValue155.xyzw;
vec4 nativeValue156=((r5).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz));r10.xyz=nativeValue156.xyz;
vec4 nativeValue157=fma(-((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy),(r5).zxyz,-((r10).xyzx));r10.xyz=nativeValue157.xyz;
vec4 nativeValue158=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r5).xyzx,(r10).xyzx);r5.xyz=nativeValue158.xyz;
vec4 nativeValue159=fma((r5).wwww,-((C_cb9[int(floatBitsToInt(r0).y)+32]).xxyz),(r5).xxyz);r0.yzw=nativeValue159.yzw;
vec4 nativeValue160=((r0).yyzw)+(-((r9).xxyz));r0.yzw=nativeValue160.yzw;
vec4 nativeValue161=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r8.xw=nativeValue161.xw;
vec4 nativeValue162=(-((r7).yzxy))*((r8).zwyz);r5.xyz=nativeValue162.xyz;
vec4 nativeValue163=fma((r8).yzwy,-((r7).zxyz),-((r5).xyzx));r5.xyz=nativeValue163.xyz;
vec4 nativeValue164=vec4(dot(((r8).yzyy).xy,(-((r7).yzyy)).xy));r6.w=nativeValue164.w;
vec4 nativeValue165=-((r6).wwww);r5.w=nativeValue165.w;
vec4 nativeValue166=fma((r7).wwww,(r8).xyzw,(r5).xyzw);r5.xyzw=nativeValue166.xyzw;
vec4 nativeValue167=((r5).yzxy)*((r7).zxyz);r8.xyz=nativeValue167.xyz;
vec4 nativeValue168=fma((r7).yzxy,(r5).zxyz,-((r8).xyzx));r8.xyz=nativeValue168.xyz;
vec4 nativeValue169=fma((r7).wwww,(r5).xyzx,(r8).xyzx);r5.xyz=nativeValue169.xyz;
vec4 nativeValue170=fma((r5).wwww,(r7).xyzx,(r5).xyzx);r5.xyz=nativeValue170.xyz;
vec4 nativeValue171=((r0).yzwy)+((r5).xyzx);r5.xyz=nativeValue171.xyz;
vec4 nativeValue172=((r6).zzxy)*(-((r7).yyzx));r0.yzw=nativeValue172.yzw;
vec4 nativeValue173=fma((r6).yzxy,-((r7).zxyz),-((r0).yzwy));r8.xyz=nativeValue173.xyz;
vec4 nativeValue174=vec4(dot(((r6).xyzx).xyz,(-((r7).xyzx)).xyz));r0.y=nativeValue174.y;
vec4 nativeValue175=-((r0).yyyy);r8.w=nativeValue175.w;
vec4 nativeValue176=((r6).xyzx)*((r7).wwww);r6.xyz=nativeValue176.xyz;
vec4 nativeValue177=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r6.w=nativeValue177.w;
vec4 nativeValue178=((r6).xyzw)+((r8).xyzw);r6.xyzw=nativeValue178.xyzw;
vec4 nativeValue179=((r6).yyzx)*((r7).zzxy);r0.yzw=nativeValue179.yzw;
vec4 nativeValue180=fma((r7).yyzx,(r6).zzxy,-((r0).yyzw));r0.yzw=nativeValue180.yzw;
vec4 nativeValue181=fma((r7).wwww,(r6).xxyz,(r0).yyzw);r0.yzw=nativeValue181.yzw;
vec4 nativeValue182=fma((r6).wwww,(r7).xyzx,(r0).yzwy);r6.xyz=nativeValue182.xyz;
vec4 nativeValue183=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000006u,0x00000006u,0x00000006u,0x00000006u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).xxxx));r0.x=nativeValue183.x;
vec4 nativeValue184=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r6.w=nativeValue184.w;
uint nativeUavAddress185=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress185<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress185]=(r6).xyzw;
vec4 nativeValue186=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r6.xyzw=nativeValue186.xyzw;
vec4 nativeValue187=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r5.w=nativeValue187.w;
uint nativeUavAddress188=(floatBitsToUint((r6).xxxx)).x;
if(nativeUavAddress188<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress188]=(r5).xyzw;
vec4 nativeValue189=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.xz=nativeValue189.xz;
uint nativeUavAddress190=(floatBitsToUint((r6).yyyy)).x;
if(nativeUavAddress190<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress190]=(r1).xyzw;
uint nativeUavAddress191=(floatBitsToUint((r6).zzzz)).x;
if(nativeUavAddress191<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress191]=(r2).xyzw;
uint nativeUavAddress192=(floatBitsToUint((r6).wwww)).x;
if(nativeUavAddress192<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress192]=(r3).xyzw;
vec4 nativeValue193=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000005u,0x00000005u,0x00000005u,0x00000005u)))));r0.y=nativeValue193.y;
uint nativeUavAddress194=(floatBitsToUint((r0).yyyy)).x;
if(nativeUavAddress194<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress194]=(r4).xyzw;
}
return;
}

void main(){d2SourceCompute();}
