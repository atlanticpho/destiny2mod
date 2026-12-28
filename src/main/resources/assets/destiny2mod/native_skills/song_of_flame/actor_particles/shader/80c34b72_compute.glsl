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
vec4 nativeValue5=intBitsToFloat(sourceFtoi((r0).yyyy));r0.y=nativeValue5.y;
vec4 nativeValue6=intBitsToFloat(sourceFtoi((C_cb0[23]).xxxx));r0.z=nativeValue6.z;
vec4 nativeValue7=uintBitsToFloat((floatBitsToUint((r0).zzzz))+(floatBitsToUint((r0).yyyy)));r0.y=nativeValue7.y;
vec4 nativeValue8=(uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)))+((C_cb10[0]).xxxx);r0.z=nativeValue8.z;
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
vec4 nativeValue28=fma((r2).xxxx,uintBitsToFloat(uvec4(0xac3b05fbu,0x2f38d888u,0x31685c50u,0x344af560u)),uintBitsToFloat(uvec4(0x3f24638du,0xbea89f41u,0xc203c918u,0xc5115240u)));r3.xyzw=nativeValue28.xyzw;
vec4 nativeValue29=fma((r2).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x2edecf85u,0x31d0b750u,0x350aee00u)),uintBitsToFloat(uvec4(0x00000000u,0xbd8698bbu,0xc0d901c1u,0xc4312778u)));r4.xyzw=nativeValue29.xyzw;
vec4 nativeValue30=((r2).xxxx)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r5.y=nativeValue30.y;
vec4 nativeValue31=fma((r2).xxxx,uintBitsToFloat(uvec4(0x3184a74au,0x3184a74au,0x3184a74au,0x3184a74au)),uintBitsToFloat(uvec4(0xc1794e94u,0xc1794e94u,0xc1794e94u,0xc1794e94u)));r2.y=nativeValue31.y;
vec4 nativeValue32=((r5).yyyy)*((r5).yyyy);r2.z=nativeValue32.z;
vec4 nativeValue33=fma((r3).xyzw,(r2).zzzz,(r4).xyzw);r3.xyzw=nativeValue33.xyzw;
vec4 nativeValue34=uintBitsToFloat(uvec4(greaterThanEqual((r2).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x4ed55561u,0x4f400000u,0x4f749f51u))))*0xffffffffu);r4.xyzw=nativeValue34.xyzw;
vec4 nativeValue35=uintBitsToFloat((floatBitsToUint((r4).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r4.xyzw=nativeValue35.xyzw;
vec4 nativeValue36=uintBitsToFloat(uvec4(greaterThanEqual((r2).xxxx,uintBitsToFloat(uvec4(0x4f7e93e2u,0x4f7e93e2u,0x4f7e93e2u,0x4f7e93e2u))))*0xffffffffu);r2.x=nativeValue36.x;
vec4 nativeValue37=((r4).yzwy)+((r4).xyzx);r4.xyz=nativeValue37.xyz;
vec4 nativeValue38=((r4).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r4.xyz=nativeValue38.xyz;
vec4 nativeValue39=((r4).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r4.xyz=nativeValue39.xyz;
vec4 nativeValue40=fract((r4).xyzx);r4.xyz=nativeValue40.xyz;
vec4 nativeValue41=((r3).xyzx)*((r4).xyzx);r3.xyz=nativeValue41.xyz;
vec4 nativeValue42=mix(uintBitsToFloat(uvec4(0x350637bdu,0x350637bdu,0x350637bdu,0x350637bdu)),uintBitsToFloat(uvec4(0x3f000008u,0x3f000008u,0x3f000008u,0x3f000008u)),notEqual(floatBitsToUint((r2).xxxx),uvec4(0u)));r2.z=nativeValue42.z;
vec4 nativeValue43=uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u));r2.w=nativeValue43.w;
vec4 nativeValue44=((r3).xyxx)*((r2).wwww);r3.xy=nativeValue44.xy;
vec4 nativeValue45=vec4(dot(((r2).zzzz).xy,((r2).yyyy).xy));r2.y=nativeValue45.y;
vec4 nativeValue46=((r3).yyyy)+((r3).xxxx);r2.z=nativeValue46.z;
vec4 nativeValue47=fma((r2).wwww,(r3).zzzz,(r2).zzzz);r2.z=nativeValue47.z;
vec4 nativeValue48=fma((r3).wwww,(r4).wwww,(r2).zzzz);r2.z=nativeValue48.z;
vec4 nativeValue49=((r2).yyyy)+(uintBitsToFloat(uvec4(0x360637bdu,0x360637bdu,0x360637bdu,0x360637bdu)));r2.y=nativeValue49.y;
vec4 nativeValue50=sourceSat(mix((r2).zzzz,(r2).yyyy,notEqual(floatBitsToUint((r2).xxxx),uvec4(0u))));r2.x=nativeValue50.x;
vec4 nativeValue51=((r2).xxxx)+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r5.x=nativeValue51.x;
vec4 nativeValue52=uintBitsToFloat(floatBitsToUint((r0).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.w=nativeValue52.w;
vec4 nativeValue53=vec4(floatBitsToUint((r0).wwww));r2.x=nativeValue53.x;
vec4 nativeValue54=((r2).xxxx)*(uintBitsToFloat(uvec4(0x30c90fdbu,0x30c90fdbu,0x30c90fdbu,0x30c90fdbu)));r2.x=nativeValue54.x;
vec4 nativeValue55=uintBitsToFloat(floatBitsToUint((r0).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.w=nativeValue55.w;
vec4 nativeValue56=vec4(floatBitsToUint((r0).wwww));r0.w=nativeValue56.w;
vec4 nativeValue57=((r0).wwww)*(uintBitsToFloat(uvec4(0x2eb2b8c7u,0x2eb2b8c7u,0x2eb2b8c7u,0x2eb2b8c7u)));r0.w=nativeValue57.w;
vec4 nativeAngle58=(r0).wwww;
vec4 nativeValue58=sin(nativeAngle58);r3.x=nativeValue58.x;
vec4 nativeValue59=cos(nativeAngle58);r4.x=nativeValue59.x;
vec4 nativeAngle60=(r2).xxxx;
vec4 nativeValue60=sin(nativeAngle60);r2.x=nativeValue60.x;
vec4 nativeValue61=cos(nativeAngle60);r6.x=nativeValue61.x;
vec4 nativeValue62=((r3).xxxx)*((r2).xxxx);r4.y=nativeValue62.y;
vec4 nativeValue63=((r3).xxxx)*((r6).xxxx);r4.z=nativeValue63.z;
vec4 nativeValue64=((r4).xyzx)*(uintBitsToFloat(uvec4(0x38d1b717u,0x38d1b717u,0x38d1b717u,0x00000000u)));r2.xyz=nativeValue64.xyz;
vec4 nativeValue65=((C_cb9[int(floatBitsToInt(r0).z)+0]).zxyz)*((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy);r3.xyz=nativeValue65.xyz;
vec4 nativeValue66=fma((C_cb9[int(floatBitsToInt(r0).z)+0]).yzxy,(C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz,-((r3).xyzx));r3.xyz=nativeValue66.xyz;
vec4 nativeValue67=vec4(dot(((C_cb9[int(floatBitsToInt(r0).z)+0]).xyzx).xyz,((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx).xyz));r0.w=nativeValue67.w;
vec4 nativeValue68=-((r0).wwww);r3.w=nativeValue68.w;
vec4 nativeValue69=(C_cb9[int(floatBitsToInt(r0).z)+0]).xyzx;r4.xyz=nativeValue69.xyz;
vec4 nativeValue70=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r4.w=nativeValue70.w;
vec4 nativeValue71=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r4).xyzw,(r3).xyzw);r3.xyzw=nativeValue71.xyzw;
vec4 nativeValue72=((r3).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz));r4.xyz=nativeValue72.xyz;
vec4 nativeValue73=fma(-((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy),(r3).zxyz,-((r4).xyzx));r4.xyz=nativeValue73.xyz;
vec4 nativeValue74=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r3).xyzx,(r4).xyzx);r3.xyz=nativeValue74.xyz;
vec4 nativeValue75=fma((r3).wwww,-((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx),(r3).xyzx);r3.xyz=nativeValue75.xyz;
vec4 nativeValue76=((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz));r4.xyz=nativeValue76.xyz;
vec4 nativeValue77=fma(-((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy),(C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz,-((r4).xyzx));r4.xyz=nativeValue77.xyz;
vec4 nativeValue78=vec4(dot((-((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx)).xyz,((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx).xyz));r0.w=nativeValue78.w;
vec4 nativeValue79=-((r0).wwww);r6.w=nativeValue79.w;
vec4 nativeValue80=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx,(r4).xyzx);r6.xyz=nativeValue80.xyz;
vec4 nativeValue81=(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x3f800000u)))*((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzw);r4.xyzw=nativeValue81.xyzw;
vec4 nativeValue82=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r4).xyzw,(r6).xyzw);r4.xyzw=nativeValue82.xyzw;
vec4 nativeValue83=((C_cb9[int(floatBitsToInt(r0).y)+0]).zxyz)*((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy);r6.xyz=nativeValue83.xyz;
vec4 nativeValue84=fma((C_cb9[int(floatBitsToInt(r0).y)+0]).yzxy,(C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz,-((r6).xyzx));r6.xyz=nativeValue84.xyz;
vec4 nativeValue85=vec4(dot(((C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx).xyz,((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx).xyz));r0.w=nativeValue85.w;
vec4 nativeValue86=-((r0).wwww);r6.w=nativeValue86.w;
vec4 nativeValue87=(C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx;r7.xyz=nativeValue87.xyz;
vec4 nativeValue88=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r7.w=nativeValue88.w;
vec4 nativeValue89=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r7).xyzw,(r6).xyzw);r6.xyzw=nativeValue89.xyzw;
vec4 nativeValue90=((r6).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz));r7.xyz=nativeValue90.xyz;
vec4 nativeValue91=fma(-((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy),(r6).zxyz,-((r7).xyzx));r7.xyz=nativeValue91.xyz;
vec4 nativeValue92=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r6).xyzx,(r7).xyzx);r6.xyz=nativeValue92.xyz;
vec4 nativeValue93=fma((r6).wwww,-((C_cb9[int(floatBitsToInt(r0).z)+32]).xxyz),(r6).xxyz);r0.yzw=nativeValue93.yzw;
vec4 nativeValue94=((r0).yzwy)+(-((r3).xyzx));r3.xyz=nativeValue94.xyz;
vec4 nativeValue95=((r2).zzxy)*(-((r4).yyzx));r0.yzw=nativeValue95.yzw;
vec4 nativeValue96=fma((r2).yzxy,-((r4).zxyz),-((r0).yzwy));r6.xyz=nativeValue96.xyz;
vec4 nativeValue97=vec4(dot(((r2).xyzx).xyz,(-((r4).xyzx)).xyz));r0.y=nativeValue97.y;
vec4 nativeValue98=-((r0).yyyy);r6.w=nativeValue98.w;
vec4 nativeValue99=((r2).xyzx)*((r4).wwww);r2.xyz=nativeValue99.xyz;
vec4 nativeValue100=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.w=nativeValue100.w;
vec4 nativeValue101=((r2).xyzw)+((r6).xyzw);r2.xyzw=nativeValue101.xyzw;
vec4 nativeValue102=((r2).yyzx)*((r4).zzxy);r0.yzw=nativeValue102.yzw;
vec4 nativeValue103=fma((r4).yyzx,(r2).zzxy,-((r0).yyzw));r0.yzw=nativeValue103.yzw;
vec4 nativeValue104=fma((r4).wwww,(r2).xxyz,(r0).yyzw);r0.yzw=nativeValue104.yzw;
vec4 nativeValue105=fma((r2).wwww,(r4).xyzx,(r0).yzwy);r2.xyz=nativeValue105.xyz;
vec4 nativeValue106=uintBitsToFloat((floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx))<<(floatBitsToUint(uintBitsToFloat(uvec4(0x00000002u,0x00000002u,0x00000002u,0x00000002u)))&uvec4(31u)));r0.y=nativeValue106.y;
vec4 nativeValue107=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint((r0).xxxx)));r0.x=nativeValue107.x;
vec4 nativeValue108=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.w=nativeValue108.w;
uint nativeUavAddress109=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress109<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress109]=(r2).xyzw;
vec4 nativeValue110=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000001u,0x00000002u,0x00000003u)))));r0.yzw=nativeValue110.yzw;
vec4 nativeValue111=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r3.w=nativeValue111.w;
uint nativeUavAddress112=(floatBitsToUint((r0).yyyy)).x;
if(nativeUavAddress112<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress112]=(r3).xyzw;
vec4 nativeValue113=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.xzw=nativeValue113.xzw;
uint nativeUavAddress114=(floatBitsToUint((r0).zzzz)).x;
if(nativeUavAddress114<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress114]=(r1).xyzw;
vec4 nativeValue115=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r5.w=nativeValue115.w;
uint nativeUavAddress116=(floatBitsToUint((r0).wwww)).x;
if(nativeUavAddress116<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress116]=(r5).wwxy;
}
return;
}

void main(){d2SourceCompute();}
