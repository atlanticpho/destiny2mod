#version 430
layout(local_size_x=64,local_size_y=1,local_size_z=1)in;
uniform vec4 C_cb0[140];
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
vec4 r0,r1,r2,r3,r4,r5,r6,r7,r8,r9,r10;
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
vec4 nativeValue15=((r1).yyyy)+((C_cb0[21]).xxxx);r2.x=nativeValue15.x;
vec4 nativeValue16=uintBitsToFloat(sourceFtou((r2).xxxx));r2.x=nativeValue16.x;
vec4 nativeValue17=uintBitsToFloat((floatBitsToUint((r2).xxxx))^(floatBitsToUint(uintBitsToFloat(uvec4(0x0000003du,0x0000003du,0x0000003du,0x0000003du)))));r2.y=nativeValue17.y;
vec4 nativeValue18=uintBitsToFloat((floatBitsToUint((r2).xxxx))>>(floatBitsToUint(uintBitsToFloat(uvec4(0x00000010u,0x00000010u,0x00000010u,0x00000010u)))&uvec4(31u)));r2.x=nativeValue18.x;
vec4 nativeValue19=uintBitsToFloat((floatBitsToUint((r2).xxxx))^(floatBitsToUint((r2).yyyy)));r2.x=nativeValue19.x;
vec4 nativeValue20=uintBitsToFloat(floatBitsToUint((r2).xxxx)*floatBitsToUint(uintBitsToFloat(uvec4(0x00000009u,0x00000009u,0x00000009u,0x00000009u))));r2.x=nativeValue20.x;
vec4 nativeValue21=uintBitsToFloat((floatBitsToUint((r2).xxxx))>>(floatBitsToUint(uintBitsToFloat(uvec4(0x00000004u,0x00000004u,0x00000004u,0x00000004u)))&uvec4(31u)));r2.y=nativeValue21.y;
vec4 nativeValue22=uintBitsToFloat((floatBitsToUint((r2).yyyy))^(floatBitsToUint((r2).xxxx)));r2.x=nativeValue22.x;
vec4 nativeValue23=uintBitsToFloat(floatBitsToUint((r2).xxxx)*floatBitsToUint(uintBitsToFloat(uvec4(0x27d4eb2du,0x27d4eb2du,0x27d4eb2du,0x27d4eb2du))));r2.x=nativeValue23.x;
vec4 nativeValue24=uintBitsToFloat((floatBitsToUint((r2).xxxx))>>(floatBitsToUint(uintBitsToFloat(uvec4(0x0000000fu,0x0000000fu,0x0000000fu,0x0000000fu)))&uvec4(31u)));r2.y=nativeValue24.y;
vec4 nativeValue25=uintBitsToFloat((floatBitsToUint((r2).yyyy))^(floatBitsToUint((r2).xxxx)));r2.x=nativeValue25.x;
vec4 nativeValue26=uintBitsToFloat(floatBitsToUint((r2).xxxx)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r2.x=nativeValue26.x;
vec4 nativeValue27=vec4(floatBitsToUint((r2).xxxx));r2.y=nativeValue27.y;
vec4 nativeValue28=uintBitsToFloat(floatBitsToUint((r2).xxxx)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r2.x=nativeValue28.x;
vec4 nativeValue29=vec4(floatBitsToUint((r2).xxxx));r2.z=nativeValue29.z;
vec4 nativeValue30=((r2).zzzz)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r3.x=nativeValue30.x;
vec4 nativeValue31=((r2).yyyy)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r1.w=nativeValue31.w;
vec4 nativeValue32=fma((r2).yyyy,uintBitsToFloat(uvec4(0x00000000u,0xaea00000u,0x30000000u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0x3fa80000u,0xc0400000u,0x00000000u)));r2.yz=nativeValue32.yz;
vec4 nativeValue33=((r1).wwww)*((r1).wwww);r2.w=nativeValue33.w;
vec4 nativeValue34=((r2).wwww)*((r2).yyyy);r2.y=nativeValue34.y;
vec4 nativeValue35=sourceMin((r2).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r2.y=nativeValue35.y;
vec4 nativeValue36=fma((r2).yyyy,uintBitsToFloat(uvec4(0x40800000u,0x40800000u,0x40800000u,0x40800000u)),uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r2.y=nativeValue36.y;
vec4 nativeValue37=fma((r2).zzzz,(r2).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r2.z=nativeValue37.z;
vec4 nativeValue38=sourceMax((r2).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r2.z=nativeValue38.z;
vec4 nativeValue39=fma((r2).zzzz,uintBitsToFloat(uvec4(0x3fb0a3d7u,0x3fb0a3d7u,0x3fb0a3d7u,0x3fb0a3d7u)),uintBitsToFloat(uvec4(0x3df5c28fu,0x3df5c28fu,0x3df5c28fu,0x3df5c28fu)));r1.z=nativeValue39.z;
vec4 nativeValue40=((r0).wwww)+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.w=nativeValue40.w;
vec4 nativeValue41=((r0).wwww)/((C_cb0[89]).xxxx);r0.w=nativeValue41.w;
vec4 nativeValue42=(-((r0).wwww))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r2.z=nativeValue42.z;
vec4 nativeValue43=((r2).zzzz)*((C_cb0[22]).xxxx);r2.z=nativeValue43.z;
vec4 nativeValue44=((r2).zzzz)/((r1).zzzz);r4.w=nativeValue44.w;
vec4 nativeValue45=uintBitsToFloat(floatBitsToUint((r2).xxxx)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r2.x=nativeValue45.x;
vec4 nativeValue46=vec4(floatBitsToUint((r2).xxxx));r2.z=nativeValue46.z;
vec4 nativeValue47=fma((r2).zzzz,uintBitsToFloat(uvec4(0x30000000u,0x30000000u,0x30000000u,0x30000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r5.x=nativeValue47.x;
vec4 nativeValue48=uintBitsToFloat(floatBitsToUint((r2).xxxx)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r2.x=nativeValue48.x;
vec4 nativeValue49=vec4(floatBitsToUint((r2).xxxx));r2.z=nativeValue49.z;
vec4 nativeValue50=fma((r2).zzzz,uintBitsToFloat(uvec4(0x30000000u,0x30000000u,0x30000000u,0x30000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r5.y=nativeValue50.y;
vec4 nativeValue51=uintBitsToFloat(floatBitsToUint((r2).xxxx)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r2.x=nativeValue51.x;
vec4 nativeValue52=vec4(floatBitsToUint((r2).xxxx));r2.z=nativeValue52.z;
vec4 nativeValue53=fma((r2).zzzz,uintBitsToFloat(uvec4(0x30000000u,0x30000000u,0x30000000u,0x30000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r5.z=nativeValue53.z;
vec4 nativeValue54=vec4(dot(((r5).xyzx).xyz,((r5).xyzx).xyz));r2.z=nativeValue54.z;
vec4 nativeValue55=inversesqrt((r2).zzzz);r2.z=nativeValue55.z;
vec4 nativeValue56=((r2).zzzz)*((r5).xyzx);r5.xyz=nativeValue56.xyz;
vec4 nativeValue57=((r5).xyzx)*(uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x00000000u)));r5.xyz=nativeValue57.xyz;
vec4 nativeValue58=uintBitsToFloat(floatBitsToUint((r2).xxxx)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r2.x=nativeValue58.x;
vec4 nativeValue59=vec4(floatBitsToUint((r2).xxxx));r2.z=nativeValue59.z;
vec4 nativeValue60=uintBitsToFloat(floatBitsToUint((r2).xxxx)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r2.x=nativeValue60.x;
vec4 nativeValue61=vec4(floatBitsToUint((r2).xxxx));r2.x=nativeValue61.x;
vec4 nativeValue62=((r2).xxzx)*(uintBitsToFloat(uvec4(0x2fa78d37u,0x00000000u,0x30c90fdbu,0x00000000u)));r2.xz=nativeValue62.xz;
vec4 nativeAngle63=(r2).xxxx;
vec4 nativeValue63=sin(nativeAngle63);r2.x=nativeValue63.x;
vec4 nativeValue64=cos(nativeAngle63);r6.x=nativeValue64.x;
vec4 nativeAngle65=(r2).zzzz;
vec4 nativeValue65=sin(nativeAngle65);r7.x=nativeValue65.x;
vec4 nativeValue66=cos(nativeAngle65);r8.x=nativeValue66.x;
vec4 nativeValue67=((r2).xxxx)*((r7).xxxx);r6.y=nativeValue67.y;
vec4 nativeValue68=((r2).xxxx)*((r8).xxxx);r6.z=nativeValue68.z;
vec4 nativeValue69=((r2).yyyy)*((r6).xyzx);r2.xyz=nativeValue69.xyz;
vec4 nativeValue70=uintBitsToFloat(uvec4(lessThan((C_cb0[137]).xxxx,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u))))*0xffffffffu);r2.w=nativeValue70.w;
vec4 nativeValue71=(-((C_cb0[139]).xyzx))+((C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx);r6.xyz=nativeValue71.xyz;
vec4 nativeValue72=fma((r0).wwww,(r6).xyzx,(C_cb0[139]).xyzx);r6.xyz=nativeValue72.xyz;
vec4 nativeValue73=(-((C_cb0[138]).xyzw))+((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzw);r7.xyzw=nativeValue73.xyzw;
vec4 nativeValue74=fma((r0).wwww,(r7).xyzw,(C_cb0[138]).xyzw);r7.xyzw=nativeValue74.xyzw;
vec4 nativeValue75=vec4(dot(((r7).xyzw).xyzw,((r7).xyzw).xyzw));r0.w=nativeValue75.w;
vec4 nativeValue76=inversesqrt((r0).wwww);r0.w=nativeValue76.w;
vec4 nativeValue77=((r0).wwww)*((r7).xyzw);r7.xyzw=nativeValue77.xyzw;
vec4 nativeValue78=mix((r7).xyzw,(C_cb9[int(floatBitsToInt(r0).y)+32]).xyzw,notEqual(floatBitsToUint((r2).wwww),uvec4(0u)));r7.xyzw=nativeValue78.xyzw;
vec4 nativeValue79=mix((r6).xyzx,(C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx,notEqual(floatBitsToUint((r2).wwww),uvec4(0u)));r6.xyz=nativeValue79.xyz;
vec4 nativeValue80=((C_cb9[int(floatBitsToInt(r0).z)+0]).zxyz)*((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy);r8.xyz=nativeValue80.xyz;
vec4 nativeValue81=fma((C_cb9[int(floatBitsToInt(r0).z)+0]).yzxy,(C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz,-((r8).xyzx));r8.xyz=nativeValue81.xyz;
vec4 nativeValue82=vec4(dot(((C_cb9[int(floatBitsToInt(r0).z)+0]).xyzx).xyz,((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx).xyz));r0.y=nativeValue82.y;
vec4 nativeValue83=-((r0).yyyy);r8.w=nativeValue83.w;
vec4 nativeValue84=(C_cb9[int(floatBitsToInt(r0).z)+0]).xyzx;r9.xyz=nativeValue84.xyz;
vec4 nativeValue85=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r9.w=nativeValue85.w;
vec4 nativeValue86=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r9).xyzw,(r8).xyzw);r8.xyzw=nativeValue86.xyzw;
vec4 nativeValue87=((r8).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz));r9.xyz=nativeValue87.xyz;
vec4 nativeValue88=fma(-((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy),(r8).zxyz,-((r9).xyzx));r9.xyz=nativeValue88.xyz;
vec4 nativeValue89=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r8).xyzx,(r9).xyzx);r8.xyz=nativeValue89.xyz;
vec4 nativeValue90=fma((r8).wwww,-((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx),(r8).xyzx);r8.xyz=nativeValue90.xyz;
vec4 nativeValue91=((r7).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz));r9.xyz=nativeValue91.xyz;
vec4 nativeValue92=fma(-((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy),(r7).zxyz,-((r9).xyzx));r9.xyz=nativeValue92.xyz;
vec4 nativeValue93=vec4(dot((-((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx)).xyz,((r7).xyzx).xyz));r0.y=nativeValue93.y;
vec4 nativeValue94=-((r0).yyyy);r10.w=nativeValue94.w;
vec4 nativeValue95=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r7).xyzx,(r9).xyzx);r10.xyz=nativeValue95.xyz;
vec4 nativeValue96=(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x3f800000u)))*((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzw);r9.xyzw=nativeValue96.xyzw;
vec4 nativeValue97=fma((r7).wwww,(r9).xyzw,(r10).xyzw);r7.xyzw=nativeValue97.xyzw;
vec4 nativeValue98=((r6).zxyz)*((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy);r9.xyz=nativeValue98.xyz;
vec4 nativeValue99=fma((r6).yzxy,(C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz,-((r9).xyzx));r9.xyz=nativeValue99.xyz;
vec4 nativeValue100=vec4(dot(((r6).xyzx).xyz,((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx).xyz));r0.y=nativeValue100.y;
vec4 nativeValue101=-((r0).yyyy);r9.w=nativeValue101.w;
vec4 nativeValue102=((r6).xyzx)*((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww);r6.xyz=nativeValue102.xyz;
vec4 nativeValue103=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r6.w=nativeValue103.w;
vec4 nativeValue104=((r6).xyzw)+((r9).xyzw);r6.xyzw=nativeValue104.xyzw;
vec4 nativeValue105=((r6).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz));r9.xyz=nativeValue105.xyz;
vec4 nativeValue106=fma(-((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy),(r6).zxyz,-((r9).xyzx));r9.xyz=nativeValue106.xyz;
vec4 nativeValue107=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r6).xyzx,(r9).xyzx);r6.xyz=nativeValue107.xyz;
vec4 nativeValue108=fma((r6).wwww,-((C_cb9[int(floatBitsToInt(r0).z)+32]).xxyz),(r6).xxyz);r0.yzw=nativeValue108.yzw;
vec4 nativeValue109=((r0).yyzw)+(-((r8).xxyz));r0.yzw=nativeValue109.yzw;
vec4 nativeValue110=((r5).zxyz)*(-((r7).yzxy));r6.xyz=nativeValue110.xyz;
vec4 nativeValue111=fma((r5).yzxy,-((r7).zxyz),-((r6).xyzx));r6.xyz=nativeValue111.xyz;
vec4 nativeValue112=vec4(dot(((r5).xyzx).xyz,(-((r7).xyzx)).xyz));r2.w=nativeValue112.w;
vec4 nativeValue113=-((r2).wwww);r6.w=nativeValue113.w;
vec4 nativeValue114=((r5).xyzx)*((r7).wwww);r5.xyz=nativeValue114.xyz;
vec4 nativeValue115=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r5.w=nativeValue115.w;
vec4 nativeValue116=((r5).xyzw)+((r6).xyzw);r5.xyzw=nativeValue116.xyzw;
vec4 nativeValue117=((r5).yzxy)*((r7).zxyz);r6.xyz=nativeValue117.xyz;
vec4 nativeValue118=fma((r7).yzxy,(r5).zxyz,-((r6).xyzx));r6.xyz=nativeValue118.xyz;
vec4 nativeValue119=fma((r7).wwww,(r5).xyzx,(r6).xyzx);r5.xyz=nativeValue119.xyz;
vec4 nativeValue120=fma((r5).wwww,(r7).xyzx,(r5).xyzx);r5.xyz=nativeValue120.xyz;
vec4 nativeValue121=((r0).yzwy)+((r5).xyzx);r5.xyz=nativeValue121.xyz;
vec4 nativeValue122=((r2).zzxy)*(-((r7).yyzx));r0.yzw=nativeValue122.yzw;
vec4 nativeValue123=fma((r2).yzxy,-((r7).zxyz),-((r0).yzwy));r6.xyz=nativeValue123.xyz;
vec4 nativeValue124=vec4(dot(((r2).xyzx).xyz,(-((r7).xyzx)).xyz));r0.y=nativeValue124.y;
vec4 nativeValue125=-((r0).yyyy);r6.w=nativeValue125.w;
vec4 nativeValue126=((r2).xyzx)*((r7).wwww);r2.xyz=nativeValue126.xyz;
vec4 nativeValue127=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.w=nativeValue127.w;
vec4 nativeValue128=((r2).xyzw)+((r6).xyzw);r2.xyzw=nativeValue128.xyzw;
vec4 nativeValue129=((r2).yyzx)*((r7).zzxy);r0.yzw=nativeValue129.yzw;
vec4 nativeValue130=fma((r7).yyzx,(r2).zzxy,-((r0).yyzw));r0.yzw=nativeValue130.yzw;
vec4 nativeValue131=fma((r7).wwww,(r2).xxyz,(r0).yyzw);r0.yzw=nativeValue131.yzw;
vec4 nativeValue132=fma((r2).wwww,(r7).xyzx,(r0).yzwy);r4.xyz=nativeValue132.xyz;
vec4 nativeValue133=uintBitsToFloat((floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx))<<(floatBitsToUint(uintBitsToFloat(uvec4(0x00000002u,0x00000002u,0x00000002u,0x00000002u)))&uvec4(31u)));r0.y=nativeValue133.y;
vec4 nativeValue134=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint((r0).xxxx)));r0.x=nativeValue134.x;
uint nativeUavAddress135=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress135<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress135]=(r4).xyzw;
vec4 nativeValue136=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000001u,0x00000002u,0x00000003u)))));r0.yzw=nativeValue136.yzw;
vec4 nativeValue137=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r5.w=nativeValue137.w;
uint nativeUavAddress138=(floatBitsToUint((r0).yyyy)).x;
if(nativeUavAddress138<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress138]=(r5).xyzw;
vec4 nativeValue139=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.x=nativeValue139.x;
uint nativeUavAddress140=(floatBitsToUint((r0).zzzz)).x;
if(nativeUavAddress140<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress140]=(r1).xyzw;
vec4 nativeValue141=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r3.yzw=nativeValue141.yzw;
uint nativeUavAddress142=(floatBitsToUint((r0).wwww)).x;
if(nativeUavAddress142<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress142]=(r3).xyzw;
}
return;
}

void main(){d2SourceCompute();}
