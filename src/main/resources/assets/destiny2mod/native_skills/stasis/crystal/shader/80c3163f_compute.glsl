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
vec4 nativeValue5=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000005u,0x00000005u,0x00000005u,0x00000005u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).yyyy));r0.y=nativeValue5.y;
vec4 nativeValue6=sourceLoad_t0(floatBitsToUint((r0).yyyy)).xyzw;r1.xyzw=nativeValue6.xyzw;
vec4 nativeValue7=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r2.xyzw=nativeValue7.xyzw;
vec4 nativeValue8=sourceLoad_t0(floatBitsToUint((r2).xxxx)).xyzw;r3.xyzw=nativeValue8.xyzw;
vec4 nativeValue9=sourceLoad_t0(floatBitsToUint((r2).yyyy)).xyzw;r4.xyzw=nativeValue9.xyzw;
vec4 nativeValue10=sourceLoad_t0(floatBitsToUint((r2).zzzz)).xyzw;r5.xyzw=nativeValue10.xyzw;
vec4 nativeValue11=sourceLoad_t0(floatBitsToUint((r2).wwww)).zwxy;r2.zw=nativeValue11.zw;
vec4 nativeValue12=sourceSat((r4).xxxx);r0.y=nativeValue12.y;
vec4 nativeValue13=fma((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0xc1129b80u,0xc28c2e60u,0xc4849d04u)),uintBitsToFloat(uvec4(0x00000000u,0x414c10c0u,0x432c96c0u,0x453b7bf0u)));r6.xyzw=nativeValue13.xyzw;
vec4 nativeValue14=fma((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0xc06aca00u,0xc30f7600u,0xc5310628u)),uintBitsToFloat(uvec4(0x3f800000u,0x3ee2c1f4u,0x4224d1b0u,0x445f6b28u)));r7.xyzw=nativeValue14.xyzw;
vec4 nativeValue15=fma((r0).yyyy,uintBitsToFloat(uvec4(0xc1816c4fu,0xc1ec3829u,0xc28d781fu,0x00000000u)),uintBitsToFloat(uvec4(0x41822d77u,0x41ecad60u,0x428d781fu,0x00000000u)));r8.xyz=nativeValue15.xyz;
vec4 nativeValue16=((r0).yyyy)*((r0).yyyy);r0.z=nativeValue16.z;
vec4 nativeValue17=fma((r6).xyzw,(r0).zzzz,(r7).xyzw);r6.xyzw=nativeValue17.xyzw;
vec4 nativeValue18=uintBitsToFloat(uvec4(greaterThanEqual((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3f400000u,0x3f5e38ebu,0x3f71c715u))))*0xffffffffu);r7.xyzw=nativeValue18.xyzw;
vec4 nativeValue19=uintBitsToFloat((floatBitsToUint((r7).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r7.xyzw=nativeValue19.xyzw;
vec4 nativeValue20=uintBitsToFloat(uvec4(greaterThanEqual((r0).yyyy,uintBitsToFloat(uvec4(0x3f7ccccdu,0x3f7f49f1u,0x3f7fa4f8u,0x3f800000u))))*0xffffffffu);r9.xyzw=nativeValue20.xyzw;
vec4 nativeValue21=uintBitsToFloat((floatBitsToUint((r9).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r10.xyzw=nativeValue21.xyzw;
vec4 nativeValue22=((r7).yzwy)+((r7).xyzx);r7.xyz=nativeValue22.xyz;
vec4 nativeValue23=((r7).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r7.xyz=nativeValue23.xyz;
vec4 nativeValue24=((r7).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r7.xyz=nativeValue24.xyz;
vec4 nativeValue25=fract((r7).xyzx);r7.xyz=nativeValue25.xyz;
vec4 nativeValue26=((r6).xyzx)*((r7).xyzx);r6.xyz=nativeValue26.xyz;
vec4 nativeValue27=((r10).yzwy)+((r10).xyzx);r7.xyz=nativeValue27.xyz;
vec4 nativeValue28=((r7).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r7.xyz=nativeValue28.xyz;
vec4 nativeValue29=((r7).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r7.xyz=nativeValue29.xyz;
vec4 nativeValue30=fract((r7).xyzx);r7.xyz=nativeValue30.xyz;
vec4 nativeValue31=((r8).xyzx)*((r7).xyzx);r7.xyz=nativeValue31.xyz;
vec4 nativeValue32=uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u));r0.w=nativeValue32.w;
vec4 nativeValue33=((r6).xyxx)*((r0).wwww);r6.xy=nativeValue33.xy;
vec4 nativeValue34=((r7).xyxx)+((r7).xyxx);r7.xy=nativeValue34.xy;
vec4 nativeValue35=((r6).yyyy)+((r6).xxxx);r6.x=nativeValue35.x;
vec4 nativeValue36=fma((r0).wwww,(r6).zzzz,(r6).xxxx);r0.w=nativeValue36.w;
vec4 nativeValue37=fma((r6).wwww,(r7).wwww,(r0).wwww);r0.w=nativeValue37.w;
vec4 nativeValue38=((r7).yyyy)+((r7).xxxx);r6.x=nativeValue38.x;
vec4 nativeValue39=fma((r7).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r6).xxxx);r6.x=nativeValue39.x;
vec4 nativeValue40=sourceSat(mix((r0).wwww,(r6).xxxx,notEqual(floatBitsToUint((r9).xxxx),uvec4(0u))));r6.w=nativeValue40.w;
vec4 nativeValue41=sourceSat((r2).wwwz);r7.zw=nativeValue41.zw;
vec4 nativeValue42=fma((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0xbf81b6aau,0xc0f29ba6u,0xbf862caau)),uintBitsToFloat(uvec4(0x00000000u,0x3fe2a00au,0x3f800000u,0x3e5c0160u)));r8.xyzw=nativeValue42.xyzw;
vec4 nativeValue43=fma((r8).xxxy,(r0).zzzz,(r8).zzzw);r0.zw=nativeValue43.zw;
vec4 nativeValue44=uintBitsToFloat(uvec4(greaterThanEqual((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3def1130u,0x3f3748b2u,0x00000000u))))*0xffffffffu);r8.xyz=nativeValue44.xyz;
vec4 nativeValue45=uintBitsToFloat((floatBitsToUint((r8).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r8.xyz=nativeValue45.xyz;
vec4 nativeValue46=((r8).yzyy)+((r8).xyxx);r8.xy=nativeValue46.xy;
vec4 nativeValue47=((r8).xyxx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x00000000u,0x00000000u)));r8.xy=nativeValue47.xy;
vec4 nativeValue48=((r8).xyxx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x00000000u,0x00000000u)));r8.xy=nativeValue48.xy;
vec4 nativeValue49=fract((r8).xyxx);r8.xy=nativeValue49.xy;
vec4 nativeValue50=((r0).zzwz)*((r8).xxyx);r0.yz=nativeValue50.yz;
vec4 nativeValue51=((r0).yyzy)+((r0).yyzy);r0.yz=nativeValue51.yz;
vec4 nativeValue52=sourceSat(((r0).zzzz)+((r0).yyyy));r0.y=nativeValue52.y;
vec4 nativeValue53=fma((r0).yyyy,uintBitsToFloat(uvec4(0x41980000u,0x41980000u,0x41980000u,0x00000000u)),uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)));r8.xyz=nativeValue53.xyz;
vec4 nativeValue54=sourceSat(((r1).wwww)+((r1).wwww));r0.y=nativeValue54.y;
vec4 nativeValue55=fma((r0).yyyy,uintBitsToFloat(uvec4(0x400469f0u,0x3e1f4a12u,0x409aaaaau,0x3d79c1f8u)),uintBitsToFloat(uvec4(0x00000000u,0x3e8e0d24u,0xbfba06d1u,0x3f3df080u)));r9.xyzw=nativeValue55.xyzw;
vec4 nativeValue56=fma((r0).yyyy,uintBitsToFloat(uvec4(0x3fc9d89du,0x3fc9d89du,0x3fc9d89du,0x3fc9d89du)),uintBitsToFloat(uvec4(0xbf13b13au,0xbf13b13au,0xbf13b13au,0xbf13b13au)));r0.z=nativeValue56.z;
vec4 nativeValue57=uintBitsToFloat(uvec4(greaterThanEqual((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3e147ae1u,0x3ebd70a4u,0x3eeb851fu))))*0xffffffffu);r10.xyzw=nativeValue57.xyzw;
vec4 nativeValue58=uintBitsToFloat((floatBitsToUint((r10).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r10.xyzw=nativeValue58.xyzw;
vec4 nativeValue59=uintBitsToFloat(uvec4(greaterThanEqual((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3f5eb852u,0x00000000u,0x3f800000u))))*0xffffffffu);r0.yw=nativeValue59.yw;
vec4 nativeValue60=uintBitsToFloat((floatBitsToUint((r0).ywyy))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x00000000u)))));r11.xy=nativeValue60.xy;
vec4 nativeValue61=((r10).yzwy)+((r10).xyzx);r10.xyz=nativeValue61.xyz;
vec4 nativeValue62=((r10).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r10.xyz=nativeValue62.xyz;
vec4 nativeValue63=((r10).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r10.xyz=nativeValue63.xyz;
vec4 nativeValue64=fract((r10).xyzx);r10.xyz=nativeValue64.xyz;
vec4 nativeValue65=((r9).xyzx)*((r10).xyzx);r9.xyz=nativeValue65.xyz;
vec4 nativeValue66=((r11).yyyy)+((r11).xyxx);r10.xy=nativeValue66.xy;
vec4 nativeValue67=((r10).xyxx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x00000000u,0x00000000u)));r10.xy=nativeValue67.xy;
vec4 nativeValue68=((r10).xyxx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x00000000u,0x00000000u)));r10.xy=nativeValue68.xy;
vec4 nativeValue69=fract((r10).xyxx);r10.xy=nativeValue69.xy;
vec4 nativeValue70=((r0).zzzz)*((r10).xxxx);r0.z=nativeValue70.z;
vec4 nativeValue71=uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u));r0.w=nativeValue71.w;
vec4 nativeValue72=((r9).xyxx)*((r0).wwww);r9.xy=nativeValue72.xy;
vec4 nativeValue73=((r0).zzzz)*(uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)));r0.z=nativeValue73.z;
vec4 nativeValue74=((r9).yyyy)+((r9).xxxx);r9.x=nativeValue74.x;
vec4 nativeValue75=fma((r0).wwww,(r9).zzzz,(r9).xxxx);r0.w=nativeValue75.w;
vec4 nativeValue76=fma((r9).wwww,(r10).wwww,(r0).wwww);r0.w=nativeValue76.w;
vec4 nativeValue77=fma((r10).yyyy,uintBitsToFloat(uvec4(0x40800000u,0x40800000u,0x40800000u,0x40800000u)),(r0).zzzz);r0.z=nativeValue77.z;
vec4 nativeValue78=fma((r11).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r0).zzzz);r0.z=nativeValue78.z;
vec4 nativeValue79=sourceSat(mix((r0).wwww,(r0).zzzz,notEqual(floatBitsToUint((r0).yyyy),uvec4(0u))));r0.y=nativeValue79.y;
vec4 nativeValue80=fma((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3f4ccccdu,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0x3e4ccccdu,0x3f800000u,0x3f800000u)));r0.yzw=nativeValue80.yzw;
vec4 nativeValue81=sourceSat((r5).zzww);r9.xyzw=nativeValue81.xyzw;
vec4 nativeValue82=fma((r9).xyzw,uintBitsToFloat(uvec4(0xbf000000u,0x3f000000u,0x3f137f28u,0x40139781u)),uintBitsToFloat(uvec4(0x3f800000u,0x3f000000u,0x00000000u,0xbfa72f01u)));r10.xyzw=nativeValue82.xyzw;
vec4 nativeValue83=((r0).yyzw)*((r10).xxyy);r0.yzw=nativeValue83.yzw;
vec4 nativeValue84=sourceSat((C_cb0[2]).zzzz);r9.x=nativeValue84.x;
vec4 nativeValue85=fma((r9).xxxx,uintBitsToFloat(uvec4(0x417b0000u,0x3fbe05d5u,0x3f2f7e4eu,0xc234b840u)),uintBitsToFloat(uvec4(0xc0fbb789u,0xc01771a8u,0xbfb151ceu,0x42e4ed50u)));r11.xyzw=nativeValue85.xyzw;
vec4 nativeValue86=fma((r9).xxxx,uintBitsToFloat(uvec4(0x3fd89d84u,0x3f78f590u,0x3f1550dbu,0xc2c1e8bcu)),uintBitsToFloat(uvec4(0x3f800000u,0x3f841998u,0x3f8a657cu,0x41e3a320u)));r12.xyzw=nativeValue86.xyzw;
vec4 nativeValue87=fma((r9).xxxx,uintBitsToFloat(uvec4(0xc037825eu,0xc29a9a3bu,0xc1775b9bu,0xc0dc4fe8u)),uintBitsToFloat(uvec4(0x40694435u,0x4297e1feu,0x4175a5fau,0x40dc4fe8u)));r13.xyzw=nativeValue87.xyzw;
vec4 nativeValue88=((r9).xxxx)*((r9).xxxx);r9.y=nativeValue88.y;
vec4 nativeValue89=fma((r11).xyzw,(r9).yyyy,(r12).xyzw);r11.xyzw=nativeValue89.xyzw;
vec4 nativeValue90=uintBitsToFloat(uvec4(greaterThanEqual((r9).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x3e142396u,0x3efae148u,0x3f570a3du))))*0xffffffffu);r12.xyzw=nativeValue90.xyzw;
vec4 nativeValue91=uintBitsToFloat((floatBitsToUint((r12).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r12.xyzw=nativeValue91.xyzw;
vec4 nativeValue92=uintBitsToFloat(uvec4(greaterThanEqual((r9).xxxx,uintBitsToFloat(uvec4(0x3f74b3a2u,0x3f7aa25eu,0x3f7ad01cu,0x3f7ccf6cu))))*0xffffffffu);r14.xyzw=nativeValue92.xyzw;
vec4 nativeValue93=uintBitsToFloat((floatBitsToUint((r14).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r15.xyzw=nativeValue93.xyzw;
vec4 nativeValue94=((r12).yzwy)+((r12).xyzx);r9.xyz=nativeValue94.xyz;
vec4 nativeValue95=((r9).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r9.xyz=nativeValue95.xyz;
vec4 nativeValue96=((r9).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r9.xyz=nativeValue96.xyz;
vec4 nativeValue97=fract((r9).xyzx);r9.xyz=nativeValue97.xyz;
vec4 nativeValue98=((r11).xyzx)*((r9).xyzx);r9.xyz=nativeValue98.xyz;
vec4 nativeValue99=((r15).yzwy)+((r15).xyzx);r11.xyz=nativeValue99.xyz;
vec4 nativeValue100=((r11).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r11.xyz=nativeValue100.xyz;
vec4 nativeValue101=((r11).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r11.xyz=nativeValue101.xyz;
vec4 nativeValue102=fract((r11).xyzx);r11.xyz=nativeValue102.xyz;
vec4 nativeValue103=((r13).xyzx)*((r11).xyzx);r11.xyz=nativeValue103.xyz;
vec4 nativeValue104=uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x00000000u,0x00000000u));r10.xy=nativeValue104.xy;
vec4 nativeValue105=((r9).xyxx)*((r10).xxxx);r9.xy=nativeValue105.xy;
vec4 nativeValue106=((r11).xyxx)*((r10).yyyy);r11.xy=nativeValue106.xy;
vec4 nativeValue107=((r9).yyyy)+((r9).xxxx);r9.x=nativeValue107.x;
vec4 nativeValue108=fma((r10).xxxx,(r9).zzzz,(r9).xxxx);r9.x=nativeValue108.x;
vec4 nativeValue109=fma((r11).wwww,(r12).wwww,(r9).xxxx);r9.x=nativeValue109.x;
vec4 nativeValue110=((r11).yyyy)+((r11).xxxx);r9.y=nativeValue110.y;
vec4 nativeValue111=fma((r10).yyyy,(r11).zzzz,(r9).yyyy);r9.y=nativeValue111.y;
vec4 nativeValue112=fma((r13).wwww,(r15).wwww,(r9).yyyy);r9.y=nativeValue112.y;
vec4 nativeValue113=sourceSat(mix((r9).xxxx,(r9).yyyy,notEqual(floatBitsToUint((r14).xxxx),uvec4(0u))));r9.x=nativeValue113.x;
vec4 nativeValue114=fma((r9).xxxx,uintBitsToFloat(uvec4(0x3f4ccccdu,0x3f666666u,0x3f666666u,0x00000000u)),uintBitsToFloat(uvec4(0x3e4ccccdu,0x3dcccccdu,0x3dcccccdu,0x00000000u)));r9.xyz=nativeValue114.xyz;
vec4 nativeValue115=((r0).yzwy)*((r9).xyzx);r11.xyz=nativeValue115.xyz;
vec4 nativeValue116=uintBitsToFloat(uvec4(greaterThanEqual((r9).wwww,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f4147aeu,0x3f800000u))))*0xffffffffu);r0.yzw=nativeValue116.yzw;
vec4 nativeValue117=uintBitsToFloat((floatBitsToUint((r0).yzyw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x3f800000u)))));r12.xyw=nativeValue117.xyw;
vec4 nativeValue118=((r12).yyww)+((r12).xxyw);r0.yzw=nativeValue118.yzw;
vec4 nativeValue119=((r0).yyzw)+(uintBitsToFloat(uvec4(0x00000000u,0x358637bdu,0x358637bdu,0x358637bdu)));r0.yzw=nativeValue119.yzw;
vec4 nativeValue120=((r0).yyzw)*(uintBitsToFloat(uvec4(0x00000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r0.yzw=nativeValue120.yzw;
vec4 nativeValue121=fract((r0).yyzw);r0.yzw=nativeValue121.yzw;
vec4 nativeValue122=((r10).zzwz)*((r0).yyzy);r0.yz=nativeValue122.yz;
vec4 nativeValue123=((r0).yyzy)*(uintBitsToFloat(uvec4(0x00000000u,0x40000000u,0x40000000u,0x00000000u)));r0.yz=nativeValue123.yz;
vec4 nativeValue124=((r0).zzzz)+((r0).yyyy);r0.y=nativeValue124.y;
vec4 nativeValue125=fma((r0).wwww,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r0).yyyy);r0.y=nativeValue125.y;
vec4 nativeValue126=sourceSat(fma((r12).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r0).yyyy));r0.y=nativeValue126.y;
vec4 nativeValue127=fma((r0).yyyy,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)),uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)));r0.y=nativeValue127.y;
vec4 nativeValue128=sourceSat((r3).wwww);r0.z=nativeValue128.z;
vec4 nativeValue129=fma((r0).zzzz,uintBitsToFloat(uvec4(0x3f8b125eu,0xc16a20ccu,0x00000000u,0x450193e0u)),uintBitsToFloat(uvec4(0x3cc577d9u,0x41ad5688u,0x00000000u,0xc569ed2cu)));r10.xyzw=nativeValue129.xyzw;
vec4 nativeValue130=fma((r0).zzzz,uintBitsToFloat(uvec4(0x00000000u,0xc11a6f2au,0x3f21d702u,0x450cc9ecu)),uintBitsToFloat(uvec4(0x00000000u,0x3fb3da83u,0xbe012dbau,0xc3e1dc94u)));r12.xyzw=nativeValue130.xyzw;
vec4 nativeValue131=((r0).zzzz)*((r0).zzzz);r0.w=nativeValue131.w;
vec4 nativeValue132=fma((r10).xyzw,(r0).wwww,(r12).xyzw);r10.xyzw=nativeValue132.xyzw;
vec4 nativeValue133=uintBitsToFloat(uvec4(greaterThanEqual((r0).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x3ec452c6u,0x3f1416beu,0x3f1851ecu))))*0xffffffffu);r12.xyzw=nativeValue133.xyzw;
vec4 nativeValue134=uintBitsToFloat((floatBitsToUint((r12).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r12.xyzw=nativeValue134.xyzw;
vec4 nativeValue135=((r12).yzwy)+((r12).xyzx);r9.xyz=nativeValue135.xyz;
vec4 nativeValue136=((r9).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r9.xyz=nativeValue136.xyz;
vec4 nativeValue137=((r9).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r9.xyz=nativeValue137.xyz;
vec4 nativeValue138=fract((r9).xyzx);r9.xyz=nativeValue138.xyz;
vec4 nativeValue139=((r10).xyzx)*((r9).xyzx);r9.xyz=nativeValue139.xyz;
vec4 nativeValue140=uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u));r10.x=nativeValue140.x;
vec4 nativeValue141=((r9).xyxx)*((r10).xxxx);r9.xy=nativeValue141.xy;
vec4 nativeValue142=((r9).yyyy)+((r9).xxxx);r9.x=nativeValue142.x;
vec4 nativeValue143=fma((r10).xxxx,(r9).zzzz,(r9).xxxx);r9.x=nativeValue143.x;
vec4 nativeValue144=fma((r10).wwww,(r12).wwww,(r9).xxxx);r9.x=nativeValue144.x;
vec4 nativeValue145=fma((r0).zzzz,uintBitsToFloat(uvec4(0x4195587du,0x410a61afu,0x438c1a80u,0x419d211cu)),uintBitsToFloat(uvec4(0xc138b857u,0xc0a21459u,0xc28b7700u,0xc0ae3b54u)));r10.xyzw=nativeValue145.xyzw;
vec4 nativeValue146=fma((r0).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x432543a8u,0x40db4e98u,0x3f15337fu)),uintBitsToFloat(uvec4(0x00000000u,0xc3b9fe6cu,0xc1a060d8u,0xc02ceefeu)));r12.xyzw=nativeValue146.xyzw;
vec4 nativeValue147=fma((r0).zzzz,uintBitsToFloat(uvec4(0x4069f762u,0x4069f762u,0x4069f762u,0x4069f762u)),uintBitsToFloat(uvec4(0xbf0954b9u,0xbf0954b9u,0xbf0954b9u,0xbf0954b9u)));r9.y=nativeValue147.y;
vec4 nativeValue148=fma((r12).xxyz,(r0).wwww,(r10).xyzw);r10.xyzw=nativeValue148.xyzw;
vec4 nativeValue149=fma((r12).wwww,(r0).wwww,(r9).yyyy);r0.w=nativeValue149.w;
vec4 nativeValue150=uintBitsToFloat(uvec4(greaterThanEqual((r0).zzzz,uintBitsToFloat(uvec4(0x3f234396u,0x3f259168u,0x3f2b53f8u,0x3f41374cu))))*0xffffffffu);r12.xyzw=nativeValue150.xyzw;
vec4 nativeValue151=uintBitsToFloat((floatBitsToUint((r12).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r13.xyzw=nativeValue151.xyzw;
vec4 nativeValue152=uintBitsToFloat(uvec4(greaterThanEqual((r0).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x3f72c083u,0x3f800000u,0x00000000u))))*0xffffffffu);r9.yz=nativeValue152.yz;
vec4 nativeValue153=uintBitsToFloat((floatBitsToUint((r9).yyzy))&(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x3f800000u,0x3f800000u,0x00000000u)))));r12.yz=nativeValue153.yz;
vec4 nativeValue154=((r13).yzwy)+((r13).xyzx);r13.xyz=nativeValue154.xyz;
vec4 nativeValue155=((r13).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r13.xyz=nativeValue155.xyz;
vec4 nativeValue156=((r13).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r13.xyz=nativeValue156.xyz;
vec4 nativeValue157=fract((r13).xyzx);r13.xyz=nativeValue157.xyz;
vec4 nativeValue158=((r10).xyzx)*((r13).xyzx);r10.xyz=nativeValue158.xyz;
vec4 nativeValue159=((r12).zzzz)+((r12).yyyz);r12.yw=nativeValue159.yw;
vec4 nativeValue160=((r12).yyyw)+(uintBitsToFloat(uvec4(0x00000000u,0x358637bdu,0x00000000u,0x358637bdu)));r12.yw=nativeValue160.yw;
vec4 nativeValue161=((r12).yyyw)*(uintBitsToFloat(uvec4(0x00000000u,0x3f000000u,0x00000000u,0x3f000000u)));r12.yw=nativeValue161.yw;
vec4 nativeValue162=fract((r12).yyyw);r12.yw=nativeValue162.yw;
vec4 nativeValue163=((r0).wwww)*((r12).yyyy);r0.z=nativeValue163.z;
vec4 nativeValue164=uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u));r0.w=nativeValue164.w;
vec4 nativeValue165=((r10).xyxx)*((r0).wwww);r10.xy=nativeValue165.xy;
vec4 nativeValue166=((r0).zzzz)*(uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)));r0.z=nativeValue166.z;
vec4 nativeValue167=((r10).yyyy)+((r10).xxxx);r9.z=nativeValue167.z;
vec4 nativeValue168=fma((r0).wwww,(r10).zzzz,(r9).zzzz);r0.w=nativeValue168.w;
vec4 nativeValue169=fma((r10).wwww,(r13).wwww,(r0).wwww);r0.w=nativeValue169.w;
vec4 nativeValue170=fma((r12).wwww,uintBitsToFloat(uvec4(0x40800000u,0x40800000u,0x40800000u,0x40800000u)),(r0).zzzz);r0.z=nativeValue170.z;
vec4 nativeValue171=fma((r12).zzzz,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r0).zzzz);r0.z=nativeValue171.z;
vec4 nativeValue172=mix((r9).xxxx,(r0).wwww,notEqual(floatBitsToUint((r12).xxxx),uvec4(0u)));r0.w=nativeValue172.w;
vec4 nativeValue173=sourceSat(mix((r0).wwww,(r0).zzzz,notEqual(floatBitsToUint((r9).yyyy),uvec4(0u))));r0.z=nativeValue173.z;
vec4 nativeValue174=fma((r0).zzzz,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)),uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r0.z=nativeValue174.z;
vec4 nativeValue175=((r0).zzzz)*((r0).yyyy);r0.y=nativeValue175.y;
vec4 nativeValue176=((r0).yyyy)*(uintBitsToFloat(uvec4(0x3fc00000u,0x3fc00000u,0x3fc00000u,0x3fc00000u)));r10.x=nativeValue176.x;
vec4 nativeValue177=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x0000000au,0x0000000au,0x0000000au,0x0000000au)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).xxxx));r0.x=nativeValue177.x;
uint nativeUavAddress178=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress178<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress178]=uintBitsToFloat(uvec4(0x3e4ccccdu,0x3f19999au,0x00000000u,0x00000000u));
vec4 nativeValue179=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r12.xyzw=nativeValue179.xyzw;
vec4 nativeValue180=uintBitsToFloat(uvec4(0x3e99999au,0x3f066666u,0x00000000u,0x00000000u));r7.xy=nativeValue180.xy;
uint nativeUavAddress181=(floatBitsToUint((r12).xxxx)).x;
if(nativeUavAddress181<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress181]=(r7).xyzw;
uint nativeUavAddress182=(floatBitsToUint((r12).yyyy)).x;
if(nativeUavAddress182<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress182]=uintBitsToFloat(uvec4(0x3e4ccccdu,0x3f19999au,0x00000000u,0x00000000u));
uint nativeUavAddress183=(floatBitsToUint((r12).zzzz)).x;
if(nativeUavAddress183<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress183]=(r1).xyzw;
uint nativeUavAddress184=(floatBitsToUint((r12).wwww)).x;
if(nativeUavAddress184<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress184]=(r3).xyzw;
vec4 nativeValue185=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000005u,0x00000006u,0x00000007u,0x00000008u)))));r1.xyzw=nativeValue185.xyzw;
vec4 nativeValue186=(r4).xxxx;r8.w=nativeValue186.w;
uint nativeUavAddress187=(floatBitsToUint((r1).xxxx)).x;
if(nativeUavAddress187<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress187]=(r8).xyzw;
vec4 nativeValue188=(r4).yyyy;r11.w=nativeValue188.w;
uint nativeUavAddress189=(floatBitsToUint((r1).yyyy)).x;
if(nativeUavAddress189<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress189]=(r11).xyzw;
vec4 nativeValue190=(r4).zwzz;r6.xy=nativeValue190.xy;
vec4 nativeValue191=(r9).wwww;r6.z=nativeValue191.z;
uint nativeUavAddress192=(floatBitsToUint((r1).zzzz)).x;
if(nativeUavAddress192<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress192]=(r6).xyzw;
vec4 nativeValue193=(r5).xxxy;r10.yw=nativeValue193.yw;
vec4 nativeValue194=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r10.z=nativeValue194.z;
uint nativeUavAddress195=(floatBitsToUint((r1).wwww)).x;
if(nativeUavAddress195<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress195]=(r10).xyzw;
vec4 nativeValue196=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000009u,0x00000009u,0x00000009u,0x00000009u)))));r0.y=nativeValue196.y;
vec4 nativeValue197=(r5).zwzz;r2.xy=nativeValue197.xy;
uint nativeUavAddress198=(floatBitsToUint((r0).yyyy)).x;
if(nativeUavAddress198<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress198]=(r2).xyzw;
}
return;
}

void main(){d2SourceCompute();}
