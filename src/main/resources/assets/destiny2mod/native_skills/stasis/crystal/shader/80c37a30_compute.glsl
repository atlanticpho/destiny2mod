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
vec4 nativeValue30=((r0).wwww)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r1.w=nativeValue30.w;
vec4 nativeValue31=((r2).xyzx)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x00000000u)));r3.xyz=nativeValue31.xyz;
vec4 nativeValue32=fma((r2).xxxx,uintBitsToFloat(uvec4(0x2d4ccccdu,0x2d4ccccdu,0x2d4ccccdu,0x2d4ccccdu)),uintBitsToFloat(uvec4(0x3d4ccccdu,0x3d4ccccdu,0x3d4ccccdu,0x3d4ccccdu)));r2.x=nativeValue32.x;
vec4 nativeValue33=fma((r2).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x2ecccccdu,0x30b15f16u)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0xc0915f16u)));r2.zw=nativeValue33.zw;
vec4 nativeValue34=uintBitsToFloat(uvec4(greaterThanEqual((r2).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x4f62221du,0x4f800000u,0x00000000u))))*0xffffffffu);r4.xyz=nativeValue34.xyz;
vec4 nativeValue35=uintBitsToFloat((floatBitsToUint((r4).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r4.xyz=nativeValue35.xyz;
vec4 nativeValue36=((r4).yzyy)+((r4).xyxx);r4.xy=nativeValue36.xy;
vec4 nativeValue37=((r4).xyxx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x00000000u,0x00000000u)));r4.xy=nativeValue37.xy;
vec4 nativeValue38=((r4).xyxx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x00000000u,0x00000000u)));r4.xy=nativeValue38.xy;
vec4 nativeValue39=fract((r4).xyxx);r4.xy=nativeValue39.xy;
vec4 nativeValue40=((r2).zzwz)*((r4).xxyx);r2.yz=nativeValue40.yz;
vec4 nativeValue41=((r2).yyzy)*(uintBitsToFloat(uvec4(0x00000000u,0x40000000u,0x40000000u,0x00000000u)));r2.yz=nativeValue41.yz;
vec4 nativeValue42=((r2).zzzz)+((r2).yyyy);r2.y=nativeValue42.y;
vec4 nativeValue43=sourceSat(((r2).yyyy)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu))));r2.y=nativeValue43.y;
vec4 nativeValue44=fma((r2).yyyy,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),uintBitsToFloat(uvec4(0x40800000u,0x40800000u,0x40800000u,0x40800000u)));r1.z=nativeValue44.z;
vec4 nativeValue45=(uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)))+((C_cb10[0]).xxxx);r2.y=nativeValue45.y;
vec4 nativeValue46=intBitsToFloat(sourceFtoi((r2).yyyy));r2.y=nativeValue46.y;
vec4 nativeValue47=fma((r0).wwww,uintBitsToFloat(uvec4(0x2e19999au,0xaf400000u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x3dcccccdu,0x3f000000u,0x00000000u,0x00000000u)));r4.xyz=nativeValue47.xyz;
vec4 nativeValue48=((r4).zzyy)*(-((C_cb9[int(floatBitsToInt(r2).y)+32]).zxyx));r5.xyzw=nativeValue48.xyzw;
vec4 nativeValue49=fma(-((r4).zyzz),-((C_cb9[int(floatBitsToInt(r2).y)+32]).yzxy),(r5).xyzx);r6.xyz=nativeValue49.xyz;
vec4 nativeValue50=-((r5).wwww);r6.w=nativeValue50.w;
vec4 nativeValue51=((r4).yzzy)*((C_cb9[int(floatBitsToInt(r2).y)+32]).wwww);r5.xyz=nativeValue51.xyz;
vec4 nativeValue52=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r5.w=nativeValue52.w;
vec4 nativeValue53=((r5).xyzw)+((r6).xyzw);r5.xyzw=nativeValue53.xyzw;
vec4 nativeValue54=((r5).yyzx)*((C_cb9[int(floatBitsToInt(r2).y)+32]).zzxy);r4.yzw=nativeValue54.yzw;
vec4 nativeValue55=fma((C_cb9[int(floatBitsToInt(r2).y)+32]).yyzx,(r5).zzxy,-((r4).yyzw));r4.yzw=nativeValue55.yzw;
vec4 nativeValue56=fma((C_cb9[int(floatBitsToInt(r2).y)+32]).wwww,(r5).xxyz,(r4).yyzw);r4.yzw=nativeValue56.yzw;
vec4 nativeValue57=fma((r5).wwww,(C_cb9[int(floatBitsToInt(r2).y)+32]).xxyz,(r4).yyzw);r4.yzw=nativeValue57.yzw;
vec4 nativeValue58=((r4).yyzw)+((C_cb9[int(floatBitsToInt(r2).y)+0]).xxyz);r4.yzw=nativeValue58.yzw;
vec4 nativeValue59=fma((r0).wwww,uintBitsToFloat(uvec4(0x2ea50657u,0x3048420fu,0x2f129931u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0xbf90e6c9u,0x3edacd9fu,0x00000000u)));r5.xyz=nativeValue59.xyz;
vec4 nativeValue60=uintBitsToFloat(uvec4(greaterThanEqual((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x4ece81aau,0x4f1c28f6u,0x4f800000u))))*0xffffffffu);r6.xyzw=nativeValue60.xyzw;
vec4 nativeValue61=uintBitsToFloat((floatBitsToUint((r6).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r6.xyzw=nativeValue61.xyzw;
vec4 nativeValue62=((r6).yzwy)+((r6).xyzx);r6.xyz=nativeValue62.xyz;
vec4 nativeValue63=((r6).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r6.xyz=nativeValue63.xyz;
vec4 nativeValue64=((r6).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r6.xyz=nativeValue64.xyz;
vec4 nativeValue65=fract((r6).xyzx);r6.xyz=nativeValue65.xyz;
vec4 nativeValue66=((r5).xyzx)*((r6).xyzx);r5.xyz=nativeValue66.xyz;
vec4 nativeValue67=((r5).xxxy)+((r5).xxxy);r2.zw=nativeValue67.zw;
vec4 nativeValue68=((r2).wwww)+((r2).zzzz);r0.w=nativeValue68.w;
vec4 nativeValue69=sourceSat(fma((r5).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r0).wwww));r0.w=nativeValue69.w;
vec4 nativeValue70=fma((r0).wwww,uintBitsToFloat(uvec4(0x40c00000u,0x40c00000u,0x40c00000u,0x40c00000u)),uintBitsToFloat(uvec4(0xc0400000u,0xc0400000u,0xc0400000u,0xc0400000u)));r5.w=nativeValue70.w;
vec4 nativeValue71=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue71.z;
vec4 nativeValue72=vec4(floatBitsToUint((r0).zzzz));r0.w=nativeValue72.w;
vec4 nativeValue73=fma((r0).wwww,uintBitsToFloat(uvec4(0x30000000u,0x30000000u,0x30000000u,0x30000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r6.x=nativeValue73.x;
vec4 nativeValue74=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue74.z;
vec4 nativeValue75=vec4(floatBitsToUint((r0).zzzz));r0.w=nativeValue75.w;
vec4 nativeValue76=fma((r0).wwww,uintBitsToFloat(uvec4(0x30000000u,0x30000000u,0x30000000u,0x30000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r6.y=nativeValue76.y;
vec4 nativeValue77=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue77.z;
vec4 nativeValue78=vec4(floatBitsToUint((r0).zzzz));r0.z=nativeValue78.z;
vec4 nativeValue79=fma((r0).zzzz,uintBitsToFloat(uvec4(0x30000000u,0x30000000u,0x30000000u,0x30000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r6.z=nativeValue79.z;
vec4 nativeValue80=vec4(dot(((r6).xyzx).xyz,((r6).xyzx).xyz));r0.z=nativeValue80.z;
vec4 nativeValue81=inversesqrt((r0).zzzz);r0.z=nativeValue81.z;
vec4 nativeValue82=((r0).zzzz)*((r6).xyzx);r6.xyz=nativeValue82.xyz;
vec4 nativeValue83=((r2).xxxx)*((r6).xxyz);r2.xzw=nativeValue83.xzw;
vec4 nativeValue84=vec4(dot(((r2).xzwx).xyz,((r2).xzwx).xyz));r0.z=nativeValue84.z;
vec4 nativeValue85=inversesqrt((r0).zzzz);r0.z=nativeValue85.z;
vec4 nativeValue86=((r0).zzzz)*((r2).xzwx);r6.xyz=nativeValue86.xyz;
vec4 nativeValue87=((r4).xxxx)*((r6).xyzx);r6.xyz=nativeValue87.xyz;
vec4 nativeValue88=((C_cb9[int(floatBitsToInt(r0).y)+0]).zxyz)*((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy);r7.xyz=nativeValue88.xyz;
vec4 nativeValue89=fma((C_cb9[int(floatBitsToInt(r0).y)+0]).yzxy,(C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz,-((r7).xyzx));r7.xyz=nativeValue89.xyz;
vec4 nativeValue90=vec4(dot(((C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx).xyz,((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx).xyz));r0.z=nativeValue90.z;
vec4 nativeValue91=-((r0).zzzz);r7.w=nativeValue91.w;
vec4 nativeValue92=(C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx;r8.xyz=nativeValue92.xyz;
vec4 nativeValue93=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r8.w=nativeValue93.w;
vec4 nativeValue94=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r8).xyzw,(r7).xyzw);r7.xyzw=nativeValue94.xyzw;
vec4 nativeValue95=((r7).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz));r8.xyz=nativeValue95.xyz;
vec4 nativeValue96=fma(-((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy),(r7).zxyz,-((r8).xyzx));r8.xyz=nativeValue96.xyz;
vec4 nativeValue97=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r7).xyzx,(r8).xyzx);r7.xyz=nativeValue97.xyz;
vec4 nativeValue98=fma((r7).wwww,-((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx),(r7).xyzx);r7.xyz=nativeValue98.xyz;
vec4 nativeValue99=((C_cb9[int(floatBitsToInt(r2).y)+32]).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz));r8.xyz=nativeValue99.xyz;
vec4 nativeValue100=fma(-((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy),(C_cb9[int(floatBitsToInt(r2).y)+32]).zxyz,-((r8).xyzx));r8.xyz=nativeValue100.xyz;
vec4 nativeValue101=vec4(dot((-((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx)).xyz,((C_cb9[int(floatBitsToInt(r2).y)+32]).xyzx).xyz));r0.z=nativeValue101.z;
vec4 nativeValue102=-((r0).zzzz);r9.w=nativeValue102.w;
vec4 nativeValue103=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(C_cb9[int(floatBitsToInt(r2).y)+32]).xyzx,(r8).xyzx);r9.xyz=nativeValue103.xyz;
vec4 nativeValue104=(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x3f800000u)))*((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzw);r8.xyzw=nativeValue104.xyzw;
vec4 nativeValue105=fma((C_cb9[int(floatBitsToInt(r2).y)+32]).wwww,(r8).xyzw,(r9).xyzw);r8.xyzw=nativeValue105.xyzw;
vec4 nativeValue106=((r4).wyzw)*((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy);r9.xyz=nativeValue106.xyz;
vec4 nativeValue107=fma((r4).zwyz,(C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz,-((r9).xyzx));r9.xyz=nativeValue107.xyz;
vec4 nativeValue108=vec4(dot(((r4).yzwy).xyz,((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx).xyz));r0.z=nativeValue108.z;
vec4 nativeValue109=-((r0).zzzz);r9.w=nativeValue109.w;
vec4 nativeValue110=((r4).yzwy)*((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww);r4.xyz=nativeValue110.xyz;
vec4 nativeValue111=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r4.w=nativeValue111.w;
vec4 nativeValue112=((r4).xyzw)+((r9).xyzw);r4.xyzw=nativeValue112.xyzw;
vec4 nativeValue113=((r4).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz));r9.xyz=nativeValue113.xyz;
vec4 nativeValue114=fma(-((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy),(r4).zxyz,-((r9).xyzx));r9.xyz=nativeValue114.xyz;
vec4 nativeValue115=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r4).xyzx,(r9).xyzx);r4.xyz=nativeValue115.xyz;
vec4 nativeValue116=fma((r4).wwww,-((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx),(r4).xyzx);r4.xyz=nativeValue116.xyz;
vec4 nativeValue117=((r4).xyzx)+(-((r7).xyzx));r4.xyz=nativeValue117.xyz;
vec4 nativeValue118=((r2).wxzw)*(-((r8).yzxy));r7.xyz=nativeValue118.xyz;
vec4 nativeValue119=fma((r2).zwxz,-((r8).zxyz),-((r7).xyzx));r7.xyz=nativeValue119.xyz;
vec4 nativeValue120=vec4(dot(((r2).xzwx).xyz,(-((r8).xyzx)).xyz));r0.z=nativeValue120.z;
vec4 nativeValue121=-((r0).zzzz);r7.w=nativeValue121.w;
vec4 nativeValue122=((r2).xzwx)*((r8).wwww);r2.xyz=nativeValue122.xyz;
vec4 nativeValue123=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.w=nativeValue123.w;
vec4 nativeValue124=((r2).xyzw)+((r7).xyzw);r2.xyzw=nativeValue124.xyzw;
vec4 nativeValue125=((r2).yzxy)*((r8).zxyz);r7.xyz=nativeValue125.xyz;
vec4 nativeValue126=fma((r8).yzxy,(r2).zxyz,-((r7).xyzx));r7.xyz=nativeValue126.xyz;
vec4 nativeValue127=fma((r8).wwww,(r2).xyzx,(r7).xyzx);r2.xyz=nativeValue127.xyz;
vec4 nativeValue128=fma((r2).wwww,(r8).xyzx,(r2).xyzx);r2.xyz=nativeValue128.xyz;
vec4 nativeValue129=((r4).xyzx)+((r2).xyzx);r2.xyz=nativeValue129.xyz;
vec4 nativeValue130=((r6).zxyz)*(-((r8).yzxy));r4.xyz=nativeValue130.xyz;
vec4 nativeValue131=fma((r6).yzxy,-((r8).zxyz),-((r4).xyzx));r4.xyz=nativeValue131.xyz;
vec4 nativeValue132=vec4(dot(((r6).xyzx).xyz,(-((r8).xyzx)).xyz));r0.z=nativeValue132.z;
vec4 nativeValue133=-((r0).zzzz);r4.w=nativeValue133.w;
vec4 nativeValue134=((r6).xyzx)*((r8).wwww);r6.xyz=nativeValue134.xyz;
vec4 nativeValue135=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r6.w=nativeValue135.w;
vec4 nativeValue136=((r4).xyzw)+((r6).xyzw);r4.xyzw=nativeValue136.xyzw;
vec4 nativeValue137=((r4).yzxy)*((r8).zxyz);r6.xyz=nativeValue137.xyz;
vec4 nativeValue138=fma((r8).yzxy,(r4).zxyz,-((r6).xyzx));r6.xyz=nativeValue138.xyz;
vec4 nativeValue139=fma((r8).wwww,(r4).xyzx,(r6).xyzx);r4.xyz=nativeValue139.xyz;
vec4 nativeValue140=fma((r4).wwww,(r8).xyzx,(r4).xyzx);r4.xyz=nativeValue140.xyz;
vec4 nativeValue141=((r2).zxyz)*(-((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy));r6.xyz=nativeValue141.xyz;
vec4 nativeValue142=fma((r2).yzxy,-((C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz),-((r6).xyzx));r6.xyz=nativeValue142.xyz;
vec4 nativeValue143=vec4(dot(((r2).xyzx).xyz,(-((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx)).xyz));r0.z=nativeValue143.z;
vec4 nativeValue144=-((r0).zzzz);r6.w=nativeValue144.w;
vec4 nativeValue145=((r2).xyzx)*((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww);r7.xyz=nativeValue145.xyz;
vec4 nativeValue146=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r7.w=nativeValue146.w;
vec4 nativeValue147=((r6).xyzw)+((r7).xyzw);r6.xyzw=nativeValue147.xyzw;
vec4 nativeValue148=((r6).yzxy)*((C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz);r7.xyz=nativeValue148.xyz;
vec4 nativeValue149=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy,(r6).zxyz,-((r7).xyzx));r7.xyz=nativeValue149.xyz;
vec4 nativeValue150=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r6).xyzx,(r7).xyzx);r6.xyz=nativeValue150.xyz;
vec4 nativeValue151=fma((r6).wwww,(C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx,(r6).xyzx);r6.xyz=nativeValue151.xyz;
vec4 nativeValue152=((r6).xxyz)+((C_cb9[int(floatBitsToInt(r0).y)+0]).xxyz);r0.yzw=nativeValue152.yzw;
vec4 nativeValue153=((r0).yyzw)+(-((C_cb12[7]).xxyz));r0.yzw=nativeValue153.yzw;
vec4 nativeValue154=vec4(dot(((r0).yzwy).xyz,((r0).yzwy).xyz));r0.y=nativeValue154.y;
vec4 nativeValue155=sqrt((r0).yyyy);r5.y=nativeValue155.y;
vec4 nativeValue156=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000005u,0x00000005u,0x00000005u,0x00000005u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).xxxx));r0.x=nativeValue156.x;
vec4 nativeValue157=uintBitsToFloat(uvec4(0x47c35000u,0x47c35000u,0x47c35000u,0x47c35000u));r4.w=nativeValue157.w;
uint nativeUavAddress158=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress158<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress158]=(r4).xyzw;
vec4 nativeValue159=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r4.xyzw=nativeValue159.xyzw;
vec4 nativeValue160=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.w=nativeValue160.w;
uint nativeUavAddress161=(floatBitsToUint((r4).xxxx)).x;
if(nativeUavAddress161<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress161]=(r2).xyzw;
vec4 nativeValue162=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r5.xz=nativeValue162.xz;
uint nativeUavAddress163=(floatBitsToUint((r4).yyyy)).x;
if(nativeUavAddress163<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress163]=(r5).xyzw;
vec4 nativeValue164=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.x=nativeValue164.x;
uint nativeUavAddress165=(floatBitsToUint((r4).zzzz)).x;
if(nativeUavAddress165<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress165]=(r1).xyzw;
vec4 nativeValue166=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r3.w=nativeValue166.w;
uint nativeUavAddress167=(floatBitsToUint((r4).wwww)).x;
if(nativeUavAddress167<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress167]=(r3).xyzw;
}
return;
}

void main(){d2SourceCompute();}
