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
vec4 r0,r1,r2,r3,r4,r5,r6,r7,r8,r9,r10,r11,r12,r13;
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
vec4 nativeValue11=sourceLoad_t0(floatBitsToUint((r0).wwww)).xyzw;r4.xy=nativeValue11.xy;
vec4 nativeValue12=sourceSat((r2).wwww);r5.x=nativeValue12.x;
vec4 nativeValue13=sourceSat((r4).xyyy);r6.xyzw=nativeValue13.xyzw;
vec4 nativeValue14=((r6).xxxx)*(uintBitsToFloat(uvec4(0x41100000u,0x41100000u,0x41100000u,0x41100000u)));r0.y=nativeValue14.y;
vec4 nativeValue15=fma((r5).xxxx,uintBitsToFloat(uvec4(0xbeb33333u,0xbeb33333u,0xbeb33333u,0xbeb33333u)),(r0).yyyy);r0.y=nativeValue15.y;
vec4 nativeValue16=((r0).yyyy)+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r7.y=nativeValue16.y;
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
vec4 nativeValue32=fma((r0).yyyy,uintBitsToFloat(uvec4(0x3e999999u,0x3e999999u,0x3e999999u,0x3e999999u)),uintBitsToFloat(uvec4(0x3ecccccdu,0x3ecccccdu,0x3ecccccdu,0x3ecccccdu)));r9.z=nativeValue32.z;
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
vec4 nativeValue47=sourceSat(fma((C_cb0[2]).yyyy,uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)),uintBitsToFloat(uvec4(0xbe800000u,0xbe800000u,0xbe800000u,0xbe800000u))));r0.z=nativeValue47.z;
vec4 nativeValue48=fma((r0).zzzz,uintBitsToFloat(uvec4(0x3f59999au,0x3f59999au,0x3f59999au,0x3f59999au)),uintBitsToFloat(uvec4(0x3e19999au,0x3e19999au,0x3e19999au,0x3e19999au)));r0.z=nativeValue48.z;
vec4 nativeValue49=((r0).zzzz)*((r0).yyyy);r9.w=nativeValue49.w;
vec4 nativeValue50=fma((r5).xxxx,uintBitsToFloat(uvec4(0x3ed2d2bbu,0xc3cd1401u,0x4360ffebu,0x408a61d0u)),uintBitsToFloat(uvec4(0x3f1696a2u,0x42c4e001u,0xc309fff3u,0xc0fe9f7du)));r10.xyzw=nativeValue50.xyzw;
vec4 nativeValue51=((r0).wwww)*((r10).xxxx);r0.y=nativeValue51.y;
vec4 nativeValue52=((r0).yyyy)*(uintBitsToFloat(uvec4(0xbef2b021u,0xbef2b021u,0xbef2b021u,0xbef2b021u)));r11.x=nativeValue52.x;
vec4 nativeValue53=fma((r5).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x41df0a29u,0x403c331au,0x3dcccccdu)),uintBitsToFloat(uvec4(0x00000000u,0xbf597f41u,0x3f312104u,0x3f4ccccdu)));r12.xyzw=nativeValue53.xyzw;
vec4 nativeValue54=fma((r10).yyzw,(r0).wwww,(r12).xxyz);r6.yzw=nativeValue54.yzw;
vec4 nativeValue55=uintBitsToFloat(uvec4(greaterThanEqual((r5).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x3e23d70au,0x3e681b65u,0x3f800000u))))*0xffffffffu);r10.xyzw=nativeValue55.xyzw;
vec4 nativeValue56=uintBitsToFloat((floatBitsToUint((r10).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r10.xyzw=nativeValue56.xyzw;
vec4 nativeValue57=((r10).yzwy)+((r10).xyzx);r10.xyz=nativeValue57.xyz;
vec4 nativeValue58=((r10).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r10.xyz=nativeValue58.xyz;
vec4 nativeValue59=((r10).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r10.xyz=nativeValue59.xyz;
vec4 nativeValue60=fract((r10).xyzx);r10.xyz=nativeValue60.xyz;
vec4 nativeValue61=((r6).yyzw)*((r10).xxyz);r6.yzw=nativeValue61.yzw;
vec4 nativeValue62=((r6).yyzy)+((r6).yyzy);r0.yz=nativeValue62.yz;
vec4 nativeValue63=((r0).zzzz)+((r0).yyyy);r0.y=nativeValue63.y;
vec4 nativeValue64=sourceSat(fma((r6).wwww,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r0).yyyy));r11.y=nativeValue64.y;
vec4 nativeValue65=fma((r5).xxxx,uintBitsToFloat(uvec4(0xc75e58e6u,0xc16828cdu,0x4059a3ecu,0xbff33333u)),uintBitsToFloat(uvec4(0x4534eba1u,0x4086a707u,0xc0bce4e2u,0x3f800000u)));r10.xyzw=nativeValue65.xyzw;
vec4 nativeValue66=fma((r5).xxxx,uintBitsToFloat(uvec4(0x00000000u,0xc04fb589u,0xbe6dbb17u,0x3fcd4f83u)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f8075ffu,0x3f65f84du)));r6.yzw=nativeValue66.yzw;
vec4 nativeValue67=fma((r10).xxyz,(r0).wwww,(r6).yyzw);r6.yzw=nativeValue67.yzw;
vec4 nativeValue68=uintBitsToFloat(uvec4(greaterThanEqual((r5).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x3d08882fu,0x3e64b168u,0x3f800000u))))*0xffffffffu);r13.xyzw=nativeValue68.xyzw;
vec4 nativeValue69=uintBitsToFloat((floatBitsToUint((r13).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r13.xyzw=nativeValue69.xyzw;
vec4 nativeValue70=((r13).yzwy)+((r13).xyzx);r10.xyz=nativeValue70.xyz;
vec4 nativeValue71=((r10).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r10.xyz=nativeValue71.xyz;
vec4 nativeValue72=((r10).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r10.xyz=nativeValue72.xyz;
vec4 nativeValue73=fract((r10).xyzx);r10.xyz=nativeValue73.xyz;
vec4 nativeValue74=((r6).yyzw)*((r10).xxyz);r6.yzw=nativeValue74.yzw;
vec4 nativeValue75=((r6).yyzy)+((r6).yyzy);r0.yz=nativeValue75.yz;
vec4 nativeValue76=((r0).zzzz)+((r0).yyyy);r0.y=nativeValue76.y;
vec4 nativeValue77=sourceSat(fma((r6).wwww,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r0).yyyy));r0.y=nativeValue77.y;
vec4 nativeValue78=fma((r0).yyyy,uintBitsToFloat(uvec4(0x42c60000u,0x42c60000u,0x42c60000u,0x42c60000u)),uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r11.z=nativeValue78.z;
vec4 nativeValue79=sourceSat(fma((r12).wwww,(r0).wwww,(r10).wwww));r0.y=nativeValue79.y;
vec4 nativeValue80=fma((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3ea84e62u,0x3e34e619u,0x00000000u)),uintBitsToFloat(uvec4(0x3f800000u,0x3e93cf70u,0x3d9633ceu,0x00000000u)));r10.xyz=nativeValue80.xyz;
vec4 nativeValue81=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x0000000bu,0x0000000bu,0x0000000bu,0x0000000bu)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).xxxx));r0.x=nativeValue81.x;
vec4 nativeValue82=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3ec3c9efu,0x3eb851ecu));r7.xzw=nativeValue82.xzw;
uint nativeUavAddress83=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress83<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress83]=(r7).wzyx;
vec4 nativeValue84=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r12.xyzw=nativeValue84.xyzw;
vec4 nativeValue85=uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u));r5.y=nativeValue85.y;
vec4 nativeValue86=fma((r5).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0xbf800000u,0x3e800000u)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f800000u,0x00000000u)));r5.zw=nativeValue86.zw;
uint nativeUavAddress87=(floatBitsToUint((r12).xxxx)).x;
if(nativeUavAddress87<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress87]=(r5).yyzw;
uint nativeUavAddress88=(floatBitsToUint((r12).yyyy)).x;
if(nativeUavAddress88<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress88]=(r1).xyzw;
uint nativeUavAddress89=(floatBitsToUint((r12).zzzz)).x;
if(nativeUavAddress89<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress89]=(r2).xyzw;
vec4 nativeValue90=(r3).xxxx;r8.w=nativeValue90.w;
uint nativeUavAddress91=(floatBitsToUint((r12).wwww)).x;
if(nativeUavAddress91<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress91]=(r8).xyzw;
vec4 nativeValue92=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000005u,0x00000006u,0x00000007u,0x00000008u)))));r1.xyzw=nativeValue92.xyzw;
vec4 nativeValue93=(r3).yyyy;r10.w=nativeValue93.w;
uint nativeUavAddress94=(floatBitsToUint((r1).xxxx)).x;
if(nativeUavAddress94<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress94]=(r10).xyzw;
vec4 nativeValue95=fma((r5).wwwx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f800000u,0xbf800000u)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x3f800000u)));r7.zw=nativeValue95.zw;
uint nativeUavAddress96=(floatBitsToUint((r1).yyyy)).x;
if(nativeUavAddress96<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress96]=(r7).yxwz;
vec4 nativeValue97=(r3).zzzz;r7.x=nativeValue97.x;
uint nativeUavAddress98=(floatBitsToUint((r1).zzzz)).x;
if(nativeUavAddress98<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress98]=(r7).xyzw;
vec4 nativeValue99=(r5).xxxx;r9.x=nativeValue99.x;
vec4 nativeValue100=(r6).xxxx;r9.y=nativeValue100.y;
uint nativeUavAddress101=(floatBitsToUint((r1).wwww)).x;
if(nativeUavAddress101<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress101]=(r9).xyzw;
vec4 nativeValue102=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000009u,0x0000000au,0x00000000u)))));r0.yz=nativeValue102.yz;
vec4 nativeValue103=(r3).wwww;r11.w=nativeValue103.w;
uint nativeUavAddress104=(floatBitsToUint((r0).yyyy)).x;
if(nativeUavAddress104<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress104]=(r11).xyzw;
vec4 nativeValue105=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r4.zw=nativeValue105.zw;
uint nativeUavAddress106=(floatBitsToUint((r0).zzzz)).x;
if(nativeUavAddress106<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress106]=(r4).xyzw;
}
return;
}

void main(){d2SourceCompute();}
