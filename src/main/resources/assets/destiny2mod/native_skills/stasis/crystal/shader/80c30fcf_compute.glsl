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
vec4 nativeValue6=uintBitsToFloat((floatBitsToUint((r0).zzzz))+(floatBitsToUint((r0).xyxx)));r0.xy=nativeValue6.xy;
vec4 nativeValue7=sourceLoad_t0(floatBitsToUint((r0).yyyy)).xyzw;r1.xyzw=nativeValue7.xyzw;
vec4 nativeValue8=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000000u)))));r2.xyz=nativeValue8.xyz;
vec4 nativeValue9=sourceLoad_t0(floatBitsToUint((r2).xxxx)).xyzw;r3.xyzw=nativeValue9.xyzw;
vec4 nativeValue10=sourceLoad_t0(floatBitsToUint((r2).yyyy)).xyzw;r4.xyzw=nativeValue10.xyzw;
vec4 nativeValue11=sourceLoad_t0(floatBitsToUint((r2).zzzz)).yzxw;r2.z=nativeValue11.z;
vec4 nativeValue12=sourceSat((r2).zzzz);r0.y=nativeValue12.y;
vec4 nativeValue13=((r0).yyyy)*(uintBitsToFloat(uvec4(0x40800000u,0x40800000u,0x40800000u,0x40800000u)));r5.w=nativeValue13.w;
vec4 nativeValue14=fma((r0).yyyy,uintBitsToFloat(uvec4(0x4581ba8fu,0xbe44e337u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0xc3d08612u,0x3f153f4bu,0x00000000u,0x00000000u)));r6.xy=nativeValue14.xy;
vec4 nativeValue15=fma((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0xc0497b42u,0xbf16d43du)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f800000u,0x3e4b3700u)));r6.zw=nativeValue15.zw;
vec4 nativeValue16=((r0).yyyy)*((r0).yyyy);r0.w=nativeValue16.w;
vec4 nativeValue17=fma((r6).xyxx,(r0).wwww,(r6).zwzz);r6.xy=nativeValue17.xy;
vec4 nativeValue18=uintBitsToFloat(uvec4(greaterThanEqual((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3d8f5c29u,0x3f800000u,0x00000000u))))*0xffffffffu);r7.xyz=nativeValue18.xyz;
vec4 nativeValue19=uintBitsToFloat((floatBitsToUint((r7).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r7.xyz=nativeValue19.xyz;
vec4 nativeValue20=((r7).yyyz)+((r7).xxxy);r0.yw=nativeValue20.yw;
vec4 nativeValue21=((r0).yyyw)+(uintBitsToFloat(uvec4(0x00000000u,0x358637bdu,0x00000000u,0x358637bdu)));r0.yw=nativeValue21.yw;
vec4 nativeValue22=((r0).yyyw)*(uintBitsToFloat(uvec4(0x00000000u,0x3f000000u,0x00000000u,0x3f000000u)));r0.yw=nativeValue22.yw;
vec4 nativeValue23=fract((r0).yyyw);r0.yw=nativeValue23.yw;
vec4 nativeValue24=((r6).xxxy)*((r0).yyyw);r0.yw=nativeValue24.yw;
vec4 nativeValue25=((r0).yyyw)+((r0).yyyw);r0.yw=nativeValue25.yw;
vec4 nativeValue26=sourceSat(((r0).wwww)+((r0).yyyy));r0.y=nativeValue26.y;
vec4 nativeValue27=fma((r0).yyyy,uintBitsToFloat(uvec4(0x3cac0831u,0x3cac0831u,0x3cac0831u,0x3cac0831u)),uintBitsToFloat(uvec4(0x3c1374bcu,0x3c1374bcu,0x3c1374bcu,0x3c1374bcu)));r0.y=nativeValue27.y;
vec4 nativeValue28=sourceSat((r3).wwww);r0.w=nativeValue28.w;
vec4 nativeValue29=fma((r0).wwww,uintBitsToFloat(uvec4(0xbfe042e1u,0x44c263b3u,0x00000000u,0x45856f91u)),uintBitsToFloat(uvec4(0x3fb41e8au,0xc58baebau,0x3f800000u,0xc4a9670cu)));r6.xyzw=nativeValue29.xyzw;
vec4 nativeValue30=((r0).wwww)*((r0).wwww);r7.x=nativeValue30.x;
vec4 nativeValue31=fma((r6).xyxx,(r7).xxxx,(r6).zwzz);r6.xy=nativeValue31.xy;
vec4 nativeValue32=uintBitsToFloat(uvec4(greaterThanEqual((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x3f68f5c3u,0x3f800000u,0x00000000u))))*0xffffffffu);r7.xyz=nativeValue32.xyz;
vec4 nativeValue33=uintBitsToFloat((floatBitsToUint((r7).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r7.xyz=nativeValue33.xyz;
vec4 nativeValue34=((r7).yyyz)+((r7).xxxy);r6.zw=nativeValue34.zw;
vec4 nativeValue35=((r6).zzzw)+(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x358637bdu,0x358637bdu)));r6.zw=nativeValue35.zw;
vec4 nativeValue36=((r6).zzzw)*(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f000000u,0x3f000000u)));r6.zw=nativeValue36.zw;
vec4 nativeValue37=fract((r6).zzzw);r6.zw=nativeValue37.zw;
vec4 nativeValue38=((r6).xyxx)*((r6).zwzz);r6.xy=nativeValue38.xy;
vec4 nativeValue39=((r6).xyxx)+((r6).xyxx);r6.xy=nativeValue39.xy;
vec4 nativeValue40=sourceSat(((r6).yyyy)+((r6).xxxx));r0.w=nativeValue40.w;
vec4 nativeValue41=fma((r0).wwww,uintBitsToFloat(uvec4(0x3f733333u,0x3f733333u,0x3f733333u,0x3f733333u)),uintBitsToFloat(uvec4(0x3d4ccccdu,0x3d4ccccdu,0x3d4ccccdu,0x3d4ccccdu)));r0.w=nativeValue41.w;
vec4 nativeValue42=((r0).wwww)*((r0).yyyy);r2.x=nativeValue42.x;
uint nativeUavAddress43=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress43<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress43]=(r1).xyzw;
vec4 nativeValue44=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000001u,0x00000002u,0x00000003u)))));r0.yzw=nativeValue44.yzw;
uint nativeUavAddress45=(floatBitsToUint((r0).yyyy)).x;
if(nativeUavAddress45<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress45]=(r3).xyzw;
vec4 nativeValue46=(r4).xyzx;r5.xyz=nativeValue46.xyz;
uint nativeUavAddress47=(floatBitsToUint((r0).zzzz)).x;
if(nativeUavAddress47<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress47]=(r5).xyzw;
vec4 nativeValue48=(r4).wwww;r2.y=nativeValue48.y;
vec4 nativeValue49=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.w=nativeValue49.w;
uint nativeUavAddress50=(floatBitsToUint((r0).wwww)).x;
if(nativeUavAddress50<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress50]=(r2).xyzw;
}
return;
}

void main(){d2SourceCompute();}
