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
vec4 nativeValue11=sourceLoad_t0(floatBitsToUint((r0).wwww)).xyzw;r4.xy=nativeValue11.xy;
vec4 nativeValue12=sourceSat((r1).wwww);r0.y=nativeValue12.y;
vec4 nativeValue13=((r0).yyyy)*(uintBitsToFloat(uvec4(0x40892492u,0x40892492u,0x40892492u,0x40892492u)));r0.z=nativeValue13.z;
vec4 nativeValue14=uintBitsToFloat(uvec4(greaterThanEqual((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3e6eeed9u,0x3f800000u,0x00000000u))))*0xffffffffu);r5.xyz=nativeValue14.xyz;
vec4 nativeValue15=uintBitsToFloat((floatBitsToUint((r5).xyxz))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x3f800000u)))));r5.xyw=nativeValue15.xyw;
vec4 nativeValue16=((r5).ywwy)+((r5).xywx);r5.xyz=nativeValue16.xyz;
vec4 nativeValue17=((r5).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r5.xyz=nativeValue17.xyz;
vec4 nativeValue18=((r5).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r5.xyz=nativeValue18.xyz;
vec4 nativeValue19=fract((r5).xyzx);r5.xyz=nativeValue19.xyz;
vec4 nativeValue20=((r0).zzzz)*((r5).xxxx);r5.x=nativeValue20.x;
vec4 nativeValue21=((r5).xxyx)*(uintBitsToFloat(uvec4(0x00000000u,0x40000000u,0x40000000u,0x00000000u)));r0.yz=nativeValue21.yz;
vec4 nativeValue22=((r0).zzzz)+((r0).yyyy);r0.y=nativeValue22.y;
vec4 nativeValue23=fma((r5).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r0).yyyy);r0.y=nativeValue23.y;
vec4 nativeValue24=fma((r5).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r0).yyyy);r0.y=nativeValue24.y;
vec4 nativeValue25=sourceMin((r0).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue25.y;
vec4 nativeValue26=fma((r0).yyyy,uintBitsToFloat(uvec4(0x3eb33333u,0x3e7fffffu,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x3dcccccdu,0x3e4ccccdu,0x3f800000u,0x00000000u)));r5.xyz=nativeValue26.xyz;
vec4 nativeValue27=sourceSat((r4).xxyx);r0.yz=nativeValue27.yz;
vec4 nativeValue28=fma((r0).yyyy,uintBitsToFloat(uvec4(0x4111a2b2u,0x410acf12u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0xc026af36u,0xc1bdf010u,0x00000000u,0x00000000u)));r6.xyz=nativeValue28.xyz;
vec4 nativeValue29=fma((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x41aba986u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0xc0ac83f9u,0x3f800000u,0x00000000u)));r7.xyz=nativeValue29.xyz;
vec4 nativeValue30=((r0).yyyy)*((r0).yyyy);r0.w=nativeValue30.w;
vec4 nativeValue31=fma((r6).xyzx,(r0).wwww,(r7).xyzx);r6.xyz=nativeValue31.xyz;
vec4 nativeValue32=uintBitsToFloat(uvec4(greaterThanEqual((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3f000000u,0x3f800000u,0x00000000u))))*0xffffffffu);r7.xyz=nativeValue32.xyz;
vec4 nativeValue33=uintBitsToFloat((floatBitsToUint((r7).xyxz))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x3f800000u)))));r7.xyw=nativeValue33.xyw;
vec4 nativeValue34=((r7).ywwy)+((r7).xywx);r7.xyz=nativeValue34.xyz;
vec4 nativeValue35=((r7).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r7.xyz=nativeValue35.xyz;
vec4 nativeValue36=((r7).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r7.xyz=nativeValue36.xyz;
vec4 nativeValue37=fract((r7).xyzx);r7.xyz=nativeValue37.xyz;
vec4 nativeValue38=((r7).xyxx)+((r7).xyxx);r8.xy=nativeValue38.xy;
vec4 nativeValue39=uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u));r6.w=nativeValue39.w;
vec4 nativeValue40=((r7).xyzx)*(uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x3f800000u,0x00000000u)));r7.xyz=nativeValue40.xyz;
vec4 nativeValue41=((r6).xyxx)*((r7).xyxx);r6.xy=nativeValue41.xy;
vec4 nativeValue42=((r6).yyyy)+((r6).xxxx);r6.x=nativeValue42.x;
vec4 nativeValue43=fma((r6).wwww,(r7).zzzz,(r6).xxxx);r6.x=nativeValue43.x;
vec4 nativeValue44=sourceSat(fma((r6).zzzz,(r7).wwww,(r6).xxxx));r6.x=nativeValue44.x;
vec4 nativeValue45=fma((r6).xxxx,uintBitsToFloat(uvec4(0x3cf5c28fu,0x3cf5c28fu,0x3cf5c28fu,0x3cf5c28fu)),uintBitsToFloat(uvec4(0x3c23d70au,0x3c23d70au,0x3c23d70au,0x3c23d70au)));r6.x=nativeValue45.x;
vec4 nativeValue46=sourceSat(fma((C_cb0[3]).yyyy,uintBitsToFloat(uvec4(0x3e12491bu,0x3e12491bu,0x3e12491bu,0x3e12491bu)),uintBitsToFloat(uvec4(0xbe12491bu,0xbe12491bu,0xbe12491bu,0xbe12491bu))));r6.y=nativeValue46.y;
vec4 nativeValue47=fma((r6).yyyy,uintBitsToFloat(uvec4(0x3fa2067du,0x3fa2067du,0x3fa2067du,0x3fa2067du)),uintBitsToFloat(uvec4(0xbe8819f4u,0xbe8819f4u,0xbe8819f4u,0xbe8819f4u)));r6.z=nativeValue47.z;
vec4 nativeValue48=uintBitsToFloat(uvec4(greaterThanEqual((r6).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3e570a3du,0x00000000u,0x3f800000u))))*0xffffffffu);r6.yw=nativeValue48.yw;
vec4 nativeValue49=uintBitsToFloat((floatBitsToUint((r6).yyyw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x3f800000u,0x00000000u,0x3f800000u)))));r6.yw=nativeValue49.yw;
vec4 nativeValue50=((r6).wwww)+((r6).ywyy);r7.xy=nativeValue50.xy;
vec4 nativeValue51=((r7).xyxx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x00000000u,0x00000000u)));r7.xy=nativeValue51.xy;
vec4 nativeValue52=((r7).xyxx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x00000000u,0x00000000u)));r7.xy=nativeValue52.xy;
vec4 nativeValue53=fract((r7).xxyx);r7.yz=nativeValue53.yz;
vec4 nativeValue54=((r6).zzzz)*((r7).yyyy);r7.x=nativeValue54.x;
vec4 nativeValue55=((r7).xxzx)*(uintBitsToFloat(uvec4(0x00000000u,0x40000000u,0x40000000u,0x00000000u)));r6.yz=nativeValue55.yz;
vec4 nativeValue56=((r6).zzzz)+((r6).yyyy);r6.y=nativeValue56.y;
vec4 nativeValue57=sourceSat(fma((r6).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r6).yyyy));r6.y=nativeValue57.y;
vec4 nativeValue58=fma((r6).yyyy,uintBitsToFloat(uvec4(0x3f7d70a4u,0x3f7d70a4u,0x3f7d70a4u,0x3f7d70a4u)),uintBitsToFloat(uvec4(0x3c23d70au,0x3c23d70au,0x3c23d70au,0x3c23d70au)));r6.y=nativeValue58.y;
vec4 nativeValue59=((r6).yyyy)*((r6).xxxx);r6.x=nativeValue59.x;
vec4 nativeValue60=sourceSat((r2).wwww);r6.y=nativeValue60.y;
vec4 nativeValue61=fma((r6).yyyy,uintBitsToFloat(uvec4(0xc045f02cu,0xc045f02cu,0xc045f02cu,0xc045f02cu)),uintBitsToFloat(uvec4(0x4045f02cu,0x4045f02cu,0x4045f02cu,0x4045f02cu)));r6.z=nativeValue61.z;
vec4 nativeValue62=uintBitsToFloat(uvec4(greaterThanEqual((r6).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3f2d3a0cu,0x3f800000u,0x00000000u))))*0xffffffffu);r7.xyz=nativeValue62.xyz;
vec4 nativeValue63=uintBitsToFloat((floatBitsToUint((r7).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r7.xyz=nativeValue63.xyz;
vec4 nativeValue64=((r7).yyyz)+((r7).xxxy);r6.yw=nativeValue64.yw;
vec4 nativeValue65=((r6).yyyw)+(uintBitsToFloat(uvec4(0x00000000u,0x358637bdu,0x00000000u,0x358637bdu)));r6.yw=nativeValue65.yw;
vec4 nativeValue66=((r6).yyyw)*(uintBitsToFloat(uvec4(0x00000000u,0x3f000000u,0x00000000u,0x3f000000u)));r6.yw=nativeValue66.yw;
vec4 nativeValue67=fract((r6).ywyy);r7.xy=nativeValue67.xy;
vec4 nativeValue68=((r6).zzzz)*((r7).yyyy);r7.z=nativeValue68.z;
vec4 nativeValue69=((r7).xxzx)+((r7).xxzx);r6.yz=nativeValue69.yz;
vec4 nativeValue70=((r6).zzzz)+((r6).yyyy);r6.y=nativeValue70.y;
vec4 nativeValue71=sourceMin((r6).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r6.y=nativeValue71.y;
vec4 nativeValue72=((r6).yyyy)*((r6).xxxx);r6.y=nativeValue72.y;
vec4 nativeValue73=fma((r0).yyyy,uintBitsToFloat(uvec4(0xc111a2b2u,0xc10acf12u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x4026af36u,0x41bdf010u,0x00000000u,0x00000000u)));r7.xy=nativeValue73.xy;
vec4 nativeValue74=fma((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0xc1aba986u)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f800000u,0x40cc83f9u)));r7.zw=nativeValue74.zw;
vec4 nativeValue75=fma((r7).xxxy,(r0).wwww,(r7).zzzw);r0.yw=nativeValue75.yw;
vec4 nativeValue76=((r8).xxxy)*((r0).yyyw);r0.yw=nativeValue76.yw;
vec4 nativeValue77=sourceSat(((r0).wwww)+((r0).yyyy));r0.y=nativeValue77.y;
vec4 nativeValue78=fma((r0).yyyy,uintBitsToFloat(uvec4(0x43470000u,0x43470000u,0x43470000u,0x43470000u)),uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r6.z=nativeValue78.z;
vec4 nativeValue79=fma((r0).zzzz,uintBitsToFloat(uvec4(0x00000000u,0xbe38abd6u,0xbdad8fd6u,0x00000000u)),uintBitsToFloat(uvec4(0x3f800000u,0x3eef8162u,0x3e22c6acu,0x00000000u)));r7.xyz=nativeValue79.xyz;
vec4 nativeValue80=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000006u,0x00000006u,0x00000006u,0x00000006u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).xxxx));r0.x=nativeValue80.x;
uint nativeUavAddress81=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress81<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress81]=(r1).xyzw;
vec4 nativeValue82=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r1.xyzw=nativeValue82.xyzw;
uint nativeUavAddress83=(floatBitsToUint((r1).xxxx)).x;
if(nativeUavAddress83<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress83]=(r2).xyzw;
vec4 nativeValue84=(r3).xxxx;r5.w=nativeValue84.w;
uint nativeUavAddress85=(floatBitsToUint((r1).yyyy)).x;
if(nativeUavAddress85<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress85]=(r5).xyzw;
vec4 nativeValue86=(r3).yyyy;r7.w=nativeValue86.w;
uint nativeUavAddress87=(floatBitsToUint((r1).zzzz)).x;
if(nativeUavAddress87<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress87]=(r7).xyzw;
vec4 nativeValue88=(r3).zzzw;r6.xw=nativeValue88.xw;
uint nativeUavAddress89=(floatBitsToUint((r1).wwww)).x;
if(nativeUavAddress89<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress89]=(r6).xyzw;
vec4 nativeValue90=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000005u,0x00000005u,0x00000005u,0x00000005u)))));r0.y=nativeValue90.y;
vec4 nativeValue91=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r4.zw=nativeValue91.zw;
uint nativeUavAddress92=(floatBitsToUint((r0).yyyy)).x;
if(nativeUavAddress92<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress92]=(r4).xyzw;
}
return;
}

void main(){d2SourceCompute();}
