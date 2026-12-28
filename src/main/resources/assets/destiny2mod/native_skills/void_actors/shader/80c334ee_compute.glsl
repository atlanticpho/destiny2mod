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
vec4 r0,r1,r2,r3,r4,r5,r6;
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
vec4 nativeValue11=fma((r0).yyyy,uintBitsToFloat(uvec4(0x439c2e81u,0xc335e29fu,0x3fff27b3u,0xc1f7f538u)),uintBitsToFloat(uvec4(0xc2b8a044u,0x43230062u,0xc0a3b3c8u,0x41a928ebu)));r4.xyzw=nativeValue11.xyzw;
vec4 nativeValue12=fma((r0).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0xc229f838u,0x408809ceu,0x00000000u)),uintBitsToFloat(uvec4(0x3f800000u,0x405bf3bfu,0xbe03fe19u,0x00000000u)));r5.xyz=nativeValue12.xyz;
vec4 nativeValue13=((r0).yyyy)*((r0).yyyy);r0.z=nativeValue13.z;
vec4 nativeValue14=((r0).zzzz)*((r4).wwww);r0.w=nativeValue14.w;
vec4 nativeValue15=fma((r4).xyzx,(r0).zzzz,(r5).xyzx);r4.xyz=nativeValue15.xyz;
vec4 nativeValue16=uintBitsToFloat(uvec4(greaterThanEqual((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3e428f5cu,0x3eca3d71u,0x3f800000u))))*0xffffffffu);r5.xyzw=nativeValue16.xyzw;
vec4 nativeValue17=uintBitsToFloat((floatBitsToUint((r5).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r5.xyzw=nativeValue17.xyzw;
vec4 nativeValue18=((r5).yzwy)+((r5).xyzx);r5.xyz=nativeValue18.xyz;
vec4 nativeValue19=((r5).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r5.xyz=nativeValue19.xyz;
vec4 nativeValue20=((r5).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r5.xyz=nativeValue20.xyz;
vec4 nativeValue21=fract((r5).xyzx);r5.xyz=nativeValue21.xyz;
vec4 nativeValue22=((r4).xyzx)*((r5).xyzx);r4.xyz=nativeValue22.xyz;
vec4 nativeValue23=((r4).xyxx)*(uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x00000000u,0x00000000u)));r4.xy=nativeValue23.xy;
vec4 nativeValue24=((r4).yyyy)+((r4).xxxx);r4.x=nativeValue24.x;
vec4 nativeValue25=fma((r4).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r4).xxxx);r4.x=nativeValue25.x;
vec4 nativeValue26=sourceSat(fma((r5).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r4).xxxx));r4.x=nativeValue26.x;
vec4 nativeValue27=fma((r4).xxxx,uintBitsToFloat(uvec4(0x3d4cccd0u,0x3d4cccd0u,0x3d4cccd0u,0x3d4cccd0u)),uintBitsToFloat(uvec4(0x3f733333u,0x3f733333u,0x3f733333u,0x3f733333u)));r4.x=nativeValue27.x;
vec4 nativeValue28=fma((r4).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0xbf000000u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0x3f000000u,0x00000000u,0x00000000u)));r3.xy=nativeValue28.xy;
vec4 nativeValue29=uintBitsToFloat(uvec4(greaterThanEqual((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3e91eb85u,0x3f800000u,0x00000000u))))*0xffffffffu);r4.xyz=nativeValue29.xyz;
vec4 nativeValue30=uintBitsToFloat((floatBitsToUint((r4).xyxz))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x3f800000u)))));r4.xyw=nativeValue30.xyw;
vec4 nativeValue31=((r4).ywwy)+((r4).xywx);r4.xyz=nativeValue31.xyz;
vec4 nativeValue32=((r4).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r4.xyz=nativeValue32.xyz;
vec4 nativeValue33=((r4).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r4.xyz=nativeValue33.xyz;
vec4 nativeValue34=fract((r4).xyzx);r4.xyz=nativeValue34.xyz;
vec4 nativeValue35=((r0).wwww)*((r4).xxxx);r4.x=nativeValue35.x;
vec4 nativeValue36=((r4).xyxx)*(uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x00000000u,0x00000000u)));r4.xy=nativeValue36.xy;
vec4 nativeValue37=((r4).yyyy)+((r4).xxxx);r0.w=nativeValue37.w;
vec4 nativeValue38=fma((r4).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r0).wwww);r0.w=nativeValue38.w;
vec4 nativeValue39=sourceSat(fma((r4).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r0).wwww));r0.w=nativeValue39.w;
vec4 nativeValue40=fma((r0).wwww,uintBitsToFloat(uvec4(0x3e99999au,0x3e99999au,0x3e99999au,0x3e99999au)),uintBitsToFloat(uvec4(0x3e4ccccdu,0x3e4ccccdu,0x3e4ccccdu,0x3e4ccccdu)));r4.x=nativeValue40.x;
vec4 nativeValue41=fma((r0).yyyy,uintBitsToFloat(uvec4(0x41f89638u,0xc42acc4eu,0x42a13ffdu,0x4090dfa2u)),uintBitsToFloat(uvec4(0xc043fb1au,0x43b3ce6au,0xc2ab2060u,0xc1049205u)));r5.xyzw=nativeValue41.xyzw;
vec4 nativeValue42=fma((r0).yyyy,uintBitsToFloat(uvec4(0xbcac7757u,0xc2523bd3u,0x41e91b5cu,0x403f5259u)),uintBitsToFloat(uvec4(0x00000000u,0x401610f9u,0xc00b7a07u,0x3f44d9d7u)));r6.xyzw=nativeValue42.xyzw;
vec4 nativeValue43=fma((r5).xyzw,(r0).zzzz,(r6).xyzw);r5.xyzw=nativeValue43.xyzw;
vec4 nativeValue44=uintBitsToFloat(uvec4(greaterThanEqual((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3dd70a3du,0x3e75c28fu,0x3eb0a3d7u))))*0xffffffffu);r6.xyzw=nativeValue44.xyzw;
vec4 nativeValue45=uintBitsToFloat((floatBitsToUint((r6).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r6.xyzw=nativeValue45.xyzw;
vec4 nativeValue46=((r6).yzwy)+((r6).xyzx);r6.xyz=nativeValue46.xyz;
vec4 nativeValue47=((r6).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r6.xyz=nativeValue47.xyz;
vec4 nativeValue48=((r6).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r6.xyz=nativeValue48.xyz;
vec4 nativeValue49=fract((r6).xyzx);r6.xyz=nativeValue49.xyz;
vec4 nativeValue50=((r5).xyzx)*((r6).xyzx);r5.xyz=nativeValue50.xyz;
vec4 nativeValue51=uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u));r0.z=nativeValue51.z;
vec4 nativeValue52=((r5).xyxx)*((r0).zzzz);r5.xy=nativeValue52.xy;
vec4 nativeValue53=((r5).yyyy)+((r5).xxxx);r0.w=nativeValue53.w;
vec4 nativeValue54=fma((r0).zzzz,(r5).zzzz,(r0).wwww);r0.z=nativeValue54.z;
vec4 nativeValue55=sourceSat(fma((r5).wwww,(r6).wwww,(r0).zzzz));r4.y=nativeValue55.y;
vec4 nativeValue56=fma((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3d8420f7u,0xbe000000u)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x3cf0a3d7u)));r0.zw=nativeValue56.zw;
vec4 nativeValue57=uintBitsToFloat(uvec4(greaterThanEqual((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3e1eb852u,0x3e70a3d7u,0x00000000u))))*0xffffffffu);r5.xyz=nativeValue57.xyz;
vec4 nativeValue58=uintBitsToFloat((floatBitsToUint((r5).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r5.xyz=nativeValue58.xyz;
vec4 nativeValue59=((r5).yzyy)+((r5).xyxx);r5.xy=nativeValue59.xy;
vec4 nativeValue60=((r5).xyxx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x00000000u,0x00000000u)));r5.xy=nativeValue60.xy;
vec4 nativeValue61=((r5).xyxx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x00000000u,0x00000000u)));r5.xy=nativeValue61.xy;
vec4 nativeValue62=fract((r5).xyxx);r5.xy=nativeValue62.xy;
vec4 nativeValue63=((r0).zzwz)*((r5).xxyx);r0.yz=nativeValue63.yz;
vec4 nativeValue64=((r0).yyzy)+((r0).yyzy);r0.yz=nativeValue64.yz;
vec4 nativeValue65=((r0).zzzz)+((r0).yyyy);r0.y=nativeValue65.y;
vec4 nativeValue66=sourceMax((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r0.y=nativeValue66.y;
vec4 nativeValue67=fma((r0).yyyy,uintBitsToFloat(uvec4(0xc0a00000u,0xc0a00000u,0xc0a00000u,0xc0a00000u)),uintBitsToFloat(uvec4(0x41700000u,0x41700000u,0x41700000u,0x41700000u)));r4.z=nativeValue67.z;
vec4 nativeValue68=uintBitsToFloat((floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx))<<(floatBitsToUint(uintBitsToFloat(uvec4(0x00000002u,0x00000002u,0x00000002u,0x00000002u)))&uvec4(31u)));r0.y=nativeValue68.y;
vec4 nativeValue69=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint((r0).xxxx)));r0.x=nativeValue69.x;
uint nativeUavAddress70=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress70<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress70]=(r1).xyzw;
vec4 nativeValue71=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000001u,0x00000002u,0x00000003u)))));r0.yzw=nativeValue71.yzw;
uint nativeUavAddress72=(floatBitsToUint((r0).yyyy)).x;
if(nativeUavAddress72<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress72]=(r2).xyzw;
uint nativeUavAddress73=(floatBitsToUint((r0).zzzz)).x;
if(nativeUavAddress73<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress73]=(r3).xyzw;
vec4 nativeValue74=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r4.w=nativeValue74.w;
uint nativeUavAddress75=(floatBitsToUint((r0).wwww)).x;
if(nativeUavAddress75<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress75]=(r4).xyzw;
}
return;
}

void main(){d2SourceCompute();}
