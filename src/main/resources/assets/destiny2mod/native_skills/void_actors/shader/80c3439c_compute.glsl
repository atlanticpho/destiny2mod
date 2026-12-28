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
vec4 nativeValue11=sourceLoad_t0(floatBitsToUint((r0).wwww)).xyzw;r4.xyzw=nativeValue11.xyzw;
vec4 nativeValue12=sourceSat((r4).yyyy);r0.y=nativeValue12.y;
vec4 nativeValue13=fma((r0).yyyy,uintBitsToFloat(uvec4(0x3f2e147bu,0x405bd378u,0xbe7286b6u,0xc00f286bu)),uintBitsToFloat(uvec4(0x00000000u,0xc01bd378u,0x3fbca1b6u,0x3f800000u)));r5.xyzw=nativeValue13.xyzw;
vec4 nativeValue14=uintBitsToFloat(uvec4(greaterThanEqual((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3f624335u,0x3f800000u,0x00000000u))))*0xffffffffu);r6.xyz=nativeValue14.xyz;
vec4 nativeValue15=uintBitsToFloat((floatBitsToUint((r6).xyxz))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x3f800000u)))));r6.xyw=nativeValue15.xyw;
vec4 nativeValue16=((r6).ywwy)+((r6).xywx);r6.xyz=nativeValue16.xyz;
vec4 nativeValue17=((r6).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r6.xyz=nativeValue17.xyz;
vec4 nativeValue18=((r6).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r6.xyz=nativeValue18.xyz;
vec4 nativeValue19=fract((r6).xyzx);r6.xyz=nativeValue19.xyz;
vec4 nativeValue20=((r5).xxxy)*((r6).xxxy);r0.zw=nativeValue20.zw;
vec4 nativeValue21=((r0).zzzw)*(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x40000000u,0x40000000u)));r0.zw=nativeValue21.zw;
vec4 nativeValue22=((r0).wwww)+((r0).zzzz);r0.z=nativeValue22.z;
vec4 nativeValue23=fma((r6).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r0).zzzz);r0.z=nativeValue23.z;
vec4 nativeValue24=sourceSat(fma((r6).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r0).zzzz));r0.z=nativeValue24.z;
vec4 nativeValue25=fma((r0).zzzz,uintBitsToFloat(uvec4(0x409ccccdu,0x409ccccdu,0x409ccccdu,0x409ccccdu)),uintBitsToFloat(uvec4(0x3dcccccdu,0x3dcccccdu,0x3dcccccdu,0x3dcccccdu)));r6.x=nativeValue25.x;
vec4 nativeValue26=sourceSat((r3).xxxx);r0.z=nativeValue26.z;
vec4 nativeValue27=fma((r0).zzzz,uintBitsToFloat(uvec4(0x445fca6eu,0xc08b0514u,0xbfc0e10du,0x00000000u)),uintBitsToFloat(uvec4(0xc30f8788u,0x40c6f226u,0x407c2a30u,0x00000000u)));r7.xyz=nativeValue27.xyz;
vec4 nativeValue28=fma((r0).zzzz,uintBitsToFloat(uvec4(0xbfd4527au,0xc044586du,0xc056085bu,0x00000000u)),uintBitsToFloat(uvec4(0x3f800000u,0x3f09c3bdu,0x3f693ab4u,0x00000000u)));r8.xyz=nativeValue28.xyz;
vec4 nativeValue29=((r0).zzzz)*((r0).zzzz);r0.w=nativeValue29.w;
vec4 nativeValue30=fma((r7).xyzx,(r0).wwww,(r8).xyzx);r7.xyz=nativeValue30.xyz;
vec4 nativeValue31=uintBitsToFloat(uvec4(greaterThanEqual((r0).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x3dd93682u,0x3f170a3du,0x3f800000u))))*0xffffffffu);r8.xyzw=nativeValue31.xyzw;
vec4 nativeValue32=uintBitsToFloat((floatBitsToUint((r8).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r8.xyzw=nativeValue32.xyzw;
vec4 nativeValue33=((r8).yzwy)+((r8).xyzx);r8.xyz=nativeValue33.xyz;
vec4 nativeValue34=((r8).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r8.xyz=nativeValue34.xyz;
vec4 nativeValue35=((r8).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r8.xyz=nativeValue35.xyz;
vec4 nativeValue36=fract((r8).xyzx);r8.xyz=nativeValue36.xyz;
vec4 nativeValue37=((r7).xyzx)*((r8).xyzx);r7.xyz=nativeValue37.xyz;
vec4 nativeValue38=((r7).xyxx)+((r7).xyxx);r5.xy=nativeValue38.xy;
vec4 nativeValue39=((r5).yyyy)+((r5).xxxx);r5.x=nativeValue39.x;
vec4 nativeValue40=sourceSat(fma((r7).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r5).xxxx));r5.x=nativeValue40.x;
vec4 nativeValue41=(-((r5).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r6.y=nativeValue41.y;
vec4 nativeValue42=((r0).yyyy)*((r0).yyyy);r5.x=nativeValue42.x;
vec4 nativeValue43=sourceSat(fma((r5).zzzz,(r5).xxxx,(r5).wwww));r5.x=nativeValue43.x;
vec4 nativeValue44=fma((r5).xxxx,uintBitsToFloat(uvec4(0x3c23d70au,0x3c23d70au,0x3c23d70au,0x3c23d70au)),uintBitsToFloat(uvec4(0x3ba3d70au,0x3ba3d70au,0x3ba3d70au,0x3ba3d70au)));r5.x=nativeValue44.x;
vec4 nativeValue45=sourceSat((r1).wwww);r5.y=nativeValue45.y;
vec4 nativeValue46=fma((r5).yyyy,uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0xbf000000u,0xbf000000u)),uintBitsToFloat(uvec4(0x3fc00000u,0x3fc00000u,0x3fc00000u,0x3fc00000u)));r5.y=nativeValue46.y;
vec4 nativeValue47=((r5).yyyy)*((r5).xxxx);r5.x=nativeValue47.x;
vec4 nativeValue48=fma((r0).zzzz,uintBitsToFloat(uvec4(0x4110994fu,0xbcab367au,0x00000000u,0x3edede12u)),uintBitsToFloat(uvec4(0xc0e4dc3au,0xbf389f0eu,0x3f800000u,0x3e9d1373u)));r7.xyzw=nativeValue48.xyzw;
vec4 nativeValue49=fma((r7).xxyx,(r0).wwww,(r7).zzwz);r5.yz=nativeValue49.yz;
vec4 nativeValue50=uintBitsToFloat(uvec4(greaterThanEqual((r0).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x3f0147aeu,0x3f800000u,0x00000000u))))*0xffffffffu);r7.xyz=nativeValue50.xyz;
vec4 nativeValue51=uintBitsToFloat((floatBitsToUint((r7).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r7.xyz=nativeValue51.xyz;
vec4 nativeValue52=((r7).yzyy)+((r7).xyxx);r7.xy=nativeValue52.xy;
vec4 nativeValue53=((r7).xyxx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x00000000u,0x00000000u)));r7.xy=nativeValue53.xy;
vec4 nativeValue54=((r7).xyxx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x00000000u,0x00000000u)));r7.xy=nativeValue54.xy;
vec4 nativeValue55=fract((r7).xyxx);r7.xy=nativeValue55.xy;
vec4 nativeValue56=((r5).yyzy)*((r7).xxyx);r5.yz=nativeValue56.yz;
vec4 nativeValue57=((r5).yyzy)+((r5).yyzy);r5.yz=nativeValue57.yz;
vec4 nativeValue58=sourceSat(((r5).zzzz)+((r5).yyyy));r5.y=nativeValue58.y;
vec4 nativeValue59=fma((r5).yyyy,uintBitsToFloat(uvec4(0x3f733333u,0x3f733333u,0x3f733333u,0x3f733333u)),uintBitsToFloat(uvec4(0x3d4ccccdu,0x3d4ccccdu,0x3d4ccccdu,0x3d4ccccdu)));r5.y=nativeValue59.y;
vec4 nativeValue60=((r5).yyyy)*((r5).xxxx);r5.x=nativeValue60.x;
vec4 nativeValue61=sourceSat(fma((C_cb0[3]).xxxx,uintBitsToFloat(uvec4(0x3e4ccccdu,0x3e4ccccdu,0x3e4ccccdu,0x3e4ccccdu)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u))));r5.y=nativeValue61.y;
vec4 nativeValue62=fma((r5).yyyy,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)),uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r5.y=nativeValue62.y;
vec4 nativeValue63=((r5).yyyy)*((r5).xxxx);r6.z=nativeValue63.z;
vec4 nativeValue64=fma((r0).zzzz,uintBitsToFloat(uvec4(0x4183d254u,0x3ea8ca1du,0xbd18548bu,0xbeda7610u)),uintBitsToFloat(uvec4(0xc1366b52u,0xbe9a0f0au,0x3f800000u,0x3ecbbafeu)));r5.xyzw=nativeValue64.xyzw;
vec4 nativeValue65=fma((r5).xyxx,(r0).wwww,(r5).zwzz);r5.xy=nativeValue65.xy;
vec4 nativeValue66=uintBitsToFloat(uvec4(greaterThanEqual((r0).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x3ee147aeu,0x3f800000u,0x00000000u))))*0xffffffffu);r7.xyz=nativeValue66.xyz;
vec4 nativeValue67=uintBitsToFloat((floatBitsToUint((r7).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r7.xyz=nativeValue67.xyz;
vec4 nativeValue68=((r7).yyyz)+((r7).xxxy);r0.zw=nativeValue68.zw;
vec4 nativeValue69=((r0).zzzw)+(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x358637bdu,0x358637bdu)));r0.zw=nativeValue69.zw;
vec4 nativeValue70=((r0).zzzw)*(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f000000u,0x3f000000u)));r0.zw=nativeValue70.zw;
vec4 nativeValue71=fract((r0).zzzw);r0.zw=nativeValue71.zw;
vec4 nativeValue72=((r5).xxxy)*((r0).zzzw);r0.zw=nativeValue72.zw;
vec4 nativeValue73=((r0).zzzw)+((r0).zzzw);r0.zw=nativeValue73.zw;
vec4 nativeValue74=sourceSat(((r0).wwww)+((r0).zzzz));r0.z=nativeValue74.z;
vec4 nativeValue75=((r0).zzzz)*(uintBitsToFloat(uvec4(0x41200000u,0x41200000u,0x41200000u,0x41200000u)));r0.z=nativeValue75.z;
vec4 nativeValue76=sourceSat(((r1).wwww)*(uintBitsToFloat(uvec4(0x40400000u,0x40400000u,0x40400000u,0x40400000u))));r0.w=nativeValue76.w;
vec4 nativeValue77=fma((r0).wwww,uintBitsToFloat(uvec4(0xbfa5a5a0u,0xc052d2d0u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x4065a5a0u,0x3f800000u,0x00000000u,0x00000000u)));r5.xy=nativeValue77.xy;
vec4 nativeValue78=((r0).wwww)*((r0).wwww);r0.w=nativeValue78.w;
vec4 nativeValue79=sourceSat(fma((r5).xxxx,(r0).wwww,(r5).yyyy));r0.w=nativeValue79.w;
vec4 nativeValue80=fma((r0).yyyy,uintBitsToFloat(uvec4(0x3fc00000u,0x3fc00000u,0x3fc00000u,0x3fc00000u)),uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r0.y=nativeValue80.y;
vec4 nativeValue81=fma((r0).wwww,(r0).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue81.y;
vec4 nativeValue82=((r0).yyyy)*((r0).zzzz);r6.w=nativeValue82.w;
vec4 nativeValue83=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000005u,0x00000005u,0x00000005u,0x00000005u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).xxxx));r0.x=nativeValue83.x;
uint nativeUavAddress84=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress84<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress84]=(r1).xyzw;
vec4 nativeValue85=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r1.xyzw=nativeValue85.xyzw;
uint nativeUavAddress86=(floatBitsToUint((r1).xxxx)).x;
if(nativeUavAddress86<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress86]=(r2).xyzw;
uint nativeUavAddress87=(floatBitsToUint((r1).yyyy)).x;
if(nativeUavAddress87<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress87]=(r3).xyzw;
uint nativeUavAddress88=(floatBitsToUint((r1).zzzz)).x;
if(nativeUavAddress88<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress88]=(r6).xyzw;
uint nativeUavAddress89=(floatBitsToUint((r1).wwww)).x;
if(nativeUavAddress89<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress89]=(r4).xyzw;
}
return;
}

void main(){d2SourceCompute();}
