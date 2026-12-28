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
vec4 r0,r1,r2,r3,r4,r5,r6,r7,r8,r9,r10;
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
vec4 nativeValue14=((r0).wwww)+((C_cb0[19]).xxxx);r1.x=nativeValue14.x;
vec4 nativeValue15=((r1).xxxx)+((C_cb0[21]).xxxx);r0.w=nativeValue15.w;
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
vec4 nativeValue28=((r2).xxxx)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r1.z=nativeValue28.z;
vec4 nativeValue29=uintBitsToFloat(floatBitsToUint((r0).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.w=nativeValue29.w;
vec4 nativeValue30=vec4(floatBitsToUint((r0).wwww));r2.x=nativeValue30.x;
vec4 nativeValue31=((r2).xxxx)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r1.w=nativeValue31.w;
vec4 nativeValue32=uintBitsToFloat(floatBitsToUint((r0).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.w=nativeValue32.w;
vec4 nativeValue33=vec4(floatBitsToUint((r0).wwww));r2.x=nativeValue33.x;
vec4 nativeValue34=((r2).xxxx)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r2.x=nativeValue34.x;
vec4 nativeValue35=uintBitsToFloat(floatBitsToUint((r0).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.w=nativeValue35.w;
vec4 nativeValue36=vec4(floatBitsToUint((r0).wwww));r3.x=nativeValue36.x;
vec4 nativeValue37=uintBitsToFloat(floatBitsToUint((r0).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.w=nativeValue37.w;
vec4 nativeValue38=vec4(floatBitsToUint((r0).wwww));r3.y=nativeValue38.y;
vec4 nativeValue39=((r3).xxyx)*(uintBitsToFloat(uvec4(0x00000000u,0x2f800000u,0x2f800000u,0x00000000u)));r2.yz=nativeValue39.yz;
vec4 nativeValue40=uintBitsToFloat(floatBitsToUint((r0).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.w=nativeValue40.w;
vec4 nativeValue41=vec4(floatBitsToUint((r0).wwww));r3.y=nativeValue41.y;
vec4 nativeValue42=((r3).yyyy)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r2.w=nativeValue42.w;
vec4 nativeValue43=uintBitsToFloat(floatBitsToUint((r0).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.w=nativeValue43.w;
vec4 nativeValue44=vec4(floatBitsToUint((r0).wwww));r3.y=nativeValue44.y;
vec4 nativeValue45=uintBitsToFloat(floatBitsToUint((r0).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.w=nativeValue45.w;
vec4 nativeValue46=vec4(floatBitsToUint((r0).wwww));r3.z=nativeValue46.z;
vec4 nativeValue47=fma((r3).xxxx,uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)),uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.y=nativeValue47.y;
vec4 nativeValue48=((r3).yzyy)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x00000000u,0x00000000u)));r4.xy=nativeValue48.xy;
vec4 nativeValue49=fma((r3).yyyy,uintBitsToFloat(uvec4(0x2e97b41cu,0x00000000u,0x3066969au,0x2e3def85u)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0xbf985ec4u,0x3f50841fu)));r3.xzw=nativeValue49.xzw;
vec4 nativeValue50=uintBitsToFloat(uvec4(greaterThanEqual((r3).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x4eb851ecu,0x4f162fcfu,0x4f800000u))))*0xffffffffu);r5.xyzw=nativeValue50.xyzw;
vec4 nativeValue51=uintBitsToFloat((floatBitsToUint((r5).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r5.xyzw=nativeValue51.xyzw;
vec4 nativeValue52=((r5).yzwy)+((r5).xyzx);r5.xyz=nativeValue52.xyz;
vec4 nativeValue53=((r5).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r5.xyz=nativeValue53.xyz;
vec4 nativeValue54=((r5).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r5.xyz=nativeValue54.xyz;
vec4 nativeValue55=fract((r5).xyzx);r5.xyz=nativeValue55.xyz;
vec4 nativeValue56=((r3).xzwx)*((r5).xyzx);r3.xyz=nativeValue56.xyz;
vec4 nativeValue57=((r3).xyxx)+((r3).xyxx);r3.xy=nativeValue57.xy;
vec4 nativeValue58=((r3).yyyy)+((r3).xxxx);r3.x=nativeValue58.x;
vec4 nativeValue59=sourceSat(fma((r3).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r3).xxxx));r3.x=nativeValue59.x;
vec4 nativeValue60=fma((r3).xxxx,uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0xbf000000u,0xbf000000u)),uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)));r3.z=nativeValue60.z;
vec4 nativeValue61=uintBitsToFloat(floatBitsToUint((r0).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.w=nativeValue61.w;
vec4 nativeValue62=vec4(floatBitsToUint((r0).wwww));r5.x=nativeValue62.x;
vec4 nativeValue63=fma((r5).xxxx,uintBitsToFloat(uvec4(0x2fc00000u,0x2fc00000u,0x2fc00000u,0x2fc00000u)),uintBitsToFloat(uvec4(0xbf400000u,0xbf400000u,0xbf400000u,0xbf400000u)));r5.y=nativeValue63.y;
vec4 nativeValue64=uintBitsToFloat(floatBitsToUint((r0).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.w=nativeValue64.w;
vec4 nativeValue65=vec4(floatBitsToUint((r0).wwww));r6.x=nativeValue65.x;
vec4 nativeValue66=((r6).xxxx)*(uintBitsToFloat(uvec4(0x30c90fdbu,0x30c90fdbu,0x30c90fdbu,0x30c90fdbu)));r6.x=nativeValue66.x;
vec4 nativeValue67=uintBitsToFloat(floatBitsToUint((r0).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.w=nativeValue67.w;
vec4 nativeValue68=vec4(floatBitsToUint((r0).wwww));r0.w=nativeValue68.w;
vec4 nativeValue69=((r0).wwww)*(uintBitsToFloat(uvec4(0x30490fdcu,0x30490fdcu,0x30490fdcu,0x30490fdcu)));r0.w=nativeValue69.w;
vec4 nativeAngle70=(r0).wwww;
vec4 nativeValue70=sin(nativeAngle70);r7.x=nativeValue70.x;
vec4 nativeValue71=cos(nativeAngle70);r8.x=nativeValue71.x;
vec4 nativeAngle72=(r6).xxxx;
vec4 nativeValue72=sin(nativeAngle72);r6.x=nativeValue72.x;
vec4 nativeValue73=cos(nativeAngle72);r9.x=nativeValue73.x;
vec4 nativeValue74=((r7).xxxx)*((r6).xxxx);r8.y=nativeValue74.y;
vec4 nativeValue75=((r7).xxxx)*((r9).xxxx);r8.z=nativeValue75.z;
vec4 nativeValue76=((r8).xyzx)+((r8).xyzx);r6.xyz=nativeValue76.xyz;
vec4 nativeValue77=((C_cb9[int(floatBitsToInt(r0).z)+0]).zxyz)*((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy);r7.xyz=nativeValue77.xyz;
vec4 nativeValue78=fma((C_cb9[int(floatBitsToInt(r0).z)+0]).yzxy,(C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz,-((r7).xyzx));r7.xyz=nativeValue78.xyz;
vec4 nativeValue79=vec4(dot(((C_cb9[int(floatBitsToInt(r0).z)+0]).xyzx).xyz,((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx).xyz));r0.w=nativeValue79.w;
vec4 nativeValue80=-((r0).wwww);r7.w=nativeValue80.w;
vec4 nativeValue81=(C_cb9[int(floatBitsToInt(r0).z)+0]).xyzx;r8.xyz=nativeValue81.xyz;
vec4 nativeValue82=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r8.w=nativeValue82.w;
vec4 nativeValue83=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r8).xyzw,(r7).xyzw);r7.xyzw=nativeValue83.xyzw;
vec4 nativeValue84=((r7).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz));r8.xyz=nativeValue84.xyz;
vec4 nativeValue85=fma(-((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy),(r7).zxyz,-((r8).xyzx));r8.xyz=nativeValue85.xyz;
vec4 nativeValue86=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r7).xyzx,(r8).xyzx);r7.xyz=nativeValue86.xyz;
vec4 nativeValue87=fma((r7).wwww,-((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx),(r7).xyzx);r7.xyz=nativeValue87.xyz;
vec4 nativeValue88=((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz));r8.xyz=nativeValue88.xyz;
vec4 nativeValue89=fma(-((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy),(C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz,-((r8).xyzx));r8.xyz=nativeValue89.xyz;
vec4 nativeValue90=vec4(dot((-((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx)).xyz,((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx).xyz));r0.w=nativeValue90.w;
vec4 nativeValue91=-((r0).wwww);r9.w=nativeValue91.w;
vec4 nativeValue92=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx,(r8).xyzx);r9.xyz=nativeValue92.xyz;
vec4 nativeValue93=(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x3f800000u)))*((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzw);r8.xyzw=nativeValue93.xyzw;
vec4 nativeValue94=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r8).xyzw,(r9).xyzw);r8.xyzw=nativeValue94.xyzw;
vec4 nativeValue95=((C_cb9[int(floatBitsToInt(r0).y)+0]).zxyz)*((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy);r9.xyz=nativeValue95.xyz;
vec4 nativeValue96=fma((C_cb9[int(floatBitsToInt(r0).y)+0]).yzxy,(C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz,-((r9).xyzx));r9.xyz=nativeValue96.xyz;
vec4 nativeValue97=vec4(dot(((C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx).xyz,((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx).xyz));r0.w=nativeValue97.w;
vec4 nativeValue98=-((r0).wwww);r9.w=nativeValue98.w;
vec4 nativeValue99=(C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx;r10.xyz=nativeValue99.xyz;
vec4 nativeValue100=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r10.w=nativeValue100.w;
vec4 nativeValue101=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r10).xyzw,(r9).xyzw);r9.xyzw=nativeValue101.xyzw;
vec4 nativeValue102=((r9).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz));r10.xyz=nativeValue102.xyz;
vec4 nativeValue103=fma(-((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy),(r9).zxyz,-((r10).xyzx));r10.xyz=nativeValue103.xyz;
vec4 nativeValue104=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r9).xyzx,(r10).xyzx);r9.xyz=nativeValue104.xyz;
vec4 nativeValue105=fma((r9).wwww,-((C_cb9[int(floatBitsToInt(r0).z)+32]).xxyz),(r9).xxyz);r0.yzw=nativeValue105.yzw;
vec4 nativeValue106=((r0).yyzw)+(-((r7).xxyz));r0.yzw=nativeValue106.yzw;
vec4 nativeValue107=((r5).yyyy)*(-((r8).zzzy));r7.xw=nativeValue107.xw;
vec4 nativeValue108=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r7.yz=nativeValue108.yz;
vec4 nativeValue109=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r5.xzw=nativeValue109.xzw;
vec4 nativeValue110=fma(-((r5).wwyw),-((r8).yzxy),(r7).xyzx);r9.xyz=nativeValue110.xyz;
vec4 nativeValue111=-((r7).wwww);r9.w=nativeValue111.w;
vec4 nativeValue112=fma((r8).wwww,(r5).xyzw,(r9).xyzw);r5.xyzw=nativeValue112.xyzw;
vec4 nativeValue113=((r5).yzxy)*((r8).zxyz);r7.xyz=nativeValue113.xyz;
vec4 nativeValue114=fma((r8).yzxy,(r5).zxyz,-((r7).xyzx));r7.xyz=nativeValue114.xyz;
vec4 nativeValue115=fma((r8).wwww,(r5).xyzx,(r7).xyzx);r5.xyz=nativeValue115.xyz;
vec4 nativeValue116=fma((r5).wwww,(r8).xyzx,(r5).xyzx);r5.xyz=nativeValue116.xyz;
vec4 nativeValue117=((r0).yzwy)+((r5).xyzx);r5.xyz=nativeValue117.xyz;
vec4 nativeValue118=((r6).zzxy)*(-((r8).yyzx));r0.yzw=nativeValue118.yzw;
vec4 nativeValue119=fma((r6).yzxy,-((r8).zxyz),-((r0).yzwy));r7.xyz=nativeValue119.xyz;
vec4 nativeValue120=vec4(dot(((r6).xyzx).xyz,(-((r8).xyzx)).xyz));r0.y=nativeValue120.y;
vec4 nativeValue121=-((r0).yyyy);r7.w=nativeValue121.w;
vec4 nativeValue122=((r6).xyzx)*((r8).wwww);r6.xyz=nativeValue122.xyz;
vec4 nativeValue123=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r6.w=nativeValue123.w;
vec4 nativeValue124=((r6).xyzw)+((r7).xyzw);r6.xyzw=nativeValue124.xyzw;
vec4 nativeValue125=((r6).yyzx)*((r8).zzxy);r0.yzw=nativeValue125.yzw;
vec4 nativeValue126=fma((r8).yyzx,(r6).zzxy,-((r0).yyzw));r0.yzw=nativeValue126.yzw;
vec4 nativeValue127=fma((r8).wwww,(r6).xxyz,(r0).yyzw);r0.yzw=nativeValue127.yzw;
vec4 nativeValue128=fma((r6).wwww,(r8).xyzx,(r0).yzwy);r6.xyz=nativeValue128.xyz;
vec4 nativeValue129=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000006u,0x00000006u,0x00000006u,0x00000006u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).xxxx));r0.x=nativeValue129.x;
vec4 nativeValue130=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r6.w=nativeValue130.w;
uint nativeUavAddress131=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress131<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress131]=(r6).xyzw;
vec4 nativeValue132=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r6.xyzw=nativeValue132.xyzw;
vec4 nativeValue133=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r5.w=nativeValue133.w;
uint nativeUavAddress134=(floatBitsToUint((r6).xxxx)).x;
if(nativeUavAddress134<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress134]=(r5).xyzw;
vec4 nativeValue135=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r3.xyw=nativeValue135.xyw;
uint nativeUavAddress136=(floatBitsToUint((r6).yyyy)).x;
if(nativeUavAddress136<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress136]=(r3).xyzw;
uint nativeUavAddress137=(floatBitsToUint((r6).zzzz)).x;
if(nativeUavAddress137<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress137]=(r1).xyzw;
uint nativeUavAddress138=(floatBitsToUint((r6).wwww)).x;
if(nativeUavAddress138<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress138]=(r2).xyzw;
vec4 nativeValue139=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000005u,0x00000005u,0x00000005u,0x00000005u)))));r0.y=nativeValue139.y;
vec4 nativeValue140=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r4.zw=nativeValue140.zw;
uint nativeUavAddress141=(floatBitsToUint((r0).yyyy)).x;
if(nativeUavAddress141<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress141]=(r4).xyzw;
}
return;
}

void main(){d2SourceCompute();}
