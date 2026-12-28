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
vec4 nativeValue5=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000003u,0x00000003u,0x00000003u,0x00000003u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).yyyy));r0.y=nativeValue5.y;
vec4 nativeValue6=sourceLoad_t0(floatBitsToUint((r0).yyyy)).xyzw;r1.xyzw=nativeValue6.xyzw;
vec4 nativeValue7=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000001u,0x00000002u,0x00000000u)))));r0.yz=nativeValue7.yz;
vec4 nativeValue8=sourceLoad_t0(floatBitsToUint((r0).yyyy)).xyzw;r2.xyzw=nativeValue8.xyzw;
vec4 nativeValue9=sourceLoad_t0(floatBitsToUint((r0).zzzz)).xyzw;r3.xyzw=nativeValue9.xyzw;
vec4 nativeValue10=sourceSat(fma((r1).wwww,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u))));r0.y=nativeValue10.y;
vec4 nativeValue11=fma((r0).yyyy,uintBitsToFloat(uvec4(0x3ee66666u,0x3ee66666u,0x3ee66666u,0x3ee66666u)),uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)));r4.w=nativeValue11.w;
vec4 nativeValue12=sourceSat((r3).wwww);r0.y=nativeValue12.y;
vec4 nativeValue13=fma((r0).yyyy,uintBitsToFloat(uvec4(0xbfbbb0f7u,0xc051a7b9u,0x3ec1ced1u,0x40b90b20u)),uintBitsToFloat(uvec4(0x406f8039u,0x3f800000u,0x00000000u,0xc0990b20u)));r5.xyzw=nativeValue13.xyzw;
vec4 nativeValue14=((r0).yyyy)*((r0).yyyy);r0.z=nativeValue14.z;
vec4 nativeValue15=sourceSat(fma((r5).xxxx,(r0).zzzz,(r5).yyyy));r0.z=nativeValue15.z;
vec4 nativeValue16=fma((r0).zzzz,uintBitsToFloat(uvec4(0x3b449ba8u,0x3b449ba8u,0x3b449ba8u,0x3b449ba8u)),uintBitsToFloat(uvec4(0x3ba3d70au,0x3ba3d70au,0x3ba3d70au,0x3ba3d70au)));r0.z=nativeValue16.z;
vec4 nativeValue17=sourceSat((r2).wwww);r0.w=nativeValue17.w;
vec4 nativeValue18=fma((r0).wwww,uintBitsToFloat(uvec4(0xc5188bbfu,0xbc48eef2u,0x00000000u,0xc0158816u)),uintBitsToFloat(uvec4(0x43ab79ffu,0x3f9113f0u,0x00000000u,0x3f9b8e22u)));r6.xyzw=nativeValue18.xyzw;
vec4 nativeValue19=((r0).wwww)*((r0).wwww);r5.x=nativeValue19.x;
vec4 nativeValue20=fma((r6).xyxx,(r5).xxxx,(r6).zwzz);r6.xy=nativeValue20.xy;
vec4 nativeValue21=uintBitsToFloat(uvec4(greaterThanEqual((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x3dc5f959u,0x3f800000u,0x00000000u))))*0xffffffffu);r7.xyz=nativeValue21.xyz;
vec4 nativeValue22=uintBitsToFloat((floatBitsToUint((r7).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r7.xyz=nativeValue22.xyz;
vec4 nativeValue23=((r7).yyyz)+((r7).xxxy);r6.zw=nativeValue23.zw;
vec4 nativeValue24=((r6).zzzw)+(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x358637bdu,0x358637bdu)));r6.zw=nativeValue24.zw;
vec4 nativeValue25=((r6).zzzw)*(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f000000u,0x3f000000u)));r6.zw=nativeValue25.zw;
vec4 nativeValue26=fract((r6).zzzw);r6.zw=nativeValue26.zw;
vec4 nativeValue27=((r6).xyxx)*((r6).zwzz);r6.xy=nativeValue27.xy;
vec4 nativeValue28=((r6).xyxx)+((r6).xyxx);r6.xy=nativeValue28.xy;
vec4 nativeValue29=sourceSat(((r6).yyyy)+((r6).xxxx));r5.y=nativeValue29.y;
vec4 nativeValue30=fma((r5).yyyy,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)),uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r5.y=nativeValue30.y;
vec4 nativeValue31=((r0).zzzz)*((r5).yyyy);r0.z=nativeValue31.z;
vec4 nativeValue32=sourceSat(fma((C_cb0[4]).yyyy,uintBitsToFloat(uvec4(0x3e4ccccdu,0x3e4ccccdu,0x3e4ccccdu,0x3e4ccccdu)),uintBitsToFloat(uvec4(0xbf19999au,0xbf19999au,0xbf19999au,0xbf19999au))));r5.y=nativeValue32.y;
vec4 nativeValue33=fma((r5).yyyy,uintBitsToFloat(uvec4(0x3f266666u,0x3f266666u,0x3f266666u,0x3f266666u)),uintBitsToFloat(uvec4(0x3eb33333u,0x3eb33333u,0x3eb33333u,0x3eb33333u)));r5.y=nativeValue33.y;
vec4 nativeValue34=((r0).zzzz)*((r5).yyyy);r6.x=nativeValue34.x;
vec4 nativeValue35=fma((r0).wwww,uintBitsToFloat(uvec4(0xc5b6b81du,0x434350b6u,0xbf90d267u,0x00000000u)),uintBitsToFloat(uvec4(0x441a86d6u,0xc2c0eea1u,0x404b32a0u,0x00000000u)));r7.xyz=nativeValue35.xyz;
vec4 nativeValue36=fma((r0).wwww,uintBitsToFloat(uvec4(0xbea9ac9bu,0x412e2f62u,0xc03fb064u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0x3f24c500u,0x3f739bdcu,0x00000000u)));r8.xyz=nativeValue36.xyz;
vec4 nativeValue37=fma((r7).xyzx,(r5).xxxx,(r8).xyzx);r7.xyz=nativeValue37.xyz;
vec4 nativeValue38=uintBitsToFloat(uvec4(greaterThanEqual((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x3d8f5c29u,0x3e75c28fu,0x3f800000u))))*0xffffffffu);r8.xyzw=nativeValue38.xyzw;
vec4 nativeValue39=uintBitsToFloat((floatBitsToUint((r8).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r8.xyzw=nativeValue39.xyzw;
vec4 nativeValue40=((r8).yzwy)+((r8).xyzx);r8.xyz=nativeValue40.xyz;
vec4 nativeValue41=((r8).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r8.xyz=nativeValue41.xyz;
vec4 nativeValue42=((r8).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r8.xyz=nativeValue42.xyz;
vec4 nativeValue43=fract((r8).xyzx);r8.xyz=nativeValue43.xyz;
vec4 nativeValue44=((r7).xyzx)*((r8).xyzx);r7.xyz=nativeValue44.xyz;
vec4 nativeValue45=((r7).xyxx)+((r7).xyxx);r7.xy=nativeValue45.xy;
vec4 nativeValue46=((r7).yyyy)+((r7).xxxx);r0.z=nativeValue46.z;
vec4 nativeValue47=sourceSat(fma((r7).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r0).zzzz));r6.y=nativeValue47.y;
vec4 nativeValue48=uintBitsToFloat(uvec4(greaterThanEqual((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3f628f5cu,0x3f800000u,0x00000000u))))*0xffffffffu);r7.xyz=nativeValue48.xyz;
vec4 nativeValue49=uintBitsToFloat((floatBitsToUint((r7).xyxz))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x3f800000u)))));r7.xyw=nativeValue49.xyw;
vec4 nativeValue50=((r7).ywwy)+((r7).xywx);r7.xyz=nativeValue50.xyz;
vec4 nativeValue51=((r7).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r7.xyz=nativeValue51.xyz;
vec4 nativeValue52=((r7).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r7.xyz=nativeValue52.xyz;
vec4 nativeValue53=fract((r7).xyzx);r7.xyz=nativeValue53.xyz;
vec4 nativeValue54=((r5).zzwz)*((r7).xxyx);r0.yz=nativeValue54.yz;
vec4 nativeValue55=((r0).yyzy)*(uintBitsToFloat(uvec4(0x00000000u,0x40000000u,0x40000000u,0x00000000u)));r0.yz=nativeValue55.yz;
vec4 nativeValue56=((r0).zzzz)+((r0).yyyy);r0.y=nativeValue56.y;
vec4 nativeValue57=fma((r7).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r0).yyyy);r0.y=nativeValue57.y;
vec4 nativeValue58=sourceSat(fma((r7).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r0).yyyy));r0.y=nativeValue58.y;
vec4 nativeValue59=fma((r0).wwww,uintBitsToFloat(uvec4(0xc4d4c1bfu,0xbf7cff54u,0x3f1642d0u,0xc06c5d85u)),uintBitsToFloat(uvec4(0x43844470u,0x405418b9u,0x00000000u,0x3faf0939u)));r7.xyzw=nativeValue59.xyzw;
vec4 nativeValue60=fma((r7).xyxx,(r5).xxxx,(r7).zwzz);r5.xy=nativeValue60.xy;
vec4 nativeValue61=uintBitsToFloat(uvec4(greaterThanEqual((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x3de147aeu,0x3f800000u,0x00000000u))))*0xffffffffu);r7.xyz=nativeValue61.xyz;
vec4 nativeValue62=uintBitsToFloat((floatBitsToUint((r7).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r7.xyz=nativeValue62.xyz;
vec4 nativeValue63=((r7).yyyz)+((r7).xxxy);r0.zw=nativeValue63.zw;
vec4 nativeValue64=((r0).zzzw)+(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x358637bdu,0x358637bdu)));r0.zw=nativeValue64.zw;
vec4 nativeValue65=((r0).zzzw)*(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f000000u,0x3f000000u)));r0.zw=nativeValue65.zw;
vec4 nativeValue66=fract((r0).zzzw);r0.zw=nativeValue66.zw;
vec4 nativeValue67=((r5).xxxy)*((r0).zzzw);r0.zw=nativeValue67.zw;
vec4 nativeValue68=((r0).zzzw)+((r0).zzzw);r0.zw=nativeValue68.zw;
vec4 nativeValue69=sourceSat(((r0).wwww)+((r0).zzzz));r0.z=nativeValue69.z;
vec4 nativeValue70=fma((r0).yyyy,uintBitsToFloat(uvec4(0x42700000u,0x42700000u,0x42700000u,0x42700000u)),uintBitsToFloat(uvec4(0x41980000u,0x41980000u,0x41980000u,0x41980000u)));r0.y=nativeValue70.y;
vec4 nativeValue71=fma((r0).zzzz,(r0).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r6.z=nativeValue71.z;
vec4 nativeValue72=uintBitsToFloat((floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx))<<(floatBitsToUint(uintBitsToFloat(uvec4(0x00000002u,0x00000002u,0x00000002u,0x00000002u)))&uvec4(31u)));r0.y=nativeValue72.y;
vec4 nativeValue73=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint((r0).xxxx)));r0.x=nativeValue73.x;
uint nativeUavAddress74=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress74<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress74]=(r1).xyzw;
vec4 nativeValue75=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000001u,0x00000002u,0x00000003u)))));r0.yzw=nativeValue75.yzw;
uint nativeUavAddress76=(floatBitsToUint((r0).yyyy)).x;
if(nativeUavAddress76<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress76]=(r2).xyzw;
vec4 nativeValue77=(r3).xyzx;r4.xyz=nativeValue77.xyz;
uint nativeUavAddress78=(floatBitsToUint((r0).zzzz)).x;
if(nativeUavAddress78<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress78]=(r4).xyzw;
vec4 nativeValue79=(r3).wwww;r6.w=nativeValue79.w;
uint nativeUavAddress80=(floatBitsToUint((r0).wwww)).x;
if(nativeUavAddress80<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress80]=(r6).xyzw;
}
return;
}

void main(){d2SourceCompute();}
