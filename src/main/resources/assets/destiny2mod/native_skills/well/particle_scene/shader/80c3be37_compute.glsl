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
vec4 nativeValue5=uintBitsToFloat((floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx))<<(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000002u,0x00000003u)))&uvec4(31u)));r0.zw=nativeValue5.zw;
vec4 nativeValue6=uintBitsToFloat((floatBitsToUint((r0).wzww))+(floatBitsToUint((r0).xyxx)));r0.xy=nativeValue6.xy;
vec4 nativeValue7=sourceLoad_t0(floatBitsToUint((r0).yyyy)).xyzw;r1.xyzw=nativeValue7.xyzw;
vec4 nativeValue8=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000000u)))));r2.xyz=nativeValue8.xyz;
vec4 nativeValue9=sourceLoad_t0(floatBitsToUint((r2).xxxx)).xyzw;r3.xyzw=nativeValue9.xyzw;
vec4 nativeValue10=sourceLoad_t0(floatBitsToUint((r2).yyyy)).wxyz;r4.xyz=nativeValue10.xyz;
vec4 nativeValue11=sourceLoad_t0(floatBitsToUint((r2).zzzz)).wxyz;r2.xyzw=nativeValue11.xyzw;
vec4 nativeValue12=sourceSat((r2).zwyz);r5.xyz=nativeValue12.xyz;
vec4 nativeValue13=fma((r5).xxxx,uintBitsToFloat(uvec4(0x3e65592eu,0xbfa34f72u,0xc051a7b9u,0x00000000u)),uintBitsToFloat(uvec4(0x3f0086adu,0x40634f72u,0x3f800000u,0x00000000u)));r6.xyz=nativeValue13.xyz;
vec4 nativeValue14=((r5).xxxx)*((r5).xxxx);r0.y=nativeValue14.y;
vec4 nativeValue15=((r0).yyyy)*((r6).xxxx);r0.z=nativeValue15.z;
vec4 nativeValue16=fma((r5).xxxx,uintBitsToFloat(uvec4(0x3e8c4630u,0x3e8c4630u,0x3e8c4630u,0x3e8c4630u)),(r0).zzzz);r0.z=nativeValue16.z;
vec4 nativeValue17=sourceMin((r0).zzzz,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.z=nativeValue17.z;
vec4 nativeValue18=fma((r0).zzzz,uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)),uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r7.x=nativeValue18.x;
vec4 nativeValue19=sourceSat((r1).wwww);r0.z=nativeValue19.z;
vec4 nativeValue20=fma((r0).zzzz,uintBitsToFloat(uvec4(0x3f0d3dc9u,0xc393d1ceu,0x3e473e25u,0x00000000u)),uintBitsToFloat(uvec4(0xc0069ee4u,0x42a899c5u,0x3f92cd6cu,0x00000000u)));r8.xyz=nativeValue20.xyz;
vec4 nativeValue21=((r0).zzzz)*((r0).zzzz);r6.x=nativeValue21.x;
vec4 nativeValue22=((r6).xxxx)*((r8).xxxx);r6.w=nativeValue22.w;
vec4 nativeValue23=sourceSat(fma((r0).zzzz,uintBitsToFloat(uvec4(0x40234f72u,0x40234f72u,0x40234f72u,0x40234f72u)),(r6).wwww));r6.w=nativeValue23.w;
vec4 nativeValue24=fma((r6).wwww,uintBitsToFloat(uvec4(0x3eb33333u,0x3eb33333u,0x3eb33333u,0x3eb33333u)),uintBitsToFloat(uvec4(0x3e19999au,0x3e19999au,0x3e19999au,0x3e19999au)));r7.y=nativeValue24.y;
vec4 nativeValue25=sourceSat(fma((r6).yyyy,(r0).yyyy,(r6).zzzz));r0.y=nativeValue25.y;
vec4 nativeValue26=fma((r0).yyyy,uintBitsToFloat(uvec4(0x3c23d70au,0x3c23d70au,0x3c23d70au,0x3c23d70au)),uintBitsToFloat(uvec4(0x3ba3d70au,0x3ba3d70au,0x3ba3d70au,0x3ba3d70au)));r0.y=nativeValue26.y;
vec4 nativeValue27=fma((r0).zzzz,uintBitsToFloat(uvec4(0x00000000u,0xc038290fu,0xc40e37f9u,0x4052e5e2u)),uintBitsToFloat(uvec4(0x00000000u,0x3fc49cedu,0x4303ebfau,0xc0b66d44u)));r9.xyzw=nativeValue27.xyzw;
vec4 nativeValue28=fma((r8).yyzy,(r6).xxxx,(r9).xxyx);r6.yz=nativeValue28.yz;
vec4 nativeValue29=uintBitsToFloat(uvec4(greaterThanEqual((r0).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x3e503687u,0x3f800000u,0x00000000u))))*0xffffffffu);r8.xyz=nativeValue29.xyz;
vec4 nativeValue30=uintBitsToFloat((floatBitsToUint((r8).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r8.xyz=nativeValue30.xyz;
vec4 nativeValue31=((r8).yzyy)+((r8).xyxx);r8.xy=nativeValue31.xy;
vec4 nativeValue32=((r8).xyxx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x00000000u,0x00000000u)));r8.xy=nativeValue32.xy;
vec4 nativeValue33=((r8).xyxx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x00000000u,0x00000000u)));r8.xy=nativeValue33.xy;
vec4 nativeValue34=fract((r8).xyxx);r8.xy=nativeValue34.xy;
vec4 nativeValue35=((r6).yyzy)*((r8).xxyx);r6.yz=nativeValue35.yz;
vec4 nativeValue36=((r6).yyzy)+((r6).yyzy);r6.yz=nativeValue36.yz;
vec4 nativeValue37=sourceSat(((r6).zzzz)+((r6).yyyy));r6.y=nativeValue37.y;
vec4 nativeValue38=((r0).yyyy)*((r6).yyyy);r0.y=nativeValue38.y;
vec4 nativeValue39=sourceSat(fma((C_cb0[2]).yyyy,uintBitsToFloat(uvec4(0x3e4ccccdu,0x3e4ccccdu,0x3e4ccccdu,0x3e4ccccdu)),uintBitsToFloat(uvec4(0xbf19999au,0xbf19999au,0xbf19999au,0xbf19999au))));r6.y=nativeValue39.y;
vec4 nativeValue40=fma((r6).yyyy,uintBitsToFloat(uvec4(0x3f266666u,0x3f266666u,0x3f266666u,0x3f266666u)),uintBitsToFloat(uvec4(0x3eb33333u,0x3eb33333u,0x3eb33333u,0x3eb33333u)));r6.y=nativeValue40.y;
vec4 nativeValue41=((r0).yyyy)*((r6).yyyy);r7.z=nativeValue41.z;
vec4 nativeValue42=fma((r5).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3ec91383u,0x40f5c294u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0xc0d5c294u,0x00000000u)));r6.yz=nativeValue42.yz;
vec4 nativeValue43=uintBitsToFloat(uvec4(greaterThanEqual((r5).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3f6aaab0u,0x3f800000u,0x00000000u))))*0xffffffffu);r8.xyz=nativeValue43.xyz;
vec4 nativeValue44=uintBitsToFloat((floatBitsToUint((r8).xyxz))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x3f800000u)))));r8.xyw=nativeValue44.xyw;
vec4 nativeValue45=((r8).ywwy)+((r8).xywx);r8.xyz=nativeValue45.xyz;
vec4 nativeValue46=((r8).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r8.xyz=nativeValue46.xyz;
vec4 nativeValue47=((r8).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r8.xyz=nativeValue47.xyz;
vec4 nativeValue48=fract((r8).xyzx);r8.xyz=nativeValue48.xyz;
vec4 nativeValue49=((r6).yyzy)*((r8).xxyx);r6.yz=nativeValue49.yz;
vec4 nativeValue50=((r6).yyzy)*(uintBitsToFloat(uvec4(0x00000000u,0x40000000u,0x40000000u,0x00000000u)));r6.yz=nativeValue50.yz;
vec4 nativeValue51=((r6).zzzz)+((r6).yyyy);r0.y=nativeValue51.y;
vec4 nativeValue52=fma((r8).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r0).yyyy);r0.y=nativeValue52.y;
vec4 nativeValue53=sourceSat(fma((r8).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r0).yyyy));r0.y=nativeValue53.y;
vec4 nativeValue54=fma((r0).yyyy,uintBitsToFloat(uvec4(0x42a00000u,0x42a00000u,0x42a00000u,0x42a00000u)),uintBitsToFloat(uvec4(0x41a00000u,0x41a00000u,0x41a00000u,0x41a00000u)));r0.y=nativeValue54.y;
vec4 nativeValue55=fma((r0).zzzz,uintBitsToFloat(uvec4(0xbea9ac9bu,0x3fc206b8u,0xc14551b8u,0x40017e84u)),uintBitsToFloat(uvec4(0x00000000u,0x3f63c515u,0xbf053911u,0xc04242eau)));r8.xyzw=nativeValue55.xyzw;
vec4 nativeValue56=fma((r9).zzwz,(r6).xxxx,(r8).xxyx);r6.yz=nativeValue56.yz;
vec4 nativeValue57=uintBitsToFloat(uvec4(greaterThanEqual((r0).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x3e1d0353u,0x3f800000u,0x00000000u))))*0xffffffffu);r9.xyz=nativeValue57.xyz;
vec4 nativeValue58=uintBitsToFloat((floatBitsToUint((r9).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r9.xyz=nativeValue58.xyz;
vec4 nativeValue59=((r9).yzyy)+((r9).xyxx);r8.xy=nativeValue59.xy;
vec4 nativeValue60=((r8).xyxx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x00000000u,0x00000000u)));r8.xy=nativeValue60.xy;
vec4 nativeValue61=((r8).xyxx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x00000000u,0x00000000u)));r8.xy=nativeValue61.xy;
vec4 nativeValue62=fract((r8).xyxx);r8.xy=nativeValue62.xy;
vec4 nativeValue63=((r6).yyzy)*((r8).xxyx);r6.yz=nativeValue63.yz;
vec4 nativeValue64=((r6).yyzy)+((r6).yyzy);r6.yz=nativeValue64.yz;
vec4 nativeValue65=sourceSat(((r6).zzzz)+((r6).yyyy));r6.y=nativeValue65.y;
vec4 nativeValue66=((r0).yyyy)*((r6).yyyy);r7.w=nativeValue66.w;
vec4 nativeValue67=fma((r0).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3a2393eeu,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0x3f800000u,0x3f81744fu,0x00000000u)));r6.yz=nativeValue67.yz;
vec4 nativeValue68=fma((r8).zwzz,(r6).xxxx,(r6).yzyy);r6.xy=nativeValue68.xy;
vec4 nativeValue69=uintBitsToFloat(uvec4(greaterThanEqual((r0).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x3deeef1cu,0x3f800000u,0x00000000u))))*0xffffffffu);r8.xyz=nativeValue69.xyz;
vec4 nativeValue70=uintBitsToFloat((floatBitsToUint((r8).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r8.xyz=nativeValue70.xyz;
vec4 nativeValue71=((r8).yyzy)+((r8).xxyx);r0.yz=nativeValue71.yz;
vec4 nativeValue72=((r0).yyzy)+(uintBitsToFloat(uvec4(0x00000000u,0x358637bdu,0x358637bdu,0x00000000u)));r0.yz=nativeValue72.yz;
vec4 nativeValue73=((r0).yyzy)*(uintBitsToFloat(uvec4(0x00000000u,0x3f000000u,0x3f000000u,0x00000000u)));r0.yz=nativeValue73.yz;
vec4 nativeValue74=fract((r0).yyzy);r0.yz=nativeValue74.yz;
vec4 nativeValue75=((r6).xxyx)*((r0).yyzy);r0.yz=nativeValue75.yz;
vec4 nativeValue76=((r0).yyzy)+((r0).yyzy);r0.yz=nativeValue76.yz;
vec4 nativeValue77=sourceSat(((r0).zzzz)+((r0).yyyy));r0.y=nativeValue77.y;
vec4 nativeValue78=fma((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3ea84e62u,0x3e34e619u,0x00000000u)),uintBitsToFloat(uvec4(0x3f800000u,0x3e93cf70u,0x3d9633ceu,0x00000000u)));r6.xyz=nativeValue78.xyz;
vec4 nativeValue79=uintBitsToFloat(uvec4(0x3f800000u,0x3f000000u,0x00000000u,0x00000000u));r5.xy=nativeValue79.xy;
vec4 nativeValue80=(C_cb0[3]).xxxx;r5.w=nativeValue80.w;
uint nativeUavAddress81=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress81<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress81]=(r5).xyzw;
vec4 nativeValue82=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r8.xyzw=nativeValue82.xyzw;
uint nativeUavAddress83=(floatBitsToUint((r8).xxxx)).x;
if(nativeUavAddress83<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress83]=(r1).xyzw;
uint nativeUavAddress84=(floatBitsToUint((r8).yyyy)).x;
if(nativeUavAddress84<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress84]=(r3).xyzw;
vec4 nativeValue85=(r4).yyyy;r6.w=nativeValue85.w;
uint nativeUavAddress86=(floatBitsToUint((r8).zzzz)).x;
if(nativeUavAddress86<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress86]=(r6).xyzw;
vec4 nativeValue87=(r5).zwzz;r1.xyw=nativeValue87.xyw;
vec4 nativeValue88=(r4).zzzz;r1.z=nativeValue88.z;
uint nativeUavAddress89=(floatBitsToUint((r8).wwww)).x;
if(nativeUavAddress89<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress89]=(r1).xyzw;
vec4 nativeValue90=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000005u,0x00000006u,0x00000007u)))));r0.yzw=nativeValue90.yzw;
uint nativeUavAddress91=(floatBitsToUint((r0).yyyy)).x;
if(nativeUavAddress91<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress91]=(r7).xyzw;
vec4 nativeValue92=(r2).yyzw;r4.yzw=nativeValue92.yzw;
uint nativeUavAddress93=(floatBitsToUint((r0).zzzz)).x;
if(nativeUavAddress93<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress93]=(r4).xyzw;
vec4 nativeValue94=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.yzw=nativeValue94.yzw;
uint nativeUavAddress95=(floatBitsToUint((r0).wwww)).x;
if(nativeUavAddress95<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress95]=(r2).xyzw;
}
return;
}

void main(){d2SourceCompute();}
