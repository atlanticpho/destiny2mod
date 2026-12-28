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
vec4 nativeValue5=uintBitsToFloat((floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx))<<(floatBitsToUint(uintBitsToFloat(uvec4(0x00000002u,0x00000002u,0x00000002u,0x00000002u)))&uvec4(31u)));r0.z=nativeValue5.z;
vec4 nativeValue6=uintBitsToFloat((floatBitsToUint((r0).zzzz))+(floatBitsToUint((r0).yyyy)));r0.y=nativeValue6.y;
vec4 nativeValue7=sourceLoad_t0(floatBitsToUint((r0).yyyy)).xyzw;r1.xyzw=nativeValue7.xyzw;
vec4 nativeValue8=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000001u,0x00000002u,0x00000003u)))));r0.yzw=nativeValue8.yzw;
vec4 nativeValue9=sourceLoad_t0(floatBitsToUint((r0).yyyy)).xyzw;r2.xyzw=nativeValue9.xyzw;
vec4 nativeValue10=sourceLoad_t0(floatBitsToUint((r0).zzzz)).xyzw;r3.xyzw=nativeValue10.xyzw;
vec4 nativeValue11=sourceLoad_t0(floatBitsToUint((r0).wwww)).zwxy;r4.zw=nativeValue11.zw;
vec4 nativeValue12=sourceSat((r3).wwww);r5.x=nativeValue12.x;
vec4 nativeValue13=sourceSat((r1).wwww);r0.y=nativeValue13.y;
vec4 nativeValue14=((r0).yyyy)*(uintBitsToFloat(uvec4(0x3fa58466u,0x3fa58466u,0x3fa58466u,0x3fa58466u)));r0.z=nativeValue14.z;
vec4 nativeValue15=uintBitsToFloat(uvec4(greaterThanEqual((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3f45f927u,0x3f800000u,0x3f22221du))))*0xffffffffu);r6.xyzw=nativeValue15.xyzw;
vec4 nativeValue16=uintBitsToFloat((floatBitsToUint((r6).xyxz))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x3f800000u)))));r7.xyw=nativeValue16.xyw;
vec4 nativeValue17=((r7).ywwy)+((r7).xywx);r6.xyz=nativeValue17.xyz;
vec4 nativeValue18=((r6).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r6.xyz=nativeValue18.xyz;
vec4 nativeValue19=((r6).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r6.xyz=nativeValue19.xyz;
vec4 nativeValue20=fract((r6).xyzx);r6.xyz=nativeValue20.xyz;
vec4 nativeValue21=((r0).zzzz)*((r6).xxxx);r6.x=nativeValue21.x;
vec4 nativeValue22=((r6).xxxy)*(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x40000000u,0x40000000u)));r0.zw=nativeValue22.zw;
vec4 nativeValue23=((r0).wwww)+((r0).zzzz);r0.z=nativeValue23.z;
vec4 nativeValue24=fma((r6).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r0).zzzz);r0.z=nativeValue24.z;
vec4 nativeValue25=fma((r7).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r0).zzzz);r0.z=nativeValue25.z;
vec4 nativeValue26=sourceMin((r0).zzzz,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.z=nativeValue26.z;
vec4 nativeValue27=fma((r0).zzzz,uintBitsToFloat(uvec4(0x3ea04189u,0x3ea04189u,0x3ea04189u,0x3ea04189u)),uintBitsToFloat(uvec4(0x3eb33333u,0x3eb33333u,0x3eb33333u,0x3eb33333u)));r7.x=nativeValue27.x;
vec4 nativeValue28=fma((r5).xxxx,uintBitsToFloat(uvec4(0xbf333333u,0xc02ccccdu,0x4061e1dfu,0x00000000u)),uintBitsToFloat(uvec4(0x4019999au,0x3f800000u,0xc021e1dfu,0x00000000u)));r6.xyz=nativeValue28.xyz;
vec4 nativeValue29=((r5).xxxx)*((r5).xxxx);r0.z=nativeValue29.z;
vec4 nativeValue30=sourceSat(fma((r6).xxxx,(r0).zzzz,(r6).yyyy));r0.z=nativeValue30.z;
vec4 nativeValue31=fma((r0).zzzz,uintBitsToFloat(uvec4(0x3ccccccdu,0x3ccccccdu,0x3ccccccdu,0x3ccccccdu)),uintBitsToFloat(uvec4(0x3c23d70au,0x3c23d70au,0x3c23d70au,0x3c23d70au)));r0.z=nativeValue31.z;
vec4 nativeValue32=fma((r0).yyyy,uintBitsToFloat(uvec4(0x3f99688cu,0x433be1e2u,0x40fbee8bu,0x00000000u)),uintBitsToFloat(uvec4(0xc05cf9f0u,0xc403b7eau,0xc0ef55d0u,0x00000000u)));r8.xyz=nativeValue32.xyz;
vec4 nativeValue33=fma((r0).yyyy,uintBitsToFloat(uvec4(0x404fac69u,0x43f289cau,0x41960000u,0xc0ab6db7u)),uintBitsToFloat(uvec4(0x00000000u,0xc31215ceu,0x00000000u,0x40ab6db7u)));r9.xyzw=nativeValue33.xyzw;
vec4 nativeValue34=((r0).yyyy)*((r0).yyyy);r0.w=nativeValue34.w;
vec4 nativeValue35=fma((r8).xyxx,(r0).wwww,(r9).xyxx);r6.xy=nativeValue35.xy;
vec4 nativeValue36=uintBitsToFloat(uvec4(greaterThanEqual((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3f51eb85u,0x00000000u,0x3f800000u))))*0xffffffffu);r8.xyw=nativeValue36.xyw;
vec4 nativeValue37=uintBitsToFloat((floatBitsToUint((r8).xyxw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x3f800000u)))));r8.xyw=nativeValue37.xyw;
vec4 nativeValue38=((r8).ywyy)+((r8).xyxx);r8.xy=nativeValue38.xy;
vec4 nativeValue39=((r8).xyxx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x00000000u,0x00000000u)));r8.xy=nativeValue39.xy;
vec4 nativeValue40=((r8).xyxx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x00000000u,0x00000000u)));r8.xy=nativeValue40.xy;
vec4 nativeValue41=fract((r8).xyxx);r8.xy=nativeValue41.xy;
vec4 nativeValue42=((r6).xyxx)*((r8).xyxx);r6.xy=nativeValue42.xy;
vec4 nativeValue43=((r6).xyxx)+((r6).xyxx);r6.xy=nativeValue43.xy;
vec4 nativeValue44=sourceSat(((r6).yyyy)+((r6).xxxx));r6.x=nativeValue44.x;
vec4 nativeValue45=((r0).zzzz)*((r6).xxxx);r0.z=nativeValue45.z;
vec4 nativeValue46=sourceSat(fma((C_cb0[4]).yyyy,uintBitsToFloat(uvec4(0x3e4ccccdu,0x3e4ccccdu,0x3e4ccccdu,0x3e4ccccdu)),uintBitsToFloat(uvec4(0xbf19999au,0xbf19999au,0xbf19999au,0xbf19999au))));r6.x=nativeValue46.x;
vec4 nativeValue47=fma((r6).xxxx,uintBitsToFloat(uvec4(0x3f266666u,0x3f266666u,0x3f266666u,0x3f266666u)),uintBitsToFloat(uvec4(0x3eb33333u,0x3eb33333u,0x3eb33333u,0x3eb33333u)));r6.x=nativeValue47.x;
vec4 nativeValue48=((r0).zzzz)*((r6).xxxx);r7.y=nativeValue48.y;
vec4 nativeValue49=uintBitsToFloat(uvec4(greaterThanEqual((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3d5a73b4u,0x3f503697u,0x3f800000u))))*0xffffffffu);r10.xyzw=nativeValue49.xyzw;
vec4 nativeValue50=uintBitsToFloat((floatBitsToUint((r10).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r10.xyzw=nativeValue50.xyzw;
vec4 nativeValue51=((r10).yzyw)+((r10).xyxz);r8.xyw=nativeValue51.xyw;
vec4 nativeValue52=((r8).xyxw)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x00000000u,0x358637bdu)));r8.xyw=nativeValue52.xyw;
vec4 nativeValue53=((r8).xyxw)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x00000000u,0x3f000000u)));r8.xyw=nativeValue53.xyw;
vec4 nativeValue54=fract((r8).xyxw);r8.xyw=nativeValue54.xyw;
vec4 nativeValue55=((r9).zzzw)*((r8).xxxw);r8.xw=nativeValue55.xw;
vec4 nativeValue56=((r8).xyxx)+((r8).xyxx);r6.xy=nativeValue56.xy;
vec4 nativeValue57=((r6).yyyy)+((r6).xxxx);r0.z=nativeValue57.z;
vec4 nativeValue58=fma((r8).wwww,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r0).zzzz);r0.z=nativeValue58.z;
vec4 nativeValue59=sourceMin((r0).zzzz,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.z=nativeValue59.z;
vec4 nativeValue60=((r0).zzzz)*(uintBitsToFloat(uvec4(0x40a00000u,0x40a00000u,0x40a00000u,0x40a00000u)));r7.z=nativeValue60.z;
vec4 nativeValue61=fma((r0).yyyy,uintBitsToFloat(uvec4(0xc1d95812u,0x4127f8cbu,0xbdeb0d95u,0x4155f182u)),uintBitsToFloat(uvec4(0x418ad03eu,0xc1b376f9u,0x3948472cu,0xbfb7e2d6u)));r9.xyzw=nativeValue61.xyzw;
vec4 nativeValue62=fma((r9).xyxx,(r0).wwww,(r9).zwzz);r6.xy=nativeValue62.xy;
vec4 nativeValue63=uintBitsToFloat(uvec4(greaterThanEqual((r0).yyyy,uintBitsToFloat(uvec4(0x3b5a6e76u,0x3ed70a3du,0x00000000u,0x3f800000u))))*0xffffffffu);r8.xyw=nativeValue63.xyw;
vec4 nativeValue64=uintBitsToFloat((floatBitsToUint((r8).xyxw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x3f800000u)))));r8.xyw=nativeValue64.xyw;
vec4 nativeValue65=((r8).yywy)+((r8).xxyx);r0.yz=nativeValue65.yz;
vec4 nativeValue66=((r0).yyzy)+(uintBitsToFloat(uvec4(0x00000000u,0x358637bdu,0x358637bdu,0x00000000u)));r0.yz=nativeValue66.yz;
vec4 nativeValue67=((r0).yyzy)*(uintBitsToFloat(uvec4(0x00000000u,0x3f000000u,0x3f000000u,0x00000000u)));r0.yz=nativeValue67.yz;
vec4 nativeValue68=fract((r0).yyzy);r0.yz=nativeValue68.yz;
vec4 nativeValue69=((r6).xxyx)*((r0).yyzy);r0.yz=nativeValue69.yz;
vec4 nativeValue70=((r0).yyzy)+((r0).yyzy);r0.yz=nativeValue70.yz;
vec4 nativeValue71=sourceSat(((r0).zzzz)+((r0).yyyy));r0.y=nativeValue71.y;
vec4 nativeValue72=((r0).yyyy)*(uintBitsToFloat(uvec4(0x41a00000u,0x41a00000u,0x41a00000u,0x41a00000u)));r0.y=nativeValue72.y;
vec4 nativeValue73=uintBitsToFloat(uvec4(greaterThanEqual((r5).xxxx,uintBitsToFloat(uvec4(0x3f37777du,0x3f800000u,0x00000000u,0x00000000u))))*0xffffffffu);r6.xy=nativeValue73.xy;
vec4 nativeValue74=uintBitsToFloat((floatBitsToUint((r6).xxxy))&(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x3f800000u,0x00000000u,0x3f800000u)))));r8.yw=nativeValue74.yw;
vec4 nativeValue75=((r8).wwww)+((r8).ywyy);r6.xy=nativeValue75.xy;
vec4 nativeValue76=((r6).xyxx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x00000000u,0x00000000u)));r6.xy=nativeValue76.xy;
vec4 nativeValue77=((r6).xyxx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x00000000u,0x00000000u)));r6.xy=nativeValue77.xy;
vec4 nativeValue78=fract((r6).xxyx);r9.yz=nativeValue78.yz;
vec4 nativeValue79=((r6).zzzz)*((r9).yyyy);r9.x=nativeValue79.x;
vec4 nativeValue80=((r9).xzxx)*(uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x00000000u,0x00000000u)));r6.xy=nativeValue80.xy;
vec4 nativeValue81=((r6).yyyy)+((r6).xxxx);r0.z=nativeValue81.z;
vec4 nativeValue82=sourceSat(fma((r8).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r0).zzzz));r0.z=nativeValue82.z;
vec4 nativeValue83=fma((r0).zzzz,uintBitsToFloat(uvec4(0x42440000u,0x42440000u,0x42440000u,0x42440000u)),uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.z=nativeValue83.z;
vec4 nativeValue84=((r0).zzzz)*((r0).yyyy);r7.w=nativeValue84.w;
vec4 nativeValue85=fma((r8).zzzz,(r0).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue85.y;
vec4 nativeValue86=mix(uintBitsToFloat(uvec4(0x3f000008u,0x3f000008u,0x3f000008u,0x3f000008u)),uintBitsToFloat(uvec4(0x35000000u,0x35000000u,0x35000000u,0x35000000u)),notEqual(floatBitsToUint((r6).wwww),uvec4(0u)));r0.z=nativeValue86.z;
vec4 nativeValue87=sourceSat(vec4(dot(((r0).zzzz).xy,((r0).yyyy).xy)));r0.y=nativeValue87.y;
vec4 nativeValue88=fma((r0).yyyy,uintBitsToFloat(uvec4(0x3dc9fe88u,0x3dc1d3abu,0xbe8f4624u,0x00000000u)),uintBitsToFloat(uvec4(0x3e1f822cu,0x3dedf8b1u,0x3f800000u,0x00000000u)));r6.xyz=nativeValue88.xyz;
vec4 nativeValue89=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000007u,0x00000007u,0x00000007u,0x00000007u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).xxxx));r0.x=nativeValue89.x;
vec4 nativeValue90=uintBitsToFloat(uvec4(0x00000000u,0x3e800000u,0x00000000u,0x00000000u));r5.yz=nativeValue90.yz;
uint nativeUavAddress91=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress91<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress91]=(r5).yyxz;
vec4 nativeValue92=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r8.xyzw=nativeValue92.xyzw;
uint nativeUavAddress93=(floatBitsToUint((r8).xxxx)).x;
if(nativeUavAddress93<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress93]=(r1).xyzw;
uint nativeUavAddress94=(floatBitsToUint((r8).yyyy)).x;
if(nativeUavAddress94<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress94]=(r2).xyzw;
vec4 nativeValue95=(r3).xxxx;r6.w=nativeValue95.w;
uint nativeUavAddress96=(floatBitsToUint((r8).zzzz)).x;
if(nativeUavAddress96<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress96]=(r6).xyzw;
vec4 nativeValue97=(r3).yyyy;r5.w=nativeValue97.w;
uint nativeUavAddress98=(floatBitsToUint((r8).wwww)).x;
if(nativeUavAddress98<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress98]=(r5).xzwx;
vec4 nativeValue99=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000005u,0x00000006u,0x00000000u)))));r0.yz=nativeValue99.yz;
uint nativeUavAddress100=(floatBitsToUint((r0).yyyy)).x;
if(nativeUavAddress100<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress100]=(r7).xyzw;
vec4 nativeValue101=(r3).zwzz;r4.xy=nativeValue101.xy;
uint nativeUavAddress102=(floatBitsToUint((r0).zzzz)).x;
if(nativeUavAddress102<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress102]=(r4).xyzw;
}
return;
}

void main(){d2SourceCompute();}
