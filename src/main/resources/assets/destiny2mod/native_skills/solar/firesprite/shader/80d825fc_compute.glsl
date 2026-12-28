#version 430
layout(local_size_x=64,local_size_y=1,local_size_z=1)in;
uniform vec4 C_cb0[137];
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
vec4 nativeValue30=((r2).yzyy)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x00000000u,0x00000000u)));r3.xy=nativeValue30.xy;
vec4 nativeValue31=fma((r2).yyyy,uintBitsToFloat(uvec4(0x2f52a6c2u,0xb1d6260cu,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0xbe48c6d6u,0x428295f4u,0x00000000u,0x00000000u)));r4.xy=nativeValue31.xy;
vec4 nativeValue32=fma((r2).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x2e800000u,0xb2491ec0u)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x414c176cu)));r4.zw=nativeValue32.zw;
vec4 nativeValue33=((r3).xxxx)*((r3).xxxx);r2.w=nativeValue33.w;
vec4 nativeValue34=fma((r4).xyxx,(r2).wwww,(r4).zwzz);r4.xy=nativeValue34.xy;
vec4 nativeValue35=uintBitsToFloat(uvec4(greaterThanEqual((r2).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x4f2aaab0u,0x4f800000u,0x00000000u))))*0xffffffffu);r5.xyz=nativeValue35.xyz;
vec4 nativeValue36=uintBitsToFloat((floatBitsToUint((r5).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r5.xyz=nativeValue36.xyz;
vec4 nativeValue37=((r5).yyyz)+((r5).xxxy);r2.yw=nativeValue37.yw;
vec4 nativeValue38=((r2).yyyw)+(uintBitsToFloat(uvec4(0x00000000u,0x358637bdu,0x00000000u,0x358637bdu)));r2.yw=nativeValue38.yw;
vec4 nativeValue39=((r2).yyyw)*(uintBitsToFloat(uvec4(0x00000000u,0x3f000000u,0x00000000u,0x3f000000u)));r2.yw=nativeValue39.yw;
vec4 nativeValue40=fract((r2).yyyw);r2.yw=nativeValue40.yw;
vec4 nativeValue41=((r4).xxxy)*((r2).yyyw);r2.yw=nativeValue41.yw;
vec4 nativeValue42=((r2).yyyw)*(uintBitsToFloat(uvec4(0x00000000u,0x40000000u,0x00000000u,0x40000000u)));r2.yw=nativeValue42.yw;
vec4 nativeValue43=((r2).wwww)+((r2).yyyy);r2.y=nativeValue43.y;
vec4 nativeValue44=sourceSat(((r2).yyyy)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu))));r2.y=nativeValue44.y;
vec4 nativeValue45=fma((r2).yyyy,uintBitsToFloat(uvec4(0x3f400000u,0x3f400000u,0x3f400000u,0x3f400000u)),uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r2.y=nativeValue45.y;
vec4 nativeValue46=sourceSat((C_cb0[4]).wwww);r2.w=nativeValue46.w;
vec4 nativeValue47=(-((r2).wwww))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r2.w=nativeValue47.w;
vec4 nativeValue48=fma((r2).wwww,uintBitsToFloat(uvec4(0x3f666666u,0x3f666666u,0x3f666666u,0x3f666666u)),uintBitsToFloat(uvec4(0x3dcccccdu,0x3dcccccdu,0x3dcccccdu,0x3dcccccdu)));r2.w=nativeValue48.w;
vec4 nativeValue49=((r2).wwww)*((r2).yyyy);r2.y=nativeValue49.y;
vec4 nativeValue50=fma((r2).zzzz,uintBitsToFloat(uvec4(0xaf800000u,0xafa4ce92u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x3f800000u,0x3fa4ce92u,0x00000000u,0x00000000u)));r4.xy=nativeValue50.xy;
vec4 nativeValue51=fma((r4).xxxx,uintBitsToFloat(uvec4(0x3f0cccccu,0x3f0cccccu,0x3f0cccccu,0x3f0cccccu)),uintBitsToFloat(uvec4(0x3e19999au,0x3e19999au,0x3e19999au,0x3e19999au)));r2.w=nativeValue51.w;
vec4 nativeValue52=uintBitsToFloat(uvec4(greaterThanEqual((r2).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x4e64b168u,0x4f800000u))))*0xffffffffu);r4.xzw=nativeValue52.xzw;
vec4 nativeValue53=uintBitsToFloat((floatBitsToUint((r4).xxzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x00000000u,0x3f800000u,0x3f800000u)))));r4.xzw=nativeValue53.xzw;
vec4 nativeValue54=((r4).zzwz)+((r4).xxzx);r4.xz=nativeValue54.xz;
vec4 nativeValue55=((r4).xxzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x00000000u,0x358637bdu,0x00000000u)));r4.xz=nativeValue55.xz;
vec4 nativeValue56=((r4).xxzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x00000000u,0x3f000000u,0x00000000u)));r4.xz=nativeValue56.xz;
vec4 nativeValue57=fract((r4).xzxx);r5.xy=nativeValue57.xy;
vec4 nativeValue58=((r4).yyyy)*((r5).yyyy);r5.z=nativeValue58.z;
vec4 nativeValue59=((r5).xzxx)+((r5).xzxx);r4.xy=nativeValue59.xy;
vec4 nativeValue60=((r4).yyyy)+((r4).xxxx);r2.z=nativeValue60.z;
vec4 nativeValue61=sourceMin((r2).zzzz,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r2.z=nativeValue61.z;
vec4 nativeValue62=fma((r2).zzzz,uintBitsToFloat(uvec4(0x3eccccccu,0x3eccccccu,0x3eccccccu,0x3eccccccu)),uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r1.w=nativeValue62.w;
vec4 nativeValue63=((r0).wwww)+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.w=nativeValue63.w;
vec4 nativeValue64=((r0).wwww)/((C_cb0[89]).xxxx);r0.w=nativeValue64.w;
vec4 nativeValue65=(-((r0).wwww))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r2.z=nativeValue65.z;
vec4 nativeValue66=((r2).zzzz)*((C_cb0[22]).xxxx);r2.z=nativeValue66.z;
vec4 nativeValue67=((r2).zzzz)/((r1).wwww);r4.w=nativeValue67.w;
vec4 nativeValue68=uintBitsToFloat(floatBitsToUint((r2).xxxx)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r2.x=nativeValue68.x;
vec4 nativeValue69=vec4(floatBitsToUint((r2).xxxx));r2.z=nativeValue69.z;
vec4 nativeValue70=fma((r2).zzzz,uintBitsToFloat(uvec4(0x30000000u,0x30000000u,0x30000000u,0x30000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r5.x=nativeValue70.x;
vec4 nativeValue71=uintBitsToFloat(floatBitsToUint((r2).xxxx)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r2.x=nativeValue71.x;
vec4 nativeValue72=vec4(floatBitsToUint((r2).xxxx));r2.z=nativeValue72.z;
vec4 nativeValue73=fma((r2).zzzz,uintBitsToFloat(uvec4(0x30000000u,0x30000000u,0x30000000u,0x30000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r5.y=nativeValue73.y;
vec4 nativeValue74=uintBitsToFloat(floatBitsToUint((r2).xxxx)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r2.x=nativeValue74.x;
vec4 nativeValue75=vec4(floatBitsToUint((r2).xxxx));r2.x=nativeValue75.x;
vec4 nativeValue76=fma((r2).xxxx,uintBitsToFloat(uvec4(0x30000000u,0x30000000u,0x30000000u,0x30000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r5.z=nativeValue76.z;
vec4 nativeValue77=vec4(dot(((r5).xyzx).xyz,((r5).xyzx).xyz));r2.x=nativeValue77.x;
vec4 nativeValue78=inversesqrt((r2).xxxx);r2.x=nativeValue78.x;
vec4 nativeValue79=((r2).xxxx)*((r5).xyzx);r5.xyz=nativeValue79.xyz;
vec4 nativeValue80=((r2).wwww)*((r5).xxyz);r2.xzw=nativeValue80.xzw;
vec4 nativeValue81=((r2).xxzw)*(uintBitsToFloat(uvec4(0x3ecccccdu,0x00000000u,0x3ecccccdu,0x3f800000u)));r2.xzw=nativeValue81.xzw;
vec4 nativeValue82=vec4(dot(((r2).xzwx).xyz,((r2).xzwx).xyz));r5.x=nativeValue82.x;
vec4 nativeValue83=inversesqrt((r5).xxxx);r5.x=nativeValue83.x;
vec4 nativeValue84=((r2).xzwx)*((r5).xxxx);r5.xyz=nativeValue84.xyz;
vec4 nativeValue85=((r2).yyyy)*((r5).xyzx);r5.xyz=nativeValue85.xyz;
vec4 nativeValue86=uintBitsToFloat(uvec4(lessThan((C_cb0[134]).xxxx,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u))))*0xffffffffu);r2.y=nativeValue86.y;
vec4 nativeValue87=(-((C_cb0[136]).xyzx))+((C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx);r6.xyz=nativeValue87.xyz;
vec4 nativeValue88=fma((r0).wwww,(r6).xyzx,(C_cb0[136]).xyzx);r6.xyz=nativeValue88.xyz;
vec4 nativeValue89=(-((C_cb0[135]).xyzw))+((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzw);r7.xyzw=nativeValue89.xyzw;
vec4 nativeValue90=fma((r0).wwww,(r7).xyzw,(C_cb0[135]).xyzw);r7.xyzw=nativeValue90.xyzw;
vec4 nativeValue91=vec4(dot(((r7).xyzw).xyzw,((r7).xyzw).xyzw));r0.w=nativeValue91.w;
vec4 nativeValue92=inversesqrt((r0).wwww);r0.w=nativeValue92.w;
vec4 nativeValue93=((r0).wwww)*((r7).xyzw);r7.xyzw=nativeValue93.xyzw;
vec4 nativeValue94=mix((r7).xyzw,(C_cb9[int(floatBitsToInt(r0).y)+32]).xyzw,notEqual(floatBitsToUint((r2).yyyy),uvec4(0u)));r7.xyzw=nativeValue94.xyzw;
vec4 nativeValue95=mix((r6).xyzx,(C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx,notEqual(floatBitsToUint((r2).yyyy),uvec4(0u)));r6.xyz=nativeValue95.xyz;
vec4 nativeValue96=((C_cb9[int(floatBitsToInt(r0).z)+0]).zxyz)*((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy);r8.xyz=nativeValue96.xyz;
vec4 nativeValue97=fma((C_cb9[int(floatBitsToInt(r0).z)+0]).yzxy,(C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz,-((r8).xyzx));r8.xyz=nativeValue97.xyz;
vec4 nativeValue98=vec4(dot(((C_cb9[int(floatBitsToInt(r0).z)+0]).xyzx).xyz,((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx).xyz));r0.y=nativeValue98.y;
vec4 nativeValue99=-((r0).yyyy);r8.w=nativeValue99.w;
vec4 nativeValue100=(C_cb9[int(floatBitsToInt(r0).z)+0]).xyzx;r9.xyz=nativeValue100.xyz;
vec4 nativeValue101=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r9.w=nativeValue101.w;
vec4 nativeValue102=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r9).xyzw,(r8).xyzw);r8.xyzw=nativeValue102.xyzw;
vec4 nativeValue103=((r8).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz));r9.xyz=nativeValue103.xyz;
vec4 nativeValue104=fma(-((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy),(r8).zxyz,-((r9).xyzx));r9.xyz=nativeValue104.xyz;
vec4 nativeValue105=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r8).xyzx,(r9).xyzx);r8.xyz=nativeValue105.xyz;
vec4 nativeValue106=fma((r8).wwww,-((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx),(r8).xyzx);r8.xyz=nativeValue106.xyz;
vec4 nativeValue107=((r7).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz));r9.xyz=nativeValue107.xyz;
vec4 nativeValue108=fma(-((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy),(r7).zxyz,-((r9).xyzx));r9.xyz=nativeValue108.xyz;
vec4 nativeValue109=vec4(dot((-((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx)).xyz,((r7).xyzx).xyz));r0.y=nativeValue109.y;
vec4 nativeValue110=-((r0).yyyy);r10.w=nativeValue110.w;
vec4 nativeValue111=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r7).xyzx,(r9).xyzx);r10.xyz=nativeValue111.xyz;
vec4 nativeValue112=(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x3f800000u)))*((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzw);r9.xyzw=nativeValue112.xyzw;
vec4 nativeValue113=fma((r7).wwww,(r9).xyzw,(r10).xyzw);r7.xyzw=nativeValue113.xyzw;
vec4 nativeValue114=((r6).zxyz)*((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy);r9.xyz=nativeValue114.xyz;
vec4 nativeValue115=fma((r6).yzxy,(C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz,-((r9).xyzx));r9.xyz=nativeValue115.xyz;
vec4 nativeValue116=vec4(dot(((r6).xyzx).xyz,((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx).xyz));r0.y=nativeValue116.y;
vec4 nativeValue117=-((r0).yyyy);r9.w=nativeValue117.w;
vec4 nativeValue118=((r6).xyzx)*((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww);r6.xyz=nativeValue118.xyz;
vec4 nativeValue119=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r6.w=nativeValue119.w;
vec4 nativeValue120=((r6).xyzw)+((r9).xyzw);r6.xyzw=nativeValue120.xyzw;
vec4 nativeValue121=((r6).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz));r9.xyz=nativeValue121.xyz;
vec4 nativeValue122=fma(-((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy),(r6).zxyz,-((r9).xyzx));r9.xyz=nativeValue122.xyz;
vec4 nativeValue123=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r6).xyzx,(r9).xyzx);r6.xyz=nativeValue123.xyz;
vec4 nativeValue124=fma((r6).wwww,-((C_cb9[int(floatBitsToInt(r0).z)+32]).xxyz),(r6).xxyz);r0.yzw=nativeValue124.yzw;
vec4 nativeValue125=((r0).yyzw)+(-((r8).xxyz));r0.yzw=nativeValue125.yzw;
vec4 nativeValue126=((r2).wxzw)*(-((r7).yzxy));r6.xyz=nativeValue126.xyz;
vec4 nativeValue127=fma((r2).zwxz,-((r7).zxyz),-((r6).xyzx));r6.xyz=nativeValue127.xyz;
vec4 nativeValue128=vec4(dot(((r2).xzwx).xyz,(-((r7).xyzx)).xyz));r2.y=nativeValue128.y;
vec4 nativeValue129=-((r2).yyyy);r6.w=nativeValue129.w;
vec4 nativeValue130=((r2).xzwx)*((r7).wwww);r2.xyz=nativeValue130.xyz;
vec4 nativeValue131=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.w=nativeValue131.w;
vec4 nativeValue132=((r2).xyzw)+((r6).xyzw);r2.xyzw=nativeValue132.xyzw;
vec4 nativeValue133=((r2).yzxy)*((r7).zxyz);r6.xyz=nativeValue133.xyz;
vec4 nativeValue134=fma((r7).yzxy,(r2).zxyz,-((r6).xyzx));r6.xyz=nativeValue134.xyz;
vec4 nativeValue135=fma((r7).wwww,(r2).xyzx,(r6).xyzx);r2.xyz=nativeValue135.xyz;
vec4 nativeValue136=fma((r2).wwww,(r7).xyzx,(r2).xyzx);r2.xyz=nativeValue136.xyz;
vec4 nativeValue137=((r0).yzwy)+((r2).xyzx);r4.xyz=nativeValue137.xyz;
vec4 nativeValue138=((r5).zzxy)*(-((r7).yyzx));r0.yzw=nativeValue138.yzw;
vec4 nativeValue139=fma((r5).yzxy,-((r7).zxyz),-((r0).yzwy));r2.xyz=nativeValue139.xyz;
vec4 nativeValue140=vec4(dot(((r5).xyzx).xyz,(-((r7).xyzx)).xyz));r0.y=nativeValue140.y;
vec4 nativeValue141=-((r0).yyyy);r2.w=nativeValue141.w;
vec4 nativeValue142=((r5).xyzx)*((r7).wwww);r5.xyz=nativeValue142.xyz;
vec4 nativeValue143=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r5.w=nativeValue143.w;
vec4 nativeValue144=((r2).xyzw)+((r5).xyzw);r2.xyzw=nativeValue144.xyzw;
vec4 nativeValue145=((r2).yyzx)*((r7).zzxy);r0.yzw=nativeValue145.yzw;
vec4 nativeValue146=fma((r7).yyzx,(r2).zzxy,-((r0).yyzw));r0.yzw=nativeValue146.yzw;
vec4 nativeValue147=fma((r7).wwww,(r2).xxyz,(r0).yyzw);r0.yzw=nativeValue147.yzw;
vec4 nativeValue148=fma((r2).wwww,(r7).xxyz,(r0).yyzw);r0.yzw=nativeValue148.yzw;
vec4 nativeValue149=fma((C_cb0[132]).xyzx,(C_cb0[5]).yyyy,(r0).yzwy);r2.xyz=nativeValue149.xyz;
vec4 nativeValue150=uintBitsToFloat((floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx))<<(floatBitsToUint(uintBitsToFloat(uvec4(0x00000002u,0x00000002u,0x00000002u,0x00000002u)))&uvec4(31u)));r0.y=nativeValue150.y;
vec4 nativeValue151=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint((r0).xxxx)));r0.x=nativeValue151.x;
vec4 nativeValue152=uintBitsToFloat(uvec4(0x47c35000u,0x47c35000u,0x47c35000u,0x47c35000u));r2.w=nativeValue152.w;
uint nativeUavAddress153=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress153<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress153]=(r2).xyzw;
vec4 nativeValue154=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000001u,0x00000002u,0x00000003u)))));r0.yzw=nativeValue154.yzw;
uint nativeUavAddress155=(floatBitsToUint((r0).yyyy)).x;
if(nativeUavAddress155<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress155]=(r4).xyzw;
vec4 nativeValue156=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.xy=nativeValue156.xy;
uint nativeUavAddress157=(floatBitsToUint((r0).zzzz)).x;
if(nativeUavAddress157<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress157]=(r1).xyzw;
vec4 nativeValue158=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r3.zw=nativeValue158.zw;
uint nativeUavAddress159=(floatBitsToUint((r0).wwww)).x;
if(nativeUavAddress159<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress159]=(r3).xyzw;
}
return;
}

void main(){d2SourceCompute();}
