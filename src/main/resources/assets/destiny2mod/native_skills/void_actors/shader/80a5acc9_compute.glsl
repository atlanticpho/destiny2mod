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
vec4 nativeValue6=uintBitsToFloat((floatBitsToUint((r0).zzzz))+(floatBitsToUint((r0).yyyy)));r0.y=nativeValue6.y;
vec4 nativeValue7=sourceLoad_t0(floatBitsToUint((r0).yyyy)).xyzw;r1.xyzw=nativeValue7.xyzw;
vec4 nativeValue8=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000001u,0x00000002u,0x00000003u)))));r0.yzw=nativeValue8.yzw;
vec4 nativeValue9=sourceLoad_t0(floatBitsToUint((r0).yyyy)).xyzw;r2.xyzw=nativeValue9.xyzw;
vec4 nativeValue10=sourceLoad_t0(floatBitsToUint((r0).zzzz)).xyzw;r3.xyzw=nativeValue10.xyzw;
vec4 nativeValue11=sourceLoad_t0(floatBitsToUint((r0).wwww)).yzxw;r4.z=nativeValue11.z;
vec4 nativeValue12=sourceSat((r3).wwww);r5.x=nativeValue12.x;
vec4 nativeValue13=sourceSat((r1).wwww);r0.y=nativeValue13.y;
vec4 nativeValue14=fma((r0).yyyy,uintBitsToFloat(uvec4(0xbfb0f55eu,0xc393d1ceu,0x3e473e25u,0x3e0924afu)),uintBitsToFloat(uvec4(0x3f800000u,0x42a899c5u,0x3f92cd6cu,0xbf91248du)));r6.xyzw=nativeValue14.xyzw;
vec4 nativeValue15=uintBitsToFloat(uvec4(greaterThanEqual((r0).yyyy,uintBitsToFloat(uvec4(0x3f392c5au,0x00000000u,0x3e503687u,0x3f800000u))))*0xffffffffu);r7.xyzw=nativeValue15.xyzw;
vec4 nativeValue16=mix(uintBitsToFloat(uvec4(0x3f000008u,0x3f000008u,0x3f000008u,0x3f000008u)),uintBitsToFloat(uvec4(0x35000000u,0x35000000u,0x35000000u,0x35000000u)),notEqual(floatBitsToUint((r7).xxxx),uvec4(0u)));r0.z=nativeValue16.z;
vec4 nativeValue17=sourceSat(vec4(dot(((r0).zzzz).xy,((r6).xxxx).xy)));r0.z=nativeValue17.z;
vec4 nativeValue18=((r0).zzzz)*(uintBitsToFloat(uvec4(0x3ea147aeu,0x3ea147aeu,0x3ea147aeu,0x3ea147aeu)));r8.x=nativeValue18.x;
vec4 nativeValue19=fma((r5).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0xbfa34f72u,0xc051a7b9u)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x40634f72u,0x3f800000u)));r0.zw=nativeValue19.zw;
vec4 nativeValue20=((r5).xxxx)*((r5).xxxx);r6.x=nativeValue20.x;
vec4 nativeValue21=sourceSat(fma((r0).zzzz,(r6).xxxx,(r0).wwww));r0.z=nativeValue21.z;
vec4 nativeValue22=fma((r0).zzzz,uintBitsToFloat(uvec4(0x3d6147aeu,0x3d6147aeu,0x3d6147aeu,0x3d6147aeu)),uintBitsToFloat(uvec4(0x3ccccccdu,0x3ccccccdu,0x3ccccccdu,0x3ccccccdu)));r0.z=nativeValue22.z;
vec4 nativeValue23=fma((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0xc038290fu,0x4125846au,0xc0df417fu)),uintBitsToFloat(uvec4(0x00000000u,0x3fc49cedu,0x00000000u,0x40df417fu)));r9.xyzw=nativeValue23.xyzw;
vec4 nativeValue24=((r0).yyyy)*((r0).yyyy);r0.w=nativeValue24.w;
vec4 nativeValue25=((r0).wwww)*((r6).wwww);r6.x=nativeValue25.x;
vec4 nativeValue26=fma((r6).yyzy,(r0).wwww,(r9).xxyx);r6.yz=nativeValue26.yz;
vec4 nativeValue27=uintBitsToFloat((floatBitsToUint((r7).yzwy))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r7.xyz=nativeValue27.xyz;
vec4 nativeValue28=((r7).yzyy)+((r7).xyxx);r7.xy=nativeValue28.xy;
vec4 nativeValue29=((r7).xyxx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x00000000u,0x00000000u)));r7.xy=nativeValue29.xy;
vec4 nativeValue30=((r7).xyxx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x00000000u,0x00000000u)));r7.xy=nativeValue30.xy;
vec4 nativeValue31=fract((r7).xyxx);r7.xy=nativeValue31.xy;
vec4 nativeValue32=((r6).yyzy)*((r7).xxyx);r6.yz=nativeValue32.yz;
vec4 nativeValue33=((r6).yyzy)+((r6).yyzy);r6.yz=nativeValue33.yz;
vec4 nativeValue34=sourceSat(((r6).zzzz)+((r6).yyyy));r6.y=nativeValue34.y;
vec4 nativeValue35=((r0).zzzz)*((r6).yyyy);r0.z=nativeValue35.z;
vec4 nativeValue36=sourceSat(fma((C_cb0[2]).yyyy,uintBitsToFloat(uvec4(0x3e4ccccdu,0x3e4ccccdu,0x3e4ccccdu,0x3e4ccccdu)),uintBitsToFloat(uvec4(0xbf19999au,0xbf19999au,0xbf19999au,0xbf19999au))));r6.y=nativeValue36.y;
vec4 nativeValue37=fma((r6).yyyy,uintBitsToFloat(uvec4(0x3f59999au,0x3f59999au,0x3f59999au,0x3f59999au)),uintBitsToFloat(uvec4(0x3e19999au,0x3e19999au,0x3e19999au,0x3e19999au)));r6.y=nativeValue37.y;
vec4 nativeValue38=((r0).zzzz)*((r6).yyyy);r8.y=nativeValue38.y;
vec4 nativeValue39=uintBitsToFloat(uvec4(greaterThanEqual((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3dc5f959u,0x3f5b4e87u,0x3f800000u))))*0xffffffffu);r7.xyzw=nativeValue39.xyzw;
vec4 nativeValue40=uintBitsToFloat((floatBitsToUint((r7).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r7.xyzw=nativeValue40.xyzw;
vec4 nativeValue41=((r7).yyzw)+((r7).xxyz);r6.yzw=nativeValue41.yzw;
vec4 nativeValue42=((r6).yyzw)+(uintBitsToFloat(uvec4(0x00000000u,0x358637bdu,0x358637bdu,0x358637bdu)));r6.yzw=nativeValue42.yzw;
vec4 nativeValue43=((r6).yyzw)*(uintBitsToFloat(uvec4(0x00000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r6.yzw=nativeValue43.yzw;
vec4 nativeValue44=fract((r6).yyzw);r6.yzw=nativeValue44.yzw;
vec4 nativeValue45=((r9).zzzw)*((r6).yyyw);r6.yw=nativeValue45.yw;
vec4 nativeValue46=((r6).yyzy)+((r6).yyzy);r6.yz=nativeValue46.yz;
vec4 nativeValue47=((r6).zzzz)+((r6).yyyy);r0.z=nativeValue47.z;
vec4 nativeValue48=fma((r6).wwww,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r0).zzzz);r0.z=nativeValue48.z;
vec4 nativeValue49=sourceMin((r0).zzzz,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.z=nativeValue49.z;
vec4 nativeValue50=((r0).zzzz)+((r0).zzzz);r0.z=nativeValue50.z;
vec4 nativeValue51=sourceSat((C_cb0[2]).wwww);r6.y=nativeValue51.y;
vec4 nativeValue52=fma((r6).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x4002c858u,0x3d3215fdu)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0xc04590b4u,0x3f800000u)));r6.zw=nativeValue52.zw;
vec4 nativeValue53=((r6).yyyy)*((r6).yyyy);r6.y=nativeValue53.y;
vec4 nativeValue54=sourceSat(fma((r6).zzzz,(r6).yyyy,(r6).wwww));r6.y=nativeValue54.y;
vec4 nativeValue55=((r0).zzzz)*((r6).yyyy);r8.z=nativeValue55.z;
vec4 nativeValue56=fma((r0).yyyy,uintBitsToFloat(uvec4(0xc544c000u,0x40232c1bu,0x4008e38fu,0x3f241744u)),uintBitsToFloat(uvec4(0x43be5555u,0xc0854439u,0x00000000u,0x3f795a08u)));r7.xyzw=nativeValue56.xyzw;
vec4 nativeValue57=fma((r7).xxxy,(r0).wwww,(r7).zzzw);r0.zw=nativeValue57.zw;
vec4 nativeValue58=uintBitsToFloat(uvec4(greaterThanEqual((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3daaaa7eu,0x3f800000u))))*0xffffffffu);r6.yzw=nativeValue58.yzw;
vec4 nativeValue59=uintBitsToFloat((floatBitsToUint((r6).yyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r6.yzw=nativeValue59.yzw;
vec4 nativeValue60=((r6).zzwz)+((r6).yyzy);r6.yz=nativeValue60.yz;
vec4 nativeValue61=((r6).yyzy)+(uintBitsToFloat(uvec4(0x00000000u,0x358637bdu,0x358637bdu,0x00000000u)));r6.yz=nativeValue61.yz;
vec4 nativeValue62=((r6).yyzy)*(uintBitsToFloat(uvec4(0x00000000u,0x3f000000u,0x3f000000u,0x00000000u)));r6.yz=nativeValue62.yz;
vec4 nativeValue63=fract((r6).yyzy);r6.yz=nativeValue63.yz;
vec4 nativeValue64=((r0).zzzw)*((r6).yyyz);r0.zw=nativeValue64.zw;
vec4 nativeValue65=((r0).zzzw)+((r0).zzzw);r0.zw=nativeValue65.zw;
vec4 nativeValue66=sourceSat(((r0).wwww)+((r0).zzzz));r0.z=nativeValue66.z;
vec4 nativeValue67=fma((r0).zzzz,uintBitsToFloat(uvec4(0x43790000u,0x43790000u,0x43790000u,0x43790000u)),uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r8.w=nativeValue67.w;
vec4 nativeValue68=sourceSat(fma((r0).yyyy,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r6).xxxx));r0.y=nativeValue68.y;
vec4 nativeValue69=fma((r0).yyyy,uintBitsToFloat(uvec4(0x3e5645e4u,0x3da06f26u,0xbf0531cau,0x00000000u)),uintBitsToFloat(uvec4(0x3e189efeu,0x3ddf8ca8u,0x3f800000u,0x00000000u)));r6.xyz=nativeValue69.xyz;
vec4 nativeValue70=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000007u,0x00000007u,0x00000007u,0x00000007u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).xxxx));r0.x=nativeValue70.x;
vec4 nativeValue71=uintBitsToFloat(uvec4(0x00000000u,0x3e800000u,0x00000000u,0x00000000u));r5.yz=nativeValue71.yz;
uint nativeUavAddress72=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress72<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress72]=(r5).yyxz;
vec4 nativeValue73=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r7.xyzw=nativeValue73.xyzw;
uint nativeUavAddress74=(floatBitsToUint((r7).xxxx)).x;
if(nativeUavAddress74<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress74]=(r1).xyzw;
uint nativeUavAddress75=(floatBitsToUint((r7).yyyy)).x;
if(nativeUavAddress75<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress75]=(r2).xyzw;
vec4 nativeValue76=(r3).xxxx;r6.w=nativeValue76.w;
uint nativeUavAddress77=(floatBitsToUint((r7).zzzz)).x;
if(nativeUavAddress77<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress77]=(r6).xyzw;
vec4 nativeValue78=(r3).yyyy;r5.w=nativeValue78.w;
uint nativeUavAddress79=(floatBitsToUint((r7).wwww)).x;
if(nativeUavAddress79<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress79]=(r5).xzwx;
vec4 nativeValue80=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000005u,0x00000006u,0x00000000u)))));r0.yz=nativeValue80.yz;
uint nativeUavAddress81=(floatBitsToUint((r0).yyyy)).x;
if(nativeUavAddress81<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress81]=(r8).xyzw;
vec4 nativeValue82=(r3).zwzz;r4.xy=nativeValue82.xy;
vec4 nativeValue83=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r4.w=nativeValue83.w;
uint nativeUavAddress84=(floatBitsToUint((r0).zzzz)).x;
if(nativeUavAddress84<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress84]=(r4).xyzw;
}
return;
}

void main(){d2SourceCompute();}
