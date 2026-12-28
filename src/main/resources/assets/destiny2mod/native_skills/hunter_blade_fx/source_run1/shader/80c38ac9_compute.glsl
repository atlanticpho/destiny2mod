#version 430
layout(local_size_x=64,local_size_y=1,local_size_z=1)in;
uniform vec4 C_cb0[134];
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
vec4 nativeValue30=uintBitsToFloat(floatBitsToUint((r0).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.w=nativeValue30.w;
vec4 nativeValue31=vec4(floatBitsToUint((r0).wwww));r2.z=nativeValue31.z;
vec4 nativeValue32=((r2).xyzx)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x00000000u)));r3.xyz=nativeValue32.xyz;
vec4 nativeValue33=fma((r2).yyyy,uintBitsToFloat(uvec4(0x2eede050u,0x2f967c8du,0x2fc50d7cu,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0xbe892210u,0xbf0a1af8u,0x00000000u)));r4.xyz=nativeValue33.xyz;
vec4 nativeValue34=uintBitsToFloat(uvec4(greaterThanEqual((r2).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x4ec0da7fu,0x4f3f2592u,0x4f800000u))))*0xffffffffu);r5.xyzw=nativeValue34.xyzw;
vec4 nativeValue35=uintBitsToFloat((floatBitsToUint((r5).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r5.xyzw=nativeValue35.xyzw;
vec4 nativeValue36=((r5).yzwy)+((r5).xyzx);r5.xyz=nativeValue36.xyz;
vec4 nativeValue37=((r5).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r5.xyz=nativeValue37.xyz;
vec4 nativeValue38=((r5).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r5.xyz=nativeValue38.xyz;
vec4 nativeValue39=fract((r5).xyzx);r5.xyz=nativeValue39.xyz;
vec4 nativeValue40=((r4).xyzx)*((r5).xyzx);r4.xyz=nativeValue40.xyz;
vec4 nativeValue41=((r4).xxxy)+((r4).xxxy);r2.yw=nativeValue41.yw;
vec4 nativeValue42=((r2).wwww)+((r2).yyyy);r2.y=nativeValue42.y;
vec4 nativeValue43=sourceSat(fma((r4).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r2).yyyy));r2.y=nativeValue43.y;
vec4 nativeValue44=fma((r2).yyyy,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)),uintBitsToFloat(uvec4(0xbe800000u,0xbe800000u,0xbe800000u,0xbe800000u)));r2.y=nativeValue44.y;
vec4 nativeValue45=fma((r2).zzzz,uintBitsToFloat(uvec4(0x2f06d6feu,0x30886bcau,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0xc050d795u,0x00000000u,0x00000000u)));r4.xy=nativeValue45.xy;
vec4 nativeValue46=uintBitsToFloat(uvec4(greaterThanEqual((r2).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x4f5f92c0u,0x4f800000u,0x00000000u))))*0xffffffffu);r5.xyz=nativeValue46.xyz;
vec4 nativeValue47=uintBitsToFloat((floatBitsToUint((r5).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r5.xyz=nativeValue47.xyz;
vec4 nativeValue48=((r5).yyyz)+((r5).xxxy);r2.zw=nativeValue48.zw;
vec4 nativeValue49=((r2).zzzw)+(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x358637bdu,0x358637bdu)));r2.zw=nativeValue49.zw;
vec4 nativeValue50=((r2).zzzw)*(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f000000u,0x3f000000u)));r2.zw=nativeValue50.zw;
vec4 nativeValue51=fract((r2).zzzw);r2.zw=nativeValue51.zw;
vec4 nativeValue52=((r4).xxxy)*((r2).zzzw);r2.zw=nativeValue52.zw;
vec4 nativeValue53=((r2).zzzw)*(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x40000000u,0x40000000u)));r2.zw=nativeValue53.zw;
vec4 nativeValue54=((r2).wwww)+((r2).zzzz);r2.z=nativeValue54.z;
vec4 nativeValue55=sourceSat(((r2).zzzz)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu))));r2.z=nativeValue55.z;
vec4 nativeValue56=fma((r2).zzzz,uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)),uintBitsToFloat(uvec4(0x3e19999au,0x3e19999au,0x3e19999au,0x3e19999au)));r2.z=nativeValue56.z;
vec4 nativeValue57=fma((r2).xxxx,uintBitsToFloat(uvec4(0x30f5c28fu,0x2ec91383u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0x3f1b763eu,0x00000000u,0x00000000u)));r4.xy=nativeValue57.xy;
vec4 nativeValue58=uintBitsToFloat(uvec4(greaterThanEqual((r2).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x4daaaa7eu,0x4f800000u,0x00000000u))))*0xffffffffu);r5.xyz=nativeValue58.xyz;
vec4 nativeValue59=uintBitsToFloat((floatBitsToUint((r5).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r5.xyz=nativeValue59.xyz;
vec4 nativeValue60=((r5).yyyz)+((r5).xxxy);r4.zw=nativeValue60.zw;
vec4 nativeValue61=((r4).zzzw)+(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x358637bdu,0x358637bdu)));r4.zw=nativeValue61.zw;
vec4 nativeValue62=((r4).zzzw)*(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f000000u,0x3f000000u)));r4.zw=nativeValue62.zw;
vec4 nativeValue63=fract((r4).zzzw);r4.zw=nativeValue63.zw;
vec4 nativeValue64=((r4).xyxx)*((r4).zwzz);r4.xy=nativeValue64.xy;
vec4 nativeValue65=((r4).xyxx)*(uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x00000000u,0x00000000u)));r4.xy=nativeValue65.xy;
vec4 nativeValue66=((r4).yyyy)+((r4).xxxx);r2.w=nativeValue66.w;
vec4 nativeValue67=((r2).wwww)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu)));r2.w=nativeValue67.w;
vec4 nativeValue68=sourceMin((r2).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r2.w=nativeValue68.w;
vec4 nativeValue69=fma((r2).wwww,uintBitsToFloat(uvec4(0xc0400000u,0xc0400000u,0xc0400000u,0xc0400000u)),uintBitsToFloat(uvec4(0x40800000u,0x40800000u,0x40800000u,0x40800000u)));r1.w=nativeValue69.w;
vec4 nativeValue70=fma((r2).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x2f000000u,0x00000000u)),uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)));r4.xyz=nativeValue70.xyz;
vec4 nativeValue71=uintBitsToFloat(floatBitsToUint((r0).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.w=nativeValue71.w;
vec4 nativeValue72=vec4(floatBitsToUint((r0).wwww));r2.x=nativeValue72.x;
vec4 nativeValue73=fma((r2).xxxx,uintBitsToFloat(uvec4(0x30000000u,0x30000000u,0x30000000u,0x30000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r5.x=nativeValue73.x;
vec4 nativeValue74=uintBitsToFloat(floatBitsToUint((r0).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.w=nativeValue74.w;
vec4 nativeValue75=vec4(floatBitsToUint((r0).wwww));r2.x=nativeValue75.x;
vec4 nativeValue76=fma((r2).xxxx,uintBitsToFloat(uvec4(0x30000000u,0x30000000u,0x30000000u,0x30000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r5.y=nativeValue76.y;
vec4 nativeValue77=uintBitsToFloat(floatBitsToUint((r0).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.w=nativeValue77.w;
vec4 nativeValue78=vec4(floatBitsToUint((r0).wwww));r0.w=nativeValue78.w;
vec4 nativeValue79=fma((r0).wwww,uintBitsToFloat(uvec4(0x30000000u,0x30000000u,0x30000000u,0x30000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r5.z=nativeValue79.z;
vec4 nativeValue80=vec4(dot(((r5).xyzx).xyz,((r5).xyzx).xyz));r0.w=nativeValue80.w;
vec4 nativeValue81=inversesqrt((r0).wwww);r0.w=nativeValue81.w;
vec4 nativeValue82=((r0).wwww)*((r5).xyzx);r5.xyz=nativeValue82.xyz;
vec4 nativeValue83=((r2).zzzz)*((r5).xxyz);r2.xzw=nativeValue83.xzw;
vec4 nativeValue84=((r4).xxyz)*((r2).xxzw);r2.xzw=nativeValue84.xzw;
vec4 nativeValue85=vec4(dot(((r2).xzwx).xyz,((r2).xzwx).xyz));r0.w=nativeValue85.w;
vec4 nativeValue86=inversesqrt((r0).wwww);r0.w=nativeValue86.w;
vec4 nativeValue87=((r0).wwww)*((r2).xzwx);r4.xyz=nativeValue87.xyz;
vec4 nativeValue88=((r2).yyyy)*((r4).xyzx);r4.xyz=nativeValue88.xyz;
vec4 nativeValue89=((C_cb9[int(floatBitsToInt(r0).z)+0]).zxyz)*((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy);r5.xyz=nativeValue89.xyz;
vec4 nativeValue90=fma((C_cb9[int(floatBitsToInt(r0).z)+0]).yzxy,(C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz,-((r5).xyzx));r5.xyz=nativeValue90.xyz;
vec4 nativeValue91=vec4(dot(((C_cb9[int(floatBitsToInt(r0).z)+0]).xyzx).xyz,((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx).xyz));r0.w=nativeValue91.w;
vec4 nativeValue92=-((r0).wwww);r5.w=nativeValue92.w;
vec4 nativeValue93=(C_cb9[int(floatBitsToInt(r0).z)+0]).xyzx;r6.xyz=nativeValue93.xyz;
vec4 nativeValue94=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r6.w=nativeValue94.w;
vec4 nativeValue95=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r6).xyzw,(r5).xyzw);r5.xyzw=nativeValue95.xyzw;
vec4 nativeValue96=((r5).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz));r6.xyz=nativeValue96.xyz;
vec4 nativeValue97=fma(-((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy),(r5).zxyz,-((r6).xyzx));r6.xyz=nativeValue97.xyz;
vec4 nativeValue98=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r5).xyzx,(r6).xyzx);r5.xyz=nativeValue98.xyz;
vec4 nativeValue99=fma((r5).wwww,-((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx),(r5).xyzx);r5.xyz=nativeValue99.xyz;
vec4 nativeValue100=((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz));r6.xyz=nativeValue100.xyz;
vec4 nativeValue101=fma(-((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy),(C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz,-((r6).xyzx));r6.xyz=nativeValue101.xyz;
vec4 nativeValue102=vec4(dot((-((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx)).xyz,((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx).xyz));r0.w=nativeValue102.w;
vec4 nativeValue103=-((r0).wwww);r7.w=nativeValue103.w;
vec4 nativeValue104=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx,(r6).xyzx);r7.xyz=nativeValue104.xyz;
vec4 nativeValue105=(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x3f800000u)))*((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzw);r6.xyzw=nativeValue105.xyzw;
vec4 nativeValue106=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r6).xyzw,(r7).xyzw);r6.xyzw=nativeValue106.xyzw;
vec4 nativeValue107=((C_cb9[int(floatBitsToInt(r0).y)+0]).zxyz)*((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy);r7.xyz=nativeValue107.xyz;
vec4 nativeValue108=fma((C_cb9[int(floatBitsToInt(r0).y)+0]).yzxy,(C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz,-((r7).xyzx));r7.xyz=nativeValue108.xyz;
vec4 nativeValue109=vec4(dot(((C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx).xyz,((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx).xyz));r0.w=nativeValue109.w;
vec4 nativeValue110=-((r0).wwww);r7.w=nativeValue110.w;
vec4 nativeValue111=(C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx;r8.xyz=nativeValue111.xyz;
vec4 nativeValue112=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r8.w=nativeValue112.w;
vec4 nativeValue113=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r8).xyzw,(r7).xyzw);r7.xyzw=nativeValue113.xyzw;
vec4 nativeValue114=((r7).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz));r8.xyz=nativeValue114.xyz;
vec4 nativeValue115=fma(-((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy),(r7).zxyz,-((r8).xyzx));r8.xyz=nativeValue115.xyz;
vec4 nativeValue116=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r7).xyzx,(r8).xyzx);r7.xyz=nativeValue116.xyz;
vec4 nativeValue117=fma((r7).wwww,-((C_cb9[int(floatBitsToInt(r0).z)+32]).xxyz),(r7).xxyz);r0.yzw=nativeValue117.yzw;
vec4 nativeValue118=((r0).yyzw)+(-((r5).xxyz));r0.yzw=nativeValue118.yzw;
vec4 nativeValue119=((r2).wxzw)*(-((r6).yzxy));r5.xyz=nativeValue119.xyz;
vec4 nativeValue120=fma((r2).zwxz,-((r6).zxyz),-((r5).xyzx));r5.xyz=nativeValue120.xyz;
vec4 nativeValue121=vec4(dot(((r2).xzwx).xyz,(-((r6).xyzx)).xyz));r2.y=nativeValue121.y;
vec4 nativeValue122=-((r2).yyyy);r5.w=nativeValue122.w;
vec4 nativeValue123=((r2).xzwx)*((r6).wwww);r2.xyz=nativeValue123.xyz;
vec4 nativeValue124=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.w=nativeValue124.w;
vec4 nativeValue125=((r2).xyzw)+((r5).xyzw);r2.xyzw=nativeValue125.xyzw;
vec4 nativeValue126=((r2).yzxy)*((r6).zxyz);r5.xyz=nativeValue126.xyz;
vec4 nativeValue127=fma((r6).yzxy,(r2).zxyz,-((r5).xyzx));r5.xyz=nativeValue127.xyz;
vec4 nativeValue128=fma((r6).wwww,(r2).xyzx,(r5).xyzx);r2.xyz=nativeValue128.xyz;
vec4 nativeValue129=fma((r2).wwww,(r6).xyzx,(r2).xyzx);r2.xyz=nativeValue129.xyz;
vec4 nativeValue130=((r0).yzwy)+((r2).xyzx);r2.xyz=nativeValue130.xyz;
vec4 nativeValue131=((r4).zzxy)*(-((r6).yyzx));r0.yzw=nativeValue131.yzw;
vec4 nativeValue132=fma((r4).yzxy,-((r6).zxyz),-((r0).yzwy));r5.xyz=nativeValue132.xyz;
vec4 nativeValue133=vec4(dot(((r4).xyzx).xyz,(-((r6).xyzx)).xyz));r0.y=nativeValue133.y;
vec4 nativeValue134=-((r0).yyyy);r5.w=nativeValue134.w;
vec4 nativeValue135=((r4).xyzx)*((r6).wwww);r4.xyz=nativeValue135.xyz;
vec4 nativeValue136=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r4.w=nativeValue136.w;
vec4 nativeValue137=((r4).xyzw)+((r5).xyzw);r4.xyzw=nativeValue137.xyzw;
vec4 nativeValue138=((r4).yyzx)*((r6).zzxy);r0.yzw=nativeValue138.yzw;
vec4 nativeValue139=fma((r6).yyzx,(r4).zzxy,-((r0).yyzw));r0.yzw=nativeValue139.yzw;
vec4 nativeValue140=fma((r6).wwww,(r4).xxyz,(r0).yyzw);r0.yzw=nativeValue140.yzw;
vec4 nativeValue141=fma((r4).wwww,(r6).xxyz,(r0).yyzw);r0.yzw=nativeValue141.yzw;
vec4 nativeValue142=fma((C_cb0[133]).xyzx,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)),(r0).yzwy);r4.xyz=nativeValue142.xyz;
vec4 nativeValue143=uintBitsToFloat((floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx))<<(floatBitsToUint(uintBitsToFloat(uvec4(0x00000002u,0x00000002u,0x00000002u,0x00000002u)))&uvec4(31u)));r0.y=nativeValue143.y;
vec4 nativeValue144=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint((r0).xxxx)));r0.x=nativeValue144.x;
vec4 nativeValue145=(C_cb0[4]).zzzz;r4.w=nativeValue145.w;
uint nativeUavAddress146=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress146<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress146]=(r4).xyzw;
vec4 nativeValue147=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000001u,0x00000002u,0x00000003u)))));r0.yzw=nativeValue147.yzw;
vec4 nativeValue148=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.w=nativeValue148.w;
uint nativeUavAddress149=(floatBitsToUint((r0).yyyy)).x;
if(nativeUavAddress149<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress149]=(r2).xyzw;
vec4 nativeValue150=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.xy=nativeValue150.xy;
uint nativeUavAddress151=(floatBitsToUint((r0).zzzz)).x;
if(nativeUavAddress151<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress151]=(r1).xyzw;
vec4 nativeValue152=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r3.w=nativeValue152.w;
uint nativeUavAddress153=(floatBitsToUint((r0).wwww)).x;
if(nativeUavAddress153<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress153]=(r3).xyzw;
}
return;
}

void main(){d2SourceCompute();}
