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
vec4 nativeValue9=sourceLoad_t0(floatBitsToUint((r2).yyyy)).xyzw;r4.xyzw=nativeValue9.xyzw;
vec4 nativeValue10=sourceLoad_t0(floatBitsToUint((r2).zzzz)).yzwx;r5.xyzw=nativeValue10.xyzw;
vec4 nativeValue11=sourceLoad_t0(floatBitsToUint((r2).wwww)).yzwx;r2.xyzw=nativeValue11.xyzw;
vec4 nativeValue12=fma((r5).xyzx,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x00000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x00000000u)));r6.xyz=nativeValue12.xyz;
vec4 nativeValue13=sourceSat((r2).wwxz);r0.yzw=nativeValue13.yzw;
vec4 nativeValue14=fma((r0).yyyy,uintBitsToFloat(uvec4(0x3fd02d06u,0x3d95daadu,0x3fd4d656u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0x3ef13900u,0xbf29acacu,0x00000000u)));r7.xyz=nativeValue14.xyz;
vec4 nativeValue15=uintBitsToFloat(uvec4(greaterThanEqual((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3e9b4e77u,0x3f369cfeu,0x3f800000u))))*0xffffffffu);r8.xyzw=nativeValue15.xyzw;
vec4 nativeValue16=uintBitsToFloat((floatBitsToUint((r8).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r8.xyzw=nativeValue16.xyzw;
vec4 nativeValue17=((r8).yzwy)+((r8).xyzx);r8.xyz=nativeValue17.xyz;
vec4 nativeValue18=((r8).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r8.xyz=nativeValue18.xyz;
vec4 nativeValue19=((r8).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r8.xyz=nativeValue19.xyz;
vec4 nativeValue20=fract((r8).xyzx);r8.xyz=nativeValue20.xyz;
vec4 nativeValue21=((r7).xyzx)*((r8).xyzx);r7.xyz=nativeValue21.xyz;
vec4 nativeValue22=((r7).xyxx)*(uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x00000000u,0x00000000u)));r7.xy=nativeValue22.xy;
vec4 nativeValue23=((r7).yyyy)+((r7).xxxx);r7.x=nativeValue23.x;
vec4 nativeValue24=fma((r7).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r7).xxxx);r7.x=nativeValue24.x;
vec4 nativeValue25=sourceSat(fma((r8).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r7).xxxx));r7.x=nativeValue25.x;
vec4 nativeValue26=fma((r7).xxxx,uintBitsToFloat(uvec4(0xbf666666u,0x3f666666u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x3f800000u,0x3dcccccdu,0x3f800000u,0x00000000u)));r7.xyz=nativeValue26.xyz;
vec4 nativeValue27=fma((r0).zzyy,uintBitsToFloat(uvec4(0x3e575d57u,0x40a4aaaau,0x429f4ee4u,0xbeb0e3ceu)),uintBitsToFloat(uvec4(0x00000000u,0xc084aaaau,0xc20ba51du,0x3faa1123u)));r8.xyzw=nativeValue27.xyzw;
vec4 nativeValue28=uintBitsToFloat(uvec4(greaterThanEqual((r0).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x3f570a3du,0x3f800000u,0x00000000u))))*0xffffffffu);r9.xyz=nativeValue28.xyz;
vec4 nativeValue29=uintBitsToFloat((floatBitsToUint((r9).xyxz))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x3f800000u)))));r9.xyw=nativeValue29.xyw;
vec4 nativeValue30=((r9).ywwy)+((r9).xywx);r9.xyz=nativeValue30.xyz;
vec4 nativeValue31=((r9).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r9.xyz=nativeValue31.xyz;
vec4 nativeValue32=((r9).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r9.xyz=nativeValue32.xyz;
vec4 nativeValue33=fract((r9).xyzx);r9.xyz=nativeValue33.xyz;
vec4 nativeValue34=((r8).xyxx)*((r9).xyxx);r8.xy=nativeValue34.xy;
vec4 nativeValue35=((r8).xyxx)*(uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x00000000u,0x00000000u)));r8.xy=nativeValue35.xy;
vec4 nativeValue36=((r8).yyyy)+((r8).xxxx);r0.z=nativeValue36.z;
vec4 nativeValue37=fma((r9).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r0).zzzz);r0.z=nativeValue37.z;
vec4 nativeValue38=sourceSat(fma((r9).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r0).zzzz));r0.z=nativeValue38.z;
vec4 nativeValue39=fma((r0).zzzz,uintBitsToFloat(uvec4(0x3ba3d70au,0x3ba3d70au,0x3ba3d70au,0x3ba3d70au)),uintBitsToFloat(uvec4(0x3ba3d70au,0x3ba3d70au,0x3ba3d70au,0x3ba3d70au)));r0.z=nativeValue39.z;
vec4 nativeValue40=sourceSat((r4).xxxx);r8.x=nativeValue40.x;
vec4 nativeValue41=fma((r8).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x408b0822u,0x4081af2du,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0xc020357au,0xc0e5a633u,0x00000000u)));r9.xyz=nativeValue41.xyz;
vec4 nativeValue42=fma((r8).xxxx,uintBitsToFloat(uvec4(0x422b6db7u,0x3ebbd5bbu,0x40157f99u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0x3f7e24abu,0x3f49b9b6u,0x00000000u)));r10.xyz=nativeValue42.xyz;
vec4 nativeValue43=((r8).xxxx)*((r8).xxxx);r8.y=nativeValue43.y;
vec4 nativeValue44=fma((r9).xyzx,(r8).yyyy,(r10).xyzx);r9.xyz=nativeValue44.xyz;
vec4 nativeValue45=uintBitsToFloat(uvec4(greaterThanEqual((r8).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x3cbf24d9u,0x3e53a084u,0x3f800000u))))*0xffffffffu);r10.xyzw=nativeValue45.xyzw;
vec4 nativeValue46=uintBitsToFloat((floatBitsToUint((r10).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r10.xyzw=nativeValue46.xyzw;
vec4 nativeValue47=((r10).yzwy)+((r10).xyzx);r10.xyz=nativeValue47.xyz;
vec4 nativeValue48=((r10).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r10.xyz=nativeValue48.xyz;
vec4 nativeValue49=((r10).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r10.xyz=nativeValue49.xyz;
vec4 nativeValue50=fract((r10).xyzx);r10.xyz=nativeValue50.xyz;
vec4 nativeValue51=((r9).xyzx)*((r10).xyzx);r9.xyz=nativeValue51.xyz;
vec4 nativeValue52=((r9).xyxx)+((r9).xyxx);r9.xy=nativeValue52.xy;
vec4 nativeValue53=((r9).yyyy)+((r9).xxxx);r9.x=nativeValue53.x;
vec4 nativeValue54=sourceSat(fma((r9).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r9).xxxx));r9.x=nativeValue54.x;
vec4 nativeValue55=fma((r9).xxxx,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)),uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r9.x=nativeValue55.x;
vec4 nativeValue56=((r0).zzzz)*((r9).xxxx);r0.z=nativeValue56.z;
vec4 nativeValue57=sourceSat(fma((r3).wwww,uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)),uintBitsToFloat(uvec4(0xbe800000u,0xbe800000u,0xbe800000u,0xbe800000u))));r9.x=nativeValue57.x;
vec4 nativeValue58=fma((r9).xxxx,uintBitsToFloat(uvec4(0x3f666666u,0x3f666666u,0x3f666666u,0x3f666666u)),uintBitsToFloat(uvec4(0x3dcccccdu,0x3dcccccdu,0x3dcccccdu,0x3dcccccdu)));r9.x=nativeValue58.x;
vec4 nativeValue59=((r0).zzzz)*((r9).xxxx);r9.w=nativeValue59.w;
vec4 nativeValue60=fma((r8).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x3f8889b9u,0x41109b0eu,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0xbf9508bcu,0xc19573d1u,0x00000000u)));r10.xyz=nativeValue60.xyz;
vec4 nativeValue61=fma((r8).xxxx,uintBitsToFloat(uvec4(0x422b6db7u,0x3e9e95b8u,0x41263e8du,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0x3f7e4f01u,0xbf3f1fbcu,0x00000000u)));r11.xyz=nativeValue61.xyz;
vec4 nativeValue62=fma((r10).xyzx,(r8).yyyy,(r11).xyzx);r10.xyz=nativeValue62.xyz;
vec4 nativeValue63=uintBitsToFloat(uvec4(greaterThanEqual((r8).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x3cbf24d9u,0x3ec962f1u,0x3f800000u))))*0xffffffffu);r11.xyzw=nativeValue63.xyzw;
vec4 nativeValue64=uintBitsToFloat((floatBitsToUint((r11).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r11.xyzw=nativeValue64.xyzw;
vec4 nativeValue65=((r11).yzwy)+((r11).xyzx);r11.xyz=nativeValue65.xyz;
vec4 nativeValue66=((r11).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r11.xyz=nativeValue66.xyz;
vec4 nativeValue67=((r11).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r11.xyz=nativeValue67.xyz;
vec4 nativeValue68=fract((r11).xyzx);r11.xyz=nativeValue68.xyz;
vec4 nativeValue69=((r10).xyzx)*((r11).xyzx);r10.xyz=nativeValue69.xyz;
vec4 nativeValue70=((r10).xyxx)+((r10).xyxx);r8.xy=nativeValue70.xy;
vec4 nativeValue71=((r8).yyyy)+((r8).xxxx);r0.z=nativeValue71.z;
vec4 nativeValue72=sourceSat(fma((r10).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r0).zzzz));r10.x=nativeValue72.x;
vec4 nativeValue73=fma((r0).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0xbfcf776cu,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x3f800000u,0x3f233e79u,0x00000000u,0x00000000u)));r8.xy=nativeValue73.xy;
vec4 nativeValue74=((r0).yyyy)*((r0).yyyy);r0.z=nativeValue74.z;
vec4 nativeValue75=fma((r8).zwzz,(r0).zzzz,(r8).xyxx);r8.xy=nativeValue75.xy;
vec4 nativeValue76=uintBitsToFloat(uvec4(greaterThanEqual((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3e851eb8u,0x3f800000u,0x00000000u))))*0xffffffffu);r11.xyz=nativeValue76.xyz;
vec4 nativeValue77=uintBitsToFloat((floatBitsToUint((r11).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r11.xyz=nativeValue77.xyz;
vec4 nativeValue78=((r11).yyyz)+((r11).xxxy);r8.zw=nativeValue78.zw;
vec4 nativeValue79=((r8).zzzw)+(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x358637bdu,0x358637bdu)));r8.zw=nativeValue79.zw;
vec4 nativeValue80=((r8).zzzw)*(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f000000u,0x3f000000u)));r8.zw=nativeValue80.zw;
vec4 nativeValue81=fract((r8).zzzw);r8.zw=nativeValue81.zw;
vec4 nativeValue82=((r8).xyxx)*((r8).zwzz);r8.xy=nativeValue82.xy;
vec4 nativeValue83=((r8).xyxx)+((r8).xyxx);r8.xy=nativeValue83.xy;
vec4 nativeValue84=sourceSat(((r8).yyyy)+((r8).xxxx));r0.z=nativeValue84.z;
vec4 nativeValue85=fma((r0).zzzz,uintBitsToFloat(uvec4(0x42c60000u,0x42c60000u,0x42c60000u,0x42c60000u)),uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r10.y=nativeValue85.y;
vec4 nativeValue86=uintBitsToFloat((floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx))<<(floatBitsToUint(uintBitsToFloat(uvec4(0x00000003u,0x00000003u,0x00000003u,0x00000003u)))&uvec4(31u)));r0.z=nativeValue86.z;
vec4 nativeValue87=uintBitsToFloat((floatBitsToUint((r0).zzzz))+(floatBitsToUint((r0).xxxx)));r0.x=nativeValue87.x;
uint nativeUavAddress88=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress88<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress88]=(r1).xyzw;
vec4 nativeValue89=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r1.xyzw=nativeValue89.xyzw;
uint nativeUavAddress90=(floatBitsToUint((r1).xxxx)).x;
if(nativeUavAddress90<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress90]=(r3).xyzw;
vec4 nativeValue91=(r4).xxxx;r6.w=nativeValue91.w;
uint nativeUavAddress92=(floatBitsToUint((r1).yyyy)).x;
if(nativeUavAddress92<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress92]=(r6).xyzw;
vec4 nativeValue93=(r4).yyyy;r7.w=nativeValue93.w;
uint nativeUavAddress94=(floatBitsToUint((r1).zzzz)).x;
if(nativeUavAddress94<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress94]=(r7).xyzw;
vec4 nativeValue95=(r4).zwzz;r9.xy=nativeValue95.xy;
vec4 nativeValue96=(r0).yyyy;r9.z=nativeValue96.z;
uint nativeUavAddress97=(floatBitsToUint((r1).wwww)).x;
if(nativeUavAddress97<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress97]=(r9).xyzw;
vec4 nativeValue98=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000005u,0x00000006u,0x00000007u,0x00000000u)))));r1.xyz=nativeValue98.xyz;
vec4 nativeValue99=(r5).wwww;r10.z=nativeValue99.z;
vec4 nativeValue100=(r0).wwww;r10.w=nativeValue100.w;
uint nativeUavAddress101=(floatBitsToUint((r1).xxxx)).x;
if(nativeUavAddress101<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress101]=(r10).xyzw;
vec4 nativeValue102=(r2).wwww;r5.w=nativeValue102.w;
uint nativeUavAddress103=(floatBitsToUint((r1).yyyy)).x;
if(nativeUavAddress103<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress103]=(r5).xyzw;
vec4 nativeValue104=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.w=nativeValue104.w;
uint nativeUavAddress105=(floatBitsToUint((r1).zzzz)).x;
if(nativeUavAddress105<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress105]=(r2).xyzw;
}
return;
}

void main(){d2SourceCompute();}
