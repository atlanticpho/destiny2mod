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
vec4 nativeValue10=sourceLoad_t0(floatBitsToUint((r0).zzzz)).xyzw;r3.xyzw=nativeValue10.xyzw;
vec4 nativeValue11=sourceLoad_t0(floatBitsToUint((r0).wwww)).yzxw;r4.z=nativeValue11.z;
vec4 nativeValue12=sourceSat((r1).wwww);r0.y=nativeValue12.y;
vec4 nativeValue13=fma((r0).yyyy,uintBitsToFloat(uvec4(0x410b85e4u,0xbe8d7e67u,0x00000000u,0xc036d6e9u)),uintBitsToFloat(uvec4(0xc0e2a529u,0x3febe647u,0x3f800000u,0x3fa5271cu)));r5.xyzw=nativeValue13.xyzw;
vec4 nativeValue14=((r0).yyyy)*((r0).yyyy);r0.z=nativeValue14.z;
vec4 nativeValue15=fma((r5).xyxx,(r0).zzzz,(r5).zwzz);r5.xy=nativeValue15.xy;
vec4 nativeValue16=uintBitsToFloat(uvec4(greaterThanEqual((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3ec7ae14u,0x3f800000u,0x3ed70a3du))))*0xffffffffu);r6.xyzw=nativeValue16.xyzw;
vec4 nativeValue17=uintBitsToFloat((floatBitsToUint((r6).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r6.xyz=nativeValue17.xyz;
vec4 nativeValue18=((r6).yyyz)+((r6).xxxy);r5.zw=nativeValue18.zw;
vec4 nativeValue19=((r5).zzzw)+(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x358637bdu,0x358637bdu)));r5.zw=nativeValue19.zw;
vec4 nativeValue20=((r5).zzzw)*(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f000000u,0x3f000000u)));r5.zw=nativeValue20.zw;
vec4 nativeValue21=fract((r5).zzzw);r5.zw=nativeValue21.zw;
vec4 nativeValue22=((r5).xyxx)*((r5).zwzz);r5.xy=nativeValue22.xy;
vec4 nativeValue23=((r5).xyxx)+((r5).xyxx);r5.xy=nativeValue23.xy;
vec4 nativeValue24=sourceSat(((r5).yyyy)+((r5).xxxx));r0.w=nativeValue24.w;
vec4 nativeValue25=fma((r0).wwww,uintBitsToFloat(uvec4(0x40bcc49cu,0xc0bcc49cu,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0x3f800000u,0x00000000u,0x00000000u)));r5.xy=nativeValue25.xy;
vec4 nativeValue26=fma((r0).yyyy,uintBitsToFloat(uvec4(0x3f7c71c5u,0x3ff0f0f1u,0xbdf0f0e9u,0x00000000u)),uintBitsToFloat(uvec4(0xc0371c71u,0xc030f0f1u,0x3f800000u,0x00000000u)));r6.xyz=nativeValue26.xyz;
vec4 nativeValue27=((r0).zzzz)*((r6).xxxx);r0.w=nativeValue27.w;
vec4 nativeValue28=sourceSat(fma((r0).yyyy,uintBitsToFloat(uvec4(0x40380000u,0x40380000u,0x40380000u,0x40380000u)),(r0).wwww));r0.w=nativeValue28.w;
vec4 nativeValue29=fma((r0).wwww,uintBitsToFloat(uvec4(0x3f400000u,0x3f400000u,0x3f400000u,0x3f400000u)),uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)));r0.w=nativeValue29.w;
vec4 nativeValue30=sourceSat((r3).wwww);r6.x=nativeValue30.x;
vec4 nativeValue31=fma((r6).xxxx,uintBitsToFloat(uvec4(0x3efa64e5u,0x40600000u,0x3f593650u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0xc0040000u,0x3e1b26c0u,0x00000000u)));r7.xyz=nativeValue31.xyz;
vec4 nativeValue32=uintBitsToFloat(uvec4(greaterThanEqual((r6).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x3f2f5c29u,0x3f55c28fu,0x3f800000u))))*0xffffffffu);r8.xyzw=nativeValue32.xyzw;
vec4 nativeValue33=uintBitsToFloat((floatBitsToUint((r8).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r8.xyzw=nativeValue33.xyzw;
vec4 nativeValue34=((r8).yzwy)+((r8).xyzx);r8.xyz=nativeValue34.xyz;
vec4 nativeValue35=((r8).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r8.xyz=nativeValue35.xyz;
vec4 nativeValue36=((r8).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r8.xyz=nativeValue36.xyz;
vec4 nativeValue37=fract((r8).xyzx);r8.xyz=nativeValue37.xyz;
vec4 nativeValue38=((r7).xyzx)*((r8).xyzx);r7.xyz=nativeValue38.xyz;
vec4 nativeValue39=((r7).xyxx)*(uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x00000000u,0x00000000u)));r7.xy=nativeValue39.xy;
vec4 nativeValue40=((r7).yyyy)+((r7).xxxx);r6.x=nativeValue40.x;
vec4 nativeValue41=fma((r7).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r6).xxxx);r6.x=nativeValue41.x;
vec4 nativeValue42=sourceSat(fma((r8).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r6).xxxx));r6.x=nativeValue42.x;
vec4 nativeValue43=fma((r6).xxxx,uintBitsToFloat(uvec4(0x3f4ccccdu,0x3f4ccccdu,0x3f4ccccdu,0x3f4ccccdu)),uintBitsToFloat(uvec4(0x3e4ccccdu,0x3e4ccccdu,0x3e4ccccdu,0x3e4ccccdu)));r6.x=nativeValue43.x;
vec4 nativeValue44=((r0).wwww)*((r6).xxxx);r7.x=nativeValue44.x;
vec4 nativeValue45=fma((r6).yyyy,(r0).zzzz,(r6).zzzz);r0.w=nativeValue45.w;
vec4 nativeValue46=sourceMax((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r7.y=nativeValue46.y;
vec4 nativeValue47=fma((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x408253b1u,0x00000000u,0xbd3215fdu)),uintBitsToFloat(uvec4(0x00000000u,0xc0e8d4a2u,0x00000000u,0x3f800000u)));r0.yw=nativeValue47.yw;
vec4 nativeValue48=fma((r0).yyyy,(r0).zzzz,(r0).wwww);r0.y=nativeValue48.y;
vec4 nativeValue49=mix(uintBitsToFloat(uvec4(0x3f000008u,0x3f000008u,0x3f000008u,0x3f000008u)),uintBitsToFloat(uvec4(0x35000000u,0x35000000u,0x35000000u,0x35000000u)),notEqual(floatBitsToUint((r6).wwww),uvec4(0u)));r0.z=nativeValue49.z;
vec4 nativeValue50=sourceSat(vec4(dot(((r0).zzzz).xy,((r0).yyyy).xy)));r0.y=nativeValue50.y;
vec4 nativeValue51=fma((r0).yyyy,uintBitsToFloat(uvec4(0x42c60000u,0x42c60000u,0x42c60000u,0x42c60000u)),uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r7.z=nativeValue51.z;
vec4 nativeValue52=sourceSat((r4).zzzz);r4.x=nativeValue52.x;
vec4 nativeValue53=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000005u,0x00000005u,0x00000005u,0x00000005u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).xxxx));r0.x=nativeValue53.x;
uint nativeUavAddress54=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress54<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress54]=(r1).xyzw;
vec4 nativeValue55=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r1.xyzw=nativeValue55.xyzw;
uint nativeUavAddress56=(floatBitsToUint((r1).xxxx)).x;
if(nativeUavAddress56<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress56]=(r2).xyzw;
vec4 nativeValue57=(r3).xxxy;r5.zw=nativeValue57.zw;
uint nativeUavAddress58=(floatBitsToUint((r1).yyyy)).x;
if(nativeUavAddress58<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress58]=(r5).xyzw;
vec4 nativeValue59=(r3).zzzz;r7.w=nativeValue59.w;
uint nativeUavAddress60=(floatBitsToUint((r1).zzzz)).x;
if(nativeUavAddress60<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress60]=(r7).xyzw;
vec4 nativeValue61=(r3).wwww;r4.y=nativeValue61.y;
vec4 nativeValue62=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r4.w=nativeValue62.w;
uint nativeUavAddress63=(floatBitsToUint((r1).wwww)).x;
if(nativeUavAddress63<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress63]=(r4).xyzw;
}
return;
}

void main(){d2SourceCompute();}
