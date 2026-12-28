#version 430
layout(local_size_x=64,local_size_y=1,local_size_z=1)in;
uniform vec4 C_cb0[94];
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
vec4 nativeValue0=(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)))+((C_cb0[91]).xxxx);r0.x=nativeValue0.x;
vec4 nativeValue1=uintBitsToFloat(sourceFtou((r0).xxxx));r0.x=nativeValue1.x;
vec4 nativeValue2=uintBitsToFloat(uvec4(lessThan(floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx),floatBitsToUint((r0).xxxx)))*0xffffffffu);r0.x=nativeValue2.x;
if(floatBitsToUint((r0).xxxx).x!=0u){
vec4 nativeValue3=uintBitsToFloat(sourceFtou((C_cb0[93]).xxxx));r0.x=nativeValue3.x;
vec4 nativeValue4=uintBitsToFloat(sourceFtou((C_cb0[92]).xxxx));r0.y=nativeValue4.y;
vec4 nativeValue5=uintBitsToFloat((floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx))<<(floatBitsToUint(uintBitsToFloat(uvec4(0x00000002u,0x00000002u,0x00000002u,0x00000002u)))&uvec4(31u)));r0.z=nativeValue5.z;
vec4 nativeValue6=uintBitsToFloat((floatBitsToUint((r0).zzzz))+(floatBitsToUint((r0).yyyy)));r0.y=nativeValue6.y;
vec4 nativeValue7=sourceLoad_t0(floatBitsToUint((r0).yyyy)).xyzw;r1.xyzw=nativeValue7.xyzw;
vec4 nativeValue8=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000001u,0x00000002u,0x00000003u)))));r0.yzw=nativeValue8.yzw;
vec4 nativeValue9=sourceLoad_t0(floatBitsToUint((r0).yyyy)).xyzw;r2.xyzw=nativeValue9.xyzw;
vec4 nativeValue10=sourceLoad_t0(floatBitsToUint((r0).zzzz)).xyzw;r3.xyz=nativeValue10.xyz;
vec4 nativeValue11=sourceLoad_t0(floatBitsToUint((r0).wwww)).xyzw;r4.xyz=nativeValue11.xyz;
vec4 nativeValue12=sourceSat(((r1).wwww)*(uintBitsToFloat(uvec4(0x00000000u,0x40a00000u,0x41200000u,0x00000000u))));r0.yz=nativeValue12.yz;
vec4 nativeValue13=fma((r0).yyyy,uintBitsToFloat(uvec4(0xc1dc4fa0u,0x3f3cc8deu,0x408b46dcu,0x3ff35a32u)),uintBitsToFloat(uvec4(0x3fd49b9du,0xc003a1e4u,0x00000000u,0x3ed6147bu)));r5.xyzw=nativeValue13.xyzw;
vec4 nativeValue14=((r0).yzyy)*((r0).yzyy);r6.xy=nativeValue14.xy;
vec4 nativeValue15=fma((r5).xyxx,(r6).xxxx,(r5).zwzz);r5.xy=nativeValue15.xy;
vec4 nativeValue16=uintBitsToFloat(uvec4(greaterThanEqual((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3e60a351u,0x3f800000u))))*0xffffffffu);r6.xzw=nativeValue16.xzw;
vec4 nativeValue17=uintBitsToFloat((floatBitsToUint((r6).xzxw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x3f800000u)))));r7.xyw=nativeValue17.xyw;
vec4 nativeValue18=((r7).yyww)+((r7).xxyw);r6.xzw=nativeValue18.xzw;
vec4 nativeValue19=((r6).xxzw)+(uintBitsToFloat(uvec4(0x358637bdu,0x00000000u,0x358637bdu,0x358637bdu)));r6.xzw=nativeValue19.xzw;
vec4 nativeValue20=((r6).xxzw)*(uintBitsToFloat(uvec4(0x3f000000u,0x00000000u,0x3f000000u,0x3f000000u)));r6.xzw=nativeValue20.xzw;
vec4 nativeValue21=fract((r6).xxzw);r6.xzw=nativeValue21.xzw;
vec4 nativeValue22=((r5).xxxy)*((r6).xxxz);r0.yw=nativeValue22.yw;
vec4 nativeValue23=((r0).yyyw)*(uintBitsToFloat(uvec4(0x00000000u,0x40000000u,0x00000000u,0x40000000u)));r0.yw=nativeValue23.yw;
vec4 nativeValue24=((r0).wwww)+((r0).yyyy);r0.y=nativeValue24.y;
vec4 nativeValue25=fma((r6).wwww,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r0).yyyy);r0.y=nativeValue25.y;
vec4 nativeValue26=sourceSat(fma((r7).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r0).yyyy));r0.y=nativeValue26.y;
vec4 nativeValue27=fma((r0).yyyy,uintBitsToFloat(uvec4(0xbf333333u,0xbf333333u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x00000000u)));r5.xy=nativeValue27.xy;
vec4 nativeValue28=sourceSat((r2).wwww);r0.y=nativeValue28.y;
vec4 nativeValue29=fma((r0).yyyy,uintBitsToFloat(uvec4(0xc4100de5u,0x3f346973u,0x40a55556u,0x3fbda05au)),uintBitsToFloat(uvec4(0x429d58b2u,0xbfe61f43u,0x00000000u,0x3f1c9460u)));r7.xyzw=nativeValue29.xyzw;
vec4 nativeValue30=((r0).yyyy)*((r0).yyyy);r0.w=nativeValue30.w;
vec4 nativeValue31=fma((r7).xxyx,(r0).wwww,(r7).zzwz);r6.xz=nativeValue31.xz;
vec4 nativeValue32=uintBitsToFloat(uvec4(greaterThanEqual((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3de56042u,0x3f800000u,0x00000000u))))*0xffffffffu);r7.xyz=nativeValue32.xyz;
vec4 nativeValue33=uintBitsToFloat((floatBitsToUint((r7).xyxz))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x3f800000u)))));r7.xyw=nativeValue33.xyw;
vec4 nativeValue34=((r7).ywwy)+((r7).xywx);r7.xyz=nativeValue34.xyz;
vec4 nativeValue35=((r7).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r7.xyz=nativeValue35.xyz;
vec4 nativeValue36=((r7).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r7.xyz=nativeValue36.xyz;
vec4 nativeValue37=fract((r7).xyzx);r7.xyz=nativeValue37.xyz;
vec4 nativeValue38=((r6).xxzx)*((r7).xxyx);r6.xz=nativeValue38.xz;
vec4 nativeValue39=((r6).xxzx)*(uintBitsToFloat(uvec4(0x40000000u,0x00000000u,0x40000000u,0x00000000u)));r6.xz=nativeValue39.xz;
vec4 nativeValue40=((r6).zzzz)+((r6).xxxx);r6.x=nativeValue40.x;
vec4 nativeValue41=fma((r7).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r6).xxxx);r6.x=nativeValue41.x;
vec4 nativeValue42=sourceSat(fma((r7).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r6).xxxx));r6.x=nativeValue42.x;
vec4 nativeValue43=((r6).xxxx)*(uintBitsToFloat(uvec4(0x3e99999au,0x3e99999au,0x3e99999au,0x3e99999au)));r3.w=nativeValue43.w;
vec4 nativeValue44=sourceSat((r4).yyyy);r7.z=nativeValue44.z;
vec4 nativeValue45=fma((r0).yyyy,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),uintBitsToFloat(uvec4(0xc0400000u,0xc0400000u,0xc0400000u,0xc0400000u)));r0.y=nativeValue45.y;
vec4 nativeValue46=fma((r0).yyyy,(r0).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue46.y;
vec4 nativeValue47=sourceMax((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r8.y=nativeValue47.y;
vec4 nativeValue48=fma((r0).zzzz,uintBitsToFloat(uvec4(0xc3982d77u,0x3efeafabu,0x40333333u,0x3fb10a03u)),uintBitsToFloat(uvec4(0x426df683u,0xbfb806eau,0x00000000u,0x3f0ea1e8u)));r9.xyzw=nativeValue48.xyzw;
vec4 nativeValue49=fma((r9).xxxy,(r6).yyyy,(r9).zzzw);r0.yw=nativeValue49.yw;
vec4 nativeValue50=uintBitsToFloat(uvec4(greaterThanEqual((r0).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x3e1374bcu,0x3f800000u,0x00000000u))))*0xffffffffu);r6.xyz=nativeValue50.xyz;
vec4 nativeValue51=uintBitsToFloat((floatBitsToUint((r6).xyxz))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x3f800000u)))));r6.xyw=nativeValue51.xyw;
vec4 nativeValue52=((r6).ywwy)+((r6).xywx);r6.xyz=nativeValue52.xyz;
vec4 nativeValue53=((r6).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r6.xyz=nativeValue53.xyz;
vec4 nativeValue54=((r6).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r6.xyz=nativeValue54.xyz;
vec4 nativeValue55=fract((r6).xyzx);r6.xyz=nativeValue55.xyz;
vec4 nativeValue56=((r0).yywy)*((r6).xxyx);r0.yz=nativeValue56.yz;
vec4 nativeValue57=((r0).yyzy)*(uintBitsToFloat(uvec4(0x00000000u,0x40000000u,0x40000000u,0x00000000u)));r0.yz=nativeValue57.yz;
vec4 nativeValue58=((r0).zzzz)+((r0).yyyy);r0.y=nativeValue58.y;
vec4 nativeValue59=fma((r6).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r0).yyyy);r0.y=nativeValue59.y;
vec4 nativeValue60=sourceSat(fma((r6).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r0).yyyy));r0.y=nativeValue60.y;
vec4 nativeValue61=((r0).yyyy)*(uintBitsToFloat(uvec4(0x3e99999au,0x3e99999au,0x3e99999au,0x3e99999au)));r0.y=nativeValue61.y;
vec4 nativeValue62=fma((r7).zzzz,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)),uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r0.z=nativeValue62.z;
vec4 nativeValue63=((r0).zzzz)*((r0).yyyy);r8.z=nativeValue63.z;
vec4 nativeValue64=vec4(dot(((r2).xyxx).xy,((r2).xyxx).xy));r0.y=nativeValue64.y;
vec4 nativeValue65=((r0).yyyy)*(uintBitsToFloat(uvec4(0x3e99999au,0x3e99999au,0x3e99999au,0x3e99999au)));r0.y=nativeValue65.y;
vec4 nativeValue66=sourceMin((r0).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue66.y;
vec4 nativeValue67=fma((r0).yyyy,uintBitsToFloat(uvec4(0x3f93b142u,0x3f93b142u,0x3f93b142u,0x3f93b142u)),uintBitsToFloat(uvec4(0xbe1d8a11u,0xbe1d8a11u,0xbe1d8a11u,0xbe1d8a11u)));r0.z=nativeValue67.z;
vec4 nativeValue68=((r0).yyyy)*((r0).yyyy);r0.y=nativeValue68.y;
vec4 nativeValue69=((r0).yyyy)*((r0).zzzz);r0.y=nativeValue69.y;
vec4 nativeValue70=sourceMax((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r0.y=nativeValue70.y;
vec4 nativeValue71=((r0).yyyy)*(uintBitsToFloat(uvec4(0x3df5c28fu,0x3df5c28fu,0x3df5c28fu,0x3df5c28fu)));r8.w=nativeValue71.w;
vec4 nativeValue72=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000007u,0x00000007u,0x00000007u,0x00000007u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).xxxx));r0.x=nativeValue72.x;
vec4 nativeValue73=fma((r5).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0xbf000000u,0xbf000000u)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f000000u,0x3f000000u)));r5.zw=nativeValue73.zw;
uint nativeUavAddress74=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress74<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress74]=(r5).xyzw;
vec4 nativeValue75=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r5.xyzw=nativeValue75.xyzw;
vec4 nativeValue76=uintBitsToFloat(uvec4(0x3d4ccccdu,0x3d4ccccdu,0x00000000u,0x00000000u));r7.xy=nativeValue76.xy;
vec4 nativeValue77=(C_cb0[8]).zzzz;r7.w=nativeValue77.w;
uint nativeUavAddress78=(floatBitsToUint((r5).xxxx)).x;
if(nativeUavAddress78<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress78]=(r7).xyzw;
uint nativeUavAddress79=(floatBitsToUint((r5).yyyy)).x;
if(nativeUavAddress79<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress79]=(r1).xyzw;
uint nativeUavAddress80=(floatBitsToUint((r5).zzzz)).x;
if(nativeUavAddress80<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress80]=(r2).xyzw;
uint nativeUavAddress81=(floatBitsToUint((r5).wwww)).x;
if(nativeUavAddress81<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress81]=(r3).xyzw;
vec4 nativeValue82=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000005u,0x00000006u,0x00000000u)))));r0.yz=nativeValue82.yz;
vec4 nativeValue83=(r7).zzzz;r8.x=nativeValue83.x;
uint nativeUavAddress84=(floatBitsToUint((r0).yyyy)).x;
if(nativeUavAddress84<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress84]=(r8).xyzw;
vec4 nativeValue85=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r4.w=nativeValue85.w;
uint nativeUavAddress86=(floatBitsToUint((r0).zzzz)).x;
if(nativeUavAddress86<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress86]=(r4).xyzw;
}
return;
}

void main(){d2SourceCompute();}
