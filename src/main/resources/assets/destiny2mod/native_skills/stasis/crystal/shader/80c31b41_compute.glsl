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
vec4 nativeValue9=sourceLoad_t0(floatBitsToUint((r2).yyyy)).wxyz;r4.xyzw=nativeValue9.xyzw;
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
vec4 nativeValue41=sourceSat((r5).zwzz);r7.xy=nativeValue41.xy;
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
vec4 nativeValue72=fma((r10).xxxx,uintBitsToFloat(uvec4(0x3fe27629u,0x3ee9bd40u,0x3f96db6au,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0x3eaebf66u,0xbe36db51u,0x00000000u)));r11.xyz=nativeValue72.xyz;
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
vec4 nativeValue84=fma((r0).wwww,uintBitsToFloat(uvec4(0xbe800000u,0x3e4cccccu,0x3e4cccccu,0x00000000u)),uintBitsToFloat(uvec4(0x3f800000u,0x3e99999au,0x3e99999au,0x00000000u)));r11.xyz=nativeValue84.xyz;
vec4 nativeValue85=((r9).xyzx)*((r11).xyzx);r9.xyz=nativeValue85.xyz;
vec4 nativeValue86=fma((r0).yyyy,uintBitsToFloat(uvec4(0x409b04cfu,0x40914eb8u,0x3fa24841u,0xc1bc3388u)),uintBitsToFloat(uvec4(0xc0b55decu,0xc0a87530u,0xbfc062a2u,0x42282f7cu)));r11.xyzw=nativeValue86.xyzw;
vec4 nativeValue87=fma((r0).yyyy,uintBitsToFloat(uvec4(0x3fd89d8cu,0x3fc893d1u,0x3e0003acu,0xc1caa7c8u)),uintBitsToFloat(uvec4(0x3f800000u,0x3f8161f6u,0x3f98fd76u,0x40c4b2a0u)));r12.xyzw=nativeValue87.xyzw;
vec4 nativeValue88=fma((r0).yyyy,uintBitsToFloat(uvec4(0xc2737820u,0x43218bb0u,0xc210c238u,0x00000000u)),uintBitsToFloat(uvec4(0x42f399c0u,0xc3cba248u,0x42e1ae30u,0x00000000u)));r13.xyz=nativeValue88.xyz;
vec4 nativeValue89=fma((r0).yyyy,uintBitsToFloat(uvec4(0xc2a3d820u,0x43a869b8u,0xc2ed9260u,0x00000000u)),uintBitsToFloat(uvec4(0x419bdac0u,0xc2b58dc8u,0x42288a98u,0x00000000u)));r14.xyz=nativeValue89.xyz;
vec4 nativeValue90=fma((r11).xyzw,(r0).zzzz,(r12).xyzw);r11.xyzw=nativeValue90.xyzw;
vec4 nativeValue91=fma((r13).xyzx,(r0).zzzz,(r14).xyzx);r12.xyz=nativeValue91.xyz;
vec4 nativeValue92=uintBitsToFloat(uvec4(greaterThanEqual((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3e1c28f6u,0x3ec5cd70u,0x3f1c28f6u))))*0xffffffffu);r13.xyzw=nativeValue92.xyzw;
vec4 nativeValue93=uintBitsToFloat((floatBitsToUint((r13).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r13.xyzw=nativeValue93.xyzw;
vec4 nativeValue94=uintBitsToFloat(uvec4(greaterThanEqual((r0).yyyy,uintBitsToFloat(uvec4(0x3f426e98u,0x3f53126fu,0x3f667c39u,0x3f800000u))))*0xffffffffu);r14.xyzw=nativeValue94.xyzw;
vec4 nativeValue95=uintBitsToFloat((floatBitsToUint((r14).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r15.xyzw=nativeValue95.xyzw;
vec4 nativeValue96=((r13).yyzw)+((r13).xxyz);r0.yzw=nativeValue96.yzw;
vec4 nativeValue97=((r0).yyzw)+(uintBitsToFloat(uvec4(0x00000000u,0x358637bdu,0x358637bdu,0x358637bdu)));r0.yzw=nativeValue97.yzw;
vec4 nativeValue98=((r0).yyzw)*(uintBitsToFloat(uvec4(0x00000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r0.yzw=nativeValue98.yzw;
vec4 nativeValue99=fract((r0).yyzw);r0.yzw=nativeValue99.yzw;
vec4 nativeValue100=((r11).xxyz)*((r0).yyzw);r0.yzw=nativeValue100.yzw;
vec4 nativeValue101=((r15).yzwy)+((r15).xyzx);r11.xyz=nativeValue101.xyz;
vec4 nativeValue102=((r11).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r11.xyz=nativeValue102.xyz;
vec4 nativeValue103=((r11).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r11.xyz=nativeValue103.xyz;
vec4 nativeValue104=fract((r11).xyzx);r11.xyz=nativeValue104.xyz;
vec4 nativeValue105=((r12).xyzx)*((r11).xyzx);r11.xyz=nativeValue105.xyz;
vec4 nativeValue106=uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u));r7.z=nativeValue106.z;
vec4 nativeValue107=((r0).yyzy)*((r7).zzzz);r0.yz=nativeValue107.yz;
vec4 nativeValue108=((r11).xyxx)+((r11).xyxx);r11.xy=nativeValue108.xy;
vec4 nativeValue109=((r0).zzzz)+((r0).yyyy);r0.y=nativeValue109.y;
vec4 nativeValue110=fma((r7).zzzz,(r0).wwww,(r0).yyyy);r0.y=nativeValue110.y;
vec4 nativeValue111=fma((r11).wwww,(r13).wwww,(r0).yyyy);r0.y=nativeValue111.y;
vec4 nativeValue112=((r11).yyyy)+((r11).xxxx);r0.z=nativeValue112.z;
vec4 nativeValue113=fma((r11).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r0).zzzz);r0.z=nativeValue113.z;
vec4 nativeValue114=sourceSat(mix((r0).yyyy,(r0).zzzz,notEqual(floatBitsToUint((r14).xxxx),uvec4(0u))));r0.y=nativeValue114.y;
vec4 nativeValue115=fma((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3dccccd0u,0x3f666666u,0x3f666666u)),uintBitsToFloat(uvec4(0x00000000u,0x3f666666u,0x3dcccccdu,0x3dcccccdu)));r0.yzw=nativeValue115.yzw;
vec4 nativeValue116=((r0).yzwy)*((r9).xyzx);r9.xyz=nativeValue116.xyz;
vec4 nativeValue117=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x0000000au,0x0000000au,0x0000000au,0x0000000au)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).xxxx));r0.x=nativeValue117.x;
uint nativeUavAddress118=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress118<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress118]=uintBitsToFloat(uvec4(0x3e4ccccdu,0x3f19999au,0x00000000u,0x00000000u));
vec4 nativeValue119=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r11.xyzw=nativeValue119.xyzw;
vec4 nativeValue120=uintBitsToFloat(uvec4(0x3e99999au,0x3f066666u,0x00000000u,0x00000000u));r10.xy=nativeValue120.xy;
vec4 nativeValue121=(r7).yyyy;r10.w=nativeValue121.w;
uint nativeUavAddress122=(floatBitsToUint((r11).xxxx)).x;
if(nativeUavAddress122<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress122]=(r10).xyzw;
uint nativeUavAddress123=(floatBitsToUint((r11).yyyy)).x;
if(nativeUavAddress123<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress123]=uintBitsToFloat(uvec4(0x3e4ccccdu,0x3f19999au,0x00000000u,0x00000000u));
uint nativeUavAddress124=(floatBitsToUint((r11).zzzz)).x;
if(nativeUavAddress124<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress124]=(r1).xyzw;
uint nativeUavAddress125=(floatBitsToUint((r11).wwww)).x;
if(nativeUavAddress125<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress125]=(r3).xyzw;
vec4 nativeValue126=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000005u,0x00000006u,0x00000007u,0x00000008u)))));r1.xyzw=nativeValue126.xyzw;
vec4 nativeValue127=(r4).yyyy;r8.w=nativeValue127.w;
uint nativeUavAddress128=(floatBitsToUint((r1).xxxx)).x;
if(nativeUavAddress128<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress128]=(r8).xyzw;
vec4 nativeValue129=(r4).zzzz;r9.w=nativeValue129.w;
uint nativeUavAddress130=(floatBitsToUint((r1).yyyy)).x;
if(nativeUavAddress130<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress130]=(r9).xyzw;
vec4 nativeValue131=(r4).wwww;r6.x=nativeValue131.x;
vec4 nativeValue132=fma((r7).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x3f800000u,0x00000000u,0x3f000000u)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x3f000000u)));r6.yw=nativeValue132.yw;
uint nativeUavAddress133=(floatBitsToUint((r1).zzzz)).x;
if(nativeUavAddress133<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress133]=(r6).xyzw;
vec4 nativeValue134=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r4.y=nativeValue134.y;
vec4 nativeValue135=(r5).xxxy;r4.zw=nativeValue135.zw;
uint nativeUavAddress136=(floatBitsToUint((r1).wwww)).x;
if(nativeUavAddress136<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress136]=(r4).xyzw;
vec4 nativeValue137=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000009u,0x00000009u,0x00000009u,0x00000009u)))));r0.y=nativeValue137.y;
vec4 nativeValue138=(r5).zwzz;r2.xy=nativeValue138.xy;
uint nativeUavAddress139=(floatBitsToUint((r0).yyyy)).x;
if(nativeUavAddress139<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress139]=(r2).xyzw;
}
return;
}

void main(){d2SourceCompute();}
