#version 430
layout(local_size_x=64,local_size_y=1,local_size_z=1)in;
uniform vec4 C_cb0[160];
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
vec4 nativeValue15=((r1).zzzz)+((C_cb0[21]).xxxx);r2.x=nativeValue15.x;
vec4 nativeValue16=uintBitsToFloat(sourceFtou((r2).xxxx));r2.x=nativeValue16.x;
vec4 nativeValue17=uintBitsToFloat((floatBitsToUint((r2).xxxx))^(floatBitsToUint(uintBitsToFloat(uvec4(0x0000003du,0x0000003du,0x0000003du,0x0000003du)))));r2.y=nativeValue17.y;
vec4 nativeValue18=uintBitsToFloat((floatBitsToUint((r2).xxxx))>>(floatBitsToUint(uintBitsToFloat(uvec4(0x00000010u,0x00000010u,0x00000010u,0x00000010u)))&uvec4(31u)));r2.x=nativeValue18.x;
vec4 nativeValue19=uintBitsToFloat((floatBitsToUint((r2).xxxx))^(floatBitsToUint((r2).yyyy)));r2.x=nativeValue19.x;
vec4 nativeValue20=uintBitsToFloat(floatBitsToUint((r2).xxxx)*floatBitsToUint(uintBitsToFloat(uvec4(0x00000009u,0x00000009u,0x00000009u,0x00000009u))));r2.x=nativeValue20.x;
vec4 nativeValue21=uintBitsToFloat((floatBitsToUint((r2).xxxx))>>(floatBitsToUint(uintBitsToFloat(uvec4(0x00000004u,0x00000004u,0x00000004u,0x00000004u)))&uvec4(31u)));r2.y=nativeValue21.y;
vec4 nativeValue22=uintBitsToFloat((floatBitsToUint((r2).yyyy))^(floatBitsToUint((r2).xxxx)));r2.x=nativeValue22.x;
vec4 nativeValue23=uintBitsToFloat(floatBitsToUint((r2).xxxx)*floatBitsToUint(uintBitsToFloat(uvec4(0x27d4eb2du,0x27d4eb2du,0x27d4eb2du,0x27d4eb2du))));r2.x=nativeValue23.x;
vec4 nativeValue24=uintBitsToFloat((floatBitsToUint((r2).xxxx))>>(floatBitsToUint(uintBitsToFloat(uvec4(0x0000000fu,0x0000000fu,0x0000000fu,0x0000000fu)))&uvec4(31u)));r2.y=nativeValue24.y;
vec4 nativeValue25=uintBitsToFloat((floatBitsToUint((r2).yyyy))^(floatBitsToUint((r2).xxxx)));r2.x=nativeValue25.x;
vec4 nativeValue26=uintBitsToFloat(floatBitsToUint((r2).xxxx)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r2.x=nativeValue26.x;
vec4 nativeValue27=vec4(floatBitsToUint((r2).xxxx));r2.y=nativeValue27.y;
vec4 nativeValue28=uintBitsToFloat(floatBitsToUint((r2).xxxx)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r2.x=nativeValue28.x;
vec4 nativeValue29=vec4(floatBitsToUint((r2).xxxx));r2.z=nativeValue29.z;
vec4 nativeValue30=((r2).yyzy)*(uintBitsToFloat(uvec4(0x00000000u,0x2f800000u,0x2f800000u,0x00000000u)));r3.yz=nativeValue30.yz;
vec4 nativeValue31=uintBitsToFloat(floatBitsToUint((r2).xxxx)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r2.x=nativeValue31.x;
vec4 nativeValue32=vec4(floatBitsToUint((r2).xxxx));r2.z=nativeValue32.z;
vec4 nativeValue33=uintBitsToFloat(floatBitsToUint((r2).xxxx)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r2.x=nativeValue33.x;
vec4 nativeValue34=vec4(floatBitsToUint((r2).xxxx));r2.w=nativeValue34.w;
vec4 nativeValue35=fma((r2).yyyy,uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)),uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0xbf000000u,0xbf000000u)));r2.y=nativeValue35.y;
vec4 nativeValue36=((r2).wwww)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r4.x=nativeValue36.x;
vec4 nativeValue37=fma((r2).wwww,uintBitsToFloat(uvec4(0x302aaaacu,0x2e7c9de0u,0x308db6dfu,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0x3eb9da9du,0xc05b6dbdu,0x00000000u)));r5.xyz=nativeValue37.xyz;
vec4 nativeValue38=uintBitsToFloat(uvec4(greaterThanEqual((r2).wwww,uintBitsToFloat(uvec4(0x00000000u,0x4e19999au,0x4f681b54u,0x4f800000u))))*0xffffffffu);r6.xyzw=nativeValue38.xyzw;
vec4 nativeValue39=uintBitsToFloat((floatBitsToUint((r6).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r6.xyzw=nativeValue39.xyzw;
vec4 nativeValue40=((r6).yzwy)+((r6).xyzx);r6.xyz=nativeValue40.xyz;
vec4 nativeValue41=((r6).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r6.xyz=nativeValue41.xyz;
vec4 nativeValue42=((r6).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r6.xyz=nativeValue42.xyz;
vec4 nativeValue43=fract((r6).xyzx);r6.xyz=nativeValue43.xyz;
vec4 nativeValue44=((r5).xyzx)*((r6).xyzx);r5.xyz=nativeValue44.xyz;
vec4 nativeValue45=((r5).xyxx)+((r5).xyxx);r5.xy=nativeValue45.xy;
vec4 nativeValue46=((r5).yyyy)+((r5).xxxx);r2.w=nativeValue46.w;
vec4 nativeValue47=sourceSat(fma((r5).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r2).wwww));r2.w=nativeValue47.w;
vec4 nativeValue48=fma((r2).wwww,uintBitsToFloat(uvec4(0xbf666666u,0xbf666666u,0xbf666666u,0xbf666666u)),uintBitsToFloat(uvec4(0xbdcccccdu,0xbdcccccdu,0xbdcccccdu,0xbdcccccdu)));r2.w=nativeValue48.w;
vec4 nativeValue49=((r2).zzzz)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r3.w=nativeValue49.w;
vec4 nativeValue50=fma((r2).zzzz,uintBitsToFloat(uvec4(0x309b3333u,0x2f127d24u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0x3edb05b8u,0x00000000u,0x00000000u)));r5.xy=nativeValue50.xy;
vec4 nativeValue51=uintBitsToFloat(uvec4(greaterThanEqual((r2).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x4dcccccdu,0x4f800000u,0x00000000u))))*0xffffffffu);r6.xyz=nativeValue51.xyz;
vec4 nativeValue52=uintBitsToFloat((floatBitsToUint((r6).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r6.xyz=nativeValue52.xyz;
vec4 nativeValue53=((r6).yyyz)+((r6).xxxy);r5.zw=nativeValue53.zw;
vec4 nativeValue54=((r5).zzzw)+(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x358637bdu,0x358637bdu)));r5.zw=nativeValue54.zw;
vec4 nativeValue55=((r5).zzzw)*(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f000000u,0x3f000000u)));r5.zw=nativeValue55.zw;
vec4 nativeValue56=fract((r5).zzzw);r5.zw=nativeValue56.zw;
vec4 nativeValue57=((r5).xyxx)*((r5).zwzz);r5.xy=nativeValue57.xy;
vec4 nativeValue58=((r5).xyxx)*(uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x00000000u,0x00000000u)));r5.xy=nativeValue58.xy;
vec4 nativeValue59=((r5).yyyy)+((r5).xxxx);r2.z=nativeValue59.z;
vec4 nativeValue60=((r2).zzzz)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu)));r2.z=nativeValue60.z;
vec4 nativeValue61=sourceMin((r2).zzzz,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r2.z=nativeValue61.z;
vec4 nativeValue62=fma((r2).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r3.x=nativeValue62.x;
vec4 nativeValue63=((r0).wwww)+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.w=nativeValue63.w;
vec4 nativeValue64=((r0).wwww)/((C_cb0[89]).xxxx);r0.w=nativeValue64.w;
vec4 nativeValue65=(-((r0).wwww))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r2.z=nativeValue65.z;
vec4 nativeValue66=((r2).zzzz)*((C_cb0[22]).xxxx);r2.z=nativeValue66.z;
vec4 nativeValue67=((r2).zzzz)/((r3).xxxx);r5.w=nativeValue67.w;
vec4 nativeValue68=uintBitsToFloat(floatBitsToUint((r2).xxxx)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r2.x=nativeValue68.x;
vec4 nativeValue69=vec4(floatBitsToUint((r2).xxxx));r2.z=nativeValue69.z;
vec4 nativeValue70=fma((r2).zzzz,uintBitsToFloat(uvec4(0x30000000u,0x30000000u,0x30000000u,0x30000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r6.x=nativeValue70.x;
vec4 nativeValue71=uintBitsToFloat(floatBitsToUint((r2).xxxx)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r2.x=nativeValue71.x;
vec4 nativeValue72=vec4(floatBitsToUint((r2).xxxx));r2.z=nativeValue72.z;
vec4 nativeValue73=fma((r2).zzzz,uintBitsToFloat(uvec4(0x30000000u,0x30000000u,0x30000000u,0x30000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r6.y=nativeValue73.y;
vec4 nativeValue74=uintBitsToFloat(floatBitsToUint((r2).xxxx)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r2.x=nativeValue74.x;
vec4 nativeValue75=vec4(floatBitsToUint((r2).xxxx));r2.x=nativeValue75.x;
vec4 nativeValue76=fma((r2).xxxx,uintBitsToFloat(uvec4(0x30000000u,0x30000000u,0x30000000u,0x30000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r6.z=nativeValue76.z;
vec4 nativeValue77=vec4(dot(((r6).xyzx).xyz,((r6).xyzx).xyz));r2.x=nativeValue77.x;
vec4 nativeValue78=inversesqrt((r2).xxxx);r2.x=nativeValue78.x;
vec4 nativeValue79=((r2).xxxx)*((r6).xyzx);r6.xyz=nativeValue79.xyz;
vec4 nativeValue80=((r6).xyzx)*(uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x00000000u)));r6.xyz=nativeValue80.xyz;
vec4 nativeValue81=((r2).wwww)*(uintBitsToFloat(uvec4(0x3f800000u,0x00000000u,0x00000000u,0x00000000u)));r2.xzw=nativeValue81.xzw;
vec4 nativeValue82=uintBitsToFloat(uvec4(lessThan((C_cb0[157]).xxxx,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u))))*0xffffffffu);r6.w=nativeValue82.w;
vec4 nativeValue83=(-((C_cb0[159]).xyzx))+((C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx);r7.xyz=nativeValue83.xyz;
vec4 nativeValue84=fma((r0).wwww,(r7).xyzx,(C_cb0[159]).xyzx);r7.xyz=nativeValue84.xyz;
vec4 nativeValue85=(-((C_cb0[158]).xyzw))+((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzw);r8.xyzw=nativeValue85.xyzw;
vec4 nativeValue86=fma((r0).wwww,(r8).xyzw,(C_cb0[158]).xyzw);r8.xyzw=nativeValue86.xyzw;
vec4 nativeValue87=vec4(dot(((r8).xyzw).xyzw,((r8).xyzw).xyzw));r0.w=nativeValue87.w;
vec4 nativeValue88=inversesqrt((r0).wwww);r0.w=nativeValue88.w;
vec4 nativeValue89=((r0).wwww)*((r8).xyzw);r8.xyzw=nativeValue89.xyzw;
vec4 nativeValue90=mix((r8).xyzw,(C_cb9[int(floatBitsToInt(r0).y)+32]).xyzw,notEqual(floatBitsToUint((r6).wwww),uvec4(0u)));r8.xyzw=nativeValue90.xyzw;
vec4 nativeValue91=mix((r7).xyzx,(C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx,notEqual(floatBitsToUint((r6).wwww),uvec4(0u)));r7.xyz=nativeValue91.xyz;
vec4 nativeValue92=((C_cb9[int(floatBitsToInt(r0).z)+0]).zxyz)*((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy);r9.xyz=nativeValue92.xyz;
vec4 nativeValue93=fma((C_cb9[int(floatBitsToInt(r0).z)+0]).yzxy,(C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz,-((r9).xyzx));r9.xyz=nativeValue93.xyz;
vec4 nativeValue94=vec4(dot(((C_cb9[int(floatBitsToInt(r0).z)+0]).xyzx).xyz,((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx).xyz));r0.y=nativeValue94.y;
vec4 nativeValue95=-((r0).yyyy);r9.w=nativeValue95.w;
vec4 nativeValue96=(C_cb9[int(floatBitsToInt(r0).z)+0]).xyzx;r10.xyz=nativeValue96.xyz;
vec4 nativeValue97=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r10.w=nativeValue97.w;
vec4 nativeValue98=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r10).xyzw,(r9).xyzw);r9.xyzw=nativeValue98.xyzw;
vec4 nativeValue99=((r9).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz));r10.xyz=nativeValue99.xyz;
vec4 nativeValue100=fma(-((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy),(r9).zxyz,-((r10).xyzx));r10.xyz=nativeValue100.xyz;
vec4 nativeValue101=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r9).xyzx,(r10).xyzx);r9.xyz=nativeValue101.xyz;
vec4 nativeValue102=fma((r9).wwww,-((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx),(r9).xyzx);r9.xyz=nativeValue102.xyz;
vec4 nativeValue103=((r8).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz));r10.xyz=nativeValue103.xyz;
vec4 nativeValue104=fma(-((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy),(r8).zxyz,-((r10).xyzx));r10.xyz=nativeValue104.xyz;
vec4 nativeValue105=vec4(dot((-((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx)).xyz,((r8).xyzx).xyz));r0.y=nativeValue105.y;
vec4 nativeValue106=-((r0).yyyy);r11.w=nativeValue106.w;
vec4 nativeValue107=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r8).xyzx,(r10).xyzx);r11.xyz=nativeValue107.xyz;
vec4 nativeValue108=(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x3f800000u)))*((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzw);r10.xyzw=nativeValue108.xyzw;
vec4 nativeValue109=fma((r8).wwww,(r10).xyzw,(r11).xyzw);r8.xyzw=nativeValue109.xyzw;
vec4 nativeValue110=((r7).zxyz)*((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy);r10.xyz=nativeValue110.xyz;
vec4 nativeValue111=fma((r7).yzxy,(C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz,-((r10).xyzx));r10.xyz=nativeValue111.xyz;
vec4 nativeValue112=vec4(dot(((r7).xyzx).xyz,((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx).xyz));r0.y=nativeValue112.y;
vec4 nativeValue113=-((r0).yyyy);r10.w=nativeValue113.w;
vec4 nativeValue114=((r7).xyzx)*((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww);r7.xyz=nativeValue114.xyz;
vec4 nativeValue115=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r7.w=nativeValue115.w;
vec4 nativeValue116=((r7).xyzw)+((r10).xyzw);r7.xyzw=nativeValue116.xyzw;
vec4 nativeValue117=((r7).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz));r10.xyz=nativeValue117.xyz;
vec4 nativeValue118=fma(-((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy),(r7).zxyz,-((r10).xyzx));r10.xyz=nativeValue118.xyz;
vec4 nativeValue119=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r7).xyzx,(r10).xyzx);r7.xyz=nativeValue119.xyz;
vec4 nativeValue120=fma((r7).wwww,-((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx),(r7).xyzx);r7.xyz=nativeValue120.xyz;
vec4 nativeValue121=((r7).xyzx)+(-((r9).xyzx));r7.xyz=nativeValue121.xyz;
vec4 nativeValue122=((r6).zxyz)*(-((r8).yzxy));r9.xyz=nativeValue122.xyz;
vec4 nativeValue123=fma((r6).yzxy,-((r8).zxyz),-((r9).xyzx));r9.xyz=nativeValue123.xyz;
vec4 nativeValue124=vec4(dot(((r6).xyzx).xyz,(-((r8).xyzx)).xyz));r0.y=nativeValue124.y;
vec4 nativeValue125=-((r0).yyyy);r9.w=nativeValue125.w;
vec4 nativeValue126=((r6).xyzx)*((r8).wwww);r6.xyz=nativeValue126.xyz;
vec4 nativeValue127=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r6.w=nativeValue127.w;
vec4 nativeValue128=((r6).xyzw)+((r9).xyzw);r6.xyzw=nativeValue128.xyzw;
vec4 nativeValue129=((r6).yzxy)*((r8).zxyz);r9.xyz=nativeValue129.xyz;
vec4 nativeValue130=fma((r8).yzxy,(r6).zxyz,-((r9).xyzx));r9.xyz=nativeValue130.xyz;
vec4 nativeValue131=fma((r8).wwww,(r6).xyzx,(r9).xyzx);r6.xyz=nativeValue131.xyz;
vec4 nativeValue132=fma((r6).wwww,(r8).xyzx,(r6).xyzx);r6.xyz=nativeValue132.xyz;
vec4 nativeValue133=((r7).xyzx)+((r6).xyzx);r5.xyz=nativeValue133.xyz;
vec4 nativeValue134=((r2).wwxx)*(-((r8).zxyx));r6.xyzw=nativeValue134.xyzw;
vec4 nativeValue135=fma(-((r2).wxww),-((r8).yzxy),(r6).xyzx);r7.xyz=nativeValue135.xyz;
vec4 nativeValue136=-((r6).wwww);r7.w=nativeValue136.w;
vec4 nativeValue137=((r2).xzwx)*((r8).wwww);r6.xyz=nativeValue137.xyz;
vec4 nativeValue138=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r6.w=nativeValue138.w;
vec4 nativeValue139=((r6).xyzw)+((r7).xyzw);r6.xyzw=nativeValue139.xyzw;
vec4 nativeValue140=((r6).yyzx)*((r8).zzxy);r2.xzw=nativeValue140.xzw;
vec4 nativeValue141=fma((r8).yyzx,(r6).zzxy,-((r2).xxzw));r2.xzw=nativeValue141.xzw;
vec4 nativeValue142=fma((r8).wwww,(r6).xxyz,(r2).xxzw);r2.xzw=nativeValue142.xzw;
vec4 nativeValue143=fma((r6).wwww,(r8).xxyz,(r2).xxzw);r2.xzw=nativeValue143.xzw;
vec4 nativeValue144=fma((C_cb0[153]).xyzx,(r2).yyyy,(r2).xzwx);r2.xyz=nativeValue144.xyz;
vec4 nativeValue145=((r5).zxyz)*(-((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy));r6.xyz=nativeValue145.xyz;
vec4 nativeValue146=fma((r5).yzxy,-((C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz),-((r6).xyzx));r6.xyz=nativeValue146.xyz;
vec4 nativeValue147=vec4(dot(((r5).xyzx).xyz,(-((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx)).xyz));r0.y=nativeValue147.y;
vec4 nativeValue148=-((r0).yyyy);r6.w=nativeValue148.w;
vec4 nativeValue149=((r5).xyzx)*((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww);r7.xyz=nativeValue149.xyz;
vec4 nativeValue150=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r7.w=nativeValue150.w;
vec4 nativeValue151=((r6).xyzw)+((r7).xyzw);r6.xyzw=nativeValue151.xyzw;
vec4 nativeValue152=((r6).yzxy)*((C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz);r7.xyz=nativeValue152.xyz;
vec4 nativeValue153=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy,(r6).zxyz,-((r7).xyzx));r7.xyz=nativeValue153.xyz;
vec4 nativeValue154=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r6).xyzx,(r7).xyzx);r6.xyz=nativeValue154.xyz;
vec4 nativeValue155=fma((r6).wwww,(C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx,(r6).xyzx);r6.xyz=nativeValue155.xyz;
vec4 nativeValue156=((r6).xxyz)+((C_cb9[int(floatBitsToInt(r0).z)+0]).xxyz);r0.yzw=nativeValue156.yzw;
vec4 nativeValue157=((r0).yyzw)+(-((C_cb12[7]).xxyz));r0.yzw=nativeValue157.yzw;
vec4 nativeValue158=vec4(dot(((r0).yzwy).xyz,((r0).yzwy).xyz));r0.y=nativeValue158.y;
vec4 nativeValue159=sqrt((r0).yyyy);r2.w=nativeValue159.w;
vec4 nativeValue160=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000005u,0x00000005u,0x00000005u,0x00000005u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).xxxx));r0.x=nativeValue160.x;
uint nativeUavAddress161=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress161<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress161]=(r2).xyzw;
vec4 nativeValue162=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r2.xyzw=nativeValue162.xyzw;
uint nativeUavAddress163=(floatBitsToUint((r2).xxxx)).x;
if(nativeUavAddress163<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress163]=(r5).xyzw;
vec4 nativeValue164=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.xyw=nativeValue164.xyw;
uint nativeUavAddress165=(floatBitsToUint((r2).yyyy)).x;
if(nativeUavAddress165<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress165]=(r1).xyzw;
uint nativeUavAddress166=(floatBitsToUint((r2).zzzz)).x;
if(nativeUavAddress166<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress166]=(r3).xyzw;
vec4 nativeValue167=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r4.yzw=nativeValue167.yzw;
uint nativeUavAddress168=(floatBitsToUint((r2).wwww)).x;
if(nativeUavAddress168<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress168]=(r4).xyzw;
}
return;
}

void main(){d2SourceCompute();}
