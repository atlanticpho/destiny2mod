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
vec4 nativeValue5=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000005u,0x00000005u,0x00000005u,0x00000005u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).yyyy));r0.y=nativeValue5.y;
vec4 nativeValue6=sourceLoad_t0(floatBitsToUint((r0).yyyy)).xyzw;r1.xyzw=nativeValue6.xyzw;
vec4 nativeValue7=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r2.xyzw=nativeValue7.xyzw;
vec4 nativeValue8=sourceLoad_t0(floatBitsToUint((r2).xxxx)).xyzw;r3.xyzw=nativeValue8.xyzw;
vec4 nativeValue9=sourceLoad_t0(floatBitsToUint((r2).yyyy)).xzwy;r4.xyzw=nativeValue9.xyzw;
vec4 nativeValue10=sourceLoad_t0(floatBitsToUint((r2).zzzz)).xyzw;r5.xyzw=nativeValue10.xyzw;
vec4 nativeValue11=sourceLoad_t0(floatBitsToUint((r2).wwww)).yzxw;r2.z=nativeValue11.z;
vec4 nativeValue12=sourceSat((r5).zzyw);r0.yzw=nativeValue12.yzw;
vec4 nativeValue13=sourceSat((r4).xxxx);r6.x=nativeValue13.x;
vec4 nativeValue14=((r6).xxxx)*(uintBitsToFloat(uvec4(0x00000000u,0x403c28f6u,0x402e23b8u,0x00000000u)));r6.yz=nativeValue14.yz;
vec4 nativeValue15=fma((r6).xxxx,uintBitsToFloat(uvec4(0x3f770a3du,0x3f770a3du,0x3f770a3du,0x3f5b779fu)),uintBitsToFloat(uvec4(0xc039eb85u,0xc039eb85u,0xc039eb85u,0xc025019fu)));r7.xyzw=nativeValue15.xyzw;
vec4 nativeValue16=((r6).xxxx)*((r6).xxxx);r6.w=nativeValue16.w;
vec4 nativeValue17=sourceSat(fma((r7).xyzw,(r6).wwww,(r6).yyyz));r7.xyzw=nativeValue17.xyzw;
vec4 nativeValue18=fma((r7).xyzw,uintBitsToFloat(uvec4(0x3f666666u,0x3f59999au,0x00000000u,0xbf333334u)),uintBitsToFloat(uvec4(0x3dcccccdu,0x3e19999au,0x3f800000u,0xbe19999au)));r7.xyzw=nativeValue18.xyzw;
vec4 nativeValue19=fma((r6).xxxx,uintBitsToFloat(uvec4(0xc298adb8u,0xbfb9a5f4u,0x41363754u,0x00000000u)),uintBitsToFloat(uvec4(0x41744920u,0xbe1c1aceu,0xc1c962a8u,0x00000000u)));r8.xyz=nativeValue19.xyz;
vec4 nativeValue20=fma((r6).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x3df1ad21u,0x41817250u,0x00000000u)),uintBitsToFloat(uvec4(0x3f68d691u,0x3f7d8bc6u,0xc0195a8au,0x00000000u)));r9.xyz=nativeValue20.xyz;
vec4 nativeValue21=fma((r8).xyzx,(r6).wwww,(r9).xyzx);r8.xyz=nativeValue21.xyz;
vec4 nativeValue22=uintBitsToFloat(uvec4(greaterThanEqual((r6).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x3e088872u,0x3f3851ecu,0x3f800000u))))*0xffffffffu);r9.xyzw=nativeValue22.xyzw;
vec4 nativeValue23=uintBitsToFloat((floatBitsToUint((r9).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r9.xyzw=nativeValue23.xyzw;
vec4 nativeValue24=((r9).yzwy)+((r9).xyzx);r9.xyz=nativeValue24.xyz;
vec4 nativeValue25=((r9).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r9.xyz=nativeValue25.xyz;
vec4 nativeValue26=((r9).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r9.xyz=nativeValue26.xyz;
vec4 nativeValue27=fract((r9).xyzx);r9.xyz=nativeValue27.xyz;
vec4 nativeValue28=((r8).xyzx)*((r9).xyzx);r8.xyz=nativeValue28.xyz;
vec4 nativeValue29=((r8).xxyx)+((r8).xxyx);r6.yz=nativeValue29.yz;
vec4 nativeValue30=((r6).zzzz)+((r6).yyyy);r6.y=nativeValue30.y;
vec4 nativeValue31=sourceSat(fma((r8).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r6).yyyy));r6.y=nativeValue31.y;
vec4 nativeValue32=((r6).yyyy)*(uintBitsToFloat(uvec4(0x3f4ccccdu,0x3f4ccccdu,0x3f4ccccdu,0x3f4ccccdu)));r6.y=nativeValue32.y;
vec4 nativeValue33=sourceSat((r3).wwww);r6.z=nativeValue33.z;
vec4 nativeValue34=fma((r6).zzzz,uintBitsToFloat(uvec4(0x3f151948u,0xbf97e97du,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0xbeca8c9cu,0x3f800000u,0x00000000u,0x00000000u)));r8.xy=nativeValue34.xy;
vec4 nativeValue35=((r6).zzzz)*((r6).zzzz);r6.z=nativeValue35.z;
vec4 nativeValue36=sourceSat(fma((r8).xxxx,(r6).zzzz,(r8).yyyy));r6.z=nativeValue36.z;
vec4 nativeValue37=((r6).zzzz)*((r6).yyyy);r8.w=nativeValue37.w;
vec4 nativeValue38=fma((r6).xxxx,uintBitsToFloat(uvec4(0xc7024041u,0x45d7dd7eu,0xbf47f1fau,0x00000000u)),uintBitsToFloat(uvec4(0x44f72ec8u,0xc4a25a0bu,0x3fd6509cu,0x00000000u)));r9.xyz=nativeValue38.xyz;
vec4 nativeValue39=fma((r6).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x4264c3eau,0xbf80b652u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0x3ecc09c4u,0x3de5eaabu,0x00000000u)));r10.xyz=nativeValue39.xyz;
vec4 nativeValue40=fma((r9).xxyz,(r6).wwww,(r10).xxyz);r6.yzw=nativeValue40.yzw;
vec4 nativeValue41=uintBitsToFloat(uvec4(greaterThanEqual((r6).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x3d317df2u,0x3dc5f959u,0x3f800000u))))*0xffffffffu);r9.xyzw=nativeValue41.xyzw;
vec4 nativeValue42=uintBitsToFloat((floatBitsToUint((r9).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r9.xyzw=nativeValue42.xyzw;
vec4 nativeValue43=((r9).yzwy)+((r9).xyzx);r9.xyz=nativeValue43.xyz;
vec4 nativeValue44=((r9).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r9.xyz=nativeValue44.xyz;
vec4 nativeValue45=((r9).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r9.xyz=nativeValue45.xyz;
vec4 nativeValue46=fract((r9).xyzx);r9.xyz=nativeValue46.xyz;
vec4 nativeValue47=((r6).yzwy)*((r9).xyzx);r6.xyz=nativeValue47.xyz;
vec4 nativeValue48=((r6).xyxx)+((r6).xyxx);r6.xy=nativeValue48.xy;
vec4 nativeValue49=((r6).yyyy)+((r6).xxxx);r6.x=nativeValue49.x;
vec4 nativeValue50=sourceSat(fma((r6).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r6).xxxx));r6.x=nativeValue50.x;
vec4 nativeValue51=fma((r6).xxxx,uintBitsToFloat(uvec4(0x41100000u,0x41100000u,0x41100000u,0x41100000u)),uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r6.x=nativeValue51.x;
vec4 nativeValue52=sourceSat((C_cb0[2]).zzzz);r6.y=nativeValue52.y;
vec4 nativeValue53=fma((r6).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0xbff9a7dbu,0xc0700000u)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x4095ee9eu,0x3f800000u)));r6.zw=nativeValue53.zw;
vec4 nativeValue54=((r6).yyyy)*((r6).yyyy);r9.x=nativeValue54.x;
vec4 nativeValue55=fma((r6).zzzz,(r9).xxxx,(r6).wwww);r6.z=nativeValue55.z;
vec4 nativeValue56=uintBitsToFloat(uvec4(greaterThanEqual((r6).yyyy,uintBitsToFloat(uvec4(0x3f488883u,0x3f488883u,0x3f488883u,0x3f488883u))))*0xffffffffu);r6.y=nativeValue56.y;
vec4 nativeValue57=mix(uintBitsToFloat(uvec4(0x3f000008u,0x3f000008u,0x3f000008u,0x3f000008u)),uintBitsToFloat(uvec4(0x35000000u,0x35000000u,0x35000000u,0x35000000u)),notEqual(floatBitsToUint((r6).yyyy),uvec4(0u)));r6.y=nativeValue57.y;
vec4 nativeValue58=sourceSat(vec4(dot(((r6).yyyy).xy,((r6).zzzz).xy)));r6.y=nativeValue58.y;
vec4 nativeValue59=fma((r6).yyyy,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)),uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r6.y=nativeValue59.y;
vec4 nativeValue60=((r6).yyyy)*((r6).xxxx);r6.x=nativeValue60.x;
vec4 nativeValue61=fma((r0).zzzz,uintBitsToFloat(uvec4(0x3f2b851fu,0x489c9c9du,0x3f2e148cu,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0xc81c9c88u,0x3ea3d6e9u,0x00000000u)));r9.xyz=nativeValue61.xyz;
vec4 nativeValue62=uintBitsToFloat(uvec4(greaterThanEqual((r0).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x3f000000u,0x3f000011u,0x3f800000u))))*0xffffffffu);r10.xyzw=nativeValue62.xyzw;
vec4 nativeValue63=uintBitsToFloat((floatBitsToUint((r10).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r10.xyzw=nativeValue63.xyzw;
vec4 nativeValue64=((r10).yzwy)+((r10).xyzx);r10.xyz=nativeValue64.xyz;
vec4 nativeValue65=((r10).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r10.xyz=nativeValue65.xyz;
vec4 nativeValue66=((r10).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r10.xyz=nativeValue66.xyz;
vec4 nativeValue67=fract((r10).xyzx);r10.xyz=nativeValue67.xyz;
vec4 nativeValue68=((r9).xyzx)*((r10).xyzx);r9.xyz=nativeValue68.xyz;
vec4 nativeValue69=((r9).xyxx)*(uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x00000000u,0x00000000u)));r9.xy=nativeValue69.xy;
vec4 nativeValue70=((r9).yyyy)+((r9).xxxx);r9.x=nativeValue70.x;
vec4 nativeValue71=fma((r9).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r9).xxxx);r9.x=nativeValue71.x;
vec4 nativeValue72=sourceSat(fma((r10).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r9).xxxx));r6.z=nativeValue72.z;
vec4 nativeValue73=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x0000000au,0x0000000au,0x0000000au,0x0000000au)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).xxxx));r0.x=nativeValue73.x;
vec4 nativeValue74=fma((r0).zzzy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f800000u,0xbe800000u)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x3f400000u)));r9.zw=nativeValue74.zw;
vec4 nativeValue75=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r9.y=nativeValue75.y;
uint nativeUavAddress76=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress76<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress76]=(r9).wwyz;
vec4 nativeValue77=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r10.xyzw=nativeValue77.xyzw;
uint nativeUavAddress78=(floatBitsToUint((r10).xxxx)).x;
if(nativeUavAddress78<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress78]=(r1).xyzw;
uint nativeUavAddress79=(floatBitsToUint((r10).yyyy)).x;
if(nativeUavAddress79<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress79]=(r3).xyzw;
vec4 nativeValue80=(r7).xyzx;r1.xyz=nativeValue80.xyz;
vec4 nativeValue81=(r4).xxxx;r1.w=nativeValue81.w;
uint nativeUavAddress82=(floatBitsToUint((r10).zzzz)).x;
if(nativeUavAddress82<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress82]=(r1).xyzw;
vec4 nativeValue83=uintBitsToFloat(uvec4(0x3d2f6944u,0x3d2f6944u,0x3d2f6944u,0x3d2f6944u));r4.x=nativeValue83.x;
uint nativeUavAddress84=(floatBitsToUint((r10).wwww)).x;
if(nativeUavAddress84<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress84]=(r4).xxxw;
vec4 nativeValue85=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000005u,0x00000006u,0x00000007u,0x00000008u)))));r1.xyzw=nativeValue85.xyzw;
uint nativeUavAddress86=(floatBitsToUint((r1).xxxx)).x;
if(nativeUavAddress86<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress86]=(r9).wwyz;
vec4 nativeValue87=(r4).yzyy;r9.xy=nativeValue87.xy;
uint nativeUavAddress88=(floatBitsToUint((r1).yyyy)).x;
if(nativeUavAddress88<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress88]=(r9).xyzw;
vec4 nativeValue89=fma((r0).wzww,uintBitsToFloat(uvec4(0x3f800000u,0x3eccccceu,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0x3f4ccccdu,0x00000000u,0x00000000u)));r8.xy=nativeValue89.xy;
vec4 nativeValue90=(r7).wwww;r8.z=nativeValue90.z;
uint nativeUavAddress91=(floatBitsToUint((r1).zzzz)).x;
if(nativeUavAddress91<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress91]=(r8).xyzw;
vec4 nativeValue92=(r5).xxxy;r6.yw=nativeValue92.yw;
uint nativeUavAddress93=(floatBitsToUint((r1).wwww)).x;
if(nativeUavAddress93<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress93]=(r6).xyzw;
vec4 nativeValue94=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000009u,0x00000009u,0x00000009u,0x00000009u)))));r0.y=nativeValue94.y;
vec4 nativeValue95=(r5).zwzz;r2.xy=nativeValue95.xy;
vec4 nativeValue96=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.w=nativeValue96.w;
uint nativeUavAddress97=(floatBitsToUint((r0).yyyy)).x;
if(nativeUavAddress97<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress97]=(r2).xyzw;
}
return;
}

void main(){d2SourceCompute();}
