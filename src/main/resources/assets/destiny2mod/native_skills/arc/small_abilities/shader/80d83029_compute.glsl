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
vec4 r0,r1,r2,r3,r4,r5,r6,r7,r8,r9;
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
vec4 nativeValue9=sourceLoad_t0(floatBitsToUint((r2).yyyy)).xyzw;r4.xyzw=nativeValue9.xyzw;
vec4 nativeValue10=sourceLoad_t0(floatBitsToUint((r2).zzzz)).yxzw;r0.yzw=nativeValue10.yzw;
vec4 nativeValue11=sourceLoad_t0(floatBitsToUint((r2).wwww)).xyzw;r2.xyz=nativeValue11.xyz;
vec4 nativeValue12=sourceSat((r0).wwww);r5.w=nativeValue12.w;
vec4 nativeValue13=sourceSat((r2).xyxx);r6.xy=nativeValue13.xy;
vec4 nativeValue14=fma((r6).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3ef597f6u,0x4057b424u)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0xc017b424u)));r6.zw=nativeValue14.zw;
vec4 nativeValue15=uintBitsToFloat(uvec4(greaterThanEqual((r6).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3f51eb85u,0x3f800000u,0x00000000u))))*0xffffffffu);r7.xyz=nativeValue15.xyz;
vec4 nativeValue16=uintBitsToFloat((floatBitsToUint((r7).xyxz))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x3f800000u)))));r7.xyw=nativeValue16.xyw;
vec4 nativeValue17=((r7).ywwy)+((r7).xywx);r7.xyz=nativeValue17.xyz;
vec4 nativeValue18=((r7).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r7.xyz=nativeValue18.xyz;
vec4 nativeValue19=((r7).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r7.xyz=nativeValue19.xyz;
vec4 nativeValue20=fract((r7).xyzx);r7.xyz=nativeValue20.xyz;
vec4 nativeValue21=((r6).zzzw)*((r7).xxxy);r6.zw=nativeValue21.zw;
vec4 nativeValue22=((r6).zzzw)*(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x40000000u,0x40000000u)));r6.zw=nativeValue22.zw;
vec4 nativeValue23=((r6).wwww)+((r6).zzzz);r6.z=nativeValue23.z;
vec4 nativeValue24=fma((r7).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r6).zzzz);r6.z=nativeValue24.z;
vec4 nativeValue25=sourceSat(fma((r7).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r6).zzzz));r6.z=nativeValue25.z;
vec4 nativeValue26=fma((r6).zzzz,uintBitsToFloat(uvec4(0x3ca3d70bu,0x3ca3d70bu,0x3ca3d70bu,0x3ca3d70bu)),uintBitsToFloat(uvec4(0x3cf5c28fu,0x3cf5c28fu,0x3cf5c28fu,0x3cf5c28fu)));r6.z=nativeValue26.z;
vec4 nativeValue27=sourceSat((r3).wwww);r6.w=nativeValue27.w;
vec4 nativeValue28=fma((r6).wwww,uintBitsToFloat(uvec4(0x49783e10u,0x49783e10u,0x49783e10u,0x49783e10u)),uintBitsToFloat(uvec4(0xc8e2ba64u,0xc8e2ba64u,0xc8e2ba64u,0xc8e2ba64u)));r7.x=nativeValue28.x;
vec4 nativeValue29=uintBitsToFloat(uvec4(greaterThanEqual((r6).wwww,uintBitsToFloat(uvec4(0x00000000u,0x3ee9d042u,0x3ee9d063u,0x3f800000u))))*0xffffffffu);r7.yzw=nativeValue29.yzw;
vec4 nativeValue30=uintBitsToFloat((floatBitsToUint((r7).yzyw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x3f800000u)))));r8.xyw=nativeValue30.xyw;
vec4 nativeValue31=((r8).yywy)+((r8).xxyx);r7.yz=nativeValue31.yz;
vec4 nativeValue32=((r7).yyzy)+(uintBitsToFloat(uvec4(0x00000000u,0x358637bdu,0x358637bdu,0x00000000u)));r7.yz=nativeValue32.yz;
vec4 nativeValue33=((r7).yyzy)*(uintBitsToFloat(uvec4(0x00000000u,0x3f000000u,0x3f000000u,0x00000000u)));r7.yz=nativeValue33.yz;
vec4 nativeValue34=fract((r7).yyzy);r8.yz=nativeValue34.yz;
vec4 nativeValue35=((r7).xxxx)*((r8).yyyy);r8.x=nativeValue35.x;
vec4 nativeValue36=((r8).xzxx)*(uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x00000000u,0x00000000u)));r7.xy=nativeValue36.xy;
vec4 nativeValue37=((r7).yyyy)+((r7).xxxx);r6.w=nativeValue37.w;
vec4 nativeValue38=sourceSat(fma((r8).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r6).wwww));r6.w=nativeValue38.w;
vec4 nativeValue39=sourceSat(((r1).wwww)*(uintBitsToFloat(uvec4(0x41219dbdu,0x40a19dbdu,0x00000000u,0x00000000u))));r7.xy=nativeValue39.xy;
vec4 nativeValue40=fma((r7).xxxx,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r7.x=nativeValue40.x;
vec4 nativeValue41=((r6).wwww)*((r7).xxxx);r6.w=nativeValue41.w;
vec4 nativeValue42=((r6).wwww)*((r6).zzzz);r8.y=nativeValue42.y;
vec4 nativeValue43=fma((r7).yyyy,uintBitsToFloat(uvec4(0xbfa4ec53u,0x00000000u,0xbdf1a9fbu,0x00000000u)),uintBitsToFloat(uvec4(0x3e93b14bu,0x00000000u,0xbd072b02u,0x00000000u)));r8.xz=nativeValue43.xz;
vec4 nativeValue44=((r7).yyyy)*((r7).yyyy);r6.z=nativeValue44.z;
vec4 nativeValue45=fma((r8).xxxx,(r6).zzzz,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r6.z=nativeValue45.z;
vec4 nativeValue46=sourceMin((r6).zzzz,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r6.z=nativeValue46.z;
vec4 nativeValue47=sourceSat(((r3).wwww)+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u))));r6.w=nativeValue47.w;
vec4 nativeValue48=fma((r6).wwww,uintBitsToFloat(uvec4(0x4970f0f1u,0x4970f0f1u,0x4970f0f1u,0x4970f0f1u)),uintBitsToFloat(uvec4(0xc8f0f0d1u,0xc8f0f0d1u,0xc8f0f0d1u,0xc8f0f0d1u)));r7.x=nativeValue48.x;
vec4 nativeValue49=uintBitsToFloat(uvec4(greaterThanEqual((r6).wwww,uintBitsToFloat(uvec4(0x00000000u,0x3effffdeu,0x3f000000u,0x3f800000u))))*0xffffffffu);r7.yzw=nativeValue49.yzw;
vec4 nativeValue50=uintBitsToFloat((floatBitsToUint((r7).yzyw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x3f800000u)))));r9.xyw=nativeValue50.xyw;
vec4 nativeValue51=((r9).yywy)+((r9).xxyx);r7.yz=nativeValue51.yz;
vec4 nativeValue52=((r7).yyzy)+(uintBitsToFloat(uvec4(0x00000000u,0x358637bdu,0x358637bdu,0x00000000u)));r7.yz=nativeValue52.yz;
vec4 nativeValue53=((r7).yyzy)*(uintBitsToFloat(uvec4(0x00000000u,0x3f000000u,0x3f000000u,0x00000000u)));r7.yz=nativeValue53.yz;
vec4 nativeValue54=fract((r7).yyzy);r9.yz=nativeValue54.yz;
vec4 nativeValue55=((r7).xxxx)*((r9).yyyy);r9.x=nativeValue55.x;
vec4 nativeValue56=((r9).xzxx)*(uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x00000000u,0x00000000u)));r7.xy=nativeValue56.xy;
vec4 nativeValue57=((r7).yyyy)+((r7).xxxx);r6.w=nativeValue57.w;
vec4 nativeValue58=sourceSat(fma((r9).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r6).wwww));r6.w=nativeValue58.w;
vec4 nativeValue59=(-((r6).wwww))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r6.w=nativeValue59.w;
vec4 nativeValue60=((r6).wwww)*((r6).zzzz);r8.w=nativeValue60.w;
vec4 nativeValue61=(-((r6).yyyy))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r6.y=nativeValue61.y;
vec4 nativeValue62=fma((r6).yyyy,uintBitsToFloat(uvec4(0x42e60000u,0x42e60000u,0x42e60000u,0x42e60000u)),uintBitsToFloat(uvec4(0x40a00000u,0x40a00000u,0x40a00000u,0x40a00000u)));r7.x=nativeValue62.x;
vec4 nativeValue63=fma((r6).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x3f051eb8u,0x430d0009u,0x3f0b2af1u)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0xc28c7aeau,0x3ee9aa1du)));r6.yzw=nativeValue63.yzw;
vec4 nativeValue64=uintBitsToFloat(uvec4(greaterThanEqual((r6).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x3f000000u,0x3f00da6eu,0x3f800000u))))*0xffffffffu);r9.xyzw=nativeValue64.xyzw;
vec4 nativeValue65=uintBitsToFloat((floatBitsToUint((r9).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r9.xyzw=nativeValue65.xyzw;
vec4 nativeValue66=((r9).yzwy)+((r9).xyzx);r9.xyz=nativeValue66.xyz;
vec4 nativeValue67=((r9).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r9.xyz=nativeValue67.xyz;
vec4 nativeValue68=((r9).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r9.xyz=nativeValue68.xyz;
vec4 nativeValue69=fract((r9).xyzx);r9.xyz=nativeValue69.xyz;
vec4 nativeValue70=((r6).yyzw)*((r9).xxyz);r6.yzw=nativeValue70.yzw;
vec4 nativeValue71=((r6).yyzy)*(uintBitsToFloat(uvec4(0x00000000u,0x40000000u,0x40000000u,0x00000000u)));r6.yz=nativeValue71.yz;
vec4 nativeValue72=((r6).zzzz)+((r6).yyyy);r6.y=nativeValue72.y;
vec4 nativeValue73=fma((r6).wwww,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r6).yyyy);r6.y=nativeValue73.y;
vec4 nativeValue74=sourceSat(fma((r9).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r6).yyyy));r7.z=nativeValue74.z;
vec4 nativeValue75=uintBitsToFloat((floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx))<<(floatBitsToUint(uintBitsToFloat(uvec4(0x00000003u,0x00000003u,0x00000003u,0x00000003u)))&uvec4(31u)));r6.y=nativeValue75.y;
vec4 nativeValue76=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint((r6).yyyy)));r0.x=nativeValue76.x;
vec4 nativeValue77=uintBitsToFloat(uvec4(0x00000000u,0x3f000000u,0x3f000000u,0x00000000u));r5.yz=nativeValue77.yz;
vec4 nativeValue78=(C_cb0[2]).wwww;r5.x=nativeValue78.x;
uint nativeUavAddress79=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress79<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress79]=(r5).yzxw;
vec4 nativeValue80=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r9.xyzw=nativeValue80.xyzw;
uint nativeUavAddress81=(floatBitsToUint((r9).xxxx)).x;
if(nativeUavAddress81<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress81]=(r1).xyzw;
uint nativeUavAddress82=(floatBitsToUint((r9).yyyy)).x;
if(nativeUavAddress82<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress82]=(r3).xyzw;
vec4 nativeValue83=(r4).xxyx;r5.yz=nativeValue83.yz;
uint nativeUavAddress84=(floatBitsToUint((r9).zzzz)).x;
if(nativeUavAddress84<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress84]=(r5).xwyz;
vec4 nativeValue85=(r4).zwzz;r5.xy=nativeValue85.xy;
vec4 nativeValue86=(r0).yyyy;r5.z=nativeValue86.z;
uint nativeUavAddress87=(floatBitsToUint((r9).wwww)).x;
if(nativeUavAddress87<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress87]=(r5).xyzw;
vec4 nativeValue88=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000005u,0x00000006u,0x00000007u,0x00000000u)))));r1.xyz=nativeValue88.xyz;
vec4 nativeValue89=(r6).xxxx;r8.x=nativeValue89.x;
uint nativeUavAddress90=(floatBitsToUint((r1).xxxx)).x;
if(nativeUavAddress90<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress90]=(r8).xyzw;
vec4 nativeValue91=(r0).zzzw;r7.yw=nativeValue91.yw;
uint nativeUavAddress92=(floatBitsToUint((r1).yyyy)).x;
if(nativeUavAddress92<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress92]=(r7).xyzw;
vec4 nativeValue93=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.w=nativeValue93.w;
uint nativeUavAddress94=(floatBitsToUint((r1).zzzz)).x;
if(nativeUavAddress94<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress94]=(r2).xyzw;
}
return;
}

void main(){d2SourceCompute();}
