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
vec4 nativeValue10=sourceLoad_t0(floatBitsToUint((r2).zzzz)).xyzw;r5.xyzw=nativeValue10.xyzw;
vec4 nativeValue11=sourceLoad_t0(floatBitsToUint((r2).wwww)).yzwx;r2.w=nativeValue11.w;
vec4 nativeValue12=sourceSat((r5).xxyz);r0.yzw=nativeValue12.yzw;
vec4 nativeValue13=fma((r0).yyww,uintBitsToFloat(uvec4(0x3f36908au,0xbfac2353u,0xbe7286b6u,0xc00f286bu)),uintBitsToFloat(uvec4(0xbebc93eau,0x3f800000u,0x3fbca1b6u,0x3f800000u)));r6.xyzw=nativeValue13.xyzw;
vec4 nativeValue14=((r0).ywyy)*((r0).ywyy);r7.xy=nativeValue14.xy;
vec4 nativeValue15=sourceSat(fma((r6).xzxx,(r7).xyxx,(r6).ywyy));r6.xy=nativeValue15.xy;
vec4 nativeValue16=fma((r6).xyxx,uintBitsToFloat(uvec4(0x3e800000u,0x3c1374bcu,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x3e800000u,0x3a83126fu,0x00000000u,0x00000000u)));r6.xy=nativeValue16.xy;
vec4 nativeValue17=sourceSat(((r1).wwww)+(uintBitsToFloat(uvec4(0xc0000000u,0xc0000000u,0xc0000000u,0xc0000000u))));r0.w=nativeValue17.w;
vec4 nativeValue18=fma((r0).wwww,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)),uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r0.w=nativeValue18.w;
vec4 nativeValue19=((r0).wwww)*((r6).xxxx);r4.w=nativeValue19.w;
vec4 nativeValue20=sourceSat(fma((C_cb0[7]).wwww,uintBitsToFloat(uvec4(0x3e12491bu,0x3e12491bu,0x3e12491bu,0x3e12491bu)),uintBitsToFloat(uvec4(0xbedb6da8u,0xbedb6da8u,0xbedb6da8u,0xbedb6da8u))));r0.w=nativeValue20.w;
vec4 nativeValue21=fma((r0).wwww,uintBitsToFloat(uvec4(0x3f19999au,0x3f19999au,0x3f19999au,0x3f19999au)),uintBitsToFloat(uvec4(0x3ecccccdu,0x3ecccccdu,0x3ecccccdu,0x3ecccccdu)));r0.w=nativeValue21.w;
vec4 nativeValue22=((r0).wwww)*((r6).yyyy);r0.w=nativeValue22.w;
vec4 nativeValue23=sourceSat(((r3).wwww)*(uintBitsToFloat(uvec4(0x3fcccccdu,0x3fcccccdu,0x3fcccccdu,0x3fcccccdu))));r6.x=nativeValue23.x;
vec4 nativeValue24=fma((r6).xxxx,uintBitsToFloat(uvec4(0xc54dab43u,0x3f032b02u,0x00000000u,0xbfd34a0au)),uintBitsToFloat(uvec4(0x43d12a4bu,0xbb916ca4u,0x00000000u,0x3f9245f6u)));r7.xyzw=nativeValue24.xyzw;
vec4 nativeValue25=((r6).xxxx)*((r6).xxxx);r6.y=nativeValue25.y;
vec4 nativeValue26=fma((r7).xxxy,(r6).yyyy,(r7).zzzw);r6.zw=nativeValue26.zw;
vec4 nativeValue27=uintBitsToFloat(uvec4(greaterThanEqual((r6).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x3db17e78u,0x3f800000u,0x00000000u))))*0xffffffffu);r7.xyz=nativeValue27.xyz;
vec4 nativeValue28=uintBitsToFloat((floatBitsToUint((r7).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r7.xyz=nativeValue28.xyz;
vec4 nativeValue29=((r7).yzyy)+((r7).xyxx);r7.xy=nativeValue29.xy;
vec4 nativeValue30=((r7).xyxx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x00000000u,0x00000000u)));r7.xy=nativeValue30.xy;
vec4 nativeValue31=((r7).xyxx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x00000000u,0x00000000u)));r7.xy=nativeValue31.xy;
vec4 nativeValue32=fract((r7).xyxx);r7.xy=nativeValue32.xy;
vec4 nativeValue33=((r6).zzzw)*((r7).xxxy);r6.zw=nativeValue33.zw;
vec4 nativeValue34=((r6).zzzw)+((r6).zzzw);r6.zw=nativeValue34.zw;
vec4 nativeValue35=sourceSat(((r6).wwww)+((r6).zzzz));r6.z=nativeValue35.z;
vec4 nativeValue36=fma((r6).zzzz,uintBitsToFloat(uvec4(0x3f7fbe77u,0x3f7fbe77u,0x3f7fbe77u,0x3f7fbe77u)),uintBitsToFloat(uvec4(0x3a83126fu,0x3a83126fu,0x3a83126fu,0x3a83126fu)));r6.z=nativeValue36.z;
vec4 nativeValue37=((r0).wwww)*((r6).zzzz);r0.w=nativeValue37.w;
vec4 nativeValue38=((r0).wwww)*(uintBitsToFloat(uvec4(0x3fa00000u,0x3fa00000u,0x3fa00000u,0x3fa00000u)));r7.x=nativeValue38.x;
vec4 nativeValue39=sourceSat((r3).wwww);r0.w=nativeValue39.w;
vec4 nativeValue40=fma((r0).wwww,uintBitsToFloat(uvec4(0x4084add1u,0xc06e57b8u,0x40a00000u,0xbf04f323u)),uintBitsToFloat(uvec4(0xc1012e5cu,0x40573301u,0x00000000u,0x3f626070u)));r8.xyzw=nativeValue40.xyzw;
vec4 nativeValue41=((r0).wwww)*((r0).wwww);r6.z=nativeValue41.z;
vec4 nativeValue42=fma((r8).xxxy,(r6).zzzz,(r8).zzzw);r6.zw=nativeValue42.zw;
vec4 nativeValue43=uintBitsToFloat(uvec4(greaterThanEqual((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x3f028f5cu,0x3f800000u,0x00000000u))))*0xffffffffu);r8.xyz=nativeValue43.xyz;
vec4 nativeValue44=uintBitsToFloat((floatBitsToUint((r8).xyxz))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x3f800000u)))));r8.xyw=nativeValue44.xyw;
vec4 nativeValue45=((r8).ywwy)+((r8).xywx);r8.xyz=nativeValue45.xyz;
vec4 nativeValue46=((r8).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r8.xyz=nativeValue46.xyz;
vec4 nativeValue47=((r8).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r8.xyz=nativeValue47.xyz;
vec4 nativeValue48=fract((r8).xyzx);r8.xyz=nativeValue48.xyz;
vec4 nativeValue49=((r6).zzzw)*((r8).xxxy);r6.zw=nativeValue49.zw;
vec4 nativeValue50=((r6).zzzw)*(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x40000000u,0x40000000u)));r6.zw=nativeValue50.zw;
vec4 nativeValue51=((r6).wwww)+((r6).zzzz);r0.w=nativeValue51.w;
vec4 nativeValue52=fma((r8).zzzz,uintBitsToFloat(uvec4(0x3bda6e76u,0x3bda6e76u,0x3bda6e76u,0x3bda6e76u)),(r0).wwww);r0.w=nativeValue52.w;
vec4 nativeValue53=sourceSat(fma((r8).wwww,uintBitsToFloat(uvec4(0x3b5a6e76u,0x3b5a6e76u,0x3b5a6e76u,0x3b5a6e76u)),(r0).wwww));r0.w=nativeValue53.w;
vec4 nativeValue54=sourceSat(((C_cb0[3]).xxxx)+((C_cb0[3]).xxxx));r6.z=nativeValue54.z;
vec4 nativeValue55=fma((r6).zzzz,uintBitsToFloat(uvec4(0xc152d53cu,0xc00c8801u,0x3ec1cfffu,0x3e8f6fd2u)),uintBitsToFloat(uvec4(0x410727d6u,0x3fabc47eu,0xc004c63fu,0xbfe4dfdfu)));r8.xyzw=nativeValue55.xyzw;
vec4 nativeValue56=fma((r6).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x3fc4c3f4u,0x4040f590u,0x402f161eu)),uintBitsToFloat(uvec4(0x00000000u,0xbde39e6bu,0xbea2b92cu,0xbe6940ffu)));r9.xyzw=nativeValue56.xyzw;
vec4 nativeValue57=((r6).zzzz)*((r6).zzzz);r6.w=nativeValue57.w;
vec4 nativeValue58=fma((r8).xyzw,(r6).wwww,(r9).xyzw);r8.xyzw=nativeValue58.xyzw;
vec4 nativeValue59=uintBitsToFloat(uvec4(greaterThanEqual((r6).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x3e527d46u,0x3efa4fa9u,0x3f44444au))))*0xffffffffu);r9.xyzw=nativeValue59.xyzw;
vec4 nativeValue60=uintBitsToFloat((floatBitsToUint((r9).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r9.xyzw=nativeValue60.xyzw;
vec4 nativeValue61=((r9).yzwy)+((r9).xyzx);r9.xyz=nativeValue61.xyz;
vec4 nativeValue62=((r9).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r9.xyz=nativeValue62.xyz;
vec4 nativeValue63=((r9).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r9.xyz=nativeValue63.xyz;
vec4 nativeValue64=fract((r9).xyzx);r9.xyz=nativeValue64.xyz;
vec4 nativeValue65=((r8).xyzx)*((r9).xyzx);r8.xyz=nativeValue65.xyz;
vec4 nativeValue66=uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u));r6.z=nativeValue66.z;
vec4 nativeValue67=((r8).xyxx)*((r6).zzzz);r8.xy=nativeValue67.xy;
vec4 nativeValue68=((r8).yyyy)+((r8).xxxx);r6.w=nativeValue68.w;
vec4 nativeValue69=fma((r6).zzzz,(r8).zzzz,(r6).wwww);r6.z=nativeValue69.z;
vec4 nativeValue70=sourceSat(fma((r8).wwww,(r9).wwww,(r6).zzzz));r6.z=nativeValue70.z;
vec4 nativeValue71=((r0).wwww)*((r6).zzzz);r7.y=nativeValue71.y;
vec4 nativeValue72=fma((r6).xxxx,uintBitsToFloat(uvec4(0xc7176fccu,0x41bd9982u,0x3f049646u,0x00000000u)),uintBitsToFloat(uvec4(0x44d7bfe6u,0xc14ba86au,0xbef877eeu,0x00000000u)));r8.xyz=nativeValue72.xyz;
vec4 nativeValue73=fma((r6).xxxx,uintBitsToFloat(uvec4(0x00000000u,0xbed3b6aau,0xbf1f65dcu,0x00000000u)),uintBitsToFloat(uvec4(0x3efc9625u,0x3f82f8e8u,0x3f170b8du,0x00000000u)));r9.xyz=nativeValue73.xyz;
vec4 nativeValue74=fma((r8).xxyz,(r6).yyyy,(r9).xxyz);r6.yzw=nativeValue74.yzw;
vec4 nativeValue75=uintBitsToFloat(uvec4(greaterThanEqual((r6).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x3cf5c28fu,0x3eafc958u,0x3f800000u))))*0xffffffffu);r8.xyzw=nativeValue75.xyzw;
vec4 nativeValue76=uintBitsToFloat((floatBitsToUint((r8).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r8.xyzw=nativeValue76.xyzw;
vec4 nativeValue77=((r8).yzwy)+((r8).xyzx);r8.xyz=nativeValue77.xyz;
vec4 nativeValue78=((r8).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r8.xyz=nativeValue78.xyz;
vec4 nativeValue79=((r8).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r8.xyz=nativeValue79.xyz;
vec4 nativeValue80=fract((r8).xyzx);r8.xyz=nativeValue80.xyz;
vec4 nativeValue81=((r6).yzwy)*((r8).xyzx);r6.xyz=nativeValue81.xyz;
vec4 nativeValue82=((r6).xyxx)+((r6).xyxx);r6.xy=nativeValue82.xy;
vec4 nativeValue83=((r6).yyyy)+((r6).xxxx);r0.w=nativeValue83.w;
vec4 nativeValue84=sourceSat(fma((r6).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r0).wwww));r7.z=nativeValue84.z;
vec4 nativeValue85=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000007u,0x00000007u,0x00000007u,0x00000007u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).xxxx));r0.x=nativeValue85.x;
vec4 nativeValue86=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f800000u,0x3f000000u));r6.zw=nativeValue86.zw;
vec4 nativeValue87=(r0).yyyy;r6.x=nativeValue87.x;
vec4 nativeValue88=(C_cb0[9]).yyyy;r6.y=nativeValue88.y;
uint nativeUavAddress89=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress89<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress89]=(r6).zwxy;
vec4 nativeValue90=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r8.xyzw=nativeValue90.xyzw;
uint nativeUavAddress91=(floatBitsToUint((r8).xxxx)).x;
if(nativeUavAddress91<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress91]=(r1).xyzw;
uint nativeUavAddress92=(floatBitsToUint((r8).yyyy)).x;
if(nativeUavAddress92<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress92]=(r3).xyzw;
vec4 nativeValue93=(r4).yyyz;r6.zw=nativeValue93.zw;
uint nativeUavAddress94=(floatBitsToUint((r8).zzzz)).x;
if(nativeUavAddress94<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress94]=(r6).xyzw;
vec4 nativeValue95=fma((r0).yyzy,uintBitsToFloat(uvec4(0x00000000u,0x3f800000u,0x3f0ccccdu,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3e4ccccdu,0x00000000u)));r4.yz=nativeValue95.yz;
uint nativeUavAddress96=(floatBitsToUint((r8).wwww)).x;
if(nativeUavAddress96<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress96]=(r4).xyzw;
vec4 nativeValue97=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000005u,0x00000006u,0x00000000u)))));r0.yz=nativeValue97.yz;
vec4 nativeValue98=(r5).xxxx;r7.w=nativeValue98.w;
uint nativeUavAddress99=(floatBitsToUint((r0).yyyy)).x;
if(nativeUavAddress99<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress99]=(r7).xyzw;
vec4 nativeValue100=(r5).yzwy;r2.xyz=nativeValue100.xyz;
uint nativeUavAddress101=(floatBitsToUint((r0).zzzz)).x;
if(nativeUavAddress101<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress101]=(r2).xyzw;
}
return;
}

void main(){d2SourceCompute();}
