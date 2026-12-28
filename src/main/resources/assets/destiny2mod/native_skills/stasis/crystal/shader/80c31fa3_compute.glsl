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
vec4 r0,r1,r2,r3,r4,r5,r6,r7,r8,r9;
vec4 nativeValue0=(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)))+((C_cb0[88]).xxxx);r0.x=nativeValue0.x;
vec4 nativeValue1=uintBitsToFloat(sourceFtou((r0).xxxx));r0.x=nativeValue1.x;
vec4 nativeValue2=uintBitsToFloat(uvec4(lessThan(floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx),floatBitsToUint((r0).xxxx)))*0xffffffffu);r0.x=nativeValue2.x;
if(floatBitsToUint((r0).xxxx).x!=0u){
vec4 nativeValue3=uintBitsToFloat(sourceFtou((C_cb0[90]).xxxx));r0.x=nativeValue3.x;
vec4 nativeValue4=uintBitsToFloat(sourceFtou((C_cb0[89]).xxxx));r0.y=nativeValue4.y;
vec4 nativeValue5=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000005u,0x00000005u,0x00000005u,0x00000005u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).yyyy));r0.y=nativeValue5.y;
vec4 nativeValue6=sourceLoad_t0(floatBitsToUint((r0).yyyy)).xyzw;r1.xyzw=nativeValue6.xyzw;
vec4 nativeValue7=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r2.xyzw=nativeValue7.xyzw;
vec4 nativeValue8=sourceLoad_t0(floatBitsToUint((r2).xxxx)).xyzw;r3.xyzw=nativeValue8.xyzw;
vec4 nativeValue9=sourceLoad_t0(floatBitsToUint((r2).yyyy)).xyzw;r4.xyzw=nativeValue9.xyzw;
vec4 nativeValue10=sourceLoad_t0(floatBitsToUint((r2).zzzz)).wxyz;r5.xyzw=nativeValue10.xyzw;
vec4 nativeValue11=sourceLoad_t0(floatBitsToUint((r2).wwww)).wxyz;r2.xyzw=nativeValue11.xyzw;
vec4 nativeValue12=sourceSat((r5).xxxx);r0.y=nativeValue12.y;
vec4 nativeValue13=sourceSat((r2).yyyy);r0.z=nativeValue13.z;
vec4 nativeValue14=fma((r0).zzzz,uintBitsToFloat(uvec4(0x40beb852u,0x3e95362fu,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0x3f3564e9u,0x00000000u,0x00000000u)));r6.xy=nativeValue14.xy;
vec4 nativeValue15=uintBitsToFloat(uvec4(greaterThanEqual((r0).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x3e000000u,0x3f800000u,0x00000000u))))*0xffffffffu);r7.xyz=nativeValue15.xyz;
vec4 nativeValue16=uintBitsToFloat((floatBitsToUint((r7).xyxz))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x3f800000u)))));r7.xyw=nativeValue16.xyw;
vec4 nativeValue17=((r7).ywwy)+((r7).xywx);r7.xyz=nativeValue17.xyz;
vec4 nativeValue18=((r7).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r7.xyz=nativeValue18.xyz;
vec4 nativeValue19=((r7).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r7.xyz=nativeValue19.xyz;
vec4 nativeValue20=fract((r7).xyzx);r7.xyz=nativeValue20.xyz;
vec4 nativeValue21=((r6).xxxy)*((r7).xxxy);r0.zw=nativeValue21.zw;
vec4 nativeValue22=((r0).zzzw)*(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x40000000u,0x40000000u)));r0.zw=nativeValue22.zw;
vec4 nativeValue23=((r0).wwww)+((r0).zzzz);r0.z=nativeValue23.z;
vec4 nativeValue24=fma((r7).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r0).zzzz);r0.z=nativeValue24.z;
vec4 nativeValue25=fma((r7).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r0).zzzz);r0.z=nativeValue25.z;
vec4 nativeValue26=sourceMin((r0).zzzz,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.z=nativeValue26.z;
vec4 nativeValue27=fma((r0).zzzz,uintBitsToFloat(uvec4(0xbe99999au,0xbe99999au,0xbe99999au,0xbe99999au)),uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r6.x=nativeValue27.x;
vec4 nativeValue28=((r0).yyyy)*(uintBitsToFloat(uvec4(0x40800000u,0x40800000u,0x40800000u,0x40800000u)));r0.z=nativeValue28.z;
vec4 nativeValue29=fma((r0).yyyy,uintBitsToFloat(uvec4(0x4581ba8fu,0xbe44e337u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0xc3d08612u,0x3f153f4bu,0x00000000u,0x00000000u)));r7.xy=nativeValue29.xy;
vec4 nativeValue30=fma((r0).yyyy,uintBitsToFloat(uvec4(0xc0497b42u,0xbf16d43du,0x4118e38au,0x400f0f0fu)),uintBitsToFloat(uvec4(0x3f800000u,0x3e4b3700u,0xc0d60b5du,0xbf9e1e1du)));r8.xyzw=nativeValue30.xyzw;
vec4 nativeValue31=((r0).yyyy)*((r0).yyyy);r0.w=nativeValue31.w;
vec4 nativeValue32=fma((r7).xyxx,(r0).wwww,(r8).xyxx);r7.xy=nativeValue32.xy;
vec4 nativeValue33=uintBitsToFloat(uvec4(greaterThanEqual((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3d8f5c29u,0x3f800000u,0x00000000u))))*0xffffffffu);r9.xyz=nativeValue33.xyz;
vec4 nativeValue34=uintBitsToFloat((floatBitsToUint((r9).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r9.xyz=nativeValue34.xyz;
vec4 nativeValue35=((r9).yyyz)+((r9).xxxy);r7.zw=nativeValue35.zw;
vec4 nativeValue36=((r7).zzzw)+(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x358637bdu,0x358637bdu)));r7.zw=nativeValue36.zw;
vec4 nativeValue37=((r7).zzzw)*(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f000000u,0x3f000000u)));r7.zw=nativeValue37.zw;
vec4 nativeValue38=fract((r7).zzzw);r7.zw=nativeValue38.zw;
vec4 nativeValue39=((r7).xyxx)*((r7).zwzz);r7.xy=nativeValue39.xy;
vec4 nativeValue40=((r7).xyxx)+((r7).xyxx);r7.xy=nativeValue40.xy;
vec4 nativeValue41=sourceSat(((r7).yyyy)+((r7).xxxx));r0.w=nativeValue41.w;
vec4 nativeValue42=fma((r0).wwww,uintBitsToFloat(uvec4(0x3ca3d70au,0x3ca3d70au,0x3ca3d70au,0x3ca3d70au)),uintBitsToFloat(uvec4(0x3ba3d70au,0x3ba3d70au,0x3ba3d70au,0x3ba3d70au)));r0.w=nativeValue42.w;
vec4 nativeValue43=sourceSat((r4).zzzz);r7.x=nativeValue43.x;
vec4 nativeValue44=fma((r7).xxxx,uintBitsToFloat(uvec4(0xbfe042e1u,0x44c263b3u,0x00000000u,0x45856f91u)),uintBitsToFloat(uvec4(0x3fb41e8au,0xc58baebau,0x3f800000u,0xc4a9670cu)));r9.xyzw=nativeValue44.xyzw;
vec4 nativeValue45=((r7).xxxx)*((r7).xxxx);r7.y=nativeValue45.y;
vec4 nativeValue46=fma((r9).xxxy,(r7).yyyy,(r9).zzzw);r7.zw=nativeValue46.zw;
vec4 nativeValue47=uintBitsToFloat(uvec4(greaterThanEqual((r7).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x3f68f5c3u,0x3f800000u,0x00000000u))))*0xffffffffu);r9.xyz=nativeValue47.xyz;
vec4 nativeValue48=uintBitsToFloat((floatBitsToUint((r9).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r9.xyz=nativeValue48.xyz;
vec4 nativeValue49=((r9).yzyy)+((r9).xyxx);r8.xy=nativeValue49.xy;
vec4 nativeValue50=((r8).xyxx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x00000000u,0x00000000u)));r8.xy=nativeValue50.xy;
vec4 nativeValue51=((r8).xyxx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x00000000u,0x00000000u)));r8.xy=nativeValue51.xy;
vec4 nativeValue52=fract((r8).xyxx);r8.xy=nativeValue52.xy;
vec4 nativeValue53=((r7).zzzw)*((r8).xxxy);r7.zw=nativeValue53.zw;
vec4 nativeValue54=((r7).zzzw)+((r7).zzzw);r7.zw=nativeValue54.zw;
vec4 nativeValue55=sourceSat(((r7).wwww)+((r7).zzzz));r7.z=nativeValue55.z;
vec4 nativeValue56=fma((r7).zzzz,uintBitsToFloat(uvec4(0x3f733333u,0x3f733333u,0x3f733333u,0x3f733333u)),uintBitsToFloat(uvec4(0x3d4ccccdu,0x3d4ccccdu,0x3d4ccccdu,0x3d4ccccdu)));r7.z=nativeValue56.z;
vec4 nativeValue57=((r0).wwww)*((r7).zzzz);r6.y=nativeValue57.y;
vec4 nativeValue58=uintBitsToFloat(uvec4(greaterThanEqual((r0).yyyy,uintBitsToFloat(uvec4(0x3f333333u,0x3f3eb852u,0x3f800000u,0x00000000u))))*0xffffffffu);r9.xyz=nativeValue58.xyz;
vec4 nativeValue59=uintBitsToFloat((floatBitsToUint((r9).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r9.xyz=nativeValue59.xyz;
vec4 nativeValue60=((r9).yyyz)+((r9).xxxy);r0.yw=nativeValue60.yw;
vec4 nativeValue61=((r0).yyyw)+(uintBitsToFloat(uvec4(0x00000000u,0x358637bdu,0x00000000u,0x358637bdu)));r0.yw=nativeValue61.yw;
vec4 nativeValue62=((r0).yyyw)*(uintBitsToFloat(uvec4(0x00000000u,0x3f000000u,0x00000000u,0x3f000000u)));r0.yw=nativeValue62.yw;
vec4 nativeValue63=fract((r0).yyyw);r0.yw=nativeValue63.yw;
vec4 nativeValue64=((r8).zzzw)*((r0).yyyw);r0.yw=nativeValue64.yw;
vec4 nativeValue65=((r0).yyyw)*(uintBitsToFloat(uvec4(0x00000000u,0x40000000u,0x00000000u,0x40000000u)));r0.yw=nativeValue65.yw;
vec4 nativeValue66=((r0).wwww)+((r0).yyyy);r0.y=nativeValue66.y;
vec4 nativeValue67=sourceSat(fma((r9).zzzz,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r0).yyyy));r0.y=nativeValue67.y;
vec4 nativeValue68=sourceSat((C_cb0[1]).xxxx);r0.w=nativeValue68.w;
vec4 nativeValue69=fma((r0).wwww,uintBitsToFloat(uvec4(0xc3480000u,0xc3480000u,0xc3480000u,0xc3480000u)),uintBitsToFloat(uvec4(0x437a0000u,0x437a0000u,0x437a0000u,0x437a0000u)));r0.w=nativeValue69.w;
vec4 nativeValue70=fma((r7).xxxx,uintBitsToFloat(uvec4(0x43953ba7u,0x420c6050u,0x3d8d0fe9u,0x00000000u)),uintBitsToFloat(uvec4(0xc29c7ee9u,0xc1c797fbu,0xbdd97e56u,0x00000000u)));r8.xyz=nativeValue70.xyz;
vec4 nativeValue71=fma((r7).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x4096cf46u,0xbd0a137fu,0x00000000u)),uintBitsToFloat(uvec4(0x3f800000u,0xbd42d05fu,0x3d9178b3u,0x00000000u)));r9.xyz=nativeValue71.xyz;
vec4 nativeValue72=fma((r8).xxyz,(r7).yyyy,(r9).xxyz);r7.yzw=nativeValue72.yzw;
vec4 nativeValue73=uintBitsToFloat(uvec4(greaterThanEqual((r7).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x3e2e147bu,0x3eae147bu,0x3f800000u))))*0xffffffffu);r8.xyzw=nativeValue73.xyzw;
vec4 nativeValue74=uintBitsToFloat((floatBitsToUint((r8).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r8.xyzw=nativeValue74.xyzw;
vec4 nativeValue75=((r8).yzwy)+((r8).xyzx);r8.xyz=nativeValue75.xyz;
vec4 nativeValue76=((r8).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r8.xyz=nativeValue76.xyz;
vec4 nativeValue77=((r8).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r8.xyz=nativeValue77.xyz;
vec4 nativeValue78=fract((r8).xyzx);r8.xyz=nativeValue78.xyz;
vec4 nativeValue79=((r7).yzwy)*((r8).xyzx);r7.xyz=nativeValue79.xyz;
vec4 nativeValue80=((r7).xyxx)+((r7).xyxx);r7.xy=nativeValue80.xy;
vec4 nativeValue81=((r7).yyyy)+((r7).xxxx);r7.x=nativeValue81.x;
vec4 nativeValue82=sourceSat(fma((r7).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r7).xxxx));r7.x=nativeValue82.x;
vec4 nativeValue83=(-((r0).yyyy))+((r0).wwww);r0.w=nativeValue83.w;
vec4 nativeValue84=fma((r7).xxxx,(r0).wwww,(r0).yyyy);r0.y=nativeValue84.y;
vec4 nativeValue85=sourceSat(((r1).wwww)*(uintBitsToFloat(uvec4(0x40a00000u,0x40a00000u,0x40a00000u,0x40a00000u))));r0.w=nativeValue85.w;
vec4 nativeValue86=(-((r0).wwww))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.w=nativeValue86.w;
vec4 nativeValue87=fma((r0).wwww,uintBitsToFloat(uvec4(0x40800000u,0x40800000u,0x40800000u,0x40800000u)),uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.w=nativeValue87.w;
vec4 nativeValue88=((r0).wwww)*((r0).yyyy);r6.z=nativeValue88.z;
vec4 nativeValue89=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000007u,0x00000007u,0x00000007u,0x00000007u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).xxxx));r0.x=nativeValue89.x;
uint nativeUavAddress90=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress90<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress90]=(r1).xyzw;
vec4 nativeValue91=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r1.xyzw=nativeValue91.xyzw;
uint nativeUavAddress92=(floatBitsToUint((r1).xxxx)).x;
if(nativeUavAddress92<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress92]=(r3).xyzw;
uint nativeUavAddress93=(floatBitsToUint((r1).yyyy)).x;
if(nativeUavAddress93<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress93]=(r4).xyzw;
vec4 nativeValue94=(r5).yzyy;r3.xy=nativeValue94.xy;
vec4 nativeValue95=(r0).zzzz;r3.zw=nativeValue95.zw;
uint nativeUavAddress96=(floatBitsToUint((r1).zzzz)).x;
if(nativeUavAddress96<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress96]=(r3).xyzw;
vec4 nativeValue97=(r5).wwww;r6.w=nativeValue97.w;
uint nativeUavAddress98=(floatBitsToUint((r1).wwww)).x;
if(nativeUavAddress98<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress98]=(r6).xyzw;
vec4 nativeValue99=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000005u,0x00000006u,0x00000000u)))));r0.yz=nativeValue99.yz;
vec4 nativeValue100=(r2).yyzw;r5.yzw=nativeValue100.yzw;
uint nativeUavAddress101=(floatBitsToUint((r0).yyyy)).x;
if(nativeUavAddress101<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress101]=(r5).xyzw;
vec4 nativeValue102=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.yzw=nativeValue102.yzw;
uint nativeUavAddress103=(floatBitsToUint((r0).zzzz)).x;
if(nativeUavAddress103<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress103]=(r2).xyzw;
}
return;
}

void main(){d2SourceCompute();}
