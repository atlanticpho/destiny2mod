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
vec4 nativeValue5=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000006u,0x00000006u,0x00000006u,0x00000006u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).yyyy));r0.y=nativeValue5.y;
vec4 nativeValue6=sourceLoad_t0(floatBitsToUint((r0).yyyy)).xyzw;r1.xyzw=nativeValue6.xyzw;
vec4 nativeValue7=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r2.xyzw=nativeValue7.xyzw;
vec4 nativeValue8=sourceLoad_t0(floatBitsToUint((r2).xxxx)).xyzw;r3.xyzw=nativeValue8.xyzw;
vec4 nativeValue9=sourceLoad_t0(floatBitsToUint((r2).yyyy)).xyzw;r4.xyzw=nativeValue9.xyzw;
vec4 nativeValue10=sourceLoad_t0(floatBitsToUint((r2).zzzz)).yzwx;r5.xyzw=nativeValue10.xyzw;
vec4 nativeValue11=sourceLoad_t0(floatBitsToUint((r2).wwww)).yzwx;r2.xyzw=nativeValue11.xyzw;
vec4 nativeValue12=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000005u,0x00000005u,0x00000005u,0x00000005u)))));r0.y=nativeValue12.y;
vec4 nativeValue13=sourceLoad_t0(floatBitsToUint((r0).yyyy)).yxzw;r6.xy=nativeValue13.xy;
vec4 nativeValue14=fma((r5).xyzx,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x00000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x00000000u)));r7.xyz=nativeValue14.xyz;
vec4 nativeValue15=sourceSat((r2).wwxz);r0.yzw=nativeValue15.yzw;
vec4 nativeValue16=fma((r0).yyyy,uintBitsToFloat(uvec4(0x3fd02d06u,0x3d95daadu,0x3fd4d656u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0x3ef13900u,0xbf29acacu,0x00000000u)));r8.xyz=nativeValue16.xyz;
vec4 nativeValue17=uintBitsToFloat(uvec4(greaterThanEqual((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3e9b4e77u,0x3f369cfeu,0x3f800000u))))*0xffffffffu);r9.xyzw=nativeValue17.xyzw;
vec4 nativeValue18=uintBitsToFloat((floatBitsToUint((r9).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r9.xyzw=nativeValue18.xyzw;
vec4 nativeValue19=((r9).yzwy)+((r9).xyzx);r9.xyz=nativeValue19.xyz;
vec4 nativeValue20=((r9).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r9.xyz=nativeValue20.xyz;
vec4 nativeValue21=((r9).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r9.xyz=nativeValue21.xyz;
vec4 nativeValue22=fract((r9).xyzx);r9.xyz=nativeValue22.xyz;
vec4 nativeValue23=((r8).xyzx)*((r9).xyzx);r8.xyz=nativeValue23.xyz;
vec4 nativeValue24=((r8).xyxx)*(uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x00000000u,0x00000000u)));r8.xy=nativeValue24.xy;
vec4 nativeValue25=((r8).yyyy)+((r8).xxxx);r8.x=nativeValue25.x;
vec4 nativeValue26=fma((r8).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r8).xxxx);r8.x=nativeValue26.x;
vec4 nativeValue27=sourceSat(fma((r9).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r8).xxxx));r8.x=nativeValue27.x;
vec4 nativeValue28=fma((r8).xxxx,uintBitsToFloat(uvec4(0xbf666666u,0x3f666666u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x3f800000u,0x3dcccccdu,0x3f800000u,0x00000000u)));r8.xyz=nativeValue28.xyz;
vec4 nativeValue29=fma((r0).zzyy,uintBitsToFloat(uvec4(0x3e575d57u,0x40a4aaaau,0x429f4ee4u,0xbeb0e3ceu)),uintBitsToFloat(uvec4(0x00000000u,0xc084aaaau,0xc20ba51du,0x3faa1123u)));r9.xyzw=nativeValue29.xyzw;
vec4 nativeValue30=uintBitsToFloat(uvec4(greaterThanEqual((r0).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x3f570a3du,0x3f800000u,0x00000000u))))*0xffffffffu);r10.xyz=nativeValue30.xyz;
vec4 nativeValue31=uintBitsToFloat((floatBitsToUint((r10).xyxz))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x3f800000u)))));r10.xyw=nativeValue31.xyw;
vec4 nativeValue32=((r10).ywwy)+((r10).xywx);r10.xyz=nativeValue32.xyz;
vec4 nativeValue33=((r10).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r10.xyz=nativeValue33.xyz;
vec4 nativeValue34=((r10).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r10.xyz=nativeValue34.xyz;
vec4 nativeValue35=fract((r10).xyzx);r10.xyz=nativeValue35.xyz;
vec4 nativeValue36=((r9).xyxx)*((r10).xyxx);r9.xy=nativeValue36.xy;
vec4 nativeValue37=((r9).xyxx)*(uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x00000000u,0x00000000u)));r9.xy=nativeValue37.xy;
vec4 nativeValue38=((r9).yyyy)+((r9).xxxx);r0.z=nativeValue38.z;
vec4 nativeValue39=fma((r10).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r0).zzzz);r0.z=nativeValue39.z;
vec4 nativeValue40=sourceSat(fma((r10).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r0).zzzz));r0.z=nativeValue40.z;
vec4 nativeValue41=fma((r0).zzzz,uintBitsToFloat(uvec4(0x3b83126eu,0x3b83126eu,0x3b83126eu,0x3b83126eu)),uintBitsToFloat(uvec4(0x3a83126fu,0x3a83126fu,0x3a83126fu,0x3a83126fu)));r0.z=nativeValue41.z;
vec4 nativeValue42=sourceSat((r4).xxxx);r9.x=nativeValue42.x;
vec4 nativeValue43=fma((r9).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x408b0822u,0x4081af2du,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0xc020357au,0xc0e5a633u,0x00000000u)));r10.xyz=nativeValue43.xyz;
vec4 nativeValue44=fma((r9).xxxx,uintBitsToFloat(uvec4(0x422b6db7u,0x3ebbd5bbu,0x40157f99u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0x3f7e24abu,0x3f49b9b6u,0x00000000u)));r11.xyz=nativeValue44.xyz;
vec4 nativeValue45=((r9).xxxx)*((r9).xxxx);r9.y=nativeValue45.y;
vec4 nativeValue46=fma((r10).xyzx,(r9).yyyy,(r11).xyzx);r10.xyz=nativeValue46.xyz;
vec4 nativeValue47=uintBitsToFloat(uvec4(greaterThanEqual((r9).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x3cbf24d9u,0x3e53a084u,0x3f800000u))))*0xffffffffu);r11.xyzw=nativeValue47.xyzw;
vec4 nativeValue48=uintBitsToFloat((floatBitsToUint((r11).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r11.xyzw=nativeValue48.xyzw;
vec4 nativeValue49=((r11).yzwy)+((r11).xyzx);r11.xyz=nativeValue49.xyz;
vec4 nativeValue50=((r11).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r11.xyz=nativeValue50.xyz;
vec4 nativeValue51=((r11).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r11.xyz=nativeValue51.xyz;
vec4 nativeValue52=fract((r11).xyzx);r11.xyz=nativeValue52.xyz;
vec4 nativeValue53=((r10).xyzx)*((r11).xyzx);r10.xyz=nativeValue53.xyz;
vec4 nativeValue54=((r10).xyxx)+((r10).xyxx);r10.xy=nativeValue54.xy;
vec4 nativeValue55=((r10).yyyy)+((r10).xxxx);r10.x=nativeValue55.x;
vec4 nativeValue56=sourceSat(fma((r10).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r10).xxxx));r10.x=nativeValue56.x;
vec4 nativeValue57=fma((r10).xxxx,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)),uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r10.x=nativeValue57.x;
vec4 nativeValue58=((r0).zzzz)*((r10).xxxx);r0.z=nativeValue58.z;
vec4 nativeValue59=sourceSat(fma((r3).wwww,uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)),uintBitsToFloat(uvec4(0xbe800000u,0xbe800000u,0xbe800000u,0xbe800000u))));r10.x=nativeValue59.x;
vec4 nativeValue60=fma((r10).xxxx,uintBitsToFloat(uvec4(0x3f666666u,0x3f666666u,0x3f666666u,0x3f666666u)),uintBitsToFloat(uvec4(0x3dcccccdu,0x3dcccccdu,0x3dcccccdu,0x3dcccccdu)));r10.x=nativeValue60.x;
vec4 nativeValue61=((r0).zzzz)*((r10).xxxx);r10.w=nativeValue61.w;
vec4 nativeValue62=fma((r9).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x3f8889b9u,0x41109b0eu,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0xbf9508bcu,0xc19573d1u,0x00000000u)));r11.xyz=nativeValue62.xyz;
vec4 nativeValue63=fma((r9).xxxx,uintBitsToFloat(uvec4(0x422b6db7u,0x3e9e95b8u,0x41263e8du,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0x3f7e4f01u,0xbf3f1fbcu,0x00000000u)));r12.xyz=nativeValue63.xyz;
vec4 nativeValue64=fma((r11).xyzx,(r9).yyyy,(r12).xyzx);r11.xyz=nativeValue64.xyz;
vec4 nativeValue65=uintBitsToFloat(uvec4(greaterThanEqual((r9).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x3cbf24d9u,0x3ec962f1u,0x3f800000u))))*0xffffffffu);r12.xyzw=nativeValue65.xyzw;
vec4 nativeValue66=uintBitsToFloat((floatBitsToUint((r12).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r12.xyzw=nativeValue66.xyzw;
vec4 nativeValue67=((r12).yzwy)+((r12).xyzx);r12.xyz=nativeValue67.xyz;
vec4 nativeValue68=((r12).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r12.xyz=nativeValue68.xyz;
vec4 nativeValue69=((r12).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r12.xyz=nativeValue69.xyz;
vec4 nativeValue70=fract((r12).xyzx);r12.xyz=nativeValue70.xyz;
vec4 nativeValue71=((r11).xyzx)*((r12).xyzx);r11.xyz=nativeValue71.xyz;
vec4 nativeValue72=((r11).xyxx)+((r11).xyxx);r9.xy=nativeValue72.xy;
vec4 nativeValue73=((r9).yyyy)+((r9).xxxx);r0.z=nativeValue73.z;
vec4 nativeValue74=sourceSat(fma((r11).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r0).zzzz));r11.x=nativeValue74.x;
vec4 nativeValue75=fma((r0).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0xbfcf776cu,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x3f800000u,0x3f233e79u,0x00000000u,0x00000000u)));r9.xy=nativeValue75.xy;
vec4 nativeValue76=((r0).yyyy)*((r0).yyyy);r0.z=nativeValue76.z;
vec4 nativeValue77=fma((r9).zwzz,(r0).zzzz,(r9).xyxx);r9.xy=nativeValue77.xy;
vec4 nativeValue78=uintBitsToFloat(uvec4(greaterThanEqual((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3e851eb8u,0x3f800000u,0x00000000u))))*0xffffffffu);r12.xyz=nativeValue78.xyz;
vec4 nativeValue79=uintBitsToFloat((floatBitsToUint((r12).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r12.xyz=nativeValue79.xyz;
vec4 nativeValue80=((r12).yyyz)+((r12).xxxy);r9.zw=nativeValue80.zw;
vec4 nativeValue81=((r9).zzzw)+(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x358637bdu,0x358637bdu)));r9.zw=nativeValue81.zw;
vec4 nativeValue82=((r9).zzzw)*(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f000000u,0x3f000000u)));r9.zw=nativeValue82.zw;
vec4 nativeValue83=fract((r9).zzzw);r9.zw=nativeValue83.zw;
vec4 nativeValue84=((r9).xyxx)*((r9).zwzz);r9.xy=nativeValue84.xy;
vec4 nativeValue85=((r9).xyxx)+((r9).xyxx);r9.xy=nativeValue85.xy;
vec4 nativeValue86=sourceSat(((r9).yyyy)+((r9).xxxx));r0.z=nativeValue86.z;
vec4 nativeValue87=fma((r0).zzzz,uintBitsToFloat(uvec4(0x43660000u,0x43660000u,0x43660000u,0x43660000u)),uintBitsToFloat(uvec4(0x41a00000u,0x41a00000u,0x41a00000u,0x41a00000u)));r11.y=nativeValue87.y;
vec4 nativeValue88=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000009u,0x00000009u,0x00000009u,0x00000009u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).xxxx));r0.x=nativeValue88.x;
uint nativeUavAddress89=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress89<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress89]=(r1).xyzw;
vec4 nativeValue90=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r1.xyzw=nativeValue90.xyzw;
uint nativeUavAddress91=(floatBitsToUint((r1).xxxx)).x;
if(nativeUavAddress91<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress91]=(r3).xyzw;
vec4 nativeValue92=(r4).xxxx;r7.w=nativeValue92.w;
uint nativeUavAddress93=(floatBitsToUint((r1).yyyy)).x;
if(nativeUavAddress93<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress93]=(r7).xyzw;
vec4 nativeValue94=(r4).yyyy;r8.w=nativeValue94.w;
uint nativeUavAddress95=(floatBitsToUint((r1).zzzz)).x;
if(nativeUavAddress95<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress95]=(r8).xyzw;
vec4 nativeValue96=(r4).zwzz;r10.xy=nativeValue96.xy;
vec4 nativeValue97=(r0).yyyy;r10.z=nativeValue97.z;
uint nativeUavAddress98=(floatBitsToUint((r1).wwww)).x;
if(nativeUavAddress98<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress98]=(r10).xyzw;
vec4 nativeValue99=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000005u,0x00000006u,0x00000007u,0x00000008u)))));r1.xyzw=nativeValue99.xyzw;
vec4 nativeValue100=(r5).wwww;r11.z=nativeValue100.z;
vec4 nativeValue101=(r0).wwww;r11.w=nativeValue101.w;
uint nativeUavAddress102=(floatBitsToUint((r1).xxxx)).x;
if(nativeUavAddress102<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress102]=(r11).xyzw;
vec4 nativeValue103=(r2).wwww;r5.w=nativeValue103.w;
uint nativeUavAddress104=(floatBitsToUint((r1).yyyy)).x;
if(nativeUavAddress104<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress104]=(r5).xyzw;
vec4 nativeValue105=(r6).yyyy;r2.w=nativeValue105.w;
uint nativeUavAddress106=(floatBitsToUint((r1).zzzz)).x;
if(nativeUavAddress106<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress106]=(r2).xyzw;
vec4 nativeValue107=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r6.yzw=nativeValue107.yzw;
uint nativeUavAddress108=(floatBitsToUint((r1).wwww)).x;
if(nativeUavAddress108<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress108]=(r6).xyzw;
}
return;
}

void main(){d2SourceCompute();}
