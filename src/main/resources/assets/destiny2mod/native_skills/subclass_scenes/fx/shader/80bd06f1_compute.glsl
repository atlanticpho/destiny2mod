#version 430
layout(local_size_x=64,local_size_y=1,local_size_z=1)in;
uniform vec4 C_cb0[91];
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
vec4 r0,r1,r2,r3,r4,r5,r6,r7,r8,r9,r10,r11,r12,r13,r14,r15;
vec4 nativeValue0=(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)))+((C_cb0[88]).xxxx);r0.x=nativeValue0.x;
vec4 nativeValue1=uintBitsToFloat(sourceFtou((r0).xxxx));r0.x=nativeValue1.x;
vec4 nativeValue2=uintBitsToFloat(uvec4(lessThan(floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx),floatBitsToUint((r0).xxxx)))*0xffffffffu);r0.x=nativeValue2.x;
if(floatBitsToUint((r0).xxxx).x!=0u){
vec4 nativeValue3=uintBitsToFloat(sourceFtou((C_cb0[90]).xxxx));r0.x=nativeValue3.x;
vec4 nativeValue4=uintBitsToFloat(sourceFtou((C_cb0[89]).xxxx));r0.y=nativeValue4.y;
vec4 nativeValue5=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000007u,0x00000007u,0x00000007u,0x00000007u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).yyyy));r0.y=nativeValue5.y;
vec4 nativeValue6=sourceLoad_t0(floatBitsToUint((r0).yyyy)).xyzw;r1.xyzw=nativeValue6.xyzw;
vec4 nativeValue7=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000003u,0x00000004u,0x00000005u)))));r2.xyzw=nativeValue7.xyzw;
vec4 nativeValue8=sourceLoad_t0(floatBitsToUint((r2).xxxx)).xyzw;r3.xyzw=nativeValue8.xyzw;
vec4 nativeValue9=sourceLoad_t0(floatBitsToUint((r2).yyyy)).xyzw;r4.xyz=nativeValue9.xyz;
vec4 nativeValue10=sourceLoad_t0(floatBitsToUint((r2).zzzz)).zwxy;r5.xyzw=nativeValue10.xyzw;
vec4 nativeValue11=sourceLoad_t0(floatBitsToUint((r2).wwww)).xyzw;r2.xyzw=nativeValue11.xyzw;
vec4 nativeValue12=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000006u,0x00000006u,0x00000006u,0x00000006u)))));r0.y=nativeValue12.y;
vec4 nativeValue13=sourceLoad_t0(floatBitsToUint((r0).yyyy)).yzxw;r6.z=nativeValue13.z;
vec4 nativeValue14=sourceSat((r5).wyww);r7.xy=nativeValue14.xy;
vec4 nativeValue15=sourceSat((r3).wwww);r0.y=nativeValue15.y;
vec4 nativeValue16=fma((r0).yyyy,uintBitsToFloat(uvec4(0xc1ae1a88u,0x3f1f499du,0x406d2d2cu,0x3ff3bda5u)),uintBitsToFloat(uvec4(0x3ff7dcbeu,0xbfef5608u,0x00000000u,0x3eafce53u)));r8.xyzw=nativeValue16.xyzw;
vec4 nativeValue17=((r0).yyyy)*((r0).yyyy);r0.z=nativeValue17.z;
vec4 nativeValue18=fma((r8).xyxx,(r0).zzzz,(r8).zwzz);r8.xy=nativeValue18.xy;
vec4 nativeValue19=uintBitsToFloat(uvec4(greaterThanEqual((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3e6b851fu,0x3f800000u,0x00000000u))))*0xffffffffu);r9.xyz=nativeValue19.xyz;
vec4 nativeValue20=uintBitsToFloat((floatBitsToUint((r9).xyxz))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x3f800000u)))));r9.xyw=nativeValue20.xyw;
vec4 nativeValue21=((r9).ywwy)+((r9).xywx);r9.xyz=nativeValue21.xyz;
vec4 nativeValue22=((r9).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r9.xyz=nativeValue22.xyz;
vec4 nativeValue23=((r9).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r9.xyz=nativeValue23.xyz;
vec4 nativeValue24=fract((r9).xyzx);r9.xyz=nativeValue24.xyz;
vec4 nativeValue25=((r8).xyxx)*((r9).xyxx);r8.xy=nativeValue25.xy;
vec4 nativeValue26=((r8).xyxx)*(uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x00000000u,0x00000000u)));r8.xy=nativeValue26.xy;
vec4 nativeValue27=((r8).yyyy)+((r8).xxxx);r0.w=nativeValue27.w;
vec4 nativeValue28=fma((r9).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r0).wwww);r0.w=nativeValue28.w;
vec4 nativeValue29=sourceSat(fma((r9).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r0).wwww));r0.w=nativeValue29.w;
vec4 nativeValue30=((r0).wwww)*(uintBitsToFloat(uvec4(0x3f4ccccdu,0x3f4ccccdu,0x3f4ccccdu,0x3f4ccccdu)));r8.z=nativeValue30.z;
vec4 nativeValue31=fma((r0).yyyy,uintBitsToFloat(uvec4(0xc014ba02u,0xbffc11e4u,0x42db0672u,0xc3b711c5u)),uintBitsToFloat(uvec4(0xbf4c49cbu,0x3fc8c3fcu,0xc3560fe6u,0x446ec3afu)));r9.xyzw=nativeValue31.xyzw;
vec4 nativeValue32=fma((r0).yyyy,uintBitsToFloat(uvec4(0x3ffd37a8u,0x3da6c7ebu,0x43064fddu,0xc44d7863u)),uintBitsToFloat(uvec4(0x3e9eb852u,0x3f2b7dfau,0xc1d3ff76u,0x4369c2d2u)));r10.xyzw=nativeValue32.xyzw;
vec4 nativeValue33=fma((r0).yyyy,uintBitsToFloat(uvec4(0x4374c16fu,0x44320f48u,0x3dc63172u,0xbff39ce9u)),uintBitsToFloat(uvec4(0xc434d02eu,0xc368bddau,0x3f4e73a3u,0x3f800000u)));r11.xyzw=nativeValue33.xyzw;
vec4 nativeValue34=fma((r9).xyzw,(r0).zzzz,(r10).xyzw);r9.xyzw=nativeValue34.xyzw;
vec4 nativeValue35=fma((r11).zxzz,(r0).zzzz,(r11).wyww);r10.xy=nativeValue35.xy;
vec4 nativeValue36=uintBitsToFloat(uvec4(greaterThanEqual((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3ebd70a4u,0x3f066666u,0x3f48f5c3u))))*0xffffffffu);r11.xyzw=nativeValue36.xyzw;
vec4 nativeValue37=uintBitsToFloat((floatBitsToUint((r11).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r11.xyzw=nativeValue37.xyzw;
vec4 nativeValue38=uintBitsToFloat(uvec4(greaterThanEqual((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f747ae1u,0x3f800000u))))*0xffffffffu);r10.zw=nativeValue38.zw;
vec4 nativeValue39=uintBitsToFloat((floatBitsToUint((r10).zwzz))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x00000000u)))));r12.xy=nativeValue39.xy;
vec4 nativeValue40=((r11).yzwy)+((r11).xyzx);r11.xyz=nativeValue40.xyz;
vec4 nativeValue41=((r11).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r11.xyz=nativeValue41.xyz;
vec4 nativeValue42=((r11).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r11.xyz=nativeValue42.xyz;
vec4 nativeValue43=fract((r11).xyzx);r11.xyz=nativeValue43.xyz;
vec4 nativeValue44=((r9).xyzx)*((r11).xyzx);r9.xyz=nativeValue44.xyz;
vec4 nativeValue45=((r12).yyyy)+((r12).xyxx);r11.xy=nativeValue45.xy;
vec4 nativeValue46=((r11).xyxx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x00000000u,0x00000000u)));r11.xy=nativeValue46.xy;
vec4 nativeValue47=((r11).xyxx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x00000000u,0x00000000u)));r11.xy=nativeValue47.xy;
vec4 nativeValue48=fract((r11).xyxx);r11.xy=nativeValue48.xy;
vec4 nativeValue49=((r10).yyyy)*((r11).xxxx);r0.w=nativeValue49.w;
vec4 nativeValue50=uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u));r10.y=nativeValue50.y;
vec4 nativeValue51=((r9).xyxx)*((r10).yyyy);r9.xy=nativeValue51.xy;
vec4 nativeValue52=((r0).wwww)*(uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)));r0.w=nativeValue52.w;
vec4 nativeValue53=((r9).yyyy)+((r9).xxxx);r9.x=nativeValue53.x;
vec4 nativeValue54=fma((r10).yyyy,(r9).zzzz,(r9).xxxx);r9.x=nativeValue54.x;
vec4 nativeValue55=fma((r9).wwww,(r11).wwww,(r9).xxxx);r9.x=nativeValue55.x;
vec4 nativeValue56=fma((r11).yyyy,uintBitsToFloat(uvec4(0x40800000u,0x40800000u,0x40800000u,0x40800000u)),(r0).wwww);r0.w=nativeValue56.w;
vec4 nativeValue57=fma((r12).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r0).wwww);r0.w=nativeValue57.w;
vec4 nativeValue58=sourceSat(mix((r9).xxxx,(r0).wwww,notEqual(floatBitsToUint((r10).zzzz),uvec4(0u))));r0.w=nativeValue58.w;
vec4 nativeValue59=((r0).wwww)+(uintBitsToFloat(uvec4(0x80000000u,0xbf000000u,0x00000000u,0x00000000u)));r9.xy=nativeValue59.xy;
vec4 nativeValue60=sourceSat(((r9).xyxx)+((r9).xyxx));r9.xy=nativeValue60.xy;
vec4 nativeValue61=((r9).xyxx)*(uintBitsToFloat(uvec4(0xbdcccccdu,0xbdcccccdu,0x00000000u,0x00000000u)));r9.xy=nativeValue61.xy;
vec4 nativeValue62=vec4(dot((uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x00000000u))).xy,((r9).xyxx).xy));r0.w=nativeValue62.w;
vec4 nativeValue63=((r0).wwww)+(uintBitsToFloat(uvec4(0x3e99999au,0x3e99999au,0x3e99999au,0x3e99999au)));r9.y=nativeValue63.y;
vec4 nativeValue64=fma((r7).xyxx,uintBitsToFloat(uvec4(0x3f333333u,0x3e19999au,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x3e99999au,0xbd4ccccdu,0x00000000u,0x00000000u)));r8.xy=nativeValue64.xy;
vec4 nativeValue65=sourceSat((r10).xxxx);r10.x=nativeValue65.x;
vec4 nativeValue66=fma((r10).xxxx,uintBitsToFloat(uvec4(0x3ffeb852u,0x3ffeb852u,0x3ffeb852u,0x3ffeb852u)),uintBitsToFloat(uvec4(0x3c23d70au,0x3c23d70au,0x3c23d70au,0x3c23d70au)));r10.y=nativeValue66.y;
vec4 nativeValue67=fma((r0).yyyy,uintBitsToFloat(uvec4(0xc0256491u,0x3ed9a262u,0x40133333u,0x400e8a93u)),uintBitsToFloat(uvec4(0xbe58b86bu,0xbfde2774u,0x00000000u,0x3daa9b4au)));r11.xyzw=nativeValue67.xyzw;
vec4 nativeValue68=fma((r11).xyxx,(r0).zzzz,(r11).zwzz);r11.xy=nativeValue68.xy;
vec4 nativeValue69=uintBitsToFloat(uvec4(greaterThanEqual((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3eb851ecu,0x3f800000u,0x00000000u))))*0xffffffffu);r12.xyz=nativeValue69.xyz;
vec4 nativeValue70=uintBitsToFloat((floatBitsToUint((r12).xyxz))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x3f800000u)))));r12.xyw=nativeValue70.xyw;
vec4 nativeValue71=((r12).ywwy)+((r12).xywx);r12.xyz=nativeValue71.xyz;
vec4 nativeValue72=((r12).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r12.xyz=nativeValue72.xyz;
vec4 nativeValue73=((r12).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r12.xyz=nativeValue73.xyz;
vec4 nativeValue74=fract((r12).xyzx);r12.xyz=nativeValue74.xyz;
vec4 nativeValue75=((r11).xyxx)*((r12).xyxx);r11.xy=nativeValue75.xy;
vec4 nativeValue76=((r11).xyxx)*(uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x00000000u,0x00000000u)));r11.xy=nativeValue76.xy;
vec4 nativeValue77=((r11).yyyy)+((r11).xxxx);r0.w=nativeValue77.w;
vec4 nativeValue78=fma((r12).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r0).wwww);r0.w=nativeValue78.w;
vec4 nativeValue79=sourceSat(fma((r12).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r0).wwww));r0.w=nativeValue79.w;
vec4 nativeValue80=((r0).wwww)*(uintBitsToFloat(uvec4(0x3e4ccccdu,0x3e4ccccdu,0x3e4ccccdu,0x3e4ccccdu)));r11.z=nativeValue80.z;
vec4 nativeValue81=fma((r0).yyyy,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),uintBitsToFloat(uvec4(0xc0400000u,0xc0400000u,0xc0400000u,0xc0400000u)));r0.w=nativeValue81.w;
vec4 nativeValue82=fma((r0).wwww,(r0).zzzz,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.w=nativeValue82.w;
vec4 nativeValue83=sourceMax((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r0.w=nativeValue83.w;
vec4 nativeValue84=fma((r0).wwww,uintBitsToFloat(uvec4(0x3ec08314u,0x3ec08314u,0x3ec08314u,0x3ec08314u)),uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.w=nativeValue84.w;
vec4 nativeValue85=fma((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f800000u,0xbf800000u)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x3f800000u)));r12.zw=nativeValue85.zw;
vec4 nativeValue86=sourceSat((r2).xyxx);r13.xy=nativeValue86.xy;
vec4 nativeValue87=fma((r13).xxxx,uintBitsToFloat(uvec4(0xbdccccceu,0x3f595bcdu,0x3fcaed46u,0x00000000u)),uintBitsToFloat(uvec4(0x3e3851ecu,0x00000000u,0xbf15da8cu,0x00000000u)));r14.xyz=nativeValue87.xyz;
vec4 nativeValue88=fma((r0).yyyy,uintBitsToFloat(uvec4(0xbeac37e7u,0xc1b5ff56u,0x411ed80au,0x00000000u)),uintBitsToFloat(uvec4(0xbe8253b9u,0x4178e11cu,0xc1a6c9ceu,0x00000000u)));r15.xyz=nativeValue88.xyz;
vec4 nativeValue89=((r0).zzzz)*((r15).xxxx);r0.w=nativeValue89.w;
vec4 nativeValue90=sourceSat(fma((r0).yyyy,uintBitsToFloat(uvec4(0x3fcba2e8u,0x3fcba2e8u,0x3fcba2e8u,0x3fcba2e8u)),(r0).wwww));r0.w=nativeValue90.w;
vec4 nativeValue91=fma((r0).wwww,uintBitsToFloat(uvec4(0x3f19999au,0x3f19999au,0x3f19999au,0x3f19999au)),uintBitsToFloat(uvec4(0x3ecccccdu,0x3ecccccdu,0x3ecccccdu,0x3ecccccdu)));r0.w=nativeValue91.w;
vec4 nativeValue92=((r0).wwww)*((r14).xxxx);r10.z=nativeValue92.z;
vec4 nativeValue93=fma((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0xbdd79421u,0x413e9f19u)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0xbf7e3876u)));r13.zw=nativeValue93.zw;
vec4 nativeValue94=fma((r15).yyyz,(r0).zzzz,(r13).zzzw);r13.zw=nativeValue94.zw;
vec4 nativeValue95=uintBitsToFloat(uvec4(greaterThanEqual((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3efd70a4u,0x3f800000u,0x00000000u))))*0xffffffffu);r15.xyz=nativeValue95.xyz;
vec4 nativeValue96=uintBitsToFloat((floatBitsToUint((r15).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r15.xyz=nativeValue96.xyz;
vec4 nativeValue97=((r15).yyyz)+((r15).xxxy);r14.xw=nativeValue97.xw;
vec4 nativeValue98=((r14).xxxw)+(uintBitsToFloat(uvec4(0x358637bdu,0x00000000u,0x00000000u,0x358637bdu)));r14.xw=nativeValue98.xw;
vec4 nativeValue99=((r14).xxxw)*(uintBitsToFloat(uvec4(0x3f000000u,0x00000000u,0x00000000u,0x3f000000u)));r14.xw=nativeValue99.xw;
vec4 nativeValue100=fract((r14).xxxw);r14.xw=nativeValue100.xw;
vec4 nativeValue101=((r13).zzzw)*((r14).xxxw);r13.zw=nativeValue101.zw;
vec4 nativeValue102=((r13).zzzw)+((r13).zzzw);r13.zw=nativeValue102.zw;
vec4 nativeValue103=sourceSat(((r13).wwww)+((r13).zzzz));r0.w=nativeValue103.w;
vec4 nativeValue104=uintBitsToFloat(uvec4(greaterThanEqual((r13).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f4b851fu,0x3f800000u))))*0xffffffffu);r13.xzw=nativeValue104.xzw;
vec4 nativeValue105=uintBitsToFloat((floatBitsToUint((r13).xzxw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x3f800000u)))));r15.xyw=nativeValue105.xyw;
vec4 nativeValue106=((r15).yyww)+((r15).xxyw);r13.xzw=nativeValue106.xzw;
vec4 nativeValue107=((r13).xxzw)+(uintBitsToFloat(uvec4(0x358637bdu,0x00000000u,0x358637bdu,0x358637bdu)));r13.xzw=nativeValue107.xzw;
vec4 nativeValue108=((r13).xxzw)*(uintBitsToFloat(uvec4(0x3f000000u,0x00000000u,0x3f000000u,0x3f000000u)));r13.xzw=nativeValue108.xzw;
vec4 nativeValue109=fract((r13).xxzw);r13.xzw=nativeValue109.xzw;
vec4 nativeValue110=((r14).yyzy)*((r13).xxzx);r13.xz=nativeValue110.xz;
vec4 nativeValue111=((r13).xxzx)*(uintBitsToFloat(uvec4(0x40000000u,0x00000000u,0x40000000u,0x00000000u)));r13.xz=nativeValue111.xz;
vec4 nativeValue112=((r13).zzzz)+((r13).xxxx);r7.x=nativeValue112.x;
vec4 nativeValue113=fma((r13).wwww,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r7).xxxx);r7.x=nativeValue113.x;
vec4 nativeValue114=sourceSat(fma((r15).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r7).xxxx));r7.x=nativeValue114.x;
vec4 nativeValue115=fma((r7).xxxx,uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0xbf000000u,0xbf000000u)),uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r7.x=nativeValue115.x;
vec4 nativeValue116=((r0).wwww)*((r7).xxxx);r10.w=nativeValue116.w;
vec4 nativeValue117=fma((r0).yyyy,uintBitsToFloat(uvec4(0xc51e6907u,0x442c6f0eu,0xbf734d38u,0x3ef42a88u)),uintBitsToFloat(uvec4(0x43b0ba6cu,0xc398f59cu,0x4005c411u,0xbf8d9dcbu)));r14.xyzw=nativeValue117.xyzw;
vec4 nativeValue118=fma((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x420c9594u,0xbfc22b30u,0x3f56543fu)),uintBitsToFloat(uvec4(0x00000000u,0xbe14a340u,0x3eba5acdu,0xbe54b7b3u)));r15.xyzw=nativeValue118.xyzw;
vec4 nativeValue119=fma((r14).xyzw,(r0).zzzz,(r15).xyzw);r14.xyzw=nativeValue119.xyzw;
vec4 nativeValue120=uintBitsToFloat(uvec4(greaterThanEqual((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3dcccccdu,0x3e5c28f6u,0x3f28f5c3u))))*0xffffffffu);r15.xyzw=nativeValue120.xyzw;
vec4 nativeValue121=uintBitsToFloat((floatBitsToUint((r15).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r15.xyzw=nativeValue121.xyzw;
vec4 nativeValue122=((r15).yyzw)+((r15).xxyz);r0.yzw=nativeValue122.yzw;
vec4 nativeValue123=((r0).yyzw)+(uintBitsToFloat(uvec4(0x00000000u,0x358637bdu,0x358637bdu,0x358637bdu)));r0.yzw=nativeValue123.yzw;
vec4 nativeValue124=((r0).yyzw)*(uintBitsToFloat(uvec4(0x00000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r0.yzw=nativeValue124.yzw;
vec4 nativeValue125=fract((r0).yyzw);r0.yzw=nativeValue125.yzw;
vec4 nativeValue126=((r14).xxyz)*((r0).yyzw);r0.yzw=nativeValue126.yzw;
vec4 nativeValue127=uintBitsToFloat(uvec4(0x40000000u,0x00000000u,0x3e800000u,0x00000000u));r7.xz=nativeValue127.xz;
vec4 nativeValue128=((r0).yyzy)*((r7).xxxx);r0.yz=nativeValue128.yz;
vec4 nativeValue129=((r0).zzzz)+((r0).yyyy);r0.y=nativeValue129.y;
vec4 nativeValue130=fma((r7).xxxx,(r0).wwww,(r0).yyyy);r0.y=nativeValue130.y;
vec4 nativeValue131=sourceSat(fma((r14).wwww,(r15).wwww,(r0).yyyy));r0.y=nativeValue131.y;
vec4 nativeValue132=fma((r0).yyyy,uintBitsToFloat(uvec4(0x40a00000u,0x40a00000u,0x40a00000u,0x40a00000u)),uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue132.y;
vec4 nativeValue133=((r13).yyyy)+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.z=nativeValue133.z;
vec4 nativeValue134=((r0).zzzz)*((r0).yyyy);r13.x=nativeValue134.x;
vec4 nativeValue135=sourceSat((r6).zzzz);r0.y=nativeValue135.y;
vec4 nativeValue136=((r0).yyyy)*(uintBitsToFloat(uvec4(0x3e4ccccdu,0x3e4ccccdu,0x3e4ccccdu,0x3e4ccccdu)));r13.z=nativeValue136.z;
vec4 nativeValue137=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x0000000du,0x0000000du,0x0000000du,0x0000000du)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).xxxx));r0.x=nativeValue137.x;
vec4 nativeValue138=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r8.w=nativeValue138.w;
uint nativeUavAddress139=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress139<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress139]=(r8).xxzw;
vec4 nativeValue140=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r14.xyzw=nativeValue140.xyzw;
vec4 nativeValue141=(C_cb0[2]).xxxx;r7.w=nativeValue141.w;
uint nativeUavAddress142=(floatBitsToUint((r14).xxxx)).x;
if(nativeUavAddress142<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress142]=(r7).zzyw;
vec4 nativeValue143=(r8).xxxw;r11.xyw=nativeValue143.xyw;
uint nativeUavAddress144=(floatBitsToUint((r14).yyyy)).x;
if(nativeUavAddress144<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress144]=(r11).xyzw;
uint nativeUavAddress145=(floatBitsToUint((r14).zzzz)).x;
if(nativeUavAddress145<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress145]=(r1).xyzw;
uint nativeUavAddress146=(floatBitsToUint((r14).wwww)).x;
if(nativeUavAddress146<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress146]=(r3).xyzw;
vec4 nativeValue147=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000005u,0x00000006u,0x00000007u,0x00000008u)))));r1.xyzw=nativeValue147.xyzw;
uint nativeUavAddress148=(floatBitsToUint((r1).xxxx)).x;
if(nativeUavAddress148<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress148]=(r8).xxzw;
vec4 nativeValue149=(r11).yyyy;r12.xy=nativeValue149.xy;
uint nativeUavAddress150=(floatBitsToUint((r1).yyyy)).x;
if(nativeUavAddress150<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress150]=(r12).xyzw;
vec4 nativeValue151=(r8).zzzz;r4.w=nativeValue151.w;
uint nativeUavAddress152=(floatBitsToUint((r1).zzzz)).x;
if(nativeUavAddress152<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress152]=(r4).xyzw;
vec4 nativeValue153=(r8).xxxy;r9.xw=nativeValue153.xw;
vec4 nativeValue154=(r5).xxxx;r9.z=nativeValue154.z;
uint nativeUavAddress155=(floatBitsToUint((r1).wwww)).x;
if(nativeUavAddress155<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress155]=(r9).xyzw;
vec4 nativeValue156=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000009u,0x0000000au,0x0000000bu,0x0000000cu)))));r1.xyzw=nativeValue156.xyzw;
vec4 nativeValue157=(r7).yyyy;r10.x=nativeValue157.x;
uint nativeUavAddress158=(floatBitsToUint((r1).xxxx)).x;
if(nativeUavAddress158<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress158]=(r10).xyzw;
vec4 nativeValue159=(r5).zzzw;r13.yw=nativeValue159.yw;
uint nativeUavAddress160=(floatBitsToUint((r1).yyyy)).x;
if(nativeUavAddress160<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress160]=(r13).xyzw;
vec4 nativeValue161=(r2).xxxy;r5.zw=nativeValue161.zw;
uint nativeUavAddress162=(floatBitsToUint((r1).zzzz)).x;
if(nativeUavAddress162<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress162]=(r5).xyzw;
vec4 nativeValue163=(r2).zwzz;r6.xy=nativeValue163.xy;
vec4 nativeValue164=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r6.w=nativeValue164.w;
uint nativeUavAddress165=(floatBitsToUint((r1).wwww)).x;
if(nativeUavAddress165<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress165]=(r6).xyzw;
}
return;
}

void main(){d2SourceCompute();}
