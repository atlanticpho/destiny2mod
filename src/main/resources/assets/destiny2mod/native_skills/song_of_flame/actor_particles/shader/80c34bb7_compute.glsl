#version 430
layout(local_size_x=64,local_size_y=1,local_size_z=1)in;
uniform vec4 C_cb0[174];
uniform vec4 C_cb9[32];
uniform vec4 C_cb10[4];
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
vec4 r0,r1,r2,r3,r4,r5,r6,r7,r8,r9;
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
vec4 nativeValue11=sourceLoad_t0(floatBitsToUint((r2).zzzz)).xyzw;r2.x=nativeValue11.x;
vec4 nativeValue12=(uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)))+((C_cb10[1]).xxxx);r0.y=nativeValue12.y;
vec4 nativeValue13=(uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)))+((C_cb10[3]).xxxx);r0.w=nativeValue13.w;
vec4 nativeValue14=intBitsToFloat(sourceFtoi((r0).yyyw));r0.yw=nativeValue14.yw;
vec4 nativeValue15=((C_cb0[22]).xxxx)/((r4).zzzz);r5.x=nativeValue15.x;
vec4 nativeValue16=sourceSat((r1).wwww);r5.y=nativeValue16.y;
vec4 nativeValue17=fma((r5).yyyy,uintBitsToFloat(uvec4(0x3feff9dfu,0x425ebce0u,0xc3b8aaa0u,0x426d3a80u)),uintBitsToFloat(uvec4(0x3c9f16b1u,0xc286e2f0u,0x441d6248u,0xc3007064u)));r6.xyzw=nativeValue17.xyzw;
vec4 nativeValue18=fma((r5).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x41e170a0u,0xc3b03900u,0x42bb5b60u)),uintBitsToFloat(uvec4(0x00000000u,0xc07afe7eu,0x428299c8u,0xc1b0b208u)));r7.xyzw=nativeValue18.xyzw;
vec4 nativeValue19=fma((r5).yyyy,uintBitsToFloat(uvec4(0x408be7b0u,0x3d1eedccu,0x41449f00u,0x3fbdc001u)),uintBitsToFloat(uvec4(0xc14a6690u,0xbf4cd63du,0xc0407d70u,0x3e8e4ef0u)));r8.xyzw=nativeValue19.xyzw;
vec4 nativeValue20=((r5).yyyy)*((r5).yyyy);r5.z=nativeValue20.z;
vec4 nativeValue21=fma((r6).xyzw,(r5).zzzz,(r7).xyzw);r6.xyzw=nativeValue21.xyzw;
vec4 nativeValue22=fma((r8).xxxy,(r5).zzzz,(r8).zzzw);r5.zw=nativeValue22.zw;
vec4 nativeValue23=uintBitsToFloat(uvec4(greaterThanEqual((r5).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3ecccccdu,0x3f0b60afu,0x3f1b05b8u))))*0xffffffffu);r7.xyzw=nativeValue23.xyzw;
vec4 nativeValue24=uintBitsToFloat((floatBitsToUint((r7).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r7.xyzw=nativeValue24.xyzw;
vec4 nativeValue25=uintBitsToFloat(uvec4(greaterThanEqual((r5).yyyy,uintBitsToFloat(uvec4(0x3f360b5fu,0x3f6eeee9u,0x3f800000u,0x00000000u))))*0xffffffffu);r8.xyz=nativeValue25.xyz;
vec4 nativeValue26=uintBitsToFloat((floatBitsToUint((r8).xyxz))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x3f800000u)))));r9.xyw=nativeValue26.xyw;
vec4 nativeValue27=((r7).yzwy)+((r7).xyzx);r7.xyz=nativeValue27.xyz;
vec4 nativeValue28=((r7).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r7.xyz=nativeValue28.xyz;
vec4 nativeValue29=((r7).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r7.xyz=nativeValue29.xyz;
vec4 nativeValue30=fract((r7).xyzx);r7.xyz=nativeValue30.xyz;
vec4 nativeValue31=((r6).xyzx)*((r7).xyzx);r6.xyz=nativeValue31.xyz;
vec4 nativeValue32=((r9).ywwy)+((r9).xywx);r7.xyz=nativeValue32.xyz;
vec4 nativeValue33=((r7).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r7.xyz=nativeValue33.xyz;
vec4 nativeValue34=((r7).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r7.xyz=nativeValue34.xyz;
vec4 nativeValue35=fract((r7).xyzx);r7.xyz=nativeValue35.xyz;
vec4 nativeValue36=((r5).zzwz)*((r7).xxyx);r5.yz=nativeValue36.yz;
vec4 nativeValue37=uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u));r5.w=nativeValue37.w;
vec4 nativeValue38=((r6).xyxx)*((r5).wwww);r6.xy=nativeValue38.xy;
vec4 nativeValue39=((r5).yyzy)*(uintBitsToFloat(uvec4(0x00000000u,0x40000000u,0x40000000u,0x00000000u)));r5.yz=nativeValue39.yz;
vec4 nativeValue40=((r6).yyyy)+((r6).xxxx);r6.x=nativeValue40.x;
vec4 nativeValue41=fma((r5).wwww,(r6).zzzz,(r6).xxxx);r5.w=nativeValue41.w;
vec4 nativeValue42=fma((r6).wwww,(r7).wwww,(r5).wwww);r5.w=nativeValue42.w;
vec4 nativeValue43=((r5).zzzz)+((r5).yyyy);r5.y=nativeValue43.y;
vec4 nativeValue44=fma((r7).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r5).yyyy);r5.y=nativeValue44.y;
vec4 nativeValue45=fma((r9).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r5).yyyy);r5.y=nativeValue45.y;
vec4 nativeValue46=sourceSat(mix((r5).wwww,(r5).yyyy,notEqual(floatBitsToUint((r8).xxxx),uvec4(0u))));r5.y=nativeValue46.y;
vec4 nativeValue47=fma((r5).yyyy,uintBitsToFloat(uvec4(0x3f59999au,0x3f59999au,0x3f59999au,0x3f59999au)),uintBitsToFloat(uvec4(0x3e19999au,0x3e19999au,0x3e19999au,0x3e19999au)));r5.y=nativeValue47.y;
vec4 nativeValue48=((r1).wwww)+((r5).xxxx);r6.w=nativeValue48.w;
vec4 nativeValue49=((C_cb0[26]).xxyz)*((C_cb9[int(floatBitsToInt(r0).w)+0]).yyyy);r5.xzw=nativeValue49.xzw;
vec4 nativeValue50=fma((C_cb0[25]).xxyz,(C_cb9[int(floatBitsToInt(r0).w)+0]).xxxx,(r5).xxzw);r5.xzw=nativeValue50.xzw;
vec4 nativeValue51=fma((C_cb0[27]).xxyz,(C_cb9[int(floatBitsToInt(r0).w)+0]).zzzz,(r5).xxzw);r5.xzw=nativeValue51.xzw;
vec4 nativeValue52=((r5).xxzw)+((C_cb0[28]).xxyz);r5.xzw=nativeValue52.xzw;
vec4 nativeValue53=(-((r3).xxyz))+((r5).xxzw);r5.xzw=nativeValue53.xzw;
vec4 nativeValue54=vec4(dot(((r5).xzwx).xyz,((r5).xzwx).xyz));r0.w=nativeValue54.w;
vec4 nativeValue55=sqrt((r0).wwww);r1.w=nativeValue55.w;
vec4 nativeValue56=((C_cb0[22]).xxxx)+((C_cb0[22]).xxxx);r7.x=nativeValue56.x;
vec4 nativeValue57=inversesqrt((r0).wwww);r0.w=nativeValue57.w;
vec4 nativeValue58=((r0).wwww)*((r5).xxzw);r5.xzw=nativeValue58.xzw;
vec4 nativeValue59=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),(r1).wwww))*0xffffffffu);r0.w=nativeValue59.w;
vec4 nativeValue60=vec4(floatBitsToInt(uintBitsToFloat((uvec4(0u)-floatBitsToUint((r0).wwww)))));r0.w=nativeValue60.w;
vec4 nativeValue61=((r0).wwww)*((r5).xxzw);r5.xzw=nativeValue61.xzw;
vec4 nativeValue62=fma((r5).xxzw,(r7).xxxx,(r1).xxyz);r5.xzw=nativeValue62.xzw;
vec4 nativeValue63=((C_cb0[26]).xyzx)*((C_cb9[int(floatBitsToInt(r0).y)+0]).yyyy);r7.xyz=nativeValue63.xyz;
vec4 nativeValue64=fma((C_cb0[25]).xyzx,(C_cb9[int(floatBitsToInt(r0).y)+0]).xxxx,(r7).xyzx);r7.xyz=nativeValue64.xyz;
vec4 nativeValue65=fma((C_cb0[27]).xyzx,(C_cb9[int(floatBitsToInt(r0).y)+0]).zzzz,(r7).xyzx);r7.xyz=nativeValue65.xyz;
vec4 nativeValue66=((r7).xyzx)+((C_cb0[28]).xyzx);r7.xyz=nativeValue66.xyz;
vec4 nativeValue67=(-((r3).xyzx))+((r7).xyzx);r7.xyz=nativeValue67.xyz;
vec4 nativeValue68=vec4(dot(((r7).xyzx).xyz,((r7).xyzx).xyz));r0.y=nativeValue68.y;
vec4 nativeValue69=sqrt((r0).yyyy);r0.w=nativeValue69.w;
vec4 nativeValue70=(uintBitsToFloat(uvec4(0x41a00000u,0x41a00000u,0x41a00000u,0x41a00000u)))*((C_cb0[22]).xxxx);r1.w=nativeValue70.w;
vec4 nativeValue71=inversesqrt((r0).yyyy);r0.y=nativeValue71.y;
vec4 nativeValue72=((r0).yyyy)*((r7).xyzx);r7.xyz=nativeValue72.xyz;
vec4 nativeValue73=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),(r0).wwww))*0xffffffffu);r0.y=nativeValue73.y;
vec4 nativeValue74=vec4(floatBitsToInt(uintBitsToFloat((uvec4(0u)-floatBitsToUint((r0).yyyy)))));r0.y=nativeValue74.y;
vec4 nativeValue75=((r0).yyyy)*((r7).xyzx);r7.xyz=nativeValue75.xyz;
vec4 nativeValue76=fma((r7).xyzx,(r1).wwww,(r1).xyzx);r7.xyz=nativeValue76.xyz;
vec4 nativeValue77=(-((r5).xzwx))+((r7).xyzx);r7.xyz=nativeValue77.xyz;
vec4 nativeValue78=fma((r5).yyyy,(r7).xyzx,(r5).xzwx);r5.xyz=nativeValue78.xyz;
vec4 nativeValue79=fma((r3).xyzx,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)),uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r7.xyz=nativeValue79.xyz;
vec4 nativeValue80=textureLod(C_t1_s1,((r7).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r7.xyz=nativeValue80.xyz;
vec4 nativeValue81=fma((r7).xyzx,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x00000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x00000000u)));r7.xyz=nativeValue81.xyz;
vec4 nativeValue82=((r7).xyzx)*((C_cb0[22]).xxxx);r7.xyz=nativeValue82.xyz;
vec4 nativeValue83=fma((r7).xyzx,uintBitsToFloat(uvec4(0x40800000u,0x40800000u,0x40800000u,0x00000000u)),(r1).xyzx);r1.xyz=nativeValue83.xyz;
vec4 nativeValue84=(-((r3).yyyx))+((C_cb0[161]).yyyx);r0.yw=nativeValue84.yw;
vec4 nativeValue85=((r0).yyyw)*((C_cb0[161]).wwwz);r0.yw=nativeValue85.yw;
vec4 nativeValue86=textureLod(C_t2_s2,((r0).ywyy).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r7.xyzw=nativeValue86.xyzw;
vec4 nativeValue87=textureLod(C_t3_s2,((r0).ywyy).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xzwy;r8.xyz=nativeValue87.xyz;
vec4 nativeValue88=sourceMax((r8).zzzz,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu)));r0.y=nativeValue88.y;
vec4 nativeValue89=((r7).xyzw)/((r0).yyyy);r7.xyzw=nativeValue89.xyzw;
vec4 nativeValue90=((r8).yyyy)/((r0).yyyy);r0.y=nativeValue90.y;
vec4 nativeValue91=(-((r3).xyzx))+((r7).xyzx);r7.xyz=nativeValue91.xyz;
vec4 nativeValue92=vec4(dot(((r7).xyzx).xyz,((r7).xyzx).xyz));r0.w=nativeValue92.w;
vec4 nativeValue93=sqrt((r0).wwww);r0.w=nativeValue93.w;
vec4 nativeValue94=sourceMax((r0).yyyw,uintBitsToFloat(uvec4(0x00000000u,0x358637bdu,0x00000000u,0x358637bdu)));r0.yw=nativeValue94.yw;
vec4 nativeValue95=sourceMax((r7).wwww,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu)));r1.w=nativeValue95.w;
vec4 nativeValue96=((r0).wwww)/((r1).wwww);r1.w=nativeValue96.w;
vec4 nativeValue97=sourceMin((r1).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.w=nativeValue97.w;
vec4 nativeValue98=(-((r1).wwww))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.w=nativeValue98.w;
vec4 nativeValue99=log2((r1).wwww);r1.w=nativeValue99.w;
vec4 nativeValue100=((r0).yyyy)*((r1).wwww);r0.y=nativeValue100.y;
vec4 nativeValue101=exp2((r0).yyyy);r0.y=nativeValue101.y;
vec4 nativeValue102=((r0).yyyy)*((r8).xxxx);r0.y=nativeValue102.y;
vec4 nativeValue103=((r7).xyzx)/((r0).wwww);r7.xyz=nativeValue103.xyz;
vec4 nativeValue104=((r0).yyyy)*((r7).xyzx);r7.xyz=nativeValue104.xyz;
vec4 nativeValue105=((r7).xyzx)*((C_cb0[22]).xxxx);r7.xyz=nativeValue105.xyz;
vec4 nativeValue106=fma((r7).xyzx,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)),(r1).xyzx);r1.xyz=nativeValue106.xyz;
vec4 nativeValue107=(-((r5).xyzx))+((r1).xyzx);r1.xyz=nativeValue107.xyz;
vec4 nativeValue108=fma((r1).xyzx,uintBitsToFloat(uvec4(0x3dcccccdu,0x3dcccccdu,0x3dcccccdu,0x00000000u)),(r5).xyzx);r1.xyz=nativeValue108.xyz;
vec4 nativeValue109=sourceSat((uintBitsToFloat(uvec4(0x40800000u,0x40800000u,0x40800000u,0x40800000u)))*((C_cb0[173]).xxxx));r0.y=nativeValue109.y;
vec4 nativeValue110=(-((r0).yyyy))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue110.y;
vec4 nativeValue111=((r0).yyyy)*((r1).xyzx);r6.xyz=nativeValue111.xyz;
vec4 nativeValue112=fma((r6).xyzx,(C_cb0[146]).xxxx,(r3).xyzx);r3.xyz=nativeValue112.xyz;
vec4 nativeValue113=((r3).wwww)*((C_cb0[173]).xxxx);r0.y=nativeValue113.y;
vec4 nativeValue114=fma((r0).yyyy,uintBitsToFloat(uvec4(0x40c90fdbu,0x40c90fdbu,0x40c90fdbu,0x40c90fdbu)),(r4).xxxx);r4.x=nativeValue114.x;
uint nativeUavAddress115=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress115<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress115]=(r6).xyzw;
vec4 nativeValue116=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000001u,0x00000002u,0x00000003u)))));r0.yzw=nativeValue116.yzw;
uint nativeUavAddress117=(floatBitsToUint((r0).yyyy)).x;
if(nativeUavAddress117<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress117]=(r3).xyzw;
uint nativeUavAddress118=(floatBitsToUint((r0).zzzz)).x;
if(nativeUavAddress118<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress118]=(r4).xyzw;
vec4 nativeValue119=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.yzw=nativeValue119.yzw;
uint nativeUavAddress120=(floatBitsToUint((r0).wwww)).x;
if(nativeUavAddress120<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress120]=(r2).xyzw;
}
return;
}

void main(){d2SourceCompute();}
