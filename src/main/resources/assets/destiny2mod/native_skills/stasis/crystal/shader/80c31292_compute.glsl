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
vec4 nativeValue9=sourceLoad_t0(floatBitsToUint((r2).yyyy)).zwxy;r4.xy=nativeValue9.xy;
vec4 nativeValue10=sourceLoad_t0(floatBitsToUint((r2).zzzz)).zwxy;r5.xyzw=nativeValue10.xyzw;
vec4 nativeValue11=sourceLoad_t0(floatBitsToUint((r2).wwww)).xyzw;r2.xyzw=nativeValue11.xyzw;
vec4 nativeValue12=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000005u,0x00000005u,0x00000005u,0x00000005u)))));r0.y=nativeValue12.y;
vec4 nativeValue13=sourceLoad_t0(floatBitsToUint((r0).yyyy)).yzxw;r6.z=nativeValue13.z;
vec4 nativeValue14=sourceSat((r5).xxxx);r0.y=nativeValue14.y;
vec4 nativeValue15=fma((r0).yyyy,uintBitsToFloat(uvec4(0x3ee66668u,0x3ee66668u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x3f400000u,0x3f400000u,0x00000000u,0x00000000u)));r7.xy=nativeValue15.xy;
vec4 nativeValue16=sourceSat((r3).wwww);r0.y=nativeValue16.y;
vec4 nativeValue17=fma((r0).yyyy,uintBitsToFloat(uvec4(0x3fd39e73u,0xbfd65671u,0x4011745cu,0xbf2928d0u)),uintBitsToFloat(uvec4(0xc034a971u,0x4036e5ebu,0x00000000u,0x3ef47beeu)));r8.xyzw=nativeValue17.xyzw;
vec4 nativeValue18=((r0).yyyy)*((r0).yyyy);r0.z=nativeValue18.z;
vec4 nativeValue19=fma((r8).xyxx,(r0).zzzz,(r8).zwzz);r8.xy=nativeValue19.xy;
vec4 nativeValue20=uintBitsToFloat(uvec4(greaterThanEqual((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3ecac083u,0x3f800000u,0x00000000u))))*0xffffffffu);r9.xyz=nativeValue20.xyz;
vec4 nativeValue21=uintBitsToFloat((floatBitsToUint((r9).xyxz))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x3f800000u)))));r9.xyw=nativeValue21.xyw;
vec4 nativeValue22=((r9).ywwy)+((r9).xywx);r9.xyz=nativeValue22.xyz;
vec4 nativeValue23=((r9).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r9.xyz=nativeValue23.xyz;
vec4 nativeValue24=((r9).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r9.xyz=nativeValue24.xyz;
vec4 nativeValue25=fract((r9).xyzx);r9.xyz=nativeValue25.xyz;
vec4 nativeValue26=((r8).xyxx)*((r9).xyxx);r8.xy=nativeValue26.xy;
vec4 nativeValue27=((r8).xyxx)*(uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x00000000u,0x00000000u)));r8.xy=nativeValue27.xy;
vec4 nativeValue28=((r8).yyyy)+((r8).xxxx);r0.w=nativeValue28.w;
vec4 nativeValue29=fma((r9).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r0).wwww);r0.w=nativeValue29.w;
vec4 nativeValue30=sourceSat(fma((r9).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r0).wwww));r0.w=nativeValue30.w;
vec4 nativeValue31=((r0).wwww)*(uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)));r7.z=nativeValue31.z;
vec4 nativeValue32=fma((r0).yyyy,uintBitsToFloat(uvec4(0x41031670u,0x3ea685bau,0x40accccdu,0x3fb744ccu)),uintBitsToFloat(uvec4(0xc13e7418u,0xbf9a148cu,0x00000000u,0x3ee4b945u)));r8.xyzw=nativeValue32.xyzw;
vec4 nativeValue33=fma((r8).xyxx,(r0).zzzz,(r8).zwzz);r8.xy=nativeValue33.xy;
vec4 nativeValue34=uintBitsToFloat(uvec4(greaterThanEqual((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3e851eb8u,0x3f800000u,0x00000000u))))*0xffffffffu);r9.xyz=nativeValue34.xyz;
vec4 nativeValue35=uintBitsToFloat((floatBitsToUint((r9).xyxz))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x3f800000u)))));r9.xyw=nativeValue35.xyw;
vec4 nativeValue36=((r9).ywwy)+((r9).xywx);r9.xyz=nativeValue36.xyz;
vec4 nativeValue37=((r9).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r9.xyz=nativeValue37.xyz;
vec4 nativeValue38=((r9).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r9.xyz=nativeValue38.xyz;
vec4 nativeValue39=fract((r9).xyzx);r9.xyz=nativeValue39.xyz;
vec4 nativeValue40=((r8).xyxx)*((r9).xyxx);r8.xy=nativeValue40.xy;
vec4 nativeValue41=((r8).xyxx)*(uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x00000000u,0x00000000u)));r8.xy=nativeValue41.xy;
vec4 nativeValue42=((r8).yyyy)+((r8).xxxx);r0.w=nativeValue42.w;
vec4 nativeValue43=fma((r9).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r0).wwww);r0.w=nativeValue43.w;
vec4 nativeValue44=sourceSat(fma((r9).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r0).wwww));r0.w=nativeValue44.w;
vec4 nativeValue45=fma((r0).wwww,uintBitsToFloat(uvec4(0xbdcccccdu,0xbdcccccdu,0xbdcccccdu,0xbdcccccdu)),uintBitsToFloat(uvec4(0x3e4ccccdu,0x3e4ccccdu,0x3e4ccccdu,0x3e4ccccdu)));r8.y=nativeValue45.y;
vec4 nativeValue46=sourceSat((r2).xyxx);r9.xy=nativeValue46.xy;
vec4 nativeValue47=fma((r9).yyyx,uintBitsToFloat(uvec4(0x3f400000u,0x00000000u,0x00000000u,0x3e19999au)),uintBitsToFloat(uvec4(0x3e800000u,0x00000000u,0x00000000u,0x3dcccccdu)));r8.xw=nativeValue47.xw;
vec4 nativeValue48=fma((r0).yyyy,uintBitsToFloat(uvec4(0x3f9ab1f7u,0x00000000u,0x3fce2df1u,0x00000000u)),uintBitsToFloat(uvec4(0xc054e083u,0x00000000u,0xc0286688u,0x00000000u)));r10.xyz=nativeValue48.xyz;
vec4 nativeValue49=((r0).zzzz)*((r10).xxxx);r0.w=nativeValue49.w;
vec4 nativeValue50=sourceSat(fma((r0).yyyy,uintBitsToFloat(uvec4(0x40478787u,0x40478787u,0x40478787u,0x40478787u)),(r0).wwww));r0.w=nativeValue50.w;
vec4 nativeValue51=fma((r0).wwww,uintBitsToFloat(uvec4(0x3f666666u,0x3f666666u,0x3f666666u,0x3f666666u)),uintBitsToFloat(uvec4(0x3dcccccdu,0x3dcccccdu,0x3dcccccdu,0x3dcccccdu)));r0.w=nativeValue51.w;
vec4 nativeValue52=((r0).wwww)*((r8).xxxx);r6.x=nativeValue52.x;
vec4 nativeValue53=fma((r0).yyyy,uintBitsToFloat(uvec4(0x42a6aaabu,0x00000000u,0x00000000u,0x3ca6b2f2u)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x3f800453u)));r10.xw=nativeValue53.xw;
vec4 nativeValue54=fma((r10).yyyz,(r0).zzzz,(r10).xxxw);r0.zw=nativeValue54.zw;
vec4 nativeValue55=uintBitsToFloat(uvec4(greaterThanEqual((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3c449ba6u,0x3f800000u,0x00000000u))))*0xffffffffu);r10.xyz=nativeValue55.xyz;
vec4 nativeValue56=uintBitsToFloat((floatBitsToUint((r10).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r10.xyz=nativeValue56.xyz;
vec4 nativeValue57=((r10).yzyy)+((r10).xyxx);r10.xy=nativeValue57.xy;
vec4 nativeValue58=((r10).xyxx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x00000000u,0x00000000u)));r10.xy=nativeValue58.xy;
vec4 nativeValue59=((r10).xyxx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x00000000u,0x00000000u)));r10.xy=nativeValue59.xy;
vec4 nativeValue60=fract((r10).xyxx);r10.xy=nativeValue60.xy;
vec4 nativeValue61=((r0).zzwz)*((r10).xxyx);r0.yz=nativeValue61.yz;
vec4 nativeValue62=((r0).yyzy)+((r0).yyzy);r0.yz=nativeValue62.yz;
vec4 nativeValue63=sourceSat(((r0).zzzz)+((r0).yyyy));r0.y=nativeValue63.y;
vec4 nativeValue64=((r0).yyyy)*(uintBitsToFloat(uvec4(0x3e4ccccdu,0x3e4ccccdu,0x3e4ccccdu,0x3e4ccccdu)));r6.y=nativeValue64.y;
vec4 nativeValue65=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x0000000au,0x0000000au,0x0000000au,0x0000000au)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).xxxx));r0.x=nativeValue65.x;
vec4 nativeValue66=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r7.w=nativeValue66.w;
uint nativeUavAddress67=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress67<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress67]=(r7).yyzw;
vec4 nativeValue68=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r10.xyzw=nativeValue68.xyzw;
vec4 nativeValue69=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3e800000u,0x00000000u));r9.zw=nativeValue69.zw;
uint nativeUavAddress70=(floatBitsToUint((r10).xxxx)).x;
if(nativeUavAddress70<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress70]=(r9).zzxw;
uint nativeUavAddress71=(floatBitsToUint((r10).yyyy)).x;
if(nativeUavAddress71<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress71]=(r1).xyzw;
uint nativeUavAddress72=(floatBitsToUint((r10).zzzz)).x;
if(nativeUavAddress72<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress72]=(r3).xyzw;
uint nativeUavAddress73=(floatBitsToUint((r10).wwww)).x;
if(nativeUavAddress73<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress73]=(r7).xyzw;
vec4 nativeValue74=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000005u,0x00000006u,0x00000007u,0x00000008u)))));r1.xyzw=nativeValue74.xyzw;
vec4 nativeValue75=(r5).zzzz;r4.z=nativeValue75.z;
vec4 nativeValue76=(r7).zzzz;r4.w=nativeValue76.w;
uint nativeUavAddress77=(floatBitsToUint((r1).xxxx)).x;
if(nativeUavAddress77<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress77]=(r4).xyzw;
vec4 nativeValue78=(r7).yyyy;r8.x=nativeValue78.x;
vec4 nativeValue79=(r5).yyyy;r8.z=nativeValue79.z;
uint nativeUavAddress80=(floatBitsToUint((r1).yyyy)).x;
if(nativeUavAddress80<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress80]=(r8).xyzw;
vec4 nativeValue81=(r5).wwww;r6.w=nativeValue81.w;
uint nativeUavAddress82=(floatBitsToUint((r1).zzzz)).x;
if(nativeUavAddress82<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress82]=(r6).xywz;
vec4 nativeValue83=(r2).xxxy;r5.zw=nativeValue83.zw;
uint nativeUavAddress84=(floatBitsToUint((r1).wwww)).x;
if(nativeUavAddress84<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress84]=(r5).xyzw;
vec4 nativeValue85=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000009u,0x00000009u,0x00000009u,0x00000009u)))));r0.y=nativeValue85.y;
vec4 nativeValue86=(r2).zwzz;r6.xy=nativeValue86.xy;
vec4 nativeValue87=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r6.w=nativeValue87.w;
uint nativeUavAddress88=(floatBitsToUint((r0).yyyy)).x;
if(nativeUavAddress88<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress88]=(r6).xyzw;
}
return;
}

void main(){d2SourceCompute();}
