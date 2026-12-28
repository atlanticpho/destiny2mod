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
vec4 nativeValue10=sourceLoad_t0(floatBitsToUint((r2).zzzz)).zwxy;r5.xyzw=nativeValue10.xyzw;
vec4 nativeValue11=sourceLoad_t0(floatBitsToUint((r2).wwww)).xyzw;r2.xyzw=nativeValue11.xyzw;
vec4 nativeValue12=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000005u,0x00000005u,0x00000005u,0x00000005u)))));r0.y=nativeValue12.y;
vec4 nativeValue13=sourceLoad_t0(floatBitsToUint((r0).yyyy)).yzxw;r6.z=nativeValue13.z;
vec4 nativeValue14=sourceSat((r5).wwxy);r0.yzw=nativeValue14.yzw;
vec4 nativeValue15=fma((r0).yyyy,uintBitsToFloat(uvec4(0x3f400000u,0xbe7286b6u,0xc00f286bu,0x40a00000u)),uintBitsToFloat(uvec4(0x3e800000u,0x3fbca1b6u,0x3f800000u,0x40800000u)));r7.xyzw=nativeValue15.xyzw;
vec4 nativeValue16=sourceSat(fma((C_cb0[2]).yyyy,uintBitsToFloat(uvec4(0x3e000000u,0x3e4ccccdu,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0xbe800000u,0xbf800000u,0x00000000u,0x00000000u))));r8.xy=nativeValue16.xy;
vec4 nativeValue17=fma((r8).xyxx,uintBitsToFloat(uvec4(0x3f59999au,0x3f000000u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x3e19999au,0x3f000000u,0x00000000u,0x00000000u)));r8.xy=nativeValue17.xy;
vec4 nativeValue18=((r7).xxxx)*((r8).xxxx);r9.w=nativeValue18.w;
vec4 nativeValue19=((r0).yywy)*((r0).yywy);r8.xz=nativeValue19.xz;
vec4 nativeValue20=sourceSat(fma((r7).yyyy,(r8).xxxx,(r7).zzzz));r0.y=nativeValue20.y;
vec4 nativeValue21=fma((r0).yyyy,uintBitsToFloat(uvec4(0x3bb43958u,0x3bb43958u,0x3bb43958u,0x3bb43958u)),uintBitsToFloat(uvec4(0x3b9374bcu,0x3b9374bcu,0x3b9374bcu,0x3b9374bcu)));r0.y=nativeValue21.y;
vec4 nativeValue22=sourceSat((r1).wwww);r7.x=nativeValue22.x;
vec4 nativeValue23=fma((r7).xxxx,uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0xbf000000u,0xbf000000u)),uintBitsToFloat(uvec4(0x3fc00000u,0x3fc00000u,0x3fc00000u,0x3fc00000u)));r7.x=nativeValue23.x;
vec4 nativeValue24=((r0).yyyy)*((r7).xxxx);r0.y=nativeValue24.y;
vec4 nativeValue25=sourceSat((r4).xxxx);r7.x=nativeValue25.x;
vec4 nativeValue26=fma((r7).xxxx,uintBitsToFloat(uvec4(0x3ec1bac3u,0x42edcb6fu,0xbd8fc505u,0x00000000u)),uintBitsToFloat(uvec4(0xbfb06eb1u,0xc1d9df36u,0x3e7219a8u,0x00000000u)));r10.xyz=nativeValue26.xyz;
vec4 nativeValue27=((r7).xxxx)*((r7).xxxx);r7.y=nativeValue27.y;
vec4 nativeValue28=fma((r10).xxxx,(r7).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r7.z=nativeValue28.z;
vec4 nativeValue29=sourceMax((r7).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r7.z=nativeValue29.z;
vec4 nativeValue30=fma((r7).zzzz,uintBitsToFloat(uvec4(0x3f733333u,0x3f733333u,0x3f733333u,0x3f733333u)),uintBitsToFloat(uvec4(0x3d4ccccdu,0x3d4ccccdu,0x3d4ccccdu,0x3d4ccccdu)));r7.z=nativeValue30.z;
vec4 nativeValue31=((r0).yyyy)*((r7).zzzz);r0.y=nativeValue31.y;
vec4 nativeValue32=((r8).yyyy)*((r0).yyyy);r11.x=nativeValue32.x;
vec4 nativeValue33=fma((r7).xxxx,uintBitsToFloat(uvec4(0xc078ba30u,0xbe9a7bb3u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x3f800000u,0x3e0ac040u,0x00000000u,0x00000000u)));r8.xy=nativeValue33.xy;
vec4 nativeValue34=fma((r10).yyzy,(r7).yyyy,(r8).xxyx);r7.yz=nativeValue34.yz;
vec4 nativeValue35=uintBitsToFloat(uvec4(greaterThanEqual((r7).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x3e503687u,0x00000000u,0x3f800000u))))*0xffffffffu);r8.xyw=nativeValue35.xyw;
vec4 nativeValue36=uintBitsToFloat((floatBitsToUint((r8).xyxw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x3f800000u)))));r8.xyw=nativeValue36.xyw;
vec4 nativeValue37=((r8).ywyy)+((r8).xyxx);r8.xy=nativeValue37.xy;
vec4 nativeValue38=((r8).xyxx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x00000000u,0x00000000u)));r8.xy=nativeValue38.xy;
vec4 nativeValue39=((r8).xyxx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x00000000u,0x00000000u)));r8.xy=nativeValue39.xy;
vec4 nativeValue40=fract((r8).xyxx);r8.xy=nativeValue40.xy;
vec4 nativeValue41=((r7).yzyy)*((r8).xyxx);r7.xy=nativeValue41.xy;
vec4 nativeValue42=((r7).xyxx)+((r7).xyxx);r7.xy=nativeValue42.xy;
vec4 nativeValue43=sourceSat(((r7).yyyy)+((r7).xxxx));r0.y=nativeValue43.y;
vec4 nativeValue44=((r0).yyyy)*(uintBitsToFloat(uvec4(0x43fa0000u,0x43fa0000u,0x43fa0000u,0x43fa0000u)));r0.y=nativeValue44.y;
vec4 nativeValue45=sourceSat(((r1).wwww)*(uintBitsToFloat(uvec4(0x40400000u,0x40400000u,0x40400000u,0x40400000u))));r7.x=nativeValue45.x;
vec4 nativeValue46=fma((r7).xxxx,uintBitsToFloat(uvec4(0x00000000u,0xbeb3e447u,0xc0167c89u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0x3fd9f22cu,0x3f800000u,0x00000000u)));r7.yz=nativeValue46.yz;
vec4 nativeValue47=((r7).xxxx)*((r7).xxxx);r7.x=nativeValue47.x;
vec4 nativeValue48=sourceSat(fma((r7).yyyy,(r7).xxxx,(r7).zzzz));r7.x=nativeValue48.x;
vec4 nativeValue49=fma((r7).xxxx,(r7).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r7.x=nativeValue49.x;
vec4 nativeValue50=((r0).yyyy)*((r7).xxxx);r11.y=nativeValue50.y;
vec4 nativeValue51=fma((r0).zzzz,uintBitsToFloat(uvec4(0x3eacf91au,0x4932bc0cu,0x3e7befd0u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0xc8844376u,0x3f41040cu,0x00000000u)));r7.xyz=nativeValue51.xyz;
vec4 nativeValue52=uintBitsToFloat(uvec4(greaterThanEqual((r0).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x3ebd70a4u,0x3ebd70c5u,0x3f800000u))))*0xffffffffu);r10.xyzw=nativeValue52.xyzw;
vec4 nativeValue53=uintBitsToFloat((floatBitsToUint((r10).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r10.xyzw=nativeValue53.xyzw;
vec4 nativeValue54=((r10).yzyw)+((r10).xyxz);r8.xyw=nativeValue54.xyw;
vec4 nativeValue55=((r8).xyxw)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x00000000u,0x358637bdu)));r8.xyw=nativeValue55.xyw;
vec4 nativeValue56=((r8).xyxw)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x00000000u,0x3f000000u)));r8.xyw=nativeValue56.xyw;
vec4 nativeValue57=fract((r8).xyxw);r8.xyw=nativeValue57.xyw;
vec4 nativeValue58=((r7).xyzx)*((r8).xywx);r7.xyz=nativeValue58.xyz;
vec4 nativeValue59=((r7).xxyx)*(uintBitsToFloat(uvec4(0x00000000u,0x40000000u,0x40000000u,0x00000000u)));r0.yz=nativeValue59.yz;
vec4 nativeValue60=((r0).zzzz)+((r0).yyyy);r0.y=nativeValue60.y;
vec4 nativeValue61=fma((r7).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r0).yyyy);r0.y=nativeValue61.y;
vec4 nativeValue62=sourceSat(fma((r10).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r0).yyyy));r0.y=nativeValue62.y;
vec4 nativeValue63=fma((r0).yyyy,uintBitsToFloat(uvec4(0x3d206856u,0xbdb8f8a6u,0xbf1221eau,0x00000000u)),uintBitsToFloat(uvec4(0x3da44a62u,0x3e90f8e8u,0x3f800000u,0x00000000u)));r7.xyz=nativeValue63.xyz;
vec4 nativeValue64=fma((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x3f5df740u)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0xbf4b8f7au)));r8.xyw=nativeValue64.xyw;
vec4 nativeValue65=fma((r0).wwww,uintBitsToFloat(uvec4(0xbec5f41bu,0xc0120b24u,0xbf857929u,0x00000000u)),uintBitsToFloat(uvec4(0x3f800000u,0x3fc1e27au,0x3f788a8bu,0x00000000u)));r10.xyz=nativeValue65.xyz;
vec4 nativeValue66=fma((r8).xywx,(r8).zzzz,(r10).xyzx);r8.xyz=nativeValue66.xyz;
vec4 nativeValue67=uintBitsToFloat(uvec4(greaterThanEqual((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x3e8b0c67u,0x3f0369cbu,0x3f800000u))))*0xffffffffu);r10.xyzw=nativeValue67.xyzw;
vec4 nativeValue68=uintBitsToFloat((floatBitsToUint((r10).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r10.xyzw=nativeValue68.xyzw;
vec4 nativeValue69=((r10).yyzw)+((r10).xxyz);r0.yzw=nativeValue69.yzw;
vec4 nativeValue70=((r0).yyzw)+(uintBitsToFloat(uvec4(0x00000000u,0x358637bdu,0x358637bdu,0x358637bdu)));r0.yzw=nativeValue70.yzw;
vec4 nativeValue71=((r0).yyzw)*(uintBitsToFloat(uvec4(0x00000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r0.yzw=nativeValue71.yzw;
vec4 nativeValue72=fract((r0).yyzw);r0.yzw=nativeValue72.yzw;
vec4 nativeValue73=((r8).xxyz)*((r0).yyzw);r0.yzw=nativeValue73.yzw;
vec4 nativeValue74=((r0).yyzy)+((r0).yyzy);r0.yz=nativeValue74.yz;
vec4 nativeValue75=((r0).zzzz)+((r0).yyyy);r0.y=nativeValue75.y;
vec4 nativeValue76=sourceSat(fma((r0).wwww,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r0).yyyy));r0.y=nativeValue76.y;
vec4 nativeValue77=fma((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3e3c5260u,0x3dc718a8u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0x3e8e6c2bu,0x3f1e5493u,0x3f800000u)));r0.yzw=nativeValue77.yzw;
vec4 nativeValue78=sourceSat((r3).wwww);r7.w=nativeValue78.w;
vec4 nativeValue79=fma((r7).wwww,uintBitsToFloat(uvec4(0xbef4dea0u,0xc01e9bd4u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x3ffa6f50u,0x3f800000u,0x00000000u,0x00000000u)));r8.xy=nativeValue79.xy;
vec4 nativeValue80=((r7).wwww)*((r7).wwww);r7.w=nativeValue80.w;
vec4 nativeValue81=sourceSat(fma((r8).xxxx,(r7).wwww,(r8).yyyy));r7.w=nativeValue81.w;
vec4 nativeValue82=(-((r7).xxyz))+((r0).yyzw);r0.yzw=nativeValue82.yzw;
vec4 nativeValue83=fma((r7).wwww,(r0).yzwy,(r7).xyzx);r7.xyz=nativeValue83.xyz;
vec4 nativeValue84=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000007u,0x00000007u,0x00000007u,0x00000007u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).xxxx));r0.x=nativeValue84.x;
uint nativeUavAddress85=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress85<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress85]=(r1).xyzw;
vec4 nativeValue86=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r1.xyzw=nativeValue86.xyzw;
uint nativeUavAddress87=(floatBitsToUint((r1).xxxx)).x;
if(nativeUavAddress87<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress87]=(r3).xyzw;
vec4 nativeValue88=(r4).xxxx;r7.w=nativeValue88.w;
uint nativeUavAddress89=(floatBitsToUint((r1).yyyy)).x;
if(nativeUavAddress89<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress89]=(r7).xyzw;
vec4 nativeValue90=(r4).yzwy;r9.xyz=nativeValue90.xyz;
uint nativeUavAddress91=(floatBitsToUint((r1).zzzz)).x;
if(nativeUavAddress91<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress91]=(r9).xyzw;
vec4 nativeValue92=(r5).zzzw;r11.zw=nativeValue92.zw;
uint nativeUavAddress93=(floatBitsToUint((r1).wwww)).x;
if(nativeUavAddress93<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress93]=(r11).xyzw;
vec4 nativeValue94=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000005u,0x00000006u,0x00000000u)))));r0.yz=nativeValue94.yz;
vec4 nativeValue95=(r2).xxxy;r5.zw=nativeValue95.zw;
uint nativeUavAddress96=(floatBitsToUint((r0).yyyy)).x;
if(nativeUavAddress96<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress96]=(r5).xyzw;
vec4 nativeValue97=(r2).zwzz;r6.xy=nativeValue97.xy;
vec4 nativeValue98=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r6.w=nativeValue98.w;
uint nativeUavAddress99=(floatBitsToUint((r0).zzzz)).x;
if(nativeUavAddress99<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress99]=(r6).xyzw;
}
return;
}

void main(){d2SourceCompute();}
