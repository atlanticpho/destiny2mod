#version 430
layout(local_size_x=64,local_size_y=1,local_size_z=1)in;
uniform vec4 C_cb0[177];
uniform vec4 C_cb9[64];
uniform vec4 C_cb10[6];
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
vec4 nativeValue11=sourceLoad_t0(floatBitsToUint((r2).zzzz)).xyzw;r2.x=nativeValue11.x;
vec4 nativeValue12=(uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)))+((C_cb10[4]).xxxx);r0.y=nativeValue12.y;
vec4 nativeValue13=(uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)))+((C_cb10[5]).xxxx);r0.w=nativeValue13.w;
vec4 nativeValue14=intBitsToFloat(sourceFtoi((r0).yyyw));r0.yw=nativeValue14.yw;
vec4 nativeValue15=((C_cb0[22]).xxxx)/((r4).zzzz);r5.x=nativeValue15.x;
vec4 nativeValue16=sourceSat((r1).wwww);r5.y=nativeValue16.y;
vec4 nativeValue17=fma((r5).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0xbfb9310au,0xc0000000u)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3ff2620bu,0x40400000u)));r5.zw=nativeValue17.zw;
vec4 nativeValue18=((r5).yyyy)*((r5).yyyy);r6.x=nativeValue18.x;
vec4 nativeValue19=((r5).zzzw)*((r6).xxxx);r5.zw=nativeValue19.zw;
vec4 nativeValue20=fma((r5).yyyy,uintBitsToFloat(uvec4(0x3f0d9dedu,0x3f0d9dedu,0x3f0d9dedu,0x3f0d9dedu)),(r5).zzzz);r5.y=nativeValue20.y;
vec4 nativeValue21=sourceMin((r5).yywy,uintBitsToFloat(uvec4(0x00000000u,0x3f800000u,0x3f800000u,0x00000000u)));r5.yz=nativeValue21.yz;
vec4 nativeValue22=fma((r5).yyyy,uintBitsToFloat(uvec4(0x40200000u,0x40200000u,0x40200000u,0x40200000u)),uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r5.y=nativeValue22.y;
vec4 nativeValue23=fma((r5).zzzz,uintBitsToFloat(uvec4(0xbf199999u,0xbf199999u,0xbf199999u,0xbf199999u)),uintBitsToFloat(uvec4(0x3f666666u,0x3f666666u,0x3f666666u,0x3f666666u)));r5.z=nativeValue23.z;
vec4 nativeValue24=((r1).wwww)+((r5).xxxx);r6.w=nativeValue24.w;
vec4 nativeValue25=(uintBitsToFloat(uvec4(0x3f800000u,0xbf800000u,0x3f800000u,0x00000000u)))*((C_cb9[int(floatBitsToInt(r0).w)+32]).zywz);r7.xyz=nativeValue25.xyz;
vec4 nativeValue26=((r7).xyzx)*((C_cb9[int(floatBitsToInt(r0).w)+32]).zxyz);r7.xyz=nativeValue26.xyz;
vec4 nativeValue27=(uintBitsToFloat(uvec4(0xbf800000u,0x3f800000u,0x3f800000u,0x00000000u)))*((C_cb9[int(floatBitsToInt(r0).w)+32]).ywzy);r8.xyz=nativeValue27.xyz;
vec4 nativeValue28=fma((C_cb9[int(floatBitsToInt(r0).w)+32]).yzxy,(r8).xyzx,-((r7).xyzx));r7.xyz=nativeValue28.xyz;
vec4 nativeValue29=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0xbf800000u,0x00000000u)))*((C_cb9[int(floatBitsToInt(r0).w)+32]).wzyw);r8.xyz=nativeValue29.xyz;
vec4 nativeValue30=fma((C_cb9[int(floatBitsToInt(r0).w)+32]).wwww,(r8).xyzx,(r7).xyzx);r7.xyz=nativeValue30.xyz;
vec4 nativeValue31=fma((C_cb9[int(floatBitsToInt(r0).w)+32]).xxxx,(C_cb9[int(floatBitsToInt(r0).w)+32]).xyzx,(r7).xyzx);r7.xyz=nativeValue31.xyz;
vec4 nativeValue32=((r7).yyyy)*((C_cb0[26]).xyzx);r8.xyz=nativeValue32.xyz;
vec4 nativeValue33=fma((C_cb0[25]).xyxz,(r7).xxxx,(r8).xyxz);r7.xyw=nativeValue33.xyw;
vec4 nativeValue34=fma((C_cb0[27]).xyzx,(r7).zzzz,(r7).xywx);r7.xyz=nativeValue34.xyz;
vec4 nativeValue35=((C_cb0[26]).yzxy)*((C_cb9[int(floatBitsToInt(r0).w)+0]).yyyy);r8.xyz=nativeValue35.xyz;
vec4 nativeValue36=fma((C_cb0[25]).yzxy,(C_cb9[int(floatBitsToInt(r0).w)+0]).xxxx,(r8).xyzx);r8.xyz=nativeValue36.xyz;
vec4 nativeValue37=fma((C_cb0[27]).yzxy,(C_cb9[int(floatBitsToInt(r0).w)+0]).zzzz,(r8).xyzx);r8.xyz=nativeValue37.xyz;
vec4 nativeValue38=((r8).xyzx)+((C_cb0[28]).yzxy);r8.xyz=nativeValue38.xyz;
vec4 nativeValue39=((r3).yzxy)+(-((r8).xyzx));r8.xyz=nativeValue39.xyz;
vec4 nativeValue40=vec4(dot(((r8).xyzx).xyz,((r8).xyzx).xyz));r0.w=nativeValue40.w;
vec4 nativeValue41=sqrt((r0).wwww);r0.w=nativeValue41.w;
vec4 nativeValue42=((r0).wwww)+(uintBitsToFloat(uvec4(0xbdcccccdu,0xbdcccccdu,0xbdcccccdu,0xbdcccccdu)));r0.w=nativeValue42.w;
vec4 nativeValue43=(uintBitsToFloat(uvec4(0x3fc00000u,0x00000000u,0x00000000u,0xc0000000u)))*((C_cb0[22]).xxxx);r5.xw=nativeValue43.xw;
vec4 nativeValue44=vec4(dot((-((r8).xyzx)).xyz,(-((r8).xyzx)).xyz));r1.w=nativeValue44.w;
vec4 nativeValue45=inversesqrt((r1).wwww);r1.w=nativeValue45.w;
vec4 nativeValue46=((r1).wwww)*(-((r8).zxyz));r9.xyz=nativeValue46.xyz;
vec4 nativeValue47=((r5).xxxx)*((r9).xyzx);r9.xyz=nativeValue47.xyz;
vec4 nativeValue48=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),(r0).wwww))*0xffffffffu);r1.w=nativeValue48.w;
vec4 nativeValue49=uintBitsToFloat(uvec4(lessThan((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r0.w=nativeValue49.w;
vec4 nativeValue50=uintBitsToFloat(((uvec4(0u)-floatBitsToUint((r1).wwww)))+(floatBitsToUint((r0).wwww)));r0.w=nativeValue50.w;
vec4 nativeValue51=vec4(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r0).wwww))));r0.w=nativeValue51.w;
vec4 nativeValue52=((r7).zxyz)*((r8).xyzx);r10.xyz=nativeValue52.xyz;
vec4 nativeValue53=fma((r7).yzxy,(r8).yzxy,-((r10).xyzx));r10.xyz=nativeValue53.xyz;
vec4 nativeValue54=vec4(dot(((r10).xyzx).xyz,((r10).xyzx).xyz));r1.w=nativeValue54.w;
vec4 nativeValue55=inversesqrt((r1).wwww);r1.w=nativeValue55.w;
vec4 nativeValue56=((r1).wwww)*((r10).xyzx);r10.xyz=nativeValue56.xyz;
vec4 nativeValue57=((r5).wwww)*((r10).xyzx);r10.xyz=nativeValue57.xyz;
vec4 nativeValue58=vec4(dot((-((r8).zxyz)).xyz,((r7).xyzx).xyz));r1.w=nativeValue58.w;
vec4 nativeValue59=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),(r1).wwww))*0xffffffffu);r5.x=nativeValue59.x;
vec4 nativeValue60=uintBitsToFloat(uvec4(lessThan((r1).wwww,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r1.w=nativeValue60.w;
vec4 nativeValue61=uintBitsToFloat(((uvec4(0u)-floatBitsToUint((r5).xxxx)))+(floatBitsToUint((r1).wwww)));r1.w=nativeValue61.w;
vec4 nativeValue62=vec4(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r1).wwww))));r1.w=nativeValue62.w;
vec4 nativeValue63=((r7).xyzx)*((r1).wwww);r7.xyz=nativeValue63.xyz;
vec4 nativeValue64=fma((r9).xyzx,(r0).wwww,(r10).xyzx);r8.xyz=nativeValue64.xyz;
vec4 nativeValue65=fma((r7).xyzx,(C_cb0[22]).xxxx,(r8).xyzx);r7.xyz=nativeValue65.xyz;
vec4 nativeValue66=((r1).xyzx)+((r7).xyzx);r7.xyz=nativeValue66.xyz;
vec4 nativeValue67=((C_cb0[26]).xyzx)*((C_cb9[int(floatBitsToInt(r0).y)+0]).yyyy);r8.xyz=nativeValue67.xyz;
vec4 nativeValue68=fma((C_cb0[25]).xyzx,(C_cb9[int(floatBitsToInt(r0).y)+0]).xxxx,(r8).xyzx);r8.xyz=nativeValue68.xyz;
vec4 nativeValue69=fma((C_cb0[27]).xyzx,(C_cb9[int(floatBitsToInt(r0).y)+0]).zzzz,(r8).xyzx);r8.xyz=nativeValue69.xyz;
vec4 nativeValue70=((r8).xyzx)+((C_cb0[28]).xyzx);r8.xyz=nativeValue70.xyz;
vec4 nativeValue71=(uintBitsToFloat(uvec4(0x3f800000u,0xbf800000u,0x3f800000u,0x00000000u)))*((C_cb9[int(floatBitsToInt(r0).y)+32]).zywz);r9.xyz=nativeValue71.xyz;
vec4 nativeValue72=((r9).xyzx)*((C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz);r9.xyz=nativeValue72.xyz;
vec4 nativeValue73=(uintBitsToFloat(uvec4(0xbf800000u,0x3f800000u,0x3f800000u,0x00000000u)))*((C_cb9[int(floatBitsToInt(r0).y)+32]).ywzy);r10.xyz=nativeValue73.xyz;
vec4 nativeValue74=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy,(r10).xyzx,-((r9).xyzx));r9.xyz=nativeValue74.xyz;
vec4 nativeValue75=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0xbf800000u,0x00000000u)))*((C_cb9[int(floatBitsToInt(r0).y)+32]).wzyw);r10.xyz=nativeValue75.xyz;
vec4 nativeValue76=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r10).xyzx,(r9).xyzx);r9.xyz=nativeValue76.xyz;
vec4 nativeValue77=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).xxxx,(C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx,(r9).xyzx);r9.xyz=nativeValue77.xyz;
vec4 nativeValue78=((r9).yyyy)*((C_cb0[26]).xyzx);r10.xyz=nativeValue78.xyz;
vec4 nativeValue79=fma((C_cb0[25]).xyxz,(r9).xxxx,(r10).xyxz);r9.xyw=nativeValue79.xyw;
vec4 nativeValue80=fma((C_cb0[27]).xyzx,(r9).zzzz,(r9).xywx);r9.xyz=nativeValue80.xyz;
vec4 nativeValue81=((r3).xyzx)+(-((r8).xyzx));r10.xyz=nativeValue81.xyz;
vec4 nativeValue82=vec4(dot(((r10).xyzx).xyz,((r9).xyzx).xyz));r0.y=nativeValue82.y;
vec4 nativeValue83=fma((r0).yyyy,(r9).xyzx,(r8).xyzx);r8.xyz=nativeValue83.xyz;
vec4 nativeValue84=(-((r3).xyzx))+((r8).xyzx);r8.xyz=nativeValue84.xyz;
vec4 nativeValue85=vec4(dot(((r8).xyzx).xyz,((r8).xyzx).xyz));r0.y=nativeValue85.y;
vec4 nativeValue86=sqrt((r0).yyyy);r0.y=nativeValue86.y;
vec4 nativeValue87=((r0).yyyy)+(uintBitsToFloat(uvec4(0x38d1b717u,0x38d1b717u,0x38d1b717u,0x38d1b717u)));r0.y=nativeValue87.y;
vec4 nativeValue88=((r8).xyzx)/((r0).yyyy);r8.xyz=nativeValue88.xyz;
vec4 nativeValue89=((r5).yyyy)*((C_cb0[22]).xxxx);r0.y=nativeValue89.y;
vec4 nativeValue90=fma((r8).xyzx,(r0).yyyy,(r1).xyzx);r1.xyz=nativeValue90.xyz;
vec4 nativeValue91=((r3).xyxz)+(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x00000000u,0x3f000000u)));r5.xyw=nativeValue91.xyw;
vec4 nativeValue92=textureLod(C_t1_s1,((r5).xywx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xywz;r5.xyw=nativeValue92.xyw;
vec4 nativeValue93=fma((r5).xyxw,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x00000000u,0x40000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0x00000000u,0xbf800000u)));r5.xyw=nativeValue93.xyw;
vec4 nativeValue94=((r5).xyxw)*((C_cb0[10]).yyyy);r5.xyw=nativeValue94.xyw;
vec4 nativeValue95=fma((r5).xywx,(C_cb0[22]).xxxx,(r1).xyzx);r1.xyz=nativeValue95.xyz;
vec4 nativeValue96=(-((r3).yyyx))+((C_cb0[162]).yyyx);r0.yw=nativeValue96.yw;
vec4 nativeValue97=((r0).yyyw)*((C_cb0[162]).wwwz);r0.yw=nativeValue97.yw;
vec4 nativeValue98=textureLod(C_t2_s2,((r0).ywyy).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r8.xyzw=nativeValue98.xyzw;
vec4 nativeValue99=textureLod(C_t3_s2,((r0).ywyy).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xzyw;r5.xyw=nativeValue99.xyw;
vec4 nativeValue100=sourceMax((r5).wwww,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu)));r0.y=nativeValue100.y;
vec4 nativeValue101=((r8).xyzw)/((r0).yyyy);r8.xyzw=nativeValue101.xyzw;
vec4 nativeValue102=((r5).yyyy)/((r0).yyyy);r0.y=nativeValue102.y;
vec4 nativeValue103=(-((r3).xyzx))+((r8).xyzx);r8.xyz=nativeValue103.xyz;
vec4 nativeValue104=vec4(dot(((r8).xyzx).xyz,((r8).xyzx).xyz));r0.w=nativeValue104.w;
vec4 nativeValue105=sqrt((r0).wwww);r0.w=nativeValue105.w;
vec4 nativeValue106=sourceMax((r0).yyyw,uintBitsToFloat(uvec4(0x00000000u,0x358637bdu,0x00000000u,0x358637bdu)));r0.yw=nativeValue106.yw;
vec4 nativeValue107=sourceMax((r8).wwww,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu)));r1.w=nativeValue107.w;
vec4 nativeValue108=((r0).wwww)/((r1).wwww);r1.w=nativeValue108.w;
vec4 nativeValue109=sourceMin((r1).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.w=nativeValue109.w;
vec4 nativeValue110=(-((r1).wwww))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.w=nativeValue110.w;
vec4 nativeValue111=log2((r1).wwww);r1.w=nativeValue111.w;
vec4 nativeValue112=((r0).yyyy)*((r1).wwww);r0.y=nativeValue112.y;
vec4 nativeValue113=exp2((r0).yyyy);r0.y=nativeValue113.y;
vec4 nativeValue114=((r0).yyyy)*((r5).xxxx);r0.y=nativeValue114.y;
vec4 nativeValue115=((r8).xyxz)/((r0).wwww);r5.xyw=nativeValue115.xyw;
vec4 nativeValue116=((r0).yyyy)*((r5).xyxw);r5.xyw=nativeValue116.xyw;
vec4 nativeValue117=((r5).xyxw)*((C_cb0[22]).xxxx);r5.xyw=nativeValue117.xyw;
vec4 nativeValue118=fma((r5).xywx,uintBitsToFloat(uvec4(0x3c23d70au,0x3c23d70au,0x3c23d70au,0x00000000u)),(r1).xyzx);r1.xyz=nativeValue118.xyz;
vec4 nativeValue119=(-((r7).xyzx))+((r1).xyzx);r1.xyz=nativeValue119.xyz;
vec4 nativeValue120=fma((r5).zzzz,(r1).xyzx,(r7).xyzx);r1.xyz=nativeValue120.xyz;
vec4 nativeValue121=((C_cb0[174]).xxxx)*((C_cb0[175]).xyzx);r5.xyz=nativeValue121.xyz;
vec4 nativeValue122=fma((r5).xyzx,uintBitsToFloat(uvec4(0xbe800000u,0xbe800000u,0xbe800000u,0x00000000u)),(r1).xyzx);r1.xyz=nativeValue122.xyz;
vec4 nativeValue123=sourceSat((uintBitsToFloat(uvec4(0x40400000u,0x40400000u,0x40400000u,0x40400000u)))*((C_cb0[176]).xxxx));r0.y=nativeValue123.y;
vec4 nativeValue124=(-((r0).yyyy))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue124.y;
vec4 nativeValue125=((r0).yyyy)*((r1).xyzx);r6.xyz=nativeValue125.xyz;
vec4 nativeValue126=fma((r6).xyzx,(C_cb0[144]).xxxx,(r3).xyzx);r3.xyz=nativeValue126.xyz;
vec4 nativeValue127=((r3).wwww)*((C_cb0[176]).xxxx);r0.y=nativeValue127.y;
vec4 nativeValue128=fma((r0).yyyy,uintBitsToFloat(uvec4(0x40c90fdbu,0x40c90fdbu,0x40c90fdbu,0x40c90fdbu)),(r4).xxxx);r4.x=nativeValue128.x;
uint nativeUavAddress129=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress129<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress129]=(r6).xyzw;
vec4 nativeValue130=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000001u,0x00000002u,0x00000003u)))));r0.yzw=nativeValue130.yzw;
uint nativeUavAddress131=(floatBitsToUint((r0).yyyy)).x;
if(nativeUavAddress131<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress131]=(r3).xyzw;
uint nativeUavAddress132=(floatBitsToUint((r0).zzzz)).x;
if(nativeUavAddress132<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress132]=(r4).xyzw;
vec4 nativeValue133=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.yzw=nativeValue133.yzw;
uint nativeUavAddress134=(floatBitsToUint((r0).wwww)).x;
if(nativeUavAddress134<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress134]=(r2).xyzw;
}
return;
}

void main(){d2SourceCompute();}
