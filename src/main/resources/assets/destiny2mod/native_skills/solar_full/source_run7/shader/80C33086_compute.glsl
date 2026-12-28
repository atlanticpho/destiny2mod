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
vec4 nativeValue5=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000005u,0x00000005u,0x00000005u,0x00000005u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).yyyy));r0.y=nativeValue5.y;
vec4 nativeValue6=sourceLoad_t0(floatBitsToUint((r0).yyyy)).xyzw;r1.xyzw=nativeValue6.xyzw;
vec4 nativeValue7=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r2.xyzw=nativeValue7.xyzw;
vec4 nativeValue8=sourceLoad_t0(floatBitsToUint((r2).xxxx)).xyzw;r3.xyzw=nativeValue8.xyzw;
vec4 nativeValue9=sourceLoad_t0(floatBitsToUint((r2).yyyy)).zxyw;r4.xyz=nativeValue9.xyz;
vec4 nativeValue10=sourceLoad_t0(floatBitsToUint((r2).zzzz)).xyzw;r5.yzw=nativeValue10.yzw;
vec4 nativeValue11=sourceLoad_t0(floatBitsToUint((r2).wwww)).xyzw;r2.xy=nativeValue11.xy;
vec4 nativeValue12=sourceSat((r5).zzwz);r0.yz=nativeValue12.yz;
vec4 nativeValue13=fma((r0).yyyy,uintBitsToFloat(uvec4(0x3f4149e9u,0x488e27c2u,0x3f27d75eu,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0xc80d350du,0x3eb05144u,0x00000000u)));r6.xyz=nativeValue13.xyz;
vec4 nativeValue14=uintBitsToFloat(uvec4(greaterThanEqual((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3efe4b23u,0x3efe4b45u,0x3f800000u))))*0xffffffffu);r7.xyzw=nativeValue14.xyzw;
vec4 nativeValue15=uintBitsToFloat((floatBitsToUint((r7).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r7.xyzw=nativeValue15.xyzw;
vec4 nativeValue16=((r7).yzwy)+((r7).xyzx);r7.xyz=nativeValue16.xyz;
vec4 nativeValue17=((r7).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r7.xyz=nativeValue17.xyz;
vec4 nativeValue18=((r7).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r7.xyz=nativeValue18.xyz;
vec4 nativeValue19=fract((r7).xyzx);r7.xyz=nativeValue19.xyz;
vec4 nativeValue20=((r6).xyzx)*((r7).xyzx);r6.xyz=nativeValue20.xyz;
vec4 nativeValue21=((r6).xyxx)*(uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x00000000u,0x00000000u)));r6.xy=nativeValue21.xy;
vec4 nativeValue22=((r6).yyyy)+((r6).xxxx);r0.w=nativeValue22.w;
vec4 nativeValue23=fma((r6).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r0).wwww);r0.w=nativeValue23.w;
vec4 nativeValue24=sourceSat(fma((r7).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r0).wwww));r0.w=nativeValue24.w;
vec4 nativeValue25=fma((r0).wwww,uintBitsToFloat(uvec4(0x3eb851ecu,0x3eb851ecu,0x3eb851ecu,0x3eb851ecu)),uintBitsToFloat(uvec4(0x3ee147aeu,0x3ee147aeu,0x3ee147aeu,0x3ee147aeu)));r6.w=nativeValue25.w;
vec4 nativeValue26=fma((r0).zzzz,uintBitsToFloat(uvec4(0x3f11eb85u,0x48d4073bu,0x3f0cccdeu,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0xc8540729u,0x3ee66645u,0x00000000u)));r7.xyz=nativeValue26.xyz;
vec4 nativeValue27=uintBitsToFloat(uvec4(greaterThanEqual((r0).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x3f000000u,0x3f000011u,0x3f800000u))))*0xffffffffu);r8.xyzw=nativeValue27.xyzw;
vec4 nativeValue28=uintBitsToFloat((floatBitsToUint((r8).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r8.xyzw=nativeValue28.xyzw;
vec4 nativeValue29=((r8).yzwy)+((r8).xyzx);r8.xyz=nativeValue29.xyz;
vec4 nativeValue30=((r8).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r8.xyz=nativeValue30.xyz;
vec4 nativeValue31=((r8).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r8.xyz=nativeValue31.xyz;
vec4 nativeValue32=fract((r8).xyzx);r8.xyz=nativeValue32.xyz;
vec4 nativeValue33=((r7).xyzx)*((r8).xyzx);r7.xyz=nativeValue33.xyz;
vec4 nativeValue34=((r7).xxxy)*(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x40000000u,0x40000000u)));r0.zw=nativeValue34.zw;
vec4 nativeValue35=((r0).wwww)+((r0).zzzz);r0.z=nativeValue35.z;
vec4 nativeValue36=fma((r7).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r0).zzzz);r0.z=nativeValue36.z;
vec4 nativeValue37=sourceSat(fma((r8).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r0).zzzz));r0.z=nativeValue37.z;
vec4 nativeValue38=fma((r0).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r7.w=nativeValue38.w;
vec4 nativeValue39=fma((r0).yyyy,uintBitsToFloat(uvec4(0x3f1c28f6u,0x48afe317u,0x3f28f5d3u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0xc82fe303u,0x3eae1459u,0x00000000u)));r8.xyz=nativeValue39.xyz;
vec4 nativeValue40=uintBitsToFloat(uvec4(greaterThanEqual((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3f000000u,0x3f000011u,0x3f800000u))))*0xffffffffu);r9.xyzw=nativeValue40.xyzw;
vec4 nativeValue41=uintBitsToFloat((floatBitsToUint((r9).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r9.xyzw=nativeValue41.xyzw;
vec4 nativeValue42=((r9).yzwy)+((r9).xyzx);r9.xyz=nativeValue42.xyz;
vec4 nativeValue43=((r9).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r9.xyz=nativeValue43.xyz;
vec4 nativeValue44=((r9).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r9.xyz=nativeValue44.xyz;
vec4 nativeValue45=fract((r9).xyzx);r9.xyz=nativeValue45.xyz;
vec4 nativeValue46=((r8).xyzx)*((r9).xyzx);r8.xyz=nativeValue46.xyz;
vec4 nativeValue47=((r8).xxxy)*(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x40000000u,0x40000000u)));r0.zw=nativeValue47.zw;
vec4 nativeValue48=((r0).wwww)+((r0).zzzz);r0.z=nativeValue48.z;
vec4 nativeValue49=fma((r8).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r0).zzzz);r0.z=nativeValue49.z;
vec4 nativeValue50=sourceSat(fma((r9).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r0).zzzz));r0.z=nativeValue50.z;
vec4 nativeValue51=fma((r0).zzzz,uintBitsToFloat(uvec4(0x3dcccccdu,0x3dcccccdu,0x3dcccccdu,0x3dcccccdu)),uintBitsToFloat(uvec4(0x3df5c28fu,0x3df5c28fu,0x3df5c28fu,0x3df5c28fu)));r4.w=nativeValue51.w;
vec4 nativeValue52=fma((r0).yyyy,uintBitsToFloat(uvec4(0x3ef9d4d8u,0x4102c235u,0x3df51b50u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0xc00810f1u,0x3f615c96u,0x00000000u)));r8.xyz=nativeValue52.xyz;
vec4 nativeValue53=uintBitsToFloat(uvec4(greaterThanEqual((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3e8da74cu,0x3ebf2581u,0x3f800000u))))*0xffffffffu);r9.xyzw=nativeValue53.xyzw;
vec4 nativeValue54=uintBitsToFloat((floatBitsToUint((r9).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r9.xyzw=nativeValue54.xyzw;
vec4 nativeValue55=((r9).yzwy)+((r9).xyzx);r9.xyz=nativeValue55.xyz;
vec4 nativeValue56=((r9).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r9.xyz=nativeValue56.xyz;
vec4 nativeValue57=((r9).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r9.xyz=nativeValue57.xyz;
vec4 nativeValue58=fract((r9).xyzx);r9.xyz=nativeValue58.xyz;
vec4 nativeValue59=((r8).xyzx)*((r9).xyzx);r8.xyz=nativeValue59.xyz;
vec4 nativeValue60=((r8).xxxy)*(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x40000000u,0x40000000u)));r0.zw=nativeValue60.zw;
vec4 nativeValue61=((r0).wwww)+((r0).zzzz);r0.z=nativeValue61.z;
vec4 nativeValue62=fma((r8).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r0).zzzz);r0.z=nativeValue62.z;
vec4 nativeValue63=sourceSat(fma((r9).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r0).zzzz));r0.z=nativeValue63.z;
vec4 nativeValue64=fma((r0).zzzz,uintBitsToFloat(uvec4(0x3eee147au,0x3eee147au,0x3eee147au,0x3eee147au)),uintBitsToFloat(uvec4(0x3e8bc6a8u,0x3e8bc6a8u,0x3e8bc6a8u,0x3e8bc6a8u)));r0.z=nativeValue64.z;
vec4 nativeValue65=sourceSat(((r1).wwww)*(uintBitsToFloat(uvec4(0x3eaaaa9fu,0x3eaaaa9fu,0x3eaaaa9fu,0x3eaaaa9fu))));r0.w=nativeValue65.w;
vec4 nativeValue66=fma((r0).wwww,uintBitsToFloat(uvec4(0xbe9d89f0u,0xbf8e6666u,0xc344ce56u,0x3fbe6ab1u)),uintBitsToFloat(uvec4(0xbf313b08u,0x3de66666u,0x42805684u,0xbfd0bdd3u)));r8.xyzw=nativeValue66.xyzw;
vec4 nativeValue67=((r0).wwww)*((r0).wwww);r9.x=nativeValue67.x;
vec4 nativeValue68=fma((r8).xyxx,(r9).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x00000000u)));r8.xy=nativeValue68.xy;
vec4 nativeValue69=((r0).zzzz)*((r8).xxxx);r10.x=nativeValue69.x;
vec4 nativeValue70=sourceMin((r8).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.z=nativeValue70.z;
vec4 nativeValue71=fma((r0).zzzz,uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0xbf000000u,0xbf000000u)),uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r10.y=nativeValue71.y;
vec4 nativeValue72=sourceSat((r3).wwww);r0.z=nativeValue72.z;
vec4 nativeValue73=((r0).zzzz)*(uintBitsToFloat(uvec4(0x400a0000u,0x400a0000u,0x400a0000u,0x400a0000u)));r8.x=nativeValue73.x;
vec4 nativeValue74=fma((r0).zzzz,uintBitsToFloat(uvec4(0x3f454d1fu,0x3f454d1fu,0x3f454d1fu,0x3f454d1fu)),uintBitsToFloat(uvec4(0xbff6a68fu,0xbff6a68fu,0xbff6a68fu,0xbff6a68fu)));r8.y=nativeValue74.y;
vec4 nativeValue75=((r0).zzzz)*((r0).zzzz);r0.z=nativeValue75.z;
vec4 nativeValue76=sourceSat(fma((r8).yyyy,(r0).zzzz,(r8).xxxx));r0.z=nativeValue76.z;
vec4 nativeValue77=fma((r0).zzzz,uintBitsToFloat(uvec4(0xbfa00000u,0x3e4cccd0u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x3fc00000u,0x3f800000u,0x3f800000u,0x00000000u)));r11.xyz=nativeValue77.xyz;
vec4 nativeValue78=sourceSat((r2).xxxx);r0.z=nativeValue78.z;
vec4 nativeValue79=fma((r0).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x3f147ae1u,0x48e27c16u,0x3ef5c2b1u)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0xc8627c03u,0x3f051ea8u)));r9.yzw=nativeValue79.yzw;
vec4 nativeValue80=uintBitsToFloat(uvec4(greaterThanEqual((r0).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x3f000000u,0x3f000011u,0x3f800000u))))*0xffffffffu);r12.xyzw=nativeValue80.xyzw;
vec4 nativeValue81=uintBitsToFloat((floatBitsToUint((r12).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r12.xyzw=nativeValue81.xyzw;
vec4 nativeValue82=((r12).yzwy)+((r12).xyzx);r12.xyz=nativeValue82.xyz;
vec4 nativeValue83=((r12).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r12.xyz=nativeValue83.xyz;
vec4 nativeValue84=((r12).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r12.xyz=nativeValue84.xyz;
vec4 nativeValue85=fract((r12).xyzx);r12.xyz=nativeValue85.xyz;
vec4 nativeValue86=((r9).yyzw)*((r12).xxyz);r9.yzw=nativeValue86.yzw;
vec4 nativeValue87=((r9).yzyy)*(uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x00000000u,0x00000000u)));r8.xy=nativeValue87.xy;
vec4 nativeValue88=((r8).yyyy)+((r8).xxxx);r8.x=nativeValue88.x;
vec4 nativeValue89=fma((r9).wwww,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r8).xxxx);r8.x=nativeValue89.x;
vec4 nativeValue90=sourceSat(fma((r12).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r8).xxxx));r8.x=nativeValue90.x;
vec4 nativeValue91=fma((r8).xxxx,uintBitsToFloat(uvec4(0xbe4cccceu,0xbe4cccceu,0xbe4cccceu,0xbe4cccceu)),uintBitsToFloat(uvec4(0x3e99999au,0x3e99999au,0x3e99999au,0x3e99999au)));r10.z=nativeValue91.z;
vec4 nativeValue92=sourceSat((r1).wwww);r8.x=nativeValue92.x;
vec4 nativeValue93=fma((r8).xxxx,uintBitsToFloat(uvec4(0xc344ce56u,0x3fbe6ab1u,0x00000000u,0xbf99c476u)),uintBitsToFloat(uvec4(0x42805684u,0xbfd0bdd3u,0x00000000u,0x3fac1798u)));r12.xyzw=nativeValue93.xyzw;
vec4 nativeValue94=((r8).xxxx)*((r8).xxxx);r8.y=nativeValue94.y;
vec4 nativeValue95=fma((r12).xxyx,(r8).yyyy,(r12).zzwz);r9.yz=nativeValue95.yz;
vec4 nativeValue96=uintBitsToFloat(uvec4(greaterThanEqual((r8).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x3e6b851fu,0x3f800000u,0x00000000u))))*0xffffffffu);r12.xyz=nativeValue96.xyz;
vec4 nativeValue97=uintBitsToFloat((floatBitsToUint((r12).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r12.xyz=nativeValue97.xyz;
vec4 nativeValue98=((r12).yzyy)+((r12).xyxx);r8.xy=nativeValue98.xy;
vec4 nativeValue99=((r8).xyxx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x00000000u,0x00000000u)));r8.xy=nativeValue99.xy;
vec4 nativeValue100=((r8).xyxx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x00000000u,0x00000000u)));r8.xy=nativeValue100.xy;
vec4 nativeValue101=fract((r8).xyxx);r8.xy=nativeValue101.xy;
vec4 nativeValue102=((r9).yzyy)*((r8).xyxx);r8.xy=nativeValue102.xy;
vec4 nativeValue103=((r8).xyxx)+((r8).xyxx);r8.xy=nativeValue103.xy;
vec4 nativeValue104=sourceSat(((r8).yyyy)+((r8).xxxx));r8.x=nativeValue104.x;
vec4 nativeValue105=fma((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0xbf99c476u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3fac1798u,0x00000000u)));r9.yz=nativeValue105.yz;
vec4 nativeValue106=fma((r8).zzwz,(r9).xxxx,(r9).yyzy);r8.yz=nativeValue106.yz;
vec4 nativeValue107=uintBitsToFloat(uvec4(greaterThanEqual((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3e6b851fu,0x3f800000u))))*0xffffffffu);r9.yzw=nativeValue107.yzw;
vec4 nativeValue108=uintBitsToFloat((floatBitsToUint((r9).yyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r9.yzw=nativeValue108.yzw;
vec4 nativeValue109=((r9).zzwz)+((r9).yyzy);r9.yz=nativeValue109.yz;
vec4 nativeValue110=((r9).yyzy)+(uintBitsToFloat(uvec4(0x00000000u,0x358637bdu,0x358637bdu,0x00000000u)));r9.yz=nativeValue110.yz;
vec4 nativeValue111=((r9).yyzy)*(uintBitsToFloat(uvec4(0x00000000u,0x3f000000u,0x3f000000u,0x00000000u)));r9.yz=nativeValue111.yz;
vec4 nativeValue112=fract((r9).yyzy);r9.yz=nativeValue112.yz;
vec4 nativeValue113=((r8).yyzy)*((r9).yyzy);r8.yz=nativeValue113.yz;
vec4 nativeValue114=((r8).yyzy)+((r8).yyzy);r8.yz=nativeValue114.yz;
vec4 nativeValue115=sourceSat(((r8).zzzz)+((r8).yyyy));r8.y=nativeValue115.y;
vec4 nativeValue116=fma((r0).zzzz,uintBitsToFloat(uvec4(0x439db019u,0xbd091c08u,0xc00d0faeu,0xbf25c53fu)),uintBitsToFloat(uvec4(0xc286f9a8u,0x3ebf7a70u,0x3f800000u,0x3e9d338fu)));r12.xyzw=nativeValue116.xyzw;
vec4 nativeValue117=((r0).zzzz)*((r0).zzzz);r8.z=nativeValue117.z;
vec4 nativeValue118=fma((r12).xxxy,(r8).zzzz,(r12).zzzw);r8.zw=nativeValue118.zw;
vec4 nativeValue119=uintBitsToFloat(uvec4(greaterThanEqual((r0).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3e162fe0u,0x3f800000u))))*0xffffffffu);r9.yzw=nativeValue119.yzw;
vec4 nativeValue120=uintBitsToFloat((floatBitsToUint((r9).yyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r9.yzw=nativeValue120.yzw;
vec4 nativeValue121=((r9).zzwz)+((r9).yyzy);r9.yz=nativeValue121.yz;
vec4 nativeValue122=((r9).yyzy)+(uintBitsToFloat(uvec4(0x00000000u,0x358637bdu,0x358637bdu,0x00000000u)));r9.yz=nativeValue122.yz;
vec4 nativeValue123=((r9).yyzy)*(uintBitsToFloat(uvec4(0x00000000u,0x3f000000u,0x3f000000u,0x00000000u)));r9.yz=nativeValue123.yz;
vec4 nativeValue124=fract((r9).yyzy);r9.yz=nativeValue124.yz;
vec4 nativeValue125=((r8).zzzw)*((r9).yyyz);r8.zw=nativeValue125.zw;
vec4 nativeValue126=((r8).zzzw)+((r8).zzzw);r8.zw=nativeValue126.zw;
vec4 nativeValue127=sourceSat(((r8).wwww)+((r8).zzzz));r0.z=nativeValue127.z;
vec4 nativeValue128=(-((r8).xxxx))+((r8).yyyy);r8.y=nativeValue128.y;
vec4 nativeValue129=fma((r0).zzzz,(r8).yyyy,(r8).xxxx);r10.w=nativeValue129.w;
vec4 nativeValue130=fma((r0).yyyy,uintBitsToFloat(uvec4(0x3efe4e05u,0x48fa942du,0x3eed19dfu,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0xc87c3fc4u,0x3f097311u,0x00000000u)));r8.xyz=nativeValue130.xyz;
vec4 nativeValue131=uintBitsToFloat(uvec4(greaterThanEqual((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3f00da6eu,0x3f00da7fu,0x3f800000u))))*0xffffffffu);r12.xyzw=nativeValue131.xyzw;
vec4 nativeValue132=uintBitsToFloat((floatBitsToUint((r12).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r12.xyzw=nativeValue132.xyzw;
vec4 nativeValue133=((r12).yyzw)+((r12).xxyz);r9.yzw=nativeValue133.yzw;
vec4 nativeValue134=((r9).yyzw)+(uintBitsToFloat(uvec4(0x00000000u,0x358637bdu,0x358637bdu,0x358637bdu)));r9.yzw=nativeValue134.yzw;
vec4 nativeValue135=((r9).yyzw)*(uintBitsToFloat(uvec4(0x00000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r9.yzw=nativeValue135.yzw;
vec4 nativeValue136=fract((r9).yyzw);r9.yzw=nativeValue136.yzw;
vec4 nativeValue137=((r8).xyzx)*((r9).yzwy);r8.xyz=nativeValue137.xyz;
vec4 nativeValue138=((r8).xxyx)*(uintBitsToFloat(uvec4(0x00000000u,0x40000000u,0x40000000u,0x00000000u)));r0.yz=nativeValue138.yz;
vec4 nativeValue139=((r0).zzzz)+((r0).yyyy);r0.y=nativeValue139.y;
vec4 nativeValue140=fma((r8).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r0).yyyy);r0.y=nativeValue140.y;
vec4 nativeValue141=sourceSat(fma((r12).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r0).yyyy));r0.y=nativeValue141.y;
vec4 nativeValue142=fma((r0).yyyy,uintBitsToFloat(uvec4(0x442f0000u,0x442f0000u,0x442f0000u,0x442f0000u)),uintBitsToFloat(uvec4(0x44480000u,0x44480000u,0x44480000u,0x44480000u)));r0.y=nativeValue142.y;
vec4 nativeValue143=fma((r0).wwww,uintBitsToFloat(uvec4(0xc69fe5f5u,0xbe1420b4u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x44b0c9e6u,0x3f903a97u,0x00000000u,0x00000000u)));r8.xyz=nativeValue143.xyz;
vec4 nativeValue144=fma((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0xbfe8e8e2u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f8a8e93u,0x3e7ae148u)));r9.yzw=nativeValue144.yzw;
vec4 nativeValue145=fma((r8).xyzx,(r9).xxxx,(r9).yzwy);r8.xyz=nativeValue145.xyz;
vec4 nativeValue146=uintBitsToFloat(uvec4(greaterThanEqual((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3d3f25e5u,0x3f800000u))))*0xffffffffu);r9.yzw=nativeValue146.yzw;
vec4 nativeValue147=uintBitsToFloat((floatBitsToUint((r9).yzyw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x3f800000u)))));r12.xyw=nativeValue147.xyw;
vec4 nativeValue148=((r12).yyww)+((r12).xxyw);r9.yzw=nativeValue148.yzw;
vec4 nativeValue149=((r9).yyzw)+(uintBitsToFloat(uvec4(0x00000000u,0x358637bdu,0x358637bdu,0x358637bdu)));r9.yzw=nativeValue149.yzw;
vec4 nativeValue150=((r9).yyzw)*(uintBitsToFloat(uvec4(0x00000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r9.yzw=nativeValue150.yzw;
vec4 nativeValue151=fract((r9).yyzw);r9.yzw=nativeValue151.yzw;
vec4 nativeValue152=((r9).yzyy)+((r9).yzyy);r12.xy=nativeValue152.xy;
vec4 nativeValue153=uintBitsToFloat(uvec4(0x3efae148u,0x3efae148u,0x3efae148u,0x3efae148u));r0.z=nativeValue153.z;
vec4 nativeValue154=((r9).yyzw)*(uintBitsToFloat(uvec4(0x00000000u,0x40000000u,0x40000000u,0x3f800000u)));r9.yzw=nativeValue154.yzw;
vec4 nativeValue155=((r8).xyxx)*((r9).yzyy);r8.xy=nativeValue155.xy;
vec4 nativeValue156=((r8).yyyy)+((r8).xxxx);r8.x=nativeValue156.x;
vec4 nativeValue157=fma((r0).zzzz,(r9).wwww,(r8).xxxx);r0.z=nativeValue157.z;
vec4 nativeValue158=sourceSat(fma((r8).zzzz,(r12).wwww,(r0).zzzz));r0.z=nativeValue158.z;
vec4 nativeValue159=((r0).zzzz)*((r0).yyyy);r5.x=nativeValue159.x;
vec4 nativeValue160=fma((r0).wwww,uintBitsToFloat(uvec4(0xc699be9au,0x4013bb7bu,0x00000000u,0x3ea575e2u)),uintBitsToFloat(uvec4(0x44ac31a2u,0xc067f095u,0x00000000u,0x3f7e1987u)));r8.xyzw=nativeValue160.xyzw;
vec4 nativeValue161=fma((r8).xxyx,(r9).xxxx,(r8).zzwz);r0.yz=nativeValue161.yz;
vec4 nativeValue162=((r12).xxyx)*((r0).yyzy);r0.yz=nativeValue162.yz;
vec4 nativeValue163=sourceSat(((r0).zzzz)+((r0).yyyy));r0.y=nativeValue163.y;
vec4 nativeValue164=fma((r0).yyyy,uintBitsToFloat(uvec4(0x3f506aa0u,0x3e907054u,0x3d922ea1u,0x00000000u)),uintBitsToFloat(uvec4(0x3e3e557eu,0x3bd7c6fcu,0x3b00a5adu,0x00000000u)));r8.xyz=nativeValue164.xyz;
vec4 nativeValue165=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x0000000bu,0x0000000bu,0x0000000bu,0x0000000bu)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).xxxx));r0.x=nativeValue165.x;
vec4 nativeValue166=uintBitsToFloat(uvec4(0x3f000000u,0x3f800000u,0x00000000u,0x00000000u));r6.xy=nativeValue166.xy;
vec4 nativeValue167=(C_cb0[2]).wwww;r6.z=nativeValue167.z;
uint nativeUavAddress168=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress168<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress168]=(r6).xyzw;
vec4 nativeValue169=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r9.xyzw=nativeValue169.xyzw;
vec4 nativeValue170=uintBitsToFloat(uvec4(0x3f800000u,0x40000000u,0x00000000u,0x00000000u));r7.xy=nativeValue170.xy;
vec4 nativeValue171=(C_cb0[3]).xxxx;r7.z=nativeValue171.z;
uint nativeUavAddress172=(floatBitsToUint((r9).xxxx)).x;
if(nativeUavAddress172<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress172]=(r7).xyzw;
uint nativeUavAddress173=(floatBitsToUint((r9).yyyy)).x;
if(nativeUavAddress173<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress173]=(r1).xyzw;
uint nativeUavAddress174=(floatBitsToUint((r9).zzzz)).x;
if(nativeUavAddress174<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress174]=(r3).xyzw;
vec4 nativeValue175=(r4).yyyy;r11.w=nativeValue175.w;
uint nativeUavAddress176=(floatBitsToUint((r9).wwww)).x;
if(nativeUavAddress176<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress176]=(r11).xyzw;
vec4 nativeValue177=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000005u,0x00000006u,0x00000007u,0x00000008u)))));r1.xyzw=nativeValue177.xyzw;
vec4 nativeValue178=(r4).zzzz;r8.w=nativeValue178.w;
uint nativeUavAddress179=(floatBitsToUint((r1).xxxx)).x;
if(nativeUavAddress179<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress179]=(r8).xyzw;
vec4 nativeValue180=(r6).zwzz;r7.xy=nativeValue180.xy;
uint nativeUavAddress181=(floatBitsToUint((r1).yyyy)).x;
if(nativeUavAddress181<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress181]=(r7).xyzw;
vec4 nativeValue182=(r7).yywy;r4.yz=nativeValue182.yz;
uint nativeUavAddress183=(floatBitsToUint((r1).zzzz)).x;
if(nativeUavAddress183<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress183]=(r4).xyzw;
uint nativeUavAddress184=(floatBitsToUint((r1).wwww)).x;
if(nativeUavAddress184<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress184]=(r10).xyzw;
vec4 nativeValue185=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000009u,0x0000000au,0x00000000u)))));r0.yz=nativeValue185.yz;
uint nativeUavAddress186=(floatBitsToUint((r0).yyyy)).x;
if(nativeUavAddress186<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress186]=(r5).xyzw;
vec4 nativeValue187=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.zw=nativeValue187.zw;
uint nativeUavAddress188=(floatBitsToUint((r0).zzzz)).x;
if(nativeUavAddress188<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress188]=(r2).xyzw;
}
return;
}

void main(){d2SourceCompute();}
