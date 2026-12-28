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
vec4 nativeValue10=sourceLoad_t0(floatBitsToUint((r0).zzzz)).zwxy;r3.xyzw=nativeValue10.xyzw;
vec4 nativeValue11=sourceLoad_t0(floatBitsToUint((r0).wwww)).zwxy;r4.xyzw=nativeValue11.xyzw;
vec4 nativeValue12=sourceSat((r3).yyyy);r0.y=nativeValue12.y;
vec4 nativeValue13=fma((r0).yyyy,uintBitsToFloat(uvec4(0x3dccccccu,0xbe588e37u,0xc0047dbfu,0x00000000u)),uintBitsToFloat(uvec4(0x3e19999au,0x3fa40d45u,0x3f800000u,0x00000000u)));r5.xyz=nativeValue13.xyz;
vec4 nativeValue14=sourceSat((uintBitsToFloat(uvec4(0xc0000000u,0xc0000000u,0xc0000000u,0xc0000000u)))+((C_cb0[2]).yyyy));r0.z=nativeValue14.z;
vec4 nativeValue15=fma((r0).zzzz,uintBitsToFloat(uvec4(0x3f59999au,0x3f59999au,0x3f59999au,0x3f59999au)),uintBitsToFloat(uvec4(0x3e19999au,0x3e19999au,0x3e19999au,0x3e19999au)));r0.z=nativeValue15.z;
vec4 nativeValue16=((r0).zzzz)*((r5).xxxx);r6.y=nativeValue16.y;
vec4 nativeValue17=((r0).yyyy)*((r0).yyyy);r0.z=nativeValue17.z;
vec4 nativeValue18=sourceSat(fma((r5).yyyy,(r0).zzzz,(r5).zzzz));r0.z=nativeValue18.z;
vec4 nativeValue19=fma((r0).zzzz,uintBitsToFloat(uvec4(0x3c23d70au,0x3c23d70au,0x3c23d70au,0x3c23d70au)),uintBitsToFloat(uvec4(0x3ba3d70au,0x3ba3d70au,0x3ba3d70au,0x3ba3d70au)));r0.z=nativeValue19.z;
vec4 nativeValue20=sourceSat((r1).wwww);r0.w=nativeValue20.w;
vec4 nativeValue21=fma((r0).wwww,uintBitsToFloat(uvec4(0xc62da000u,0x3f14fe8bu,0x415ccccdu,0xbfc9b5afu)),uintBitsToFloat(uvec4(0x4429e666u,0xbdae410bu,0x00000000u,0x3f8a1a7au)));r5.xyzw=nativeValue21.xyzw;
vec4 nativeValue22=((r0).wwww)*((r0).wwww);r7.x=nativeValue22.x;
vec4 nativeValue23=fma((r5).xyxx,(r7).xxxx,(r5).zwzz);r5.xy=nativeValue23.xy;
vec4 nativeValue24=uintBitsToFloat(uvec4(greaterThanEqual((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3d4ccccdu,0x3f800000u))))*0xffffffffu);r7.yzw=nativeValue24.yzw;
vec4 nativeValue25=uintBitsToFloat((floatBitsToUint((r7).yyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r7.yzw=nativeValue25.yzw;
vec4 nativeValue26=((r7).zzzw)+((r7).yyyz);r5.zw=nativeValue26.zw;
vec4 nativeValue27=((r5).zzzw)+(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x358637bdu,0x358637bdu)));r5.zw=nativeValue27.zw;
vec4 nativeValue28=((r5).zzzw)*(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f000000u,0x3f000000u)));r5.zw=nativeValue28.zw;
vec4 nativeValue29=fract((r5).zzzw);r5.zw=nativeValue29.zw;
vec4 nativeValue30=((r5).xyxx)*((r5).zwzz);r5.xy=nativeValue30.xy;
vec4 nativeValue31=((r5).xyxx)+((r5).xyxx);r5.xy=nativeValue31.xy;
vec4 nativeValue32=sourceSat(((r5).yyyy)+((r5).xxxx));r5.x=nativeValue32.x;
vec4 nativeValue33=((r0).zzzz)*((r5).xxxx);r0.z=nativeValue33.z;
vec4 nativeValue34=sourceSat(fma((C_cb0[2]).yyyy,uintBitsToFloat(uvec4(0x3e4ccccdu,0x3e4ccccdu,0x3e4ccccdu,0x3e4ccccdu)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u))));r5.x=nativeValue34.x;
vec4 nativeValue35=fma((r5).xxxx,uintBitsToFloat(uvec4(0x3f400000u,0x3f400000u,0x3f400000u,0x3f400000u)),uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)));r5.x=nativeValue35.x;
vec4 nativeValue36=((r0).zzzz)*((r5).xxxx);r6.z=nativeValue36.z;
vec4 nativeValue37=sourceSat((r4).zzzz);r0.z=nativeValue37.z;
vec4 nativeValue38=fma((r0).zzzz,uintBitsToFloat(uvec4(0x3e2b4d05u,0x41039ce6u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0xc0e739cbu,0x00000000u,0x00000000u)));r5.xy=nativeValue38.xy;
vec4 nativeValue39=uintBitsToFloat(uvec4(greaterThanEqual((r0).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f658bf8u,0x3f800000u))))*0xffffffffu);r7.yzw=nativeValue39.yzw;
vec4 nativeValue40=uintBitsToFloat((floatBitsToUint((r7).yzyw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x3f800000u)))));r8.xyw=nativeValue40.xyw;
vec4 nativeValue41=((r8).yyww)+((r8).xxyw);r7.yzw=nativeValue41.yzw;
vec4 nativeValue42=((r7).yyzw)+(uintBitsToFloat(uvec4(0x00000000u,0x358637bdu,0x358637bdu,0x358637bdu)));r7.yzw=nativeValue42.yzw;
vec4 nativeValue43=((r7).yyzw)*(uintBitsToFloat(uvec4(0x00000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r7.yzw=nativeValue43.yzw;
vec4 nativeValue44=fract((r7).yyzw);r7.yzw=nativeValue44.yzw;
vec4 nativeValue45=((r5).xyxx)*((r7).yzyy);r5.xy=nativeValue45.xy;
vec4 nativeValue46=((r5).xyxx)*(uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x00000000u,0x00000000u)));r5.xy=nativeValue46.xy;
vec4 nativeValue47=((r5).yyyy)+((r5).xxxx);r0.z=nativeValue47.z;
vec4 nativeValue48=fma((r7).wwww,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r0).zzzz);r0.z=nativeValue48.z;
vec4 nativeValue49=sourceSat(fma((r8).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r0).zzzz));r0.z=nativeValue49.z;
vec4 nativeValue50=fma((r0).zzzz,uintBitsToFloat(uvec4(0x42700000u,0x42700000u,0x42700000u,0x42700000u)),uintBitsToFloat(uvec4(0x41a00000u,0x41a00000u,0x41a00000u,0x41a00000u)));r0.z=nativeValue50.z;
vec4 nativeValue51=fma((r0).wwww,uintBitsToFloat(uvec4(0xc7541a3eu,0x430d1475u,0xbeaba861u,0x3f64c198u)),uintBitsToFloat(uvec4(0x4529fe22u,0xc269f28bu,0x3fa62329u,0xc03065c3u)));r5.xyzw=nativeValue51.xyzw;
vec4 nativeValue52=((r0).wwww)*(uintBitsToFloat(uvec4(0x4037355du,0x4037355du,0x4037355du,0x4037355du)));r7.y=nativeValue52.y;
vec4 nativeValue53=fma((r0).wwww,uintBitsToFloat(uvec4(0xbea9ac9bu,0x405b7269u,0xbfd09585u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0x3f7209ffu,0x3f2ab8e9u,0x00000000u)));r8.xyz=nativeValue53.xyz;
vec4 nativeValue54=fma((r5).xyzx,(r7).xxxx,(r8).xyzx);r5.xyz=nativeValue54.xyz;
vec4 nativeValue55=uintBitsToFloat(uvec4(greaterThanEqual((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x3d08882fu,0x3e6b851fu,0x3f800000u))))*0xffffffffu);r8.xyzw=nativeValue55.xyzw;
vec4 nativeValue56=uintBitsToFloat((floatBitsToUint((r8).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r8.xyzw=nativeValue56.xyzw;
vec4 nativeValue57=((r8).yzwy)+((r8).xyzx);r8.xyz=nativeValue57.xyz;
vec4 nativeValue58=((r8).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r8.xyz=nativeValue58.xyz;
vec4 nativeValue59=((r8).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r8.xyz=nativeValue59.xyz;
vec4 nativeValue60=fract((r8).xyzx);r8.xyz=nativeValue60.xyz;
vec4 nativeValue61=((r5).xyzx)*((r8).xyzx);r5.xyz=nativeValue61.xyz;
vec4 nativeValue62=((r5).xyxx)+((r5).xyxx);r5.xy=nativeValue62.xy;
vec4 nativeValue63=((r5).yyyy)+((r5).xxxx);r0.w=nativeValue63.w;
vec4 nativeValue64=sourceSat(fma((r5).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r0).wwww));r0.w=nativeValue64.w;
vec4 nativeValue65=((r0).wwww)*((r0).zzzz);r6.w=nativeValue65.w;
vec4 nativeValue66=sourceSat(fma((r5).wwww,(r7).xxxx,(r7).yyyy));r0.z=nativeValue66.z;
vec4 nativeValue67=fma((r0).yyyy,uintBitsToFloat(uvec4(0xbe18387eu,0xbe9e5908u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0xbe6ecd07u,0xbdfc7580u,0x00000000u,0x00000000u)));r5.xyz=nativeValue67.xyz;
vec4 nativeValue68=fma((r0).zzzz,(r5).xyzx,uintBitsToFloat(uvec4(0x3eec955bu,0x3f3737a8u,0x3f800000u,0x00000000u)));r5.xyz=nativeValue68.xyz;
vec4 nativeValue69=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000006u,0x00000006u,0x00000006u,0x00000006u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).xxxx));r0.x=nativeValue69.x;
uint nativeUavAddress70=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress70<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress70]=(r1).xyzw;
vec4 nativeValue71=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r1.xyzw=nativeValue71.xyzw;
uint nativeUavAddress72=(floatBitsToUint((r1).xxxx)).x;
if(nativeUavAddress72<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress72]=(r2).xyzw;
vec4 nativeValue73=(r3).zzzz;r5.w=nativeValue73.w;
uint nativeUavAddress74=(floatBitsToUint((r1).yyyy)).x;
if(nativeUavAddress74<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress74]=(r5).xyzw;
vec4 nativeValue75=(r3).wwww;r6.x=nativeValue75.x;
uint nativeUavAddress76=(floatBitsToUint((r1).zzzz)).x;
if(nativeUavAddress76<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress76]=(r6).xyzw;
vec4 nativeValue77=(r4).zzzw;r3.zw=nativeValue77.zw;
uint nativeUavAddress78=(floatBitsToUint((r1).wwww)).x;
if(nativeUavAddress78<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress78]=(r3).xyzw;
vec4 nativeValue79=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000005u,0x00000005u,0x00000005u,0x00000005u)))));r0.y=nativeValue79.y;
vec4 nativeValue80=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r4.zw=nativeValue80.zw;
uint nativeUavAddress81=(floatBitsToUint((r0).yyyy)).x;
if(nativeUavAddress81<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress81]=(r4).xyzw;
}
return;
}

void main(){d2SourceCompute();}
