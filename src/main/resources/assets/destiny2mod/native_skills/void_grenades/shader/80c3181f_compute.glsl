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
vec4 nativeValue11=sourceLoad_t0(floatBitsToUint((r0).wwww)).yxzw;r4.xy=nativeValue11.xy;
vec4 nativeValue12=sourceSat((r4).yyyy);r0.y=nativeValue12.y;
vec4 nativeValue13=fma((r0).yyyy,uintBitsToFloat(uvec4(0x3e800000u,0xbe7286b6u,0xc00f286bu,0x00000000u)),uintBitsToFloat(uvec4(0x3e800000u,0x3fbca1b6u,0x3f800000u,0x00000000u)));r5.xyz=nativeValue13.xyz;
vec4 nativeValue14=sourceSat(fma((r1).wwww,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f000000u,0x3e4ccccdu)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0xbf000000u,0xbf800000u))));r0.zw=nativeValue14.zw;
vec4 nativeValue15=fma((r0).zzzz,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)),uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r0.z=nativeValue15.z;
vec4 nativeValue16=((r0).zzzz)*((r5).xxxx);r6.z=nativeValue16.z;
vec4 nativeValue17=((r0).yyyy)*((r0).yyyy);r0.z=nativeValue17.z;
vec4 nativeValue18=sourceSat(fma((r5).yyyy,(r0).zzzz,(r5).zzzz));r0.z=nativeValue18.z;
vec4 nativeValue19=fma((r0).zzzz,uintBitsToFloat(uvec4(0x3b656044u,0x3b656044u,0x3b656044u,0x3b656044u)),uintBitsToFloat(uvec4(0x3b9374bcu,0x3b9374bcu,0x3b9374bcu,0x3b9374bcu)));r0.z=nativeValue19.z;
vec4 nativeValue20=sourceSat((r2).wwww);r5.x=nativeValue20.x;
vec4 nativeValue21=fma((r5).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x3ec1bac3u,0xc3b0048fu,0x4081d8f7u)),uintBitsToFloat(uvec4(0x00000000u,0xbfb06eb1u,0x42bc7737u,0xc0ebe37cu)));r5.yzw=nativeValue21.yzw;
vec4 nativeValue22=((r5).xxxx)*((r5).xxxx);r7.x=nativeValue22.x;
vec4 nativeValue23=fma((r5).yyyy,(r7).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r5.y=nativeValue23.y;
vec4 nativeValue24=sourceMax((r5).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r5.y=nativeValue24.y;
vec4 nativeValue25=fma((r5).yyyy,uintBitsToFloat(uvec4(0x3f733333u,0x3f733333u,0x3f733333u,0x3f733333u)),uintBitsToFloat(uvec4(0x3d4ccccdu,0x3d4ccccdu,0x3d4ccccdu,0x3d4ccccdu)));r5.y=nativeValue25.y;
vec4 nativeValue26=((r0).zzzz)*((r5).yyyy);r0.z=nativeValue26.z;
vec4 nativeValue27=fma((r0).wwww,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.w=nativeValue27.w;
vec4 nativeValue28=((r0).wwww)*((r0).zzzz);r8.x=nativeValue28.x;
vec4 nativeValue29=fma((r5).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x4023b639u,0x00000000u,0xbf756d09u)),uintBitsToFloat(uvec4(0x00000000u,0x3f417b31u,0x00000000u,0x4019286bu)));r9.xyzw=nativeValue29.xyzw;
vec4 nativeValue30=fma((r5).zzzw,(r7).xxxx,(r9).xxxy);r0.zw=nativeValue30.zw;
vec4 nativeValue31=uintBitsToFloat(uvec4(greaterThanEqual((r5).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3e34e832u,0x3f800000u))))*0xffffffffu);r5.yzw=nativeValue31.yzw;
vec4 nativeValue32=uintBitsToFloat((floatBitsToUint((r5).yyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r5.yzw=nativeValue32.yzw;
vec4 nativeValue33=((r5).zzwz)+((r5).yyzy);r5.yz=nativeValue33.yz;
vec4 nativeValue34=((r5).yyzy)+(uintBitsToFloat(uvec4(0x00000000u,0x358637bdu,0x358637bdu,0x00000000u)));r5.yz=nativeValue34.yz;
vec4 nativeValue35=((r5).yyzy)*(uintBitsToFloat(uvec4(0x00000000u,0x3f000000u,0x3f000000u,0x00000000u)));r5.yz=nativeValue35.yz;
vec4 nativeValue36=fract((r5).yyzy);r5.yz=nativeValue36.yz;
vec4 nativeValue37=((r0).zzzw)*((r5).yyyz);r0.zw=nativeValue37.zw;
vec4 nativeValue38=((r0).zzzw)+((r0).zzzw);r0.zw=nativeValue38.zw;
vec4 nativeValue39=sourceSat(((r0).wwww)+((r0).zzzz));r0.z=nativeValue39.z;
vec4 nativeValue40=fma((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3eac10d8u,0x40792492u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0xc0392492u,0x00000000u)));r5.yz=nativeValue40.yz;
vec4 nativeValue41=uintBitsToFloat(uvec4(greaterThanEqual((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f503697u,0x3f800000u))))*0xffffffffu);r7.yzw=nativeValue41.yzw;
vec4 nativeValue42=uintBitsToFloat((floatBitsToUint((r7).yzyw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x3f800000u)))));r10.xyw=nativeValue42.xyw;
vec4 nativeValue43=((r10).yyww)+((r10).xxyw);r7.yzw=nativeValue43.yzw;
vec4 nativeValue44=((r7).yyzw)+(uintBitsToFloat(uvec4(0x00000000u,0x358637bdu,0x358637bdu,0x358637bdu)));r7.yzw=nativeValue44.yzw;
vec4 nativeValue45=((r7).yyzw)*(uintBitsToFloat(uvec4(0x00000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r7.yzw=nativeValue45.yzw;
vec4 nativeValue46=fract((r7).yyzw);r7.yzw=nativeValue46.yzw;
vec4 nativeValue47=((r5).yyyz)*((r7).yyyz);r0.yw=nativeValue47.yw;
vec4 nativeValue48=((r0).yyyw)*(uintBitsToFloat(uvec4(0x00000000u,0x40000000u,0x00000000u,0x40000000u)));r0.yw=nativeValue48.yw;
vec4 nativeValue49=((r0).wwww)+((r0).yyyy);r0.y=nativeValue49.y;
vec4 nativeValue50=fma((r7).wwww,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r0).yyyy);r0.y=nativeValue50.y;
vec4 nativeValue51=sourceSat(fma((r10).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r0).yyyy));r0.y=nativeValue51.y;
vec4 nativeValue52=fma((r0).yyyy,uintBitsToFloat(uvec4(0x42be0000u,0x42be0000u,0x42be0000u,0x42be0000u)),uintBitsToFloat(uvec4(0x41c80000u,0x41c80000u,0x41c80000u,0x41c80000u)));r0.y=nativeValue52.y;
vec4 nativeValue53=((r0).yyyy)*((r0).zzzz);r8.y=nativeValue53.y;
vec4 nativeValue54=fma((r5).xxxx,uintBitsToFloat(uvec4(0x00000000u,0xc0f642c8u,0xbfdef7bau,0xbff893f3u)),uintBitsToFloat(uvec4(0x00000000u,0x3f800000u,0x3f0b25f6u,0x3f01f341u)));r0.yzw=nativeValue54.yzw;
vec4 nativeValue55=fma((r9).zzzw,(r7).xxxx,(r0).yyzw);r0.yzw=nativeValue55.yzw;
vec4 nativeValue56=uintBitsToFloat(uvec4(greaterThanEqual((r5).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x3d9d0397u,0x3e3851ecu,0x3f800000u))))*0xffffffffu);r5.xyzw=nativeValue56.xyzw;
vec4 nativeValue57=uintBitsToFloat((floatBitsToUint((r5).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r5.xyzw=nativeValue57.xyzw;
vec4 nativeValue58=((r5).yzwy)+((r5).xyzx);r5.xyz=nativeValue58.xyz;
vec4 nativeValue59=((r5).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r5.xyz=nativeValue59.xyz;
vec4 nativeValue60=((r5).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r5.xyz=nativeValue60.xyz;
vec4 nativeValue61=fract((r5).xyzx);r5.xyz=nativeValue61.xyz;
vec4 nativeValue62=((r0).yyzw)*((r5).xxyz);r0.yzw=nativeValue62.yzw;
vec4 nativeValue63=((r0).yyzy)+((r0).yyzy);r0.yz=nativeValue63.yz;
vec4 nativeValue64=((r0).zzzz)+((r0).yyyy);r0.y=nativeValue64.y;
vec4 nativeValue65=sourceSat(fma((r0).wwww,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r0).yyyy));r0.y=nativeValue65.y;
vec4 nativeValue66=fma((r0).yyyy,uintBitsToFloat(uvec4(0x3dfb56b8u,0x3d853d21u,0x3d77f498u,0x00000000u)),uintBitsToFloat(uvec4(0x3d8c3e32u,0x3d5f266cu,0x3eb18330u,0x00000000u)));r5.xyz=nativeValue66.xyz;
vec4 nativeValue67=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000006u,0x00000006u,0x00000006u,0x00000006u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).xxxx));r0.x=nativeValue67.x;
uint nativeUavAddress68=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress68<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress68]=(r1).xyzw;
vec4 nativeValue69=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r1.xyzw=nativeValue69.xyzw;
uint nativeUavAddress70=(floatBitsToUint((r1).xxxx)).x;
if(nativeUavAddress70<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress70]=(r2).xyzw;
vec4 nativeValue71=(r3).xxxx;r5.w=nativeValue71.w;
uint nativeUavAddress72=(floatBitsToUint((r1).yyyy)).x;
if(nativeUavAddress72<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress72]=(r5).xyzw;
vec4 nativeValue73=(r3).yzyy;r6.xy=nativeValue73.xy;
vec4 nativeValue74=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r6.w=nativeValue74.w;
uint nativeUavAddress75=(floatBitsToUint((r1).zzzz)).x;
if(nativeUavAddress75<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress75]=(r6).xyzw;
vec4 nativeValue76=(r3).wwww;r8.z=nativeValue76.z;
vec4 nativeValue77=(r4).yyyy;r8.w=nativeValue77.w;
uint nativeUavAddress78=(floatBitsToUint((r1).wwww)).x;
if(nativeUavAddress78<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress78]=(r8).xyzw;
vec4 nativeValue79=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000005u,0x00000005u,0x00000005u,0x00000005u)))));r0.y=nativeValue79.y;
vec4 nativeValue80=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r4.yzw=nativeValue80.yzw;
uint nativeUavAddress81=(floatBitsToUint((r0).yyyy)).x;
if(nativeUavAddress81<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress81]=(r4).xyzw;
}
return;
}

void main(){d2SourceCompute();}
