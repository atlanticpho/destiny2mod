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
vec4 r0,r1,r2,r3,r4,r5,r6,r7,r8,r9,r10,r11,r12,r13,r14,r15,r16,r17,r18;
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
vec4 nativeValue9=sourceLoad_t0(floatBitsToUint((r2).yyyy)).zwxy;r0.zw=nativeValue9.zw;
vec4 nativeValue10=sourceLoad_t0(floatBitsToUint((r2).zzzz)).xyzw;r4.w=nativeValue10.w;
vec4 nativeValue11=sourceLoad_t0(floatBitsToUint((r2).wwww)).xyzw;r2.xyzw=nativeValue11.xyzw;
vec4 nativeValue12=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000005u,0x00000005u,0x00000005u,0x00000005u)))));r0.y=nativeValue12.y;
vec4 nativeValue13=sourceLoad_t0(floatBitsToUint((r0).yyyy)).xyzw;r5.xy=nativeValue13.xy;
vec4 nativeValue14=fract((r2).xxxx);r0.y=nativeValue14.y;
vec4 nativeValue15=((r0).yyyy)*(uintBitsToFloat(uvec4(0x40400000u,0x40400000u,0x40400000u,0x40400000u)));r0.y=nativeValue15.y;
vec4 nativeValue16=floor((r0).yyyy);r0.y=nativeValue16.y;
vec4 nativeValue17=fma((r0).yyyy,uintBitsToFloat(uvec4(0x3eaaaaabu,0x3eaaaaabu,0x3eaaaaabu,0x3eaaaaabu)),uintBitsToFloat(uvec4(0x3eab851eu,0x3eab851eu,0x3eab851eu,0x3eab851eu)));r6.w=nativeValue17.w;
vec4 nativeValue18=sourceSat((r1).wwww);r0.y=nativeValue18.y;
vec4 nativeValue19=fma((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3f855e39u,0xc0ae5430u,0xc36a7450u)),uintBitsToFloat(uvec4(0x00000000u,0xc03871e3u,0x41213617u,0x4420da48u)));r7.xyzw=nativeValue19.xyzw;
vec4 nativeValue20=fma((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3fb0ca8au,0xc0e7f291u,0xc413bf4cu)),uintBitsToFloat(uvec4(0x3f800000u,0x3f511fa3u,0x402ef50eu,0x43360bb0u)));r8.xyzw=nativeValue20.xyzw;
vec4 nativeValue21=fma((r0).yyyy,uintBitsToFloat(uvec4(0xc10bf088u,0xba878748u,0x41f591b0u,0x00000000u)),uintBitsToFloat(uvec4(0x410bf088u,0x3f9671f8u,0xc292fc10u,0x00000000u)));r9.xyzw=nativeValue21.xyzw;
vec4 nativeValue22=((r0).yyyy)*((r0).yyyy);r10.x=nativeValue22.x;
vec4 nativeValue23=fma((r7).xyzw,(r10).xxxx,(r8).xyzw);r7.xyzw=nativeValue23.xyzw;
vec4 nativeValue24=uintBitsToFloat(uvec4(greaterThanEqual((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3e99999au,0x3f266666u,0x3f681b54u))))*0xffffffffu);r8.xyzw=nativeValue24.xyzw;
vec4 nativeValue25=uintBitsToFloat((floatBitsToUint((r8).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r8.xyzw=nativeValue25.xyzw;
vec4 nativeValue26=uintBitsToFloat(uvec4(greaterThanEqual((r0).yyyy,uintBitsToFloat(uvec4(0x3f7e0243u,0x3f800000u,0x3f7e93e2u,0x3f800000u))))*0xffffffffu);r11.xyzw=nativeValue26.xyzw;
vec4 nativeValue27=uintBitsToFloat((floatBitsToUint((r11).xzwy))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r12.xyzw=nativeValue27.xyzw;
vec4 nativeValue28=((r8).yzwy)+((r8).xyzx);r8.xyz=nativeValue28.xyz;
vec4 nativeValue29=((r8).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r8.xyz=nativeValue29.xyz;
vec4 nativeValue30=((r8).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r8.xyz=nativeValue30.xyz;
vec4 nativeValue31=fract((r8).xyzx);r8.xyz=nativeValue31.xyz;
vec4 nativeValue32=((r7).xyzx)*((r8).xyzx);r7.xyz=nativeValue32.xyz;
vec4 nativeValue33=((r12).wwzz)+((r12).xwyz);r13.xyzw=nativeValue33.xyzw;
vec4 nativeValue34=((r13).xyzw)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu)));r13.xyzw=nativeValue34.xyzw;
vec4 nativeValue35=((r13).xyzw)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r13.xyzw=nativeValue35.xyzw;
vec4 nativeValue36=fract((r13).xyzw);r13.xyzw=nativeValue36.xyzw;
vec4 nativeValue37=uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u));r8.x=nativeValue37.x;
vec4 nativeValue38=((r7).xyxx)*((r8).xxxx);r7.xy=nativeValue38.xy;
vec4 nativeValue39=vec4(dot(((r13).xxxx).xy,((r9).xxxx).xy));r8.y=nativeValue39.y;
vec4 nativeValue40=((r7).yyyy)+((r7).xxxx);r7.x=nativeValue40.x;
vec4 nativeValue41=fma((r8).xxxx,(r7).zzzz,(r7).xxxx);r7.x=nativeValue41.x;
vec4 nativeValue42=fma((r7).wwww,(r8).wwww,(r7).xxxx);r7.x=nativeValue42.x;
vec4 nativeValue43=sourceSat(mix((r7).xxxx,(r8).yyyy,notEqual(floatBitsToUint((r11).xxxx),uvec4(0u))));r7.x=nativeValue43.x;
vec4 nativeValue44=(-((r7).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r7.y=nativeValue44.y;
vec4 nativeValue45=((r2).zzzz)+((C_cb13[0]).xxxx);r8.x=nativeValue45.x;
vec4 nativeValue46=((r8).xxxx)*(uintBitsToFloat(uvec4(0x3f4ccccdu,0x3f4ccccdu,0x3f4ccccdu,0x3f4ccccdu)));r8.x=nativeValue46.x;
vec4 nativeValue47=fract((r8).xxxx);r8.z=nativeValue47.z;
vec4 nativeValue48=sourceSat((r2).yyyw);r7.zw=nativeValue48.zw;
vec4 nativeValue49=fma((r0).yyyy,uintBitsToFloat(uvec4(0x3dd86b9cu,0x3ea99b4eu,0x40bc8065u,0x00000000u)),uintBitsToFloat(uvec4(0xbf9b3101u,0xbfbf93bcu,0xc15f8da8u,0x00000000u)));r14.xyzw=nativeValue49.xyzw;
vec4 nativeValue50=fma((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3dc88c61u,0x41162240u,0xbf5a3572u)),uintBitsToFloat(uvec4(0x3f800000u,0x3f7d7ca2u,0xbfa6db40u,0x3f5a3572u)));r15.xyzw=nativeValue50.xyzw;
vec4 nativeValue51=fma((r14).xyzw,(r10).xxxx,(r15).xyzw);r14.xyzw=nativeValue51.xyzw;
vec4 nativeValue52=uintBitsToFloat(uvec4(greaterThanEqual((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3e9c71d6u,0x3f333333u,0x3f7bbbb6u))))*0xffffffffu);r15.xyzw=nativeValue52.xyzw;
vec4 nativeValue53=uintBitsToFloat((floatBitsToUint((r15).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r15.xyzw=nativeValue53.xyzw;
vec4 nativeValue54=((r15).yyzw)+((r15).xxyz);r10.yzw=nativeValue54.yzw;
vec4 nativeValue55=((r10).yyzw)+(uintBitsToFloat(uvec4(0x00000000u,0x358637bdu,0x358637bdu,0x358637bdu)));r10.yzw=nativeValue55.yzw;
vec4 nativeValue56=((r10).yyzw)*(uintBitsToFloat(uvec4(0x00000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r10.yzw=nativeValue56.yzw;
vec4 nativeValue57=fract((r10).yyzw);r10.yzw=nativeValue57.yzw;
vec4 nativeValue58=((r14).xxyz)*((r10).yyzw);r10.yzw=nativeValue58.yzw;
vec4 nativeValue59=uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u));r9.x=nativeValue59.x;
vec4 nativeValue60=((r10).yyzy)*((r9).xxxx);r10.yz=nativeValue60.yz;
vec4 nativeValue61=((r10).zzzz)+((r10).yyyy);r10.y=nativeValue61.y;
vec4 nativeValue62=fma((r9).xxxx,(r10).wwww,(r10).yyyy);r9.x=nativeValue62.x;
vec4 nativeValue63=sourceSat(fma((r14).wwww,(r15).wwww,(r9).xxxx));r9.x=nativeValue63.x;
vec4 nativeValue64=fma((r9).xxxx,uintBitsToFloat(uvec4(0x3f733333u,0x3f733333u,0x3f733333u,0x3f733333u)),uintBitsToFloat(uvec4(0xbe4ccccdu,0xbe4ccccdu,0xbe4ccccdu,0xbe4ccccdu)));r14.z=nativeValue64.z;
vec4 nativeValue65=fma((r0).yyyy,uintBitsToFloat(uvec4(0xbef8ab0du,0x426f8df4u,0x410a24e7u,0xbf9aad8au)),uintBitsToFloat(uvec4(0x3d4d8ba4u,0xc1817472u,0xc0f44d55u,0x3fe36f8fu)));r15.xyzw=nativeValue65.xyzw;
vec4 nativeValue66=fma((r0).yyyy,uintBitsToFloat(uvec4(0x4562e000u,0xcb7ff1c8u,0x4b000000u,0x00000000u)),uintBitsToFloat(uvec4(0xc562cffeu,0x4b7ff1c6u,0xcafffffeu,0x3f800000u)));r16.xyzw=nativeValue66.xyzw;
vec4 nativeValue67=fma((r9).yzwy,(r10).xxxx,(r15).xyzx);r9.xyz=nativeValue67.xyz;
vec4 nativeValue68=uintBitsToFloat(uvec4(greaterThanEqual((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3e53a084u,0x3f443340u,0x3f7a5bc8u))))*0xffffffffu);r10.yzw=nativeValue68.yzw;
vec4 nativeValue69=uintBitsToFloat((floatBitsToUint((r10).yyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r10.yzw=nativeValue69.yzw;
vec4 nativeValue70=((r10).zzwz)+((r10).yyzy);r10.yz=nativeValue70.yz;
vec4 nativeValue71=((r10).yyzy)+(uintBitsToFloat(uvec4(0x00000000u,0x358637bdu,0x358637bdu,0x00000000u)));r10.yz=nativeValue71.yz;
vec4 nativeValue72=((r10).yyzy)*(uintBitsToFloat(uvec4(0x00000000u,0x3f000000u,0x3f000000u,0x00000000u)));r10.yz=nativeValue72.yz;
vec4 nativeValue73=fract((r10).yyzy);r10.yz=nativeValue73.yz;
vec4 nativeValue74=((r9).xyxx)*((r10).yzyy);r9.xy=nativeValue74.xy;
vec4 nativeValue75=((r13).yyyy)+((r13).yyyy);r15.xyz=nativeValue75.xyz;
vec4 nativeValue76=uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u));r9.w=nativeValue76.w;
vec4 nativeValue77=((r9).xyxx)*((r9).wwww);r9.xy=nativeValue77.xy;
vec4 nativeValue78=((r15).xxyx)*((r16).xxyx);r10.yz=nativeValue78.yz;
vec4 nativeValue79=((r9).yyyy)+((r9).xxxx);r9.x=nativeValue79.x;
vec4 nativeValue80=fma((r9).zzzz,(r10).wwww,(r9).xxxx);r9.x=nativeValue80.x;
vec4 nativeValue81=((r10).zzzz)+((r10).yyyy);r9.y=nativeValue81.y;
vec4 nativeValue82=fma((r16).zzzz,(r15).zzzz,(r9).yyyy);r9.y=nativeValue82.y;
vec4 nativeValue83=fma((r16).wwww,(r12).wwww,(r9).yyyy);r9.y=nativeValue83.y;
vec4 nativeValue84=sourceSat(mix((r9).xxxx,(r9).yyyy,notEqual(floatBitsToUint((r11).yyyy),uvec4(0u))));r9.x=nativeValue84.x;
vec4 nativeValue85=((r0).yyyy)*(uintBitsToFloat(uvec4(0x00000000u,0x3edcf7ecu,0x402147aeu,0x00000000u)));r9.yz=nativeValue85.yz;
vec4 nativeValue86=fma((r15).wwww,(r10).xxxx,(r9).yyyy);r9.y=nativeValue86.y;
vec4 nativeValue87=sourceMin((r9).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r9.y=nativeValue87.y;
vec4 nativeValue88=fma((r9).yyyy,uintBitsToFloat(uvec4(0x4089999au,0xbf599999u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x3f333333u,0x3fa66666u,0x3f800000u,0x00000000u)));r15.xyz=nativeValue88.xyz;
vec4 nativeValue89=sourceSat((r5).xxxx);r9.y=nativeValue89.y;
vec4 nativeValue90=fma((r9).yyyy,uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)),uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r9.y=nativeValue90.y;
vec4 nativeValue91=((r9).yyyy)*(uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)));r9.y=nativeValue91.y;
vec4 nativeValue92=fma((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3f5a7408u,0x4184a74au,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0xc017e4b0u,0xc1794e94u,0x00000000u)));r10.yz=nativeValue92.yz;
vec4 nativeValue93=sourceSat(fma((r10).yyyy,(r10).xxxx,(r9).zzzz));r9.z=nativeValue93.z;
vec4 nativeValue94=fma((r9).zzzz,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)),uintBitsToFloat(uvec4(0x3f400000u,0x3f400000u,0x3f400000u,0x3f400000u)));r9.z=nativeValue94.z;
vec4 nativeValue95=((r9).zzzz)*((r9).yyyy);r16.w=nativeValue95.w;
vec4 nativeValue96=fma((r0).yyyy,uintBitsToFloat(uvec4(0xbc3b05fbu,0x3f38d888u,0x41685c50u,0x444af560u)),uintBitsToFloat(uvec4(0x3f24638du,0xbea89f41u,0xc203c918u,0xc5115240u)));r17.xyzw=nativeValue96.xyzw;
vec4 nativeValue97=fma((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3edecf85u,0x41d0b750u,0x450aee00u)),uintBitsToFloat(uvec4(0x00000000u,0xbd8698bbu,0xc0d901c1u,0xc4312778u)));r18.xyzw=nativeValue97.xyzw;
vec4 nativeValue98=fma((r17).xyzw,(r10).xxxx,(r18).xyzw);r17.xyzw=nativeValue98.xyzw;
vec4 nativeValue99=uintBitsToFloat(uvec4(greaterThanEqual((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3ed55561u,0x3f400000u,0x3f749f51u))))*0xffffffffu);r18.xyzw=nativeValue99.xyzw;
vec4 nativeValue100=uintBitsToFloat((floatBitsToUint((r18).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r18.xyzw=nativeValue100.xyzw;
vec4 nativeValue101=((r18).yyzw)+((r18).xxyz);r9.yzw=nativeValue101.yzw;
vec4 nativeValue102=((r9).yyzw)+(uintBitsToFloat(uvec4(0x00000000u,0x358637bdu,0x358637bdu,0x358637bdu)));r9.yzw=nativeValue102.yzw;
vec4 nativeValue103=((r9).yyzw)*(uintBitsToFloat(uvec4(0x00000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r9.yzw=nativeValue103.yzw;
vec4 nativeValue104=fract((r9).yyzw);r9.yzw=nativeValue104.yzw;
vec4 nativeValue105=((r17).xxyz)*((r9).yyzw);r9.yzw=nativeValue105.yzw;
vec4 nativeValue106=((r10).zzzz)*((r13).zzzz);r10.y=nativeValue106.y;
vec4 nativeValue107=uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u));r10.z=nativeValue107.z;
vec4 nativeValue108=((r9).yyzy)*((r10).zzzz);r9.yz=nativeValue108.yz;
vec4 nativeValue109=((r10).yyyy)*(uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)));r10.y=nativeValue109.y;
vec4 nativeValue110=((r9).zzzz)+((r9).yyyy);r9.y=nativeValue110.y;
vec4 nativeValue111=fma((r10).zzzz,(r9).wwww,(r9).yyyy);r9.y=nativeValue111.y;
vec4 nativeValue112=fma((r17).wwww,(r18).wwww,(r9).yyyy);r9.y=nativeValue112.y;
vec4 nativeValue113=fma((r13).wwww,uintBitsToFloat(uvec4(0x40800000u,0x40800000u,0x40800000u,0x40800000u)),(r10).yyyy);r9.z=nativeValue113.z;
vec4 nativeValue114=fma((r12).zzzz,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r9).zzzz);r9.z=nativeValue114.z;
vec4 nativeValue115=sourceSat(mix((r9).yyyy,(r9).zzzz,notEqual(floatBitsToUint((r11).zzzz),uvec4(0u))));r9.y=nativeValue115.y;
vec4 nativeValue116=((r9).yyyy)*(uintBitsToFloat(uvec4(0xbdcccccdu,0xbdcccccdu,0xbdcccccdu,0xbdcccccdu)));r4.x=nativeValue116.x;
vec4 nativeValue117=fma((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x41760b61u,0x41200000u,0x41b9c71cu)),uintBitsToFloat(uvec4(0x00000000u,0xc20b05b0u,0x00000000u,0xc0760b63u)));r11.xyzw=nativeValue117.xyzw;
vec4 nativeValue118=fma((r11).xxyx,(r10).xxxx,(r11).zzwz);r9.yz=nativeValue118.yz;
vec4 nativeValue119=uintBitsToFloat(uvec4(greaterThanEqual((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3dcccccdu,0x3f000000u,0x3f800000u))))*0xffffffffu);r11.xyzw=nativeValue119.xyzw;
vec4 nativeValue120=uintBitsToFloat((floatBitsToUint((r11).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r11.xyzw=nativeValue120.xyzw;
vec4 nativeValue121=((r11).yyzw)+((r11).xxyz);r10.yzw=nativeValue121.yzw;
vec4 nativeValue122=((r10).yyzw)+(uintBitsToFloat(uvec4(0x00000000u,0x358637bdu,0x358637bdu,0x358637bdu)));r10.yzw=nativeValue122.yzw;
vec4 nativeValue123=((r10).yyzw)*(uintBitsToFloat(uvec4(0x00000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r10.yzw=nativeValue123.yzw;
vec4 nativeValue124=fract((r10).yyzw);r10.yzw=nativeValue124.yzw;
vec4 nativeValue125=((r9).yyyz)*((r10).yyyw);r10.yw=nativeValue125.yw;
vec4 nativeValue126=((r10).yyzy)+((r10).yyzy);r9.yz=nativeValue126.yz;
vec4 nativeValue127=((r9).zzzz)+((r9).yyyy);r9.y=nativeValue127.y;
vec4 nativeValue128=sourceSat(fma((r10).wwww,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r9).yyyy));r4.y=nativeValue128.y;
vec4 nativeValue129=fma((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x413dd078u,0x40c0e280u,0x4062a501u)),uintBitsToFloat(uvec4(0x00000000u,0xc1989920u,0xc132e690u,0xc0b68080u)));r11.xyzw=nativeValue129.xyzw;
vec4 nativeValue130=fma((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x41055ce4u,0x4097fb5fu,0x3f407000u)),uintBitsToFloat(uvec4(0x3f800000u,0xbdd5cd0cu,0x3ee272c9u,0x3fb430c2u)));r12.xyzw=nativeValue130.xyzw;
vec4 nativeValue131=fma((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x4099b70fu,0x40869c80u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0xc114f080u,0x3e98d1fau,0x00000000u)));r9.yz=nativeValue131.yz;
vec4 nativeValue132=fma((r11).xyzw,(r10).xxxx,(r12).xyzw);r11.xyzw=nativeValue132.xyzw;
vec4 nativeValue133=fma((r9).yyyy,(r10).xxxx,(r9).zzzz);r9.y=nativeValue133.y;
vec4 nativeValue134=uintBitsToFloat(uvec4(greaterThanEqual((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3e9c7b89u,0x3ee19c5au,0x3f43c276u))))*0xffffffffu);r10.xyzw=nativeValue134.xyzw;
vec4 nativeValue135=uintBitsToFloat((floatBitsToUint((r10).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r10.xyzw=nativeValue135.xyzw;
vec4 nativeValue136=uintBitsToFloat(uvec4(greaterThanEqual((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f674fb5u,0x3f800000u))))*0xffffffffu);r9.zw=nativeValue136.zw;
vec4 nativeValue137=uintBitsToFloat((floatBitsToUint((r9).zwzz))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x00000000u)))));r12.xy=nativeValue137.xy;
vec4 nativeValue138=((r10).yzwy)+((r10).xyzx);r10.xyz=nativeValue138.xyz;
vec4 nativeValue139=((r10).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r10.xyz=nativeValue139.xyz;
vec4 nativeValue140=((r10).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r10.xyz=nativeValue140.xyz;
vec4 nativeValue141=fract((r10).xyzx);r10.xyz=nativeValue141.xyz;
vec4 nativeValue142=((r11).xyzx)*((r10).xyzx);r10.xyz=nativeValue142.xyz;
vec4 nativeValue143=((r12).yyyy)+((r12).xxxx);r0.y=nativeValue143.y;
vec4 nativeValue144=((r0).yyyy)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu)));r0.y=nativeValue144.y;
vec4 nativeValue145=((r0).yyyy)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r0.y=nativeValue145.y;
vec4 nativeValue146=fract((r0).yyyy);r0.y=nativeValue146.y;
vec4 nativeValue147=uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u));r9.w=nativeValue147.w;
vec4 nativeValue148=((r10).xyxx)*((r9).wwww);r10.xy=nativeValue148.xy;
vec4 nativeValue149=vec4(dot(((r0).yyyy).xy,((r9).yyyy).xy));r0.y=nativeValue149.y;
vec4 nativeValue150=((r10).yyyy)+((r10).xxxx);r9.y=nativeValue150.y;
vec4 nativeValue151=fma((r9).wwww,(r10).zzzz,(r9).yyyy);r9.y=nativeValue151.y;
vec4 nativeValue152=fma((r11).wwww,(r10).wwww,(r9).yyyy);r9.y=nativeValue152.y;
vec4 nativeValue153=sourceSat(mix((r9).yyyy,(r0).yyyy,notEqual(floatBitsToUint((r9).zzzz),uvec4(0u))));r0.y=nativeValue153.y;
vec4 nativeValue154=((r0).yyyy)+(uintBitsToFloat(uvec4(0x00000000u,0x80000000u,0xbf000000u,0x00000000u)));r9.yz=nativeValue154.yz;
vec4 nativeValue155=sourceSat(((r9).yyzy)+((r9).yyzy));r9.yz=nativeValue155.yz;
vec4 nativeValue156=((r9).yyzy)*(uintBitsToFloat(uvec4(0x00000000u,0x40800000u,0x41700000u,0x00000000u)));r9.yz=nativeValue156.yz;
vec4 nativeValue157=vec4(dot((uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x00000000u))).xy,((r9).yzyy).xy));r0.y=nativeValue157.y;
vec4 nativeValue158=((r0).yyyy)+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r4.z=nativeValue158.z;
vec4 nativeValue159=uintBitsToFloat((floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx))<<(floatBitsToUint(uintBitsToFloat(uvec4(0x00000004u,0x00000004u,0x00000004u,0x00000004u)))&uvec4(31u)));r0.y=nativeValue159.y;
vec4 nativeValue160=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint((r0).xxxx)));r0.x=nativeValue160.x;
vec4 nativeValue161=uintBitsToFloat(uvec4(0x3f800000u,0x3ea8f5c3u,0x00000000u,0x00000000u));r6.xyz=nativeValue161.xyz;
uint nativeUavAddress162=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress162<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress162]=(r6).xyzw;
vec4 nativeValue163=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r6.xyzw=nativeValue163.xyzw;
vec4 nativeValue164=uintBitsToFloat(uvec4(0x40000000u,0x3f800000u,0x00000000u,0x00000000u));r8.xy=nativeValue164.xy;
vec4 nativeValue165=(r7).zzzz;r8.w=nativeValue165.w;
uint nativeUavAddress166=(floatBitsToUint((r6).xxxx)).x;
if(nativeUavAddress166<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress166]=(r8).xyzw;
vec4 nativeValue167=uintBitsToFloat(uvec4(0x3f99999au,0x3f19999au,0x00000000u,0x00000000u));r10.xy=nativeValue167.xy;
vec4 nativeValue168=(C_cb0[3]).xxxx;r10.z=nativeValue168.z;
vec4 nativeValue169=(r7).wwww;r10.w=nativeValue169.w;
uint nativeUavAddress170=(floatBitsToUint((r6).yyyy)).x;
if(nativeUavAddress170<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress170]=(r10).xyzw;
uint nativeUavAddress171=(floatBitsToUint((r6).zzzz)).x;
if(nativeUavAddress171<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress171]=(r8).xyzw;
vec4 nativeValue172=(C_cb0[3]).yyyy;r10.z=nativeValue172.z;
uint nativeUavAddress173=(floatBitsToUint((r6).wwww)).x;
if(nativeUavAddress173<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress173]=(r10).xyzw;
vec4 nativeValue174=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000005u,0x00000006u,0x00000007u,0x00000008u)))));r6.xyzw=nativeValue174.xyzw;
uint nativeUavAddress175=(floatBitsToUint((r6).xxxx)).x;
if(nativeUavAddress175<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress175]=(r8).xyzw;
uint nativeUavAddress176=(floatBitsToUint((r6).yyyy)).x;
if(nativeUavAddress176<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress176]=(r1).xyzw;
uint nativeUavAddress177=(floatBitsToUint((r6).zzzz)).x;
if(nativeUavAddress177<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress177]=(r3).xyzw;
vec4 nativeValue178=(r0).zzzz;r15.w=nativeValue178.w;
uint nativeUavAddress179=(floatBitsToUint((r6).wwww)).x;
if(nativeUavAddress179<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress179]=(r15).xyzw;
vec4 nativeValue180=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000009u,0x0000000au,0x0000000bu,0x0000000cu)))));r1.xyzw=nativeValue180.xyzw;
vec4 nativeValue181=fma((r9).xxxx,uintBitsToFloat(uvec4(0x40000000u,0xbf800000u,0x3f800000u,0xbf000000u)),uintBitsToFloat(uvec4(0x3f800000u,0x00000000u,0x3f800000u,0x00000000u)));r3.xyzw=nativeValue181.xyzw;
uint nativeUavAddress182=(floatBitsToUint((r1).xxxx)).x;
if(nativeUavAddress182<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress182]=(r3).xyzw;
vec4 nativeValue183=(r0).wwww;r7.x=nativeValue183.x;
uint nativeUavAddress184=(floatBitsToUint((r1).yyyy)).x;
if(nativeUavAddress184<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress184]=(r7).xyzw;
vec4 nativeValue185=(r7).yzyw;r14.xyw=nativeValue185.xyw;
uint nativeUavAddress186=(floatBitsToUint((r1).zzzz)).x;
if(nativeUavAddress186<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress186]=(r14).xyzw;
vec4 nativeValue187=(r14).xyzx;r16.xyz=nativeValue187.xyz;
uint nativeUavAddress188=(floatBitsToUint((r1).wwww)).x;
if(nativeUavAddress188<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress188]=(r16).xyzw;
vec4 nativeValue189=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x0000000du,0x0000000eu,0x0000000fu)))));r0.yzw=nativeValue189.yzw;
uint nativeUavAddress190=(floatBitsToUint((r0).yyyy)).x;
if(nativeUavAddress190<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress190]=(r4).xyzw;
uint nativeUavAddress191=(floatBitsToUint((r0).zzzz)).x;
if(nativeUavAddress191<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress191]=(r2).xyzw;
vec4 nativeValue192=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r5.zw=nativeValue192.zw;
uint nativeUavAddress193=(floatBitsToUint((r0).wwww)).x;
if(nativeUavAddress193<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress193]=(r5).xyzw;
}
return;
}

void main(){d2SourceCompute();}
