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
vec4 nativeValue5=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000005u,0x00000005u,0x00000005u,0x00000005u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).yyyy));r0.y=nativeValue5.y;
vec4 nativeValue6=sourceLoad_t0(floatBitsToUint((r0).yyyy)).xyzw;r1.xyzw=nativeValue6.xyzw;
vec4 nativeValue7=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r2.xyzw=nativeValue7.xyzw;
vec4 nativeValue8=sourceLoad_t0(floatBitsToUint((r2).xxxx)).xyzw;r3.xyzw=nativeValue8.xyzw;
vec4 nativeValue9=sourceLoad_t0(floatBitsToUint((r2).yyyy)).zwxy;r4.xyzw=nativeValue9.xyzw;
vec4 nativeValue10=sourceLoad_t0(floatBitsToUint((r2).zzzz)).zwxy;r5.xyw=nativeValue10.xyw;
vec4 nativeValue11=sourceLoad_t0(floatBitsToUint((r2).wwww)).zxyw;r2.xyz=nativeValue11.xyz;
vec4 nativeValue12=sourceSat((r5).xxyx);r0.yz=nativeValue12.yz;
vec4 nativeValue13=fma((r0).yyyy,uintBitsToFloat(uvec4(0x3f36908au,0xbfac2353u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0xbebc93eau,0x3f800000u,0x00000000u,0x00000000u)));r6.xy=nativeValue13.xy;
vec4 nativeValue14=((r0).yyyy)*((r0).yyyy);r0.w=nativeValue14.w;
vec4 nativeValue15=sourceSat(fma((r6).xxxx,(r0).wwww,(r6).yyyy));r0.w=nativeValue15.w;
vec4 nativeValue16=fma((r0).wwww,uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)),uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)));r0.w=nativeValue16.w;
vec4 nativeValue17=sourceSat(((r3).wwww)+(uintBitsToFloat(uvec4(0xc0000000u,0xc0000000u,0xc0000000u,0xc0000000u))));r6.x=nativeValue17.x;
vec4 nativeValue18=fma((r6).xxxx,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)),uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r6.x=nativeValue18.x;
vec4 nativeValue19=((r0).wwww)*((r6).xxxx);r6.x=nativeValue19.x;
vec4 nativeValue20=sourceSat((r2).yzzy);r7.xyz=nativeValue20.xyz;
vec4 nativeValue21=fma((r7).xxzz,uintBitsToFloat(uvec4(0xbe7286b6u,0xc00f286bu,0x3f490bd8u,0x00000000u)),uintBitsToFloat(uvec4(0x3fbca1b6u,0x3f800000u,0xbdf16c1eu,0x00000000u)));r8.xyzw=nativeValue21.xyzw;
vec4 nativeValue22=((r7).xyxz)*((r7).xyxz);r7.xyw=nativeValue22.xyw;
vec4 nativeValue23=sourceSat(fma((r8).xxxx,(r7).xxxx,(r8).yyyy));r0.w=nativeValue23.w;
vec4 nativeValue24=fma((r0).wwww,uintBitsToFloat(uvec4(0x3c1374bcu,0x3c1374bcu,0x3c1374bcu,0x3c1374bcu)),uintBitsToFloat(uvec4(0x3a83126fu,0x3a83126fu,0x3a83126fu,0x3a83126fu)));r0.w=nativeValue24.w;
vec4 nativeValue25=sourceSat(fma((C_cb0[3]).wwww,uintBitsToFloat(uvec4(0x3e12491bu,0x3e12491bu,0x3e12491bu,0x3e12491bu)),uintBitsToFloat(uvec4(0xbedb6da8u,0xbedb6da8u,0xbedb6da8u,0xbedb6da8u))));r7.x=nativeValue25.x;
vec4 nativeValue26=fma((r7).xxxx,uintBitsToFloat(uvec4(0x3f19999au,0x3f19999au,0x3f19999au,0x3f19999au)),uintBitsToFloat(uvec4(0x3ecccccdu,0x3ecccccdu,0x3ecccccdu,0x3ecccccdu)));r7.x=nativeValue26.x;
vec4 nativeValue27=((r0).wwww)*((r7).xxxx);r0.w=nativeValue27.w;
vec4 nativeValue28=sourceSat((r4).zzzz);r7.x=nativeValue28.x;
vec4 nativeValue29=fma((r7).xxxx,uintBitsToFloat(uvec4(0xc54dab43u,0x3f032b02u,0x00000000u,0xbfd34a0au)),uintBitsToFloat(uvec4(0x43d12a4bu,0xbb916ca4u,0x00000000u,0x3f9245f6u)));r9.xyzw=nativeValue29.xyzw;
vec4 nativeValue30=((r7).xxxx)*((r7).xxxx);r8.x=nativeValue30.x;
vec4 nativeValue31=fma((r9).xyxx,(r8).xxxx,(r9).zwzz);r9.xy=nativeValue31.xy;
vec4 nativeValue32=uintBitsToFloat(uvec4(greaterThanEqual((r7).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x3db17e78u,0x3f800000u,0x00000000u))))*0xffffffffu);r10.xyz=nativeValue32.xyz;
vec4 nativeValue33=uintBitsToFloat((floatBitsToUint((r10).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r10.xyz=nativeValue33.xyz;
vec4 nativeValue34=((r10).yyyz)+((r10).xxxy);r9.zw=nativeValue34.zw;
vec4 nativeValue35=((r9).zzzw)+(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x358637bdu,0x358637bdu)));r9.zw=nativeValue35.zw;
vec4 nativeValue36=((r9).zzzw)*(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f000000u,0x3f000000u)));r9.zw=nativeValue36.zw;
vec4 nativeValue37=fract((r9).zzzw);r9.zw=nativeValue37.zw;
vec4 nativeValue38=((r9).xyxx)*((r9).zwzz);r9.xy=nativeValue38.xy;
vec4 nativeValue39=((r9).xyxx)+((r9).xyxx);r9.xy=nativeValue39.xy;
vec4 nativeValue40=sourceSat(((r9).yyyy)+((r9).xxxx));r8.y=nativeValue40.y;
vec4 nativeValue41=fma((r8).yyyy,uintBitsToFloat(uvec4(0x3f7fbe77u,0x3f7fbe77u,0x3f7fbe77u,0x3f7fbe77u)),uintBitsToFloat(uvec4(0x3a83126fu,0x3a83126fu,0x3a83126fu,0x3a83126fu)));r8.y=nativeValue41.y;
vec4 nativeValue42=((r0).wwww)*((r8).yyyy);r6.y=nativeValue42.y;
vec4 nativeValue43=fma((r7).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x40b89d8cu,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0xc0989d8cu,0x00000000u,0x00000000u)));r9.xy=nativeValue43.xy;
vec4 nativeValue44=fma((r8).zzzw,(r7).yyyw,(r9).xxxy);r7.yw=nativeValue44.yw;
vec4 nativeValue45=uintBitsToFloat(uvec4(greaterThanEqual((r7).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f69d031u,0x3f800000u))))*0xffffffffu);r8.yzw=nativeValue45.yzw;
vec4 nativeValue46=uintBitsToFloat((floatBitsToUint((r8).yzyw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x3f800000u)))));r9.xyw=nativeValue46.xyw;
vec4 nativeValue47=((r9).yyww)+((r9).xxyw);r8.yzw=nativeValue47.yzw;
vec4 nativeValue48=((r8).yyzw)+(uintBitsToFloat(uvec4(0x00000000u,0x358637bdu,0x358637bdu,0x358637bdu)));r8.yzw=nativeValue48.yzw;
vec4 nativeValue49=((r8).yyzw)*(uintBitsToFloat(uvec4(0x00000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r8.yzw=nativeValue49.yzw;
vec4 nativeValue50=fract((r8).yyzw);r8.yzw=nativeValue50.yzw;
vec4 nativeValue51=((r7).yywy)*((r8).yyzy);r7.yz=nativeValue51.yz;
vec4 nativeValue52=((r7).yyzy)*(uintBitsToFloat(uvec4(0x00000000u,0x40000000u,0x40000000u,0x00000000u)));r7.yz=nativeValue52.yz;
vec4 nativeValue53=((r7).zzzz)+((r7).yyyy);r0.w=nativeValue53.w;
vec4 nativeValue54=fma((r8).wwww,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r0).wwww);r0.w=nativeValue54.w;
vec4 nativeValue55=sourceSat(fma((r9).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r0).wwww));r0.w=nativeValue55.w;
vec4 nativeValue56=fma((r0).wwww,uintBitsToFloat(uvec4(0x42200000u,0x42200000u,0x42200000u,0x42200000u)),uintBitsToFloat(uvec4(0x41200000u,0x41200000u,0x41200000u,0x41200000u)));r0.w=nativeValue56.w;
vec4 nativeValue57=fma((r7).xxxx,uintBitsToFloat(uvec4(0x00000000u,0xc612b280u,0xbf8e32e4u,0x3f2f7b18u)),uintBitsToFloat(uvec4(0x00000000u,0x4452461au,0xbf17fe19u,0x3ece3971u)));r7.yzw=nativeValue57.yzw;
vec4 nativeValue58=fma((r7).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0xbec3d252u,0xc039b160u)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f833dd9u,0x3fe816e8u)));r8.yzw=nativeValue58.yzw;
vec4 nativeValue59=fma((r7).yyzw,(r8).xxxx,(r8).yyzw);r7.yzw=nativeValue59.yzw;
vec4 nativeValue60=uintBitsToFloat(uvec4(greaterThanEqual((r7).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x3d75c28fu,0x3f05f927u,0x3f800000u))))*0xffffffffu);r8.xyzw=nativeValue60.xyzw;
vec4 nativeValue61=uintBitsToFloat((floatBitsToUint((r8).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r8.xyzw=nativeValue61.xyzw;
vec4 nativeValue62=((r8).yzwy)+((r8).xyzx);r8.xyz=nativeValue62.xyz;
vec4 nativeValue63=((r8).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r8.xyz=nativeValue63.xyz;
vec4 nativeValue64=((r8).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r8.xyz=nativeValue64.xyz;
vec4 nativeValue65=fract((r8).xyzx);r8.xyz=nativeValue65.xyz;
vec4 nativeValue66=((r7).yzwy)*((r8).xyzx);r7.xyz=nativeValue66.xyz;
vec4 nativeValue67=((r7).xyxx)+((r7).xyxx);r7.xy=nativeValue67.xy;
vec4 nativeValue68=((r7).yyyy)+((r7).xxxx);r7.x=nativeValue68.x;
vec4 nativeValue69=sourceSat(fma((r7).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r7).xxxx));r7.x=nativeValue69.x;
vec4 nativeValue70=((r0).wwww)*((r7).xxxx);r6.z=nativeValue70.z;
vec4 nativeValue71=uintBitsToFloat((floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx))<<(floatBitsToUint(uintBitsToFloat(uvec4(0x00000003u,0x00000003u,0x00000003u,0x00000003u)))&uvec4(31u)));r0.w=nativeValue71.w;
vec4 nativeValue72=uintBitsToFloat((floatBitsToUint((r0).wwww))+(floatBitsToUint((r0).xxxx)));r0.x=nativeValue72.x;
vec4 nativeValue73=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f800000u,0x3f000000u));r7.zw=nativeValue73.zw;
vec4 nativeValue74=(r0).yyyy;r7.x=nativeValue74.x;
vec4 nativeValue75=(C_cb0[4]).zzzz;r7.y=nativeValue75.y;
uint nativeUavAddress76=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress76<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress76]=(r7).zwxy;
vec4 nativeValue77=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r8.xyzw=nativeValue77.xyzw;
uint nativeUavAddress78=(floatBitsToUint((r8).xxxx)).x;
if(nativeUavAddress78<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress78]=(r1).xyzw;
uint nativeUavAddress79=(floatBitsToUint((r8).yyyy)).x;
if(nativeUavAddress79<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress79]=(r3).xyzw;
vec4 nativeValue80=(r4).zzzw;r7.zw=nativeValue80.zw;
uint nativeUavAddress81=(floatBitsToUint((r8).zzzz)).x;
if(nativeUavAddress81<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress81]=(r7).xyzw;
vec4 nativeValue82=fma((r0).yyyz,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f800000u,0x3f0ccccdu)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x3e4ccccdu)));r4.zw=nativeValue82.zw;
uint nativeUavAddress83=(floatBitsToUint((r8).wwww)).x;
if(nativeUavAddress83<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress83]=(r4).xyzw;
vec4 nativeValue84=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000005u,0x00000006u,0x00000007u)))));r0.yzw=nativeValue84.yzw;
vec4 nativeValue85=(r5).wwww;r6.w=nativeValue85.w;
uint nativeUavAddress86=(floatBitsToUint((r0).yyyy)).x;
if(nativeUavAddress86<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress86]=(r6).xyzw;
vec4 nativeValue87=(r2).yyyz;r5.zw=nativeValue87.zw;
uint nativeUavAddress88=(floatBitsToUint((r0).zzzz)).x;
if(nativeUavAddress88<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress88]=(r5).xyzw;
vec4 nativeValue89=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.yzw=nativeValue89.yzw;
uint nativeUavAddress90=(floatBitsToUint((r0).wwww)).x;
if(nativeUavAddress90<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress90]=(r2).xyzw;
}
return;
}

void main(){d2SourceCompute();}
