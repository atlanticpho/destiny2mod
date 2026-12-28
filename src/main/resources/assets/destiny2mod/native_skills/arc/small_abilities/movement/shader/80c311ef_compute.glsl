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
vec4 nativeValue9=sourceLoad_t0(floatBitsToUint((r2).yyyy)).xyzw;r4.xyzw=nativeValue9.xyzw;
vec4 nativeValue10=sourceLoad_t0(floatBitsToUint((r2).zzzz)).xyzw;r5.xyzw=nativeValue10.xyzw;
vec4 nativeValue11=sourceLoad_t0(floatBitsToUint((r2).wwww)).zwxy;r2.zw=nativeValue11.zw;
vec4 nativeValue12=sourceSat((r5).yyzw);r0.yzw=nativeValue12.yzw;
vec4 nativeValue13=fma((r0).yyyy,uintBitsToFloat(uvec4(0x3f400000u,0xbe7286b6u,0xc00f286bu,0x3f000000u)),uintBitsToFloat(uvec4(0x3e800000u,0x3fbca1b6u,0x3f800000u,0x3f000000u)));r6.xyzw=nativeValue13.xyzw;
vec4 nativeValue14=sourceSat(fma((C_cb0[3]).yyyy,uintBitsToFloat(uvec4(0x3e000000u,0x3e4ccccdu,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0xbe800000u,0xbf800000u,0x00000000u,0x00000000u))));r7.xy=nativeValue14.xy;
vec4 nativeValue15=fma((r7).xyxx,uintBitsToFloat(uvec4(0x3f59999au,0x3f000000u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x3e19999au,0x3f000000u,0x00000000u,0x00000000u)));r7.xy=nativeValue15.xy;
vec4 nativeValue16=((r6).xxxx)*((r7).xxxx);r8.w=nativeValue16.w;
vec4 nativeValue17=((r0).yywy)*((r0).yywy);r7.xz=nativeValue17.xz;
vec4 nativeValue18=sourceSat(fma((r6).yyyy,(r7).xxxx,(r6).zzzz));r0.y=nativeValue18.y;
vec4 nativeValue19=fma((r0).yyyy,uintBitsToFloat(uvec4(0x3bb43958u,0x3bb43958u,0x3bb43958u,0x3bb43958u)),uintBitsToFloat(uvec4(0x3b9374bcu,0x3b9374bcu,0x3b9374bcu,0x3b9374bcu)));r0.y=nativeValue19.y;
vec4 nativeValue20=sourceSat((uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))+(-((C_cb0[2]).xxxx)));r6.x=nativeValue20.x;
vec4 nativeValue21=fma((r6).xxxx,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r6.y=nativeValue21.y;
vec4 nativeValue22=((r0).yyyy)*((r6).yyyy);r0.y=nativeValue22.y;
vec4 nativeValue23=sourceSat((r4).xxxx);r6.y=nativeValue23.y;
vec4 nativeValue24=fma((r6).yyyy,uintBitsToFloat(uvec4(0x3ec1bac3u,0x42edcb6fu,0xbd8fc505u,0x00000000u)),uintBitsToFloat(uvec4(0xbfb06eb1u,0xc1d9df36u,0x3e7219a8u,0x00000000u)));r9.xyz=nativeValue24.xyz;
vec4 nativeValue25=((r6).yyyy)*((r6).yyyy);r6.z=nativeValue25.z;
vec4 nativeValue26=fma((r9).xxxx,(r6).zzzz,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r7.x=nativeValue26.x;
vec4 nativeValue27=sourceMax((r7).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r7.x=nativeValue27.x;
vec4 nativeValue28=fma((r7).xxxx,uintBitsToFloat(uvec4(0x3f733333u,0x3f733333u,0x3f733333u,0x3f733333u)),uintBitsToFloat(uvec4(0x3d4ccccdu,0x3d4ccccdu,0x3d4ccccdu,0x3d4ccccdu)));r7.x=nativeValue28.x;
vec4 nativeValue29=((r0).yyyy)*((r7).xxxx);r0.y=nativeValue29.y;
vec4 nativeValue30=((r7).yyyy)*((r0).yyyy);r10.x=nativeValue30.x;
vec4 nativeValue31=fma((r6).yyyy,uintBitsToFloat(uvec4(0xc078ba30u,0xbe9a7bb3u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x3f800000u,0x3e0ac040u,0x00000000u,0x00000000u)));r7.xy=nativeValue31.xy;
vec4 nativeValue32=fma((r9).yzyy,(r6).zzzz,(r7).xyxx);r7.xy=nativeValue32.xy;
vec4 nativeValue33=uintBitsToFloat(uvec4(greaterThanEqual((r6).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3e503687u,0x3f800000u,0x00000000u))))*0xffffffffu);r9.xyz=nativeValue33.xyz;
vec4 nativeValue34=uintBitsToFloat((floatBitsToUint((r9).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r9.xyz=nativeValue34.xyz;
vec4 nativeValue35=((r9).yyzy)+((r9).xxyx);r6.yz=nativeValue35.yz;
vec4 nativeValue36=((r6).yyzy)+(uintBitsToFloat(uvec4(0x00000000u,0x358637bdu,0x358637bdu,0x00000000u)));r6.yz=nativeValue36.yz;
vec4 nativeValue37=((r6).yyzy)*(uintBitsToFloat(uvec4(0x00000000u,0x3f000000u,0x3f000000u,0x00000000u)));r6.yz=nativeValue37.yz;
vec4 nativeValue38=fract((r6).yyzy);r6.yz=nativeValue38.yz;
vec4 nativeValue39=((r7).xxyx)*((r6).yyzy);r6.yz=nativeValue39.yz;
vec4 nativeValue40=((r6).yyzy)+((r6).yyzy);r6.yz=nativeValue40.yz;
vec4 nativeValue41=sourceSat(((r6).zzzz)+((r6).yyyy));r0.y=nativeValue41.y;
vec4 nativeValue42=fma((r6).xxxx,uintBitsToFloat(uvec4(0xc00286beu,0xc00286beu,0xc00286beu,0xc00286beu)),uintBitsToFloat(uvec4(0x404286beu,0x404286beu,0x404286beu,0x404286beu)));r6.y=nativeValue42.y;
vec4 nativeValue43=((r6).xxxx)*((r6).xxxx);r6.x=nativeValue43.x;
vec4 nativeValue44=((r6).xxxx)*((r6).yyyy);r6.x=nativeValue44.x;
vec4 nativeValue45=sourceMin((r6).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r6.x=nativeValue45.x;
vec4 nativeValue46=fma((r6).xxxx,uintBitsToFloat(uvec4(0x43790000u,0x43790000u,0x43790000u,0x43790000u)),uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r6.x=nativeValue46.x;
vec4 nativeValue47=((r0).yyyy)*((r6).xxxx);r0.y=nativeValue47.y;
vec4 nativeValue48=sourceSat(((r1).wwww)*(uintBitsToFloat(uvec4(0x40400000u,0x40400000u,0x40400000u,0x40400000u))));r6.x=nativeValue48.x;
vec4 nativeValue49=fma((r6).xxxx,uintBitsToFloat(uvec4(0x00000000u,0xbeb3e447u,0xc0167c89u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0x3fd9f22cu,0x3f800000u,0x00000000u)));r6.yz=nativeValue49.yz;
vec4 nativeValue50=((r6).xxxx)*((r6).xxxx);r6.x=nativeValue50.x;
vec4 nativeValue51=sourceSat(fma((r6).yyyy,(r6).xxxx,(r6).zzzz));r6.x=nativeValue51.x;
vec4 nativeValue52=fma((r6).xxxx,(r6).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r6.x=nativeValue52.x;
vec4 nativeValue53=((r0).yyyy)*((r6).xxxx);r10.y=nativeValue53.y;
vec4 nativeValue54=fma((r0).zzzz,uintBitsToFloat(uvec4(0x3eacf91au,0x4932bc0cu,0x3e7befd0u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0xc8844376u,0x3f41040cu,0x00000000u)));r6.xyz=nativeValue54.xyz;
vec4 nativeValue55=uintBitsToFloat(uvec4(greaterThanEqual((r0).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x3ebd70a4u,0x3ebd70c5u,0x3f800000u))))*0xffffffffu);r9.xyzw=nativeValue55.xyzw;
vec4 nativeValue56=uintBitsToFloat((floatBitsToUint((r9).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r9.xyzw=nativeValue56.xyzw;
vec4 nativeValue57=((r9).yzyw)+((r9).xyxz);r7.xyw=nativeValue57.xyw;
vec4 nativeValue58=((r7).xyxw)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x00000000u,0x358637bdu)));r7.xyw=nativeValue58.xyw;
vec4 nativeValue59=((r7).xyxw)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x00000000u,0x3f000000u)));r7.xyw=nativeValue59.xyw;
vec4 nativeValue60=fract((r7).xyxw);r7.xyw=nativeValue60.xyw;
vec4 nativeValue61=((r6).xyzx)*((r7).xywx);r6.xyz=nativeValue61.xyz;
vec4 nativeValue62=((r6).xxyx)*(uintBitsToFloat(uvec4(0x00000000u,0x40000000u,0x40000000u,0x00000000u)));r0.yz=nativeValue62.yz;
vec4 nativeValue63=((r0).zzzz)+((r0).yyyy);r0.y=nativeValue63.y;
vec4 nativeValue64=fma((r6).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r0).yyyy);r0.y=nativeValue64.y;
vec4 nativeValue65=sourceSat(fma((r9).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r0).yyyy));r0.y=nativeValue65.y;
vec4 nativeValue66=fma((r0).yyyy,uintBitsToFloat(uvec4(0x3d206856u,0xbdb8f8a6u,0xbf1221eau,0x00000000u)),uintBitsToFloat(uvec4(0x3da44a62u,0x3e90f8e8u,0x3f800000u,0x00000000u)));r6.xyz=nativeValue66.xyz;
vec4 nativeValue67=fma((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x3f5df740u)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0xbf4b8f7au)));r7.xyw=nativeValue67.xyw;
vec4 nativeValue68=fma((r0).wwww,uintBitsToFloat(uvec4(0xbec5f41bu,0xc0120b24u,0xbf857929u,0x00000000u)),uintBitsToFloat(uvec4(0x3f800000u,0x3fc1e27au,0x3f788a8bu,0x00000000u)));r9.xyz=nativeValue68.xyz;
vec4 nativeValue69=fma((r7).xywx,(r7).zzzz,(r9).xyzx);r7.xyz=nativeValue69.xyz;
vec4 nativeValue70=uintBitsToFloat(uvec4(greaterThanEqual((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x3e8b0c67u,0x3f0369cbu,0x3f800000u))))*0xffffffffu);r9.xyzw=nativeValue70.xyzw;
vec4 nativeValue71=uintBitsToFloat((floatBitsToUint((r9).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r9.xyzw=nativeValue71.xyzw;
vec4 nativeValue72=((r9).yyzw)+((r9).xxyz);r0.yzw=nativeValue72.yzw;
vec4 nativeValue73=((r0).yyzw)+(uintBitsToFloat(uvec4(0x00000000u,0x358637bdu,0x358637bdu,0x358637bdu)));r0.yzw=nativeValue73.yzw;
vec4 nativeValue74=((r0).yyzw)*(uintBitsToFloat(uvec4(0x00000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r0.yzw=nativeValue74.yzw;
vec4 nativeValue75=fract((r0).yyzw);r0.yzw=nativeValue75.yzw;
vec4 nativeValue76=((r7).xxyz)*((r0).yyzw);r0.yzw=nativeValue76.yzw;
vec4 nativeValue77=((r0).yyzy)+((r0).yyzy);r0.yz=nativeValue77.yz;
vec4 nativeValue78=((r0).zzzz)+((r0).yyyy);r0.y=nativeValue78.y;
vec4 nativeValue79=sourceSat(fma((r0).wwww,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r0).yyyy));r0.y=nativeValue79.y;
vec4 nativeValue80=fma((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3e3c5260u,0x3dc718a8u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0x3e8e6c2bu,0x3f1e5493u,0x3f800000u)));r0.yzw=nativeValue80.yzw;
vec4 nativeValue81=sourceSat((r3).wwww);r6.w=nativeValue81.w;
vec4 nativeValue82=fma((r6).wwww,uintBitsToFloat(uvec4(0xbef4dea0u,0xc01e9bd4u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x3ffa6f50u,0x3f800000u,0x00000000u,0x00000000u)));r7.xy=nativeValue82.xy;
vec4 nativeValue83=((r6).wwww)*((r6).wwww);r6.w=nativeValue83.w;
vec4 nativeValue84=sourceSat(fma((r7).xxxx,(r6).wwww,(r7).yyyy));r6.w=nativeValue84.w;
vec4 nativeValue85=(-((r6).xxyz))+((r0).yyzw);r0.yzw=nativeValue85.yzw;
vec4 nativeValue86=fma((r6).wwww,(r0).yzwy,(r6).xyzx);r6.xyz=nativeValue86.xyz;
vec4 nativeValue87=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000006u,0x00000006u,0x00000006u,0x00000006u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).xxxx));r0.x=nativeValue87.x;
uint nativeUavAddress88=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress88<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress88]=(r1).xyzw;
vec4 nativeValue89=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r1.xyzw=nativeValue89.xyzw;
uint nativeUavAddress90=(floatBitsToUint((r1).xxxx)).x;
if(nativeUavAddress90<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress90]=(r3).xyzw;
vec4 nativeValue91=(r4).xxxx;r6.w=nativeValue91.w;
uint nativeUavAddress92=(floatBitsToUint((r1).yyyy)).x;
if(nativeUavAddress92<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress92]=(r6).xyzw;
vec4 nativeValue93=(r4).yzwy;r8.xyz=nativeValue93.xyz;
uint nativeUavAddress94=(floatBitsToUint((r1).zzzz)).x;
if(nativeUavAddress94<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress94]=(r8).xyzw;
vec4 nativeValue95=(r5).xxxy;r10.zw=nativeValue95.zw;
uint nativeUavAddress96=(floatBitsToUint((r1).wwww)).x;
if(nativeUavAddress96<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress96]=(r10).xyzw;
vec4 nativeValue97=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000005u,0x00000005u,0x00000005u,0x00000005u)))));r0.y=nativeValue97.y;
vec4 nativeValue98=(r5).zwzz;r2.xy=nativeValue98.xy;
uint nativeUavAddress99=(floatBitsToUint((r0).yyyy)).x;
if(nativeUavAddress99<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress99]=(r2).xyzw;
}
return;
}

void main(){d2SourceCompute();}
