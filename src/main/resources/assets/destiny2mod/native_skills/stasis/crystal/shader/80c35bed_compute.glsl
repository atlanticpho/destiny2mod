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
vec4 nativeValue11=sourceLoad_t0(floatBitsToUint((r0).wwww)).yzxw;r4.z=nativeValue11.z;
vec4 nativeValue12=sourceSat((r3).wwww);r0.y=nativeValue12.y;
vec4 nativeValue13=fma((r0).yyyy,uintBitsToFloat(uvec4(0x3cccccd0u,0x3cccccd0u,0x3cccccd0u,0x3cccccd0u)),uintBitsToFloat(uvec4(0x3e666666u,0x3e666666u,0x3e666666u,0x3e666666u)));r5.z=nativeValue13.z;
vec4 nativeValue14=sourceSat((r4).zzzz);r0.y=nativeValue14.y;
vec4 nativeValue15=fma((r0).yyyy,uintBitsToFloat(uvec4(0x3e5b6dcau,0x40d49245u,0x3ea85c46u,0x40324923u)),uintBitsToFloat(uvec4(0x00000000u,0xbf993101u,0x3e5ae70cu,0xbfe49247u)));r6.xyzw=nativeValue15.xyzw;
vec4 nativeValue16=uintBitsToFloat(uvec4(greaterThanEqual((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3e3ea359u,0x3e64c405u,0x3f50572au))))*0xffffffffu);r7.xyzw=nativeValue16.xyzw;
vec4 nativeValue17=uintBitsToFloat((floatBitsToUint((r7).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r7.xyzw=nativeValue17.xyzw;
vec4 nativeValue18=((r7).yzwy)+((r7).xyzx);r7.xyz=nativeValue18.xyz;
vec4 nativeValue19=((r7).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r7.xyz=nativeValue19.xyz;
vec4 nativeValue20=((r7).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r7.xyz=nativeValue20.xyz;
vec4 nativeValue21=fract((r7).xyzx);r7.xyz=nativeValue21.xyz;
vec4 nativeValue22=((r6).xyzx)*((r7).xyzx);r6.xyz=nativeValue22.xyz;
vec4 nativeValue23=uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u));r0.z=nativeValue23.z;
vec4 nativeValue24=((r6).xyxx)*((r0).zzzz);r6.xy=nativeValue24.xy;
vec4 nativeValue25=((r6).yyyy)+((r6).xxxx);r0.w=nativeValue25.w;
vec4 nativeValue26=fma((r0).zzzz,(r6).zzzz,(r0).wwww);r0.z=nativeValue26.z;
vec4 nativeValue27=sourceSat(fma((r6).wwww,(r7).wwww,(r0).zzzz));r0.z=nativeValue27.z;
vec4 nativeValue28=fma((r0).zzzz,uintBitsToFloat(uvec4(0x3ca3d708u,0x3ca3d708u,0x3ba3d710u,0x00000000u)),uintBitsToFloat(uvec4(0x3e59999au,0x3e59999au,0x3da3d70au,0x00000000u)));r6.xyz=nativeValue28.xyz;
vec4 nativeValue29=sourceSat((uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)))*((C_cb0[10]).xxxx));r0.z=nativeValue29.z;
vec4 nativeValue30=fma((r0).zzzz,uintBitsToFloat(uvec4(0x3f2b851eu,0x3f2b851eu,0x3f2b851eu,0x3f2b851eu)),uintBitsToFloat(uvec4(0x3ea8f5c3u,0x3ea8f5c3u,0x3ea8f5c3u,0x3ea8f5c3u)));r0.z=nativeValue30.z;
vec4 nativeValue31=((r0).zzzz)*((r6).xyzx);r6.xyz=nativeValue31.xyz;
vec4 nativeValue32=fma((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3d881a15u,0x40bd5556u)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0xc09d5556u)));r0.zw=nativeValue32.zw;
vec4 nativeValue33=uintBitsToFloat(uvec4(greaterThanEqual((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3f572629u,0x3f800000u,0x00000000u))))*0xffffffffu);r7.xyz=nativeValue33.xyz;
vec4 nativeValue34=uintBitsToFloat((floatBitsToUint((r7).xyxz))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x3f800000u)))));r7.xyw=nativeValue34.xyw;
vec4 nativeValue35=((r7).ywwy)+((r7).xywx);r7.xyz=nativeValue35.xyz;
vec4 nativeValue36=((r7).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r7.xyz=nativeValue36.xyz;
vec4 nativeValue37=((r7).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r7.xyz=nativeValue37.xyz;
vec4 nativeValue38=fract((r7).xyzx);r7.xyz=nativeValue38.xyz;
vec4 nativeValue39=((r0).zzwz)*((r7).xxyx);r0.yz=nativeValue39.yz;
vec4 nativeValue40=((r0).yyzy)*(uintBitsToFloat(uvec4(0x00000000u,0x40000000u,0x40000000u,0x00000000u)));r0.yz=nativeValue40.yz;
vec4 nativeValue41=((r0).zzzz)+((r0).yyyy);r0.y=nativeValue41.y;
vec4 nativeValue42=fma((r7).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r0).yyyy);r0.y=nativeValue42.y;
vec4 nativeValue43=sourceSat(fma((r7).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r0).yyyy));r0.y=nativeValue43.y;
vec4 nativeValue44=fma((r0).yyyy,uintBitsToFloat(uvec4(0x40119999u,0x40119999u,0x40119999u,0x40119999u)),uintBitsToFloat(uvec4(0x3f89999au,0x3f89999au,0x3f89999au,0x3f89999au)));r0.y=nativeValue44.y;
vec4 nativeValue45=sourceSat((r2).wwww);r0.z=nativeValue45.z;
vec4 nativeValue46=fma((r0).zzzz,uintBitsToFloat(uvec4(0xc12a7cd8u,0xc03b1390u,0x4180f2bau,0x00000000u)),uintBitsToFloat(uvec4(0x400a9991u,0xbf697c3du,0xc2100f2cu,0x00000000u)));r7.xyz=nativeValue46.xyz;
vec4 nativeValue47=fma((r0).zzzz,uintBitsToFloat(uvec4(0x40455554u,0x403f9158u,0x41be84beu,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0x3dc63172u,0xc07ac904u,0x00000000u)));r8.xyz=nativeValue47.xyz;
vec4 nativeValue48=((r0).zzzz)*((r0).zzzz);r0.w=nativeValue48.w;
vec4 nativeValue49=fma((r7).xyzx,(r0).wwww,(r8).xyzx);r7.xyz=nativeValue49.xyz;
vec4 nativeValue50=uintBitsToFloat(uvec4(greaterThanEqual((r0).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x3e8efa83u,0x3f000000u,0x3f800000u))))*0xffffffffu);r8.xyzw=nativeValue50.xyzw;
vec4 nativeValue51=uintBitsToFloat((floatBitsToUint((r8).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r8.xyzw=nativeValue51.xyzw;
vec4 nativeValue52=((r8).yzwy)+((r8).xyzx);r8.xyz=nativeValue52.xyz;
vec4 nativeValue53=((r8).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r8.xyz=nativeValue53.xyz;
vec4 nativeValue54=((r8).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r8.xyz=nativeValue54.xyz;
vec4 nativeValue55=fract((r8).xyzx);r8.xyz=nativeValue55.xyz;
vec4 nativeValue56=((r7).xyzx)*((r8).xyzx);r7.xyz=nativeValue56.xyz;
vec4 nativeValue57=((r7).xxxy)+((r7).xxxy);r0.zw=nativeValue57.zw;
vec4 nativeValue58=((r0).wwww)+((r0).zzzz);r0.z=nativeValue58.z;
vec4 nativeValue59=sourceSat(fma((r7).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r0).zzzz));r0.z=nativeValue59.z;
vec4 nativeValue60=((r0).zzzz)*((r0).yyyy);r0.y=nativeValue60.y;
vec4 nativeValue61=sourceSat(fma((r1).wwww,uintBitsToFloat(uvec4(0x3e53226cu,0x3e53226cu,0x3e53226cu,0x3e53226cu)),uintBitsToFloat(uvec4(0xbcfd5cb8u,0xbcfd5cb8u,0xbcfd5cb8u,0xbcfd5cb8u))));r0.z=nativeValue61.z;
vec4 nativeValue62=fma((r0).zzzz,uintBitsToFloat(uvec4(0x41200000u,0x3f06bca5u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0x3ef286b6u,0x00000000u,0x00000000u)));r7.xy=nativeValue62.xy;
vec4 nativeValue63=uintBitsToFloat(uvec4(greaterThanEqual((r0).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x3d4ccccdu,0x3f800000u,0x00000000u))))*0xffffffffu);r8.xyz=nativeValue63.xyz;
vec4 nativeValue64=uintBitsToFloat((floatBitsToUint((r8).xyxz))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x3f800000u)))));r8.xyw=nativeValue64.xyw;
vec4 nativeValue65=((r8).ywwy)+((r8).xywx);r8.xyz=nativeValue65.xyz;
vec4 nativeValue66=((r8).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r8.xyz=nativeValue66.xyz;
vec4 nativeValue67=((r8).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r8.xyz=nativeValue67.xyz;
vec4 nativeValue68=fract((r8).xyzx);r8.xyz=nativeValue68.xyz;
vec4 nativeValue69=((r7).xxxy)*((r8).xxxy);r0.zw=nativeValue69.zw;
vec4 nativeValue70=((r0).yyzw)*(uintBitsToFloat(uvec4(0x00000000u,0x40200000u,0x40000000u,0x40000000u)));r0.yzw=nativeValue70.yzw;
vec4 nativeValue71=((r0).wwww)+((r0).zzzz);r0.z=nativeValue71.z;
vec4 nativeValue72=fma((r8).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r0).zzzz);r0.z=nativeValue72.z;
vec4 nativeValue73=fma((r8).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r0).zzzz);r0.z=nativeValue73.z;
vec4 nativeValue74=sourceMin((r0).zzzz,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.z=nativeValue74.z;
vec4 nativeValue75=((r0).zzzz)+(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x80000000u,0xbf000000u)));r0.zw=nativeValue75.zw;
vec4 nativeValue76=sourceSat(((r0).zzzw)+((r0).zzzw));r0.zw=nativeValue76.zw;
vec4 nativeValue77=((r0).zzzw)*(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3cf5c28fu,0x3e2e147bu)));r0.zw=nativeValue77.zw;
vec4 nativeValue78=vec4(dot((uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x00000000u))).xy,((r0).zwzz).xy));r0.z=nativeValue78.z;
vec4 nativeValue79=((r0).zzzz)*((r0).yyyy);r5.w=nativeValue79.w;
vec4 nativeValue80=fract((r2).wwww);r0.y=nativeValue80.y;
vec4 nativeValue81=(uintBitsToFloat(uvec4(0x3e666666u,0x3e666666u,0x3e666666u,0x3e666666u)))*((C_cb13[0]).yyyy);r0.z=nativeValue81.z;
vec4 nativeValue82=fract((r0).zzzz);r0.z=nativeValue82.z;
vec4 nativeValue83=((r0).zzzz)+((r0).yyyy);r4.x=nativeValue83.x;
vec4 nativeValue84=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000005u,0x00000005u,0x00000005u,0x00000005u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).xxxx));r0.x=nativeValue84.x;
uint nativeUavAddress85=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress85<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress85]=(r1).xyzw;
vec4 nativeValue86=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r1.xyzw=nativeValue86.xyzw;
uint nativeUavAddress87=(floatBitsToUint((r1).xxxx)).x;
if(nativeUavAddress87<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress87]=(r2).xyzw;
vec4 nativeValue88=(r3).xxxx;r6.w=nativeValue88.w;
uint nativeUavAddress89=(floatBitsToUint((r1).yyyy)).x;
if(nativeUavAddress89<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress89]=(r6).xyzw;
vec4 nativeValue90=(r3).yzyy;r5.xy=nativeValue90.xy;
uint nativeUavAddress91=(floatBitsToUint((r1).zzzz)).x;
if(nativeUavAddress91<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress91]=(r5).xyzw;
vec4 nativeValue92=(r3).wwww;r4.y=nativeValue92.y;
vec4 nativeValue93=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r4.w=nativeValue93.w;
uint nativeUavAddress94=(floatBitsToUint((r1).wwww)).x;
if(nativeUavAddress94<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress94]=(r4).xyzw;
}
return;
}

void main(){d2SourceCompute();}
