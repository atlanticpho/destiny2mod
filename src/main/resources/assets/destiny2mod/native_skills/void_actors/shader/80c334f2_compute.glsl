#version 430
layout(local_size_x=64,local_size_y=1,local_size_z=1)in;
uniform vec4 C_cb0[153];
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
vec4 nativeValue28=fma((r2).yyyy,uintBitsToFloat(uvec4(0x2e6fbefdu,0x30e2d2d2u,0x2f800000u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0xc0b83d0au,0x3f800000u,0x00000000u)));r3.xyz=nativeValue28.xyz;
vec4 nativeValue29=uintBitsToFloat(uvec4(greaterThanEqual((r2).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x4f570a3du,0x4f740da2u,0x4f800000u))))*0xffffffffu);r4.xyzw=nativeValue29.xyzw;
vec4 nativeValue30=uintBitsToFloat((floatBitsToUint((r4).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r4.xyzw=nativeValue30.xyzw;
vec4 nativeValue31=((r4).yzwy)+((r4).xyzx);r4.xyz=nativeValue31.xyz;
vec4 nativeValue32=((r4).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r4.xyz=nativeValue32.xyz;
vec4 nativeValue33=((r4).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r4.xyz=nativeValue33.xyz;
vec4 nativeValue34=fract((r4).xyzx);r4.xyz=nativeValue34.xyz;
vec4 nativeValue35=((r3).xxxy)*((r4).xxxy);r2.zw=nativeValue35.zw;
vec4 nativeValue36=((r2).zzzw)+((r2).zzzw);r2.zw=nativeValue36.zw;
vec4 nativeValue37=((r2).wwww)+((r2).zzzz);r2.z=nativeValue37.z;
vec4 nativeValue38=sourceSat(fma((r4).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r2).zzzz));r2.z=nativeValue38.z;
vec4 nativeValue39=fma((r2).zzzz,uintBitsToFloat(uvec4(0x3ecccccdu,0x3ecccccdu,0x3ecccccdu,0x3ecccccdu)),uintBitsToFloat(uvec4(0x3dcccccdu,0x3dcccccdu,0x3dcccccdu,0x3dcccccdu)));r2.z=nativeValue39.z;
vec4 nativeValue40=((r0).wwww)+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.w=nativeValue40.w;
vec4 nativeValue41=((r0).wwww)/((C_cb0[89]).xxxx);r0.w=nativeValue41.w;
vec4 nativeValue42=(-((r0).wwww))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r2.w=nativeValue42.w;
vec4 nativeValue43=((r2).wwww)*((C_cb0[22]).xxxx);r2.w=nativeValue43.w;
vec4 nativeValue44=((r2).wwww)/((r3).zzzz);r3.w=nativeValue44.w;
vec4 nativeValue45=uintBitsToFloat(floatBitsToUint((r2).xxxx)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r2.x=nativeValue45.x;
vec4 nativeValue46=vec4(floatBitsToUint((r2).xxxx));r2.w=nativeValue46.w;
vec4 nativeValue47=fma((r2).wwww,uintBitsToFloat(uvec4(0x30000000u,0x30000000u,0x30000000u,0x30000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r4.x=nativeValue47.x;
vec4 nativeValue48=uintBitsToFloat(floatBitsToUint((r2).xxxx)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r2.x=nativeValue48.x;
vec4 nativeValue49=vec4(floatBitsToUint((r2).xxxx));r2.w=nativeValue49.w;
vec4 nativeValue50=fma((r2).wwww,uintBitsToFloat(uvec4(0x30000000u,0x30000000u,0x30000000u,0x30000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r4.y=nativeValue50.y;
vec4 nativeValue51=uintBitsToFloat(floatBitsToUint((r2).xxxx)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r2.x=nativeValue51.x;
vec4 nativeValue52=vec4(floatBitsToUint((r2).xxxx));r2.x=nativeValue52.x;
vec4 nativeValue53=fma((r2).xxxx,uintBitsToFloat(uvec4(0x30000000u,0x30000000u,0x30000000u,0x30000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r4.z=nativeValue53.z;
vec4 nativeValue54=vec4(dot(((r4).xyzx).xyz,((r4).xyzx).xyz));r2.x=nativeValue54.x;
vec4 nativeValue55=inversesqrt((r2).xxxx);r2.x=nativeValue55.x;
vec4 nativeValue56=((r2).xxxx)*((r4).xyzx);r4.xyz=nativeValue56.xyz;
vec4 nativeValue57=((r4).xyzx)*(uintBitsToFloat(uvec4(0x3c23d70au,0x3c23d70au,0x3c23d70au,0x00000000u)));r4.xyz=nativeValue57.xyz;
vec4 nativeValue58=((r2).zzzz)*(uintBitsToFloat(uvec4(0x3f800000u,0x00000000u,0x00000000u,0x00000000u)));r2.xzw=nativeValue58.xzw;
vec4 nativeValue59=uintBitsToFloat(uvec4(lessThan((C_cb0[147]).xxxx,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u))))*0xffffffffu);r4.w=nativeValue59.w;
if(floatBitsToUint((r4).wwww).x!=0u){
vec4 nativeValue60=(C_cb9[int(floatBitsToInt(r0).y)+32]).xyzw;r5.xyzw=nativeValue60.xyzw;
vec4 nativeValue61=(C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx;r6.xyz=nativeValue61.xyz;
}else{
vec4 nativeValue62=uintBitsToFloat(uvec4(lessThan((C_cb0[147]).xxxx,uintBitsToFloat(uvec4(0x3fc00000u,0x3fc00000u,0x3fc00000u,0x3fc00000u))))*0xffffffffu);r4.w=nativeValue62.w;
if(floatBitsToUint((r4).wwww).x!=0u){
vec4 nativeValue63=(-((C_cb0[150]).xyzx))+((C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx);r7.xyz=nativeValue63.xyz;
vec4 nativeValue64=fma((r0).wwww,(r7).xyzx,(C_cb0[150]).xyzx);r6.xyz=nativeValue64.xyz;
vec4 nativeValue65=(-((C_cb0[149]).xyzw))+((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzw);r7.xyzw=nativeValue65.xyzw;
vec4 nativeValue66=fma((r0).wwww,(r7).xyzw,(C_cb0[149]).xyzw);r7.xyzw=nativeValue66.xyzw;
vec4 nativeValue67=vec4(dot(((r7).xyzw).xyzw,((r7).xyzw).xyzw));r4.w=nativeValue67.w;
vec4 nativeValue68=inversesqrt((r4).wwww);r4.w=nativeValue68.w;
vec4 nativeValue69=((r4).wwww)*((r7).xyzw);r5.xyzw=nativeValue69.xyzw;
}else{
vec4 nativeValue70=(-((C_cb0[150]).xyzx))+((C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx);r7.xyz=nativeValue70.xyz;
vec4 nativeValue71=((C_cb0[150]).xyzx)+(-((C_cb0[151]).xyzx));r8.xyz=nativeValue71.xyz;
vec4 nativeValue72=vec4(dot(((r7).xyzx).xyz,((r7).xyzx).xyz));r4.w=nativeValue72.w;
vec4 nativeValue73=sqrt((r4).wwww);r4.w=nativeValue73.w;
vec4 nativeValue74=sourceMax((r4).wwww,uintBitsToFloat(uvec4(0x3727c5acu,0x3727c5acu,0x3727c5acu,0x3727c5acu)));r4.w=nativeValue74.w;
vec4 nativeValue75=((r7).xyzx)/((r4).wwww);r7.xyz=nativeValue75.xyz;
vec4 nativeValue76=vec4(dot(((r8).xyzx).xyz,((r7).xyzx).xyz));r6.w=nativeValue76.w;
vec4 nativeValue77=((r6).wwww)+((r6).wwww);r6.w=nativeValue77.w;
vec4 nativeValue78=fma((r6).wwww,(r7).xyzx,-((r8).xyzx));r7.xyz=nativeValue78.xyz;
vec4 nativeValue79=vec4(dot(((r7).xyzx).xyz,((r7).xyzx).xyz));r6.w=nativeValue79.w;
vec4 nativeValue80=sqrt((r6).wwww);r6.w=nativeValue80.w;
vec4 nativeValue81=sourceMax((r6).wwww,uintBitsToFloat(uvec4(0x3727c5acu,0x3727c5acu,0x3727c5acu,0x3727c5acu)));r6.w=nativeValue81.w;
vec4 nativeValue82=((r7).xyzx)/((r6).wwww);r7.xyz=nativeValue82.xyz;
vec4 nativeValue83=fma((r7).xyzx,(r4).wwww,(C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx);r7.xyz=nativeValue83.xyz;
vec4 nativeValue84=((r7).xyzx)+(-((C_cb0[150]).xyzx));r7.xyz=nativeValue84.xyz;
vec4 nativeValue85=((r7).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r7.xyz=nativeValue85.xyz;
vec4 nativeValue86=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x40200000u,0x40200000u,0x40200000u,0x40200000u)),(C_cb0[147]).xxxx))*0xffffffffu);r4.w=nativeValue86.w;
if(floatBitsToUint((r4).wwww).x!=0u){
vec4 nativeValue87=vec4(dot(((r8).xyzx).xyz,((r8).xyzx).xyz));r4.w=nativeValue87.w;
vec4 nativeValue88=sqrt((r4).wwww);r4.w=nativeValue88.w;
vec4 nativeValue89=sourceMax((r4).wwww,uintBitsToFloat(uvec4(0x3727c5acu,0x3727c5acu,0x3727c5acu,0x3727c5acu)));r4.w=nativeValue89.w;
vec4 nativeValue90=((C_cb0[151]).xyzx)+(-((C_cb0[152]).xyzx));r9.xyz=nativeValue90.xyz;
vec4 nativeValue91=((r8).xyzx)/((r4).wwww);r10.xyz=nativeValue91.xyz;
vec4 nativeValue92=vec4(dot(((r9).xyzx).xyz,((r10).xyzx).xyz));r6.w=nativeValue92.w;
vec4 nativeValue93=((r6).wwww)+((r6).wwww);r6.w=nativeValue93.w;
vec4 nativeValue94=fma((r6).wwww,(r10).xyzx,-((r9).xyzx));r9.xyz=nativeValue94.xyz;
vec4 nativeValue95=vec4(dot(((r9).xyzx).xyz,((r9).xyzx).xyz));r6.w=nativeValue95.w;
vec4 nativeValue96=sqrt((r6).wwww);r6.w=nativeValue96.w;
vec4 nativeValue97=sourceMax((r6).wwww,uintBitsToFloat(uvec4(0x3727c5acu,0x3727c5acu,0x3727c5acu,0x3727c5acu)));r6.w=nativeValue97.w;
vec4 nativeValue98=((r9).xyzx)/((r6).wwww);r9.xyz=nativeValue98.xyz;
vec4 nativeValue99=fma((r9).xyzx,(r4).wwww,(C_cb0[150]).xyzx);r9.xyz=nativeValue99.xyz;
vec4 nativeValue100=((r9).xyzx)+(-((C_cb0[151]).xyzx));r9.xyz=nativeValue100.xyz;
vec4 nativeValue101=((r9).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r8.xyz=nativeValue101.xyz;
}
vec4 nativeValue102=((r0).wwww)*((r0).wwww);r4.w=nativeValue102.w;
vec4 nativeValue103=((r0).wwww)*((r4).wwww);r6.w=nativeValue103.w;
vec4 nativeValue104=((r4).wwww)*(uintBitsToFloat(uvec4(0x40400000u,0x40400000u,0x40400000u,0x40400000u)));r7.w=nativeValue104.w;
vec4 nativeValue105=fma((r6).wwww,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),-((r7).wwww));r8.w=nativeValue105.w;
vec4 nativeValue106=((r8).wwww)+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r8.w=nativeValue106.w;
vec4 nativeValue107=fma((r6).wwww,uintBitsToFloat(uvec4(0xc0000000u,0xc0000000u,0xc0000000u,0xc0000000u)),(r7).wwww);r7.w=nativeValue107.w;
vec4 nativeValue108=fma(-((r4).wwww),uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r6).wwww);r6.w=nativeValue108.w;
vec4 nativeValue109=((r0).wwww)+((r6).wwww);r6.w=nativeValue109.w;
vec4 nativeValue110=fma((r4).wwww,(r0).wwww,-((r4).wwww));r4.w=nativeValue110.w;
vec4 nativeValue111=((r7).wwww)*((C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx);r9.xyz=nativeValue111.xyz;
vec4 nativeValue112=fma((r8).wwww,(C_cb0[150]).xyzx,(r9).xyzx);r9.xyz=nativeValue112.xyz;
vec4 nativeValue113=fma((r6).wwww,(r8).xyzx,(r9).xyzx);r8.xyz=nativeValue113.xyz;
vec4 nativeValue114=fma((r4).wwww,(r7).xyzx,(r8).xyzx);r6.xyz=nativeValue114.xyz;
vec4 nativeValue115=(-((C_cb0[149]).xyzw))+((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzw);r7.xyzw=nativeValue115.xyzw;
vec4 nativeValue116=fma((r0).wwww,(r7).xyzw,(C_cb0[149]).xyzw);r7.xyzw=nativeValue116.xyzw;
vec4 nativeValue117=vec4(dot(((r7).xyzw).xyzw,((r7).xyzw).xyzw));r0.y=nativeValue117.y;
vec4 nativeValue118=inversesqrt((r0).yyyy);r0.y=nativeValue118.y;
vec4 nativeValue119=((r0).yyyy)*((r7).xyzw);r5.xyzw=nativeValue119.xyzw;
}
}
vec4 nativeValue120=((C_cb9[int(floatBitsToInt(r0).z)+0]).zxyz)*((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy);r7.xyz=nativeValue120.xyz;
vec4 nativeValue121=fma((C_cb9[int(floatBitsToInt(r0).z)+0]).yzxy,(C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz,-((r7).xyzx));r7.xyz=nativeValue121.xyz;
vec4 nativeValue122=vec4(dot(((C_cb9[int(floatBitsToInt(r0).z)+0]).xyzx).xyz,((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx).xyz));r0.y=nativeValue122.y;
vec4 nativeValue123=-((r0).yyyy);r7.w=nativeValue123.w;
vec4 nativeValue124=(C_cb9[int(floatBitsToInt(r0).z)+0]).xyzx;r8.xyz=nativeValue124.xyz;
vec4 nativeValue125=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r8.w=nativeValue125.w;
vec4 nativeValue126=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r8).xyzw,(r7).xyzw);r7.xyzw=nativeValue126.xyzw;
vec4 nativeValue127=((r7).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz));r8.xyz=nativeValue127.xyz;
vec4 nativeValue128=fma(-((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy),(r7).zxyz,-((r8).xyzx));r8.xyz=nativeValue128.xyz;
vec4 nativeValue129=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r7).xyzx,(r8).xyzx);r7.xyz=nativeValue129.xyz;
vec4 nativeValue130=fma((r7).wwww,-((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx),(r7).xyzx);r7.xyz=nativeValue130.xyz;
vec4 nativeValue131=((r5).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz));r8.xyz=nativeValue131.xyz;
vec4 nativeValue132=fma(-((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy),(r5).zxyz,-((r8).xyzx));r8.xyz=nativeValue132.xyz;
vec4 nativeValue133=vec4(dot((-((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx)).xyz,((r5).xyzx).xyz));r0.y=nativeValue133.y;
vec4 nativeValue134=-((r0).yyyy);r9.w=nativeValue134.w;
vec4 nativeValue135=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r5).xyzx,(r8).xyzx);r9.xyz=nativeValue135.xyz;
vec4 nativeValue136=(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x3f800000u)))*((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzw);r8.xyzw=nativeValue136.xyzw;
vec4 nativeValue137=fma((r5).wwww,(r8).xyzw,(r9).xyzw);r5.xyzw=nativeValue137.xyzw;
vec4 nativeValue138=((r6).zxyz)*((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy);r8.xyz=nativeValue138.xyz;
vec4 nativeValue139=fma((r6).yzxy,(C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz,-((r8).xyzx));r8.xyz=nativeValue139.xyz;
vec4 nativeValue140=vec4(dot(((r6).xyzx).xyz,((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx).xyz));r0.y=nativeValue140.y;
vec4 nativeValue141=-((r0).yyyy);r8.w=nativeValue141.w;
vec4 nativeValue142=((r6).xyzx)*((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww);r6.xyz=nativeValue142.xyz;
vec4 nativeValue143=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r6.w=nativeValue143.w;
vec4 nativeValue144=((r6).xyzw)+((r8).xyzw);r6.xyzw=nativeValue144.xyzw;
vec4 nativeValue145=((r6).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz));r8.xyz=nativeValue145.xyz;
vec4 nativeValue146=fma(-((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy),(r6).zxyz,-((r8).xyzx));r8.xyz=nativeValue146.xyz;
vec4 nativeValue147=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r6).xyzx,(r8).xyzx);r6.xyz=nativeValue147.xyz;
vec4 nativeValue148=fma((r6).wwww,-((C_cb9[int(floatBitsToInt(r0).z)+32]).xxyz),(r6).xxyz);r0.yzw=nativeValue148.yzw;
vec4 nativeValue149=((r0).yyzw)+(-((r7).xxyz));r0.yzw=nativeValue149.yzw;
vec4 nativeValue150=((r4).zxyz)*(-((r5).yzxy));r6.xyz=nativeValue150.xyz;
vec4 nativeValue151=fma((r4).yzxy,-((r5).zxyz),-((r6).xyzx));r6.xyz=nativeValue151.xyz;
vec4 nativeValue152=vec4(dot(((r4).xyzx).xyz,(-((r5).xyzx)).xyz));r4.w=nativeValue152.w;
vec4 nativeValue153=-((r4).wwww);r6.w=nativeValue153.w;
vec4 nativeValue154=((r4).xyzx)*((r5).wwww);r4.xyz=nativeValue154.xyz;
vec4 nativeValue155=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r4.w=nativeValue155.w;
vec4 nativeValue156=((r4).xyzw)+((r6).xyzw);r4.xyzw=nativeValue156.xyzw;
vec4 nativeValue157=((r4).yzxy)*((r5).zxyz);r6.xyz=nativeValue157.xyz;
vec4 nativeValue158=fma((r5).yzxy,(r4).zxyz,-((r6).xyzx));r6.xyz=nativeValue158.xyz;
vec4 nativeValue159=fma((r5).wwww,(r4).xyzx,(r6).xyzx);r4.xyz=nativeValue159.xyz;
vec4 nativeValue160=fma((r4).wwww,(r5).xyzx,(r4).xyzx);r4.xyz=nativeValue160.xyz;
vec4 nativeValue161=((r0).yzwy)+((r4).xyzx);r4.xyz=nativeValue161.xyz;
vec4 nativeValue162=((r2).wwxx)*(-((r5).zxyx));r6.xyzw=nativeValue162.xyzw;
vec4 nativeValue163=fma(-((r2).wxww),-((r5).yzxy),(r6).xyzx);r7.xyz=nativeValue163.xyz;
vec4 nativeValue164=-((r6).wwww);r7.w=nativeValue164.w;
vec4 nativeValue165=((r2).xzwx)*((r5).wwww);r6.xyz=nativeValue165.xyz;
vec4 nativeValue166=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r6.w=nativeValue166.w;
vec4 nativeValue167=((r6).xyzw)+((r7).xyzw);r6.xyzw=nativeValue167.xyzw;
vec4 nativeValue168=((r5).zzxy)*((r6).yyzx);r0.yzw=nativeValue168.yzw;
vec4 nativeValue169=fma((r5).yyzx,(r6).zzxy,-((r0).yyzw));r0.yzw=nativeValue169.yzw;
vec4 nativeValue170=fma((r5).wwww,(r6).xxyz,(r0).yyzw);r0.yzw=nativeValue170.yzw;
vec4 nativeValue171=fma((r6).wwww,(r5).xxyz,(r0).yyzw);r0.yzw=nativeValue171.yzw;
vec4 nativeValue172=fma((C_cb0[143]).xyzx,uintBitsToFloat(uvec4(0x41a00000u,0x41a00000u,0x41a00000u,0x00000000u)),(r0).yzwy);r3.xyz=nativeValue172.xyz;
vec4 nativeValue173=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000003u,0x00000003u,0x00000003u,0x00000003u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).xxxx));r0.x=nativeValue173.x;
uint nativeUavAddress174=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress174<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress174]=(r3).xyzw;
vec4 nativeValue175=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000001u,0x00000002u,0x00000000u)))));r0.yz=nativeValue175.yz;
vec4 nativeValue176=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r4.w=nativeValue176.w;
uint nativeUavAddress177=(floatBitsToUint((r0).yyyy)).x;
if(nativeUavAddress177<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress177]=(r4).xyzw;
vec4 nativeValue178=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.x=nativeValue178.x;
vec4 nativeValue179=fma((r2).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x2f800000u,0x2f800000u)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f800000u,0x00000000u)));r1.zw=nativeValue179.zw;
uint nativeUavAddress180=(floatBitsToUint((r0).zzzz)).x;
if(nativeUavAddress180<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress180]=(r1).xyzw;
}
return;
}

void main(){d2SourceCompute();}
