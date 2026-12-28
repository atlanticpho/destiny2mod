#version 430
layout(local_size_x=64,local_size_y=1,local_size_z=1)in;
uniform vec4 C_cb0[169];
uniform vec4 C_cb12[8];
uniform vec4 C_cb9[64];
uniform vec4 C_cb10[2];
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
vec4 nativeValue5=uintBitsToFloat((floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx))<<(floatBitsToUint(uintBitsToFloat(uvec4(0x00000002u,0x00000002u,0x00000002u,0x00000002u)))&uvec4(31u)));r0.z=nativeValue5.z;
vec4 nativeValue6=uintBitsToFloat((floatBitsToUint((r0).zzzz))+(floatBitsToUint((r0).xyxx)));r0.xy=nativeValue6.xy;
vec4 nativeValue7=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000000u)))));r1.xyz=nativeValue7.xyz;
vec4 nativeValue8=sourceLoad_t0(floatBitsToUint((r1).xxxx)).xyzw;r2.xyzw=nativeValue8.xyzw;
vec4 nativeValue9=sourceLoad_t0(floatBitsToUint((r1).yyyy)).xyzw;r3.xyzw=nativeValue9.xyzw;
vec4 nativeValue10=sourceLoad_t0(floatBitsToUint((r0).yyyy)).xywz;r1.xyw=nativeValue10.xyw;
vec4 nativeValue11=sourceLoad_t0(floatBitsToUint((r1).zzzz)).xyzw;r4.xyzw=nativeValue11.xyzw;
vec4 nativeValue12=(uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)))+((C_cb10[0]).xxxx);r0.y=nativeValue12.y;
vec4 nativeValue13=intBitsToFloat(sourceFtoi((r0).yyyy));r0.y=nativeValue13.y;
vec4 nativeValue14=intBitsToFloat(sourceFtoi((C_cb0[23]).xxxx));r0.w=nativeValue14.w;
vec4 nativeValue15=uintBitsToFloat((floatBitsToUint((r0).wwww))+(floatBitsToUint((r0).yyyy)));r0.y=nativeValue15.y;
vec4 nativeValue16=(uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)))+((C_cb10[1]).xxxx);r0.w=nativeValue16.w;
vec4 nativeValue17=intBitsToFloat(sourceFtoi((r0).wwww));r0.w=nativeValue17.w;
vec4 nativeValue18=uintBitsToFloat(uvec4(lessThan((C_cb0[23]).xxxx,(C_cb0[24]).xxxx))*0xffffffffu);r1.z=nativeValue18.z;
vec4 nativeValue19=uintBitsToFloat((floatBitsToUint((r1).zzzz))&(floatBitsToUint((C_cb0[23]).xxxx)));r1.z=nativeValue19.z;
vec4 nativeValue20=intBitsToFloat(sourceFtoi((r1).zzzz));r1.z=nativeValue20.z;
vec4 nativeValue21=uintBitsToFloat((floatBitsToUint((r0).wwww))+(floatBitsToUint((r1).zzzz)));r0.w=nativeValue21.w;
vec4 nativeValue22=((C_cb0[22]).xxxx)/((r4).xxxx);r1.z=nativeValue22.z;
vec4 nativeValue23=sourceSat((C_cb0[4]).xxxx);r5.x=nativeValue23.x;
vec4 nativeValue24=fma((r5).xxxx,uintBitsToFloat(uvec4(0xbec79e17u,0x424ea59au,0x00000000u,0x42cd19d8u)),uintBitsToFloat(uvec4(0x3e84bee8u,0xc300c48fu,0x3f800000u,0xc1cb8e13u)));r6.xyzw=nativeValue24.xyzw;
vec4 nativeValue25=((r5).xxxx)*((r5).xxxx);r5.y=nativeValue25.y;
vec4 nativeValue26=fma((r6).xxyx,(r5).yyyy,(r6).zzwz);r5.yz=nativeValue26.yz;
vec4 nativeValue27=uintBitsToFloat(uvec4(greaterThanEqual((r5).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x3f2a3d71u,0x3f800000u,0x00000000u))))*0xffffffffu);r6.xyz=nativeValue27.xyz;
vec4 nativeValue28=uintBitsToFloat((floatBitsToUint((r6).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r6.xyz=nativeValue28.xyz;
vec4 nativeValue29=((r6).yyyz)+((r6).xxxy);r5.xw=nativeValue29.xw;
vec4 nativeValue30=((r5).xxxw)+(uintBitsToFloat(uvec4(0x358637bdu,0x00000000u,0x00000000u,0x358637bdu)));r5.xw=nativeValue30.xw;
vec4 nativeValue31=((r5).xxxw)*(uintBitsToFloat(uvec4(0x3f000000u,0x00000000u,0x00000000u,0x3f000000u)));r5.xw=nativeValue31.xw;
vec4 nativeValue32=fract((r5).xxxw);r5.xw=nativeValue32.xw;
vec4 nativeValue33=((r5).yzyy)*((r5).xwxx);r5.xy=nativeValue33.xy;
vec4 nativeValue34=((r5).xyxx)+((r5).xyxx);r5.xy=nativeValue34.xy;
vec4 nativeValue35=sourceSat(((r5).yyyy)+((r5).xxxx));r5.x=nativeValue35.x;
vec4 nativeValue36=fma((r5).xxxx,uintBitsToFloat(uvec4(0x42a00000u,0x42a00000u,0x42a00000u,0x42a00000u)),uintBitsToFloat(uvec4(0xc2c80000u,0xc2c80000u,0xc2c80000u,0xc2c80000u)));r5.x=nativeValue36.x;
vec4 nativeValue37=sourceSat((r2).wwww);r5.y=nativeValue37.y;
vec4 nativeValue38=fma((r5).yyyy,uintBitsToFloat(uvec4(0x00000000u,0xbc82f0e1u,0xc0aa0000u,0xbee47d5fu)),uintBitsToFloat(uvec4(0x00000000u,0x3e7d0a67u,0x3f800000u,0x3e5c4e2fu)));r6.xyzw=nativeValue38.xyzw;
vec4 nativeValue39=((r5).yyyy)*((r5).yyyy);r5.z=nativeValue39.z;
vec4 nativeValue40=fma((r6).xxxy,(r5).zzzz,(r6).zzzw);r5.zw=nativeValue40.zw;
vec4 nativeValue41=uintBitsToFloat(uvec4(greaterThanEqual((r5).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3e23d70au,0x3f800000u,0x00000000u))))*0xffffffffu);r6.xyz=nativeValue41.xyz;
vec4 nativeValue42=uintBitsToFloat((floatBitsToUint((r6).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r6.xyz=nativeValue42.xyz;
vec4 nativeValue43=((r6).yzyy)+((r6).xyxx);r6.xy=nativeValue43.xy;
vec4 nativeValue44=((r6).xyxx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x00000000u,0x00000000u)));r6.xy=nativeValue44.xy;
vec4 nativeValue45=((r6).xyxx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x00000000u,0x00000000u)));r6.xy=nativeValue45.xy;
vec4 nativeValue46=fract((r6).xyxx);r6.xy=nativeValue46.xy;
vec4 nativeValue47=((r5).zzwz)*((r6).xxyx);r5.yz=nativeValue47.yz;
vec4 nativeValue48=((r5).yyzy)+((r5).yyzy);r5.yz=nativeValue48.yz;
vec4 nativeValue49=sourceSat(((r5).zzzz)+((r5).yyyy));r5.y=nativeValue49.y;
vec4 nativeValue50=fma((r5).yyyy,uintBitsToFloat(uvec4(0x3f4ccccdu,0x3f4ccccdu,0x3f4ccccdu,0x3f4ccccdu)),uintBitsToFloat(uvec4(0x3e4ccccdu,0x3e4ccccdu,0x3e4ccccdu,0x3e4ccccdu)));r5.y=nativeValue50.y;
vec4 nativeValue51=((r5).yyyy)*((r5).xxxx);r5.x=nativeValue51.x;
vec4 nativeValue52=((r1).zzzz)+((r2).wwww);r6.w=nativeValue52.w;
vec4 nativeValue53=fma((r2).xxyz,uintBitsToFloat(uvec4(0x00000000u,0x3f000000u,0x3f000000u,0x3f000000u)),uintBitsToFloat(uvec4(0x00000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r5.yzw=nativeValue53.yzw;
vec4 nativeValue54=textureLod(C_t1_s1,((r5).yzwy).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).wxyz;r5.yzw=nativeValue54.yzw;
vec4 nativeValue55=fma((r5).yyzw,uintBitsToFloat(uvec4(0x00000000u,0x40000000u,0x40000000u,0x40000000u)),uintBitsToFloat(uvec4(0x00000000u,0xbf800000u,0xbf800000u,0xbf800000u)));r5.yzw=nativeValue55.yzw;
vec4 nativeValue56=((r5).yyzw)*((C_cb0[22]).xxxx);r5.yzw=nativeValue56.yzw;
vec4 nativeValue57=fma((r5).yyzw,uintBitsToFloat(uvec4(0x00000000u,0x41700000u,0x41700000u,0x41700000u)),(r1).xxyw);r5.yzw=nativeValue57.yzw;
vec4 nativeValue58=(uintBitsToFloat(uvec4(0x3f800000u,0xbf800000u,0x3f800000u,0x00000000u)))*((C_cb9[int(floatBitsToInt(r0).y)+32]).zywz);r7.xyz=nativeValue58.xyz;
vec4 nativeValue59=((r7).xyzx)*((C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz);r7.xyz=nativeValue59.xyz;
vec4 nativeValue60=(uintBitsToFloat(uvec4(0xbf800000u,0x3f800000u,0x3f800000u,0x00000000u)))*((C_cb9[int(floatBitsToInt(r0).y)+32]).ywzy);r8.xyz=nativeValue60.xyz;
vec4 nativeValue61=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy,(r8).xyzx,-((r7).xyzx));r7.xyz=nativeValue61.xyz;
vec4 nativeValue62=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0xbf800000u,0x00000000u)))*((C_cb9[int(floatBitsToInt(r0).y)+32]).wzyw);r8.xyz=nativeValue62.xyz;
vec4 nativeValue63=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r8).xyzx,(r7).xyzx);r7.xyz=nativeValue63.xyz;
vec4 nativeValue64=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).xxxx,(C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx,(r7).xyzx);r7.xyz=nativeValue64.xyz;
vec4 nativeValue65=((r7).yyyy)*((C_cb0[26]).zxyz);r8.xyz=nativeValue65.xyz;
vec4 nativeValue66=fma((C_cb0[25]).zxzy,(r7).xxxx,(r8).xyxz);r7.xyw=nativeValue66.xyw;
vec4 nativeValue67=fma((C_cb0[27]).zxyz,(r7).zzzz,(r7).xywx);r7.xyz=nativeValue67.xyz;
vec4 nativeValue68=((C_cb0[26]).yzxy)*((C_cb9[int(floatBitsToInt(r0).y)+0]).yyyy);r8.xyz=nativeValue68.xyz;
vec4 nativeValue69=fma((C_cb0[25]).yzxy,(C_cb9[int(floatBitsToInt(r0).y)+0]).xxxx,(r8).xyzx);r8.xyz=nativeValue69.xyz;
vec4 nativeValue70=fma((C_cb0[27]).yzxy,(C_cb9[int(floatBitsToInt(r0).y)+0]).zzzz,(r8).xyzx);r8.xyz=nativeValue70.xyz;
vec4 nativeValue71=((r8).xyzx)+((C_cb0[28]).yzxy);r8.xyz=nativeValue71.xyz;
vec4 nativeValue72=((r2).yzxy)+(-((r8).xyzx));r8.xyz=nativeValue72.xyz;
vec4 nativeValue73=vec4(dot(((r8).xyzx).xyz,((r8).xyzx).xyz));r0.y=nativeValue73.y;
vec4 nativeValue74=sqrt((r0).yyyy);r0.y=nativeValue74.y;
vec4 nativeValue75=((r0).yyyy)+(uintBitsToFloat(uvec4(0xbdcccccdu,0xbdcccccdu,0xbdcccccdu,0xbdcccccdu)));r0.y=nativeValue75.y;
vec4 nativeValue76=((C_cb0[7]).xxxx)*((C_cb0[22]).xxxx);r1.z=nativeValue76.z;
vec4 nativeValue77=vec4(dot((-((r8).xyzx)).xyz,(-((r8).xyzx)).xyz));r2.w=nativeValue77.w;
vec4 nativeValue78=inversesqrt((r2).wwww);r2.w=nativeValue78.w;
vec4 nativeValue79=((r2).wwww)*(-((r8).zxyz));r9.xyz=nativeValue79.xyz;
vec4 nativeValue80=((r1).zzzz)*((r9).xyzx);r9.xyz=nativeValue80.xyz;
vec4 nativeValue81=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),(r0).yyyy))*0xffffffffu);r1.z=nativeValue81.z;
vec4 nativeValue82=uintBitsToFloat(uvec4(lessThan((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r0.y=nativeValue82.y;
vec4 nativeValue83=uintBitsToFloat(((uvec4(0u)-floatBitsToUint((r1).zzzz)))+(floatBitsToUint((r0).yyyy)));r0.y=nativeValue83.y;
vec4 nativeValue84=vec4(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r0).yyyy))));r0.y=nativeValue84.y;
vec4 nativeValue85=((r7).xyzx)*((r8).xyzx);r10.xyz=nativeValue85.xyz;
vec4 nativeValue86=fma((r7).zxyz,(r8).yzxy,-((r10).xyzx));r7.xyz=nativeValue86.xyz;
vec4 nativeValue87=vec4(dot(((r7).xyzx).xyz,((r7).xyzx).xyz));r1.z=nativeValue87.z;
vec4 nativeValue88=inversesqrt((r1).zzzz);r1.z=nativeValue88.z;
vec4 nativeValue89=((r1).zzzz)*((r7).xyzx);r7.xyz=nativeValue89.xyz;
vec4 nativeValue90=((r5).xxxx)*((C_cb0[22]).xxxx);r1.z=nativeValue90.z;
vec4 nativeValue91=((r1).zzzz)*((r7).xyzx);r7.xyz=nativeValue91.xyz;
vec4 nativeValue92=fma((r9).xyzx,(r0).yyyy,(r7).xyzx);r7.xyz=nativeValue92.xyz;
vec4 nativeValue93=((r1).xywx)+((r7).xyzx);r1.xyz=nativeValue93.xyz;
vec4 nativeValue94=(-((r5).yzwy))+((r1).xyzx);r1.xyz=nativeValue94.xyz;
vec4 nativeValue95=fma((r1).xyzx,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)),(r5).yzwy);r1.xyz=nativeValue95.xyz;
vec4 nativeValue96=sourceSat((uintBitsToFloat(uvec4(0x40400000u,0x40400000u,0x40400000u,0x40400000u)))*((C_cb0[168]).xxxx));r0.y=nativeValue96.y;
vec4 nativeValue97=(-((r0).yyyy))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue97.y;
vec4 nativeValue98=((r0).yyyy)*((r1).xyzx);r1.xyz=nativeValue98.xyz;
vec4 nativeValue99=fma((r1).xyzx,(C_cb0[149]).xxxx,(r2).xyzx);r6.xyz=nativeValue99.xyz;
vec4 nativeValue100=((r3).xxxx)*((C_cb0[168]).xxxx);r0.y=nativeValue100.y;
vec4 nativeValue101=fma((r0).yyyy,uintBitsToFloat(uvec4(0x40c90fdbu,0x40c90fdbu,0x40c90fdbu,0x40c90fdbu)),(r3).yyyy);r3.y=nativeValue101.y;
vec4 nativeValue102=((r6).zxyz)*(-((C_cb9[int(floatBitsToInt(r0).w)+32]).yzxy));r2.xyz=nativeValue102.xyz;
vec4 nativeValue103=fma((r6).yzxy,-((C_cb9[int(floatBitsToInt(r0).w)+32]).zxyz),-((r2).xyzx));r2.xyz=nativeValue103.xyz;
vec4 nativeValue104=vec4(dot(((r6).xyzx).xyz,(-((C_cb9[int(floatBitsToInt(r0).w)+32]).xyzx)).xyz));r0.y=nativeValue104.y;
vec4 nativeValue105=-((r0).yyyy);r2.w=nativeValue105.w;
vec4 nativeValue106=((r6).xyzx)*((C_cb9[int(floatBitsToInt(r0).w)+32]).wwww);r5.xyz=nativeValue106.xyz;
vec4 nativeValue107=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r5.w=nativeValue107.w;
vec4 nativeValue108=((r2).xyzw)+((r5).xyzw);r2.xyzw=nativeValue108.xyzw;
vec4 nativeValue109=((r2).yzxy)*((C_cb9[int(floatBitsToInt(r0).w)+32]).zxyz);r5.xyz=nativeValue109.xyz;
vec4 nativeValue110=fma((C_cb9[int(floatBitsToInt(r0).w)+32]).yzxy,(r2).zxyz,-((r5).xyzx));r5.xyz=nativeValue110.xyz;
vec4 nativeValue111=fma((C_cb9[int(floatBitsToInt(r0).w)+32]).wwww,(r2).xyzx,(r5).xyzx);r2.xyz=nativeValue111.xyz;
vec4 nativeValue112=fma((r2).wwww,(C_cb9[int(floatBitsToInt(r0).w)+32]).xyzx,(r2).xyzx);r2.xyz=nativeValue112.xyz;
vec4 nativeValue113=((r2).xyzx)+((C_cb9[int(floatBitsToInt(r0).w)+0]).xyzx);r2.xyz=nativeValue113.xyz;
vec4 nativeValue114=((r2).xyzx)+(-((C_cb12[7]).xyzx));r2.xyz=nativeValue114.xyz;
vec4 nativeValue115=vec4(dot(((r2).xyzx).xyz,((r2).xyzx).xyz));r0.y=nativeValue115.y;
vec4 nativeValue116=sqrt((r0).yyyy);r1.w=nativeValue116.w;
uint nativeUavAddress117=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress117<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress117]=(r1).xyzw;
vec4 nativeValue118=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000001u,0x00000002u,0x00000003u)))));r0.yzw=nativeValue118.yzw;
uint nativeUavAddress119=(floatBitsToUint((r0).yyyy)).x;
if(nativeUavAddress119<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress119]=(r6).xyzw;
uint nativeUavAddress120=(floatBitsToUint((r0).zzzz)).x;
if(nativeUavAddress120<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress120]=(r3).xyzw;
uint nativeUavAddress121=(floatBitsToUint((r0).wwww)).x;
if(nativeUavAddress121<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress121]=(r4).xyzw;
}
return;
}

void main(){d2SourceCompute();}
