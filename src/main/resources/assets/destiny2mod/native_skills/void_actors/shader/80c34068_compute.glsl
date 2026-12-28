#version 430
layout(local_size_x=64,local_size_y=1,local_size_z=1)in;
uniform vec4 C_cb0[181];
uniform vec4 C_cb9[64];
uniform vec4 C_cb10[1];
layout(std430,binding=0)writeonly buffer OriginalUav_u0{vec4 nativeU_u0[];};
layout(std430,binding=1)writeonly buffer OriginalUav_u1{vec4 nativeU_u1[];};
uniform sampler3D C_t1_s1;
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
vec4 nativeValue0=(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)))+((C_cb0[89]).xxxx);r0.x=nativeValue0.x;
vec4 nativeValue1=uintBitsToFloat(sourceFtou((r0).xxxx));r0.x=nativeValue1.x;
vec4 nativeValue2=uintBitsToFloat(uvec4(lessThan(floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx),floatBitsToUint((r0).xxxx)))*0xffffffffu);r0.x=nativeValue2.x;
if(floatBitsToUint((r0).xxxx).x!=0u){
vec4 nativeValue3=uintBitsToFloat(sourceFtou((C_cb0[91]).xxxx));r0.x=nativeValue3.x;
vec4 nativeValue4=uintBitsToFloat(sourceFtou((C_cb0[90]).xxxx));r0.y=nativeValue4.y;
vec4 nativeValue5=uintBitsToFloat((floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx))<<(floatBitsToUint(uintBitsToFloat(uvec4(0x00000002u,0x00000002u,0x00000002u,0x00000002u)))&uvec4(31u)));r0.z=nativeValue5.z;
vec4 nativeValue6=uintBitsToFloat((floatBitsToUint((r0).zzzz))+(floatBitsToUint((r0).xyxx)));r0.xy=nativeValue6.xy;
vec4 nativeValue7=sourceLoad_t0(floatBitsToUint((r0).yyyy)).xyzw;r1.xyzw=nativeValue7.xyzw;
vec4 nativeValue8=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000000u)))));r2.xyz=nativeValue8.xyz;
vec4 nativeValue9=sourceLoad_t0(floatBitsToUint((r2).xxxx)).xyzw;r3.xyzw=nativeValue9.xyzw;
vec4 nativeValue10=sourceLoad_t0(floatBitsToUint((r2).yyyy)).xyzw;r4.xyzw=nativeValue10.xyzw;
vec4 nativeValue11=sourceLoad_t0(floatBitsToUint((r2).zzzz)).xyzw;r2.xyz=nativeValue11.xyz;
vec4 nativeValue12=(uintBitsToFloat(uvec4(0x41a00000u,0x41a00000u,0x41a00000u,0x41a00000u)))*((C_cb0[22]).xxxx);r0.y=nativeValue12.y;
vec4 nativeValue13=sourceSat((r3).wwww);r0.w=nativeValue13.w;
vec4 nativeValue14=fma((r0).wwww,uintBitsToFloat(uvec4(0x4970f0f1u,0x4970f0f1u,0x4970f0f1u,0x4970f0f1u)),uintBitsToFloat(uvec4(0xc970f0e1u,0xc970f0e1u,0xc970f0e1u,0xc970f0e1u)));r5.x=nativeValue14.x;
vec4 nativeValue15=uintBitsToFloat(uvec4(greaterThanEqual((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x3f7fffefu,0x3f800000u,0x00000000u))))*0xffffffffu);r5.yz=nativeValue15.yz;
vec4 nativeValue16=uintBitsToFloat((floatBitsToUint((r5).yyzy))&(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x3f800000u,0x3f800000u,0x00000000u)))));r6.yz=nativeValue16.yz;
vec4 nativeValue17=((r6).zzzz)+((r6).yyyy);r0.w=nativeValue17.w;
vec4 nativeValue18=((r0).wwww)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu)));r0.w=nativeValue18.w;
vec4 nativeValue19=((r0).wwww)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r0.w=nativeValue19.w;
vec4 nativeValue20=fract((r0).wwww);r0.w=nativeValue20.w;
vec4 nativeValue21=((r5).xxxx)*((r0).wwww);r6.x=nativeValue21.x;
vec4 nativeValue22=((r6).xzxx)*(uintBitsToFloat(uvec4(0x40000000u,0x3f800000u,0x00000000u,0x00000000u)));r5.xy=nativeValue22.xy;
vec4 nativeValue23=sourceSat(((r5).yyyy)+((r5).xxxx));r0.w=nativeValue23.w;
vec4 nativeValue24=fma((r1).wwww,uintBitsToFloat(uvec4(0x40828f5cu,0x3f828f5cu,0x3f0f044au,0x3e9ed77fu)),uintBitsToFloat(uvec4(0x3f6b851fu,0x3ea8f5c3u,0x3e851eb8u,0x3f0a3d71u)));r5.xyzw=nativeValue24.xyzw;
vec4 nativeValue25=fma((r1).wwww,uintBitsToFloat(uvec4(0x3fea3d71u,0x4045c28fu,0x3ec7ae14u,0x3f5eb852u)),uintBitsToFloat(uvec4(0x3df5c28fu,0x3ebd70a4u,0x3e23d70au,0x3f4a3d71u)));r6.xyzw=nativeValue25.xyzw;
vec4 nativeValue26=roundEven((r5).xyzw);r7.xyzw=nativeValue26.xyzw;
vec4 nativeValue27=((r5).xyzw)+(-((r7).xyzw));r5.xyzw=nativeValue27.xyzw;
vec4 nativeValue28=fma(abs((r5).xyzw),uintBitsToFloat(uvec4(0xc1800000u,0xc1800000u,0xc1800000u,0xc1800000u)),uintBitsToFloat(uvec4(0x41000000u,0x41000000u,0x41000000u,0x41000000u)));r7.xyzw=nativeValue28.xyzw;
vec4 nativeValue29=((r5).xyzw)*((r7).xyzw);r5.xyzw=nativeValue29.xyzw;
vec4 nativeValue30=roundEven((r6).xyzw);r7.xyzw=nativeValue30.xyzw;
vec4 nativeValue31=((r6).xyzw)+(-((r7).xyzw));r6.xyzw=nativeValue31.xyzw;
vec4 nativeValue32=fma(abs((r6).xyzw),uintBitsToFloat(uvec4(0xc1800000u,0xc1800000u,0xc1800000u,0xc1800000u)),uintBitsToFloat(uvec4(0x41000000u,0x41000000u,0x41000000u,0x41000000u)));r7.xyzw=nativeValue32.xyzw;
vec4 nativeValue33=((r6).xyzw)*((r7).xyzw);r6.xyzw=nativeValue33.xyzw;
vec4 nativeValue34=((r6).xyzw)*(uintBitsToFloat(uvec4(0x3ca3d70au,0x3ca3d70au,0x3e8f5c29u,0x3e8f5c29u)));r6.xyzw=nativeValue34.xyzw;
vec4 nativeValue35=vec4(dot(((r5).xyzw).xyzw,((r6).xyzw).xyzw));r5.x=nativeValue35.x;
vec4 nativeValue36=sourceSat(((r5).xxxx)+(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u))));r5.x=nativeValue36.x;
vec4 nativeValue37=fma((r5).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0xbf800000u,0x3f800000u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0x3f800000u,0x00000000u,0x00000000u)));r5.xyz=nativeValue37.xyz;
vec4 nativeValue38=(uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)))+((C_cb10[0]).xxxx);r5.w=nativeValue38.w;
vec4 nativeValue39=intBitsToFloat(sourceFtoi((r5).wwww));r5.w=nativeValue39.w;
vec4 nativeValue40=sourceSat((r2).zzzz);r6.x=nativeValue40.x;
vec4 nativeValue41=fma((r6).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x00000000u,0xbecccccdu,0x00000000u)),uintBitsToFloat(uvec4(0xbf000000u,0x00000000u,0x3f000000u,0x00000000u)));r6.xyz=nativeValue41.xyz;
vec4 nativeValue42=((r6).yyxx)*(-((C_cb9[int(floatBitsToInt(r5).w)+32]).zxyx));r7.xyzw=nativeValue42.xyzw;
vec4 nativeValue43=fma(-((r6).yxyy),-((C_cb9[int(floatBitsToInt(r5).w)+32]).yzxy),(r7).xyzx);r8.xyz=nativeValue43.xyz;
vec4 nativeValue44=-((r7).wwww);r8.w=nativeValue44.w;
vec4 nativeValue45=((r6).xyyx)*((C_cb9[int(floatBitsToInt(r5).w)+32]).wwww);r7.xyz=nativeValue45.xyz;
vec4 nativeValue46=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r7.w=nativeValue46.w;
vec4 nativeValue47=((r7).xyzw)+((r8).xyzw);r7.xyzw=nativeValue47.xyzw;
vec4 nativeValue48=((r7).yzyx)*((C_cb9[int(floatBitsToInt(r5).w)+32]).zxzy);r6.xyw=nativeValue48.xyw;
vec4 nativeValue49=fma((C_cb9[int(floatBitsToInt(r5).w)+32]).yzyx,(r7).zxzy,-((r6).xyxw));r6.xyw=nativeValue49.xyw;
vec4 nativeValue50=fma((C_cb9[int(floatBitsToInt(r5).w)+32]).wwww,(r7).xyxz,(r6).xyxw);r6.xyw=nativeValue50.xyw;
vec4 nativeValue51=fma((r7).wwww,(C_cb9[int(floatBitsToInt(r5).w)+32]).xyxz,(r6).xyxw);r6.xyw=nativeValue51.xyw;
vec4 nativeValue52=((r6).xyxw)+((C_cb9[int(floatBitsToInt(r5).w)+0]).xyxz);r6.xyw=nativeValue52.xyw;
vec4 nativeValue53=fma((C_cb0[22]).xxxx,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)),(r3).wwww);r7.w=nativeValue53.w;
vec4 nativeValue54=((r6).yyyy)*((C_cb0[26]).xyzx);r8.xyz=nativeValue54.xyz;
vec4 nativeValue55=fma((C_cb0[25]).xyzx,(r6).xxxx,(r8).xyzx);r8.xyz=nativeValue55.xyz;
vec4 nativeValue56=fma((C_cb0[27]).xyxz,(r6).wwww,(r8).xyxz);r6.xyw=nativeValue56.xyw;
vec4 nativeValue57=((r6).xyxw)+((C_cb0[28]).xyxz);r6.xyw=nativeValue57.xyw;
vec4 nativeValue58=(-((r3).xyxz))+((r6).xyxw);r6.xyw=nativeValue58.xyw;
vec4 nativeValue59=vec4(dot(((r6).xywx).xyz,((r6).xywx).xyz));r3.w=nativeValue59.w;
vec4 nativeValue60=sqrt((r3).wwww);r5.w=nativeValue60.w;
vec4 nativeValue61=(-((r6).zzzz))+((r5).wwww);r5.w=nativeValue61.w;
vec4 nativeValue62=inversesqrt((r3).wwww);r3.w=nativeValue62.w;
vec4 nativeValue63=((r3).wwww)*((r6).xywx);r6.xyz=nativeValue63.xyz;
vec4 nativeValue64=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),(r5).wwww))*0xffffffffu);r3.w=nativeValue64.w;
vec4 nativeValue65=uintBitsToFloat(uvec4(lessThan((r5).wwww,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r5.w=nativeValue65.w;
vec4 nativeValue66=uintBitsToFloat(((uvec4(0u)-floatBitsToUint((r3).wwww)))+(floatBitsToUint((r5).wwww)));r3.w=nativeValue66.w;
vec4 nativeValue67=vec4(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r3).wwww))));r3.w=nativeValue67.w;
vec4 nativeValue68=((r3).wwww)*((r6).xyzx);r6.xyz=nativeValue68.xyz;
vec4 nativeValue69=fma((r6).xyzx,(r0).yyyy,(r1).xyzx);r6.xyz=nativeValue69.xyz;
vec4 nativeValue70=((r3).xyzx)+(-((r5).xyzx));r5.xyz=nativeValue70.xyz;
vec4 nativeValue71=fma((r5).xyzx,uintBitsToFloat(uvec4(0x3dcccccdu,0x3dcccccdu,0x3dcccccdu,0x00000000u)),uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r5.xyz=nativeValue71.xyz;
vec4 nativeValue72=textureLod(C_t1_s1,((r5).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r5.xyz=nativeValue72.xyz;
vec4 nativeValue73=fma((r5).xyzx,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x00000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x00000000u)));r5.xyz=nativeValue73.xyz;
vec4 nativeValue74=((r5).xyzx)*((C_cb0[22]).xxxx);r5.xyz=nativeValue74.xyz;
vec4 nativeValue75=fma((r5).xyzx,uintBitsToFloat(uvec4(0x41a00000u,0x41a00000u,0x41a00000u,0x00000000u)),(r6).xyzx);r5.xyz=nativeValue75.xyz;
vec4 nativeValue76=((r0).wwww)*((C_cb0[179]).xyzx);r6.xyz=nativeValue76.xyz;
vec4 nativeValue77=fma((r6).xyzx,(C_cb0[178]).xxxx,(r5).xyzx);r5.xyz=nativeValue77.xyz;
vec4 nativeValue78=sourceSat((uintBitsToFloat(uvec4(0x40a00000u,0x40a00000u,0x40a00000u,0x40a00000u)))*((C_cb0[180]).xxxx));r0.y=nativeValue78.y;
vec4 nativeValue79=(-((r0).yyyy))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue79.y;
vec4 nativeValue80=((r0).yyyy)*((r5).xyzx);r1.xyz=nativeValue80.xyz;
vec4 nativeValue81=fma((r1).xyzx,(C_cb0[158]).xxxx,(r3).xyzx);r7.xyz=nativeValue81.xyz;
vec4 nativeValue82=((r4).zzzz)*((C_cb0[180]).xxxx);r0.y=nativeValue82.y;
vec4 nativeValue83=fma((r0).yyyy,uintBitsToFloat(uvec4(0x40c90fdbu,0x40c90fdbu,0x40c90fdbu,0x40c90fdbu)),(r4).wwww);r4.w=nativeValue83.w;
uint nativeUavAddress84=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress84<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress84]=(r1).xyzw;
vec4 nativeValue85=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000001u,0x00000002u,0x00000003u)))));r0.yzw=nativeValue85.yzw;
uint nativeUavAddress86=(floatBitsToUint((r0).yyyy)).x;
if(nativeUavAddress86<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress86]=(r7).xyzw;
uint nativeUavAddress87=(floatBitsToUint((r0).zzzz)).x;
if(nativeUavAddress87<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress87]=(r4).xyzw;
vec4 nativeValue88=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.w=nativeValue88.w;
uint nativeUavAddress89=(floatBitsToUint((r0).wwww)).x;
if(nativeUavAddress89<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress89]=(r2).xyzw;
uint nativeUavAddress90=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress90<uint(nativeU_u1.length()))nativeU_u1[nativeUavAddress90]=(r1).xyzw;
uint nativeUavAddress91=(floatBitsToUint((r0).yyyy)).x;
if(nativeUavAddress91<uint(nativeU_u1.length()))nativeU_u1[nativeUavAddress91]=(r7).xyzw;
uint nativeUavAddress92=(floatBitsToUint((r0).zzzz)).x;
if(nativeUavAddress92<uint(nativeU_u1.length()))nativeU_u1[nativeUavAddress92]=(r4).xyzw;
uint nativeUavAddress93=(floatBitsToUint((r0).wwww)).x;
if(nativeUavAddress93<uint(nativeU_u1.length()))nativeU_u1[nativeUavAddress93]=(r2).xyzw;
}
return;
}

void main(){d2SourceCompute();}
