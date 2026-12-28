#version 430
layout(local_size_x=64,local_size_y=1,local_size_z=1)in;
uniform vec4 C_cb0[92];
uniform vec4 C_cb9[64];
uniform vec4 C_cb10[1];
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
vec4 r0,r1,r2,r3,r4,r5,r6,r7;
vec4 nativeValue0=(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)))+((C_cb0[89]).xxxx);r0.x=nativeValue0.x;
vec4 nativeValue1=uintBitsToFloat(sourceFtou((r0).xxxx));r0.x=nativeValue1.x;
vec4 nativeValue2=uintBitsToFloat(uvec4(lessThan(floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx),floatBitsToUint((r0).xxxx)))*0xffffffffu);r0.x=nativeValue2.x;
if(floatBitsToUint((r0).xxxx).x!=0u){
vec4 nativeValue3=uintBitsToFloat(sourceFtou((C_cb0[91]).xxxx));r0.x=nativeValue3.x;
vec4 nativeValue4=(uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)))+((C_cb10[0]).xxxx);r0.y=nativeValue4.y;
vec4 nativeValue5=intBitsToFloat(sourceFtoi((r0).yyyy));r0.y=nativeValue5.y;
vec4 nativeValue6=intBitsToFloat(sourceFtoi((C_cb0[23]).xxxx));r0.z=nativeValue6.z;
vec4 nativeValue7=uintBitsToFloat((floatBitsToUint((r0).zzzz))+(floatBitsToUint((r0).yyyy)));r0.y=nativeValue7.y;
vec4 nativeValue8=vec4(floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx));r0.z=nativeValue8.z;
vec4 nativeValue9=((r0).zzzz)+((C_cb0[19]).xxxx);r1.z=nativeValue9.z;
vec4 nativeValue10=((r1).zzzz)+((C_cb0[21]).xxxx);r0.z=nativeValue10.z;
vec4 nativeValue11=uintBitsToFloat(sourceFtou((r0).zzzz));r0.z=nativeValue11.z;
vec4 nativeValue12=uintBitsToFloat((floatBitsToUint((r0).zzzz))^(floatBitsToUint(uintBitsToFloat(uvec4(0x0000003du,0x0000003du,0x0000003du,0x0000003du)))));r0.w=nativeValue12.w;
vec4 nativeValue13=uintBitsToFloat((floatBitsToUint((r0).zzzz))>>(floatBitsToUint(uintBitsToFloat(uvec4(0x00000010u,0x00000010u,0x00000010u,0x00000010u)))&uvec4(31u)));r0.z=nativeValue13.z;
vec4 nativeValue14=uintBitsToFloat((floatBitsToUint((r0).zzzz))^(floatBitsToUint((r0).wwww)));r0.z=nativeValue14.z;
vec4 nativeValue15=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x00000009u,0x00000009u,0x00000009u,0x00000009u))));r0.z=nativeValue15.z;
vec4 nativeValue16=uintBitsToFloat((floatBitsToUint((r0).zzzz))>>(floatBitsToUint(uintBitsToFloat(uvec4(0x00000004u,0x00000004u,0x00000004u,0x00000004u)))&uvec4(31u)));r0.w=nativeValue16.w;
vec4 nativeValue17=uintBitsToFloat((floatBitsToUint((r0).wwww))^(floatBitsToUint((r0).zzzz)));r0.z=nativeValue17.z;
vec4 nativeValue18=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x27d4eb2du,0x27d4eb2du,0x27d4eb2du,0x27d4eb2du))));r0.z=nativeValue18.z;
vec4 nativeValue19=uintBitsToFloat((floatBitsToUint((r0).zzzz))>>(floatBitsToUint(uintBitsToFloat(uvec4(0x0000000fu,0x0000000fu,0x0000000fu,0x0000000fu)))&uvec4(31u)));r0.w=nativeValue19.w;
vec4 nativeValue20=uintBitsToFloat((floatBitsToUint((r0).wwww))^(floatBitsToUint((r0).zzzz)));r0.z=nativeValue20.z;
vec4 nativeValue21=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue21.z;
vec4 nativeValue22=vec4(floatBitsToUint((r0).zzzz));r0.w=nativeValue22.w;
vec4 nativeValue23=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue23.z;
vec4 nativeValue24=vec4(floatBitsToUint((r0).zzzz));r2.x=nativeValue24.x;
vec4 nativeValue25=((r2).xxxx)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r2.x=nativeValue25.x;
vec4 nativeValue26=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue26.z;
vec4 nativeValue27=vec4(floatBitsToUint((r0).zzzz));r3.x=nativeValue27.x;
vec4 nativeValue28=((r3).xxxx)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r2.y=nativeValue28.y;
vec4 nativeValue29=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue29.z;
vec4 nativeValue30=vec4(floatBitsToUint((r0).zzzz));r3.x=nativeValue30.x;
vec4 nativeValue31=((r3).xxxx)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r2.z=nativeValue31.z;
vec4 nativeValue32=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue32.z;
vec4 nativeValue33=vec4(floatBitsToUint((r0).zzzz));r3.x=nativeValue33.x;
vec4 nativeValue34=((r3).xxxx)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r2.w=nativeValue34.w;
vec4 nativeValue35=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue35.z;
vec4 nativeValue36=vec4(floatBitsToUint((r0).zzzz));r3.x=nativeValue36.x;
vec4 nativeValue37=((r3).xxxx)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r3.x=nativeValue37.x;
vec4 nativeValue38=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue38.z;
vec4 nativeValue39=vec4(floatBitsToUint((r0).zzzz));r4.x=nativeValue39.x;
vec4 nativeValue40=((r4).xxxx)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r3.y=nativeValue40.y;
vec4 nativeValue41=((r0).wwww)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r1.w=nativeValue41.w;
vec4 nativeValue42=fma((r0).wwww,uintBitsToFloat(uvec4(0x2e0be729u,0x309252afu,0x30864f53u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0xc064a55du,0xc04c9ea5u,0x00000000u)));r4.xyz=nativeValue42.xyz;
vec4 nativeValue43=uintBitsToFloat(uvec4(greaterThanEqual((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x4f4e2caau,0x4f800000u,0x4f4301b8u))))*0xffffffffu);r5.xyzw=nativeValue43.xyzw;
vec4 nativeValue44=uintBitsToFloat((floatBitsToUint((r5).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r5.xyz=nativeValue44.xyz;
vec4 nativeValue45=((r5).yzyy)+((r5).xyxx);r5.xy=nativeValue45.xy;
vec4 nativeValue46=((r5).xyxx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x00000000u,0x00000000u)));r5.xy=nativeValue46.xy;
vec4 nativeValue47=((r5).xyxx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x00000000u,0x00000000u)));r5.xy=nativeValue47.xy;
vec4 nativeValue48=fract((r5).xyxx);r5.xy=nativeValue48.xy;
vec4 nativeValue49=((r4).xyxx)*((r5).xyxx);r4.xy=nativeValue49.xy;
vec4 nativeValue50=((r4).xyxx)*(uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x00000000u,0x00000000u)));r4.xy=nativeValue50.xy;
vec4 nativeValue51=((r4).yyyy)+((r4).xxxx);r0.w=nativeValue51.w;
vec4 nativeValue52=sourceSat(((r0).wwww)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu))));r0.w=nativeValue52.w;
vec4 nativeValue53=fma((r0).wwww,uintBitsToFloat(uvec4(0x42200000u,0x42200000u,0x42200000u,0x42200000u)),uintBitsToFloat(uvec4(0xc2200000u,0xc2200000u,0xc2200000u,0xc2200000u)));r0.w=nativeValue53.w;
vec4 nativeValue54=mix(uintBitsToFloat(uvec4(0x350637bdu,0x350637bdu,0x350637bdu,0x350637bdu)),uintBitsToFloat(uvec4(0x3f000008u,0x3f000008u,0x3f000008u,0x3f000008u)),notEqual(floatBitsToUint((r5).wwww),uvec4(0u)));r4.x=nativeValue54.x;
vec4 nativeValue55=((r4).zzzz)*((r4).xxxx);r4.x=nativeValue55.x;
vec4 nativeValue56=sourceSat(fma((r4).xxxx,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu))));r4.x=nativeValue56.x;
vec4 nativeValue57=fma((r4).xxxx,uintBitsToFloat(uvec4(0xbe800000u,0xbe800000u,0xbe800000u,0xbe800000u)),uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)));r4.x=nativeValue57.x;
vec4 nativeValue58=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue58.z;
vec4 nativeValue59=vec4(floatBitsToUint((r0).zzzz));r0.z=nativeValue59.z;
vec4 nativeValue60=((r0).zzzw)*(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x30c90fdbu,0x3c8ef998u)));r0.zw=nativeValue60.zw;
vec4 nativeAngle61=(r0).zzzz;
vec4 nativeValue61=sin(nativeAngle61);r5.x=nativeValue61.x;
vec4 nativeValue62=cos(nativeAngle61);r6.x=nativeValue62.x;
vec4 nativeValue63=((r4).xxxx)*((r5).xxxx);r5.y=nativeValue63.y;
vec4 nativeValue64=((r4).xxxx)*((r6).xxxx);r5.z=nativeValue64.z;
vec4 nativeAngle65=(r0).wwww;
vec4 nativeValue65=sin(nativeAngle65);r4.x=nativeValue65.x;
vec4 nativeValue66=cos(nativeAngle65);r6.x=nativeValue66.x;
vec4 nativeValue67=vec4(dot(((r5).yzyy).xy,((r5).yzyy).xy));r0.z=nativeValue67.z;
vec4 nativeValue68=sqrt((r0).zzzz);r0.z=nativeValue68.z;
vec4 nativeValue69=sourceMax((r0).zzzz,uintBitsToFloat(uvec4(0x38d1b717u,0x38d1b717u,0x38d1b717u,0x38d1b717u)));r0.z=nativeValue69.z;
vec4 nativeValue70=((r5).yyyz)/((r0).zzzz);r0.zw=nativeValue70.zw;
vec4 nativeValue71=((r4).xxxx)*((r0).zzwz);r6.yz=nativeValue71.yz;
vec4 nativeValue72=((r6).xyzx)*(uintBitsToFloat(uvec4(0x3c23d70au,0x3c23d70au,0x3c23d70au,0x00000000u)));r4.xyz=nativeValue72.xyz;
vec4 nativeValue73=((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz));r6.xyz=nativeValue73.xyz;
vec4 nativeValue74=fma(-((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy),(C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz,-((r6).xyzx));r6.xyz=nativeValue74.xyz;
vec4 nativeValue75=vec4(dot((-((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx)).xyz,((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx).xyz));r0.z=nativeValue75.z;
vec4 nativeValue76=-((r0).zzzz);r7.w=nativeValue76.w;
vec4 nativeValue77=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx,(r6).xyzx);r7.xyz=nativeValue77.xyz;
vec4 nativeValue78=(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x3f800000u)))*((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzw);r6.xyzw=nativeValue78.xyzw;
vec4 nativeValue79=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r6).xyzw,(r7).xyzw);r6.xyzw=nativeValue79.xyzw;
vec4 nativeValue80=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r5.xw=nativeValue80.xw;
vec4 nativeValue81=((r5).zzwy)*(-((r6).yyzx));r0.yzw=nativeValue81.yzw;
vec4 nativeValue82=fma((r5).yzwy,-((r6).zxyz),-((r0).yzwy));r7.xyz=nativeValue82.xyz;
vec4 nativeValue83=vec4(dot(((r5).yzyy).xy,(-((r6).yzyy)).xy));r0.y=nativeValue83.y;
vec4 nativeValue84=-((r0).yyyy);r7.w=nativeValue84.w;
vec4 nativeValue85=fma((r6).wwww,(r5).xyzw,(r7).xyzw);r5.xyzw=nativeValue85.xyzw;
vec4 nativeValue86=((r5).yyzx)*((r6).zzxy);r0.yzw=nativeValue86.yzw;
vec4 nativeValue87=fma((r6).yyzx,(r5).zzxy,-((r0).yyzw));r0.yzw=nativeValue87.yzw;
vec4 nativeValue88=fma((r6).wwww,(r5).xxyz,(r0).yyzw);r0.yzw=nativeValue88.yzw;
vec4 nativeValue89=fma((r5).wwww,(r6).xyzx,(r0).yzwy);r5.xyz=nativeValue89.xyz;
vec4 nativeValue90=((r4).zzxy)*(-((r6).yyzx));r0.yzw=nativeValue90.yzw;
vec4 nativeValue91=fma((r4).yzxy,-((r6).zxyz),-((r0).yzwy));r7.xyz=nativeValue91.xyz;
vec4 nativeValue92=vec4(dot(((r4).xyzx).xyz,(-((r6).xyzx)).xyz));r0.y=nativeValue92.y;
vec4 nativeValue93=-((r0).yyyy);r7.w=nativeValue93.w;
vec4 nativeValue94=((r4).xyzx)*((r6).wwww);r4.xyz=nativeValue94.xyz;
vec4 nativeValue95=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r4.w=nativeValue95.w;
vec4 nativeValue96=((r4).xyzw)+((r7).xyzw);r4.xyzw=nativeValue96.xyzw;
vec4 nativeValue97=((r4).yyzx)*((r6).zzxy);r0.yzw=nativeValue97.yzw;
vec4 nativeValue98=fma((r6).yyzx,(r4).zzxy,-((r0).yyzw));r0.yzw=nativeValue98.yzw;
vec4 nativeValue99=fma((r6).wwww,(r4).xxyz,(r0).yyzw);r0.yzw=nativeValue99.yzw;
vec4 nativeValue100=fma((r4).wwww,(r6).xyzx,(r0).yzwy);r4.xyz=nativeValue100.xyz;
vec4 nativeValue101=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000005u,0x00000005u,0x00000005u,0x00000005u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).xxxx));r0.x=nativeValue101.x;
vec4 nativeValue102=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r4.w=nativeValue102.w;
uint nativeUavAddress103=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress103<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress103]=(r4).xyzw;
vec4 nativeValue104=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r4.xyzw=nativeValue104.xyzw;
vec4 nativeValue105=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r5.w=nativeValue105.w;
uint nativeUavAddress106=(floatBitsToUint((r4).xxxx)).x;
if(nativeUavAddress106<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress106]=(r5).xyzw;
vec4 nativeValue107=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.xy=nativeValue107.xy;
uint nativeUavAddress108=(floatBitsToUint((r4).yyyy)).x;
if(nativeUavAddress108<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress108]=(r1).xyzw;
uint nativeUavAddress109=(floatBitsToUint((r4).zzzz)).x;
if(nativeUavAddress109<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress109]=(r2).xyzw;
vec4 nativeValue110=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r3.zw=nativeValue110.zw;
uint nativeUavAddress111=(floatBitsToUint((r4).wwww)).x;
if(nativeUavAddress111<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress111]=(r3).xyzw;
}
return;
}

void main(){d2SourceCompute();}
