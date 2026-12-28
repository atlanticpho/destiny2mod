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
vec4 nativeValue14=((r0).wwww)+((C_cb0[19]).xxxx);r1.x=nativeValue14.x;
vec4 nativeValue15=((r1).xxxx)+((C_cb0[21]).xxxx);r0.w=nativeValue15.w;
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
vec4 nativeValue28=((r2).xxxx)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r1.z=nativeValue28.z;
vec4 nativeValue29=uintBitsToFloat(floatBitsToUint((r0).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.w=nativeValue29.w;
vec4 nativeValue30=vec4(floatBitsToUint((r0).wwww));r2.x=nativeValue30.x;
vec4 nativeValue31=((r2).xxxx)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r1.w=nativeValue31.w;
vec4 nativeValue32=uintBitsToFloat(floatBitsToUint((r0).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.w=nativeValue32.w;
vec4 nativeValue33=vec4(floatBitsToUint((r0).wwww));r2.x=nativeValue33.x;
vec4 nativeValue34=uintBitsToFloat(floatBitsToUint((r0).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.w=nativeValue34.w;
vec4 nativeValue35=vec4(floatBitsToUint((r0).wwww));r2.y=nativeValue35.y;
vec4 nativeValue36=uintBitsToFloat(floatBitsToUint((r0).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.w=nativeValue36.w;
vec4 nativeValue37=vec4(floatBitsToUint((r0).wwww));r2.z=nativeValue37.z;
vec4 nativeValue38=((r2).xxzx)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f000000u,0x2f800000u,0x00000000u)));r3.xyz=nativeValue38.xyz;
vec4 nativeValue39=uintBitsToFloat(floatBitsToUint((r0).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.w=nativeValue39.w;
vec4 nativeValue40=vec4(floatBitsToUint((r0).wwww));r2.z=nativeValue40.z;
vec4 nativeValue41=((r2).zzzz)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r3.w=nativeValue41.w;
vec4 nativeValue42=uintBitsToFloat(floatBitsToUint((r0).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.w=nativeValue42.w;
vec4 nativeValue43=vec4(floatBitsToUint((r0).wwww));r2.z=nativeValue43.z;
vec4 nativeValue44=uintBitsToFloat(floatBitsToUint((r0).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.w=nativeValue44.w;
vec4 nativeValue45=vec4(floatBitsToUint((r0).wwww));r2.w=nativeValue45.w;
vec4 nativeValue46=((r2).zwzz)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x00000000u,0x00000000u)));r4.xy=nativeValue46.xy;
vec4 nativeValue47=((r2).yyyy)*(uintBitsToFloat(uvec4(0x2f800000u,0x3075c87eu,0x00000000u,0x00000000u)));r5.xy=nativeValue47.xy;
vec4 nativeValue48=fma((r2).yyyy,uintBitsToFloat(uvec4(0x2feb90fbu,0x2feb90fbu,0x2feb90fbu,0x2feb90fbu)),uintBitsToFloat(uvec4(0xc095c87eu,0xc095c87eu,0xc095c87eu,0xc095c87eu)));r2.y=nativeValue48.y;
vec4 nativeValue49=((r5).xxxx)*((r5).xxxx);r2.w=nativeValue49.w;
vec4 nativeValue50=sourceSat(fma((r2).yyyy,(r2).wwww,(r5).yyyy));r2.y=nativeValue50.y;
vec4 nativeValue51=fma((r2).yyyy,uintBitsToFloat(uvec4(0x40a00000u,0x40a00000u,0x40a00000u,0x40a00000u)),uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)));r2.y=nativeValue51.y;
vec4 nativeValue52=fma((r2).xxxx,uintBitsToFloat(uvec4(0x2f19999au,0x2f19999au,0x2f19999au,0x2f19999au)),uintBitsToFloat(uvec4(0x3ecccccdu,0x3ecccccdu,0x3ecccccdu,0x3ecccccdu)));r1.y=nativeValue52.y;
vec4 nativeValue53=fma((r2).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x2e97b41cu,0x3066969au,0x2e3def85u)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0xbf985ec4u,0x3f50841fu)));r5.yzw=nativeValue53.yzw;
vec4 nativeValue54=uintBitsToFloat(uvec4(greaterThanEqual((r2).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x4eb851ecu,0x4f162fcfu,0x4f800000u))))*0xffffffffu);r6.xyzw=nativeValue54.xyzw;
vec4 nativeValue55=uintBitsToFloat((floatBitsToUint((r6).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r6.xyzw=nativeValue55.xyzw;
vec4 nativeValue56=((r6).yyzw)+((r6).xxyz);r2.xzw=nativeValue56.xzw;
vec4 nativeValue57=((r2).xxzw)+(uintBitsToFloat(uvec4(0x358637bdu,0x00000000u,0x358637bdu,0x358637bdu)));r2.xzw=nativeValue57.xzw;
vec4 nativeValue58=((r2).xxzw)*(uintBitsToFloat(uvec4(0x3f000000u,0x00000000u,0x3f000000u,0x3f000000u)));r2.xzw=nativeValue58.xzw;
vec4 nativeValue59=fract((r2).xxzw);r2.xzw=nativeValue59.xzw;
vec4 nativeValue60=((r5).yyzw)*((r2).xxzw);r2.xzw=nativeValue60.xzw;
vec4 nativeValue61=((r2).xxzx)+((r2).xxzx);r2.xz=nativeValue61.xz;
vec4 nativeValue62=((r2).zzzz)+((r2).xxxx);r2.x=nativeValue62.x;
vec4 nativeValue63=sourceSat(fma((r2).wwww,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r2).xxxx));r2.x=nativeValue63.x;
vec4 nativeValue64=fma((r2).xxxx,uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0xbf000000u,0xbf000000u)),uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)));r6.z=nativeValue64.z;
vec4 nativeValue65=uintBitsToFloat(floatBitsToUint((r0).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.w=nativeValue65.w;
vec4 nativeValue66=vec4(floatBitsToUint((r0).wwww));r2.x=nativeValue66.x;
vec4 nativeValue67=fma((r2).xxxx,uintBitsToFloat(uvec4(0x30000000u,0x30000000u,0x30000000u,0x30000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r7.x=nativeValue67.x;
vec4 nativeValue68=uintBitsToFloat(floatBitsToUint((r0).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.w=nativeValue68.w;
vec4 nativeValue69=vec4(floatBitsToUint((r0).wwww));r2.x=nativeValue69.x;
vec4 nativeValue70=fma((r2).xxxx,uintBitsToFloat(uvec4(0x30000000u,0x30000000u,0x30000000u,0x30000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r7.y=nativeValue70.y;
vec4 nativeValue71=uintBitsToFloat(floatBitsToUint((r0).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.w=nativeValue71.w;
vec4 nativeValue72=vec4(floatBitsToUint((r0).wwww));r0.w=nativeValue72.w;
vec4 nativeValue73=fma((r0).wwww,uintBitsToFloat(uvec4(0x30000000u,0x30000000u,0x30000000u,0x30000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r7.z=nativeValue73.z;
vec4 nativeValue74=vec4(dot(((r7).xyzx).xyz,((r7).xyzx).xyz));r0.w=nativeValue74.w;
vec4 nativeValue75=inversesqrt((r0).wwww);r0.w=nativeValue75.w;
vec4 nativeValue76=((r0).wwww)*((r7).xxyz);r2.xzw=nativeValue76.xzw;
vec4 nativeValue77=sourceMax((r3).yyyy,uintBitsToFloat(uvec4(0x3a83126fu,0x3a83126fu,0x3a83126fu,0x3a83126fu)));r0.w=nativeValue77.w;
vec4 nativeValue78=((r0).wwww)*((r2).xxzw);r2.xzw=nativeValue78.xzw;
vec4 nativeValue79=vec4(dot(((r2).xzwx).xyz,((r2).xzwx).xyz));r0.w=nativeValue79.w;
vec4 nativeValue80=inversesqrt((r0).wwww);r0.w=nativeValue80.w;
vec4 nativeValue81=((r0).wwww)*((r2).xxzw);r5.yzw=nativeValue81.yzw;
vec4 nativeValue82=((r2).yyyy)*((r5).yyzw);r5.yzw=nativeValue82.yzw;
vec4 nativeValue83=((C_cb9[int(floatBitsToInt(r0).z)+0]).zxyz)*((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy);r7.xyz=nativeValue83.xyz;
vec4 nativeValue84=fma((C_cb9[int(floatBitsToInt(r0).z)+0]).yzxy,(C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz,-((r7).xyzx));r7.xyz=nativeValue84.xyz;
vec4 nativeValue85=vec4(dot(((C_cb9[int(floatBitsToInt(r0).z)+0]).xyzx).xyz,((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx).xyz));r0.w=nativeValue85.w;
vec4 nativeValue86=-((r0).wwww);r7.w=nativeValue86.w;
vec4 nativeValue87=(C_cb9[int(floatBitsToInt(r0).z)+0]).xyzx;r8.xyz=nativeValue87.xyz;
vec4 nativeValue88=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r8.w=nativeValue88.w;
vec4 nativeValue89=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r8).xyzw,(r7).xyzw);r7.xyzw=nativeValue89.xyzw;
vec4 nativeValue90=((r7).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz));r8.xyz=nativeValue90.xyz;
vec4 nativeValue91=fma(-((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy),(r7).zxyz,-((r8).xyzx));r8.xyz=nativeValue91.xyz;
vec4 nativeValue92=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r7).xyzx,(r8).xyzx);r7.xyz=nativeValue92.xyz;
vec4 nativeValue93=fma((r7).wwww,-((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx),(r7).xyzx);r7.xyz=nativeValue93.xyz;
vec4 nativeValue94=((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz));r8.xyz=nativeValue94.xyz;
vec4 nativeValue95=fma(-((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy),(C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz,-((r8).xyzx));r8.xyz=nativeValue95.xyz;
vec4 nativeValue96=vec4(dot((-((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx)).xyz,((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx).xyz));r0.w=nativeValue96.w;
vec4 nativeValue97=-((r0).wwww);r9.w=nativeValue97.w;
vec4 nativeValue98=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx,(r8).xyzx);r9.xyz=nativeValue98.xyz;
vec4 nativeValue99=(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x3f800000u)))*((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzw);r8.xyzw=nativeValue99.xyzw;
vec4 nativeValue100=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r8).xyzw,(r9).xyzw);r8.xyzw=nativeValue100.xyzw;
vec4 nativeValue101=((C_cb9[int(floatBitsToInt(r0).y)+0]).zxyz)*((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy);r9.xyz=nativeValue101.xyz;
vec4 nativeValue102=fma((C_cb9[int(floatBitsToInt(r0).y)+0]).yzxy,(C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz,-((r9).xyzx));r9.xyz=nativeValue102.xyz;
vec4 nativeValue103=vec4(dot(((C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx).xyz,((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx).xyz));r0.w=nativeValue103.w;
vec4 nativeValue104=-((r0).wwww);r9.w=nativeValue104.w;
vec4 nativeValue105=(C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx;r10.xyz=nativeValue105.xyz;
vec4 nativeValue106=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r10.w=nativeValue106.w;
vec4 nativeValue107=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r10).xyzw,(r9).xyzw);r9.xyzw=nativeValue107.xyzw;
vec4 nativeValue108=((r9).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz));r10.xyz=nativeValue108.xyz;
vec4 nativeValue109=fma(-((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy),(r9).zxyz,-((r10).xyzx));r10.xyz=nativeValue109.xyz;
vec4 nativeValue110=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r9).xyzx,(r10).xyzx);r9.xyz=nativeValue110.xyz;
vec4 nativeValue111=fma((r9).wwww,-((C_cb9[int(floatBitsToInt(r0).z)+32]).xxyz),(r9).xxyz);r0.yzw=nativeValue111.yzw;
vec4 nativeValue112=((r0).yyzw)+(-((r7).xxyz));r0.yzw=nativeValue112.yzw;
vec4 nativeValue113=((r2).wxzw)*(-((r8).yzxy));r7.xyz=nativeValue113.xyz;
vec4 nativeValue114=fma((r2).zwxz,-((r8).zxyz),-((r7).xyzx));r7.xyz=nativeValue114.xyz;
vec4 nativeValue115=vec4(dot(((r2).xzwx).xyz,(-((r8).xyzx)).xyz));r2.y=nativeValue115.y;
vec4 nativeValue116=-((r2).yyyy);r7.w=nativeValue116.w;
vec4 nativeValue117=((r2).xzwx)*((r8).wwww);r2.xyz=nativeValue117.xyz;
vec4 nativeValue118=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.w=nativeValue118.w;
vec4 nativeValue119=((r2).xyzw)+((r7).xyzw);r2.xyzw=nativeValue119.xyzw;
vec4 nativeValue120=((r2).yzxy)*((r8).zxyz);r7.xyz=nativeValue120.xyz;
vec4 nativeValue121=fma((r8).yzxy,(r2).zxyz,-((r7).xyzx));r7.xyz=nativeValue121.xyz;
vec4 nativeValue122=fma((r8).wwww,(r2).xyzx,(r7).xyzx);r2.xyz=nativeValue122.xyz;
vec4 nativeValue123=fma((r2).wwww,(r8).xyzx,(r2).xyzx);r2.xyz=nativeValue123.xyz;
vec4 nativeValue124=((r0).yzwy)+((r2).xyzx);r2.xyz=nativeValue124.xyz;
vec4 nativeValue125=((r5).wwyz)*(-((r8).yyzx));r0.yzw=nativeValue125.yzw;
vec4 nativeValue126=fma((r5).zwyz,-((r8).zxyz),-((r0).yzwy));r7.xyz=nativeValue126.xyz;
vec4 nativeValue127=vec4(dot(((r5).yzwy).xyz,(-((r8).xyzx)).xyz));r0.y=nativeValue127.y;
vec4 nativeValue128=-((r0).yyyy);r7.w=nativeValue128.w;
vec4 nativeValue129=((r5).yzwy)*((r8).wwww);r9.xyz=nativeValue129.xyz;
vec4 nativeValue130=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r9.w=nativeValue130.w;
vec4 nativeValue131=((r7).xyzw)+((r9).xyzw);r7.xyzw=nativeValue131.xyzw;
vec4 nativeValue132=((r7).yyzx)*((r8).zzxy);r0.yzw=nativeValue132.yzw;
vec4 nativeValue133=fma((r8).yyzx,(r7).zzxy,-((r0).yyzw));r0.yzw=nativeValue133.yzw;
vec4 nativeValue134=fma((r8).wwww,(r7).xxyz,(r0).yyzw);r0.yzw=nativeValue134.yzw;
vec4 nativeValue135=fma((r7).wwww,(r8).xyzx,(r0).yzwy);r7.xyz=nativeValue135.xyz;
vec4 nativeValue136=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000006u,0x00000006u,0x00000006u,0x00000006u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).xxxx));r0.x=nativeValue136.x;
vec4 nativeValue137=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r7.w=nativeValue137.w;
uint nativeUavAddress138=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress138<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress138]=(r7).xyzw;
vec4 nativeValue139=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r7.xyzw=nativeValue139.xyzw;
vec4 nativeValue140=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.w=nativeValue140.w;
uint nativeUavAddress141=(floatBitsToUint((r7).xxxx)).x;
if(nativeUavAddress141<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress141]=(r2).xyzw;
vec4 nativeValue142=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r6.xyw=nativeValue142.xyw;
uint nativeUavAddress143=(floatBitsToUint((r7).yyyy)).x;
if(nativeUavAddress143<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress143]=(r6).xyzw;
uint nativeUavAddress144=(floatBitsToUint((r7).zzzz)).x;
if(nativeUavAddress144<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress144]=(r1).xyzw;
vec4 nativeValue145=(r5).xxxx;r3.y=nativeValue145.y;
uint nativeUavAddress146=(floatBitsToUint((r7).wwww)).x;
if(nativeUavAddress146<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress146]=(r3).xyzw;
vec4 nativeValue147=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000005u,0x00000005u,0x00000005u,0x00000005u)))));r0.y=nativeValue147.y;
vec4 nativeValue148=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r4.zw=nativeValue148.zw;
uint nativeUavAddress149=(floatBitsToUint((r0).yyyy)).x;
if(nativeUavAddress149<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress149]=(r4).xyzw;
}
return;
}

void main(){d2SourceCompute();}
