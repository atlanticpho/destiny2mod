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
vec4 nativeValue10=sourceLoad_t0(floatBitsToUint((r0).zzzz)).yzxw;r3.xyz=nativeValue10.xyz;
vec4 nativeValue11=sourceLoad_t0(floatBitsToUint((r0).wwww)).yzwx;r4.xyz=nativeValue11.xyz;
vec4 nativeValue12=sourceSat((r4).yzyx);r5.xyw=nativeValue12.xyw;
vec4 nativeValue13=fma((r5).xxxw,uintBitsToFloat(uvec4(0x3f3a2e90u,0x40969ee2u,0x3ef8a223u,0xbfa34f72u)),uintBitsToFloat(uvec4(0x00000000u,0xbfe021e2u,0x3f03aeefu,0x40634f72u)));r6.xyzw=nativeValue13.xyzw;
vec4 nativeValue14=uintBitsToFloat(uvec4(greaterThanEqual((r5).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x3ee147aeu,0x3f096302u,0x3f800000u))))*0xffffffffu);r7.xyzw=nativeValue14.xyzw;
vec4 nativeValue15=uintBitsToFloat((floatBitsToUint((r7).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r7.xyzw=nativeValue15.xyzw;
vec4 nativeValue16=((r7).yyzw)+((r7).xxyz);r0.yzw=nativeValue16.yzw;
vec4 nativeValue17=((r0).yyzw)+(uintBitsToFloat(uvec4(0x00000000u,0x358637bdu,0x358637bdu,0x358637bdu)));r0.yzw=nativeValue17.yzw;
vec4 nativeValue18=((r0).yyzw)*(uintBitsToFloat(uvec4(0x00000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r0.yzw=nativeValue18.yzw;
vec4 nativeValue19=fract((r0).yyzw);r0.yzw=nativeValue19.yzw;
vec4 nativeValue20=((r6).xxyz)*((r0).yyzw);r0.yzw=nativeValue20.yzw;
vec4 nativeValue21=((r0).yyzy)*(uintBitsToFloat(uvec4(0x00000000u,0x40000000u,0x40000000u,0x00000000u)));r0.yz=nativeValue21.yz;
vec4 nativeValue22=((r0).zzzz)+((r0).yyyy);r0.y=nativeValue22.y;
vec4 nativeValue23=fma((r0).wwww,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r0).yyyy);r0.y=nativeValue23.y;
vec4 nativeValue24=sourceSat(fma((r7).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r0).yyyy));r0.y=nativeValue24.y;
vec4 nativeValue25=fma((r0).yyyy,uintBitsToFloat(uvec4(0x3ee76c8bu,0x3ee76c8bu,0x3ee76c8bu,0x3ee76c8bu)),uintBitsToFloat(uvec4(0x3e10624eu,0x3e10624eu,0x3e10624eu,0x3e10624eu)));r7.x=nativeValue25.x;
vec4 nativeValue26=fma((r5).wyyy,uintBitsToFloat(uvec4(0xc051a7b9u,0x3ebd2264u,0x407a5a57u,0x3ee30f8cu)),uintBitsToFloat(uvec4(0x3f800000u,0x00000000u,0xbfca8755u,0x3f0e783au)));r8.xyzw=nativeValue26.xyzw;
vec4 nativeValue27=((r5).wwww)*((r5).wwww);r0.y=nativeValue27.y;
vec4 nativeValue28=sourceSat(fma((r6).wwww,(r0).yyyy,(r8).xxxx));r0.y=nativeValue28.y;
vec4 nativeValue29=fma((r0).yyyy,uintBitsToFloat(uvec4(0x3c23d70au,0x3c23d70au,0x3c23d70au,0x3c23d70au)),uintBitsToFloat(uvec4(0x3c23d70au,0x3c23d70au,0x3c23d70au,0x3c23d70au)));r0.y=nativeValue29.y;
vec4 nativeValue30=sourceSat(fma((r1).wwww,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)),uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0xbf000000u,0xbf000000u))));r0.z=nativeValue30.z;
vec4 nativeValue31=fma((r0).zzzz,uintBitsToFloat(uvec4(0x3f400000u,0x3f400000u,0x3f400000u,0x3f400000u)),uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)));r0.z=nativeValue31.z;
vec4 nativeValue32=((r0).zzzz)*((r0).yyyy);r7.y=nativeValue32.y;
vec4 nativeValue33=sourceSat((r2).wwww);r0.y=nativeValue33.y;
vec4 nativeValue34=fma((r0).yyyy,uintBitsToFloat(uvec4(0xc503b18fu,0x43998d6bu,0x00000000u,0x443cc15eu)),uintBitsToFloat(uvec4(0x439b59ccu,0xc4519d88u,0x00000000u,0xc35faa33u)));r6.xyzw=nativeValue34.xyzw;
vec4 nativeValue35=((r0).yyyy)*((r0).yyyy);r0.z=nativeValue35.z;
vec4 nativeValue36=fma((r6).xyxx,(r0).zzzz,(r6).zwzz);r6.xy=nativeValue36.xy;
vec4 nativeValue37=uintBitsToFloat(uvec4(greaterThanEqual((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3dc5f959u,0x3f511117u,0x3f800000u))))*0xffffffffu);r9.xyzw=nativeValue37.xyzw;
vec4 nativeValue38=uintBitsToFloat((floatBitsToUint((r9).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r9.xyzw=nativeValue38.xyzw;
vec4 nativeValue39=((r9).yzwy)+((r9).xyzx);r9.xyz=nativeValue39.xyz;
vec4 nativeValue40=((r9).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r9.xyz=nativeValue40.xyz;
vec4 nativeValue41=((r9).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r9.xyz=nativeValue41.xyz;
vec4 nativeValue42=fract((r9).xyzx);r9.xyz=nativeValue42.xyz;
vec4 nativeValue43=((r6).xxyx)*((r9).xxzx);r9.xz=nativeValue43.xz;
vec4 nativeValue44=((r9).xyxx)+((r9).xyxx);r6.xy=nativeValue44.xy;
vec4 nativeValue45=((r6).yyyy)+((r6).xxxx);r0.w=nativeValue45.w;
vec4 nativeValue46=sourceSat(fma((r9).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r0).wwww));r7.z=nativeValue46.z;
vec4 nativeValue47=fma((r0).yyyy,uintBitsToFloat(uvec4(0xc5156497u,0x4000a25eu,0x45f5b836u,0x00000000u)),uintBitsToFloat(uvec4(0x4394f7ceu,0xc07c1f82u,0xc6b274ceu,0x00000000u)));r6.xyz=nativeValue47.xyz;
vec4 nativeValue48=fma((r0).yyyy,uintBitsToFloat(uvec4(0x406af288u,0x4005bdb2u,0x46ac9f60u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0x3f58e054u,0xc5de627eu,0x00000000u)));r9.xyz=nativeValue48.xyz;
vec4 nativeValue49=fma((r6).xyzx,(r0).zzzz,(r9).xyzx);r6.xyz=nativeValue49.xyz;
vec4 nativeValue50=uintBitsToFloat(uvec4(greaterThanEqual((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3db17e78u,0x3f6fc969u,0x3f800000u))))*0xffffffffu);r9.xyzw=nativeValue50.xyzw;
vec4 nativeValue51=uintBitsToFloat((floatBitsToUint((r9).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r9.xyzw=nativeValue51.xyzw;
vec4 nativeValue52=((r9).yyzw)+((r9).xxyz);r0.yzw=nativeValue52.yzw;
vec4 nativeValue53=((r0).yyzw)+(uintBitsToFloat(uvec4(0x00000000u,0x358637bdu,0x358637bdu,0x358637bdu)));r0.yzw=nativeValue53.yzw;
vec4 nativeValue54=((r0).yyzw)*(uintBitsToFloat(uvec4(0x00000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r0.yzw=nativeValue54.yzw;
vec4 nativeValue55=fract((r0).yyzw);r0.yzw=nativeValue55.yzw;
vec4 nativeValue56=((r6).xxyz)*((r0).yyzw);r0.yzw=nativeValue56.yzw;
vec4 nativeValue57=((r0).yyzy)+((r0).yyzy);r0.yz=nativeValue57.yz;
vec4 nativeValue58=((r0).zzzz)+((r0).yyyy);r0.y=nativeValue58.y;
vec4 nativeValue59=sourceSat(fma((r0).wwww,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r0).yyyy));r0.y=nativeValue59.y;
vec4 nativeValue60=fma((r0).yyyy,uintBitsToFloat(uvec4(0x42200000u,0x42200000u,0x42200000u,0x42200000u)),uintBitsToFloat(uvec4(0x41200000u,0x41200000u,0x41200000u,0x41200000u)));r0.y=nativeValue60.y;
vec4 nativeValue61=sourceSat((C_cb0[3]).xxxx);r0.z=nativeValue61.z;
vec4 nativeValue62=fma((r0).zzzz,uintBitsToFloat(uvec4(0x423a005fu,0xbddb9ae1u,0xc03ba2e8u,0xbe2d7cf6u)),uintBitsToFloat(uvec4(0xc1744180u,0x3e7b7282u,0x3f800000u,0x3cfebd0au)));r6.xyzw=nativeValue62.xyzw;
vec4 nativeValue63=((r0).zzzz)*((r0).zzzz);r0.w=nativeValue63.w;
vec4 nativeValue64=fma((r6).xyxx,(r0).wwww,(r6).zwzz);r6.xy=nativeValue64.xy;
vec4 nativeValue65=uintBitsToFloat(uvec4(greaterThanEqual((r0).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x3e947ae1u,0x3f800000u,0x00000000u))))*0xffffffffu);r9.xyz=nativeValue65.xyz;
vec4 nativeValue66=uintBitsToFloat((floatBitsToUint((r9).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r9.xyz=nativeValue66.xyz;
vec4 nativeValue67=((r9).yyyz)+((r9).xxxy);r0.zw=nativeValue67.zw;
vec4 nativeValue68=((r0).zzzw)+(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x358637bdu,0x358637bdu)));r0.zw=nativeValue68.zw;
vec4 nativeValue69=((r0).zzzw)*(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f000000u,0x3f000000u)));r0.zw=nativeValue69.zw;
vec4 nativeValue70=fract((r0).zzzw);r0.zw=nativeValue70.zw;
vec4 nativeValue71=((r6).xxxy)*((r0).zzzw);r0.zw=nativeValue71.zw;
vec4 nativeValue72=((r0).zzzw)+((r0).zzzw);r0.zw=nativeValue72.zw;
vec4 nativeValue73=sourceSat(((r0).wwww)+((r0).zzzz));r0.z=nativeValue73.z;
vec4 nativeValue74=((r0).zzzz)+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.z=nativeValue74.z;
vec4 nativeValue75=((r0).zzzz)*((r0).yyyy);r7.w=nativeValue75.w;
vec4 nativeValue76=uintBitsToFloat(uvec4(greaterThanEqual((r5).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3ee4b189u,0x3f1ddde3u,0x3f800000u))))*0xffffffffu);r6.xyzw=nativeValue76.xyzw;
vec4 nativeValue77=uintBitsToFloat((floatBitsToUint((r6).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r6.xyzw=nativeValue77.xyzw;
vec4 nativeValue78=((r6).yyzw)+((r6).xxyz);r0.yzw=nativeValue78.yzw;
vec4 nativeValue79=((r0).yyzw)+(uintBitsToFloat(uvec4(0x00000000u,0x358637bdu,0x358637bdu,0x358637bdu)));r0.yzw=nativeValue79.yzw;
vec4 nativeValue80=((r0).yyzw)*(uintBitsToFloat(uvec4(0x00000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r0.yzw=nativeValue80.yzw;
vec4 nativeValue81=fract((r0).yyzw);r0.yzw=nativeValue81.yzw;
vec4 nativeValue82=((r8).yyzw)*((r0).yyzw);r0.yzw=nativeValue82.yzw;
vec4 nativeValue83=((r0).yyzy)*(uintBitsToFloat(uvec4(0x00000000u,0x40000000u,0x40000000u,0x00000000u)));r0.yz=nativeValue83.yz;
vec4 nativeValue84=((r0).zzzz)+((r0).yyyy);r0.y=nativeValue84.y;
vec4 nativeValue85=fma((r0).wwww,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r0).yyyy);r0.y=nativeValue85.y;
vec4 nativeValue86=sourceSat(fma((r6).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r0).yyyy));r0.y=nativeValue86.y;
vec4 nativeValue87=sourceSat((C_cb0[4]).xxxx);r0.z=nativeValue87.z;
vec4 nativeValue88=fma((r0).yyyy,uintBitsToFloat(uvec4(0x3dfb56b8u,0x3d853d21u,0x3d77f498u,0x00000000u)),uintBitsToFloat(uvec4(0x3cfd566eu,0x3d121ab5u,0x3e9776c5u,0x00000000u)));r6.xyz=nativeValue88.xyz;
vec4 nativeValue89=fma((r0).zzzz,(r6).xyzx,uintBitsToFloat(uvec4(0x3d19d12du,0x3c9a176eu,0x3d50635au,0x00000000u)));r6.xyz=nativeValue89.xyz;
vec4 nativeValue90=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000009u,0x00000009u,0x00000009u,0x00000009u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).xxxx));r0.x=nativeValue90.x;
vec4 nativeValue91=uintBitsToFloat(uvec4(0x3da3d70au,0x3da3d70au,0x3da3d70au,0x3da3d70au));r5.x=nativeValue91.x;
vec4 nativeValue92=(C_cb0[7]).xxxx;r5.z=nativeValue92.z;
uint nativeUavAddress93=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress93<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress93]=(r5).xxzw;
vec4 nativeValue94=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r8.xyzw=nativeValue94.xyzw;
vec4 nativeValue95=uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u));r9.x=nativeValue95.x;
vec4 nativeValue96=(C_cb0[7]).yyyy;r9.z=nativeValue96.z;
vec4 nativeValue97=(r5).wwww;r9.w=nativeValue97.w;
uint nativeUavAddress98=(floatBitsToUint((r8).xxxx)).x;
if(nativeUavAddress98<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress98]=(r9).xxzw;
uint nativeUavAddress99=(floatBitsToUint((r8).yyyy)).x;
if(nativeUavAddress99<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress99]=(r1).xyzw;
uint nativeUavAddress100=(floatBitsToUint((r8).zzzz)).x;
if(nativeUavAddress100<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress100]=(r2).xyzw;
vec4 nativeValue101=(r3).zzzz;r6.w=nativeValue101.w;
uint nativeUavAddress102=(floatBitsToUint((r8).wwww)).x;
if(nativeUavAddress102<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress102]=(r6).xyzw;
vec4 nativeValue103=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000005u,0x00000006u,0x00000007u,0x00000008u)))));r1.xyzw=nativeValue103.xyzw;
vec4 nativeValue104=(r5).zwzw;r2.xyw=nativeValue104.xyw;
vec4 nativeValue105=(C_cb0[7]).yyyy;r2.z=nativeValue105.z;
uint nativeUavAddress106=(floatBitsToUint((r1).xxxx)).x;
if(nativeUavAddress106<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress106]=(r2).xyzw;
vec4 nativeValue107=(r2).wwww;r3.zw=nativeValue107.zw;
uint nativeUavAddress108=(floatBitsToUint((r1).yyyy)).x;
if(nativeUavAddress108<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress108]=(r3).xyzw;
uint nativeUavAddress109=(floatBitsToUint((r1).zzzz)).x;
if(nativeUavAddress109<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress109]=(r7).xyzw;
vec4 nativeValue110=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r4.w=nativeValue110.w;
uint nativeUavAddress111=(floatBitsToUint((r1).wwww)).x;
if(nativeUavAddress111<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress111]=(r4).xyzw;
}
return;
}

void main(){d2SourceCompute();}
