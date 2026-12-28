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
vec4 r0,r1,r2,r3,r4,r5,r6,r7,r8,r9,r10,r11,r12;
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
vec4 nativeValue9=sourceLoad_t0(floatBitsToUint((r2).yyyy)).xyzw;r4.xy=nativeValue9.xy;
vec4 nativeValue10=sourceLoad_t0(floatBitsToUint((r2).zzzz)).xyzw;r5.yzw=nativeValue10.yzw;
vec4 nativeValue11=sourceLoad_t0(floatBitsToUint((r2).wwww)).xyzw;r2.xyzw=nativeValue11.xyzw;
vec4 nativeValue12=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000005u,0x00000005u,0x00000005u,0x00000005u)))));r0.y=nativeValue12.y;
vec4 nativeValue13=sourceLoad_t0(floatBitsToUint((r0).yyyy)).xyzw;r6.x=nativeValue13.x;
vec4 nativeValue14=sourceSat((r1).wwww);r0.y=nativeValue14.y;
vec4 nativeValue15=((r0).yyyy)*(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3dcccccdu,0x4036db6eu)));r7.zw=nativeValue15.zw;
vec4 nativeValue16=fma((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f679e7cu,0x3f0e38ebu)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0xc030c30du,0xc0071c71u)));r0.zw=nativeValue16.zw;
vec4 nativeValue17=((r0).yyyy)*((r0).yyyy);r8.x=nativeValue17.x;
vec4 nativeValue18=sourceSat(fma((r0).zzzz,(r8).xxxx,(r7).wwww));r0.z=nativeValue18.z;
vec4 nativeValue19=((r0).zzzz)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r9.w=nativeValue19.w;
vec4 nativeValue20=sourceSat((r5).zzzw);r7.xw=nativeValue20.xw;
vec4 nativeValue21=sourceSat((r2).xyyz);r10.xyzw=nativeValue21.xyzw;
vec4 nativeValue22=fma((r10).xyzw,uintBitsToFloat(uvec4(0x3f266666u,0xc080aed8u,0x41fb1bd8u,0xbd91d042u)),uintBitsToFloat(uvec4(0x3eb33333u,0x401a6b6au,0xc296b87fu,0x3f891d04u)));r11.xyzw=nativeValue22.xyzw;
vec4 nativeValue23=((r0).yyyy)*(uintBitsToFloat(uvec4(0x40238e3bu,0x40238e3bu,0x40238e3bu,0x40238e3bu)));r0.z=nativeValue23.z;
vec4 nativeValue24=sourceSat(fma((r0).wwww,(r8).xxxx,(r0).zzzz));r0.z=nativeValue24.z;
vec4 nativeValue25=fma((r0).zzzz,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)),uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r0.z=nativeValue25.z;
vec4 nativeValue26=((r0).zzzz)*((r11).xxxx);r0.z=nativeValue26.z;
vec4 nativeValue27=((r0).zzzz)*(uintBitsToFloat(uvec4(0x40400000u,0x40400000u,0x40400000u,0x40400000u)));r12.y=nativeValue27.y;
vec4 nativeValue28=fma((r10).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x42623839u)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f800000u,0xc149549cu)));r0.zw=nativeValue28.zw;
vec4 nativeValue29=((r10).zzzw)*((r10).zzzw);r8.yzw=nativeValue29.yzw;
vec4 nativeValue30=((r8).wwww)*((r11).wwww);r8.w=nativeValue30.w;
vec4 nativeValue31=fma((r11).yyyz,(r8).yyyz,(r0).zzzw);r0.zw=nativeValue31.zw;
vec4 nativeValue32=uintBitsToFloat(uvec4(greaterThanEqual((r10).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x3f19999au,0x3f800000u,0x00000000u))))*0xffffffffu);r10.xyz=nativeValue32.xyz;
vec4 nativeValue33=uintBitsToFloat((floatBitsToUint((r10).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r10.xyz=nativeValue33.xyz;
vec4 nativeValue34=((r10).yyzy)+((r10).xxyx);r8.yz=nativeValue34.yz;
vec4 nativeValue35=((r8).yyzy)+(uintBitsToFloat(uvec4(0x00000000u,0x358637bdu,0x358637bdu,0x00000000u)));r8.yz=nativeValue35.yz;
vec4 nativeValue36=((r8).yyzy)*(uintBitsToFloat(uvec4(0x00000000u,0x3f000000u,0x3f000000u,0x00000000u)));r8.yz=nativeValue36.yz;
vec4 nativeValue37=fract((r8).yyzy);r8.yz=nativeValue37.yz;
vec4 nativeValue38=((r0).zzzw)*((r8).yyyz);r0.zw=nativeValue38.zw;
vec4 nativeValue39=((r0).zzzw)+((r0).zzzw);r0.zw=nativeValue39.zw;
vec4 nativeValue40=sourceSat(((r0).wwww)+((r0).zzzz));r0.z=nativeValue40.z;
vec4 nativeValue41=fma((r0).zzzz,uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)),uintBitsToFloat(uvec4(0xbe800000u,0xbe800000u,0xbe800000u,0xbe800000u)));r12.z=nativeValue41.z;
vec4 nativeValue42=fma((r0).yyyy,uintBitsToFloat(uvec4(0xc4f16063u,0xbf284524u,0x42b1692du,0x00000000u)),uintBitsToFloat(uvec4(0x43641947u,0xbde1df33u,0xc36939a5u,0x00000000u)));r10.xyz=nativeValue42.xyz;
vec4 nativeValue43=fma((r0).yyyy,uintBitsToFloat(uvec4(0x40c71c73u,0x3d142a24u,0x43485a31u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0x3f7f8499u,0xc25f511au,0x00000000u)));r11.xyz=nativeValue43.xyz;
vec4 nativeValue44=fma((r10).xyzx,(r8).xxxx,(r11).xyzx);r8.xyz=nativeValue44.xyz;
vec4 nativeValue45=uintBitsToFloat(uvec4(greaterThanEqual((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3db98e97u,0x3f467169u,0x3f800000u))))*0xffffffffu);r10.xyzw=nativeValue45.xyzw;
vec4 nativeValue46=uintBitsToFloat((floatBitsToUint((r10).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r10.xyzw=nativeValue46.xyzw;
vec4 nativeValue47=((r10).yyzw)+((r10).xxyz);r0.yzw=nativeValue47.yzw;
vec4 nativeValue48=((r0).yyzw)+(uintBitsToFloat(uvec4(0x00000000u,0x358637bdu,0x358637bdu,0x358637bdu)));r0.yzw=nativeValue48.yzw;
vec4 nativeValue49=((r0).yyzw)*(uintBitsToFloat(uvec4(0x00000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r0.yzw=nativeValue49.yzw;
vec4 nativeValue50=fract((r0).yyzw);r0.yzw=nativeValue50.yzw;
vec4 nativeValue51=((r8).xxyz)*((r0).yyzw);r0.yzw=nativeValue51.yzw;
vec4 nativeValue52=((r0).yyzy)*(uintBitsToFloat(uvec4(0x00000000u,0x40000000u,0x40000000u,0x00000000u)));r0.yz=nativeValue52.yz;
vec4 nativeValue53=((r0).zzzz)+((r0).yyyy);r0.y=nativeValue53.y;
vec4 nativeValue54=fma((r0).wwww,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r0).yyyy);r0.y=nativeValue54.y;
vec4 nativeValue55=sourceSat(fma((r10).wwww,uintBitsToFloat(uvec4(0x3b5a6e76u,0x3b5a6e76u,0x3b5a6e76u,0x3b5a6e76u)),(r0).yyyy));r12.w=nativeValue55.w;
vec4 nativeValue56=sourceMin((r8).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue56.y;
vec4 nativeValue57=fma((r0).yyyy,uintBitsToFloat(uvec4(0x41600000u,0x41600000u,0x41600000u,0x41600000u)),uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r5.x=nativeValue57.x;
vec4 nativeValue58=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x0000000au,0x0000000au,0x0000000au,0x0000000au)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).xxxx));r0.x=nativeValue58.x;
vec4 nativeValue59=uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u));r7.y=nativeValue59.y;
uint nativeUavAddress60=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress60<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress60]=(r7).yyxz;
vec4 nativeValue61=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r8.xyzw=nativeValue61.xyzw;
vec4 nativeValue62=uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x00000000u,0x00000000u));r9.xy=nativeValue62.xy;
vec4 nativeValue63=(r7).xxxx;r9.z=nativeValue63.z;
uint nativeUavAddress64=(floatBitsToUint((r8).xxxx)).x;
if(nativeUavAddress64<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress64]=(r9).xyzw;
vec4 nativeValue65=uintBitsToFloat(uvec4(0x3e99999au,0x3e99999au,0x3e99999au,0x3e99999au));r7.x=nativeValue65.x;
vec4 nativeValue66=(C_cb0[3]).xxxx;r7.z=nativeValue66.z;
uint nativeUavAddress67=(floatBitsToUint((r8).yyyy)).x;
if(nativeUavAddress67<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress67]=(r7).xxzw;
uint nativeUavAddress68=(floatBitsToUint((r8).zzzz)).x;
if(nativeUavAddress68<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress68]=(r1).xyzw;
uint nativeUavAddress69=(floatBitsToUint((r8).wwww)).x;
if(nativeUavAddress69<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress69]=(r3).xyzw;
vec4 nativeValue70=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000005u,0x00000006u,0x00000007u,0x00000008u)))));r1.xyzw=nativeValue70.xyzw;
vec4 nativeValue71=(r9).zzzz;r4.zw=nativeValue71.zw;
uint nativeUavAddress72=(floatBitsToUint((r1).xxxx)).x;
if(nativeUavAddress72<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress72]=(r4).xyzw;
vec4 nativeValue73=(r7).wwww;r12.x=nativeValue73.x;
uint nativeUavAddress74=(floatBitsToUint((r1).yyyy)).x;
if(nativeUavAddress74<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress74]=(r12).xyzw;
uint nativeUavAddress75=(floatBitsToUint((r1).zzzz)).x;
if(nativeUavAddress75<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress75]=(r5).xyzw;
uint nativeUavAddress76=(floatBitsToUint((r1).wwww)).x;
if(nativeUavAddress76<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress76]=(r2).xyzw;
vec4 nativeValue77=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000009u,0x00000009u,0x00000009u,0x00000009u)))));r0.y=nativeValue77.y;
vec4 nativeValue78=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r6.yzw=nativeValue78.yzw;
uint nativeUavAddress79=(floatBitsToUint((r0).yyyy)).x;
if(nativeUavAddress79<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress79]=(r6).xyzw;
}
return;
}

void main(){d2SourceCompute();}
