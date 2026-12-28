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
vec4 r0,r1,r2,r3,r4,r5,r6;
vec4 nativeValue0=(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)))+((C_cb0[88]).xxxx);r0.x=nativeValue0.x;
vec4 nativeValue1=uintBitsToFloat(sourceFtou((r0).xxxx));r0.x=nativeValue1.x;
vec4 nativeValue2=uintBitsToFloat(uvec4(lessThan(floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx),floatBitsToUint((r0).xxxx)))*0xffffffffu);r0.x=nativeValue2.x;
if(floatBitsToUint((r0).xxxx).x!=0u){
vec4 nativeValue3=uintBitsToFloat(sourceFtou((C_cb0[90]).xxxx));r0.x=nativeValue3.x;
vec4 nativeValue4=uintBitsToFloat(sourceFtou((C_cb0[89]).xxxx));r0.y=nativeValue4.y;
vec4 nativeValue5=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000003u,0x00000003u,0x00000003u,0x00000003u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).yyyy));r0.y=nativeValue5.y;
vec4 nativeValue6=sourceLoad_t0(floatBitsToUint((r0).yyyy)).xyzw;r1.xyzw=nativeValue6.xyzw;
vec4 nativeValue7=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000001u,0x00000002u,0x00000000u)))));r0.yz=nativeValue7.yz;
vec4 nativeValue8=sourceLoad_t0(floatBitsToUint((r0).yyyy)).xyzw;r2.xyzw=nativeValue8.xyzw;
vec4 nativeValue9=sourceLoad_t0(floatBitsToUint((r0).zzzz)).wxyz;r3.xyzw=nativeValue9.xyzw;
vec4 nativeValue10=sourceSat((r1).wwww);r0.y=nativeValue10.y;
vec4 nativeValue11=fma((r0).yyyy,uintBitsToFloat(uvec4(0xc1abbcfdu,0xc0108362u,0x00000000u,0x3f05c886u)),uintBitsToFloat(uvec4(0x41699062u,0x3f758559u,0x00000000u,0x3f46bfa9u)));r4.xyzw=nativeValue11.xyzw;
vec4 nativeValue12=((r0).yyyy)*((r0).yyyy);r0.z=nativeValue12.z;
vec4 nativeValue13=fma((r4).xyxx,(r0).zzzz,(r4).zwzz);r4.xy=nativeValue13.xy;
vec4 nativeValue14=uintBitsToFloat(uvec4(greaterThanEqual((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3ee81b43u,0x3f800000u,0x00000000u))))*0xffffffffu);r5.xyz=nativeValue14.xyz;
vec4 nativeValue15=uintBitsToFloat((floatBitsToUint((r5).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r5.xyz=nativeValue15.xyz;
vec4 nativeValue16=((r5).yyyz)+((r5).xxxy);r4.zw=nativeValue16.zw;
vec4 nativeValue17=((r4).zzzw)+(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x358637bdu,0x358637bdu)));r4.zw=nativeValue17.zw;
vec4 nativeValue18=((r4).zzzw)*(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f000000u,0x3f000000u)));r4.zw=nativeValue18.zw;
vec4 nativeValue19=fract((r4).zzzw);r4.zw=nativeValue19.zw;
vec4 nativeValue20=((r4).xyxx)*((r4).zwzz);r4.xy=nativeValue20.xy;
vec4 nativeValue21=((r4).xyxx)+((r4).xyxx);r4.xy=nativeValue21.xy;
vec4 nativeValue22=sourceSat(((r4).yyyy)+((r4).xxxx));r0.w=nativeValue22.w;
vec4 nativeValue23=fma((r0).wwww,uintBitsToFloat(uvec4(0x3f666666u,0x3f666666u,0x3f666666u,0x3f666666u)),uintBitsToFloat(uvec4(0x3dcccccdu,0x3dcccccdu,0x3dcccccdu,0x3dcccccdu)));r0.w=nativeValue23.w;
vec4 nativeValue24=((r0).wwww)*(uintBitsToFloat(uvec4(0x3ccccccdu,0x3ccccccdu,0x3ccccccdu,0x3ccccccdu)));r0.w=nativeValue24.w;
vec4 nativeValue25=sourceSat(fma((C_cb0[2]).yyyy,uintBitsToFloat(uvec4(0x3e4ccccdu,0x3e4ccccdu,0x3e4ccccdu,0x3e4ccccdu)),uintBitsToFloat(uvec4(0xbf19999au,0xbf19999au,0xbf19999au,0xbf19999au))));r4.x=nativeValue25.x;
vec4 nativeValue26=fma((r4).xxxx,uintBitsToFloat(uvec4(0x3f666666u,0x3f666666u,0x3f666666u,0x3f666666u)),uintBitsToFloat(uvec4(0x3dcccccdu,0x3dcccccdu,0x3dcccccdu,0x3dcccccdu)));r4.x=nativeValue26.x;
vec4 nativeValue27=((r0).wwww)*((r4).xxxx);r4.y=nativeValue27.y;
vec4 nativeValue28=fma((r0).yyyy,uintBitsToFloat(uvec4(0xc19f50b4u,0x41582499u,0xbea9ac9bu,0x419963abu)),uintBitsToFloat(uvec4(0x416996c4u,0xc1eef5b5u,0x00000000u,0xc034021du)));r5.xyzw=nativeValue28.xyzw;
vec4 nativeValue29=fma((r5).xyxx,(r0).zzzz,(r5).zwzz);r5.xy=nativeValue29.xy;
vec4 nativeValue30=uintBitsToFloat(uvec4(greaterThanEqual((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3efae148u,0x3f800000u,0x00000000u))))*0xffffffffu);r6.xyz=nativeValue30.xyz;
vec4 nativeValue31=uintBitsToFloat((floatBitsToUint((r6).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r6.xyz=nativeValue31.xyz;
vec4 nativeValue32=((r6).yyyz)+((r6).xxxy);r5.zw=nativeValue32.zw;
vec4 nativeValue33=((r5).zzzw)+(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x358637bdu,0x358637bdu)));r5.zw=nativeValue33.zw;
vec4 nativeValue34=((r5).zzzw)*(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f000000u,0x3f000000u)));r5.zw=nativeValue34.zw;
vec4 nativeValue35=fract((r5).zzzw);r5.zw=nativeValue35.zw;
vec4 nativeValue36=((r5).xyxx)*((r5).zwzz);r5.xy=nativeValue36.xy;
vec4 nativeValue37=((r5).xyxx)+((r5).xyxx);r5.xy=nativeValue37.xy;
vec4 nativeValue38=sourceSat(((r5).yyyy)+((r5).xxxx));r0.w=nativeValue38.w;
vec4 nativeValue39=((r0).wwww)*(uintBitsToFloat(uvec4(0x42c80000u,0x42c80000u,0x42c80000u,0x42c80000u)));r0.w=nativeValue39.w;
vec4 nativeValue40=sourceSat((r3).xxxx);r5.x=nativeValue40.x;
vec4 nativeValue41=fma((r5).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x3e16f976u,0x40f1745cu,0x3f000000u)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0xc0b8a78fu,0x3f000000u)));r5.yzw=nativeValue41.yzw;
vec4 nativeValue42=uintBitsToFloat(uvec4(greaterThanEqual((r5).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x3f47ae14u,0x3f63d70au,0x3f800000u))))*0xffffffffu);r6.xyzw=nativeValue42.xyzw;
vec4 nativeValue43=uintBitsToFloat((floatBitsToUint((r6).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r6.xyzw=nativeValue43.xyzw;
vec4 nativeValue44=((r6).yzwy)+((r6).xyzx);r6.xyz=nativeValue44.xyz;
vec4 nativeValue45=((r6).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r6.xyz=nativeValue45.xyz;
vec4 nativeValue46=((r6).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r6.xyz=nativeValue46.xyz;
vec4 nativeValue47=fract((r6).xyzx);r6.xyz=nativeValue47.xyz;
vec4 nativeValue48=((r5).yyzw)*((r6).xxyz);r5.yzw=nativeValue48.yzw;
vec4 nativeValue49=((r5).yyzy)*(uintBitsToFloat(uvec4(0x00000000u,0x40000000u,0x40000000u,0x00000000u)));r5.yz=nativeValue49.yz;
vec4 nativeValue50=((r5).zzzz)+((r5).yyyy);r5.y=nativeValue50.y;
vec4 nativeValue51=fma((r5).wwww,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r5).yyyy);r5.y=nativeValue51.y;
vec4 nativeValue52=sourceSat(fma((r6).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r5).yyyy));r5.y=nativeValue52.y;
vec4 nativeValue53=fma((r5).yyyy,uintBitsToFloat(uvec4(0x40800000u,0x40800000u,0x40800000u,0x40800000u)),uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r5.y=nativeValue53.y;
vec4 nativeValue54=((r0).wwww)*((r5).yyyy);r4.z=nativeValue54.z;
vec4 nativeValue55=fma((r5).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x3ea1af19u,0x3fb5ad6du,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0xbed6b5b3u,0x00000000u)));r5.yz=nativeValue55.yz;
vec4 nativeValue56=uintBitsToFloat(uvec4(greaterThanEqual((r5).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x3ec28f5cu,0x3f800000u,0x00000000u))))*0xffffffffu);r6.xyz=nativeValue56.xyz;
vec4 nativeValue57=uintBitsToFloat((floatBitsToUint((r6).xyxz))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x3f800000u)))));r6.xyw=nativeValue57.xyw;
vec4 nativeValue58=((r6).ywwy)+((r6).xywx);r6.xyz=nativeValue58.xyz;
vec4 nativeValue59=((r6).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r6.xyz=nativeValue59.xyz;
vec4 nativeValue60=((r6).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r6.xyz=nativeValue60.xyz;
vec4 nativeValue61=fract((r6).xyzx);r6.xyz=nativeValue61.xyz;
vec4 nativeValue62=((r5).yzyy)*((r6).xyxx);r5.xy=nativeValue62.xy;
vec4 nativeValue63=((r5).xyxx)*(uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x00000000u,0x00000000u)));r5.xy=nativeValue63.xy;
vec4 nativeValue64=((r5).yyyy)+((r5).xxxx);r0.w=nativeValue64.w;
vec4 nativeValue65=fma((r6).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r0).wwww);r0.w=nativeValue65.w;
vec4 nativeValue66=sourceSat(fma((r6).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r0).wwww));r0.w=nativeValue66.w;
vec4 nativeValue67=((r0).wwww)*(uintBitsToFloat(uvec4(0x3ea58c8eu,0x3e6061c6u,0x3d7f2f54u,0x00000000u)));r5.xyz=nativeValue67.xyz;
vec4 nativeValue68=fma((r0).yyyy,uintBitsToFloat(uvec4(0xc1b79fadu,0x4139823du,0x00000000u,0x4176ba04u)),uintBitsToFloat(uvec4(0x41743836u,0xc1c8d02du,0x00000000u,0xbff4df1eu)));r6.xyzw=nativeValue68.xyzw;
vec4 nativeValue69=fma((r6).xxxy,(r0).zzzz,(r6).zzzw);r0.zw=nativeValue69.zw;
vec4 nativeValue70=uintBitsToFloat(uvec4(greaterThanEqual((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3ee2fc8bu,0x3f800000u,0x00000000u))))*0xffffffffu);r6.xyz=nativeValue70.xyz;
vec4 nativeValue71=uintBitsToFloat((floatBitsToUint((r6).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r6.xyz=nativeValue71.xyz;
vec4 nativeValue72=((r6).yzyy)+((r6).xyxx);r6.xy=nativeValue72.xy;
vec4 nativeValue73=((r6).xyxx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x00000000u,0x00000000u)));r6.xy=nativeValue73.xy;
vec4 nativeValue74=((r6).xyxx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x00000000u,0x00000000u)));r6.xy=nativeValue74.xy;
vec4 nativeValue75=fract((r6).xyxx);r6.xy=nativeValue75.xy;
vec4 nativeValue76=((r0).zzwz)*((r6).xxyx);r0.yz=nativeValue76.yz;
vec4 nativeValue77=((r0).yyzy)+((r0).yyzy);r0.yz=nativeValue77.yz;
vec4 nativeValue78=sourceSat(((r0).zzzz)+((r0).yyyy));r0.y=nativeValue78.y;
vec4 nativeValue79=fma((r0).yyyy,(r5).xyzx,uintBitsToFloat(uvec4(0x3f2d39b9u,0x3d8bea4fu,0x3c432ebeu,0x00000000u)));r5.xyz=nativeValue79.xyz;
vec4 nativeValue80=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000005u,0x00000005u,0x00000005u,0x00000005u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).xxxx));r0.x=nativeValue80.x;
uint nativeUavAddress81=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress81<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress81]=(r1).xyzw;
vec4 nativeValue82=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r1.xyzw=nativeValue82.xyzw;
uint nativeUavAddress83=(floatBitsToUint((r1).xxxx)).x;
if(nativeUavAddress83<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress83]=(r2).xyzw;
vec4 nativeValue84=(r3).yyyy;r5.w=nativeValue84.w;
uint nativeUavAddress85=(floatBitsToUint((r1).yyyy)).x;
if(nativeUavAddress85<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress85]=(r5).xyzw;
vec4 nativeValue86=(r3).zzzw;r4.xw=nativeValue86.xw;
uint nativeUavAddress87=(floatBitsToUint((r1).zzzz)).x;
if(nativeUavAddress87<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress87]=(r4).xyzw;
vec4 nativeValue88=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r3.yzw=nativeValue88.yzw;
uint nativeUavAddress89=(floatBitsToUint((r1).wwww)).x;
if(nativeUavAddress89<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress89]=(r3).xyzw;
}
return;
}

void main(){d2SourceCompute();}
