#version 430
layout(local_size_x=64,local_size_y=1,local_size_z=1)in;
uniform vec4 C_cb0[91];
uniform vec4 C_cb13[1];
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
vec4 nativeValue5=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000005u,0x00000005u,0x00000005u,0x00000005u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).yyyy));r0.y=nativeValue5.y;
vec4 nativeValue6=sourceLoad_t0(floatBitsToUint((r0).yyyy)).xyzw;r1.xyzw=nativeValue6.xyzw;
vec4 nativeValue7=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r2.xyzw=nativeValue7.xyzw;
vec4 nativeValue8=sourceLoad_t0(floatBitsToUint((r2).xxxx)).xyzw;r3.xyzw=nativeValue8.xyzw;
vec4 nativeValue9=sourceLoad_t0(floatBitsToUint((r2).yyyy)).zxyw;r0.yzw=nativeValue9.yzw;
vec4 nativeValue10=sourceLoad_t0(floatBitsToUint((r2).zzzz)).xyzw;r4.xyzw=nativeValue10.xyzw;
vec4 nativeValue11=sourceLoad_t0(floatBitsToUint((r2).wwww)).zwxy;r2.zw=nativeValue11.zw;
vec4 nativeValue12=sourceSat((r1).wwww);r5.x=nativeValue12.x;
vec4 nativeValue13=((r5).xxxx)*(uintBitsToFloat(uvec4(0x4041f07cu,0x4041f07cu,0x4041f07cu,0x4041f07cu)));r5.y=nativeValue13.y;
vec4 nativeValue14=uintBitsToFloat(uvec4(greaterThanEqual((r5).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x3ea8f5c3u,0x3f800000u,0x00000000u))))*0xffffffffu);r6.xyz=nativeValue14.xyz;
vec4 nativeValue15=uintBitsToFloat((floatBitsToUint((r6).xyxz))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x3f800000u)))));r6.xyw=nativeValue15.xyw;
vec4 nativeValue16=((r6).ywwy)+((r6).xywx);r6.xyz=nativeValue16.xyz;
vec4 nativeValue17=((r6).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r6.xyz=nativeValue17.xyz;
vec4 nativeValue18=((r6).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r6.xyz=nativeValue18.xyz;
vec4 nativeValue19=fract((r6).xyzx);r6.xyz=nativeValue19.xyz;
vec4 nativeValue20=((r5).yyyy)*((r6).xxxx);r6.x=nativeValue20.x;
vec4 nativeValue21=((r6).xxyx)*(uintBitsToFloat(uvec4(0x00000000u,0x40000000u,0x40000000u,0x00000000u)));r5.yz=nativeValue21.yz;
vec4 nativeValue22=((r5).zzzz)+((r5).yyyy);r5.y=nativeValue22.y;
vec4 nativeValue23=fma((r6).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r5).yyyy);r5.y=nativeValue23.y;
vec4 nativeValue24=fma((r6).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r5).yyyy);r5.y=nativeValue24.y;
vec4 nativeValue25=sourceMin((r5).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r5.y=nativeValue25.y;
vec4 nativeValue26=fma((r5).yyyy,uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0xbf000000u,0xbf000000u)),uintBitsToFloat(uvec4(0x3f19999au,0x3f19999au,0x3f19999au,0x3f19999au)));r5.y=nativeValue26.y;
vec4 nativeValue27=-((r5).yyyy);r6.z=nativeValue27.z;
vec4 nativeValue28=sourceSat((r4).yxzw);r7.xyzw=nativeValue28.xyzw;
vec4 nativeValue29=fma((r5).xxxx,uintBitsToFloat(uvec4(0x3e4ccccdu,0x3e4ccccdu,0x3e4ccccdu,0x3e4ccccdu)),(r7).xxxx);r8.z=nativeValue29.z;
vec4 nativeValue30=fma((r7).zzxw,uintBitsToFloat(uvec4(0x00000000u,0x3f5cf441u,0x40800000u,0x3f180c63u)),uintBitsToFloat(uvec4(0x00000000u,0x3df5a7d2u,0xc0400000u,0xbea475e6u)));r5.yzw=nativeValue30.yzw;
vec4 nativeValue31=((r7).zwzz)*((r7).zwzz);r9.xy=nativeValue31.xy;
vec4 nativeValue32=((r5).yyyy)*((r9).xxxx);r5.y=nativeValue32.y;
vec4 nativeValue33=fma((r7).zzzz,uintBitsToFloat(uvec4(0x3c8ad8a1u,0x3c8ad8a1u,0x3c8ad8a1u,0x3c8ad8a1u)),(r5).yyyy);r5.y=nativeValue33.y;
vec4 nativeValue34=((r5).yyyy)+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r10.y=nativeValue34.y;
vec4 nativeValue35=(uintBitsToFloat(uvec4(0x3d4ccccdu,0x00000000u,0x3d08882fu,0x00000000u)))*((C_cb13[0]).xxxx);r9.xz=nativeValue35.xz;
vec4 nativeValue36=fract((r9).xxzx);r9.xz=nativeValue36.xz;
vec4 nativeValue37=fma((r7).yyyy,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r5.y=nativeValue37.y;
vec4 nativeValue38=uintBitsToFloat(uvec4(greaterThanEqual((r7).yyxx,uintBitsToFloat(uvec4(0x3f000000u,0x3f800000u,0x3f400000u,0x3f800000u))))*0xffffffffu);r11.xyzw=nativeValue38.xyzw;
vec4 nativeValue39=uintBitsToFloat((floatBitsToUint((r11).xzyw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r11.xyzw=nativeValue39.xyzw;
vec4 nativeValue40=((r11).zzww)+((r11).xzyw);r12.xyzw=nativeValue40.xyzw;
vec4 nativeValue41=((r12).xyzw)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu)));r12.xyzw=nativeValue41.xyzw;
vec4 nativeValue42=((r12).xyzw)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r12.xyzw=nativeValue42.xyzw;
vec4 nativeValue43=fract((r12).xyzw);r12.xyzw=nativeValue43.xyzw;
vec4 nativeValue44=((r5).yyyy)*((r12).xxxx);r12.x=nativeValue44.x;
vec4 nativeValue45=((r12).xxyx)*(uintBitsToFloat(uvec4(0x40000000u,0x00000000u,0x40000000u,0x00000000u)));r7.xz=nativeValue45.xz;
vec4 nativeValue46=((r7).zzzz)+((r7).xxxx);r5.y=nativeValue46.y;
vec4 nativeValue47=sourceSat(fma((r11).zzzz,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r5).yyyy));r5.y=nativeValue47.y;
vec4 nativeValue48=((r5).yyyy)+((r9).xxxx);r13.z=nativeValue48.z;
vec4 nativeValue49=((r5).zzzz)*((r12).zzzz);r12.x=nativeValue49.x;
vec4 nativeValue50=((r12).xxwx)*(uintBitsToFloat(uvec4(0x00000000u,0x40000000u,0x40000000u,0x00000000u)));r5.yz=nativeValue50.yz;
vec4 nativeValue51=((r5).zzzz)+((r5).yyyy);r5.y=nativeValue51.y;
vec4 nativeValue52=sourceSat(fma((r11).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r5).yyyy));r5.y=nativeValue52.y;
vec4 nativeValue53=((r5).yyyy)+((r9).zzzz);r11.z=nativeValue53.z;
vec4 nativeValue54=fma((r7).yyyw,uintBitsToFloat(uvec4(0x3ef8beb6u,0x00000000u,0x403a39c1u,0xbfa2e8b8u)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0xbff47382u,0x3f800000u)));r7.xzw=nativeValue54.xzw;
vec4 nativeValue55=uintBitsToFloat(uvec4(greaterThanEqual((r7).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f49b270u,0x3f800000u))))*0xffffffffu);r9.xzw=nativeValue55.xzw;
vec4 nativeValue56=uintBitsToFloat((floatBitsToUint((r9).xzxw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x3f800000u)))));r12.xyw=nativeValue56.xyw;
vec4 nativeValue57=((r12).yyww)+((r12).xxyw);r9.xzw=nativeValue57.xzw;
vec4 nativeValue58=((r9).xxzw)+(uintBitsToFloat(uvec4(0x358637bdu,0x00000000u,0x358637bdu,0x358637bdu)));r9.xzw=nativeValue58.xzw;
vec4 nativeValue59=((r9).xxzw)*(uintBitsToFloat(uvec4(0x3f000000u,0x00000000u,0x3f000000u,0x3f000000u)));r9.xzw=nativeValue59.xzw;
vec4 nativeValue60=fract((r9).xxzw);r9.xzw=nativeValue60.xzw;
vec4 nativeValue61=((r7).xxzx)*((r9).xxzx);r5.yz=nativeValue61.yz;
vec4 nativeValue62=((r5).yyzy)*(uintBitsToFloat(uvec4(0x00000000u,0x40000000u,0x40000000u,0x00000000u)));r5.yz=nativeValue62.yz;
vec4 nativeValue63=((r5).zzzz)+((r5).yyyy);r5.y=nativeValue63.y;
vec4 nativeValue64=fma((r9).wwww,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r5).yyyy);r5.y=nativeValue64.y;
vec4 nativeValue65=sourceSat(fma((r12).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r5).yyyy));r5.y=nativeValue65.y;
vec4 nativeValue66=fma((r5).yyyy,uintBitsToFloat(uvec4(0x40400000u,0x3ee66666u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x40a00000u,0x3d4ccccdu,0x3f800000u,0x00000000u)));r12.xyz=nativeValue66.xyz;
vec4 nativeValue67=fma((r5).xxxx,uintBitsToFloat(uvec4(0x00000000u,0xc180dbedu,0x417e4c10u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0x4140dbaeu,0xc20eef9au,0x00000000u)));r5.yz=nativeValue67.yz;
vec4 nativeValue68=fma((r5).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x41be4c4eu,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0xc07c9918u,0x00000000u)));r7.xz=nativeValue68.xz;
vec4 nativeValue69=((r5).xxxx)*((r5).xxxx);r9.x=nativeValue69.x;
vec4 nativeValue70=fma((r5).yyzy,(r9).xxxx,(r7).xxzx);r5.yz=nativeValue70.yz;
vec4 nativeValue71=uintBitsToFloat(uvec4(greaterThanEqual((r5).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3eff6dfcu,0x3f800000u))))*0xffffffffu);r9.xzw=nativeValue71.xzw;
vec4 nativeValue72=uintBitsToFloat((floatBitsToUint((r9).xxzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x00000000u,0x3f800000u,0x3f800000u)))));r9.xzw=nativeValue72.xzw;
vec4 nativeValue73=((r9).zzwz)+((r9).xxzx);r7.xz=nativeValue73.xz;
vec4 nativeValue74=((r7).xxzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x00000000u,0x358637bdu,0x00000000u)));r7.xz=nativeValue74.xz;
vec4 nativeValue75=((r7).xxzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x00000000u,0x3f000000u,0x00000000u)));r7.xz=nativeValue75.xz;
vec4 nativeValue76=fract((r7).xxzx);r7.xz=nativeValue76.xz;
vec4 nativeValue77=((r5).yzyy)*((r7).xzxx);r5.xy=nativeValue77.xy;
vec4 nativeValue78=((r5).xyxx)+((r5).xyxx);r5.xy=nativeValue78.xy;
vec4 nativeValue79=sourceSat(((r5).yyyy)+((r5).xxxx));r10.z=nativeValue79.z;
vec4 nativeValue80=sourceSat(fma((r5).wwww,(r9).yyyy,(r7).wwww));r5.x=nativeValue80.x;
vec4 nativeValue81=fma((r5).xxxx,uintBitsToFloat(uvec4(0x3f4ccccdu,0x3f4ccccdu,0x3f4ccccdu,0x3f4ccccdu)),uintBitsToFloat(uvec4(0x3e4ccccdu,0x3e4ccccdu,0x3e4ccccdu,0x3e4ccccdu)));r5.x=nativeValue81.x;
vec4 nativeValue82=((r5).xxxx)*(uintBitsToFloat(uvec4(0x42c80000u,0x42c80000u,0x42c80000u,0x42c80000u)));r10.w=nativeValue82.w;
vec4 nativeValue83=sourceSat((r2).wwww);r5.x=nativeValue83.x;
vec4 nativeValue84=fma((r5).xxxx,uintBitsToFloat(uvec4(0xbca3d708u,0xbca3d708u,0xbca3d708u,0xbca3d708u)),uintBitsToFloat(uvec4(0x3e851eb8u,0x3e851eb8u,0x3e851eb8u,0x3e851eb8u)));r5.y=nativeValue84.y;
vec4 nativeValue85=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x0000000au,0x0000000au,0x0000000au,0x0000000au)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).xxxx));r0.x=nativeValue85.x;
vec4 nativeValue86=uintBitsToFloat(uvec4(0x3f800000u,0x3dcccccdu,0x00000000u,0x00000000u));r8.xy=nativeValue86.xy;
vec4 nativeValue87=(r7).yyyy;r8.w=nativeValue87.w;
uint nativeUavAddress88=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress88<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress88]=(r8).xyzw;
vec4 nativeValue89=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r7.xyzw=nativeValue89.xyzw;
vec4 nativeValue90=uintBitsToFloat(uvec4(0x3fc00000u,0x3f800000u,0x00000000u,0x00000000u));r13.xyw=nativeValue90.xyw;
uint nativeUavAddress91=(floatBitsToUint((r7).xxxx)).x;
if(nativeUavAddress91<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress91]=(r13).xyzw;
vec4 nativeValue92=uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x00000000u));r11.xyw=nativeValue92.xyw;
uint nativeUavAddress93=(floatBitsToUint((r7).yyyy)).x;
if(nativeUavAddress93<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress93]=(r11).xyzw;
uint nativeUavAddress94=(floatBitsToUint((r7).zzzz)).x;
if(nativeUavAddress94<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress94]=(r1).xyzw;
uint nativeUavAddress95=(floatBitsToUint((r7).wwww)).x;
if(nativeUavAddress95<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress95]=(r3).xyzw;
vec4 nativeValue96=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000005u,0x00000006u,0x00000007u,0x00000008u)))));r1.xyzw=nativeValue96.xyzw;
vec4 nativeValue97=uintBitsToFloat(uvec4(0x3f800000u,0xbf800000u,0x00000000u,0x00000000u));r6.xy=nativeValue97.xy;
vec4 nativeValue98=(r0).yyyy;r6.w=nativeValue98.w;
uint nativeUavAddress99=(floatBitsToUint((r1).xxxx)).x;
if(nativeUavAddress99<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress99]=(r6).xyzw;
vec4 nativeValue100=(r0).zzzz;r12.w=nativeValue100.w;
uint nativeUavAddress101=(floatBitsToUint((r1).yyyy)).x;
if(nativeUavAddress101<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress101]=(r12).xyzw;
vec4 nativeValue102=(r8).wwww;r10.x=nativeValue102.x;
uint nativeUavAddress103=(floatBitsToUint((r1).zzzz)).x;
if(nativeUavAddress103<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress103]=(r10).xyzw;
vec4 nativeValue104=(r0).wwww;r5.x=nativeValue104.x;
vec4 nativeValue105=(r4).xxxy;r5.zw=nativeValue105.zw;
uint nativeUavAddress106=(floatBitsToUint((r1).wwww)).x;
if(nativeUavAddress106<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress106]=(r5).xyzw;
vec4 nativeValue107=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000009u,0x00000009u,0x00000009u,0x00000009u)))));r0.y=nativeValue107.y;
vec4 nativeValue108=(r4).zwzz;r2.xy=nativeValue108.xy;
uint nativeUavAddress109=(floatBitsToUint((r0).yyyy)).x;
if(nativeUavAddress109<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress109]=(r2).xyzw;
}
return;
}

void main(){d2SourceCompute();}
