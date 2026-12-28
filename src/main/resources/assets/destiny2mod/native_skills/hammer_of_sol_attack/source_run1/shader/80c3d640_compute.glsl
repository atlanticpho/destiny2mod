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
vec4 r0,r1,r2,r3,r4,r5,r6,r7,r8;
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
vec4 nativeValue33=uintBitsToFloat(floatBitsToUint((r0).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.w=nativeValue33.w;
vec4 nativeValue34=vec4(floatBitsToUint((r0).wwww));r3.z=nativeValue34.z;
vec4 nativeValue35=((r3).xxyz)*(uintBitsToFloat(uvec4(0x00000000u,0x2f800000u,0x2f800000u,0x2f800000u)));r2.yzw=nativeValue35.yzw;
vec4 nativeValue36=uintBitsToFloat(floatBitsToUint((r0).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.w=nativeValue36.w;
vec4 nativeValue37=vec4(floatBitsToUint((r0).wwww));r3.z=nativeValue37.z;
vec4 nativeValue38=((r3).zzzz)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r4.x=nativeValue38.x;
vec4 nativeValue39=uintBitsToFloat(floatBitsToUint((r0).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.w=nativeValue39.w;
vec4 nativeValue40=vec4(floatBitsToUint((r0).wwww));r3.z=nativeValue40.z;
vec4 nativeValue41=((r3).zzzz)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r4.y=nativeValue41.y;
vec4 nativeValue42=fma((r3).xxxx,uintBitsToFloat(uvec4(0x30000000u,0x00000000u,0xb0000000u,0x00000000u)),uintBitsToFloat(uvec4(0xc0400000u,0x00000000u,0x40400000u,0x00000000u)));r3.xz=nativeValue42.xz;
vec4 nativeValue43=((r2).yyyy)*((r2).yyyy);r3.w=nativeValue43.w;
vec4 nativeValue44=((r3).wwww)*((r3).zzzz);r3.z=nativeValue44.z;
vec4 nativeValue45=fma((r3).xxxx,(r3).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r3.x=nativeValue45.x;
vec4 nativeValue46=sourceMax((r3).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r3.x=nativeValue46.x;
vec4 nativeValue47=fma((r3).xxxx,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)),uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r3.x=nativeValue47.x;
vec4 nativeValue48=((r3).xxxx)*(uintBitsToFloat(uvec4(0x41200000u,0x41200000u,0x41200000u,0x41200000u)));r3.x=nativeValue48.x;
vec4 nativeValue49=sourceSat((C_cb0[3]).wwww);r3.w=nativeValue49.w;
vec4 nativeValue50=fma((r3).wwww,uintBitsToFloat(uvec4(0x41d98395u,0x3f4b1ae3u,0x00000000u,0x3ea78e5cu)),uintBitsToFloat(uvec4(0xc17d53c5u,0xbfad45f1u,0x3f800000u,0x3e6ea748u)));r5.xyzw=nativeValue50.xyzw;
vec4 nativeValue51=((r3).wwww)*((r3).wwww);r6.x=nativeValue51.x;
vec4 nativeValue52=fma((r5).xyxx,(r6).xxxx,(r5).zwzz);r5.xy=nativeValue52.xy;
vec4 nativeValue53=uintBitsToFloat(uvec4(greaterThanEqual((r3).wwww,uintBitsToFloat(uvec4(0x00000000u,0x3ec0da7fu,0x3f800000u,0x00000000u))))*0xffffffffu);r6.xyz=nativeValue53.xyz;
vec4 nativeValue54=uintBitsToFloat((floatBitsToUint((r6).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r6.xyz=nativeValue54.xyz;
vec4 nativeValue55=((r6).yyyz)+((r6).xxxy);r5.zw=nativeValue55.zw;
vec4 nativeValue56=((r5).zzzw)+(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x358637bdu,0x358637bdu)));r5.zw=nativeValue56.zw;
vec4 nativeValue57=((r5).zzzw)*(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f000000u,0x3f000000u)));r5.zw=nativeValue57.zw;
vec4 nativeValue58=fract((r5).zzzw);r5.zw=nativeValue58.zw;
vec4 nativeValue59=((r5).xyxx)*((r5).zwzz);r5.xy=nativeValue59.xy;
vec4 nativeValue60=((r5).xyxx)+((r5).xyxx);r5.xy=nativeValue60.xy;
vec4 nativeValue61=sourceSat(((r5).yyyy)+((r5).xxxx));r3.w=nativeValue61.w;
vec4 nativeValue62=fma((r3).wwww,uintBitsToFloat(uvec4(0x3f666666u,0x3f666666u,0x3f666666u,0x3f666666u)),uintBitsToFloat(uvec4(0x3dcccccdu,0x3dcccccdu,0x3dcccccdu,0x3dcccccdu)));r3.w=nativeValue62.w;
vec4 nativeValue63=((r3).wwww)*((r3).xxxx);r3.x=nativeValue63.x;
vec4 nativeValue64=sourceMin((r3).zzzz,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r3.z=nativeValue64.z;
vec4 nativeValue65=fma((r3).zzzz,uintBitsToFloat(uvec4(0x42960000u,0x42960000u,0x42960000u,0x42960000u)),uintBitsToFloat(uvec4(0x40a00000u,0x40a00000u,0x40a00000u,0x40a00000u)));r3.z=nativeValue65.z;
vec4 nativeValue66=fma((r3).yyyy,uintBitsToFloat(uvec4(0x2f0ca8d2u,0x30b1c71fu,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0xc091c71fu,0x00000000u,0x00000000u)));r5.xy=nativeValue66.xy;
vec4 nativeValue67=uintBitsToFloat(uvec4(greaterThanEqual((r3).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x4f68f5c3u,0x4f800000u,0x00000000u))))*0xffffffffu);r6.xyz=nativeValue67.xyz;
vec4 nativeValue68=uintBitsToFloat((floatBitsToUint((r6).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r6.xyz=nativeValue68.xyz;
vec4 nativeValue69=((r6).yyyz)+((r6).xxxy);r3.yw=nativeValue69.yw;
vec4 nativeValue70=((r3).yyyw)+(uintBitsToFloat(uvec4(0x00000000u,0x358637bdu,0x00000000u,0x358637bdu)));r3.yw=nativeValue70.yw;
vec4 nativeValue71=((r3).yyzw)*(uintBitsToFloat(uvec4(0x00000000u,0x3f000000u,0x3c8ef998u,0x3f000000u)));r3.yzw=nativeValue71.yzw;
vec4 nativeValue72=fract((r3).yyyw);r3.yw=nativeValue72.yw;
vec4 nativeValue73=((r5).xxxy)*((r3).yyyw);r3.yw=nativeValue73.yw;
vec4 nativeValue74=((r3).yyyw)*(uintBitsToFloat(uvec4(0x00000000u,0x40000000u,0x00000000u,0x40000000u)));r3.yw=nativeValue74.yw;
vec4 nativeValue75=((r3).wwww)+((r3).yyyy);r3.y=nativeValue75.y;
vec4 nativeValue76=sourceSat(((r3).yyyy)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu))));r3.y=nativeValue76.y;
vec4 nativeValue77=fma((r3).yyyy,uintBitsToFloat(uvec4(0x40800000u,0x40800000u,0x40800000u,0x40800000u)),uintBitsToFloat(uvec4(0x40800000u,0x40800000u,0x40800000u,0x40800000u)));r1.w=nativeValue77.w;
vec4 nativeValue78=uintBitsToFloat(floatBitsToUint((r0).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.w=nativeValue78.w;
vec4 nativeValue79=vec4(floatBitsToUint((r0).wwww));r3.y=nativeValue79.y;
vec4 nativeValue80=((r3).yyyy)*(uintBitsToFloat(uvec4(0x30c90fdbu,0x30c90fdbu,0x30c90fdbu,0x30c90fdbu)));r3.y=nativeValue80.y;
vec4 nativeValue81=uintBitsToFloat(floatBitsToUint((r0).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.w=nativeValue81.w;
vec4 nativeValue82=vec4(floatBitsToUint((r0).wwww));r0.w=nativeValue82.w;
vec4 nativeValue83=((r3).zzzz)*((r0).wwww);r0.w=nativeValue83.w;
vec4 nativeValue84=((r0).wwww)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r0.w=nativeValue84.w;
vec4 nativeAngle85=(r0).wwww;
vec4 nativeValue85=sin(nativeAngle85);r5.x=nativeValue85.x;
vec4 nativeValue86=cos(nativeAngle85);r6.x=nativeValue86.x;
vec4 nativeAngle87=(r3).yyyy;
vec4 nativeValue87=sin(nativeAngle87);r7.x=nativeValue87.x;
vec4 nativeValue88=cos(nativeAngle87);r8.x=nativeValue88.x;
vec4 nativeValue89=((r5).xxxx)*((r7).xxxx);r6.y=nativeValue89.y;
vec4 nativeValue90=((r5).xxxx)*((r8).xxxx);r6.z=nativeValue90.z;
vec4 nativeValue91=((r3).xxxx)*((r6).xyzx);r3.xyz=nativeValue91.xyz;
vec4 nativeValue92=((C_cb9[int(floatBitsToInt(r0).z)+0]).zxyz)*((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy);r5.xyz=nativeValue92.xyz;
vec4 nativeValue93=fma((C_cb9[int(floatBitsToInt(r0).z)+0]).yzxy,(C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz,-((r5).xyzx));r5.xyz=nativeValue93.xyz;
vec4 nativeValue94=vec4(dot(((C_cb9[int(floatBitsToInt(r0).z)+0]).xyzx).xyz,((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx).xyz));r0.w=nativeValue94.w;
vec4 nativeValue95=-((r0).wwww);r5.w=nativeValue95.w;
vec4 nativeValue96=(C_cb9[int(floatBitsToInt(r0).z)+0]).xyzx;r6.xyz=nativeValue96.xyz;
vec4 nativeValue97=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r6.w=nativeValue97.w;
vec4 nativeValue98=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r6).xyzw,(r5).xyzw);r5.xyzw=nativeValue98.xyzw;
vec4 nativeValue99=((r5).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz));r6.xyz=nativeValue99.xyz;
vec4 nativeValue100=fma(-((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy),(r5).zxyz,-((r6).xyzx));r6.xyz=nativeValue100.xyz;
vec4 nativeValue101=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r5).xyzx,(r6).xyzx);r5.xyz=nativeValue101.xyz;
vec4 nativeValue102=fma((r5).wwww,-((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx),(r5).xyzx);r5.xyz=nativeValue102.xyz;
vec4 nativeValue103=((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz));r6.xyz=nativeValue103.xyz;
vec4 nativeValue104=fma(-((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy),(C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz,-((r6).xyzx));r6.xyz=nativeValue104.xyz;
vec4 nativeValue105=vec4(dot((-((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx)).xyz,((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx).xyz));r0.w=nativeValue105.w;
vec4 nativeValue106=-((r0).wwww);r7.w=nativeValue106.w;
vec4 nativeValue107=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx,(r6).xyzx);r7.xyz=nativeValue107.xyz;
vec4 nativeValue108=(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x3f800000u)))*((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzw);r6.xyzw=nativeValue108.xyzw;
vec4 nativeValue109=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r6).xyzw,(r7).xyzw);r6.xyzw=nativeValue109.xyzw;
vec4 nativeValue110=((C_cb9[int(floatBitsToInt(r0).y)+0]).zxyz)*((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy);r7.xyz=nativeValue110.xyz;
vec4 nativeValue111=fma((C_cb9[int(floatBitsToInt(r0).y)+0]).yzxy,(C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz,-((r7).xyzx));r7.xyz=nativeValue111.xyz;
vec4 nativeValue112=vec4(dot(((C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx).xyz,((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx).xyz));r0.w=nativeValue112.w;
vec4 nativeValue113=-((r0).wwww);r7.w=nativeValue113.w;
vec4 nativeValue114=(C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx;r8.xyz=nativeValue114.xyz;
vec4 nativeValue115=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r8.w=nativeValue115.w;
vec4 nativeValue116=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r8).xyzw,(r7).xyzw);r7.xyzw=nativeValue116.xyzw;
vec4 nativeValue117=((r7).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz));r8.xyz=nativeValue117.xyz;
vec4 nativeValue118=fma(-((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy),(r7).zxyz,-((r8).xyzx));r8.xyz=nativeValue118.xyz;
vec4 nativeValue119=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r7).xyzx,(r8).xyzx);r7.xyz=nativeValue119.xyz;
vec4 nativeValue120=fma((r7).wwww,-((C_cb9[int(floatBitsToInt(r0).z)+32]).xxyz),(r7).xxyz);r0.yzw=nativeValue120.yzw;
vec4 nativeValue121=((r0).yzwy)+(-((r5).xyzx));r5.xyz=nativeValue121.xyz;
vec4 nativeValue122=((r3).zzxy)*(-((r6).yyzx));r0.yzw=nativeValue122.yzw;
vec4 nativeValue123=fma((r3).yzxy,-((r6).zxyz),-((r0).yzwy));r7.xyz=nativeValue123.xyz;
vec4 nativeValue124=vec4(dot(((r3).xyzx).xyz,(-((r6).xyzx)).xyz));r0.y=nativeValue124.y;
vec4 nativeValue125=-((r0).yyyy);r7.w=nativeValue125.w;
vec4 nativeValue126=((r3).xyzx)*((r6).wwww);r3.xyz=nativeValue126.xyz;
vec4 nativeValue127=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r3.w=nativeValue127.w;
vec4 nativeValue128=((r3).xyzw)+((r7).xyzw);r3.xyzw=nativeValue128.xyzw;
vec4 nativeValue129=((r3).yyzx)*((r6).zzxy);r0.yzw=nativeValue129.yzw;
vec4 nativeValue130=fma((r6).yyzx,(r3).zzxy,-((r0).yyzw));r0.yzw=nativeValue130.yzw;
vec4 nativeValue131=fma((r6).wwww,(r3).xxyz,(r0).yyzw);r0.yzw=nativeValue131.yzw;
vec4 nativeValue132=fma((r3).wwww,(r6).xyzx,(r0).yzwy);r3.xyz=nativeValue132.xyz;
vec4 nativeValue133=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000005u,0x00000005u,0x00000005u,0x00000005u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).xxxx));r0.x=nativeValue133.x;
vec4 nativeValue134=uintBitsToFloat(uvec4(0x47c35000u,0x47c35000u,0x47c35000u,0x47c35000u));r3.w=nativeValue134.w;
uint nativeUavAddress135=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress135<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress135]=(r3).xyzw;
vec4 nativeValue136=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r3.xyzw=nativeValue136.xyzw;
vec4 nativeValue137=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r5.w=nativeValue137.w;
uint nativeUavAddress138=(floatBitsToUint((r3).xxxx)).x;
if(nativeUavAddress138<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress138]=(r5).xyzw;
vec4 nativeValue139=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.xy=nativeValue139.xy;
uint nativeUavAddress140=(floatBitsToUint((r3).yyyy)).x;
if(nativeUavAddress140<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress140]=(r1).xyzw;
uint nativeUavAddress141=(floatBitsToUint((r3).zzzz)).x;
if(nativeUavAddress141<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress141]=(r2).xyzw;
vec4 nativeValue142=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r4.zw=nativeValue142.zw;
uint nativeUavAddress143=(floatBitsToUint((r3).wwww)).x;
if(nativeUavAddress143<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress143]=(r4).xyzw;
}
return;
}

void main(){d2SourceCompute();}
