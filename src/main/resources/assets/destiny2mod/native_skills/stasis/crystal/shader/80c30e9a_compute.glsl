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
vec4 nativeValue24=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue24.z;
vec4 nativeValue25=vec4(floatBitsToUint((r0).zzzz));r2.x=nativeValue25.x;
vec4 nativeValue26=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue26.z;
vec4 nativeValue27=vec4(floatBitsToUint((r0).zzzz));r2.y=nativeValue27.y;
vec4 nativeValue28=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue28.z;
vec4 nativeValue29=vec4(floatBitsToUint((r0).zzzz));r2.z=nativeValue29.z;
vec4 nativeValue30=((r2).yyyy)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r2.w=nativeValue30.w;
vec4 nativeValue31=fma((r2).yyyy,uintBitsToFloat(uvec4(0x2e986184u,0x3095fffeu,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0xc06bfffcu,0x00000000u,0x00000000u)));r3.xy=nativeValue31.xy;
vec4 nativeValue32=uintBitsToFloat(uvec4(greaterThanEqual((r2).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x4f570a3du,0x4f800000u,0x00000000u))))*0xffffffffu);r4.xyz=nativeValue32.xyz;
vec4 nativeValue33=uintBitsToFloat((floatBitsToUint((r4).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r4.xyz=nativeValue33.xyz;
vec4 nativeValue34=((r4).yyyz)+((r4).xxxy);r3.zw=nativeValue34.zw;
vec4 nativeValue35=((r3).zzzw)+(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x358637bdu,0x358637bdu)));r3.zw=nativeValue35.zw;
vec4 nativeValue36=((r3).zzzw)*(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f000000u,0x3f000000u)));r3.zw=nativeValue36.zw;
vec4 nativeValue37=fract((r3).zzzw);r3.zw=nativeValue37.zw;
vec4 nativeValue38=((r3).xyxx)*((r3).zwzz);r3.xy=nativeValue38.xy;
vec4 nativeValue39=((r3).xyxx)*(uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x00000000u,0x00000000u)));r3.xy=nativeValue39.xy;
vec4 nativeValue40=((r3).yyyy)+((r3).xxxx);r2.y=nativeValue40.y;
vec4 nativeValue41=sourceSat(((r2).yyyy)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu))));r2.y=nativeValue41.y;
vec4 nativeValue42=fma((r2).yyyy,uintBitsToFloat(uvec4(0x411e6666u,0x411e6666u,0x411e6666u,0x411e6666u)),uintBitsToFloat(uvec4(0x3dcccccdu,0x3dcccccdu,0x3dcccccdu,0x3dcccccdu)));r2.y=nativeValue42.y;
vec4 nativeValue43=((r2).xxxx)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r3.x=nativeValue43.x;
vec4 nativeValue44=fma((r2).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x2f0e38ebu,0x300ee4a4u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0xbf9dc947u,0x00000000u)));r3.yz=nativeValue44.yz;
vec4 nativeValue45=uintBitsToFloat(uvec4(greaterThanEqual((r2).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x4f3c28f6u,0x4f800000u,0x00000000u))))*0xffffffffu);r4.xyz=nativeValue45.xyz;
vec4 nativeValue46=uintBitsToFloat((floatBitsToUint((r4).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r4.xyz=nativeValue46.xyz;
vec4 nativeValue47=((r4).yzyy)+((r4).xyxx);r4.xy=nativeValue47.xy;
vec4 nativeValue48=((r4).xyxx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x00000000u,0x00000000u)));r4.xy=nativeValue48.xy;
vec4 nativeValue49=((r4).xyxx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x00000000u,0x00000000u)));r4.xy=nativeValue49.xy;
vec4 nativeValue50=fract((r4).xyxx);r4.xy=nativeValue50.xy;
vec4 nativeValue51=((r3).yyzy)*((r4).xxyx);r3.yz=nativeValue51.yz;
vec4 nativeValue52=((r3).yyzy)*(uintBitsToFloat(uvec4(0x00000000u,0x40000000u,0x40000000u,0x00000000u)));r3.yz=nativeValue52.yz;
vec4 nativeValue53=((r3).zzzz)+((r3).yyyy);r2.x=nativeValue53.x;
vec4 nativeValue54=sourceSat(((r2).xxxx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu))));r2.x=nativeValue54.x;
vec4 nativeValue55=fma((r2).xxxx,uintBitsToFloat(uvec4(0xc2b40000u,0xc2b40000u,0xc2b40000u,0xc2b40000u)),uintBitsToFloat(uvec4(0x42b40000u,0x42b40000u,0x42b40000u,0x42b40000u)));r2.x=nativeValue55.x;
vec4 nativeValue56=((r2).xxxx)*(uintBitsToFloat(uvec4(0x3c8ef998u,0x3c8ef998u,0x3c8ef998u,0x3c8ef998u)));r2.x=nativeValue56.x;
vec4 nativeValue57=((r0).wwww)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r1.w=nativeValue57.w;
vec4 nativeValue58=fma((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x2edbf877u,0x30c44441u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0xc0a44441u,0x00000000u)));r3.yz=nativeValue58.yz;
vec4 nativeValue59=uintBitsToFloat(uvec4(greaterThanEqual((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x4f666666u,0x4f800000u,0x00000000u))))*0xffffffffu);r4.xyz=nativeValue59.xyz;
vec4 nativeValue60=uintBitsToFloat((floatBitsToUint((r4).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r4.xyz=nativeValue60.xyz;
vec4 nativeValue61=((r4).yzyy)+((r4).xyxx);r4.xy=nativeValue61.xy;
vec4 nativeValue62=((r4).xyxx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x00000000u,0x00000000u)));r4.xy=nativeValue62.xy;
vec4 nativeValue63=((r4).xyxx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x00000000u,0x00000000u)));r4.xy=nativeValue63.xy;
vec4 nativeValue64=fract((r4).xyxx);r4.xy=nativeValue64.xy;
vec4 nativeValue65=((r3).yyzy)*((r4).xxyx);r3.yz=nativeValue65.yz;
vec4 nativeValue66=((r3).yyzy)*(uintBitsToFloat(uvec4(0x00000000u,0x40000000u,0x40000000u,0x00000000u)));r3.yz=nativeValue66.yz;
vec4 nativeValue67=((r3).zzzz)+((r3).yyyy);r0.w=nativeValue67.w;
vec4 nativeValue68=sourceSat(((r0).wwww)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu))));r0.w=nativeValue68.w;
vec4 nativeValue69=fma((r0).wwww,uintBitsToFloat(uvec4(0x3e99999au,0x3e99999au,0x3e99999au,0x3e99999au)),uintBitsToFloat(uvec4(0x3e4ccccdu,0x3e4ccccdu,0x3e4ccccdu,0x3e4ccccdu)));r1.z=nativeValue69.z;
vec4 nativeValue70=(uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)))+((C_cb10[0]).xxxx);r0.w=nativeValue70.w;
vec4 nativeValue71=intBitsToFloat(sourceFtoi((r0).wwww));r0.w=nativeValue71.w;
vec4 nativeValue72=((r2).zzzz)*(uintBitsToFloat(uvec4(0x2fc00000u,0x00000000u,0x2f800000u,0x00000000u)));r4.xyz=nativeValue72.xyz;
vec4 nativeValue73=((r4).yyxx)*(-((C_cb9[int(floatBitsToInt(r0).w)+32]).zxyx));r5.xyzw=nativeValue73.xyzw;
vec4 nativeValue74=fma(-((r4).yxyy),-((C_cb9[int(floatBitsToInt(r0).w)+32]).yzxy),(r5).xyzx);r6.xyz=nativeValue74.xyz;
vec4 nativeValue75=-((r5).wwww);r6.w=nativeValue75.w;
vec4 nativeValue76=((r4).xyyx)*((C_cb9[int(floatBitsToInt(r0).w)+32]).wwww);r5.xyz=nativeValue76.xyz;
vec4 nativeValue77=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r5.w=nativeValue77.w;
vec4 nativeValue78=((r5).xyzw)+((r6).xyzw);r5.xyzw=nativeValue78.xyzw;
vec4 nativeValue79=((r5).yyzx)*((C_cb9[int(floatBitsToInt(r0).w)+32]).zzxy);r3.yzw=nativeValue79.yzw;
vec4 nativeValue80=fma((C_cb9[int(floatBitsToInt(r0).w)+32]).yyzx,(r5).zzxy,-((r3).yyzw));r3.yzw=nativeValue80.yzw;
vec4 nativeValue81=fma((C_cb9[int(floatBitsToInt(r0).w)+32]).wwww,(r5).xxyz,(r3).yyzw);r3.yzw=nativeValue81.yzw;
vec4 nativeValue82=fma((r5).wwww,(C_cb9[int(floatBitsToInt(r0).w)+32]).xxyz,(r3).yyzw);r3.yzw=nativeValue82.yzw;
vec4 nativeValue83=((r3).yyzw)+((C_cb9[int(floatBitsToInt(r0).w)+0]).xxyz);r3.yzw=nativeValue83.yzw;
vec4 nativeValue84=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue84.z;
vec4 nativeValue85=vec4(floatBitsToUint((r0).zzzz));r0.z=nativeValue85.z;
vec4 nativeValue86=((r0).zzzz)*(uintBitsToFloat(uvec4(0x30c90fdbu,0x30c90fdbu,0x30c90fdbu,0x30c90fdbu)));r0.z=nativeValue86.z;
vec4 nativeAngle87=(r0).zzzz;
vec4 nativeValue87=sin(nativeAngle87);r5.x=nativeValue87.x;
vec4 nativeValue88=cos(nativeAngle87);r6.x=nativeValue88.x;
vec4 nativeValue89=((r2).wwww)*((r5).xxxx);r5.y=nativeValue89.y;
vec4 nativeValue90=((r2).wwww)*((r6).xxxx);r5.z=nativeValue90.z;
vec4 nativeAngle91=(r2).xxxx;
vec4 nativeValue91=sin(nativeAngle91);r2.x=nativeValue91.x;
vec4 nativeValue92=cos(nativeAngle91);r6.x=nativeValue92.x;
vec4 nativeValue93=vec4(dot(((r5).yzyy).xy,((r5).yzyy).xy));r0.z=nativeValue93.z;
vec4 nativeValue94=sqrt((r0).zzzz);r0.z=nativeValue94.z;
vec4 nativeValue95=sourceMax((r0).zzzz,uintBitsToFloat(uvec4(0x38d1b717u,0x38d1b717u,0x38d1b717u,0x38d1b717u)));r0.z=nativeValue95.z;
vec4 nativeValue96=((r5).yzyy)/((r0).zzzz);r7.xy=nativeValue96.xy;
vec4 nativeValue97=((r2).xxxx)*((r7).xxyx);r6.yz=nativeValue97.yz;
vec4 nativeValue98=((r2).yyyy)*((r6).xyzx);r2.xyz=nativeValue98.xyz;
vec4 nativeValue99=((C_cb9[int(floatBitsToInt(r0).y)+0]).zxyz)*((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy);r6.xyz=nativeValue99.xyz;
vec4 nativeValue100=fma((C_cb9[int(floatBitsToInt(r0).y)+0]).yzxy,(C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz,-((r6).xyzx));r6.xyz=nativeValue100.xyz;
vec4 nativeValue101=vec4(dot(((C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx).xyz,((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx).xyz));r0.z=nativeValue101.z;
vec4 nativeValue102=-((r0).zzzz);r6.w=nativeValue102.w;
vec4 nativeValue103=(C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx;r7.xyz=nativeValue103.xyz;
vec4 nativeValue104=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r7.w=nativeValue104.w;
vec4 nativeValue105=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r7).xyzw,(r6).xyzw);r6.xyzw=nativeValue105.xyzw;
vec4 nativeValue106=((r6).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz));r7.xyz=nativeValue106.xyz;
vec4 nativeValue107=fma(-((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy),(r6).zxyz,-((r7).xyzx));r7.xyz=nativeValue107.xyz;
vec4 nativeValue108=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r6).xyzx,(r7).xyzx);r6.xyz=nativeValue108.xyz;
vec4 nativeValue109=fma((r6).wwww,-((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx),(r6).xyzx);r6.xyz=nativeValue109.xyz;
vec4 nativeValue110=((C_cb9[int(floatBitsToInt(r0).w)+32]).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz));r7.xyz=nativeValue110.xyz;
vec4 nativeValue111=fma(-((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy),(C_cb9[int(floatBitsToInt(r0).w)+32]).zxyz,-((r7).xyzx));r7.xyz=nativeValue111.xyz;
vec4 nativeValue112=vec4(dot((-((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx)).xyz,((C_cb9[int(floatBitsToInt(r0).w)+32]).xyzx).xyz));r0.z=nativeValue112.z;
vec4 nativeValue113=-((r0).zzzz);r8.w=nativeValue113.w;
vec4 nativeValue114=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(C_cb9[int(floatBitsToInt(r0).w)+32]).xyzx,(r7).xyzx);r8.xyz=nativeValue114.xyz;
vec4 nativeValue115=(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x3f800000u)))*((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzw);r7.xyzw=nativeValue115.xyzw;
vec4 nativeValue116=fma((C_cb9[int(floatBitsToInt(r0).w)+32]).wwww,(r7).xyzw,(r8).xyzw);r7.xyzw=nativeValue116.xyzw;
vec4 nativeValue117=((r3).wyzw)*((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy);r8.xyz=nativeValue117.xyz;
vec4 nativeValue118=fma((r3).zwyz,(C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz,-((r8).xyzx));r8.xyz=nativeValue118.xyz;
vec4 nativeValue119=vec4(dot(((r3).yzwy).xyz,((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx).xyz));r0.z=nativeValue119.z;
vec4 nativeValue120=-((r0).zzzz);r8.w=nativeValue120.w;
vec4 nativeValue121=((r3).yzwy)*((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww);r9.xyz=nativeValue121.xyz;
vec4 nativeValue122=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r9.w=nativeValue122.w;
vec4 nativeValue123=((r8).xyzw)+((r9).xyzw);r8.xyzw=nativeValue123.xyzw;
vec4 nativeValue124=((r8).yyzx)*(-((C_cb9[int(floatBitsToInt(r0).y)+32]).zzxy));r3.yzw=nativeValue124.yzw;
vec4 nativeValue125=fma(-((C_cb9[int(floatBitsToInt(r0).y)+32]).yyzx),(r8).zzxy,-((r3).yyzw));r3.yzw=nativeValue125.yzw;
vec4 nativeValue126=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r8).xxyz,(r3).yyzw);r3.yzw=nativeValue126.yzw;
vec4 nativeValue127=fma((r8).wwww,-((C_cb9[int(floatBitsToInt(r0).y)+32]).xxyz),(r3).yyzw);r0.yzw=nativeValue127.yzw;
vec4 nativeValue128=((r0).yyzw)+(-((r6).xxyz));r0.yzw=nativeValue128.yzw;
vec4 nativeValue129=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r5.xw=nativeValue129.xw;
vec4 nativeValue130=((r5).zzwy)*(-((r7).yyzx));r3.yzw=nativeValue130.yzw;
vec4 nativeValue131=fma((r5).yzwy,-((r7).zxyz),-((r3).yzwy));r6.xyz=nativeValue131.xyz;
vec4 nativeValue132=vec4(dot(((r5).yzyy).xy,(-((r7).yzyy)).xy));r3.y=nativeValue132.y;
vec4 nativeValue133=-((r3).yyyy);r6.w=nativeValue133.w;
vec4 nativeValue134=fma((r7).wwww,(r5).xyzw,(r6).xyzw);r5.xyzw=nativeValue134.xyzw;
vec4 nativeValue135=((r5).yyzx)*((r7).zzxy);r3.yzw=nativeValue135.yzw;
vec4 nativeValue136=fma((r7).yyzx,(r5).zzxy,-((r3).yyzw));r3.yzw=nativeValue136.yzw;
vec4 nativeValue137=fma((r7).wwww,(r5).xxyz,(r3).yyzw);r3.yzw=nativeValue137.yzw;
vec4 nativeValue138=fma((r5).wwww,(r7).xxyz,(r3).yyzw);r3.yzw=nativeValue138.yzw;
vec4 nativeValue139=((r0).yzwy)+((r3).yzwy);r5.xyz=nativeValue139.xyz;
vec4 nativeValue140=((r2).zzxy)*(-((r7).yyzx));r0.yzw=nativeValue140.yzw;
vec4 nativeValue141=fma((r2).yzxy,-((r7).zxyz),-((r0).yzwy));r6.xyz=nativeValue141.xyz;
vec4 nativeValue142=vec4(dot(((r2).xyzx).xyz,(-((r7).xyzx)).xyz));r0.y=nativeValue142.y;
vec4 nativeValue143=-((r0).yyyy);r6.w=nativeValue143.w;
vec4 nativeValue144=((r2).xyzx)*((r7).wwww);r8.xyz=nativeValue144.xyz;
vec4 nativeValue145=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r8.w=nativeValue145.w;
vec4 nativeValue146=((r6).xyzw)+((r8).xyzw);r6.xyzw=nativeValue146.xyzw;
vec4 nativeValue147=((r6).yyzx)*((r7).zzxy);r0.yzw=nativeValue147.yzw;
vec4 nativeValue148=fma((r7).yyzx,(r6).zzxy,-((r0).yyzw));r0.yzw=nativeValue148.yzw;
vec4 nativeValue149=fma((r7).wwww,(r6).xxyz,(r0).yyzw);r0.yzw=nativeValue149.yzw;
vec4 nativeValue150=fma((r6).wwww,(r7).xyzx,(r0).yzwy);r6.xyz=nativeValue150.xyz;
vec4 nativeValue151=uintBitsToFloat((floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx))<<(floatBitsToUint(uintBitsToFloat(uvec4(0x00000002u,0x00000002u,0x00000002u,0x00000002u)))&uvec4(31u)));r0.y=nativeValue151.y;
vec4 nativeValue152=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint((r0).xxxx)));r0.x=nativeValue152.x;
vec4 nativeValue153=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r6.w=nativeValue153.w;
uint nativeUavAddress154=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress154<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress154]=(r6).xyzw;
vec4 nativeValue155=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000001u,0x00000002u,0x00000003u)))));r0.yzw=nativeValue155.yzw;
vec4 nativeValue156=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r5.w=nativeValue156.w;
uint nativeUavAddress157=(floatBitsToUint((r0).yyyy)).x;
if(nativeUavAddress157<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress157]=(r5).xyzw;
vec4 nativeValue158=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.x=nativeValue158.x;
uint nativeUavAddress159=(floatBitsToUint((r0).zzzz)).x;
if(nativeUavAddress159<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress159]=(r1).xyzw;
vec4 nativeValue160=(r3).xxxx;r4.x=nativeValue160.x;
vec4 nativeValue161=(r2).wwww;r4.y=nativeValue161.y;
vec4 nativeValue162=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r4.w=nativeValue162.w;
uint nativeUavAddress163=(floatBitsToUint((r0).wwww)).x;
if(nativeUavAddress163<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress163]=(r4).xyzw;
}
return;
}

void main(){d2SourceCompute();}
