#version 430
layout(local_size_x=64,local_size_y=1,local_size_z=1)in;
uniform vec4 C_cb0[165];
uniform vec4 C_cb9[64];
uniform vec4 C_cb10[2];
layout(std430,binding=0)writeonly buffer OriginalUav_u0{vec4 nativeU_u0[];};
uniform samplerBuffer C_t1_load;uniform vec4 C_t1_outOfBounds;
vec4 sourceLoad_t1(uvec4 address){if(address.x>=uint(textureSize(C_t1_load)))return C_t1_outOfBounds;return texelFetch(C_t1_load,int(address.x));}
uniform samplerBuffer C_t2_load;uniform vec4 C_t2_outOfBounds;
vec4 sourceLoad_t2(uvec4 address){if(address.x>=uint(textureSize(C_t2_load)))return C_t2_outOfBounds;return texelFetch(C_t2_load,int(address.x));}
uniform samplerBuffer C_t3_load;uniform vec4 C_t3_outOfBounds;
vec4 sourceLoad_t3(uvec4 address){if(address.x>=uint(textureSize(C_t3_load)))return C_t3_outOfBounds;return texelFetch(C_t3_load,int(address.x));}
uniform samplerBuffer C_t4_load;uniform vec4 C_t4_outOfBounds;
vec4 sourceLoad_t4(uvec4 address){if(address.x>=uint(textureSize(C_t4_load)))return C_t4_outOfBounds;return texelFetch(C_t4_load,int(address.x));}
uniform samplerBuffer C_t0_load;uniform vec4 C_t0_outOfBounds;
vec4 sourceLoad_t0(uvec4 address){if(address.x>=uint(textureSize(C_t0_load)))return C_t0_outOfBounds;return texelFetch(C_t0_load,int(address.x));}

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
vec4 nativeValue3=uintBitsToFloat(sourceFtou((C_cb0[92]).xxxx));r0.x=nativeValue3.x;
vec4 nativeValue4=(uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)))+((C_cb10[1]).xxxx);r0.y=nativeValue4.y;
vec4 nativeValue5=uintBitsToFloat(uvec4(lessThan((C_cb0[23]).xxxx,(C_cb0[24]).xxxx))*0xffffffffu);r0.z=nativeValue5.z;
vec4 nativeValue6=uintBitsToFloat((floatBitsToUint((r0).zzzz))&(floatBitsToUint((C_cb0[23]).xxxx)));r0.z=nativeValue6.z;
vec4 nativeValue7=intBitsToFloat(sourceFtoi((r0).yyzy));r0.yz=nativeValue7.yz;
vec4 nativeValue8=uintBitsToFloat((floatBitsToUint((r0).zzzz))+(floatBitsToUint((r0).yyyy)));r0.y=nativeValue8.y;
vec4 nativeValue9=vec4(floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx));r0.z=nativeValue9.z;
vec4 nativeValue10=((r0).zzzz)+((C_cb0[19]).xxxx);r1.y=nativeValue10.y;
vec4 nativeValue11=((r1).yyyy)+((C_cb0[21]).xxxx);r0.w=nativeValue11.w;
vec4 nativeValue12=uintBitsToFloat(sourceFtou((r0).wwww));r0.w=nativeValue12.w;
vec4 nativeValue13=uintBitsToFloat((floatBitsToUint((r0).wwww))^(floatBitsToUint(uintBitsToFloat(uvec4(0x0000003du,0x0000003du,0x0000003du,0x0000003du)))));r2.x=nativeValue13.x;
vec4 nativeValue14=uintBitsToFloat((floatBitsToUint((r0).wwww))>>(floatBitsToUint(uintBitsToFloat(uvec4(0x00000010u,0x00000010u,0x00000010u,0x00000010u)))&uvec4(31u)));r0.w=nativeValue14.w;
vec4 nativeValue15=uintBitsToFloat((floatBitsToUint((r0).wwww))^(floatBitsToUint((r2).xxxx)));r0.w=nativeValue15.w;
vec4 nativeValue16=uintBitsToFloat(floatBitsToUint((r0).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x00000009u,0x00000009u,0x00000009u,0x00000009u))));r0.w=nativeValue16.w;
vec4 nativeValue17=uintBitsToFloat((floatBitsToUint((r0).wwww))>>(floatBitsToUint(uintBitsToFloat(uvec4(0x00000004u,0x00000004u,0x00000004u,0x00000004u)))&uvec4(31u)));r2.x=nativeValue17.x;
vec4 nativeValue18=uintBitsToFloat((floatBitsToUint((r0).wwww))^(floatBitsToUint((r2).xxxx)));r0.w=nativeValue18.w;
vec4 nativeValue19=uintBitsToFloat(floatBitsToUint((r0).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x27d4eb2du,0x27d4eb2du,0x27d4eb2du,0x27d4eb2du))));r0.w=nativeValue19.w;
vec4 nativeValue20=uintBitsToFloat((floatBitsToUint((r0).wwww))>>(floatBitsToUint(uintBitsToFloat(uvec4(0x0000000fu,0x0000000fu,0x0000000fu,0x0000000fu)))&uvec4(31u)));r2.x=nativeValue20.x;
vec4 nativeValue21=uintBitsToFloat((floatBitsToUint((r0).wwww))^(floatBitsToUint((r2).xxxx)));r0.w=nativeValue21.w;
vec4 nativeValue22=uintBitsToFloat(floatBitsToUint((r0).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.w=nativeValue22.w;
vec4 nativeValue23=vec4(floatBitsToUint((r0).wwww));r0.w=nativeValue23.w;
vec4 nativeValue24=fma((r0).wwww,uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)),uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r2.x=nativeValue24.x;
vec4 nativeValue25=((r0).zzzz)+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.z=nativeValue25.z;
vec4 nativeValue26=((r0).zzzz)/((C_cb0[89]).xxxx);r0.z=nativeValue26.z;
vec4 nativeValue27=(-((r0).zzzz))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r2.y=nativeValue27.y;
vec4 nativeValue28=((r2).yyyy)*((C_cb0[22]).xxxx);r2.y=nativeValue28.y;
vec4 nativeValue29=((r2).yyyy)/((r2).xxxx);r2.w=nativeValue29.w;
vec4 nativeValue30=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))+((C_cb0[95]).xxxx);r3.x=nativeValue30.x;
vec4 nativeValue31=uintBitsToFloat(sourceFtou((r3).xxxx));r3.x=nativeValue31.x;
vec4 nativeValue32=sourceLoad_t1(floatBitsToUint((r3).xxxx)).xyzw;r3.xyz=nativeValue32.xyz;
vec4 nativeValue33=uintBitsToFloat(uvec4(lessThan((C_cb0[164]).xxxx,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u))))*0xffffffffu);r3.w=nativeValue33.w;
if(floatBitsToUint((r3).wwww).x==0u){
vec4 nativeValue34=uintBitsToFloat(uvec4(lessThan((C_cb0[164]).xxxx,uintBitsToFloat(uvec4(0x3fc00000u,0x3fc00000u,0x3fc00000u,0x3fc00000u))))*0xffffffffu);r3.w=nativeValue34.w;
if(floatBitsToUint((r3).wwww).x!=0u){
vec4 nativeValue35=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))+((C_cb0[96]).xxxx);r3.w=nativeValue35.w;
vec4 nativeValue36=uintBitsToFloat(sourceFtou((r3).wwww));r3.w=nativeValue36.w;
vec4 nativeValue37=sourceLoad_t2(floatBitsToUint((r3).wwww)).xyzw;r4.xyz=nativeValue37.xyz;
vec4 nativeValue38=((r3).xyzx)+(-((r4).xyzx));r5.xyz=nativeValue38.xyz;
vec4 nativeValue39=fma((r0).zzzz,(r5).xyzx,(r4).xyzx);r3.xyz=nativeValue39.xyz;
}else{
vec4 nativeValue40=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))+((C_cb0[96]).xxxx);r3.w=nativeValue40.w;
vec4 nativeValue41=uintBitsToFloat(sourceFtou((r3).wwww));r3.w=nativeValue41.w;
vec4 nativeValue42=sourceLoad_t2(floatBitsToUint((r3).wwww)).xyzw;r4.xyz=nativeValue42.xyz;
vec4 nativeValue43=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))+((C_cb0[97]).xxxx);r3.w=nativeValue43.w;
vec4 nativeValue44=uintBitsToFloat(sourceFtou((r3).wwww));r3.w=nativeValue44.w;
vec4 nativeValue45=sourceLoad_t3(floatBitsToUint((r3).wwww)).xyzw;r5.xyz=nativeValue45.xyz;
vec4 nativeValue46=((r3).xyzx)+(-((r4).xyzx));r6.xyz=nativeValue46.xyz;
vec4 nativeValue47=((r4).xyzx)+(-((r5).xyzx));r7.xyz=nativeValue47.xyz;
vec4 nativeValue48=vec4(dot(((r6).xyzx).xyz,((r6).xyzx).xyz));r3.w=nativeValue48.w;
vec4 nativeValue49=sqrt((r3).wwww);r3.w=nativeValue49.w;
vec4 nativeValue50=sourceMax((r3).wwww,uintBitsToFloat(uvec4(0x3727c5acu,0x3727c5acu,0x3727c5acu,0x3727c5acu)));r3.w=nativeValue50.w;
vec4 nativeValue51=((r6).xyzx)/((r3).wwww);r6.xyz=nativeValue51.xyz;
vec4 nativeValue52=vec4(dot(((r7).xyzx).xyz,((r6).xyzx).xyz));r4.w=nativeValue52.w;
vec4 nativeValue53=((r4).wwww)+((r4).wwww);r4.w=nativeValue53.w;
vec4 nativeValue54=fma((r4).wwww,(r6).xyzx,-((r7).xyzx));r6.xyz=nativeValue54.xyz;
vec4 nativeValue55=vec4(dot(((r6).xyzx).xyz,((r6).xyzx).xyz));r4.w=nativeValue55.w;
vec4 nativeValue56=sqrt((r4).wwww);r4.w=nativeValue56.w;
vec4 nativeValue57=sourceMax((r4).wwww,uintBitsToFloat(uvec4(0x3727c5acu,0x3727c5acu,0x3727c5acu,0x3727c5acu)));r4.w=nativeValue57.w;
vec4 nativeValue58=((r6).xyzx)/((r4).wwww);r6.xyz=nativeValue58.xyz;
vec4 nativeValue59=fma((r6).xyzx,(r3).wwww,(r3).xyzx);r6.xyz=nativeValue59.xyz;
vec4 nativeValue60=(-((r4).xyzx))+((r6).xyzx);r6.xyz=nativeValue60.xyz;
vec4 nativeValue61=((r6).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r6.xyz=nativeValue61.xyz;
vec4 nativeValue62=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x40200000u,0x40200000u,0x40200000u,0x40200000u)),(C_cb0[164]).xxxx))*0xffffffffu);r3.w=nativeValue62.w;
if(floatBitsToUint((r3).wwww).x!=0u){
vec4 nativeValue63=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))+((C_cb0[98]).xxxx);r3.w=nativeValue63.w;
vec4 nativeValue64=uintBitsToFloat(sourceFtou((r3).wwww));r3.w=nativeValue64.w;
vec4 nativeValue65=sourceLoad_t4(floatBitsToUint((r3).wwww)).xyzw;r8.xyz=nativeValue65.xyz;
vec4 nativeValue66=vec4(dot(((r7).xyzx).xyz,((r7).xyzx).xyz));r3.w=nativeValue66.w;
vec4 nativeValue67=sqrt((r3).wwww);r3.w=nativeValue67.w;
vec4 nativeValue68=sourceMax((r3).wwww,uintBitsToFloat(uvec4(0x3727c5acu,0x3727c5acu,0x3727c5acu,0x3727c5acu)));r3.w=nativeValue68.w;
vec4 nativeValue69=((r5).xyzx)+(-((r8).xyzx));r8.xyz=nativeValue69.xyz;
vec4 nativeValue70=((r7).xyzx)/((r3).wwww);r9.xyz=nativeValue70.xyz;
vec4 nativeValue71=vec4(dot(((r8).xyzx).xyz,((r9).xyzx).xyz));r4.w=nativeValue71.w;
vec4 nativeValue72=((r4).wwww)+((r4).wwww);r4.w=nativeValue72.w;
vec4 nativeValue73=fma((r4).wwww,(r9).xyzx,-((r8).xyzx));r8.xyz=nativeValue73.xyz;
vec4 nativeValue74=vec4(dot(((r8).xyzx).xyz,((r8).xyzx).xyz));r4.w=nativeValue74.w;
vec4 nativeValue75=sqrt((r4).wwww);r4.w=nativeValue75.w;
vec4 nativeValue76=sourceMax((r4).wwww,uintBitsToFloat(uvec4(0x3727c5acu,0x3727c5acu,0x3727c5acu,0x3727c5acu)));r4.w=nativeValue76.w;
vec4 nativeValue77=((r8).xyzx)/((r4).wwww);r8.xyz=nativeValue77.xyz;
vec4 nativeValue78=fma((r8).xyzx,(r3).wwww,(r4).xyzx);r8.xyz=nativeValue78.xyz;
vec4 nativeValue79=(-((r5).xyzx))+((r8).xyzx);r5.xyz=nativeValue79.xyz;
vec4 nativeValue80=((r5).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r7.xyz=nativeValue80.xyz;
}
vec4 nativeValue81=((r0).zzzz)*((r0).zzzz);r3.w=nativeValue81.w;
vec4 nativeValue82=((r0).zzzz)*((r3).wwww);r4.w=nativeValue82.w;
vec4 nativeValue83=((r3).wwww)*(uintBitsToFloat(uvec4(0x40400000u,0x40400000u,0x40400000u,0x40400000u)));r5.x=nativeValue83.x;
vec4 nativeValue84=fma((r4).wwww,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),-((r5).xxxx));r5.y=nativeValue84.y;
vec4 nativeValue85=((r5).yyyy)+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r5.y=nativeValue85.y;
vec4 nativeValue86=fma((r4).wwww,uintBitsToFloat(uvec4(0xc0000000u,0xc0000000u,0xc0000000u,0xc0000000u)),(r5).xxxx);r5.x=nativeValue86.x;
vec4 nativeValue87=fma(-((r3).wwww),uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r4).wwww);r4.w=nativeValue87.w;
vec4 nativeValue88=((r0).zzzz)+((r4).wwww);r4.w=nativeValue88.w;
vec4 nativeValue89=fma((r3).wwww,(r0).zzzz,-((r3).wwww));r0.z=nativeValue89.z;
vec4 nativeValue90=((r3).xxyz)*((r5).xxxx);r5.xzw=nativeValue90.xzw;
vec4 nativeValue91=fma((r5).yyyy,(r4).xyzx,(r5).xzwx);r4.xyz=nativeValue91.xyz;
vec4 nativeValue92=fma((r4).wwww,(r7).xyzx,(r4).xyzx);r4.xyz=nativeValue92.xyz;
vec4 nativeValue93=fma((r0).zzzz,(r6).xyzx,(r4).xyzx);r3.xyz=nativeValue93.xyz;
}
}
vec4 nativeValue94=((C_cb9[int(floatBitsToInt(r0).y)+0]).zxyz)*((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy);r4.xyz=nativeValue94.xyz;
vec4 nativeValue95=fma((C_cb9[int(floatBitsToInt(r0).y)+0]).yzxy,(C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz,-((r4).xyzx));r4.xyz=nativeValue95.xyz;
vec4 nativeValue96=vec4(dot(((C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx).xyz,((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx).xyz));r0.z=nativeValue96.z;
vec4 nativeValue97=-((r0).zzzz);r4.w=nativeValue97.w;
vec4 nativeValue98=(C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx;r5.xyz=nativeValue98.xyz;
vec4 nativeValue99=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r5.w=nativeValue99.w;
vec4 nativeValue100=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r5).xyzw,(r4).xyzw);r4.xyzw=nativeValue100.xyzw;
vec4 nativeValue101=((r4).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz));r5.xyz=nativeValue101.xyz;
vec4 nativeValue102=fma(-((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy),(r4).zxyz,-((r5).xyzx));r5.xyz=nativeValue102.xyz;
vec4 nativeValue103=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r4).xyzx,(r5).xyzx);r4.xyz=nativeValue103.xyz;
vec4 nativeValue104=fma((r4).wwww,-((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx),(r4).xyzx);r4.xyz=nativeValue104.xyz;
vec4 nativeValue105=((r3).zxyz)*((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy);r5.xyz=nativeValue105.xyz;
vec4 nativeValue106=fma((r3).yzxy,(C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz,-((r5).xyzx));r5.xyz=nativeValue106.xyz;
vec4 nativeValue107=vec4(dot(((r3).xyzx).xyz,((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx).xyz));r0.z=nativeValue107.z;
vec4 nativeValue108=-((r0).zzzz);r5.w=nativeValue108.w;
vec4 nativeValue109=((r3).xyzx)*((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww);r3.xyz=nativeValue109.xyz;
vec4 nativeValue110=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r3.w=nativeValue110.w;
vec4 nativeValue111=((r3).xyzw)+((r5).xyzw);r3.xyzw=nativeValue111.xyzw;
vec4 nativeValue112=((r3).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz));r5.xyz=nativeValue112.xyz;
vec4 nativeValue113=fma(-((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy),(r3).zxyz,-((r5).xyzx));r5.xyz=nativeValue113.xyz;
vec4 nativeValue114=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r3).xyzx,(r5).xyzx);r3.xyz=nativeValue114.xyz;
vec4 nativeValue115=fma((r3).wwww,-((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx),(r3).xyzx);r3.xyz=nativeValue115.xyz;
vec4 nativeValue116=((r3).xyzx)+(-((r4).xyzx));r2.xyz=nativeValue116.xyz;
vec4 nativeValue117=(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)))+((C_cb0[90]).xxxx);r0.y=nativeValue117.y;
vec4 nativeValue118=intBitsToFloat(sourceFtoi((r0).yyyy));r0.z=nativeValue118.z;
vec4 nativeValue119=uintBitsToFloat(uvec4(greaterThanEqual(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r0).zzzz))),floatBitsToInt(uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)))))))*0xffffffffu);r0.z=nativeValue119.z;
if(floatBitsToUint((r0).zzzz).x!=0u){
vec4 nativeValue120=trunc((r0).yyyy);r0.y=nativeValue120.y;
vec4 nativeValue121=fma((r0).yyyy,(C_cb0[93]).xxxx,(C_cb0[91]).xxxx);r0.y=nativeValue121.y;
vec4 nativeValue122=((r0).yyyy)+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.z=nativeValue122.z;
vec4 nativeValue123=uintBitsToFloat(sourceFtou((r0).yyzy));r0.yz=nativeValue123.yz;
vec4 nativeValue124=sourceLoad_t0(floatBitsToUint((r0).zzzz)).xyzw;r3.xyz=nativeValue124.xyz;
vec4 nativeValue125=sourceLoad_t0(floatBitsToUint((r0).yyyy)).xwyz;r0.y=nativeValue125.y;
vec4 nativeValue126=((r2).xyzx)+(-((r3).xyzx));r3.xyz=nativeValue126.xyz;
vec4 nativeValue127=vec4(dot(((r3).xyzx).xyz,((r3).xyzx).xyz));r0.z=nativeValue127.z;
vec4 nativeValue128=sqrt((r0).zzzz);r0.z=nativeValue128.z;
vec4 nativeValue129=((r0).zzzz)+((r0).yyyy);r3.x=nativeValue129.x;
}else{
vec4 nativeValue130=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r3.x=nativeValue130.x;
}
vec4 nativeValue131=uintBitsToFloat((floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx))<<(floatBitsToUint(uintBitsToFloat(uvec4(0x00000002u,0x00000002u,0x00000002u,0x00000002u)))&uvec4(31u)));r0.y=nativeValue131.y;
vec4 nativeValue132=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint((r0).xxxx)));r0.x=nativeValue132.x;
vec4 nativeValue133=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r3.y=nativeValue133.y;
uint nativeUavAddress134=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress134<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress134]=(r3).yyyx;
vec4 nativeValue135=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000000u)))));r3.xyz=nativeValue135.xyz;
uint nativeUavAddress136=(floatBitsToUint((r3).xxxx)).x;
if(nativeUavAddress136<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress136]=(r2).xyzw;
uint nativeUavAddress137=(floatBitsToUint((r3).yyyy)).x;
if(nativeUavAddress137<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress137]=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));
vec4 nativeValue138=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.x=nativeValue138.x;
vec4 nativeValue139=fma((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x2f800000u,0x2f800000u)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f800000u,0x00000000u)));r1.zw=nativeValue139.zw;
uint nativeUavAddress140=(floatBitsToUint((r3).zzzz)).x;
if(nativeUavAddress140<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress140]=(r1).xyzw;
}
return;
}

void main(){d2SourceCompute();}
