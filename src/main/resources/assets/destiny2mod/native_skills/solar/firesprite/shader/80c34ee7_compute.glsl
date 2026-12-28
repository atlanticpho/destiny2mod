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
vec4 nativeValue11=sourceLoad_t0(floatBitsToUint((r0).wwww)).xyzw;r4.xy=nativeValue11.xy;
vec4 nativeValue12=sourceSat((r1).wwww);r0.y=nativeValue12.y;
vec4 nativeValue13=fma((r0).yyyy,uintBitsToFloat(uvec4(0xc02a21c4u,0x405d645au,0x40097150u,0x411dc4c0u)),uintBitsToFloat(uvec4(0x3f490ca2u,0xc131e804u,0x00000000u,0xbfd4fd2au)));r5.xyzw=nativeValue13.xyzw;
vec4 nativeValue14=((r0).yyyy)*((r0).yyyy);r0.z=nativeValue14.z;
vec4 nativeValue15=fma((r5).xyxx,(r0).zzzz,(r5).zwzz);r5.xy=nativeValue15.xy;
vec4 nativeValue16=uintBitsToFloat(uvec4(greaterThanEqual((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3f206d40u,0x3f800000u,0x00000000u))))*0xffffffffu);r6.xyz=nativeValue16.xyz;
vec4 nativeValue17=uintBitsToFloat((floatBitsToUint((r6).xyxz))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x3f800000u)))));r6.xyw=nativeValue17.xyw;
vec4 nativeValue18=((r6).ywwy)+((r6).xywx);r6.xyz=nativeValue18.xyz;
vec4 nativeValue19=((r6).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r6.xyz=nativeValue19.xyz;
vec4 nativeValue20=((r6).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r6.xyz=nativeValue20.xyz;
vec4 nativeValue21=fract((r6).xyzx);r6.xyz=nativeValue21.xyz;
vec4 nativeValue22=((r5).xyxx)*((r6).xyxx);r5.xy=nativeValue22.xy;
vec4 nativeValue23=((r5).xyxx)*(uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x00000000u,0x00000000u)));r5.xy=nativeValue23.xy;
vec4 nativeValue24=((r5).yyyy)+((r5).xxxx);r0.w=nativeValue24.w;
vec4 nativeValue25=fma((r6).zzzz,uintBitsToFloat(uvec4(0x3f896302u,0x3f896302u,0x3f896302u,0x3f896302u)),(r0).wwww);r0.w=nativeValue25.w;
vec4 nativeValue26=sourceSat(fma((r6).wwww,uintBitsToFloat(uvec4(0x3f096302u,0x3f096302u,0x3f096302u,0x3f096302u)),(r0).wwww));r0.w=nativeValue26.w;
vec4 nativeValue27=fma((r0).wwww,uintBitsToFloat(uvec4(0x3f99999au,0x00000000u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x3e99999au,0x3f800000u,0x3f800000u,0x00000000u)));r5.xyz=nativeValue27.xyz;
vec4 nativeValue28=sourceSat((r3).wwww);r0.w=nativeValue28.w;
vec4 nativeValue29=fma((r0).wwww,uintBitsToFloat(uvec4(0xbe4739f3u,0x419b2574u,0x00000000u,0x424f8348u)),uintBitsToFloat(uvec4(0xbf1e5519u,0xc2620b70u,0x3f800000u,0xc16c2a38u)));r6.xyzw=nativeValue29.xyzw;
vec4 nativeValue30=((r0).wwww)*((r0).wwww);r5.w=nativeValue30.w;
vec4 nativeValue31=fma((r6).xyxx,(r5).wwww,(r6).zwzz);r6.xy=nativeValue31.xy;
vec4 nativeValue32=uintBitsToFloat(uvec4(greaterThanEqual((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x3f4da73bu,0x3f800000u,0x00000000u))))*0xffffffffu);r7.xyz=nativeValue32.xyz;
vec4 nativeValue33=uintBitsToFloat((floatBitsToUint((r7).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r7.xyz=nativeValue33.xyz;
vec4 nativeValue34=((r7).yyyz)+((r7).xxxy);r6.zw=nativeValue34.zw;
vec4 nativeValue35=((r6).zzzw)+(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x358637bdu,0x358637bdu)));r6.zw=nativeValue35.zw;
vec4 nativeValue36=((r6).zzzw)*(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f000000u,0x3f000000u)));r6.zw=nativeValue36.zw;
vec4 nativeValue37=fract((r6).zzzw);r6.zw=nativeValue37.zw;
vec4 nativeValue38=((r6).xyxx)*((r6).zwzz);r6.xy=nativeValue38.xy;
vec4 nativeValue39=((r6).xyxx)+((r6).xyxx);r6.xy=nativeValue39.xy;
vec4 nativeValue40=sourceSat(((r6).yyyy)+((r6).xxxx));r0.w=nativeValue40.w;
vec4 nativeValue41=fma((r0).wwww,uintBitsToFloat(uvec4(0xbfc00000u,0xbfa00000u,0x3f800000u,0x00000000u)),uintBitsToFloat(uvec4(0x40200000u,0x3fe00000u,0x00000000u,0x00000000u)));r6.xyz=nativeValue41.xyz;
vec4 nativeValue42=((r5).xyzx)*((r6).xyzx);r5.xyz=nativeValue42.xyz;
vec4 nativeValue43=fma((r0).yyyy,uintBitsToFloat(uvec4(0x3f6fa8d6u,0x42040000u,0x404ec4f0u,0x00000000u)),uintBitsToFloat(uvec4(0xc037d46fu,0x41400000u,0xc0eec4edu,0x00000000u)));r6.xyz=nativeValue43.xyz;
vec4 nativeValue44=((r0).zzzz)*((r6).xxzx);r6.xz=nativeValue44.xz;
vec4 nativeValue45=sourceSat(fma((r0).yyyy,uintBitsToFloat(uvec4(0x403bea36u,0x403bea36u,0x403bea36u,0x403bea36u)),(r6).xxxx));r0.w=nativeValue45.w;
vec4 nativeValue46=fma((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0xbfd9999au,0xbf800000u,0x00000000u)),uintBitsToFloat(uvec4(0x3f800000u,0x40000000u,0x40000000u,0x00000000u)));r7.xyz=nativeValue46.xyz;
vec4 nativeValue47=((r5).xyzx)*((r7).xyzx);r5.xyz=nativeValue47.xyz;
vec4 nativeValue48=sourceSat((r4).xxyy);r7.xyzw=nativeValue48.xyzw;
vec4 nativeValue49=((r7).wwww)*(uintBitsToFloat(uvec4(0x408435e5u,0x408435e5u,0x408435e5u,0x408435e5u)));r0.w=nativeValue49.w;
vec4 nativeValue50=fma((r7).xyzx,uintBitsToFloat(uvec4(0x3eea4e16u,0x40442108u,0x40086bcau,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0xc0042108u,0xc0a86bcau,0x00000000u)));r8.xyz=nativeValue50.xyz;
vec4 nativeValue51=uintBitsToFloat(uvec4(greaterThanEqual((r7).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3f4abcf9u,0x3f800000u,0x00000000u))))*0xffffffffu);r7.xyz=nativeValue51.xyz;
vec4 nativeValue52=uintBitsToFloat((floatBitsToUint((r7).xyxz))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x3f800000u)))));r9.xyw=nativeValue52.xyw;
vec4 nativeValue53=((r9).ywwy)+((r9).xywx);r7.xyz=nativeValue53.xyz;
vec4 nativeValue54=((r7).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r7.xyz=nativeValue54.xyz;
vec4 nativeValue55=((r7).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r7.xyz=nativeValue55.xyz;
vec4 nativeValue56=fract((r7).xyzx);r7.xyz=nativeValue56.xyz;
vec4 nativeValue57=((r8).xxxy)*((r7).xxxy);r6.xw=nativeValue57.xw;
vec4 nativeValue58=((r6).xxxw)*(uintBitsToFloat(uvec4(0x40000000u,0x00000000u,0x00000000u,0x40000000u)));r6.xw=nativeValue58.xw;
vec4 nativeValue59=((r6).wwww)+((r6).xxxx);r6.x=nativeValue59.x;
vec4 nativeValue60=fma((r7).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r6).xxxx);r6.x=nativeValue60.x;
vec4 nativeValue61=sourceSat(fma((r9).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r6).xxxx));r6.x=nativeValue61.x;
vec4 nativeValue62=fma((r6).xxxx,uintBitsToFloat(uvec4(0x3d051eb8u,0x3d051eb8u,0x3d051eb8u,0x3d051eb8u)),uintBitsToFloat(uvec4(0x3c8f5c29u,0x3c8f5c29u,0x3c8f5c29u,0x3c8f5c29u)));r9.x=nativeValue62.x;
vec4 nativeValue63=fma((r0).yyyy,uintBitsToFloat(uvec4(0x41d1caf4u,0xbf04b46cu,0xc0200004u,0xbfcd204bu)),uintBitsToFloat(uvec4(0xc105e900u,0x3fc8435fu,0x3f800000u,0x3f0e6e44u)));r10.xyzw=nativeValue63.xyzw;
vec4 nativeValue64=fma((r10).xxxy,(r0).zzzz,(r10).zzzw);r6.xw=nativeValue64.xw;
vec4 nativeValue65=uintBitsToFloat(uvec4(greaterThanEqual((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3e92c604u,0x3f800000u,0x00000000u))))*0xffffffffu);r7.xyz=nativeValue65.xyz;
vec4 nativeValue66=uintBitsToFloat((floatBitsToUint((r7).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r7.xyz=nativeValue66.xyz;
vec4 nativeValue67=((r7).yzyy)+((r7).xyxx);r7.xy=nativeValue67.xy;
vec4 nativeValue68=((r7).xyxx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x00000000u,0x00000000u)));r7.xy=nativeValue68.xy;
vec4 nativeValue69=((r7).xyxx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x00000000u,0x00000000u)));r7.xy=nativeValue69.xy;
vec4 nativeValue70=fract((r7).xyxx);r7.xy=nativeValue70.xy;
vec4 nativeValue71=((r6).xxxw)*((r7).xxxy);r6.xw=nativeValue71.xw;
vec4 nativeValue72=((r6).xxxw)+((r6).xxxw);r6.xw=nativeValue72.xw;
vec4 nativeValue73=sourceSat(((r6).wwww)+((r6).xxxx));r0.z=nativeValue73.z;
vec4 nativeValue74=((r0).zzzz)*((r6).yyyy);r9.y=nativeValue74.y;
vec4 nativeValue75=((r7).wwww)*((r7).wwww);r0.z=nativeValue75.z;
vec4 nativeValue76=sourceSat(fma((r8).zzzz,(r0).zzzz,(r0).wwww));r0.z=nativeValue76.z;
vec4 nativeValue77=(-((r0).zzzz))+((r7).wwww);r0.w=nativeValue77.w;
vec4 nativeValue78=fma((r4).xxxx,(r0).wwww,(r0).zzzz);r0.z=nativeValue78.z;
vec4 nativeValue79=sourceSat(fma((r0).yyyy,uintBitsToFloat(uvec4(0x40a76278u,0x40a76278u,0x40a76278u,0x40a76278u)),(r6).zzzz));r0.y=nativeValue79.y;
vec4 nativeValue80=fma((r0).zzzz,uintBitsToFloat(uvec4(0xbe14fca4u,0xbe80800eu,0xbdec01e6u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0x3e7cb3a2u,0x3e0568a5u,0x00000000u)));r6.xyz=nativeValue80.xyz;
vec4 nativeValue81=fma((r0).yyyy,(r6).xyzx,uintBitsToFloat(uvec4(0x3f800000u,0x3e161aa4u,0x00000000u,0x00000000u)));r6.xyz=nativeValue81.xyz;
vec4 nativeValue82=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000006u,0x00000006u,0x00000006u,0x00000006u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).xxxx));r0.x=nativeValue82.x;
uint nativeUavAddress83=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress83<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress83]=(r1).xyzw;
vec4 nativeValue84=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r1.xyzw=nativeValue84.xyzw;
uint nativeUavAddress85=(floatBitsToUint((r1).xxxx)).x;
if(nativeUavAddress85<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress85]=(r2).xyzw;
vec4 nativeValue86=(r3).xxxx;r5.w=nativeValue86.w;
uint nativeUavAddress87=(floatBitsToUint((r1).yyyy)).x;
if(nativeUavAddress87<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress87]=(r5).xyzw;
vec4 nativeValue88=(r3).yyyy;r6.w=nativeValue88.w;
uint nativeUavAddress89=(floatBitsToUint((r1).zzzz)).x;
if(nativeUavAddress89<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress89]=(r6).xyzw;
vec4 nativeValue90=(r3).zzzw;r9.zw=nativeValue90.zw;
uint nativeUavAddress91=(floatBitsToUint((r1).wwww)).x;
if(nativeUavAddress91<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress91]=(r9).xyzw;
vec4 nativeValue92=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000005u,0x00000005u,0x00000005u,0x00000005u)))));r0.y=nativeValue92.y;
vec4 nativeValue93=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r4.zw=nativeValue93.zw;
uint nativeUavAddress94=(floatBitsToUint((r0).yyyy)).x;
if(nativeUavAddress94<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress94]=(r4).xyzw;
}
return;
}

void main(){d2SourceCompute();}
