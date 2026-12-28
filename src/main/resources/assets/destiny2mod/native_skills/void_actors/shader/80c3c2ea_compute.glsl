#version 430
layout(local_size_x=64,local_size_y=1,local_size_z=1)in;
uniform vec4 C_cb0[93];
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
vec4 nativeValue0=(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)))+((C_cb0[90]).xxxx);r0.x=nativeValue0.x;
vec4 nativeValue1=uintBitsToFloat(sourceFtou((r0).xxxx));r0.x=nativeValue1.x;
vec4 nativeValue2=uintBitsToFloat(uvec4(lessThan(floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx),floatBitsToUint((r0).xxxx)))*0xffffffffu);r0.x=nativeValue2.x;
if(floatBitsToUint((r0).xxxx).x!=0u){
vec4 nativeValue3=uintBitsToFloat(sourceFtou((C_cb0[92]).xxxx));r0.x=nativeValue3.x;
vec4 nativeValue4=uintBitsToFloat(sourceFtou((C_cb0[91]).xxxx));r0.y=nativeValue4.y;
vec4 nativeValue5=uintBitsToFloat((floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx))<<(floatBitsToUint(uintBitsToFloat(uvec4(0x00000002u,0x00000002u,0x00000002u,0x00000002u)))&uvec4(31u)));r0.z=nativeValue5.z;
vec4 nativeValue6=uintBitsToFloat((floatBitsToUint((r0).zzzz))+(floatBitsToUint((r0).yyyy)));r0.y=nativeValue6.y;
vec4 nativeValue7=sourceLoad_t0(floatBitsToUint((r0).yyyy)).xyzw;r1.xyzw=nativeValue7.xyzw;
vec4 nativeValue8=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000001u,0x00000002u,0x00000003u)))));r0.yzw=nativeValue8.yzw;
vec4 nativeValue9=sourceLoad_t0(floatBitsToUint((r0).yyyy)).xyzw;r2.xyzw=nativeValue9.xyzw;
vec4 nativeValue10=sourceLoad_t0(floatBitsToUint((r0).zzzz)).zwxy;r3.xyzw=nativeValue10.xyzw;
vec4 nativeValue11=sourceLoad_t0(floatBitsToUint((r0).wwww)).zxyw;r4.xyz=nativeValue11.xyz;
vec4 nativeValue12=sourceSat((r1).wwww);r0.y=nativeValue12.y;
vec4 nativeValue13=fma((r0).yyyy,uintBitsToFloat(uvec4(0xc0000000u,0xc380da3cu,0x43bc3553u,0x00000000u)),uintBitsToFloat(uvec4(0x40400000u,0x429910fdu,0xc480d730u,0x00000000u)));r5.xyz=nativeValue13.xyz;
vec4 nativeValue14=((r0).yyyy)*((r0).yyyy);r0.z=nativeValue14.z;
vec4 nativeValue15=((r0).zzzz)*((r5).xxxx);r0.w=nativeValue15.w;
vec4 nativeValue16=sourceMin((r0).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.w=nativeValue16.w;
vec4 nativeValue17=fma((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0xc0a00000u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x3f800000u,0x40c00000u,0x3f800000u,0x00000000u)));r6.xyz=nativeValue17.xyz;
vec4 nativeValue18=sourceSat((r3).yyyy);r0.w=nativeValue18.w;
vec4 nativeValue19=fma((r0).wwww,uintBitsToFloat(uvec4(0x3fedd8b6u,0x00000000u,0x00000000u,0xbe113a50u)),uintBitsToFloat(uvec4(0xc02dd8b6u,0x00000000u,0x00000000u,0x3f800000u)));r5.xw=nativeValue19.xw;
vec4 nativeValue20=((r0).wwww)*((r0).wwww);r0.w=nativeValue20.w;
vec4 nativeValue21=fma((r5).xxxx,(r0).wwww,(r5).wwww);r0.w=nativeValue21.w;
vec4 nativeValue22=sourceMax((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r0.w=nativeValue22.w;
vec4 nativeValue23=fma((r0).wwww,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)),uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r0.w=nativeValue23.w;
vec4 nativeValue24=fma((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x44690cc4u,0xc4113473u,0x40512b41u)),uintBitsToFloat(uvec4(0x00000000u,0xc38af21bu,0x43038fbdu,0xc0b490f1u)));r7.xyzw=nativeValue24.xyzw;
vec4 nativeValue25=fma((r5).yzyy,(r0).zzzz,(r7).xyxx);r5.xy=nativeValue25.xy;
vec4 nativeValue26=uintBitsToFloat(uvec4(greaterThanEqual((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3e4abd1bu,0x3f53542au,0x3f800000u))))*0xffffffffu);r8.xyzw=nativeValue26.xyzw;
vec4 nativeValue27=uintBitsToFloat((floatBitsToUint((r8).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r8.xyzw=nativeValue27.xyzw;
vec4 nativeValue28=((r8).yzwy)+((r8).xyzx);r8.xyz=nativeValue28.xyz;
vec4 nativeValue29=((r8).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r8.xyz=nativeValue29.xyz;
vec4 nativeValue30=((r8).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r8.xyz=nativeValue30.xyz;
vec4 nativeValue31=fract((r8).xyzx);r8.xyz=nativeValue31.xyz;
vec4 nativeValue32=((r5).xxyx)*((r8).xxzx);r8.xz=nativeValue32.xz;
vec4 nativeValue33=((r8).xyxx)+((r8).xyxx);r5.xy=nativeValue33.xy;
vec4 nativeValue34=((r5).yyyy)+((r5).xxxx);r5.x=nativeValue34.x;
vec4 nativeValue35=sourceSat(fma((r8).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r5).xxxx));r5.x=nativeValue35.x;
vec4 nativeValue36=((r0).wwww)*((r5).xxxx);r0.w=nativeValue36.w;
vec4 nativeValue37=((r0).wwww)*(uintBitsToFloat(uvec4(0x3e4ccccdu,0x3e4ccccdu,0x3e4ccccdu,0x3e4ccccdu)));r5.y=nativeValue37.y;
vec4 nativeValue38=sourceSat((r4).yzyy);r7.xy=nativeValue38.xy;
vec4 nativeValue39=fma((r7).xxxx,uintBitsToFloat(uvec4(0xc080aed8u,0x41fb1bd8u,0x00000000u,0x42623839u)),uintBitsToFloat(uvec4(0x401a6b6au,0xc296b87fu,0x3f800000u,0xc149549cu)));r8.xyzw=nativeValue39.xyzw;
vec4 nativeValue40=((r7).xxxx)*((r7).xxxx);r0.w=nativeValue40.w;
vec4 nativeValue41=fma((r8).xyxx,(r0).wwww,(r8).zwzz);r8.xy=nativeValue41.xy;
vec4 nativeValue42=uintBitsToFloat(uvec4(greaterThanEqual((r7).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x3f19999au,0x3f800000u,0x00000000u))))*0xffffffffu);r9.xyz=nativeValue42.xyz;
vec4 nativeValue43=uintBitsToFloat((floatBitsToUint((r9).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r9.xyz=nativeValue43.xyz;
vec4 nativeValue44=((r9).yyyz)+((r9).xxxy);r8.zw=nativeValue44.zw;
vec4 nativeValue45=((r8).zzzw)+(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x358637bdu,0x358637bdu)));r8.zw=nativeValue45.zw;
vec4 nativeValue46=((r8).zzzw)*(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f000000u,0x3f000000u)));r8.zw=nativeValue46.zw;
vec4 nativeValue47=fract((r8).zzzw);r8.zw=nativeValue47.zw;
vec4 nativeValue48=((r8).xyxx)*((r8).zwzz);r8.xy=nativeValue48.xy;
vec4 nativeValue49=((r8).xyxx)+((r8).xyxx);r8.xy=nativeValue49.xy;
vec4 nativeValue50=sourceSat(((r8).yyyy)+((r8).xxxx));r0.w=nativeValue50.w;
vec4 nativeValue51=fma((r0).wwww,uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)),uintBitsToFloat(uvec4(0xbe800000u,0xbe800000u,0xbe800000u,0xbe800000u)));r5.z=nativeValue51.z;
vec4 nativeValue52=fma((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3fbd83f9u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0x3f64d291u,0x00000000u,0x00000000u)));r8.xy=nativeValue52.xy;
vec4 nativeValue53=fma((r7).zzzw,(r0).zzzz,(r8).xxxy);r0.zw=nativeValue53.zw;
vec4 nativeValue54=uintBitsToFloat(uvec4(greaterThanEqual((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3e1aa194u,0x3f800000u))))*0xffffffffu);r7.xzw=nativeValue54.xzw;
vec4 nativeValue55=uintBitsToFloat((floatBitsToUint((r7).xxzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x00000000u,0x3f800000u,0x3f800000u)))));r7.xzw=nativeValue55.xzw;
vec4 nativeValue56=((r7).zzwz)+((r7).xxzx);r7.xz=nativeValue56.xz;
vec4 nativeValue57=((r7).xxzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x00000000u,0x358637bdu,0x00000000u)));r7.xz=nativeValue57.xz;
vec4 nativeValue58=((r7).xxzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x00000000u,0x3f000000u,0x00000000u)));r7.xz=nativeValue58.xz;
vec4 nativeValue59=fract((r7).xxzx);r7.xz=nativeValue59.xz;
vec4 nativeValue60=((r0).zzwz)*((r7).xxzx);r0.yz=nativeValue60.yz;
vec4 nativeValue61=((r0).yyzy)+((r0).yyzy);r0.yz=nativeValue61.yz;
vec4 nativeValue62=sourceSat(((r0).zzzz)+((r0).yyyy));r0.y=nativeValue62.y;
vec4 nativeValue63=fma((r7).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3ea54e90u,0x40529470u)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0xc0129470u)));r0.zw=nativeValue63.zw;
vec4 nativeValue64=uintBitsToFloat(uvec4(greaterThanEqual((r7).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3f459579u,0x3f800000u,0x00000000u))))*0xffffffffu);r7.xyz=nativeValue64.xyz;
vec4 nativeValue65=uintBitsToFloat((floatBitsToUint((r7).xyxz))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x3f800000u)))));r7.xyw=nativeValue65.xyw;
vec4 nativeValue66=((r7).ywwy)+((r7).xywx);r7.xyz=nativeValue66.xyz;
vec4 nativeValue67=((r7).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r7.xyz=nativeValue67.xyz;
vec4 nativeValue68=((r7).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r7.xyz=nativeValue68.xyz;
vec4 nativeValue69=fract((r7).xyzx);r7.xyz=nativeValue69.xyz;
vec4 nativeValue70=((r0).zzzw)*((r7).xxxy);r0.zw=nativeValue70.zw;
vec4 nativeValue71=((r0).zzzw)*(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x40000000u,0x40000000u)));r0.zw=nativeValue71.zw;
vec4 nativeValue72=((r0).wwww)+((r0).zzzz);r0.z=nativeValue72.z;
vec4 nativeValue73=fma((r7).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r0).zzzz);r0.z=nativeValue73.z;
vec4 nativeValue74=sourceSat(fma((r7).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r0).zzzz));r0.z=nativeValue74.z;
vec4 nativeValue75=fma((r0).zzzz,uintBitsToFloat(uvec4(0x3ecccccdu,0x3ecccccdu,0x3ecccccdu,0x3ecccccdu)),uintBitsToFloat(uvec4(0x3dcccccdu,0x3dcccccdu,0x3dcccccdu,0x3dcccccdu)));r0.z=nativeValue75.z;
vec4 nativeValue76=((r0).zzzz)*((r0).yyyy);r5.w=nativeValue76.w;
vec4 nativeValue77=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000006u,0x00000006u,0x00000006u,0x00000006u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).xxxx));r0.x=nativeValue77.x;
uint nativeUavAddress78=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress78<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress78]=(r1).xyzw;
vec4 nativeValue79=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r1.xyzw=nativeValue79.xyzw;
uint nativeUavAddress80=(floatBitsToUint((r1).xxxx)).x;
if(nativeUavAddress80<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress80]=(r2).xyzw;
vec4 nativeValue81=(r3).zzzz;r6.w=nativeValue81.w;
uint nativeUavAddress82=(floatBitsToUint((r1).yyyy)).x;
if(nativeUavAddress82<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress82]=(r6).xyzw;
vec4 nativeValue83=(r3).wwww;r5.x=nativeValue83.x;
uint nativeUavAddress84=(floatBitsToUint((r1).zzzz)).x;
if(nativeUavAddress84<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress84]=(r5).xyzw;
vec4 nativeValue85=(r4).yyyz;r3.zw=nativeValue85.zw;
uint nativeUavAddress86=(floatBitsToUint((r1).wwww)).x;
if(nativeUavAddress86<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress86]=(r3).xyzw;
vec4 nativeValue87=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000005u,0x00000005u,0x00000005u,0x00000005u)))));r0.y=nativeValue87.y;
vec4 nativeValue88=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r4.yzw=nativeValue88.yzw;
uint nativeUavAddress89=(floatBitsToUint((r0).yyyy)).x;
if(nativeUavAddress89<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress89]=(r4).xyzw;
}
return;
}

void main(){d2SourceCompute();}
