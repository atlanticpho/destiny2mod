#version 430
layout(local_size_x=64,local_size_y=1,local_size_z=1)in;
uniform vec4 C_cb0[185];
uniform vec4 C_cb9[32];
uniform vec4 C_cb10[1];
layout(std430,binding=0)writeonly buffer OriginalUav_u0{vec4 nativeU_u0[];};
uniform sampler3D C_t1_s1;
uniform sampler2D C_t2_s2;
uniform sampler2D C_t3_s2;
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
vec4 nativeValue5=uintBitsToFloat((floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx))<<(floatBitsToUint(uintBitsToFloat(uvec4(0x00000002u,0x00000002u,0x00000002u,0x00000002u)))&uvec4(31u)));r0.z=nativeValue5.z;
vec4 nativeValue6=uintBitsToFloat((floatBitsToUint((r0).zzzz))+(floatBitsToUint((r0).xyxx)));r0.xy=nativeValue6.xy;
vec4 nativeValue7=sourceLoad_t0(floatBitsToUint((r0).yyyy)).xyzw;r1.xyzw=nativeValue7.xyzw;
vec4 nativeValue8=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000000u)))));r2.xyz=nativeValue8.xyz;
vec4 nativeValue9=sourceLoad_t0(floatBitsToUint((r2).xxxx)).xyzw;r3.xyzw=nativeValue9.xyzw;
vec4 nativeValue10=sourceLoad_t0(floatBitsToUint((r2).yyyy)).xyzw;r4.xyzw=nativeValue10.xyzw;
vec4 nativeValue11=sourceLoad_t0(floatBitsToUint((r2).zzzz)).xyzw;r2.xyz=nativeValue11.xyz;
vec4 nativeValue12=(uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)))+((C_cb10[0]).xxxx);r0.y=nativeValue12.y;
vec4 nativeValue13=intBitsToFloat(sourceFtoi((r0).yyyy));r0.y=nativeValue13.y;
vec4 nativeValue14=intBitsToFloat(sourceFtoi((C_cb0[23]).xxxx));r0.w=nativeValue14.w;
vec4 nativeValue15=uintBitsToFloat((floatBitsToUint((r0).wwww))+(floatBitsToUint((r0).yyyy)));r0.y=nativeValue15.y;
vec4 nativeValue16=((C_cb0[22]).xxxx)/((r2).xxxx);r0.w=nativeValue16.w;
vec4 nativeValue17=fma((r1).wwww,uintBitsToFloat(uvec4(0x40828f5cu,0x3f828f5cu,0x3f0f044au,0x3e9ed77fu)),uintBitsToFloat(uvec4(0x3f6b851fu,0x3ea8f5c3u,0x3e851eb8u,0x3f0a3d71u)));r5.xyzw=nativeValue17.xyzw;
vec4 nativeValue18=fma((r1).wwww,uintBitsToFloat(uvec4(0x3fea3d71u,0x4045c28fu,0x3ec7ae14u,0x3f5eb852u)),uintBitsToFloat(uvec4(0x3df5c28fu,0x3ebd70a4u,0x3e23d70au,0x3f4a3d71u)));r6.xyzw=nativeValue18.xyzw;
vec4 nativeValue19=roundEven((r5).xyzw);r7.xyzw=nativeValue19.xyzw;
vec4 nativeValue20=((r5).xyzw)+(-((r7).xyzw));r5.xyzw=nativeValue20.xyzw;
vec4 nativeValue21=fma(abs((r5).xyzw),uintBitsToFloat(uvec4(0xc1800000u,0xc1800000u,0xc1800000u,0xc1800000u)),uintBitsToFloat(uvec4(0x41000000u,0x41000000u,0x41000000u,0x41000000u)));r7.xyzw=nativeValue21.xyzw;
vec4 nativeValue22=((r5).xyzw)*((r7).xyzw);r5.xyzw=nativeValue22.xyzw;
vec4 nativeValue23=roundEven((r6).xyzw);r7.xyzw=nativeValue23.xyzw;
vec4 nativeValue24=((r6).xyzw)+(-((r7).xyzw));r6.xyzw=nativeValue24.xyzw;
vec4 nativeValue25=fma(abs((r6).xyzw),uintBitsToFloat(uvec4(0xc1800000u,0xc1800000u,0xc1800000u,0xc1800000u)),uintBitsToFloat(uvec4(0x41000000u,0x41000000u,0x41000000u,0x41000000u)));r7.xyzw=nativeValue25.xyzw;
vec4 nativeValue26=((r6).xyzw)*((r7).xyzw);r6.xyzw=nativeValue26.xyzw;
vec4 nativeValue27=((r6).xyzw)*(uintBitsToFloat(uvec4(0x3ca3d70au,0x3ca3d70au,0x3e8f5c29u,0x3e8f5c29u)));r6.xyzw=nativeValue27.xyzw;
vec4 nativeValue28=vec4(dot(((r5).xyzw).xyzw,((r6).xyzw).xyzw));r5.x=nativeValue28.x;
vec4 nativeValue29=sourceSat(((r5).xxxx)+(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u))));r5.x=nativeValue29.x;
vec4 nativeValue30=fma((r5).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0xbf800000u,0x3f800000u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0x3f800000u,0x00000000u,0x00000000u)));r5.xyz=nativeValue30.xyz;
vec4 nativeValue31=fma((r1).wwww,uintBitsToFloat(uvec4(0x3f828f5cu,0x3e828f5cu,0x3e0f044au,0x3d9ed77fu)),uintBitsToFloat(uvec4(0x3f6b851fu,0x3ea8f5c3u,0x3e851eb8u,0x3f0a3d71u)));r6.xyzw=nativeValue31.xyzw;
vec4 nativeValue32=fma((r1).wwww,uintBitsToFloat(uvec4(0x3eea3d71u,0x3f45c28fu,0x3dc7ae14u,0x3e5eb852u)),uintBitsToFloat(uvec4(0x3df5c28fu,0x3ebd70a4u,0x3e23d70au,0x3f4a3d71u)));r7.xyzw=nativeValue32.xyzw;
vec4 nativeValue33=roundEven((r6).xyzw);r8.xyzw=nativeValue33.xyzw;
vec4 nativeValue34=((r6).xyzw)+(-((r8).xyzw));r6.xyzw=nativeValue34.xyzw;
vec4 nativeValue35=fma(abs((r6).xyzw),uintBitsToFloat(uvec4(0xc1800000u,0xc1800000u,0xc1800000u,0xc1800000u)),uintBitsToFloat(uvec4(0x41000000u,0x41000000u,0x41000000u,0x41000000u)));r8.xyzw=nativeValue35.xyzw;
vec4 nativeValue36=((r6).xyzw)*((r8).xyzw);r6.xyzw=nativeValue36.xyzw;
vec4 nativeValue37=roundEven((r7).xyzw);r8.xyzw=nativeValue37.xyzw;
vec4 nativeValue38=((r7).xyzw)+(-((r8).xyzw));r7.xyzw=nativeValue38.xyzw;
vec4 nativeValue39=fma(abs((r7).xyzw),uintBitsToFloat(uvec4(0xc1800000u,0xc1800000u,0xc1800000u,0xc1800000u)),uintBitsToFloat(uvec4(0x41000000u,0x41000000u,0x41000000u,0x41000000u)));r8.xyzw=nativeValue39.xyzw;
vec4 nativeValue40=((r7).xyzw)*((r8).xyzw);r7.xyzw=nativeValue40.xyzw;
vec4 nativeValue41=((r7).xyzw)*(uintBitsToFloat(uvec4(0x3ca3d70au,0x3ca3d70au,0x3e8f5c29u,0x3e8f5c29u)));r7.xyzw=nativeValue41.xyzw;
vec4 nativeValue42=vec4(dot(((r6).xyzw).xyzw,((r7).xyzw).xyzw));r5.w=nativeValue42.w;
vec4 nativeValue43=sourceSat(((r5).wwww)+(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u))));r5.w=nativeValue43.w;
vec4 nativeValue44=fma((r5).wwww,uintBitsToFloat(uvec4(0x3f800000u,0xbf800000u,0x3f800000u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0x3f800000u,0x00000000u,0x00000000u)));r6.xyz=nativeValue44.xyz;
vec4 nativeValue45=((r0).wwww)+((r3).wwww);r7.w=nativeValue45.w;
vec4 nativeValue46=((C_cb0[26]).xyzx)*((C_cb9[int(floatBitsToInt(r0).y)+0]).yyyy);r8.xyz=nativeValue46.xyz;
vec4 nativeValue47=fma((C_cb0[25]).xyzx,(C_cb9[int(floatBitsToInt(r0).y)+0]).xxxx,(r8).xyzx);r8.xyz=nativeValue47.xyz;
vec4 nativeValue48=fma((C_cb0[27]).xyzx,(C_cb9[int(floatBitsToInt(r0).y)+0]).zzzz,(r8).xyzx);r8.xyz=nativeValue48.xyz;
vec4 nativeValue49=((r8).xyzx)+((C_cb0[28]).xyzx);r8.xyz=nativeValue49.xyz;
vec4 nativeValue50=(-((r3).xyzx))+((r8).xyzx);r8.xyz=nativeValue50.xyz;
vec4 nativeValue51=vec4(dot(((r8).xyzx).xyz,((r8).xyzx).xyz));r0.y=nativeValue51.y;
vec4 nativeValue52=sqrt((r0).yyyy);r0.w=nativeValue52.w;
vec4 nativeValue53=((r0).wwww)+(uintBitsToFloat(uvec4(0xbe800000u,0xbe800000u,0xbe800000u,0xbe800000u)));r0.w=nativeValue53.w;
vec4 nativeValue54=((C_cb0[6]).zzzz)*((C_cb0[22]).xxxx);r3.w=nativeValue54.w;
vec4 nativeValue55=inversesqrt((r0).yyyy);r0.y=nativeValue55.y;
vec4 nativeValue56=((r0).yyyy)*((r8).xyzx);r8.xyz=nativeValue56.xyz;
vec4 nativeValue57=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),(r0).wwww))*0xffffffffu);r0.y=nativeValue57.y;
vec4 nativeValue58=uintBitsToFloat(uvec4(lessThan((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r0.w=nativeValue58.w;
vec4 nativeValue59=uintBitsToFloat(((uvec4(0u)-floatBitsToUint((r0).yyyy)))+(floatBitsToUint((r0).wwww)));r0.y=nativeValue59.y;
vec4 nativeValue60=vec4(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r0).yyyy))));r0.y=nativeValue60.y;
vec4 nativeValue61=((r0).yyyy)*((r8).xyzx);r8.xyz=nativeValue61.xyz;
vec4 nativeValue62=fma((r8).xyzx,(r3).wwww,(r1).xyzx);r8.xyz=nativeValue62.xyz;
vec4 nativeValue63=((r3).xyzx)+(-((r6).xyzx));r6.xyz=nativeValue63.xyz;
vec4 nativeValue64=((r6).xyzx)+(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r6.xyz=nativeValue64.xyz;
vec4 nativeValue65=textureLod(C_t1_s1,((r6).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r6.xyz=nativeValue65.xyz;
vec4 nativeValue66=fma((r6).xyzx,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x00000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x00000000u)));r6.xyz=nativeValue66.xyz;
vec4 nativeValue67=((r6).xyzx)*((C_cb0[22]).xxxx);r6.xyz=nativeValue67.xyz;
vec4 nativeValue68=fma((r6).xyzx,uintBitsToFloat(uvec4(0x41c80000u,0x41c80000u,0x41c80000u,0x00000000u)),(r8).xyzx);r6.xyz=nativeValue68.xyz;
vec4 nativeValue69=(-((r3).yyyx))+((C_cb0[165]).yyyx);r0.yw=nativeValue69.yw;
vec4 nativeValue70=((r0).yyyw)*((C_cb0[165]).wwwz);r0.yw=nativeValue70.yw;
vec4 nativeValue71=textureLod(C_t2_s2,((r0).ywyy).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r9.xyzw=nativeValue71.xyzw;
vec4 nativeValue72=textureLod(C_t3_s2,((r0).ywyy).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xzwy;r10.xyz=nativeValue72.xyz;
vec4 nativeValue73=sourceMax((r10).zzzz,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu)));r0.y=nativeValue73.y;
vec4 nativeValue74=((r9).xyzw)/((r0).yyyy);r9.xyzw=nativeValue74.xyzw;
vec4 nativeValue75=((r10).yyyy)/((r0).yyyy);r0.y=nativeValue75.y;
vec4 nativeValue76=(-((r3).xyzx))+((r9).xyzx);r9.xyz=nativeValue76.xyz;
vec4 nativeValue77=vec4(dot(((r9).xyzx).xyz,((r9).xyzx).xyz));r0.w=nativeValue77.w;
vec4 nativeValue78=sqrt((r0).wwww);r0.w=nativeValue78.w;
vec4 nativeValue79=sourceMax((r0).yyyw,uintBitsToFloat(uvec4(0x00000000u,0x358637bdu,0x00000000u,0x358637bdu)));r0.yw=nativeValue79.yw;
vec4 nativeValue80=sourceMax((r9).wwww,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu)));r3.w=nativeValue80.w;
vec4 nativeValue81=((r0).wwww)/((r3).wwww);r3.w=nativeValue81.w;
vec4 nativeValue82=sourceMin((r3).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r3.w=nativeValue82.w;
vec4 nativeValue83=(-((r3).wwww))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r3.w=nativeValue83.w;
vec4 nativeValue84=log2((r3).wwww);r3.w=nativeValue84.w;
vec4 nativeValue85=((r0).yyyy)*((r3).wwww);r0.y=nativeValue85.y;
vec4 nativeValue86=exp2((r0).yyyy);r0.y=nativeValue86.y;
vec4 nativeValue87=((r0).yyyy)*((r10).xxxx);r0.y=nativeValue87.y;
vec4 nativeValue88=((r9).xyzx)/((r0).wwww);r9.xyz=nativeValue88.xyz;
vec4 nativeValue89=((r0).yyyy)*((r9).xyzx);r9.xyz=nativeValue89.xyz;
vec4 nativeValue90=fma((r9).xyzx,(C_cb0[22]).xxxx,(r6).xyzx);r6.xyz=nativeValue90.xyz;
vec4 nativeValue91=((r3).xyzx)+(-((r5).xyzx));r5.xyz=nativeValue91.xyz;
vec4 nativeValue92=fma((r5).xyzx,uintBitsToFloat(uvec4(0x3e2aaaabu,0x3e2aaaabu,0x3e2aaaabu,0x00000000u)),uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r5.xyz=nativeValue92.xyz;
vec4 nativeValue93=textureLod(C_t1_s1,((r5).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r5.xyz=nativeValue93.xyz;
vec4 nativeValue94=fma((r5).xyzx,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x00000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x00000000u)));r5.xyz=nativeValue94.xyz;
vec4 nativeValue95=((r5).xyzx)*((C_cb0[22]).xxxx);r5.xyz=nativeValue95.xyz;
vec4 nativeValue96=fma((r5).xyzx,uintBitsToFloat(uvec4(0x42480000u,0x42480000u,0x42480000u,0x00000000u)),(r8).xyzx);r5.xyz=nativeValue96.xyz;
vec4 nativeValue97=(-((r6).xyzx))+((r5).xyzx);r5.xyz=nativeValue97.xyz;
vec4 nativeValue98=fma((C_cb0[6]).yyyy,(r5).xyzx,(r6).xyzx);r5.xyz=nativeValue98.xyz;
vec4 nativeValue99=((C_cb0[181]).xxxx)*((C_cb0[183]).xyzx);r6.xyz=nativeValue99.xyz;
vec4 nativeValue100=fma((r6).xyzx,(C_cb0[182]).xxxx,(r5).xyzx);r5.xyz=nativeValue100.xyz;
vec4 nativeValue101=sourceSat((uintBitsToFloat(uvec4(0x40a00000u,0x40a00000u,0x40a00000u,0x40a00000u)))*((C_cb0[184]).xxxx));r0.y=nativeValue101.y;
vec4 nativeValue102=(-((r0).yyyy))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue102.y;
vec4 nativeValue103=((r0).yyyy)*((r5).xyzx);r1.xyz=nativeValue103.xyz;
vec4 nativeValue104=fma((r1).xyzx,(C_cb0[162]).xxxx,(r3).xyzx);r7.xyz=nativeValue104.xyz;
vec4 nativeValue105=((r4).xxxx)*((C_cb0[184]).xxxx);r0.y=nativeValue105.y;
vec4 nativeValue106=fma((r0).yyyy,uintBitsToFloat(uvec4(0x40c90fdbu,0x40c90fdbu,0x40c90fdbu,0x40c90fdbu)),(r4).yyyy);r4.y=nativeValue106.y;
uint nativeUavAddress107=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress107<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress107]=(r1).xyzw;
vec4 nativeValue108=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000001u,0x00000002u,0x00000003u)))));r0.yzw=nativeValue108.yzw;
uint nativeUavAddress109=(floatBitsToUint((r0).yyyy)).x;
if(nativeUavAddress109<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress109]=(r7).xyzw;
uint nativeUavAddress110=(floatBitsToUint((r0).zzzz)).x;
if(nativeUavAddress110<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress110]=(r4).xyzw;
vec4 nativeValue111=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.w=nativeValue111.w;
uint nativeUavAddress112=(floatBitsToUint((r0).wwww)).x;
if(nativeUavAddress112<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress112]=(r2).xyzw;
}
return;
}

void main(){d2SourceCompute();}
