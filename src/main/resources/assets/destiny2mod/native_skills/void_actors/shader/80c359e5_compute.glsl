#version 430
layout(local_size_x=64,local_size_y=1,local_size_z=1)in;
uniform vec4 C_cb0[92];
uniform vec4 C_cb9[64];
uniform vec4 C_cb10[4];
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
vec4 r0,r1,r2,r3,r4,r5,r6,r7;
vec4 nativeValue0=(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)))+((C_cb0[89]).xxxx);r0.x=nativeValue0.x;
vec4 nativeValue1=uintBitsToFloat(sourceFtou((r0).xxxx));r0.x=nativeValue1.x;
vec4 nativeValue2=uintBitsToFloat(uvec4(lessThan(floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx),floatBitsToUint((r0).xxxx)))*0xffffffffu);r0.x=nativeValue2.x;
if(floatBitsToUint((r0).xxxx).x!=0u){
vec4 nativeValue3=uintBitsToFloat(sourceFtou((C_cb0[91]).xxxx));r0.x=nativeValue3.x;
vec4 nativeValue4=(uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)))+((C_cb10[3]).xxxx);r0.y=nativeValue4.y;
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
vec4 nativeValue28=sourceSat((C_cb0[4]).wwww);r2.y=nativeValue28.y;
vec4 nativeValue29=fma((r2).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0xbed55561u,0xc0200000u)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3ff55558u,0x3f800000u)));r2.zw=nativeValue29.zw;
vec4 nativeValue30=((r2).yyyy)*((r2).yyyy);r2.y=nativeValue30.y;
vec4 nativeValue31=sourceSat(fma((r2).zzzz,(r2).yyyy,(r2).wwww));r2.y=nativeValue31.y;
vec4 nativeValue32=((r2).xxxx)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r1.w=nativeValue32.w;
vec4 nativeValue33=fma((r2).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x303b13b2u,0x2ea60dccu)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x3f2cf91au)));r2.zw=nativeValue33.zw;
vec4 nativeValue34=uintBitsToFloat(uvec4(greaterThanEqual((r2).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x4e851eb8u,0x4f800000u,0x00000000u))))*0xffffffffu);r3.xyz=nativeValue34.xyz;
vec4 nativeValue35=uintBitsToFloat((floatBitsToUint((r3).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r3.xyz=nativeValue35.xyz;
vec4 nativeValue36=((r3).yzyy)+((r3).xyxx);r3.xy=nativeValue36.xy;
vec4 nativeValue37=((r3).xyxx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x00000000u,0x00000000u)));r3.xy=nativeValue37.xy;
vec4 nativeValue38=((r3).xyxx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x00000000u,0x00000000u)));r3.xy=nativeValue38.xy;
vec4 nativeValue39=fract((r3).xyxx);r3.xy=nativeValue39.xy;
vec4 nativeValue40=((r2).zzzw)*((r3).xxxy);r2.zw=nativeValue40.zw;
vec4 nativeValue41=((r2).zzzw)*(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x40000000u,0x40000000u)));r2.zw=nativeValue41.zw;
vec4 nativeValue42=((r2).wwww)+((r2).zzzz);r2.z=nativeValue42.z;
vec4 nativeValue43=((r2).zzzz)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu)));r2.z=nativeValue43.z;
vec4 nativeValue44=sourceMin((r2).zzzz,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r2.z=nativeValue44.z;
vec4 nativeValue45=((r2).zzzz)*((r2).yyyy);r2.y=nativeValue45.y;
vec4 nativeValue46=fma((r2).xxxx,uintBitsToFloat(uvec4(0x2fd47ae1u,0x2eb4f723u,0x300f0f0fu,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0x3ea73d19u,0xbf9e1e1du,0x00000000u)));r3.xyz=nativeValue46.xyz;
vec4 nativeValue47=uintBitsToFloat(uvec4(greaterThanEqual((r2).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x4e800000u,0x4f547ae1u,0x4f800000u))))*0xffffffffu);r4.xyzw=nativeValue47.xyzw;
vec4 nativeValue48=uintBitsToFloat((floatBitsToUint((r4).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r4.xyzw=nativeValue48.xyzw;
vec4 nativeValue49=((r4).yyzw)+((r4).xxyz);r2.xzw=nativeValue49.xzw;
vec4 nativeValue50=((r2).xxzw)+(uintBitsToFloat(uvec4(0x358637bdu,0x00000000u,0x358637bdu,0x358637bdu)));r2.xzw=nativeValue50.xzw;
vec4 nativeValue51=((r2).xyzw)*(uintBitsToFloat(uvec4(0x3f000000u,0x41180000u,0x3f000000u,0x3f000000u)));r2.xyzw=nativeValue51.xyzw;
vec4 nativeValue52=fract((r2).xxzw);r2.xzw=nativeValue52.xzw;
vec4 nativeValue53=((r3).xxyz)*((r2).xxzw);r2.xzw=nativeValue53.xzw;
vec4 nativeValue54=((r2).xxzx)+((r2).xxzx);r2.xz=nativeValue54.xz;
vec4 nativeValue55=((r2).zzzz)+((r2).xxxx);r2.x=nativeValue55.x;
vec4 nativeValue56=sourceSat(fma((r2).wwww,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r2).xxxx));r2.x=nativeValue56.x;
vec4 nativeValue57=((r2).xxxx)+(uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)));r1.z=nativeValue57.z;
vec4 nativeValue58=uintBitsToFloat(floatBitsToUint((r0).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.w=nativeValue58.w;
vec4 nativeValue59=vec4(floatBitsToUint((r0).wwww));r2.x=nativeValue59.x;
vec4 nativeValue60=fma((r2).xxxx,uintBitsToFloat(uvec4(0x30000000u,0x30000000u,0x30000000u,0x30000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r3.x=nativeValue60.x;
vec4 nativeValue61=uintBitsToFloat(floatBitsToUint((r0).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.w=nativeValue61.w;
vec4 nativeValue62=vec4(floatBitsToUint((r0).wwww));r2.x=nativeValue62.x;
vec4 nativeValue63=fma((r2).xxxx,uintBitsToFloat(uvec4(0x30000000u,0x30000000u,0x30000000u,0x30000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r3.y=nativeValue63.y;
vec4 nativeValue64=uintBitsToFloat(floatBitsToUint((r0).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.w=nativeValue64.w;
vec4 nativeValue65=vec4(floatBitsToUint((r0).wwww));r0.w=nativeValue65.w;
vec4 nativeValue66=fma((r0).wwww,uintBitsToFloat(uvec4(0x30000000u,0x30000000u,0x30000000u,0x30000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r3.z=nativeValue66.z;
vec4 nativeValue67=vec4(dot(((r3).xyzx).xyz,((r3).xyzx).xyz));r0.w=nativeValue67.w;
vec4 nativeValue68=inversesqrt((r0).wwww);r0.w=nativeValue68.w;
vec4 nativeValue69=((r0).wwww)*((r3).xxyz);r2.xzw=nativeValue69.xzw;
vec4 nativeValue70=sourceMax((r2).yyyy,uintBitsToFloat(uvec4(0x3a83126fu,0x3a83126fu,0x3a83126fu,0x3a83126fu)));r0.w=nativeValue70.w;
vec4 nativeValue71=((r0).wwww)*((r2).xzwx);r2.xyz=nativeValue71.xyz;
vec4 nativeValue72=vec4(dot(((r2).xyzx).xyz,((r2).xyzx).xyz));r0.w=nativeValue72.w;
vec4 nativeValue73=inversesqrt((r0).wwww);r0.w=nativeValue73.w;
vec4 nativeValue74=((r0).wwww)*((r2).xyzx);r3.xyz=nativeValue74.xyz;
vec4 nativeValue75=((r3).xyzx)+((r3).xyzx);r3.xyz=nativeValue75.xyz;
vec4 nativeValue76=((C_cb9[int(floatBitsToInt(r0).z)+0]).zxyz)*((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy);r4.xyz=nativeValue76.xyz;
vec4 nativeValue77=fma((C_cb9[int(floatBitsToInt(r0).z)+0]).yzxy,(C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz,-((r4).xyzx));r4.xyz=nativeValue77.xyz;
vec4 nativeValue78=vec4(dot(((C_cb9[int(floatBitsToInt(r0).z)+0]).xyzx).xyz,((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx).xyz));r0.w=nativeValue78.w;
vec4 nativeValue79=-((r0).wwww);r4.w=nativeValue79.w;
vec4 nativeValue80=(C_cb9[int(floatBitsToInt(r0).z)+0]).xyzx;r5.xyz=nativeValue80.xyz;
vec4 nativeValue81=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r5.w=nativeValue81.w;
vec4 nativeValue82=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r5).xyzw,(r4).xyzw);r4.xyzw=nativeValue82.xyzw;
vec4 nativeValue83=((r4).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz));r5.xyz=nativeValue83.xyz;
vec4 nativeValue84=fma(-((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy),(r4).zxyz,-((r5).xyzx));r5.xyz=nativeValue84.xyz;
vec4 nativeValue85=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r4).xyzx,(r5).xyzx);r4.xyz=nativeValue85.xyz;
vec4 nativeValue86=fma((r4).wwww,-((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx),(r4).xyzx);r4.xyz=nativeValue86.xyz;
vec4 nativeValue87=((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz));r5.xyz=nativeValue87.xyz;
vec4 nativeValue88=fma(-((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy),(C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz,-((r5).xyzx));r5.xyz=nativeValue88.xyz;
vec4 nativeValue89=vec4(dot((-((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx)).xyz,((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx).xyz));r0.w=nativeValue89.w;
vec4 nativeValue90=-((r0).wwww);r6.w=nativeValue90.w;
vec4 nativeValue91=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx,(r5).xyzx);r6.xyz=nativeValue91.xyz;
vec4 nativeValue92=(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x3f800000u)))*((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzw);r5.xyzw=nativeValue92.xyzw;
vec4 nativeValue93=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r5).xyzw,(r6).xyzw);r5.xyzw=nativeValue93.xyzw;
vec4 nativeValue94=((C_cb9[int(floatBitsToInt(r0).y)+0]).zxyz)*((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy);r6.xyz=nativeValue94.xyz;
vec4 nativeValue95=fma((C_cb9[int(floatBitsToInt(r0).y)+0]).yzxy,(C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz,-((r6).xyzx));r6.xyz=nativeValue95.xyz;
vec4 nativeValue96=vec4(dot(((C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx).xyz,((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx).xyz));r0.w=nativeValue96.w;
vec4 nativeValue97=-((r0).wwww);r6.w=nativeValue97.w;
vec4 nativeValue98=(C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx;r7.xyz=nativeValue98.xyz;
vec4 nativeValue99=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r7.w=nativeValue99.w;
vec4 nativeValue100=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r7).xyzw,(r6).xyzw);r6.xyzw=nativeValue100.xyzw;
vec4 nativeValue101=((r6).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz));r7.xyz=nativeValue101.xyz;
vec4 nativeValue102=fma(-((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy),(r6).zxyz,-((r7).xyzx));r7.xyz=nativeValue102.xyz;
vec4 nativeValue103=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r6).xyzx,(r7).xyzx);r6.xyz=nativeValue103.xyz;
vec4 nativeValue104=fma((r6).wwww,-((C_cb9[int(floatBitsToInt(r0).z)+32]).xxyz),(r6).xxyz);r0.yzw=nativeValue104.yzw;
vec4 nativeValue105=((r0).yyzw)+(-((r4).xxyz));r0.yzw=nativeValue105.yzw;
vec4 nativeValue106=((r2).zxyz)*(-((r5).yzxy));r4.xyz=nativeValue106.xyz;
vec4 nativeValue107=fma((r2).yzxy,-((r5).zxyz),-((r4).xyzx));r4.xyz=nativeValue107.xyz;
vec4 nativeValue108=vec4(dot(((r2).xyzx).xyz,(-((r5).xyzx)).xyz));r2.w=nativeValue108.w;
vec4 nativeValue109=-((r2).wwww);r4.w=nativeValue109.w;
vec4 nativeValue110=((r2).xyzx)*((r5).wwww);r2.xyz=nativeValue110.xyz;
vec4 nativeValue111=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.w=nativeValue111.w;
vec4 nativeValue112=((r2).xyzw)+((r4).xyzw);r2.xyzw=nativeValue112.xyzw;
vec4 nativeValue113=((r2).yzxy)*((r5).zxyz);r4.xyz=nativeValue113.xyz;
vec4 nativeValue114=fma((r5).yzxy,(r2).zxyz,-((r4).xyzx));r4.xyz=nativeValue114.xyz;
vec4 nativeValue115=fma((r5).wwww,(r2).xyzx,(r4).xyzx);r2.xyz=nativeValue115.xyz;
vec4 nativeValue116=fma((r2).wwww,(r5).xyzx,(r2).xyzx);r2.xyz=nativeValue116.xyz;
vec4 nativeValue117=((r0).yzwy)+((r2).xyzx);r2.xyz=nativeValue117.xyz;
vec4 nativeValue118=((r3).zzxy)*(-((r5).yyzx));r0.yzw=nativeValue118.yzw;
vec4 nativeValue119=fma((r3).yzxy,-((r5).zxyz),-((r0).yzwy));r4.xyz=nativeValue119.xyz;
vec4 nativeValue120=vec4(dot(((r3).xyzx).xyz,(-((r5).xyzx)).xyz));r0.y=nativeValue120.y;
vec4 nativeValue121=-((r0).yyyy);r4.w=nativeValue121.w;
vec4 nativeValue122=((r3).xyzx)*((r5).wwww);r3.xyz=nativeValue122.xyz;
vec4 nativeValue123=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r3.w=nativeValue123.w;
vec4 nativeValue124=((r3).xyzw)+((r4).xyzw);r3.xyzw=nativeValue124.xyzw;
vec4 nativeValue125=((r3).yyzx)*((r5).zzxy);r0.yzw=nativeValue125.yzw;
vec4 nativeValue126=fma((r5).yyzx,(r3).zzxy,-((r0).yyzw));r0.yzw=nativeValue126.yzw;
vec4 nativeValue127=fma((r5).wwww,(r3).xxyz,(r0).yyzw);r0.yzw=nativeValue127.yzw;
vec4 nativeValue128=fma((r3).wwww,(r5).xyzx,(r0).yzwy);r3.xyz=nativeValue128.xyz;
vec4 nativeValue129=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000003u,0x00000003u,0x00000003u,0x00000003u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).xxxx));r0.x=nativeValue129.x;
vec4 nativeValue130=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r3.w=nativeValue130.w;
uint nativeUavAddress131=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress131<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress131]=(r3).xyzw;
vec4 nativeValue132=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000001u,0x00000002u,0x00000000u)))));r0.yz=nativeValue132.yz;
vec4 nativeValue133=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.w=nativeValue133.w;
uint nativeUavAddress134=(floatBitsToUint((r0).yyyy)).x;
if(nativeUavAddress134<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress134]=(r2).xyzw;
vec4 nativeValue135=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.x=nativeValue135.x;
uint nativeUavAddress136=(floatBitsToUint((r0).zzzz)).x;
if(nativeUavAddress136<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress136]=(r1).xyzw;
}
return;
}

void main(){d2SourceCompute();}
