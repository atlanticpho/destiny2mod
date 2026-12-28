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
vec4 r0,r1,r2,r3,r4,r5,r6,r7,r8,r9;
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
vec4 nativeValue10=sourceLoad_t0(floatBitsToUint((r2).zzzz)).wxyz;r5.xyzw=nativeValue10.xyzw;
vec4 nativeValue11=sourceLoad_t0(floatBitsToUint((r2).wwww)).wxyz;r2.xyzw=nativeValue11.xyzw;
vec4 nativeValue12=sourceSat((r5).xxxx);r0.y=nativeValue12.y;
vec4 nativeValue13=sourceSat((r2).yyyy);r0.z=nativeValue13.z;
vec4 nativeValue14=fma((r0).zzzz,uintBitsToFloat(uvec4(0x40959f23u,0x3e299e95u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0x3f55985bu,0x00000000u,0x00000000u)));r6.xy=nativeValue14.xy;
vec4 nativeValue15=uintBitsToFloat(uvec4(greaterThanEqual((r0).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x3e3d70a4u,0x3f800000u,0x00000000u))))*0xffffffffu);r7.xyz=nativeValue15.xyz;
vec4 nativeValue16=uintBitsToFloat((floatBitsToUint((r7).xyxz))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x3f800000u)))));r7.xyw=nativeValue16.xyw;
vec4 nativeValue17=((r7).ywwy)+((r7).xywx);r7.xyz=nativeValue17.xyz;
vec4 nativeValue18=((r7).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r7.xyz=nativeValue18.xyz;
vec4 nativeValue19=((r7).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r7.xyz=nativeValue19.xyz;
vec4 nativeValue20=fract((r7).xyzx);r7.xyz=nativeValue20.xyz;
vec4 nativeValue21=((r6).xxxy)*((r7).xxxy);r0.zw=nativeValue21.zw;
vec4 nativeValue22=((r0).zzzw)*(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x40000000u,0x40000000u)));r0.zw=nativeValue22.zw;
vec4 nativeValue23=((r0).wwww)+((r0).zzzz);r0.z=nativeValue23.z;
vec4 nativeValue24=fma((r7).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r0).zzzz);r0.z=nativeValue24.z;
vec4 nativeValue25=fma((r7).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r0).zzzz);r0.z=nativeValue25.z;
vec4 nativeValue26=sourceMin((r0).zzzz,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.z=nativeValue26.z;
vec4 nativeValue27=fma((r0).zzzz,uintBitsToFloat(uvec4(0xbf400000u,0xbf400000u,0xbf400000u,0xbf400000u)),uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r6.x=nativeValue27.x;
vec4 nativeValue28=((r0).yyyy)*(uintBitsToFloat(uvec4(0x40800000u,0x40800000u,0x40800000u,0x40800000u)));r7.w=nativeValue28.w;
vec4 nativeValue29=fma((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x4581ba8fu,0xbe44e337u)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0xc3d08612u,0x3f153f4bu)));r0.zw=nativeValue29.zw;
vec4 nativeValue30=fma((r0).yyyy,uintBitsToFloat(uvec4(0xc0497b42u,0xbf16d43du,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x3f800000u,0x3e4b3700u,0x00000000u,0x00000000u)));r8.xy=nativeValue30.xy;
vec4 nativeValue31=((r0).yyyy)*((r0).yyyy);r8.z=nativeValue31.z;
vec4 nativeValue32=fma((r0).zzzw,(r8).zzzz,(r8).xxxy);r0.zw=nativeValue32.zw;
vec4 nativeValue33=uintBitsToFloat(uvec4(greaterThanEqual((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3d8f5c29u,0x3f800000u,0x00000000u))))*0xffffffffu);r8.xyz=nativeValue33.xyz;
vec4 nativeValue34=uintBitsToFloat((floatBitsToUint((r8).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r8.xyz=nativeValue34.xyz;
vec4 nativeValue35=((r8).yzyy)+((r8).xyxx);r8.xy=nativeValue35.xy;
vec4 nativeValue36=((r8).xyxx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x00000000u,0x00000000u)));r8.xy=nativeValue36.xy;
vec4 nativeValue37=((r8).xyxx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x00000000u,0x00000000u)));r8.xy=nativeValue37.xy;
vec4 nativeValue38=fract((r8).xyxx);r8.xy=nativeValue38.xy;
vec4 nativeValue39=((r0).zzwz)*((r8).xxyx);r0.yz=nativeValue39.yz;
vec4 nativeValue40=((r0).yyzy)+((r0).yyzy);r0.yz=nativeValue40.yz;
vec4 nativeValue41=sourceSat(((r0).zzzz)+((r0).yyyy));r0.y=nativeValue41.y;
vec4 nativeValue42=fma((r0).yyyy,uintBitsToFloat(uvec4(0x3c75c28fu,0x3c75c28fu,0x3c75c28fu,0x3c75c28fu)),uintBitsToFloat(uvec4(0x3ba3d70au,0x3ba3d70au,0x3ba3d70au,0x3ba3d70au)));r0.y=nativeValue42.y;
vec4 nativeValue43=sourceSat((r4).zzzz);r0.z=nativeValue43.z;
vec4 nativeValue44=fma((r0).zzzz,uintBitsToFloat(uvec4(0xbfe042e1u,0x44c263b3u,0x00000000u,0x45856f91u)),uintBitsToFloat(uvec4(0x3fb41e8au,0xc58baebau,0x3f800000u,0xc4a9670cu)));r8.xyzw=nativeValue44.xyzw;
vec4 nativeValue45=((r0).zzzz)*((r0).zzzz);r0.w=nativeValue45.w;
vec4 nativeValue46=fma((r8).xyxx,(r0).wwww,(r8).zwzz);r8.xy=nativeValue46.xy;
vec4 nativeValue47=uintBitsToFloat(uvec4(greaterThanEqual((r0).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x3f68f5c3u,0x3f800000u,0x00000000u))))*0xffffffffu);r9.xyz=nativeValue47.xyz;
vec4 nativeValue48=uintBitsToFloat((floatBitsToUint((r9).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r9.xyz=nativeValue48.xyz;
vec4 nativeValue49=((r9).yyyz)+((r9).xxxy);r8.zw=nativeValue49.zw;
vec4 nativeValue50=((r8).zzzw)+(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x358637bdu,0x358637bdu)));r8.zw=nativeValue50.zw;
vec4 nativeValue51=((r8).zzzw)*(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f000000u,0x3f000000u)));r8.zw=nativeValue51.zw;
vec4 nativeValue52=fract((r8).zzzw);r8.zw=nativeValue52.zw;
vec4 nativeValue53=((r8).xyxx)*((r8).zwzz);r8.xy=nativeValue53.xy;
vec4 nativeValue54=((r8).xyxx)+((r8).xyxx);r8.xy=nativeValue54.xy;
vec4 nativeValue55=sourceSat(((r8).yyyy)+((r8).xxxx));r8.x=nativeValue55.x;
vec4 nativeValue56=fma((r8).xxxx,uintBitsToFloat(uvec4(0x3f733333u,0x3f733333u,0x3f733333u,0x3f733333u)),uintBitsToFloat(uvec4(0x3d4ccccdu,0x3d4ccccdu,0x3d4ccccdu,0x3d4ccccdu)));r8.x=nativeValue56.x;
vec4 nativeValue57=((r0).yyyy)*((r8).xxxx);r0.y=nativeValue57.y;
vec4 nativeValue58=sourceSat(fma((r4).yyyy,uintBitsToFloat(uvec4(0x3e088872u,0x3e088872u,0x3e088872u,0x3e088872u)),uintBitsToFloat(uvec4(0xbd8888b5u,0xbd8888b5u,0xbd8888b5u,0xbd8888b5u))));r8.x=nativeValue58.x;
vec4 nativeValue59=fma((r8).xxxx,uintBitsToFloat(uvec4(0x3f4ccccdu,0x3f4ccccdu,0x3f4ccccdu,0x3f4ccccdu)),uintBitsToFloat(uvec4(0x3e4ccccdu,0x3e4ccccdu,0x3e4ccccdu,0x3e4ccccdu)));r8.x=nativeValue59.x;
vec4 nativeValue60=((r0).yyyy)*((r8).xxxx);r6.y=nativeValue60.y;
vec4 nativeValue61=fma((r0).zzzz,uintBitsToFloat(uvec4(0x457e2432u,0x408694b8u,0xbe7def85u,0x00000000u)),uintBitsToFloat(uvec4(0xc3e726c9u,0xbf6e8c37u,0x3f0393abu,0x00000000u)));r8.xyz=nativeValue61.xyz;
vec4 nativeValue62=fma((r0).zzzz,uintBitsToFloat(uvec4(0x00000000u,0xbf28916du,0xbea59d56u,0x00000000u)),uintBitsToFloat(uvec4(0x3f800000u,0x3e2be165u,0x3d6b6e0du,0x00000000u)));r9.xyz=nativeValue62.xyz;
vec4 nativeValue63=fma((r8).xyzx,(r0).wwww,(r9).xyzx);r8.xyz=nativeValue63.xyz;
vec4 nativeValue64=uintBitsToFloat(uvec4(greaterThanEqual((r0).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x3d99999au,0x3e99999au,0x3f800000u))))*0xffffffffu);r9.xyzw=nativeValue64.xyzw;
vec4 nativeValue65=uintBitsToFloat((floatBitsToUint((r9).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r9.xyzw=nativeValue65.xyzw;
vec4 nativeValue66=((r9).yyzw)+((r9).xxyz);r0.yzw=nativeValue66.yzw;
vec4 nativeValue67=((r0).yyzw)+(uintBitsToFloat(uvec4(0x00000000u,0x358637bdu,0x358637bdu,0x358637bdu)));r0.yzw=nativeValue67.yzw;
vec4 nativeValue68=((r0).yyzw)*(uintBitsToFloat(uvec4(0x00000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r0.yzw=nativeValue68.yzw;
vec4 nativeValue69=fract((r0).yyzw);r0.yzw=nativeValue69.yzw;
vec4 nativeValue70=((r8).xxyz)*((r0).yyzw);r0.yzw=nativeValue70.yzw;
vec4 nativeValue71=((r0).yyzy)+((r0).yyzy);r0.yz=nativeValue71.yz;
vec4 nativeValue72=((r0).zzzz)+((r0).yyyy);r0.y=nativeValue72.y;
vec4 nativeValue73=sourceSat(fma((r0).wwww,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r0).yyyy));r0.y=nativeValue73.y;
vec4 nativeValue74=fma((r0).yyyy,uintBitsToFloat(uvec4(0x41300000u,0x41300000u,0x41300000u,0x41300000u)),uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue74.y;
vec4 nativeValue75=sourceSat(((r1).wwww)*(uintBitsToFloat(uvec4(0x40a00000u,0x40a00000u,0x40a00000u,0x40a00000u))));r0.z=nativeValue75.z;
vec4 nativeValue76=(-((r0).zzzz))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.z=nativeValue76.z;
vec4 nativeValue77=fma((r0).zzzz,uintBitsToFloat(uvec4(0x40800000u,0x40800000u,0x40800000u,0x40800000u)),uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.z=nativeValue77.z;
vec4 nativeValue78=((r0).zzzz)*((r0).yyyy);r6.z=nativeValue78.z;
vec4 nativeValue79=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000007u,0x00000007u,0x00000007u,0x00000007u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).xxxx));r0.x=nativeValue79.x;
uint nativeUavAddress80=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress80<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress80]=(r1).xyzw;
vec4 nativeValue81=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r1.xyzw=nativeValue81.xyzw;
uint nativeUavAddress82=(floatBitsToUint((r1).xxxx)).x;
if(nativeUavAddress82<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress82]=(r3).xyzw;
uint nativeUavAddress83=(floatBitsToUint((r1).yyyy)).x;
if(nativeUavAddress83<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress83]=(r4).xyzw;
vec4 nativeValue84=(r5).yzyy;r7.xy=nativeValue84.xy;
vec4 nativeValue85=(r7).wwww;r7.zw=nativeValue85.zw;
uint nativeUavAddress86=(floatBitsToUint((r1).zzzz)).x;
if(nativeUavAddress86<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress86]=(r7).xyzw;
vec4 nativeValue87=(r5).wwww;r6.w=nativeValue87.w;
uint nativeUavAddress88=(floatBitsToUint((r1).wwww)).x;
if(nativeUavAddress88<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress88]=(r6).xyzw;
vec4 nativeValue89=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000005u,0x00000006u,0x00000000u)))));r0.yz=nativeValue89.yz;
vec4 nativeValue90=(r2).yyzw;r5.yzw=nativeValue90.yzw;
uint nativeUavAddress91=(floatBitsToUint((r0).yyyy)).x;
if(nativeUavAddress91<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress91]=(r5).xyzw;
vec4 nativeValue92=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.yzw=nativeValue92.yzw;
uint nativeUavAddress93=(floatBitsToUint((r0).zzzz)).x;
if(nativeUavAddress93<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress93]=(r2).xyzw;
}
return;
}

void main(){d2SourceCompute();}
