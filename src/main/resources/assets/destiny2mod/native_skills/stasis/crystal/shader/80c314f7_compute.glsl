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
vec4 r0,r1,r2,r3,r4,r5,r6,r7;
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
vec4 nativeValue11=sourceLoad_t0(floatBitsToUint((r0).wwww)).wxyz;r0.yzw=nativeValue11.yzw;
vec4 nativeValue12=sourceSat((r0).wwww);r4.x=nativeValue12.x;
vec4 nativeValue13=((r4).xxxx)*(uintBitsToFloat(uvec4(0x40800000u,0x40800000u,0x40800000u,0x40800000u)));r5.z=nativeValue13.z;
vec4 nativeValue14=fma((r4).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x4581ba8fu,0xbe44e337u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0xc3d08612u,0x3f153f4bu,0x00000000u)));r4.yz=nativeValue14.yz;
vec4 nativeValue15=fma((r4).xxxx,uintBitsToFloat(uvec4(0xc0497b42u,0xbf16d43du,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x3f800000u,0x3e4b3700u,0x00000000u,0x00000000u)));r6.xy=nativeValue15.xy;
vec4 nativeValue16=((r4).xxxx)*((r4).xxxx);r4.w=nativeValue16.w;
vec4 nativeValue17=fma((r4).yyzy,(r4).wwww,(r6).xxyx);r4.yz=nativeValue17.yz;
vec4 nativeValue18=uintBitsToFloat(uvec4(greaterThanEqual((r4).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x3d8f5c29u,0x3f800000u,0x00000000u))))*0xffffffffu);r6.xyz=nativeValue18.xyz;
vec4 nativeValue19=uintBitsToFloat((floatBitsToUint((r6).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r6.xyz=nativeValue19.xyz;
vec4 nativeValue20=((r6).yzyy)+((r6).xyxx);r6.xy=nativeValue20.xy;
vec4 nativeValue21=((r6).xyxx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x00000000u,0x00000000u)));r6.xy=nativeValue21.xy;
vec4 nativeValue22=((r6).xyxx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x00000000u,0x00000000u)));r6.xy=nativeValue22.xy;
vec4 nativeValue23=fract((r6).xyxx);r6.xy=nativeValue23.xy;
vec4 nativeValue24=((r4).yyzy)*((r6).xxyx);r4.yz=nativeValue24.yz;
vec4 nativeValue25=((r4).yyzy)+((r4).yyzy);r4.yz=nativeValue25.yz;
vec4 nativeValue26=sourceSat(((r4).zzzz)+((r4).yyyy));r4.y=nativeValue26.y;
vec4 nativeValue27=fma((r4).yyyy,uintBitsToFloat(uvec4(0x3ca3d70au,0x3ca3d70au,0x3ca3d70au,0x3ca3d70au)),uintBitsToFloat(uvec4(0x3ba3d70au,0x3ba3d70au,0x3ba3d70au,0x3ba3d70au)));r4.y=nativeValue27.y;
vec4 nativeValue28=sourceSat((r3).yyyy);r4.z=nativeValue28.z;
vec4 nativeValue29=fma((r4).zzzz,uintBitsToFloat(uvec4(0xbfe042e1u,0x44c263b3u,0x00000000u,0x45856f91u)),uintBitsToFloat(uvec4(0x3fb41e8au,0xc58baebau,0x3f800000u,0xc4a9670cu)));r6.xyzw=nativeValue29.xyzw;
vec4 nativeValue30=((r4).zzzz)*((r4).zzzz);r4.w=nativeValue30.w;
vec4 nativeValue31=fma((r6).xyxx,(r4).wwww,(r6).zwzz);r6.xy=nativeValue31.xy;
vec4 nativeValue32=uintBitsToFloat(uvec4(greaterThanEqual((r4).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x3f68f5c3u,0x3f800000u,0x00000000u))))*0xffffffffu);r7.xyz=nativeValue32.xyz;
vec4 nativeValue33=uintBitsToFloat((floatBitsToUint((r7).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r7.xyz=nativeValue33.xyz;
vec4 nativeValue34=((r7).yyyz)+((r7).xxxy);r6.zw=nativeValue34.zw;
vec4 nativeValue35=((r6).zzzw)+(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x358637bdu,0x358637bdu)));r6.zw=nativeValue35.zw;
vec4 nativeValue36=((r6).zzzw)*(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f000000u,0x3f000000u)));r6.zw=nativeValue36.zw;
vec4 nativeValue37=fract((r6).zzzw);r6.zw=nativeValue37.zw;
vec4 nativeValue38=((r6).xyxx)*((r6).zwzz);r6.xy=nativeValue38.xy;
vec4 nativeValue39=((r6).xyxx)+((r6).xyxx);r6.xy=nativeValue39.xy;
vec4 nativeValue40=sourceSat(((r6).yyyy)+((r6).xxxx));r6.x=nativeValue40.x;
vec4 nativeValue41=fma((r6).xxxx,uintBitsToFloat(uvec4(0x3f733333u,0x3f733333u,0x3f733333u,0x3f733333u)),uintBitsToFloat(uvec4(0x3d4ccccdu,0x3d4ccccdu,0x3d4ccccdu,0x3d4ccccdu)));r6.x=nativeValue41.x;
vec4 nativeValue42=((r4).yyyy)*((r6).xxxx);r4.y=nativeValue42.y;
vec4 nativeValue43=sourceSat(fma((r3).xxxx,uintBitsToFloat(uvec4(0x3e088872u,0x3e088872u,0x3e088872u,0x3e088872u)),uintBitsToFloat(uvec4(0xbd8888b5u,0xbd8888b5u,0xbd8888b5u,0xbd8888b5u))));r6.x=nativeValue43.x;
vec4 nativeValue44=fma((r6).xxxx,uintBitsToFloat(uvec4(0x3f4ccccdu,0x3f4ccccdu,0x3f4ccccdu,0x3f4ccccdu)),uintBitsToFloat(uvec4(0x3e4ccccdu,0x3e4ccccdu,0x3e4ccccdu,0x3e4ccccdu)));r6.x=nativeValue44.x;
vec4 nativeValue45=((r4).yyyy)*((r6).xxxx);r5.w=nativeValue45.w;
vec4 nativeValue46=fma((r4).zzzz,uintBitsToFloat(uvec4(0x4288bdebu,0xbfb802c9u,0xbf426b51u,0x00000000u)),uintBitsToFloat(uvec4(0xc1f40932u,0x403baf4fu,0x3ff01d11u,0x00000000u)));r6.xyz=nativeValue46.xyz;
vec4 nativeValue47=fma((r4).zzzz,uintBitsToFloat(uvec4(0x00000000u,0xc0031b3bu,0xbfc1a693u,0x00000000u)),uintBitsToFloat(uvec4(0x3f800000u,0x3ef7c372u,0x3ecafcceu,0x00000000u)));r7.xyz=nativeValue47.xyz;
vec4 nativeValue48=fma((r6).xyzx,(r4).wwww,(r7).xyzx);r6.xyz=nativeValue48.xyz;
vec4 nativeValue49=uintBitsToFloat(uvec4(greaterThanEqual((r4).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x3e91eb85u,0x3f19999au,0x3f800000u))))*0xffffffffu);r7.xyzw=nativeValue49.xyzw;
vec4 nativeValue50=uintBitsToFloat((floatBitsToUint((r7).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r7.xyzw=nativeValue50.xyzw;
vec4 nativeValue51=((r7).yyzw)+((r7).xxyz);r4.yzw=nativeValue51.yzw;
vec4 nativeValue52=((r4).yyzw)+(uintBitsToFloat(uvec4(0x00000000u,0x358637bdu,0x358637bdu,0x358637bdu)));r4.yzw=nativeValue52.yzw;
vec4 nativeValue53=((r4).yyzw)*(uintBitsToFloat(uvec4(0x00000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r4.yzw=nativeValue53.yzw;
vec4 nativeValue54=fract((r4).yyzw);r4.yzw=nativeValue54.yzw;
vec4 nativeValue55=((r6).xxyz)*((r4).yyzw);r4.yzw=nativeValue55.yzw;
vec4 nativeValue56=((r4).yyzy)+((r4).yyzy);r4.yz=nativeValue56.yz;
vec4 nativeValue57=((r4).zzzz)+((r4).yyyy);r4.y=nativeValue57.y;
vec4 nativeValue58=sourceSat(fma((r4).wwww,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r4).yyyy));r4.y=nativeValue58.y;
vec4 nativeValue59=fma((r4).yyyy,uintBitsToFloat(uvec4(0x43660000u,0x43660000u,0x43660000u,0x43660000u)),uintBitsToFloat(uvec4(0x41a00000u,0x41a00000u,0x41a00000u,0x41a00000u)));r4.y=nativeValue59.y;
vec4 nativeValue60=sourceSat(((r1).wwww)*(uintBitsToFloat(uvec4(0x40a00000u,0x40a00000u,0x40a00000u,0x40a00000u))));r4.z=nativeValue60.z;
vec4 nativeValue61=(-((r4).zzzz))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r4.z=nativeValue61.z;
vec4 nativeValue62=fma((r4).zzzz,uintBitsToFloat(uvec4(0x40800000u,0x40800000u,0x40800000u,0x40800000u)),uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r4.z=nativeValue62.z;
vec4 nativeValue63=((r4).zzzz)*((r4).yyyy);r6.x=nativeValue63.x;
vec4 nativeValue64=fma((r4).xxxx,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r6.z=nativeValue64.z;
vec4 nativeValue65=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000005u,0x00000005u,0x00000005u,0x00000005u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).xxxx));r0.x=nativeValue65.x;
uint nativeUavAddress66=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress66<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress66]=(r1).xyzw;
vec4 nativeValue67=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r1.xyzw=nativeValue67.xyzw;
uint nativeUavAddress68=(floatBitsToUint((r1).xxxx)).x;
if(nativeUavAddress68<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress68]=(r2).xyzw;
uint nativeUavAddress69=(floatBitsToUint((r1).yyyy)).x;
if(nativeUavAddress69<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress69]=(r3).xyzw;
vec4 nativeValue70=(r0).yyyy;r5.x=nativeValue70.x;
vec4 nativeValue71=(r5).zzzz;r5.yz=nativeValue71.yz;
uint nativeUavAddress72=(floatBitsToUint((r1).zzzz)).x;
if(nativeUavAddress72<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress72]=(r5).xyzw;
vec4 nativeValue73=(r0).zzzw;r6.yw=nativeValue73.yw;
uint nativeUavAddress74=(floatBitsToUint((r1).wwww)).x;
if(nativeUavAddress74<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress74]=(r6).xyzw;
}
return;
}

void main(){d2SourceCompute();}
