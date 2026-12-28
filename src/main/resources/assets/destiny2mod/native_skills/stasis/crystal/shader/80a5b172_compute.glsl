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
vec4 nativeValue5=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000003u,0x00000003u,0x00000003u,0x00000003u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).yyyy));r0.y=nativeValue5.y;
vec4 nativeValue6=sourceLoad_t0(floatBitsToUint((r0).yyyy)).xyzw;r1.xyzw=nativeValue6.xyzw;
vec4 nativeValue7=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000001u,0x00000002u,0x00000000u)))));r0.yz=nativeValue7.yz;
vec4 nativeValue8=sourceLoad_t0(floatBitsToUint((r0).yyyy)).xyzw;r2.xyzw=nativeValue8.xyzw;
vec4 nativeValue9=sourceLoad_t0(floatBitsToUint((r0).zzzz)).zwxy;r3.zw=nativeValue9.zw;
vec4 nativeValue10=sourceSat((r1).wwww);r0.y=nativeValue10.y;
vec4 nativeValue11=((r0).yyyy)*(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x4009999au,0x40222221u)));r0.zw=nativeValue11.zw;
vec4 nativeValue12=fma((r0).yyyy,uintBitsToFloat(uvec4(0x3e19999au,0x3e19999au,0x3f088883u,0x3f088883u)),uintBitsToFloat(uvec4(0xbfa66666u,0xbfa66666u,0xc0044446u,0xc0044446u)));r4.xyzw=nativeValue12.xyzw;
vec4 nativeValue13=((r0).yyyy)*((r0).yyyy);r5.x=nativeValue13.x;
vec4 nativeValue14=sourceSat(fma((r4).xyzw,(r5).xxxx,(r0).zzww));r4.xyzw=nativeValue14.xyzw;
vec4 nativeValue15=((r4).xxyx)*(uintBitsToFloat(uvec4(0x3e4ccccdu,0x00000000u,0x3f000000u,0x00000000u)));r6.xz=nativeValue15.xz;
vec4 nativeValue16=fma((r4).zwzz,uintBitsToFloat(uvec4(0x3fa66666u,0xbf266666u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0x3f000000u,0x00000000u,0x00000000u)));r3.xy=nativeValue16.xy;
vec4 nativeValue17=fma((r0).yyyy,uintBitsToFloat(uvec4(0x3ec0e758u,0x00000000u,0x4081cea3u,0x00000000u)),uintBitsToFloat(uvec4(0xbfd8a59cu,0x00000000u,0xc0eb999cu,0x00000000u)));r4.xyz=nativeValue17.xyz;
vec4 nativeValue18=((r5).xxxx)*((r4).xxxx);r0.z=nativeValue18.z;
vec4 nativeValue19=sourceSat(fma((r0).yyyy,uintBitsToFloat(uvec4(0x401435e3u,0x401435e3u,0x401435e3u,0x401435e3u)),(r0).zzzz));r0.z=nativeValue19.z;
vec4 nativeValue20=fma((r0).zzzz,uintBitsToFloat(uvec4(0x40200000u,0x40200000u,0x40200000u,0x40200000u)),uintBitsToFloat(uvec4(0x3fc00000u,0x3fc00000u,0x3fc00000u,0x3fc00000u)));r7.x=nativeValue20.x;
vec4 nativeValue21=fma((r0).yyyy,uintBitsToFloat(uvec4(0x40986187u,0x40238e9bu,0x430c84ceu,0x3e32fa94u)),uintBitsToFloat(uvec4(0x00000000u,0x3f401d5cu,0xc2361feau,0xbe10de09u)));r8.xyzw=nativeValue21.xyzw;
vec4 nativeValue22=fma((r4).yyyz,(r5).xxxx,(r8).xxxy);r0.zw=nativeValue22.zw;
vec4 nativeValue23=uintBitsToFloat(uvec4(greaterThanEqual((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3e570a3du,0x3f800000u,0x00000000u))))*0xffffffffu);r4.xyz=nativeValue23.xyz;
vec4 nativeValue24=uintBitsToFloat((floatBitsToUint((r4).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r4.xyz=nativeValue24.xyz;
vec4 nativeValue25=((r4).yzyy)+((r4).xyxx);r4.xy=nativeValue25.xy;
vec4 nativeValue26=((r4).xyxx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x00000000u,0x00000000u)));r4.xy=nativeValue26.xy;
vec4 nativeValue27=((r4).xyxx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x00000000u,0x00000000u)));r4.xy=nativeValue27.xy;
vec4 nativeValue28=fract((r4).xyxx);r4.xy=nativeValue28.xy;
vec4 nativeValue29=((r0).zzzw)*((r4).xxxy);r0.zw=nativeValue29.zw;
vec4 nativeValue30=((r0).zzzw)+((r0).zzzw);r0.zw=nativeValue30.zw;
vec4 nativeValue31=sourceSat(((r0).wwww)+((r0).zzzz));r7.y=nativeValue31.y;
vec4 nativeValue32=fma((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0xbf25dbecu,0xbe773366u)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f800000u,0x3e55171eu)));r0.zw=nativeValue32.zw;
vec4 nativeValue33=fma((r8).zzzw,(r5).xxxx,(r0).zzzw);r0.zw=nativeValue33.zw;
vec4 nativeValue34=uintBitsToFloat(uvec4(greaterThanEqual((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3e6147aeu,0x3f800000u,0x00000000u))))*0xffffffffu);r4.xyz=nativeValue34.xyz;
vec4 nativeValue35=uintBitsToFloat((floatBitsToUint((r4).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r4.xyz=nativeValue35.xyz;
vec4 nativeValue36=((r4).yzyy)+((r4).xyxx);r4.xy=nativeValue36.xy;
vec4 nativeValue37=((r4).xyxx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x00000000u,0x00000000u)));r4.xy=nativeValue37.xy;
vec4 nativeValue38=((r4).xyxx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x00000000u,0x00000000u)));r4.xy=nativeValue38.xy;
vec4 nativeValue39=fract((r4).xyxx);r4.xy=nativeValue39.xy;
vec4 nativeValue40=((r0).zzwz)*((r4).xxyx);r0.yz=nativeValue40.yz;
vec4 nativeValue41=((r0).yyzy)+((r0).yyzy);r0.yz=nativeValue41.yz;
vec4 nativeValue42=sourceSat(((r0).zzzz)+((r0).yyyy));r0.y=nativeValue42.y;
vec4 nativeValue43=fma((r0).yyyy,uintBitsToFloat(uvec4(0x41980000u,0x41980000u,0x41980000u,0x41980000u)),uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r7.z=nativeValue43.z;
vec4 nativeValue44=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000007u,0x00000007u,0x00000007u,0x00000007u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).xxxx));r0.x=nativeValue44.x;
vec4 nativeValue45=uintBitsToFloat(uvec4(0x40000000u,0x3f800000u,0x00000000u,0x00000000u));r4.xy=nativeValue45.xy;
vec4 nativeValue46=(r6).xxxx;r4.z=nativeValue46.z;
vec4 nativeValue47=(C_cb0[3]).yyyy;r4.w=nativeValue47.w;
uint nativeUavAddress48=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress48<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress48]=(r4).xyzw;
vec4 nativeValue49=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r5.xyzw=nativeValue49.xyzw;
vec4 nativeValue50=(C_cb0[3]).zzzz;r4.w=nativeValue50.w;
uint nativeUavAddress51=(floatBitsToUint((r5).xxxx)).x;
if(nativeUavAddress51<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress51]=(r4).xyzw;
vec4 nativeValue52=uintBitsToFloat(uvec4(0x3fc00000u,0x3f000000u,0x00000000u,0x00000000u));r6.xy=nativeValue52.xy;
vec4 nativeValue53=(C_cb0[3]).wwww;r6.w=nativeValue53.w;
uint nativeUavAddress54=(floatBitsToUint((r5).yyyy)).x;
if(nativeUavAddress54<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress54]=(r6).xyzw;
uint nativeUavAddress55=(floatBitsToUint((r5).zzzz)).x;
if(nativeUavAddress55<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress55]=(r1).xyzw;
uint nativeUavAddress56=(floatBitsToUint((r5).wwww)).x;
if(nativeUavAddress56<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress56]=(r2).xyzw;
vec4 nativeValue57=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000005u,0x00000006u,0x00000000u)))));r0.yz=nativeValue57.yz;
uint nativeUavAddress58=(floatBitsToUint((r0).yyyy)).x;
if(nativeUavAddress58<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress58]=(r3).xyzw;
vec4 nativeValue59=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r7.w=nativeValue59.w;
uint nativeUavAddress60=(floatBitsToUint((r0).zzzz)).x;
if(nativeUavAddress60<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress60]=(r7).xyzw;
}
return;
}

void main(){d2SourceCompute();}
