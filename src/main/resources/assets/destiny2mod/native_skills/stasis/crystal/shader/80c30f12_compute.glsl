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
vec4 nativeValue11=sourceLoad_t0(floatBitsToUint((r0).wwww)).yzwx;r4.w=nativeValue11.w;
vec4 nativeValue12=sourceSat((r4).wwww);r0.y=nativeValue12.y;
vec4 nativeValue13=(uintBitsToFloat(uvec4(0x3e666666u,0x3e666666u,0x3e666666u,0x3e666666u)))*((C_cb13[0]).yyyy);r0.z=nativeValue13.z;
vec4 nativeValue14=fma((C_cb13[0]).yyyy,uintBitsToFloat(uvec4(0x3eb33333u,0x3eb33333u,0x3eb33333u,0x3eb33333u)),(r4).wwww);r0.w=nativeValue14.w;
vec4 nativeValue15=((r0).wwww)+(uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)));r0.w=nativeValue15.w;
vec4 nativeValue16=roundEven((r0).wwww);r5.x=nativeValue16.x;
vec4 nativeValue17=((r0).wwww)+(-((r5).xxxx));r0.w=nativeValue17.w;
vec4 nativeValue18=fma(abs((r0).wwww),uintBitsToFloat(uvec4(0xc1800000u,0xc1800000u,0xc1800000u,0xc1800000u)),uintBitsToFloat(uvec4(0x41000000u,0x41000000u,0x41000000u,0x41000000u)));r5.x=nativeValue18.x;
vec4 nativeValue19=((r0).wwww)*((r5).xxxx);r0.w=nativeValue19.w;
vec4 nativeValue20=fma(abs((r0).wwww),uintBitsToFloat(uvec4(0x3e666666u,0x3e666666u,0x3e666666u,0x3e666666u)),uintBitsToFloat(uvec4(0x3f466666u,0x3f466666u,0x3f466666u,0x3f466666u)));r5.x=nativeValue20.x;
vec4 nativeValue21=((r0).wwww)*((r5).xxxx);r0.w=nativeValue21.w;
vec4 nativeValue22=sourceSat(fma((r0).wwww,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)),uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u))));r0.w=nativeValue22.w;
vec4 nativeValue23=fma((r0).wwww,uintBitsToFloat(uvec4(0xbfaccccdu,0xbfaccccdu,0xbfaccccdu,0xbfaccccdu)),uintBitsToFloat(uvec4(0x3fcccccdu,0x3fcccccdu,0x3fcccccdu,0x3fcccccdu)));r0.w=nativeValue23.w;
vec4 nativeValue24=fma((C_cb13[0]).yyyy,uintBitsToFloat(uvec4(0x3e000000u,0x3e000000u,0x3e000000u,0x3e000000u)),uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)));r5.x=nativeValue24.x;
vec4 nativeValue25=roundEven((r5).xxxx);r5.y=nativeValue25.y;
vec4 nativeValue26=(-((r5).yyyy))+((r5).xxxx);r5.x=nativeValue26.x;
vec4 nativeValue27=fma(abs((r5).xxxx),uintBitsToFloat(uvec4(0xc1800000u,0xc1800000u,0xc1800000u,0xc1800000u)),uintBitsToFloat(uvec4(0x41000000u,0x41000000u,0x41000000u,0x41000000u)));r5.y=nativeValue27.y;
vec4 nativeValue28=((r5).yyyy)*((r5).xxxx);r5.x=nativeValue28.x;
vec4 nativeValue29=fma(abs((r5).xxxx),uintBitsToFloat(uvec4(0x3e666666u,0x3e666666u,0x3e666666u,0x3e666666u)),uintBitsToFloat(uvec4(0x3f466666u,0x3f466666u,0x3f466666u,0x3f466666u)));r5.y=nativeValue29.y;
vec4 nativeValue30=((r5).yyyy)*((r5).xxxx);r5.x=nativeValue30.x;
vec4 nativeValue31=sourceSat(fma((r5).xxxx,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)),uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u))));r5.x=nativeValue31.x;
vec4 nativeValue32=fma((r5).xxxx,uintBitsToFloat(uvec4(0xbe199998u,0xbe199998u,0xbe199998u,0xbe199998u)),uintBitsToFloat(uvec4(0x3f333333u,0x3f333333u,0x3f333333u,0x3f333333u)));r5.x=nativeValue32.x;
vec4 nativeValue33=((r0).wwww)*((r5).xxxx);r5.x=nativeValue33.x;
vec4 nativeValue34=uintBitsToFloat(uvec4(0x00000000u,0x3f800000u,0x00000000u,0x00000000u));r5.yz=nativeValue34.yz;
vec4 nativeValue35=fma(uintBitsToFloat(uvec4(0x40000000u,0xc0000000u,0x00000000u,0x00000000u)),(r5).yxyy,(r5).zxzz);r5.xy=nativeValue35.xy;
vec4 nativeValue36=fma((r0).yyyy,uintBitsToFloat(uvec4(0x4199144au,0xbdce8fb0u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0xc090f9f8u,0x3f10f388u,0x00000000u,0x00000000u)));r6.xy=nativeValue36.xy;
vec4 nativeValue37=fma((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0xc0497b42u,0xbf54713fu)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f800000u,0x3eba9f38u)));r6.zw=nativeValue37.zw;
vec4 nativeValue38=((r0).yyyy)*((r0).yyyy);r0.w=nativeValue38.w;
vec4 nativeValue39=fma((r6).xyxx,(r0).wwww,(r6).zwzz);r6.xy=nativeValue39.xy;
vec4 nativeValue40=uintBitsToFloat(uvec4(greaterThanEqual((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3e9d5cfbu,0x3f800000u,0x00000000u))))*0xffffffffu);r7.xyz=nativeValue40.xyz;
vec4 nativeValue41=uintBitsToFloat((floatBitsToUint((r7).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r7.xyz=nativeValue41.xyz;
vec4 nativeValue42=((r7).yyyz)+((r7).xxxy);r6.zw=nativeValue42.zw;
vec4 nativeValue43=((r6).zzzw)+(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x358637bdu,0x358637bdu)));r6.zw=nativeValue43.zw;
vec4 nativeValue44=((r6).zzzw)*(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f000000u,0x3f000000u)));r6.zw=nativeValue44.zw;
vec4 nativeValue45=fract((r6).zzzw);r6.zw=nativeValue45.zw;
vec4 nativeValue46=((r6).xyxx)*((r6).zwzz);r6.xy=nativeValue46.xy;
vec4 nativeValue47=((r6).xyxx)+((r6).xyxx);r6.xy=nativeValue47.xy;
vec4 nativeValue48=sourceSat(((r6).yyyy)+((r6).xxxx));r0.w=nativeValue48.w;
vec4 nativeValue49=fma((r0).wwww,uintBitsToFloat(uvec4(0x3cb851ebu,0x3cb851ebu,0x3cb851ebu,0x3cb851ebu)),uintBitsToFloat(uvec4(0x3bf5c28fu,0x3bf5c28fu,0x3bf5c28fu,0x3bf5c28fu)));r0.w=nativeValue49.w;
vec4 nativeValue50=sourceSat((r2).wwww);r6.x=nativeValue50.x;
vec4 nativeValue51=fma((r6).xxxx,uintBitsToFloat(uvec4(0xc616bf80u,0x4173dc58u,0xc0003c53u,0x44c263b3u)),uintBitsToFloat(uvec4(0x444714c3u,0xc146e834u,0x3fe8b66bu,0xc58baebau)));r7.xyzw=nativeValue51.xyzw;
vec4 nativeValue52=fma((r6).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x40688577u,0xbdfb34a4u,0x45856f91u)),uintBitsToFloat(uvec4(0x00000000u,0x3f2409c4u,0x3f7603c5u,0xc4a9670cu)));r8.xyzw=nativeValue52.xyzw;
vec4 nativeValue53=((r6).xxxx)*((r6).xxxx);r6.y=nativeValue53.y;
vec4 nativeValue54=fma((r7).xyzw,(r6).yyyy,(r8).xyzw);r7.xyzw=nativeValue54.xyzw;
vec4 nativeValue55=uintBitsToFloat(uvec4(greaterThanEqual((r6).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x3d5af07cu,0x3e5f8056u,0x3f68f5c3u))))*0xffffffffu);r6.xyzw=nativeValue55.xyzw;
vec4 nativeValue56=uintBitsToFloat((floatBitsToUint((r6).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r6.xyzw=nativeValue56.xyzw;
vec4 nativeValue57=((r6).yzwy)+((r6).xyzx);r6.xyz=nativeValue57.xyz;
vec4 nativeValue58=((r6).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r6.xyz=nativeValue58.xyz;
vec4 nativeValue59=((r6).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r6.xyz=nativeValue59.xyz;
vec4 nativeValue60=fract((r6).xyzx);r6.xyz=nativeValue60.xyz;
vec4 nativeValue61=((r7).xyzx)*((r6).xyzx);r6.xyz=nativeValue61.xyz;
vec4 nativeValue62=uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u));r7.x=nativeValue62.x;
vec4 nativeValue63=((r6).xyxx)*((r7).xxxx);r6.xy=nativeValue63.xy;
vec4 nativeValue64=((r6).yyyy)+((r6).xxxx);r6.x=nativeValue64.x;
vec4 nativeValue65=fma((r7).xxxx,(r6).zzzz,(r6).xxxx);r6.x=nativeValue65.x;
vec4 nativeValue66=sourceSat(fma((r7).wwww,(r6).wwww,(r6).xxxx));r6.x=nativeValue66.x;
vec4 nativeValue67=fma((r6).xxxx,uintBitsToFloat(uvec4(0x3f99999au,0x3f99999au,0x3f99999au,0x3f99999au)),uintBitsToFloat(uvec4(0x3d4ccccdu,0x3d4ccccdu,0x3d4ccccdu,0x3d4ccccdu)));r6.x=nativeValue67.x;
vec4 nativeValue68=((r0).wwww)*((r6).xxxx);r4.x=nativeValue68.x;
vec4 nativeValue69=fract((r2).wwww);r0.w=nativeValue69.w;
vec4 nativeValue70=fract((r0).zzzz);r0.z=nativeValue70.z;
vec4 nativeValue71=fma((r0).wwww,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r0).zzzz);r4.z=nativeValue71.z;
vec4 nativeValue72=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000005u,0x00000005u,0x00000005u,0x00000005u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).xxxx));r0.x=nativeValue72.x;
uint nativeUavAddress73=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress73<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress73]=(r1).xyzw;
vec4 nativeValue74=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r1.xyzw=nativeValue74.xyzw;
uint nativeUavAddress75=(floatBitsToUint((r1).xxxx)).x;
if(nativeUavAddress75<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress75]=(r2).xyzw;
vec4 nativeValue76=(r3).xxxy;r5.zw=nativeValue76.zw;
uint nativeUavAddress77=(floatBitsToUint((r1).yyyy)).x;
if(nativeUavAddress77<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress77]=(r5).xyzw;
vec4 nativeValue78=(r3).zzzz;r2.x=nativeValue78.x;
vec4 nativeValue79=fma((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x40800000u,0x00000000u,0xc0a00000u)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x41200000u)));r2.yw=nativeValue79.yw;
uint nativeUavAddress80=(floatBitsToUint((r1).zzzz)).x;
if(nativeUavAddress80<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress80]=(r2).xyyw;
vec4 nativeValue81=(r3).wwww;r4.y=nativeValue81.y;
uint nativeUavAddress82=(floatBitsToUint((r1).wwww)).x;
if(nativeUavAddress82<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress82]=(r4).xyzw;
}
return;
}

void main(){d2SourceCompute();}
