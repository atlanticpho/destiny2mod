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
vec4 nativeValue12=sourceSat((r3).wwww);r0.y=nativeValue12.y;
vec4 nativeValue13=fma((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x4022d63du,0xbf000000u)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0xc04b01d2u,0xbf000000u)));r0.zw=nativeValue13.zw;
vec4 nativeValue14=((r0).yyyy)*((r0).yyyy);r5.x=nativeValue14.x;
vec4 nativeValue15=((r0).zzzz)*((r5).xxxx);r0.z=nativeValue15.z;
vec4 nativeValue16=sourceSat(fma((r0).yyyy,uintBitsToFloat(uvec4(0x3fd0572au,0x3fd0572au,0x3fd0572au,0x3fd0572au)),(r0).zzzz));r0.z=nativeValue16.z;
vec4 nativeValue17=fma((r0).zzzz,uintBitsToFloat(uvec4(0x3fc00000u,0x3fc00000u,0x3fc00000u,0x3fc00000u)),uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r6.y=nativeValue17.y;
vec4 nativeValue18=fma((r0).wwww,(r5).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.z=nativeValue18.z;
vec4 nativeValue19=fma((r0).zzzz,uintBitsToFloat(uvec4(0x3a831268u,0x3a831268u,0x3a831268u,0x3a831268u)),uintBitsToFloat(uvec4(0x3c03126fu,0x3c03126fu,0x3c03126fu,0x3c03126fu)));r0.z=nativeValue19.z;
vec4 nativeValue20=sourceSat((r1).wwww);r0.w=nativeValue20.w;
vec4 nativeValue21=fma((r0).wwww,uintBitsToFloat(uvec4(0xc49b60c2u,0x3f1121abu,0xbf082539u,0xbee04f6eu)),uintBitsToFloat(uvec4(0x435f0a03u,0xbf994ca9u,0x00000000u,0x3f88cfb7u)));r5.xyzw=nativeValue21.xyzw;
vec4 nativeValue22=((r0).wwww)*((r0).wwww);r7.x=nativeValue22.x;
vec4 nativeValue23=fma((r5).xyxx,(r7).xxxx,(r5).zwzz);r5.xy=nativeValue23.xy;
vec4 nativeValue24=uintBitsToFloat(uvec4(greaterThanEqual((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3df5c28fu,0x3f800000u))))*0xffffffffu);r7.yzw=nativeValue24.yzw;
vec4 nativeValue25=uintBitsToFloat((floatBitsToUint((r7).yyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r7.yzw=nativeValue25.yzw;
vec4 nativeValue26=((r7).zzzw)+((r7).yyyz);r5.zw=nativeValue26.zw;
vec4 nativeValue27=((r5).zzzw)+(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x358637bdu,0x358637bdu)));r5.zw=nativeValue27.zw;
vec4 nativeValue28=((r5).zzzw)*(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f000000u,0x3f000000u)));r5.zw=nativeValue28.zw;
vec4 nativeValue29=fract((r5).zzzw);r5.zw=nativeValue29.zw;
vec4 nativeValue30=((r5).xyxx)*((r5).zwzz);r5.xy=nativeValue30.xy;
vec4 nativeValue31=((r5).xyxx)+((r5).xyxx);r5.xy=nativeValue31.xy;
vec4 nativeValue32=sourceSat(((r5).yyyy)+((r5).xxxx));r5.x=nativeValue32.x;
vec4 nativeValue33=fma((r5).xxxx,uintBitsToFloat(uvec4(0x3f7fbe77u,0x3f7fbe77u,0x3f7fbe77u,0x3f7fbe77u)),uintBitsToFloat(uvec4(0x3a83126fu,0x3a83126fu,0x3a83126fu,0x3a83126fu)));r5.x=nativeValue33.x;
vec4 nativeValue34=((r0).zzzz)*((r5).xxxx);r6.z=nativeValue34.z;
vec4 nativeValue35=fma((r0).wwww,uintBitsToFloat(uvec4(0xc59e7b01u,0x42ad07d4u,0xbeb3fea0u,0x00000000u)),uintBitsToFloat(uvec4(0x440b767bu,0xc25a3a5eu,0x3f78a8e3u,0x00000000u)));r5.xyz=nativeValue35.xyz;
vec4 nativeValue36=fma((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x40d363a2u,0xbf81e39fu)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f465c1cu,0x3eca3b58u)));r7.yzw=nativeValue36.yzw;
vec4 nativeValue37=fma((r5).xyzx,(r7).xxxx,(r7).yzwy);r5.xyz=nativeValue37.xyz;
vec4 nativeValue38=uintBitsToFloat(uvec4(greaterThanEqual((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x3d962f9du,0x3e9d0375u,0x3f800000u))))*0xffffffffu);r8.xyzw=nativeValue38.xyzw;
vec4 nativeValue39=uintBitsToFloat((floatBitsToUint((r8).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r8.xyzw=nativeValue39.xyzw;
vec4 nativeValue40=((r8).yyzw)+((r8).xxyz);r7.yzw=nativeValue40.yzw;
vec4 nativeValue41=((r7).yyzw)+(uintBitsToFloat(uvec4(0x00000000u,0x358637bdu,0x358637bdu,0x358637bdu)));r7.yzw=nativeValue41.yzw;
vec4 nativeValue42=((r7).yyzw)*(uintBitsToFloat(uvec4(0x00000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r7.yzw=nativeValue42.yzw;
vec4 nativeValue43=fract((r7).yyzw);r7.yzw=nativeValue43.yzw;
vec4 nativeValue44=((r5).xyzx)*((r7).yzwy);r5.xyz=nativeValue44.xyz;
vec4 nativeValue45=((r5).xyxx)+((r5).xyxx);r5.xy=nativeValue45.xy;
vec4 nativeValue46=((r5).yyyy)+((r5).xxxx);r0.z=nativeValue46.z;
vec4 nativeValue47=sourceSat(fma((r5).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r0).zzzz));r0.z=nativeValue47.z;
vec4 nativeValue48=((r0).zzzz)*(uintBitsToFloat(uvec4(0x42c80000u,0x42c80000u,0x42c80000u,0x42c80000u)));r0.z=nativeValue48.z;
vec4 nativeValue49=sourceSat((C_cb0[2]).zzzz);r5.x=nativeValue49.x;
vec4 nativeValue50=fma((r5).xxxx,uintBitsToFloat(uvec4(0x00000000u,0xbf549258u,0x3ddb6dcau,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0xbe8db6c3u,0x3f800000u,0x00000000u)));r5.yz=nativeValue50.yz;
vec4 nativeValue51=((r5).xxxx)*((r5).xxxx);r5.x=nativeValue51.x;
vec4 nativeValue52=sourceSat(fma((r5).yyyy,(r5).xxxx,(r5).zzzz));r5.x=nativeValue52.x;
vec4 nativeValue53=((r0).zzzz)*((r5).xxxx);r6.w=nativeValue53.w;
vec4 nativeValue54=fma((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3e938066u,0x3e1f43c8u,0x00000000u)),uintBitsToFloat(uvec4(0x3f800000u,0x3e93cf70u,0x3d9633ceu,0x00000000u)));r5.xyz=nativeValue54.xyz;
vec4 nativeValue55=fma((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x3fc5a9fcu,0x3fbbab4bu,0x40a0dee1u)),uintBitsToFloat(uvec4(0x00000000u,0xc099a9bfu,0x00000000u,0xbf44fcf8u)));r8.xyzw=nativeValue55.xyzw;
vec4 nativeValue56=fma((r8).xxyx,(r7).xxxx,(r8).zzwz);r0.yz=nativeValue56.yz;
vec4 nativeValue57=uintBitsToFloat(uvec4(greaterThanEqual((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x3ee2fc8bu,0x3f800000u,0x00000000u))))*0xffffffffu);r7.xyz=nativeValue57.xyz;
vec4 nativeValue58=uintBitsToFloat((floatBitsToUint((r7).xyxz))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x3f800000u)))));r7.xyw=nativeValue58.xyw;
vec4 nativeValue59=((r7).ywwy)+((r7).xywx);r7.xyz=nativeValue59.xyz;
vec4 nativeValue60=((r7).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r7.xyz=nativeValue60.xyz;
vec4 nativeValue61=((r7).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r7.xyz=nativeValue61.xyz;
vec4 nativeValue62=fract((r7).xyzx);r7.xyz=nativeValue62.xyz;
vec4 nativeValue63=((r0).yyzy)*((r7).xxyx);r0.yz=nativeValue63.yz;
vec4 nativeValue64=((r0).yyzy)*(uintBitsToFloat(uvec4(0x00000000u,0x40000000u,0x40000000u,0x00000000u)));r0.yz=nativeValue64.yz;
vec4 nativeValue65=((r0).zzzz)+((r0).yyyy);r0.y=nativeValue65.y;
vec4 nativeValue66=fma((r7).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r0).yyyy);r0.y=nativeValue66.y;
vec4 nativeValue67=sourceSat(fma((r7).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r0).yyyy));r0.y=nativeValue67.y;
vec4 nativeValue68=(-((r5).xyzx))+(uintBitsToFloat(uvec4(0x3e93f4aau,0x3bbcbe62u,0x3bcc9214u,0x00000000u)));r7.xyz=nativeValue68.xyz;
vec4 nativeValue69=fma((r0).yyyy,(r7).xyzx,(r5).xyzx);r5.xyz=nativeValue69.xyz;
vec4 nativeValue70=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000005u,0x00000005u,0x00000005u,0x00000005u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).xxxx));r0.x=nativeValue70.x;
uint nativeUavAddress71=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress71<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress71]=(r1).xyzw;
vec4 nativeValue72=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r1.xyzw=nativeValue72.xyzw;
uint nativeUavAddress73=(floatBitsToUint((r1).xxxx)).x;
if(nativeUavAddress73<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress73]=(r2).xyzw;
vec4 nativeValue74=(r3).xxxx;r5.w=nativeValue74.w;
uint nativeUavAddress75=(floatBitsToUint((r1).yyyy)).x;
if(nativeUavAddress75<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress75]=(r5).xyzw;
vec4 nativeValue76=(r3).yyyy;r6.x=nativeValue76.x;
uint nativeUavAddress77=(floatBitsToUint((r1).zzzz)).x;
if(nativeUavAddress77<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress77]=(r6).xyzw;
vec4 nativeValue78=(r3).zwzz;r4.xy=nativeValue78.xy;
vec4 nativeValue79=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r4.w=nativeValue79.w;
uint nativeUavAddress80=(floatBitsToUint((r1).wwww)).x;
if(nativeUavAddress80<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress80]=(r4).xyzw;
}
return;
}

void main(){d2SourceCompute();}
