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
vec4 nativeValue32=uintBitsToFloat(floatBitsToUint((r0).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.w=nativeValue32.w;
vec4 nativeValue33=vec4(floatBitsToUint((r0).wwww));r2.w=nativeValue33.w;
vec4 nativeValue34=((r2).xyzw)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r3.xyzw=nativeValue34.xyzw;
vec4 nativeValue35=fma((r2).xxxx,uintBitsToFloat(uvec4(0x2e798bb5u,0x301b810fu,0x2fe5c53fu,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0xbfa67d70u,0xbf4b8a7eu,0x00000000u)));r4.xyz=nativeValue35.xyz;
vec4 nativeValue36=uintBitsToFloat(uvec4(greaterThanEqual((r2).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x4f1851ecu,0x4f4bf25eu,0x4f800000u))))*0xffffffffu);r5.xyzw=nativeValue36.xyzw;
vec4 nativeValue37=uintBitsToFloat((floatBitsToUint((r5).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r5.xyzw=nativeValue37.xyzw;
vec4 nativeValue38=((r5).yzwy)+((r5).xyzx);r5.xyz=nativeValue38.xyz;
vec4 nativeValue39=((r5).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r5.xyz=nativeValue39.xyz;
vec4 nativeValue40=((r5).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r5.xyz=nativeValue40.xyz;
vec4 nativeValue41=fract((r5).xyzx);r5.xyz=nativeValue41.xyz;
vec4 nativeValue42=((r4).xyzx)*((r5).xyzx);r4.xyz=nativeValue42.xyz;
vec4 nativeValue43=((r4).xxxy)+((r4).xxxy);r2.xw=nativeValue43.xw;
vec4 nativeValue44=((r2).wwww)+((r2).xxxx);r2.x=nativeValue44.x;
vec4 nativeValue45=sourceSat(fma((r4).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r2).xxxx));r2.x=nativeValue45.x;
vec4 nativeValue46=fma((r2).xxxx,uintBitsToFloat(uvec4(0x41200000u,0x41200000u,0x41200000u,0x41200000u)),uintBitsToFloat(uvec4(0x41700000u,0x41700000u,0x41700000u,0x41700000u)));r2.x=nativeValue46.x;
vec4 nativeValue47=fma((r2).yyyy,uintBitsToFloat(uvec4(0x2f280c95u,0x3020dd66u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0xbfc1bacbu,0x00000000u,0x00000000u)));r4.xy=nativeValue47.xy;
vec4 nativeValue48=uintBitsToFloat(uvec4(greaterThanEqual((r2).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x4f50a3d7u,0x4f800000u,0x00000000u))))*0xffffffffu);r5.xyz=nativeValue48.xyz;
vec4 nativeValue49=uintBitsToFloat((floatBitsToUint((r5).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r5.xyz=nativeValue49.xyz;
vec4 nativeValue50=((r5).yyyz)+((r5).xxxy);r4.zw=nativeValue50.zw;
vec4 nativeValue51=((r4).zzzw)+(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x358637bdu,0x358637bdu)));r4.zw=nativeValue51.zw;
vec4 nativeValue52=((r4).zzzw)*(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f000000u,0x3f000000u)));r4.zw=nativeValue52.zw;
vec4 nativeValue53=fract((r4).zzzw);r4.zw=nativeValue53.zw;
vec4 nativeValue54=((r4).xyxx)*((r4).zwzz);r4.xy=nativeValue54.xy;
vec4 nativeValue55=((r4).xyxx)*(uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x00000000u,0x00000000u)));r4.xy=nativeValue55.xy;
vec4 nativeValue56=((r4).yyyy)+((r4).xxxx);r2.w=nativeValue56.w;
vec4 nativeValue57=sourceSat(((r2).wwww)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu))));r2.w=nativeValue57.w;
vec4 nativeValue58=fma((r2).wwww,uintBitsToFloat(uvec4(0x41e80000u,0x41e80000u,0x41e80000u,0x41e80000u)),uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r2.w=nativeValue58.w;
vec4 nativeValue59=fma((r2).yyyy,uintBitsToFloat(uvec4(0x30429cbbu,0x2eaced4eu,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0x3f298959u,0x00000000u,0x00000000u)));r4.xy=nativeValue59.xy;
vec4 nativeValue60=uintBitsToFloat(uvec4(greaterThanEqual((r2).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x4e7ae148u,0x4f800000u,0x00000000u))))*0xffffffffu);r5.xyz=nativeValue60.xyz;
vec4 nativeValue61=uintBitsToFloat((floatBitsToUint((r5).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r5.xyz=nativeValue61.xyz;
vec4 nativeValue62=((r5).yyyz)+((r5).xxxy);r4.zw=nativeValue62.zw;
vec4 nativeValue63=((r4).zzzw)+(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x358637bdu,0x358637bdu)));r4.zw=nativeValue63.zw;
vec4 nativeValue64=((r4).zzzw)*(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f000000u,0x3f000000u)));r4.zw=nativeValue64.zw;
vec4 nativeValue65=fract((r4).zzzw);r4.zw=nativeValue65.zw;
vec4 nativeValue66=((r4).xyxx)*((r4).zwzz);r4.xy=nativeValue66.xy;
vec4 nativeValue67=((r4).xyxx)*(uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x00000000u,0x00000000u)));r4.xy=nativeValue67.xy;
vec4 nativeValue68=((r4).yyyy)+((r4).xxxx);r2.y=nativeValue68.y;
vec4 nativeValue69=((r2).yyyy)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu)));r2.y=nativeValue69.y;
vec4 nativeValue70=sourceMin((r2).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r2.y=nativeValue70.y;
vec4 nativeValue71=fma((r2).yyyy,uintBitsToFloat(uvec4(0x3e75c28fu,0x3e75c28fu,0x3e75c28fu,0x3e75c28fu)),uintBitsToFloat(uvec4(0x3c23d70au,0x3c23d70au,0x3c23d70au,0x3c23d70au)));r2.y=nativeValue71.y;
vec4 nativeValue72=fma((r2).zzzz,uintBitsToFloat(uvec4(0x2eb81712u,0x325592d0u,0x2f38f9d3u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0xc1bccce7u,0x3e8e0c5bu,0x00000000u)));r4.xyz=nativeValue72.xyz;
vec4 nativeValue73=uintBitsToFloat(uvec4(greaterThanEqual((r2).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x4ee3d70au,0x4ee81b65u,0x4f800000u))))*0xffffffffu);r5.xyzw=nativeValue73.xyzw;
vec4 nativeValue74=uintBitsToFloat((floatBitsToUint((r5).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r5.xyzw=nativeValue74.xyzw;
vec4 nativeValue75=((r5).yzwy)+((r5).xyzx);r5.xyz=nativeValue75.xyz;
vec4 nativeValue76=((r5).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r5.xyz=nativeValue76.xyz;
vec4 nativeValue77=((r5).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r5.xyz=nativeValue77.xyz;
vec4 nativeValue78=fract((r5).xyzx);r5.xyz=nativeValue78.xyz;
vec4 nativeValue79=((r4).xyzx)*((r5).xyzx);r4.xyz=nativeValue79.xyz;
vec4 nativeValue80=((r4).xyxx)+((r4).xyxx);r4.xy=nativeValue80.xy;
vec4 nativeValue81=((r4).yyyy)+((r4).xxxx);r2.z=nativeValue81.z;
vec4 nativeValue82=sourceSat(fma((r4).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r2).zzzz));r2.z=nativeValue82.z;
vec4 nativeValue83=fma((r2).zzzz,uintBitsToFloat(uvec4(0x3fa00000u,0x3fa00000u,0x3fa00000u,0x3fa00000u)),uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)));r1.w=nativeValue83.w;
vec4 nativeValue84=uintBitsToFloat(floatBitsToUint((r0).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.w=nativeValue84.w;
vec4 nativeValue85=vec4(floatBitsToUint((r0).wwww));r2.z=nativeValue85.z;
vec4 nativeValue86=((r2).zzzw)*(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x30c90fdbu,0x3c8ef998u)));r2.zw=nativeValue86.zw;
vec4 nativeAngle87=(r2).zzzz;
vec4 nativeValue87=sin(nativeAngle87);r4.x=nativeValue87.x;
vec4 nativeValue88=cos(nativeAngle87);r5.x=nativeValue88.x;
vec4 nativeValue89=((r2).yyyy)*((r4).xxxx);r4.y=nativeValue89.y;
vec4 nativeValue90=((r2).yyyy)*((r5).xxxx);r4.z=nativeValue90.z;
vec4 nativeValue91=uintBitsToFloat(floatBitsToUint((r0).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.w=nativeValue91.w;
vec4 nativeValue92=vec4(floatBitsToUint((r0).wwww));r2.y=nativeValue92.y;
vec4 nativeValue93=((r2).yyyy)*(uintBitsToFloat(uvec4(0x30c90fdbu,0x30c90fdbu,0x30c90fdbu,0x30c90fdbu)));r2.y=nativeValue93.y;
vec4 nativeValue94=uintBitsToFloat(floatBitsToUint((r0).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.w=nativeValue94.w;
vec4 nativeValue95=vec4(floatBitsToUint((r0).wwww));r0.w=nativeValue95.w;
vec4 nativeValue96=((r2).wwww)*((r0).wwww);r0.w=nativeValue96.w;
vec4 nativeValue97=((r0).wwww)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r0.w=nativeValue97.w;
vec4 nativeAngle98=(r0).wwww;
vec4 nativeValue98=sin(nativeAngle98);r5.x=nativeValue98.x;
vec4 nativeValue99=cos(nativeAngle98);r6.x=nativeValue99.x;
vec4 nativeAngle100=(r2).yyyy;
vec4 nativeValue100=sin(nativeAngle100);r7.x=nativeValue100.x;
vec4 nativeValue101=cos(nativeAngle100);r8.x=nativeValue101.x;
vec4 nativeValue102=((r5).xxxx)*((r7).xxxx);r6.y=nativeValue102.y;
vec4 nativeValue103=((r5).xxxx)*((r8).xxxx);r6.z=nativeValue103.z;
vec4 nativeValue104=((r2).xxxx)*((r6).xyzx);r2.xyz=nativeValue104.xyz;
vec4 nativeValue105=((C_cb9[int(floatBitsToInt(r0).z)+0]).zxyz)*((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy);r5.xyz=nativeValue105.xyz;
vec4 nativeValue106=fma((C_cb9[int(floatBitsToInt(r0).z)+0]).yzxy,(C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz,-((r5).xyzx));r5.xyz=nativeValue106.xyz;
vec4 nativeValue107=vec4(dot(((C_cb9[int(floatBitsToInt(r0).z)+0]).xyzx).xyz,((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx).xyz));r0.w=nativeValue107.w;
vec4 nativeValue108=-((r0).wwww);r5.w=nativeValue108.w;
vec4 nativeValue109=(C_cb9[int(floatBitsToInt(r0).z)+0]).xyzx;r6.xyz=nativeValue109.xyz;
vec4 nativeValue110=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r6.w=nativeValue110.w;
vec4 nativeValue111=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r6).xyzw,(r5).xyzw);r5.xyzw=nativeValue111.xyzw;
vec4 nativeValue112=((r5).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz));r6.xyz=nativeValue112.xyz;
vec4 nativeValue113=fma(-((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy),(r5).zxyz,-((r6).xyzx));r6.xyz=nativeValue113.xyz;
vec4 nativeValue114=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r5).xyzx,(r6).xyzx);r5.xyz=nativeValue114.xyz;
vec4 nativeValue115=fma((r5).wwww,-((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx),(r5).xyzx);r5.xyz=nativeValue115.xyz;
vec4 nativeValue116=((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz));r6.xyz=nativeValue116.xyz;
vec4 nativeValue117=fma(-((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy),(C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz,-((r6).xyzx));r6.xyz=nativeValue117.xyz;
vec4 nativeValue118=vec4(dot((-((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx)).xyz,((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx).xyz));r0.w=nativeValue118.w;
vec4 nativeValue119=-((r0).wwww);r7.w=nativeValue119.w;
vec4 nativeValue120=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx,(r6).xyzx);r7.xyz=nativeValue120.xyz;
vec4 nativeValue121=(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x3f800000u)))*((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzw);r6.xyzw=nativeValue121.xyzw;
vec4 nativeValue122=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r6).xyzw,(r7).xyzw);r6.xyzw=nativeValue122.xyzw;
vec4 nativeValue123=((C_cb9[int(floatBitsToInt(r0).y)+0]).zxyz)*((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy);r7.xyz=nativeValue123.xyz;
vec4 nativeValue124=fma((C_cb9[int(floatBitsToInt(r0).y)+0]).yzxy,(C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz,-((r7).xyzx));r7.xyz=nativeValue124.xyz;
vec4 nativeValue125=vec4(dot(((C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx).xyz,((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx).xyz));r0.w=nativeValue125.w;
vec4 nativeValue126=-((r0).wwww);r7.w=nativeValue126.w;
vec4 nativeValue127=(C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx;r8.xyz=nativeValue127.xyz;
vec4 nativeValue128=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r8.w=nativeValue128.w;
vec4 nativeValue129=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r8).xyzw,(r7).xyzw);r7.xyzw=nativeValue129.xyzw;
vec4 nativeValue130=((r7).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz));r8.xyz=nativeValue130.xyz;
vec4 nativeValue131=fma(-((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy),(r7).zxyz,-((r8).xyzx));r8.xyz=nativeValue131.xyz;
vec4 nativeValue132=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r7).xyzx,(r8).xyzx);r7.xyz=nativeValue132.xyz;
vec4 nativeValue133=fma((r7).wwww,-((C_cb9[int(floatBitsToInt(r0).z)+32]).xxyz),(r7).xxyz);r0.yzw=nativeValue133.yzw;
vec4 nativeValue134=((r0).yyzw)+(-((r5).xxyz));r0.yzw=nativeValue134.yzw;
vec4 nativeValue135=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r4.xw=nativeValue135.xw;
vec4 nativeValue136=((r4).zwyz)*(-((r6).yzxy));r5.xyz=nativeValue136.xyz;
vec4 nativeValue137=fma((r4).yzwy,-((r6).zxyz),-((r5).xyzx));r5.xyz=nativeValue137.xyz;
vec4 nativeValue138=vec4(dot(((r4).yzyy).xy,(-((r6).yzyy)).xy));r2.w=nativeValue138.w;
vec4 nativeValue139=-((r2).wwww);r5.w=nativeValue139.w;
vec4 nativeValue140=fma((r6).wwww,(r4).xyzw,(r5).xyzw);r4.xyzw=nativeValue140.xyzw;
vec4 nativeValue141=((r4).yzxy)*((r6).zxyz);r5.xyz=nativeValue141.xyz;
vec4 nativeValue142=fma((r6).yzxy,(r4).zxyz,-((r5).xyzx));r5.xyz=nativeValue142.xyz;
vec4 nativeValue143=fma((r6).wwww,(r4).xyzx,(r5).xyzx);r4.xyz=nativeValue143.xyz;
vec4 nativeValue144=fma((r4).wwww,(r6).xyzx,(r4).xyzx);r4.xyz=nativeValue144.xyz;
vec4 nativeValue145=((r0).yzwy)+((r4).xyzx);r4.xyz=nativeValue145.xyz;
vec4 nativeValue146=((r2).zzxy)*(-((r6).yyzx));r0.yzw=nativeValue146.yzw;
vec4 nativeValue147=fma((r2).yzxy,-((r6).zxyz),-((r0).yzwy));r5.xyz=nativeValue147.xyz;
vec4 nativeValue148=vec4(dot(((r2).xyzx).xyz,(-((r6).xyzx)).xyz));r0.y=nativeValue148.y;
vec4 nativeValue149=-((r0).yyyy);r5.w=nativeValue149.w;
vec4 nativeValue150=((r2).xyzx)*((r6).wwww);r2.xyz=nativeValue150.xyz;
vec4 nativeValue151=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.w=nativeValue151.w;
vec4 nativeValue152=((r2).xyzw)+((r5).xyzw);r2.xyzw=nativeValue152.xyzw;
vec4 nativeValue153=((r2).yyzx)*((r6).zzxy);r0.yzw=nativeValue153.yzw;
vec4 nativeValue154=fma((r6).yyzx,(r2).zzxy,-((r0).yyzw));r0.yzw=nativeValue154.yzw;
vec4 nativeValue155=fma((r6).wwww,(r2).xxyz,(r0).yyzw);r0.yzw=nativeValue155.yzw;
vec4 nativeValue156=fma((r2).wwww,(r6).xyzx,(r0).yzwy);r2.xyz=nativeValue156.xyz;
vec4 nativeValue157=uintBitsToFloat((floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx))<<(floatBitsToUint(uintBitsToFloat(uvec4(0x00000002u,0x00000002u,0x00000002u,0x00000002u)))&uvec4(31u)));r0.y=nativeValue157.y;
vec4 nativeValue158=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint((r0).xxxx)));r0.x=nativeValue158.x;
vec4 nativeValue159=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.w=nativeValue159.w;
uint nativeUavAddress160=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress160<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress160]=(r2).xyzw;
vec4 nativeValue161=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000001u,0x00000002u,0x00000003u)))));r0.yzw=nativeValue161.yzw;
vec4 nativeValue162=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r4.w=nativeValue162.w;
uint nativeUavAddress163=(floatBitsToUint((r0).yyyy)).x;
if(nativeUavAddress163<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress163]=(r4).xyzw;
vec4 nativeValue164=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.xy=nativeValue164.xy;
uint nativeUavAddress165=(floatBitsToUint((r0).zzzz)).x;
if(nativeUavAddress165<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress165]=(r1).xyzw;
uint nativeUavAddress166=(floatBitsToUint((r0).wwww)).x;
if(nativeUavAddress166<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress166]=(r3).xyzw;
}
return;
}

void main(){d2SourceCompute();}
