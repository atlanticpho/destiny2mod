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
vec4 nativeValue5=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000006u,0x00000006u,0x00000006u,0x00000006u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).yyyy));r0.y=nativeValue5.y;
vec4 nativeValue6=sourceLoad_t0(floatBitsToUint((r0).yyyy)).xyzw;r1.xyzw=nativeValue6.xyzw;
vec4 nativeValue7=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r2.xyzw=nativeValue7.xyzw;
vec4 nativeValue8=sourceLoad_t0(floatBitsToUint((r2).xxxx)).xyzw;r3.xyzw=nativeValue8.xyzw;
vec4 nativeValue9=sourceLoad_t0(floatBitsToUint((r2).yyyy)).xyzw;r4.xyzw=nativeValue9.xyzw;
vec4 nativeValue10=sourceLoad_t0(floatBitsToUint((r2).zzzz)).xyzw;r5.xyzw=nativeValue10.xyzw;
vec4 nativeValue11=sourceLoad_t0(floatBitsToUint((r2).wwww)).xyzw;r2.xyzw=nativeValue11.xyzw;
vec4 nativeValue12=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000005u,0x00000005u,0x00000005u,0x00000005u)))));r0.y=nativeValue12.y;
vec4 nativeValue13=sourceLoad_t0(floatBitsToUint((r0).yyyy)).xyzw;r6.xyzw=nativeValue13.xyzw;
vec4 nativeValue14=fma((r5).wwww,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r7.x=nativeValue14.x;
vec4 nativeValue15=fma((r2).xxyx,uintBitsToFloat(uvec4(0x00000000u,0x40000000u,0x40000000u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0xbf800000u,0xbf800000u,0x00000000u)));r7.yz=nativeValue15.yz;
vec4 nativeValue16=sourceSat((r4).xxxx);r0.y=nativeValue16.y;
vec4 nativeValue17=fma((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0xc1129b80u,0xc28c2e60u,0xc4849d04u)),uintBitsToFloat(uvec4(0x00000000u,0x414c10c0u,0x432c96c0u,0x453b7bf0u)));r8.xyzw=nativeValue17.xyzw;
vec4 nativeValue18=fma((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0xc06aca00u,0xc30f7600u,0xc5310628u)),uintBitsToFloat(uvec4(0x3f800000u,0x3ee2c1f4u,0x4224d1b0u,0x445f6b28u)));r9.xyzw=nativeValue18.xyzw;
vec4 nativeValue19=fma((r0).yyyy,uintBitsToFloat(uvec4(0xc1816c4fu,0xc1ec3829u,0xc28d781fu,0x44339e83u)),uintBitsToFloat(uvec4(0x41822d77u,0x41ecad60u,0x428d781fu,0xc31ea162u)));r10.xyzw=nativeValue19.xyzw;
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
vec4 nativeValue45=sourceSat((r2).wwwz);r9.zw=nativeValue45.zw;
vec4 nativeValue46=((r0).yyyy)+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.w=nativeValue46.w;
vec4 nativeValue47=fma((r10).wwww,(r0).zzzz,(r0).wwww);r0.w=nativeValue47.w;
vec4 nativeValue48=uintBitsToFloat(uvec4(greaterThanEqual((r0).yyyy,uintBitsToFloat(uvec4(0x3e136c9cu,0x3e136c9cu,0x3e136c9cu,0x3e136c9cu))))*0xffffffffu);r10.x=nativeValue48.x;
vec4 nativeValue49=mix(uintBitsToFloat(uvec4(0x3f000008u,0x3f000008u,0x3f000008u,0x3f000008u)),uintBitsToFloat(uvec4(0x35000000u,0x35000000u,0x35000000u,0x35000000u)),notEqual(floatBitsToUint((r10).xxxx),uvec4(0u)));r10.x=nativeValue49.x;
vec4 nativeValue50=sourceSat(vec4(dot(((r10).xxxx).xy,((r0).wwww).xy)));r0.w=nativeValue50.w;
vec4 nativeValue51=fma((r0).wwww,uintBitsToFloat(uvec4(0x40800000u,0x40800000u,0x40800000u,0x00000000u)),uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)));r10.xyz=nativeValue51.xyz;
vec4 nativeValue52=sourceSat((r5).zzzz);r0.w=nativeValue52.w;
vec4 nativeValue53=fma((r0).wwww,uintBitsToFloat(uvec4(0x3fd02d06u,0x3d95daadu,0x3fd4d656u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0x3ef13900u,0xbf29acacu,0x00000000u)));r11.xyz=nativeValue53.xyz;
vec4 nativeValue54=uintBitsToFloat(uvec4(greaterThanEqual((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x3e9b4e77u,0x3f369cfeu,0x3f800000u))))*0xffffffffu);r12.xyzw=nativeValue54.xyzw;
vec4 nativeValue55=uintBitsToFloat((floatBitsToUint((r12).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r12.xyzw=nativeValue55.xyzw;
vec4 nativeValue56=((r12).yzwy)+((r12).xyzx);r12.xyz=nativeValue56.xyz;
vec4 nativeValue57=((r12).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r12.xyz=nativeValue57.xyz;
vec4 nativeValue58=((r12).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r12.xyz=nativeValue58.xyz;
vec4 nativeValue59=fract((r12).xyzx);r12.xyz=nativeValue59.xyz;
vec4 nativeValue60=((r11).xyzx)*((r12).xyzx);r11.xyz=nativeValue60.xyz;
vec4 nativeValue61=((r11).xyxx)*(uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x00000000u,0x00000000u)));r11.xy=nativeValue61.xy;
vec4 nativeValue62=((r11).yyyy)+((r11).xxxx);r0.w=nativeValue62.w;
vec4 nativeValue63=fma((r11).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r0).wwww);r0.w=nativeValue63.w;
vec4 nativeValue64=sourceSat(fma((r12).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r0).wwww));r0.w=nativeValue64.w;
vec4 nativeValue65=fma((r0).wwww,uintBitsToFloat(uvec4(0xbf666666u,0x3f666666u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x3f800000u,0x3dcccccdu,0x3f800000u,0x00000000u)));r11.xyz=nativeValue65.xyz;
vec4 nativeValue66=sourceSat((r6).xxxx);r0.w=nativeValue66.w;
vec4 nativeValue67=fma((r0).wwww,uintBitsToFloat(uvec4(0x3e575d57u,0x40a4aaaau,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0xc084aaaau,0x00000000u,0x00000000u)));r12.xy=nativeValue67.xy;
vec4 nativeValue68=uintBitsToFloat(uvec4(greaterThanEqual((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x3f570a3du,0x3f800000u,0x00000000u))))*0xffffffffu);r13.xyz=nativeValue68.xyz;
vec4 nativeValue69=uintBitsToFloat((floatBitsToUint((r13).xyxz))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x3f800000u)))));r13.xyw=nativeValue69.xyw;
vec4 nativeValue70=((r13).ywwy)+((r13).xywx);r13.xyz=nativeValue70.xyz;
vec4 nativeValue71=((r13).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r13.xyz=nativeValue71.xyz;
vec4 nativeValue72=((r13).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r13.xyz=nativeValue72.xyz;
vec4 nativeValue73=fract((r13).xyzx);r13.xyz=nativeValue73.xyz;
vec4 nativeValue74=((r12).xyxx)*((r13).xyxx);r12.xy=nativeValue74.xy;
vec4 nativeValue75=((r12).xyxx)*(uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x00000000u,0x00000000u)));r12.xy=nativeValue75.xy;
vec4 nativeValue76=((r12).yyyy)+((r12).xxxx);r0.w=nativeValue76.w;
vec4 nativeValue77=fma((r13).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r0).wwww);r0.w=nativeValue77.w;
vec4 nativeValue78=sourceSat(fma((r13).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r0).wwww));r0.w=nativeValue78.w;
vec4 nativeValue79=fma((r0).wwww,uintBitsToFloat(uvec4(0x3f6b851fu,0x3f6b851fu,0x3f6b851fu,0x3f6b851fu)),uintBitsToFloat(uvec4(0x3da3d70au,0x3da3d70au,0x3da3d70au,0x3da3d70au)));r0.w=nativeValue79.w;
vec4 nativeValue80=fma((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3e6f9a8du,0x439a2b72u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0xbf06d784u,0xc451808du,0x00000000u)));r12.xyz=nativeValue80.xyz;
vec4 nativeValue81=fma((r0).yyyy,uintBitsToFloat(uvec4(0x422b6db7u,0x3e900bedu,0x443bc8f1u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0x3f7e645eu,0xc35d7875u,0x00000000u)));r13.xyz=nativeValue81.xyz;
vec4 nativeValue82=fma((r12).xyzx,(r0).zzzz,(r13).xyzx);r12.xyz=nativeValue82.xyz;
vec4 nativeValue83=uintBitsToFloat(uvec4(greaterThanEqual((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3cbf24d9u,0x3f503697u,0x3f800000u))))*0xffffffffu);r13.xyzw=nativeValue83.xyzw;
vec4 nativeValue84=uintBitsToFloat((floatBitsToUint((r13).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r13.xyzw=nativeValue84.xyzw;
vec4 nativeValue85=((r13).yzwy)+((r13).xyzx);r13.xyz=nativeValue85.xyz;
vec4 nativeValue86=((r13).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r13.xyz=nativeValue86.xyz;
vec4 nativeValue87=((r13).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r13.xyz=nativeValue87.xyz;
vec4 nativeValue88=fract((r13).xyzx);r13.xyz=nativeValue88.xyz;
vec4 nativeValue89=((r12).xyzx)*((r13).xyzx);r12.xyz=nativeValue89.xyz;
vec4 nativeValue90=((r12).xyxx)+((r12).xyxx);r12.xy=nativeValue90.xy;
vec4 nativeValue91=((r12).yyyy)+((r12).xxxx);r12.x=nativeValue91.x;
vec4 nativeValue92=sourceSat(fma((r12).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r12).xxxx));r12.x=nativeValue92.x;
vec4 nativeValue93=fma((r12).xxxx,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)),uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r12.x=nativeValue93.x;
vec4 nativeValue94=((r0).wwww)*((r12).xxxx);r8.z=nativeValue94.z;
vec4 nativeValue95=fma((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3eb0f755u,0x42669b5fu,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0xbf24fb87u,0xc3105203u,0x00000000u)));r12.xyz=nativeValue95.xyz;
vec4 nativeValue96=fma((r0).yyyy,uintBitsToFloat(uvec4(0x422b6db7u,0x3e92c42fu,0x42e7a70cu,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0x3f7e605fu,0xc1e942d6u,0x00000000u)));r13.xyz=nativeValue96.xyz;
vec4 nativeValue97=fma((r12).xyzx,(r0).zzzz,(r13).xyzx);r12.xyz=nativeValue97.xyz;
vec4 nativeValue98=uintBitsToFloat(uvec4(greaterThanEqual((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3cbf24d9u,0x3f2c5f8du,0x3f800000u))))*0xffffffffu);r13.xyzw=nativeValue98.xyzw;
vec4 nativeValue99=uintBitsToFloat((floatBitsToUint((r13).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r13.xyzw=nativeValue99.xyzw;
vec4 nativeValue100=((r13).yyzw)+((r13).xxyz);r0.yzw=nativeValue100.yzw;
vec4 nativeValue101=((r0).yyzw)+(uintBitsToFloat(uvec4(0x00000000u,0x358637bdu,0x358637bdu,0x358637bdu)));r0.yzw=nativeValue101.yzw;
vec4 nativeValue102=((r0).yyzw)*(uintBitsToFloat(uvec4(0x00000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r0.yzw=nativeValue102.yzw;
vec4 nativeValue103=fract((r0).yyzw);r0.yzw=nativeValue103.yzw;
vec4 nativeValue104=((r12).xxyz)*((r0).yyzw);r0.yzw=nativeValue104.yzw;
vec4 nativeValue105=((r0).yyzy)+((r0).yyzy);r0.yz=nativeValue105.yz;
vec4 nativeValue106=((r0).zzzz)+((r0).yyyy);r0.y=nativeValue106.y;
vec4 nativeValue107=sourceSat(fma((r0).wwww,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r0).yyyy));r8.w=nativeValue107.w;
vec4 nativeValue108=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x0000000cu,0x0000000cu,0x0000000cu,0x0000000cu)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).xxxx));r0.x=nativeValue108.x;
uint nativeUavAddress109=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress109<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress109]=uintBitsToFloat(uvec4(0x3e4ccccdu,0x3f19999au,0x00000000u,0x00000000u));
vec4 nativeValue110=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r12.xyzw=nativeValue110.xyzw;
vec4 nativeValue111=uintBitsToFloat(uvec4(0x3e99999au,0x3f066666u,0x00000000u,0x00000000u));r9.xy=nativeValue111.xy;
uint nativeUavAddress112=(floatBitsToUint((r12).xxxx)).x;
if(nativeUavAddress112<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress112]=(r9).xyzw;
uint nativeUavAddress113=(floatBitsToUint((r12).yyyy)).x;
if(nativeUavAddress113<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress113]=uintBitsToFloat(uvec4(0x3e4ccccdu,0x3f19999au,0x00000000u,0x00000000u));
uint nativeUavAddress114=(floatBitsToUint((r12).zzzz)).x;
if(nativeUavAddress114<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress114]=(r1).xyzw;
uint nativeUavAddress115=(floatBitsToUint((r12).wwww)).x;
if(nativeUavAddress115<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress115]=(r3).xyzw;
vec4 nativeValue116=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000005u,0x00000006u,0x00000007u,0x00000008u)))));r1.xyzw=nativeValue116.xyzw;
vec4 nativeValue117=(r4).xxxx;r7.w=nativeValue117.w;
uint nativeUavAddress118=(floatBitsToUint((r1).xxxx)).x;
if(nativeUavAddress118<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress118]=(r7).xyzw;
vec4 nativeValue119=(r4).yyyy;r10.w=nativeValue119.w;
uint nativeUavAddress120=(floatBitsToUint((r1).yyyy)).x;
if(nativeUavAddress120<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress120]=(r10).xyzw;
vec4 nativeValue121=(r4).zzzz;r11.w=nativeValue121.w;
uint nativeUavAddress122=(floatBitsToUint((r1).zzzz)).x;
if(nativeUavAddress122<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress122]=(r11).xyzw;
vec4 nativeValue123=(r4).wwww;r8.x=nativeValue123.x;
uint nativeUavAddress124=(floatBitsToUint((r1).wwww)).x;
if(nativeUavAddress124<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress124]=(r8).xyzw;
vec4 nativeValue125=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000009u,0x0000000au,0x0000000bu)))));r0.yzw=nativeValue125.yzw;
uint nativeUavAddress126=(floatBitsToUint((r0).yyyy)).x;
if(nativeUavAddress126<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress126]=(r5).xyzw;
uint nativeUavAddress127=(floatBitsToUint((r0).zzzz)).x;
if(nativeUavAddress127<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress127]=(r2).xyzw;
uint nativeUavAddress128=(floatBitsToUint((r0).wwww)).x;
if(nativeUavAddress128<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress128]=(r6).xyzw;
}
return;
}

void main(){d2SourceCompute();}
