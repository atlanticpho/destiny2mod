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
vec4 nativeValue13=((r0).yyyy)*(uintBitsToFloat(uvec4(0x40800000u,0x40800000u,0x40800000u,0x40800000u)));r6.w=nativeValue13.w;
vec4 nativeValue14=fma((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x4581ba8fu,0xbe44e337u)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0xc3d08612u,0x3f153f4bu)));r0.zw=nativeValue14.zw;
vec4 nativeValue15=fma((r0).yyyy,uintBitsToFloat(uvec4(0xc0497b42u,0xbf16d43du,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x3f800000u,0x3e4b3700u,0x00000000u,0x00000000u)));r7.xy=nativeValue15.xy;
vec4 nativeValue16=((r0).yyyy)*((r0).yyyy);r7.z=nativeValue16.z;
vec4 nativeValue17=fma((r0).zzzw,(r7).zzzz,(r7).xxxy);r0.zw=nativeValue17.zw;
vec4 nativeValue18=uintBitsToFloat(uvec4(greaterThanEqual((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3d8f5c29u,0x3f800000u,0x00000000u))))*0xffffffffu);r7.xyz=nativeValue18.xyz;
vec4 nativeValue19=uintBitsToFloat((floatBitsToUint((r7).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r7.xyz=nativeValue19.xyz;
vec4 nativeValue20=((r7).yzyy)+((r7).xyxx);r7.xy=nativeValue20.xy;
vec4 nativeValue21=((r7).xyxx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x00000000u,0x00000000u)));r7.xy=nativeValue21.xy;
vec4 nativeValue22=((r7).xyxx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x00000000u,0x00000000u)));r7.xy=nativeValue22.xy;
vec4 nativeValue23=fract((r7).xyxx);r7.xy=nativeValue23.xy;
vec4 nativeValue24=((r0).zzwz)*((r7).xxyx);r0.yz=nativeValue24.yz;
vec4 nativeValue25=((r0).yyzy)+((r0).yyzy);r0.yz=nativeValue25.yz;
vec4 nativeValue26=sourceSat(((r0).zzzz)+((r0).yyyy));r0.y=nativeValue26.y;
vec4 nativeValue27=fma((r0).yyyy,uintBitsToFloat(uvec4(0x3d3851ecu,0x3d3851ecu,0x3d3851ecu,0x3d3851ecu)),uintBitsToFloat(uvec4(0x3ba3d70au,0x3ba3d70au,0x3ba3d70au,0x3ba3d70au)));r0.y=nativeValue27.y;
vec4 nativeValue28=sourceSat((r4).zzzz);r0.z=nativeValue28.z;
vec4 nativeValue29=fma((r0).zzzz,uintBitsToFloat(uvec4(0xbfe042e1u,0x44c263b3u,0x00000000u,0x45856f91u)),uintBitsToFloat(uvec4(0x3fb41e8au,0xc58baebau,0x3f800000u,0xc4a9670cu)));r7.xyzw=nativeValue29.xyzw;
vec4 nativeValue30=((r0).zzzz)*((r0).zzzz);r0.w=nativeValue30.w;
vec4 nativeValue31=fma((r7).xyxx,(r0).wwww,(r7).zwzz);r7.xy=nativeValue31.xy;
vec4 nativeValue32=uintBitsToFloat(uvec4(greaterThanEqual((r0).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x3f68f5c3u,0x3f800000u,0x00000000u))))*0xffffffffu);r8.xyz=nativeValue32.xyz;
vec4 nativeValue33=uintBitsToFloat((floatBitsToUint((r8).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r8.xyz=nativeValue33.xyz;
vec4 nativeValue34=((r8).yyyz)+((r8).xxxy);r7.zw=nativeValue34.zw;
vec4 nativeValue35=((r7).zzzw)+(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x358637bdu,0x358637bdu)));r7.zw=nativeValue35.zw;
vec4 nativeValue36=((r7).zzzw)*(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f000000u,0x3f000000u)));r7.zw=nativeValue36.zw;
vec4 nativeValue37=fract((r7).zzzw);r7.zw=nativeValue37.zw;
vec4 nativeValue38=((r7).xyxx)*((r7).zwzz);r7.xy=nativeValue38.xy;
vec4 nativeValue39=((r7).xyxx)+((r7).xyxx);r7.xy=nativeValue39.xy;
vec4 nativeValue40=sourceSat(((r7).yyyy)+((r7).xxxx));r7.x=nativeValue40.x;
vec4 nativeValue41=fma((r7).xxxx,uintBitsToFloat(uvec4(0x3f733333u,0x3f733333u,0x3f733333u,0x3f733333u)),uintBitsToFloat(uvec4(0x3d4ccccdu,0x3d4ccccdu,0x3d4ccccdu,0x3d4ccccdu)));r7.x=nativeValue41.x;
vec4 nativeValue42=((r0).yyyy)*((r7).xxxx);r0.y=nativeValue42.y;
vec4 nativeValue43=sourceSat(fma((r4).yyyy,uintBitsToFloat(uvec4(0x3e088872u,0x3e088872u,0x3e088872u,0x3e088872u)),uintBitsToFloat(uvec4(0xbd8888b5u,0xbd8888b5u,0xbd8888b5u,0xbd8888b5u))));r7.x=nativeValue43.x;
vec4 nativeValue44=fma((r7).xxxx,uintBitsToFloat(uvec4(0x3f4ccccdu,0x3f4ccccdu,0x3f4ccccdu,0x3f4ccccdu)),uintBitsToFloat(uvec4(0x3e4ccccdu,0x3e4ccccdu,0x3e4ccccdu,0x3e4ccccdu)));r7.x=nativeValue44.x;
vec4 nativeValue45=((r0).yyyy)*((r7).xxxx);r7.x=nativeValue45.x;
vec4 nativeValue46=fma((r0).zzzz,uintBitsToFloat(uvec4(0xc0412f3cu,0xc00888e8u,0xc2700608u,0x00000000u)),uintBitsToFloat(uvec4(0x3ea04a30u,0x410c802cu,0x433070b2u,0x00000000u)));r8.xyz=nativeValue46.xyz;
vec4 nativeValue47=fma((r0).zzzz,uintBitsToFloat(uvec4(0x00000000u,0xc13046d4u,0xc32ce6f8u,0x00000000u)),uintBitsToFloat(uvec4(0x3f800000u,0x408bde2du,0x4261df24u,0x00000000u)));r9.xyz=nativeValue47.xyz;
vec4 nativeValue48=fma((r8).xyzx,(r0).wwww,(r9).xyzx);r8.xyz=nativeValue48.xyz;
vec4 nativeValue49=uintBitsToFloat(uvec4(greaterThanEqual((r0).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x3f1851ecu,0x3f747ae1u,0x3f800000u))))*0xffffffffu);r9.xyzw=nativeValue49.xyzw;
vec4 nativeValue50=uintBitsToFloat((floatBitsToUint((r9).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r9.xyzw=nativeValue50.xyzw;
vec4 nativeValue51=((r9).yyzw)+((r9).xxyz);r0.yzw=nativeValue51.yzw;
vec4 nativeValue52=((r0).yyzw)+(uintBitsToFloat(uvec4(0x00000000u,0x358637bdu,0x358637bdu,0x358637bdu)));r0.yzw=nativeValue52.yzw;
vec4 nativeValue53=((r0).yyzw)*(uintBitsToFloat(uvec4(0x00000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r0.yzw=nativeValue53.yzw;
vec4 nativeValue54=fract((r0).yyzw);r0.yzw=nativeValue54.yzw;
vec4 nativeValue55=((r8).xxyz)*((r0).yyzw);r0.yzw=nativeValue55.yzw;
vec4 nativeValue56=((r0).yyzy)+((r0).yyzy);r0.yz=nativeValue56.yz;
vec4 nativeValue57=((r0).zzzz)+((r0).yyyy);r0.y=nativeValue57.y;
vec4 nativeValue58=sourceSat(fma((r0).wwww,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r0).yyyy));r0.y=nativeValue58.y;
vec4 nativeValue59=fma((r0).yyyy,uintBitsToFloat(uvec4(0x43790000u,0x43790000u,0x43790000u,0x43790000u)),uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue59.y;
vec4 nativeValue60=sourceSat(((r1).wwww)*(uintBitsToFloat(uvec4(0x40a00000u,0x40a00000u,0x40a00000u,0x40a00000u))));r0.z=nativeValue60.z;
vec4 nativeValue61=(-((r0).zzzz))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.z=nativeValue61.z;
vec4 nativeValue62=fma((r0).zzzz,uintBitsToFloat(uvec4(0x40800000u,0x40800000u,0x40800000u,0x40800000u)),uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.z=nativeValue62.z;
vec4 nativeValue63=((r0).zzzz)*((r0).yyyy);r7.y=nativeValue63.y;
vec4 nativeValue64=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000007u,0x00000007u,0x00000007u,0x00000007u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).xxxx));r0.x=nativeValue64.x;
uint nativeUavAddress65=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress65<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress65]=(r1).xyzw;
vec4 nativeValue66=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r1.xyzw=nativeValue66.xyzw;
uint nativeUavAddress67=(floatBitsToUint((r1).xxxx)).x;
if(nativeUavAddress67<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress67]=(r3).xyzw;
uint nativeUavAddress68=(floatBitsToUint((r1).yyyy)).x;
if(nativeUavAddress68<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress68]=(r4).xyzw;
vec4 nativeValue69=(r5).yzyy;r6.xy=nativeValue69.xy;
vec4 nativeValue70=(r6).wwww;r6.zw=nativeValue70.zw;
uint nativeUavAddress71=(floatBitsToUint((r1).zzzz)).x;
if(nativeUavAddress71<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress71]=(r6).xyzw;
vec4 nativeValue72=(r5).wwww;r7.z=nativeValue72.z;
vec4 nativeValue73=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r7.w=nativeValue73.w;
uint nativeUavAddress74=(floatBitsToUint((r1).wwww)).x;
if(nativeUavAddress74<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress74]=(r7).xyzw;
vec4 nativeValue75=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000005u,0x00000006u,0x00000000u)))));r0.yz=nativeValue75.yz;
vec4 nativeValue76=(r2).yyzw;r5.yzw=nativeValue76.yzw;
uint nativeUavAddress77=(floatBitsToUint((r0).yyyy)).x;
if(nativeUavAddress77<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress77]=(r5).xyzw;
vec4 nativeValue78=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.yzw=nativeValue78.yzw;
uint nativeUavAddress79=(floatBitsToUint((r0).zzzz)).x;
if(nativeUavAddress79<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress79]=(r2).xyzw;
}
return;
}

void main(){d2SourceCompute();}
