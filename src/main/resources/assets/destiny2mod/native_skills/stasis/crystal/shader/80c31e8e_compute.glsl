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
vec4 r0,r1,r2,r3,r4,r5,r6,r7,r8,r9,r10,r11,r12;
vec4 nativeValue0=(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)))+((C_cb0[88]).xxxx);r0.x=nativeValue0.x;
vec4 nativeValue1=uintBitsToFloat(sourceFtou((r0).xxxx));r0.x=nativeValue1.x;
vec4 nativeValue2=uintBitsToFloat(uvec4(lessThan(floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx),floatBitsToUint((r0).xxxx)))*0xffffffffu);r0.x=nativeValue2.x;
if(floatBitsToUint((r0).xxxx).x!=0u){
vec4 nativeValue3=uintBitsToFloat(sourceFtou((C_cb0[90]).xxxx));r0.x=nativeValue3.x;
vec4 nativeValue4=uintBitsToFloat(sourceFtou((C_cb0[89]).xxxx));r0.y=nativeValue4.y;
vec4 nativeValue5=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000006u,0x00000006u,0x00000006u,0x00000006u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).yyyy));r0.y=nativeValue5.y;
vec4 nativeValue6=sourceLoad_t0(floatBitsToUint((r0).yyyy)).xyzw;r1.xyzw=nativeValue6.xyzw;
vec4 nativeValue7=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r2.xyzw=nativeValue7.xyzw;
vec4 nativeValue8=sourceLoad_t0(floatBitsToUint((r2).xxxx)).xyzw;r3.xyzw=nativeValue8.xyzw;
vec4 nativeValue9=sourceLoad_t0(floatBitsToUint((r2).yyyy)).wxyz;r4.xyzw=nativeValue9.xyzw;
vec4 nativeValue10=sourceLoad_t0(floatBitsToUint((r2).zzzz)).wxyz;r5.xyzw=nativeValue10.xyzw;
vec4 nativeValue11=sourceLoad_t0(floatBitsToUint((r2).wwww)).xyzw;r2.xyzw=nativeValue11.xyzw;
vec4 nativeValue12=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000005u,0x00000005u,0x00000005u,0x00000005u)))));r0.y=nativeValue12.y;
vec4 nativeValue13=sourceLoad_t0(floatBitsToUint((r0).yyyy)).zxyw;r6.yz=nativeValue13.yz;
vec4 nativeValue14=fma((r5).wxww,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0x00000000u,0x00000000u)));r7.xy=nativeValue14.xy;
vec4 nativeValue15=fma((r2).xxxx,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r7.z=nativeValue15.z;
vec4 nativeValue16=sourceSat((r3).wwww);r0.y=nativeValue16.y;
vec4 nativeValue17=fma((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0xc1129b80u,0xc28c2e60u,0xc4849d04u)),uintBitsToFloat(uvec4(0x00000000u,0x414c10c0u,0x432c96c0u,0x453b7bf0u)));r8.xyzw=nativeValue17.xyzw;
vec4 nativeValue18=fma((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0xc06aca00u,0xc30f7600u,0xc5310628u)),uintBitsToFloat(uvec4(0x3f800000u,0x3ee2c1f4u,0x4224d1b0u,0x445f6b28u)));r9.xyzw=nativeValue18.xyzw;
vec4 nativeValue19=fma((r0).yyyy,uintBitsToFloat(uvec4(0xc1816c4fu,0xc1ec3829u,0xc28d781fu,0x00000000u)),uintBitsToFloat(uvec4(0x41822d77u,0x41ecad60u,0x428d781fu,0x00000000u)));r10.xyz=nativeValue19.xyz;
vec4 nativeValue20=((r0).yyyy)*((r0).yyyy);r0.z=nativeValue20.z;
vec4 nativeValue21=fma((r8).xyzw,(r0).zzzz,(r9).xyzw);r8.xyzw=nativeValue21.xyzw;
vec4 nativeValue22=uintBitsToFloat(uvec4(greaterThanEqual((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3f400000u,0x3f5e38ebu,0x3f71c715u))))*0xffffffffu);r9.xyzw=nativeValue22.xyzw;
vec4 nativeValue23=uintBitsToFloat((floatBitsToUint((r9).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r9.xyzw=nativeValue23.xyzw;
vec4 nativeValue24=uintBitsToFloat(uvec4(greaterThanEqual((r0).yyyy,uintBitsToFloat(uvec4(0x3f7ccccdu,0x3f7f49f1u,0x3f7fa4f8u,0x3f800000u))))*0xffffffffu);r11.xyzw=nativeValue24.xyzw;
vec4 nativeValue25=uintBitsToFloat((floatBitsToUint((r11).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r12.xyzw=nativeValue25.xyzw;
vec4 nativeValue26=((r9).yzwy)+((r9).xyzx);r9.xyz=nativeValue26.xyz;
vec4 nativeValue27=((r9).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r9.xyz=nativeValue27.xyz;
vec4 nativeValue28=((r9).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r9.xyz=nativeValue28.xyz;
vec4 nativeValue29=fract((r9).xyzx);r9.xyz=nativeValue29.xyz;
vec4 nativeValue30=((r8).xyzx)*((r9).xyzx);r8.xyz=nativeValue30.xyz;
vec4 nativeValue31=((r12).yzwy)+((r12).xyzx);r9.xyz=nativeValue31.xyz;
vec4 nativeValue32=((r9).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r9.xyz=nativeValue32.xyz;
vec4 nativeValue33=((r9).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r9.xyz=nativeValue33.xyz;
vec4 nativeValue34=fract((r9).xyzx);r9.xyz=nativeValue34.xyz;
vec4 nativeValue35=((r10).xyzx)*((r9).xyzx);r9.xyz=nativeValue35.xyz;
vec4 nativeValue36=uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u));r0.w=nativeValue36.w;
vec4 nativeValue37=((r8).xyxx)*((r0).wwww);r8.xy=nativeValue37.xy;
vec4 nativeValue38=((r9).xyxx)+((r9).xyxx);r9.xy=nativeValue38.xy;
vec4 nativeValue39=((r8).yyyy)+((r8).xxxx);r8.x=nativeValue39.x;
vec4 nativeValue40=fma((r0).wwww,(r8).zzzz,(r8).xxxx);r0.w=nativeValue40.w;
vec4 nativeValue41=fma((r8).wwww,(r9).wwww,(r0).wwww);r0.w=nativeValue41.w;
vec4 nativeValue42=((r9).yyyy)+((r9).xxxx);r8.x=nativeValue42.x;
vec4 nativeValue43=fma((r9).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r8).xxxx);r8.x=nativeValue43.x;
vec4 nativeValue44=sourceSat(mix((r0).wwww,(r8).xxxx,notEqual(floatBitsToUint((r11).xxxx),uvec4(0u))));r8.y=nativeValue44.y;
vec4 nativeValue45=sourceSat((r5).zzzz);r0.w=nativeValue45.w;
vec4 nativeValue46=fma((r0).wwww,uintBitsToFloat(uvec4(0x3fd02d06u,0x3d95daadu,0x3fd4d656u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0x3ef13900u,0xbf29acacu,0x00000000u)));r9.xyz=nativeValue46.xyz;
vec4 nativeValue47=uintBitsToFloat(uvec4(greaterThanEqual((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x3e9b4e77u,0x3f369cfeu,0x3f800000u))))*0xffffffffu);r10.xyzw=nativeValue47.xyzw;
vec4 nativeValue48=uintBitsToFloat((floatBitsToUint((r10).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r10.xyzw=nativeValue48.xyzw;
vec4 nativeValue49=((r10).yzwy)+((r10).xyzx);r10.xyz=nativeValue49.xyz;
vec4 nativeValue50=((r10).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r10.xyz=nativeValue50.xyz;
vec4 nativeValue51=((r10).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r10.xyz=nativeValue51.xyz;
vec4 nativeValue52=fract((r10).xyzx);r10.xyz=nativeValue52.xyz;
vec4 nativeValue53=((r9).xyzx)*((r10).xyzx);r9.xyz=nativeValue53.xyz;
vec4 nativeValue54=((r9).xyxx)*(uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x00000000u,0x00000000u)));r9.xy=nativeValue54.xy;
vec4 nativeValue55=((r9).yyyy)+((r9).xxxx);r0.w=nativeValue55.w;
vec4 nativeValue56=fma((r9).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r0).wwww);r0.w=nativeValue56.w;
vec4 nativeValue57=sourceSat(fma((r10).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r0).wwww));r0.w=nativeValue57.w;
vec4 nativeValue58=fma((r0).wwww,uintBitsToFloat(uvec4(0xbf666666u,0x3f666666u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x3f800000u,0x3dcccccdu,0x3f800000u,0x00000000u)));r9.xyz=nativeValue58.xyz;
vec4 nativeValue59=sourceSat((r2).wwzy);r10.xzw=nativeValue59.xzw;
vec4 nativeValue60=fma((r10).xxxx,uintBitsToFloat(uvec4(0x3e575d57u,0x40a4aaaau,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0xc084aaaau,0x00000000u,0x00000000u)));r11.xy=nativeValue60.xy;
vec4 nativeValue61=uintBitsToFloat(uvec4(greaterThanEqual((r10).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x3f570a3du,0x3f800000u,0x00000000u))))*0xffffffffu);r12.xyz=nativeValue61.xyz;
vec4 nativeValue62=uintBitsToFloat((floatBitsToUint((r12).xyxz))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x3f800000u)))));r12.xyw=nativeValue62.xyw;
vec4 nativeValue63=((r12).ywwy)+((r12).xywx);r12.xyz=nativeValue63.xyz;
vec4 nativeValue64=((r12).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r12.xyz=nativeValue64.xyz;
vec4 nativeValue65=((r12).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r12.xyz=nativeValue65.xyz;
vec4 nativeValue66=fract((r12).xyzx);r12.xyz=nativeValue66.xyz;
vec4 nativeValue67=((r11).xyxx)*((r12).xyxx);r11.xy=nativeValue67.xy;
vec4 nativeValue68=((r11).xyxx)*(uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x00000000u,0x00000000u)));r11.xy=nativeValue68.xy;
vec4 nativeValue69=((r11).yyyy)+((r11).xxxx);r0.w=nativeValue69.w;
vec4 nativeValue70=fma((r12).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r0).wwww);r0.w=nativeValue70.w;
vec4 nativeValue71=sourceSat(fma((r12).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r0).wwww));r0.w=nativeValue71.w;
vec4 nativeValue72=fma((r0).wwww,uintBitsToFloat(uvec4(0x3e19999au,0x3e19999au,0x3e19999au,0x3e19999au)),uintBitsToFloat(uvec4(0x3dcccccdu,0x3dcccccdu,0x3dcccccdu,0x3dcccccdu)));r0.w=nativeValue72.w;
vec4 nativeValue73=fma((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x40a1b22bu,0x4076c459u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0xc02e6bb1u,0xc0d7dc6au,0x00000000u)));r11.xyz=nativeValue73.xyz;
vec4 nativeValue74=fma((r0).yyyy,uintBitsToFloat(uvec4(0x422b6db7u,0x3ec08c61u,0x4004268du,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0x3f7e1dfcu,0x3f5337cau,0x00000000u)));r12.xyz=nativeValue74.xyz;
vec4 nativeValue75=fma((r11).xyzx,(r0).zzzz,(r12).xyzx);r11.xyz=nativeValue75.xyz;
vec4 nativeValue76=uintBitsToFloat(uvec4(greaterThanEqual((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3cbf24d9u,0x3e45f916u,0x3f800000u))))*0xffffffffu);r12.xyzw=nativeValue76.xyzw;
vec4 nativeValue77=uintBitsToFloat((floatBitsToUint((r12).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r12.xyzw=nativeValue77.xyzw;
vec4 nativeValue78=((r12).yzwy)+((r12).xyzx);r12.xyz=nativeValue78.xyz;
vec4 nativeValue79=((r12).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r12.xyz=nativeValue79.xyz;
vec4 nativeValue80=((r12).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r12.xyz=nativeValue80.xyz;
vec4 nativeValue81=fract((r12).xyzx);r12.xyz=nativeValue81.xyz;
vec4 nativeValue82=((r11).xyzx)*((r12).xyzx);r11.xyz=nativeValue82.xyz;
vec4 nativeValue83=((r11).xyxx)+((r11).xyxx);r11.xy=nativeValue83.xy;
vec4 nativeValue84=((r11).yyyy)+((r11).xxxx);r11.x=nativeValue84.x;
vec4 nativeValue85=sourceSat(fma((r11).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r11).xxxx));r11.x=nativeValue85.x;
vec4 nativeValue86=fma((r11).xxxx,uintBitsToFloat(uvec4(0x3f666666u,0x3f666666u,0x3f666666u,0x3f666666u)),uintBitsToFloat(uvec4(0x3dcccccdu,0x3dcccccdu,0x3dcccccdu,0x3dcccccdu)));r11.x=nativeValue86.x;
vec4 nativeValue87=((r0).wwww)*((r11).xxxx);r8.z=nativeValue87.z;
vec4 nativeValue88=fma((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3eb0f755u,0x42669b5fu,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0xbf24fb87u,0xc3105203u,0x00000000u)));r11.xyz=nativeValue88.xyz;
vec4 nativeValue89=fma((r0).yyyy,uintBitsToFloat(uvec4(0x422b6db7u,0x3e92c42fu,0x42e7a70cu,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0x3f7e605fu,0xc1e942d6u,0x00000000u)));r12.xyz=nativeValue89.xyz;
vec4 nativeValue90=fma((r11).xyzx,(r0).zzzz,(r12).xyzx);r11.xyz=nativeValue90.xyz;
vec4 nativeValue91=uintBitsToFloat(uvec4(greaterThanEqual((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3cbf24d9u,0x3f2c5f8du,0x3f800000u))))*0xffffffffu);r12.xyzw=nativeValue91.xyzw;
vec4 nativeValue92=uintBitsToFloat((floatBitsToUint((r12).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r12.xyzw=nativeValue92.xyzw;
vec4 nativeValue93=((r12).yyzw)+((r12).xxyz);r0.yzw=nativeValue93.yzw;
vec4 nativeValue94=((r0).yyzw)+(uintBitsToFloat(uvec4(0x00000000u,0x358637bdu,0x358637bdu,0x358637bdu)));r0.yzw=nativeValue94.yzw;
vec4 nativeValue95=((r0).yyzw)*(uintBitsToFloat(uvec4(0x00000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r0.yzw=nativeValue95.yzw;
vec4 nativeValue96=fract((r0).yyzw);r0.yzw=nativeValue96.yzw;
vec4 nativeValue97=((r11).xxyz)*((r0).yyzw);r0.yzw=nativeValue97.yzw;
vec4 nativeValue98=((r0).yyzy)+((r0).yyzy);r0.yz=nativeValue98.yz;
vec4 nativeValue99=((r0).zzzz)+((r0).yyyy);r0.y=nativeValue99.y;
vec4 nativeValue100=sourceSat(fma((r0).wwww,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r0).yyyy));r8.w=nativeValue100.w;
vec4 nativeValue101=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x0000000bu,0x0000000bu,0x0000000bu,0x0000000bu)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).xxxx));r0.x=nativeValue101.x;
uint nativeUavAddress102=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress102<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress102]=uintBitsToFloat(uvec4(0x3e4ccccdu,0x3f19999au,0x00000000u,0x00000000u));
vec4 nativeValue103=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r11.xyzw=nativeValue103.xyzw;
vec4 nativeValue104=uintBitsToFloat(uvec4(0x3e99999au,0x3f066666u,0x00000000u,0x00000000u));r10.xy=nativeValue104.xy;
uint nativeUavAddress105=(floatBitsToUint((r11).xxxx)).x;
if(nativeUavAddress105<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress105]=(r10).xyzw;
uint nativeUavAddress106=(floatBitsToUint((r11).yyyy)).x;
if(nativeUavAddress106<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress106]=uintBitsToFloat(uvec4(0x3e4ccccdu,0x3f19999au,0x00000000u,0x00000000u));
uint nativeUavAddress107=(floatBitsToUint((r11).zzzz)).x;
if(nativeUavAddress107<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress107]=(r1).xyzw;
uint nativeUavAddress108=(floatBitsToUint((r11).wwww)).x;
if(nativeUavAddress108<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress108]=(r3).xyzw;
vec4 nativeValue109=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000005u,0x00000006u,0x00000007u,0x00000008u)))));r1.xyzw=nativeValue109.xyzw;
vec4 nativeValue110=(r4).yyyy;r7.w=nativeValue110.w;
uint nativeUavAddress111=(floatBitsToUint((r1).xxxx)).x;
if(nativeUavAddress111<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress111]=(r7).xyzw;
vec4 nativeValue112=(r4).zzzz;r9.w=nativeValue112.w;
uint nativeUavAddress113=(floatBitsToUint((r1).yyyy)).x;
if(nativeUavAddress113<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress113]=(r9).xyzw;
vec4 nativeValue114=(r4).wwww;r8.x=nativeValue114.x;
uint nativeUavAddress115=(floatBitsToUint((r1).zzzz)).x;
if(nativeUavAddress115<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress115]=(r8).xyzw;
vec4 nativeValue116=(r5).yyzw;r4.yzw=nativeValue116.yzw;
uint nativeUavAddress117=(floatBitsToUint((r1).wwww)).x;
if(nativeUavAddress117<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress117]=(r4).xyzw;
vec4 nativeValue118=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000009u,0x0000000au,0x00000000u)))));r0.yz=nativeValue118.yz;
vec4 nativeValue119=(r2).xxyz;r5.yzw=nativeValue119.yzw;
uint nativeUavAddress120=(floatBitsToUint((r0).yyyy)).x;
if(nativeUavAddress120<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress120]=(r5).xyzw;
vec4 nativeValue121=(r2).wwww;r6.x=nativeValue121.x;
vec4 nativeValue122=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r6.w=nativeValue122.w;
uint nativeUavAddress123=(floatBitsToUint((r0).zzzz)).x;
if(nativeUavAddress123<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress123]=(r6).xyzw;
}
return;
}

void main(){d2SourceCompute();}
