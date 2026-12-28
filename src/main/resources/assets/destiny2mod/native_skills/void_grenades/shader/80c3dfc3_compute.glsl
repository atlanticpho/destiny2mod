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
vec4 nativeValue5=uintBitsToFloat((floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx))<<(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000002u,0x00000003u)))&uvec4(31u)));r0.zw=nativeValue5.zw;
vec4 nativeValue6=uintBitsToFloat((floatBitsToUint((r0).wzww))+(floatBitsToUint((r0).xyxx)));r0.xy=nativeValue6.xy;
vec4 nativeValue7=sourceLoad_t0(floatBitsToUint((r0).yyyy)).xyzw;r1.xyzw=nativeValue7.xyzw;
vec4 nativeValue8=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000000u)))));r2.xyz=nativeValue8.xyz;
vec4 nativeValue9=sourceLoad_t0(floatBitsToUint((r2).xxxx)).xyzw;r3.xyzw=nativeValue9.xyzw;
vec4 nativeValue10=sourceLoad_t0(floatBitsToUint((r2).yyyy)).xwyz;r4.xzw=nativeValue10.xzw;
vec4 nativeValue11=sourceLoad_t0(floatBitsToUint((r2).zzzz)).zwxy;r2.xyzw=nativeValue11.xyzw;
vec4 nativeValue12=sourceSat((r2).wxww);r5.xy=nativeValue12.xy;
vec4 nativeValue13=fma((r5).yyyy,uintBitsToFloat(uvec4(0xbfc00000u,0xbf2d02cdu,0x3f333334u,0x00000000u)),uintBitsToFloat(uvec4(0x3f800000u,0x3f2d02cdu,0x3f000000u,0x00000000u)));r6.xyz=nativeValue13.xyz;
vec4 nativeValue14=uintBitsToFloat(uvec4(greaterThanEqual((r5).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3ec962f1u,0x3f800000u,0x00000000u))))*0xffffffffu);r7.xyz=nativeValue14.xyz;
vec4 nativeValue15=uintBitsToFloat((floatBitsToUint((r7).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r7.xyz=nativeValue15.xyz;
vec4 nativeValue16=((r7).yyzy)+((r7).xxyx);r0.yz=nativeValue16.yz;
vec4 nativeValue17=((r0).yyzy)+(uintBitsToFloat(uvec4(0x00000000u,0x358637bdu,0x358637bdu,0x00000000u)));r0.yz=nativeValue17.yz;
vec4 nativeValue18=((r0).yyzy)*(uintBitsToFloat(uvec4(0x00000000u,0x3f000000u,0x3f000000u,0x00000000u)));r0.yz=nativeValue18.yz;
vec4 nativeValue19=fract((r0).yyzy);r0.yz=nativeValue19.yz;
vec4 nativeValue20=((r6).xxyx)*((r0).yyzy);r0.yz=nativeValue20.yz;
vec4 nativeValue21=((r0).yyzy)+((r0).yyzy);r0.yz=nativeValue21.yz;
vec4 nativeValue22=sourceSat(((r0).zzzz)+((r0).yyyy));r0.y=nativeValue22.y;
vec4 nativeValue23=fma((r0).yyyy,uintBitsToFloat(uvec4(0x3f3851ecu,0x3f3851ecu,0x3f3851ecu,0x3f3851ecu)),uintBitsToFloat(uvec4(0x3da3d70au,0x3da3d70au,0x3da3d70au,0x3da3d70au)));r0.y=nativeValue23.y;
vec4 nativeValue24=sourceSat((r3).wwww);r0.z=nativeValue24.z;
vec4 nativeValue25=fma((r0).zzzz,uintBitsToFloat(uvec4(0xbfc21084u,0xc4179155u,0x3eee4de4u,0x3e0924afu)),uintBitsToFloat(uvec4(0x3f042108u,0x41ff2ed0u,0x3d8a02b8u,0xbf91248du)));r7.xyzw=nativeValue25.xyzw;
vec4 nativeValue26=((r0).zzzz)*((r0).zzzz);r5.y=nativeValue26.y;
vec4 nativeValue27=((r5).yyyy)*((r7).wwww);r6.x=nativeValue27.x;
vec4 nativeValue28=fma((r7).xxxx,(r5).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r6.y=nativeValue28.y;
vec4 nativeValue29=sourceMin((r6).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r6.y=nativeValue29.y;
vec4 nativeValue30=fma((r6).yyyy,uintBitsToFloat(uvec4(0x3f400000u,0x3f400000u,0x3f400000u,0x3f400000u)),uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)));r6.y=nativeValue30.y;
vec4 nativeValue31=((r0).yyyy)*((r6).yyyy);r8.y=nativeValue31.y;
vec4 nativeValue32=sourceSat(fma((r1).wwww,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)),uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0xbf000000u,0xbf000000u))));r0.y=nativeValue32.y;
vec4 nativeValue33=fma((r0).yyyy,uintBitsToFloat(uvec4(0x3f59999au,0x3f59999au,0x3f59999au,0x3f59999au)),uintBitsToFloat(uvec4(0x3e19999au,0x3e19999au,0x3e19999au,0x3e19999au)));r0.y=nativeValue33.y;
vec4 nativeValue34=((r0).yyyy)*((r6).zzzz);r8.z=nativeValue34.z;
vec4 nativeValue35=fma((r5).xxxx,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),uintBitsToFloat(uvec4(0xc0400000u,0xc0400000u,0xc0400000u,0xc0400000u)));r0.y=nativeValue35.y;
vec4 nativeValue36=((r5).xxxx)*((r5).xxxx);r6.y=nativeValue36.y;
vec4 nativeValue37=fma((r0).yyyy,(r6).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue37.y;
vec4 nativeValue38=sourceMax((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r0.y=nativeValue38.y;
vec4 nativeValue39=fma((r0).yyyy,uintBitsToFloat(uvec4(0x3d3851ecu,0x3d3851ecu,0x3d3851ecu,0x3d3851ecu)),uintBitsToFloat(uvec4(0x3ba3d70au,0x3ba3d70au,0x3ba3d70au,0x3ba3d70au)));r0.y=nativeValue39.y;
vec4 nativeValue40=sourceSat(fma((C_cb0[2]).yyyy,uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u))));r6.y=nativeValue40.y;
vec4 nativeValue41=fma((r6).yyyy,uintBitsToFloat(uvec4(0x3f19999au,0x3f19999au,0x3f19999au,0x3f19999au)),uintBitsToFloat(uvec4(0x3ecccccdu,0x3ecccccdu,0x3ecccccdu,0x3ecccccdu)));r6.y=nativeValue41.y;
vec4 nativeValue42=((r0).yyyy)*((r6).yyyy);r0.y=nativeValue42.y;
vec4 nativeValue43=fma((r0).zzzz,uintBitsToFloat(uvec4(0x405ddddfu,0xbfd3a733u,0x00000000u,0xbe57646bu)),uintBitsToFloat(uvec4(0x3f503697u,0x3f8f738eu,0x00000000u,0x3fc6bb0au)));r9.xyzw=nativeValue43.xyzw;
vec4 nativeValue44=fma((r7).yyzy,(r5).yyyy,(r9).xxyx);r6.yz=nativeValue44.yz;
vec4 nativeValue45=uintBitsToFloat(uvec4(greaterThanEqual((r0).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x3d962f9du,0x3f800000u,0x00000000u))))*0xffffffffu);r7.xyz=nativeValue45.xyz;
vec4 nativeValue46=uintBitsToFloat((floatBitsToUint((r7).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r7.xyz=nativeValue46.xyz;
vec4 nativeValue47=((r7).yzyy)+((r7).xyxx);r7.xy=nativeValue47.xy;
vec4 nativeValue48=((r7).xyxx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x00000000u,0x00000000u)));r7.xy=nativeValue48.xy;
vec4 nativeValue49=((r7).xyxx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x00000000u,0x00000000u)));r7.xy=nativeValue49.xy;
vec4 nativeValue50=fract((r7).xyxx);r7.xy=nativeValue50.xy;
vec4 nativeValue51=((r6).yyzy)*((r7).xxyx);r6.yz=nativeValue51.yz;
vec4 nativeValue52=((r6).yyzy)+((r6).yyzy);r6.yz=nativeValue52.yz;
vec4 nativeValue53=sourceSat(((r6).zzzz)+((r6).yyyy));r6.y=nativeValue53.y;
vec4 nativeValue54=fma((r6).yyyy,uintBitsToFloat(uvec4(0x3f7fbe77u,0x3f7fbe77u,0x3f7fbe77u,0x3f7fbe77u)),uintBitsToFloat(uvec4(0x3a83126fu,0x3a83126fu,0x3a83126fu,0x3a83126fu)));r6.y=nativeValue54.y;
vec4 nativeValue55=((r0).yyyy)*((r6).yyyy);r8.w=nativeValue55.w;
vec4 nativeValue56=fma((r0).zzzz,uintBitsToFloat(uvec4(0x426fffffu,0xc01f9e06u,0x4376c5c0u,0xbe961566u)),uintBitsToFloat(uvec4(0x00000000u,0x3f936d87u,0xc26cf3cfu,0x3f7ffcfcu)));r7.xyzw=nativeValue56.xyzw;
vec4 nativeValue57=fma((r9).zzwz,(r5).yyyy,(r7).xxyx);r6.yz=nativeValue57.yz;
vec4 nativeValue58=uintBitsToFloat(uvec4(greaterThanEqual((r0).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x3c88893bu,0x3d81b4bbu,0x3f800000u))))*0xffffffffu);r9.xyzw=nativeValue58.xyzw;
vec4 nativeValue59=uintBitsToFloat((floatBitsToUint((r9).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r9.xyzw=nativeValue59.xyzw;
vec4 nativeValue60=((r9).yzwy)+((r9).xyzx);r9.xyz=nativeValue60.xyz;
vec4 nativeValue61=((r9).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r9.xyz=nativeValue61.xyz;
vec4 nativeValue62=((r9).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r9.xyz=nativeValue62.xyz;
vec4 nativeValue63=fract((r9).xyzx);r9.xyz=nativeValue63.xyz;
vec4 nativeValue64=((r6).yyzy)*((r9).xxzx);r9.xz=nativeValue64.xz;
vec4 nativeValue65=((r9).xxyx)+((r9).xxyx);r6.yz=nativeValue65.yz;
vec4 nativeValue66=((r6).zzzz)+((r6).yyyy);r0.y=nativeValue66.y;
vec4 nativeValue67=sourceSat(fma((r9).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r0).yyyy));r9.x=nativeValue67.x;
vec4 nativeValue68=fma((r0).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0xbfb27e7cu,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0x3f800000u,0x3f300aafu,0x00000000u)));r6.yz=nativeValue68.yz;
vec4 nativeValue69=fma((r7).zzwz,(r5).yyyy,(r6).yyzy);r6.yz=nativeValue69.yz;
vec4 nativeValue70=uintBitsToFloat(uvec4(greaterThanEqual((r0).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x3e19999au,0x3f800000u,0x00000000u))))*0xffffffffu);r7.xyz=nativeValue70.xyz;
vec4 nativeValue71=uintBitsToFloat((floatBitsToUint((r7).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r7.xyz=nativeValue71.xyz;
vec4 nativeValue72=((r7).yzyy)+((r7).xyxx);r7.xy=nativeValue72.xy;
vec4 nativeValue73=((r7).xyxx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x00000000u,0x00000000u)));r7.xy=nativeValue73.xy;
vec4 nativeValue74=((r7).xyxx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x00000000u,0x00000000u)));r7.xy=nativeValue74.xy;
vec4 nativeValue75=fract((r7).xyxx);r7.xy=nativeValue75.xy;
vec4 nativeValue76=((r6).yyzy)*((r7).xxyx);r6.yz=nativeValue76.yz;
vec4 nativeValue77=((r6).yyzy)+((r6).yyzy);r6.yz=nativeValue77.yz;
vec4 nativeValue78=sourceSat(((r6).zzzz)+((r6).yyyy));r0.y=nativeValue78.y;
vec4 nativeValue79=((r0).yyyy)+(uintBitsToFloat(uvec4(0x00000000u,0x80000000u,0xbf000000u,0x00000000u)));r6.yz=nativeValue79.yz;
vec4 nativeValue80=sourceSat(((r6).yyzy)+((r6).yyzy));r6.yz=nativeValue80.yz;
vec4 nativeValue81=((r6).yyzy)*(uintBitsToFloat(uvec4(0x00000000u,0x40800000u,0x43750000u,0x00000000u)));r6.yz=nativeValue81.yz;
vec4 nativeValue82=vec4(dot((uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x00000000u))).xy,((r6).yzyy).xy));r0.y=nativeValue82.y;
vec4 nativeValue83=((r0).yyyy)+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r9.y=nativeValue83.y;
vec4 nativeValue84=sourceSat(fma((r0).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r6).xxxx));r0.y=nativeValue84.y;
vec4 nativeValue85=fma((r0).yyyy,uintBitsToFloat(uvec4(0x3d801366u,0x3c8cb07cu,0xbe7a0cf2u,0x00000000u)),uintBitsToFloat(uvec4(0x3e03c0c2u,0x3dd1a438u,0x3f26c41eu,0x00000000u)));r6.xyz=nativeValue85.xyz;
vec4 nativeValue86=uintBitsToFloat(uvec4(0x3eb33333u,0x3eb33333u,0x3eb33333u,0x3eb33333u));r5.z=nativeValue86.z;
vec4 nativeValue87=(C_cb0[3]).xxxx;r5.w=nativeValue87.w;
uint nativeUavAddress88=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress88<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress88]=(r5).zzxw;
vec4 nativeValue89=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r7.xyzw=nativeValue89.xyzw;
uint nativeUavAddress90=(floatBitsToUint((r7).xxxx)).x;
if(nativeUavAddress90<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress90]=(r1).xyzw;
uint nativeUavAddress91=(floatBitsToUint((r7).yyyy)).x;
if(nativeUavAddress91<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress91]=(r3).xyzw;
vec4 nativeValue92=(r4).xxxx;r6.w=nativeValue92.w;
uint nativeUavAddress93=(floatBitsToUint((r7).zzzz)).x;
if(nativeUavAddress93<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress93]=(r6).xyzw;
vec4 nativeValue94=(r5).xwxx;r4.xy=nativeValue94.xy;
uint nativeUavAddress95=(floatBitsToUint((r7).wwww)).x;
if(nativeUavAddress95<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress95]=(r4).xyzw;
vec4 nativeValue96=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000005u,0x00000006u,0x00000007u)))));r0.yzw=nativeValue96.yzw;
vec4 nativeValue97=(r4).xxxx;r8.x=nativeValue97.x;
uint nativeUavAddress98=(floatBitsToUint((r0).yyyy)).x;
if(nativeUavAddress98<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress98]=(r8).xyzw;
vec4 nativeValue99=(r2).zzzw;r9.zw=nativeValue99.zw;
uint nativeUavAddress100=(floatBitsToUint((r0).zzzz)).x;
if(nativeUavAddress100<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress100]=(r9).xyzw;
vec4 nativeValue101=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.zw=nativeValue101.zw;
uint nativeUavAddress102=(floatBitsToUint((r0).wwww)).x;
if(nativeUavAddress102<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress102]=(r2).xyzw;
}
return;
}

void main(){d2SourceCompute();}
