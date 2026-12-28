#version 430
layout(local_size_x=64,local_size_y=1,local_size_z=1)in;
uniform vec4 C_cb0[92];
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
vec4 r0,r1,r2,r3,r4,r5,r6,r7,r8;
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
vec4 nativeValue15=((r1).zzzz)+((C_cb0[21]).xxxx);r0.w=nativeValue15.w;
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
vec4 nativeValue28=((r2).xxxx)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r2.x=nativeValue28.x;
vec4 nativeValue29=uintBitsToFloat(floatBitsToUint((r0).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.w=nativeValue29.w;
vec4 nativeValue30=vec4(floatBitsToUint((r0).wwww));r3.x=nativeValue30.x;
vec4 nativeValue31=((r3).xxxx)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r2.y=nativeValue31.y;
vec4 nativeValue32=uintBitsToFloat(floatBitsToUint((r0).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.w=nativeValue32.w;
vec4 nativeValue33=vec4(floatBitsToUint((r0).wwww));r3.x=nativeValue33.x;
vec4 nativeValue34=((r3).xxxx)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r2.z=nativeValue34.z;
vec4 nativeValue35=fma((r3).xxxx,uintBitsToFloat(uvec4(0xb1c00000u,0xb1c00000u,0xb1c00000u,0xb1c00000u)),uintBitsToFloat(uvec4(0x41f00000u,0x41f00000u,0x41f00000u,0x41f00000u)));r1.w=nativeValue35.w;
vec4 nativeValue36=uintBitsToFloat(floatBitsToUint((r0).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.w=nativeValue36.w;
vec4 nativeValue37=vec4(floatBitsToUint((r0).wwww));r3.x=nativeValue37.x;
vec4 nativeValue38=fma((r3).xxxx,uintBitsToFloat(uvec4(0x30000000u,0x30000000u,0x30000000u,0x30000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r3.x=nativeValue38.x;
vec4 nativeValue39=uintBitsToFloat(floatBitsToUint((r0).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.w=nativeValue39.w;
vec4 nativeValue40=vec4(floatBitsToUint((r0).wwww));r3.w=nativeValue40.w;
vec4 nativeValue41=fma((r3).wwww,uintBitsToFloat(uvec4(0x30000000u,0x30000000u,0x30000000u,0x30000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r3.y=nativeValue41.y;
vec4 nativeValue42=uintBitsToFloat(floatBitsToUint((r0).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.w=nativeValue42.w;
vec4 nativeValue43=vec4(floatBitsToUint((r0).wwww));r0.w=nativeValue43.w;
vec4 nativeValue44=fma((r0).wwww,uintBitsToFloat(uvec4(0x30000000u,0x30000000u,0x30000000u,0x30000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r3.z=nativeValue44.z;
vec4 nativeValue45=vec4(dot(((r3).xyzx).xyz,((r3).xyzx).xyz));r0.w=nativeValue45.w;
vec4 nativeValue46=inversesqrt((r0).wwww);r0.w=nativeValue46.w;
vec4 nativeValue47=((r0).wwww)*((r3).xyzx);r3.xyz=nativeValue47.xyz;
vec4 nativeValue48=sourceMax(uintBitsToFloat(uvec4(0x3a83126fu,0x3a83126fu,0x3a83126fu,0x3a83126fu)),(C_cb0[8]).yyyy);r0.w=nativeValue48.w;
vec4 nativeValue49=((r0).wwww)*((r3).xyzx);r3.xyz=nativeValue49.xyz;
vec4 nativeValue50=vec4(dot(((r3).xyzx).xyz,((r3).xyzx).xyz));r0.w=nativeValue50.w;
vec4 nativeValue51=inversesqrt((r0).wwww);r0.w=nativeValue51.w;
vec4 nativeValue52=((r0).wwww)*((r3).xyzx);r4.xyz=nativeValue52.xyz;
vec4 nativeValue53=((r4).xyzx)*(uintBitsToFloat(uvec4(0x3d4ccccdu,0x3d4ccccdu,0x3d4ccccdu,0x00000000u)));r4.xyz=nativeValue53.xyz;
vec4 nativeValue54=((C_cb9[int(floatBitsToInt(r0).z)+0]).zxyz)*((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy);r5.xyz=nativeValue54.xyz;
vec4 nativeValue55=fma((C_cb9[int(floatBitsToInt(r0).z)+0]).yzxy,(C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz,-((r5).xyzx));r5.xyz=nativeValue55.xyz;
vec4 nativeValue56=vec4(dot(((C_cb9[int(floatBitsToInt(r0).z)+0]).xyzx).xyz,((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx).xyz));r0.w=nativeValue56.w;
vec4 nativeValue57=-((r0).wwww);r5.w=nativeValue57.w;
vec4 nativeValue58=(C_cb9[int(floatBitsToInt(r0).z)+0]).xyzx;r6.xyz=nativeValue58.xyz;
vec4 nativeValue59=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r6.w=nativeValue59.w;
vec4 nativeValue60=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r6).xyzw,(r5).xyzw);r5.xyzw=nativeValue60.xyzw;
vec4 nativeValue61=((r5).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz));r6.xyz=nativeValue61.xyz;
vec4 nativeValue62=fma(-((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy),(r5).zxyz,-((r6).xyzx));r6.xyz=nativeValue62.xyz;
vec4 nativeValue63=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r5).xyzx,(r6).xyzx);r5.xyz=nativeValue63.xyz;
vec4 nativeValue64=fma((r5).wwww,-((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx),(r5).xyzx);r5.xyz=nativeValue64.xyz;
vec4 nativeValue65=((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz));r6.xyz=nativeValue65.xyz;
vec4 nativeValue66=fma(-((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy),(C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz,-((r6).xyzx));r6.xyz=nativeValue66.xyz;
vec4 nativeValue67=vec4(dot((-((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx)).xyz,((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx).xyz));r0.w=nativeValue67.w;
vec4 nativeValue68=-((r0).wwww);r7.w=nativeValue68.w;
vec4 nativeValue69=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx,(r6).xyzx);r7.xyz=nativeValue69.xyz;
vec4 nativeValue70=(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x3f800000u)))*((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzw);r6.xyzw=nativeValue70.xyzw;
vec4 nativeValue71=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r6).xyzw,(r7).xyzw);r6.xyzw=nativeValue71.xyzw;
vec4 nativeValue72=((C_cb9[int(floatBitsToInt(r0).y)+0]).zxyz)*((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy);r7.xyz=nativeValue72.xyz;
vec4 nativeValue73=fma((C_cb9[int(floatBitsToInt(r0).y)+0]).yzxy,(C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz,-((r7).xyzx));r7.xyz=nativeValue73.xyz;
vec4 nativeValue74=vec4(dot(((C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx).xyz,((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx).xyz));r0.w=nativeValue74.w;
vec4 nativeValue75=-((r0).wwww);r7.w=nativeValue75.w;
vec4 nativeValue76=(C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx;r8.xyz=nativeValue76.xyz;
vec4 nativeValue77=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r8.w=nativeValue77.w;
vec4 nativeValue78=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r8).xyzw,(r7).xyzw);r7.xyzw=nativeValue78.xyzw;
vec4 nativeValue79=((r7).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz));r8.xyz=nativeValue79.xyz;
vec4 nativeValue80=fma(-((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy),(r7).zxyz,-((r8).xyzx));r8.xyz=nativeValue80.xyz;
vec4 nativeValue81=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r7).xyzx,(r8).xyzx);r7.xyz=nativeValue81.xyz;
vec4 nativeValue82=fma((r7).wwww,-((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx),(r7).xyzx);r7.xyz=nativeValue82.xyz;
vec4 nativeValue83=(-((r5).xyzx))+((r7).xyzx);r5.xyz=nativeValue83.xyz;
vec4 nativeValue84=((r3).zxyz)*(-((r6).yzxy));r7.xyz=nativeValue84.xyz;
vec4 nativeValue85=fma((r3).yzxy,-((r6).zxyz),-((r7).xyzx));r7.xyz=nativeValue85.xyz;
vec4 nativeValue86=vec4(dot(((r3).xyzx).xyz,(-((r6).xyzx)).xyz));r0.y=nativeValue86.y;
vec4 nativeValue87=-((r0).yyyy);r7.w=nativeValue87.w;
vec4 nativeValue88=((r3).xyzx)*((r6).wwww);r3.xyz=nativeValue88.xyz;
vec4 nativeValue89=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r3.w=nativeValue89.w;
vec4 nativeValue90=((r3).xyzw)+((r7).xyzw);r3.xyzw=nativeValue90.xyzw;
vec4 nativeValue91=((r3).yzxy)*((r6).zxyz);r7.xyz=nativeValue91.xyz;
vec4 nativeValue92=fma((r6).yzxy,(r3).zxyz,-((r7).xyzx));r7.xyz=nativeValue92.xyz;
vec4 nativeValue93=fma((r6).wwww,(r3).xyzx,(r7).xyzx);r3.xyz=nativeValue93.xyz;
vec4 nativeValue94=fma((r3).wwww,(r6).xyzx,(r3).xyzx);r3.xyz=nativeValue94.xyz;
vec4 nativeValue95=((r5).xyzx)+((r3).xyzx);r3.xyz=nativeValue95.xyz;
vec4 nativeValue96=((r4).zxyz)*(-((r6).yzxy));r5.xyz=nativeValue96.xyz;
vec4 nativeValue97=fma((r4).yzxy,-((r6).zxyz),-((r5).xyzx));r5.xyz=nativeValue97.xyz;
vec4 nativeValue98=vec4(dot(((r4).xyzx).xyz,(-((r6).xyzx)).xyz));r0.y=nativeValue98.y;
vec4 nativeValue99=-((r0).yyyy);r5.w=nativeValue99.w;
vec4 nativeValue100=((r4).xyzx)*((r6).wwww);r4.xyz=nativeValue100.xyz;
vec4 nativeValue101=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r4.w=nativeValue101.w;
vec4 nativeValue102=((r4).xyzw)+((r5).xyzw);r4.xyzw=nativeValue102.xyzw;
vec4 nativeValue103=((r4).yzxy)*((r6).zxyz);r5.xyz=nativeValue103.xyz;
vec4 nativeValue104=fma((r6).yzxy,(r4).zxyz,-((r5).xyzx));r5.xyz=nativeValue104.xyz;
vec4 nativeValue105=fma((r6).wwww,(r4).xyzx,(r5).xyzx);r4.xyz=nativeValue105.xyz;
vec4 nativeValue106=fma((r4).wwww,(r6).xyzx,(r4).xyzx);r4.xyz=nativeValue106.xyz;
vec4 nativeValue107=((r3).zxyz)*(-((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy));r5.xyz=nativeValue107.xyz;
vec4 nativeValue108=fma((r3).yzxy,-((C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz),-((r5).xyzx));r5.xyz=nativeValue108.xyz;
vec4 nativeValue109=vec4(dot(((r3).xyzx).xyz,(-((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx)).xyz));r0.y=nativeValue109.y;
vec4 nativeValue110=-((r0).yyyy);r5.w=nativeValue110.w;
vec4 nativeValue111=((r3).xyzx)*((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww);r6.xyz=nativeValue111.xyz;
vec4 nativeValue112=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r6.w=nativeValue112.w;
vec4 nativeValue113=((r5).xyzw)+((r6).xyzw);r5.xyzw=nativeValue113.xyzw;
vec4 nativeValue114=((r5).yzxy)*((C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz);r6.xyz=nativeValue114.xyz;
vec4 nativeValue115=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy,(r5).zxyz,-((r6).xyzx));r6.xyz=nativeValue115.xyz;
vec4 nativeValue116=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r5).xyzx,(r6).xyzx);r5.xyz=nativeValue116.xyz;
vec4 nativeValue117=fma((r5).wwww,(C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx,(r5).xyzx);r5.xyz=nativeValue117.xyz;
vec4 nativeValue118=((r5).xxyz)+((C_cb9[int(floatBitsToInt(r0).z)+0]).xxyz);r0.yzw=nativeValue118.yzw;
vec4 nativeValue119=((r0).yyzw)+(-((C_cb12[7]).xxyz));r0.yzw=nativeValue119.yzw;
vec4 nativeValue120=vec4(dot(((r0).yzwy).xyz,((r0).yzwy).xyz));r0.y=nativeValue120.y;
vec4 nativeValue121=sqrt((r0).yyyy);r4.w=nativeValue121.w;
vec4 nativeValue122=uintBitsToFloat((floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx))<<(floatBitsToUint(uintBitsToFloat(uvec4(0x00000002u,0x00000002u,0x00000002u,0x00000002u)))&uvec4(31u)));r0.y=nativeValue122.y;
vec4 nativeValue123=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint((r0).xxxx)));r0.x=nativeValue123.x;
uint nativeUavAddress124=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress124<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress124]=(r4).xyzw;
vec4 nativeValue125=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000001u,0x00000002u,0x00000003u)))));r0.yzw=nativeValue125.yzw;
vec4 nativeValue126=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r3.w=nativeValue126.w;
uint nativeUavAddress127=(floatBitsToUint((r0).yyyy)).x;
if(nativeUavAddress127<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress127]=(r3).xyzw;
vec4 nativeValue128=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.xy=nativeValue128.xy;
uint nativeUavAddress129=(floatBitsToUint((r0).zzzz)).x;
if(nativeUavAddress129<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress129]=(r1).xyzw;
vec4 nativeValue130=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.w=nativeValue130.w;
uint nativeUavAddress131=(floatBitsToUint((r0).wwww)).x;
if(nativeUavAddress131<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress131]=(r2).xyzw;
}
return;
}

void main(){d2SourceCompute();}
