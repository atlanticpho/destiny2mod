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
vec4 nativeValue10=sourceLoad_t0(floatBitsToUint((r2).zzzz)).zwxy;r5.xyzw=nativeValue10.xyzw;
vec4 nativeValue11=sourceLoad_t0(floatBitsToUint((r2).wwww)).xyzw;r2.xyzw=nativeValue11.xyzw;
vec4 nativeValue12=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000005u,0x00000005u,0x00000005u,0x00000005u)))));r0.y=nativeValue12.y;
vec4 nativeValue13=sourceLoad_t0(floatBitsToUint((r0).yyyy)).yzxw;r6.z=nativeValue13.z;
vec4 nativeValue14=sourceSat((r5).wyww);r7.xy=nativeValue14.xy;
vec4 nativeValue15=sourceSat((r3).wwww);r0.y=nativeValue15.y;
vec4 nativeValue16=fma((r0).yyyy,uintBitsToFloat(uvec4(0xc0a7e2d0u,0x3d80e0ebu,0x40a80000u,0x3f7c891au)),uintBitsToFloat(uvec4(0xc100241cu,0xbf126ecau,0x00000000u,0x3f05c982u)));r8.xyzw=nativeValue16.xyzw;
vec4 nativeValue17=((r0).yyyy)*((r0).yyyy);r0.z=nativeValue17.z;
vec4 nativeValue18=fma((r8).xyxx,(r0).zzzz,(r8).zwzz);r8.xy=nativeValue18.xy;
vec4 nativeValue19=uintBitsToFloat(uvec4(greaterThanEqual((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3e6b851fu,0x3f800000u,0x00000000u))))*0xffffffffu);r9.xyz=nativeValue19.xyz;
vec4 nativeValue20=uintBitsToFloat((floatBitsToUint((r9).xyxz))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x3f800000u)))));r9.xyw=nativeValue20.xyw;
vec4 nativeValue21=((r9).ywwy)+((r9).xywx);r9.xyz=nativeValue21.xyz;
vec4 nativeValue22=((r9).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r9.xyz=nativeValue22.xyz;
vec4 nativeValue23=((r9).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r9.xyz=nativeValue23.xyz;
vec4 nativeValue24=fract((r9).xyzx);r9.xyz=nativeValue24.xyz;
vec4 nativeValue25=((r8).xyxx)*((r9).xyxx);r8.xy=nativeValue25.xy;
vec4 nativeValue26=((r8).xyxx)*(uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x00000000u,0x00000000u)));r8.xy=nativeValue26.xy;
vec4 nativeValue27=((r8).yyyy)+((r8).xxxx);r0.w=nativeValue27.w;
vec4 nativeValue28=fma((r9).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r0).wwww);r0.w=nativeValue28.w;
vec4 nativeValue29=sourceSat(fma((r9).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r0).wwww));r8.z=nativeValue29.z;
vec4 nativeValue30=fma((r0).yyyy,uintBitsToFloat(uvec4(0x41031670u,0x3ea685bau,0x40accccdu,0x3fb744ccu)),uintBitsToFloat(uvec4(0xc13e7418u,0xbf9a148cu,0x00000000u,0x3ee4b945u)));r9.xyzw=nativeValue30.xyzw;
vec4 nativeValue31=fma((r9).xyxx,(r0).zzzz,(r9).zwzz);r9.xy=nativeValue31.xy;
vec4 nativeValue32=uintBitsToFloat(uvec4(greaterThanEqual((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3e851eb8u,0x3f800000u,0x00000000u))))*0xffffffffu);r10.xyz=nativeValue32.xyz;
vec4 nativeValue33=uintBitsToFloat((floatBitsToUint((r10).xyxz))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x3f800000u)))));r10.xyw=nativeValue33.xyw;
vec4 nativeValue34=((r10).ywwy)+((r10).xywx);r10.xyz=nativeValue34.xyz;
vec4 nativeValue35=((r10).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r10.xyz=nativeValue35.xyz;
vec4 nativeValue36=((r10).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r10.xyz=nativeValue36.xyz;
vec4 nativeValue37=fract((r10).xyzx);r10.xyz=nativeValue37.xyz;
vec4 nativeValue38=((r9).xyxx)*((r10).xyxx);r9.xy=nativeValue38.xy;
vec4 nativeValue39=((r9).xyxx)*(uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x00000000u,0x00000000u)));r9.xy=nativeValue39.xy;
vec4 nativeValue40=((r9).yyyy)+((r9).xxxx);r0.w=nativeValue40.w;
vec4 nativeValue41=fma((r10).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r0).wwww);r0.w=nativeValue41.w;
vec4 nativeValue42=sourceSat(fma((r10).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r0).wwww));r0.w=nativeValue42.w;
vec4 nativeValue43=fma((r0).wwww,uintBitsToFloat(uvec4(0xbdcccccdu,0xbdcccccdu,0xbdcccccdu,0xbdcccccdu)),uintBitsToFloat(uvec4(0x3e4ccccdu,0x3e4ccccdu,0x3e4ccccdu,0x3e4ccccdu)));r9.y=nativeValue43.y;
vec4 nativeValue44=fma((r7).xyxx,uintBitsToFloat(uvec4(0x3ee66668u,0x3e19999au,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x3f400000u,0x3dcccccdu,0x00000000u,0x00000000u)));r8.xy=nativeValue44.xy;
vec4 nativeValue45=((r7).xxxx)+(uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)));r0.w=nativeValue45.w;
vec4 nativeValue46=fma((r0).yyyy,uintBitsToFloat(uvec4(0xc1db7a98u,0x3f0b1ee2u,0x40c00000u,0x3fbf9dd4u)),uintBitsToFloat(uvec4(0xc0cf684fu,0xbfc37e89u,0x00000000u,0x3ef944edu)));r10.xyzw=nativeValue46.xyzw;
vec4 nativeValue47=fma((r10).xyxx,(r0).zzzz,(r10).zwzz);r10.xy=nativeValue47.xy;
vec4 nativeValue48=uintBitsToFloat(uvec4(greaterThanEqual((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3e3851ecu,0x3f800000u,0x00000000u))))*0xffffffffu);r11.xyz=nativeValue48.xyz;
vec4 nativeValue49=uintBitsToFloat((floatBitsToUint((r11).xyxz))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x3f800000u)))));r11.xyw=nativeValue49.xyw;
vec4 nativeValue50=((r11).ywwy)+((r11).xywx);r11.xyz=nativeValue50.xyz;
vec4 nativeValue51=((r11).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r11.xyz=nativeValue51.xyz;
vec4 nativeValue52=((r11).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r11.xyz=nativeValue52.xyz;
vec4 nativeValue53=fract((r11).xyzx);r11.xyz=nativeValue53.xyz;
vec4 nativeValue54=((r10).xyxx)*((r11).xyxx);r10.xy=nativeValue54.xy;
vec4 nativeValue55=((r10).xyxx)*(uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x00000000u,0x00000000u)));r10.xy=nativeValue55.xy;
vec4 nativeValue56=((r10).yyyy)+((r10).xxxx);r7.x=nativeValue56.x;
vec4 nativeValue57=fma((r11).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r7).xxxx);r7.x=nativeValue57.x;
vec4 nativeValue58=sourceSat(fma((r11).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r7).xxxx));r7.x=nativeValue58.x;
vec4 nativeValue59=((r0).wwww)*((r7).xxxx);r6.x=nativeValue59.x;
vec4 nativeValue60=fma((r0).yyyy,uintBitsToFloat(uvec4(0xc29cf5d6u,0x3fe52ddcu,0xbdd79421u,0x3e544999u)),uintBitsToFloat(uvec4(0x40ba8efcu,0xc03fa212u,0x3f800000u,0x3f7f1a2au)));r10.xyzw=nativeValue60.xyzw;
vec4 nativeValue61=fma((r10).xxxy,(r0).zzzz,(r10).zzzw);r0.zw=nativeValue61.zw;
vec4 nativeValue62=uintBitsToFloat(uvec4(greaterThanEqual((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3d317df2u,0x3f800000u,0x00000000u))))*0xffffffffu);r10.xyz=nativeValue62.xyz;
vec4 nativeValue63=uintBitsToFloat((floatBitsToUint((r10).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r10.xyz=nativeValue63.xyz;
vec4 nativeValue64=((r10).yzyy)+((r10).xyxx);r10.xy=nativeValue64.xy;
vec4 nativeValue65=((r10).xyxx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x00000000u,0x00000000u)));r10.xy=nativeValue65.xy;
vec4 nativeValue66=((r10).xyxx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x00000000u,0x00000000u)));r10.xy=nativeValue66.xy;
vec4 nativeValue67=fract((r10).xyxx);r10.xy=nativeValue67.xy;
vec4 nativeValue68=((r0).zzwz)*((r10).xxyx);r0.yz=nativeValue68.yz;
vec4 nativeValue69=((r0).yyzy)+((r0).yyzy);r0.yz=nativeValue69.yz;
vec4 nativeValue70=sourceSat(((r0).zzzz)+((r0).yyyy));r6.y=nativeValue70.y;
vec4 nativeValue71=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x0000000au,0x0000000au,0x0000000au,0x0000000au)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).xxxx));r0.x=nativeValue71.x;
vec4 nativeValue72=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r8.w=nativeValue72.w;
uint nativeUavAddress73=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress73<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress73]=(r8).xxzw;
vec4 nativeValue74=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r10.xyzw=nativeValue74.xyzw;
vec4 nativeValue75=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3e800000u,0x00000000u));r7.zw=nativeValue75.zw;
uint nativeUavAddress76=(floatBitsToUint((r10).xxxx)).x;
if(nativeUavAddress76<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress76]=(r7).zzyw;
uint nativeUavAddress77=(floatBitsToUint((r10).yyyy)).x;
if(nativeUavAddress77<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress77]=(r1).xyzw;
uint nativeUavAddress78=(floatBitsToUint((r10).zzzz)).x;
if(nativeUavAddress78<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress78]=(r3).xyzw;
uint nativeUavAddress79=(floatBitsToUint((r10).wwww)).x;
if(nativeUavAddress79<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress79]=(r8).xxzw;
vec4 nativeValue80=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000005u,0x00000006u,0x00000007u,0x00000008u)))));r1.xyzw=nativeValue80.xyzw;
vec4 nativeValue81=(r5).zzzz;r4.z=nativeValue81.z;
vec4 nativeValue82=(r8).zzzz;r4.w=nativeValue82.w;
uint nativeUavAddress83=(floatBitsToUint((r1).xxxx)).x;
if(nativeUavAddress83<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress83]=(r4).xyzw;
vec4 nativeValue84=(r8).xxxy;r9.xw=nativeValue84.xw;
vec4 nativeValue85=(r5).xxxx;r9.z=nativeValue85.z;
uint nativeUavAddress86=(floatBitsToUint((r1).yyyy)).x;
if(nativeUavAddress86<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress86]=(r9).xyzw;
vec4 nativeValue87=(r5).wwww;r6.w=nativeValue87.w;
uint nativeUavAddress88=(floatBitsToUint((r1).zzzz)).x;
if(nativeUavAddress88<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress88]=(r6).xyzw;
vec4 nativeValue89=(r2).xxxy;r5.zw=nativeValue89.zw;
uint nativeUavAddress90=(floatBitsToUint((r1).wwww)).x;
if(nativeUavAddress90<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress90]=(r5).xyzw;
vec4 nativeValue91=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000009u,0x00000009u,0x00000009u,0x00000009u)))));r0.y=nativeValue91.y;
vec4 nativeValue92=(r2).zwzz;r6.xy=nativeValue92.xy;
vec4 nativeValue93=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r6.w=nativeValue93.w;
uint nativeUavAddress94=(floatBitsToUint((r0).yyyy)).x;
if(nativeUavAddress94<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress94]=(r6).xyzw;
}
return;
}

void main(){d2SourceCompute();}
