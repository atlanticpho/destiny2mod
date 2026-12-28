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
vec4 nativeValue32=((r2).yyzy)*(uintBitsToFloat(uvec4(0x2f800000u,0x00000000u,0x2f800000u,0x00000000u)));r3.xz=nativeValue32.xz;
vec4 nativeValue33=fma((r2).yyyy,uintBitsToFloat(uvec4(0x2dccccccu,0x2dccccccu,0x2dccccccu,0x2dccccccu)),uintBitsToFloat(uvec4(0x3e99999au,0x3e99999au,0x3e99999au,0x3e99999au)));r2.y=nativeValue33.y;
vec4 nativeValue34=((r2).xxxx)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r1.w=nativeValue34.w;
vec4 nativeValue35=fma((r2).xxxx,uintBitsToFloat(uvec4(0x309008ceu,0x2e70e4dau,0x30933335u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0x3ec539fcu,0xc066666bu,0x00000000u)));r4.xyz=nativeValue35.xyz;
vec4 nativeValue36=uintBitsToFloat(uvec4(greaterThanEqual((r2).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x4db8efbbu,0x4f69bd30u,0x4f800000u))))*0xffffffffu);r5.xyzw=nativeValue36.xyzw;
vec4 nativeValue37=uintBitsToFloat((floatBitsToUint((r5).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r5.xyzw=nativeValue37.xyzw;
vec4 nativeValue38=((r5).yyzw)+((r5).xxyz);r2.xzw=nativeValue38.xzw;
vec4 nativeValue39=((r2).xxzw)+(uintBitsToFloat(uvec4(0x358637bdu,0x00000000u,0x358637bdu,0x358637bdu)));r2.xzw=nativeValue39.xzw;
vec4 nativeValue40=((r2).xxzw)*(uintBitsToFloat(uvec4(0x3f000000u,0x00000000u,0x3f000000u,0x3f000000u)));r2.xzw=nativeValue40.xzw;
vec4 nativeValue41=fract((r2).xxzw);r2.xzw=nativeValue41.xzw;
vec4 nativeValue42=((r4).xxyz)*((r2).xxzw);r2.xzw=nativeValue42.xzw;
vec4 nativeValue43=((r2).xxzx)+((r2).xxzx);r2.xz=nativeValue43.xz;
vec4 nativeValue44=((r2).zzzz)+((r2).xxxx);r2.x=nativeValue44.x;
vec4 nativeValue45=sourceSat(fma((r2).wwww,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r2).xxxx));r2.x=nativeValue45.x;
vec4 nativeValue46=fma((r2).xxxx,uintBitsToFloat(uvec4(0x3eccccd0u,0x3eccccd0u,0x3eccccd0u,0x3eccccd0u)),uintBitsToFloat(uvec4(0x40666666u,0x40666666u,0x40666666u,0x40666666u)));r1.z=nativeValue46.z;
vec4 nativeValue47=uintBitsToFloat(floatBitsToUint((r0).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.w=nativeValue47.w;
vec4 nativeValue48=vec4(floatBitsToUint((r0).wwww));r0.w=nativeValue48.w;
vec4 nativeValue49=((r0).wwww)*(uintBitsToFloat(uvec4(0x30c90fdbu,0x30c90fdbu,0x30c90fdbu,0x30c90fdbu)));r0.w=nativeValue49.w;
vec4 nativeAngle50=(r0).wwww;
vec4 nativeValue50=sin(nativeAngle50);r2.x=nativeValue50.x;
vec4 nativeValue51=cos(nativeAngle50);r4.x=nativeValue51.x;
vec4 nativeValue52=((r2).yyyy)*((r2).xxxx);r5.y=nativeValue52.y;
vec4 nativeValue53=((r2).yyyy)*((r4).xxxx);r5.z=nativeValue53.z;
vec4 nativeValue54=vec4(dot(((r5).yzyy).xy,((r5).yzyy).xy));r0.w=nativeValue54.w;
vec4 nativeValue55=inversesqrt((r0).wwww);r2.x=nativeValue55.x;
vec4 nativeValue56=((r2).xxxx)*((r5).yyzy);r2.yz=nativeValue56.yz;
vec4 nativeValue57=((r2).xyzx)*(uintBitsToFloat(uvec4(0x00000000u,0x3e4ccccdu,0x3e4ccccdu,0x00000000u)));r2.xyz=nativeValue57.xyz;
vec4 nativeValue58=((C_cb9[int(floatBitsToInt(r0).z)+0]).zxyz)*((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy);r4.xyz=nativeValue58.xyz;
vec4 nativeValue59=fma((C_cb9[int(floatBitsToInt(r0).z)+0]).yzxy,(C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz,-((r4).xyzx));r4.xyz=nativeValue59.xyz;
vec4 nativeValue60=vec4(dot(((C_cb9[int(floatBitsToInt(r0).z)+0]).xyzx).xyz,((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx).xyz));r0.w=nativeValue60.w;
vec4 nativeValue61=-((r0).wwww);r4.w=nativeValue61.w;
vec4 nativeValue62=(C_cb9[int(floatBitsToInt(r0).z)+0]).xyzx;r6.xyz=nativeValue62.xyz;
vec4 nativeValue63=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r6.w=nativeValue63.w;
vec4 nativeValue64=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r6).xyzw,(r4).xyzw);r4.xyzw=nativeValue64.xyzw;
vec4 nativeValue65=((r4).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz));r6.xyz=nativeValue65.xyz;
vec4 nativeValue66=fma(-((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy),(r4).zxyz,-((r6).xyzx));r6.xyz=nativeValue66.xyz;
vec4 nativeValue67=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r4).xyzx,(r6).xyzx);r4.xyz=nativeValue67.xyz;
vec4 nativeValue68=fma((r4).wwww,-((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx),(r4).xyzx);r4.xyz=nativeValue68.xyz;
vec4 nativeValue69=((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz));r6.xyz=nativeValue69.xyz;
vec4 nativeValue70=fma(-((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy),(C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz,-((r6).xyzx));r6.xyz=nativeValue70.xyz;
vec4 nativeValue71=vec4(dot((-((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx)).xyz,((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx).xyz));r0.w=nativeValue71.w;
vec4 nativeValue72=-((r0).wwww);r7.w=nativeValue72.w;
vec4 nativeValue73=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx,(r6).xyzx);r7.xyz=nativeValue73.xyz;
vec4 nativeValue74=(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x3f800000u)))*((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzw);r6.xyzw=nativeValue74.xyzw;
vec4 nativeValue75=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r6).xyzw,(r7).xyzw);r6.xyzw=nativeValue75.xyzw;
vec4 nativeValue76=((C_cb9[int(floatBitsToInt(r0).y)+0]).zxyz)*((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy);r7.xyz=nativeValue76.xyz;
vec4 nativeValue77=fma((C_cb9[int(floatBitsToInt(r0).y)+0]).yzxy,(C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz,-((r7).xyzx));r7.xyz=nativeValue77.xyz;
vec4 nativeValue78=vec4(dot(((C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx).xyz,((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx).xyz));r0.w=nativeValue78.w;
vec4 nativeValue79=-((r0).wwww);r7.w=nativeValue79.w;
vec4 nativeValue80=(C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx;r8.xyz=nativeValue80.xyz;
vec4 nativeValue81=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r8.w=nativeValue81.w;
vec4 nativeValue82=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r8).xyzw,(r7).xyzw);r7.xyzw=nativeValue82.xyzw;
vec4 nativeValue83=((r7).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz));r8.xyz=nativeValue83.xyz;
vec4 nativeValue84=fma(-((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy),(r7).zxyz,-((r8).xyzx));r8.xyz=nativeValue84.xyz;
vec4 nativeValue85=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r7).xyzx,(r8).xyzx);r7.xyz=nativeValue85.xyz;
vec4 nativeValue86=fma((r7).wwww,-((C_cb9[int(floatBitsToInt(r0).z)+32]).xxyz),(r7).xxyz);r0.yzw=nativeValue86.yzw;
vec4 nativeValue87=((r0).yyzw)+(-((r4).xxyz));r0.yzw=nativeValue87.yzw;
vec4 nativeValue88=((r5).yzyy)*(-((r6).zxzz));r4.xy=nativeValue88.xy;
vec4 nativeValue89=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r4.z=nativeValue89.z;
vec4 nativeValue90=((r5).zzyz)*(-((r6).yyxy));r7.xz=nativeValue90.xz;
vec4 nativeValue91=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r7.y=nativeValue91.y;
vec4 nativeValue92=((r4).xyzx)+(-((r7).xyzx));r4.xyz=nativeValue92.xyz;
vec4 nativeValue93=vec4(dot(((r5).yzyy).xy,(-((r6).yzyy)).xy));r2.w=nativeValue93.w;
vec4 nativeValue94=-((r2).wwww);r4.w=nativeValue94.w;
vec4 nativeValue95=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r5.xw=nativeValue95.xw;
vec4 nativeValue96=fma((r6).wwww,(r5).xyzw,(r4).xyzw);r4.xyzw=nativeValue96.xyzw;
vec4 nativeValue97=((r4).yzxy)*((r6).zxyz);r5.xyz=nativeValue97.xyz;
vec4 nativeValue98=fma((r6).yzxy,(r4).zxyz,-((r5).xyzx));r5.xyz=nativeValue98.xyz;
vec4 nativeValue99=fma((r6).wwww,(r4).xyzx,(r5).xyzx);r4.xyz=nativeValue99.xyz;
vec4 nativeValue100=fma((r4).wwww,(r6).xyzx,(r4).xyzx);r4.xyz=nativeValue100.xyz;
vec4 nativeValue101=((r0).yzwy)+((r4).xyzx);r4.xyz=nativeValue101.xyz;
vec4 nativeValue102=((r2).zzxy)*(-((r6).yyzx));r0.yzw=nativeValue102.yzw;
vec4 nativeValue103=fma((r2).yzxy,-((r6).zxyz),-((r0).yzwy));r5.xyz=nativeValue103.xyz;
vec4 nativeValue104=vec4(dot(((r2).yzyy).xy,(-((r6).yzyy)).xy));r0.y=nativeValue104.y;
vec4 nativeValue105=-((r0).yyyy);r5.w=nativeValue105.w;
vec4 nativeValue106=((r2).xyzx)*((r6).wwww);r2.xyz=nativeValue106.xyz;
vec4 nativeValue107=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.w=nativeValue107.w;
vec4 nativeValue108=((r2).xyzw)+((r5).xyzw);r2.xyzw=nativeValue108.xyzw;
vec4 nativeValue109=((r2).yyzx)*((r6).zzxy);r0.yzw=nativeValue109.yzw;
vec4 nativeValue110=fma((r6).yyzx,(r2).zzxy,-((r0).yyzw));r0.yzw=nativeValue110.yzw;
vec4 nativeValue111=fma((r6).wwww,(r2).xxyz,(r0).yyzw);r0.yzw=nativeValue111.yzw;
vec4 nativeValue112=fma((r2).wwww,(r6).xyzx,(r0).yzwy);r2.xyz=nativeValue112.xyz;
vec4 nativeValue113=uintBitsToFloat((floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx))<<(floatBitsToUint(uintBitsToFloat(uvec4(0x00000002u,0x00000002u,0x00000002u,0x00000002u)))&uvec4(31u)));r0.y=nativeValue113.y;
vec4 nativeValue114=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint((r0).xxxx)));r0.x=nativeValue114.x;
vec4 nativeValue115=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.w=nativeValue115.w;
uint nativeUavAddress116=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress116<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress116]=(r2).xyzw;
vec4 nativeValue117=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000001u,0x00000002u,0x00000003u)))));r0.yzw=nativeValue117.yzw;
vec4 nativeValue118=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r4.w=nativeValue118.w;
uint nativeUavAddress119=(floatBitsToUint((r0).yyyy)).x;
if(nativeUavAddress119<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress119]=(r4).xyzw;
vec4 nativeValue120=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.x=nativeValue120.x;
uint nativeUavAddress121=(floatBitsToUint((r0).zzzz)).x;
if(nativeUavAddress121<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress121]=(r1).xyzw;
vec4 nativeValue122=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r3.w=nativeValue122.w;
uint nativeUavAddress123=(floatBitsToUint((r0).wwww)).x;
if(nativeUavAddress123<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress123]=(r3).xzww;
}
return;
}

void main(){d2SourceCompute();}
