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
vec4 r0,r1,r2,r3,r4,r5,r6,r7,r8,r9,r10,r11,r12,r13;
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
vec4 nativeValue9=sourceLoad_t0(floatBitsToUint((r2).yyyy)).zxyw;r0.yz=nativeValue9.yz;
vec4 nativeValue10=sourceLoad_t0(floatBitsToUint((r2).zzzz)).xyzw;r4.xyzw=nativeValue10.xyzw;
vec4 nativeValue11=sourceLoad_t0(floatBitsToUint((r2).wwww)).yzwx;r2.w=nativeValue11.w;
vec4 nativeValue12=sourceSat((r4).yzwy);r5.xyz=nativeValue12.xyz;
vec4 nativeValue13=((r5).zzzz)*(uintBitsToFloat(uvec4(0x49742400u,0x49742400u,0x49742400u,0x49742400u)));r0.w=nativeValue13.w;
vec4 nativeValue14=fma((r5).xxxx,uintBitsToFloat(uvec4(0x3f4149e9u,0x488e27c2u,0x3f27d75eu,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0xc80d350du,0x3eb05144u,0x00000000u)));r6.xyz=nativeValue14.xyz;
vec4 nativeValue15=uintBitsToFloat(uvec4(greaterThanEqual((r5).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x3efe4b23u,0x3efe4b45u,0x3f800000u))))*0xffffffffu);r7.xyzw=nativeValue15.xyzw;
vec4 nativeValue16=uintBitsToFloat((floatBitsToUint((r7).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r7.xyzw=nativeValue16.xyzw;
vec4 nativeValue17=((r7).yzwy)+((r7).xyzx);r7.xyz=nativeValue17.xyz;
vec4 nativeValue18=((r7).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r7.xyz=nativeValue18.xyz;
vec4 nativeValue19=((r7).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r7.xyz=nativeValue19.xyz;
vec4 nativeValue20=fract((r7).xyzx);r7.xyz=nativeValue20.xyz;
vec4 nativeValue21=((r6).xyzx)*((r7).xyzx);r6.xyz=nativeValue21.xyz;
vec4 nativeValue22=((r6).xyxx)*(uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x00000000u,0x00000000u)));r6.xy=nativeValue22.xy;
vec4 nativeValue23=((r6).yyyy)+((r6).xxxx);r5.w=nativeValue23.w;
vec4 nativeValue24=fma((r6).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r5).wwww);r5.w=nativeValue24.w;
vec4 nativeValue25=sourceSat(fma((r7).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r5).wwww));r5.w=nativeValue25.w;
vec4 nativeValue26=fma((r5).wwww,uintBitsToFloat(uvec4(0x3eb851ecu,0x3eb851ecu,0x3eb851ecu,0x3eb851ecu)),uintBitsToFloat(uvec4(0x3ee147aeu,0x3ee147aeu,0x3ee147aeu,0x3ee147aeu)));r6.w=nativeValue26.w;
vec4 nativeValue27=fma((r5).yyyy,uintBitsToFloat(uvec4(0x3f11eb85u,0x48d4073bu,0x3f0cccdeu,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0xc8540729u,0x3ee66645u,0x00000000u)));r7.xyz=nativeValue27.xyz;
vec4 nativeValue28=uintBitsToFloat(uvec4(greaterThanEqual((r5).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3f000000u,0x3f000011u,0x3f800000u))))*0xffffffffu);r8.xyzw=nativeValue28.xyzw;
vec4 nativeValue29=uintBitsToFloat((floatBitsToUint((r8).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r8.xyzw=nativeValue29.xyzw;
vec4 nativeValue30=((r8).yzwy)+((r8).xyzx);r8.xyz=nativeValue30.xyz;
vec4 nativeValue31=((r8).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r8.xyz=nativeValue31.xyz;
vec4 nativeValue32=((r8).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r8.xyz=nativeValue32.xyz;
vec4 nativeValue33=fract((r8).xyzx);r8.xyz=nativeValue33.xyz;
vec4 nativeValue34=((r7).xyzx)*((r8).xyzx);r7.xyz=nativeValue34.xyz;
vec4 nativeValue35=((r7).xxxy)*(uintBitsToFloat(uvec4(0x00000000u,0x40000000u,0x00000000u,0x40000000u)));r5.yw=nativeValue35.yw;
vec4 nativeValue36=((r5).wwww)+((r5).yyyy);r5.y=nativeValue36.y;
vec4 nativeValue37=fma((r7).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r5).yyyy);r5.y=nativeValue37.y;
vec4 nativeValue38=sourceSat(fma((r8).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r5).yyyy));r5.y=nativeValue38.y;
vec4 nativeValue39=fma((r5).yyyy,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r7.w=nativeValue39.w;
vec4 nativeValue40=fma((r5).xxxx,uintBitsToFloat(uvec4(0x3f1c28f6u,0x48afe317u,0x3f28f5d3u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0xc82fe303u,0x3eae1459u,0x00000000u)));r8.xyz=nativeValue40.xyz;
vec4 nativeValue41=uintBitsToFloat(uvec4(greaterThanEqual((r5).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x3f000000u,0x3f000011u,0x3f800000u))))*0xffffffffu);r9.xyzw=nativeValue41.xyzw;
vec4 nativeValue42=uintBitsToFloat((floatBitsToUint((r9).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r9.xyzw=nativeValue42.xyzw;
vec4 nativeValue43=((r9).yzwy)+((r9).xyzx);r9.xyz=nativeValue43.xyz;
vec4 nativeValue44=((r9).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r9.xyz=nativeValue44.xyz;
vec4 nativeValue45=((r9).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r9.xyz=nativeValue45.xyz;
vec4 nativeValue46=fract((r9).xyzx);r9.xyz=nativeValue46.xyz;
vec4 nativeValue47=((r8).xyzx)*((r9).xyzx);r8.xyz=nativeValue47.xyz;
vec4 nativeValue48=((r8).xxxy)*(uintBitsToFloat(uvec4(0x00000000u,0x40000000u,0x00000000u,0x40000000u)));r5.yw=nativeValue48.yw;
vec4 nativeValue49=((r5).wwww)+((r5).yyyy);r5.y=nativeValue49.y;
vec4 nativeValue50=fma((r8).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r5).yyyy);r5.y=nativeValue50.y;
vec4 nativeValue51=sourceSat(fma((r9).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r5).yyyy));r5.y=nativeValue51.y;
vec4 nativeValue52=fma((r5).yyyy,uintBitsToFloat(uvec4(0x3dcccccdu,0x3dcccccdu,0x3dcccccdu,0x3dcccccdu)),uintBitsToFloat(uvec4(0x3df5c28fu,0x3df5c28fu,0x3df5c28fu,0x3df5c28fu)));r8.z=nativeValue52.z;
vec4 nativeValue53=fma((r5).xxxx,uintBitsToFloat(uvec4(0x3ef9d4d8u,0x40100000u,0x3f0e38ebu,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0xbef9999au,0x3ee38e2au,0x00000000u)));r9.xyz=nativeValue53.xyz;
vec4 nativeValue54=uintBitsToFloat(uvec4(greaterThanEqual((r5).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x3e8da74cu,0x3f0ccccdu,0x3f800000u))))*0xffffffffu);r10.xyzw=nativeValue54.xyzw;
vec4 nativeValue55=uintBitsToFloat((floatBitsToUint((r10).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r10.xyzw=nativeValue55.xyzw;
vec4 nativeValue56=((r10).yzwy)+((r10).xyzx);r10.xyz=nativeValue56.xyz;
vec4 nativeValue57=((r10).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r10.xyz=nativeValue57.xyz;
vec4 nativeValue58=((r10).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r10.xyz=nativeValue58.xyz;
vec4 nativeValue59=fract((r10).xyzx);r10.xyz=nativeValue59.xyz;
vec4 nativeValue60=((r9).xyzx)*((r10).xyzx);r9.xyz=nativeValue60.xyz;
vec4 nativeValue61=((r9).xxxy)*(uintBitsToFloat(uvec4(0x00000000u,0x40000000u,0x00000000u,0x40000000u)));r5.yw=nativeValue61.yw;
vec4 nativeValue62=((r5).wwww)+((r5).yyyy);r5.y=nativeValue62.y;
vec4 nativeValue63=fma((r9).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r5).yyyy);r5.y=nativeValue63.y;
vec4 nativeValue64=sourceSat(fma((r10).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r5).yyyy));r5.y=nativeValue64.y;
vec4 nativeValue65=fma((r5).yyyy,uintBitsToFloat(uvec4(0x3e21cac0u,0x3e21cac0u,0x3e21cac0u,0x3e21cac0u)),uintBitsToFloat(uvec4(0x3d978d50u,0x3d978d50u,0x3d978d50u,0x3d978d50u)));r8.w=nativeValue65.w;
vec4 nativeValue66=sourceSat((r1).wwww);r5.y=nativeValue66.y;
vec4 nativeValue67=fma((r5).yyyy,uintBitsToFloat(uvec4(0x3f454d1fu,0x43ae8b93u,0x3f1b20dau,0x00000000u)),uintBitsToFloat(uvec4(0xbff6a68fu,0xc2bb66a4u,0x3ed6fc9cu,0x00000000u)));r9.xyz=nativeValue67.xyz;
vec4 nativeValue68=((r5).yyyy)*((r5).yyyy);r5.w=nativeValue68.w;
vec4 nativeValue69=((r5).wwww)*((r9).xxxx);r9.x=nativeValue69.x;
vec4 nativeValue70=sourceSat(fma((r5).yyyy,uintBitsToFloat(uvec4(0x400a0000u,0x400a0000u,0x400a0000u,0x400a0000u)),(r9).xxxx));r9.x=nativeValue70.x;
vec4 nativeValue71=fma((r9).xxxx,uintBitsToFloat(uvec4(0xbf000000u,0x3e4cccd0u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x3fc00000u,0x3f800000u,0x3f800000u,0x00000000u)));r10.xyz=nativeValue71.xyz;
vec4 nativeValue72=uintBitsToFloat(uvec4(greaterThanEqual((r5).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x358637bdu,0x3efc9625u,0x3f800000u))))*0xffffffffu);r11.xyzw=nativeValue72.xyzw;
vec4 nativeValue73=uintBitsToFloat((floatBitsToUint((r11).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r11.xyzw=nativeValue73.xyzw;
vec4 nativeValue74=((r11).yzwy)+((r11).xyzx);r11.xyz=nativeValue74.xyz;
vec4 nativeValue75=((r11).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r11.xyz=nativeValue75.xyz;
vec4 nativeValue76=((r11).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r11.xyz=nativeValue76.xyz;
vec4 nativeValue77=fract((r11).xyzx);r11.xyz=nativeValue77.xyz;
vec4 nativeValue78=((r0).wwww)*((r11).xxxx);r11.x=nativeValue78.x;
vec4 nativeValue79=((r11).xxxy)*(uintBitsToFloat(uvec4(0x40000000u,0x00000000u,0x00000000u,0x40000000u)));r9.xw=nativeValue79.xw;
vec4 nativeValue80=((r9).wwww)+((r9).xxxx);r0.w=nativeValue80.w;
vec4 nativeValue81=fma((r11).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r0).wwww);r0.w=nativeValue81.w;
vec4 nativeValue82=fma((r11).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r0).wwww);r0.w=nativeValue82.w;
vec4 nativeValue83=sourceMin((r0).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.w=nativeValue83.w;
vec4 nativeValue84=fma((r0).wwww,uintBitsToFloat(uvec4(0xbdccccceu,0xbdccccceu,0xbdccccceu,0xbdccccceu)),uintBitsToFloat(uvec4(0x3e99999au,0x3e99999au,0x3e99999au,0x3e99999au)));r11.x=nativeValue84.x;
vec4 nativeValue85=((r5).yyyy)*(uintBitsToFloat(uvec4(0x40200000u,0x40200000u,0x40200000u,0x40200000u)));r0.w=nativeValue85.w;
vec4 nativeValue86=fma((r5).yyyy,uintBitsToFloat(uvec4(0x00000000u,0xbc2e5ffau,0x3f000000u,0x00000000u)),uintBitsToFloat(uvec4(0x3f800000u,0xbc7969e4u,0xc0000000u,0x00000000u)));r12.xyz=nativeValue86.xyz;
vec4 nativeValue87=fma((r9).yzyy,(r5).wwww,(r12).xyxx);r9.xy=nativeValue87.xy;
vec4 nativeValue88=uintBitsToFloat(uvec4(greaterThanEqual((r5).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3e3851ecu,0x00000000u,0x3f800000u))))*0xffffffffu);r12.xyw=nativeValue88.xyw;
vec4 nativeValue89=uintBitsToFloat((floatBitsToUint((r12).xyxw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x3f800000u)))));r12.xyw=nativeValue89.xyw;
vec4 nativeValue90=((r12).ywwy)+((r12).xywx);r13.xyz=nativeValue90.xyz;
vec4 nativeValue91=((r13).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r13.xyz=nativeValue91.xyz;
vec4 nativeValue92=((r13).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r13.xyz=nativeValue92.xyz;
vec4 nativeValue93=fract((r13).xyzx);r13.xyz=nativeValue93.xyz;
vec4 nativeValue94=((r9).xxyx)*((r13).xxyx);r5.yz=nativeValue94.yz;
vec4 nativeValue95=((r5).yyzy)*(uintBitsToFloat(uvec4(0x00000000u,0x40000000u,0x40000000u,0x00000000u)));r5.yz=nativeValue95.yz;
vec4 nativeValue96=((r5).zzzz)+((r5).yyyy);r5.y=nativeValue96.y;
vec4 nativeValue97=fma((r13).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r5).yyyy);r5.y=nativeValue97.y;
vec4 nativeValue98=sourceSat(fma((r12).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r5).yyyy));r5.y=nativeValue98.y;
vec4 nativeValue99=fma((r5).yyyy,uintBitsToFloat(uvec4(0xbef33332u,0xbef33332u,0xbef33332u,0xbef33332u)),uintBitsToFloat(uvec4(0xbd4ccccdu,0xbd4ccccdu,0xbd4ccccdu,0xbd4ccccdu)));r11.y=nativeValue99.y;
vec4 nativeValue100=fma((r5).xxxx,uintBitsToFloat(uvec4(0x3ea1fa33u,0xc2c6259cu,0x00000000u,0xc37b6524u)),uintBitsToFloat(uvec4(0x3d94c87au,0x438a1430u,0x00000000u,0x42969f24u)));r9.xyzw=nativeValue100.xyzw;
vec4 nativeValue101=((r5).xxxx)*((r5).xxxx);r5.y=nativeValue101.y;
vec4 nativeValue102=fma((r9).xxyx,(r5).yyyy,(r9).zzwz);r5.yz=nativeValue102.yz;
vec4 nativeValue103=uintBitsToFloat(uvec4(greaterThanEqual((r5).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x3f4e81bau,0x3f800000u,0x00000000u))))*0xffffffffu);r9.xyz=nativeValue103.xyz;
vec4 nativeValue104=uintBitsToFloat((floatBitsToUint((r9).xyxz))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x3f800000u)))));r9.xyw=nativeValue104.xyw;
vec4 nativeValue105=((r9).ywwy)+((r9).xywx);r9.xyz=nativeValue105.xyz;
vec4 nativeValue106=((r9).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r9.xyz=nativeValue106.xyz;
vec4 nativeValue107=((r9).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r9.xyz=nativeValue107.xyz;
vec4 nativeValue108=fract((r9).xyzx);r9.xyz=nativeValue108.xyz;
vec4 nativeValue109=((r5).yzyy)*((r9).xyxx);r5.xy=nativeValue109.xy;
vec4 nativeValue110=((r5).xyxx)*(uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x00000000u,0x00000000u)));r5.xy=nativeValue110.xy;
vec4 nativeValue111=((r5).yyyy)+((r5).xxxx);r5.x=nativeValue111.x;
vec4 nativeValue112=fma((r9).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r5).xxxx);r5.x=nativeValue112.x;
vec4 nativeValue113=sourceSat(fma((r9).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r5).xxxx));r5.x=nativeValue113.x;
vec4 nativeValue114=fma((r5).xxxx,uintBitsToFloat(uvec4(0x437a0000u,0x437a0000u,0x437a0000u,0x437a0000u)),uintBitsToFloat(uvec4(0x437a0000u,0x437a0000u,0x437a0000u,0x437a0000u)));r11.z=nativeValue114.z;
vec4 nativeValue115=sourceSat(fma((r12).zzzz,(r5).wwww,(r0).wwww));r0.w=nativeValue115.w;
vec4 nativeValue116=fma((r0).wwww,uintBitsToFloat(uvec4(0xbea58c8eu,0xbe61a9b8u,0xbd7b9becu,0x00000000u)),uintBitsToFloat(uvec4(0x3f800000u,0x3e93cf70u,0x3d9633ceu,0x00000000u)));r5.xyz=nativeValue116.xyz;
vec4 nativeValue117=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x0000000au,0x0000000au,0x0000000au,0x0000000au)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).xxxx));r0.x=nativeValue117.x;
vec4 nativeValue118=uintBitsToFloat(uvec4(0x3f000000u,0x3f800000u,0x00000000u,0x00000000u));r6.xy=nativeValue118.xy;
vec4 nativeValue119=(C_cb0[2]).wwww;r6.z=nativeValue119.z;
uint nativeUavAddress120=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress120<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress120]=(r6).xyzw;
vec4 nativeValue121=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r9.xyzw=nativeValue121.xyzw;
vec4 nativeValue122=uintBitsToFloat(uvec4(0x3f800000u,0x40000000u,0x00000000u,0x00000000u));r7.xy=nativeValue122.xy;
vec4 nativeValue123=(C_cb0[3]).xxxx;r7.z=nativeValue123.z;
uint nativeUavAddress124=(floatBitsToUint((r9).xxxx)).x;
if(nativeUavAddress124<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress124]=(r7).xyzw;
uint nativeUavAddress125=(floatBitsToUint((r9).yyyy)).x;
if(nativeUavAddress125<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress125]=(r1).xyzw;
uint nativeUavAddress126=(floatBitsToUint((r9).zzzz)).x;
if(nativeUavAddress126<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress126]=(r3).xyzw;
vec4 nativeValue127=(r0).yyyy;r10.w=nativeValue127.w;
uint nativeUavAddress128=(floatBitsToUint((r9).wwww)).x;
if(nativeUavAddress128<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress128]=(r10).xyzw;
vec4 nativeValue129=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000005u,0x00000006u,0x00000007u,0x00000008u)))));r1.xyzw=nativeValue129.xyzw;
vec4 nativeValue130=(r0).zzzz;r5.w=nativeValue130.w;
uint nativeUavAddress131=(floatBitsToUint((r1).xxxx)).x;
if(nativeUavAddress131<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress131]=(r5).xyzw;
vec4 nativeValue132=(r6).zwzz;r7.xy=nativeValue132.xy;
uint nativeUavAddress133=(floatBitsToUint((r1).yyyy)).x;
if(nativeUavAddress133<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress133]=(r7).xyzw;
vec4 nativeValue134=(r7).ywyy;r8.xy=nativeValue134.xy;
uint nativeUavAddress135=(floatBitsToUint((r1).zzzz)).x;
if(nativeUavAddress135<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress135]=(r8).xyzw;
vec4 nativeValue136=(r4).xxxx;r11.w=nativeValue136.w;
uint nativeUavAddress137=(floatBitsToUint((r1).wwww)).x;
if(nativeUavAddress137<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress137]=(r11).xyzw;
vec4 nativeValue138=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000009u,0x00000009u,0x00000009u,0x00000009u)))));r0.y=nativeValue138.y;
vec4 nativeValue139=(r4).yzwy;r2.xyz=nativeValue139.xyz;
uint nativeUavAddress140=(floatBitsToUint((r0).yyyy)).x;
if(nativeUavAddress140<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress140]=(r2).xyzw;
}
return;
}

void main(){d2SourceCompute();}
