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
vec4 nativeValue5=uintBitsToFloat((floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx))<<(floatBitsToUint(uintBitsToFloat(uvec4(0x00000002u,0x00000002u,0x00000002u,0x00000002u)))&uvec4(31u)));r0.z=nativeValue5.z;
vec4 nativeValue6=uintBitsToFloat((floatBitsToUint((r0).zzzz))+(floatBitsToUint((r0).yyyy)));r0.y=nativeValue6.y;
vec4 nativeValue7=sourceLoad_t0(floatBitsToUint((r0).yyyy)).xyzw;r1.xyzw=nativeValue7.xyzw;
vec4 nativeValue8=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000001u,0x00000002u,0x00000003u)))));r0.yzw=nativeValue8.yzw;
vec4 nativeValue9=sourceLoad_t0(floatBitsToUint((r0).yyyy)).xyzw;r2.xyzw=nativeValue9.xyzw;
vec4 nativeValue10=sourceLoad_t0(floatBitsToUint((r0).zzzz)).xyzw;r3.xyzw=nativeValue10.xyzw;
vec4 nativeValue11=sourceLoad_t0(floatBitsToUint((r0).wwww)).zxyw;r4.yz=nativeValue11.yz;
vec4 nativeValue12=sourceSat((r3).wwww);r5.z=nativeValue12.z;
vec4 nativeValue13=fma((r5).zzzz,uintBitsToFloat(uvec4(0x00000000u,0xbe848473u,0x3ef1dd7fu,0x4054c1b9u)),uintBitsToFloat(uvec4(0x00000000u,0x3fa1211du,0x00000000u,0xc014c1b9u)));r0.yzw=nativeValue13.yzw;
vec4 nativeValue14=((r5).zzzz)*((r5).zzzz);r6.x=nativeValue14.x;
vec4 nativeValue15=((r0).yyyy)*((r6).xxxx);r0.y=nativeValue15.y;
vec4 nativeValue16=sourceMin((r0).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r6.w=nativeValue16.w;
vec4 nativeValue17=sourceSat((r1).wwww);r0.y=nativeValue17.y;
vec4 nativeValue18=((r0).yyyy)*(uintBitsToFloat(uvec4(0x3e961d86u,0x402c0000u,0x00000000u,0x00000000u)));r7.xy=nativeValue18.xy;
vec4 nativeValue19=fma((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f3ffef4u,0x3f3948edu)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0xbd30db6au,0xc01a523bu)));r7.zw=nativeValue19.zw;
vec4 nativeValue20=((r0).yyyy)*((r0).yyyy);r8.x=nativeValue20.x;
vec4 nativeValue21=fma((r7).wzww,(r8).xxxx,(r7).yxyy);r7.xy=nativeValue21.xy;
vec4 nativeValue22=sourceMax((r7).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r7.y=nativeValue22.y;
vec4 nativeValue23=fma((r7).yyyy,uintBitsToFloat(uvec4(0x403a5e35u,0x403a5e35u,0x403a5e35u,0x403a5e35u)),uintBitsToFloat(uvec4(0x3ecf5c29u,0x3ecf5c29u,0x3ecf5c29u,0x3ecf5c29u)));r7.y=nativeValue23.y;
vec4 nativeValue24=fma((r7).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0xbf800000u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0x3f800000u,0x00000000u,0x00000000u)));r9.xy=nativeValue24.xy;
vec4 nativeValue25=uintBitsToFloat(uvec4(greaterThanEqual((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f7fffefu,0x3f800000u))))*0xffffffffu);r7.yzw=nativeValue25.yzw;
vec4 nativeValue26=uintBitsToFloat((floatBitsToUint((r7).yyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r7.yzw=nativeValue26.yzw;
vec4 nativeValue27=((r7).zzww)+((r7).yyzw);r8.yzw=nativeValue27.yzw;
vec4 nativeValue28=((r8).yyzw)+(uintBitsToFloat(uvec4(0x00000000u,0x358637bdu,0x358637bdu,0x358637bdu)));r8.yzw=nativeValue28.yzw;
vec4 nativeValue29=((r8).yyzw)*(uintBitsToFloat(uvec4(0x00000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r8.yzw=nativeValue29.yzw;
vec4 nativeValue30=fract((r8).yyzw);r8.yzw=nativeValue30.yzw;
vec4 nativeValue31=((r8).yyzy)+((r8).yyzy);r7.yz=nativeValue31.yz;
vec4 nativeValue32=((r7).zzzz)+((r7).yyyy);r7.y=nativeValue32.y;
vec4 nativeValue33=fma((r8).wwww,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r7).yyyy);r7.y=nativeValue33.y;
vec4 nativeValue34=((r7).wwww)+((r7).yyyy);r7.y=nativeValue34.y;
vec4 nativeValue35=sourceMin((r7).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r7.y=nativeValue35.y;
vec4 nativeValue36=fma((r7).yyyy,uintBitsToFloat(uvec4(0x42480000u,0x42480000u,0x42480000u,0x00000000u)),uintBitsToFloat(uvec4(0x42480000u,0x42480000u,0x42480000u,0x00000000u)));r10.xyz=nativeValue36.xyz;
vec4 nativeValue37=uintBitsToFloat(uvec4(greaterThanEqual((r5).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f50a3d7u,0x3f800000u))))*0xffffffffu);r7.yzw=nativeValue37.yzw;
vec4 nativeValue38=uintBitsToFloat((floatBitsToUint((r7).yzyw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x3f800000u)))));r11.xyw=nativeValue38.xyw;
vec4 nativeValue39=((r11).yyww)+((r11).xxyw);r7.yzw=nativeValue39.yzw;
vec4 nativeValue40=((r7).yyzw)+(uintBitsToFloat(uvec4(0x00000000u,0x358637bdu,0x358637bdu,0x358637bdu)));r7.yzw=nativeValue40.yzw;
vec4 nativeValue41=((r7).yyzw)*(uintBitsToFloat(uvec4(0x00000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r7.yzw=nativeValue41.yzw;
vec4 nativeValue42=fract((r7).yyzw);r7.yzw=nativeValue42.yzw;
vec4 nativeValue43=((r0).zzzw)*((r7).yyyz);r0.zw=nativeValue43.zw;
vec4 nativeValue44=((r0).zzzw)*(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x40000000u,0x40000000u)));r0.zw=nativeValue44.zw;
vec4 nativeValue45=((r0).wwww)+((r0).zzzz);r0.z=nativeValue45.z;
vec4 nativeValue46=fma((r7).wwww,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r0).zzzz);r0.z=nativeValue46.z;
vec4 nativeValue47=sourceSat(fma((r11).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r0).zzzz));r0.z=nativeValue47.z;
vec4 nativeValue48=fma((r0).zzzz,uintBitsToFloat(uvec4(0x3f79999au,0x3f79999au,0x3f79999au,0x3f79999au)),uintBitsToFloat(uvec4(0x3ccccccdu,0x3ccccccdu,0x3ccccccdu,0x3ccccccdu)));r9.z=nativeValue48.z;
vec4 nativeValue49=sourceSat((r7).xxxx);r7.x=nativeValue49.x;
vec4 nativeValue50=fma((r7).xxxx,uintBitsToFloat(uvec4(0x40200000u,0x00000000u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x3f000000u,0x3f800000u,0x3f800000u,0x00000000u)));r7.xyz=nativeValue50.xyz;
vec4 nativeValue51=sourceSat((r4).yyyy);r0.z=nativeValue51.z;
vec4 nativeValue52=fma((r0).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x3e575d57u,0x40a4aaaau,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0xc084aaaau,0x00000000u)));r8.yz=nativeValue52.yz;
vec4 nativeValue53=uintBitsToFloat(uvec4(greaterThanEqual((r0).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x3f570a3du,0x3f800000u,0x00000000u))))*0xffffffffu);r11.xyz=nativeValue53.xyz;
vec4 nativeValue54=uintBitsToFloat((floatBitsToUint((r11).xyxz))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x3f800000u)))));r11.xyw=nativeValue54.xyw;
vec4 nativeValue55=((r11).ywwy)+((r11).xywx);r11.xyz=nativeValue55.xyz;
vec4 nativeValue56=((r11).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r11.xyz=nativeValue56.xyz;
vec4 nativeValue57=((r11).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r11.xyz=nativeValue57.xyz;
vec4 nativeValue58=fract((r11).xyzx);r11.xyz=nativeValue58.xyz;
vec4 nativeValue59=((r8).yyyz)*((r11).xxxy);r0.zw=nativeValue59.zw;
vec4 nativeValue60=((r0).zzzw)*(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x40000000u,0x40000000u)));r0.zw=nativeValue60.zw;
vec4 nativeValue61=((r0).wwww)+((r0).zzzz);r0.z=nativeValue61.z;
vec4 nativeValue62=fma((r11).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r0).zzzz);r0.z=nativeValue62.z;
vec4 nativeValue63=sourceSat(fma((r11).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r0).zzzz));r0.z=nativeValue63.z;
vec4 nativeValue64=fma((r0).zzzz,uintBitsToFloat(uvec4(0x3e99999au,0x3e99999au,0x3e99999au,0x3e99999au)),uintBitsToFloat(uvec4(0x3e4ccccdu,0x3e4ccccdu,0x3e4ccccdu,0x3e4ccccdu)));r0.z=nativeValue64.z;
vec4 nativeValue65=fma((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3e6f9a8du,0x3f59b014u,0xbfdccccdu)),uintBitsToFloat(uvec4(0x00000000u,0xbf06d784u,0xbfd1b4ccu,0x408e6666u)));r11.xyzw=nativeValue65.xyzw;
vec4 nativeValue66=fma((r0).yyyy,uintBitsToFloat(uvec4(0x422b6db7u,0x3e900bedu,0x3f5dca9fu,0xc06e6666u)),uintBitsToFloat(uvec4(0x00000000u,0x3f7e645eu,0x3f6beef6u,0x3f800000u)));r12.xyzw=nativeValue66.xyzw;
vec4 nativeValue67=fma((r11).wxyz,(r8).xxxx,(r12).wxyz);r11.xyzw=nativeValue67.xyzw;
vec4 nativeValue68=uintBitsToFloat(uvec4(greaterThanEqual((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3cbf24d9u,0x3f503697u,0x3f800000u))))*0xffffffffu);r12.xyzw=nativeValue68.xyzw;
vec4 nativeValue69=uintBitsToFloat((floatBitsToUint((r12).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r12.xyzw=nativeValue69.xyzw;
vec4 nativeValue70=((r12).yyzw)+((r12).xxyz);r8.yzw=nativeValue70.yzw;
vec4 nativeValue71=((r8).yyzw)+(uintBitsToFloat(uvec4(0x00000000u,0x358637bdu,0x358637bdu,0x358637bdu)));r8.yzw=nativeValue71.yzw;
vec4 nativeValue72=((r8).yyzw)*(uintBitsToFloat(uvec4(0x00000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r8.yzw=nativeValue72.yzw;
vec4 nativeValue73=fract((r8).yyzw);r8.yzw=nativeValue73.yzw;
vec4 nativeValue74=((r11).yyzw)*((r8).yyzw);r8.yzw=nativeValue74.yzw;
vec4 nativeValue75=((r8).yyzy)*(uintBitsToFloat(uvec4(0x00000000u,0x40000000u,0x40000000u,0x00000000u)));r8.yz=nativeValue75.yz;
vec4 nativeValue76=((r8).zzzz)+((r8).yyyy);r0.w=nativeValue76.w;
vec4 nativeValue77=fma((r8).wwww,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r0).wwww);r0.w=nativeValue77.w;
vec4 nativeValue78=sourceSat(fma((r12).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r0).wwww));r0.w=nativeValue78.w;
vec4 nativeValue79=fma((r0).wwww,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)),uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r0.w=nativeValue79.w;
vec4 nativeValue80=((r0).wwww)*((r0).zzzz);r9.w=nativeValue80.w;
vec4 nativeValue81=fma((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3f54eee1u,0x49742400u,0xbf9588b9u)),uintBitsToFloat(uvec4(0x00000000u,0xbf29dda0u,0x00000000u,0x3f800011u)));r12.xyzw=nativeValue81.xyzw;
vec4 nativeValue82=fma((r12).xxxy,(r8).xxxx,(r12).zzzw);r0.zw=nativeValue82.zw;
vec4 nativeValue83=uintBitsToFloat(uvec4(greaterThanEqual((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x358637bdu,0x360637bdu,0x3f800000u))))*0xffffffffu);r8.xyzw=nativeValue83.xyzw;
vec4 nativeValue84=uintBitsToFloat((floatBitsToUint((r8).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r8.xyzw=nativeValue84.xyzw;
vec4 nativeValue85=((r8).yzwy)+((r8).xyzx);r8.xyz=nativeValue85.xyz;
vec4 nativeValue86=((r8).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r8.xyz=nativeValue86.xyz;
vec4 nativeValue87=((r8).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r8.xyz=nativeValue87.xyz;
vec4 nativeValue88=fract((r8).xyzx);r8.xyz=nativeValue88.xyz;
vec4 nativeValue89=((r0).zzwz)*((r8).xxzx);r8.xz=nativeValue89.xz;
vec4 nativeValue90=((r8).xxyx)+((r8).xxyx);r0.yz=nativeValue90.yz;
vec4 nativeValue91=((r0).zzzz)+((r0).yyyy);r0.y=nativeValue91.y;
vec4 nativeValue92=sourceSat(fma((r8).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r0).yyyy));r8.x=nativeValue92.x;
vec4 nativeValue93=sourceSat((r11).xxxx);r11.x=nativeValue93.x;
vec4 nativeValue94=fma((r11).xxxx,uintBitsToFloat(uvec4(0x41980000u,0x41980000u,0x41980000u,0x41980000u)),uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r8.y=nativeValue94.y;
vec4 nativeValue95=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000009u,0x00000009u,0x00000009u,0x00000009u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).xxxx));r0.x=nativeValue95.x;
vec4 nativeValue96=uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x00000000u));r6.xyz=nativeValue96.xyz;
uint nativeUavAddress97=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress97<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress97]=(r6).xyzw;
vec4 nativeValue98=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r6.xyzw=nativeValue98.xyzw;
vec4 nativeValue99=uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x00000000u));r5.xyw=nativeValue99.xyw;
uint nativeUavAddress100=(floatBitsToUint((r6).xxxx)).x;
if(nativeUavAddress100<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress100]=(r5).xyzw;
uint nativeUavAddress101=(floatBitsToUint((r6).yyyy)).x;
if(nativeUavAddress101<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress101]=(r1).xyzw;
uint nativeUavAddress102=(floatBitsToUint((r6).zzzz)).x;
if(nativeUavAddress102<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress102]=(r2).xyzw;
vec4 nativeValue103=(r3).xxxx;r10.w=nativeValue103.w;
uint nativeUavAddress104=(floatBitsToUint((r6).wwww)).x;
if(nativeUavAddress104<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress104]=(r10).xyzw;
vec4 nativeValue105=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000005u,0x00000006u,0x00000007u,0x00000008u)))));r1.xyzw=nativeValue105.xyzw;
vec4 nativeValue106=(r3).yyyy;r7.w=nativeValue106.w;
uint nativeUavAddress107=(floatBitsToUint((r1).xxxx)).x;
if(nativeUavAddress107<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress107]=(r7).xyzw;
uint nativeUavAddress108=(floatBitsToUint((r1).yyyy)).x;
if(nativeUavAddress108<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress108]=(r9).xyzw;
vec4 nativeValue109=(r3).zzzz;r8.z=nativeValue109.z;
vec4 nativeValue110=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r8.w=nativeValue110.w;
uint nativeUavAddress111=(floatBitsToUint((r1).zzzz)).x;
if(nativeUavAddress111<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress111]=(r8).xyzw;
vec4 nativeValue112=(r3).wwww;r4.x=nativeValue112.x;
vec4 nativeValue113=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r4.w=nativeValue113.w;
uint nativeUavAddress114=(floatBitsToUint((r1).wwww)).x;
if(nativeUavAddress114<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress114]=(r4).xyzw;
}
return;
}

void main(){d2SourceCompute();}
