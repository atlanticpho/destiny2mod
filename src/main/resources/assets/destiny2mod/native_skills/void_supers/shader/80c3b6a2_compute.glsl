#version 430
layout(local_size_x=64,local_size_y=1,local_size_z=1)in;
uniform vec4 C_cb0[202];
uniform vec4 C_cb9[32];
uniform vec4 C_cb10[4];
layout(std430,binding=0)writeonly buffer OriginalUav_u0{vec4 nativeU_u0[];};
uniform sampler3D C_t1_s1;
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
vec4 nativeValue0=(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)))+((C_cb0[89]).xxxx);r0.x=nativeValue0.x;
vec4 nativeValue1=uintBitsToFloat(sourceFtou((r0).xxxx));r0.x=nativeValue1.x;
vec4 nativeValue2=uintBitsToFloat(uvec4(lessThan(floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx),floatBitsToUint((r0).xxxx)))*0xffffffffu);r0.x=nativeValue2.x;
if(floatBitsToUint((r0).xxxx).x!=0u){
vec4 nativeValue3=uintBitsToFloat(sourceFtou((C_cb0[91]).xxxx));r0.x=nativeValue3.x;
vec4 nativeValue4=uintBitsToFloat(sourceFtou((C_cb0[90]).xxxx));r0.y=nativeValue4.y;
vec4 nativeValue5=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000005u,0x00000005u,0x00000005u,0x00000005u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).yyyy));r0.y=nativeValue5.y;
vec4 nativeValue6=sourceLoad_t0(floatBitsToUint((r0).yyyy)).xyzw;r1.xyzw=nativeValue6.xyzw;
vec4 nativeValue7=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r2.xyzw=nativeValue7.xyzw;
vec4 nativeValue8=sourceLoad_t0(floatBitsToUint((r2).xxxx)).xyzw;r3.xyzw=nativeValue8.xyzw;
vec4 nativeValue9=sourceLoad_t0(floatBitsToUint((r2).yyyy)).xyzw;r4.xyzw=nativeValue9.xyzw;
vec4 nativeValue10=sourceLoad_t0(floatBitsToUint((r2).zzzz)).xyzw;r5.xyzw=nativeValue10.xyzw;
vec4 nativeValue11=sourceLoad_t0(floatBitsToUint((r2).wwww)).xyzw;r2.xyz=nativeValue11.xyz;
vec4 nativeValue12=((C_cb0[22]).xxxx)/((r5).wwww);r0.y=nativeValue12.y;
vec4 nativeValue13=sourceSat((r2).xxxy);r0.zw=nativeValue13.zw;
vec4 nativeValue14=fma((r1).wwww,uintBitsToFloat(uvec4(0x40828f5cu,0x3f828f5cu,0x3f0f044au,0x3e9ed77fu)),uintBitsToFloat(uvec4(0x3f6b851fu,0x3ea8f5c3u,0x3e851eb8u,0x3f0a3d71u)));r6.xyzw=nativeValue14.xyzw;
vec4 nativeValue15=fma((r1).wwww,uintBitsToFloat(uvec4(0x3fea3d71u,0x4045c28fu,0x3ec7ae14u,0x3f5eb852u)),uintBitsToFloat(uvec4(0x3df5c28fu,0x3ebd70a4u,0x3e23d70au,0x3f4a3d71u)));r7.xyzw=nativeValue15.xyzw;
vec4 nativeValue16=roundEven((r6).xyzw);r8.xyzw=nativeValue16.xyzw;
vec4 nativeValue17=((r6).xyzw)+(-((r8).xyzw));r6.xyzw=nativeValue17.xyzw;
vec4 nativeValue18=fma(abs((r6).xyzw),uintBitsToFloat(uvec4(0xc1800000u,0xc1800000u,0xc1800000u,0xc1800000u)),uintBitsToFloat(uvec4(0x41000000u,0x41000000u,0x41000000u,0x41000000u)));r8.xyzw=nativeValue18.xyzw;
vec4 nativeValue19=((r6).xyzw)*((r8).xyzw);r6.xyzw=nativeValue19.xyzw;
vec4 nativeValue20=roundEven((r7).xyzw);r8.xyzw=nativeValue20.xyzw;
vec4 nativeValue21=((r7).xyzw)+(-((r8).xyzw));r7.xyzw=nativeValue21.xyzw;
vec4 nativeValue22=fma(abs((r7).xyzw),uintBitsToFloat(uvec4(0xc1800000u,0xc1800000u,0xc1800000u,0xc1800000u)),uintBitsToFloat(uvec4(0x41000000u,0x41000000u,0x41000000u,0x41000000u)));r8.xyzw=nativeValue22.xyzw;
vec4 nativeValue23=((r7).xyzw)*((r8).xyzw);r7.xyzw=nativeValue23.xyzw;
vec4 nativeValue24=((r7).xyzw)*(uintBitsToFloat(uvec4(0x3ca3d70au,0x3ca3d70au,0x3e8f5c29u,0x3e8f5c29u)));r7.xyzw=nativeValue24.xyzw;
vec4 nativeValue25=vec4(dot(((r6).xyzw).xyzw,((r7).xyzw).xyzw));r6.x=nativeValue25.x;
vec4 nativeValue26=sourceSat(((r6).xxxx)+(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u))));r6.x=nativeValue26.x;
vec4 nativeValue27=fma((r6).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0xbf800000u,0x3f800000u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0x3f800000u,0x00000000u,0x00000000u)));r6.xyz=nativeValue27.xyz;
vec4 nativeValue28=fma((r1).wwww,uintBitsToFloat(uvec4(0x3f828f5cu,0x3e828f5cu,0x3e0f044au,0x3d9ed77fu)),uintBitsToFloat(uvec4(0x3f6b851fu,0x3ea8f5c3u,0x3e851eb8u,0x3f0a3d71u)));r7.xyzw=nativeValue28.xyzw;
vec4 nativeValue29=fma((r1).wwww,uintBitsToFloat(uvec4(0x3eea3d71u,0x3f45c28fu,0x3dc7ae14u,0x3e5eb852u)),uintBitsToFloat(uvec4(0x3df5c28fu,0x3ebd70a4u,0x3e23d70au,0x3f4a3d71u)));r8.xyzw=nativeValue29.xyzw;
vec4 nativeValue30=roundEven((r7).xyzw);r9.xyzw=nativeValue30.xyzw;
vec4 nativeValue31=((r7).xyzw)+(-((r9).xyzw));r7.xyzw=nativeValue31.xyzw;
vec4 nativeValue32=fma(abs((r7).xyzw),uintBitsToFloat(uvec4(0xc1800000u,0xc1800000u,0xc1800000u,0xc1800000u)),uintBitsToFloat(uvec4(0x41000000u,0x41000000u,0x41000000u,0x41000000u)));r9.xyzw=nativeValue32.xyzw;
vec4 nativeValue33=((r7).xyzw)*((r9).xyzw);r7.xyzw=nativeValue33.xyzw;
vec4 nativeValue34=roundEven((r8).xyzw);r9.xyzw=nativeValue34.xyzw;
vec4 nativeValue35=((r8).xyzw)+(-((r9).xyzw));r8.xyzw=nativeValue35.xyzw;
vec4 nativeValue36=fma(abs((r8).xyzw),uintBitsToFloat(uvec4(0xc1800000u,0xc1800000u,0xc1800000u,0xc1800000u)),uintBitsToFloat(uvec4(0x41000000u,0x41000000u,0x41000000u,0x41000000u)));r9.xyzw=nativeValue36.xyzw;
vec4 nativeValue37=((r8).xyzw)*((r9).xyzw);r8.xyzw=nativeValue37.xyzw;
vec4 nativeValue38=((r8).xyzw)*(uintBitsToFloat(uvec4(0x3ca3d70au,0x3ca3d70au,0x3e8f5c29u,0x3e8f5c29u)));r8.xyzw=nativeValue38.xyzw;
vec4 nativeValue39=vec4(dot(((r7).xyzw).xyzw,((r8).xyzw).xyzw));r6.w=nativeValue39.w;
vec4 nativeValue40=sourceSat(((r6).wwww)+(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u))));r6.w=nativeValue40.w;
vec4 nativeValue41=fma((r6).wwww,uintBitsToFloat(uvec4(0x3f800000u,0xbf800000u,0x3f800000u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0x3f800000u,0x00000000u,0x00000000u)));r7.xyz=nativeValue41.xyz;
vec4 nativeValue42=(uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)))+((C_cb10[3]).xxxx);r6.w=nativeValue42.w;
vec4 nativeValue43=intBitsToFloat(sourceFtoi((r6).wwww));r6.w=nativeValue43.w;
vec4 nativeValue44=(uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)))+((C_cb10[2]).xxxx);r7.w=nativeValue44.w;
vec4 nativeValue45=intBitsToFloat(sourceFtoi((r7).wwww));r7.w=nativeValue45.w;
vec4 nativeValue46=fma((r0).zzzz,uintBitsToFloat(uvec4(0xbe800000u,0x4970f0f1u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0xbe800000u,0xc8f0f0f1u,0x00000000u,0x00000000u)));r8.xy=nativeValue46.xy;
vec4 nativeValue47=uintBitsToFloat(uvec4(greaterThanEqual((r0).zzzz,uintBitsToFloat(uvec4(0x3f000000u,0x3f000011u,0x3f800000u,0x00000000u))))*0xffffffffu);r9.xyz=nativeValue47.xyz;
vec4 nativeValue48=uintBitsToFloat((floatBitsToUint((r9).xyxz))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x3f800000u)))));r9.xyw=nativeValue48.xyw;
vec4 nativeValue49=((r9).yyyw)+((r9).xxxy);r8.zw=nativeValue49.zw;
vec4 nativeValue50=((r8).zzzw)+(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x358637bdu,0x358637bdu)));r8.zw=nativeValue50.zw;
vec4 nativeValue51=((r8).zzzw)*(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f000000u,0x3f000000u)));r8.zw=nativeValue51.zw;
vec4 nativeValue52=fract((r8).zzwz);r9.yz=nativeValue52.yz;
vec4 nativeValue53=((r8).yyyy)*((r9).yyyy);r9.x=nativeValue53.x;
vec4 nativeValue54=((r9).xxzx)*(uintBitsToFloat(uvec4(0x00000000u,0x40000000u,0x40000000u,0x00000000u)));r8.yz=nativeValue54.yz;
vec4 nativeValue55=((r8).zzzz)+((r8).yyyy);r0.z=nativeValue55.z;
vec4 nativeValue56=sourceSat(fma((r9).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r0).zzzz));r0.z=nativeValue56.z;
vec4 nativeValue57=fma((r0).zzzz,uintBitsToFloat(uvec4(0x3f4ccccdu,0x3f4ccccdu,0x3f4ccccdu,0x3f4ccccdu)),uintBitsToFloat(uvec4(0x3e4ccccdu,0x3e4ccccdu,0x3e4ccccdu,0x3e4ccccdu)));r0.z=nativeValue57.z;
vec4 nativeValue58=(-((C_cb9[int(floatBitsToInt(r6).w)+0]).xxyz))+((C_cb9[int(floatBitsToInt(r7).w)+0]).xxyz);r8.yzw=nativeValue58.yzw;
vec4 nativeValue59=fma((r0).zzzz,(r8).yyzw,(C_cb9[int(floatBitsToInt(r6).w)+0]).xxyz);r8.yzw=nativeValue59.yzw;
vec4 nativeValue60=fma((r0).wwww,uintBitsToFloat(uvec4(0x3f42dd9cu,0x3fe45d18u,0x3f069069u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0xbee9ee03u,0x3ef2df2fu,0x00000000u)));r9.xyz=nativeValue60.xyz;
vec4 nativeValue61=uintBitsToFloat(uvec4(greaterThanEqual((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x3ee4b189u,0x3f3d70a4u,0x3f800000u))))*0xffffffffu);r10.xyzw=nativeValue61.xyzw;
vec4 nativeValue62=uintBitsToFloat((floatBitsToUint((r10).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r10.xyzw=nativeValue62.xyzw;
vec4 nativeValue63=((r10).yzwy)+((r10).xyzx);r10.xyz=nativeValue63.xyz;
vec4 nativeValue64=((r10).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r10.xyz=nativeValue64.xyz;
vec4 nativeValue65=((r10).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r10.xyz=nativeValue65.xyz;
vec4 nativeValue66=fract((r10).xyzx);r10.xyz=nativeValue66.xyz;
vec4 nativeValue67=((r9).xyzx)*((r10).xyzx);r9.xyz=nativeValue67.xyz;
vec4 nativeValue68=((r9).xxxy)*(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x40000000u,0x40000000u)));r0.zw=nativeValue68.zw;
vec4 nativeValue69=((r0).wwww)+((r0).zzzz);r0.z=nativeValue69.z;
vec4 nativeValue70=fma((r9).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r0).zzzz);r0.z=nativeValue70.z;
vec4 nativeValue71=sourceSat(fma((r10).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r0).zzzz));r0.z=nativeValue71.z;
vec4 nativeValue72=fma((r0).zzzz,uintBitsToFloat(uvec4(0x41700000u,0x41700000u,0x41700000u,0x41700000u)),uintBitsToFloat(uvec4(0x41200000u,0x41200000u,0x41200000u,0x41200000u)));r0.z=nativeValue72.z;
vec4 nativeValue73=sourceSat((C_cb0[2]).zzzz);r0.w=nativeValue73.w;
vec4 nativeValue74=fma((r0).wwww,uintBitsToFloat(uvec4(0xc198c7a5u,0x411af18du,0x00000000u,0x41858047u)),uintBitsToFloat(uvec4(0x4114af5cu,0xc1b6e734u,0x00000000u,0xc0208ec1u)));r9.xyzw=nativeValue74.xyzw;
vec4 nativeValue75=((r0).wwww)*((r0).wwww);r6.w=nativeValue75.w;
vec4 nativeValue76=fma((r9).xyxx,(r6).wwww,(r9).zwzz);r9.xy=nativeValue76.xy;
vec4 nativeValue77=uintBitsToFloat(uvec4(greaterThanEqual((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x3e6eeed9u,0x3f800000u,0x00000000u))))*0xffffffffu);r10.xyz=nativeValue77.xyz;
vec4 nativeValue78=uintBitsToFloat((floatBitsToUint((r10).xyxz))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x3f800000u)))));r10.xyw=nativeValue78.xyw;
vec4 nativeValue79=((r10).ywwy)+((r10).xywx);r10.xyz=nativeValue79.xyz;
vec4 nativeValue80=((r10).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r10.xyz=nativeValue80.xyz;
vec4 nativeValue81=((r10).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r10.xyz=nativeValue81.xyz;
vec4 nativeValue82=fract((r10).xyzx);r10.xyz=nativeValue82.xyz;
vec4 nativeValue83=((r9).xyxx)*((r10).xyxx);r9.xy=nativeValue83.xy;
vec4 nativeValue84=((r9).xyxx)*(uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x00000000u,0x00000000u)));r9.xy=nativeValue84.xy;
vec4 nativeValue85=((r9).yyyy)+((r9).xxxx);r0.w=nativeValue85.w;
vec4 nativeValue86=fma((r10).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r0).wwww);r0.w=nativeValue86.w;
vec4 nativeValue87=sourceSat(fma((r10).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r0).wwww));r0.w=nativeValue87.w;
vec4 nativeValue88=((r0).wwww)*((r0).zzzz);r0.z=nativeValue88.z;
vec4 nativeValue89=((r0).yyyy)+((r3).wwww);r9.w=nativeValue89.w;
vec4 nativeValue90=((r8).zzzz)*((C_cb0[26]).xyzx);r10.xyz=nativeValue90.xyz;
vec4 nativeValue91=fma((C_cb0[25]).xyzx,(r8).yyyy,(r10).xyzx);r10.xyz=nativeValue91.xyz;
vec4 nativeValue92=fma((C_cb0[27]).xxyz,(r8).wwww,(r10).xxyz);r8.yzw=nativeValue92.yzw;
vec4 nativeValue93=((r8).yyzw)+((C_cb0[28]).xxyz);r8.yzw=nativeValue93.yzw;
vec4 nativeValue94=(-((r3).xxyz))+((r8).yyzw);r8.yzw=nativeValue94.yzw;
vec4 nativeValue95=vec4(dot(((r8).yzwy).xyz,((r8).yzwy).xyz));r0.y=nativeValue95.y;
vec4 nativeValue96=sqrt((r0).yyyy);r0.w=nativeValue96.w;
vec4 nativeValue97=((r0).wwww)+(uintBitsToFloat(uvec4(0xbdcccccdu,0xbdcccccdu,0xbdcccccdu,0xbdcccccdu)));r0.w=nativeValue97.w;
vec4 nativeValue98=((r0).zzzz)*((C_cb0[22]).xxxx);r0.z=nativeValue98.z;
vec4 nativeValue99=inversesqrt((r0).yyyy);r0.y=nativeValue99.y;
vec4 nativeValue100=((r0).yyyy)*((r8).yyzw);r8.yzw=nativeValue100.yzw;
vec4 nativeValue101=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),(r0).wwww))*0xffffffffu);r0.y=nativeValue101.y;
vec4 nativeValue102=uintBitsToFloat(uvec4(lessThan((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r0.w=nativeValue102.w;
vec4 nativeValue103=uintBitsToFloat(((uvec4(0u)-floatBitsToUint((r0).yyyy)))+(floatBitsToUint((r0).wwww)));r0.y=nativeValue103.y;
vec4 nativeValue104=vec4(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r0).yyyy))));r0.y=nativeValue104.y;
vec4 nativeValue105=((r0).yyyy)*((r8).yyzw);r8.yzw=nativeValue105.yzw;
vec4 nativeValue106=fma((r8).yyzw,(r0).zzzz,(r1).xxyz);r0.yzw=nativeValue106.yzw;
vec4 nativeValue107=((r3).xyzx)+(-((r7).xyzx));r7.xyz=nativeValue107.xyz;
vec4 nativeValue108=fma((r7).xyzx,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)),uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r7.xyz=nativeValue108.xyz;
vec4 nativeValue109=textureLod(C_t1_s1,((r7).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r7.xyz=nativeValue109.xyz;
vec4 nativeValue110=fma((r7).xyzx,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x00000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x00000000u)));r7.xyz=nativeValue110.xyz;
vec4 nativeValue111=((r7).xyzx)*((C_cb0[22]).xxxx);r7.xyz=nativeValue111.xyz;
vec4 nativeValue112=fma((r7).xyzx,uintBitsToFloat(uvec4(0x41200000u,0x41200000u,0x41200000u,0x00000000u)),(r0).yzwy);r7.xyz=nativeValue112.xyz;
vec4 nativeValue113=((r3).xyzx)+(-((r6).xyzx));r6.xyz=nativeValue113.xyz;
vec4 nativeValue114=fma((r6).xyzx,uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x00000000u)),uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r6.xyz=nativeValue114.xyz;
vec4 nativeValue115=textureLod(C_t1_s1,((r6).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r6.xyz=nativeValue115.xyz;
vec4 nativeValue116=fma((r6).xyzx,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x00000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x00000000u)));r6.xyz=nativeValue116.xyz;
vec4 nativeValue117=((r6).xyzx)*((C_cb0[22]).xxxx);r6.xyz=nativeValue117.xyz;
vec4 nativeValue118=fma((r6).xxyz,uintBitsToFloat(uvec4(0x00000000u,0x41000000u,0x41000000u,0x41000000u)),(r0).yyzw);r0.yzw=nativeValue118.yzw;
vec4 nativeValue119=(-((r7).xxyz))+((r0).yyzw);r0.yzw=nativeValue119.yzw;
vec4 nativeValue120=fma((C_cb0[3]).zzzz,(r0).yyzw,(r7).xxyz);r0.yzw=nativeValue120.yzw;
vec4 nativeValue121=((r8).xxxx)*((C_cb0[200]).xyzx);r6.xyz=nativeValue121.xyz;
vec4 nativeValue122=fma((r6).xxyz,(C_cb0[199]).xxxx,(r0).yyzw);r0.yzw=nativeValue122.yzw;
vec4 nativeValue123=sourceSat((C_cb0[201]).xxxx);r3.w=nativeValue123.w;
vec4 nativeValue124=(-((r3).wwww))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r3.w=nativeValue124.w;
vec4 nativeValue125=((r0).yzwy)*((r3).wwww);r1.xyz=nativeValue125.xyz;
vec4 nativeValue126=fma((r1).xyzx,(C_cb0[176]).xxxx,(r3).xyzx);r9.xyz=nativeValue126.xyz;
vec4 nativeValue127=((r4).zzzz)*((C_cb0[201]).xxxx);r0.y=nativeValue127.y;
vec4 nativeValue128=fma((r0).yyyy,uintBitsToFloat(uvec4(0x40c90fdbu,0x40c90fdbu,0x40c90fdbu,0x40c90fdbu)),(r4).wwww);r4.w=nativeValue128.w;
vec4 nativeValue129=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000005u,0x00000005u,0x00000005u,0x00000005u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).xxxx));r0.x=nativeValue129.x;
uint nativeUavAddress130=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress130<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress130]=(r1).xyzw;
vec4 nativeValue131=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r1.xyzw=nativeValue131.xyzw;
uint nativeUavAddress132=(floatBitsToUint((r1).xxxx)).x;
if(nativeUavAddress132<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress132]=(r9).xyzw;
uint nativeUavAddress133=(floatBitsToUint((r1).yyyy)).x;
if(nativeUavAddress133<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress133]=(r4).xyzw;
uint nativeUavAddress134=(floatBitsToUint((r1).zzzz)).x;
if(nativeUavAddress134<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress134]=(r5).xyzw;
vec4 nativeValue135=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.w=nativeValue135.w;
uint nativeUavAddress136=(floatBitsToUint((r1).wwww)).x;
if(nativeUavAddress136<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress136]=(r2).xyzw;
}
return;
}

void main(){d2SourceCompute();}
