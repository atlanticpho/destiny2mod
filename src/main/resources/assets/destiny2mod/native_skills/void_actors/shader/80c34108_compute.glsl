#version 430
layout(local_size_x=64,local_size_y=1,local_size_z=1)in;
uniform vec4 C_cb0[148];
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
vec4 nativeValue28=((r2).yyyy)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r3.y=nativeValue28.y;
vec4 nativeValue29=uintBitsToFloat(floatBitsToUint((r2).xxxx)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r2.x=nativeValue29.x;
vec4 nativeValue30=vec4(floatBitsToUint((r2).xxxx));r2.y=nativeValue30.y;
vec4 nativeValue31=uintBitsToFloat(floatBitsToUint((r2).xxxx)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r2.x=nativeValue31.x;
vec4 nativeValue32=vec4(floatBitsToUint((r2).xxxx));r2.x=nativeValue32.x;
vec4 nativeValue33=((r2).yyyx)*(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x2f800000u,0x2f800000u)));r3.zw=nativeValue33.zw;
vec4 nativeValue34=fma((r2).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x2ecccccdu,0x30b15f16u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0xc0915f16u,0x00000000u)));r2.yz=nativeValue34.yz;
vec4 nativeValue35=uintBitsToFloat(uvec4(greaterThanEqual((r2).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x4f62221du,0x4f800000u,0x00000000u))))*0xffffffffu);r4.xyz=nativeValue35.xyz;
vec4 nativeValue36=uintBitsToFloat((floatBitsToUint((r4).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r4.xyz=nativeValue36.xyz;
vec4 nativeValue37=((r4).yyyz)+((r4).xxxy);r2.xw=nativeValue37.xw;
vec4 nativeValue38=((r2).xxxw)+(uintBitsToFloat(uvec4(0x358637bdu,0x00000000u,0x00000000u,0x358637bdu)));r2.xw=nativeValue38.xw;
vec4 nativeValue39=((r2).xxxw)*(uintBitsToFloat(uvec4(0x3f000000u,0x00000000u,0x00000000u,0x3f000000u)));r2.xw=nativeValue39.xw;
vec4 nativeValue40=fract((r2).xxxw);r2.xw=nativeValue40.xw;
vec4 nativeValue41=((r2).yzyy)*((r2).xwxx);r2.xy=nativeValue41.xy;
vec4 nativeValue42=((r2).xyxx)*(uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x00000000u,0x00000000u)));r2.xy=nativeValue42.xy;
vec4 nativeValue43=((r2).yyyy)+((r2).xxxx);r2.x=nativeValue43.x;
vec4 nativeValue44=sourceSat(((r2).xxxx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu))));r2.x=nativeValue44.x;
vec4 nativeValue45=fma((r2).xxxx,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r3.x=nativeValue45.x;
vec4 nativeValue46=((r0).wwww)+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.w=nativeValue46.w;
vec4 nativeValue47=((r0).wwww)/((C_cb0[89]).xxxx);r0.w=nativeValue47.w;
vec4 nativeValue48=(-((r0).wwww))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r2.x=nativeValue48.x;
vec4 nativeValue49=((r2).xxxx)*((C_cb0[22]).xxxx);r2.x=nativeValue49.x;
vec4 nativeValue50=((r2).xxxx)/((r3).xxxx);r2.w=nativeValue50.w;
vec4 nativeValue51=uintBitsToFloat(uvec4(lessThan((C_cb0[142]).xxxx,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u))))*0xffffffffu);r4.x=nativeValue51.x;
if(floatBitsToUint((r4).xxxx).x!=0u){
vec4 nativeValue52=(C_cb9[int(floatBitsToInt(r0).y)+32]).xyzw;r4.xyzw=nativeValue52.xyzw;
vec4 nativeValue53=(C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx;r5.xyz=nativeValue53.xyz;
}else{
vec4 nativeValue54=uintBitsToFloat(uvec4(lessThan((C_cb0[142]).xxxx,uintBitsToFloat(uvec4(0x3fc00000u,0x3fc00000u,0x3fc00000u,0x3fc00000u))))*0xffffffffu);r5.w=nativeValue54.w;
if(floatBitsToUint((r5).wwww).x!=0u){
vec4 nativeValue55=(-((C_cb0[145]).xyzx))+((C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx);r6.xyz=nativeValue55.xyz;
vec4 nativeValue56=fma((r0).wwww,(r6).xyzx,(C_cb0[145]).xyzx);r5.xyz=nativeValue56.xyz;
vec4 nativeValue57=(-((C_cb0[144]).xyzw))+((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzw);r6.xyzw=nativeValue57.xyzw;
vec4 nativeValue58=fma((r0).wwww,(r6).xyzw,(C_cb0[144]).xyzw);r6.xyzw=nativeValue58.xyzw;
vec4 nativeValue59=vec4(dot(((r6).xyzw).xyzw,((r6).xyzw).xyzw));r5.w=nativeValue59.w;
vec4 nativeValue60=inversesqrt((r5).wwww);r5.w=nativeValue60.w;
vec4 nativeValue61=((r5).wwww)*((r6).xyzw);r4.xyzw=nativeValue61.xyzw;
}else{
vec4 nativeValue62=(-((C_cb0[145]).xyzx))+((C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx);r6.xyz=nativeValue62.xyz;
vec4 nativeValue63=((C_cb0[145]).xyzx)+(-((C_cb0[146]).xyzx));r7.xyz=nativeValue63.xyz;
vec4 nativeValue64=vec4(dot(((r6).xyzx).xyz,((r6).xyzx).xyz));r5.w=nativeValue64.w;
vec4 nativeValue65=sqrt((r5).wwww);r5.w=nativeValue65.w;
vec4 nativeValue66=sourceMax((r5).wwww,uintBitsToFloat(uvec4(0x3727c5acu,0x3727c5acu,0x3727c5acu,0x3727c5acu)));r5.w=nativeValue66.w;
vec4 nativeValue67=((r6).xyzx)/((r5).wwww);r8.xyz=nativeValue67.xyz;
vec4 nativeValue68=vec4(dot(((r7).xyzx).xyz,((r8).xyzx).xyz));r6.w=nativeValue68.w;
vec4 nativeValue69=((r6).wwww)+((r6).wwww);r6.w=nativeValue69.w;
vec4 nativeValue70=fma((r6).wwww,(r8).xyzx,-((r7).xyzx));r8.xyz=nativeValue70.xyz;
vec4 nativeValue71=vec4(dot(((r8).xyzx).xyz,((r8).xyzx).xyz));r6.w=nativeValue71.w;
vec4 nativeValue72=sqrt((r6).wwww);r6.w=nativeValue72.w;
vec4 nativeValue73=sourceMax((r6).wwww,uintBitsToFloat(uvec4(0x3727c5acu,0x3727c5acu,0x3727c5acu,0x3727c5acu)));r6.w=nativeValue73.w;
vec4 nativeValue74=((r8).xyzx)/((r6).wwww);r8.xyz=nativeValue74.xyz;
vec4 nativeValue75=fma((r8).xyzx,(r5).wwww,(C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx);r8.xyz=nativeValue75.xyz;
vec4 nativeValue76=((r8).xyzx)+(-((C_cb0[145]).xyzx));r8.xyz=nativeValue76.xyz;
vec4 nativeValue77=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x40200000u,0x40200000u,0x40200000u,0x40200000u)),(C_cb0[142]).xxxx))*0xffffffffu);r5.w=nativeValue77.w;
if(floatBitsToUint((r5).wwww).x!=0u){
vec4 nativeValue78=vec4(dot(((r7).xyzx).xyz,((r7).xyzx).xyz));r5.w=nativeValue78.w;
vec4 nativeValue79=sqrt((r5).wwww);r5.w=nativeValue79.w;
vec4 nativeValue80=sourceMax((r5).wwww,uintBitsToFloat(uvec4(0x3727c5acu,0x3727c5acu,0x3727c5acu,0x3727c5acu)));r5.w=nativeValue80.w;
vec4 nativeValue81=((C_cb0[146]).xyzx)+(-((C_cb0[147]).xyzx));r9.xyz=nativeValue81.xyz;
vec4 nativeValue82=((r7).xyzx)/((r5).wwww);r10.xyz=nativeValue82.xyz;
vec4 nativeValue83=vec4(dot(((r9).xyzx).xyz,((r10).xyzx).xyz));r6.w=nativeValue83.w;
vec4 nativeValue84=((r6).wwww)+((r6).wwww);r6.w=nativeValue84.w;
vec4 nativeValue85=fma((r6).wwww,(r10).xyzx,-((r9).xyzx));r9.xyz=nativeValue85.xyz;
vec4 nativeValue86=vec4(dot(((r9).xyzx).xyz,((r9).xyzx).xyz));r6.w=nativeValue86.w;
vec4 nativeValue87=sqrt((r6).wwww);r6.w=nativeValue87.w;
vec4 nativeValue88=sourceMax((r6).wwww,uintBitsToFloat(uvec4(0x3727c5acu,0x3727c5acu,0x3727c5acu,0x3727c5acu)));r6.w=nativeValue88.w;
vec4 nativeValue89=((r9).xyzx)/((r6).wwww);r9.xyz=nativeValue89.xyz;
vec4 nativeValue90=fma((r9).xyzx,(r5).wwww,(C_cb0[145]).xyzx);r9.xyz=nativeValue90.xyz;
vec4 nativeValue91=((r9).xyzx)+(-((C_cb0[146]).xyzx));r9.xyz=nativeValue91.xyz;
vec4 nativeValue92=((r9).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r9.xyz=nativeValue92.xyz;
}else{
vec4 nativeValue93=(r7).xyzx;r9.xyz=nativeValue93.xyz;
}
vec4 nativeValue94=(-((r7).xyzx))+((r9).xyzx);r9.xyz=nativeValue94.xyz;
vec4 nativeValue95=fma((r9).xyzx,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x00000000u)),(r7).xyzx);r7.xyz=nativeValue95.xyz;
vec4 nativeValue96=fma((r8).xyzx,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)),-((r6).xyzx));r8.xyz=nativeValue96.xyz;
vec4 nativeValue97=fma((r8).xyzx,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x00000000u)),(r6).xyzx);r6.xyz=nativeValue97.xyz;
vec4 nativeValue98=((r0).wwww)*((r0).wwww);r5.w=nativeValue98.w;
vec4 nativeValue99=((r0).wwww)*((r5).wwww);r6.w=nativeValue99.w;
vec4 nativeValue100=((r5).wwww)*(uintBitsToFloat(uvec4(0x40400000u,0x40400000u,0x40400000u,0x40400000u)));r7.w=nativeValue100.w;
vec4 nativeValue101=fma((r6).wwww,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),-((r7).wwww));r8.x=nativeValue101.x;
vec4 nativeValue102=((r8).xxxx)+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r8.x=nativeValue102.x;
vec4 nativeValue103=fma((r6).wwww,uintBitsToFloat(uvec4(0xc0000000u,0xc0000000u,0xc0000000u,0xc0000000u)),(r7).wwww);r7.w=nativeValue103.w;
vec4 nativeValue104=fma(-((r5).wwww),uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r6).wwww);r6.w=nativeValue104.w;
vec4 nativeValue105=((r0).wwww)+((r6).wwww);r6.w=nativeValue105.w;
vec4 nativeValue106=fma((r5).wwww,(r0).wwww,-((r5).wwww));r5.w=nativeValue106.w;
vec4 nativeValue107=((r7).wwww)*((C_cb9[int(floatBitsToInt(r0).y)+0]).xxyz);r8.yzw=nativeValue107.yzw;
vec4 nativeValue108=fma((r8).xxxx,(C_cb0[145]).xyzx,(r8).yzwy);r8.xyz=nativeValue108.xyz;
vec4 nativeValue109=fma((r6).wwww,(r7).xyzx,(r8).xyzx);r7.xyz=nativeValue109.xyz;
vec4 nativeValue110=fma((r5).wwww,(r6).xyzx,(r7).xyzx);r5.xyz=nativeValue110.xyz;
vec4 nativeValue111=(-((C_cb0[144]).xyzw))+((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzw);r6.xyzw=nativeValue111.xyzw;
vec4 nativeValue112=fma((r0).wwww,(r6).xyzw,(C_cb0[144]).xyzw);r6.xyzw=nativeValue112.xyzw;
vec4 nativeValue113=vec4(dot(((r6).xyzw).xyzw,((r6).xyzw).xyzw));r0.y=nativeValue113.y;
vec4 nativeValue114=inversesqrt((r0).yyyy);r0.y=nativeValue114.y;
vec4 nativeValue115=((r0).yyyy)*((r6).xyzw);r4.xyzw=nativeValue115.xyzw;
}
}
vec4 nativeValue116=((C_cb9[int(floatBitsToInt(r0).z)+0]).zxyz)*((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy);r6.xyz=nativeValue116.xyz;
vec4 nativeValue117=fma((C_cb9[int(floatBitsToInt(r0).z)+0]).yzxy,(C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz,-((r6).xyzx));r6.xyz=nativeValue117.xyz;
vec4 nativeValue118=vec4(dot(((C_cb9[int(floatBitsToInt(r0).z)+0]).xyzx).xyz,((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx).xyz));r0.y=nativeValue118.y;
vec4 nativeValue119=-((r0).yyyy);r6.w=nativeValue119.w;
vec4 nativeValue120=(C_cb9[int(floatBitsToInt(r0).z)+0]).xyzx;r7.xyz=nativeValue120.xyz;
vec4 nativeValue121=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r7.w=nativeValue121.w;
vec4 nativeValue122=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r7).xyzw,(r6).xyzw);r6.xyzw=nativeValue122.xyzw;
vec4 nativeValue123=((r6).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz));r7.xyz=nativeValue123.xyz;
vec4 nativeValue124=fma(-((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy),(r6).zxyz,-((r7).xyzx));r7.xyz=nativeValue124.xyz;
vec4 nativeValue125=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r6).xyzx,(r7).xyzx);r6.xyz=nativeValue125.xyz;
vec4 nativeValue126=fma((r6).wwww,-((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx),(r6).xyzx);r6.xyz=nativeValue126.xyz;
vec4 nativeValue127=((r4).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz));r7.xyz=nativeValue127.xyz;
vec4 nativeValue128=fma(-((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy),(r4).zxyz,-((r7).xyzx));r7.xyz=nativeValue128.xyz;
vec4 nativeValue129=vec4(dot((-((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx)).xyz,((r4).xyzx).xyz));r0.y=nativeValue129.y;
vec4 nativeValue130=-((r0).yyyy);r8.w=nativeValue130.w;
vec4 nativeValue131=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r4).xyzx,(r7).xyzx);r8.xyz=nativeValue131.xyz;
vec4 nativeValue132=(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x3f800000u)))*((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzw);r7.xyzw=nativeValue132.xyzw;
vec4 nativeValue133=fma((r4).wwww,(r7).xyzw,(r8).xyzw);r4.xyzw=nativeValue133.xyzw;
vec4 nativeValue134=((r5).zxyz)*((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy);r7.xyz=nativeValue134.xyz;
vec4 nativeValue135=fma((r5).yzxy,(C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz,-((r7).xyzx));r7.xyz=nativeValue135.xyz;
vec4 nativeValue136=vec4(dot(((r5).xyzx).xyz,((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx).xyz));r0.y=nativeValue136.y;
vec4 nativeValue137=-((r0).yyyy);r7.w=nativeValue137.w;
vec4 nativeValue138=((r5).xyzx)*((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww);r5.xyz=nativeValue138.xyz;
vec4 nativeValue139=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r5.w=nativeValue139.w;
vec4 nativeValue140=((r5).xyzw)+((r7).xyzw);r5.xyzw=nativeValue140.xyzw;
vec4 nativeValue141=((r5).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz));r7.xyz=nativeValue141.xyz;
vec4 nativeValue142=fma(-((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy),(r5).zxyz,-((r7).xyzx));r7.xyz=nativeValue142.xyz;
vec4 nativeValue143=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r5).xyzx,(r7).xyzx);r5.xyz=nativeValue143.xyz;
vec4 nativeValue144=fma((r5).wwww,-((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx),(r5).xyzx);r5.xyz=nativeValue144.xyz;
vec4 nativeValue145=((r5).xyzx)+(-((r6).xyzx));r2.xyz=nativeValue145.xyz;
vec4 nativeValue146=((r4).wwww)*(uintBitsToFloat(uvec4(0x3a83126fu,0x00000000u,0x00000000u,0x00000000u)));r5.xyzw=nativeValue146.xyzw;
vec4 nativeValue147=fma((r4).zzyx,uintBitsToFloat(uvec4(0x80000000u,0x3a83126fu,0xba83126fu,0x3a83126fu)),(r5).xyzw);r5.xyzw=nativeValue147.xyzw;
vec4 nativeValue148=((r4).zxyz)*((r5).yzxy);r6.xyz=nativeValue148.xyz;
vec4 nativeValue149=fma((r4).yzxy,(r5).zxyz,-((r6).xyzx));r6.xyz=nativeValue149.xyz;
vec4 nativeValue150=fma((r4).wwww,(r5).xyzx,(r6).xyzx);r5.xyz=nativeValue150.xyz;
vec4 nativeValue151=fma((r5).wwww,(r4).xyzx,(r5).xyzx);r4.xyz=nativeValue151.xyz;
vec4 nativeValue152=((r2).zxyz)*(-((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy));r5.xyz=nativeValue152.xyz;
vec4 nativeValue153=fma((r2).yzxy,-((C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz),-((r5).xyzx));r5.xyz=nativeValue153.xyz;
vec4 nativeValue154=vec4(dot(((r2).xyzx).xyz,(-((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx)).xyz));r0.y=nativeValue154.y;
vec4 nativeValue155=-((r0).yyyy);r5.w=nativeValue155.w;
vec4 nativeValue156=((r2).xyzx)*((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww);r6.xyz=nativeValue156.xyz;
vec4 nativeValue157=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r6.w=nativeValue157.w;
vec4 nativeValue158=((r5).xyzw)+((r6).xyzw);r5.xyzw=nativeValue158.xyzw;
vec4 nativeValue159=((r5).yzxy)*((C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz);r6.xyz=nativeValue159.xyz;
vec4 nativeValue160=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy,(r5).zxyz,-((r6).xyzx));r6.xyz=nativeValue160.xyz;
vec4 nativeValue161=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r5).xyzx,(r6).xyzx);r5.xyz=nativeValue161.xyz;
vec4 nativeValue162=fma((r5).wwww,(C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx,(r5).xyzx);r5.xyz=nativeValue162.xyz;
vec4 nativeValue163=((r5).xxyz)+((C_cb9[int(floatBitsToInt(r0).z)+0]).xxyz);r0.yzw=nativeValue163.yzw;
vec4 nativeValue164=((r0).yyzw)+(-((C_cb12[7]).xxyz));r0.yzw=nativeValue164.yzw;
vec4 nativeValue165=vec4(dot(((r0).yzwy).xyz,((r0).yzwy).xyz));r0.y=nativeValue165.y;
vec4 nativeValue166=sqrt((r0).yyyy);r4.w=nativeValue166.w;
vec4 nativeValue167=uintBitsToFloat((floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx))<<(floatBitsToUint(uintBitsToFloat(uvec4(0x00000002u,0x00000002u,0x00000002u,0x00000002u)))&uvec4(31u)));r0.y=nativeValue167.y;
vec4 nativeValue168=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint((r0).xxxx)));r0.x=nativeValue168.x;
uint nativeUavAddress169=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress169<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress169]=(r4).xyzw;
vec4 nativeValue170=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000001u,0x00000002u,0x00000003u)))));r0.yzw=nativeValue170.yzw;
uint nativeUavAddress171=(floatBitsToUint((r0).yyyy)).x;
if(nativeUavAddress171<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress171]=(r2).xyzw;
vec4 nativeValue172=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.xyw=nativeValue172.xyw;
uint nativeUavAddress173=(floatBitsToUint((r0).zzzz)).x;
if(nativeUavAddress173<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress173]=(r1).xyzw;
uint nativeUavAddress174=(floatBitsToUint((r0).wwww)).x;
if(nativeUavAddress174<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress174]=(r3).xyzw;
}
return;
}

void main(){d2SourceCompute();}
