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
vec4 nativeValue35=fma((r2).xxxx,uintBitsToFloat(uvec4(0x30af8af8u,0x2ed0aa00u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0x3f17ab00u,0x00000000u,0x00000000u)));r4.xy=nativeValue35.xy;
vec4 nativeValue36=uintBitsToFloat(uvec4(greaterThanEqual((r2).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x4deeef1cu,0x4f800000u,0x00000000u))))*0xffffffffu);r5.xyz=nativeValue36.xyz;
vec4 nativeValue37=uintBitsToFloat((floatBitsToUint((r5).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r5.xyz=nativeValue37.xyz;
vec4 nativeValue38=((r5).yyyz)+((r5).xxxy);r4.zw=nativeValue38.zw;
vec4 nativeValue39=((r4).zzzw)+(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x358637bdu,0x358637bdu)));r4.zw=nativeValue39.zw;
vec4 nativeValue40=((r4).zzzw)*(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f000000u,0x3f000000u)));r4.zw=nativeValue40.zw;
vec4 nativeValue41=fract((r4).zzzw);r4.zw=nativeValue41.zw;
vec4 nativeValue42=((r4).xyxx)*((r4).zwzz);r4.xy=nativeValue42.xy;
vec4 nativeValue43=((r4).xyxx)*(uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x00000000u,0x00000000u)));r4.xy=nativeValue43.xy;
vec4 nativeValue44=((r4).yyyy)+((r4).xxxx);r2.w=nativeValue44.w;
vec4 nativeValue45=((r2).wwww)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu)));r2.w=nativeValue45.w;
vec4 nativeValue46=sourceMin((r2).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r2.w=nativeValue46.w;
vec4 nativeValue47=fma((r2).wwww,uintBitsToFloat(uvec4(0xc0e00000u,0xc0e00000u,0xc0e00000u,0xc0e00000u)),uintBitsToFloat(uvec4(0x41400000u,0x41400000u,0x41400000u,0x41400000u)));r2.w=nativeValue47.w;
vec4 nativeValue48=fma((r2).xxxx,uintBitsToFloat(uvec4(0x2ec263d8u,0x30622b63u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0xc0222b63u,0x00000000u,0x00000000u)));r4.xy=nativeValue48.xy;
vec4 nativeValue49=uintBitsToFloat(uvec4(greaterThanEqual((r2).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x4f4da73bu,0x4f800000u,0x00000000u))))*0xffffffffu);r5.xyz=nativeValue49.xyz;
vec4 nativeValue50=uintBitsToFloat((floatBitsToUint((r5).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r5.xyz=nativeValue50.xyz;
vec4 nativeValue51=((r5).yyyz)+((r5).xxxy);r4.zw=nativeValue51.zw;
vec4 nativeValue52=((r4).zzzw)+(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x358637bdu,0x358637bdu)));r4.zw=nativeValue52.zw;
vec4 nativeValue53=((r4).zzzw)*(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f000000u,0x3f000000u)));r4.zw=nativeValue53.zw;
vec4 nativeValue54=fract((r4).zzzw);r4.zw=nativeValue54.zw;
vec4 nativeValue55=((r4).xyxx)*((r4).zwzz);r4.xy=nativeValue55.xy;
vec4 nativeValue56=((r4).xyxx)*(uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x00000000u,0x00000000u)));r4.xy=nativeValue56.xy;
vec4 nativeValue57=((r4).yyyy)+((r4).xxxx);r2.x=nativeValue57.x;
vec4 nativeValue58=sourceSat(((r2).xxxx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu))));r2.x=nativeValue58.x;
vec4 nativeValue59=fma((r2).xxxx,uintBitsToFloat(uvec4(0xc21c0000u,0xc21c0000u,0xc21c0000u,0xc21c0000u)),uintBitsToFloat(uvec4(0x42200000u,0x42200000u,0x42200000u,0x42200000u)));r2.x=nativeValue59.x;
vec4 nativeValue60=((r2).xxxx)*(uintBitsToFloat(uvec4(0x3c8ef998u,0x3c8ef998u,0x3c8ef998u,0x3c8ef998u)));r2.x=nativeValue60.x;
vec4 nativeValue61=fma((r2).yyyy,uintBitsToFloat(uvec4(0x2fa51eb8u,0x2fa51eb8u,0x2fa51eb8u,0x2fa51eb8u)),uintBitsToFloat(uvec4(0x3c23d70au,0x3c23d70au,0x3c23d70au,0x3c23d70au)));r2.y=nativeValue61.y;
vec4 nativeValue62=fma((r2).zzzz,uintBitsToFloat(uvec4(0x2f25a5a9u,0x38f0f0f1u,0x2ec18fa3u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0xc85a73fbu,0x3f1f382eu,0x00000000u)));r4.xyz=nativeValue62.xyz;
vec4 nativeValue63=uintBitsToFloat(uvec4(greaterThanEqual((r2).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x4ee81b43u,0x4ee81b65u,0x4f800000u))))*0xffffffffu);r5.xyzw=nativeValue63.xyzw;
vec4 nativeValue64=uintBitsToFloat((floatBitsToUint((r5).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r5.xyzw=nativeValue64.xyzw;
vec4 nativeValue65=((r5).yzwy)+((r5).xyzx);r5.xyz=nativeValue65.xyz;
vec4 nativeValue66=((r5).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r5.xyz=nativeValue66.xyz;
vec4 nativeValue67=((r5).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r5.xyz=nativeValue67.xyz;
vec4 nativeValue68=fract((r5).xyzx);r5.xyz=nativeValue68.xyz;
vec4 nativeValue69=((r4).xyzx)*((r5).xyzx);r4.xyz=nativeValue69.xyz;
vec4 nativeValue70=((r4).xyxx)+((r4).xyxx);r4.xy=nativeValue70.xy;
vec4 nativeValue71=((r4).yyyy)+((r4).xxxx);r2.z=nativeValue71.z;
vec4 nativeValue72=sourceSat(fma((r4).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r2).zzzz));r2.z=nativeValue72.z;
vec4 nativeValue73=fma((r2).zzzz,uintBitsToFloat(uvec4(0x3eccccccu,0x3eccccccu,0x3eccccccu,0x3eccccccu)),uintBitsToFloat(uvec4(0x3f19999au,0x3f19999au,0x3f19999au,0x3f19999au)));r1.w=nativeValue73.w;
vec4 nativeValue74=uintBitsToFloat(floatBitsToUint((r0).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.w=nativeValue74.w;
vec4 nativeValue75=vec4(floatBitsToUint((r0).wwww));r0.w=nativeValue75.w;
vec4 nativeValue76=((r0).wwww)*(uintBitsToFloat(uvec4(0x30c90fdbu,0x30c90fdbu,0x30c90fdbu,0x30c90fdbu)));r0.w=nativeValue76.w;
vec4 nativeAngle77=(r0).wwww;
vec4 nativeValue77=sin(nativeAngle77);r4.x=nativeValue77.x;
vec4 nativeValue78=cos(nativeAngle77);r5.x=nativeValue78.x;
vec4 nativeValue79=((r2).yyyy)*((r4).xxxx);r4.y=nativeValue79.y;
vec4 nativeValue80=((r2).yyyy)*((r5).xxxx);r4.z=nativeValue80.z;
vec4 nativeAngle81=(r2).xxxx;
vec4 nativeValue81=sin(nativeAngle81);r2.x=nativeValue81.x;
vec4 nativeValue82=cos(nativeAngle81);r5.x=nativeValue82.x;
vec4 nativeValue83=vec4(dot(((r4).yzyy).xy,((r4).yzyy).xy));r0.w=nativeValue83.w;
vec4 nativeValue84=sqrt((r0).wwww);r0.w=nativeValue84.w;
vec4 nativeValue85=sourceMax((r0).wwww,uintBitsToFloat(uvec4(0x38d1b717u,0x38d1b717u,0x38d1b717u,0x38d1b717u)));r0.w=nativeValue85.w;
vec4 nativeValue86=((r4).yyzy)/((r0).wwww);r2.yz=nativeValue86.yz;
vec4 nativeValue87=((r2).xxxx)*((r2).yyzy);r5.yz=nativeValue87.yz;
vec4 nativeValue88=((r2).wwww)*((r5).xyzx);r2.xyz=nativeValue88.xyz;
vec4 nativeValue89=((C_cb9[int(floatBitsToInt(r0).z)+0]).zxyz)*((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy);r5.xyz=nativeValue89.xyz;
vec4 nativeValue90=fma((C_cb9[int(floatBitsToInt(r0).z)+0]).yzxy,(C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz,-((r5).xyzx));r5.xyz=nativeValue90.xyz;
vec4 nativeValue91=vec4(dot(((C_cb9[int(floatBitsToInt(r0).z)+0]).xyzx).xyz,((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx).xyz));r0.w=nativeValue91.w;
vec4 nativeValue92=-((r0).wwww);r5.w=nativeValue92.w;
vec4 nativeValue93=(C_cb9[int(floatBitsToInt(r0).z)+0]).xyzx;r6.xyz=nativeValue93.xyz;
vec4 nativeValue94=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r6.w=nativeValue94.w;
vec4 nativeValue95=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r6).xyzw,(r5).xyzw);r5.xyzw=nativeValue95.xyzw;
vec4 nativeValue96=((r5).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz));r6.xyz=nativeValue96.xyz;
vec4 nativeValue97=fma(-((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy),(r5).zxyz,-((r6).xyzx));r6.xyz=nativeValue97.xyz;
vec4 nativeValue98=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r5).xyzx,(r6).xyzx);r5.xyz=nativeValue98.xyz;
vec4 nativeValue99=fma((r5).wwww,-((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx),(r5).xyzx);r5.xyz=nativeValue99.xyz;
vec4 nativeValue100=((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz));r6.xyz=nativeValue100.xyz;
vec4 nativeValue101=fma(-((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy),(C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz,-((r6).xyzx));r6.xyz=nativeValue101.xyz;
vec4 nativeValue102=vec4(dot((-((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx)).xyz,((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx).xyz));r0.w=nativeValue102.w;
vec4 nativeValue103=-((r0).wwww);r7.w=nativeValue103.w;
vec4 nativeValue104=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx,(r6).xyzx);r7.xyz=nativeValue104.xyz;
vec4 nativeValue105=(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x3f800000u)))*((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzw);r6.xyzw=nativeValue105.xyzw;
vec4 nativeValue106=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r6).xyzw,(r7).xyzw);r6.xyzw=nativeValue106.xyzw;
vec4 nativeValue107=((C_cb9[int(floatBitsToInt(r0).y)+0]).zxyz)*((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy);r7.xyz=nativeValue107.xyz;
vec4 nativeValue108=fma((C_cb9[int(floatBitsToInt(r0).y)+0]).yzxy,(C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz,-((r7).xyzx));r7.xyz=nativeValue108.xyz;
vec4 nativeValue109=vec4(dot(((C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx).xyz,((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx).xyz));r0.w=nativeValue109.w;
vec4 nativeValue110=-((r0).wwww);r7.w=nativeValue110.w;
vec4 nativeValue111=(C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx;r8.xyz=nativeValue111.xyz;
vec4 nativeValue112=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r8.w=nativeValue112.w;
vec4 nativeValue113=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r8).xyzw,(r7).xyzw);r7.xyzw=nativeValue113.xyzw;
vec4 nativeValue114=((r7).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz));r8.xyz=nativeValue114.xyz;
vec4 nativeValue115=fma(-((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy),(r7).zxyz,-((r8).xyzx));r8.xyz=nativeValue115.xyz;
vec4 nativeValue116=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r7).xyzx,(r8).xyzx);r7.xyz=nativeValue116.xyz;
vec4 nativeValue117=fma((r7).wwww,-((C_cb9[int(floatBitsToInt(r0).z)+32]).xxyz),(r7).xxyz);r0.yzw=nativeValue117.yzw;
vec4 nativeValue118=((r0).yyzw)+(-((r5).xxyz));r0.yzw=nativeValue118.yzw;
vec4 nativeValue119=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r4.xw=nativeValue119.xw;
vec4 nativeValue120=((r4).zwyz)*(-((r6).yzxy));r5.xyz=nativeValue120.xyz;
vec4 nativeValue121=fma((r4).yzwy,-((r6).zxyz),-((r5).xyzx));r5.xyz=nativeValue121.xyz;
vec4 nativeValue122=vec4(dot(((r4).yzyy).xy,(-((r6).yzyy)).xy));r2.w=nativeValue122.w;
vec4 nativeValue123=-((r2).wwww);r5.w=nativeValue123.w;
vec4 nativeValue124=fma((r6).wwww,(r4).xyzw,(r5).xyzw);r4.xyzw=nativeValue124.xyzw;
vec4 nativeValue125=((r4).yzxy)*((r6).zxyz);r5.xyz=nativeValue125.xyz;
vec4 nativeValue126=fma((r6).yzxy,(r4).zxyz,-((r5).xyzx));r5.xyz=nativeValue126.xyz;
vec4 nativeValue127=fma((r6).wwww,(r4).xyzx,(r5).xyzx);r4.xyz=nativeValue127.xyz;
vec4 nativeValue128=fma((r4).wwww,(r6).xyzx,(r4).xyzx);r4.xyz=nativeValue128.xyz;
vec4 nativeValue129=((r0).yzwy)+((r4).xyzx);r4.xyz=nativeValue129.xyz;
vec4 nativeValue130=((r2).zzxy)*(-((r6).yyzx));r0.yzw=nativeValue130.yzw;
vec4 nativeValue131=fma((r2).yzxy,-((r6).zxyz),-((r0).yzwy));r5.xyz=nativeValue131.xyz;
vec4 nativeValue132=vec4(dot(((r2).xyzx).xyz,(-((r6).xyzx)).xyz));r0.y=nativeValue132.y;
vec4 nativeValue133=-((r0).yyyy);r5.w=nativeValue133.w;
vec4 nativeValue134=((r2).xyzx)*((r6).wwww);r2.xyz=nativeValue134.xyz;
vec4 nativeValue135=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.w=nativeValue135.w;
vec4 nativeValue136=((r2).xyzw)+((r5).xyzw);r2.xyzw=nativeValue136.xyzw;
vec4 nativeValue137=((r2).yyzx)*((r6).zzxy);r0.yzw=nativeValue137.yzw;
vec4 nativeValue138=fma((r6).yyzx,(r2).zzxy,-((r0).yyzw));r0.yzw=nativeValue138.yzw;
vec4 nativeValue139=fma((r6).wwww,(r2).xxyz,(r0).yyzw);r0.yzw=nativeValue139.yzw;
vec4 nativeValue140=fma((r2).wwww,(r6).xyzx,(r0).yzwy);r2.xyz=nativeValue140.xyz;
vec4 nativeValue141=uintBitsToFloat((floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx))<<(floatBitsToUint(uintBitsToFloat(uvec4(0x00000002u,0x00000002u,0x00000002u,0x00000002u)))&uvec4(31u)));r0.y=nativeValue141.y;
vec4 nativeValue142=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint((r0).xxxx)));r0.x=nativeValue142.x;
vec4 nativeValue143=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.w=nativeValue143.w;
uint nativeUavAddress144=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress144<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress144]=(r2).xyzw;
vec4 nativeValue145=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000001u,0x00000002u,0x00000003u)))));r0.yzw=nativeValue145.yzw;
vec4 nativeValue146=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r4.w=nativeValue146.w;
uint nativeUavAddress147=(floatBitsToUint((r0).yyyy)).x;
if(nativeUavAddress147<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress147]=(r4).xyzw;
vec4 nativeValue148=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.xy=nativeValue148.xy;
uint nativeUavAddress149=(floatBitsToUint((r0).zzzz)).x;
if(nativeUavAddress149<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress149]=(r1).xyzw;
uint nativeUavAddress150=(floatBitsToUint((r0).wwww)).x;
if(nativeUavAddress150<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress150]=(r3).xyzw;
}
return;
}

void main(){d2SourceCompute();}
