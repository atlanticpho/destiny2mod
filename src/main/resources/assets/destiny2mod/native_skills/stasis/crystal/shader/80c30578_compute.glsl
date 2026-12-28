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
vec4 r0,r1,r2,r3,r4,r5,r6,r7,r8,r9,r10,r11,r12,r13,r14;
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
vec4 nativeValue9=sourceLoad_t0(floatBitsToUint((r2).yyyy)).wxyz;r4.xyzw=nativeValue9.xyzw;
vec4 nativeValue10=sourceLoad_t0(floatBitsToUint((r2).zzzz)).zwxy;r5.xyzw=nativeValue10.xyzw;
vec4 nativeValue11=sourceLoad_t0(floatBitsToUint((r2).wwww)).zwxy;r2.xyzw=nativeValue11.xyzw;
vec4 nativeValue12=sourceSat((r3).wwww);r0.y=nativeValue12.y;
vec4 nativeValue13=fma((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0xc1129b80u,0xc28c2e60u,0xc4849d04u)),uintBitsToFloat(uvec4(0x00000000u,0x414c10c0u,0x432c96c0u,0x453b7bf0u)));r6.xyzw=nativeValue13.xyzw;
vec4 nativeValue14=fma((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0xc06aca00u,0xc30f7600u,0xc5310628u)),uintBitsToFloat(uvec4(0x3f800000u,0x3ee2c1f4u,0x4224d1b0u,0x445f6b28u)));r7.xyzw=nativeValue14.xyzw;
vec4 nativeValue15=fma((r0).yyyy,uintBitsToFloat(uvec4(0xc1816c4fu,0xc1ec3829u,0xc28d781fu,0x00000000u)),uintBitsToFloat(uvec4(0x41822d77u,0x41ecad60u,0x428d781fu,0x00000000u)));r8.xyz=nativeValue15.xyz;
vec4 nativeValue16=((r0).yyyy)*((r0).yyyy);r0.z=nativeValue16.z;
vec4 nativeValue17=fma((r6).xyzw,(r0).zzzz,(r7).xyzw);r6.xyzw=nativeValue17.xyzw;
vec4 nativeValue18=uintBitsToFloat(uvec4(greaterThanEqual((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3f400000u,0x3f5e38ebu,0x3f71c715u))))*0xffffffffu);r7.xyzw=nativeValue18.xyzw;
vec4 nativeValue19=uintBitsToFloat((floatBitsToUint((r7).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r7.xyzw=nativeValue19.xyzw;
vec4 nativeValue20=uintBitsToFloat(uvec4(greaterThanEqual((r0).yyyy,uintBitsToFloat(uvec4(0x3f7ccccdu,0x3f7f49f1u,0x3f7fa4f8u,0x3f800000u))))*0xffffffffu);r9.xyzw=nativeValue20.xyzw;
vec4 nativeValue21=uintBitsToFloat((floatBitsToUint((r9).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r10.xyzw=nativeValue21.xyzw;
vec4 nativeValue22=((r7).yzwy)+((r7).xyzx);r7.xyz=nativeValue22.xyz;
vec4 nativeValue23=((r7).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r7.xyz=nativeValue23.xyz;
vec4 nativeValue24=((r7).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r7.xyz=nativeValue24.xyz;
vec4 nativeValue25=fract((r7).xyzx);r7.xyz=nativeValue25.xyz;
vec4 nativeValue26=((r6).xyzx)*((r7).xyzx);r6.xyz=nativeValue26.xyz;
vec4 nativeValue27=((r10).yzwy)+((r10).xyzx);r7.xyz=nativeValue27.xyz;
vec4 nativeValue28=((r7).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r7.xyz=nativeValue28.xyz;
vec4 nativeValue29=((r7).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r7.xyz=nativeValue29.xyz;
vec4 nativeValue30=fract((r7).xyzx);r7.xyz=nativeValue30.xyz;
vec4 nativeValue31=((r8).xyzx)*((r7).xyzx);r7.xyz=nativeValue31.xyz;
vec4 nativeValue32=uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u));r0.w=nativeValue32.w;
vec4 nativeValue33=((r6).xyxx)*((r0).wwww);r6.xy=nativeValue33.xy;
vec4 nativeValue34=((r7).xyxx)+((r7).xyxx);r7.xy=nativeValue34.xy;
vec4 nativeValue35=((r6).yyyy)+((r6).xxxx);r6.x=nativeValue35.x;
vec4 nativeValue36=fma((r0).wwww,(r6).zzzz,(r6).xxxx);r0.w=nativeValue36.w;
vec4 nativeValue37=fma((r6).wwww,(r7).wwww,(r0).wwww);r0.w=nativeValue37.w;
vec4 nativeValue38=((r7).yyyy)+((r7).xxxx);r6.x=nativeValue38.x;
vec4 nativeValue39=fma((r7).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r6).xxxx);r6.x=nativeValue39.x;
vec4 nativeValue40=sourceSat(mix((r0).wwww,(r6).xxxx,notEqual(floatBitsToUint((r9).xxxx),uvec4(0u))));r6.z=nativeValue40.z;
vec4 nativeValue41=sourceSat((r5).xyxx);r7.xy=nativeValue41.xy;
vec4 nativeValue42=fma((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0xbf644b5eu,0xc120bde8u,0xbf6a600bu)),uintBitsToFloat(uvec4(0x00000000u,0x3fc1803du,0x3f800000u,0x3e54d7aeu)));r8.xyzw=nativeValue42.xyzw;
vec4 nativeValue43=fma((r8).xxxy,(r0).zzzz,(r8).zzzw);r7.zw=nativeValue43.zw;
vec4 nativeValue44=uintBitsToFloat(uvec4(greaterThanEqual((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3daf50a0u,0x3f3748b2u,0x00000000u))))*0xffffffffu);r8.xyz=nativeValue44.xyz;
vec4 nativeValue45=uintBitsToFloat((floatBitsToUint((r8).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r8.xyz=nativeValue45.xyz;
vec4 nativeValue46=((r8).yzyy)+((r8).xyxx);r8.xy=nativeValue46.xy;
vec4 nativeValue47=((r8).xyxx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x00000000u,0x00000000u)));r8.xy=nativeValue47.xy;
vec4 nativeValue48=((r8).xyxx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x00000000u,0x00000000u)));r8.xy=nativeValue48.xy;
vec4 nativeValue49=fract((r8).xyxx);r8.xy=nativeValue49.xy;
vec4 nativeValue50=((r7).zzzw)*((r8).xxxy);r7.zw=nativeValue50.zw;
vec4 nativeValue51=((r7).zzzw)+((r7).zzzw);r7.zw=nativeValue51.zw;
vec4 nativeValue52=sourceSat(((r7).wwww)+((r7).zzzz));r0.w=nativeValue52.w;
vec4 nativeValue53=fma((r0).wwww,uintBitsToFloat(uvec4(0x42440000u,0x42440000u,0x42440000u,0x00000000u)),uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)));r8.xyz=nativeValue53.xyz;
vec4 nativeValue54=sourceSat(((r1).wwww)*(uintBitsToFloat(uvec4(0x41200000u,0x41200000u,0x41200000u,0x41200000u))));r0.w=nativeValue54.w;
vec4 nativeValue55=fma((r0).wwww,uintBitsToFloat(uvec4(0x3ec1aa3fu,0xbef98698u,0xc014dcc6u,0x00000000u)),uintBitsToFloat(uvec4(0xbf5e7536u,0x3e1e8ee7u,0x409b61d8u,0x00000000u)));r9.xyz=nativeValue55.xyz;
vec4 nativeValue56=fma((r0).wwww,uintBitsToFloat(uvec4(0x3fd89d8cu,0x3fa4a915u,0xc02ef141u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0x3d5d7ba6u,0x3f9a135eu,0x00000000u)));r10.xyz=nativeValue56.xyz;
vec4 nativeValue57=((r0).wwww)*((r0).wwww);r7.z=nativeValue57.z;
vec4 nativeValue58=fma((r9).xyzx,(r7).zzzz,(r10).xyzx);r9.xyz=nativeValue58.xyz;
vec4 nativeValue59=uintBitsToFloat(uvec4(greaterThanEqual((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x3eddddd3u,0x3f59999au,0x3f800000u))))*0xffffffffu);r10.xyzw=nativeValue59.xyzw;
vec4 nativeValue60=uintBitsToFloat((floatBitsToUint((r10).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r10.xyzw=nativeValue60.xyzw;
vec4 nativeValue61=((r10).yzwy)+((r10).xyzx);r10.xyz=nativeValue61.xyz;
vec4 nativeValue62=((r10).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r10.xyz=nativeValue62.xyz;
vec4 nativeValue63=((r10).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r10.xyz=nativeValue63.xyz;
vec4 nativeValue64=fract((r10).xyzx);r10.xyz=nativeValue64.xyz;
vec4 nativeValue65=((r9).xyzx)*((r10).xyzx);r9.xyz=nativeValue65.xyz;
vec4 nativeValue66=((r9).xxxy)*(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x40000000u,0x40000000u)));r7.zw=nativeValue66.zw;
vec4 nativeValue67=((r7).wwww)+((r7).zzzz);r0.w=nativeValue67.w;
vec4 nativeValue68=fma((r9).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r0).wwww);r0.w=nativeValue68.w;
vec4 nativeValue69=sourceSat(fma((r10).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r0).wwww));r0.w=nativeValue69.w;
vec4 nativeValue70=fma((r0).wwww,uintBitsToFloat(uvec4(0x3f333333u,0x00000000u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x3e4ccccdu,0x3f800000u,0x3f800000u,0x00000000u)));r9.xyz=nativeValue70.xyz;
vec4 nativeValue71=sourceSat((r2).wwzw);r10.xz=nativeValue71.xz;
vec4 nativeValue72=fma((r10).xxxx,uintBitsToFloat(uvec4(0x3fe27629u,0x3ee9bd40u,0x3f96db6au,0xc0713b10u)),uintBitsToFloat(uvec4(0x00000000u,0x3eaebf66u,0xbe36db51u,0x40382181u)));r11.xyzw=nativeValue72.xyzw;
vec4 nativeValue73=uintBitsToFloat(uvec4(greaterThanEqual((r10).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x3e851eb8u,0x3f3851ecu,0x3f800000u))))*0xffffffffu);r12.xyzw=nativeValue73.xyzw;
vec4 nativeValue74=uintBitsToFloat((floatBitsToUint((r12).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r12.xyzw=nativeValue74.xyzw;
vec4 nativeValue75=((r12).yzwy)+((r12).xyzx);r12.xyz=nativeValue75.xyz;
vec4 nativeValue76=((r12).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r12.xyz=nativeValue76.xyz;
vec4 nativeValue77=((r12).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r12.xyz=nativeValue77.xyz;
vec4 nativeValue78=fract((r12).xyzx);r12.xyz=nativeValue78.xyz;
vec4 nativeValue79=((r11).xyzx)*((r12).xyzx);r11.xyz=nativeValue79.xyz;
vec4 nativeValue80=((r11).xxxy)*(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x40000000u,0x40000000u)));r7.zw=nativeValue80.zw;
vec4 nativeValue81=((r7).wwww)+((r7).zzzz);r0.w=nativeValue81.w;
vec4 nativeValue82=fma((r11).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r0).wwww);r0.w=nativeValue82.w;
vec4 nativeValue83=sourceSat(fma((r12).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r0).wwww));r0.w=nativeValue83.w;
vec4 nativeValue84=fma((r0).wwww,uintBitsToFloat(uvec4(0xc0100000u,0x3f333333u,0x3f333333u,0x00000000u)),uintBitsToFloat(uvec4(0x40400000u,0x3e99999au,0x3e99999au,0x00000000u)));r11.xyz=nativeValue84.xyz;
vec4 nativeValue85=((r9).xyzx)*((r11).xyzx);r9.xyz=nativeValue85.xyz;
vec4 nativeValue86=fma((r0).yyyy,uintBitsToFloat(uvec4(0xc2605243u,0x41634810u,0xc0108801u,0xbe53eee5u)),uintBitsToFloat(uvec4(0x403eb84au,0xc109d96du,0x405d20c0u,0xbfd27864u)));r12.xyzw=nativeValue86.xyzw;
vec4 nativeValue87=fma((r0).yyyy,uintBitsToFloat(uvec4(0x3fd89d8cu,0x3f63879cu,0xbff393bcu,0x3f777c9au)),uintBitsToFloat(uvec4(0x3f800000u,0x3f92cf42u,0x3fabd9dcu,0x3f5fee5fu)));r13.xyzw=nativeValue87.xyzw;
vec4 nativeValue88=fma((r0).yyyy,uintBitsToFloat(uvec4(0xbce8ff32u,0x3f64b685u,0x3f921501u,0x40391e00u)),uintBitsToFloat(uvec4(0xbffb3101u,0xc0858d00u,0x3f588c82u,0x3ec66f72u)));r14.xyzw=nativeValue88.xyzw;
vec4 nativeValue89=fma((r12).xyzw,(r0).zzzz,(r13).xyzw);r12.xyzw=nativeValue89.xyzw;
vec4 nativeValue90=fma((r14).xxxy,(r0).zzzz,(r14).zzzw);r7.zw=nativeValue90.zw;
vec4 nativeValue91=uintBitsToFloat(uvec4(greaterThanEqual((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3e0b4396u,0x3e99999au,0x3eb851ecu))))*0xffffffffu);r13.xyzw=nativeValue91.xyzw;
vec4 nativeValue92=uintBitsToFloat((floatBitsToUint((r13).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r13.xyzw=nativeValue92.xyzw;
vec4 nativeValue93=uintBitsToFloat(uvec4(greaterThanEqual((r0).yyyy,uintBitsToFloat(uvec4(0x3f183c19u,0x3f45bee4u,0x3f800000u,0x00000000u))))*0xffffffffu);r11.xyz=nativeValue93.xyz;
vec4 nativeValue94=uintBitsToFloat((floatBitsToUint((r11).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r14.xyz=nativeValue94.xyz;
vec4 nativeValue95=((r13).yzwy)+((r13).xyzx);r13.xyz=nativeValue95.xyz;
vec4 nativeValue96=((r13).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r13.xyz=nativeValue96.xyz;
vec4 nativeValue97=((r13).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r13.xyz=nativeValue97.xyz;
vec4 nativeValue98=fract((r13).xyzx);r13.xyz=nativeValue98.xyz;
vec4 nativeValue99=((r12).xyzx)*((r13).xyzx);r12.xyz=nativeValue99.xyz;
vec4 nativeValue100=((r14).yyzy)+((r14).xxyx);r11.yz=nativeValue100.yz;
vec4 nativeValue101=((r11).yyzy)+(uintBitsToFloat(uvec4(0x00000000u,0x358637bdu,0x358637bdu,0x00000000u)));r11.yz=nativeValue101.yz;
vec4 nativeValue102=((r11).yyzy)*(uintBitsToFloat(uvec4(0x00000000u,0x3f000000u,0x3f000000u,0x00000000u)));r11.yz=nativeValue102.yz;
vec4 nativeValue103=fract((r11).yyzy);r11.yz=nativeValue103.yz;
vec4 nativeValue104=((r7).zzzw)*((r11).yyyz);r7.zw=nativeValue104.zw;
vec4 nativeValue105=uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u));r0.w=nativeValue105.w;
vec4 nativeValue106=((r12).xxyx)*((r0).wwww);r11.yz=nativeValue106.yz;
vec4 nativeValue107=((r7).zzzw)+((r7).zzzw);r7.zw=nativeValue107.zw;
vec4 nativeValue108=((r11).zzzz)+((r11).yyyy);r9.w=nativeValue108.w;
vec4 nativeValue109=fma((r0).wwww,(r12).zzzz,(r9).wwww);r0.w=nativeValue109.w;
vec4 nativeValue110=fma((r12).wwww,(r13).wwww,(r0).wwww);r0.w=nativeValue110.w;
vec4 nativeValue111=((r7).wwww)+((r7).zzzz);r7.z=nativeValue111.z;
vec4 nativeValue112=sourceSat(mix((r0).wwww,(r7).zzzz,notEqual(floatBitsToUint((r11).xxxx),uvec4(0u))));r0.w=nativeValue112.w;
vec4 nativeValue113=fma((r0).wwww,uintBitsToFloat(uvec4(0x3f4ccccdu,0x3e99999au,0x3e99999au,0x00000000u)),uintBitsToFloat(uvec4(0x3e4ccccdu,0x3f333333u,0x3f333333u,0x00000000u)));r11.xyz=nativeValue113.xyz;
vec4 nativeValue114=fma((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0xc4c56da0u,0xc27dd420u,0xc067ae4fu)),uintBitsToFloat(uvec4(0x00000000u,0x4342a2c4u,0x41d7cee0u,0x409eb3dfu)));r12.xyzw=nativeValue114.xyzw;
vec4 nativeValue115=fma((r0).yyyy,uintBitsToFloat(uvec4(0xc1fe8b78u,0xc140a652u,0xc0b0ce48u,0xc0316c72u)),uintBitsToFloat(uvec4(0x3f800000u,0x3f626751u,0x3f4ba00eu,0x3f2da3b1u)));r13.xyzw=nativeValue115.xyzw;
vec4 nativeValue116=fma((r0).yyyy,uintBitsToFloat(uvec4(0xbeb72713u,0x3be6d9beu,0xbfaa20f7u,0xbf000baau)),uintBitsToFloat(uvec4(0x3f986278u,0x3e754541u,0x3efd93c4u,0x3e81d990u)));r14.xyzw=nativeValue116.xyzw;
vec4 nativeValue117=fma((r12).xyzw,(r0).zzzz,(r13).xyzw);r12.xyzw=nativeValue117.xyzw;
vec4 nativeValue118=fma((r14).xxxy,(r0).zzzz,(r14).zzzw);r0.zw=nativeValue118.zw;
vec4 nativeValue119=uintBitsToFloat(uvec4(greaterThanEqual((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3bb60f1bu,0x3d1f4a12u,0x3e02d83cu))))*0xffffffffu);r13.xyzw=nativeValue119.xyzw;
vec4 nativeValue120=uintBitsToFloat((floatBitsToUint((r13).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r13.xyzw=nativeValue120.xyzw;
vec4 nativeValue121=uintBitsToFloat(uvec4(greaterThanEqual((r0).yyyy,uintBitsToFloat(uvec4(0x3edb05b8u,0x3f64fa48u,0x3f800000u,0x00000000u))))*0xffffffffu);r14.xyz=nativeValue121.xyz;
vec4 nativeValue122=uintBitsToFloat((floatBitsToUint((r14).xxyz))&(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r14.yzw=nativeValue122.yzw;
vec4 nativeValue123=((r13).yzwy)+((r13).xyzx);r13.xyz=nativeValue123.xyz;
vec4 nativeValue124=((r13).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r13.xyz=nativeValue124.xyz;
vec4 nativeValue125=((r13).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r13.xyz=nativeValue125.xyz;
vec4 nativeValue126=fract((r13).xyzx);r13.xyz=nativeValue126.xyz;
vec4 nativeValue127=((r12).xyzx)*((r13).xyzx);r12.xyz=nativeValue127.xyz;
vec4 nativeValue128=((r14).zzzw)+((r14).yyyz);r7.zw=nativeValue128.zw;
vec4 nativeValue129=((r7).zzzw)+(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x358637bdu,0x358637bdu)));r7.zw=nativeValue129.zw;
vec4 nativeValue130=((r7).zzzw)*(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f000000u,0x3f000000u)));r7.zw=nativeValue130.zw;
vec4 nativeValue131=fract((r7).zzzw);r7.zw=nativeValue131.zw;
vec4 nativeValue132=((r0).zzwz)*((r7).zzwz);r0.yz=nativeValue132.yz;
vec4 nativeValue133=uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u));r0.w=nativeValue133.w;
vec4 nativeValue134=((r12).xxxy)*((r0).wwww);r7.zw=nativeValue134.zw;
vec4 nativeValue135=((r0).yyzy)+((r0).yyzy);r0.yz=nativeValue135.yz;
vec4 nativeValue136=((r7).wwww)+((r7).zzzz);r7.z=nativeValue136.z;
vec4 nativeValue137=fma((r0).wwww,(r12).zzzz,(r7).zzzz);r0.w=nativeValue137.w;
vec4 nativeValue138=fma((r12).wwww,(r13).wwww,(r0).wwww);r0.w=nativeValue138.w;
vec4 nativeValue139=((r0).zzzz)+((r0).yyyy);r0.y=nativeValue139.y;
vec4 nativeValue140=sourceSat(mix((r0).wwww,(r0).yyyy,notEqual(floatBitsToUint((r14).xxxx),uvec4(0u))));r0.y=nativeValue140.y;
vec4 nativeValue141=fma((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x40a00000u,0xbe800000u,0xbe800000u)),uintBitsToFloat(uvec4(0x00000000u,0xbf000000u,0x00000000u,0x00000000u)));r0.yzw=nativeValue141.yzw;
vec4 nativeValue142=fma((r10).xxxx,uintBitsToFloat(uvec4(0xbf000000u,0xc0adc717u,0xbd800000u,0xc0b20000u)),uintBitsToFloat(uvec4(0x3f800000u,0x3fbf1c6du,0x3f402b95u,0x400da8dau)));r12.xyzw=nativeValue142.xyzw;
vec4 nativeValue143=uintBitsToFloat(uvec4(greaterThanEqual((r10).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x3dcccccdu,0x3e0d9dfeu,0x3e882b84u))))*0xffffffffu);r13.xyzw=nativeValue143.xyzw;
vec4 nativeValue144=uintBitsToFloat((floatBitsToUint((r13).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r13.xyzw=nativeValue144.xyzw;
vec4 nativeValue145=uintBitsToFloat(uvec4(greaterThanEqual((r10).xxxx,uintBitsToFloat(uvec4(0x3eb3bea9u,0x3f31b3c0u,0x3f43677fu,0x00000000u))))*0xffffffffu);r14.xyz=nativeValue145.xyz;
vec4 nativeValue146=uintBitsToFloat((floatBitsToUint((r14).xxyz))&(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r14.yzw=nativeValue146.yzw;
vec4 nativeValue147=((r13).yzwy)+((r13).xyzx);r13.xyz=nativeValue147.xyz;
vec4 nativeValue148=((r13).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r13.xyz=nativeValue148.xyz;
vec4 nativeValue149=((r13).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r13.xyz=nativeValue149.xyz;
vec4 nativeValue150=fract((r13).xyzx);r13.xyz=nativeValue150.xyz;
vec4 nativeValue151=((r12).xyzx)*((r13).xyzx);r12.xyz=nativeValue151.xyz;
vec4 nativeValue152=((r14).zzzw)+((r14).yyyz);r7.zw=nativeValue152.zw;
vec4 nativeValue153=((r7).zzzw)+(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x358637bdu,0x358637bdu)));r7.zw=nativeValue153.zw;
vec4 nativeValue154=((r7).zzzw)*(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f000000u,0x3f000000u)));r7.zw=nativeValue154.zw;
vec4 nativeValue155=fract((r7).zwzz);r13.xy=nativeValue155.xy;
vec4 nativeValue156=((r11).wwww)*((r13).yyyy);r13.z=nativeValue156.z;
vec4 nativeValue157=uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u));r7.z=nativeValue157.z;
vec4 nativeValue158=((r12).xyxx)*((r7).zzzz);r12.xy=nativeValue158.xy;
vec4 nativeValue159=((r13).xzxx)*(uintBitsToFloat(uvec4(0x3f057258u,0x40000000u,0x00000000u,0x00000000u)));r13.xy=nativeValue159.xy;
vec4 nativeValue160=((r12).yyyy)+((r12).xxxx);r7.w=nativeValue160.w;
vec4 nativeValue161=fma((r7).zzzz,(r12).zzzz,(r7).wwww);r7.z=nativeValue161.z;
vec4 nativeValue162=fma((r12).wwww,(r13).wwww,(r7).zzzz);r7.z=nativeValue162.z;
vec4 nativeValue163=((r13).yyyy)+((r13).xxxx);r7.w=nativeValue163.w;
vec4 nativeValue164=sourceSat(mix((r7).zzzz,(r7).wwww,notEqual(floatBitsToUint((r14).xxxx),uvec4(0u))));r7.z=nativeValue164.z;
vec4 nativeValue165=fma((r7).zzzz,uintBitsToFloat(uvec4(0xbe4ccccdu,0xbe4ccccdu,0xbe4ccccdu,0xbe4ccccdu)),uintBitsToFloat(uvec4(0x3dcccccdu,0x3dcccccdu,0x3dcccccdu,0x3dcccccdu)));r7.z=nativeValue165.z;
vec4 nativeValue166=((r0).yyzw)+(-((r7).zzzz));r0.yzw=nativeValue166.yzw;
vec4 nativeValue167=sourceSat((C_cb0[2]).xxxx);r7.z=nativeValue167.z;
vec4 nativeValue168=((r0).yyzw)*((r7).zzzz);r0.yzw=nativeValue168.yzw;
vec4 nativeValue169=fma((r9).xyzx,(r11).xyzx,(r0).yzwy);r9.xyz=nativeValue169.xyz;
vec4 nativeValue170=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x0000000bu,0x0000000bu,0x0000000bu,0x0000000bu)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).xxxx));r0.x=nativeValue170.x;
uint nativeUavAddress171=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress171<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress171]=uintBitsToFloat(uvec4(0x3e4ccccdu,0x3f19999au,0x00000000u,0x00000000u));
vec4 nativeValue172=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r11.xyzw=nativeValue172.xyzw;
vec4 nativeValue173=uintBitsToFloat(uvec4(0x3e99999au,0x3f066666u,0x00000000u,0x00000000u));r10.xy=nativeValue173.xy;
vec4 nativeValue174=(r7).yyyy;r10.w=nativeValue174.w;
uint nativeUavAddress175=(floatBitsToUint((r11).xxxx)).x;
if(nativeUavAddress175<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress175]=(r10).xyzw;
uint nativeUavAddress176=(floatBitsToUint((r11).yyyy)).x;
if(nativeUavAddress176<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress176]=uintBitsToFloat(uvec4(0x3e4ccccdu,0x3f19999au,0x00000000u,0x00000000u));
uint nativeUavAddress177=(floatBitsToUint((r11).zzzz)).x;
if(nativeUavAddress177<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress177]=(r1).xyzw;
uint nativeUavAddress178=(floatBitsToUint((r11).wwww)).x;
if(nativeUavAddress178<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress178]=(r3).xyzw;
vec4 nativeValue179=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000005u,0x00000006u,0x00000007u,0x00000008u)))));r1.xyzw=nativeValue179.xyzw;
vec4 nativeValue180=(r4).yyyy;r8.w=nativeValue180.w;
uint nativeUavAddress181=(floatBitsToUint((r1).xxxx)).x;
if(nativeUavAddress181<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress181]=(r8).xyzw;
vec4 nativeValue182=(r4).zzzz;r9.w=nativeValue182.w;
uint nativeUavAddress183=(floatBitsToUint((r1).yyyy)).x;
if(nativeUavAddress183<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress183]=(r9).xyzw;
vec4 nativeValue184=(r4).wwww;r6.x=nativeValue184.x;
vec4 nativeValue185=fma((r7).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x3f800000u,0x00000000u,0x3ec00000u)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x3f900000u)));r6.yw=nativeValue185.yw;
uint nativeUavAddress186=(floatBitsToUint((r1).zzzz)).x;
if(nativeUavAddress186<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress186]=(r6).xyzw;
vec4 nativeValue187=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r4.y=nativeValue187.y;
vec4 nativeValue188=(r5).zzzw;r4.zw=nativeValue188.zw;
uint nativeUavAddress189=(floatBitsToUint((r1).wwww)).x;
if(nativeUavAddress189<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress189]=(r4).xyzw;
vec4 nativeValue190=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000009u,0x0000000au,0x00000000u)))));r0.yz=nativeValue190.yz;
vec4 nativeValue191=(r2).zzzw;r5.zw=nativeValue191.zw;
uint nativeUavAddress192=(floatBitsToUint((r0).yyyy)).x;
if(nativeUavAddress192<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress192]=(r5).xyzw;
vec4 nativeValue193=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.zw=nativeValue193.zw;
uint nativeUavAddress194=(floatBitsToUint((r0).zzzz)).x;
if(nativeUavAddress194<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress194]=(r2).xyzw;
}
return;
}

void main(){d2SourceCompute();}
