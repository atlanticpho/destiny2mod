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
vec4 nativeValue9=sourceLoad_t0(floatBitsToUint((r0).zzzz)).zwxy;r3.xyzw=nativeValue9.xyzw;
vec4 nativeValue10=sourceSat((r3).yyyy);r4.x=nativeValue10.x;
vec4 nativeValue11=sourceSat((r1).wwww);r0.y=nativeValue11.y;
vec4 nativeValue12=fma((r0).yyyy,uintBitsToFloat(uvec4(0xc02cf916u,0xc393d1ceu,0x3e473e25u,0x3e0924afu)),uintBitsToFloat(uvec4(0x3f800000u,0x42a899c5u,0x3f92cd6cu,0xbf91248du)));r5.xyzw=nativeValue12.xyzw;
vec4 nativeValue13=uintBitsToFloat(uvec4(greaterThanEqual((r0).yyyy,uintBitsToFloat(uvec4(0x3ebd70a4u,0x00000000u,0x3e503687u,0x3f800000u))))*0xffffffffu);r6.xyzw=nativeValue13.xyzw;
vec4 nativeValue14=mix(uintBitsToFloat(uvec4(0x3f000008u,0x3f000008u,0x3f000008u,0x3f000008u)),uintBitsToFloat(uvec4(0x35000000u,0x35000000u,0x35000000u,0x35000000u)),notEqual(floatBitsToUint((r6).xxxx),uvec4(0u)));r0.z=nativeValue14.z;
vec4 nativeValue15=sourceSat(vec4(dot(((r0).zzzz).xy,((r5).xxxx).xy)));r0.z=nativeValue15.z;
vec4 nativeValue16=((r0).zzzz)*(uintBitsToFloat(uvec4(0x3e19999au,0x3e19999au,0x3e19999au,0x3e19999au)));r7.x=nativeValue16.x;
vec4 nativeValue17=fma((r4).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0xbfa34f72u,0xc051a7b9u)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x40634f72u,0x3f800000u)));r0.zw=nativeValue17.zw;
vec4 nativeValue18=((r4).xxxx)*((r4).xxxx);r5.x=nativeValue18.x;
vec4 nativeValue19=sourceSat(fma((r0).zzzz,(r5).xxxx,(r0).wwww));r0.z=nativeValue19.z;
vec4 nativeValue20=fma((r0).zzzz,uintBitsToFloat(uvec4(0x3d6147aeu,0x3d6147aeu,0x3d6147aeu,0x3d6147aeu)),uintBitsToFloat(uvec4(0x3ccccccdu,0x3ccccccdu,0x3ccccccdu,0x3ccccccdu)));r0.z=nativeValue20.z;
vec4 nativeValue21=fma((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0xc038290fu,0x4125846au,0xc0df417fu)),uintBitsToFloat(uvec4(0x00000000u,0x3fc49cedu,0x00000000u,0x40df417fu)));r8.xyzw=nativeValue21.xyzw;
vec4 nativeValue22=((r0).yyyy)*((r0).yyyy);r0.w=nativeValue22.w;
vec4 nativeValue23=((r0).wwww)*((r5).wwww);r5.x=nativeValue23.x;
vec4 nativeValue24=fma((r5).yyzy,(r0).wwww,(r8).xxyx);r5.yz=nativeValue24.yz;
vec4 nativeValue25=uintBitsToFloat((floatBitsToUint((r6).yzwy))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r6.xyz=nativeValue25.xyz;
vec4 nativeValue26=((r6).yzyy)+((r6).xyxx);r6.xy=nativeValue26.xy;
vec4 nativeValue27=((r6).xyxx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x00000000u,0x00000000u)));r6.xy=nativeValue27.xy;
vec4 nativeValue28=((r6).xyxx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x00000000u,0x00000000u)));r6.xy=nativeValue28.xy;
vec4 nativeValue29=fract((r6).xyxx);r6.xy=nativeValue29.xy;
vec4 nativeValue30=((r5).yyzy)*((r6).xxyx);r5.yz=nativeValue30.yz;
vec4 nativeValue31=((r5).yyzy)+((r5).yyzy);r5.yz=nativeValue31.yz;
vec4 nativeValue32=sourceSat(((r5).zzzz)+((r5).yyyy));r5.y=nativeValue32.y;
vec4 nativeValue33=((r0).zzzz)*((r5).yyyy);r0.z=nativeValue33.z;
vec4 nativeValue34=sourceSat(fma((C_cb0[4]).yyyy,uintBitsToFloat(uvec4(0x3e4ccccdu,0x3e4ccccdu,0x3e4ccccdu,0x3e4ccccdu)),uintBitsToFloat(uvec4(0xbf19999au,0xbf19999au,0xbf19999au,0xbf19999au))));r5.y=nativeValue34.y;
vec4 nativeValue35=fma((r5).yyyy,uintBitsToFloat(uvec4(0x3f59999au,0x3f59999au,0x3f59999au,0x3f59999au)),uintBitsToFloat(uvec4(0x3e19999au,0x3e19999au,0x3e19999au,0x3e19999au)));r5.y=nativeValue35.y;
vec4 nativeValue36=((r0).zzzz)*((r5).yyyy);r7.y=nativeValue36.y;
vec4 nativeValue37=uintBitsToFloat(uvec4(greaterThanEqual((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3dc5f959u,0x3f5b4e87u,0x3f800000u))))*0xffffffffu);r6.xyzw=nativeValue37.xyzw;
vec4 nativeValue38=uintBitsToFloat((floatBitsToUint((r6).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r6.xyzw=nativeValue38.xyzw;
vec4 nativeValue39=((r6).yyzw)+((r6).xxyz);r5.yzw=nativeValue39.yzw;
vec4 nativeValue40=((r5).yyzw)+(uintBitsToFloat(uvec4(0x00000000u,0x358637bdu,0x358637bdu,0x358637bdu)));r5.yzw=nativeValue40.yzw;
vec4 nativeValue41=((r5).yyzw)*(uintBitsToFloat(uvec4(0x00000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r5.yzw=nativeValue41.yzw;
vec4 nativeValue42=fract((r5).yyzw);r5.yzw=nativeValue42.yzw;
vec4 nativeValue43=((r8).zzzw)*((r5).yyyw);r5.yw=nativeValue43.yw;
vec4 nativeValue44=((r5).yyzy)+((r5).yyzy);r5.yz=nativeValue44.yz;
vec4 nativeValue45=((r5).zzzz)+((r5).yyyy);r0.z=nativeValue45.z;
vec4 nativeValue46=fma((r5).wwww,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r0).zzzz);r0.z=nativeValue46.z;
vec4 nativeValue47=sourceMin((r0).zzzz,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.z=nativeValue47.z;
vec4 nativeValue48=((r0).zzzz)*(uintBitsToFloat(uvec4(0x40400000u,0x40400000u,0x40400000u,0x40400000u)));r0.z=nativeValue48.z;
vec4 nativeValue49=sourceSat(fma((C_cb0[3]).xxxx,uintBitsToFloat(uvec4(0x3f8e38e3u,0x3f8e38e3u,0x3f8e38e3u,0x3f8e38e3u)),uintBitsToFloat(uvec4(0xbde38e2au,0xbde38e2au,0xbde38e2au,0xbde38e2au))));r5.y=nativeValue49.y;
vec4 nativeValue50=((r0).zzzz)*((r5).yyyy);r7.z=nativeValue50.z;
vec4 nativeValue51=fma((r0).yyyy,uintBitsToFloat(uvec4(0x3d76ea42u,0x46f3f28eu,0x4008e38fu,0x47afa4e1u)),uintBitsToFloat(uvec4(0xbf99b424u,0xc7b34d68u,0x00000000u,0xc6e5506eu)));r6.xyzw=nativeValue51.xyzw;
vec4 nativeValue52=fma((r6).xxxy,(r0).wwww,(r6).zzzw);r0.zw=nativeValue52.zw;
vec4 nativeValue53=uintBitsToFloat(uvec4(greaterThanEqual((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f75c28fu,0x3f800000u))))*0xffffffffu);r5.yzw=nativeValue53.yzw;
vec4 nativeValue54=uintBitsToFloat((floatBitsToUint((r5).yyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r5.yzw=nativeValue54.yzw;
vec4 nativeValue55=((r5).zzwz)+((r5).yyzy);r5.yz=nativeValue55.yz;
vec4 nativeValue56=((r5).yyzy)+(uintBitsToFloat(uvec4(0x00000000u,0x358637bdu,0x358637bdu,0x00000000u)));r5.yz=nativeValue56.yz;
vec4 nativeValue57=((r5).yyzy)*(uintBitsToFloat(uvec4(0x00000000u,0x3f000000u,0x3f000000u,0x00000000u)));r5.yz=nativeValue57.yz;
vec4 nativeValue58=fract((r5).yyzy);r5.yz=nativeValue58.yz;
vec4 nativeValue59=((r0).zzzw)*((r5).yyyz);r0.zw=nativeValue59.zw;
vec4 nativeValue60=((r0).zzzw)+((r0).zzzw);r0.zw=nativeValue60.zw;
vec4 nativeValue61=sourceSat(((r0).wwww)+((r0).zzzz));r0.z=nativeValue61.z;
vec4 nativeValue62=fma((r0).zzzz,uintBitsToFloat(uvec4(0x43f98000u,0x43f98000u,0x43f98000u,0x43f98000u)),uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r7.w=nativeValue62.w;
vec4 nativeValue63=sourceSat(fma((r0).yyyy,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r5).xxxx));r0.y=nativeValue63.y;
vec4 nativeValue64=fma((r0).yyyy,uintBitsToFloat(uvec4(0x3e5645e4u,0x3da06f26u,0xbf0531cau,0x00000000u)),uintBitsToFloat(uvec4(0x3e189efeu,0x3ddf8ca8u,0x3f800000u,0x00000000u)));r5.xyz=nativeValue64.xyz;
vec4 nativeValue65=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000007u,0x00000007u,0x00000007u,0x00000007u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).xxxx));r0.x=nativeValue65.x;
vec4 nativeValue66=uintBitsToFloat(uvec4(0x00000000u,0x3e800000u,0x00000000u,0x00000000u));r4.yz=nativeValue66.yz;
uint nativeUavAddress67=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress67<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress67]=(r4).yyxz;
vec4 nativeValue68=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r6.xyzw=nativeValue68.xyzw;
uint nativeUavAddress69=(floatBitsToUint((r6).xxxx)).x;
if(nativeUavAddress69<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress69]=(r1).xyzw;
uint nativeUavAddress70=(floatBitsToUint((r6).yyyy)).x;
if(nativeUavAddress70<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress70]=(r2).xyzw;
vec4 nativeValue71=(r3).zzzz;r5.w=nativeValue71.w;
uint nativeUavAddress72=(floatBitsToUint((r6).zzzz)).x;
if(nativeUavAddress72<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress72]=(r5).xyzw;
vec4 nativeValue73=(r3).wwww;r4.w=nativeValue73.w;
uint nativeUavAddress74=(floatBitsToUint((r6).wwww)).x;
if(nativeUavAddress74<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress74]=(r4).xzwx;
vec4 nativeValue75=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000005u,0x00000006u,0x00000000u)))));r0.yz=nativeValue75.yz;
uint nativeUavAddress76=(floatBitsToUint((r0).yyyy)).x;
if(nativeUavAddress76<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress76]=(r7).xyzw;
vec4 nativeValue77=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r3.zw=nativeValue77.zw;
uint nativeUavAddress78=(floatBitsToUint((r0).zzzz)).x;
if(nativeUavAddress78<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress78]=(r3).xyzw;
}
return;
}

void main(){d2SourceCompute();}
