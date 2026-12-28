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
vec4 nativeValue32=((r2).xyzx)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x00000000u)));r3.xyz=nativeValue32.xyz;
vec4 nativeValue33=fma((r2).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x30af8af8u,0x2ed0aa00u)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x3f17ab00u)));r2.zw=nativeValue33.zw;
vec4 nativeValue34=uintBitsToFloat(uvec4(greaterThanEqual((r2).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x4deeef1cu,0x4f800000u,0x00000000u))))*0xffffffffu);r4.xyz=nativeValue34.xyz;
vec4 nativeValue35=uintBitsToFloat((floatBitsToUint((r4).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r4.xyz=nativeValue35.xyz;
vec4 nativeValue36=((r4).yzyy)+((r4).xyxx);r4.xy=nativeValue36.xy;
vec4 nativeValue37=((r4).xyxx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x00000000u,0x00000000u)));r4.xy=nativeValue37.xy;
vec4 nativeValue38=((r4).xyxx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x00000000u,0x00000000u)));r4.xy=nativeValue38.xy;
vec4 nativeValue39=fract((r4).xyxx);r4.xy=nativeValue39.xy;
vec4 nativeValue40=((r2).zzzw)*((r4).xxxy);r2.zw=nativeValue40.zw;
vec4 nativeValue41=((r2).zzzw)*(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x40000000u,0x40000000u)));r2.zw=nativeValue41.zw;
vec4 nativeValue42=((r2).wwww)+((r2).zzzz);r2.z=nativeValue42.z;
vec4 nativeValue43=((r2).zzzz)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu)));r2.z=nativeValue43.z;
vec4 nativeValue44=sourceMin((r2).zzzz,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r2.z=nativeValue44.z;
vec4 nativeValue45=fma((r2).zzzz,uintBitsToFloat(uvec4(0xc1200000u,0xc1200000u,0xc1200000u,0xc1200000u)),uintBitsToFloat(uvec4(0x41c80000u,0x41c80000u,0x41c80000u,0x41c80000u)));r2.z=nativeValue45.z;
vec4 nativeValue46=fma((r2).xxxx,uintBitsToFloat(uvec4(0x2ec263d8u,0x30622b63u,0x3911c4f8u,0x2f38f9d3u)),uintBitsToFloat(uvec4(0x00000000u,0xc0222b63u,0xc8842a0eu,0x3e8e0c5bu)));r4.xyzw=nativeValue46.xyzw;
vec4 nativeValue47=uintBitsToFloat(uvec4(greaterThanEqual((r2).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x4f4da73bu,0x4f800000u,0x00000000u))))*0xffffffffu);r5.xyz=nativeValue47.xyz;
vec4 nativeValue48=uintBitsToFloat((floatBitsToUint((r5).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r5.xyz=nativeValue48.xyz;
vec4 nativeValue49=((r5).yzyy)+((r5).xyxx);r5.xy=nativeValue49.xy;
vec4 nativeValue50=((r5).xyxx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x00000000u,0x00000000u)));r5.xy=nativeValue50.xy;
vec4 nativeValue51=((r5).xyxx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x00000000u,0x00000000u)));r5.xy=nativeValue51.xy;
vec4 nativeValue52=fract((r5).xyxx);r5.xy=nativeValue52.xy;
vec4 nativeValue53=((r4).xyxx)*((r5).xyxx);r4.xy=nativeValue53.xy;
vec4 nativeValue54=((r4).xyxx)*(uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x00000000u,0x00000000u)));r4.xy=nativeValue54.xy;
vec4 nativeValue55=((r4).yyyy)+((r4).xxxx);r2.w=nativeValue55.w;
vec4 nativeValue56=sourceSat(((r2).wwww)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu))));r2.w=nativeValue56.w;
vec4 nativeValue57=fma((r2).wwww,uintBitsToFloat(uvec4(0xc2200000u,0xc2200000u,0xc2200000u,0xc2200000u)),uintBitsToFloat(uvec4(0x42700000u,0x42700000u,0x42700000u,0x42700000u)));r2.w=nativeValue57.w;
vec4 nativeValue58=((r2).wwww)*(uintBitsToFloat(uvec4(0x3c8ef998u,0x3c8ef998u,0x3c8ef998u,0x3c8ef998u)));r2.w=nativeValue58.w;
vec4 nativeValue59=fma((r2).yyyy,uintBitsToFloat(uvec4(0x2fa51eb8u,0x2fa51eb8u,0x2fa51eb8u,0x2fa51eb8u)),uintBitsToFloat(uvec4(0x3c23d70au,0x3c23d70au,0x3c23d70au,0x3c23d70au)));r2.y=nativeValue59.y;
vec4 nativeValue60=uintBitsToFloat(uvec4(greaterThanEqual((r2).xxxx,uintBitsToFloat(uvec4(0x4ee81b43u,0x4ee81b65u,0x4f800000u,0x00000000u))))*0xffffffffu);r5.xyz=nativeValue60.xyz;
vec4 nativeValue61=uintBitsToFloat((floatBitsToUint((r5).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r5.xyz=nativeValue61.xyz;
vec4 nativeValue62=((r5).yzyy)+((r5).xyxx);r4.xy=nativeValue62.xy;
vec4 nativeValue63=((r4).xyxx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x00000000u,0x00000000u)));r4.xy=nativeValue63.xy;
vec4 nativeValue64=((r4).xyxx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x00000000u,0x00000000u)));r4.xy=nativeValue64.xy;
vec4 nativeValue65=fract((r4).xyxx);r4.xy=nativeValue65.xy;
vec4 nativeValue66=((r4).zwzz)*((r4).xyxx);r4.xy=nativeValue66.xy;
vec4 nativeValue67=((r4).xyxx)+((r4).xyxx);r4.xy=nativeValue67.xy;
vec4 nativeValue68=sourceSat(((r4).yyyy)+((r4).xxxx));r2.x=nativeValue68.x;
vec4 nativeValue69=fma((r2).xxxx,uintBitsToFloat(uvec4(0x3fa00000u,0x3fa00000u,0x3fa00000u,0x3fa00000u)),uintBitsToFloat(uvec4(0x3f400000u,0x3f400000u,0x3f400000u,0x3f400000u)));r1.w=nativeValue69.w;
vec4 nativeValue70=uintBitsToFloat(floatBitsToUint((r0).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.w=nativeValue70.w;
vec4 nativeValue71=vec4(floatBitsToUint((r0).wwww));r0.w=nativeValue71.w;
vec4 nativeValue72=((r0).wwww)*(uintBitsToFloat(uvec4(0x30c90fdbu,0x30c90fdbu,0x30c90fdbu,0x30c90fdbu)));r0.w=nativeValue72.w;
vec4 nativeAngle73=(r0).wwww;
vec4 nativeValue73=sin(nativeAngle73);r2.x=nativeValue73.x;
vec4 nativeValue74=cos(nativeAngle73);r4.x=nativeValue74.x;
vec4 nativeValue75=((r2).yyyy)*((r2).xxxx);r5.y=nativeValue75.y;
vec4 nativeValue76=((r2).yyyy)*((r4).xxxx);r5.z=nativeValue76.z;
vec4 nativeAngle77=(r2).wwww;
vec4 nativeValue77=sin(nativeAngle77);r2.x=nativeValue77.x;
vec4 nativeValue78=cos(nativeAngle77);r4.x=nativeValue78.x;
vec4 nativeValue79=vec4(dot(((r5).yzyy).xy,((r5).yzyy).xy));r0.w=nativeValue79.w;
vec4 nativeValue80=sqrt((r0).wwww);r0.w=nativeValue80.w;
vec4 nativeValue81=sourceMax((r0).wwww,uintBitsToFloat(uvec4(0x38d1b717u,0x38d1b717u,0x38d1b717u,0x38d1b717u)));r0.w=nativeValue81.w;
vec4 nativeValue82=((r5).yyyz)/((r0).wwww);r2.yw=nativeValue82.yw;
vec4 nativeValue83=((r2).xxxx)*((r2).yywy);r4.yz=nativeValue83.yz;
vec4 nativeValue84=((r2).zzzz)*((r4).xyzx);r2.xyz=nativeValue84.xyz;
vec4 nativeValue85=((C_cb9[int(floatBitsToInt(r0).z)+0]).zxyz)*((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy);r4.xyz=nativeValue85.xyz;
vec4 nativeValue86=fma((C_cb9[int(floatBitsToInt(r0).z)+0]).yzxy,(C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz,-((r4).xyzx));r4.xyz=nativeValue86.xyz;
vec4 nativeValue87=vec4(dot(((C_cb9[int(floatBitsToInt(r0).z)+0]).xyzx).xyz,((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx).xyz));r0.w=nativeValue87.w;
vec4 nativeValue88=-((r0).wwww);r4.w=nativeValue88.w;
vec4 nativeValue89=(C_cb9[int(floatBitsToInt(r0).z)+0]).xyzx;r6.xyz=nativeValue89.xyz;
vec4 nativeValue90=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r6.w=nativeValue90.w;
vec4 nativeValue91=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r6).xyzw,(r4).xyzw);r4.xyzw=nativeValue91.xyzw;
vec4 nativeValue92=((r4).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz));r6.xyz=nativeValue92.xyz;
vec4 nativeValue93=fma(-((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy),(r4).zxyz,-((r6).xyzx));r6.xyz=nativeValue93.xyz;
vec4 nativeValue94=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r4).xyzx,(r6).xyzx);r4.xyz=nativeValue94.xyz;
vec4 nativeValue95=fma((r4).wwww,-((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx),(r4).xyzx);r4.xyz=nativeValue95.xyz;
vec4 nativeValue96=((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz));r6.xyz=nativeValue96.xyz;
vec4 nativeValue97=fma(-((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy),(C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz,-((r6).xyzx));r6.xyz=nativeValue97.xyz;
vec4 nativeValue98=vec4(dot((-((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx)).xyz,((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx).xyz));r0.w=nativeValue98.w;
vec4 nativeValue99=-((r0).wwww);r7.w=nativeValue99.w;
vec4 nativeValue100=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx,(r6).xyzx);r7.xyz=nativeValue100.xyz;
vec4 nativeValue101=(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x3f800000u)))*((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzw);r6.xyzw=nativeValue101.xyzw;
vec4 nativeValue102=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r6).xyzw,(r7).xyzw);r6.xyzw=nativeValue102.xyzw;
vec4 nativeValue103=((C_cb9[int(floatBitsToInt(r0).y)+0]).zxyz)*((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy);r7.xyz=nativeValue103.xyz;
vec4 nativeValue104=fma((C_cb9[int(floatBitsToInt(r0).y)+0]).yzxy,(C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz,-((r7).xyzx));r7.xyz=nativeValue104.xyz;
vec4 nativeValue105=vec4(dot(((C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx).xyz,((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx).xyz));r0.w=nativeValue105.w;
vec4 nativeValue106=-((r0).wwww);r7.w=nativeValue106.w;
vec4 nativeValue107=(C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx;r8.xyz=nativeValue107.xyz;
vec4 nativeValue108=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r8.w=nativeValue108.w;
vec4 nativeValue109=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r8).xyzw,(r7).xyzw);r7.xyzw=nativeValue109.xyzw;
vec4 nativeValue110=((r7).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz));r8.xyz=nativeValue110.xyz;
vec4 nativeValue111=fma(-((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy),(r7).zxyz,-((r8).xyzx));r8.xyz=nativeValue111.xyz;
vec4 nativeValue112=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r7).xyzx,(r8).xyzx);r7.xyz=nativeValue112.xyz;
vec4 nativeValue113=fma((r7).wwww,-((C_cb9[int(floatBitsToInt(r0).z)+32]).xxyz),(r7).xxyz);r0.yzw=nativeValue113.yzw;
vec4 nativeValue114=((r0).yyzw)+(-((r4).xxyz));r0.yzw=nativeValue114.yzw;
vec4 nativeValue115=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r5.xw=nativeValue115.xw;
vec4 nativeValue116=((r5).zwyz)*(-((r6).yzxy));r4.xyz=nativeValue116.xyz;
vec4 nativeValue117=fma((r5).yzwy,-((r6).zxyz),-((r4).xyzx));r4.xyz=nativeValue117.xyz;
vec4 nativeValue118=vec4(dot(((r5).yzyy).xy,(-((r6).yzyy)).xy));r2.w=nativeValue118.w;
vec4 nativeValue119=-((r2).wwww);r4.w=nativeValue119.w;
vec4 nativeValue120=fma((r6).wwww,(r5).xyzw,(r4).xyzw);r4.xyzw=nativeValue120.xyzw;
vec4 nativeValue121=((r4).yzxy)*((r6).zxyz);r5.xyz=nativeValue121.xyz;
vec4 nativeValue122=fma((r6).yzxy,(r4).zxyz,-((r5).xyzx));r5.xyz=nativeValue122.xyz;
vec4 nativeValue123=fma((r6).wwww,(r4).xyzx,(r5).xyzx);r4.xyz=nativeValue123.xyz;
vec4 nativeValue124=fma((r4).wwww,(r6).xyzx,(r4).xyzx);r4.xyz=nativeValue124.xyz;
vec4 nativeValue125=((r0).yzwy)+((r4).xyzx);r4.xyz=nativeValue125.xyz;
vec4 nativeValue126=((r2).zzxy)*(-((r6).yyzx));r0.yzw=nativeValue126.yzw;
vec4 nativeValue127=fma((r2).yzxy,-((r6).zxyz),-((r0).yzwy));r5.xyz=nativeValue127.xyz;
vec4 nativeValue128=vec4(dot(((r2).xyzx).xyz,(-((r6).xyzx)).xyz));r0.y=nativeValue128.y;
vec4 nativeValue129=-((r0).yyyy);r5.w=nativeValue129.w;
vec4 nativeValue130=((r2).xyzx)*((r6).wwww);r2.xyz=nativeValue130.xyz;
vec4 nativeValue131=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.w=nativeValue131.w;
vec4 nativeValue132=((r2).xyzw)+((r5).xyzw);r2.xyzw=nativeValue132.xyzw;
vec4 nativeValue133=((r2).yyzx)*((r6).zzxy);r0.yzw=nativeValue133.yzw;
vec4 nativeValue134=fma((r6).yyzx,(r2).zzxy,-((r0).yyzw));r0.yzw=nativeValue134.yzw;
vec4 nativeValue135=fma((r6).wwww,(r2).xxyz,(r0).yyzw);r0.yzw=nativeValue135.yzw;
vec4 nativeValue136=fma((r2).wwww,(r6).xyzx,(r0).yzwy);r2.xyz=nativeValue136.xyz;
vec4 nativeValue137=uintBitsToFloat((floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx))<<(floatBitsToUint(uintBitsToFloat(uvec4(0x00000002u,0x00000002u,0x00000002u,0x00000002u)))&uvec4(31u)));r0.y=nativeValue137.y;
vec4 nativeValue138=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint((r0).xxxx)));r0.x=nativeValue138.x;
vec4 nativeValue139=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.w=nativeValue139.w;
uint nativeUavAddress140=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress140<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress140]=(r2).xyzw;
vec4 nativeValue141=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000001u,0x00000002u,0x00000003u)))));r0.yzw=nativeValue141.yzw;
vec4 nativeValue142=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r4.w=nativeValue142.w;
uint nativeUavAddress143=(floatBitsToUint((r0).yyyy)).x;
if(nativeUavAddress143<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress143]=(r4).xyzw;
vec4 nativeValue144=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.xy=nativeValue144.xy;
uint nativeUavAddress145=(floatBitsToUint((r0).zzzz)).x;
if(nativeUavAddress145<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress145]=(r1).xyzw;
vec4 nativeValue146=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r3.w=nativeValue146.w;
uint nativeUavAddress147=(floatBitsToUint((r0).wwww)).x;
if(nativeUavAddress147<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress147]=(r3).xyzw;
}
return;
}

void main(){d2SourceCompute();}
