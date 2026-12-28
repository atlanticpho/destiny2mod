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
vec4 nativeValue39=((r3).xyxx)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x00000000u,0x00000000u)));r4.xy=nativeValue39.xy;
vec4 nativeValue40=uintBitsToFloat(floatBitsToUint((r0).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.w=nativeValue40.w;
vec4 nativeValue41=vec4(floatBitsToUint((r0).wwww));r3.y=nativeValue41.y;
vec4 nativeValue42=uintBitsToFloat(floatBitsToUint((r0).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.w=nativeValue42.w;
vec4 nativeValue43=vec4(floatBitsToUint((r0).wwww));r3.z=nativeValue43.z;
vec4 nativeValue44=((r3).yyyz)*(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x2f800000u,0x2f800000u)));r4.zw=nativeValue44.zw;
vec4 nativeValue45=fma((r3).yyyy,uintBitsToFloat(uvec4(0x2e750f41u,0x3013332fu,0x30bb13b4u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0xbfcdbd16u,0xc09b13b4u,0x00000000u)));r5.xyz=nativeValue45.xyz;
vec4 nativeValue46=uintBitsToFloat(uvec4(greaterThanEqual((r3).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x4f47ae14u,0x4f69d031u,0x4f800000u))))*0xffffffffu);r6.xyzw=nativeValue46.xyzw;
vec4 nativeValue47=uintBitsToFloat((floatBitsToUint((r6).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r6.xyzw=nativeValue47.xyzw;
vec4 nativeValue48=((r6).yzwy)+((r6).xyzx);r6.xyz=nativeValue48.xyz;
vec4 nativeValue49=((r6).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r6.xyz=nativeValue49.xyz;
vec4 nativeValue50=((r6).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r6.xyz=nativeValue50.xyz;
vec4 nativeValue51=fract((r6).xyzx);r6.xyz=nativeValue51.xyz;
vec4 nativeValue52=((r5).xyzx)*((r6).xyzx);r5.xyz=nativeValue52.xyz;
vec4 nativeValue53=((r5).xxxy)+((r5).xxxy);r3.zw=nativeValue53.zw;
vec4 nativeValue54=((r3).wwww)+((r3).zzzz);r3.z=nativeValue54.z;
vec4 nativeValue55=sourceSat(fma((r5).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r3).zzzz));r3.z=nativeValue55.z;
vec4 nativeValue56=fma((r3).zzzz,uintBitsToFloat(uvec4(0x40a00000u,0x40a00000u,0x40a00000u,0x40a00000u)),uintBitsToFloat(uvec4(0x40a00000u,0x40a00000u,0x40a00000u,0x40a00000u)));r3.z=nativeValue56.z;
vec4 nativeValue57=fma((r3).xxxx,uintBitsToFloat(uvec4(0x30000000u,0x30000000u,0x30000000u,0x30000000u)),uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r3.w=nativeValue57.w;
vec4 nativeValue58=fma((r3).yyyy,uintBitsToFloat(uvec4(0x30000000u,0x30000000u,0x30000000u,0x30000000u)),uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r2.x=nativeValue58.x;
vec4 nativeValue59=fma((r3).xxxx,uintBitsToFloat(uvec4(0x2ea50657u,0x3048420fu,0x2f129931u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0xbf90e6c9u,0x3edacd9fu,0x00000000u)));r5.xyz=nativeValue59.xyz;
vec4 nativeValue60=uintBitsToFloat(uvec4(greaterThanEqual((r3).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x4ece81aau,0x4f1c28f6u,0x4f800000u))))*0xffffffffu);r6.xyzw=nativeValue60.xyzw;
vec4 nativeValue61=uintBitsToFloat((floatBitsToUint((r6).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r6.xyzw=nativeValue61.xyzw;
vec4 nativeValue62=((r6).yzwy)+((r6).xyzx);r6.xyz=nativeValue62.xyz;
vec4 nativeValue63=((r6).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r6.xyz=nativeValue63.xyz;
vec4 nativeValue64=((r6).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r6.xyz=nativeValue64.xyz;
vec4 nativeValue65=fract((r6).xyzx);r6.xyz=nativeValue65.xyz;
vec4 nativeValue66=((r5).xyzx)*((r6).xyzx);r5.xyz=nativeValue66.xyz;
vec4 nativeValue67=((r5).xyxx)+((r5).xyxx);r3.xy=nativeValue67.xy;
vec4 nativeValue68=((r3).yyyy)+((r3).xxxx);r3.x=nativeValue68.x;
vec4 nativeValue69=sourceSat(fma((r5).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r3).xxxx));r3.x=nativeValue69.x;
vec4 nativeValue70=fma((r3).xxxx,uintBitsToFloat(uvec4(0x41200000u,0x41200000u,0x41200000u,0x41200000u)),uintBitsToFloat(uvec4(0xc0a00000u,0xc0a00000u,0xc0a00000u,0xc0a00000u)));r1.y=nativeValue70.y;
vec4 nativeValue71=uintBitsToFloat(floatBitsToUint((r0).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.w=nativeValue71.w;
vec4 nativeValue72=vec4(floatBitsToUint((r0).wwww));r3.x=nativeValue72.x;
vec4 nativeValue73=fma((r3).xxxx,uintBitsToFloat(uvec4(0x30000000u,0x30000000u,0x30000000u,0x30000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r5.x=nativeValue73.x;
vec4 nativeValue74=uintBitsToFloat(floatBitsToUint((r0).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.w=nativeValue74.w;
vec4 nativeValue75=vec4(floatBitsToUint((r0).wwww));r3.x=nativeValue75.x;
vec4 nativeValue76=fma((r3).xxxx,uintBitsToFloat(uvec4(0x30000000u,0x30000000u,0x30000000u,0x30000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r5.y=nativeValue76.y;
vec4 nativeValue77=uintBitsToFloat(floatBitsToUint((r0).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.w=nativeValue77.w;
vec4 nativeValue78=vec4(floatBitsToUint((r0).wwww));r0.w=nativeValue78.w;
vec4 nativeValue79=fma((r0).wwww,uintBitsToFloat(uvec4(0x30000000u,0x30000000u,0x30000000u,0x30000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r5.z=nativeValue79.z;
vec4 nativeValue80=vec4(dot(((r5).xyzx).xyz,((r5).xyzx).xyz));r0.w=nativeValue80.w;
vec4 nativeValue81=inversesqrt((r0).wwww);r0.w=nativeValue81.w;
vec4 nativeValue82=((r0).wwww)*((r5).xyzx);r5.xyz=nativeValue82.xyz;
vec4 nativeValue83=((r3).wwww)*((r5).xyxz);r3.xyw=nativeValue83.xyw;
vec4 nativeValue84=vec4(dot(((r3).xywx).xyz,((r3).xywx).xyz));r0.w=nativeValue84.w;
vec4 nativeValue85=inversesqrt((r0).wwww);r0.w=nativeValue85.w;
vec4 nativeValue86=((r0).wwww)*((r3).xywx);r5.xyz=nativeValue86.xyz;
vec4 nativeValue87=((r3).zzzz)*((r5).xyzx);r5.xyz=nativeValue87.xyz;
vec4 nativeValue88=((C_cb9[int(floatBitsToInt(r0).z)+0]).zxyz)*((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy);r6.xyz=nativeValue88.xyz;
vec4 nativeValue89=fma((C_cb9[int(floatBitsToInt(r0).z)+0]).yzxy,(C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz,-((r6).xyzx));r6.xyz=nativeValue89.xyz;
vec4 nativeValue90=vec4(dot(((C_cb9[int(floatBitsToInt(r0).z)+0]).xyzx).xyz,((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx).xyz));r0.w=nativeValue90.w;
vec4 nativeValue91=-((r0).wwww);r6.w=nativeValue91.w;
vec4 nativeValue92=(C_cb9[int(floatBitsToInt(r0).z)+0]).xyzx;r7.xyz=nativeValue92.xyz;
vec4 nativeValue93=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r7.w=nativeValue93.w;
vec4 nativeValue94=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r7).xyzw,(r6).xyzw);r6.xyzw=nativeValue94.xyzw;
vec4 nativeValue95=((r6).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz));r7.xyz=nativeValue95.xyz;
vec4 nativeValue96=fma(-((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy),(r6).zxyz,-((r7).xyzx));r7.xyz=nativeValue96.xyz;
vec4 nativeValue97=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r6).xyzx,(r7).xyzx);r6.xyz=nativeValue97.xyz;
vec4 nativeValue98=fma((r6).wwww,-((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx),(r6).xyzx);r6.xyz=nativeValue98.xyz;
vec4 nativeValue99=((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz));r7.xyz=nativeValue99.xyz;
vec4 nativeValue100=fma(-((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy),(C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz,-((r7).xyzx));r7.xyz=nativeValue100.xyz;
vec4 nativeValue101=vec4(dot((-((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx)).xyz,((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx).xyz));r0.w=nativeValue101.w;
vec4 nativeValue102=-((r0).wwww);r8.w=nativeValue102.w;
vec4 nativeValue103=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx,(r7).xyzx);r8.xyz=nativeValue103.xyz;
vec4 nativeValue104=(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x3f800000u)))*((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzw);r7.xyzw=nativeValue104.xyzw;
vec4 nativeValue105=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r7).xyzw,(r8).xyzw);r7.xyzw=nativeValue105.xyzw;
vec4 nativeValue106=((C_cb9[int(floatBitsToInt(r0).y)+0]).zxyz)*((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy);r8.xyz=nativeValue106.xyz;
vec4 nativeValue107=fma((C_cb9[int(floatBitsToInt(r0).y)+0]).yzxy,(C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz,-((r8).xyzx));r8.xyz=nativeValue107.xyz;
vec4 nativeValue108=vec4(dot(((C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx).xyz,((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx).xyz));r0.w=nativeValue108.w;
vec4 nativeValue109=-((r0).wwww);r8.w=nativeValue109.w;
vec4 nativeValue110=(C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx;r9.xyz=nativeValue110.xyz;
vec4 nativeValue111=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r9.w=nativeValue111.w;
vec4 nativeValue112=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r9).xyzw,(r8).xyzw);r8.xyzw=nativeValue112.xyzw;
vec4 nativeValue113=((r8).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz));r9.xyz=nativeValue113.xyz;
vec4 nativeValue114=fma(-((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy),(r8).zxyz,-((r9).xyzx));r9.xyz=nativeValue114.xyz;
vec4 nativeValue115=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r8).xyzx,(r9).xyzx);r8.xyz=nativeValue115.xyz;
vec4 nativeValue116=fma((r8).wwww,-((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx),(r8).xyzx);r8.xyz=nativeValue116.xyz;
vec4 nativeValue117=(-((r6).xyzx))+((r8).xyzx);r6.xyz=nativeValue117.xyz;
vec4 nativeValue118=((r3).wxyw)*(-((r7).yzxy));r8.xyz=nativeValue118.xyz;
vec4 nativeValue119=fma((r3).ywxy,-((r7).zxyz),-((r8).xyzx));r8.xyz=nativeValue119.xyz;
vec4 nativeValue120=vec4(dot(((r3).xywx).xyz,(-((r7).xyzx)).xyz));r0.y=nativeValue120.y;
vec4 nativeValue121=-((r0).yyyy);r8.w=nativeValue121.w;
vec4 nativeValue122=((r3).xywx)*((r7).wwww);r3.xyz=nativeValue122.xyz;
vec4 nativeValue123=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r3.w=nativeValue123.w;
vec4 nativeValue124=((r3).xyzw)+((r8).xyzw);r3.xyzw=nativeValue124.xyzw;
vec4 nativeValue125=((r3).yzxy)*((r7).zxyz);r8.xyz=nativeValue125.xyz;
vec4 nativeValue126=fma((r7).yzxy,(r3).zxyz,-((r8).xyzx));r8.xyz=nativeValue126.xyz;
vec4 nativeValue127=fma((r7).wwww,(r3).xyzx,(r8).xyzx);r3.xyz=nativeValue127.xyz;
vec4 nativeValue128=fma((r3).wwww,(r7).xyzx,(r3).xyzx);r3.xyz=nativeValue128.xyz;
vec4 nativeValue129=((r6).xyzx)+((r3).xyzx);r3.xyz=nativeValue129.xyz;
vec4 nativeValue130=((r5).zxyz)*(-((r7).yzxy));r6.xyz=nativeValue130.xyz;
vec4 nativeValue131=fma((r5).yzxy,-((r7).zxyz),-((r6).xyzx));r6.xyz=nativeValue131.xyz;
vec4 nativeValue132=vec4(dot(((r5).xyzx).xyz,(-((r7).xyzx)).xyz));r0.y=nativeValue132.y;
vec4 nativeValue133=-((r0).yyyy);r6.w=nativeValue133.w;
vec4 nativeValue134=((r5).xyzx)*((r7).wwww);r5.xyz=nativeValue134.xyz;
vec4 nativeValue135=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r5.w=nativeValue135.w;
vec4 nativeValue136=((r5).xyzw)+((r6).xyzw);r5.xyzw=nativeValue136.xyzw;
vec4 nativeValue137=((r5).yzxy)*((r7).zxyz);r6.xyz=nativeValue137.xyz;
vec4 nativeValue138=fma((r7).yzxy,(r5).zxyz,-((r6).xyzx));r6.xyz=nativeValue138.xyz;
vec4 nativeValue139=fma((r7).wwww,(r5).xyzx,(r6).xyzx);r5.xyz=nativeValue139.xyz;
vec4 nativeValue140=fma((r5).wwww,(r7).xyzx,(r5).xyzx);r5.xyz=nativeValue140.xyz;
vec4 nativeValue141=((r3).zxyz)*(-((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy));r6.xyz=nativeValue141.xyz;
vec4 nativeValue142=fma((r3).yzxy,-((C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz),-((r6).xyzx));r6.xyz=nativeValue142.xyz;
vec4 nativeValue143=vec4(dot(((r3).xyzx).xyz,(-((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx)).xyz));r0.y=nativeValue143.y;
vec4 nativeValue144=-((r0).yyyy);r6.w=nativeValue144.w;
vec4 nativeValue145=((r3).xyzx)*((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww);r7.xyz=nativeValue145.xyz;
vec4 nativeValue146=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r7.w=nativeValue146.w;
vec4 nativeValue147=((r6).xyzw)+((r7).xyzw);r6.xyzw=nativeValue147.xyzw;
vec4 nativeValue148=((r6).yzxy)*((C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz);r7.xyz=nativeValue148.xyz;
vec4 nativeValue149=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy,(r6).zxyz,-((r7).xyzx));r7.xyz=nativeValue149.xyz;
vec4 nativeValue150=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r6).xyzx,(r7).xyzx);r6.xyz=nativeValue150.xyz;
vec4 nativeValue151=fma((r6).wwww,(C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx,(r6).xyzx);r6.xyz=nativeValue151.xyz;
vec4 nativeValue152=((r6).xxyz)+((C_cb9[int(floatBitsToInt(r0).z)+0]).xxyz);r0.yzw=nativeValue152.yzw;
vec4 nativeValue153=((r0).yyzw)+(-((C_cb12[7]).xxyz));r0.yzw=nativeValue153.yzw;
vec4 nativeValue154=vec4(dot(((r0).yzwy).xyz,((r0).yzwy).xyz));r0.y=nativeValue154.y;
vec4 nativeValue155=sqrt((r0).yyyy);r3.w=nativeValue155.w;
vec4 nativeValue156=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000005u,0x00000005u,0x00000005u,0x00000005u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).xxxx));r0.x=nativeValue156.x;
vec4 nativeValue157=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r5.w=nativeValue157.w;
uint nativeUavAddress158=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress158<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress158]=(r5).xyzw;
vec4 nativeValue159=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r5.xyzw=nativeValue159.xyzw;
uint nativeUavAddress160=(floatBitsToUint((r5).xxxx)).x;
if(nativeUavAddress160<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress160]=(r3).xyzw;
vec4 nativeValue161=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.xz=nativeValue161.xz;
uint nativeUavAddress162=(floatBitsToUint((r5).yyyy)).x;
if(nativeUavAddress162<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress162]=(r1).xyzw;
uint nativeUavAddress163=(floatBitsToUint((r5).zzzz)).x;
if(nativeUavAddress163<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress163]=(r2).xyzw;
uint nativeUavAddress164=(floatBitsToUint((r5).wwww)).x;
if(nativeUavAddress164<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress164]=(r4).xyzw;
}
return;
}

void main(){d2SourceCompute();}
