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
vec4 nativeValue11=sourceLoad_t0(floatBitsToUint((r2).wwww)).yxzw;r2.y=nativeValue11.y;
vec4 nativeValue12=sourceSat((r4).wwww);r0.y=nativeValue12.y;
vec4 nativeValue13=((r0).yyyy)*(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x401ee037u,0x3faf6849u)));r0.zw=nativeValue13.zw;
vec4 nativeValue14=fma((r0).yyyy,uintBitsToFloat(uvec4(0x3ef701b8u,0xbf212f6fu,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0xbffb80d4u,0x3e84bd98u,0x00000000u,0x00000000u)));r6.xy=nativeValue14.xy;
vec4 nativeValue15=((r0).yyyy)*((r0).yyyy);r6.z=nativeValue15.z;
vec4 nativeValue16=sourceSat(fma((r6).xxxy,(r6).zzzz,(r0).zzzw));r0.zw=nativeValue16.zw;
vec4 nativeValue17=fma((r0).yyyy,uintBitsToFloat(uvec4(0x44a072ebu,0xc5848646u,0x3edad57cu,0xbf638e4cu)),uintBitsToFloat(uvec4(0xc35f7a12u,0x44e5f1acu,0xbfa16513u,0xbde38da4u)));r7.xyzw=nativeValue17.xyzw;
vec4 nativeValue18=fma((r0).yyyy,uintBitsToFloat(uvec4(0x3cfad8e4u,0xc37f958au,0x00000000u,0x3f9eaa11u)),uintBitsToFloat(uvec4(0x3f800000u,0x41383a09u,0x00000000u,0x3e5f26f2u)));r6.xyw=nativeValue18.xyw;
vec4 nativeValue19=fma((r7).xyxz,(r6).zzzz,(r6).xyxw);r6.xyw=nativeValue19.xyw;
vec4 nativeValue20=uintBitsToFloat(uvec4(greaterThanEqual((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3ded9168u,0x3e3020c5u,0x3f800000u))))*0xffffffffu);r8.xyzw=nativeValue20.xyzw;
vec4 nativeValue21=uintBitsToFloat((floatBitsToUint((r8).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r8.xyzw=nativeValue21.xyzw;
vec4 nativeValue22=((r8).yzwy)+((r8).xyzx);r7.xyz=nativeValue22.xyz;
vec4 nativeValue23=((r7).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r7.xyz=nativeValue23.xyz;
vec4 nativeValue24=((r7).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r7.xyz=nativeValue24.xyz;
vec4 nativeValue25=fract((r7).xyzx);r7.xyz=nativeValue25.xyz;
vec4 nativeValue26=((r6).xyxw)*((r7).xyxz);r6.xyw=nativeValue26.xyw;
vec4 nativeValue27=((r6).xyxx)*(uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x00000000u,0x00000000u)));r6.xy=nativeValue27.xy;
vec4 nativeValue28=((r6).yyyy)+((r6).xxxx);r6.x=nativeValue28.x;
vec4 nativeValue29=fma((r6).wwww,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r6).xxxx);r6.x=nativeValue29.x;
vec4 nativeValue30=sourceSat(fma((r8).wwww,uintBitsToFloat(uvec4(0x3f1fbe77u,0x3f1fbe77u,0x3f1fbe77u,0x3f1fbe77u)),(r6).xxxx));r6.x=nativeValue30.x;
vec4 nativeValue31=((r6).xxxx)+(uintBitsToFloat(uvec4(0x80000000u,0xbf000000u,0x00000000u,0x00000000u)));r6.xy=nativeValue31.xy;
vec4 nativeValue32=sourceSat(((r6).xyxx)+((r6).xyxx));r6.xy=nativeValue32.xy;
vec4 nativeValue33=((r6).xyxx)*(uintBitsToFloat(uvec4(0x3e418937u,0x3f8a9fbeu,0x00000000u,0x00000000u)));r6.xy=nativeValue33.xy;
vec4 nativeValue34=vec4(dot((uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x00000000u))).xy,((r6).xyxx).xy));r6.x=nativeValue34.x;
vec4 nativeValue35=((r6).xxxx)+(uintBitsToFloat(uvec4(0x3f4f9db2u,0x3f4f9db2u,0x3f4f9db2u,0x3f4f9db2u)));r6.x=nativeValue35.x;
vec4 nativeValue36=fma((r6).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0xbf000000u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0x3f000000u,0x00000000u,0x00000000u)));r8.xy=nativeValue36.xy;
vec4 nativeValue37=fma((r0).yyyy,uintBitsToFloat(uvec4(0x43c50a85u,0xbfce82aeu,0x00000000u,0x400a0453u)),uintBitsToFloat(uvec4(0xc2cb8642u,0x405693b8u,0x00000000u,0xc0d54804u)));r6.xyw=nativeValue37.xyw;
vec4 nativeValue38=fma((r0).yyyy,uintBitsToFloat(uvec4(0x3cfad8e4u,0xbf814cfdu,0x40db8998u,0x00000000u)),uintBitsToFloat(uvec4(0x3f800000u,0x3da982cbu,0xbfec8bcau,0x00000000u)));r7.xyz=nativeValue38.xyz;
vec4 nativeValue39=fma((r6).xyxw,(r6).zzzz,(r7).xyxz);r6.xyw=nativeValue39.xyw;
vec4 nativeValue40=uintBitsToFloat(uvec4(greaterThanEqual((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3e3020c5u,0x3f16872bu,0x3f800000u))))*0xffffffffu);r9.xyzw=nativeValue40.xyzw;
vec4 nativeValue41=uintBitsToFloat((floatBitsToUint((r9).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r9.xyzw=nativeValue41.xyzw;
vec4 nativeValue42=((r9).yzwy)+((r9).xyzx);r7.xyz=nativeValue42.xyz;
vec4 nativeValue43=((r7).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r7.xyz=nativeValue43.xyz;
vec4 nativeValue44=((r7).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r7.xyz=nativeValue44.xyz;
vec4 nativeValue45=fract((r7).xyzx);r7.xyz=nativeValue45.xyz;
vec4 nativeValue46=((r6).xyxw)*((r7).xyxz);r6.xyw=nativeValue46.xyw;
vec4 nativeValue47=((r6).xyxx)*(uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x00000000u,0x00000000u)));r6.xy=nativeValue47.xy;
vec4 nativeValue48=((r6).yyyy)+((r6).xxxx);r6.x=nativeValue48.x;
vec4 nativeValue49=fma((r6).wwww,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r6).xxxx);r6.x=nativeValue49.x;
vec4 nativeValue50=sourceSat(fma((r9).wwww,uintBitsToFloat(uvec4(0x3f010625u,0x3f010625u,0x3f010625u,0x3f010625u)),(r6).xxxx));r6.x=nativeValue50.x;
vec4 nativeValue51=((r6).xxxx)+(uintBitsToFloat(uvec4(0x80000000u,0xbf000000u,0x00000000u,0x00000000u)));r6.xy=nativeValue51.xy;
vec4 nativeValue52=sourceSat(((r6).xyxx)+((r6).xyxx));r6.xy=nativeValue52.xy;
vec4 nativeValue53=((r6).xyxx)*(uintBitsToFloat(uvec4(0x3f1eb852u,0x3fa26e98u,0x00000000u,0x00000000u)));r6.xy=nativeValue53.xy;
vec4 nativeValue54=vec4(dot((uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x00000000u))).xy,((r6).xyxx).xy));r6.x=nativeValue54.x;
vec4 nativeValue55=((r6).xxxx)+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r6.x=nativeValue55.x;
vec4 nativeValue56=fma((r6).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f800000u,0xbf76c8b4u)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x3f76c8b4u)));r8.zw=nativeValue56.zw;
vec4 nativeValue57=fma((r0).wwwz,uintBitsToFloat(uvec4(0x3dccccd0u,0x00000000u,0x00000000u,0x3ecccccdu)),uintBitsToFloat(uvec4(0x3f000000u,0x00000000u,0x00000000u,0x3dcccccdu)));r9.xw=nativeValue57.xw;
vec4 nativeValue58=sourceSat((C_cb0[11]).wwww);r0.z=nativeValue58.z;
vec4 nativeValue59=fma((r0).zzzz,uintBitsToFloat(uvec4(0x3e99999au,0x3e99999au,0x3e99999au,0x3e99999au)),uintBitsToFloat(uvec4(0x3f333333u,0x3f333333u,0x3f333333u,0x3f333333u)));r0.z=nativeValue59.z;
vec4 nativeValue60=((r0).zzzz)*((r9).xxxx);r10.y=nativeValue60.y;
vec4 nativeValue61=fma((r7).wwww,(r6).zzzz,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.z=nativeValue61.z;
vec4 nativeValue62=fma((r0).zzzz,uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)),uintBitsToFloat(uvec4(0xbe800000u,0xbe800000u,0xbe800000u,0xbe800000u)));r10.z=nativeValue62.z;
vec4 nativeValue63=fma((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0xbfd4216cu,0x00000000u,0x413b8767u)),uintBitsToFloat(uvec4(0x00000000u,0x3e1fdc59u,0x00000000u,0xc1d18a80u)));r6.xyw=nativeValue63.xyw;
vec4 nativeValue64=fma((r0).yyyy,uintBitsToFloat(uvec4(0x426fffffu,0xbcb0856eu,0x4189c9e3u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0x3f800a96u,0xc03018bdu,0x00000000u)));r7.xyz=nativeValue64.xyz;
vec4 nativeValue65=fma((r6).xywx,(r6).zzzz,(r7).xyzx);r6.xyz=nativeValue65.xyz;
vec4 nativeValue66=uintBitsToFloat(uvec4(greaterThanEqual((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3c88893bu,0x3f1eb852u,0x3f800000u))))*0xffffffffu);r7.xyzw=nativeValue66.xyzw;
vec4 nativeValue67=uintBitsToFloat((floatBitsToUint((r7).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r7.xyzw=nativeValue67.xyzw;
vec4 nativeValue68=((r7).yyzw)+((r7).xxyz);r0.yzw=nativeValue68.yzw;
vec4 nativeValue69=((r0).yyzw)+(uintBitsToFloat(uvec4(0x00000000u,0x358637bdu,0x358637bdu,0x358637bdu)));r0.yzw=nativeValue69.yzw;
vec4 nativeValue70=((r0).yyzw)*(uintBitsToFloat(uvec4(0x00000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r0.yzw=nativeValue70.yzw;
vec4 nativeValue71=fract((r0).yyzw);r0.yzw=nativeValue71.yzw;
vec4 nativeValue72=((r6).xxyz)*((r0).yyzw);r0.yzw=nativeValue72.yzw;
vec4 nativeValue73=((r0).yyzy)+((r0).yyzy);r0.yz=nativeValue73.yz;
vec4 nativeValue74=((r0).zzzz)+((r0).yyyy);r0.y=nativeValue74.y;
vec4 nativeValue75=sourceSat(fma((r0).wwww,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r0).yyyy));r0.y=nativeValue75.y;
vec4 nativeValue76=sourceSat((C_cb0[8]).xxxx);r0.z=nativeValue76.z;
vec4 nativeValue77=fma((r0).zzzz,uintBitsToFloat(uvec4(0x446e6b1fu,0x451becf8u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0xc5275ea8u,0xc440a461u,0x00000000u,0x00000000u)));r6.xy=nativeValue77.xy;
vec4 nativeValue78=((r0).zzzz)*((r0).zzzz);r0.w=nativeValue78.w;
vec4 nativeValue79=fma((r6).xxxx,(r0).wwww,(r6).yyyy);r0.w=nativeValue79.w;
vec4 nativeValue80=uintBitsToFloat(uvec4(greaterThanEqual((r0).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x3c88893bu,0x3f5f3b64u,0x3f800000u))))*0xffffffffu);r6.xyzw=nativeValue80.xyzw;
vec4 nativeValue81=uintBitsToFloat((floatBitsToUint((r6).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r6.xyzw=nativeValue81.xyzw;
vec4 nativeValue82=((r6).yzwy)+((r6).xyzx);r6.xyz=nativeValue82.xyz;
vec4 nativeValue83=((r6).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r6.xyz=nativeValue83.xyz;
vec4 nativeValue84=((r6).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r6.xyz=nativeValue84.xyz;
vec4 nativeValue85=fract((r6).xyzx);r6.xyz=nativeValue85.xyz;
vec4 nativeValue86=((r0).wwww)*((r6).zzzz);r0.z=nativeValue86.z;
vec4 nativeValue87=((r6).xyxx)+((r6).xyxx);r6.xy=nativeValue87.xy;
vec4 nativeValue88=((r6).yyyy)+((r6).xxxx);r0.w=nativeValue88.w;
vec4 nativeValue89=sourceSat(fma((r0).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r0).wwww));r0.z=nativeValue89.z;
vec4 nativeValue90=((r0).zzzz)*((r0).yyyy);r10.w=nativeValue90.w;
vec4 nativeValue91=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000007u,0x00000007u,0x00000007u,0x00000007u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).xxxx));r0.x=nativeValue91.x;
uint nativeUavAddress92=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress92<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress92]=(r1).xyzw;
vec4 nativeValue93=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r1.xyzw=nativeValue93.xyzw;
uint nativeUavAddress94=(floatBitsToUint((r1).xxxx)).x;
if(nativeUavAddress94<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress94]=(r3).xyzw;
uint nativeUavAddress95=(floatBitsToUint((r1).yyyy)).x;
if(nativeUavAddress95<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress95]=(r4).xyzw;
uint nativeUavAddress96=(floatBitsToUint((r1).zzzz)).x;
if(nativeUavAddress96<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress96]=(r8).xyzw;
vec4 nativeValue97=(r5).xyzx;r9.xyz=nativeValue97.xyz;
uint nativeUavAddress98=(floatBitsToUint((r1).wwww)).x;
if(nativeUavAddress98<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress98]=(r9).xyzw;
vec4 nativeValue99=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000005u,0x00000006u,0x00000000u)))));r0.yz=nativeValue99.yz;
vec4 nativeValue100=(r9).wwww;r10.x=nativeValue100.x;
uint nativeUavAddress101=(floatBitsToUint((r0).yyyy)).x;
if(nativeUavAddress101<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress101]=(r10).xyzw;
vec4 nativeValue102=(r5).wwww;r2.x=nativeValue102.x;
vec4 nativeValue103=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.zw=nativeValue103.zw;
uint nativeUavAddress104=(floatBitsToUint((r0).zzzz)).x;
if(nativeUavAddress104<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress104]=(r2).xyzw;
}
return;
}

void main(){d2SourceCompute();}
