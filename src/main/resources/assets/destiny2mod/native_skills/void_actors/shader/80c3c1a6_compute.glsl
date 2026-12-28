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
vec4 nativeValue5=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000005u,0x00000005u,0x00000005u,0x00000005u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).yyyy));r0.y=nativeValue5.y;
vec4 nativeValue6=sourceLoad_t0(floatBitsToUint((r0).yyyy)).xyzw;r1.xyzw=nativeValue6.xyzw;
vec4 nativeValue7=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r2.xyzw=nativeValue7.xyzw;
vec4 nativeValue8=sourceLoad_t0(floatBitsToUint((r2).xxxx)).xyzw;r3.xyzw=nativeValue8.xyzw;
vec4 nativeValue9=sourceLoad_t0(floatBitsToUint((r2).yyyy)).xyzw;r4.xyzw=nativeValue9.xyzw;
vec4 nativeValue10=sourceLoad_t0(floatBitsToUint((r2).zzzz)).xyzw;r5.xyzw=nativeValue10.xyzw;
vec4 nativeValue11=sourceLoad_t0(floatBitsToUint((r2).wwww)).xyzw;r2.xyz=nativeValue11.xyz;
vec4 nativeValue12=sourceSat((r5).xxyz);r0.yzw=nativeValue12.yzw;
vec4 nativeValue13=fma((r0).yyzz,uintBitsToFloat(uvec4(0x3fedd8b6u,0xbe113a50u,0xc080aed8u,0x41fb1bd8u)),uintBitsToFloat(uvec4(0xc02dd8b6u,0x3f800000u,0x401a6b6au,0xc296b87fu)));r6.xyzw=nativeValue13.xyzw;
vec4 nativeValue14=((r0).yzzy)*((r0).yzzy);r7.xyz=nativeValue14.xyz;
vec4 nativeValue15=fma((r6).xxxx,(r7).xxxx,(r6).yyyy);r0.y=nativeValue15.y;
vec4 nativeValue16=sourceMax((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r0.y=nativeValue16.y;
vec4 nativeValue17=fma((r0).yyyy,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)),uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r0.y=nativeValue17.y;
vec4 nativeValue18=sourceSat((r3).wwww);r6.x=nativeValue18.x;
vec4 nativeValue19=fma((r6).xxxx,uintBitsToFloat(uvec4(0xc380da3cu,0x43bc3553u,0x00000000u,0x44690cc4u)),uintBitsToFloat(uvec4(0x429910fdu,0xc480d730u,0x00000000u,0xc38af21bu)));r8.xyzw=nativeValue19.xyzw;
vec4 nativeValue20=((r6).xxxx)*((r6).xxxx);r6.y=nativeValue20.y;
vec4 nativeValue21=fma((r8).xxxy,(r6).yyyy,(r8).zzzw);r7.xw=nativeValue21.xw;
vec4 nativeValue22=uintBitsToFloat(uvec4(greaterThanEqual((r6).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x3e4abd1bu,0x3f53542au,0x3f800000u))))*0xffffffffu);r8.xyzw=nativeValue22.xyzw;
vec4 nativeValue23=uintBitsToFloat((floatBitsToUint((r8).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r8.xyzw=nativeValue23.xyzw;
vec4 nativeValue24=((r8).yzwy)+((r8).xyzx);r8.xyz=nativeValue24.xyz;
vec4 nativeValue25=((r8).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r8.xyz=nativeValue25.xyz;
vec4 nativeValue26=((r8).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r8.xyz=nativeValue26.xyz;
vec4 nativeValue27=fract((r8).xyzx);r8.xyz=nativeValue27.xyz;
vec4 nativeValue28=((r7).xxwx)*((r8).xxzx);r8.xz=nativeValue28.xz;
vec4 nativeValue29=((r8).xxxy)+((r8).xxxy);r7.xw=nativeValue29.xw;
vec4 nativeValue30=((r7).wwww)+((r7).xxxx);r7.x=nativeValue30.x;
vec4 nativeValue31=sourceSat(fma((r8).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r7).xxxx));r7.x=nativeValue31.x;
vec4 nativeValue32=((r0).yyyy)*((r7).xxxx);r0.y=nativeValue32.y;
vec4 nativeValue33=sourceSat(fma((r1).wwww,uintBitsToFloat(uvec4(0x3d1248d8u,0x3d1248d8u,0x3d1248d8u,0x3d1248d8u)),uintBitsToFloat(uvec4(0xbd92495eu,0xbd92495eu,0xbd92495eu,0xbd92495eu))));r7.x=nativeValue33.x;
vec4 nativeValue34=fma((r7).xxxx,uintBitsToFloat(uvec4(0xc0000000u,0xc0000000u,0xc0000000u,0xc0000000u)),uintBitsToFloat(uvec4(0x40400000u,0x40400000u,0x40400000u,0x40400000u)));r7.w=nativeValue34.w;
vec4 nativeValue35=((r7).xxxx)*((r7).xxxx);r7.x=nativeValue35.x;
vec4 nativeValue36=((r7).xxxx)*((r7).wwww);r7.x=nativeValue36.x;
vec4 nativeValue37=sourceMin((r7).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r7.x=nativeValue37.x;
vec4 nativeValue38=fma((r7).xxxx,uintBitsToFloat(uvec4(0x3f4ccccdu,0x3f4ccccdu,0x3f4ccccdu,0x3f4ccccdu)),uintBitsToFloat(uvec4(0x3e4ccccdu,0x3e4ccccdu,0x3e4ccccdu,0x3e4ccccdu)));r7.x=nativeValue38.x;
vec4 nativeValue39=((r0).yyyy)*((r7).xxxx);r0.y=nativeValue39.y;
vec4 nativeValue40=((r0).yyyy)*(uintBitsToFloat(uvec4(0x3ba3d70au,0x3ba3d70au,0x3ba3d70au,0x3ba3d70au)));r8.w=nativeValue40.w;
vec4 nativeValue41=fma((r0).zzww,uintBitsToFloat(uvec4(0x00000000u,0x42623839u,0x3ea54e90u,0x40529470u)),uintBitsToFloat(uvec4(0x3f800000u,0xc149549cu,0x00000000u,0xc0129470u)));r9.xyzw=nativeValue41.xyzw;
vec4 nativeValue42=fma((r6).zzzw,(r7).yyyz,(r9).xxxy);r6.zw=nativeValue42.zw;
vec4 nativeValue43=uintBitsToFloat(uvec4(greaterThanEqual((r0).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x3f19999au,0x3f800000u,0x00000000u))))*0xffffffffu);r7.xyz=nativeValue43.xyz;
vec4 nativeValue44=uintBitsToFloat((floatBitsToUint((r7).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r7.xyz=nativeValue44.xyz;
vec4 nativeValue45=((r7).yyzy)+((r7).xxyx);r0.yz=nativeValue45.yz;
vec4 nativeValue46=((r0).yyzy)+(uintBitsToFloat(uvec4(0x00000000u,0x358637bdu,0x358637bdu,0x00000000u)));r0.yz=nativeValue46.yz;
vec4 nativeValue47=((r0).yyzy)*(uintBitsToFloat(uvec4(0x00000000u,0x3f000000u,0x3f000000u,0x00000000u)));r0.yz=nativeValue47.yz;
vec4 nativeValue48=fract((r0).yyzy);r0.yz=nativeValue48.yz;
vec4 nativeValue49=((r6).zzwz)*((r0).yyzy);r0.yz=nativeValue49.yz;
vec4 nativeValue50=((r0).yyzy)+((r0).yyzy);r0.yz=nativeValue50.yz;
vec4 nativeValue51=sourceSat(((r0).zzzz)+((r0).yyyy));r0.y=nativeValue51.y;
vec4 nativeValue52=fma((r0).yyyy,uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)),uintBitsToFloat(uvec4(0xbe800000u,0xbe800000u,0xbe800000u,0xbe800000u)));r7.x=nativeValue52.x;
vec4 nativeValue53=fma((r6).xxxx,uintBitsToFloat(uvec4(0xc4113473u,0xc00b8da0u,0x443168f7u,0x00000000u)),uintBitsToFloat(uvec4(0x43038fbdu,0x40227ffau,0xc4f74ea2u,0x00000000u)));r10.xyz=nativeValue53.xyz;
vec4 nativeValue54=fma((r6).xxxx,uintBitsToFloat(uvec4(0x00000000u,0xbf1e1f2au,0x44e47fd0u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0x3f857d20u,0xc40bcb54u,0x00000000u)));r11.xyz=nativeValue54.xyz;
vec4 nativeValue55=fma((r10).xxyz,(r6).yyyy,(r11).xxyz);r6.yzw=nativeValue55.yzw;
vec4 nativeValue56=uintBitsToFloat(uvec4(greaterThanEqual((r6).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x3e1aa194u,0x3f5cc74cu,0x3f800000u))))*0xffffffffu);r10.xyzw=nativeValue56.xyzw;
vec4 nativeValue57=uintBitsToFloat((floatBitsToUint((r10).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r10.xyzw=nativeValue57.xyzw;
vec4 nativeValue58=((r10).yzwy)+((r10).xyzx);r10.xyz=nativeValue58.xyz;
vec4 nativeValue59=((r10).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r10.xyz=nativeValue59.xyz;
vec4 nativeValue60=((r10).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r10.xyz=nativeValue60.xyz;
vec4 nativeValue61=fract((r10).xyzx);r10.xyz=nativeValue61.xyz;
vec4 nativeValue62=((r6).yzwy)*((r10).xyzx);r6.xyz=nativeValue62.xyz;
vec4 nativeValue63=((r6).xxyx)+((r6).xxyx);r0.yz=nativeValue63.yz;
vec4 nativeValue64=((r0).zzzz)+((r0).yyyy);r0.y=nativeValue64.y;
vec4 nativeValue65=sourceSat(fma((r6).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r0).yyyy));r7.y=nativeValue65.y;
vec4 nativeValue66=uintBitsToFloat(uvec4(greaterThanEqual((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f459579u,0x3f800000u))))*0xffffffffu);r0.yzw=nativeValue66.yzw;
vec4 nativeValue67=uintBitsToFloat((floatBitsToUint((r0).yzyw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x3f800000u)))));r6.xyw=nativeValue67.xyw;
vec4 nativeValue68=((r6).yyww)+((r6).xxyw);r0.yzw=nativeValue68.yzw;
vec4 nativeValue69=((r0).yyzw)+(uintBitsToFloat(uvec4(0x00000000u,0x358637bdu,0x358637bdu,0x358637bdu)));r0.yzw=nativeValue69.yzw;
vec4 nativeValue70=((r0).yyzw)*(uintBitsToFloat(uvec4(0x00000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r0.yzw=nativeValue70.yzw;
vec4 nativeValue71=fract((r0).yyzw);r0.yzw=nativeValue71.yzw;
vec4 nativeValue72=((r9).zzwz)*((r0).yyzy);r0.yz=nativeValue72.yz;
vec4 nativeValue73=((r0).yyzy)*(uintBitsToFloat(uvec4(0x00000000u,0x40000000u,0x40000000u,0x00000000u)));r0.yz=nativeValue73.yz;
vec4 nativeValue74=((r0).zzzz)+((r0).yyyy);r0.y=nativeValue74.y;
vec4 nativeValue75=fma((r0).wwww,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r0).yyyy);r0.y=nativeValue75.y;
vec4 nativeValue76=sourceSat(fma((r6).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r0).yyyy));r0.y=nativeValue76.y;
vec4 nativeValue77=fma((r0).yyyy,uintBitsToFloat(uvec4(0x3f666666u,0x3f666666u,0x3f666666u,0x3f666666u)),uintBitsToFloat(uvec4(0x3dcccccdu,0x3dcccccdu,0x3dcccccdu,0x3dcccccdu)));r0.y=nativeValue77.y;
vec4 nativeValue78=((r0).yyyy)*(uintBitsToFloat(uvec4(0x43fa0000u,0x43fa0000u,0x43fa0000u,0x43fa0000u)));r7.z=nativeValue78.z;
vec4 nativeValue79=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000006u,0x00000006u,0x00000006u,0x00000006u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).xxxx));r0.x=nativeValue79.x;
uint nativeUavAddress80=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress80<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress80]=(r1).xyzw;
vec4 nativeValue81=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r1.xyzw=nativeValue81.xyzw;
uint nativeUavAddress82=(floatBitsToUint((r1).xxxx)).x;
if(nativeUavAddress82<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress82]=(r3).xyzw;
vec4 nativeValue83=(r4).xyzx;r8.xyz=nativeValue83.xyz;
uint nativeUavAddress84=(floatBitsToUint((r1).yyyy)).x;
if(nativeUavAddress84<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress84]=(r8).xyzw;
vec4 nativeValue85=(r4).wwww;r7.w=nativeValue85.w;
uint nativeUavAddress86=(floatBitsToUint((r1).zzzz)).x;
if(nativeUavAddress86<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress86]=(r7).xyzw;
uint nativeUavAddress87=(floatBitsToUint((r1).wwww)).x;
if(nativeUavAddress87<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress87]=(r5).xyzw;
vec4 nativeValue88=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000005u,0x00000005u,0x00000005u,0x00000005u)))));r0.y=nativeValue88.y;
vec4 nativeValue89=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.w=nativeValue89.w;
uint nativeUavAddress90=(floatBitsToUint((r0).yyyy)).x;
if(nativeUavAddress90<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress90]=(r2).xyzw;
}
return;
}

void main(){d2SourceCompute();}
