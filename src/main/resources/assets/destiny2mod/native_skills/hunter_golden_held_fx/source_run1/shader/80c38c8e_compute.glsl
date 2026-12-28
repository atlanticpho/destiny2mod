#version 430
layout(local_size_x=64,local_size_y=1,local_size_z=1)in;
uniform vec4 C_cb0[156];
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
vec4 nativeValue5=intBitsToFloat(sourceFtoi((r0).yyyy));r0.y=nativeValue5.y;
vec4 nativeValue6=intBitsToFloat(sourceFtoi((C_cb0[23]).xxxx));r0.z=nativeValue6.z;
vec4 nativeValue7=uintBitsToFloat((floatBitsToUint((r0).zzzz))+(floatBitsToUint((r0).yyyy)));r0.y=nativeValue7.y;
vec4 nativeValue8=(uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)))+((C_cb10[0]).xxxx);r0.z=nativeValue8.z;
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
vec4 nativeValue30=((r2).xxyx)*(uintBitsToFloat(uvec4(0x00000000u,0x2f800000u,0x2f800000u,0x00000000u)));r3.yz=nativeValue30.yz;
vec4 nativeValue31=uintBitsToFloat(floatBitsToUint((r0).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.w=nativeValue31.w;
vec4 nativeValue32=vec4(floatBitsToUint((r0).wwww));r2.y=nativeValue32.y;
vec4 nativeValue33=((r2).yyyy)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r3.w=nativeValue33.w;
vec4 nativeValue34=uintBitsToFloat(floatBitsToUint((r0).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.w=nativeValue34.w;
vec4 nativeValue35=vec4(floatBitsToUint((r0).wwww));r2.y=nativeValue35.y;
vec4 nativeValue36=fma((r2).xxxx,uintBitsToFloat(uvec4(0x2e18aeb8u,0x00000000u,0x2e0d3dc9u,0x00000000u)),uintBitsToFloat(uvec4(0xbe92f640u,0x00000000u,0x3f800000u,0x00000000u)));r2.xz=nativeValue36.xz;
vec4 nativeValue37=((r3).yyyy)*((r3).yyyy);r2.w=nativeValue37.w;
vec4 nativeValue38=fma((r2).xxxx,(r2).wwww,(r2).zzzz);r2.x=nativeValue38.x;
vec4 nativeValue39=sourceMin((r2).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r2.x=nativeValue39.x;
vec4 nativeValue40=((r2).xxxx)*(uintBitsToFloat(uvec4(0xb8d1b717u,0xb8d1b717u,0xb8d1b717u,0xb8d1b717u)));r2.x=nativeValue40.x;
vec4 nativeValue41=((r2).yyyy)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r4.x=nativeValue41.x;
vec4 nativeValue42=fma((r2).yyyy,uintBitsToFloat(uvec4(0x2f000000u,0x2f000000u,0x2f000000u,0x2f000000u)),uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r3.x=nativeValue42.x;
vec4 nativeValue43=uintBitsToFloat(floatBitsToUint((r0).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.w=nativeValue43.w;
vec4 nativeValue44=vec4(floatBitsToUint((r0).wwww));r0.w=nativeValue44.w;
vec4 nativeValue45=fma((r0).wwww,uintBitsToFloat(uvec4(0x2ecccccdu,0x2ecccccdu,0x2ecccccdu,0x2ecccccdu)),uintBitsToFloat(uvec4(0xbe4ccccdu,0xbe4ccccdu,0xbe4ccccdu,0xbe4ccccdu)));r5.y=nativeValue45.y;
vec4 nativeValue46=sourceMax(abs((r5).yyyy),uintBitsToFloat(uvec4(0x38d1b717u,0x38d1b717u,0x38d1b717u,0x38d1b717u)));r0.w=nativeValue46.w;
vec4 nativeValue47=((r5).yyyy)/((r0).wwww);r6.z=nativeValue47.z;
vec4 nativeValue48=uintBitsToFloat(uvec4(0x38d1b717u,0x38d1b717u,0x00000000u,0x00000000u));r6.xy=nativeValue48.xy;
vec4 nativeValue49=((r6).xzyx)*(uintBitsToFloat(uvec4(0x80000000u,0xae185a52u,0xbf800000u,0x00000000u)));r6.xyz=nativeValue49.xyz;
vec4 nativeValue50=((C_cb9[int(floatBitsToInt(r0).z)+0]).zzxy)*((C_cb9[int(floatBitsToInt(r0).z)+32]).yyzx);r2.yzw=nativeValue50.yzw;
vec4 nativeValue51=fma((C_cb9[int(floatBitsToInt(r0).z)+0]).yzxy,(C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz,-((r2).yzwy));r7.xyz=nativeValue51.xyz;
vec4 nativeValue52=vec4(dot(((C_cb9[int(floatBitsToInt(r0).z)+0]).xyzx).xyz,((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx).xyz));r0.w=nativeValue52.w;
vec4 nativeValue53=-((r0).wwww);r7.w=nativeValue53.w;
vec4 nativeValue54=(C_cb9[int(floatBitsToInt(r0).z)+0]).xyzx;r8.xyz=nativeValue54.xyz;
vec4 nativeValue55=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r8.w=nativeValue55.w;
vec4 nativeValue56=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r8).xyzw,(r7).xyzw);r7.xyzw=nativeValue56.xyzw;
vec4 nativeValue57=((r7).yyzx)*(-((C_cb9[int(floatBitsToInt(r0).z)+32]).zzxy));r2.yzw=nativeValue57.yzw;
vec4 nativeValue58=fma(-((C_cb9[int(floatBitsToInt(r0).z)+32]).yyzx),(r7).zzxy,-((r2).yyzw));r2.yzw=nativeValue58.yzw;
vec4 nativeValue59=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r7).xxyz,(r2).yyzw);r2.yzw=nativeValue59.yzw;
vec4 nativeValue60=fma((r7).wwww,-((C_cb9[int(floatBitsToInt(r0).z)+32]).xxyz),(r2).yyzw);r2.yzw=nativeValue60.yzw;
vec4 nativeValue61=((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz));r7.xyz=nativeValue61.xyz;
vec4 nativeValue62=fma(-((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy),(C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz,-((r7).xyzx));r7.xyz=nativeValue62.xyz;
vec4 nativeValue63=vec4(dot((-((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx)).xyz,((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx).xyz));r0.w=nativeValue63.w;
vec4 nativeValue64=-((r0).wwww);r8.w=nativeValue64.w;
vec4 nativeValue65=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx,(r7).xyzx);r8.xyz=nativeValue65.xyz;
vec4 nativeValue66=(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x3f800000u)))*((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzw);r7.xyzw=nativeValue66.xyzw;
vec4 nativeValue67=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r7).xyzw,(r8).xyzw);r7.xyzw=nativeValue67.xyzw;
vec4 nativeValue68=((C_cb9[int(floatBitsToInt(r0).y)+0]).zxyz)*((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy);r8.xyz=nativeValue68.xyz;
vec4 nativeValue69=fma((C_cb9[int(floatBitsToInt(r0).y)+0]).yzxy,(C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz,-((r8).xyzx));r8.xyz=nativeValue69.xyz;
vec4 nativeValue70=vec4(dot(((C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx).xyz,((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx).xyz));r0.w=nativeValue70.w;
vec4 nativeValue71=-((r0).wwww);r8.w=nativeValue71.w;
vec4 nativeValue72=(C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx;r9.xyz=nativeValue72.xyz;
vec4 nativeValue73=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r9.w=nativeValue73.w;
vec4 nativeValue74=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r9).xyzw,(r8).xyzw);r8.xyzw=nativeValue74.xyzw;
vec4 nativeValue75=((r8).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz));r9.xyz=nativeValue75.xyz;
vec4 nativeValue76=fma(-((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy),(r8).zxyz,-((r9).xyzx));r9.xyz=nativeValue76.xyz;
vec4 nativeValue77=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r8).xyzx,(r9).xyzx);r8.xyz=nativeValue77.xyz;
vec4 nativeValue78=fma((r8).wwww,-((C_cb9[int(floatBitsToInt(r0).z)+32]).xxyz),(r8).xxyz);r0.yzw=nativeValue78.yzw;
vec4 nativeValue79=((r0).yyzw)+(-((r2).yyzw));r0.yzw=nativeValue79.yzw;
vec4 nativeValue80=((r5).yyyy)*(-((r7).zzzy));r8.xw=nativeValue80.xw;
vec4 nativeValue81=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r8.yz=nativeValue81.yz;
vec4 nativeValue82=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r5.xzw=nativeValue82.xzw;
vec4 nativeValue83=fma(-((r5).wwyw),-((r7).yzxy),(r8).xyzx);r9.xyz=nativeValue83.xyz;
vec4 nativeValue84=-((r8).wwww);r9.w=nativeValue84.w;
vec4 nativeValue85=fma((r7).wwww,(r5).xyzw,(r9).xyzw);r5.xyzw=nativeValue85.xyzw;
vec4 nativeValue86=((r5).yyzx)*((r7).zzxy);r2.yzw=nativeValue86.yzw;
vec4 nativeValue87=fma((r7).yyzx,(r5).zzxy,-((r2).yyzw));r2.yzw=nativeValue87.yzw;
vec4 nativeValue88=fma((r7).wwww,(r5).xxyz,(r2).yyzw);r2.yzw=nativeValue88.yzw;
vec4 nativeValue89=fma((r5).wwww,(r7).xxyz,(r2).yyzw);r2.yzw=nativeValue89.yzw;
vec4 nativeValue90=((r0).yzwy)+((r2).yzwy);r5.xyz=nativeValue90.xyz;
vec4 nativeValue91=((r6).xxzy)*(-((r7).yyzx));r0.yzw=nativeValue91.yzw;
vec4 nativeValue92=fma((r6).yxzy,-((r7).zxyz),-((r0).yzwy));r8.xyz=nativeValue92.xyz;
vec4 nativeValue93=vec4(dot(((r6).zyzz).xy,(-((r7).xyxx)).xy));r0.y=nativeValue93.y;
vec4 nativeValue94=-((r0).yyyy);r8.w=nativeValue94.w;
vec4 nativeValue95=uintBitsToFloat(uvec4(0xb8d1b717u,0x00000000u,0x00000000u,0x00000000u));r6.xzw=nativeValue95.xzw;
vec4 nativeValue96=fma((r7).wwww,(r6).xyzw,(r8).xyzw);r6.xyzw=nativeValue96.xyzw;
vec4 nativeValue97=((r6).yyzx)*((r7).zzxy);r0.yzw=nativeValue97.yzw;
vec4 nativeValue98=fma((r7).yyzx,(r6).zzxy,-((r0).yyzw));r0.yzw=nativeValue98.yzw;
vec4 nativeValue99=fma((r7).wwww,(r6).xxyz,(r0).yyzw);r0.yzw=nativeValue99.yzw;
vec4 nativeValue100=fma((r6).wwww,(r7).xxyz,(r0).yyzw);r0.yzw=nativeValue100.yzw;
vec4 nativeValue101=fma((C_cb0[155]).xyzx,(r2).xxxx,(r0).yzwy);r2.xyz=nativeValue101.xyz;
vec4 nativeValue102=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000005u,0x00000005u,0x00000005u,0x00000005u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).xxxx));r0.x=nativeValue102.x;
vec4 nativeValue103=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.w=nativeValue103.w;
uint nativeUavAddress104=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress104<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress104]=(r2).xyzw;
vec4 nativeValue105=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r2.xyzw=nativeValue105.xyzw;
vec4 nativeValue106=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r5.w=nativeValue106.w;
uint nativeUavAddress107=(floatBitsToUint((r2).xxxx)).x;
if(nativeUavAddress107<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress107]=(r5).xyzw;
vec4 nativeValue108=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.xzw=nativeValue108.xzw;
uint nativeUavAddress109=(floatBitsToUint((r2).yyyy)).x;
if(nativeUavAddress109<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress109]=(r1).xyzw;
uint nativeUavAddress110=(floatBitsToUint((r2).zzzz)).x;
if(nativeUavAddress110<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress110]=(r3).xyzw;
vec4 nativeValue111=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r4.z=nativeValue111.z;
uint nativeUavAddress112=(floatBitsToUint((r2).wwww)).x;
if(nativeUavAddress112<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress112]=(r4).xzzz;
}
return;
}

void main(){d2SourceCompute();}
