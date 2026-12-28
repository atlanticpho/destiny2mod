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
vec4 r0,r1,r2,r3,r4,r5,r6,r7,r8,r9,r10,r11,r12;
vec4 nativeValue0=(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)))+((C_cb0[88]).xxxx);r0.x=nativeValue0.x;
vec4 nativeValue1=uintBitsToFloat(sourceFtou((r0).xxxx));r0.x=nativeValue1.x;
vec4 nativeValue2=uintBitsToFloat(uvec4(lessThan(floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx),floatBitsToUint((r0).xxxx)))*0xffffffffu);r0.x=nativeValue2.x;
if(floatBitsToUint((r0).xxxx).x!=0u){
vec4 nativeValue3=uintBitsToFloat(sourceFtou((C_cb0[90]).xxxx));r0.x=nativeValue3.x;
vec4 nativeValue4=uintBitsToFloat(sourceFtou((C_cb0[89]).xxxx));r0.y=nativeValue4.y;
vec4 nativeValue5=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000006u,0x00000006u,0x00000006u,0x00000006u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).yyyy));r0.y=nativeValue5.y;
vec4 nativeValue6=sourceLoad_t0(floatBitsToUint((r0).yyyy)).xyzw;r1.xyzw=nativeValue6.xyzw;
vec4 nativeValue7=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r2.xyzw=nativeValue7.xyzw;
vec4 nativeValue8=sourceLoad_t0(floatBitsToUint((r2).xxxx)).xyzw;r3.xyzw=nativeValue8.xyzw;
vec4 nativeValue9=sourceLoad_t0(floatBitsToUint((r2).yyyy)).zwxy;r4.xy=nativeValue9.xy;
vec4 nativeValue10=sourceLoad_t0(floatBitsToUint((r2).zzzz)).xzwy;r5.xyzw=nativeValue10.xyzw;
vec4 nativeValue11=sourceLoad_t0(floatBitsToUint((r2).wwww)).yzwx;r2.xyzw=nativeValue11.xyzw;
vec4 nativeValue12=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000005u,0x00000005u,0x00000005u,0x00000005u)))));r0.y=nativeValue12.y;
vec4 nativeValue13=sourceLoad_t0(floatBitsToUint((r0).yyyy)).yzxw;r6.xyz=nativeValue13.xyz;
vec4 nativeValue14=sourceSat((r5).yyyy);r0.y=nativeValue14.y;
vec4 nativeValue15=sourceSat((r3).wwww);r0.z=nativeValue15.z;
vec4 nativeValue16=fma((r0).zzzz,uintBitsToFloat(uvec4(0x3f2c9ff9u,0xbf2a3c21u,0x400ec4ebu,0x3f5761ddu)),uintBitsToFloat(uvec4(0xbffc7714u,0x3f17a93bu,0x00000000u,0x3e6cc3e3u)));r7.xyzw=nativeValue16.xyzw;
vec4 nativeValue17=((r0).zzzz)*((r0).zzzz);r0.w=nativeValue17.w;
vec4 nativeValue18=fma((r7).xyxx,(r0).wwww,(r7).zwzz);r7.xy=nativeValue18.xy;
vec4 nativeValue19=uintBitsToFloat(uvec4(greaterThanEqual((r0).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x3ec7ae14u,0x3f800000u,0x00000000u))))*0xffffffffu);r8.xyz=nativeValue19.xyz;
vec4 nativeValue20=uintBitsToFloat((floatBitsToUint((r8).xyxz))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x3f800000u)))));r8.xyw=nativeValue20.xyw;
vec4 nativeValue21=((r8).ywwy)+((r8).xywx);r8.xyz=nativeValue21.xyz;
vec4 nativeValue22=((r8).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r8.xyz=nativeValue22.xyz;
vec4 nativeValue23=((r8).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r8.xyz=nativeValue23.xyz;
vec4 nativeValue24=fract((r8).xyzx);r8.xyz=nativeValue24.xyz;
vec4 nativeValue25=((r7).xyxx)*((r8).xyxx);r7.xy=nativeValue25.xy;
vec4 nativeValue26=((r7).xyxx)*(uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x00000000u,0x00000000u)));r7.xy=nativeValue26.xy;
vec4 nativeValue27=((r7).yyyy)+((r7).xxxx);r7.x=nativeValue27.x;
vec4 nativeValue28=fma((r8).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r7).xxxx);r7.x=nativeValue28.x;
vec4 nativeValue29=sourceSat(fma((r8).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r7).xxxx));r7.z=nativeValue29.z;
vec4 nativeValue30=fma((r0).zzzz,uintBitsToFloat(uvec4(0xbf17ec78u,0xbf806328u,0x400aaaacu,0x3e7c70cau)),uintBitsToFloat(uvec4(0xbf9e799au,0x3fb0cdafu,0x00000000u,0x3ec01d7eu)));r8.xyzw=nativeValue30.xyzw;
vec4 nativeValue31=fma((r8).xyxx,(r0).wwww,(r8).zwzz);r8.xy=nativeValue31.xy;
vec4 nativeValue32=uintBitsToFloat(uvec4(greaterThanEqual((r0).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x3ecf5c29u,0x3f800000u,0x00000000u))))*0xffffffffu);r9.xyz=nativeValue32.xyz;
vec4 nativeValue33=uintBitsToFloat((floatBitsToUint((r9).xyxz))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x3f800000u)))));r9.xyw=nativeValue33.xyw;
vec4 nativeValue34=((r9).ywwy)+((r9).xywx);r9.xyz=nativeValue34.xyz;
vec4 nativeValue35=((r9).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r9.xyz=nativeValue35.xyz;
vec4 nativeValue36=((r9).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r9.xyz=nativeValue36.xyz;
vec4 nativeValue37=fract((r9).xyzx);r9.xyz=nativeValue37.xyz;
vec4 nativeValue38=((r8).xyxx)*((r9).xyxx);r8.xy=nativeValue38.xy;
vec4 nativeValue39=((r8).xyxx)*(uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x00000000u,0x00000000u)));r8.xy=nativeValue39.xy;
vec4 nativeValue40=((r8).yyyy)+((r8).xxxx);r8.x=nativeValue40.x;
vec4 nativeValue41=fma((r9).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r8).xxxx);r8.x=nativeValue41.x;
vec4 nativeValue42=sourceSat(fma((r9).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r8).xxxx));r8.x=nativeValue42.x;
vec4 nativeValue43=fma((r8).xxxx,uintBitsToFloat(uvec4(0xbdcccccdu,0xbdcccccdu,0xbdcccccdu,0xbdcccccdu)),uintBitsToFloat(uvec4(0x3e4ccccdu,0x3e4ccccdu,0x3e4ccccdu,0x3e4ccccdu)));r8.y=nativeValue43.y;
vec4 nativeValue44=sourceSat((r2).wwww);r9.z=nativeValue44.z;
vec4 nativeValue45=fma((r9).zzzz,uintBitsToFloat(uvec4(0x3e19999au,0x3e19999au,0x3e19999au,0x3e19999au)),uintBitsToFloat(uvec4(0x3dcccccdu,0x3dcccccdu,0x3dcccccdu,0x3dcccccdu)));r8.w=nativeValue45.w;
vec4 nativeValue46=fma((r0).yyyy,uintBitsToFloat(uvec4(0x3ee66668u,0x3eccccccu,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x3f400000u,0x3e99999au,0x00000000u,0x00000000u)));r7.xy=nativeValue46.xy;
vec4 nativeValue47=fma((r0).zzzz,uintBitsToFloat(uvec4(0x3ffa3c00u,0xbecbe511u,0x4022e8bcu,0x3f8ea2cbu)),uintBitsToFloat(uvec4(0xc04975d5u,0x3d9cc07bu,0x00000000u,0x3e54534cu)));r10.xyzw=nativeValue47.xyzw;
vec4 nativeValue48=fma((r10).xyxx,(r0).wwww,(r10).zwzz);r10.xy=nativeValue48.xy;
vec4 nativeValue49=uintBitsToFloat(uvec4(greaterThanEqual((r0).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x3ec28f5cu,0x3f800000u,0x00000000u))))*0xffffffffu);r11.xyz=nativeValue49.xyz;
vec4 nativeValue50=uintBitsToFloat((floatBitsToUint((r11).xyxz))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x3f800000u)))));r11.xyw=nativeValue50.xyw;
vec4 nativeValue51=((r11).ywwy)+((r11).xywx);r11.xyz=nativeValue51.xyz;
vec4 nativeValue52=((r11).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r11.xyz=nativeValue52.xyz;
vec4 nativeValue53=((r11).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r11.xyz=nativeValue53.xyz;
vec4 nativeValue54=fract((r11).xyzx);r11.xyz=nativeValue54.xyz;
vec4 nativeValue55=((r10).xyxx)*((r11).xyxx);r10.xy=nativeValue55.xy;
vec4 nativeValue56=((r10).xyxx)*(uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x00000000u,0x00000000u)));r10.xy=nativeValue56.xy;
vec4 nativeValue57=((r10).yyyy)+((r10).xxxx);r0.y=nativeValue57.y;
vec4 nativeValue58=fma((r11).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r0).yyyy);r0.y=nativeValue58.y;
vec4 nativeValue59=sourceSat(fma((r11).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r0).yyyy));r0.y=nativeValue59.y;
vec4 nativeValue60=fma((r0).yyyy,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)),uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r0.y=nativeValue60.y;
vec4 nativeValue61=((r0).yyyy)*((r7).yyyy);r10.x=nativeValue61.x;
vec4 nativeValue62=fma((r0).zzzz,uintBitsToFloat(uvec4(0xc415d343u,0xbf21043eu,0xbdd79421u,0xc062c58bu)),uintBitsToFloat(uvec4(0x43079bcau,0x402af430u,0x00000000u,0x3fc024d5u)));r11.xyzw=nativeValue62.xyzw;
vec4 nativeValue63=fma((r11).xyxx,(r0).wwww,(r11).zwzz);r11.xy=nativeValue63.xy;
vec4 nativeValue64=uintBitsToFloat(uvec4(greaterThanEqual((r0).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x3e23d70au,0x3f800000u,0x00000000u))))*0xffffffffu);r12.xyz=nativeValue64.xyz;
vec4 nativeValue65=uintBitsToFloat((floatBitsToUint((r12).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r12.xyz=nativeValue65.xyz;
vec4 nativeValue66=((r12).yyyz)+((r12).xxxy);r11.zw=nativeValue66.zw;
vec4 nativeValue67=((r11).zzzw)+(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x358637bdu,0x358637bdu)));r11.zw=nativeValue67.zw;
vec4 nativeValue68=((r11).zzzw)*(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f000000u,0x3f000000u)));r11.zw=nativeValue68.zw;
vec4 nativeValue69=fract((r11).zzzw);r11.zw=nativeValue69.zw;
vec4 nativeValue70=((r11).xyxx)*((r11).zwzz);r11.xy=nativeValue70.xy;
vec4 nativeValue71=((r11).xyxx)+((r11).xyxx);r11.xy=nativeValue71.xy;
vec4 nativeValue72=sourceSat(((r11).yyyy)+((r11).xxxx));r0.y=nativeValue72.y;
vec4 nativeValue73=((r0).yyyy)*(uintBitsToFloat(uvec4(0x3f333333u,0x3f333333u,0x3f333333u,0x3f333333u)));r0.y=nativeValue73.y;
vec4 nativeValue74=sourceSat((r1).wwww);r7.y=nativeValue74.y;
vec4 nativeValue75=fma((r7).yyyy,uintBitsToFloat(uvec4(0x3e238ac2u,0x3e86bca5u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0xbfb62081u,0x3f800000u,0x00000000u,0x00000000u)));r11.xy=nativeValue75.xy;
vec4 nativeValue76=((r7).yyyy)*((r7).yyyy);r7.y=nativeValue76.y;
vec4 nativeValue77=sourceSat(fma((r11).xxxx,(r7).yyyy,(r11).yyyy));r7.y=nativeValue77.y;
vec4 nativeValue78=((r0).yyyy)*((r7).yyyy);r10.y=nativeValue78.y;
vec4 nativeValue79=fma((r0).zzzz,uintBitsToFloat(uvec4(0xbf341e79u,0x3fe69ec3u,0xc0fc71c5u,0x3f849cc3u)),uintBitsToFloat(uvec4(0x417bccf0u,0xc02e1e47u,0x3f800000u,0xbdeff002u)));r11.xyzw=nativeValue79.xyzw;
vec4 nativeValue80=fma((r11).xxxy,(r0).wwww,(r11).zzzw);r0.yw=nativeValue80.yw;
vec4 nativeValue81=uintBitsToFloat(uvec4(greaterThanEqual((r0).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x3e828f5cu,0x3f800000u,0x00000000u))))*0xffffffffu);r11.xyz=nativeValue81.xyz;
vec4 nativeValue82=uintBitsToFloat((floatBitsToUint((r11).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r11.xyz=nativeValue82.xyz;
vec4 nativeValue83=((r11).yzyy)+((r11).xyxx);r11.xy=nativeValue83.xy;
vec4 nativeValue84=((r11).xyxx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x00000000u,0x00000000u)));r11.xy=nativeValue84.xy;
vec4 nativeValue85=((r11).xyxx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x00000000u,0x00000000u)));r11.xy=nativeValue85.xy;
vec4 nativeValue86=fract((r11).xyxx);r11.xy=nativeValue86.xy;
vec4 nativeValue87=((r0).yywy)*((r11).xxyx);r0.yz=nativeValue87.yz;
vec4 nativeValue88=((r0).yyzy)+((r0).yyzy);r0.yz=nativeValue88.yz;
vec4 nativeValue89=sourceSat(((r0).zzzz)+((r0).yyyy));r0.y=nativeValue89.y;
vec4 nativeValue90=fma((r0).yyyy,uintBitsToFloat(uvec4(0x40800000u,0x40800000u,0x40800000u,0x40800000u)),uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r10.z=nativeValue90.z;
vec4 nativeValue91=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x0000000bu,0x0000000bu,0x0000000bu,0x0000000bu)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).xxxx));r0.x=nativeValue91.x;
vec4 nativeValue92=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r7.w=nativeValue92.w;
uint nativeUavAddress93=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress93<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress93]=(r7).xxzw;
vec4 nativeValue94=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r11.xyzw=nativeValue94.xyzw;
vec4 nativeValue95=uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x00000000u,0x00000000u));r9.xyw=nativeValue95.xyw;
uint nativeUavAddress96=(floatBitsToUint((r11).xxxx)).x;
if(nativeUavAddress96<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress96]=(r9).xyzw;
uint nativeUavAddress97=(floatBitsToUint((r11).yyyy)).x;
if(nativeUavAddress97<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress97]=(r1).xyzw;
uint nativeUavAddress98=(floatBitsToUint((r11).zzzz)).x;
if(nativeUavAddress98<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress98]=(r3).xyzw;
uint nativeUavAddress99=(floatBitsToUint((r11).wwww)).x;
if(nativeUavAddress99<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress99]=(r7).xxzw;
vec4 nativeValue100=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000005u,0x00000006u,0x00000007u,0x00000008u)))));r1.xyzw=nativeValue100.xyzw;
vec4 nativeValue101=(r5).xxxx;r4.z=nativeValue101.z;
vec4 nativeValue102=(r7).zzzz;r4.w=nativeValue102.w;
uint nativeUavAddress103=(floatBitsToUint((r1).xxxx)).x;
if(nativeUavAddress103<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress103]=(r4).xyzw;
vec4 nativeValue104=(r7).xxxx;r8.x=nativeValue104.x;
vec4 nativeValue105=(r5).zzzz;r8.z=nativeValue105.z;
uint nativeUavAddress106=(floatBitsToUint((r1).yyyy)).x;
if(nativeUavAddress106<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress106]=(r8).xyzw;
vec4 nativeValue107=(r5).wwww;r10.w=nativeValue107.w;
uint nativeUavAddress108=(floatBitsToUint((r1).zzzz)).x;
if(nativeUavAddress108<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress108]=(r10).xyzw;
vec4 nativeValue109=(r6).yyyy;r5.x=nativeValue109.x;
vec4 nativeValue110=(r2).wwww;r5.w=nativeValue110.w;
uint nativeUavAddress111=(floatBitsToUint((r1).wwww)).x;
if(nativeUavAddress111<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress111]=(r5).xyzw;
vec4 nativeValue112=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000009u,0x0000000au,0x00000000u)))));r0.yz=nativeValue112.yz;
vec4 nativeValue113=(r6).zzzz;r2.w=nativeValue113.w;
uint nativeUavAddress114=(floatBitsToUint((r0).yyyy)).x;
if(nativeUavAddress114<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress114]=(r2).xyzw;
vec4 nativeValue115=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r6.zw=nativeValue115.zw;
uint nativeUavAddress116=(floatBitsToUint((r0).zzzz)).x;
if(nativeUavAddress116<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress116]=(r6).xyzw;
}
return;
}

void main(){d2SourceCompute();}
