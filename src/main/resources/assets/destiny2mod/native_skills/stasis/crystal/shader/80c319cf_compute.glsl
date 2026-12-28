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
vec4 r0,r1,r2,r3,r4,r5,r6,r7,r8,r9,r10,r11;
vec4 nativeValue0=(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)))+((C_cb0[88]).xxxx);r0.x=nativeValue0.x;
vec4 nativeValue1=uintBitsToFloat(sourceFtou((r0).xxxx));r0.x=nativeValue1.x;
vec4 nativeValue2=uintBitsToFloat(uvec4(lessThan(floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx),floatBitsToUint((r0).xxxx)))*0xffffffffu);r0.x=nativeValue2.x;
if(floatBitsToUint((r0).xxxx).x!=0u){
vec4 nativeValue3=uintBitsToFloat(sourceFtou((C_cb0[90]).xxxx));r0.x=nativeValue3.x;
vec4 nativeValue4=uintBitsToFloat(sourceFtou((C_cb0[89]).xxxx));r0.y=nativeValue4.y;
vec4 nativeValue5=uintBitsToFloat((floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx))<<(floatBitsToUint(uintBitsToFloat(uvec4(0x00000002u,0x00000002u,0x00000002u,0x00000002u)))&uvec4(31u)));r0.z=nativeValue5.z;
vec4 nativeValue6=uintBitsToFloat((floatBitsToUint((r0).zzzz))+(floatBitsToUint((r0).yyyy)));r0.y=nativeValue6.y;
vec4 nativeValue7=sourceLoad_t0(floatBitsToUint((r0).yyyy)).xyzw;r1.xyzw=nativeValue7.xyzw;
vec4 nativeValue8=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000001u,0x00000002u,0x00000003u)))));r0.yzw=nativeValue8.yzw;
vec4 nativeValue9=sourceLoad_t0(floatBitsToUint((r0).yyyy)).xyzw;r2.xyzw=nativeValue9.xyzw;
vec4 nativeValue10=sourceLoad_t0(floatBitsToUint((r0).zzzz)).xyzw;r3.xyzw=nativeValue10.xyzw;
vec4 nativeValue11=sourceLoad_t0(floatBitsToUint((r0).wwww)).zwxy;r4.xyzw=nativeValue11.xyzw;
vec4 nativeValue12=sourceSat((r2).wwww);r0.y=nativeValue12.y;
vec4 nativeValue13=fma((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0xc1129b80u,0xc28c2e60u,0xc4849d04u)),uintBitsToFloat(uvec4(0x00000000u,0x414c10c0u,0x432c96c0u,0x453b7bf0u)));r5.xyzw=nativeValue13.xyzw;
vec4 nativeValue14=fma((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0xc06aca00u,0xc30f7600u,0xc5310628u)),uintBitsToFloat(uvec4(0x3f800000u,0x3ee2c1f4u,0x4224d1b0u,0x445f6b28u)));r6.xyzw=nativeValue14.xyzw;
vec4 nativeValue15=fma((r0).yyyy,uintBitsToFloat(uvec4(0xc1816c4fu,0xc1ec3829u,0xc28d781fu,0x00000000u)),uintBitsToFloat(uvec4(0x41822d77u,0x41ecad60u,0x428d781fu,0x00000000u)));r7.xyz=nativeValue15.xyz;
vec4 nativeValue16=((r0).yyyy)*((r0).yyyy);r0.z=nativeValue16.z;
vec4 nativeValue17=fma((r5).xyzw,(r0).zzzz,(r6).xyzw);r5.xyzw=nativeValue17.xyzw;
vec4 nativeValue18=uintBitsToFloat(uvec4(greaterThanEqual((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3f400000u,0x3f5e38ebu,0x3f71c715u))))*0xffffffffu);r6.xyzw=nativeValue18.xyzw;
vec4 nativeValue19=uintBitsToFloat((floatBitsToUint((r6).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r6.xyzw=nativeValue19.xyzw;
vec4 nativeValue20=uintBitsToFloat(uvec4(greaterThanEqual((r0).yyyy,uintBitsToFloat(uvec4(0x3f7ccccdu,0x3f7f49f1u,0x3f7fa4f8u,0x3f800000u))))*0xffffffffu);r8.xyzw=nativeValue20.xyzw;
vec4 nativeValue21=uintBitsToFloat((floatBitsToUint((r8).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r9.xyzw=nativeValue21.xyzw;
vec4 nativeValue22=((r6).yzwy)+((r6).xyzx);r6.xyz=nativeValue22.xyz;
vec4 nativeValue23=((r6).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r6.xyz=nativeValue23.xyz;
vec4 nativeValue24=((r6).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r6.xyz=nativeValue24.xyz;
vec4 nativeValue25=fract((r6).xyzx);r6.xyz=nativeValue25.xyz;
vec4 nativeValue26=((r5).xyzx)*((r6).xyzx);r5.xyz=nativeValue26.xyz;
vec4 nativeValue27=((r9).yzwy)+((r9).xyzx);r6.xyz=nativeValue27.xyz;
vec4 nativeValue28=((r6).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r6.xyz=nativeValue28.xyz;
vec4 nativeValue29=((r6).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r6.xyz=nativeValue29.xyz;
vec4 nativeValue30=fract((r6).xyzx);r6.xyz=nativeValue30.xyz;
vec4 nativeValue31=((r7).xyzx)*((r6).xyzx);r6.xyz=nativeValue31.xyz;
vec4 nativeValue32=uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u));r0.w=nativeValue32.w;
vec4 nativeValue33=((r5).xyxx)*((r0).wwww);r5.xy=nativeValue33.xy;
vec4 nativeValue34=((r6).xyxx)+((r6).xyxx);r6.xy=nativeValue34.xy;
vec4 nativeValue35=((r5).yyyy)+((r5).xxxx);r5.x=nativeValue35.x;
vec4 nativeValue36=fma((r0).wwww,(r5).zzzz,(r5).xxxx);r0.w=nativeValue36.w;
vec4 nativeValue37=fma((r5).wwww,(r6).wwww,(r0).wwww);r0.w=nativeValue37.w;
vec4 nativeValue38=((r6).yyyy)+((r6).xxxx);r5.x=nativeValue38.x;
vec4 nativeValue39=fma((r6).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r5).xxxx);r5.x=nativeValue39.x;
vec4 nativeValue40=sourceSat(mix((r0).wwww,(r5).xxxx,notEqual(floatBitsToUint((r8).xxxx),uvec4(0u))));r5.y=nativeValue40.y;
vec4 nativeValue41=sourceSat((r4).zzxw);r6.xzw=nativeValue41.xzw;
vec4 nativeValue42=sourceSat((r1).wwww);r0.w=nativeValue42.w;
vec4 nativeValue43=fma((r0).wwww,uintBitsToFloat(uvec4(0x3eb21640u,0x4086bca1u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0xc00e25bbu,0x00000000u,0x00000000u)));r7.xy=nativeValue43.xy;
vec4 nativeValue44=uintBitsToFloat(uvec4(greaterThanEqual((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x3f133333u,0x3f43d70au,0x3f800000u))))*0xffffffffu);r8.xyzw=nativeValue44.xyzw;
vec4 nativeValue45=uintBitsToFloat((floatBitsToUint((r8).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r8.xyzw=nativeValue45.xyzw;
vec4 nativeValue46=((r8).yzwy)+((r8).xyzx);r8.xyz=nativeValue46.xyz;
vec4 nativeValue47=((r8).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r8.xyz=nativeValue47.xyz;
vec4 nativeValue48=((r8).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r8.xyz=nativeValue48.xyz;
vec4 nativeValue49=fract((r8).xyzx);r8.xyz=nativeValue49.xyz;
vec4 nativeValue50=((r7).xyxx)*((r8).xyxx);r7.xy=nativeValue50.xy;
vec4 nativeValue51=((r7).xyxx)*(uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x00000000u,0x00000000u)));r7.xy=nativeValue51.xy;
vec4 nativeValue52=((r7).yyyy)+((r7).xxxx);r7.x=nativeValue52.x;
vec4 nativeValue53=fma((r8).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r7).xxxx);r7.x=nativeValue53.x;
vec4 nativeValue54=sourceSat(fma((r8).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r7).xxxx));r7.x=nativeValue54.x;
vec4 nativeValue55=fma((r7).xxxx,uintBitsToFloat(uvec4(0x3f000000u,0x3f4ccccdu,0x3f4ccccdu,0x00000000u)),uintBitsToFloat(uvec4(0x3f000000u,0x3e4ccccdu,0x3e4ccccdu,0x00000000u)));r7.xyz=nativeValue55.xyz;
vec4 nativeValue56=((r6).xxxx)*(uintBitsToFloat(uvec4(0x3e800000u,0x00000000u,0x00000000u,0x00000000u)));r8.xy=nativeValue56.xy;
vec4 nativeValue57=fma((r6).xxxx,uintBitsToFloat(uvec4(0x40031598u,0x3e83482cu,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0x3f3e5beau,0x00000000u,0x00000000u)));r9.xy=nativeValue57.xy;
vec4 nativeValue58=uintBitsToFloat(uvec4(greaterThanEqual((r6).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x3ed47ae1u,0x3f800000u,0x00000000u))))*0xffffffffu);r10.xyz=nativeValue58.xyz;
vec4 nativeValue59=uintBitsToFloat((floatBitsToUint((r10).xyxz))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x3f800000u)))));r10.xyw=nativeValue59.xyw;
vec4 nativeValue60=((r10).ywwy)+((r10).xywx);r10.xyz=nativeValue60.xyz;
vec4 nativeValue61=((r10).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r10.xyz=nativeValue61.xyz;
vec4 nativeValue62=((r10).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r10.xyz=nativeValue62.xyz;
vec4 nativeValue63=fract((r10).xyzx);r10.xyz=nativeValue63.xyz;
vec4 nativeValue64=((r9).xyxx)*((r10).xyxx);r9.xy=nativeValue64.xy;
vec4 nativeValue65=((r9).xyxx)*(uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x00000000u,0x00000000u)));r9.xy=nativeValue65.xy;
vec4 nativeValue66=((r9).yyyy)+((r9).xxxx);r7.w=nativeValue66.w;
vec4 nativeValue67=fma((r10).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r7).wwww);r7.w=nativeValue67.w;
vec4 nativeValue68=fma((r10).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r7).wwww);r7.w=nativeValue68.w;
vec4 nativeValue69=sourceMin((r7).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r7.w=nativeValue69.w;
vec4 nativeValue70=fma((r7).wwww,uintBitsToFloat(uvec4(0x3f000000u,0xbf800000u,0xbf800000u,0x00000000u)),uintBitsToFloat(uvec4(0x3f000000u,0x40000000u,0x40000000u,0x00000000u)));r9.xyz=nativeValue70.xyz;
vec4 nativeValue71=((r7).xyzx)*((r9).xyzx);r7.xyz=nativeValue71.xyz;
vec4 nativeValue72=fma((r0).wwww,uintBitsToFloat(uvec4(0x3f12c5f4u,0x4093c3c2u,0xbf870870u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0xbfc22081u,0x3fc997ccu,0x00000000u)));r9.xyz=nativeValue72.xyz;
vec4 nativeValue73=uintBitsToFloat(uvec4(greaterThanEqual((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x3ec00000u,0x3f0b851fu,0x3f800000u))))*0xffffffffu);r10.xyzw=nativeValue73.xyzw;
vec4 nativeValue74=uintBitsToFloat((floatBitsToUint((r10).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r10.xyzw=nativeValue74.xyzw;
vec4 nativeValue75=((r10).yzwy)+((r10).xyzx);r10.xyz=nativeValue75.xyz;
vec4 nativeValue76=((r10).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r10.xyz=nativeValue76.xyz;
vec4 nativeValue77=((r10).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r10.xyz=nativeValue77.xyz;
vec4 nativeValue78=fract((r10).xyzx);r10.xyz=nativeValue78.xyz;
vec4 nativeValue79=((r9).xyzx)*((r10).xyzx);r9.xyz=nativeValue79.xyz;
vec4 nativeValue80=((r9).xyxx)*(uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x00000000u,0x00000000u)));r9.xy=nativeValue80.xy;
vec4 nativeValue81=((r9).yyyy)+((r9).xxxx);r0.w=nativeValue81.w;
vec4 nativeValue82=fma((r9).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r0).wwww);r0.w=nativeValue82.w;
vec4 nativeValue83=sourceSat(fma((r10).wwww,uintBitsToFloat(uvec4(0x3f051eb8u,0x3f051eb8u,0x3f051eb8u,0x3f051eb8u)),(r0).wwww));r0.w=nativeValue83.w;
vec4 nativeValue84=fma((r0).wwww,uintBitsToFloat(uvec4(0x3fc00000u,0x3fc00000u,0x3fc00000u,0x3fc00000u)),uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r0.w=nativeValue84.w;
vec4 nativeValue85=fma((r0).yyyy,uintBitsToFloat(uvec4(0x3ed20d13u,0x40a55556u,0x3c97b528u,0x3fe4d938u)),uintBitsToFloat(uvec4(0x00000000u,0xbf6d70a4u,0x3f31b4eeu,0xbeae8ba0u)));r9.xyzw=nativeValue85.xyzw;
vec4 nativeValue86=uintBitsToFloat(uvec4(greaterThanEqual((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3e47ae14u,0x3ea147aeu,0x3f15c28fu))))*0xffffffffu);r10.xyzw=nativeValue86.xyzw;
vec4 nativeValue87=uintBitsToFloat((floatBitsToUint((r10).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r10.xyzw=nativeValue87.xyzw;
vec4 nativeValue88=uintBitsToFloat(uvec4(greaterThanEqual((r0).yyyy,uintBitsToFloat(uvec4(0x3f400000u,0x3f800000u,0x00000000u,0x00000000u))))*0xffffffffu);r11.xy=nativeValue88.xy;
vec4 nativeValue89=uintBitsToFloat((floatBitsToUint((r11).xxyx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x3f800000u,0x3f800000u,0x00000000u)))));r11.yz=nativeValue89.yz;
vec4 nativeValue90=((r10).yzwy)+((r10).xyzx);r10.xyz=nativeValue90.xyz;
vec4 nativeValue91=((r10).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r10.xyz=nativeValue91.xyz;
vec4 nativeValue92=((r10).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r10.xyz=nativeValue92.xyz;
vec4 nativeValue93=fract((r10).xyzx);r10.xyz=nativeValue93.xyz;
vec4 nativeValue94=((r9).xyzx)*((r10).xyzx);r9.xyz=nativeValue94.xyz;
vec4 nativeValue95=((r11).zzzz)+((r11).yzyy);r10.xy=nativeValue95.xy;
vec4 nativeValue96=((r10).xyxx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x00000000u,0x00000000u)));r10.xy=nativeValue96.xy;
vec4 nativeValue97=((r10).xyxx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x00000000u,0x00000000u)));r10.xy=nativeValue97.xy;
vec4 nativeValue98=fract((r10).xyxx);r10.xy=nativeValue98.xy;
vec4 nativeValue99=((r10).xxxx)+((r10).xxxx);r8.z=nativeValue99.z;
vec4 nativeValue100=uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u));r10.x=nativeValue100.x;
vec4 nativeValue101=((r9).xyxx)*((r10).xxxx);r9.xy=nativeValue101.xy;
vec4 nativeValue102=((r9).yyyy)+((r9).xxxx);r9.x=nativeValue102.x;
vec4 nativeValue103=fma((r10).xxxx,(r9).zzzz,(r9).xxxx);r9.x=nativeValue103.x;
vec4 nativeValue104=fma((r9).wwww,(r10).wwww,(r9).xxxx);r9.x=nativeValue104.x;
vec4 nativeValue105=fma((r10).yyyy,uintBitsToFloat(uvec4(0x40800000u,0x40800000u,0x40800000u,0x40800000u)),(r8).zzzz);r8.z=nativeValue105.z;
vec4 nativeValue106=((r11).zzzz)+((r8).zzzz);r8.z=nativeValue106.z;
vec4 nativeValue107=sourceSat(mix((r9).xxxx,(r8).zzzz,notEqual(floatBitsToUint((r11).xxxx),uvec4(0u))));r8.z=nativeValue107.z;
vec4 nativeValue108=fma((r8).zzzz,uintBitsToFloat(uvec4(0x3f4ccccdu,0x3f4ccccdu,0x3f4ccccdu,0x3f4ccccdu)),uintBitsToFloat(uvec4(0x3e4ccccdu,0x3e4ccccdu,0x3e4ccccdu,0x3e4ccccdu)));r8.z=nativeValue108.z;
vec4 nativeValue109=((r0).wwww)*((r8).zzzz);r5.z=nativeValue109.z;
vec4 nativeValue110=fma((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3eb0f755u,0x42669b5fu,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0xbf24fb87u,0xc3105203u,0x00000000u)));r9.xyz=nativeValue110.xyz;
vec4 nativeValue111=fma((r0).yyyy,uintBitsToFloat(uvec4(0x422b6db7u,0x3e92c42fu,0x42e7a70cu,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0x3f7e605fu,0xc1e942d6u,0x00000000u)));r10.xyz=nativeValue111.xyz;
vec4 nativeValue112=fma((r9).xyzx,(r0).zzzz,(r10).xyzx);r9.xyz=nativeValue112.xyz;
vec4 nativeValue113=uintBitsToFloat(uvec4(greaterThanEqual((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3cbf24d9u,0x3f2c5f8du,0x3f800000u))))*0xffffffffu);r10.xyzw=nativeValue113.xyzw;
vec4 nativeValue114=uintBitsToFloat((floatBitsToUint((r10).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r10.xyzw=nativeValue114.xyzw;
vec4 nativeValue115=((r10).yyzw)+((r10).xxyz);r0.yzw=nativeValue115.yzw;
vec4 nativeValue116=((r0).yyzw)+(uintBitsToFloat(uvec4(0x00000000u,0x358637bdu,0x358637bdu,0x358637bdu)));r0.yzw=nativeValue116.yzw;
vec4 nativeValue117=((r0).yyzw)*(uintBitsToFloat(uvec4(0x00000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r0.yzw=nativeValue117.yzw;
vec4 nativeValue118=fract((r0).yyzw);r0.yzw=nativeValue118.yzw;
vec4 nativeValue119=((r9).xxyz)*((r0).yyzw);r0.yzw=nativeValue119.yzw;
vec4 nativeValue120=((r0).yyzy)+((r0).yyzy);r0.yz=nativeValue120.yz;
vec4 nativeValue121=((r0).zzzz)+((r0).yyyy);r0.y=nativeValue121.y;
vec4 nativeValue122=sourceSat(fma((r0).wwww,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r0).yyyy));r0.y=nativeValue122.y;
vec4 nativeValue123=sourceSat((C_cb0[2]).zzzz);r0.z=nativeValue123.z;
vec4 nativeValue124=fma((r0).zzzz,uintBitsToFloat(uvec4(0xc035074fu,0xc035074fu,0xc035074fu,0xc035074fu)),uintBitsToFloat(uvec4(0x4035074fu,0x4035074fu,0x4035074fu,0x4035074fu)));r0.w=nativeValue124.w;
vec4 nativeValue125=uintBitsToFloat(uvec4(greaterThanEqual((r0).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x3f257ebbu,0x3f800000u,0x00000000u))))*0xffffffffu);r9.xyz=nativeValue125.xyz;
vec4 nativeValue126=uintBitsToFloat((floatBitsToUint((r9).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r9.xyz=nativeValue126.xyz;
vec4 nativeValue127=((r9).yzyy)+((r9).xyxx);r9.xy=nativeValue127.xy;
vec4 nativeValue128=((r9).xyxx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x00000000u,0x00000000u)));r9.xy=nativeValue128.xy;
vec4 nativeValue129=((r9).xyxx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x00000000u,0x00000000u)));r9.xy=nativeValue129.xy;
vec4 nativeValue130=fract((r9).xyxx);r9.xy=nativeValue130.xy;
vec4 nativeValue131=((r0).wwww)*((r9).yyyy);r9.z=nativeValue131.z;
vec4 nativeValue132=((r9).xxxz)+((r9).xxxz);r0.zw=nativeValue132.zw;
vec4 nativeValue133=((r0).wwww)+((r0).zzzz);r0.z=nativeValue133.z;
vec4 nativeValue134=sourceMin((r0).zzzz,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.z=nativeValue134.z;
vec4 nativeValue135=((r0).zzzz)*((r0).yyyy);r5.w=nativeValue135.w;
vec4 nativeValue136=fract((C_cb13[0]).yyyy);r0.y=nativeValue136.y;
vec4 nativeValue137=fma((r6).xxxx,uintBitsToFloat(uvec4(0x3f666666u,0x3f666666u,0x3f666666u,0x3f666666u)),(r0).yyyy);r0.y=nativeValue137.y;
vec4 nativeValue138=((r0).yyyy)+(uintBitsToFloat(uvec4(0x3dcccccdu,0x3dcccccdu,0x3dcccccdu,0x3dcccccdu)));r9.x=nativeValue138.x;
vec4 nativeValue139=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x0000000bu,0x0000000bu,0x0000000bu,0x0000000bu)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).xxxx));r0.x=nativeValue139.x;
uint nativeUavAddress140=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress140<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress140]=uintBitsToFloat(uvec4(0x3e4ccccdu,0x3f19999au,0x00000000u,0x00000000u));
vec4 nativeValue141=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r10.xyzw=nativeValue141.xyzw;
uint nativeUavAddress142=(floatBitsToUint((r10).xxxx)).x;
if(nativeUavAddress142<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress142]=uintBitsToFloat(uvec4(0x3e4ccccdu,0x3f19999au,0x00000000u,0x00000000u));
vec4 nativeValue143=uintBitsToFloat(uvec4(0x3e99999au,0x3f066666u,0x00000000u,0x00000000u));r6.xy=nativeValue143.xy;
uint nativeUavAddress144=(floatBitsToUint((r10).yyyy)).x;
if(nativeUavAddress144<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress144]=(r6).xyzw;
uint nativeUavAddress145=(floatBitsToUint((r10).zzzz)).x;
if(nativeUavAddress145<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress145]=uintBitsToFloat(uvec4(0x3e4ccccdu,0x3f19999au,0x00000000u,0x00000000u));
uint nativeUavAddress146=(floatBitsToUint((r10).wwww)).x;
if(nativeUavAddress146<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress146]=(r1).xyzw;
vec4 nativeValue147=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000005u,0x00000006u,0x00000007u,0x00000008u)))));r1.xyzw=nativeValue147.xyzw;
uint nativeUavAddress148=(floatBitsToUint((r1).xxxx)).x;
if(nativeUavAddress148<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress148]=(r2).xyzw;
vec4 nativeValue149=(r3).xxxx;r8.w=nativeValue149.w;
uint nativeUavAddress150=(floatBitsToUint((r1).yyyy)).x;
if(nativeUavAddress150<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress150]=(r8).xyyw;
vec4 nativeValue151=(r3).yyyy;r7.w=nativeValue151.w;
uint nativeUavAddress152=(floatBitsToUint((r1).zzzz)).x;
if(nativeUavAddress152<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress152]=(r7).xyzw;
vec4 nativeValue153=(r3).zzzz;r5.x=nativeValue153.x;
uint nativeUavAddress154=(floatBitsToUint((r1).wwww)).x;
if(nativeUavAddress154<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress154]=(r5).xyzw;
vec4 nativeValue155=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000009u,0x0000000au,0x00000000u)))));r0.yz=nativeValue155.yz;
vec4 nativeValue156=(r3).wwww;r9.y=nativeValue156.y;
vec4 nativeValue157=(r4).zzzw;r9.zw=nativeValue157.zw;
uint nativeUavAddress158=(floatBitsToUint((r0).yyyy)).x;
if(nativeUavAddress158<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress158]=(r9).xyzw;
vec4 nativeValue159=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r4.zw=nativeValue159.zw;
uint nativeUavAddress160=(floatBitsToUint((r0).zzzz)).x;
if(nativeUavAddress160<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress160]=(r4).xyzw;
}
return;
}

void main(){d2SourceCompute();}
