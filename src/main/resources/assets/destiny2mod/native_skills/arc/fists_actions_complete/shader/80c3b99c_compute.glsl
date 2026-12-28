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
vec4 nativeValue4=(uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)))+((C_cb10[1]).xxxx);r0.y=nativeValue4.y;
vec4 nativeValue5=uintBitsToFloat(uvec4(lessThan((C_cb0[23]).xxxx,(C_cb0[24]).xxxx))*0xffffffffu);r0.z=nativeValue5.z;
vec4 nativeValue6=uintBitsToFloat((floatBitsToUint((r0).zzzz))&(floatBitsToUint((C_cb0[23]).xxxx)));r0.z=nativeValue6.z;
vec4 nativeValue7=intBitsToFloat(sourceFtoi((r0).yyzy));r0.yz=nativeValue7.yz;
vec4 nativeValue8=uintBitsToFloat((floatBitsToUint((r0).zzzz))+(floatBitsToUint((r0).yyyy)));r0.y=nativeValue8.y;
vec4 nativeValue9=vec4(floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx));r0.z=nativeValue9.z;
vec4 nativeValue10=((r0).zzzz)+((C_cb0[19]).xxxx);r1.x=nativeValue10.x;
vec4 nativeValue11=((r1).xxxx)+((C_cb0[21]).xxxx);r0.z=nativeValue11.z;
vec4 nativeValue12=uintBitsToFloat(sourceFtou((r0).zzzz));r0.z=nativeValue12.z;
vec4 nativeValue13=uintBitsToFloat((floatBitsToUint((r0).zzzz))^(floatBitsToUint(uintBitsToFloat(uvec4(0x0000003du,0x0000003du,0x0000003du,0x0000003du)))));r0.w=nativeValue13.w;
vec4 nativeValue14=uintBitsToFloat((floatBitsToUint((r0).zzzz))>>(floatBitsToUint(uintBitsToFloat(uvec4(0x00000010u,0x00000010u,0x00000010u,0x00000010u)))&uvec4(31u)));r0.z=nativeValue14.z;
vec4 nativeValue15=uintBitsToFloat((floatBitsToUint((r0).zzzz))^(floatBitsToUint((r0).wwww)));r0.z=nativeValue15.z;
vec4 nativeValue16=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x00000009u,0x00000009u,0x00000009u,0x00000009u))));r0.z=nativeValue16.z;
vec4 nativeValue17=uintBitsToFloat((floatBitsToUint((r0).zzzz))>>(floatBitsToUint(uintBitsToFloat(uvec4(0x00000004u,0x00000004u,0x00000004u,0x00000004u)))&uvec4(31u)));r0.w=nativeValue17.w;
vec4 nativeValue18=uintBitsToFloat((floatBitsToUint((r0).wwww))^(floatBitsToUint((r0).zzzz)));r0.z=nativeValue18.z;
vec4 nativeValue19=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x27d4eb2du,0x27d4eb2du,0x27d4eb2du,0x27d4eb2du))));r0.z=nativeValue19.z;
vec4 nativeValue20=uintBitsToFloat((floatBitsToUint((r0).zzzz))>>(floatBitsToUint(uintBitsToFloat(uvec4(0x0000000fu,0x0000000fu,0x0000000fu,0x0000000fu)))&uvec4(31u)));r0.w=nativeValue20.w;
vec4 nativeValue21=uintBitsToFloat((floatBitsToUint((r0).wwww))^(floatBitsToUint((r0).zzzz)));r0.z=nativeValue21.z;
vec4 nativeValue22=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue22.z;
vec4 nativeValue23=vec4(floatBitsToUint((r0).zzzz));r0.w=nativeValue23.w;
vec4 nativeValue24=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue24.z;
vec4 nativeValue25=vec4(floatBitsToUint((r0).zzzz));r2.x=nativeValue25.x;
vec4 nativeValue26=((r2).xxxx)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r2.x=nativeValue26.x;
vec4 nativeValue27=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue27.z;
vec4 nativeValue28=vec4(floatBitsToUint((r0).zzzz));r3.x=nativeValue28.x;
vec4 nativeValue29=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue29.z;
vec4 nativeValue30=vec4(floatBitsToUint((r0).zzzz));r3.y=nativeValue30.y;
vec4 nativeValue31=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue31.z;
vec4 nativeValue32=vec4(floatBitsToUint((r0).zzzz));r3.z=nativeValue32.z;
vec4 nativeValue33=((r0).wwww)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r1.w=nativeValue33.w;
vec4 nativeValue34=fma((r0).wwww,uintBitsToFloat(uvec4(0x2ffca1adu,0x2f0c7ce9u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0x3ee7062du,0x00000000u,0x00000000u)));r4.xy=nativeValue34.xy;
vec4 nativeValue35=uintBitsToFloat(uvec4(greaterThanEqual((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x4ea2222du,0x4f800000u,0x00000000u))))*0xffffffffu);r5.xyz=nativeValue35.xyz;
vec4 nativeValue36=uintBitsToFloat((floatBitsToUint((r5).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r5.xyz=nativeValue36.xyz;
vec4 nativeValue37=((r5).yyyz)+((r5).xxxy);r4.zw=nativeValue37.zw;
vec4 nativeValue38=((r4).zzzw)+(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x358637bdu,0x358637bdu)));r4.zw=nativeValue38.zw;
vec4 nativeValue39=((r4).zzzw)*(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f000000u,0x3f000000u)));r4.zw=nativeValue39.zw;
vec4 nativeValue40=fract((r4).zzzw);r4.zw=nativeValue40.zw;
vec4 nativeValue41=((r4).xyxx)*((r4).zwzz);r4.xy=nativeValue41.xy;
vec4 nativeValue42=((r4).xyxx)*(uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x00000000u,0x00000000u)));r4.xy=nativeValue42.xy;
vec4 nativeValue43=((r4).yyyy)+((r4).xxxx);r0.w=nativeValue43.w;
vec4 nativeValue44=((r0).wwww)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu)));r0.w=nativeValue44.w;
vec4 nativeValue45=sourceMin((r0).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.w=nativeValue45.w;
vec4 nativeValue46=fma((r0).wwww,uintBitsToFloat(uvec4(0x41200000u,0x41200000u,0x41200000u,0x41200000u)),uintBitsToFloat(uvec4(0x40a00000u,0x40a00000u,0x40a00000u,0x40a00000u)));r0.w=nativeValue46.w;
vec4 nativeValue47=((r3).xxyz)*(uintBitsToFloat(uvec4(0x00000000u,0x2f800000u,0x2f800000u,0x2f800000u)));r2.yzw=nativeValue47.yzw;
vec4 nativeValue48=fma((r3).yyyy,uintBitsToFloat(uvec4(0x3007c57au,0x2e75c28fu,0x2ffed61bu,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0x3ee0c49cu,0xbf7dac36u,0x00000000u)));r4.xyz=nativeValue48.xyz;
vec4 nativeValue49=uintBitsToFloat(uvec4(greaterThanEqual((r3).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x4e6eeed9u,0x4f511117u,0x4f800000u))))*0xffffffffu);r5.xyzw=nativeValue49.xyzw;
vec4 nativeValue50=uintBitsToFloat((floatBitsToUint((r5).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r5.xyzw=nativeValue50.xyzw;
vec4 nativeValue51=((r5).yzwy)+((r5).xyzx);r5.xyz=nativeValue51.xyz;
vec4 nativeValue52=((r5).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r5.xyz=nativeValue52.xyz;
vec4 nativeValue53=((r5).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r5.xyz=nativeValue53.xyz;
vec4 nativeValue54=fract((r5).xyzx);r5.xyz=nativeValue54.xyz;
vec4 nativeValue55=((r4).xyzx)*((r5).xyzx);r4.xyz=nativeValue55.xyz;
vec4 nativeValue56=((r4).xxxy)+((r4).xxxy);r3.yw=nativeValue56.yw;
vec4 nativeValue57=((r3).wwww)+((r3).yyyy);r3.y=nativeValue57.y;
vec4 nativeValue58=sourceSat(fma((r4).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r3).yyyy));r3.y=nativeValue58.y;
vec4 nativeValue59=((r3).yyyy)+(uintBitsToFloat(uvec4(0x00000000u,0x80000000u,0x00000000u,0xbf000000u)));r3.yw=nativeValue59.yw;
vec4 nativeValue60=sourceSat(((r3).yyyw)+((r3).yyyw));r3.yw=nativeValue60.yw;
vec4 nativeValue61=((r3).yyyw)*(uintBitsToFloat(uvec4(0x00000000u,0x42480000u,0x00000000u,0x41f00000u)));r3.yw=nativeValue61.yw;
vec4 nativeValue62=vec4(dot((uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x00000000u))).xy,((r3).ywyy).xy));r3.y=nativeValue62.y;
vec4 nativeValue63=((r3).yyyy)+(uintBitsToFloat(uvec4(0x41a00000u,0x41a00000u,0x41a00000u,0x41a00000u)));r3.y=nativeValue63.y;
vec4 nativeValue64=((r3).yyyy)*(uintBitsToFloat(uvec4(0x3c8ef998u,0x3c8ef998u,0x3c8ef998u,0x3c8ef998u)));r3.y=nativeValue64.y;
vec4 nativeValue65=fma((r3).xxxx,uintBitsToFloat(uvec4(0x2f000000u,0x2f000000u,0x2f000000u,0x2f000000u)),uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r1.z=nativeValue65.z;
vec4 nativeValue66=(uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)))+((C_cb10[0]).xxxx);r3.x=nativeValue66.x;
vec4 nativeValue67=intBitsToFloat(sourceFtoi((r3).xxxx));r3.x=nativeValue67.x;
vec4 nativeValue68=fma((r3).zzzz,uintBitsToFloat(uvec4(0x2f666666u,0x2dccccceu,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x3dcccccdu,0x3d4ccccdu,0x00000000u,0x00000000u)));r4.xyz=nativeValue68.xyz;
vec4 nativeValue69=((r4).zzyy)*(-((C_cb9[int(floatBitsToInt(r3).x)+32]).zxyx));r5.xyzw=nativeValue69.xyzw;
vec4 nativeValue70=fma(-((r4).zyzz),-((C_cb9[int(floatBitsToInt(r3).x)+32]).yzxy),(r5).xyzx);r6.xyz=nativeValue70.xyz;
vec4 nativeValue71=-((r5).wwww);r6.w=nativeValue71.w;
vec4 nativeValue72=((r4).yzzy)*((C_cb9[int(floatBitsToInt(r3).x)+32]).wwww);r5.xyz=nativeValue72.xyz;
vec4 nativeValue73=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r5.w=nativeValue73.w;
vec4 nativeValue74=((r5).xyzw)+((r6).xyzw);r5.xyzw=nativeValue74.xyzw;
vec4 nativeValue75=((r5).yyzx)*((C_cb9[int(floatBitsToInt(r3).x)+32]).zzxy);r4.yzw=nativeValue75.yzw;
vec4 nativeValue76=fma((C_cb9[int(floatBitsToInt(r3).x)+32]).yyzx,(r5).zzxy,-((r4).yyzw));r4.yzw=nativeValue76.yzw;
vec4 nativeValue77=fma((C_cb9[int(floatBitsToInt(r3).x)+32]).wwww,(r5).xxyz,(r4).yyzw);r4.yzw=nativeValue77.yzw;
vec4 nativeValue78=fma((r5).wwww,(C_cb9[int(floatBitsToInt(r3).x)+32]).xxyz,(r4).yyzw);r4.yzw=nativeValue78.yzw;
vec4 nativeValue79=((r4).yyzw)+((C_cb9[int(floatBitsToInt(r3).x)+0]).xxyz);r4.yzw=nativeValue79.yzw;
vec4 nativeValue80=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue80.z;
vec4 nativeValue81=vec4(floatBitsToUint((r0).zzzz));r0.z=nativeValue81.z;
vec4 nativeValue82=((r0).zzzz)*(uintBitsToFloat(uvec4(0x30c90fdbu,0x30c90fdbu,0x30c90fdbu,0x30c90fdbu)));r0.z=nativeValue82.z;
vec4 nativeAngle83=(r0).zzzz;
vec4 nativeValue83=sin(nativeAngle83);r5.x=nativeValue83.x;
vec4 nativeValue84=cos(nativeAngle83);r6.x=nativeValue84.x;
vec4 nativeValue85=((r4).xxxx)*((r5).xxxx);r5.y=nativeValue85.y;
vec4 nativeValue86=((r4).xxxx)*((r6).xxxx);r5.z=nativeValue86.z;
vec4 nativeAngle87=(r3).yyyy;
vec4 nativeValue87=sin(nativeAngle87);r4.x=nativeValue87.x;
vec4 nativeValue88=cos(nativeAngle87);r6.x=nativeValue88.x;
vec4 nativeValue89=vec4(dot(((r5).yzyy).xy,((r5).yzyy).xy));r0.z=nativeValue89.z;
vec4 nativeValue90=sqrt((r0).zzzz);r0.z=nativeValue90.z;
vec4 nativeValue91=sourceMax((r0).zzzz,uintBitsToFloat(uvec4(0x38d1b717u,0x38d1b717u,0x38d1b717u,0x38d1b717u)));r0.z=nativeValue91.z;
vec4 nativeValue92=((r5).yyzy)/((r0).zzzz);r3.yz=nativeValue92.yz;
vec4 nativeValue93=((r4).xxxx)*((r3).yyzy);r6.yz=nativeValue93.yz;
vec4 nativeValue94=((r0).wwww)*((r6).xxyz);r3.yzw=nativeValue94.yzw;
vec4 nativeValue95=((C_cb9[int(floatBitsToInt(r0).y)+0]).zxyz)*((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy);r6.xyz=nativeValue95.xyz;
vec4 nativeValue96=fma((C_cb9[int(floatBitsToInt(r0).y)+0]).yzxy,(C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz,-((r6).xyzx));r6.xyz=nativeValue96.xyz;
vec4 nativeValue97=vec4(dot(((C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx).xyz,((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx).xyz));r0.z=nativeValue97.z;
vec4 nativeValue98=-((r0).zzzz);r6.w=nativeValue98.w;
vec4 nativeValue99=(C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx;r7.xyz=nativeValue99.xyz;
vec4 nativeValue100=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r7.w=nativeValue100.w;
vec4 nativeValue101=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r7).xyzw,(r6).xyzw);r6.xyzw=nativeValue101.xyzw;
vec4 nativeValue102=((r6).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz));r7.xyz=nativeValue102.xyz;
vec4 nativeValue103=fma(-((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy),(r6).zxyz,-((r7).xyzx));r7.xyz=nativeValue103.xyz;
vec4 nativeValue104=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r6).xyzx,(r7).xyzx);r6.xyz=nativeValue104.xyz;
vec4 nativeValue105=fma((r6).wwww,-((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx),(r6).xyzx);r6.xyz=nativeValue105.xyz;
vec4 nativeValue106=((C_cb9[int(floatBitsToInt(r3).x)+32]).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz));r7.xyz=nativeValue106.xyz;
vec4 nativeValue107=fma(-((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy),(C_cb9[int(floatBitsToInt(r3).x)+32]).zxyz,-((r7).xyzx));r7.xyz=nativeValue107.xyz;
vec4 nativeValue108=vec4(dot((-((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx)).xyz,((C_cb9[int(floatBitsToInt(r3).x)+32]).xyzx).xyz));r0.z=nativeValue108.z;
vec4 nativeValue109=-((r0).zzzz);r8.w=nativeValue109.w;
vec4 nativeValue110=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(C_cb9[int(floatBitsToInt(r3).x)+32]).xyzx,(r7).xyzx);r8.xyz=nativeValue110.xyz;
vec4 nativeValue111=(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x3f800000u)))*((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzw);r7.xyzw=nativeValue111.xyzw;
vec4 nativeValue112=fma((C_cb9[int(floatBitsToInt(r3).x)+32]).wwww,(r7).xyzw,(r8).xyzw);r7.xyzw=nativeValue112.xyzw;
vec4 nativeValue113=((r4).wyzw)*((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy);r8.xyz=nativeValue113.xyz;
vec4 nativeValue114=fma((r4).zwyz,(C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz,-((r8).xyzx));r8.xyz=nativeValue114.xyz;
vec4 nativeValue115=vec4(dot(((r4).yzwy).xyz,((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx).xyz));r0.z=nativeValue115.z;
vec4 nativeValue116=-((r0).zzzz);r8.w=nativeValue116.w;
vec4 nativeValue117=((r4).yzwy)*((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww);r4.xyz=nativeValue117.xyz;
vec4 nativeValue118=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r4.w=nativeValue118.w;
vec4 nativeValue119=((r4).xyzw)+((r8).xyzw);r4.xyzw=nativeValue119.xyzw;
vec4 nativeValue120=((r4).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz));r8.xyz=nativeValue120.xyz;
vec4 nativeValue121=fma(-((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy),(r4).zxyz,-((r8).xyzx));r8.xyz=nativeValue121.xyz;
vec4 nativeValue122=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r4).xyzx,(r8).xyzx);r4.xyz=nativeValue122.xyz;
vec4 nativeValue123=fma((r4).wwww,-((C_cb9[int(floatBitsToInt(r0).y)+32]).xxyz),(r4).xxyz);r0.yzw=nativeValue123.yzw;
vec4 nativeValue124=((r0).yyzw)+(-((r6).xxyz));r0.yzw=nativeValue124.yzw;
vec4 nativeValue125=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r5.xw=nativeValue125.xw;
vec4 nativeValue126=((r5).zwyz)*(-((r7).yzxy));r4.xyz=nativeValue126.xyz;
vec4 nativeValue127=fma((r5).yzwy,-((r7).zxyz),-((r4).xyzx));r4.xyz=nativeValue127.xyz;
vec4 nativeValue128=vec4(dot(((r5).yzyy).xy,(-((r7).yzyy)).xy));r3.x=nativeValue128.x;
vec4 nativeValue129=-((r3).xxxx);r4.w=nativeValue129.w;
vec4 nativeValue130=fma((r7).wwww,(r5).xyzw,(r4).xyzw);r4.xyzw=nativeValue130.xyzw;
vec4 nativeValue131=((r4).yzxy)*((r7).zxyz);r5.xyz=nativeValue131.xyz;
vec4 nativeValue132=fma((r7).yzxy,(r4).zxyz,-((r5).xyzx));r5.xyz=nativeValue132.xyz;
vec4 nativeValue133=fma((r7).wwww,(r4).xyzx,(r5).xyzx);r4.xyz=nativeValue133.xyz;
vec4 nativeValue134=fma((r4).wwww,(r7).xyzx,(r4).xyzx);r4.xyz=nativeValue134.xyz;
vec4 nativeValue135=((r0).yzwy)+((r4).xyzx);r4.xyz=nativeValue135.xyz;
vec4 nativeValue136=((r3).wwyz)*(-((r7).yyzx));r0.yzw=nativeValue136.yzw;
vec4 nativeValue137=fma((r3).zwyz,-((r7).zxyz),-((r0).yzwy));r5.xyz=nativeValue137.xyz;
vec4 nativeValue138=vec4(dot(((r3).yzwy).xyz,(-((r7).xyzx)).xyz));r0.y=nativeValue138.y;
vec4 nativeValue139=-((r0).yyyy);r5.w=nativeValue139.w;
vec4 nativeValue140=((r3).yzwy)*((r7).wwww);r3.xyz=nativeValue140.xyz;
vec4 nativeValue141=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r3.w=nativeValue141.w;
vec4 nativeValue142=((r3).xyzw)+((r5).xyzw);r3.xyzw=nativeValue142.xyzw;
vec4 nativeValue143=((r3).yyzx)*((r7).zzxy);r0.yzw=nativeValue143.yzw;
vec4 nativeValue144=fma((r7).yyzx,(r3).zzxy,-((r0).yyzw));r0.yzw=nativeValue144.yzw;
vec4 nativeValue145=fma((r7).wwww,(r3).xxyz,(r0).yyzw);r0.yzw=nativeValue145.yzw;
vec4 nativeValue146=fma((r3).wwww,(r7).xyzx,(r0).yzwy);r3.xyz=nativeValue146.xyz;
vec4 nativeValue147=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000005u,0x00000005u,0x00000005u,0x00000005u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).xxxx));r0.x=nativeValue147.x;
vec4 nativeValue148=uintBitsToFloat(uvec4(0x47c35000u,0x47c35000u,0x47c35000u,0x47c35000u));r3.w=nativeValue148.w;
uint nativeUavAddress149=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress149<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress149]=(r3).xyzw;
vec4 nativeValue150=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r3.xyzw=nativeValue150.xyzw;
vec4 nativeValue151=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r4.w=nativeValue151.w;
uint nativeUavAddress152=(floatBitsToUint((r3).xxxx)).x;
if(nativeUavAddress152<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress152]=(r4).xyzw;
uint nativeUavAddress153=(floatBitsToUint((r3).yyyy)).x;
if(nativeUavAddress153<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress153]=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));
vec4 nativeValue154=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.y=nativeValue154.y;
uint nativeUavAddress155=(floatBitsToUint((r3).zzzz)).x;
if(nativeUavAddress155<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress155]=(r1).xyzw;
uint nativeUavAddress156=(floatBitsToUint((r3).wwww)).x;
if(nativeUavAddress156<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress156]=(r2).xyzw;
}
return;
}

void main(){d2SourceCompute();}
