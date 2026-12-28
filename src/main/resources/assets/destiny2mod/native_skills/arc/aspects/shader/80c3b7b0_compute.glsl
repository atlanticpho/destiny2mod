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
vec4 nativeValue44=uintBitsToFloat(floatBitsToUint((r0).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.w=nativeValue44.w;
vec4 nativeValue45=vec4(floatBitsToUint((r0).wwww));r3.w=nativeValue45.w;
vec4 nativeValue46=((r3).wwww)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r5.x=nativeValue46.x;
vec4 nativeValue47=fma((r3).xxxx,uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)),(r4).yyyy);r3.x=nativeValue47.x;
vec4 nativeValue48=((r3).xxxx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r3.w=nativeValue48.w;
vec4 nativeValue49=fma((r3).xxxx,uintBitsToFloat(uvec4(0x3e46d4a2u,0xc1b36a4au,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x3e16b485u,0x42e4c525u,0x00000000u,0x00000000u)));r6.xy=nativeValue49.xy;
vec4 nativeValue50=fma((r3).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3e000000u,0xc23c6ad5u)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x41cd6b5fu)));r6.zw=nativeValue50.zw;
vec4 nativeValue51=((r3).wwww)*((r3).wwww);r3.w=nativeValue51.w;
vec4 nativeValue52=fma((r6).xyxx,(r3).wwww,(r6).zwzz);r6.xy=nativeValue52.xy;
vec4 nativeValue53=uintBitsToFloat(uvec4(greaterThanEqual((r3).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x3fbae148u,0x40000000u,0x00000000u))))*0xffffffffu);r7.xyz=nativeValue53.xyz;
vec4 nativeValue54=uintBitsToFloat((floatBitsToUint((r7).xyxz))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x3f800000u)))));r7.xyw=nativeValue54.xyw;
vec4 nativeValue55=((r7).ywwy)+((r7).xywx);r7.xyz=nativeValue55.xyz;
vec4 nativeValue56=((r7).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r7.xyz=nativeValue56.xyz;
vec4 nativeValue57=((r7).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r7.xyz=nativeValue57.xyz;
vec4 nativeValue58=fract((r7).xyzx);r7.xyz=nativeValue58.xyz;
vec4 nativeValue59=((r6).xxxy)*((r7).xxxy);r3.xw=nativeValue59.xw;
vec4 nativeValue60=((r3).xxxw)*(uintBitsToFloat(uvec4(0x40000000u,0x00000000u,0x00000000u,0x40000000u)));r3.xw=nativeValue60.xw;
vec4 nativeValue61=((r3).wwww)+((r3).xxxx);r3.x=nativeValue61.x;
vec4 nativeValue62=fma((r7).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r3).xxxx);r3.x=nativeValue62.x;
vec4 nativeValue63=sourceSat(fma((r7).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r3).xxxx));r3.x=nativeValue63.x;
vec4 nativeValue64=fma((r3).xxxx,uintBitsToFloat(uvec4(0x41980000u,0x41980000u,0x41980000u,0x41980000u)),uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r3.x=nativeValue64.x;
vec4 nativeValue65=((r3).yyyz)*(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x2f800000u,0x2f800000u)));r4.zw=nativeValue65.zw;
vec4 nativeValue66=fma((r3).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x30000000u,0x00000000u,0xaed6b5b3u)),uintBitsToFloat(uvec4(0x00000000u,0xc0400000u,0x00000000u,0x3fb5ad6du)));r3.yw=nativeValue66.yw;
vec4 nativeValue67=((r4).zzzz)*((r4).zzzz);r6.x=nativeValue67.x;
vec4 nativeValue68=((r3).wwww)*((r6).xxxx);r3.w=nativeValue68.w;
vec4 nativeValue69=fma((r3).yyyy,(r6).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r3.y=nativeValue69.y;
vec4 nativeValue70=sourceMax((r3).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r3.y=nativeValue70.y;
vec4 nativeValue71=fma((r3).yyyy,uintBitsToFloat(uvec4(0x3e4cccccu,0x3e4cccccu,0x3e4cccccu,0x3e4cccccu)),uintBitsToFloat(uvec4(0x3f4ccccdu,0x3f4ccccdu,0x3f4ccccdu,0x3f4ccccdu)));r3.y=nativeValue71.y;
vec4 nativeValue72=((r3).yyyy)*((r3).xxxx);r3.x=nativeValue72.x;
vec4 nativeValue73=sourceMin((r3).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r3.y=nativeValue73.y;
vec4 nativeValue74=fma((r3).yyyy,uintBitsToFloat(uvec4(0x428c0000u,0x428c0000u,0x428c0000u,0x428c0000u)),uintBitsToFloat(uvec4(0x41a00000u,0x41a00000u,0x41a00000u,0x41a00000u)));r3.y=nativeValue74.y;
vec4 nativeValue75=fma((r3).zzzz,uintBitsToFloat(uvec4(0x2ecccccdu,0x30b15f16u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0xc0915f16u,0x00000000u,0x00000000u)));r6.xy=nativeValue75.xy;
vec4 nativeValue76=uintBitsToFloat(uvec4(greaterThanEqual((r3).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x4f62221du,0x4f800000u,0x00000000u))))*0xffffffffu);r7.xyz=nativeValue76.xyz;
vec4 nativeValue77=uintBitsToFloat((floatBitsToUint((r7).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r7.xyz=nativeValue77.xyz;
vec4 nativeValue78=((r7).yyyz)+((r7).xxxy);r3.zw=nativeValue78.zw;
vec4 nativeValue79=((r3).zzzw)+(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x358637bdu,0x358637bdu)));r3.zw=nativeValue79.zw;
vec4 nativeValue80=((r3).yyzw)*(uintBitsToFloat(uvec4(0x00000000u,0x3c8ef998u,0x3f000000u,0x3f000000u)));r3.yzw=nativeValue80.yzw;
vec4 nativeValue81=fract((r3).zzzw);r3.zw=nativeValue81.zw;
vec4 nativeValue82=((r6).xxxy)*((r3).zzzw);r3.zw=nativeValue82.zw;
vec4 nativeValue83=((r3).zzzw)*(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x40000000u,0x40000000u)));r3.zw=nativeValue83.zw;
vec4 nativeValue84=((r3).wwww)+((r3).zzzz);r3.z=nativeValue84.z;
vec4 nativeValue85=sourceSat(((r3).zzzz)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu))));r3.z=nativeValue85.z;
vec4 nativeValue86=fma((r3).zzzz,uintBitsToFloat(uvec4(0x40300000u,0x40300000u,0x40300000u,0x40300000u)),uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)));r2.x=nativeValue86.x;
vec4 nativeValue87=uintBitsToFloat(floatBitsToUint((r0).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.w=nativeValue87.w;
vec4 nativeValue88=vec4(floatBitsToUint((r0).wwww));r3.z=nativeValue88.z;
vec4 nativeValue89=fma((r3).zzzz,uintBitsToFloat(uvec4(0x30000000u,0x30000000u,0x30000000u,0x30000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r6.x=nativeValue89.x;
vec4 nativeValue90=uintBitsToFloat(floatBitsToUint((r0).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.w=nativeValue90.w;
vec4 nativeValue91=vec4(floatBitsToUint((r0).wwww));r3.z=nativeValue91.z;
vec4 nativeValue92=fma((r3).zzzz,uintBitsToFloat(uvec4(0x30000000u,0x30000000u,0x30000000u,0x30000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r6.y=nativeValue92.y;
vec4 nativeValue93=uintBitsToFloat(floatBitsToUint((r0).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.w=nativeValue93.w;
vec4 nativeValue94=vec4(floatBitsToUint((r0).wwww));r3.z=nativeValue94.z;
vec4 nativeValue95=fma((r3).zzzz,uintBitsToFloat(uvec4(0x30000000u,0x30000000u,0x30000000u,0x30000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r6.z=nativeValue95.z;
vec4 nativeValue96=vec4(dot(((r6).xyzx).xyz,((r6).xyzx).xyz));r3.z=nativeValue96.z;
vec4 nativeValue97=inversesqrt((r3).zzzz);r3.z=nativeValue97.z;
vec4 nativeValue98=((r3).zzzz)*((r6).xyzx);r6.xyz=nativeValue98.xyz;
vec4 nativeValue99=((r6).xyzx)*(uintBitsToFloat(uvec4(0x3f400000u,0x3f400000u,0x3f400000u,0x00000000u)));r6.xyz=nativeValue99.xyz;
vec4 nativeValue100=uintBitsToFloat(floatBitsToUint((r0).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.w=nativeValue100.w;
vec4 nativeValue101=vec4(floatBitsToUint((r0).wwww));r3.z=nativeValue101.z;
vec4 nativeValue102=((r3).zzzz)*(uintBitsToFloat(uvec4(0x30c90fdbu,0x30c90fdbu,0x30c90fdbu,0x30c90fdbu)));r3.z=nativeValue102.z;
vec4 nativeValue103=uintBitsToFloat(floatBitsToUint((r0).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.w=nativeValue103.w;
vec4 nativeValue104=vec4(floatBitsToUint((r0).wwww));r0.w=nativeValue104.w;
vec4 nativeValue105=((r3).yyyy)*((r0).wwww);r0.w=nativeValue105.w;
vec4 nativeValue106=((r0).wwww)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r0.w=nativeValue106.w;
vec4 nativeAngle107=(r0).wwww;
vec4 nativeValue107=sin(nativeAngle107);r7.x=nativeValue107.x;
vec4 nativeValue108=cos(nativeAngle107);r8.x=nativeValue108.x;
vec4 nativeAngle109=(r3).zzzz;
vec4 nativeValue109=sin(nativeAngle109);r9.x=nativeValue109.x;
vec4 nativeValue110=cos(nativeAngle109);r10.x=nativeValue110.x;
vec4 nativeValue111=((r7).xxxx)*((r9).xxxx);r8.y=nativeValue111.y;
vec4 nativeValue112=((r7).xxxx)*((r10).xxxx);r8.z=nativeValue112.z;
vec4 nativeValue113=((r3).xxxx)*((r8).xyzx);r3.xyz=nativeValue113.xyz;
vec4 nativeValue114=((C_cb9[int(floatBitsToInt(r0).z)+0]).zxyz)*((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy);r7.xyz=nativeValue114.xyz;
vec4 nativeValue115=fma((C_cb9[int(floatBitsToInt(r0).z)+0]).yzxy,(C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz,-((r7).xyzx));r7.xyz=nativeValue115.xyz;
vec4 nativeValue116=vec4(dot(((C_cb9[int(floatBitsToInt(r0).z)+0]).xyzx).xyz,((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx).xyz));r0.w=nativeValue116.w;
vec4 nativeValue117=-((r0).wwww);r7.w=nativeValue117.w;
vec4 nativeValue118=(C_cb9[int(floatBitsToInt(r0).z)+0]).xyzx;r8.xyz=nativeValue118.xyz;
vec4 nativeValue119=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r8.w=nativeValue119.w;
vec4 nativeValue120=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r8).xyzw,(r7).xyzw);r7.xyzw=nativeValue120.xyzw;
vec4 nativeValue121=((r7).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz));r8.xyz=nativeValue121.xyz;
vec4 nativeValue122=fma(-((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy),(r7).zxyz,-((r8).xyzx));r8.xyz=nativeValue122.xyz;
vec4 nativeValue123=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r7).xyzx,(r8).xyzx);r7.xyz=nativeValue123.xyz;
vec4 nativeValue124=fma((r7).wwww,-((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx),(r7).xyzx);r7.xyz=nativeValue124.xyz;
vec4 nativeValue125=((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz));r8.xyz=nativeValue125.xyz;
vec4 nativeValue126=fma(-((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy),(C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz,-((r8).xyzx));r8.xyz=nativeValue126.xyz;
vec4 nativeValue127=vec4(dot((-((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx)).xyz,((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx).xyz));r0.w=nativeValue127.w;
vec4 nativeValue128=-((r0).wwww);r9.w=nativeValue128.w;
vec4 nativeValue129=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx,(r8).xyzx);r9.xyz=nativeValue129.xyz;
vec4 nativeValue130=(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x3f800000u)))*((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzw);r8.xyzw=nativeValue130.xyzw;
vec4 nativeValue131=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r8).xyzw,(r9).xyzw);r8.xyzw=nativeValue131.xyzw;
vec4 nativeValue132=((C_cb9[int(floatBitsToInt(r0).y)+0]).zxyz)*((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy);r9.xyz=nativeValue132.xyz;
vec4 nativeValue133=fma((C_cb9[int(floatBitsToInt(r0).y)+0]).yzxy,(C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz,-((r9).xyzx));r9.xyz=nativeValue133.xyz;
vec4 nativeValue134=vec4(dot(((C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx).xyz,((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx).xyz));r0.w=nativeValue134.w;
vec4 nativeValue135=-((r0).wwww);r9.w=nativeValue135.w;
vec4 nativeValue136=(C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx;r10.xyz=nativeValue136.xyz;
vec4 nativeValue137=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r10.w=nativeValue137.w;
vec4 nativeValue138=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r10).xyzw,(r9).xyzw);r9.xyzw=nativeValue138.xyzw;
vec4 nativeValue139=((r9).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz));r10.xyz=nativeValue139.xyz;
vec4 nativeValue140=fma(-((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy),(r9).zxyz,-((r10).xyzx));r10.xyz=nativeValue140.xyz;
vec4 nativeValue141=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r9).xyzx,(r10).xyzx);r9.xyz=nativeValue141.xyz;
vec4 nativeValue142=fma((r9).wwww,-((C_cb9[int(floatBitsToInt(r0).z)+32]).xxyz),(r9).xxyz);r0.yzw=nativeValue142.yzw;
vec4 nativeValue143=((r0).yyzw)+(-((r7).xxyz));r0.yzw=nativeValue143.yzw;
vec4 nativeValue144=((r6).zxyz)*(-((r8).yzxy));r7.xyz=nativeValue144.xyz;
vec4 nativeValue145=fma((r6).yzxy,-((r8).zxyz),-((r7).xyzx));r7.xyz=nativeValue145.xyz;
vec4 nativeValue146=vec4(dot(((r6).xyzx).xyz,(-((r8).xyzx)).xyz));r3.w=nativeValue146.w;
vec4 nativeValue147=-((r3).wwww);r7.w=nativeValue147.w;
vec4 nativeValue148=((r6).xyzx)*((r8).wwww);r6.xyz=nativeValue148.xyz;
vec4 nativeValue149=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r6.w=nativeValue149.w;
vec4 nativeValue150=((r6).xyzw)+((r7).xyzw);r6.xyzw=nativeValue150.xyzw;
vec4 nativeValue151=((r6).yzxy)*((r8).zxyz);r7.xyz=nativeValue151.xyz;
vec4 nativeValue152=fma((r8).yzxy,(r6).zxyz,-((r7).xyzx));r7.xyz=nativeValue152.xyz;
vec4 nativeValue153=fma((r8).wwww,(r6).xyzx,(r7).xyzx);r6.xyz=nativeValue153.xyz;
vec4 nativeValue154=fma((r6).wwww,(r8).xyzx,(r6).xyzx);r6.xyz=nativeValue154.xyz;
vec4 nativeValue155=((r0).yzwy)+((r6).xyzx);r6.xyz=nativeValue155.xyz;
vec4 nativeValue156=((r3).zzxy)*(-((r8).yyzx));r0.yzw=nativeValue156.yzw;
vec4 nativeValue157=fma((r3).yzxy,-((r8).zxyz),-((r0).yzwy));r7.xyz=nativeValue157.xyz;
vec4 nativeValue158=vec4(dot(((r3).xyzx).xyz,(-((r8).xyzx)).xyz));r0.y=nativeValue158.y;
vec4 nativeValue159=-((r0).yyyy);r7.w=nativeValue159.w;
vec4 nativeValue160=((r3).xyzx)*((r8).wwww);r3.xyz=nativeValue160.xyz;
vec4 nativeValue161=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r3.w=nativeValue161.w;
vec4 nativeValue162=((r3).xyzw)+((r7).xyzw);r3.xyzw=nativeValue162.xyzw;
vec4 nativeValue163=((r3).yyzx)*((r8).zzxy);r0.yzw=nativeValue163.yzw;
vec4 nativeValue164=fma((r8).yyzx,(r3).zzxy,-((r0).yyzw));r0.yzw=nativeValue164.yzw;
vec4 nativeValue165=fma((r8).wwww,(r3).xxyz,(r0).yyzw);r0.yzw=nativeValue165.yzw;
vec4 nativeValue166=fma((r3).wwww,(r8).xyzx,(r0).yzwy);r3.xyz=nativeValue166.xyz;
vec4 nativeValue167=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000006u,0x00000006u,0x00000006u,0x00000006u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).xxxx));r0.x=nativeValue167.x;
vec4 nativeValue168=uintBitsToFloat(uvec4(0x47c35000u,0x47c35000u,0x47c35000u,0x47c35000u));r3.w=nativeValue168.w;
uint nativeUavAddress169=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress169<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress169]=(r3).xyzw;
vec4 nativeValue170=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r3.xyzw=nativeValue170.xyzw;
vec4 nativeValue171=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r6.w=nativeValue171.w;
uint nativeUavAddress172=(floatBitsToUint((r3).xxxx)).x;
if(nativeUavAddress172<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress172]=(r6).xyzw;
vec4 nativeValue173=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.xyz=nativeValue173.xyz;
uint nativeUavAddress174=(floatBitsToUint((r3).yyyy)).x;
if(nativeUavAddress174<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress174]=(r1).xyzw;
uint nativeUavAddress175=(floatBitsToUint((r3).zzzz)).x;
if(nativeUavAddress175<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress175]=(r2).xyzw;
uint nativeUavAddress176=(floatBitsToUint((r3).wwww)).x;
if(nativeUavAddress176<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress176]=(r4).xyzw;
vec4 nativeValue177=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000005u,0x00000005u,0x00000005u,0x00000005u)))));r0.y=nativeValue177.y;
vec4 nativeValue178=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r5.yzw=nativeValue178.yzw;
uint nativeUavAddress179=(floatBitsToUint((r0).yyyy)).x;
if(nativeUavAddress179<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress179]=(r5).xyzw;
}
return;
}

void main(){d2SourceCompute();}
