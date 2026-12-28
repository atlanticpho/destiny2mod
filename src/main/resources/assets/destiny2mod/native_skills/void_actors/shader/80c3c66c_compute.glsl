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
vec4 r0,r1,r2,r3,r4,r5,r6,r7,r8,r9,r10;
vec4 nativeValue0=(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)))+((C_cb0[88]).xxxx);r0.x=nativeValue0.x;
vec4 nativeValue1=uintBitsToFloat(sourceFtou((r0).xxxx));r0.x=nativeValue1.x;
vec4 nativeValue2=uintBitsToFloat(uvec4(lessThan(floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx),floatBitsToUint((r0).xxxx)))*0xffffffffu);r0.x=nativeValue2.x;
if(floatBitsToUint((r0).xxxx).x!=0u){
vec4 nativeValue3=uintBitsToFloat(sourceFtou((C_cb0[90]).xxxx));r0.x=nativeValue3.x;
vec4 nativeValue4=uintBitsToFloat(sourceFtou((C_cb0[89]).xxxx));r0.y=nativeValue4.y;
vec4 nativeValue5=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000005u,0x00000005u,0x00000005u,0x00000005u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).yyyy));r0.y=nativeValue5.y;
vec4 nativeValue6=sourceLoad_t0(floatBitsToUint((r0).yyyy)).xyzw;r1.xyzw=nativeValue6.xyzw;
vec4 nativeValue7=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r2.xyzw=nativeValue7.xyzw;
vec4 nativeValue8=sourceLoad_t0(floatBitsToUint((r2).xxxx)).xyzw;r3.xyzw=nativeValue8.xyzw;
vec4 nativeValue9=sourceLoad_t0(floatBitsToUint((r2).yyyy)).xyzw;r4.xyzw=nativeValue9.xyzw;
vec4 nativeValue10=sourceLoad_t0(floatBitsToUint((r2).zzzz)).xyzw;r5.xyzw=nativeValue10.xyzw;
vec4 nativeValue11=sourceLoad_t0(floatBitsToUint((r2).wwww)).xyzw;r2.xy=nativeValue11.xy;
vec4 nativeValue12=sourceSat((r5).xxyz);r0.yzw=nativeValue12.yzw;
vec4 nativeValue13=fma((r0).yyyy,uintBitsToFloat(uvec4(0x4174489eu,0xbfa64fb9u,0xbe113a50u,0xc0732b17u)),uintBitsToFloat(uvec4(0xc1256d90u,0x40765159u,0x3f800000u,0x3fa00336u)));r6.xyzw=nativeValue13.xyzw;
vec4 nativeValue14=((r0).yzyy)*((r0).yzyy);r7.xy=nativeValue14.xy;
vec4 nativeValue15=fma((r6).xyxx,(r7).xxxx,(r6).zwzz);r6.xy=nativeValue15.xy;
vec4 nativeValue16=uintBitsToFloat(uvec4(greaterThanEqual((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3ebfa872u,0x3f800000u))))*0xffffffffu);r7.xzw=nativeValue16.xzw;
vec4 nativeValue17=uintBitsToFloat((floatBitsToUint((r7).xxzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x00000000u,0x3f800000u,0x3f800000u)))));r7.xzw=nativeValue17.xzw;
vec4 nativeValue18=((r7).zzzw)+((r7).xxxz);r6.zw=nativeValue18.zw;
vec4 nativeValue19=((r6).zzzw)+(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x358637bdu,0x358637bdu)));r6.zw=nativeValue19.zw;
vec4 nativeValue20=((r6).zzzw)*(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f000000u,0x3f000000u)));r6.zw=nativeValue20.zw;
vec4 nativeValue21=fract((r6).zzzw);r6.zw=nativeValue21.zw;
vec4 nativeValue22=((r6).xyxx)*((r6).zwzz);r6.xy=nativeValue22.xy;
vec4 nativeValue23=((r6).xyxx)+((r6).xyxx);r6.xy=nativeValue23.xy;
vec4 nativeValue24=sourceSat(((r6).yyyy)+((r6).xxxx));r0.y=nativeValue24.y;
vec4 nativeValue25=fma((r0).yyyy,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)),uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r0.y=nativeValue25.y;
vec4 nativeValue26=sourceSat((r3).wwww);r6.x=nativeValue26.x;
vec4 nativeValue27=fma((r6).xxxx,uintBitsToFloat(uvec4(0xc380da3cu,0x43bc3553u,0x00000000u,0x44690cc4u)),uintBitsToFloat(uvec4(0x429910fdu,0xc480d730u,0x00000000u,0xc38af21bu)));r8.xyzw=nativeValue27.xyzw;
vec4 nativeValue28=((r6).xxxx)*((r6).xxxx);r6.y=nativeValue28.y;
vec4 nativeValue29=fma((r8).xxxy,(r6).yyyy,(r8).zzzw);r6.zw=nativeValue29.zw;
vec4 nativeValue30=uintBitsToFloat(uvec4(greaterThanEqual((r6).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x3e4abd1bu,0x3f53542au,0x3f800000u))))*0xffffffffu);r8.xyzw=nativeValue30.xyzw;
vec4 nativeValue31=uintBitsToFloat((floatBitsToUint((r8).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r8.xyzw=nativeValue31.xyzw;
vec4 nativeValue32=((r8).yyzw)+((r8).xxyz);r7.xzw=nativeValue32.xzw;
vec4 nativeValue33=((r7).xxzw)+(uintBitsToFloat(uvec4(0x358637bdu,0x00000000u,0x358637bdu,0x358637bdu)));r7.xzw=nativeValue33.xzw;
vec4 nativeValue34=((r7).xxzw)*(uintBitsToFloat(uvec4(0x3f000000u,0x00000000u,0x3f000000u,0x3f000000u)));r7.xzw=nativeValue34.xzw;
vec4 nativeValue35=fract((r7).xxzw);r7.xzw=nativeValue35.xzw;
vec4 nativeValue36=((r6).zzzw)*((r7).xxxw);r7.xw=nativeValue36.xw;
vec4 nativeValue37=((r7).xxxz)+((r7).xxxz);r6.zw=nativeValue37.zw;
vec4 nativeValue38=((r6).wwww)+((r6).zzzz);r6.z=nativeValue38.z;
vec4 nativeValue39=sourceSat(fma((r7).wwww,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r6).zzzz));r6.z=nativeValue39.z;
vec4 nativeValue40=((r0).yyyy)*((r6).zzzz);r0.y=nativeValue40.y;
vec4 nativeValue41=sourceSat(fma((r1).wwww,uintBitsToFloat(uvec4(0x3d1248d8u,0x3d1248d8u,0x3d1248d8u,0x3d1248d8u)),uintBitsToFloat(uvec4(0xbd92495eu,0xbd92495eu,0xbd92495eu,0xbd92495eu))));r6.z=nativeValue41.z;
vec4 nativeValue42=fma((r6).zzzz,uintBitsToFloat(uvec4(0xc0000000u,0xc0000000u,0xc0000000u,0xc0000000u)),uintBitsToFloat(uvec4(0x40400000u,0x40400000u,0x40400000u,0x40400000u)));r6.w=nativeValue42.w;
vec4 nativeValue43=((r6).zzzz)*((r6).zzzz);r6.z=nativeValue43.z;
vec4 nativeValue44=((r6).zzzz)*((r6).wwww);r6.z=nativeValue44.z;
vec4 nativeValue45=sourceMin((r6).zzzz,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r6.z=nativeValue45.z;
vec4 nativeValue46=fma((r6).zzzz,uintBitsToFloat(uvec4(0x3f4ccccdu,0x3f4ccccdu,0x3f4ccccdu,0x3f4ccccdu)),uintBitsToFloat(uvec4(0x3e4ccccdu,0x3e4ccccdu,0x3e4ccccdu,0x3e4ccccdu)));r6.z=nativeValue46.z;
vec4 nativeValue47=((r0).yyyy)*((r6).zzzz);r0.y=nativeValue47.y;
vec4 nativeValue48=((r0).yyyy)*(uintBitsToFloat(uvec4(0x3c23d70au,0x3c23d70au,0x3c23d70au,0x3c23d70au)));r8.w=nativeValue48.w;
vec4 nativeValue49=fma((r0).zzzz,uintBitsToFloat(uvec4(0xc080aed8u,0x41fb1bd8u,0x00000000u,0x42623839u)),uintBitsToFloat(uvec4(0x401a6b6au,0xc296b87fu,0x3f800000u,0xc149549cu)));r9.xyzw=nativeValue49.xyzw;
vec4 nativeValue50=fma((r9).xxxy,(r7).yyyy,(r9).zzzw);r6.zw=nativeValue50.zw;
vec4 nativeValue51=uintBitsToFloat(uvec4(greaterThanEqual((r0).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x3f19999au,0x3f800000u,0x00000000u))))*0xffffffffu);r7.xyz=nativeValue51.xyz;
vec4 nativeValue52=uintBitsToFloat((floatBitsToUint((r7).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r7.xyz=nativeValue52.xyz;
vec4 nativeValue53=((r7).yyzy)+((r7).xxyx);r0.yz=nativeValue53.yz;
vec4 nativeValue54=((r0).yyzy)+(uintBitsToFloat(uvec4(0x00000000u,0x358637bdu,0x358637bdu,0x00000000u)));r0.yz=nativeValue54.yz;
vec4 nativeValue55=((r0).yyzy)*(uintBitsToFloat(uvec4(0x00000000u,0x3f000000u,0x3f000000u,0x00000000u)));r0.yz=nativeValue55.yz;
vec4 nativeValue56=fract((r0).yyzy);r0.yz=nativeValue56.yz;
vec4 nativeValue57=((r6).zzwz)*((r0).yyzy);r0.yz=nativeValue57.yz;
vec4 nativeValue58=((r0).yyzy)+((r0).yyzy);r0.yz=nativeValue58.yz;
vec4 nativeValue59=sourceSat(((r0).zzzz)+((r0).yyyy));r0.y=nativeValue59.y;
vec4 nativeValue60=fma((r0).yyyy,uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)),uintBitsToFloat(uvec4(0xbe800000u,0xbe800000u,0xbe800000u,0xbe800000u)));r7.x=nativeValue60.x;
vec4 nativeValue61=fma((r6).xxxx,uintBitsToFloat(uvec4(0xc4113473u,0xc00b8da0u,0x443168f7u,0x00000000u)),uintBitsToFloat(uvec4(0x43038fbdu,0x40227ffau,0xc4f74ea2u,0x00000000u)));r9.xyz=nativeValue61.xyz;
vec4 nativeValue62=fma((r6).xxxx,uintBitsToFloat(uvec4(0x00000000u,0xbf1e1f2au,0x44e47fd0u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0x3f857d20u,0xc40bcb54u,0x00000000u)));r10.xyz=nativeValue62.xyz;
vec4 nativeValue63=fma((r9).xxyz,(r6).yyyy,(r10).xxyz);r6.yzw=nativeValue63.yzw;
vec4 nativeValue64=uintBitsToFloat(uvec4(greaterThanEqual((r6).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x3e1aa194u,0x3f5cc74cu,0x3f800000u))))*0xffffffffu);r9.xyzw=nativeValue64.xyzw;
vec4 nativeValue65=uintBitsToFloat((floatBitsToUint((r9).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r9.xyzw=nativeValue65.xyzw;
vec4 nativeValue66=((r9).yzwy)+((r9).xyzx);r9.xyz=nativeValue66.xyz;
vec4 nativeValue67=((r9).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r9.xyz=nativeValue67.xyz;
vec4 nativeValue68=((r9).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r9.xyz=nativeValue68.xyz;
vec4 nativeValue69=fract((r9).xyzx);r9.xyz=nativeValue69.xyz;
vec4 nativeValue70=((r6).yzwy)*((r9).xyzx);r6.xyz=nativeValue70.xyz;
vec4 nativeValue71=((r6).xxyx)+((r6).xxyx);r0.yz=nativeValue71.yz;
vec4 nativeValue72=((r0).zzzz)+((r0).yyyy);r0.y=nativeValue72.y;
vec4 nativeValue73=sourceSat(fma((r6).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r0).yyyy));r0.y=nativeValue73.y;
vec4 nativeValue74=sourceSat(fma((C_cb0[3]).xxxx,uintBitsToFloat(uvec4(0xc0555554u,0xc0555554u,0xc0555554u,0xc0555554u)),uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u))));r0.z=nativeValue74.z;
vec4 nativeValue75=fma((r0).zzzz,uintBitsToFloat(uvec4(0xbe5c2ebau,0xc00dc2ecu,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x3fb70bafu,0x3f800000u,0x00000000u,0x00000000u)));r6.xy=nativeValue75.xy;
vec4 nativeValue76=((r0).zzzz)*((r0).zzzz);r0.z=nativeValue76.z;
vec4 nativeValue77=sourceSat(fma((r6).xxxx,(r0).zzzz,(r6).yyyy));r0.z=nativeValue77.z;
vec4 nativeValue78=((r0).zzzz)*((r0).yyyy);r7.y=nativeValue78.y;
vec4 nativeValue79=fma((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x3ec0b0f2u,0x4011731du,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0xbfa2e63au,0x00000000u)));r0.yz=nativeValue79.yz;
vec4 nativeValue80=uintBitsToFloat(uvec4(greaterThanEqual((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x3f2bceb8u,0x3f800000u,0x00000000u))))*0xffffffffu);r6.xyz=nativeValue80.xyz;
vec4 nativeValue81=uintBitsToFloat((floatBitsToUint((r6).xyxz))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x3f800000u)))));r6.xyw=nativeValue81.xyw;
vec4 nativeValue82=((r6).ywwy)+((r6).xywx);r6.xyz=nativeValue82.xyz;
vec4 nativeValue83=((r6).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r6.xyz=nativeValue83.xyz;
vec4 nativeValue84=((r6).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r6.xyz=nativeValue84.xyz;
vec4 nativeValue85=fract((r6).xyzx);r6.xyz=nativeValue85.xyz;
vec4 nativeValue86=((r0).yyzy)*((r6).xxyx);r0.yz=nativeValue86.yz;
vec4 nativeValue87=((r0).yyzy)*(uintBitsToFloat(uvec4(0x00000000u,0x40000000u,0x40000000u,0x00000000u)));r0.yz=nativeValue87.yz;
vec4 nativeValue88=((r0).zzzz)+((r0).yyyy);r0.y=nativeValue88.y;
vec4 nativeValue89=fma((r6).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r0).yyyy);r0.y=nativeValue89.y;
vec4 nativeValue90=sourceSat(fma((r6).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r0).yyyy));r0.y=nativeValue90.y;
vec4 nativeValue91=fma((r0).yyyy,uintBitsToFloat(uvec4(0x3f666666u,0x3f666666u,0x3f666666u,0x3f666666u)),uintBitsToFloat(uvec4(0x3dcccccdu,0x3dcccccdu,0x3dcccccdu,0x3dcccccdu)));r0.y=nativeValue91.y;
vec4 nativeValue92=sourceSat((uintBitsToFloat(uvec4(0x40800000u,0x40800000u,0x40800000u,0x40800000u)))*((C_cb0[5]).zzzz));r0.z=nativeValue92.z;
vec4 nativeValue93=fma((r0).zzzz,uintBitsToFloat(uvec4(0xc0000000u,0xc0000000u,0xc0000000u,0xc0000000u)),uintBitsToFloat(uvec4(0x40400000u,0x40400000u,0x40400000u,0x40400000u)));r0.w=nativeValue93.w;
vec4 nativeValue94=((r0).zzzz)*((r0).zzzz);r0.z=nativeValue94.z;
vec4 nativeValue95=((r0).zzzz)*((r0).wwww);r0.z=nativeValue95.z;
vec4 nativeValue96=sourceMin((r0).zzzz,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.z=nativeValue96.z;
vec4 nativeValue97=fma((r0).zzzz,uintBitsToFloat(uvec4(0x3f400000u,0x3f400000u,0x3f400000u,0x3f400000u)),uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)));r0.z=nativeValue97.z;
vec4 nativeValue98=((r0).zzzz)*((r0).yyyy);r0.y=nativeValue98.y;
vec4 nativeValue99=((r0).yyyy)*(uintBitsToFloat(uvec4(0x447a0000u,0x447a0000u,0x447a0000u,0x447a0000u)));r7.z=nativeValue99.z;
vec4 nativeValue100=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000006u,0x00000006u,0x00000006u,0x00000006u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).xxxx));r0.x=nativeValue100.x;
uint nativeUavAddress101=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress101<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress101]=(r1).xyzw;
vec4 nativeValue102=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r1.xyzw=nativeValue102.xyzw;
uint nativeUavAddress103=(floatBitsToUint((r1).xxxx)).x;
if(nativeUavAddress103<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress103]=(r3).xyzw;
vec4 nativeValue104=(r4).xyzx;r8.xyz=nativeValue104.xyz;
uint nativeUavAddress105=(floatBitsToUint((r1).yyyy)).x;
if(nativeUavAddress105<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress105]=(r8).xyzw;
vec4 nativeValue106=(r4).wwww;r7.w=nativeValue106.w;
uint nativeUavAddress107=(floatBitsToUint((r1).zzzz)).x;
if(nativeUavAddress107<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress107]=(r7).xyzw;
uint nativeUavAddress108=(floatBitsToUint((r1).wwww)).x;
if(nativeUavAddress108<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress108]=(r5).xyzw;
vec4 nativeValue109=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000005u,0x00000005u,0x00000005u,0x00000005u)))));r0.y=nativeValue109.y;
vec4 nativeValue110=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.zw=nativeValue110.zw;
uint nativeUavAddress111=(floatBitsToUint((r0).yyyy)).x;
if(nativeUavAddress111<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress111]=(r2).xyzw;
}
return;
}

void main(){d2SourceCompute();}
