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
vec4 r0,r1,r2,r3,r4,r5,r6,r7,r8,r9,r10;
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
vec4 nativeValue11=sourceLoad_t0(floatBitsToUint((r0).wwww)).yzwx;r4.xyzw=nativeValue11.xyzw;
vec4 nativeValue12=sourceSat((r4).xxyy);r0.yzw=nativeValue12.yzw;
vec4 nativeValue13=sourceSat((r3).xxxx);r5.x=nativeValue13.x;
vec4 nativeValue14=fma((r5).xxxx,uintBitsToFloat(uvec4(0x00000000u,0xc442eab0u,0xc25a5ff8u,0x3c218bd6u)),uintBitsToFloat(uvec4(0x00000000u,0x4316dbdcu,0x41e48b78u,0x3f7d79d1u)));r6.xyzw=nativeValue14.xyzw;
vec4 nativeValue15=fma((r5).xxxx,uintBitsToFloat(uvec4(0xc25418acu,0xc16304f7u,0xc1527d70u,0xc0be08f8u)),uintBitsToFloat(uvec4(0x3f800000u,0x3f48c47au,0x3f3a8e50u,0x3f14b5eeu)));r7.xyzw=nativeValue15.xyzw;
vec4 nativeValue16=fma((r5).xxxx,uintBitsToFloat(uvec4(0xc06cd024u,0xbe7ca750u,0xc00c29e5u,0xbf183537u)),uintBitsToFloat(uvec4(0x409778c6u,0x3f2ad95au,0x3ec3e426u,0x3e3216c6u)));r8.xyzw=nativeValue16.xyzw;
vec4 nativeValue17=((r5).xxxx)*((r5).xxxx);r5.y=nativeValue17.y;
vec4 nativeValue18=fma((r6).xxyz,(r5).yyyy,(r7).xyzw);r7.xyzw=nativeValue18.xyzw;
vec4 nativeValue19=fma((r8).xxxy,(r5).yyyy,(r8).zzzw);r5.zw=nativeValue19.zw;
vec4 nativeValue20=uintBitsToFloat(uvec4(greaterThanEqual((r5).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x3bb60f1bu,0x3c88893bu,0x3d638eb0u))))*0xffffffffu);r8.xyzw=nativeValue20.xyzw;
vec4 nativeValue21=uintBitsToFloat((floatBitsToUint((r8).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r8.xyzw=nativeValue21.xyzw;
vec4 nativeValue22=uintBitsToFloat(uvec4(greaterThanEqual((r5).xxxx,uintBitsToFloat(uvec4(0x3e2aaac1u,0x3ed55561u,0x3f800000u,0x00000000u))))*0xffffffffu);r6.xyz=nativeValue22.xyz;
vec4 nativeValue23=uintBitsToFloat((floatBitsToUint((r6).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r9.xyz=nativeValue23.xyz;
vec4 nativeValue24=((r8).yzwy)+((r8).xyzx);r8.xyz=nativeValue24.xyz;
vec4 nativeValue25=((r8).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r8.xyz=nativeValue25.xyz;
vec4 nativeValue26=((r8).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r8.xyz=nativeValue26.xyz;
vec4 nativeValue27=fract((r8).xyzx);r8.xyz=nativeValue27.xyz;
vec4 nativeValue28=((r7).xyzx)*((r8).xyzx);r7.xyz=nativeValue28.xyz;
vec4 nativeValue29=((r9).yyzy)+((r9).xxyx);r6.yz=nativeValue29.yz;
vec4 nativeValue30=((r6).yyzy)+(uintBitsToFloat(uvec4(0x00000000u,0x358637bdu,0x358637bdu,0x00000000u)));r6.yz=nativeValue30.yz;
vec4 nativeValue31=((r6).yyzy)*(uintBitsToFloat(uvec4(0x00000000u,0x3f000000u,0x3f000000u,0x00000000u)));r6.yz=nativeValue31.yz;
vec4 nativeValue32=fract((r6).yyzy);r6.yz=nativeValue32.yz;
vec4 nativeValue33=((r5).zzzw)*((r6).yyyz);r5.zw=nativeValue33.zw;
vec4 nativeValue34=uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u));r6.y=nativeValue34.y;
vec4 nativeValue35=((r7).xyxx)*((r6).yyyy);r7.xy=nativeValue35.xy;
vec4 nativeValue36=((r5).zzzw)+((r5).zzzw);r5.zw=nativeValue36.zw;
vec4 nativeValue37=((r7).yyyy)+((r7).xxxx);r6.z=nativeValue37.z;
vec4 nativeValue38=fma((r6).yyyy,(r7).zzzz,(r6).zzzz);r6.y=nativeValue38.y;
vec4 nativeValue39=fma((r7).wwww,(r8).wwww,(r6).yyyy);r6.y=nativeValue39.y;
vec4 nativeValue40=((r5).wwww)+((r5).zzzz);r5.z=nativeValue40.z;
vec4 nativeValue41=sourceSat(mix((r6).yyyy,(r5).zzzz,notEqual(floatBitsToUint((r6).xxxx),uvec4(0u))));r5.z=nativeValue41.z;
vec4 nativeValue42=(-((r5).zzzz))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r7.x=nativeValue42.x;
vec4 nativeValue43=fma((r0).wwww,uintBitsToFloat(uvec4(0x3e5b6dcau,0x40d49245u,0x3ea85c46u,0x40324923u)),uintBitsToFloat(uvec4(0x00000000u,0xbf993101u,0x3e5ae70cu,0xbfe49247u)));r8.xyzw=nativeValue43.xyzw;
vec4 nativeValue44=uintBitsToFloat(uvec4(greaterThanEqual((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x3e3ea359u,0x3e64c405u,0x3f50572au))))*0xffffffffu);r9.xyzw=nativeValue44.xyzw;
vec4 nativeValue45=uintBitsToFloat((floatBitsToUint((r9).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r9.xyzw=nativeValue45.xyzw;
vec4 nativeValue46=((r9).yzwy)+((r9).xyzx);r6.xyz=nativeValue46.xyz;
vec4 nativeValue47=((r6).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r6.xyz=nativeValue47.xyz;
vec4 nativeValue48=((r6).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r6.xyz=nativeValue48.xyz;
vec4 nativeValue49=fract((r6).xyzx);r6.xyz=nativeValue49.xyz;
vec4 nativeValue50=((r8).xyzx)*((r6).xyzx);r6.xyz=nativeValue50.xyz;
vec4 nativeValue51=uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u));r5.z=nativeValue51.z;
vec4 nativeValue52=((r6).xyxx)*((r5).zzzz);r6.xy=nativeValue52.xy;
vec4 nativeValue53=((r6).yyyy)+((r6).xxxx);r5.w=nativeValue53.w;
vec4 nativeValue54=fma((r5).zzzz,(r6).zzzz,(r5).wwww);r5.z=nativeValue54.z;
vec4 nativeValue55=sourceSat(fma((r8).wwww,(r9).wwww,(r5).zzzz));r5.z=nativeValue55.z;
vec4 nativeValue56=fma((r5).zzzz,uintBitsToFloat(uvec4(0x3ca3d708u,0x3ca3d708u,0x3ba3d710u,0x00000000u)),uintBitsToFloat(uvec4(0x3e59999au,0x3e59999au,0x3da3d70au,0x00000000u)));r6.xyz=nativeValue56.xyz;
vec4 nativeValue57=fma((r5).xxxx,uintBitsToFloat(uvec4(0x3dbe121fu,0xc00c197eu,0xc0200f52u,0x3eff15c6u)),uintBitsToFloat(uvec4(0x40018234u,0x4069e6ffu,0x405cfd61u,0xc050c361u)));r8.xyzw=nativeValue57.xyzw;
vec4 nativeValue58=fma((r5).xxxx,uintBitsToFloat(uvec4(0x3daefed6u,0xbe8efdcau,0x3d935fc4u,0x40a14190u)),uintBitsToFloat(uvec4(0x00000000u,0x3cd0331eu,0xbd820f6fu,0xbfa34363u)));r9.xyzw=nativeValue58.xyzw;
vec4 nativeValue59=fma((r8).xyzw,(r5).yyyy,(r9).xyzw);r8.xyzw=nativeValue59.xyzw;
vec4 nativeValue60=uintBitsToFloat(uvec4(greaterThanEqual((r5).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x3e693ea3u,0x3edb05b8u,0x3f4b60afu))))*0xffffffffu);r9.xyzw=nativeValue60.xyzw;
vec4 nativeValue61=uintBitsToFloat((floatBitsToUint((r9).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r9.xyzw=nativeValue61.xyzw;
vec4 nativeValue62=uintBitsToFloat(uvec4(greaterThanEqual((r5).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f7e93e2u,0x3f800000u))))*0xffffffffu);r5.zw=nativeValue62.zw;
vec4 nativeValue63=uintBitsToFloat((floatBitsToUint((r5).zwzz))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x00000000u)))));r10.xy=nativeValue63.xy;
vec4 nativeValue64=((r9).yzwy)+((r9).xyzx);r9.xyz=nativeValue64.xyz;
vec4 nativeValue65=((r9).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r9.xyz=nativeValue65.xyz;
vec4 nativeValue66=((r9).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r9.xyz=nativeValue66.xyz;
vec4 nativeValue67=fract((r9).xyzx);r9.xyz=nativeValue67.xyz;
vec4 nativeValue68=((r8).xyzx)*((r9).xyzx);r8.xyz=nativeValue68.xyz;
vec4 nativeValue69=((r10).yyyy)+((r10).xyxx);r9.xy=nativeValue69.xy;
vec4 nativeValue70=((r9).xyxx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x00000000u,0x00000000u)));r9.xy=nativeValue70.xy;
vec4 nativeValue71=((r9).xyxx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x00000000u,0x00000000u)));r9.xy=nativeValue71.xy;
vec4 nativeValue72=fract((r9).xyxx);r9.xy=nativeValue72.xy;
vec4 nativeValue73=((r6).wwww)*((r9).xxxx);r5.w=nativeValue73.w;
vec4 nativeValue74=uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u));r6.w=nativeValue74.w;
vec4 nativeValue75=((r8).xyxx)*((r6).wwww);r8.xy=nativeValue75.xy;
vec4 nativeValue76=((r5).wwww)*(uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)));r5.w=nativeValue76.w;
vec4 nativeValue77=((r8).yyyy)+((r8).xxxx);r8.x=nativeValue77.x;
vec4 nativeValue78=fma((r6).wwww,(r8).zzzz,(r8).xxxx);r6.w=nativeValue78.w;
vec4 nativeValue79=fma((r8).wwww,(r9).wwww,(r6).wwww);r6.w=nativeValue79.w;
vec4 nativeValue80=fma((r9).yyyy,uintBitsToFloat(uvec4(0x40800000u,0x40800000u,0x40800000u,0x40800000u)),(r5).wwww);r5.w=nativeValue80.w;
vec4 nativeValue81=fma((r10).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r5).wwww);r5.w=nativeValue81.w;
vec4 nativeValue82=sourceSat(mix((r6).wwww,(r5).wwww,notEqual(floatBitsToUint((r5).zzzz),uvec4(0u))));r5.z=nativeValue82.z;
vec4 nativeValue83=((r5).zzzz)+(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x80000000u,0xbf000000u)));r5.zw=nativeValue83.zw;
vec4 nativeValue84=sourceSat(((r5).zzzw)+((r5).zzzw));r5.zw=nativeValue84.zw;
vec4 nativeValue85=((r5).zzzw)*(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3e2e147bu,0x3f000000u)));r5.zw=nativeValue85.zw;
vec4 nativeValue86=vec4(dot((uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x00000000u))).xy,((r5).zwzz).xy));r5.z=nativeValue86.z;
vec4 nativeValue87=((r5).zzzz)+(uintBitsToFloat(uvec4(0x3ea8f5c3u,0x3ea8f5c3u,0x3ea8f5c3u,0x3ea8f5c3u)));r5.z=nativeValue87.z;
vec4 nativeValue88=((r5).zzzz)*((r6).xyzx);r6.xyz=nativeValue88.xyz;
vec4 nativeValue89=fma((r0).zwzy,uintBitsToFloat(uvec4(0x3d881a15u,0x40bd5556u,0x00000000u,0x3cccccd0u)),uintBitsToFloat(uvec4(0x00000000u,0xc09d5556u,0x00000000u,0x3e666666u)));r8.xyw=nativeValue89.xyw;
vec4 nativeValue90=uintBitsToFloat(uvec4(greaterThanEqual((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f572629u,0x3f800000u))))*0xffffffffu);r0.yzw=nativeValue90.yzw;
vec4 nativeValue91=uintBitsToFloat((floatBitsToUint((r0).yzyw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x3f800000u)))));r9.xyw=nativeValue91.xyw;
vec4 nativeValue92=((r9).yyww)+((r9).xxyw);r0.yzw=nativeValue92.yzw;
vec4 nativeValue93=((r0).yyzw)+(uintBitsToFloat(uvec4(0x00000000u,0x358637bdu,0x358637bdu,0x358637bdu)));r0.yzw=nativeValue93.yzw;
vec4 nativeValue94=((r0).yyzw)*(uintBitsToFloat(uvec4(0x00000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r0.yzw=nativeValue94.yzw;
vec4 nativeValue95=fract((r0).yyzw);r0.yzw=nativeValue95.yzw;
vec4 nativeValue96=((r8).xxyx)*((r0).yyzy);r0.yz=nativeValue96.yz;
vec4 nativeValue97=((r0).yyzy)*(uintBitsToFloat(uvec4(0x00000000u,0x40000000u,0x40000000u,0x00000000u)));r0.yz=nativeValue97.yz;
vec4 nativeValue98=((r0).zzzz)+((r0).yyyy);r0.y=nativeValue98.y;
vec4 nativeValue99=fma((r0).wwww,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r0).yyyy);r0.y=nativeValue99.y;
vec4 nativeValue100=sourceSat(fma((r9).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r0).yyyy));r0.y=nativeValue100.y;
vec4 nativeValue101=fma((r0).yyyy,uintBitsToFloat(uvec4(0x40119999u,0x40119999u,0x40119999u,0x40119999u)),uintBitsToFloat(uvec4(0x3f89999au,0x3f89999au,0x3f89999au,0x3f89999au)));r0.y=nativeValue101.y;
vec4 nativeValue102=fma((r5).xxxx,uintBitsToFloat(uvec4(0xbe5b21c4u,0x418480f3u,0x3e6d230cu,0x41c5a12fu)),uintBitsToFloat(uvec4(0xbd9193f7u,0xc21480f3u,0x3f6dc140u,0xc08480f3u)));r9.xyzw=nativeValue102.xyzw;
vec4 nativeValue103=fma((r9).xxxy,(r5).yyyy,(r9).zzzw);r0.zw=nativeValue103.zw;
vec4 nativeValue104=uintBitsToFloat(uvec4(greaterThanEqual((r5).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x3f000000u,0x3f800000u,0x00000000u))))*0xffffffffu);r5.xyz=nativeValue104.xyz;
vec4 nativeValue105=uintBitsToFloat((floatBitsToUint((r5).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r5.xyz=nativeValue105.xyz;
vec4 nativeValue106=((r5).yzyy)+((r5).xyxx);r5.xy=nativeValue106.xy;
vec4 nativeValue107=((r5).xyxx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x00000000u,0x00000000u)));r5.xy=nativeValue107.xy;
vec4 nativeValue108=((r5).xyxx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x00000000u,0x00000000u)));r5.xy=nativeValue108.xy;
vec4 nativeValue109=fract((r5).xyxx);r5.xy=nativeValue109.xy;
vec4 nativeValue110=((r0).zzzw)*((r5).xxxy);r0.zw=nativeValue110.zw;
vec4 nativeValue111=((r0).zzzw)+((r0).zzzw);r0.zw=nativeValue111.zw;
vec4 nativeValue112=sourceSat(((r0).wwww)+((r0).zzzz));r0.z=nativeValue112.z;
vec4 nativeValue113=((r0).zzzz)*((r0).yyyy);r0.y=nativeValue113.y;
vec4 nativeValue114=sourceSat(fma((r2).wwww,uintBitsToFloat(uvec4(0x3e53226cu,0x3e53226cu,0x3e53226cu,0x3e53226cu)),uintBitsToFloat(uvec4(0xbcfd5cb8u,0xbcfd5cb8u,0xbcfd5cb8u,0xbcfd5cb8u))));r0.z=nativeValue114.z;
vec4 nativeValue115=fma((r0).zzzz,uintBitsToFloat(uvec4(0x41200000u,0x3f06bca5u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0x3ef286b6u,0x00000000u,0x00000000u)));r5.xy=nativeValue115.xy;
vec4 nativeValue116=uintBitsToFloat(uvec4(greaterThanEqual((r0).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x3d4ccccdu,0x3f800000u,0x00000000u))))*0xffffffffu);r9.xyz=nativeValue116.xyz;
vec4 nativeValue117=uintBitsToFloat((floatBitsToUint((r9).xyxz))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x3f800000u)))));r9.xyw=nativeValue117.xyw;
vec4 nativeValue118=((r9).ywwy)+((r9).xywx);r9.xyz=nativeValue118.xyz;
vec4 nativeValue119=((r9).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r9.xyz=nativeValue119.xyz;
vec4 nativeValue120=((r9).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r9.xyz=nativeValue120.xyz;
vec4 nativeValue121=fract((r9).xyzx);r9.xyz=nativeValue121.xyz;
vec4 nativeValue122=((r5).xxxy)*((r9).xxxy);r0.zw=nativeValue122.zw;
vec4 nativeValue123=((r0).yyzw)*(uintBitsToFloat(uvec4(0x00000000u,0x40400000u,0x40000000u,0x40000000u)));r0.yzw=nativeValue123.yzw;
vec4 nativeValue124=((r0).wwww)+((r0).zzzz);r0.z=nativeValue124.z;
vec4 nativeValue125=fma((r9).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r0).zzzz);r0.z=nativeValue125.z;
vec4 nativeValue126=fma((r9).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r0).zzzz);r0.z=nativeValue126.z;
vec4 nativeValue127=sourceMin((r0).zzzz,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.z=nativeValue127.z;
vec4 nativeValue128=((r0).zzzz)+(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x80000000u,0xbf000000u)));r0.zw=nativeValue128.zw;
vec4 nativeValue129=sourceSat(((r0).zzzw)+((r0).zzzw));r0.zw=nativeValue129.zw;
vec4 nativeValue130=((r0).zzzw)*(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3cf5c28fu,0x3e2e147bu)));r0.zw=nativeValue130.zw;
vec4 nativeValue131=vec4(dot((uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x00000000u))).xy,((r0).zwzz).xy));r0.z=nativeValue131.z;
vec4 nativeValue132=((r0).zzzz)*((r0).yyyy);r7.y=nativeValue132.y;
vec4 nativeValue133=fract((r3).xxxx);r0.y=nativeValue133.y;
vec4 nativeValue134=(uintBitsToFloat(uvec4(0x3e666666u,0x3e666666u,0x3e666666u,0x3e666666u)))*((C_cb13[0]).yyyy);r0.z=nativeValue134.z;
vec4 nativeValue135=fract((r0).zzzz);r0.z=nativeValue135.z;
vec4 nativeValue136=((r0).zzzz)+((r0).yyyy);r7.w=nativeValue136.w;
vec4 nativeValue137=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000006u,0x00000006u,0x00000006u,0x00000006u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).xxxx));r0.x=nativeValue137.x;
uint nativeUavAddress138=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress138<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress138]=(r1).xyzw;
vec4 nativeValue139=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r1.xyzw=nativeValue139.xyzw;
uint nativeUavAddress140=(floatBitsToUint((r1).xxxx)).x;
if(nativeUavAddress140<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress140]=(r2).xyzw;
vec4 nativeValue141=(r3).xxxx;r6.w=nativeValue141.w;
uint nativeUavAddress142=(floatBitsToUint((r1).yyyy)).x;
if(nativeUavAddress142<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress142]=(r6).xyzw;
vec4 nativeValue143=(r3).yzwy;r8.xyz=nativeValue143.xyz;
uint nativeUavAddress144=(floatBitsToUint((r1).zzzz)).x;
if(nativeUavAddress144<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress144]=(r8).xyzw;
vec4 nativeValue145=(r4).wwww;r7.z=nativeValue145.z;
uint nativeUavAddress146=(floatBitsToUint((r1).wwww)).x;
if(nativeUavAddress146<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress146]=(r7).xyzw;
vec4 nativeValue147=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000005u,0x00000005u,0x00000005u,0x00000005u)))));r0.y=nativeValue147.y;
vec4 nativeValue148=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r4.w=nativeValue148.w;
uint nativeUavAddress149=(floatBitsToUint((r0).yyyy)).x;
if(nativeUavAddress149<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress149]=(r4).xyzw;
}
return;
}

void main(){d2SourceCompute();}
