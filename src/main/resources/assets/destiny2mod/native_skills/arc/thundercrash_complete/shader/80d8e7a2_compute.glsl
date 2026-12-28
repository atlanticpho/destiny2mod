#version 430
layout(local_size_x=64,local_size_y=1,local_size_z=1)in;
uniform vec4 C_cb0[149];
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
vec4 nativeValue0=(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)))+((C_cb0[89]).xxxx);r0.x=nativeValue0.x;
vec4 nativeValue1=uintBitsToFloat(sourceFtou((r0).xxxx));r0.x=nativeValue1.x;
vec4 nativeValue2=uintBitsToFloat(uvec4(lessThan(floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx),floatBitsToUint((r0).xxxx)))*0xffffffffu);r0.x=nativeValue2.x;
if(floatBitsToUint((r0).xxxx).x!=0u){
vec4 nativeValue3=uintBitsToFloat(sourceFtou((C_cb0[91]).xxxx));r0.x=nativeValue3.x;
vec4 nativeValue4=uintBitsToFloat(sourceFtou((C_cb0[90]).xxxx));r0.y=nativeValue4.y;
vec4 nativeValue5=uintBitsToFloat((floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx))<<(floatBitsToUint(uintBitsToFloat(uvec4(0x00000002u,0x00000002u,0x00000002u,0x00000002u)))&uvec4(31u)));r0.z=nativeValue5.z;
vec4 nativeValue6=uintBitsToFloat((floatBitsToUint((r0).zzzz))+(floatBitsToUint((r0).xyxx)));r0.xy=nativeValue6.xy;
vec4 nativeValue7=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000000u)))));r1.xyz=nativeValue7.xyz;
vec4 nativeValue8=sourceLoad_t0(floatBitsToUint((r1).xxxx)).xyzw;r2.xyzw=nativeValue8.xyzw;
vec4 nativeValue9=sourceLoad_t0(floatBitsToUint((r1).yyyy)).xyzw;r3.xyz=nativeValue9.xyz;
vec4 nativeValue10=sourceLoad_t0(floatBitsToUint((r0).yyyy)).xywz;r1.xyw=nativeValue10.xyw;
vec4 nativeValue11=sourceLoad_t0(floatBitsToUint((r1).zzzz)).xyzw;r4.xyz=nativeValue11.xyz;
vec4 nativeValue12=((C_cb0[22]).xxxx)/((r4).xxxx);r0.y=nativeValue12.y;
vec4 nativeValue13=sourceSat((r4).yyzz);r5.xyzw=nativeValue13.xyzw;
vec4 nativeValue14=fma((r5).xyzw,uintBitsToFloat(uvec4(0x4185a5a5u,0x3d679357u,0x3e47e3d2u,0x41f3000fu)),uintBitsToFloat(uvec4(0x00000000u,0x3f7186cbu,0x00000000u,0xc1eb000fu)));r6.xyzw=nativeValue14.xyzw;
vec4 nativeValue15=uintBitsToFloat(uvec4(greaterThanEqual((r5).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3d681ba8u,0x3f800000u,0x00000000u))))*0xffffffffu);r5.xyz=nativeValue15.xyz;
vec4 nativeValue16=uintBitsToFloat((floatBitsToUint((r5).xyxz))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x3f800000u)))));r7.xyw=nativeValue16.xyw;
vec4 nativeValue17=((r7).ywwy)+((r7).xywx);r5.xyz=nativeValue17.xyz;
vec4 nativeValue18=((r5).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r5.xyz=nativeValue18.xyz;
vec4 nativeValue19=((r5).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r5.xyz=nativeValue19.xyz;
vec4 nativeValue20=fract((r5).xyzx);r5.xyz=nativeValue20.xyz;
vec4 nativeValue21=((r6).xyxx)*((r5).xyxx);r5.xy=nativeValue21.xy;
vec4 nativeValue22=((r5).xyxx)*(uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x00000000u,0x00000000u)));r5.xy=nativeValue22.xy;
vec4 nativeValue23=((r5).yyyy)+((r5).xxxx);r0.w=nativeValue23.w;
vec4 nativeValue24=fma((r5).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r0).wwww);r0.w=nativeValue24.w;
vec4 nativeValue25=fma((r7).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r0).wwww);r0.w=nativeValue25.w;
vec4 nativeValue26=sourceMin((r0).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.w=nativeValue26.w;
vec4 nativeValue27=uintBitsToFloat(uvec4(greaterThanEqual((r5).wwww,uintBitsToFloat(uvec4(0x00000000u,0x3f792c5au,0x3f800000u,0x00000000u))))*0xffffffffu);r5.xyz=nativeValue27.xyz;
vec4 nativeValue28=uintBitsToFloat((floatBitsToUint((r5).xyxz))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x3f800000u)))));r5.xyw=nativeValue28.xyw;
vec4 nativeValue29=((r5).ywwy)+((r5).xywx);r5.xyz=nativeValue29.xyz;
vec4 nativeValue30=((r5).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r5.xyz=nativeValue30.xyz;
vec4 nativeValue31=((r5).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r5.xyz=nativeValue31.xyz;
vec4 nativeValue32=fract((r5).xyzx);r5.xyz=nativeValue32.xyz;
vec4 nativeValue33=((r6).zwzz)*((r5).xyxx);r5.xy=nativeValue33.xy;
vec4 nativeValue34=((r5).xyxx)*(uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x00000000u,0x00000000u)));r5.xy=nativeValue34.xy;
vec4 nativeValue35=((r5).yyyy)+((r5).xxxx);r1.z=nativeValue35.z;
vec4 nativeValue36=fma((r5).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r1).zzzz);r1.z=nativeValue36.z;
vec4 nativeValue37=sourceSat(fma((r5).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r1).zzzz));r1.z=nativeValue37.z;
vec4 nativeValue38=fma((r0).wwww,uintBitsToFloat(uvec4(0x41000000u,0x41000000u,0x41000000u,0x41000000u)),uintBitsToFloat(uvec4(0xc1700000u,0xc1700000u,0xc1700000u,0xc1700000u)));r0.w=nativeValue38.w;
vec4 nativeValue39=fma((r1).zzzz,(r0).wwww,uintBitsToFloat(uvec4(0x41b00000u,0x41b00000u,0x41b00000u,0x41b00000u)));r0.w=nativeValue39.w;
vec4 nativeValue40=((r0).yyyy)+((r2).wwww);r5.w=nativeValue40.w;
vec4 nativeValue41=((r4).xxxx)*((r5).wwww);r6.w=nativeValue41.w;
vec4 nativeValue42=sourceSat(((r0).wwww)*((C_cb0[148]).xxxx));r0.y=nativeValue42.y;
vec4 nativeValue43=(-((r0).yyyy))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue43.y;
vec4 nativeValue44=((r0).yyyy)*((r1).xywx);r6.xyz=nativeValue44.xyz;
vec4 nativeValue45=fma((r6).xyzx,(C_cb0[143]).xxxx,(r2).xyzx);r5.xyz=nativeValue45.xyz;
vec4 nativeValue46=((r3).xxxx)*((C_cb0[148]).xxxx);r0.y=nativeValue46.y;
vec4 nativeValue47=fma((r0).yyyy,uintBitsToFloat(uvec4(0x40c90fdbu,0x40c90fdbu,0x40c90fdbu,0x40c90fdbu)),(r3).yyyy);r3.y=nativeValue47.y;
uint nativeUavAddress48=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress48<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress48]=(r6).xyzw;
vec4 nativeValue49=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000001u,0x00000002u,0x00000003u)))));r0.yzw=nativeValue49.yzw;
uint nativeUavAddress50=(floatBitsToUint((r0).yyyy)).x;
if(nativeUavAddress50<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress50]=(r5).xyzw;
vec4 nativeValue51=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r3.w=nativeValue51.w;
uint nativeUavAddress52=(floatBitsToUint((r0).zzzz)).x;
if(nativeUavAddress52<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress52]=(r3).xyzw;
vec4 nativeValue53=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r4.w=nativeValue53.w;
uint nativeUavAddress54=(floatBitsToUint((r0).wwww)).x;
if(nativeUavAddress54<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress54]=(r4).xyzw;
}
return;
}

void main(){d2SourceCompute();}
