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
vec4 nativeValue13=sourceLoad_t0(floatBitsToUint((r0).yyyy)).zwxy;r6.xzw=nativeValue13.xzw;
vec4 nativeValue14=sourceSat((r5).xxxx);r0.y=nativeValue14.y;
vec4 nativeValue15=fma((r0).yyyy,uintBitsToFloat(uvec4(0x3ee66668u,0x3ee66668u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x3f400000u,0x3f400000u,0x00000000u,0x00000000u)));r7.xy=nativeValue15.xy;
vec4 nativeValue16=sourceSat((r3).wwww);r0.z=nativeValue16.z;
vec4 nativeValue17=fma((r0).zzzz,uintBitsToFloat(uvec4(0xc0188323u,0xc0a274c7u,0x3f2c6877u,0xc0cbabf3u)),uintBitsToFloat(uvec4(0x3ff31223u,0x412d0293u,0x00000000u,0x3fd06e5du)));r8.xyzw=nativeValue17.xyzw;
vec4 nativeValue18=((r0).zzzz)*((r0).zzzz);r0.w=nativeValue18.w;
vec4 nativeValue19=fma((r8).xyxx,(r0).wwww,(r8).zwzz);r8.xy=nativeValue19.xy;
vec4 nativeValue20=uintBitsToFloat(uvec4(greaterThanEqual((r0).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x3f03d70au,0x3f800000u,0x00000000u))))*0xffffffffu);r9.xyz=nativeValue20.xyz;
vec4 nativeValue21=uintBitsToFloat((floatBitsToUint((r9).xyxz))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x3f800000u)))));r9.xyw=nativeValue21.xyw;
vec4 nativeValue22=((r9).ywwy)+((r9).xywx);r9.xyz=nativeValue22.xyz;
vec4 nativeValue23=((r9).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r9.xyz=nativeValue23.xyz;
vec4 nativeValue24=((r9).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r9.xyz=nativeValue24.xyz;
vec4 nativeValue25=fract((r9).xyzx);r9.xyz=nativeValue25.xyz;
vec4 nativeValue26=((r8).xyxx)*((r9).xyxx);r8.xy=nativeValue26.xy;
vec4 nativeValue27=((r8).xyxx)*(uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x00000000u,0x00000000u)));r8.xy=nativeValue27.xy;
vec4 nativeValue28=((r8).yyyy)+((r8).xxxx);r8.x=nativeValue28.x;
vec4 nativeValue29=fma((r9).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r8).xxxx);r8.x=nativeValue29.x;
vec4 nativeValue30=sourceSat(fma((r9).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r8).xxxx));r7.z=nativeValue30.z;
vec4 nativeValue31=fma((r0).zzzz,uintBitsToFloat(uvec4(0x41031670u,0x3ea685bau,0x40accccdu,0x3fb744ccu)),uintBitsToFloat(uvec4(0xc13e7418u,0xbf9a148cu,0x00000000u,0x3ee4b945u)));r8.xyzw=nativeValue31.xyzw;
vec4 nativeValue32=fma((r8).xyxx,(r0).wwww,(r8).zwzz);r8.xy=nativeValue32.xy;
vec4 nativeValue33=uintBitsToFloat(uvec4(greaterThanEqual((r0).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x3e851eb8u,0x3f800000u,0x00000000u))))*0xffffffffu);r9.xyz=nativeValue33.xyz;
vec4 nativeValue34=uintBitsToFloat((floatBitsToUint((r9).xyxz))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x3f800000u)))));r9.xyw=nativeValue34.xyw;
vec4 nativeValue35=((r9).ywwy)+((r9).xywx);r9.xyz=nativeValue35.xyz;
vec4 nativeValue36=((r9).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r9.xyz=nativeValue36.xyz;
vec4 nativeValue37=((r9).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r9.xyz=nativeValue37.xyz;
vec4 nativeValue38=fract((r9).xyzx);r9.xyz=nativeValue38.xyz;
vec4 nativeValue39=((r8).xyxx)*((r9).xyxx);r8.xy=nativeValue39.xy;
vec4 nativeValue40=((r8).xyxx)*(uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x00000000u,0x00000000u)));r8.xy=nativeValue40.xy;
vec4 nativeValue41=((r8).yyyy)+((r8).xxxx);r8.x=nativeValue41.x;
vec4 nativeValue42=fma((r9).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r8).xxxx);r8.x=nativeValue42.x;
vec4 nativeValue43=sourceSat(fma((r9).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r8).xxxx));r8.x=nativeValue43.x;
vec4 nativeValue44=fma((r8).xxxx,uintBitsToFloat(uvec4(0xbdcccccdu,0xbdcccccdu,0xbdcccccdu,0xbdcccccdu)),uintBitsToFloat(uvec4(0x3e4ccccdu,0x3e4ccccdu,0x3e4ccccdu,0x3e4ccccdu)));r8.y=nativeValue44.y;
vec4 nativeValue45=sourceSat((r2).xxxx);r9.z=nativeValue45.z;
vec4 nativeValue46=fma((r9).zzzz,uintBitsToFloat(uvec4(0x3e19999au,0x3e19999au,0x3e19999au,0x3e19999au)),uintBitsToFloat(uvec4(0x3dcccccdu,0x3dcccccdu,0x3dcccccdu,0x3dcccccdu)));r8.w=nativeValue46.w;
vec4 nativeValue47=((r0).yyyy)+(uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)));r0.y=nativeValue47.y;
vec4 nativeValue48=sourceSat((C_cb0[1]).zzzz);r10.x=nativeValue48.x;
vec4 nativeValue49=((r0).yyyy)*((r10).xxxx);r10.y=nativeValue49.y;
vec4 nativeValue50=fma((r0).zzzz,uintBitsToFloat(uvec4(0xc1e6b47au,0x410ab594u,0xbdd79421u,0x4130317bu)),uintBitsToFloat(uvec4(0x419038fcu,0xc195b83au,0x00000000u,0xbf7769bau)));r11.xyzw=nativeValue50.xyzw;
vec4 nativeValue51=fma((r11).xxxy,(r0).wwww,(r11).zzzw);r0.yw=nativeValue51.yw;
vec4 nativeValue52=uintBitsToFloat(uvec4(greaterThanEqual((r0).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x3ed47ae1u,0x3f800000u,0x00000000u))))*0xffffffffu);r11.xyz=nativeValue52.xyz;
vec4 nativeValue53=uintBitsToFloat((floatBitsToUint((r11).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r11.xyz=nativeValue53.xyz;
vec4 nativeValue54=((r11).yzyy)+((r11).xyxx);r11.xy=nativeValue54.xy;
vec4 nativeValue55=((r11).xyxx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x00000000u,0x00000000u)));r11.xy=nativeValue55.xy;
vec4 nativeValue56=((r11).xyxx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x00000000u,0x00000000u)));r11.xy=nativeValue56.xy;
vec4 nativeValue57=fract((r11).xyxx);r11.xy=nativeValue57.xy;
vec4 nativeValue58=((r0).yywy)*((r11).xxyx);r0.yz=nativeValue58.yz;
vec4 nativeValue59=((r0).yyzy)+((r0).yyzy);r0.yz=nativeValue59.yz;
vec4 nativeValue60=sourceSat(((r0).zzzz)+((r0).yyyy));r0.y=nativeValue60.y;
vec4 nativeValue61=((r0).yyyy)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r10.z=nativeValue61.z;
vec4 nativeValue62=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x0000000bu,0x0000000bu,0x0000000bu,0x0000000bu)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).xxxx));r0.x=nativeValue62.x;
vec4 nativeValue63=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r7.w=nativeValue63.w;
uint nativeUavAddress64=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress64<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress64]=(r7).yyzw;
vec4 nativeValue65=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r11.xyzw=nativeValue65.xyzw;
vec4 nativeValue66=uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x00000000u,0x00000000u));r9.xyw=nativeValue66.xyw;
uint nativeUavAddress67=(floatBitsToUint((r11).xxxx)).x;
if(nativeUavAddress67<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress67]=(r9).xyzw;
uint nativeUavAddress68=(floatBitsToUint((r11).yyyy)).x;
if(nativeUavAddress68<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress68]=(r1).xyzw;
uint nativeUavAddress69=(floatBitsToUint((r11).zzzz)).x;
if(nativeUavAddress69<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress69]=(r3).xyzw;
uint nativeUavAddress70=(floatBitsToUint((r11).wwww)).x;
if(nativeUavAddress70<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress70]=(r7).xyzw;
vec4 nativeValue71=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000005u,0x00000006u,0x00000007u,0x00000008u)))));r1.xyzw=nativeValue71.xyzw;
vec4 nativeValue72=(r5).zzzz;r4.z=nativeValue72.z;
vec4 nativeValue73=(r7).zzzz;r4.w=nativeValue73.w;
uint nativeUavAddress74=(floatBitsToUint((r1).xxxx)).x;
if(nativeUavAddress74<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress74]=(r4).xyzw;
vec4 nativeValue75=(r7).yyyy;r8.x=nativeValue75.x;
vec4 nativeValue76=(r5).yyyy;r8.z=nativeValue76.z;
uint nativeUavAddress77=(floatBitsToUint((r1).yyyy)).x;
if(nativeUavAddress77<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress77]=(r8).xyzw;
vec4 nativeValue78=(r5).wwww;r10.w=nativeValue78.w;
vec4 nativeValue79=(r6).xxxx;r10.x=nativeValue79.x;
uint nativeUavAddress80=(floatBitsToUint((r1).zzzz)).x;
if(nativeUavAddress80<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress80]=(r10).yzwx;
vec4 nativeValue81=(r2).xxxy;r5.zw=nativeValue81.zw;
uint nativeUavAddress82=(floatBitsToUint((r1).wwww)).x;
if(nativeUavAddress82<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress82]=(r5).xyzw;
vec4 nativeValue83=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000009u,0x0000000au,0x00000000u)))));r0.yz=nativeValue83.yz;
vec4 nativeValue84=(r2).zwzz;r6.xy=nativeValue84.xy;
uint nativeUavAddress85=(floatBitsToUint((r0).yyyy)).x;
if(nativeUavAddress85<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress85]=(r6).xyzw;
vec4 nativeValue86=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r10.yzw=nativeValue86.yzw;
uint nativeUavAddress87=(floatBitsToUint((r0).zzzz)).x;
if(nativeUavAddress87<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress87]=(r10).xyzw;
}
return;
}

void main(){d2SourceCompute();}
