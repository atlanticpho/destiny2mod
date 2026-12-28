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
vec4 r0,r1,r2,r3,r4,r5,r6,r7,r8,r9;
vec4 nativeValue0=(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)))+((C_cb0[91]).xxxx);r0.x=nativeValue0.x;
vec4 nativeValue1=uintBitsToFloat(sourceFtou((r0).xxxx));r0.x=nativeValue1.x;
vec4 nativeValue2=uintBitsToFloat(uvec4(lessThan(floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx),floatBitsToUint((r0).xxxx)))*0xffffffffu);r0.x=nativeValue2.x;
if(floatBitsToUint((r0).xxxx).x!=0u){
vec4 nativeValue3=uintBitsToFloat(sourceFtou((C_cb0[93]).xxxx));r0.x=nativeValue3.x;
vec4 nativeValue4=uintBitsToFloat(sourceFtou((C_cb0[92]).xxxx));r0.y=nativeValue4.y;
vec4 nativeValue5=uintBitsToFloat((floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx))<<(floatBitsToUint(uintBitsToFloat(uvec4(0x00000002u,0x00000002u,0x00000002u,0x00000002u)))&uvec4(31u)));r0.z=nativeValue5.z;
vec4 nativeValue6=uintBitsToFloat((floatBitsToUint((r0).zzzz))+(floatBitsToUint((r0).yyyy)));r0.y=nativeValue6.y;
vec4 nativeValue7=sourceLoad_t0(floatBitsToUint((r0).yyyy)).xyzw;r1.xyzw=nativeValue7.xyzw;
vec4 nativeValue8=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000001u,0x00000002u,0x00000003u)))));r0.yzw=nativeValue8.yzw;
vec4 nativeValue9=sourceLoad_t0(floatBitsToUint((r0).yyyy)).xyzw;r2.xyzw=nativeValue9.xyzw;
vec4 nativeValue10=sourceLoad_t0(floatBitsToUint((r0).zzzz)).xywz;r3.xyz=nativeValue10.xyz;
vec4 nativeValue11=sourceLoad_t0(floatBitsToUint((r0).wwww)).zxyw;r4.xyz=nativeValue11.xyz;
vec4 nativeValue12=sourceSat((r3).zzzz);r0.y=nativeValue12.y;
vec4 nativeValue13=(-((r0).yyyy))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue13.y;
vec4 nativeValue14=fma((r0).yyyy,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r5.y=nativeValue14.y;
vec4 nativeValue15=(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)))*((C_cb13[0]).yyyy);r0.y=nativeValue15.y;
vec4 nativeValue16=fract((r0).yyyy);r0.y=nativeValue16.y;
vec4 nativeValue17=sourceSat((r4).yyzy);r6.yz=nativeValue17.yz;
vec4 nativeValue18=((r0).yyyy)+((r6).yyyy);r6.x=nativeValue18.x;
vec4 nativeValue19=fma((r6).zzzz,uintBitsToFloat(uvec4(0x00000000u,0xbf12492cu,0x40480000u,0x3f186184u)),uintBitsToFloat(uvec4(0x00000000u,0x3fc92496u,0x00000000u,0x3ecf3cf7u)));r0.yzw=nativeValue19.yzw;
vec4 nativeValue20=((r6).zzzz)*((r6).zzzz);r3.w=nativeValue20.w;
vec4 nativeValue21=((r0).yyyy)*((r3).wwww);r0.y=nativeValue21.y;
vec4 nativeValue22=sourceMin((r0).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue22.y;
vec4 nativeValue23=fma((r0).yyyy,uintBitsToFloat(uvec4(0x38e6afc0u,0x38e6afc0u,0x38e6afc0u,0x38e6afc0u)),uintBitsToFloat(uvec4(0x3a83126fu,0x3a83126fu,0x3a83126fu,0x3a83126fu)));r0.y=nativeValue23.y;
vec4 nativeValue24=sourceSat((r1).wwww);r3.w=nativeValue24.w;
vec4 nativeValue25=fma((r3).wwww,uintBitsToFloat(uvec4(0xc56196d6u,0xbfa0297cu,0x44b98219u,0x00000000u)),uintBitsToFloat(uvec4(0x43b5d174u,0x3fa82b95u,0xc584b6efu,0x00000000u)));r7.xyz=nativeValue25.xyz;
vec4 nativeValue26=fma((r3).wwww,uintBitsToFloat(uvec4(0x40cba2e8u,0xbe342e99u,0x457c53adu,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0x3f80cf96u,0xc49f4db3u,0x00000000u)));r8.xyz=nativeValue26.xyz;
vec4 nativeValue27=((r3).wwww)*((r3).wwww);r7.w=nativeValue27.w;
vec4 nativeValue28=fma((r7).xyzx,(r7).wwww,(r8).xyzx);r7.xyz=nativeValue28.xyz;
vec4 nativeValue29=uintBitsToFloat(uvec4(greaterThanEqual((r3).wwww,uintBitsToFloat(uvec4(0x00000000u,0x3d99999au,0x3f666666u,0x3f800000u))))*0xffffffffu);r8.xyzw=nativeValue29.xyzw;
vec4 nativeValue30=uintBitsToFloat((floatBitsToUint((r8).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r8.xyzw=nativeValue30.xyzw;
vec4 nativeValue31=((r8).yzwy)+((r8).xyzx);r8.xyz=nativeValue31.xyz;
vec4 nativeValue32=((r8).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r8.xyz=nativeValue32.xyz;
vec4 nativeValue33=((r8).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r8.xyz=nativeValue33.xyz;
vec4 nativeValue34=fract((r8).xyzx);r8.xyz=nativeValue34.xyz;
vec4 nativeValue35=((r7).xyzx)*((r8).xyzx);r7.xyz=nativeValue35.xyz;
vec4 nativeValue36=((r7).xyxx)+((r7).xyxx);r7.xy=nativeValue36.xy;
vec4 nativeValue37=((r7).yyyy)+((r7).xxxx);r7.x=nativeValue37.x;
vec4 nativeValue38=sourceSat(fma((r7).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r7).xxxx));r7.x=nativeValue38.x;
vec4 nativeValue39=((r0).yyyy)*((r7).xxxx);r5.w=nativeValue39.w;
vec4 nativeValue40=uintBitsToFloat(uvec4(greaterThanEqual((r3).wwww,uintBitsToFloat(uvec4(0x00000000u,0x3dc5f959u,0x3f5b4e87u,0x3f800000u))))*0xffffffffu);r7.xyzw=nativeValue40.xyzw;
vec4 nativeValue41=uintBitsToFloat((floatBitsToUint((r7).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r7.xyzw=nativeValue41.xyzw;
vec4 nativeValue42=((r7).yzwy)+((r7).xyzx);r7.xyz=nativeValue42.xyz;
vec4 nativeValue43=((r7).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r7.xyz=nativeValue43.xyz;
vec4 nativeValue44=((r7).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r7.xyz=nativeValue44.xyz;
vec4 nativeValue45=fract((r7).xyzx);r7.xyz=nativeValue45.xyz;
vec4 nativeValue46=((r7).xyxx)+((r7).xyxx);r7.xy=nativeValue46.xy;
vec4 nativeValue47=((r7).yyyy)+((r7).xxxx);r0.y=nativeValue47.y;
vec4 nativeValue48=fma((r7).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r0).yyyy);r0.y=nativeValue48.y;
vec4 nativeValue49=((r7).wwww)+((r0).yyyy);r0.y=nativeValue49.y;
vec4 nativeValue50=sourceMin((r0).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r7.x=nativeValue50.x;
vec4 nativeValue51=uintBitsToFloat(uvec4(greaterThanEqual((r6).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x3e23d70au,0x3f800000u,0x00000000u))))*0xffffffffu);r8.xyz=nativeValue51.xyz;
vec4 nativeValue52=uintBitsToFloat((floatBitsToUint((r8).xyxz))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x3f800000u)))));r8.xyw=nativeValue52.xyw;
vec4 nativeValue53=((r8).ywwy)+((r8).xywx);r8.xyz=nativeValue53.xyz;
vec4 nativeValue54=((r8).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r8.xyz=nativeValue54.xyz;
vec4 nativeValue55=((r8).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r8.xyz=nativeValue55.xyz;
vec4 nativeValue56=fract((r8).xyzx);r8.xyz=nativeValue56.xyz;
vec4 nativeValue57=((r0).zzwz)*((r8).xxyx);r0.yz=nativeValue57.yz;
vec4 nativeValue58=((r0).yyzy)*(uintBitsToFloat(uvec4(0x00000000u,0x40000000u,0x40000000u,0x00000000u)));r0.yz=nativeValue58.yz;
vec4 nativeValue59=((r0).zzzz)+((r0).yyyy);r0.y=nativeValue59.y;
vec4 nativeValue60=fma((r8).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r0).yyyy);r0.y=nativeValue60.y;
vec4 nativeValue61=fma((r8).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r0).yyyy);r0.y=nativeValue61.y;
vec4 nativeValue62=sourceMin((r0).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue62.y;
vec4 nativeValue63=((r0).yyyy)+(uintBitsToFloat(uvec4(0x00000000u,0x80000000u,0xbf000000u,0x00000000u)));r0.yz=nativeValue63.yz;
vec4 nativeValue64=sourceSat(((r0).yyzy)+((r0).yyzy));r0.yz=nativeValue64.yz;
vec4 nativeValue65=((r0).yzyz)*(uintBitsToFloat(uvec4(0xc1980000u,0xbf60bb80u,0xc15fc3bcu,0xbe919daau)));r8.xyzw=nativeValue65.xyzw;
vec4 nativeValue66=((r0).yyzy)*(uintBitsToFloat(uvec4(0x00000000u,0xc0480ce5u,0xbd71af3au,0x00000000u)));r0.yz=nativeValue66.yz;
vec4 nativeValue67=vec4(dot((uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x00000000u))).xy,((r8).xyxx).xy));r9.x=nativeValue67.x;
vec4 nativeValue68=vec4(dot((uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x00000000u))).xy,((r8).zwzz).xy));r9.y=nativeValue68.y;
vec4 nativeValue69=vec4(dot((uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x00000000u))).xy,((r0).yzyy).xy));r9.z=nativeValue69.z;
vec4 nativeValue70=((r9).xyzx)+(uintBitsToFloat(uvec4(0x41a00000u,0x41645d18u,0x404cccd1u,0x00000000u)));r8.xyz=nativeValue70.xyz;
vec4 nativeValue71=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000007u,0x00000007u,0x00000007u,0x00000007u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).xxxx));r0.x=nativeValue71.x;
vec4 nativeValue72=uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u));r6.w=nativeValue72.w;
uint nativeUavAddress73=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress73<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress73]=(r6).wwxy;
vec4 nativeValue74=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r9.xyzw=nativeValue74.xyzw;
uint nativeUavAddress75=(floatBitsToUint((r9).xxxx)).x;
if(nativeUavAddress75<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress75]=(r1).xyzw;
uint nativeUavAddress76=(floatBitsToUint((r9).yyyy)).x;
if(nativeUavAddress76<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress76]=(r2).xyzw;
vec4 nativeValue77=(r3).xxxx;r8.w=nativeValue77.w;
uint nativeUavAddress78=(floatBitsToUint((r9).zzzz)).x;
if(nativeUavAddress78<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress78]=(r8).xyzw;
vec4 nativeValue79=(r3).yyyy;r5.x=nativeValue79.x;
vec4 nativeValue80=(r6).yyyy;r5.z=nativeValue80.z;
uint nativeUavAddress81=(floatBitsToUint((r9).wwww)).x;
if(nativeUavAddress81<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress81]=(r5).xyzw;
vec4 nativeValue82=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000005u,0x00000006u,0x00000000u)))));r0.yz=nativeValue82.yz;
vec4 nativeValue83=(r3).zzzz;r7.y=nativeValue83.y;
vec4 nativeValue84=(r4).yyyz;r7.zw=nativeValue84.zw;
uint nativeUavAddress85=(floatBitsToUint((r0).yyyy)).x;
if(nativeUavAddress85<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress85]=(r7).xyzw;
vec4 nativeValue86=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r4.yzw=nativeValue86.yzw;
uint nativeUavAddress87=(floatBitsToUint((r0).zzzz)).x;
if(nativeUavAddress87<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress87]=(r4).xyzw;
}
return;
}

void main(){d2SourceCompute();}
