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
vec4 nativeValue10=sourceLoad_t0(floatBitsToUint((r0).zzzz)).wxyz;r3.xyzw=nativeValue10.xyzw;
vec4 nativeValue11=sourceLoad_t0(floatBitsToUint((r0).wwww)).wxyz;r4.xyzw=nativeValue11.xyzw;
vec4 nativeValue12=vec4(dot(((r1).xyzx).xyz,((r1).xyzx).xyz));r0.y=nativeValue12.y;
vec4 nativeValue13=sqrt((r0).yyyy);r0.y=nativeValue13.y;
vec4 nativeValue14=((r0).yyyy)*(uintBitsToFloat(uvec4(0x3ecccccdu,0x3ecccccdu,0x3ecccccdu,0x3ecccccdu)));r0.y=nativeValue14.y;
vec4 nativeValue15=sourceMax((r0).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r5.x=nativeValue15.x;
vec4 nativeValue16=sourceSat((r3).xxxx);r0.y=nativeValue16.y;
vec4 nativeValue17=fma((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3f000000u,0x3f800000u,0x3f800000u)),uintBitsToFloat(uvec4(0x00000000u,0x3f000000u,0x00000000u,0x00000000u)));r0.yzw=nativeValue17.yzw;
vec4 nativeValue18=uintBitsToFloat(uvec4(0x00000000u,0x3f800000u,0x3f800000u,0x00000000u));r5.yz=nativeValue18.yz;
vec4 nativeValue19=((r0).yzwy)*((r5).xyzx);r5.xyz=nativeValue19.xyz;
vec4 nativeValue20=sourceSat((r4).yzzz);r6.xyzw=nativeValue20.xyzw;
vec4 nativeValue21=sourceSat((r1).wwww);r0.y=nativeValue21.y;
vec4 nativeValue22=fma((r0).yyyy,uintBitsToFloat(uvec4(0xc5fe7882u,0x3fa41e2eu,0x41120001u,0x3e99a9fcu)),uintBitsToFloat(uvec4(0x4418f516u,0xc024b142u,0x00000000u,0x3f7db3afu)));r7.xyzw=nativeValue22.xyzw;
vec4 nativeValue23=((r0).yyyy)*((r0).yyyy);r0.z=nativeValue23.z;
vec4 nativeValue24=fma((r7).xyxx,(r0).zzzz,(r7).zwzz);r7.xy=nativeValue24.xy;
vec4 nativeValue25=uintBitsToFloat(uvec4(greaterThanEqual((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3d681ba8u,0x3f800000u,0x00000000u))))*0xffffffffu);r8.xyz=nativeValue25.xyz;
vec4 nativeValue26=uintBitsToFloat((floatBitsToUint((r8).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r8.xyz=nativeValue26.xyz;
vec4 nativeValue27=((r8).yyyz)+((r8).xxxy);r7.zw=nativeValue27.zw;
vec4 nativeValue28=((r7).zzzw)+(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x358637bdu,0x358637bdu)));r7.zw=nativeValue28.zw;
vec4 nativeValue29=((r7).zzzw)*(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f000000u,0x3f000000u)));r7.zw=nativeValue29.zw;
vec4 nativeValue30=fract((r7).zzzw);r7.zw=nativeValue30.zw;
vec4 nativeValue31=((r7).xyxx)*((r7).zwzz);r7.xy=nativeValue31.xy;
vec4 nativeValue32=((r7).xyxx)+((r7).xyxx);r7.xy=nativeValue32.xy;
vec4 nativeValue33=sourceSat(((r7).yyyy)+((r7).xxxx));r0.w=nativeValue33.w;
vec4 nativeValue34=((r0).wwww)*(uintBitsToFloat(uvec4(0x40a00000u,0x40a00000u,0x40a00000u,0x40a00000u)));r7.y=nativeValue34.y;
vec4 nativeValue35=sourceSat((C_cb0[4]).zzzz);r0.w=nativeValue35.w;
vec4 nativeValue36=fma((r0).yyyy,uintBitsToFloat(uvec4(0xbdba2e7fu,0xbdba2e7fu,0xbdba2e7fu,0xbdba2e7fu)),uintBitsToFloat(uvec4(0xbf68ba30u,0xbf68ba30u,0xbf68ba30u,0xbf68ba30u)));r0.y=nativeValue36.y;
vec4 nativeValue37=fma((r0).yyyy,(r0).zzzz,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue37.y;
vec4 nativeValue38=fma((r0).wwww,uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)),uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)));r0.z=nativeValue38.z;
vec4 nativeValue39=fma((r0).yyyy,(r0).zzzz,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r0.y=nativeValue39.y;
vec4 nativeValue40=((r0).yyyy)*(uintBitsToFloat(uvec4(0x41900000u,0x41900000u,0x41900000u,0x41900000u)));r7.z=nativeValue40.z;
vec4 nativeValue41=fma((r6).xyzw,uintBitsToFloat(uvec4(0x3c4cccccu,0x3e40cbf4u,0x3e16a8fcu,0x3e945d63u)),uintBitsToFloat(uvec4(0x3bf5c28fu,0x3d876af9u,0x3d827a63u,0x3edc5c79u)));r6.xyzw=nativeValue41.xyzw;
vec4 nativeValue42=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000007u,0x00000007u,0x00000007u,0x00000007u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).xxxx));r0.x=nativeValue42.x;
uint nativeUavAddress43=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress43<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress43]=(r1).xyzw;
vec4 nativeValue44=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r1.xyzw=nativeValue44.xyzw;
uint nativeUavAddress45=(floatBitsToUint((r1).xxxx)).x;
if(nativeUavAddress45<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress45]=(r2).xyzw;
vec4 nativeValue46=(r3).yyyy;r5.w=nativeValue46.w;
uint nativeUavAddress47=(floatBitsToUint((r1).yyyy)).x;
if(nativeUavAddress47<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress47]=(r5).xyzw;
vec4 nativeValue48=(r6).yzwy;r2.xyz=nativeValue48.xyz;
vec4 nativeValue49=(r3).zzzz;r2.w=nativeValue49.w;
uint nativeUavAddress50=(floatBitsToUint((r1).zzzz)).x;
if(nativeUavAddress50<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress50]=(r2).xyzw;
vec4 nativeValue51=(r6).xxxx;r7.x=nativeValue51.x;
vec4 nativeValue52=(r3).wwww;r7.w=nativeValue52.w;
uint nativeUavAddress53=(floatBitsToUint((r1).wwww)).x;
if(nativeUavAddress53<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress53]=(r7).xyzw;
vec4 nativeValue54=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000005u,0x00000006u,0x00000000u)))));r0.yz=nativeValue54.yz;
vec4 nativeValue55=(r4).yyzw;r3.yzw=nativeValue55.yzw;
uint nativeUavAddress56=(floatBitsToUint((r0).yyyy)).x;
if(nativeUavAddress56<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress56]=(r3).xyzw;
vec4 nativeValue57=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r4.yzw=nativeValue57.yzw;
uint nativeUavAddress58=(floatBitsToUint((r0).zzzz)).x;
if(nativeUavAddress58<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress58]=(r4).xyzw;
}
return;
}

void main(){d2SourceCompute();}
