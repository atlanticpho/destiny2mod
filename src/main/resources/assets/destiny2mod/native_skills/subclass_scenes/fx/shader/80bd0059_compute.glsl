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
vec4 nativeValue9=sourceLoad_t0(floatBitsToUint((r2).yyyy)).wxyz;r4.xyz=nativeValue9.xyz;
vec4 nativeValue10=sourceLoad_t0(floatBitsToUint((r2).zzzz)).xyzw;r5.xyzw=nativeValue10.xyzw;
vec4 nativeValue11=sourceLoad_t0(floatBitsToUint((r2).wwww)).yxzw;r2.y=nativeValue11.y;
vec4 nativeValue12=sourceSat((r5).yzxy);r6.xyz=nativeValue12.xyz;
vec4 nativeValue13=fma((r6).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x3e65592eu,0xbfa34f72u,0xc051a7b9u)),uintBitsToFloat(uvec4(0x00000000u,0x3f0086adu,0x40634f72u,0x3f800000u)));r0.yzw=nativeValue13.yzw;
vec4 nativeValue14=((r6).xxxx)*((r6).xxxx);r7.x=nativeValue14.x;
vec4 nativeValue15=((r0).yyyy)*((r7).xxxx);r0.y=nativeValue15.y;
vec4 nativeValue16=fma((r6).xxxx,uintBitsToFloat(uvec4(0x3e8c4630u,0x3e8c4630u,0x3e8c4630u,0x3e8c4630u)),(r0).yyyy);r0.y=nativeValue16.y;
vec4 nativeValue17=sourceMin((r0).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue17.y;
vec4 nativeValue18=fma((r0).yyyy,uintBitsToFloat(uvec4(0x3f19999au,0x3f19999au,0x3f19999au,0x3f19999au)),uintBitsToFloat(uvec4(0x3ecccccdu,0x3ecccccdu,0x3ecccccdu,0x3ecccccdu)));r0.y=nativeValue18.y;
vec4 nativeValue19=sourceSat(fma((C_cb0[2]).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x3e000000u,0x3e4ccccdu,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0xbe800000u,0xbf19999au,0x00000000u))));r7.yz=nativeValue19.yz;
vec4 nativeValue20=fma((r7).yyzy,uintBitsToFloat(uvec4(0x00000000u,0x3f000000u,0x3f266666u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0x3f000000u,0x3eb33333u,0x00000000u)));r7.yz=nativeValue20.yz;
vec4 nativeValue21=((r0).yyyy)*((r7).yyyy);r8.x=nativeValue21.x;
vec4 nativeValue22=sourceSat((r1).wwww);r0.y=nativeValue22.y;
vec4 nativeValue23=fma((r0).yyyy,uintBitsToFloat(uvec4(0x3f0d3dc9u,0xc393d1ceu,0x3e473e25u,0x00000000u)),uintBitsToFloat(uvec4(0xc0069ee4u,0x42a899c5u,0x3f92cd6cu,0x00000000u)));r9.xyz=nativeValue23.xyz;
vec4 nativeValue24=((r0).yyyy)*((r0).yyyy);r7.y=nativeValue24.y;
vec4 nativeValue25=((r7).yyyy)*((r9).xxxx);r7.w=nativeValue25.w;
vec4 nativeValue26=sourceSat(fma((r0).yyyy,uintBitsToFloat(uvec4(0x40234f72u,0x40234f72u,0x40234f72u,0x40234f72u)),(r7).wwww));r7.w=nativeValue26.w;
vec4 nativeValue27=fma((r7).wwww,uintBitsToFloat(uvec4(0x3eb33333u,0x3eb33333u,0x3eb33333u,0x3eb33333u)),uintBitsToFloat(uvec4(0x3e19999au,0x3e19999au,0x3e19999au,0x3e19999au)));r8.y=nativeValue27.y;
vec4 nativeValue28=sourceSat(fma((r0).zzzz,(r7).xxxx,(r0).wwww));r0.z=nativeValue28.z;
vec4 nativeValue29=fma((r0).zzzz,uintBitsToFloat(uvec4(0x3ca3d70au,0x3ca3d70au,0x3ca3d70au,0x3ca3d70au)),uintBitsToFloat(uvec4(0x3c23d70au,0x3c23d70au,0x3c23d70au,0x3c23d70au)));r0.z=nativeValue29.z;
vec4 nativeValue30=fma((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0xc038290fu,0xc40e37f9u,0x4052e5e2u)),uintBitsToFloat(uvec4(0x00000000u,0x3fc49cedu,0x4303ebfau,0xc0b66d44u)));r10.xyzw=nativeValue30.xyzw;
vec4 nativeValue31=fma((r9).yyyz,(r7).yyyy,(r10).xxxy);r7.xw=nativeValue31.xw;
vec4 nativeValue32=uintBitsToFloat(uvec4(greaterThanEqual((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3e503687u,0x3f800000u,0x00000000u))))*0xffffffffu);r9.xyz=nativeValue32.xyz;
vec4 nativeValue33=uintBitsToFloat((floatBitsToUint((r9).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r9.xyz=nativeValue33.xyz;
vec4 nativeValue34=((r9).yzyy)+((r9).xyxx);r9.xy=nativeValue34.xy;
vec4 nativeValue35=((r9).xyxx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x00000000u,0x00000000u)));r9.xy=nativeValue35.xy;
vec4 nativeValue36=((r9).xyxx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x00000000u,0x00000000u)));r9.xy=nativeValue36.xy;
vec4 nativeValue37=fract((r9).xyxx);r9.xy=nativeValue37.xy;
vec4 nativeValue38=((r7).xxxw)*((r9).xxxy);r7.xw=nativeValue38.xw;
vec4 nativeValue39=((r7).xxxw)+((r7).xxxw);r7.xw=nativeValue39.xw;
vec4 nativeValue40=sourceSat(((r7).wwww)+((r7).xxxx));r0.w=nativeValue40.w;
vec4 nativeValue41=((r0).wwww)*((r0).zzzz);r0.z=nativeValue41.z;
vec4 nativeValue42=((r7).zzzz)*((r0).zzzz);r8.z=nativeValue42.z;
vec4 nativeValue43=fma((r6).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3ec91383u,0x40f5c294u)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0xc0d5c294u)));r0.zw=nativeValue43.zw;
vec4 nativeValue44=uintBitsToFloat(uvec4(greaterThanEqual((r6).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f6aaab0u,0x3f800000u))))*0xffffffffu);r7.xzw=nativeValue44.xzw;
vec4 nativeValue45=uintBitsToFloat((floatBitsToUint((r7).xzxw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x3f800000u)))));r9.xyw=nativeValue45.xyw;
vec4 nativeValue46=((r9).yyww)+((r9).xxyw);r7.xzw=nativeValue46.xzw;
vec4 nativeValue47=((r7).xxzw)+(uintBitsToFloat(uvec4(0x358637bdu,0x00000000u,0x358637bdu,0x358637bdu)));r7.xzw=nativeValue47.xzw;
vec4 nativeValue48=((r7).xxzw)*(uintBitsToFloat(uvec4(0x3f000000u,0x00000000u,0x3f000000u,0x3f000000u)));r7.xzw=nativeValue48.xzw;
vec4 nativeValue49=fract((r7).xxzw);r7.xzw=nativeValue49.xzw;
vec4 nativeValue50=((r0).zzzw)*((r7).xxxz);r0.zw=nativeValue50.zw;
vec4 nativeValue51=((r0).zzzw)*(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x40000000u,0x40000000u)));r0.zw=nativeValue51.zw;
vec4 nativeValue52=((r0).wwww)+((r0).zzzz);r0.z=nativeValue52.z;
vec4 nativeValue53=fma((r7).wwww,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r0).zzzz);r0.z=nativeValue53.z;
vec4 nativeValue54=sourceSat(fma((r9).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r0).zzzz));r0.z=nativeValue54.z;
vec4 nativeValue55=fma((r0).zzzz,uintBitsToFloat(uvec4(0x41c00000u,0x41c00000u,0x41c00000u,0x41c00000u)),uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.z=nativeValue55.z;
vec4 nativeValue56=fma((r0).yyyy,uintBitsToFloat(uvec4(0xbea9ac9bu,0x3fc206b8u,0x425bcb45u,0xbf288c82u)),uintBitsToFloat(uvec4(0x00000000u,0x3f63c515u,0xc1b7bdecu,0x400ec582u)));r9.xyzw=nativeValue56.xyzw;
vec4 nativeValue57=fma((r10).zzwz,(r7).yyyy,(r9).xxyx);r7.xz=nativeValue57.xz;
vec4 nativeValue58=uintBitsToFloat(uvec4(greaterThanEqual((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3e1d0353u,0x3f800000u,0x00000000u))))*0xffffffffu);r10.xyz=nativeValue58.xyz;
vec4 nativeValue59=uintBitsToFloat((floatBitsToUint((r10).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r10.xyz=nativeValue59.xyz;
vec4 nativeValue60=((r10).yzyy)+((r10).xyxx);r9.xy=nativeValue60.xy;
vec4 nativeValue61=((r9).xyxx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x00000000u,0x00000000u)));r9.xy=nativeValue61.xy;
vec4 nativeValue62=((r9).xyxx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x00000000u,0x00000000u)));r9.xy=nativeValue62.xy;
vec4 nativeValue63=fract((r9).xyxx);r9.xy=nativeValue63.xy;
vec4 nativeValue64=((r7).xxzx)*((r9).xxyx);r7.xz=nativeValue64.xz;
vec4 nativeValue65=((r7).xxzx)+((r7).xxzx);r7.xz=nativeValue65.xz;
vec4 nativeValue66=sourceSat(((r7).zzzz)+((r7).xxxx));r0.w=nativeValue66.w;
vec4 nativeValue67=((r0).wwww)*((r0).zzzz);r8.w=nativeValue67.w;
vec4 nativeValue68=fma((r6).yyyy,uintBitsToFloat(uvec4(0x3de81b22u,0x00000000u,0x49398653u,0x3eb17e56u)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0xc8b98651u,0x3f2740d5u)));r7.xzw=nativeValue68.xzw;
vec4 nativeValue69=uintBitsToFloat(uvec4(greaterThanEqual((r6).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3f000000u,0x3f000011u,0x3f800000u))))*0xffffffffu);r10.xyzw=nativeValue69.xyzw;
vec4 nativeValue70=uintBitsToFloat((floatBitsToUint((r10).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r10.xyzw=nativeValue70.xyzw;
vec4 nativeValue71=((r10).yzwy)+((r10).xyzx);r10.xyz=nativeValue71.xyz;
vec4 nativeValue72=((r10).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r10.xyz=nativeValue72.xyz;
vec4 nativeValue73=((r10).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r10.xyz=nativeValue73.xyz;
vec4 nativeValue74=fract((r10).xyzx);r10.xyz=nativeValue74.xyz;
vec4 nativeValue75=((r7).xxzw)*((r10).xxyz);r7.xzw=nativeValue75.xzw;
vec4 nativeValue76=((r7).xxxz)*(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x40000000u,0x40000000u)));r0.zw=nativeValue76.zw;
vec4 nativeValue77=((r0).wwww)+((r0).zzzz);r0.z=nativeValue77.z;
vec4 nativeValue78=fma((r7).wwww,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r0).zzzz);r0.z=nativeValue78.z;
vec4 nativeValue79=sourceSat(fma((r10).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r0).zzzz));r0.z=nativeValue79.z;
vec4 nativeValue80=fma((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0xc01f219fu,0x00000000u)),uintBitsToFloat(uvec4(0x3f800000u,0x00000000u,0x3f69fcf4u,0x00000000u)));r7.xz=nativeValue80.xz;
vec4 nativeValue81=fma((r9).zwzz,(r7).yyyy,(r7).xzxx);r7.xy=nativeValue81.xy;
vec4 nativeValue82=uintBitsToFloat(uvec4(greaterThanEqual((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3e75c28fu,0x3f800000u,0x00000000u))))*0xffffffffu);r9.xyz=nativeValue82.xyz;
vec4 nativeValue83=uintBitsToFloat((floatBitsToUint((r9).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r9.xyz=nativeValue83.xyz;
vec4 nativeValue84=((r9).yyyz)+((r9).xxxy);r0.yw=nativeValue84.yw;
vec4 nativeValue85=((r0).yyyw)+(uintBitsToFloat(uvec4(0x00000000u,0x358637bdu,0x00000000u,0x358637bdu)));r0.yw=nativeValue85.yw;
vec4 nativeValue86=((r0).yyyw)*(uintBitsToFloat(uvec4(0x00000000u,0x3f000000u,0x00000000u,0x3f000000u)));r0.yw=nativeValue86.yw;
vec4 nativeValue87=fract((r0).yyyw);r0.yw=nativeValue87.yw;
vec4 nativeValue88=((r7).xxxy)*((r0).yyyw);r0.yw=nativeValue88.yw;
vec4 nativeValue89=((r0).yyyw)+((r0).yyyw);r0.yw=nativeValue89.yw;
vec4 nativeValue90=sourceSat(((r0).wwww)+((r0).yyyy));r0.y=nativeValue90.y;
vec4 nativeValue91=fma((r0).zzzz,uintBitsToFloat(uvec4(0x3f37fe8fu,0x3e3250b5u,0x3d0a5ce6u,0x00000000u)),uintBitsToFloat(uvec4(0x3db6f7e4u,0x3cb90647u,0x3b638a7eu,0x00000000u)));r7.xyz=nativeValue91.xyz;
vec4 nativeValue92=fma((r0).yyyy,(r7).xyzx,uintBitsToFloat(uvec4(0x3e4489d2u,0x3b9d94d1u,0x3ac1fc8fu,0x00000000u)));r7.xyz=nativeValue92.xyz;
vec4 nativeValue93=uintBitsToFloat((floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx))<<(floatBitsToUint(uintBitsToFloat(uvec4(0x00000003u,0x00000003u,0x00000003u,0x00000003u)))&uvec4(31u)));r0.y=nativeValue93.y;
vec4 nativeValue94=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint((r0).xxxx)));r0.x=nativeValue94.x;
vec4 nativeValue95=uintBitsToFloat(uvec4(0x3f800000u,0x3f000000u,0x00000000u,0x00000000u));r6.xy=nativeValue95.xy;
vec4 nativeValue96=(C_cb0[2]).wwww;r6.w=nativeValue96.w;
uint nativeUavAddress97=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress97<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress97]=(r6).xyzw;
vec4 nativeValue98=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r9.xyzw=nativeValue98.xyzw;
uint nativeUavAddress99=(floatBitsToUint((r9).xxxx)).x;
if(nativeUavAddress99<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress99]=(r1).xyzw;
uint nativeUavAddress100=(floatBitsToUint((r9).yyyy)).x;
if(nativeUavAddress100<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress100]=(r3).xyzw;
vec4 nativeValue101=(r4).yyyy;r7.w=nativeValue101.w;
uint nativeUavAddress102=(floatBitsToUint((r9).zzzz)).x;
if(nativeUavAddress102<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress102]=(r7).xyzw;
vec4 nativeValue103=(r6).zwzz;r1.xyw=nativeValue103.xyw;
vec4 nativeValue104=(r4).zzzz;r1.z=nativeValue104.z;
uint nativeUavAddress105=(floatBitsToUint((r9).wwww)).x;
if(nativeUavAddress105<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress105]=(r1).xyzw;
vec4 nativeValue106=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000005u,0x00000006u,0x00000007u)))));r0.yzw=nativeValue106.yzw;
uint nativeUavAddress107=(floatBitsToUint((r0).yyyy)).x;
if(nativeUavAddress107<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress107]=(r8).xyzw;
vec4 nativeValue108=(r5).xxyz;r4.yzw=nativeValue108.yzw;
uint nativeUavAddress109=(floatBitsToUint((r0).zzzz)).x;
if(nativeUavAddress109<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress109]=(r4).xyzw;
vec4 nativeValue110=(r5).wwww;r2.x=nativeValue110.x;
vec4 nativeValue111=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.zw=nativeValue111.zw;
uint nativeUavAddress112=(floatBitsToUint((r0).wwww)).x;
if(nativeUavAddress112<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress112]=(r2).xyzw;
}
return;
}

void main(){d2SourceCompute();}
