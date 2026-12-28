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
vec4 r0,r1,r2,r3,r4,r5,r6,r7,r8,r9,r10;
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
vec4 nativeValue19=fma((r5).xxxx,uintBitsToFloat(uvec4(0xbfa34f72u,0xc051a7b9u,0x3f19cf89u,0x402ce98au)),uintBitsToFloat(uvec4(0x40634f72u,0x3f800000u,0x00000000u,0xbfd9d313u)));r9.xyzw=nativeValue19.xyzw;
vec4 nativeValue20=((r5).xxxx)*((r5).xxxx);r0.z=nativeValue20.z;
vec4 nativeValue21=sourceSat(fma((r9).xxxx,(r0).zzzz,(r9).yyyy));r0.z=nativeValue21.z;
vec4 nativeValue22=fma((r0).zzzz,uintBitsToFloat(uvec4(0x3d6147aeu,0x3d6147aeu,0x3d6147aeu,0x3d6147aeu)),uintBitsToFloat(uvec4(0x3ccccccdu,0x3ccccccdu,0x3ccccccdu,0x3ccccccdu)));r0.z=nativeValue22.z;
vec4 nativeValue23=fma((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0xc038290fu,0x4125846au,0xc0df417fu)),uintBitsToFloat(uvec4(0x00000000u,0x3fc49cedu,0x00000000u,0x40df417fu)));r10.xyzw=nativeValue23.xyzw;
vec4 nativeValue24=((r0).yyyy)*((r0).yyyy);r0.w=nativeValue24.w;
vec4 nativeValue25=((r0).wwww)*((r6).wwww);r6.x=nativeValue25.x;
vec4 nativeValue26=fma((r6).yyzy,(r0).wwww,(r10).xxyx);r6.yz=nativeValue26.yz;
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
vec4 nativeValue45=((r10).zzzw)*((r6).yyyw);r6.yw=nativeValue45.yw;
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
vec4 nativeValue56=uintBitsToFloat(uvec4(greaterThanEqual((r5).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f4f5c29u,0x3f800000u))))*0xffffffffu);r6.yzw=nativeValue56.yzw;
vec4 nativeValue57=uintBitsToFloat((floatBitsToUint((r6).yzyw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x3f800000u)))));r7.xyw=nativeValue57.xyw;
vec4 nativeValue58=((r7).yyww)+((r7).xxyw);r6.yzw=nativeValue58.yzw;
vec4 nativeValue59=((r6).yyzw)+(uintBitsToFloat(uvec4(0x00000000u,0x358637bdu,0x358637bdu,0x358637bdu)));r6.yzw=nativeValue59.yzw;
vec4 nativeValue60=((r6).yyzw)*(uintBitsToFloat(uvec4(0x00000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r6.yzw=nativeValue60.yzw;
vec4 nativeValue61=fract((r6).yyzw);r6.yzw=nativeValue61.yzw;
vec4 nativeValue62=((r9).zzwz)*((r6).yyzy);r6.yz=nativeValue62.yz;
vec4 nativeValue63=((r6).yyzy)*(uintBitsToFloat(uvec4(0x00000000u,0x40000000u,0x40000000u,0x00000000u)));r6.yz=nativeValue63.yz;
vec4 nativeValue64=((r6).zzzz)+((r6).yyyy);r0.z=nativeValue64.z;
vec4 nativeValue65=fma((r6).wwww,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r0).zzzz);r0.z=nativeValue65.z;
vec4 nativeValue66=sourceSat(fma((r7).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r0).zzzz));r0.z=nativeValue66.z;
vec4 nativeValue67=fma((r0).yyyy,uintBitsToFloat(uvec4(0xc544c000u,0x40232c1bu,0x4008e38fu,0x3f241744u)),uintBitsToFloat(uvec4(0x43be5555u,0xc0854439u,0x00000000u,0x3f795a08u)));r7.xyzw=nativeValue67.xyzw;
vec4 nativeValue68=fma((r7).xxyx,(r0).wwww,(r7).zzwz);r6.yz=nativeValue68.yz;
vec4 nativeValue69=uintBitsToFloat(uvec4(greaterThanEqual((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3daaaa7eu,0x3f800000u,0x00000000u))))*0xffffffffu);r7.xyz=nativeValue69.xyz;
vec4 nativeValue70=uintBitsToFloat((floatBitsToUint((r7).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r7.xyz=nativeValue70.xyz;
vec4 nativeValue71=((r7).yzyy)+((r7).xyxx);r7.xy=nativeValue71.xy;
vec4 nativeValue72=((r7).xyxx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x00000000u,0x00000000u)));r7.xy=nativeValue72.xy;
vec4 nativeValue73=((r7).xyxx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x00000000u,0x00000000u)));r7.xy=nativeValue73.xy;
vec4 nativeValue74=fract((r7).xyxx);r7.xy=nativeValue74.xy;
vec4 nativeValue75=((r6).yyzy)*((r7).xxyx);r6.yz=nativeValue75.yz;
vec4 nativeValue76=((r6).yyzy)+((r6).yyzy);r6.yz=nativeValue76.yz;
vec4 nativeValue77=sourceSat(((r6).zzzz)+((r6).yyyy));r0.w=nativeValue77.w;
vec4 nativeValue78=fma((r0).zzzz,uintBitsToFloat(uvec4(0x429c0000u,0x429c0000u,0x429c0000u,0x429c0000u)),uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.z=nativeValue78.z;
vec4 nativeValue79=fma((r0).wwww,(r0).zzzz,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r8.w=nativeValue79.w;
vec4 nativeValue80=sourceSat(fma((r0).yyyy,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r6).xxxx));r0.y=nativeValue80.y;
vec4 nativeValue81=fma((r0).yyyy,uintBitsToFloat(uvec4(0x3e5645e4u,0x3da06f26u,0xbf0531cau,0x00000000u)),uintBitsToFloat(uvec4(0x3e189efeu,0x3ddf8ca8u,0x3f800000u,0x00000000u)));r6.xyz=nativeValue81.xyz;
vec4 nativeValue82=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000007u,0x00000007u,0x00000007u,0x00000007u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).xxxx));r0.x=nativeValue82.x;
vec4 nativeValue83=uintBitsToFloat(uvec4(0x00000000u,0x3e800000u,0x00000000u,0x00000000u));r5.yz=nativeValue83.yz;
uint nativeUavAddress84=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress84<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress84]=(r5).yyxz;
vec4 nativeValue85=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r7.xyzw=nativeValue85.xyzw;
uint nativeUavAddress86=(floatBitsToUint((r7).xxxx)).x;
if(nativeUavAddress86<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress86]=(r1).xyzw;
uint nativeUavAddress87=(floatBitsToUint((r7).yyyy)).x;
if(nativeUavAddress87<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress87]=(r2).xyzw;
vec4 nativeValue88=(r3).xxxx;r6.w=nativeValue88.w;
uint nativeUavAddress89=(floatBitsToUint((r7).zzzz)).x;
if(nativeUavAddress89<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress89]=(r6).xyzw;
vec4 nativeValue90=(r3).yyyy;r5.w=nativeValue90.w;
uint nativeUavAddress91=(floatBitsToUint((r7).wwww)).x;
if(nativeUavAddress91<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress91]=(r5).xzwx;
vec4 nativeValue92=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000005u,0x00000006u,0x00000000u)))));r0.yz=nativeValue92.yz;
uint nativeUavAddress93=(floatBitsToUint((r0).yyyy)).x;
if(nativeUavAddress93<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress93]=(r8).xyzw;
vec4 nativeValue94=(r3).zwzz;r4.xy=nativeValue94.xy;
vec4 nativeValue95=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r4.w=nativeValue95.w;
uint nativeUavAddress96=(floatBitsToUint((r0).zzzz)).x;
if(nativeUavAddress96<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress96]=(r4).xyzw;
}
return;
}

void main(){d2SourceCompute();}
