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
vec4 nativeValue5=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000005u,0x00000005u,0x00000005u,0x00000005u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).yyyy));r0.y=nativeValue5.y;
vec4 nativeValue6=sourceLoad_t0(floatBitsToUint((r0).yyyy)).xyzw;r1.xyzw=nativeValue6.xyzw;
vec4 nativeValue7=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r2.xyzw=nativeValue7.xyzw;
vec4 nativeValue8=sourceLoad_t0(floatBitsToUint((r2).xxxx)).xyzw;r3.xyzw=nativeValue8.xyzw;
vec4 nativeValue9=sourceLoad_t0(floatBitsToUint((r2).yyyy)).xyzw;r4.xyzw=nativeValue9.xyzw;
vec4 nativeValue10=sourceLoad_t0(floatBitsToUint((r2).zzzz)).zwxy;r5.xyw=nativeValue10.xyw;
vec4 nativeValue11=sourceLoad_t0(floatBitsToUint((r2).wwww)).zwxy;r2.xyzw=nativeValue11.xyzw;
vec4 nativeValue12=sourceSat((r5).xxyx);r6.xz=nativeValue12.xz;
vec4 nativeValue13=fma((r6).zzzx,uintBitsToFloat(uvec4(0xbfc00000u,0xbf2d02cdu,0x3f333334u,0x3f000000u)),uintBitsToFloat(uvec4(0x3f800000u,0x3f2d02cdu,0x3f000000u,0x3f000000u)));r7.xyzw=nativeValue13.xyzw;
vec4 nativeValue14=uintBitsToFloat(uvec4(greaterThanEqual((r6).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3ec962f1u,0x3f800000u))))*0xffffffffu);r0.yzw=nativeValue14.yzw;
vec4 nativeValue15=uintBitsToFloat((floatBitsToUint((r0).yyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r0.yzw=nativeValue15.yzw;
vec4 nativeValue16=((r0).zzwz)+((r0).yyzy);r0.yz=nativeValue16.yz;
vec4 nativeValue17=((r0).yyzy)+(uintBitsToFloat(uvec4(0x00000000u,0x358637bdu,0x358637bdu,0x00000000u)));r0.yz=nativeValue17.yz;
vec4 nativeValue18=((r0).yyzy)*(uintBitsToFloat(uvec4(0x00000000u,0x3f000000u,0x3f000000u,0x00000000u)));r0.yz=nativeValue18.yz;
vec4 nativeValue19=fract((r0).yyzy);r0.yz=nativeValue19.yz;
vec4 nativeValue20=((r7).xxyx)*((r0).yyzy);r0.yz=nativeValue20.yz;
vec4 nativeValue21=((r0).yyzy)+((r0).yyzy);r0.yz=nativeValue21.yz;
vec4 nativeValue22=sourceSat(((r0).zzzz)+((r0).yyyy));r0.y=nativeValue22.y;
vec4 nativeValue23=fma((r0).yyyy,uintBitsToFloat(uvec4(0x3f3851ecu,0x3f3851ecu,0x3f3851ecu,0x3f3851ecu)),uintBitsToFloat(uvec4(0x3da3d70au,0x3da3d70au,0x3da3d70au,0x3da3d70au)));r0.y=nativeValue23.y;
vec4 nativeValue24=sourceSat((r4).xxxx);r0.z=nativeValue24.z;
vec4 nativeValue25=fma((r0).zzzz,uintBitsToFloat(uvec4(0xbfc21084u,0xc4179155u,0x3eee4de4u,0x3e0924afu)),uintBitsToFloat(uvec4(0x3f042108u,0x41ff2ed0u,0x3d8a02b8u,0xbf91248du)));r8.xyzw=nativeValue25.xyzw;
vec4 nativeValue26=((r0).zzzz)*((r0).zzzz);r0.w=nativeValue26.w;
vec4 nativeValue27=((r0).wwww)*((r8).wwww);r7.x=nativeValue27.x;
vec4 nativeValue28=fma((r8).xxxx,(r0).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r7.y=nativeValue28.y;
vec4 nativeValue29=sourceMin((r7).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r7.y=nativeValue29.y;
vec4 nativeValue30=fma((r7).yyyy,uintBitsToFloat(uvec4(0x3f400000u,0x3f400000u,0x3f400000u,0x3f400000u)),uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)));r7.y=nativeValue30.y;
vec4 nativeValue31=((r0).yyyy)*((r7).yyyy);r9.z=nativeValue31.z;
vec4 nativeValue32=sourceSat(fma((r3).wwww,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)),uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0xbf000000u,0xbf000000u))));r0.y=nativeValue32.y;
vec4 nativeValue33=fma((r0).yyyy,uintBitsToFloat(uvec4(0x3f59999au,0x3f59999au,0x3f59999au,0x3f59999au)),uintBitsToFloat(uvec4(0x3e19999au,0x3e19999au,0x3e19999au,0x3e19999au)));r0.y=nativeValue33.y;
vec4 nativeValue34=((r0).yyyy)*((r7).zzzz);r9.w=nativeValue34.w;
vec4 nativeValue35=fma((r6).xxxx,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),uintBitsToFloat(uvec4(0xc0400000u,0xc0400000u,0xc0400000u,0xc0400000u)));r0.y=nativeValue35.y;
vec4 nativeValue36=((r6).xxxx)*((r6).xxxx);r7.y=nativeValue36.y;
vec4 nativeValue37=fma((r0).yyyy,(r7).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue37.y;
vec4 nativeValue38=sourceMax((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r0.y=nativeValue38.y;
vec4 nativeValue39=fma((r0).yyyy,uintBitsToFloat(uvec4(0x3d3851ecu,0x3d3851ecu,0x3d3851ecu,0x3d3851ecu)),uintBitsToFloat(uvec4(0x3ba3d70au,0x3ba3d70au,0x3ba3d70au,0x3ba3d70au)));r0.y=nativeValue39.y;
vec4 nativeValue40=sourceSat(fma((C_cb0[3]).yyyy,uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u))));r7.y=nativeValue40.y;
vec4 nativeValue41=fma((r7).yyyy,uintBitsToFloat(uvec4(0x3f19999au,0x3f19999au,0x3f19999au,0x3f19999au)),uintBitsToFloat(uvec4(0x3ecccccdu,0x3ecccccdu,0x3ecccccdu,0x3ecccccdu)));r7.y=nativeValue41.y;
vec4 nativeValue42=((r0).yyyy)*((r7).yyyy);r0.y=nativeValue42.y;
vec4 nativeValue43=fma((r0).zzzz,uintBitsToFloat(uvec4(0x405ddddfu,0xbfd3a733u,0x00000000u,0x423a96c1u)),uintBitsToFloat(uvec4(0x3f503697u,0x3f8f738eu,0x00000000u,0xc2e6e75bu)));r10.xyzw=nativeValue43.xyzw;
vec4 nativeValue44=fma((r8).yyzy,(r0).wwww,(r10).xxyx);r7.yz=nativeValue44.yz;
vec4 nativeValue45=uintBitsToFloat(uvec4(greaterThanEqual((r0).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x3d962f9du,0x3f800000u,0x00000000u))))*0xffffffffu);r8.xyz=nativeValue45.xyz;
vec4 nativeValue46=uintBitsToFloat((floatBitsToUint((r8).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r8.xyz=nativeValue46.xyz;
vec4 nativeValue47=((r8).yzyy)+((r8).xyxx);r8.xy=nativeValue47.xy;
vec4 nativeValue48=((r8).xyxx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x00000000u,0x00000000u)));r8.xy=nativeValue48.xy;
vec4 nativeValue49=((r8).xyxx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x00000000u,0x00000000u)));r8.xy=nativeValue49.xy;
vec4 nativeValue50=fract((r8).xyxx);r8.xy=nativeValue50.xy;
vec4 nativeValue51=((r7).yyzy)*((r8).xxyx);r7.yz=nativeValue51.yz;
vec4 nativeValue52=((r7).yyzy)+((r7).yyzy);r7.yz=nativeValue52.yz;
vec4 nativeValue53=sourceSat(((r7).zzzz)+((r7).yyyy));r7.y=nativeValue53.y;
vec4 nativeValue54=fma((r7).yyyy,uintBitsToFloat(uvec4(0x3f7fbe77u,0x3f7fbe77u,0x3f7fbe77u,0x3f7fbe77u)),uintBitsToFloat(uvec4(0x3a83126fu,0x3a83126fu,0x3a83126fu,0x3a83126fu)));r7.y=nativeValue54.y;
vec4 nativeValue55=((r0).yyyy)*((r7).yyyy);r8.x=nativeValue55.x;
vec4 nativeValue56=fma((r0).zzzz,uintBitsToFloat(uvec4(0x41da2e8cu,0x42b5ec95u,0x418ec8dcu,0x3c942f62u)),uintBitsToFloat(uvec4(0x00000000u,0xc1b1426au,0x3f7e27bfu,0x3e06f976u)));r11.xyzw=nativeValue56.xyzw;
vec4 nativeValue57=fma((r10).zzwz,(r0).wwww,(r11).xxyx);r7.yz=nativeValue57.yz;
vec4 nativeValue58=uintBitsToFloat(uvec4(greaterThanEqual((r0).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x3d163023u,0x3f266666u,0x3f800000u))))*0xffffffffu);r10.xyzw=nativeValue58.xyzw;
vec4 nativeValue59=uintBitsToFloat((floatBitsToUint((r10).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r10.xyzw=nativeValue59.xyzw;
vec4 nativeValue60=((r10).yzwy)+((r10).xyzx);r10.xyz=nativeValue60.xyz;
vec4 nativeValue61=((r10).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r10.xyz=nativeValue61.xyz;
vec4 nativeValue62=((r10).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r10.xyz=nativeValue62.xyz;
vec4 nativeValue63=fract((r10).xyzx);r10.xyz=nativeValue63.xyz;
vec4 nativeValue64=((r7).yyzy)*((r10).xxzx);r10.xz=nativeValue64.xz;
vec4 nativeValue65=((r10).xxyx)+((r10).xxyx);r7.yz=nativeValue65.yz;
vec4 nativeValue66=((r7).zzzz)+((r7).yyyy);r0.y=nativeValue66.y;
vec4 nativeValue67=sourceSat(fma((r10).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r0).yyyy));r0.y=nativeValue67.y;
vec4 nativeValue68=((r0).yyyy)*(uintBitsToFloat(uvec4(0x40400000u,0x40400000u,0x40400000u,0x40400000u)));r8.y=nativeValue68.y;
vec4 nativeValue69=fma((r0).zzzz,uintBitsToFloat(uvec4(0x00000000u,0xc09a60dfu,0xbeb6f805u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0x3f800000u,0x3e5470a8u,0x00000000u)));r7.yz=nativeValue69.yz;
vec4 nativeValue70=fma((r11).zzzw,(r0).wwww,(r7).yyyz);r0.yw=nativeValue70.yw;
vec4 nativeValue71=uintBitsToFloat(uvec4(greaterThanEqual((r0).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x3e8bf24eu,0x3f800000u,0x00000000u))))*0xffffffffu);r10.xyz=nativeValue71.xyz;
vec4 nativeValue72=uintBitsToFloat((floatBitsToUint((r10).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r10.xyz=nativeValue72.xyz;
vec4 nativeValue73=((r10).yyzy)+((r10).xxyx);r7.yz=nativeValue73.yz;
vec4 nativeValue74=((r7).yyzy)+(uintBitsToFloat(uvec4(0x00000000u,0x358637bdu,0x358637bdu,0x00000000u)));r7.yz=nativeValue74.yz;
vec4 nativeValue75=((r7).yyzy)*(uintBitsToFloat(uvec4(0x00000000u,0x3f000000u,0x3f000000u,0x00000000u)));r7.yz=nativeValue75.yz;
vec4 nativeValue76=fract((r7).yyzy);r7.yz=nativeValue76.yz;
vec4 nativeValue77=((r0).yyyw)*((r7).yyyz);r0.yw=nativeValue77.yw;
vec4 nativeValue78=((r0).yyyw)+((r0).yyyw);r0.yw=nativeValue78.yw;
vec4 nativeValue79=sourceSat(((r0).wwww)+((r0).yyyy));r0.y=nativeValue79.y;
vec4 nativeValue80=((r0).yyyy)+(uintBitsToFloat(uvec4(0x00000000u,0x80000000u,0x00000000u,0xbf000000u)));r0.yw=nativeValue80.yw;
vec4 nativeValue81=sourceSat(((r0).yyyw)+((r0).yyyw));r0.yw=nativeValue81.yw;
vec4 nativeValue82=((r0).yyyw)*(uintBitsToFloat(uvec4(0x00000000u,0x437a0000u,0x00000000u,0x437a0000u)));r0.yw=nativeValue82.yw;
vec4 nativeValue83=vec4(dot((uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x00000000u))).xy,((r0).ywyy).xy));r0.y=nativeValue83.y;
vec4 nativeValue84=sourceSat(((r1).wwww)*(uintBitsToFloat(uvec4(0x40400000u,0x40400000u,0x40400000u,0x40400000u))));r0.w=nativeValue84.w;
vec4 nativeValue85=fma((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0xbeb3e447u,0xc0167c89u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0x3fd9f22cu,0x3f800000u,0x00000000u)));r7.yz=nativeValue85.yz;
vec4 nativeValue86=((r0).wwww)*((r0).wwww);r0.w=nativeValue86.w;
vec4 nativeValue87=sourceSat(fma((r7).yyyy,(r0).wwww,(r7).zzzz));r0.w=nativeValue87.w;
vec4 nativeValue88=fma((r0).wwww,(r7).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.w=nativeValue88.w;
vec4 nativeValue89=((r0).wwww)*((r0).yyyy);r8.z=nativeValue89.z;
vec4 nativeValue90=sourceSat(fma((r0).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r7).xxxx));r0.y=nativeValue90.y;
vec4 nativeValue91=fma((r0).yyyy,uintBitsToFloat(uvec4(0x3d801366u,0x3c8cb07cu,0xbe7a0cf2u,0x00000000u)),uintBitsToFloat(uvec4(0x3e03c0c2u,0x3dd1a438u,0x3f26c41eu,0x00000000u)));r7.xyz=nativeValue91.xyz;
vec4 nativeValue92=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000009u,0x00000009u,0x00000009u,0x00000009u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).xxxx));r0.x=nativeValue92.x;
vec4 nativeValue93=uintBitsToFloat(uvec4(0x3eb33333u,0x3eb33333u,0x3eb33333u,0x3eb33333u));r6.w=nativeValue93.w;
vec4 nativeValue94=(C_cb0[4]).xxxx;r6.y=nativeValue94.y;
uint nativeUavAddress95=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress95<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress95]=(r6).wwxy;
vec4 nativeValue96=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r10.xyzw=nativeValue96.xyzw;
uint nativeUavAddress97=(floatBitsToUint((r10).xxxx)).x;
if(nativeUavAddress97<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress97]=(r1).xyzw;
uint nativeUavAddress98=(floatBitsToUint((r10).yyyy)).x;
if(nativeUavAddress98<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress98]=(r3).xyzw;
vec4 nativeValue99=(r4).xxxx;r7.w=nativeValue99.w;
uint nativeUavAddress100=(floatBitsToUint((r10).zzzz)).x;
if(nativeUavAddress100<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress100]=(r7).xyzw;
vec4 nativeValue101=(r4).yyyz;r6.zw=nativeValue101.zw;
uint nativeUavAddress102=(floatBitsToUint((r10).wwww)).x;
if(nativeUavAddress102<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress102]=(r6).xyzw;
vec4 nativeValue103=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000005u,0x00000006u,0x00000007u,0x00000008u)))));r1.xyzw=nativeValue103.xyzw;
vec4 nativeValue104=(r4).wwww;r9.x=nativeValue104.x;
vec4 nativeValue105=(r6).xxxx;r9.y=nativeValue105.y;
uint nativeUavAddress106=(floatBitsToUint((r1).xxxx)).x;
if(nativeUavAddress106<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress106]=(r9).xyzw;
vec4 nativeValue107=(r5).wwww;r8.w=nativeValue107.w;
uint nativeUavAddress108=(floatBitsToUint((r1).yyyy)).x;
if(nativeUavAddress108<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress108]=(r8).xyzw;
vec4 nativeValue109=(r2).zzzw;r5.zw=nativeValue109.zw;
uint nativeUavAddress110=(floatBitsToUint((r1).zzzz)).x;
if(nativeUavAddress110<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress110]=(r5).xyzw;
vec4 nativeValue111=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.zw=nativeValue111.zw;
uint nativeUavAddress112=(floatBitsToUint((r1).wwww)).x;
if(nativeUavAddress112<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress112]=(r2).xyzw;
}
return;
}

void main(){d2SourceCompute();}
