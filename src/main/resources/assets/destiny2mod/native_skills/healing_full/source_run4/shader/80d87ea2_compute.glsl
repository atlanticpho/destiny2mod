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
vec4 nativeValue11=sourceLoad_t0(floatBitsToUint((r2).wwww)).zxyw;r2.yz=nativeValue11.yz;
vec4 nativeValue12=sourceSat((r5).yyzw);r0.yzw=nativeValue12.yzw;
vec4 nativeValue13=fma((r0).yywy,uintBitsToFloat(uvec4(0x3f36908au,0xbfac2353u,0xbe7286b6u,0x00000000u)),uintBitsToFloat(uvec4(0xbebc93eau,0x3f800000u,0x3fbca1b6u,0x00000000u)));r6.xyz=nativeValue13.xyz;
vec4 nativeValue14=((r0).ywyy)*((r0).ywyy);r7.xy=nativeValue14.xy;
vec4 nativeValue15=sourceSat(fma((r6).xxxx,(r7).xxxx,(r6).yyyy));r6.x=nativeValue15.x;
vec4 nativeValue16=fma((r6).xxxx,uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)),uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)));r6.x=nativeValue16.x;
vec4 nativeValue17=sourceSat(((r1).wwww)+(uintBitsToFloat(uvec4(0xc0000000u,0xc0000000u,0xc0000000u,0xc0000000u))));r6.y=nativeValue17.y;
vec4 nativeValue18=fma((r6).yyyy,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)),uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r6.y=nativeValue18.y;
vec4 nativeValue19=((r6).yyyy)*((r6).xxxx);r8.z=nativeValue19.z;
vec4 nativeValue20=fma((r0).wyyy,uintBitsToFloat(uvec4(0xc00f286bu,0x48f0f0f1u,0x48f0f0f1u,0x00000000u)),uintBitsToFloat(uvec4(0x3f800000u,0xc81f054cu,0xc89f055cu,0x3f000000u)));r9.xyzw=nativeValue20.xyzw;
vec4 nativeValue21=sourceSat(fma((r6).zzzz,(r7).yyyy,(r9).xxxx));r0.w=nativeValue21.w;
vec4 nativeValue22=fma((r0).wwww,uintBitsToFloat(uvec4(0x3c1374bcu,0x3c1374bcu,0x3c1374bcu,0x3c1374bcu)),uintBitsToFloat(uvec4(0x3a83126fu,0x3a83126fu,0x3a83126fu,0x3a83126fu)));r0.w=nativeValue22.w;
vec4 nativeValue23=sourceSat(fma((C_cb0[3]).wwww,uintBitsToFloat(uvec4(0x3e12491bu,0x3e12491bu,0x3e12491bu,0x3e12491bu)),uintBitsToFloat(uvec4(0xbedb6da8u,0xbedb6da8u,0xbedb6da8u,0xbedb6da8u))));r6.x=nativeValue23.x;
vec4 nativeValue24=fma((r6).xxxx,uintBitsToFloat(uvec4(0x3f19999au,0x3f19999au,0x3f19999au,0x3f19999au)),uintBitsToFloat(uvec4(0x3ecccccdu,0x3ecccccdu,0x3ecccccdu,0x3ecccccdu)));r6.x=nativeValue24.x;
vec4 nativeValue25=((r0).wwww)*((r6).xxxx);r0.w=nativeValue25.w;
vec4 nativeValue26=sourceSat((r3).wwww);r6.x=nativeValue26.x;
vec4 nativeValue27=fma((r6).xxxx,uintBitsToFloat(uvec4(0xc54dab43u,0x3f032b02u,0x00000000u,0xbfd34a0au)),uintBitsToFloat(uvec4(0x43d12a4bu,0xbb916ca4u,0x00000000u,0x3f9245f6u)));r7.xyzw=nativeValue27.xyzw;
vec4 nativeValue28=((r6).xxxx)*((r6).xxxx);r6.y=nativeValue28.y;
vec4 nativeValue29=fma((r7).xxxy,(r6).yyyy,(r7).zzzw);r6.zw=nativeValue29.zw;
vec4 nativeValue30=uintBitsToFloat(uvec4(greaterThanEqual((r6).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x3db17e78u,0x3f800000u,0x00000000u))))*0xffffffffu);r7.xyz=nativeValue30.xyz;
vec4 nativeValue31=uintBitsToFloat((floatBitsToUint((r7).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r7.xyz=nativeValue31.xyz;
vec4 nativeValue32=((r7).yzyy)+((r7).xyxx);r7.xy=nativeValue32.xy;
vec4 nativeValue33=((r7).xyxx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x00000000u,0x00000000u)));r7.xy=nativeValue33.xy;
vec4 nativeValue34=((r7).xyxx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x00000000u,0x00000000u)));r7.xy=nativeValue34.xy;
vec4 nativeValue35=fract((r7).xyxx);r7.xy=nativeValue35.xy;
vec4 nativeValue36=((r6).zzzw)*((r7).xxxy);r6.zw=nativeValue36.zw;
vec4 nativeValue37=((r6).zzzw)+((r6).zzzw);r6.zw=nativeValue37.zw;
vec4 nativeValue38=sourceSat(((r6).wwww)+((r6).zzzz));r6.z=nativeValue38.z;
vec4 nativeValue39=fma((r6).zzzz,uintBitsToFloat(uvec4(0x3f7fbe77u,0x3f7fbe77u,0x3f7fbe77u,0x3f7fbe77u)),uintBitsToFloat(uvec4(0x3a83126fu,0x3a83126fu,0x3a83126fu,0x3a83126fu)));r6.z=nativeValue39.z;
vec4 nativeValue40=((r0).wwww)*((r6).zzzz);r8.w=nativeValue40.w;
vec4 nativeValue41=sourceSat((r2).yyyy);r0.w=nativeValue41.w;
vec4 nativeValue42=fma((r0).wwww,uintBitsToFloat(uvec4(0x3f490bd8u,0x00000000u,0x00000000u,0x40b89d8cu)),uintBitsToFloat(uvec4(0xbdf16c1eu,0x00000000u,0x00000000u,0xc0989d8cu)));r7.xyzw=nativeValue42.xyzw;
vec4 nativeValue43=((r0).wwww)*((r0).wwww);r6.z=nativeValue43.z;
vec4 nativeValue44=fma((r7).xxxy,(r6).zzzz,(r7).zzzw);r6.zw=nativeValue44.zw;
vec4 nativeValue45=uintBitsToFloat(uvec4(greaterThanEqual((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x3f69d031u,0x3f800000u,0x00000000u))))*0xffffffffu);r7.xyz=nativeValue45.xyz;
vec4 nativeValue46=uintBitsToFloat((floatBitsToUint((r7).xyxz))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x3f800000u)))));r7.xyw=nativeValue46.xyw;
vec4 nativeValue47=((r7).ywwy)+((r7).xywx);r7.xyz=nativeValue47.xyz;
vec4 nativeValue48=((r7).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r7.xyz=nativeValue48.xyz;
vec4 nativeValue49=((r7).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r7.xyz=nativeValue49.xyz;
vec4 nativeValue50=fract((r7).xyzx);r7.xyz=nativeValue50.xyz;
vec4 nativeValue51=((r6).zzzw)*((r7).xxxy);r6.zw=nativeValue51.zw;
vec4 nativeValue52=((r6).zzzw)*(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x40000000u,0x40000000u)));r6.zw=nativeValue52.zw;
vec4 nativeValue53=((r6).wwww)+((r6).zzzz);r0.w=nativeValue53.w;
vec4 nativeValue54=fma((r7).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r0).wwww);r0.w=nativeValue54.w;
vec4 nativeValue55=sourceSat(fma((r7).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r0).wwww));r0.w=nativeValue55.w;
vec4 nativeValue56=fma((r0).wwww,uintBitsToFloat(uvec4(0x42200000u,0x42200000u,0x42200000u,0x42200000u)),uintBitsToFloat(uvec4(0x41200000u,0x41200000u,0x41200000u,0x41200000u)));r0.w=nativeValue56.w;
vec4 nativeValue57=fma((r6).xxxx,uintBitsToFloat(uvec4(0xc612b280u,0xbf8e32e4u,0x3f2f7b18u,0x00000000u)),uintBitsToFloat(uvec4(0x4452461au,0xbf17fe19u,0x3ece3971u,0x00000000u)));r7.xyz=nativeValue57.xyz;
vec4 nativeValue58=fma((r6).xxxx,uintBitsToFloat(uvec4(0x00000000u,0xbec3d252u,0xc039b160u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0x3f833dd9u,0x3fe816e8u,0x00000000u)));r10.xyz=nativeValue58.xyz;
vec4 nativeValue59=fma((r7).xyzx,(r6).yyyy,(r10).xyzx);r7.xyz=nativeValue59.xyz;
vec4 nativeValue60=uintBitsToFloat(uvec4(greaterThanEqual((r6).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x3d75c28fu,0x3f05f927u,0x3f800000u))))*0xffffffffu);r10.xyzw=nativeValue60.xyzw;
vec4 nativeValue61=uintBitsToFloat((floatBitsToUint((r10).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r10.xyzw=nativeValue61.xyzw;
vec4 nativeValue62=((r10).yzwy)+((r10).xyzx);r10.xyz=nativeValue62.xyz;
vec4 nativeValue63=((r10).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r10.xyz=nativeValue63.xyz;
vec4 nativeValue64=((r10).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r10.xyz=nativeValue64.xyz;
vec4 nativeValue65=fract((r10).xyzx);r10.xyz=nativeValue65.xyz;
vec4 nativeValue66=((r7).xyzx)*((r10).xyzx);r7.xyz=nativeValue66.xyz;
vec4 nativeValue67=((r7).xxxy)+((r7).xxxy);r6.zw=nativeValue67.zw;
vec4 nativeValue68=((r6).wwww)+((r6).zzzz);r6.z=nativeValue68.z;
vec4 nativeValue69=sourceSat(fma((r7).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r6).zzzz));r6.z=nativeValue69.z;
vec4 nativeValue70=((r0).wwww)*((r6).zzzz);r7.x=nativeValue70.x;
vec4 nativeValue71=uintBitsToFloat(uvec4(greaterThanEqual((r0).yyyy,uintBitsToFloat(uvec4(0x3ea8f5a1u,0x3ea8f5c3u,0x3f28f5c3u,0x00000000u))))*0xffffffffu);r10.xyz=nativeValue71.xyz;
vec4 nativeValue72=uintBitsToFloat((floatBitsToUint((r10).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r10.xyz=nativeValue72.xyz;
vec4 nativeValue73=uintBitsToFloat(uvec4(greaterThanEqual((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f28f5d3u,0x3f800000u))))*0xffffffffu);r6.zw=nativeValue73.zw;
vec4 nativeValue74=uintBitsToFloat((floatBitsToUint((r6).zwzz))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x00000000u)))));r11.xy=nativeValue74.xy;
vec4 nativeValue75=((r10).yzyy)+((r10).xyxx);r10.xy=nativeValue75.xy;
vec4 nativeValue76=((r10).xyxx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x00000000u,0x00000000u)));r10.xy=nativeValue76.xy;
vec4 nativeValue77=((r10).xyxx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x00000000u,0x00000000u)));r10.xy=nativeValue77.xy;
vec4 nativeValue78=fract((r10).xyxx);r10.xy=nativeValue78.xy;
vec4 nativeValue79=((r9).ywyy)*((r10).xyxx);r9.xy=nativeValue79.xy;
vec4 nativeValue80=((r11).yyyy)+((r11).xyxx);r10.xy=nativeValue80.xy;
vec4 nativeValue81=((r10).xyxx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x00000000u,0x00000000u)));r10.xy=nativeValue81.xy;
vec4 nativeValue82=((r10).xyxx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x00000000u,0x00000000u)));r10.xy=nativeValue82.xy;
vec4 nativeValue83=fract((r10).xyxx);r10.xy=nativeValue83.xy;
vec4 nativeValue84=((r10).xxxx)+((r10).xxxx);r0.w=nativeValue84.w;
vec4 nativeValue85=uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u));r6.w=nativeValue85.w;
vec4 nativeValue86=((r9).xyxx)*((r6).wwww);r9.xy=nativeValue86.xy;
vec4 nativeValue87=((r9).yyyy)+((r9).xxxx);r6.w=nativeValue87.w;
vec4 nativeValue88=fma((r9).zzzz,(r10).zzzz,(r6).wwww);r6.w=nativeValue88.w;
vec4 nativeValue89=fma((r10).yyyy,uintBitsToFloat(uvec4(0x40800000u,0x40800000u,0x40800000u,0x40800000u)),(r0).wwww);r0.w=nativeValue89.w;
vec4 nativeValue90=((r11).yyyy)+((r0).wwww);r0.w=nativeValue90.w;
vec4 nativeValue91=sourceSat(mix((r6).wwww,(r0).wwww,notEqual(floatBitsToUint((r6).zzzz),uvec4(0u))));r0.w=nativeValue91.w;
vec4 nativeValue92=((r0).wwww)+(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x80000000u,0xbf000000u)));r6.zw=nativeValue92.zw;
vec4 nativeValue93=sourceSat(((r6).zzzw)+((r6).zzzw));r6.zw=nativeValue93.zw;
vec4 nativeValue94=((r6).zwzw)*(uintBitsToFloat(uvec4(0x3f0c59c9u,0xbf1dbf16u,0x3e244285u,0xbd88a0d3u)));r9.xyzw=nativeValue94.xyzw;
vec4 nativeValue95=((r6).zzzw)*(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0xbf09ea57u,0x3f09ea57u)));r6.zw=nativeValue95.zw;
vec4 nativeValue96=vec4(dot((uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x00000000u))).xy,((r9).xyxx).xy));r10.x=nativeValue96.x;
vec4 nativeValue97=vec4(dot((uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x00000000u))).xy,((r9).zwzz).xy));r10.y=nativeValue97.y;
vec4 nativeValue98=vec4(dot((uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x00000000u))).xy,((r6).zwzz).xy));r10.z=nativeValue98.z;
vec4 nativeValue99=((r10).xyzx)+(uintBitsToFloat(uvec4(0x3ee74c6eu,0x3eda2403u,0x3f800000u,0x00000000u)));r9.xyz=nativeValue99.xyz;
vec4 nativeValue100=fma((r6).xxxx,uintBitsToFloat(uvec4(0x403e5ceau,0xc104d3dbu,0x00000000u,0xc115d190u)),uintBitsToFloat(uvec4(0xbf9c18f8u,0x41891349u,0x00000000u,0x3fc3f6cbu)));r10.xyzw=nativeValue100.xyzw;
vec4 nativeValue101=fma((r10).xxyx,(r6).yyyy,(r10).zzwz);r6.yz=nativeValue101.yz;
vec4 nativeValue102=uintBitsToFloat(uvec4(greaterThanEqual((r6).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x3ed1eb85u,0x3f800000u,0x00000000u))))*0xffffffffu);r10.xyz=nativeValue102.xyz;
vec4 nativeValue103=uintBitsToFloat((floatBitsToUint((r10).xyxz))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x3f800000u)))));r10.xyw=nativeValue103.xyw;
vec4 nativeValue104=((r10).ywwy)+((r10).xywx);r10.xyz=nativeValue104.xyz;
vec4 nativeValue105=((r10).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r10.xyz=nativeValue105.xyz;
vec4 nativeValue106=((r10).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r10.xyz=nativeValue106.xyz;
vec4 nativeValue107=fract((r10).xyzx);r10.xyz=nativeValue107.xyz;
vec4 nativeValue108=((r6).yzyy)*((r10).xyxx);r6.xy=nativeValue108.xy;
vec4 nativeValue109=((r6).xyxx)*(uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x00000000u,0x00000000u)));r6.xy=nativeValue109.xy;
vec4 nativeValue110=((r6).yyyy)+((r6).xxxx);r0.w=nativeValue110.w;
vec4 nativeValue111=fma((r10).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r0).wwww);r0.w=nativeValue111.w;
vec4 nativeValue112=sourceSat(fma((r10).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r0).wwww));r0.w=nativeValue112.w;
vec4 nativeValue113=(-((r9).xyzx))+(uintBitsToFloat(uvec4(0x3dfa2403u,0x3ebb8583u,0x3f800000u,0x00000000u)));r6.xyz=nativeValue113.xyz;
vec4 nativeValue114=fma((r0).wwww,(r6).xyzx,(r9).xyzx);r6.xyz=nativeValue114.xyz;
vec4 nativeValue115=uintBitsToFloat((floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx))<<(floatBitsToUint(uintBitsToFloat(uvec4(0x00000003u,0x00000003u,0x00000003u,0x00000003u)))&uvec4(31u)));r0.w=nativeValue115.w;
vec4 nativeValue116=uintBitsToFloat((floatBitsToUint((r0).wwww))+(floatBitsToUint((r0).xxxx)));r0.x=nativeValue116.x;
vec4 nativeValue117=uintBitsToFloat(uvec4(0x3f800000u,0x3f000000u,0x00000000u,0x00000000u));r9.xy=nativeValue117.xy;
vec4 nativeValue118=(r0).yyyy;r9.z=nativeValue118.z;
vec4 nativeValue119=(C_cb0[4]).zzzz;r9.w=nativeValue119.w;
uint nativeUavAddress120=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress120<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress120]=(r9).xyzw;
vec4 nativeValue121=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r10.xyzw=nativeValue121.xyzw;
uint nativeUavAddress122=(floatBitsToUint((r10).xxxx)).x;
if(nativeUavAddress122<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress122]=(r1).xyzw;
uint nativeUavAddress123=(floatBitsToUint((r10).yyyy)).x;
if(nativeUavAddress123<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress123]=(r3).xyzw;
vec4 nativeValue124=(r4).xxxx;r6.w=nativeValue124.w;
uint nativeUavAddress125=(floatBitsToUint((r10).zzzz)).x;
if(nativeUavAddress125<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress125]=(r6).xyzw;
vec4 nativeValue126=(r9).zwzz;r4.xy=nativeValue126.xy;
uint nativeUavAddress127=(floatBitsToUint((r10).wwww)).x;
if(nativeUavAddress127<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress127]=(r4).xyzw;
vec4 nativeValue128=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000005u,0x00000006u,0x00000007u,0x00000000u)))));r1.xyz=nativeValue128.xyz;
vec4 nativeValue129=fma((r0).yzyy,uintBitsToFloat(uvec4(0x3f800000u,0x3f0ccccdu,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0x3e4ccccdu,0x00000000u,0x00000000u)));r8.xy=nativeValue129.xy;
uint nativeUavAddress130=(floatBitsToUint((r1).xxxx)).x;
if(nativeUavAddress130<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress130]=(r8).xyzw;
vec4 nativeValue131=(r5).xxyz;r7.yzw=nativeValue131.yzw;
uint nativeUavAddress132=(floatBitsToUint((r1).yyyy)).x;
if(nativeUavAddress132<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress132]=(r7).xyzw;
vec4 nativeValue133=(r5).wwww;r2.x=nativeValue133.x;
vec4 nativeValue134=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.w=nativeValue134.w;
uint nativeUavAddress135=(floatBitsToUint((r1).zzzz)).x;
if(nativeUavAddress135<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress135]=(r2).xyzw;
}
return;
}

void main(){d2SourceCompute();}
