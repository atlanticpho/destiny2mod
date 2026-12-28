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
vec4 nativeValue30=uintBitsToFloat(floatBitsToUint((r0).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.w=nativeValue30.w;
vec4 nativeValue31=vec4(floatBitsToUint((r0).wwww));r2.z=nativeValue31.z;
vec4 nativeValue32=((r2).yyzy)*(uintBitsToFloat(uvec4(0x2f800000u,0x00000000u,0x2f800000u,0x00000000u)));r3.xz=nativeValue32.xz;
vec4 nativeValue33=fma((r2).yyyy,uintBitsToFloat(uvec4(0x30200000u,0x30200000u,0x30200000u,0x30200000u)),uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r1.z=nativeValue33.z;
vec4 nativeValue34=((r2).xxxx)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r1.w=nativeValue34.w;
vec4 nativeValue35=fma((r2).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x2ea50657u,0x3048420fu,0x2f129931u)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0xbf90e6c9u,0x3edacd9fu)));r2.yzw=nativeValue35.yzw;
vec4 nativeValue36=uintBitsToFloat(uvec4(greaterThanEqual((r2).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x4ece81aau,0x4f1c28f6u,0x4f800000u))))*0xffffffffu);r4.xyzw=nativeValue36.xyzw;
vec4 nativeValue37=uintBitsToFloat((floatBitsToUint((r4).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r4.xyzw=nativeValue37.xyzw;
vec4 nativeValue38=((r4).yzwy)+((r4).xyzx);r4.xyz=nativeValue38.xyz;
vec4 nativeValue39=((r4).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r4.xyz=nativeValue39.xyz;
vec4 nativeValue40=((r4).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r4.xyz=nativeValue40.xyz;
vec4 nativeValue41=fract((r4).xyzx);r4.xyz=nativeValue41.xyz;
vec4 nativeValue42=((r2).yzwy)*((r4).xyzx);r2.xyz=nativeValue42.xyz;
vec4 nativeValue43=((r2).xyxx)+((r2).xyxx);r2.xy=nativeValue43.xy;
vec4 nativeValue44=((r2).yyyy)+((r2).xxxx);r2.x=nativeValue44.x;
vec4 nativeValue45=sourceSat(fma((r2).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r2).xxxx));r2.x=nativeValue45.x;
vec4 nativeValue46=fma((r2).xxxx,uintBitsToFloat(uvec4(0x40c00000u,0x40c00000u,0x40c00000u,0x40c00000u)),uintBitsToFloat(uvec4(0xc0400000u,0xc0400000u,0xc0400000u,0xc0400000u)));r2.w=nativeValue46.w;
vec4 nativeValue47=uintBitsToFloat(floatBitsToUint((r0).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.w=nativeValue47.w;
vec4 nativeValue48=vec4(floatBitsToUint((r0).wwww));r3.y=nativeValue48.y;
vec4 nativeValue49=fma((r3).yyyy,uintBitsToFloat(uvec4(0x30000000u,0x30000000u,0x30000000u,0x30000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r4.x=nativeValue49.x;
vec4 nativeValue50=uintBitsToFloat(floatBitsToUint((r0).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.w=nativeValue50.w;
vec4 nativeValue51=vec4(floatBitsToUint((r0).wwww));r3.y=nativeValue51.y;
vec4 nativeValue52=fma((r3).yyyy,uintBitsToFloat(uvec4(0x30000000u,0x30000000u,0x30000000u,0x30000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r4.y=nativeValue52.y;
vec4 nativeValue53=uintBitsToFloat(floatBitsToUint((r0).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.w=nativeValue53.w;
vec4 nativeValue54=vec4(floatBitsToUint((r0).wwww));r0.w=nativeValue54.w;
vec4 nativeValue55=fma((r0).wwww,uintBitsToFloat(uvec4(0x30000000u,0x30000000u,0x30000000u,0x30000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r4.z=nativeValue55.z;
vec4 nativeValue56=vec4(dot(((r4).xyzx).xyz,((r4).xyzx).xyz));r0.w=nativeValue56.w;
vec4 nativeValue57=inversesqrt((r0).wwww);r0.w=nativeValue57.w;
vec4 nativeValue58=((r0).wwww)*((r4).xyzx);r4.xyz=nativeValue58.xyz;
vec4 nativeValue59=((r4).xyzx)*(uintBitsToFloat(uvec4(0x3d4ccccdu,0x3d4ccccdu,0x3d4ccccdu,0x00000000u)));r4.xyz=nativeValue59.xyz;
vec4 nativeValue60=vec4(dot(((r4).xyzx).xyz,((r4).xyzx).xyz));r0.w=nativeValue60.w;
vec4 nativeValue61=inversesqrt((r0).wwww);r0.w=nativeValue61.w;
vec4 nativeValue62=((r0).wwww)*((r4).xyzx);r5.xyz=nativeValue62.xyz;
vec4 nativeValue63=((r5).xyzx)*(uintBitsToFloat(uvec4(0x3dcccccdu,0x3dcccccdu,0x3dcccccdu,0x00000000u)));r5.xyz=nativeValue63.xyz;
vec4 nativeValue64=((C_cb9[int(floatBitsToInt(r0).z)+0]).zxyz)*((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy);r6.xyz=nativeValue64.xyz;
vec4 nativeValue65=fma((C_cb9[int(floatBitsToInt(r0).z)+0]).yzxy,(C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz,-((r6).xyzx));r6.xyz=nativeValue65.xyz;
vec4 nativeValue66=vec4(dot(((C_cb9[int(floatBitsToInt(r0).z)+0]).xyzx).xyz,((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx).xyz));r0.w=nativeValue66.w;
vec4 nativeValue67=-((r0).wwww);r6.w=nativeValue67.w;
vec4 nativeValue68=(C_cb9[int(floatBitsToInt(r0).z)+0]).xyzx;r7.xyz=nativeValue68.xyz;
vec4 nativeValue69=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r7.w=nativeValue69.w;
vec4 nativeValue70=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r7).xyzw,(r6).xyzw);r6.xyzw=nativeValue70.xyzw;
vec4 nativeValue71=((r6).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz));r7.xyz=nativeValue71.xyz;
vec4 nativeValue72=fma(-((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy),(r6).zxyz,-((r7).xyzx));r7.xyz=nativeValue72.xyz;
vec4 nativeValue73=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r6).xyzx,(r7).xyzx);r6.xyz=nativeValue73.xyz;
vec4 nativeValue74=fma((r6).wwww,-((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx),(r6).xyzx);r6.xyz=nativeValue74.xyz;
vec4 nativeValue75=((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz));r7.xyz=nativeValue75.xyz;
vec4 nativeValue76=fma(-((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy),(C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz,-((r7).xyzx));r7.xyz=nativeValue76.xyz;
vec4 nativeValue77=vec4(dot((-((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx)).xyz,((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx).xyz));r0.w=nativeValue77.w;
vec4 nativeValue78=-((r0).wwww);r8.w=nativeValue78.w;
vec4 nativeValue79=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx,(r7).xyzx);r8.xyz=nativeValue79.xyz;
vec4 nativeValue80=(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x3f800000u)))*((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzw);r7.xyzw=nativeValue80.xyzw;
vec4 nativeValue81=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r7).xyzw,(r8).xyzw);r7.xyzw=nativeValue81.xyzw;
vec4 nativeValue82=((C_cb9[int(floatBitsToInt(r0).y)+0]).zxyz)*((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy);r8.xyz=nativeValue82.xyz;
vec4 nativeValue83=fma((C_cb9[int(floatBitsToInt(r0).y)+0]).yzxy,(C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz,-((r8).xyzx));r8.xyz=nativeValue83.xyz;
vec4 nativeValue84=vec4(dot(((C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx).xyz,((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx).xyz));r0.w=nativeValue84.w;
vec4 nativeValue85=-((r0).wwww);r8.w=nativeValue85.w;
vec4 nativeValue86=(C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx;r9.xyz=nativeValue86.xyz;
vec4 nativeValue87=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r9.w=nativeValue87.w;
vec4 nativeValue88=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r9).xyzw,(r8).xyzw);r8.xyzw=nativeValue88.xyzw;
vec4 nativeValue89=((r8).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz));r9.xyz=nativeValue89.xyz;
vec4 nativeValue90=fma(-((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy),(r8).zxyz,-((r9).xyzx));r9.xyz=nativeValue90.xyz;
vec4 nativeValue91=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r8).xyzx,(r9).xyzx);r8.xyz=nativeValue91.xyz;
vec4 nativeValue92=fma((r8).wwww,-((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx),(r8).xyzx);r8.xyz=nativeValue92.xyz;
vec4 nativeValue93=(-((r6).xyzx))+((r8).xyzx);r6.xyz=nativeValue93.xyz;
vec4 nativeValue94=((r4).zxyz)*(-((r7).yzxy));r8.xyz=nativeValue94.xyz;
vec4 nativeValue95=fma((r4).yzxy,-((r7).zxyz),-((r8).xyzx));r8.xyz=nativeValue95.xyz;
vec4 nativeValue96=vec4(dot(((r4).xyzx).xyz,(-((r7).xyzx)).xyz));r0.y=nativeValue96.y;
vec4 nativeValue97=-((r0).yyyy);r8.w=nativeValue97.w;
vec4 nativeValue98=((r4).xyzx)*((r7).wwww);r4.xyz=nativeValue98.xyz;
vec4 nativeValue99=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r4.w=nativeValue99.w;
vec4 nativeValue100=((r4).xyzw)+((r8).xyzw);r4.xyzw=nativeValue100.xyzw;
vec4 nativeValue101=((r4).yzxy)*((r7).zxyz);r8.xyz=nativeValue101.xyz;
vec4 nativeValue102=fma((r7).yzxy,(r4).zxyz,-((r8).xyzx));r8.xyz=nativeValue102.xyz;
vec4 nativeValue103=fma((r7).wwww,(r4).xyzx,(r8).xyzx);r4.xyz=nativeValue103.xyz;
vec4 nativeValue104=fma((r4).wwww,(r7).xyzx,(r4).xyzx);r4.xyz=nativeValue104.xyz;
vec4 nativeValue105=((r6).xyzx)+((r4).xyzx);r4.xyz=nativeValue105.xyz;
vec4 nativeValue106=((r5).zxyz)*(-((r7).yzxy));r6.xyz=nativeValue106.xyz;
vec4 nativeValue107=fma((r5).yzxy,-((r7).zxyz),-((r6).xyzx));r6.xyz=nativeValue107.xyz;
vec4 nativeValue108=vec4(dot(((r5).xyzx).xyz,(-((r7).xyzx)).xyz));r0.y=nativeValue108.y;
vec4 nativeValue109=-((r0).yyyy);r6.w=nativeValue109.w;
vec4 nativeValue110=((r5).xyzx)*((r7).wwww);r5.xyz=nativeValue110.xyz;
vec4 nativeValue111=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r5.w=nativeValue111.w;
vec4 nativeValue112=((r5).xyzw)+((r6).xyzw);r5.xyzw=nativeValue112.xyzw;
vec4 nativeValue113=((r5).yzxy)*((r7).zxyz);r6.xyz=nativeValue113.xyz;
vec4 nativeValue114=fma((r7).yzxy,(r5).zxyz,-((r6).xyzx));r6.xyz=nativeValue114.xyz;
vec4 nativeValue115=fma((r7).wwww,(r5).xyzx,(r6).xyzx);r5.xyz=nativeValue115.xyz;
vec4 nativeValue116=fma((r5).wwww,(r7).xyzx,(r5).xyzx);r5.xyz=nativeValue116.xyz;
vec4 nativeValue117=((r4).zxyz)*(-((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy));r6.xyz=nativeValue117.xyz;
vec4 nativeValue118=fma((r4).yzxy,-((C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz),-((r6).xyzx));r6.xyz=nativeValue118.xyz;
vec4 nativeValue119=vec4(dot(((r4).xyzx).xyz,(-((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx)).xyz));r0.y=nativeValue119.y;
vec4 nativeValue120=-((r0).yyyy);r6.w=nativeValue120.w;
vec4 nativeValue121=((r4).xyzx)*((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww);r7.xyz=nativeValue121.xyz;
vec4 nativeValue122=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r7.w=nativeValue122.w;
vec4 nativeValue123=((r6).xyzw)+((r7).xyzw);r6.xyzw=nativeValue123.xyzw;
vec4 nativeValue124=((r6).yzxy)*((C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz);r7.xyz=nativeValue124.xyz;
vec4 nativeValue125=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy,(r6).zxyz,-((r7).xyzx));r7.xyz=nativeValue125.xyz;
vec4 nativeValue126=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r6).xyzx,(r7).xyzx);r6.xyz=nativeValue126.xyz;
vec4 nativeValue127=fma((r6).wwww,(C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx,(r6).xyzx);r6.xyz=nativeValue127.xyz;
vec4 nativeValue128=((r6).xxyz)+((C_cb9[int(floatBitsToInt(r0).z)+0]).xxyz);r0.yzw=nativeValue128.yzw;
vec4 nativeValue129=((r0).yyzw)+(-((C_cb12[7]).xxyz));r0.yzw=nativeValue129.yzw;
vec4 nativeValue130=vec4(dot(((r0).yzwy).xyz,((r0).yzwy).xyz));r0.y=nativeValue130.y;
vec4 nativeValue131=sqrt((r0).yyyy);r2.y=nativeValue131.y;
vec4 nativeValue132=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000005u,0x00000005u,0x00000005u,0x00000005u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).xxxx));r0.x=nativeValue132.x;
vec4 nativeValue133=uintBitsToFloat(uvec4(0x47c35000u,0x47c35000u,0x47c35000u,0x47c35000u));r5.w=nativeValue133.w;
uint nativeUavAddress134=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress134<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress134]=(r5).xyzw;
vec4 nativeValue135=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r5.xyzw=nativeValue135.xyzw;
vec4 nativeValue136=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r4.w=nativeValue136.w;
uint nativeUavAddress137=(floatBitsToUint((r5).xxxx)).x;
if(nativeUavAddress137<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress137]=(r4).xyzw;
vec4 nativeValue138=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.xz=nativeValue138.xz;
uint nativeUavAddress139=(floatBitsToUint((r5).yyyy)).x;
if(nativeUavAddress139<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress139]=(r2).xyzw;
vec4 nativeValue140=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.x=nativeValue140.x;
uint nativeUavAddress141=(floatBitsToUint((r5).zzzz)).x;
if(nativeUavAddress141<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress141]=(r1).xyzw;
vec4 nativeValue142=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r3.w=nativeValue142.w;
uint nativeUavAddress143=(floatBitsToUint((r5).wwww)).x;
if(nativeUavAddress143<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress143]=(r3).xzww;
}
return;
}

void main(){d2SourceCompute();}
