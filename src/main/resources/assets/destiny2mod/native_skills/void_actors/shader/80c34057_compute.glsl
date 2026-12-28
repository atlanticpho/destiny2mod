#version 430
layout(local_size_x=64,local_size_y=1,local_size_z=1)in;
uniform vec4 C_cb0[155];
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
vec4 r0,r1,r2,r3,r4,r5,r6,r7,r8;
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
vec4 nativeValue14=((r0).wwww)+((C_cb0[19]).xxxx);r1.z=nativeValue14.z;
vec4 nativeValue15=((r1).zzzz)+((C_cb0[21]).xxxx);r0.w=nativeValue15.w;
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
vec4 nativeValue30=((r2).xxxx)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r3.y=nativeValue30.y;
vec4 nativeValue31=fma((r2).xxxx,uintBitsToFloat(uvec4(0x30000000u,0x301440d1u,0x2e0fde2fu,0x00000000u)),uintBitsToFloat(uvec4(0x3f800000u,0x00000000u,0x3f5c0874u,0x00000000u)));r4.xyz=nativeValue31.xyz;
vec4 nativeValue32=uintBitsToFloat(uvec4(greaterThanEqual((r2).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x4eca3d71u,0x4f800000u))))*0xffffffffu);r2.xzw=nativeValue32.xzw;
vec4 nativeValue33=uintBitsToFloat((floatBitsToUint((r2).xxzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x00000000u,0x3f800000u,0x3f800000u)))));r2.xzw=nativeValue33.xzw;
vec4 nativeValue34=((r2).zzwz)+((r2).xxzx);r2.xz=nativeValue34.xz;
vec4 nativeValue35=((r2).xxzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x00000000u,0x358637bdu,0x00000000u)));r2.xz=nativeValue35.xz;
vec4 nativeValue36=((r2).xxzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x00000000u,0x3f000000u,0x00000000u)));r2.xz=nativeValue36.xz;
vec4 nativeValue37=fract((r2).xxzx);r2.xz=nativeValue37.xz;
vec4 nativeValue38=((r4).yyzy)*((r2).xxzx);r2.xz=nativeValue38.xz;
vec4 nativeValue39=((r2).xxzx)*(uintBitsToFloat(uvec4(0x40000000u,0x00000000u,0x40000000u,0x00000000u)));r2.xz=nativeValue39.xz;
vec4 nativeValue40=((r2).zzzz)+((r2).xxxx);r2.x=nativeValue40.x;
vec4 nativeValue41=((r2).xxxx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu)));r2.x=nativeValue41.x;
vec4 nativeValue42=sourceMin((r2).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r2.x=nativeValue42.x;
vec4 nativeValue43=fma((r2).xxxx,uintBitsToFloat(uvec4(0x40c00000u,0x40c00000u,0x40c00000u,0x40c00000u)),uintBitsToFloat(uvec4(0x40800000u,0x40800000u,0x40800000u,0x40800000u)));r2.x=nativeValue43.x;
vec4 nativeValue44=uintBitsToFloat(floatBitsToUint((r0).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.w=nativeValue44.w;
vec4 nativeValue45=vec4(floatBitsToUint((r0).wwww));r2.z=nativeValue45.z;
vec4 nativeValue46=fma((r2).zzzz,uintBitsToFloat(uvec4(0x30000000u,0x30000000u,0x30000000u,0x30000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r5.x=nativeValue46.x;
vec4 nativeValue47=uintBitsToFloat(floatBitsToUint((r0).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.w=nativeValue47.w;
vec4 nativeValue48=vec4(floatBitsToUint((r0).wwww));r2.z=nativeValue48.z;
vec4 nativeValue49=fma((r2).zzzz,uintBitsToFloat(uvec4(0x30000000u,0x30000000u,0x30000000u,0x30000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r5.y=nativeValue49.y;
vec4 nativeValue50=uintBitsToFloat(floatBitsToUint((r0).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.w=nativeValue50.w;
vec4 nativeValue51=vec4(floatBitsToUint((r0).wwww));r0.w=nativeValue51.w;
vec4 nativeValue52=fma((r0).wwww,uintBitsToFloat(uvec4(0x30000000u,0x30000000u,0x30000000u,0x30000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r5.z=nativeValue52.z;
vec4 nativeValue53=vec4(dot(((r5).xyzx).xyz,((r5).xyzx).xyz));r0.w=nativeValue53.w;
vec4 nativeValue54=inversesqrt((r0).wwww);r0.w=nativeValue54.w;
vec4 nativeValue55=((r0).wwww)*((r5).xxyz);r4.yzw=nativeValue55.yzw;
vec4 nativeValue56=((r2).xxxx)*((r4).yyzw);r2.xzw=nativeValue56.xzw;
vec4 nativeValue57=vec4(dot(((r2).xzwx).xyz,((r2).xzwx).xyz));r0.w=nativeValue57.w;
vec4 nativeValue58=inversesqrt((r0).wwww);r0.w=nativeValue58.w;
vec4 nativeValue59=((r0).wwww)*((r2).xxzw);r4.yzw=nativeValue59.yzw;
vec4 nativeValue60=((r4).xxxx)*((r4).yzwy);r4.xyz=nativeValue60.xyz;
vec4 nativeValue61=((C_cb9[int(floatBitsToInt(r0).z)+0]).zxyz)*((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy);r5.xyz=nativeValue61.xyz;
vec4 nativeValue62=fma((C_cb9[int(floatBitsToInt(r0).z)+0]).yzxy,(C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz,-((r5).xyzx));r5.xyz=nativeValue62.xyz;
vec4 nativeValue63=vec4(dot(((C_cb9[int(floatBitsToInt(r0).z)+0]).xyzx).xyz,((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx).xyz));r0.w=nativeValue63.w;
vec4 nativeValue64=-((r0).wwww);r5.w=nativeValue64.w;
vec4 nativeValue65=(C_cb9[int(floatBitsToInt(r0).z)+0]).xyzx;r6.xyz=nativeValue65.xyz;
vec4 nativeValue66=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r6.w=nativeValue66.w;
vec4 nativeValue67=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r6).xyzw,(r5).xyzw);r5.xyzw=nativeValue67.xyzw;
vec4 nativeValue68=((r5).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz));r6.xyz=nativeValue68.xyz;
vec4 nativeValue69=fma(-((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy),(r5).zxyz,-((r6).xyzx));r6.xyz=nativeValue69.xyz;
vec4 nativeValue70=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r5).xyzx,(r6).xyzx);r5.xyz=nativeValue70.xyz;
vec4 nativeValue71=fma((r5).wwww,-((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx),(r5).xyzx);r5.xyz=nativeValue71.xyz;
vec4 nativeValue72=((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz));r6.xyz=nativeValue72.xyz;
vec4 nativeValue73=fma(-((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy),(C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz,-((r6).xyzx));r6.xyz=nativeValue73.xyz;
vec4 nativeValue74=vec4(dot((-((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx)).xyz,((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx).xyz));r0.w=nativeValue74.w;
vec4 nativeValue75=-((r0).wwww);r7.w=nativeValue75.w;
vec4 nativeValue76=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx,(r6).xyzx);r7.xyz=nativeValue76.xyz;
vec4 nativeValue77=(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x3f800000u)))*((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzw);r6.xyzw=nativeValue77.xyzw;
vec4 nativeValue78=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r6).xyzw,(r7).xyzw);r6.xyzw=nativeValue78.xyzw;
vec4 nativeValue79=((C_cb9[int(floatBitsToInt(r0).y)+0]).zxyz)*((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy);r7.xyz=nativeValue79.xyz;
vec4 nativeValue80=fma((C_cb9[int(floatBitsToInt(r0).y)+0]).yzxy,(C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz,-((r7).xyzx));r7.xyz=nativeValue80.xyz;
vec4 nativeValue81=vec4(dot(((C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx).xyz,((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx).xyz));r0.w=nativeValue81.w;
vec4 nativeValue82=-((r0).wwww);r7.w=nativeValue82.w;
vec4 nativeValue83=(C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx;r8.xyz=nativeValue83.xyz;
vec4 nativeValue84=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r8.w=nativeValue84.w;
vec4 nativeValue85=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r8).xyzw,(r7).xyzw);r7.xyzw=nativeValue85.xyzw;
vec4 nativeValue86=((r7).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz));r8.xyz=nativeValue86.xyz;
vec4 nativeValue87=fma(-((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy),(r7).zxyz,-((r8).xyzx));r8.xyz=nativeValue87.xyz;
vec4 nativeValue88=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r7).xyzx,(r8).xyzx);r7.xyz=nativeValue88.xyz;
vec4 nativeValue89=fma((r7).wwww,-((C_cb9[int(floatBitsToInt(r0).z)+32]).xxyz),(r7).xxyz);r0.yzw=nativeValue89.yzw;
vec4 nativeValue90=((r0).yyzw)+(-((r5).xxyz));r0.yzw=nativeValue90.yzw;
vec4 nativeValue91=((r2).wxzw)*(-((r6).yzxy));r5.xyz=nativeValue91.xyz;
vec4 nativeValue92=fma((r2).zwxz,-((r6).zxyz),-((r5).xyzx));r5.xyz=nativeValue92.xyz;
vec4 nativeValue93=vec4(dot(((r2).xzwx).xyz,(-((r6).xyzx)).xyz));r4.w=nativeValue93.w;
vec4 nativeValue94=-((r4).wwww);r5.w=nativeValue94.w;
vec4 nativeValue95=((r2).xzwx)*((r6).wwww);r7.xyz=nativeValue95.xyz;
vec4 nativeValue96=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r7.w=nativeValue96.w;
vec4 nativeValue97=((r5).xyzw)+((r7).xyzw);r5.xyzw=nativeValue97.xyzw;
vec4 nativeValue98=((r5).yyzx)*((r6).zzxy);r2.xzw=nativeValue98.xzw;
vec4 nativeValue99=fma((r6).yyzx,(r5).zzxy,-((r2).xxzw));r2.xzw=nativeValue99.xzw;
vec4 nativeValue100=fma((r6).wwww,(r5).xxyz,(r2).xxzw);r2.xzw=nativeValue100.xzw;
vec4 nativeValue101=fma((r5).wwww,(r6).xxyz,(r2).xxzw);r2.xzw=nativeValue101.xzw;
vec4 nativeValue102=((r0).yzwy)+((r2).xzwx);r5.xyz=nativeValue102.xyz;
vec4 nativeValue103=((r4).zzxy)*(-((r6).yyzx));r0.yzw=nativeValue103.yzw;
vec4 nativeValue104=fma((r4).yzxy,-((r6).zxyz),-((r0).yzwy));r7.xyz=nativeValue104.xyz;
vec4 nativeValue105=vec4(dot(((r4).xyzx).xyz,(-((r6).xyzx)).xyz));r0.y=nativeValue105.y;
vec4 nativeValue106=-((r0).yyyy);r7.w=nativeValue106.w;
vec4 nativeValue107=((r4).xyzx)*((r6).wwww);r4.xyz=nativeValue107.xyz;
vec4 nativeValue108=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r4.w=nativeValue108.w;
vec4 nativeValue109=((r4).xyzw)+((r7).xyzw);r4.xyzw=nativeValue109.xyzw;
vec4 nativeValue110=((r4).yyzx)*((r6).zzxy);r0.yzw=nativeValue110.yzw;
vec4 nativeValue111=fma((r6).yyzx,(r4).zzxy,-((r0).yyzw));r0.yzw=nativeValue111.yzw;
vec4 nativeValue112=fma((r6).wwww,(r4).xxyz,(r0).yyzw);r0.yzw=nativeValue112.yzw;
vec4 nativeValue113=fma((r4).wwww,(r6).xxyz,(r0).yyzw);r0.yzw=nativeValue113.yzw;
vec4 nativeValue114=fma((C_cb0[154]).xyzx,uintBitsToFloat(uvec4(0x40400000u,0x40400000u,0x40400000u,0x00000000u)),(r0).yzwy);r4.xyz=nativeValue114.xyz;
vec4 nativeValue115=uintBitsToFloat((floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx))<<(floatBitsToUint(uintBitsToFloat(uvec4(0x00000002u,0x00000002u,0x00000002u,0x00000002u)))&uvec4(31u)));r0.y=nativeValue115.y;
vec4 nativeValue116=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint((r0).xxxx)));r0.x=nativeValue116.x;
vec4 nativeValue117=(C_cb0[5]).zzzz;r4.w=nativeValue117.w;
uint nativeUavAddress118=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress118<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress118]=(r4).xyzw;
vec4 nativeValue119=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000001u,0x00000002u,0x00000003u)))));r0.yzw=nativeValue119.yzw;
vec4 nativeValue120=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r5.w=nativeValue120.w;
uint nativeUavAddress121=(floatBitsToUint((r0).yyyy)).x;
if(nativeUavAddress121<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress121]=(r5).xyzw;
vec4 nativeValue122=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.xyw=nativeValue122.xyw;
uint nativeUavAddress123=(floatBitsToUint((r0).zzzz)).x;
if(nativeUavAddress123<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress123]=(r1).xyzw;
vec4 nativeValue124=fma((r2).yyyy,uintBitsToFloat(uvec4(0x2f000000u,0x00000000u,0x2f800000u,0x00000000u)),uintBitsToFloat(uvec4(0x40000000u,0x00000000u,0x00000000u,0x00000000u)));r3.xz=nativeValue124.xz;
vec4 nativeValue125=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r3.w=nativeValue125.w;
uint nativeUavAddress126=(floatBitsToUint((r0).wwww)).x;
if(nativeUavAddress126<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress126]=(r3).xyzw;
}
return;
}

void main(){d2SourceCompute();}
