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
vec4 nativeValue5=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000005u,0x00000005u,0x00000005u,0x00000005u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).yyyy));r0.y=nativeValue5.y;
vec4 nativeValue6=sourceLoad_t0(floatBitsToUint((r0).yyyy)).xyzw;r1.xyzw=nativeValue6.xyzw;
vec4 nativeValue7=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r2.xyzw=nativeValue7.xyzw;
vec4 nativeValue8=sourceLoad_t0(floatBitsToUint((r2).xxxx)).xyzw;r3.xyzw=nativeValue8.xyzw;
vec4 nativeValue9=sourceLoad_t0(floatBitsToUint((r2).yyyy)).xyzw;r4.xyzw=nativeValue9.xyzw;
vec4 nativeValue10=sourceLoad_t0(floatBitsToUint((r2).zzzz)).yzwx;r5.xyzw=nativeValue10.xyzw;
vec4 nativeValue11=sourceLoad_t0(floatBitsToUint((r2).wwww)).yxzw;r2.xy=nativeValue11.xy;
vec4 nativeValue12=sourceSat((r4).wwww);r0.y=nativeValue12.y;
vec4 nativeValue13=fma((r0).yyyy,uintBitsToFloat(uvec4(0x4462cb4cu,0xbe43f706u,0x3f666666u,0x00000000u)),uintBitsToFloat(uvec4(0xc31746cdu,0x3ed95b79u,0x3dcccccdu,0x00000000u)));r6.xyz=nativeValue13.xyz;
vec4 nativeValue14=fma((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0xc0047dbfu,0xbed51dacu)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f800000u,0x3e3b7b29u)));r0.zw=nativeValue14.zw;
vec4 nativeValue15=((r0).yyyy)*((r0).yyyy);r7.x=nativeValue15.x;
vec4 nativeValue16=fma((r6).xxxy,(r7).xxxx,(r0).zzzw);r0.zw=nativeValue16.zw;
vec4 nativeValue17=uintBitsToFloat(uvec4(greaterThanEqual((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3deeef1cu,0x3f800000u,0x00000000u))))*0xffffffffu);r7.xyz=nativeValue17.xyz;
vec4 nativeValue18=uintBitsToFloat((floatBitsToUint((r7).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r7.xyz=nativeValue18.xyz;
vec4 nativeValue19=((r7).yzyy)+((r7).xyxx);r7.xy=nativeValue19.xy;
vec4 nativeValue20=((r7).xyxx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x00000000u,0x00000000u)));r7.xy=nativeValue20.xy;
vec4 nativeValue21=((r7).xyxx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x00000000u,0x00000000u)));r7.xy=nativeValue21.xy;
vec4 nativeValue22=fract((r7).xyxx);r7.xy=nativeValue22.xy;
vec4 nativeValue23=((r0).zzwz)*((r7).xxyx);r0.yz=nativeValue23.yz;
vec4 nativeValue24=((r0).yyzy)+((r0).yyzy);r0.yz=nativeValue24.yz;
vec4 nativeValue25=sourceSat(((r0).zzzz)+((r0).yyyy));r0.y=nativeValue25.y;
vec4 nativeValue26=fma((r0).yyyy,uintBitsToFloat(uvec4(0x3be56041u,0x3be56041u,0x3be56041u,0x3be56041u)),uintBitsToFloat(uvec4(0x3b449ba6u,0x3b449ba6u,0x3b449ba6u,0x3b449ba6u)));r0.y=nativeValue26.y;
vec4 nativeValue27=sourceSat((r1).wwww);r0.z=nativeValue27.z;
vec4 nativeValue28=fma((r0).zzzz,uintBitsToFloat(uvec4(0xc623c000u,0x40154afdu,0x415ccccdu,0x3eb326c0u)),uintBitsToFloat(uvec4(0x44220000u,0xc06b22e6u,0x00000000u,0x3f7dcc42u)));r7.xyzw=nativeValue28.xyzw;
vec4 nativeValue29=((r0).zzzz)*((r0).zzzz);r0.w=nativeValue29.w;
vec4 nativeValue30=fma((r7).xyxx,(r0).wwww,(r7).zwzz);r7.xy=nativeValue30.xy;
vec4 nativeValue31=uintBitsToFloat(uvec4(greaterThanEqual((r0).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x3d4ccccdu,0x3f800000u,0x00000000u))))*0xffffffffu);r8.xyz=nativeValue31.xyz;
vec4 nativeValue32=uintBitsToFloat((floatBitsToUint((r8).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r8.xyz=nativeValue32.xyz;
vec4 nativeValue33=((r8).yyyz)+((r8).xxxy);r7.zw=nativeValue33.zw;
vec4 nativeValue34=((r7).zzzw)+(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x358637bdu,0x358637bdu)));r7.zw=nativeValue34.zw;
vec4 nativeValue35=((r7).zzzw)*(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f000000u,0x3f000000u)));r7.zw=nativeValue35.zw;
vec4 nativeValue36=fract((r7).zzzw);r7.zw=nativeValue36.zw;
vec4 nativeValue37=((r7).xyxx)*((r7).zwzz);r7.xy=nativeValue37.xy;
vec4 nativeValue38=((r7).xyxx)+((r7).xyxx);r7.xy=nativeValue38.xy;
vec4 nativeValue39=sourceSat(((r7).yyyy)+((r7).xxxx));r7.x=nativeValue39.x;
vec4 nativeValue40=((r0).yyyy)*((r7).xxxx);r0.y=nativeValue40.y;
vec4 nativeValue41=sourceSat(fma((C_cb0[2]).yyyy,uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)),uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0xbf000000u,0xbf000000u))));r7.x=nativeValue41.x;
vec4 nativeValue42=fma((r7).xxxx,uintBitsToFloat(uvec4(0x3f400000u,0x3f400000u,0x3f400000u,0x3f400000u)),uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)));r7.x=nativeValue42.x;
vec4 nativeValue43=((r0).yyyy)*((r7).xxxx);r6.w=nativeValue43.w;
vec4 nativeValue44=sourceSat((r5).wwww);r0.y=nativeValue44.y;
vec4 nativeValue45=fma((r0).yyyy,uintBitsToFloat(uvec4(0x3d996851u,0x4107c1efu,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0xc0ef83deu,0x00000000u,0x00000000u)));r7.xy=nativeValue45.xy;
vec4 nativeValue46=uintBitsToFloat(uvec4(greaterThanEqual((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3f63d70au,0x3f800000u,0x00000000u))))*0xffffffffu);r8.xyz=nativeValue46.xyz;
vec4 nativeValue47=uintBitsToFloat((floatBitsToUint((r8).xyxz))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x3f800000u)))));r8.xyw=nativeValue47.xyw;
vec4 nativeValue48=((r8).ywwy)+((r8).xywx);r8.xyz=nativeValue48.xyz;
vec4 nativeValue49=((r8).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r8.xyz=nativeValue49.xyz;
vec4 nativeValue50=((r8).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r8.xyz=nativeValue50.xyz;
vec4 nativeValue51=fract((r8).xyzx);r8.xyz=nativeValue51.xyz;
vec4 nativeValue52=((r7).xyxx)*((r8).xyxx);r7.xy=nativeValue52.xy;
vec4 nativeValue53=((r7).xyxx)*(uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x00000000u,0x00000000u)));r7.xy=nativeValue53.xy;
vec4 nativeValue54=((r7).yyyy)+((r7).xxxx);r0.y=nativeValue54.y;
vec4 nativeValue55=fma((r8).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r0).yyyy);r0.y=nativeValue55.y;
vec4 nativeValue56=sourceSat(fma((r8).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r0).yyyy));r0.y=nativeValue56.y;
vec4 nativeValue57=fma((r0).yyyy,uintBitsToFloat(uvec4(0x44354000u,0x44354000u,0x44354000u,0x44354000u)),uintBitsToFloat(uvec4(0x41c80000u,0x41c80000u,0x41c80000u,0x41c80000u)));r0.y=nativeValue57.y;
vec4 nativeValue58=fma((r0).zzzz,uintBitsToFloat(uvec4(0xbf1cfadfu,0x40d17ceeu,0xbf25be5eu,0x410b0dccu)),uintBitsToFloat(uvec4(0xbcb708abu,0xc162f570u,0x3f800000u,0xbf86b69eu)));r7.xyzw=nativeValue58.xyzw;
vec4 nativeValue59=fma((r7).xyxx,(r0).wwww,(r7).zwzz);r7.xy=nativeValue59.xy;
vec4 nativeValue60=uintBitsToFloat(uvec4(greaterThanEqual((r0).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x3f28f5c3u,0x3f800000u,0x00000000u))))*0xffffffffu);r8.xyz=nativeValue60.xyz;
vec4 nativeValue61=uintBitsToFloat((floatBitsToUint((r8).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r8.xyz=nativeValue61.xyz;
vec4 nativeValue62=((r8).yyyz)+((r8).xxxy);r0.zw=nativeValue62.zw;
vec4 nativeValue63=((r0).zzzw)+(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x358637bdu,0x358637bdu)));r0.zw=nativeValue63.zw;
vec4 nativeValue64=((r0).zzzw)*(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f000000u,0x3f000000u)));r0.zw=nativeValue64.zw;
vec4 nativeValue65=fract((r0).zzzw);r0.zw=nativeValue65.zw;
vec4 nativeValue66=((r7).xxxy)*((r0).zzzw);r0.zw=nativeValue66.zw;
vec4 nativeValue67=((r0).zzzw)+((r0).zzzw);r0.zw=nativeValue67.zw;
vec4 nativeValue68=sourceSat(((r0).wwww)+((r0).zzzz));r0.z=nativeValue68.z;
vec4 nativeValue69=((r0).zzzz)*((r0).yyyy);r7.x=nativeValue69.x;
vec4 nativeValue70=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000006u,0x00000006u,0x00000006u,0x00000006u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).xxxx));r0.x=nativeValue70.x;
uint nativeUavAddress71=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress71<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress71]=(r1).xyzw;
vec4 nativeValue72=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r1.xyzw=nativeValue72.xyzw;
uint nativeUavAddress73=(floatBitsToUint((r1).xxxx)).x;
if(nativeUavAddress73<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress73]=(r3).xyzw;
vec4 nativeValue74=(r4).xyxx;r6.xy=nativeValue74.xy;
uint nativeUavAddress75=(floatBitsToUint((r1).yyyy)).x;
if(nativeUavAddress75<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress75]=(r6).xyzw;
vec4 nativeValue76=(r4).zzwz;r7.yz=nativeValue76.yz;
vec4 nativeValue77=(r5).wwww;r7.w=nativeValue77.w;
uint nativeUavAddress78=(floatBitsToUint((r1).zzzz)).x;
if(nativeUavAddress78<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress78]=(r7).xyzw;
vec4 nativeValue79=(r2).yyyy;r5.w=nativeValue79.w;
uint nativeUavAddress80=(floatBitsToUint((r1).wwww)).x;
if(nativeUavAddress80<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress80]=(r5).xyzw;
vec4 nativeValue81=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000005u,0x00000005u,0x00000005u,0x00000005u)))));r0.y=nativeValue81.y;
vec4 nativeValue82=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.yzw=nativeValue82.yzw;
uint nativeUavAddress83=(floatBitsToUint((r0).yyyy)).x;
if(nativeUavAddress83<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress83]=(r2).xyzw;
}
return;
}

void main(){d2SourceCompute();}
