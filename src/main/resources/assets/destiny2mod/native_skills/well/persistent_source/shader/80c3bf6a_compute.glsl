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
vec4 nativeValue9=sourceLoad_t0(floatBitsToUint((r0).zzzz)).wxyz;r0.yzw=nativeValue9.yzw;
vec4 nativeValue10=sourceSat((r0).wwww);r3.x=nativeValue10.x;
vec4 nativeValue11=fma((r3).xxxx,uintBitsToFloat(uvec4(0x00000000u,0xbfa34f72u,0xc051a7b9u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0x40634f72u,0x3f800000u,0x00000000u)));r3.yz=nativeValue11.yz;
vec4 nativeValue12=((r3).xxxx)*((r3).xxxx);r3.x=nativeValue12.x;
vec4 nativeValue13=sourceSat(fma((r3).yyyy,(r3).xxxx,(r3).zzzz));r3.x=nativeValue13.x;
vec4 nativeValue14=fma((r3).xxxx,uintBitsToFloat(uvec4(0x3ba3d70au,0x3ba3d70au,0x3ba3d70au,0x3ba3d70au)),uintBitsToFloat(uvec4(0x3ba3d70au,0x3ba3d70au,0x3ba3d70au,0x3ba3d70au)));r3.x=nativeValue14.x;
vec4 nativeValue15=sourceSat((r1).wwww);r3.y=nativeValue15.y;
vec4 nativeValue16=fma((r3).yyyy,uintBitsToFloat(uvec4(0xc393d1ceu,0x3e473e25u,0x00000000u,0xc038290fu)),uintBitsToFloat(uvec4(0x42a899c5u,0x3f92cd6cu,0x00000000u,0x3fc49cedu)));r4.xyzw=nativeValue16.xyzw;
vec4 nativeValue17=((r3).yyyy)*((r3).yyyy);r3.z=nativeValue17.z;
vec4 nativeValue18=fma((r4).xyxx,(r3).zzzz,(r4).zwzz);r4.xy=nativeValue18.xy;
vec4 nativeValue19=uintBitsToFloat(uvec4(greaterThanEqual((r3).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3e503687u,0x3f800000u,0x00000000u))))*0xffffffffu);r5.xyz=nativeValue19.xyz;
vec4 nativeValue20=uintBitsToFloat((floatBitsToUint((r5).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r5.xyz=nativeValue20.xyz;
vec4 nativeValue21=((r5).yyyz)+((r5).xxxy);r4.zw=nativeValue21.zw;
vec4 nativeValue22=((r4).zzzw)+(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x358637bdu,0x358637bdu)));r4.zw=nativeValue22.zw;
vec4 nativeValue23=((r4).zzzw)*(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f000000u,0x3f000000u)));r4.zw=nativeValue23.zw;
vec4 nativeValue24=fract((r4).zzzw);r4.zw=nativeValue24.zw;
vec4 nativeValue25=((r4).xyxx)*((r4).zwzz);r4.xy=nativeValue25.xy;
vec4 nativeValue26=((r4).xyxx)+((r4).xyxx);r4.xy=nativeValue26.xy;
vec4 nativeValue27=sourceSat(((r4).yyyy)+((r4).xxxx));r3.w=nativeValue27.w;
vec4 nativeValue28=((r3).wwww)*((r3).xxxx);r3.x=nativeValue28.x;
vec4 nativeValue29=sourceSat(fma((C_cb0[7]).yyyy,uintBitsToFloat(uvec4(0x3e4ccccdu,0x3e4ccccdu,0x3e4ccccdu,0x3e4ccccdu)),uintBitsToFloat(uvec4(0xbf19999au,0xbf19999au,0xbf19999au,0xbf19999au))));r3.w=nativeValue29.w;
vec4 nativeValue30=fma((r3).wwww,uintBitsToFloat(uvec4(0x3f266666u,0x3f266666u,0x3f266666u,0x3f266666u)),uintBitsToFloat(uvec4(0x3eb33333u,0x3eb33333u,0x3eb33333u,0x3eb33333u)));r3.w=nativeValue30.w;
vec4 nativeValue31=((r3).wwww)*((r3).xxxx);r4.y=nativeValue31.y;
vec4 nativeValue32=fma((r3).yyyy,uintBitsToFloat(uvec4(0xc37a025eu,0xc0ab6777u,0x412354d0u,0xbf947ae1u)),uintBitsToFloat(uvec4(0x42994dddu,0x40926bc2u,0xc1a9be00u,0x40547ae1u)));r5.xyzw=nativeValue32.xyzw;
vec4 nativeValue33=fma((r3).yyyy,uintBitsToFloat(uvec4(0xbea9ac9bu,0xbfaec669u,0x413c57e7u,0xc04a3d71u)),uintBitsToFloat(uvec4(0x00000000u,0x3f91162bu,0xbf430b5bu,0x3f800000u)));r6.xyzw=nativeValue33.xyzw;
vec4 nativeValue34=fma((r5).wxyz,(r3).zzzz,(r6).wxyz);r5.xyzw=nativeValue34.xyzw;
vec4 nativeValue35=uintBitsToFloat(uvec4(greaterThanEqual((r3).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3e503687u,0x3f34e821u,0x3f800000u))))*0xffffffffu);r3.xyzw=nativeValue35.xyzw;
vec4 nativeValue36=uintBitsToFloat((floatBitsToUint((r3).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r3.xyzw=nativeValue36.xyzw;
vec4 nativeValue37=((r3).yzwy)+((r3).xyzx);r3.xyz=nativeValue37.xyz;
vec4 nativeValue38=((r3).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r3.xyz=nativeValue38.xyz;
vec4 nativeValue39=((r3).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r3.xyz=nativeValue39.xyz;
vec4 nativeValue40=fract((r3).xyzx);r3.xyz=nativeValue40.xyz;
vec4 nativeValue41=((r5).yzwy)*((r3).xyzx);r3.xyz=nativeValue41.xyz;
vec4 nativeValue42=((r3).xyxx)+((r3).xyxx);r3.xy=nativeValue42.xy;
vec4 nativeValue43=((r3).yyyy)+((r3).xxxx);r3.x=nativeValue43.x;
vec4 nativeValue44=sourceSat(fma((r3).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r3).xxxx));r3.x=nativeValue44.x;
vec4 nativeValue45=((r3).xxxx)*(uintBitsToFloat(uvec4(0x41a00000u,0x41a00000u,0x41a00000u,0x41a00000u)));r3.x=nativeValue45.x;
vec4 nativeValue46=sourceSat((C_cb0[3]).xxxx);r3.y=nativeValue46.y;
vec4 nativeValue47=fma((r3).yyyy,uintBitsToFloat(uvec4(0xbf6d096cu,0xbf6d096cu,0xbf6d096cu,0xbf6d096cu)),uintBitsToFloat(uvec4(0x3ff684b6u,0x3ff684b6u,0x3ff684b6u,0x3ff684b6u)));r3.z=nativeValue47.z;
vec4 nativeValue48=((r3).yyyy)*((r3).yyyy);r3.y=nativeValue48.y;
vec4 nativeValue49=((r3).yyyy)*((r3).zzzz);r3.y=nativeValue49.y;
vec4 nativeValue50=sourceMin((r3).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r3.y=nativeValue50.y;
vec4 nativeValue51=fma((r3).yyyy,uintBitsToFloat(uvec4(0x3fc00000u,0x3fc00000u,0x3fc00000u,0x3fc00000u)),uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r3.y=nativeValue51.y;
vec4 nativeValue52=((r3).yyyy)*((r3).xxxx);r4.z=nativeValue52.z;
vec4 nativeValue53=sourceSat((r5).xxxx);r5.x=nativeValue53.x;
vec4 nativeValue54=sourceSat((C_cb0[4]).xxxx);r3.x=nativeValue54.x;
vec4 nativeValue55=fma((r5).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3e16d224u,0x3e93d4aeu)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f021d54u,0x3d3f748cu)));r3.yzw=nativeValue55.yzw;
vec4 nativeValue56=fma((r3).xxxx,(r3).yzwy,uintBitsToFloat(uvec4(0x3f800000u,0x3ddf8ca8u,0x3e5022ddu,0x00000000u)));r3.xyz=nativeValue56.xyz;
vec4 nativeValue57=uintBitsToFloat((floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx))<<(floatBitsToUint(uintBitsToFloat(uvec4(0x00000002u,0x00000002u,0x00000002u,0x00000002u)))&uvec4(31u)));r5.x=nativeValue57.x;
vec4 nativeValue58=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint((r5).xxxx)));r0.x=nativeValue58.x;
uint nativeUavAddress59=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress59<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress59]=(r1).xyzw;
vec4 nativeValue60=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000000u)))));r1.xyz=nativeValue60.xyz;
uint nativeUavAddress61=(floatBitsToUint((r1).xxxx)).x;
if(nativeUavAddress61<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress61]=(r2).xyzw;
vec4 nativeValue62=(r0).yyyy;r3.w=nativeValue62.w;
uint nativeUavAddress63=(floatBitsToUint((r1).yyyy)).x;
if(nativeUavAddress63<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress63]=(r3).xyzw;
vec4 nativeValue64=(r0).zzzw;r4.xw=nativeValue64.xw;
uint nativeUavAddress65=(floatBitsToUint((r1).zzzz)).x;
if(nativeUavAddress65<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress65]=(r4).xyzw;
}
return;
}

void main(){d2SourceCompute();}
