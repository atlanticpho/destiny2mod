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
vec4 r0,r1,r2,r3,r4,r5,r6,r7,r8,r9,r10,r11;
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
vec4 nativeValue28=((r2).yyyy)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r3.x=nativeValue28.x;
vec4 nativeValue29=uintBitsToFloat(floatBitsToUint((r2).xxxx)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r2.x=nativeValue29.x;
vec4 nativeValue30=vec4(floatBitsToUint((r2).xxxx));r2.y=nativeValue30.y;
vec4 nativeValue31=((r2).yyyy)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r3.y=nativeValue31.y;
vec4 nativeValue32=fma((r2).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x2ecccccdu,0x30b15f16u)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0xc0915f16u)));r2.zw=nativeValue32.zw;
vec4 nativeValue33=uintBitsToFloat(uvec4(greaterThanEqual((r2).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x4f62221du,0x4f800000u,0x00000000u))))*0xffffffffu);r4.xyz=nativeValue33.xyz;
vec4 nativeValue34=uintBitsToFloat((floatBitsToUint((r4).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r4.xyz=nativeValue34.xyz;
vec4 nativeValue35=((r4).yzyy)+((r4).xyxx);r4.xy=nativeValue35.xy;
vec4 nativeValue36=((r4).xyxx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x00000000u,0x00000000u)));r4.xy=nativeValue36.xy;
vec4 nativeValue37=((r4).xyxx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x00000000u,0x00000000u)));r4.xy=nativeValue37.xy;
vec4 nativeValue38=fract((r4).xyxx);r4.xy=nativeValue38.xy;
vec4 nativeValue39=((r2).zzwz)*((r4).xxyx);r2.yz=nativeValue39.yz;
vec4 nativeValue40=((r2).yyzy)*(uintBitsToFloat(uvec4(0x00000000u,0x40000000u,0x40000000u,0x00000000u)));r2.yz=nativeValue40.yz;
vec4 nativeValue41=((r2).zzzz)+((r2).yyyy);r2.y=nativeValue41.y;
vec4 nativeValue42=sourceSat(((r2).yyyy)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu))));r2.y=nativeValue42.y;
vec4 nativeValue43=fma((r2).yyyy,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.w=nativeValue43.w;
vec4 nativeValue44=((r0).wwww)+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.w=nativeValue44.w;
vec4 nativeValue45=((r0).wwww)/((C_cb0[89]).xxxx);r0.w=nativeValue45.w;
vec4 nativeValue46=(-((r0).wwww))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r2.y=nativeValue46.y;
vec4 nativeValue47=((r2).yyyy)*((C_cb0[22]).xxxx);r2.y=nativeValue47.y;
vec4 nativeValue48=((r2).yyyy)/((r1).wwww);r4.w=nativeValue48.w;
vec4 nativeValue49=uintBitsToFloat(floatBitsToUint((r2).xxxx)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r2.x=nativeValue49.x;
vec4 nativeValue50=vec4(floatBitsToUint((r2).xxxx));r2.x=nativeValue50.x;
vec4 nativeValue51=((r2).xxxx)*(uintBitsToFloat(uvec4(0x30c90fdbu,0x30c90fdbu,0x30c90fdbu,0x30c90fdbu)));r2.x=nativeValue51.x;
vec4 nativeAngle52=(r2).xxxx;
vec4 nativeValue52=sin(nativeAngle52);r2.x=nativeValue52.x;
vec4 nativeValue53=cos(nativeAngle52);r5.x=nativeValue53.x;
vec4 nativeValue54=((r2).xxxx)*(uintBitsToFloat(uvec4(0x3dcccccdu,0x3dcccccdu,0x3dcccccdu,0x3dcccccdu)));r2.y=nativeValue54.y;
vec4 nativeValue55=((r5).xxxx)*(uintBitsToFloat(uvec4(0x3dcccccdu,0x3dcccccdu,0x3dcccccdu,0x3dcccccdu)));r2.z=nativeValue55.z;
vec4 nativeValue56=uintBitsToFloat(uvec4(lessThan((C_cb0[138]).xxxx,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u))))*0xffffffffu);r5.x=nativeValue56.x;
if(floatBitsToUint((r5).xxxx).x!=0u){
vec4 nativeValue57=(C_cb9[int(floatBitsToInt(r0).y)+32]).xyzw;r5.xyzw=nativeValue57.xyzw;
vec4 nativeValue58=(C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx;r6.xyz=nativeValue58.xyz;
}else{
vec4 nativeValue59=uintBitsToFloat(uvec4(lessThan((C_cb0[138]).xxxx,uintBitsToFloat(uvec4(0x3fc00000u,0x3fc00000u,0x3fc00000u,0x3fc00000u))))*0xffffffffu);r6.w=nativeValue59.w;
if(floatBitsToUint((r6).wwww).x!=0u){
vec4 nativeValue60=(-((C_cb0[141]).xyzx))+((C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx);r7.xyz=nativeValue60.xyz;
vec4 nativeValue61=fma((r0).wwww,(r7).xyzx,(C_cb0[141]).xyzx);r6.xyz=nativeValue61.xyz;
vec4 nativeValue62=(-((C_cb0[140]).xyzw))+((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzw);r7.xyzw=nativeValue62.xyzw;
vec4 nativeValue63=fma((r0).wwww,(r7).xyzw,(C_cb0[140]).xyzw);r7.xyzw=nativeValue63.xyzw;
vec4 nativeValue64=vec4(dot(((r7).xyzw).xyzw,((r7).xyzw).xyzw));r6.w=nativeValue64.w;
vec4 nativeValue65=inversesqrt((r6).wwww);r6.w=nativeValue65.w;
vec4 nativeValue66=((r6).wwww)*((r7).xyzw);r5.xyzw=nativeValue66.xyzw;
}else{
vec4 nativeValue67=(-((C_cb0[141]).xyzx))+((C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx);r7.xyz=nativeValue67.xyz;
vec4 nativeValue68=((C_cb0[141]).xyzx)+(-((C_cb0[142]).xyzx));r8.xyz=nativeValue68.xyz;
vec4 nativeValue69=vec4(dot(((r7).xyzx).xyz,((r7).xyzx).xyz));r6.w=nativeValue69.w;
vec4 nativeValue70=sqrt((r6).wwww);r6.w=nativeValue70.w;
vec4 nativeValue71=sourceMax((r6).wwww,uintBitsToFloat(uvec4(0x3727c5acu,0x3727c5acu,0x3727c5acu,0x3727c5acu)));r6.w=nativeValue71.w;
vec4 nativeValue72=((r7).xyzx)/((r6).wwww);r9.xyz=nativeValue72.xyz;
vec4 nativeValue73=vec4(dot(((r8).xyzx).xyz,((r9).xyzx).xyz));r7.w=nativeValue73.w;
vec4 nativeValue74=((r7).wwww)+((r7).wwww);r7.w=nativeValue74.w;
vec4 nativeValue75=fma((r7).wwww,(r9).xyzx,-((r8).xyzx));r9.xyz=nativeValue75.xyz;
vec4 nativeValue76=vec4(dot(((r9).xyzx).xyz,((r9).xyzx).xyz));r7.w=nativeValue76.w;
vec4 nativeValue77=sqrt((r7).wwww);r7.w=nativeValue77.w;
vec4 nativeValue78=sourceMax((r7).wwww,uintBitsToFloat(uvec4(0x3727c5acu,0x3727c5acu,0x3727c5acu,0x3727c5acu)));r7.w=nativeValue78.w;
vec4 nativeValue79=((r9).xyzx)/((r7).wwww);r9.xyz=nativeValue79.xyz;
vec4 nativeValue80=fma((r9).xyzx,(r6).wwww,(C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx);r9.xyz=nativeValue80.xyz;
vec4 nativeValue81=((r9).xyzx)+(-((C_cb0[141]).xyzx));r9.xyz=nativeValue81.xyz;
vec4 nativeValue82=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x40200000u,0x40200000u,0x40200000u,0x40200000u)),(C_cb0[138]).xxxx))*0xffffffffu);r6.w=nativeValue82.w;
if(floatBitsToUint((r6).wwww).x!=0u){
vec4 nativeValue83=vec4(dot(((r8).xyzx).xyz,((r8).xyzx).xyz));r6.w=nativeValue83.w;
vec4 nativeValue84=sqrt((r6).wwww);r6.w=nativeValue84.w;
vec4 nativeValue85=sourceMax((r6).wwww,uintBitsToFloat(uvec4(0x3727c5acu,0x3727c5acu,0x3727c5acu,0x3727c5acu)));r6.w=nativeValue85.w;
vec4 nativeValue86=((C_cb0[142]).xyzx)+(-((C_cb0[143]).xyzx));r10.xyz=nativeValue86.xyz;
vec4 nativeValue87=((r8).xyzx)/((r6).wwww);r11.xyz=nativeValue87.xyz;
vec4 nativeValue88=vec4(dot(((r10).xyzx).xyz,((r11).xyzx).xyz));r7.w=nativeValue88.w;
vec4 nativeValue89=((r7).wwww)+((r7).wwww);r7.w=nativeValue89.w;
vec4 nativeValue90=fma((r7).wwww,(r11).xyzx,-((r10).xyzx));r10.xyz=nativeValue90.xyz;
vec4 nativeValue91=vec4(dot(((r10).xyzx).xyz,((r10).xyzx).xyz));r7.w=nativeValue91.w;
vec4 nativeValue92=sqrt((r7).wwww);r7.w=nativeValue92.w;
vec4 nativeValue93=sourceMax((r7).wwww,uintBitsToFloat(uvec4(0x3727c5acu,0x3727c5acu,0x3727c5acu,0x3727c5acu)));r7.w=nativeValue93.w;
vec4 nativeValue94=((r10).xyzx)/((r7).wwww);r10.xyz=nativeValue94.xyz;
vec4 nativeValue95=fma((r10).xyzx,(r6).wwww,(C_cb0[141]).xyzx);r10.xyz=nativeValue95.xyz;
vec4 nativeValue96=((r10).xyzx)+(-((C_cb0[142]).xyzx));r10.xyz=nativeValue96.xyz;
vec4 nativeValue97=((r10).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r10.xyz=nativeValue97.xyz;
}else{
vec4 nativeValue98=(r8).xyzx;r10.xyz=nativeValue98.xyz;
}
vec4 nativeValue99=(-((r8).xyzx))+((r10).xyzx);r10.xyz=nativeValue99.xyz;
vec4 nativeValue100=fma((r10).xyzx,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x00000000u)),(r8).xyzx);r8.xyz=nativeValue100.xyz;
vec4 nativeValue101=fma((r9).xyzx,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)),-((r7).xyzx));r9.xyz=nativeValue101.xyz;
vec4 nativeValue102=fma((r9).xyzx,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x00000000u)),(r7).xyzx);r7.xyz=nativeValue102.xyz;
vec4 nativeValue103=((r0).wwww)*((r0).wwww);r6.w=nativeValue103.w;
vec4 nativeValue104=((r0).wwww)*((r6).wwww);r7.w=nativeValue104.w;
vec4 nativeValue105=((r6).wwww)*(uintBitsToFloat(uvec4(0x40400000u,0x40400000u,0x40400000u,0x40400000u)));r8.w=nativeValue105.w;
vec4 nativeValue106=fma((r7).wwww,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),-((r8).wwww));r9.x=nativeValue106.x;
vec4 nativeValue107=((r9).xxxx)+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r9.x=nativeValue107.x;
vec4 nativeValue108=fma((r7).wwww,uintBitsToFloat(uvec4(0xc0000000u,0xc0000000u,0xc0000000u,0xc0000000u)),(r8).wwww);r8.w=nativeValue108.w;
vec4 nativeValue109=fma(-((r6).wwww),uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r7).wwww);r7.w=nativeValue109.w;
vec4 nativeValue110=((r0).wwww)+((r7).wwww);r7.w=nativeValue110.w;
vec4 nativeValue111=fma((r6).wwww,(r0).wwww,-((r6).wwww));r6.w=nativeValue111.w;
vec4 nativeValue112=((r8).wwww)*((C_cb9[int(floatBitsToInt(r0).y)+0]).xxyz);r9.yzw=nativeValue112.yzw;
vec4 nativeValue113=fma((r9).xxxx,(C_cb0[141]).xyzx,(r9).yzwy);r9.xyz=nativeValue113.xyz;
vec4 nativeValue114=fma((r7).wwww,(r8).xyzx,(r9).xyzx);r8.xyz=nativeValue114.xyz;
vec4 nativeValue115=fma((r6).wwww,(r7).xyzx,(r8).xyzx);r6.xyz=nativeValue115.xyz;
vec4 nativeValue116=(-((C_cb0[140]).xyzw))+((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzw);r7.xyzw=nativeValue116.xyzw;
vec4 nativeValue117=fma((r0).wwww,(r7).xyzw,(C_cb0[140]).xyzw);r7.xyzw=nativeValue117.xyzw;
vec4 nativeValue118=vec4(dot(((r7).xyzw).xyzw,((r7).xyzw).xyzw));r0.y=nativeValue118.y;
vec4 nativeValue119=inversesqrt((r0).yyyy);r0.y=nativeValue119.y;
vec4 nativeValue120=((r0).yyyy)*((r7).xyzw);r5.xyzw=nativeValue120.xyzw;
}
}
vec4 nativeValue121=((C_cb9[int(floatBitsToInt(r0).z)+0]).zxyz)*((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy);r7.xyz=nativeValue121.xyz;
vec4 nativeValue122=fma((C_cb9[int(floatBitsToInt(r0).z)+0]).yzxy,(C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz,-((r7).xyzx));r7.xyz=nativeValue122.xyz;
vec4 nativeValue123=vec4(dot(((C_cb9[int(floatBitsToInt(r0).z)+0]).xyzx).xyz,((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx).xyz));r0.y=nativeValue123.y;
vec4 nativeValue124=-((r0).yyyy);r7.w=nativeValue124.w;
vec4 nativeValue125=(C_cb9[int(floatBitsToInt(r0).z)+0]).xyzx;r8.xyz=nativeValue125.xyz;
vec4 nativeValue126=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r8.w=nativeValue126.w;
vec4 nativeValue127=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r8).xyzw,(r7).xyzw);r7.xyzw=nativeValue127.xyzw;
vec4 nativeValue128=((r7).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz));r8.xyz=nativeValue128.xyz;
vec4 nativeValue129=fma(-((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy),(r7).zxyz,-((r8).xyzx));r8.xyz=nativeValue129.xyz;
vec4 nativeValue130=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r7).xyzx,(r8).xyzx);r7.xyz=nativeValue130.xyz;
vec4 nativeValue131=fma((r7).wwww,-((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx),(r7).xyzx);r7.xyz=nativeValue131.xyz;
vec4 nativeValue132=((r5).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz));r8.xyz=nativeValue132.xyz;
vec4 nativeValue133=fma(-((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy),(r5).zxyz,-((r8).xyzx));r8.xyz=nativeValue133.xyz;
vec4 nativeValue134=vec4(dot((-((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx)).xyz,((r5).xyzx).xyz));r0.y=nativeValue134.y;
vec4 nativeValue135=-((r0).yyyy);r9.w=nativeValue135.w;
vec4 nativeValue136=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r5).xyzx,(r8).xyzx);r9.xyz=nativeValue136.xyz;
vec4 nativeValue137=(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x3f800000u)))*((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzw);r8.xyzw=nativeValue137.xyzw;
vec4 nativeValue138=fma((r5).wwww,(r8).xyzw,(r9).xyzw);r5.xyzw=nativeValue138.xyzw;
vec4 nativeValue139=((r6).zxyz)*((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy);r8.xyz=nativeValue139.xyz;
vec4 nativeValue140=fma((r6).yzxy,(C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz,-((r8).xyzx));r8.xyz=nativeValue140.xyz;
vec4 nativeValue141=vec4(dot(((r6).xyzx).xyz,((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx).xyz));r0.y=nativeValue141.y;
vec4 nativeValue142=-((r0).yyyy);r8.w=nativeValue142.w;
vec4 nativeValue143=((r6).xyzx)*((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww);r6.xyz=nativeValue143.xyz;
vec4 nativeValue144=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r6.w=nativeValue144.w;
vec4 nativeValue145=((r6).xyzw)+((r8).xyzw);r6.xyzw=nativeValue145.xyzw;
vec4 nativeValue146=((r6).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz));r8.xyz=nativeValue146.xyz;
vec4 nativeValue147=fma(-((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy),(r6).zxyz,-((r8).xyzx));r8.xyz=nativeValue147.xyz;
vec4 nativeValue148=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r6).xyzx,(r8).xyzx);r6.xyz=nativeValue148.xyz;
vec4 nativeValue149=fma((r6).wwww,-((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx),(r6).xyzx);r6.xyz=nativeValue149.xyz;
vec4 nativeValue150=((r6).xyzx)+(-((r7).xyzx));r6.xyz=nativeValue150.xyz;
vec4 nativeValue151=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.xw=nativeValue151.xw;
vec4 nativeValue152=((r2).zwyz)*(-((r5).yzxy));r7.xyz=nativeValue152.xyz;
vec4 nativeValue153=fma((r2).yzwy,-((r5).zxyz),-((r7).xyzx));r7.xyz=nativeValue153.xyz;
vec4 nativeValue154=vec4(dot(((r2).yzyy).xy,(-((r5).yzyy)).xy));r0.y=nativeValue154.y;
vec4 nativeValue155=-((r0).yyyy);r7.w=nativeValue155.w;
vec4 nativeValue156=fma((r5).wwww,(r2).xyzw,(r7).xyzw);r2.xyzw=nativeValue156.xyzw;
vec4 nativeValue157=((r2).yzxy)*((r5).zxyz);r7.xyz=nativeValue157.xyz;
vec4 nativeValue158=fma((r5).yzxy,(r2).zxyz,-((r7).xyzx));r7.xyz=nativeValue158.xyz;
vec4 nativeValue159=fma((r5).wwww,(r2).xyzx,(r7).xyzx);r2.xyz=nativeValue159.xyz;
vec4 nativeValue160=fma((r2).wwww,(r5).xyzx,(r2).xyzx);r2.xyz=nativeValue160.xyz;
vec4 nativeValue161=((r6).xyzx)+((r2).xyzx);r4.xyz=nativeValue161.xyz;
vec4 nativeValue162=((r5).wwww)*(uintBitsToFloat(uvec4(0x40000000u,0x00000000u,0x00000000u,0x00000000u)));r2.xyzw=nativeValue162.xyzw;
vec4 nativeValue163=fma((r5).zzyx,uintBitsToFloat(uvec4(0x80000000u,0x40000000u,0xc0000000u,0x40000000u)),(r2).xyzw);r2.xyzw=nativeValue163.xyzw;
vec4 nativeValue164=((r2).yzxy)*((r5).zxyz);r6.xyz=nativeValue164.xyz;
vec4 nativeValue165=fma((r5).yzxy,(r2).zxyz,-((r6).xyzx));r6.xyz=nativeValue165.xyz;
vec4 nativeValue166=fma((r5).wwww,(r2).xyzx,(r6).xyzx);r2.xyz=nativeValue166.xyz;
vec4 nativeValue167=fma((r2).wwww,(r5).xyzx,(r2).xyzx);r2.xyz=nativeValue167.xyz;
vec4 nativeValue168=((r4).zxyz)*(-((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy));r5.xyz=nativeValue168.xyz;
vec4 nativeValue169=fma((r4).yzxy,-((C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz),-((r5).xyzx));r5.xyz=nativeValue169.xyz;
vec4 nativeValue170=vec4(dot(((r4).xyzx).xyz,(-((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx)).xyz));r0.y=nativeValue170.y;
vec4 nativeValue171=-((r0).yyyy);r5.w=nativeValue171.w;
vec4 nativeValue172=((r4).xyzx)*((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww);r6.xyz=nativeValue172.xyz;
vec4 nativeValue173=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r6.w=nativeValue173.w;
vec4 nativeValue174=((r5).xyzw)+((r6).xyzw);r5.xyzw=nativeValue174.xyzw;
vec4 nativeValue175=((r5).yzxy)*((C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz);r6.xyz=nativeValue175.xyz;
vec4 nativeValue176=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy,(r5).zxyz,-((r6).xyzx));r6.xyz=nativeValue176.xyz;
vec4 nativeValue177=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r5).xyzx,(r6).xyzx);r5.xyz=nativeValue177.xyz;
vec4 nativeValue178=fma((r5).wwww,(C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx,(r5).xyzx);r5.xyz=nativeValue178.xyz;
vec4 nativeValue179=((r5).xxyz)+((C_cb9[int(floatBitsToInt(r0).z)+0]).xxyz);r0.yzw=nativeValue179.yzw;
vec4 nativeValue180=((r0).yyzw)+(-((C_cb12[7]).xxyz));r0.yzw=nativeValue180.yzw;
vec4 nativeValue181=vec4(dot(((r0).yzwy).xyz,((r0).yzwy).xyz));r0.y=nativeValue181.y;
vec4 nativeValue182=sqrt((r0).yyyy);r2.w=nativeValue182.w;
vec4 nativeValue183=uintBitsToFloat((floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx))<<(floatBitsToUint(uintBitsToFloat(uvec4(0x00000002u,0x00000002u,0x00000002u,0x00000002u)))&uvec4(31u)));r0.y=nativeValue183.y;
vec4 nativeValue184=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint((r0).xxxx)));r0.x=nativeValue184.x;
uint nativeUavAddress185=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress185<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress185]=(r2).xyzw;
vec4 nativeValue186=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000001u,0x00000002u,0x00000003u)))));r0.yzw=nativeValue186.yzw;
uint nativeUavAddress187=(floatBitsToUint((r0).yyyy)).x;
if(nativeUavAddress187<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress187]=(r4).xyzw;
vec4 nativeValue188=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.xy=nativeValue188.xy;
uint nativeUavAddress189=(floatBitsToUint((r0).zzzz)).x;
if(nativeUavAddress189<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress189]=(r1).xyzw;
vec4 nativeValue190=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r3.zw=nativeValue190.zw;
uint nativeUavAddress191=(floatBitsToUint((r0).wwww)).x;
if(nativeUavAddress191<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress191]=(r3).xyzw;
}
return;
}

void main(){d2SourceCompute();}
