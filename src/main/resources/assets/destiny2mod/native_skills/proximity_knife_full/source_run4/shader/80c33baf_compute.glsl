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
vec4 nativeValue5=uintBitsToFloat((floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx))<<(floatBitsToUint(uintBitsToFloat(uvec4(0x00000002u,0x00000002u,0x00000002u,0x00000002u)))&uvec4(31u)));r0.z=nativeValue5.z;
vec4 nativeValue6=uintBitsToFloat((floatBitsToUint((r0).zzzz))+(floatBitsToUint((r0).yyyy)));r0.y=nativeValue6.y;
vec4 nativeValue7=sourceLoad_t0(floatBitsToUint((r0).yyyy)).xyzw;r1.xyzw=nativeValue7.xyzw;
vec4 nativeValue8=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000001u,0x00000002u,0x00000003u)))));r0.yzw=nativeValue8.yzw;
vec4 nativeValue9=sourceLoad_t0(floatBitsToUint((r0).yyyy)).xyzw;r2.xyzw=nativeValue9.xyzw;
vec4 nativeValue10=sourceLoad_t0(floatBitsToUint((r0).zzzz)).xywz;r3.xyz=nativeValue10.xyz;
vec4 nativeValue11=sourceLoad_t0(floatBitsToUint((r0).wwww)).xyzw;r4.xyz=nativeValue11.xyz;
vec4 nativeValue12=sourceSat((r4).xyxx);r5.xy=nativeValue12.xy;
vec4 nativeValue13=sourceSat((r1).wwww);r0.y=nativeValue13.y;
vec4 nativeValue14=fma((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x41e58c08u,0xbe47ecffu,0x3e0a1123u)),uintBitsToFloat(uvec4(0x00000000u,0xc193298au,0x3f340b9au,0xbfa28451u)));r6.xyzw=nativeValue14.xyzw;
vec4 nativeValue15=((r0).yyyy)*(uintBitsToFloat(uvec4(0x4008a112u,0x4008a112u,0x4008a112u,0x4008a112u)));r0.z=nativeValue15.z;
vec4 nativeValue16=fma((r0).yyyy,uintBitsToFloat(uvec4(0x426fffffu,0x3ef930e0u,0xbf522574u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0x3f7f328bu,0x3ea02a35u,0x00000000u)));r7.xyz=nativeValue16.xyz;
vec4 nativeValue17=((r0).yyyy)*((r0).yyyy);r0.w=nativeValue17.w;
vec4 nativeValue18=fma((r6).xyzx,(r0).wwww,(r7).xyzx);r6.xyz=nativeValue18.xyz;
vec4 nativeValue19=uintBitsToFloat(uvec4(greaterThanEqual((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3c88893bu,0x3ece81aau,0x3f800000u))))*0xffffffffu);r7.xyzw=nativeValue19.xyzw;
vec4 nativeValue20=uintBitsToFloat((floatBitsToUint((r7).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r7.xyzw=nativeValue20.xyzw;
vec4 nativeValue21=((r7).yzwy)+((r7).xyzx);r7.xyz=nativeValue21.xyz;
vec4 nativeValue22=((r7).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r7.xyz=nativeValue22.xyz;
vec4 nativeValue23=((r7).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r7.xyz=nativeValue23.xyz;
vec4 nativeValue24=fract((r7).xyzx);r7.xyz=nativeValue24.xyz;
vec4 nativeValue25=((r6).xyzx)*((r7).xyzx);r6.xyz=nativeValue25.xyz;
vec4 nativeValue26=((r6).xyxx)+((r6).xyxx);r6.xy=nativeValue26.xy;
vec4 nativeValue27=((r6).yyyy)+((r6).xxxx);r3.w=nativeValue27.w;
vec4 nativeValue28=sourceSat(fma((r6).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r3).wwww));r3.w=nativeValue28.w;
vec4 nativeValue29=fma((r3).wwww,uintBitsToFloat(uvec4(0x3e45a1cbu,0x3e45a1cbu,0x3e45a1cbu,0x3e45a1cbu)),uintBitsToFloat(uvec4(0x3e4ccccdu,0x3e4ccccdu,0x3e4ccccdu,0x3e4ccccdu)));r7.z=nativeValue29.z;
vec4 nativeValue30=fma((r1).wwww,uintBitsToFloat(uvec4(0x40a00000u,0x40a00000u,0x40a00000u,0x40a00000u)),uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)));r3.w=nativeValue30.w;
vec4 nativeValue31=roundEven((r3).wwww);r6.x=nativeValue31.x;
vec4 nativeValue32=((r3).wwww)+(-((r6).xxxx));r3.w=nativeValue32.w;
vec4 nativeValue33=fma(abs((r3).wwww),uintBitsToFloat(uvec4(0xc1800000u,0xc1800000u,0xc1800000u,0xc1800000u)),uintBitsToFloat(uvec4(0x41000000u,0x41000000u,0x41000000u,0x41000000u)));r6.x=nativeValue33.x;
vec4 nativeValue34=((r3).wwww)*((r6).xxxx);r3.w=nativeValue34.w;
vec4 nativeValue35=fma(abs((r3).wwww),uintBitsToFloat(uvec4(0x3e666666u,0x3e666666u,0x3e666666u,0x3e666666u)),uintBitsToFloat(uvec4(0x3f466666u,0x3f466666u,0x3f466666u,0x3f466666u)));r6.x=nativeValue35.x;
vec4 nativeValue36=((r3).wwww)*((r6).xxxx);r3.w=nativeValue36.w;
vec4 nativeValue37=sourceSat(fma((r3).wwww,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)),uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u))));r3.w=nativeValue37.w;
vec4 nativeValue38=sourceSat(fma((r6).wwww,(r0).wwww,(r0).zzzz));r0.z=nativeValue38.z;
vec4 nativeValue39=fma((r3).wwww,uintBitsToFloat(uvec4(0x3f4ccccdu,0x00000000u,0x3f800000u,0x00000000u)),uintBitsToFloat(uvec4(0xbf4ccccdu,0x00000000u,0x00000000u,0x00000000u)));r6.xyz=nativeValue39.xyz;
vec4 nativeValue40=fma((r0).zzzz,(r6).xyzx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x00000000u)));r6.xyz=nativeValue40.xyz;
vec4 nativeValue41=fma((r5).yyyy,uintBitsToFloat(uvec4(0x4124462eu,0x3ff7353bu,0xc005e50cu,0x3fedc993u)),uintBitsToFloat(uvec4(0xc048b3e1u,0xc0763869u,0x3f800000u,0x3d6e3f79u)));r8.xyzw=nativeValue41.xyzw;
vec4 nativeValue42=((r5).yyyy)*((r5).yyyy);r0.z=nativeValue42.z;
vec4 nativeValue43=fma((r8).xyxx,(r0).zzzz,(r8).zwzz);r8.xy=nativeValue43.xy;
vec4 nativeValue44=uintBitsToFloat(uvec4(greaterThanEqual((r5).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3ebd70a4u,0x3f800000u,0x00000000u))))*0xffffffffu);r9.xyz=nativeValue44.xyz;
vec4 nativeValue45=uintBitsToFloat((floatBitsToUint((r9).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r9.xyz=nativeValue45.xyz;
vec4 nativeValue46=((r9).yyyz)+((r9).xxxy);r8.zw=nativeValue46.zw;
vec4 nativeValue47=((r8).zzzw)+(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x358637bdu,0x358637bdu)));r8.zw=nativeValue47.zw;
vec4 nativeValue48=((r8).zzzw)*(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f000000u,0x3f000000u)));r8.zw=nativeValue48.zw;
vec4 nativeValue49=fract((r8).zzzw);r8.zw=nativeValue49.zw;
vec4 nativeValue50=((r8).xyxx)*((r8).zwzz);r8.xy=nativeValue50.xy;
vec4 nativeValue51=((r8).xyxx)+((r8).xyxx);r8.xy=nativeValue51.xy;
vec4 nativeValue52=sourceSat(((r8).yyyy)+((r8).xxxx));r0.z=nativeValue52.z;
vec4 nativeValue53=fma((r0).zzzz,uintBitsToFloat(uvec4(0x3b83126eu,0x3b83126eu,0x3b83126eu,0x3b83126eu)),uintBitsToFloat(uvec4(0x3a83126fu,0x3a83126fu,0x3a83126fu,0x3a83126fu)));r0.z=nativeValue53.z;
vec4 nativeValue54=sourceSat(fma((C_cb0[3]).wwww,uintBitsToFloat(uvec4(0x3e12491bu,0x3e12491bu,0x3e12491bu,0x3e12491bu)),uintBitsToFloat(uvec4(0xbedb6da8u,0xbedb6da8u,0xbedb6da8u,0xbedb6da8u))));r3.w=nativeValue54.w;
vec4 nativeValue55=fma((r3).wwww,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)),uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r3.w=nativeValue55.w;
vec4 nativeValue56=((r0).zzzz)*((r3).wwww);r0.z=nativeValue56.z;
vec4 nativeValue57=fma((r0).yyyy,uintBitsToFloat(uvec4(0xc4abbcfdu,0xbfc27525u,0x00000000u,0xbd9ab9f5u)),uintBitsToFloat(uvec4(0x43699062u,0x3f177176u,0x00000000u,0x3f80680au)));r8.xyzw=nativeValue57.xyzw;
vec4 nativeValue58=fma((r8).xyxx,(r0).wwww,(r8).zwzz);r8.xy=nativeValue58.xy;
vec4 nativeValue59=uintBitsToFloat(uvec4(greaterThanEqual((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3de81b22u,0x3f800000u,0x00000000u))))*0xffffffffu);r9.xyz=nativeValue59.xyz;
vec4 nativeValue60=uintBitsToFloat((floatBitsToUint((r9).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r9.xyz=nativeValue60.xyz;
vec4 nativeValue61=((r9).yyyz)+((r9).xxxy);r8.zw=nativeValue61.zw;
vec4 nativeValue62=((r8).zzzw)+(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x358637bdu,0x358637bdu)));r8.zw=nativeValue62.zw;
vec4 nativeValue63=((r8).zzzw)*(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f000000u,0x3f000000u)));r8.zw=nativeValue63.zw;
vec4 nativeValue64=fract((r8).zzzw);r8.zw=nativeValue64.zw;
vec4 nativeValue65=((r8).xyxx)*((r8).zwzz);r8.xy=nativeValue65.xy;
vec4 nativeValue66=((r8).xyxx)+((r8).xyxx);r8.xy=nativeValue66.xy;
vec4 nativeValue67=sourceSat(((r8).yyyy)+((r8).xxxx));r3.w=nativeValue67.w;
vec4 nativeValue68=fma((r3).wwww,uintBitsToFloat(uvec4(0x3f7d70a4u,0x3f7d70a4u,0x3f7d70a4u,0x3f7d70a4u)),uintBitsToFloat(uvec4(0x3c23d70au,0x3c23d70au,0x3c23d70au,0x3c23d70au)));r3.w=nativeValue68.w;
vec4 nativeValue69=((r0).zzzz)*((r3).wwww);r8.x=nativeValue69.x;
vec4 nativeValue70=fma((r0).yyyy,uintBitsToFloat(uvec4(0x426fffffu,0xbfd8f2fau,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0x3fd8f2fau,0x00000000u,0x00000000u)));r9.xy=nativeValue70.xy;
vec4 nativeValue71=uintBitsToFloat(uvec4(greaterThanEqual((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3c88893bu,0x3ed1eb85u,0x3f800000u))))*0xffffffffu);r10.xyzw=nativeValue71.xyzw;
vec4 nativeValue72=uintBitsToFloat((floatBitsToUint((r10).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r10.xyzw=nativeValue72.xyzw;
vec4 nativeValue73=((r10).yzwy)+((r10).xyzx);r10.xyz=nativeValue73.xyz;
vec4 nativeValue74=((r10).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r10.xyz=nativeValue74.xyz;
vec4 nativeValue75=((r10).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r10.xyz=nativeValue75.xyz;
vec4 nativeValue76=fract((r10).xyzx);r10.xyz=nativeValue76.xyz;
vec4 nativeValue77=((r9).xxyx)*((r10).xxzx);r10.xz=nativeValue77.xz;
vec4 nativeValue78=((r10).xyxx)+((r10).xyxx);r9.xy=nativeValue78.xy;
vec4 nativeValue79=((r9).yyyy)+((r9).xxxx);r0.z=nativeValue79.z;
vec4 nativeValue80=fma((r10).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r0).zzzz);r0.z=nativeValue80.z;
vec4 nativeValue81=sourceMin((r0).zzzz,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.z=nativeValue81.z;
vec4 nativeValue82=((r0).zzzz)+((r0).zzzz);r0.z=nativeValue82.z;
vec4 nativeValue83=sourceSat((C_cb0[5]).zzzz);r3.w=nativeValue83.w;
vec4 nativeValue84=fma((r3).wwww,uintBitsToFloat(uvec4(0xc1486182u,0xc1486182u,0xc1486182u,0xc1486182u)),uintBitsToFloat(uvec4(0x41486182u,0x41486182u,0x41486182u,0x41486182u)));r9.x=nativeValue84.x;
vec4 nativeValue85=uintBitsToFloat(uvec4(greaterThanEqual((r3).wwww,uintBitsToFloat(uvec4(0x00000000u,0x3f543298u,0x3f6b8f15u,0x3f800000u))))*0xffffffffu);r10.xyzw=nativeValue85.xyzw;
vec4 nativeValue86=uintBitsToFloat((floatBitsToUint((r10).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r10.xyzw=nativeValue86.xyzw;
vec4 nativeValue87=((r10).yyzw)+((r10).xxyz);r9.yzw=nativeValue87.yzw;
vec4 nativeValue88=((r9).yyzw)+(uintBitsToFloat(uvec4(0x00000000u,0x358637bdu,0x358637bdu,0x358637bdu)));r9.yzw=nativeValue88.yzw;
vec4 nativeValue89=((r9).yyzw)*(uintBitsToFloat(uvec4(0x00000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r9.yzw=nativeValue89.yzw;
vec4 nativeValue90=fract((r9).yyzw);r9.yzw=nativeValue90.yzw;
vec4 nativeValue91=((r9).xxxx)*((r9).wwww);r3.w=nativeValue91.w;
vec4 nativeValue92=((r9).yzyy)+((r9).yzyy);r9.xy=nativeValue92.xy;
vec4 nativeValue93=((r9).yyyy)+((r9).xxxx);r9.x=nativeValue93.x;
vec4 nativeValue94=fma((r3).wwww,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r9).xxxx);r3.w=nativeValue94.w;
vec4 nativeValue95=sourceMin((r3).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r3.w=nativeValue95.w;
vec4 nativeValue96=(-((r3).wwww))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r3.w=nativeValue96.w;
vec4 nativeValue97=((r0).zzzz)*((r3).wwww);r8.y=nativeValue97.y;
vec4 nativeValue98=fma((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x412d2a9fu,0xbe1cdf6au,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0xc117413eu,0x3f9970b5u,0x00000000u)));r9.xyz=nativeValue98.xyz;
vec4 nativeValue99=fma((r0).yyyy,uintBitsToFloat(uvec4(0x42160000u,0x3ef651f4u,0xbffd1b1eu,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0x3f7e6256u,0x3f6e8cacu,0x00000000u)));r10.xyz=nativeValue99.xyz;
vec4 nativeValue100=fma((r9).xyzx,(r0).wwww,(r10).xyzx);r9.xyz=nativeValue100.xyz;
vec4 nativeValue101=uintBitsToFloat(uvec4(greaterThanEqual((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3cda74c1u,0x3efe4b23u,0x3f800000u))))*0xffffffffu);r10.xyzw=nativeValue101.xyzw;
vec4 nativeValue102=uintBitsToFloat((floatBitsToUint((r10).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r10.xyzw=nativeValue102.xyzw;
vec4 nativeValue103=((r10).yyzw)+((r10).xxyz);r0.yzw=nativeValue103.yzw;
vec4 nativeValue104=((r0).yyzw)+(uintBitsToFloat(uvec4(0x00000000u,0x358637bdu,0x358637bdu,0x358637bdu)));r0.yzw=nativeValue104.yzw;
vec4 nativeValue105=((r0).yyzw)*(uintBitsToFloat(uvec4(0x00000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r0.yzw=nativeValue105.yzw;
vec4 nativeValue106=fract((r0).yyzw);r0.yzw=nativeValue106.yzw;
vec4 nativeValue107=((r9).xxyz)*((r0).yyzw);r0.yzw=nativeValue107.yzw;
vec4 nativeValue108=((r0).yyzy)+((r0).yyzy);r0.yz=nativeValue108.yz;
vec4 nativeValue109=((r0).zzzz)+((r0).yyyy);r0.y=nativeValue109.y;
vec4 nativeValue110=sourceSat(fma((r0).wwww,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r0).yyyy));r0.y=nativeValue110.y;
vec4 nativeValue111=fma((r0).yyyy,uintBitsToFloat(uvec4(0x42ee0000u,0x42ee0000u,0x42ee0000u,0x42ee0000u)),uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r8.z=nativeValue111.z;
vec4 nativeValue112=fma((r5).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x409eeef0u,0x3f075819u,0x3db8c869u)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f2a6b1eu,0x3f68e6f3u)));r0.yzw=nativeValue112.yzw;
vec4 nativeValue113=uintBitsToFloat(uvec4(greaterThanEqual((r5).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x3e19999au,0x3f0e81bau,0x3f800000u))))*0xffffffffu);r9.xyzw=nativeValue113.xyzw;
vec4 nativeValue114=uintBitsToFloat((floatBitsToUint((r9).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r9.xyzw=nativeValue114.xyzw;
vec4 nativeValue115=((r9).yzwy)+((r9).xyzx);r9.xyz=nativeValue115.xyz;
vec4 nativeValue116=((r9).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r9.xyz=nativeValue116.xyz;
vec4 nativeValue117=((r9).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r9.xyz=nativeValue117.xyz;
vec4 nativeValue118=fract((r9).xyzx);r9.xyz=nativeValue118.xyz;
vec4 nativeValue119=((r0).yyzw)*((r9).xxyz);r0.yzw=nativeValue119.yzw;
vec4 nativeValue120=((r0).yyzy)*(uintBitsToFloat(uvec4(0x00000000u,0x40000000u,0x40000000u,0x00000000u)));r0.yz=nativeValue120.yz;
vec4 nativeValue121=((r0).zzzz)+((r0).yyyy);r0.y=nativeValue121.y;
vec4 nativeValue122=fma((r0).wwww,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r0).yyyy);r0.y=nativeValue122.y;
vec4 nativeValue123=fma((r9).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r0).yyyy);r0.y=nativeValue123.y;
vec4 nativeValue124=sourceMin((r0).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue124.y;
vec4 nativeValue125=fma((r0).yyyy,uintBitsToFloat(uvec4(0x3f6147aeu,0x3e05de58u,0xbd191ddeu,0x00000000u)),uintBitsToFloat(uvec4(0x3df5c28fu,0x3d90ff97u,0x3d9be1a8u,0x00000000u)));r9.xyz=nativeValue125.xyz;
vec4 nativeValue126=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x0000000au,0x0000000au,0x0000000au,0x0000000au)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).xxxx));r0.x=nativeValue126.x;
vec4 nativeValue127=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3e800000u,0x00000000u));r5.zw=nativeValue127.zw;
uint nativeUavAddress128=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress128<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress128]=(r5).zzwx;
vec4 nativeValue129=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r10.xyzw=nativeValue129.xyzw;
vec4 nativeValue130=uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u));r11.x=nativeValue130.x;
vec4 nativeValue131=(C_cb0[5]).wwww;r11.z=nativeValue131.z;
vec4 nativeValue132=(r5).yyyy;r11.w=nativeValue132.w;
uint nativeUavAddress133=(floatBitsToUint((r10).xxxx)).x;
if(nativeUavAddress133<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress133]=(r11).xxzw;
uint nativeUavAddress134=(floatBitsToUint((r10).yyyy)).x;
if(nativeUavAddress134<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress134]=(r1).xyzw;
uint nativeUavAddress135=(floatBitsToUint((r10).zzzz)).x;
if(nativeUavAddress135<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress135]=(r2).xyzw;
vec4 nativeValue136=(r3).xxxx;r6.w=nativeValue136.w;
uint nativeUavAddress137=(floatBitsToUint((r10).wwww)).x;
if(nativeUavAddress137<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress137]=(r6).xyzw;
vec4 nativeValue138=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000005u,0x00000006u,0x00000007u,0x00000008u)))));r1.xyzw=nativeValue138.xyzw;
vec4 nativeValue139=(r3).yyyy;r9.w=nativeValue139.w;
uint nativeUavAddress140=(floatBitsToUint((r1).xxxx)).x;
if(nativeUavAddress140<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress140]=(r9).xyzw;
vec4 nativeValue141=(r5).wxwy;r2.xyw=nativeValue141.xyw;
vec4 nativeValue142=(C_cb0[5]).wwww;r2.z=nativeValue142.z;
uint nativeUavAddress143=(floatBitsToUint((r1).yyyy)).x;
if(nativeUavAddress143<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress143]=(r2).xyzw;
vec4 nativeValue144=((r5).xyxy)*(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x3f000000u)));r7.xyw=nativeValue144.xyw;
uint nativeUavAddress145=(floatBitsToUint((r1).zzzz)).x;
if(nativeUavAddress145<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress145]=(r7).xyzw;
vec4 nativeValue146=(r3).zzzz;r8.w=nativeValue146.w;
uint nativeUavAddress147=(floatBitsToUint((r1).wwww)).x;
if(nativeUavAddress147<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress147]=(r8).xyzw;
vec4 nativeValue148=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000009u,0x00000009u,0x00000009u,0x00000009u)))));r0.y=nativeValue148.y;
vec4 nativeValue149=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r4.w=nativeValue149.w;
uint nativeUavAddress150=(floatBitsToUint((r0).yyyy)).x;
if(nativeUavAddress150<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress150]=(r4).xyzw;
}
return;
}

void main(){d2SourceCompute();}
