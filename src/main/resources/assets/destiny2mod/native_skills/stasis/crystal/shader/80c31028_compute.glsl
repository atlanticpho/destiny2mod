#version 430
layout(local_size_x=64,local_size_y=1,local_size_z=1)in;
uniform vec4 C_cb0[92];
uniform vec4 C_cb13[1];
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
vec4 nativeValue32=uintBitsToFloat(floatBitsToUint((r0).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.w=nativeValue32.w;
vec4 nativeValue33=vec4(floatBitsToUint((r0).wwww));r2.w=nativeValue33.w;
vec4 nativeValue34=((r2).yzwy)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x00000000u)));r3.xyz=nativeValue34.xyz;
vec4 nativeValue35=((r2).xxxx)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r1.w=nativeValue35.w;
vec4 nativeValue36=fma((r2).xxxx,uintBitsToFloat(uvec4(0x2f666666u,0x2f666666u,0x2f666666u,0x2f666666u)),uintBitsToFloat(uvec4(0x3dcccccdu,0x3dcccccdu,0x3dcccccdu,0x3dcccccdu)));r2.w=nativeValue36.w;
vec4 nativeValue37=(uintBitsToFloat(uvec4(0x40a00000u,0x40a00000u,0x40a00000u,0x40a00000u)))*((C_cb13[0]).xxxx);r4.x=nativeValue37.x;
vec4 nativeValue38=floor((r4).xxxx);r4.x=nativeValue38.x;
vec4 nativeValue39=vec4(dot(((r4).xxxx).xyzw,(uintBitsToFloat(uvec4(0x3f7553f7u,0x3fa11d0eu,0x410ca03fu,0x4284710au))).xyzw));r4.x=nativeValue39.x;
vec4 nativeValue40=fract((r4).xxxx);r4.x=nativeValue40.x;
vec4 nativeValue41=((r4).xxxx)*((r4).xxxx);r4.x=nativeValue41.x;
vec4 nativeValue42=((r4).xxxx)*(uintBitsToFloat(uvec4(0x437b0000u,0x437b0000u,0x437b0000u,0x437b0000u)));r4.x=nativeValue42.x;
vec4 nativeValue43=fract((r4).xxxx);r4.x=nativeValue43.x;
vec4 nativeValue44=sourceSat(fma((r4).xxxx,uintBitsToFloat(uvec4(0x401c71c9u,0x401c71c9u,0x401c71c9u,0x401c71c9u)),uintBitsToFloat(uvec4(0xbf838e3bu,0xbf838e3bu,0xbf838e3bu,0xbf838e3bu))));r4.x=nativeValue44.x;
vec4 nativeValue45=fma((r4).xxxx,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r4.x=nativeValue45.x;
vec4 nativeValue46=((r2).wwww)*((r4).xxxx);r2.w=nativeValue46.w;
vec4 nativeValue47=sourceSat((C_cb0[3]).zzzz);r4.x=nativeValue47.x;
vec4 nativeValue48=fma((r4).xxxx,uintBitsToFloat(uvec4(0x00000000u,0xc02ff5a1u,0xbe57c4a0u,0x410b8d40u)),uintBitsToFloat(uvec4(0x00000000u,0x40283f9eu,0x3f47f866u,0xc1acda98u)));r4.yzw=nativeValue48.yzw;
vec4 nativeValue49=fma((r4).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x3ee4d24eu,0x41986140u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0xbd1362e9u,0xc0a53531u,0x00000000u)));r5.xyz=nativeValue49.xyz;
vec4 nativeValue50=((r4).xxxx)*((r4).xxxx);r5.w=nativeValue50.w;
vec4 nativeValue51=fma((r4).yyzw,(r5).wwww,(r5).xxyz);r4.yzw=nativeValue51.yzw;
vec4 nativeValue52=uintBitsToFloat(uvec4(greaterThanEqual((r4).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x3e8e38ebu,0x3f45b057u,0x3f800000u))))*0xffffffffu);r5.xyzw=nativeValue52.xyzw;
vec4 nativeValue53=uintBitsToFloat((floatBitsToUint((r5).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r5.xyzw=nativeValue53.xyzw;
vec4 nativeValue54=((r5).yzwy)+((r5).xyzx);r5.xyz=nativeValue54.xyz;
vec4 nativeValue55=((r5).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r5.xyz=nativeValue55.xyz;
vec4 nativeValue56=((r5).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r5.xyz=nativeValue56.xyz;
vec4 nativeValue57=fract((r5).xyzx);r5.xyz=nativeValue57.xyz;
vec4 nativeValue58=((r4).yzwy)*((r5).xyzx);r4.xyz=nativeValue58.xyz;
vec4 nativeValue59=((r4).xyxx)*(uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x00000000u,0x00000000u)));r4.xy=nativeValue59.xy;
vec4 nativeValue60=((r4).yyyy)+((r4).xxxx);r4.x=nativeValue60.x;
vec4 nativeValue61=fma((r4).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r4).xxxx);r4.x=nativeValue61.x;
vec4 nativeValue62=sourceSat(fma((r5).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r4).xxxx));r4.x=nativeValue62.x;
vec4 nativeValue63=fma((r4).xxxx,uintBitsToFloat(uvec4(0x40200000u,0x40200000u,0x40200000u,0x40200000u)),uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r4.x=nativeValue63.x;
vec4 nativeValue64=((r2).wwww)*((r4).xxxx);r2.w=nativeValue64.w;
vec4 nativeValue65=fma((r2).yyyy,uintBitsToFloat(uvec4(0x2e23d70au,0x2e23d70au,0x2e23d70au,0x2e23d70au)),uintBitsToFloat(uvec4(0x3dcccccdu,0x3dcccccdu,0x3dcccccdu,0x3dcccccdu)));r2.y=nativeValue65.y;
vec4 nativeValue66=fma((r2).zzzz,uintBitsToFloat(uvec4(0x2ecccccdu,0x30b15f16u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0xc0915f16u,0x00000000u,0x00000000u)));r4.xy=nativeValue66.xy;
vec4 nativeValue67=uintBitsToFloat(uvec4(greaterThanEqual((r2).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x4f62221du,0x4f800000u,0x00000000u))))*0xffffffffu);r5.xyz=nativeValue67.xyz;
vec4 nativeValue68=uintBitsToFloat((floatBitsToUint((r5).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r5.xyz=nativeValue68.xyz;
vec4 nativeValue69=((r5).yyyz)+((r5).xxxy);r4.zw=nativeValue69.zw;
vec4 nativeValue70=((r4).zzzw)+(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x358637bdu,0x358637bdu)));r4.zw=nativeValue70.zw;
vec4 nativeValue71=((r4).zzzw)*(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f000000u,0x3f000000u)));r4.zw=nativeValue71.zw;
vec4 nativeValue72=fract((r4).zzzw);r4.zw=nativeValue72.zw;
vec4 nativeValue73=((r4).xyxx)*((r4).zwzz);r4.xy=nativeValue73.xy;
vec4 nativeValue74=((r4).xyxx)*(uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x00000000u,0x00000000u)));r4.xy=nativeValue74.xy;
vec4 nativeValue75=((r4).yyyy)+((r4).xxxx);r2.z=nativeValue75.z;
vec4 nativeValue76=sourceSat(((r2).zzzz)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu))));r2.z=nativeValue76.z;
vec4 nativeValue77=fma((r2).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),uintBitsToFloat(uvec4(0x40800000u,0x40800000u,0x40800000u,0x40800000u)));r1.z=nativeValue77.z;
vec4 nativeValue78=fma((r2).xxxx,uintBitsToFloat(uvec4(0x2ea50657u,0x3048420fu,0x2f129931u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0xbf90e6c9u,0x3edacd9fu,0x00000000u)));r4.xyz=nativeValue78.xyz;
vec4 nativeValue79=uintBitsToFloat(uvec4(greaterThanEqual((r2).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x4ece81aau,0x4f1c28f6u,0x4f800000u))))*0xffffffffu);r5.xyzw=nativeValue79.xyzw;
vec4 nativeValue80=uintBitsToFloat((floatBitsToUint((r5).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r5.xyzw=nativeValue80.xyzw;
vec4 nativeValue81=((r5).yzwy)+((r5).xyzx);r5.xyz=nativeValue81.xyz;
vec4 nativeValue82=((r5).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r5.xyz=nativeValue82.xyz;
vec4 nativeValue83=((r5).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r5.xyz=nativeValue83.xyz;
vec4 nativeValue84=fract((r5).xyzx);r5.xyz=nativeValue84.xyz;
vec4 nativeValue85=((r4).xyzx)*((r5).xyzx);r4.xyz=nativeValue85.xyz;
vec4 nativeValue86=((r4).xxyx)+((r4).xxyx);r2.xz=nativeValue86.xz;
vec4 nativeValue87=((r2).zzzz)+((r2).xxxx);r2.x=nativeValue87.x;
vec4 nativeValue88=sourceSat(fma((r4).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r2).xxxx));r2.x=nativeValue88.x;
vec4 nativeValue89=fma((r2).xxxx,uintBitsToFloat(uvec4(0x40c00000u,0x40c00000u,0x40c00000u,0x40c00000u)),uintBitsToFloat(uvec4(0xc0400000u,0xc0400000u,0xc0400000u,0xc0400000u)));r4.w=nativeValue89.w;
vec4 nativeValue90=uintBitsToFloat(floatBitsToUint((r0).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.w=nativeValue90.w;
vec4 nativeValue91=vec4(floatBitsToUint((r0).wwww));r2.x=nativeValue91.x;
vec4 nativeValue92=fma((r2).xxxx,uintBitsToFloat(uvec4(0x30000000u,0x30000000u,0x30000000u,0x30000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r5.x=nativeValue92.x;
vec4 nativeValue93=uintBitsToFloat(floatBitsToUint((r0).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.w=nativeValue93.w;
vec4 nativeValue94=vec4(floatBitsToUint((r0).wwww));r2.x=nativeValue94.x;
vec4 nativeValue95=fma((r2).xxxx,uintBitsToFloat(uvec4(0x30000000u,0x30000000u,0x30000000u,0x30000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r5.y=nativeValue95.y;
vec4 nativeValue96=uintBitsToFloat(floatBitsToUint((r0).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.w=nativeValue96.w;
vec4 nativeValue97=vec4(floatBitsToUint((r0).wwww));r0.w=nativeValue97.w;
vec4 nativeValue98=fma((r0).wwww,uintBitsToFloat(uvec4(0x30000000u,0x30000000u,0x30000000u,0x30000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r5.z=nativeValue98.z;
vec4 nativeValue99=vec4(dot(((r5).xyzx).xyz,((r5).xyzx).xyz));r0.w=nativeValue99.w;
vec4 nativeValue100=inversesqrt((r0).wwww);r0.w=nativeValue100.w;
vec4 nativeValue101=((r0).wwww)*((r5).xyzx);r5.xyz=nativeValue101.xyz;
vec4 nativeValue102=((r2).yyyy)*((r5).xyzx);r2.xyz=nativeValue102.xyz;
vec4 nativeValue103=((r2).xyzx)*(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x400ccccdu,0x00000000u)));r2.xyz=nativeValue103.xyz;
vec4 nativeValue104=vec4(dot(((r2).xyzx).xyz,((r2).xyzx).xyz));r0.w=nativeValue104.w;
vec4 nativeValue105=inversesqrt((r0).wwww);r0.w=nativeValue105.w;
vec4 nativeValue106=((r0).wwww)*((r2).xyzx);r5.xyz=nativeValue106.xyz;
vec4 nativeValue107=((r2).wwww)*((r5).xyzx);r5.xyz=nativeValue107.xyz;
vec4 nativeValue108=((C_cb9[int(floatBitsToInt(r0).z)+0]).zxyz)*((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy);r6.xyz=nativeValue108.xyz;
vec4 nativeValue109=fma((C_cb9[int(floatBitsToInt(r0).z)+0]).yzxy,(C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz,-((r6).xyzx));r6.xyz=nativeValue109.xyz;
vec4 nativeValue110=vec4(dot(((C_cb9[int(floatBitsToInt(r0).z)+0]).xyzx).xyz,((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx).xyz));r0.w=nativeValue110.w;
vec4 nativeValue111=-((r0).wwww);r6.w=nativeValue111.w;
vec4 nativeValue112=(C_cb9[int(floatBitsToInt(r0).z)+0]).xyzx;r7.xyz=nativeValue112.xyz;
vec4 nativeValue113=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r7.w=nativeValue113.w;
vec4 nativeValue114=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r7).xyzw,(r6).xyzw);r6.xyzw=nativeValue114.xyzw;
vec4 nativeValue115=((r6).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz));r7.xyz=nativeValue115.xyz;
vec4 nativeValue116=fma(-((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy),(r6).zxyz,-((r7).xyzx));r7.xyz=nativeValue116.xyz;
vec4 nativeValue117=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r6).xyzx,(r7).xyzx);r6.xyz=nativeValue117.xyz;
vec4 nativeValue118=fma((r6).wwww,-((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx),(r6).xyzx);r6.xyz=nativeValue118.xyz;
vec4 nativeValue119=((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz));r7.xyz=nativeValue119.xyz;
vec4 nativeValue120=fma(-((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy),(C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz,-((r7).xyzx));r7.xyz=nativeValue120.xyz;
vec4 nativeValue121=vec4(dot((-((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx)).xyz,((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx).xyz));r0.w=nativeValue121.w;
vec4 nativeValue122=-((r0).wwww);r8.w=nativeValue122.w;
vec4 nativeValue123=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx,(r7).xyzx);r8.xyz=nativeValue123.xyz;
vec4 nativeValue124=(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x3f800000u)))*((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzw);r7.xyzw=nativeValue124.xyzw;
vec4 nativeValue125=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r7).xyzw,(r8).xyzw);r7.xyzw=nativeValue125.xyzw;
vec4 nativeValue126=((C_cb9[int(floatBitsToInt(r0).y)+0]).zxyz)*((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy);r8.xyz=nativeValue126.xyz;
vec4 nativeValue127=fma((C_cb9[int(floatBitsToInt(r0).y)+0]).yzxy,(C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz,-((r8).xyzx));r8.xyz=nativeValue127.xyz;
vec4 nativeValue128=vec4(dot(((C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx).xyz,((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx).xyz));r0.w=nativeValue128.w;
vec4 nativeValue129=-((r0).wwww);r8.w=nativeValue129.w;
vec4 nativeValue130=(C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx;r9.xyz=nativeValue130.xyz;
vec4 nativeValue131=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r9.w=nativeValue131.w;
vec4 nativeValue132=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r9).xyzw,(r8).xyzw);r8.xyzw=nativeValue132.xyzw;
vec4 nativeValue133=((r8).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz));r9.xyz=nativeValue133.xyz;
vec4 nativeValue134=fma(-((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy),(r8).zxyz,-((r9).xyzx));r9.xyz=nativeValue134.xyz;
vec4 nativeValue135=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r8).xyzx,(r9).xyzx);r8.xyz=nativeValue135.xyz;
vec4 nativeValue136=fma((r8).wwww,-((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx),(r8).xyzx);r8.xyz=nativeValue136.xyz;
vec4 nativeValue137=(-((r6).xyzx))+((r8).xyzx);r6.xyz=nativeValue137.xyz;
vec4 nativeValue138=((r2).zxyz)*(-((r7).yzxy));r8.xyz=nativeValue138.xyz;
vec4 nativeValue139=fma((r2).yzxy,-((r7).zxyz),-((r8).xyzx));r8.xyz=nativeValue139.xyz;
vec4 nativeValue140=vec4(dot(((r2).xyzx).xyz,(-((r7).xyzx)).xyz));r0.y=nativeValue140.y;
vec4 nativeValue141=-((r0).yyyy);r8.w=nativeValue141.w;
vec4 nativeValue142=((r2).xyzx)*((r7).wwww);r2.xyz=nativeValue142.xyz;
vec4 nativeValue143=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.w=nativeValue143.w;
vec4 nativeValue144=((r2).xyzw)+((r8).xyzw);r2.xyzw=nativeValue144.xyzw;
vec4 nativeValue145=((r2).yzxy)*((r7).zxyz);r8.xyz=nativeValue145.xyz;
vec4 nativeValue146=fma((r7).yzxy,(r2).zxyz,-((r8).xyzx));r8.xyz=nativeValue146.xyz;
vec4 nativeValue147=fma((r7).wwww,(r2).xyzx,(r8).xyzx);r2.xyz=nativeValue147.xyz;
vec4 nativeValue148=fma((r2).wwww,(r7).xyzx,(r2).xyzx);r2.xyz=nativeValue148.xyz;
vec4 nativeValue149=((r6).xyzx)+((r2).xyzx);r2.xyz=nativeValue149.xyz;
vec4 nativeValue150=((r5).zxyz)*(-((r7).yzxy));r6.xyz=nativeValue150.xyz;
vec4 nativeValue151=fma((r5).yzxy,-((r7).zxyz),-((r6).xyzx));r6.xyz=nativeValue151.xyz;
vec4 nativeValue152=vec4(dot(((r5).xyzx).xyz,(-((r7).xyzx)).xyz));r0.y=nativeValue152.y;
vec4 nativeValue153=-((r0).yyyy);r6.w=nativeValue153.w;
vec4 nativeValue154=((r5).xyzx)*((r7).wwww);r5.xyz=nativeValue154.xyz;
vec4 nativeValue155=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r5.w=nativeValue155.w;
vec4 nativeValue156=((r5).xyzw)+((r6).xyzw);r5.xyzw=nativeValue156.xyzw;
vec4 nativeValue157=((r5).yzxy)*((r7).zxyz);r6.xyz=nativeValue157.xyz;
vec4 nativeValue158=fma((r7).yzxy,(r5).zxyz,-((r6).xyzx));r6.xyz=nativeValue158.xyz;
vec4 nativeValue159=fma((r7).wwww,(r5).xyzx,(r6).xyzx);r5.xyz=nativeValue159.xyz;
vec4 nativeValue160=fma((r5).wwww,(r7).xyzx,(r5).xyzx);r5.xyz=nativeValue160.xyz;
vec4 nativeValue161=((r2).zxyz)*(-((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy));r6.xyz=nativeValue161.xyz;
vec4 nativeValue162=fma((r2).yzxy,-((C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz),-((r6).xyzx));r6.xyz=nativeValue162.xyz;
vec4 nativeValue163=vec4(dot(((r2).xyzx).xyz,(-((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx)).xyz));r0.y=nativeValue163.y;
vec4 nativeValue164=-((r0).yyyy);r6.w=nativeValue164.w;
vec4 nativeValue165=((r2).xyzx)*((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww);r7.xyz=nativeValue165.xyz;
vec4 nativeValue166=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r7.w=nativeValue166.w;
vec4 nativeValue167=((r6).xyzw)+((r7).xyzw);r6.xyzw=nativeValue167.xyzw;
vec4 nativeValue168=((r6).yzxy)*((C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz);r7.xyz=nativeValue168.xyz;
vec4 nativeValue169=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy,(r6).zxyz,-((r7).xyzx));r7.xyz=nativeValue169.xyz;
vec4 nativeValue170=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r6).xyzx,(r7).xyzx);r6.xyz=nativeValue170.xyz;
vec4 nativeValue171=fma((r6).wwww,(C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx,(r6).xyzx);r6.xyz=nativeValue171.xyz;
vec4 nativeValue172=((r6).xxyz)+((C_cb9[int(floatBitsToInt(r0).z)+0]).xxyz);r0.yzw=nativeValue172.yzw;
vec4 nativeValue173=((r0).yyzw)+(-((C_cb12[7]).xxyz));r0.yzw=nativeValue173.yzw;
vec4 nativeValue174=vec4(dot(((r0).yzwy).xyz,((r0).yzwy).xyz));r0.y=nativeValue174.y;
vec4 nativeValue175=sqrt((r0).yyyy);r4.y=nativeValue175.y;
vec4 nativeValue176=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000005u,0x00000005u,0x00000005u,0x00000005u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).xxxx));r0.x=nativeValue176.x;
vec4 nativeValue177=uintBitsToFloat(uvec4(0x47c35000u,0x47c35000u,0x47c35000u,0x47c35000u));r5.w=nativeValue177.w;
uint nativeUavAddress178=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress178<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress178]=(r5).xyzw;
vec4 nativeValue179=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r5.xyzw=nativeValue179.xyzw;
vec4 nativeValue180=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.w=nativeValue180.w;
uint nativeUavAddress181=(floatBitsToUint((r5).xxxx)).x;
if(nativeUavAddress181<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress181]=(r2).xyzw;
vec4 nativeValue182=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r4.xz=nativeValue182.xz;
uint nativeUavAddress183=(floatBitsToUint((r5).yyyy)).x;
if(nativeUavAddress183<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress183]=(r4).xyzw;
vec4 nativeValue184=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.x=nativeValue184.x;
uint nativeUavAddress185=(floatBitsToUint((r5).zzzz)).x;
if(nativeUavAddress185<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress185]=(r1).xyzw;
vec4 nativeValue186=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r3.w=nativeValue186.w;
uint nativeUavAddress187=(floatBitsToUint((r5).wwww)).x;
if(nativeUavAddress187<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress187]=(r3).xyzw;
}
return;
}

void main(){d2SourceCompute();}
