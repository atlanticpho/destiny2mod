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
vec4 nativeValue9=sourceLoad_t0(floatBitsToUint((r2).yyyy)).ywxz;r4.yw=nativeValue9.yw;
vec4 nativeValue10=sourceLoad_t0(floatBitsToUint((r2).zzzz)).yxwz;r0.yz=nativeValue10.yz;
vec4 nativeValue11=sourceLoad_t0(floatBitsToUint((r2).wwww)).yzxw;r2.xyz=nativeValue11.xyz;
vec4 nativeValue12=sourceSat((r3).wwww);r0.w=nativeValue12.w;
vec4 nativeValue13=-((r0).wwww);r5.x=nativeValue13.x;
vec4 nativeValue14=sourceSat((r2).zxzz);r6.xy=nativeValue14.xy;
vec4 nativeValue15=fma((r6).xxxx,uintBitsToFloat(uvec4(0x3f1c28f6u,0x48d8d8d8u,0x3efae169u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0xc858d8c4u,0x3f028f4bu,0x00000000u)));r7.xyz=nativeValue15.xyz;
vec4 nativeValue16=uintBitsToFloat(uvec4(greaterThanEqual((r6).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x3f000000u,0x3f000011u,0x3f800000u))))*0xffffffffu);r8.xyzw=nativeValue16.xyzw;
vec4 nativeValue17=uintBitsToFloat((floatBitsToUint((r8).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r8.xyzw=nativeValue17.xyzw;
vec4 nativeValue18=((r8).yzwy)+((r8).xyzx);r8.xyz=nativeValue18.xyz;
vec4 nativeValue19=((r8).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r8.xyz=nativeValue19.xyz;
vec4 nativeValue20=((r8).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r8.xyz=nativeValue20.xyz;
vec4 nativeValue21=fract((r8).xyzx);r8.xyz=nativeValue21.xyz;
vec4 nativeValue22=((r7).xyzx)*((r8).xyzx);r7.xyz=nativeValue22.xyz;
vec4 nativeValue23=((r7).xyxx)*(uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x00000000u,0x00000000u)));r7.xy=nativeValue23.xy;
vec4 nativeValue24=((r7).yyyy)+((r7).xxxx);r7.x=nativeValue24.x;
vec4 nativeValue25=fma((r7).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r7).xxxx);r7.x=nativeValue25.x;
vec4 nativeValue26=sourceSat(fma((r8).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r7).xxxx));r7.x=nativeValue26.x;
vec4 nativeValue27=fma((r7).xxxx,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r5.y=nativeValue27.y;
vec4 nativeValue28=fma((r0).wwww,uintBitsToFloat(uvec4(0xc0276e72u,0x406282f9u,0x406b5ad5u,0x40ee9025u)),uintBitsToFloat(uvec4(0xc00456a3u,0xc126d162u,0x00000000u,0xbf1176deu)));r7.xyzw=nativeValue28.xyzw;
vec4 nativeValue29=((r0).wwww)*((r0).wwww);r8.x=nativeValue29.x;
vec4 nativeValue30=fma((r7).xyxx,(r8).xxxx,(r7).zwzz);r7.xy=nativeValue30.xy;
vec4 nativeValue31=uintBitsToFloat(uvec4(greaterThanEqual((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3ef0a3d7u,0x3f800000u))))*0xffffffffu);r8.yzw=nativeValue31.yzw;
vec4 nativeValue32=uintBitsToFloat((floatBitsToUint((r8).yyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r8.yzw=nativeValue32.yzw;
vec4 nativeValue33=((r8).zzzw)+((r8).yyyz);r7.zw=nativeValue33.zw;
vec4 nativeValue34=((r7).zzzw)+(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x358637bdu,0x358637bdu)));r7.zw=nativeValue34.zw;
vec4 nativeValue35=((r7).zzzw)*(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f000000u,0x3f000000u)));r7.zw=nativeValue35.zw;
vec4 nativeValue36=fract((r7).zzzw);r7.zw=nativeValue36.zw;
vec4 nativeValue37=((r7).xyxx)*((r7).zwzz);r7.xy=nativeValue37.xy;
vec4 nativeValue38=((r7).xyxx)+((r7).xyxx);r7.xy=nativeValue38.xy;
vec4 nativeValue39=sourceSat(((r7).yyyy)+((r7).xxxx));r7.x=nativeValue39.x;
vec4 nativeValue40=fma((r7).xxxx,uintBitsToFloat(uvec4(0x3f266666u,0x3f266666u,0x3f266666u,0x3f266666u)),uintBitsToFloat(uvec4(0x3eb33333u,0x3eb33333u,0x3eb33333u,0x3eb33333u)));r7.x=nativeValue40.x;
vec4 nativeValue41=fma((r6).yyyx,uintBitsToFloat(uvec4(0x3f317e46u,0x48af157bu,0x3f147af2u,0xbfa34f72u)),uintBitsToFloat(uvec4(0x00000000u,0xc82f1565u,0x3ed70a1cu,0x40634f72u)));r9.xyzw=nativeValue41.xyzw;
vec4 nativeValue42=uintBitsToFloat(uvec4(greaterThanEqual((r6).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3f000000u,0x3f000011u,0x3f800000u))))*0xffffffffu);r10.xyzw=nativeValue42.xyzw;
vec4 nativeValue43=uintBitsToFloat((floatBitsToUint((r10).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r10.xyzw=nativeValue43.xyzw;
vec4 nativeValue44=((r10).yyzw)+((r10).xxyz);r8.yzw=nativeValue44.yzw;
vec4 nativeValue45=((r8).yyzw)+(uintBitsToFloat(uvec4(0x00000000u,0x358637bdu,0x358637bdu,0x358637bdu)));r8.yzw=nativeValue45.yzw;
vec4 nativeValue46=((r8).yyzw)*(uintBitsToFloat(uvec4(0x00000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r8.yzw=nativeValue46.yzw;
vec4 nativeValue47=fract((r8).yyzw);r8.yzw=nativeValue47.yzw;
vec4 nativeValue48=((r9).xxyz)*((r8).yyzw);r8.yzw=nativeValue48.yzw;
vec4 nativeValue49=((r8).yyzy)*(uintBitsToFloat(uvec4(0x00000000u,0x40000000u,0x40000000u,0x00000000u)));r8.yz=nativeValue49.yz;
vec4 nativeValue50=((r8).zzzz)+((r8).yyyy);r6.y=nativeValue50.y;
vec4 nativeValue51=fma((r8).wwww,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r6).yyyy);r6.y=nativeValue51.y;
vec4 nativeValue52=sourceSat(fma((r10).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r6).yyyy));r6.y=nativeValue52.y;
vec4 nativeValue53=fma((r6).yyyy,uintBitsToFloat(uvec4(0x3f3851ebu,0x3f3851ebu,0x3f3851ebu,0x3f3851ebu)),uintBitsToFloat(uvec4(0x3dcccccdu,0x3dcccccdu,0x3dcccccdu,0x3dcccccdu)));r6.y=nativeValue53.y;
vec4 nativeValue54=fma((r0).wwww,uintBitsToFloat(uvec4(0x3f398698u,0xbfcdd723u,0xc05eb852u,0xc0dd1c6bu)),uintBitsToFloat(uvec4(0x402b0da6u,0x40f948c1u,0x3f800000u,0x3fdd25e5u)));r10.xyzw=nativeValue54.xyzw;
vec4 nativeValue55=fma((r10).xxyx,(r8).xxxx,(r10).zzwz);r8.yz=nativeValue55.yz;
vec4 nativeValue56=uintBitsToFloat(uvec4(greaterThanEqual((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x3f051eb8u,0x3f800000u,0x00000000u))))*0xffffffffu);r9.xyz=nativeValue56.xyz;
vec4 nativeValue57=uintBitsToFloat((floatBitsToUint((r9).xyxz))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x3f800000u)))));r10.xyw=nativeValue57.xyw;
vec4 nativeValue58=((r10).ywwy)+((r10).xywx);r9.xyz=nativeValue58.xyz;
vec4 nativeValue59=((r9).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r9.xyz=nativeValue59.xyz;
vec4 nativeValue60=((r9).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r9.xyz=nativeValue60.xyz;
vec4 nativeValue61=fract((r9).xyzx);r9.xyz=nativeValue61.xyz;
vec4 nativeValue62=((r8).yyzy)*((r9).xxyx);r8.yz=nativeValue62.yz;
vec4 nativeValue63=((r8).yyzy)*(uintBitsToFloat(uvec4(0x00000000u,0x40000000u,0x40000000u,0x00000000u)));r8.yz=nativeValue63.yz;
vec4 nativeValue64=((r8).zzzz)+((r8).yyyy);r8.y=nativeValue64.y;
vec4 nativeValue65=fma((r9).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r8).yyyy);r8.y=nativeValue65.y;
vec4 nativeValue66=sourceSat(fma((r10).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r8).yyyy));r8.y=nativeValue66.y;
vec4 nativeValue67=fma((r8).yyyy,-((r6).yyyy),(r6).yyyy);r7.y=nativeValue67.y;
vec4 nativeValue68=fma((r6).xxxx,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r7.z=nativeValue68.z;
vec4 nativeValue69=fma((r6).xxxx,uintBitsToFloat(uvec4(0x00000000u,0xc051a7b9u,0xbf9ef7bau,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0x3f800000u,0x3e77bdcfu,0x00000000u)));r8.yz=nativeValue69.yz;
vec4 nativeValue70=((r6).xxxx)*((r6).xxxx);r6.y=nativeValue70.y;
vec4 nativeValue71=sourceSat(fma((r9).wwww,(r6).yyyy,(r8).yyyy));r8.y=nativeValue71.y;
vec4 nativeValue72=fma((r8).yyyy,uintBitsToFloat(uvec4(0x3b449ba8u,0x3b449ba8u,0x3b449ba8u,0x3b449ba8u)),uintBitsToFloat(uvec4(0x3ba3d70au,0x3ba3d70au,0x3ba3d70au,0x3ba3d70au)));r8.y=nativeValue72.y;
vec4 nativeValue73=fma((r0).wwww,uintBitsToFloat(uvec4(0xc36de7c6u,0xbea46d83u,0x00000000u,0x3efe655au)),uintBitsToFloat(uvec4(0x42911f4eu,0xbf8fda73u,0x00000000u,0x3f72b8fau)));r9.xyzw=nativeValue73.xyzw;
vec4 nativeValue74=fma((r9).xyxx,(r8).xxxx,(r9).zwzz);r9.xy=nativeValue74.xy;
vec4 nativeValue75=uintBitsToFloat(uvec4(greaterThanEqual((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x3e503687u,0x3f800000u,0x00000000u))))*0xffffffffu);r10.xyz=nativeValue75.xyz;
vec4 nativeValue76=uintBitsToFloat((floatBitsToUint((r10).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r10.xyz=nativeValue76.xyz;
vec4 nativeValue77=((r10).yyyz)+((r10).xxxy);r9.zw=nativeValue77.zw;
vec4 nativeValue78=((r9).zzzw)+(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x358637bdu,0x358637bdu)));r9.zw=nativeValue78.zw;
vec4 nativeValue79=((r9).zzzw)*(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f000000u,0x3f000000u)));r9.zw=nativeValue79.zw;
vec4 nativeValue80=fract((r9).zzzw);r9.zw=nativeValue80.zw;
vec4 nativeValue81=((r9).xyxx)*((r9).zwzz);r9.xy=nativeValue81.xy;
vec4 nativeValue82=((r9).xyxx)+((r9).xyxx);r9.xy=nativeValue82.xy;
vec4 nativeValue83=sourceSat(((r9).yyyy)+((r9).xxxx));r8.w=nativeValue83.w;
vec4 nativeValue84=((r8).wwww)*((r8).yyyy);r7.w=nativeValue84.w;
vec4 nativeValue85=fma((r0).wwww,uintBitsToFloat(uvec4(0x41960000u,0xc1855555u,0x3ffdaa8bu,0xbf381d9fu)),uintBitsToFloat(uvec4(0x00000000u,0x41855555u,0xbf28ec31u,0x4006b5e9u)));r9.xyzw=nativeValue85.xyzw;
vec4 nativeValue86=uintBitsToFloat(uvec4(greaterThanEqual((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x3d5a73b4u,0x3f70a3d7u,0x3f800000u))))*0xffffffffu);r10.xyzw=nativeValue86.xyzw;
vec4 nativeValue87=uintBitsToFloat((floatBitsToUint((r10).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r10.xyzw=nativeValue87.xyzw;
vec4 nativeValue88=((r10).yzwy)+((r10).xyzx);r10.xyz=nativeValue88.xyz;
vec4 nativeValue89=((r10).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r10.xyz=nativeValue89.xyz;
vec4 nativeValue90=((r10).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r10.xyz=nativeValue90.xyz;
vec4 nativeValue91=fract((r10).xyzx);r10.xyz=nativeValue91.xyz;
vec4 nativeValue92=((r9).xxyx)*((r10).xxzx);r10.xz=nativeValue92.xz;
vec4 nativeValue93=((r10).xxxy)+((r10).xxxy);r8.yw=nativeValue93.yw;
vec4 nativeValue94=((r8).wwww)+((r8).yyyy);r8.y=nativeValue94.y;
vec4 nativeValue95=fma((r10).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r8).yyyy);r8.y=nativeValue95.y;
vec4 nativeValue96=sourceMin((r8).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r8.y=nativeValue96.y;
vec4 nativeValue97=((r8).yyyy)*(uintBitsToFloat(uvec4(0x40400000u,0x40400000u,0x40400000u,0x40400000u)));r10.x=nativeValue97.x;
vec4 nativeValue98=fma((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0xbff1a7b9u,0x00000000u,0xc005dc62u)),uintBitsToFloat(uvec4(0x00000000u,0x3f800000u,0x00000000u,0x3f34b76fu)));r8.yw=nativeValue98.yw;
vec4 nativeValue99=fma((r9).zwzz,(r8).xxxx,(r8).ywyy);r8.xy=nativeValue99.xy;
vec4 nativeValue100=uintBitsToFloat(uvec4(greaterThanEqual((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x3f24b179u,0x3f800000u,0x00000000u))))*0xffffffffu);r9.xyz=nativeValue100.xyz;
vec4 nativeValue101=uintBitsToFloat((floatBitsToUint((r9).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r9.xyz=nativeValue101.xyz;
vec4 nativeValue102=((r9).yzyy)+((r9).xyxx);r9.xy=nativeValue102.xy;
vec4 nativeValue103=((r9).xyxx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x00000000u,0x00000000u)));r9.xy=nativeValue103.xy;
vec4 nativeValue104=((r9).xyxx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x00000000u,0x00000000u)));r9.xy=nativeValue104.xy;
vec4 nativeValue105=fract((r9).xyxx);r9.xy=nativeValue105.xy;
vec4 nativeValue106=((r8).xyxx)*((r9).xyxx);r8.xy=nativeValue106.xy;
vec4 nativeValue107=((r8).xyxx)+((r8).xyxx);r8.xy=nativeValue107.xy;
vec4 nativeValue108=sourceSat(((r8).yyyy)+((r8).xxxx));r0.w=nativeValue108.w;
vec4 nativeValue109=((r0).wwww)*(uintBitsToFloat(uvec4(0x43fa0000u,0x43fa0000u,0x43fa0000u,0x43fa0000u)));r10.y=nativeValue109.y;
vec4 nativeValue110=fma((r8).zzzz,(r6).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.w=nativeValue110.w;
vec4 nativeValue111=sourceMin((r0).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.w=nativeValue111.w;
vec4 nativeValue112=fma((r0).wwww,uintBitsToFloat(uvec4(0xbe935782u,0x3d257754u,0x3dda93b0u,0x00000000u)),uintBitsToFloat(uvec4(0x3ef59c6bu,0x3da2962du,0x3e9b354cu,0x00000000u)));r8.xyz=nativeValue112.xyz;
vec4 nativeValue113=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x0000000bu,0x0000000bu,0x0000000bu,0x0000000bu)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).xxxx));r0.x=nativeValue113.x;
vec4 nativeValue114=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3e800000u,0x3e000000u));r5.zw=nativeValue114.zw;
uint nativeUavAddress115=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress115<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress115]=(r5).zwxy;
vec4 nativeValue116=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r9.xyzw=nativeValue116.xyzw;
vec4 nativeValue117=fma((r6).xxxx,uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)),uintBitsToFloat(uvec4(0x3f400000u,0x3f400000u,0x3f400000u,0x3f400000u)));r6.z=nativeValue117.z;
vec4 nativeValue118=(C_cb0[1]).wwww;r6.w=nativeValue118.w;
uint nativeUavAddress119=(floatBitsToUint((r9).xxxx)).x;
if(nativeUavAddress119<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress119]=(r6).zzxw;
uint nativeUavAddress120=(floatBitsToUint((r9).yyyy)).x;
if(nativeUavAddress120<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress120]=(r1).xyzw;
uint nativeUavAddress121=(floatBitsToUint((r9).zzzz)).x;
if(nativeUavAddress121<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress121]=(r3).xyzw;
vec4 nativeValue122=(r4).wwww;r8.w=nativeValue122.w;
uint nativeUavAddress123=(floatBitsToUint((r9).wwww)).x;
if(nativeUavAddress123<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress123]=(r8).xyzw;
vec4 nativeValue124=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000005u,0x00000006u,0x00000007u,0x00000008u)))));r1.xyzw=nativeValue124.xyzw;
vec4 nativeValue125=fma((r6).xxxz,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3e800000u,0x3f800000u)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f400000u,0x00000000u)));r5.zw=nativeValue125.zw;
uint nativeUavAddress126=(floatBitsToUint((r1).xxxx)).x;
if(nativeUavAddress126<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress126]=(r5).xyzw;
vec4 nativeValue127=(r6).wwxw;r4.xz=nativeValue127.xz;
vec4 nativeValue128=(r0).yyyy;r4.w=nativeValue128.w;
uint nativeUavAddress129=(floatBitsToUint((r1).yyyy)).x;
if(nativeUavAddress129<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress129]=(r4).zxyw;
vec4 nativeValue130=(r5).yxyw;r4.xyw=nativeValue130.xyw;
uint nativeUavAddress131=(floatBitsToUint((r1).zzzz)).x;
if(nativeUavAddress131<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress131]=(r4).xyzw;
uint nativeUavAddress132=(floatBitsToUint((r1).wwww)).x;
if(nativeUavAddress132<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress132]=(r7).xyzw;
vec4 nativeValue133=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000009u,0x00000000u,0x0000000au)))));r0.yw=nativeValue133.yw;
vec4 nativeValue134=(r0).zzzz;r10.z=nativeValue134.z;
vec4 nativeValue135=(r2).zzzz;r10.w=nativeValue135.w;
uint nativeUavAddress136=(floatBitsToUint((r0).yyyy)).x;
if(nativeUavAddress136<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress136]=(r10).xyzw;
vec4 nativeValue137=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.zw=nativeValue137.zw;
uint nativeUavAddress138=(floatBitsToUint((r0).wwww)).x;
if(nativeUavAddress138<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress138]=(r2).xyzw;
}
return;
}

void main(){d2SourceCompute();}
