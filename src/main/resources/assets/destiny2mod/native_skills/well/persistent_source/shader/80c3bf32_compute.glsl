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
vec4 r0,r1,r2,r3,r4,r5,r6,r7,r8,r9,r10,r11;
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
vec4 nativeValue11=sourceLoad_t0(floatBitsToUint((r0).wwww)).zxyw;r4.yz=nativeValue11.yz;
vec4 nativeValue12=sourceSat((r2).wwww);r5.x=nativeValue12.x;
vec4 nativeValue13=sourceSat((r4).yzzz);r6.xyzw=nativeValue13.xyzw;
vec4 nativeValue14=((r6).xxxx)*(uintBitsToFloat(uvec4(0x41100000u,0x41100000u,0x41100000u,0x41100000u)));r0.y=nativeValue14.y;
vec4 nativeValue15=fma((r5).xxxx,uintBitsToFloat(uvec4(0xbeb33333u,0xbeb33333u,0xbeb33333u,0xbeb33333u)),(r0).yyyy);r0.y=nativeValue15.y;
vec4 nativeValue16=((r0).yyyy)+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r7.z=nativeValue16.z;
vec4 nativeValue17=fma((r5).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x42412e50u,0x3f025871u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0x417cca78u,0xc0163e14u,0x00000000u)));r0.yz=nativeValue17.yz;
vec4 nativeValue18=fma((r5).xxxx,uintBitsToFloat(uvec4(0xc122aaabu,0x405d4092u,0x3f960000u,0xc0da2e8eu)),uintBitsToFloat(uvec4(0x3f800000u,0xbf1e6267u,0x00000000u,0x40da2e8eu)));r8.xyzw=nativeValue18.xyzw;
vec4 nativeValue19=((r5).xxxx)*((r5).xxxx);r0.w=nativeValue19.w;
vec4 nativeValue20=fma((r0).yyzy,(r0).wwww,(r8).xxyx);r0.yz=nativeValue20.yz;
vec4 nativeValue21=uintBitsToFloat(uvec4(greaterThanEqual((r5).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x3e53a084u,0x3f800000u,0x00000000u))))*0xffffffffu);r9.xyz=nativeValue21.xyz;
vec4 nativeValue22=uintBitsToFloat((floatBitsToUint((r9).xyxz))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x3f800000u)))));r9.xyw=nativeValue22.xyw;
vec4 nativeValue23=((r9).ywwy)+((r9).xywx);r9.xyz=nativeValue23.xyz;
vec4 nativeValue24=((r9).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r9.xyz=nativeValue24.xyz;
vec4 nativeValue25=((r9).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r9.xyz=nativeValue25.xyz;
vec4 nativeValue26=fract((r9).xyzx);r9.xyz=nativeValue26.xyz;
vec4 nativeValue27=((r0).yyzy)*((r9).xxyx);r0.yz=nativeValue27.yz;
vec4 nativeValue28=((r0).yyzy)*(uintBitsToFloat(uvec4(0x00000000u,0x40000000u,0x40000000u,0x00000000u)));r0.yz=nativeValue28.yz;
vec4 nativeValue29=((r0).zzzz)+((r0).yyyy);r0.y=nativeValue29.y;
vec4 nativeValue30=fma((r9).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r0).yyyy);r0.y=nativeValue30.y;
vec4 nativeValue31=sourceSat(fma((r9).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r0).yyyy));r0.y=nativeValue31.y;
vec4 nativeValue32=fma((r0).yyyy,uintBitsToFloat(uvec4(0x3e999999u,0x3e999999u,0x3e999999u,0x3e999999u)),uintBitsToFloat(uvec4(0x3ecccccdu,0x3ecccccdu,0x3ecccccdu,0x3ecccccdu)));r9.w=nativeValue32.w;
vec4 nativeValue33=uintBitsToFloat(uvec4(greaterThanEqual((r5).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x3f5a7408u,0x3f800000u,0x00000000u))))*0xffffffffu);r10.xyz=nativeValue33.xyz;
vec4 nativeValue34=uintBitsToFloat((floatBitsToUint((r10).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r10.xyz=nativeValue34.xyz;
vec4 nativeValue35=((r10).yyzy)+((r10).xxyx);r0.yz=nativeValue35.yz;
vec4 nativeValue36=((r0).yyzy)+(uintBitsToFloat(uvec4(0x00000000u,0x358637bdu,0x358637bdu,0x00000000u)));r0.yz=nativeValue36.yz;
vec4 nativeValue37=((r0).yyzy)*(uintBitsToFloat(uvec4(0x00000000u,0x3f000000u,0x3f000000u,0x00000000u)));r0.yz=nativeValue37.yz;
vec4 nativeValue38=fract((r0).yyzy);r0.yz=nativeValue38.yz;
vec4 nativeValue39=((r8).zzwz)*((r0).yyzy);r0.yz=nativeValue39.yz;
vec4 nativeValue40=((r0).yyzy)+((r0).yyzy);r0.yz=nativeValue40.yz;
vec4 nativeValue41=((r0).zzzz)+((r0).yyyy);r0.y=nativeValue41.y;
vec4 nativeValue42=sourceMin((r0).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue42.y;
vec4 nativeValue43=fma((r0).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0x00000000u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x3fc00000u,0x3f800000u,0x3f800000u,0x00000000u)));r8.xyz=nativeValue43.xyz;
vec4 nativeValue44=fma((r6).yzwy,uintBitsToFloat(uvec4(0x3f000000u,0x3e4cccd0u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)));r10.xyz=nativeValue44.xyz;
vec4 nativeValue45=((r8).xyzx)*((r10).xyzx);r8.xyz=nativeValue45.xyz;
vec4 nativeValue46=fma((r6).wwww,uintBitsToFloat(uvec4(0x3e000000u,0x3e000000u,0x3e000000u,0x3e000000u)),uintBitsToFloat(uvec4(0x3d99999au,0x3d99999au,0x3d99999au,0x3d99999au)));r0.y=nativeValue46.y;
vec4 nativeValue47=sourceSat(fma((C_cb0[5]).xxxx,uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)),uintBitsToFloat(uvec4(0xbe800000u,0xbe800000u,0xbe800000u,0xbe800000u))));r0.z=nativeValue47.z;
vec4 nativeValue48=fma((r0).zzzz,uintBitsToFloat(uvec4(0x3f59999au,0x3f59999au,0x3f59999au,0x3f59999au)),uintBitsToFloat(uvec4(0x3e19999au,0x3e19999au,0x3e19999au,0x3e19999au)));r0.z=nativeValue48.z;
vec4 nativeValue49=((r0).zzzz)*((r0).yyyy);r10.x=nativeValue49.x;
vec4 nativeValue50=fma((r5).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x4555c69fu,0x3ed39581u,0x3ed2d4b2u)),uintBitsToFloat(uvec4(0x00000000u,0xc3aab4bau,0x3f167610u,0x3f169479u)));r6.yzw=nativeValue50.yzw;
vec4 nativeValue51=fma((r5).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x38627e0fu,0x379f6230u,0x00000000u)),uintBitsToFloat(uvec4(0x3f01b4eeu,0xb60637bdu,0xb60637bdu,0x00000000u)));r11.xyz=nativeValue51.xyz;
vec4 nativeValue52=fma((r6).yyzw,(r0).wwww,(r11).xxyz);r6.yzw=nativeValue52.yzw;
vec4 nativeValue53=uintBitsToFloat(uvec4(greaterThanEqual((r5).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x3d8888b5u,0x3e2740c4u,0x3f800000u))))*0xffffffffu);r11.xyzw=nativeValue53.xyzw;
vec4 nativeValue54=uintBitsToFloat((floatBitsToUint((r11).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r11.xyzw=nativeValue54.xyzw;
vec4 nativeValue55=((r11).yzwy)+((r11).xyzx);r11.xyz=nativeValue55.xyz;
vec4 nativeValue56=((r11).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r11.xyz=nativeValue56.xyz;
vec4 nativeValue57=((r11).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r11.xyz=nativeValue57.xyz;
vec4 nativeValue58=fract((r11).xyzx);r11.xyz=nativeValue58.xyz;
vec4 nativeValue59=((r6).yyzw)*((r11).xxyz);r6.yzw=nativeValue59.yzw;
vec4 nativeValue60=((r6).yyzy)*(uintBitsToFloat(uvec4(0x00000000u,0x40000000u,0x40000000u,0x00000000u)));r0.yz=nativeValue60.yz;
vec4 nativeValue61=((r0).zzzz)+((r0).yyyy);r0.y=nativeValue61.y;
vec4 nativeValue62=fma((r6).wwww,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r0).yyyy);r0.y=nativeValue62.y;
vec4 nativeValue63=sourceSat(fma((r11).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r0).yyyy));r0.y=nativeValue63.y;
vec4 nativeValue64=((r0).yyyy)*(uintBitsToFloat(uvec4(0xbef2b021u,0xbef2b021u,0xbef2b021u,0xbef2b021u)));r10.y=nativeValue64.y;
vec4 nativeValue65=fma((r5).xxxx,uintBitsToFloat(uvec4(0x00000000u,0xc37a02a2u,0x4460ffe6u,0x408a61d0u)),uintBitsToFloat(uvec4(0x00000000u,0x42962daau,0xc4117fefu,0xc0fe9f7du)));r6.yzw=nativeValue65.yzw;
vec4 nativeValue66=fma((r5).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x42fa3d54u,0x403c331au,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0xc0fe1229u,0x3f312104u,0x00000000u)));r11.xyz=nativeValue66.xyz;
vec4 nativeValue67=fma((r6).yyzw,(r0).wwww,(r11).xxyz);r6.yzw=nativeValue67.yzw;
vec4 nativeValue68=uintBitsToFloat(uvec4(greaterThanEqual((r5).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x3e45f916u,0x3e681b65u,0x3f800000u))))*0xffffffffu);r11.xyzw=nativeValue68.xyzw;
vec4 nativeValue69=uintBitsToFloat((floatBitsToUint((r11).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r11.xyzw=nativeValue69.xyzw;
vec4 nativeValue70=((r11).yzwy)+((r11).xyzx);r11.xyz=nativeValue70.xyz;
vec4 nativeValue71=((r11).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r11.xyz=nativeValue71.xyz;
vec4 nativeValue72=((r11).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r11.xyz=nativeValue72.xyz;
vec4 nativeValue73=fract((r11).xyzx);r11.xyz=nativeValue73.xyz;
vec4 nativeValue74=((r6).yyzw)*((r11).xxyz);r6.yzw=nativeValue74.yzw;
vec4 nativeValue75=((r6).yyzy)+((r6).yyzy);r0.yz=nativeValue75.yz;
vec4 nativeValue76=((r0).zzzz)+((r0).yyyy);r0.y=nativeValue76.y;
vec4 nativeValue77=sourceSat(fma((r6).wwww,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r0).yyyy));r0.y=nativeValue77.y;
vec4 nativeValue78=sourceSat((C_cb0[5]).zzzz);r0.z=nativeValue78.z;
vec4 nativeValue79=((r0).zzzz)+(uintBitsToFloat(uvec4(0xc0000000u,0xc0000000u,0xc0000000u,0xc0000000u)));r6.y=nativeValue79.y;
vec4 nativeValue80=((r0).zzzz)*((r0).zzzz);r0.z=nativeValue80.z;
vec4 nativeValue81=fma((r6).yyyy,(r0).zzzz,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.z=nativeValue81.z;
vec4 nativeValue82=sourceMax((r0).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r0.z=nativeValue82.z;
vec4 nativeValue83=((r0).zzzz)*((r0).yyyy);r10.z=nativeValue83.z;
vec4 nativeValue84=sourceSat((C_cb0[2]).xxxx);r0.y=nativeValue84.y;
vec4 nativeValue85=fma((r5).xxxx,uintBitsToFloat(uvec4(0x00000000u,0xc75e58e6u,0xc296db72u,0x400ebf12u)),uintBitsToFloat(uvec4(0x00000000u,0x4534eba1u,0x415d41dbu,0xc05c1fdeu)));r6.yzw=nativeValue85.yzw;
vec4 nativeValue86=fma((r5).xxxx,uintBitsToFloat(uvec4(0xc04fb589u,0xbf2ba451u,0x3e4027d9u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0x3f814068u,0x3f82bc94u,0x00000000u)));r11.xyz=nativeValue86.xyz;
vec4 nativeValue87=fma((r6).yyzw,(r0).wwww,(r11).xxyz);r6.yzw=nativeValue87.yzw;
vec4 nativeValue88=uintBitsToFloat(uvec4(greaterThanEqual((r5).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x3d08882fu,0x3deeef1cu,0x3f800000u))))*0xffffffffu);r11.xyzw=nativeValue88.xyzw;
vec4 nativeValue89=uintBitsToFloat((floatBitsToUint((r11).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r11.xyzw=nativeValue89.xyzw;
vec4 nativeValue90=((r11).yzwy)+((r11).xyzx);r11.xyz=nativeValue90.xyz;
vec4 nativeValue91=((r11).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r11.xyz=nativeValue91.xyz;
vec4 nativeValue92=((r11).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r11.xyz=nativeValue92.xyz;
vec4 nativeValue93=fract((r11).xyzx);r11.xyz=nativeValue93.xyz;
vec4 nativeValue94=((r6).yyzw)*((r11).xxyz);r6.yzw=nativeValue94.yzw;
vec4 nativeValue95=((r6).yyyz)+((r6).yyyz);r0.zw=nativeValue95.zw;
vec4 nativeValue96=((r0).wwww)+((r0).zzzz);r0.z=nativeValue96.z;
vec4 nativeValue97=sourceSat(fma((r6).wwww,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r0).zzzz));r0.z=nativeValue97.z;
vec4 nativeValue98=fma((r0).yyyy,uintBitsToFloat(uvec4(0xc2c60000u,0xc2c60000u,0xc2c60000u,0xc2c60000u)),uintBitsToFloat(uvec4(0x42c60000u,0x42c60000u,0x42c60000u,0x42c60000u)));r0.y=nativeValue98.y;
vec4 nativeValue99=fma((r0).zzzz,(r0).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r10.w=nativeValue99.w;
vec4 nativeValue100=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x0000000au,0x0000000au,0x0000000au,0x0000000au)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).xxxx));r0.x=nativeValue100.x;
vec4 nativeValue101=uintBitsToFloat(uvec4(0x00000000u,0x3eb851ecu,0x00000000u,0x3ec3c9efu));r7.xyw=nativeValue101.xyw;
uint nativeUavAddress102=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress102<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress102]=(r7).ywzx;
vec4 nativeValue103=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r11.xyzw=nativeValue103.xyzw;
vec4 nativeValue104=uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u));r5.y=nativeValue104.y;
vec4 nativeValue105=fma((r5).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0xbf800000u,0x3e800000u)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f800000u,0x00000000u)));r5.zw=nativeValue105.zw;
uint nativeUavAddress106=(floatBitsToUint((r11).xxxx)).x;
if(nativeUavAddress106<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress106]=(r5).yyzw;
uint nativeUavAddress107=(floatBitsToUint((r11).yyyy)).x;
if(nativeUavAddress107<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress107]=(r1).xyzw;
uint nativeUavAddress108=(floatBitsToUint((r11).zzzz)).x;
if(nativeUavAddress108<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress108]=(r2).xyzw;
vec4 nativeValue109=(r3).xxxx;r8.w=nativeValue109.w;
uint nativeUavAddress110=(floatBitsToUint((r11).wwww)).x;
if(nativeUavAddress110<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress110]=(r8).xyzw;
vec4 nativeValue111=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000005u,0x00000006u,0x00000007u,0x00000008u)))));r1.xyzw=nativeValue111.xyzw;
vec4 nativeValue112=fma((r5).xxxw,uintBitsToFloat(uvec4(0x00000000u,0xbf800000u,0x00000000u,0x3f800000u)),uintBitsToFloat(uvec4(0x00000000u,0x3f800000u,0x00000000u,0x00000000u)));r7.yw=nativeValue112.yw;
uint nativeUavAddress113=(floatBitsToUint((r1).xxxx)).x;
if(nativeUavAddress113<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress113]=(r7).zxyw;
vec4 nativeValue114=(r3).yzyy;r7.xy=nativeValue114.xy;
uint nativeUavAddress115=(floatBitsToUint((r1).yyyy)).x;
if(nativeUavAddress115<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress115]=(r7).xyzw;
vec4 nativeValue116=fma((r5).xxxx,uintBitsToFloat(uvec4(0xbf800000u,0x3f800000u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x3f800000u,0x00000000u,0x00000000u,0x00000000u)));r9.xy=nativeValue116.xy;
vec4 nativeValue117=(r6).xxxx;r9.z=nativeValue117.z;
uint nativeUavAddress118=(floatBitsToUint((r1).zzzz)).x;
if(nativeUavAddress118<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress118]=(r9).xyzw;
uint nativeUavAddress119=(floatBitsToUint((r1).wwww)).x;
if(nativeUavAddress119<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress119]=(r10).xyzw;
vec4 nativeValue120=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000009u,0x00000009u,0x00000009u,0x00000009u)))));r0.y=nativeValue120.y;
vec4 nativeValue121=(r3).wwww;r4.x=nativeValue121.x;
vec4 nativeValue122=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r4.w=nativeValue122.w;
uint nativeUavAddress123=(floatBitsToUint((r0).yyyy)).x;
if(nativeUavAddress123<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress123]=(r4).xyzw;
}
return;
}

void main(){d2SourceCompute();}
