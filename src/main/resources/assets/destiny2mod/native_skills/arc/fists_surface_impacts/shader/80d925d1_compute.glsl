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
vec4 r0,r1,r2,r3,r4,r5,r6,r7,r8,r9;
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
vec4 nativeValue10=((r0).zzzz)+((C_cb0[19]).xxxx);r1.w=nativeValue10.w;
vec4 nativeValue11=((r1).wwww)+((C_cb0[21]).xxxx);r0.z=nativeValue11.z;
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
vec4 nativeValue24=((r0).wwww)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r2.y=nativeValue24.y;
vec4 nativeValue25=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue25.z;
vec4 nativeValue26=vec4(floatBitsToUint((r0).zzzz));r0.w=nativeValue26.w;
vec4 nativeValue27=((r0).wwww)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r2.z=nativeValue27.z;
vec4 nativeValue28=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue28.z;
vec4 nativeValue29=vec4(floatBitsToUint((r0).zzzz));r0.w=nativeValue29.w;
vec4 nativeValue30=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue30.z;
vec4 nativeValue31=vec4(floatBitsToUint((r0).zzzz));r3.x=nativeValue31.x;
vec4 nativeValue32=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue32.z;
vec4 nativeValue33=vec4(floatBitsToUint((r0).zzzz));r3.y=nativeValue33.y;
vec4 nativeValue34=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue34.z;
vec4 nativeValue35=vec4(floatBitsToUint((r0).zzzz));r3.z=nativeValue35.z;
vec4 nativeValue36=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue36.z;
vec4 nativeValue37=vec4(floatBitsToUint((r0).zzzz));r3.w=nativeValue37.w;
vec4 nativeValue38=((r0).wwww)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r2.w=nativeValue38.w;
vec4 nativeValue39=fma((r0).wwww,uintBitsToFloat(uvec4(0x2ffca1adu,0x2f0c7ce9u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0x3ee7062du,0x00000000u,0x00000000u)));r5.xy=nativeValue39.xy;
vec4 nativeValue40=uintBitsToFloat(uvec4(greaterThanEqual((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x4ea2222du,0x4f800000u,0x00000000u))))*0xffffffffu);r6.xyz=nativeValue40.xyz;
vec4 nativeValue41=uintBitsToFloat((floatBitsToUint((r6).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r6.xyz=nativeValue41.xyz;
vec4 nativeValue42=((r6).yyyz)+((r6).xxxy);r5.zw=nativeValue42.zw;
vec4 nativeValue43=((r5).zzzw)+(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x358637bdu,0x358637bdu)));r5.zw=nativeValue43.zw;
vec4 nativeValue44=((r5).zzzw)*(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f000000u,0x3f000000u)));r5.zw=nativeValue44.zw;
vec4 nativeValue45=fract((r5).zzzw);r5.zw=nativeValue45.zw;
vec4 nativeValue46=((r5).xyxx)*((r5).zwzz);r5.xy=nativeValue46.xy;
vec4 nativeValue47=((r5).xyxx)*(uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x00000000u,0x00000000u)));r5.xy=nativeValue47.xy;
vec4 nativeValue48=((r5).yyyy)+((r5).xxxx);r0.w=nativeValue48.w;
vec4 nativeValue49=((r0).wwww)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu)));r0.w=nativeValue49.w;
vec4 nativeValue50=sourceMin((r0).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.w=nativeValue50.w;
vec4 nativeValue51=fma((r0).wwww,uintBitsToFloat(uvec4(0x41200000u,0x41200000u,0x41200000u,0x41200000u)),uintBitsToFloat(uvec4(0x40a00000u,0x40a00000u,0x40a00000u,0x40a00000u)));r0.w=nativeValue51.w;
vec4 nativeValue52=((r3).xyzw)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r4.xyzw=nativeValue52.xyzw;
vec4 nativeValue53=fma((r3).xxxx,uintBitsToFloat(uvec4(0x3007c57au,0x2e75c28fu,0x2ffed61bu,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0x3ee0c49cu,0xbf7dac36u,0x00000000u)));r5.xyz=nativeValue53.xyz;
vec4 nativeValue54=uintBitsToFloat(uvec4(greaterThanEqual((r3).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x4e6eeed9u,0x4f511117u,0x4f800000u))))*0xffffffffu);r6.xyzw=nativeValue54.xyzw;
vec4 nativeValue55=uintBitsToFloat((floatBitsToUint((r6).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r6.xyzw=nativeValue55.xyzw;
vec4 nativeValue56=((r6).yzwy)+((r6).xyzx);r6.xyz=nativeValue56.xyz;
vec4 nativeValue57=((r6).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r6.xyz=nativeValue57.xyz;
vec4 nativeValue58=((r6).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r6.xyz=nativeValue58.xyz;
vec4 nativeValue59=fract((r6).xyzx);r6.xyz=nativeValue59.xyz;
vec4 nativeValue60=((r5).xyzx)*((r6).xyzx);r5.xyz=nativeValue60.xyz;
vec4 nativeValue61=((r5).xxxy)+((r5).xxxy);r3.xw=nativeValue61.xw;
vec4 nativeValue62=((r3).wwww)+((r3).xxxx);r3.x=nativeValue62.x;
vec4 nativeValue63=sourceSat(fma((r5).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r3).xxxx));r3.x=nativeValue63.x;
vec4 nativeValue64=((r3).xxxx)+(uintBitsToFloat(uvec4(0x80000000u,0x00000000u,0x00000000u,0xbf000000u)));r3.xw=nativeValue64.xw;
vec4 nativeValue65=sourceSat(((r3).xxxw)+((r3).xxxw));r3.xw=nativeValue65.xw;
vec4 nativeValue66=((r3).xxxw)*(uintBitsToFloat(uvec4(0x42480000u,0x00000000u,0x00000000u,0x41f00000u)));r3.xw=nativeValue66.xw;
vec4 nativeValue67=vec4(dot((uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x00000000u))).xy,((r3).xwxx).xy));r3.x=nativeValue67.x;
vec4 nativeValue68=((r3).xxxx)+(uintBitsToFloat(uvec4(0x41a00000u,0x41a00000u,0x41a00000u,0x41a00000u)));r3.x=nativeValue68.x;
vec4 nativeValue69=((r3).xxxx)*(uintBitsToFloat(uvec4(0x3c8ef998u,0x3c8ef998u,0x3c8ef998u,0x3c8ef998u)));r3.x=nativeValue69.x;
vec4 nativeValue70=fma((r3).zzzz,uintBitsToFloat(uvec4(0x30a00000u,0x30a00000u,0x30a00000u,0x30a00000u)),uintBitsToFloat(uvec4(0x40400000u,0x40400000u,0x40400000u,0x40400000u)));r2.x=nativeValue70.x;
vec4 nativeValue71=(uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)))+((C_cb10[0]).xxxx);r3.z=nativeValue71.z;
vec4 nativeValue72=intBitsToFloat(sourceFtoi((r3).zzzz));r3.z=nativeValue72.z;
vec4 nativeValue73=fma((r3).yyyy,uintBitsToFloat(uvec4(0x2f666666u,0x2dccccceu,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x3dcccccdu,0x3d4ccccdu,0x00000000u,0x00000000u)));r5.xyz=nativeValue73.xyz;
vec4 nativeValue74=((r5).zzyy)*(-((C_cb9[int(floatBitsToInt(r3).z)+32]).zxyx));r6.xyzw=nativeValue74.xyzw;
vec4 nativeValue75=fma(-((r5).zyzz),-((C_cb9[int(floatBitsToInt(r3).z)+32]).yzxy),(r6).xyzx);r7.xyz=nativeValue75.xyz;
vec4 nativeValue76=-((r6).wwww);r7.w=nativeValue76.w;
vec4 nativeValue77=((r5).yzzy)*((C_cb9[int(floatBitsToInt(r3).z)+32]).wwww);r6.xyz=nativeValue77.xyz;
vec4 nativeValue78=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r6.w=nativeValue78.w;
vec4 nativeValue79=((r6).xyzw)+((r7).xyzw);r6.xyzw=nativeValue79.xyzw;
vec4 nativeValue80=((r6).yyzx)*((C_cb9[int(floatBitsToInt(r3).z)+32]).zzxy);r5.yzw=nativeValue80.yzw;
vec4 nativeValue81=fma((C_cb9[int(floatBitsToInt(r3).z)+32]).yyzx,(r6).zzxy,-((r5).yyzw));r5.yzw=nativeValue81.yzw;
vec4 nativeValue82=fma((C_cb9[int(floatBitsToInt(r3).z)+32]).wwww,(r6).xxyz,(r5).yyzw);r5.yzw=nativeValue82.yzw;
vec4 nativeValue83=fma((r6).wwww,(C_cb9[int(floatBitsToInt(r3).z)+32]).xxyz,(r5).yyzw);r5.yzw=nativeValue83.yzw;
vec4 nativeValue84=((r5).yyzw)+((C_cb9[int(floatBitsToInt(r3).z)+0]).xxyz);r5.yzw=nativeValue84.yzw;
vec4 nativeValue85=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue85.z;
vec4 nativeValue86=vec4(floatBitsToUint((r0).zzzz));r0.z=nativeValue86.z;
vec4 nativeValue87=((r0).zzzz)*(uintBitsToFloat(uvec4(0x30c90fdbu,0x30c90fdbu,0x30c90fdbu,0x30c90fdbu)));r0.z=nativeValue87.z;
vec4 nativeAngle88=(r0).zzzz;
vec4 nativeValue88=sin(nativeAngle88);r6.x=nativeValue88.x;
vec4 nativeValue89=cos(nativeAngle88);r7.x=nativeValue89.x;
vec4 nativeValue90=((r5).xxxx)*((r6).xxxx);r6.y=nativeValue90.y;
vec4 nativeValue91=((r5).xxxx)*((r7).xxxx);r6.z=nativeValue91.z;
vec4 nativeAngle92=(r3).xxxx;
vec4 nativeValue92=sin(nativeAngle92);r3.x=nativeValue92.x;
vec4 nativeValue93=cos(nativeAngle92);r7.x=nativeValue93.x;
vec4 nativeValue94=vec4(dot(((r6).yzyy).xy,((r6).yzyy).xy));r0.z=nativeValue94.z;
vec4 nativeValue95=sqrt((r0).zzzz);r0.z=nativeValue95.z;
vec4 nativeValue96=sourceMax((r0).zzzz,uintBitsToFloat(uvec4(0x38d1b717u,0x38d1b717u,0x38d1b717u,0x38d1b717u)));r0.z=nativeValue96.z;
vec4 nativeValue97=((r6).yyyz)/((r0).zzzz);r3.yw=nativeValue97.yw;
vec4 nativeValue98=((r3).xxxx)*((r3).yywy);r7.yz=nativeValue98.yz;
vec4 nativeValue99=((r0).wwww)*((r7).xyxz);r3.xyw=nativeValue99.xyw;
vec4 nativeValue100=((C_cb9[int(floatBitsToInt(r0).y)+0]).zxyz)*((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy);r7.xyz=nativeValue100.xyz;
vec4 nativeValue101=fma((C_cb9[int(floatBitsToInt(r0).y)+0]).yzxy,(C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz,-((r7).xyzx));r7.xyz=nativeValue101.xyz;
vec4 nativeValue102=vec4(dot(((C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx).xyz,((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx).xyz));r0.z=nativeValue102.z;
vec4 nativeValue103=-((r0).zzzz);r7.w=nativeValue103.w;
vec4 nativeValue104=(C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx;r8.xyz=nativeValue104.xyz;
vec4 nativeValue105=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r8.w=nativeValue105.w;
vec4 nativeValue106=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r8).xyzw,(r7).xyzw);r7.xyzw=nativeValue106.xyzw;
vec4 nativeValue107=((r7).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz));r8.xyz=nativeValue107.xyz;
vec4 nativeValue108=fma(-((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy),(r7).zxyz,-((r8).xyzx));r8.xyz=nativeValue108.xyz;
vec4 nativeValue109=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r7).xyzx,(r8).xyzx);r7.xyz=nativeValue109.xyz;
vec4 nativeValue110=fma((r7).wwww,-((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx),(r7).xyzx);r7.xyz=nativeValue110.xyz;
vec4 nativeValue111=((C_cb9[int(floatBitsToInt(r3).z)+32]).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz));r8.xyz=nativeValue111.xyz;
vec4 nativeValue112=fma(-((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy),(C_cb9[int(floatBitsToInt(r3).z)+32]).zxyz,-((r8).xyzx));r8.xyz=nativeValue112.xyz;
vec4 nativeValue113=vec4(dot((-((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx)).xyz,((C_cb9[int(floatBitsToInt(r3).z)+32]).xyzx).xyz));r0.z=nativeValue113.z;
vec4 nativeValue114=-((r0).zzzz);r9.w=nativeValue114.w;
vec4 nativeValue115=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(C_cb9[int(floatBitsToInt(r3).z)+32]).xyzx,(r8).xyzx);r9.xyz=nativeValue115.xyz;
vec4 nativeValue116=(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x3f800000u)))*((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzw);r8.xyzw=nativeValue116.xyzw;
vec4 nativeValue117=fma((C_cb9[int(floatBitsToInt(r3).z)+32]).wwww,(r8).xyzw,(r9).xyzw);r8.xyzw=nativeValue117.xyzw;
vec4 nativeValue118=((r5).wyzw)*((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy);r9.xyz=nativeValue118.xyz;
vec4 nativeValue119=fma((r5).zwyz,(C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz,-((r9).xyzx));r9.xyz=nativeValue119.xyz;
vec4 nativeValue120=vec4(dot(((r5).yzwy).xyz,((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx).xyz));r0.z=nativeValue120.z;
vec4 nativeValue121=-((r0).zzzz);r9.w=nativeValue121.w;
vec4 nativeValue122=((r5).yzwy)*((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww);r5.xyz=nativeValue122.xyz;
vec4 nativeValue123=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r5.w=nativeValue123.w;
vec4 nativeValue124=((r5).xyzw)+((r9).xyzw);r5.xyzw=nativeValue124.xyzw;
vec4 nativeValue125=((r5).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz));r9.xyz=nativeValue125.xyz;
vec4 nativeValue126=fma(-((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy),(r5).zxyz,-((r9).xyzx));r9.xyz=nativeValue126.xyz;
vec4 nativeValue127=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r5).xyzx,(r9).xyzx);r5.xyz=nativeValue127.xyz;
vec4 nativeValue128=fma((r5).wwww,-((C_cb9[int(floatBitsToInt(r0).y)+32]).xxyz),(r5).xxyz);r0.yzw=nativeValue128.yzw;
vec4 nativeValue129=((r0).yyzw)+(-((r7).xxyz));r0.yzw=nativeValue129.yzw;
vec4 nativeValue130=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r6.xw=nativeValue130.xw;
vec4 nativeValue131=((r6).zwyz)*(-((r8).yzxy));r5.xyz=nativeValue131.xyz;
vec4 nativeValue132=fma((r6).yzwy,-((r8).zxyz),-((r5).xyzx));r5.xyz=nativeValue132.xyz;
vec4 nativeValue133=vec4(dot(((r6).yzyy).xy,(-((r8).yzyy)).xy));r3.z=nativeValue133.z;
vec4 nativeValue134=-((r3).zzzz);r5.w=nativeValue134.w;
vec4 nativeValue135=fma((r8).wwww,(r6).xyzw,(r5).xyzw);r5.xyzw=nativeValue135.xyzw;
vec4 nativeValue136=((r5).yzxy)*((r8).zxyz);r6.xyz=nativeValue136.xyz;
vec4 nativeValue137=fma((r8).yzxy,(r5).zxyz,-((r6).xyzx));r6.xyz=nativeValue137.xyz;
vec4 nativeValue138=fma((r8).wwww,(r5).xyzx,(r6).xyzx);r5.xyz=nativeValue138.xyz;
vec4 nativeValue139=fma((r5).wwww,(r8).xyzx,(r5).xyzx);r5.xyz=nativeValue139.xyz;
vec4 nativeValue140=((r0).yzwy)+((r5).xyzx);r5.xyz=nativeValue140.xyz;
vec4 nativeValue141=((r3).wwxy)*(-((r8).yyzx));r0.yzw=nativeValue141.yzw;
vec4 nativeValue142=fma((r3).ywxy,-((r8).zxyz),-((r0).yzwy));r6.xyz=nativeValue142.xyz;
vec4 nativeValue143=vec4(dot(((r3).xywx).xyz,(-((r8).xyzx)).xyz));r0.y=nativeValue143.y;
vec4 nativeValue144=-((r0).yyyy);r6.w=nativeValue144.w;
vec4 nativeValue145=((r3).xywx)*((r8).wwww);r3.xyz=nativeValue145.xyz;
vec4 nativeValue146=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r3.w=nativeValue146.w;
vec4 nativeValue147=((r3).xyzw)+((r6).xyzw);r3.xyzw=nativeValue147.xyzw;
vec4 nativeValue148=((r3).yyzx)*((r8).zzxy);r0.yzw=nativeValue148.yzw;
vec4 nativeValue149=fma((r8).yyzx,(r3).zzxy,-((r0).yyzw));r0.yzw=nativeValue149.yzw;
vec4 nativeValue150=fma((r8).wwww,(r3).xxyz,(r0).yyzw);r0.yzw=nativeValue150.yzw;
vec4 nativeValue151=fma((r3).wwww,(r8).xyzx,(r0).yzwy);r3.xyz=nativeValue151.xyz;
vec4 nativeValue152=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000005u,0x00000005u,0x00000005u,0x00000005u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).xxxx));r0.x=nativeValue152.x;
vec4 nativeValue153=uintBitsToFloat(uvec4(0x47c35000u,0x47c35000u,0x47c35000u,0x47c35000u));r3.w=nativeValue153.w;
uint nativeUavAddress154=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress154<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress154]=(r3).xyzw;
vec4 nativeValue155=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r3.xyzw=nativeValue155.xyzw;
vec4 nativeValue156=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r5.w=nativeValue156.w;
uint nativeUavAddress157=(floatBitsToUint((r3).xxxx)).x;
if(nativeUavAddress157<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress157]=(r5).xyzw;
vec4 nativeValue158=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.xyz=nativeValue158.xyz;
uint nativeUavAddress159=(floatBitsToUint((r3).yyyy)).x;
if(nativeUavAddress159<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress159]=(r1).xyzw;
uint nativeUavAddress160=(floatBitsToUint((r3).zzzz)).x;
if(nativeUavAddress160<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress160]=(r2).xyzw;
uint nativeUavAddress161=(floatBitsToUint((r3).wwww)).x;
if(nativeUavAddress161<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress161]=(r4).xyzw;
}
return;
}

void main(){d2SourceCompute();}
