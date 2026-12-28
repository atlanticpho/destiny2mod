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
vec4 r0,r1,r2,r3,r4,r5,r6,r7,r8,r9;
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
vec4 nativeValue28=uintBitsToFloat(floatBitsToUint((r0).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.w=nativeValue28.w;
vec4 nativeValue29=vec4(floatBitsToUint((r0).wwww));r2.y=nativeValue29.y;
vec4 nativeValue30=((r2).yyyy)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r3.z=nativeValue30.z;
vec4 nativeValue31=uintBitsToFloat(floatBitsToUint((r0).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.w=nativeValue31.w;
vec4 nativeValue32=vec4(floatBitsToUint((r0).wwww));r2.y=nativeValue32.y;
vec4 nativeValue33=uintBitsToFloat(floatBitsToUint((r0).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.w=nativeValue33.w;
vec4 nativeValue34=vec4(floatBitsToUint((r0).wwww));r2.z=nativeValue34.z;
vec4 nativeValue35=((r2).zzzz)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r4.x=nativeValue35.x;
vec4 nativeValue36=fma((r2).zzzz,uintBitsToFloat(uvec4(0x302aaaacu,0x2e7c9de0u,0x308db6dfu,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0x3eb9da9du,0xc05b6dbdu,0x00000000u)));r5.xyz=nativeValue36.xyz;
vec4 nativeValue37=uintBitsToFloat(uvec4(greaterThanEqual((r2).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x4e19999au,0x4f681b54u,0x4f800000u))))*0xffffffffu);r6.xyzw=nativeValue37.xyzw;
vec4 nativeValue38=uintBitsToFloat((floatBitsToUint((r6).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r6.xyzw=nativeValue38.xyzw;
vec4 nativeValue39=((r6).yzwy)+((r6).xyzx);r6.xyz=nativeValue39.xyz;
vec4 nativeValue40=((r6).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r6.xyz=nativeValue40.xyz;
vec4 nativeValue41=((r6).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r6.xyz=nativeValue41.xyz;
vec4 nativeValue42=fract((r6).xyzx);r6.xyz=nativeValue42.xyz;
vec4 nativeValue43=((r5).xyzx)*((r6).xyzx);r5.xyz=nativeValue43.xyz;
vec4 nativeValue44=((r5).xxxy)+((r5).xxxy);r2.zw=nativeValue44.zw;
vec4 nativeValue45=((r2).wwww)+((r2).zzzz);r2.z=nativeValue45.z;
vec4 nativeValue46=sourceSat(fma((r5).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r2).zzzz));r2.z=nativeValue46.z;
vec4 nativeValue47=fma((r2).zzzz,uintBitsToFloat(uvec4(0x409ccccdu,0x409ccccdu,0x409ccccdu,0x409ccccdu)),uintBitsToFloat(uvec4(0x3dcccccdu,0x3dcccccdu,0x3dcccccdu,0x3dcccccdu)));r2.z=nativeValue47.z;
vec4 nativeValue48=fma((r2).yyyy,uintBitsToFloat(uvec4(0x2febebeau,0x2f10cee6u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0x3ede6235u,0x00000000u,0x00000000u)));r5.xy=nativeValue48.xy;
vec4 nativeValue49=uintBitsToFloat(uvec4(greaterThanEqual((r2).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x4eae147bu,0x4f800000u,0x00000000u))))*0xffffffffu);r6.xyz=nativeValue49.xyz;
vec4 nativeValue50=uintBitsToFloat((floatBitsToUint((r6).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r6.xyz=nativeValue50.xyz;
vec4 nativeValue51=((r6).yyyz)+((r6).xxxy);r5.zw=nativeValue51.zw;
vec4 nativeValue52=((r5).zzzw)+(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x358637bdu,0x358637bdu)));r5.zw=nativeValue52.zw;
vec4 nativeValue53=((r5).zzzw)*(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f000000u,0x3f000000u)));r5.zw=nativeValue53.zw;
vec4 nativeValue54=fract((r5).zzzw);r5.zw=nativeValue54.zw;
vec4 nativeValue55=((r5).xyxx)*((r5).zwzz);r5.xy=nativeValue55.xy;
vec4 nativeValue56=((r5).xyxx)*(uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x00000000u,0x00000000u)));r5.xy=nativeValue56.xy;
vec4 nativeValue57=((r5).yyyy)+((r5).xxxx);r2.w=nativeValue57.w;
vec4 nativeValue58=((r2).wwww)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu)));r2.w=nativeValue58.w;
vec4 nativeValue59=sourceMin((r2).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r2.w=nativeValue59.w;
vec4 nativeValue60=fma((r2).wwww,uintBitsToFloat(uvec4(0xc2700000u,0xc2700000u,0xc2700000u,0xc2700000u)),uintBitsToFloat(uvec4(0x42700000u,0x42700000u,0x42700000u,0x42700000u)));r2.w=nativeValue60.w;
vec4 nativeValue61=((r2).wwww)*(uintBitsToFloat(uvec4(0x3c8ef998u,0x3c8ef998u,0x3c8ef998u,0x3c8ef998u)));r2.w=nativeValue61.w;
vec4 nativeValue62=((r2).xxxy)*(uintBitsToFloat(uvec4(0x00000000u,0x2f800000u,0x00000000u,0x2f800000u)));r3.yw=nativeValue62.yw;
vec4 nativeValue63=fma((r2).xxxx,uintBitsToFloat(uvec4(0x2e99999au,0x2e99999au,0x2e99999au,0x2e99999au)),uintBitsToFloat(uvec4(0x3e4ccccdu,0x3e4ccccdu,0x3e4ccccdu,0x3e4ccccdu)));r2.x=nativeValue63.x;
vec4 nativeValue64=fma((r2).yyyy,uintBitsToFloat(uvec4(0x309b3333u,0x2f127d24u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0x3edb05b8u,0x00000000u,0x00000000u)));r5.xy=nativeValue64.xy;
vec4 nativeValue65=uintBitsToFloat(uvec4(greaterThanEqual((r2).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x4dcccccdu,0x4f800000u,0x00000000u))))*0xffffffffu);r6.xyz=nativeValue65.xyz;
vec4 nativeValue66=uintBitsToFloat((floatBitsToUint((r6).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r6.xyz=nativeValue66.xyz;
vec4 nativeValue67=((r6).yyyz)+((r6).xxxy);r5.zw=nativeValue67.zw;
vec4 nativeValue68=((r5).zzzw)+(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x358637bdu,0x358637bdu)));r5.zw=nativeValue68.zw;
vec4 nativeValue69=((r5).zzzw)*(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f000000u,0x3f000000u)));r5.zw=nativeValue69.zw;
vec4 nativeValue70=fract((r5).zzzw);r5.zw=nativeValue70.zw;
vec4 nativeValue71=((r5).xyxx)*((r5).zwzz);r5.xy=nativeValue71.xy;
vec4 nativeValue72=((r5).xyxx)*(uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x00000000u,0x00000000u)));r5.xy=nativeValue72.xy;
vec4 nativeValue73=((r5).yyyy)+((r5).xxxx);r2.y=nativeValue73.y;
vec4 nativeValue74=((r2).yyyy)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu)));r2.y=nativeValue74.y;
vec4 nativeValue75=sourceMin((r2).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r2.y=nativeValue75.y;
vec4 nativeValue76=(-((r2).yyyy))+(uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)));r3.x=nativeValue76.x;
vec4 nativeValue77=uintBitsToFloat(floatBitsToUint((r0).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.w=nativeValue77.w;
vec4 nativeValue78=vec4(floatBitsToUint((r0).wwww));r0.w=nativeValue78.w;
vec4 nativeValue79=((r0).wwww)*(uintBitsToFloat(uvec4(0x30c90fdbu,0x30c90fdbu,0x30c90fdbu,0x30c90fdbu)));r0.w=nativeValue79.w;
vec4 nativeAngle80=(r0).wwww;
vec4 nativeValue80=sin(nativeAngle80);r5.x=nativeValue80.x;
vec4 nativeValue81=cos(nativeAngle80);r6.x=nativeValue81.x;
vec4 nativeValue82=((r2).xxxx)*((r5).xxxx);r5.y=nativeValue82.y;
vec4 nativeValue83=((r2).xxxx)*((r6).xxxx);r5.z=nativeValue83.z;
vec4 nativeAngle84=(r2).wwww;
vec4 nativeValue84=sin(nativeAngle84);r2.x=nativeValue84.x;
vec4 nativeValue85=cos(nativeAngle84);r6.x=nativeValue85.x;
vec4 nativeValue86=vec4(dot(((r5).yzyy).xy,((r5).yzyy).xy));r0.w=nativeValue86.w;
vec4 nativeValue87=sqrt((r0).wwww);r0.w=nativeValue87.w;
vec4 nativeValue88=sourceMax((r0).wwww,uintBitsToFloat(uvec4(0x38d1b717u,0x38d1b717u,0x38d1b717u,0x38d1b717u)));r0.w=nativeValue88.w;
vec4 nativeValue89=((r5).yyyz)/((r0).wwww);r2.yw=nativeValue89.yw;
vec4 nativeValue90=((r2).xxxx)*((r2).yywy);r6.yz=nativeValue90.yz;
vec4 nativeValue91=((r2).zzzz)*((r6).xyzx);r2.xyz=nativeValue91.xyz;
vec4 nativeValue92=((C_cb9[int(floatBitsToInt(r0).z)+0]).zxyz)*((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy);r6.xyz=nativeValue92.xyz;
vec4 nativeValue93=fma((C_cb9[int(floatBitsToInt(r0).z)+0]).yzxy,(C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz,-((r6).xyzx));r6.xyz=nativeValue93.xyz;
vec4 nativeValue94=vec4(dot(((C_cb9[int(floatBitsToInt(r0).z)+0]).xyzx).xyz,((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx).xyz));r0.w=nativeValue94.w;
vec4 nativeValue95=-((r0).wwww);r6.w=nativeValue95.w;
vec4 nativeValue96=(C_cb9[int(floatBitsToInt(r0).z)+0]).xyzx;r7.xyz=nativeValue96.xyz;
vec4 nativeValue97=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r7.w=nativeValue97.w;
vec4 nativeValue98=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r7).xyzw,(r6).xyzw);r6.xyzw=nativeValue98.xyzw;
vec4 nativeValue99=((r6).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz));r7.xyz=nativeValue99.xyz;
vec4 nativeValue100=fma(-((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy),(r6).zxyz,-((r7).xyzx));r7.xyz=nativeValue100.xyz;
vec4 nativeValue101=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r6).xyzx,(r7).xyzx);r6.xyz=nativeValue101.xyz;
vec4 nativeValue102=fma((r6).wwww,-((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx),(r6).xyzx);r6.xyz=nativeValue102.xyz;
vec4 nativeValue103=((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz));r7.xyz=nativeValue103.xyz;
vec4 nativeValue104=fma(-((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy),(C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz,-((r7).xyzx));r7.xyz=nativeValue104.xyz;
vec4 nativeValue105=vec4(dot((-((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx)).xyz,((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx).xyz));r0.w=nativeValue105.w;
vec4 nativeValue106=-((r0).wwww);r8.w=nativeValue106.w;
vec4 nativeValue107=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx,(r7).xyzx);r8.xyz=nativeValue107.xyz;
vec4 nativeValue108=(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x3f800000u)))*((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzw);r7.xyzw=nativeValue108.xyzw;
vec4 nativeValue109=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r7).xyzw,(r8).xyzw);r7.xyzw=nativeValue109.xyzw;
vec4 nativeValue110=((C_cb9[int(floatBitsToInt(r0).y)+0]).zxyz)*((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy);r8.xyz=nativeValue110.xyz;
vec4 nativeValue111=fma((C_cb9[int(floatBitsToInt(r0).y)+0]).yzxy,(C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz,-((r8).xyzx));r8.xyz=nativeValue111.xyz;
vec4 nativeValue112=vec4(dot(((C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx).xyz,((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx).xyz));r0.w=nativeValue112.w;
vec4 nativeValue113=-((r0).wwww);r8.w=nativeValue113.w;
vec4 nativeValue114=(C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx;r9.xyz=nativeValue114.xyz;
vec4 nativeValue115=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r9.w=nativeValue115.w;
vec4 nativeValue116=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r9).xyzw,(r8).xyzw);r8.xyzw=nativeValue116.xyzw;
vec4 nativeValue117=((r8).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz));r9.xyz=nativeValue117.xyz;
vec4 nativeValue118=fma(-((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy),(r8).zxyz,-((r9).xyzx));r9.xyz=nativeValue118.xyz;
vec4 nativeValue119=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r8).xyzx,(r9).xyzx);r8.xyz=nativeValue119.xyz;
vec4 nativeValue120=fma((r8).wwww,-((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx),(r8).xyzx);r8.xyz=nativeValue120.xyz;
vec4 nativeValue121=(-((r6).xyzx))+((r8).xyzx);r6.xyz=nativeValue121.xyz;
vec4 nativeValue122=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r5.xw=nativeValue122.xw;
vec4 nativeValue123=((r5).zwyz)*(-((r7).yzxy));r8.xyz=nativeValue123.xyz;
vec4 nativeValue124=fma((r5).yzwy,-((r7).zxyz),-((r8).xyzx));r8.xyz=nativeValue124.xyz;
vec4 nativeValue125=vec4(dot(((r5).yzyy).xy,(-((r7).yzyy)).xy));r0.y=nativeValue125.y;
vec4 nativeValue126=-((r0).yyyy);r8.w=nativeValue126.w;
vec4 nativeValue127=fma((r7).wwww,(r5).xyzw,(r8).xyzw);r5.xyzw=nativeValue127.xyzw;
vec4 nativeValue128=((r5).yzxy)*((r7).zxyz);r8.xyz=nativeValue128.xyz;
vec4 nativeValue129=fma((r7).yzxy,(r5).zxyz,-((r8).xyzx));r8.xyz=nativeValue129.xyz;
vec4 nativeValue130=fma((r7).wwww,(r5).xyzx,(r8).xyzx);r5.xyz=nativeValue130.xyz;
vec4 nativeValue131=fma((r5).wwww,(r7).xyzx,(r5).xyzx);r5.xyz=nativeValue131.xyz;
vec4 nativeValue132=((r6).xyzx)+((r5).xyzx);r5.xyz=nativeValue132.xyz;
vec4 nativeValue133=((r2).zxyz)*(-((r7).yzxy));r6.xyz=nativeValue133.xyz;
vec4 nativeValue134=fma((r2).yzxy,-((r7).zxyz),-((r6).xyzx));r6.xyz=nativeValue134.xyz;
vec4 nativeValue135=vec4(dot(((r2).xyzx).xyz,(-((r7).xyzx)).xyz));r0.y=nativeValue135.y;
vec4 nativeValue136=-((r0).yyyy);r6.w=nativeValue136.w;
vec4 nativeValue137=((r2).xyzx)*((r7).wwww);r2.xyz=nativeValue137.xyz;
vec4 nativeValue138=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.w=nativeValue138.w;
vec4 nativeValue139=((r2).xyzw)+((r6).xyzw);r2.xyzw=nativeValue139.xyzw;
vec4 nativeValue140=((r2).yzxy)*((r7).zxyz);r6.xyz=nativeValue140.xyz;
vec4 nativeValue141=fma((r7).yzxy,(r2).zxyz,-((r6).xyzx));r6.xyz=nativeValue141.xyz;
vec4 nativeValue142=fma((r7).wwww,(r2).xyzx,(r6).xyzx);r2.xyz=nativeValue142.xyz;
vec4 nativeValue143=fma((r2).wwww,(r7).xyzx,(r2).xyzx);r2.xyz=nativeValue143.xyz;
vec4 nativeValue144=((r5).zxyz)*(-((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy));r6.xyz=nativeValue144.xyz;
vec4 nativeValue145=fma((r5).yzxy,-((C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz),-((r6).xyzx));r6.xyz=nativeValue145.xyz;
vec4 nativeValue146=vec4(dot(((r5).xyzx).xyz,(-((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx)).xyz));r0.y=nativeValue146.y;
vec4 nativeValue147=-((r0).yyyy);r6.w=nativeValue147.w;
vec4 nativeValue148=((r5).xyzx)*((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww);r7.xyz=nativeValue148.xyz;
vec4 nativeValue149=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r7.w=nativeValue149.w;
vec4 nativeValue150=((r6).xyzw)+((r7).xyzw);r6.xyzw=nativeValue150.xyzw;
vec4 nativeValue151=((r6).yzxy)*((C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz);r7.xyz=nativeValue151.xyz;
vec4 nativeValue152=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy,(r6).zxyz,-((r7).xyzx));r7.xyz=nativeValue152.xyz;
vec4 nativeValue153=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r6).xyzx,(r7).xyzx);r6.xyz=nativeValue153.xyz;
vec4 nativeValue154=fma((r6).wwww,(C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx,(r6).xyzx);r6.xyz=nativeValue154.xyz;
vec4 nativeValue155=((r6).xxyz)+((C_cb9[int(floatBitsToInt(r0).z)+0]).xxyz);r0.yzw=nativeValue155.yzw;
vec4 nativeValue156=((r0).yyzw)+(-((C_cb12[7]).xxyz));r0.yzw=nativeValue156.yzw;
vec4 nativeValue157=vec4(dot(((r0).yzwy).xyz,((r0).yzwy).xyz));r0.y=nativeValue157.y;
vec4 nativeValue158=sqrt((r0).yyyy);r2.w=nativeValue158.w;
vec4 nativeValue159=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000005u,0x00000005u,0x00000005u,0x00000005u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).xxxx));r0.x=nativeValue159.x;
uint nativeUavAddress160=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress160<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress160]=(r2).xyzw;
vec4 nativeValue161=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r2.xyzw=nativeValue161.xyzw;
vec4 nativeValue162=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r5.w=nativeValue162.w;
uint nativeUavAddress163=(floatBitsToUint((r2).xxxx)).x;
if(nativeUavAddress163<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress163]=(r5).xyzw;
vec4 nativeValue164=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.xyw=nativeValue164.xyw;
uint nativeUavAddress165=(floatBitsToUint((r2).yyyy)).x;
if(nativeUavAddress165<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress165]=(r1).xyzw;
uint nativeUavAddress166=(floatBitsToUint((r2).zzzz)).x;
if(nativeUavAddress166<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress166]=(r3).xyzw;
vec4 nativeValue167=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r4.yzw=nativeValue167.yzw;
uint nativeUavAddress168=(floatBitsToUint((r2).wwww)).x;
if(nativeUavAddress168<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress168]=(r4).xyzw;
}
return;
}

void main(){d2SourceCompute();}
