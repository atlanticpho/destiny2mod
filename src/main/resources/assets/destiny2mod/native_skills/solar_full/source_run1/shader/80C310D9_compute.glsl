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
vec4 nativeValue11=sourceLoad_t0(floatBitsToUint((r0).wwww)).zxyw;r4.xyz=nativeValue11.xyz;
vec4 nativeValue12=sourceSat((r3).yyyy);r0.y=nativeValue12.y;
vec4 nativeValue13=fma((r0).yyyy,uintBitsToFloat(uvec4(0xbd1248d8u,0xc0024923u,0x42700000u,0x00000000u)),uintBitsToFloat(uvec4(0x3f892496u,0x3f800000u,0x42200000u,0x00000000u)));r5.xyz=nativeValue13.xyz;
vec4 nativeValue14=((r0).yyyy)*((r0).yyyy);r0.z=nativeValue14.z;
vec4 nativeValue15=sourceSat(fma((r5).xxxx,(r0).zzzz,(r5).yyyy));r0.z=nativeValue15.z;
vec4 nativeValue16=fma((r0).zzzz,uintBitsToFloat(uvec4(0x3cccccccu,0x3cccccccu,0x3cccccccu,0x3cccccccu)),uintBitsToFloat(uvec4(0x3ba3d70au,0x3ba3d70au,0x3ba3d70au,0x3ba3d70au)));r0.z=nativeValue16.z;
vec4 nativeValue17=sourceSat((C_cb0[2]).xxxx);r0.w=nativeValue17.w;
vec4 nativeValue18=fma((r0).wwww,uintBitsToFloat(uvec4(0xbe000000u,0x3eb3e447u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x3f900000u,0x3f260ddcu,0x00000000u,0x00000000u)));r5.xy=nativeValue18.xy;
vec4 nativeValue19=((r0).wwww)*((r0).wwww);r0.w=nativeValue19.w;
vec4 nativeValue20=((r0).wwww)*((r5).xyxx);r5.xy=nativeValue20.xy;
vec4 nativeValue21=sourceMin((r5).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.w=nativeValue21.w;
vec4 nativeValue22=fma((r0).wwww,uintBitsToFloat(uvec4(0x40800000u,0x40800000u,0x40800000u,0x40800000u)),uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.w=nativeValue22.w;
vec4 nativeValue23=((r0).wwww)*((r0).zzzz);r0.z=nativeValue23.z;
vec4 nativeValue24=sourceSat((r1).wwww);r0.w=nativeValue24.w;
vec4 nativeValue25=fma((r0).wwww,uintBitsToFloat(uvec4(0x3ed2eba2u,0xbe65cbbcu,0xc025846au,0x3ed9363fu)),uintBitsToFloat(uvec4(0xbf980171u,0x3f800000u,0x4025846au,0x3e1b26c0u)));r6.xyzw=nativeValue25.xyzw;
vec4 nativeValue26=((r0).wwww)*((r0).wwww);r5.x=nativeValue26.x;
vec4 nativeValue27=fma((r6).xxxx,(r5).xxxx,(r6).yyyy);r5.w=nativeValue27.w;
vec4 nativeValue28=sourceMax((r5).wwww,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r5.w=nativeValue28.w;
vec4 nativeValue29=fma((r5).wwww,uintBitsToFloat(uvec4(0x3f7d70a4u,0x3f7d70a4u,0x3f7d70a4u,0x3f7d70a4u)),uintBitsToFloat(uvec4(0x3c23d70au,0x3c23d70au,0x3c23d70au,0x3c23d70au)));r5.w=nativeValue29.w;
vec4 nativeValue30=((r0).zzzz)*((r5).wwww);r0.z=nativeValue30.z;
vec4 nativeValue31=sourceSat(fma((C_cb0[3]).yyyy,uintBitsToFloat(uvec4(0x3dcccccdu,0x3dcccccdu,0x3dcccccdu,0x3dcccccdu)),uintBitsToFloat(uvec4(0xbf4ccccdu,0xbf4ccccdu,0xbf4ccccdu,0xbf4ccccdu))));r5.w=nativeValue31.w;
vec4 nativeValue32=fma((r5).wwww,uintBitsToFloat(uvec4(0x3f266666u,0x3f266666u,0x3f266666u,0x3f266666u)),uintBitsToFloat(uvec4(0x3eb33333u,0x3eb33333u,0x3eb33333u,0x3eb33333u)));r5.w=nativeValue32.w;
vec4 nativeValue33=((r0).zzzz)*((r5).wwww);r7.y=nativeValue33.y;
vec4 nativeValue34=uintBitsToFloat(uvec4(greaterThanEqual((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x3f1d0364u,0x3f800000u,0x00000000u))))*0xffffffffu);r8.xyz=nativeValue34.xyz;
vec4 nativeValue35=uintBitsToFloat((floatBitsToUint((r8).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r8.xyz=nativeValue35.xyz;
vec4 nativeValue36=((r8).yzyy)+((r8).xyxx);r6.xy=nativeValue36.xy;
vec4 nativeValue37=((r6).xyxx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x00000000u,0x00000000u)));r6.xy=nativeValue37.xy;
vec4 nativeValue38=((r6).xyxx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x00000000u,0x00000000u)));r6.xy=nativeValue38.xy;
vec4 nativeValue39=fract((r6).xyxx);r8.xy=nativeValue39.xy;
vec4 nativeValue40=((r6).zzzz)*((r8).yyyy);r8.z=nativeValue40.z;
vec4 nativeValue41=((r8).xzxx)+((r8).xzxx);r6.xy=nativeValue41.xy;
vec4 nativeValue42=((r6).yyyy)+((r6).xxxx);r0.z=nativeValue42.z;
vec4 nativeValue43=sourceMin((r0).zzzz,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r7.z=nativeValue43.z;
vec4 nativeValue44=fma((r0).wwww,uintBitsToFloat(uvec4(0x42edcb6fu,0xbd8fc505u,0xc078ba30u,0xbe9a7bb3u)),uintBitsToFloat(uvec4(0xc1d9df36u,0x3e7219a8u,0x3f800000u,0x3e0ac040u)));r8.xyzw=nativeValue44.xyzw;
vec4 nativeValue45=fma((r8).xyxx,(r5).xxxx,(r8).zwzz);r6.xy=nativeValue45.xy;
vec4 nativeValue46=uintBitsToFloat(uvec4(greaterThanEqual((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x3e503687u,0x3f800000u,0x00000000u))))*0xffffffffu);r8.xyz=nativeValue46.xyz;
vec4 nativeValue47=uintBitsToFloat((floatBitsToUint((r8).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r8.xyz=nativeValue47.xyz;
vec4 nativeValue48=((r8).yzyy)+((r8).xyxx);r8.xy=nativeValue48.xy;
vec4 nativeValue49=((r8).xyxx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x00000000u,0x00000000u)));r8.xy=nativeValue49.xy;
vec4 nativeValue50=((r8).xyxx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x00000000u,0x00000000u)));r8.xy=nativeValue50.xy;
vec4 nativeValue51=fract((r8).xyxx);r8.xy=nativeValue51.xy;
vec4 nativeValue52=((r6).xyxx)*((r8).xyxx);r6.xy=nativeValue52.xy;
vec4 nativeValue53=((r6).xyxx)+((r6).xyxx);r6.xy=nativeValue53.xy;
vec4 nativeValue54=sourceSat(((r6).yyyy)+((r6).xxxx));r0.z=nativeValue54.z;
vec4 nativeValue55=((r0).zzzz)*(uintBitsToFloat(uvec4(0x43020000u,0x43020000u,0x43020000u,0x43020000u)));r0.z=nativeValue55.z;
vec4 nativeValue56=fma((r5).zzzz,(r5).yyyy,(r0).zzzz);r0.z=nativeValue56.z;
vec4 nativeValue57=((r0).zzzz)+(uintBitsToFloat(uvec4(0x41a00000u,0x41a00000u,0x41a00000u,0x41a00000u)));r7.w=nativeValue57.w;
vec4 nativeValue58=fma((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3ed70a3du,0x4903501du,0x3efae169u)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0xc8835016u,0x3f028f4bu)));r5.yzw=nativeValue58.yzw;
vec4 nativeValue59=uintBitsToFloat(uvec4(greaterThanEqual((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3f000000u,0x3f000011u,0x3f800000u))))*0xffffffffu);r8.xyzw=nativeValue59.xyzw;
vec4 nativeValue60=uintBitsToFloat((floatBitsToUint((r8).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r8.xyzw=nativeValue60.xyzw;
vec4 nativeValue61=((r8).yzwy)+((r8).xyzx);r6.xyz=nativeValue61.xyz;
vec4 nativeValue62=((r6).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r6.xyz=nativeValue62.xyz;
vec4 nativeValue63=((r6).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r6.xyz=nativeValue63.xyz;
vec4 nativeValue64=fract((r6).xyzx);r6.xyz=nativeValue64.xyz;
vec4 nativeValue65=((r5).yyzw)*((r6).xxyz);r5.yzw=nativeValue65.yzw;
vec4 nativeValue66=((r5).yyzy)*(uintBitsToFloat(uvec4(0x00000000u,0x40000000u,0x40000000u,0x00000000u)));r0.yz=nativeValue66.yz;
vec4 nativeValue67=((r0).zzzz)+((r0).yyyy);r0.y=nativeValue67.y;
vec4 nativeValue68=fma((r5).wwww,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r0).yyyy);r0.y=nativeValue68.y;
vec4 nativeValue69=sourceSat(fma((r8).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r0).yyyy));r0.y=nativeValue69.y;
vec4 nativeValue70=fma((r0).wwww,uintBitsToFloat(uvec4(0xbfc9b270u,0xbfc9b270u,0xbfc9b270u,0xbfc9b270u)),uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.z=nativeValue70.z;
vec4 nativeValue71=sourceSat(fma((r6).wwww,(r5).xxxx,(r0).zzzz));r0.z=nativeValue71.z;
vec4 nativeValue72=fma((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3ec1c023u,0x3e1039acu,0x00000000u)),uintBitsToFloat(uvec4(0x3f31fbc6u,0x3d9f9f88u,0x3c7ed202u,0x00000000u)));r5.xyz=nativeValue72.xyz;
vec4 nativeValue73=fma((r0).zzzz,(r5).xyzx,uintBitsToFloat(uvec4(0x3e9c0874u,0x3c2e8e1du,0x3b068ba0u,0x00000000u)));r5.xyz=nativeValue73.xyz;
vec4 nativeValue74=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000006u,0x00000006u,0x00000006u,0x00000006u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).xxxx));r0.x=nativeValue74.x;
uint nativeUavAddress75=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress75<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress75]=(r1).xyzw;
vec4 nativeValue76=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r1.xyzw=nativeValue76.xyzw;
uint nativeUavAddress77=(floatBitsToUint((r1).xxxx)).x;
if(nativeUavAddress77<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress77]=(r2).xyzw;
vec4 nativeValue78=(r3).zzzz;r5.w=nativeValue78.w;
uint nativeUavAddress79=(floatBitsToUint((r1).yyyy)).x;
if(nativeUavAddress79<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress79]=(r5).xyzw;
vec4 nativeValue80=(r3).wwww;r7.x=nativeValue80.x;
uint nativeUavAddress81=(floatBitsToUint((r1).zzzz)).x;
if(nativeUavAddress81<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress81]=(r7).xyzw;
vec4 nativeValue82=(r4).yyyz;r3.zw=nativeValue82.zw;
uint nativeUavAddress83=(floatBitsToUint((r1).wwww)).x;
if(nativeUavAddress83<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress83]=(r3).xyzw;
vec4 nativeValue84=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000005u,0x00000005u,0x00000005u,0x00000005u)))));r0.y=nativeValue84.y;
vec4 nativeValue85=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r4.yzw=nativeValue85.yzw;
uint nativeUavAddress86=(floatBitsToUint((r0).yyyy)).x;
if(nativeUavAddress86<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress86]=(r4).xyzw;
}
return;
}

void main(){d2SourceCompute();}
