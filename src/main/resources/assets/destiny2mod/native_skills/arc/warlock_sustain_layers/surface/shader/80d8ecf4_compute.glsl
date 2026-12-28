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
vec4 r0,r1,r2,r3,r4,r5,r6,r7,r8,r9,r10,r11,r12,r13,r14;
vec4 nativeValue0=(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)))+((C_cb0[88]).xxxx);r0.x=nativeValue0.x;
vec4 nativeValue1=uintBitsToFloat(sourceFtou((r0).xxxx));r0.x=nativeValue1.x;
vec4 nativeValue2=uintBitsToFloat(uvec4(lessThan(floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx),floatBitsToUint((r0).xxxx)))*0xffffffffu);r0.x=nativeValue2.x;
if(floatBitsToUint((r0).xxxx).x!=0u){
vec4 nativeValue3=uintBitsToFloat(sourceFtou((C_cb0[90]).xxxx));r0.x=nativeValue3.x;
vec4 nativeValue4=uintBitsToFloat(sourceFtou((C_cb0[89]).xxxx));r0.y=nativeValue4.y;
vec4 nativeValue5=uintBitsToFloat((floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx))<<(floatBitsToUint(uintBitsToFloat(uvec4(0x00000003u,0x00000003u,0x00000003u,0x00000003u)))&uvec4(31u)));r0.z=nativeValue5.z;
vec4 nativeValue6=uintBitsToFloat((floatBitsToUint((r0).zzzz))+(floatBitsToUint((r0).yyyy)));r0.y=nativeValue6.y;
vec4 nativeValue7=sourceLoad_t0(floatBitsToUint((r0).yyyy)).xyzw;r1.xyzw=nativeValue7.xyzw;
vec4 nativeValue8=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r2.xyzw=nativeValue8.xyzw;
vec4 nativeValue9=sourceLoad_t0(floatBitsToUint((r2).xxxx)).xyzw;r3.xyzw=nativeValue9.xyzw;
vec4 nativeValue10=sourceLoad_t0(floatBitsToUint((r2).yyyy)).xyzw;r4.xyzw=nativeValue10.xyzw;
vec4 nativeValue11=sourceLoad_t0(floatBitsToUint((r2).zzzz)).xyzw;r5.xyzw=nativeValue11.xyzw;
vec4 nativeValue12=sourceLoad_t0(floatBitsToUint((r2).wwww)).xyzw;r2.xyzw=nativeValue12.xyzw;
vec4 nativeValue13=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000005u,0x00000006u,0x00000007u)))));r0.yzw=nativeValue13.yzw;
vec4 nativeValue14=sourceLoad_t0(floatBitsToUint((r0).yyyy)).xyzw;r6.xyzw=nativeValue14.xyzw;
vec4 nativeValue15=sourceLoad_t0(floatBitsToUint((r0).zzzz)).xyzw;r7.xyzw=nativeValue15.xyzw;
vec4 nativeValue16=sourceLoad_t0(floatBitsToUint((r0).wwww)).xyzw;r8.x=nativeValue16.x;
vec4 nativeValue17=fma((r5).xyzx,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x00000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x00000000u)));r9.xyz=nativeValue17.xyz;
vec4 nativeValue18=sourceSat((r2).xxyz);r0.yzw=nativeValue18.yzw;
vec4 nativeValue19=sourceSat((r5).wwww);r10.z=nativeValue19.z;
vec4 nativeValue20=sourceSat((r3).wwww);r11.x=nativeValue20.x;
vec4 nativeValue21=fma((r11).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x4093baaau,0x41c80000u,0x4057af3eu)),uintBitsToFloat(uvec4(0x00000000u,0xc109c1e7u,0x00000000u,0x3f1f8c22u)));r12.xyzw=nativeValue21.xyzw;
vec4 nativeValue22=((r11).xxxx)*((r11).xxxx);r11.y=nativeValue22.y;
vec4 nativeValue23=fma((r12).xxxy,(r11).yyyy,(r12).zzzw);r11.zw=nativeValue23.zw;
vec4 nativeValue24=uintBitsToFloat(uvec4(greaterThanEqual((r11).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x3d23d70au,0x3e792c49u,0x3f800000u))))*0xffffffffu);r12.xyzw=nativeValue24.xyzw;
vec4 nativeValue25=uintBitsToFloat((floatBitsToUint((r12).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r12.xyzw=nativeValue25.xyzw;
vec4 nativeValue26=((r12).yzwy)+((r12).xyzx);r12.xyz=nativeValue26.xyz;
vec4 nativeValue27=((r12).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r12.xyz=nativeValue27.xyz;
vec4 nativeValue28=((r12).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r12.xyz=nativeValue28.xyz;
vec4 nativeValue29=fract((r12).xyzx);r12.xyz=nativeValue29.xyz;
vec4 nativeValue30=((r11).zzwz)*((r12).xxzx);r12.xz=nativeValue30.xz;
vec4 nativeValue31=((r12).xxxy)+((r12).xxxy);r11.zw=nativeValue31.zw;
vec4 nativeValue32=((r11).wwww)+((r11).zzzz);r11.z=nativeValue32.z;
vec4 nativeValue33=fma((r12).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r11).zzzz);r11.z=nativeValue33.z;
vec4 nativeValue34=sourceSat((r11).zzzz);r12.xyz=nativeValue34.xyz;
vec4 nativeValue35=fma((r0).yzzy,uintBitsToFloat(uvec4(0x3eb33333u,0xc3e93c75u,0x3ee16378u,0x00000000u)),uintBitsToFloat(uvec4(0x3ecccccdu,0x42cb0facu,0xbfaac5a0u,0x00000000u)));r13.xyz=nativeValue35.xyz;
vec4 nativeValue36=fma((r0).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x3fac80b6u)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x3f0bd827u)));r11.zw=nativeValue36.zw;
vec4 nativeValue37=((r0).zzzz)*((r0).zzzz);r0.y=nativeValue37.y;
vec4 nativeValue38=fma((r13).yyyz,(r0).yyyy,(r11).zzzw);r11.zw=nativeValue38.zw;
vec4 nativeValue39=uintBitsToFloat(uvec4(greaterThanEqual((r0).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3e0f5c29u,0x3f800000u))))*0xffffffffu);r13.yzw=nativeValue39.yzw;
vec4 nativeValue40=uintBitsToFloat((floatBitsToUint((r13).yzyw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x3f800000u)))));r14.xyw=nativeValue40.xyw;
vec4 nativeValue41=((r14).yyww)+((r14).xxyw);r13.yzw=nativeValue41.yzw;
vec4 nativeValue42=((r13).yyzw)+(uintBitsToFloat(uvec4(0x00000000u,0x358637bdu,0x358637bdu,0x358637bdu)));r13.yzw=nativeValue42.yzw;
vec4 nativeValue43=((r13).yyzw)*(uintBitsToFloat(uvec4(0x00000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r13.yzw=nativeValue43.yzw;
vec4 nativeValue44=fract((r13).yyzw);r13.yzw=nativeValue44.yzw;
vec4 nativeValue45=((r11).zzwz)*((r13).yyzy);r0.yz=nativeValue45.yz;
vec4 nativeValue46=((r0).yyzy)*(uintBitsToFloat(uvec4(0x00000000u,0x40000000u,0x40000000u,0x00000000u)));r0.yz=nativeValue46.yz;
vec4 nativeValue47=((r0).zzzz)+((r0).yyyy);r0.y=nativeValue47.y;
vec4 nativeValue48=fma((r13).wwww,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r0).yyyy);r0.y=nativeValue48.y;
vec4 nativeValue49=sourceSat(fma((r14).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r0).yyyy));r0.y=nativeValue49.y;
vec4 nativeValue50=fma((r0).yyyy,uintBitsToFloat(uvec4(0xbe800000u,0xbe800000u,0xbe800000u,0xbe800000u)),uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r14.x=nativeValue50.x;
vec4 nativeValue51=fma((r11).xxxx,uintBitsToFloat(uvec4(0x4271af60u,0x4271af60u,0x4271af60u,0x4271af60u)),uintBitsToFloat(uvec4(0x42aed15cu,0x42aed15cu,0x42aed15cu,0x42aed15cu)));r0.y=nativeValue51.y;
vec4 nativeValue52=((r11).yyyy)*((r0).yyyy);r0.y=nativeValue52.y;
vec4 nativeValue53=uintBitsToFloat(uvec4(greaterThanEqual((r11).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x3dd3a040u,0x3f800000u,0x00000000u))))*0xffffffffu);r11.xyz=nativeValue53.xyz;
vec4 nativeValue54=uintBitsToFloat((floatBitsToUint((r11).xyxz))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x3f800000u)))));r11.xyw=nativeValue54.xyw;
vec4 nativeValue55=((r11).ywwy)+((r11).xywx);r11.xyz=nativeValue55.xyz;
vec4 nativeValue56=((r11).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r11.xyz=nativeValue56.xyz;
vec4 nativeValue57=((r11).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r11.xyz=nativeValue57.xyz;
vec4 nativeValue58=fract((r11).xyzx);r11.xyz=nativeValue58.xyz;
vec4 nativeValue59=((r0).yyyy)*((r11).xxxx);r11.x=nativeValue59.x;
vec4 nativeValue60=((r11).xxyx)*(uintBitsToFloat(uvec4(0x00000000u,0x40000000u,0x40000000u,0x00000000u)));r0.yz=nativeValue60.yz;
vec4 nativeValue61=((r0).zzzz)+((r0).yyyy);r0.y=nativeValue61.y;
vec4 nativeValue62=fma((r11).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r0).yyyy);r0.y=nativeValue62.y;
vec4 nativeValue63=fma((r11).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r0).yyyy);r0.y=nativeValue63.y;
vec4 nativeValue64=sourceMin((r0).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r14.y=nativeValue64.y;
vec4 nativeValue65=fma((r0).wwww,uintBitsToFloat(uvec4(0xbe3a9048u,0xbe333050u,0xbe695420u,0x00000000u)),uintBitsToFloat(uvec4(0x3f3f486fu,0x3f3f78eeu,0x3f5a2b8cu,0x00000000u)));r11.xyz=nativeValue65.xyz;
vec4 nativeValue66=sourceSat((r8).xxxx);r14.w=nativeValue66.w;
vec4 nativeValue67=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x0000000cu,0x0000000cu,0x0000000cu,0x0000000cu)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).xxxx));r0.x=nativeValue67.x;
vec4 nativeValue68=(r13).xxxx;r10.xy=nativeValue68.xy;
vec4 nativeValue69=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r10.w=nativeValue69.w;
uint nativeUavAddress70=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress70<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress70]=(r10).xyzw;
vec4 nativeValue71=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r10.xyzw=nativeValue71.xyzw;
uint nativeUavAddress72=(floatBitsToUint((r10).xxxx)).x;
if(nativeUavAddress72<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress72]=(r1).xyzw;
uint nativeUavAddress73=(floatBitsToUint((r10).yyyy)).x;
if(nativeUavAddress73<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress73]=(r3).xyzw;
vec4 nativeValue74=(r4).xxxx;r9.w=nativeValue74.w;
uint nativeUavAddress75=(floatBitsToUint((r10).zzzz)).x;
if(nativeUavAddress75<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress75]=(r9).xyzw;
vec4 nativeValue76=(r4).yyyy;r12.w=nativeValue76.w;
uint nativeUavAddress77=(floatBitsToUint((r10).wwww)).x;
if(nativeUavAddress77<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress77]=(r12).xyzw;
vec4 nativeValue78=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000005u,0x00000006u,0x00000007u,0x00000008u)))));r1.xyzw=nativeValue78.xyzw;
vec4 nativeValue79=(r4).zzzz;r11.w=nativeValue79.w;
uint nativeUavAddress80=(floatBitsToUint((r1).xxxx)).x;
if(nativeUavAddress80<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress80]=(r11).xyzw;
vec4 nativeValue81=(r4).wwww;r14.z=nativeValue81.z;
uint nativeUavAddress82=(floatBitsToUint((r1).yyyy)).x;
if(nativeUavAddress82<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress82]=(r14).xyzw;
uint nativeUavAddress83=(floatBitsToUint((r1).zzzz)).x;
if(nativeUavAddress83<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress83]=(r5).xyzw;
uint nativeUavAddress84=(floatBitsToUint((r1).wwww)).x;
if(nativeUavAddress84<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress84]=(r2).xyzw;
vec4 nativeValue85=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000009u,0x0000000au,0x0000000bu)))));r0.yzw=nativeValue85.yzw;
uint nativeUavAddress86=(floatBitsToUint((r0).yyyy)).x;
if(nativeUavAddress86<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress86]=(r6).xyzw;
uint nativeUavAddress87=(floatBitsToUint((r0).zzzz)).x;
if(nativeUavAddress87<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress87]=(r7).xyzw;
vec4 nativeValue88=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r8.yzw=nativeValue88.yzw;
uint nativeUavAddress89=(floatBitsToUint((r0).wwww)).x;
if(nativeUavAddress89<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress89]=(r8).xyzw;
}
return;
}

void main(){d2SourceCompute();}
