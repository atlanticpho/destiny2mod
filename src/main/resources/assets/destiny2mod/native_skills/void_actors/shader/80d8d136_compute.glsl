#version 430
layout(local_size_x=64,local_size_y=1,local_size_z=1)in;
uniform vec4 C_cb0[92];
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
vec4 nativeValue28=uintBitsToFloat(floatBitsToUint((r0).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.w=nativeValue28.w;
vec4 nativeValue29=vec4(floatBitsToUint((r0).wwww));r2.y=nativeValue29.y;
vec4 nativeValue30=uintBitsToFloat(floatBitsToUint((r0).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.w=nativeValue30.w;
vec4 nativeValue31=vec4(floatBitsToUint((r0).wwww));r2.z=nativeValue31.z;
vec4 nativeValue32=((r2).xxxy)*(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x2f800000u,0x2f800000u)));r3.zw=nativeValue32.zw;
vec4 nativeValue33=fma((r2).xxxx,uintBitsToFloat(uvec4(0xaf0f35a0u,0xb1f047aau,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0xbe059afau,0x4297482fu,0x00000000u,0x00000000u)));r4.xy=nativeValue33.xy;
vec4 nativeValue34=fma((r2).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x2f8b2168u,0xb274b540u)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x4184916au)));r4.zw=nativeValue34.zw;
vec4 nativeValue35=((r3).zzzz)*((r3).zzzz);r2.w=nativeValue35.w;
vec4 nativeValue36=fma((r4).xyxx,(r2).wwww,(r4).zwzz);r4.xy=nativeValue36.xy;
vec4 nativeValue37=uintBitsToFloat(uvec4(greaterThanEqual((r2).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x4f2eeee9u,0x4f800000u,0x00000000u))))*0xffffffffu);r5.xyz=nativeValue37.xyz;
vec4 nativeValue38=uintBitsToFloat((floatBitsToUint((r5).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r5.xyz=nativeValue38.xyz;
vec4 nativeValue39=((r5).yyyz)+((r5).xxxy);r2.xw=nativeValue39.xw;
vec4 nativeValue40=((r2).xxxw)+(uintBitsToFloat(uvec4(0x358637bdu,0x00000000u,0x00000000u,0x358637bdu)));r2.xw=nativeValue40.xw;
vec4 nativeValue41=((r2).xxxw)*(uintBitsToFloat(uvec4(0x3f000000u,0x00000000u,0x00000000u,0x3f000000u)));r2.xw=nativeValue41.xw;
vec4 nativeValue42=fract((r2).xxxw);r2.xw=nativeValue42.xw;
vec4 nativeValue43=((r4).xxxy)*((r2).xxxw);r2.xw=nativeValue43.xw;
vec4 nativeValue44=((r2).xxxw)*(uintBitsToFloat(uvec4(0x40000000u,0x00000000u,0x00000000u,0x40000000u)));r2.xw=nativeValue44.xw;
vec4 nativeValue45=((r2).wwww)+((r2).xxxx);r2.x=nativeValue45.x;
vec4 nativeValue46=sourceSat(((r2).xxxx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu))));r2.x=nativeValue46.x;
vec4 nativeValue47=((r2).xxxx)+(uintBitsToFloat(uvec4(0x80000000u,0x00000000u,0x00000000u,0xbf000000u)));r2.xw=nativeValue47.xw;
vec4 nativeValue48=sourceSat(((r2).xxxw)+((r2).xxxw));r2.xw=nativeValue48.xw;
vec4 nativeValue49=((r2).xxxw)*(uintBitsToFloat(uvec4(0x40e00000u,0x00000000u,0x00000000u,0x41700000u)));r2.xw=nativeValue49.xw;
vec4 nativeValue50=vec4(dot((uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x00000000u))).xy,((r2).xwxx).xy));r2.x=nativeValue50.x;
vec4 nativeValue51=((r2).xxxx)+(uintBitsToFloat(uvec4(0x40400000u,0x40400000u,0x40400000u,0x40400000u)));r2.x=nativeValue51.x;
vec4 nativeValue52=fma((r2).yyyy,uintBitsToFloat(uvec4(0x2f238e3bu,0x30395554u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0xbff2aaa8u,0x00000000u,0x00000000u)));r4.xy=nativeValue52.xy;
vec4 nativeValue53=uintBitsToFloat(uvec4(greaterThanEqual((r2).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x4f570a3du,0x4f800000u,0x00000000u))))*0xffffffffu);r5.xyz=nativeValue53.xyz;
vec4 nativeValue54=uintBitsToFloat((floatBitsToUint((r5).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r5.xyz=nativeValue54.xyz;
vec4 nativeValue55=((r5).yyyz)+((r5).xxxy);r2.yw=nativeValue55.yw;
vec4 nativeValue56=((r2).yyyw)+(uintBitsToFloat(uvec4(0x00000000u,0x358637bdu,0x00000000u,0x358637bdu)));r2.yw=nativeValue56.yw;
vec4 nativeValue57=((r2).yyyw)*(uintBitsToFloat(uvec4(0x00000000u,0x3f000000u,0x00000000u,0x3f000000u)));r2.yw=nativeValue57.yw;
vec4 nativeValue58=fract((r2).yyyw);r2.yw=nativeValue58.yw;
vec4 nativeValue59=((r4).xxxy)*((r2).yyyw);r2.yw=nativeValue59.yw;
vec4 nativeValue60=((r2).yyyw)*(uintBitsToFloat(uvec4(0x00000000u,0x40000000u,0x00000000u,0x40000000u)));r2.yw=nativeValue60.yw;
vec4 nativeValue61=((r2).wwww)+((r2).yyyy);r2.y=nativeValue61.y;
vec4 nativeValue62=sourceSat(((r2).yyyy)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu))));r2.y=nativeValue62.y;
vec4 nativeValue63=fma((r2).yyyy,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)),uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r2.y=nativeValue63.y;
vec4 nativeValue64=((r2).zzzz)*(uintBitsToFloat(uvec4(0x2f800000u,0x00000000u,0x2e12491bu,0x00000000u)));r4.xz=nativeValue64.xz;
vec4 nativeValue65=fma((r2).zzzz,uintBitsToFloat(uvec4(0x2e40d4dcu,0x2e40d4dcu,0x2e40d4dcu,0x2e40d4dcu)),uintBitsToFloat(uvec4(0x3f2b3882u,0x3f2b3882u,0x3f2b3882u,0x3f2b3882u)));r2.z=nativeValue65.z;
vec4 nativeValue66=((r4).xxxx)*((r4).xxxx);r2.w=nativeValue66.w;
vec4 nativeValue67=fma((r2).zzzz,(r2).wwww,(r4).zzzz);r2.z=nativeValue67.z;
vec4 nativeValue68=fma((r2).zzzz,uintBitsToFloat(uvec4(0x3f400000u,0x3f400000u,0x3f400000u,0x3f400000u)),uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)));r2.z=nativeValue68.z;
vec4 nativeValue69=sourceSat((C_cb0[6]).xxxx);r2.w=nativeValue69.w;
vec4 nativeValue70=fma((r2).wwww,uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)),uintBitsToFloat(uvec4(0x3f59999au,0x3f59999au,0x3f59999au,0x3f59999au)));r2.w=nativeValue70.w;
vec4 nativeValue71=((r2).wwww)*((r2).zzzz);r3.y=nativeValue71.y;
vec4 nativeValue72=uintBitsToFloat(floatBitsToUint((r0).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.w=nativeValue72.w;
vec4 nativeValue73=vec4(floatBitsToUint((r0).wwww));r2.z=nativeValue73.z;
vec4 nativeValue74=fma((r2).zzzz,uintBitsToFloat(uvec4(0x30000000u,0x30000000u,0x30000000u,0x30000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r5.x=nativeValue74.x;
vec4 nativeValue75=uintBitsToFloat(floatBitsToUint((r0).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.w=nativeValue75.w;
vec4 nativeValue76=vec4(floatBitsToUint((r0).wwww));r2.z=nativeValue76.z;
vec4 nativeValue77=fma((r2).zzzz,uintBitsToFloat(uvec4(0x30000000u,0x30000000u,0x30000000u,0x30000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r5.y=nativeValue77.y;
vec4 nativeValue78=uintBitsToFloat(floatBitsToUint((r0).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.w=nativeValue78.w;
vec4 nativeValue79=vec4(floatBitsToUint((r0).wwww));r0.w=nativeValue79.w;
vec4 nativeValue80=fma((r0).wwww,uintBitsToFloat(uvec4(0x30000000u,0x30000000u,0x30000000u,0x30000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r5.z=nativeValue80.z;
vec4 nativeValue81=vec4(dot(((r5).xyzx).xyz,((r5).xyzx).xyz));r0.w=nativeValue81.w;
vec4 nativeValue82=inversesqrt((r0).wwww);r0.w=nativeValue82.w;
vec4 nativeValue83=((r0).wwww)*((r5).xyzx);r5.xyz=nativeValue83.xyz;
vec4 nativeValue84=((r2).yyyy)*((r5).xxyz);r2.yzw=nativeValue84.yzw;
vec4 nativeValue85=vec4(dot(((r2).yzwy).xyz,((r2).yzwy).xyz));r0.w=nativeValue85.w;
vec4 nativeValue86=inversesqrt((r0).wwww);r0.w=nativeValue86.w;
vec4 nativeValue87=((r0).wwww)*((r2).yzwy);r5.xyz=nativeValue87.xyz;
vec4 nativeValue88=((r2).xxxx)*((r5).xyzx);r5.xyz=nativeValue88.xyz;
vec4 nativeValue89=((C_cb9[int(floatBitsToInt(r0).z)+0]).zxyz)*((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy);r6.xyz=nativeValue89.xyz;
vec4 nativeValue90=fma((C_cb9[int(floatBitsToInt(r0).z)+0]).yzxy,(C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz,-((r6).xyzx));r6.xyz=nativeValue90.xyz;
vec4 nativeValue91=vec4(dot(((C_cb9[int(floatBitsToInt(r0).z)+0]).xyzx).xyz,((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx).xyz));r0.w=nativeValue91.w;
vec4 nativeValue92=-((r0).wwww);r6.w=nativeValue92.w;
vec4 nativeValue93=(C_cb9[int(floatBitsToInt(r0).z)+0]).xyzx;r7.xyz=nativeValue93.xyz;
vec4 nativeValue94=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r7.w=nativeValue94.w;
vec4 nativeValue95=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r7).xyzw,(r6).xyzw);r6.xyzw=nativeValue95.xyzw;
vec4 nativeValue96=((r6).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz));r7.xyz=nativeValue96.xyz;
vec4 nativeValue97=fma(-((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy),(r6).zxyz,-((r7).xyzx));r7.xyz=nativeValue97.xyz;
vec4 nativeValue98=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r6).xyzx,(r7).xyzx);r6.xyz=nativeValue98.xyz;
vec4 nativeValue99=fma((r6).wwww,-((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx),(r6).xyzx);r6.xyz=nativeValue99.xyz;
vec4 nativeValue100=((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz));r7.xyz=nativeValue100.xyz;
vec4 nativeValue101=fma(-((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy),(C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz,-((r7).xyzx));r7.xyz=nativeValue101.xyz;
vec4 nativeValue102=vec4(dot((-((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx)).xyz,((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx).xyz));r0.w=nativeValue102.w;
vec4 nativeValue103=-((r0).wwww);r8.w=nativeValue103.w;
vec4 nativeValue104=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx,(r7).xyzx);r8.xyz=nativeValue104.xyz;
vec4 nativeValue105=(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x3f800000u)))*((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzw);r7.xyzw=nativeValue105.xyzw;
vec4 nativeValue106=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r7).xyzw,(r8).xyzw);r7.xyzw=nativeValue106.xyzw;
vec4 nativeValue107=((C_cb9[int(floatBitsToInt(r0).y)+0]).zxyz)*((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy);r8.xyz=nativeValue107.xyz;
vec4 nativeValue108=fma((C_cb9[int(floatBitsToInt(r0).y)+0]).yzxy,(C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz,-((r8).xyzx));r8.xyz=nativeValue108.xyz;
vec4 nativeValue109=vec4(dot(((C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx).xyz,((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx).xyz));r0.w=nativeValue109.w;
vec4 nativeValue110=-((r0).wwww);r8.w=nativeValue110.w;
vec4 nativeValue111=(C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx;r9.xyz=nativeValue111.xyz;
vec4 nativeValue112=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r9.w=nativeValue112.w;
vec4 nativeValue113=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r9).xyzw,(r8).xyzw);r8.xyzw=nativeValue113.xyzw;
vec4 nativeValue114=((r8).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz));r9.xyz=nativeValue114.xyz;
vec4 nativeValue115=fma(-((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy),(r8).zxyz,-((r9).xyzx));r9.xyz=nativeValue115.xyz;
vec4 nativeValue116=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r8).xyzx,(r9).xyzx);r8.xyz=nativeValue116.xyz;
vec4 nativeValue117=fma((r8).wwww,-((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx),(r8).xyzx);r8.xyz=nativeValue117.xyz;
vec4 nativeValue118=(-((r6).xyzx))+((r8).xyzx);r6.xyz=nativeValue118.xyz;
vec4 nativeValue119=((r2).wyzw)*(-((r7).yzxy));r8.xyz=nativeValue119.xyz;
vec4 nativeValue120=fma((r2).zwyz,-((r7).zxyz),-((r8).xyzx));r8.xyz=nativeValue120.xyz;
vec4 nativeValue121=vec4(dot(((r2).yzwy).xyz,(-((r7).xyzx)).xyz));r0.y=nativeValue121.y;
vec4 nativeValue122=-((r0).yyyy);r8.w=nativeValue122.w;
vec4 nativeValue123=((r2).yzwy)*((r7).wwww);r2.xyz=nativeValue123.xyz;
vec4 nativeValue124=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.w=nativeValue124.w;
vec4 nativeValue125=((r2).xyzw)+((r8).xyzw);r2.xyzw=nativeValue125.xyzw;
vec4 nativeValue126=((r2).yzxy)*((r7).zxyz);r8.xyz=nativeValue126.xyz;
vec4 nativeValue127=fma((r7).yzxy,(r2).zxyz,-((r8).xyzx));r8.xyz=nativeValue127.xyz;
vec4 nativeValue128=fma((r7).wwww,(r2).xyzx,(r8).xyzx);r2.xyz=nativeValue128.xyz;
vec4 nativeValue129=fma((r2).wwww,(r7).xyzx,(r2).xyzx);r2.xyz=nativeValue129.xyz;
vec4 nativeValue130=((r6).xyzx)+((r2).xyzx);r2.xyz=nativeValue130.xyz;
vec4 nativeValue131=((r5).zxyz)*(-((r7).yzxy));r6.xyz=nativeValue131.xyz;
vec4 nativeValue132=fma((r5).yzxy,-((r7).zxyz),-((r6).xyzx));r6.xyz=nativeValue132.xyz;
vec4 nativeValue133=vec4(dot(((r5).xyzx).xyz,(-((r7).xyzx)).xyz));r0.y=nativeValue133.y;
vec4 nativeValue134=-((r0).yyyy);r6.w=nativeValue134.w;
vec4 nativeValue135=((r5).xyzx)*((r7).wwww);r5.xyz=nativeValue135.xyz;
vec4 nativeValue136=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r5.w=nativeValue136.w;
vec4 nativeValue137=((r5).xyzw)+((r6).xyzw);r5.xyzw=nativeValue137.xyzw;
vec4 nativeValue138=((r5).yzxy)*((r7).zxyz);r6.xyz=nativeValue138.xyz;
vec4 nativeValue139=fma((r7).yzxy,(r5).zxyz,-((r6).xyzx));r6.xyz=nativeValue139.xyz;
vec4 nativeValue140=fma((r7).wwww,(r5).xyzx,(r6).xyzx);r5.xyz=nativeValue140.xyz;
vec4 nativeValue141=fma((r5).wwww,(r7).xyzx,(r5).xyzx);r5.xyz=nativeValue141.xyz;
vec4 nativeValue142=((r2).zxyz)*(-((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy));r6.xyz=nativeValue142.xyz;
vec4 nativeValue143=fma((r2).yzxy,-((C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz),-((r6).xyzx));r6.xyz=nativeValue143.xyz;
vec4 nativeValue144=vec4(dot(((r2).xyzx).xyz,(-((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx)).xyz));r0.y=nativeValue144.y;
vec4 nativeValue145=-((r0).yyyy);r6.w=nativeValue145.w;
vec4 nativeValue146=((r2).xyzx)*((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww);r7.xyz=nativeValue146.xyz;
vec4 nativeValue147=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r7.w=nativeValue147.w;
vec4 nativeValue148=((r6).xyzw)+((r7).xyzw);r6.xyzw=nativeValue148.xyzw;
vec4 nativeValue149=((r6).yzxy)*((C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz);r7.xyz=nativeValue149.xyz;
vec4 nativeValue150=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy,(r6).zxyz,-((r7).xyzx));r7.xyz=nativeValue150.xyz;
vec4 nativeValue151=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r6).xyzx,(r7).xyzx);r6.xyz=nativeValue151.xyz;
vec4 nativeValue152=fma((r6).wwww,(C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx,(r6).xyzx);r6.xyz=nativeValue152.xyz;
vec4 nativeValue153=((r6).xxyz)+((C_cb9[int(floatBitsToInt(r0).z)+0]).xxyz);r0.yzw=nativeValue153.yzw;
vec4 nativeValue154=((r0).yyzw)+(-((C_cb12[7]).xxyz));r0.yzw=nativeValue154.yzw;
vec4 nativeValue155=vec4(dot(((r0).yzwy).xyz,((r0).yzwy).xyz));r0.y=nativeValue155.y;
vec4 nativeValue156=sqrt((r0).yyyy);r2.w=nativeValue156.w;
vec4 nativeValue157=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000005u,0x00000005u,0x00000005u,0x00000005u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).xxxx));r0.x=nativeValue157.x;
vec4 nativeValue158=uintBitsToFloat(uvec4(0x47c35000u,0x47c35000u,0x47c35000u,0x47c35000u));r5.w=nativeValue158.w;
uint nativeUavAddress159=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress159<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress159]=(r5).xyzw;
vec4 nativeValue160=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r5.xyzw=nativeValue160.xyzw;
uint nativeUavAddress161=(floatBitsToUint((r5).xxxx)).x;
if(nativeUavAddress161<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress161]=(r2).xyzw;
vec4 nativeValue162=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.xyz=nativeValue162.xyz;
uint nativeUavAddress163=(floatBitsToUint((r5).yyyy)).x;
if(nativeUavAddress163<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress163]=(r1).xyzw;
vec4 nativeValue164=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r3.x=nativeValue164.x;
uint nativeUavAddress165=(floatBitsToUint((r5).zzzz)).x;
if(nativeUavAddress165<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress165]=(r3).xyzw;
vec4 nativeValue166=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r4.w=nativeValue166.w;
uint nativeUavAddress167=(floatBitsToUint((r5).wwww)).x;
if(nativeUavAddress167<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress167]=(r4).xwww;
}
return;
}

void main(){d2SourceCompute();}
