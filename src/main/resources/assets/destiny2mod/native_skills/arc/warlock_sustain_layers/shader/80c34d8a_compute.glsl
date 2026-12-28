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
vec4 r0,r1,r2,r3,r4,r5,r6,r7,r8,r9,r10;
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
vec4 nativeValue11=sourceLoad_t0(floatBitsToUint((r0).wwww)).zxyw;r4.xyz=nativeValue11.xyz;
vec4 nativeValue12=sourceSat((r4).yyzx);r0.yzw=nativeValue12.yzw;
vec4 nativeValue13=fma((r0).yyyy,uintBitsToFloat(uvec4(0x3f400000u,0xbe7286b6u,0xc00f286bu,0x40a00000u)),uintBitsToFloat(uvec4(0x3e800000u,0x3fbca1b6u,0x3f800000u,0x40800000u)));r5.xyzw=nativeValue13.xyzw;
vec4 nativeValue14=sourceSat(fma((C_cb0[2]).yyyy,uintBitsToFloat(uvec4(0x3e000000u,0x3e4ccccdu,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0xbe800000u,0xbf800000u,0x00000000u,0x00000000u))));r6.xy=nativeValue14.xy;
vec4 nativeValue15=fma((r6).xyxx,uintBitsToFloat(uvec4(0x3f59999au,0x3f000000u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x3e19999au,0x3f000000u,0x00000000u,0x00000000u)));r6.xy=nativeValue15.xy;
vec4 nativeValue16=((r5).xxxx)*((r6).xxxx);r7.z=nativeValue16.z;
vec4 nativeValue17=((r0).yywy)*((r0).yywy);r6.xz=nativeValue17.xz;
vec4 nativeValue18=sourceSat(fma((r5).yyyy,(r6).xxxx,(r5).zzzz));r0.y=nativeValue18.y;
vec4 nativeValue19=fma((r0).yyyy,uintBitsToFloat(uvec4(0x3bb43958u,0x3bb43958u,0x3bb43958u,0x3bb43958u)),uintBitsToFloat(uvec4(0x3b9374bcu,0x3b9374bcu,0x3b9374bcu,0x3b9374bcu)));r0.y=nativeValue19.y;
vec4 nativeValue20=sourceSat((r1).wwww);r5.x=nativeValue20.x;
vec4 nativeValue21=fma((r5).xxxx,uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0xbf000000u,0xbf000000u)),uintBitsToFloat(uvec4(0x3fc00000u,0x3fc00000u,0x3fc00000u,0x3fc00000u)));r5.x=nativeValue21.x;
vec4 nativeValue22=((r0).yyyy)*((r5).xxxx);r0.y=nativeValue22.y;
vec4 nativeValue23=sourceSat((r2).wwww);r5.x=nativeValue23.x;
vec4 nativeValue24=fma((r5).xxxx,uintBitsToFloat(uvec4(0x3ec1bac3u,0x42edcb6fu,0xbd8fc505u,0xbef4dea0u)),uintBitsToFloat(uvec4(0xbfb06eb1u,0xc1d9df36u,0x3e7219a8u,0x3ffa6f50u)));r8.xyzw=nativeValue24.xyzw;
vec4 nativeValue25=((r5).xxxx)*((r5).xxxx);r5.y=nativeValue25.y;
vec4 nativeValue26=fma((r8).xxxx,(r5).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r5.z=nativeValue26.z;
vec4 nativeValue27=sourceMax((r5).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r5.z=nativeValue27.z;
vec4 nativeValue28=fma((r5).zzzz,uintBitsToFloat(uvec4(0x3f733333u,0x3f733333u,0x3f733333u,0x3f733333u)),uintBitsToFloat(uvec4(0x3d4ccccdu,0x3d4ccccdu,0x3d4ccccdu,0x3d4ccccdu)));r5.z=nativeValue28.z;
vec4 nativeValue29=((r0).yyyy)*((r5).zzzz);r0.y=nativeValue29.y;
vec4 nativeValue30=((r6).yyyy)*((r0).yyyy);r7.w=nativeValue30.w;
vec4 nativeValue31=fma((r5).xxxx,uintBitsToFloat(uvec4(0xc078ba30u,0xbe9a7bb3u,0x00000000u,0xc01e9bd4u)),uintBitsToFloat(uvec4(0x3f800000u,0x3e0ac040u,0x00000000u,0x3f800000u)));r6.xyw=nativeValue31.xyw;
vec4 nativeValue32=fma((r8).wywz,(r5).yyyy,(r6).wxwy);r6.xyw=nativeValue32.xyw;
vec4 nativeValue33=uintBitsToFloat(uvec4(greaterThanEqual((r5).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x3e503687u,0x3f800000u,0x00000000u))))*0xffffffffu);r5.xyz=nativeValue33.xyz;
vec4 nativeValue34=uintBitsToFloat((floatBitsToUint((r5).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r5.xyz=nativeValue34.xyz;
vec4 nativeValue35=((r5).yzyy)+((r5).xyxx);r5.xy=nativeValue35.xy;
vec4 nativeValue36=((r5).xyxx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x00000000u,0x00000000u)));r5.xy=nativeValue36.xy;
vec4 nativeValue37=((r5).xyxx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x00000000u,0x00000000u)));r5.xy=nativeValue37.xy;
vec4 nativeValue38=fract((r5).xyxx);r5.xy=nativeValue38.xy;
vec4 nativeValue39=((r6).ywyy)*((r5).xyxx);r5.xy=nativeValue39.xy;
vec4 nativeValue40=((r5).xyxx)+((r5).xyxx);r5.xy=nativeValue40.xy;
vec4 nativeValue41=sourceSat(((r5).yyyy)+((r5).xxxx));r0.y=nativeValue41.y;
vec4 nativeValue42=((r0).yyyy)*(uintBitsToFloat(uvec4(0x43fa0000u,0x43fa0000u,0x43fa0000u,0x43fa0000u)));r0.y=nativeValue42.y;
vec4 nativeValue43=sourceSat(((r1).wwww)*(uintBitsToFloat(uvec4(0x40400000u,0x40400000u,0x40400000u,0x40400000u))));r5.x=nativeValue43.x;
vec4 nativeValue44=fma((r5).xxxx,uintBitsToFloat(uvec4(0x00000000u,0xbeb3e447u,0xc0167c89u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0x3fd9f22cu,0x3f800000u,0x00000000u)));r5.yz=nativeValue44.yz;
vec4 nativeValue45=((r5).xxxx)*((r5).xxxx);r5.x=nativeValue45.x;
vec4 nativeValue46=sourceSat(fma((r5).yyyy,(r5).xxxx,(r5).zzzz));r5.x=nativeValue46.x;
vec4 nativeValue47=fma((r5).xxxx,(r5).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r5.x=nativeValue47.x;
vec4 nativeValue48=((r0).yyyy)*((r5).xxxx);r5.x=nativeValue48.x;
vec4 nativeValue49=fma((r0).zzzz,uintBitsToFloat(uvec4(0x3eacf91au,0x4932bc0cu,0x3e7befd0u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0xc8844376u,0x3f41040cu,0x00000000u)));r8.xyz=nativeValue49.xyz;
vec4 nativeValue50=uintBitsToFloat(uvec4(greaterThanEqual((r0).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x3ebd70a4u,0x3ebd70c5u,0x3f800000u))))*0xffffffffu);r9.xyzw=nativeValue50.xyzw;
vec4 nativeValue51=uintBitsToFloat((floatBitsToUint((r9).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r9.xyzw=nativeValue51.xyzw;
vec4 nativeValue52=((r9).yzwy)+((r9).xyzx);r9.xyz=nativeValue52.xyz;
vec4 nativeValue53=((r9).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r9.xyz=nativeValue53.xyz;
vec4 nativeValue54=((r9).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r9.xyz=nativeValue54.xyz;
vec4 nativeValue55=fract((r9).xyzx);r9.xyz=nativeValue55.xyz;
vec4 nativeValue56=((r8).xyzx)*((r9).xyzx);r8.xyz=nativeValue56.xyz;
vec4 nativeValue57=((r8).xxyx)*(uintBitsToFloat(uvec4(0x00000000u,0x40000000u,0x40000000u,0x00000000u)));r0.yz=nativeValue57.yz;
vec4 nativeValue58=((r0).zzzz)+((r0).yyyy);r0.y=nativeValue58.y;
vec4 nativeValue59=fma((r8).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r0).yyyy);r0.y=nativeValue59.y;
vec4 nativeValue60=sourceSat(fma((r9).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r0).yyyy));r0.y=nativeValue60.y;
vec4 nativeValue61=fma((r0).yyyy,uintBitsToFloat(uvec4(0x3d206856u,0xbdb8f8a6u,0xbf1221eau,0x00000000u)),uintBitsToFloat(uvec4(0x3da44a62u,0x3e90f8e8u,0x3f800000u,0x00000000u)));r8.xyz=nativeValue61.xyz;
vec4 nativeValue62=fma((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f5df740u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0xbf4b8f7au,0x00000000u)));r9.xyz=nativeValue62.xyz;
vec4 nativeValue63=fma((r0).wwww,uintBitsToFloat(uvec4(0xbec5f41bu,0xc0120b24u,0xbf857929u,0x00000000u)),uintBitsToFloat(uvec4(0x3f800000u,0x3fc1e27au,0x3f788a8bu,0x00000000u)));r10.xyz=nativeValue63.xyz;
vec4 nativeValue64=fma((r9).xxyz,(r6).zzzz,(r10).xxyz);r6.yzw=nativeValue64.yzw;
vec4 nativeValue65=uintBitsToFloat(uvec4(greaterThanEqual((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x3e8b0c67u,0x3f0369cbu,0x3f800000u))))*0xffffffffu);r9.xyzw=nativeValue65.xyzw;
vec4 nativeValue66=uintBitsToFloat((floatBitsToUint((r9).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r9.xyzw=nativeValue66.xyzw;
vec4 nativeValue67=((r9).yyzw)+((r9).xxyz);r0.yzw=nativeValue67.yzw;
vec4 nativeValue68=((r0).yyzw)+(uintBitsToFloat(uvec4(0x00000000u,0x358637bdu,0x358637bdu,0x358637bdu)));r0.yzw=nativeValue68.yzw;
vec4 nativeValue69=((r0).yyzw)*(uintBitsToFloat(uvec4(0x00000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r0.yzw=nativeValue69.yzw;
vec4 nativeValue70=fract((r0).yyzw);r0.yzw=nativeValue70.yzw;
vec4 nativeValue71=((r6).yyzw)*((r0).yyzw);r0.yzw=nativeValue71.yzw;
vec4 nativeValue72=((r0).yyzy)+((r0).yyzy);r0.yz=nativeValue72.yz;
vec4 nativeValue73=((r0).zzzz)+((r0).yyyy);r0.y=nativeValue73.y;
vec4 nativeValue74=sourceSat(fma((r0).wwww,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r0).yyyy));r0.y=nativeValue74.y;
vec4 nativeValue75=fma((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3e3c5260u,0x3dc718a8u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0x3e8e6c2bu,0x3f1e5493u,0x3f800000u)));r0.yzw=nativeValue75.yzw;
vec4 nativeValue76=sourceSat((r6).xxxx);r6.x=nativeValue76.x;
vec4 nativeValue77=(-((r8).xxyz))+((r0).yyzw);r0.yzw=nativeValue77.yzw;
vec4 nativeValue78=fma((r6).xxxx,(r0).yzwy,(r8).xyzx);r6.xyz=nativeValue78.xyz;
vec4 nativeValue79=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000006u,0x00000006u,0x00000006u,0x00000006u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).xxxx));r0.x=nativeValue79.x;
uint nativeUavAddress80=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress80<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress80]=(r1).xyzw;
vec4 nativeValue81=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r1.xyzw=nativeValue81.xyzw;
uint nativeUavAddress82=(floatBitsToUint((r1).xxxx)).x;
if(nativeUavAddress82<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress82]=(r2).xyzw;
vec4 nativeValue83=(r3).xxxx;r6.w=nativeValue83.w;
uint nativeUavAddress84=(floatBitsToUint((r1).yyyy)).x;
if(nativeUavAddress84<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress84]=(r6).xyzw;
vec4 nativeValue85=(r3).yzyy;r7.xy=nativeValue85.xy;
uint nativeUavAddress86=(floatBitsToUint((r1).zzzz)).x;
if(nativeUavAddress86<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress86]=(r7).xyzw;
vec4 nativeValue87=(r3).wwww;r5.y=nativeValue87.y;
vec4 nativeValue88=(r4).yyyz;r5.zw=nativeValue88.zw;
uint nativeUavAddress89=(floatBitsToUint((r1).wwww)).x;
if(nativeUavAddress89<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress89]=(r5).xyzw;
vec4 nativeValue90=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000005u,0x00000005u,0x00000005u,0x00000005u)))));r0.y=nativeValue90.y;
vec4 nativeValue91=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r4.yzw=nativeValue91.yzw;
uint nativeUavAddress92=(floatBitsToUint((r0).yyyy)).x;
if(nativeUavAddress92<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress92]=(r4).xyzw;
}
return;
}

void main(){d2SourceCompute();}
