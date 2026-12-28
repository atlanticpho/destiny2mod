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
vec4 nativeValue9=sourceLoad_t0(floatBitsToUint((r2).yyyy)).xyzw;r4.xyzw=nativeValue9.xyzw;
vec4 nativeValue10=sourceLoad_t0(floatBitsToUint((r2).zzzz)).xzwy;r2.xyz=nativeValue10.xyz;
vec4 nativeValue11=sourceLoad_t0(floatBitsToUint((r2).wwww)).xyzw;r5.xyzw=nativeValue11.xyzw;
vec4 nativeValue12=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000005u,0x00000005u,0x00000005u,0x00000005u)))));r0.y=nativeValue12.y;
vec4 nativeValue13=sourceLoad_t0(floatBitsToUint((r0).yyyy)).xyzw;r6.x=nativeValue13.x;
vec4 nativeValue14=sourceSat((r2).zzzz);r7.w=nativeValue14.w;
vec4 nativeValue15=sourceSat((r5).xxyx);r0.yz=nativeValue15.yz;
vec4 nativeValue16=fma((r0).zzzz,uintBitsToFloat(uvec4(0x3ef597f6u,0x4057b424u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0xc017b424u,0x00000000u,0x00000000u)));r8.xy=nativeValue16.xy;
vec4 nativeValue17=uintBitsToFloat(uvec4(greaterThanEqual((r0).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x3f51eb85u,0x3f800000u,0x00000000u))))*0xffffffffu);r9.xyz=nativeValue17.xyz;
vec4 nativeValue18=uintBitsToFloat((floatBitsToUint((r9).xyxz))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x3f800000u)))));r9.xyw=nativeValue18.xyw;
vec4 nativeValue19=((r9).ywwy)+((r9).xywx);r9.xyz=nativeValue19.xyz;
vec4 nativeValue20=((r9).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r9.xyz=nativeValue20.xyz;
vec4 nativeValue21=((r9).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r9.xyz=nativeValue21.xyz;
vec4 nativeValue22=fract((r9).xyzx);r9.xyz=nativeValue22.xyz;
vec4 nativeValue23=((r8).xyxx)*((r9).xyxx);r8.xy=nativeValue23.xy;
vec4 nativeValue24=((r8).xyxx)*(uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x00000000u,0x00000000u)));r8.xy=nativeValue24.xy;
vec4 nativeValue25=((r8).yyyy)+((r8).xxxx);r0.w=nativeValue25.w;
vec4 nativeValue26=fma((r9).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r0).wwww);r0.w=nativeValue26.w;
vec4 nativeValue27=sourceSat(fma((r9).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r0).wwww));r0.w=nativeValue27.w;
vec4 nativeValue28=fma((r0).wwww,uintBitsToFloat(uvec4(0x3ca3d70bu,0x3ca3d70bu,0x3ca3d70bu,0x3ca3d70bu)),uintBitsToFloat(uvec4(0x3cf5c28fu,0x3cf5c28fu,0x3cf5c28fu,0x3cf5c28fu)));r0.w=nativeValue28.w;
vec4 nativeValue29=sourceSat((r3).wwww);r2.w=nativeValue29.w;
vec4 nativeValue30=fma((r2).wwww,uintBitsToFloat(uvec4(0x49783e10u,0x49783e10u,0x49783e10u,0x49783e10u)),uintBitsToFloat(uvec4(0xc8e2ba64u,0xc8e2ba64u,0xc8e2ba64u,0xc8e2ba64u)));r8.x=nativeValue30.x;
vec4 nativeValue31=uintBitsToFloat(uvec4(greaterThanEqual((r2).wwww,uintBitsToFloat(uvec4(0x00000000u,0x3ee9d042u,0x3ee9d063u,0x3f800000u))))*0xffffffffu);r8.yzw=nativeValue31.yzw;
vec4 nativeValue32=uintBitsToFloat((floatBitsToUint((r8).yzyw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x3f800000u)))));r9.xyw=nativeValue32.xyw;
vec4 nativeValue33=((r9).yywy)+((r9).xxyx);r8.yz=nativeValue33.yz;
vec4 nativeValue34=((r8).yyzy)+(uintBitsToFloat(uvec4(0x00000000u,0x358637bdu,0x358637bdu,0x00000000u)));r8.yz=nativeValue34.yz;
vec4 nativeValue35=((r8).yyzy)*(uintBitsToFloat(uvec4(0x00000000u,0x3f000000u,0x3f000000u,0x00000000u)));r8.yz=nativeValue35.yz;
vec4 nativeValue36=fract((r8).yyzy);r9.yz=nativeValue36.yz;
vec4 nativeValue37=((r8).xxxx)*((r9).yyyy);r9.x=nativeValue37.x;
vec4 nativeValue38=((r9).xzxx)*(uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x00000000u,0x00000000u)));r8.xy=nativeValue38.xy;
vec4 nativeValue39=((r8).yyyy)+((r8).xxxx);r2.w=nativeValue39.w;
vec4 nativeValue40=sourceSat(fma((r9).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r2).wwww));r2.w=nativeValue40.w;
vec4 nativeValue41=sourceSat(((r1).wwww)*(uintBitsToFloat(uvec4(0x41219dbdu,0x40a19dbdu,0x00000000u,0x00000000u))));r8.xy=nativeValue41.xy;
vec4 nativeValue42=fma((r8).xxxx,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r8.x=nativeValue42.x;
vec4 nativeValue43=((r2).wwww)*((r8).xxxx);r2.w=nativeValue43.w;
vec4 nativeValue44=((r0).wwww)*((r2).wwww);r9.y=nativeValue44.y;
vec4 nativeValue45=fma((r8).yyyy,uintBitsToFloat(uvec4(0xbfa4ec53u,0x00000000u,0xbdf1a9fbu,0x00000000u)),uintBitsToFloat(uvec4(0x3e93b14bu,0x00000000u,0xbd072b02u,0x00000000u)));r9.xz=nativeValue45.xz;
vec4 nativeValue46=((r8).yyyy)*((r8).yyyy);r0.w=nativeValue46.w;
vec4 nativeValue47=fma((r9).xxxx,(r0).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.w=nativeValue47.w;
vec4 nativeValue48=sourceMin((r0).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.w=nativeValue48.w;
vec4 nativeValue49=sourceSat(((r3).wwww)+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u))));r2.w=nativeValue49.w;
vec4 nativeValue50=fma((r2).wwww,uintBitsToFloat(uvec4(0x4970f0f1u,0x4970f0f1u,0x4970f0f1u,0x4970f0f1u)),uintBitsToFloat(uvec4(0xc8f0f0d1u,0xc8f0f0d1u,0xc8f0f0d1u,0xc8f0f0d1u)));r8.x=nativeValue50.x;
vec4 nativeValue51=uintBitsToFloat(uvec4(greaterThanEqual((r2).wwww,uintBitsToFloat(uvec4(0x00000000u,0x3effffdeu,0x3f000000u,0x3f800000u))))*0xffffffffu);r8.yzw=nativeValue51.yzw;
vec4 nativeValue52=uintBitsToFloat((floatBitsToUint((r8).yzyw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x3f800000u)))));r10.xyw=nativeValue52.xyw;
vec4 nativeValue53=((r10).yywy)+((r10).xxyx);r8.yz=nativeValue53.yz;
vec4 nativeValue54=((r8).yyzy)+(uintBitsToFloat(uvec4(0x00000000u,0x358637bdu,0x358637bdu,0x00000000u)));r8.yz=nativeValue54.yz;
vec4 nativeValue55=((r8).yyzy)*(uintBitsToFloat(uvec4(0x00000000u,0x3f000000u,0x3f000000u,0x00000000u)));r8.yz=nativeValue55.yz;
vec4 nativeValue56=fract((r8).yyzy);r10.yz=nativeValue56.yz;
vec4 nativeValue57=((r8).xxxx)*((r10).yyyy);r10.x=nativeValue57.x;
vec4 nativeValue58=((r10).xzxx)*(uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x00000000u,0x00000000u)));r8.xy=nativeValue58.xy;
vec4 nativeValue59=((r8).yyyy)+((r8).xxxx);r2.w=nativeValue59.w;
vec4 nativeValue60=sourceSat(fma((r10).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r2).wwww));r2.w=nativeValue60.w;
vec4 nativeValue61=(-((r2).wwww))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r2.w=nativeValue61.w;
vec4 nativeValue62=((r0).wwww)*((r2).wwww);r9.w=nativeValue62.w;
vec4 nativeValue63=(-((r0).zzzz))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.z=nativeValue63.z;
vec4 nativeValue64=fma((r0).zzzz,uintBitsToFloat(uvec4(0x42e60000u,0x42e60000u,0x42e60000u,0x42e60000u)),uintBitsToFloat(uvec4(0x40a00000u,0x40a00000u,0x40a00000u,0x40a00000u)));r8.x=nativeValue64.x;
vec4 nativeValue65=fma((r0).yyyy,uintBitsToFloat(uvec4(0x3f051eb8u,0x430d0009u,0x3f0b2af1u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0xc28c7aeau,0x3ee9aa1du,0x00000000u)));r10.xyz=nativeValue65.xyz;
vec4 nativeValue66=uintBitsToFloat(uvec4(greaterThanEqual((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3f000000u,0x3f00da6eu,0x3f800000u))))*0xffffffffu);r11.xyzw=nativeValue66.xyzw;
vec4 nativeValue67=uintBitsToFloat((floatBitsToUint((r11).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r11.xyzw=nativeValue67.xyzw;
vec4 nativeValue68=((r11).yzwy)+((r11).xyzx);r11.xyz=nativeValue68.xyz;
vec4 nativeValue69=((r11).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r11.xyz=nativeValue69.xyz;
vec4 nativeValue70=((r11).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r11.xyz=nativeValue70.xyz;
vec4 nativeValue71=fract((r11).xyzx);r11.xyz=nativeValue71.xyz;
vec4 nativeValue72=((r10).xyzx)*((r11).xyzx);r10.xyz=nativeValue72.xyz;
vec4 nativeValue73=((r10).xxxy)*(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x40000000u,0x40000000u)));r0.zw=nativeValue73.zw;
vec4 nativeValue74=((r0).wwww)+((r0).zzzz);r0.z=nativeValue74.z;
vec4 nativeValue75=fma((r10).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r0).zzzz);r0.z=nativeValue75.z;
vec4 nativeValue76=sourceSat(fma((r11).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r0).zzzz));r8.z=nativeValue76.z;
vec4 nativeValue77=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000009u,0x00000009u,0x00000009u,0x00000009u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).xxxx));r0.x=nativeValue77.x;
vec4 nativeValue78=uintBitsToFloat(uvec4(0x00000000u,0x3f000000u,0x3f000000u,0x00000000u));r7.yz=nativeValue78.yz;
vec4 nativeValue79=(C_cb0[3]).xxxx;r7.x=nativeValue79.x;
uint nativeUavAddress80=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress80<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress80]=(r7).yzxw;
vec4 nativeValue81=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r10.xyzw=nativeValue81.xyzw;
uint nativeUavAddress82=(floatBitsToUint((r10).xxxx)).x;
if(nativeUavAddress82<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress82]=(r1).xyzw;
uint nativeUavAddress83=(floatBitsToUint((r10).yyyy)).x;
if(nativeUavAddress83<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress83]=(r3).xyzw;
vec4 nativeValue84=(r4).xxyx;r7.yz=nativeValue84.yz;
uint nativeUavAddress85=(floatBitsToUint((r10).zzzz)).x;
if(nativeUavAddress85<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress85]=(r7).xwyz;
vec4 nativeValue86=(r4).zwzz;r7.xy=nativeValue86.xy;
vec4 nativeValue87=(r2).xxxx;r7.z=nativeValue87.z;
uint nativeUavAddress88=(floatBitsToUint((r10).wwww)).x;
if(nativeUavAddress88<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress88]=(r7).xyzw;
vec4 nativeValue89=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000005u,0x00000006u,0x00000007u,0x00000008u)))));r1.xyzw=nativeValue89.xyzw;
vec4 nativeValue90=(r0).yyyy;r9.x=nativeValue90.x;
uint nativeUavAddress91=(floatBitsToUint((r1).xxxx)).x;
if(nativeUavAddress91<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress91]=(r9).xyzw;
vec4 nativeValue92=(r2).yyyz;r8.yw=nativeValue92.yw;
uint nativeUavAddress93=(floatBitsToUint((r1).yyyy)).x;
if(nativeUavAddress93<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress93]=(r8).xyzw;
uint nativeUavAddress94=(floatBitsToUint((r1).zzzz)).x;
if(nativeUavAddress94<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress94]=(r5).xyzw;
vec4 nativeValue95=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r6.yzw=nativeValue95.yzw;
uint nativeUavAddress96=(floatBitsToUint((r1).wwww)).x;
if(nativeUavAddress96<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress96]=(r6).xyzw;
}
return;
}

void main(){d2SourceCompute();}
