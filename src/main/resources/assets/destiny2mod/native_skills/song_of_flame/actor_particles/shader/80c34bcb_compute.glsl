#version 430
layout(local_size_x=64,local_size_y=1,local_size_z=1)in;
uniform vec4 C_cb0[92];
uniform vec4 C_cb9[64];
uniform vec4 C_cb10[4];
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
vec4 r0,r1,r2,r3,r4,r5,r6,r7,r8;
vec4 nativeValue0=(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)))+((C_cb0[89]).xxxx);r0.x=nativeValue0.x;
vec4 nativeValue1=uintBitsToFloat(sourceFtou((r0).xxxx));r0.x=nativeValue1.x;
vec4 nativeValue2=uintBitsToFloat(uvec4(lessThan(floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx),floatBitsToUint((r0).xxxx)))*0xffffffffu);r0.x=nativeValue2.x;
if(floatBitsToUint((r0).xxxx).x!=0u){
vec4 nativeValue3=uintBitsToFloat(sourceFtou((C_cb0[91]).xxxx));r0.x=nativeValue3.x;
vec4 nativeValue4=(uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)))+((C_cb10[1]).xxxx);r0.y=nativeValue4.y;
vec4 nativeValue5=intBitsToFloat(sourceFtoi((r0).yyyy));r0.y=nativeValue5.y;
vec4 nativeValue6=intBitsToFloat(sourceFtoi((C_cb0[23]).xxxx));r0.z=nativeValue6.z;
vec4 nativeValue7=uintBitsToFloat((floatBitsToUint((r0).zzzz))+(floatBitsToUint((r0).yyyy)));r0.y=nativeValue7.y;
vec4 nativeValue8=(uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)))+((C_cb10[3]).xxxx);r0.z=nativeValue8.z;
vec4 nativeValue9=uintBitsToFloat(uvec4(lessThan((C_cb0[23]).xxxx,(C_cb0[24]).xxxx))*0xffffffffu);r0.w=nativeValue9.w;
vec4 nativeValue10=uintBitsToFloat((floatBitsToUint((r0).wwww))&(floatBitsToUint((C_cb0[23]).xxxx)));r0.w=nativeValue10.w;
vec4 nativeValue11=intBitsToFloat(sourceFtoi((r0).zzzw));r0.zw=nativeValue11.zw;
vec4 nativeValue12=uintBitsToFloat((floatBitsToUint((r0).wwww))+(floatBitsToUint((r0).zzzz)));r0.z=nativeValue12.z;
vec4 nativeValue13=vec4(floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx));r0.w=nativeValue13.w;
vec4 nativeValue14=((r0).wwww)+((C_cb0[19]).xxxx);r1.y=nativeValue14.y;
vec4 nativeValue15=((r1).yyyy)+((C_cb0[21]).xxxx);r0.w=nativeValue15.w;
vec4 nativeValue16=uintBitsToFloat(sourceFtou((r0).wwww));r0.w=nativeValue16.w;
vec4 nativeValue17=uintBitsToFloat((floatBitsToUint((r0).wwww))^(floatBitsToUint(uintBitsToFloat(uvec4(0x0000003du,0x0000003du,0x0000003du,0x0000003du)))));r2.x=nativeValue17.x;
vec4 nativeValue18=uintBitsToFloat((floatBitsToUint((r0).wwww))>>(floatBitsToUint(uintBitsToFloat(uvec4(0x00000010u,0x00000010u,0x00000010u,0x00000010u)))&uvec4(31u)));r0.w=nativeValue18.w;
vec4 nativeValue19=uintBitsToFloat((floatBitsToUint((r0).wwww))^(floatBitsToUint((r2).xxxx)));r0.w=nativeValue19.w;
vec4 nativeValue20=uintBitsToFloat(floatBitsToUint((r0).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x00000009u,0x00000009u,0x00000009u,0x00000009u))));r0.w=nativeValue20.w;
vec4 nativeValue21=uintBitsToFloat((floatBitsToUint((r0).wwww))>>(floatBitsToUint(uintBitsToFloat(uvec4(0x00000004u,0x00000004u,0x00000004u,0x00000004u)))&uvec4(31u)));r2.x=nativeValue21.x;
vec4 nativeValue22=uintBitsToFloat((floatBitsToUint((r0).wwww))^(floatBitsToUint((r2).xxxx)));r0.w=nativeValue22.w;
vec4 nativeValue23=uintBitsToFloat(floatBitsToUint((r0).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x27d4eb2du,0x27d4eb2du,0x27d4eb2du,0x27d4eb2du))));r0.w=nativeValue23.w;
vec4 nativeValue24=uintBitsToFloat((floatBitsToUint((r0).wwww))>>(floatBitsToUint(uintBitsToFloat(uvec4(0x0000000fu,0x0000000fu,0x0000000fu,0x0000000fu)))&uvec4(31u)));r2.x=nativeValue24.x;
vec4 nativeValue25=uintBitsToFloat((floatBitsToUint((r0).wwww))^(floatBitsToUint((r2).xxxx)));r0.w=nativeValue25.w;
vec4 nativeValue26=uintBitsToFloat(floatBitsToUint((r0).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.w=nativeValue26.w;
vec4 nativeValue27=vec4(floatBitsToUint((r0).wwww));r2.x=nativeValue27.x;
vec4 nativeValue28=uintBitsToFloat(floatBitsToUint((r0).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.w=nativeValue28.w;
vec4 nativeValue29=vec4(floatBitsToUint((r0).wwww));r2.y=nativeValue29.y;
vec4 nativeValue30=((r2).xxxx)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r1.w=nativeValue30.w;
vec4 nativeValue31=fma((r2).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x2e9701b8u,0x307f9470u)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0xc03f9470u)));r2.zw=nativeValue31.zw;
vec4 nativeValue32=uintBitsToFloat(uvec4(greaterThanEqual((r2).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x4f4f328bu,0x4f800000u,0x00000000u))))*0xffffffffu);r3.xyz=nativeValue32.xyz;
vec4 nativeValue33=uintBitsToFloat((floatBitsToUint((r3).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r3.xyz=nativeValue33.xyz;
vec4 nativeValue34=((r3).yzyy)+((r3).xyxx);r3.xy=nativeValue34.xy;
vec4 nativeValue35=((r3).xyxx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x00000000u,0x00000000u)));r3.xy=nativeValue35.xy;
vec4 nativeValue36=((r3).xyxx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x00000000u,0x00000000u)));r3.xy=nativeValue36.xy;
vec4 nativeValue37=fract((r3).xyxx);r3.xy=nativeValue37.xy;
vec4 nativeValue38=((r2).zzwz)*((r3).xxyx);r2.xz=nativeValue38.xz;
vec4 nativeValue39=((r2).xxzx)*(uintBitsToFloat(uvec4(0x40000000u,0x00000000u,0x40000000u,0x00000000u)));r2.xz=nativeValue39.xz;
vec4 nativeValue40=((r2).zzzz)+((r2).xxxx);r2.x=nativeValue40.x;
vec4 nativeValue41=sourceSat(((r2).xxxx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu))));r2.x=nativeValue41.x;
vec4 nativeValue42=((r2).xxxx)+(uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)));r2.x=nativeValue42.x;
vec4 nativeValue43=((r2).yyyy)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r3.x=nativeValue43.x;
vec4 nativeValue44=fma((r2).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x2d87fbadu,0x3143406au)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0xc133406au)));r2.zw=nativeValue44.zw;
vec4 nativeValue45=uintBitsToFloat(uvec4(greaterThanEqual((r2).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x4f6c4ec6u,0x4f800000u,0x00000000u))))*0xffffffffu);r4.xyz=nativeValue45.xyz;
vec4 nativeValue46=uintBitsToFloat((floatBitsToUint((r4).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r4.xyz=nativeValue46.xyz;
vec4 nativeValue47=((r4).yyzy)+((r4).xxyx);r3.yz=nativeValue47.yz;
vec4 nativeValue48=((r3).yyzy)+(uintBitsToFloat(uvec4(0x00000000u,0x358637bdu,0x358637bdu,0x00000000u)));r3.yz=nativeValue48.yz;
vec4 nativeValue49=((r3).yyzy)*(uintBitsToFloat(uvec4(0x00000000u,0x3f000000u,0x3f000000u,0x00000000u)));r3.yz=nativeValue49.yz;
vec4 nativeValue50=fract((r3).yyzy);r3.yz=nativeValue50.yz;
vec4 nativeValue51=((r2).zzwz)*((r3).yyzy);r2.yz=nativeValue51.yz;
vec4 nativeValue52=((r2).yyzy)*(uintBitsToFloat(uvec4(0x00000000u,0x40000000u,0x40000000u,0x00000000u)));r2.yz=nativeValue52.yz;
vec4 nativeValue53=((r2).zzzz)+((r2).yyyy);r2.y=nativeValue53.y;
vec4 nativeValue54=sourceSat(((r2).yyyy)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu))));r2.y=nativeValue54.y;
vec4 nativeValue55=fma((r2).yyyy,uintBitsToFloat(uvec4(0x3fb33333u,0x3fb33333u,0x3fb33333u,0x3fb33333u)),uintBitsToFloat(uvec4(0x3f19999au,0x3f19999au,0x3f19999au,0x3f19999au)));r1.z=nativeValue55.z;
vec4 nativeValue56=uintBitsToFloat(floatBitsToUint((r0).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.w=nativeValue56.w;
vec4 nativeValue57=vec4(floatBitsToUint((r0).wwww));r2.y=nativeValue57.y;
vec4 nativeValue58=fma((r2).yyyy,uintBitsToFloat(uvec4(0x30000000u,0x30000000u,0x30000000u,0x30000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r4.x=nativeValue58.x;
vec4 nativeValue59=uintBitsToFloat(floatBitsToUint((r0).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.w=nativeValue59.w;
vec4 nativeValue60=vec4(floatBitsToUint((r0).wwww));r2.y=nativeValue60.y;
vec4 nativeValue61=fma((r2).yyyy,uintBitsToFloat(uvec4(0x30000000u,0x30000000u,0x30000000u,0x30000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r4.y=nativeValue61.y;
vec4 nativeValue62=uintBitsToFloat(floatBitsToUint((r0).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.w=nativeValue62.w;
vec4 nativeValue63=vec4(floatBitsToUint((r0).wwww));r0.w=nativeValue63.w;
vec4 nativeValue64=fma((r0).wwww,uintBitsToFloat(uvec4(0x30000000u,0x30000000u,0x30000000u,0x30000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r4.z=nativeValue64.z;
vec4 nativeValue65=vec4(dot(((r4).xyzx).xyz,((r4).xyzx).xyz));r0.w=nativeValue65.w;
vec4 nativeValue66=inversesqrt((r0).wwww);r0.w=nativeValue66.w;
vec4 nativeValue67=((r0).wwww)*((r4).xxyz);r2.yzw=nativeValue67.yzw;
vec4 nativeValue68=((r2).yyzw)*(uintBitsToFloat(uvec4(0x00000000u,0x3c23d70au,0x3c23d70au,0x3c23d70au)));r2.yzw=nativeValue68.yzw;
vec4 nativeValue69=vec4(dot(((r2).yzwy).xyz,((r2).yzwy).xyz));r0.w=nativeValue69.w;
vec4 nativeValue70=inversesqrt((r0).wwww);r0.w=nativeValue70.w;
vec4 nativeValue71=((r0).wwww)*((r2).yzwy);r4.xyz=nativeValue71.xyz;
vec4 nativeValue72=((r2).xxxx)*((r4).xyzx);r4.xyz=nativeValue72.xyz;
vec4 nativeValue73=((C_cb9[int(floatBitsToInt(r0).z)+0]).zxyz)*((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy);r5.xyz=nativeValue73.xyz;
vec4 nativeValue74=fma((C_cb9[int(floatBitsToInt(r0).z)+0]).yzxy,(C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz,-((r5).xyzx));r5.xyz=nativeValue74.xyz;
vec4 nativeValue75=vec4(dot(((C_cb9[int(floatBitsToInt(r0).z)+0]).xyzx).xyz,((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx).xyz));r0.w=nativeValue75.w;
vec4 nativeValue76=-((r0).wwww);r5.w=nativeValue76.w;
vec4 nativeValue77=(C_cb9[int(floatBitsToInt(r0).z)+0]).xyzx;r6.xyz=nativeValue77.xyz;
vec4 nativeValue78=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r6.w=nativeValue78.w;
vec4 nativeValue79=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r6).xyzw,(r5).xyzw);r5.xyzw=nativeValue79.xyzw;
vec4 nativeValue80=((r5).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz));r6.xyz=nativeValue80.xyz;
vec4 nativeValue81=fma(-((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy),(r5).zxyz,-((r6).xyzx));r6.xyz=nativeValue81.xyz;
vec4 nativeValue82=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r5).xyzx,(r6).xyzx);r5.xyz=nativeValue82.xyz;
vec4 nativeValue83=fma((r5).wwww,-((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx),(r5).xyzx);r5.xyz=nativeValue83.xyz;
vec4 nativeValue84=((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz));r6.xyz=nativeValue84.xyz;
vec4 nativeValue85=fma(-((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy),(C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz,-((r6).xyzx));r6.xyz=nativeValue85.xyz;
vec4 nativeValue86=vec4(dot((-((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx)).xyz,((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx).xyz));r0.w=nativeValue86.w;
vec4 nativeValue87=-((r0).wwww);r7.w=nativeValue87.w;
vec4 nativeValue88=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx,(r6).xyzx);r7.xyz=nativeValue88.xyz;
vec4 nativeValue89=(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x3f800000u)))*((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzw);r6.xyzw=nativeValue89.xyzw;
vec4 nativeValue90=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r6).xyzw,(r7).xyzw);r6.xyzw=nativeValue90.xyzw;
vec4 nativeValue91=((C_cb9[int(floatBitsToInt(r0).y)+0]).zxyz)*((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy);r7.xyz=nativeValue91.xyz;
vec4 nativeValue92=fma((C_cb9[int(floatBitsToInt(r0).y)+0]).yzxy,(C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz,-((r7).xyzx));r7.xyz=nativeValue92.xyz;
vec4 nativeValue93=vec4(dot(((C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx).xyz,((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx).xyz));r0.w=nativeValue93.w;
vec4 nativeValue94=-((r0).wwww);r7.w=nativeValue94.w;
vec4 nativeValue95=(C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx;r8.xyz=nativeValue95.xyz;
vec4 nativeValue96=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r8.w=nativeValue96.w;
vec4 nativeValue97=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r8).xyzw,(r7).xyzw);r7.xyzw=nativeValue97.xyzw;
vec4 nativeValue98=((r7).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz));r8.xyz=nativeValue98.xyz;
vec4 nativeValue99=fma(-((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy),(r7).zxyz,-((r8).xyzx));r8.xyz=nativeValue99.xyz;
vec4 nativeValue100=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r7).xyzx,(r8).xyzx);r7.xyz=nativeValue100.xyz;
vec4 nativeValue101=fma((r7).wwww,-((C_cb9[int(floatBitsToInt(r0).z)+32]).xxyz),(r7).xxyz);r0.yzw=nativeValue101.yzw;
vec4 nativeValue102=((r0).yyzw)+(-((r5).xxyz));r0.yzw=nativeValue102.yzw;
vec4 nativeValue103=((r2).wyzw)*(-((r6).yzxy));r5.xyz=nativeValue103.xyz;
vec4 nativeValue104=fma((r2).zwyz,-((r6).zxyz),-((r5).xyzx));r5.xyz=nativeValue104.xyz;
vec4 nativeValue105=vec4(dot(((r2).yzwy).xyz,(-((r6).xyzx)).xyz));r2.x=nativeValue105.x;
vec4 nativeValue106=-((r2).xxxx);r5.w=nativeValue106.w;
vec4 nativeValue107=((r2).yzwy)*((r6).wwww);r2.xyz=nativeValue107.xyz;
vec4 nativeValue108=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.w=nativeValue108.w;
vec4 nativeValue109=((r2).xyzw)+((r5).xyzw);r2.xyzw=nativeValue109.xyzw;
vec4 nativeValue110=((r2).yzxy)*((r6).zxyz);r5.xyz=nativeValue110.xyz;
vec4 nativeValue111=fma((r6).yzxy,(r2).zxyz,-((r5).xyzx));r5.xyz=nativeValue111.xyz;
vec4 nativeValue112=fma((r6).wwww,(r2).xyzx,(r5).xyzx);r2.xyz=nativeValue112.xyz;
vec4 nativeValue113=fma((r2).wwww,(r6).xyzx,(r2).xyzx);r2.xyz=nativeValue113.xyz;
vec4 nativeValue114=((r0).yzwy)+((r2).xyzx);r2.xyz=nativeValue114.xyz;
vec4 nativeValue115=((r4).zzxy)*(-((r6).yyzx));r0.yzw=nativeValue115.yzw;
vec4 nativeValue116=fma((r4).yzxy,-((r6).zxyz),-((r0).yzwy));r5.xyz=nativeValue116.xyz;
vec4 nativeValue117=vec4(dot(((r4).xyzx).xyz,(-((r6).xyzx)).xyz));r0.y=nativeValue117.y;
vec4 nativeValue118=-((r0).yyyy);r5.w=nativeValue118.w;
vec4 nativeValue119=((r4).xyzx)*((r6).wwww);r4.xyz=nativeValue119.xyz;
vec4 nativeValue120=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r4.w=nativeValue120.w;
vec4 nativeValue121=((r4).xyzw)+((r5).xyzw);r4.xyzw=nativeValue121.xyzw;
vec4 nativeValue122=((r4).yyzx)*((r6).zzxy);r0.yzw=nativeValue122.yzw;
vec4 nativeValue123=fma((r6).yyzx,(r4).zzxy,-((r0).yyzw));r0.yzw=nativeValue123.yzw;
vec4 nativeValue124=fma((r6).wwww,(r4).xxyz,(r0).yyzw);r0.yzw=nativeValue124.yzw;
vec4 nativeValue125=fma((r4).wwww,(r6).xyzx,(r0).yzwy);r4.xyz=nativeValue125.xyz;
vec4 nativeValue126=uintBitsToFloat((floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx))<<(floatBitsToUint(uintBitsToFloat(uvec4(0x00000002u,0x00000002u,0x00000002u,0x00000002u)))&uvec4(31u)));r0.y=nativeValue126.y;
vec4 nativeValue127=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint((r0).xxxx)));r0.x=nativeValue127.x;
vec4 nativeValue128=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r4.w=nativeValue128.w;
uint nativeUavAddress129=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress129<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress129]=(r4).xyzw;
vec4 nativeValue130=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000001u,0x00000002u,0x00000003u)))));r0.yzw=nativeValue130.yzw;
vec4 nativeValue131=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.w=nativeValue131.w;
uint nativeUavAddress132=(floatBitsToUint((r0).yyyy)).x;
if(nativeUavAddress132<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress132]=(r2).xyzw;
vec4 nativeValue133=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.x=nativeValue133.x;
uint nativeUavAddress134=(floatBitsToUint((r0).zzzz)).x;
if(nativeUavAddress134<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress134]=(r1).xyzw;
vec4 nativeValue135=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r3.w=nativeValue135.w;
uint nativeUavAddress136=(floatBitsToUint((r0).wwww)).x;
if(nativeUavAddress136<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress136]=(r3).xwww;
}
return;
}

void main(){d2SourceCompute();}
