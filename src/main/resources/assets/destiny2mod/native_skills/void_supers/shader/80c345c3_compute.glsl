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
vec4 nativeValue24=((r0).wwww)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r1.w=nativeValue24.w;
vec4 nativeValue25=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue25.z;
vec4 nativeValue26=vec4(floatBitsToUint((r0).zzzz));r0.w=nativeValue26.w;
vec4 nativeValue27=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue27.z;
vec4 nativeValue28=vec4(floatBitsToUint((r0).zzzz));r2.x=nativeValue28.x;
vec4 nativeValue29=((r2).xxxx)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r3.y=nativeValue29.y;
vec4 nativeValue30=fma((r2).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x302aaaacu,0x2e7c9de0u,0x308db6dfu)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3eb9da9du,0xc05b6dbdu)));r2.yzw=nativeValue30.yzw;
vec4 nativeValue31=uintBitsToFloat(uvec4(greaterThanEqual((r2).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x4e19999au,0x4f681b54u,0x4f800000u))))*0xffffffffu);r4.xyzw=nativeValue31.xyzw;
vec4 nativeValue32=uintBitsToFloat((floatBitsToUint((r4).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r4.xyzw=nativeValue32.xyzw;
vec4 nativeValue33=((r4).yzwy)+((r4).xyzx);r4.xyz=nativeValue33.xyz;
vec4 nativeValue34=((r4).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r4.xyz=nativeValue34.xyz;
vec4 nativeValue35=((r4).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r4.xyz=nativeValue35.xyz;
vec4 nativeValue36=fract((r4).xyzx);r4.xyz=nativeValue36.xyz;
vec4 nativeValue37=((r2).yzwy)*((r4).xyzx);r2.xyz=nativeValue37.xyz;
vec4 nativeValue38=((r2).xyxx)+((r2).xyxx);r2.xy=nativeValue38.xy;
vec4 nativeValue39=((r2).yyyy)+((r2).xxxx);r2.x=nativeValue39.x;
vec4 nativeValue40=sourceSat(fma((r2).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r2).xxxx));r2.x=nativeValue40.x;
vec4 nativeValue41=fma((r2).xxxx,uintBitsToFloat(uvec4(0x409ccccdu,0x409ccccdu,0x409ccccdu,0x409ccccdu)),uintBitsToFloat(uvec4(0x3dcccccdu,0x3dcccccdu,0x3dcccccdu,0x3dcccccdu)));r2.x=nativeValue41.x;
vec4 nativeValue42=((r0).wwww)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r3.x=nativeValue42.x;
vec4 nativeValue43=fma((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x2febebeau,0x2f10cee6u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3ede6235u,0x00000000u)));r2.yz=nativeValue43.yz;
vec4 nativeValue44=uintBitsToFloat(uvec4(greaterThanEqual((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x4eae147bu,0x4f800000u,0x00000000u))))*0xffffffffu);r4.xyz=nativeValue44.xyz;
vec4 nativeValue45=uintBitsToFloat((floatBitsToUint((r4).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r4.xyz=nativeValue45.xyz;
vec4 nativeValue46=((r4).yzyy)+((r4).xyxx);r4.xy=nativeValue46.xy;
vec4 nativeValue47=((r4).xyxx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x00000000u,0x00000000u)));r4.xy=nativeValue47.xy;
vec4 nativeValue48=((r4).xyxx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x00000000u,0x00000000u)));r4.xy=nativeValue48.xy;
vec4 nativeValue49=fract((r4).xyxx);r4.xy=nativeValue49.xy;
vec4 nativeValue50=((r2).yyzy)*((r4).xxyx);r2.yz=nativeValue50.yz;
vec4 nativeValue51=((r2).yyzy)*(uintBitsToFloat(uvec4(0x00000000u,0x40000000u,0x40000000u,0x00000000u)));r2.yz=nativeValue51.yz;
vec4 nativeValue52=((r2).zzzz)+((r2).yyyy);r2.y=nativeValue52.y;
vec4 nativeValue53=((r2).yyyy)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu)));r2.y=nativeValue53.y;
vec4 nativeValue54=sourceMin((r2).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r2.y=nativeValue54.y;
vec4 nativeValue55=fma((r2).yyyy,uintBitsToFloat(uvec4(0xc2f00000u,0xc2f00000u,0xc2f00000u,0xc2f00000u)),uintBitsToFloat(uvec4(0x42f00000u,0x42f00000u,0x42f00000u,0x42f00000u)));r2.y=nativeValue55.y;
vec4 nativeValue56=fma((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x309b3333u,0x2f127d24u)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x3edb05b8u)));r2.zw=nativeValue56.zw;
vec4 nativeValue57=uintBitsToFloat(uvec4(greaterThanEqual((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x4dcccccdu,0x4f800000u,0x00000000u))))*0xffffffffu);r4.xyz=nativeValue57.xyz;
vec4 nativeValue58=uintBitsToFloat((floatBitsToUint((r4).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r4.xyz=nativeValue58.xyz;
vec4 nativeValue59=((r4).yzyy)+((r4).xyxx);r4.xy=nativeValue59.xy;
vec4 nativeValue60=((r4).xyxx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x00000000u,0x00000000u)));r4.xy=nativeValue60.xy;
vec4 nativeValue61=((r4).xyxx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x00000000u,0x00000000u)));r4.xy=nativeValue61.xy;
vec4 nativeValue62=fract((r4).xyxx);r4.xy=nativeValue62.xy;
vec4 nativeValue63=((r2).zzzw)*((r4).xxxy);r2.zw=nativeValue63.zw;
vec4 nativeValue64=((r2).yyzw)*(uintBitsToFloat(uvec4(0x00000000u,0x3c8ef998u,0x40000000u,0x40000000u)));r2.yzw=nativeValue64.yzw;
vec4 nativeValue65=((r2).wwww)+((r2).zzzz);r0.w=nativeValue65.w;
vec4 nativeValue66=((r0).wwww)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu)));r0.w=nativeValue66.w;
vec4 nativeValue67=sourceMin((r0).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.w=nativeValue67.w;
vec4 nativeValue68=fma((r0).wwww,uintBitsToFloat(uvec4(0xbfc00000u,0xbfc00000u,0xbfc00000u,0xbfc00000u)),uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)));r1.z=nativeValue68.z;
vec4 nativeValue69=(uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)))+((C_cb10[0]).xxxx);r0.w=nativeValue69.w;
vec4 nativeValue70=intBitsToFloat(sourceFtoi((r0).wwww));r0.w=nativeValue70.w;
vec4 nativeValue71=((C_cb9[int(floatBitsToInt(r0).w)+32]).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).w)+32]).zxyz));r4.xyz=nativeValue71.xyz;
vec4 nativeValue72=fma(-((C_cb9[int(floatBitsToInt(r0).w)+32]).yzxy),(C_cb9[int(floatBitsToInt(r0).w)+32]).zxyz,-((r4).xyzx));r4.xyz=nativeValue72.xyz;
vec4 nativeValue73=vec4(dot((-((C_cb9[int(floatBitsToInt(r0).w)+32]).xyzx)).xyz,((C_cb9[int(floatBitsToInt(r0).w)+32]).xyzx).xyz));r2.z=nativeValue73.z;
vec4 nativeValue74=-((r2).zzzz);r5.w=nativeValue74.w;
vec4 nativeValue75=fma((C_cb9[int(floatBitsToInt(r0).w)+32]).wwww,(C_cb9[int(floatBitsToInt(r0).w)+32]).xyzx,(r4).xyzx);r5.xyz=nativeValue75.xyz;
vec4 nativeValue76=(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x3f800000u)))*((C_cb9[int(floatBitsToInt(r0).w)+32]).xyzw);r4.xyzw=nativeValue76.xyzw;
vec4 nativeValue77=fma((C_cb9[int(floatBitsToInt(r0).w)+32]).wwww,(r4).xyzw,(r5).xyzw);r4.xyzw=nativeValue77.xyzw;
vec4 nativeValue78=((r4).zxyx)*(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f7cd925u,0x3f7cd925u)));r5.xyzw=nativeValue78.xyzw;
vec4 nativeValue79=fma(-((r4).yzxy),uintBitsToFloat(uvec4(0x00000000u,0x3f7cd925u,0x00000000u,0x00000000u)),(r5).xyzx);r5.xyz=nativeValue79.xyz;
vec4 nativeValue80=-((r5).wwww);r6.w=nativeValue80.w;
vec4 nativeValue81=fma((r4).xyzx,uintBitsToFloat(uvec4(0x3e20305du,0x3e20305du,0x3e20305du,0x00000000u)),(r5).xyzx);r6.xyz=nativeValue81.xyz;
vec4 nativeValue82=fma((r4).wwww,uintBitsToFloat(uvec4(0x3f7cd925u,0x00000000u,0x00000000u,0x3e20305du)),(r6).xyzw);r4.xyzw=nativeValue82.xyzw;
vec4 nativeValue83=((r4).yzxy)*((C_cb9[int(floatBitsToInt(r0).w)+32]).zxyz);r5.xyz=nativeValue83.xyz;
vec4 nativeValue84=fma((C_cb9[int(floatBitsToInt(r0).w)+32]).yzxy,(r4).zxyz,-((r5).xyzx));r5.xyz=nativeValue84.xyz;
vec4 nativeValue85=vec4(dot(((C_cb9[int(floatBitsToInt(r0).w)+32]).xyzx).xyz,((r4).xyzx).xyz));r2.z=nativeValue85.z;
vec4 nativeValue86=-((r2).zzzz);r6.w=nativeValue86.w;
vec4 nativeValue87=fma((C_cb9[int(floatBitsToInt(r0).w)+32]).wwww,(r4).xyzx,(r5).xyzx);r6.xyz=nativeValue87.xyz;
vec4 nativeValue88=fma((r4).wwww,(C_cb9[int(floatBitsToInt(r0).w)+32]).xyzw,(r6).xyzw);r4.xyzw=nativeValue88.xyzw;
vec4 nativeValue89=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue89.z;
vec4 nativeValue90=vec4(floatBitsToUint((r0).zzzz));r0.z=nativeValue90.z;
vec4 nativeValue91=((r0).zzzz)*(uintBitsToFloat(uvec4(0x30c90fdbu,0x30c90fdbu,0x30c90fdbu,0x30c90fdbu)));r0.z=nativeValue91.z;
vec4 nativeAngle92=(r0).zzzz;
vec4 nativeValue92=sin(nativeAngle92);r5.x=nativeValue92.x;
vec4 nativeValue93=cos(nativeAngle92);r6.x=nativeValue93.x;
vec4 nativeValue94=((r5).xxxx)*((C_cb0[1]).yyyy);r0.z=nativeValue94.z;
vec4 nativeValue95=((r6).xxxx)*((C_cb0[1]).zzzz);r2.z=nativeValue95.z;
vec4 nativeValue96=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r5.xw=nativeValue96.xw;
vec4 nativeValue97=((r0).zzzz)*(uintBitsToFloat(uvec4(0x3f4ccccdu,0x3f4ccccdu,0x3f4ccccdu,0x3f4ccccdu)));r5.y=nativeValue97.y;
vec4 nativeValue98=((r2).zzzz)*(uintBitsToFloat(uvec4(0x3f4ccccdu,0x3f4ccccdu,0x3f4ccccdu,0x3f4ccccdu)));r5.z=nativeValue98.z;
vec4 nativeAngle99=(r2).yyyy;
vec4 nativeValue99=sin(nativeAngle99);r6.x=nativeValue99.x;
vec4 nativeValue100=cos(nativeAngle99);r7.x=nativeValue100.x;
vec4 nativeValue101=vec4(dot(((r5).yzyy).xy,((r5).yzyy).xy));r0.z=nativeValue101.z;
vec4 nativeValue102=sqrt((r0).zzzz);r0.z=nativeValue102.z;
vec4 nativeValue103=sourceMax((r0).zzzz,uintBitsToFloat(uvec4(0x38d1b717u,0x38d1b717u,0x38d1b717u,0x38d1b717u)));r0.z=nativeValue103.z;
vec4 nativeValue104=((r5).yyzy)/((r0).zzzz);r2.yz=nativeValue104.yz;
vec4 nativeValue105=((r6).xxxx)*((r2).yyzy);r7.yz=nativeValue105.yz;
vec4 nativeValue106=((r2).xxxx)*((r7).xyzx);r2.xyz=nativeValue106.xyz;
vec4 nativeValue107=((C_cb9[int(floatBitsToInt(r0).y)+0]).zxyz)*((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy);r6.xyz=nativeValue107.xyz;
vec4 nativeValue108=fma((C_cb9[int(floatBitsToInt(r0).y)+0]).yzxy,(C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz,-((r6).xyzx));r6.xyz=nativeValue108.xyz;
vec4 nativeValue109=vec4(dot(((C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx).xyz,((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx).xyz));r0.z=nativeValue109.z;
vec4 nativeValue110=-((r0).zzzz);r6.w=nativeValue110.w;
vec4 nativeValue111=(C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx;r7.xyz=nativeValue111.xyz;
vec4 nativeValue112=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r7.w=nativeValue112.w;
vec4 nativeValue113=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r7).xyzw,(r6).xyzw);r6.xyzw=nativeValue113.xyzw;
vec4 nativeValue114=((r6).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz));r7.xyz=nativeValue114.xyz;
vec4 nativeValue115=fma(-((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy),(r6).zxyz,-((r7).xyzx));r7.xyz=nativeValue115.xyz;
vec4 nativeValue116=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r6).xyzx,(r7).xyzx);r6.xyz=nativeValue116.xyz;
vec4 nativeValue117=fma((r6).wwww,-((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx),(r6).xyzx);r6.xyz=nativeValue117.xyz;
vec4 nativeValue118=((r4).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz));r7.xyz=nativeValue118.xyz;
vec4 nativeValue119=fma(-((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy),(r4).zxyz,-((r7).xyzx));r7.xyz=nativeValue119.xyz;
vec4 nativeValue120=vec4(dot((-((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx)).xyz,((r4).xyzx).xyz));r0.z=nativeValue120.z;
vec4 nativeValue121=-((r0).zzzz);r8.w=nativeValue121.w;
vec4 nativeValue122=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r4).xyzx,(r7).xyzx);r8.xyz=nativeValue122.xyz;
vec4 nativeValue123=(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x3f800000u)))*((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzw);r7.xyzw=nativeValue123.xyzw;
vec4 nativeValue124=fma((r4).wwww,(r7).xyzw,(r8).xyzw);r4.xyzw=nativeValue124.xyzw;
vec4 nativeValue125=((C_cb9[int(floatBitsToInt(r0).w)+0]).zxyz)*((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy);r7.xyz=nativeValue125.xyz;
vec4 nativeValue126=fma((C_cb9[int(floatBitsToInt(r0).w)+0]).yzxy,(C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz,-((r7).xyzx));r7.xyz=nativeValue126.xyz;
vec4 nativeValue127=vec4(dot(((C_cb9[int(floatBitsToInt(r0).w)+0]).xyzx).xyz,((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx).xyz));r0.z=nativeValue127.z;
vec4 nativeValue128=-((r0).zzzz);r7.w=nativeValue128.w;
vec4 nativeValue129=(C_cb9[int(floatBitsToInt(r0).w)+0]).xyzx;r8.xyz=nativeValue129.xyz;
vec4 nativeValue130=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r8.w=nativeValue130.w;
vec4 nativeValue131=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r8).xyzw,(r7).xyzw);r7.xyzw=nativeValue131.xyzw;
vec4 nativeValue132=((r7).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz));r8.xyz=nativeValue132.xyz;
vec4 nativeValue133=fma(-((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy),(r7).zxyz,-((r8).xyzx));r8.xyz=nativeValue133.xyz;
vec4 nativeValue134=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r7).xyzx,(r8).xyzx);r7.xyz=nativeValue134.xyz;
vec4 nativeValue135=fma((r7).wwww,-((C_cb9[int(floatBitsToInt(r0).y)+32]).xxyz),(r7).xxyz);r0.yzw=nativeValue135.yzw;
vec4 nativeValue136=((r0).yyzw)+(-((r6).xxyz));r0.yzw=nativeValue136.yzw;
vec4 nativeValue137=(-((r4).yzxy))*((r5).zxyz);r6.xyz=nativeValue137.xyz;
vec4 nativeValue138=fma((r5).yzxy,-((r4).zxyz),-((r6).xyzx));r6.xyz=nativeValue138.xyz;
vec4 nativeValue139=vec4(dot(((r5).yzyy).xy,(-((r4).yzyy)).xy));r2.w=nativeValue139.w;
vec4 nativeValue140=-((r2).wwww);r6.w=nativeValue140.w;
vec4 nativeValue141=((r5).xyzx)*((r4).wwww);r5.xyz=nativeValue141.xyz;
vec4 nativeValue142=((r5).xyzw)+((r6).xyzw);r5.xyzw=nativeValue142.xyzw;
vec4 nativeValue143=((r4).zxyz)*((r5).yzxy);r6.xyz=nativeValue143.xyz;
vec4 nativeValue144=fma((r4).yzxy,(r5).zxyz,-((r6).xyzx));r6.xyz=nativeValue144.xyz;
vec4 nativeValue145=fma((r4).wwww,(r5).xyzx,(r6).xyzx);r5.xyz=nativeValue145.xyz;
vec4 nativeValue146=fma((r5).wwww,(r4).xyzx,(r5).xyzx);r5.xyz=nativeValue146.xyz;
vec4 nativeValue147=((r0).yzwy)+((r5).xyzx);r5.xyz=nativeValue147.xyz;
vec4 nativeValue148=((r2).zzxy)*(-((r4).yyzx));r0.yzw=nativeValue148.yzw;
vec4 nativeValue149=fma((r2).yzxy,-((r4).zxyz),-((r0).yzwy));r6.xyz=nativeValue149.xyz;
vec4 nativeValue150=vec4(dot(((r2).xyzx).xyz,(-((r4).xyzx)).xyz));r0.y=nativeValue150.y;
vec4 nativeValue151=-((r0).yyyy);r6.w=nativeValue151.w;
vec4 nativeValue152=((r2).xyzx)*((r4).wwww);r2.xyz=nativeValue152.xyz;
vec4 nativeValue153=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.w=nativeValue153.w;
vec4 nativeValue154=((r2).xyzw)+((r6).xyzw);r2.xyzw=nativeValue154.xyzw;
vec4 nativeValue155=((r2).yyzx)*((r4).zzxy);r0.yzw=nativeValue155.yzw;
vec4 nativeValue156=fma((r4).yyzx,(r2).zzxy,-((r0).yyzw));r0.yzw=nativeValue156.yzw;
vec4 nativeValue157=fma((r4).wwww,(r2).xxyz,(r0).yyzw);r0.yzw=nativeValue157.yzw;
vec4 nativeValue158=fma((r2).wwww,(r4).xyzx,(r0).yzwy);r2.xyz=nativeValue158.xyz;
vec4 nativeValue159=uintBitsToFloat((floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx))<<(floatBitsToUint(uintBitsToFloat(uvec4(0x00000002u,0x00000002u,0x00000002u,0x00000002u)))&uvec4(31u)));r0.y=nativeValue159.y;
vec4 nativeValue160=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint((r0).xxxx)));r0.x=nativeValue160.x;
vec4 nativeValue161=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.w=nativeValue161.w;
uint nativeUavAddress162=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress162<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress162]=(r2).xyzw;
vec4 nativeValue163=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000001u,0x00000002u,0x00000003u)))));r0.yzw=nativeValue163.yzw;
vec4 nativeValue164=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r5.w=nativeValue164.w;
uint nativeUavAddress165=(floatBitsToUint((r0).yyyy)).x;
if(nativeUavAddress165<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress165]=(r5).xyzw;
vec4 nativeValue166=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.x=nativeValue166.x;
uint nativeUavAddress167=(floatBitsToUint((r0).zzzz)).x;
if(nativeUavAddress167<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress167]=(r1).xyzw;
vec4 nativeValue168=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r3.zw=nativeValue168.zw;
uint nativeUavAddress169=(floatBitsToUint((r0).wwww)).x;
if(nativeUavAddress169<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress169]=(r3).xyzw;
}
return;
}

void main(){d2SourceCompute();}
