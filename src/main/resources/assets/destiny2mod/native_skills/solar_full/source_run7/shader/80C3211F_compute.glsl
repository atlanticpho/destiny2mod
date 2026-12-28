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
vec4 nativeValue4=(uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)))+((C_cb10[3]).xxxx);r0.y=nativeValue4.y;
vec4 nativeValue5=intBitsToFloat(sourceFtoi((r0).yyyy));r0.y=nativeValue5.y;
vec4 nativeValue6=intBitsToFloat(sourceFtoi((C_cb0[23]).xxxx));r0.z=nativeValue6.z;
vec4 nativeValue7=uintBitsToFloat((floatBitsToUint((r0).zzzz))+(floatBitsToUint((r0).yyyy)));r0.y=nativeValue7.y;
vec4 nativeValue8=(uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)))+((C_cb10[2]).xxxx);r0.z=nativeValue8.z;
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
vec4 nativeValue30=((r2).yyyy)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r3.y=nativeValue30.y;
vec4 nativeValue31=uintBitsToFloat(floatBitsToUint((r0).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.w=nativeValue31.w;
vec4 nativeValue32=vec4(floatBitsToUint((r0).wwww));r2.y=nativeValue32.y;
vec4 nativeValue33=uintBitsToFloat(floatBitsToUint((r0).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.w=nativeValue33.w;
vec4 nativeValue34=vec4(floatBitsToUint((r0).wwww));r2.z=nativeValue34.z;
vec4 nativeValue35=((r2).yyyz)*(uintBitsToFloat(uvec4(0x2d4ccccdu,0x00000000u,0x2f800000u,0x2f800000u)));r3.xzw=nativeValue35.xzw;
vec4 nativeValue36=fma((r2).xxxx,uintBitsToFloat(uvec4(0xac3b05fbu,0x2f38d888u,0x31685c50u,0x344af560u)),uintBitsToFloat(uvec4(0x3f24638du,0xbea89f41u,0xc203c918u,0xc5115240u)));r4.xyzw=nativeValue36.xyzw;
vec4 nativeValue37=fma((r2).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x2edecf85u,0x31d0b750u,0x350aee00u)),uintBitsToFloat(uvec4(0x00000000u,0xbd8698bbu,0xc0d901c1u,0xc4312778u)));r5.xyzw=nativeValue37.xyzw;
vec4 nativeValue38=((r2).xxxx)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r2.z=nativeValue38.z;
vec4 nativeValue39=fma((r2).xxxx,uintBitsToFloat(uvec4(0x3184a74au,0x3184a74au,0x3184a74au,0x3184a74au)),uintBitsToFloat(uvec4(0xc1794e94u,0xc1794e94u,0xc1794e94u,0xc1794e94u)));r2.w=nativeValue39.w;
vec4 nativeValue40=((r2).zzzz)*((r2).zzzz);r6.x=nativeValue40.x;
vec4 nativeValue41=fma((r4).xyzw,(r6).xxxx,(r5).xyzw);r4.xyzw=nativeValue41.xyzw;
vec4 nativeValue42=uintBitsToFloat(uvec4(greaterThanEqual((r2).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x4ed55561u,0x4f400000u,0x4f749f51u))))*0xffffffffu);r5.xyzw=nativeValue42.xyzw;
vec4 nativeValue43=uintBitsToFloat((floatBitsToUint((r5).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r5.xyzw=nativeValue43.xyzw;
vec4 nativeValue44=uintBitsToFloat(uvec4(greaterThanEqual((r2).xxxx,uintBitsToFloat(uvec4(0x4f7e93e2u,0x4f7e93e2u,0x4f7e93e2u,0x4f7e93e2u))))*0xffffffffu);r2.x=nativeValue44.x;
vec4 nativeValue45=((r5).yzwy)+((r5).xyzx);r5.xyz=nativeValue45.xyz;
vec4 nativeValue46=((r5).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r5.xyz=nativeValue46.xyz;
vec4 nativeValue47=((r5).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r5.xyz=nativeValue47.xyz;
vec4 nativeValue48=fract((r5).xyzx);r5.xyz=nativeValue48.xyz;
vec4 nativeValue49=((r4).xyzx)*((r5).xyzx);r4.xyz=nativeValue49.xyz;
vec4 nativeValue50=mix(uintBitsToFloat(uvec4(0x350637bdu,0x350637bdu,0x350637bdu,0x350637bdu)),uintBitsToFloat(uvec4(0x3f000008u,0x3f000008u,0x3f000008u,0x3f000008u)),notEqual(floatBitsToUint((r2).xxxx),uvec4(0u)));r5.x=nativeValue50.x;
vec4 nativeValue51=uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u));r5.y=nativeValue51.y;
vec4 nativeValue52=((r4).xyxx)*((r5).yyyy);r4.xy=nativeValue52.xy;
vec4 nativeValue53=vec4(dot(((r5).xxxx).xy,((r2).wwww).xy));r2.w=nativeValue53.w;
vec4 nativeValue54=((r4).yyyy)+((r4).xxxx);r4.x=nativeValue54.x;
vec4 nativeValue55=fma((r5).yyyy,(r4).zzzz,(r4).xxxx);r4.x=nativeValue55.x;
vec4 nativeValue56=fma((r4).wwww,(r5).wwww,(r4).xxxx);r4.x=nativeValue56.x;
vec4 nativeValue57=((r2).wwww)+(uintBitsToFloat(uvec4(0x360637bdu,0x360637bdu,0x360637bdu,0x360637bdu)));r2.w=nativeValue57.w;
vec4 nativeValue58=sourceSat(mix((r4).xxxx,(r2).wwww,notEqual(floatBitsToUint((r2).xxxx),uvec4(0u))));r2.x=nativeValue58.x;
vec4 nativeValue59=fma((r2).xxxx,uintBitsToFloat(uvec4(0x40400000u,0x40400000u,0x40400000u,0x40400000u)),uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)));r2.x=nativeValue59.x;
vec4 nativeValue60=fma((r2).yyyy,uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)),uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r1.w=nativeValue60.w;
vec4 nativeValue61=uintBitsToFloat(floatBitsToUint((r0).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.w=nativeValue61.w;
vec4 nativeValue62=vec4(floatBitsToUint((r0).wwww));r0.w=nativeValue62.w;
vec4 nativeValue63=((r0).wwww)*(uintBitsToFloat(uvec4(0x30c90fdbu,0x30c90fdbu,0x30c90fdbu,0x30c90fdbu)));r0.w=nativeValue63.w;
vec4 nativeAngle64=(r0).wwww;
vec4 nativeValue64=sin(nativeAngle64);r4.x=nativeValue64.x;
vec4 nativeValue65=cos(nativeAngle64);r5.x=nativeValue65.x;
vec4 nativeValue66=((r3).xxxx)*((r4).xxxx);r4.y=nativeValue66.y;
vec4 nativeValue67=((r3).xxxx)*((r5).xxxx);r4.z=nativeValue67.z;
vec4 nativeValue68=((r2).xxxx)*(uintBitsToFloat(uvec4(0x3f800000u,0x00000000u,0x00000000u,0x00000000u)));r2.xyw=nativeValue68.xyw;
vec4 nativeValue69=((C_cb9[int(floatBitsToInt(r0).z)+0]).zxyz)*((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy);r5.xyz=nativeValue69.xyz;
vec4 nativeValue70=fma((C_cb9[int(floatBitsToInt(r0).z)+0]).yzxy,(C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz,-((r5).xyzx));r5.xyz=nativeValue70.xyz;
vec4 nativeValue71=vec4(dot(((C_cb9[int(floatBitsToInt(r0).z)+0]).xyzx).xyz,((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx).xyz));r0.w=nativeValue71.w;
vec4 nativeValue72=-((r0).wwww);r5.w=nativeValue72.w;
vec4 nativeValue73=(C_cb9[int(floatBitsToInt(r0).z)+0]).xyzx;r6.xyz=nativeValue73.xyz;
vec4 nativeValue74=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r6.w=nativeValue74.w;
vec4 nativeValue75=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r6).xyzw,(r5).xyzw);r5.xyzw=nativeValue75.xyzw;
vec4 nativeValue76=((r5).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz));r6.xyz=nativeValue76.xyz;
vec4 nativeValue77=fma(-((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy),(r5).zxyz,-((r6).xyzx));r6.xyz=nativeValue77.xyz;
vec4 nativeValue78=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r5).xyzx,(r6).xyzx);r5.xyz=nativeValue78.xyz;
vec4 nativeValue79=fma((r5).wwww,-((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx),(r5).xyzx);r5.xyz=nativeValue79.xyz;
vec4 nativeValue80=((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz));r6.xyz=nativeValue80.xyz;
vec4 nativeValue81=fma(-((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy),(C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz,-((r6).xyzx));r6.xyz=nativeValue81.xyz;
vec4 nativeValue82=vec4(dot((-((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx)).xyz,((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx).xyz));r0.w=nativeValue82.w;
vec4 nativeValue83=-((r0).wwww);r7.w=nativeValue83.w;
vec4 nativeValue84=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx,(r6).xyzx);r7.xyz=nativeValue84.xyz;
vec4 nativeValue85=(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x3f800000u)))*((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzw);r6.xyzw=nativeValue85.xyzw;
vec4 nativeValue86=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r6).xyzw,(r7).xyzw);r6.xyzw=nativeValue86.xyzw;
vec4 nativeValue87=((C_cb9[int(floatBitsToInt(r0).y)+0]).zxyz)*((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy);r7.xyz=nativeValue87.xyz;
vec4 nativeValue88=fma((C_cb9[int(floatBitsToInt(r0).y)+0]).yzxy,(C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz,-((r7).xyzx));r7.xyz=nativeValue88.xyz;
vec4 nativeValue89=vec4(dot(((C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx).xyz,((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx).xyz));r0.w=nativeValue89.w;
vec4 nativeValue90=-((r0).wwww);r7.w=nativeValue90.w;
vec4 nativeValue91=(C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx;r8.xyz=nativeValue91.xyz;
vec4 nativeValue92=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r8.w=nativeValue92.w;
vec4 nativeValue93=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r8).xyzw,(r7).xyzw);r7.xyzw=nativeValue93.xyzw;
vec4 nativeValue94=((r7).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz));r8.xyz=nativeValue94.xyz;
vec4 nativeValue95=fma(-((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy),(r7).zxyz,-((r8).xyzx));r8.xyz=nativeValue95.xyz;
vec4 nativeValue96=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r7).xyzx,(r8).xyzx);r7.xyz=nativeValue96.xyz;
vec4 nativeValue97=fma((r7).wwww,-((C_cb9[int(floatBitsToInt(r0).z)+32]).xxyz),(r7).xxyz);r0.yzw=nativeValue97.yzw;
vec4 nativeValue98=((r0).yyzw)+(-((r5).xxyz));r0.yzw=nativeValue98.yzw;
vec4 nativeValue99=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r4.xw=nativeValue99.xw;
vec4 nativeValue100=((r4).zwyz)*(-((r6).yzxy));r5.xyz=nativeValue100.xyz;
vec4 nativeValue101=fma((r4).yzwy,-((r6).zxyz),-((r5).xyzx));r5.xyz=nativeValue101.xyz;
vec4 nativeValue102=vec4(dot(((r4).yzyy).xy,(-((r6).yzyy)).xy));r7.x=nativeValue102.x;
vec4 nativeValue103=-((r7).xxxx);r5.w=nativeValue103.w;
vec4 nativeValue104=fma((r6).wwww,(r4).xyzw,(r5).xyzw);r4.xyzw=nativeValue104.xyzw;
vec4 nativeValue105=((r4).yzxy)*((r6).zxyz);r5.xyz=nativeValue105.xyz;
vec4 nativeValue106=fma((r6).yzxy,(r4).zxyz,-((r5).xyzx));r5.xyz=nativeValue106.xyz;
vec4 nativeValue107=fma((r6).wwww,(r4).xyzx,(r5).xyzx);r4.xyz=nativeValue107.xyz;
vec4 nativeValue108=fma((r4).wwww,(r6).xyzx,(r4).xyzx);r4.xyz=nativeValue108.xyz;
vec4 nativeValue109=((r0).yzwy)+((r4).xyzx);r4.xyz=nativeValue109.xyz;
vec4 nativeValue110=((r2).wwxx)*(-((r6).zxyx));r5.xyzw=nativeValue110.xyzw;
vec4 nativeValue111=fma(-((r2).wxww),-((r6).yzxy),(r5).xyzx);r7.xyz=nativeValue111.xyz;
vec4 nativeValue112=-((r5).wwww);r7.w=nativeValue112.w;
vec4 nativeValue113=((r2).xywx)*((r6).wwww);r5.xyz=nativeValue113.xyz;
vec4 nativeValue114=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r5.w=nativeValue114.w;
vec4 nativeValue115=((r5).xyzw)+((r7).xyzw);r5.xyzw=nativeValue115.xyzw;
vec4 nativeValue116=((r5).yyzx)*((r6).zzxy);r0.yzw=nativeValue116.yzw;
vec4 nativeValue117=fma((r6).yyzx,(r5).zzxy,-((r0).yyzw));r0.yzw=nativeValue117.yzw;
vec4 nativeValue118=fma((r6).wwww,(r5).xxyz,(r0).yyzw);r0.yzw=nativeValue118.yzw;
vec4 nativeValue119=fma((r5).wwww,(r6).xyzx,(r0).yzwy);r5.xyz=nativeValue119.xyz;
vec4 nativeValue120=uintBitsToFloat((floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx))<<(floatBitsToUint(uintBitsToFloat(uvec4(0x00000002u,0x00000002u,0x00000002u,0x00000002u)))&uvec4(31u)));r0.y=nativeValue120.y;
vec4 nativeValue121=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint((r0).xxxx)));r0.x=nativeValue121.x;
vec4 nativeValue122=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r5.w=nativeValue122.w;
uint nativeUavAddress123=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress123<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress123]=(r5).xyzw;
vec4 nativeValue124=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000001u,0x00000002u,0x00000003u)))));r0.yzw=nativeValue124.yzw;
vec4 nativeValue125=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r4.w=nativeValue125.w;
uint nativeUavAddress126=(floatBitsToUint((r0).yyyy)).x;
if(nativeUavAddress126<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress126]=(r4).xyzw;
vec4 nativeValue127=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.xz=nativeValue127.xz;
uint nativeUavAddress128=(floatBitsToUint((r0).zzzz)).x;
if(nativeUavAddress128<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress128]=(r1).xyzw;
vec4 nativeValue129=(r2).zzzz;r3.x=nativeValue129.x;
uint nativeUavAddress130=(floatBitsToUint((r0).wwww)).x;
if(nativeUavAddress130<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress130]=(r3).xyzw;
}
return;
}

void main(){d2SourceCompute();}
