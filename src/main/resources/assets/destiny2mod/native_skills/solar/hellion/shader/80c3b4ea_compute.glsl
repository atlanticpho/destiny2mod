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
vec4 nativeValue5=uintBitsToFloat((floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx))<<(floatBitsToUint(uintBitsToFloat(uvec4(0x00000002u,0x00000002u,0x00000002u,0x00000002u)))&uvec4(31u)));r0.z=nativeValue5.z;
vec4 nativeValue6=uintBitsToFloat((floatBitsToUint((r0).zzzz))+(floatBitsToUint((r0).yyyy)));r0.y=nativeValue6.y;
vec4 nativeValue7=sourceLoad_t0(floatBitsToUint((r0).yyyy)).xyzw;r1.xyzw=nativeValue7.xyzw;
vec4 nativeValue8=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000001u,0x00000002u,0x00000003u)))));r0.yzw=nativeValue8.yzw;
vec4 nativeValue9=sourceLoad_t0(floatBitsToUint((r0).yyyy)).xyzw;r2.xyzw=nativeValue9.xyzw;
vec4 nativeValue10=sourceLoad_t0(floatBitsToUint((r0).zzzz)).xyzw;r3.xyzw=nativeValue10.xyzw;
vec4 nativeValue11=sourceLoad_t0(floatBitsToUint((r0).wwww)).yzxw;r4.xyz=nativeValue11.xyz;
vec4 nativeValue12=sourceSat((r4).xxzy);r0.yzw=nativeValue12.yzw;
vec4 nativeValue13=(uintBitsToFloat(uvec4(0x3f000000u,0x3dcccccdu,0x00000000u,0x00000000u)))*((C_cb13[0]).yyyy);r5.xy=nativeValue13.xy;
vec4 nativeValue14=fract((r5).xyxx);r5.xy=nativeValue14.xy;
vec4 nativeValue15=sourceSat((r2).wwww);r5.z=nativeValue15.z;
vec4 nativeValue16=fma((r5).zzzz,uintBitsToFloat(uvec4(0x3daaaa7eu,0xbf26bae0u,0xc02dcf7du,0x00000000u)),uintBitsToFloat(uvec4(0xbf800000u,0x40177e35u,0x3f800000u,0x00000000u)));r6.xyz=nativeValue16.xyz;
vec4 nativeValue17=((r5).zzzz)*((r5).zzzz);r5.w=nativeValue17.w;
vec4 nativeValue18=((r5).wwww)*((r6).xxxx);r6.x=nativeValue18.x;
vec4 nativeValue19=sourceSat(fma((r5).zzzz,uintBitsToFloat(uvec4(0x3ff55558u,0x3ff55558u,0x3ff55558u,0x3ff55558u)),(r6).xxxx));r6.x=nativeValue19.x;
vec4 nativeValue20=fma((r6).xxxx,uintBitsToFloat(uvec4(0xbe051eb9u,0xbe051eb9u,0xbe051eb9u,0xbe051eb9u)),uintBitsToFloat(uvec4(0x3e3851ecu,0x3e3851ecu,0x3e3851ecu,0x3e3851ecu)));r7.x=nativeValue20.x;
vec4 nativeValue21=((r0).wwww)+((r5).xyxx);r8.xy=nativeValue21.xy;
vec4 nativeValue22=sourceSat(fma((r6).yyyy,(r5).wwww,(r6).zzzz));r5.x=nativeValue22.x;
vec4 nativeValue23=fma((r5).xxxx,uintBitsToFloat(uvec4(0x3f733333u,0x3f733333u,0x3f733333u,0x3f733333u)),uintBitsToFloat(uvec4(0x3d4ccccdu,0x3d4ccccdu,0x3d4ccccdu,0x3d4ccccdu)));r7.z=nativeValue23.z;
vec4 nativeValue24=((r5).zzzz)*(uintBitsToFloat(uvec4(0x4084b4b3u,0x4084b4b3u,0x4084b4b3u,0x4084b4b3u)));r5.x=nativeValue24.x;
vec4 nativeValue25=fma((r5).zzzz,uintBitsToFloat(uvec4(0x3eb4b4afu,0xbfd2d2d4u,0x400b0304u,0x00000000u)),uintBitsToFloat(uvec4(0x3e969681u,0x3f800000u,0xc0aa3635u,0x00000000u)));r6.xyz=nativeValue25.xyz;
vec4 nativeValue26=sourceSat(fma((r6).xxxx,(r5).wwww,(r6).yyyy));r5.y=nativeValue26.y;
vec4 nativeValue27=fma((r5).yyyy,uintBitsToFloat(uvec4(0x3f066666u,0x3f066666u,0x3f066666u,0x3f066666u)),uintBitsToFloat(uvec4(0x3ec00000u,0x3ec00000u,0x3ec00000u,0x3ec00000u)));r5.y=nativeValue27.y;
vec4 nativeValue28=fma((r5).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3f800000u,0xbf800000u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f800000u,0x00000000u)));r9.yz=nativeValue28.yz;
vec4 nativeValue29=sourceSat(fma((r6).zzzz,(r5).wwww,(r5).xxxx));r5.x=nativeValue29.x;
vec4 nativeValue30=fma((r5).xxxx,uintBitsToFloat(uvec4(0x3f19999au,0x3f266666u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x3ecccccdu,0x3eb33333u,0x3f800000u,0x00000000u)));r6.xyz=nativeValue30.xyz;
vec4 nativeValue31=fma((r5).zzzz,uintBitsToFloat(uvec4(0xc0000000u,0xc32c1244u,0x412edf7bu,0x3fe6e8c9u)),uintBitsToFloat(uvec4(0x40400000u,0x42684bdbu,0xc17b507bu,0xc0122e99u)));r10.xyzw=nativeValue31.xyzw;
vec4 nativeValue32=((r5).wwww)*((r10).xxxx);r5.x=nativeValue32.x;
vec4 nativeValue33=sourceMin((r5).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r5.x=nativeValue33.x;
vec4 nativeValue34=fma((r5).xxxx,uintBitsToFloat(uvec4(0x3df9db22u,0x3df9db22u,0x3df9db22u,0x3df9db22u)),uintBitsToFloat(uvec4(0xbe6e978du,0xbe6e978du,0xbe6e978du,0xbe6e978du)));r11.x=nativeValue34.x;
vec4 nativeValue35=fma((r5).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x40ad10b6u,0xbf57ffdeu,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0x3ede1d00u,0x3fa97458u,0x00000000u)));r12.xyz=nativeValue35.xyz;
vec4 nativeValue36=fma((r10).yzyw,(r5).wwww,(r12).xyxz);r5.xyw=nativeValue36.xyw;
vec4 nativeValue37=uintBitsToFloat(uvec4(greaterThanEqual((r5).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x3e666666u,0x3f19999au,0x3f800000u))))*0xffffffffu);r10.xyzw=nativeValue37.xyzw;
vec4 nativeValue38=uintBitsToFloat((floatBitsToUint((r10).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r10.xyzw=nativeValue38.xyzw;
vec4 nativeValue39=((r10).yzwy)+((r10).xyzx);r10.xyz=nativeValue39.xyz;
vec4 nativeValue40=((r10).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r10.xyz=nativeValue40.xyz;
vec4 nativeValue41=((r10).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r10.xyz=nativeValue41.xyz;
vec4 nativeValue42=fract((r10).xyzx);r10.xyz=nativeValue42.xyz;
vec4 nativeValue43=((r5).xywx)*((r10).xyzx);r5.xyz=nativeValue43.xyz;
vec4 nativeValue44=((r5).xyxx)+((r5).xyxx);r5.xy=nativeValue44.xy;
vec4 nativeValue45=((r5).yyyy)+((r5).xxxx);r5.x=nativeValue45.x;
vec4 nativeValue46=sourceSat(fma((r5).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r5).xxxx));r5.x=nativeValue46.x;
vec4 nativeValue47=((r5).xxxx)*(uintBitsToFloat(uvec4(0x3f666666u,0x3f666666u,0x3f666666u,0x3f666666u)));r5.x=nativeValue47.x;
vec4 nativeValue48=fma((r0).yyyy,uintBitsToFloat(uvec4(0xc228e2bbu,0x3facd4aau,0x40140000u,0x4027c194u)),uintBitsToFloat(uvec4(0x41690f34u,0xc0558049u,0x00000000u,0x3ebaa305u)));r10.xyzw=nativeValue48.xyzw;
vec4 nativeValue49=((r0).yyyy)*((r0).yyyy);r5.y=nativeValue49.y;
vec4 nativeValue50=fma((r10).xxyx,(r5).yyyy,(r10).zzwz);r5.yz=nativeValue50.yz;
vec4 nativeValue51=uintBitsToFloat(uvec4(greaterThanEqual((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3e87ae14u,0x3f800000u,0x00000000u))))*0xffffffffu);r10.xyz=nativeValue51.xyz;
vec4 nativeValue52=uintBitsToFloat((floatBitsToUint((r10).xyxz))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x3f800000u)))));r10.xyw=nativeValue52.xyw;
vec4 nativeValue53=((r10).ywwy)+((r10).xywx);r10.xyz=nativeValue53.xyz;
vec4 nativeValue54=((r10).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r10.xyz=nativeValue54.xyz;
vec4 nativeValue55=((r10).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r10.xyz=nativeValue55.xyz;
vec4 nativeValue56=fract((r10).xyzx);r10.xyz=nativeValue56.xyz;
vec4 nativeValue57=((r5).yyzy)*((r10).xxyx);r5.yz=nativeValue57.yz;
vec4 nativeValue58=((r5).yyzy)*(uintBitsToFloat(uvec4(0x00000000u,0x40000000u,0x40000000u,0x00000000u)));r5.yz=nativeValue58.yz;
vec4 nativeValue59=((r5).zzzz)+((r5).yyyy);r5.y=nativeValue59.y;
vec4 nativeValue60=fma((r10).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r5).yyyy);r5.y=nativeValue60.y;
vec4 nativeValue61=sourceSat(fma((r10).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r5).yyyy));r5.y=nativeValue61.y;
vec4 nativeValue62=fma((r5).yyyy,uintBitsToFloat(uvec4(0x3e199998u,0x3e199998u,0x3e199998u,0x3e199998u)),uintBitsToFloat(uvec4(0x3f59999au,0x3f59999au,0x3f59999au,0x3f59999au)));r5.y=nativeValue62.y;
vec4 nativeValue63=((r5).yyyy)*((r5).xxxx);r11.y=nativeValue63.y;
vec4 nativeValue64=fma((r0).zzzz,uintBitsToFloat(uvec4(0x3d91843cu,0x3dd9756du,0x3df3ec46u,0x00000000u)),uintBitsToFloat(uvec4(0x3e066e87u,0x3dd28523u,0x3dc9a5ecu,0x00000000u)));r5.xyz=nativeValue64.xyz;
vec4 nativeValue65=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x0000000eu,0x0000000eu,0x0000000eu,0x0000000eu)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).xxxx));r0.x=nativeValue65.x;
vec4 nativeValue66=fma((r0).yyyz,uintBitsToFloat(uvec4(0xbe800000u,0x00000000u,0x00000000u,0x3f800000u)),uintBitsToFloat(uvec4(0x3f400000u,0x00000000u,0x00000000u,0x00000000u)));r10.xw=nativeValue66.xw;
vec4 nativeValue67=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r10.z=nativeValue67.z;
uint nativeUavAddress68=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress68<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress68]=(r10).xxzw;
vec4 nativeValue69=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r12.xyzw=nativeValue69.xyzw;
vec4 nativeValue70=uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u));r8.z=nativeValue70.z;
vec4 nativeValue71=(C_cb0[1]).wwww;r8.w=nativeValue71.w;
uint nativeUavAddress72=(floatBitsToUint((r12).xxxx)).x;
if(nativeUavAddress72<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress72]=(r8).zzwx;
vec4 nativeValue73=uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u));r13.x=nativeValue73.x;
vec4 nativeValue74=(C_cb0[2]).zzzz;r13.z=nativeValue74.z;
vec4 nativeValue75=(r8).yyyy;r13.w=nativeValue75.w;
uint nativeUavAddress76=(floatBitsToUint((r12).yyyy)).x;
if(nativeUavAddress76<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress76]=(r13).xxzw;
vec4 nativeValue77=(r8).zzzx;r13.xw=nativeValue77.xw;
vec4 nativeValue78=(C_cb0[2]).wwww;r13.z=nativeValue78.z;
uint nativeUavAddress79=(floatBitsToUint((r12).zzzz)).x;
if(nativeUavAddress79<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress79]=(r13).xxzw;
uint nativeUavAddress80=(floatBitsToUint((r12).wwww)).x;
if(nativeUavAddress80<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress80]=(r1).xyzw;
vec4 nativeValue81=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000005u,0x00000006u,0x00000007u,0x00000008u)))));r1.xyzw=nativeValue81.xyzw;
uint nativeUavAddress82=(floatBitsToUint((r1).xxxx)).x;
if(nativeUavAddress82<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress82]=(r2).xyzw;
vec4 nativeValue83=(r3).xxxx;r6.w=nativeValue83.w;
uint nativeUavAddress84=(floatBitsToUint((r1).yyyy)).x;
if(nativeUavAddress84<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress84]=(r6).xyzw;
vec4 nativeValue85=(r3).yyyy;r5.w=nativeValue85.w;
uint nativeUavAddress86=(floatBitsToUint((r1).zzzz)).x;
if(nativeUavAddress86<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress86]=(r5).xyzw;
uint nativeUavAddress87=(floatBitsToUint((r1).wwww)).x;
if(nativeUavAddress87<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress87]=(r10).xxzw;
vec4 nativeValue88=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000009u,0x0000000au,0x0000000bu,0x0000000cu)))));r1.xyzw=nativeValue88.xyzw;
vec4 nativeValue89=(r8).wwwx;r9.xw=nativeValue89.xw;
uint nativeUavAddress90=(floatBitsToUint((r1).xxxx)).x;
if(nativeUavAddress90<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress90]=(r9).xwyz;
vec4 nativeValue91=(r3).zzzz;r9.x=nativeValue91.x;
vec4 nativeValue92=(r10).wwxw;r9.yz=nativeValue92.yz;
uint nativeUavAddress93=(floatBitsToUint((r1).yyyy)).x;
if(nativeUavAddress93<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress93]=(r9).xyzw;
vec4 nativeValue94=fma((r0).wwwy,uintBitsToFloat(uvec4(0x00000000u,0x3f800000u,0x00000000u,0x3f4cccccu)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x3f800000u)));r7.yw=nativeValue94.yw;
uint nativeUavAddress95=(floatBitsToUint((r1).zzzz)).x;
if(nativeUavAddress95<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress95]=(r7).xyzw;
vec4 nativeValue96=(r3).wwww;r11.z=nativeValue96.z;
vec4 nativeValue97=(r4).zzzz;r11.w=nativeValue97.w;
uint nativeUavAddress98=(floatBitsToUint((r1).wwww)).x;
if(nativeUavAddress98<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress98]=(r11).xyzw;
vec4 nativeValue99=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x0000000du,0x0000000du,0x0000000du,0x0000000du)))));r0.y=nativeValue99.y;
vec4 nativeValue100=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r4.zw=nativeValue100.zw;
uint nativeUavAddress101=(floatBitsToUint((r0).yyyy)).x;
if(nativeUavAddress101<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress101]=(r4).xyzw;
}
return;
}

void main(){d2SourceCompute();}
