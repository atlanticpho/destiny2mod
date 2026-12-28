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
vec4 nativeValue5=uintBitsToFloat((floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx))<<(floatBitsToUint(uintBitsToFloat(uvec4(0x00000002u,0x00000002u,0x00000002u,0x00000002u)))&uvec4(31u)));r0.z=nativeValue5.z;
vec4 nativeValue6=uintBitsToFloat((floatBitsToUint((r0).zzzz))+(floatBitsToUint((r0).xyxx)));r0.xy=nativeValue6.xy;
vec4 nativeValue7=sourceLoad_t0(floatBitsToUint((r0).yyyy)).xyzw;r1.xyzw=nativeValue7.xyzw;
vec4 nativeValue8=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000000u)))));r2.xyz=nativeValue8.xyz;
vec4 nativeValue9=sourceLoad_t0(floatBitsToUint((r2).xxxx)).xyzw;r3.xyzw=nativeValue9.xyzw;
vec4 nativeValue10=sourceLoad_t0(floatBitsToUint((r2).yyyy)).xyzw;r4.xyzw=nativeValue10.xyzw;
vec4 nativeValue11=sourceLoad_t0(floatBitsToUint((r2).zzzz)).zwxy;r2.zw=nativeValue11.zw;
vec4 nativeValue12=sourceSat((r4).wwww);r0.y=nativeValue12.y;
vec4 nativeValue13=fma((r0).yyyy,uintBitsToFloat(uvec4(0x3daaaa7eu,0x41480004u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0xc1380004u,0x00000000u,0x00000000u)));r5.xy=nativeValue13.xy;
vec4 nativeValue14=uintBitsToFloat(uvec4(greaterThanEqual((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3f6d19ceu,0x3f800000u,0x00000000u))))*0xffffffffu);r6.xyz=nativeValue14.xyz;
vec4 nativeValue15=uintBitsToFloat((floatBitsToUint((r6).xyxz))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x3f800000u)))));r6.xyw=nativeValue15.xyw;
vec4 nativeValue16=((r6).ywwy)+((r6).xywx);r6.xyz=nativeValue16.xyz;
vec4 nativeValue17=((r6).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r6.xyz=nativeValue17.xyz;
vec4 nativeValue18=((r6).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r6.xyz=nativeValue18.xyz;
vec4 nativeValue19=fract((r6).xyzx);r6.xyz=nativeValue19.xyz;
vec4 nativeValue20=((r5).xxxy)*((r6).xxxy);r0.yw=nativeValue20.yw;
vec4 nativeValue21=((r0).yyyw)*(uintBitsToFloat(uvec4(0x00000000u,0x40000000u,0x00000000u,0x40000000u)));r0.yw=nativeValue21.yw;
vec4 nativeValue22=((r0).wwww)+((r0).yyyy);r0.y=nativeValue22.y;
vec4 nativeValue23=fma((r6).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r0).yyyy);r0.y=nativeValue23.y;
vec4 nativeValue24=sourceSat(fma((r6).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r0).yyyy));r0.y=nativeValue24.y;
vec4 nativeValue25=fma((r0).yyyy,uintBitsToFloat(uvec4(0x3c1374bcu,0x3c1374bcu,0x3c1374bcu,0x3c1374bcu)),uintBitsToFloat(uvec4(0x3a83126fu,0x3a83126fu,0x3a83126fu,0x3a83126fu)));r0.y=nativeValue25.y;
vec4 nativeValue26=sourceSat((r1).wwww);r0.w=nativeValue26.w;
vec4 nativeValue27=fma((r0).wwww,uintBitsToFloat(uvec4(0xc393d1ceu,0x3e473e25u,0x00000000u,0xc038290fu)),uintBitsToFloat(uvec4(0x42a899c5u,0x3f92cd6cu,0x00000000u,0x3fc49cedu)));r5.xyzw=nativeValue27.xyzw;
vec4 nativeValue28=((r0).wwww)*((r0).wwww);r6.x=nativeValue28.x;
vec4 nativeValue29=fma((r5).xyxx,(r6).xxxx,(r5).zwzz);r5.xy=nativeValue29.xy;
vec4 nativeValue30=uintBitsToFloat(uvec4(greaterThanEqual((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3e503687u,0x3f800000u))))*0xffffffffu);r6.yzw=nativeValue30.yzw;
vec4 nativeValue31=uintBitsToFloat((floatBitsToUint((r6).yyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r6.yzw=nativeValue31.yzw;
vec4 nativeValue32=((r6).zzzw)+((r6).yyyz);r5.zw=nativeValue32.zw;
vec4 nativeValue33=((r5).zzzw)+(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x358637bdu,0x358637bdu)));r5.zw=nativeValue33.zw;
vec4 nativeValue34=((r5).zzzw)*(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f000000u,0x3f000000u)));r5.zw=nativeValue34.zw;
vec4 nativeValue35=fract((r5).zzzw);r5.zw=nativeValue35.zw;
vec4 nativeValue36=((r5).xyxx)*((r5).zwzz);r5.xy=nativeValue36.xy;
vec4 nativeValue37=((r5).xyxx)+((r5).xyxx);r5.xy=nativeValue37.xy;
vec4 nativeValue38=sourceSat(((r5).yyyy)+((r5).xxxx));r5.x=nativeValue38.x;
vec4 nativeValue39=((r0).yyyy)*((r5).xxxx);r0.y=nativeValue39.y;
vec4 nativeValue40=sourceSat(fma((C_cb0[3]).xxxx,uintBitsToFloat(uvec4(0x3e12491bu,0x3e12491bu,0x3e12491bu,0x3e12491bu)),uintBitsToFloat(uvec4(0xbedb6da8u,0xbedb6da8u,0xbedb6da8u,0xbedb6da8u))));r5.x=nativeValue40.x;
vec4 nativeValue41=fma((r5).xxxx,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)),uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r5.x=nativeValue41.x;
vec4 nativeValue42=((r0).yyyy)*((r5).xxxx);r5.z=nativeValue42.z;
vec4 nativeValue43=sourceSat((C_cb0[3]).zzzz);r0.y=nativeValue43.y;
vec4 nativeValue44=fma((r0).yyyy,uintBitsToFloat(uvec4(0xbc3b05fbu,0x3f38d888u,0x41685c50u,0x444af560u)),uintBitsToFloat(uvec4(0x3f24638du,0xbea89f41u,0xc203c918u,0xc5115240u)));r7.xyzw=nativeValue44.xyzw;
vec4 nativeValue45=fma((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3edecf85u,0x41d0b750u,0x450aee00u)),uintBitsToFloat(uvec4(0x00000000u,0xbd8698bbu,0xc0d901c1u,0xc4312778u)));r8.xyzw=nativeValue45.xyzw;
vec4 nativeValue46=fma((r0).yyyy,uintBitsToFloat(uvec4(0x4184a74au,0x4184a74au,0x4184a74au,0x4184a74au)),uintBitsToFloat(uvec4(0xc1794e94u,0xc1794e94u,0xc1794e94u,0xc1794e94u)));r6.y=nativeValue46.y;
vec4 nativeValue47=((r0).yyyy)*((r0).yyyy);r6.z=nativeValue47.z;
vec4 nativeValue48=fma((r7).xyzw,(r6).zzzz,(r8).xyzw);r7.xyzw=nativeValue48.xyzw;
vec4 nativeValue49=uintBitsToFloat(uvec4(greaterThanEqual((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3ed55561u,0x3f400000u,0x3f749f51u))))*0xffffffffu);r8.xyzw=nativeValue49.xyzw;
vec4 nativeValue50=uintBitsToFloat((floatBitsToUint((r8).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r8.xyzw=nativeValue50.xyzw;
vec4 nativeValue51=uintBitsToFloat(uvec4(greaterThanEqual((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f7e93e2u,0x3f800000u))))*0xffffffffu);r6.zw=nativeValue51.zw;
vec4 nativeValue52=uintBitsToFloat((floatBitsToUint((r6).zwzz))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x00000000u)))));r9.xy=nativeValue52.xy;
vec4 nativeValue53=((r8).yzwy)+((r8).xyzx);r8.xyz=nativeValue53.xyz;
vec4 nativeValue54=((r8).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r8.xyz=nativeValue54.xyz;
vec4 nativeValue55=((r8).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r8.xyz=nativeValue55.xyz;
vec4 nativeValue56=fract((r8).xyzx);r8.xyz=nativeValue56.xyz;
vec4 nativeValue57=((r7).xyzx)*((r8).xyzx);r7.xyz=nativeValue57.xyz;
vec4 nativeValue58=((r9).yyyy)+((r9).xyxx);r8.xy=nativeValue58.xy;
vec4 nativeValue59=((r8).xyxx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x00000000u,0x00000000u)));r8.xy=nativeValue59.xy;
vec4 nativeValue60=((r8).xyxx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x00000000u,0x00000000u)));r8.xy=nativeValue60.xy;
vec4 nativeValue61=fract((r8).xyxx);r8.xy=nativeValue61.xy;
vec4 nativeValue62=((r6).yyyy)*((r8).xxxx);r0.y=nativeValue62.y;
vec4 nativeValue63=uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u));r6.y=nativeValue63.y;
vec4 nativeValue64=((r7).xyxx)*((r6).yyyy);r7.xy=nativeValue64.xy;
vec4 nativeValue65=((r0).yyyy)*(uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)));r0.y=nativeValue65.y;
vec4 nativeValue66=((r7).yyyy)+((r7).xxxx);r6.w=nativeValue66.w;
vec4 nativeValue67=fma((r6).yyyy,(r7).zzzz,(r6).wwww);r6.y=nativeValue67.y;
vec4 nativeValue68=fma((r7).wwww,(r8).wwww,(r6).yyyy);r6.y=nativeValue68.y;
vec4 nativeValue69=fma((r8).yyyy,uintBitsToFloat(uvec4(0x40800000u,0x40800000u,0x40800000u,0x40800000u)),(r0).yyyy);r0.y=nativeValue69.y;
vec4 nativeValue70=fma((r9).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r0).yyyy);r0.y=nativeValue70.y;
vec4 nativeValue71=sourceSat(mix((r6).yyyy,(r0).yyyy,notEqual(floatBitsToUint((r6).zzzz),uvec4(0u))));r0.y=nativeValue71.y;
vec4 nativeValue72=fma((r0).yyyy,uintBitsToFloat(uvec4(0x41a00000u,0x41a00000u,0x41a00000u,0x41a00000u)),uintBitsToFloat(uvec4(0x41200000u,0x41200000u,0x41200000u,0x41200000u)));r0.y=nativeValue72.y;
vec4 nativeValue73=fma((r0).wwww,uintBitsToFloat(uvec4(0xc41222dbu,0x402e7b29u,0xbea9ac9bu,0x3f537a92u)),uintBitsToFloat(uvec4(0x43065315u,0xc090b5b9u,0x00000000u,0x3f784684u)));r7.xyzw=nativeValue73.xyzw;
vec4 nativeValue74=fma((r7).xyxx,(r6).xxxx,(r7).zwzz);r6.xy=nativeValue74.xy;
vec4 nativeValue75=uintBitsToFloat(uvec4(greaterThanEqual((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x3e1d0353u,0x3f800000u,0x00000000u))))*0xffffffffu);r7.xyz=nativeValue75.xyz;
vec4 nativeValue76=uintBitsToFloat((floatBitsToUint((r7).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r7.xyz=nativeValue76.xyz;
vec4 nativeValue77=((r7).yyyz)+((r7).xxxy);r6.zw=nativeValue77.zw;
vec4 nativeValue78=((r6).zzzw)+(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x358637bdu,0x358637bdu)));r6.zw=nativeValue78.zw;
vec4 nativeValue79=((r6).zzzw)*(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f000000u,0x3f000000u)));r6.zw=nativeValue79.zw;
vec4 nativeValue80=fract((r6).zzzw);r6.zw=nativeValue80.zw;
vec4 nativeValue81=((r6).xyxx)*((r6).zwzz);r6.xy=nativeValue81.xy;
vec4 nativeValue82=((r6).xyxx)+((r6).xyxx);r6.xy=nativeValue82.xy;
vec4 nativeValue83=sourceSat(((r6).yyyy)+((r6).xxxx));r0.w=nativeValue83.w;
vec4 nativeValue84=((r0).wwww)*((r0).yyyy);r5.w=nativeValue84.w;
uint nativeUavAddress85=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress85<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress85]=(r1).xyzw;
vec4 nativeValue86=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000001u,0x00000002u,0x00000003u)))));r0.yzw=nativeValue86.yzw;
uint nativeUavAddress87=(floatBitsToUint((r0).yyyy)).x;
if(nativeUavAddress87<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress87]=(r3).xyzw;
vec4 nativeValue88=(r4).xyxx;r5.xy=nativeValue88.xy;
uint nativeUavAddress89=(floatBitsToUint((r0).zzzz)).x;
if(nativeUavAddress89<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress89]=(r5).xyzw;
vec4 nativeValue90=(r4).zwzz;r2.xy=nativeValue90.xy;
uint nativeUavAddress91=(floatBitsToUint((r0).wwww)).x;
if(nativeUavAddress91<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress91]=(r2).xyzw;
}
return;
}

void main(){d2SourceCompute();}
