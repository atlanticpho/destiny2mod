#version 430
layout(local_size_x=64,local_size_y=1,local_size_z=1)in;
uniform vec4 C_cb0[171];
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
vec4 r0,r1,r2,r3,r4,r5,r6,r7,r8,r9,r10,r11;
vec4 nativeValue0=(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)))+((C_cb0[89]).xxxx);r0.x=nativeValue0.x;
vec4 nativeValue1=uintBitsToFloat(sourceFtou((r0).xxxx));r0.x=nativeValue1.x;
vec4 nativeValue2=uintBitsToFloat(uvec4(lessThan(floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx),floatBitsToUint((r0).xxxx)))*0xffffffffu);r0.x=nativeValue2.x;
if(floatBitsToUint((r0).xxxx).x!=0u){
vec4 nativeValue3=uintBitsToFloat(sourceFtou((C_cb0[91]).xxxx));r0.x=nativeValue3.x;
vec4 nativeValue4=uintBitsToFloat(sourceFtou((C_cb0[90]).xxxx));r0.y=nativeValue4.y;
vec4 nativeValue5=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000007u,0x00000007u,0x00000007u,0x00000007u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).yyyy));r0.y=nativeValue5.y;
vec4 nativeValue6=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000003u,0x00000002u,0x00000004u)))));r1.xyzw=nativeValue6.xyzw;
vec4 nativeValue7=sourceLoad_t0(floatBitsToUint((r1).xxxx)).xyzw;r2.xyzw=nativeValue7.xyzw;
vec4 nativeValue8=sourceLoad_t0(floatBitsToUint((r1).yyyy)).xyzw;r3.xyz=nativeValue8.xyz;
vec4 nativeValue9=sourceLoad_t0(floatBitsToUint((r0).yyyy)).xyzw;r4.xyz=nativeValue9.xyz;
vec4 nativeValue10=sourceLoad_t0(floatBitsToUint((r1).zzzz)).xyzw;r5.xy=nativeValue10.xy;
vec4 nativeValue11=sourceLoad_t0(floatBitsToUint((r1).wwww)).xyzw;r1.xyzw=nativeValue11.xyzw;
vec4 nativeValue12=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000005u,0x00000006u,0x00000000u)))));r0.yz=nativeValue12.yz;
vec4 nativeValue13=sourceLoad_t0(floatBitsToUint((r0).yyyy)).xyzw;r6.xyzw=nativeValue13.xyzw;
vec4 nativeValue14=sourceLoad_t0(floatBitsToUint((r0).zzzz)).xyzw;r7.x=nativeValue14.x;
vec4 nativeValue15=((C_cb0[22]).xxxx)/((r1).xxxx);r0.y=nativeValue15.y;
vec4 nativeValue16=sourceSat((r6).xxxz);r0.zw=nativeValue16.zw;
vec4 nativeValue17=fma((r0).zzzz,uintBitsToFloat(uvec4(0xbc23d70au,0xbc23d70au,0xbc23d70au,0xbc23d70au)),uintBitsToFloat(uvec4(0x3cf5c28fu,0x3cf5c28fu,0x3cf5c28fu,0x3cf5c28fu)));r0.z=nativeValue17.z;
vec4 nativeValue18=sourceSat((r2).wwww);r4.w=nativeValue18.w;
vec4 nativeValue19=((r4).wwww)*(uintBitsToFloat(uvec4(0x3f67d955u,0x3f67d955u,0x3f67d955u,0x3f67d955u)));r8.x=nativeValue19.x;
vec4 nativeValue20=fma((r4).wwww,uintBitsToFloat(uvec4(0xbf8c1355u,0xbf8c1355u,0xbf8c1355u,0xbf8c1355u)),uintBitsToFloat(uvec4(0x3f9826a2u,0x3f9826a2u,0x3f9826a2u,0x3f9826a2u)));r8.y=nativeValue20.y;
vec4 nativeValue21=((r4).wwww)*((r4).wwww);r4.w=nativeValue21.w;
vec4 nativeValue22=fma((r8).yyyy,(r4).wwww,(r8).xxxx);r4.w=nativeValue22.w;
vec4 nativeValue23=sourceMin((r4).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r4.w=nativeValue23.w;
vec4 nativeValue24=fma((r4).wwww,uintBitsToFloat(uvec4(0x3efced91u,0x3efced91u,0x3efced91u,0x3efced91u)),uintBitsToFloat(uvec4(0x3bc49ba6u,0x3bc49ba6u,0x3bc49ba6u,0x3bc49ba6u)));r4.w=nativeValue24.w;
vec4 nativeValue25=fma((r0).wwww,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),uintBitsToFloat(uvec4(0x40400000u,0x40400000u,0x40400000u,0x40400000u)));r0.w=nativeValue25.w;
vec4 nativeValue26=((r0).yyyy)+((r2).wwww);r8.w=nativeValue26.w;
vec4 nativeValue27=((r1).xxxx)*((r8).wwww);r9.w=nativeValue27.w;
vec4 nativeValue28=uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u));r10.x=nativeValue28.x;
vec4 nativeValue29=(C_cb0[22]).xxxx;r10.yz=nativeValue29.yz;
vec4 nativeValue30=((r4).wwww)*((r10).xyzx);r10.xyz=nativeValue30.xyz;
vec4 nativeValue31=(C_cb0[22]).xxxx;r11.x=nativeValue31.x;
vec4 nativeValue32=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r11.yz=nativeValue32.yz;
vec4 nativeValue33=fma((r10).xyzx,(r11).xyzx,(r4).xyzx);r4.xyz=nativeValue33.xyz;
vec4 nativeValue34=((r0).zzzz)*((C_cb0[169]).xyzx);r10.xyz=nativeValue34.xyz;
vec4 nativeValue35=fma((r10).xyzx,(C_cb0[168]).xxxx,(r4).xyzx);r4.xyz=nativeValue35.xyz;
vec4 nativeValue36=sourceSat((uintBitsToFloat(uvec4(0x40800000u,0x40800000u,0x40800000u,0x40800000u)))*((C_cb0[170]).xxxx));r0.y=nativeValue36.y;
vec4 nativeValue37=(-((r0).yyyy))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue37.y;
vec4 nativeValue38=((r0).yyyy)*((r4).xyzx);r9.xyz=nativeValue38.xyz;
vec4 nativeValue39=fma((r9).xyzx,(C_cb0[161]).xxxx,(r2).xyzx);r8.xyz=nativeValue39.xyz;
vec4 nativeValue40=sourceSat(((r0).wwww)*((C_cb0[170]).xxxx));r0.y=nativeValue40.y;
vec4 nativeValue41=(-((r0).yyyy))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue41.y;
vec4 nativeValue42=((r0).yyyy)*((r3).xxxx);r3.x=nativeValue42.x;
vec4 nativeValue43=((r3).xxxx)*((C_cb0[170]).xxxx);r0.y=nativeValue43.y;
vec4 nativeValue44=fma((r0).yyyy,uintBitsToFloat(uvec4(0x40c90fdbu,0x40c90fdbu,0x40c90fdbu,0x40c90fdbu)),(r3).yyyy);r3.y=nativeValue44.y;
vec4 nativeValue45=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000007u,0x00000007u,0x00000007u,0x00000007u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).xxxx));r0.x=nativeValue45.x;
uint nativeUavAddress46=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress46<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress46]=(r9).xyzw;
vec4 nativeValue47=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r2.xyzw=nativeValue47.xyzw;
uint nativeUavAddress48=(floatBitsToUint((r2).xxxx)).x;
if(nativeUavAddress48<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress48]=(r8).xyzw;
vec4 nativeValue49=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r5.zw=nativeValue49.zw;
uint nativeUavAddress50=(floatBitsToUint((r2).yyyy)).x;
if(nativeUavAddress50<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress50]=(r5).xyzw;
vec4 nativeValue51=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r3.w=nativeValue51.w;
uint nativeUavAddress52=(floatBitsToUint((r2).zzzz)).x;
if(nativeUavAddress52<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress52]=(r3).xyzw;
uint nativeUavAddress53=(floatBitsToUint((r2).wwww)).x;
if(nativeUavAddress53<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress53]=(r1).xyzw;
vec4 nativeValue54=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000005u,0x00000006u,0x00000000u)))));r0.yz=nativeValue54.yz;
uint nativeUavAddress55=(floatBitsToUint((r0).yyyy)).x;
if(nativeUavAddress55<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress55]=(r6).xyzw;
vec4 nativeValue56=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r7.yzw=nativeValue56.yzw;
uint nativeUavAddress57=(floatBitsToUint((r0).zzzz)).x;
if(nativeUavAddress57<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress57]=(r7).xyzw;
}
return;
}

void main(){d2SourceCompute();}
