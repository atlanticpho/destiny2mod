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
vec4 nativeValue28=((r2).xxxx)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r2.x=nativeValue28.x;
vec4 nativeValue29=uintBitsToFloat(floatBitsToUint((r0).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.w=nativeValue29.w;
vec4 nativeValue30=vec4(floatBitsToUint((r0).wwww));r3.x=nativeValue30.x;
vec4 nativeValue31=uintBitsToFloat(floatBitsToUint((r0).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.w=nativeValue31.w;
vec4 nativeValue32=vec4(floatBitsToUint((r0).wwww));r3.y=nativeValue32.y;
vec4 nativeValue33=fma((r3).xxxx,uintBitsToFloat(uvec4(0x2fa70d06u,0x2e44ec63u,0x30322984u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0x3ea812e0u,0xbfe45309u,0x00000000u)));r4.xyz=nativeValue33.xyz;
vec4 nativeValue34=uintBitsToFloat(uvec4(greaterThanEqual((r3).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x4e970a3du,0x4f50a3d7u,0x4f800000u))))*0xffffffffu);r5.xyzw=nativeValue34.xyzw;
vec4 nativeValue35=uintBitsToFloat((floatBitsToUint((r5).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r5.xyzw=nativeValue35.xyzw;
vec4 nativeValue36=((r5).yzwy)+((r5).xyzx);r5.xyz=nativeValue36.xyz;
vec4 nativeValue37=((r5).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r5.xyz=nativeValue37.xyz;
vec4 nativeValue38=((r5).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r5.xyz=nativeValue38.xyz;
vec4 nativeValue39=fract((r5).xyzx);r5.xyz=nativeValue39.xyz;
vec4 nativeValue40=((r4).xyzx)*((r5).xyzx);r4.xyz=nativeValue40.xyz;
vec4 nativeValue41=((r4).xxxy)+((r4).xxxy);r3.zw=nativeValue41.zw;
vec4 nativeValue42=((r3).wwww)+((r3).zzzz);r3.z=nativeValue42.z;
vec4 nativeValue43=sourceSat(fma((r4).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r3).zzzz));r3.z=nativeValue43.z;
vec4 nativeValue44=fma((r3).zzzz,uintBitsToFloat(uvec4(0xc2200000u,0xc2200000u,0xc2200000u,0xc2200000u)),uintBitsToFloat(uvec4(0x42dc0000u,0x42dc0000u,0x42dc0000u,0x42dc0000u)));r3.z=nativeValue44.z;
vec4 nativeValue45=((r3).zzzz)*(uintBitsToFloat(uvec4(0x3c8ef998u,0x3c8ef998u,0x3c8ef998u,0x3c8ef998u)));r3.z=nativeValue45.z;
vec4 nativeValue46=((r3).xxyx)*(uintBitsToFloat(uvec4(0x00000000u,0x2f800000u,0x2f800000u,0x00000000u)));r2.yz=nativeValue46.yz;
vec4 nativeValue47=fma((r3).yyyy,uintBitsToFloat(uvec4(0x2cf5c28eu,0x2cf5c28eu,0x2cf5c28eu,0x2cf5c28eu)),uintBitsToFloat(uvec4(0x3d4ccccdu,0x3d4ccccdu,0x3d4ccccdu,0x3d4ccccdu)));r3.y=nativeValue47.y;
vec4 nativeValue48=fma((r3).xxxx,uintBitsToFloat(uvec4(0x2fd47ae1u,0x2eb4f723u,0x300f0f0fu,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0x3ea73d19u,0xbf9e1e1du,0x00000000u)));r4.xyz=nativeValue48.xyz;
vec4 nativeValue49=uintBitsToFloat(uvec4(greaterThanEqual((r3).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x4e800000u,0x4f547ae1u,0x4f800000u))))*0xffffffffu);r5.xyzw=nativeValue49.xyzw;
vec4 nativeValue50=uintBitsToFloat((floatBitsToUint((r5).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r5.xyzw=nativeValue50.xyzw;
vec4 nativeValue51=((r5).yzwy)+((r5).xyzx);r5.xyz=nativeValue51.xyz;
vec4 nativeValue52=((r5).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r5.xyz=nativeValue52.xyz;
vec4 nativeValue53=((r5).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r5.xyz=nativeValue53.xyz;
vec4 nativeValue54=fract((r5).xyzx);r5.xyz=nativeValue54.xyz;
vec4 nativeValue55=((r4).xyzx)*((r5).xyzx);r4.xyz=nativeValue55.xyz;
vec4 nativeValue56=((r4).xxxy)+((r4).xxxy);r3.xw=nativeValue56.xw;
vec4 nativeValue57=((r3).wwww)+((r3).xxxx);r3.x=nativeValue57.x;
vec4 nativeValue58=sourceSat(fma((r4).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r3).xxxx));r3.x=nativeValue58.x;
vec4 nativeValue59=((r3).xxxx)+(uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)));r1.w=nativeValue59.w;
vec4 nativeValue60=uintBitsToFloat(floatBitsToUint((r0).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.w=nativeValue60.w;
vec4 nativeValue61=vec4(floatBitsToUint((r0).wwww));r0.w=nativeValue61.w;
vec4 nativeValue62=((r0).wwww)*(uintBitsToFloat(uvec4(0x30c90fdbu,0x30c90fdbu,0x30c90fdbu,0x30c90fdbu)));r0.w=nativeValue62.w;
vec4 nativeAngle63=(r0).wwww;
vec4 nativeValue63=sin(nativeAngle63);r3.x=nativeValue63.x;
vec4 nativeValue64=cos(nativeAngle63);r4.x=nativeValue64.x;
vec4 nativeValue65=((r3).yyyy)*((r3).xxxx);r5.y=nativeValue65.y;
vec4 nativeValue66=((r3).yyyy)*((r4).xxxx);r5.z=nativeValue66.z;
vec4 nativeAngle67=(r3).zzzz;
vec4 nativeValue67=sin(nativeAngle67);r3.x=nativeValue67.x;
vec4 nativeValue68=cos(nativeAngle67);r4.x=nativeValue68.x;
vec4 nativeValue69=vec4(dot(((r5).yzyy).xy,((r5).yzyy).xy));r0.w=nativeValue69.w;
vec4 nativeValue70=sqrt((r0).wwww);r0.w=nativeValue70.w;
vec4 nativeValue71=sourceMax((r0).wwww,uintBitsToFloat(uvec4(0x38d1b717u,0x38d1b717u,0x38d1b717u,0x38d1b717u)));r0.w=nativeValue71.w;
vec4 nativeValue72=((r5).yyzy)/((r0).wwww);r3.yz=nativeValue72.yz;
vec4 nativeValue73=((r3).xxxx)*((r3).yyzy);r4.yz=nativeValue73.yz;
vec4 nativeValue74=((r4).xyzx)*(uintBitsToFloat(uvec4(0x3dcccccdu,0x3dcccccdu,0x3dcccccdu,0x00000000u)));r3.xyz=nativeValue74.xyz;
vec4 nativeValue75=((C_cb9[int(floatBitsToInt(r0).z)+0]).zxyz)*((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy);r4.xyz=nativeValue75.xyz;
vec4 nativeValue76=fma((C_cb9[int(floatBitsToInt(r0).z)+0]).yzxy,(C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz,-((r4).xyzx));r4.xyz=nativeValue76.xyz;
vec4 nativeValue77=vec4(dot(((C_cb9[int(floatBitsToInt(r0).z)+0]).xyzx).xyz,((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx).xyz));r0.w=nativeValue77.w;
vec4 nativeValue78=-((r0).wwww);r4.w=nativeValue78.w;
vec4 nativeValue79=(C_cb9[int(floatBitsToInt(r0).z)+0]).xyzx;r6.xyz=nativeValue79.xyz;
vec4 nativeValue80=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r6.w=nativeValue80.w;
vec4 nativeValue81=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r6).xyzw,(r4).xyzw);r4.xyzw=nativeValue81.xyzw;
vec4 nativeValue82=((r4).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz));r6.xyz=nativeValue82.xyz;
vec4 nativeValue83=fma(-((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy),(r4).zxyz,-((r6).xyzx));r6.xyz=nativeValue83.xyz;
vec4 nativeValue84=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r4).xyzx,(r6).xyzx);r4.xyz=nativeValue84.xyz;
vec4 nativeValue85=fma((r4).wwww,-((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx),(r4).xyzx);r4.xyz=nativeValue85.xyz;
vec4 nativeValue86=((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz));r6.xyz=nativeValue86.xyz;
vec4 nativeValue87=fma(-((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy),(C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz,-((r6).xyzx));r6.xyz=nativeValue87.xyz;
vec4 nativeValue88=vec4(dot((-((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx)).xyz,((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx).xyz));r0.w=nativeValue88.w;
vec4 nativeValue89=-((r0).wwww);r7.w=nativeValue89.w;
vec4 nativeValue90=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx,(r6).xyzx);r7.xyz=nativeValue90.xyz;
vec4 nativeValue91=(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x3f800000u)))*((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzw);r6.xyzw=nativeValue91.xyzw;
vec4 nativeValue92=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r6).xyzw,(r7).xyzw);r6.xyzw=nativeValue92.xyzw;
vec4 nativeValue93=((C_cb9[int(floatBitsToInt(r0).y)+0]).zxyz)*((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy);r7.xyz=nativeValue93.xyz;
vec4 nativeValue94=fma((C_cb9[int(floatBitsToInt(r0).y)+0]).yzxy,(C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz,-((r7).xyzx));r7.xyz=nativeValue94.xyz;
vec4 nativeValue95=vec4(dot(((C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx).xyz,((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx).xyz));r0.w=nativeValue95.w;
vec4 nativeValue96=-((r0).wwww);r7.w=nativeValue96.w;
vec4 nativeValue97=(C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx;r8.xyz=nativeValue97.xyz;
vec4 nativeValue98=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r8.w=nativeValue98.w;
vec4 nativeValue99=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r8).xyzw,(r7).xyzw);r7.xyzw=nativeValue99.xyzw;
vec4 nativeValue100=((r7).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz));r8.xyz=nativeValue100.xyz;
vec4 nativeValue101=fma(-((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy),(r7).zxyz,-((r8).xyzx));r8.xyz=nativeValue101.xyz;
vec4 nativeValue102=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r7).xyzx,(r8).xyzx);r7.xyz=nativeValue102.xyz;
vec4 nativeValue103=fma((r7).wwww,-((C_cb9[int(floatBitsToInt(r0).z)+32]).xxyz),(r7).xxyz);r0.yzw=nativeValue103.yzw;
vec4 nativeValue104=((r0).yyzw)+(-((r4).xxyz));r0.yzw=nativeValue104.yzw;
vec4 nativeValue105=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r5.xw=nativeValue105.xw;
vec4 nativeValue106=((r5).zwyz)*(-((r6).yzxy));r4.xyz=nativeValue106.xyz;
vec4 nativeValue107=fma((r5).yzwy,-((r6).zxyz),-((r4).xyzx));r4.xyz=nativeValue107.xyz;
vec4 nativeValue108=vec4(dot(((r5).yzyy).xy,(-((r6).yzyy)).xy));r3.w=nativeValue108.w;
vec4 nativeValue109=-((r3).wwww);r4.w=nativeValue109.w;
vec4 nativeValue110=fma((r6).wwww,(r5).xyzw,(r4).xyzw);r4.xyzw=nativeValue110.xyzw;
vec4 nativeValue111=((r4).yzxy)*((r6).zxyz);r5.xyz=nativeValue111.xyz;
vec4 nativeValue112=fma((r6).yzxy,(r4).zxyz,-((r5).xyzx));r5.xyz=nativeValue112.xyz;
vec4 nativeValue113=fma((r6).wwww,(r4).xyzx,(r5).xyzx);r4.xyz=nativeValue113.xyz;
vec4 nativeValue114=fma((r4).wwww,(r6).xyzx,(r4).xyzx);r4.xyz=nativeValue114.xyz;
vec4 nativeValue115=((r0).yzwy)+((r4).xyzx);r4.xyz=nativeValue115.xyz;
vec4 nativeValue116=((r3).zzxy)*(-((r6).yyzx));r0.yzw=nativeValue116.yzw;
vec4 nativeValue117=fma((r3).yzxy,-((r6).zxyz),-((r0).yzwy));r5.xyz=nativeValue117.xyz;
vec4 nativeValue118=vec4(dot(((r3).xyzx).xyz,(-((r6).xyzx)).xyz));r0.y=nativeValue118.y;
vec4 nativeValue119=-((r0).yyyy);r5.w=nativeValue119.w;
vec4 nativeValue120=((r3).xyzx)*((r6).wwww);r3.xyz=nativeValue120.xyz;
vec4 nativeValue121=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r3.w=nativeValue121.w;
vec4 nativeValue122=((r3).xyzw)+((r5).xyzw);r3.xyzw=nativeValue122.xyzw;
vec4 nativeValue123=((r3).yyzx)*((r6).zzxy);r0.yzw=nativeValue123.yzw;
vec4 nativeValue124=fma((r6).yyzx,(r3).zzxy,-((r0).yyzw));r0.yzw=nativeValue124.yzw;
vec4 nativeValue125=fma((r6).wwww,(r3).xxyz,(r0).yyzw);r0.yzw=nativeValue125.yzw;
vec4 nativeValue126=fma((r3).wwww,(r6).xyzx,(r0).yzwy);r3.xyz=nativeValue126.xyz;
vec4 nativeValue127=uintBitsToFloat((floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx))<<(floatBitsToUint(uintBitsToFloat(uvec4(0x00000002u,0x00000002u,0x00000002u,0x00000002u)))&uvec4(31u)));r0.y=nativeValue127.y;
vec4 nativeValue128=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint((r0).xxxx)));r0.x=nativeValue128.x;
vec4 nativeValue129=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r3.w=nativeValue129.w;
uint nativeUavAddress130=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress130<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress130]=(r3).xyzw;
vec4 nativeValue131=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000001u,0x00000002u,0x00000003u)))));r0.yzw=nativeValue131.yzw;
vec4 nativeValue132=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r4.w=nativeValue132.w;
uint nativeUavAddress133=(floatBitsToUint((r0).yyyy)).x;
if(nativeUavAddress133<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress133]=(r4).xyzw;
vec4 nativeValue134=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.xz=nativeValue134.xz;
uint nativeUavAddress135=(floatBitsToUint((r0).zzzz)).x;
if(nativeUavAddress135<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress135]=(r1).xyzw;
vec4 nativeValue136=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.w=nativeValue136.w;
uint nativeUavAddress137=(floatBitsToUint((r0).wwww)).x;
if(nativeUavAddress137<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress137]=(r2).xyzw;
}
return;
}

void main(){d2SourceCompute();}
