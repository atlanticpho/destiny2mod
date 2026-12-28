#version 430
layout(local_size_x=64,local_size_y=1,local_size_z=1)in;
uniform vec4 C_cb0[94];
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
vec4 r0,r1,r2,r3,r4,r5,r6,r7,r8,r9,r10;
vec4 nativeValue0=(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)))+((C_cb0[91]).xxxx);r0.x=nativeValue0.x;
vec4 nativeValue1=uintBitsToFloat(sourceFtou((r0).xxxx));r0.x=nativeValue1.x;
vec4 nativeValue2=uintBitsToFloat(uvec4(lessThan(floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx),floatBitsToUint((r0).xxxx)))*0xffffffffu);r0.x=nativeValue2.x;
if(floatBitsToUint((r0).xxxx).x!=0u){
vec4 nativeValue3=uintBitsToFloat(sourceFtou((C_cb0[93]).xxxx));r0.x=nativeValue3.x;
vec4 nativeValue4=uintBitsToFloat(sourceFtou((C_cb0[92]).xxxx));r0.y=nativeValue4.y;
vec4 nativeValue5=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000005u,0x00000005u,0x00000005u,0x00000005u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).yyyy));r0.y=nativeValue5.y;
vec4 nativeValue6=sourceLoad_t0(floatBitsToUint((r0).yyyy)).xyzw;r1.xyzw=nativeValue6.xyzw;
vec4 nativeValue7=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r2.xyzw=nativeValue7.xyzw;
vec4 nativeValue8=sourceLoad_t0(floatBitsToUint((r2).xxxx)).xyzw;r3.xyzw=nativeValue8.xyzw;
vec4 nativeValue9=sourceLoad_t0(floatBitsToUint((r2).yyyy)).zxyw;r0.yzw=nativeValue9.yzw;
vec4 nativeValue10=sourceLoad_t0(floatBitsToUint((r2).zzzz)).xyzw;r4.xyzw=nativeValue10.xyzw;
vec4 nativeValue11=sourceLoad_t0(floatBitsToUint((r2).wwww)).yzxw;r2.z=nativeValue11.z;
vec4 nativeValue12=sourceSat((r4).xyzx);r5.xyz=nativeValue12.xyz;
vec4 nativeValue13=(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)))*((C_cb13[0]).yyyy);r5.w=nativeValue13.w;
vec4 nativeValue14=fract((r5).wwww);r5.w=nativeValue14.w;
vec4 nativeValue15=((r5).yyyy)+((r5).wwww);r6.z=nativeValue15.z;
vec4 nativeValue16=fma((r5).zzzz,uintBitsToFloat(uvec4(0xbe67d955u,0x40480000u,0x3f186184u,0x00000000u)),uintBitsToFloat(uvec4(0x3f9cfb2bu,0x00000000u,0x3ecf3cf7u,0x00000000u)));r7.xyz=nativeValue16.xyz;
vec4 nativeValue17=((r5).zzzz)*((r5).zzzz);r5.w=nativeValue17.w;
vec4 nativeValue18=((r5).wwww)*((r7).xxxx);r5.w=nativeValue18.w;
vec4 nativeValue19=sourceMin((r5).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r5.w=nativeValue19.w;
vec4 nativeValue20=fma((r5).wwww,uintBitsToFloat(uvec4(0x3a1d4951u,0x3a1d4951u,0x3a1d4951u,0x3a1d4951u)),uintBitsToFloat(uvec4(0x3a03126fu,0x3a03126fu,0x3a03126fu,0x3a03126fu)));r5.w=nativeValue20.w;
vec4 nativeValue21=sourceSat((r1).wwww);r7.x=nativeValue21.x;
vec4 nativeValue22=fma((r7).xxxx,uintBitsToFloat(uvec4(0xc56196d6u,0xbfa0297cu,0x44b98219u,0x00000000u)),uintBitsToFloat(uvec4(0x43b5d174u,0x3fa82b95u,0xc584b6efu,0x00000000u)));r8.xyz=nativeValue22.xyz;
vec4 nativeValue23=fma((r7).xxxx,uintBitsToFloat(uvec4(0x40cba2e8u,0xbe342e99u,0x457c53adu,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0x3f80cf96u,0xc49f4db3u,0x00000000u)));r9.xyz=nativeValue23.xyz;
vec4 nativeValue24=((r7).xxxx)*((r7).xxxx);r7.w=nativeValue24.w;
vec4 nativeValue25=fma((r8).xyzx,(r7).wwww,(r9).xyzx);r8.xyz=nativeValue25.xyz;
vec4 nativeValue26=uintBitsToFloat(uvec4(greaterThanEqual((r7).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x3d99999au,0x3f666666u,0x3f800000u))))*0xffffffffu);r9.xyzw=nativeValue26.xyzw;
vec4 nativeValue27=uintBitsToFloat((floatBitsToUint((r9).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r9.xyzw=nativeValue27.xyzw;
vec4 nativeValue28=((r9).yzwy)+((r9).xyzx);r9.xyz=nativeValue28.xyz;
vec4 nativeValue29=((r9).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r9.xyz=nativeValue29.xyz;
vec4 nativeValue30=((r9).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r9.xyz=nativeValue30.xyz;
vec4 nativeValue31=fract((r9).xyzx);r9.xyz=nativeValue31.xyz;
vec4 nativeValue32=((r8).xyzx)*((r9).xyzx);r8.xyz=nativeValue32.xyz;
vec4 nativeValue33=((r8).xyxx)+((r8).xyxx);r8.xy=nativeValue33.xy;
vec4 nativeValue34=((r8).yyyy)+((r8).xxxx);r7.w=nativeValue34.w;
vec4 nativeValue35=sourceSat(fma((r8).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r7).wwww));r7.w=nativeValue35.w;
vec4 nativeValue36=((r5).wwww)*((r7).wwww);r8.w=nativeValue36.w;
vec4 nativeValue37=uintBitsToFloat(uvec4(greaterThanEqual((r7).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x3dc5f959u,0x3f5b4e87u,0x3f800000u))))*0xffffffffu);r9.xyzw=nativeValue37.xyzw;
vec4 nativeValue38=uintBitsToFloat((floatBitsToUint((r9).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r9.xyzw=nativeValue38.xyzw;
vec4 nativeValue39=((r9).yzwy)+((r9).xyzx);r9.xyz=nativeValue39.xyz;
vec4 nativeValue40=((r9).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r9.xyz=nativeValue40.xyz;
vec4 nativeValue41=((r9).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r9.xyz=nativeValue41.xyz;
vec4 nativeValue42=fract((r9).xyzx);r9.xyz=nativeValue42.xyz;
vec4 nativeValue43=((r9).xxxy)+((r9).xxxy);r7.xw=nativeValue43.xw;
vec4 nativeValue44=((r7).wwww)+((r7).xxxx);r5.w=nativeValue44.w;
vec4 nativeValue45=fma((r9).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r5).wwww);r5.w=nativeValue45.w;
vec4 nativeValue46=((r9).wwww)+((r5).wwww);r5.w=nativeValue46.w;
vec4 nativeValue47=sourceMin((r5).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r9.x=nativeValue47.x;
vec4 nativeValue48=uintBitsToFloat(uvec4(greaterThanEqual((r5).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x3e23d70au,0x3f800000u,0x00000000u))))*0xffffffffu);r10.xyz=nativeValue48.xyz;
vec4 nativeValue49=uintBitsToFloat((floatBitsToUint((r10).xyxz))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x3f800000u)))));r10.xyw=nativeValue49.xyw;
vec4 nativeValue50=((r10).ywwy)+((r10).xywx);r10.xyz=nativeValue50.xyz;
vec4 nativeValue51=((r10).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r10.xyz=nativeValue51.xyz;
vec4 nativeValue52=((r10).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r10.xyz=nativeValue52.xyz;
vec4 nativeValue53=fract((r10).xyzx);r10.xyz=nativeValue53.xyz;
vec4 nativeValue54=((r7).yyyz)*((r10).xxxy);r5.zw=nativeValue54.zw;
vec4 nativeValue55=((r5).zzzw)*(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x40000000u,0x40000000u)));r5.zw=nativeValue55.zw;
vec4 nativeValue56=((r5).wwww)+((r5).zzzz);r5.z=nativeValue56.z;
vec4 nativeValue57=fma((r10).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r5).zzzz);r5.z=nativeValue57.z;
vec4 nativeValue58=fma((r10).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r5).zzzz);r5.z=nativeValue58.z;
vec4 nativeValue59=sourceMin((r5).zzzz,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r5.z=nativeValue59.z;
vec4 nativeValue60=((r5).zzzz)+(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x80000000u,0xbf000000u)));r5.zw=nativeValue60.zw;
vec4 nativeValue61=sourceSat(((r5).zzzw)+((r5).zzzw));r5.zw=nativeValue61.zw;
vec4 nativeValue62=((r5).zwzw)*(uintBitsToFloat(uvec4(0xc1980000u,0xbf60bb80u,0xc15fc3bcu,0xbe919daau)));r7.xyzw=nativeValue62.xyzw;
vec4 nativeValue63=((r5).zzzw)*(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0xc0480ce5u,0xbd71af3au)));r5.zw=nativeValue63.zw;
vec4 nativeValue64=vec4(dot((uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x00000000u))).xy,((r7).xyxx).xy));r10.x=nativeValue64.x;
vec4 nativeValue65=vec4(dot((uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x00000000u))).xy,((r7).zwzz).xy));r10.y=nativeValue65.y;
vec4 nativeValue66=vec4(dot((uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x00000000u))).xy,((r5).zwzz).xy));r10.z=nativeValue66.z;
vec4 nativeValue67=((r10).xyzx)+(uintBitsToFloat(uvec4(0x41a00000u,0x41645d18u,0x404cccd1u,0x00000000u)));r7.xyz=nativeValue67.xyz;
vec4 nativeValue68=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000007u,0x00000007u,0x00000007u,0x00000007u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).xxxx));r0.x=nativeValue68.x;
vec4 nativeValue69=uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x00000000u,0x00000000u));r6.xy=nativeValue69.xy;
vec4 nativeValue70=(r5).yyyy;r6.w=nativeValue70.w;
uint nativeUavAddress71=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress71<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress71]=(r6).xyzw;
vec4 nativeValue72=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r6.xyzw=nativeValue72.xyzw;
uint nativeUavAddress73=(floatBitsToUint((r6).xxxx)).x;
if(nativeUavAddress73<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress73]=(r1).xyzw;
uint nativeUavAddress74=(floatBitsToUint((r6).yyyy)).x;
if(nativeUavAddress74<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress74]=(r3).xyzw;
vec4 nativeValue75=(r0).yyyy;r7.w=nativeValue75.w;
uint nativeUavAddress76=(floatBitsToUint((r6).zzzz)).x;
if(nativeUavAddress76<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress76]=(r7).xyzw;
vec4 nativeValue77=(r0).zzzz;r8.x=nativeValue77.x;
vec4 nativeValue78=fma((r5).xxyx,uintBitsToFloat(uvec4(0x00000000u,0xc0000000u,0x3f800000u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0x40400000u,0x00000000u,0x00000000u)));r8.yz=nativeValue78.yz;
uint nativeUavAddress79=(floatBitsToUint((r6).wwww)).x;
if(nativeUavAddress79<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress79]=(r8).xyzw;
vec4 nativeValue80=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000005u,0x00000006u,0x00000000u)))));r0.yz=nativeValue80.yz;
vec4 nativeValue81=(r0).wwww;r9.y=nativeValue81.y;
vec4 nativeValue82=(r4).xxxy;r9.zw=nativeValue82.zw;
uint nativeUavAddress83=(floatBitsToUint((r0).yyyy)).x;
if(nativeUavAddress83<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress83]=(r9).xyzw;
vec4 nativeValue84=(r4).zwzz;r2.xy=nativeValue84.xy;
vec4 nativeValue85=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.w=nativeValue85.w;
uint nativeUavAddress86=(floatBitsToUint((r0).zzzz)).x;
if(nativeUavAddress86<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress86]=(r2).xyzw;
}
return;
}

void main(){d2SourceCompute();}
