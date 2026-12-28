#version 430
layout(local_size_x=64,local_size_y=1,local_size_z=1)in;
uniform vec4 C_cb0[3];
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
vec4 nativeValue0=(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)))+((C_cb0[0]).xxxx);r0.x=nativeValue0.x;
vec4 nativeValue1=uintBitsToFloat(sourceFtou((r0).xxxx));r0.x=nativeValue1.x;
vec4 nativeValue2=uintBitsToFloat(uvec4(lessThan(floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx),floatBitsToUint((r0).xxxx)))*0xffffffffu);r0.x=nativeValue2.x;
if(floatBitsToUint((r0).xxxx).x!=0u){
vec4 nativeValue3=uintBitsToFloat(sourceFtou((C_cb0[2]).xxxx));r0.x=nativeValue3.x;
vec4 nativeValue4=uintBitsToFloat(sourceFtou((C_cb0[1]).xxxx));r0.y=nativeValue4.y;
vec4 nativeValue5=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000005u,0x00000005u,0x00000005u,0x00000005u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).yyyy));r0.y=nativeValue5.y;
vec4 nativeValue6=sourceLoad_t0(floatBitsToUint((r0).yyyy)).xyzw;r1.xyzw=nativeValue6.xyzw;
vec4 nativeValue7=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r2.xyzw=nativeValue7.xyzw;
vec4 nativeValue8=sourceLoad_t0(floatBitsToUint((r2).xxxx)).xyzw;r3.xyzw=nativeValue8.xyzw;
vec4 nativeValue9=sourceLoad_t0(floatBitsToUint((r2).yyyy)).xzwy;r4.xyzw=nativeValue9.xyzw;
vec4 nativeValue10=sourceLoad_t0(floatBitsToUint((r2).zzzz)).xyzw;r5.xyzw=nativeValue10.xyzw;
vec4 nativeValue11=sourceLoad_t0(floatBitsToUint((r2).wwww)).yzwx;r2.xw=nativeValue11.xw;
vec4 nativeValue12=sourceSat((r3).wwww);r0.y=nativeValue12.y;
vec4 nativeValue13=fma((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x40dba07du,0x41095adfu)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0xc16f83ebu,0xbef4e63au)));r0.zw=nativeValue13.zw;
vec4 nativeValue14=((r0).yyyy)*((r0).yyyy);r6.x=nativeValue14.x;
vec4 nativeValue15=fma((r0).zzzz,(r6).xxxx,(r0).wwww);r0.z=nativeValue15.z;
vec4 nativeValue16=uintBitsToFloat(uvec4(greaterThanEqual((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3ec92a0fu,0x3f800000u,0x00000000u))))*0xffffffffu);r6.xyz=nativeValue16.xyz;
vec4 nativeValue17=uintBitsToFloat((floatBitsToUint((r6).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r6.xyz=nativeValue17.xyz;
vec4 nativeValue18=((r6).yyyz)+((r6).xxxy);r0.yw=nativeValue18.yw;
vec4 nativeValue19=((r0).yyyw)+(uintBitsToFloat(uvec4(0x00000000u,0x358637bdu,0x00000000u,0x358637bdu)));r0.yw=nativeValue19.yw;
vec4 nativeValue20=((r0).yyyw)*(uintBitsToFloat(uvec4(0x00000000u,0x3f000000u,0x00000000u,0x3f000000u)));r0.yw=nativeValue20.yw;
vec4 nativeValue21=fract((r0).ywyy);r6.xy=nativeValue21.xy;
vec4 nativeValue22=((r0).zzzz)*((r6).yyyy);r6.z=nativeValue22.z;
vec4 nativeValue23=((r6).xxzx)+((r6).xxzx);r0.yz=nativeValue23.yz;
vec4 nativeValue24=((r0).zzzz)+((r0).yyyy);r0.y=nativeValue24.y;
vec4 nativeValue25=sourceSat((r0).yyyy);r6.xyz=nativeValue25.xyz;
vec4 nativeValue26=sourceSat((r4).zzzz);r0.y=nativeValue26.y;
vec4 nativeValue27=fma((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3e95da8cu,0x40871c71u)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0xc04e38e3u)));r0.zw=nativeValue27.zw;
vec4 nativeValue28=uintBitsToFloat(uvec4(greaterThanEqual((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3f51eb85u,0x3f800000u,0x00000000u))))*0xffffffffu);r7.xyz=nativeValue28.xyz;
vec4 nativeValue29=uintBitsToFloat((floatBitsToUint((r7).xyxz))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x3f800000u)))));r7.xyw=nativeValue29.xyw;
vec4 nativeValue30=((r7).ywwy)+((r7).xywx);r7.xyz=nativeValue30.xyz;
vec4 nativeValue31=((r7).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r7.xyz=nativeValue31.xyz;
vec4 nativeValue32=((r7).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r7.xyz=nativeValue32.xyz;
vec4 nativeValue33=fract((r7).xyzx);r7.xyz=nativeValue33.xyz;
vec4 nativeValue34=((r0).zzwz)*((r7).xxyx);r0.yz=nativeValue34.yz;
vec4 nativeValue35=((r0).yyzy)*(uintBitsToFloat(uvec4(0x00000000u,0x40000000u,0x40000000u,0x00000000u)));r0.yz=nativeValue35.yz;
vec4 nativeValue36=((r0).zzzz)+((r0).yyyy);r0.y=nativeValue36.y;
vec4 nativeValue37=fma((r7).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r0).yyyy);r0.y=nativeValue37.y;
vec4 nativeValue38=sourceSat(fma((r7).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r0).yyyy));r0.y=nativeValue38.y;
vec4 nativeValue39=fma((r0).yyyy,uintBitsToFloat(uvec4(0x3d851eb9u,0x3d851eb9u,0x3d851eb9u,0x3d851eb9u)),uintBitsToFloat(uvec4(0x3c23d70au,0x3c23d70au,0x3c23d70au,0x3c23d70au)));r7.z=nativeValue39.z;
vec4 nativeValue40=sourceSat((r5).xxxx);r0.y=nativeValue40.y;
vec4 nativeValue41=fma((r0).yyyy,uintBitsToFloat(uvec4(0x3e19999au,0x3e19999au,0x3e19999au,0x3e19999au)),uintBitsToFloat(uvec4(0x3dcccccdu,0x3dcccccdu,0x3dcccccdu,0x3dcccccdu)));r7.w=nativeValue41.w;
vec4 nativeValue42=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000007u,0x00000007u,0x00000007u,0x00000007u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).xxxx));r0.x=nativeValue42.x;
uint nativeUavAddress43=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress43<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress43]=(r1).xyzw;
vec4 nativeValue44=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r1.xyzw=nativeValue44.xyzw;
uint nativeUavAddress45=(floatBitsToUint((r1).xxxx)).x;
if(nativeUavAddress45<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress45]=(r3).xyzw;
vec4 nativeValue46=(r4).xxxx;r6.w=nativeValue46.w;
uint nativeUavAddress47=(floatBitsToUint((r1).yyyy)).x;
if(nativeUavAddress47<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress47]=(r6).xyzw;
vec4 nativeValue48=(r4).wyww;r7.xy=nativeValue48.xy;
uint nativeUavAddress49=(floatBitsToUint((r1).zzzz)).x;
if(nativeUavAddress49<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress49]=(r7).xyzw;
vec4 nativeValue50=(r2).xxxx;r4.x=nativeValue50.x;
vec4 nativeValue51=(r5).xxxx;r4.w=nativeValue51.w;
uint nativeUavAddress52=(floatBitsToUint((r1).wwww)).x;
if(nativeUavAddress52<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress52]=(r4).xyzw;
vec4 nativeValue53=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000005u,0x00000006u,0x00000000u)))));r0.yz=nativeValue53.yz;
vec4 nativeValue54=(r5).yzwy;r2.xyz=nativeValue54.xyz;
uint nativeUavAddress55=(floatBitsToUint((r0).yyyy)).x;
if(nativeUavAddress55<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress55]=(r2).xyzw;
vec4 nativeValue56=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r4.yzw=nativeValue56.yzw;
uint nativeUavAddress57=(floatBitsToUint((r0).zzzz)).x;
if(nativeUavAddress57<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress57]=(r4).xyzw;
}
return;
}

void main(){d2SourceCompute();}
