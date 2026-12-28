#version 430
layout(local_size_x=64,local_size_y=1,local_size_z=1)in;
uniform vec4 C_cb0[158];
uniform vec4 C_cb9[32];
uniform vec4 C_cb10[1];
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
vec4 r0,r1,r2,r3,r4,r5,r6,r7,r8;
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
vec4 nativeValue11=sourceLoad_t0(floatBitsToUint((r2).zzzz)).xyzw;r2.xy=nativeValue11.xy;
vec4 nativeValue12=(uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)))+((C_cb10[0]).xxxx);r0.y=nativeValue12.y;
vec4 nativeValue13=intBitsToFloat(sourceFtoi((r0).yyyy));r0.y=nativeValue13.y;
vec4 nativeValue14=intBitsToFloat(sourceFtoi((C_cb0[23]).xxxx));r0.w=nativeValue14.w;
vec4 nativeValue15=uintBitsToFloat((floatBitsToUint((r0).wwww))+(floatBitsToUint((r0).yyyy)));r0.y=nativeValue15.y;
vec4 nativeValue16=((C_cb0[22]).xxxx)/((r4).wwww);r0.w=nativeValue16.w;
vec4 nativeValue17=sourceSat((r3).wwww);r5.x=nativeValue17.x;
vec4 nativeValue18=fma((r5).xxxx,uintBitsToFloat(uvec4(0x40b9bd38u,0x3e43543bu,0x40c0b60bu,0x3e2aaac1u)),uintBitsToFloat(uvec4(0x00000000u,0x3f5c5a2du,0x00000000u,0x3f60da6eu)));r6.xyzw=nativeValue18.xyzw;
vec4 nativeValue19=uintBitsToFloat(uvec4(greaterThanEqual((r5).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x3e1d0353u,0x3f3ae148u,0x3f800000u))))*0xffffffffu);r7.xyzw=nativeValue19.xyzw;
vec4 nativeValue20=uintBitsToFloat((floatBitsToUint((r7).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r7.xyzw=nativeValue20.xyzw;
vec4 nativeValue21=((r7).yyzw)+((r7).xxyz);r5.yzw=nativeValue21.yzw;
vec4 nativeValue22=((r5).yyzw)+(uintBitsToFloat(uvec4(0x00000000u,0x358637bdu,0x358637bdu,0x358637bdu)));r5.yzw=nativeValue22.yzw;
vec4 nativeValue23=((r5).yyzw)*(uintBitsToFloat(uvec4(0x00000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r5.yzw=nativeValue23.yzw;
vec4 nativeValue24=fract((r5).yyzw);r5.yzw=nativeValue24.yzw;
vec4 nativeValue25=((r6).xxyx)*((r5).yyzy);r5.yz=nativeValue25.yz;
vec4 nativeValue26=((r5).yyzy)*(uintBitsToFloat(uvec4(0x00000000u,0x40000000u,0x40000000u,0x00000000u)));r5.yz=nativeValue26.yz;
vec4 nativeValue27=((r5).zzzz)+((r5).yyyy);r5.y=nativeValue27.y;
vec4 nativeValue28=fma((r5).wwww,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r5).yyyy);r5.y=nativeValue28.y;
vec4 nativeValue29=fma((r7).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r5).yyyy);r5.y=nativeValue29.y;
vec4 nativeValue30=sourceMin((r5).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r5.y=nativeValue30.y;
vec4 nativeValue31=fma((r5).yyyy,uintBitsToFloat(uvec4(0x3ecccccdu,0x3ecccccdu,0x3ecccccdu,0x3ecccccdu)),uintBitsToFloat(uvec4(0x3dcccccdu,0x3dcccccdu,0x3dcccccdu,0x3dcccccdu)));r5.y=nativeValue31.y;
vec4 nativeValue32=uintBitsToFloat(uvec4(greaterThanEqual((r5).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x3e19999au,0x3f3ae148u,0x3f800000u))))*0xffffffffu);r7.xyzw=nativeValue32.xyzw;
vec4 nativeValue33=uintBitsToFloat((floatBitsToUint((r7).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r7.xyzw=nativeValue33.xyzw;
vec4 nativeValue34=((r7).yyzw)+((r7).xxyz);r5.xzw=nativeValue34.xzw;
vec4 nativeValue35=((r5).xxzw)+(uintBitsToFloat(uvec4(0x358637bdu,0x00000000u,0x358637bdu,0x358637bdu)));r5.xzw=nativeValue35.xzw;
vec4 nativeValue36=((r5).xxzw)*(uintBitsToFloat(uvec4(0x3f000000u,0x00000000u,0x3f000000u,0x3f000000u)));r5.xzw=nativeValue36.xzw;
vec4 nativeValue37=fract((r5).xxzw);r5.xzw=nativeValue37.xzw;
vec4 nativeValue38=((r6).zzwz)*((r5).xxzx);r5.xz=nativeValue38.xz;
vec4 nativeValue39=((r5).xxzx)*(uintBitsToFloat(uvec4(0x40000000u,0x00000000u,0x40000000u,0x00000000u)));r5.xz=nativeValue39.xz;
vec4 nativeValue40=((r5).zzzz)+((r5).xxxx);r5.x=nativeValue40.x;
vec4 nativeValue41=fma((r5).wwww,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r5).xxxx);r5.x=nativeValue41.x;
vec4 nativeValue42=fma((r7).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r5).xxxx);r5.x=nativeValue42.x;
vec4 nativeValue43=sourceMin((r5).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r5.x=nativeValue43.x;
vec4 nativeValue44=fma((r5).xxxx,uintBitsToFloat(uvec4(0x3f666666u,0x3f666666u,0x3f666666u,0x3f666666u)),uintBitsToFloat(uvec4(0x3dcccccdu,0x3dcccccdu,0x3dcccccdu,0x3dcccccdu)));r5.x=nativeValue44.x;
vec4 nativeValue45=sourceSat((r2).yyyy);r5.z=nativeValue45.z;
vec4 nativeValue46=fma((r5).zzzz,uintBitsToFloat(uvec4(0x3e088ca4u,0xc1ac0d36u,0x3e03482cu,0xc238a3a2u)),uintBitsToFloat(uvec4(0x3eadf6dcu,0x4260e75eu,0x00000000u,0x41470b82u)));r6.xyzw=nativeValue46.xyzw;
vec4 nativeValue47=((r5).zzzz)*((r5).zzzz);r5.w=nativeValue47.w;
vec4 nativeValue48=fma((r6).xyxx,(r5).wwww,(r6).zwzz);r6.xy=nativeValue48.xy;
vec4 nativeValue49=uintBitsToFloat(uvec4(greaterThanEqual((r5).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x3f317e46u,0x3f800000u,0x00000000u))))*0xffffffffu);r7.xyz=nativeValue49.xyz;
vec4 nativeValue50=uintBitsToFloat((floatBitsToUint((r7).xyxz))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x3f800000u)))));r7.xyw=nativeValue50.xyw;
vec4 nativeValue51=((r7).ywwy)+((r7).xywx);r7.xyz=nativeValue51.xyz;
vec4 nativeValue52=((r7).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r7.xyz=nativeValue52.xyz;
vec4 nativeValue53=((r7).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r7.xyz=nativeValue53.xyz;
vec4 nativeValue54=fract((r7).xyzx);r7.xyz=nativeValue54.xyz;
vec4 nativeValue55=((r6).xxxy)*((r7).xxxy);r5.zw=nativeValue55.zw;
vec4 nativeValue56=((r5).zzzw)*(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x40000000u,0x40000000u)));r5.zw=nativeValue56.zw;
vec4 nativeValue57=((r5).wwww)+((r5).zzzz);r5.z=nativeValue57.z;
vec4 nativeValue58=fma((r7).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r5).zzzz);r5.z=nativeValue58.z;
vec4 nativeValue59=sourceSat(fma((r7).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r5).zzzz));r5.z=nativeValue59.z;
vec4 nativeValue60=fma((r5).zzzz,uintBitsToFloat(uvec4(0x41000000u,0x41000000u,0x41000000u,0x41000000u)),uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)));r5.z=nativeValue60.z;
vec4 nativeValue61=sourceSat((C_cb0[4]).wwww);r5.w=nativeValue61.w;
vec4 nativeValue62=fma((r5).wwww,uintBitsToFloat(uvec4(0x3f300fdcu,0xc127fb94u,0x00000000u,0xc16013a6u)),uintBitsToFloat(uvec4(0x3e1c64bbu,0x41b60197u,0x00000000u,0x40303023u)));r6.xyzw=nativeValue62.xyzw;
vec4 nativeValue63=((r5).wwww)*((r5).wwww);r7.x=nativeValue63.x;
vec4 nativeValue64=fma((r6).xyxx,(r7).xxxx,(r6).zwzz);r6.xy=nativeValue64.xy;
vec4 nativeValue65=uintBitsToFloat(uvec4(greaterThanEqual((r5).wwww,uintBitsToFloat(uvec4(0x00000000u,0x3ef7776cu,0x3f800000u,0x00000000u))))*0xffffffffu);r7.xyz=nativeValue65.xyz;
vec4 nativeValue66=uintBitsToFloat((floatBitsToUint((r7).xyxz))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x3f800000u)))));r7.xyw=nativeValue66.xyw;
vec4 nativeValue67=((r7).ywwy)+((r7).xywx);r7.xyz=nativeValue67.xyz;
vec4 nativeValue68=((r7).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r7.xyz=nativeValue68.xyz;
vec4 nativeValue69=((r7).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r7.xyz=nativeValue69.xyz;
vec4 nativeValue70=fract((r7).xyzx);r7.xyz=nativeValue70.xyz;
vec4 nativeValue71=((r6).xyxx)*((r7).xyxx);r6.xy=nativeValue71.xy;
vec4 nativeValue72=((r6).xyxx)*(uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x00000000u,0x00000000u)));r6.xy=nativeValue72.xy;
vec4 nativeValue73=((r6).yyyy)+((r6).xxxx);r5.w=nativeValue73.w;
vec4 nativeValue74=fma((r7).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r5).wwww);r5.w=nativeValue74.w;
vec4 nativeValue75=sourceSat(fma((r7).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r5).wwww));r5.w=nativeValue75.w;
vec4 nativeValue76=((r5).wwww)*((r5).zzzz);r5.z=nativeValue76.z;
vec4 nativeValue77=((r0).wwww)+((r3).wwww);r6.w=nativeValue77.w;
vec4 nativeValue78=((C_cb0[26]).xyzx)*((C_cb9[int(floatBitsToInt(r0).y)+0]).yyyy);r7.xyz=nativeValue78.xyz;
vec4 nativeValue79=fma((C_cb0[25]).xyzx,(C_cb9[int(floatBitsToInt(r0).y)+0]).xxxx,(r7).xyzx);r7.xyz=nativeValue79.xyz;
vec4 nativeValue80=fma((C_cb0[27]).xyzx,(C_cb9[int(floatBitsToInt(r0).y)+0]).zzzz,(r7).xyzx);r7.xyz=nativeValue80.xyz;
vec4 nativeValue81=((r7).xyzx)+((C_cb0[28]).xyzx);r7.xyz=nativeValue81.xyz;
vec4 nativeValue82=(-((r3).xyzx))+((r7).xyzx);r7.xyz=nativeValue82.xyz;
vec4 nativeValue83=vec4(dot(((r7).xyzx).xyz,((r7).xyzx).xyz));r0.y=nativeValue83.y;
vec4 nativeValue84=sqrt((r0).yyyy);r0.w=nativeValue84.w;
vec4 nativeValue85=log2((r0).wwww);r0.w=nativeValue85.w;
vec4 nativeValue86=((r0).wwww)*(uintBitsToFloat(uvec4(0xbf19999au,0xbf19999au,0xbf19999au,0xbf19999au)));r0.w=nativeValue86.w;
vec4 nativeValue87=exp2((r0).wwww);r0.w=nativeValue87.w;
vec4 nativeValue88=sourceMin((r0).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.w=nativeValue88.w;
vec4 nativeValue89=inversesqrt((r0).yyyy);r0.y=nativeValue89.y;
vec4 nativeValue90=((r0).yyyy)*((r7).xyzx);r7.xyz=nativeValue90.xyz;
vec4 nativeValue91=((r7).xyzx)*(uintBitsToFloat(uvec4(0x3c23d70au,0x3c23d70au,0x3c23d70au,0x00000000u)));r8.xyz=nativeValue91.xyz;
vec4 nativeValue92=fma(-((r5).xxxx),(r0).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue92.y;
vec4 nativeValue93=((r5).yyyy)*((C_cb0[22]).xxxx);r0.w=nativeValue93.w;
vec4 nativeValue94=log2((r0).yyyy);r0.y=nativeValue94.y;
vec4 nativeValue95=((r0).yyyy)*((r0).wwww);r0.y=nativeValue95.y;
vec4 nativeValue96=exp2((r0).yyyy);r0.y=nativeValue96.y;
vec4 nativeValue97=sourceMin((r0).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue97.y;
vec4 nativeValue98=fma(-((r7).xyxz),uintBitsToFloat(uvec4(0x3c23d70au,0x3c23d70au,0x00000000u,0x3c23d70au)),(r1).xyxz);r5.xyw=nativeValue98.xyw;
vec4 nativeValue99=fma((r0).yyyy,(r5).xyxw,(r8).xyxz);r5.xyw=nativeValue99.xyw;
vec4 nativeValue100=sourceSat(((r5).zzzz)*((C_cb0[157]).xxxx));r0.y=nativeValue100.y;
vec4 nativeValue101=(-((r0).yyyy))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue101.y;
vec4 nativeValue102=((r0).yyyy)*((r5).xywx);r1.xyz=nativeValue102.xyz;
vec4 nativeValue103=fma((r1).xyzx,(C_cb0[148]).xxxx,(r3).xyzx);r6.xyz=nativeValue103.xyz;
vec4 nativeValue104=((r4).xxxx)*((C_cb0[157]).xxxx);r0.y=nativeValue104.y;
vec4 nativeValue105=fma((r0).yyyy,uintBitsToFloat(uvec4(0x40c90fdbu,0x40c90fdbu,0x40c90fdbu,0x40c90fdbu)),(r4).yyyy);r4.y=nativeValue105.y;
uint nativeUavAddress106=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress106<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress106]=(r1).xyzw;
vec4 nativeValue107=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000001u,0x00000002u,0x00000003u)))));r0.yzw=nativeValue107.yzw;
uint nativeUavAddress108=(floatBitsToUint((r0).yyyy)).x;
if(nativeUavAddress108<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress108]=(r6).xyzw;
uint nativeUavAddress109=(floatBitsToUint((r0).zzzz)).x;
if(nativeUavAddress109<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress109]=(r4).xyzw;
vec4 nativeValue110=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.zw=nativeValue110.zw;
uint nativeUavAddress111=(floatBitsToUint((r0).wwww)).x;
if(nativeUavAddress111<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress111]=(r2).xyzw;
}
return;
}

void main(){d2SourceCompute();}
