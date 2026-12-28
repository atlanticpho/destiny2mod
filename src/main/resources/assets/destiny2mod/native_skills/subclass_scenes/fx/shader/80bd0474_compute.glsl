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
vec4 nativeValue11=sourceLoad_t0(floatBitsToUint((r0).wwww)).yzwx;r4.w=nativeValue11.w;
vec4 nativeValue12=sourceSat((r3).wwww);r5.x=nativeValue12.x;
vec4 nativeValue13=sourceSat((r1).wwww);r0.y=nativeValue13.y;
vec4 nativeValue14=fma((r0).yyyy,uintBitsToFloat(uvec4(0xc0167c89u,0xbe534d27u,0xc393d1ceu,0x3e473e25u)),uintBitsToFloat(uvec4(0x3f800000u,0x3e534d27u,0x42a899c5u,0x3f92cd6cu)));r6.xyzw=nativeValue14.xyzw;
vec4 nativeValue15=uintBitsToFloat(uvec4(greaterThanEqual((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3ebd70a4u,0x3f800000u,0x00000000u))))*0xffffffffu);r7.xyz=nativeValue15.xyz;
vec4 nativeValue16=uintBitsToFloat((floatBitsToUint((r7).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r7.xyz=nativeValue16.xyz;
vec4 nativeValue17=((r7).yyyz)+((r7).xxxy);r0.zw=nativeValue17.zw;
vec4 nativeValue18=((r0).zzzw)+(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x358637bdu,0x358637bdu)));r0.zw=nativeValue18.zw;
vec4 nativeValue19=((r0).zzzw)*(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f000000u,0x3f000000u)));r0.zw=nativeValue19.zw;
vec4 nativeValue20=fract((r0).zzzw);r0.zw=nativeValue20.zw;
vec4 nativeValue21=((r6).xxxy)*((r0).zzzw);r0.zw=nativeValue21.zw;
vec4 nativeValue22=((r0).zzzw)+((r0).zzzw);r0.zw=nativeValue22.zw;
vec4 nativeValue23=sourceSat(((r0).wwww)+((r0).zzzz));r0.z=nativeValue23.z;
vec4 nativeValue24=((r0).zzzz)*(uintBitsToFloat(uvec4(0x3edfbe77u,0x3edfbe77u,0x3edfbe77u,0x3edfbe77u)));r7.x=nativeValue24.x;
vec4 nativeValue25=sourceSat((r4).wwww);r0.z=nativeValue25.z;
vec4 nativeValue26=fma((r0).zzzz,uintBitsToFloat(uvec4(0x40366666u,0x40366666u,0x40366666u,0x40366666u)),uintBitsToFloat(uvec4(0x3e19999au,0x3e19999au,0x3e19999au,0x3e19999au)));r7.y=nativeValue26.y;
vec4 nativeValue27=fma((r5).xxxx,uintBitsToFloat(uvec4(0xbfa34f72u,0xc051a7b9u,0x430c0000u,0x00000000u)),uintBitsToFloat(uvec4(0x40634f72u,0x3f800000u,0x426c0000u,0x00000000u)));r8.xyz=nativeValue27.xyz;
vec4 nativeValue28=((r5).xxxx)*((r5).xxxx);r0.z=nativeValue28.z;
vec4 nativeValue29=sourceSat(fma((r8).xxxx,(r0).zzzz,(r8).yyyy));r0.z=nativeValue29.z;
vec4 nativeValue30=fma((r0).zzzz,uintBitsToFloat(uvec4(0x3d6147aeu,0x3d6147aeu,0x3d6147aeu,0x3d6147aeu)),uintBitsToFloat(uvec4(0x3ccccccdu,0x3ccccccdu,0x3ccccccdu,0x3ccccccdu)));r0.z=nativeValue30.z;
vec4 nativeValue31=fma((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0xc038290fu,0x4125846au,0xc0df417fu)),uintBitsToFloat(uvec4(0x00000000u,0x3fc49cedu,0x00000000u,0x40df417fu)));r9.xyzw=nativeValue31.xyzw;
vec4 nativeValue32=((r0).yyyy)*((r0).yyyy);r0.w=nativeValue32.w;
vec4 nativeValue33=fma((r6).zwzz,(r0).wwww,(r9).xyxx);r6.xy=nativeValue33.xy;
vec4 nativeValue34=uintBitsToFloat(uvec4(greaterThanEqual((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3e503687u,0x00000000u,0x3f800000u))))*0xffffffffu);r8.xyw=nativeValue34.xyw;
vec4 nativeValue35=uintBitsToFloat((floatBitsToUint((r8).xyxw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x3f800000u)))));r8.xyw=nativeValue35.xyw;
vec4 nativeValue36=((r8).yyyw)+((r8).xxxy);r6.zw=nativeValue36.zw;
vec4 nativeValue37=((r6).zzzw)+(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x358637bdu,0x358637bdu)));r6.zw=nativeValue37.zw;
vec4 nativeValue38=((r6).zzzw)*(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f000000u,0x3f000000u)));r6.zw=nativeValue38.zw;
vec4 nativeValue39=fract((r6).zzzw);r6.zw=nativeValue39.zw;
vec4 nativeValue40=((r6).xyxx)*((r6).zwzz);r6.xy=nativeValue40.xy;
vec4 nativeValue41=((r6).xyxx)+((r6).xyxx);r6.xy=nativeValue41.xy;
vec4 nativeValue42=sourceSat(((r6).yyyy)+((r6).xxxx));r6.x=nativeValue42.x;
vec4 nativeValue43=((r0).zzzz)*((r6).xxxx);r0.z=nativeValue43.z;
vec4 nativeValue44=sourceSat(fma((C_cb0[3]).yyyy,uintBitsToFloat(uvec4(0x3e4ccccdu,0x3e4ccccdu,0x3e4ccccdu,0x3e4ccccdu)),uintBitsToFloat(uvec4(0xbf19999au,0xbf19999au,0xbf19999au,0xbf19999au))));r6.x=nativeValue44.x;
vec4 nativeValue45=fma((r6).xxxx,uintBitsToFloat(uvec4(0x3f59999au,0x3f59999au,0x3f59999au,0x3f59999au)),uintBitsToFloat(uvec4(0x3e19999au,0x3e19999au,0x3e19999au,0x3e19999au)));r6.x=nativeValue45.x;
vec4 nativeValue46=((r0).zzzz)*((r6).xxxx);r7.z=nativeValue46.z;
vec4 nativeValue47=uintBitsToFloat(uvec4(greaterThanEqual((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3dc5f959u,0x3f5b4e87u,0x3f800000u))))*0xffffffffu);r6.xyzw=nativeValue47.xyzw;
vec4 nativeValue48=uintBitsToFloat((floatBitsToUint((r6).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r6.xyzw=nativeValue48.xyzw;
vec4 nativeValue49=((r6).yzwy)+((r6).xyzx);r6.xyz=nativeValue49.xyz;
vec4 nativeValue50=((r6).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r6.xyz=nativeValue50.xyz;
vec4 nativeValue51=((r6).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r6.xyz=nativeValue51.xyz;
vec4 nativeValue52=fract((r6).xyzx);r6.xyz=nativeValue52.xyz;
vec4 nativeValue53=((r9).zzwz)*((r6).xxzx);r6.xz=nativeValue53.xz;
vec4 nativeValue54=((r6).xyxx)+((r6).xyxx);r6.xy=nativeValue54.xy;
vec4 nativeValue55=((r6).yyyy)+((r6).xxxx);r0.z=nativeValue55.z;
vec4 nativeValue56=fma((r6).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r0).zzzz);r0.z=nativeValue56.z;
vec4 nativeValue57=sourceMin((r0).zzzz,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r7.w=nativeValue57.w;
vec4 nativeValue58=fma((r0).yyyy,uintBitsToFloat(uvec4(0xc3e0a5cau,0x40ac86abu,0x44f981a6u,0x3e0924afu)),uintBitsToFloat(uvec4(0x42837124u,0xc125a001u,0xc5b1c78du,0xbf91248du)));r6.xyzw=nativeValue58.xyzw;
vec4 nativeValue59=fma((r0).yyyy,uintBitsToFloat(uvec4(0x40dd5556u,0x40b10300u,0x00000000u,0x45a86d8eu)),uintBitsToFloat(uvec4(0x00000000u,0x3ef3affbu,0x00000000u,0xc4d419a6u)));r8.xyw=nativeValue59.xyw;
vec4 nativeValue60=((r0).wwww)*((r6).wwww);r0.z=nativeValue60.z;
vec4 nativeValue61=fma((r6).xyzx,(r0).wwww,(r8).xywx);r6.xyz=nativeValue61.xyz;
vec4 nativeValue62=uintBitsToFloat(uvec4(greaterThanEqual((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3df5c28fu,0x3f666666u,0x3f800000u))))*0xffffffffu);r9.xyzw=nativeValue62.xyzw;
vec4 nativeValue63=uintBitsToFloat((floatBitsToUint((r9).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r9.xyzw=nativeValue63.xyzw;
vec4 nativeValue64=((r9).yzyw)+((r9).xyxz);r8.xyw=nativeValue64.xyw;
vec4 nativeValue65=((r8).xyxw)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x00000000u,0x358637bdu)));r8.xyw=nativeValue65.xyw;
vec4 nativeValue66=((r8).xyxw)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x00000000u,0x3f000000u)));r8.xyw=nativeValue66.xyw;
vec4 nativeValue67=fract((r8).xyxw);r8.xyw=nativeValue67.xyw;
vec4 nativeValue68=((r6).xyzx)*((r8).xywx);r6.xyz=nativeValue68.xyz;
vec4 nativeValue69=((r6).xyxx)+((r6).xyxx);r6.xy=nativeValue69.xy;
vec4 nativeValue70=((r6).yyyy)+((r6).xxxx);r0.w=nativeValue70.w;
vec4 nativeValue71=sourceSat(fma((r6).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r0).wwww));r0.w=nativeValue71.w;
vec4 nativeValue72=fma((r0).wwww,(r8).zzzz,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r4.x=nativeValue72.x;
vec4 nativeValue73=sourceSat(fma((r0).yyyy,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r0).zzzz));r0.y=nativeValue73.y;
vec4 nativeValue74=fma((r0).yyyy,uintBitsToFloat(uvec4(0x3e5645e4u,0x3da06f26u,0xbf0531cau,0x00000000u)),uintBitsToFloat(uvec4(0x3e189efeu,0x3ddf8ca8u,0x3f800000u,0x00000000u)));r6.xyz=nativeValue74.xyz;
vec4 nativeValue75=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000007u,0x00000007u,0x00000007u,0x00000007u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).xxxx));r0.x=nativeValue75.x;
vec4 nativeValue76=uintBitsToFloat(uvec4(0x00000000u,0x3e800000u,0x00000000u,0x00000000u));r5.yz=nativeValue76.yz;
uint nativeUavAddress77=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress77<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress77]=(r5).yyxz;
vec4 nativeValue78=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r8.xyzw=nativeValue78.xyzw;
uint nativeUavAddress79=(floatBitsToUint((r8).xxxx)).x;
if(nativeUavAddress79<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress79]=(r1).xyzw;
uint nativeUavAddress80=(floatBitsToUint((r8).yyyy)).x;
if(nativeUavAddress80<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress80]=(r2).xyzw;
vec4 nativeValue81=(r3).xxxx;r6.w=nativeValue81.w;
uint nativeUavAddress82=(floatBitsToUint((r8).zzzz)).x;
if(nativeUavAddress82<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress82]=(r6).xyzw;
vec4 nativeValue83=(r3).yyyy;r5.w=nativeValue83.w;
uint nativeUavAddress84=(floatBitsToUint((r8).wwww)).x;
if(nativeUavAddress84<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress84]=(r5).xzwx;
vec4 nativeValue85=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000005u,0x00000006u,0x00000000u)))));r0.yz=nativeValue85.yz;
uint nativeUavAddress86=(floatBitsToUint((r0).yyyy)).x;
if(nativeUavAddress86<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress86]=(r7).xyzw;
vec4 nativeValue87=(r3).zzwz;r4.yz=nativeValue87.yz;
uint nativeUavAddress88=(floatBitsToUint((r0).zzzz)).x;
if(nativeUavAddress88<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress88]=(r4).xyzw;
}
return;
}

void main(){d2SourceCompute();}
