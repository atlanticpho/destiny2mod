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
vec4 r0,r1,r2,r3,r4,r5,r6,r7,r8,r9,r10;
vec4 nativeValue0=(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)))+((C_cb0[88]).xxxx);r0.x=nativeValue0.x;
vec4 nativeValue1=uintBitsToFloat(sourceFtou((r0).xxxx));r0.x=nativeValue1.x;
vec4 nativeValue2=uintBitsToFloat(uvec4(lessThan(floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx),floatBitsToUint((r0).xxxx)))*0xffffffffu);r0.x=nativeValue2.x;
if(floatBitsToUint((r0).xxxx).x!=0u){
vec4 nativeValue3=uintBitsToFloat(sourceFtou((C_cb0[90]).xxxx));r0.x=nativeValue3.x;
vec4 nativeValue4=uintBitsToFloat(sourceFtou((C_cb0[89]).xxxx));r0.y=nativeValue4.y;
vec4 nativeValue5=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000006u,0x00000006u,0x00000006u,0x00000006u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).yyyy));r0.y=nativeValue5.y;
vec4 nativeValue6=sourceLoad_t0(floatBitsToUint((r0).yyyy)).xyzw;r1.xyzw=nativeValue6.xyzw;
vec4 nativeValue7=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r2.xyzw=nativeValue7.xyzw;
vec4 nativeValue8=sourceLoad_t0(floatBitsToUint((r2).xxxx)).xyzw;r3.xyzw=nativeValue8.xyzw;
vec4 nativeValue9=sourceLoad_t0(floatBitsToUint((r2).yyyy)).xyzw;r4.xyzw=nativeValue9.xyzw;
vec4 nativeValue10=sourceLoad_t0(floatBitsToUint((r2).zzzz)).wxyz;r5.xyzw=nativeValue10.xyzw;
vec4 nativeValue11=sourceLoad_t0(floatBitsToUint((r2).wwww)).xyzw;r2.xyzw=nativeValue11.xyzw;
vec4 nativeValue12=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000005u,0x00000005u,0x00000005u,0x00000005u)))));r0.y=nativeValue12.y;
vec4 nativeValue13=sourceLoad_t0(floatBitsToUint((r0).yyyy)).zxyw;r6.yz=nativeValue13.yz;
vec4 nativeValue14=sourceSat((r5).xxxx);r0.y=nativeValue14.y;
vec4 nativeValue15=((r0).yyyy)*(uintBitsToFloat(uvec4(0x40800000u,0x40800000u,0x40800000u,0x40800000u)));r7.w=nativeValue15.w;
vec4 nativeValue16=fma((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x4581ba8fu,0xbe44e337u)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0xc3d08612u,0x3f153f4bu)));r0.zw=nativeValue16.zw;
vec4 nativeValue17=fma((r0).yyyy,uintBitsToFloat(uvec4(0xc0497b42u,0xbf16d43du,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x3f800000u,0x3e4b3700u,0x00000000u,0x00000000u)));r8.xy=nativeValue17.xy;
vec4 nativeValue18=((r0).yyyy)*((r0).yyyy);r8.z=nativeValue18.z;
vec4 nativeValue19=fma((r0).zzzw,(r8).zzzz,(r8).xxxy);r0.zw=nativeValue19.zw;
vec4 nativeValue20=uintBitsToFloat(uvec4(greaterThanEqual((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3d8f5c29u,0x3f800000u,0x00000000u))))*0xffffffffu);r8.xyz=nativeValue20.xyz;
vec4 nativeValue21=uintBitsToFloat((floatBitsToUint((r8).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r8.xyz=nativeValue21.xyz;
vec4 nativeValue22=((r8).yzyy)+((r8).xyxx);r8.xy=nativeValue22.xy;
vec4 nativeValue23=((r8).xyxx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x00000000u,0x00000000u)));r8.xy=nativeValue23.xy;
vec4 nativeValue24=((r8).xyxx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x00000000u,0x00000000u)));r8.xy=nativeValue24.xy;
vec4 nativeValue25=fract((r8).xyxx);r8.xy=nativeValue25.xy;
vec4 nativeValue26=((r0).zzwz)*((r8).xxyx);r0.yz=nativeValue26.yz;
vec4 nativeValue27=((r0).yyzy)+((r0).yyzy);r0.yz=nativeValue27.yz;
vec4 nativeValue28=sourceSat(((r0).zzzz)+((r0).yyyy));r0.y=nativeValue28.y;
vec4 nativeValue29=fma((r0).yyyy,uintBitsToFloat(uvec4(0x3ca3d70au,0x3ca3d70au,0x3ca3d70au,0x3ca3d70au)),uintBitsToFloat(uvec4(0x3ba3d70au,0x3ba3d70au,0x3ba3d70au,0x3ba3d70au)));r0.y=nativeValue29.y;
vec4 nativeValue30=sourceSat((r4).zzzz);r0.z=nativeValue30.z;
vec4 nativeValue31=fma((r0).zzzz,uintBitsToFloat(uvec4(0xbfe042e1u,0x44c263b3u,0x00000000u,0x45856f91u)),uintBitsToFloat(uvec4(0x3fb41e8au,0xc58baebau,0x3f800000u,0xc4a9670cu)));r8.xyzw=nativeValue31.xyzw;
vec4 nativeValue32=((r0).zzzz)*((r0).zzzz);r0.w=nativeValue32.w;
vec4 nativeValue33=fma((r8).xyxx,(r0).wwww,(r8).zwzz);r8.xy=nativeValue33.xy;
vec4 nativeValue34=uintBitsToFloat(uvec4(greaterThanEqual((r0).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x3f68f5c3u,0x3f800000u,0x00000000u))))*0xffffffffu);r9.xyz=nativeValue34.xyz;
vec4 nativeValue35=uintBitsToFloat((floatBitsToUint((r9).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r9.xyz=nativeValue35.xyz;
vec4 nativeValue36=((r9).yyyz)+((r9).xxxy);r8.zw=nativeValue36.zw;
vec4 nativeValue37=((r8).zzzw)+(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x358637bdu,0x358637bdu)));r8.zw=nativeValue37.zw;
vec4 nativeValue38=((r8).zzzw)*(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f000000u,0x3f000000u)));r8.zw=nativeValue38.zw;
vec4 nativeValue39=fract((r8).zzzw);r8.zw=nativeValue39.zw;
vec4 nativeValue40=((r8).xyxx)*((r8).zwzz);r8.xy=nativeValue40.xy;
vec4 nativeValue41=((r8).xyxx)+((r8).xyxx);r8.xy=nativeValue41.xy;
vec4 nativeValue42=sourceSat(((r8).yyyy)+((r8).xxxx));r8.x=nativeValue42.x;
vec4 nativeValue43=fma((r8).xxxx,uintBitsToFloat(uvec4(0x3f99999au,0x3f99999au,0x3f99999au,0x3f99999au)),uintBitsToFloat(uvec4(0x3d4ccccdu,0x3d4ccccdu,0x3d4ccccdu,0x3d4ccccdu)));r8.x=nativeValue43.x;
vec4 nativeValue44=((r0).yyyy)*((r8).xxxx);r0.y=nativeValue44.y;
vec4 nativeValue45=sourceSat(fma((r4).yyyy,uintBitsToFloat(uvec4(0x3e088872u,0x3e088872u,0x3e088872u,0x3e088872u)),uintBitsToFloat(uvec4(0xbd8888b5u,0xbd8888b5u,0xbd8888b5u,0xbd8888b5u))));r8.x=nativeValue45.x;
vec4 nativeValue46=fma((r8).xxxx,uintBitsToFloat(uvec4(0x3f4ccccdu,0x3f4ccccdu,0x3f4ccccdu,0x3f4ccccdu)),uintBitsToFloat(uvec4(0x3e4ccccdu,0x3e4ccccdu,0x3e4ccccdu,0x3e4ccccdu)));r8.x=nativeValue46.x;
vec4 nativeValue47=((r0).yyyy)*((r8).xxxx);r8.x=nativeValue47.x;
vec4 nativeValue48=fma((r0).zzzz,uintBitsToFloat(uvec4(0x457e2432u,0x408694b8u,0xbe7def85u,0x00000000u)),uintBitsToFloat(uvec4(0xc3e726c9u,0xbf6e8c37u,0x3f0393abu,0x00000000u)));r9.xyz=nativeValue48.xyz;
vec4 nativeValue49=fma((r0).zzzz,uintBitsToFloat(uvec4(0x00000000u,0xbf28916du,0xbea59d56u,0x00000000u)),uintBitsToFloat(uvec4(0x3f800000u,0x3e2be165u,0x3d6b6e0du,0x00000000u)));r10.xyz=nativeValue49.xyz;
vec4 nativeValue50=fma((r9).xyzx,(r0).wwww,(r10).xyzx);r9.xyz=nativeValue50.xyz;
vec4 nativeValue51=uintBitsToFloat(uvec4(greaterThanEqual((r0).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x3d99999au,0x3e99999au,0x3f800000u))))*0xffffffffu);r10.xyzw=nativeValue51.xyzw;
vec4 nativeValue52=uintBitsToFloat((floatBitsToUint((r10).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r10.xyzw=nativeValue52.xyzw;
vec4 nativeValue53=((r10).yyzw)+((r10).xxyz);r0.yzw=nativeValue53.yzw;
vec4 nativeValue54=((r0).yyzw)+(uintBitsToFloat(uvec4(0x00000000u,0x358637bdu,0x358637bdu,0x358637bdu)));r0.yzw=nativeValue54.yzw;
vec4 nativeValue55=((r0).yyzw)*(uintBitsToFloat(uvec4(0x00000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r0.yzw=nativeValue55.yzw;
vec4 nativeValue56=fract((r0).yyzw);r0.yzw=nativeValue56.yzw;
vec4 nativeValue57=((r9).xxyz)*((r0).yyzw);r0.yzw=nativeValue57.yzw;
vec4 nativeValue58=((r0).yyzy)+((r0).yyzy);r0.yz=nativeValue58.yz;
vec4 nativeValue59=((r0).zzzz)+((r0).yyyy);r0.y=nativeValue59.y;
vec4 nativeValue60=sourceSat(fma((r0).wwww,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r0).yyyy));r0.y=nativeValue60.y;
vec4 nativeValue61=fma((r0).yyyy,uintBitsToFloat(uvec4(0x43790000u,0x43790000u,0x43790000u,0x43790000u)),uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue61.y;
vec4 nativeValue62=sourceSat(((r1).wwww)*(uintBitsToFloat(uvec4(0x40a00000u,0x40a00000u,0x40a00000u,0x40a00000u))));r0.z=nativeValue62.z;
vec4 nativeValue63=(-((r0).zzzz))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.z=nativeValue63.z;
vec4 nativeValue64=fma((r0).zzzz,uintBitsToFloat(uvec4(0x40800000u,0x40800000u,0x40800000u,0x40800000u)),uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.z=nativeValue64.z;
vec4 nativeValue65=((r0).zzzz)*((r0).yyyy);r8.y=nativeValue65.y;
vec4 nativeValue66=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000007u,0x00000007u,0x00000007u,0x00000007u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).xxxx));r0.x=nativeValue66.x;
uint nativeUavAddress67=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress67<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress67]=(r1).xyzw;
vec4 nativeValue68=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r1.xyzw=nativeValue68.xyzw;
uint nativeUavAddress69=(floatBitsToUint((r1).xxxx)).x;
if(nativeUavAddress69<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress69]=(r3).xyzw;
uint nativeUavAddress70=(floatBitsToUint((r1).yyyy)).x;
if(nativeUavAddress70<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress70]=(r4).xyzw;
vec4 nativeValue71=(r5).yzyy;r7.xy=nativeValue71.xy;
vec4 nativeValue72=(r7).wwww;r7.zw=nativeValue72.zw;
uint nativeUavAddress73=(floatBitsToUint((r1).zzzz)).x;
if(nativeUavAddress73<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress73]=(r7).xyzw;
vec4 nativeValue74=(r5).wwww;r8.z=nativeValue74.z;
vec4 nativeValue75=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r8.w=nativeValue75.w;
uint nativeUavAddress76=(floatBitsToUint((r1).wwww)).x;
if(nativeUavAddress76<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress76]=(r8).xyzw;
vec4 nativeValue77=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000005u,0x00000006u,0x00000000u)))));r0.yz=nativeValue77.yz;
vec4 nativeValue78=(r2).xxyz;r5.yzw=nativeValue78.yzw;
uint nativeUavAddress79=(floatBitsToUint((r0).yyyy)).x;
if(nativeUavAddress79<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress79]=(r5).xyzw;
vec4 nativeValue80=(r2).wwww;r6.x=nativeValue80.x;
vec4 nativeValue81=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r6.w=nativeValue81.w;
uint nativeUavAddress82=(floatBitsToUint((r0).zzzz)).x;
if(nativeUavAddress82<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress82]=(r6).xyzw;
}
return;
}

void main(){d2SourceCompute();}
