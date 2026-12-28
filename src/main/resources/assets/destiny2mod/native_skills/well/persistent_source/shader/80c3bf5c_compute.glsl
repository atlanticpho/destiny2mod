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
vec4 nativeValue11=sourceLoad_t0(floatBitsToUint((r0).wwww)).yzxw;r4.z=nativeValue11.z;
vec4 nativeValue12=sourceSat((r3).wwww);r0.y=nativeValue12.y;
vec4 nativeValue13=fma((r0).yyyy,uintBitsToFloat(uvec4(0x43d7a547u,0x3f400000u,0xbca6cc1du,0x00000000u)),uintBitsToFloat(uvec4(0xc2ad4794u,0x3e800000u,0x3e118b93u,0x00000000u)));r5.xyz=nativeValue13.xyz;
vec4 nativeValue14=fma((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0xc0047dbfu,0xbeba9e6fu)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f800000u,0x3e788aceu)));r0.zw=nativeValue14.zw;
vec4 nativeValue15=((r0).yyyy)*((r0).yyyy);r6.x=nativeValue15.x;
vec4 nativeValue16=fma((r5).xxxz,(r6).xxxx,(r0).zzzw);r0.zw=nativeValue16.zw;
vec4 nativeValue17=uintBitsToFloat(uvec4(greaterThanEqual((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3e12c5e3u,0x3f800000u,0x00000000u))))*0xffffffffu);r6.xyz=nativeValue17.xyz;
vec4 nativeValue18=uintBitsToFloat((floatBitsToUint((r6).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r6.xyz=nativeValue18.xyz;
vec4 nativeValue19=((r6).yzyy)+((r6).xyxx);r6.xy=nativeValue19.xy;
vec4 nativeValue20=((r6).xyxx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x00000000u,0x00000000u)));r6.xy=nativeValue20.xy;
vec4 nativeValue21=((r6).xyxx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x00000000u,0x00000000u)));r6.xy=nativeValue21.xy;
vec4 nativeValue22=fract((r6).xyxx);r6.xy=nativeValue22.xy;
vec4 nativeValue23=((r0).zzwz)*((r6).xxyx);r0.yz=nativeValue23.yz;
vec4 nativeValue24=((r0).yyzy)+((r0).yyzy);r0.yz=nativeValue24.yz;
vec4 nativeValue25=sourceSat(((r0).zzzz)+((r0).yyyy));r0.y=nativeValue25.y;
vec4 nativeValue26=fma((r0).yyyy,uintBitsToFloat(uvec4(0x3ba3d70au,0x3ba3d70au,0x3ba3d70au,0x3ba3d70au)),uintBitsToFloat(uvec4(0x3ba3d70au,0x3ba3d70au,0x3ba3d70au,0x3ba3d70au)));r0.y=nativeValue26.y;
vec4 nativeValue27=sourceSat((r1).wwww);r0.z=nativeValue27.z;
vec4 nativeValue28=fma((r0).zzzz,uintBitsToFloat(uvec4(0xc14b3896u,0x41a4610du,0x00000000u,0x420525a7u)),uintBitsToFloat(uvec4(0x41249beau,0xc23ddb9du,0x00000000u,0xc0cbd480u)));r6.xyzw=nativeValue28.xyzw;
vec4 nativeValue29=((r0).zzzz)*((r0).zzzz);r0.w=nativeValue29.w;
vec4 nativeValue30=fma((r6).xyxx,(r0).wwww,(r6).zwzz);r6.xy=nativeValue30.xy;
vec4 nativeValue31=uintBitsToFloat(uvec4(greaterThanEqual((r0).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x3f0a3d71u,0x3f800000u,0x00000000u))))*0xffffffffu);r7.xyz=nativeValue31.xyz;
vec4 nativeValue32=uintBitsToFloat((floatBitsToUint((r7).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r7.xyz=nativeValue32.xyz;
vec4 nativeValue33=((r7).yyyz)+((r7).xxxy);r6.zw=nativeValue33.zw;
vec4 nativeValue34=((r6).zzzw)+(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x358637bdu,0x358637bdu)));r6.zw=nativeValue34.zw;
vec4 nativeValue35=((r6).zzzw)*(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f000000u,0x3f000000u)));r6.zw=nativeValue35.zw;
vec4 nativeValue36=fract((r6).zzzw);r6.zw=nativeValue36.zw;
vec4 nativeValue37=((r6).xyxx)*((r6).zwzz);r6.xy=nativeValue37.xy;
vec4 nativeValue38=((r6).xyxx)+((r6).xyxx);r6.xy=nativeValue38.xy;
vec4 nativeValue39=sourceSat(((r6).yyyy)+((r6).xxxx));r6.x=nativeValue39.x;
vec4 nativeValue40=((r0).yyyy)*((r6).xxxx);r0.y=nativeValue40.y;
vec4 nativeValue41=sourceSat(fma((C_cb0[7]).yyyy,uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)),uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0xbf000000u,0xbf000000u))));r6.x=nativeValue41.x;
vec4 nativeValue42=fma((r6).xxxx,uintBitsToFloat(uvec4(0x3f400000u,0x3f400000u,0x3f400000u,0x3f400000u)),uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)));r6.x=nativeValue42.x;
vec4 nativeValue43=((r0).yyyy)*((r6).xxxx);r5.z=nativeValue43.z;
vec4 nativeValue44=sourceSat((r4).zzzz);r0.y=nativeValue44.y;
vec4 nativeValue45=fma((r0).yyyy,uintBitsToFloat(uvec4(0x3d8794eau,0x41acec4au,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0xc1a4ec4au,0x00000000u,0x00000000u)));r6.xy=nativeValue45.xy;
vec4 nativeValue46=uintBitsToFloat(uvec4(greaterThanEqual((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3f74e821u,0x3f800000u,0x00000000u))))*0xffffffffu);r7.xyz=nativeValue46.xyz;
vec4 nativeValue47=uintBitsToFloat((floatBitsToUint((r7).xyxz))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x3f800000u)))));r7.xyw=nativeValue47.xyw;
vec4 nativeValue48=((r7).ywwy)+((r7).xywx);r7.xyz=nativeValue48.xyz;
vec4 nativeValue49=((r7).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r7.xyz=nativeValue49.xyz;
vec4 nativeValue50=((r7).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r7.xyz=nativeValue50.xyz;
vec4 nativeValue51=fract((r7).xyzx);r7.xyz=nativeValue51.xyz;
vec4 nativeValue52=((r6).xyxx)*((r7).xyxx);r6.xy=nativeValue52.xy;
vec4 nativeValue53=((r6).xyxx)*(uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x00000000u,0x00000000u)));r6.xy=nativeValue53.xy;
vec4 nativeValue54=((r6).yyyy)+((r6).xxxx);r0.y=nativeValue54.y;
vec4 nativeValue55=fma((r7).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r0).yyyy);r0.y=nativeValue55.y;
vec4 nativeValue56=sourceSat(fma((r7).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r0).yyyy));r0.y=nativeValue56.y;
vec4 nativeValue57=fma((r0).yyyy,uintBitsToFloat(uvec4(0x43020000u,0x43020000u,0x43020000u,0x43020000u)),uintBitsToFloat(uvec4(0x41a00000u,0x41a00000u,0x41a00000u,0x41a00000u)));r0.y=nativeValue57.y;
vec4 nativeValue58=fma((r0).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x40ad7798u,0x3e12bd3cu,0xbf947ae1u)),uintBitsToFloat(uvec4(0x00000000u,0xc0b5407fu,0x3f888167u,0x40547ae1u)));r6.xyzw=nativeValue58.xyzw;
vec4 nativeValue59=fma((r0).zzzz,uintBitsToFloat(uvec4(0x42480000u,0x3e7177a7u,0xc0268b9cu,0xc04a3d71u)),uintBitsToFloat(uvec4(0x00000000u,0x3f7f5c8eu,0x3fb23e32u,0x3f800000u)));r7.xyzw=nativeValue59.xyzw;
vec4 nativeValue60=fma((r6).wxyz,(r0).wwww,(r7).wxyz);r6.xyzw=nativeValue60.xyzw;
vec4 nativeValue61=uintBitsToFloat(uvec4(greaterThanEqual((r0).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x3ca3d70au,0x3eed39fcu,0x3f800000u))))*0xffffffffu);r7.xyzw=nativeValue61.xyzw;
vec4 nativeValue62=uintBitsToFloat((floatBitsToUint((r7).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r7.xyzw=nativeValue62.xyzw;
vec4 nativeValue63=((r7).yzwy)+((r7).xyzx);r7.xyz=nativeValue63.xyz;
vec4 nativeValue64=((r7).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r7.xyz=nativeValue64.xyz;
vec4 nativeValue65=((r7).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r7.xyz=nativeValue65.xyz;
vec4 nativeValue66=fract((r7).xyzx);r7.xyz=nativeValue66.xyz;
vec4 nativeValue67=((r6).yyzw)*((r7).xxyz);r6.yzw=nativeValue67.yzw;
vec4 nativeValue68=((r6).yyyz)+((r6).yyyz);r0.zw=nativeValue68.zw;
vec4 nativeValue69=((r0).wwww)+((r0).zzzz);r0.z=nativeValue69.z;
vec4 nativeValue70=sourceSat(fma((r6).wwww,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r0).zzzz));r0.z=nativeValue70.z;
vec4 nativeValue71=((r0).zzzz)*((r0).yyyy);r0.y=nativeValue71.y;
vec4 nativeValue72=sourceSat((C_cb0[5]).xxxx);r0.z=nativeValue72.z;
vec4 nativeValue73=fma((r0).zzzz,uintBitsToFloat(uvec4(0x42c7cccdu,0x42c7cccdu,0x42c7cccdu,0x42c7cccdu)),uintBitsToFloat(uvec4(0x3dcccccdu,0x3dcccccdu,0x3dcccccdu,0x3dcccccdu)));r0.z=nativeValue73.z;
vec4 nativeValue74=((r0).zzzz)*((r0).yyyy);r5.w=nativeValue74.w;
vec4 nativeValue75=sourceSat((r6).xxxx);r6.x=nativeValue75.x;
vec4 nativeValue76=sourceSat((C_cb0[6]).xxxx);r0.y=nativeValue76.y;
vec4 nativeValue77=fma((r6).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x3e16d224u,0x3e93d4aeu,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0x3f021d54u,0x3d3f748cu,0x00000000u)));r6.xyz=nativeValue77.xyz;
vec4 nativeValue78=fma((r0).yyyy,(r6).xyzx,uintBitsToFloat(uvec4(0x3f800000u,0x3ddf8ca8u,0x3e5022ddu,0x00000000u)));r6.xyz=nativeValue78.xyz;
vec4 nativeValue79=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000005u,0x00000005u,0x00000005u,0x00000005u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).xxxx));r0.x=nativeValue79.x;
uint nativeUavAddress80=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress80<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress80]=(r1).xyzw;
vec4 nativeValue81=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r1.xyzw=nativeValue81.xyzw;
uint nativeUavAddress82=(floatBitsToUint((r1).xxxx)).x;
if(nativeUavAddress82<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress82]=(r2).xyzw;
vec4 nativeValue83=(r3).xxxx;r6.w=nativeValue83.w;
uint nativeUavAddress84=(floatBitsToUint((r1).yyyy)).x;
if(nativeUavAddress84<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress84]=(r6).xyzw;
vec4 nativeValue85=(r3).yyyy;r5.x=nativeValue85.x;
uint nativeUavAddress86=(floatBitsToUint((r1).zzzz)).x;
if(nativeUavAddress86<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress86]=(r5).xyzw;
vec4 nativeValue87=(r3).zwzz;r4.xy=nativeValue87.xy;
vec4 nativeValue88=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r4.w=nativeValue88.w;
uint nativeUavAddress89=(floatBitsToUint((r1).wwww)).x;
if(nativeUavAddress89<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress89]=(r4).xyzw;
}
return;
}

void main(){d2SourceCompute();}
