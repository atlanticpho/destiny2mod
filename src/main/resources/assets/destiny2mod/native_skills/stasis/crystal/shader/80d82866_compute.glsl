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
vec4 r0,r1,r2,r3,r4,r5,r6,r7,r8,r9,r10;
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
vec4 nativeValue9=sourceLoad_t0(floatBitsToUint((r2).yyyy)).xyzw;r4.xyzw=nativeValue9.xyzw;
vec4 nativeValue10=sourceLoad_t0(floatBitsToUint((r2).zzzz)).xyzw;r0.yzw=nativeValue10.yzw;
vec4 nativeValue11=sourceLoad_t0(floatBitsToUint((r2).wwww)).zxyw;r2.yz=nativeValue11.yz;
vec4 nativeValue12=sourceSat((r0).zwzz);r5.xy=nativeValue12.xy;
vec4 nativeValue13=fma((r5).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f36908au,0xbfac2353u)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0xbebc93eau,0x3f800000u)));r5.zw=nativeValue13.zw;
vec4 nativeValue14=((r5).xxxx)*((r5).xxxx);r6.x=nativeValue14.x;
vec4 nativeValue15=sourceSat(fma((r5).zzzz,(r6).xxxx,(r5).wwww));r5.z=nativeValue15.z;
vec4 nativeValue16=fma((r5).zzzz,uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)),uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)));r5.z=nativeValue16.z;
vec4 nativeValue17=sourceSat(((r3).wwww)+(uintBitsToFloat(uvec4(0xc0000000u,0xc0000000u,0xc0000000u,0xc0000000u))));r5.w=nativeValue17.w;
vec4 nativeValue18=fma((r5).wwww,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)),uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r5.w=nativeValue18.w;
vec4 nativeValue19=((r5).wwww)*((r5).zzzz);r7.w=nativeValue19.w;
vec4 nativeValue20=sourceSat((r2).yyyy);r5.z=nativeValue20.z;
vec4 nativeValue21=fma((r5).zzzz,uintBitsToFloat(uvec4(0x00000000u,0xbe7286b6u,0xc00f286bu,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0x3fbca1b6u,0x3f800000u,0x00000000u)));r6.yz=nativeValue21.yz;
vec4 nativeValue22=((r5).zzzz)*((r5).zzzz);r5.z=nativeValue22.z;
vec4 nativeValue23=sourceSat(fma((r6).yyyy,(r5).zzzz,(r6).zzzz));r5.z=nativeValue23.z;
vec4 nativeValue24=fma((r5).zzzz,uintBitsToFloat(uvec4(0x3c1374bcu,0x3c1374bcu,0x3c1374bcu,0x3c1374bcu)),uintBitsToFloat(uvec4(0x3a83126fu,0x3a83126fu,0x3a83126fu,0x3a83126fu)));r5.z=nativeValue24.z;
vec4 nativeValue25=sourceSat(fma((C_cb0[4]).wwww,uintBitsToFloat(uvec4(0x3e12491bu,0x3e12491bu,0x3e12491bu,0x3e12491bu)),uintBitsToFloat(uvec4(0xbedb6da8u,0xbedb6da8u,0xbedb6da8u,0xbedb6da8u))));r5.w=nativeValue25.w;
vec4 nativeValue26=fma((r5).wwww,uintBitsToFloat(uvec4(0x3f19999au,0x3f19999au,0x3f19999au,0x3f19999au)),uintBitsToFloat(uvec4(0x3ecccccdu,0x3ecccccdu,0x3ecccccdu,0x3ecccccdu)));r5.w=nativeValue26.w;
vec4 nativeValue27=((r5).wwww)*((r5).zzzz);r5.z=nativeValue27.z;
vec4 nativeValue28=sourceSat((r4).xxxx);r5.w=nativeValue28.w;
vec4 nativeValue29=fma((r5).wwww,uintBitsToFloat(uvec4(0xc54dab43u,0x3f032b02u,0x00000000u,0xbfd34a0au)),uintBitsToFloat(uvec4(0x43d12a4bu,0xbb916ca4u,0x00000000u,0x3f9245f6u)));r8.xyzw=nativeValue29.xyzw;
vec4 nativeValue30=((r5).wwww)*((r5).wwww);r6.y=nativeValue30.y;
vec4 nativeValue31=fma((r8).xxxy,(r6).yyyy,(r8).zzzw);r6.zw=nativeValue31.zw;
vec4 nativeValue32=uintBitsToFloat(uvec4(greaterThanEqual((r5).wwww,uintBitsToFloat(uvec4(0x00000000u,0x3db17e78u,0x3f800000u,0x00000000u))))*0xffffffffu);r8.xyz=nativeValue32.xyz;
vec4 nativeValue33=uintBitsToFloat((floatBitsToUint((r8).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r8.xyz=nativeValue33.xyz;
vec4 nativeValue34=((r8).yzyy)+((r8).xyxx);r8.xy=nativeValue34.xy;
vec4 nativeValue35=((r8).xyxx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x00000000u,0x00000000u)));r8.xy=nativeValue35.xy;
vec4 nativeValue36=((r8).xyxx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x00000000u,0x00000000u)));r8.xy=nativeValue36.xy;
vec4 nativeValue37=fract((r8).xyxx);r8.xy=nativeValue37.xy;
vec4 nativeValue38=((r6).zzzw)*((r8).xxxy);r6.zw=nativeValue38.zw;
vec4 nativeValue39=((r6).zzzw)+((r6).zzzw);r6.zw=nativeValue39.zw;
vec4 nativeValue40=sourceSat(((r6).wwww)+((r6).zzzz));r6.z=nativeValue40.z;
vec4 nativeValue41=fma((r6).zzzz,uintBitsToFloat(uvec4(0x3f7fbe77u,0x3f7fbe77u,0x3f7fbe77u,0x3f7fbe77u)),uintBitsToFloat(uvec4(0x3a83126fu,0x3a83126fu,0x3a83126fu,0x3a83126fu)));r6.z=nativeValue41.z;
vec4 nativeValue42=((r5).zzzz)*((r6).zzzz);r8.x=nativeValue42.x;
vec4 nativeValue43=fma((r5).xxxx,uintBitsToFloat(uvec4(0x3eab4c1bu,0x00000000u,0x00000000u,0x41affff8u)),uintBitsToFloat(uvec4(0xbde96788u,0x00000000u,0x00000000u,0xc1a7fff8u)));r9.xyzw=nativeValue43.xyzw;
vec4 nativeValue44=fma((r9).xxyx,(r6).xxxx,(r9).zzwz);r6.xz=nativeValue44.xz;
vec4 nativeValue45=uintBitsToFloat(uvec4(greaterThanEqual((r5).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x3f769cfeu,0x3f800000u,0x00000000u))))*0xffffffffu);r9.xyz=nativeValue45.xyz;
vec4 nativeValue46=uintBitsToFloat((floatBitsToUint((r9).xyxz))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x3f800000u)))));r9.xyw=nativeValue46.xyw;
vec4 nativeValue47=((r9).ywwy)+((r9).xywx);r9.xyz=nativeValue47.xyz;
vec4 nativeValue48=((r9).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r9.xyz=nativeValue48.xyz;
vec4 nativeValue49=((r9).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r9.xyz=nativeValue49.xyz;
vec4 nativeValue50=fract((r9).xyzx);r9.xyz=nativeValue50.xyz;
vec4 nativeValue51=((r6).xxzx)*((r9).xxyx);r6.xz=nativeValue51.xz;
vec4 nativeValue52=((r6).xxzx)*(uintBitsToFloat(uvec4(0x40000000u,0x00000000u,0x40000000u,0x00000000u)));r6.xz=nativeValue52.xz;
vec4 nativeValue53=((r6).zzzz)+((r6).xxxx);r5.z=nativeValue53.z;
vec4 nativeValue54=fma((r9).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r5).zzzz);r5.z=nativeValue54.z;
vec4 nativeValue55=sourceSat(fma((r9).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r5).zzzz));r5.z=nativeValue55.z;
vec4 nativeValue56=fma((r5).zzzz,uintBitsToFloat(uvec4(0x42340000u,0x42340000u,0x42340000u,0x42340000u)),uintBitsToFloat(uvec4(0x40a00000u,0x40a00000u,0x40a00000u,0x40a00000u)));r5.z=nativeValue56.z;
vec4 nativeValue57=fma((r5).wwww,uintBitsToFloat(uvec4(0x41d07b87u,0x3f049646u,0x00000000u,0xbf1f65dcu)),uintBitsToFloat(uvec4(0xc168be0au,0xbef877eeu,0x3f800000u,0x3f170b8du)));r9.xyzw=nativeValue57.xyzw;
vec4 nativeValue58=fma((r9).xxyx,(r6).yyyy,(r9).zzwz);r6.xz=nativeValue58.xz;
vec4 nativeValue59=uintBitsToFloat(uvec4(greaterThanEqual((r5).wwww,uintBitsToFloat(uvec4(0x00000000u,0x3eafc958u,0x3f800000u,0x00000000u))))*0xffffffffu);r9.xyz=nativeValue59.xyz;
vec4 nativeValue60=uintBitsToFloat((floatBitsToUint((r9).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r9.xyz=nativeValue60.xyz;
vec4 nativeValue61=((r9).yzyy)+((r9).xyxx);r9.xy=nativeValue61.xy;
vec4 nativeValue62=((r9).xyxx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x00000000u,0x00000000u)));r9.xy=nativeValue62.xy;
vec4 nativeValue63=((r9).xyxx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x00000000u,0x00000000u)));r9.xy=nativeValue63.xy;
vec4 nativeValue64=fract((r9).xyxx);r9.xy=nativeValue64.xy;
vec4 nativeValue65=((r6).xxzx)*((r9).xxyx);r6.xz=nativeValue65.xz;
vec4 nativeValue66=((r6).xxzx)+((r6).xxzx);r6.xz=nativeValue66.xz;
vec4 nativeValue67=sourceSat(((r6).zzzz)+((r6).xxxx));r6.x=nativeValue67.x;
vec4 nativeValue68=((r5).zzzz)*((r6).xxxx);r8.y=nativeValue68.y;
vec4 nativeValue69=fma((r5).xxxx,uintBitsToFloat(uvec4(0x48f0f0f1u,0x00000000u,0x00000000u,0x48f0f0f1u)),uintBitsToFloat(uvec4(0xc81f054cu,0x00000000u,0x3f000000u,0xc89f055cu)));r6.xzw=nativeValue69.xzw;
vec4 nativeValue70=uintBitsToFloat(uvec4(greaterThanEqual((r5).xxxx,uintBitsToFloat(uvec4(0x3ea8f5a1u,0x3ea8f5c3u,0x3f28f5c3u,0x00000000u))))*0xffffffffu);r9.xyz=nativeValue70.xyz;
vec4 nativeValue71=uintBitsToFloat((floatBitsToUint((r9).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r9.xyz=nativeValue71.xyz;
vec4 nativeValue72=uintBitsToFloat(uvec4(greaterThanEqual((r5).xxxx,uintBitsToFloat(uvec4(0x3f28f5d3u,0x3f800000u,0x00000000u,0x00000000u))))*0xffffffffu);r10.xy=nativeValue72.xy;
vec4 nativeValue73=uintBitsToFloat((floatBitsToUint((r10).xxyx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x3f800000u,0x3f800000u,0x00000000u)))));r10.yz=nativeValue73.yz;
vec4 nativeValue74=((r9).yzyy)+((r9).xyxx);r9.xy=nativeValue74.xy;
vec4 nativeValue75=((r9).xyxx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x00000000u,0x00000000u)));r9.xy=nativeValue75.xy;
vec4 nativeValue76=((r9).xyxx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x00000000u,0x00000000u)));r9.xy=nativeValue76.xy;
vec4 nativeValue77=fract((r9).xyxx);r9.xy=nativeValue77.xy;
vec4 nativeValue78=((r6).xxzx)*((r9).xxyx);r6.xz=nativeValue78.xz;
vec4 nativeValue79=((r10).zzzz)+((r10).yzyy);r9.xy=nativeValue79.xy;
vec4 nativeValue80=((r9).xyxx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x00000000u,0x00000000u)));r9.xy=nativeValue80.xy;
vec4 nativeValue81=((r9).xyxx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x00000000u,0x00000000u)));r9.xy=nativeValue81.xy;
vec4 nativeValue82=fract((r9).xyxx);r9.xy=nativeValue82.xy;
vec4 nativeValue83=((r9).xxxx)+((r9).xxxx);r5.z=nativeValue83.z;
vec4 nativeValue84=uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u));r9.x=nativeValue84.x;
vec4 nativeValue85=((r6).xxzx)*((r9).xxxx);r6.xz=nativeValue85.xz;
vec4 nativeValue86=((r6).zzzz)+((r6).xxxx);r6.x=nativeValue86.x;
vec4 nativeValue87=fma((r6).wwww,(r9).zzzz,(r6).xxxx);r6.x=nativeValue87.x;
vec4 nativeValue88=fma((r9).yyyy,uintBitsToFloat(uvec4(0x40800000u,0x40800000u,0x40800000u,0x40800000u)),(r5).zzzz);r5.z=nativeValue88.z;
vec4 nativeValue89=((r10).zzzz)+((r5).zzzz);r5.z=nativeValue89.z;
vec4 nativeValue90=sourceSat(mix((r6).xxxx,(r5).zzzz,notEqual(floatBitsToUint((r10).xxxx),uvec4(0u))));r5.z=nativeValue90.z;
vec4 nativeValue91=((r5).zzzz)+(uintBitsToFloat(uvec4(0x80000000u,0x00000000u,0xbf000000u,0x00000000u)));r6.xz=nativeValue91.xz;
vec4 nativeValue92=sourceSat(((r6).xxzx)+((r6).xxzx));r6.xz=nativeValue92.xz;
vec4 nativeValue93=((r6).xzxz)*(uintBitsToFloat(uvec4(0x3f0c59c9u,0xbf1dbf16u,0x3e244285u,0xbd88a0d3u)));r9.xyzw=nativeValue93.xyzw;
vec4 nativeValue94=((r6).xxzx)*(uintBitsToFloat(uvec4(0xbf09ea57u,0x00000000u,0x3f09ea57u,0x00000000u)));r6.xz=nativeValue94.xz;
vec4 nativeValue95=vec4(dot((uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x00000000u))).xy,((r9).xyxx).xy));r10.x=nativeValue95.x;
vec4 nativeValue96=vec4(dot((uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x00000000u))).xy,((r9).zwzz).xy));r10.y=nativeValue96.y;
vec4 nativeValue97=vec4(dot((uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x00000000u))).xy,((r6).xzxx).xy));r10.z=nativeValue97.z;
vec4 nativeValue98=((r10).xxyz)+(uintBitsToFloat(uvec4(0x3ee74c6eu,0x00000000u,0x3eda2403u,0x3f800000u)));r6.xzw=nativeValue98.xzw;
vec4 nativeValue99=fma((r5).wwww,uintBitsToFloat(uvec4(0x403e5ceau,0xc104d3dbu,0x00000000u,0xc115d190u)),uintBitsToFloat(uvec4(0xbf9c18f8u,0x41891349u,0x00000000u,0x3fc3f6cbu)));r9.xyzw=nativeValue99.xyzw;
vec4 nativeValue100=fma((r9).xyxx,(r6).yyyy,(r9).zwzz);r9.xy=nativeValue100.xy;
vec4 nativeValue101=uintBitsToFloat(uvec4(greaterThanEqual((r5).wwww,uintBitsToFloat(uvec4(0x00000000u,0x3ed1eb85u,0x3f800000u,0x00000000u))))*0xffffffffu);r10.xyz=nativeValue101.xyz;
vec4 nativeValue102=uintBitsToFloat((floatBitsToUint((r10).xyxz))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x3f800000u)))));r10.xyw=nativeValue102.xyw;
vec4 nativeValue103=((r10).ywwy)+((r10).xywx);r10.xyz=nativeValue103.xyz;
vec4 nativeValue104=((r10).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r10.xyz=nativeValue104.xyz;
vec4 nativeValue105=((r10).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r10.xyz=nativeValue105.xyz;
vec4 nativeValue106=fract((r10).xyzx);r10.xyz=nativeValue106.xyz;
vec4 nativeValue107=((r9).xxxy)*((r10).xxxy);r5.zw=nativeValue107.zw;
vec4 nativeValue108=((r5).zzzw)*(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x40000000u,0x40000000u)));r5.zw=nativeValue108.zw;
vec4 nativeValue109=((r5).wwww)+((r5).zzzz);r5.z=nativeValue109.z;
vec4 nativeValue110=fma((r10).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r5).zzzz);r5.z=nativeValue110.z;
vec4 nativeValue111=sourceSat(fma((r10).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r5).zzzz));r5.z=nativeValue111.z;
vec4 nativeValue112=(-((r6).xzwx))+(uintBitsToFloat(uvec4(0x3dfa2403u,0x3ebb8583u,0x3f800000u,0x00000000u)));r9.xyz=nativeValue112.xyz;
vec4 nativeValue113=fma((r5).zzzz,(r9).xyzx,(r6).xzwx);r6.xyz=nativeValue113.xyz;
vec4 nativeValue114=uintBitsToFloat((floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx))<<(floatBitsToUint(uintBitsToFloat(uvec4(0x00000003u,0x00000003u,0x00000003u,0x00000003u)))&uvec4(31u)));r5.z=nativeValue114.z;
vec4 nativeValue115=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint((r5).zzzz)));r0.x=nativeValue115.x;
vec4 nativeValue116=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f800000u,0x3f000000u));r9.zw=nativeValue116.zw;
vec4 nativeValue117=(r5).xxxx;r9.x=nativeValue117.x;
vec4 nativeValue118=(C_cb0[5]).zzzz;r9.y=nativeValue118.y;
uint nativeUavAddress119=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress119<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress119]=(r9).zwxy;
vec4 nativeValue120=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r10.xyzw=nativeValue120.xyzw;
uint nativeUavAddress121=(floatBitsToUint((r10).xxxx)).x;
if(nativeUavAddress121<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress121]=(r1).xyzw;
uint nativeUavAddress122=(floatBitsToUint((r10).yyyy)).x;
if(nativeUavAddress122<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress122]=(r3).xyzw;
vec4 nativeValue123=(r4).xxxx;r6.w=nativeValue123.w;
uint nativeUavAddress124=(floatBitsToUint((r10).zzzz)).x;
if(nativeUavAddress124<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress124]=(r6).xyzw;
vec4 nativeValue125=(r4).yyyz;r9.zw=nativeValue125.zw;
uint nativeUavAddress126=(floatBitsToUint((r10).wwww)).x;
if(nativeUavAddress126<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress126]=(r9).xyzw;
vec4 nativeValue127=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000005u,0x00000006u,0x00000007u,0x00000000u)))));r1.xyz=nativeValue127.xyz;
vec4 nativeValue128=(r4).wwww;r7.x=nativeValue128.x;
vec4 nativeValue129=fma((r5).xxyx,uintBitsToFloat(uvec4(0x00000000u,0x3f800000u,0x3f0ccccdu,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3e4ccccdu,0x00000000u)));r7.yz=nativeValue129.yz;
uint nativeUavAddress130=(floatBitsToUint((r1).xxxx)).x;
if(nativeUavAddress130<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress130]=(r7).xyzw;
vec4 nativeValue131=(r0).yyyz;r8.zw=nativeValue131.zw;
uint nativeUavAddress132=(floatBitsToUint((r1).yyyy)).x;
if(nativeUavAddress132<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress132]=(r8).xyzw;
vec4 nativeValue133=(r0).wwww;r2.x=nativeValue133.x;
vec4 nativeValue134=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.w=nativeValue134.w;
uint nativeUavAddress135=(floatBitsToUint((r1).zzzz)).x;
if(nativeUavAddress135<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress135]=(r2).xyzw;
}
return;
}

void main(){d2SourceCompute();}
