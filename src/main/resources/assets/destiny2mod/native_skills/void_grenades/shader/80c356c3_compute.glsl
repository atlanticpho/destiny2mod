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
vec4 nativeValue5=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000003u,0x00000003u,0x00000003u,0x00000003u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).yyyy));r0.y=nativeValue5.y;
vec4 nativeValue6=sourceLoad_t0(floatBitsToUint((r0).yyyy)).xyzw;r1.xyzw=nativeValue6.xyzw;
vec4 nativeValue7=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000001u,0x00000002u,0x00000000u)))));r0.yz=nativeValue7.yz;
vec4 nativeValue8=sourceLoad_t0(floatBitsToUint((r0).yyyy)).xyzw;r2.xyzw=nativeValue8.xyzw;
vec4 nativeValue9=sourceLoad_t0(floatBitsToUint((r0).zzzz)).zwxy;r3.xyzw=nativeValue9.xyzw;
vec4 nativeValue10=sourceSat((r3).yyyy);r4.x=nativeValue10.x;
vec4 nativeValue11=sourceSat((r1).wwww);r0.y=nativeValue11.y;
vec4 nativeValue12=fma((r0).yyyy,uintBitsToFloat(uvec4(0xc0167c89u,0xbe534d27u,0xc393d1ceu,0x3e473e25u)),uintBitsToFloat(uvec4(0x3f800000u,0x3e534d27u,0x42a899c5u,0x3f92cd6cu)));r5.xyzw=nativeValue12.xyzw;
vec4 nativeValue13=uintBitsToFloat(uvec4(greaterThanEqual((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3ebd70a4u,0x3f800000u,0x00000000u))))*0xffffffffu);r6.xyz=nativeValue13.xyz;
vec4 nativeValue14=uintBitsToFloat((floatBitsToUint((r6).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r6.xyz=nativeValue14.xyz;
vec4 nativeValue15=((r6).yyyz)+((r6).xxxy);r0.zw=nativeValue15.zw;
vec4 nativeValue16=((r0).zzzw)+(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x358637bdu,0x358637bdu)));r0.zw=nativeValue16.zw;
vec4 nativeValue17=((r0).zzzw)*(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f000000u,0x3f000000u)));r0.zw=nativeValue17.zw;
vec4 nativeValue18=fract((r0).zzzw);r0.zw=nativeValue18.zw;
vec4 nativeValue19=((r5).xxxy)*((r0).zzzw);r0.zw=nativeValue19.zw;
vec4 nativeValue20=((r0).zzzw)+((r0).zzzw);r0.zw=nativeValue20.zw;
vec4 nativeValue21=sourceSat(((r0).wwww)+((r0).zzzz));r0.z=nativeValue21.z;
vec4 nativeValue22=((r0).zzzz)*(uintBitsToFloat(uvec4(0x3edfbe77u,0x3edfbe77u,0x3edfbe77u,0x3edfbe77u)));r6.x=nativeValue22.x;
vec4 nativeValue23=fma((r4).xxxx,uintBitsToFloat(uvec4(0xbfa34f72u,0xc051a7b9u,0x430c0000u,0x00000000u)),uintBitsToFloat(uvec4(0x40634f72u,0x3f800000u,0x426c0000u,0x00000000u)));r7.xyz=nativeValue23.xyz;
vec4 nativeValue24=((r4).xxxx)*((r4).xxxx);r0.z=nativeValue24.z;
vec4 nativeValue25=sourceSat(fma((r7).xxxx,(r0).zzzz,(r7).yyyy));r0.z=nativeValue25.z;
vec4 nativeValue26=fma((r0).zzzz,uintBitsToFloat(uvec4(0x3d6147aeu,0x3d6147aeu,0x3d6147aeu,0x3d6147aeu)),uintBitsToFloat(uvec4(0x3ccccccdu,0x3ccccccdu,0x3ccccccdu,0x3ccccccdu)));r0.z=nativeValue26.z;
vec4 nativeValue27=fma((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0xc038290fu,0xc0df417fu,0x3e0924afu)),uintBitsToFloat(uvec4(0x00000000u,0x3fc49cedu,0x40df417fu,0xbf91248du)));r8.xyzw=nativeValue27.xyzw;
vec4 nativeValue28=((r0).yyyy)*((r0).yyyy);r0.w=nativeValue28.w;
vec4 nativeValue29=fma((r5).zwzz,(r0).wwww,(r8).xyxx);r5.xy=nativeValue29.xy;
vec4 nativeValue30=uintBitsToFloat(uvec4(greaterThanEqual((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3e503687u,0x00000000u,0x3f800000u))))*0xffffffffu);r7.xyw=nativeValue30.xyw;
vec4 nativeValue31=uintBitsToFloat((floatBitsToUint((r7).xyxw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x3f800000u)))));r7.xyw=nativeValue31.xyw;
vec4 nativeValue32=((r7).yyyw)+((r7).xxxy);r5.zw=nativeValue32.zw;
vec4 nativeValue33=((r5).zzzw)+(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x358637bdu,0x358637bdu)));r5.zw=nativeValue33.zw;
vec4 nativeValue34=((r5).zzzw)*(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f000000u,0x3f000000u)));r5.zw=nativeValue34.zw;
vec4 nativeValue35=fract((r5).zzzw);r5.zw=nativeValue35.zw;
vec4 nativeValue36=((r5).xyxx)*((r5).zwzz);r5.xy=nativeValue36.xy;
vec4 nativeValue37=((r5).xyxx)+((r5).xyxx);r5.xy=nativeValue37.xy;
vec4 nativeValue38=sourceSat(((r5).yyyy)+((r5).xxxx));r5.x=nativeValue38.x;
vec4 nativeValue39=((r0).zzzz)*((r5).xxxx);r0.z=nativeValue39.z;
vec4 nativeValue40=sourceSat(fma((C_cb0[3]).yyyy,uintBitsToFloat(uvec4(0x3e4ccccdu,0x3e4ccccdu,0x3e4ccccdu,0x3e4ccccdu)),uintBitsToFloat(uvec4(0xbf19999au,0xbf19999au,0xbf19999au,0xbf19999au))));r5.x=nativeValue40.x;
vec4 nativeValue41=fma((r5).xxxx,uintBitsToFloat(uvec4(0x3f59999au,0x3f59999au,0x3f59999au,0x3f59999au)),uintBitsToFloat(uvec4(0x3e19999au,0x3e19999au,0x3e19999au,0x3e19999au)));r5.x=nativeValue41.x;
vec4 nativeValue42=((r0).zzzz)*((r5).xxxx);r6.y=nativeValue42.y;
vec4 nativeValue43=uintBitsToFloat(uvec4(greaterThanEqual((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3c75c28fu,0x3f5b4e87u,0x3f800000u))))*0xffffffffu);r5.xyzw=nativeValue43.xyzw;
vec4 nativeValue44=uintBitsToFloat((floatBitsToUint((r5).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r5.xyzw=nativeValue44.xyzw;
vec4 nativeValue45=((r5).yzwy)+((r5).xyzx);r5.xyz=nativeValue45.xyz;
vec4 nativeValue46=((r5).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r5.xyz=nativeValue46.xyz;
vec4 nativeValue47=((r5).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r5.xyz=nativeValue47.xyz;
vec4 nativeValue48=fract((r5).xyzx);r5.xyz=nativeValue48.xyz;
vec4 nativeValue49=((r8).zzzz)*((r5).zzzz);r0.z=nativeValue49.z;
vec4 nativeValue50=((r5).xyxx)+((r5).xyxx);r5.xy=nativeValue50.xy;
vec4 nativeValue51=((r5).yyyy)+((r5).xxxx);r5.x=nativeValue51.x;
vec4 nativeValue52=fma((r0).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r5).xxxx);r0.z=nativeValue52.z;
vec4 nativeValue53=sourceMin((r0).zzzz,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r6.z=nativeValue53.z;
vec4 nativeValue54=fma((r0).yyyy,uintBitsToFloat(uvec4(0x43f4809bu,0x3e526352u,0x44f981a6u,0x00000000u)),uintBitsToFloat(uvec4(0xc2e8a391u,0xbec9f8e4u,0xc5b1c78du,0x00000000u)));r5.xyz=nativeValue54.xyz;
vec4 nativeValue55=fma((r0).yyyy,uintBitsToFloat(uvec4(0x40dd5556u,0x3e57dbb1u,0x00000000u,0x45a86d8eu)),uintBitsToFloat(uvec4(0x3f800000u,0x3f7ae33fu,0x00000000u,0xc4d419a6u)));r7.xyw=nativeValue55.xyw;
vec4 nativeValue56=fma((r5).xyzx,(r0).wwww,(r7).xywx);r5.xyz=nativeValue56.xyz;
vec4 nativeValue57=uintBitsToFloat(uvec4(greaterThanEqual((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3df5c28fu,0x3f666666u,0x3f800000u))))*0xffffffffu);r9.xyzw=nativeValue57.xyzw;
vec4 nativeValue58=uintBitsToFloat((floatBitsToUint((r9).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r9.xyzw=nativeValue58.xyzw;
vec4 nativeValue59=((r9).yzyw)+((r9).xyxz);r7.xyw=nativeValue59.xyw;
vec4 nativeValue60=((r7).xyxw)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x00000000u,0x358637bdu)));r7.xyw=nativeValue60.xyw;
vec4 nativeValue61=((r7).xyxw)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x00000000u,0x3f000000u)));r7.xyw=nativeValue61.xyw;
vec4 nativeValue62=fract((r7).xyxw);r7.xyw=nativeValue62.xyw;
vec4 nativeValue63=((r5).xyzx)*((r7).xywx);r5.xyz=nativeValue63.xyz;
vec4 nativeValue64=((r5).xyxx)+((r5).xyxx);r5.xy=nativeValue64.xy;
vec4 nativeValue65=((r5).yyyy)+((r5).xxxx);r0.z=nativeValue65.z;
vec4 nativeValue66=sourceSat(fma((r5).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r0).zzzz));r0.z=nativeValue66.z;
vec4 nativeValue67=fma((r0).zzzz,(r7).zzzz,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r6.w=nativeValue67.w;
vec4 nativeValue68=((r0).yyyy)+((r0).yyyy);r0.y=nativeValue68.y;
vec4 nativeValue69=sourceSat(fma((r8).wwww,(r0).wwww,(r0).yyyy));r0.y=nativeValue69.y;
vec4 nativeValue70=fma((r0).yyyy,uintBitsToFloat(uvec4(0x3e5645e4u,0x3da06f26u,0xbf0531cau,0x00000000u)),uintBitsToFloat(uvec4(0x3e189efeu,0x3ddf8ca8u,0x3f800000u,0x00000000u)));r5.xyz=nativeValue70.xyz;
vec4 nativeValue71=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000007u,0x00000007u,0x00000007u,0x00000007u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).xxxx));r0.x=nativeValue71.x;
vec4 nativeValue72=uintBitsToFloat(uvec4(0x00000000u,0x3e800000u,0x00000000u,0x00000000u));r4.yz=nativeValue72.yz;
uint nativeUavAddress73=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress73<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress73]=(r4).yyxz;
vec4 nativeValue74=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r7.xyzw=nativeValue74.xyzw;
uint nativeUavAddress75=(floatBitsToUint((r7).xxxx)).x;
if(nativeUavAddress75<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress75]=(r1).xyzw;
uint nativeUavAddress76=(floatBitsToUint((r7).yyyy)).x;
if(nativeUavAddress76<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress76]=(r2).xyzw;
vec4 nativeValue77=(r3).zzzz;r5.w=nativeValue77.w;
uint nativeUavAddress78=(floatBitsToUint((r7).zzzz)).x;
if(nativeUavAddress78<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress78]=(r5).xyzw;
vec4 nativeValue79=(r3).wwww;r4.w=nativeValue79.w;
uint nativeUavAddress80=(floatBitsToUint((r7).wwww)).x;
if(nativeUavAddress80<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress80]=(r4).xzwx;
vec4 nativeValue81=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000005u,0x00000006u,0x00000000u)))));r0.yz=nativeValue81.yz;
uint nativeUavAddress82=(floatBitsToUint((r0).yyyy)).x;
if(nativeUavAddress82<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress82]=(r6).xyzw;
vec4 nativeValue83=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r3.zw=nativeValue83.zw;
uint nativeUavAddress84=(floatBitsToUint((r0).zzzz)).x;
if(nativeUavAddress84<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress84]=(r3).xyzw;
}
return;
}

void main(){d2SourceCompute();}
