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
vec4 r0,r1,r2,r3,r4,r5,r6,r7;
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
vec4 nativeValue10=((r0).zzzz)+((C_cb0[19]).xxxx);r1.y=nativeValue10.y;
vec4 nativeValue11=((r1).yyyy)+((C_cb0[21]).xxxx);r0.z=nativeValue11.z;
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
vec4 nativeValue24=(uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)))+((C_cb10[0]).xxxx);r2.x=nativeValue24.x;
vec4 nativeValue25=intBitsToFloat(sourceFtoi((r2).xxxx));r2.x=nativeValue25.x;
vec4 nativeValue26=((r0).wwww)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r1.z=nativeValue26.z;
vec4 nativeValue27=fma((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x30d22be9u,0x30b79ddeu,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0xc107c78du,0xc118c254u,0x00000000u)));r2.yz=nativeValue27.yz;
vec4 nativeValue28=fma((r0).wwww,uintBitsToFloat(uvec4(0x3065d174u,0x30a94700u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0xbef6030cu,0x00000000u,0x00000000u)));r3.xy=nativeValue28.xy;
vec4 nativeValue29=((r1).zzzz)*((r1).zzzz);r2.w=nativeValue29.w;
vec4 nativeValue30=fma((r2).yyzy,(r2).wwww,(r3).xxyx);r2.yz=nativeValue30.yz;
vec4 nativeValue31=uintBitsToFloat(uvec4(greaterThanEqual((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x4f00da6eu,0x4f800000u,0x00000000u))))*0xffffffffu);r3.xyz=nativeValue31.xyz;
vec4 nativeValue32=uintBitsToFloat((floatBitsToUint((r3).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r3.xyz=nativeValue32.xyz;
vec4 nativeValue33=((r3).yzyy)+((r3).xyxx);r3.xy=nativeValue33.xy;
vec4 nativeValue34=((r3).xyxx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x00000000u,0x00000000u)));r3.xy=nativeValue34.xy;
vec4 nativeValue35=((r3).xyxx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x00000000u,0x00000000u)));r3.xy=nativeValue35.xy;
vec4 nativeValue36=fract((r3).xyxx);r3.xy=nativeValue36.xy;
vec4 nativeValue37=((r2).yyzy)*((r3).xxyx);r2.yz=nativeValue37.yz;
vec4 nativeValue38=((r2).yyzy)*(uintBitsToFloat(uvec4(0x00000000u,0x40000000u,0x40000000u,0x00000000u)));r2.yz=nativeValue38.yz;
vec4 nativeValue39=((r2).zzzz)+((r2).yyyy);r2.y=nativeValue39.y;
vec4 nativeValue40=sourceSat(((r2).yyyy)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu))));r2.y=nativeValue40.y;
vec4 nativeValue41=fma((r2).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0x00000000u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0xbf000000u,0x00000000u,0x00000000u,0x00000000u)));r3.xyz=nativeValue41.xyz;
vec4 nativeValue42=fma((r0).wwww,uintBitsToFloat(uvec4(0x302d91e6u,0x00000000u,0xaf06965fu,0x00000000u)),uintBitsToFloat(uvec4(0xc07c0c13u,0x00000000u,0x4037225bu,0x00000000u)));r4.xyz=nativeValue42.xyz;
vec4 nativeValue43=fma((r0).wwww,uintBitsToFloat(uvec4(0x30071c71u,0x3840c0c2u,0xb025e643u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0xc7c0c08eu,0x3fa0d2f6u,0x00000000u)));r5.xyz=nativeValue43.xyz;
vec4 nativeValue44=fma((r4).xxyz,(r2).wwww,(r5).xxyz);r2.yzw=nativeValue44.yzw;
vec4 nativeValue45=uintBitsToFloat(uvec4(greaterThanEqual((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x4f000000u,0x4f000011u,0x4f800000u))))*0xffffffffu);r4.xyzw=nativeValue45.xyzw;
vec4 nativeValue46=uintBitsToFloat((floatBitsToUint((r4).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r4.xyzw=nativeValue46.xyzw;
vec4 nativeValue47=((r4).yzwy)+((r4).xyzx);r4.xyz=nativeValue47.xyz;
vec4 nativeValue48=((r4).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r4.xyz=nativeValue48.xyz;
vec4 nativeValue49=((r4).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r4.xyz=nativeValue49.xyz;
vec4 nativeValue50=fract((r4).xyzx);r4.xyz=nativeValue50.xyz;
vec4 nativeValue51=((r2).yyzw)*((r4).xxyz);r2.yzw=nativeValue51.yzw;
vec4 nativeValue52=((r2).yyzy)+((r2).yyzy);r2.yz=nativeValue52.yz;
vec4 nativeValue53=((r2).zzzz)+((r2).yyyy);r0.w=nativeValue53.w;
vec4 nativeValue54=sourceSat(fma((r2).wwww,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r0).wwww));r0.w=nativeValue54.w;
vec4 nativeValue55=fma((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x41000000u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0xc0800000u,0x00000000u,0x00000000u)));r2.yzw=nativeValue55.yzw;
vec4 nativeValue56=sourceSat((C_cb0[4]).wwww);r0.w=nativeValue56.w;
vec4 nativeValue57=fma((r0).wwww,uintBitsToFloat(uvec4(0xbfb21640u,0xc0590b20u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x40721644u,0x3f800000u,0x00000000u,0x00000000u)));r4.xy=nativeValue57.xy;
vec4 nativeValue58=((r0).wwww)*((r0).wwww);r0.w=nativeValue58.w;
vec4 nativeValue59=sourceSat(fma((r4).xxxx,(r0).wwww,(r4).yyyy));r0.w=nativeValue59.w;
vec4 nativeValue60=(-((r3).xxzz))+((r2).yyzw);r2.yzw=nativeValue60.yzw;
vec4 nativeValue61=fma((r0).wwww,(r2).yyzw,(r3).xxyz);r2.yzw=nativeValue61.yzw;
vec4 nativeValue62=((r2).wwyy)*(-((C_cb9[int(floatBitsToInt(r2).x)+32]).zxyx));r3.xyzw=nativeValue62.xyzw;
vec4 nativeValue63=fma(-((r2).wyww),-((C_cb9[int(floatBitsToInt(r2).x)+32]).yzxy),(r3).xyzx);r4.xyz=nativeValue63.xyz;
vec4 nativeValue64=-((r3).wwww);r4.w=nativeValue64.w;
vec4 nativeValue65=((r2).yzwy)*((C_cb9[int(floatBitsToInt(r2).x)+32]).wwww);r3.xyz=nativeValue65.xyz;
vec4 nativeValue66=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r3.w=nativeValue66.w;
vec4 nativeValue67=((r3).xyzw)+((r4).xyzw);r3.xyzw=nativeValue67.xyzw;
vec4 nativeValue68=((r3).yyzx)*((C_cb9[int(floatBitsToInt(r2).x)+32]).zzxy);r2.yzw=nativeValue68.yzw;
vec4 nativeValue69=fma((C_cb9[int(floatBitsToInt(r2).x)+32]).yyzx,(r3).zzxy,-((r2).yyzw));r2.yzw=nativeValue69.yzw;
vec4 nativeValue70=fma((C_cb9[int(floatBitsToInt(r2).x)+32]).wwww,(r3).xxyz,(r2).yyzw);r2.yzw=nativeValue70.yzw;
vec4 nativeValue71=fma((r3).wwww,(C_cb9[int(floatBitsToInt(r2).x)+32]).xxyz,(r2).yyzw);r2.yzw=nativeValue71.yzw;
vec4 nativeValue72=((r2).yyzw)+((C_cb9[int(floatBitsToInt(r2).x)+0]).xxyz);r2.yzw=nativeValue72.yzw;
vec4 nativeValue73=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue73.z;
vec4 nativeValue74=vec4(floatBitsToUint((r0).zzzz));r0.z=nativeValue74.z;
vec4 nativeValue75=((r0).zzzz)*(uintBitsToFloat(uvec4(0x30c90fdbu,0x30c90fdbu,0x30c90fdbu,0x30c90fdbu)));r0.z=nativeValue75.z;
vec4 nativeAngle76=(r0).zzzz;
vec4 nativeValue76=sin(nativeAngle76);r3.x=nativeValue76.x;
vec4 nativeValue77=cos(nativeAngle76);r4.x=nativeValue77.x;
vec4 nativeValue78=((r3).xxxx)*((C_cb0[5]).yyyy);r3.y=nativeValue78.y;
vec4 nativeValue79=((r4).xxxx)*((C_cb0[5]).yyyy);r3.z=nativeValue79.z;
vec4 nativeValue80=vec4(dot(((r3).yzyy).xy,((r3).yzyy).xy));r0.z=nativeValue80.z;
vec4 nativeValue81=sqrt((r0).zzzz);r0.z=nativeValue81.z;
vec4 nativeValue82=sourceMax((r0).zzzz,uintBitsToFloat(uvec4(0x38d1b717u,0x38d1b717u,0x38d1b717u,0x38d1b717u)));r0.z=nativeValue82.z;
vec4 nativeValue83=((r3).yyzy)/((r0).zzzz);r4.yz=nativeValue83.yz;
vec4 nativeValue84=uintBitsToFloat(uvec4(0x3c23d70au,0x3c23d70au,0x3c23d70au,0x3c23d70au));r4.x=nativeValue84.x;
vec4 nativeValue85=((r4).xyzx)*(uintBitsToFloat(uvec4(0x37dca221u,0x3c23d70au,0x3c23d70au,0x00000000u)));r4.xyz=nativeValue85.xyz;
vec4 nativeValue86=((C_cb9[int(floatBitsToInt(r0).y)+0]).zxyz)*((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy);r5.xyz=nativeValue86.xyz;
vec4 nativeValue87=fma((C_cb9[int(floatBitsToInt(r0).y)+0]).yzxy,(C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz,-((r5).xyzx));r5.xyz=nativeValue87.xyz;
vec4 nativeValue88=vec4(dot(((C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx).xyz,((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx).xyz));r0.z=nativeValue88.z;
vec4 nativeValue89=-((r0).zzzz);r5.w=nativeValue89.w;
vec4 nativeValue90=(C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx;r6.xyz=nativeValue90.xyz;
vec4 nativeValue91=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r6.w=nativeValue91.w;
vec4 nativeValue92=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r6).xyzw,(r5).xyzw);r5.xyzw=nativeValue92.xyzw;
vec4 nativeValue93=((r5).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz));r6.xyz=nativeValue93.xyz;
vec4 nativeValue94=fma(-((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy),(r5).zxyz,-((r6).xyzx));r6.xyz=nativeValue94.xyz;
vec4 nativeValue95=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r5).xyzx,(r6).xyzx);r5.xyz=nativeValue95.xyz;
vec4 nativeValue96=fma((r5).wwww,-((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx),(r5).xyzx);r5.xyz=nativeValue96.xyz;
vec4 nativeValue97=((C_cb9[int(floatBitsToInt(r2).x)+32]).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz));r6.xyz=nativeValue97.xyz;
vec4 nativeValue98=fma(-((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy),(C_cb9[int(floatBitsToInt(r2).x)+32]).zxyz,-((r6).xyzx));r6.xyz=nativeValue98.xyz;
vec4 nativeValue99=vec4(dot((-((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx)).xyz,((C_cb9[int(floatBitsToInt(r2).x)+32]).xyzx).xyz));r0.z=nativeValue99.z;
vec4 nativeValue100=-((r0).zzzz);r7.w=nativeValue100.w;
vec4 nativeValue101=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(C_cb9[int(floatBitsToInt(r2).x)+32]).xyzx,(r6).xyzx);r7.xyz=nativeValue101.xyz;
vec4 nativeValue102=(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x3f800000u)))*((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzw);r6.xyzw=nativeValue102.xyzw;
vec4 nativeValue103=fma((C_cb9[int(floatBitsToInt(r2).x)+32]).wwww,(r6).xyzw,(r7).xyzw);r6.xyzw=nativeValue103.xyzw;
vec4 nativeValue104=((r2).wyzw)*((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy);r7.xyz=nativeValue104.xyz;
vec4 nativeValue105=fma((r2).zwyz,(C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz,-((r7).xyzx));r7.xyz=nativeValue105.xyz;
vec4 nativeValue106=vec4(dot(((r2).yzwy).xyz,((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx).xyz));r0.z=nativeValue106.z;
vec4 nativeValue107=-((r0).zzzz);r7.w=nativeValue107.w;
vec4 nativeValue108=((r2).yzwy)*((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww);r2.xyz=nativeValue108.xyz;
vec4 nativeValue109=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.w=nativeValue109.w;
vec4 nativeValue110=((r2).xyzw)+((r7).xyzw);r2.xyzw=nativeValue110.xyzw;
vec4 nativeValue111=((r2).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz));r7.xyz=nativeValue111.xyz;
vec4 nativeValue112=fma(-((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy),(r2).zxyz,-((r7).xyzx));r7.xyz=nativeValue112.xyz;
vec4 nativeValue113=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r2).xyzx,(r7).xyzx);r2.xyz=nativeValue113.xyz;
vec4 nativeValue114=fma((r2).wwww,-((C_cb9[int(floatBitsToInt(r0).y)+32]).xxyz),(r2).xxyz);r0.yzw=nativeValue114.yzw;
vec4 nativeValue115=((r0).yyzw)+(-((r5).xxyz));r0.yzw=nativeValue115.yzw;
vec4 nativeValue116=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r3.xw=nativeValue116.xw;
vec4 nativeValue117=((r3).zwyz)*(-((r6).yzxy));r2.xyz=nativeValue117.xyz;
vec4 nativeValue118=fma((r3).yzwy,-((r6).zxyz),-((r2).xyzx));r2.xyz=nativeValue118.xyz;
vec4 nativeValue119=vec4(dot(((r3).yzyy).xy,(-((r6).yzyy)).xy));r5.x=nativeValue119.x;
vec4 nativeValue120=-((r5).xxxx);r2.w=nativeValue120.w;
vec4 nativeValue121=fma((r6).wwww,(r3).xyzw,(r2).xyzw);r2.xyzw=nativeValue121.xyzw;
vec4 nativeValue122=((r2).yzxy)*((r6).zxyz);r3.xyz=nativeValue122.xyz;
vec4 nativeValue123=fma((r6).yzxy,(r2).zxyz,-((r3).xyzx));r3.xyz=nativeValue123.xyz;
vec4 nativeValue124=fma((r6).wwww,(r2).xyzx,(r3).xyzx);r2.xyz=nativeValue124.xyz;
vec4 nativeValue125=fma((r2).wwww,(r6).xyzx,(r2).xyzx);r2.xyz=nativeValue125.xyz;
vec4 nativeValue126=((r0).yzwy)+((r2).xyzx);r2.xyz=nativeValue126.xyz;
vec4 nativeValue127=((r4).zzxy)*(-((r6).yyzx));r0.yzw=nativeValue127.yzw;
vec4 nativeValue128=fma((r4).yzxy,-((r6).zxyz),-((r0).yzwy));r3.xyz=nativeValue128.xyz;
vec4 nativeValue129=vec4(dot(((r4).xyzx).xyz,(-((r6).xyzx)).xyz));r0.y=nativeValue129.y;
vec4 nativeValue130=-((r0).yyyy);r3.w=nativeValue130.w;
vec4 nativeValue131=uintBitsToFloat(uvec4(0x348d3490u,0x00000000u,0x00000000u,0x00000000u));r4.xw=nativeValue131.xw;
vec4 nativeValue132=fma((r6).wwww,(r4).xyzw,(r3).xyzw);r3.xyzw=nativeValue132.xyzw;
vec4 nativeValue133=((r3).yyzx)*((r6).zzxy);r0.yzw=nativeValue133.yzw;
vec4 nativeValue134=fma((r6).yyzx,(r3).zzxy,-((r0).yyzw));r0.yzw=nativeValue134.yzw;
vec4 nativeValue135=fma((r6).wwww,(r3).xxyz,(r0).yyzw);r0.yzw=nativeValue135.yzw;
vec4 nativeValue136=fma((r3).wwww,(r6).xyzx,(r0).yzwy);r3.xyz=nativeValue136.xyz;
vec4 nativeValue137=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000003u,0x00000003u,0x00000003u,0x00000003u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).xxxx));r0.x=nativeValue137.x;
vec4 nativeValue138=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r3.w=nativeValue138.w;
uint nativeUavAddress139=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress139<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress139]=(r3).xyzw;
vec4 nativeValue140=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000001u,0x00000002u,0x00000000u)))));r0.yz=nativeValue140.yz;
vec4 nativeValue141=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.w=nativeValue141.w;
uint nativeUavAddress142=(floatBitsToUint((r0).yyyy)).x;
if(nativeUavAddress142<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress142]=(r2).xyzw;
vec4 nativeValue143=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.xw=nativeValue143.xw;
uint nativeUavAddress144=(floatBitsToUint((r0).zzzz)).x;
if(nativeUavAddress144<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress144]=(r1).xyzw;
}
return;
}

void main(){d2SourceCompute();}
