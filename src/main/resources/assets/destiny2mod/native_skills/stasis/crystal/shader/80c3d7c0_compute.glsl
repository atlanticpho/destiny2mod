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
vec4 nativeValue9=sourceLoad_t0(floatBitsToUint((r2).yyyy)).zwxy;r4.xy=nativeValue9.xy;
vec4 nativeValue10=sourceLoad_t0(floatBitsToUint((r2).zzzz)).zwxy;r5.xyzw=nativeValue10.xyzw;
vec4 nativeValue11=sourceLoad_t0(floatBitsToUint((r2).wwww)).zwxy;r2.xyzw=nativeValue11.xyzw;
vec4 nativeValue12=sourceSat((r5).wyww);r6.xy=nativeValue12.xy;
vec4 nativeValue13=sourceSat((r3).wwww);r0.y=nativeValue13.y;
vec4 nativeValue14=fma((r0).yyyy,uintBitsToFloat(uvec4(0xc0a7e2d0u,0x3d80e0ebu,0x40a80000u,0x3f7c891au)),uintBitsToFloat(uvec4(0xc100241cu,0xbf126ecau,0x00000000u,0x3f05c982u)));r7.xyzw=nativeValue14.xyzw;
vec4 nativeValue15=((r0).yyyy)*((r0).yyyy);r0.z=nativeValue15.z;
vec4 nativeValue16=fma((r7).xyxx,(r0).zzzz,(r7).zwzz);r7.xy=nativeValue16.xy;
vec4 nativeValue17=uintBitsToFloat(uvec4(greaterThanEqual((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3e6b851fu,0x3f800000u,0x00000000u))))*0xffffffffu);r8.xyz=nativeValue17.xyz;
vec4 nativeValue18=uintBitsToFloat((floatBitsToUint((r8).xyxz))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x3f800000u)))));r8.xyw=nativeValue18.xyw;
vec4 nativeValue19=((r8).ywwy)+((r8).xywx);r8.xyz=nativeValue19.xyz;
vec4 nativeValue20=((r8).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r8.xyz=nativeValue20.xyz;
vec4 nativeValue21=((r8).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r8.xyz=nativeValue21.xyz;
vec4 nativeValue22=fract((r8).xyzx);r8.xyz=nativeValue22.xyz;
vec4 nativeValue23=((r7).xyxx)*((r8).xyxx);r7.xy=nativeValue23.xy;
vec4 nativeValue24=((r7).xyxx)*(uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x00000000u,0x00000000u)));r7.xy=nativeValue24.xy;
vec4 nativeValue25=((r7).yyyy)+((r7).xxxx);r0.w=nativeValue25.w;
vec4 nativeValue26=fma((r8).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r0).wwww);r0.w=nativeValue26.w;
vec4 nativeValue27=sourceSat(fma((r8).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r0).wwww));r7.z=nativeValue27.z;
vec4 nativeValue28=fma((r0).yyyy,uintBitsToFloat(uvec4(0x41031670u,0x3ea685bau,0x40accccdu,0x3fb744ccu)),uintBitsToFloat(uvec4(0xc13e7418u,0xbf9a148cu,0x00000000u,0x3ee4b945u)));r8.xyzw=nativeValue28.xyzw;
vec4 nativeValue29=fma((r8).xyxx,(r0).zzzz,(r8).zwzz);r8.xy=nativeValue29.xy;
vec4 nativeValue30=uintBitsToFloat(uvec4(greaterThanEqual((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3e851eb8u,0x3f800000u,0x00000000u))))*0xffffffffu);r9.xyz=nativeValue30.xyz;
vec4 nativeValue31=uintBitsToFloat((floatBitsToUint((r9).xyxz))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x3f800000u)))));r9.xyw=nativeValue31.xyw;
vec4 nativeValue32=((r9).ywwy)+((r9).xywx);r9.xyz=nativeValue32.xyz;
vec4 nativeValue33=((r9).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r9.xyz=nativeValue33.xyz;
vec4 nativeValue34=((r9).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r9.xyz=nativeValue34.xyz;
vec4 nativeValue35=fract((r9).xyzx);r9.xyz=nativeValue35.xyz;
vec4 nativeValue36=((r8).xyxx)*((r9).xyxx);r8.xy=nativeValue36.xy;
vec4 nativeValue37=((r8).xyxx)*(uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x00000000u,0x00000000u)));r8.xy=nativeValue37.xy;
vec4 nativeValue38=((r8).yyyy)+((r8).xxxx);r0.w=nativeValue38.w;
vec4 nativeValue39=fma((r9).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r0).wwww);r0.w=nativeValue39.w;
vec4 nativeValue40=sourceSat(fma((r9).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r0).wwww));r0.w=nativeValue40.w;
vec4 nativeValue41=fma((r0).wwww,uintBitsToFloat(uvec4(0xbdcccccdu,0xbdcccccdu,0xbdcccccdu,0xbdcccccdu)),uintBitsToFloat(uvec4(0x3e4ccccdu,0x3e4ccccdu,0x3e4ccccdu,0x3e4ccccdu)));r8.y=nativeValue41.y;
vec4 nativeValue42=fma((r6).xyxx,uintBitsToFloat(uvec4(0x3ee66668u,0x3e19999au,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x3f400000u,0x3dcccccdu,0x00000000u,0x00000000u)));r7.xy=nativeValue42.xy;
vec4 nativeValue43=((r6).xxxx)+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.w=nativeValue43.w;
vec4 nativeValue44=fma((r0).yyyy,uintBitsToFloat(uvec4(0xc1db7a98u,0x3f0b1ee2u,0x40c00000u,0x3fbf9dd4u)),uintBitsToFloat(uvec4(0xc0cf684fu,0xbfc37e89u,0x00000000u,0x3ef944edu)));r9.xyzw=nativeValue44.xyzw;
vec4 nativeValue45=fma((r9).xyxx,(r0).zzzz,(r9).zwzz);r9.xy=nativeValue45.xy;
vec4 nativeValue46=uintBitsToFloat(uvec4(greaterThanEqual((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3e3851ecu,0x3f800000u,0x00000000u))))*0xffffffffu);r10.xyz=nativeValue46.xyz;
vec4 nativeValue47=uintBitsToFloat((floatBitsToUint((r10).xyxz))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x3f800000u)))));r10.xyw=nativeValue47.xyw;
vec4 nativeValue48=((r10).ywwy)+((r10).xywx);r10.xyz=nativeValue48.xyz;
vec4 nativeValue49=((r10).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r10.xyz=nativeValue49.xyz;
vec4 nativeValue50=((r10).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r10.xyz=nativeValue50.xyz;
vec4 nativeValue51=fract((r10).xyzx);r10.xyz=nativeValue51.xyz;
vec4 nativeValue52=((r9).xyxx)*((r10).xyxx);r9.xy=nativeValue52.xy;
vec4 nativeValue53=((r9).xyxx)*(uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x00000000u,0x00000000u)));r9.xy=nativeValue53.xy;
vec4 nativeValue54=((r9).yyyy)+((r9).xxxx);r6.x=nativeValue54.x;
vec4 nativeValue55=fma((r10).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r6).xxxx);r6.x=nativeValue55.x;
vec4 nativeValue56=sourceSat(fma((r10).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r6).xxxx));r6.x=nativeValue56.x;
vec4 nativeValue57=((r0).wwww)*((r6).xxxx);r9.x=nativeValue57.x;
vec4 nativeValue58=fma((r0).yyyy,uintBitsToFloat(uvec4(0xc29cf5d6u,0x3fe52ddcu,0xbdd79421u,0x3e544999u)),uintBitsToFloat(uvec4(0x40ba8efcu,0xc03fa212u,0x3f800000u,0x3f7f1a2au)));r10.xyzw=nativeValue58.xyzw;
vec4 nativeValue59=fma((r10).xxxy,(r0).zzzz,(r10).zzzw);r0.zw=nativeValue59.zw;
vec4 nativeValue60=uintBitsToFloat(uvec4(greaterThanEqual((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3d317df2u,0x3f800000u,0x00000000u))))*0xffffffffu);r10.xyz=nativeValue60.xyz;
vec4 nativeValue61=uintBitsToFloat((floatBitsToUint((r10).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r10.xyz=nativeValue61.xyz;
vec4 nativeValue62=((r10).yzyy)+((r10).xyxx);r10.xy=nativeValue62.xy;
vec4 nativeValue63=((r10).xyxx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x00000000u,0x00000000u)));r10.xy=nativeValue63.xy;
vec4 nativeValue64=((r10).xyxx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x00000000u,0x00000000u)));r10.xy=nativeValue64.xy;
vec4 nativeValue65=fract((r10).xyxx);r10.xy=nativeValue65.xy;
vec4 nativeValue66=((r0).zzwz)*((r10).xxyx);r0.yz=nativeValue66.yz;
vec4 nativeValue67=((r0).yyzy)+((r0).yyzy);r0.yz=nativeValue67.yz;
vec4 nativeValue68=sourceSat(((r0).zzzz)+((r0).yyyy));r9.y=nativeValue68.y;
vec4 nativeValue69=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x0000000au,0x0000000au,0x0000000au,0x0000000au)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).xxxx));r0.x=nativeValue69.x;
vec4 nativeValue70=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r7.w=nativeValue70.w;
uint nativeUavAddress71=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress71<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress71]=(r7).xxzw;
vec4 nativeValue72=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r10.xyzw=nativeValue72.xyzw;
vec4 nativeValue73=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3e800000u,0x00000000u));r6.zw=nativeValue73.zw;
uint nativeUavAddress74=(floatBitsToUint((r10).xxxx)).x;
if(nativeUavAddress74<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress74]=(r6).zzyw;
uint nativeUavAddress75=(floatBitsToUint((r10).yyyy)).x;
if(nativeUavAddress75<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress75]=(r1).xyzw;
uint nativeUavAddress76=(floatBitsToUint((r10).zzzz)).x;
if(nativeUavAddress76<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress76]=(r3).xyzw;
uint nativeUavAddress77=(floatBitsToUint((r10).wwww)).x;
if(nativeUavAddress77<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress77]=(r7).xxzw;
vec4 nativeValue78=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000005u,0x00000006u,0x00000007u,0x00000008u)))));r1.xyzw=nativeValue78.xyzw;
vec4 nativeValue79=(r5).zzzz;r4.z=nativeValue79.z;
vec4 nativeValue80=(r7).zzzz;r4.w=nativeValue80.w;
uint nativeUavAddress81=(floatBitsToUint((r1).xxxx)).x;
if(nativeUavAddress81<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress81]=(r4).xyzw;
vec4 nativeValue82=(r7).xxxy;r8.xw=nativeValue82.xw;
vec4 nativeValue83=(r5).xxxx;r8.z=nativeValue83.z;
uint nativeUavAddress84=(floatBitsToUint((r1).yyyy)).x;
if(nativeUavAddress84<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress84]=(r8).xyzw;
vec4 nativeValue85=(r2).yyyy;r9.z=nativeValue85.z;
vec4 nativeValue86=(r5).wwww;r9.w=nativeValue86.w;
uint nativeUavAddress87=(floatBitsToUint((r1).zzzz)).x;
if(nativeUavAddress87<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress87]=(r9).xyzw;
vec4 nativeValue88=(r2).zzzw;r5.zw=nativeValue88.zw;
uint nativeUavAddress89=(floatBitsToUint((r1).wwww)).x;
if(nativeUavAddress89<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress89]=(r5).xyzw;
vec4 nativeValue90=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000009u,0x00000009u,0x00000009u,0x00000009u)))));r0.y=nativeValue90.y;
vec4 nativeValue91=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.zw=nativeValue91.zw;
uint nativeUavAddress92=(floatBitsToUint((r0).yyyy)).x;
if(nativeUavAddress92<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress92]=(r2).xyzw;
}
return;
}

void main(){d2SourceCompute();}
