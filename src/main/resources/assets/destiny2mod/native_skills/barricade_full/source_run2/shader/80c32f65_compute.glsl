#version 430
layout(local_size_x=64,local_size_y=1,local_size_z=1)in;
uniform vec4 C_cb0[91];
uniform vec4 C_cb13[1];
layout(std430,binding=0)writeonly buffer OriginalUav_u0{vec4 nativeU_u0[];};
uniform samplerBuffer C_t0_load;uniform vec4 C_t0_outOfBounds;
vec4 sourceLoad_t0(uvec4 address){if(address.x>=uint(textureSize(C_t0_load)))return C_t0_outOfBounds;return texelFetch(C_t0_load,int(address.x));}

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
vec4 nativeValue0=(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)))+((C_cb0[88]).xxxx);r0.x=nativeValue0.x;
vec4 nativeValue1=uintBitsToFloat(sourceFtou((r0).xxxx));r0.x=nativeValue1.x;
vec4 nativeValue2=uintBitsToFloat(uvec4(lessThan(floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx),floatBitsToUint((r0).xxxx)))*0xffffffffu);r0.x=nativeValue2.x;
if(floatBitsToUint((r0).xxxx).x!=0u){
vec4 nativeValue3=uintBitsToFloat(sourceFtou((C_cb0[90]).xxxx));r0.x=nativeValue3.x;
vec4 nativeValue4=uintBitsToFloat(sourceFtou((C_cb0[89]).xxxx));r0.y=nativeValue4.y;
vec4 nativeValue5=uintBitsToFloat((floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx))<<(floatBitsToUint(uintBitsToFloat(uvec4(0x00000002u,0x00000002u,0x00000002u,0x00000002u)))&uvec4(31u)));r0.z=nativeValue5.z;
vec4 nativeValue6=uintBitsToFloat((floatBitsToUint((r0).zzzz))+(floatBitsToUint((r0).yyyy)));r0.y=nativeValue6.y;
vec4 nativeValue7=sourceLoad_t0(floatBitsToUint((r0).yyyy)).xyzw;r1.xyzw=nativeValue7.xyzw;
vec4 nativeValue8=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000001u,0x00000002u,0x00000003u)))));r0.yzw=nativeValue8.yzw;
vec4 nativeValue9=sourceLoad_t0(floatBitsToUint((r0).yyyy)).xyzw;r2.xyzw=nativeValue9.xyzw;
vec4 nativeValue10=sourceLoad_t0(floatBitsToUint((r0).zzzz)).xyzw;r3.xyzw=nativeValue10.xyzw;
vec4 nativeValue11=sourceLoad_t0(floatBitsToUint((r0).wwww)).yzxw;r4.z=nativeValue11.z;
vec4 nativeValue12=sourceSat((r3).wwww);r0.y=nativeValue12.y;
vec4 nativeValue13=((r0).yyyy)+(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r5.y=nativeValue13.y;
vec4 nativeValue14=fma((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0xbe588e37u,0xc0047dbfu)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3fa40d45u,0x3f800000u)));r0.zw=nativeValue14.zw;
vec4 nativeValue15=((r0).yyyy)*((r0).yyyy);r0.y=nativeValue15.y;
vec4 nativeValue16=sourceSat(fma((r0).zzzz,(r0).yyyy,(r0).wwww));r0.y=nativeValue16.y;
vec4 nativeValue17=fma((r0).yyyy,uintBitsToFloat(uvec4(0x3b03126eu,0x3b03126eu,0x3b03126eu,0x3b03126eu)),uintBitsToFloat(uvec4(0x3b449ba6u,0x3b449ba6u,0x3b449ba6u,0x3b449ba6u)));r0.y=nativeValue17.y;
vec4 nativeValue18=sourceSat((r1).wwww);r0.z=nativeValue18.z;
vec4 nativeValue19=fma((r0).zzzz,uintBitsToFloat(uvec4(0xc35f110au,0x40802d84u,0x3e19999au,0x401ef0c3u)),uintBitsToFloat(uvec4(0x42899350u,0xc0e80078u,0x00000000u,0x3f42d491u)));r6.xyzw=nativeValue19.xyzw;
vec4 nativeValue20=((r0).zzzz)*((r0).zzzz);r0.w=nativeValue20.w;
vec4 nativeValue21=fma((r6).xyxx,(r0).wwww,(r6).zwzz);r6.xy=nativeValue21.xy;
vec4 nativeValue22=uintBitsToFloat(uvec4(greaterThanEqual((r0).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x3e53a084u,0x3f800000u,0x00000000u))))*0xffffffffu);r7.xyz=nativeValue22.xyz;
vec4 nativeValue23=uintBitsToFloat((floatBitsToUint((r7).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r7.xyz=nativeValue23.xyz;
vec4 nativeValue24=((r7).yyyz)+((r7).xxxy);r6.zw=nativeValue24.zw;
vec4 nativeValue25=((r6).zzzw)+(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x358637bdu,0x358637bdu)));r6.zw=nativeValue25.zw;
vec4 nativeValue26=((r6).zzzw)*(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f000000u,0x3f000000u)));r6.zw=nativeValue26.zw;
vec4 nativeValue27=fract((r6).zzzw);r6.zw=nativeValue27.zw;
vec4 nativeValue28=((r6).xyxx)*((r6).zwzz);r6.xy=nativeValue28.xy;
vec4 nativeValue29=((r6).xyxx)+((r6).xyxx);r6.xy=nativeValue29.xy;
vec4 nativeValue30=sourceSat(((r6).yyyy)+((r6).xxxx));r6.x=nativeValue30.x;
vec4 nativeValue31=((r0).yyyy)*((r6).xxxx);r0.y=nativeValue31.y;
vec4 nativeValue32=sourceSat(fma((C_cb0[5]).yyyy,uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)),uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0xbf000000u,0xbf000000u))));r6.x=nativeValue32.x;
vec4 nativeValue33=fma((r6).xxxx,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)),uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r6.x=nativeValue33.x;
vec4 nativeValue34=((r0).yyyy)*((r6).xxxx);r5.z=nativeValue34.z;
vec4 nativeValue35=sourceSat((r4).zzzz);r0.y=nativeValue35.y;
vec4 nativeValue36=fma((r0).yyyy,uintBitsToFloat(uvec4(0xbfb27a18u,0x427377a2u,0x00000000u,0x431013ffu)),uintBitsToFloat(uvec4(0x4040243eu,0xc3251bc8u,0x00000000u,0xc21f587au)));r6.xyzw=nativeValue36.xyzw;
vec4 nativeValue37=((r0).yyyy)*((r0).yyyy);r7.x=nativeValue37.x;
vec4 nativeValue38=fma((r6).xyxx,(r7).xxxx,(r6).zwzz);r6.xy=nativeValue38.xy;
vec4 nativeValue39=uintBitsToFloat(uvec4(greaterThanEqual((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3f340da2u,0x3f800000u,0x00000000u))))*0xffffffffu);r7.xyz=nativeValue39.xyz;
vec4 nativeValue40=uintBitsToFloat((floatBitsToUint((r7).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r7.xyz=nativeValue40.xyz;
vec4 nativeValue41=((r7).yyyz)+((r7).xxxy);r6.zw=nativeValue41.zw;
vec4 nativeValue42=((r6).zzzw)+(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x358637bdu,0x358637bdu)));r6.zw=nativeValue42.zw;
vec4 nativeValue43=((r6).zzzw)*(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f000000u,0x3f000000u)));r6.zw=nativeValue43.zw;
vec4 nativeValue44=fract((r6).zzzw);r6.zw=nativeValue44.zw;
vec4 nativeValue45=((r6).xyxx)*((r6).zwzz);r6.xy=nativeValue45.xy;
vec4 nativeValue46=((r6).xyxx)+((r6).xyxx);r6.xy=nativeValue46.xy;
vec4 nativeValue47=sourceSat(((r6).yyyy)+((r6).xxxx));r0.y=nativeValue47.y;
vec4 nativeValue48=((r0).yyyy)*(uintBitsToFloat(uvec4(0x42200000u,0x42200000u,0x42200000u,0x42200000u)));r0.y=nativeValue48.y;
vec4 nativeValue49=fma((r0).zzzz,uintBitsToFloat(uvec4(0x3fe9e332u,0x43526233u,0xc1b3be9cu,0x00000000u)),uintBitsToFloat(uvec4(0x3f011783u,0xc3edc5c9u,0x42910780u,0x00000000u)));r6.xyz=nativeValue49.xyz;
vec4 nativeValue50=fma((r0).zzzz,uintBitsToFloat(uvec4(0x3f08fb87u,0x43b0281cu,0xc29b543au,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0xc2a9a69cu,0x41dcf194u,0x00000000u)));r7.xyz=nativeValue50.xyz;
vec4 nativeValue51=fma((r6).xyzx,(r0).wwww,(r7).xyzx);r6.xyz=nativeValue51.xyz;
vec4 nativeValue52=uintBitsToFloat(uvec4(greaterThanEqual((r0).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x3f21ba1bu,0x3f47ec78u,0x3f800000u))))*0xffffffffu);r7.xyzw=nativeValue52.xyzw;
vec4 nativeValue53=uintBitsToFloat((floatBitsToUint((r7).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r7.xyzw=nativeValue53.xyzw;
vec4 nativeValue54=((r7).yzwy)+((r7).xyzx);r7.xyz=nativeValue54.xyz;
vec4 nativeValue55=((r7).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r7.xyz=nativeValue55.xyz;
vec4 nativeValue56=((r7).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r7.xyz=nativeValue56.xyz;
vec4 nativeValue57=fract((r7).xyzx);r7.xyz=nativeValue57.xyz;
vec4 nativeValue58=((r6).xyzx)*((r7).xyzx);r6.xyz=nativeValue58.xyz;
vec4 nativeValue59=((r6).xyxx)+((r6).xyxx);r6.xy=nativeValue59.xy;
vec4 nativeValue60=((r6).yyyy)+((r6).xxxx);r6.x=nativeValue60.x;
vec4 nativeValue61=sourceSat(fma((r6).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r6).xxxx));r6.x=nativeValue61.x;
vec4 nativeValue62=((r0).yyyy)*((r6).xxxx);r0.y=nativeValue62.y;
vec4 nativeValue63=sourceSat((uintBitsToFloat(uvec4(0x3e4ccccdu,0x3e4ccccdu,0x3e4ccccdu,0x3e4ccccdu)))*((C_cb0[2]).xxxx));r6.x=nativeValue63.x;
vec4 nativeValue64=fma((r6).xxxx,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)),uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r6.y=nativeValue64.y;
vec4 nativeValue65=((r6).xxxx)*((r6).xxxx);r6.x=nativeValue65.x;
vec4 nativeValue66=((r6).xxxx)*((r6).yyyy);r6.x=nativeValue66.x;
vec4 nativeValue67=fma((r6).xxxx,uintBitsToFloat(uvec4(0xc21c0000u,0xc21c0000u,0xc21c0000u,0xc21c0000u)),uintBitsToFloat(uvec4(0x42200000u,0x42200000u,0x42200000u,0x42200000u)));r6.x=nativeValue67.x;
vec4 nativeValue68=((r0).yyyy)*((r6).xxxx);r5.w=nativeValue68.w;
vec4 nativeValue69=fma((C_cb13[0]).xxxx,uintBitsToFloat(uvec4(0x3fb6c8b4u,0x3eb6c8b4u,0x3e483934u,0x3dde60e5u)),uintBitsToFloat(uvec4(0x3f6b851fu,0x3ea8f5c3u,0x3e851eb8u,0x3f0a3d71u)));r6.xyzw=nativeValue69.xyzw;
vec4 nativeValue70=fma((C_cb13[0]).xxxx,uintBitsToFloat(uvec4(0x3f23f7cfu,0x3f8a6e97u,0x3e0bc6a7u,0x3e9be76cu)),uintBitsToFloat(uvec4(0x3df5c28fu,0x3ebd70a4u,0x3e23d70au,0x3f4a3d71u)));r7.xyzw=nativeValue70.xyzw;
vec4 nativeValue71=roundEven((r6).xyzw);r8.xyzw=nativeValue71.xyzw;
vec4 nativeValue72=((r6).xyzw)+(-((r8).xyzw));r6.xyzw=nativeValue72.xyzw;
vec4 nativeValue73=fma(abs((r6).xyzw),uintBitsToFloat(uvec4(0xc1800000u,0xc1800000u,0xc1800000u,0xc1800000u)),uintBitsToFloat(uvec4(0x41000000u,0x41000000u,0x41000000u,0x41000000u)));r8.xyzw=nativeValue73.xyzw;
vec4 nativeValue74=((r6).xyzw)*((r8).xyzw);r6.xyzw=nativeValue74.xyzw;
vec4 nativeValue75=roundEven((r7).xyzw);r8.xyzw=nativeValue75.xyzw;
vec4 nativeValue76=((r7).xyzw)+(-((r8).xyzw));r7.xyzw=nativeValue76.xyzw;
vec4 nativeValue77=fma(abs((r7).xyzw),uintBitsToFloat(uvec4(0xc1800000u,0xc1800000u,0xc1800000u,0xc1800000u)),uintBitsToFloat(uvec4(0x41000000u,0x41000000u,0x41000000u,0x41000000u)));r8.xyzw=nativeValue77.xyzw;
vec4 nativeValue78=((r7).xyzw)*((r8).xyzw);r7.xyzw=nativeValue78.xyzw;
vec4 nativeValue79=((r7).xyzw)*(uintBitsToFloat(uvec4(0x3ca3d70au,0x3ca3d70au,0x3e8f5c29u,0x3e8f5c29u)));r7.xyzw=nativeValue79.xyzw;
vec4 nativeValue80=vec4(dot(((r6).xyzw).xyzw,((r7).xyzw).xyzw));r0.y=nativeValue80.y;
vec4 nativeValue81=sourceSat(((r0).yyyy)+(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u))));r0.y=nativeValue81.y;
vec4 nativeValue82=((r0).yyyy)+(uintBitsToFloat(uvec4(0x80000000u,0xbf000000u,0x00000000u,0x00000000u)));r6.xy=nativeValue82.xy;
vec4 nativeValue83=sourceSat(((r6).xyxx)+((r6).xyxx));r6.xy=nativeValue83.xy;
vec4 nativeValue84=((r6).xyxy)*(uintBitsToFloat(uvec4(0xbe8cd91fu,0xbe7cd142u,0xbe170eb2u,0x3d24a9ceu)));r7.xyzw=nativeValue84.xyzw;
vec4 nativeValue85=((r6).xyxx)*(uintBitsToFloat(uvec4(0xbf23beecu,0x3f23beecu,0x00000000u,0x00000000u)));r6.xy=nativeValue85.xy;
vec4 nativeValue86=vec4(dot((uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x00000000u))).xy,((r7).xyxx).xy));r8.x=nativeValue86.x;
vec4 nativeValue87=vec4(dot((uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x00000000u))).xy,((r7).zwzz).xy));r8.y=nativeValue87.y;
vec4 nativeValue88=vec4(dot((uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x00000000u))).xy,((r6).xyxx).xy));r8.z=nativeValue88.z;
vec4 nativeValue89=((r8).xyzx)+(uintBitsToFloat(uvec4(0x3f572d2cu,0x3f1dbf16u,0x3f800000u,0x00000000u)));r6.xyz=nativeValue89.xyz;
vec4 nativeValue90=fma((r0).zzzz,uintBitsToFloat(uvec4(0x3dee043au,0xc09ed606u,0x00000000u,0xc08fdbcbu)),uintBitsToFloat(uvec4(0xbd0ba301u,0x411dd2c9u,0x00000000u,0x3f1861fau)));r7.xyzw=nativeValue90.xyzw;
vec4 nativeValue91=fma((r7).xxxy,(r0).wwww,(r7).zzzw);r0.yw=nativeValue91.yw;
vec4 nativeValue92=uintBitsToFloat(uvec4(greaterThanEqual((r0).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x3e962fbeu,0x3f800000u,0x00000000u))))*0xffffffffu);r7.xyz=nativeValue92.xyz;
vec4 nativeValue93=uintBitsToFloat((floatBitsToUint((r7).xyxz))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x3f800000u)))));r7.xyw=nativeValue93.xyw;
vec4 nativeValue94=((r7).ywwy)+((r7).xywx);r7.xyz=nativeValue94.xyz;
vec4 nativeValue95=((r7).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r7.xyz=nativeValue95.xyz;
vec4 nativeValue96=((r7).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r7.xyz=nativeValue96.xyz;
vec4 nativeValue97=fract((r7).xyzx);r7.xyz=nativeValue97.xyz;
vec4 nativeValue98=((r0).yywy)*((r7).xxyx);r0.yz=nativeValue98.yz;
vec4 nativeValue99=((r0).yyzy)*(uintBitsToFloat(uvec4(0x00000000u,0x40000000u,0x40000000u,0x00000000u)));r0.yz=nativeValue99.yz;
vec4 nativeValue100=((r0).zzzz)+((r0).yyyy);r0.y=nativeValue100.y;
vec4 nativeValue101=fma((r7).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r0).yyyy);r0.y=nativeValue101.y;
vec4 nativeValue102=sourceSat(fma((r7).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r0).yyyy));r0.y=nativeValue102.y;
vec4 nativeValue103=(-((r6).xyzx))+(uintBitsToFloat(uvec4(0x3dfa2403u,0x3ebb8583u,0x3f800000u,0x00000000u)));r7.xyz=nativeValue103.xyz;
vec4 nativeValue104=fma((r0).yyyy,(r7).xxyz,(r6).xxyz);r0.yzw=nativeValue104.yzw;
vec4 nativeValue105=sourceSat((C_cb0[3]).xxxx);r6.x=nativeValue105.x;
vec4 nativeValue106=((r0).yyzw)+(uintBitsToFloat(uvec4(0x00000000u,0xbe7a6c5du,0xbdee13f5u,0xbe04eb14u)));r0.yzw=nativeValue106.yzw;
vec4 nativeValue107=fma((r6).xxxx,(r0).yzwy,uintBitsToFloat(uvec4(0x3e7a6c5du,0x3dee13f5u,0x3e04eb14u,0x00000000u)));r6.xyz=nativeValue107.xyz;
vec4 nativeValue108=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000005u,0x00000005u,0x00000005u,0x00000005u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).xxxx));r0.x=nativeValue108.x;
uint nativeUavAddress109=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress109<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress109]=(r1).xyzw;
vec4 nativeValue110=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r1.xyzw=nativeValue110.xyzw;
uint nativeUavAddress111=(floatBitsToUint((r1).xxxx)).x;
if(nativeUavAddress111<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress111]=(r2).xyzw;
vec4 nativeValue112=(r3).xxxx;r6.w=nativeValue112.w;
uint nativeUavAddress113=(floatBitsToUint((r1).yyyy)).x;
if(nativeUavAddress113<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress113]=(r6).xyzw;
vec4 nativeValue114=(r3).yyyy;r5.x=nativeValue114.x;
uint nativeUavAddress115=(floatBitsToUint((r1).zzzz)).x;
if(nativeUavAddress115<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress115]=(r5).xyzw;
vec4 nativeValue116=(r3).zwzz;r4.xy=nativeValue116.xy;
vec4 nativeValue117=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r4.w=nativeValue117.w;
uint nativeUavAddress118=(floatBitsToUint((r1).wwww)).x;
if(nativeUavAddress118<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress118]=(r4).xyzw;
}
return;
}

void main(){d2SourceCompute();}
