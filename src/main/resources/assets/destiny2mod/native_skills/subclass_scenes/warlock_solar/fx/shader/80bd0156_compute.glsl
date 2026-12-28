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
vec4 r0,r1,r2,r3,r4,r5,r6,r7,r8,r9;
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
vec4 nativeValue10=sourceLoad_t0(floatBitsToUint((r0).zzzz)).xywz;r3.xyz=nativeValue10.xyz;
vec4 nativeValue11=sourceLoad_t0(floatBitsToUint((r0).wwww)).wxyz;r4.yzw=nativeValue11.yzw;
vec4 nativeValue12=sourceSat((r3).zzzz);r5.z=nativeValue12.z;
vec4 nativeValue13=sourceSat((r4).yyzy);r0.yz=nativeValue13.yz;
vec4 nativeValue14=fma((r0).yyyy,uintBitsToFloat(uvec4(0x3e65592eu,0xbfa34f72u,0xc051a7b9u,0x00000000u)),uintBitsToFloat(uvec4(0x3f0086adu,0x40634f72u,0x3f800000u,0x00000000u)));r6.xyz=nativeValue14.xyz;
vec4 nativeValue15=((r0).yyyy)*((r0).yyyy);r0.w=nativeValue15.w;
vec4 nativeValue16=((r0).wwww)*((r6).xxxx);r3.w=nativeValue16.w;
vec4 nativeValue17=fma((r0).yyyy,uintBitsToFloat(uvec4(0x3e8c4630u,0x3e8c4630u,0x3e8c4630u,0x3e8c4630u)),(r3).wwww);r0.y=nativeValue17.y;
vec4 nativeValue18=sourceMin((r0).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue18.y;
vec4 nativeValue19=fma((r0).yyyy,uintBitsToFloat(uvec4(0x3f19999au,0x3f19999au,0x3f19999au,0x3f19999au)),uintBitsToFloat(uvec4(0x3ecccccdu,0x3ecccccdu,0x3ecccccdu,0x3ecccccdu)));r0.y=nativeValue19.y;
vec4 nativeValue20=sourceSat(fma((C_cb0[2]).xxxx,uintBitsToFloat(uvec4(0x3e000000u,0x00000000u,0x00000000u,0x3e4ccccdu)),uintBitsToFloat(uvec4(0xbe800000u,0x00000000u,0x00000000u,0xbf19999au))));r6.xw=nativeValue20.xw;
vec4 nativeValue21=fma((r6).xxxw,uintBitsToFloat(uvec4(0x3f000000u,0x00000000u,0x00000000u,0x3f266666u)),uintBitsToFloat(uvec4(0x3f000000u,0x00000000u,0x00000000u,0x3eb33333u)));r6.xw=nativeValue21.xw;
vec4 nativeValue22=((r0).yyyy)*((r6).xxxx);r7.x=nativeValue22.x;
vec4 nativeValue23=sourceSat((r1).wwww);r0.y=nativeValue23.y;
vec4 nativeValue24=fma((r0).yyyy,uintBitsToFloat(uvec4(0x3f0d3dc9u,0xc393d1ceu,0x3e473e25u,0x00000000u)),uintBitsToFloat(uvec4(0xc0069ee4u,0x42a899c5u,0x3f92cd6cu,0x00000000u)));r8.xyz=nativeValue24.xyz;
vec4 nativeValue25=((r0).yyyy)*((r0).yyyy);r3.w=nativeValue25.w;
vec4 nativeValue26=((r3).wwww)*((r8).xxxx);r6.x=nativeValue26.x;
vec4 nativeValue27=sourceSat(fma((r0).yyyy,uintBitsToFloat(uvec4(0x40234f72u,0x40234f72u,0x40234f72u,0x40234f72u)),(r6).xxxx));r6.x=nativeValue27.x;
vec4 nativeValue28=fma((r6).xxxx,uintBitsToFloat(uvec4(0x3eb33333u,0x3eb33333u,0x3eb33333u,0x3eb33333u)),uintBitsToFloat(uvec4(0x3e19999au,0x3e19999au,0x3e19999au,0x3e19999au)));r7.y=nativeValue28.y;
vec4 nativeValue29=sourceSat(fma((r6).yyyy,(r0).wwww,(r6).zzzz));r0.w=nativeValue29.w;
vec4 nativeValue30=fma((r0).wwww,uintBitsToFloat(uvec4(0x3ca3d70au,0x3ca3d70au,0x3ca3d70au,0x3ca3d70au)),uintBitsToFloat(uvec4(0x3c23d70au,0x3c23d70au,0x3c23d70au,0x3c23d70au)));r0.w=nativeValue30.w;
vec4 nativeValue31=fma((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0xc038290fu,0xc40e37f9u,0x4052e5e2u)),uintBitsToFloat(uvec4(0x00000000u,0x3fc49cedu,0x4303ebfau,0xc0b66d44u)));r9.xyzw=nativeValue31.xyzw;
vec4 nativeValue32=fma((r8).yzyy,(r3).wwww,(r9).xyxx);r6.xy=nativeValue32.xy;
vec4 nativeValue33=uintBitsToFloat(uvec4(greaterThanEqual((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3e503687u,0x3f800000u,0x00000000u))))*0xffffffffu);r8.xyz=nativeValue33.xyz;
vec4 nativeValue34=uintBitsToFloat((floatBitsToUint((r8).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r8.xyz=nativeValue34.xyz;
vec4 nativeValue35=((r8).yzyy)+((r8).xyxx);r8.xy=nativeValue35.xy;
vec4 nativeValue36=((r8).xyxx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x00000000u,0x00000000u)));r8.xy=nativeValue36.xy;
vec4 nativeValue37=((r8).xyxx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x00000000u,0x00000000u)));r8.xy=nativeValue37.xy;
vec4 nativeValue38=fract((r8).xyxx);r8.xy=nativeValue38.xy;
vec4 nativeValue39=((r6).xyxx)*((r8).xyxx);r6.xy=nativeValue39.xy;
vec4 nativeValue40=((r6).xyxx)+((r6).xyxx);r6.xy=nativeValue40.xy;
vec4 nativeValue41=sourceSat(((r6).yyyy)+((r6).xxxx));r6.x=nativeValue41.x;
vec4 nativeValue42=((r0).wwww)*((r6).xxxx);r0.w=nativeValue42.w;
vec4 nativeValue43=((r6).wwww)*((r0).wwww);r7.z=nativeValue43.z;
vec4 nativeValue44=fma((r0).zzzz,uintBitsToFloat(uvec4(0x3ec91383u,0x40f5c294u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0xc0d5c294u,0x00000000u,0x00000000u)));r6.xy=nativeValue44.xy;
vec4 nativeValue45=uintBitsToFloat(uvec4(greaterThanEqual((r0).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x3f6aaab0u,0x3f800000u,0x00000000u))))*0xffffffffu);r8.xyz=nativeValue45.xyz;
vec4 nativeValue46=uintBitsToFloat((floatBitsToUint((r8).xyxz))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x3f800000u)))));r8.xyw=nativeValue46.xyw;
vec4 nativeValue47=((r8).ywwy)+((r8).xywx);r8.xyz=nativeValue47.xyz;
vec4 nativeValue48=((r8).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r8.xyz=nativeValue48.xyz;
vec4 nativeValue49=((r8).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r8.xyz=nativeValue49.xyz;
vec4 nativeValue50=fract((r8).xyzx);r8.xyz=nativeValue50.xyz;
vec4 nativeValue51=((r6).xyxx)*((r8).xyxx);r6.xy=nativeValue51.xy;
vec4 nativeValue52=((r6).xyxx)*(uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x00000000u,0x00000000u)));r6.xy=nativeValue52.xy;
vec4 nativeValue53=((r6).yyyy)+((r6).xxxx);r0.w=nativeValue53.w;
vec4 nativeValue54=fma((r8).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r0).wwww);r0.w=nativeValue54.w;
vec4 nativeValue55=sourceSat(fma((r8).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r0).wwww));r0.w=nativeValue55.w;
vec4 nativeValue56=fma((r0).wwww,uintBitsToFloat(uvec4(0x41980000u,0x41980000u,0x41980000u,0x41980000u)),uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.w=nativeValue56.w;
vec4 nativeValue57=fma((r0).yyyy,uintBitsToFloat(uvec4(0xbea9ac9bu,0x3fc206b8u,0x425bcb45u,0xbf288c82u)),uintBitsToFloat(uvec4(0x00000000u,0x3f63c515u,0xc1b7bdecu,0x400ec582u)));r6.xyzw=nativeValue57.xyzw;
vec4 nativeValue58=fma((r9).zwzz,(r3).wwww,(r6).xyxx);r6.xy=nativeValue58.xy;
vec4 nativeValue59=uintBitsToFloat(uvec4(greaterThanEqual((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3e1d0353u,0x3f800000u,0x00000000u))))*0xffffffffu);r8.xyz=nativeValue59.xyz;
vec4 nativeValue60=uintBitsToFloat((floatBitsToUint((r8).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r8.xyz=nativeValue60.xyz;
vec4 nativeValue61=((r8).yzyy)+((r8).xyxx);r8.xy=nativeValue61.xy;
vec4 nativeValue62=((r8).xyxx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x00000000u,0x00000000u)));r8.xy=nativeValue62.xy;
vec4 nativeValue63=((r8).xyxx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x00000000u,0x00000000u)));r8.xy=nativeValue63.xy;
vec4 nativeValue64=fract((r8).xyxx);r8.xy=nativeValue64.xy;
vec4 nativeValue65=((r6).xyxx)*((r8).xyxx);r6.xy=nativeValue65.xy;
vec4 nativeValue66=((r6).xyxx)+((r6).xyxx);r6.xy=nativeValue66.xy;
vec4 nativeValue67=sourceSat(((r6).yyyy)+((r6).xxxx));r6.x=nativeValue67.x;
vec4 nativeValue68=((r0).wwww)*((r6).xxxx);r7.w=nativeValue68.w;
vec4 nativeValue69=fma((r0).zzzz,uintBitsToFloat(uvec4(0x3de81b22u,0x49398653u,0x3eb17e56u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0xc8b98651u,0x3f2740d5u,0x00000000u)));r8.xyz=nativeValue69.xyz;
vec4 nativeValue70=uintBitsToFloat(uvec4(greaterThanEqual((r0).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x3f000000u,0x3f000011u,0x3f800000u))))*0xffffffffu);r9.xyzw=nativeValue70.xyzw;
vec4 nativeValue71=uintBitsToFloat((floatBitsToUint((r9).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r9.xyzw=nativeValue71.xyzw;
vec4 nativeValue72=((r9).yzwy)+((r9).xyzx);r9.xyz=nativeValue72.xyz;
vec4 nativeValue73=((r9).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r9.xyz=nativeValue73.xyz;
vec4 nativeValue74=((r9).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r9.xyz=nativeValue74.xyz;
vec4 nativeValue75=fract((r9).xyzx);r9.xyz=nativeValue75.xyz;
vec4 nativeValue76=((r8).xyzx)*((r9).xyzx);r8.xyz=nativeValue76.xyz;
vec4 nativeValue77=((r8).xxxy)*(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x40000000u,0x40000000u)));r0.zw=nativeValue77.zw;
vec4 nativeValue78=((r0).wwww)+((r0).zzzz);r0.z=nativeValue78.z;
vec4 nativeValue79=fma((r8).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r0).zzzz);r0.z=nativeValue79.z;
vec4 nativeValue80=sourceSat(fma((r9).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r0).zzzz));r0.z=nativeValue80.z;
vec4 nativeValue81=fma((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0xc01f219fu,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x3f800000u,0x3f69fcf4u,0x00000000u,0x00000000u)));r6.xy=nativeValue81.xy;
vec4 nativeValue82=fma((r6).zwzz,(r3).wwww,(r6).xyxx);r6.xy=nativeValue82.xy;
vec4 nativeValue83=uintBitsToFloat(uvec4(greaterThanEqual((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3e75c28fu,0x3f800000u,0x00000000u))))*0xffffffffu);r8.xyz=nativeValue83.xyz;
vec4 nativeValue84=uintBitsToFloat((floatBitsToUint((r8).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r8.xyz=nativeValue84.xyz;
vec4 nativeValue85=((r8).yyyz)+((r8).xxxy);r0.yw=nativeValue85.yw;
vec4 nativeValue86=((r0).yyyw)+(uintBitsToFloat(uvec4(0x00000000u,0x358637bdu,0x00000000u,0x358637bdu)));r0.yw=nativeValue86.yw;
vec4 nativeValue87=((r0).yyyw)*(uintBitsToFloat(uvec4(0x00000000u,0x3f000000u,0x00000000u,0x3f000000u)));r0.yw=nativeValue87.yw;
vec4 nativeValue88=fract((r0).yyyw);r0.yw=nativeValue88.yw;
vec4 nativeValue89=((r6).xxxy)*((r0).yyyw);r0.yw=nativeValue89.yw;
vec4 nativeValue90=((r0).yyyw)+((r0).yyyw);r0.yw=nativeValue90.yw;
vec4 nativeValue91=sourceSat(((r0).wwww)+((r0).yyyy));r0.y=nativeValue91.y;
vec4 nativeValue92=fma((r0).zzzz,uintBitsToFloat(uvec4(0x3f37fe8fu,0x3e3250b5u,0x3d0a5ce6u,0x00000000u)),uintBitsToFloat(uvec4(0x3db6f7e4u,0x3cb90647u,0x3b638a7eu,0x00000000u)));r6.xyz=nativeValue92.xyz;
vec4 nativeValue93=fma((r0).yyyy,(r6).xyzx,uintBitsToFloat(uvec4(0x3e4489d2u,0x3b9d94d1u,0x3ac1fc8fu,0x00000000u)));r6.xyz=nativeValue93.xyz;
vec4 nativeValue94=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000007u,0x00000007u,0x00000007u,0x00000007u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).xxxx));r0.x=nativeValue94.x;
vec4 nativeValue95=uintBitsToFloat(uvec4(0x3f800000u,0x3f000000u,0x00000000u,0x00000000u));r5.xy=nativeValue95.xy;
vec4 nativeValue96=(C_cb0[2]).wwww;r5.w=nativeValue96.w;
uint nativeUavAddress97=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress97<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress97]=(r5).xyzw;
vec4 nativeValue98=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r8.xyzw=nativeValue98.xyzw;
uint nativeUavAddress99=(floatBitsToUint((r8).xxxx)).x;
if(nativeUavAddress99<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress99]=(r1).xyzw;
uint nativeUavAddress100=(floatBitsToUint((r8).yyyy)).x;
if(nativeUavAddress100<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress100]=(r2).xyzw;
vec4 nativeValue101=(r3).xxxx;r6.w=nativeValue101.w;
uint nativeUavAddress102=(floatBitsToUint((r8).zzzz)).x;
if(nativeUavAddress102<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress102]=(r6).xyzw;
vec4 nativeValue103=(r5).zwzz;r1.xyw=nativeValue103.xyw;
vec4 nativeValue104=(r3).yyyy;r1.z=nativeValue104.z;
uint nativeUavAddress105=(floatBitsToUint((r8).wwww)).x;
if(nativeUavAddress105<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress105]=(r1).xyzw;
vec4 nativeValue106=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000005u,0x00000006u,0x00000000u)))));r0.yz=nativeValue106.yz;
uint nativeUavAddress107=(floatBitsToUint((r0).yyyy)).x;
if(nativeUavAddress107<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress107]=(r7).xyzw;
vec4 nativeValue108=(r3).zzzz;r4.x=nativeValue108.x;
uint nativeUavAddress109=(floatBitsToUint((r0).zzzz)).x;
if(nativeUavAddress109<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress109]=(r4).xyzw;
}
return;
}

void main(){d2SourceCompute();}
