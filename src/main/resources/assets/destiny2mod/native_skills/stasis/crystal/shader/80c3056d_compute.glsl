#version 430
layout(local_size_x=64,local_size_y=1,local_size_z=1)in;
uniform vec4 C_cb0[92];
uniform vec4 C_cb9[64];
uniform vec4 C_cb10[3];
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
vec4 nativeValue4=(uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)))+((C_cb10[2]).xxxx);r0.y=nativeValue4.y;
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
vec4 nativeValue28=((r2).xxxx)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r2.x=nativeValue28.x;
vec4 nativeValue29=uintBitsToFloat(floatBitsToUint((r0).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.w=nativeValue29.w;
vec4 nativeValue30=vec4(floatBitsToUint((r0).wwww));r3.x=nativeValue30.x;
vec4 nativeValue31=uintBitsToFloat(floatBitsToUint((r0).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.w=nativeValue31.w;
vec4 nativeValue32=vec4(floatBitsToUint((r0).wwww));r3.y=nativeValue32.y;
vec4 nativeValue33=((r3).xxyx)*(uintBitsToFloat(uvec4(0x00000000u,0x2f800000u,0x2f800000u,0x00000000u)));r2.yz=nativeValue33.yz;
vec4 nativeValue34=uintBitsToFloat(floatBitsToUint((r0).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.w=nativeValue34.w;
vec4 nativeValue35=vec4(floatBitsToUint((r0).wwww));r3.y=nativeValue35.y;
vec4 nativeValue36=((r3).yyyy)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r2.w=nativeValue36.w;
vec4 nativeValue37=uintBitsToFloat(floatBitsToUint((r0).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.w=nativeValue37.w;
vec4 nativeValue38=vec4(floatBitsToUint((r0).wwww));r3.y=nativeValue38.y;
vec4 nativeValue39=((r3).yyyy)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r4.x=nativeValue39.x;
vec4 nativeValue40=uintBitsToFloat(floatBitsToUint((r0).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.w=nativeValue40.w;
vec4 nativeValue41=vec4(floatBitsToUint((r0).wwww));r3.y=nativeValue41.y;
vec4 nativeValue42=uintBitsToFloat(floatBitsToUint((r0).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.w=nativeValue42.w;
vec4 nativeValue43=vec4(floatBitsToUint((r0).wwww));r3.z=nativeValue43.z;
vec4 nativeValue44=((r3).yyzy)*(uintBitsToFloat(uvec4(0x00000000u,0x2f800000u,0x2f800000u,0x00000000u)));r4.yz=nativeValue44.yz;
vec4 nativeValue45=uintBitsToFloat(floatBitsToUint((r0).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.w=nativeValue45.w;
vec4 nativeValue46=vec4(floatBitsToUint((r0).wwww));r3.z=nativeValue46.z;
vec4 nativeValue47=((r3).zzzz)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r4.w=nativeValue47.w;
vec4 nativeValue48=fma((r3).zzzz,uintBitsToFloat(uvec4(0x2f21cac1u,0x2fce81b2u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0xbf1d0364u,0x00000000u,0x00000000u)));r5.xy=nativeValue48.xy;
vec4 nativeValue49=uintBitsToFloat(uvec4(greaterThanEqual((r3).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x4f200000u,0x4f800000u,0x00000000u))))*0xffffffffu);r6.xyz=nativeValue49.xyz;
vec4 nativeValue50=uintBitsToFloat((floatBitsToUint((r6).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r6.xyz=nativeValue50.xyz;
vec4 nativeValue51=((r6).yyyz)+((r6).xxxy);r3.zw=nativeValue51.zw;
vec4 nativeValue52=((r3).zzzw)+(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x358637bdu,0x358637bdu)));r3.zw=nativeValue52.zw;
vec4 nativeValue53=((r3).zzzw)*(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f000000u,0x3f000000u)));r3.zw=nativeValue53.zw;
vec4 nativeValue54=fract((r3).zzzw);r3.zw=nativeValue54.zw;
vec4 nativeValue55=((r5).xxxy)*((r3).zzzw);r3.zw=nativeValue55.zw;
vec4 nativeValue56=((r3).zzzw)*(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x40000000u,0x40000000u)));r3.zw=nativeValue56.zw;
vec4 nativeValue57=((r3).wwww)+((r3).zzzz);r3.z=nativeValue57.z;
vec4 nativeValue58=sourceSat(((r3).zzzz)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu))));r3.z=nativeValue58.z;
vec4 nativeValue59=((r3).zzzz)+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r3.z=nativeValue59.z;
vec4 nativeValue60=fma((r3).yyyy,uintBitsToFloat(uvec4(0x2eadc50du,0x30d1745cu,0x2e4cccceu,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0xc0a3d708u,0x3dcccccdu,0x00000000u)));r5.xyz=nativeValue60.xyz;
vec4 nativeValue61=uintBitsToFloat(uvec4(greaterThanEqual((r3).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x4f533333u,0x4f6f5c29u,0x4f800000u))))*0xffffffffu);r6.xyzw=nativeValue61.xyzw;
vec4 nativeValue62=uintBitsToFloat((floatBitsToUint((r6).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r6.xyzw=nativeValue62.xyzw;
vec4 nativeValue63=((r6).yzwy)+((r6).xyzx);r6.xyz=nativeValue63.xyz;
vec4 nativeValue64=((r6).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r6.xyz=nativeValue64.xyz;
vec4 nativeValue65=((r6).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r6.xyz=nativeValue65.xyz;
vec4 nativeValue66=fract((r6).xyzx);r6.xyz=nativeValue66.xyz;
vec4 nativeValue67=((r5).xyxx)*((r6).xyxx);r5.xy=nativeValue67.xy;
vec4 nativeValue68=((r5).xyxx)+((r5).xyxx);r5.xy=nativeValue68.xy;
vec4 nativeValue69=((r5).yyyy)+((r5).xxxx);r3.w=nativeValue69.w;
vec4 nativeValue70=sourceSat(fma((r6).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r3).wwww));r3.w=nativeValue70.w;
vec4 nativeValue71=((r3).wwww)*(uintBitsToFloat(uvec4(0x42480000u,0x42480000u,0x42480000u,0x42480000u)));r5.x=nativeValue71.x;
vec4 nativeValue72=fma((r3).yyyy,uintBitsToFloat(uvec4(0x30713b10u,0x00000000u,0x30b20000u,0x2dcccccdu)),uintBitsToFloat(uvec4(0xbf64663cu,0x3e857258u,0xc0565726u,0x3dcccccdu)));r6.xyzw=nativeValue72.xyzw;
vec4 nativeValue73=fma((r3).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x2cdd67bau,0x00000000u,0x30d9c715u)),uintBitsToFloat(uvec4(0x00000000u,0x3f36d602u,0x00000000u,0xc0b30f19u)));r5.yw=nativeValue73.yw;
vec4 nativeValue74=uintBitsToFloat(uvec4(greaterThanEqual((r3).yyyy,uintBitsToFloat(uvec4(0x4e726202u,0x4e9c9881u,0x4f2620abu,0x00000000u))))*0xffffffffu);r7.xyz=nativeValue74.xyz;
vec4 nativeValue75=uintBitsToFloat((floatBitsToUint((r7).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r7.xyz=nativeValue75.xyz;
vec4 nativeValue76=uintBitsToFloat(uvec4(greaterThanEqual((r3).yyyy,uintBitsToFloat(uvec4(0x4f3bea3eu,0x4f6e4c40u,0x4f781a26u,0x4f800000u))))*0xffffffffu);r8.xyzw=nativeValue76.xyzw;
vec4 nativeValue77=uintBitsToFloat((floatBitsToUint((r8).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r9.xyzw=nativeValue77.xyzw;
vec4 nativeValue78=((r7).yzyy)+((r7).xyxx);r7.xy=nativeValue78.xy;
vec4 nativeValue79=((r7).xyxx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x00000000u,0x00000000u)));r7.xy=nativeValue79.xy;
vec4 nativeValue80=((r7).xyxx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x00000000u,0x00000000u)));r7.xy=nativeValue80.xy;
vec4 nativeValue81=fract((r7).xyxx);r7.xy=nativeValue81.xy;
vec4 nativeValue82=((r6).xyxx)*((r7).xyxx);r6.xy=nativeValue82.xy;
vec4 nativeValue83=((r9).yzyw)+((r9).xyxz);r7.xyw=nativeValue83.xyw;
vec4 nativeValue84=((r7).xyxw)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x00000000u,0x358637bdu)));r7.xyw=nativeValue84.xyw;
vec4 nativeValue85=((r7).xyxw)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x00000000u,0x3f000000u)));r7.xyw=nativeValue85.xyw;
vec4 nativeValue86=fract((r7).xyxw);r7.xyw=nativeValue86.xyw;
vec4 nativeValue87=((r5).yyyw)*((r7).xxxy);r5.yw=nativeValue87.yw;
vec4 nativeValue88=uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u));r3.y=nativeValue88.y;
vec4 nativeValue89=((r6).xyxx)*((r3).yyyy);r6.xy=nativeValue89.xy;
vec4 nativeValue90=((r5).yyyw)+((r5).yyyw);r5.yw=nativeValue90.yw;
vec4 nativeValue91=((r6).yyyy)+((r6).xxxx);r3.y=nativeValue91.y;
vec4 nativeValue92=fma((r6).zzzz,(r7).zzzz,(r3).yyyy);r3.y=nativeValue92.y;
vec4 nativeValue93=((r5).wwww)+((r5).yyyy);r5.y=nativeValue93.y;
vec4 nativeValue94=fma((r7).wwww,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r5).yyyy);r5.y=nativeValue94.y;
vec4 nativeValue95=sourceSat(mix((r3).yyyy,(r5).yyyy,notEqual(floatBitsToUint((r8).xxxx),uvec4(0u))));r3.y=nativeValue95.y;
vec4 nativeValue96=((r3).yyyy)+(uintBitsToFloat(uvec4(0x80000000u,0xbeaaaa9fu,0xbf2aaab0u,0x00000000u)));r6.xyz=nativeValue96.xyz;
vec4 nativeValue97=sourceSat(((r6).xyzx)*(uintBitsToFloat(uvec4(0x4040000du,0x403fffe7u,0x4040000cu,0x00000000u))));r6.xyz=nativeValue97.xyz;
vec4 nativeValue98=((r6).xyzx)*(uintBitsToFloat(uvec4(0x40a00000u,0x41400000u,0x40000000u,0x00000000u)));r6.xyz=nativeValue98.xyz;
vec4 nativeValue99=vec4(dot((uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u))).xyz,((r6).xyzx).xyz));r3.y=nativeValue99.y;
vec4 nativeValue100=sourceSat((C_cb0[3]).xxxx);r5.y=nativeValue100.y;
vec4 nativeValue101=fma(-((r3).wwww),uintBitsToFloat(uvec4(0x42480000u,0x42480000u,0x42480000u,0x42480000u)),(r3).yyyy);r3.y=nativeValue101.y;
vec4 nativeValue102=fma((r5).yyyy,(r3).yyyy,(r5).xxxx);r3.y=nativeValue102.y;
vec4 nativeValue103=((r3).yyyy)*(uintBitsToFloat(uvec4(0x3c8ef998u,0x3c8ef998u,0x3c8ef998u,0x3c8ef998u)));r3.y=nativeValue103.y;
vec4 nativeValue104=(-((r5).zzzz))+((r6).wwww);r3.w=nativeValue104.w;
vec4 nativeValue105=fma((r5).yyyy,(r3).wwww,(r5).zzzz);r3.w=nativeValue105.w;
vec4 nativeValue106=fma((r3).xxxx,uintBitsToFloat(uvec4(0x2f2bcfe6u,0x2ffafaf8u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0xbf75f5f1u,0x00000000u,0x00000000u)));r5.xy=nativeValue106.xy;
vec4 nativeValue107=uintBitsToFloat(uvec4(greaterThanEqual((r3).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x4f3eb852u,0x4f800000u,0x00000000u))))*0xffffffffu);r6.xyz=nativeValue107.xyz;
vec4 nativeValue108=uintBitsToFloat((floatBitsToUint((r6).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r6.xyz=nativeValue108.xyz;
vec4 nativeValue109=((r6).yyyz)+((r6).xxxy);r5.zw=nativeValue109.zw;
vec4 nativeValue110=((r5).zzzw)+(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x358637bdu,0x358637bdu)));r5.zw=nativeValue110.zw;
vec4 nativeValue111=((r5).zzzw)*(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f000000u,0x3f000000u)));r5.zw=nativeValue111.zw;
vec4 nativeValue112=fract((r5).zzzw);r5.zw=nativeValue112.zw;
vec4 nativeValue113=((r5).xyxx)*((r5).zwzz);r5.xy=nativeValue113.xy;
vec4 nativeValue114=((r5).xyxx)*(uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x00000000u,0x00000000u)));r5.xy=nativeValue114.xy;
vec4 nativeValue115=((r5).yyyy)+((r5).xxxx);r3.x=nativeValue115.x;
vec4 nativeValue116=sourceSat(((r3).xxxx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu))));r3.x=nativeValue116.x;
vec4 nativeValue117=fma((r3).xxxx,uintBitsToFloat(uvec4(0x3ee66666u,0x3ee66666u,0x3ee66666u,0x3ee66666u)),uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)));r1.w=nativeValue117.w;
vec4 nativeValue118=uintBitsToFloat(floatBitsToUint((r0).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.w=nativeValue118.w;
vec4 nativeValue119=vec4(floatBitsToUint((r0).wwww));r0.w=nativeValue119.w;
vec4 nativeValue120=((r0).wwww)*(uintBitsToFloat(uvec4(0x30c90fdbu,0x30c90fdbu,0x30c90fdbu,0x30c90fdbu)));r0.w=nativeValue120.w;
vec4 nativeAngle121=(r0).wwww;
vec4 nativeValue121=sin(nativeAngle121);r3.x=nativeValue121.x;
vec4 nativeValue122=cos(nativeAngle121);r5.x=nativeValue122.x;
vec4 nativeValue123=((r3).wwww)*((r3).xxxx);r6.y=nativeValue123.y;
vec4 nativeValue124=((r3).wwww)*((r5).xxxx);r6.z=nativeValue124.z;
vec4 nativeAngle125=(r3).yyyy;
vec4 nativeValue125=sin(nativeAngle125);r3.x=nativeValue125.x;
vec4 nativeValue126=cos(nativeAngle125);r5.x=nativeValue126.x;
vec4 nativeValue127=vec4(dot(((r6).yzyy).xy,((r6).yzyy).xy));r0.w=nativeValue127.w;
vec4 nativeValue128=sqrt((r0).wwww);r0.w=nativeValue128.w;
vec4 nativeValue129=sourceMax((r0).wwww,uintBitsToFloat(uvec4(0x38d1b717u,0x38d1b717u,0x38d1b717u,0x38d1b717u)));r0.w=nativeValue129.w;
vec4 nativeValue130=((r6).yyyz)/((r0).wwww);r3.yw=nativeValue130.yw;
vec4 nativeValue131=((r3).xxxx)*((r3).yywy);r5.yz=nativeValue131.yz;
vec4 nativeValue132=((r3).zzzz)*((r5).xyzx);r3.xyz=nativeValue132.xyz;
vec4 nativeValue133=((C_cb9[int(floatBitsToInt(r0).z)+0]).zxyz)*((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy);r5.xyz=nativeValue133.xyz;
vec4 nativeValue134=fma((C_cb9[int(floatBitsToInt(r0).z)+0]).yzxy,(C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz,-((r5).xyzx));r5.xyz=nativeValue134.xyz;
vec4 nativeValue135=vec4(dot(((C_cb9[int(floatBitsToInt(r0).z)+0]).xyzx).xyz,((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx).xyz));r0.w=nativeValue135.w;
vec4 nativeValue136=-((r0).wwww);r5.w=nativeValue136.w;
vec4 nativeValue137=(C_cb9[int(floatBitsToInt(r0).z)+0]).xyzx;r7.xyz=nativeValue137.xyz;
vec4 nativeValue138=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r7.w=nativeValue138.w;
vec4 nativeValue139=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r7).xyzw,(r5).xyzw);r5.xyzw=nativeValue139.xyzw;
vec4 nativeValue140=((r5).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz));r7.xyz=nativeValue140.xyz;
vec4 nativeValue141=fma(-((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy),(r5).zxyz,-((r7).xyzx));r7.xyz=nativeValue141.xyz;
vec4 nativeValue142=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r5).xyzx,(r7).xyzx);r5.xyz=nativeValue142.xyz;
vec4 nativeValue143=fma((r5).wwww,-((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx),(r5).xyzx);r5.xyz=nativeValue143.xyz;
vec4 nativeValue144=((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz));r7.xyz=nativeValue144.xyz;
vec4 nativeValue145=fma(-((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy),(C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz,-((r7).xyzx));r7.xyz=nativeValue145.xyz;
vec4 nativeValue146=vec4(dot((-((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx)).xyz,((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx).xyz));r0.w=nativeValue146.w;
vec4 nativeValue147=-((r0).wwww);r8.w=nativeValue147.w;
vec4 nativeValue148=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx,(r7).xyzx);r8.xyz=nativeValue148.xyz;
vec4 nativeValue149=(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x3f800000u)))*((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzw);r7.xyzw=nativeValue149.xyzw;
vec4 nativeValue150=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r7).xyzw,(r8).xyzw);r7.xyzw=nativeValue150.xyzw;
vec4 nativeValue151=((C_cb9[int(floatBitsToInt(r0).y)+0]).zxyz)*((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy);r8.xyz=nativeValue151.xyz;
vec4 nativeValue152=fma((C_cb9[int(floatBitsToInt(r0).y)+0]).yzxy,(C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz,-((r8).xyzx));r8.xyz=nativeValue152.xyz;
vec4 nativeValue153=vec4(dot(((C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx).xyz,((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx).xyz));r0.w=nativeValue153.w;
vec4 nativeValue154=-((r0).wwww);r8.w=nativeValue154.w;
vec4 nativeValue155=(C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx;r9.xyz=nativeValue155.xyz;
vec4 nativeValue156=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r9.w=nativeValue156.w;
vec4 nativeValue157=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r9).xyzw,(r8).xyzw);r8.xyzw=nativeValue157.xyzw;
vec4 nativeValue158=((r8).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz));r9.xyz=nativeValue158.xyz;
vec4 nativeValue159=fma(-((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy),(r8).zxyz,-((r9).xyzx));r9.xyz=nativeValue159.xyz;
vec4 nativeValue160=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r8).xyzx,(r9).xyzx);r8.xyz=nativeValue160.xyz;
vec4 nativeValue161=fma((r8).wwww,-((C_cb9[int(floatBitsToInt(r0).z)+32]).xxyz),(r8).xxyz);r0.yzw=nativeValue161.yzw;
vec4 nativeValue162=((r0).yyzw)+(-((r5).xxyz));r0.yzw=nativeValue162.yzw;
vec4 nativeValue163=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r6.xw=nativeValue163.xw;
vec4 nativeValue164=((r6).zwyz)*(-((r7).yzxy));r5.xyz=nativeValue164.xyz;
vec4 nativeValue165=fma((r6).yzwy,-((r7).zxyz),-((r5).xyzx));r5.xyz=nativeValue165.xyz;
vec4 nativeValue166=vec4(dot(((r6).yzyy).xy,(-((r7).yzyy)).xy));r3.w=nativeValue166.w;
vec4 nativeValue167=-((r3).wwww);r5.w=nativeValue167.w;
vec4 nativeValue168=fma((r7).wwww,(r6).xyzw,(r5).xyzw);r5.xyzw=nativeValue168.xyzw;
vec4 nativeValue169=((r5).yzxy)*((r7).zxyz);r6.xyz=nativeValue169.xyz;
vec4 nativeValue170=fma((r7).yzxy,(r5).zxyz,-((r6).xyzx));r6.xyz=nativeValue170.xyz;
vec4 nativeValue171=fma((r7).wwww,(r5).xyzx,(r6).xyzx);r5.xyz=nativeValue171.xyz;
vec4 nativeValue172=fma((r5).wwww,(r7).xyzx,(r5).xyzx);r5.xyz=nativeValue172.xyz;
vec4 nativeValue173=((r0).yzwy)+((r5).xyzx);r5.xyz=nativeValue173.xyz;
vec4 nativeValue174=((r3).zzxy)*(-((r7).yyzx));r0.yzw=nativeValue174.yzw;
vec4 nativeValue175=fma((r3).yzxy,-((r7).zxyz),-((r0).yzwy));r6.xyz=nativeValue175.xyz;
vec4 nativeValue176=vec4(dot(((r3).xyzx).xyz,(-((r7).xyzx)).xyz));r0.y=nativeValue176.y;
vec4 nativeValue177=-((r0).yyyy);r6.w=nativeValue177.w;
vec4 nativeValue178=((r3).xyzx)*((r7).wwww);r3.xyz=nativeValue178.xyz;
vec4 nativeValue179=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r3.w=nativeValue179.w;
vec4 nativeValue180=((r3).xyzw)+((r6).xyzw);r3.xyzw=nativeValue180.xyzw;
vec4 nativeValue181=((r3).yyzx)*((r7).zzxy);r0.yzw=nativeValue181.yzw;
vec4 nativeValue182=fma((r7).yyzx,(r3).zzxy,-((r0).yyzw));r0.yzw=nativeValue182.yzw;
vec4 nativeValue183=fma((r7).wwww,(r3).xxyz,(r0).yyzw);r0.yzw=nativeValue183.yzw;
vec4 nativeValue184=fma((r3).wwww,(r7).xyzx,(r0).yzwy);r3.xyz=nativeValue184.xyz;
vec4 nativeValue185=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000005u,0x00000005u,0x00000005u,0x00000005u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).xxxx));r0.x=nativeValue185.x;
vec4 nativeValue186=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r3.w=nativeValue186.w;
uint nativeUavAddress187=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress187<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress187]=(r3).xyzw;
vec4 nativeValue188=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r3.xyzw=nativeValue188.xyzw;
vec4 nativeValue189=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r5.w=nativeValue189.w;
uint nativeUavAddress190=(floatBitsToUint((r3).xxxx)).x;
if(nativeUavAddress190<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress190]=(r5).xyzw;
vec4 nativeValue191=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.xy=nativeValue191.xy;
uint nativeUavAddress192=(floatBitsToUint((r3).yyyy)).x;
if(nativeUavAddress192<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress192]=(r1).xyzw;
uint nativeUavAddress193=(floatBitsToUint((r3).zzzz)).x;
if(nativeUavAddress193<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress193]=(r2).xyzw;
uint nativeUavAddress194=(floatBitsToUint((r3).wwww)).x;
if(nativeUavAddress194<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress194]=(r4).xyzw;
}
return;
}

void main(){d2SourceCompute();}
