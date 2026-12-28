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
vec4 r0,r1,r2,r3,r4,r5,r6,r7,r8;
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
vec4 nativeValue11=sourceLoad_t0(floatBitsToUint((r0).wwww)).yzxw;r4.xyz=nativeValue11.xyz;
vec4 nativeValue12=sourceSat((r3).wwww);r0.y=nativeValue12.y;
vec4 nativeValue13=fma((r0).yyyy,uintBitsToFloat(uvec4(0x3f400000u,0x3f400000u,0x3f400000u,0x3f400000u)),uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)));r5.z=nativeValue13.z;
vec4 nativeValue14=sourceSat((r4).zzzz);r0.y=nativeValue14.y;
vec4 nativeValue15=fma((r0).yyyy,uintBitsToFloat(uvec4(0x3db2495eu,0xc441a625u,0x3e10b1ffu,0xc4fe74b2u)),uintBitsToFloat(uvec4(0xbd92f2b6u,0x450844a5u,0x00000000u,0x441dbcf0u)));r6.xyzw=nativeValue15.xyzw;
vec4 nativeValue16=((r0).yyyy)*((r0).yyyy);r0.z=nativeValue16.z;
vec4 nativeValue17=fma((r6).xxxy,(r0).zzzz,(r6).zzzw);r0.zw=nativeValue17.zw;
vec4 nativeValue18=uintBitsToFloat(uvec4(greaterThanEqual((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3f5f92c0u,0x3f800000u,0x00000000u))))*0xffffffffu);r6.xyz=nativeValue18.xyz;
vec4 nativeValue19=uintBitsToFloat((floatBitsToUint((r6).xyxz))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x3f800000u)))));r6.xyw=nativeValue19.xyw;
vec4 nativeValue20=((r6).ywwy)+((r6).xywx);r6.xyz=nativeValue20.xyz;
vec4 nativeValue21=((r6).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r6.xyz=nativeValue21.xyz;
vec4 nativeValue22=((r6).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r6.xyz=nativeValue22.xyz;
vec4 nativeValue23=fract((r6).xyzx);r6.xyz=nativeValue23.xyz;
vec4 nativeValue24=((r0).zzzw)*((r6).xxxy);r0.zw=nativeValue24.zw;
vec4 nativeValue25=((r0).zzzw)*(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x40000000u,0x40000000u)));r0.zw=nativeValue25.zw;
vec4 nativeValue26=((r0).wwww)+((r0).zzzz);r0.z=nativeValue26.z;
vec4 nativeValue27=fma((r6).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r0).zzzz);r0.z=nativeValue27.z;
vec4 nativeValue28=sourceSat(fma((r6).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r0).zzzz));r0.z=nativeValue28.z;
vec4 nativeValue29=fma((r0).zzzz,uintBitsToFloat(uvec4(0x3be56041u,0x3be56041u,0x3be56041u,0x3be56041u)),uintBitsToFloat(uvec4(0x3b449ba6u,0x3b449ba6u,0x3b449ba6u,0x3b449ba6u)));r0.z=nativeValue29.z;
vec4 nativeValue30=sourceSat((r1).wwww);r0.w=nativeValue30.w;
vec4 nativeValue31=fma((r0).wwww,uintBitsToFloat(uvec4(0xc623c000u,0x40154afdu,0x415ccccdu,0x3eb326c0u)),uintBitsToFloat(uvec4(0x44220000u,0xc06b22e6u,0x00000000u,0x3f7dcc42u)));r6.xyzw=nativeValue31.xyzw;
vec4 nativeValue32=((r0).wwww)*((r0).wwww);r7.x=nativeValue32.x;
vec4 nativeValue33=fma((r6).xyxx,(r7).xxxx,(r6).zwzz);r6.xy=nativeValue33.xy;
vec4 nativeValue34=uintBitsToFloat(uvec4(greaterThanEqual((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3d4ccccdu,0x3f800000u))))*0xffffffffu);r7.yzw=nativeValue34.yzw;
vec4 nativeValue35=uintBitsToFloat((floatBitsToUint((r7).yyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r7.yzw=nativeValue35.yzw;
vec4 nativeValue36=((r7).zzzw)+((r7).yyyz);r6.zw=nativeValue36.zw;
vec4 nativeValue37=((r6).zzzw)+(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x358637bdu,0x358637bdu)));r6.zw=nativeValue37.zw;
vec4 nativeValue38=((r6).zzzw)*(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f000000u,0x3f000000u)));r6.zw=nativeValue38.zw;
vec4 nativeValue39=fract((r6).zzzw);r6.zw=nativeValue39.zw;
vec4 nativeValue40=((r6).xyxx)*((r6).zwzz);r6.xy=nativeValue40.xy;
vec4 nativeValue41=((r6).xyxx)+((r6).xyxx);r6.xy=nativeValue41.xy;
vec4 nativeValue42=sourceSat(((r6).yyyy)+((r6).xxxx));r6.x=nativeValue42.x;
vec4 nativeValue43=((r0).zzzz)*((r6).xxxx);r0.z=nativeValue43.z;
vec4 nativeValue44=sourceSat(fma((C_cb0[5]).xxxx,uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)),uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0xbf000000u,0xbf000000u))));r6.x=nativeValue44.x;
vec4 nativeValue45=fma((r6).xxxx,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)),uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r6.x=nativeValue45.x;
vec4 nativeValue46=((r0).zzzz)*((r6).xxxx);r5.w=nativeValue46.w;
vec4 nativeValue47=fma((r0).yyyy,uintBitsToFloat(uvec4(0x3dc66c2bu,0x41c5d16bu,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0xc1bdd16bu,0x00000000u,0x00000000u)));r6.xy=nativeValue47.xy;
vec4 nativeValue48=uintBitsToFloat(uvec4(greaterThanEqual((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f769cfeu,0x3f800000u))))*0xffffffffu);r7.yzw=nativeValue48.yzw;
vec4 nativeValue49=uintBitsToFloat((floatBitsToUint((r7).yzyw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x3f800000u)))));r8.xyw=nativeValue49.xyw;
vec4 nativeValue50=((r8).yyww)+((r8).xxyw);r7.yzw=nativeValue50.yzw;
vec4 nativeValue51=((r7).yyzw)+(uintBitsToFloat(uvec4(0x00000000u,0x358637bdu,0x358637bdu,0x358637bdu)));r7.yzw=nativeValue51.yzw;
vec4 nativeValue52=((r7).yyzw)*(uintBitsToFloat(uvec4(0x00000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r7.yzw=nativeValue52.yzw;
vec4 nativeValue53=fract((r7).yyzw);r7.yzw=nativeValue53.yzw;
vec4 nativeValue54=((r6).xxyx)*((r7).yyzy);r0.yz=nativeValue54.yz;
vec4 nativeValue55=((r0).yyzy)*(uintBitsToFloat(uvec4(0x00000000u,0x40000000u,0x40000000u,0x00000000u)));r0.yz=nativeValue55.yz;
vec4 nativeValue56=((r0).zzzz)+((r0).yyyy);r0.y=nativeValue56.y;
vec4 nativeValue57=fma((r7).wwww,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r0).yyyy);r0.y=nativeValue57.y;
vec4 nativeValue58=sourceSat(fma((r8).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r0).yyyy));r0.y=nativeValue58.y;
vec4 nativeValue59=fma((r0).yyyy,uintBitsToFloat(uvec4(0x43790000u,0x43790000u,0x43790000u,0x43790000u)),uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue59.y;
vec4 nativeValue60=fma((r0).wwww,uintBitsToFloat(uvec4(0xc52e065au,0xc02f8117u,0x3fe74f9cu,0x00000000u)),uintBitsToFloat(uvec4(0x43bcde0au,0x3f8825c8u,0x3f182d06u,0x00000000u)));r6.xyz=nativeValue60.xyz;
vec4 nativeValue61=fma((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0xbea9ac9bu,0xbdffa227u,0xc0d4ca90u)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f80974au,0x4087f0e1u)));r7.yzw=nativeValue61.yzw;
vec4 nativeValue62=fma((r6).xyzx,(r7).xxxx,(r7).yzwy);r6.xyz=nativeValue62.xyz;
vec4 nativeValue63=uintBitsToFloat(uvec4(greaterThanEqual((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x3db851ecu,0x3f3a06d9u,0x3f800000u))))*0xffffffffu);r7.xyzw=nativeValue63.xyzw;
vec4 nativeValue64=uintBitsToFloat((floatBitsToUint((r7).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r7.xyzw=nativeValue64.xyzw;
vec4 nativeValue65=((r7).yzwy)+((r7).xyzx);r7.xyz=nativeValue65.xyz;
vec4 nativeValue66=((r7).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r7.xyz=nativeValue66.xyz;
vec4 nativeValue67=((r7).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r7.xyz=nativeValue67.xyz;
vec4 nativeValue68=fract((r7).xyzx);r7.xyz=nativeValue68.xyz;
vec4 nativeValue69=((r6).xyzx)*((r7).xyzx);r6.xyz=nativeValue69.xyz;
vec4 nativeValue70=((r6).xxxy)+((r6).xxxy);r0.zw=nativeValue70.zw;
vec4 nativeValue71=((r0).wwww)+((r0).zzzz);r0.z=nativeValue71.z;
vec4 nativeValue72=sourceSat(fma((r6).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r0).zzzz));r0.z=nativeValue72.z;
vec4 nativeValue73=((r0).zzzz)*((r0).yyyy);r6.x=nativeValue73.x;
vec4 nativeValue74=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000005u,0x00000005u,0x00000005u,0x00000005u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).xxxx));r0.x=nativeValue74.x;
uint nativeUavAddress75=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress75<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress75]=(r1).xyzw;
vec4 nativeValue76=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r1.xyzw=nativeValue76.xyzw;
uint nativeUavAddress77=(floatBitsToUint((r1).xxxx)).x;
if(nativeUavAddress77<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress77]=(r2).xyzw;
vec4 nativeValue78=(r3).xyxx;r5.xy=nativeValue78.xy;
uint nativeUavAddress79=(floatBitsToUint((r1).yyyy)).x;
if(nativeUavAddress79<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress79]=(r5).xyzw;
vec4 nativeValue80=(r3).zzwz;r6.yz=nativeValue80.yz;
vec4 nativeValue81=(r4).zzzz;r6.w=nativeValue81.w;
uint nativeUavAddress82=(floatBitsToUint((r1).zzzz)).x;
if(nativeUavAddress82<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress82]=(r6).xyzw;
vec4 nativeValue83=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r4.zw=nativeValue83.zw;
uint nativeUavAddress84=(floatBitsToUint((r1).wwww)).x;
if(nativeUavAddress84<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress84]=(r4).xyzw;
}
return;
}

void main(){d2SourceCompute();}
