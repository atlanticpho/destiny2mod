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
vec4 nativeValue5=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000005u,0x00000005u,0x00000005u,0x00000005u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).yyyy));r0.y=nativeValue5.y;
vec4 nativeValue6=sourceLoad_t0(floatBitsToUint((r0).yyyy)).xyzw;r1.xyzw=nativeValue6.xyzw;
vec4 nativeValue7=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r2.xyzw=nativeValue7.xyzw;
vec4 nativeValue8=sourceLoad_t0(floatBitsToUint((r2).xxxx)).xyzw;r3.xyzw=nativeValue8.xyzw;
vec4 nativeValue9=sourceLoad_t0(floatBitsToUint((r2).yyyy)).xwyz;r4.xzw=nativeValue9.xzw;
vec4 nativeValue10=sourceLoad_t0(floatBitsToUint((r2).zzzz)).xyzw;r5.xyzw=nativeValue10.xyzw;
vec4 nativeValue11=sourceLoad_t0(floatBitsToUint((r2).wwww)).yxzw;r2.y=nativeValue11.y;
vec4 nativeValue12=sourceSat((r5).yyzw);r0.yzw=nativeValue12.yzw;
vec4 nativeValue13=fma((r0).yywy,uintBitsToFloat(uvec4(0x3f36908au,0xbfac2353u,0xbe7286b6u,0x00000000u)),uintBitsToFloat(uvec4(0xbebc93eau,0x3f800000u,0x3fbca1b6u,0x00000000u)));r6.xyz=nativeValue13.xyz;
vec4 nativeValue14=((r0).ywyy)*((r0).ywyy);r7.xy=nativeValue14.xy;
vec4 nativeValue15=sourceSat(fma((r6).xxxx,(r7).xxxx,(r6).yyyy));r6.x=nativeValue15.x;
vec4 nativeValue16=fma((r6).xxxx,uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)),uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)));r6.x=nativeValue16.x;
vec4 nativeValue17=sourceSat(((r1).wwww)+(uintBitsToFloat(uvec4(0xc0000000u,0xc0000000u,0xc0000000u,0xc0000000u))));r6.y=nativeValue17.y;
vec4 nativeValue18=fma((r6).yyyy,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)),uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r6.y=nativeValue18.y;
vec4 nativeValue19=((r6).yyyy)*((r6).xxxx);r8.z=nativeValue19.z;
vec4 nativeValue20=fma((r0).wywy,uintBitsToFloat(uvec4(0xc00f286bu,0x3eab4c1bu,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x3f800000u,0xbde96788u,0x00000000u,0x00000000u)));r6.xyw=nativeValue20.xyw;
vec4 nativeValue21=sourceSat(fma((r6).zzzz,(r7).yyyy,(r6).xxxx));r0.w=nativeValue21.w;
vec4 nativeValue22=fma((r0).wwww,uintBitsToFloat(uvec4(0x3c1374bcu,0x3c1374bcu,0x3c1374bcu,0x3c1374bcu)),uintBitsToFloat(uvec4(0x3a83126fu,0x3a83126fu,0x3a83126fu,0x3a83126fu)));r0.w=nativeValue22.w;
vec4 nativeValue23=sourceSat(fma((C_cb0[4]).wwww,uintBitsToFloat(uvec4(0x3e12491bu,0x3e12491bu,0x3e12491bu,0x3e12491bu)),uintBitsToFloat(uvec4(0xbedb6da8u,0xbedb6da8u,0xbedb6da8u,0xbedb6da8u))));r6.x=nativeValue23.x;
vec4 nativeValue24=fma((r6).xxxx,uintBitsToFloat(uvec4(0x3f19999au,0x3f19999au,0x3f19999au,0x3f19999au)),uintBitsToFloat(uvec4(0x3ecccccdu,0x3ecccccdu,0x3ecccccdu,0x3ecccccdu)));r6.x=nativeValue24.x;
vec4 nativeValue25=((r0).wwww)*((r6).xxxx);r0.w=nativeValue25.w;
vec4 nativeValue26=sourceSat((r3).wwww);r6.x=nativeValue26.x;
vec4 nativeValue27=fma((r6).xxxx,uintBitsToFloat(uvec4(0xc54dab43u,0x3f032b02u,0x00000000u,0xbfd34a0au)),uintBitsToFloat(uvec4(0x43d12a4bu,0xbb916ca4u,0x00000000u,0x3f9245f6u)));r9.xyzw=nativeValue27.xyzw;
vec4 nativeValue28=((r6).xxxx)*((r6).xxxx);r6.z=nativeValue28.z;
vec4 nativeValue29=fma((r9).xxyx,(r6).zzzz,(r9).zzwz);r7.yz=nativeValue29.yz;
vec4 nativeValue30=uintBitsToFloat(uvec4(greaterThanEqual((r6).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x3db17e78u,0x3f800000u,0x00000000u))))*0xffffffffu);r9.xyz=nativeValue30.xyz;
vec4 nativeValue31=uintBitsToFloat((floatBitsToUint((r9).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r9.xyz=nativeValue31.xyz;
vec4 nativeValue32=((r9).yzyy)+((r9).xyxx);r9.xy=nativeValue32.xy;
vec4 nativeValue33=((r9).xyxx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x00000000u,0x00000000u)));r9.xy=nativeValue33.xy;
vec4 nativeValue34=((r9).xyxx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x00000000u,0x00000000u)));r9.xy=nativeValue34.xy;
vec4 nativeValue35=fract((r9).xyxx);r9.xy=nativeValue35.xy;
vec4 nativeValue36=((r7).yyzy)*((r9).xxyx);r7.yz=nativeValue36.yz;
vec4 nativeValue37=((r7).yyzy)+((r7).yyzy);r7.yz=nativeValue37.yz;
vec4 nativeValue38=sourceSat(((r7).zzzz)+((r7).yyyy));r7.y=nativeValue38.y;
vec4 nativeValue39=fma((r7).yyyy,uintBitsToFloat(uvec4(0x3f7fbe77u,0x3f7fbe77u,0x3f7fbe77u,0x3f7fbe77u)),uintBitsToFloat(uvec4(0x3a83126fu,0x3a83126fu,0x3a83126fu,0x3a83126fu)));r7.y=nativeValue39.y;
vec4 nativeValue40=((r0).wwww)*((r7).yyyy);r8.w=nativeValue40.w;
vec4 nativeValue41=fma((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x41affff8u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0xc1a7fff8u,0x00000000u)));r7.yz=nativeValue41.yz;
vec4 nativeValue42=fma((r6).yyyw,(r7).xxxx,(r7).yyyz);r6.yw=nativeValue42.yw;
vec4 nativeValue43=uintBitsToFloat(uvec4(greaterThanEqual((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3f769cfeu,0x3f800000u,0x00000000u))))*0xffffffffu);r7.xyz=nativeValue43.xyz;
vec4 nativeValue44=uintBitsToFloat((floatBitsToUint((r7).xyxz))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x3f800000u)))));r7.xyw=nativeValue44.xyw;
vec4 nativeValue45=((r7).ywwy)+((r7).xywx);r7.xyz=nativeValue45.xyz;
vec4 nativeValue46=((r7).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r7.xyz=nativeValue46.xyz;
vec4 nativeValue47=((r7).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r7.xyz=nativeValue47.xyz;
vec4 nativeValue48=fract((r7).xyzx);r7.xyz=nativeValue48.xyz;
vec4 nativeValue49=((r6).yyyw)*((r7).xxxy);r6.yw=nativeValue49.yw;
vec4 nativeValue50=((r6).yyyw)*(uintBitsToFloat(uvec4(0x00000000u,0x40000000u,0x00000000u,0x40000000u)));r6.yw=nativeValue50.yw;
vec4 nativeValue51=((r6).wwww)+((r6).yyyy);r0.w=nativeValue51.w;
vec4 nativeValue52=fma((r7).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r0).wwww);r0.w=nativeValue52.w;
vec4 nativeValue53=sourceSat(fma((r7).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r0).wwww));r0.w=nativeValue53.w;
vec4 nativeValue54=fma((r0).wwww,uintBitsToFloat(uvec4(0x42340000u,0x42340000u,0x42340000u,0x42340000u)),uintBitsToFloat(uvec4(0x40a00000u,0x40a00000u,0x40a00000u,0x40a00000u)));r0.w=nativeValue54.w;
vec4 nativeValue55=fma((r6).xxxx,uintBitsToFloat(uvec4(0x41d07b87u,0x3f049646u,0x00000000u,0xbf1f65dcu)),uintBitsToFloat(uvec4(0xc168be0au,0xbef877eeu,0x3f800000u,0x3f170b8du)));r7.xyzw=nativeValue55.xyzw;
vec4 nativeValue56=fma((r7).xxxy,(r6).zzzz,(r7).zzzw);r6.yw=nativeValue56.yw;
vec4 nativeValue57=uintBitsToFloat(uvec4(greaterThanEqual((r6).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x3eafc958u,0x3f800000u,0x00000000u))))*0xffffffffu);r7.xyz=nativeValue57.xyz;
vec4 nativeValue58=uintBitsToFloat((floatBitsToUint((r7).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r7.xyz=nativeValue58.xyz;
vec4 nativeValue59=((r7).yzyy)+((r7).xyxx);r7.xy=nativeValue59.xy;
vec4 nativeValue60=((r7).xyxx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x00000000u,0x00000000u)));r7.xy=nativeValue60.xy;
vec4 nativeValue61=((r7).xyxx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x00000000u,0x00000000u)));r7.xy=nativeValue61.xy;
vec4 nativeValue62=fract((r7).xyxx);r7.xy=nativeValue62.xy;
vec4 nativeValue63=((r6).yyyw)*((r7).xxxy);r6.yw=nativeValue63.yw;
vec4 nativeValue64=((r6).yyyw)+((r6).yyyw);r6.yw=nativeValue64.yw;
vec4 nativeValue65=sourceSat(((r6).wwww)+((r6).yyyy));r6.y=nativeValue65.y;
vec4 nativeValue66=((r0).wwww)*((r6).yyyy);r7.x=nativeValue66.x;
vec4 nativeValue67=fma((r0).yyyy,uintBitsToFloat(uvec4(0x48f0f0f1u,0x00000000u,0x48f0f0f1u,0x00000000u)),uintBitsToFloat(uvec4(0xc81f054cu,0x3f000000u,0xc89f055cu,0x00000000u)));r9.xyz=nativeValue67.xyz;
vec4 nativeValue68=uintBitsToFloat(uvec4(greaterThanEqual((r0).yyyy,uintBitsToFloat(uvec4(0x3ea8f5a1u,0x3ea8f5c3u,0x3f28f5c3u,0x00000000u))))*0xffffffffu);r10.xyz=nativeValue68.xyz;
vec4 nativeValue69=uintBitsToFloat((floatBitsToUint((r10).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r10.xyz=nativeValue69.xyz;
vec4 nativeValue70=uintBitsToFloat(uvec4(greaterThanEqual((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3f28f5d3u,0x00000000u,0x3f800000u))))*0xffffffffu);r6.yw=nativeValue70.yw;
vec4 nativeValue71=uintBitsToFloat((floatBitsToUint((r6).ywyy))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x00000000u)))));r11.xy=nativeValue71.xy;
vec4 nativeValue72=((r10).yzyy)+((r10).xyxx);r10.xy=nativeValue72.xy;
vec4 nativeValue73=((r10).xyxx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x00000000u,0x00000000u)));r10.xy=nativeValue73.xy;
vec4 nativeValue74=((r10).xyxx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x00000000u,0x00000000u)));r10.xy=nativeValue74.xy;
vec4 nativeValue75=fract((r10).xyxx);r10.xy=nativeValue75.xy;
vec4 nativeValue76=((r9).xyxx)*((r10).xyxx);r9.xy=nativeValue76.xy;
vec4 nativeValue77=((r11).yyyy)+((r11).xyxx);r10.xy=nativeValue77.xy;
vec4 nativeValue78=((r10).xyxx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x00000000u,0x00000000u)));r10.xy=nativeValue78.xy;
vec4 nativeValue79=((r10).xyxx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x00000000u,0x00000000u)));r10.xy=nativeValue79.xy;
vec4 nativeValue80=fract((r10).xyxx);r10.xy=nativeValue80.xy;
vec4 nativeValue81=((r10).xxxx)+((r10).xxxx);r0.w=nativeValue81.w;
vec4 nativeValue82=uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u));r6.w=nativeValue82.w;
vec4 nativeValue83=((r9).xyxx)*((r6).wwww);r9.xy=nativeValue83.xy;
vec4 nativeValue84=((r9).yyyy)+((r9).xxxx);r6.w=nativeValue84.w;
vec4 nativeValue85=fma((r9).zzzz,(r10).zzzz,(r6).wwww);r6.w=nativeValue85.w;
vec4 nativeValue86=fma((r10).yyyy,uintBitsToFloat(uvec4(0x40800000u,0x40800000u,0x40800000u,0x40800000u)),(r0).wwww);r0.w=nativeValue86.w;
vec4 nativeValue87=((r11).yyyy)+((r0).wwww);r0.w=nativeValue87.w;
vec4 nativeValue88=sourceSat(mix((r6).wwww,(r0).wwww,notEqual(floatBitsToUint((r6).yyyy),uvec4(0u))));r0.w=nativeValue88.w;
vec4 nativeValue89=((r0).wwww)+(uintBitsToFloat(uvec4(0x00000000u,0x80000000u,0x00000000u,0xbf000000u)));r6.yw=nativeValue89.yw;
vec4 nativeValue90=sourceSat(((r6).yyyw)+((r6).yyyw));r6.yw=nativeValue90.yw;
vec4 nativeValue91=((r6).ywyw)*(uintBitsToFloat(uvec4(0x3f0c59c9u,0xbf1dbf16u,0x3e244285u,0xbd88a0d3u)));r9.xyzw=nativeValue91.xyzw;
vec4 nativeValue92=((r6).yyyw)*(uintBitsToFloat(uvec4(0x00000000u,0xbf09ea57u,0x00000000u,0x3f09ea57u)));r6.yw=nativeValue92.yw;
vec4 nativeValue93=vec4(dot((uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x00000000u))).xy,((r9).xyxx).xy));r10.x=nativeValue93.x;
vec4 nativeValue94=vec4(dot((uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x00000000u))).xy,((r9).zwzz).xy));r10.y=nativeValue94.y;
vec4 nativeValue95=vec4(dot((uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x00000000u))).xy,((r6).ywyy).xy));r10.z=nativeValue95.z;
vec4 nativeValue96=((r10).xyzx)+(uintBitsToFloat(uvec4(0x3ee74c6eu,0x3eda2403u,0x3f800000u,0x00000000u)));r9.xyz=nativeValue96.xyz;
vec4 nativeValue97=fma((r6).xxxx,uintBitsToFloat(uvec4(0x403e5ceau,0xc104d3dbu,0x00000000u,0xc115d190u)),uintBitsToFloat(uvec4(0xbf9c18f8u,0x41891349u,0x00000000u,0x3fc3f6cbu)));r10.xyzw=nativeValue97.xyzw;
vec4 nativeValue98=fma((r10).xxyx,(r6).zzzz,(r10).zzwz);r6.yz=nativeValue98.yz;
vec4 nativeValue99=uintBitsToFloat(uvec4(greaterThanEqual((r6).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x3ed1eb85u,0x3f800000u,0x00000000u))))*0xffffffffu);r10.xyz=nativeValue99.xyz;
vec4 nativeValue100=uintBitsToFloat((floatBitsToUint((r10).xyxz))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x3f800000u)))));r10.xyw=nativeValue100.xyw;
vec4 nativeValue101=((r10).ywwy)+((r10).xywx);r10.xyz=nativeValue101.xyz;
vec4 nativeValue102=((r10).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r10.xyz=nativeValue102.xyz;
vec4 nativeValue103=((r10).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r10.xyz=nativeValue103.xyz;
vec4 nativeValue104=fract((r10).xyzx);r10.xyz=nativeValue104.xyz;
vec4 nativeValue105=((r6).yzyy)*((r10).xyxx);r6.xy=nativeValue105.xy;
vec4 nativeValue106=((r6).xyxx)*(uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x00000000u,0x00000000u)));r6.xy=nativeValue106.xy;
vec4 nativeValue107=((r6).yyyy)+((r6).xxxx);r0.w=nativeValue107.w;
vec4 nativeValue108=fma((r10).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r0).wwww);r0.w=nativeValue108.w;
vec4 nativeValue109=sourceSat(fma((r10).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r0).wwww));r0.w=nativeValue109.w;
vec4 nativeValue110=(-((r9).xyzx))+(uintBitsToFloat(uvec4(0x3dfa2403u,0x3ebb8583u,0x3f800000u,0x00000000u)));r6.xyz=nativeValue110.xyz;
vec4 nativeValue111=fma((r0).wwww,(r6).xyzx,(r9).xyzx);r6.xyz=nativeValue111.xyz;
vec4 nativeValue112=uintBitsToFloat((floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx))<<(floatBitsToUint(uintBitsToFloat(uvec4(0x00000003u,0x00000003u,0x00000003u,0x00000003u)))&uvec4(31u)));r0.w=nativeValue112.w;
vec4 nativeValue113=uintBitsToFloat((floatBitsToUint((r0).wwww))+(floatBitsToUint((r0).xxxx)));r0.x=nativeValue113.x;
vec4 nativeValue114=uintBitsToFloat(uvec4(0x3f800000u,0x3f000000u,0x00000000u,0x00000000u));r9.xy=nativeValue114.xy;
vec4 nativeValue115=(r0).yyyy;r9.z=nativeValue115.z;
vec4 nativeValue116=(C_cb0[5]).zzzz;r9.w=nativeValue116.w;
uint nativeUavAddress117=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress117<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress117]=(r9).xyzw;
vec4 nativeValue118=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r10.xyzw=nativeValue118.xyzw;
uint nativeUavAddress119=(floatBitsToUint((r10).xxxx)).x;
if(nativeUavAddress119<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress119]=(r1).xyzw;
uint nativeUavAddress120=(floatBitsToUint((r10).yyyy)).x;
if(nativeUavAddress120<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress120]=(r3).xyzw;
vec4 nativeValue121=(r4).xxxx;r6.w=nativeValue121.w;
uint nativeUavAddress122=(floatBitsToUint((r10).zzzz)).x;
if(nativeUavAddress122<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress122]=(r6).xyzw;
vec4 nativeValue123=(r9).zwzz;r4.xy=nativeValue123.xy;
uint nativeUavAddress124=(floatBitsToUint((r10).wwww)).x;
if(nativeUavAddress124<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress124]=(r4).xyzw;
vec4 nativeValue125=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000005u,0x00000006u,0x00000007u,0x00000000u)))));r1.xyz=nativeValue125.xyz;
vec4 nativeValue126=fma((r0).yzyy,uintBitsToFloat(uvec4(0x3f800000u,0x3f0ccccdu,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0x3e4ccccdu,0x00000000u,0x00000000u)));r8.xy=nativeValue126.xy;
uint nativeUavAddress127=(floatBitsToUint((r1).xxxx)).x;
if(nativeUavAddress127<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress127]=(r8).xyzw;
vec4 nativeValue128=(r5).xxyz;r7.yzw=nativeValue128.yzw;
uint nativeUavAddress129=(floatBitsToUint((r1).yyyy)).x;
if(nativeUavAddress129<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress129]=(r7).xyzw;
vec4 nativeValue130=(r5).wwww;r2.x=nativeValue130.x;
vec4 nativeValue131=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.zw=nativeValue131.zw;
uint nativeUavAddress132=(floatBitsToUint((r1).zzzz)).x;
if(nativeUavAddress132<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress132]=(r2).xyzw;
}
return;
}

void main(){d2SourceCompute();}
