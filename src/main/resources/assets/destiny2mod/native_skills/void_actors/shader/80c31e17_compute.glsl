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
vec4 nativeValue14=((r0).wwww)+((C_cb0[19]).xxxx);r1.w=nativeValue14.w;
vec4 nativeValue15=((r1).wwww)+((C_cb0[21]).xxxx);r0.w=nativeValue15.w;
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
vec4 nativeValue30=((r2).xxxy)*(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x2f800000u,0x2f800000u)));r3.zw=nativeValue30.zw;
vec4 nativeValue31=uintBitsToFloat(floatBitsToUint((r0).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.w=nativeValue31.w;
vec4 nativeValue32=vec4(floatBitsToUint((r0).wwww));r2.y=nativeValue32.y;
vec4 nativeValue33=((r2).yyyy)*(uintBitsToFloat(uvec4(0x2f800000u,0x00000000u,0x00000000u,0x2f8609feu)));r4.xw=nativeValue33.xw;
vec4 nativeValue34=fma((r2).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0xae9e8dfcu,0xafde7486u)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f800000u,0x3fde7486u)));r2.zw=nativeValue34.zw;
vec4 nativeValue35=uintBitsToFloat(uvec4(greaterThanEqual((r2).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x4f04444au,0x4f800000u,0x00000000u))))*0xffffffffu);r5.xyz=nativeValue35.xyz;
vec4 nativeValue36=uintBitsToFloat((floatBitsToUint((r5).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r5.xyz=nativeValue36.xyz;
vec4 nativeValue37=((r5).yzyy)+((r5).xyxx);r5.xy=nativeValue37.xy;
vec4 nativeValue38=((r5).xyxx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x00000000u,0x00000000u)));r5.xy=nativeValue38.xy;
vec4 nativeValue39=((r5).xyxx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x00000000u,0x00000000u)));r5.xy=nativeValue39.xy;
vec4 nativeValue40=fract((r5).xyxx);r5.xy=nativeValue40.xy;
vec4 nativeValue41=((r2).zzzw)*((r5).xxxy);r2.zw=nativeValue41.zw;
vec4 nativeValue42=((r2).zzzw)+((r2).zzzw);r2.zw=nativeValue42.zw;
vec4 nativeValue43=((r2).wwww)+((r2).zzzz);r2.z=nativeValue43.z;
vec4 nativeValue44=sourceMin((r2).zzzz,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r2.z=nativeValue44.z;
vec4 nativeValue45=fma((r2).zzzz,uintBitsToFloat(uvec4(0x41700000u,0x41700000u,0x41700000u,0x41700000u)),uintBitsToFloat(uvec4(0x40a00000u,0x40a00000u,0x40a00000u,0x40a00000u)));r2.z=nativeValue45.z;
vec4 nativeValue46=fma((r2).yyyy,uintBitsToFloat(uvec4(0x2ff9999au,0x2ff9999au,0x2ff9999au,0x2ff9999au)),uintBitsToFloat(uvec4(0x3d4ccccdu,0x3d4ccccdu,0x3d4ccccdu,0x3d4ccccdu)));r2.y=nativeValue46.y;
vec4 nativeValue47=fma((r2).xxxx,uintBitsToFloat(uvec4(0x2f400000u,0x30355554u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0xbfeaaaa8u,0x00000000u,0x00000000u)));r5.xy=nativeValue47.xy;
vec4 nativeValue48=uintBitsToFloat(uvec4(greaterThanEqual((r2).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x4f6147aeu,0x4f800000u,0x00000000u))))*0xffffffffu);r6.xyz=nativeValue48.xyz;
vec4 nativeValue49=uintBitsToFloat((floatBitsToUint((r6).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r6.xyz=nativeValue49.xyz;
vec4 nativeValue50=((r6).yyyz)+((r6).xxxy);r2.xw=nativeValue50.xw;
vec4 nativeValue51=((r2).xxxw)+(uintBitsToFloat(uvec4(0x358637bdu,0x00000000u,0x00000000u,0x358637bdu)));r2.xw=nativeValue51.xw;
vec4 nativeValue52=((r2).xxxw)*(uintBitsToFloat(uvec4(0x3f000000u,0x00000000u,0x00000000u,0x3f000000u)));r2.xw=nativeValue52.xw;
vec4 nativeValue53=fract((r2).xxxw);r2.xw=nativeValue53.xw;
vec4 nativeValue54=((r5).xxxy)*((r2).xxxw);r2.xw=nativeValue54.xw;
vec4 nativeValue55=((r2).xxxw)*(uintBitsToFloat(uvec4(0x40000000u,0x00000000u,0x00000000u,0x40000000u)));r2.xw=nativeValue55.xw;
vec4 nativeValue56=((r2).wwww)+((r2).xxxx);r2.x=nativeValue56.x;
vec4 nativeValue57=sourceSat(((r2).xxxx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu))));r2.x=nativeValue57.x;
vec4 nativeValue58=fma((r2).xxxx,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),uintBitsToFloat(uvec4(0x40800000u,0x40800000u,0x40800000u,0x40800000u)));r3.y=nativeValue58.y;
vec4 nativeValue59=uintBitsToFloat(floatBitsToUint((r0).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.w=nativeValue59.w;
vec4 nativeValue60=vec4(floatBitsToUint((r0).wwww));r2.x=nativeValue60.x;
vec4 nativeValue61=((r2).xxxx)*(uintBitsToFloat(uvec4(0x30c90fdbu,0x30c90fdbu,0x30c90fdbu,0x30c90fdbu)));r2.x=nativeValue61.x;
vec4 nativeAngle62=(r2).xxxx;
vec4 nativeValue62=sin(nativeAngle62);r2.x=nativeValue62.x;
vec4 nativeValue63=cos(nativeAngle62);r5.x=nativeValue63.x;
vec4 nativeValue64=((r2).yyyy)*((r2).xxxx);r6.y=nativeValue64.y;
vec4 nativeValue65=((r2).yyyy)*((r5).xxxx);r6.z=nativeValue65.z;
vec4 nativeValue66=uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u));r6.x=nativeValue66.x;
vec4 nativeValue67=((r6).xyzx)*(uintBitsToFloat(uvec4(0x00000000u,0x40400000u,0x3f800000u,0x00000000u)));r5.xyz=nativeValue67.xyz;
vec4 nativeValue68=uintBitsToFloat(floatBitsToUint((r0).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.w=nativeValue68.w;
vec4 nativeValue69=vec4(floatBitsToUint((r0).wwww));r2.x=nativeValue69.x;
vec4 nativeValue70=((r2).xxxx)*(uintBitsToFloat(uvec4(0x30c90fdbu,0x30c90fdbu,0x30c90fdbu,0x30c90fdbu)));r2.x=nativeValue70.x;
vec4 nativeValue71=uintBitsToFloat(floatBitsToUint((r0).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.w=nativeValue71.w;
vec4 nativeValue72=vec4(floatBitsToUint((r0).wwww));r0.w=nativeValue72.w;
vec4 nativeValue73=((r4).wwww)*((r0).wwww);r0.w=nativeValue73.w;
vec4 nativeValue74=((r0).wwww)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r0.w=nativeValue74.w;
vec4 nativeAngle75=(r0).wwww;
vec4 nativeValue75=sin(nativeAngle75);r6.x=nativeValue75.x;
vec4 nativeValue76=cos(nativeAngle75);r7.x=nativeValue76.x;
vec4 nativeAngle77=(r2).xxxx;
vec4 nativeValue77=sin(nativeAngle77);r2.x=nativeValue77.x;
vec4 nativeValue78=cos(nativeAngle77);r8.x=nativeValue78.x;
vec4 nativeValue79=((r6).xxxx)*((r2).xxxx);r7.y=nativeValue79.y;
vec4 nativeValue80=((r6).xxxx)*((r8).xxxx);r7.z=nativeValue80.z;
vec4 nativeValue81=((r2).zzzz)*((r7).xyzx);r2.xyz=nativeValue81.xyz;
vec4 nativeValue82=((C_cb9[int(floatBitsToInt(r0).z)+0]).zxyz)*((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy);r6.xyz=nativeValue82.xyz;
vec4 nativeValue83=fma((C_cb9[int(floatBitsToInt(r0).z)+0]).yzxy,(C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz,-((r6).xyzx));r6.xyz=nativeValue83.xyz;
vec4 nativeValue84=vec4(dot(((C_cb9[int(floatBitsToInt(r0).z)+0]).xyzx).xyz,((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx).xyz));r0.w=nativeValue84.w;
vec4 nativeValue85=-((r0).wwww);r6.w=nativeValue85.w;
vec4 nativeValue86=(C_cb9[int(floatBitsToInt(r0).z)+0]).xyzx;r7.xyz=nativeValue86.xyz;
vec4 nativeValue87=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r7.w=nativeValue87.w;
vec4 nativeValue88=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r7).xyzw,(r6).xyzw);r6.xyzw=nativeValue88.xyzw;
vec4 nativeValue89=((r6).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz));r7.xyz=nativeValue89.xyz;
vec4 nativeValue90=fma(-((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy),(r6).zxyz,-((r7).xyzx));r7.xyz=nativeValue90.xyz;
vec4 nativeValue91=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r6).xyzx,(r7).xyzx);r6.xyz=nativeValue91.xyz;
vec4 nativeValue92=fma((r6).wwww,-((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx),(r6).xyzx);r6.xyz=nativeValue92.xyz;
vec4 nativeValue93=((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz));r7.xyz=nativeValue93.xyz;
vec4 nativeValue94=fma(-((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy),(C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz,-((r7).xyzx));r7.xyz=nativeValue94.xyz;
vec4 nativeValue95=vec4(dot((-((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx)).xyz,((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx).xyz));r0.w=nativeValue95.w;
vec4 nativeValue96=-((r0).wwww);r8.w=nativeValue96.w;
vec4 nativeValue97=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx,(r7).xyzx);r8.xyz=nativeValue97.xyz;
vec4 nativeValue98=(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x3f800000u)))*((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzw);r7.xyzw=nativeValue98.xyzw;
vec4 nativeValue99=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r7).xyzw,(r8).xyzw);r7.xyzw=nativeValue99.xyzw;
vec4 nativeValue100=((C_cb9[int(floatBitsToInt(r0).y)+0]).zxyz)*((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy);r8.xyz=nativeValue100.xyz;
vec4 nativeValue101=fma((C_cb9[int(floatBitsToInt(r0).y)+0]).yzxy,(C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz,-((r8).xyzx));r8.xyz=nativeValue101.xyz;
vec4 nativeValue102=vec4(dot(((C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx).xyz,((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx).xyz));r0.w=nativeValue102.w;
vec4 nativeValue103=-((r0).wwww);r8.w=nativeValue103.w;
vec4 nativeValue104=(C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx;r9.xyz=nativeValue104.xyz;
vec4 nativeValue105=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r9.w=nativeValue105.w;
vec4 nativeValue106=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r9).xyzw,(r8).xyzw);r8.xyzw=nativeValue106.xyzw;
vec4 nativeValue107=((r8).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz));r9.xyz=nativeValue107.xyz;
vec4 nativeValue108=fma(-((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy),(r8).zxyz,-((r9).xyzx));r9.xyz=nativeValue108.xyz;
vec4 nativeValue109=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r8).xyzx,(r9).xyzx);r8.xyz=nativeValue109.xyz;
vec4 nativeValue110=fma((r8).wwww,-((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx),(r8).xyzx);r8.xyz=nativeValue110.xyz;
vec4 nativeValue111=(-((r6).xyzx))+((r8).xyzx);r6.xyz=nativeValue111.xyz;
vec4 nativeValue112=((r5).zxyz)*(-((r7).yzxy));r8.xyz=nativeValue112.xyz;
vec4 nativeValue113=fma((r5).yzxy,-((r7).zxyz),-((r8).xyzx));r8.xyz=nativeValue113.xyz;
vec4 nativeValue114=vec4(dot(((r5).yzyy).xy,(-((r7).yzyy)).xy));r0.y=nativeValue114.y;
vec4 nativeValue115=-((r0).yyyy);r8.w=nativeValue115.w;
vec4 nativeValue116=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r5.w=nativeValue116.w;
vec4 nativeValue117=fma((r7).wwww,(r5).wyzw,(r8).xyzw);r5.xyzw=nativeValue117.xyzw;
vec4 nativeValue118=((r5).yzxy)*((r7).zxyz);r8.xyz=nativeValue118.xyz;
vec4 nativeValue119=fma((r7).yzxy,(r5).zxyz,-((r8).xyzx));r8.xyz=nativeValue119.xyz;
vec4 nativeValue120=fma((r7).wwww,(r5).xyzx,(r8).xyzx);r5.xyz=nativeValue120.xyz;
vec4 nativeValue121=fma((r5).wwww,(r7).xyzx,(r5).xyzx);r5.xyz=nativeValue121.xyz;
vec4 nativeValue122=((r6).xyzx)+((r5).xyzx);r5.xyz=nativeValue122.xyz;
vec4 nativeValue123=((r2).zxyz)*(-((r7).yzxy));r6.xyz=nativeValue123.xyz;
vec4 nativeValue124=fma((r2).yzxy,-((r7).zxyz),-((r6).xyzx));r6.xyz=nativeValue124.xyz;
vec4 nativeValue125=vec4(dot(((r2).xyzx).xyz,(-((r7).xyzx)).xyz));r0.y=nativeValue125.y;
vec4 nativeValue126=-((r0).yyyy);r6.w=nativeValue126.w;
vec4 nativeValue127=((r2).xyzx)*((r7).wwww);r2.xyz=nativeValue127.xyz;
vec4 nativeValue128=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.w=nativeValue128.w;
vec4 nativeValue129=((r2).xyzw)+((r6).xyzw);r2.xyzw=nativeValue129.xyzw;
vec4 nativeValue130=((r2).yzxy)*((r7).zxyz);r6.xyz=nativeValue130.xyz;
vec4 nativeValue131=fma((r7).yzxy,(r2).zxyz,-((r6).xyzx));r6.xyz=nativeValue131.xyz;
vec4 nativeValue132=fma((r7).wwww,(r2).xyzx,(r6).xyzx);r2.xyz=nativeValue132.xyz;
vec4 nativeValue133=fma((r2).wwww,(r7).xyzx,(r2).xyzx);r2.xyz=nativeValue133.xyz;
vec4 nativeValue134=((r5).zxyz)*(-((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy));r6.xyz=nativeValue134.xyz;
vec4 nativeValue135=fma((r5).yzxy,-((C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz),-((r6).xyzx));r6.xyz=nativeValue135.xyz;
vec4 nativeValue136=vec4(dot(((r5).xyzx).xyz,(-((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx)).xyz));r0.y=nativeValue136.y;
vec4 nativeValue137=-((r0).yyyy);r6.w=nativeValue137.w;
vec4 nativeValue138=((r5).xyzx)*((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww);r7.xyz=nativeValue138.xyz;
vec4 nativeValue139=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r7.w=nativeValue139.w;
vec4 nativeValue140=((r6).xyzw)+((r7).xyzw);r6.xyzw=nativeValue140.xyzw;
vec4 nativeValue141=((r6).yzxy)*((C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz);r7.xyz=nativeValue141.xyz;
vec4 nativeValue142=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy,(r6).zxyz,-((r7).xyzx));r7.xyz=nativeValue142.xyz;
vec4 nativeValue143=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r6).xyzx,(r7).xyzx);r6.xyz=nativeValue143.xyz;
vec4 nativeValue144=fma((r6).wwww,(C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx,(r6).xyzx);r6.xyz=nativeValue144.xyz;
vec4 nativeValue145=((r6).xxyz)+((C_cb9[int(floatBitsToInt(r0).z)+0]).xxyz);r0.yzw=nativeValue145.yzw;
vec4 nativeValue146=((r0).yyzw)+(-((C_cb12[7]).xxyz));r0.yzw=nativeValue146.yzw;
vec4 nativeValue147=vec4(dot(((r0).yzwy).xyz,((r0).yzwy).xyz));r0.y=nativeValue147.y;
vec4 nativeValue148=sqrt((r0).yyyy);r5.w=nativeValue148.w;
vec4 nativeValue149=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000005u,0x00000005u,0x00000005u,0x00000005u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).xxxx));r0.x=nativeValue149.x;
vec4 nativeValue150=uintBitsToFloat(uvec4(0x47c35000u,0x47c35000u,0x47c35000u,0x47c35000u));r2.w=nativeValue150.w;
uint nativeUavAddress151=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress151<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress151]=(r2).xyzw;
vec4 nativeValue152=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r2.xyzw=nativeValue152.xyzw;
uint nativeUavAddress153=(floatBitsToUint((r2).xxxx)).x;
if(nativeUavAddress153<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress153]=(r5).xyzw;
vec4 nativeValue154=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.xyz=nativeValue154.xyz;
uint nativeUavAddress155=(floatBitsToUint((r2).yyyy)).x;
if(nativeUavAddress155<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress155]=(r1).xyzw;
vec4 nativeValue156=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r3.x=nativeValue156.x;
uint nativeUavAddress157=(floatBitsToUint((r2).zzzz)).x;
if(nativeUavAddress157<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress157]=(r3).xyzw;
vec4 nativeValue158=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r4.yzw=nativeValue158.yzw;
uint nativeUavAddress159=(floatBitsToUint((r2).wwww)).x;
if(nativeUavAddress159<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress159]=(r4).xyzw;
}
return;
}

void main(){d2SourceCompute();}
