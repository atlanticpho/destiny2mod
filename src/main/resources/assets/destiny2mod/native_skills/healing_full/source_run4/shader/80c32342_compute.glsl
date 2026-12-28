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
vec4 nativeValue5=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000005u,0x00000005u,0x00000005u,0x00000005u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).yyyy));r0.y=nativeValue5.y;
vec4 nativeValue6=sourceLoad_t0(floatBitsToUint((r0).yyyy)).xyzw;r1.xyzw=nativeValue6.xyzw;
vec4 nativeValue7=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r2.xyzw=nativeValue7.xyzw;
vec4 nativeValue8=sourceLoad_t0(floatBitsToUint((r2).xxxx)).xyzw;r3.xyzw=nativeValue8.xyzw;
vec4 nativeValue9=sourceLoad_t0(floatBitsToUint((r2).yyyy)).zxyw;r4.xyz=nativeValue9.xyz;
vec4 nativeValue10=sourceLoad_t0(floatBitsToUint((r2).zzzz)).zwxy;r5.xyzw=nativeValue10.xyzw;
vec4 nativeValue11=sourceLoad_t0(floatBitsToUint((r2).wwww)).zxyw;r2.xyz=nativeValue11.xyz;
vec4 nativeValue12=sourceSat((r5).wwxy);r0.yzw=nativeValue12.yzw;
vec4 nativeValue13=fma((r0).yywy,uintBitsToFloat(uvec4(0x3f36908au,0xbfac2353u,0xbe7286b6u,0x00000000u)),uintBitsToFloat(uvec4(0xbebc93eau,0x3f800000u,0x3fbca1b6u,0x00000000u)));r6.xyz=nativeValue13.xyz;
vec4 nativeValue14=((r0).ywyy)*((r0).ywyy);r7.xy=nativeValue14.xy;
vec4 nativeValue15=sourceSat(fma((r6).xxxx,(r7).xxxx,(r6).yyyy));r6.x=nativeValue15.x;
vec4 nativeValue16=fma((r6).xxxx,uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)),uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)));r6.x=nativeValue16.x;
vec4 nativeValue17=sourceSat(((r1).wwww)+(uintBitsToFloat(uvec4(0xc0000000u,0xc0000000u,0xc0000000u,0xc0000000u))));r6.y=nativeValue17.y;
vec4 nativeValue18=fma((r6).yyyy,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)),uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r6.y=nativeValue18.y;
vec4 nativeValue19=((r6).yyyy)*((r6).xxxx);r4.w=nativeValue19.w;
vec4 nativeValue20=fma((r0).wywy,uintBitsToFloat(uvec4(0xc00f286bu,0x3eab4c1bu,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x3f800000u,0xbde96788u,0x00000000u,0x00000000u)));r6.xyw=nativeValue20.xyw;
vec4 nativeValue21=sourceSat(fma((r6).zzzz,(r7).yyyy,(r6).xxxx));r0.w=nativeValue21.w;
vec4 nativeValue22=fma((r0).wwww,uintBitsToFloat(uvec4(0x3c1374bcu,0x3c1374bcu,0x3c1374bcu,0x3c1374bcu)),uintBitsToFloat(uvec4(0x3a83126fu,0x3a83126fu,0x3a83126fu,0x3a83126fu)));r0.w=nativeValue22.w;
vec4 nativeValue23=sourceSat(fma((C_cb0[2]).yyyy,uintBitsToFloat(uvec4(0x3e12491bu,0x3e12491bu,0x3e12491bu,0x3e12491bu)),uintBitsToFloat(uvec4(0xbedb6da8u,0xbedb6da8u,0xbedb6da8u,0xbedb6da8u))));r6.x=nativeValue23.x;
vec4 nativeValue24=fma((r6).xxxx,uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)),uintBitsToFloat(uvec4(0x3f400000u,0x3f400000u,0x3f400000u,0x3f400000u)));r6.x=nativeValue24.x;
vec4 nativeValue25=((r0).wwww)*((r6).xxxx);r0.w=nativeValue25.w;
vec4 nativeValue26=sourceSat((r3).wwww);r6.x=nativeValue26.x;
vec4 nativeValue27=fma((r6).xxxx,uintBitsToFloat(uvec4(0xc54dab43u,0x3f032b02u,0x00000000u,0xbfd34a0au)),uintBitsToFloat(uvec4(0x43d12a4bu,0xbb916ca4u,0x00000000u,0x3f9245f6u)));r8.xyzw=nativeValue27.xyzw;
vec4 nativeValue28=((r6).xxxx)*((r6).xxxx);r6.z=nativeValue28.z;
vec4 nativeValue29=fma((r8).xxyx,(r6).zzzz,(r8).zzwz);r7.yz=nativeValue29.yz;
vec4 nativeValue30=uintBitsToFloat(uvec4(greaterThanEqual((r6).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x3db17e78u,0x3f800000u,0x00000000u))))*0xffffffffu);r8.xyz=nativeValue30.xyz;
vec4 nativeValue31=uintBitsToFloat((floatBitsToUint((r8).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r8.xyz=nativeValue31.xyz;
vec4 nativeValue32=((r8).yzyy)+((r8).xyxx);r8.xy=nativeValue32.xy;
vec4 nativeValue33=((r8).xyxx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x00000000u,0x00000000u)));r8.xy=nativeValue33.xy;
vec4 nativeValue34=((r8).xyxx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x00000000u,0x00000000u)));r8.xy=nativeValue34.xy;
vec4 nativeValue35=fract((r8).xyxx);r8.xy=nativeValue35.xy;
vec4 nativeValue36=((r7).yyzy)*((r8).xxyx);r7.yz=nativeValue36.yz;
vec4 nativeValue37=((r7).yyzy)+((r7).yyzy);r7.yz=nativeValue37.yz;
vec4 nativeValue38=sourceSat(((r7).zzzz)+((r7).yyyy));r7.y=nativeValue38.y;
vec4 nativeValue39=fma((r7).yyyy,uintBitsToFloat(uvec4(0x3f7fbe77u,0x3f7fbe77u,0x3f7fbe77u,0x3f7fbe77u)),uintBitsToFloat(uvec4(0x3a83126fu,0x3a83126fu,0x3a83126fu,0x3a83126fu)));r7.y=nativeValue39.y;
vec4 nativeValue40=((r0).wwww)*((r7).yyyy);r0.w=nativeValue40.w;
vec4 nativeValue41=((r0).wwww)*(uintBitsToFloat(uvec4(0x3fd9999au,0x3fd9999au,0x3fd9999au,0x3fd9999au)));r8.x=nativeValue41.x;
vec4 nativeValue42=fma((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x41affff8u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0xc1a7fff8u,0x00000000u)));r7.yz=nativeValue42.yz;
vec4 nativeValue43=fma((r6).yyyw,(r7).xxxx,(r7).yyyz);r6.yw=nativeValue43.yw;
vec4 nativeValue44=uintBitsToFloat(uvec4(greaterThanEqual((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3f769cfeu,0x3f800000u,0x00000000u))))*0xffffffffu);r7.xyz=nativeValue44.xyz;
vec4 nativeValue45=uintBitsToFloat((floatBitsToUint((r7).xyxz))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x3f800000u)))));r7.xyw=nativeValue45.xyw;
vec4 nativeValue46=((r7).ywwy)+((r7).xywx);r7.xyz=nativeValue46.xyz;
vec4 nativeValue47=((r7).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r7.xyz=nativeValue47.xyz;
vec4 nativeValue48=((r7).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r7.xyz=nativeValue48.xyz;
vec4 nativeValue49=fract((r7).xyzx);r7.xyz=nativeValue49.xyz;
vec4 nativeValue50=((r6).yyyw)*((r7).xxxy);r6.yw=nativeValue50.yw;
vec4 nativeValue51=((r6).yyyw)*(uintBitsToFloat(uvec4(0x00000000u,0x40000000u,0x00000000u,0x40000000u)));r6.yw=nativeValue51.yw;
vec4 nativeValue52=((r6).wwww)+((r6).yyyy);r0.w=nativeValue52.w;
vec4 nativeValue53=fma((r7).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r0).wwww);r0.w=nativeValue53.w;
vec4 nativeValue54=sourceSat(fma((r7).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r0).wwww));r0.w=nativeValue54.w;
vec4 nativeValue55=fma((r0).wwww,uintBitsToFloat(uvec4(0x428c0000u,0x428c0000u,0x428c0000u,0x428c0000u)),uintBitsToFloat(uvec4(0x41200000u,0x41200000u,0x41200000u,0x41200000u)));r0.w=nativeValue55.w;
vec4 nativeValue56=fma((r6).xxxx,uintBitsToFloat(uvec4(0xc7176fccu,0x41bd9982u,0x3f049646u,0x00000000u)),uintBitsToFloat(uvec4(0x44d7bfe6u,0xc14ba86au,0xbef877eeu,0x00000000u)));r7.xyz=nativeValue56.xyz;
vec4 nativeValue57=fma((r6).xxxx,uintBitsToFloat(uvec4(0x00000000u,0xbed3b6aau,0xbf1f65dcu,0x00000000u)),uintBitsToFloat(uvec4(0x3efc9625u,0x3f82f8e8u,0x3f170b8du,0x00000000u)));r9.xyz=nativeValue57.xyz;
vec4 nativeValue58=fma((r7).xxyz,(r6).zzzz,(r9).xxyz);r6.yzw=nativeValue58.yzw;
vec4 nativeValue59=uintBitsToFloat(uvec4(greaterThanEqual((r6).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x3cf5c28fu,0x3eafc958u,0x3f800000u))))*0xffffffffu);r7.xyzw=nativeValue59.xyzw;
vec4 nativeValue60=uintBitsToFloat((floatBitsToUint((r7).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r7.xyzw=nativeValue60.xyzw;
vec4 nativeValue61=((r7).yzwy)+((r7).xyzx);r7.xyz=nativeValue61.xyz;
vec4 nativeValue62=((r7).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r7.xyz=nativeValue62.xyz;
vec4 nativeValue63=((r7).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r7.xyz=nativeValue63.xyz;
vec4 nativeValue64=fract((r7).xyzx);r7.xyz=nativeValue64.xyz;
vec4 nativeValue65=((r6).yzwy)*((r7).xyzx);r6.xyz=nativeValue65.xyz;
vec4 nativeValue66=((r6).xyxx)+((r6).xyxx);r6.xy=nativeValue66.xy;
vec4 nativeValue67=((r6).yyyy)+((r6).xxxx);r6.x=nativeValue67.x;
vec4 nativeValue68=sourceSat(fma((r6).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r6).xxxx));r6.x=nativeValue68.x;
vec4 nativeValue69=((r0).wwww)*((r6).xxxx);r8.y=nativeValue69.y;
vec4 nativeValue70=uintBitsToFloat((floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx))<<(floatBitsToUint(uintBitsToFloat(uvec4(0x00000003u,0x00000003u,0x00000003u,0x00000003u)))&uvec4(31u)));r0.w=nativeValue70.w;
vec4 nativeValue71=uintBitsToFloat((floatBitsToUint((r0).wwww))+(floatBitsToUint((r0).xxxx)));r0.x=nativeValue71.x;
vec4 nativeValue72=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f800000u,0x3f000000u));r6.zw=nativeValue72.zw;
vec4 nativeValue73=(r0).yyyy;r6.x=nativeValue73.x;
vec4 nativeValue74=(C_cb0[3]).xxxx;r6.y=nativeValue74.y;
uint nativeUavAddress75=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress75<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress75]=(r6).zwxy;
vec4 nativeValue76=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r7.xyzw=nativeValue76.xyzw;
uint nativeUavAddress77=(floatBitsToUint((r7).xxxx)).x;
if(nativeUavAddress77<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress77]=(r1).xyzw;
uint nativeUavAddress78=(floatBitsToUint((r7).yyyy)).x;
if(nativeUavAddress78<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress78]=(r3).xyzw;
vec4 nativeValue79=(r4).yyyz;r6.zw=nativeValue79.zw;
uint nativeUavAddress80=(floatBitsToUint((r7).zzzz)).x;
if(nativeUavAddress80<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress80]=(r6).xyzw;
vec4 nativeValue81=fma((r0).yyzy,uintBitsToFloat(uvec4(0x00000000u,0x3f800000u,0x3f0ccccdu,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3e4ccccdu,0x00000000u)));r4.yz=nativeValue81.yz;
uint nativeUavAddress82=(floatBitsToUint((r7).wwww)).x;
if(nativeUavAddress82<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress82]=(r4).xyzw;
vec4 nativeValue83=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000005u,0x00000006u,0x00000007u)))));r0.yzw=nativeValue83.yzw;
vec4 nativeValue84=(r5).zzzw;r8.zw=nativeValue84.zw;
uint nativeUavAddress85=(floatBitsToUint((r0).yyyy)).x;
if(nativeUavAddress85<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress85]=(r8).xyzw;
vec4 nativeValue86=(r2).yyyz;r5.zw=nativeValue86.zw;
uint nativeUavAddress87=(floatBitsToUint((r0).zzzz)).x;
if(nativeUavAddress87<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress87]=(r5).xyzw;
vec4 nativeValue88=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.yzw=nativeValue88.yzw;
uint nativeUavAddress89=(floatBitsToUint((r0).wwww)).x;
if(nativeUavAddress89<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress89]=(r2).xyzw;
}
return;
}

void main(){d2SourceCompute();}
