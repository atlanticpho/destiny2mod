#version 430
layout(local_size_x=64,local_size_y=1,local_size_z=1)in;
uniform vec4 C_cb0[92];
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
vec4 r0,r1,r2,r3,r4,r5,r6,r7,r8;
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
vec4 nativeValue30=((r2).yyyy)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r3.x=nativeValue30.x;
vec4 nativeValue31=uintBitsToFloat(floatBitsToUint((r0).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.w=nativeValue31.w;
vec4 nativeValue32=vec4(floatBitsToUint((r0).wwww));r2.y=nativeValue32.y;
vec4 nativeValue33=((r2).yyyy)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r3.y=nativeValue33.y;
vec4 nativeValue34=fma((r2).yyyy,uintBitsToFloat(uvec4(0xb0163440u,0xaf4d5550u,0xaf068230u,0x00000000u)),uintBitsToFloat(uvec4(0x3f800000u,0x3f3f6790u,0x3f068230u,0x00000000u)));r4.xyz=nativeValue34.xyz;
vec4 nativeValue35=uintBitsToFloat(uvec4(greaterThanEqual((r2).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x4e2740c4u,0x4f4da73bu,0x4f800000u))))*0xffffffffu);r5.xyzw=nativeValue35.xyzw;
vec4 nativeValue36=uintBitsToFloat((floatBitsToUint((r5).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r5.xyzw=nativeValue36.xyzw;
vec4 nativeValue37=((r5).yzwy)+((r5).xyzx);r5.xyz=nativeValue37.xyz;
vec4 nativeValue38=((r5).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r5.xyz=nativeValue38.xyz;
vec4 nativeValue39=((r5).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r5.xyz=nativeValue39.xyz;
vec4 nativeValue40=fract((r5).xyzx);r5.xyz=nativeValue40.xyz;
vec4 nativeValue41=((r4).xyzx)*((r5).xyzx);r4.xyz=nativeValue41.xyz;
vec4 nativeValue42=((r4).xxxy)+((r4).xxxy);r2.zw=nativeValue42.zw;
vec4 nativeValue43=((r2).wwww)+((r2).zzzz);r2.z=nativeValue43.z;
vec4 nativeValue44=sourceSat(fma((r4).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r2).zzzz));r2.z=nativeValue44.z;
vec4 nativeValue45=fma((r2).zzzz,uintBitsToFloat(uvec4(0xc0a00000u,0xc0a00000u,0xc0a00000u,0xc0a00000u)),uintBitsToFloat(uvec4(0x41200000u,0x41200000u,0x41200000u,0x41200000u)));r2.z=nativeValue45.z;
vec4 nativeValue46=fma((r2).yyyy,uintBitsToFloat(uvec4(0x2ff8a362u,0x2f29934fu,0xaf9bbbb6u,0xaf9b8117u)),uintBitsToFloat(uvec4(0xbf94a234u,0xbed10300u,0x3f800000u,0x3f75f06fu)));r4.xyzw=nativeValue46.xyzw;
vec4 nativeValue47=((r3).yyyy)*((r3).yyyy);r2.w=nativeValue47.w;
vec4 nativeValue48=fma((r4).xyxx,(r2).wwww,(r4).zwzz);r4.xy=nativeValue48.xy;
vec4 nativeValue49=uintBitsToFloat(uvec4(greaterThanEqual((r2).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x4ec962f1u,0x4f800000u,0x00000000u))))*0xffffffffu);r5.xyz=nativeValue49.xyz;
vec4 nativeValue50=uintBitsToFloat((floatBitsToUint((r5).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r5.xyz=nativeValue50.xyz;
vec4 nativeValue51=((r5).yyyz)+((r5).xxxy);r4.zw=nativeValue51.zw;
vec4 nativeValue52=((r4).zzzw)+(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x358637bdu,0x358637bdu)));r4.zw=nativeValue52.zw;
vec4 nativeValue53=((r4).zzzw)*(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f000000u,0x3f000000u)));r4.zw=nativeValue53.zw;
vec4 nativeValue54=fract((r4).zzzw);r4.zw=nativeValue54.zw;
vec4 nativeValue55=((r4).xyxx)*((r4).zwzz);r4.xy=nativeValue55.xy;
vec4 nativeValue56=((r4).xyxx)+((r4).xyxx);r4.xy=nativeValue56.xy;
vec4 nativeValue57=sourceSat(((r4).yyyy)+((r4).xxxx));r4.x=nativeValue57.x;
vec4 nativeValue58=fma((r4).xxxx,uintBitsToFloat(uvec4(0xc1f00000u,0xc1f00000u,0xc1f00000u,0xc1f00000u)),uintBitsToFloat(uvec4(0x42b40000u,0x42b40000u,0x42b40000u,0x42b40000u)));r4.x=nativeValue58.x;
vec4 nativeValue59=((r4).xxxx)*(uintBitsToFloat(uvec4(0x3c8ef998u,0x3c8ef998u,0x3c8ef998u,0x3c8ef998u)));r4.x=nativeValue59.x;
vec4 nativeValue60=fma((r2).yyyy,uintBitsToFloat(uvec4(0x00000000u,0xafb22225u,0xad2aab04u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0x3eddddd3u,0x3f800000u,0x00000000u)));r4.yz=nativeValue60.yz;
vec4 nativeValue61=sourceSat(fma((r4).yyyy,(r2).wwww,(r4).zzzz));r2.y=nativeValue61.y;
vec4 nativeValue62=fma((r2).yyyy,uintBitsToFloat(uvec4(0xc03cccccu,0xc03cccccu,0xc03cccccu,0xc03cccccu)),uintBitsToFloat(uvec4(0x40466666u,0x40466666u,0x40466666u,0x40466666u)));r2.y=nativeValue62.y;
vec4 nativeValue63=((r2).xxxx)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r1.w=nativeValue63.w;
vec4 nativeValue64=fma((r2).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x2f06f21fu,0x3079e79fu,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0xc039e79fu,0x00000000u)));r4.yz=nativeValue64.yz;
vec4 nativeValue65=uintBitsToFloat(uvec4(greaterThanEqual((r2).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x4f5c28f6u,0x4f800000u,0x00000000u))))*0xffffffffu);r5.xyz=nativeValue65.xyz;
vec4 nativeValue66=uintBitsToFloat((floatBitsToUint((r5).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r5.xyz=nativeValue66.xyz;
vec4 nativeValue67=((r5).yyyz)+((r5).xxxy);r2.xw=nativeValue67.xw;
vec4 nativeValue68=((r2).xxxw)+(uintBitsToFloat(uvec4(0x358637bdu,0x00000000u,0x00000000u,0x358637bdu)));r2.xw=nativeValue68.xw;
vec4 nativeValue69=((r2).xxxw)*(uintBitsToFloat(uvec4(0x3f000000u,0x00000000u,0x00000000u,0x3f000000u)));r2.xw=nativeValue69.xw;
vec4 nativeValue70=fract((r2).xxxw);r2.xw=nativeValue70.xw;
vec4 nativeValue71=((r4).yyyz)*((r2).xxxw);r2.xw=nativeValue71.xw;
vec4 nativeValue72=((r2).xxxw)*(uintBitsToFloat(uvec4(0x40000000u,0x00000000u,0x00000000u,0x40000000u)));r2.xw=nativeValue72.xw;
vec4 nativeValue73=((r2).wwww)+((r2).xxxx);r2.x=nativeValue73.x;
vec4 nativeValue74=sourceSat(((r2).xxxx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu))));r2.x=nativeValue74.x;
vec4 nativeValue75=fma((r2).xxxx,uintBitsToFloat(uvec4(0x3fd33333u,0x3fd33333u,0x3fd33333u,0x3fd33333u)),uintBitsToFloat(uvec4(0x3eb33333u,0x3eb33333u,0x3eb33333u,0x3eb33333u)));r1.z=nativeValue75.z;
vec4 nativeValue76=uintBitsToFloat(floatBitsToUint((r0).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.w=nativeValue76.w;
vec4 nativeValue77=vec4(floatBitsToUint((r0).wwww));r0.w=nativeValue77.w;
vec4 nativeValue78=((r0).wwww)*(uintBitsToFloat(uvec4(0x30c90fdbu,0x30c90fdbu,0x30c90fdbu,0x30c90fdbu)));r0.w=nativeValue78.w;
vec4 nativeAngle79=(r0).wwww;
vec4 nativeValue79=sin(nativeAngle79);r2.x=nativeValue79.x;
vec4 nativeValue80=cos(nativeAngle79);r5.x=nativeValue80.x;
vec4 nativeValue81=((r2).yyyy)*((r2).xxxx);r6.y=nativeValue81.y;
vec4 nativeValue82=((r2).yyyy)*((r5).xxxx);r6.z=nativeValue82.z;
vec4 nativeAngle83=(r4).xxxx;
vec4 nativeValue83=sin(nativeAngle83);r2.x=nativeValue83.x;
vec4 nativeValue84=cos(nativeAngle83);r4.x=nativeValue84.x;
vec4 nativeValue85=vec4(dot(((r6).yzyy).xy,((r6).yzyy).xy));r0.w=nativeValue85.w;
vec4 nativeValue86=sqrt((r0).wwww);r0.w=nativeValue86.w;
vec4 nativeValue87=sourceMax((r0).wwww,uintBitsToFloat(uvec4(0x38d1b717u,0x38d1b717u,0x38d1b717u,0x38d1b717u)));r0.w=nativeValue87.w;
vec4 nativeValue88=((r6).yyyz)/((r0).wwww);r2.yw=nativeValue88.yw;
vec4 nativeValue89=((r2).xxxx)*((r2).yywy);r4.yz=nativeValue89.yz;
vec4 nativeValue90=((r2).zzzz)*((r4).xyzx);r2.xyz=nativeValue90.xyz;
vec4 nativeValue91=((C_cb9[int(floatBitsToInt(r0).z)+0]).zxyz)*((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy);r4.xyz=nativeValue91.xyz;
vec4 nativeValue92=fma((C_cb9[int(floatBitsToInt(r0).z)+0]).yzxy,(C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz,-((r4).xyzx));r4.xyz=nativeValue92.xyz;
vec4 nativeValue93=vec4(dot(((C_cb9[int(floatBitsToInt(r0).z)+0]).xyzx).xyz,((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx).xyz));r0.w=nativeValue93.w;
vec4 nativeValue94=-((r0).wwww);r4.w=nativeValue94.w;
vec4 nativeValue95=(C_cb9[int(floatBitsToInt(r0).z)+0]).xyzx;r5.xyz=nativeValue95.xyz;
vec4 nativeValue96=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r5.w=nativeValue96.w;
vec4 nativeValue97=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r5).xyzw,(r4).xyzw);r4.xyzw=nativeValue97.xyzw;
vec4 nativeValue98=((r4).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz));r5.xyz=nativeValue98.xyz;
vec4 nativeValue99=fma(-((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy),(r4).zxyz,-((r5).xyzx));r5.xyz=nativeValue99.xyz;
vec4 nativeValue100=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r4).xyzx,(r5).xyzx);r4.xyz=nativeValue100.xyz;
vec4 nativeValue101=fma((r4).wwww,-((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx),(r4).xyzx);r4.xyz=nativeValue101.xyz;
vec4 nativeValue102=((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz));r5.xyz=nativeValue102.xyz;
vec4 nativeValue103=fma(-((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy),(C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz,-((r5).xyzx));r5.xyz=nativeValue103.xyz;
vec4 nativeValue104=vec4(dot((-((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx)).xyz,((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx).xyz));r0.w=nativeValue104.w;
vec4 nativeValue105=-((r0).wwww);r7.w=nativeValue105.w;
vec4 nativeValue106=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx,(r5).xyzx);r7.xyz=nativeValue106.xyz;
vec4 nativeValue107=(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x3f800000u)))*((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzw);r5.xyzw=nativeValue107.xyzw;
vec4 nativeValue108=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r5).xyzw,(r7).xyzw);r5.xyzw=nativeValue108.xyzw;
vec4 nativeValue109=((C_cb9[int(floatBitsToInt(r0).y)+0]).zxyz)*((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy);r7.xyz=nativeValue109.xyz;
vec4 nativeValue110=fma((C_cb9[int(floatBitsToInt(r0).y)+0]).yzxy,(C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz,-((r7).xyzx));r7.xyz=nativeValue110.xyz;
vec4 nativeValue111=vec4(dot(((C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx).xyz,((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx).xyz));r0.w=nativeValue111.w;
vec4 nativeValue112=-((r0).wwww);r7.w=nativeValue112.w;
vec4 nativeValue113=(C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx;r8.xyz=nativeValue113.xyz;
vec4 nativeValue114=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r8.w=nativeValue114.w;
vec4 nativeValue115=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r8).xyzw,(r7).xyzw);r7.xyzw=nativeValue115.xyzw;
vec4 nativeValue116=((r7).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz));r8.xyz=nativeValue116.xyz;
vec4 nativeValue117=fma(-((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy),(r7).zxyz,-((r8).xyzx));r8.xyz=nativeValue117.xyz;
vec4 nativeValue118=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r7).xyzx,(r8).xyzx);r7.xyz=nativeValue118.xyz;
vec4 nativeValue119=fma((r7).wwww,-((C_cb9[int(floatBitsToInt(r0).z)+32]).xxyz),(r7).xxyz);r0.yzw=nativeValue119.yzw;
vec4 nativeValue120=((r0).yyzw)+(-((r4).xxyz));r0.yzw=nativeValue120.yzw;
vec4 nativeValue121=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r6.xw=nativeValue121.xw;
vec4 nativeValue122=(-((r5).yzxy))*((r6).zwyz);r4.xyz=nativeValue122.xyz;
vec4 nativeValue123=fma((r6).yzwy,-((r5).zxyz),-((r4).xyzx));r4.xyz=nativeValue123.xyz;
vec4 nativeValue124=vec4(dot(((r6).yzyy).xy,(-((r5).yzyy)).xy));r2.w=nativeValue124.w;
vec4 nativeValue125=-((r2).wwww);r4.w=nativeValue125.w;
vec4 nativeValue126=fma((r5).wwww,(r6).xyzw,(r4).xyzw);r4.xyzw=nativeValue126.xyzw;
vec4 nativeValue127=((r4).yzxy)*((r5).zxyz);r6.xyz=nativeValue127.xyz;
vec4 nativeValue128=fma((r5).yzxy,(r4).zxyz,-((r6).xyzx));r6.xyz=nativeValue128.xyz;
vec4 nativeValue129=fma((r5).wwww,(r4).xyzx,(r6).xyzx);r4.xyz=nativeValue129.xyz;
vec4 nativeValue130=fma((r4).wwww,(r5).xyzx,(r4).xyzx);r4.xyz=nativeValue130.xyz;
vec4 nativeValue131=((r0).yzwy)+((r4).xyzx);r4.xyz=nativeValue131.xyz;
vec4 nativeValue132=((r2).zzxy)*(-((r5).yyzx));r0.yzw=nativeValue132.yzw;
vec4 nativeValue133=fma((r2).yzxy,-((r5).zxyz),-((r0).yzwy));r6.xyz=nativeValue133.xyz;
vec4 nativeValue134=vec4(dot(((r2).xyzx).xyz,(-((r5).xyzx)).xyz));r0.y=nativeValue134.y;
vec4 nativeValue135=-((r0).yyyy);r6.w=nativeValue135.w;
vec4 nativeValue136=((r2).xyzx)*((r5).wwww);r2.xyz=nativeValue136.xyz;
vec4 nativeValue137=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.w=nativeValue137.w;
vec4 nativeValue138=((r2).xyzw)+((r6).xyzw);r2.xyzw=nativeValue138.xyzw;
vec4 nativeValue139=((r2).yyzx)*((r5).zzxy);r0.yzw=nativeValue139.yzw;
vec4 nativeValue140=fma((r5).yyzx,(r2).zzxy,-((r0).yyzw));r0.yzw=nativeValue140.yzw;
vec4 nativeValue141=fma((r5).wwww,(r2).xxyz,(r0).yyzw);r0.yzw=nativeValue141.yzw;
vec4 nativeValue142=fma((r2).wwww,(r5).xyzx,(r0).yzwy);r2.xyz=nativeValue142.xyz;
vec4 nativeValue143=uintBitsToFloat((floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx))<<(floatBitsToUint(uintBitsToFloat(uvec4(0x00000002u,0x00000002u,0x00000002u,0x00000002u)))&uvec4(31u)));r0.y=nativeValue143.y;
vec4 nativeValue144=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint((r0).xxxx)));r0.x=nativeValue144.x;
vec4 nativeValue145=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.w=nativeValue145.w;
uint nativeUavAddress146=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress146<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress146]=(r2).xyzw;
vec4 nativeValue147=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000001u,0x00000002u,0x00000003u)))));r0.yzw=nativeValue147.yzw;
vec4 nativeValue148=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r4.w=nativeValue148.w;
uint nativeUavAddress149=(floatBitsToUint((r0).yyyy)).x;
if(nativeUavAddress149<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress149]=(r4).xyzw;
vec4 nativeValue150=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.x=nativeValue150.x;
uint nativeUavAddress151=(floatBitsToUint((r0).zzzz)).x;
if(nativeUavAddress151<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress151]=(r1).xyzw;
vec4 nativeValue152=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r3.zw=nativeValue152.zw;
uint nativeUavAddress153=(floatBitsToUint((r0).wwww)).x;
if(nativeUavAddress153<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress153]=(r3).xyzw;
}
return;
}

void main(){d2SourceCompute();}
