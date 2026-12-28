#version 430
layout(local_size_x=64,local_size_y=1,local_size_z=1)in;
uniform vec4 C_cb0[91];
uniform vec4 C_cb13[1];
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
vec4 nativeValue11=sourceLoad_t0(floatBitsToUint((r0).wwww)).xyzw;r4.xyz=nativeValue11.xyz;
vec4 nativeValue12=(uintBitsToFloat(uvec4(0x00000000u,0x3d4ccccdu,0x3c23d70au,0x00000000u)))*((C_cb13[0]).yyyy);r0.yz=nativeValue12.yz;
vec4 nativeValue13=fract((r0).yyzy);r0.yz=nativeValue13.yz;
vec4 nativeValue14=sourceSat((r3).wwww);r0.w=nativeValue14.w;
vec4 nativeValue15=((r0).wwww)+((r0).yyyz);r5.zw=nativeValue15.zw;
vec4 nativeValue16=sourceSat((r4).xxxx);r0.y=nativeValue16.y;
vec4 nativeValue17=fma((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0xbe3b75a7u,0xc00bb75au)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3faedd6au,0x3f800000u)));r0.zw=nativeValue17.zw;
vec4 nativeValue18=((r0).yyyy)*((r0).yyyy);r0.y=nativeValue18.y;
vec4 nativeValue19=sourceSat(fma((r0).zzzz,(r0).yyyy,(r0).wwww));r0.y=nativeValue19.y;
vec4 nativeValue20=fma((r0).yyyy,uintBitsToFloat(uvec4(0x3dcccccdu,0x3dcccccdu,0x3dcccccdu,0x3dcccccdu)),uintBitsToFloat(uvec4(0x3dcccccdu,0x3dcccccdu,0x3dcccccdu,0x3dcccccdu)));r6.x=nativeValue20.x;
vec4 nativeValue21=sourceSat((r1).wwww);r0.y=nativeValue21.y;
vec4 nativeValue22=fma((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x409a895du,0xc07d70a4u)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x407d70a4u)));r0.zw=nativeValue22.zw;
vec4 nativeValue23=uintBitsToFloat(uvec4(greaterThanEqual((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3e540a6cu,0x3f3f5a86u,0x3f800000u))))*0xffffffffu);r7.xyzw=nativeValue23.xyzw;
vec4 nativeValue24=uintBitsToFloat((floatBitsToUint((r7).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r7.xyzw=nativeValue24.xyzw;
vec4 nativeValue25=((r7).yzwy)+((r7).xyzx);r7.xyz=nativeValue25.xyz;
vec4 nativeValue26=((r7).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r7.xyz=nativeValue26.xyz;
vec4 nativeValue27=((r7).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r7.xyz=nativeValue27.xyz;
vec4 nativeValue28=fract((r7).xyzx);r7.xyz=nativeValue28.xyz;
vec4 nativeValue29=((r0).zzwz)*((r7).xxzx);r7.xz=nativeValue29.xz;
vec4 nativeValue30=((r7).xxyx)+((r7).xxyx);r0.yz=nativeValue30.yz;
vec4 nativeValue31=((r0).zzzz)+((r0).yyyy);r0.y=nativeValue31.y;
vec4 nativeValue32=fma((r7).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r0).yyyy);r0.y=nativeValue32.y;
vec4 nativeValue33=sourceMin((r0).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r6.y=nativeValue33.y;
vec4 nativeValue34=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000007u,0x00000007u,0x00000007u,0x00000007u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).xxxx));r0.x=nativeValue34.x;
vec4 nativeValue35=uintBitsToFloat(uvec4(0x3d4ccccdu,0x3e4ccccdu,0x00000000u,0x00000000u));r5.xy=nativeValue35.xy;
uint nativeUavAddress36=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress36<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress36]=(r5).xyzw;
vec4 nativeValue37=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r7.xyzw=nativeValue37.xyzw;
uint nativeUavAddress38=(floatBitsToUint((r7).xxxx)).x;
if(nativeUavAddress38<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress38]=(r5).xyzw;
uint nativeUavAddress39=(floatBitsToUint((r7).yyyy)).x;
if(nativeUavAddress39<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress39]=(r1).xyzw;
uint nativeUavAddress40=(floatBitsToUint((r7).zzzz)).x;
if(nativeUavAddress40<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress40]=(r2).xyzw;
vec4 nativeValue41=(r3).xyxx;r1.xy=nativeValue41.xy;
vec4 nativeValue42=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f800000u,0x3f800000u));r1.zw=nativeValue42.zw;
uint nativeUavAddress43=(floatBitsToUint((r7).wwww)).x;
if(nativeUavAddress43<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress43]=(r1).xyzw;
vec4 nativeValue44=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000005u,0x00000006u,0x00000000u)))));r0.yz=nativeValue44.yz;
vec4 nativeValue45=(r3).zzzw;r6.zw=nativeValue45.zw;
uint nativeUavAddress46=(floatBitsToUint((r0).yyyy)).x;
if(nativeUavAddress46<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress46]=(r6).xyzw;
vec4 nativeValue47=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r4.w=nativeValue47.w;
uint nativeUavAddress48=(floatBitsToUint((r0).zzzz)).x;
if(nativeUavAddress48<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress48]=(r4).xyzw;
}
return;
}

void main(){d2SourceCompute();}
