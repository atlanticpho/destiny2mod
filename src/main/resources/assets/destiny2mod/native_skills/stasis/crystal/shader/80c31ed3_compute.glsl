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
vec4 r0,r1,r2,r3,r4,r5,r6,r7,r8,r9,r10,r11;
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
vec4 nativeValue10=sourceLoad_t0(floatBitsToUint((r2).zzzz)).zwyx;r5.xyzw=nativeValue10.xyzw;
vec4 nativeValue11=sourceLoad_t0(floatBitsToUint((r2).wwww)).xyzw;r2.xyzw=nativeValue11.xyzw;
vec4 nativeValue12=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000005u,0x00000005u,0x00000005u,0x00000005u)))));r0.y=nativeValue12.y;
vec4 nativeValue13=sourceLoad_t0(floatBitsToUint((r0).yyyy)).yxzw;r0.y=nativeValue13.y;
vec4 nativeValue14=sourceSat((r5).xxxx);r0.z=nativeValue14.z;
vec4 nativeValue15=fma((r0).zzzz,uintBitsToFloat(uvec4(0x3ee66668u,0x3ee66668u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x3f400000u,0x3f400000u,0x00000000u,0x00000000u)));r6.xy=nativeValue15.xy;
vec4 nativeValue16=sourceSat((r3).wwww);r0.z=nativeValue16.z;
vec4 nativeValue17=fma((r0).zzzz,uintBitsToFloat(uvec4(0x3fd39e73u,0xbfd65671u,0x4011745cu,0xbf2928d0u)),uintBitsToFloat(uvec4(0xc034a971u,0x4036e5ebu,0x00000000u,0x3ef47beeu)));r7.xyzw=nativeValue17.xyzw;
vec4 nativeValue18=((r0).zzzz)*((r0).zzzz);r0.w=nativeValue18.w;
vec4 nativeValue19=fma((r7).xyxx,(r0).wwww,(r7).zwzz);r7.xy=nativeValue19.xy;
vec4 nativeValue20=uintBitsToFloat(uvec4(greaterThanEqual((r0).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x3ecac083u,0x3f800000u,0x3eb5c28fu))))*0xffffffffu);r8.xyzw=nativeValue20.xyzw;
vec4 nativeValue21=uintBitsToFloat((floatBitsToUint((r8).xyxz))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x3f800000u)))));r9.xyw=nativeValue21.xyw;
vec4 nativeValue22=((r9).ywwy)+((r9).xywx);r8.xyz=nativeValue22.xyz;
vec4 nativeValue23=((r8).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r8.xyz=nativeValue23.xyz;
vec4 nativeValue24=((r8).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r8.xyz=nativeValue24.xyz;
vec4 nativeValue25=fract((r8).xyzx);r8.xyz=nativeValue25.xyz;
vec4 nativeValue26=((r7).xyxx)*((r8).xyxx);r7.xy=nativeValue26.xy;
vec4 nativeValue27=((r7).xyxx)*(uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x00000000u,0x00000000u)));r7.xy=nativeValue27.xy;
vec4 nativeValue28=((r7).yyyy)+((r7).xxxx);r7.x=nativeValue28.x;
vec4 nativeValue29=fma((r8).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r7).xxxx);r7.x=nativeValue29.x;
vec4 nativeValue30=sourceSat(fma((r9).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r7).xxxx));r7.x=nativeValue30.x;
vec4 nativeValue31=((r7).xxxx)*(uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)));r6.z=nativeValue31.z;
vec4 nativeValue32=fma((r0).zzzz,uintBitsToFloat(uvec4(0x41031670u,0x3ea685bau,0x40accccdu,0x3fb744ccu)),uintBitsToFloat(uvec4(0xc13e7418u,0xbf9a148cu,0x00000000u,0x3ee4b945u)));r7.xyzw=nativeValue32.xyzw;
vec4 nativeValue33=fma((r7).xyxx,(r0).wwww,(r7).zwzz);r7.xy=nativeValue33.xy;
vec4 nativeValue34=uintBitsToFloat(uvec4(greaterThanEqual((r0).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x3e851eb8u,0x3f800000u,0x00000000u))))*0xffffffffu);r8.xyz=nativeValue34.xyz;
vec4 nativeValue35=uintBitsToFloat((floatBitsToUint((r8).xyxz))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x3f800000u)))));r9.xyw=nativeValue35.xyw;
vec4 nativeValue36=((r9).ywwy)+((r9).xywx);r8.xyz=nativeValue36.xyz;
vec4 nativeValue37=((r8).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r8.xyz=nativeValue37.xyz;
vec4 nativeValue38=((r8).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r8.xyz=nativeValue38.xyz;
vec4 nativeValue39=fract((r8).xyzx);r8.xyz=nativeValue39.xyz;
vec4 nativeValue40=((r7).xyxx)*((r8).xyxx);r7.xy=nativeValue40.xy;
vec4 nativeValue41=((r7).xyxx)*(uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x00000000u,0x00000000u)));r7.xy=nativeValue41.xy;
vec4 nativeValue42=((r7).yyyy)+((r7).xxxx);r7.x=nativeValue42.x;
vec4 nativeValue43=fma((r8).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r7).xxxx);r7.x=nativeValue43.x;
vec4 nativeValue44=sourceSat(fma((r9).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r7).xxxx));r7.x=nativeValue44.x;
vec4 nativeValue45=fma((r7).xxxx,uintBitsToFloat(uvec4(0xbdcccccdu,0xbdcccccdu,0xbdcccccdu,0xbdcccccdu)),uintBitsToFloat(uvec4(0x3e4ccccdu,0x3e4ccccdu,0x3e4ccccdu,0x3e4ccccdu)));r7.y=nativeValue45.y;
vec4 nativeValue46=sourceSat((r2).xyxx);r9.xy=nativeValue46.xy;
vec4 nativeValue47=fma((r9).xxxx,uintBitsToFloat(uvec4(0x3e19999au,0x3e19999au,0x3e19999au,0x3e19999au)),uintBitsToFloat(uvec4(0x3dcccccdu,0x3dcccccdu,0x3dcccccdu,0x3dcccccdu)));r7.w=nativeValue47.w;
vec4 nativeValue48=((r9).yyyy)+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r8.x=nativeValue48.x;
vec4 nativeValue49=fma((r0).zzzz,uintBitsToFloat(uvec4(0x3f9ab1f7u,0x00000000u,0x3fce2df1u,0x00000000u)),uintBitsToFloat(uvec4(0xc054e083u,0x00000000u,0xc0286688u,0x00000000u)));r10.xyz=nativeValue49.xyz;
vec4 nativeValue50=((r0).wwww)*((r10).xxxx);r8.y=nativeValue50.y;
vec4 nativeValue51=sourceSat(fma((r0).zzzz,uintBitsToFloat(uvec4(0x40478787u,0x40478787u,0x40478787u,0x40478787u)),(r8).yyyy));r8.y=nativeValue51.y;
vec4 nativeValue52=fma((r8).yyyy,uintBitsToFloat(uvec4(0x3f666666u,0x3f666666u,0x3f666666u,0x3f666666u)),uintBitsToFloat(uvec4(0x3dcccccdu,0x3dcccccdu,0x3dcccccdu,0x3dcccccdu)));r8.y=nativeValue52.y;
vec4 nativeValue53=((r8).yyyy)*((r8).xxxx);r11.x=nativeValue53.x;
vec4 nativeValue54=fma((r0).zzzz,uintBitsToFloat(uvec4(0x42a6aaabu,0x3ca6b2f2u,0xc034481bu,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0x3f800453u,0x3f800000u,0x00000000u)));r8.xyz=nativeValue54.xyz;
vec4 nativeValue55=fma((r10).yzyy,(r0).wwww,(r8).xyxx);r8.xy=nativeValue55.xy;
vec4 nativeValue56=uintBitsToFloat(uvec4(greaterThanEqual((r0).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x3c449ba6u,0x3f800000u,0x00000000u))))*0xffffffffu);r10.xyz=nativeValue56.xyz;
vec4 nativeValue57=uintBitsToFloat((floatBitsToUint((r10).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r10.xyz=nativeValue57.xyz;
vec4 nativeValue58=((r10).yyyz)+((r10).xxxy);r0.zw=nativeValue58.zw;
vec4 nativeValue59=((r0).zzzw)+(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x358637bdu,0x358637bdu)));r0.zw=nativeValue59.zw;
vec4 nativeValue60=((r0).zzzw)*(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f000000u,0x3f000000u)));r0.zw=nativeValue60.zw;
vec4 nativeValue61=fract((r0).zzzw);r0.zw=nativeValue61.zw;
vec4 nativeValue62=((r8).xxxy)*((r0).zzzw);r0.zw=nativeValue62.zw;
vec4 nativeValue63=((r0).zzzw)+((r0).zzzw);r0.zw=nativeValue63.zw;
vec4 nativeValue64=sourceSat(((r0).wwww)+((r0).zzzz));r0.z=nativeValue64.z;
vec4 nativeValue65=((r0).zzzz)*(uintBitsToFloat(uvec4(0x3e4ccccdu,0x3e4ccccdu,0x3e4ccccdu,0x3e4ccccdu)));r11.y=nativeValue65.y;
vec4 nativeValue66=mix(uintBitsToFloat(uvec4(0x3f000008u,0x3f000008u,0x3f000008u,0x3f000008u)),uintBitsToFloat(uvec4(0x35000000u,0x35000000u,0x35000000u,0x35000000u)),notEqual(floatBitsToUint((r8).wwww),uvec4(0u)));r0.z=nativeValue66.z;
vec4 nativeValue67=sourceSat(vec4(dot(((r0).zzzz).xy,((r8).zzzz).xy)));r0.z=nativeValue67.z;
vec4 nativeValue68=fma((r0).zzzz,uintBitsToFloat(uvec4(0x40800000u,0x40800000u,0x40800000u,0x40800000u)),uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r11.z=nativeValue68.z;
vec4 nativeValue69=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x0000000au,0x0000000au,0x0000000au,0x0000000au)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).xxxx));r0.x=nativeValue69.x;
vec4 nativeValue70=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r6.w=nativeValue70.w;
uint nativeUavAddress71=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress71<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress71]=(r6).yyzw;
vec4 nativeValue72=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r8.xyzw=nativeValue72.xyzw;
vec4 nativeValue73=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3e800000u,0x00000000u));r9.zw=nativeValue73.zw;
uint nativeUavAddress74=(floatBitsToUint((r8).xxxx)).x;
if(nativeUavAddress74<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress74]=(r9).zzxw;
uint nativeUavAddress75=(floatBitsToUint((r8).yyyy)).x;
if(nativeUavAddress75<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress75]=(r1).xyzw;
uint nativeUavAddress76=(floatBitsToUint((r8).zzzz)).x;
if(nativeUavAddress76<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress76]=(r3).xyzw;
uint nativeUavAddress77=(floatBitsToUint((r8).wwww)).x;
if(nativeUavAddress77<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress77]=(r6).xyzw;
vec4 nativeValue78=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000005u,0x00000006u,0x00000007u,0x00000008u)))));r1.xyzw=nativeValue78.xyzw;
vec4 nativeValue79=(r5).wwww;r4.z=nativeValue79.z;
vec4 nativeValue80=(r6).zzzz;r4.w=nativeValue80.w;
uint nativeUavAddress81=(floatBitsToUint((r1).xxxx)).x;
if(nativeUavAddress81<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress81]=(r4).xyzw;
vec4 nativeValue82=(r6).yyyy;r7.x=nativeValue82.x;
vec4 nativeValue83=(r5).yyyy;r7.z=nativeValue83.z;
uint nativeUavAddress84=(floatBitsToUint((r1).yyyy)).x;
if(nativeUavAddress84<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress84]=(r7).xyzw;
vec4 nativeValue85=(r5).zzzz;r11.w=nativeValue85.w;
uint nativeUavAddress86=(floatBitsToUint((r1).zzzz)).x;
if(nativeUavAddress86<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress86]=(r11).xyzw;
vec4 nativeValue87=(r0).yyyy;r5.w=nativeValue87.w;
vec4 nativeValue88=(r2).xxxx;r5.z=nativeValue88.z;
uint nativeUavAddress89=(floatBitsToUint((r1).wwww)).x;
if(nativeUavAddress89<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress89]=(r5).wxyz;
vec4 nativeValue90=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000009u,0x00000009u,0x00000009u,0x00000009u)))));r0.y=nativeValue90.y;
vec4 nativeValue91=(r2).yzwy;r5.xyz=nativeValue91.xyz;
uint nativeUavAddress92=(floatBitsToUint((r0).yyyy)).x;
if(nativeUavAddress92<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress92]=(r5).xyzw;
}
return;
}

void main(){d2SourceCompute();}
