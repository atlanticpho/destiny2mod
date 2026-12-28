#version 430
layout(local_size_x=64,local_size_y=1,local_size_z=1)in;
uniform vec4 C_cb0[166];
uniform vec4 C_cb9[64];
uniform vec4 C_cb10[2];
layout(std430,binding=0)writeonly buffer OriginalUav_u0{vec4 nativeU_u0[];};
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
vec4 r0,r1,r2,r3,r4,r5,r6,r7;
vec4 nativeValue0=(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)))+((C_cb0[89]).xxxx);r0.x=nativeValue0.x;
vec4 nativeValue1=uintBitsToFloat(sourceFtou((r0).xxxx));r0.x=nativeValue1.x;
vec4 nativeValue2=uintBitsToFloat(uvec4(lessThan(floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx),floatBitsToUint((r0).xxxx)))*0xffffffffu);r0.x=nativeValue2.x;
if(floatBitsToUint((r0).xxxx).x!=0u){
vec4 nativeValue3=uintBitsToFloat(sourceFtou((C_cb0[92]).xxxx));r0.x=nativeValue3.x;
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
vec4 nativeValue27=vec4(floatBitsToUint((r2).xxxx));r2.x=nativeValue27.x;
vec4 nativeValue28=((r2).xxxx)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r1.w=nativeValue28.w;
vec4 nativeValue29=((r0).wwww)+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.w=nativeValue29.w;
vec4 nativeValue30=((r0).wwww)/((C_cb0[89]).xxxx);r0.w=nativeValue30.w;
vec4 nativeValue31=(-((r0).wwww))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r2.x=nativeValue31.x;
vec4 nativeValue32=((r2).xxxx)*((C_cb0[22]).xxxx);r2.x=nativeValue32.x;
vec4 nativeValue33=((r2).xxxx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r2.w=nativeValue33.w;
vec4 nativeValue34=uintBitsToFloat(uvec4(lessThan((C_cb0[160]).xxxx,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u))))*0xffffffffu);r3.x=nativeValue34.x;
if(floatBitsToUint((r3).xxxx).x!=0u){
vec4 nativeValue35=(C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx;r3.xyz=nativeValue35.xyz;
}else{
vec4 nativeValue36=uintBitsToFloat(uvec4(lessThan((C_cb0[160]).xxxx,uintBitsToFloat(uvec4(0x3fc00000u,0x3fc00000u,0x3fc00000u,0x3fc00000u))))*0xffffffffu);r3.w=nativeValue36.w;
if(floatBitsToUint((r3).wwww).x!=0u){
vec4 nativeValue37=(-((C_cb0[163]).xyzx))+((C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx);r4.xyz=nativeValue37.xyz;
vec4 nativeValue38=fma((r0).wwww,(r4).xyzx,(C_cb0[163]).xyzx);r3.xyz=nativeValue38.xyz;
}else{
vec4 nativeValue39=(-((C_cb0[163]).xyzx))+((C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx);r4.xyz=nativeValue39.xyz;
vec4 nativeValue40=((C_cb0[163]).xyzx)+(-((C_cb0[164]).xyzx));r5.xyz=nativeValue40.xyz;
vec4 nativeValue41=vec4(dot(((r4).xyzx).xyz,((r4).xyzx).xyz));r3.w=nativeValue41.w;
vec4 nativeValue42=sqrt((r3).wwww);r3.w=nativeValue42.w;
vec4 nativeValue43=sourceMax((r3).wwww,uintBitsToFloat(uvec4(0x3727c5acu,0x3727c5acu,0x3727c5acu,0x3727c5acu)));r3.w=nativeValue43.w;
vec4 nativeValue44=((r4).xyzx)/((r3).wwww);r4.xyz=nativeValue44.xyz;
vec4 nativeValue45=vec4(dot(((r5).xyzx).xyz,((r4).xyzx).xyz));r4.w=nativeValue45.w;
vec4 nativeValue46=((r4).wwww)+((r4).wwww);r4.w=nativeValue46.w;
vec4 nativeValue47=fma((r4).wwww,(r4).xyzx,-((r5).xyzx));r4.xyz=nativeValue47.xyz;
vec4 nativeValue48=vec4(dot(((r4).xyzx).xyz,((r4).xyzx).xyz));r4.w=nativeValue48.w;
vec4 nativeValue49=sqrt((r4).wwww);r4.w=nativeValue49.w;
vec4 nativeValue50=sourceMax((r4).wwww,uintBitsToFloat(uvec4(0x3727c5acu,0x3727c5acu,0x3727c5acu,0x3727c5acu)));r4.w=nativeValue50.w;
vec4 nativeValue51=((r4).xyzx)/((r4).wwww);r4.xyz=nativeValue51.xyz;
vec4 nativeValue52=fma((r4).xyzx,(r3).wwww,(C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx);r4.xyz=nativeValue52.xyz;
vec4 nativeValue53=((r4).xyzx)+(-((C_cb0[163]).xyzx));r4.xyz=nativeValue53.xyz;
vec4 nativeValue54=((r4).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r4.xyz=nativeValue54.xyz;
vec4 nativeValue55=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x40200000u,0x40200000u,0x40200000u,0x40200000u)),(C_cb0[160]).xxxx))*0xffffffffu);r3.w=nativeValue55.w;
if(floatBitsToUint((r3).wwww).x!=0u){
vec4 nativeValue56=vec4(dot(((r5).xyzx).xyz,((r5).xyzx).xyz));r3.w=nativeValue56.w;
vec4 nativeValue57=sqrt((r3).wwww);r3.w=nativeValue57.w;
vec4 nativeValue58=sourceMax((r3).wwww,uintBitsToFloat(uvec4(0x3727c5acu,0x3727c5acu,0x3727c5acu,0x3727c5acu)));r3.w=nativeValue58.w;
vec4 nativeValue59=((C_cb0[164]).xyzx)+(-((C_cb0[165]).xyzx));r6.xyz=nativeValue59.xyz;
vec4 nativeValue60=((r5).xyzx)/((r3).wwww);r7.xyz=nativeValue60.xyz;
vec4 nativeValue61=vec4(dot(((r6).xyzx).xyz,((r7).xyzx).xyz));r4.w=nativeValue61.w;
vec4 nativeValue62=((r4).wwww)+((r4).wwww);r4.w=nativeValue62.w;
vec4 nativeValue63=fma((r4).wwww,(r7).xyzx,-((r6).xyzx));r6.xyz=nativeValue63.xyz;
vec4 nativeValue64=vec4(dot(((r6).xyzx).xyz,((r6).xyzx).xyz));r4.w=nativeValue64.w;
vec4 nativeValue65=sqrt((r4).wwww);r4.w=nativeValue65.w;
vec4 nativeValue66=sourceMax((r4).wwww,uintBitsToFloat(uvec4(0x3727c5acu,0x3727c5acu,0x3727c5acu,0x3727c5acu)));r4.w=nativeValue66.w;
vec4 nativeValue67=((r6).xyzx)/((r4).wwww);r6.xyz=nativeValue67.xyz;
vec4 nativeValue68=fma((r6).xyzx,(r3).wwww,(C_cb0[163]).xyzx);r6.xyz=nativeValue68.xyz;
vec4 nativeValue69=((r6).xyzx)+(-((C_cb0[164]).xyzx));r6.xyz=nativeValue69.xyz;
vec4 nativeValue70=((r6).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r5.xyz=nativeValue70.xyz;
}
vec4 nativeValue71=((r0).wwww)*((r0).wwww);r3.w=nativeValue71.w;
vec4 nativeValue72=((r0).wwww)*((r3).wwww);r4.w=nativeValue72.w;
vec4 nativeValue73=((r3).wwww)*(uintBitsToFloat(uvec4(0x40400000u,0x40400000u,0x40400000u,0x40400000u)));r5.w=nativeValue73.w;
vec4 nativeValue74=fma((r4).wwww,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),-((r5).wwww));r6.x=nativeValue74.x;
vec4 nativeValue75=((r6).xxxx)+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r6.x=nativeValue75.x;
vec4 nativeValue76=fma((r4).wwww,uintBitsToFloat(uvec4(0xc0000000u,0xc0000000u,0xc0000000u,0xc0000000u)),(r5).wwww);r5.w=nativeValue76.w;
vec4 nativeValue77=fma(-((r3).wwww),uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r4).wwww);r4.w=nativeValue77.w;
vec4 nativeValue78=((r0).wwww)+((r4).wwww);r4.w=nativeValue78.w;
vec4 nativeValue79=fma((r3).wwww,(r0).wwww,-((r3).wwww));r0.w=nativeValue79.w;
vec4 nativeValue80=((r5).wwww)*((C_cb9[int(floatBitsToInt(r0).y)+0]).xxyz);r6.yzw=nativeValue80.yzw;
vec4 nativeValue81=fma((r6).xxxx,(C_cb0[163]).xyzx,(r6).yzwy);r6.xyz=nativeValue81.xyz;
vec4 nativeValue82=fma((r4).wwww,(r5).xyzx,(r6).xyzx);r5.xyz=nativeValue82.xyz;
vec4 nativeValue83=fma((r0).wwww,(r4).xyzx,(r5).xyzx);r3.xyz=nativeValue83.xyz;
}
}
vec4 nativeValue84=((C_cb9[int(floatBitsToInt(r0).z)+0]).zxyz)*((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy);r4.xyz=nativeValue84.xyz;
vec4 nativeValue85=fma((C_cb9[int(floatBitsToInt(r0).z)+0]).yzxy,(C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz,-((r4).xyzx));r4.xyz=nativeValue85.xyz;
vec4 nativeValue86=vec4(dot(((C_cb9[int(floatBitsToInt(r0).z)+0]).xyzx).xyz,((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx).xyz));r0.y=nativeValue86.y;
vec4 nativeValue87=-((r0).yyyy);r4.w=nativeValue87.w;
vec4 nativeValue88=(C_cb9[int(floatBitsToInt(r0).z)+0]).xyzx;r5.xyz=nativeValue88.xyz;
vec4 nativeValue89=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r5.w=nativeValue89.w;
vec4 nativeValue90=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r5).xyzw,(r4).xyzw);r4.xyzw=nativeValue90.xyzw;
vec4 nativeValue91=((r4).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz));r5.xyz=nativeValue91.xyz;
vec4 nativeValue92=fma(-((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy),(r4).zxyz,-((r5).xyzx));r5.xyz=nativeValue92.xyz;
vec4 nativeValue93=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r4).xyzx,(r5).xyzx);r4.xyz=nativeValue93.xyz;
vec4 nativeValue94=fma((r4).wwww,-((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx),(r4).xyzx);r4.xyz=nativeValue94.xyz;
vec4 nativeValue95=((r3).zxyz)*((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy);r5.xyz=nativeValue95.xyz;
vec4 nativeValue96=fma((r3).yzxy,(C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz,-((r5).xyzx));r5.xyz=nativeValue96.xyz;
vec4 nativeValue97=vec4(dot(((r3).xyzx).xyz,((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx).xyz));r0.y=nativeValue97.y;
vec4 nativeValue98=-((r0).yyyy);r5.w=nativeValue98.w;
vec4 nativeValue99=((r3).xyzx)*((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww);r3.xyz=nativeValue99.xyz;
vec4 nativeValue100=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r3.w=nativeValue100.w;
vec4 nativeValue101=((r3).xyzw)+((r5).xyzw);r3.xyzw=nativeValue101.xyzw;
vec4 nativeValue102=((r3).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz));r5.xyz=nativeValue102.xyz;
vec4 nativeValue103=fma(-((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy),(r3).zxyz,-((r5).xyzx));r5.xyz=nativeValue103.xyz;
vec4 nativeValue104=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r3).xyzx,(r5).xyzx);r3.xyz=nativeValue104.xyz;
vec4 nativeValue105=fma((r3).wwww,-((C_cb9[int(floatBitsToInt(r0).z)+32]).xxyz),(r3).xxyz);r0.yzw=nativeValue105.yzw;
vec4 nativeValue106=((r0).yzwy)+(-((r4).xyzx));r2.xyz=nativeValue106.xyz;
vec4 nativeValue107=(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)))+((C_cb0[90]).xxxx);r0.y=nativeValue107.y;
vec4 nativeValue108=intBitsToFloat(sourceFtoi((r0).yyyy));r0.z=nativeValue108.z;
vec4 nativeValue109=uintBitsToFloat(uvec4(greaterThanEqual(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r0).zzzz))),floatBitsToInt(uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)))))))*0xffffffffu);r0.z=nativeValue109.z;
if(floatBitsToUint((r0).zzzz).x!=0u){
vec4 nativeValue110=trunc((r0).yyyy);r0.y=nativeValue110.y;
vec4 nativeValue111=fma((r0).yyyy,(C_cb0[93]).xxxx,(C_cb0[91]).xxxx);r0.y=nativeValue111.y;
vec4 nativeValue112=((r0).yyyy)+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.z=nativeValue112.z;
vec4 nativeValue113=uintBitsToFloat(sourceFtou((r0).yyzy));r0.yz=nativeValue113.yz;
vec4 nativeValue114=sourceLoad_t0(floatBitsToUint((r0).zzzz)).xyzw;r3.xyz=nativeValue114.xyz;
vec4 nativeValue115=sourceLoad_t0(floatBitsToUint((r0).yyyy)).xwyz;r0.y=nativeValue115.y;
vec4 nativeValue116=((r2).xyzx)+(-((r3).xyzx));r3.xyz=nativeValue116.xyz;
vec4 nativeValue117=vec4(dot(((r3).xyzx).xyz,((r3).xyzx).xyz));r0.z=nativeValue117.z;
vec4 nativeValue118=sqrt((r0).zzzz);r0.z=nativeValue118.z;
vec4 nativeValue119=((r0).zzzz)+((r0).yyyy);r3.x=nativeValue119.x;
}else{
vec4 nativeValue120=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r3.x=nativeValue120.x;
}
vec4 nativeValue121=uintBitsToFloat((floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx))<<(floatBitsToUint(uintBitsToFloat(uvec4(0x00000002u,0x00000002u,0x00000002u,0x00000002u)))&uvec4(31u)));r0.y=nativeValue121.y;
vec4 nativeValue122=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint((r0).xxxx)));r0.x=nativeValue122.x;
vec4 nativeValue123=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r3.y=nativeValue123.y;
uint nativeUavAddress124=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress124<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress124]=(r3).yyyx;
vec4 nativeValue125=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000001u,0x00000002u,0x00000003u)))));r0.yzw=nativeValue125.yzw;
uint nativeUavAddress126=(floatBitsToUint((r0).yyyy)).x;
if(nativeUavAddress126<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress126]=(r2).xyzw;
uint nativeUavAddress127=(floatBitsToUint((r0).zzzz)).x;
if(nativeUavAddress127<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress127]=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));
vec4 nativeValue128=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x40000000u,0x00000000u));r1.xz=nativeValue128.xz;
uint nativeUavAddress129=(floatBitsToUint((r0).wwww)).x;
if(nativeUavAddress129<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress129]=(r1).xyzw;
}
return;
}

void main(){d2SourceCompute();}
