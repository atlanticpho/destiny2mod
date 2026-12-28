#version 430
layout(local_size_x=64,local_size_y=1,local_size_z=1)in;
uniform vec4 C_cb0[166];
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
vec4 r0,r1,r2,r3,r4,r5,r6,r7,r8,r9,r10;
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
vec4 nativeValue10=((r0).zzzz)+((C_cb0[19]).xxxx);r1.z=nativeValue10.z;
vec4 nativeValue11=((r1).zzzz)+((C_cb0[21]).xxxx);r0.w=nativeValue11.w;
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
vec4 nativeValue23=vec4(floatBitsToUint((r0).wwww));r2.x=nativeValue23.x;
vec4 nativeValue24=((r2).xxxx)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r1.w=nativeValue24.w;
vec4 nativeValue25=uintBitsToFloat(floatBitsToUint((r0).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.w=nativeValue25.w;
vec4 nativeValue26=vec4(floatBitsToUint((r0).wwww));r0.w=nativeValue26.w;
vec4 nativeValue27=((r0).wwww)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r2.x=nativeValue27.x;
vec4 nativeValue28=((r0).zzzz)+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.z=nativeValue28.z;
vec4 nativeValue29=((r0).zzzz)/((C_cb0[89]).xxxx);r0.z=nativeValue29.z;
vec4 nativeValue30=(-((r0).zzzz))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.w=nativeValue30.w;
vec4 nativeValue31=((r0).wwww)*((C_cb0[22]).xxxx);r0.w=nativeValue31.w;
vec4 nativeValue32=((r0).wwww)/((C_cb0[12]).yyyy);r3.w=nativeValue32.w;
vec4 nativeValue33=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))+((C_cb0[95]).xxxx);r0.w=nativeValue33.w;
vec4 nativeValue34=uintBitsToFloat(sourceFtou((r0).wwww));r0.w=nativeValue34.w;
vec4 nativeValue35=sourceLoad_t1(floatBitsToUint((r0).wwww)).xyzw;r4.xyz=nativeValue35.xyz;
vec4 nativeValue36=uintBitsToFloat(uvec4(lessThan((C_cb0[165]).xxxx,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u))))*0xffffffffu);r0.w=nativeValue36.w;
if(floatBitsToUint((r0).wwww).x==0u){
vec4 nativeValue37=uintBitsToFloat(uvec4(lessThan((C_cb0[165]).xxxx,uintBitsToFloat(uvec4(0x3fc00000u,0x3fc00000u,0x3fc00000u,0x3fc00000u))))*0xffffffffu);r0.w=nativeValue37.w;
if(floatBitsToUint((r0).wwww).x!=0u){
vec4 nativeValue38=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))+((C_cb0[96]).xxxx);r0.w=nativeValue38.w;
vec4 nativeValue39=uintBitsToFloat(sourceFtou((r0).wwww));r0.w=nativeValue39.w;
vec4 nativeValue40=sourceLoad_t2(floatBitsToUint((r0).wwww)).xyzw;r5.xyz=nativeValue40.xyz;
vec4 nativeValue41=((r4).xyzx)+(-((r5).xyzx));r6.xyz=nativeValue41.xyz;
vec4 nativeValue42=fma((r0).zzzz,(r6).xyzx,(r5).xyzx);r4.xyz=nativeValue42.xyz;
}else{
vec4 nativeValue43=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))+((C_cb0[96]).xxxx);r0.w=nativeValue43.w;
vec4 nativeValue44=uintBitsToFloat(sourceFtou((r0).wwww));r0.w=nativeValue44.w;
vec4 nativeValue45=sourceLoad_t2(floatBitsToUint((r0).wwww)).xyzw;r5.xyz=nativeValue45.xyz;
vec4 nativeValue46=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))+((C_cb0[97]).xxxx);r0.w=nativeValue46.w;
vec4 nativeValue47=uintBitsToFloat(sourceFtou((r0).wwww));r0.w=nativeValue47.w;
vec4 nativeValue48=sourceLoad_t3(floatBitsToUint((r0).wwww)).xyzw;r6.xyz=nativeValue48.xyz;
vec4 nativeValue49=((r4).xyzx)+(-((r5).xyzx));r7.xyz=nativeValue49.xyz;
vec4 nativeValue50=((r5).xyzx)+(-((r6).xyzx));r8.xyz=nativeValue50.xyz;
vec4 nativeValue51=vec4(dot(((r7).xyzx).xyz,((r7).xyzx).xyz));r0.w=nativeValue51.w;
vec4 nativeValue52=sqrt((r0).wwww);r0.w=nativeValue52.w;
vec4 nativeValue53=sourceMax((r0).wwww,uintBitsToFloat(uvec4(0x3727c5acu,0x3727c5acu,0x3727c5acu,0x3727c5acu)));r0.w=nativeValue53.w;
vec4 nativeValue54=((r7).xyzx)/((r0).wwww);r7.xyz=nativeValue54.xyz;
vec4 nativeValue55=vec4(dot(((r8).xyzx).xyz,((r7).xyzx).xyz));r4.w=nativeValue55.w;
vec4 nativeValue56=((r4).wwww)+((r4).wwww);r4.w=nativeValue56.w;
vec4 nativeValue57=fma((r4).wwww,(r7).xyzx,-((r8).xyzx));r7.xyz=nativeValue57.xyz;
vec4 nativeValue58=vec4(dot(((r7).xyzx).xyz,((r7).xyzx).xyz));r4.w=nativeValue58.w;
vec4 nativeValue59=sqrt((r4).wwww);r4.w=nativeValue59.w;
vec4 nativeValue60=sourceMax((r4).wwww,uintBitsToFloat(uvec4(0x3727c5acu,0x3727c5acu,0x3727c5acu,0x3727c5acu)));r4.w=nativeValue60.w;
vec4 nativeValue61=((r7).xyzx)/((r4).wwww);r7.xyz=nativeValue61.xyz;
vec4 nativeValue62=fma((r7).xyzx,(r0).wwww,(r4).xyzx);r7.xyz=nativeValue62.xyz;
vec4 nativeValue63=(-((r5).xyzx))+((r7).xyzx);r7.xyz=nativeValue63.xyz;
vec4 nativeValue64=((r7).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r7.xyz=nativeValue64.xyz;
vec4 nativeValue65=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x40200000u,0x40200000u,0x40200000u,0x40200000u)),(C_cb0[165]).xxxx))*0xffffffffu);r0.w=nativeValue65.w;
if(floatBitsToUint((r0).wwww).x!=0u){
vec4 nativeValue66=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))+((C_cb0[98]).xxxx);r0.w=nativeValue66.w;
vec4 nativeValue67=uintBitsToFloat(sourceFtou((r0).wwww));r0.w=nativeValue67.w;
vec4 nativeValue68=sourceLoad_t4(floatBitsToUint((r0).wwww)).xyzw;r9.xyz=nativeValue68.xyz;
vec4 nativeValue69=vec4(dot(((r8).xyzx).xyz,((r8).xyzx).xyz));r0.w=nativeValue69.w;
vec4 nativeValue70=sqrt((r0).wwww);r0.w=nativeValue70.w;
vec4 nativeValue71=sourceMax((r0).wwww,uintBitsToFloat(uvec4(0x3727c5acu,0x3727c5acu,0x3727c5acu,0x3727c5acu)));r0.w=nativeValue71.w;
vec4 nativeValue72=((r6).xyzx)+(-((r9).xyzx));r9.xyz=nativeValue72.xyz;
vec4 nativeValue73=((r8).xyzx)/((r0).wwww);r10.xyz=nativeValue73.xyz;
vec4 nativeValue74=vec4(dot(((r9).xyzx).xyz,((r10).xyzx).xyz));r4.w=nativeValue74.w;
vec4 nativeValue75=((r4).wwww)+((r4).wwww);r4.w=nativeValue75.w;
vec4 nativeValue76=fma((r4).wwww,(r10).xyzx,-((r9).xyzx));r9.xyz=nativeValue76.xyz;
vec4 nativeValue77=vec4(dot(((r9).xyzx).xyz,((r9).xyzx).xyz));r4.w=nativeValue77.w;
vec4 nativeValue78=sqrt((r4).wwww);r4.w=nativeValue78.w;
vec4 nativeValue79=sourceMax((r4).wwww,uintBitsToFloat(uvec4(0x3727c5acu,0x3727c5acu,0x3727c5acu,0x3727c5acu)));r4.w=nativeValue79.w;
vec4 nativeValue80=((r9).xyzx)/((r4).wwww);r9.xyz=nativeValue80.xyz;
vec4 nativeValue81=fma((r9).xyzx,(r0).wwww,(r5).xyzx);r9.xyz=nativeValue81.xyz;
vec4 nativeValue82=(-((r6).xyzx))+((r9).xyzx);r6.xyz=nativeValue82.xyz;
vec4 nativeValue83=((r6).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r8.xyz=nativeValue83.xyz;
}
vec4 nativeValue84=((r0).zzzz)*((r0).zzzz);r0.w=nativeValue84.w;
vec4 nativeValue85=((r0).zzzz)*((r0).wwww);r4.w=nativeValue85.w;
vec4 nativeValue86=((r0).wwww)*(uintBitsToFloat(uvec4(0x40400000u,0x40400000u,0x40400000u,0x40400000u)));r5.w=nativeValue86.w;
vec4 nativeValue87=fma((r4).wwww,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),-((r5).wwww));r6.x=nativeValue87.x;
vec4 nativeValue88=((r6).xxxx)+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r6.x=nativeValue88.x;
vec4 nativeValue89=fma((r4).wwww,uintBitsToFloat(uvec4(0xc0000000u,0xc0000000u,0xc0000000u,0xc0000000u)),(r5).wwww);r5.w=nativeValue89.w;
vec4 nativeValue90=fma(-((r0).wwww),uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r4).wwww);r4.w=nativeValue90.w;
vec4 nativeValue91=((r0).zzzz)+((r4).wwww);r4.w=nativeValue91.w;
vec4 nativeValue92=fma((r0).wwww,(r0).zzzz,-((r0).wwww));r0.z=nativeValue92.z;
vec4 nativeValue93=((r4).xxyz)*((r5).wwww);r6.yzw=nativeValue93.yzw;
vec4 nativeValue94=fma((r6).xxxx,(r5).xyzx,(r6).yzwy);r5.xyz=nativeValue94.xyz;
vec4 nativeValue95=fma((r4).wwww,(r8).xyzx,(r5).xyzx);r5.xyz=nativeValue95.xyz;
vec4 nativeValue96=fma((r0).zzzz,(r7).xyzx,(r5).xyzx);r4.xyz=nativeValue96.xyz;
}
}
vec4 nativeValue97=((C_cb9[int(floatBitsToInt(r0).y)+0]).zxyz)*((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy);r5.xyz=nativeValue97.xyz;
vec4 nativeValue98=fma((C_cb9[int(floatBitsToInt(r0).y)+0]).yzxy,(C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz,-((r5).xyzx));r5.xyz=nativeValue98.xyz;
vec4 nativeValue99=vec4(dot(((C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx).xyz,((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx).xyz));r0.z=nativeValue99.z;
vec4 nativeValue100=-((r0).zzzz);r5.w=nativeValue100.w;
vec4 nativeValue101=(C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx;r6.xyz=nativeValue101.xyz;
vec4 nativeValue102=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r6.w=nativeValue102.w;
vec4 nativeValue103=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r6).xyzw,(r5).xyzw);r5.xyzw=nativeValue103.xyzw;
vec4 nativeValue104=((r5).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz));r6.xyz=nativeValue104.xyz;
vec4 nativeValue105=fma(-((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy),(r5).zxyz,-((r6).xyzx));r6.xyz=nativeValue105.xyz;
vec4 nativeValue106=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r5).xyzx,(r6).xyzx);r5.xyz=nativeValue106.xyz;
vec4 nativeValue107=fma((r5).wwww,-((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx),(r5).xyzx);r5.xyz=nativeValue107.xyz;
vec4 nativeValue108=((r4).zxyz)*((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy);r6.xyz=nativeValue108.xyz;
vec4 nativeValue109=fma((r4).yzxy,(C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz,-((r6).xyzx));r6.xyz=nativeValue109.xyz;
vec4 nativeValue110=vec4(dot(((r4).xyzx).xyz,((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx).xyz));r0.z=nativeValue110.z;
vec4 nativeValue111=-((r0).zzzz);r6.w=nativeValue111.w;
vec4 nativeValue112=((r4).xyzx)*((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww);r4.xyz=nativeValue112.xyz;
vec4 nativeValue113=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r4.w=nativeValue113.w;
vec4 nativeValue114=((r4).xyzw)+((r6).xyzw);r4.xyzw=nativeValue114.xyzw;
vec4 nativeValue115=((r4).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz));r6.xyz=nativeValue115.xyz;
vec4 nativeValue116=fma(-((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy),(r4).zxyz,-((r6).xyzx));r6.xyz=nativeValue116.xyz;
vec4 nativeValue117=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r4).xyzx,(r6).xyzx);r4.xyz=nativeValue117.xyz;
vec4 nativeValue118=fma((r4).wwww,-((C_cb9[int(floatBitsToInt(r0).y)+32]).xxyz),(r4).xxyz);r0.yzw=nativeValue118.yzw;
vec4 nativeValue119=((r0).yzwy)+(-((r5).xyzx));r4.xyz=nativeValue119.xyz;
vec4 nativeValue120=(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)))+((C_cb0[90]).xxxx);r0.y=nativeValue120.y;
vec4 nativeValue121=intBitsToFloat(sourceFtoi((r0).yyyy));r0.z=nativeValue121.z;
vec4 nativeValue122=uintBitsToFloat(uvec4(greaterThanEqual(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r0).zzzz))),floatBitsToInt(uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)))))))*0xffffffffu);r0.z=nativeValue122.z;
if(floatBitsToUint((r0).zzzz).x!=0u){
vec4 nativeValue123=trunc((r0).yyyy);r0.y=nativeValue123.y;
vec4 nativeValue124=fma((r0).yyyy,(C_cb0[93]).xxxx,(C_cb0[91]).xxxx);r0.y=nativeValue124.y;
vec4 nativeValue125=((r0).yyyy)+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.z=nativeValue125.z;
vec4 nativeValue126=uintBitsToFloat(sourceFtou((r0).yyzy));r0.yz=nativeValue126.yz;
vec4 nativeValue127=sourceLoad_t0(floatBitsToUint((r0).zzzz)).xyzw;r5.xyz=nativeValue127.xyz;
vec4 nativeValue128=sourceLoad_t0(floatBitsToUint((r0).yyyy)).xwyz;r0.y=nativeValue128.y;
vec4 nativeValue129=((r4).xyzx)+(-((r5).xyzx));r5.xyz=nativeValue129.xyz;
vec4 nativeValue130=vec4(dot(((r5).xyzx).xyz,((r5).xyzx).xyz));r0.z=nativeValue130.z;
vec4 nativeValue131=sqrt((r0).zzzz);r0.z=nativeValue131.z;
vec4 nativeValue132=((r0).zzzz)+((r0).yyyy);r5.x=nativeValue132.x;
}else{
vec4 nativeValue133=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r5.x=nativeValue133.x;
}
vec4 nativeValue134=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000005u,0x00000005u,0x00000005u,0x00000005u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).xxxx));r0.x=nativeValue134.x;
vec4 nativeValue135=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r5.y=nativeValue135.y;
uint nativeUavAddress136=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress136<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress136]=(r5).yyyx;
vec4 nativeValue137=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r5.xyzw=nativeValue137.xyzw;
vec4 nativeValue138=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r4.w=nativeValue138.w;
uint nativeUavAddress139=(floatBitsToUint((r5).xxxx)).x;
if(nativeUavAddress139<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress139]=(r4).xyzw;
vec4 nativeValue140=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r3.xyz=nativeValue140.xyz;
uint nativeUavAddress141=(floatBitsToUint((r5).yyyy)).x;
if(nativeUavAddress141<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress141]=(r3).xyzw;
vec4 nativeValue142=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.xy=nativeValue142.xy;
uint nativeUavAddress143=(floatBitsToUint((r5).zzzz)).x;
if(nativeUavAddress143<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress143]=(r1).xyzw;
vec4 nativeValue144=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.yzw=nativeValue144.yzw;
uint nativeUavAddress145=(floatBitsToUint((r5).wwww)).x;
if(nativeUavAddress145<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress145]=(r2).xyzw;
}
return;
}

void main(){d2SourceCompute();}
