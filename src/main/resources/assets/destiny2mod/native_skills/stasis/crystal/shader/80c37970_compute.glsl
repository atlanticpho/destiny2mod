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
vec4 r0,r1,r2,r3,r4,r5,r6,r7,r8,r9,r10,r11,r12,r13;
vec4 nativeValue0=(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)))+((C_cb0[88]).xxxx);r0.x=nativeValue0.x;
vec4 nativeValue1=uintBitsToFloat(sourceFtou((r0).xxxx));r0.x=nativeValue1.x;
vec4 nativeValue2=uintBitsToFloat(uvec4(lessThan(floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx),floatBitsToUint((r0).xxxx)))*0xffffffffu);r0.x=nativeValue2.x;
if(floatBitsToUint((r0).xxxx).x!=0u){
vec4 nativeValue3=uintBitsToFloat(sourceFtou((C_cb0[90]).xxxx));r0.x=nativeValue3.x;
vec4 nativeValue4=uintBitsToFloat(sourceFtou((C_cb0[89]).xxxx));r0.y=nativeValue4.y;
vec4 nativeValue5=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000007u,0x00000007u,0x00000007u,0x00000007u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).yyyy));r0.y=nativeValue5.y;
vec4 nativeValue6=sourceLoad_t0(floatBitsToUint((r0).yyyy)).xyzw;r1.xyzw=nativeValue6.xyzw;
vec4 nativeValue7=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r2.xyzw=nativeValue7.xyzw;
vec4 nativeValue8=sourceLoad_t0(floatBitsToUint((r2).xxxx)).xyzw;r3.xyzw=nativeValue8.xyzw;
vec4 nativeValue9=sourceLoad_t0(floatBitsToUint((r2).yyyy)).xyzw;r4.zw=nativeValue9.zw;
vec4 nativeValue10=sourceLoad_t0(floatBitsToUint((r2).zzzz)).yzxw;r0.zw=nativeValue10.zw;
vec4 nativeValue11=sourceLoad_t0(floatBitsToUint((r2).wwww)).xyzw;r2.xyzw=nativeValue11.xyzw;
vec4 nativeValue12=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000005u,0x00000006u,0x00000000u,0x00000000u)))));r5.xy=nativeValue12.xy;
vec4 nativeValue13=sourceLoad_t0(floatBitsToUint((r5).xxxx)).xyzw;r6.xyzw=nativeValue13.xyzw;
vec4 nativeValue14=sourceLoad_t0(floatBitsToUint((r5).yyyy)).xyzw;r5.xyzw=nativeValue14.xyzw;
vec4 nativeValue15=sourceSat((r2).xzwx);r7.xyz=nativeValue15.xyz;
vec4 nativeValue16=sourceSat((r3).wwww);r0.y=nativeValue16.y;
vec4 nativeValue17=fma((r0).yyyy,uintBitsToFloat(uvec4(0x3d80e0ebu,0xc0a7e2b0u,0x3d000000u,0xc1d40e28u)),uintBitsToFloat(uvec4(0x3ec434c2u,0x41bdfc20u,0x00000000u,0x41101588u)));r8.xyzw=nativeValue17.xyzw;
vec4 nativeValue18=((r0).yyyy)*((r0).yyyy);r7.w=nativeValue18.w;
vec4 nativeValue19=fma((r8).xyxx,(r7).wwww,(r8).zwzz);r8.xy=nativeValue19.xy;
vec4 nativeValue20=uintBitsToFloat(uvec4(greaterThanEqual((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3f451eb8u,0x3f800000u,0x00000000u))))*0xffffffffu);r9.xyz=nativeValue20.xyz;
vec4 nativeValue21=uintBitsToFloat((floatBitsToUint((r9).xyxz))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x3f800000u)))));r9.xyw=nativeValue21.xyw;
vec4 nativeValue22=((r9).ywwy)+((r9).xywx);r9.xyz=nativeValue22.xyz;
vec4 nativeValue23=((r9).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r9.xyz=nativeValue23.xyz;
vec4 nativeValue24=((r9).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r9.xyz=nativeValue24.xyz;
vec4 nativeValue25=fract((r9).xyzx);r9.xyz=nativeValue25.xyz;
vec4 nativeValue26=((r8).xyxx)*((r9).xyxx);r8.xy=nativeValue26.xy;
vec4 nativeValue27=((r8).xyxx)*(uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x00000000u,0x00000000u)));r8.xy=nativeValue27.xy;
vec4 nativeValue28=((r8).yyyy)+((r8).xxxx);r8.x=nativeValue28.x;
vec4 nativeValue29=fma((r9).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r8).xxxx);r8.x=nativeValue29.x;
vec4 nativeValue30=sourceSat(fma((r9).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r8).xxxx));r8.z=nativeValue30.z;
vec4 nativeValue31=fma((r0).yyyy,uintBitsToFloat(uvec4(0x41031670u,0x3ea685bau,0x40accccdu,0x3fb744ccu)),uintBitsToFloat(uvec4(0xc13e7418u,0xbf9a148cu,0x00000000u,0x3ee4b945u)));r9.xyzw=nativeValue31.xyzw;
vec4 nativeValue32=fma((r9).xyxx,(r7).wwww,(r9).zwzz);r9.xy=nativeValue32.xy;
vec4 nativeValue33=uintBitsToFloat(uvec4(greaterThanEqual((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3e851eb8u,0x3f800000u,0x00000000u))))*0xffffffffu);r10.xyz=nativeValue33.xyz;
vec4 nativeValue34=uintBitsToFloat((floatBitsToUint((r10).xyxz))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x3f800000u)))));r10.xyw=nativeValue34.xyw;
vec4 nativeValue35=((r10).ywwy)+((r10).xywx);r10.xyz=nativeValue35.xyz;
vec4 nativeValue36=((r10).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r10.xyz=nativeValue36.xyz;
vec4 nativeValue37=((r10).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r10.xyz=nativeValue37.xyz;
vec4 nativeValue38=fract((r10).xyzx);r10.xyz=nativeValue38.xyz;
vec4 nativeValue39=((r9).xyxx)*((r10).xyxx);r9.xy=nativeValue39.xy;
vec4 nativeValue40=((r9).xyxx)*(uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x00000000u,0x00000000u)));r9.xy=nativeValue40.xy;
vec4 nativeValue41=((r9).yyyy)+((r9).xxxx);r8.y=nativeValue41.y;
vec4 nativeValue42=fma((r10).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r8).yyyy);r8.y=nativeValue42.y;
vec4 nativeValue43=sourceSat(fma((r10).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r8).yyyy));r8.y=nativeValue43.y;
vec4 nativeValue44=fma((r8).yyyy,uintBitsToFloat(uvec4(0xbdcccccdu,0xbdcccccdu,0xbdcccccdu,0xbdcccccdu)),uintBitsToFloat(uvec4(0x3e4ccccdu,0x3e4ccccdu,0x3e4ccccdu,0x3e4ccccdu)));r9.w=nativeValue44.w;
vec4 nativeValue45=fma((r7).xxxx,uintBitsToFloat(uvec4(0x3ee66668u,0x3ee66668u,0x3ee66668u,0x3ee66668u)),uintBitsToFloat(uvec4(0x3f400000u,0x3f400000u,0x3f400000u,0x3f400000u)));r8.x=nativeValue45.x;
vec4 nativeValue46=sourceSat((r6).xxxx);r10.w=nativeValue46.w;
vec4 nativeValue47=fma((r0).yyyy,uintBitsToFloat(uvec4(0xbecccccdu,0xc00af46fu,0xbf98f6e0u,0x00000000u)),uintBitsToFloat(uvec4(0x3f933333u,0x3f581a37u,0x3fdea1e0u,0x00000000u)));r11.xyz=nativeValue47.xyz;
vec4 nativeValue48=((r7).wwww)*((r11).xxxx);r8.y=nativeValue48.y;
vec4 nativeValue49=fma((r0).yyyy,uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)),(r8).yyyy);r8.y=nativeValue49.y;
vec4 nativeValue50=sourceMin((r8).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r8.y=nativeValue50.y;
vec4 nativeValue51=fma((r8).yyyy,uintBitsToFloat(uvec4(0x40a00000u,0xc0200000u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0x3f000000u,0x00000000u,0x00000000u)));r4.xy=nativeValue51.xy;
vec4 nativeValue52=((r7).xxxx)+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r7.x=nativeValue52.x;
vec4 nativeValue53=fma((r0).yyyy,uintBitsToFloat(uvec4(0x3fb13b19u,0x3e378034u,0xc3272a33u,0x4089ea1cu)),uintBitsToFloat(uvec4(0x00000000u,0x3e8d93e6u,0x42673c97u,0xc0fd93cdu)));r12.xyzw=nativeValue53.xyzw;
vec4 nativeValue54=fma((r11).yzyy,(r7).wwww,(r12).xyxx);r11.xy=nativeValue54.xy;
vec4 nativeValue55=uintBitsToFloat(uvec4(greaterThanEqual((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3ecf5c29u,0x3f800000u,0x00000000u))))*0xffffffffu);r13.xyz=nativeValue55.xyz;
vec4 nativeValue56=uintBitsToFloat((floatBitsToUint((r13).xyxz))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x3f800000u)))));r13.xyw=nativeValue56.xyw;
vec4 nativeValue57=((r13).ywwy)+((r13).xywx);r13.xyz=nativeValue57.xyz;
vec4 nativeValue58=((r13).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r13.xyz=nativeValue58.xyz;
vec4 nativeValue59=((r13).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r13.xyz=nativeValue59.xyz;
vec4 nativeValue60=fract((r13).xyzx);r13.xyz=nativeValue60.xyz;
vec4 nativeValue61=((r11).xyxx)*((r13).xyxx);r11.xy=nativeValue61.xy;
vec4 nativeValue62=((r11).xyxx)*(uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x00000000u,0x00000000u)));r11.xy=nativeValue62.xy;
vec4 nativeValue63=((r11).yyyy)+((r11).xxxx);r8.y=nativeValue63.y;
vec4 nativeValue64=fma((r13).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r8).yyyy);r8.y=nativeValue64.y;
vec4 nativeValue65=sourceSat(fma((r13).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r8).yyyy));r8.y=nativeValue65.y;
vec4 nativeValue66=fma((r8).yyyy,uintBitsToFloat(uvec4(0x3f400000u,0x3f400000u,0x3f400000u,0x3f400000u)),uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)));r8.y=nativeValue66.y;
vec4 nativeValue67=((r7).xxxx)*((r8).yyyy);r11.x=nativeValue67.x;
vec4 nativeValue68=fma((r0).yyyy,uintBitsToFloat(uvec4(0xbdd79421u,0x403ad289u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0x3f320371u,0x00000000u,0x00000000u)));r12.xy=nativeValue68.xy;
vec4 nativeValue69=fma((r12).zzzw,(r7).wwww,(r12).xxxy);r7.xw=nativeValue69.xw;
vec4 nativeValue70=uintBitsToFloat(uvec4(greaterThanEqual((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3e6b851fu,0x3f800000u,0x00000000u))))*0xffffffffu);r12.xyz=nativeValue70.xyz;
vec4 nativeValue71=uintBitsToFloat((floatBitsToUint((r12).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r12.xyz=nativeValue71.xyz;
vec4 nativeValue72=((r12).yzyy)+((r12).xyxx);r12.xy=nativeValue72.xy;
vec4 nativeValue73=((r12).xyxx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x00000000u,0x00000000u)));r12.xy=nativeValue73.xy;
vec4 nativeValue74=((r12).xyxx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x00000000u,0x00000000u)));r12.xy=nativeValue74.xy;
vec4 nativeValue75=fract((r12).xyxx);r12.xy=nativeValue75.xy;
vec4 nativeValue76=((r7).xxxw)*((r12).xxxy);r7.xw=nativeValue76.xw;
vec4 nativeValue77=((r7).xxxw)+((r7).xxxw);r7.xw=nativeValue77.xw;
vec4 nativeValue78=sourceSat(((r7).wwww)+((r7).xxxx));r0.y=nativeValue78.y;
vec4 nativeValue79=((r0).yyyy)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r11.y=nativeValue79.y;
vec4 nativeValue80=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x0000000eu,0x0000000eu,0x0000000eu,0x0000000eu)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).xxxx));r0.x=nativeValue80.x;
vec4 nativeValue81=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r8.w=nativeValue81.w;
uint nativeUavAddress82=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress82<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress82]=(r8).xxzw;
vec4 nativeValue83=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r12.xyzw=nativeValue83.xyzw;
vec4 nativeValue84=uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u));r13.x=nativeValue84.x;
vec4 nativeValue85=(C_cb0[2]).yyyy;r13.z=nativeValue85.z;
vec4 nativeValue86=(r7).zzzz;r13.w=nativeValue86.w;
uint nativeUavAddress87=(floatBitsToUint((r12).xxxx)).x;
if(nativeUavAddress87<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress87]=(r13).xxzw;
vec4 nativeValue88=uintBitsToFloat(uvec4(0x3fc00000u,0x3fc00000u,0x00000000u,0x00000000u));r10.xy=nativeValue88.xy;
vec4 nativeValue89=(C_cb0[2]).zzzz;r10.z=nativeValue89.z;
uint nativeUavAddress90=(floatBitsToUint((r12).yyyy)).x;
if(nativeUavAddress90<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress90]=(r10).xywz;
vec4 nativeValue91=uintBitsToFloat(uvec4(0x3e800000u,0x00000000u,0x00000000u,0x00000000u));r13.xw=nativeValue91.xw;
vec4 nativeValue92=(r7).yyyy;r13.z=nativeValue92.z;
uint nativeUavAddress93=(floatBitsToUint((r12).zzzz)).x;
if(nativeUavAddress93<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress93]=(r13).xxzw;
uint nativeUavAddress94=(floatBitsToUint((r12).wwww)).x;
if(nativeUavAddress94<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress94]=(r1).xyzw;
vec4 nativeValue95=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000005u,0x00000006u,0x00000007u,0x00000008u)))));r1.xyzw=nativeValue95.xyzw;
uint nativeUavAddress96=(floatBitsToUint((r1).xxxx)).x;
if(nativeUavAddress96<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress96]=(r3).xyzw;
uint nativeUavAddress97=(floatBitsToUint((r1).yyyy)).x;
if(nativeUavAddress97<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress97]=(r8).xxzw;
uint nativeUavAddress98=(floatBitsToUint((r1).zzzz)).x;
if(nativeUavAddress98<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress98]=(r4).xyzw;
vec4 nativeValue99=(r0).zzzz;r9.x=nativeValue99.x;
vec4 nativeValue100=(r8).zzxz;r9.yz=nativeValue100.yz;
uint nativeUavAddress101=(floatBitsToUint((r1).wwww)).x;
if(nativeUavAddress101<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress101]=(r9).xyzw;
vec4 nativeValue102=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000009u,0x0000000au,0x0000000bu,0x0000000cu)))));r1.xyzw=nativeValue102.xyzw;
vec4 nativeValue103=(r2).yyyy;r10.x=nativeValue103.x;
vec4 nativeValue104=fma((r7).yyzy,uintBitsToFloat(uvec4(0x00000000u,0x3e800000u,0x3f800000u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0x3e800000u,0x00000000u,0x00000000u)));r10.yz=nativeValue104.yz;
uint nativeUavAddress105=(floatBitsToUint((r1).xxxx)).x;
if(nativeUavAddress105<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress105]=(r10).xyzw;
vec4 nativeValue106=(r0).wwww;r11.z=nativeValue106.z;
vec4 nativeValue107=(r5).wwww;r11.w=nativeValue107.w;
uint nativeUavAddress108=(floatBitsToUint((r1).yyyy)).x;
if(nativeUavAddress108<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress108]=(r11).xyzw;
uint nativeUavAddress109=(floatBitsToUint((r1).zzzz)).x;
if(nativeUavAddress109<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress109]=(r2).xyzw;
uint nativeUavAddress110=(floatBitsToUint((r1).wwww)).x;
if(nativeUavAddress110<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress110]=(r6).xyzw;
vec4 nativeValue111=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x0000000du,0x0000000du,0x0000000du,0x0000000du)))));r0.y=nativeValue111.y;
uint nativeUavAddress112=(floatBitsToUint((r0).yyyy)).x;
if(nativeUavAddress112<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress112]=(r5).xyzw;
}
return;
}

void main(){d2SourceCompute();}
