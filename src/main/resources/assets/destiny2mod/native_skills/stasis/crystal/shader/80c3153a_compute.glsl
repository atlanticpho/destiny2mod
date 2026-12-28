#version 430
layout(local_size_x=64,local_size_y=1,local_size_z=1)in;
uniform vec4 C_cb0[92];
uniform vec4 C_cb12[8];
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
vec4 r0,r1,r2,r3,r4,r5,r6,r7,r8,r9,r10;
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
vec4 nativeValue31=uintBitsToFloat(floatBitsToUint((r0).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.w=nativeValue31.w;
vec4 nativeValue32=vec4(floatBitsToUint((r0).wwww));r3.y=nativeValue32.y;
vec4 nativeValue33=((r3).xxxy)*(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x2f800000u,0x2f800000u)));r2.zw=nativeValue33.zw;
vec4 nativeValue34=uintBitsToFloat(floatBitsToUint((r0).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.w=nativeValue34.w;
vec4 nativeValue35=vec4(floatBitsToUint((r0).wwww));r3.y=nativeValue35.y;
vec4 nativeValue36=((r3).yyyy)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r4.x=nativeValue36.x;
vec4 nativeValue37=uintBitsToFloat(floatBitsToUint((r0).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.w=nativeValue37.w;
vec4 nativeValue38=vec4(floatBitsToUint((r0).wwww));r3.y=nativeValue38.y;
vec4 nativeValue39=((r3).yyyy)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r4.y=nativeValue39.y;
vec4 nativeValue40=uintBitsToFloat(floatBitsToUint((r0).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.w=nativeValue40.w;
vec4 nativeValue41=vec4(floatBitsToUint((r0).wwww));r3.y=nativeValue41.y;
vec4 nativeValue42=((r3).yyyy)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r4.z=nativeValue42.z;
vec4 nativeValue43=uintBitsToFloat(floatBitsToUint((r0).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.w=nativeValue43.w;
vec4 nativeValue44=vec4(floatBitsToUint((r0).wwww));r3.y=nativeValue44.y;
vec4 nativeValue45=((r3).yyyy)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r4.w=nativeValue45.w;
vec4 nativeValue46=uintBitsToFloat(floatBitsToUint((r0).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.w=nativeValue46.w;
vec4 nativeValue47=vec4(floatBitsToUint((r0).wwww));r3.y=nativeValue47.y;
vec4 nativeValue48=((r3).yyyy)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r5.x=nativeValue48.x;
vec4 nativeValue49=uintBitsToFloat(floatBitsToUint((r0).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.w=nativeValue49.w;
vec4 nativeValue50=vec4(floatBitsToUint((r0).wwww));r3.y=nativeValue50.y;
vec4 nativeValue51=uintBitsToFloat(floatBitsToUint((r0).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.w=nativeValue51.w;
vec4 nativeValue52=vec4(floatBitsToUint((r0).wwww));r3.z=nativeValue52.z;
vec4 nativeValue53=((r3).yyzy)*(uintBitsToFloat(uvec4(0x00000000u,0x2f800000u,0x2f800000u,0x00000000u)));r5.yz=nativeValue53.yz;
vec4 nativeValue54=fma((r3).xxxx,uintBitsToFloat(uvec4(0x2f96e32eu,0x2ed01d7eu,0x2fe74c55u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0x3e4708eeu,0xbf4e98abu,0x00000000u)));r6.xyz=nativeValue54.xyz;
vec4 nativeValue55=uintBitsToFloat(uvec4(greaterThanEqual((r3).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x4e80da7fu,0x4f370a3du,0x4f800000u))))*0xffffffffu);r7.xyzw=nativeValue55.xyzw;
vec4 nativeValue56=uintBitsToFloat((floatBitsToUint((r7).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r7.xyzw=nativeValue56.xyzw;
vec4 nativeValue57=((r7).yzwy)+((r7).xyzx);r7.xyz=nativeValue57.xyz;
vec4 nativeValue58=((r7).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r7.xyz=nativeValue58.xyz;
vec4 nativeValue59=((r7).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r7.xyz=nativeValue59.xyz;
vec4 nativeValue60=fract((r7).xyzx);r7.xyz=nativeValue60.xyz;
vec4 nativeValue61=((r6).xyzx)*((r7).xyzx);r6.xyz=nativeValue61.xyz;
vec4 nativeValue62=((r6).xxxy)+((r6).xxxy);r3.zw=nativeValue62.zw;
vec4 nativeValue63=((r3).wwww)+((r3).zzzz);r3.z=nativeValue63.z;
vec4 nativeValue64=sourceSat(fma((r6).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r3).zzzz));r3.z=nativeValue64.z;
vec4 nativeValue65=((r3).zzzz)+(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x80000000u,0xbf000000u)));r3.zw=nativeValue65.zw;
vec4 nativeValue66=sourceSat(((r3).zzzw)+((r3).zzzw));r3.zw=nativeValue66.zw;
vec4 nativeValue67=((r3).zzzw)*(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x40e00000u,0x41400000u)));r3.zw=nativeValue67.zw;
vec4 nativeValue68=vec4(dot((uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x00000000u))).xy,((r3).zwzz).xy));r3.z=nativeValue68.z;
vec4 nativeValue69=((r3).zzzz)+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r3.z=nativeValue69.z;
vec4 nativeValue70=fma((r3).yyyy,uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)),uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r2.x=nativeValue70.x;
vec4 nativeValue71=fma((r3).xxxx,uintBitsToFloat(uvec4(0x2ea50657u,0x3048420fu,0x2f129931u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0xbf90e6c9u,0x3edacd9fu,0x00000000u)));r6.xyz=nativeValue71.xyz;
vec4 nativeValue72=uintBitsToFloat(uvec4(greaterThanEqual((r3).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x4ece81aau,0x4f1c28f6u,0x4f800000u))))*0xffffffffu);r7.xyzw=nativeValue72.xyzw;
vec4 nativeValue73=uintBitsToFloat((floatBitsToUint((r7).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r7.xyzw=nativeValue73.xyzw;
vec4 nativeValue74=((r7).yzyw)+((r7).xyxz);r3.xyw=nativeValue74.xyw;
vec4 nativeValue75=((r3).xyxw)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x00000000u,0x358637bdu)));r3.xyw=nativeValue75.xyw;
vec4 nativeValue76=((r3).xyxw)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x00000000u,0x3f000000u)));r3.xyw=nativeValue76.xyw;
vec4 nativeValue77=fract((r3).xyxw);r3.xyw=nativeValue77.xyw;
vec4 nativeValue78=((r6).xyxz)*((r3).xyxw);r3.xyw=nativeValue78.xyw;
vec4 nativeValue79=((r3).xyxx)+((r3).xyxx);r3.xy=nativeValue79.xy;
vec4 nativeValue80=((r3).yyyy)+((r3).xxxx);r3.x=nativeValue80.x;
vec4 nativeValue81=sourceSat(fma((r3).wwww,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r3).xxxx));r3.x=nativeValue81.x;
vec4 nativeValue82=fma((r3).xxxx,uintBitsToFloat(uvec4(0x40c00000u,0x40c00000u,0x40c00000u,0x40c00000u)),uintBitsToFloat(uvec4(0xc0400000u,0xc0400000u,0xc0400000u,0xc0400000u)));r1.y=nativeValue82.y;
vec4 nativeValue83=uintBitsToFloat(floatBitsToUint((r0).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.w=nativeValue83.w;
vec4 nativeValue84=vec4(floatBitsToUint((r0).wwww));r3.x=nativeValue84.x;
vec4 nativeValue85=fma((r3).xxxx,uintBitsToFloat(uvec4(0x30000000u,0x30000000u,0x30000000u,0x30000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r6.y=nativeValue85.y;
vec4 nativeValue86=uintBitsToFloat(floatBitsToUint((r0).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.w=nativeValue86.w;
vec4 nativeValue87=vec4(floatBitsToUint((r0).wwww));r3.x=nativeValue87.x;
vec4 nativeValue88=((r3).xxxx)*(uintBitsToFloat(uvec4(0x30c90fdbu,0x30c90fdbu,0x30c90fdbu,0x30c90fdbu)));r3.x=nativeValue88.x;
vec4 nativeValue89=uintBitsToFloat(floatBitsToUint((r0).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.w=nativeValue89.w;
vec4 nativeValue90=vec4(floatBitsToUint((r0).wwww));r0.w=nativeValue90.w;
vec4 nativeValue91=((r0).wwww)*(uintBitsToFloat(uvec4(0x30490fdcu,0x30490fdcu,0x30490fdcu,0x30490fdcu)));r0.w=nativeValue91.w;
vec4 nativeAngle92=(r0).wwww;
vec4 nativeValue92=sin(nativeAngle92);r7.x=nativeValue92.x;
vec4 nativeValue93=cos(nativeAngle92);r8.x=nativeValue93.x;
vec4 nativeAngle94=(r3).xxxx;
vec4 nativeValue94=sin(nativeAngle94);r3.x=nativeValue94.x;
vec4 nativeValue95=cos(nativeAngle94);r9.x=nativeValue95.x;
vec4 nativeValue96=((r7).xxxx)*((r3).xxxx);r8.y=nativeValue96.y;
vec4 nativeValue97=((r7).xxxx)*((r9).xxxx);r8.z=nativeValue97.z;
vec4 nativeValue98=((r3).zzzz)*((r8).xyzx);r3.xyz=nativeValue98.xyz;
vec4 nativeValue99=((C_cb9[int(floatBitsToInt(r0).z)+0]).zxyz)*((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy);r7.xyz=nativeValue99.xyz;
vec4 nativeValue100=fma((C_cb9[int(floatBitsToInt(r0).z)+0]).yzxy,(C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz,-((r7).xyzx));r7.xyz=nativeValue100.xyz;
vec4 nativeValue101=vec4(dot(((C_cb9[int(floatBitsToInt(r0).z)+0]).xyzx).xyz,((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx).xyz));r0.w=nativeValue101.w;
vec4 nativeValue102=-((r0).wwww);r7.w=nativeValue102.w;
vec4 nativeValue103=(C_cb9[int(floatBitsToInt(r0).z)+0]).xyzx;r8.xyz=nativeValue103.xyz;
vec4 nativeValue104=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r8.w=nativeValue104.w;
vec4 nativeValue105=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r8).xyzw,(r7).xyzw);r7.xyzw=nativeValue105.xyzw;
vec4 nativeValue106=((r7).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz));r8.xyz=nativeValue106.xyz;
vec4 nativeValue107=fma(-((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy),(r7).zxyz,-((r8).xyzx));r8.xyz=nativeValue107.xyz;
vec4 nativeValue108=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r7).xyzx,(r8).xyzx);r7.xyz=nativeValue108.xyz;
vec4 nativeValue109=fma((r7).wwww,-((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx),(r7).xyzx);r7.xyz=nativeValue109.xyz;
vec4 nativeValue110=((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz));r8.xyz=nativeValue110.xyz;
vec4 nativeValue111=fma(-((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy),(C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz,-((r8).xyzx));r8.xyz=nativeValue111.xyz;
vec4 nativeValue112=vec4(dot((-((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx)).xyz,((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx).xyz));r0.w=nativeValue112.w;
vec4 nativeValue113=-((r0).wwww);r9.w=nativeValue113.w;
vec4 nativeValue114=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx,(r8).xyzx);r9.xyz=nativeValue114.xyz;
vec4 nativeValue115=(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x3f800000u)))*((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzw);r8.xyzw=nativeValue115.xyzw;
vec4 nativeValue116=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r8).xyzw,(r9).xyzw);r8.xyzw=nativeValue116.xyzw;
vec4 nativeValue117=((C_cb9[int(floatBitsToInt(r0).y)+0]).zxyz)*((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy);r9.xyz=nativeValue117.xyz;
vec4 nativeValue118=fma((C_cb9[int(floatBitsToInt(r0).y)+0]).yzxy,(C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz,-((r9).xyzx));r9.xyz=nativeValue118.xyz;
vec4 nativeValue119=vec4(dot(((C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx).xyz,((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx).xyz));r0.w=nativeValue119.w;
vec4 nativeValue120=-((r0).wwww);r9.w=nativeValue120.w;
vec4 nativeValue121=(C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx;r10.xyz=nativeValue121.xyz;
vec4 nativeValue122=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r10.w=nativeValue122.w;
vec4 nativeValue123=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r10).xyzw,(r9).xyzw);r9.xyzw=nativeValue123.xyzw;
vec4 nativeValue124=((r9).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz));r10.xyz=nativeValue124.xyz;
vec4 nativeValue125=fma(-((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy),(r9).zxyz,-((r10).xyzx));r10.xyz=nativeValue125.xyz;
vec4 nativeValue126=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r9).xyzx,(r10).xyzx);r9.xyz=nativeValue126.xyz;
vec4 nativeValue127=fma((r9).wwww,-((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx),(r9).xyzx);r9.xyz=nativeValue127.xyz;
vec4 nativeValue128=(-((r7).xyzx))+((r9).xyzx);r7.xyz=nativeValue128.xyz;
vec4 nativeValue129=((r6).yyyy)*(-((r8).zzzy));r9.xw=nativeValue129.xw;
vec4 nativeValue130=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r9.yz=nativeValue130.yz;
vec4 nativeValue131=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r6.xzw=nativeValue131.xzw;
vec4 nativeValue132=fma(-((r6).wwyw),-((r8).yzxy),(r9).xyzx);r10.xyz=nativeValue132.xyz;
vec4 nativeValue133=-((r9).wwww);r10.w=nativeValue133.w;
vec4 nativeValue134=fma((r8).wwww,(r6).xyzw,(r10).xyzw);r6.xyzw=nativeValue134.xyzw;
vec4 nativeValue135=((r6).yzxy)*((r8).zxyz);r9.xyz=nativeValue135.xyz;
vec4 nativeValue136=fma((r8).yzxy,(r6).zxyz,-((r9).xyzx));r9.xyz=nativeValue136.xyz;
vec4 nativeValue137=fma((r8).wwww,(r6).xyzx,(r9).xyzx);r6.xyz=nativeValue137.xyz;
vec4 nativeValue138=fma((r6).wwww,(r8).xyzx,(r6).xyzx);r6.xyz=nativeValue138.xyz;
vec4 nativeValue139=((r7).xyzx)+((r6).xyzx);r6.xyz=nativeValue139.xyz;
vec4 nativeValue140=((r3).zxyz)*(-((r8).yzxy));r7.xyz=nativeValue140.xyz;
vec4 nativeValue141=fma((r3).yzxy,-((r8).zxyz),-((r7).xyzx));r7.xyz=nativeValue141.xyz;
vec4 nativeValue142=vec4(dot(((r3).xyzx).xyz,(-((r8).xyzx)).xyz));r0.y=nativeValue142.y;
vec4 nativeValue143=-((r0).yyyy);r7.w=nativeValue143.w;
vec4 nativeValue144=((r3).xyzx)*((r8).wwww);r3.xyz=nativeValue144.xyz;
vec4 nativeValue145=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r3.w=nativeValue145.w;
vec4 nativeValue146=((r3).xyzw)+((r7).xyzw);r3.xyzw=nativeValue146.xyzw;
vec4 nativeValue147=((r3).yzxy)*((r8).zxyz);r7.xyz=nativeValue147.xyz;
vec4 nativeValue148=fma((r8).yzxy,(r3).zxyz,-((r7).xyzx));r7.xyz=nativeValue148.xyz;
vec4 nativeValue149=fma((r8).wwww,(r3).xyzx,(r7).xyzx);r3.xyz=nativeValue149.xyz;
vec4 nativeValue150=fma((r3).wwww,(r8).xyzx,(r3).xyzx);r3.xyz=nativeValue150.xyz;
vec4 nativeValue151=((r6).zxyz)*(-((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy));r7.xyz=nativeValue151.xyz;
vec4 nativeValue152=fma((r6).yzxy,-((C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz),-((r7).xyzx));r7.xyz=nativeValue152.xyz;
vec4 nativeValue153=vec4(dot(((r6).xyzx).xyz,(-((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx)).xyz));r0.y=nativeValue153.y;
vec4 nativeValue154=-((r0).yyyy);r7.w=nativeValue154.w;
vec4 nativeValue155=((r6).xyzx)*((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww);r8.xyz=nativeValue155.xyz;
vec4 nativeValue156=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r8.w=nativeValue156.w;
vec4 nativeValue157=((r7).xyzw)+((r8).xyzw);r7.xyzw=nativeValue157.xyzw;
vec4 nativeValue158=((r7).yzxy)*((C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz);r8.xyz=nativeValue158.xyz;
vec4 nativeValue159=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy,(r7).zxyz,-((r8).xyzx));r8.xyz=nativeValue159.xyz;
vec4 nativeValue160=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r7).xyzx,(r8).xyzx);r7.xyz=nativeValue160.xyz;
vec4 nativeValue161=fma((r7).wwww,(C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx,(r7).xyzx);r7.xyz=nativeValue161.xyz;
vec4 nativeValue162=((r7).xxyz)+((C_cb9[int(floatBitsToInt(r0).z)+0]).xxyz);r0.yzw=nativeValue162.yzw;
vec4 nativeValue163=((r0).yyzw)+(-((C_cb12[7]).xxyz));r0.yzw=nativeValue163.yzw;
vec4 nativeValue164=vec4(dot(((r0).yzwy).xyz,((r0).yzwy).xyz));r0.y=nativeValue164.y;
vec4 nativeValue165=sqrt((r0).yyyy);r6.w=nativeValue165.w;
vec4 nativeValue166=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000006u,0x00000006u,0x00000006u,0x00000006u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).xxxx));r0.x=nativeValue166.x;
vec4 nativeValue167=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r3.w=nativeValue167.w;
uint nativeUavAddress168=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress168<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress168]=(r3).xyzw;
vec4 nativeValue169=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r3.xyzw=nativeValue169.xyzw;
uint nativeUavAddress170=(floatBitsToUint((r3).xxxx)).x;
if(nativeUavAddress170<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress170]=(r6).xyzw;
vec4 nativeValue171=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.xz=nativeValue171.xz;
uint nativeUavAddress172=(floatBitsToUint((r3).yyyy)).x;
if(nativeUavAddress172<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress172]=(r1).xyzw;
uint nativeUavAddress173=(floatBitsToUint((r3).zzzz)).x;
if(nativeUavAddress173<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress173]=(r2).xyzw;
uint nativeUavAddress174=(floatBitsToUint((r3).wwww)).x;
if(nativeUavAddress174<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress174]=(r4).xyzw;
vec4 nativeValue175=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000005u,0x00000005u,0x00000005u,0x00000005u)))));r0.y=nativeValue175.y;
vec4 nativeValue176=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r5.w=nativeValue176.w;
uint nativeUavAddress177=(floatBitsToUint((r0).yyyy)).x;
if(nativeUavAddress177<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress177]=(r5).xyzw;
}
return;
}

void main(){d2SourceCompute();}
