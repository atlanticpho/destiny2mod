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
vec4 nativeValue5=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000005u,0x00000005u,0x00000005u,0x00000005u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).yyyy));r0.y=nativeValue5.y;
vec4 nativeValue6=sourceLoad_t0(floatBitsToUint((r0).yyyy)).xyzw;r1.xyzw=nativeValue6.xyzw;
vec4 nativeValue7=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r2.xyzw=nativeValue7.xyzw;
vec4 nativeValue8=sourceLoad_t0(floatBitsToUint((r2).xxxx)).xyzw;r3.xyzw=nativeValue8.xyzw;
vec4 nativeValue9=sourceLoad_t0(floatBitsToUint((r2).yyyy)).xyzw;r4.xyzw=nativeValue9.xyzw;
vec4 nativeValue10=sourceLoad_t0(floatBitsToUint((r2).zzzz)).zwxy;r5.xyzw=nativeValue10.xyzw;
vec4 nativeValue11=sourceLoad_t0(floatBitsToUint((r2).wwww)).zwxy;r2.xyzw=nativeValue11.xyzw;
vec4 nativeValue12=sourceSat((r5).zzzz);r0.y=nativeValue12.y;
vec4 nativeValue13=fma((r0).yyyy,uintBitsToFloat(uvec4(0xbd1248d8u,0xc0024923u,0x3f000000u,0x00000000u)),uintBitsToFloat(uvec4(0x3f892496u,0x3f800000u,0x3f000000u,0x00000000u)));r6.xyz=nativeValue13.xyz;
vec4 nativeValue14=((r0).yyyy)*((r0).yyyy);r0.z=nativeValue14.z;
vec4 nativeValue15=sourceSat(fma((r6).xxxx,(r0).zzzz,(r6).yyyy));r0.z=nativeValue15.z;
vec4 nativeValue16=fma((r0).zzzz,uintBitsToFloat(uvec4(0x3cccccccu,0x3cccccccu,0x3cccccccu,0x3cccccccu)),uintBitsToFloat(uvec4(0x3ba3d70au,0x3ba3d70au,0x3ba3d70au,0x3ba3d70au)));r0.z=nativeValue16.z;
vec4 nativeValue17=sourceSat((r1).wwww);r0.w=nativeValue17.w;
vec4 nativeValue18=fma((r0).wwww,uintBitsToFloat(uvec4(0x3d3215fdu,0xbffa6f50u,0xbeb3e447u,0xc0167c89u)),uintBitsToFloat(uvec4(0x3f69bd40u,0x3f800000u,0x3fd9f22cu,0x3f800000u)));r7.xyzw=nativeValue18.xyzw;
vec4 nativeValue19=((r0).wwww)*((r0).wwww);r0.w=nativeValue19.w;
vec4 nativeValue20=sourceSat(fma((r7).xzxx,(r0).wwww,(r7).ywyy));r6.xy=nativeValue20.xy;
vec4 nativeValue21=fma((r6).xxxx,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)),uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.w=nativeValue21.w;
vec4 nativeValue22=((r0).wwww)*((r0).zzzz);r0.z=nativeValue22.z;
vec4 nativeValue23=sourceSat((r3).wwww);r0.w=nativeValue23.w;
vec4 nativeValue24=fma((r0).wwww,uintBitsToFloat(uvec4(0x3ed2eba2u,0xbe65cbbcu,0xc025846au,0x3ed9363fu)),uintBitsToFloat(uvec4(0xbf980171u,0x3f800000u,0x4025846au,0x3e1b26c0u)));r7.xyzw=nativeValue24.xyzw;
vec4 nativeValue25=((r0).wwww)*((r0).wwww);r6.x=nativeValue25.x;
vec4 nativeValue26=fma((r7).xxxx,(r6).xxxx,(r7).yyyy);r6.w=nativeValue26.w;
vec4 nativeValue27=sourceMax((r6).wwww,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r6.w=nativeValue27.w;
vec4 nativeValue28=fma((r6).wwww,uintBitsToFloat(uvec4(0x3f7d70a4u,0x3f7d70a4u,0x3f7d70a4u,0x3f7d70a4u)),uintBitsToFloat(uvec4(0x3c23d70au,0x3c23d70au,0x3c23d70au,0x3c23d70au)));r6.w=nativeValue28.w;
vec4 nativeValue29=((r0).zzzz)*((r6).wwww);r0.z=nativeValue29.z;
vec4 nativeValue30=sourceSat(fma((C_cb0[2]).yyyy,uintBitsToFloat(uvec4(0x3dcccccdu,0x3dcccccdu,0x3dcccccdu,0x3dcccccdu)),uintBitsToFloat(uvec4(0xbf4ccccdu,0xbf4ccccdu,0xbf4ccccdu,0xbf4ccccdu))));r6.w=nativeValue30.w;
vec4 nativeValue31=fma((r6).wwww,uintBitsToFloat(uvec4(0x3f266666u,0x3f266666u,0x3f266666u,0x3f266666u)),uintBitsToFloat(uvec4(0x3eb33333u,0x3eb33333u,0x3eb33333u,0x3eb33333u)));r6.w=nativeValue31.w;
vec4 nativeValue32=((r0).zzzz)*((r6).wwww);r8.z=nativeValue32.z;
vec4 nativeValue33=uintBitsToFloat(uvec4(greaterThanEqual((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x3f1d0364u,0x3f800000u,0x00000000u))))*0xffffffffu);r9.xyz=nativeValue33.xyz;
vec4 nativeValue34=uintBitsToFloat((floatBitsToUint((r9).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r9.xyz=nativeValue34.xyz;
vec4 nativeValue35=((r9).yzyy)+((r9).xyxx);r7.xy=nativeValue35.xy;
vec4 nativeValue36=((r7).xyxx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x00000000u,0x00000000u)));r7.xy=nativeValue36.xy;
vec4 nativeValue37=((r7).xyxx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x00000000u,0x00000000u)));r7.xy=nativeValue37.xy;
vec4 nativeValue38=fract((r7).xyxx);r9.xy=nativeValue38.xy;
vec4 nativeValue39=((r7).zzzz)*((r9).yyyy);r9.z=nativeValue39.z;
vec4 nativeValue40=((r9).xzxx)+((r9).xzxx);r7.xy=nativeValue40.xy;
vec4 nativeValue41=((r7).yyyy)+((r7).xxxx);r0.z=nativeValue41.z;
vec4 nativeValue42=sourceMin((r0).zzzz,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r8.w=nativeValue42.w;
vec4 nativeValue43=fma((r0).wwww,uintBitsToFloat(uvec4(0x42edcb6fu,0xbd8fc505u,0xc078ba30u,0xbe9a7bb3u)),uintBitsToFloat(uvec4(0xc1d9df36u,0x3e7219a8u,0x3f800000u,0x3e0ac040u)));r9.xyzw=nativeValue43.xyzw;
vec4 nativeValue44=fma((r9).xyxx,(r6).xxxx,(r9).zwzz);r7.xy=nativeValue44.xy;
vec4 nativeValue45=uintBitsToFloat(uvec4(greaterThanEqual((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x3e503687u,0x3f800000u,0x00000000u))))*0xffffffffu);r9.xyz=nativeValue45.xyz;
vec4 nativeValue46=uintBitsToFloat((floatBitsToUint((r9).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r9.xyz=nativeValue46.xyz;
vec4 nativeValue47=((r9).yzyy)+((r9).xyxx);r9.xy=nativeValue47.xy;
vec4 nativeValue48=((r9).xyxx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x00000000u,0x00000000u)));r9.xy=nativeValue48.xy;
vec4 nativeValue49=((r9).xyxx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x00000000u,0x00000000u)));r9.xy=nativeValue49.xy;
vec4 nativeValue50=fract((r9).xyxx);r9.xy=nativeValue50.xy;
vec4 nativeValue51=((r7).xyxx)*((r9).xyxx);r7.xy=nativeValue51.xy;
vec4 nativeValue52=((r7).xyxx)+((r7).xyxx);r7.xy=nativeValue52.xy;
vec4 nativeValue53=sourceSat(((r7).yyyy)+((r7).xxxx));r0.z=nativeValue53.z;
vec4 nativeValue54=fma((r0).zzzz,uintBitsToFloat(uvec4(0x43020000u,0x43020000u,0x43020000u,0x43020000u)),uintBitsToFloat(uvec4(0x41a00000u,0x41a00000u,0x41a00000u,0x41a00000u)));r0.z=nativeValue54.z;
vec4 nativeValue55=fma((r6).yyyy,(r6).zzzz,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r6.y=nativeValue55.y;
vec4 nativeValue56=((r0).zzzz)*((r6).yyyy);r9.x=nativeValue56.x;
vec4 nativeValue57=fma((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3ed70a3du,0x4903501du,0x3efae169u)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0xc8835016u,0x3f028f4bu)));r6.yzw=nativeValue57.yzw;
vec4 nativeValue58=uintBitsToFloat(uvec4(greaterThanEqual((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3f000000u,0x3f000011u,0x3f800000u))))*0xffffffffu);r10.xyzw=nativeValue58.xyzw;
vec4 nativeValue59=uintBitsToFloat((floatBitsToUint((r10).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r10.xyzw=nativeValue59.xyzw;
vec4 nativeValue60=((r10).yzwy)+((r10).xyzx);r7.xyz=nativeValue60.xyz;
vec4 nativeValue61=((r7).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r7.xyz=nativeValue61.xyz;
vec4 nativeValue62=((r7).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r7.xyz=nativeValue62.xyz;
vec4 nativeValue63=fract((r7).xyzx);r7.xyz=nativeValue63.xyz;
vec4 nativeValue64=((r6).yyzw)*((r7).xxyz);r6.yzw=nativeValue64.yzw;
vec4 nativeValue65=((r6).yyzy)*(uintBitsToFloat(uvec4(0x00000000u,0x40000000u,0x40000000u,0x00000000u)));r0.yz=nativeValue65.yz;
vec4 nativeValue66=((r0).zzzz)+((r0).yyyy);r0.y=nativeValue66.y;
vec4 nativeValue67=fma((r6).wwww,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r0).yyyy);r0.y=nativeValue67.y;
vec4 nativeValue68=sourceSat(fma((r10).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r0).yyyy));r0.y=nativeValue68.y;
vec4 nativeValue69=fma((r0).wwww,uintBitsToFloat(uvec4(0xbfc9b270u,0xbfc9b270u,0xbfc9b270u,0xbfc9b270u)),uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.z=nativeValue69.z;
vec4 nativeValue70=sourceSat(fma((r7).wwww,(r6).xxxx,(r0).zzzz));r0.z=nativeValue70.z;
vec4 nativeValue71=fma((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3ec1c023u,0x3e1039acu,0x00000000u)),uintBitsToFloat(uvec4(0x3f31fbc6u,0x3d9f9f88u,0x3c7ed202u,0x00000000u)));r6.xyz=nativeValue71.xyz;
vec4 nativeValue72=fma((r0).zzzz,(r6).xyzx,uintBitsToFloat(uvec4(0x3e9c0874u,0x3c2e8e1du,0x3b068ba0u,0x00000000u)));r6.xyz=nativeValue72.xyz;
vec4 nativeValue73=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000007u,0x00000007u,0x00000007u,0x00000007u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).xxxx));r0.x=nativeValue73.x;
uint nativeUavAddress74=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress74<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress74]=(r1).xyzw;
vec4 nativeValue75=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r1.xyzw=nativeValue75.xyzw;
uint nativeUavAddress76=(floatBitsToUint((r1).xxxx)).x;
if(nativeUavAddress76<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress76]=(r3).xyzw;
vec4 nativeValue77=(r4).xxxx;r6.w=nativeValue77.w;
uint nativeUavAddress78=(floatBitsToUint((r1).yyyy)).x;
if(nativeUavAddress78<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress78]=(r6).xyzw;
vec4 nativeValue79=(r4).yzyy;r8.xy=nativeValue79.xy;
uint nativeUavAddress80=(floatBitsToUint((r1).zzzz)).x;
if(nativeUavAddress80<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress80]=(r8).xyzw;
vec4 nativeValue81=(r4).wwww;r9.y=nativeValue81.y;
vec4 nativeValue82=(r5).zzzw;r9.zw=nativeValue82.zw;
uint nativeUavAddress83=(floatBitsToUint((r1).wwww)).x;
if(nativeUavAddress83<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress83]=(r9).xyzw;
vec4 nativeValue84=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000005u,0x00000006u,0x00000000u)))));r0.yz=nativeValue84.yz;
vec4 nativeValue85=(r2).zzzw;r5.zw=nativeValue85.zw;
uint nativeUavAddress86=(floatBitsToUint((r0).yyyy)).x;
if(nativeUavAddress86<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress86]=(r5).xyzw;
vec4 nativeValue87=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.zw=nativeValue87.zw;
uint nativeUavAddress88=(floatBitsToUint((r0).zzzz)).x;
if(nativeUavAddress88<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress88]=(r2).xyzw;
}
return;
}

void main(){d2SourceCompute();}
