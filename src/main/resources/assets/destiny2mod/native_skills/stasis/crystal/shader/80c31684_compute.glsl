#version 430
layout(local_size_x=64,local_size_y=1,local_size_z=1)in;
uniform vec4 C_cb0[153];
uniform vec4 C_cb12[8];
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
vec4 r0,r1,r2,r3,r4,r5,r6,r7,r8,r9,r10,r11;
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
vec4 nativeValue30=uintBitsToFloat(floatBitsToUint((r2).xxxx)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r2.x=nativeValue30.x;
vec4 nativeValue31=vec4(floatBitsToUint((r2).xxxx));r2.w=nativeValue31.w;
vec4 nativeValue32=((r2).zwzz)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x00000000u,0x00000000u)));r3.xy=nativeValue32.xy;
vec4 nativeValue33=((r2).yyyy)*(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x2f345d10u,0x2f800000u)));r1.zw=nativeValue33.zw;
vec4 nativeValue34=fma((r2).yyyy,uintBitsToFloat(uvec4(0x2dcccccdu,0xaf33a2f0u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0xbd4ccccdu,0x3f7f45d0u,0x00000000u,0x00000000u)));r4.xy=nativeValue34.xy;
vec4 nativeValue35=((r1).wwww)*((r1).wwww);r2.w=nativeValue35.w;
vec4 nativeValue36=fma((r4).yyyy,(r2).wwww,(r1).zzzz);r2.w=nativeValue36.w;
vec4 nativeValue37=sourceMin((r2).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r2.w=nativeValue37.w;
vec4 nativeValue38=fma((r2).wwww,uintBitsToFloat(uvec4(0x3e19999au,0x3e19999au,0x3e19999au,0x3e19999au)),uintBitsToFloat(uvec4(0x3d4ccccdu,0x3d4ccccdu,0x3d4ccccdu,0x3d4ccccdu)));r2.w=nativeValue38.w;
vec4 nativeValue39=fma((r2).zzzz,uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)),uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.z=nativeValue39.z;
vec4 nativeValue40=fma((r2).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x2ea50657u,0x3048420fu,0x2f129931u)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0xbf90e6c9u,0x3edacd9fu)));r4.yzw=nativeValue40.yzw;
vec4 nativeValue41=uintBitsToFloat(uvec4(greaterThanEqual((r2).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x4ece81aau,0x4f1c28f6u,0x4f800000u))))*0xffffffffu);r5.xyzw=nativeValue41.xyzw;
vec4 nativeValue42=uintBitsToFloat((floatBitsToUint((r5).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r5.xyzw=nativeValue42.xyzw;
vec4 nativeValue43=((r5).yzwy)+((r5).xyzx);r5.xyz=nativeValue43.xyz;
vec4 nativeValue44=((r5).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r5.xyz=nativeValue44.xyz;
vec4 nativeValue45=((r5).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r5.xyz=nativeValue45.xyz;
vec4 nativeValue46=fract((r5).xyzx);r5.xyz=nativeValue46.xyz;
vec4 nativeValue47=((r4).yyzw)*((r5).xxyz);r4.yzw=nativeValue47.yzw;
vec4 nativeValue48=((r4).yyzy)+((r4).yyzy);r2.yz=nativeValue48.yz;
vec4 nativeValue49=((r2).zzzz)+((r2).yyyy);r2.y=nativeValue49.y;
vec4 nativeValue50=sourceSat(fma((r4).wwww,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r2).yyyy));r2.y=nativeValue50.y;
vec4 nativeValue51=fma((r2).yyyy,uintBitsToFloat(uvec4(0x40c00000u,0x40c00000u,0x40c00000u,0x40c00000u)),uintBitsToFloat(uvec4(0xc0400000u,0xc0400000u,0xc0400000u,0xc0400000u)));r5.w=nativeValue51.w;
vec4 nativeValue52=((r0).wwww)+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.w=nativeValue52.w;
vec4 nativeValue53=((r0).wwww)/((C_cb0[89]).xxxx);r0.w=nativeValue53.w;
vec4 nativeValue54=(-((r0).wwww))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r2.y=nativeValue54.y;
vec4 nativeValue55=((r2).yyyy)*((C_cb0[22]).xxxx);r2.y=nativeValue55.y;
vec4 nativeValue56=((r2).yyyy)/((r1).zzzz);r5.z=nativeValue56.z;
vec4 nativeValue57=uintBitsToFloat(floatBitsToUint((r2).xxxx)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r2.x=nativeValue57.x;
vec4 nativeValue58=vec4(floatBitsToUint((r2).xxxx));r2.y=nativeValue58.y;
vec4 nativeValue59=fma((r2).yyyy,uintBitsToFloat(uvec4(0x30000000u,0x30000000u,0x30000000u,0x30000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r6.x=nativeValue59.x;
vec4 nativeValue60=uintBitsToFloat(floatBitsToUint((r2).xxxx)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r2.x=nativeValue60.x;
vec4 nativeValue61=vec4(floatBitsToUint((r2).xxxx));r2.y=nativeValue61.y;
vec4 nativeValue62=fma((r2).yyyy,uintBitsToFloat(uvec4(0x30000000u,0x30000000u,0x30000000u,0x30000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r6.y=nativeValue62.y;
vec4 nativeValue63=uintBitsToFloat(floatBitsToUint((r2).xxxx)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r2.x=nativeValue63.x;
vec4 nativeValue64=vec4(floatBitsToUint((r2).xxxx));r2.x=nativeValue64.x;
vec4 nativeValue65=fma((r2).xxxx,uintBitsToFloat(uvec4(0x30000000u,0x30000000u,0x30000000u,0x30000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r6.z=nativeValue65.z;
vec4 nativeValue66=vec4(dot(((r6).xyzx).xyz,((r6).xyzx).xyz));r2.x=nativeValue66.x;
vec4 nativeValue67=inversesqrt((r2).xxxx);r2.x=nativeValue67.x;
vec4 nativeValue68=((r2).xxxx)*((r6).xyzx);r2.xyz=nativeValue68.xyz;
vec4 nativeValue69=((r2).wwww)*((r2).xyzx);r2.xyz=nativeValue69.xyz;
vec4 nativeValue70=vec4(dot(((r2).xyzx).xyz,((r2).xyzx).xyz));r2.w=nativeValue70.w;
vec4 nativeValue71=inversesqrt((r2).wwww);r2.w=nativeValue71.w;
vec4 nativeValue72=((r2).wwww)*((r2).xxyz);r4.yzw=nativeValue72.yzw;
vec4 nativeValue73=((r4).yyzw)*(uintBitsToFloat(uvec4(0x00000000u,0x3dcccccdu,0x3dcccccdu,0x3dcccccdu)));r4.yzw=nativeValue73.yzw;
vec4 nativeValue74=uintBitsToFloat(uvec4(lessThan((C_cb0[147]).xxxx,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u))))*0xffffffffu);r2.w=nativeValue74.w;
if(floatBitsToUint((r2).wwww).x!=0u){
vec4 nativeValue75=(C_cb9[int(floatBitsToInt(r0).y)+32]).xyzw;r6.xyzw=nativeValue75.xyzw;
vec4 nativeValue76=(C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx;r7.xyz=nativeValue76.xyz;
}else{
vec4 nativeValue77=uintBitsToFloat(uvec4(lessThan((C_cb0[147]).xxxx,uintBitsToFloat(uvec4(0x3fc00000u,0x3fc00000u,0x3fc00000u,0x3fc00000u))))*0xffffffffu);r2.w=nativeValue77.w;
if(floatBitsToUint((r2).wwww).x!=0u){
vec4 nativeValue78=(-((C_cb0[150]).xyzx))+((C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx);r8.xyz=nativeValue78.xyz;
vec4 nativeValue79=fma((r0).wwww,(r8).xyzx,(C_cb0[150]).xyzx);r7.xyz=nativeValue79.xyz;
vec4 nativeValue80=(-((C_cb0[149]).xyzw))+((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzw);r8.xyzw=nativeValue80.xyzw;
vec4 nativeValue81=fma((r0).wwww,(r8).xyzw,(C_cb0[149]).xyzw);r8.xyzw=nativeValue81.xyzw;
vec4 nativeValue82=vec4(dot(((r8).xyzw).xyzw,((r8).xyzw).xyzw));r2.w=nativeValue82.w;
vec4 nativeValue83=inversesqrt((r2).wwww);r2.w=nativeValue83.w;
vec4 nativeValue84=((r2).wwww)*((r8).xyzw);r6.xyzw=nativeValue84.xyzw;
}else{
vec4 nativeValue85=(-((C_cb0[150]).xyzx))+((C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx);r8.xyz=nativeValue85.xyz;
vec4 nativeValue86=((C_cb0[150]).xyzx)+(-((C_cb0[151]).xyzx));r9.xyz=nativeValue86.xyz;
vec4 nativeValue87=vec4(dot(((r8).xyzx).xyz,((r8).xyzx).xyz));r2.w=nativeValue87.w;
vec4 nativeValue88=sqrt((r2).wwww);r2.w=nativeValue88.w;
vec4 nativeValue89=sourceMax((r2).wwww,uintBitsToFloat(uvec4(0x3727c5acu,0x3727c5acu,0x3727c5acu,0x3727c5acu)));r2.w=nativeValue89.w;
vec4 nativeValue90=((r8).xyzx)/((r2).wwww);r8.xyz=nativeValue90.xyz;
vec4 nativeValue91=vec4(dot(((r9).xyzx).xyz,((r8).xyzx).xyz));r7.w=nativeValue91.w;
vec4 nativeValue92=((r7).wwww)+((r7).wwww);r7.w=nativeValue92.w;
vec4 nativeValue93=fma((r7).wwww,(r8).xyzx,-((r9).xyzx));r8.xyz=nativeValue93.xyz;
vec4 nativeValue94=vec4(dot(((r8).xyzx).xyz,((r8).xyzx).xyz));r7.w=nativeValue94.w;
vec4 nativeValue95=sqrt((r7).wwww);r7.w=nativeValue95.w;
vec4 nativeValue96=sourceMax((r7).wwww,uintBitsToFloat(uvec4(0x3727c5acu,0x3727c5acu,0x3727c5acu,0x3727c5acu)));r7.w=nativeValue96.w;
vec4 nativeValue97=((r8).xyzx)/((r7).wwww);r8.xyz=nativeValue97.xyz;
vec4 nativeValue98=fma((r8).xyzx,(r2).wwww,(C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx);r8.xyz=nativeValue98.xyz;
vec4 nativeValue99=((r8).xyzx)+(-((C_cb0[150]).xyzx));r8.xyz=nativeValue99.xyz;
vec4 nativeValue100=((r8).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r8.xyz=nativeValue100.xyz;
vec4 nativeValue101=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x40200000u,0x40200000u,0x40200000u,0x40200000u)),(C_cb0[147]).xxxx))*0xffffffffu);r2.w=nativeValue101.w;
if(floatBitsToUint((r2).wwww).x!=0u){
vec4 nativeValue102=vec4(dot(((r9).xyzx).xyz,((r9).xyzx).xyz));r2.w=nativeValue102.w;
vec4 nativeValue103=sqrt((r2).wwww);r2.w=nativeValue103.w;
vec4 nativeValue104=sourceMax((r2).wwww,uintBitsToFloat(uvec4(0x3727c5acu,0x3727c5acu,0x3727c5acu,0x3727c5acu)));r2.w=nativeValue104.w;
vec4 nativeValue105=((C_cb0[151]).xyzx)+(-((C_cb0[152]).xyzx));r10.xyz=nativeValue105.xyz;
vec4 nativeValue106=((r9).xyzx)/((r2).wwww);r11.xyz=nativeValue106.xyz;
vec4 nativeValue107=vec4(dot(((r10).xyzx).xyz,((r11).xyzx).xyz));r7.w=nativeValue107.w;
vec4 nativeValue108=((r7).wwww)+((r7).wwww);r7.w=nativeValue108.w;
vec4 nativeValue109=fma((r7).wwww,(r11).xyzx,-((r10).xyzx));r10.xyz=nativeValue109.xyz;
vec4 nativeValue110=vec4(dot(((r10).xyzx).xyz,((r10).xyzx).xyz));r7.w=nativeValue110.w;
vec4 nativeValue111=sqrt((r7).wwww);r7.w=nativeValue111.w;
vec4 nativeValue112=sourceMax((r7).wwww,uintBitsToFloat(uvec4(0x3727c5acu,0x3727c5acu,0x3727c5acu,0x3727c5acu)));r7.w=nativeValue112.w;
vec4 nativeValue113=((r10).xyzx)/((r7).wwww);r10.xyz=nativeValue113.xyz;
vec4 nativeValue114=fma((r10).xyzx,(r2).wwww,(C_cb0[150]).xyzx);r10.xyz=nativeValue114.xyz;
vec4 nativeValue115=((r10).xyzx)+(-((C_cb0[151]).xyzx));r10.xyz=nativeValue115.xyz;
vec4 nativeValue116=((r10).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r9.xyz=nativeValue116.xyz;
}
vec4 nativeValue117=((r0).wwww)*((r0).wwww);r2.w=nativeValue117.w;
vec4 nativeValue118=((r0).wwww)*((r2).wwww);r7.w=nativeValue118.w;
vec4 nativeValue119=((r2).wwww)*(uintBitsToFloat(uvec4(0x40400000u,0x40400000u,0x40400000u,0x40400000u)));r8.w=nativeValue119.w;
vec4 nativeValue120=fma((r7).wwww,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),-((r8).wwww));r9.w=nativeValue120.w;
vec4 nativeValue121=((r9).wwww)+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r9.w=nativeValue121.w;
vec4 nativeValue122=fma((r7).wwww,uintBitsToFloat(uvec4(0xc0000000u,0xc0000000u,0xc0000000u,0xc0000000u)),(r8).wwww);r8.w=nativeValue122.w;
vec4 nativeValue123=fma(-((r2).wwww),uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r7).wwww);r7.w=nativeValue123.w;
vec4 nativeValue124=((r0).wwww)+((r7).wwww);r7.w=nativeValue124.w;
vec4 nativeValue125=fma((r2).wwww,(r0).wwww,-((r2).wwww));r2.w=nativeValue125.w;
vec4 nativeValue126=((r8).wwww)*((C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx);r10.xyz=nativeValue126.xyz;
vec4 nativeValue127=fma((r9).wwww,(C_cb0[150]).xyzx,(r10).xyzx);r10.xyz=nativeValue127.xyz;
vec4 nativeValue128=fma((r7).wwww,(r9).xyzx,(r10).xyzx);r9.xyz=nativeValue128.xyz;
vec4 nativeValue129=fma((r2).wwww,(r8).xyzx,(r9).xyzx);r7.xyz=nativeValue129.xyz;
vec4 nativeValue130=(-((C_cb0[149]).xyzw))+((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzw);r8.xyzw=nativeValue130.xyzw;
vec4 nativeValue131=fma((r0).wwww,(r8).xyzw,(C_cb0[149]).xyzw);r8.xyzw=nativeValue131.xyzw;
vec4 nativeValue132=vec4(dot(((r8).xyzw).xyzw,((r8).xyzw).xyzw));r0.y=nativeValue132.y;
vec4 nativeValue133=inversesqrt((r0).yyyy);r0.y=nativeValue133.y;
vec4 nativeValue134=((r0).yyyy)*((r8).xyzw);r6.xyzw=nativeValue134.xyzw;
}
}
vec4 nativeValue135=((C_cb9[int(floatBitsToInt(r0).z)+0]).zxyz)*((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy);r8.xyz=nativeValue135.xyz;
vec4 nativeValue136=fma((C_cb9[int(floatBitsToInt(r0).z)+0]).yzxy,(C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz,-((r8).xyzx));r8.xyz=nativeValue136.xyz;
vec4 nativeValue137=vec4(dot(((C_cb9[int(floatBitsToInt(r0).z)+0]).xyzx).xyz,((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx).xyz));r0.y=nativeValue137.y;
vec4 nativeValue138=-((r0).yyyy);r8.w=nativeValue138.w;
vec4 nativeValue139=(C_cb9[int(floatBitsToInt(r0).z)+0]).xyzx;r9.xyz=nativeValue139.xyz;
vec4 nativeValue140=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r9.w=nativeValue140.w;
vec4 nativeValue141=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r9).xyzw,(r8).xyzw);r8.xyzw=nativeValue141.xyzw;
vec4 nativeValue142=((r8).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz));r9.xyz=nativeValue142.xyz;
vec4 nativeValue143=fma(-((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy),(r8).zxyz,-((r9).xyzx));r9.xyz=nativeValue143.xyz;
vec4 nativeValue144=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r8).xyzx,(r9).xyzx);r8.xyz=nativeValue144.xyz;
vec4 nativeValue145=fma((r8).wwww,-((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx),(r8).xyzx);r8.xyz=nativeValue145.xyz;
vec4 nativeValue146=((r6).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz));r9.xyz=nativeValue146.xyz;
vec4 nativeValue147=fma(-((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy),(r6).zxyz,-((r9).xyzx));r9.xyz=nativeValue147.xyz;
vec4 nativeValue148=vec4(dot((-((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx)).xyz,((r6).xyzx).xyz));r0.y=nativeValue148.y;
vec4 nativeValue149=-((r0).yyyy);r10.w=nativeValue149.w;
vec4 nativeValue150=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r6).xyzx,(r9).xyzx);r10.xyz=nativeValue150.xyz;
vec4 nativeValue151=(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x3f800000u)))*((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzw);r9.xyzw=nativeValue151.xyzw;
vec4 nativeValue152=fma((r6).wwww,(r9).xyzw,(r10).xyzw);r6.xyzw=nativeValue152.xyzw;
vec4 nativeValue153=((r7).zxyz)*((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy);r9.xyz=nativeValue153.xyz;
vec4 nativeValue154=fma((r7).yzxy,(C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz,-((r9).xyzx));r9.xyz=nativeValue154.xyz;
vec4 nativeValue155=vec4(dot(((r7).xyzx).xyz,((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx).xyz));r0.y=nativeValue155.y;
vec4 nativeValue156=-((r0).yyyy);r9.w=nativeValue156.w;
vec4 nativeValue157=((r7).xyzx)*((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww);r7.xyz=nativeValue157.xyz;
vec4 nativeValue158=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r7.w=nativeValue158.w;
vec4 nativeValue159=((r7).xyzw)+((r9).xyzw);r7.xyzw=nativeValue159.xyzw;
vec4 nativeValue160=((r7).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz));r9.xyz=nativeValue160.xyz;
vec4 nativeValue161=fma(-((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy),(r7).zxyz,-((r9).xyzx));r9.xyz=nativeValue161.xyz;
vec4 nativeValue162=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r7).xyzx,(r9).xyzx);r7.xyz=nativeValue162.xyz;
vec4 nativeValue163=fma((r7).wwww,-((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx),(r7).xyzx);r7.xyz=nativeValue163.xyz;
vec4 nativeValue164=((r7).xyzx)+(-((r8).xyzx));r7.xyz=nativeValue164.xyz;
vec4 nativeValue165=((r2).zxyz)*(-((r6).yzxy));r8.xyz=nativeValue165.xyz;
vec4 nativeValue166=fma((r2).yzxy,-((r6).zxyz),-((r8).xyzx));r8.xyz=nativeValue166.xyz;
vec4 nativeValue167=vec4(dot(((r2).xyzx).xyz,(-((r6).xyzx)).xyz));r0.y=nativeValue167.y;
vec4 nativeValue168=-((r0).yyyy);r8.w=nativeValue168.w;
vec4 nativeValue169=((r2).xyzx)*((r6).wwww);r2.xyz=nativeValue169.xyz;
vec4 nativeValue170=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.w=nativeValue170.w;
vec4 nativeValue171=((r2).xyzw)+((r8).xyzw);r2.xyzw=nativeValue171.xyzw;
vec4 nativeValue172=((r2).yzxy)*((r6).zxyz);r8.xyz=nativeValue172.xyz;
vec4 nativeValue173=fma((r6).yzxy,(r2).zxyz,-((r8).xyzx));r8.xyz=nativeValue173.xyz;
vec4 nativeValue174=fma((r6).wwww,(r2).xyzx,(r8).xyzx);r2.xyz=nativeValue174.xyz;
vec4 nativeValue175=fma((r2).wwww,(r6).xyzx,(r2).xyzx);r2.xyz=nativeValue175.xyz;
vec4 nativeValue176=((r7).xyzx)+((r2).xyzx);r2.xyz=nativeValue176.xyz;
vec4 nativeValue177=((r4).wyzw)*(-((r6).yzxy));r7.xyz=nativeValue177.xyz;
vec4 nativeValue178=fma((r4).zwyz,-((r6).zxyz),-((r7).xyzx));r7.xyz=nativeValue178.xyz;
vec4 nativeValue179=vec4(dot(((r4).yzwy).xyz,(-((r6).xyzx)).xyz));r0.y=nativeValue179.y;
vec4 nativeValue180=-((r0).yyyy);r7.w=nativeValue180.w;
vec4 nativeValue181=((r4).yzwy)*((r6).wwww);r8.xyz=nativeValue181.xyz;
vec4 nativeValue182=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r8.w=nativeValue182.w;
vec4 nativeValue183=((r7).xyzw)+((r8).xyzw);r7.xyzw=nativeValue183.xyzw;
vec4 nativeValue184=((r6).zzxy)*((r7).yyzx);r4.yzw=nativeValue184.yzw;
vec4 nativeValue185=fma((r6).yyzx,(r7).zzxy,-((r4).yyzw));r4.yzw=nativeValue185.yzw;
vec4 nativeValue186=fma((r6).wwww,(r7).xxyz,(r4).yyzw);r4.yzw=nativeValue186.yzw;
vec4 nativeValue187=fma((r7).wwww,(r6).xxyz,(r4).yyzw);r4.yzw=nativeValue187.yzw;
vec4 nativeValue188=fma((C_cb0[145]).xyzx,(r4).xxxx,(r4).yzwy);r4.xyz=nativeValue188.xyz;
vec4 nativeValue189=((r2).zxyz)*(-((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy));r6.xyz=nativeValue189.xyz;
vec4 nativeValue190=fma((r2).yzxy,-((C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz),-((r6).xyzx));r6.xyz=nativeValue190.xyz;
vec4 nativeValue191=vec4(dot(((r2).xyzx).xyz,(-((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx)).xyz));r0.y=nativeValue191.y;
vec4 nativeValue192=-((r0).yyyy);r6.w=nativeValue192.w;
vec4 nativeValue193=((r2).xyzx)*((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww);r7.xyz=nativeValue193.xyz;
vec4 nativeValue194=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r7.w=nativeValue194.w;
vec4 nativeValue195=((r6).xyzw)+((r7).xyzw);r6.xyzw=nativeValue195.xyzw;
vec4 nativeValue196=((r6).yzxy)*((C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz);r7.xyz=nativeValue196.xyz;
vec4 nativeValue197=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy,(r6).zxyz,-((r7).xyzx));r7.xyz=nativeValue197.xyz;
vec4 nativeValue198=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r6).xyzx,(r7).xyzx);r6.xyz=nativeValue198.xyz;
vec4 nativeValue199=fma((r6).wwww,(C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx,(r6).xyzx);r6.xyz=nativeValue199.xyz;
vec4 nativeValue200=((r6).xxyz)+((C_cb9[int(floatBitsToInt(r0).z)+0]).xxyz);r0.yzw=nativeValue200.yzw;
vec4 nativeValue201=((r0).yyzw)+(-((C_cb12[7]).xxyz));r0.yzw=nativeValue201.yzw;
vec4 nativeValue202=vec4(dot(((r0).yzwy).xyz,((r0).yzwy).xyz));r0.y=nativeValue202.y;
vec4 nativeValue203=sqrt((r0).yyyy);r5.y=nativeValue203.y;
vec4 nativeValue204=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000005u,0x00000005u,0x00000005u,0x00000005u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).xxxx));r0.x=nativeValue204.x;
vec4 nativeValue205=uintBitsToFloat(uvec4(0x47c35000u,0x47c35000u,0x47c35000u,0x47c35000u));r4.w=nativeValue205.w;
uint nativeUavAddress206=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress206<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress206]=(r4).xyzw;
vec4 nativeValue207=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r4.xyzw=nativeValue207.xyzw;
vec4 nativeValue208=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.w=nativeValue208.w;
uint nativeUavAddress209=(floatBitsToUint((r4).xxxx)).x;
if(nativeUavAddress209<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress209]=(r2).xyzw;
vec4 nativeValue210=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r5.x=nativeValue210.x;
uint nativeUavAddress211=(floatBitsToUint((r4).yyyy)).x;
if(nativeUavAddress211<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress211]=(r5).xyzw;
vec4 nativeValue212=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.x=nativeValue212.x;
uint nativeUavAddress213=(floatBitsToUint((r4).zzzz)).x;
if(nativeUavAddress213<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress213]=(r1).xyzw;
vec4 nativeValue214=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r3.zw=nativeValue214.zw;
uint nativeUavAddress215=(floatBitsToUint((r4).wwww)).x;
if(nativeUavAddress215<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress215]=(r3).xyzw;
}
return;
}

void main(){d2SourceCompute();}
