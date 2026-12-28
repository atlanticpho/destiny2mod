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
vec4 r0,r1,r2,r3,r4,r5,r6,r7,r8,r9,r10,r11,r12;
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
vec4 nativeValue10=sourceLoad_t0(floatBitsToUint((r2).zzzz)).yzwx;r5.xyzw=nativeValue10.xyzw;
vec4 nativeValue11=sourceLoad_t0(floatBitsToUint((r2).wwww)).yzwx;r2.xyzw=nativeValue11.xyzw;
vec4 nativeValue12=sourceSat((r5).xzxx);r6.xy=nativeValue12.xy;
vec4 nativeValue13=sourceSat((r3).wwww);r0.y=nativeValue13.y;
vec4 nativeValue14=fma((r0).yyyy,uintBitsToFloat(uvec4(0x3fd39e73u,0xbfd65671u,0x4011745cu,0xbf2928d0u)),uintBitsToFloat(uvec4(0xc034a971u,0x4036e5ebu,0x00000000u,0x3ef47beeu)));r7.xyzw=nativeValue14.xyzw;
vec4 nativeValue15=((r0).yyyy)*((r0).yyyy);r0.z=nativeValue15.z;
vec4 nativeValue16=fma((r7).xyxx,(r0).zzzz,(r7).zwzz);r7.xy=nativeValue16.xy;
vec4 nativeValue17=uintBitsToFloat(uvec4(greaterThanEqual((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3ecac083u,0x3f800000u,0x3f1ae148u))))*0xffffffffu);r8.xyzw=nativeValue17.xyzw;
vec4 nativeValue18=uintBitsToFloat((floatBitsToUint((r8).xyxz))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x3f800000u)))));r9.xyw=nativeValue18.xyw;
vec4 nativeValue19=((r9).ywwy)+((r9).xywx);r8.xyz=nativeValue19.xyz;
vec4 nativeValue20=((r8).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r8.xyz=nativeValue20.xyz;
vec4 nativeValue21=((r8).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r8.xyz=nativeValue21.xyz;
vec4 nativeValue22=fract((r8).xyzx);r8.xyz=nativeValue22.xyz;
vec4 nativeValue23=((r7).xyxx)*((r8).xyxx);r7.xy=nativeValue23.xy;
vec4 nativeValue24=((r7).xyxx)*(uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x00000000u,0x00000000u)));r7.xy=nativeValue24.xy;
vec4 nativeValue25=((r7).yyyy)+((r7).xxxx);r0.w=nativeValue25.w;
vec4 nativeValue26=fma((r8).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r0).wwww);r0.w=nativeValue26.w;
vec4 nativeValue27=sourceSat(fma((r9).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r0).wwww));r0.w=nativeValue27.w;
vec4 nativeValue28=((r0).wwww)*(uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)));r7.z=nativeValue28.z;
vec4 nativeValue29=fma((r0).yyyy,uintBitsToFloat(uvec4(0x41031670u,0x3ea685bau,0x40accccdu,0x3fb744ccu)),uintBitsToFloat(uvec4(0xc13e7418u,0xbf9a148cu,0x00000000u,0x3ee4b945u)));r9.xyzw=nativeValue29.xyzw;
vec4 nativeValue30=fma((r9).xyxx,(r0).zzzz,(r9).zwzz);r8.xy=nativeValue30.xy;
vec4 nativeValue31=uintBitsToFloat(uvec4(greaterThanEqual((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3e851eb8u,0x3f800000u,0x00000000u))))*0xffffffffu);r9.xyz=nativeValue31.xyz;
vec4 nativeValue32=uintBitsToFloat((floatBitsToUint((r9).xyxz))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x3f800000u)))));r9.xyw=nativeValue32.xyw;
vec4 nativeValue33=((r9).ywwy)+((r9).xywx);r9.xyz=nativeValue33.xyz;
vec4 nativeValue34=((r9).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r9.xyz=nativeValue34.xyz;
vec4 nativeValue35=((r9).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r9.xyz=nativeValue35.xyz;
vec4 nativeValue36=fract((r9).xyzx);r9.xyz=nativeValue36.xyz;
vec4 nativeValue37=((r8).xyxx)*((r9).xyxx);r8.xy=nativeValue37.xy;
vec4 nativeValue38=((r8).xyxx)*(uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x00000000u,0x00000000u)));r8.xy=nativeValue38.xy;
vec4 nativeValue39=((r8).yyyy)+((r8).xxxx);r0.w=nativeValue39.w;
vec4 nativeValue40=fma((r9).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r0).wwww);r0.w=nativeValue40.w;
vec4 nativeValue41=sourceSat(fma((r9).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r0).wwww));r0.w=nativeValue41.w;
vec4 nativeValue42=fma((r0).wwww,uintBitsToFloat(uvec4(0xbdcccccdu,0xbdcccccdu,0xbdcccccdu,0xbdcccccdu)),uintBitsToFloat(uvec4(0x3e4ccccdu,0x3e4ccccdu,0x3e4ccccdu,0x3e4ccccdu)));r9.y=nativeValue42.y;
vec4 nativeValue43=fma((r6).xyxx,uintBitsToFloat(uvec4(0x3ee66668u,0x3e19999au,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x3f400000u,0x3dcccccdu,0x00000000u,0x00000000u)));r7.xy=nativeValue43.xy;
vec4 nativeValue44=sourceSat((r2).wwww);r0.w=nativeValue44.w;
vec4 nativeValue45=fma((r0).wwww,uintBitsToFloat(uvec4(0x3e99999au,0xbf000000u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x3f000000u,0x3f800000u,0x00000000u,0x00000000u)));r8.xy=nativeValue45.xy;
vec4 nativeValue46=fma((r0).yyyy,uintBitsToFloat(uvec4(0xbc6920c0u,0xc3adbdf0u,0x403d2229u,0x00000000u)),uintBitsToFloat(uvec4(0xbf6618adu,0x42bbfe00u,0xc0ae8eedu,0x00000000u)));r10.xyz=nativeValue46.xyz;
vec4 nativeValue47=((r0).zzzz)*((r10).xxxx);r0.w=nativeValue47.w;
vec4 nativeValue48=sourceSat(fma((r0).yyyy,uintBitsToFloat(uvec4(0x3ff4de98u,0x3ff4de98u,0x3ff4de98u,0x3ff4de98u)),(r0).wwww));r0.w=nativeValue48.w;
vec4 nativeValue49=fma((r0).wwww,uintBitsToFloat(uvec4(0x3f19999au,0x3f19999au,0x3f19999au,0x3f19999au)),uintBitsToFloat(uvec4(0x3ecccccdu,0x3ecccccdu,0x3ecccccdu,0x3ecccccdu)));r0.w=nativeValue49.w;
vec4 nativeValue50=((r0).wwww)*((r8).xxxx);r11.x=nativeValue50.x;
vec4 nativeValue51=fma((r0).yyyy,uintBitsToFloat(uvec4(0xbdd79421u,0x3fd13501u,0xbc964a5au,0xc0540000u)),uintBitsToFloat(uvec4(0x00000000u,0x3f5d84d3u,0x403045aau,0x3f800000u)));r12.xyzw=nativeValue51.xyzw;
vec4 nativeValue52=fma((r10).yyzy,(r0).zzzz,(r12).xxyx);r8.xz=nativeValue52.xz;
vec4 nativeValue53=uintBitsToFloat(uvec4(greaterThanEqual((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3e3851ecu,0x3f800000u,0x00000000u))))*0xffffffffu);r10.xyz=nativeValue53.xyz;
vec4 nativeValue54=uintBitsToFloat((floatBitsToUint((r10).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r10.xyz=nativeValue54.xyz;
vec4 nativeValue55=((r10).yyyz)+((r10).xxxy);r0.yw=nativeValue55.yw;
vec4 nativeValue56=((r0).yyyw)+(uintBitsToFloat(uvec4(0x00000000u,0x358637bdu,0x00000000u,0x358637bdu)));r0.yw=nativeValue56.yw;
vec4 nativeValue57=((r0).yyyw)*(uintBitsToFloat(uvec4(0x00000000u,0x3f000000u,0x00000000u,0x3f000000u)));r0.yw=nativeValue57.yw;
vec4 nativeValue58=fract((r0).yyyw);r0.yw=nativeValue58.yw;
vec4 nativeValue59=((r8).xxxz)*((r0).yyyw);r0.yw=nativeValue59.yw;
vec4 nativeValue60=((r0).yyyw)+((r0).yyyw);r0.yw=nativeValue60.yw;
vec4 nativeValue61=sourceSat(((r0).wwww)+((r0).yyyy));r0.y=nativeValue61.y;
vec4 nativeValue62=((r0).yyyy)*(uintBitsToFloat(uvec4(0x3f333333u,0x3f333333u,0x3f333333u,0x3f333333u)));r0.y=nativeValue62.y;
vec4 nativeValue63=((r8).yyyy)*((r0).yyyy);r11.y=nativeValue63.y;
vec4 nativeValue64=fma((r12).zzzz,(r0).zzzz,(r12).wwww);r0.y=nativeValue64.y;
vec4 nativeValue65=mix(uintBitsToFloat(uvec4(0x3f000008u,0x3f000008u,0x3f000008u,0x3f000008u)),uintBitsToFloat(uvec4(0x35000000u,0x35000000u,0x35000000u,0x35000000u)),notEqual(floatBitsToUint((r8).wwww),uvec4(0u)));r0.z=nativeValue65.z;
vec4 nativeValue66=sourceSat(vec4(dot(((r0).zzzz).xy,((r0).yyyy).xy)));r0.y=nativeValue66.y;
vec4 nativeValue67=((r0).yyyy)+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r11.z=nativeValue67.z;
vec4 nativeValue68=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x0000000au,0x0000000au,0x0000000au,0x0000000au)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).xxxx));r0.x=nativeValue68.x;
vec4 nativeValue69=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r7.w=nativeValue69.w;
uint nativeUavAddress70=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress70<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress70]=(r7).xxzw;
vec4 nativeValue71=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r8.xyzw=nativeValue71.xyzw;
vec4 nativeValue72=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3e800000u,0x00000000u));r6.zw=nativeValue72.zw;
uint nativeUavAddress73=(floatBitsToUint((r8).xxxx)).x;
if(nativeUavAddress73<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress73]=(r6).zzyw;
uint nativeUavAddress74=(floatBitsToUint((r8).yyyy)).x;
if(nativeUavAddress74<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress74]=(r1).xyzw;
uint nativeUavAddress75=(floatBitsToUint((r8).zzzz)).x;
if(nativeUavAddress75<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress75]=(r3).xyzw;
uint nativeUavAddress76=(floatBitsToUint((r8).wwww)).x;
if(nativeUavAddress76<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress76]=(r7).xxzw;
vec4 nativeValue77=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000005u,0x00000006u,0x00000007u,0x00000008u)))));r1.xyzw=nativeValue77.xyzw;
vec4 nativeValue78=(r5).wwww;r4.z=nativeValue78.z;
vec4 nativeValue79=(r7).zzzz;r4.w=nativeValue79.w;
uint nativeUavAddress80=(floatBitsToUint((r1).xxxx)).x;
if(nativeUavAddress80<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress80]=(r4).xyzw;
vec4 nativeValue81=(r7).xxxy;r9.xw=nativeValue81.xw;
vec4 nativeValue82=(r5).yyyy;r9.z=nativeValue82.z;
uint nativeUavAddress83=(floatBitsToUint((r1).yyyy)).x;
if(nativeUavAddress83<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress83]=(r9).xyzw;
vec4 nativeValue84=(r2).zzzz;r11.w=nativeValue84.w;
uint nativeUavAddress85=(floatBitsToUint((r1).zzzz)).x;
if(nativeUavAddress85<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress85]=(r11).xyzw;
vec4 nativeValue86=(r2).wwww;r5.w=nativeValue86.w;
uint nativeUavAddress87=(floatBitsToUint((r1).wwww)).x;
if(nativeUavAddress87<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress87]=(r5).xyzw;
vec4 nativeValue88=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000009u,0x00000009u,0x00000009u,0x00000009u)))));r0.y=nativeValue88.y;
vec4 nativeValue89=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.w=nativeValue89.w;
uint nativeUavAddress90=(floatBitsToUint((r0).yyyy)).x;
if(nativeUavAddress90<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress90]=(r2).xyzw;
}
return;
}

void main(){d2SourceCompute();}
