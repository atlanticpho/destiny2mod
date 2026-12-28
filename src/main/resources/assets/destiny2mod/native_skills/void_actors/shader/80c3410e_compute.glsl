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
vec4 nativeValue5=uintBitsToFloat((floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx))<<(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000002u,0x00000003u)))&uvec4(31u)));r0.zw=nativeValue5.zw;
vec4 nativeValue6=uintBitsToFloat((floatBitsToUint((r0).wzww))+(floatBitsToUint((r0).xyxx)));r0.xy=nativeValue6.xy;
vec4 nativeValue7=sourceLoad_t0(floatBitsToUint((r0).yyyy)).xyzw;r1.xyzw=nativeValue7.xyzw;
vec4 nativeValue8=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000000u)))));r2.xyz=nativeValue8.xyz;
vec4 nativeValue9=sourceLoad_t0(floatBitsToUint((r2).xxxx)).xyzw;r3.xyzw=nativeValue9.xyzw;
vec4 nativeValue10=sourceLoad_t0(floatBitsToUint((r2).yyyy)).xwyz;r4.xzw=nativeValue10.xzw;
vec4 nativeValue11=sourceLoad_t0(floatBitsToUint((r2).zzzz)).zwxy;r2.xyzw=nativeValue11.xyzw;
vec4 nativeValue12=sourceSat((r2).wxww);r5.xy=nativeValue12.xy;
vec4 nativeValue13=fma((r5).yyyy,uintBitsToFloat(uvec4(0x00000000u,0xc051d606u,0x3e99999au,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0x4051d606u,0x3e4ccccdu,0x00000000u)));r0.yz=nativeValue13.yz;
vec4 nativeValue14=uintBitsToFloat(uvec4(greaterThanEqual((r5).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3f31eb85u,0x3f800000u,0x00000000u))))*0xffffffffu);r6.xyz=nativeValue14.xyz;
vec4 nativeValue15=uintBitsToFloat((floatBitsToUint((r6).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r6.xyz=nativeValue15.xyz;
vec4 nativeValue16=((r6).yzyy)+((r6).xyxx);r6.xy=nativeValue16.xy;
vec4 nativeValue17=((r6).xyxx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x00000000u,0x00000000u)));r6.xy=nativeValue17.xy;
vec4 nativeValue18=((r6).xyxx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x00000000u,0x00000000u)));r6.xy=nativeValue18.xy;
vec4 nativeValue19=fract((r6).xyxx);r6.xy=nativeValue19.xy;
vec4 nativeValue20=((r0).yyyy)*((r6).yyyy);r6.z=nativeValue20.z;
vec4 nativeValue21=((r6).xzxx)+((r6).xzxx);r6.xy=nativeValue21.xy;
vec4 nativeValue22=((r6).yyyy)+((r6).xxxx);r0.y=nativeValue22.y;
vec4 nativeValue23=sourceMin((r0).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue23.y;
vec4 nativeValue24=fma((r0).yyyy,uintBitsToFloat(uvec4(0x3f3851ecu,0x3f3851ecu,0x3f3851ecu,0x3f3851ecu)),uintBitsToFloat(uvec4(0x3da3d70au,0x3da3d70au,0x3da3d70au,0x3da3d70au)));r0.y=nativeValue24.y;
vec4 nativeValue25=sourceSat((r3).wwww);r5.y=nativeValue25.y;
vec4 nativeValue26=fma((r5).yyyy,uintBitsToFloat(uvec4(0x41a46109u,0xc0966235u,0x00000000u,0xc1079130u)),uintBitsToFloat(uvec4(0xc162d7d5u,0x41473ceau,0x3f800000u,0x3fdc2b06u)));r6.xyzw=nativeValue26.xyzw;
vec4 nativeValue27=((r5).yyyy)*((r5).yyyy);r7.x=nativeValue27.x;
vec4 nativeValue28=fma((r6).xyxx,(r7).xxxx,(r6).zwzz);r6.xy=nativeValue28.xy;
vec4 nativeValue29=uintBitsToFloat(uvec4(greaterThanEqual((r5).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3eeb851fu,0x3f800000u))))*0xffffffffu);r7.yzw=nativeValue29.yzw;
vec4 nativeValue30=uintBitsToFloat((floatBitsToUint((r7).yzyw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x3f800000u)))));r8.xyw=nativeValue30.xyw;
vec4 nativeValue31=((r8).yyww)+((r8).xxyw);r7.yzw=nativeValue31.yzw;
vec4 nativeValue32=((r7).yyzw)+(uintBitsToFloat(uvec4(0x00000000u,0x358637bdu,0x358637bdu,0x358637bdu)));r7.yzw=nativeValue32.yzw;
vec4 nativeValue33=((r7).yyzw)*(uintBitsToFloat(uvec4(0x00000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r7.yzw=nativeValue33.yzw;
vec4 nativeValue34=fract((r7).yyzw);r7.yzw=nativeValue34.yzw;
vec4 nativeValue35=((r6).xyxx)*((r7).yzyy);r6.xy=nativeValue35.xy;
vec4 nativeValue36=((r6).xyxx)*(uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x00000000u,0x00000000u)));r6.xy=nativeValue36.xy;
vec4 nativeValue37=((r6).yyyy)+((r6).xxxx);r6.x=nativeValue37.x;
vec4 nativeValue38=fma((r7).wwww,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r6).xxxx);r6.x=nativeValue38.x;
vec4 nativeValue39=sourceSat(fma((r8).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r6).xxxx));r6.x=nativeValue39.x;
vec4 nativeValue40=fma((r6).xxxx,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)),uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r6.x=nativeValue40.x;
vec4 nativeValue41=((r0).yyyy)*((r6).xxxx);r6.y=nativeValue41.y;
vec4 nativeValue42=sourceSat(fma((r1).wwww,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)),uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0xbf000000u,0xbf000000u))));r0.y=nativeValue42.y;
vec4 nativeValue43=fma((r0).yyyy,uintBitsToFloat(uvec4(0x3f59999au,0x3f59999au,0x3f59999au,0x3f59999au)),uintBitsToFloat(uvec4(0x3e19999au,0x3e19999au,0x3e19999au,0x3e19999au)));r0.y=nativeValue43.y;
vec4 nativeValue44=((r0).yyyy)*((r0).zzzz);r6.z=nativeValue44.z;
vec4 nativeValue45=fma((r5).xxxx,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),uintBitsToFloat(uvec4(0xc0400000u,0xc0400000u,0xc0400000u,0xc0400000u)));r0.y=nativeValue45.y;
vec4 nativeValue46=((r5).xxxx)*((r5).xxxx);r0.z=nativeValue46.z;
vec4 nativeValue47=fma((r0).yyyy,(r0).zzzz,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue47.y;
vec4 nativeValue48=sourceMax((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r0.y=nativeValue48.y;
vec4 nativeValue49=fma((r0).yyyy,uintBitsToFloat(uvec4(0x3d3851ecu,0x3d3851ecu,0x3d3851ecu,0x3d3851ecu)),uintBitsToFloat(uvec4(0x3ba3d70au,0x3ba3d70au,0x3ba3d70au,0x3ba3d70au)));r0.y=nativeValue49.y;
vec4 nativeValue50=sourceSat(fma((C_cb0[5]).xxxx,uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u))));r0.z=nativeValue50.z;
vec4 nativeValue51=fma((r0).zzzz,uintBitsToFloat(uvec4(0x3f19999au,0x3f19999au,0x3f19999au,0x3f19999au)),uintBitsToFloat(uvec4(0x3ecccccdu,0x3ecccccdu,0x3ecccccdu,0x3ecccccdu)));r0.z=nativeValue51.z;
vec4 nativeValue52=((r0).zzzz)*((r0).yyyy);r0.y=nativeValue52.y;
vec4 nativeValue53=fma((r5).yyyy,uintBitsToFloat(uvec4(0xc53af5e6u,0x406099b7u,0x4482ec2du,0x3e0924afu)),uintBitsToFloat(uvec4(0x43b01cf3u,0xc0d43f55u,0xc53edf14u,0xbf91248du)));r8.xyzw=nativeValue53.xyzw;
vec4 nativeValue54=fma((r5).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x405ddddfu,0x405879bcu,0x4538a24au)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f452285u,0xc46ce538u)));r7.yzw=nativeValue54.yzw;
vec4 nativeValue55=((r7).xxxx)*((r8).wwww);r0.z=nativeValue55.z;
vec4 nativeValue56=fma((r8).xxyz,(r7).xxxx,(r7).yyzw);r7.yzw=nativeValue56.yzw;
vec4 nativeValue57=uintBitsToFloat(uvec4(greaterThanEqual((r5).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3da3d70au,0x3f67ae14u,0x3f800000u))))*0xffffffffu);r8.xyzw=nativeValue57.xyzw;
vec4 nativeValue58=uintBitsToFloat((floatBitsToUint((r8).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r8.xyzw=nativeValue58.xyzw;
vec4 nativeValue59=((r8).yzwy)+((r8).xyzx);r8.xyz=nativeValue59.xyz;
vec4 nativeValue60=((r8).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r8.xyz=nativeValue60.xyz;
vec4 nativeValue61=((r8).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r8.xyz=nativeValue61.xyz;
vec4 nativeValue62=fract((r8).xyzx);r8.xyz=nativeValue62.xyz;
vec4 nativeValue63=((r7).yyzw)*((r8).xxyz);r7.yzw=nativeValue63.yzw;
vec4 nativeValue64=((r7).yyzy)+((r7).yyzy);r7.yz=nativeValue64.yz;
vec4 nativeValue65=((r7).zzzz)+((r7).yyyy);r7.y=nativeValue65.y;
vec4 nativeValue66=sourceSat(fma((r7).wwww,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r7).yyyy));r7.y=nativeValue66.y;
vec4 nativeValue67=fma((r7).yyyy,uintBitsToFloat(uvec4(0x3f666666u,0x3f666666u,0x3f666666u,0x3f666666u)),uintBitsToFloat(uvec4(0x3dcccccdu,0x3dcccccdu,0x3dcccccdu,0x3dcccccdu)));r7.y=nativeValue67.y;
vec4 nativeValue68=((r0).yyyy)*((r7).yyyy);r6.w=nativeValue68.w;
vec4 nativeValue69=fma((r5).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x4610ad09u,0x41da2e8cu,0x46cbfe38u)),uintBitsToFloat(uvec4(0x00000000u,0xc6d280e3u,0x00000000u,0xc603a7b4u)));r8.xyzw=nativeValue69.xyzw;
vec4 nativeValue70=fma((r8).xxyx,(r7).xxxx,(r8).zzwz);r7.yz=nativeValue70.yz;
vec4 nativeValue71=uintBitsToFloat(uvec4(greaterThanEqual((r5).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3d163023u,0x3f70a3d7u,0x3f800000u))))*0xffffffffu);r8.xyzw=nativeValue71.xyzw;
vec4 nativeValue72=uintBitsToFloat((floatBitsToUint((r8).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r8.xyzw=nativeValue72.xyzw;
vec4 nativeValue73=((r8).yzwy)+((r8).xyzx);r8.xyz=nativeValue73.xyz;
vec4 nativeValue74=((r8).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r8.xyz=nativeValue74.xyz;
vec4 nativeValue75=((r8).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r8.xyz=nativeValue75.xyz;
vec4 nativeValue76=fract((r8).xyzx);r8.xyz=nativeValue76.xyz;
vec4 nativeValue77=((r7).yyzy)*((r8).xxzx);r8.xz=nativeValue77.xz;
vec4 nativeValue78=((r8).xxyx)+((r8).xxyx);r7.yz=nativeValue78.yz;
vec4 nativeValue79=((r7).zzzz)+((r7).yyyy);r0.y=nativeValue79.y;
vec4 nativeValue80=sourceSat(fma((r8).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r0).yyyy));r0.y=nativeValue80.y;
vec4 nativeValue81=sourceSat((C_cb0[3]).xxxx);r7.y=nativeValue81.y;
vec4 nativeValue82=((r0).yyyy)*((r7).yyyy);r8.x=nativeValue82.x;
vec4 nativeValue83=fma((r5).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x411ecaa0u,0xc04504c9u,0xc26e2b85u)),uintBitsToFloat(uvec4(0x00000000u,0x4009acc1u,0x409c3d3au,0x4315aff1u)));r7.yzw=nativeValue83.yzw;
vec4 nativeValue84=fma((r5).yyyy,uintBitsToFloat(uvec4(0xc09a60dfu,0xc01eae3eu,0xc2f192b2u,0x00000000u)),uintBitsToFloat(uvec4(0x3f800000u,0x3ecaa1b6u,0x41fd224du,0x00000000u)));r9.xyz=nativeValue84.xyz;
vec4 nativeValue85=fma((r7).yzwy,(r7).xxxx,(r9).xyzx);r7.xyz=nativeValue85.xyz;
vec4 nativeValue86=uintBitsToFloat(uvec4(greaterThanEqual((r5).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3ea66666u,0x3f2ccccdu,0x3f800000u))))*0xffffffffu);r9.xyzw=nativeValue86.xyzw;
vec4 nativeValue87=uintBitsToFloat((floatBitsToUint((r9).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r9.xyzw=nativeValue87.xyzw;
vec4 nativeValue88=((r9).yzwy)+((r9).xyzx);r9.xyz=nativeValue88.xyz;
vec4 nativeValue89=((r9).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r9.xyz=nativeValue89.xyz;
vec4 nativeValue90=((r9).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r9.xyz=nativeValue90.xyz;
vec4 nativeValue91=fract((r9).xyzx);r9.xyz=nativeValue91.xyz;
vec4 nativeValue92=((r7).xyzx)*((r9).xyzx);r7.xyz=nativeValue92.xyz;
vec4 nativeValue93=((r7).xyxx)*(uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x00000000u,0x00000000u)));r7.xy=nativeValue93.xy;
vec4 nativeValue94=((r7).yyyy)+((r7).xxxx);r0.y=nativeValue94.y;
vec4 nativeValue95=fma((r7).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r0).yyyy);r0.y=nativeValue95.y;
vec4 nativeValue96=sourceSat(fma((r9).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r0).yyyy));r0.y=nativeValue96.y;
vec4 nativeValue97=fma((r0).yyyy,uintBitsToFloat(uvec4(0x41200000u,0x41200000u,0x41200000u,0x41200000u)),uintBitsToFloat(uvec4(0x41200000u,0x41200000u,0x41200000u,0x41200000u)));r8.y=nativeValue97.y;
vec4 nativeValue98=sourceSat(fma((r5).yyyy,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r0).zzzz));r0.y=nativeValue98.y;
vec4 nativeValue99=fma((r0).yyyy,uintBitsToFloat(uvec4(0x3d801366u,0x3c8cb07cu,0xbe7a0cf2u,0x00000000u)),uintBitsToFloat(uvec4(0x3e03c0c2u,0x3dd1a438u,0x3f26c41eu,0x00000000u)));r7.xyz=nativeValue99.xyz;
vec4 nativeValue100=uintBitsToFloat(uvec4(0x3eb33333u,0x3eb33333u,0x3eb33333u,0x3eb33333u));r5.z=nativeValue100.z;
vec4 nativeValue101=(C_cb0[5]).wwww;r5.w=nativeValue101.w;
uint nativeUavAddress102=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress102<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress102]=(r5).zzxw;
vec4 nativeValue103=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r9.xyzw=nativeValue103.xyzw;
uint nativeUavAddress104=(floatBitsToUint((r9).xxxx)).x;
if(nativeUavAddress104<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress104]=(r1).xyzw;
uint nativeUavAddress105=(floatBitsToUint((r9).yyyy)).x;
if(nativeUavAddress105<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress105]=(r3).xyzw;
vec4 nativeValue106=(r4).xxxx;r7.w=nativeValue106.w;
uint nativeUavAddress107=(floatBitsToUint((r9).zzzz)).x;
if(nativeUavAddress107<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress107]=(r7).xyzw;
vec4 nativeValue108=(r5).xwxx;r4.xy=nativeValue108.xy;
uint nativeUavAddress109=(floatBitsToUint((r9).wwww)).x;
if(nativeUavAddress109<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress109]=(r4).xyzw;
vec4 nativeValue110=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000005u,0x00000006u,0x00000007u)))));r0.yzw=nativeValue110.yzw;
vec4 nativeValue111=(r4).xxxx;r6.x=nativeValue111.x;
uint nativeUavAddress112=(floatBitsToUint((r0).yyyy)).x;
if(nativeUavAddress112<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress112]=(r6).xyzw;
vec4 nativeValue113=(r2).zzzw;r8.zw=nativeValue113.zw;
uint nativeUavAddress114=(floatBitsToUint((r0).zzzz)).x;
if(nativeUavAddress114<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress114]=(r8).xyzw;
vec4 nativeValue115=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.zw=nativeValue115.zw;
uint nativeUavAddress116=(floatBitsToUint((r0).wwww)).x;
if(nativeUavAddress116<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress116]=(r2).xyzw;
}
return;
}

void main(){d2SourceCompute();}
