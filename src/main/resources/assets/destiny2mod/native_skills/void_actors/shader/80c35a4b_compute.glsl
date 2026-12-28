#version 430
layout(local_size_x=64,local_size_y=1,local_size_z=1)in;
uniform vec4 C_cb0[177];
layout(std430,binding=0)writeonly buffer OriginalUav_u0{vec4 nativeU_u0[];};
uniform sampler3D C_t1_s1;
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
vec4 nativeValue7=sourceLoad_t0(floatBitsToUint((r0).yyyy)).xyzw;r1.xyzw=nativeValue7.xyzw;
vec4 nativeValue8=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000000u)))));r2.xyz=nativeValue8.xyz;
vec4 nativeValue9=sourceLoad_t0(floatBitsToUint((r2).xxxx)).xyzw;r3.xyzw=nativeValue9.xyzw;
vec4 nativeValue10=sourceLoad_t0(floatBitsToUint((r2).yyyy)).xyzw;r4.xyzw=nativeValue10.xyzw;
vec4 nativeValue11=sourceLoad_t0(floatBitsToUint((r2).zzzz)).xyzw;r2.xyzw=nativeValue11.xyzw;
vec4 nativeValue12=((C_cb0[22]).xxxx)/((r4).zzzz);r0.y=nativeValue12.y;
vec4 nativeValue13=sourceSat((r1).wwww);r0.w=nativeValue13.w;
vec4 nativeValue14=fma((r0).wwww,uintBitsToFloat(uvec4(0x3e884a73u,0x41d413e0u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0xbc5de7a7u,0xc25059e0u,0x00000000u,0x00000000u)));r5.xyz=nativeValue14.xyz;
vec4 nativeValue15=fma((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x4209c628u,0x40cb4b4bu,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0xc0f3029fu,0xc06bc38bu,0x00000000u)));r6.xyz=nativeValue15.xyz;
vec4 nativeValue16=((r0).wwww)*((r0).wwww);r5.w=nativeValue16.w;
vec4 nativeValue17=fma((r5).xyzx,(r5).wwww,(r6).xyzx);r5.xyz=nativeValue17.xyz;
vec4 nativeValue18=uintBitsToFloat(uvec4(greaterThanEqual((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x3f26b863u,0x3f3cbd66u,0x3f3cbd77u))))*0xffffffffu);r6.xyzw=nativeValue18.xyzw;
vec4 nativeValue19=uintBitsToFloat((floatBitsToUint((r6).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r6.xyzw=nativeValue19.xyzw;
vec4 nativeValue20=((r6).yzwy)+((r6).xyzx);r6.xyz=nativeValue20.xyz;
vec4 nativeValue21=((r6).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r6.xyz=nativeValue21.xyz;
vec4 nativeValue22=((r6).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r6.xyz=nativeValue22.xyz;
vec4 nativeValue23=fract((r6).xyzx);r6.xyz=nativeValue23.xyz;
vec4 nativeValue24=((r5).xyzx)*((r6).xyzx);r5.xyz=nativeValue24.xyz;
vec4 nativeValue25=((r5).xyxx)*(uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x00000000u,0x00000000u)));r5.xy=nativeValue25.xy;
vec4 nativeValue26=((r5).yyyy)+((r5).xxxx);r0.w=nativeValue26.w;
vec4 nativeValue27=fma((r5).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r0).wwww);r0.w=nativeValue27.w;
vec4 nativeValue28=sourceSat(fma((r6).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r0).wwww));r0.w=nativeValue28.w;
vec4 nativeValue29=((r0).yyyy)+((r1).wwww);r5.w=nativeValue29.w;
vec4 nativeValue30=((r3).xyzx)+(-((C_cb0[3]).xyzx));r6.xyz=nativeValue30.xyz;
vec4 nativeValue31=fma((r6).xyzx,uintBitsToFloat(uvec4(0x3e2aaaabu,0x3e2aaaabu,0x3e2aaaabu,0x00000000u)),uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r6.xyz=nativeValue31.xyz;
vec4 nativeValue32=textureLod(C_t1_s1,((r6).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r6.xyz=nativeValue32.xyz;
vec4 nativeValue33=fma((r6).xyzx,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x00000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x00000000u)));r6.xyz=nativeValue33.xyz;
vec4 nativeValue34=((r6).xyzx)+((r6).xyzx);r6.xyz=nativeValue34.xyz;
vec4 nativeValue35=((r3).xyzx)+(-((C_cb0[2]).xyzx));r7.xyz=nativeValue35.xyz;
vec4 nativeValue36=fma((r7).xyzx,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)),uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r7.xyz=nativeValue36.xyz;
vec4 nativeValue37=textureLod(C_t1_s1,((r7).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r7.xyz=nativeValue37.xyz;
vec4 nativeValue38=fma((r7).xyzx,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x00000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x00000000u)));r7.xyz=nativeValue38.xyz;
vec4 nativeValue39=((r7).xyzx)*((C_cb0[22]).xxxx);r7.xyz=nativeValue39.xyz;
vec4 nativeValue40=fma((r7).xyzx,uintBitsToFloat(uvec4(0x41a00000u,0x41a00000u,0x41a00000u,0x00000000u)),(r6).xyzx);r6.xyz=nativeValue40.xyz;
vec4 nativeValue41=(-((r1).xyzx))+((r6).xyzx);r6.xyz=nativeValue41.xyz;
vec4 nativeValue42=fma((r0).wwww,(r6).xyzx,(r1).xyzx);r1.xyz=nativeValue42.xyz;
vec4 nativeValue43=((C_cb0[174]).xxxx)*((C_cb0[175]).xyzx);r6.xyz=nativeValue43.xyz;
vec4 nativeValue44=fma((r6).xyzx,uintBitsToFloat(uvec4(0xbe99999au,0xbe99999au,0xbe99999au,0x00000000u)),(r1).xyzx);r1.xyz=nativeValue44.xyz;
vec4 nativeValue45=sourceSat((C_cb0[176]).xxxx);r0.y=nativeValue45.y;
vec4 nativeValue46=(-((r0).yyyy))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue46.y;
vec4 nativeValue47=((r0).yyyy)*((r1).xyzx);r5.xyz=nativeValue47.xyz;
vec4 nativeValue48=fma((r5).xyzx,(C_cb0[160]).xxxx,(r3).xyzx);r3.xyz=nativeValue48.xyz;
vec4 nativeValue49=((r3).wwww)*((C_cb0[176]).xxxx);r0.y=nativeValue49.y;
vec4 nativeValue50=fma((r0).yyyy,uintBitsToFloat(uvec4(0x40c90fdbu,0x40c90fdbu,0x40c90fdbu,0x40c90fdbu)),(r4).xxxx);r4.x=nativeValue50.x;
uint nativeUavAddress51=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress51<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress51]=(r5).xyzw;
vec4 nativeValue52=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000001u,0x00000002u,0x00000003u)))));r0.yzw=nativeValue52.yzw;
uint nativeUavAddress53=(floatBitsToUint((r0).yyyy)).x;
if(nativeUavAddress53<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress53]=(r3).xyzw;
uint nativeUavAddress54=(floatBitsToUint((r0).zzzz)).x;
if(nativeUavAddress54<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress54]=(r4).xyzw;
uint nativeUavAddress55=(floatBitsToUint((r0).wwww)).x;
if(nativeUavAddress55<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress55]=(r2).xyzw;
}
return;
}

void main(){d2SourceCompute();}
