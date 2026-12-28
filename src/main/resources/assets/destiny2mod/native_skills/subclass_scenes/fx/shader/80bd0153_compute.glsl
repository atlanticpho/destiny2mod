#version 430
layout(local_size_x=64,local_size_y=1,local_size_z=1)in;
uniform vec4 C_cb0[92];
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
vec4 r0,r1,r2,r3,r4,r5,r6,r7;
vec4 nativeValue0=(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)))+((C_cb0[89]).xxxx);r0.x=nativeValue0.x;
vec4 nativeValue1=uintBitsToFloat(sourceFtou((r0).xxxx));r0.x=nativeValue1.x;
vec4 nativeValue2=uintBitsToFloat(uvec4(lessThan(floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx),floatBitsToUint((r0).xxxx)))*0xffffffffu);r0.x=nativeValue2.x;
if(floatBitsToUint((r0).xxxx).x!=0u){
vec4 nativeValue3=uintBitsToFloat(sourceFtou((C_cb0[91]).xxxx));r0.x=nativeValue3.x;
vec4 nativeValue4=(uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)))+((C_cb10[1]).xxxx);r0.y=nativeValue4.y;
vec4 nativeValue5=uintBitsToFloat(uvec4(lessThan((C_cb0[23]).xxxx,(C_cb0[24]).xxxx))*0xffffffffu);r0.z=nativeValue5.z;
vec4 nativeValue6=uintBitsToFloat((floatBitsToUint((r0).zzzz))&(floatBitsToUint((C_cb0[23]).xxxx)));r0.z=nativeValue6.z;
vec4 nativeValue7=intBitsToFloat(sourceFtoi((r0).yyzy));r0.yz=nativeValue7.yz;
vec4 nativeValue8=uintBitsToFloat((floatBitsToUint((r0).zzzz))+(floatBitsToUint((r0).yyyy)));r0.y=nativeValue8.y;
vec4 nativeValue9=vec4(floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx));r0.z=nativeValue9.z;
vec4 nativeValue10=((r0).zzzz)+((C_cb0[19]).xxxx);r1.y=nativeValue10.y;
vec4 nativeValue11=((r1).yyyy)+((C_cb0[21]).xxxx);r0.z=nativeValue11.z;
vec4 nativeValue12=uintBitsToFloat(sourceFtou((r0).zzzz));r0.z=nativeValue12.z;
vec4 nativeValue13=uintBitsToFloat((floatBitsToUint((r0).zzzz))^(floatBitsToUint(uintBitsToFloat(uvec4(0x0000003du,0x0000003du,0x0000003du,0x0000003du)))));r0.w=nativeValue13.w;
vec4 nativeValue14=uintBitsToFloat((floatBitsToUint((r0).zzzz))>>(floatBitsToUint(uintBitsToFloat(uvec4(0x00000010u,0x00000010u,0x00000010u,0x00000010u)))&uvec4(31u)));r0.z=nativeValue14.z;
vec4 nativeValue15=uintBitsToFloat((floatBitsToUint((r0).zzzz))^(floatBitsToUint((r0).wwww)));r0.z=nativeValue15.z;
vec4 nativeValue16=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x00000009u,0x00000009u,0x00000009u,0x00000009u))));r0.z=nativeValue16.z;
vec4 nativeValue17=uintBitsToFloat((floatBitsToUint((r0).zzzz))>>(floatBitsToUint(uintBitsToFloat(uvec4(0x00000004u,0x00000004u,0x00000004u,0x00000004u)))&uvec4(31u)));r0.w=nativeValue17.w;
vec4 nativeValue18=uintBitsToFloat((floatBitsToUint((r0).wwww))^(floatBitsToUint((r0).zzzz)));r0.z=nativeValue18.z;
vec4 nativeValue19=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x27d4eb2du,0x27d4eb2du,0x27d4eb2du,0x27d4eb2du))));r0.z=nativeValue19.z;
vec4 nativeValue20=uintBitsToFloat((floatBitsToUint((r0).zzzz))>>(floatBitsToUint(uintBitsToFloat(uvec4(0x0000000fu,0x0000000fu,0x0000000fu,0x0000000fu)))&uvec4(31u)));r0.w=nativeValue20.w;
vec4 nativeValue21=uintBitsToFloat((floatBitsToUint((r0).wwww))^(floatBitsToUint((r0).zzzz)));r0.z=nativeValue21.z;
vec4 nativeValue22=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue22.z;
vec4 nativeValue23=vec4(floatBitsToUint((r0).zzzz));r0.w=nativeValue23.w;
vec4 nativeValue24=((r0).wwww)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r1.w=nativeValue24.w;
vec4 nativeValue25=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue25.z;
vec4 nativeValue26=vec4(floatBitsToUint((r0).zzzz));r0.w=nativeValue26.w;
vec4 nativeValue27=((r0).wwww)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r2.x=nativeValue27.x;
vec4 nativeValue28=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue28.z;
vec4 nativeValue29=vec4(floatBitsToUint((r0).zzzz));r0.w=nativeValue29.w;
vec4 nativeValue30=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue30.z;
vec4 nativeValue31=vec4(floatBitsToUint((r0).zzzz));r3.x=nativeValue31.x;
vec4 nativeValue32=((r3).xxxx)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r2.z=nativeValue32.z;
vec4 nativeValue33=((r0).wwww)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r2.y=nativeValue33.y;
vec4 nativeValue34=fma((r0).wwww,uintBitsToFloat(uvec4(0x2ecc3548u,0x309b425fu,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0xc07684beu,0x00000000u,0x00000000u)));r3.xy=nativeValue34.xy;
vec4 nativeValue35=uintBitsToFloat(uvec4(greaterThanEqual((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x4f5d70a4u,0x4f800000u,0x00000000u))))*0xffffffffu);r4.xyz=nativeValue35.xyz;
vec4 nativeValue36=uintBitsToFloat((floatBitsToUint((r4).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r4.xyz=nativeValue36.xyz;
vec4 nativeValue37=((r4).yyyz)+((r4).xxxy);r3.zw=nativeValue37.zw;
vec4 nativeValue38=((r3).zzzw)+(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x358637bdu,0x358637bdu)));r3.zw=nativeValue38.zw;
vec4 nativeValue39=((r3).zzzw)*(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f000000u,0x3f000000u)));r3.zw=nativeValue39.zw;
vec4 nativeValue40=fract((r3).zzzw);r3.zw=nativeValue40.zw;
vec4 nativeValue41=((r3).xyxx)*((r3).zwzz);r3.xy=nativeValue41.xy;
vec4 nativeValue42=((r3).xyxx)*(uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x00000000u,0x00000000u)));r3.xy=nativeValue42.xy;
vec4 nativeValue43=((r3).yyyy)+((r3).xxxx);r0.w=nativeValue43.w;
vec4 nativeValue44=sourceSat(((r0).wwww)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu))));r0.w=nativeValue44.w;
vec4 nativeValue45=((r0).wwww)*(uintBitsToFloat(uvec4(0x3e19999au,0x3e19999au,0x3e19999au,0x3e19999au)));r0.w=nativeValue45.w;
vec4 nativeValue46=(uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)))+((C_cb10[0]).xxxx);r3.x=nativeValue46.x;
vec4 nativeValue47=intBitsToFloat(sourceFtoi((r3).xxxx));r3.x=nativeValue47.x;
vec4 nativeValue48=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue48.z;
vec4 nativeValue49=vec4(floatBitsToUint((r0).zzzz));r3.y=nativeValue49.y;
vec4 nativeValue50=fma((r3).yyyy,uintBitsToFloat(uvec4(0x30000000u,0x30000000u,0x30000000u,0x30000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r4.x=nativeValue50.x;
vec4 nativeValue51=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue51.z;
vec4 nativeValue52=vec4(floatBitsToUint((r0).zzzz));r3.y=nativeValue52.y;
vec4 nativeValue53=fma((r3).yyyy,uintBitsToFloat(uvec4(0x30000000u,0x30000000u,0x30000000u,0x30000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r4.y=nativeValue53.y;
vec4 nativeValue54=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue54.z;
vec4 nativeValue55=vec4(floatBitsToUint((r0).zzzz));r0.z=nativeValue55.z;
vec4 nativeValue56=fma((r0).zzzz,uintBitsToFloat(uvec4(0x30000000u,0x30000000u,0x30000000u,0x30000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r4.z=nativeValue56.z;
vec4 nativeValue57=vec4(dot(((r4).xyzx).xyz,((r4).xyzx).xyz));r0.z=nativeValue57.z;
vec4 nativeValue58=inversesqrt((r0).zzzz);r0.z=nativeValue58.z;
vec4 nativeValue59=((r0).zzzz)*((r4).xxyz);r3.yzw=nativeValue59.yzw;
vec4 nativeValue60=sourceMax((r0).wwww,uintBitsToFloat(uvec4(0x3a83126fu,0x3a83126fu,0x3a83126fu,0x3a83126fu)));r0.z=nativeValue60.z;
vec4 nativeValue61=((r0).zzzz)*((r3).yyzw);r3.yzw=nativeValue61.yzw;
vec4 nativeValue62=((C_cb9[int(floatBitsToInt(r0).y)+0]).zxyz)*((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy);r4.xyz=nativeValue62.xyz;
vec4 nativeValue63=fma((C_cb9[int(floatBitsToInt(r0).y)+0]).yzxy,(C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz,-((r4).xyzx));r4.xyz=nativeValue63.xyz;
vec4 nativeValue64=vec4(dot(((C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx).xyz,((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx).xyz));r0.z=nativeValue64.z;
vec4 nativeValue65=-((r0).zzzz);r4.w=nativeValue65.w;
vec4 nativeValue66=(C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx;r5.xyz=nativeValue66.xyz;
vec4 nativeValue67=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r5.w=nativeValue67.w;
vec4 nativeValue68=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r5).xyzw,(r4).xyzw);r4.xyzw=nativeValue68.xyzw;
vec4 nativeValue69=((r4).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz));r5.xyz=nativeValue69.xyz;
vec4 nativeValue70=fma(-((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy),(r4).zxyz,-((r5).xyzx));r5.xyz=nativeValue70.xyz;
vec4 nativeValue71=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r4).xyzx,(r5).xyzx);r4.xyz=nativeValue71.xyz;
vec4 nativeValue72=fma((r4).wwww,-((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx),(r4).xyzx);r4.xyz=nativeValue72.xyz;
vec4 nativeValue73=((C_cb9[int(floatBitsToInt(r3).x)+32]).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz));r5.xyz=nativeValue73.xyz;
vec4 nativeValue74=fma(-((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy),(C_cb9[int(floatBitsToInt(r3).x)+32]).zxyz,-((r5).xyzx));r5.xyz=nativeValue74.xyz;
vec4 nativeValue75=vec4(dot((-((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx)).xyz,((C_cb9[int(floatBitsToInt(r3).x)+32]).xyzx).xyz));r0.z=nativeValue75.z;
vec4 nativeValue76=-((r0).zzzz);r6.w=nativeValue76.w;
vec4 nativeValue77=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(C_cb9[int(floatBitsToInt(r3).x)+32]).xyzx,(r5).xyzx);r6.xyz=nativeValue77.xyz;
vec4 nativeValue78=(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x3f800000u)))*((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzw);r5.xyzw=nativeValue78.xyzw;
vec4 nativeValue79=fma((C_cb9[int(floatBitsToInt(r3).x)+32]).wwww,(r5).xyzw,(r6).xyzw);r5.xyzw=nativeValue79.xyzw;
vec4 nativeValue80=((C_cb9[int(floatBitsToInt(r3).x)+0]).zxyz)*((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy);r6.xyz=nativeValue80.xyz;
vec4 nativeValue81=fma((C_cb9[int(floatBitsToInt(r3).x)+0]).yzxy,(C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz,-((r6).xyzx));r6.xyz=nativeValue81.xyz;
vec4 nativeValue82=vec4(dot(((C_cb9[int(floatBitsToInt(r3).x)+0]).xyzx).xyz,((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx).xyz));r0.z=nativeValue82.z;
vec4 nativeValue83=-((r0).zzzz);r6.w=nativeValue83.w;
vec4 nativeValue84=(C_cb9[int(floatBitsToInt(r3).x)+0]).xyzx;r7.xyz=nativeValue84.xyz;
vec4 nativeValue85=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r7.w=nativeValue85.w;
vec4 nativeValue86=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r7).xyzw,(r6).xyzw);r6.xyzw=nativeValue86.xyzw;
vec4 nativeValue87=((r6).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz));r7.xyz=nativeValue87.xyz;
vec4 nativeValue88=fma(-((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy),(r6).zxyz,-((r7).xyzx));r7.xyz=nativeValue88.xyz;
vec4 nativeValue89=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r6).xyzx,(r7).xyzx);r6.xyz=nativeValue89.xyz;
vec4 nativeValue90=fma((r6).wwww,-((C_cb9[int(floatBitsToInt(r0).y)+32]).xxyz),(r6).xxyz);r0.yzw=nativeValue90.yzw;
vec4 nativeValue91=((r0).yyzw)+(-((r4).xxyz));r0.yzw=nativeValue91.yzw;
vec4 nativeValue92=((r3).wyzw)*(-((r5).yzxy));r4.xyz=nativeValue92.xyz;
vec4 nativeValue93=fma((r3).zwyz,-((r5).zxyz),-((r4).xyzx));r4.xyz=nativeValue93.xyz;
vec4 nativeValue94=vec4(dot(((r3).yzwy).xyz,(-((r5).xyzx)).xyz));r3.x=nativeValue94.x;
vec4 nativeValue95=-((r3).xxxx);r4.w=nativeValue95.w;
vec4 nativeValue96=((r3).yzwy)*((r5).wwww);r3.xyz=nativeValue96.xyz;
vec4 nativeValue97=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r3.w=nativeValue97.w;
vec4 nativeValue98=((r3).xyzw)+((r4).xyzw);r3.xyzw=nativeValue98.xyzw;
vec4 nativeValue99=((r3).yzxy)*((r5).zxyz);r4.xyz=nativeValue99.xyz;
vec4 nativeValue100=fma((r5).yzxy,(r3).zxyz,-((r4).xyzx));r4.xyz=nativeValue100.xyz;
vec4 nativeValue101=fma((r5).wwww,(r3).xyzx,(r4).xyzx);r3.xyz=nativeValue101.xyz;
vec4 nativeValue102=fma((r3).wwww,(r5).xyzx,(r3).xyzx);r3.xyz=nativeValue102.xyz;
vec4 nativeValue103=((r0).yzwy)+((r3).xyzx);r3.xyz=nativeValue103.xyz;
vec4 nativeValue104=((r5).wwww)*(uintBitsToFloat(uvec4(0x3a83126fu,0x00000000u,0x00000000u,0x00000000u)));r4.xyzw=nativeValue104.xyzw;
vec4 nativeValue105=fma((r5).zzyx,uintBitsToFloat(uvec4(0x80000000u,0x3a83126fu,0xba83126fu,0x3a83126fu)),(r4).xyzw);r4.xyzw=nativeValue105.xyzw;
vec4 nativeValue106=((r4).yyzx)*((r5).zzxy);r0.yzw=nativeValue106.yzw;
vec4 nativeValue107=fma((r5).yyzx,(r4).zzxy,-((r0).yyzw));r0.yzw=nativeValue107.yzw;
vec4 nativeValue108=fma((r5).wwww,(r4).xxyz,(r0).yyzw);r0.yzw=nativeValue108.yzw;
vec4 nativeValue109=fma((r4).wwww,(r5).xyzx,(r0).yzwy);r4.xyz=nativeValue109.xyz;
vec4 nativeValue110=uintBitsToFloat((floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx))<<(floatBitsToUint(uintBitsToFloat(uvec4(0x00000002u,0x00000002u,0x00000002u,0x00000002u)))&uvec4(31u)));r0.y=nativeValue110.y;
vec4 nativeValue111=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint((r0).xxxx)));r0.x=nativeValue111.x;
vec4 nativeValue112=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r4.w=nativeValue112.w;
uint nativeUavAddress113=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress113<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress113]=(r4).xyzw;
vec4 nativeValue114=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000001u,0x00000002u,0x00000003u)))));r0.yzw=nativeValue114.yzw;
vec4 nativeValue115=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r3.w=nativeValue115.w;
uint nativeUavAddress116=(floatBitsToUint((r0).yyyy)).x;
if(nativeUavAddress116<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress116]=(r3).xyzw;
vec4 nativeValue117=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.xz=nativeValue117.xz;
uint nativeUavAddress118=(floatBitsToUint((r0).zzzz)).x;
if(nativeUavAddress118<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress118]=(r1).xyzw;
vec4 nativeValue119=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.w=nativeValue119.w;
uint nativeUavAddress120=(floatBitsToUint((r0).wwww)).x;
if(nativeUavAddress120<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress120]=(r2).xyzw;
}
return;
}

void main(){d2SourceCompute();}
