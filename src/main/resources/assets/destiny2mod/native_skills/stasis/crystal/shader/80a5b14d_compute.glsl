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
vec4 nativeValue9=sourceLoad_t0(floatBitsToUint((r0).zzzz)).zxyw;r0.yz=nativeValue9.yz;
vec4 nativeValue10=sourceSat((r1).wwww);r0.w=nativeValue10.w;
vec4 nativeValue11=fma((r0).wwww,uintBitsToFloat(uvec4(0xc1fe7ba0u,0xbe6ec80cu,0x40955556u,0x3ecda709u)),uintBitsToFloat(uvec4(0x3fe2bae0u,0x3e18850au,0x00000000u,0x3f2ebd3cu)));r3.xyzw=nativeValue11.xyzw;
vec4 nativeValue12=((r0).wwww)*((r0).wwww);r4.x=nativeValue12.x;
vec4 nativeValue13=fma((r3).xyxx,(r4).xxxx,(r3).zwzz);r3.xy=nativeValue13.xy;
vec4 nativeValue14=uintBitsToFloat(uvec4(greaterThanEqual((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3e6b851fu,0x3f800000u))))*0xffffffffu);r4.yzw=nativeValue14.yzw;
vec4 nativeValue15=uintBitsToFloat((floatBitsToUint((r4).yzyw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x3f800000u)))));r5.xyw=nativeValue15.xyw;
vec4 nativeValue16=((r5).yyww)+((r5).xxyw);r4.yzw=nativeValue16.yzw;
vec4 nativeValue17=((r4).yyzw)+(uintBitsToFloat(uvec4(0x00000000u,0x358637bdu,0x358637bdu,0x358637bdu)));r4.yzw=nativeValue17.yzw;
vec4 nativeValue18=((r4).yyzw)*(uintBitsToFloat(uvec4(0x00000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r4.yzw=nativeValue18.yzw;
vec4 nativeValue19=fract((r4).yyzw);r4.yzw=nativeValue19.yzw;
vec4 nativeValue20=((r3).xyxx)*((r4).yzyy);r3.xy=nativeValue20.xy;
vec4 nativeValue21=((r3).xyxx)*(uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x00000000u,0x00000000u)));r3.xy=nativeValue21.xy;
vec4 nativeValue22=((r3).yyyy)+((r3).xxxx);r3.x=nativeValue22.x;
vec4 nativeValue23=fma((r4).wwww,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r3).xxxx);r3.x=nativeValue23.x;
vec4 nativeValue24=sourceSat(fma((r5).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r3).xxxx));r3.w=nativeValue24.w;
vec4 nativeValue25=fma((r0).wwww,uintBitsToFloat(uvec4(0xc219480au,0xbe8e8d11u,0x40955556u,0x3ebe4170u)),uintBitsToFloat(uvec4(0x40418b72u,0x3e6d65e4u,0x00000000u,0x3f2ccc57u)));r5.xyzw=nativeValue25.xyzw;
vec4 nativeValue26=fma((r5).xxyx,(r4).xxxx,(r5).zzwz);r4.yz=nativeValue26.yz;
vec4 nativeValue27=uintBitsToFloat(uvec4(greaterThanEqual((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x3e6147aeu,0x3f800000u,0x00000000u))))*0xffffffffu);r5.xyz=nativeValue27.xyz;
vec4 nativeValue28=uintBitsToFloat((floatBitsToUint((r5).xyxz))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x3f800000u)))));r5.xyw=nativeValue28.xyw;
vec4 nativeValue29=((r5).ywwy)+((r5).xywx);r5.xyz=nativeValue29.xyz;
vec4 nativeValue30=((r5).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r5.xyz=nativeValue30.xyz;
vec4 nativeValue31=((r5).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r5.xyz=nativeValue31.xyz;
vec4 nativeValue32=fract((r5).xyzx);r5.xyz=nativeValue32.xyz;
vec4 nativeValue33=((r4).yyzy)*((r5).xxyx);r4.yz=nativeValue33.yz;
vec4 nativeValue34=((r4).yyzy)*(uintBitsToFloat(uvec4(0x00000000u,0x40000000u,0x40000000u,0x00000000u)));r4.yz=nativeValue34.yz;
vec4 nativeValue35=((r4).zzzz)+((r4).yyyy);r4.y=nativeValue35.y;
vec4 nativeValue36=fma((r5).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r4).yyyy);r4.y=nativeValue36.y;
vec4 nativeValue37=sourceSat(fma((r5).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r4).yyyy));r5.w=nativeValue37.w;
vec4 nativeValue38=fma((r0).wwww,uintBitsToFloat(uvec4(0xbde5c1c6u,0xc005d174u,0x40c66666u,0x3da8a8b1u)),uintBitsToFloat(uvec4(0x3f99ff04u,0x3f800000u,0x00000000u,0x3f6aeaeau)));r6.xyzw=nativeValue38.xyzw;
vec4 nativeValue39=sourceSat(fma((r6).xxxx,(r4).xxxx,(r6).yyyy));r4.y=nativeValue39.y;
vec4 nativeValue40=fma((r4).yyyy,uintBitsToFloat(uvec4(0x3f3e76c8u,0x3f3e76c8u,0x3f3e76c8u,0x3f3e76c8u)),uintBitsToFloat(uvec4(0x3fa0c49cu,0x3fa0c49cu,0x3fa0c49cu,0x3fa0c49cu)));r4.y=nativeValue40.y;
vec4 nativeValue41=fma((r4).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0xbf000000u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0x3f000000u,0x00000000u,0x00000000u)));r7.xy=nativeValue41.xy;
vec4 nativeValue42=uintBitsToFloat(uvec4(greaterThanEqual((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3e19999au,0x3f800000u))))*0xffffffffu);r4.yzw=nativeValue42.yzw;
vec4 nativeValue43=uintBitsToFloat((floatBitsToUint((r4).yzyw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x3f800000u)))));r8.xyw=nativeValue43.xyw;
vec4 nativeValue44=((r8).yyww)+((r8).xxyw);r4.yzw=nativeValue44.yzw;
vec4 nativeValue45=((r4).yyzw)+(uintBitsToFloat(uvec4(0x00000000u,0x358637bdu,0x358637bdu,0x358637bdu)));r4.yzw=nativeValue45.yzw;
vec4 nativeValue46=((r4).yyzw)*(uintBitsToFloat(uvec4(0x00000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r4.yzw=nativeValue46.yzw;
vec4 nativeValue47=fract((r4).yyzw);r4.yzw=nativeValue47.yzw;
vec4 nativeValue48=((r6).zzwz)*((r4).yyzy);r4.yz=nativeValue48.yz;
vec4 nativeValue49=((r4).yyzy)*(uintBitsToFloat(uvec4(0x00000000u,0x40000000u,0x40000000u,0x00000000u)));r4.yz=nativeValue49.yz;
vec4 nativeValue50=((r4).zzzz)+((r4).yyyy);r4.y=nativeValue50.y;
vec4 nativeValue51=fma((r4).wwww,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r4).yyyy);r4.y=nativeValue51.y;
vec4 nativeValue52=fma((r8).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r4).yyyy);r4.y=nativeValue52.y;
vec4 nativeValue53=sourceMin((r4).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r4.y=nativeValue53.y;
vec4 nativeValue54=fma((r4).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x40e00000u,0xbe99999cu,0xbe99999cu)),uintBitsToFloat(uvec4(0x00000000u,0x3f800000u,0x3f99999au,0x3f99999au)));r4.yzw=nativeValue54.yzw;
vec4 nativeValue55=sourceSat((C_cb0[4]).zzzz);r6.x=nativeValue55.x;
vec4 nativeValue56=fma((r6).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x3ef8c9fbu,0x40108d3fu,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0xbfa11a7eu,0x00000000u)));r6.yz=nativeValue56.yz;
vec4 nativeValue57=uintBitsToFloat(uvec4(greaterThanEqual((r6).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x3f35c28fu,0x3f800000u,0x00000000u))))*0xffffffffu);r8.xyz=nativeValue57.xyz;
vec4 nativeValue58=uintBitsToFloat((floatBitsToUint((r8).xyxz))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x3f800000u)))));r8.xyw=nativeValue58.xyw;
vec4 nativeValue59=((r8).ywwy)+((r8).xywx);r8.xyz=nativeValue59.xyz;
vec4 nativeValue60=((r8).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r8.xyz=nativeValue60.xyz;
vec4 nativeValue61=((r8).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r8.xyz=nativeValue61.xyz;
vec4 nativeValue62=fract((r8).xyzx);r8.xyz=nativeValue62.xyz;
vec4 nativeValue63=((r6).yzyy)*((r8).xyxx);r6.xy=nativeValue63.xy;
vec4 nativeValue64=((r6).xyxx)*(uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x00000000u,0x00000000u)));r6.xy=nativeValue64.xy;
vec4 nativeValue65=((r6).yyyy)+((r6).xxxx);r6.x=nativeValue65.x;
vec4 nativeValue66=fma((r8).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r6).xxxx);r6.x=nativeValue66.x;
vec4 nativeValue67=sourceSat(fma((r8).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r6).xxxx));r6.x=nativeValue67.x;
vec4 nativeValue68=fma((r6).xxxx,uintBitsToFloat(uvec4(0xbe99999au,0x3e4cccd0u,0x3e4cccd0u,0x00000000u)),uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)));r6.xyz=nativeValue68.xyz;
vec4 nativeValue69=((r4).yzwy)*((r6).xyzx);r6.xyz=nativeValue69.xyz;
vec4 nativeValue70=fma((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0xbde96463u,0x41350d79u,0xc0229a0fu)),uintBitsToFloat(uvec4(0x00000000u,0x3fb87b78u,0x00000000u,0x3f9b4eecu)));r8.xyzw=nativeValue70.xyzw;
vec4 nativeValue71=fma((r8).xyxx,(r4).xxxx,(r8).zwzz);r4.xy=nativeValue71.xy;
vec4 nativeValue72=uintBitsToFloat(uvec4(greaterThanEqual((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x3db4fc61u,0x3f800000u,0x00000000u))))*0xffffffffu);r8.xyz=nativeValue72.xyz;
vec4 nativeValue73=uintBitsToFloat((floatBitsToUint((r8).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r8.xyz=nativeValue73.xyz;
vec4 nativeValue74=((r8).yyyz)+((r8).xxxy);r4.zw=nativeValue74.zw;
vec4 nativeValue75=((r4).zzzw)+(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x358637bdu,0x358637bdu)));r4.zw=nativeValue75.zw;
vec4 nativeValue76=((r4).zzzw)*(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f000000u,0x3f000000u)));r4.zw=nativeValue76.zw;
vec4 nativeValue77=fract((r4).zzzw);r4.zw=nativeValue77.zw;
vec4 nativeValue78=((r4).xyxx)*((r4).zwzz);r4.xy=nativeValue78.xy;
vec4 nativeValue79=((r4).xyxx)+((r4).xyxx);r4.xy=nativeValue79.xy;
vec4 nativeValue80=sourceSat(((r4).yyyy)+((r4).xxxx));r7.w=nativeValue80.w;
vec4 nativeValue81=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000006u,0x00000006u,0x00000006u,0x00000006u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).xxxx));r0.x=nativeValue81.x;
vec4 nativeValue82=uintBitsToFloat(uvec4(0x40000000u,0x3e99999au,0x00000000u,0x00000000u));r3.xy=nativeValue82.xy;
vec4 nativeValue83=(C_cb0[3]).yyyy;r3.z=nativeValue83.z;
uint nativeUavAddress84=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress84<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress84]=(r3).xyzw;
vec4 nativeValue85=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r3.xyzw=nativeValue85.xyzw;
vec4 nativeValue86=uintBitsToFloat(uvec4(0x40800000u,0x3f000000u,0x00000000u,0x00000000u));r5.xyz=nativeValue86.xyz;
uint nativeUavAddress87=(floatBitsToUint((r3).xxxx)).x;
if(nativeUavAddress87<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress87]=(r5).xyzw;
uint nativeUavAddress88=(floatBitsToUint((r3).yyyy)).x;
if(nativeUavAddress88<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress88]=(r1).xyzw;
uint nativeUavAddress89=(floatBitsToUint((r3).zzzz)).x;
if(nativeUavAddress89<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress89]=(r2).xyzw;
vec4 nativeValue90=(r0).yyyy;r6.w=nativeValue90.w;
uint nativeUavAddress91=(floatBitsToUint((r3).wwww)).x;
if(nativeUavAddress91<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress91]=(r6).xyzw;
vec4 nativeValue92=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000005u,0x00000005u,0x00000005u,0x00000005u)))));r0.y=nativeValue92.y;
vec4 nativeValue93=(r0).zzzz;r7.z=nativeValue93.z;
uint nativeUavAddress94=(floatBitsToUint((r0).yyyy)).x;
if(nativeUavAddress94<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress94]=(r7).xyzw;
}
return;
}

void main(){d2SourceCompute();}
