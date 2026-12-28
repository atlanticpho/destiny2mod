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
vec4 nativeValue12=sourceSat((r4).zwyz);r5.xyz=nativeValue12.xyz;
vec4 nativeValue13=fma((r5).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x3e65592eu,0xbfa34f72u,0xc051a7b9u)),uintBitsToFloat(uvec4(0x00000000u,0x3f0086adu,0x40634f72u,0x3f800000u)));r0.yzw=nativeValue13.yzw;
vec4 nativeValue14=((r5).xxxx)*((r5).xxxx);r3.w=nativeValue14.w;
vec4 nativeValue15=((r0).yyyy)*((r3).wwww);r0.y=nativeValue15.y;
vec4 nativeValue16=fma((r5).xxxx,uintBitsToFloat(uvec4(0x3e8c4630u,0x3e8c4630u,0x3e8c4630u,0x3e8c4630u)),(r0).yyyy);r0.y=nativeValue16.y;
vec4 nativeValue17=sourceMin((r0).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue17.y;
vec4 nativeValue18=fma((r0).yyyy,uintBitsToFloat(uvec4(0x3f19999au,0x3f19999au,0x3f19999au,0x3f19999au)),uintBitsToFloat(uvec4(0x3ecccccdu,0x3ecccccdu,0x3ecccccdu,0x3ecccccdu)));r0.y=nativeValue18.y;
vec4 nativeValue19=sourceSat(fma((C_cb0[2]).yyyy,uintBitsToFloat(uvec4(0x3e000000u,0x3e4ccccdu,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0xbe800000u,0xbf19999au,0x00000000u,0x00000000u))));r6.xy=nativeValue19.xy;
vec4 nativeValue20=fma((r6).xyxx,uintBitsToFloat(uvec4(0x3f000000u,0x3f266666u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x3f000000u,0x3eb33333u,0x00000000u,0x00000000u)));r6.xy=nativeValue20.xy;
vec4 nativeValue21=((r0).yyyy)*((r6).xxxx);r7.x=nativeValue21.x;
vec4 nativeValue22=sourceSat((r1).wwww);r0.y=nativeValue22.y;
vec4 nativeValue23=fma((r0).yyyy,uintBitsToFloat(uvec4(0x3f0d3dc9u,0x00000000u,0xc393d1ceu,0x3e473e25u)),uintBitsToFloat(uvec4(0xc0069ee4u,0x00000000u,0x42a899c5u,0x3f92cd6cu)));r6.xzw=nativeValue23.xzw;
vec4 nativeValue24=((r0).yyyy)*((r0).yyyy);r8.x=nativeValue24.x;
vec4 nativeValue25=((r6).xxxx)*((r8).xxxx);r6.x=nativeValue25.x;
vec4 nativeValue26=sourceSat(fma((r0).yyyy,uintBitsToFloat(uvec4(0x40234f72u,0x40234f72u,0x40234f72u,0x40234f72u)),(r6).xxxx));r6.x=nativeValue26.x;
vec4 nativeValue27=fma((r6).xxxx,uintBitsToFloat(uvec4(0x3eb33333u,0x3eb33333u,0x3eb33333u,0x3eb33333u)),uintBitsToFloat(uvec4(0x3e19999au,0x3e19999au,0x3e19999au,0x3e19999au)));r7.y=nativeValue27.y;
vec4 nativeValue28=sourceSat(fma((r0).zzzz,(r3).wwww,(r0).wwww));r0.z=nativeValue28.z;
vec4 nativeValue29=fma((r0).zzzz,uintBitsToFloat(uvec4(0x3ca3d70au,0x3ca3d70au,0x3ca3d70au,0x3ca3d70au)),uintBitsToFloat(uvec4(0x3c23d70au,0x3c23d70au,0x3c23d70au,0x3c23d70au)));r0.z=nativeValue29.z;
vec4 nativeValue30=fma((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0xc038290fu,0xc40e37f9u,0x4052e5e2u)),uintBitsToFloat(uvec4(0x00000000u,0x3fc49cedu,0x4303ebfau,0xc0b66d44u)));r9.xyzw=nativeValue30.xyzw;
vec4 nativeValue31=fma((r6).zzwz,(r8).xxxx,(r9).xxyx);r6.xz=nativeValue31.xz;
vec4 nativeValue32=uintBitsToFloat(uvec4(greaterThanEqual((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3e503687u,0x3f800000u))))*0xffffffffu);r8.yzw=nativeValue32.yzw;
vec4 nativeValue33=uintBitsToFloat((floatBitsToUint((r8).yyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r8.yzw=nativeValue33.yzw;
vec4 nativeValue34=((r8).zzwz)+((r8).yyzy);r8.yz=nativeValue34.yz;
vec4 nativeValue35=((r8).yyzy)+(uintBitsToFloat(uvec4(0x00000000u,0x358637bdu,0x358637bdu,0x00000000u)));r8.yz=nativeValue35.yz;
vec4 nativeValue36=((r8).yyzy)*(uintBitsToFloat(uvec4(0x00000000u,0x3f000000u,0x3f000000u,0x00000000u)));r8.yz=nativeValue36.yz;
vec4 nativeValue37=fract((r8).yyzy);r8.yz=nativeValue37.yz;
vec4 nativeValue38=((r6).xxzx)*((r8).yyzy);r6.xz=nativeValue38.xz;
vec4 nativeValue39=((r6).xxzx)+((r6).xxzx);r6.xz=nativeValue39.xz;
vec4 nativeValue40=sourceSat(((r6).zzzz)+((r6).xxxx));r0.w=nativeValue40.w;
vec4 nativeValue41=((r0).wwww)*((r0).zzzz);r0.z=nativeValue41.z;
vec4 nativeValue42=((r6).yyyy)*((r0).zzzz);r7.z=nativeValue42.z;
vec4 nativeValue43=fma((r5).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3ec91383u,0x40f5c294u)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0xc0d5c294u)));r0.zw=nativeValue43.zw;
vec4 nativeValue44=uintBitsToFloat(uvec4(greaterThanEqual((r5).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3f6aaab0u,0x3f800000u,0x00000000u))))*0xffffffffu);r6.xyz=nativeValue44.xyz;
vec4 nativeValue45=uintBitsToFloat((floatBitsToUint((r6).xyxz))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x3f800000u)))));r6.xyw=nativeValue45.xyw;
vec4 nativeValue46=((r6).ywwy)+((r6).xywx);r6.xyz=nativeValue46.xyz;
vec4 nativeValue47=((r6).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r6.xyz=nativeValue47.xyz;
vec4 nativeValue48=((r6).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r6.xyz=nativeValue48.xyz;
vec4 nativeValue49=fract((r6).xyzx);r6.xyz=nativeValue49.xyz;
vec4 nativeValue50=((r0).zzzw)*((r6).xxxy);r0.zw=nativeValue50.zw;
vec4 nativeValue51=((r0).zzzw)*(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x40000000u,0x40000000u)));r0.zw=nativeValue51.zw;
vec4 nativeValue52=((r0).wwww)+((r0).zzzz);r0.z=nativeValue52.z;
vec4 nativeValue53=fma((r6).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r0).zzzz);r0.z=nativeValue53.z;
vec4 nativeValue54=sourceSat(fma((r6).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r0).zzzz));r0.z=nativeValue54.z;
vec4 nativeValue55=fma((r0).zzzz,uintBitsToFloat(uvec4(0x42dc0000u,0x42dc0000u,0x42dc0000u,0x42dc0000u)),uintBitsToFloat(uvec4(0x41200000u,0x41200000u,0x41200000u,0x41200000u)));r0.z=nativeValue55.z;
vec4 nativeValue56=fma((r0).yyyy,uintBitsToFloat(uvec4(0xbea9ac9bu,0x3fc206b8u,0xbf63f855u,0x40eb4c64u)),uintBitsToFloat(uvec4(0x00000000u,0x3f63c515u,0xbf1e3359u,0xc1777a64u)));r6.xyzw=nativeValue56.xyzw;
vec4 nativeValue57=fma((r9).zwzz,(r8).xxxx,(r6).xyxx);r6.xy=nativeValue57.xy;
vec4 nativeValue58=uintBitsToFloat(uvec4(greaterThanEqual((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3e1d0353u,0x3f800000u))))*0xffffffffu);r8.yzw=nativeValue58.yzw;
vec4 nativeValue59=uintBitsToFloat((floatBitsToUint((r8).yyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r8.yzw=nativeValue59.yzw;
vec4 nativeValue60=((r8).zzwz)+((r8).yyzy);r8.yz=nativeValue60.yz;
vec4 nativeValue61=((r8).yyzy)+(uintBitsToFloat(uvec4(0x00000000u,0x358637bdu,0x358637bdu,0x00000000u)));r8.yz=nativeValue61.yz;
vec4 nativeValue62=((r8).yyzy)*(uintBitsToFloat(uvec4(0x00000000u,0x3f000000u,0x3f000000u,0x00000000u)));r8.yz=nativeValue62.yz;
vec4 nativeValue63=fract((r8).yyzy);r8.yz=nativeValue63.yz;
vec4 nativeValue64=((r6).xyxx)*((r8).yzyy);r6.xy=nativeValue64.xy;
vec4 nativeValue65=((r6).xyxx)+((r6).xyxx);r6.xy=nativeValue65.xy;
vec4 nativeValue66=sourceSat(((r6).yyyy)+((r6).xxxx));r0.w=nativeValue66.w;
vec4 nativeValue67=((r0).wwww)*((r0).zzzz);r7.w=nativeValue67.w;
vec4 nativeValue68=fma((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x410e0232u)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f800000u,0xbf42dff8u)));r0.zw=nativeValue68.zw;
vec4 nativeValue69=fma((r6).zzzw,(r8).xxxx,(r0).zzzw);r0.zw=nativeValue69.zw;
vec4 nativeValue70=uintBitsToFloat(uvec4(greaterThanEqual((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3f0f544cu,0x3f800000u,0x00000000u))))*0xffffffffu);r6.xyz=nativeValue70.xyz;
vec4 nativeValue71=uintBitsToFloat((floatBitsToUint((r6).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r6.xyz=nativeValue71.xyz;
vec4 nativeValue72=((r6).yzyy)+((r6).xyxx);r6.xy=nativeValue72.xy;
vec4 nativeValue73=((r6).xyxx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x00000000u,0x00000000u)));r6.xy=nativeValue73.xy;
vec4 nativeValue74=((r6).xyxx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x00000000u,0x00000000u)));r6.xy=nativeValue74.xy;
vec4 nativeValue75=fract((r6).xyxx);r6.xy=nativeValue75.xy;
vec4 nativeValue76=((r0).zzwz)*((r6).xxyx);r0.yz=nativeValue76.yz;
vec4 nativeValue77=((r0).yyzy)+((r0).yyzy);r0.yz=nativeValue77.yz;
vec4 nativeValue78=sourceSat(((r0).zzzz)+((r0).yyyy));r0.y=nativeValue78.y;
vec4 nativeValue79=fma((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3ea84e62u,0x3e34e619u,0x00000000u)),uintBitsToFloat(uvec4(0x3f800000u,0x3e93cf70u,0x3d9633ceu,0x00000000u)));r6.xyz=nativeValue79.xyz;
vec4 nativeValue80=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000007u,0x00000007u,0x00000007u,0x00000007u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).xxxx));r0.x=nativeValue80.x;
vec4 nativeValue81=uintBitsToFloat(uvec4(0x3f800000u,0x3f000000u,0x00000000u,0x00000000u));r5.xy=nativeValue81.xy;
vec4 nativeValue82=(C_cb0[3]).xxxx;r5.w=nativeValue82.w;
uint nativeUavAddress83=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress83<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress83]=(r5).xyzw;
vec4 nativeValue84=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r8.xyzw=nativeValue84.xyzw;
uint nativeUavAddress85=(floatBitsToUint((r8).xxxx)).x;
if(nativeUavAddress85<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress85]=(r1).xyzw;
uint nativeUavAddress86=(floatBitsToUint((r8).yyyy)).x;
if(nativeUavAddress86<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress86]=(r2).xyzw;
vec4 nativeValue87=(r3).xxxx;r6.w=nativeValue87.w;
uint nativeUavAddress88=(floatBitsToUint((r8).zzzz)).x;
if(nativeUavAddress88<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress88]=(r6).xyzw;
vec4 nativeValue89=(r5).zwzz;r1.xyw=nativeValue89.xyw;
vec4 nativeValue90=(r3).yyyy;r1.z=nativeValue90.z;
uint nativeUavAddress91=(floatBitsToUint((r8).wwww)).x;
if(nativeUavAddress91<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress91]=(r1).xyzw;
vec4 nativeValue92=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000005u,0x00000006u,0x00000000u)))));r0.yz=nativeValue92.yz;
uint nativeUavAddress93=(floatBitsToUint((r0).yyyy)).x;
if(nativeUavAddress93<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress93]=(r7).xyzw;
vec4 nativeValue94=(r3).zzzz;r4.x=nativeValue94.x;
uint nativeUavAddress95=(floatBitsToUint((r0).zzzz)).x;
if(nativeUavAddress95<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress95]=(r4).xyzw;
}
return;
}

void main(){d2SourceCompute();}
