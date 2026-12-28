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
vec4 nativeValue11=sourceLoad_t0(floatBitsToUint((r0).wwww)).zwxy;r4.xyzw=nativeValue11.xyzw;
vec4 nativeValue12=sourceSat((r4).wwww);r0.y=nativeValue12.y;
vec4 nativeValue13=fma((r0).yyyy,uintBitsToFloat(uvec4(0x3e800000u,0xbe7286b6u,0xc00f286bu,0x00000000u)),uintBitsToFloat(uvec4(0x3f400000u,0x3fbca1b6u,0x3f800000u,0x00000000u)));r5.xyz=nativeValue13.xyz;
vec4 nativeValue14=sourceSat(fma((C_cb0[2]).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3eaaaa9fu,0x3e800000u)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0xbf2aaab0u,0xbe800000u))));r0.zw=nativeValue14.zw;
vec4 nativeValue15=fma((r0).zzzw,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f000000u,0x3f000000u)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f000000u,0x3f000000u)));r0.zw=nativeValue15.zw;
vec4 nativeValue16=((r0).zzzz)*((r5).xxxx);r6.w=nativeValue16.w;
vec4 nativeValue17=((r0).yyyy)*((r0).yyyy);r0.y=nativeValue17.y;
vec4 nativeValue18=sourceSat(fma((r5).yyyy,(r0).yyyy,(r5).zzzz));r0.y=nativeValue18.y;
vec4 nativeValue19=fma((r0).yyyy,uintBitsToFloat(uvec4(0x3bb43958u,0x3bb43958u,0x3bb43958u,0x3bb43958u)),uintBitsToFloat(uvec4(0x3b9374bcu,0x3b9374bcu,0x3b9374bcu,0x3b9374bcu)));r0.y=nativeValue19.y;
vec4 nativeValue20=sourceSat((r1).wwww);r0.z=nativeValue20.z;
vec4 nativeValue21=fma((r0).zzzz,uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0xbf000000u,0xbf000000u)),uintBitsToFloat(uvec4(0x3fc00000u,0x3fc00000u,0x3fc00000u,0x3fc00000u)));r0.z=nativeValue21.z;
vec4 nativeValue22=((r0).zzzz)*((r0).yyyy);r0.y=nativeValue22.y;
vec4 nativeValue23=sourceSat((r3).xxxx);r0.z=nativeValue23.z;
vec4 nativeValue24=fma((r0).zzzz,uintBitsToFloat(uvec4(0x3ec1bac3u,0x42edcb6fu,0xbd8fc505u,0x00000000u)),uintBitsToFloat(uvec4(0xbfb06eb1u,0xc1d9df36u,0x3e7219a8u,0x00000000u)));r5.xyz=nativeValue24.xyz;
vec4 nativeValue25=((r0).zzzz)*((r0).zzzz);r5.w=nativeValue25.w;
vec4 nativeValue26=fma((r5).xxxx,(r5).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r5.x=nativeValue26.x;
vec4 nativeValue27=sourceMax((r5).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r5.x=nativeValue27.x;
vec4 nativeValue28=fma((r5).xxxx,uintBitsToFloat(uvec4(0x3f733333u,0x3f733333u,0x3f733333u,0x3f733333u)),uintBitsToFloat(uvec4(0x3d4ccccdu,0x3d4ccccdu,0x3d4ccccdu,0x3d4ccccdu)));r5.x=nativeValue28.x;
vec4 nativeValue29=((r0).yyyy)*((r5).xxxx);r0.y=nativeValue29.y;
vec4 nativeValue30=((r0).wwww)*((r0).yyyy);r7.x=nativeValue30.x;
vec4 nativeValue31=fma((r0).zzzz,uintBitsToFloat(uvec4(0x00000000u,0xc078ba30u,0x00000000u,0xbe9a7bb3u)),uintBitsToFloat(uvec4(0x00000000u,0x3f800000u,0x00000000u,0x3e0ac040u)));r0.yw=nativeValue31.yw;
vec4 nativeValue32=fma((r5).yyyz,(r5).wwww,(r0).yyyw);r0.yw=nativeValue32.yw;
vec4 nativeValue33=uintBitsToFloat(uvec4(greaterThanEqual((r0).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x3e503687u,0x3f800000u,0x00000000u))))*0xffffffffu);r5.xyz=nativeValue33.xyz;
vec4 nativeValue34=uintBitsToFloat((floatBitsToUint((r5).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r5.xyz=nativeValue34.xyz;
vec4 nativeValue35=((r5).yzyy)+((r5).xyxx);r5.xy=nativeValue35.xy;
vec4 nativeValue36=((r5).xyxx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x00000000u,0x00000000u)));r5.xy=nativeValue36.xy;
vec4 nativeValue37=((r5).xyxx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x00000000u,0x00000000u)));r5.xy=nativeValue37.xy;
vec4 nativeValue38=fract((r5).xyxx);r5.xy=nativeValue38.xy;
vec4 nativeValue39=((r0).yywy)*((r5).xxyx);r0.yz=nativeValue39.yz;
vec4 nativeValue40=((r0).yyzy)+((r0).yyzy);r0.yz=nativeValue40.yz;
vec4 nativeValue41=sourceSat(((r0).zzzz)+((r0).yyyy));r0.y=nativeValue41.y;
vec4 nativeValue42=((r0).yyyy)*(uintBitsToFloat(uvec4(0x437a0000u,0x437a0000u,0x437a0000u,0x437a0000u)));r0.y=nativeValue42.y;
vec4 nativeValue43=sourceSat(((r1).wwww)*(uintBitsToFloat(uvec4(0x40400000u,0x40400000u,0x40400000u,0x40400000u))));r0.z=nativeValue43.z;
vec4 nativeValue44=fma((r0).zzzz,uintBitsToFloat(uvec4(0xbeb3e447u,0xc0167c89u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x3fd9f22cu,0x3f800000u,0x00000000u,0x00000000u)));r5.xy=nativeValue44.xy;
vec4 nativeValue45=((r0).zzzz)*((r0).zzzz);r0.z=nativeValue45.z;
vec4 nativeValue46=sourceSat(fma((r5).xxxx,(r0).zzzz,(r5).yyyy));r0.z=nativeValue46.z;
vec4 nativeValue47=fma((r0).zzzz,uintBitsToFloat(uvec4(0x41980000u,0x41980000u,0x41980000u,0x41980000u)),uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.z=nativeValue47.z;
vec4 nativeValue48=((r0).zzzz)*((r0).yyyy);r7.y=nativeValue48.y;
vec4 nativeValue49=sourceSat((r2).wwww);r0.y=nativeValue49.y;
vec4 nativeValue50=fma((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0xbef4dea0u,0xc01e9bd4u)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3ffa6f50u,0x3f800000u)));r0.zw=nativeValue50.zw;
vec4 nativeValue51=((r0).yyyy)*((r0).yyyy);r0.y=nativeValue51.y;
vec4 nativeValue52=sourceSat(fma((r0).zzzz,(r0).yyyy,(r0).wwww));r0.y=nativeValue52.y;
vec4 nativeValue53=fma((r0).yyyy,uintBitsToFloat(uvec4(0xbe110279u,0xbde2089cu,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x3e6327aau,0x3ec97b0fu,0x3f800000u,0x00000000u)));r5.xyz=nativeValue53.xyz;
vec4 nativeValue54=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000006u,0x00000006u,0x00000006u,0x00000006u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).xxxx));r0.x=nativeValue54.x;
uint nativeUavAddress55=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress55<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress55]=(r1).xyzw;
vec4 nativeValue56=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r1.xyzw=nativeValue56.xyzw;
uint nativeUavAddress57=(floatBitsToUint((r1).xxxx)).x;
if(nativeUavAddress57<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress57]=(r2).xyzw;
vec4 nativeValue58=(r3).xxxx;r5.w=nativeValue58.w;
uint nativeUavAddress59=(floatBitsToUint((r1).yyyy)).x;
if(nativeUavAddress59<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress59]=(r5).xyzw;
vec4 nativeValue60=(r3).yzwy;r6.xyz=nativeValue60.xyz;
uint nativeUavAddress61=(floatBitsToUint((r1).zzzz)).x;
if(nativeUavAddress61<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress61]=(r6).xyzw;
vec4 nativeValue62=(r4).zzzw;r7.zw=nativeValue62.zw;
uint nativeUavAddress63=(floatBitsToUint((r1).wwww)).x;
if(nativeUavAddress63<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress63]=(r7).xyzw;
vec4 nativeValue64=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000005u,0x00000005u,0x00000005u,0x00000005u)))));r0.y=nativeValue64.y;
vec4 nativeValue65=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r4.zw=nativeValue65.zw;
uint nativeUavAddress66=(floatBitsToUint((r0).yyyy)).x;
if(nativeUavAddress66<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress66]=(r4).xyzw;
}
return;
}

void main(){d2SourceCompute();}
