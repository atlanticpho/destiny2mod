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
vec4 r0,r1,r2,r3,r4,r5,r6,r7,r8,r9;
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
vec4 nativeValue10=((r0).zzzz)+((C_cb0[19]).xxxx);r1.w=nativeValue10.w;
vec4 nativeValue11=((r1).wwww)+((C_cb0[21]).xxxx);r0.z=nativeValue11.z;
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
vec4 nativeValue24=((r0).wwww)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r2.y=nativeValue24.y;
vec4 nativeValue25=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue25.z;
vec4 nativeValue26=vec4(floatBitsToUint((r0).zzzz));r0.w=nativeValue26.w;
vec4 nativeValue27=((r0).wwww)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r2.z=nativeValue27.z;
vec4 nativeValue28=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue28.z;
vec4 nativeValue29=vec4(floatBitsToUint((r0).zzzz));r0.w=nativeValue29.w;
vec4 nativeValue30=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue30.z;
vec4 nativeValue31=vec4(floatBitsToUint((r0).zzzz));r3.x=nativeValue31.x;
vec4 nativeValue32=((r0).wwww)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r2.w=nativeValue32.w;
vec4 nativeValue33=fma((r0).wwww,uintBitsToFloat(uvec4(0x2f12492cu,0x2f12492cu,0x2f12492cu,0x2f12492cu)),uintBitsToFloat(uvec4(0x3edb6da8u,0x3edb6da8u,0x3edb6da8u,0x3edb6da8u)));r0.w=nativeValue33.w;
vec4 nativeValue34=((r2).wwww)*((r2).wwww);r3.y=nativeValue34.y;
vec4 nativeValue35=vec4(dot(((r0).wwww).xy,((r3).yyyy).xy));r0.w=nativeValue35.w;
vec4 nativeValue36=((r0).wwww)+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r2.x=nativeValue36.x;
vec4 nativeValue37=(uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)))+((C_cb10[0]).xxxx);r0.w=nativeValue37.w;
vec4 nativeValue38=intBitsToFloat(sourceFtoi((r0).wwww));r0.w=nativeValue38.w;
vec4 nativeValue39=((r3).xxxx)*(uintBitsToFloat(uvec4(0x2f800000u,0x30490fdau,0x00000000u,0x00000000u)));r3.xy=nativeValue39.xy;
vec4 nativeAngle40=(r3).yyyy;
vec4 nativeValue40=sin(nativeAngle40);r4.x=nativeValue40.x;
vec4 nativeValue41=cos(nativeAngle40);r5.x=nativeValue41.x;
vec4 nativeValue42=((r4).xxxx)*(uintBitsToFloat(uvec4(0x3f800000u,0x00000000u,0x00000000u,0x00000000u)));r4.xyz=nativeValue42.xyz;
vec4 nativeValue43=((C_cb9[int(floatBitsToInt(r0).w)+32]).yyzx)*(-((C_cb9[int(floatBitsToInt(r0).w)+32]).zzxy));r5.yzw=nativeValue43.yzw;
vec4 nativeValue44=fma(-((C_cb9[int(floatBitsToInt(r0).w)+32]).yyzx),(C_cb9[int(floatBitsToInt(r0).w)+32]).zzxy,-((r5).yyzw));r5.yzw=nativeValue44.yzw;
vec4 nativeValue45=vec4(dot((-((C_cb9[int(floatBitsToInt(r0).w)+32]).xyzx)).xyz,((C_cb9[int(floatBitsToInt(r0).w)+32]).xyzx).xyz));r3.y=nativeValue45.y;
vec4 nativeValue46=-((r3).yyyy);r6.w=nativeValue46.w;
vec4 nativeValue47=fma((C_cb9[int(floatBitsToInt(r0).w)+32]).wwww,(C_cb9[int(floatBitsToInt(r0).w)+32]).xyzx,(r5).yzwy);r6.xyz=nativeValue47.xyz;
vec4 nativeValue48=(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x3f800000u)))*((C_cb9[int(floatBitsToInt(r0).w)+32]).xyzw);r7.xyzw=nativeValue48.xyzw;
vec4 nativeValue49=fma((C_cb9[int(floatBitsToInt(r0).w)+32]).wwww,(r7).xyzw,(r6).xyzw);r6.xyzw=nativeValue49.xyzw;
vec4 nativeValue50=((r4).zzxx)*((r6).zxyx);r7.xyzw=nativeValue50.xyzw;
vec4 nativeValue51=fma(-((r4).zzxz),(r6).yyzx,(r7).xxyz);r5.yzw=nativeValue51.yzw;
vec4 nativeValue52=-((r7).wwww);r7.w=nativeValue52.w;
vec4 nativeValue53=fma((r5).xxxx,(r6).xyzx,(r5).yzwy);r7.xyz=nativeValue53.xyz;
vec4 nativeValue54=(r5).xxxx;r4.w=nativeValue54.w;
vec4 nativeValue55=fma((r6).wwww,(r4).xyzw,(r7).xyzw);r4.xyzw=nativeValue55.xyzw;
vec4 nativeValue56=((r4).yzxy)*((C_cb9[int(floatBitsToInt(r0).w)+32]).zxyz);r5.xyz=nativeValue56.xyz;
vec4 nativeValue57=fma((C_cb9[int(floatBitsToInt(r0).w)+32]).yzxy,(r4).zxyz,-((r5).xyzx));r5.xyz=nativeValue57.xyz;
vec4 nativeValue58=vec4(dot(((C_cb9[int(floatBitsToInt(r0).w)+32]).xyzx).xyz,((r4).xyzx).xyz));r3.y=nativeValue58.y;
vec4 nativeValue59=-((r3).yyyy);r6.w=nativeValue59.w;
vec4 nativeValue60=fma((C_cb9[int(floatBitsToInt(r0).w)+32]).wwww,(r4).xyzx,(r5).xyzx);r6.xyz=nativeValue60.xyz;
vec4 nativeValue61=fma((r4).wwww,(C_cb9[int(floatBitsToInt(r0).w)+32]).xyzw,(r6).xyzw);r4.xyzw=nativeValue61.xyzw;
vec4 nativeValue62=((r4).wwww)*(uintBitsToFloat(uvec4(0x00000000u,0x3f266666u,0xbecccccdu,0x00000000u)));r5.xyzw=nativeValue62.xyzw;
vec4 nativeValue63=fma((r4).yxyz,uintBitsToFloat(uvec4(0x3f266666u,0xbf266666u,0x80000000u,0x3f266666u)),(r5).xxyx);r6.xyzw=nativeValue63.xyzw;
vec4 nativeValue64=((r4).zxyz)*((r6).yzxy);r7.xyz=nativeValue64.xyz;
vec4 nativeValue65=fma((r4).yzxy,(r6).zxyz,-((r7).xyzx));r7.xyz=nativeValue65.xyz;
vec4 nativeValue66=fma((r4).wwww,(r6).xyzx,(r7).xyzx);r6.xyz=nativeValue66.xyz;
vec4 nativeValue67=fma((r6).wwww,(r4).xyzx,(r6).xyzx);r6.xyz=nativeValue67.xyz;
vec4 nativeValue68=((r6).xyzx)+((C_cb9[int(floatBitsToInt(r0).w)+0]).xyzx);r6.xyz=nativeValue68.xyz;
vec4 nativeValue69=fma((r4).zzyx,uintBitsToFloat(uvec4(0x80000000u,0xbecccccdu,0x3ecccccdu,0xbecccccdu)),(r5).zwww);r5.xyzw=nativeValue69.xyzw;
vec4 nativeValue70=((r4).zxyz)*((r5).yzxy);r7.xyz=nativeValue70.xyz;
vec4 nativeValue71=fma((r4).yzxy,(r5).zxyz,-((r7).xyzx));r7.xyz=nativeValue71.xyz;
vec4 nativeValue72=fma((r4).wwww,(r5).xyzx,(r7).xyzx);r5.xyz=nativeValue72.xyz;
vec4 nativeValue73=fma((r5).wwww,(r4).xyzx,(r5).xyzx);r5.xyz=nativeValue73.xyz;
vec4 nativeValue74=((r5).xyzx)+((r6).xyzx);r5.xyz=nativeValue74.xyz;
vec4 nativeValue75=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue75.z;
vec4 nativeValue76=vec4(floatBitsToUint((r0).zzzz));r0.w=nativeValue76.w;
vec4 nativeValue77=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue77.z;
vec4 nativeValue78=vec4(floatBitsToUint((r0).zzzz));r0.z=nativeValue78.z;
vec4 nativeValue79=((r0).zzzw)*(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x2f860a96u,0x30c90fdbu)));r0.zw=nativeValue79.zw;
vec4 nativeAngle80=(r0).zzzz;
vec4 nativeValue80=sin(nativeAngle80);r6.x=nativeValue80.x;
vec4 nativeValue81=cos(nativeAngle80);r7.x=nativeValue81.x;
vec4 nativeAngle82=(r0).wwww;
vec4 nativeValue82=sin(nativeAngle82);r8.x=nativeValue82.x;
vec4 nativeValue83=cos(nativeAngle82);r9.x=nativeValue83.x;
vec4 nativeValue84=((r6).xxxx)*((r8).xxxx);r7.y=nativeValue84.y;
vec4 nativeValue85=((r6).xxxx)*((r9).xxxx);r7.z=nativeValue85.z;
vec4 nativeValue86=((r2).yyyy)*((r7).xyzx);r6.xyz=nativeValue86.xyz;
vec4 nativeValue87=((C_cb9[int(floatBitsToInt(r0).y)+0]).zxyz)*((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy);r7.xyz=nativeValue87.xyz;
vec4 nativeValue88=fma((C_cb9[int(floatBitsToInt(r0).y)+0]).yzxy,(C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz,-((r7).xyzx));r7.xyz=nativeValue88.xyz;
vec4 nativeValue89=vec4(dot(((C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx).xyz,((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx).xyz));r0.z=nativeValue89.z;
vec4 nativeValue90=-((r0).zzzz);r7.w=nativeValue90.w;
vec4 nativeValue91=(C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx;r8.xyz=nativeValue91.xyz;
vec4 nativeValue92=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r8.w=nativeValue92.w;
vec4 nativeValue93=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r8).xyzw,(r7).xyzw);r7.xyzw=nativeValue93.xyzw;
vec4 nativeValue94=((r7).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz));r8.xyz=nativeValue94.xyz;
vec4 nativeValue95=fma(-((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy),(r7).zxyz,-((r8).xyzx));r8.xyz=nativeValue95.xyz;
vec4 nativeValue96=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r7).xyzx,(r8).xyzx);r7.xyz=nativeValue96.xyz;
vec4 nativeValue97=fma((r7).wwww,-((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx),(r7).xyzx);r7.xyz=nativeValue97.xyz;
vec4 nativeValue98=((r4).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz));r8.xyz=nativeValue98.xyz;
vec4 nativeValue99=fma(-((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy),(r4).zxyz,-((r8).xyzx));r8.xyz=nativeValue99.xyz;
vec4 nativeValue100=vec4(dot((-((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx)).xyz,((r4).xyzx).xyz));r0.z=nativeValue100.z;
vec4 nativeValue101=-((r0).zzzz);r9.w=nativeValue101.w;
vec4 nativeValue102=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r4).xyzx,(r8).xyzx);r9.xyz=nativeValue102.xyz;
vec4 nativeValue103=(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x3f800000u)))*((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzw);r8.xyzw=nativeValue103.xyzw;
vec4 nativeValue104=fma((r4).wwww,(r8).xyzw,(r9).xyzw);r4.xyzw=nativeValue104.xyzw;
vec4 nativeValue105=((r5).zxyz)*((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy);r8.xyz=nativeValue105.xyz;
vec4 nativeValue106=fma((r5).yzxy,(C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz,-((r8).xyzx));r8.xyz=nativeValue106.xyz;
vec4 nativeValue107=vec4(dot(((r5).xyzx).xyz,((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx).xyz));r0.z=nativeValue107.z;
vec4 nativeValue108=-((r0).zzzz);r8.w=nativeValue108.w;
vec4 nativeValue109=((r5).xyzx)*((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww);r5.xyz=nativeValue109.xyz;
vec4 nativeValue110=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r5.w=nativeValue110.w;
vec4 nativeValue111=((r5).xyzw)+((r8).xyzw);r5.xyzw=nativeValue111.xyzw;
vec4 nativeValue112=((r5).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz));r8.xyz=nativeValue112.xyz;
vec4 nativeValue113=fma(-((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy),(r5).zxyz,-((r8).xyzx));r8.xyz=nativeValue113.xyz;
vec4 nativeValue114=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r5).xyzx,(r8).xyzx);r5.xyz=nativeValue114.xyz;
vec4 nativeValue115=fma((r5).wwww,-((C_cb9[int(floatBitsToInt(r0).y)+32]).xxyz),(r5).xxyz);r0.yzw=nativeValue115.yzw;
vec4 nativeValue116=((r0).yzwy)+(-((r7).xyzx));r5.xyz=nativeValue116.xyz;
vec4 nativeValue117=(-((r4).yyzx))*((r6).zzxy);r0.yzw=nativeValue117.yzw;
vec4 nativeValue118=fma((r6).yzxy,-((r4).zxyz),-((r0).yzwy));r7.xyz=nativeValue118.xyz;
vec4 nativeValue119=vec4(dot(((r6).xyzx).xyz,(-((r4).xyzx)).xyz));r0.y=nativeValue119.y;
vec4 nativeValue120=-((r0).yyyy);r7.w=nativeValue120.w;
vec4 nativeValue121=((r6).xyzx)*((r4).wwww);r6.xyz=nativeValue121.xyz;
vec4 nativeValue122=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r6.w=nativeValue122.w;
vec4 nativeValue123=((r6).xyzw)+((r7).xyzw);r6.xyzw=nativeValue123.xyzw;
vec4 nativeValue124=((r4).zzxy)*((r6).yyzx);r0.yzw=nativeValue124.yzw;
vec4 nativeValue125=fma((r4).yyzx,(r6).zzxy,-((r0).yyzw));r0.yzw=nativeValue125.yzw;
vec4 nativeValue126=fma((r4).wwww,(r6).xxyz,(r0).yyzw);r0.yzw=nativeValue126.yzw;
vec4 nativeValue127=fma((r6).wwww,(r4).xyzx,(r0).yzwy);r4.xyz=nativeValue127.xyz;
vec4 nativeValue128=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000005u,0x00000005u,0x00000005u,0x00000005u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).xxxx));r0.x=nativeValue128.x;
vec4 nativeValue129=uintBitsToFloat(uvec4(0x47c35000u,0x47c35000u,0x47c35000u,0x47c35000u));r4.w=nativeValue129.w;
uint nativeUavAddress130=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress130<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress130]=(r4).xyzw;
vec4 nativeValue131=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r4.xyzw=nativeValue131.xyzw;
vec4 nativeValue132=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r5.w=nativeValue132.w;
uint nativeUavAddress133=(floatBitsToUint((r4).xxxx)).x;
if(nativeUavAddress133<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress133]=(r5).xyzw;
vec4 nativeValue134=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.xyz=nativeValue134.xyz;
uint nativeUavAddress135=(floatBitsToUint((r4).yyyy)).x;
if(nativeUavAddress135<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress135]=(r1).xyzw;
uint nativeUavAddress136=(floatBitsToUint((r4).zzzz)).x;
if(nativeUavAddress136<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress136]=(r2).xyzw;
vec4 nativeValue137=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r3.z=nativeValue137.z;
uint nativeUavAddress138=(floatBitsToUint((r4).wwww)).x;
if(nativeUavAddress138<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress138]=(r3).xzzz;
}
return;
}

void main(){d2SourceCompute();}
