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
vec4 nativeValue5=uintBitsToFloat((floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx))<<(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000002u,0x00000003u)))&uvec4(31u)));r0.zw=nativeValue5.zw;
vec4 nativeValue6=uintBitsToFloat((floatBitsToUint((r0).wzww))+(floatBitsToUint((r0).xyxx)));r0.xy=nativeValue6.xy;
vec4 nativeValue7=sourceLoad_t0(floatBitsToUint((r0).yyyy)).xyzw;r1.xyzw=nativeValue7.xyzw;
vec4 nativeValue8=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000000u)))));r2.xyz=nativeValue8.xyz;
vec4 nativeValue9=sourceLoad_t0(floatBitsToUint((r2).xxxx)).xyzw;r3.xyzw=nativeValue9.xyzw;
vec4 nativeValue10=sourceLoad_t0(floatBitsToUint((r2).yyyy)).xwyz;r4.xzw=nativeValue10.xzw;
vec4 nativeValue11=sourceLoad_t0(floatBitsToUint((r2).zzzz)).yzxw;r2.xyz=nativeValue11.xyz;
vec4 nativeValue12=sourceSat((r3).wwww);r0.y=nativeValue12.y;
vec4 nativeValue13=-((r0).yyyy);r5.z=nativeValue13.z;
vec4 nativeValue14=sourceSat((r2).xxxx);r0.z=nativeValue14.z;
vec4 nativeValue15=fma((r0).zzzz,uintBitsToFloat(uvec4(0x3f1c28f6u,0x48d8d8d8u,0x3efae169u,0x3fe66666u)),uintBitsToFloat(uvec4(0x00000000u,0xc858d8c4u,0x3f028f4bu,0x3e4ccccdu)));r6.xyzw=nativeValue15.xyzw;
vec4 nativeValue16=uintBitsToFloat(uvec4(greaterThanEqual((r0).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x3f000000u,0x3f000011u,0x3f800000u))))*0xffffffffu);r7.xyzw=nativeValue16.xyzw;
vec4 nativeValue17=uintBitsToFloat((floatBitsToUint((r7).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r7.xyzw=nativeValue17.xyzw;
vec4 nativeValue18=((r7).yzwy)+((r7).xyzx);r7.xyz=nativeValue18.xyz;
vec4 nativeValue19=((r7).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r7.xyz=nativeValue19.xyz;
vec4 nativeValue20=((r7).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r7.xyz=nativeValue20.xyz;
vec4 nativeValue21=fract((r7).xyzx);r7.xyz=nativeValue21.xyz;
vec4 nativeValue22=((r6).xyzx)*((r7).xyzx);r7.xyz=nativeValue22.xyz;
vec4 nativeValue23=((r7).xyxx)*(uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x00000000u,0x00000000u)));r7.xy=nativeValue23.xy;
vec4 nativeValue24=((r7).yyyy)+((r7).xxxx);r7.x=nativeValue24.x;
vec4 nativeValue25=fma((r7).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r7).xxxx);r7.x=nativeValue25.x;
vec4 nativeValue26=sourceSat(fma((r7).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r7).xxxx));r7.x=nativeValue26.x;
vec4 nativeValue27=fma((r7).xxxx,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r5.w=nativeValue27.w;
vec4 nativeValue28=fma((r0).yyyy,uintBitsToFloat(uvec4(0x3f398698u,0x4183cf97u,0xc05eb852u,0x41aa6aabu)),uintBitsToFloat(uvec4(0x402b0da6u,0xc205c520u,0x3f800000u,0xc08ac001u)));r7.xyzw=nativeValue28.xyzw;
vec4 nativeValue29=((r0).yyyy)*((r0).yyyy);r8.x=nativeValue29.x;
vec4 nativeValue30=fma((r7).xyxx,(r8).xxxx,(r7).zwzz);r7.xy=nativeValue30.xy;
vec4 nativeValue31=uintBitsToFloat(uvec4(greaterThanEqual((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f051eb8u,0x3f800000u))))*0xffffffffu);r8.yzw=nativeValue31.yzw;
vec4 nativeValue32=uintBitsToFloat((floatBitsToUint((r8).yyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r8.yzw=nativeValue32.yzw;
vec4 nativeValue33=((r8).zzzw)+((r8).yyyz);r7.zw=nativeValue33.zw;
vec4 nativeValue34=((r7).zzzw)+(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x358637bdu,0x358637bdu)));r7.zw=nativeValue34.zw;
vec4 nativeValue35=((r7).zzzw)*(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f000000u,0x3f000000u)));r7.zw=nativeValue35.zw;
vec4 nativeValue36=fract((r7).zzzw);r7.zw=nativeValue36.zw;
vec4 nativeValue37=((r7).xyxx)*((r7).zwzz);r7.xy=nativeValue37.xy;
vec4 nativeValue38=((r7).xyxx)+((r7).xyxx);r7.xy=nativeValue38.xy;
vec4 nativeValue39=sourceSat(((r7).yyyy)+((r7).xxxx));r7.x=nativeValue39.x;
vec4 nativeValue40=fma((r7).xxxx,uintBitsToFloat(uvec4(0xbf4ccccdu,0xbf4ccccdu,0xbf4ccccdu,0xbf4ccccdu)),uintBitsToFloat(uvec4(0x3f4ccccdu,0x3f4ccccdu,0x3f4ccccdu,0x3f4ccccdu)));r6.z=nativeValue40.z;
vec4 nativeValue41=fma((r0).zzzz,uintBitsToFloat(uvec4(0xbfa34f72u,0xc051a7b9u,0xbf9ef7bau,0x00000000u)),uintBitsToFloat(uvec4(0x40634f72u,0x3f800000u,0x3e77bdcfu,0x00000000u)));r7.xyz=nativeValue41.xyz;
vec4 nativeValue42=((r0).zzzz)*((r0).zzzz);r0.z=nativeValue42.z;
vec4 nativeValue43=sourceSat(fma((r7).xxxx,(r0).zzzz,(r7).yyyy));r7.x=nativeValue43.x;
vec4 nativeValue44=fma((r7).xxxx,uintBitsToFloat(uvec4(0x3bc49ba5u,0x3bc49ba5u,0x3bc49ba5u,0x3bc49ba5u)),uintBitsToFloat(uvec4(0x3b83126fu,0x3b83126fu,0x3b83126fu,0x3b83126fu)));r7.x=nativeValue44.x;
vec4 nativeValue45=fma((r0).yyyy,uintBitsToFloat(uvec4(0xc36de7c6u,0xbea46d83u,0x00000000u,0x3efe655au)),uintBitsToFloat(uvec4(0x42911f4eu,0xbf8fda73u,0x00000000u,0x3f72b8fau)));r9.xyzw=nativeValue45.xyzw;
vec4 nativeValue46=fma((r9).xxxy,(r8).xxxx,(r9).zzzw);r7.yw=nativeValue46.yw;
vec4 nativeValue47=uintBitsToFloat(uvec4(greaterThanEqual((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3e503687u,0x3f800000u))))*0xffffffffu);r8.yzw=nativeValue47.yzw;
vec4 nativeValue48=uintBitsToFloat((floatBitsToUint((r8).yyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r8.yzw=nativeValue48.yzw;
vec4 nativeValue49=((r8).zzwz)+((r8).yyzy);r8.yz=nativeValue49.yz;
vec4 nativeValue50=((r8).yyzy)+(uintBitsToFloat(uvec4(0x00000000u,0x358637bdu,0x358637bdu,0x00000000u)));r8.yz=nativeValue50.yz;
vec4 nativeValue51=((r8).yyzy)*(uintBitsToFloat(uvec4(0x00000000u,0x3f000000u,0x3f000000u,0x00000000u)));r8.yz=nativeValue51.yz;
vec4 nativeValue52=fract((r8).yyzy);r8.yz=nativeValue52.yz;
vec4 nativeValue53=((r7).yyyw)*((r8).yyyz);r7.yw=nativeValue53.yw;
vec4 nativeValue54=((r7).yyyw)+((r7).yyyw);r7.yw=nativeValue54.yw;
vec4 nativeValue55=sourceSat(((r7).wwww)+((r7).yyyy));r7.y=nativeValue55.y;
vec4 nativeValue56=((r7).yyyy)*((r7).xxxx);r9.x=nativeValue56.x;
vec4 nativeValue57=fma((r0).yyyy,uintBitsToFloat(uvec4(0x4125846au,0xc0df417fu,0x3ffdaa8bu,0xbf381d9fu)),uintBitsToFloat(uvec4(0x00000000u,0x40df417fu,0xbf28ec31u,0x4006b5e9u)));r10.xyzw=nativeValue57.xyzw;
vec4 nativeValue58=uintBitsToFloat(uvec4(greaterThanEqual((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3dc5f959u,0x3f5b4e87u,0x3f800000u))))*0xffffffffu);r11.xyzw=nativeValue58.xyzw;
vec4 nativeValue59=uintBitsToFloat((floatBitsToUint((r11).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r11.xyzw=nativeValue59.xyzw;
vec4 nativeValue60=((r11).yzyw)+((r11).xyxz);r7.xyw=nativeValue60.xyw;
vec4 nativeValue61=((r7).xyxw)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x00000000u,0x358637bdu)));r7.xyw=nativeValue61.xyw;
vec4 nativeValue62=((r7).xyxw)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x00000000u,0x3f000000u)));r7.xyw=nativeValue62.xyw;
vec4 nativeValue63=fract((r7).xyxw);r7.xyw=nativeValue63.xyw;
vec4 nativeValue64=((r10).xxxy)*((r7).xxxw);r7.xw=nativeValue64.xw;
vec4 nativeValue65=((r7).xyxx)+((r7).xyxx);r7.xy=nativeValue65.xy;
vec4 nativeValue66=((r7).yyyy)+((r7).xxxx);r7.x=nativeValue66.x;
vec4 nativeValue67=fma((r7).wwww,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r7).xxxx);r7.x=nativeValue67.x;
vec4 nativeValue68=sourceMin((r7).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r7.x=nativeValue68.x;
vec4 nativeValue69=((r7).xxxx)*(uintBitsToFloat(uvec4(0x40c00000u,0x40c00000u,0x40c00000u,0x40c00000u)));r7.x=nativeValue69.x;
vec4 nativeValue70=sourceSat((C_cb0[3]).xxxx);r7.y=nativeValue70.y;
vec4 nativeValue71=(-((r7).yyyy))+(uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)));r7.w=nativeValue71.w;
vec4 nativeValue72=((r7).yyyy)*((r7).yyyy);r7.y=nativeValue72.y;
vec4 nativeValue73=((r7).yyyy)*((r7).wwww);r7.y=nativeValue73.y;
vec4 nativeValue74=sourceMin((r7).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r7.y=nativeValue74.y;
vec4 nativeValue75=((r7).yyyy)*((r7).xxxx);r9.y=nativeValue75.y;
vec4 nativeValue76=fma((r0).yyyy,uintBitsToFloat(uvec4(0xbff1a7b9u,0xc005dc62u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x3f800000u,0x3f34b76fu,0x00000000u,0x00000000u)));r7.xy=nativeValue76.xy;
vec4 nativeValue77=fma((r10).zwzz,(r8).xxxx,(r7).xyxx);r7.xy=nativeValue77.xy;
vec4 nativeValue78=uintBitsToFloat(uvec4(greaterThanEqual((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3f24b179u,0x3f800000u,0x00000000u))))*0xffffffffu);r8.xyz=nativeValue78.xyz;
vec4 nativeValue79=uintBitsToFloat((floatBitsToUint((r8).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r8.xyz=nativeValue79.xyz;
vec4 nativeValue80=((r8).yzyy)+((r8).xyxx);r8.xy=nativeValue80.xy;
vec4 nativeValue81=((r8).xyxx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x00000000u,0x00000000u)));r8.xy=nativeValue81.xy;
vec4 nativeValue82=((r8).xyxx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x00000000u,0x00000000u)));r8.xy=nativeValue82.xy;
vec4 nativeValue83=fract((r8).xyxx);r8.xy=nativeValue83.xy;
vec4 nativeValue84=((r7).xyxx)*((r8).xyxx);r7.xy=nativeValue84.xy;
vec4 nativeValue85=((r7).xyxx)+((r7).xyxx);r7.xy=nativeValue85.xy;
vec4 nativeValue86=sourceSat(((r7).yyyy)+((r7).xxxx));r0.y=nativeValue86.y;
vec4 nativeValue87=fma((r0).yyyy,uintBitsToFloat(uvec4(0x43790000u,0x43790000u,0x43790000u,0x43790000u)),uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r9.z=nativeValue87.z;
vec4 nativeValue88=fma((r7).zzzz,(r0).zzzz,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue88.y;
vec4 nativeValue89=sourceMin((r0).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue89.y;
vec4 nativeValue90=fma((r0).yyyy,uintBitsToFloat(uvec4(0x3dfb56b8u,0x3d853d21u,0x3d77f498u,0x00000000u)),uintBitsToFloat(uvec4(0x3d8c3e32u,0x3d5f266cu,0x3eb18330u,0x00000000u)));r7.xyz=nativeValue90.xyz;
vec4 nativeValue91=uintBitsToFloat(uvec4(0x3e800000u,0x3e000000u,0x00000000u,0x00000000u));r5.xy=nativeValue91.xy;
uint nativeUavAddress92=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress92<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress92]=(r5).xyzw;
vec4 nativeValue93=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r8.xyzw=nativeValue93.xyzw;
uint nativeUavAddress94=(floatBitsToUint((r8).xxxx)).x;
if(nativeUavAddress94<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress94]=(r1).xyzw;
uint nativeUavAddress95=(floatBitsToUint((r8).yyyy)).x;
if(nativeUavAddress95<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress95]=(r3).xyzw;
vec4 nativeValue96=(r4).xxxx;r7.w=nativeValue96.w;
uint nativeUavAddress97=(floatBitsToUint((r8).zzzz)).x;
if(nativeUavAddress97<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress97]=(r7).xyzw;
vec4 nativeValue98=(r5).zwzz;r4.xy=nativeValue98.xy;
uint nativeUavAddress99=(floatBitsToUint((r8).wwww)).x;
if(nativeUavAddress99<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress99]=(r4).xyzw;
vec4 nativeValue100=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000005u,0x00000006u,0x00000007u)))));r0.yzw=nativeValue100.yzw;
vec4 nativeValue101=(r4).yxyy;r6.xy=nativeValue101.xy;
uint nativeUavAddress102=(floatBitsToUint((r0).yyyy)).x;
if(nativeUavAddress102<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress102]=(r6).xyzw;
vec4 nativeValue103=(r2).zzzz;r9.w=nativeValue103.w;
uint nativeUavAddress104=(floatBitsToUint((r0).zzzz)).x;
if(nativeUavAddress104<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress104]=(r9).xyzw;
vec4 nativeValue105=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.zw=nativeValue105.zw;
uint nativeUavAddress106=(floatBitsToUint((r0).wwww)).x;
if(nativeUavAddress106<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress106]=(r2).xyzw;
}
return;
}

void main(){d2SourceCompute();}
