#version 430
layout(local_size_x=64,local_size_y=1,local_size_z=1)in;
uniform vec4 C_cb0[144];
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
vec4 r0,r1,r2,r3,r4,r5,r6,r7,r8,r9,r10,r11,r12;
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
vec4 nativeValue30=((r2).yyzy)*(uintBitsToFloat(uvec4(0x2f800000u,0x00000000u,0x2f800000u,0x00000000u)));r3.xz=nativeValue30.xz;
vec4 nativeValue31=fma((r2).yyyy,uintBitsToFloat(uvec4(0x2d23d70au,0x2d23d70au,0x2d23d70au,0x2d23d70au)),uintBitsToFloat(uvec4(0x3c23d70au,0x3c23d70au,0x3c23d70au,0x3c23d70au)));r2.y=nativeValue31.y;
vec4 nativeValue32=fma((r2).zzzz,uintBitsToFloat(uvec4(0x2ecccccdu,0x30b15f16u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0xc0915f16u,0x00000000u,0x00000000u)));r4.xy=nativeValue32.xy;
vec4 nativeValue33=uintBitsToFloat(uvec4(greaterThanEqual((r2).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x4f62221du,0x4f800000u,0x00000000u))))*0xffffffffu);r5.xyz=nativeValue33.xyz;
vec4 nativeValue34=uintBitsToFloat((floatBitsToUint((r5).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r5.xyz=nativeValue34.xyz;
vec4 nativeValue35=((r5).yyyz)+((r5).xxxy);r2.zw=nativeValue35.zw;
vec4 nativeValue36=((r2).zzzw)+(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x358637bdu,0x358637bdu)));r2.zw=nativeValue36.zw;
vec4 nativeValue37=((r2).zzzw)*(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f000000u,0x3f000000u)));r2.zw=nativeValue37.zw;
vec4 nativeValue38=fract((r2).zzzw);r2.zw=nativeValue38.zw;
vec4 nativeValue39=((r4).xxxy)*((r2).zzzw);r2.zw=nativeValue39.zw;
vec4 nativeValue40=((r2).zzzw)*(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x40000000u,0x40000000u)));r2.zw=nativeValue40.zw;
vec4 nativeValue41=((r2).wwww)+((r2).zzzz);r2.z=nativeValue41.z;
vec4 nativeValue42=sourceSat(((r2).zzzz)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu))));r2.z=nativeValue42.z;
vec4 nativeValue43=fma((r2).zzzz,uintBitsToFloat(uvec4(0x3f400000u,0x3f400000u,0x3f400000u,0x3f400000u)),uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)));r1.w=nativeValue43.w;
vec4 nativeValue44=((r0).wwww)+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.w=nativeValue44.w;
vec4 nativeValue45=((r0).wwww)/((C_cb0[89]).xxxx);r0.w=nativeValue45.w;
vec4 nativeValue46=(-((r0).wwww))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r2.z=nativeValue46.z;
vec4 nativeValue47=((r2).zzzz)*((C_cb0[22]).xxxx);r2.z=nativeValue47.z;
vec4 nativeValue48=((r2).zzzz)/((r1).wwww);r4.w=nativeValue48.w;
vec4 nativeValue49=uintBitsToFloat(floatBitsToUint((r2).xxxx)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r2.x=nativeValue49.x;
vec4 nativeValue50=vec4(floatBitsToUint((r2).xxxx));r2.z=nativeValue50.z;
vec4 nativeValue51=fma((r2).zzzz,uintBitsToFloat(uvec4(0x30000000u,0x30000000u,0x30000000u,0x30000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r5.x=nativeValue51.x;
vec4 nativeValue52=uintBitsToFloat(floatBitsToUint((r2).xxxx)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r2.x=nativeValue52.x;
vec4 nativeValue53=vec4(floatBitsToUint((r2).xxxx));r2.z=nativeValue53.z;
vec4 nativeValue54=fma((r2).zzzz,uintBitsToFloat(uvec4(0x30000000u,0x30000000u,0x30000000u,0x30000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r5.y=nativeValue54.y;
vec4 nativeValue55=uintBitsToFloat(floatBitsToUint((r2).xxxx)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r2.x=nativeValue55.x;
vec4 nativeValue56=vec4(floatBitsToUint((r2).xxxx));r2.x=nativeValue56.x;
vec4 nativeValue57=fma((r2).xxxx,uintBitsToFloat(uvec4(0x30000000u,0x30000000u,0x30000000u,0x30000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r5.z=nativeValue57.z;
vec4 nativeValue58=vec4(dot(((r5).xyzx).xyz,((r5).xyzx).xyz));r2.x=nativeValue58.x;
vec4 nativeValue59=inversesqrt((r2).xxxx);r2.x=nativeValue59.x;
vec4 nativeValue60=((r2).xxxx)*((r5).xxyz);r2.xzw=nativeValue60.xzw;
vec4 nativeValue61=((r2).yyyy)*((r2).xzwx);r2.xyz=nativeValue61.xyz;
vec4 nativeValue62=vec4(dot(((r2).xyzx).xyz,((r2).xyzx).xyz));r2.w=nativeValue62.w;
vec4 nativeValue63=inversesqrt((r2).wwww);r2.w=nativeValue63.w;
vec4 nativeValue64=((r2).wwww)*((r2).xyzx);r5.xyz=nativeValue64.xyz;
vec4 nativeValue65=((r5).xyzx)*(uintBitsToFloat(uvec4(0x3c23d70au,0x3c23d70au,0x3c23d70au,0x00000000u)));r5.xyz=nativeValue65.xyz;
vec4 nativeValue66=uintBitsToFloat(uvec4(lessThan((C_cb0[138]).xxxx,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u))))*0xffffffffu);r2.w=nativeValue66.w;
if(floatBitsToUint((r2).wwww).x!=0u){
vec4 nativeValue67=(C_cb9[int(floatBitsToInt(r0).y)+32]).xyzw;r6.xyzw=nativeValue67.xyzw;
vec4 nativeValue68=(C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx;r7.xyz=nativeValue68.xyz;
}else{
vec4 nativeValue69=uintBitsToFloat(uvec4(lessThan((C_cb0[138]).xxxx,uintBitsToFloat(uvec4(0x3fc00000u,0x3fc00000u,0x3fc00000u,0x3fc00000u))))*0xffffffffu);r2.w=nativeValue69.w;
if(floatBitsToUint((r2).wwww).x!=0u){
vec4 nativeValue70=(-((C_cb0[141]).xyzx))+((C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx);r8.xyz=nativeValue70.xyz;
vec4 nativeValue71=fma((r0).wwww,(r8).xyzx,(C_cb0[141]).xyzx);r7.xyz=nativeValue71.xyz;
vec4 nativeValue72=(-((C_cb0[140]).xyzw))+((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzw);r8.xyzw=nativeValue72.xyzw;
vec4 nativeValue73=fma((r0).wwww,(r8).xyzw,(C_cb0[140]).xyzw);r8.xyzw=nativeValue73.xyzw;
vec4 nativeValue74=vec4(dot(((r8).xyzw).xyzw,((r8).xyzw).xyzw));r2.w=nativeValue74.w;
vec4 nativeValue75=inversesqrt((r2).wwww);r2.w=nativeValue75.w;
vec4 nativeValue76=((r2).wwww)*((r8).xyzw);r6.xyzw=nativeValue76.xyzw;
}else{
vec4 nativeValue77=(-((C_cb0[141]).xyzx))+((C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx);r8.xyz=nativeValue77.xyz;
vec4 nativeValue78=((C_cb0[141]).xyzx)+(-((C_cb0[142]).xyzx));r9.xyz=nativeValue78.xyz;
vec4 nativeValue79=vec4(dot(((r8).xyzx).xyz,((r8).xyzx).xyz));r2.w=nativeValue79.w;
vec4 nativeValue80=sqrt((r2).wwww);r2.w=nativeValue80.w;
vec4 nativeValue81=sourceMax((r2).wwww,uintBitsToFloat(uvec4(0x3727c5acu,0x3727c5acu,0x3727c5acu,0x3727c5acu)));r2.w=nativeValue81.w;
vec4 nativeValue82=((r8).xyzx)/((r2).wwww);r10.xyz=nativeValue82.xyz;
vec4 nativeValue83=vec4(dot(((r9).xyzx).xyz,((r10).xyzx).xyz));r3.y=nativeValue83.y;
vec4 nativeValue84=((r3).yyyy)+((r3).yyyy);r3.y=nativeValue84.y;
vec4 nativeValue85=fma((r3).yyyy,(r10).xyzx,-((r9).xyzx));r10.xyz=nativeValue85.xyz;
vec4 nativeValue86=vec4(dot(((r10).xyzx).xyz,((r10).xyzx).xyz));r3.y=nativeValue86.y;
vec4 nativeValue87=sqrt((r3).yyyy);r3.y=nativeValue87.y;
vec4 nativeValue88=sourceMax((r3).yyyy,uintBitsToFloat(uvec4(0x3727c5acu,0x3727c5acu,0x3727c5acu,0x3727c5acu)));r3.y=nativeValue88.y;
vec4 nativeValue89=((r10).xyzx)/((r3).yyyy);r10.xyz=nativeValue89.xyz;
vec4 nativeValue90=fma((r10).xyzx,(r2).wwww,(C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx);r10.xyz=nativeValue90.xyz;
vec4 nativeValue91=((r10).xyzx)+(-((C_cb0[141]).xyzx));r10.xyz=nativeValue91.xyz;
vec4 nativeValue92=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x40200000u,0x40200000u,0x40200000u,0x40200000u)),(C_cb0[138]).xxxx))*0xffffffffu);r2.w=nativeValue92.w;
if(floatBitsToUint((r2).wwww).x!=0u){
vec4 nativeValue93=vec4(dot(((r9).xyzx).xyz,((r9).xyzx).xyz));r2.w=nativeValue93.w;
vec4 nativeValue94=sqrt((r2).wwww);r2.w=nativeValue94.w;
vec4 nativeValue95=sourceMax((r2).wwww,uintBitsToFloat(uvec4(0x3727c5acu,0x3727c5acu,0x3727c5acu,0x3727c5acu)));r2.w=nativeValue95.w;
vec4 nativeValue96=((C_cb0[142]).xyzx)+(-((C_cb0[143]).xyzx));r11.xyz=nativeValue96.xyz;
vec4 nativeValue97=((r9).xyzx)/((r2).wwww);r12.xyz=nativeValue97.xyz;
vec4 nativeValue98=vec4(dot(((r11).xyzx).xyz,((r12).xyzx).xyz));r3.y=nativeValue98.y;
vec4 nativeValue99=((r3).yyyy)+((r3).yyyy);r3.y=nativeValue99.y;
vec4 nativeValue100=fma((r3).yyyy,(r12).xyzx,-((r11).xyzx));r11.xyz=nativeValue100.xyz;
vec4 nativeValue101=vec4(dot(((r11).xyzx).xyz,((r11).xyzx).xyz));r3.y=nativeValue101.y;
vec4 nativeValue102=sqrt((r3).yyyy);r3.y=nativeValue102.y;
vec4 nativeValue103=sourceMax((r3).yyyy,uintBitsToFloat(uvec4(0x3727c5acu,0x3727c5acu,0x3727c5acu,0x3727c5acu)));r3.y=nativeValue103.y;
vec4 nativeValue104=((r11).xyzx)/((r3).yyyy);r11.xyz=nativeValue104.xyz;
vec4 nativeValue105=fma((r11).xyzx,(r2).wwww,(C_cb0[141]).xyzx);r11.xyz=nativeValue105.xyz;
vec4 nativeValue106=((r11).xyzx)+(-((C_cb0[142]).xyzx));r11.xyz=nativeValue106.xyz;
vec4 nativeValue107=((r11).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r11.xyz=nativeValue107.xyz;
}else{
vec4 nativeValue108=(r9).xyzx;r11.xyz=nativeValue108.xyz;
}
vec4 nativeValue109=(-((r9).xyzx))+((r11).xyzx);r11.xyz=nativeValue109.xyz;
vec4 nativeValue110=fma((r11).xyzx,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x00000000u)),(r9).xyzx);r9.xyz=nativeValue110.xyz;
vec4 nativeValue111=fma((r10).xyzx,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)),-((r8).xyzx));r10.xyz=nativeValue111.xyz;
vec4 nativeValue112=fma((r10).xyzx,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x00000000u)),(r8).xyzx);r8.xyz=nativeValue112.xyz;
vec4 nativeValue113=((r0).wwww)*((r0).wwww);r2.w=nativeValue113.w;
vec4 nativeValue114=((r0).wwww)*((r2).wwww);r3.y=nativeValue114.y;
vec4 nativeValue115=((r2).wwww)*(uintBitsToFloat(uvec4(0x40400000u,0x40400000u,0x40400000u,0x40400000u)));r5.w=nativeValue115.w;
vec4 nativeValue116=fma((r3).yyyy,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),-((r5).wwww));r7.w=nativeValue116.w;
vec4 nativeValue117=((r7).wwww)+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r7.w=nativeValue117.w;
vec4 nativeValue118=fma((r3).yyyy,uintBitsToFloat(uvec4(0xc0000000u,0xc0000000u,0xc0000000u,0xc0000000u)),(r5).wwww);r5.w=nativeValue118.w;
vec4 nativeValue119=fma(-((r2).wwww),uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r3).yyyy);r3.y=nativeValue119.y;
vec4 nativeValue120=((r0).wwww)+((r3).yyyy);r3.y=nativeValue120.y;
vec4 nativeValue121=fma((r2).wwww,(r0).wwww,-((r2).wwww));r2.w=nativeValue121.w;
vec4 nativeValue122=((r5).wwww)*((C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx);r10.xyz=nativeValue122.xyz;
vec4 nativeValue123=fma((r7).wwww,(C_cb0[141]).xyzx,(r10).xyzx);r10.xyz=nativeValue123.xyz;
vec4 nativeValue124=fma((r3).yyyy,(r9).xyzx,(r10).xyzx);r9.xyz=nativeValue124.xyz;
vec4 nativeValue125=fma((r2).wwww,(r8).xyzx,(r9).xyzx);r7.xyz=nativeValue125.xyz;
vec4 nativeValue126=(-((C_cb0[140]).xyzw))+((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzw);r8.xyzw=nativeValue126.xyzw;
vec4 nativeValue127=fma((r0).wwww,(r8).xyzw,(C_cb0[140]).xyzw);r8.xyzw=nativeValue127.xyzw;
vec4 nativeValue128=vec4(dot(((r8).xyzw).xyzw,((r8).xyzw).xyzw));r0.y=nativeValue128.y;
vec4 nativeValue129=inversesqrt((r0).yyyy);r0.y=nativeValue129.y;
vec4 nativeValue130=((r0).yyyy)*((r8).xyzw);r6.xyzw=nativeValue130.xyzw;
}
}
vec4 nativeValue131=((C_cb9[int(floatBitsToInt(r0).z)+0]).zxyz)*((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy);r8.xyz=nativeValue131.xyz;
vec4 nativeValue132=fma((C_cb9[int(floatBitsToInt(r0).z)+0]).yzxy,(C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz,-((r8).xyzx));r8.xyz=nativeValue132.xyz;
vec4 nativeValue133=vec4(dot(((C_cb9[int(floatBitsToInt(r0).z)+0]).xyzx).xyz,((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx).xyz));r0.y=nativeValue133.y;
vec4 nativeValue134=-((r0).yyyy);r8.w=nativeValue134.w;
vec4 nativeValue135=(C_cb9[int(floatBitsToInt(r0).z)+0]).xyzx;r9.xyz=nativeValue135.xyz;
vec4 nativeValue136=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r9.w=nativeValue136.w;
vec4 nativeValue137=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r9).xyzw,(r8).xyzw);r8.xyzw=nativeValue137.xyzw;
vec4 nativeValue138=((r8).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz));r9.xyz=nativeValue138.xyz;
vec4 nativeValue139=fma(-((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy),(r8).zxyz,-((r9).xyzx));r9.xyz=nativeValue139.xyz;
vec4 nativeValue140=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r8).xyzx,(r9).xyzx);r8.xyz=nativeValue140.xyz;
vec4 nativeValue141=fma((r8).wwww,-((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx),(r8).xyzx);r8.xyz=nativeValue141.xyz;
vec4 nativeValue142=((r6).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz));r9.xyz=nativeValue142.xyz;
vec4 nativeValue143=fma(-((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy),(r6).zxyz,-((r9).xyzx));r9.xyz=nativeValue143.xyz;
vec4 nativeValue144=vec4(dot((-((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx)).xyz,((r6).xyzx).xyz));r0.y=nativeValue144.y;
vec4 nativeValue145=-((r0).yyyy);r10.w=nativeValue145.w;
vec4 nativeValue146=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r6).xyzx,(r9).xyzx);r10.xyz=nativeValue146.xyz;
vec4 nativeValue147=(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x3f800000u)))*((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzw);r9.xyzw=nativeValue147.xyzw;
vec4 nativeValue148=fma((r6).wwww,(r9).xyzw,(r10).xyzw);r6.xyzw=nativeValue148.xyzw;
vec4 nativeValue149=((r7).zxyz)*((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy);r9.xyz=nativeValue149.xyz;
vec4 nativeValue150=fma((r7).yzxy,(C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz,-((r9).xyzx));r9.xyz=nativeValue150.xyz;
vec4 nativeValue151=vec4(dot(((r7).xyzx).xyz,((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx).xyz));r0.y=nativeValue151.y;
vec4 nativeValue152=-((r0).yyyy);r9.w=nativeValue152.w;
vec4 nativeValue153=((r7).xyzx)*((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww);r7.xyz=nativeValue153.xyz;
vec4 nativeValue154=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r7.w=nativeValue154.w;
vec4 nativeValue155=((r7).xyzw)+((r9).xyzw);r7.xyzw=nativeValue155.xyzw;
vec4 nativeValue156=((r7).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz));r9.xyz=nativeValue156.xyz;
vec4 nativeValue157=fma(-((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy),(r7).zxyz,-((r9).xyzx));r9.xyz=nativeValue157.xyz;
vec4 nativeValue158=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r7).xyzx,(r9).xyzx);r7.xyz=nativeValue158.xyz;
vec4 nativeValue159=fma((r7).wwww,-((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx),(r7).xyzx);r7.xyz=nativeValue159.xyz;
vec4 nativeValue160=((r7).xyzx)+(-((r8).xyzx));r7.xyz=nativeValue160.xyz;
vec4 nativeValue161=((r2).zxyz)*(-((r6).yzxy));r8.xyz=nativeValue161.xyz;
vec4 nativeValue162=fma((r2).yzxy,-((r6).zxyz),-((r8).xyzx));r8.xyz=nativeValue162.xyz;
vec4 nativeValue163=vec4(dot(((r2).xyzx).xyz,(-((r6).xyzx)).xyz));r0.y=nativeValue163.y;
vec4 nativeValue164=-((r0).yyyy);r8.w=nativeValue164.w;
vec4 nativeValue165=((r2).xyzx)*((r6).wwww);r2.xyz=nativeValue165.xyz;
vec4 nativeValue166=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.w=nativeValue166.w;
vec4 nativeValue167=((r2).xyzw)+((r8).xyzw);r2.xyzw=nativeValue167.xyzw;
vec4 nativeValue168=((r2).yzxy)*((r6).zxyz);r8.xyz=nativeValue168.xyz;
vec4 nativeValue169=fma((r6).yzxy,(r2).zxyz,-((r8).xyzx));r8.xyz=nativeValue169.xyz;
vec4 nativeValue170=fma((r6).wwww,(r2).xyzx,(r8).xyzx);r2.xyz=nativeValue170.xyz;
vec4 nativeValue171=fma((r2).wwww,(r6).xyzx,(r2).xyzx);r2.xyz=nativeValue171.xyz;
vec4 nativeValue172=((r7).xyzx)+((r2).xyzx);r4.xyz=nativeValue172.xyz;
vec4 nativeValue173=((r5).zxyz)*(-((r6).yzxy));r2.xyz=nativeValue173.xyz;
vec4 nativeValue174=fma((r5).yzxy,-((r6).zxyz),-((r2).xyzx));r2.xyz=nativeValue174.xyz;
vec4 nativeValue175=vec4(dot(((r5).xyzx).xyz,(-((r6).xyzx)).xyz));r0.y=nativeValue175.y;
vec4 nativeValue176=-((r0).yyyy);r2.w=nativeValue176.w;
vec4 nativeValue177=((r5).xyzx)*((r6).wwww);r5.xyz=nativeValue177.xyz;
vec4 nativeValue178=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r5.w=nativeValue178.w;
vec4 nativeValue179=((r2).xyzw)+((r5).xyzw);r2.xyzw=nativeValue179.xyzw;
vec4 nativeValue180=((r2).yzxy)*((r6).zxyz);r5.xyz=nativeValue180.xyz;
vec4 nativeValue181=fma((r6).yzxy,(r2).zxyz,-((r5).xyzx));r5.xyz=nativeValue181.xyz;
vec4 nativeValue182=fma((r6).wwww,(r2).xyzx,(r5).xyzx);r2.xyz=nativeValue182.xyz;
vec4 nativeValue183=fma((r2).wwww,(r6).xyzx,(r2).xyzx);r2.xyz=nativeValue183.xyz;
vec4 nativeValue184=((r4).zxyz)*(-((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy));r5.xyz=nativeValue184.xyz;
vec4 nativeValue185=fma((r4).yzxy,-((C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz),-((r5).xyzx));r5.xyz=nativeValue185.xyz;
vec4 nativeValue186=vec4(dot(((r4).xyzx).xyz,(-((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx)).xyz));r0.y=nativeValue186.y;
vec4 nativeValue187=-((r0).yyyy);r5.w=nativeValue187.w;
vec4 nativeValue188=((r4).xyzx)*((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww);r6.xyz=nativeValue188.xyz;
vec4 nativeValue189=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r6.w=nativeValue189.w;
vec4 nativeValue190=((r5).xyzw)+((r6).xyzw);r5.xyzw=nativeValue190.xyzw;
vec4 nativeValue191=((r5).yzxy)*((C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz);r6.xyz=nativeValue191.xyz;
vec4 nativeValue192=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy,(r5).zxyz,-((r6).xyzx));r6.xyz=nativeValue192.xyz;
vec4 nativeValue193=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r5).xyzx,(r6).xyzx);r5.xyz=nativeValue193.xyz;
vec4 nativeValue194=fma((r5).wwww,(C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx,(r5).xyzx);r5.xyz=nativeValue194.xyz;
vec4 nativeValue195=((r5).xxyz)+((C_cb9[int(floatBitsToInt(r0).z)+0]).xxyz);r0.yzw=nativeValue195.yzw;
vec4 nativeValue196=((r0).yyzw)+(-((C_cb12[7]).xxyz));r0.yzw=nativeValue196.yzw;
vec4 nativeValue197=vec4(dot(((r0).yzwy).xyz,((r0).yzwy).xyz));r0.y=nativeValue197.y;
vec4 nativeValue198=sqrt((r0).yyyy);r2.w=nativeValue198.w;
vec4 nativeValue199=uintBitsToFloat((floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx))<<(floatBitsToUint(uintBitsToFloat(uvec4(0x00000002u,0x00000002u,0x00000002u,0x00000002u)))&uvec4(31u)));r0.y=nativeValue199.y;
vec4 nativeValue200=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint((r0).xxxx)));r0.x=nativeValue200.x;
uint nativeUavAddress201=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress201<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress201]=(r2).xyzw;
vec4 nativeValue202=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000001u,0x00000002u,0x00000003u)))));r0.yzw=nativeValue202.yzw;
uint nativeUavAddress203=(floatBitsToUint((r0).yyyy)).x;
if(nativeUavAddress203<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress203]=(r4).xyzw;
vec4 nativeValue204=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.xy=nativeValue204.xy;
uint nativeUavAddress205=(floatBitsToUint((r0).zzzz)).x;
if(nativeUavAddress205<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress205]=(r1).xyzw;
vec4 nativeValue206=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r3.w=nativeValue206.w;
uint nativeUavAddress207=(floatBitsToUint((r0).wwww)).x;
if(nativeUavAddress207<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress207]=(r3).xzww;
}
return;
}

void main(){d2SourceCompute();}
