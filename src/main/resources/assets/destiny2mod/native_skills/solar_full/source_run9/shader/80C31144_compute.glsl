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
vec4 nativeValue28=((r0).wwww)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r1.w=nativeValue28.w;
vec4 nativeValue29=fma((r0).wwww,uintBitsToFloat(uvec4(0x31200000u,0x31200000u,0x31200000u,0x31200000u)),uintBitsToFloat(uvec4(0xc0a00000u,0xc0a00000u,0xc0a00000u,0xc0a00000u)));r0.w=nativeValue29.w;
vec4 nativeValue30=((r2).yyyy)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r3.y=nativeValue30.y;
vec4 nativeValue31=fma((r2).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x2f1d1740u,0x30755554u)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0xc0355554u)));r2.zw=nativeValue31.zw;
vec4 nativeValue32=uintBitsToFloat(uvec4(greaterThanEqual((r2).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x4f6147aeu,0x4f800000u,0x00000000u))))*0xffffffffu);r4.xyz=nativeValue32.xyz;
vec4 nativeValue33=uintBitsToFloat((floatBitsToUint((r4).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r4.xyz=nativeValue33.xyz;
vec4 nativeValue34=((r4).yzyy)+((r4).xyxx);r4.xy=nativeValue34.xy;
vec4 nativeValue35=((r4).xyxx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x00000000u,0x00000000u)));r4.xy=nativeValue35.xy;
vec4 nativeValue36=((r4).xyxx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x00000000u,0x00000000u)));r4.xy=nativeValue36.xy;
vec4 nativeValue37=fract((r4).xyxx);r4.xy=nativeValue37.xy;
vec4 nativeValue38=((r2).zzwz)*((r4).xxyx);r2.yz=nativeValue38.yz;
vec4 nativeValue39=((r2).yyzy)*(uintBitsToFloat(uvec4(0x00000000u,0x40000000u,0x40000000u,0x00000000u)));r2.yz=nativeValue39.yz;
vec4 nativeValue40=((r2).zzzz)+((r2).yyyy);r2.y=nativeValue40.y;
vec4 nativeValue41=sourceSat(((r2).yyyy)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu))));r2.y=nativeValue41.y;
vec4 nativeValue42=fma((r2).yyyy,uintBitsToFloat(uvec4(0x3e19999au,0x3e19999au,0x3e19999au,0x3e19999au)),uintBitsToFloat(uvec4(0x3d4ccccdu,0x3d4ccccdu,0x3d4ccccdu,0x3d4ccccdu)));r1.z=nativeValue42.z;
vec4 nativeValue43=(uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)))+((C_cb10[0]).xxxx);r2.y=nativeValue43.y;
vec4 nativeValue44=intBitsToFloat(sourceFtoi((r2).yyyy));r2.y=nativeValue44.y;
vec4 nativeValue45=sourceSat((C_cb0[2]).zzzz);r2.z=nativeValue45.z;
vec4 nativeValue46=fma((r2).zzzz,uintBitsToFloat(uvec4(0xbdea9718u,0xbf2dfd05u,0x00000000u,0x3e5295eau)),uintBitsToFloat(uvec4(0x3fa04d0au,0x3fcce8c0u,0x00000000u,0xbe01e647u)));r4.xyzw=nativeValue46.xyzw;
vec4 nativeValue47=((r2).zzzz)*((r2).zzzz);r2.w=nativeValue47.w;
vec4 nativeValue48=fma((r4).xyxx,(r2).wwww,(r4).zwzz);r4.xy=nativeValue48.xy;
vec4 nativeValue49=uintBitsToFloat(uvec4(greaterThanEqual((r2).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x3f1c28f6u,0x3f800000u,0x00000000u))))*0xffffffffu);r5.xyz=nativeValue49.xyz;
vec4 nativeValue50=uintBitsToFloat((floatBitsToUint((r5).xyxz))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x3f800000u)))));r5.xyw=nativeValue50.xyw;
vec4 nativeValue51=((r5).ywwy)+((r5).xywx);r5.xyz=nativeValue51.xyz;
vec4 nativeValue52=((r5).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r5.xyz=nativeValue52.xyz;
vec4 nativeValue53=((r5).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r5.xyz=nativeValue53.xyz;
vec4 nativeValue54=fract((r5).xyzx);r5.xyz=nativeValue54.xyz;
vec4 nativeValue55=((r4).xxxy)*((r5).xxxy);r2.zw=nativeValue55.zw;
vec4 nativeValue56=((r2).zzzw)*(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x40000000u,0x40000000u)));r2.zw=nativeValue56.zw;
vec4 nativeValue57=((r2).wwww)+((r2).zzzz);r2.z=nativeValue57.z;
vec4 nativeValue58=fma((r5).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r2).zzzz);r2.z=nativeValue58.z;
vec4 nativeValue59=sourceSat(fma((r5).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r2).zzzz));r2.z=nativeValue59.z;
vec4 nativeValue60=((r2).xxxx)*(uintBitsToFloat(uvec4(0x2f800000u,0x00000000u,0x00000000u,0x30000000u)));r2.xw=nativeValue60.xw;
vec4 nativeValue61=fma((r2).zzzz,uintBitsToFloat(uvec4(0x40c00000u,0x40c00000u,0x40c00000u,0x40c00000u)),(r2).wwww);r4.x=nativeValue61.x;
vec4 nativeValue62=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r4.yzw=nativeValue62.yzw;
vec4 nativeValue63=((r4).xyzx)+(uintBitsToFloat(uvec4(0xbf800000u,0x00000000u,0x00000000u,0x00000000u)));r4.xyz=nativeValue63.xyz;
vec4 nativeValue64=((r4).zzxx)*(-((C_cb9[int(floatBitsToInt(r2).y)+32]).zxyx));r5.xyzw=nativeValue64.xyzw;
vec4 nativeValue65=fma(-((r4).zxzz),-((C_cb9[int(floatBitsToInt(r2).y)+32]).yzxy),(r5).xyzx);r6.xyz=nativeValue65.xyz;
vec4 nativeValue66=-((r5).wwww);r6.w=nativeValue66.w;
vec4 nativeValue67=((r4).xyzx)*((C_cb9[int(floatBitsToInt(r2).y)+32]).wwww);r4.xyz=nativeValue67.xyz;
vec4 nativeValue68=((r4).xyzw)+((r6).xyzw);r4.xyzw=nativeValue68.xyzw;
vec4 nativeValue69=((r4).yzxy)*((C_cb9[int(floatBitsToInt(r2).y)+32]).zxyz);r5.xyz=nativeValue69.xyz;
vec4 nativeValue70=fma((C_cb9[int(floatBitsToInt(r2).y)+32]).yzxy,(r4).zxyz,-((r5).xyzx));r5.xyz=nativeValue70.xyz;
vec4 nativeValue71=fma((C_cb9[int(floatBitsToInt(r2).y)+32]).wwww,(r4).xyzx,(r5).xyzx);r4.xyz=nativeValue71.xyz;
vec4 nativeValue72=fma((r4).wwww,(C_cb9[int(floatBitsToInt(r2).y)+32]).xyzx,(r4).xyzx);r4.xyz=nativeValue72.xyz;
vec4 nativeValue73=((r4).xyzx)+((C_cb9[int(floatBitsToInt(r2).y)+0]).xyzx);r4.xyz=nativeValue73.xyz;
vec4 nativeValue74=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue74.z;
vec4 nativeValue75=vec4(floatBitsToUint((r0).zzzz));r0.z=nativeValue75.z;
vec4 nativeValue76=((r0).zzzz)*(uintBitsToFloat(uvec4(0x30c90fdbu,0x30c90fdbu,0x30c90fdbu,0x30c90fdbu)));r0.z=nativeValue76.z;
vec4 nativeAngle77=(r0).zzzz;
vec4 nativeValue77=sin(nativeAngle77);r5.x=nativeValue77.x;
vec4 nativeValue78=cos(nativeAngle77);r6.x=nativeValue78.x;
vec4 nativeValue79=((r5).xxxx)*((C_cb0[3]).xxxx);r5.y=nativeValue79.y;
vec4 nativeValue80=((r6).xxxx)*((C_cb0[3]).xxxx);r5.z=nativeValue80.z;
vec4 nativeValue81=vec4(dot(((r5).yzyy).xy,((r5).yzyy).xy));r0.z=nativeValue81.z;
vec4 nativeValue82=sqrt((r0).zzzz);r0.z=nativeValue82.z;
vec4 nativeValue83=sourceMax((r0).zzzz,uintBitsToFloat(uvec4(0x38d1b717u,0x38d1b717u,0x38d1b717u,0x38d1b717u)));r0.z=nativeValue83.z;
vec4 nativeValue84=((r5).yyzy)/((r0).zzzz);r6.yz=nativeValue84.yz;
vec4 nativeValue85=uintBitsToFloat(uvec4(0x34af7259u,0x00000000u,0x00000000u,0x00000000u));r6.xw=nativeValue85.xw;
vec4 nativeValue86=((r0).wwww)*((r6).xyzx);r6.xyz=nativeValue86.xyz;
vec4 nativeValue87=((C_cb9[int(floatBitsToInt(r0).y)+0]).zxyz)*((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy);r7.xyz=nativeValue87.xyz;
vec4 nativeValue88=fma((C_cb9[int(floatBitsToInt(r0).y)+0]).yzxy,(C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz,-((r7).xyzx));r7.xyz=nativeValue88.xyz;
vec4 nativeValue89=vec4(dot(((C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx).xyz,((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx).xyz));r0.z=nativeValue89.z;
vec4 nativeValue90=-((r0).zzzz);r7.w=nativeValue90.w;
vec4 nativeValue91=(C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx;r8.xyz=nativeValue91.xyz;
vec4 nativeValue92=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r8.w=nativeValue92.w;
vec4 nativeValue93=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r8).xyzw,(r7).xyzw);r7.xyzw=nativeValue93.xyzw;
vec4 nativeValue94=((r7).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz));r8.xyz=nativeValue94.xyz;
vec4 nativeValue95=fma(-((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy),(r7).zxyz,-((r8).xyzx));r8.xyz=nativeValue95.xyz;
vec4 nativeValue96=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r7).xyzx,(r8).xyzx);r7.xyz=nativeValue96.xyz;
vec4 nativeValue97=fma((r7).wwww,-((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx),(r7).xyzx);r7.xyz=nativeValue97.xyz;
vec4 nativeValue98=((C_cb9[int(floatBitsToInt(r2).y)+32]).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz));r8.xyz=nativeValue98.xyz;
vec4 nativeValue99=fma(-((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy),(C_cb9[int(floatBitsToInt(r2).y)+32]).zxyz,-((r8).xyzx));r8.xyz=nativeValue99.xyz;
vec4 nativeValue100=vec4(dot((-((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx)).xyz,((C_cb9[int(floatBitsToInt(r2).y)+32]).xyzx).xyz));r0.z=nativeValue100.z;
vec4 nativeValue101=-((r0).zzzz);r9.w=nativeValue101.w;
vec4 nativeValue102=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(C_cb9[int(floatBitsToInt(r2).y)+32]).xyzx,(r8).xyzx);r9.xyz=nativeValue102.xyz;
vec4 nativeValue103=(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x3f800000u)))*((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzw);r8.xyzw=nativeValue103.xyzw;
vec4 nativeValue104=fma((C_cb9[int(floatBitsToInt(r2).y)+32]).wwww,(r8).xyzw,(r9).xyzw);r8.xyzw=nativeValue104.xyzw;
vec4 nativeValue105=((r4).zzxy)*((C_cb9[int(floatBitsToInt(r0).y)+32]).yyzx);r2.yzw=nativeValue105.yzw;
vec4 nativeValue106=fma((r4).yzxy,(C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz,-((r2).yzwy));r9.xyz=nativeValue106.xyz;
vec4 nativeValue107=vec4(dot(((r4).xyzx).xyz,((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx).xyz));r0.z=nativeValue107.z;
vec4 nativeValue108=-((r0).zzzz);r9.w=nativeValue108.w;
vec4 nativeValue109=((r4).xyzx)*((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww);r4.xyz=nativeValue109.xyz;
vec4 nativeValue110=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r4.w=nativeValue110.w;
vec4 nativeValue111=((r4).xyzw)+((r9).xyzw);r4.xyzw=nativeValue111.xyzw;
vec4 nativeValue112=((r4).yyzx)*(-((C_cb9[int(floatBitsToInt(r0).y)+32]).zzxy));r2.yzw=nativeValue112.yzw;
vec4 nativeValue113=fma(-((C_cb9[int(floatBitsToInt(r0).y)+32]).yyzx),(r4).zzxy,-((r2).yyzw));r2.yzw=nativeValue113.yzw;
vec4 nativeValue114=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r4).xxyz,(r2).yyzw);r2.yzw=nativeValue114.yzw;
vec4 nativeValue115=fma((r4).wwww,-((C_cb9[int(floatBitsToInt(r0).y)+32]).xxyz),(r2).yyzw);r0.yzw=nativeValue115.yzw;
vec4 nativeValue116=((r0).yyzw)+(-((r7).xxyz));r0.yzw=nativeValue116.yzw;
vec4 nativeValue117=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r5.xw=nativeValue117.xw;
vec4 nativeValue118=((r5).zzwy)*(-((r8).yyzx));r2.yzw=nativeValue118.yzw;
vec4 nativeValue119=fma((r5).yzwy,-((r8).zxyz),-((r2).yzwy));r4.xyz=nativeValue119.xyz;
vec4 nativeValue120=vec4(dot(((r5).yzyy).xy,(-((r8).yzyy)).xy));r2.y=nativeValue120.y;
vec4 nativeValue121=-((r2).yyyy);r4.w=nativeValue121.w;
vec4 nativeValue122=fma((r8).wwww,(r5).xyzw,(r4).xyzw);r4.xyzw=nativeValue122.xyzw;
vec4 nativeValue123=((r4).yyzx)*((r8).zzxy);r2.yzw=nativeValue123.yzw;
vec4 nativeValue124=fma((r8).yyzx,(r4).zzxy,-((r2).yyzw));r2.yzw=nativeValue124.yzw;
vec4 nativeValue125=fma((r8).wwww,(r4).xxyz,(r2).yyzw);r2.yzw=nativeValue125.yzw;
vec4 nativeValue126=fma((r4).wwww,(r8).xxyz,(r2).yyzw);r2.yzw=nativeValue126.yzw;
vec4 nativeValue127=((r0).yzwy)+((r2).yzwy);r4.xyz=nativeValue127.xyz;
vec4 nativeValue128=((r6).zzxy)*(-((r8).yyzx));r0.yzw=nativeValue128.yzw;
vec4 nativeValue129=fma((r6).yzxy,-((r8).zxyz),-((r0).yzwy));r5.xyz=nativeValue129.xyz;
vec4 nativeValue130=vec4(dot(((r6).xyzx).xyz,(-((r8).xyzx)).xyz));r0.y=nativeValue130.y;
vec4 nativeValue131=-((r0).yyyy);r5.w=nativeValue131.w;
vec4 nativeValue132=((r6).xyzx)*((r8).wwww);r6.xyz=nativeValue132.xyz;
vec4 nativeValue133=((r6).xyzw)+((r5).xyzw);r5.xyzw=nativeValue133.xyzw;
vec4 nativeValue134=((r5).yyzx)*((r8).zzxy);r0.yzw=nativeValue134.yzw;
vec4 nativeValue135=fma((r8).yyzx,(r5).zzxy,-((r0).yyzw));r0.yzw=nativeValue135.yzw;
vec4 nativeValue136=fma((r8).wwww,(r5).xxyz,(r0).yyzw);r0.yzw=nativeValue136.yzw;
vec4 nativeValue137=fma((r5).wwww,(r8).xyzx,(r0).yzwy);r5.xyz=nativeValue137.xyz;
vec4 nativeValue138=uintBitsToFloat((floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx))<<(floatBitsToUint(uintBitsToFloat(uvec4(0x00000002u,0x00000002u,0x00000002u,0x00000002u)))&uvec4(31u)));r0.y=nativeValue138.y;
vec4 nativeValue139=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint((r0).xxxx)));r0.x=nativeValue139.x;
vec4 nativeValue140=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r5.w=nativeValue140.w;
uint nativeUavAddress141=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress141<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress141]=(r5).xyzw;
vec4 nativeValue142=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000001u,0x00000002u,0x00000003u)))));r0.yzw=nativeValue142.yzw;
vec4 nativeValue143=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r4.w=nativeValue143.w;
uint nativeUavAddress144=(floatBitsToUint((r0).yyyy)).x;
if(nativeUavAddress144<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress144]=(r4).xyzw;
vec4 nativeValue145=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.x=nativeValue145.x;
uint nativeUavAddress146=(floatBitsToUint((r0).zzzz)).x;
if(nativeUavAddress146<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress146]=(r1).xyzw;
vec4 nativeValue147=(r2).xxxx;r3.x=nativeValue147.x;
vec4 nativeValue148=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r3.zw=nativeValue148.zw;
uint nativeUavAddress149=(floatBitsToUint((r0).wwww)).x;
if(nativeUavAddress149<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress149]=(r3).xyzw;
}
return;
}

void main(){d2SourceCompute();}
