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
vec4 nativeValue11=sourceLoad_t0(floatBitsToUint((r0).wwww)).zxyw;r4.xyz=nativeValue11.xyz;
vec4 nativeValue12=sourceSat((r4).yyyy);r0.y=nativeValue12.y;
vec4 nativeValue13=fma((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0xbfa34f72u,0xc051a7b9u)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x40634f72u,0x3f800000u)));r0.zw=nativeValue13.zw;
vec4 nativeValue14=((r0).yyyy)*((r0).yyyy);r0.y=nativeValue14.y;
vec4 nativeValue15=sourceSat(fma((r0).zzzz,(r0).yyyy,(r0).wwww));r0.y=nativeValue15.y;
vec4 nativeValue16=fma((r0).yyyy,uintBitsToFloat(uvec4(0x3c75c290u,0x3c75c290u,0x3c75c290u,0x3c75c290u)),uintBitsToFloat(uvec4(0x3c23d70au,0x3c23d70au,0x3c23d70au,0x3c23d70au)));r0.y=nativeValue16.y;
vec4 nativeValue17=sourceSat((r2).wwww);r0.z=nativeValue17.z;
vec4 nativeValue18=fma((r0).zzzz,uintBitsToFloat(uvec4(0xc393d1ceu,0x3e473e25u,0x00000000u,0xc038290fu)),uintBitsToFloat(uvec4(0x42a899c5u,0x3f92cd6cu,0x00000000u,0x3fc49cedu)));r5.xyzw=nativeValue18.xyzw;
vec4 nativeValue19=((r0).zzzz)*((r0).zzzz);r0.w=nativeValue19.w;
vec4 nativeValue20=fma((r5).xyxx,(r0).wwww,(r5).zwzz);r5.xy=nativeValue20.xy;
vec4 nativeValue21=uintBitsToFloat(uvec4(greaterThanEqual((r0).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x3e503687u,0x3f800000u,0x00000000u))))*0xffffffffu);r6.xyz=nativeValue21.xyz;
vec4 nativeValue22=uintBitsToFloat((floatBitsToUint((r6).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r6.xyz=nativeValue22.xyz;
vec4 nativeValue23=((r6).yyyz)+((r6).xxxy);r5.zw=nativeValue23.zw;
vec4 nativeValue24=((r5).zzzw)+(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x358637bdu,0x358637bdu)));r5.zw=nativeValue24.zw;
vec4 nativeValue25=((r5).zzzw)*(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f000000u,0x3f000000u)));r5.zw=nativeValue25.zw;
vec4 nativeValue26=fract((r5).zzzw);r5.zw=nativeValue26.zw;
vec4 nativeValue27=((r5).xyxx)*((r5).zwzz);r5.xy=nativeValue27.xy;
vec4 nativeValue28=((r5).xyxx)+((r5).xyxx);r5.xy=nativeValue28.xy;
vec4 nativeValue29=sourceSat(((r5).yyyy)+((r5).xxxx));r5.x=nativeValue29.x;
vec4 nativeValue30=((r0).yyyy)*((r5).xxxx);r0.y=nativeValue30.y;
vec4 nativeValue31=sourceSat(fma((C_cb0[4]).yyyy,uintBitsToFloat(uvec4(0x3e4ccccdu,0x3e4ccccdu,0x3e4ccccdu,0x3e4ccccdu)),uintBitsToFloat(uvec4(0xbf19999au,0xbf19999au,0xbf19999au,0xbf19999au))));r5.x=nativeValue31.x;
vec4 nativeValue32=fma((r5).xxxx,uintBitsToFloat(uvec4(0x3f400000u,0x3f400000u,0x3f400000u,0x3f400000u)),uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)));r5.x=nativeValue32.x;
vec4 nativeValue33=((r0).yyyy)*((r5).xxxx);r5.z=nativeValue33.z;
vec4 nativeValue34=sourceSat((C_cb0[2]).xxxx);r0.y=nativeValue34.y;
vec4 nativeValue35=fma((r0).yyyy,uintBitsToFloat(uvec4(0xbeb13b19u,0xbeb13b19u,0xbeb13b19u,0xbeb13b19u)),uintBitsToFloat(uvec4(0x3fac4ec6u,0x3fac4ec6u,0x3fac4ec6u,0x3fac4ec6u)));r6.x=nativeValue35.x;
vec4 nativeValue36=((r0).yyyy)*((r0).yyyy);r0.y=nativeValue36.y;
vec4 nativeValue37=((r0).yyyy)*((r6).xxxx);r0.y=nativeValue37.y;
vec4 nativeValue38=sourceMin((r0).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue38.y;
vec4 nativeValue39=sourceSat((r1).wwww);r6.x=nativeValue39.x;
vec4 nativeValue40=((r0).yyyy)+(-((r6).xxxx));r0.y=nativeValue40.y;
vec4 nativeValue41=((r0).yyyy)+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r5.w=nativeValue41.w;
vec4 nativeValue42=fma((r0).zzzz,uintBitsToFloat(uvec4(0x3e637048u,0x4586d6f8u,0x3eaf6e83u,0x463e814eu)),uintBitsToFloat(uvec4(0x3f14ca60u,0xc64474bbu,0x00000000u,0xc575e038u)));r6.xyzw=nativeValue42.xyzw;
vec4 nativeValue43=fma((r6).xyxx,(r0).wwww,(r6).zwzz);r6.xy=nativeValue43.xy;
vec4 nativeValue44=uintBitsToFloat(uvec4(greaterThanEqual((r0).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x3f6e147bu,0x3f800000u,0x00000000u))))*0xffffffffu);r7.xyz=nativeValue44.xyz;
vec4 nativeValue45=uintBitsToFloat((floatBitsToUint((r7).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r7.xyz=nativeValue45.xyz;
vec4 nativeValue46=((r7).yyyz)+((r7).xxxy);r6.zw=nativeValue46.zw;
vec4 nativeValue47=((r6).zzzw)+(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x358637bdu,0x358637bdu)));r6.zw=nativeValue47.zw;
vec4 nativeValue48=((r6).zzzw)*(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f000000u,0x3f000000u)));r6.zw=nativeValue48.zw;
vec4 nativeValue49=fract((r6).zzzw);r6.zw=nativeValue49.zw;
vec4 nativeValue50=((r6).xyxx)*((r6).zwzz);r6.xy=nativeValue50.xy;
vec4 nativeValue51=((r6).xyxx)+((r6).xyxx);r6.xy=nativeValue51.xy;
vec4 nativeValue52=sourceSat(((r6).yyyy)+((r6).xxxx));r0.y=nativeValue52.y;
vec4 nativeValue53=((r0).yyyy)*(uintBitsToFloat(uvec4(0x43fa0000u,0x43fa0000u,0x43fa0000u,0x43fa0000u)));r6.x=nativeValue53.x;
vec4 nativeValue54=fma((r0).zzzz,uintBitsToFloat(uvec4(0xc0831cf3u,0x43500a37u,0x00000000u,0x43f5b4c1u)),uintBitsToFloat(uvec4(0x409ad9f9u,0xc40b7105u,0x00000000u,0xc30dafa6u)));r7.xyzw=nativeValue54.xyzw;
vec4 nativeValue55=fma((r7).xxxy,(r0).wwww,(r7).zzzw);r0.yw=nativeValue55.yw;
vec4 nativeValue56=uintBitsToFloat(uvec4(greaterThanEqual((r0).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x3f4990f3u,0x3f800000u,0x00000000u))))*0xffffffffu);r7.xyz=nativeValue56.xyz;
vec4 nativeValue57=uintBitsToFloat((floatBitsToUint((r7).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r7.xyz=nativeValue57.xyz;
vec4 nativeValue58=((r7).yzyy)+((r7).xyxx);r7.xy=nativeValue58.xy;
vec4 nativeValue59=((r7).xyxx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x00000000u,0x00000000u)));r7.xy=nativeValue59.xy;
vec4 nativeValue60=((r7).xyxx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x00000000u,0x00000000u)));r7.xy=nativeValue60.xy;
vec4 nativeValue61=fract((r7).xyxx);r7.xy=nativeValue61.xy;
vec4 nativeValue62=((r0).yywy)*((r7).xxyx);r0.yz=nativeValue62.yz;
vec4 nativeValue63=((r0).yyzy)+((r0).yyzy);r0.yz=nativeValue63.yz;
vec4 nativeValue64=sourceSat(((r0).zzzz)+((r0).yyyy));r0.y=nativeValue64.y;
vec4 nativeValue65=fma((r0).yyyy,uintBitsToFloat(uvec4(0x3e60589cu,0x3e42ab69u,0x3ebf6534u,0x00000000u)),uintBitsToFloat(uvec4(0x3d10a351u,0x3ca9d628u,0x3eb154a8u,0x00000000u)));r7.xyz=nativeValue65.xyz;
vec4 nativeValue66=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000006u,0x00000006u,0x00000006u,0x00000006u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).xxxx));r0.x=nativeValue66.x;
uint nativeUavAddress67=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress67<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress67]=(r1).xyzw;
vec4 nativeValue68=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r1.xyzw=nativeValue68.xyzw;
uint nativeUavAddress69=(floatBitsToUint((r1).xxxx)).x;
if(nativeUavAddress69<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress69]=(r2).xyzw;
vec4 nativeValue70=(r3).xxxx;r7.w=nativeValue70.w;
uint nativeUavAddress71=(floatBitsToUint((r1).yyyy)).x;
if(nativeUavAddress71<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress71]=(r7).xyzw;
vec4 nativeValue72=(r3).yzyy;r5.xy=nativeValue72.xy;
uint nativeUavAddress73=(floatBitsToUint((r1).zzzz)).x;
if(nativeUavAddress73<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress73]=(r5).xyzw;
vec4 nativeValue74=(r3).wwww;r6.y=nativeValue74.y;
vec4 nativeValue75=(r4).yyyz;r6.zw=nativeValue75.zw;
uint nativeUavAddress76=(floatBitsToUint((r1).wwww)).x;
if(nativeUavAddress76<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress76]=(r6).xyzw;
vec4 nativeValue77=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000005u,0x00000005u,0x00000005u,0x00000005u)))));r0.y=nativeValue77.y;
vec4 nativeValue78=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r4.yzw=nativeValue78.yzw;
uint nativeUavAddress79=(floatBitsToUint((r0).yyyy)).x;
if(nativeUavAddress79<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress79]=(r4).xyzw;
}
return;
}

void main(){d2SourceCompute();}
