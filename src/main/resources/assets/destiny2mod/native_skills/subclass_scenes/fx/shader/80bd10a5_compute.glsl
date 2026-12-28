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
vec4 r0,r1,r2,r3,r4,r5,r6,r7,r8;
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
vec4 nativeValue24=((r0).wwww)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r2.x=nativeValue24.x;
vec4 nativeValue25=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue25.z;
vec4 nativeValue26=vec4(floatBitsToUint((r0).zzzz));r0.w=nativeValue26.w;
vec4 nativeValue27=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue27.z;
vec4 nativeValue28=vec4(floatBitsToUint((r0).zzzz));r3.x=nativeValue28.x;
vec4 nativeValue29=((r3).xxxx)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r2.z=nativeValue29.z;
vec4 nativeValue30=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue30.z;
vec4 nativeValue31=vec4(floatBitsToUint((r0).zzzz));r3.x=nativeValue31.x;
vec4 nativeValue32=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue32.z;
vec4 nativeValue33=vec4(floatBitsToUint((r0).zzzz));r3.y=nativeValue33.y;
vec4 nativeValue34=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue34.z;
vec4 nativeValue35=vec4(floatBitsToUint((r0).zzzz));r3.z=nativeValue35.z;
vec4 nativeValue36=((r3).yzyy)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x00000000u,0x00000000u)));r4.xy=nativeValue36.xy;
vec4 nativeValue37=((r3).xxxx)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r2.w=nativeValue37.w;
vec4 nativeValue38=fma((r3).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x2eb78727u,0x304cc611u)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0xc00cc615u)));r3.zw=nativeValue38.zw;
vec4 nativeValue39=uintBitsToFloat(uvec4(greaterThanEqual((r3).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x4f463194u,0x4f800000u,0x00000000u))))*0xffffffffu);r5.xyz=nativeValue39.xyz;
vec4 nativeValue40=uintBitsToFloat((floatBitsToUint((r5).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r5.xyz=nativeValue40.xyz;
vec4 nativeValue41=((r5).yzyy)+((r5).xyxx);r5.xy=nativeValue41.xy;
vec4 nativeValue42=((r5).xyxx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x00000000u,0x00000000u)));r5.xy=nativeValue42.xy;
vec4 nativeValue43=((r5).xyxx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x00000000u,0x00000000u)));r5.xy=nativeValue43.xy;
vec4 nativeValue44=fract((r5).xyxx);r5.xy=nativeValue44.xy;
vec4 nativeValue45=((r3).zzwz)*((r5).xxyx);r3.xz=nativeValue45.xz;
vec4 nativeValue46=((r3).xxzx)*(uintBitsToFloat(uvec4(0x40000000u,0x00000000u,0x40000000u,0x00000000u)));r3.xz=nativeValue46.xz;
vec4 nativeValue47=((r3).zzzz)+((r3).xxxx);r3.x=nativeValue47.x;
vec4 nativeValue48=sourceSat(((r3).xxxx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu))));r3.x=nativeValue48.x;
vec4 nativeValue49=fma((r3).xxxx,uintBitsToFloat(uvec4(0x3e4cccceu,0x3e4cccceu,0x3e4cccceu,0x3e4cccceu)),uintBitsToFloat(uvec4(0x3dcccccdu,0x3dcccccdu,0x3dcccccdu,0x3dcccccdu)));r3.x=nativeValue49.x;
vec4 nativeValue50=((r0).wwww)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r2.y=nativeValue50.y;
vec4 nativeValue51=fma((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x2efd7a9au,0x30347c13u)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0xbfe8f827u)));r3.zw=nativeValue51.zw;
vec4 nativeValue52=uintBitsToFloat(uvec4(greaterThanEqual((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x4f48676au,0x4f800000u,0x00000000u))))*0xffffffffu);r5.xyz=nativeValue52.xyz;
vec4 nativeValue53=uintBitsToFloat((floatBitsToUint((r5).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r5.xyz=nativeValue53.xyz;
vec4 nativeValue54=((r5).yzyy)+((r5).xyxx);r5.xy=nativeValue54.xy;
vec4 nativeValue55=((r5).xyxx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x00000000u,0x00000000u)));r5.xy=nativeValue55.xy;
vec4 nativeValue56=((r5).xyxx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x00000000u,0x00000000u)));r5.xy=nativeValue56.xy;
vec4 nativeValue57=fract((r5).xyxx);r5.xy=nativeValue57.xy;
vec4 nativeValue58=((r3).zzzw)*((r5).xxxy);r3.zw=nativeValue58.zw;
vec4 nativeValue59=((r3).zzzw)*(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x40000000u,0x40000000u)));r3.zw=nativeValue59.zw;
vec4 nativeValue60=((r3).wwww)+((r3).zzzz);r0.w=nativeValue60.w;
vec4 nativeValue61=sourceSat(((r0).wwww)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu))));r0.w=nativeValue61.w;
vec4 nativeValue62=fma((r0).wwww,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),uintBitsToFloat(uvec4(0x40400000u,0x40400000u,0x40400000u,0x40400000u)));r1.w=nativeValue62.w;
vec4 nativeValue63=(uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)))+((C_cb10[0]).xxxx);r0.w=nativeValue63.w;
vec4 nativeValue64=intBitsToFloat(sourceFtoi((r0).wwww));r0.w=nativeValue64.w;
vec4 nativeValue65=fma((r3).yyyy,uintBitsToFloat(uvec4(0xae44a490u,0xb036f55eu,0xae9f455au,0x00000000u)),uintBitsToFloat(uvec4(0x3f800000u,0x3fff91f7u,0x3e9f455au,0x00000000u)));r5.xyz=nativeValue65.xyz;
vec4 nativeValue66=uintBitsToFloat(uvec4(greaterThanEqual((r3).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x4ebf5a75u,0x4f295fabu,0x4f800000u))))*0xffffffffu);r6.xyzw=nativeValue66.xyzw;
vec4 nativeValue67=uintBitsToFloat((floatBitsToUint((r6).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r6.xyzw=nativeValue67.xyzw;
vec4 nativeValue68=((r6).yyzw)+((r6).xxyz);r3.yzw=nativeValue68.yzw;
vec4 nativeValue69=((r3).yyzw)+(uintBitsToFloat(uvec4(0x00000000u,0x358637bdu,0x358637bdu,0x358637bdu)));r3.yzw=nativeValue69.yzw;
vec4 nativeValue70=((r3).yyzw)*(uintBitsToFloat(uvec4(0x00000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r3.yzw=nativeValue70.yzw;
vec4 nativeValue71=fract((r3).yyzw);r3.yzw=nativeValue71.yzw;
vec4 nativeValue72=((r5).xxyz)*((r3).yyzw);r3.yzw=nativeValue72.yzw;
vec4 nativeValue73=((r3).yyzy)+((r3).yyzy);r3.yz=nativeValue73.yz;
vec4 nativeValue74=((r3).zzzz)+((r3).yyyy);r3.y=nativeValue74.y;
vec4 nativeValue75=sourceSat(fma((r3).wwww,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r3).yyyy));r3.y=nativeValue75.y;
vec4 nativeValue76=fma((r3).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3db851ecu,0x3f000000u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0xbd23d70au,0xbe99999au,0x00000000u)));r3.yzw=nativeValue76.yzw;
vec4 nativeValue77=((r3).wyzw)*(-((C_cb9[int(floatBitsToInt(r0).w)+32]).yzxy));r5.xyz=nativeValue77.xyz;
vec4 nativeValue78=fma((r3).zwyz,-((C_cb9[int(floatBitsToInt(r0).w)+32]).zxyz),-((r5).xyzx));r5.xyz=nativeValue78.xyz;
vec4 nativeValue79=vec4(dot(((r3).yzyy).xy,(-((C_cb9[int(floatBitsToInt(r0).w)+32]).xyxx)).xy));r6.x=nativeValue79.x;
vec4 nativeValue80=-((r6).xxxx);r5.w=nativeValue80.w;
vec4 nativeValue81=((r3).yzwy)*((C_cb9[int(floatBitsToInt(r0).w)+32]).wwww);r6.xyz=nativeValue81.xyz;
vec4 nativeValue82=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r6.w=nativeValue82.w;
vec4 nativeValue83=((r5).xyzw)+((r6).xyzw);r5.xyzw=nativeValue83.xyzw;
vec4 nativeValue84=((r5).yyzx)*((C_cb9[int(floatBitsToInt(r0).w)+32]).zzxy);r3.yzw=nativeValue84.yzw;
vec4 nativeValue85=fma((C_cb9[int(floatBitsToInt(r0).w)+32]).yyzx,(r5).zzxy,-((r3).yyzw));r3.yzw=nativeValue85.yzw;
vec4 nativeValue86=fma((C_cb9[int(floatBitsToInt(r0).w)+32]).wwww,(r5).xxyz,(r3).yyzw);r3.yzw=nativeValue86.yzw;
vec4 nativeValue87=fma((r5).wwww,(C_cb9[int(floatBitsToInt(r0).w)+32]).xxyz,(r3).yyzw);r3.yzw=nativeValue87.yzw;
vec4 nativeValue88=((r3).yyzw)+((C_cb9[int(floatBitsToInt(r0).w)+0]).xxyz);r3.yzw=nativeValue88.yzw;
vec4 nativeValue89=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue89.z;
vec4 nativeValue90=vec4(floatBitsToUint((r0).zzzz));r5.x=nativeValue90.x;
vec4 nativeValue91=fma((r5).xxxx,uintBitsToFloat(uvec4(0x30000000u,0x30000000u,0x30000000u,0x30000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r5.x=nativeValue91.x;
vec4 nativeValue92=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue92.z;
vec4 nativeValue93=vec4(floatBitsToUint((r0).zzzz));r5.w=nativeValue93.w;
vec4 nativeValue94=fma((r5).wwww,uintBitsToFloat(uvec4(0x30000000u,0x30000000u,0x30000000u,0x30000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r5.y=nativeValue94.y;
vec4 nativeValue95=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue95.z;
vec4 nativeValue96=vec4(floatBitsToUint((r0).zzzz));r0.z=nativeValue96.z;
vec4 nativeValue97=fma((r0).zzzz,uintBitsToFloat(uvec4(0x30000000u,0x30000000u,0x30000000u,0x30000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r5.z=nativeValue97.z;
vec4 nativeValue98=((r3).xxxx)*((r5).xyzx);r5.xyz=nativeValue98.xyz;
vec4 nativeValue99=((r5).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r5.xyz=nativeValue99.xyz;
vec4 nativeValue100=((C_cb9[int(floatBitsToInt(r0).y)+0]).zxyz)*((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy);r6.xyz=nativeValue100.xyz;
vec4 nativeValue101=fma((C_cb9[int(floatBitsToInt(r0).y)+0]).yzxy,(C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz,-((r6).xyzx));r6.xyz=nativeValue101.xyz;
vec4 nativeValue102=vec4(dot(((C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx).xyz,((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx).xyz));r0.z=nativeValue102.z;
vec4 nativeValue103=-((r0).zzzz);r6.w=nativeValue103.w;
vec4 nativeValue104=(C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx;r7.xyz=nativeValue104.xyz;
vec4 nativeValue105=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r7.w=nativeValue105.w;
vec4 nativeValue106=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r7).xyzw,(r6).xyzw);r6.xyzw=nativeValue106.xyzw;
vec4 nativeValue107=((r6).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz));r7.xyz=nativeValue107.xyz;
vec4 nativeValue108=fma(-((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy),(r6).zxyz,-((r7).xyzx));r7.xyz=nativeValue108.xyz;
vec4 nativeValue109=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r6).xyzx,(r7).xyzx);r6.xyz=nativeValue109.xyz;
vec4 nativeValue110=fma((r6).wwww,-((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx),(r6).xyzx);r6.xyz=nativeValue110.xyz;
vec4 nativeValue111=((C_cb9[int(floatBitsToInt(r0).w)+32]).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz));r7.xyz=nativeValue111.xyz;
vec4 nativeValue112=fma(-((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy),(C_cb9[int(floatBitsToInt(r0).w)+32]).zxyz,-((r7).xyzx));r7.xyz=nativeValue112.xyz;
vec4 nativeValue113=vec4(dot((-((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx)).xyz,((C_cb9[int(floatBitsToInt(r0).w)+32]).xyzx).xyz));r0.z=nativeValue113.z;
vec4 nativeValue114=-((r0).zzzz);r8.w=nativeValue114.w;
vec4 nativeValue115=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(C_cb9[int(floatBitsToInt(r0).w)+32]).xyzx,(r7).xyzx);r8.xyz=nativeValue115.xyz;
vec4 nativeValue116=(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x3f800000u)))*((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzw);r7.xyzw=nativeValue116.xyzw;
vec4 nativeValue117=fma((C_cb9[int(floatBitsToInt(r0).w)+32]).wwww,(r7).xyzw,(r8).xyzw);r7.xyzw=nativeValue117.xyzw;
vec4 nativeValue118=((r3).wyzw)*((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy);r8.xyz=nativeValue118.xyz;
vec4 nativeValue119=fma((r3).zwyz,(C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz,-((r8).xyzx));r8.xyz=nativeValue119.xyz;
vec4 nativeValue120=vec4(dot(((r3).yzwy).xyz,((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx).xyz));r0.z=nativeValue120.z;
vec4 nativeValue121=-((r0).zzzz);r8.w=nativeValue121.w;
vec4 nativeValue122=((r3).yzwy)*((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww);r3.xyz=nativeValue122.xyz;
vec4 nativeValue123=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r3.w=nativeValue123.w;
vec4 nativeValue124=((r3).xyzw)+((r8).xyzw);r3.xyzw=nativeValue124.xyzw;
vec4 nativeValue125=((r3).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz));r8.xyz=nativeValue125.xyz;
vec4 nativeValue126=fma(-((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy),(r3).zxyz,-((r8).xyzx));r8.xyz=nativeValue126.xyz;
vec4 nativeValue127=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r3).xyzx,(r8).xyzx);r3.xyz=nativeValue127.xyz;
vec4 nativeValue128=fma((r3).wwww,-((C_cb9[int(floatBitsToInt(r0).y)+32]).xxyz),(r3).xxyz);r0.yzw=nativeValue128.yzw;
vec4 nativeValue129=((r0).yyzw)+(-((r6).xxyz));r0.yzw=nativeValue129.yzw;
vec4 nativeValue130=((r5).zxyz)*(-((r7).yzxy));r3.xyz=nativeValue130.xyz;
vec4 nativeValue131=fma((r5).yzxy,-((r7).zxyz),-((r3).xyzx));r3.xyz=nativeValue131.xyz;
vec4 nativeValue132=vec4(dot(((r5).xyzx).xyz,(-((r7).xyzx)).xyz));r5.w=nativeValue132.w;
vec4 nativeValue133=-((r5).wwww);r3.w=nativeValue133.w;
vec4 nativeValue134=((r5).xyzx)*((r7).wwww);r5.xyz=nativeValue134.xyz;
vec4 nativeValue135=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r5.w=nativeValue135.w;
vec4 nativeValue136=((r3).xyzw)+((r5).xyzw);r3.xyzw=nativeValue136.xyzw;
vec4 nativeValue137=((r3).yzxy)*((r7).zxyz);r5.xyz=nativeValue137.xyz;
vec4 nativeValue138=fma((r7).yzxy,(r3).zxyz,-((r5).xyzx));r5.xyz=nativeValue138.xyz;
vec4 nativeValue139=fma((r7).wwww,(r3).xyzx,(r5).xyzx);r3.xyz=nativeValue139.xyz;
vec4 nativeValue140=fma((r3).wwww,(r7).xyzx,(r3).xyzx);r3.xyz=nativeValue140.xyz;
vec4 nativeValue141=((r0).yzwy)+((r3).xyzx);r3.xyz=nativeValue141.xyz;
vec4 nativeValue142=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000005u,0x00000005u,0x00000005u,0x00000005u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).xxxx));r0.x=nativeValue142.x;
uint nativeUavAddress143=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress143<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress143]=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));
vec4 nativeValue144=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r5.xyzw=nativeValue144.xyzw;
vec4 nativeValue145=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r3.w=nativeValue145.w;
uint nativeUavAddress146=(floatBitsToUint((r5).xxxx)).x;
if(nativeUavAddress146<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress146]=(r3).xyzw;
vec4 nativeValue147=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.xz=nativeValue147.xz;
uint nativeUavAddress148=(floatBitsToUint((r5).yyyy)).x;
if(nativeUavAddress148<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress148]=(r1).xyzw;
uint nativeUavAddress149=(floatBitsToUint((r5).zzzz)).x;
if(nativeUavAddress149<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress149]=(r2).xyzw;
vec4 nativeValue150=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r4.zw=nativeValue150.zw;
uint nativeUavAddress151=(floatBitsToUint((r5).wwww)).x;
if(nativeUavAddress151<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress151]=(r4).xyzw;
}
return;
}

void main(){d2SourceCompute();}
