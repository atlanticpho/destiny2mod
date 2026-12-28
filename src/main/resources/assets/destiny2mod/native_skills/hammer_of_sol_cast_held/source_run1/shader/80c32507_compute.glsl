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
vec4 r0,r1,r2,r3,r4,r5,r6,r7,r8;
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
vec4 nativeValue11=sourceLoad_t0(floatBitsToUint((r0).wwww)).zwxy;r4.zw=nativeValue11.zw;
vec4 nativeValue12=sourceSat((r3).wwww);r0.y=nativeValue12.y;
vec4 nativeValue13=fma((r0).yyyy,uintBitsToFloat(uvec4(0x3f36908au,0xbfac2353u,0x41b8bb91u,0xbf2e18f0u)),uintBitsToFloat(uvec4(0xbebc93eau,0x3f800000u,0xc16e1182u,0x3ff2fc7au)));r5.xyzw=nativeValue13.xyzw;
vec4 nativeValue14=((r0).yyyy)*((r0).yyyy);r0.z=nativeValue14.z;
vec4 nativeValue15=sourceSat(fma((r5).xxxx,(r0).zzzz,(r5).yyyy));r0.w=nativeValue15.w;
vec4 nativeValue16=fma((r0).wwww,uintBitsToFloat(uvec4(0x3f266666u,0x3f266666u,0x3f266666u,0x3f266666u)),uintBitsToFloat(uvec4(0x3dcccccdu,0x3dcccccdu,0x3dcccccdu,0x3dcccccdu)));r6.y=nativeValue16.y;
vec4 nativeValue17=sourceSat((r4).zzzz);r0.w=nativeValue17.w;
vec4 nativeValue18=fma((r0).wwww,uintBitsToFloat(uvec4(0xbe7286b6u,0xc00f286bu,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x3fbca1b6u,0x3f800000u,0x00000000u,0x00000000u)));r5.xy=nativeValue18.xy;
vec4 nativeValue19=((r0).wwww)*((r0).wwww);r0.w=nativeValue19.w;
vec4 nativeValue20=sourceSat(fma((r5).xxxx,(r0).wwww,(r5).yyyy));r0.w=nativeValue20.w;
vec4 nativeValue21=fma((r0).wwww,uintBitsToFloat(uvec4(0x3c1374bcu,0x3c1374bcu,0x3c1374bcu,0x3c1374bcu)),uintBitsToFloat(uvec4(0x3a83126fu,0x3a83126fu,0x3a83126fu,0x3a83126fu)));r0.w=nativeValue21.w;
vec4 nativeValue22=sourceSat(fma((C_cb0[4]).wwww,uintBitsToFloat(uvec4(0x3e12491bu,0x3e12491bu,0x3e12491bu,0x3e12491bu)),uintBitsToFloat(uvec4(0xbedb6da8u,0xbedb6da8u,0xbedb6da8u,0xbedb6da8u))));r5.x=nativeValue22.x;
vec4 nativeValue23=fma((r5).xxxx,uintBitsToFloat(uvec4(0x3f19999au,0x3f19999au,0x3f19999au,0x3f19999au)),uintBitsToFloat(uvec4(0x3ecccccdu,0x3ecccccdu,0x3ecccccdu,0x3ecccccdu)));r5.x=nativeValue23.x;
vec4 nativeValue24=((r0).wwww)*((r5).xxxx);r0.w=nativeValue24.w;
vec4 nativeValue25=sourceSat((r1).wwww);r5.x=nativeValue25.x;
vec4 nativeValue26=fma((r5).xxxx,uintBitsToFloat(uvec4(0x3e2fca00u,0xbfda5a57u,0x3e4dc8b8u,0x4126a18fu)),uintBitsToFloat(uvec4(0x3f08c22fu,0x3f800000u,0xbf9df71fu,0xc1bb749cu)));r7.xyzw=nativeValue26.xyzw;
vec4 nativeValue27=((r5).xxxx)*((r5).xxxx);r5.y=nativeValue27.y;
vec4 nativeValue28=sourceSat(fma((r7).xxxx,(r5).yyyy,(r7).yyyy));r7.x=nativeValue28.x;
vec4 nativeValue29=fma((r7).xxxx,uintBitsToFloat(uvec4(0x3f7fbe77u,0x3f7fbe77u,0x3f7fbe77u,0x3f7fbe77u)),uintBitsToFloat(uvec4(0x3a83126fu,0x3a83126fu,0x3a83126fu,0x3a83126fu)));r7.x=nativeValue29.x;
vec4 nativeValue30=((r0).wwww)*((r7).xxxx);r6.z=nativeValue30.z;
vec4 nativeValue31=fma((r5).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x41794c19u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x3f800000u,0xc02411bau,0x00000000u,0x00000000u)));r7.xy=nativeValue31.xy;
vec4 nativeValue32=fma((r7).zwzz,(r5).yyyy,(r7).xyxx);r7.xy=nativeValue32.xy;
vec4 nativeValue33=uintBitsToFloat(uvec4(greaterThanEqual((r5).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x3f18bf2bu,0x3f800000u,0x00000000u))))*0xffffffffu);r8.xyz=nativeValue33.xyz;
vec4 nativeValue34=uintBitsToFloat((floatBitsToUint((r8).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r8.xyz=nativeValue34.xyz;
vec4 nativeValue35=((r8).yzyy)+((r8).xyxx);r5.xy=nativeValue35.xy;
vec4 nativeValue36=((r5).xyxx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x00000000u,0x00000000u)));r5.xy=nativeValue36.xy;
vec4 nativeValue37=((r5).xyxx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x00000000u,0x00000000u)));r5.xy=nativeValue37.xy;
vec4 nativeValue38=fract((r5).xyxx);r5.xy=nativeValue38.xy;
vec4 nativeValue39=((r7).xyxx)*((r5).xyxx);r5.xy=nativeValue39.xy;
vec4 nativeValue40=((r5).xyxx)+((r5).xyxx);r5.xy=nativeValue40.xy;
vec4 nativeValue41=sourceSat(((r5).yyyy)+((r5).xxxx));r0.w=nativeValue41.w;
vec4 nativeValue42=((r0).wwww)*(uintBitsToFloat(uvec4(0x43fa0000u,0x43fa0000u,0x43fa0000u,0x43fa0000u)));r6.w=nativeValue42.w;
vec4 nativeValue43=fma((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0xbfe0d38du,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x3f800000u,0x3f09c715u,0x00000000u,0x00000000u)));r5.xy=nativeValue43.xy;
vec4 nativeValue44=fma((r5).zzzw,(r0).zzzz,(r5).xxxy);r0.zw=nativeValue44.zw;
vec4 nativeValue45=uintBitsToFloat(uvec4(greaterThanEqual((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3ed23077u,0x3f800000u,0x00000000u))))*0xffffffffu);r5.xyz=nativeValue45.xyz;
vec4 nativeValue46=uintBitsToFloat((floatBitsToUint((r5).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r5.xyz=nativeValue46.xyz;
vec4 nativeValue47=((r5).yzyy)+((r5).xyxx);r5.xy=nativeValue47.xy;
vec4 nativeValue48=((r5).xyxx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x00000000u,0x00000000u)));r5.xy=nativeValue48.xy;
vec4 nativeValue49=((r5).xyxx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x00000000u,0x00000000u)));r5.xy=nativeValue49.xy;
vec4 nativeValue50=fract((r5).xyxx);r5.xy=nativeValue50.xy;
vec4 nativeValue51=((r0).zzwz)*((r5).xxyx);r0.yz=nativeValue51.yz;
vec4 nativeValue52=((r0).yyzy)+((r0).yyzy);r0.yz=nativeValue52.yz;
vec4 nativeValue53=sourceSat(((r0).zzzz)+((r0).yyyy));r0.y=nativeValue53.y;
vec4 nativeValue54=fma((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0xbe87ed64u,0xbdf52f3du,0x00000000u)),uintBitsToFloat(uvec4(0x3f800000u,0x3eef1c76u,0x3e2240fbu,0x00000000u)));r5.xyz=nativeValue54.xyz;
vec4 nativeValue55=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000005u,0x00000005u,0x00000005u,0x00000005u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).xxxx));r0.x=nativeValue55.x;
uint nativeUavAddress56=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress56<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress56]=(r1).xyzw;
vec4 nativeValue57=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r1.xyzw=nativeValue57.xyzw;
uint nativeUavAddress58=(floatBitsToUint((r1).xxxx)).x;
if(nativeUavAddress58<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress58]=(r2).xyzw;
vec4 nativeValue59=(r3).xxxx;r5.w=nativeValue59.w;
uint nativeUavAddress60=(floatBitsToUint((r1).yyyy)).x;
if(nativeUavAddress60<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress60]=(r5).xyzw;
vec4 nativeValue61=(r3).yyyy;r6.x=nativeValue61.x;
uint nativeUavAddress62=(floatBitsToUint((r1).zzzz)).x;
if(nativeUavAddress62<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress62]=(r6).xyzw;
vec4 nativeValue63=(r3).zwzz;r4.xy=nativeValue63.xy;
uint nativeUavAddress64=(floatBitsToUint((r1).wwww)).x;
if(nativeUavAddress64<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress64]=(r4).xyzw;
}
return;
}

void main(){d2SourceCompute();}
