#version 430
layout(local_size_x=8,local_size_y=8,local_size_z=1)in;
const uvec4 OriginalImmediateBits[6]=uvec4[6](uvec4(0x3f800000u,0x00000000u,0x00000000u,0x00000000u),uvec4(0x00000000u,0x3f800000u,0x00000000u,0x00000000u),uvec4(0x00000000u,0x00000000u,0x3f800000u,0x00000000u),uvec4(0xbf800000u,0x00000000u,0x00000000u,0x00000000u),uvec4(0x00000000u,0xbf800000u,0x00000000u,0x00000000u),uvec4(0x00000000u,0x00000000u,0xbf800000u,0x00000000u));
vec4 C_icb[6];
uniform vec4 C_cb12[8];
uniform vec4 C_cb3[10];
layout(binding=0)writeonly uniform image3D OriginalUav_u0;
layout(binding=1)writeonly uniform image3D OriginalUav_u1;
layout(binding=2)writeonly uniform image3D OriginalUav_u2;
uniform usampler3D C_t0_load;uniform int C_t0_mipCount;uniform uvec4 C_t0_outOfBounds;
uvec4 sourceLoad_t0(uvec4 address){if(address.w>=uint(C_t0_mipCount))return C_t0_outOfBounds;ivec3 extent=textureSize(C_t0_load,int(address.w));if(any(greaterThanEqual(address.xyz,uvec3(extent))))return C_t0_outOfBounds;return texelFetch(C_t0_load,ivec3(address.xyz),int(address.w));}
uniform usampler3D C_t1_load;uniform int C_t1_mipCount;uniform uvec4 C_t1_outOfBounds;
uvec4 sourceLoad_t1(uvec4 address){if(address.w>=uint(C_t1_mipCount))return C_t1_outOfBounds;ivec3 extent=textureSize(C_t1_load,int(address.w));if(any(greaterThanEqual(address.xyz,uvec3(extent))))return C_t1_outOfBounds;return texelFetch(C_t1_load,ivec3(address.xyz),int(address.w));}
uniform usampler3D C_t2_load;uniform int C_t2_mipCount;uniform uvec4 C_t2_outOfBounds;
uvec4 sourceLoad_t2(uvec4 address){if(address.w>=uint(C_t2_mipCount))return C_t2_outOfBounds;ivec3 extent=textureSize(C_t2_load,int(address.w));if(any(greaterThanEqual(address.xyz,uvec3(extent))))return C_t2_outOfBounds;return texelFetch(C_t2_load,ivec3(address.xyz),int(address.w));}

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
for(int nativeImmediateIndex=0;nativeImmediateIndex<6;nativeImmediateIndex++)C_icb[nativeImmediateIndex]=uintBitsToFloat(OriginalImmediateBits[nativeImmediateIndex]);
vec4 r0,r1,r2,r3,r4,r5,r6,r7;
if(floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).zzzz).x==0u){
vec4 nativeValue0=uintBitsToFloat(uvec4(0xffffffffu,0xffffffffu,0xffffffffu,0xffffffffu));r0.x=nativeValue0.x;
}else{
vec4 nativeValue1=uintBitsToFloat(sourceFtou((C_cb3[9]).xxxx));r0.y=nativeValue1.y;
vec4 nativeValue2=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.xy=nativeValue2.xy;
vec4 nativeValue3=uintBitsToFloat(uvec4(0u)-floatBitsToUint((r0).yyyy));r1.z=nativeValue3.z;
vec4 nativeValue4=uintBitsToFloat((floatBitsToUint((r1).xxyz))+(floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxyz)));r0.yzw=nativeValue4.yzw;
vec4 nativeValue5=vec4(floatBitsToUint((r0).yyzw));r0.yzw=nativeValue5.yzw;
vec4 nativeValue6=((r0).yyzw)+(uintBitsToFloat(uvec4(0x00000000u,0xbf000000u,0xbf000000u,0xbf000000u)));r0.yzw=nativeValue6.yzw;
vec4 nativeValue7=((r0).yzwy)/((C_cb3[2]).xyzx);r1.xyz=nativeValue7.xyz;
vec4 nativeValue8=floor((r1).zzzz);r0.y=nativeValue8.y;
vec4 nativeValue9=fract((r1).zzzz);r1.w=nativeValue9.w;
vec4 nativeValue10=fma((r1).xywx,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x00000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x00000000u)));r1.xyz=nativeValue10.xyz;
vec4 nativeValue11=((r1).xyzx)*((C_cb3[3]).xyzx);r1.xyz=nativeValue11.xyz;
vec4 nativeValue12=exp2((r0).yyyy);r0.y=nativeValue12.y;
vec4 nativeValue13=((r0).yyyy)*((C_cb3[6]).xyzx);r2.xyz=nativeValue13.xyz;
vec4 nativeValue14=((r0).yyyy)*((C_cb3[7]).xxxx);r0.y=nativeValue14.y;
vec4 nativeValue15=((C_cb3[0]).xyzx)/((r2).xyzx);r3.xyz=nativeValue15.xyz;
vec4 nativeValue16=floor((r3).xyzx);r3.xyz=nativeValue16.xyz;
vec4 nativeValue17=((r2).xyzx)*((r3).xyzx);r3.xyz=nativeValue17.xyz;
vec4 nativeValue18=fma((r1).xyzx,(r2).xyzx,(r3).xyzx);r1.xyz=nativeValue18.xyz;
vec4 nativeValue19=((r0).yyyy)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r0.y=nativeValue19.y;
vec4 nativeValue20=((r0).yyyy)*(-((C_cb12[6]).xxyz));r0.yzw=nativeValue20.yzw;
vec4 nativeValue21=fma(-((r0).yyzw),uintBitsToFloat(uvec4(0x00000000u,0x40a64817u,0x40a64817u,0x40a64817u)),(C_cb12[7]).xxyz);r0.yzw=nativeValue21.yzw;
vec4 nativeValue22=(-((r0).yyzw))+((r1).xxyz);r0.yzw=nativeValue22.yzw;
vec4 nativeValue23=vec4(dot(((r0).yzwy).xyz,(-((C_cb12[6]).xyzx)).xyz));r0.y=nativeValue23.y;
vec4 nativeValue24=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),(r0).yyyy))*0xffffffffu);r0.x=nativeValue24.x;
}
if(floatBitsToUint((r0).xxxx).x!=0u){
vec4 nativeValue25=(uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).yyzy;r0.yz=nativeValue25.yz;
vec4 nativeValue26=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r0.w=nativeValue26.w;
vec4 nativeValue27=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.xyzw=nativeValue27.xyzw;
vec4 nativeValue28=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.xyzw=nativeValue28.xyzw;
vec4 nativeValue29=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r3.xyzw=nativeValue29.xyzw;
vec4 nativeValue30=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r4.x=nativeValue30.x;
for(;;){
vec4 nativeValue31=uintBitsToFloat(uvec4(greaterThanEqual(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r4).xxxx))),floatBitsToInt(uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000006u,0x00000006u,0x00000006u,0x00000006u)))))))*0xffffffffu);r4.y=nativeValue31.y;
if(floatBitsToUint((r4).yyyy).x!=0u)break;
vec4 nativeValue32=uintBitsToFloat(floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)*floatBitsToUint(uintBitsToFloat(uvec4(0x00000006u,0x00000006u,0x00000006u,0x00000006u)))+floatBitsToUint((r4).xxxx));r0.x=nativeValue32.x;
vec4 nativeValue33=uintBitsToFloat(sourceLoad_t0(floatBitsToUint((r0).xyzw)).yxzw);r4.y=nativeValue33.y;
vec4 nativeValue34=vec4(floatBitsToUint((r4).yyyy));r4.y=nativeValue34.y;
vec4 nativeValue35=uintBitsToFloat(sourceLoad_t1(floatBitsToUint((r0).xyzw)).yzxw);r4.z=nativeValue35.z;
vec4 nativeValue36=vec4(floatBitsToUint((r4).zzzz));r4.z=nativeValue36.z;
vec4 nativeValue37=uintBitsToFloat(sourceLoad_t2(floatBitsToUint((r0).xyzw)).xyzw);r0.x=nativeValue37.x;
vec4 nativeValue38=vec4(floatBitsToUint((r0).xxxx));r0.x=nativeValue38.x;
vec4 nativeValue39=(uintBitsToFloat(uvec4(0xbefa2a1cu,0xbefa2a1cu,0x3efa2a1cu,0x00000000u)))*((C_icb[int(floatBitsToInt(r4).x) + 0]).xyzx);r5.xyz=nativeValue39.xyz;
vec4 nativeValue40=((r4).yyyy)*(uintBitsToFloat(uvec4(0x35860a93u,0x00000000u,0x00000000u,0x33aaaaacu)));r6.xw=nativeValue40.xw;
vec4 nativeValue41=((r5).xyzx)*((r6).xxxx);r7.xyz=nativeValue41.xyz;
vec4 nativeValue42=((r7).xyzx)*(uintBitsToFloat(uvec4(0xbea6c6bdu,0xbea6c6bdu,0x3ea6c6bdu,0x00000000u)));r6.xyz=nativeValue42.xyz;
vec4 nativeValue43=((r1).xyzw)+((r6).xyzw);r1.xyzw=nativeValue43.xyzw;
vec4 nativeValue44=((r4).zzzz)*(uintBitsToFloat(uvec4(0x35860a93u,0x00000000u,0x00000000u,0x33aaaaacu)));r6.xw=nativeValue44.xw;
vec4 nativeValue45=((r5).xxyz)*((r6).xxxx);r4.yzw=nativeValue45.yzw;
vec4 nativeValue46=((r4).yzwy)*(uintBitsToFloat(uvec4(0xbea6c6bdu,0xbea6c6bdu,0x3ea6c6bdu,0x00000000u)));r6.xyz=nativeValue46.xyz;
vec4 nativeValue47=((r2).xyzw)+((r6).xyzw);r2.xyzw=nativeValue47.xyzw;
vec4 nativeValue48=((r0).xxxx)*(uintBitsToFloat(uvec4(0x35860a93u,0x00000000u,0x00000000u,0x33aaaaacu)));r6.xw=nativeValue48.xw;
vec4 nativeValue49=((r5).xxyz)*((r6).xxxx);r4.yzw=nativeValue49.yzw;
vec4 nativeValue50=((r4).yzwy)*(uintBitsToFloat(uvec4(0xbea6c6bdu,0xbea6c6bdu,0x3ea6c6bdu,0x00000000u)));r6.xyz=nativeValue50.xyz;
vec4 nativeValue51=((r3).xyzw)+((r6).xyzw);r3.xyzw=nativeValue51.xyzw;
vec4 nativeValue52=uintBitsToFloat((floatBitsToUint((r4).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000001u,0x00000001u,0x00000001u)))));r4.x=nativeValue52.x;
}
vec4 nativeValue53=((r1).xyzw)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r0.xyzw=nativeValue53.xyzw;
uvec3 nativeUavAddress54=(floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xyzz)).xyz;
if(all(lessThan(nativeUavAddress54,uvec3(imageSize(OriginalUav_u0)))))imageStore(OriginalUav_u0,ivec3(nativeUavAddress54),(r0).xyzw);
vec4 nativeValue55=((r2).xyzw)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r0.xyzw=nativeValue55.xyzw;
uvec3 nativeUavAddress56=(floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xyzz)).xyz;
if(all(lessThan(nativeUavAddress56,uvec3(imageSize(OriginalUav_u1)))))imageStore(OriginalUav_u1,ivec3(nativeUavAddress56),(r0).xyzw);
vec4 nativeValue57=((r3).xyzw)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r0.xyzw=nativeValue57.xyzw;
uvec3 nativeUavAddress58=(floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xyzz)).xyz;
if(all(lessThan(nativeUavAddress58,uvec3(imageSize(OriginalUav_u2)))))imageStore(OriginalUav_u2,ivec3(nativeUavAddress58),(r0).xyzw);
}
return;
}

void main(){d2SourceCompute();}
