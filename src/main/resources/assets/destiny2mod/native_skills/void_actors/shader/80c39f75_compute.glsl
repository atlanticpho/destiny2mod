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
vec4 r0,r1,r2,r3,r4,r5,r6,r7;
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
vec4 nativeValue28=((r2).xxxx)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r1.w=nativeValue28.w;
vec4 nativeValue29=fma((r2).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x2e6fbefdu,0x30e2d2d2u,0x2f800000u)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0xc0b83d0au,0x40000000u)));r2.yzw=nativeValue29.yzw;
vec4 nativeValue30=uintBitsToFloat(uvec4(greaterThanEqual((r2).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x4f570a3du,0x4f740da2u,0x4f800000u))))*0xffffffffu);r3.xyzw=nativeValue30.xyzw;
vec4 nativeValue31=uintBitsToFloat((floatBitsToUint((r3).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r3.xyzw=nativeValue31.xyzw;
vec4 nativeValue32=((r3).yzwy)+((r3).xyzx);r3.xyz=nativeValue32.xyz;
vec4 nativeValue33=((r3).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r3.xyz=nativeValue33.xyz;
vec4 nativeValue34=((r3).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r3.xyz=nativeValue34.xyz;
vec4 nativeValue35=fract((r3).xyzx);r3.xyz=nativeValue35.xyz;
vec4 nativeValue36=((r2).yyzy)*((r3).xxyx);r2.yz=nativeValue36.yz;
vec4 nativeValue37=((r2).yyzy)+((r2).yyzy);r2.yz=nativeValue37.yz;
vec4 nativeValue38=((r2).zzzz)+((r2).yyyy);r2.y=nativeValue38.y;
vec4 nativeValue39=sourceSat(fma((r3).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r2).yyyy));r2.y=nativeValue39.y;
vec4 nativeValue40=fma((r2).yyyy,uintBitsToFloat(uvec4(0x40c00000u,0x40c00000u,0x40c00000u,0x40c00000u)),uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)));r2.y=nativeValue40.y;
vec4 nativeValue41=fma((r2).xxxx,uintBitsToFloat(uvec4(0x2ee4d940u,0x30a1c71bu,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0xc081c71bu,0x00000000u,0x00000000u)));r3.xy=nativeValue41.xy;
vec4 nativeValue42=uintBitsToFloat(uvec4(greaterThanEqual((r2).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x4f6147aeu,0x4f800000u,0x00000000u))))*0xffffffffu);r4.xyz=nativeValue42.xyz;
vec4 nativeValue43=uintBitsToFloat((floatBitsToUint((r4).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r4.xyz=nativeValue43.xyz;
vec4 nativeValue44=((r4).yyzy)+((r4).xxyx);r2.xz=nativeValue44.xz;
vec4 nativeValue45=((r2).xxzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x00000000u,0x358637bdu,0x00000000u)));r2.xz=nativeValue45.xz;
vec4 nativeValue46=((r2).xxzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x00000000u,0x3f000000u,0x00000000u)));r2.xz=nativeValue46.xz;
vec4 nativeValue47=fract((r2).xxzx);r2.xz=nativeValue47.xz;
vec4 nativeValue48=((r3).xxyx)*((r2).xxzx);r2.xz=nativeValue48.xz;
vec4 nativeValue49=((r2).xxzx)*(uintBitsToFloat(uvec4(0x40000000u,0x00000000u,0x40000000u,0x00000000u)));r2.xz=nativeValue49.xz;
vec4 nativeValue50=((r2).zzzz)+((r2).xxxx);r2.x=nativeValue50.x;
vec4 nativeValue51=sourceSat(((r2).xxxx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu))));r2.x=nativeValue51.x;
vec4 nativeValue52=fma((r2).xxxx,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),uintBitsToFloat(uvec4(0x40400000u,0x40400000u,0x40400000u,0x40400000u)));r2.x=nativeValue52.x;
vec4 nativeValue53=sourceSat(fma((C_cb0[4]).xxxx,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u))));r2.z=nativeValue53.z;
vec4 nativeValue54=fma((r2).zzzz,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)),uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r2.z=nativeValue54.z;
vec4 nativeValue55=((r2).zzzz)*((r2).wwww);r1.z=nativeValue55.z;
vec4 nativeValue56=uintBitsToFloat(floatBitsToUint((r0).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.w=nativeValue56.w;
vec4 nativeValue57=vec4(floatBitsToUint((r0).wwww));r0.w=nativeValue57.w;
vec4 nativeValue58=((r0).wwww)*(uintBitsToFloat(uvec4(0x30c90fdbu,0x30c90fdbu,0x30c90fdbu,0x30c90fdbu)));r0.w=nativeValue58.w;
vec4 nativeAngle59=(r0).wwww;
vec4 nativeValue59=sin(nativeAngle59);r3.x=nativeValue59.x;
vec4 nativeValue60=cos(nativeAngle59);r4.x=nativeValue60.x;
vec4 nativeValue61=((r2).xxxx)*((r3).xxxx);r3.y=nativeValue61.y;
vec4 nativeValue62=((r2).xxxx)*((r4).xxxx);r3.z=nativeValue62.z;
vec4 nativeValue63=((r2).yyyy)*(uintBitsToFloat(uvec4(0x3f800000u,0x00000000u,0x00000000u,0x00000000u)));r2.xyz=nativeValue63.xyz;
vec4 nativeValue64=((C_cb9[int(floatBitsToInt(r0).z)+0]).zxyz)*((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy);r4.xyz=nativeValue64.xyz;
vec4 nativeValue65=fma((C_cb9[int(floatBitsToInt(r0).z)+0]).yzxy,(C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz,-((r4).xyzx));r4.xyz=nativeValue65.xyz;
vec4 nativeValue66=vec4(dot(((C_cb9[int(floatBitsToInt(r0).z)+0]).xyzx).xyz,((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx).xyz));r0.w=nativeValue66.w;
vec4 nativeValue67=-((r0).wwww);r4.w=nativeValue67.w;
vec4 nativeValue68=(C_cb9[int(floatBitsToInt(r0).z)+0]).xyzx;r5.xyz=nativeValue68.xyz;
vec4 nativeValue69=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r5.w=nativeValue69.w;
vec4 nativeValue70=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r5).xyzw,(r4).xyzw);r4.xyzw=nativeValue70.xyzw;
vec4 nativeValue71=((r4).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz));r5.xyz=nativeValue71.xyz;
vec4 nativeValue72=fma(-((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy),(r4).zxyz,-((r5).xyzx));r5.xyz=nativeValue72.xyz;
vec4 nativeValue73=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r4).xyzx,(r5).xyzx);r4.xyz=nativeValue73.xyz;
vec4 nativeValue74=fma((r4).wwww,-((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx),(r4).xyzx);r4.xyz=nativeValue74.xyz;
vec4 nativeValue75=((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz));r5.xyz=nativeValue75.xyz;
vec4 nativeValue76=fma(-((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy),(C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz,-((r5).xyzx));r5.xyz=nativeValue76.xyz;
vec4 nativeValue77=vec4(dot((-((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx)).xyz,((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx).xyz));r0.w=nativeValue77.w;
vec4 nativeValue78=-((r0).wwww);r6.w=nativeValue78.w;
vec4 nativeValue79=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx,(r5).xyzx);r6.xyz=nativeValue79.xyz;
vec4 nativeValue80=(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x3f800000u)))*((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzw);r5.xyzw=nativeValue80.xyzw;
vec4 nativeValue81=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r5).xyzw,(r6).xyzw);r5.xyzw=nativeValue81.xyzw;
vec4 nativeValue82=((C_cb9[int(floatBitsToInt(r0).y)+0]).zxyz)*((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy);r6.xyz=nativeValue82.xyz;
vec4 nativeValue83=fma((C_cb9[int(floatBitsToInt(r0).y)+0]).yzxy,(C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz,-((r6).xyzx));r6.xyz=nativeValue83.xyz;
vec4 nativeValue84=vec4(dot(((C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx).xyz,((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx).xyz));r0.w=nativeValue84.w;
vec4 nativeValue85=-((r0).wwww);r6.w=nativeValue85.w;
vec4 nativeValue86=(C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx;r7.xyz=nativeValue86.xyz;
vec4 nativeValue87=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r7.w=nativeValue87.w;
vec4 nativeValue88=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r7).xyzw,(r6).xyzw);r6.xyzw=nativeValue88.xyzw;
vec4 nativeValue89=((r6).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz));r7.xyz=nativeValue89.xyz;
vec4 nativeValue90=fma(-((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy),(r6).zxyz,-((r7).xyzx));r7.xyz=nativeValue90.xyz;
vec4 nativeValue91=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r6).xyzx,(r7).xyzx);r6.xyz=nativeValue91.xyz;
vec4 nativeValue92=fma((r6).wwww,-((C_cb9[int(floatBitsToInt(r0).z)+32]).xxyz),(r6).xxyz);r0.yzw=nativeValue92.yzw;
vec4 nativeValue93=((r0).yyzw)+(-((r4).xxyz));r0.yzw=nativeValue93.yzw;
vec4 nativeValue94=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r3.xw=nativeValue94.xw;
vec4 nativeValue95=((r3).zwyz)*(-((r5).yzxy));r4.xyz=nativeValue95.xyz;
vec4 nativeValue96=fma((r3).yzwy,-((r5).zxyz),-((r4).xyzx));r4.xyz=nativeValue96.xyz;
vec4 nativeValue97=vec4(dot(((r3).yzyy).xy,(-((r5).yzyy)).xy));r2.w=nativeValue97.w;
vec4 nativeValue98=-((r2).wwww);r4.w=nativeValue98.w;
vec4 nativeValue99=fma((r5).wwww,(r3).xyzw,(r4).xyzw);r3.xyzw=nativeValue99.xyzw;
vec4 nativeValue100=((r3).yzxy)*((r5).zxyz);r4.xyz=nativeValue100.xyz;
vec4 nativeValue101=fma((r5).yzxy,(r3).zxyz,-((r4).xyzx));r4.xyz=nativeValue101.xyz;
vec4 nativeValue102=fma((r5).wwww,(r3).xyzx,(r4).xyzx);r3.xyz=nativeValue102.xyz;
vec4 nativeValue103=fma((r3).wwww,(r5).xyzx,(r3).xyzx);r3.xyz=nativeValue103.xyz;
vec4 nativeValue104=((r0).yzwy)+((r3).xyzx);r3.xyz=nativeValue104.xyz;
vec4 nativeValue105=((r2).zzxx)*(-((r5).zxyx));r4.xyzw=nativeValue105.xyzw;
vec4 nativeValue106=fma(-((r2).zxzz),-((r5).yzxy),(r4).xyzx);r6.xyz=nativeValue106.xyz;
vec4 nativeValue107=-((r4).wwww);r6.w=nativeValue107.w;
vec4 nativeValue108=((r2).xyzx)*((r5).wwww);r2.xyz=nativeValue108.xyz;
vec4 nativeValue109=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.w=nativeValue109.w;
vec4 nativeValue110=((r2).xyzw)+((r6).xyzw);r2.xyzw=nativeValue110.xyzw;
vec4 nativeValue111=((r2).yyzx)*((r5).zzxy);r0.yzw=nativeValue111.yzw;
vec4 nativeValue112=fma((r5).yyzx,(r2).zzxy,-((r0).yyzw));r0.yzw=nativeValue112.yzw;
vec4 nativeValue113=fma((r5).wwww,(r2).xxyz,(r0).yyzw);r0.yzw=nativeValue113.yzw;
vec4 nativeValue114=fma((r2).wwww,(r5).xyzx,(r0).yzwy);r2.xyz=nativeValue114.xyz;
vec4 nativeValue115=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000003u,0x00000003u,0x00000003u,0x00000003u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).xxxx));r0.x=nativeValue115.x;
vec4 nativeValue116=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.w=nativeValue116.w;
uint nativeUavAddress117=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress117<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress117]=(r2).xyzw;
vec4 nativeValue118=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000001u,0x00000002u,0x00000000u)))));r0.yz=nativeValue118.yz;
vec4 nativeValue119=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r3.w=nativeValue119.w;
uint nativeUavAddress120=(floatBitsToUint((r0).yyyy)).x;
if(nativeUavAddress120<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress120]=(r3).xyzw;
vec4 nativeValue121=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.x=nativeValue121.x;
uint nativeUavAddress122=(floatBitsToUint((r0).zzzz)).x;
if(nativeUavAddress122<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress122]=(r1).xyzw;
}
return;
}

void main(){d2SourceCompute();}
