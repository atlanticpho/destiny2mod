#version 430
layout(local_size_x=64,local_size_y=1,local_size_z=1)in;
uniform vec4 C_cb0[91];
uniform vec4 C_cb13[1];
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
vec4 r0,r1,r2,r3,r4,r5,r6,r7,r8,r9,r10,r11,r12;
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
vec4 nativeValue12=sourceSat((r5).yyyy);r6.z=nativeValue12.z;
vec4 nativeValue13=(uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)))+((C_cb13[0]).xxxx);r0.y=nativeValue13.y;
vec4 nativeValue14=roundEven((r0).yyyy);r0.z=nativeValue14.z;
vec4 nativeValue15=(-((r0).zzzz))+((r0).yyyy);r0.y=nativeValue15.y;
vec4 nativeValue16=fma(abs((r0).yyyy),uintBitsToFloat(uvec4(0xc1800000u,0xc1800000u,0xc1800000u,0xc1800000u)),uintBitsToFloat(uvec4(0x41000000u,0x41000000u,0x41000000u,0x41000000u)));r0.z=nativeValue16.z;
vec4 nativeValue17=((r0).zzzz)*((r0).yyyy);r0.y=nativeValue17.y;
vec4 nativeValue18=fma(abs((r0).yyyy),uintBitsToFloat(uvec4(0x3e666666u,0x3e666666u,0x3e666666u,0x3e666666u)),uintBitsToFloat(uvec4(0x3f466666u,0x3f466666u,0x3f466666u,0x3f466666u)));r0.z=nativeValue18.z;
vec4 nativeValue19=((r0).zzzz)*((r0).yyyy);r0.y=nativeValue19.y;
vec4 nativeValue20=sourceSat(fma((r0).yyyy,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)),uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u))));r0.y=nativeValue20.y;
vec4 nativeValue21=fma((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0xbf800000u,0x3f800000u)),uintBitsToFloat(uvec4(0x00000000u,0x3f800000u,0x3f800000u,0x00000000u)));r0.yzw=nativeValue21.yzw;
vec4 nativeValue22=fma((C_cb13[0]).xxxx,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)));r7.x=nativeValue22.x;
vec4 nativeValue23=roundEven((r7).xxxx);r7.y=nativeValue23.y;
vec4 nativeValue24=(-((r7).yyyy))+((r7).xxxx);r7.x=nativeValue24.x;
vec4 nativeValue25=fma(abs((r7).xxxx),uintBitsToFloat(uvec4(0xc1800000u,0xc1800000u,0xc1800000u,0xc1800000u)),uintBitsToFloat(uvec4(0x41000000u,0x41000000u,0x41000000u,0x41000000u)));r7.y=nativeValue25.y;
vec4 nativeValue26=((r7).yyyy)*((r7).xxxx);r7.x=nativeValue26.x;
vec4 nativeValue27=fma(abs((r7).xxxx),uintBitsToFloat(uvec4(0x3e666666u,0x3e666666u,0x3e666666u,0x3e666666u)),uintBitsToFloat(uvec4(0x3f466666u,0x3f466666u,0x3f466666u,0x3f466666u)));r7.y=nativeValue27.y;
vec4 nativeValue28=((r7).yyyy)*((r7).xxxx);r7.x=nativeValue28.x;
vec4 nativeValue29=sourceSat(fma((r7).xxxx,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)),uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u))));r7.x=nativeValue29.x;
vec4 nativeValue30=fma((r7).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x00000000u,0x3f800000u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0x3f800000u,0x00000000u,0x00000000u)));r7.xyz=nativeValue30.xyz;
vec4 nativeValue31=(-((r6).zzzz))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r7.w=nativeValue31.w;
vec4 nativeValue32=(-((r0).yzwy))+((r7).xyzx);r7.xyz=nativeValue32.xyz;
vec4 nativeValue33=fma((r7).wwww,(r7).xxyz,(r0).yyzw);r0.yzw=nativeValue33.yzw;
vec4 nativeValue34=sourceSat((r4).xxxx);r7.x=nativeValue34.x;
vec4 nativeValue35=fma((r7).xxxx,uintBitsToFloat(uvec4(0x00000000u,0xbe312381u,0xc00a3d71u,0x3ec1bac3u)),uintBitsToFloat(uvec4(0x00000000u,0x3faa9f51u,0x3f800000u,0xbfb06eb1u)));r7.yzw=nativeValue35.yzw;
vec4 nativeValue36=((r7).xxxx)*((r7).xxxx);r8.x=nativeValue36.x;
vec4 nativeValue37=sourceSat(fma((r7).yyyy,(r8).xxxx,(r7).zzzz));r7.y=nativeValue37.y;
vec4 nativeValue38=((r0).yyzw)+(uintBitsToFloat(uvec4(0x00000000u,0xbf800000u,0xbf800000u,0xbf800000u)));r0.yzw=nativeValue38.yzw;
vec4 nativeValue39=fma((r7).yyyy,(r0).yzwy,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)));r9.xyz=nativeValue39.xyz;
vec4 nativeValue40=fma((r6).zzzz,uintBitsToFloat(uvec4(0x44c69e36u,0xbe04013fu,0xc0497b42u,0xbf19592eu)),uintBitsToFloat(uvec4(0xc3505240u,0x3efc5a3eu,0x3f800000u,0x3e70b1bcu)));r10.xyzw=nativeValue40.xyzw;
vec4 nativeValue41=((r6).zzzz)*((r6).zzzz);r0.y=nativeValue41.y;
vec4 nativeValue42=fma((r10).xxyx,(r0).yyyy,(r10).zzwz);r0.yz=nativeValue42.yz;
vec4 nativeValue43=uintBitsToFloat(uvec4(greaterThanEqual((r6).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3dbf255fu,0x3f800000u))))*0xffffffffu);r8.yzw=nativeValue43.yzw;
vec4 nativeValue44=uintBitsToFloat((floatBitsToUint((r8).yyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r8.yzw=nativeValue44.yzw;
vec4 nativeValue45=((r8).zzwz)+((r8).yyzy);r7.yz=nativeValue45.yz;
vec4 nativeValue46=((r7).yyzy)+(uintBitsToFloat(uvec4(0x00000000u,0x358637bdu,0x358637bdu,0x00000000u)));r7.yz=nativeValue46.yz;
vec4 nativeValue47=((r7).yyzy)*(uintBitsToFloat(uvec4(0x00000000u,0x3f000000u,0x3f000000u,0x00000000u)));r7.yz=nativeValue47.yz;
vec4 nativeValue48=fract((r7).yyzy);r7.yz=nativeValue48.yz;
vec4 nativeValue49=((r0).yyzy)*((r7).yyzy);r0.yz=nativeValue49.yz;
vec4 nativeValue50=((r0).yyzy)+((r0).yyzy);r0.yz=nativeValue50.yz;
vec4 nativeValue51=sourceSat(((r0).zzzz)+((r0).yyyy));r0.y=nativeValue51.y;
vec4 nativeValue52=fma((r0).yyyy,uintBitsToFloat(uvec4(0x3e3851ecu,0x3e3851ecu,0x3e3851ecu,0x3e3851ecu)),uintBitsToFloat(uvec4(0x3ca3d70au,0x3ca3d70au,0x3ca3d70au,0x3ca3d70au)));r0.y=nativeValue52.y;
vec4 nativeValue53=sourceSat((r1).wwww);r0.z=nativeValue53.z;
vec4 nativeValue54=fma((r0).zzzz,uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0xbf000000u,0xbf000000u)),uintBitsToFloat(uvec4(0x3fc00000u,0x3fc00000u,0x3fc00000u,0x3fc00000u)));r0.z=nativeValue54.z;
vec4 nativeValue55=((r0).zzzz)*((r0).yyyy);r0.y=nativeValue55.y;
vec4 nativeValue56=fma((r7).wwww,(r8).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.z=nativeValue56.z;
vec4 nativeValue57=sourceMax((r0).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r0.z=nativeValue57.z;
vec4 nativeValue58=fma((r0).zzzz,uintBitsToFloat(uvec4(0x3f733333u,0x3f733333u,0x3f733333u,0x3f733333u)),uintBitsToFloat(uvec4(0x3d4ccccdu,0x3d4ccccdu,0x3d4ccccdu,0x3d4ccccdu)));r0.z=nativeValue58.z;
vec4 nativeValue59=((r0).zzzz)*((r0).yyyy);r0.y=nativeValue59.y;
vec4 nativeValue60=sourceSat(fma((C_cb0[1]).yyyy,uintBitsToFloat(uvec4(0x3e4ccccdu,0x3e4ccccdu,0x3e4ccccdu,0x3e4ccccdu)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u))));r0.z=nativeValue60.z;
vec4 nativeValue61=fma((r0).zzzz,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)),uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r0.z=nativeValue61.z;
vec4 nativeValue62=((r0).zzzz)*((r0).yyyy);r10.z=nativeValue62.z;
vec4 nativeValue63=fma((r7).xxxx,uintBitsToFloat(uvec4(0x42edcb6fu,0xbd8fc505u,0xc078ba30u,0xbe9a7bb3u)),uintBitsToFloat(uvec4(0xc1d9df36u,0x3e7219a8u,0x3f800000u,0x3e0ac040u)));r11.xyzw=nativeValue63.xyzw;
vec4 nativeValue64=fma((r11).xxyx,(r8).xxxx,(r11).zzwz);r0.yz=nativeValue64.yz;
vec4 nativeValue65=uintBitsToFloat(uvec4(greaterThanEqual((r7).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3e503687u,0x3f800000u))))*0xffffffffu);r7.yzw=nativeValue65.yzw;
vec4 nativeValue66=uintBitsToFloat((floatBitsToUint((r7).yyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r7.yzw=nativeValue66.yzw;
vec4 nativeValue67=((r7).zzwz)+((r7).yyzy);r7.yz=nativeValue67.yz;
vec4 nativeValue68=((r7).yyzy)+(uintBitsToFloat(uvec4(0x00000000u,0x358637bdu,0x358637bdu,0x00000000u)));r7.yz=nativeValue68.yz;
vec4 nativeValue69=((r7).yyzy)*(uintBitsToFloat(uvec4(0x00000000u,0x3f000000u,0x3f000000u,0x00000000u)));r7.yz=nativeValue69.yz;
vec4 nativeValue70=fract((r7).yyzy);r7.yz=nativeValue70.yz;
vec4 nativeValue71=((r0).yyzy)*((r7).yyzy);r0.yz=nativeValue71.yz;
vec4 nativeValue72=((r0).yyzy)+((r0).yyzy);r0.yz=nativeValue72.yz;
vec4 nativeValue73=sourceSat(((r0).zzzz)+((r0).yyyy));r0.y=nativeValue73.y;
vec4 nativeValue74=((r0).yyyy)*(uintBitsToFloat(uvec4(0x437a0000u,0x437a0000u,0x437a0000u,0x437a0000u)));r0.y=nativeValue74.y;
vec4 nativeValue75=sourceSat(((r1).wwww)*(uintBitsToFloat(uvec4(0x40400000u,0x40400000u,0x40400000u,0x40400000u))));r0.z=nativeValue75.z;
vec4 nativeValue76=fma((r0).zzzz,uintBitsToFloat(uvec4(0x00000000u,0xbeb3e447u,0xc0167c89u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0x3fd9f22cu,0x3f800000u,0x00000000u)));r7.yz=nativeValue76.yz;
vec4 nativeValue77=((r0).zzzz)*((r0).zzzz);r0.z=nativeValue77.z;
vec4 nativeValue78=sourceSat(fma((r7).yyyy,(r0).zzzz,(r7).zzzz));r0.z=nativeValue78.z;
vec4 nativeValue79=fma((r6).zzzz,uintBitsToFloat(uvec4(0x40a00000u,0x48f0f0f1u,0x48f0f0f1u,0x00000000u)),uintBitsToFloat(uvec4(0x40800000u,0xc81f054cu,0xc89f055cu,0x3f000000u)));r11.xyzw=nativeValue79.xyzw;
vec4 nativeValue80=fma((r0).zzzz,(r11).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.z=nativeValue80.z;
vec4 nativeValue81=((r0).zzzz)*((r0).yyyy);r10.w=nativeValue81.w;
vec4 nativeValue82=uintBitsToFloat(uvec4(greaterThanEqual((r6).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x3ea8f5a1u,0x3ea8f5c3u,0x3f28f5c3u))))*0xffffffffu);r0.yzw=nativeValue82.yzw;
vec4 nativeValue83=uintBitsToFloat((floatBitsToUint((r0).yyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r0.yzw=nativeValue83.yzw;
vec4 nativeValue84=uintBitsToFloat(uvec4(greaterThanEqual((r6).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x3f28f5d3u,0x3f800000u,0x00000000u))))*0xffffffffu);r7.yz=nativeValue84.yz;
vec4 nativeValue85=uintBitsToFloat((floatBitsToUint((r7).yyyz))&(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f800000u,0x3f800000u)))));r7.zw=nativeValue85.zw;
vec4 nativeValue86=((r0).zzwz)+((r0).yyzy);r0.yz=nativeValue86.yz;
vec4 nativeValue87=((r0).yyzy)+(uintBitsToFloat(uvec4(0x00000000u,0x358637bdu,0x358637bdu,0x00000000u)));r0.yz=nativeValue87.yz;
vec4 nativeValue88=((r0).yyzy)*(uintBitsToFloat(uvec4(0x00000000u,0x3f000000u,0x3f000000u,0x00000000u)));r0.yz=nativeValue88.yz;
vec4 nativeValue89=fract((r0).yyzy);r0.yz=nativeValue89.yz;
vec4 nativeValue90=((r11).yywy)*((r0).yyzy);r0.yz=nativeValue90.yz;
vec4 nativeValue91=((r7).wwww)+((r7).zzwz);r8.yz=nativeValue91.yz;
vec4 nativeValue92=((r8).yyzy)+(uintBitsToFloat(uvec4(0x00000000u,0x358637bdu,0x358637bdu,0x00000000u)));r8.yz=nativeValue92.yz;
vec4 nativeValue93=((r8).yyzy)*(uintBitsToFloat(uvec4(0x00000000u,0x3f000000u,0x3f000000u,0x00000000u)));r8.yz=nativeValue93.yz;
vec4 nativeValue94=fract((r8).yyzy);r8.yz=nativeValue94.yz;
vec4 nativeValue95=((r8).yyyy)+((r8).yyyy);r7.z=nativeValue95.z;
vec4 nativeValue96=uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u));r8.y=nativeValue96.y;
vec4 nativeValue97=((r0).yyzy)*((r8).yyyy);r0.yz=nativeValue97.yz;
vec4 nativeValue98=((r0).zzzz)+((r0).yyyy);r0.y=nativeValue98.y;
vec4 nativeValue99=fma((r11).zzzz,(r0).wwww,(r0).yyyy);r0.y=nativeValue99.y;
vec4 nativeValue100=fma((r8).zzzz,uintBitsToFloat(uvec4(0x40800000u,0x40800000u,0x40800000u,0x40800000u)),(r7).zzzz);r0.z=nativeValue100.z;
vec4 nativeValue101=((r7).wwww)+((r0).zzzz);r0.z=nativeValue101.z;
vec4 nativeValue102=sourceSat(mix((r0).yyyy,(r0).zzzz,notEqual(floatBitsToUint((r7).yyyy),uvec4(0u))));r0.y=nativeValue102.y;
vec4 nativeValue103=((r0).yyyy)+(uintBitsToFloat(uvec4(0x00000000u,0x80000000u,0xbf000000u,0x00000000u)));r0.yz=nativeValue103.yz;
vec4 nativeValue104=sourceSat(((r0).yyzy)+((r0).yyzy));r0.yz=nativeValue104.yz;
vec4 nativeValue105=((r0).yzyz)*(uintBitsToFloat(uvec4(0x3f0c59c9u,0xbf1dbf16u,0x3e244285u,0xbd88a0d3u)));r11.xyzw=nativeValue105.xyzw;
vec4 nativeValue106=((r0).yyzy)*(uintBitsToFloat(uvec4(0x00000000u,0xbf09ea57u,0x3f09ea57u,0x00000000u)));r0.yz=nativeValue106.yz;
vec4 nativeValue107=vec4(dot((uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x00000000u))).xy,((r11).xyxx).xy));r12.x=nativeValue107.x;
vec4 nativeValue108=vec4(dot((uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x00000000u))).xy,((r11).zwzz).xy));r12.y=nativeValue108.y;
vec4 nativeValue109=vec4(dot((uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x00000000u))).xy,((r0).yzyy).xy));r12.z=nativeValue109.z;
vec4 nativeValue110=((r12).xxyz)+(uintBitsToFloat(uvec4(0x00000000u,0x3ee74c6eu,0x3eda2403u,0x3f800000u)));r0.yzw=nativeValue110.yzw;
vec4 nativeValue111=fma((r7).xxxx,uintBitsToFloat(uvec4(0x403e5ceau,0xc104d3dbu,0x00000000u,0xc115d190u)),uintBitsToFloat(uvec4(0xbf9c18f8u,0x41891349u,0x00000000u,0x3fc3f6cbu)));r11.xyzw=nativeValue111.xyzw;
vec4 nativeValue112=fma((r11).xxyx,(r8).xxxx,(r11).zzwz);r7.yz=nativeValue112.yz;
vec4 nativeValue113=uintBitsToFloat(uvec4(greaterThanEqual((r7).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x3ed1eb85u,0x3f800000u,0x00000000u))))*0xffffffffu);r8.xyz=nativeValue113.xyz;
vec4 nativeValue114=uintBitsToFloat((floatBitsToUint((r8).xyxz))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x3f800000u)))));r8.xyw=nativeValue114.xyw;
vec4 nativeValue115=((r8).ywwy)+((r8).xywx);r8.xyz=nativeValue115.xyz;
vec4 nativeValue116=((r8).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r8.xyz=nativeValue116.xyz;
vec4 nativeValue117=((r8).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r8.xyz=nativeValue117.xyz;
vec4 nativeValue118=fract((r8).xyzx);r8.xyz=nativeValue118.xyz;
vec4 nativeValue119=((r7).yzyy)*((r8).xyxx);r7.xy=nativeValue119.xy;
vec4 nativeValue120=((r7).xyxx)*(uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x00000000u,0x00000000u)));r7.xy=nativeValue120.xy;
vec4 nativeValue121=((r7).yyyy)+((r7).xxxx);r7.x=nativeValue121.x;
vec4 nativeValue122=fma((r8).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r7).xxxx);r7.x=nativeValue122.x;
vec4 nativeValue123=sourceSat(fma((r8).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r7).xxxx));r7.x=nativeValue123.x;
vec4 nativeValue124=(-((r0).yyzw))+(uintBitsToFloat(uvec4(0x00000000u,0x3dfa2403u,0x3ebb8583u,0x3f800000u)));r7.yzw=nativeValue124.yzw;
vec4 nativeValue125=fma((r7).xxxx,(r7).yzwy,(r0).yzwy);r7.xyz=nativeValue125.xyz;
vec4 nativeValue126=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000009u,0x00000009u,0x00000009u,0x00000009u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).xxxx));r0.x=nativeValue126.x;
vec4 nativeValue127=uintBitsToFloat(uvec4(0x3ecccccdu,0x3e4ccccdu,0x00000000u,0x00000000u));r6.xyw=nativeValue127.xyw;
uint nativeUavAddress128=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress128<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress128]=(r6).xyzw;
vec4 nativeValue129=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r8.xyzw=nativeValue129.xyzw;
uint nativeUavAddress130=(floatBitsToUint((r8).xxxx)).x;
if(nativeUavAddress130<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress130]=(r1).xyzw;
uint nativeUavAddress131=(floatBitsToUint((r8).yyyy)).x;
if(nativeUavAddress131<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress131]=(r3).xyzw;
vec4 nativeValue132=(r4).xxxx;r9.w=nativeValue132.w;
uint nativeUavAddress133=(floatBitsToUint((r8).zzzz)).x;
if(nativeUavAddress133<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress133]=(r9).xyzw;
vec4 nativeValue134=(r4).yyyy;r7.w=nativeValue134.w;
uint nativeUavAddress135=(floatBitsToUint((r8).wwww)).x;
if(nativeUavAddress135<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress135]=(r7).xyzw;
vec4 nativeValue136=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000005u,0x00000006u,0x00000007u,0x00000008u)))));r1.xyzw=nativeValue136.xyzw;
vec4 nativeValue137=(r6).zwzz;r4.xy=nativeValue137.xy;
uint nativeUavAddress138=(floatBitsToUint((r1).xxxx)).x;
if(nativeUavAddress138<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress138]=(r4).xyzw;
vec4 nativeValue139=(r4).xxxx;r10.xy=nativeValue139.xy;
uint nativeUavAddress140=(floatBitsToUint((r1).yyyy)).x;
if(nativeUavAddress140<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress140]=(r10).xyzw;
vec4 nativeValue141=(r5).xxyz;r10.xzw=nativeValue141.xzw;
uint nativeUavAddress142=(floatBitsToUint((r1).zzzz)).x;
if(nativeUavAddress142<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress142]=(r10).xyzw;
vec4 nativeValue143=(r5).wwww;r2.x=nativeValue143.x;
vec4 nativeValue144=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.zw=nativeValue144.zw;
uint nativeUavAddress145=(floatBitsToUint((r1).wwww)).x;
if(nativeUavAddress145<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress145]=(r2).xyzw;
}
return;
}

void main(){d2SourceCompute();}
