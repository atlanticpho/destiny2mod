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
vec4 r0,r1,r2,r3,r4,r5,r6,r7,r8,r9,r10,r11,r12,r13,r14,r15;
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
vec4 nativeValue11=sourceLoad_t0(floatBitsToUint((r2).wwww)).yzxw;r2.z=nativeValue11.z;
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
vec4 nativeValue54=sourceSat(((r1).wwww)*(uintBitsToFloat(uvec4(0x41a00000u,0x41a00000u,0x41a00000u,0x41a00000u))));r0.w=nativeValue54.w;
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
vec4 nativeValue70=fma((r0).wwww,uintBitsToFloat(uvec4(0x3fb33333u,0x3f000000u,0x3f000000u,0x00000000u)),uintBitsToFloat(uvec4(0x3dcccccdu,0x3f000000u,0x3f000000u,0x00000000u)));r9.xyz=nativeValue70.xyz;
vec4 nativeValue71=sourceSat((r2).zzzz);r0.w=nativeValue71.w;
vec4 nativeValue72=fma((r0).wwww,uintBitsToFloat(uvec4(0x3fe27629u,0x3ee9bd40u,0x3f96db6au,0xc0713b10u)),uintBitsToFloat(uvec4(0x00000000u,0x3eaebf66u,0xbe36db51u,0x40382181u)));r10.xyzw=nativeValue72.xyzw;
vec4 nativeValue73=uintBitsToFloat(uvec4(greaterThanEqual((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x3e851eb8u,0x3f3851ecu,0x3f800000u))))*0xffffffffu);r11.xyzw=nativeValue73.xyzw;
vec4 nativeValue74=uintBitsToFloat((floatBitsToUint((r11).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r11.xyzw=nativeValue74.xyzw;
vec4 nativeValue75=((r11).yzwy)+((r11).xyzx);r11.xyz=nativeValue75.xyz;
vec4 nativeValue76=((r11).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r11.xyz=nativeValue76.xyz;
vec4 nativeValue77=((r11).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r11.xyz=nativeValue77.xyz;
vec4 nativeValue78=fract((r11).xyzx);r11.xyz=nativeValue78.xyz;
vec4 nativeValue79=((r10).xyzx)*((r11).xyzx);r10.xyz=nativeValue79.xyz;
vec4 nativeValue80=((r10).xyxx)*(uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x00000000u,0x00000000u)));r10.xy=nativeValue80.xy;
vec4 nativeValue81=((r10).yyyy)+((r10).xxxx);r7.w=nativeValue81.w;
vec4 nativeValue82=fma((r10).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r7).wwww);r7.w=nativeValue82.w;
vec4 nativeValue83=sourceSat(fma((r11).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r7).wwww));r7.w=nativeValue83.w;
vec4 nativeValue84=fma((r7).wwww,uintBitsToFloat(uvec4(0x00000000u,0x3e4cccccu,0x3e4cccccu,0x00000000u)),uintBitsToFloat(uvec4(0x3f800000u,0x3f4ccccdu,0x3f4ccccdu,0x00000000u)));r10.xyz=nativeValue84.xyz;
vec4 nativeValue85=fma((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0xc2558f80u,0x41c04070u,0x42d5fa20u)),uintBitsToFloat(uvec4(0x00000000u,0x41b8e040u,0xc08295c0u,0xc27b0540u)));r11.xyzw=nativeValue85.xyzw;
vec4 nativeValue86=fma((r0).yyyy,uintBitsToFloat(uvec4(0xc1086dbbu,0xc0deb8c9u,0xc074be40u,0x4120c960u)),uintBitsToFloat(uvec4(0x3f800000u,0x3f78a86du,0x3f5a6117u,0xbe799913u)));r12.xyzw=nativeValue86.xyzw;
vec4 nativeValue87=fma((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3daf0cfeu,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0xbe61a36eu,0x00000000u)));r13.xyz=nativeValue87.xyz;
vec4 nativeValue88=fma((r0).yyyy,uintBitsToFloat(uvec4(0xbec02be9u,0xbeaf1002u,0x3e3cb3e5u,0x00000000u)),uintBitsToFloat(uvec4(0x3dd08a26u,0x3dbd65a1u,0xbd4a5acdu,0x00000000u)));r14.xyz=nativeValue88.xyz;
vec4 nativeValue89=fma((r11).xyzw,(r0).zzzz,(r12).xyzw);r11.xyzw=nativeValue89.xyzw;
vec4 nativeValue90=fma((r13).xyzx,(r0).zzzz,(r14).xyzx);r12.xyz=nativeValue90.xyz;
vec4 nativeValue91=uintBitsToFloat(uvec4(greaterThanEqual((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3c76f08du,0x3e095bbcu,0x3e76f007u))))*0xffffffffu);r13.xyzw=nativeValue91.xyzw;
vec4 nativeValue92=uintBitsToFloat((floatBitsToUint((r13).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r13.xyzw=nativeValue92.xyzw;
vec4 nativeValue93=uintBitsToFloat(uvec4(greaterThanEqual((r0).yyyy,uintBitsToFloat(uvec4(0x3e8ae6ebu,0x3e8f353bu,0x3e9b8045u,0x3f800000u))))*0xffffffffu);r14.xyzw=nativeValue93.xyzw;
vec4 nativeValue94=uintBitsToFloat((floatBitsToUint((r14).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r15.xyzw=nativeValue94.xyzw;
vec4 nativeValue95=((r13).yzwy)+((r13).xyzx);r13.xyz=nativeValue95.xyz;
vec4 nativeValue96=((r13).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r13.xyz=nativeValue96.xyz;
vec4 nativeValue97=((r13).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r13.xyz=nativeValue97.xyz;
vec4 nativeValue98=fract((r13).xyzx);r13.xyz=nativeValue98.xyz;
vec4 nativeValue99=((r11).xyzx)*((r13).xyzx);r11.xyz=nativeValue99.xyz;
vec4 nativeValue100=((r15).yzwy)+((r15).xyzx);r13.xyz=nativeValue100.xyz;
vec4 nativeValue101=((r13).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r13.xyz=nativeValue101.xyz;
vec4 nativeValue102=((r13).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r13.xyz=nativeValue102.xyz;
vec4 nativeValue103=fract((r13).xyzx);r13.xyz=nativeValue103.xyz;
vec4 nativeValue104=((r12).xyzx)*((r13).xyzx);r12.xyz=nativeValue104.xyz;
vec4 nativeValue105=uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u));r0.y=nativeValue105.y;
vec4 nativeValue106=((r11).xyxx)*((r0).yyyy);r11.xy=nativeValue106.xy;
vec4 nativeValue107=((r12).xyxx)+((r12).xyxx);r12.xy=nativeValue107.xy;
vec4 nativeValue108=((r11).yyyy)+((r11).xxxx);r0.z=nativeValue108.z;
vec4 nativeValue109=fma((r0).yyyy,(r11).zzzz,(r0).zzzz);r0.y=nativeValue109.y;
vec4 nativeValue110=fma((r11).wwww,(r13).wwww,(r0).yyyy);r0.y=nativeValue110.y;
vec4 nativeValue111=((r12).yyyy)+((r12).xxxx);r0.z=nativeValue111.z;
vec4 nativeValue112=fma((r12).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r0).zzzz);r0.z=nativeValue112.z;
vec4 nativeValue113=sourceSat(mix((r0).yyyy,(r0).zzzz,notEqual(floatBitsToUint((r14).xxxx),uvec4(0u))));r0.y=nativeValue113.y;
vec4 nativeValue114=fma((r0).yyyy,uintBitsToFloat(uvec4(0xbdcccccdu,0xbdcccccdu,0xbdcccccdu,0x00000000u)),uintBitsToFloat(uvec4(0x3dcccccdu,0x00000000u,0x00000000u,0x00000000u)));r11.xyz=nativeValue114.xyz;
vec4 nativeValue115=fma((r0).wwww,uintBitsToFloat(uvec4(0xbf000000u,0xc0adc717u,0xbd800000u,0xc0b20000u)),uintBitsToFloat(uvec4(0x3f800000u,0x3fbf1c6du,0x3f402b95u,0x400da8dau)));r12.xyzw=nativeValue115.xyzw;
vec4 nativeValue116=uintBitsToFloat(uvec4(greaterThanEqual((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x3dcccccdu,0x3e0d9dfeu,0x3e882b84u))))*0xffffffffu);r13.xyzw=nativeValue116.xyzw;
vec4 nativeValue117=uintBitsToFloat((floatBitsToUint((r13).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r13.xyzw=nativeValue117.xyzw;
vec4 nativeValue118=uintBitsToFloat(uvec4(greaterThanEqual((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x3eb3bea9u,0x3f31b3c0u,0x3f43677fu))))*0xffffffffu);r0.yzw=nativeValue118.yzw;
vec4 nativeValue119=uintBitsToFloat((floatBitsToUint((r0).yzwy))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r14.xyz=nativeValue119.xyz;
vec4 nativeValue120=((r13).yzwy)+((r13).xyzx);r13.xyz=nativeValue120.xyz;
vec4 nativeValue121=((r13).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r13.xyz=nativeValue121.xyz;
vec4 nativeValue122=((r13).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r13.xyz=nativeValue122.xyz;
vec4 nativeValue123=fract((r13).xyzx);r13.xyz=nativeValue123.xyz;
vec4 nativeValue124=((r12).xyzx)*((r13).xyzx);r12.xyz=nativeValue124.xyz;
vec4 nativeValue125=((r14).yyyz)+((r14).xxxy);r0.zw=nativeValue125.zw;
vec4 nativeValue126=((r0).zzzw)+(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x358637bdu,0x358637bdu)));r0.zw=nativeValue126.zw;
vec4 nativeValue127=((r0).zzzw)*(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f000000u,0x3f000000u)));r0.zw=nativeValue127.zw;
vec4 nativeValue128=fract((r0).zwzz);r13.xy=nativeValue128.xy;
vec4 nativeValue129=((r10).wwww)*((r13).yyyy);r13.z=nativeValue129.z;
vec4 nativeValue130=uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u));r0.z=nativeValue130.z;
vec4 nativeValue131=((r12).xyxx)*((r0).zzzz);r12.xy=nativeValue131.xy;
vec4 nativeValue132=((r13).xzxx)*(uintBitsToFloat(uvec4(0x3f057258u,0x40000000u,0x00000000u,0x00000000u)));r13.xy=nativeValue132.xy;
vec4 nativeValue133=((r12).yyyy)+((r12).xxxx);r0.w=nativeValue133.w;
vec4 nativeValue134=fma((r0).zzzz,(r12).zzzz,(r0).wwww);r0.z=nativeValue134.z;
vec4 nativeValue135=fma((r12).wwww,(r13).wwww,(r0).zzzz);r0.z=nativeValue135.z;
vec4 nativeValue136=((r13).yyyy)+((r13).xxxx);r0.w=nativeValue136.w;
vec4 nativeValue137=sourceSat(mix((r0).zzzz,(r0).wwww,notEqual(floatBitsToUint((r0).yyyy),uvec4(0u))));r0.y=nativeValue137.y;
vec4 nativeValue138=fma((r0).yyyy,uintBitsToFloat(uvec4(0xbca3d70au,0xbca3d70au,0xbca3d70au,0xbca3d70au)),uintBitsToFloat(uvec4(0x3c23d70au,0x3c23d70au,0x3c23d70au,0x3c23d70au)));r0.y=nativeValue138.y;
vec4 nativeValue139=(-((r0).yyyy))+((r11).xxyz);r0.yzw=nativeValue139.yzw;
vec4 nativeValue140=sourceSat((C_cb0[2]).xxxx);r7.w=nativeValue140.w;
vec4 nativeValue141=((r0).yyzw)*((r7).wwww);r0.yzw=nativeValue141.yzw;
vec4 nativeValue142=fma((r9).xyzx,(r10).xyzx,(r0).yzwy);r9.xyz=nativeValue142.xyz;
vec4 nativeValue143=fma((r7).xxxx,uintBitsToFloat(uvec4(0x3d4cccd0u,0x3d4cccd0u,0x3d4cccd0u,0x3d4cccd0u)),uintBitsToFloat(uvec4(0x3f733333u,0x3f733333u,0x3f733333u,0x3f733333u)));r0.y=nativeValue143.y;
vec4 nativeValue144=sourceSat((uintBitsToFloat(uvec4(0x3fa00000u,0x3fa00000u,0x3fa00000u,0x3fa00000u)))*((C_cb0[3]).xxxx));r0.z=nativeValue144.z;
vec4 nativeValue145=fma((r0).zzzz,uintBitsToFloat(uvec4(0x406e5a81u,0xbebef0d0u,0x409d499du,0x00000000u)),uintBitsToFloat(uvec4(0xbf22149cu,0x3ed89225u,0xbff3afd9u,0x00000000u)));r10.xyz=nativeValue145.xyz;
vec4 nativeValue146=fma((r0).zzzz,uintBitsToFloat(uvec4(0xbe6b3f21u,0x40776339u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x3f52f640u,0xc00637a4u,0x00000000u,0x00000000u)));r11.xy=nativeValue146.xy;
vec4 nativeValue147=uintBitsToFloat(uvec4(greaterThanEqual((r0).zzzz,uintBitsToFloat(uvec4(0x3e2e147bu,0x3e83f9c6u,0x3ee147aeu,0x00000000u))))*0xffffffffu);r12.xyz=nativeValue147.xyz;
vec4 nativeValue148=uintBitsToFloat((floatBitsToUint((r12).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r12.xyz=nativeValue148.xyz;
vec4 nativeValue149=uintBitsToFloat(uvec4(greaterThanEqual((r0).zzzz,uintBitsToFloat(uvec4(0x3f07bb51u,0x3f369cfeu,0x3f4d1e32u,0x3f800000u))))*0xffffffffu);r13.xyzw=nativeValue149.xyzw;
vec4 nativeValue150=uintBitsToFloat((floatBitsToUint((r13).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r14.xyzw=nativeValue150.xyzw;
vec4 nativeValue151=((r12).yyyz)+((r12).xxxy);r0.zw=nativeValue151.zw;
vec4 nativeValue152=((r0).zzzw)+(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x358637bdu,0x358637bdu)));r0.zw=nativeValue152.zw;
vec4 nativeValue153=((r0).zzzw)*(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f000000u,0x3f000000u)));r0.zw=nativeValue153.zw;
vec4 nativeValue154=fract((r0).zzzw);r0.zw=nativeValue154.zw;
vec4 nativeValue155=((r10).xxxy)*((r0).zzzw);r0.zw=nativeValue155.zw;
vec4 nativeValue156=((r14).yzyw)+((r14).xyxz);r10.xyw=nativeValue156.xyw;
vec4 nativeValue157=((r10).xyxw)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x00000000u,0x358637bdu)));r10.xyw=nativeValue157.xyw;
vec4 nativeValue158=((r10).xyxw)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x00000000u,0x3f000000u)));r10.xyw=nativeValue158.xyw;
vec4 nativeValue159=fract((r10).xyxw);r10.xyw=nativeValue159.xyw;
vec4 nativeValue160=((r11).xyxx)*((r10).xyxx);r10.xy=nativeValue160.xy;
vec4 nativeValue161=uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u));r7.w=nativeValue161.w;
vec4 nativeValue162=((r0).zzzw)*((r7).wwww);r0.zw=nativeValue162.zw;
vec4 nativeValue163=((r10).xyxx)*(uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x00000000u,0x00000000u)));r10.xy=nativeValue163.xy;
vec4 nativeValue164=((r0).wwww)+((r0).zzzz);r0.z=nativeValue164.z;
vec4 nativeValue165=fma((r10).zzzz,(r12).zzzz,(r0).zzzz);r0.z=nativeValue165.z;
vec4 nativeValue166=((r10).yyyy)+((r10).xxxx);r0.w=nativeValue166.w;
vec4 nativeValue167=fma((r10).wwww,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r0).wwww);r0.w=nativeValue167.w;
vec4 nativeValue168=fma((r14).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r0).wwww);r0.w=nativeValue168.w;
vec4 nativeValue169=sourceSat(mix((r0).zzzz,(r0).wwww,notEqual(floatBitsToUint((r13).xxxx),uvec4(0u))));r0.z=nativeValue169.z;
vec4 nativeValue170=fma((r0).zzzz,uintBitsToFloat(uvec4(0x3f333333u,0x3f333333u,0x3f333333u,0x3f333333u)),uintBitsToFloat(uvec4(0x3f333333u,0x3f333333u,0x3f333333u,0x3f333333u)));r0.z=nativeValue170.z;
vec4 nativeValue171=((r0).zzzz)*((r0).yyyy);r6.w=nativeValue171.w;
vec4 nativeValue172=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x0000000au,0x0000000au,0x0000000au,0x0000000au)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).xxxx));r0.x=nativeValue172.x;
uint nativeUavAddress173=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress173<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress173]=uintBitsToFloat(uvec4(0x3e4ccccdu,0x3f19999au,0x00000000u,0x00000000u));
vec4 nativeValue174=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r10.xyzw=nativeValue174.xyzw;
vec4 nativeValue175=uintBitsToFloat(uvec4(0x3e99999au,0x3f066666u,0x00000000u,0x00000000u));r11.xy=nativeValue175.xy;
vec4 nativeValue176=(r7).yyyz;r11.zw=nativeValue176.zw;
uint nativeUavAddress177=(floatBitsToUint((r10).xxxx)).x;
if(nativeUavAddress177<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress177]=(r11).xyzw;
uint nativeUavAddress178=(floatBitsToUint((r10).yyyy)).x;
if(nativeUavAddress178<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress178]=uintBitsToFloat(uvec4(0x3e4ccccdu,0x3f19999au,0x00000000u,0x00000000u));
uint nativeUavAddress179=(floatBitsToUint((r10).zzzz)).x;
if(nativeUavAddress179<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress179]=(r1).xyzw;
uint nativeUavAddress180=(floatBitsToUint((r10).wwww)).x;
if(nativeUavAddress180<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress180]=(r3).xyzw;
vec4 nativeValue181=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000005u,0x00000006u,0x00000007u,0x00000008u)))));r1.xyzw=nativeValue181.xyzw;
vec4 nativeValue182=(r4).xxxx;r8.w=nativeValue182.w;
uint nativeUavAddress183=(floatBitsToUint((r1).xxxx)).x;
if(nativeUavAddress183<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress183]=(r8).xyzw;
vec4 nativeValue184=(r4).zzzz;r9.w=nativeValue184.w;
uint nativeUavAddress185=(floatBitsToUint((r1).yyyy)).x;
if(nativeUavAddress185<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress185]=(r9).xyzw;
vec4 nativeValue186=(r4).wwww;r6.x=nativeValue186.x;
vec4 nativeValue187=(r7).xxxx;r6.y=nativeValue187.y;
uint nativeUavAddress188=(floatBitsToUint((r1).zzzz)).x;
if(nativeUavAddress188<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress188]=(r6).xyzw;
vec4 nativeValue189=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r4.x=nativeValue189.x;
vec4 nativeValue190=(r5).xxxy;r4.zw=nativeValue190.zw;
uint nativeUavAddress191=(floatBitsToUint((r1).wwww)).x;
if(nativeUavAddress191<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress191]=(r4).xyzw;
vec4 nativeValue192=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000009u,0x00000009u,0x00000009u,0x00000009u)))));r0.y=nativeValue192.y;
vec4 nativeValue193=(r5).zwzz;r2.xy=nativeValue193.xy;
vec4 nativeValue194=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.w=nativeValue194.w;
uint nativeUavAddress195=(floatBitsToUint((r0).yyyy)).x;
if(nativeUavAddress195<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress195]=(r2).xyzw;
}
return;
}

void main(){d2SourceCompute();}
