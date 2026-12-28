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
vec4 nativeValue9=sourceLoad_t0(floatBitsToUint((r2).yyyy)).xwyz;r4.xyzw=nativeValue9.xyzw;
vec4 nativeValue10=sourceLoad_t0(floatBitsToUint((r2).zzzz)).xyzw;r5.xyzw=nativeValue10.xyzw;
vec4 nativeValue11=sourceLoad_t0(floatBitsToUint((r2).wwww)).zwxy;r2.zw=nativeValue11.zw;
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
vec4 nativeValue41=sourceSat((r5).ywzy);r7.xyz=nativeValue41.xyz;
vec4 nativeValue42=fma((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0xbf644b5eu,0xc120bde8u,0xbf6a600bu)),uintBitsToFloat(uvec4(0x00000000u,0x3fc1803du,0x3f800000u,0x3e54d7aeu)));r8.xyzw=nativeValue42.xyzw;
vec4 nativeValue43=fma((r8).xyxx,(r0).zzzz,(r8).zwzz);r8.xy=nativeValue43.xy;
vec4 nativeValue44=uintBitsToFloat(uvec4(greaterThanEqual((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3daf50a0u,0x3f3748b2u,0x00000000u))))*0xffffffffu);r9.xyz=nativeValue44.xyz;
vec4 nativeValue45=uintBitsToFloat((floatBitsToUint((r9).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r9.xyz=nativeValue45.xyz;
vec4 nativeValue46=((r9).yyyz)+((r9).xxxy);r8.zw=nativeValue46.zw;
vec4 nativeValue47=((r8).zzzw)+(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x358637bdu,0x358637bdu)));r8.zw=nativeValue47.zw;
vec4 nativeValue48=((r8).zzzw)*(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f000000u,0x3f000000u)));r8.zw=nativeValue48.zw;
vec4 nativeValue49=fract((r8).zzzw);r8.zw=nativeValue49.zw;
vec4 nativeValue50=((r8).xyxx)*((r8).zwzz);r8.xy=nativeValue50.xy;
vec4 nativeValue51=((r8).xyxx)+((r8).xyxx);r8.xy=nativeValue51.xy;
vec4 nativeValue52=sourceSat(((r8).yyyy)+((r8).xxxx));r0.w=nativeValue52.w;
vec4 nativeValue53=fma((r0).wwww,uintBitsToFloat(uvec4(0x42440000u,0x42440000u,0x42440000u,0x00000000u)),uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)));r8.xyz=nativeValue53.xyz;
vec4 nativeValue54=sourceSat(((r1).wwww)*(uintBitsToFloat(uvec4(0x41000000u,0x41000000u,0x41000000u,0x41000000u))));r0.w=nativeValue54.w;
vec4 nativeValue55=fma((r0).wwww,uintBitsToFloat(uvec4(0x3ec1aa3fu,0xbef98698u,0xc014dcc6u,0x00000000u)),uintBitsToFloat(uvec4(0xbf5e7536u,0x3e1e8ee7u,0x409b61d8u,0x00000000u)));r9.xyz=nativeValue55.xyz;
vec4 nativeValue56=fma((r0).wwww,uintBitsToFloat(uvec4(0x3fd89d8cu,0x3fa4a915u,0xc02ef141u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0x3d5d7ba6u,0x3f9a135eu,0x00000000u)));r10.xyz=nativeValue56.xyz;
vec4 nativeValue57=((r0).wwww)*((r0).wwww);r7.w=nativeValue57.w;
vec4 nativeValue58=fma((r9).xyzx,(r7).wwww,(r10).xyzx);r9.xyz=nativeValue58.xyz;
vec4 nativeValue59=uintBitsToFloat(uvec4(greaterThanEqual((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x3eddddd3u,0x3f59999au,0x3f800000u))))*0xffffffffu);r10.xyzw=nativeValue59.xyzw;
vec4 nativeValue60=uintBitsToFloat((floatBitsToUint((r10).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r10.xyzw=nativeValue60.xyzw;
vec4 nativeValue61=((r10).yzwy)+((r10).xyzx);r10.xyz=nativeValue61.xyz;
vec4 nativeValue62=((r10).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r10.xyz=nativeValue62.xyz;
vec4 nativeValue63=((r10).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r10.xyz=nativeValue63.xyz;
vec4 nativeValue64=fract((r10).xyzx);r10.xyz=nativeValue64.xyz;
vec4 nativeValue65=((r9).xyzx)*((r10).xyzx);r9.xyz=nativeValue65.xyz;
vec4 nativeValue66=((r9).xyxx)*(uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x00000000u,0x00000000u)));r9.xy=nativeValue66.xy;
vec4 nativeValue67=((r9).yyyy)+((r9).xxxx);r0.w=nativeValue67.w;
vec4 nativeValue68=fma((r9).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r0).wwww);r0.w=nativeValue68.w;
vec4 nativeValue69=sourceSat(fma((r10).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r0).wwww));r0.w=nativeValue69.w;
vec4 nativeValue70=fma((r0).wwww,uintBitsToFloat(uvec4(0x3f4ccccdu,0x3f4ccccdu,0x3f4ccccdu,0x3f4ccccdu)),uintBitsToFloat(uvec4(0x3e4ccccdu,0x3e4ccccdu,0x3e4ccccdu,0x3e4ccccdu)));r0.w=nativeValue70.w;
vec4 nativeValue71=sourceSat((r2).zwzz);r9.xy=nativeValue71.xy;
vec4 nativeValue72=fma((r9).xxxx,uintBitsToFloat(uvec4(0x3fe27629u,0x3ee9bd40u,0x3f96db6au,0xc0713b10u)),uintBitsToFloat(uvec4(0x00000000u,0x3eaebf66u,0xbe36db51u,0x40382181u)));r10.xyzw=nativeValue72.xyzw;
vec4 nativeValue73=uintBitsToFloat(uvec4(greaterThanEqual((r9).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x3e851eb8u,0x3f3851ecu,0x3f800000u))))*0xffffffffu);r11.xyzw=nativeValue73.xyzw;
vec4 nativeValue74=uintBitsToFloat((floatBitsToUint((r11).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r11.xyzw=nativeValue74.xyzw;
vec4 nativeValue75=((r11).yzwy)+((r11).xyzx);r11.xyz=nativeValue75.xyz;
vec4 nativeValue76=((r11).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r11.xyz=nativeValue76.xyz;
vec4 nativeValue77=((r11).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r11.xyz=nativeValue77.xyz;
vec4 nativeValue78=fract((r11).xyzx);r11.xyz=nativeValue78.xyz;
vec4 nativeValue79=((r10).xyzx)*((r11).xyzx);r10.xyz=nativeValue79.xyz;
vec4 nativeValue80=((r10).xxxy)*(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x40000000u,0x40000000u)));r9.zw=nativeValue80.zw;
vec4 nativeValue81=((r9).wwww)+((r9).zzzz);r7.w=nativeValue81.w;
vec4 nativeValue82=fma((r10).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r7).wwww);r7.w=nativeValue82.w;
vec4 nativeValue83=sourceSat(fma((r11).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r7).wwww));r7.w=nativeValue83.w;
vec4 nativeValue84=fma((r7).wwww,uintBitsToFloat(uvec4(0xbdccccd0u,0x3e4cccccu,0x3e4cccccu,0x00000000u)),uintBitsToFloat(uvec4(0x40000000u,0x3f4ccccdu,0x3f4ccccdu,0x00000000u)));r10.xyz=nativeValue84.xyz;
vec4 nativeValue85=fma((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0xc29b5428u,0xc0827ce1u)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x4203edf0u,0x40a79cb9u)));r11.xyzw=nativeValue85.xyzw;
vec4 nativeValue86=fma((r0).yyyy,uintBitsToFloat(uvec4(0xc1abbe62u,0xc0ec3027u,0xc0cba537u,0xc0397236u)),uintBitsToFloat(uvec4(0x3f800000u,0x3f6bf706u,0x3f5ea4fdu,0x3f39e269u)));r12.xyzw=nativeValue86.xyzw;
vec4 nativeValue87=fma((r0).yyyy,uintBitsToFloat(uvec4(0xbf003eeau,0xbded5cfbu,0xbfc9223au,0xbf6a5df2u)),uintBitsToFloat(uvec4(0x3fbfe8cdu,0x3f21b068u,0x3f10ee28u,0x3eccb253u)));r13.xyzw=nativeValue87.xyzw;
vec4 nativeValue88=fma((r11).xyzw,(r0).zzzz,(r12).xyzw);r11.xyzw=nativeValue88.xyzw;
vec4 nativeValue89=fma((r13).xxxy,(r0).zzzz,(r13).zzzw);r9.zw=nativeValue89.zw;
vec4 nativeValue90=uintBitsToFloat(uvec4(greaterThanEqual((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3bb60f1bu,0x3ce38eb0u,0x3e13e921u))))*0xffffffffu);r12.xyzw=nativeValue90.xyzw;
vec4 nativeValue91=uintBitsToFloat((floatBitsToUint((r12).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r12.xyzw=nativeValue91.xyzw;
vec4 nativeValue92=uintBitsToFloat(uvec4(greaterThanEqual((r0).yyyy,uintBitsToFloat(uvec4(0x3ebbbbc7u,0x3f44444au,0x3f800000u,0x00000000u))))*0xffffffffu);r13.xyz=nativeValue92.xyz;
vec4 nativeValue93=uintBitsToFloat((floatBitsToUint((r13).xxyz))&(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r13.yzw=nativeValue93.yzw;
vec4 nativeValue94=((r12).yzwy)+((r12).xyzx);r12.xyz=nativeValue94.xyz;
vec4 nativeValue95=((r12).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r12.xyz=nativeValue95.xyz;
vec4 nativeValue96=((r12).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r12.xyz=nativeValue96.xyz;
vec4 nativeValue97=fract((r12).xyzx);r12.xyz=nativeValue97.xyz;
vec4 nativeValue98=((r11).xyzx)*((r12).xyzx);r11.xyz=nativeValue98.xyz;
vec4 nativeValue99=((r13).zzwz)+((r13).yyzy);r0.yz=nativeValue99.yz;
vec4 nativeValue100=((r0).yyzy)+(uintBitsToFloat(uvec4(0x00000000u,0x358637bdu,0x358637bdu,0x00000000u)));r0.yz=nativeValue100.yz;
vec4 nativeValue101=((r0).yyzy)*(uintBitsToFloat(uvec4(0x00000000u,0x3f000000u,0x3f000000u,0x00000000u)));r0.yz=nativeValue101.yz;
vec4 nativeValue102=fract((r0).yyzy);r0.yz=nativeValue102.yz;
vec4 nativeValue103=((r9).zzwz)*((r0).yyzy);r0.yz=nativeValue103.yz;
vec4 nativeValue104=uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u));r7.w=nativeValue104.w;
vec4 nativeValue105=((r11).xxxy)*((r7).wwww);r9.zw=nativeValue105.zw;
vec4 nativeValue106=((r0).yyzy)+((r0).yyzy);r0.yz=nativeValue106.yz;
vec4 nativeValue107=((r9).wwww)+((r9).zzzz);r9.z=nativeValue107.z;
vec4 nativeValue108=fma((r7).wwww,(r11).zzzz,(r9).zzzz);r7.w=nativeValue108.w;
vec4 nativeValue109=fma((r11).wwww,(r12).wwww,(r7).wwww);r7.w=nativeValue109.w;
vec4 nativeValue110=((r0).zzzz)+((r0).yyyy);r0.y=nativeValue110.y;
vec4 nativeValue111=sourceSat(mix((r7).wwww,(r0).yyyy,notEqual(floatBitsToUint((r13).xxxx),uvec4(0u))));r0.y=nativeValue111.y;
vec4 nativeValue112=fma((r9).xxxx,uintBitsToFloat(uvec4(0xbf000000u,0xc0adc717u,0xbd800000u,0xc0b20000u)),uintBitsToFloat(uvec4(0x3f800000u,0x3fbf1c6du,0x3f402b95u,0x400da8dau)));r11.xyzw=nativeValue112.xyzw;
vec4 nativeValue113=uintBitsToFloat(uvec4(greaterThanEqual((r9).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x3dcccccdu,0x3e0d9dfeu,0x3e882b84u))))*0xffffffffu);r12.xyzw=nativeValue113.xyzw;
vec4 nativeValue114=uintBitsToFloat((floatBitsToUint((r12).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r12.xyzw=nativeValue114.xyzw;
vec4 nativeValue115=uintBitsToFloat(uvec4(greaterThanEqual((r9).xxxx,uintBitsToFloat(uvec4(0x3eb3bea9u,0x00000000u,0x3f31b3c0u,0x3f43677fu))))*0xffffffffu);r9.xzw=nativeValue115.xzw;
vec4 nativeValue116=uintBitsToFloat((floatBitsToUint((r9).xzwx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r13.xyz=nativeValue116.xyz;
vec4 nativeValue117=((r12).yzwy)+((r12).xyzx);r12.xyz=nativeValue117.xyz;
vec4 nativeValue118=((r12).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r12.xyz=nativeValue118.xyz;
vec4 nativeValue119=((r12).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r12.xyz=nativeValue119.xyz;
vec4 nativeValue120=fract((r12).xyzx);r12.xyz=nativeValue120.xyz;
vec4 nativeValue121=((r11).xyzx)*((r12).xyzx);r11.xyz=nativeValue121.xyz;
vec4 nativeValue122=((r13).yyyz)+((r13).xxxy);r9.zw=nativeValue122.zw;
vec4 nativeValue123=((r9).zzzw)+(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x358637bdu,0x358637bdu)));r9.zw=nativeValue123.zw;
vec4 nativeValue124=((r9).zzzw)*(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f000000u,0x3f000000u)));r9.zw=nativeValue124.zw;
vec4 nativeValue125=fract((r9).zwzz);r12.xy=nativeValue125.xy;
vec4 nativeValue126=((r10).wwww)*((r12).yyyy);r12.z=nativeValue126.z;
vec4 nativeValue127=uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u));r0.z=nativeValue127.z;
vec4 nativeValue128=((r11).xxxy)*((r0).zzzz);r9.zw=nativeValue128.zw;
vec4 nativeValue129=((r12).xzxx)*(uintBitsToFloat(uvec4(0x3f057258u,0x40000000u,0x00000000u,0x00000000u)));r11.xy=nativeValue129.xy;
vec4 nativeValue130=((r9).wwww)+((r9).zzzz);r7.w=nativeValue130.w;
vec4 nativeValue131=fma((r0).zzzz,(r11).zzzz,(r7).wwww);r0.z=nativeValue131.z;
vec4 nativeValue132=fma((r11).wwww,(r12).wwww,(r0).zzzz);r0.z=nativeValue132.z;
vec4 nativeValue133=((r11).yyyy)+((r11).xxxx);r7.w=nativeValue133.w;
vec4 nativeValue134=sourceSat(mix((r0).zzzz,(r7).wwww,notEqual(floatBitsToUint((r9).xxxx),uvec4(0u))));r0.z=nativeValue134.z;
vec4 nativeValue135=fma((r0).zzzz,uintBitsToFloat(uvec4(0xbe4ccccdu,0xbe4ccccdu,0xbe4ccccdu,0xbe4ccccdu)),uintBitsToFloat(uvec4(0x3dcccccdu,0x3dcccccdu,0x3dcccccdu,0x3dcccccdu)));r0.z=nativeValue135.z;
vec4 nativeValue136=fma((r0).yyyy,uintBitsToFloat(uvec4(0x3f000000u,0x00000000u,0x00000000u,0x00000000u)),-((r0).zzzz));r9.xzw=nativeValue136.xzw;
vec4 nativeValue137=sourceSat((C_cb0[2]).xxxx);r0.y=nativeValue137.y;
vec4 nativeValue138=((r0).yyyy)*((r9).xxzw);r9.xzw=nativeValue138.xzw;
vec4 nativeValue139=fma((r0).wwww,(r10).xyzx,(r9).xzwx);r10.xyz=nativeValue139.xyz;
vec4 nativeValue140=fma((r7).xxxx,uintBitsToFloat(uvec4(0x3eccccccu,0x3eccccccu,0x3eccccccu,0x3eccccccu)),uintBitsToFloat(uvec4(0x3f19999au,0x3f19999au,0x3f19999au,0x3f19999au)));r0.y=nativeValue140.y;
vec4 nativeValue141=fma((r9).yyyy,uintBitsToFloat(uvec4(0x3e17f3cfu,0x3fa2789eu,0x41a04328u,0x00000000u)),uintBitsToFloat(uvec4(0x3f1a8ea4u,0xbf8d2a63u,0xc23e76b0u,0x00000000u)));r11.xyzw=nativeValue141.xyzw;
vec4 nativeValue142=fma((r9).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3f5f8423u,0x421d2d30u,0x408ade8fu)),uintBitsToFloat(uvec4(0x00000000u,0xbe196f22u,0xc12b9aa0u,0xc055bd1fu)));r12.xyzw=nativeValue142.xyzw;
vec4 nativeValue143=((r9).yyyy)*((r9).yyyy);r0.z=nativeValue143.z;
vec4 nativeValue144=fma((r11).xyzw,(r0).zzzz,(r12).xyzw);r11.xyzw=nativeValue144.xyzw;
vec4 nativeValue145=uintBitsToFloat(uvec4(greaterThanEqual((r9).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3ef49f51u,0x3f4ccccdu,0x3f78e38au))))*0xffffffffu);r9.xyzw=nativeValue145.xyzw;
vec4 nativeValue146=uintBitsToFloat((floatBitsToUint((r9).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r9.xyzw=nativeValue146.xyzw;
vec4 nativeValue147=((r9).yzwy)+((r9).xyzx);r9.xyz=nativeValue147.xyz;
vec4 nativeValue148=((r9).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r9.xyz=nativeValue148.xyz;
vec4 nativeValue149=((r9).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r9.xyz=nativeValue149.xyz;
vec4 nativeValue150=fract((r9).xyzx);r9.xyz=nativeValue150.xyz;
vec4 nativeValue151=((r11).xyzx)*((r9).xyzx);r9.xyz=nativeValue151.xyz;
vec4 nativeValue152=uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u));r0.z=nativeValue152.z;
vec4 nativeValue153=((r9).xyxx)*((r0).zzzz);r9.xy=nativeValue153.xy;
vec4 nativeValue154=((r9).yyyy)+((r9).xxxx);r0.w=nativeValue154.w;
vec4 nativeValue155=fma((r0).zzzz,(r9).zzzz,(r0).wwww);r0.z=nativeValue155.z;
vec4 nativeValue156=sourceSat(fma((r11).wwww,(r9).wwww,(r0).zzzz));r0.z=nativeValue156.z;
vec4 nativeValue157=fma((r0).zzzz,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)),uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r0.z=nativeValue157.z;
vec4 nativeValue158=((r0).zzzz)*((r0).yyyy);r0.y=nativeValue158.y;
vec4 nativeValue159=((r0).yyyy)*(uintBitsToFloat(uvec4(0x3fe66666u,0x3fe66666u,0x3fe66666u,0x3fe66666u)));r6.w=nativeValue159.w;
vec4 nativeValue160=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x0000000au,0x0000000au,0x0000000au,0x0000000au)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).xxxx));r0.x=nativeValue160.x;
uint nativeUavAddress161=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress161<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress161]=uintBitsToFloat(uvec4(0x3e4ccccdu,0x3f19999au,0x00000000u,0x00000000u));
vec4 nativeValue162=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r9.xyzw=nativeValue162.xyzw;
vec4 nativeValue163=uintBitsToFloat(uvec4(0x3e99999au,0x3f066666u,0x00000000u,0x00000000u));r11.xy=nativeValue163.xy;
vec4 nativeValue164=(r7).yyyz;r11.zw=nativeValue164.zw;
uint nativeUavAddress165=(floatBitsToUint((r9).xxxx)).x;
if(nativeUavAddress165<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress165]=(r11).xyzw;
uint nativeUavAddress166=(floatBitsToUint((r9).yyyy)).x;
if(nativeUavAddress166<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress166]=uintBitsToFloat(uvec4(0x3e4ccccdu,0x3f19999au,0x00000000u,0x00000000u));
uint nativeUavAddress167=(floatBitsToUint((r9).zzzz)).x;
if(nativeUavAddress167<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress167]=(r1).xyzw;
uint nativeUavAddress168=(floatBitsToUint((r9).wwww)).x;
if(nativeUavAddress168<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress168]=(r3).xyzw;
vec4 nativeValue169=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000005u,0x00000006u,0x00000007u,0x00000008u)))));r1.xyzw=nativeValue169.xyzw;
vec4 nativeValue170=(r4).xxxx;r8.w=nativeValue170.w;
uint nativeUavAddress171=(floatBitsToUint((r1).xxxx)).x;
if(nativeUavAddress171<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress171]=(r8).xyzw;
vec4 nativeValue172=(r4).zzzz;r10.w=nativeValue172.w;
uint nativeUavAddress173=(floatBitsToUint((r1).yyyy)).x;
if(nativeUavAddress173<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress173]=(r10).xyzw;
vec4 nativeValue174=(r4).wwww;r6.x=nativeValue174.x;
vec4 nativeValue175=(r7).xxxx;r6.y=nativeValue175.y;
uint nativeUavAddress176=(floatBitsToUint((r1).zzzz)).x;
if(nativeUavAddress176<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress176]=(r6).xyzw;
vec4 nativeValue177=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r4.x=nativeValue177.x;
vec4 nativeValue178=(r5).xxxy;r4.zw=nativeValue178.zw;
uint nativeUavAddress179=(floatBitsToUint((r1).wwww)).x;
if(nativeUavAddress179<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress179]=(r4).xyzw;
vec4 nativeValue180=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000009u,0x00000009u,0x00000009u,0x00000009u)))));r0.y=nativeValue180.y;
vec4 nativeValue181=(r5).zwzz;r2.xy=nativeValue181.xy;
uint nativeUavAddress182=(floatBitsToUint((r0).yyyy)).x;
if(nativeUavAddress182<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress182]=(r2).xyzw;
}
return;
}

void main(){d2SourceCompute();}
