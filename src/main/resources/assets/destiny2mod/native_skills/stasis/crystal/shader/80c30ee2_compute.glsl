#version 430
layout(local_size_x=64,local_size_y=1,local_size_z=1)in;
uniform vec4 C_cb0[99];
uniform vec4 C_cb13[1];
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
vec4 nativeValue0=(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)))+((C_cb0[96]).xxxx);r0.x=nativeValue0.x;
vec4 nativeValue1=uintBitsToFloat(sourceFtou((r0).xxxx));r0.x=nativeValue1.x;
vec4 nativeValue2=uintBitsToFloat(uvec4(lessThan(floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx),floatBitsToUint((r0).xxxx)))*0xffffffffu);r0.x=nativeValue2.x;
if(floatBitsToUint((r0).xxxx).x!=0u){
vec4 nativeValue3=uintBitsToFloat(sourceFtou((C_cb0[98]).xxxx));r0.x=nativeValue3.x;
vec4 nativeValue4=uintBitsToFloat(sourceFtou((C_cb0[97]).xxxx));r0.y=nativeValue4.y;
vec4 nativeValue5=uintBitsToFloat((floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx))<<(floatBitsToUint(uintBitsToFloat(uvec4(0x00000002u,0x00000002u,0x00000002u,0x00000002u)))&uvec4(31u)));r0.z=nativeValue5.z;
vec4 nativeValue6=uintBitsToFloat((floatBitsToUint((r0).zzzz))+(floatBitsToUint((r0).yyyy)));r0.y=nativeValue6.y;
vec4 nativeValue7=sourceLoad_t0(floatBitsToUint((r0).yyyy)).xyzw;r1.xyzw=nativeValue7.xyzw;
vec4 nativeValue8=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000001u,0x00000002u,0x00000003u)))));r0.yzw=nativeValue8.yzw;
vec4 nativeValue9=sourceLoad_t0(floatBitsToUint((r0).yyyy)).xyzw;r2.xyzw=nativeValue9.xyzw;
vec4 nativeValue10=sourceLoad_t0(floatBitsToUint((r0).zzzz)).xyzw;r3.xyzw=nativeValue10.xyzw;
vec4 nativeValue11=sourceLoad_t0(floatBitsToUint((r0).wwww)).zxyw;r4.xyz=nativeValue11.xyz;
vec4 nativeValue12=sourceSat((r4).yyzz);r0.yzw=nativeValue12.yzw;
vec4 nativeValue13=fma((r0).wwww,uintBitsToFloat(uvec4(0x3e5b6dcau,0x40d49245u,0x3ea85c46u,0x40324923u)),uintBitsToFloat(uvec4(0x00000000u,0xbf993101u,0x3e5ae70cu,0xbfe49247u)));r5.xyzw=nativeValue13.xyzw;
vec4 nativeValue14=uintBitsToFloat(uvec4(greaterThanEqual((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x3e3ea359u,0x3e64c405u,0x3f50572au))))*0xffffffffu);r6.xyzw=nativeValue14.xyzw;
vec4 nativeValue15=uintBitsToFloat((floatBitsToUint((r6).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r6.xyzw=nativeValue15.xyzw;
vec4 nativeValue16=((r6).yzwy)+((r6).xyzx);r6.xyz=nativeValue16.xyz;
vec4 nativeValue17=((r6).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r6.xyz=nativeValue17.xyz;
vec4 nativeValue18=((r6).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r6.xyz=nativeValue18.xyz;
vec4 nativeValue19=fract((r6).xyzx);r6.xyz=nativeValue19.xyz;
vec4 nativeValue20=((r5).xyzx)*((r6).xyzx);r5.xyz=nativeValue20.xyz;
vec4 nativeValue21=uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u));r6.x=nativeValue21.x;
vec4 nativeValue22=((r5).xyxx)*((r6).xxxx);r5.xy=nativeValue22.xy;
vec4 nativeValue23=((r5).yyyy)+((r5).xxxx);r5.x=nativeValue23.x;
vec4 nativeValue24=fma((r6).xxxx,(r5).zzzz,(r5).xxxx);r5.x=nativeValue24.x;
vec4 nativeValue25=sourceSat(fma((r5).wwww,(r6).wwww,(r5).xxxx));r5.x=nativeValue25.x;
vec4 nativeValue26=fma((r5).xxxx,uintBitsToFloat(uvec4(0x3ca3d708u,0x3ca3d708u,0x3ba3d710u,0x00000000u)),uintBitsToFloat(uvec4(0x3e59999au,0x3e59999au,0x3da3d70au,0x00000000u)));r5.xyz=nativeValue26.xyz;
vec4 nativeValue27=sourceSat((uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)))*((C_cb0[12]).xxxx));r5.w=nativeValue27.w;
vec4 nativeValue28=fma((r5).wwww,uintBitsToFloat(uvec4(0x3dccccd0u,0x3dccccd0u,0x3dccccd0u,0x3dccccd0u)),uintBitsToFloat(uvec4(0x3f666666u,0x3f666666u,0x3f666666u,0x3f666666u)));r5.w=nativeValue28.w;
vec4 nativeValue29=((r5).wwww)*((r5).xyzx);r5.xyz=nativeValue29.xyz;
vec4 nativeValue30=fma((r0).zwyz,uintBitsToFloat(uvec4(0x3d881a15u,0x40bd5556u,0x3cccccd0u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0xc09d5556u,0x3e666666u,0x00000000u)));r6.xyz=nativeValue30.xyz;
vec4 nativeValue31=uintBitsToFloat(uvec4(greaterThanEqual((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f572629u,0x3f800000u))))*0xffffffffu);r0.yzw=nativeValue31.yzw;
vec4 nativeValue32=uintBitsToFloat((floatBitsToUint((r0).yzyw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x3f800000u)))));r7.xyw=nativeValue32.xyw;
vec4 nativeValue33=((r7).yyww)+((r7).xxyw);r0.yzw=nativeValue33.yzw;
vec4 nativeValue34=((r0).yyzw)+(uintBitsToFloat(uvec4(0x00000000u,0x358637bdu,0x358637bdu,0x358637bdu)));r0.yzw=nativeValue34.yzw;
vec4 nativeValue35=((r0).yyzw)*(uintBitsToFloat(uvec4(0x00000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r0.yzw=nativeValue35.yzw;
vec4 nativeValue36=fract((r0).yyzw);r0.yzw=nativeValue36.yzw;
vec4 nativeValue37=((r6).xxyx)*((r0).yyzy);r0.yz=nativeValue37.yz;
vec4 nativeValue38=((r0).yyzy)*(uintBitsToFloat(uvec4(0x00000000u,0x40000000u,0x40000000u,0x00000000u)));r0.yz=nativeValue38.yz;
vec4 nativeValue39=((r0).zzzz)+((r0).yyyy);r0.y=nativeValue39.y;
vec4 nativeValue40=fma((r0).wwww,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r0).yyyy);r0.y=nativeValue40.y;
vec4 nativeValue41=sourceSat(fma((r7).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r0).yyyy));r0.y=nativeValue41.y;
vec4 nativeValue42=fma((r0).yyyy,uintBitsToFloat(uvec4(0x40119999u,0x40119999u,0x40119999u,0x40119999u)),uintBitsToFloat(uvec4(0x3f89999au,0x3f89999au,0x3f89999au,0x3f89999au)));r0.y=nativeValue42.y;
vec4 nativeValue43=sourceSat((r2).wwww);r0.z=nativeValue43.z;
vec4 nativeValue44=fma((r0).zzzz,uintBitsToFloat(uvec4(0xc12a7cd8u,0xc03b1390u,0x4180f2bau,0x00000000u)),uintBitsToFloat(uvec4(0x400a9991u,0xbf697c3du,0xc2100f2cu,0x00000000u)));r7.xyz=nativeValue44.xyz;
vec4 nativeValue45=fma((r0).zzzz,uintBitsToFloat(uvec4(0x40455554u,0x403f9158u,0x41be84beu,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0x3dc63172u,0xc07ac904u,0x00000000u)));r8.xyz=nativeValue45.xyz;
vec4 nativeValue46=((r0).zzzz)*((r0).zzzz);r0.w=nativeValue46.w;
vec4 nativeValue47=fma((r7).xyzx,(r0).wwww,(r8).xyzx);r7.xyz=nativeValue47.xyz;
vec4 nativeValue48=uintBitsToFloat(uvec4(greaterThanEqual((r0).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x3e8efa83u,0x3f000000u,0x3f800000u))))*0xffffffffu);r8.xyzw=nativeValue48.xyzw;
vec4 nativeValue49=uintBitsToFloat((floatBitsToUint((r8).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r8.xyzw=nativeValue49.xyzw;
vec4 nativeValue50=((r8).yzwy)+((r8).xyzx);r8.xyz=nativeValue50.xyz;
vec4 nativeValue51=((r8).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r8.xyz=nativeValue51.xyz;
vec4 nativeValue52=((r8).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r8.xyz=nativeValue52.xyz;
vec4 nativeValue53=fract((r8).xyzx);r8.xyz=nativeValue53.xyz;
vec4 nativeValue54=((r7).xyzx)*((r8).xyzx);r7.xyz=nativeValue54.xyz;
vec4 nativeValue55=((r7).xxxy)+((r7).xxxy);r0.zw=nativeValue55.zw;
vec4 nativeValue56=((r0).wwww)+((r0).zzzz);r0.z=nativeValue56.z;
vec4 nativeValue57=sourceSat(fma((r7).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r0).zzzz));r0.z=nativeValue57.z;
vec4 nativeValue58=((r0).zzzz)*((r0).yyyy);r0.y=nativeValue58.y;
vec4 nativeValue59=sourceSat(fma((r1).wwww,uintBitsToFloat(uvec4(0x3e53226cu,0x3e53226cu,0x3e53226cu,0x3e53226cu)),uintBitsToFloat(uvec4(0xbcfd5cb8u,0xbcfd5cb8u,0xbcfd5cb8u,0xbcfd5cb8u))));r0.z=nativeValue59.z;
vec4 nativeValue60=fma((r0).zzzz,uintBitsToFloat(uvec4(0x41200000u,0x3f06bca5u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0x3ef286b6u,0x00000000u,0x00000000u)));r7.xy=nativeValue60.xy;
vec4 nativeValue61=uintBitsToFloat(uvec4(greaterThanEqual((r0).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x3d4ccccdu,0x3f800000u,0x00000000u))))*0xffffffffu);r8.xyz=nativeValue61.xyz;
vec4 nativeValue62=uintBitsToFloat((floatBitsToUint((r8).xyxz))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x3f800000u)))));r8.xyw=nativeValue62.xyw;
vec4 nativeValue63=((r8).ywwy)+((r8).xywx);r8.xyz=nativeValue63.xyz;
vec4 nativeValue64=((r8).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r8.xyz=nativeValue64.xyz;
vec4 nativeValue65=((r8).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r8.xyz=nativeValue65.xyz;
vec4 nativeValue66=fract((r8).xyzx);r8.xyz=nativeValue66.xyz;
vec4 nativeValue67=((r7).xxxy)*((r8).xxxy);r0.zw=nativeValue67.zw;
vec4 nativeValue68=((r0).yyzw)*(uintBitsToFloat(uvec4(0x00000000u,0x40400000u,0x40000000u,0x40000000u)));r0.yzw=nativeValue68.yzw;
vec4 nativeValue69=((r0).wwww)+((r0).zzzz);r0.z=nativeValue69.z;
vec4 nativeValue70=fma((r8).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r0).zzzz);r0.z=nativeValue70.z;
vec4 nativeValue71=fma((r8).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r0).zzzz);r0.z=nativeValue71.z;
vec4 nativeValue72=sourceMin((r0).zzzz,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.z=nativeValue72.z;
vec4 nativeValue73=((r0).zzzz)+(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x80000000u,0xbf000000u)));r0.zw=nativeValue73.zw;
vec4 nativeValue74=sourceSat(((r0).zzzw)+((r0).zzzw));r0.zw=nativeValue74.zw;
vec4 nativeValue75=((r0).zzzw)*(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3cf5c28fu,0x3e2e147bu)));r0.zw=nativeValue75.zw;
vec4 nativeValue76=vec4(dot((uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x00000000u))).xy,((r0).zwzz).xy));r0.z=nativeValue76.z;
vec4 nativeValue77=((r0).zzzz)*((r0).yyyy);r6.w=nativeValue77.w;
vec4 nativeValue78=fract((r2).wwww);r0.y=nativeValue78.y;
vec4 nativeValue79=(uintBitsToFloat(uvec4(0x3e666666u,0x3e666666u,0x3e666666u,0x3e666666u)))*((C_cb13[0]).yyyy);r0.z=nativeValue79.z;
vec4 nativeValue80=fract((r0).zzzz);r0.z=nativeValue80.z;
vec4 nativeValue81=((r0).zzzz)+((r0).yyyy);r7.y=nativeValue81.y;
vec4 nativeValue82=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000006u,0x00000006u,0x00000006u,0x00000006u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).xxxx));r0.x=nativeValue82.x;
uint nativeUavAddress83=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress83<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress83]=(r1).xyzw;
vec4 nativeValue84=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r1.xyzw=nativeValue84.xyzw;
uint nativeUavAddress85=(floatBitsToUint((r1).xxxx)).x;
if(nativeUavAddress85<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress85]=(r2).xyzw;
vec4 nativeValue86=(r3).xxxx;r5.w=nativeValue86.w;
uint nativeUavAddress87=(floatBitsToUint((r1).yyyy)).x;
if(nativeUavAddress87<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress87]=(r5).xyzw;
vec4 nativeValue88=(r3).yzyy;r6.xy=nativeValue88.xy;
uint nativeUavAddress89=(floatBitsToUint((r1).zzzz)).x;
if(nativeUavAddress89<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress89]=(r6).xyzw;
vec4 nativeValue90=(r3).wwww;r7.x=nativeValue90.x;
vec4 nativeValue91=(r4).yyyz;r7.zw=nativeValue91.zw;
uint nativeUavAddress92=(floatBitsToUint((r1).wwww)).x;
if(nativeUavAddress92<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress92]=(r7).xyzw;
vec4 nativeValue93=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000005u,0x00000005u,0x00000005u,0x00000005u)))));r0.y=nativeValue93.y;
vec4 nativeValue94=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r4.yzw=nativeValue94.yzw;
uint nativeUavAddress95=(floatBitsToUint((r0).yyyy)).x;
if(nativeUavAddress95<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress95]=(r4).xyzw;
}
return;
}

void main(){d2SourceCompute();}
