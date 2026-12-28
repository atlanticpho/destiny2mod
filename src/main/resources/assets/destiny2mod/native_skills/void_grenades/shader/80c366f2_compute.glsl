#version 430
layout(local_size_x=64,local_size_y=1,local_size_z=1)in;
uniform vec4 C_cb0[166];
uniform vec4 C_cb12[8];
uniform vec4 C_cb9[64];
uniform vec4 C_cb10[2];
layout(std430,binding=0)writeonly buffer OriginalUav_u0{vec4 nativeU_u0[];};
uniform sampler3D C_t1_s1;
uniform sampler2D C_t2_s2;
uniform sampler2D C_t3_s2;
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
vec4 nativeValue0=(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)))+((C_cb0[89]).xxxx);r0.x=nativeValue0.x;
vec4 nativeValue1=uintBitsToFloat(sourceFtou((r0).xxxx));r0.x=nativeValue1.x;
vec4 nativeValue2=uintBitsToFloat(uvec4(lessThan(floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx),floatBitsToUint((r0).xxxx)))*0xffffffffu);r0.x=nativeValue2.x;
if(floatBitsToUint((r0).xxxx).x!=0u){
vec4 nativeValue3=uintBitsToFloat(sourceFtou((C_cb0[91]).xxxx));r0.x=nativeValue3.x;
vec4 nativeValue4=uintBitsToFloat(sourceFtou((C_cb0[90]).xxxx));r0.y=nativeValue4.y;
vec4 nativeValue5=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000005u,0x00000005u,0x00000005u,0x00000005u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).yyyy));r0.y=nativeValue5.y;
vec4 nativeValue6=sourceLoad_t0(floatBitsToUint((r0).yyyy)).xyzw;r1.xyzw=nativeValue6.xyzw;
vec4 nativeValue7=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r2.xyzw=nativeValue7.xyzw;
vec4 nativeValue8=sourceLoad_t0(floatBitsToUint((r2).xxxx)).xyzw;r3.xyzw=nativeValue8.xyzw;
vec4 nativeValue9=sourceLoad_t0(floatBitsToUint((r2).yyyy)).xyzw;r4.yzw=nativeValue9.yzw;
vec4 nativeValue10=sourceLoad_t0(floatBitsToUint((r2).zzzz)).xyzw;r5.xyzw=nativeValue10.xyzw;
vec4 nativeValue11=sourceLoad_t0(floatBitsToUint((r2).wwww)).xyzw;r2.xy=nativeValue11.xy;
vec4 nativeValue12=(uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)))+((C_cb10[1]).xxxx);r0.y=nativeValue12.y;
vec4 nativeValue13=uintBitsToFloat(uvec4(lessThan((C_cb0[23]).xxxx,(C_cb0[24]).xxxx))*0xffffffffu);r0.z=nativeValue13.z;
vec4 nativeValue14=uintBitsToFloat((floatBitsToUint((r0).zzzz))&(floatBitsToUint((C_cb0[23]).xxxx)));r0.z=nativeValue14.z;
vec4 nativeValue15=intBitsToFloat(sourceFtoi((r0).yyzy));r0.yz=nativeValue15.yz;
vec4 nativeValue16=uintBitsToFloat((floatBitsToUint((r0).zzzz))+(floatBitsToUint((r0).yyyy)));r0.y=nativeValue16.y;
vec4 nativeValue17=((C_cb0[22]).xxxx)/((r5).zzzz);r0.z=nativeValue17.z;
vec4 nativeValue18=fma((r3).wxyz,uintBitsToFloat(uvec4(0x41200000u,0x3e2aaaabu,0x3e2aaaabu,0x3e2aaaabu)),uintBitsToFloat(uvec4(0xbf800000u,0x3f000000u,0x3f000000u,0x3f000000u)));r6.xyzw=nativeValue18.xyzw;
vec4 nativeValue19=sourceSat((r6).xxxx);r6.x=nativeValue19.x;
vec4 nativeValue20=((r0).zzzz)+((r4).yyyy);r4.y=nativeValue20.y;
vec4 nativeValue21=((r5).zzzz)*((r4).yyyy);r7.w=nativeValue21.w;
vec4 nativeValue22=((r3).xyzx)+(-((C_cb0[3]).xyzx));r8.xyz=nativeValue22.xyz;
vec4 nativeValue23=fma((r8).xyzx,uintBitsToFloat(uvec4(0x3d4ccccdu,0x3d4ccccdu,0x3d4ccccdu,0x00000000u)),uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r8.xyz=nativeValue23.xyz;
vec4 nativeValue24=textureLod(C_t1_s1,((r8).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r8.xyz=nativeValue24.xyz;
vec4 nativeValue25=fma((r8).xyzx,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x00000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x00000000u)));r8.xyz=nativeValue25.xyz;
vec4 nativeValue26=(-((r3).yyyx))+((C_cb0[149]).yyyx);r0.zw=nativeValue26.zw;
vec4 nativeValue27=((r0).zzzw)*((C_cb0[149]).wwwz);r0.zw=nativeValue27.zw;
vec4 nativeValue28=textureLod(C_t2_s2,((r0).zwzz).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r9.xyzw=nativeValue28.xyzw;
vec4 nativeValue29=textureLod(C_t3_s2,((r0).zwzz).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xzwy;r10.xyz=nativeValue29.xyz;
vec4 nativeValue30=sourceMax((r10).zzzz,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu)));r0.z=nativeValue30.z;
vec4 nativeValue31=((r9).xyzw)/((r0).zzzz);r9.xyzw=nativeValue31.xyzw;
vec4 nativeValue32=((r10).yyyy)/((r0).zzzz);r0.z=nativeValue32.z;
vec4 nativeValue33=(-((r3).xyzx))+((r9).xyzx);r9.xyz=nativeValue33.xyz;
vec4 nativeValue34=vec4(dot(((r9).xyzx).xyz,((r9).xyzx).xyz));r0.w=nativeValue34.w;
vec4 nativeValue35=sqrt((r0).wwww);r0.w=nativeValue35.w;
vec4 nativeValue36=sourceMax((r0).zzzw,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x358637bdu,0x358637bdu)));r0.zw=nativeValue36.zw;
vec4 nativeValue37=sourceMax((r9).wwww,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu)));r3.w=nativeValue37.w;
vec4 nativeValue38=((r0).wwww)/((r3).wwww);r3.w=nativeValue38.w;
vec4 nativeValue39=sourceMin((r3).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r3.w=nativeValue39.w;
vec4 nativeValue40=(-((r3).wwww))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r3.w=nativeValue40.w;
vec4 nativeValue41=log2((r3).wwww);r3.w=nativeValue41.w;
vec4 nativeValue42=((r0).zzzz)*((r3).wwww);r0.z=nativeValue42.z;
vec4 nativeValue43=exp2((r0).zzzz);r0.z=nativeValue43.z;
vec4 nativeValue44=((r0).zzzz)*((r10).xxxx);r0.z=nativeValue44.z;
vec4 nativeValue45=((r9).xyzx)/((r0).wwww);r9.xyz=nativeValue45.xyz;
vec4 nativeValue46=((r0).zzzz)*((r9).xyzx);r9.xyz=nativeValue46.xyz;
vec4 nativeValue47=((r6).xxxx)*((r9).xyzx);r9.xyz=nativeValue47.xyz;
vec4 nativeValue48=((r9).xyzx)*((C_cb0[22]).xxxx);r9.xyz=nativeValue48.xyz;
vec4 nativeValue49=fma((r8).xyzx,uintBitsToFloat(uvec4(0x40a00000u,0x40a00000u,0x40a00000u,0x00000000u)),(r9).xyzx);r8.xyz=nativeValue49.xyz;
vec4 nativeValue50=textureLod(C_t1_s1,((r6).yzwy).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r6.xyz=nativeValue50.xyz;
vec4 nativeValue51=fma((r6).xyzx,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x00000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x00000000u)));r6.xyz=nativeValue51.xyz;
vec4 nativeValue52=((r6).xyzx)*((C_cb0[22]).xxxx);r6.xyz=nativeValue52.xyz;
vec4 nativeValue53=fma((r6).xyzx,uintBitsToFloat(uvec4(0x40a00000u,0x40a00000u,0x40a00000u,0x00000000u)),(r1).xyzx);r6.xyz=nativeValue53.xyz;
vec4 nativeValue54=(-((r8).xyzx))+((r6).xyzx);r6.xyz=nativeValue54.xyz;
vec4 nativeValue55=fma((r6).xyzx,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)),(r8).xyzx);r6.xyz=nativeValue55.xyz;
vec4 nativeValue56=sourceSat((uintBitsToFloat(uvec4(0x40400000u,0x40400000u,0x40400000u,0x40400000u)))*((C_cb0[165]).xxxx));r0.z=nativeValue56.z;
vec4 nativeValue57=(-((r0).zzzz))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.z=nativeValue57.z;
vec4 nativeValue58=((r0).zzzz)*((r6).xyzx);r1.xyz=nativeValue58.xyz;
vec4 nativeValue59=fma((r1).xyzx,(C_cb0[145]).xxxx,(r3).xyzx);r7.xyz=nativeValue59.xyz;
vec4 nativeValue60=((r4).zzzz)*((C_cb0[165]).xxxx);r0.z=nativeValue60.z;
vec4 nativeValue61=fma((r0).zzzz,uintBitsToFloat(uvec4(0x40c90fdbu,0x40c90fdbu,0x40c90fdbu,0x40c90fdbu)),(r4).wwww);r4.w=nativeValue61.w;
vec4 nativeValue62=((r7).zxyz)*(-((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy));r3.xyz=nativeValue62.xyz;
vec4 nativeValue63=fma((r7).yzxy,-((C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz),-((r3).xyzx));r3.xyz=nativeValue63.xyz;
vec4 nativeValue64=vec4(dot(((r7).xyzx).xyz,(-((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx)).xyz));r0.z=nativeValue64.z;
vec4 nativeValue65=-((r0).zzzz);r3.w=nativeValue65.w;
vec4 nativeValue66=((r7).xyzx)*((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww);r6.xyz=nativeValue66.xyz;
vec4 nativeValue67=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r6.w=nativeValue67.w;
vec4 nativeValue68=((r3).xyzw)+((r6).xyzw);r3.xyzw=nativeValue68.xyzw;
vec4 nativeValue69=((r3).yzxy)*((C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz);r6.xyz=nativeValue69.xyz;
vec4 nativeValue70=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy,(r3).zxyz,-((r6).xyzx));r6.xyz=nativeValue70.xyz;
vec4 nativeValue71=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r3).xyzx,(r6).xyzx);r3.xyz=nativeValue71.xyz;
vec4 nativeValue72=fma((r3).wwww,(C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx,(r3).xyzx);r3.xyz=nativeValue72.xyz;
vec4 nativeValue73=((r3).xxyz)+((C_cb9[int(floatBitsToInt(r0).y)+0]).xxyz);r0.yzw=nativeValue73.yzw;
vec4 nativeValue74=((r0).yyzw)+(-((C_cb12[7]).xxyz));r0.yzw=nativeValue74.yzw;
vec4 nativeValue75=vec4(dot(((r0).yzwy).xyz,((r0).yzwy).xyz));r0.y=nativeValue75.y;
vec4 nativeValue76=sqrt((r0).yyyy);r4.x=nativeValue76.x;
vec4 nativeValue77=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000005u,0x00000005u,0x00000005u,0x00000005u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).xxxx));r0.x=nativeValue77.x;
uint nativeUavAddress78=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress78<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress78]=(r1).xyzw;
vec4 nativeValue79=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r1.xyzw=nativeValue79.xyzw;
uint nativeUavAddress80=(floatBitsToUint((r1).xxxx)).x;
if(nativeUavAddress80<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress80]=(r7).xyzw;
uint nativeUavAddress81=(floatBitsToUint((r1).yyyy)).x;
if(nativeUavAddress81<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress81]=(r4).xyzw;
uint nativeUavAddress82=(floatBitsToUint((r1).zzzz)).x;
if(nativeUavAddress82<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress82]=(r5).xyzw;
vec4 nativeValue83=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.zw=nativeValue83.zw;
uint nativeUavAddress84=(floatBitsToUint((r1).wwww)).x;
if(nativeUavAddress84<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress84]=(r2).xyzw;
}
return;
}

void main(){d2SourceCompute();}
