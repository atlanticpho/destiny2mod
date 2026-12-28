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
vec4 nativeValue10=sourceLoad_t0(floatBitsToUint((r0).zzzz)).zwxy;r3.xyzw=nativeValue10.xyzw;
vec4 nativeValue11=sourceLoad_t0(floatBitsToUint((r0).wwww)).zxyw;r4.xyz=nativeValue11.xyz;
vec4 nativeValue12=sourceSat((r1).wwww);r0.y=nativeValue12.y;
vec4 nativeValue13=fma((r0).yyyy,uintBitsToFloat(uvec4(0xbf8efffcu,0xc0477ffeu,0xbea52935u,0x00000000u)),uintBitsToFloat(uvec4(0x404f0000u,0x3f800000u,0xbf2d6b66u,0x00000000u)));r5.xyz=nativeValue13.xyz;
vec4 nativeValue14=((r0).yyyy)*((r0).yyyy);r0.z=nativeValue14.z;
vec4 nativeValue15=sourceSat(fma((r5).xxxx,(r0).zzzz,(r5).yyyy));r0.w=nativeValue15.w;
vec4 nativeValue16=((r0).wwww)+(uintBitsToFloat(uvec4(0x80000000u,0xbf000000u,0x00000000u,0x00000000u)));r5.xy=nativeValue16.xy;
vec4 nativeValue17=sourceSat(((r5).xyxx)+((r5).xyxx));r5.xy=nativeValue17.xy;
vec4 nativeValue18=((r5).xyxx)*(uintBitsToFloat(uvec4(0x3f7d70a4u,0x40800000u,0x00000000u,0x00000000u)));r5.xy=nativeValue18.xy;
vec4 nativeValue19=vec4(dot((uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x00000000u))).xy,((r5).xyxx).xy));r0.w=nativeValue19.w;
vec4 nativeValue20=((r0).wwww)+(uintBitsToFloat(uvec4(0x3c23d70au,0x3c23d70au,0x3c23d70au,0x3c23d70au)));r6.y=nativeValue20.y;
vec4 nativeValue21=sourceSat((r3).yyyy);r0.w=nativeValue21.w;
vec4 nativeValue22=((r0).wwww)*(uintBitsToFloat(uvec4(0x3f53bd06u,0x3f53bd06u,0x3f53bd06u,0x3f53bd06u)));r5.x=nativeValue22.x;
vec4 nativeValue23=fma((r0).wwww,uintBitsToFloat(uvec4(0xbf96217du,0xbf96217du,0xbf96217du,0xbf96217du)),uintBitsToFloat(uvec4(0x3fac42fau,0x3fac42fau,0x3fac42fau,0x3fac42fau)));r5.y=nativeValue23.y;
vec4 nativeValue24=((r0).wwww)*((r0).wwww);r0.w=nativeValue24.w;
vec4 nativeValue25=fma((r5).yyyy,(r0).wwww,(r5).xxxx);r0.w=nativeValue25.w;
vec4 nativeValue26=sourceMin((r0).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.w=nativeValue26.w;
vec4 nativeValue27=fma((r0).wwww,uintBitsToFloat(uvec4(0x3b83126eu,0x3b83126eu,0x3b83126eu,0x3b83126eu)),uintBitsToFloat(uvec4(0x3c03126fu,0x3c03126fu,0x3c03126fu,0x3c03126fu)));r0.w=nativeValue27.w;
vec4 nativeValue28=fma((r5).zzzz,(r0).zzzz,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r5.x=nativeValue28.x;
vec4 nativeValue29=fma((r5).xxxx,uintBitsToFloat(uvec4(0x3f7fbe77u,0x3f7fbe77u,0x3f7fbe77u,0x3f7fbe77u)),uintBitsToFloat(uvec4(0x3a83126fu,0x3a83126fu,0x3a83126fu,0x3a83126fu)));r5.x=nativeValue29.x;
vec4 nativeValue30=((r0).wwww)*((r5).xxxx);r0.w=nativeValue30.w;
vec4 nativeValue31=sourceSat(fma((C_cb0[2]).yyyy,uintBitsToFloat(uvec4(0x3e4ccccdu,0x3e4ccccdu,0x3e4ccccdu,0x3e4ccccdu)),uintBitsToFloat(uvec4(0xbf19999au,0xbf19999au,0xbf19999au,0xbf19999au))));r5.x=nativeValue31.x;
vec4 nativeValue32=fma((r5).xxxx,uintBitsToFloat(uvec4(0x3f400000u,0x3f400000u,0x3f400000u,0x3f400000u)),uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)));r5.x=nativeValue32.x;
vec4 nativeValue33=((r0).wwww)*((r5).xxxx);r6.z=nativeValue33.z;
vec4 nativeValue34=fma((r0).yyyy,uintBitsToFloat(uvec4(0xc4a6ce84u,0x436dbdc8u,0xbe5b877bu,0x00000000u)),uintBitsToFloat(uvec4(0x4368a68bu,0xc2ed5db0u,0x3f31fea8u,0x00000000u)));r5.xyz=nativeValue34.xyz;
vec4 nativeValue35=fma((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x413a2ed0u,0xbf49729bu,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0x3f787f02u,0x3e9caba4u,0x00000000u)));r7.xyz=nativeValue35.xyz;
vec4 nativeValue36=fma((r5).xyzx,(r0).zzzz,(r7).xyzx);r5.xyz=nativeValue36.xyz;
vec4 nativeValue37=uintBitsToFloat(uvec4(greaterThanEqual((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3e051eb8u,0x3e8a3d71u,0x3f800000u))))*0xffffffffu);r7.xyzw=nativeValue37.xyzw;
vec4 nativeValue38=uintBitsToFloat((floatBitsToUint((r7).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r7.xyzw=nativeValue38.xyzw;
vec4 nativeValue39=((r7).yyzw)+((r7).xxyz);r0.yzw=nativeValue39.yzw;
vec4 nativeValue40=((r0).yyzw)+(uintBitsToFloat(uvec4(0x00000000u,0x358637bdu,0x358637bdu,0x358637bdu)));r0.yzw=nativeValue40.yzw;
vec4 nativeValue41=((r0).yyzw)*(uintBitsToFloat(uvec4(0x00000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r0.yzw=nativeValue41.yzw;
vec4 nativeValue42=fract((r0).yyzw);r0.yzw=nativeValue42.yzw;
vec4 nativeValue43=((r5).xxyz)*((r0).yyzw);r0.yzw=nativeValue43.yzw;
vec4 nativeValue44=((r0).yyzy)+((r0).yyzy);r0.yz=nativeValue44.yz;
vec4 nativeValue45=((r0).zzzz)+((r0).yyyy);r0.y=nativeValue45.y;
vec4 nativeValue46=sourceSat(fma((r0).wwww,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r0).yyyy));r0.y=nativeValue46.y;
vec4 nativeValue47=((r0).yyyy)+(uintBitsToFloat(uvec4(0x00000000u,0x80000000u,0xbf000000u,0x00000000u)));r0.yz=nativeValue47.yz;
vec4 nativeValue48=sourceSat(((r0).yyzy)+((r0).yyzy));r0.yz=nativeValue48.yz;
vec4 nativeValue49=((r0).yyzy)*(uintBitsToFloat(uvec4(0x00000000u,0x42c80000u,0x44610000u,0x00000000u)));r0.yz=nativeValue49.yz;
vec4 nativeValue50=vec4(dot((uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x00000000u))).xy,((r0).yzyy).xy));r6.w=nativeValue50.w;
vec4 nativeValue51=sourceSat((r4).yyyy);r0.y=nativeValue51.y;
vec4 nativeValue52=fma((r0).yyyy,uintBitsToFloat(uvec4(0x3f000000u,0x48f0f0f1u,0x3f000011u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0xc870f0e1u,0x3effffdeu,0x00000000u)));r5.xyz=nativeValue52.xyz;
vec4 nativeValue53=uintBitsToFloat(uvec4(greaterThanEqual((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3f000000u,0x3f000011u,0x3f800000u))))*0xffffffffu);r7.xyzw=nativeValue53.xyzw;
vec4 nativeValue54=uintBitsToFloat((floatBitsToUint((r7).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r7.xyzw=nativeValue54.xyzw;
vec4 nativeValue55=((r7).yyzw)+((r7).xxyz);r0.yzw=nativeValue55.yzw;
vec4 nativeValue56=((r0).yyzw)+(uintBitsToFloat(uvec4(0x00000000u,0x358637bdu,0x358637bdu,0x358637bdu)));r0.yzw=nativeValue56.yzw;
vec4 nativeValue57=((r0).yyzw)*(uintBitsToFloat(uvec4(0x00000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r0.yzw=nativeValue57.yzw;
vec4 nativeValue58=fract((r0).yyzw);r0.yzw=nativeValue58.yzw;
vec4 nativeValue59=((r5).xxyz)*((r0).yyzw);r0.yzw=nativeValue59.yzw;
vec4 nativeValue60=((r0).yyzy)*(uintBitsToFloat(uvec4(0x00000000u,0x40000000u,0x40000000u,0x00000000u)));r0.yz=nativeValue60.yz;
vec4 nativeValue61=((r0).zzzz)+((r0).yyyy);r0.y=nativeValue61.y;
vec4 nativeValue62=fma((r0).wwww,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r0).yyyy);r0.y=nativeValue62.y;
vec4 nativeValue63=sourceSat(fma((r7).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r0).yyyy));r0.y=nativeValue63.y;
vec4 nativeValue64=fma((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0xbe859dddu,0xbd0ca70eu,0x00000000u)),uintBitsToFloat(uvec4(0x3f800000u,0x3f0c64aau,0x3dde5109u,0x00000000u)));r5.xyz=nativeValue64.xyz;
vec4 nativeValue65=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000006u,0x00000006u,0x00000006u,0x00000006u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).xxxx));r0.x=nativeValue65.x;
uint nativeUavAddress66=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress66<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress66]=(r1).xyzw;
vec4 nativeValue67=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r1.xyzw=nativeValue67.xyzw;
uint nativeUavAddress68=(floatBitsToUint((r1).xxxx)).x;
if(nativeUavAddress68<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress68]=(r2).xyzw;
vec4 nativeValue69=(r3).zzzz;r5.w=nativeValue69.w;
uint nativeUavAddress70=(floatBitsToUint((r1).yyyy)).x;
if(nativeUavAddress70<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress70]=(r5).xyzw;
vec4 nativeValue71=(r3).wwww;r6.x=nativeValue71.x;
uint nativeUavAddress72=(floatBitsToUint((r1).zzzz)).x;
if(nativeUavAddress72<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress72]=(r6).xyzw;
vec4 nativeValue73=(r4).yyyz;r3.zw=nativeValue73.zw;
uint nativeUavAddress74=(floatBitsToUint((r1).wwww)).x;
if(nativeUavAddress74<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress74]=(r3).xyzw;
vec4 nativeValue75=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000005u,0x00000005u,0x00000005u,0x00000005u)))));r0.y=nativeValue75.y;
vec4 nativeValue76=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r4.yzw=nativeValue76.yzw;
uint nativeUavAddress77=(floatBitsToUint((r0).yyyy)).x;
if(nativeUavAddress77<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress77]=(r4).xyzw;
}
return;
}

void main(){d2SourceCompute();}
