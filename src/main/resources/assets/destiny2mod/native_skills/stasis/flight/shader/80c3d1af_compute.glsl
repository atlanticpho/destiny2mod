#version 430
layout(local_size_x=64,local_size_y=1,local_size_z=1)in;
uniform vec4 C_cb0[92];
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
vec4 r0,r1,r2,r3,r4,r5,r6,r7;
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
vec4 nativeValue10=((r1).wwww)+((C_cb0[21]).xxxx);r0.z=nativeValue10.z;
vec4 nativeValue11=uintBitsToFloat(sourceFtou((r0).zzzz));r0.z=nativeValue11.z;
vec4 nativeValue12=uintBitsToFloat((floatBitsToUint((r0).zzzz))^(floatBitsToUint(uintBitsToFloat(uvec4(0x0000003du,0x0000003du,0x0000003du,0x0000003du)))));r0.w=nativeValue12.w;
vec4 nativeValue13=uintBitsToFloat((floatBitsToUint((r0).zzzz))>>(floatBitsToUint(uintBitsToFloat(uvec4(0x00000010u,0x00000010u,0x00000010u,0x00000010u)))&uvec4(31u)));r0.z=nativeValue13.z;
vec4 nativeValue14=uintBitsToFloat((floatBitsToUint((r0).zzzz))^(floatBitsToUint((r0).wwww)));r0.z=nativeValue14.z;
vec4 nativeValue15=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x00000009u,0x00000009u,0x00000009u,0x00000009u))));r0.z=nativeValue15.z;
vec4 nativeValue16=uintBitsToFloat((floatBitsToUint((r0).zzzz))>>(floatBitsToUint(uintBitsToFloat(uvec4(0x00000004u,0x00000004u,0x00000004u,0x00000004u)))&uvec4(31u)));r0.w=nativeValue16.w;
vec4 nativeValue17=uintBitsToFloat((floatBitsToUint((r0).wwww))^(floatBitsToUint((r0).zzzz)));r0.z=nativeValue17.z;
vec4 nativeValue18=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x27d4eb2du,0x27d4eb2du,0x27d4eb2du,0x27d4eb2du))));r0.z=nativeValue18.z;
vec4 nativeValue19=uintBitsToFloat((floatBitsToUint((r0).zzzz))>>(floatBitsToUint(uintBitsToFloat(uvec4(0x0000000fu,0x0000000fu,0x0000000fu,0x0000000fu)))&uvec4(31u)));r0.w=nativeValue19.w;
vec4 nativeValue20=uintBitsToFloat((floatBitsToUint((r0).wwww))^(floatBitsToUint((r0).zzzz)));r0.z=nativeValue20.z;
vec4 nativeValue21=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue21.z;
vec4 nativeValue22=vec4(floatBitsToUint((r0).zzzz));r0.w=nativeValue22.w;
vec4 nativeValue23=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue23.z;
vec4 nativeValue24=vec4(floatBitsToUint((r0).zzzz));r2.x=nativeValue24.x;
vec4 nativeValue25=((r2).xxxx)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r2.y=nativeValue25.y;
vec4 nativeValue26=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue26.z;
vec4 nativeValue27=vec4(floatBitsToUint((r0).zzzz));r3.x=nativeValue27.x;
vec4 nativeValue28=((r3).xxxx)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r2.z=nativeValue28.z;
vec4 nativeValue29=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue29.z;
vec4 nativeValue30=vec4(floatBitsToUint((r0).zzzz));r3.x=nativeValue30.x;
vec4 nativeValue31=((r3).xxxx)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r2.w=nativeValue31.w;
vec4 nativeValue32=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue32.z;
vec4 nativeValue33=vec4(floatBitsToUint((r0).zzzz));r3.x=nativeValue33.x;
vec4 nativeValue34=((r3).xxxx)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r3.x=nativeValue34.x;
vec4 nativeValue35=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue35.z;
vec4 nativeValue36=vec4(floatBitsToUint((r0).zzzz));r4.x=nativeValue36.x;
vec4 nativeValue37=((r4).xxxx)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r3.y=nativeValue37.y;
vec4 nativeValue38=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue38.z;
vec4 nativeValue39=vec4(floatBitsToUint((r0).zzzz));r4.x=nativeValue39.x;
vec4 nativeValue40=((r4).xxxx)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r3.z=nativeValue40.z;
vec4 nativeValue41=((r0).wwww)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r2.x=nativeValue41.x;
vec4 nativeValue42=fma((r0).wwww,uintBitsToFloat(uvec4(0x2db35760u,0x31c9efb5u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0xc1ab0ce9u,0x00000000u,0x00000000u)));r4.xy=nativeValue42.xy;
vec4 nativeValue43=uintBitsToFloat(uvec4(greaterThanEqual((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x4f59999au,0x4f62fcadu,0x4f800000u))))*0xffffffffu);r5.xyzw=nativeValue43.xyzw;
vec4 nativeValue44=uintBitsToFloat((floatBitsToUint((r5).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r5.xyzw=nativeValue44.xyzw;
vec4 nativeValue45=((r5).yzwy)+((r5).xyzx);r5.xyz=nativeValue45.xyz;
vec4 nativeValue46=((r5).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r5.xyz=nativeValue46.xyz;
vec4 nativeValue47=((r5).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r5.xyz=nativeValue47.xyz;
vec4 nativeValue48=fract((r5).xyzx);r5.xyz=nativeValue48.xyz;
vec4 nativeValue49=((r4).xyxx)*((r5).xyxx);r4.xy=nativeValue49.xy;
vec4 nativeValue50=((r4).xyxx)+((r4).xyxx);r4.xy=nativeValue50.xy;
vec4 nativeValue51=((r4).yyyy)+((r4).xxxx);r0.w=nativeValue51.w;
vec4 nativeValue52=sourceSat(fma((r5).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r0).wwww));r0.w=nativeValue52.w;
vec4 nativeValue53=fma((r0).wwww,uintBitsToFloat(uvec4(0xc0000000u,0xc0000000u,0xc0000000u,0xc0000000u)),uintBitsToFloat(uvec4(0xc29c0000u,0xc29c0000u,0xc29c0000u,0xc29c0000u)));r0.w=nativeValue53.w;
vec4 nativeValue54=sourceSat((uintBitsToFloat(uvec4(0x3f96969au,0x3f96969au,0x3f96969au,0x3f96969au)))*((C_cb0[4]).xxxx));r4.x=nativeValue54.x;
vec4 nativeValue55=fma((r4).xxxx,uintBitsToFloat(uvec4(0x00000000u,0xbf15b0eeu,0xbfcb71ebu,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0x3f800000u,0x3fcb71ebu,0x00000000u)));r4.yz=nativeValue55.yz;
vec4 nativeValue56=uintBitsToFloat(uvec4(greaterThanEqual((r4).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x3f162fcfu,0x3f800000u,0x00000000u))))*0xffffffffu);r5.xyz=nativeValue56.xyz;
vec4 nativeValue57=uintBitsToFloat((floatBitsToUint((r5).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r5.xyz=nativeValue57.xyz;
vec4 nativeValue58=((r5).yyyz)+((r5).xxxy);r4.xw=nativeValue58.xw;
vec4 nativeValue59=((r4).xxxw)+(uintBitsToFloat(uvec4(0x358637bdu,0x00000000u,0x00000000u,0x358637bdu)));r4.xw=nativeValue59.xw;
vec4 nativeValue60=((r4).xxxw)*(uintBitsToFloat(uvec4(0x3f000000u,0x00000000u,0x00000000u,0x3f000000u)));r4.xw=nativeValue60.xw;
vec4 nativeValue61=fract((r4).xxxw);r4.xw=nativeValue61.xw;
vec4 nativeValue62=((r4).yzyy)*((r4).xwxx);r4.xy=nativeValue62.xy;
vec4 nativeValue63=((r4).xyxx)+((r4).xyxx);r4.xy=nativeValue63.xy;
vec4 nativeValue64=((r4).yyyy)+((r4).xxxx);r4.x=nativeValue64.x;
vec4 nativeValue65=sourceMin((r4).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r4.x=nativeValue65.x;
vec4 nativeValue66=fma((r4).xxxx,uintBitsToFloat(uvec4(0x3f666666u,0x3f666666u,0x3f666666u,0x3f666666u)),uintBitsToFloat(uvec4(0x3dcccccdu,0x3dcccccdu,0x3dcccccdu,0x3dcccccdu)));r4.x=nativeValue66.x;
vec4 nativeValue67=((r0).wwww)*((r4).xxxx);r0.w=nativeValue67.w;
vec4 nativeValue68=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue68.z;
vec4 nativeValue69=vec4(floatBitsToUint((r0).zzzz));r0.z=nativeValue69.z;
vec4 nativeValue70=((r0).zzzw)*(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x30c90fdbu,0x3c8ef998u)));r0.zw=nativeValue70.zw;
vec4 nativeAngle71=(r0).zzzz;
vec4 nativeValue71=sin(nativeAngle71);r4.x=nativeValue71.x;
vec4 nativeValue72=cos(nativeAngle71);r5.x=nativeValue72.x;
vec4 nativeValue73=((r4).xxxx)*((C_cb0[6]).xxxx);r4.y=nativeValue73.y;
vec4 nativeValue74=((r5).xxxx)*((C_cb0[6]).xxxx);r4.z=nativeValue74.z;
vec4 nativeAngle75=(r0).wwww;
vec4 nativeValue75=sin(nativeAngle75);r5.x=nativeValue75.x;
vec4 nativeValue76=cos(nativeAngle75);r6.x=nativeValue76.x;
vec4 nativeValue77=vec4(dot(((r4).yzyy).xy,((r4).yzyy).xy));r0.z=nativeValue77.z;
vec4 nativeValue78=sqrt((r0).zzzz);r0.z=nativeValue78.z;
vec4 nativeValue79=sourceMax((r0).zzzz,uintBitsToFloat(uvec4(0x38d1b717u,0x38d1b717u,0x38d1b717u,0x38d1b717u)));r0.z=nativeValue79.z;
vec4 nativeValue80=((r4).yyyz)/((r0).zzzz);r0.zw=nativeValue80.zw;
vec4 nativeValue81=((r5).xxxx)*((r0).zzwz);r6.yz=nativeValue81.yz;
vec4 nativeValue82=((r6).xyzx)*(uintBitsToFloat(uvec4(0x3c23d70au,0x3c23d70au,0x3c23d70au,0x00000000u)));r5.xyz=nativeValue82.xyz;
vec4 nativeValue83=((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz));r6.xyz=nativeValue83.xyz;
vec4 nativeValue84=fma(-((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy),(C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz,-((r6).xyzx));r6.xyz=nativeValue84.xyz;
vec4 nativeValue85=vec4(dot((-((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx)).xyz,((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx).xyz));r0.z=nativeValue85.z;
vec4 nativeValue86=-((r0).zzzz);r7.w=nativeValue86.w;
vec4 nativeValue87=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx,(r6).xyzx);r7.xyz=nativeValue87.xyz;
vec4 nativeValue88=(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x3f800000u)))*((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzw);r6.xyzw=nativeValue88.xyzw;
vec4 nativeValue89=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r6).xyzw,(r7).xyzw);r6.xyzw=nativeValue89.xyzw;
vec4 nativeValue90=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r4.xw=nativeValue90.xw;
vec4 nativeValue91=((r4).zzwy)*(-((r6).yyzx));r0.yzw=nativeValue91.yzw;
vec4 nativeValue92=fma((r4).yzwy,-((r6).zxyz),-((r0).yzwy));r7.xyz=nativeValue92.xyz;
vec4 nativeValue93=vec4(dot(((r4).yzyy).xy,(-((r6).yzyy)).xy));r0.y=nativeValue93.y;
vec4 nativeValue94=-((r0).yyyy);r7.w=nativeValue94.w;
vec4 nativeValue95=fma((r6).wwww,(r4).xyzw,(r7).xyzw);r4.xyzw=nativeValue95.xyzw;
vec4 nativeValue96=((r4).yyzx)*((r6).zzxy);r0.yzw=nativeValue96.yzw;
vec4 nativeValue97=fma((r6).yyzx,(r4).zzxy,-((r0).yyzw));r0.yzw=nativeValue97.yzw;
vec4 nativeValue98=fma((r6).wwww,(r4).xxyz,(r0).yyzw);r0.yzw=nativeValue98.yzw;
vec4 nativeValue99=fma((r4).wwww,(r6).xyzx,(r0).yzwy);r4.xyz=nativeValue99.xyz;
vec4 nativeValue100=((r5).zzxy)*(-((r6).yyzx));r0.yzw=nativeValue100.yzw;
vec4 nativeValue101=fma((r5).yzxy,-((r6).zxyz),-((r0).yzwy));r7.xyz=nativeValue101.xyz;
vec4 nativeValue102=vec4(dot(((r5).xyzx).xyz,(-((r6).xyzx)).xyz));r0.y=nativeValue102.y;
vec4 nativeValue103=-((r0).yyyy);r7.w=nativeValue103.w;
vec4 nativeValue104=((r5).xyzx)*((r6).wwww);r5.xyz=nativeValue104.xyz;
vec4 nativeValue105=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r5.w=nativeValue105.w;
vec4 nativeValue106=((r5).xyzw)+((r7).xyzw);r5.xyzw=nativeValue106.xyzw;
vec4 nativeValue107=((r5).yyzx)*((r6).zzxy);r0.yzw=nativeValue107.yzw;
vec4 nativeValue108=fma((r6).yyzx,(r5).zzxy,-((r0).yyzw));r0.yzw=nativeValue108.yzw;
vec4 nativeValue109=fma((r6).wwww,(r5).xxyz,(r0).yyzw);r0.yzw=nativeValue109.yzw;
vec4 nativeValue110=fma((r5).wwww,(r6).xyzx,(r0).yzwy);r5.xyz=nativeValue110.xyz;
vec4 nativeValue111=sourceSat((C_cb0[6]).zzzz);r5.w=nativeValue111.w;
vec4 nativeValue112=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000005u,0x00000005u,0x00000005u,0x00000005u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).xxxx));r0.x=nativeValue112.x;
uint nativeUavAddress113=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress113<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress113]=(r5).xyzw;
vec4 nativeValue114=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r5.xyzw=nativeValue114.xyzw;
vec4 nativeValue115=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r4.w=nativeValue115.w;
uint nativeUavAddress116=(floatBitsToUint((r5).xxxx)).x;
if(nativeUavAddress116<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress116]=(r4).xyzw;
vec4 nativeValue117=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.xyz=nativeValue117.xyz;
uint nativeUavAddress118=(floatBitsToUint((r5).yyyy)).x;
if(nativeUavAddress118<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress118]=(r1).xyzw;
uint nativeUavAddress119=(floatBitsToUint((r5).zzzz)).x;
if(nativeUavAddress119<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress119]=(r2).xyzw;
vec4 nativeValue120=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r3.w=nativeValue120.w;
uint nativeUavAddress121=(floatBitsToUint((r5).wwww)).x;
if(nativeUavAddress121<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress121]=(r3).xyzw;
}
return;
}

void main(){d2SourceCompute();}
