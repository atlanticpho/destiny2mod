#version 430
layout(local_size_x=64,local_size_y=1,local_size_z=1)in;
uniform vec4 C_cb0[147];
uniform vec4 C_cb12[8];
uniform vec4 C_cb9[64];
uniform vec4 C_cb10[1];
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
vec4 nativeValue8=vec4(floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx));r0.z=nativeValue8.z;
vec4 nativeValue9=((r0).zzzz)+((C_cb0[19]).xxxx);r1.w=nativeValue9.w;
vec4 nativeValue10=((r1).wwww)+((C_cb0[21]).xxxx);r0.w=nativeValue10.w;
vec4 nativeValue11=uintBitsToFloat(sourceFtou((r0).wwww));r0.w=nativeValue11.w;
vec4 nativeValue12=uintBitsToFloat((floatBitsToUint((r0).wwww))^(floatBitsToUint(uintBitsToFloat(uvec4(0x0000003du,0x0000003du,0x0000003du,0x0000003du)))));r2.x=nativeValue12.x;
vec4 nativeValue13=uintBitsToFloat((floatBitsToUint((r0).wwww))>>(floatBitsToUint(uintBitsToFloat(uvec4(0x00000010u,0x00000010u,0x00000010u,0x00000010u)))&uvec4(31u)));r0.w=nativeValue13.w;
vec4 nativeValue14=uintBitsToFloat((floatBitsToUint((r0).wwww))^(floatBitsToUint((r2).xxxx)));r0.w=nativeValue14.w;
vec4 nativeValue15=uintBitsToFloat(floatBitsToUint((r0).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x00000009u,0x00000009u,0x00000009u,0x00000009u))));r0.w=nativeValue15.w;
vec4 nativeValue16=uintBitsToFloat((floatBitsToUint((r0).wwww))>>(floatBitsToUint(uintBitsToFloat(uvec4(0x00000004u,0x00000004u,0x00000004u,0x00000004u)))&uvec4(31u)));r2.x=nativeValue16.x;
vec4 nativeValue17=uintBitsToFloat((floatBitsToUint((r0).wwww))^(floatBitsToUint((r2).xxxx)));r0.w=nativeValue17.w;
vec4 nativeValue18=uintBitsToFloat(floatBitsToUint((r0).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x27d4eb2du,0x27d4eb2du,0x27d4eb2du,0x27d4eb2du))));r0.w=nativeValue18.w;
vec4 nativeValue19=uintBitsToFloat((floatBitsToUint((r0).wwww))>>(floatBitsToUint(uintBitsToFloat(uvec4(0x0000000fu,0x0000000fu,0x0000000fu,0x0000000fu)))&uvec4(31u)));r2.x=nativeValue19.x;
vec4 nativeValue20=uintBitsToFloat((floatBitsToUint((r0).wwww))^(floatBitsToUint((r2).xxxx)));r0.w=nativeValue20.w;
vec4 nativeValue21=uintBitsToFloat(floatBitsToUint((r0).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.w=nativeValue21.w;
vec4 nativeValue22=vec4(floatBitsToUint((r0).wwww));r2.x=nativeValue22.x;
vec4 nativeValue23=uintBitsToFloat(floatBitsToUint((r0).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.w=nativeValue23.w;
vec4 nativeValue24=vec4(floatBitsToUint((r0).wwww));r2.y=nativeValue24.y;
vec4 nativeValue25=((r2).xxxy)*(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x2f800000u,0x2f800000u)));r3.zw=nativeValue25.zw;
vec4 nativeValue26=uintBitsToFloat(floatBitsToUint((r0).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.w=nativeValue26.w;
vec4 nativeValue27=vec4(floatBitsToUint((r0).wwww));r2.y=nativeValue27.y;
vec4 nativeValue28=fma((r2).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x2e2aaac1u,0x3107fffeu)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0xc0effffcu)));r2.zw=nativeValue28.zw;
vec4 nativeValue29=uintBitsToFloat(uvec4(greaterThanEqual((r2).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x4f666666u,0x4f800000u,0x00000000u))))*0xffffffffu);r4.xyz=nativeValue29.xyz;
vec4 nativeValue30=uintBitsToFloat((floatBitsToUint((r4).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r4.xyz=nativeValue30.xyz;
vec4 nativeValue31=((r4).yzyy)+((r4).xyxx);r4.xy=nativeValue31.xy;
vec4 nativeValue32=((r4).xyxx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x00000000u,0x00000000u)));r4.xy=nativeValue32.xy;
vec4 nativeValue33=((r4).xyxx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x00000000u,0x00000000u)));r4.xy=nativeValue33.xy;
vec4 nativeValue34=fract((r4).xyxx);r4.xy=nativeValue34.xy;
vec4 nativeValue35=((r2).zzwz)*((r4).xxyx);r2.xz=nativeValue35.xz;
vec4 nativeValue36=((r2).xxzx)*(uintBitsToFloat(uvec4(0x40000000u,0x00000000u,0x40000000u,0x00000000u)));r2.xz=nativeValue36.xz;
vec4 nativeValue37=((r2).zzzz)+((r2).xxxx);r2.x=nativeValue37.x;
vec4 nativeValue38=sourceSat(((r2).xxxx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu))));r2.x=nativeValue38.x;
vec4 nativeValue39=fma((r2).xxxx,uintBitsToFloat(uvec4(0x3eb33333u,0x3eb33333u,0x3eb33333u,0x3eb33333u)),uintBitsToFloat(uvec4(0x3ecccccdu,0x3ecccccdu,0x3ecccccdu,0x3ecccccdu)));r2.x=nativeValue39.x;
vec4 nativeValue40=((r2).yyyy)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r4.x=nativeValue40.x;
vec4 nativeValue41=fma((r2).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x2ecccccdu,0x30b15f16u)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0xc0915f16u)));r2.zw=nativeValue41.zw;
vec4 nativeValue42=uintBitsToFloat(uvec4(greaterThanEqual((r2).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x4f62221du,0x4f800000u,0x00000000u))))*0xffffffffu);r5.xyz=nativeValue42.xyz;
vec4 nativeValue43=uintBitsToFloat((floatBitsToUint((r5).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r5.xyz=nativeValue43.xyz;
vec4 nativeValue44=((r5).yyzy)+((r5).xxyx);r4.yz=nativeValue44.yz;
vec4 nativeValue45=((r4).yyzy)+(uintBitsToFloat(uvec4(0x00000000u,0x358637bdu,0x358637bdu,0x00000000u)));r4.yz=nativeValue45.yz;
vec4 nativeValue46=((r4).yyzy)*(uintBitsToFloat(uvec4(0x00000000u,0x3f000000u,0x3f000000u,0x00000000u)));r4.yz=nativeValue46.yz;
vec4 nativeValue47=fract((r4).yyzy);r4.yz=nativeValue47.yz;
vec4 nativeValue48=((r2).zzwz)*((r4).yyzy);r2.yz=nativeValue48.yz;
vec4 nativeValue49=((r2).yyzy)*(uintBitsToFloat(uvec4(0x00000000u,0x40000000u,0x40000000u,0x00000000u)));r2.yz=nativeValue49.yz;
vec4 nativeValue50=((r2).zzzz)+((r2).yyyy);r2.y=nativeValue50.y;
vec4 nativeValue51=sourceSat(((r2).yyyy)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu))));r2.y=nativeValue51.y;
vec4 nativeValue52=fma((r2).yyyy,uintBitsToFloat(uvec4(0x40800000u,0x40800000u,0x40800000u,0x40800000u)),uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r2.y=nativeValue52.y;
vec4 nativeValue53=sourceSat((uintBitsToFloat(uvec4(0x41200000u,0x41200000u,0x41200000u,0x41200000u)))*((C_cb0[4]).xxxx));r2.z=nativeValue53.z;
vec4 nativeValue54=fma((r2).zzzz,uintBitsToFloat(uvec4(0x3f400000u,0x3f400000u,0x3f400000u,0x3f400000u)),uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)));r2.z=nativeValue54.z;
vec4 nativeValue55=((r2).zzzz)*((r2).yyyy);r3.y=nativeValue55.y;
vec4 nativeValue56=((r0).zzzz)+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.z=nativeValue56.z;
vec4 nativeValue57=((r0).zzzz)/((C_cb0[89]).xxxx);r0.z=nativeValue57.z;
vec4 nativeValue58=(-((r0).zzzz))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r2.y=nativeValue58.y;
vec4 nativeValue59=((r2).yyyy)*((C_cb0[22]).xxxx);r2.y=nativeValue59.y;
vec4 nativeValue60=((r2).yyyy)/((r3).yyyy);r1.x=nativeValue60.x;
vec4 nativeValue61=uintBitsToFloat(floatBitsToUint((r0).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.w=nativeValue61.w;
vec4 nativeValue62=vec4(floatBitsToUint((r0).wwww));r2.y=nativeValue62.y;
vec4 nativeValue63=fma((r2).yyyy,uintBitsToFloat(uvec4(0x30000000u,0x30000000u,0x30000000u,0x30000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r5.x=nativeValue63.x;
vec4 nativeValue64=uintBitsToFloat(floatBitsToUint((r0).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.w=nativeValue64.w;
vec4 nativeValue65=vec4(floatBitsToUint((r0).wwww));r2.y=nativeValue65.y;
vec4 nativeValue66=fma((r2).yyyy,uintBitsToFloat(uvec4(0x30000000u,0x30000000u,0x30000000u,0x30000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r5.y=nativeValue66.y;
vec4 nativeValue67=uintBitsToFloat(floatBitsToUint((r0).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.w=nativeValue67.w;
vec4 nativeValue68=vec4(floatBitsToUint((r0).wwww));r0.w=nativeValue68.w;
vec4 nativeValue69=fma((r0).wwww,uintBitsToFloat(uvec4(0x30000000u,0x30000000u,0x30000000u,0x30000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r5.z=nativeValue69.z;
vec4 nativeValue70=vec4(dot(((r5).xyzx).xyz,((r5).xyzx).xyz));r0.w=nativeValue70.w;
vec4 nativeValue71=inversesqrt((r0).wwww);r0.w=nativeValue71.w;
vec4 nativeValue72=((r0).wwww)*((r5).xxyz);r2.yzw=nativeValue72.yzw;
vec4 nativeValue73=((r2).xxxx)*((r2).yzwy);r2.xyz=nativeValue73.xyz;
vec4 nativeValue74=uintBitsToFloat(uvec4(lessThan((C_cb0[141]).xxxx,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u))))*0xffffffffu);r0.w=nativeValue74.w;
if(floatBitsToUint((r0).wwww).x!=0u){
vec4 nativeValue75=(C_cb9[int(floatBitsToInt(r0).y)+32]).xyzw;r5.xyzw=nativeValue75.xyzw;
vec4 nativeValue76=(C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx;r6.xyz=nativeValue76.xyz;
}else{
vec4 nativeValue77=uintBitsToFloat(uvec4(lessThan((C_cb0[141]).xxxx,uintBitsToFloat(uvec4(0x3fc00000u,0x3fc00000u,0x3fc00000u,0x3fc00000u))))*0xffffffffu);r0.w=nativeValue77.w;
if(floatBitsToUint((r0).wwww).x!=0u){
vec4 nativeValue78=(-((C_cb0[144]).xyzx))+((C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx);r7.xyz=nativeValue78.xyz;
vec4 nativeValue79=fma((r0).zzzz,(r7).xyzx,(C_cb0[144]).xyzx);r6.xyz=nativeValue79.xyz;
vec4 nativeValue80=(-((C_cb0[143]).xyzw))+((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzw);r7.xyzw=nativeValue80.xyzw;
vec4 nativeValue81=fma((r0).zzzz,(r7).xyzw,(C_cb0[143]).xyzw);r7.xyzw=nativeValue81.xyzw;
vec4 nativeValue82=vec4(dot(((r7).xyzw).xyzw,((r7).xyzw).xyzw));r0.w=nativeValue82.w;
vec4 nativeValue83=inversesqrt((r0).wwww);r0.w=nativeValue83.w;
vec4 nativeValue84=((r0).wwww)*((r7).xyzw);r5.xyzw=nativeValue84.xyzw;
}else{
vec4 nativeValue85=(-((C_cb0[144]).xyzx))+((C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx);r7.xyz=nativeValue85.xyz;
vec4 nativeValue86=((C_cb0[144]).xyzx)+(-((C_cb0[145]).xyzx));r8.xyz=nativeValue86.xyz;
vec4 nativeValue87=vec4(dot(((r7).xyzx).xyz,((r7).xyzx).xyz));r0.w=nativeValue87.w;
vec4 nativeValue88=sqrt((r0).wwww);r0.w=nativeValue88.w;
vec4 nativeValue89=sourceMax((r0).wwww,uintBitsToFloat(uvec4(0x3727c5acu,0x3727c5acu,0x3727c5acu,0x3727c5acu)));r0.w=nativeValue89.w;
vec4 nativeValue90=((r7).xyzx)/((r0).wwww);r9.xyz=nativeValue90.xyz;
vec4 nativeValue91=vec4(dot(((r8).xyzx).xyz,((r9).xyzx).xyz));r2.w=nativeValue91.w;
vec4 nativeValue92=((r2).wwww)+((r2).wwww);r2.w=nativeValue92.w;
vec4 nativeValue93=fma((r2).wwww,(r9).xyzx,-((r8).xyzx));r9.xyz=nativeValue93.xyz;
vec4 nativeValue94=vec4(dot(((r9).xyzx).xyz,((r9).xyzx).xyz));r2.w=nativeValue94.w;
vec4 nativeValue95=sqrt((r2).wwww);r2.w=nativeValue95.w;
vec4 nativeValue96=sourceMax((r2).wwww,uintBitsToFloat(uvec4(0x3727c5acu,0x3727c5acu,0x3727c5acu,0x3727c5acu)));r2.w=nativeValue96.w;
vec4 nativeValue97=((r9).xyzx)/((r2).wwww);r9.xyz=nativeValue97.xyz;
vec4 nativeValue98=fma((r9).xyzx,(r0).wwww,(C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx);r9.xyz=nativeValue98.xyz;
vec4 nativeValue99=((r9).xyzx)+(-((C_cb0[144]).xyzx));r9.xyz=nativeValue99.xyz;
vec4 nativeValue100=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x40200000u,0x40200000u,0x40200000u,0x40200000u)),(C_cb0[141]).xxxx))*0xffffffffu);r0.w=nativeValue100.w;
if(floatBitsToUint((r0).wwww).x!=0u){
vec4 nativeValue101=vec4(dot(((r8).xyzx).xyz,((r8).xyzx).xyz));r0.w=nativeValue101.w;
vec4 nativeValue102=sqrt((r0).wwww);r0.w=nativeValue102.w;
vec4 nativeValue103=sourceMax((r0).wwww,uintBitsToFloat(uvec4(0x3727c5acu,0x3727c5acu,0x3727c5acu,0x3727c5acu)));r0.w=nativeValue103.w;
vec4 nativeValue104=((C_cb0[145]).xyzx)+(-((C_cb0[146]).xyzx));r10.xyz=nativeValue104.xyz;
vec4 nativeValue105=((r8).xyzx)/((r0).wwww);r11.xyz=nativeValue105.xyz;
vec4 nativeValue106=vec4(dot(((r10).xyzx).xyz,((r11).xyzx).xyz));r2.w=nativeValue106.w;
vec4 nativeValue107=((r2).wwww)+((r2).wwww);r2.w=nativeValue107.w;
vec4 nativeValue108=fma((r2).wwww,(r11).xyzx,-((r10).xyzx));r10.xyz=nativeValue108.xyz;
vec4 nativeValue109=vec4(dot(((r10).xyzx).xyz,((r10).xyzx).xyz));r2.w=nativeValue109.w;
vec4 nativeValue110=sqrt((r2).wwww);r2.w=nativeValue110.w;
vec4 nativeValue111=sourceMax((r2).wwww,uintBitsToFloat(uvec4(0x3727c5acu,0x3727c5acu,0x3727c5acu,0x3727c5acu)));r2.w=nativeValue111.w;
vec4 nativeValue112=((r10).xyzx)/((r2).wwww);r10.xyz=nativeValue112.xyz;
vec4 nativeValue113=fma((r10).xyzx,(r0).wwww,(C_cb0[144]).xyzx);r10.xyz=nativeValue113.xyz;
vec4 nativeValue114=((r10).xyzx)+(-((C_cb0[145]).xyzx));r10.xyz=nativeValue114.xyz;
vec4 nativeValue115=((r10).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r10.xyz=nativeValue115.xyz;
}else{
vec4 nativeValue116=(r8).xyzx;r10.xyz=nativeValue116.xyz;
}
vec4 nativeValue117=(-((r8).xyzx))+((r10).xyzx);r10.xyz=nativeValue117.xyz;
vec4 nativeValue118=fma((r10).xyzx,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x00000000u)),(r8).xyzx);r8.xyz=nativeValue118.xyz;
vec4 nativeValue119=fma((r9).xyzx,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)),-((r7).xyzx));r9.xyz=nativeValue119.xyz;
vec4 nativeValue120=fma((r9).xyzx,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x00000000u)),(r7).xyzx);r7.xyz=nativeValue120.xyz;
vec4 nativeValue121=((r0).zzzz)*((r0).zzzz);r0.w=nativeValue121.w;
vec4 nativeValue122=((r0).zzzz)*((r0).wwww);r2.w=nativeValue122.w;
vec4 nativeValue123=((r0).wwww)*(uintBitsToFloat(uvec4(0x40400000u,0x40400000u,0x40400000u,0x40400000u)));r4.y=nativeValue123.y;
vec4 nativeValue124=fma((r2).wwww,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),-((r4).yyyy));r4.z=nativeValue124.z;
vec4 nativeValue125=((r4).zzzz)+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r4.z=nativeValue125.z;
vec4 nativeValue126=fma((r2).wwww,uintBitsToFloat(uvec4(0xc0000000u,0xc0000000u,0xc0000000u,0xc0000000u)),(r4).yyyy);r4.y=nativeValue126.y;
vec4 nativeValue127=fma(-((r0).wwww),uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r2).wwww);r2.w=nativeValue127.w;
vec4 nativeValue128=((r0).zzzz)+((r2).wwww);r2.w=nativeValue128.w;
vec4 nativeValue129=fma((r0).wwww,(r0).zzzz,-((r0).wwww));r0.w=nativeValue129.w;
vec4 nativeValue130=((r4).yyyy)*((C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx);r9.xyz=nativeValue130.xyz;
vec4 nativeValue131=fma((r4).zzzz,(C_cb0[144]).xyzx,(r9).xyzx);r9.xyz=nativeValue131.xyz;
vec4 nativeValue132=fma((r2).wwww,(r8).xyzx,(r9).xyzx);r8.xyz=nativeValue132.xyz;
vec4 nativeValue133=fma((r0).wwww,(r7).xyzx,(r8).xyzx);r6.xyz=nativeValue133.xyz;
vec4 nativeValue134=(-((C_cb0[143]).xyzw))+((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzw);r7.xyzw=nativeValue134.xyzw;
vec4 nativeValue135=fma((r0).zzzz,(r7).xyzw,(C_cb0[143]).xyzw);r7.xyzw=nativeValue135.xyzw;
vec4 nativeValue136=vec4(dot(((r7).xyzw).xyzw,((r7).xyzw).xyzw));r0.z=nativeValue136.z;
vec4 nativeValue137=inversesqrt((r0).zzzz);r0.z=nativeValue137.z;
vec4 nativeValue138=((r0).zzzz)*((r7).xyzw);r5.xyzw=nativeValue138.xyzw;
}
}
vec4 nativeValue139=((C_cb9[int(floatBitsToInt(r0).y)+0]).zxyz)*((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy);r7.xyz=nativeValue139.xyz;
vec4 nativeValue140=fma((C_cb9[int(floatBitsToInt(r0).y)+0]).yzxy,(C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz,-((r7).xyzx));r7.xyz=nativeValue140.xyz;
vec4 nativeValue141=vec4(dot(((C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx).xyz,((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx).xyz));r0.z=nativeValue141.z;
vec4 nativeValue142=-((r0).zzzz);r7.w=nativeValue142.w;
vec4 nativeValue143=(C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx;r8.xyz=nativeValue143.xyz;
vec4 nativeValue144=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r8.w=nativeValue144.w;
vec4 nativeValue145=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r8).xyzw,(r7).xyzw);r7.xyzw=nativeValue145.xyzw;
vec4 nativeValue146=((r7).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz));r8.xyz=nativeValue146.xyz;
vec4 nativeValue147=fma(-((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy),(r7).zxyz,-((r8).xyzx));r8.xyz=nativeValue147.xyz;
vec4 nativeValue148=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r7).xyzx,(r8).xyzx);r7.xyz=nativeValue148.xyz;
vec4 nativeValue149=fma((r7).wwww,-((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx),(r7).xyzx);r7.xyz=nativeValue149.xyz;
vec4 nativeValue150=((r5).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz));r8.xyz=nativeValue150.xyz;
vec4 nativeValue151=fma(-((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy),(r5).zxyz,-((r8).xyzx));r8.xyz=nativeValue151.xyz;
vec4 nativeValue152=vec4(dot((-((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx)).xyz,((r5).xyzx).xyz));r0.z=nativeValue152.z;
vec4 nativeValue153=-((r0).zzzz);r9.w=nativeValue153.w;
vec4 nativeValue154=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r5).xyzx,(r8).xyzx);r9.xyz=nativeValue154.xyz;
vec4 nativeValue155=(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x3f800000u)))*((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzw);r8.xyzw=nativeValue155.xyzw;
vec4 nativeValue156=fma((r5).wwww,(r8).xyzw,(r9).xyzw);r5.xyzw=nativeValue156.xyzw;
vec4 nativeValue157=((r6).zxyz)*((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy);r8.xyz=nativeValue157.xyz;
vec4 nativeValue158=fma((r6).yzxy,(C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz,-((r8).xyzx));r8.xyz=nativeValue158.xyz;
vec4 nativeValue159=vec4(dot(((r6).xyzx).xyz,((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx).xyz));r0.z=nativeValue159.z;
vec4 nativeValue160=-((r0).zzzz);r8.w=nativeValue160.w;
vec4 nativeValue161=((r6).xyzx)*((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww);r6.xyz=nativeValue161.xyz;
vec4 nativeValue162=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r6.w=nativeValue162.w;
vec4 nativeValue163=((r6).xyzw)+((r8).xyzw);r6.xyzw=nativeValue163.xyzw;
vec4 nativeValue164=((r6).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz));r8.xyz=nativeValue164.xyz;
vec4 nativeValue165=fma(-((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy),(r6).zxyz,-((r8).xyzx));r8.xyz=nativeValue165.xyz;
vec4 nativeValue166=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r6).xyzx,(r8).xyzx);r6.xyz=nativeValue166.xyz;
vec4 nativeValue167=fma((r6).wwww,-((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx),(r6).xyzx);r6.xyz=nativeValue167.xyz;
vec4 nativeValue168=((r6).xyzx)+(-((r7).xyzx));r6.xyz=nativeValue168.xyz;
vec4 nativeValue169=((r2).zxyz)*(-((r5).yzxy));r7.xyz=nativeValue169.xyz;
vec4 nativeValue170=fma((r2).yzxy,-((r5).zxyz),-((r7).xyzx));r7.xyz=nativeValue170.xyz;
vec4 nativeValue171=vec4(dot(((r2).xyzx).xyz,(-((r5).xyzx)).xyz));r0.z=nativeValue171.z;
vec4 nativeValue172=-((r0).zzzz);r7.w=nativeValue172.w;
vec4 nativeValue173=((r2).xyzx)*((r5).wwww);r2.xyz=nativeValue173.xyz;
vec4 nativeValue174=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.w=nativeValue174.w;
vec4 nativeValue175=((r2).xyzw)+((r7).xyzw);r2.xyzw=nativeValue175.xyzw;
vec4 nativeValue176=((r2).yzxy)*((r5).zxyz);r7.xyz=nativeValue176.xyz;
vec4 nativeValue177=fma((r5).yzxy,(r2).zxyz,-((r7).xyzx));r7.xyz=nativeValue177.xyz;
vec4 nativeValue178=fma((r5).wwww,(r2).xyzx,(r7).xyzx);r2.xyz=nativeValue178.xyz;
vec4 nativeValue179=fma((r2).wwww,(r5).xyzx,(r2).xyzx);r2.xyz=nativeValue179.xyz;
vec4 nativeValue180=((r6).xyzx)+((r2).xyzx);r2.xyz=nativeValue180.xyz;
vec4 nativeValue181=((r2).zxyz)*(-((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy));r5.xyz=nativeValue181.xyz;
vec4 nativeValue182=fma((r2).yzxy,-((C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz),-((r5).xyzx));r5.xyz=nativeValue182.xyz;
vec4 nativeValue183=vec4(dot(((r2).xyzx).xyz,(-((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx)).xyz));r0.z=nativeValue183.z;
vec4 nativeValue184=-((r0).zzzz);r5.w=nativeValue184.w;
vec4 nativeValue185=((r2).xyzx)*((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww);r6.xyz=nativeValue185.xyz;
vec4 nativeValue186=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r6.w=nativeValue186.w;
vec4 nativeValue187=((r5).xyzw)+((r6).xyzw);r5.xyzw=nativeValue187.xyzw;
vec4 nativeValue188=((r5).yzxy)*((C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz);r6.xyz=nativeValue188.xyz;
vec4 nativeValue189=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy,(r5).zxyz,-((r6).xyzx));r6.xyz=nativeValue189.xyz;
vec4 nativeValue190=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r5).xyzx,(r6).xyzx);r5.xyz=nativeValue190.xyz;
vec4 nativeValue191=fma((r5).wwww,(C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx,(r5).xyzx);r5.xyz=nativeValue191.xyz;
vec4 nativeValue192=((r5).xxyz)+((C_cb9[int(floatBitsToInt(r0).y)+0]).xxyz);r0.yzw=nativeValue192.yzw;
vec4 nativeValue193=((r0).yyzw)+(-((C_cb12[7]).xxyz));r0.yzw=nativeValue193.yzw;
vec4 nativeValue194=vec4(dot(((r0).yzwy).xyz,((r0).yzwy).xyz));r0.y=nativeValue194.y;
vec4 nativeValue195=sqrt((r0).yyyy);r2.w=nativeValue195.w;
vec4 nativeValue196=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000005u,0x00000005u,0x00000005u,0x00000005u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).xxxx));r0.x=nativeValue196.x;
uint nativeUavAddress197=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress197<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress197]=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));
vec4 nativeValue198=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r5.xyzw=nativeValue198.xyzw;
uint nativeUavAddress199=(floatBitsToUint((r5).xxxx)).x;
if(nativeUavAddress199<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress199]=(r2).xyzw;
vec4 nativeValue200=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.yz=nativeValue200.yz;
uint nativeUavAddress201=(floatBitsToUint((r5).yyyy)).x;
if(nativeUavAddress201<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress201]=(r1).xyzw;
vec4 nativeValue202=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r3.x=nativeValue202.x;
uint nativeUavAddress203=(floatBitsToUint((r5).zzzz)).x;
if(nativeUavAddress203<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress203]=(r3).xyzw;
vec4 nativeValue204=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r4.w=nativeValue204.w;
uint nativeUavAddress205=(floatBitsToUint((r5).wwww)).x;
if(nativeUavAddress205<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress205]=(r4).xwww;
}
return;
}

void main(){d2SourceCompute();}
