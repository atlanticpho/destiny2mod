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
vec4 r0,r1,r2,r3,r4,r5,r6,r7;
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
vec4 nativeValue11=sourceLoad_t0(floatBitsToUint((r0).wwww)).zxyw;r4.yz=nativeValue11.yz;
vec4 nativeValue12=sourceSat((r3).wwww);r0.y=nativeValue12.y;
vec4 nativeValue13=fma((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0xbfa34f72u,0xc051a7b9u)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x40634f72u,0x3f800000u)));r0.zw=nativeValue13.zw;
vec4 nativeValue14=((r0).yyyy)*((r0).yyyy);r0.y=nativeValue14.y;
vec4 nativeValue15=sourceSat(fma((r0).zzzz,(r0).yyyy,(r0).wwww));r0.y=nativeValue15.y;
vec4 nativeValue16=fma((r0).yyyy,uintBitsToFloat(uvec4(0x3ca3d70au,0x3ca3d70au,0x3ca3d70au,0x3ca3d70au)),uintBitsToFloat(uvec4(0x3c23d70au,0x3c23d70au,0x3c23d70au,0x3c23d70au)));r0.y=nativeValue16.y;
vec4 nativeValue17=sourceSat((r1).wwww);r0.z=nativeValue17.z;
vec4 nativeValue18=fma((r0).zzzz,uintBitsToFloat(uvec4(0xc393d1ceu,0x3e473e25u,0x00000000u,0xc038290fu)),uintBitsToFloat(uvec4(0x42a899c5u,0x3f92cd6cu,0x00000000u,0x3fc49cedu)));r5.xyzw=nativeValue18.xyzw;
vec4 nativeValue19=((r0).zzzz)*((r0).zzzz);r0.w=nativeValue19.w;
vec4 nativeValue20=fma((r5).xyxx,(r0).wwww,(r5).zwzz);r5.xy=nativeValue20.xy;
vec4 nativeValue21=uintBitsToFloat(uvec4(greaterThanEqual((r0).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x3e503687u,0x3f800000u,0x00000000u))))*0xffffffffu);r6.xyz=nativeValue21.xyz;
vec4 nativeValue22=uintBitsToFloat((floatBitsToUint((r6).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r6.xyz=nativeValue22.xyz;
vec4 nativeValue23=((r6).yyyz)+((r6).xxxy);r5.zw=nativeValue23.zw;
vec4 nativeValue24=((r5).zzzw)+(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x358637bdu,0x358637bdu)));r5.zw=nativeValue24.zw;
vec4 nativeValue25=((r5).zzzw)*(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f000000u,0x3f000000u)));r5.zw=nativeValue25.zw;
vec4 nativeValue26=fract((r5).zzzw);r5.zw=nativeValue26.zw;
vec4 nativeValue27=((r5).xyxx)*((r5).zwzz);r5.xy=nativeValue27.xy;
vec4 nativeValue28=((r5).xyxx)+((r5).xyxx);r5.xy=nativeValue28.xy;
vec4 nativeValue29=sourceSat(((r5).yyyy)+((r5).xxxx));r5.x=nativeValue29.x;
vec4 nativeValue30=((r0).yyyy)*((r5).xxxx);r0.y=nativeValue30.y;
vec4 nativeValue31=sourceSat(fma((C_cb0[4]).xxxx,uintBitsToFloat(uvec4(0x3e4ccccdu,0x3e4ccccdu,0x3e4ccccdu,0x3e4ccccdu)),uintBitsToFloat(uvec4(0xbf19999au,0xbf19999au,0xbf19999au,0xbf19999au))));r5.x=nativeValue31.x;
vec4 nativeValue32=fma((r5).xxxx,uintBitsToFloat(uvec4(0x3f266666u,0x3f266666u,0x3f266666u,0x3f266666u)),uintBitsToFloat(uvec4(0x3eb33333u,0x3eb33333u,0x3eb33333u,0x3eb33333u)));r5.x=nativeValue32.x;
vec4 nativeValue33=((r0).yyyy)*((r5).xxxx);r5.y=nativeValue33.y;
vec4 nativeValue34=fma((r0).zzzz,uintBitsToFloat(uvec4(0xc41222dbu,0x402e7b29u,0xbea9ac9bu,0x3f537a92u)),uintBitsToFloat(uvec4(0x43065315u,0xc090b5b9u,0x00000000u,0x3f784684u)));r6.xyzw=nativeValue34.xyzw;
vec4 nativeValue35=fma((r6).xyxx,(r0).wwww,(r6).zwzz);r6.xy=nativeValue35.xy;
vec4 nativeValue36=uintBitsToFloat(uvec4(greaterThanEqual((r0).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x3e1d0353u,0x3f800000u,0x00000000u))))*0xffffffffu);r7.xyz=nativeValue36.xyz;
vec4 nativeValue37=uintBitsToFloat((floatBitsToUint((r7).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r7.xyz=nativeValue37.xyz;
vec4 nativeValue38=((r7).yyyz)+((r7).xxxy);r6.zw=nativeValue38.zw;
vec4 nativeValue39=((r6).zzzw)+(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x358637bdu,0x358637bdu)));r6.zw=nativeValue39.zw;
vec4 nativeValue40=((r6).zzzw)*(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f000000u,0x3f000000u)));r6.zw=nativeValue40.zw;
vec4 nativeValue41=fract((r6).zzzw);r6.zw=nativeValue41.zw;
vec4 nativeValue42=((r6).xyxx)*((r6).zwzz);r6.xy=nativeValue42.xy;
vec4 nativeValue43=((r6).xyxx)+((r6).xyxx);r6.xy=nativeValue43.xy;
vec4 nativeValue44=sourceSat(((r6).yyyy)+((r6).xxxx));r0.y=nativeValue44.y;
vec4 nativeValue45=((r0).yyyy)*(uintBitsToFloat(uvec4(0x40a00000u,0x40a00000u,0x40a00000u,0x40a00000u)));r5.z=nativeValue45.z;
vec4 nativeValue46=fma((r0).zzzz,uintBitsToFloat(uvec4(0xc1b79fadu,0x4139823du,0x00000000u,0x4176ba04u)),uintBitsToFloat(uvec4(0x41743836u,0xc1c8d02du,0x00000000u,0xbff4df1eu)));r6.xyzw=nativeValue46.xyzw;
vec4 nativeValue47=fma((r6).xxxy,(r0).wwww,(r6).zzzw);r0.yw=nativeValue47.yw;
vec4 nativeValue48=uintBitsToFloat(uvec4(greaterThanEqual((r0).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x3ee2fc8bu,0x3f800000u,0x00000000u))))*0xffffffffu);r6.xyz=nativeValue48.xyz;
vec4 nativeValue49=uintBitsToFloat((floatBitsToUint((r6).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r6.xyz=nativeValue49.xyz;
vec4 nativeValue50=((r6).yzyy)+((r6).xyxx);r6.xy=nativeValue50.xy;
vec4 nativeValue51=((r6).xyxx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x00000000u,0x00000000u)));r6.xy=nativeValue51.xy;
vec4 nativeValue52=((r6).xyxx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x00000000u,0x00000000u)));r6.xy=nativeValue52.xy;
vec4 nativeValue53=fract((r6).xyxx);r6.xy=nativeValue53.xy;
vec4 nativeValue54=((r0).yywy)*((r6).xxyx);r0.yz=nativeValue54.yz;
vec4 nativeValue55=((r0).yyzy)+((r0).yyzy);r0.yz=nativeValue55.yz;
vec4 nativeValue56=sourceSat(((r0).zzzz)+((r0).yyyy));r0.y=nativeValue56.y;
vec4 nativeValue57=fma((r0).yyyy,uintBitsToFloat(uvec4(0x3f2bb092u,0x3f0a47dcu,0x3dd91ddeu,0x00000000u)),uintBitsToFloat(uvec4(0x3ea89edcu,0x3c073366u,0x3b26655au,0x00000000u)));r6.xyz=nativeValue57.xyz;
vec4 nativeValue58=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000005u,0x00000005u,0x00000005u,0x00000005u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).xxxx));r0.x=nativeValue58.x;
uint nativeUavAddress59=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress59<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress59]=(r1).xyzw;
vec4 nativeValue60=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r1.xyzw=nativeValue60.xyzw;
uint nativeUavAddress61=(floatBitsToUint((r1).xxxx)).x;
if(nativeUavAddress61<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress61]=(r2).xyzw;
vec4 nativeValue62=(r3).xxxx;r6.w=nativeValue62.w;
uint nativeUavAddress63=(floatBitsToUint((r1).yyyy)).x;
if(nativeUavAddress63<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress63]=(r6).xyzw;
vec4 nativeValue64=(r3).yyyz;r5.xw=nativeValue64.xw;
uint nativeUavAddress65=(floatBitsToUint((r1).zzzz)).x;
if(nativeUavAddress65<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress65]=(r5).xyzw;
vec4 nativeValue66=(r3).wwww;r4.x=nativeValue66.x;
vec4 nativeValue67=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r4.w=nativeValue67.w;
uint nativeUavAddress68=(floatBitsToUint((r1).wwww)).x;
if(nativeUavAddress68<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress68]=(r4).xyzw;
}
return;
}

void main(){d2SourceCompute();}
