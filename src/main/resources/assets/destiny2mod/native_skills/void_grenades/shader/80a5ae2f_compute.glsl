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
vec4 r0,r1,r2,r3,r4,r5,r6,r7,r8,r9,r10,r11;
vec4 nativeValue0=(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)))+((C_cb0[88]).xxxx);r0.x=nativeValue0.x;
vec4 nativeValue1=uintBitsToFloat(sourceFtou((r0).xxxx));r0.x=nativeValue1.x;
vec4 nativeValue2=uintBitsToFloat(uvec4(lessThan(floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx),floatBitsToUint((r0).xxxx)))*0xffffffffu);r0.x=nativeValue2.x;
if(floatBitsToUint((r0).xxxx).x!=0u){
vec4 nativeValue3=uintBitsToFloat(sourceFtou((C_cb0[90]).xxxx));r0.x=nativeValue3.x;
vec4 nativeValue4=uintBitsToFloat(sourceFtou((C_cb0[89]).xxxx));r0.y=nativeValue4.y;
vec4 nativeValue5=uintBitsToFloat((floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx))<<(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000002u,0x00000003u)))&uvec4(31u)));r0.zw=nativeValue5.zw;
vec4 nativeValue6=uintBitsToFloat((floatBitsToUint((r0).wzww))+(floatBitsToUint((r0).xyxx)));r0.xy=nativeValue6.xy;
vec4 nativeValue7=sourceLoad_t0(floatBitsToUint((r0).yyyy)).xyzw;r1.xyzw=nativeValue7.xyzw;
vec4 nativeValue8=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000000u)))));r2.xyz=nativeValue8.xyz;
vec4 nativeValue9=sourceLoad_t0(floatBitsToUint((r2).xxxx)).xyzw;r3.xyzw=nativeValue9.xyzw;
vec4 nativeValue10=sourceLoad_t0(floatBitsToUint((r2).yyyy)).xyzw;r4.xyzw=nativeValue10.xyzw;
vec4 nativeValue11=sourceLoad_t0(floatBitsToUint((r2).zzzz)).xyzw;r2.xyz=nativeValue11.xyz;
vec4 nativeValue12=sourceSat((r3).wwww);r0.y=nativeValue12.y;
vec4 nativeValue13=((r0).yyyy)*(uintBitsToFloat(uvec4(0x3ffe07ddu,0x3fcd7942u,0x00000000u,0x00000000u)));r5.xy=nativeValue13.xy;
vec4 nativeValue14=fma((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3e2492bcu,0xbeca1af8u)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0xbf929a35u,0xbe579421u)));r5.zw=nativeValue14.zw;
vec4 nativeValue15=((r0).yyyy)*((r0).yyyy);r0.z=nativeValue15.z;
vec4 nativeValue16=sourceSat(fma((r5).zwzz,(r0).zzzz,(r5).xyxx));r5.xy=nativeValue16.xy;
vec4 nativeValue17=((r5).xxxx)*(uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)));r6.z=nativeValue17.z;
vec4 nativeValue18=fma((r5).yyyy,uintBitsToFloat(uvec4(0x3f666666u,0x3f666666u,0x3f666666u,0x3f666666u)),uintBitsToFloat(uvec4(0x3dcccccdu,0x3dcccccdu,0x3dcccccdu,0x3dcccccdu)));r5.x=nativeValue18.x;
vec4 nativeValue19=fma((r0).yyyy,uintBitsToFloat(uvec4(0xbf995fa2u,0xc048590cu,0x3f6d82dcu,0xc0336b6au)),uintBitsToFloat(uvec4(0x405508ddu,0x3f800000u,0xbff6c16eu,0x40e87f69u)));r7.xyzw=nativeValue19.xyzw;
vec4 nativeValue20=sourceSat(fma((r7).xxxx,(r0).zzzz,(r7).yyyy));r2.w=nativeValue20.w;
vec4 nativeValue21=fma((r2).wwww,uintBitsToFloat(uvec4(0xbd4cccccu,0xbd4cccccu,0xbd4cccccu,0xbd4cccccu)),uintBitsToFloat(uvec4(0x3e4ccccdu,0x3e4ccccdu,0x3e4ccccdu,0x3e4ccccdu)));r5.y=nativeValue21.y;
vec4 nativeValue22=fma((r7).zzzz,(r0).zzzz,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r2.w=nativeValue22.w;
vec4 nativeValue23=sourceMax((r2).wwww,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r2.w=nativeValue23.w;
vec4 nativeValue24=fma((r2).wwww,uintBitsToFloat(uvec4(0x3ecccccdu,0x3ecccccdu,0x3ecccccdu,0x3ecccccdu)),uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0xbf000000u,0xbf000000u)));r5.z=nativeValue24.z;
vec4 nativeValue25=sourceSat((r2).zzzz);r2.w=nativeValue25.w;
vec4 nativeValue26=fma((r2).wwww,uintBitsToFloat(uvec4(0x3e4ccccdu,0x40a3c3c2u,0x3f9435e7u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0xc047541eu,0xbe21af3au,0x00000000u)));r7.xyz=nativeValue26.xyz;
vec4 nativeValue27=uintBitsToFloat(uvec4(greaterThanEqual((r2).wwww,uintBitsToFloat(uvec4(0x00000000u,0x3f22221du,0x3f3f2592u,0x3f800000u))))*0xffffffffu);r8.xyzw=nativeValue27.xyzw;
vec4 nativeValue28=uintBitsToFloat((floatBitsToUint((r8).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r8.xyzw=nativeValue28.xyzw;
vec4 nativeValue29=((r8).yzwy)+((r8).xyzx);r8.xyz=nativeValue29.xyz;
vec4 nativeValue30=((r8).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r8.xyz=nativeValue30.xyz;
vec4 nativeValue31=((r8).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r8.xyz=nativeValue31.xyz;
vec4 nativeValue32=fract((r8).xyzx);r8.xyz=nativeValue32.xyz;
vec4 nativeValue33=((r7).xyzx)*((r8).xyzx);r7.xyz=nativeValue33.xyz;
vec4 nativeValue34=((r7).xyxx)*(uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x00000000u,0x00000000u)));r7.xy=nativeValue34.xy;
vec4 nativeValue35=((r7).yyyy)+((r7).xxxx);r7.x=nativeValue35.x;
vec4 nativeValue36=fma((r7).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r7).xxxx);r7.x=nativeValue36.x;
vec4 nativeValue37=sourceSat(fma((r8).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r7).xxxx));r7.x=nativeValue37.x;
vec4 nativeValue38=fma((r7).xxxx,uintBitsToFloat(uvec4(0x3f199998u,0x3f199998u,0x3f199998u,0x3f199998u)),uintBitsToFloat(uvec4(0x3f99999au,0x3f99999au,0x3f99999au,0x3f99999au)));r7.x=nativeValue38.x;
vec4 nativeValue39=fma((r0).yyyy,uintBitsToFloat(uvec4(0x403e8801u,0xc6db3b27u,0x40163337u,0xc09d89d7u)),uintBitsToFloat(uvec4(0x432ce35au,0x45ab47a3u,0xc07b6613u,0x3f800000u)));r8.xyzw=nativeValue39.xyzw;
vec4 nativeValue40=fma((r0).yyyy,uintBitsToFloat(uvec4(0xc00aaaacu,0xc3a47027u,0x3f1b151eu,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0x40d2ac13u,0x3f79b64eu,0x00000000u)));r9.xyz=nativeValue40.xyz;
vec4 nativeValue41=fma((r8).xyzx,(r0).zzzz,(r9).xyzx);r8.xyz=nativeValue41.xyz;
vec4 nativeValue42=uintBitsToFloat(uvec4(greaterThanEqual((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3d5a73b4u,0x3daaaa7eu,0x3f800000u))))*0xffffffffu);r9.xyzw=nativeValue42.xyzw;
vec4 nativeValue43=uintBitsToFloat((floatBitsToUint((r9).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r9.xyzw=nativeValue43.xyzw;
vec4 nativeValue44=((r9).yzwy)+((r9).xyzx);r9.xyz=nativeValue44.xyz;
vec4 nativeValue45=((r9).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r9.xyz=nativeValue45.xyz;
vec4 nativeValue46=((r9).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r9.xyz=nativeValue46.xyz;
vec4 nativeValue47=fract((r9).xyzx);r9.xyz=nativeValue47.xyz;
vec4 nativeValue48=((r8).xyzx)*((r9).xyzx);r8.xyz=nativeValue48.xyz;
vec4 nativeValue49=((r8).xxyx)+((r8).xxyx);r7.yz=nativeValue49.yz;
vec4 nativeValue50=((r7).zzzz)+((r7).yyyy);r7.y=nativeValue50.y;
vec4 nativeValue51=sourceSat(fma((r8).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r7).yyyy));r7.y=nativeValue51.y;
vec4 nativeValue52=((r7).yyyy)*((r7).xxxx);r7.x=nativeValue52.x;
vec4 nativeValue53=sourceSat((C_cb0[4]).xxxx);r7.y=nativeValue53.y;
vec4 nativeValue54=fma((r7).yyyy,uintBitsToFloat(uvec4(0x42e00000u,0x41800000u,0x42000000u,0x41c00000u)),uintBitsToFloat(uvec4(0xc2e80000u,0xc2100000u,0x00000000u,0xc0800000u)));r9.xyzw=nativeValue54.xyzw;
vec4 nativeValue55=((r7).yyyy)*((r7).yyyy);r7.z=nativeValue55.z;
vec4 nativeValue56=fma((r9).xyxx,(r7).zzzz,(r9).zwzz);r8.xy=nativeValue56.xy;
vec4 nativeValue57=uintBitsToFloat(uvec4(greaterThanEqual((r7).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3f000000u,0x3f800000u,0x00000000u))))*0xffffffffu);r9.xyz=nativeValue57.xyz;
vec4 nativeValue58=uintBitsToFloat((floatBitsToUint((r9).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r9.xyz=nativeValue58.xyz;
vec4 nativeValue59=((r9).yyzy)+((r9).xxyx);r7.yz=nativeValue59.yz;
vec4 nativeValue60=((r7).yyzy)+(uintBitsToFloat(uvec4(0x00000000u,0x358637bdu,0x358637bdu,0x00000000u)));r7.yz=nativeValue60.yz;
vec4 nativeValue61=((r7).yyzy)*(uintBitsToFloat(uvec4(0x00000000u,0x3f000000u,0x3f000000u,0x00000000u)));r7.yz=nativeValue61.yz;
vec4 nativeValue62=fract((r7).yyzy);r7.yz=nativeValue62.yz;
vec4 nativeValue63=((r8).xxyx)*((r7).yyzy);r7.yz=nativeValue63.yz;
vec4 nativeValue64=((r7).yyzy)+((r7).yyzy);r7.yz=nativeValue64.yz;
vec4 nativeValue65=sourceSat(((r7).zzzz)+((r7).yyyy));r7.y=nativeValue65.y;
vec4 nativeValue66=((r7).yyyy)*((r7).xxxx);r5.w=nativeValue66.w;
vec4 nativeValue67=fma((r0).yyyy,uintBitsToFloat(uvec4(0x435f56c0u,0xbf8cc8deu,0x00000000u,0xc02b6256u)),uintBitsToFloat(uvec4(0xc268895cu,0x403f47d0u,0x3f800000u,0x3f49fbd7u)));r9.xyzw=nativeValue67.xyzw;
vec4 nativeValue68=fma((r9).xyxx,(r0).zzzz,(r9).zwzz);r7.xy=nativeValue68.xy;
vec4 nativeValue69=uintBitsToFloat(uvec4(greaterThanEqual((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3e12c5e3u,0x3f800000u,0x3ee9d042u))))*0xffffffffu);r9.xyzw=nativeValue69.xyzw;
vec4 nativeValue70=uintBitsToFloat((floatBitsToUint((r9).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r8.xyz=nativeValue70.xyz;
vec4 nativeValue71=((r8).yzyy)+((r8).xyxx);r8.xy=nativeValue71.xy;
vec4 nativeValue72=((r8).xyxx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x00000000u,0x00000000u)));r8.xy=nativeValue72.xy;
vec4 nativeValue73=((r8).xyxx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x00000000u,0x00000000u)));r8.xy=nativeValue73.xy;
vec4 nativeValue74=fract((r8).xyxx);r8.xy=nativeValue74.xy;
vec4 nativeValue75=((r7).xyxx)*((r8).xyxx);r7.xy=nativeValue75.xy;
vec4 nativeValue76=((r7).xyxx)+((r7).xyxx);r7.xy=nativeValue76.xy;
vec4 nativeValue77=sourceSat(((r7).yyyy)+((r7).xxxx));r0.y=nativeValue77.y;
vec4 nativeValue78=((r0).yyyy)+(uintBitsToFloat(uvec4(0x80000000u,0xbf000000u,0x00000000u,0x00000000u)));r7.xy=nativeValue78.xy;
vec4 nativeValue79=sourceSat(((r7).xyxx)+((r7).xyxx));r7.xy=nativeValue79.xy;
vec4 nativeValue80=((r7).xyxx)*(uintBitsToFloat(uvec4(0x3f800000u,0x41100000u,0x00000000u,0x00000000u)));r7.xy=nativeValue80.xy;
vec4 nativeValue81=vec4(dot((uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x00000000u))).xy,((r7).xyxx).xy));r10.x=nativeValue81.x;
vec4 nativeValue82=fma((r2).wwww,uintBitsToFloat(uvec4(0x3ee81b43u,0x49021bb5u,0x3eeeef1cu,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0xc8821baeu,0x3f088872u,0x00000000u)));r7.xyz=nativeValue82.xyz;
vec4 nativeValue83=uintBitsToFloat(uvec4(greaterThanEqual((r2).wwww,uintBitsToFloat(uvec4(0x00000000u,0x3f000000u,0x3f000011u,0x3f800000u))))*0xffffffffu);r11.xyzw=nativeValue83.xyzw;
vec4 nativeValue84=uintBitsToFloat((floatBitsToUint((r11).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r11.xyzw=nativeValue84.xyzw;
vec4 nativeValue85=((r11).yzwy)+((r11).xyzx);r8.xyz=nativeValue85.xyz;
vec4 nativeValue86=((r8).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r8.xyz=nativeValue86.xyz;
vec4 nativeValue87=((r8).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r8.xyz=nativeValue87.xyz;
vec4 nativeValue88=fract((r8).xyzx);r8.xyz=nativeValue88.xyz;
vec4 nativeValue89=((r7).xyzx)*((r8).xyzx);r7.xyz=nativeValue89.xyz;
vec4 nativeValue90=((r7).xyxx)*(uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x00000000u,0x00000000u)));r7.xy=nativeValue90.xy;
vec4 nativeValue91=((r7).yyyy)+((r7).xxxx);r0.y=nativeValue91.y;
vec4 nativeValue92=fma((r7).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r0).yyyy);r0.y=nativeValue92.y;
vec4 nativeValue93=sourceSat(fma((r11).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r0).yyyy));r0.y=nativeValue93.y;
vec4 nativeValue94=fma((r7).wwww,(r0).zzzz,(r8).wwww);r0.z=nativeValue94.z;
vec4 nativeValue95=mix(uintBitsToFloat(uvec4(0x3f000008u,0x3f000008u,0x3f000008u,0x3f000008u)),uintBitsToFloat(uvec4(0x35000000u,0x35000000u,0x35000000u,0x35000000u)),notEqual(floatBitsToUint((r9).wwww),uvec4(0u)));r2.w=nativeValue95.w;
vec4 nativeValue96=sourceSat(vec4(dot(((r2).wwww).xy,((r0).zzzz).xy)));r0.z=nativeValue96.z;
vec4 nativeValue97=fma((r0).yyyy,uintBitsToFloat(uvec4(0xbc6ab370u,0x3b7abda0u,0x3e27cb70u,0x00000000u)),uintBitsToFloat(uvec4(0x3e1b3744u,0x3dca2b17u,0x3f37bc2bu,0x00000000u)));r7.xyz=nativeValue97.xyz;
vec4 nativeValue98=fma((r0).zzzz,(r7).xyzx,uintBitsToFloat(uvec4(0x39ed80a1u,0x393dcad1u,0x3b20c283u,0x00000000u)));r7.xyz=nativeValue98.xyz;
vec4 nativeValue99=uintBitsToFloat(uvec4(0x3dcccccdu,0x3e800000u,0x00000000u,0x00000000u));r6.xy=nativeValue99.xy;
vec4 nativeValue100=(C_cb0[4]).zzzz;r6.w=nativeValue100.w;
uint nativeUavAddress101=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress101<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress101]=(r6).xyzw;
vec4 nativeValue102=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r8.xyzw=nativeValue102.xyzw;
uint nativeUavAddress103=(floatBitsToUint((r8).xxxx)).x;
if(nativeUavAddress103<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress103]=(r1).xyzw;
uint nativeUavAddress104=(floatBitsToUint((r8).yyyy)).x;
if(nativeUavAddress104<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress104]=(r3).xyzw;
uint nativeUavAddress105=(floatBitsToUint((r8).zzzz)).x;
if(nativeUavAddress105<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress105]=(r4).xyzw;
vec4 nativeValue106=(r2).xxxx;r7.w=nativeValue106.w;
uint nativeUavAddress107=(floatBitsToUint((r8).wwww)).x;
if(nativeUavAddress107<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress107]=(r7).xyzw;
vec4 nativeValue108=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000005u,0x00000006u,0x00000007u)))));r0.yzw=nativeValue108.yzw;
vec4 nativeValue109=(r6).zwzz;r1.xyw=nativeValue109.xyw;
vec4 nativeValue110=(r2).yyyy;r1.z=nativeValue110.z;
uint nativeUavAddress111=(floatBitsToUint((r0).yyyy)).x;
if(nativeUavAddress111<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress111]=(r1).xyzw;
uint nativeUavAddress112=(floatBitsToUint((r0).zzzz)).x;
if(nativeUavAddress112<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress112]=(r5).xyzw;
vec4 nativeValue113=(r2).zzzz;r10.y=nativeValue113.y;
vec4 nativeValue114=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r10.zw=nativeValue114.zw;
uint nativeUavAddress115=(floatBitsToUint((r0).wwww)).x;
if(nativeUavAddress115<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress115]=(r10).xyzw;
}
return;
}

void main(){d2SourceCompute();}
