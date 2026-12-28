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
vec4 nativeValue10=sourceLoad_t0(floatBitsToUint((r0).zzzz)).xyzw;r3.xy=nativeValue10.xy;
vec4 nativeValue11=sourceLoad_t0(floatBitsToUint((r0).wwww)).xzwy;r4.yz=nativeValue11.yz;
vec4 nativeValue12=sourceSat((r4).zzzz);r5.z=nativeValue12.z;
vec4 nativeValue13=sourceSat((r1).wwww);r0.y=nativeValue13.y;
vec4 nativeValue14=fma((r0).yyyy,uintBitsToFloat(uvec4(0x413d1850u,0x42c83130u,0xc3cc44b8u,0x4295e868u)),uintBitsToFloat(uvec4(0x3f9e8399u,0xc2395840u,0x43b433b0u,0xc2d00680u)));r6.xyzw=nativeValue14.xyzw;
vec4 nativeValue15=fma((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x41099678u,0xc2c6e148u,0x424233dcu)),uintBitsToFloat(uvec4(0x00000000u,0xbf056b33u,0x41101d88u,0xc0d40ad9u)));r7.xyzw=nativeValue15.xyzw;
vec4 nativeValue16=((r0).yyyy)*((r0).yyyy);r0.z=nativeValue16.z;
vec4 nativeValue17=fma((r6).xyzw,(r0).zzzz,(r7).xyzw);r6.xyzw=nativeValue17.xyzw;
vec4 nativeValue18=uintBitsToFloat(uvec4(greaterThanEqual((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3e360b70u,0x3e8e38ebu,0x3ead82dcu))))*0xffffffffu);r7.xyzw=nativeValue18.xyzw;
vec4 nativeValue19=uintBitsToFloat((floatBitsToUint((r7).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r7.xyzw=nativeValue19.xyzw;
vec4 nativeValue20=((r7).yzwy)+((r7).xyzx);r7.xyz=nativeValue20.xyz;
vec4 nativeValue21=((r7).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r7.xyz=nativeValue21.xyz;
vec4 nativeValue22=((r7).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r7.xyz=nativeValue22.xyz;
vec4 nativeValue23=fract((r7).xyzx);r7.xyz=nativeValue23.xyz;
vec4 nativeValue24=((r6).xyzx)*((r7).xyzx);r6.xyz=nativeValue24.xyz;
vec4 nativeValue25=uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u));r0.w=nativeValue25.w;
vec4 nativeValue26=((r6).xyxx)*((r0).wwww);r6.xy=nativeValue26.xy;
vec4 nativeValue27=((r6).yyyy)+((r6).xxxx);r6.x=nativeValue27.x;
vec4 nativeValue28=fma((r0).wwww,(r6).zzzz,(r6).xxxx);r0.w=nativeValue28.w;
vec4 nativeValue29=fma((r6).wwww,(r7).wwww,(r0).wwww);r0.w=nativeValue29.w;
vec4 nativeValue30=fma((r0).yyyy,uintBitsToFloat(uvec4(0x414f17d0u,0xc20626c4u,0xc2c07f40u,0x438f0ce0u)),uintBitsToFloat(uvec4(0xc1b73cc0u,0x4241c3f0u,0x431f11e0u,0xc415a2b0u)));r6.xyzw=nativeValue30.xyzw;
vec4 nativeValue31=fma((r0).yyyy,uintBitsToFloat(uvec4(0x41535410u,0xc1ba6310u,0xc2b05320u,0x43cd61f0u)),uintBitsToFloat(uvec4(0xbfbf715cu,0x409764e9u,0x418aefa0u,0xc2b79880u)));r7.xyzw=nativeValue31.xyzw;
vec4 nativeValue32=fma((r0).yyyy,uintBitsToFloat(uvec4(0xc28f8848u,0xc11f15cdu,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x433ab918u,0x41fa769cu,0x00000000u,0x00000000u)));r8.xyz=nativeValue32.xyz;
vec4 nativeValue33=fma((r0).yyyy,uintBitsToFloat(uvec4(0xc3230f60u,0xc2032fbau,0xbbbf3bebu,0x00000000u)),uintBitsToFloat(uvec4(0x423f5720u,0x4136e741u,0x3bbf3bebu,0x00000000u)));r9.xyz=nativeValue33.xyz;
vec4 nativeValue34=fma((r6).xyzw,(r0).zzzz,(r7).xyzw);r6.xyzw=nativeValue34.xyzw;
vec4 nativeValue35=fma((r8).xyzx,(r0).zzzz,(r9).xyzx);r7.xyz=nativeValue35.xyz;
vec4 nativeValue36=uintBitsToFloat(uvec4(greaterThanEqual((r0).yyyy,uintBitsToFloat(uvec4(0x3ee7d285u,0x3f000000u,0x3f20b60fu,0x3f31c715u))))*0xffffffffu);r8.xyzw=nativeValue36.xyzw;
vec4 nativeValue37=uintBitsToFloat((floatBitsToUint((r8).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r9.xyzw=nativeValue37.xyzw;
vec4 nativeValue38=uintBitsToFloat(uvec4(greaterThanEqual((r0).yyyy,uintBitsToFloat(uvec4(0x3f400000u,0x3f582d7bu,0x3f7f49f1u,0x3f800000u))))*0xffffffffu);r10.xyzw=nativeValue38.xyzw;
vec4 nativeValue39=uintBitsToFloat((floatBitsToUint((r10).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r11.xyzw=nativeValue39.xyzw;
vec4 nativeValue40=((r9).yyzw)+((r9).xxyz);r8.yzw=nativeValue40.yzw;
vec4 nativeValue41=((r8).yyzw)+(uintBitsToFloat(uvec4(0x00000000u,0x358637bdu,0x358637bdu,0x358637bdu)));r8.yzw=nativeValue41.yzw;
vec4 nativeValue42=((r8).yyzw)*(uintBitsToFloat(uvec4(0x00000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r8.yzw=nativeValue42.yzw;
vec4 nativeValue43=fract((r8).yyzw);r8.yzw=nativeValue43.yzw;
vec4 nativeValue44=((r6).xyzx)*((r8).yzwy);r6.xyz=nativeValue44.xyz;
vec4 nativeValue45=((r11).yyzw)+((r11).xxyz);r8.yzw=nativeValue45.yzw;
vec4 nativeValue46=((r8).yyzw)+(uintBitsToFloat(uvec4(0x00000000u,0x358637bdu,0x358637bdu,0x358637bdu)));r8.yzw=nativeValue46.yzw;
vec4 nativeValue47=((r8).yyzw)*(uintBitsToFloat(uvec4(0x00000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r8.yzw=nativeValue47.yzw;
vec4 nativeValue48=fract((r8).yyzw);r8.yzw=nativeValue48.yzw;
vec4 nativeValue49=((r7).xyzx)*((r8).yzwy);r7.xyz=nativeValue49.xyz;
vec4 nativeValue50=uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u));r0.y=nativeValue50.y;
vec4 nativeValue51=((r6).xyxx)*((r0).yyyy);r6.xy=nativeValue51.xy;
vec4 nativeValue52=((r7).xyxx)+((r7).xyxx);r7.xy=nativeValue52.xy;
vec4 nativeValue53=((r6).yyyy)+((r6).xxxx);r0.z=nativeValue53.z;
vec4 nativeValue54=fma((r0).yyyy,(r6).zzzz,(r0).zzzz);r0.y=nativeValue54.y;
vec4 nativeValue55=fma((r6).wwww,(r9).wwww,(r0).yyyy);r0.y=nativeValue55.y;
vec4 nativeValue56=((r7).yyyy)+((r7).xxxx);r0.z=nativeValue56.z;
vec4 nativeValue57=fma((r7).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r0).zzzz);r0.z=nativeValue57.z;
vec4 nativeValue58=mix((r0).wwww,(r0).yyyy,notEqual(floatBitsToUint((r8).xxxx),uvec4(0u)));r0.y=nativeValue58.y;
vec4 nativeValue59=sourceSat(mix((r0).yyyy,(r0).zzzz,notEqual(floatBitsToUint((r10).xxxx),uvec4(0u))));r0.y=nativeValue59.y;
vec4 nativeValue60=sourceSat(((C_cb0[4]).xxxx)+((C_cb0[4]).xxxx));r0.z=nativeValue60.z;
vec4 nativeValue61=fma((r0).zzzz,uintBitsToFloat(uvec4(0x3fbf1972u,0xc090d9cfu,0xc006b65fu,0x3fc8840eu)),uintBitsToFloat(uvec4(0x3fa9e005u,0x40e743bfu,0x3fe36dfcu,0xc0beed48u)));r6.xyzw=nativeValue61.xyzw;
vec4 nativeValue62=fma((r0).zzzz,uintBitsToFloat(uvec4(0x00000000u,0xbfee8b7eu,0x3fedb5bfu,0x40e7c101u)),uintBitsToFloat(uvec4(0x00000000u,0x3e43e89bu,0xbf1c3b0cu,0xbfebd04au)));r7.xyzw=nativeValue62.xyzw;
vec4 nativeValue63=fma((r0).zzzz,uintBitsToFloat(uvec4(0x3c753826u,0x3c753826u,0x3c753826u,0x3c753826u)),uintBitsToFloat(uvec4(0x3f7c2b1fu,0x3f7c2b1fu,0x3f7c2b1fu,0x3f7c2b1fu)));r0.w=nativeValue63.w;
vec4 nativeValue64=((r0).zzzz)*((r0).zzzz);r8.x=nativeValue64.x;
vec4 nativeValue65=fma((r6).xyzw,(r8).xxxx,(r7).xyzw);r6.xyzw=nativeValue65.xyzw;
vec4 nativeValue66=uintBitsToFloat(uvec4(greaterThanEqual((r0).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x3e911106u,0x3f071c76u,0x3f416c1eu))))*0xffffffffu);r7.xyzw=nativeValue66.xyzw;
vec4 nativeValue67=uintBitsToFloat((floatBitsToUint((r7).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r7.xyzw=nativeValue67.xyzw;
vec4 nativeValue68=uintBitsToFloat(uvec4(greaterThanEqual((r0).zzzz,uintBitsToFloat(uvec4(0x3f7d27d4u,0x3f800000u,0x00000000u,0x00000000u))))*0xffffffffu);r8.xy=nativeValue68.xy;
vec4 nativeValue69=uintBitsToFloat((floatBitsToUint((r8).xxyx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x3f800000u,0x3f800000u,0x00000000u)))));r8.yz=nativeValue69.yz;
vec4 nativeValue70=((r7).yzwy)+((r7).xyzx);r7.xyz=nativeValue70.xyz;
vec4 nativeValue71=((r7).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r7.xyz=nativeValue71.xyz;
vec4 nativeValue72=((r7).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r7.xyz=nativeValue72.xyz;
vec4 nativeValue73=fract((r7).xyzx);r7.xyz=nativeValue73.xyz;
vec4 nativeValue74=((r6).xyzx)*((r7).xyzx);r6.xyz=nativeValue74.xyz;
vec4 nativeValue75=((r8).zzzz)+((r8).yzyy);r7.xy=nativeValue75.xy;
vec4 nativeValue76=((r7).xyxx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x00000000u,0x00000000u)));r7.xy=nativeValue76.xy;
vec4 nativeValue77=((r7).xyxx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x00000000u,0x00000000u)));r7.xy=nativeValue77.xy;
vec4 nativeValue78=fract((r7).xyxx);r7.xy=nativeValue78.xy;
vec4 nativeValue79=((r0).wwww)*((r7).xxxx);r0.z=nativeValue79.z;
vec4 nativeValue80=uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u));r0.w=nativeValue80.w;
vec4 nativeValue81=((r6).xyxx)*((r0).wwww);r6.xy=nativeValue81.xy;
vec4 nativeValue82=((r0).zzzz)*(uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)));r0.z=nativeValue82.z;
vec4 nativeValue83=((r6).yyyy)+((r6).xxxx);r6.x=nativeValue83.x;
vec4 nativeValue84=fma((r0).wwww,(r6).zzzz,(r6).xxxx);r0.w=nativeValue84.w;
vec4 nativeValue85=fma((r6).wwww,(r7).wwww,(r0).wwww);r0.w=nativeValue85.w;
vec4 nativeValue86=fma((r7).yyyy,uintBitsToFloat(uvec4(0x40800000u,0x40800000u,0x40800000u,0x40800000u)),(r0).zzzz);r0.z=nativeValue86.z;
vec4 nativeValue87=fma((r8).zzzz,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r0).zzzz);r0.z=nativeValue87.z;
vec4 nativeValue88=sourceSat(mix((r0).wwww,(r0).zzzz,notEqual(floatBitsToUint((r8).xxxx),uvec4(0u))));r0.z=nativeValue88.z;
vec4 nativeValue89=((r0).zzzz)*((r0).yyyy);r6.w=nativeValue89.w;
vec4 nativeValue90=fma((r5).zzzz,uintBitsToFloat(uvec4(0x40a00000u,0x40a00000u,0x40a00000u,0x40a00000u)),uintBitsToFloat(uvec4(0x41200000u,0x41200000u,0x41200000u,0x41200000u)));r4.x=nativeValue90.x;
vec4 nativeValue91=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000009u,0x00000009u,0x00000009u,0x00000009u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).xxxx));r0.x=nativeValue91.x;
vec4 nativeValue92=uintBitsToFloat(uvec4(0x40000000u,0x3f000000u,0x00000000u,0x00000000u));r5.xy=nativeValue92.xy;
vec4 nativeValue93=(C_cb0[9]).zzzz;r5.w=nativeValue93.w;
uint nativeUavAddress94=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress94<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress94]=(r5).xyzw;
vec4 nativeValue95=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r7.xyzw=nativeValue95.xyzw;
vec4 nativeValue96=uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u));r8.x=nativeValue96.x;
vec4 nativeValue97=(r5).zzzz;r8.z=nativeValue97.z;
vec4 nativeValue98=(C_cb0[9]).wwww;r8.w=nativeValue98.w;
uint nativeUavAddress99=(floatBitsToUint((r7).xxxx)).x;
if(nativeUavAddress99<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress99]=(r8).xxzw;
vec4 nativeValue100=(C_cb0[11]).xxxx;r5.w=nativeValue100.w;
uint nativeUavAddress101=(floatBitsToUint((r7).yyyy)).x;
if(nativeUavAddress101<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress101]=(r5).xyzw;
vec4 nativeValue102=(C_cb0[11]).yyyy;r8.w=nativeValue102.w;
uint nativeUavAddress103=(floatBitsToUint((r7).zzzz)).x;
if(nativeUavAddress103<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress103]=(r8).xxzw;
uint nativeUavAddress104=(floatBitsToUint((r7).wwww)).x;
if(nativeUavAddress104<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress104]=(r1).xyzw;
vec4 nativeValue105=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000005u,0x00000006u,0x00000007u,0x00000008u)))));r1.xyzw=nativeValue105.xyzw;
uint nativeUavAddress106=(floatBitsToUint((r1).xxxx)).x;
if(nativeUavAddress106<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress106]=(r2).xyzw;
vec4 nativeValue107=(r8).zzzz;r3.zw=nativeValue107.zw;
uint nativeUavAddress108=(floatBitsToUint((r1).yyyy)).x;
if(nativeUavAddress108<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress108]=(r3).xyzw;
vec4 nativeValue109=fma((r5).zzzz,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3e4cccccu,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f000000u,0x00000000u)));r6.xyz=nativeValue109.xyz;
uint nativeUavAddress110=(floatBitsToUint((r1).zzzz)).x;
if(nativeUavAddress110<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress110]=(r6).xyzw;
vec4 nativeValue111=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r4.w=nativeValue111.w;
uint nativeUavAddress112=(floatBitsToUint((r1).wwww)).x;
if(nativeUavAddress112<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress112]=(r4).xyzw;
}
return;
}

void main(){d2SourceCompute();}
