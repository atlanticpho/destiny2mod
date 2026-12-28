#version 430
layout(local_size_x=64,local_size_y=1,local_size_z=1)in;
uniform vec4 C_cb0[164];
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
vec4 r0,r1,r2,r3,r4,r5,r6,r7,r8;
vec4 nativeValue0=(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)))+((C_cb0[89]).xxxx);r0.x=nativeValue0.x;
vec4 nativeValue1=uintBitsToFloat(sourceFtou((r0).xxxx));r0.x=nativeValue1.x;
vec4 nativeValue2=uintBitsToFloat(uvec4(lessThan(floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx),floatBitsToUint((r0).xxxx)))*0xffffffffu);r0.x=nativeValue2.x;
if(floatBitsToUint((r0).xxxx).x!=0u){
vec4 nativeValue3=uintBitsToFloat(sourceFtou((C_cb0[91]).xxxx));r0.x=nativeValue3.x;
vec4 nativeValue4=uintBitsToFloat(sourceFtou((C_cb0[90]).xxxx));r0.y=nativeValue4.y;
vec4 nativeValue5=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000005u,0x00000005u,0x00000005u,0x00000005u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).yyyy));r0.y=nativeValue5.y;
vec4 nativeValue6=sourceLoad_t0(floatBitsToUint((r0).yyyy)).xyzw;r1.xyzw=nativeValue6.xyzw;
vec4 nativeValue7=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r2.xyzw=nativeValue7.xyzw;
vec4 nativeValue8=sourceLoad_t0(floatBitsToUint((r2).xxxx)).xyzw;r3.xyzw=nativeValue8.xyzw;
vec4 nativeValue9=sourceLoad_t0(floatBitsToUint((r2).yyyy)).xyzw;r4.xyzw=nativeValue9.xyzw;
vec4 nativeValue10=sourceLoad_t0(floatBitsToUint((r2).zzzz)).xyzw;r5.xyzw=nativeValue10.xyzw;
vec4 nativeValue11=sourceLoad_t0(floatBitsToUint((r2).wwww)).xyzw;r2.x=nativeValue11.x;
vec4 nativeValue12=((C_cb0[22]).xxxx)/((r4).zzzz);r0.y=nativeValue12.y;
vec4 nativeValue13=sourceSat((r1).wwww);r0.z=nativeValue13.z;
vec4 nativeValue14=((r0).zzzz)*(uintBitsToFloat(uvec4(0x40478787u,0x40478787u,0x40478787u,0x40478787u)));r0.w=nativeValue14.w;
vec4 nativeValue15=fma((r0).zzzz,uintBitsToFloat(uvec4(0x3f8f0f0fu,0x3f8f0f0fu,0x3f8f0f0fu,0x3f8f0f0fu)),uintBitsToFloat(uvec4(0xc04f0f0fu,0xc04f0f0fu,0xc04f0f0fu,0xc04f0f0fu)));r6.x=nativeValue15.x;
vec4 nativeValue16=((r0).zzzz)*((r0).zzzz);r6.y=nativeValue16.y;
vec4 nativeValue17=sourceSat(fma((r6).xxxx,(r6).yyyy,(r0).wwww));r0.w=nativeValue17.w;
vec4 nativeValue18=((r0).wwww)*(uintBitsToFloat(uvec4(0xbe4ccccdu,0xbe4ccccdu,0xbe4ccccdu,0xbe4ccccdu)));r0.w=nativeValue18.w;
vec4 nativeValue19=fma((r0).zzzz,uintBitsToFloat(uvec4(0x3e884a73u,0x00000000u,0x41d413e0u,0x00000000u)),uintBitsToFloat(uvec4(0xbc5de7a7u,0x00000000u,0xc25059e0u,0x00000000u)));r6.xzw=nativeValue19.xzw;
vec4 nativeValue20=fma((r0).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x4209c628u,0x40cb4b4bu,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0xc0f3029fu,0xc06bc38bu,0x00000000u)));r7.xyz=nativeValue20.xyz;
vec4 nativeValue21=fma((r6).xzwx,(r6).yyyy,(r7).xyzx);r6.xyz=nativeValue21.xyz;
vec4 nativeValue22=uintBitsToFloat(uvec4(greaterThanEqual((r0).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x3f26b863u,0x3f3cbd66u,0x3f3cbd77u))))*0xffffffffu);r7.xyzw=nativeValue22.xyzw;
vec4 nativeValue23=uintBitsToFloat((floatBitsToUint((r7).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r7.xyzw=nativeValue23.xyzw;
vec4 nativeValue24=((r7).yzwy)+((r7).xyzx);r7.xyz=nativeValue24.xyz;
vec4 nativeValue25=((r7).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r7.xyz=nativeValue25.xyz;
vec4 nativeValue26=((r7).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r7.xyz=nativeValue26.xyz;
vec4 nativeValue27=fract((r7).xyzx);r7.xyz=nativeValue27.xyz;
vec4 nativeValue28=((r6).xyzx)*((r7).xyzx);r6.xyz=nativeValue28.xyz;
vec4 nativeValue29=((r6).xyxx)*(uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x00000000u,0x00000000u)));r6.xy=nativeValue29.xy;
vec4 nativeValue30=((r6).yyyy)+((r6).xxxx);r0.z=nativeValue30.z;
vec4 nativeValue31=fma((r6).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r0).zzzz);r0.z=nativeValue31.z;
vec4 nativeValue32=sourceSat(fma((r7).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r0).zzzz));r0.z=nativeValue32.z;
vec4 nativeValue33=((r0).yyyy)+((r1).wwww);r6.w=nativeValue33.w;
vec4 nativeValue34=((r3).xyzx)+(-((C_cb0[5]).xyzx));r7.xyz=nativeValue34.xyz;
vec4 nativeValue35=fma((r7).xyzx,uintBitsToFloat(uvec4(0x3e2aaaabu,0x3e2aaaabu,0x3e2aaaabu,0x00000000u)),uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r7.xyz=nativeValue35.xyz;
vec4 nativeValue36=textureLod(C_t1_s1,((r7).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r7.xyz=nativeValue36.xyz;
vec4 nativeValue37=fma((r7).xyzx,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x00000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x00000000u)));r7.xyz=nativeValue37.xyz;
vec4 nativeValue38=((r7).xyzx)+((r7).xyzx);r7.xyz=nativeValue38.xyz;
vec4 nativeValue39=((r3).xyzx)+(-((C_cb0[4]).xyzx));r8.xyz=nativeValue39.xyz;
vec4 nativeValue40=fma((r8).xyzx,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)),uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r8.xyz=nativeValue40.xyz;
vec4 nativeValue41=textureLod(C_t1_s1,((r8).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r8.xyz=nativeValue41.xyz;
vec4 nativeValue42=fma((r8).xyzx,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x00000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x00000000u)));r8.xyz=nativeValue42.xyz;
vec4 nativeValue43=((r8).xyzx)*((C_cb0[22]).xxxx);r8.xyz=nativeValue43.xyz;
vec4 nativeValue44=fma((r8).xyzx,uintBitsToFloat(uvec4(0x41a00000u,0x41a00000u,0x41a00000u,0x00000000u)),(r7).xyzx);r7.xyz=nativeValue44.xyz;
vec4 nativeValue45=(-((r1).xyzx))+((r7).xyzx);r7.xyz=nativeValue45.xyz;
vec4 nativeValue46=fma((r0).zzzz,(r7).xyzx,(r1).xyzx);r1.xyz=nativeValue46.xyz;
vec4 nativeValue47=((r0).wwww)*((C_cb0[162]).xxyz);r0.yzw=nativeValue47.yzw;
vec4 nativeValue48=fma((r0).yyzw,(C_cb0[161]).xxxx,(r1).xxyz);r0.yzw=nativeValue48.yzw;
vec4 nativeValue49=sourceSat((C_cb0[163]).xxxx);r1.x=nativeValue49.x;
vec4 nativeValue50=(-((r1).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.x=nativeValue50.x;
vec4 nativeValue51=((r0).yzwy)*((r1).xxxx);r6.xyz=nativeValue51.xyz;
vec4 nativeValue52=fma((r6).xyzx,(C_cb0[147]).xxxx,(r3).xyzx);r3.xyz=nativeValue52.xyz;
vec4 nativeValue53=((r3).wwww)*((C_cb0[163]).xxxx);r0.y=nativeValue53.y;
vec4 nativeValue54=fma((r0).yyyy,uintBitsToFloat(uvec4(0x40c90fdbu,0x40c90fdbu,0x40c90fdbu,0x40c90fdbu)),(r4).xxxx);r4.x=nativeValue54.x;
vec4 nativeValue55=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000005u,0x00000005u,0x00000005u,0x00000005u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).xxxx));r0.x=nativeValue55.x;
uint nativeUavAddress56=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress56<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress56]=(r6).xyzw;
vec4 nativeValue57=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r1.xyzw=nativeValue57.xyzw;
uint nativeUavAddress58=(floatBitsToUint((r1).xxxx)).x;
if(nativeUavAddress58<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress58]=(r3).xyzw;
uint nativeUavAddress59=(floatBitsToUint((r1).yyyy)).x;
if(nativeUavAddress59<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress59]=(r4).xyzw;
uint nativeUavAddress60=(floatBitsToUint((r1).zzzz)).x;
if(nativeUavAddress60<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress60]=(r5).xyzw;
vec4 nativeValue61=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.yzw=nativeValue61.yzw;
uint nativeUavAddress62=(floatBitsToUint((r1).wwww)).x;
if(nativeUavAddress62<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress62]=(r2).xyzw;
}
return;
}

void main(){d2SourceCompute();}
