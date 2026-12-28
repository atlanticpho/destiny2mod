#version 430
layout(local_size_x=64,local_size_y=1,local_size_z=1)in;
uniform vec4 C_cb0[93];
uniform vec4 C_cb13[1];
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
vec4 nativeValue10=sourceLoad_t0(floatBitsToUint((r0).zzzz)).xyzw;r3.xyzw=nativeValue10.xyzw;
vec4 nativeValue11=sourceLoad_t0(floatBitsToUint((r0).wwww)).zxyw;r4.yz=nativeValue11.yz;
vec4 nativeValue12=sourceSat((r4).yyyy);r5.z=nativeValue12.z;
vec4 nativeValue13=fma((C_cb13[0]).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x3e800000u,0x3f000000u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0x3e800000u,0x3e800000u,0x00000000u)));r0.yz=nativeValue13.yz;
vec4 nativeValue14=roundEven((r0).yzyy);r6.xy=nativeValue14.xy;
vec4 nativeValue15=((r0).yyzy)+(-((r6).xxyx));r0.yz=nativeValue15.yz;
vec4 nativeValue16=fma(abs((r0).yzyy),uintBitsToFloat(uvec4(0xc1800000u,0xc1800000u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x41000000u,0x41000000u,0x00000000u,0x00000000u)));r6.xy=nativeValue16.xy;
vec4 nativeValue17=((r0).yyzy)*((r6).xxyx);r0.yz=nativeValue17.yz;
vec4 nativeValue18=fma(abs((r0).yzyy),uintBitsToFloat(uvec4(0x3e666666u,0x3e666666u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x3f466666u,0x3f466666u,0x00000000u,0x00000000u)));r6.xy=nativeValue18.xy;
vec4 nativeValue19=((r0).yyzy)*((r6).xxyx);r0.yz=nativeValue19.yz;
vec4 nativeValue20=sourceSat(fma((r0).yyzy,uintBitsToFloat(uvec4(0x00000000u,0x3f000000u,0x3f000000u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0x3f000000u,0x3f000000u,0x00000000u))));r0.yz=nativeValue20.yz;
vec4 nativeValue21=fma((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0xbf800000u,0x3f800000u,0x00000000u)),uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x00000000u)));r6.xyz=nativeValue21.xyz;
vec4 nativeValue22=fma((r0).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x3f800000u,0x00000000u,0x3f800000u)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f800000u,0x00000000u)));r0.yzw=nativeValue22.yzw;
vec4 nativeValue23=(-((r5).zzzz))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r6.w=nativeValue23.w;
vec4 nativeValue24=(-((r6).xxyz))+((r0).yyzw);r0.yzw=nativeValue24.yzw;
vec4 nativeValue25=fma((r6).wwww,(r0).yzwy,(r6).xyzx);r6.xyz=nativeValue25.xyz;
vec4 nativeValue26=fma((r5).zzzz,uintBitsToFloat(uvec4(0x00000000u,0xbe588e37u,0xc0047dbfu,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0x3fa40d45u,0x3f800000u,0x00000000u)));r0.yz=nativeValue26.yz;
vec4 nativeValue27=((r5).zzzz)*((r5).zzzz);r0.w=nativeValue27.w;
vec4 nativeValue28=sourceSat(fma((r0).yyyy,(r0).wwww,(r0).zzzz));r0.y=nativeValue28.y;
vec4 nativeValue29=fma((r0).yyyy,uintBitsToFloat(uvec4(0x3e75c28fu,0x3e75c28fu,0x3e75c28fu,0x3e75c28fu)),uintBitsToFloat(uvec4(0x3c23d70au,0x3c23d70au,0x3c23d70au,0x3c23d70au)));r0.y=nativeValue29.y;
vec4 nativeValue30=sourceSat((r2).wwww);r0.z=nativeValue30.z;
vec4 nativeValue31=((r0).zzzz)*(uintBitsToFloat(uvec4(0x415ccccdu,0x415ccccdu,0x415ccccdu,0x415ccccdu)));r0.w=nativeValue31.w;
vec4 nativeValue32=fma((r0).zzzz,uintBitsToFloat(uvec4(0xc623c000u,0x401ead7du,0xc0200000u,0x00000000u)),uintBitsToFloat(uvec4(0x44220000u,0x00000000u,0x40200000u,0x00000000u)));r7.xyz=nativeValue32.xyz;
vec4 nativeValue33=((r0).zzzz)*((r0).zzzz);r7.w=nativeValue33.w;
vec4 nativeValue34=fma((r7).xxxx,(r7).wwww,(r0).wwww);r0.w=nativeValue34.w;
vec4 nativeValue35=uintBitsToFloat(uvec4(greaterThanEqual((r0).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x3d4ccccdu,0x3f800000u,0x00000000u))))*0xffffffffu);r8.xyz=nativeValue35.xyz;
vec4 nativeValue36=uintBitsToFloat((floatBitsToUint((r8).xyxz))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x3f800000u)))));r8.xyw=nativeValue36.xyw;
vec4 nativeValue37=((r8).ywwy)+((r8).xywx);r8.xyz=nativeValue37.xyz;
vec4 nativeValue38=((r8).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r8.xyz=nativeValue38.xyz;
vec4 nativeValue39=((r8).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r8.xyz=nativeValue39.xyz;
vec4 nativeValue40=fract((r8).xyzx);r8.xyz=nativeValue40.xyz;
vec4 nativeValue41=((r0).wwww)*((r8).xxxx);r8.x=nativeValue41.x;
vec4 nativeValue42=((r8).xxxy)*(uintBitsToFloat(uvec4(0x40000000u,0x00000000u,0x00000000u,0x40000000u)));r7.xw=nativeValue42.xw;
vec4 nativeValue43=((r7).wwww)+((r7).xxxx);r0.w=nativeValue43.w;
vec4 nativeValue44=fma((r8).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r0).wwww);r0.w=nativeValue44.w;
vec4 nativeValue45=sourceSat(fma((r8).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r0).wwww));r0.w=nativeValue45.w;
vec4 nativeValue46=((r0).wwww)*((r0).yyyy);r0.y=nativeValue46.y;
vec4 nativeValue47=sourceSat(fma((C_cb0[4]).yyyy,uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)),uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0xbf000000u,0xbf000000u))));r0.w=nativeValue47.w;
vec4 nativeValue48=fma((r0).wwww,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)),uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r0.w=nativeValue48.w;
vec4 nativeValue49=((r0).wwww)*((r0).yyyy);r8.y=nativeValue49.y;
vec4 nativeValue50=uintBitsToFloat(uvec4(greaterThanEqual((r0).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x3ece81aau,0x3f19999au,0x3f800000u))))*0xffffffffu);r9.xyzw=nativeValue50.xyzw;
vec4 nativeValue51=uintBitsToFloat((floatBitsToUint((r9).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r9.xyzw=nativeValue51.xyzw;
vec4 nativeValue52=((r9).yyzw)+((r9).xxyz);r0.yzw=nativeValue52.yzw;
vec4 nativeValue53=((r0).yyzw)+(uintBitsToFloat(uvec4(0x00000000u,0x358637bdu,0x358637bdu,0x358637bdu)));r0.yzw=nativeValue53.yzw;
vec4 nativeValue54=((r0).yyzw)*(uintBitsToFloat(uvec4(0x00000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r0.yzw=nativeValue54.yzw;
vec4 nativeValue55=fract((r0).yyzw);r0.yzw=nativeValue55.yzw;
vec4 nativeValue56=((r7).yyyz)*((r0).yyyw);r0.yw=nativeValue56.yw;
vec4 nativeValue57=((r0).yyzy)+((r0).yyzy);r0.yz=nativeValue57.yz;
vec4 nativeValue58=((r0).zzzz)+((r0).yyyy);r0.y=nativeValue58.y;
vec4 nativeValue59=fma((r0).wwww,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r0).yyyy);r0.y=nativeValue59.y;
vec4 nativeValue60=sourceMin((r0).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue60.y;
vec4 nativeValue61=sourceSat(((C_cb0[3]).xxxx)+((C_cb0[3]).xxxx));r0.z=nativeValue61.z;
vec4 nativeValue62=((r0).zzzz)*((r0).yyyy);r8.z=nativeValue62.z;
vec4 nativeValue63=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000009u,0x00000009u,0x00000009u,0x00000009u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).xxxx));r0.x=nativeValue63.x;
vec4 nativeValue64=uintBitsToFloat(uvec4(0x3a83126fu,0x38d1b717u,0x00000000u,0x00000000u));r5.xyw=nativeValue64.xyw;
uint nativeUavAddress65=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress65<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress65]=(r5).xyzw;
vec4 nativeValue66=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r7.xyzw=nativeValue66.xyzw;
vec4 nativeValue67=uintBitsToFloat(uvec4(0x3ecccccdu,0x3e4ccccdu,0x00000000u,0x00000000u));r5.xyw=nativeValue67.xyw;
uint nativeUavAddress68=(floatBitsToUint((r7).xxxx)).x;
if(nativeUavAddress68<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress68]=(r5).xyzw;
uint nativeUavAddress69=(floatBitsToUint((r7).yyyy)).x;
if(nativeUavAddress69<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress69]=(r1).xyzw;
uint nativeUavAddress70=(floatBitsToUint((r7).zzzz)).x;
if(nativeUavAddress70<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress70]=(r2).xyzw;
vec4 nativeValue71=(r3).xxxx;r6.w=nativeValue71.w;
uint nativeUavAddress72=(floatBitsToUint((r7).wwww)).x;
if(nativeUavAddress72<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress72]=(r6).xyzw;
vec4 nativeValue73=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000005u,0x00000006u,0x00000007u,0x00000008u)))));r1.xyzw=nativeValue73.xyzw;
uint nativeUavAddress74=(floatBitsToUint((r1).xxxx)).x;
if(nativeUavAddress74<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress74]=(r5).zwzw;
vec4 nativeValue75=(r3).yzyy;r2.xy=nativeValue75.xy;
vec4 nativeValue76=(r5).zzzz;r2.zw=nativeValue76.zw;
uint nativeUavAddress77=(floatBitsToUint((r1).yyyy)).x;
if(nativeUavAddress77<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress77]=(r2).xyzw;
vec4 nativeValue78=(r2).wwww;r8.x=nativeValue78.x;
vec4 nativeValue79=(r3).wwww;r8.w=nativeValue79.w;
uint nativeUavAddress80=(floatBitsToUint((r1).zzzz)).x;
if(nativeUavAddress80<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress80]=(r8).xyzw;
vec4 nativeValue81=(r5).zzzw;r4.xw=nativeValue81.xw;
uint nativeUavAddress82=(floatBitsToUint((r1).wwww)).x;
if(nativeUavAddress82<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress82]=(r4).xyzw;
}
return;
}

void main(){d2SourceCompute();}
