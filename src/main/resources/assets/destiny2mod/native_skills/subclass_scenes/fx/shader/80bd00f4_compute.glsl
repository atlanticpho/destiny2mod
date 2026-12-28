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
vec4 nativeValue30=((r2).yyyy)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r3.y=nativeValue30.y;
vec4 nativeValue31=uintBitsToFloat(floatBitsToUint((r0).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.w=nativeValue31.w;
vec4 nativeValue32=vec4(floatBitsToUint((r0).wwww));r2.y=nativeValue32.y;
vec4 nativeValue33=uintBitsToFloat(floatBitsToUint((r0).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.w=nativeValue33.w;
vec4 nativeValue34=vec4(floatBitsToUint((r0).wwww));r2.z=nativeValue34.z;
vec4 nativeValue35=((r2).xxyz)*(uintBitsToFloat(uvec4(0x2f800000u,0x00000000u,0x2f800000u,0x2f800000u)));r3.xzw=nativeValue35.xzw;
vec4 nativeValue36=fma((r2).xxxx,uintBitsToFloat(uvec4(0x2e6fbefdu,0x30e2d2d2u,0x2c23d708u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0xc0b83d0au,0x3d4ccccdu,0x00000000u)));r4.xyz=nativeValue36.xyz;
vec4 nativeValue37=uintBitsToFloat(uvec4(greaterThanEqual((r2).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x4f570a3du,0x4f740da2u,0x4f800000u))))*0xffffffffu);r5.xyzw=nativeValue37.xyzw;
vec4 nativeValue38=uintBitsToFloat((floatBitsToUint((r5).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r5.xyzw=nativeValue38.xyzw;
vec4 nativeValue39=((r5).yyzw)+((r5).xxyz);r2.xzw=nativeValue39.xzw;
vec4 nativeValue40=((r2).xxzw)+(uintBitsToFloat(uvec4(0x358637bdu,0x00000000u,0x358637bdu,0x358637bdu)));r2.xzw=nativeValue40.xzw;
vec4 nativeValue41=((r2).xxzw)*(uintBitsToFloat(uvec4(0x3f000000u,0x00000000u,0x3f000000u,0x3f000000u)));r2.xzw=nativeValue41.xzw;
vec4 nativeValue42=fract((r2).xxzw);r2.xzw=nativeValue42.xzw;
vec4 nativeValue43=((r4).xxyx)*((r2).xxzx);r2.xz=nativeValue43.xz;
vec4 nativeValue44=((r2).xxzx)+((r2).xxzx);r2.xz=nativeValue44.xz;
vec4 nativeValue45=((r2).zzzz)+((r2).xxxx);r2.x=nativeValue45.x;
vec4 nativeValue46=sourceSat(fma((r2).wwww,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r2).xxxx));r2.x=nativeValue46.x;
vec4 nativeValue47=fma((r2).xxxx,uintBitsToFloat(uvec4(0x3f666666u,0x3f666666u,0x3f666666u,0x3f666666u)),uintBitsToFloat(uvec4(0x3dcccccdu,0x3dcccccdu,0x3dcccccdu,0x3dcccccdu)));r2.x=nativeValue47.x;
vec4 nativeValue48=fma((r2).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x2e4d373bu,0x30d31be9u)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0xc0b31be9u)));r2.zw=nativeValue48.zw;
vec4 nativeValue49=uintBitsToFloat(uvec4(greaterThanEqual((r2).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x4f600000u,0x00000000u,0x4f800000u))))*0xffffffffu);r4.xyw=nativeValue49.xyw;
vec4 nativeValue50=uintBitsToFloat((floatBitsToUint((r4).xyxw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x3f800000u)))));r4.xyw=nativeValue50.xyw;
vec4 nativeValue51=((r4).ywyy)+((r4).xyxx);r4.xy=nativeValue51.xy;
vec4 nativeValue52=((r4).xyxx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x00000000u,0x00000000u)));r4.xy=nativeValue52.xy;
vec4 nativeValue53=((r4).xyxx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x00000000u,0x00000000u)));r4.xy=nativeValue53.xy;
vec4 nativeValue54=fract((r4).xyxx);r4.xy=nativeValue54.xy;
vec4 nativeValue55=((r2).zzwz)*((r4).xxyx);r2.yz=nativeValue55.yz;
vec4 nativeValue56=((r2).yyzy)*(uintBitsToFloat(uvec4(0x00000000u,0x40000000u,0x40000000u,0x00000000u)));r2.yz=nativeValue56.yz;
vec4 nativeValue57=((r2).zzzz)+((r2).yyyy);r2.y=nativeValue57.y;
vec4 nativeValue58=sourceSat(((r2).yyyy)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu))));r2.y=nativeValue58.y;
vec4 nativeValue59=fma((r2).yyyy,uintBitsToFloat(uvec4(0x41f00000u,0x41f00000u,0x41f00000u,0x41f00000u)),uintBitsToFloat(uvec4(0x42b40000u,0x42b40000u,0x42b40000u,0x42b40000u)));r2.y=nativeValue59.y;
vec4 nativeValue60=((r2).yyyy)*(uintBitsToFloat(uvec4(0x3c8ef998u,0x3c8ef998u,0x3c8ef998u,0x3c8ef998u)));r2.y=nativeValue60.y;
vec4 nativeValue61=uintBitsToFloat(floatBitsToUint((r0).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.w=nativeValue61.w;
vec4 nativeValue62=vec4(floatBitsToUint((r0).wwww));r0.w=nativeValue62.w;
vec4 nativeValue63=((r0).wwww)*(uintBitsToFloat(uvec4(0x30c90fdbu,0x30c90fdbu,0x30c90fdbu,0x30c90fdbu)));r0.w=nativeValue63.w;
vec4 nativeAngle64=(r0).wwww;
vec4 nativeValue64=sin(nativeAngle64);r4.x=nativeValue64.x;
vec4 nativeValue65=cos(nativeAngle64);r5.x=nativeValue65.x;
vec4 nativeValue66=((r4).zzzz)*((r4).xxxx);r6.y=nativeValue66.y;
vec4 nativeValue67=((r4).zzzz)*((r5).xxxx);r6.z=nativeValue67.z;
vec4 nativeAngle68=(r2).yyyy;
vec4 nativeValue68=sin(nativeAngle68);r4.x=nativeValue68.x;
vec4 nativeValue69=cos(nativeAngle68);r5.x=nativeValue69.x;
vec4 nativeValue70=vec4(dot(((r6).yzyy).xy,((r6).yzyy).xy));r0.w=nativeValue70.w;
vec4 nativeValue71=sqrt((r0).wwww);r0.w=nativeValue71.w;
vec4 nativeValue72=sourceMax((r0).wwww,uintBitsToFloat(uvec4(0x38d1b717u,0x38d1b717u,0x38d1b717u,0x38d1b717u)));r0.w=nativeValue72.w;
vec4 nativeValue73=((r6).yyzy)/((r0).wwww);r2.yz=nativeValue73.yz;
vec4 nativeValue74=((r4).xxxx)*((r2).yyzy);r5.yz=nativeValue74.yz;
vec4 nativeValue75=((r2).xxxx)*((r5).xyzx);r2.xyz=nativeValue75.xyz;
vec4 nativeValue76=((C_cb9[int(floatBitsToInt(r0).z)+0]).zxyz)*((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy);r4.xyz=nativeValue76.xyz;
vec4 nativeValue77=fma((C_cb9[int(floatBitsToInt(r0).z)+0]).yzxy,(C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz,-((r4).xyzx));r4.xyz=nativeValue77.xyz;
vec4 nativeValue78=vec4(dot(((C_cb9[int(floatBitsToInt(r0).z)+0]).xyzx).xyz,((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx).xyz));r0.w=nativeValue78.w;
vec4 nativeValue79=-((r0).wwww);r4.w=nativeValue79.w;
vec4 nativeValue80=(C_cb9[int(floatBitsToInt(r0).z)+0]).xyzx;r5.xyz=nativeValue80.xyz;
vec4 nativeValue81=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r5.w=nativeValue81.w;
vec4 nativeValue82=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r5).xyzw,(r4).xyzw);r4.xyzw=nativeValue82.xyzw;
vec4 nativeValue83=((r4).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz));r5.xyz=nativeValue83.xyz;
vec4 nativeValue84=fma(-((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy),(r4).zxyz,-((r5).xyzx));r5.xyz=nativeValue84.xyz;
vec4 nativeValue85=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r4).xyzx,(r5).xyzx);r4.xyz=nativeValue85.xyz;
vec4 nativeValue86=fma((r4).wwww,-((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx),(r4).xyzx);r4.xyz=nativeValue86.xyz;
vec4 nativeValue87=((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz));r5.xyz=nativeValue87.xyz;
vec4 nativeValue88=fma(-((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy),(C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz,-((r5).xyzx));r5.xyz=nativeValue88.xyz;
vec4 nativeValue89=vec4(dot((-((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx)).xyz,((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx).xyz));r0.w=nativeValue89.w;
vec4 nativeValue90=-((r0).wwww);r7.w=nativeValue90.w;
vec4 nativeValue91=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx,(r5).xyzx);r7.xyz=nativeValue91.xyz;
vec4 nativeValue92=(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x3f800000u)))*((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzw);r5.xyzw=nativeValue92.xyzw;
vec4 nativeValue93=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r5).xyzw,(r7).xyzw);r5.xyzw=nativeValue93.xyzw;
vec4 nativeValue94=((C_cb9[int(floatBitsToInt(r0).y)+0]).zxyz)*((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy);r7.xyz=nativeValue94.xyz;
vec4 nativeValue95=fma((C_cb9[int(floatBitsToInt(r0).y)+0]).yzxy,(C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz,-((r7).xyzx));r7.xyz=nativeValue95.xyz;
vec4 nativeValue96=vec4(dot(((C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx).xyz,((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx).xyz));r0.w=nativeValue96.w;
vec4 nativeValue97=-((r0).wwww);r7.w=nativeValue97.w;
vec4 nativeValue98=(C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx;r8.xyz=nativeValue98.xyz;
vec4 nativeValue99=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r8.w=nativeValue99.w;
vec4 nativeValue100=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r8).xyzw,(r7).xyzw);r7.xyzw=nativeValue100.xyzw;
vec4 nativeValue101=((r7).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz));r8.xyz=nativeValue101.xyz;
vec4 nativeValue102=fma(-((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy),(r7).zxyz,-((r8).xyzx));r8.xyz=nativeValue102.xyz;
vec4 nativeValue103=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r7).xyzx,(r8).xyzx);r7.xyz=nativeValue103.xyz;
vec4 nativeValue104=fma((r7).wwww,-((C_cb9[int(floatBitsToInt(r0).z)+32]).xxyz),(r7).xxyz);r0.yzw=nativeValue104.yzw;
vec4 nativeValue105=((r0).yyzw)+(-((r4).xxyz));r0.yzw=nativeValue105.yzw;
vec4 nativeValue106=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r6.xw=nativeValue106.xw;
vec4 nativeValue107=(-((r5).yzxy))*((r6).zwyz);r4.xyz=nativeValue107.xyz;
vec4 nativeValue108=fma((r6).yzwy,-((r5).zxyz),-((r4).xyzx));r4.xyz=nativeValue108.xyz;
vec4 nativeValue109=vec4(dot(((r6).yzyy).xy,(-((r5).yzyy)).xy));r2.w=nativeValue109.w;
vec4 nativeValue110=-((r2).wwww);r4.w=nativeValue110.w;
vec4 nativeValue111=fma((r5).wwww,(r6).xyzw,(r4).xyzw);r4.xyzw=nativeValue111.xyzw;
vec4 nativeValue112=((r4).yzxy)*((r5).zxyz);r6.xyz=nativeValue112.xyz;
vec4 nativeValue113=fma((r5).yzxy,(r4).zxyz,-((r6).xyzx));r6.xyz=nativeValue113.xyz;
vec4 nativeValue114=fma((r5).wwww,(r4).xyzx,(r6).xyzx);r4.xyz=nativeValue114.xyz;
vec4 nativeValue115=fma((r4).wwww,(r5).xyzx,(r4).xyzx);r4.xyz=nativeValue115.xyz;
vec4 nativeValue116=((r0).yzwy)+((r4).xyzx);r4.xyz=nativeValue116.xyz;
vec4 nativeValue117=((r2).zzxy)*(-((r5).yyzx));r0.yzw=nativeValue117.yzw;
vec4 nativeValue118=fma((r2).yzxy,-((r5).zxyz),-((r0).yzwy));r6.xyz=nativeValue118.xyz;
vec4 nativeValue119=vec4(dot(((r2).xyzx).xyz,(-((r5).xyzx)).xyz));r0.y=nativeValue119.y;
vec4 nativeValue120=-((r0).yyyy);r6.w=nativeValue120.w;
vec4 nativeValue121=((r2).xyzx)*((r5).wwww);r2.xyz=nativeValue121.xyz;
vec4 nativeValue122=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.w=nativeValue122.w;
vec4 nativeValue123=((r2).xyzw)+((r6).xyzw);r2.xyzw=nativeValue123.xyzw;
vec4 nativeValue124=((r2).yyzx)*((r5).zzxy);r0.yzw=nativeValue124.yzw;
vec4 nativeValue125=fma((r5).yyzx,(r2).zzxy,-((r0).yyzw));r0.yzw=nativeValue125.yzw;
vec4 nativeValue126=fma((r5).wwww,(r2).xxyz,(r0).yyzw);r0.yzw=nativeValue126.yzw;
vec4 nativeValue127=fma((r2).wwww,(r5).xyzx,(r0).yzwy);r2.xyz=nativeValue127.xyz;
vec4 nativeValue128=uintBitsToFloat((floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx))<<(floatBitsToUint(uintBitsToFloat(uvec4(0x00000002u,0x00000002u,0x00000002u,0x00000002u)))&uvec4(31u)));r0.y=nativeValue128.y;
vec4 nativeValue129=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint((r0).xxxx)));r0.x=nativeValue129.x;
vec4 nativeValue130=uintBitsToFloat(uvec4(0x47c35000u,0x47c35000u,0x47c35000u,0x47c35000u));r2.w=nativeValue130.w;
uint nativeUavAddress131=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress131<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress131]=(r2).xyzw;
vec4 nativeValue132=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000001u,0x00000002u,0x00000003u)))));r0.yzw=nativeValue132.yzw;
vec4 nativeValue133=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r4.w=nativeValue133.w;
uint nativeUavAddress134=(floatBitsToUint((r0).yyyy)).x;
if(nativeUavAddress134<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress134]=(r4).xyzw;
vec4 nativeValue135=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.xyz=nativeValue135.xyz;
uint nativeUavAddress136=(floatBitsToUint((r0).zzzz)).x;
if(nativeUavAddress136<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress136]=(r1).xyzw;
uint nativeUavAddress137=(floatBitsToUint((r0).wwww)).x;
if(nativeUavAddress137<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress137]=(r3).xyzw;
}
return;
}

void main(){d2SourceCompute();}
