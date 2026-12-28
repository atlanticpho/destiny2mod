#version 430
layout(local_size_x=64,local_size_y=1,local_size_z=1)in;
uniform vec4 C_cb0[159];
uniform vec4 C_cb12[8];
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
vec4 nativeValue14=((r0).wwww)+((C_cb0[19]).xxxx);r1.z=nativeValue14.z;
vec4 nativeValue15=((r1).zzzz)+((C_cb0[21]).xxxx);r2.x=nativeValue15.x;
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
vec4 nativeValue30=((r2).zzzz)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r3.z=nativeValue30.z;
vec4 nativeValue31=fma((r2).yyyy,uintBitsToFloat(uvec4(0x2f400000u,0x2f400000u,0x2f400000u,0x2f400000u)),uintBitsToFloat(uvec4(0x3f400000u,0x3f400000u,0x3f400000u,0x3f400000u)));r2.z=nativeValue31.z;
vec4 nativeValue32=((r0).wwww)+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.w=nativeValue32.w;
vec4 nativeValue33=((r0).wwww)/((C_cb0[89]).xxxx);r0.w=nativeValue33.w;
vec4 nativeValue34=(-((r0).wwww))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r2.w=nativeValue34.w;
vec4 nativeValue35=((r2).wwww)*((C_cb0[22]).xxxx);r2.w=nativeValue35.w;
vec4 nativeValue36=((r2).wwww)/((r2).zzzz);r4.w=nativeValue36.w;
vec4 nativeValue37=uintBitsToFloat(floatBitsToUint((r2).xxxx)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r2.x=nativeValue37.x;
vec4 nativeValue38=vec4(floatBitsToUint((r2).xxxx));r2.x=nativeValue38.x;
vec4 nativeValue39=((r2).xxxx)*(uintBitsToFloat(uvec4(0x30c90fdbu,0x30c90fdbu,0x30c90fdbu,0x30c90fdbu)));r2.x=nativeValue39.x;
vec4 nativeAngle40=(r2).xxxx;
vec4 nativeValue40=sin(nativeAngle40);r2.x=nativeValue40.x;
vec4 nativeValue41=cos(nativeAngle40);r5.x=nativeValue41.x;
vec4 nativeValue42=((r2).xxxx)*(uintBitsToFloat(uvec4(0x3ba3d70au,0x3ba3d70au,0x3ba3d70au,0x3ba3d70au)));r6.y=nativeValue42.y;
vec4 nativeValue43=((r5).xxxx)*(uintBitsToFloat(uvec4(0x3ba3d70au,0x3ba3d70au,0x3ba3d70au,0x3ba3d70au)));r6.z=nativeValue43.z;
vec4 nativeValue44=uintBitsToFloat(uvec4(lessThan((C_cb0[153]).xxxx,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u))))*0xffffffffu);r2.x=nativeValue44.x;
if(floatBitsToUint((r2).xxxx).x!=0u){
vec4 nativeValue45=(C_cb9[int(floatBitsToInt(r0).y)+32]).xyzw;r5.xyzw=nativeValue45.xyzw;
vec4 nativeValue46=(C_cb9[int(floatBitsToInt(r0).y)+0]).xxyz;r2.xzw=nativeValue46.xzw;
}else{
vec4 nativeValue47=uintBitsToFloat(uvec4(lessThan((C_cb0[153]).xxxx,uintBitsToFloat(uvec4(0x3fc00000u,0x3fc00000u,0x3fc00000u,0x3fc00000u))))*0xffffffffu);r7.x=nativeValue47.x;
if(floatBitsToUint((r7).xxxx).x!=0u){
vec4 nativeValue48=(-((C_cb0[156]).xyzx))+((C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx);r7.xyz=nativeValue48.xyz;
vec4 nativeValue49=fma((r0).wwww,(r7).xxyz,(C_cb0[156]).xxyz);r2.xzw=nativeValue49.xzw;
vec4 nativeValue50=(-((C_cb0[155]).xyzw))+((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzw);r7.xyzw=nativeValue50.xyzw;
vec4 nativeValue51=fma((r0).wwww,(r7).xyzw,(C_cb0[155]).xyzw);r7.xyzw=nativeValue51.xyzw;
vec4 nativeValue52=vec4(dot(((r7).xyzw).xyzw,((r7).xyzw).xyzw));r8.x=nativeValue52.x;
vec4 nativeValue53=inversesqrt((r8).xxxx);r8.x=nativeValue53.x;
vec4 nativeValue54=((r7).xyzw)*((r8).xxxx);r5.xyzw=nativeValue54.xyzw;
}else{
vec4 nativeValue55=(-((C_cb0[156]).xyzx))+((C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx);r7.xyz=nativeValue55.xyz;
vec4 nativeValue56=((C_cb0[156]).xyzx)+(-((C_cb0[157]).xyzx));r8.xyz=nativeValue56.xyz;
vec4 nativeValue57=vec4(dot(((r7).xyzx).xyz,((r7).xyzx).xyz));r7.w=nativeValue57.w;
vec4 nativeValue58=sqrt((r7).wwww);r7.w=nativeValue58.w;
vec4 nativeValue59=sourceMax((r7).wwww,uintBitsToFloat(uvec4(0x3727c5acu,0x3727c5acu,0x3727c5acu,0x3727c5acu)));r7.w=nativeValue59.w;
vec4 nativeValue60=((r7).xyzx)/((r7).wwww);r7.xyz=nativeValue60.xyz;
vec4 nativeValue61=vec4(dot(((r8).xyzx).xyz,((r7).xyzx).xyz));r8.w=nativeValue61.w;
vec4 nativeValue62=((r8).wwww)+((r8).wwww);r8.w=nativeValue62.w;
vec4 nativeValue63=fma((r8).wwww,(r7).xyzx,-((r8).xyzx));r7.xyz=nativeValue63.xyz;
vec4 nativeValue64=vec4(dot(((r7).xyzx).xyz,((r7).xyzx).xyz));r8.w=nativeValue64.w;
vec4 nativeValue65=sqrt((r8).wwww);r8.w=nativeValue65.w;
vec4 nativeValue66=sourceMax((r8).wwww,uintBitsToFloat(uvec4(0x3727c5acu,0x3727c5acu,0x3727c5acu,0x3727c5acu)));r8.w=nativeValue66.w;
vec4 nativeValue67=((r7).xyzx)/((r8).wwww);r7.xyz=nativeValue67.xyz;
vec4 nativeValue68=fma((r7).xyzx,(r7).wwww,(C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx);r7.xyz=nativeValue68.xyz;
vec4 nativeValue69=((r7).xyzx)+(-((C_cb0[156]).xyzx));r7.xyz=nativeValue69.xyz;
vec4 nativeValue70=((r7).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r7.xyz=nativeValue70.xyz;
vec4 nativeValue71=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x40200000u,0x40200000u,0x40200000u,0x40200000u)),(C_cb0[153]).xxxx))*0xffffffffu);r7.w=nativeValue71.w;
if(floatBitsToUint((r7).wwww).x!=0u){
vec4 nativeValue72=vec4(dot(((r8).xyzx).xyz,((r8).xyzx).xyz));r7.w=nativeValue72.w;
vec4 nativeValue73=sqrt((r7).wwww);r7.w=nativeValue73.w;
vec4 nativeValue74=sourceMax((r7).wwww,uintBitsToFloat(uvec4(0x3727c5acu,0x3727c5acu,0x3727c5acu,0x3727c5acu)));r7.w=nativeValue74.w;
vec4 nativeValue75=((C_cb0[157]).xyzx)+(-((C_cb0[158]).xyzx));r9.xyz=nativeValue75.xyz;
vec4 nativeValue76=((r8).xyzx)/((r7).wwww);r10.xyz=nativeValue76.xyz;
vec4 nativeValue77=vec4(dot(((r9).xyzx).xyz,((r10).xyzx).xyz));r8.w=nativeValue77.w;
vec4 nativeValue78=((r8).wwww)+((r8).wwww);r8.w=nativeValue78.w;
vec4 nativeValue79=fma((r8).wwww,(r10).xyzx,-((r9).xyzx));r9.xyz=nativeValue79.xyz;
vec4 nativeValue80=vec4(dot(((r9).xyzx).xyz,((r9).xyzx).xyz));r8.w=nativeValue80.w;
vec4 nativeValue81=sqrt((r8).wwww);r8.w=nativeValue81.w;
vec4 nativeValue82=sourceMax((r8).wwww,uintBitsToFloat(uvec4(0x3727c5acu,0x3727c5acu,0x3727c5acu,0x3727c5acu)));r8.w=nativeValue82.w;
vec4 nativeValue83=((r9).xyzx)/((r8).wwww);r9.xyz=nativeValue83.xyz;
vec4 nativeValue84=fma((r9).xyzx,(r7).wwww,(C_cb0[156]).xyzx);r9.xyz=nativeValue84.xyz;
vec4 nativeValue85=((r9).xyzx)+(-((C_cb0[157]).xyzx));r9.xyz=nativeValue85.xyz;
vec4 nativeValue86=((r9).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r8.xyz=nativeValue86.xyz;
}
vec4 nativeValue87=((r0).wwww)*((r0).wwww);r7.w=nativeValue87.w;
vec4 nativeValue88=((r0).wwww)*((r7).wwww);r8.w=nativeValue88.w;
vec4 nativeValue89=((r7).wwww)*(uintBitsToFloat(uvec4(0x40400000u,0x40400000u,0x40400000u,0x40400000u)));r9.x=nativeValue89.x;
vec4 nativeValue90=fma((r8).wwww,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),-((r9).xxxx));r9.y=nativeValue90.y;
vec4 nativeValue91=((r9).yyyy)+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r9.y=nativeValue91.y;
vec4 nativeValue92=fma((r8).wwww,uintBitsToFloat(uvec4(0xc0000000u,0xc0000000u,0xc0000000u,0xc0000000u)),(r9).xxxx);r9.x=nativeValue92.x;
vec4 nativeValue93=fma(-((r7).wwww),uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r8).wwww);r8.w=nativeValue93.w;
vec4 nativeValue94=((r0).wwww)+((r8).wwww);r8.w=nativeValue94.w;
vec4 nativeValue95=fma((r7).wwww,(r0).wwww,-((r7).wwww));r7.w=nativeValue95.w;
vec4 nativeValue96=((r9).xxxx)*((C_cb9[int(floatBitsToInt(r0).y)+0]).xxyz);r9.xzw=nativeValue96.xzw;
vec4 nativeValue97=fma((r9).yyyy,(C_cb0[156]).xyzx,(r9).xzwx);r9.xyz=nativeValue97.xyz;
vec4 nativeValue98=fma((r8).wwww,(r8).xyzx,(r9).xyzx);r8.xyz=nativeValue98.xyz;
vec4 nativeValue99=fma((r7).wwww,(r7).xxyz,(r8).xxyz);r2.xzw=nativeValue99.xzw;
vec4 nativeValue100=(-((C_cb0[155]).xyzw))+((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzw);r7.xyzw=nativeValue100.xyzw;
vec4 nativeValue101=fma((r0).wwww,(r7).xyzw,(C_cb0[155]).xyzw);r7.xyzw=nativeValue101.xyzw;
vec4 nativeValue102=vec4(dot(((r7).xyzw).xyzw,((r7).xyzw).xyzw));r0.y=nativeValue102.y;
vec4 nativeValue103=inversesqrt((r0).yyyy);r0.y=nativeValue103.y;
vec4 nativeValue104=((r0).yyyy)*((r7).xyzw);r5.xyzw=nativeValue104.xyzw;
}
}
vec4 nativeValue105=((C_cb9[int(floatBitsToInt(r0).z)+0]).zxyz)*((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy);r7.xyz=nativeValue105.xyz;
vec4 nativeValue106=fma((C_cb9[int(floatBitsToInt(r0).z)+0]).yzxy,(C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz,-((r7).xyzx));r7.xyz=nativeValue106.xyz;
vec4 nativeValue107=vec4(dot(((C_cb9[int(floatBitsToInt(r0).z)+0]).xyzx).xyz,((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx).xyz));r0.y=nativeValue107.y;
vec4 nativeValue108=-((r0).yyyy);r7.w=nativeValue108.w;
vec4 nativeValue109=(C_cb9[int(floatBitsToInt(r0).z)+0]).xyzx;r8.xyz=nativeValue109.xyz;
vec4 nativeValue110=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r8.w=nativeValue110.w;
vec4 nativeValue111=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r8).xyzw,(r7).xyzw);r7.xyzw=nativeValue111.xyzw;
vec4 nativeValue112=((r7).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz));r8.xyz=nativeValue112.xyz;
vec4 nativeValue113=fma(-((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy),(r7).zxyz,-((r8).xyzx));r8.xyz=nativeValue113.xyz;
vec4 nativeValue114=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r7).xyzx,(r8).xyzx);r7.xyz=nativeValue114.xyz;
vec4 nativeValue115=fma((r7).wwww,-((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx),(r7).xyzx);r7.xyz=nativeValue115.xyz;
vec4 nativeValue116=((r5).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz));r8.xyz=nativeValue116.xyz;
vec4 nativeValue117=fma(-((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy),(r5).zxyz,-((r8).xyzx));r8.xyz=nativeValue117.xyz;
vec4 nativeValue118=vec4(dot((-((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx)).xyz,((r5).xyzx).xyz));r0.y=nativeValue118.y;
vec4 nativeValue119=-((r0).yyyy);r9.w=nativeValue119.w;
vec4 nativeValue120=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r5).xyzx,(r8).xyzx);r9.xyz=nativeValue120.xyz;
vec4 nativeValue121=(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x3f800000u)))*((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzw);r8.xyzw=nativeValue121.xyzw;
vec4 nativeValue122=fma((r5).wwww,(r8).xyzw,(r9).xyzw);r5.xyzw=nativeValue122.xyzw;
vec4 nativeValue123=((r2).wxzw)*((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy);r8.xyz=nativeValue123.xyz;
vec4 nativeValue124=fma((r2).zwxz,(C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz,-((r8).xyzx));r8.xyz=nativeValue124.xyz;
vec4 nativeValue125=vec4(dot(((r2).xzwx).xyz,((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx).xyz));r0.y=nativeValue125.y;
vec4 nativeValue126=-((r0).yyyy);r8.w=nativeValue126.w;
vec4 nativeValue127=((r2).xzwx)*((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww);r9.xyz=nativeValue127.xyz;
vec4 nativeValue128=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r9.w=nativeValue128.w;
vec4 nativeValue129=((r8).xyzw)+((r9).xyzw);r8.xyzw=nativeValue129.xyzw;
vec4 nativeValue130=((r8).yyzx)*(-((C_cb9[int(floatBitsToInt(r0).z)+32]).zzxy));r2.xzw=nativeValue130.xzw;
vec4 nativeValue131=fma(-((C_cb9[int(floatBitsToInt(r0).z)+32]).yyzx),(r8).zzxy,-((r2).xxzw));r2.xzw=nativeValue131.xzw;
vec4 nativeValue132=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r8).xxyz,(r2).xxzw);r2.xzw=nativeValue132.xzw;
vec4 nativeValue133=fma((r8).wwww,-((C_cb9[int(floatBitsToInt(r0).z)+32]).xxyz),(r2).xxzw);r2.xzw=nativeValue133.xzw;
vec4 nativeValue134=((r2).xxzw)+(-((r7).xxyz));r2.xzw=nativeValue134.xzw;
vec4 nativeValue135=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r6.xw=nativeValue135.xw;
vec4 nativeValue136=(-((r5).yzxy))*((r6).zwyz);r7.xyz=nativeValue136.xyz;
vec4 nativeValue137=fma((r6).yzwy,-((r5).zxyz),-((r7).xyzx));r7.xyz=nativeValue137.xyz;
vec4 nativeValue138=vec4(dot(((r6).yzyy).xy,(-((r5).yzyy)).xy));r0.y=nativeValue138.y;
vec4 nativeValue139=-((r0).yyyy);r7.w=nativeValue139.w;
vec4 nativeValue140=fma((r5).wwww,(r6).xyzw,(r7).xyzw);r6.xyzw=nativeValue140.xyzw;
vec4 nativeValue141=((r5).zxyz)*((r6).yzxy);r7.xyz=nativeValue141.xyz;
vec4 nativeValue142=fma((r5).yzxy,(r6).zxyz,-((r7).xyzx));r7.xyz=nativeValue142.xyz;
vec4 nativeValue143=fma((r5).wwww,(r6).xyzx,(r7).xyzx);r6.xyz=nativeValue143.xyz;
vec4 nativeValue144=fma((r6).wwww,(r5).xyzx,(r6).xyzx);r6.xyz=nativeValue144.xyz;
vec4 nativeValue145=((r2).xzwx)+((r6).xyzx);r4.xyz=nativeValue145.xyz;
vec4 nativeValue146=((r5).wwww)*(uintBitsToFloat(uvec4(0x3dcccccdu,0x00000000u,0x00000000u,0x00000000u)));r6.xyzw=nativeValue146.xyzw;
vec4 nativeValue147=fma((r5).zzyx,uintBitsToFloat(uvec4(0x80000000u,0x3dcccccdu,0xbdcccccdu,0x3dcccccdu)),(r6).xyzw);r6.xyzw=nativeValue147.xyzw;
vec4 nativeValue148=((r5).zzxy)*((r6).yyzx);r2.xzw=nativeValue148.xzw;
vec4 nativeValue149=fma((r5).yyzx,(r6).zzxy,-((r2).xxzw));r2.xzw=nativeValue149.xzw;
vec4 nativeValue150=fma((r5).wwww,(r6).xxyz,(r2).xxzw);r2.xzw=nativeValue150.xzw;
vec4 nativeValue151=fma((r6).wwww,(r5).xyzx,(r2).xzwx);r5.xyz=nativeValue151.xyz;
vec4 nativeValue152=((r4).zzxy)*(-((C_cb9[int(floatBitsToInt(r0).z)+32]).yyzx));r2.xzw=nativeValue152.xzw;
vec4 nativeValue153=fma((r4).yzxy,-((C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz),-((r2).xzwx));r6.xyz=nativeValue153.xyz;
vec4 nativeValue154=vec4(dot(((r4).xyzx).xyz,(-((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx)).xyz));r0.y=nativeValue154.y;
vec4 nativeValue155=-((r0).yyyy);r6.w=nativeValue155.w;
vec4 nativeValue156=((r4).xyzx)*((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww);r7.xyz=nativeValue156.xyz;
vec4 nativeValue157=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r7.w=nativeValue157.w;
vec4 nativeValue158=((r6).xyzw)+((r7).xyzw);r6.xyzw=nativeValue158.xyzw;
vec4 nativeValue159=((r6).yyzx)*((C_cb9[int(floatBitsToInt(r0).z)+32]).zzxy);r2.xzw=nativeValue159.xzw;
vec4 nativeValue160=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).yyzx,(r6).zzxy,-((r2).xxzw));r2.xzw=nativeValue160.xzw;
vec4 nativeValue161=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r6).xxyz,(r2).xxzw);r2.xzw=nativeValue161.xzw;
vec4 nativeValue162=fma((r6).wwww,(C_cb9[int(floatBitsToInt(r0).z)+32]).xxyz,(r2).xxzw);r2.xzw=nativeValue162.xzw;
vec4 nativeValue163=((r2).xxzw)+((C_cb9[int(floatBitsToInt(r0).z)+0]).xxyz);r0.yzw=nativeValue163.yzw;
vec4 nativeValue164=((r0).yyzw)+(-((C_cb12[7]).xxyz));r0.yzw=nativeValue164.yzw;
vec4 nativeValue165=vec4(dot(((r0).yzwy).xyz,((r0).yzwy).xyz));r0.y=nativeValue165.y;
vec4 nativeValue166=sqrt((r0).yyyy);r5.w=nativeValue166.w;
vec4 nativeValue167=uintBitsToFloat((floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx))<<(floatBitsToUint(uintBitsToFloat(uvec4(0x00000002u,0x00000002u,0x00000002u,0x00000002u)))&uvec4(31u)));r0.y=nativeValue167.y;
vec4 nativeValue168=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint((r0).xxxx)));r0.x=nativeValue168.x;
uint nativeUavAddress169=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress169<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress169]=(r5).xyzw;
vec4 nativeValue170=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000001u,0x00000002u,0x00000003u)))));r0.yzw=nativeValue170.yzw;
uint nativeUavAddress171=(floatBitsToUint((r0).yyyy)).x;
if(nativeUavAddress171<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress171]=(r4).xyzw;
vec4 nativeValue172=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.xyw=nativeValue172.xyw;
uint nativeUavAddress173=(floatBitsToUint((r0).zzzz)).x;
if(nativeUavAddress173<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress173]=(r1).xyzw;
vec4 nativeValue174=fma((r2).yyyy,uintBitsToFloat(uvec4(0x2f400000u,0x2f800000u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x3f400000u,0x00000000u,0x00000000u,0x00000000u)));r3.xy=nativeValue174.xy;
vec4 nativeValue175=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r3.w=nativeValue175.w;
uint nativeUavAddress176=(floatBitsToUint((r0).wwww)).x;
if(nativeUavAddress176<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress176]=(r3).xyzw;
}
return;
}

void main(){d2SourceCompute();}
