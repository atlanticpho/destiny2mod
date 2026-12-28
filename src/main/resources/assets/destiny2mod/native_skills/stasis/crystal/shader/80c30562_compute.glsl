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
vec4 nativeValue20=uintBitsToFloat(uvec4(greaterThanEqual((r0).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x3ecac083u,0x3f800000u,0x00000000u))))*0xffffffffu);r8.xyz=nativeValue20.xyz;
vec4 nativeValue21=uintBitsToFloat((floatBitsToUint((r8).xyxz))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x3f800000u)))));r8.xyw=nativeValue21.xyw;
vec4 nativeValue22=((r8).ywwy)+((r8).xywx);r8.xyz=nativeValue22.xyz;
vec4 nativeValue23=((r8).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r8.xyz=nativeValue23.xyz;
vec4 nativeValue24=((r8).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r8.xyz=nativeValue24.xyz;
vec4 nativeValue25=fract((r8).xyzx);r8.xyz=nativeValue25.xyz;
vec4 nativeValue26=((r7).xyxx)*((r8).xyxx);r7.xy=nativeValue26.xy;
vec4 nativeValue27=((r7).xyxx)*(uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x00000000u,0x00000000u)));r7.xy=nativeValue27.xy;
vec4 nativeValue28=((r7).yyyy)+((r7).xxxx);r7.x=nativeValue28.x;
vec4 nativeValue29=fma((r8).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r7).xxxx);r7.x=nativeValue29.x;
vec4 nativeValue30=sourceSat(fma((r8).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r7).xxxx));r7.x=nativeValue30.x;
vec4 nativeValue31=((r7).xxxx)*(uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)));r6.z=nativeValue31.z;
vec4 nativeValue32=fma((r0).zzzz,uintBitsToFloat(uvec4(0x41031670u,0x3ea685bau,0x00000000u,0x3f9ab1f7u)),uintBitsToFloat(uvec4(0xc13e7418u,0xbf9a148cu,0x00000000u,0xc054e083u)));r7.xyzw=nativeValue32.xyzw;
vec4 nativeValue33=((r0).zzzz)*(uintBitsToFloat(uvec4(0x40478787u,0x40478787u,0x40478787u,0x40478787u)));r8.x=nativeValue33.x;
vec4 nativeValue34=fma((r0).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x40accccdu,0x3fb744ccu,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3ee4b945u,0x3f800000u)));r8.yzw=nativeValue34.yzw;
vec4 nativeValue35=fma((r7).xyzx,(r0).wwww,(r8).yzwy);r7.xyz=nativeValue35.xyz;
vec4 nativeValue36=uintBitsToFloat(uvec4(greaterThanEqual((r0).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3e851eb8u,0x3f800000u))))*0xffffffffu);r8.yzw=nativeValue36.yzw;
vec4 nativeValue37=uintBitsToFloat((floatBitsToUint((r8).yzyw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x3f800000u)))));r9.xyw=nativeValue37.xyw;
vec4 nativeValue38=((r9).yyww)+((r9).xxyw);r8.yzw=nativeValue38.yzw;
vec4 nativeValue39=((r8).yyzw)+(uintBitsToFloat(uvec4(0x00000000u,0x358637bdu,0x358637bdu,0x358637bdu)));r8.yzw=nativeValue39.yzw;
vec4 nativeValue40=((r8).yyzw)*(uintBitsToFloat(uvec4(0x00000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r8.yzw=nativeValue40.yzw;
vec4 nativeValue41=fract((r8).yyzw);r8.yzw=nativeValue41.yzw;
vec4 nativeValue42=((r8).yzyy)+((r8).yzyy);r9.xy=nativeValue42.xy;
vec4 nativeValue43=uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u));r9.z=nativeValue43.z;
vec4 nativeValue44=((r8).yyzw)*(uintBitsToFloat(uvec4(0x00000000u,0x40000000u,0x40000000u,0x3f800000u)));r8.yzw=nativeValue44.yzw;
vec4 nativeValue45=((r7).xyxx)*((r8).yzyy);r7.xy=nativeValue45.xy;
vec4 nativeValue46=((r7).yyyy)+((r7).xxxx);r7.x=nativeValue46.x;
vec4 nativeValue47=fma((r9).zzzz,(r8).wwww,(r7).xxxx);r7.x=nativeValue47.x;
vec4 nativeValue48=sourceSat(fma((r7).zzzz,(r9).wwww,(r7).xxxx));r7.x=nativeValue48.x;
vec4 nativeValue49=fma((r7).xxxx,uintBitsToFloat(uvec4(0xbdcccccdu,0xbdcccccdu,0xbdcccccdu,0xbdcccccdu)),uintBitsToFloat(uvec4(0x3e4ccccdu,0x3e4ccccdu,0x3e4ccccdu,0x3e4ccccdu)));r10.y=nativeValue49.y;
vec4 nativeValue50=sourceSat((r2).xyxx);r11.xy=nativeValue50.xy;
vec4 nativeValue51=fma((r11).yyyx,uintBitsToFloat(uvec4(0x3f000000u,0x00000000u,0x00000000u,0x3e19999au)),uintBitsToFloat(uvec4(0x40200000u,0x00000000u,0x00000000u,0x3dcccccdu)));r10.xw=nativeValue51.xw;
vec4 nativeValue52=sourceSat(fma((r7).wwww,(r0).wwww,(r8).xxxx));r7.x=nativeValue52.x;
vec4 nativeValue53=fma((r7).xxxx,uintBitsToFloat(uvec4(0x3f333333u,0x3f333333u,0x3f333333u,0x3f333333u)),uintBitsToFloat(uvec4(0x3e99999au,0x3e99999au,0x3e99999au,0x3e99999au)));r7.x=nativeValue53.x;
vec4 nativeValue54=((r7).xxxx)*((r10).xxxx);r7.x=nativeValue54.x;
vec4 nativeValue55=fma((r0).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x3fce2df1u,0x42a6aaabu,0x3ca6b2f2u)),uintBitsToFloat(uvec4(0x00000000u,0xc0286688u,0x00000000u,0x3f800453u)));r8.xyzw=nativeValue55.xyzw;
vec4 nativeValue56=fma((r8).xyxx,(r0).wwww,(r8).zwzz);r8.xy=nativeValue56.xy;
vec4 nativeValue57=uintBitsToFloat(uvec4(greaterThanEqual((r0).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x3c449ba6u,0x3f800000u,0x00000000u))))*0xffffffffu);r12.xyz=nativeValue57.xyz;
vec4 nativeValue58=uintBitsToFloat((floatBitsToUint((r12).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r12.xyz=nativeValue58.xyz;
vec4 nativeValue59=((r12).yyyz)+((r12).xxxy);r8.zw=nativeValue59.zw;
vec4 nativeValue60=((r8).zzzw)+(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x358637bdu,0x358637bdu)));r8.zw=nativeValue60.zw;
vec4 nativeValue61=((r8).zzzw)*(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f000000u,0x3f000000u)));r8.zw=nativeValue61.zw;
vec4 nativeValue62=fract((r8).zzzw);r8.zw=nativeValue62.zw;
vec4 nativeValue63=((r8).xyxx)*((r8).zwzz);r8.xy=nativeValue63.xy;
vec4 nativeValue64=((r8).xyxx)+((r8).xyxx);r8.xy=nativeValue64.xy;
vec4 nativeValue65=sourceSat(((r8).yyyy)+((r8).xxxx));r8.x=nativeValue65.x;
vec4 nativeValue66=((r8).xxxx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r7.y=nativeValue66.y;
vec4 nativeValue67=fma((r0).zzzz,uintBitsToFloat(uvec4(0x42cf5405u,0xbeaf876au,0x3f800000u,0xbf86052du)),uintBitsToFloat(uvec4(0xc22dd89eu,0x3f84d563u,0x3f800000u,0x3eb446b7u)));r8.xyzw=nativeValue67.xyzw;
vec4 nativeValue68=fma((r8).xxxy,(r0).wwww,(r8).zzzw);r0.zw=nativeValue68.zw;
vec4 nativeValue69=((r9).xxxy)*((r0).zzzw);r0.zw=nativeValue69.zw;
vec4 nativeValue70=sourceSat(((r0).wwww)+((r0).zzzz));r0.z=nativeValue70.z;
vec4 nativeValue71=fma((r0).zzzz,uintBitsToFloat(uvec4(0x40800000u,0x40800000u,0x40800000u,0x40800000u)),uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r7.z=nativeValue71.z;
vec4 nativeValue72=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x0000000au,0x0000000au,0x0000000au,0x0000000au)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).xxxx));r0.x=nativeValue72.x;
vec4 nativeValue73=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r6.w=nativeValue73.w;
uint nativeUavAddress74=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress74<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress74]=(r6).yyzw;
vec4 nativeValue75=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r8.xyzw=nativeValue75.xyzw;
vec4 nativeValue76=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3e800000u,0x00000000u));r11.zw=nativeValue76.zw;
uint nativeUavAddress77=(floatBitsToUint((r8).xxxx)).x;
if(nativeUavAddress77<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress77]=(r11).zzxw;
uint nativeUavAddress78=(floatBitsToUint((r8).yyyy)).x;
if(nativeUavAddress78<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress78]=(r1).xyzw;
uint nativeUavAddress79=(floatBitsToUint((r8).zzzz)).x;
if(nativeUavAddress79<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress79]=(r3).xyzw;
uint nativeUavAddress80=(floatBitsToUint((r8).wwww)).x;
if(nativeUavAddress80<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress80]=(r6).xyzw;
vec4 nativeValue81=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000005u,0x00000006u,0x00000007u,0x00000008u)))));r1.xyzw=nativeValue81.xyzw;
vec4 nativeValue82=(r5).wwww;r4.z=nativeValue82.z;
vec4 nativeValue83=(r6).zzzz;r4.w=nativeValue83.w;
uint nativeUavAddress84=(floatBitsToUint((r1).xxxx)).x;
if(nativeUavAddress84<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress84]=(r4).xyzw;
vec4 nativeValue85=(r6).yyyy;r10.x=nativeValue85.x;
vec4 nativeValue86=(r5).yyyy;r10.z=nativeValue86.z;
uint nativeUavAddress87=(floatBitsToUint((r1).yyyy)).x;
if(nativeUavAddress87<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress87]=(r10).xyzw;
vec4 nativeValue88=(r5).zzzz;r7.w=nativeValue88.w;
uint nativeUavAddress89=(floatBitsToUint((r1).zzzz)).x;
if(nativeUavAddress89<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress89]=(r7).xyzw;
vec4 nativeValue90=(r0).yyyy;r5.w=nativeValue90.w;
vec4 nativeValue91=(r2).xxxx;r5.z=nativeValue91.z;
uint nativeUavAddress92=(floatBitsToUint((r1).wwww)).x;
if(nativeUavAddress92<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress92]=(r5).wxyz;
vec4 nativeValue93=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000009u,0x00000009u,0x00000009u,0x00000009u)))));r0.y=nativeValue93.y;
vec4 nativeValue94=(r2).yzwy;r5.xyz=nativeValue94.xyz;
uint nativeUavAddress95=(floatBitsToUint((r0).yyyy)).x;
if(nativeUavAddress95<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress95]=(r5).xyzw;
}
return;
}

void main(){d2SourceCompute();}
