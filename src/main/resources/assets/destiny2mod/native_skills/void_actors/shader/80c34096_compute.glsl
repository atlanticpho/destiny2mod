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
vec4 nativeValue10=sourceLoad_t0(floatBitsToUint((r2).zzzz)).zwxy;r5.xyw=nativeValue10.xyw;
vec4 nativeValue11=sourceLoad_t0(floatBitsToUint((r2).wwww)).yzxw;r5.z=nativeValue11.z;
vec4 nativeValue12=sourceSat((r5).xxyx);r2.xz=nativeValue12.xz;
vec4 nativeValue13=fma((r2).zzzz,uintBitsToFloat(uvec4(0x00000000u,0xbfc00000u,0xbf2d02cdu,0x3f266666u)),uintBitsToFloat(uvec4(0x00000000u,0x3f800000u,0x3f2d02cdu,0x3dcccccdu)));r0.yzw=nativeValue13.yzw;
vec4 nativeValue14=uintBitsToFloat(uvec4(greaterThanEqual((r2).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x3ec962f1u,0x3f800000u,0x00000000u))))*0xffffffffu);r6.xyz=nativeValue14.xyz;
vec4 nativeValue15=uintBitsToFloat((floatBitsToUint((r6).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r6.xyz=nativeValue15.xyz;
vec4 nativeValue16=((r6).yzyy)+((r6).xyxx);r6.xy=nativeValue16.xy;
vec4 nativeValue17=((r6).xyxx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x00000000u,0x00000000u)));r6.xy=nativeValue17.xy;
vec4 nativeValue18=((r6).xyxx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x00000000u,0x00000000u)));r6.xy=nativeValue18.xy;
vec4 nativeValue19=fract((r6).xyxx);r6.xy=nativeValue19.xy;
vec4 nativeValue20=((r0).yyzy)*((r6).xxyx);r0.yz=nativeValue20.yz;
vec4 nativeValue21=((r0).yyzy)+((r0).yyzy);r0.yz=nativeValue21.yz;
vec4 nativeValue22=sourceSat(((r0).zzzz)+((r0).yyyy));r0.y=nativeValue22.y;
vec4 nativeValue23=fma((r0).yyyy,uintBitsToFloat(uvec4(0x3f3851ecu,0x3f3851ecu,0x3f3851ecu,0x3f3851ecu)),uintBitsToFloat(uvec4(0x3da3d70au,0x3da3d70au,0x3da3d70au,0x3da3d70au)));r0.y=nativeValue23.y;
vec4 nativeValue24=sourceSat((r4).xxxx);r0.z=nativeValue24.z;
vec4 nativeValue25=fma((r0).zzzz,uintBitsToFloat(uvec4(0xbfc21084u,0xc4179155u,0x3eee4de4u,0x3e0924afu)),uintBitsToFloat(uvec4(0x3f042108u,0x41ff2ed0u,0x3d8a02b8u,0xbf91248du)));r6.xyzw=nativeValue25.xyzw;
vec4 nativeValue26=((r0).zzzz)*((r0).zzzz);r7.x=nativeValue26.x;
vec4 nativeValue27=((r6).wwww)*((r7).xxxx);r6.w=nativeValue27.w;
vec4 nativeValue28=fma((r6).xxxx,(r7).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r6.x=nativeValue28.x;
vec4 nativeValue29=sourceMin((r6).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r6.x=nativeValue29.x;
vec4 nativeValue30=fma((r6).xxxx,uintBitsToFloat(uvec4(0x3f400000u,0x3f400000u,0x3f400000u,0x3f400000u)),uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)));r6.x=nativeValue30.x;
vec4 nativeValue31=((r0).yyyy)*((r6).xxxx);r8.z=nativeValue31.z;
vec4 nativeValue32=sourceSat(fma((r3).wwww,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)),uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0xbf000000u,0xbf000000u))));r0.y=nativeValue32.y;
vec4 nativeValue33=fma((r0).yyyy,uintBitsToFloat(uvec4(0x3f59999au,0x3f59999au,0x3f59999au,0x3f59999au)),uintBitsToFloat(uvec4(0x3e19999au,0x3e19999au,0x3e19999au,0x3e19999au)));r0.y=nativeValue33.y;
vec4 nativeValue34=((r0).yyyy)*((r0).wwww);r8.w=nativeValue34.w;
vec4 nativeValue35=fma((r2).xxxx,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),uintBitsToFloat(uvec4(0xc0400000u,0xc0400000u,0xc0400000u,0xc0400000u)));r0.y=nativeValue35.y;
vec4 nativeValue36=((r2).xxxx)*((r2).xxxx);r0.w=nativeValue36.w;
vec4 nativeValue37=fma((r0).yyyy,(r0).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue37.y;
vec4 nativeValue38=sourceMax((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r0.y=nativeValue38.y;
vec4 nativeValue39=fma((r0).yyyy,uintBitsToFloat(uvec4(0x3cb43958u,0x3cb43958u,0x3cb43958u,0x3cb43958u)),uintBitsToFloat(uvec4(0x3c03126fu,0x3c03126fu,0x3c03126fu,0x3c03126fu)));r0.y=nativeValue39.y;
vec4 nativeValue40=sourceSat(fma((C_cb0[4]).yyyy,uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u))));r0.w=nativeValue40.w;
vec4 nativeValue41=fma((r0).wwww,uintBitsToFloat(uvec4(0x3f19999au,0x3f19999au,0x3f19999au,0x3f19999au)),uintBitsToFloat(uvec4(0x3ecccccdu,0x3ecccccdu,0x3ecccccdu,0x3ecccccdu)));r0.w=nativeValue41.w;
vec4 nativeValue42=((r0).wwww)*((r0).yyyy);r0.y=nativeValue42.y;
vec4 nativeValue43=fma((r0).zzzz,uintBitsToFloat(uvec4(0x405ddddfu,0xbfd3a733u,0x00000000u,0x423a96c1u)),uintBitsToFloat(uvec4(0x3f503697u,0x3f8f738eu,0x00000000u,0xc2e6e75bu)));r9.xyzw=nativeValue43.xyzw;
vec4 nativeValue44=fma((r6).yzyy,(r7).xxxx,(r9).xyxx);r6.xy=nativeValue44.xy;
vec4 nativeValue45=uintBitsToFloat(uvec4(greaterThanEqual((r0).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3d962f9du,0x3f800000u))))*0xffffffffu);r7.yzw=nativeValue45.yzw;
vec4 nativeValue46=uintBitsToFloat((floatBitsToUint((r7).yyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r7.yzw=nativeValue46.yzw;
vec4 nativeValue47=((r7).zzwz)+((r7).yyzy);r7.yz=nativeValue47.yz;
vec4 nativeValue48=((r7).yyzy)+(uintBitsToFloat(uvec4(0x00000000u,0x358637bdu,0x358637bdu,0x00000000u)));r7.yz=nativeValue48.yz;
vec4 nativeValue49=((r7).yyzy)*(uintBitsToFloat(uvec4(0x00000000u,0x3f000000u,0x3f000000u,0x00000000u)));r7.yz=nativeValue49.yz;
vec4 nativeValue50=fract((r7).yyzy);r7.yz=nativeValue50.yz;
vec4 nativeValue51=((r6).xyxx)*((r7).yzyy);r6.xy=nativeValue51.xy;
vec4 nativeValue52=((r6).xyxx)+((r6).xyxx);r6.xy=nativeValue52.xy;
vec4 nativeValue53=sourceSat(((r6).yyyy)+((r6).xxxx));r0.w=nativeValue53.w;
vec4 nativeValue54=fma((r0).wwww,uintBitsToFloat(uvec4(0x3f7fbe77u,0x3f7fbe77u,0x3f7fbe77u,0x3f7fbe77u)),uintBitsToFloat(uvec4(0x3a83126fu,0x3a83126fu,0x3a83126fu,0x3a83126fu)));r0.w=nativeValue54.w;
vec4 nativeValue55=((r0).wwww)*((r0).yyyy);r10.x=nativeValue55.x;
vec4 nativeValue56=fma((r0).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x41da2e8cu,0x00000000u,0x42b5ec95u)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0xc1b1426au)));r0.yw=nativeValue56.yw;
vec4 nativeValue57=fma((r9).zzzw,(r7).xxxx,(r0).yyyw);r0.yw=nativeValue57.yw;
vec4 nativeValue58=uintBitsToFloat(uvec4(greaterThanEqual((r0).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x3d163023u,0x3f266666u,0x3f800000u))))*0xffffffffu);r9.xyzw=nativeValue58.xyzw;
vec4 nativeValue59=uintBitsToFloat((floatBitsToUint((r9).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r9.xyzw=nativeValue59.xyzw;
vec4 nativeValue60=((r9).yzwy)+((r9).xyzx);r6.xyz=nativeValue60.xyz;
vec4 nativeValue61=((r6).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r6.xyz=nativeValue61.xyz;
vec4 nativeValue62=((r6).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r6.xyz=nativeValue62.xyz;
vec4 nativeValue63=fract((r6).xyzx);r6.xyz=nativeValue63.xyz;
vec4 nativeValue64=((r0).yywy)*((r6).xxzx);r6.xz=nativeValue64.xz;
vec4 nativeValue65=((r6).xxxy)+((r6).xxxy);r0.yw=nativeValue65.yw;
vec4 nativeValue66=((r0).wwww)+((r0).yyyy);r0.y=nativeValue66.y;
vec4 nativeValue67=sourceSat(fma((r6).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r0).yyyy));r10.y=nativeValue67.y;
vec4 nativeValue68=fma((r0).zzzz,uintBitsToFloat(uvec4(0xc27305d3u,0x3fe9906du,0x4391c3e5u,0x00000000u)),uintBitsToFloat(uvec4(0x41e8ba07u,0xc05021c0u,0xc445ed52u,0x00000000u)));r6.xyz=nativeValue68.xyz;
vec4 nativeValue69=fma((r0).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x3d21af7du,0x3fe4b852u,0x443136e9u)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f33e9d9u,0xc350ae26u)));r7.yzw=nativeValue69.yzw;
vec4 nativeValue70=fma((r6).xyzx,(r7).xxxx,(r7).yzwy);r6.xyz=nativeValue70.xyz;
vec4 nativeValue71=uintBitsToFloat(uvec4(greaterThanEqual((r0).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x3ea147aeu,0x3f4f5c29u,0x3f800000u))))*0xffffffffu);r7.xyzw=nativeValue71.xyzw;
vec4 nativeValue72=uintBitsToFloat((floatBitsToUint((r7).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r7.xyzw=nativeValue72.xyzw;
vec4 nativeValue73=((r7).yzwy)+((r7).xyzx);r7.xyz=nativeValue73.xyz;
vec4 nativeValue74=((r7).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r7.xyz=nativeValue74.xyz;
vec4 nativeValue75=((r7).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r7.xyz=nativeValue75.xyz;
vec4 nativeValue76=fract((r7).xyzx);r7.xyz=nativeValue76.xyz;
vec4 nativeValue77=((r6).xyzx)*((r7).xyzx);r6.xyz=nativeValue77.xyz;
vec4 nativeValue78=((r6).xxxy)+((r6).xxxy);r0.yw=nativeValue78.yw;
vec4 nativeValue79=((r0).wwww)+((r0).yyyy);r0.y=nativeValue79.y;
vec4 nativeValue80=sourceSat(fma((r6).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r0).yyyy));r0.y=nativeValue80.y;
vec4 nativeValue81=((r0).yyyy)*(uintBitsToFloat(uvec4(0x42200000u,0x42200000u,0x42200000u,0x42200000u)));r10.z=nativeValue81.z;
vec4 nativeValue82=sourceSat(fma((r0).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r6).wwww));r0.y=nativeValue82.y;
vec4 nativeValue83=fma((r0).yyyy,uintBitsToFloat(uvec4(0x3d801366u,0x3c8cb07cu,0xbe7a0cf2u,0x00000000u)),uintBitsToFloat(uvec4(0x3e03c0c2u,0x3dd1a438u,0x3f26c41eu,0x00000000u)));r6.xyz=nativeValue83.xyz;
vec4 nativeValue84=uintBitsToFloat((floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx))<<(floatBitsToUint(uintBitsToFloat(uvec4(0x00000003u,0x00000003u,0x00000003u,0x00000003u)))&uvec4(31u)));r0.y=nativeValue84.y;
vec4 nativeValue85=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint((r0).xxxx)));r0.x=nativeValue85.x;
vec4 nativeValue86=uintBitsToFloat(uvec4(0x3eb33333u,0x3eb33333u,0x3eb33333u,0x3eb33333u));r2.w=nativeValue86.w;
vec4 nativeValue87=(C_cb0[5]).xxxx;r2.y=nativeValue87.y;
uint nativeUavAddress88=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress88<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress88]=(r2).wwxy;
vec4 nativeValue89=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r7.xyzw=nativeValue89.xyzw;
uint nativeUavAddress90=(floatBitsToUint((r7).xxxx)).x;
if(nativeUavAddress90<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress90]=(r1).xyzw;
uint nativeUavAddress91=(floatBitsToUint((r7).yyyy)).x;
if(nativeUavAddress91<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress91]=(r3).xyzw;
vec4 nativeValue92=(r4).xxxx;r6.w=nativeValue92.w;
uint nativeUavAddress93=(floatBitsToUint((r7).zzzz)).x;
if(nativeUavAddress93<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress93]=(r6).xyzw;
vec4 nativeValue94=(r4).yyyz;r2.zw=nativeValue94.zw;
uint nativeUavAddress95=(floatBitsToUint((r7).wwww)).x;
if(nativeUavAddress95<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress95]=(r2).xyzw;
vec4 nativeValue96=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000005u,0x00000006u,0x00000007u)))));r0.yzw=nativeValue96.yzw;
vec4 nativeValue97=(r4).wwww;r8.x=nativeValue97.x;
vec4 nativeValue98=(r2).xxxx;r8.y=nativeValue98.y;
uint nativeUavAddress99=(floatBitsToUint((r0).yyyy)).x;
if(nativeUavAddress99<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress99]=(r8).xyzw;
vec4 nativeValue100=(r5).wwww;r10.w=nativeValue100.w;
uint nativeUavAddress101=(floatBitsToUint((r0).zzzz)).x;
if(nativeUavAddress101<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress101]=(r10).xyzw;
vec4 nativeValue102=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r5.w=nativeValue102.w;
uint nativeUavAddress103=(floatBitsToUint((r0).wwww)).x;
if(nativeUavAddress103<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress103]=(r5).xyzw;
}
return;
}

void main(){d2SourceCompute();}
