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
vec4 r0,r1,r2,r3,r4,r5,r6,r7,r8,r9;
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
vec4 nativeValue11=sourceLoad_t0(floatBitsToUint((r0).wwww)).xyzw;r4.x=nativeValue11.x;
vec4 nativeValue12=sourceSat((r3).wwww);r0.y=nativeValue12.y;
vec4 nativeValue13=fma((r0).yyyy,uintBitsToFloat(uvec4(0x43d7a547u,0xbca6cc1du,0x3f000000u,0x00000000u)),uintBitsToFloat(uvec4(0xc2ad4794u,0x3e118b93u,0x3f000000u,0x00000000u)));r5.xyz=nativeValue13.xyz;
vec4 nativeValue14=fma((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0xc0047dbfu,0xbeba9e6fu)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f800000u,0x3e788aceu)));r0.zw=nativeValue14.zw;
vec4 nativeValue15=((r0).yyyy)*((r0).yyyy);r6.x=nativeValue15.x;
vec4 nativeValue16=fma((r5).xxxy,(r6).xxxx,(r0).zzzw);r0.zw=nativeValue16.zw;
vec4 nativeValue17=uintBitsToFloat(uvec4(greaterThanEqual((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3e12c5e3u,0x3f800000u,0x00000000u))))*0xffffffffu);r6.xyz=nativeValue17.xyz;
vec4 nativeValue18=uintBitsToFloat((floatBitsToUint((r6).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r6.xyz=nativeValue18.xyz;
vec4 nativeValue19=((r6).yzyy)+((r6).xyxx);r6.xy=nativeValue19.xy;
vec4 nativeValue20=((r6).xyxx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x00000000u,0x00000000u)));r6.xy=nativeValue20.xy;
vec4 nativeValue21=((r6).xyxx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x00000000u,0x00000000u)));r6.xy=nativeValue21.xy;
vec4 nativeValue22=fract((r6).xyxx);r6.xy=nativeValue22.xy;
vec4 nativeValue23=((r0).zzwz)*((r6).xxyx);r0.yz=nativeValue23.yz;
vec4 nativeValue24=((r0).yyzy)+((r0).yyzy);r0.yz=nativeValue24.yz;
vec4 nativeValue25=sourceSat(((r0).zzzz)+((r0).yyyy));r0.y=nativeValue25.y;
vec4 nativeValue26=fma((r0).yyyy,uintBitsToFloat(uvec4(0x3c23d70au,0x3c23d70au,0x3c23d70au,0x3c23d70au)),uintBitsToFloat(uvec4(0x3c23d70au,0x3c23d70au,0x3c23d70au,0x3c23d70au)));r0.y=nativeValue26.y;
vec4 nativeValue27=sourceSat((r1).wwww);r0.z=nativeValue27.z;
vec4 nativeValue28=fma((r0).zzzz,uintBitsToFloat(uvec4(0xc39bd19au,0x40655775u,0x3fcc0ed8u,0x3ff31a22u)),uintBitsToFloat(uvec4(0x429c24e4u,0xc0ca64dcu,0x00000000u,0x3f5794c8u)));r6.xyzw=nativeValue28.xyzw;
vec4 nativeValue29=((r0).zzzz)*((r0).zzzz);r0.w=nativeValue29.w;
vec4 nativeValue30=fma((r6).xyxx,(r0).wwww,(r6).zwzz);r6.xy=nativeValue30.xy;
vec4 nativeValue31=uintBitsToFloat(uvec4(greaterThanEqual((r0).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x3e34e832u,0x3f800000u,0x00000000u))))*0xffffffffu);r7.xyz=nativeValue31.xyz;
vec4 nativeValue32=uintBitsToFloat((floatBitsToUint((r7).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r7.xyz=nativeValue32.xyz;
vec4 nativeValue33=((r7).yyyz)+((r7).xxxy);r6.zw=nativeValue33.zw;
vec4 nativeValue34=((r6).zzzw)+(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x358637bdu,0x358637bdu)));r6.zw=nativeValue34.zw;
vec4 nativeValue35=((r6).zzzw)*(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f000000u,0x3f000000u)));r6.zw=nativeValue35.zw;
vec4 nativeValue36=fract((r6).zzzw);r6.zw=nativeValue36.zw;
vec4 nativeValue37=((r6).xyxx)*((r6).zwzz);r6.xy=nativeValue37.xy;
vec4 nativeValue38=((r6).xyxx)+((r6).xyxx);r6.xy=nativeValue38.xy;
vec4 nativeValue39=sourceSat(((r6).yyyy)+((r6).xxxx));r6.x=nativeValue39.x;
vec4 nativeValue40=fma((r6).xxxx,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)),uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r6.x=nativeValue40.x;
vec4 nativeValue41=((r0).yyyy)*((r6).xxxx);r0.y=nativeValue41.y;
vec4 nativeValue42=sourceSat(fma((C_cb0[7]).xxxx,uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)),uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0xbf000000u,0xbf000000u))));r6.x=nativeValue42.x;
vec4 nativeValue43=fma((r6).xxxx,uintBitsToFloat(uvec4(0x3f400000u,0x3f400000u,0x3f400000u,0x3f400000u)),uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)));r6.x=nativeValue43.x;
vec4 nativeValue44=((r0).yyyy)*((r6).xxxx);r5.w=nativeValue44.w;
vec4 nativeValue45=sourceSat((C_cb0[4]).xxxx);r0.y=nativeValue45.y;
vec4 nativeValue46=fma((r0).yyyy,uintBitsToFloat(uvec4(0xbf0253cau,0xbf0253cau,0xbf0253cau,0xbf0253cau)),uintBitsToFloat(uvec4(0x3fc129e5u,0x3fc129e5u,0x3fc129e5u,0x3fc129e5u)));r6.x=nativeValue46.x;
vec4 nativeValue47=((r0).yyyy)*((r0).yyyy);r0.y=nativeValue47.y;
vec4 nativeValue48=((r0).yyyy)*((r6).xxxx);r0.y=nativeValue48.y;
vec4 nativeValue49=sourceMin((r0).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue49.y;
vec4 nativeValue50=fma((r0).zzzz,uintBitsToFloat(uvec4(0x4398aa5cu,0x43a5fc80u,0xc4dfb538u,0x43ff4dd8u)),uintBitsToFloat(uvec4(0x41b84dacu,0x4210c280u,0x44000714u,0xc394e1b8u)));r6.xyzw=nativeValue50.xyzw;
vec4 nativeValue51=fma((r0).zzzz,uintBitsToFloat(uvec4(0x00000000u,0xbfbb737eu,0xc210f028u,0x42674d00u)),uintBitsToFloat(uvec4(0x00000000u,0x3d161e4fu,0x3f5b4a88u,0xc02f3d47u)));r7.xyzw=nativeValue51.xyzw;
vec4 nativeValue52=fma((r6).xyzw,(r0).wwww,(r7).xyzw);r6.xyzw=nativeValue52.xyzw;
vec4 nativeValue53=uintBitsToFloat(uvec4(greaterThanEqual((r0).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x3d5a8bd2u,0x3dad2fe4u,0x3e02eba2u))))*0xffffffffu);r7.xyzw=nativeValue53.xyzw;
vec4 nativeValue54=uintBitsToFloat((floatBitsToUint((r7).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r7.xyzw=nativeValue54.xyzw;
vec4 nativeValue55=((r7).yzwy)+((r7).xyzx);r7.xyz=nativeValue55.xyz;
vec4 nativeValue56=((r7).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r7.xyz=nativeValue56.xyz;
vec4 nativeValue57=((r7).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r7.xyz=nativeValue57.xyz;
vec4 nativeValue58=fract((r7).xyzx);r7.xyz=nativeValue58.xyz;
vec4 nativeValue59=((r6).xyzx)*((r7).xyzx);r6.xyz=nativeValue59.xyz;
vec4 nativeValue60=uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u));r7.x=nativeValue60.x;
vec4 nativeValue61=((r6).xyxx)*((r7).xxxx);r6.xy=nativeValue61.xy;
vec4 nativeValue62=((r6).yyyy)+((r6).xxxx);r6.x=nativeValue62.x;
vec4 nativeValue63=fma((r7).xxxx,(r6).zzzz,(r6).xxxx);r6.x=nativeValue63.x;
vec4 nativeValue64=fma((r6).wwww,(r7).wwww,(r6).xxxx);r6.x=nativeValue64.x;
vec4 nativeValue65=fma((r0).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x42337694u,0x3fed7c5fu,0x3efc5bafu)),uintBitsToFloat(uvec4(0x00000000u,0xc220a4b0u,0xbfddd9e4u,0x3f17b2ffu)));r7.xyzw=nativeValue65.xyzw;
vec4 nativeValue66=fma((r0).zzzz,uintBitsToFloat(uvec4(0x3ea438d2u,0x411fe88cu,0xbfb06070u,0xc02b6341u)),uintBitsToFloat(uvec4(0x3f711eebu,0x3e768230u,0x3fad56f3u,0x3fcba33cu)));r8.xyzw=nativeValue66.xyzw;
vec4 nativeValue67=fma((r0).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x3f7222e6u,0xbfbaebc4u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0xbf304988u,0x3f99fe8fu,0x00000000u)));r6.yz=nativeValue67.yz;
vec4 nativeValue68=fma((r7).xyzw,(r0).wwww,(r8).xyzw);r7.xyzw=nativeValue68.xyzw;
vec4 nativeValue69=fma((r6).yyyy,(r0).wwww,(r6).zzzz);r6.y=nativeValue69.y;
vec4 nativeValue70=uintBitsToFloat(uvec4(greaterThanEqual((r0).zzzz,uintBitsToFloat(uvec4(0x3e304791u,0x3e398e97u,0x3ea4fa48u,0x3f1e2e7fu))))*0xffffffffu);r8.xyzw=nativeValue70.xyzw;
vec4 nativeValue71=uintBitsToFloat((floatBitsToUint((r8).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r9.xyzw=nativeValue71.xyzw;
vec4 nativeValue72=uintBitsToFloat(uvec4(greaterThanEqual((r0).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f5e3ac1u,0x3f800000u))))*0xffffffffu);r6.zw=nativeValue72.zw;
vec4 nativeValue73=uintBitsToFloat((floatBitsToUint((r6).zzwz))&(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x3f800000u,0x3f800000u,0x00000000u)))));r8.yz=nativeValue73.yz;
vec4 nativeValue74=((r9).yzwy)+((r9).xyzx);r9.xyz=nativeValue74.xyz;
vec4 nativeValue75=((r9).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r9.xyz=nativeValue75.xyz;
vec4 nativeValue76=((r9).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r9.xyz=nativeValue76.xyz;
vec4 nativeValue77=fract((r9).xyzx);r9.xyz=nativeValue77.xyz;
vec4 nativeValue78=((r7).xyzx)*((r9).xyzx);r7.xyz=nativeValue78.xyz;
vec4 nativeValue79=((r8).zzzz)+((r8).yyyy);r6.w=nativeValue79.w;
vec4 nativeValue80=((r6).wwww)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu)));r6.w=nativeValue80.w;
vec4 nativeValue81=((r6).wwww)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r6.w=nativeValue81.w;
vec4 nativeValue82=fract((r6).wwww);r6.w=nativeValue82.w;
vec4 nativeValue83=uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u));r8.y=nativeValue83.y;
vec4 nativeValue84=((r7).xyxx)*((r8).yyyy);r7.xy=nativeValue84.xy;
vec4 nativeValue85=vec4(dot(((r6).wwww).xy,((r6).yyyy).xy));r6.y=nativeValue85.y;
vec4 nativeValue86=((r7).yyyy)+((r7).xxxx);r6.w=nativeValue86.w;
vec4 nativeValue87=fma((r8).yyyy,(r7).zzzz,(r6).wwww);r6.w=nativeValue87.w;
vec4 nativeValue88=fma((r7).wwww,(r9).wwww,(r6).wwww);r6.w=nativeValue88.w;
vec4 nativeValue89=mix((r6).xxxx,(r6).wwww,notEqual(floatBitsToUint((r8).xxxx),uvec4(0u)));r6.x=nativeValue89.x;
vec4 nativeValue90=sourceSat(mix((r6).xxxx,(r6).yyyy,notEqual(floatBitsToUint((r6).zzzz),uvec4(0u))));r6.x=nativeValue90.x;
vec4 nativeValue91=((r0).yyyy)*((r6).xxxx);r6.x=nativeValue91.x;
vec4 nativeValue92=sourceSat((r4).xxxx);r0.y=nativeValue92.y;
vec4 nativeValue93=fma((r0).yyyy,uintBitsToFloat(uvec4(0x3df6848cu,0x4050c30du,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0xc010c30du,0x00000000u,0x00000000u)));r7.xy=nativeValue93.xy;
vec4 nativeValue94=uintBitsToFloat(uvec4(greaterThanEqual((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3f3851ecu,0x3f800000u,0x00000000u))))*0xffffffffu);r8.xyz=nativeValue94.xyz;
vec4 nativeValue95=uintBitsToFloat((floatBitsToUint((r8).xyxz))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x3f800000u)))));r8.xyw=nativeValue95.xyw;
vec4 nativeValue96=((r8).ywwy)+((r8).xywx);r8.xyz=nativeValue96.xyz;
vec4 nativeValue97=((r8).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r8.xyz=nativeValue97.xyz;
vec4 nativeValue98=((r8).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r8.xyz=nativeValue98.xyz;
vec4 nativeValue99=fract((r8).xyzx);r8.xyz=nativeValue99.xyz;
vec4 nativeValue100=((r7).xyxx)*((r8).xyxx);r7.xy=nativeValue100.xy;
vec4 nativeValue101=((r7).xyxx)*(uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x00000000u,0x00000000u)));r7.xy=nativeValue101.xy;
vec4 nativeValue102=((r7).yyyy)+((r7).xxxx);r0.y=nativeValue102.y;
vec4 nativeValue103=fma((r8).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r0).yyyy);r0.y=nativeValue103.y;
vec4 nativeValue104=sourceSat(fma((r8).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r0).yyyy));r0.y=nativeValue104.y;
vec4 nativeValue105=fma((r0).yyyy,uintBitsToFloat(uvec4(0x44610000u,0x44610000u,0x44610000u,0x44610000u)),uintBitsToFloat(uvec4(0x42c80000u,0x42c80000u,0x42c80000u,0x42c80000u)));r0.y=nativeValue105.y;
vec4 nativeValue106=fma((r0).zzzz,uintBitsToFloat(uvec4(0xc51c1f49u,0x431715a1u,0xbf2809d5u,0x00000000u)),uintBitsToFloat(uvec4(0x43afbe9au,0xc2ada945u,0x40112446u,0x00000000u)));r7.xyz=nativeValue106.xyz;
vec4 nativeValue107=fma((r0).zzzz,uintBitsToFloat(uvec4(0xbea9ac9bu,0x4144291du,0xc026c7e7u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0x3efa836fu,0x3f7e9857u,0x00000000u)));r8.xyz=nativeValue107.xyz;
vec4 nativeValue108=fma((r7).xyzx,(r0).wwww,(r8).xyzx);r7.xyz=nativeValue108.xyz;
vec4 nativeValue109=uintBitsToFloat(uvec4(greaterThanEqual((r0).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x3dbf255fu,0x3e8ab3ccu,0x3f800000u))))*0xffffffffu);r8.xyzw=nativeValue109.xyzw;
vec4 nativeValue110=uintBitsToFloat((floatBitsToUint((r8).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r8.xyzw=nativeValue110.xyzw;
vec4 nativeValue111=((r8).yzwy)+((r8).xyzx);r8.xyz=nativeValue111.xyz;
vec4 nativeValue112=((r8).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r8.xyz=nativeValue112.xyz;
vec4 nativeValue113=((r8).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r8.xyz=nativeValue113.xyz;
vec4 nativeValue114=fract((r8).xyzx);r8.xyz=nativeValue114.xyz;
vec4 nativeValue115=((r7).xyzx)*((r8).xyzx);r7.xyz=nativeValue115.xyz;
vec4 nativeValue116=((r7).xxxy)+((r7).xxxy);r0.zw=nativeValue116.zw;
vec4 nativeValue117=((r0).wwww)+((r0).zzzz);r0.z=nativeValue117.z;
vec4 nativeValue118=sourceSat(fma((r7).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r0).zzzz));r0.z=nativeValue118.z;
vec4 nativeValue119=((r0).zzzz)*((r0).yyyy);r6.y=nativeValue119.y;
vec4 nativeValue120=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000005u,0x00000005u,0x00000005u,0x00000005u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).xxxx));r0.x=nativeValue120.x;
uint nativeUavAddress121=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress121<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress121]=(r1).xyzw;
vec4 nativeValue122=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r1.xyzw=nativeValue122.xyzw;
uint nativeUavAddress123=(floatBitsToUint((r1).xxxx)).x;
if(nativeUavAddress123<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress123]=(r2).xyzw;
vec4 nativeValue124=(r3).xyxx;r5.xy=nativeValue124.xy;
uint nativeUavAddress125=(floatBitsToUint((r1).yyyy)).x;
if(nativeUavAddress125<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress125]=(r5).xyzw;
vec4 nativeValue126=(r3).zzzw;r6.zw=nativeValue126.zw;
uint nativeUavAddress127=(floatBitsToUint((r1).zzzz)).x;
if(nativeUavAddress127<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress127]=(r6).xyzw;
vec4 nativeValue128=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r4.yzw=nativeValue128.yzw;
uint nativeUavAddress129=(floatBitsToUint((r1).wwww)).x;
if(nativeUavAddress129<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress129]=(r4).xyzw;
}
return;
}

void main(){d2SourceCompute();}
