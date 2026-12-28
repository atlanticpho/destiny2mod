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
vec4 nativeValue11=sourceLoad_t0(floatBitsToUint((r0).wwww)).yxzw;r4.xy=nativeValue11.xy;
vec4 nativeValue12=sourceSat((r3).wwww);r0.y=nativeValue12.y;
vec4 nativeValue13=fma((r0).yyyy,uintBitsToFloat(uvec4(0x3e800000u,0xbe588e37u,0xc0047dbfu,0x00000000u)),uintBitsToFloat(uvec4(0x3e800000u,0x3fa40d45u,0x3f800000u,0x00000000u)));r5.xyz=nativeValue13.xyz;
vec4 nativeValue14=sourceSat(fma((C_cb0[5]).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3e000000u,0x3e800000u)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0xbe800000u,0xbf000000u))));r0.zw=nativeValue14.zw;
vec4 nativeValue15=fma((r0).zzzw,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f000000u,0x3f400000u)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f000000u,0x3e800000u)));r0.zw=nativeValue15.zw;
vec4 nativeValue16=((r0).zzzz)*((r5).xxxx);r6.z=nativeValue16.z;
vec4 nativeValue17=((r0).yyyy)*((r0).yyyy);r0.y=nativeValue17.y;
vec4 nativeValue18=sourceSat(fma((r5).yyyy,(r0).yyyy,(r5).zzzz));r0.y=nativeValue18.y;
vec4 nativeValue19=fma((r0).yyyy,uintBitsToFloat(uvec4(0x3be56041u,0x3be56041u,0x3be56041u,0x3be56041u)),uintBitsToFloat(uvec4(0x3b449ba6u,0x3b449ba6u,0x3b449ba6u,0x3b449ba6u)));r0.y=nativeValue19.y;
vec4 nativeValue20=sourceSat((r1).wwww);r0.z=nativeValue20.z;
vec4 nativeValue21=fma((r0).zzzz,uintBitsToFloat(uvec4(0xc623c000u,0x40154afdu,0x415ccccdu,0x3eb326c0u)),uintBitsToFloat(uvec4(0x44220000u,0xc06b22e6u,0x00000000u,0x3f7dcc42u)));r5.xyzw=nativeValue21.xyzw;
vec4 nativeValue22=((r0).zzzz)*((r0).zzzz);r7.x=nativeValue22.x;
vec4 nativeValue23=fma((r5).xyxx,(r7).xxxx,(r5).zwzz);r5.xy=nativeValue23.xy;
vec4 nativeValue24=uintBitsToFloat(uvec4(greaterThanEqual((r0).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3d4ccccdu,0x3f800000u))))*0xffffffffu);r7.yzw=nativeValue24.yzw;
vec4 nativeValue25=uintBitsToFloat((floatBitsToUint((r7).yyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r7.yzw=nativeValue25.yzw;
vec4 nativeValue26=((r7).zzzw)+((r7).yyyz);r5.zw=nativeValue26.zw;
vec4 nativeValue27=((r5).zzzw)+(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x358637bdu,0x358637bdu)));r5.zw=nativeValue27.zw;
vec4 nativeValue28=((r5).zzzw)*(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f000000u,0x3f000000u)));r5.zw=nativeValue28.zw;
vec4 nativeValue29=fract((r5).zzzw);r5.zw=nativeValue29.zw;
vec4 nativeValue30=((r5).xyxx)*((r5).zwzz);r5.xy=nativeValue30.xy;
vec4 nativeValue31=((r5).xyxx)+((r5).xyxx);r5.xy=nativeValue31.xy;
vec4 nativeValue32=sourceSat(((r5).yyyy)+((r5).xxxx));r5.x=nativeValue32.x;
vec4 nativeValue33=((r0).yyyy)*((r5).xxxx);r0.y=nativeValue33.y;
vec4 nativeValue34=((r0).wwww)*((r0).yyyy);r6.w=nativeValue34.w;
vec4 nativeValue35=sourceSat((r4).yyyy);r0.y=nativeValue35.y;
vec4 nativeValue36=fma((r0).yyyy,uintBitsToFloat(uvec4(0x41200000u,0x41200000u,0x41200000u,0x41200000u)),uintBitsToFloat(uvec4(0x40a00000u,0x40a00000u,0x40a00000u,0x40a00000u)));r0.y=nativeValue36.y;
vec4 nativeValue37=fma((r0).zzzz,uintBitsToFloat(uvec4(0xc311c7beu,0xc02955e7u,0x3fe74f9cu,0x00000000u)),uintBitsToFloat(uvec4(0x4256e52eu,0x3f68ef67u,0x3f182d06u,0x00000000u)));r5.xyz=nativeValue37.xyz;
vec4 nativeValue38=fma((r0).zzzz,uintBitsToFloat(uvec4(0x00000000u,0xbea9ac9bu,0xbd5d6e05u,0xc0d4ca90u)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f7f559bu,0x4087f0e1u)));r7.yzw=nativeValue38.yzw;
vec4 nativeValue39=fma((r5).xyzx,(r7).xxxx,(r7).yzwy);r5.xyz=nativeValue39.xyz;
vec4 nativeValue40=uintBitsToFloat(uvec4(greaterThanEqual((r0).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x3e792c49u,0x3f3a06d9u,0x3f800000u))))*0xffffffffu);r7.xyzw=nativeValue40.xyzw;
vec4 nativeValue41=uintBitsToFloat((floatBitsToUint((r7).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r7.xyzw=nativeValue41.xyzw;
vec4 nativeValue42=((r7).yzwy)+((r7).xyzx);r7.xyz=nativeValue42.xyz;
vec4 nativeValue43=((r7).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r7.xyz=nativeValue43.xyz;
vec4 nativeValue44=((r7).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r7.xyz=nativeValue44.xyz;
vec4 nativeValue45=fract((r7).xyzx);r7.xyz=nativeValue45.xyz;
vec4 nativeValue46=((r5).xyzx)*((r7).xyzx);r5.xyz=nativeValue46.xyz;
vec4 nativeValue47=((r5).xxxy)+((r5).xxxy);r0.zw=nativeValue47.zw;
vec4 nativeValue48=((r0).wwww)+((r0).zzzz);r0.z=nativeValue48.z;
vec4 nativeValue49=sourceSat(fma((r5).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r0).zzzz));r0.z=nativeValue49.z;
vec4 nativeValue50=((r0).zzzz)*((r0).yyyy);r5.x=nativeValue50.x;
vec4 nativeValue51=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000005u,0x00000005u,0x00000005u,0x00000005u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).xxxx));r0.x=nativeValue51.x;
uint nativeUavAddress52=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress52<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress52]=(r1).xyzw;
vec4 nativeValue53=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r1.xyzw=nativeValue53.xyzw;
uint nativeUavAddress54=(floatBitsToUint((r1).xxxx)).x;
if(nativeUavAddress54<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress54]=(r2).xyzw;
vec4 nativeValue55=(r3).xyxx;r6.xy=nativeValue55.xy;
uint nativeUavAddress56=(floatBitsToUint((r1).yyyy)).x;
if(nativeUavAddress56<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress56]=(r6).xyzw;
vec4 nativeValue57=(r3).zzwz;r5.yz=nativeValue57.yz;
vec4 nativeValue58=(r4).yyyy;r5.w=nativeValue58.w;
uint nativeUavAddress59=(floatBitsToUint((r1).zzzz)).x;
if(nativeUavAddress59<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress59]=(r5).xyzw;
vec4 nativeValue60=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r4.yzw=nativeValue60.yzw;
uint nativeUavAddress61=(floatBitsToUint((r1).wwww)).x;
if(nativeUavAddress61<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress61]=(r4).xyzw;
}
return;
}

void main(){d2SourceCompute();}
