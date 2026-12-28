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
vec4 nativeValue30=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue30.z;
vec4 nativeValue31=vec4(floatBitsToUint((r0).zzzz));r2.w=nativeValue31.w;
vec4 nativeValue32=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue32.z;
vec4 nativeValue33=vec4(floatBitsToUint((r0).zzzz));r3.x=nativeValue33.x;
vec4 nativeValue34=((r3).xxxx)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r3.x=nativeValue34.x;
vec4 nativeValue35=((r2).xxxx)*(uintBitsToFloat(uvec4(0x2f800000u,0x303a0be9u,0x00000000u,0x00000000u)));r4.xy=nativeValue35.xy;
vec4 nativeValue36=fma((r2).xxxx,uintBitsToFloat(uvec4(0x2f84362au,0x2f84362au,0x2f84362au,0x2f84362au)),uintBitsToFloat(uvec4(0xc03c26fau,0xc03c26fau,0xc03c26fau,0xc03c26fau)));r2.x=nativeValue36.x;
vec4 nativeValue37=((r4).xxxx)*((r4).xxxx);r4.z=nativeValue37.z;
vec4 nativeValue38=sourceSat(fma((r2).xxxx,(r4).zzzz,(r4).yyyy));r2.x=nativeValue38.x;
vec4 nativeValue39=fma((r2).xxxx,uintBitsToFloat(uvec4(0x3e19999au,0x3e19999au,0x3e19999au,0x3e19999au)),uintBitsToFloat(uvec4(0x3dcccccdu,0x3dcccccdu,0x3dcccccdu,0x3dcccccdu)));r2.x=nativeValue39.x;
vec4 nativeValue40=((r2).yyzw)*(uintBitsToFloat(uvec4(0x2e800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r5.xyzw=nativeValue40.xyzw;
vec4 nativeValue41=fma((r2).wwww,uintBitsToFloat(uvec4(0x00000000u,0x2e7ef49du,0x308b0df8u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0xc0561befu,0x00000000u)));r4.yz=nativeValue41.yz;
vec4 nativeValue42=uintBitsToFloat(uvec4(greaterThanEqual((r2).wwww,uintBitsToFloat(uvec4(0x00000000u,0x4f511117u,0x4f800000u,0x00000000u))))*0xffffffffu);r6.xyz=nativeValue42.xyz;
vec4 nativeValue43=uintBitsToFloat((floatBitsToUint((r6).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r6.xyz=nativeValue43.xyz;
vec4 nativeValue44=((r6).yyyz)+((r6).xxxy);r2.yw=nativeValue44.yw;
vec4 nativeValue45=((r2).yyyw)+(uintBitsToFloat(uvec4(0x00000000u,0x358637bdu,0x00000000u,0x358637bdu)));r2.yw=nativeValue45.yw;
vec4 nativeValue46=((r2).yyyw)*(uintBitsToFloat(uvec4(0x00000000u,0x3f000000u,0x00000000u,0x3f000000u)));r2.yw=nativeValue46.yw;
vec4 nativeValue47=fract((r2).yyyw);r2.yw=nativeValue47.yw;
vec4 nativeValue48=((r4).yyyz)*((r2).yyyw);r2.yw=nativeValue48.yw;
vec4 nativeValue49=((r2).yyyw)*(uintBitsToFloat(uvec4(0x00000000u,0x40000000u,0x00000000u,0x40000000u)));r2.yw=nativeValue49.yw;
vec4 nativeValue50=((r2).wwww)+((r2).yyyy);r2.y=nativeValue50.y;
vec4 nativeValue51=sourceSat(((r2).yyyy)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu))));r2.y=nativeValue51.y;
vec4 nativeValue52=fma((r2).yyyy,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.z=nativeValue52.z;
vec4 nativeValue53=(uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)))+((C_cb10[0]).xxxx);r2.y=nativeValue53.y;
vec4 nativeValue54=intBitsToFloat(sourceFtoi((r2).yyyy));r2.y=nativeValue54.y;
vec4 nativeValue55=fma((r2).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x2fc00000u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0xbf000000u,0x00000000u,0x00000000u)));r4.yzw=nativeValue55.yzw;
vec4 nativeValue56=((r4).wwyy)*(-((C_cb9[int(floatBitsToInt(r2).y)+32]).zxyx));r6.xyzw=nativeValue56.xyzw;
vec4 nativeValue57=fma(-((r4).wyww),-((C_cb9[int(floatBitsToInt(r2).y)+32]).yzxy),(r6).xyzx);r7.xyz=nativeValue57.xyz;
vec4 nativeValue58=-((r6).wwww);r7.w=nativeValue58.w;
vec4 nativeValue59=((r4).yzwy)*((C_cb9[int(floatBitsToInt(r2).y)+32]).wwww);r6.xyz=nativeValue59.xyz;
vec4 nativeValue60=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r6.w=nativeValue60.w;
vec4 nativeValue61=((r6).xyzw)+((r7).xyzw);r6.xyzw=nativeValue61.xyzw;
vec4 nativeValue62=((r6).yyzx)*((C_cb9[int(floatBitsToInt(r2).y)+32]).zzxy);r4.yzw=nativeValue62.yzw;
vec4 nativeValue63=fma((C_cb9[int(floatBitsToInt(r2).y)+32]).yyzx,(r6).zzxy,-((r4).yyzw));r4.yzw=nativeValue63.yzw;
vec4 nativeValue64=fma((C_cb9[int(floatBitsToInt(r2).y)+32]).wwww,(r6).xxyz,(r4).yyzw);r4.yzw=nativeValue64.yzw;
vec4 nativeValue65=fma((r6).wwww,(C_cb9[int(floatBitsToInt(r2).y)+32]).xxyz,(r4).yyzw);r4.yzw=nativeValue65.yzw;
vec4 nativeValue66=((r4).yyzw)+((C_cb9[int(floatBitsToInt(r2).y)+0]).xxyz);r4.yzw=nativeValue66.yzw;
vec4 nativeValue67=((r0).wwww)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r1.w=nativeValue67.w;
vec4 nativeValue68=fma((r0).wwww,uintBitsToFloat(uvec4(0x2ea50657u,0x3048420fu,0x2f129931u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0xbf90e6c9u,0x3edacd9fu,0x00000000u)));r6.xyz=nativeValue68.xyz;
vec4 nativeValue69=uintBitsToFloat(uvec4(greaterThanEqual((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x4ece81aau,0x4f1c28f6u,0x4f800000u))))*0xffffffffu);r7.xyzw=nativeValue69.xyzw;
vec4 nativeValue70=uintBitsToFloat((floatBitsToUint((r7).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r7.xyzw=nativeValue70.xyzw;
vec4 nativeValue71=((r7).yzwy)+((r7).xyzx);r7.xyz=nativeValue71.xyz;
vec4 nativeValue72=((r7).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r7.xyz=nativeValue72.xyz;
vec4 nativeValue73=((r7).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r7.xyz=nativeValue73.xyz;
vec4 nativeValue74=fract((r7).xyzx);r7.xyz=nativeValue74.xyz;
vec4 nativeValue75=((r6).xyzx)*((r7).xyzx);r6.xyz=nativeValue75.xyz;
vec4 nativeValue76=((r6).xxxy)+((r6).xxxy);r2.zw=nativeValue76.zw;
vec4 nativeValue77=((r2).wwww)+((r2).zzzz);r0.w=nativeValue77.w;
vec4 nativeValue78=sourceSat(fma((r6).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r0).wwww));r0.w=nativeValue78.w;
vec4 nativeValue79=fma((r0).wwww,uintBitsToFloat(uvec4(0x40c00000u,0x40c00000u,0x40c00000u,0x40c00000u)),uintBitsToFloat(uvec4(0xc0400000u,0xc0400000u,0xc0400000u,0xc0400000u)));r6.w=nativeValue79.w;
vec4 nativeValue80=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue80.z;
vec4 nativeValue81=vec4(floatBitsToUint((r0).zzzz));r0.w=nativeValue81.w;
vec4 nativeValue82=fma((r0).wwww,uintBitsToFloat(uvec4(0x30000000u,0x30000000u,0x30000000u,0x30000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r7.x=nativeValue82.x;
vec4 nativeValue83=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue83.z;
vec4 nativeValue84=vec4(floatBitsToUint((r0).zzzz));r0.w=nativeValue84.w;
vec4 nativeValue85=fma((r0).wwww,uintBitsToFloat(uvec4(0x30000000u,0x30000000u,0x30000000u,0x30000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r7.y=nativeValue85.y;
vec4 nativeValue86=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue86.z;
vec4 nativeValue87=vec4(floatBitsToUint((r0).zzzz));r0.z=nativeValue87.z;
vec4 nativeValue88=fma((r0).zzzz,uintBitsToFloat(uvec4(0x30000000u,0x30000000u,0x30000000u,0x30000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r7.z=nativeValue88.z;
vec4 nativeValue89=vec4(dot(((r7).xyzx).xyz,((r7).xyzx).xyz));r0.z=nativeValue89.z;
vec4 nativeValue90=inversesqrt((r0).zzzz);r0.z=nativeValue90.z;
vec4 nativeValue91=((r0).zzzz)*((r7).xyzx);r7.xyz=nativeValue91.xyz;
vec4 nativeValue92=sourceMax((r5).xxxx,uintBitsToFloat(uvec4(0x3a83126fu,0x3a83126fu,0x3a83126fu,0x3a83126fu)));r0.z=nativeValue92.z;
vec4 nativeValue93=((r0).zzzz)*((r7).xyzx);r7.xyz=nativeValue93.xyz;
vec4 nativeValue94=((r7).xyzx)*(uintBitsToFloat(uvec4(0x3f800000u,0x40000000u,0x3f800000u,0x00000000u)));r7.xyz=nativeValue94.xyz;
vec4 nativeValue95=vec4(dot(((r7).xyzx).xyz,((r7).xyzx).xyz));r0.z=nativeValue95.z;
vec4 nativeValue96=inversesqrt((r0).zzzz);r0.z=nativeValue96.z;
vec4 nativeValue97=((r0).zzzz)*((r7).xyzx);r8.xyz=nativeValue97.xyz;
vec4 nativeValue98=((r2).xxxx)*((r8).xxyz);r2.xzw=nativeValue98.xzw;
vec4 nativeValue99=((C_cb9[int(floatBitsToInt(r0).y)+0]).zxyz)*((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy);r8.xyz=nativeValue99.xyz;
vec4 nativeValue100=fma((C_cb9[int(floatBitsToInt(r0).y)+0]).yzxy,(C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz,-((r8).xyzx));r8.xyz=nativeValue100.xyz;
vec4 nativeValue101=vec4(dot(((C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx).xyz,((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx).xyz));r0.z=nativeValue101.z;
vec4 nativeValue102=-((r0).zzzz);r8.w=nativeValue102.w;
vec4 nativeValue103=(C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx;r9.xyz=nativeValue103.xyz;
vec4 nativeValue104=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r9.w=nativeValue104.w;
vec4 nativeValue105=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r9).xyzw,(r8).xyzw);r8.xyzw=nativeValue105.xyzw;
vec4 nativeValue106=((r8).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz));r9.xyz=nativeValue106.xyz;
vec4 nativeValue107=fma(-((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy),(r8).zxyz,-((r9).xyzx));r9.xyz=nativeValue107.xyz;
vec4 nativeValue108=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r8).xyzx,(r9).xyzx);r8.xyz=nativeValue108.xyz;
vec4 nativeValue109=fma((r8).wwww,-((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx),(r8).xyzx);r8.xyz=nativeValue109.xyz;
vec4 nativeValue110=((C_cb9[int(floatBitsToInt(r2).y)+32]).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz));r9.xyz=nativeValue110.xyz;
vec4 nativeValue111=fma(-((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy),(C_cb9[int(floatBitsToInt(r2).y)+32]).zxyz,-((r9).xyzx));r9.xyz=nativeValue111.xyz;
vec4 nativeValue112=vec4(dot((-((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx)).xyz,((C_cb9[int(floatBitsToInt(r2).y)+32]).xyzx).xyz));r0.z=nativeValue112.z;
vec4 nativeValue113=-((r0).zzzz);r10.w=nativeValue113.w;
vec4 nativeValue114=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(C_cb9[int(floatBitsToInt(r2).y)+32]).xyzx,(r9).xyzx);r10.xyz=nativeValue114.xyz;
vec4 nativeValue115=(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x3f800000u)))*((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzw);r9.xyzw=nativeValue115.xyzw;
vec4 nativeValue116=fma((C_cb9[int(floatBitsToInt(r2).y)+32]).wwww,(r9).xyzw,(r10).xyzw);r9.xyzw=nativeValue116.xyzw;
vec4 nativeValue117=((r4).wyzw)*((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy);r10.xyz=nativeValue117.xyz;
vec4 nativeValue118=fma((r4).zwyz,(C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz,-((r10).xyzx));r10.xyz=nativeValue118.xyz;
vec4 nativeValue119=vec4(dot(((r4).yzwy).xyz,((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx).xyz));r0.z=nativeValue119.z;
vec4 nativeValue120=-((r0).zzzz);r10.w=nativeValue120.w;
vec4 nativeValue121=((r4).yzwy)*((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww);r11.xyz=nativeValue121.xyz;
vec4 nativeValue122=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r11.w=nativeValue122.w;
vec4 nativeValue123=((r10).xyzw)+((r11).xyzw);r10.xyzw=nativeValue123.xyzw;
vec4 nativeValue124=((r10).yyzx)*(-((C_cb9[int(floatBitsToInt(r0).y)+32]).zzxy));r4.yzw=nativeValue124.yzw;
vec4 nativeValue125=fma(-((C_cb9[int(floatBitsToInt(r0).y)+32]).yyzx),(r10).zzxy,-((r4).yyzw));r4.yzw=nativeValue125.yzw;
vec4 nativeValue126=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r10).xxyz,(r4).yyzw);r4.yzw=nativeValue126.yzw;
vec4 nativeValue127=fma((r10).wwww,-((C_cb9[int(floatBitsToInt(r0).y)+32]).xxyz),(r4).yyzw);r4.yzw=nativeValue127.yzw;
vec4 nativeValue128=((r4).yyzw)+(-((r8).xxyz));r4.yzw=nativeValue128.yzw;
vec4 nativeValue129=((r7).zxyz)*(-((r9).yzxy));r8.xyz=nativeValue129.xyz;
vec4 nativeValue130=fma((r7).yzxy,-((r9).zxyz),-((r8).xyzx));r8.xyz=nativeValue130.xyz;
vec4 nativeValue131=vec4(dot(((r7).xyzx).xyz,(-((r9).xyzx)).xyz));r0.z=nativeValue131.z;
vec4 nativeValue132=-((r0).zzzz);r8.w=nativeValue132.w;
vec4 nativeValue133=((r7).xyzx)*((r9).wwww);r7.xyz=nativeValue133.xyz;
vec4 nativeValue134=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r7.w=nativeValue134.w;
vec4 nativeValue135=((r7).xyzw)+((r8).xyzw);r7.xyzw=nativeValue135.xyzw;
vec4 nativeValue136=((r7).yzxy)*((r9).zxyz);r8.xyz=nativeValue136.xyz;
vec4 nativeValue137=fma((r9).yzxy,(r7).zxyz,-((r8).xyzx));r8.xyz=nativeValue137.xyz;
vec4 nativeValue138=fma((r9).wwww,(r7).xyzx,(r8).xyzx);r7.xyz=nativeValue138.xyz;
vec4 nativeValue139=fma((r7).wwww,(r9).xyzx,(r7).xyzx);r7.xyz=nativeValue139.xyz;
vec4 nativeValue140=((r4).yzwy)+((r7).xyzx);r7.xyz=nativeValue140.xyz;
vec4 nativeValue141=((r2).wwxz)*(-((r9).yyzx));r4.yzw=nativeValue141.yzw;
vec4 nativeValue142=fma((r2).zwxz,-((r9).zxyz),-((r4).yzwy));r8.xyz=nativeValue142.xyz;
vec4 nativeValue143=vec4(dot(((r2).xzwx).xyz,(-((r9).xyzx)).xyz));r0.z=nativeValue143.z;
vec4 nativeValue144=-((r0).zzzz);r8.w=nativeValue144.w;
vec4 nativeValue145=((r2).xzwx)*((r9).wwww);r2.xyz=nativeValue145.xyz;
vec4 nativeValue146=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.w=nativeValue146.w;
vec4 nativeValue147=((r2).xyzw)+((r8).xyzw);r2.xyzw=nativeValue147.xyzw;
vec4 nativeValue148=((r2).yyzx)*((r9).zzxy);r4.yzw=nativeValue148.yzw;
vec4 nativeValue149=fma((r9).yyzx,(r2).zzxy,-((r4).yyzw));r4.yzw=nativeValue149.yzw;
vec4 nativeValue150=fma((r9).wwww,(r2).xyzx,(r4).yzwy);r2.xyz=nativeValue150.xyz;
vec4 nativeValue151=fma((r2).wwww,(r9).xyzx,(r2).xyzx);r2.xyz=nativeValue151.xyz;
vec4 nativeValue152=((r7).zzxy)*(-((C_cb9[int(floatBitsToInt(r0).y)+32]).yyzx));r4.yzw=nativeValue152.yzw;
vec4 nativeValue153=fma((r7).yzxy,-((C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz),-((r4).yzwy));r8.xyz=nativeValue153.xyz;
vec4 nativeValue154=vec4(dot(((r7).xyzx).xyz,(-((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx)).xyz));r0.z=nativeValue154.z;
vec4 nativeValue155=-((r0).zzzz);r8.w=nativeValue155.w;
vec4 nativeValue156=((r7).xyzx)*((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww);r9.xyz=nativeValue156.xyz;
vec4 nativeValue157=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r9.w=nativeValue157.w;
vec4 nativeValue158=((r8).xyzw)+((r9).xyzw);r8.xyzw=nativeValue158.xyzw;
vec4 nativeValue159=((r8).yyzx)*((C_cb9[int(floatBitsToInt(r0).y)+32]).zzxy);r4.yzw=nativeValue159.yzw;
vec4 nativeValue160=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).yyzx,(r8).zzxy,-((r4).yyzw));r4.yzw=nativeValue160.yzw;
vec4 nativeValue161=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r8).xxyz,(r4).yyzw);r4.yzw=nativeValue161.yzw;
vec4 nativeValue162=fma((r8).wwww,(C_cb9[int(floatBitsToInt(r0).y)+32]).xxyz,(r4).yyzw);r4.yzw=nativeValue162.yzw;
vec4 nativeValue163=((r4).yyzw)+((C_cb9[int(floatBitsToInt(r0).y)+0]).xxyz);r0.yzw=nativeValue163.yzw;
vec4 nativeValue164=((r0).yyzw)+(-((C_cb12[7]).xxyz));r0.yzw=nativeValue164.yzw;
vec4 nativeValue165=vec4(dot(((r0).yzwy).xyz,((r0).yzwy).xyz));r0.y=nativeValue165.y;
vec4 nativeValue166=sqrt((r0).yyyy);r6.y=nativeValue166.y;
vec4 nativeValue167=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000006u,0x00000006u,0x00000006u,0x00000006u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).xxxx));r0.x=nativeValue167.x;
vec4 nativeValue168=uintBitsToFloat(uvec4(0x47c35000u,0x47c35000u,0x47c35000u,0x47c35000u));r2.w=nativeValue168.w;
uint nativeUavAddress169=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress169<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress169]=(r2).xyzw;
vec4 nativeValue170=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r2.xyzw=nativeValue170.xyzw;
vec4 nativeValue171=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r7.w=nativeValue171.w;
uint nativeUavAddress172=(floatBitsToUint((r2).xxxx)).x;
if(nativeUavAddress172<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress172]=(r7).xyzw;
vec4 nativeValue173=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r6.xz=nativeValue173.xz;
uint nativeUavAddress174=(floatBitsToUint((r2).yyyy)).x;
if(nativeUavAddress174<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress174]=(r6).xyzw;
vec4 nativeValue175=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.x=nativeValue175.x;
uint nativeUavAddress176=(floatBitsToUint((r2).zzzz)).x;
if(nativeUavAddress176<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress176]=(r1).xyzw;
vec4 nativeValue177=(r4).xxxx;r5.x=nativeValue177.x;
uint nativeUavAddress178=(floatBitsToUint((r2).wwww)).x;
if(nativeUavAddress178<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress178]=(r5).xyzw;
vec4 nativeValue179=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000005u,0x00000005u,0x00000005u,0x00000005u)))));r0.y=nativeValue179.y;
vec4 nativeValue180=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r3.yzw=nativeValue180.yzw;
uint nativeUavAddress181=(floatBitsToUint((r0).yyyy)).x;
if(nativeUavAddress181<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress181]=(r3).xyzw;
}
return;
}

void main(){d2SourceCompute();}
