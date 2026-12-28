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
vec4 nativeValue5=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000006u,0x00000006u,0x00000006u,0x00000006u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).yyyy));r0.y=nativeValue5.y;
vec4 nativeValue6=sourceLoad_t0(floatBitsToUint((r0).yyyy)).xyzw;r1.xyzw=nativeValue6.xyzw;
vec4 nativeValue7=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r2.xyzw=nativeValue7.xyzw;
vec4 nativeValue8=sourceLoad_t0(floatBitsToUint((r2).xxxx)).xyzw;r3.xyzw=nativeValue8.xyzw;
vec4 nativeValue9=sourceLoad_t0(floatBitsToUint((r2).yyyy)).xyzw;r4.xyzw=nativeValue9.xyzw;
vec4 nativeValue10=sourceLoad_t0(floatBitsToUint((r2).zzzz)).wxyz;r5.xyzw=nativeValue10.xyzw;
vec4 nativeValue11=sourceLoad_t0(floatBitsToUint((r2).wwww)).xyzw;r2.xyzw=nativeValue11.xyzw;
vec4 nativeValue12=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000005u,0x00000005u,0x00000005u,0x00000005u)))));r0.y=nativeValue12.y;
vec4 nativeValue13=sourceLoad_t0(floatBitsToUint((r0).yyyy)).yxzw;r6.y=nativeValue13.y;
vec4 nativeValue14=sourceSat((r5).xxxx);r0.y=nativeValue14.y;
vec4 nativeValue15=((r0).yyyy)*(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x40800000u,0x40800000u)));r7.zw=nativeValue15.zw;
vec4 nativeValue16=sourceSat((r2).xxxx);r0.y=nativeValue16.y;
vec4 nativeValue17=fma((r0).yyyy,uintBitsToFloat(uvec4(0x41dfb434u,0xbe19dd7fu,0xc0497b42u,0xbf57a094u)),uintBitsToFloat(uvec4(0xc0ea72d0u,0x3f258362u,0x3f800000u,0x3eb12924u)));r8.xyzw=nativeValue17.xyzw;
vec4 nativeValue18=((r0).yyyy)*((r0).yyyy);r0.z=nativeValue18.z;
vec4 nativeValue19=fma((r8).xxxy,(r0).zzzz,(r8).zzzw);r0.zw=nativeValue19.zw;
vec4 nativeValue20=uintBitsToFloat(uvec4(greaterThanEqual((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3e91eb85u,0x3f800000u,0x00000000u))))*0xffffffffu);r8.xyz=nativeValue20.xyz;
vec4 nativeValue21=uintBitsToFloat((floatBitsToUint((r8).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r8.xyz=nativeValue21.xyz;
vec4 nativeValue22=((r8).yzyy)+((r8).xyxx);r8.xy=nativeValue22.xy;
vec4 nativeValue23=((r8).xyxx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x00000000u,0x00000000u)));r8.xy=nativeValue23.xy;
vec4 nativeValue24=((r8).xyxx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x00000000u,0x00000000u)));r8.xy=nativeValue24.xy;
vec4 nativeValue25=fract((r8).xyxx);r8.xy=nativeValue25.xy;
vec4 nativeValue26=((r0).zzzw)*((r8).xxxy);r0.zw=nativeValue26.zw;
vec4 nativeValue27=((r0).zzzw)+((r0).zzzw);r0.zw=nativeValue27.zw;
vec4 nativeValue28=sourceSat(((r0).wwww)+((r0).zzzz));r0.z=nativeValue28.z;
vec4 nativeValue29=fma((r0).zzzz,uintBitsToFloat(uvec4(0x3d3020c5u,0x3d3020c5u,0x3d3020c5u,0x3d3020c5u)),uintBitsToFloat(uvec4(0x3be56042u,0x3be56042u,0x3be56042u,0x3be56042u)));r0.z=nativeValue29.z;
vec4 nativeValue30=sourceSat((r4).zzzz);r0.w=nativeValue30.w;
vec4 nativeValue31=fma((r0).wwww,uintBitsToFloat(uvec4(0xbfe042e1u,0x44c263b3u,0x00000000u,0x45856f91u)),uintBitsToFloat(uvec4(0x3fb41e8au,0xc58baebau,0x3f800000u,0xc4a9670cu)));r8.xyzw=nativeValue31.xyzw;
vec4 nativeValue32=((r0).wwww)*((r0).wwww);r9.x=nativeValue32.x;
vec4 nativeValue33=fma((r8).xyxx,(r9).xxxx,(r8).zwzz);r8.xy=nativeValue33.xy;
vec4 nativeValue34=uintBitsToFloat(uvec4(greaterThanEqual((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f68f5c3u,0x3f800000u))))*0xffffffffu);r9.yzw=nativeValue34.yzw;
vec4 nativeValue35=uintBitsToFloat((floatBitsToUint((r9).yyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r9.yzw=nativeValue35.yzw;
vec4 nativeValue36=((r9).zzzw)+((r9).yyyz);r8.zw=nativeValue36.zw;
vec4 nativeValue37=((r8).zzzw)+(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x358637bdu,0x358637bdu)));r8.zw=nativeValue37.zw;
vec4 nativeValue38=((r8).zzzw)*(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f000000u,0x3f000000u)));r8.zw=nativeValue38.zw;
vec4 nativeValue39=fract((r8).zzzw);r8.zw=nativeValue39.zw;
vec4 nativeValue40=((r8).xyxx)*((r8).zwzz);r8.xy=nativeValue40.xy;
vec4 nativeValue41=((r8).xyxx)+((r8).xyxx);r8.xy=nativeValue41.xy;
vec4 nativeValue42=sourceSat(((r8).yyyy)+((r8).xxxx));r8.x=nativeValue42.x;
vec4 nativeValue43=fma((r8).xxxx,uintBitsToFloat(uvec4(0x3f733333u,0x3f733333u,0x3f733333u,0x3f733333u)),uintBitsToFloat(uvec4(0x3d4ccccdu,0x3d4ccccdu,0x3d4ccccdu,0x3d4ccccdu)));r8.x=nativeValue43.x;
vec4 nativeValue44=((r0).zzzz)*((r8).xxxx);r0.z=nativeValue44.z;
vec4 nativeValue45=sourceSat(fma((r4).yyyy,uintBitsToFloat(uvec4(0x3e088872u,0x3e088872u,0x3e088872u,0x3e088872u)),uintBitsToFloat(uvec4(0xbd8888b5u,0xbd8888b5u,0xbd8888b5u,0xbd8888b5u))));r8.x=nativeValue45.x;
vec4 nativeValue46=fma((r8).xxxx,uintBitsToFloat(uvec4(0x3f4ccccdu,0x3f4ccccdu,0x3f4ccccdu,0x3f4ccccdu)),uintBitsToFloat(uvec4(0x3e4ccccdu,0x3e4ccccdu,0x3e4ccccdu,0x3e4ccccdu)));r8.x=nativeValue46.x;
vec4 nativeValue47=((r0).zzzz)*((r8).xxxx);r8.x=nativeValue47.x;
vec4 nativeValue48=fma((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0xbfed61bbu,0xbf2d054bu,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0x3f800000u,0x3f2d054bu,0x00000000u)));r9.yz=nativeValue48.yz;
vec4 nativeValue49=uintBitsToFloat(uvec4(greaterThanEqual((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3e8ccccdu,0x3f800000u,0x00000000u))))*0xffffffffu);r10.xyz=nativeValue49.xyz;
vec4 nativeValue50=uintBitsToFloat((floatBitsToUint((r10).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r10.xyz=nativeValue50.xyz;
vec4 nativeValue51=((r10).yyzy)+((r10).xxyx);r0.yz=nativeValue51.yz;
vec4 nativeValue52=((r0).yyzy)+(uintBitsToFloat(uvec4(0x00000000u,0x358637bdu,0x358637bdu,0x00000000u)));r0.yz=nativeValue52.yz;
vec4 nativeValue53=((r0).yyzy)*(uintBitsToFloat(uvec4(0x00000000u,0x3f000000u,0x3f000000u,0x00000000u)));r0.yz=nativeValue53.yz;
vec4 nativeValue54=fract((r0).yyzy);r0.yz=nativeValue54.yz;
vec4 nativeValue55=((r9).yyzy)*((r0).yyzy);r0.yz=nativeValue55.yz;
vec4 nativeValue56=((r0).yyzy)+((r0).yyzy);r0.yz=nativeValue56.yz;
vec4 nativeValue57=sourceSat(((r0).zzzz)+((r0).yyyy));r0.y=nativeValue57.y;
vec4 nativeValue58=fma((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x459accf2u,0xbe8c4e0eu,0xbea7327bu)),uintBitsToFloat(uvec4(0x00000000u,0xc40354c7u,0x3f993fd9u,0x3f373c1du)));r9.yzw=nativeValue58.yzw;
vec4 nativeValue59=fma((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0xbf640f77u,0xbefb8ed2u,0x00000000u)),uintBitsToFloat(uvec4(0x3f800000u,0x3e39f234u,0x3dd1244au,0x00000000u)));r10.xyz=nativeValue59.xyz;
vec4 nativeValue60=fma((r9).yzwy,(r9).xxxx,(r10).xyzx);r9.xyz=nativeValue60.xyz;
vec4 nativeValue61=uintBitsToFloat(uvec4(greaterThanEqual((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x3d8f5c29u,0x3ec7ae14u,0x3f800000u))))*0xffffffffu);r10.xyzw=nativeValue61.xyzw;
vec4 nativeValue62=uintBitsToFloat((floatBitsToUint((r10).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r10.xyzw=nativeValue62.xyzw;
vec4 nativeValue63=((r10).yzwy)+((r10).xyzx);r10.xyz=nativeValue63.xyz;
vec4 nativeValue64=((r10).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r10.xyz=nativeValue64.xyz;
vec4 nativeValue65=((r10).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r10.xyz=nativeValue65.xyz;
vec4 nativeValue66=fract((r10).xyzx);r10.xyz=nativeValue66.xyz;
vec4 nativeValue67=((r9).xyzx)*((r10).xyzx);r9.xyz=nativeValue67.xyz;
vec4 nativeValue68=((r9).xxxy)+((r9).xxxy);r0.zw=nativeValue68.zw;
vec4 nativeValue69=((r0).wwww)+((r0).zzzz);r0.z=nativeValue69.z;
vec4 nativeValue70=sourceSat(fma((r9).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r0).zzzz));r0.z=nativeValue70.z;
vec4 nativeValue71=fma((r0).yyyy,uintBitsToFloat(uvec4(0xc3f78000u,0xc3f78000u,0xc3f78000u,0xc3f78000u)),uintBitsToFloat(uvec4(0x43f98000u,0x43f98000u,0x43f98000u,0x43f98000u)));r0.y=nativeValue71.y;
vec4 nativeValue72=fma((r0).zzzz,(r0).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue72.y;
vec4 nativeValue73=sourceSat(((r1).wwww)*(uintBitsToFloat(uvec4(0x40a00000u,0x40a00000u,0x40a00000u,0x40a00000u))));r0.z=nativeValue73.z;
vec4 nativeValue74=(-((r0).zzzz))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.z=nativeValue74.z;
vec4 nativeValue75=fma((r0).zzzz,uintBitsToFloat(uvec4(0x40800000u,0x40800000u,0x40800000u,0x40800000u)),uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.z=nativeValue75.z;
vec4 nativeValue76=((r0).zzzz)*((r0).yyyy);r8.y=nativeValue76.y;
vec4 nativeValue77=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000007u,0x00000007u,0x00000007u,0x00000007u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).xxxx));r0.x=nativeValue77.x;
uint nativeUavAddress78=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress78<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress78]=(r1).xyzw;
vec4 nativeValue79=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r1.xyzw=nativeValue79.xyzw;
uint nativeUavAddress80=(floatBitsToUint((r1).xxxx)).x;
if(nativeUavAddress80<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress80]=(r3).xyzw;
uint nativeUavAddress81=(floatBitsToUint((r1).yyyy)).x;
if(nativeUavAddress81<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress81]=(r4).xyzw;
vec4 nativeValue82=(r5).yzyy;r7.xy=nativeValue82.xy;
uint nativeUavAddress83=(floatBitsToUint((r1).zzzz)).x;
if(nativeUavAddress83<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress83]=(r7).xyzw;
vec4 nativeValue84=(r5).wwww;r8.z=nativeValue84.z;
vec4 nativeValue85=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r8.w=nativeValue85.w;
uint nativeUavAddress86=(floatBitsToUint((r1).wwww)).x;
if(nativeUavAddress86<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress86]=(r8).xyzw;
vec4 nativeValue87=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000005u,0x00000006u,0x00000000u)))));r0.yz=nativeValue87.yz;
vec4 nativeValue88=(r2).xxyz;r5.yzw=nativeValue88.yzw;
uint nativeUavAddress89=(floatBitsToUint((r0).yyyy)).x;
if(nativeUavAddress89<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress89]=(r5).xyzw;
vec4 nativeValue90=(r2).wwww;r6.x=nativeValue90.x;
vec4 nativeValue91=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r6.zw=nativeValue91.zw;
uint nativeUavAddress92=(floatBitsToUint((r0).zzzz)).x;
if(nativeUavAddress92<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress92]=(r6).xyzw;
}
return;
}

void main(){d2SourceCompute();}
