#version 430
layout(local_size_x=64,local_size_y=1,local_size_z=1)in;
uniform vec4 C_cb0[140];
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
vec4 nativeValue14=((r0).wwww)+((C_cb0[19]).xxxx);r1.w=nativeValue14.w;
vec4 nativeValue15=((r1).wwww)+((C_cb0[21]).xxxx);r0.w=nativeValue15.w;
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
vec4 nativeValue28=((r2).xxxx)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r2.y=nativeValue28.y;
vec4 nativeValue29=uintBitsToFloat(floatBitsToUint((r0).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.w=nativeValue29.w;
vec4 nativeValue30=vec4(floatBitsToUint((r0).wwww));r3.x=nativeValue30.x;
vec4 nativeValue31=((r3).xxxx)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r2.z=nativeValue31.z;
vec4 nativeValue32=uintBitsToFloat(floatBitsToUint((r0).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.w=nativeValue32.w;
vec4 nativeValue33=vec4(floatBitsToUint((r0).wwww));r3.x=nativeValue33.x;
vec4 nativeValue34=((r3).xxxx)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r2.w=nativeValue34.w;
vec4 nativeValue35=uintBitsToFloat(floatBitsToUint((r0).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.w=nativeValue35.w;
vec4 nativeValue36=vec4(floatBitsToUint((r0).wwww));r3.x=nativeValue36.x;
vec4 nativeValue37=uintBitsToFloat(floatBitsToUint((r0).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.w=nativeValue37.w;
vec4 nativeValue38=vec4(floatBitsToUint((r0).wwww));r3.y=nativeValue38.y;
vec4 nativeValue39=uintBitsToFloat(floatBitsToUint((r0).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.w=nativeValue39.w;
vec4 nativeValue40=vec4(floatBitsToUint((r0).wwww));r3.z=nativeValue40.z;
vec4 nativeValue41=((r3).xyzx)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x00000000u)));r4.xyz=nativeValue41.xyz;
vec4 nativeValue42=fma((r3).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x2f52a6c2u,0xb1d6260cu)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0xbe48c6d6u,0x428295f4u)));r3.zw=nativeValue42.zw;
vec4 nativeValue43=fma((r3).xxxx,uintBitsToFloat(uvec4(0x2e800000u,0xb2491ec0u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0x414c176cu,0x00000000u,0x00000000u)));r5.xy=nativeValue43.xy;
vec4 nativeValue44=((r4).xxxx)*((r4).xxxx);r5.z=nativeValue44.z;
vec4 nativeValue45=fma((r3).zzzw,(r5).zzzz,(r5).xxxy);r3.zw=nativeValue45.zw;
vec4 nativeValue46=uintBitsToFloat(uvec4(greaterThanEqual((r3).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x4f2aaab0u,0x4f800000u,0x00000000u))))*0xffffffffu);r5.xyz=nativeValue46.xyz;
vec4 nativeValue47=uintBitsToFloat((floatBitsToUint((r5).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r5.xyz=nativeValue47.xyz;
vec4 nativeValue48=((r5).yzyy)+((r5).xyxx);r5.xy=nativeValue48.xy;
vec4 nativeValue49=((r5).xyxx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x00000000u,0x00000000u)));r5.xy=nativeValue49.xy;
vec4 nativeValue50=((r5).xyxx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x00000000u,0x00000000u)));r5.xy=nativeValue50.xy;
vec4 nativeValue51=fract((r5).xyxx);r5.xy=nativeValue51.xy;
vec4 nativeValue52=((r3).zzwz)*((r5).xxyx);r3.xz=nativeValue52.xz;
vec4 nativeValue53=((r3).xxzx)*(uintBitsToFloat(uvec4(0x40000000u,0x00000000u,0x40000000u,0x00000000u)));r3.xz=nativeValue53.xz;
vec4 nativeValue54=((r3).zzzz)+((r3).xxxx);r3.x=nativeValue54.x;
vec4 nativeValue55=sourceSat(((r3).xxxx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu))));r3.x=nativeValue55.x;
vec4 nativeValue56=((r3).xxxx)*(uintBitsToFloat(uvec4(0x41400000u,0x41400000u,0x41400000u,0x41400000u)));r3.x=nativeValue56.x;
vec4 nativeValue57=fma((r3).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x2ecccccdu,0x30b15f16u)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0xc0915f16u)));r3.zw=nativeValue57.zw;
vec4 nativeValue58=uintBitsToFloat(uvec4(greaterThanEqual((r3).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x4f62221du,0x4f800000u,0x00000000u))))*0xffffffffu);r5.xyz=nativeValue58.xyz;
vec4 nativeValue59=uintBitsToFloat((floatBitsToUint((r5).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r5.xyz=nativeValue59.xyz;
vec4 nativeValue60=((r5).yzyy)+((r5).xyxx);r5.xy=nativeValue60.xy;
vec4 nativeValue61=((r5).xyxx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x00000000u,0x00000000u)));r5.xy=nativeValue61.xy;
vec4 nativeValue62=((r5).xyxx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x00000000u,0x00000000u)));r5.xy=nativeValue62.xy;
vec4 nativeValue63=fract((r5).xyxx);r5.xy=nativeValue63.xy;
vec4 nativeValue64=((r3).zzwz)*((r5).xxyx);r3.yz=nativeValue64.yz;
vec4 nativeValue65=((r3).yyzy)*(uintBitsToFloat(uvec4(0x00000000u,0x40000000u,0x40000000u,0x00000000u)));r3.yz=nativeValue65.yz;
vec4 nativeValue66=((r3).zzzz)+((r3).yyyy);r3.y=nativeValue66.y;
vec4 nativeValue67=sourceSat(((r3).yyyy)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu))));r3.y=nativeValue67.y;
vec4 nativeValue68=fma((r3).yyyy,uintBitsToFloat(uvec4(0x40800000u,0x40800000u,0x40800000u,0x40800000u)),uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)));r2.x=nativeValue68.x;
vec4 nativeValue69=uintBitsToFloat(floatBitsToUint((r0).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.w=nativeValue69.w;
vec4 nativeValue70=vec4(floatBitsToUint((r0).wwww));r3.y=nativeValue70.y;
vec4 nativeValue71=fma((r3).yyyy,uintBitsToFloat(uvec4(0x30000000u,0x30000000u,0x30000000u,0x30000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r5.x=nativeValue71.x;
vec4 nativeValue72=uintBitsToFloat(floatBitsToUint((r0).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.w=nativeValue72.w;
vec4 nativeValue73=vec4(floatBitsToUint((r0).wwww));r3.y=nativeValue73.y;
vec4 nativeValue74=fma((r3).yyyy,uintBitsToFloat(uvec4(0x30000000u,0x30000000u,0x30000000u,0x30000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r5.y=nativeValue74.y;
vec4 nativeValue75=uintBitsToFloat(floatBitsToUint((r0).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.w=nativeValue75.w;
vec4 nativeValue76=vec4(floatBitsToUint((r0).wwww));r0.w=nativeValue76.w;
vec4 nativeValue77=fma((r0).wwww,uintBitsToFloat(uvec4(0x30000000u,0x30000000u,0x30000000u,0x30000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r5.z=nativeValue77.z;
vec4 nativeValue78=vec4(dot(((r5).xyzx).xyz,((r5).xyzx).xyz));r0.w=nativeValue78.w;
vec4 nativeValue79=inversesqrt((r0).wwww);r0.w=nativeValue79.w;
vec4 nativeValue80=((r0).wwww)*((r5).xxyz);r3.yzw=nativeValue80.yzw;
vec4 nativeValue81=((r3).yyzw)*(uintBitsToFloat(uvec4(0x00000000u,0x3e800000u,0x3e800000u,0x3e800000u)));r3.yzw=nativeValue81.yzw;
vec4 nativeValue82=vec4(dot(((r3).yzwy).xyz,((r3).yzwy).xyz));r0.w=nativeValue82.w;
vec4 nativeValue83=inversesqrt((r0).wwww);r0.w=nativeValue83.w;
vec4 nativeValue84=((r0).wwww)*((r3).yzwy);r5.xyz=nativeValue84.xyz;
vec4 nativeValue85=((r3).xxxx)*((r5).xyzx);r5.xyz=nativeValue85.xyz;
vec4 nativeValue86=((C_cb9[int(floatBitsToInt(r0).z)+0]).zxyz)*((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy);r6.xyz=nativeValue86.xyz;
vec4 nativeValue87=fma((C_cb9[int(floatBitsToInt(r0).z)+0]).yzxy,(C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz,-((r6).xyzx));r6.xyz=nativeValue87.xyz;
vec4 nativeValue88=vec4(dot(((C_cb9[int(floatBitsToInt(r0).z)+0]).xyzx).xyz,((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx).xyz));r0.w=nativeValue88.w;
vec4 nativeValue89=-((r0).wwww);r6.w=nativeValue89.w;
vec4 nativeValue90=(C_cb9[int(floatBitsToInt(r0).z)+0]).xyzx;r7.xyz=nativeValue90.xyz;
vec4 nativeValue91=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r7.w=nativeValue91.w;
vec4 nativeValue92=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r7).xyzw,(r6).xyzw);r6.xyzw=nativeValue92.xyzw;
vec4 nativeValue93=((r6).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz));r7.xyz=nativeValue93.xyz;
vec4 nativeValue94=fma(-((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy),(r6).zxyz,-((r7).xyzx));r7.xyz=nativeValue94.xyz;
vec4 nativeValue95=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r6).xyzx,(r7).xyzx);r6.xyz=nativeValue95.xyz;
vec4 nativeValue96=fma((r6).wwww,-((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx),(r6).xyzx);r6.xyz=nativeValue96.xyz;
vec4 nativeValue97=((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz));r7.xyz=nativeValue97.xyz;
vec4 nativeValue98=fma(-((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy),(C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz,-((r7).xyzx));r7.xyz=nativeValue98.xyz;
vec4 nativeValue99=vec4(dot((-((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx)).xyz,((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx).xyz));r0.w=nativeValue99.w;
vec4 nativeValue100=-((r0).wwww);r8.w=nativeValue100.w;
vec4 nativeValue101=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx,(r7).xyzx);r8.xyz=nativeValue101.xyz;
vec4 nativeValue102=(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x3f800000u)))*((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzw);r7.xyzw=nativeValue102.xyzw;
vec4 nativeValue103=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r7).xyzw,(r8).xyzw);r7.xyzw=nativeValue103.xyzw;
vec4 nativeValue104=((C_cb9[int(floatBitsToInt(r0).y)+0]).zxyz)*((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy);r8.xyz=nativeValue104.xyz;
vec4 nativeValue105=fma((C_cb9[int(floatBitsToInt(r0).y)+0]).yzxy,(C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz,-((r8).xyzx));r8.xyz=nativeValue105.xyz;
vec4 nativeValue106=vec4(dot(((C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx).xyz,((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx).xyz));r0.w=nativeValue106.w;
vec4 nativeValue107=-((r0).wwww);r8.w=nativeValue107.w;
vec4 nativeValue108=(C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx;r9.xyz=nativeValue108.xyz;
vec4 nativeValue109=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r9.w=nativeValue109.w;
vec4 nativeValue110=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r9).xyzw,(r8).xyzw);r8.xyzw=nativeValue110.xyzw;
vec4 nativeValue111=((r8).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz));r9.xyz=nativeValue111.xyz;
vec4 nativeValue112=fma(-((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy),(r8).zxyz,-((r9).xyzx));r9.xyz=nativeValue112.xyz;
vec4 nativeValue113=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r8).xyzx,(r9).xyzx);r8.xyz=nativeValue113.xyz;
vec4 nativeValue114=fma((r8).wwww,-((C_cb9[int(floatBitsToInt(r0).z)+32]).xxyz),(r8).xxyz);r0.yzw=nativeValue114.yzw;
vec4 nativeValue115=((r0).yyzw)+(-((r6).xxyz));r0.yzw=nativeValue115.yzw;
vec4 nativeValue116=((r3).wyzw)*(-((r7).yzxy));r6.xyz=nativeValue116.xyz;
vec4 nativeValue117=fma((r3).zwyz,-((r7).zxyz),-((r6).xyzx));r6.xyz=nativeValue117.xyz;
vec4 nativeValue118=vec4(dot(((r3).yzwy).xyz,(-((r7).xyzx)).xyz));r3.x=nativeValue118.x;
vec4 nativeValue119=-((r3).xxxx);r6.w=nativeValue119.w;
vec4 nativeValue120=((r3).yzwy)*((r7).wwww);r3.xyz=nativeValue120.xyz;
vec4 nativeValue121=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r3.w=nativeValue121.w;
vec4 nativeValue122=((r3).xyzw)+((r6).xyzw);r3.xyzw=nativeValue122.xyzw;
vec4 nativeValue123=((r3).yzxy)*((r7).zxyz);r6.xyz=nativeValue123.xyz;
vec4 nativeValue124=fma((r7).yzxy,(r3).zxyz,-((r6).xyzx));r6.xyz=nativeValue124.xyz;
vec4 nativeValue125=fma((r7).wwww,(r3).xyzx,(r6).xyzx);r3.xyz=nativeValue125.xyz;
vec4 nativeValue126=fma((r3).wwww,(r7).xyzx,(r3).xyzx);r3.xyz=nativeValue126.xyz;
vec4 nativeValue127=((r0).yzwy)+((r3).xyzx);r3.xyz=nativeValue127.xyz;
vec4 nativeValue128=((r5).zzxy)*(-((r7).yyzx));r0.yzw=nativeValue128.yzw;
vec4 nativeValue129=fma((r5).yzxy,-((r7).zxyz),-((r0).yzwy));r6.xyz=nativeValue129.xyz;
vec4 nativeValue130=vec4(dot(((r5).xyzx).xyz,(-((r7).xyzx)).xyz));r0.y=nativeValue130.y;
vec4 nativeValue131=-((r0).yyyy);r6.w=nativeValue131.w;
vec4 nativeValue132=((r5).xyzx)*((r7).wwww);r5.xyz=nativeValue132.xyz;
vec4 nativeValue133=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r5.w=nativeValue133.w;
vec4 nativeValue134=((r5).xyzw)+((r6).xyzw);r5.xyzw=nativeValue134.xyzw;
vec4 nativeValue135=((r5).yyzx)*((r7).zzxy);r0.yzw=nativeValue135.yzw;
vec4 nativeValue136=fma((r7).yyzx,(r5).zzxy,-((r0).yyzw));r0.yzw=nativeValue136.yzw;
vec4 nativeValue137=fma((r7).wwww,(r5).xxyz,(r0).yyzw);r0.yzw=nativeValue137.yzw;
vec4 nativeValue138=fma((r5).wwww,(r7).xxyz,(r0).yyzw);r0.yzw=nativeValue138.yzw;
vec4 nativeValue139=((r0).yzwy)+(-((C_cb0[139]).xyzx));r5.xyz=nativeValue139.xyz;
vec4 nativeValue140=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000005u,0x00000005u,0x00000005u,0x00000005u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).xxxx));r0.x=nativeValue140.x;
vec4 nativeValue141=uintBitsToFloat(uvec4(0x47c35000u,0x47c35000u,0x47c35000u,0x47c35000u));r5.w=nativeValue141.w;
uint nativeUavAddress142=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress142<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress142]=(r5).xyzw;
vec4 nativeValue143=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r5.xyzw=nativeValue143.xyzw;
vec4 nativeValue144=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r3.w=nativeValue144.w;
uint nativeUavAddress145=(floatBitsToUint((r5).xxxx)).x;
if(nativeUavAddress145<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress145]=(r3).xyzw;
vec4 nativeValue146=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.xyz=nativeValue146.xyz;
uint nativeUavAddress147=(floatBitsToUint((r5).yyyy)).x;
if(nativeUavAddress147<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress147]=(r1).xyzw;
uint nativeUavAddress148=(floatBitsToUint((r5).zzzz)).x;
if(nativeUavAddress148<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress148]=(r2).xyzw;
vec4 nativeValue149=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r4.w=nativeValue149.w;
uint nativeUavAddress150=(floatBitsToUint((r5).wwww)).x;
if(nativeUavAddress150<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress150]=(r4).xyzw;
}
return;
}

void main(){d2SourceCompute();}
